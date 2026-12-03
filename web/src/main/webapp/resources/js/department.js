var oldDepartmentTabIndex = 0;

function handleDepartmentTabChange(index) {

	switch (index) {
	case 0:

		switch (oldDepartmentTabIndex) {
		case 0:
			break;
		case 7:
			changeDepartmentByJournalEntry();
			break;
		default:
			// the name may have changed (L10n tab), and the journal count
			refreshDepartment();
			break;
		}

		break;

	case 1:
		changeDepartmentPassword();
		break;

	case 2:
		changeDepartmentL10n();
		break;

	case 3:
		changeDepartmentTrustedHosts();
		break;

	case 4:
		changeDepartmentSignupSettings();
		break;

	case 5:
		changeDepartmentAssociations();
		break;

	case 6:
		changeDepartmentJob();
		break;

	case 7:
		changeDepartmentJournalEntry();
		break;

	default:
		break;
	}
	oldDepartmentTabIndex = index;
	storeTabIndexParam(index);
	return true;

}

function handleDepartmentChanged(xhr, status, args) {

	if (_testFlag(args, AJAX_OPERATION_SUCCESS) && _testPropertyExists(args, AJAX_WINDOW_TITLE_BASE64) && _testPropertyExists(args, AJAX_ROOT_ENTITY_CREATED)
	        && _testPropertyExists(args, AJAX_WINDOW_NAME)) {
		window.name = args[AJAX_WINDOW_NAME];
		enableTabs(departmentTabView, 1, args[AJAX_ROOT_ENTITY_CREATED]);
		handleUpdateDepartmentTabTitles(xhr, status, args);
		var title = decodeBase64(args[AJAX_WINDOW_TITLE_BASE64]);
		document.title = title;
		setText(HEADLINE_ID, title);
		updateDepartmentEntityMenuBar();
	}

}

function handleDepartmentPasswordChanged(xhr, status, args) {

	handleUpdateDepartmentTabTitles(xhr, status, args);

}

function handleUpdateDepartmentTabTitles(xhr, status, args) {

	if (_testPropertyExists(args, AJAX_OPERATION_SUCCESS) && _testPropertyExists(args, AJAX_ROOT_ENTITY_CREATED)) {
		departmentTabView.emphasizeTab(reverseTabIndex(0), _testFlag(args, AJAX_OPERATION_SUCCESS) && !args[AJAX_ROOT_ENTITY_CREATED]);
	}

	if (_testPropertyExists(args, AJAX_DEPARTMENT_JOB_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_DEPARTMENT_JOB_COUNT)) {
		departmentTabView.setTabTitle(reverseTabIndex(6), decodeBase64(args[AJAX_DEPARTMENT_JOB_TAB_TITLE_BASE64]));
		departmentTabView.emphasizeTab(reverseTabIndex(6), args[AJAX_DEPARTMENT_JOB_COUNT] == 0);
	}

	if (_testPropertyExists(args, AJAX_DEPARTMENT_JOURNAL_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_DEPARTMENT_JOURNAL_ENTRY_COUNT)) {
		departmentTabView.setTabTitle(reverseTabIndex(7), decodeBase64(args[AJAX_DEPARTMENT_JOURNAL_TAB_TITLE_BASE64]));
		departmentTabView.emphasizeTab(reverseTabIndex(7), args[AJAX_DEPARTMENT_JOURNAL_ENTRY_COUNT] == 0);
	}

}

// the signup settings editor: Ctrl-Space suggests the keys Signup understands at the cursor (the keys of the template,
// by their parent path, and the keys whose children are names, see DepartmentSignupSettingsBean.getHintsJson)
var signupSettingsKeyHints = {
	keys : {},
	namedChildren : []
};

// a line without its comment mark ("#key:" of the template counts like "key:"), its indent and its key
function _parseSignupSettingsLine(text) {
	var match = /^#?( *)([A-Za-z0-9_]+)\s*:/.exec(text);
	return match ? {
		indent : match[1].length,
		key : match[2]
	} : null;
}

// the parent path of a line ("" at the top level, e.g. "*" in a site), from the key lines above it
function _getSignupSettingsParentPath(cm, lineNumber, indent) {
	var path = [];
	for (var i = lineNumber - 1; i >= 0 && indent > 0; i--) {
		var line = _parseSignupSettingsLine(cm.getLine(i));
		if (line != null && line.indent < indent) {
			path.unshift(line.key);
			indent = line.indent;
		}
	}
	for (var j = 0; j < path.length; j++) {
		if (signupSettingsKeyHints.namedChildren.indexOf(j > 0 ? path[j - 1] : "") >= 0) {
			path[j] = "*";
		}
	}
	return path.join(".");
}

function signupSettingsHint(cm) {
	var cursor = cm.getCursor();
	var before = cm.getLine(cursor.line).substring(0, cursor.ch);
	var match = /^(#?)( *)([A-Za-z0-9_]*)$/.exec(before);
	if (match == null) {
		return null; // not at a key
	}
	var keys = signupSettingsKeyHints.keys[_getSignupSettingsParentPath(cm, cursor.line, match[2].length)];
	if (keys == null) {
		return null;
	}
	var list = filterHintNames(keys, match[3]);
	if (list.length == 0) {
		return null;
	}
	for (var i = 0; i < list.length; i++) {
		list[i] = list[i] + ": ";
	}
	// a colon after the cursor (e.g. completing an existing key) is replaced, not doubled:
	var after = /^[A-Za-z0-9_]*\s*:[ ]?/.exec(cm.getLine(cursor.line).substring(cursor.ch));
	return {
		list : list,
		from : {
			line : cursor.line,
			ch : match[1].length + match[2].length
		},
		to : {
			line : cursor.line,
			ch : cursor.ch + (after ? after[0].length : 0)
		}
	};
}

// Ctrl-Space
function showSignupSettingsHint(cm) {
	showCodeMirrorHint(cm, signupSettingsHint);
}
