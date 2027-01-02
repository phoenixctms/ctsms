package org.phoenixctms.ctsms.web.model.user;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.faces.model.SelectItem;
import jakarta.faces.application.FacesMessage;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;

import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.PermissionProfileGroup;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.AuthProviderVO;
import org.phoenixctms.ctsms.vo.AuthTokenOutVO;
import org.phoenixctms.ctsms.vo.AuthenticationTypeVO;
import org.phoenixctms.ctsms.vo.DepartmentVO;
import org.phoenixctms.ctsms.vo.LdapEntryVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.UserInVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.UserPermissionProfileInVO;
import org.phoenixctms.ctsms.vo.UserPermissionProfileOutVO;
import org.phoenixctms.ctsms.web.model.AuthenticationTypeSelector;
import org.phoenixctms.ctsms.web.model.AuthenticationTypeSelectorListener;
import org.phoenixctms.ctsms.web.model.DefaultTreeNode;
import org.phoenixctms.ctsms.web.model.IDVO;
import org.phoenixctms.ctsms.web.model.IDVOTreeNode;
import org.phoenixctms.ctsms.web.model.SessionScopeBean;
import org.phoenixctms.ctsms.web.model.TreeNodeMarkers;
import org.phoenixctms.ctsms.web.model.shared.UserSettingsBeanBase;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.Urls;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.PrimeFaces;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.model.TreeNode;

@Named
@ViewScoped
public class UserBean extends UserSettingsBeanBase implements AuthenticationTypeSelectorListener {

	private static final int AUTH_METHOD_PROPERTY_ID = 1;
	//private final static Integer MAX_GRAPH_USER_INSTANCES = 2;

	public static void copyUserOutToIn(UserInVO in, UserOutVO out) {
		if (in != null && out != null) {
			DepartmentVO departmentVO = out.getDepartment();
			StaffOutVO identityVO = out.getIdentity();
			UserOutVO parentVO = out.getParent();
			AuthenticationTypeVO methodVO = out.getAuthMethod();
			in.setDepartmentId(departmentVO == null ? null : departmentVO.getId());
			in.setId(out.getId());
			in.setIdentityId(identityVO == null ? null : identityVO.getId());
			in.setLocale(out.getLocale());
			in.setShowTooltips(out.getShowTooltips());
			in.setLocked(out.getLocked());
			in.setLockedUntrusted(out.getLockedUntrusted());
			in.setDecrypt(out.getDecrypt());
			in.setDecryptUntrusted(out.getDecryptUntrusted());
			in.setEnableInventoryModule(out.getEnableInventoryModule());
			in.setVisibleInventoryTabList(out.getVisibleInventoryTabList());
			in.setEnableStaffModule(out.getEnableStaffModule());
			in.setVisibleStaffTabList(out.getVisibleStaffTabList());
			in.setEnableCourseModule(out.getEnableCourseModule());
			in.setVisibleCourseTabList(out.getVisibleCourseTabList());
			in.setEnableTrialModule(out.getEnableTrialModule());
			in.setVisibleTrialTabList(out.getVisibleTrialTabList());
			in.setEnableInputFieldModule(out.getEnableInputFieldModule());
			in.setVisibleInputFieldTabList(out.getVisibleInputFieldTabList());
			in.setEnableProbandModule(out.getEnableProbandModule());
			in.setVisibleProbandTabList(out.getVisibleProbandTabList());
			in.setEnableMassMailModule(out.getEnableMassMailModule());
			in.setVisibleMassMailTabList(out.getVisibleMassMailTabList());
			in.setEnableUserModule(out.getEnableUserModule());
			in.setVisibleUserTabList(out.getVisibleUserTabList());
			in.setEnableDepartmentModule(out.getEnableDepartmentModule());
			in.setVisibleDepartmentTabList(out.getVisibleDepartmentTabList());
			in.setAuthMethod(methodVO == null ? null : methodVO.getMethod());
			in.setAuthProvider(out.getAuthProvider());
			in.setName(out.getName());
			in.setParentId(parentVO == null ? null : parentVO.getId());
			in.setTimeZone(out.getTimeZone());
			in.setDateFormat(out.getDateFormat());
			in.setDecimalSeparator(out.getDecimalSeparator());
			in.setVersion(out.getVersion());
			in.setTheme(out.getTheme());
			in.setTabOrientation(out.getTabOrientation());
			in.getDutyRosterCalendarFilters().clear();
			in.getDutyRosterCalendarFilters().addAll(out.getDutyRosterCalendarFilters());
			in.getInventoryBookingCalendarFilters().clear();
			in.getInventoryBookingCalendarFilters().addAll(out.getInventoryBookingCalendarFilters());
			in.getInheritedProperties().clear();
			Iterator<String> it = out.getInheritedProperties().iterator();
			while (it.hasNext()) {
				String property = it.next();
				if (CommonUtil.USER_INHERITABLE_PROPERTIES.contains(property)) {
					in.getInheritedProperties().add(property);
				}
			}
			in.getInheritedPermissionProfileGroups().clear();
			in.getInheritedPermissionProfileGroups().addAll(out.getInheritedPermissionProfileGroups());
		}
	}

	private static UserOutVO createUserOutFromIn(UserInVO in) {
		UserOutVO result = new UserOutVO();
		if (in != null) {
			AuthenticationTypeVO authMethodVO = null;
			try {
				authMethodVO = WebUtil.getServiceLocator().getToolsService().getLocalizedAuthenticationType(WebUtil.getAuthentication(), in.getAuthMethod());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			result.setName(in.getName());
			result.setName(CommonUtil.getUserName(result));
			result.setAuthMethod(authMethodVO);
			result.setAuthProvider(in.getAuthProvider());
			result.setLocale(in.getLocale());
			result.setShowTooltips(in.getShowTooltips());
			result.setLocked(in.getLocked());
			result.setLockedUntrusted(in.getLockedUntrusted());
			result.setDecrypt(in.getDecrypt());
			result.setDecryptUntrusted(in.getDecryptUntrusted());
			result.setEnableInventoryModule(in.getEnableInventoryModule());
			result.setVisibleInventoryTabList(in.getVisibleInventoryTabList());
			result.setEnableStaffModule(in.getEnableStaffModule());
			result.setVisibleStaffTabList(in.getVisibleStaffTabList());
			result.setEnableCourseModule(in.getEnableCourseModule());
			result.setVisibleCourseTabList(in.getVisibleCourseTabList());
			result.setEnableTrialModule(in.getEnableTrialModule());
			result.setVisibleTrialTabList(in.getVisibleTrialTabList());
			result.setEnableInputFieldModule(in.getEnableInputFieldModule());
			result.setVisibleInputFieldTabList(in.getVisibleInputFieldTabList());
			result.setEnableProbandModule(in.getEnableProbandModule());
			result.setVisibleProbandTabList(in.getVisibleProbandTabList());
			result.setEnableMassMailModule(in.getEnableMassMailModule());
			result.setVisibleMassMailTabList(in.getVisibleMassMailTabList());
			result.setEnableUserModule(in.getEnableUserModule());
			result.setVisibleUserTabList(in.getVisibleUserTabList());
			result.setEnableDepartmentModule(in.getEnableDepartmentModule());
			result.setVisibleDepartmentTabList(in.getVisibleDepartmentTabList());
			//result.setAuthMethod(methodVO == null ? null : methodVO.getMethod());
			result.setTimeZone(in.getTimeZone());
			result.setDateFormat(in.getDateFormat());
			result.setDecimalSeparator(in.getDecimalSeparator());
			result.setTheme(in.getTheme());
			result.setTabOrientation(in.getTabOrientation());
			result.getDutyRosterCalendarFilters().clear();
			result.getDutyRosterCalendarFilters().addAll(in.getDutyRosterCalendarFilters());
			result.getInventoryBookingCalendarFilters().clear();
			result.getInventoryBookingCalendarFilters().addAll(in.getInventoryBookingCalendarFilters());
			result.getInheritedProperties().clear();
			result.getInheritedProperties().addAll(in.getInheritedProperties());
			result.getInheritedPermissionProfileGroups().clear();
			result.getInheritedPermissionProfileGroups().addAll(in.getInheritedPermissionProfileGroups());
		}
		return result;
	}

	public static void initUserDefaultValues(UserInVO in, UserOutVO user) {
		if (in != null) {
			in.setDepartmentId(user == null ? null : user.getDepartment().getId());
			in.setId(null);
			in.setIdentityId(null);
			in.setParentId(null);
			in.setLocale(Settings.getString(SettingCodes.USER_LOCALE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_LOCALE_PRESET));
			in.setShowTooltips(Settings.getBoolean(SettingCodes.USER_SHOW_TOOLTIPS_PRESET, Bundle.SETTINGS, DefaultSettings.USER_SHOW_TOOLTIPS_PRESET));
			in.setLocked(Settings.getBoolean(SettingCodes.USER_LOCKED_PRESET, Bundle.SETTINGS, DefaultSettings.USER_LOCKED_PRESET));
			in.setLockedUntrusted(Settings.getBoolean(SettingCodes.USER_LOCKED_UNTRUSTED_PRESET, Bundle.SETTINGS, DefaultSettings.USER_LOCKED_UNTRUSTED_PRESET));
			in.setDecrypt(Settings.getBoolean(SettingCodes.USER_DECRYPT_PRESET, Bundle.SETTINGS, DefaultSettings.USER_DECRYPT_PRESET));
			in.setDecryptUntrusted(Settings.getBoolean(SettingCodes.USER_DECRYPT_UNTRUSTED_PRESET, Bundle.SETTINGS, DefaultSettings.USER_DECRYPT_UNTRUSTED_PRESET));
			in.setEnableInventoryModule(
					Settings.getBoolean(SettingCodes.USER_ENABLE_INVENTORY_MODULE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_ENABLE_INVENTORY_MODULE_PRESET));
			in.setVisibleInventoryTabList(Settings.getString(SettingCodes.VISIBLE_INVENTORY_TAB_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.VISIBLE_INVENTORY_TAB_LIST_PRESET));
			in.setEnableStaffModule(Settings.getBoolean(SettingCodes.USER_ENABLE_STAFF_MODULE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_ENABLE_STAFF_MODULE_PRESET));
			in.setVisibleStaffTabList(Settings.getString(SettingCodes.VISIBLE_STAFF_TAB_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.VISIBLE_STAFF_TAB_LIST_PRESET));
			in.setEnableCourseModule(Settings.getBoolean(SettingCodes.USER_ENABLE_COURSE_MODULE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_ENABLE_COURSE_MODULE_PRESET));
			in.setVisibleCourseTabList(Settings.getString(SettingCodes.VISIBLE_COURSE_TAB_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.VISIBLE_COURSE_TAB_LIST_PRESET));
			in.setEnableTrialModule(Settings.getBoolean(SettingCodes.USER_ENABLE_TRIAL_MODULE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_ENABLE_TRIAL_MODULE_PRESET));
			in.setVisibleTrialTabList(Settings.getString(SettingCodes.VISIBLE_TRIAL_TAB_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.VISIBLE_TRIAL_TAB_LIST_PRESET));
			in.setEnableInputFieldModule(
					Settings.getBoolean(SettingCodes.USER_ENABLE_INPUT_FIELD_MODULE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_ENABLE_INPUT_FIELD_MODULE_PRESET));
			in.setVisibleInputFieldTabList(
					Settings.getString(SettingCodes.VISIBLE_INPUT_FIELD_TAB_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.VISIBLE_INPUT_FIELD_TAB_LIST_PRESET));
			in.setEnableProbandModule(Settings.getBoolean(SettingCodes.USER_ENABLE_PROBAND_MODULE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_ENABLE_PROBAND_MODULE_PRESET));
			in.setVisibleProbandTabList(Settings.getString(SettingCodes.VISIBLE_PROBAND_TAB_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.VISIBLE_PROBAND_TAB_LIST_PRESET));
			in.setEnableMassMailModule(Settings.getBoolean(SettingCodes.USER_ENABLE_MASS_MAIL_MODULE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_ENABLE_MASS_MAIL_MODULE_PRESET));
			in.setVisibleMassMailTabList(Settings.getString(SettingCodes.VISIBLE_MASS_MAIL_TAB_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.VISIBLE_MASS_MAIL_TAB_LIST_PRESET));
			in.setEnableUserModule(Settings.getBoolean(SettingCodes.USER_ENABLE_USER_MODULE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_ENABLE_USER_MODULE_PRESET));
			in.setVisibleUserTabList(Settings.getString(SettingCodes.VISIBLE_USER_TAB_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.VISIBLE_USER_TAB_LIST_PRESET));
			in.setEnableDepartmentModule(Settings.getBoolean(SettingCodes.USER_ENABLE_DEPARTMENT_MODULE_PRESET, Bundle.SETTINGS,
					DefaultSettings.USER_ENABLE_DEPARTMENT_MODULE_PRESET));
			in.setVisibleDepartmentTabList(Settings.getString(SettingCodes.VISIBLE_DEPARTMENT_TAB_LIST_PRESET, Bundle.SETTINGS,
					DefaultSettings.VISIBLE_DEPARTMENT_TAB_LIST_PRESET));
			in.setAuthMethod(Settings.getAuthenticationType(SettingCodes.USER_AUTH_METHOD_PRESET, Bundle.SETTINGS, DefaultSettings.USER_AUTH_METHOD_PRESET));
			Iterator<AuthProviderVO> providersIt = WebUtil.getAuthProviders(in.getAuthMethod()).iterator();
			in.setAuthProvider(providersIt.hasNext() ? providersIt.next().getKey() : null);
			in.setName(Messages.getString(MessageCodes.USER_NAME_PRESET));
			in.setTimeZone(Settings.getString(SettingCodes.USER_TIME_ZONE_PRESET, Bundle.SETTINGS, DefaultSettings.USER_TIME_ZONE_PRESET));
			in.setDateFormat(Messages.getString(MessageCodes.USER_DATE_FORMAT_PRESET));
			in.setDecimalSeparator(Messages.getString(MessageCodes.USER_DECIMAL_SEPARATOR_PRESET));
			in.setVersion(null);
			in.setTheme(Settings.getString(SettingCodes.USER_THEME_PRESET, Bundle.SETTINGS, DefaultSettings.USER_THEME_PRESET));
			in.setTabOrientation(Settings.getString(SettingCodes.USER_TAB_ORIENTATION_PRESET, Bundle.SETTINGS, DefaultSettings.USER_TAB_ORIENTATION_PRESET));
			in.setDutyRosterCalendarFilters(
					Settings.getStringList(SettingCodes.USER_DUTY_ROSTER_CALENDAR_FILTERS_PRESET, Bundle.SETTINGS, DefaultSettings.USER_DUTY_ROSTER_CALENDAR_FILTERS_PRESET));
			in.setInventoryBookingCalendarFilters(Settings.getStringList(SettingCodes.USER_INVENTORY_BOOKING_CALENDAR_FILTERS_PRESET, Bundle.SETTINGS,
					DefaultSettings.USER_INVENTORY_BOOKING_CALENDAR_FILTERS_PRESET));
			in.getInheritedProperties().clear();
			in.getInheritedPermissionProfileGroups().clear();
		}
	}

	private UserInVO in;
	private UserOutVO out;
	private String remoteUserMessage;
	private Boolean remoteUserOk;
	private LdapEntryVO ldapEntry;
	private DepartmentVO department;
	private AuthenticationTypeSelector authMethod;
	private HashMap<String, Object> tabCountMap;
	private HashMap<String, String> tabTitleMap;
	private String deferredDeleteReason;
	private boolean logoutRequired;
	private Long settingsVersion;
	private String newDepartmentPassword;
	private String oldDepartmentPassword;
	private boolean decryptFromUntrustedHosts;
	private TreeNode userRoot;
	private boolean copyPermissionProfiles;

	public UserBean() {
		super();
		tabCountMap = new HashMap<String, Object>();
		tabTitleMap = new HashMap<String, String>();
		setAuthMethod(new AuthenticationTypeSelector(this, AUTH_METHOD_PROPERTY_ID));
		remoteUserMessage = null;
		remoteUserOk = null;
		ldapEntry = null;
		decryptFromUntrustedHosts = false;
		copyPermissionProfiles = true;
		DefaultTreeNode userRoot = new DefaultTreeNode("user_root", null);
		userRoot.setExpanded(true);
		userRoot.setType(WebUtil.PARENT_NODE_TYPE);
		this.userRoot = userRoot;
		try {
			decryptFromUntrustedHosts = WebUtil.getServiceLocator().getToolsService().isDecryptFromUntrustedHosts();
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
	}

	public boolean isDecryptFromUntrustedHosts() {
		return decryptFromUntrustedHosts;
	}

	@Override
	public String addAction() {
		UserInVO backup = new UserInVO(in);
		// the user opened before, whose permission profiles the new user gets:
		Long sourceUserId = copyPermissionProfiles ? in.getId() : null;
		in.setId(null);
		in.setVersion(null);
		sanitizeInVals();
		try {
			out = WebUtil.getServiceLocator().getUserService().addUser(WebUtil.getAuthentication(), in, newDepartmentPassword,
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_INSTANCES),
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_PARENT_DEPTH),
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_CHILDREN_DEPTH));
			String copyPermissionProfilesError = copyPermissionProfiles(sourceUserId);
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.ADD_OPERATION_SUCCESSFUL);
			if (copyPermissionProfilesError != null) {
				// the user is created, only its permission profiles are missing:
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, copyPermissionProfilesError);
			}
			return ADD_OUTCOME;
		} catch (ServiceException | IllegalArgumentException | AuthorisationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} finally {
			newDepartmentPassword = null;
			oldDepartmentPassword = null;
		}
		return ERROR_OUTCOME;
	}

	private String copyPermissionProfiles(Long sourceUserId) throws AuthenticationException {
		if (sourceUserId == null || out == null) {
			return null;
		}
		try {
			Collection<UserPermissionProfileOutVO> sourceProfiles = WebUtil.getServiceLocator().getUserService()
					.getPermissionProfiles(WebUtil.getAuthentication(), sourceUserId, null, null, false);
			if (sourceProfiles != null && sourceProfiles.size() > 0) {
				HashSet<UserPermissionProfileInVO> profilesIn = new HashSet<UserPermissionProfileInVO>(sourceProfiles.size());
				Iterator<UserPermissionProfileOutVO> it = sourceProfiles.iterator();
				while (it.hasNext()) {
					UserPermissionProfileOutVO sourceProfile = it.next();
					UserPermissionProfileInVO profileIn = new UserPermissionProfileInVO();
					UserPermissionProfileBean.initUserPermissionProfileDefaultValues(profileIn, out.getId(), sourceProfile.getProfile().getProfile());
					profileIn.setActive(sourceProfile.getActive());
					profilesIn.add(profileIn);
				}
				WebUtil.getServiceLocator().getUserService().setPermissionProfiles(WebUtil.getAuthentication(), profilesIn,
						new HashSet<PermissionProfileGroup>(out.getInheritedPermissionProfileGroups()));
			}
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			return e.getMessage();
		}
		return null;
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess, String outcome) {
		if (logoutRequired || (DELETE_OUTCOME.equals(outcome) && WebUtil.isPropertiesDescendantLoggedIn(in.getId()))) {
			logoutRequired = false;
			settingsVersion = null;
			WebUtil.logout();
		} else {
			PrimeFaces requestContext = PrimeFaces.current();
			if (requestContext != null) {
				if (settingsVersion != null) {
					// handleUserChanged() reloads this page and tells the other windows to reload:
					requestContext.ajax().addCallbackParam(JSValues.AJAX_SETTINGS_VERSION.toString(), settingsVersion);
					// the page url may still be the one of a user shown before:
					requestContext.ajax().addCallbackParam(JSValues.AJAX_SETTINGS_RELOAD_URL.toString(),
							WebUtil.createViewUrl(Urls.USER, false, GetParamNames.USER_ID, in.getId()));
					settingsVersion = null;
				}
				requestContext.ajax().addCallbackParam(JSValues.AJAX_WINDOW_TITLE_BASE64.toString(), JsUtil.encodeBase64(getTitle(operationSuccess), false));
				requestContext.ajax().addCallbackParam(JSValues.AJAX_WINDOW_NAME.toString(), getWindowName(operationSuccess));
				requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
				requestContext.ajax().addCallbackParam(JSValues.AJAX_ROOT_ENTITY_CREATED.toString(), out != null);
				WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_PASSWORD_TAB_TITLE_BASE64, JSValues.AJAX_PASSWORD_COUNT,
						MessageCodes.PASSWORD_TAB_TITLE, MessageCodes.PASSWORD_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_PASSWORD_COUNT.toString()));
				WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TRUSTED_DEVICE_TAB_TITLE_BASE64, JSValues.AJAX_TRUSTED_DEVICE_COUNT,
						MessageCodes.TRUSTED_DEVICES_TAB_TITLE, MessageCodes.TRUSTED_DEVICES_TAB_TITLE_WITH_COUNT,
						tabCountMap.get(JSValues.AJAX_TRUSTED_DEVICE_COUNT.toString()));
				WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_AUTH_TOKEN_TAB_TITLE_BASE64, JSValues.AJAX_AUTH_TOKEN_COUNT,
						MessageCodes.AUTH_TOKENS_TAB_TITLE, MessageCodes.AUTH_TOKENS_TAB_TITLE_WITH_COUNT,
						tabCountMap.get(JSValues.AJAX_AUTH_TOKEN_COUNT.toString()));
				WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_USER_PERMISSION_PROFILE_TAB_TITLE_BASE64,
						JSValues.AJAX_USER_PERMISSION_PROFILE_COUNT, MessageCodes.USER_PERMISSION_PROFILES_TAB_TITLE, MessageCodes.USER_PERMISSION_PROFILES_TAB_TITLE_WITH_COUNT,
						tabCountMap.get(JSValues.AJAX_USER_PERMISSION_PROFILE_COUNT.toString()));
				WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_USER_JOURNAL_TAB_TITLE_BASE64, JSValues.AJAX_USER_JOURNAL_ENTRY_COUNT,
						MessageCodes.USER_JOURNAL_TAB_TITLE, MessageCodes.USER_JOURNAL_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_USER_JOURNAL_ENTRY_COUNT.toString()));
			}
		}
	}

	@Override
	protected String changeAction(Long id) {
		out = null;
		if (id != null) {
			try {
				out = WebUtil.getServiceLocator().getUserService().getUser(WebUtil.getAuthentication(), id,
						Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_INSTANCES),
						Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_PARENT_DEPTH),
						Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_CHILDREN_DEPTH));
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
		initIn();
		initSets();
		return CHANGE_OUTCOME;
	}

	public List<LdapEntryVO> completeLdapEntry(String query) {
		try {
			return (List<LdapEntryVO>) WebUtil.getServiceLocator().getToolsService().completeLdapEntry(WebUtil.getAuthentication(), in.getAuthProvider(), query, null);
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		return new ArrayList<LdapEntryVO>();
	}

	public void changeByNode() {
		Long userId = WebUtil.getLongParamValue(GetParamNames.USER_ID);
		if (userId != null) {
			change(userId.toString());
		} else {
			this.out = null;
			this.initIn();
			initSets();
			appendRequestContextCallbackArgs(true);
		}
	}

	@Override
	public String deleteAction() {
		return deleteAction(in.getId());
	}

	@Override
	public String deleteAction(Long id) {
		try {
			out = WebUtil.getServiceLocator().getUserService().deleteUser(WebUtil.getAuthentication(), id,
					Settings.getBoolean(SettingCodes.USER_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.USER_DEFERRED_DELETE),
					false, deferredDeleteReason,
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_INSTANCES),
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_PARENT_DEPTH),
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_CHILDREN_DEPTH));
			initIn();
			initSets();
			if (!out.getDeferredDelete()) {
				addOperationSuccessMessage(MessageCodes.DELETE_OPERATION_SUCCESSFUL);
			}
			out = null;
			return DELETE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	private UserOutVO findUserRoot(UserOutVO user) {
		if (user.getParent() == null) {
			return user;
		} else {
			return findUserRoot(user.getParent());
		}
	}

	private static int getAncestorDistance(UserOutVO user, UserOutVO top) {
		int distance = 0;
		while (user != null && user != top) {
			user = user.getParent();
			distance++;
		}
		return distance;
	}

	private boolean hasMoreAncestors(UserOutVO top, int distance) {
		Integer maxParentDepth = Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_PARENT_DEPTH);
		if (maxParentDepth != null && distance >= maxParentDepth) {
			try {
				return WebUtil.getServiceLocator().getUserService().getUser(WebUtil.getAuthentication(), top.getId(), 2, 1, 0).getParent() != null;
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return false;
	}

	private void buildUserTree(UserOutVO top, UserOutVO user, Integer maxDepth) {
		TreeNode container = userRoot;
		if (hasMoreAncestors(top, getAncestorDistance(user, top))) {
			container = TreeNodeMarkers.createAncestorsNode(userRoot, top.getId());
		}
		Integer maxInstances = Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_INSTANCES);
		userOutVOtoTreeNode(top, container, out, new ArrayList<IDVOTreeNode>(), maxInstances, maxDepth, null, 0);
		// the instance limit can be reached before the branch of the entity itself
		TreeNodeMarkers.ensureNode(userRoot, user, UserOutVO::getParent,
				(vo, parent) -> userOutVOtoTreeNode(vo, parent, out, new ArrayList<IDVOTreeNode>(), maxInstances, maxDepth, null, 0));
	}

	private void appendMoreNodes(TreeNode node) {
		TreeNodeMarkers.appendMoreNodes(node, vo -> ((UserOutVO) vo).getChildrenCount());
	}

	public void expandNode() {
		IDVOTreeNode node = TreeNodeMarkers.findMarkedNode(userRoot, WebUtil.getLongParamValue(GetParamNames.TREE_NODE_MARKER_ID));
		if (node != null) {
			Long userId = CommonUtil.getVOId(node.getData());
			Integer maxInstances = TreeNodeMarkers.getExpandMaxInstances(
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_INSTANCES),
					((UserOutVO) node.getData()).getChildrenCount());
			try {
				UserOutVO user = WebUtil.getServiceLocator().getUserService().getUser(WebUtil.getAuthentication(), userId,
						maxInstances, 0, TreeNodeMarkers.EXPAND_DEPTH);
				TreeNode parent = node.getParent();
				int index = TreeNodeMarkers.detach(node);
				IDVOTreeNode expanded = userOutVOtoTreeNode(user, parent, out, new ArrayList<IDVOTreeNode>(), maxInstances, TreeNodeMarkers.EXPAND_DEPTH,
						null, 0);
				if (expanded != null) {
					TreeNodeMarkers.detach(expanded);
					TreeNodeMarkers.attach(expanded, parent, index);
					TreeNodeMarkers.keepNodes(node, expanded, user.getChildrenCount());
					appendMoreNodes(expanded);
					expanded.setExpanded(true);
				} else {
					TreeNodeMarkers.attach(node, parent, index);
				}
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
	}

	public void expandAncestors() {
		Long userId = WebUtil.getLongParamValue(GetParamNames.USER_ID);
		IDVOTreeNode topNode = TreeNodeMarkers.findNode(userRoot, userId);
		if (topNode != null) {
			try {
				UserOutVO user = WebUtil.getServiceLocator().getUserService().getUser(WebUtil.getAuthentication(), userId,
						Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_INSTANCES),
						TreeNodeMarkers.getExpandParentDepth(
								Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_PARENT_DEPTH)),
						0);
				UserOutVO top = findUserRoot(user);
				TreeNodeMarkers.detach(topNode);
				userRoot.getChildren().clear();
				buildUserTree(top, user, null);
				IDVOTreeNode placeholder = TreeNodeMarkers.findNode(userRoot, userId);
				if (placeholder != null) {
					TreeNode parent = placeholder.getParent();
					TreeNodeMarkers.attach(topNode, parent, TreeNodeMarkers.detach(placeholder));
					parent.setExpanded(true);
				}
				appendMoreNodes(userRoot);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
	}

	@Override
	public AuthenticationType getAuthenticationType(int property) {
		switch (property) {
			case AUTH_METHOD_PROPERTY_ID:
				return this.in.getAuthMethod();
			default:
				return AuthenticationTypeSelectorListener.NO_SELECTION_AUTHENTICATION_TYPE;
		}
	}

	public AuthenticationTypeSelector getAuthMethod() {
		return authMethod;
	}

	public String getDeferredDeleteReason() {
		return deferredDeleteReason;
	}

	public String getIdentityName() {
		return WebUtil.staffIdToName(in.getIdentityId());
	}

	public UserInVO getIn() {
		return in;
	}

	public LdapEntryVO getLdapEntry() {
		return ldapEntry;
	}

	/**
	 * The LDAP servers or OpenID providers of the selected authentication method, and the user's own one if it is no longer
	 * configured.
	 */
	public ArrayList<SelectItem> getAuthProviders() {
		ArrayList<SelectItem> result = new ArrayList<SelectItem>();
		boolean found = false;
		Iterator<AuthProviderVO> it = WebUtil.getAuthProviders(in.getAuthMethod()).iterator();
		while (it.hasNext()) {
			AuthProviderVO provider = it.next();
			result.add(new SelectItem(provider.getKey(), provider.getName()));
			found |= provider.getKey().equals(in.getAuthProvider());
		}
		if (!found && !CommonUtil.isEmptyString(in.getAuthProvider())) {
			result.add(new SelectItem(in.getAuthProvider(), in.getAuthProvider()));
		}
		return result;
	}

	private void resetAuthProvider() {
		// a provider of another method makes no sense: the one the user has with this method, or the first one
		String provider = null;
		if (out != null && out.getAuthMethod() != null && out.getAuthMethod().getMethod().equals(in.getAuthMethod())) {
			provider = out.getAuthProvider();
		}
		if (CommonUtil.isEmptyString(provider)) {
			Iterator<AuthProviderVO> it = WebUtil.getAuthProviders(in.getAuthMethod()).iterator();
			provider = it.hasNext() ? it.next().getKey() : null;
		}
		in.setAuthProvider(provider);
	}

	public TreeNode getUserRoot() {
		return userRoot;
	}

	public String getUserTreeLabel() {
		Integer graphMaxUserInstances = Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_INSTANCES);
		Integer graphMaxUserParentDepth = Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS,
				DefaultSettings.GRAPH_MAX_USER_PARENT_DEPTH);
		Integer graphMaxUserChildrenDepth = Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS,
				DefaultSettings.GRAPH_MAX_USER_CHILDREN_DEPTH);
		if (graphMaxUserInstances == null && graphMaxUserParentDepth == null && graphMaxUserChildrenDepth == null) {
			return Messages.getString(MessageCodes.USER_TREE_LABEL);
		} else if (graphMaxUserInstances != null && graphMaxUserParentDepth == null && graphMaxUserChildrenDepth == null) {
			return Messages.getMessage(MessageCodes.USER_TREE_MAX_LABEL, graphMaxUserInstances);
		} else if (graphMaxUserInstances == null && (graphMaxUserParentDepth != null || graphMaxUserChildrenDepth != null)) {
			return Messages.getMessage(MessageCodes.USER_TREE_LEVELS_LABEL, graphMaxUserParentDepth != null ? graphMaxUserParentDepth : "\u221E",
					graphMaxUserChildrenDepth != null ? graphMaxUserChildrenDepth : "\u221E");
		} else {
			return Messages.getMessage(MessageCodes.USER_TREE_MAX_LEVELS_LABEL, graphMaxUserInstances,
					graphMaxUserParentDepth != null ? graphMaxUserParentDepth : "\u221E",
					graphMaxUserChildrenDepth != null ? graphMaxUserChildrenDepth : "\u221E");
		}
	}

	@Override
	public String getModifiedAnnotation() {
		if (out != null) {
			return WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
		} else {
			return super.getModifiedAnnotation();
		}
	}

	public UserOutVO getOut() {
		return out;
	}

	public String getParentName() {
		return WebUtil.userIdToName(in.getParentId());
	}

	public String getRemoteUserMessage() {
		return remoteUserMessage;
	}

	public Boolean getRemoteUserOk() {
		return remoteUserOk;
	}

	public String getTabTitle(String tab) {
		return tabTitleMap.get(tab);
	}

	@Override
	public String getTitle() {
		return getTitle(WebUtil.getLongParamValue(GetParamNames.USER_ID) == null);
	}

	private String getTitle(boolean operationSuccess) {
		if (out != null) {
			return Messages.getMessage(out.getDeferredDelete() ? MessageCodes.DELETED_TITLE : MessageCodes.USER_TITLE, Long.toString(out.getId()),
					CommonUtil.userOutVOToString(out));
		} else {
			return Messages.getString(operationSuccess ? MessageCodes.CREATE_NEW_USER : MessageCodes.ERROR_LOADING_USER);
		}
	}

	@Override
	public String getWindowName() {
		return getWindowName(WebUtil.getLongParamValue(GetParamNames.USER_ID) == null);
	}

	private String getWindowName(boolean operationSuccess) {
		if (out != null) {
			return String.format(JSValues.USER_ENTITY_WINDOW_NAME.toString(), Long.toString(out.getId()), WebUtil.getWindowNameUniqueToken());
		} else {
			if (operationSuccess) {
				return String.format(JSValues.USER_ENTITY_WINDOW_NAME.toString(), JSValues.NEW_ENTITY_WINDOW_NAME_SUFFIX.toString(), "");
			} else {
				Long userId = WebUtil.getLongParamValue(GetParamNames.USER_ID);
				if (userId != null) {
					return String.format(JSValues.USER_ENTITY_WINDOW_NAME.toString(), userId.toString(), WebUtil.getWindowNameUniqueToken());
				} else {
					return String.format(JSValues.USER_ENTITY_WINDOW_NAME.toString(), JSValues.NEW_ENTITY_WINDOW_NAME_SUFFIX.toString(), "");
				}
			}
		}
	}

	public void handleAuthMethodChange() {
		resetAuthProvider();
		handleAuthProviderChange();
	}

	public void handleAuthProviderChange() {
		loadRemoteUserInfo();
		ldapEntry = null;
	}

	public void handleLdapEntrySelect() {
		if (ldapEntry != null) {
			in.setName(ldapEntry.getUsername());
		}
		loadRemoteUserInfo();
	}

	public void handleNameKeyUp() {
		loadRemoteUserInfo();
	}

	@PostConstruct
	private void init() {
		Long id = WebUtil.getLongParamValue(GetParamNames.USER_ID);
		if (id != null) {
			this.load(id);
		} else {
			this.change();
		}
	}

	private void initIn() {
		if (in == null) {
			in = new UserInVO();
		}
		if (out != null) {
			copyUserOutToIn(in, out);
		} else {
			initUserDefaultValues(in, WebUtil.getUser());
		}
	}

	protected void initSpecificSets() {
		newDepartmentPassword = null;
		oldDepartmentPassword = null;
		tabCountMap.clear();
		tabTitleMap.clear();
		PSFVO psf = new PSFVO();
		psf.setPageSize(0);
		Object count = null;
		if (out != null) {
			try {
				count = WebUtil.getServiceLocator().getUserService().getPassword(WebUtil.getAuthentication(), in.getId()) != null ? 1l : 0l;
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		tabCountMap.put(JSValues.AJAX_PASSWORD_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_PASSWORD_COUNT.toString(), WebUtil.getTabTitleString(MessageCodes.PASSWORD_TAB_TITLE, MessageCodes.PASSWORD_TAB_TITLE_WITH_COUNT, count));
		count = null;
		if (out != null) {
			try {
				Collection<org.phoenixctms.ctsms.vo.TrustedDeviceOutVO> trustedDevices = WebUtil.getServiceLocator().getUserService()
						.getTrustedDevices(WebUtil.getAuthentication(), in.getId());
				count = trustedDevices == null ? null : new Long(trustedDevices.size());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		tabCountMap.put(JSValues.AJAX_TRUSTED_DEVICE_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TRUSTED_DEVICE_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TRUSTED_DEVICES_TAB_TITLE, MessageCodes.TRUSTED_DEVICES_TAB_TITLE_WITH_COUNT, count));
		count = null;
		if (out != null) {
			try {
				Collection<AuthTokenOutVO> authTokens = WebUtil.getServiceLocator().getUserService().getAuthTokens(WebUtil.getAuthentication(), in.getId());
				count = authTokens == null ? null : new Long(authTokens.size());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		tabCountMap.put(JSValues.AJAX_AUTH_TOKEN_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_AUTH_TOKEN_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.AUTH_TOKENS_TAB_TITLE, MessageCodes.AUTH_TOKENS_TAB_TITLE_WITH_COUNT, count));
		count = null;
		if (out != null) {
			try {
				Collection<UserPermissionProfileOutVO> userPermissionProfilesOut = WebUtil.getServiceLocator().getUserService()
						.getPermissionProfiles(WebUtil.getAuthentication(), in.getId(), null, null, true);
				count = userPermissionProfilesOut == null ? null : new Long(userPermissionProfilesOut.size());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		tabCountMap.put(JSValues.AJAX_USER_PERMISSION_PROFILE_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_USER_PERMISSION_PROFILE_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.USER_PERMISSION_PROFILES_TAB_TITLE, MessageCodes.USER_PERMISSION_PROFILES_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getJournalCountSafe(JournalModule.USER_JOURNAL, in.getId()));
		tabCountMap.put(JSValues.AJAX_USER_JOURNAL_ENTRY_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_USER_JOURNAL_ENTRY_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.USER_JOURNAL_TAB_TITLE, MessageCodes.USER_JOURNAL_TAB_TITLE_WITH_COUNT, count));
		userRoot.getChildren().clear();
		if (out != null) {
			Integer maxDepth = Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_PARENT_DEPTH);
			try {
				maxDepth += Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_CHILDREN_DEPTH);
			} catch (NullPointerException e) {
				maxDepth = null;
			}
			UserOutVO top = findUserRoot(out);
			buildUserTree(top, out, maxDepth);
			appendMoreNodes(userRoot);
		} else {
			IDVOTreeNode loose = new IDVOTreeNode(createUserOutFromIn(in), userRoot);
			loose.setType(WebUtil.LEAF_NODE_TYPE);
		}
		ldapEntry = null;
		loadRemoteUserInfo();
		loadDepartment();
		if (WebUtil.isUserIdLoggedIn(in.getId())) {
			// other changes to the active user (or a parent user) apply at once, without a new logon (see isLogonChanged):
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.EDITING_ACTIVE_USER_LOGON);
		}
		deferredDeleteReason = (out == null ? null : out.getDeferredDeleteReason());
		if (out != null && out.isDeferredDelete()) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.MARKED_FOR_DELETION, deferredDeleteReason);
		}
		ArrayList<String> messageCodes = new ArrayList<String>();
		if (WebUtil.getUserAuthMessages(out, null, messageCodes)) {
			Iterator<String> it = messageCodes.iterator();
			while (it.hasNext()) {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, it.next());
			}
		} else {
			Iterator<String> it = messageCodes.iterator();
			while (it.hasNext()) {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_INFO, it.next());
			}
		}
	}

	private IDVOTreeNode userOutVOtoTreeNode(UserOutVO user, TreeNode parent, UserOutVO selected, ArrayList<IDVOTreeNode> nodes, Integer limit,
			Integer maxDepth, ArrayList<Object[]> deferred, int depth) {
		if ((limit == null || nodes.size() < limit.intValue()) && (maxDepth == null || depth <= maxDepth.intValue())) {
			IDVOTreeNode node = new IDVOTreeNode(user, parent);
			nodes.add(node);
			if (selected != null && user.getId() == selected.getId()) {
				node.setSelected(true);
				parent.setExpanded(true);
			}
			if (user.getChildrenCount() > 0L) {
				node.setType(WebUtil.PARENT_NODE_TYPE);
			} else {
				node.setType(WebUtil.LEAF_NODE_TYPE);
			}
			node.setSelectable(true);
			Collection<UserOutVO> children = user.getChildren();
			Iterator<UserOutVO> it = children.iterator();
			if (Settings.getBoolean(SettingCodes.GRAPH_USER_BREADTH_FIRST, Bundle.SETTINGS, DefaultSettings.GRAPH_USER_BREADTH_FIRST)) {
				if (deferred == null) {
					deferred = new ArrayList<Object[]>(children.size());
					while (it.hasNext()) {
						userOutVOtoTreeNode(it.next(), node, selected, nodes, limit, maxDepth, deferred, depth + 1);
					}
					Iterator<Object[]> deferredIt = deferred.iterator();
					while (deferredIt.hasNext()) {
						Object[] newNode = deferredIt.next();
						userOutVOtoTreeNode((UserOutVO) newNode[0], (IDVOTreeNode) newNode[1], selected, nodes, limit, maxDepth, null, (Integer) newNode[2]);
					}
				} else {
					while (it.hasNext()) {
						Object[] newNode = new Object[3];
						newNode[0] = it.next();
						newNode[1] = node;
						newNode[2] = depth + 1;
						deferred.add(newNode);
					}
				}
			} else {
				while (it.hasNext()) {
					userOutVOtoTreeNode(it.next(), node, selected, nodes, limit, maxDepth, null, depth + 1);
				}
			}
			return node;
		}
		return null;
	}

	@Override
	public boolean isCreateable() {
		return WebUtil.getModuleEnabled(DBModule.USER_DB);
	}

	@Override
	public boolean isCreated() {
		return out != null;
	}

	public boolean isDeferredDelete() {
		return Settings.getBoolean(SettingCodes.USER_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.USER_DEFERRED_DELETE);
	}

	@Override
	public boolean isEditable() {
		return WebUtil.getModuleEnabled(DBModule.USER_DB) && super.isEditable();
	}

	public boolean isLdap() {
		return AuthenticationType.LDAP.equals(in.getAuthMethod());
	}

	public boolean isAuthProviderRequired() {
		return isLdap() || AuthenticationType.OIDC.equals(in.getAuthMethod());
	}

	@Override
	public boolean isRemovable() {
		return WebUtil.getModuleEnabled(DBModule.USER_DB) && isCreated() && !WebUtil.isPropertiesDescendantLoggedIn(in.getId());
	}

	public boolean isTabEmphasized(String tab) {
		return WebUtil.isTabCountEmphasized(tabCountMap.get(tab));
	}

	@Override
	public String loadAction() {
		return loadAction(in.getId());
	}

	@Override
	public String loadAction(Long id) {
		out = null;
		try {
			out = WebUtil.getServiceLocator().getUserService().getUser(WebUtil.getAuthentication(), id,
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_INSTANCES),
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_PARENT_DEPTH),
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_CHILDREN_DEPTH));
			return LOAD_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} finally {
			initIn();
			initSets();
		}
		return ERROR_OUTCOME;
	}

	private void loadRemoteUserInfo() {
		remoteUserMessage = null;
		remoteUserOk = null;
		if (in.getAuthMethod() != null) {
			switch (in.getAuthMethod()) {
				case LOCAL:
					break;
				case LDAP:
					try {
						LdapEntryVO ldapEntry = WebUtil.getServiceLocator().getToolsService().getLdapEntry(WebUtil.getAuthentication(), in.getAuthProvider(), in.getName());
						if (ldapEntry != null) {
							remoteUserMessage = Messages.getMessage(MessageCodes.LDAP_ENTRY_FOUND, ldapEntry.getAbsoluteDn());
							remoteUserOk = true;
						}
					} catch (ServiceException e) {
						remoteUserMessage = e.getMessage();
						remoteUserOk = CommonUtil.isEmptyString(e.getErrorCode()) ? null : false;
					} catch (AuthenticationException e) {
						remoteUserMessage = e.getMessage();
						WebUtil.publishException(e);
					} catch (AuthorisationException | IllegalArgumentException e) {
						remoteUserMessage = e.getMessage();
					}
					break;
				default:
			}
		}
	}

	@Override
	public String resetAction() {
		out = null;
		initIn();
		initSets();
		return RESET_OUTCOME;
	}

	@Override
	public void setAuthenticationType(int property, AuthenticationType method) {
		switch (property) {
			case AUTH_METHOD_PROPERTY_ID:
				this.in.setAuthMethod(method);
				break;
			default:
		}
	}

	public void setAuthMethod(AuthenticationTypeSelector method) {
		this.authMethod = method;
	}

	public void setDeferredDeleteReason(String deferredDeleteReason) {
		this.deferredDeleteReason = deferredDeleteReason;
	}

	public void setLdapEntry(LdapEntryVO ldapEntry) {
		this.ldapEntry = ldapEntry;
	}

	public void setRemoteUserMessage(String remoteUserMessage) {
		this.remoteUserMessage = remoteUserMessage;
	}

	public void setRemoteUserOk(Boolean remoteUserOk) {
		this.remoteUserOk = remoteUserOk;
	}

	private static boolean isLogonChanged(UserOutVO original, UserOutVO user) {
		// changes of the user's own (stored) values the session cannot continue with, so they still require to logon again:
		if (!original.getName().equals(user.getName())) {
			return true;
		}
		if (!original.getAuthMethod().getMethod().equals(user.getAuthMethod().getMethod())) {
			return true;
		}
		if (!Objects.equals(original.getAuthProvider(), user.getAuthProvider())) {
			return true;
		}
		return !original.getDepartment().getId().equals(user.getDepartment().getId());
	}

	private static boolean isLockChanged(UserOutVO original, UserOutVO user) {
		// the effective (inherited) locks of the active user, which may also come from a parent user:
		return original.getLocked() != user.getLocked() || original.getLockedUntrusted() != user.getLockedUntrusted();
	}

	@Override
	public String updateAction() {
		UserInVO backup = new UserInVO(in);
		sanitizeInVals();
		logoutRequired = false;
		settingsVersion = null;
		try {
			UserOutVO activeUser = WebUtil.getUser(); // effective values (with inherited ones) of the session
			UserOutVO original = out; // stored values the update is based on
			out = WebUtil.getServiceLocator().getUserService().updateUser(WebUtil.getAuthentication(), in, newDepartmentPassword, oldDepartmentPassword,
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_INSTANCES),
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_PARENT_DEPTH),
					Settings.getIntNullable(SettingCodes.GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.GRAPH_MAX_USER_CHILDREN_DEPTH));
			if (activeUser != null && WebUtil.isPropertiesDescendantLoggedIn(out.getId())) {
				SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean();
				if (activeUser.getId() == out.getId() && original != null && original.getId() == out.getId() && isLogonChanged(original, out)) {
					logoutRequired = true;
				} else if (!sessionScopeBean.refreshLogon(true)) {
					// the saved user could not be loaded into the session, so it applies with the next logon:
					logoutRequired = true;
				} else if (WebUtil.getUser() == null || isLockChanged(activeUser, WebUtil.getUser())) {
					logoutRequired = true;
				} else {
					// the changes (settings inherited from a parent user, too) apply to the session, instead of a logout:
					settingsVersion = sessionScopeBean.getSettingsVersion();
				}
			}
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			return UPDATE_OUTCOME;
		} catch (ServiceException | IllegalArgumentException | AuthorisationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} finally {
			newDepartmentPassword = null;
			oldDepartmentPassword = null;
		}
		return ERROR_OUTCOME;
	}

	@Override
	protected Long getUserId() {
		return in != null ? in.getId() : null;
	}

	@Override
	protected Long getParentId() {
		return in != null ? in.getParentId() : null;
	}

	@Override
	protected String getUserTimeZone() {
		return in != null ? in.getTimeZone() : null;
	}

	@Override
	public String getLocale() {
		return in != null ? in.getLocale() : null;
	}

	@Override
	public String getDateFormat() {
		return in != null ? in.getDateFormat() : null;
	}

	@Override
	public String getDecimalSeparator() {
		return in != null ? in.getDecimalSeparator() : null;
	}

	@Override
	public String getTheme() {
		return in != null ? in.getTheme() : null;
	}

	@Override
	public String getTabOrientation() {
		return in != null ? in.getTabOrientation() : null;
	}

	@Override
	public boolean isShowTooltips() {
		return in != null ? in.getShowTooltips() : false;
	}

	@Override
	protected void setUserTimeZone(String timeZoneID) {
		if (in != null) {
			in.setTimeZone(timeZoneID);
		}
	}

	@Override
	public void setLocale(String locale) {
		if (in != null) {
			in.setLocale(locale);
		}
	}

	@Override
	public void setDateFormat(String dateFormat) {
		if (in != null) {
			in.setDateFormat(dateFormat);
		}
	}

	@Override
	public void setDecimalSeparator(String decimalSeparator) {
		if (in != null) {
			in.setDecimalSeparator(decimalSeparator);
		}
	}

	@Override
	public void setTheme(String theme) {
		if (in != null) {
			in.setTheme(theme);
		}
	}

	@Override
	public void setTabOrientation(String tabOrientation) {
		if (in != null) {
			in.setTabOrientation(tabOrientation);
		}
	}

	@Override
	public void setShowTooltips(boolean showTooltips) {
		if (in != null) {
			in.setShowTooltips(showTooltips);
		}
	}

	public boolean isCopyPermissionProfiles() {
		return copyPermissionProfiles;
	}

	public void setCopyPermissionProfiles(boolean copyPermissionProfiles) {
		this.copyPermissionProfiles = copyPermissionProfiles;
	}

	public String getNewDepartmentPassword() {
		return newDepartmentPassword;
	}

	public void setNewDepartmentPassword(String newDepartmentPassword) {
		this.newDepartmentPassword = newDepartmentPassword;
	}

	public String getOldDepartmentPassword() {
		return oldDepartmentPassword;
	}

	public void setOldDepartmentPassword(String oldDepartmentPassword) {
		this.oldDepartmentPassword = oldDepartmentPassword;
	}

	public boolean isOldDepartmentPasswordRequired() {
		if (department != null) {
			in.setDepartmentId(department.getId());
		} else {
			in.setDepartmentId(null);
		}
		return out != null
				? !out.getDepartment().getId().equals(in != null ? in.getDepartmentId() : null)
						&& !out.getDepartment().getId().equals(WebUtil.getUser().getDepartment().getId())
				: false;
	}

	public boolean isNewDepartmentPasswordRequired() {
		if (department != null) {
			in.setDepartmentId(department.getId());
		} else {
			in.setDepartmentId(null);
		}
		return in != null ? !WebUtil.getUser().getDepartment().getId().equals(in.getDepartmentId()) : false;
	}

	protected void sanitizeInVals() {
		super.sanitizeInVals();
		if (department != null) {
			in.setDepartmentId(department.getId());
		} else {
			in.setDepartmentId(null);
		}
		if (!isNewDepartmentPasswordRequired()) {
			newDepartmentPassword = null;
		}
		if (!isOldDepartmentPasswordRequired()) {
			if (out != null && out.getDepartment().getId().equals(in != null ? in.getDepartmentId() : null)) {
				oldDepartmentPassword = newDepartmentPassword;
			} else {
				oldDepartmentPassword = null;
			}
		}
	}

	public String getNewDepartmentPasswordLabel() {
		if (department != null) {
			in.setDepartmentId(department.getId());
		} else {
			in.setDepartmentId(null);
		}
		return Messages.getMessage(MessageCodes.USER_NEW_DEPARTMENT_PASSWORD_LABEL,
				(in != null && in.getDepartmentId() != null) ? WebUtil.getDepartment(in.getDepartmentId()).getName() : null);
	}

	public String getOldDepartmentPasswordLabel() {
		return Messages.getMessage(MessageCodes.USER_OLD_DEPARTMENT_PASSWORD_LABEL, out != null ? out.getDepartment().getName() : null);
	}

	public List<String> getInventoryVisibleTabList() {
		return visibleTabListToList(in != null ? in.getVisibleInventoryTabList() : null);
	}

	public void setInventoryVisibleTabList(List<String> tabList) {
		if (in != null) {
			in.setVisibleInventoryTabList(visibleTabListToString(tabList));
		}
	}

	public List<String> getStaffVisibleTabList() {
		return visibleTabListToList(in != null ? in.getVisibleStaffTabList() : null);
	}

	public void setStaffVisibleTabList(List<String> tabList) {
		if (in != null) {
			in.setVisibleStaffTabList(visibleTabListToString(tabList));
		}
	}

	public List<String> getCourseVisibleTabList() {
		return visibleTabListToList(in != null ? in.getVisibleCourseTabList() : null);
	}

	public void setCourseVisibleTabList(List<String> tabList) {
		if (in != null) {
			in.setVisibleCourseTabList(visibleTabListToString(tabList));
		}
	}

	public List<String> getTrialVisibleTabList() {
		return visibleTabListToList(in != null ? in.getVisibleTrialTabList() : null);
	}

	public void setTrialVisibleTabList(List<String> tabList) {
		if (in != null) {
			in.setVisibleTrialTabList(visibleTabListToString(tabList));
		}
	}

	public List<String> getInputFieldVisibleTabList() {
		return visibleTabListToList(in != null ? in.getVisibleInputFieldTabList() : null);
	}

	public void setInputFieldVisibleTabList(List<String> tabList) {
		if (in != null) {
			in.setVisibleInputFieldTabList(visibleTabListToString(tabList));
		}
	}

	public List<String> getProbandVisibleTabList() {
		return visibleTabListToList(in != null ? in.getVisibleProbandTabList() : null);
	}

	public void setProbandVisibleTabList(List<String> tabList) {
		if (in != null) {
			in.setVisibleProbandTabList(visibleTabListToString(tabList));
		}
	}

	public List<String> getMassMailVisibleTabList() {
		return visibleTabListToList(in != null ? in.getVisibleMassMailTabList() : null);
	}

	public void setMassMailVisibleTabList(List<String> tabList) {
		if (in != null) {
			in.setVisibleMassMailTabList(visibleTabListToString(tabList));
		}
	}

	public List<String> getUserVisibleTabList() {
		return visibleTabListToList(in != null ? in.getVisibleUserTabList() : null);
	}

	public void setUserVisibleTabList(List<String> tabList) {
		if (in != null) {
			in.setVisibleUserTabList(visibleTabListToString(tabList));
		}
	}

	public List<String> getDepartmentVisibleTabList() {
		return visibleTabListToList(in != null ? in.getVisibleDepartmentTabList() : null);
	}

	public void setDepartmentVisibleTabList(List<String> tabList) {
		if (in != null) {
			in.setVisibleDepartmentTabList(visibleTabListToString(tabList));
		}
	}

	private static String visibleTabListToString(List<String> tabList) {
		StringBuilder result = new StringBuilder();
		if (tabList != null && tabList.size() > 0) {
			Iterator<String> it = tabList.iterator();
			while (it.hasNext()) {
				if (result.length() > 0) {
					result.append(WebUtil.TAB_ID_SEPARATOR_STRING);
				}
				result.append(it.next());
			}
		}
		return result.toString();
	}

	private void setInheritedProperties(boolean inherit) {
		setInheritedPropertiesMap(inherit, CommonUtil.USER_INHERITABLE_PROPERTIES);
		clearInheritedPropertiesTooltips();
	}

	public void enableInheritedProperties() {
		setInheritedProperties(true);
	}

	public void disableInheritedProperties() {
		setInheritedProperties(false);
	}

	@Override
	protected Collection<String> getInheritedProperties() {
		return in != null ? in.getInheritedProperties() : null;
	}

	public List<IDVO> completeDepartment(String query) {
		HashSet<Long> departmentIds = null;
		if (out != null && out.getDepartment() != null) {
			departmentIds = new HashSet<Long>(1);
			departmentIds.add(out.getDepartment().getId());
		}
		try {
			Collection departmentVOs = WebUtil.getServiceLocator().getToolsService().completeDepartment(WebUtil.getAuthentication(), query, departmentIds, null);
			IDVO.transformVoCollection(departmentVOs);
			return (List<IDVO>) departmentVOs;
		} catch (ClassCastException e) {
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		return new ArrayList<IDVO>();
	}

	public IDVO getDepartment() {
		if (department != null) {
			return IDVO.transformVo(department);
		}
		return null;
	}

	public void setDepartment(IDVO department) {
		if (department != null) {
			this.department = (DepartmentVO) department.getVo();
		} else {
			this.department = null;
		}
	}

	public void handleDepartmentSelect(SelectEvent event) {
	}

	public void handleDepartmentUnselect(UnselectEvent event) {
	}

	private void loadDepartment() {
		department = WebUtil.getDepartment(in.getDepartmentId());
	}

	@Override
	protected Collection<String> getUserDutyRosterCalendarFilters() {
		return in != null ? in.getDutyRosterCalendarFilters() : null;
	}

	@Override
	protected void setUserDutyRosterCalendarFilters(Collection<String> filters) {
		if (in != null) {
			in.getDutyRosterCalendarFilters().clear();
			in.getDutyRosterCalendarFilters().addAll(filters);
		}
	}

	@Override
	protected Collection<String> getUserInventoryBookingCalendarFilters() {
		return in != null ? in.getInventoryBookingCalendarFilters() : null;
	}

	@Override
	protected void setUserInventoryBookingCalendarFilters(Collection<String> filters) {
		if (in != null) {
			in.getInventoryBookingCalendarFilters().clear();
			in.getInventoryBookingCalendarFilters().addAll(filters);
		}
	}
}
