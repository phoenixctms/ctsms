// What our pages need on top of PrimeFaces 17. Everything else of the former overrides of PrimeFaces 3.3.1 is gone, see tools/pfport/README.md.

// The pages and scripts use the widgets as global variables, named by their widgetVar (waitDialog.show() for PF('waitDialog').show()).
// A widget that was removed from the page stays known, like before.
PrimeFaces.components = new Proxy(PrimeFaces.components, {
	set : function(components, name, widget) {
		components[name] = widget;
		window[name] = widget;
		return true;
	}
});

// Requests of PrimeFaces: the wait dialog, the timers of the session, and the disabled fields.
(function() {
	var sending = null;
	var send = PrimeFaces.ajax.Request.send;

	// a request with the parameter "includeDisabled" also sends the disabled fields of the processed components
	function getDisabledFields(cfg) {
		var included = (cfg.params || []).some(function(param) {
			return param.name == 'includeDisabled' && param.value;
		});
		if (!included) {
			return jQuery();
		}
		var source = typeof cfg.source == 'string' ? jQuery(PrimeFaces.escapeClientId(cfg.source)) : jQuery(cfg.source);
		var processed = cfg.process ? PrimeFaces.expressions.SearchExpressionFacade.resolveComponentsAsSelector(source, cfg.process) : source.closest('form');
		return processed.find(':input').add(processed.filter(':input')).filter(':disabled');
	}

	// the request for the content of a tab sends the state of the tab view only, not all fields of the tab that is left (up to some
	// hundred in an eCRF form, the widget does the same for a tab that is loaded already)
	function isTabContentRequest(cfg) {
		return (cfg.params || []).some(function(param) {
			return param.name == cfg.source + '_contentLoad';
		});
	}

	PrimeFaces.ajax.Request.send = function(cfg) {
		if (isTabContentRequest(cfg)) {
			cfg.partialSubmitFilter = PrimeFaces.escapeClientId(cfg.source + '_active');
		}
		var fields = getDisabledFields(cfg);
		var previous = sending;
		sending = cfg;
		fields.prop('disabled', false);
		try {
			return send.apply(this, arguments);
		} finally {
			fields.prop('disabled', true);
			sending = previous;
		}
	};

	jQuery.ajaxPrefilter(function(options, originalOptions, jqXHR) {
		if (sending != null) {
			// background requests (global="false") are not counted
			var counted = showWaitDialog(sending.global === false);
			// runs before the callbacks of PrimeFaces, which are added later
			jqXHR.always(function() {
				hideWaitDialog(counted);
				resetSessionTimers();
			});
		}
	});
})();

// An upload sends the whole form, as a multipart request. Tomcat takes 50 parts (maxPartCount of the connector) and drops all parameters
// if there are more, so nothing happened in the forms of eCRFs and inquiries. Only the processed components are sent, like in the other requests.
jQuery.ajaxPrefilter(function(options) {
	var data = options.data;
	if (!(data instanceof FormData) || !data.has('jakarta.faces.partial.execute')) {
		return;
	}
	var processed = data.get('jakarta.faces.partial.execute').split(' ');
	Array.from(new Set(data.keys())).forEach(function(name) {
		var needed = name.indexOf('jakarta.faces.') == 0 || document.getElementById(name) instanceof HTMLFormElement || processed.some(function(id) {
			return name == id || name.indexOf(id + '_') == 0 || name.indexOf(id + ':') == 0;
		});
		if (!needed) {
			data['delete'](name); // the minifier does not know it as a name
		}
	});
});

// The select in the filter facet of a column: p:column has no filterOptions any more.
function filterDataTable(element) {
	var id = jQuery(element).closest('.p-datatable').attr('id');
	PrimeFaces.getComponentById(id).filter();
}

// A filter request answers with the rows only, and with the page they are from (component/datatable/DataTableRenderer.java).
jQuery(document).on('pfAjaxComplete', function(e, xhr, settings, args) {
	if (args && args.filterPage !== undefined) {
		PrimeFaces.getComponentById(settings.source).getPaginator().setPage(args.filterPage, true);
	}
});

// weekCalculator of the date pickers: the calendar weeks are those of ISO 8601 in all languages, not those of the language
function getIsoWeek(day) {
	var thursday = new Date(Date.UTC(day.year, day.month, day.day));
	thursday.setUTCDate(thursday.getUTCDate() + 4 - (thursday.getUTCDay() || 7));
	return Math.floor((thursday.getTime() - Date.UTC(thursday.getUTCFullYear(), 0, 1)) / 604800000) + 1;
}

// The week numbers, days and the title of our schedule component can be clicked (component/schedule/Schedule.java). Runs before the calendar is made.
function ctsmsScheduleExtender(widget, weekOnClick, dateOnClick, monthOnClick) {
	var options = widget.cfg.options;
	options.firstDay = 1;
	options.navLinks = weekOnClick != null || dateOnClick != null;
	if (weekOnClick != null) {
		options.navLinkWeekClick = function(date, event) {
			weekOnClick.call(widget, date.getTime(), jQuery(event.target).text());
		};
	}
	if (dateOnClick != null) {
		options.navLinkDayClick = function(date) {
			dateOnClick.call(widget, date.getTime(), widget.calendar.formatDate(date, { weekday : 'short', day : 'numeric', month : 'numeric' }));
		};
	}
	if (monthOnClick != null) {
		widget.jq.off('click.ctsmsTitle').on('click.ctsmsTitle', '.fc-toolbar-title', function() {
			monthOnClick.call(widget, widget.calendar.view.currentStart.getTime(), widget.calendar.view.title);
		});
	}
}

(function($) {

	var component = PrimeFaces.component;

	function extend(name, methods) {
		Object.assign(component[name].prototype, methods);
	}

	function after(name, method, addition) {
		var original = component[name].prototype[method];
		component[name].prototype[method] = function() {
			var result = original.apply(this, arguments);
			addition.apply(this, arguments);
			return result;
		};
	}

	// calculated values of selections are arrays, null or [] is "nothing selected"
	function single(value) {
		if (Array.isArray(value)) {
			value = value.length > 0 ? value[0] : null;
		}
		return value == null ? '' : String(value);
	}

	// titles and input values, used by our scripts

	function getTabHeader(tabView, index) {
		return index != null && index >= 0 && index < tabView.getLength() ? tabView.headerContainer.eq(index) : $();
	}

	extend('TabView', {
		getTabTitle : function(index) {
			return getTabHeader(this, index).children('a').text();
		},
		setTabTitle : function(index, title) {
			getTabHeader(this, index).children('a').text(title);
		},
		emphasizeTab : function(index, emphasize) {
			getTabHeader(this, index).toggleClass('ctsms-tabtitle-emphasized', !!emphasize).toggleClass('ctsms-tabtitle', !emphasize);
		}
	});

	extend('Dialog', {
		getTitle : function() {
			return this.titlebar.children('.p-dialog-title').text();
		},
		setTitle : function(title) {
			this.titlebar.children('.p-dialog-title').text(title);
		},
		// the first field is not focused when a dialog opens, a date picker would open its calendar
		applyFocus : function() {
		}
	});

	// The cursor stays in the field when it opens its calendar, so that a date can be typed after a click. Arrow down goes to the calendar.
	// It is open only after a transition: if the field was left meanwhile, it closes instead of taking the focus from the next field.
	var focusCalendar = component.DatePicker.prototype.focusOverlay;
	var stepMinute = component.DatePicker.prototype.stepMinute;
	extend('DatePicker', {
		focusOverlay : function() {
			if (this.input[0] === document.activeElement) {
				this.input.attr('aria-expanded', 'true');
			} else if (this.panel[0].contains(document.activeElement)) {
				focusCalendar.call(this);
			} else {
				this.hideOverlay(true); // with an argument the field does not get the focus back
			}
		},
		// the interval is for the arrows, a typed time (12:01) was changed to the next multiple (12:05)
		stepMinute : function(minute, step) {
			return step ? stepMinute.call(this, minute, step) : minute;
		}
	});
	// an open calendar swallowed the keys typed in its field
	after('DatePicker', 'bindDocumentClickListener', function() {
		PrimeFaces.utils.enableTabbing(undefined, this.id + '_panel');
	});
	after('DatePicker', 'onInputKeyDown', function(event) {
		if (event.key === 'ArrowDown' && this.isPanelVisible()) {
			focusCalendar.call(this);
		} else if (event.key === 'Tab') {
			this.hideOverlay(event);
		}
	});

	[ 'InputText', 'InputTextarea', 'Password' ].forEach(function(name) {
		extend(name, {
			getValue : function() {
				return this.jq.val();
			},
			setValue : function(value) {
				this.jq.val(value);
			}
		});
	});

	extend('AutoComplete', {
		getValue : function() {
			return this.input.val();
		},
		setValue : function(value) {
			this.input.val(value);
		}
	});

	// The limits apply to the buttons and keys only. A typed or stored value out of range stays as it is, the validation reports it
	// (the widget would change it without a word).
	var parseSpinnerValue = component.Spinner.prototype.parseValue;

	extend('Spinner', {
		parseValue : function(value) {
			if (typeof value == 'number') {
				return parseSpinnerValue.call(this, value);
			}
			var min = this.cfg.min;
			var max = this.cfg.max;
			this.cfg.min = undefined;
			this.cfg.max = undefined;
			try {
				return parseSpinnerValue.call(this, value);
			} finally {
				this.cfg.min = min;
				this.cfg.max = max;
			}
		},
		// adds the step to the value (the widget goes to the next multiple of it); an empty field starts at the minimum or 0
		spin : function(dir) {
			var value = this.value;
			if (value == null) {
				value = this.cfg.min !== undefined ? this.cfg.min + this.cfg.step * dir : 0;
			} else {
				value = Number(value) + this.cfg.step * dir;
			}
			this.value = this.parseValue(value);
			this.format();
			this.input.attr('aria-valuenow', this.getValue());
		},
		// the text in the field, as it is formatted there
		getValue : function() {
			return this.input.val();
		},
		setValue : function(value) {
			this.input.val(value);
			this.updateValue();
		}
	});

	extend('SelectBooleanCheckbox', {
		getValue : function() {
			return this.isChecked();
		},
		setValue : function(value) {
			if (value) {
				this.check();
			} else {
				this.uncheck();
			}
		}
	});

	extend('SelectOneMenu', {
		getValue : function() {
			return this.getSelectedValue();
		},
		setValue : function(value) {
			value = single(value);
			if (!this.items || this.items.length == 0) {
				this.callHandleMethod(null, null); // the items are made when the menu is opened first
			}
			var option = this.options.filter(function() {
				return this.value == value;
			}).first();
			if (option.length > 0) {
				this.selectItem(this.items.eq(this.options.index(option)));
			}
		}
	});

	extend('SelectOneRadio', {
		getValue : function() {
			return this.inputs.filter(':checked').val();
		},
		setValue : function(value) {
			value = single(value);
			var checked = this.inputs.filter(function() {
				return value !== '' && this.value == value;
			}).first();
			this.unselect(this.checkedRadio);
			if (checked.length > 0) {
				this.select(checked.parent().next());
			} else {
				this.checkedRadio = $();
			}
		}
	});

	extend('SelectManyCheckbox', {
		getValue : function() {
			return this.inputs.filter(':checked').map(function() {
				return this.value;
			}).get();
		},
		setValue : function(value) {
			var selected = (value || []).map(String);
			var widget = this;
			this.inputs.each(function() {
				var input = $(this);
				widget[selected.indexOf(this.value) >= 0 ? 'check' : 'uncheck'](input, input.parent().next());
			});
		}
	});

	// A menu whose change is being sent opens after that request only: it may render the menu again (rows of the query builder, eCRF forms),
	// and the user would work in the old one. Until then a second click, a click elsewhere or escape takes the opening back.
	var showMenu = component.SelectOneMenu.prototype.show;
	var changingMenus = {};
	var menuToShow = null;

	$(document).on('mousedown.ctsmsMenuToShow keydown.ctsmsMenuToShow', function(e) {
		if (menuToShow != null && (e.type == 'keydown' ? e.key == 'Escape' : $(e.target).closest(PrimeFaces.escapeClientId(menuToShow)).length == 0)) {
			menuToShow = null;
		}
	});

	PrimeFaces.ajax.Queue.offer = (function(offer) {
		return function(request) {
			var id = typeof request.source == 'string' ? request.source : $(request.source).attr('id');
			var menu = id && PrimeFaces.getComponentById(id);
			if (menu instanceof component.SelectOneMenu) {
				var complete = request.oncomplete;
				changingMenus[id] = (changingMenus[id] || 0) + 1;
				request.oncomplete = function() {
					changingMenus[id]--;
					if (complete) {
						complete.apply(this, arguments);
					}
					if (menuToShow == id && changingMenus[id] == 0) {
						menuToShow = null;
						menu = PrimeFaces.getComponentById(id);
						if (menu && menu.jq.is(':visible')) {
							menu.show();
						}
					}
				};
			}
			return offer.apply(this, arguments);
		};
	})(PrimeFaces.ajax.Queue.offer);

	extend('SelectOneMenu', {
		show : function() {
			if (changingMenus[this.id] > 0) {
				menuToShow = menuToShow == this.id ? null : this.id;
			} else {
				showMenu.apply(this, arguments);
			}
		}
	});

	// A tab is shown at once with a loading sign while its content is loaded. onTabShow runs when the content is there, unless another tab
	// was selected meanwhile. The former content comes back if the request failed.
	var loadTab = component.TabView.prototype.loadDynamicTab;
	var showTab = component.TabView.prototype.show;
	var CONTENT_BEFORE_LOAD = 'ctsmsContentBeforeLoad';

	extend('TabView', {
		loadDynamicTab : function(panel) {
			if (!panel.data(CONTENT_BEFORE_LOAD)) {
				panel.data(CONTENT_BEFORE_LOAD, panel.contents().detach());
			}
			panel.html('<div class="ctsms-tab-loading"><span class="ctsms-field-icon ctsms-icon-loading"></span></div>');
			var onTabShow = this.cfg.onTabShow;
			this.cfg.onTabShow = null;
			showTab.call(this, panel);
			this.cfg.onTabShow = onTabShow;
			loadTab.call(this, panel);
		},
		show : function(panel) {
			var contentBeforeLoad = panel && panel.data(CONTENT_BEFORE_LOAD);
			if (contentBeforeLoad) {
				// the request for the content is complete
				panel.removeData(CONTENT_BEFORE_LOAD);
				if (panel.children('.ctsms-tab-loading').length > 0) {
					panel.empty().append(contentBeforeLoad);
					return;
				}
				if (panel.index() != this.cfg.selected) {
					return;
				}
			}
			showTab.apply(this, arguments);
		}
	});

	// the row count in the header of a table is not part of the response to a filter request (only the rows are)
	after('Paginator', 'setTotalRecords', function(value) {
		var table = this.jq.closest('.p-datatable');
		table.find('.ctsms-datatable-row-count').filter(function() {
			return $(this).closest('.p-datatable')[0] === table[0];
		}).text(value);
	});

	// The widget makes the filled part at least as wide as the text, which shows a wrong progress. The text has the whole bar (default.css),
	// nothing is shown at 0.
	after('ProgressBar', 'setValue', function(value) {
		if (value >= 0 && value <= 100) {
			this.jqValue.stop(true).css('width', value + '%').toggle(value > 0);
		}
	});

	if (HIGHLIGHT_TEXT_INPUT) {
		after('InputText', 'init', function() {
			this.jq.highlightTextarea({
				words : [ {
					color : '#ffff00',
					words : [ '\\s+(?=\\S)' ]
				}, {
					color : '#ff0000',
					words : [ '\\s+$' ]
				} ]
			});
		});
	}

	// The change-password page sets window.ctsmsPasswordPolicy so the meter follows PasswordPolicy.checkStrength.
	// Bands stay those of the widget: <30 weak, <80 good, otherwise strong.
	component.Password.prototype.testStrength = (function(originalTestStrength) {
		function countChars(password, chars) {
			var count = 0;
			if (!chars) {
				return count;
			}
			for (var i = 0; i < password.length; i++) {
				if (chars.indexOf(password.charAt(i)) >= 0) {
					count++;
				}
			}
			return count;
		}

		return function(password) {
			var policy = window.ctsmsPasswordPolicy;
			if (!policy || !policy.classes || policy.classes.length === 0) {
				return originalTestStrength.call(this, password);
			}
			var length = password.length;
			var minLength = policy.minLength || 0;
			var maxLength = policy.maxLength || 0;
			var classes = policy.classes;
			var allowed = {};
			var i;
			var c;
			for (i = 0; i < classes.length; i++) {
				var chars = classes[i].chars || "";
				for (c = 0; c < chars.length; c++) {
					allowed[chars.charAt(c)] = true;
				}
			}
			var illegal = false;
			for (i = 0; i < length; i++) {
				if (!allowed[password.charAt(i)]) {
					illegal = true;
					break;
				}
			}
			var tooLong = maxLength > 0 && length > maxLength;
			var lengthOk = length >= minLength && !tooLong;
			var required = 0;
			var met = 0;
			for (i = 0; i < classes.length; i++) {
				var min = classes[i].min || 0;
				if (min > 0) {
					required++;
					if (countChars(password, classes[i].chars) >= min) {
						met++;
					}
				}
			}
			if (lengthOk && !illegal && met === required) {
				var span = Math.max(1, maxLength - minLength);
				var extra = maxLength > minLength ? (length - minLength) / span : 1;
				if (extra < 0) {
					extra = 0;
				} else if (extra > 1) {
					extra = 1;
				}
				return 80 + extra * 20;
			}
			if (!lengthOk || illegal) {
				var progress = minLength > 0 ? Math.min(1, length / minLength) : 0;
				return progress * 29;
			}
			var fractionSum = 0;
			for (i = 0; i < classes.length; i++) {
				var minimum = classes[i].min || 0;
				if (minimum > 0) {
					fractionSum += Math.min(1, countChars(password, classes[i].chars) / minimum);
				}
			}
			var fraction = required > 0 ? fractionSum / required : 0;
			return 30 + fraction * 49;
		};
	})(component.Password.prototype.testStrength);
})(jQuery);
