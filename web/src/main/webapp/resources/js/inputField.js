var oldInputFieldTabIndex = 0;

function handleInputFieldTabChange(index) {

	FieldCalculation.resetInputFieldVariables();
	switch (index) {
	case 0:

		switch (oldInputFieldTabIndex) {
		case 0:
			break;
		case 1:
			changeInputFieldBySelectionSetValue();
			break;
		case 2:
			changeInputFieldByUnit();
			break;
		case 6:
			changeInputFieldByJob();
			break;
		case 7:
			changeInputFieldByJournalEntry();
			break;
		default:
			break;
		}

		break;

	case 1:
		changeSelectionSetValue();
		break;

	case 2:
		changeInputFieldUnit();
		break;

	case 3:
		changeInputFieldL10n();
		break;

	case 4:
		changeDummy();
		break;

	case 5:
		changeInputFieldAssociation();
		break;

	case 6:
		changeInputFieldJob();
		break;

	case 7:
		changeInputFieldJournalEntry();
		break;

	default:
		break;
	}
	oldInputFieldTabIndex = index;
	storeTabIndexParam(index);
	return true;

}

function handleInputFieldChanged(xhr, status, args) {

	if (_testFlag(args, AJAX_OPERATION_SUCCESS) && _testPropertyExists(args, AJAX_WINDOW_TITLE_BASE64) && _testPropertyExists(args, AJAX_ROOT_ENTITY_CREATED)
	        && _testPropertyExists(args, AJAX_WINDOW_NAME)) {
		window.name = args[AJAX_WINDOW_NAME];
		enableTabs(inputFieldTabView, 1, args[AJAX_ROOT_ENTITY_CREATED]);
		handleUpdateInputFieldTabTitles(xhr, status, args);
		var title = decodeBase64(args[AJAX_WINDOW_TITLE_BASE64]);
		document.title = title;
		setText(HEADLINE_ID, title);
		updateInputFieldEntityMenuBar();
	}

}

function handleUpdateInputFieldTabTitles(xhr, status, args) {

	if (_testPropertyExists(args, AJAX_OPERATION_SUCCESS) && _testPropertyExists(args, AJAX_ROOT_ENTITY_CREATED)) {
		inputFieldTabView.emphasizeTab(reverseTabIndex(0), _testFlag(args, AJAX_OPERATION_SUCCESS) && !args[AJAX_ROOT_ENTITY_CREATED]);
	}

	if (_testPropertyExists(args, AJAX_SELECTION_SET_VALUE_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_SELECTION_SET_VALUE_COUNT)) {
		inputFieldTabView.setTabTitle(reverseTabIndex(1), decodeBase64(args[AJAX_SELECTION_SET_VALUE_TAB_TITLE_BASE64]));
		inputFieldTabView.emphasizeTab(reverseTabIndex(1), args[AJAX_SELECTION_SET_VALUE_COUNT] == 0);
	}

	if (_testPropertyExists(args, AJAX_INPUT_FIELD_UNIT_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_INPUT_FIELD_UNIT_COUNT)) {
		inputFieldTabView.setTabTitle(reverseTabIndex(2), decodeBase64(args[AJAX_INPUT_FIELD_UNIT_TAB_TITLE_BASE64]));
		inputFieldTabView.emphasizeTab(reverseTabIndex(2), args[AJAX_INPUT_FIELD_UNIT_COUNT] == 0);
	}

	if (_testPropertyExists(args, AJAX_INPUT_FIELD_JOB_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_INPUT_FIELD_JOB_COUNT)) {
		inputFieldTabView.setTabTitle(reverseTabIndex(6), decodeBase64(args[AJAX_INPUT_FIELD_JOB_TAB_TITLE_BASE64]));
		inputFieldTabView.emphasizeTab(reverseTabIndex(6), args[AJAX_INPUT_FIELD_JOB_COUNT] == 0);
	}
	
	if (_testPropertyExists(args, AJAX_INPUT_FIELD_JOURNAL_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_INPUT_FIELD_JOURNAL_ENTRY_COUNT)) {
		inputFieldTabView.setTabTitle(reverseTabIndex(7), decodeBase64(args[AJAX_INPUT_FIELD_JOURNAL_TAB_TITLE_BASE64]));
		inputFieldTabView.emphasizeTab(reverseTabIndex(7), args[AJAX_INPUT_FIELD_JOURNAL_ENTRY_COUNT] == 0);
	}

}

// sketch selection set values: the regions sketch and its JSON editor follow each other while editing

var SELECTION_SET_VALUE_REGIONS_JSON_DELAY = 300;
var SELECTION_SET_VALUE_REGIONS_JSON_MIN_HEIGHT = 120;
var SELECTION_SET_VALUE_REGIONS_JSON_MAX_HEIGHT = 300;

var selectionSetValueRegionsSyncing = false;
var selectionSetValueRegionsJsonTimer = null;

function _getSelectionSetValueRegionsSketch() {
	if (typeof selectionSetValueRegionsSketch !== "undefined" && selectionSetValueRegionsSketch) {
		return selectionSetValueRegionsSketch;
	}
	return null;
}

function _getSelectionSetValueRegionsJsonEditor() {
	if (typeof selectionSetValueRegionsJsonEditor !== "undefined" && selectionSetValueRegionsJsonEditor && selectionSetValueRegionsJsonEditor.instance) {
		return selectionSetValueRegionsJsonEditor.instance;
	}
	return null;
}

function _beautifySelectionSetValueRegionsJson(value) {
	if (value == null || value.length == 0) {
		return "";
	}
	try {
		return JSON.stringify(JSON.parse(value), null, 2);
	} catch (e) {
		return value;
	}
}

function handleSelectionSetValueRegionsSketchChange(sketchpad) {
	var editor = _getSelectionSetValueRegionsJsonEditor();
	if (selectionSetValueRegionsSyncing || editor == null) {
		return;
	}
	if (selectionSetValueRegionsJsonTimer != null) {
		// a drawing wins over pending JSON edits
		window.clearTimeout(selectionSetValueRegionsJsonTimer);
		selectionSetValueRegionsJsonTimer = null;
	}
	selectionSetValueRegionsSyncing = true;
	try {
		editor.setValue(_beautifySelectionSetValueRegionsJson(Sketch.getSketchValue(sketchpad)));
	} finally {
		selectionSetValueRegionsSyncing = false;
	}
}

// straight lines only, with all their coordinates: the parser of the sketch skips what it can't read
function _isSelectionSetValueRegionPath(path) {
	var tokenPattern = /[a-z]|[-+]?(?:\d+\.?\d*|\.\d+)(?:e[-+]?\d+)?/gi;
	if (path.replace(tokenPattern, "").replace(/[\s,]/g, "").length > 0) {
		return false;
	}
	var tokens = path.match(tokenPattern) || [];
	var i = 0;
	while (i < tokens.length) {
		var command = tokens[i++].toUpperCase();
		var count = 0;
		while (i < tokens.length && !/^[a-z]$/i.test(tokens[i])) {
			count++;
			i++;
		}
		if (command == "M" || command == "L") {
			if (count == 0 || count % 2 != 0) {
				return false;
			}
		} else if (command == "H" || command == "V") {
			if (count == 0) {
				return false;
			}
		} else if (command != "Z" || count > 0) {
			return false;
		}
	}
	return true;
}

// the strokes of the JSON text, or null if it is incomplete or the sketch can't show it
function _parseSelectionSetValueRegionsJson(text) {
	text = jQuery.trim(text);
	if (text.length == 0) {
		return [];
	}
	var strokes;
	try {
		strokes = JSON.parse(text);
	} catch (e) {
		return null;
	}
	if (!jQuery.isArray(strokes)) {
		return null;
	}
	for (var i = 0; i < strokes.length; i++) {
		if (!jQuery.isPlainObject(strokes[i]) || typeof strokes[i].path !== "string" || !_isSelectionSetValueRegionPath(strokes[i].path)
				|| (strokes[i].type && strokes[i].type !== "path")) {
			return null;
		}
		// one area of straight lines, as the sketch draws them: only these are found when a drawing is checked for its region
		var path = Raphael.sketchpad.parsePath(strokes[i].path);
		if (path.length < 2 || path[0][0] != "M") {
			return null;
		}
		for (var j = 1; j < path.length; j++) {
			if (path[j][0] != "L" && (path[j][0] != "Z" || j < path.length - 1)) {
				return null;
			}
		}
	}
	return strokes;
}

function _applySelectionSetValueRegionsJson() {
	selectionSetValueRegionsJsonTimer = null;
	var sketchpad = _getSelectionSetValueRegionsSketch();
	var editor = _getSelectionSetValueRegionsJsonEditor();
	if (sketchpad == null || editor == null) {
		return false;
	}
	var strokes = _parseSelectionSetValueRegionsJson(editor.getValue());
	if (strokes == null) {
		return false; // still typing: keep the sketch as it is
	}
	var current = [];
	try {
		current = JSON.parse(Sketch.getSketchValue(sketchpad) || "[]");
	} catch (e) {
	}
	if (JSON.stringify(strokes) == JSON.stringify(current)) {
		return true; // only the formatting changed
	}
	selectionSetValueRegionsSyncing = true;
	try {
		if (strokes.length > 0) {
			sketchpad.strokes(strokes);
		} else {
			sketchpad.clear();
		}
	} finally {
		selectionSetValueRegionsSyncing = false;
	}
	return true;
}

// before saving: take over the last edits without waiting. Both show the same then, unless the JSON is not valid;
// the bean refuses to save in this case.
function flushSelectionSetValueRegionsJson() {
	if (selectionSetValueRegionsJsonTimer != null) {
		window.clearTimeout(selectionSetValueRegionsJsonTimer);
	}
	if (_applySelectionSetValueRegionsJson()) {
		handleSelectionSetValueRegionsSketchChange(_getSelectionSetValueRegionsSketch());
	}
}

function _handleSelectionSetValueRegionsJsonChange() {
	if (selectionSetValueRegionsSyncing) {
		return;
	}
	if (selectionSetValueRegionsJsonTimer != null) {
		window.clearTimeout(selectionSetValueRegionsJsonTimer);
	}
	selectionSetValueRegionsJsonTimer = window.setTimeout(_applySelectionSetValueRegionsJson, SELECTION_SET_VALUE_REGIONS_JSON_DELAY);
}

function initSelectionSetValueRegionsSync(attempt) {
	attempt = attempt || 0;
	if (attempt == 0 && selectionSetValueRegionsJsonTimer != null) {
		window.clearTimeout(selectionSetValueRegionsJsonTimer);
		selectionSetValueRegionsJsonTimer = null;
	}
	var sketchpad = _getSelectionSetValueRegionsSketch();
	var editor = _getSelectionSetValueRegionsJsonEditor();
	if (sketchpad == null || editor == null) {
		if (attempt < 40) {
			// the codeMirror widget may initialize after this script ran
			window.setTimeout(function() {
				initSelectionSetValueRegionsSync(attempt + 1);
			}, 50);
		}
		return;
	}
	if (!editor.selectionSetValueRegionsSync) {
		editor.selectionSetValueRegionsSync = true;
		// keep the widget's handler, which copies the text to the textarea that gets submitted
		var onChange = editor.getOption("onChange");
		editor.setOption("onChange", function() {
			if (onChange) {
				onChange.apply(this, arguments);
			}
			_handleSelectionSetValueRegionsJsonChange();
		});
	}
	// next to the drawing area, as high as it: the label stays on top, the space below it
	// takes the height of the sketch toolbar (the editor's frame is drawn by its table cell)
	var sketch = jQuery(PrimeFaces.escapeClientId(sketchpad.inputId())).parent();
	var pad = sketch.children(".sketchpad");
	var height = Math.min(SELECTION_SET_VALUE_REGIONS_JSON_MAX_HEIGHT, Math.max(SELECTION_SET_VALUE_REGIONS_JSON_MIN_HEIGHT, pad.outerHeight()));
	editor.getScrollerElement().style.height = height + "px";
	editor.refresh();
	var editorCell = jQuery(editor.getWrapperElement()).closest("td");
	var labelCell = editorCell.closest("tr").prev("tr").children("td").first();
	if (pad.length > 0 && labelCell.length > 0) {
		labelCell.css("padding-bottom", "");
		var offset = Math.round(pad.offset().top - editorCell.offset().top);
		labelCell.css("padding-bottom", Math.max(0, parseInt(labelCell.css("padding-bottom"), 10) + offset) + "px");
	}
}
