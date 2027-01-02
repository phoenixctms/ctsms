// Everything of the page walk that depends on the PrimeFaces version. Loaded into every page before collect.js.
// Another version changes this file only: add or correct a generation below; see "What another version needs" in README.md.
window.pagewalkAdapter = (function () {
	'use strict';
	// p: prefix of the CSS classes of PrimeFaces; the rest: selectors that are more than prefix + name
	var generations = {
		// 3.3.1 has no PrimeFaces.VERSION
		'3': {
			p: 'ui-',
			datePanel: '#ui-datepicker-div',
			dateTrigger: '.ui-datepicker-trigger',
			rowToggler: '.ui-row-toggler',
			expandedRow: '.ui-expanded-row-content',
			menuTrigger: '.ui-splitbutton > button:last-of-type, .ui-splitbutton-menubutton, .ui-menubutton > button',
			calendarButtons: { next: 'next', month: 'month', agendaDay: 'agendaDay', today: 'today' },
			filterMenu: 'th select.ui-column-filter',
			sorted: { ascending: '.ui-sortable-column-icon.ui-icon-triangle-1-n', descending: '.ui-sortable-column-icon.ui-icon-triangle-1-s' },
			flags: { yes: '.ui-icon-check', no: '.ui-icon-cancel' }
		},
		'17': {
			p: 'p-',
			datePanel: '.p-datepicker-panel',
			dateTrigger: '.p-datepicker-trigger',
			rowToggler: '.p-row-toggler',
			expandedRow: '.p-expanded-row-content',
			menuTrigger: '.p-splitbutton-menubutton, .p-menubutton > button, button.p-menubutton',
			calendarButtons: { next: 'next', month: 'dayGridMonth', agendaDay: 'timeGridDay', today: 'today' },
			filterMenu: 'th .p-column-customfilter .p-selectonemenu',
			sorted: { ascending: '.p-sortable-column-icon.p-datatable-sort-asc-icon', descending: '.p-sortable-column-icon.p-datatable-sort-desc-icon' },
			flags: { yes: '.pi-check', no: '.pi-ban' }
		}
	};

	function version() {
		return window.PrimeFaces ? String(window.PrimeFaces.VERSION || '3.3.1') : null;
	}

	function generation() {
		var major = parseInt(version() || '3', 10);
		return generations[major >= 17 ? '17' : '3'];
	}

	// selector with the class prefix of this version: "%datatable th" -> ".ui-datatable th"
	function s(selector) {
		return selector.replace(/%/g, '.' + generation().p);
	}

	return {
		version: version,
		// why the page is not at rest (an ajax request of PrimeFaces or jQuery is open, an animation runs), or null
		busy: function () {
			var pf = window.PrimeFaces, jq = window.jQuery;
			if (document.readyState !== 'complete') {
				return 'loading';
			}
			if (pf && pf.ajax && pf.ajax.Queue && pf.ajax.Queue.isEmpty && !pf.ajax.Queue.isEmpty()) {
				return 'ajax queue of PrimeFaces';
			}
			if (pf && pf.debounceTimer) {
				return 'request of PrimeFaces that waits for more input';
			}
			if (jq && jq.active) {
				return 'request of jQuery';
			}
			// 17: the transition of a menu starts a frame after its class is set; a timeline is hidden until its first drawing
			if ([].some.call(document.querySelectorAll('.p-connected-overlay-enter,.p-connected-overlay-enter-active,.p-connected-overlay-exit,.p-connected-overlay-exit-active'), function (e) { return e.checkVisibility(); })) {
				return 'menu that opens or closes';
			}
			if ([].some.call(document.querySelectorAll('.vis-timeline'), function (e) { return e.style.visibility === 'hidden' && e.parentElement.checkVisibility({ visibilityProperty: true }); })) {
				return 'timeline that is not drawn yet';
			}
			var animated = jq ? jq.timers.map(function (t) { return t.elem; }) : [];
			document.getAnimations().forEach(function (a) {
				if (a.playState === 'running' && a.effect && a.effect.getComputedTiming().endTime !== Infinity) {
					animated.push(a.effect.target);
				}
			});
			return animated.length ? 'animation of ' + animated.map(function (e) { return e && (e.id || e.className) || '?'; }).join(', ') : null;
		},
		// error messages: of PrimeFaces and of the includes errorMessage.xhtml and summaryErrorMessage.xhtml
		errors: function () {
			return ['message', 'messages', 'growl'].map(function (c) {
				var q = generation().p + c;
				return '[class~="' + q + '-error"],[class~="' + q + '-fatal"]';
			}).join(',') + ',[class~="ui-message-error"],[class~="ui-messages-error"]';
		},
		// text which is no content: icon texts, the options and filters of menus, paginators, loading indicators
		noise: function () {
			return s('%selectonemenu-items-wrapper, %selectonemenu-panel, %paginator, %autocomplete-panel, %datepicker, %datepicker-panel, %tooltip, %button-icon-only, %icon, %blockui, %hidden-accessible, %helper-hidden-accessible, %sr-only, %rating, .qtip, .ctsms-list-ui-icon');
		},
		tabHeaders: function () { return s('%tabs-nav > li'); },
		tabDisabled: function () { return s('%state-disabled'); },
		tables: function () { return s('%datatable, %treetable'); },
		sortable: function () { return s('th%sortable-column'); },
		columnFilter: function () { return s('th input%column-filter, th %column-filter input'); },
		// columns pass: the menu that filters a column (a select of the browser until 3.3.1), and how a header shows the order: "ascending", "descending" or null
		filterMenu: function () { return generation().filterMenu; },
		sorted: function (th) {
			var marks = generation().sorted;
			return Object.keys(marks).filter(function (m) { return th.querySelector(marks[m]); })[0] || null;
		},
		// the icon of a boolean value in a cell
		flag: function (e) {
			var flags = generation().flags;
			return Object.keys(flags).filter(function (f) { return e.matches(flags[f]); })[0] || null;
		},
		pageButtons: function () {
			return { first: s('%paginator-first:not(%state-disabled)'), next: s('%paginator-next:not(%state-disabled)'), last: s('%paginator-last:not(%state-disabled)') };
		},
		currentPage: function () { return s('%paginator-page%state-active'); },
		pages: function () { return s('%paginator-page'); },
		rowsPerPage: function () { return s('select%paginator-rpp-options'); },
		// the title and the paginator of a table are cells of its header until 3.3.1
		columnHeader: function () { return s('thead th:not(%datatable-header):not(%paginator)'); },
		fieldsetContent: function () { return s('%fieldset-content'); },
		nextPage: function () { return s('%paginator-next:not(%state-disabled)'); },
		// controls within a component: rows per page, filter of a column, hidden value of an autocomplete, radio buttons behind a button group; in 17 with generated ids
		inner: function (e) { return /_rppDD|_jtp/.test(e.id + ' ' + e.name) || /[_:]filter$|_hinput$/.test(e.id) || !!e.closest(s('%selectonebutton')); },
		// marks the found part of a suggestion
		found: function () { return s('%autocomplete-query'); },
		calendarButton: function (name) { return '.fc-button-' + generation().calendarButtons[name] + ', .fc-' + generation().calendarButtons[name] + '-button'; },
		rowSelected: function () { return s('%state-highlight, [aria-selected="true"]'); },
		rowToggler: function () { return generation().rowToggler; },
		checkbox: function () { return s('%chkbox-box'); },
		expandedRow: function () { return generation().expandedRow; },
		rows: function () { return s('tbody%datatable-data > tr:not(%datatable-empty-message):not(%expanded-row-content), tbody%treetable-data > tr'); },
		dialogs: function () { return s('%dialog, %confirm-dialog, %confirmdialog'); },
		dialogClose: function () { return s('%dialog-titlebar-close'); },
		dateTrigger: function () { return generation().dateTrigger; },
		datePanel: function () { return generation().datePanel; },
		autocompletes: function () { return s('%autocomplete input[id$="_input"]'); },
		autocompletePanel: function () { return s('%autocomplete-panel'); },
		selects: function () { return s('%selectonemenu'); },
		selectTrigger: function () { return s('%selectonemenu-trigger'); },
		selectPanel: function () { return s('%selectonemenu-panel'); },
		selectItem: function () { return s('%selectonemenu-item, %selectonemenu-row'); },
		legends: function () { return s('%fieldset-toggleable > legend'); },
		menuTriggers: function () { return generation().menuTrigger; },
		menus: function () { return s('%menu, %menu-list, %tieredmenu'); },
		submenus: function () { return s('%menubar > ul > li%menu-parent, %menubar %menubar-root-list > li%menu-parent, %menubar > ul > li%menuitem:has(ul)'); }
	};
})();
