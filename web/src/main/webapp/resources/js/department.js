var oldDepartmentTabIndex = 0;

function handleDepartmentTabChange(index) {

	switch (index) {
	case 0:

		switch (oldDepartmentTabIndex) {
		case 0:
			break;
		case 9:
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
		changeDepartmentSettings();
		break;

	case 6:
		changeDepartmentAssociations();
		break;

	case 7:
		changeDepartmentJob();
		break;

	case 8:
		changeDepartmentFile();
		break;

	case 9:
		changeDepartmentJournalEntry();
		break;

	default:
		break;
	}
	oldDepartmentTabIndex = index;
	storeTabIndexParam(index);
	return true;

}

// the activity diagrams of the summaries are loaded when their tab is opened
function handleDepartmentAssociationTabShow(panel) {

	if (panel.find('#activity_diagram_tabs').length > 0) {
		changeDepartmentActivity();
	}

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

	if (_testPropertyExists(args, AJAX_DEPARTMENT_FILE_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_DEPARTMENT_FILE_COUNT)) {
		departmentTabView.setTabTitle(reverseTabIndex(8), decodeBase64(args[AJAX_DEPARTMENT_FILE_TAB_TITLE_BASE64]));
		departmentTabView.emphasizeTab(reverseTabIndex(8), args[AJAX_DEPARTMENT_FILE_COUNT] == 0);
	}

	if (_testPropertyExists(args, AJAX_DEPARTMENT_JOB_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_DEPARTMENT_JOB_COUNT)) {
		departmentTabView.setTabTitle(reverseTabIndex(7), decodeBase64(args[AJAX_DEPARTMENT_JOB_TAB_TITLE_BASE64]));
		departmentTabView.emphasizeTab(reverseTabIndex(7), args[AJAX_DEPARTMENT_JOB_COUNT] == 0);
	}

	if (_testPropertyExists(args, AJAX_DEPARTMENT_JOURNAL_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_DEPARTMENT_JOURNAL_ENTRY_COUNT)) {
		departmentTabView.setTabTitle(reverseTabIndex(9), decodeBase64(args[AJAX_DEPARTMENT_JOURNAL_TAB_TITLE_BASE64]));
		departmentTabView.emphasizeTab(reverseTabIndex(9), args[AJAX_DEPARTMENT_JOURNAL_ENTRY_COUNT] == 0);
	}

}

// the signup settings editor: Ctrl-Space suggests the keys Signup understands at the cursor (the keys of the template,
// by their parent path, and the keys whose children are names, see DepartmentSignupSettingsBean.getHintsJson)
var signupSettingsKeyHints = {
	keys : {},
	namedChildren : []
};

// the site keys of the Signup web app's settings.yml, as it reported them (DepartmentSignupSettingsBean.getReportedSitesJson):
// suggested at the top level
var signupSettingsReportedSites = [];

// a line without its comment mark ("#key:" of the template counts like "key:"), its indent and its key (a site key may be
// quoted, e.g. '00_mysite')
function _parseSignupSettingsLine(text) {
	var match = /^#?( *)(?:'((?:[^']|'')+)'|"([^"]+)"|([A-Za-z0-9_.-]+))\s*:/.exec(text);
	if (match == null) {
		// an unquoted key with other characters (spaces, umlauts), not in comments
		match = /^( *)([^\s'"#-][^:#]*?)\s*:(?:\s|$)/.exec(text);
		return match ? {
			indent : match[1].length,
			key : match[2]
		} : null;
	}
	return {
		indent : match[1].length,
		key : match[2] != null ? match[2].replace(/''/g, "'") : (match[3] != null ? match[3] : match[4])
	};
}

// a site key as YAML key: quoted unless a plain name (a leading digit could make it a number)
function _quoteSignupSettingsSite(site) {
	return /^[A-Za-z_][A-Za-z0-9_]*$/.test(site) ? site : "'" + site.replace(/'/g, "''") + "'";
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
	// a key, or a quoted key (any characters) whose quote is still open
	var match = /^(#?)( *)(?:(')([^']*)|(")([^"]*)|([A-Za-z0-9_.-]*))$/.exec(before);
	if (match == null) {
		return null; // not at a key
	}
	var quote = match[3] || match[5] || "";
	var prefix = match[4] || match[6] || match[7] || "";
	var parentPath = _getSignupSettingsParentPath(cm, cursor.line, match[2].length);
	var sites = parentPath == "";
	var keys = sites ? signupSettingsReportedSites : signupSettingsKeyHints.keys[parentPath];
	if (keys == null) {
		return null;
	}
	var list = filterHintNames(keys, prefix);
	if (list.length == 0) {
		return null;
	}
	for (var i = 0; i < list.length; i++) {
		list[i] = (sites ? _quoteSignupSettingsSite(list[i]) : list[i]) + ": ";
	}
	// the rest of the key with its closing quote and colon after the cursor (e.g. completing an existing key) is replaced,
	// not doubled; a quoted key may have no colon yet:
	var after = (quote ? new RegExp("^[^" + quote + "]*" + quote + "(\\s*:[ ]?)?") : /^[A-Za-z0-9_.-]*\s*:[ ]?/).exec(cm.getLine(cursor.line).substring(cursor.ch));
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

// the keys a site can set in the picked bundle, the keys among them that take a file, and the files of the site as values
// of such a key (see DepartmentSettingsBean.getHintsJson)
var departmentSettingsHints = {
    keys : [],
    fileKeys : [],
    files : []
};

// suggestions of the site settings editor (.properties text): the keys at the start of a line, and the files of the site
// as the value of a key that takes a file
function departmentSettingsHint(cm) {
	var cursor = cm.getCursor();
	var line = cm.getLine(cursor.line);
	var before = line.substring(0, cursor.ch);
	var match = /^(\s*)([A-Za-z0-9_.-]*)$/.exec(before);
	var list;
	if (match != null) {
		list = filterHintNames(departmentSettingsHints.keys, match[2]);
		if (list.length == 0) {
			return null;
		}
		for (var i = 0; i < list.length; i++) {
			list[i] = list[i] + "=";
		}
		// the rest of the key with its separator after the cursor (e.g. completing an existing key) is replaced, not doubled:
		var after = /^[A-Za-z0-9_.-]*[ \t]*[=:]?[ \t]*/.exec(line.substring(cursor.ch));
		return {
		    list : list,
		    from : {
		        line : cursor.line,
		        ch : match[1].length
		    },
		    to : {
		        line : cursor.line,
		        ch : cursor.ch + (after ? after[0].length : 0)
		    }
		};
	}
	match = /^(\s*([A-Za-z0-9_.-]+)[ \t]*[=:][ \t]*)(.*)$/.exec(before);
	if (match == null || departmentSettingsHints.fileKeys.indexOf(match[2]) < 0) {
		return null; // neither at a key nor at the value of a key that takes a file
	}
	list = filterHintNames(departmentSettingsHints.files, match[3]);
	if (list.length == 0) {
		// "file:" alone lists all files, also if typed in part
		list = "file:".indexOf(match[3].toLowerCase()) == 0 ? departmentSettingsHints.files.slice() : [];
		if (list.length == 0) {
			return null;
		}
	}
	// the whole value is replaced:
	return {
	    list : list,
	    from : {
	        line : cursor.line,
	        ch : match[1].length
	    },
	    to : {
	        line : cursor.line,
	        ch : line.length
	    }
	};
}

// Ctrl-Space
function showDepartmentSettingsHint(cm) {
	showCodeMirrorHint(cm, departmentSettingsHint);
}
