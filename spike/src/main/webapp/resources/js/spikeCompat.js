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
