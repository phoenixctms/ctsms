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
