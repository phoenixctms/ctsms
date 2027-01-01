// SPIKE: what primefacesOverrides.js and the old PrimeFaces gave our own scripts, on PrimeFaces 17
var highlightDelay = 2000;
(function () {
	// widgetVar as global variable (foo.show() instead of PF('foo').show())
	var known = PrimeFaces.components;
	PrimeFaces.components = new Proxy(known, {
		set: function (target, name, widget) {
			target[name] = widget;
			if (name.indexOf('pf_') !== 0) window[name] = widget;
			return true;
		}
	});
	// the old names of the ajax functions
	PrimeFaces.ajax.AjaxUtils = PrimeFaces.ajax.Utils;
	if (!PrimeFaces.ajax.AjaxUtils.send) PrimeFaces.ajax.AjaxUtils.send = function (cfg) { PrimeFaces.ajax.Request.send(cfg); };
	PrimeFaces.ajax.AjaxRequest = function (cfg, ext) { return PrimeFaces.ajax.Request.handle(cfg, ext); };
	PrimeFaces.clearSelection = function () { window.getSelection().removeAllRanges(); };
})();
// a select as column filter: the data table filters on the change of the field of the filter facet
function ctsmsFilter(element) {
	var table = jQuery(element).closest('.p-datatable').attr('id');
	Object.values(PrimeFaces.components).forEach(function (w) { if (w.id === table) w.filter(); });
}
function _highlightText() {}
function addHiddenContainerOnshowHandler(jq, handler) { handler(); }
// own methods on PrimeFaces widgets that common.js, trial.js, fieldCalculation.js ... call
(function () {
	function add(name, methods) {
		var c = PrimeFaces.component[name];
		if (!c) { console.warn('SPIKE no component ' + name); return; }
		Object.keys(methods).forEach(function (m) { if (!Object.prototype.hasOwnProperty.call(c.prototype, m)) c.prototype[m] = methods[m]; });
	}
	function tab(w, index) { return index != null && index >= 0 && index < w.getLength() ? w.navContainer.children('li').eq(index) : jQuery(); }
	add('TabView', {
		setTabTitle: function (index, title) { var t = tab(this, index).find('a').first(), s = t.find('.p-tabview-title'); (s.length ? s : t).text(title); },
		getTabTitle: function (index) { return tab(this, index).text(); },
		emphasizeTab: function (index, emphasize) { tab(this, index).toggleClass('ctsms-tabtitle-emphasized', !!emphasize).toggleClass('ctsms-tabtitle', !emphasize); }
	});
	add('Dialog', { getTitle: function () { return this.titlebar.children().first().text(); }, setTitle: function (t) { this.titlebar.children().first().text(t); } });
	function text() { return { getValue: function () { return this.jq.is(':input') ? this.jq.val() : this.jq.find(':input').first().val(); }, setValue: function (v) { (this.jq.is(':input') ? this.jq : this.jq.find(':input').first()).val(v); } }; }
	['InputText', 'InputTextarea', 'Password', 'AutoComplete'].forEach(function (n) { add(n, text()); });
	add('SelectBooleanCheckbox', { getValue: function () { return this.input.is(':checked'); }, setValue: function (v) { if (v) this.check(true); else this.uncheck(true); } });
	var one = function (v) { return Array.isArray(v) ? (v.length ? v[0] : null) : v; };
	add('SelectOneMenu', { getValue: function () { return this.getSelectedValue(); }, setValue: function (v) { v = one(v); this.selectValue(v == null ? '' : String(v)); } });
	add('SelectOneRadio', {
		getValue: function () { return this.jq.find('input:radio:checked').val(); },
		setValue: function (v) { v = one(v); this.jq.find('input:radio').each(function () { this.checked = v != null && v !== '' && this.value == v; jQuery(this).closest('.p-radiobutton').toggleClass('p-radiobutton-checked', this.checked); }); }
	});
	add('SelectManyCheckbox', {
		getValue: function () { return this.jq.find('input:checkbox:checked').map(function () { return this.value; }).get(); },
		setValue: function (v) { v = (v || []).map(String); this.jq.find('input:checkbox').each(function () { this.checked = v.indexOf(this.value) >= 0; jQuery(this).closest('.p-checkbox').toggleClass('p-checkbox-checked', this.checked); }); }
	});
})();
// gone in the jQuery of PrimeFaces 17
jQuery.trim = jQuery.trim || function (s) { return s == null ? '' : String(s).trim(); };
jQuery.isArray = jQuery.isArray || Array.isArray;
jQuery.parseJSON = jQuery.parseJSON || JSON.parse;
jQuery.isFunction = jQuery.isFunction || function (f) { return typeof f === 'function'; };
jQuery.now = jQuery.now || Date.now;
jQuery.type = jQuery.type || function (o) { return o === null ? 'null' : Object.prototype.toString.call(o).slice(8, -1).toLowerCase(); };
jQuery.isNumeric = jQuery.isNumeric || function (o) { return (typeof o === 'number' || typeof o === 'string') && !isNaN(o - parseFloat(o)); };
jQuery.browser = jQuery.browser || {};
