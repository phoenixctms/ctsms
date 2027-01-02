// Runs in every page after adapter.js: what a step records (state) and where the walk has to click (list, point).
// Nothing here knows a class name or a widget of PrimeFaces.
window.pagewalk = (function () {
	'use strict';
	var A = window.pagewalkAdapter;
	var all = function (selector, root) { return Array.prototype.slice.call((root || document).querySelectorAll(selector)); };
	var clean = function (t) { return (t || '').replace(/[\s\u200b]+/g, ' ').trim(); };

	function visible(e) {
		if (!e.checkVisibility({ visibilityProperty: true, opacityProperty: true })) {
			return false;
		}
		var r = e.getBoundingClientRect();
		return r.width > 1 && r.height > 1;
	}

	function texts(root, without) {
		var noise = A.noise() + (without ? ',' + without : ''), found = A.found(), result = [];
		(function walk(node) {
			for (var c = node.firstChild; c; c = c.nextSibling) {
				if (c.nodeType === 3) {
					var t = clean(c.data);
					if (t) {
						result.push(t);
					}
				} else if (c.nodeType === 1 && !/^(SCRIPT|STYLE|NOSCRIPT|SELECT|TEXTAREA|OPTION)$/.test(c.tagName) && c.id !== 'session_timer' && !c.matches(noise)
						&& c.checkVisibility({ visibilityProperty: true, opacityProperty: true })) {
					if (Array.prototype.some.call(c.children, function (e) { return e.matches(found); })) {
						result.push(clean(c.textContent));
					} else {
						walk(c);
					}
				}
			}
		})(root);
		return result;
	}

	// The empty choice is "&nbsp;". PrimeFaces 17 escapes it once more in the hidden select, not in what the user sees.
	function option(t) {
		return clean(t.replace(/&nbsp;/g, ' '));
	}

	// what the controls show, by id without the suffix of the inner element
	function values() {
		var result = {};
		all('input[id], textarea[id], select[id]').forEach(function (e) {
			if (e.type === 'hidden' || e.type === 'password' || /_focus$/.test(e.id) || /time_?zone|csrf|j_idt\d+(_input)?$/i.test(e.id) || A.inner(e) || !e.checkVisibility({ visibilityProperty: true })) {
				return;
			}
			var v = e.type === 'checkbox' || e.type === 'radio' ? (e.checked ? 'on' : 'off') : e.tagName === 'SELECT' ? Array.prototype.map.call(e.selectedOptions, function (o) { return option(o.text); }).join(', ') : clean(e.value);
			var key = e.id.replace(/_(input|editableInput|clone)$/, '').replace(/j_idt\d+/g, '_');
			result[key] = key in result ? result[key] + ' | ' + v : v;
		});
		return result;
	}

	function inner(elements) {
		// without those that contain another one
		return elements.filter(function (e) { return !elements.some(function (f) { return f !== e && e.contains(f); }); });
	}

	function top(elements) {
		return elements.filter(function (e) { return !elements.some(function (f) { return f !== e && f.contains(e); }); });
	}

	function openDialogs() {
		return all(A.dialogs()).filter(visible).sort(function (a, b) { return (+getComputedStyle(a).zIndex || 0) - (+getComputedStyle(b).zIndex || 0); });
	}

	function header(th) {
		var t = texts(th).join(' ');
		return t || clean(th.getAttribute('aria-label')) || 'column ' + th.cellIndex;
	}

	function tables() {
		return all(A.tables()).filter(function (t) { return t.id && visible(t); });
	}

	// the parent table of an element; elements of a nested table belong to that one
	function own(table, selector) {
		return all(selector, table).filter(function (e) { return e.closest(A.tables()) === table && visible(e); });
	}

	// common.js makes text fields read-only until they get the focus
	function autofillGuard(e) {
		return !!window.jQuery && !!jQuery(e).data('ctsmsAutofillGuard');
	}

	function tabId(a) {
		return decodeURIComponent(a.getAttribute('href').replace(/^[^#]*#/, ''));
	}

	// an id that JSF has generated (j_idt1348) differs between versions: the text of the tab instead, without "(3)"
	function tabKey(a) {
		return tabId(a).replace(/j_idt\d+$/, function () { return '"' + clean(a.textContent).replace(/\s*\(\d+\)$/, '') + '"'; });
	}

	function tabLinks() {
		return all(A.tabHeaders()).filter(function (li) { return visible(li) && !li.matches(A.tabDisabled()); }).map(function (li) { return li.querySelector('a[href*="#"]'); }).filter(Boolean);
	}

	// columns pass: the title of a column, without what filters it. A menu in its place (the user chooses what the column shows) gives its id.
	function title(th) {
		var copy = clean(texts(th, A.filterMenu() + ',' + A.selects() + ',input').join(' ')), menu = headerMenu(th);
		return copy || (menu ? menu.id.replace(/^.*:/, '') : clean(th.getAttribute('aria-label'))) || 'column ' + th.cellIndex;
	}

	function headerMenu(th) {
		return all(A.selects(), th).filter(function (e) { return visible(e) && !e.matches(A.filterMenu()); })[0];
	}

	function tableKey(t) {
		return t.id.replace(/j_idt\d+/g, '_');
	}

	// the columns of a table: [key, th], the key is the title, with a number if there are more with the same
	function columns(table) {
		var count = {};
		return own(table, A.columnHeader()).map(function (th) {
			var key = title(th), n = count[key] = (count[key] || 0) + 1;
			return [n > 1 ? key + ' #' + n : key, th];
		});
	}

	// [table key + ' ' + column key, element] of all tables; element(th) may return nothing
	function inColumns(element) {
		return [].concat.apply([], tables().map(function (t) {
			return columns(t).map(function (c) { return [tableKey(t) + ' ' + c[0], element(c[1])]; }).filter(function (x) { return x[1]; });
		}));
	}

	// a table without an id has no columns to sort or filter
	function inTables(element) {
		return tables().filter(function (t) { return !/j_idt\d+$/.test(t.id); }).map(function (t) { return [tableKey(t), element(t)]; }).filter(function (x) { return x[1]; });
	}

	function textFilter(th) {
		return all(A.columnFilter(), th).filter(visible)[0];
	}

	function filterMenu(th) {
		return all(A.filterMenu(), th).filter(visible)[0];
	}

	// a cell: its text; icons that stand for a value by their name
	function cell(td) {
		var icons = all('[class]', td).filter(visible).map(function (e) {
			return A.flag(e) || (clean(e.textContent) ? null : (/\bctsms-icon-[\w-]+/.exec(e.className.baseVal === undefined ? e.className : '') || [])[0]);
		}).filter(Boolean).map(function (i) { return '[' + i + ']'; });
		return texts(td).concat(icons).join(' ');
	}

	// kinds of things to click: a list of [key, element]; the key has to be the same in every version
	var kinds = {
		tab: function () {
			return tabLinks().map(function (a) { return [tabKey(a), a]; });
		},
		dialog: function () {
			return all('[onclick]').map(function (e) {
				// what the page rendered as if(false){...} does not open anything
				var m = /(?:PF\(['"]|\b)(\w+)(?:['"]\))?\.show\(\)/.exec(e.getAttribute('onclick').replace(/if\(false\)\{[^}]*\}/g, ''));
				return m && visible(e) && !e.disabled && !e.matches(A.tabDisabled()) ? [m[1], e] : null;
			}).filter(Boolean);
		},
		sort: function () {
			return [].concat.apply([], tables().map(function (t) {
				var c = own(t, A.sortable());
				return (c.length > 1 ? [c[0], c[c.length - 1]] : c).map(function (th) { return [t.id + ' ' + header(th), th]; });
			}));
		},
		filter: function () {
			return [].concat.apply([], tables().map(function (t) {
				return own(t, A.columnFilter()).slice(0, 1).map(function (i) { return [t.id + ' ' + header(i.closest('th')), i]; });
			}));
		},
		page: function () {
			return [].concat.apply([], tables().map(function (t) { return own(t, A.nextPage()).slice(0, 1).map(function (e) { return [t.id, e]; }); }));
		},
		expand: function () {
			return [].concat.apply([], tables().map(function (t) { return own(t, A.rowToggler()).slice(0, 1).map(function (e) { return [t.id, e]; }); }));
		},
		select: function () {
			return [].concat.apply([], tables().map(function (t) {
				var row = own(t, A.rows())[0];
				var cell = row && Array.prototype.filter.call(row.cells, function (c) { return visible(c) && clean(c.textContent) && !c.querySelector('a, button, input, select, textarea, ' + A.rowToggler()); })[0];
				return cell ? [[t.id, cell]] : [];
			}));
		},
		// makes the column of the row togglers appear; ticked by default in some tables
		collisions: function () {
			return all('[id$="_collisions_filter"]').filter(function (e) { return visible(e) && !(e.querySelector('input') || e).checked; }).map(function (e) { return [e.id, e.querySelector(A.checkbox()) || e]; });
		},
		// found by the style class that the application gives them; they open by a click on the field, or on a button next to it
		date: function () {
			return all('[id][class*="ctsms-calendar-"]').filter(function (e) { return visible(e) && e.querySelector('input:enabled'); }).map(function (e) { return [e.id, all(A.dateTrigger(), e).filter(visible)[0] || e.querySelector('input:enabled')]; });
		},
		autocomplete: function () {
			return all(A.autocompletes()).filter(function (e) { return visible(e) && !e.disabled && (!e.readOnly || autofillGuard(e)); }).map(function (e) { return [e.id.replace(/_input$/, ''), e]; });
		},
		menu: function () {
			return all(A.selects()).filter(function (e) { return e.id && visible(e) && !e.matches(A.tabDisabled()); }).map(function (e) {
				// a filter in the header of a column has no id of its own (a select of the browser until 3.3.1)
				var th = e.closest('th');
				return [th && /j_idt\d+$/.test(e.id) ? th.closest(A.tables()).id + ' filter ' + header(th) : e.id, e.querySelector(A.selectTrigger()) || e];
			});
		},
		legend: function () {
			return all(A.legends()).filter(visible).map(function (e) { return [clean(e.textContent), e]; });
		},
		button: function () {
			return all(A.menuTriggers()).filter(function (e) { return visible(e) && !e.disabled; }).map(function (e) { var i = e.closest('[id]') === e ? e.parentElement.closest('[id]') : e.closest('[id]'); return [i ? i.id : 'menu', e]; });
		},
		submenu: function () {
			return all(A.submenus()).filter(visible).map(function (e, n) { return ['menu bar ' + n, e]; });
		},
		calendar: function () {
			return ['next', 'month', 'agendaDay', 'today'].map(function (b) { return [b, all(A.calendarButton(b)).filter(visible)[0]]; }).filter(function (x) { return x[1]; });
		},
		event: function () {
			// one that opens the dialog; the versions have the events in different orders
			return all('.fc-event').filter(visible).filter(function (e) {
				return /PW room\s*booking 0|duty 0/.test(e.textContent);
			}).slice(0, 1).map(function (e) { return ['first', e]; });
		},
		// write pass: a button by its label, in the dialog on top if there is one
		action: function () {
			return all('button', openDialogs().pop() || document).filter(function (b) { return visible(b) && !b.disabled; }).map(function (b) { return [clean(b.textContent), b]; });
		},
		item: function () {
			return all(A.selectPanel()).filter(visible).reduce(function (r, p) { return r.concat(all(A.selectItem(), p)); }, []).map(function (e) { return [clean(e.textContent), e]; });
		},
		row: function () {
			return [].concat.apply([], tables().map(function (t) { return own(t, A.rows()); })).map(function (r) {
				return [clean(r.textContent), Array.prototype.filter.call(r.cells, function (c) { return visible(c) && clean(c.textContent) && !c.querySelector('a, button, input'); })[0]];
			}).filter(function (x) { return x[1]; });
		},
		// columns pass
		table: function () { return inTables(function (t) { return t; }); },
		columnsort: function () { return inColumns(function (th) { return th.matches(A.sortable()) ? th : null; }); },
		columntext: function () { return inColumns(textFilter); },
		columnfilter: function () { return inColumns(filterMenu); },
		columnmenu: function () { return inColumns(headerMenu); },
		// the items of the menu that is open, by number
		option: function () {
			return all(A.selectPanel()).filter(visible).reduce(function (r, p) { return r.concat(all(A.selectItem(), p)); }, []).map(function (e, n) { return [String(n), e]; });
		},
		pagebutton: function () {
			var buttons = A.pageButtons();
			return [].concat.apply([], Object.keys(buttons).map(function (b) {
				return tables().map(function (t) { return [tableKey(t) + ' ' + b, own(t, buttons[b])[0]]; });
			})).filter(function (x) { return x[1]; });
		},
		closedlegend: function () {
			return all(A.legends()).filter(function (e) { var c = e.parentElement.querySelector(A.fieldsetContent()); return visible(e) && c && !visible(c); }).map(function (e) { return [clean(e.textContent), e]; });
		},
		// the button in the header of a table that opens the dialog of its columns, and what is in this dialog
		columnsdialog: function () {
			return inTables(function (t) { return own(t, '[onclick*="TableColumnsDialog.show()"]')[0]; });
		},
		// the button beside a field of an eCRF that opens its history
		audit: function () {
			return all('button[onclick*="AuditTrail("]').filter(function (e) { return visible(e) && !e.disabled; }).slice(0, 1).map(function (e) { return ['first', e]; });
		},
		columnbox: function () {
			var d = openDialogs().pop();
			return (d ? all('label[for]', d) : []).filter(visible).map(function (l) {
				return [clean(l.textContent), (document.getElementById(l.htmlFor) || document.getElementById(l.htmlFor.replace(/_input$/, ''))).closest('tr').querySelector(A.checkbox())];
			});
		},
		columnsbutton: function () {
			var d = openDialogs().pop();
			return (d ? all('button[id]', d) : []).filter(visible).map(function (b) { return [(/:(update|restore)\w+$/.exec(b.id) || [])[1], b]; }).filter(function (x) { return x[0]; });
		},
		close: function () {
			var d = openDialogs().pop();
			if (!d) {
				return [];
			}
			var x = all(A.dialogClose(), d).filter(visible)[0] || all('button', d).filter(function (b) { return visible(b) && /^(cancel|no|close)$/i.test(clean(b.textContent)); })[0];
			return x ? [['close', x]] : [];
		}
	};
	// the elements of a kind. A component without an id gets one from JSF (j_idt1348), another one in every version: named by its label or number instead
	function entries(kind) {
		var count = {};
		return kinds[kind]().map(function (e) {
			var key = e[0].replace(/j_idt\d+/g, '_');
			if (/(^|:)_$/.test(e[0].replace(/j_idt\d+/g, '_')) && key !== e[0]) {
				var label = kind === 'button' ? clean((e[1].parentElement.querySelector('button') || e[1]).textContent) : '';
				count[key] = (count[key] || 0) + 1;
				key = key.replace(/_$/, '') + (label ? '"' + label + '"' : /:\d+:/.test(key) ? '_' : 'no ' + count[key]);
			}
			return [key, e[1]];
		});
	}

	// one of each: rows and repeated blocks have the same id with another number
	function unique(list) {
		var seen = {};
		return list.filter(function (e) {
			var k = e[0].replace(/:\d+(?=:|$)/g, ':#');
			return !seen[k] && (seen[k] = true);
		});
	}

	function messages() {
		return top(all(A.errors()).filter(visible)).map(function (e) { return clean(e.innerText); }).filter(Boolean);
	}

	return {
		busy: function () { return document.body ? A.busy() : 'loading'; },
		list: function (kind) { return unique(entries(kind)).map(function (e) { return e[0]; }); },
		// scrolls to it; where to click, and what covers it there
		point: function (kind, key) {
			var e = (entries(kind).filter(function (x) { return x[0] === key; })[0] || [])[1];
			if (!e) {
				return null;
			}
			e.scrollIntoView({ block: 'center', inline: 'center', behavior: 'instant' });
			var r = e.getBoundingClientRect(), x = r.left + r.width / 2, y = r.top + r.height / 2;
			if (kind === 'event') {
				// where it starts, others can cover the rest
				x = r.left + 15;
				y = r.top + 8;
			}
			if (e.tagName === 'TH') {
				// the title, not the filter below it
				var range = document.createRange(), w = document.createTreeWalker(e, NodeFilter.SHOW_TEXT, function (n) { return clean(n.data) && n.parentElement.checkVisibility() ? 1 : 2; });
				if (w.nextNode()) {
					range.selectNodeContents(w.currentNode);
					var q = range.getClientRects()[0];
					if (q) {
						x = q.left + q.width / 2;
						y = q.top + q.height / 2;
					}
				}
			}
			var hit = document.elementFromPoint(x, y);
			var ok = hit && (e.contains(hit) || hit.contains(e) || (e.parentElement && e.parentElement.contains(hit) && hit.tagName !== 'BUTTON'));
			return { x: x, y: y, covered: ok ? null : hit ? hit.tagName + ' ' + (hit.id || hit.className) : 'outside of the page' };
		},
		// puts the cursor into a field and selects its text
		field: function (id) {
			var e = document.getElementById(id + '_input') || document.getElementById(id);
			if (!e || !visible(e) || e.disabled) {
				return false;
			}
			e.scrollIntoView({ block: 'center', behavior: 'instant' });
			e.focus();
			e.select();
			return true;
		},
		focus: function (kind, key) {
			var f = entries(kind).filter(function (x) { return x[0] === key; })[0];
			if (!f) {
				return false;
			}
			f[1].scrollIntoView({ block: 'center', behavior: 'instant' });
			f[1].focus();
			f[1].select();
			return true;
		},
		tabOpen: function (key) {
			return entries('tab').some(function (x) { var e = x[0] === key && document.getElementById(tabId(x[1])); return !!e && visible(e); });
		},
		dialogs: function () { return openDialogs().length; },
		// what a table shows, or null if it is not there
		table: function (key) {
			var t = (kinds.table().filter(function (x) { return x[0] === key; })[0] || [])[1];
			if (!t) {
				return null;
			}
			var cols = columns(t), count = own(t, '.ctsms-datatable-row-count')[0], current = own(t, A.currentPage())[0], perPage = own(t, A.rowsPerPage())[0];
			return {
				columns: cols.map(function (c) { return c[0]; }),
				sortable: cols.filter(function (c) { return c[1].matches(A.sortable()); }).map(function (c) { return c[0]; }),
				texts: cols.filter(function (c) { return textFilter(c[1]); }).map(function (c) { return c[0]; }),
				filters: cols.filter(function (c) { return filterMenu(c[1]); }).map(function (c) { return c[0]; }),
				menus: cols.filter(function (c) { return headerMenu(c[1]); }).map(function (c) { return c[0]; }),
				sorted: cols.map(function (c) { return [c[0], A.sorted(c[1])]; }).filter(function (c) { return c[1]; }),
				// more than one header row: the cells belong to several titles
				simple: !cols.some(function (c) { return c[1].parentElement !== cols[0][1].parentElement || c[1].colSpan > 1; }),
				rows: own(t, A.rows()).map(function (r) { return Array.prototype.filter.call(r.cells, visible).map(cell); }),
				keys: own(t, A.rows()).map(function (r) { return r.getAttribute('data-rk'); }),
				count: count ? clean(count.textContent) : null,
				page: current ? clean(current.textContent) : null,
				// two paginators can show the same
				pages: own(t, A.pages()).reduce(function (n, e) { return Math.max(n, +clean(e.textContent)); }, 0),
				perPage: perPage ? perPage.value : null,
				perPageChoices: perPage ? Array.prototype.map.call(perPage.options, function (o) { return o.value; }) : []
			};
		},
		// the choices of a select of the browser (filter of a column until 3.3.1), null if the menu is another component
		choices: function (kind, key) {
			var e = (entries(kind).filter(function (x) { return x[0] === key; })[0] || [])[1];
			return e && e.tagName === 'SELECT' ? Array.prototype.map.call(e.options, function (o) { return option(o.text); }) : null;
		},
		// headless browsers have no list to click: the choice is made like the browser does it, value first, then the event
		choose: function (kind, key, n) {
			var e = kind === 'perpage' ? own(kinds.table().filter(function (x) { return x[0] === key; })[0][1], A.rowsPerPage())[0] : entries(kind).filter(function (x) { return x[0] === key; })[0][1];
			e.focus();
			e.selectedIndex = n;
			e.dispatchEvent(new Event('change', { bubbles: true }));
		},
		messages: function () { return messages(); },
		text: function (kind, key) { return clean(entries(kind).filter(function (x) { return x[0] === key; })[0][1].textContent); },
		path: function () { return location.pathname; },
		checked: function (label) {
			var b = kinds.columnbox().filter(function (x) { return x[0] === label; })[0][1];
			return b.closest('tr').querySelector('input[type="checkbox"]').checked;
		},
		// whether a row of the table is shown as selected
		selected: function (id) {
			return all(A.tables()).some(function (t) { return t.id === id && own(t, A.rows()).some(function (r) { return r.matches(A.rowSelected()); }); });
		},
		expanded: function () { return all(A.expandedRow()).filter(visible).length; },
		// the overlay a click opened
		overlay: function (kind, key) {
			var opener = kind === 'menu' && entries(kind).filter(function (x) { return x[0] === key; })[0];
			var panel = opener ? document.getElementById(opener[1].closest('[id]').id + '_panel') : all(kind === 'date' ? A.datePanel() : kind === 'autocomplete' ? A.autocompletePanel() : A.menus()).filter(visible).pop();
			if (!panel || !visible(panel)) {
				return null;
			}
			if (kind === 'date') {
				return ['days ' + all('td a', panel).filter(visible).length];
			}
			if (kind === 'menu') {
				return all(A.selectItem(), panel).map(function (e) { return clean(e.textContent); });
			}
			return all('li, tr', panel).filter(visible).map(function (e) { return clean(e.textContent); }).filter(Boolean);
		},
		state: function () {
			var ids = {};
			all('[id]').forEach(function (e) {
				// without an id of its own; within such a container the component counts
				if (!/j_idt\d+[^:]*$/.test(e.id)) {
					ids[e.id.replace(/j_idt\d+/g, '_').replace(/:\d+(?=:|$)/g, ':#')] = true;
				}
			});
			return {
				url: location.pathname + location.search, title: document.title, text: texts(document.body),
				// texts next to an icon, e.g. the counters of the eCRF status: not in the text, as the baseline of 3.3.1 took them for a part of the icon
				icons: [].concat.apply([], all('.ctsms-list-ui-icon').filter(visible).map(texts)), values: values(), ids: Object.keys(ids).sort(),
				messages: messages(),
				version: A.version()
			};
		}
	};
})();
