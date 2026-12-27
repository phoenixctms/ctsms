var oldUserTabIndex = 0;

function handleUserTabChange(index) {

	switch (index) {
	case 0:

		switch (oldUserTabIndex) {
		case 0:
			break;
		case 1:
			refreshUser();
			break;
		case 2:
			refreshUser();
			break;
		case 3:
			refreshUser();
			break;
		case 4:
			refreshUser();
			break;
		case 5:
			refreshUser();
			break;
		case 6:
			changeUserByJournalEntry();
			break;

		default:
			break;
		}

		break;

	case 1:
		changePassword();
		break;
	case 2:
		changeTrustedDevices();
		break;
	case 3:
		changeAuthTokens();
		break;
	case 4:
		changeUserPermissionProfiles();
		break;

	case 5:
		changeUserAssociations();
		break;

	case 6:
		changeUserJournalEntry();
		break;

	default:
		break;
	}
	oldUserTabIndex = index;
	storeTabIndexParam(index);
	return true;

}

// the activity diagrams of the summaries are loaded when their tab is opened
function handleUserAssociationTabShow(panel) {

	if (panel.find('#activity_diagram_tabs').length > 0) {
		changeUserActivityDiagrams();
	}

}

function handleUserChanged(xhr, status, args) {

	if (handleSettingsChanged(args)) {
		return;
	}

	if (_testFlag(args, AJAX_OPERATION_SUCCESS) && _testPropertyExists(args, AJAX_WINDOW_TITLE_BASE64)
	        && _testPropertyExists(args, AJAX_ROOT_ENTITY_CREATED) && _testPropertyExists(args, AJAX_WINDOW_NAME)) {
		window.name = args[AJAX_WINDOW_NAME];
		enableTabs(userTabView, 1, args[AJAX_ROOT_ENTITY_CREATED]);
		handleUpdateUserTabTitles(xhr, status, args);
		var title = decodeBase64(args[AJAX_WINDOW_TITLE_BASE64]);
		document.title = title;
		setText(HEADLINE_ID, title);
		updateUserEntityMenuBar();
	}

}

function handleUpdateUserTabTitles(xhr, status, args) {
	
	if (_testPropertyExists(args, AJAX_OPERATION_SUCCESS) && _testPropertyExists(args, AJAX_ROOT_ENTITY_CREATED)) {
		userTabView.emphasizeTab(reverseTabIndex(0), _testFlag(args, AJAX_OPERATION_SUCCESS) && !args[AJAX_ROOT_ENTITY_CREATED]);
	}

	if (_testPropertyExists(args, AJAX_PASSWORD_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_PASSWORD_COUNT)) {
		userTabView.setTabTitle(reverseTabIndex(1), decodeBase64(args[AJAX_PASSWORD_TAB_TITLE_BASE64]));
		userTabView.emphasizeTab(reverseTabIndex(1), args[AJAX_PASSWORD_COUNT] == 0);
	}

	if (_testPropertyExists(args, AJAX_TRUSTED_DEVICE_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_TRUSTED_DEVICE_COUNT)) {
		userTabView.setTabTitle(reverseTabIndex(2), decodeBase64(args[AJAX_TRUSTED_DEVICE_TAB_TITLE_BASE64]));
		userTabView.emphasizeTab(reverseTabIndex(2), args[AJAX_TRUSTED_DEVICE_COUNT] == 0);
	}

	if (_testPropertyExists(args, AJAX_AUTH_TOKEN_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_AUTH_TOKEN_COUNT)) {
		userTabView.setTabTitle(reverseTabIndex(3), decodeBase64(args[AJAX_AUTH_TOKEN_TAB_TITLE_BASE64]));
		userTabView.emphasizeTab(reverseTabIndex(3), args[AJAX_AUTH_TOKEN_COUNT] == 0);
	}

	if (_testPropertyExists(args, AJAX_USER_PERMISSION_PROFILE_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_USER_PERMISSION_PROFILE_COUNT)) {
		userTabView.setTabTitle(reverseTabIndex(4), decodeBase64(args[AJAX_USER_PERMISSION_PROFILE_TAB_TITLE_BASE64]));
		userTabView.emphasizeTab(reverseTabIndex(4), args[AJAX_USER_PERMISSION_PROFILE_COUNT] == 0);
	}

	if (_testPropertyExists(args, AJAX_USER_JOURNAL_TAB_TITLE_BASE64) && _testPropertyExists(args, AJAX_USER_JOURNAL_ENTRY_COUNT)) {
		userTabView.setTabTitle(reverseTabIndex(6), decodeBase64(args[AJAX_USER_JOURNAL_TAB_TITLE_BASE64]));
		userTabView.emphasizeTab(reverseTabIndex(6), args[AJAX_USER_JOURNAL_ENTRY_COUNT] == 0);
	}

}
