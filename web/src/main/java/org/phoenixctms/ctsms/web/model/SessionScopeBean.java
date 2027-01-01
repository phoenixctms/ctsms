package org.phoenixctms.ctsms.web.model;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.SessionScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.PhaseId;
import jakarta.faces.model.SelectItem;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.apache.commons.codec.binary.Base64;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.security.PasswordCheckBusyException;
import org.phoenixctms.ctsms.security.PasswordReset;
import org.phoenixctms.ctsms.security.PasswordResetCodeUsedUpException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CommonUtil.EllipsisPlacement;
import org.phoenixctms.ctsms.util.FilterItemsStore;
import org.phoenixctms.ctsms.util.MaxSizeHashMap;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.vo.AuthProviderVO;
import org.phoenixctms.ctsms.vo.AnnouncementVO;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.OidcRequestVO;
import org.phoenixctms.ctsms.vo.OidcTokenVO;
import org.phoenixctms.ctsms.vo.LocaleVO;
import org.phoenixctms.ctsms.vo.PasswordOutVO;
import org.phoenixctms.ctsms.vo.PasswordPolicyVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.TimeZoneVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.web.SettingsVersionPhaseListener;
import org.phoenixctms.ctsms.web.component.datatable.ColumnManagementBean;
import org.phoenixctms.ctsms.web.util.DateUtil;
import org.phoenixctms.ctsms.web.util.DateUtil.DurationUnitOfTime;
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
import org.primefaces.model.menu.DefaultMenuItem;
import org.primefaces.model.menu.DefaultSubMenu;
import org.primefaces.PrimeFaces;
import org.primefaces.model.menu.DefaultMenuModel;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.menu.MenuModel;
import org.primefaces.model.StreamedContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

@Named
@SessionScoped
public class SessionScopeBean implements FilterItemsStore {

	private static final Logger logger = LoggerFactory.getLogger(SessionScopeBean.class);
	private static final String MENUITEM_CHECKED_STYLECLASS = "pi pi-check";
	private static final String TRUSTED_DEVICE_REQUEST_ATTRIBUTE = SessionScopeBean.class.getName() + ".trustedDevice";
	private static final String ANNOUNCEMENT_REQUEST_ATTRIBUTE = SessionScopeBean.class.getName() + ".announcement";

	private static AnnouncementVO getAnnouncement() {
		// the announcement query is not cached, so load it once per request only
		FacesContext context = FacesContext.getCurrentInstance();
		if (context != null && context.getAttributes().containsKey(ANNOUNCEMENT_REQUEST_ATTRIBUTE)) {
			return (AnnouncementVO) context.getAttributes().get(ANNOUNCEMENT_REQUEST_ATTRIBUTE);
		}
		AnnouncementVO announcement = null;
		try {
			announcement = WebUtil.getServiceLocator().getToolsService().getAnnouncement();
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		if (context != null) {
			context.getAttributes().put(ANNOUNCEMENT_REQUEST_ATTRIBUTE, announcement);
		}
		return announcement;
	}

	private static Collection<LocaleVO> getLocales() {
		Collection<LocaleVO> locales = null;
		try {
			locales = WebUtil.getServiceLocator().getSelectionSetService().getLocales(WebUtil.getAuthentication());
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		if (locales == null) {
			locales = new ArrayList<LocaleVO>();
		}
		return locales;
	}

	private static String getLoginOutcome(boolean success) {
		String refererBase64 = WebUtil.getParamValue(GetParamNames.REFERER);
		String referer = JsUtil.decodeBase64(refererBase64);
		HttpServletRequest request = ((HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest());
		StringBuilder viewId;
		if (success) {
			if (WebUtil.isTrustedReferer(referer, request) && !WebUtil.isLoginUrl(referer, request)) {
				try {
					viewId = new StringBuilder((new URL(referer)).getFile().substring(request.getContextPath().length()));
					if (viewId.toString().contains("?")) {
						viewId.append("&");
					} else {
						viewId.append("?");
					}
				} catch (MalformedURLException e) {
					viewId = new StringBuilder(Urls.PORTAL.value());
					viewId.append("?");
				}
			} else {
				viewId = new StringBuilder(Urls.PORTAL.value());
				viewId.append("?");
			}
		} else {
			viewId = new StringBuilder(Urls.LOGIN.value());
			if (WebUtil.isTrustedReferer(referer, request)) {
				viewId.append("?");
				viewId.append(GetParamNames.REFERER);
				viewId.append("=");
				viewId.append(refererBase64);
				viewId.append("&");
			} else {
				viewId.append("?");
			}
		}
		viewId.append("faces-redirect=true&includeViewParams=true");
		return viewId.toString();
	}

	public static Collection<TimeZoneVO> getTimeZones() {
		Collection<TimeZoneVO> timeZones = null;
		try {
			timeZones = WebUtil.getServiceLocator().getSelectionSetService().getTimeZones(WebUtil.getAuthentication());
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		if (timeZones == null) {
			timeZones = new ArrayList<TimeZoneVO>();
		}
		return timeZones;
	}

	private HashMap<String, HashMap<String, Map<String, String>>> filterMaps;
	private final static String IMAGE_STUB_MIME_TYPE = "image/png";
	private MaxSizeHashMap<Object, StreamedContent> imageStore;
	private ArrayList<SelectItem> filterBooleans;
	private ArrayList<SelectItem> filterInverseBooleans;
	private ArrayList<SelectItem> filterInputFieldTypes;
	private ArrayList<SelectItem> filterSexes;
	private ArrayList<SelectItem> filterVisitScheduleDateModes;
	private ArrayList<SelectItem> filterVisitScheduleDurations;
	private ArrayList<SelectItem> filterVisitScheduleOffsets;
	private ArrayList<SelectItem> filterRandomizationModes;
	private ArrayList<SelectItem> filterJobStates;
	private ArrayList<SelectItem> filterVariablePeriods;
	private ArrayList<SelectItem> filterVariablePeriodsWoExplicit;
	private ArrayList<SelectItem> filterEventImportances;
	private ArrayList<SelectItem> filterPaymentMethods;
	private ArrayList<SelectItem> filterDepartments;
	private ArrayList<SelectItem> filterInventoryCategories;
	private ArrayList<SelectItem> filterStaffCategories;
	private ArrayList<SelectItem> filterCourseCategories;
	private ArrayList<SelectItem> filterProbandCategories;
	private ArrayList<SelectItem> filterCourseParticipationStatusTypes;
	private ArrayList<SelectItem> filterTrialStatusTypes;
	private ArrayList<SelectItem> filterTrialTypes;
	private ArrayList<SelectItem> filterSponsoringTypes;
	private ArrayList<SelectItem> filterSurveyStatusTypes;
	private ArrayList<SelectItem> filterCvSections;
	private ArrayList<SelectItem> filterTrainingRecordSections;
	private ArrayList<SelectItem> filterContactDetailTypes;
	private ArrayList<SelectItem> filterLecturerCompetences;
	private ArrayList<SelectItem> filterTeamMemberRoles;
	private ArrayList<SelectItem> filterInventoryStatusTypes;
	private ArrayList<SelectItem> filterStaffStatusTypes;
	private ArrayList<SelectItem> filterProbandStatusTypes;
	private ArrayList<SelectItem> filterMaintenanceTypes;
	private ArrayList<SelectItem> filterTimelineEventTypes;
	private ArrayList<SelectItem> filterPersonProbandListStatusTypes;
	private ArrayList<SelectItem> filterAnimalProbandListStatusTypes;
	private ArrayList<SelectItem> filterProbandListStatusTypes;
	private ArrayList<SelectItem> filterVisitTypes;
	private ArrayList<SelectItem> filterPrivacyConsentStatusTypes;
	private ArrayList<SelectItem> filterAuthenticationTypes;
	private ArrayList<SelectItem> filterOtpAuthenticatorTypes;
	private ArrayList<SelectItem> filterAuthProviders;
	private ArrayList<SelectItem> filterEcrfFieldStatusTypes;
	private ArrayList<SelectItem> filterEcrfStatusTypes;
	private ArrayList<SelectItem> filterMassMailStatusTypes;
	private ArrayList<SelectItem> filterMassMailTypes;
	private ArrayList<SelectItem> filterLocales;
	private PasswordPolicyVO policy;
	// http://stackoverflow.com/questions/3841361/jsf-http-session-login
	private AuthenticationVO auth;
	private PasswordOutVO logon;
	private String newPassword;
	private String oldPassword;
	private int failedAttempts;
	private boolean authenticationFailed;
	private boolean localPasswordRequired;
	private OidcRequestVO oidcRequest;
	private String oidcRefererBase64;
	private boolean oidcSubmit;
	private boolean otpRequired;
	private String authenticationFailedMessage;
	private PasswordResetState passwordResetState;
	private boolean passwordResetDone;
	private String passwordResetCode;
	// the last request of this session, kept if it is cancelled: no further code is sent within the request interval
	private String passwordResetUsername;
	private String passwordResetToken;
	private long passwordResetTimestamp;
	private final ColumnManagementBean columnManager;
	// increases whenever the settings of the logged in user change, so pages rendered with the old settings are reloaded (SettingsVersionPhaseListener):
	private long settingsVersion;
	// requests that change something must carry it (CsrfFilter); the pages get it as form field and as JS variable:
	private volatile String csrfToken = createCsrfToken();

	/**
	 * The forgotten password dialog: off, asking for the user name, asking for the code and the new password.
	 */
	private enum PasswordResetState {
		NONE, REQUEST, CODE
	}

	private static String createCsrfToken() {
		byte[] token = new byte[32];
		new SecureRandom().nextBytes(token);
		return HexFormat.of().formatHex(token);
	}

	public String getCsrfToken() {
		return csrfToken;
	}

	/**
	 * A session id and a CSRF token known from before the login must not work after it.
	 */
	private void renewSession() {
		((HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest()).changeSessionId();
		csrfToken = createCsrfToken();
	}

	public SessionScopeBean() {
		auth = new AuthenticationVO();
		imageStore = new MaxSizeHashMap<Object, StreamedContent>(WebUtil.IMAGE_STORE_MAX_SIZE);
		columnManager = new ColumnManagementBean();
		settingsVersion = System.currentTimeMillis();
		logon = null;
		failedAttempts = 0;
		authenticationFailed = false;
		localPasswordRequired = false;
		otpRequired = false;
		authenticationFailedMessage = null;
		passwordResetState = PasswordResetState.NONE;
	}

	public synchronized void changePassword() {
		try {
			logon = WebUtil.getServiceLocator().getUserService().setPassword(auth, newPassword, oldPassword, false);
			auth.setPassword(newPassword);
			initSets();
			logout(JsUtil.encodeBase64(WebUtil.createViewUrl(Urls.USER, false, GetParamNames.USER_ID, logon.getInheritedUser().getId()), true), true);
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
	}

	private void clearAuthenticationFailedMessage() {
		authenticationFailed = false;
		localPasswordRequired = false;
		authenticationFailedMessage = null;
	}

	public synchronized AuthenticationVO getAuthentication() {
		// a copy: core writes into the credentials passed to a service (ErrorLogger obfuscates the passwords
		// until the call returns), and the session renews the jwt, while other requests of the session use them
		return new AuthenticationVO(auth);
	}

	public synchronized String getAuthenticationFailedMessage() {
		// i know, hack again....
		String authenticationFailedMessage = this.authenticationFailedMessage;
		clearAuthenticationFailedMessage();
		return authenticationFailedMessage;
	}

	public MenuModel getCourseEntityMenuModel() {
		return DynamicEntityMenu.getCourseEntityMenu().createMenuModel(this,
				Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getCourseHomeMenuModel() {
		return DynamicHomeMenu.getCourseHomeMenu().createMenuModel(this, Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public synchronized ArrayList<SelectItem> getFilterAnimalProbandListStatusTypes() {
		if (filterAnimalProbandListStatusTypes == null) {
			filterAnimalProbandListStatusTypes = WebUtil.getAllProbandListStatusTypes(false);
			filterAnimalProbandListStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterAnimalProbandListStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterAuthenticationTypes() {
		if (filterAuthenticationTypes == null) {
			filterAuthenticationTypes = WebUtil.getAuthenticationTypes();
			filterAuthenticationTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterAuthenticationTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterOtpAuthenticatorTypes() {
		if (filterOtpAuthenticatorTypes == null) {
			filterOtpAuthenticatorTypes = WebUtil.getOTPAuthenticatorTypes();
			filterOtpAuthenticatorTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterOtpAuthenticatorTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterAuthProviders() {
		if (filterAuthProviders == null) {
			filterAuthProviders = WebUtil.getAllAuthProviders();
			filterAuthProviders.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterAuthProviders;
	}

	public synchronized ArrayList<SelectItem> getFilterBooleans() {
		if (filterBooleans == null) {
			filterBooleans = WebUtil.getBooleans(false, false);
			filterBooleans.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterBooleans;
	}

	private HashMap<String, Map<String, String>> getFilterComponentMap() {
		if (filterMaps == null) {
			filterMaps = new HashMap<String, HashMap<String, Map<String, String>>>();
		}
		String viewMapId = WebUtil.getViewMapId();
		HashMap<String, Map<String, String>> componentMap;
		if (filterMaps.containsKey(viewMapId)) {
			componentMap = filterMaps.get(viewMapId);
		} else {
			componentMap = new HashMap<String, Map<String, String>>();
			filterMaps.put(viewMapId, componentMap);
		}
		return componentMap;
	}

	public synchronized ArrayList<SelectItem> getFilterContactDetailTypes() {
		if (filterContactDetailTypes == null) {
			filterContactDetailTypes = WebUtil.getAllContactDetailTypes();
			filterContactDetailTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterContactDetailTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterCourseCategories() {
		if (filterCourseCategories == null) {
			filterCourseCategories = WebUtil.getAllCourseCategories();
			filterCourseCategories.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterCourseCategories;
	}

	public synchronized ArrayList<SelectItem> getFilterCourseParticipationStatusTypes() {
		if (filterCourseParticipationStatusTypes == null) {
			filterCourseParticipationStatusTypes = WebUtil.getAllCourseParticipationStatusTypes();
			filterCourseParticipationStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterCourseParticipationStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterCvSections() {
		if (filterCvSections == null) {
			filterCvSections = WebUtil.getAllCvSections();
			filterCvSections.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterCvSections;
	}

	public synchronized ArrayList<SelectItem> getFilterTrainingRecordSections() {
		if (filterTrainingRecordSections == null) {
			filterTrainingRecordSections = WebUtil.getAllTrainingRecordSections();
			filterTrainingRecordSections.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterTrainingRecordSections;
	}

	/**
	 * Site names were changed (site L10n tab): the cached site lists are loaded again.
	 */
	public synchronized void clearDepartmentNames() {
		filterDepartments = null;
	}

	public synchronized ArrayList<SelectItem> getFilterDepartments() {
		if (filterDepartments == null) {
			filterDepartments = WebUtil.getAllDepartments();
			filterDepartments.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterDepartments;
	}

	public synchronized ArrayList<SelectItem> getFilterEcrfFieldStatusTypes() {
		if (filterEcrfFieldStatusTypes == null) {
			filterEcrfFieldStatusTypes = WebUtil.getAllEcrfFieldStatusTypes();
			filterEcrfFieldStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterEcrfFieldStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterEcrfStatusTypes() {
		if (filterEcrfStatusTypes == null) {
			filterEcrfStatusTypes = WebUtil.getAllEcrfStatusTypes();
			filterEcrfStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterEcrfStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterEventImportances() {
		if (filterEventImportances == null) {
			filterEventImportances = WebUtil.getEventImportances();
			filterEventImportances.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterEventImportances;
	}

	public synchronized ArrayList<SelectItem> getFilterInputFieldTypes() {
		if (filterInputFieldTypes == null) {
			filterInputFieldTypes = WebUtil.getInputFieldTypes();
			filterInputFieldTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterInputFieldTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterInventoryCategories() {
		if (filterInventoryCategories == null) {
			filterInventoryCategories = WebUtil.getAllInventoryCategories();
			filterInventoryCategories.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterInventoryCategories;
	}

	public synchronized ArrayList<SelectItem> getFilterInventoryStatusTypes() {
		if (filterInventoryStatusTypes == null) {
			filterInventoryStatusTypes = WebUtil.getAllInventoryStatusTypes();
			filterInventoryStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterInventoryStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterInverseBooleans() {
		if (filterInverseBooleans == null) {
			filterInverseBooleans = WebUtil.getBooleans(true, false);
			filterInverseBooleans.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterInverseBooleans;
	}

	public synchronized ArrayList<SelectItem> getFilterLecturerCompetences() {
		if (filterLecturerCompetences == null) {
			filterLecturerCompetences = WebUtil.getAllLecturerCompetences();
			filterLecturerCompetences.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterLecturerCompetences;
	}

	public synchronized ArrayList<SelectItem> getFilterLocales() {
		if (filterLocales == null) {
			filterLocales = WebUtil.getLocales();
			filterLocales.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterLocales;
	}

	public synchronized ArrayList<SelectItem> getFilterMaintenanceTypes() {
		if (filterMaintenanceTypes == null) {
			filterMaintenanceTypes = WebUtil.getAllMaintenanceTypes();
			filterMaintenanceTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterMaintenanceTypes;
	}

	public synchronized Map<String, String> getFilterMap(String id) {
		HashMap<String, Map<String, String>> componentMap = getFilterComponentMap();
		Map<String, String> filterMap;
		if (componentMap.containsKey(id)) {
			filterMap = componentMap.get(id);
		} else {
			filterMap = new HashMap<String, String>();
			componentMap.put(id, filterMap);
		}
		return filterMap;
	}

	public synchronized ArrayList<SelectItem> getFilterMassMailStatusTypes() {
		if (filterMassMailStatusTypes == null) {
			filterMassMailStatusTypes = WebUtil.getAllMassMailStatusTypes();
			filterMassMailStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterMassMailStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterMassMailTypes() {
		if (filterMassMailTypes == null) {
			filterMassMailTypes = WebUtil.getAllMassMailTypes();
			filterMassMailTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterMassMailTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterPaymentMethods() {
		if (filterPaymentMethods == null) {
			filterPaymentMethods = WebUtil.getPaymentMethods();
			filterPaymentMethods.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterPaymentMethods;
	}

	public synchronized ArrayList<SelectItem> getFilterPersonProbandListStatusTypes() {
		if (filterPersonProbandListStatusTypes == null) {
			filterPersonProbandListStatusTypes = WebUtil.getAllProbandListStatusTypes(true);
			filterPersonProbandListStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterPersonProbandListStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterPrivacyConsentStatusTypes() {
		if (filterPrivacyConsentStatusTypes == null) {
			filterPrivacyConsentStatusTypes = WebUtil.getAllPrivacyConsentStatusTypes();
			filterPrivacyConsentStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterPrivacyConsentStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterProbandCategories() {
		if (filterProbandCategories == null) {
			filterProbandCategories = WebUtil.getAllProbandCategories();
			filterProbandCategories.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterProbandCategories;
	}

	public synchronized ArrayList<SelectItem> getFilterProbandListStatusTypes() {
		if (filterProbandListStatusTypes == null) {
			filterProbandListStatusTypes = WebUtil.getAllProbandListStatusTypes(null);
			filterProbandListStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterProbandListStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterProbandStatusTypes() {
		if (filterProbandStatusTypes == null) {
			filterProbandStatusTypes = WebUtil.getAllProbandStatusTypes();
			filterProbandStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterProbandStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterRandomizationModes() {
		if (filterRandomizationModes == null) {
			filterRandomizationModes = WebUtil.getRandomizationModes();
			filterRandomizationModes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterRandomizationModes;
	}

	public synchronized ArrayList<SelectItem> getFilterJobStates() {
		if (filterJobStates == null) {
			filterJobStates = WebUtil.getJobStates();
			filterJobStates.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterJobStates;
	}

	public synchronized ArrayList<SelectItem> getFilterSexes() {
		if (filterSexes == null) {
			filterSexes = WebUtil.getSexes();
			filterSexes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterSexes;
	}

	public synchronized ArrayList<SelectItem> getFilterVisitScheduleDateModes() {
		if (filterVisitScheduleDateModes == null) {
			filterVisitScheduleDateModes = WebUtil.getVisitScheduleDateModes();
			filterVisitScheduleDateModes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterVisitScheduleDateModes;
	}

	public synchronized ArrayList<SelectItem> getFilterVisitScheduleOffsets() {
		if (filterVisitScheduleOffsets == null) {
			filterVisitScheduleOffsets = WebUtil.getVisitScheduleOffsets();
			filterVisitScheduleOffsets.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterVisitScheduleOffsets;
	}

	public synchronized ArrayList<SelectItem> getFilterVisitScheduleDurations() {
		if (filterVisitScheduleDurations == null) {
			filterVisitScheduleDurations = WebUtil.getVisitScheduleDurations();
			filterVisitScheduleDurations.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterVisitScheduleDurations;
	}

	public synchronized ArrayList<SelectItem> getFilterSponsoringTypes() {
		if (filterSponsoringTypes == null) {
			filterSponsoringTypes = WebUtil.getAllSponsoringTypes();
			filterSponsoringTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterSponsoringTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterStaffCategories() {
		if (filterStaffCategories == null) {
			filterStaffCategories = WebUtil.getAllStaffCategories();
			filterStaffCategories.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterStaffCategories;
	}

	public synchronized ArrayList<SelectItem> getFilterStaffStatusTypes() {
		if (filterStaffStatusTypes == null) {
			filterStaffStatusTypes = WebUtil.getAllStaffStatusTypes();
			filterStaffStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterStaffStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterSurveyStatusTypes() {
		if (filterSurveyStatusTypes == null) {
			filterSurveyStatusTypes = WebUtil.getAllSurveyStatusTypes();
			filterSurveyStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterSurveyStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterTeamMemberRoles() {
		if (filterTeamMemberRoles == null) {
			filterTeamMemberRoles = WebUtil.getAllTeamMemberRoles();
			filterTeamMemberRoles.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterTeamMemberRoles;
	}

	public synchronized ArrayList<SelectItem> getFilterTimelineEventTypes() {
		if (filterTimelineEventTypes == null) {
			filterTimelineEventTypes = WebUtil.getAllTimelineEventTypes();
			filterTimelineEventTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterTimelineEventTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterTrialStatusTypes() {
		if (filterTrialStatusTypes == null) {
			filterTrialStatusTypes = WebUtil.getAllTrialStatusTypes();
			filterTrialStatusTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterTrialStatusTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterTrialTypes() {
		if (filterTrialTypes == null) {
			filterTrialTypes = WebUtil.getAllTrialTypes();
			filterTrialTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterTrialTypes;
	}

	public synchronized ArrayList<SelectItem> getFilterVariablePeriods() {
		if (filterVariablePeriods == null) {
			filterVariablePeriods = WebUtil.getVariablePeriods();
			filterVariablePeriods.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterVariablePeriods;
	}

	public synchronized ArrayList<SelectItem> getFilterVariablePeriodsWoExplicit() {
		if (filterVariablePeriodsWoExplicit == null) {
			filterVariablePeriodsWoExplicit = WebUtil.getVariablePeriodsWoExplicit();
			filterVariablePeriodsWoExplicit.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterVariablePeriodsWoExplicit;
	}

	public synchronized ArrayList<SelectItem> getFilterVisitTypes() {
		if (filterVisitTypes == null) {
			filterVisitTypes = WebUtil.getAllVisitTypes();
			filterVisitTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterVisitTypes;
	}

	public synchronized boolean getHasUserIdentity() {
		if (logon != null && !otpRequired) {
			return logon.getInheritedUser().getIdentity() != null;
		}
		return false;
	}

	public synchronized StreamedContent getImage() {
		FacesContext context = FacesContext.getCurrentInstance();
		if (PhaseId.RENDER_RESPONSE.equals(context.getCurrentPhaseId())) {
			// So, we're rendering the view. Return a stub StreamedContent so that it will generate right URL.
			// The stub names a content type, or JSF looks one up for the resource name and logs that there is none (JSF1091).
			return DefaultStreamedContent.builder().stream(() -> null).contentType(IMAGE_STUB_MIME_TYPE).build();
		} else {
			// So, browser is requesting the image. Return a real StreamedContent with the image bytes.
			String uuid = WebUtil.getParamValue(GetParamNames.UUID);
			if (imageStore.containsKey(uuid)) {
				return imageStore.get(uuid);
			}
			return DefaultStreamedContent.builder().stream(() -> null).build();
		}
	}

	public synchronized String getInputDatePattern() {
		return CommonUtil.getInputDatePattern(logon != null && !otpRequired ? logon.getInheritedUser().getDateFormat() : null);
	}

	public synchronized String getInputDateTimePattern() {
		return CommonUtil.getInputDateTimePattern(logon != null && !otpRequired ? logon.getInheritedUser().getDateFormat() : null);
	}

	public MenuModel getInputFieldEntityMenuModel() {
		return DynamicEntityMenu.getInputFieldEntityMenu().createMenuModel(this,
				Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getInputFieldHomeMenuModel() {
		return DynamicHomeMenu.getInputFieldHomeMenu().createMenuModel(this,
				Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getInventoryEntityMenuModel() {
		return DynamicEntityMenu.getInventoryEntityMenu().createMenuModel(this,
				Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getInventoryHomeMenuModel() {
		return DynamicHomeMenu.getInventoryHomeMenu()
				.createMenuModel(this, Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public synchronized Locale getLocale() {
		if (logon != null) { // && !otpRequired) {
			return CommonUtil.localeFromString(logon.getInheritedUser().getLocale());
		}
		return WebUtil.getRequestLocale();
	}

	public synchronized String getLocalPassword() {
		return auth.getLocalPassword();
	}

	public synchronized PasswordOutVO getLogon() {
		return logon;
	}

	private static Long getRestApiJwtValidityPeriodSecs() {
		return WebUtil.getRestApiJwtValidityPeriodSecs();
	}

	private static Long getJwtExpirationEpochSecs(String jwt) {
		if (CommonUtil.isEmptyString(jwt)) {
			return null;
		}
		try {
			String[] parts = jwt.split("\\.");
			if (parts.length < 2) {
				return null;
			}
			String payload = parts[1].replace('-', '+').replace('_', '/');
			byte[] decoded = Base64.decodeBase64(payload);
			if (decoded == null || decoded.length == 0) {
				return null;
			}
			JsonElement json = new JsonParser().parse(new String(decoded, StandardCharsets.UTF_8));
			if (json != null && json.isJsonObject() && json.getAsJsonObject().has("exp")) {
				return json.getAsJsonObject().get("exp").getAsLong();
			}
		} catch (Exception e) {
			// ignore malformed token
		}
		return null;
	}

	private static boolean isJwtExpiringSoon(String jwt, long skewSecs) {
		if (CommonUtil.isEmptyString(jwt)) {
			return true;
		}
		Long expEpochSecs = getJwtExpirationEpochSecs(jwt);
		if (expEpochSecs == null) {
			// Core logon may issue a JWT without exp; web always sets lifetime from session_timeout.
			return true;
		}
		long nowEpochSecs = System.currentTimeMillis() / 1000L;
		// Re-issue when remaining lifetime exceeds the web session timeout.
		long remainingSecs = expEpochSecs.longValue() - nowEpochSecs;
		if (remainingSecs > getRestApiJwtValidityPeriodSecs().longValue()) {
			return true;
		}
		return nowEpochSecs >= expEpochSecs.longValue() - skewSecs;
	}

	public synchronized String getRestApiJwt() {
		// RestApi-related AJAX (e.g. keep-alive): re-issue only if rest_api_jwt_reissue_on_ajax, else skew renew.
		renewRestApiJwtIfRequired(true);
		if (isLoggedIn() && logon != null) {
			return logon.getJwt();
		}
		return null;
	}

	/**
	 * Always re-issue RestApi JWT — page render and FieldCalculation handleInit (Signup issue_jwt parity).
	 */
	public synchronized String reissueRestApiJwt() {
		if (!isLoggedIn() || logon == null || auth == null) {
			return null;
		}
		try {
			String jwt = WebUtil.getServiceLocator().getToolsService().issueJwt(auth, getRestApiJwtValidityPeriodSecs(), null);
			if (!CommonUtil.isEmptyString(jwt)) {
				logon.setJwt(jwt);
				auth.setJwt(jwt);
			}
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		return logon.getJwt();
	}

	public synchronized void renewRestApiJwtIfRequired() {
		renewRestApiJwtIfRequired(false);
	}

	private void renewRestApiJwtIfRequired(boolean allowAjaxForcedReissue) {
		if (!isLoggedIn() || logon == null || auth == null) {
			return;
		}
		boolean reissueOnAjax = allowAjaxForcedReissue
				&& Settings.getBoolean(SettingCodes.REST_API_JWT_REISSUE_ON_AJAX, Bundle.SETTINGS,
						DefaultSettings.REST_API_JWT_REISSUE_ON_AJAX);
		if (!reissueOnAjax && !isJwtExpiringSoon(logon.getJwt(),
				Settings.getInt(SettingCodes.JWT_REFRESH_SKEW_SECS, Bundle.SETTINGS, DefaultSettings.JWT_REFRESH_SKEW_SECS))) {
			return;
		}
		try {
			String jwt = WebUtil.getServiceLocator().getToolsService().issueJwt(auth, getRestApiJwtValidityPeriodSecs(), null);
			if (!CommonUtil.isEmptyString(jwt)) {
				logon.setJwt(jwt);
				auth.setJwt(jwt);
			}
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
	}

	public MenuModel getMassMailEntityMenuModel() {
		return DynamicEntityMenu.getMassMailEntityMenu().createMenuModel(this,
				Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getMassMailHomeMenuModel() {
		return DynamicHomeMenu.getMassMailHomeMenu().createMenuModel(this,
				Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getDepartmentEntityMenuModel() {
		return DynamicEntityMenu.getDepartmentEntityMenu().createMenuModel(this,
				Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getDepartmentHomeMenuModel() {
		return DynamicHomeMenu.getDepartmentHomeMenu().createMenuModel(this,
				Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public synchronized String getNewPassword() {
		return newPassword;
	}

	public synchronized String getOldPassword() {
		return oldPassword;
	}

	public synchronized String getPassword() {
		return auth.getPassword();
	}

	public synchronized PasswordPolicyVO getPasswordPolicy() {
		if (policy == null) {
			try {
				policy = WebUtil.getServiceLocator().getToolsService().getPasswordPolicy(WebUtil.getAuthentication());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (policy == null) {
				policy = new PasswordPolicyVO();
			}
		}
		return policy;
	}

	public String getPasswordPolicyMeterJson() {
		return WebUtil.getPasswordPolicyMeterJson(getPasswordPolicy());
	}

	public MenuModel getProbandEntityMenuModel() {
		return DynamicEntityMenu.getProbandEntityMenu().createMenuModel(this,
				Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getProbandHomeMenuModel() {
		return DynamicHomeMenu.getProbandHomeMenu().createMenuModel(this, Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public int getSessionTimeout() {
		FacesContext context = FacesContext.getCurrentInstance();
		return context.getExternalContext().getSessionMaxInactiveInterval();
	}

	public MenuModel getStaffEntityMenuModel() {
		return DynamicEntityMenu.getStaffEntityMenu()
				.createMenuModel(this, Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getStaffHomeMenuModel() {
		return DynamicHomeMenu.getStaffHomeMenu().createMenuModel(this, Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public String getStatusBarInfo() {
		// not synchronized, so the announcement service call does not block the other requests of the session.
		// works on a snapshot of the logon instead
		StringBuilder result = new StringBuilder();
		PasswordOutVO logon = getLoggedInLogon();
		if (logon != null) {
			AnnouncementVO announcementVO = getAnnouncement();
			boolean announcementShown = false;
			if (announcementVO != null) {
				result.append(announcementVO.getMessage());
				announcementShown = true;
			}
			boolean passwordExpiryShown = false;
			boolean logonLimitShown = false;
			if (isLocalAuthMethod(logon)) {
				Boolean isPasswordExpired = WebUtil
						.isPasswordExpired(DateUtil.addDayMinuteDelta(new Date(),
								Settings.getInt(SettingCodes.EXPIRATION_INFO_DAYS, Bundle.SETTINGS, DefaultSettings.EXPIRATION_INFO_DAYS), 0), logon);
				if (isPasswordExpired != null && isPasswordExpired) {
					if (announcementShown) {
						result.append(Messages.getString(MessageCodes.ANNOUNCEMENT_INFO_SEPARATOR));
					}
					result.append(Messages.getMessage(MessageCodes.PASSWORD_EXPIRATION_INFO, DateUtil.getDateTimeFormat().format(logon.getExpiration())));
					passwordExpiryShown = true;
				}
				if (logon.getLimitLogons()) {
					long logonsLeft = logon.getMaxSuccessfulLogons() - logon.getSuccessfulLogons();
					if (logonsLeft <= Settings.getLong(SettingCodes.EXPIRATION_INFO_LOGONS_LEFT, Bundle.SETTINGS, DefaultSettings.EXPIRATION_INFO_LOGONS_LEFT) && logonsLeft >= 0) {
						if (announcementShown && !passwordExpiryShown) {
							result.append(Messages.getString(MessageCodes.ANNOUNCEMENT_INFO_SEPARATOR));
						} else if (passwordExpiryShown) {
							result.append(Messages.getString(MessageCodes.PASSWORD_EXPIRATION_INFO_SEPARATOR));
							result.append(" ");
						}
						result.append(Messages.getMessage(MessageCodes.PASSWORD_LOGONS_LEFT_INFO, logonsLeft));
						logonLimitShown = true;
					}
				}
			}
			if (passwordExpiryShown || logonLimitShown) {
				if (logon.getProlongable()) {
					result.append(Messages.getString(MessageCodes.PASSWORD_EXPIRATION_INFO_SEPARATOR));
					if (!announcementShown) {
						result.append(Messages.getString(MessageCodes.ANNOUNCEMENT_INFO_SEPARATOR));
					} else {
						result.append(" ");
					}
					result.append(Messages.getString(MessageCodes.PASSWORD_EXPIRATION_INFO_RENEWAL_ADVICE));
				}
			} else if (announcementShown) {
				result.append(Messages.getString(MessageCodes.ANNOUNCEMENT_INFO_SEPARATOR));
				result.append(Messages.getMessage(MessageCodes.ANNOUNCEMENT_TIMESTAMP_INFO, DateUtil.getDateTimeFormat().format(announcementVO.getTimestamp())));
			}
			if (logon.getKeyPairCheckFailed()) {
				if (result.length() > 0) {
					result.append(Messages.getString(MessageCodes.ANNOUNCEMENT_INFO_SEPARATOR));
				}
				result.append(Messages.getString(MessageCodes.KEY_PAIR_CHECK_FAILED_INFO));
			}
		}
		return result.toString();
	}

	public synchronized String getTheme() {
		String theme = null;
		if (logon != null && !otpRequired) {
			theme = logon.getInheritedUser().getTheme();
		}
		if (theme == null || !Settings.getThemes().containsKey(theme)) { // none, or one of an earlier PrimeFaces version
			theme = Settings.getString(SettingCodes.DEFAULT_THEME, Bundle.SETTINGS, DefaultSettings.THEME);
			if (!Settings.getThemes().containsKey(theme)) {
				theme = DefaultSettings.THEME;
			}
		}
		return theme;
	}

	public synchronized String getTabOrientation() {
		String tabOrientation = null;
		if (logon != null && !otpRequired) {
			tabOrientation = logon.getInheritedUser().getTabOrientation();
		}
		if (tabOrientation != null && tabOrientation.length() > 0) {
			return tabOrientation;
		} else {
			return Settings.getString(SettingCodes.DEFAULT_TAB_ORIENTATION, Bundle.SETTINGS, DefaultSettings.TAB_ORIENTATION);
		}
	}

	public synchronized Collection<String> getDutyRosterCalendarFilters() {
		Collection<String> filters = null;
		if (logon != null && !otpRequired) {
			filters = logon.getInheritedUser().getDutyRosterCalendarFilters();
		}
		if (filters != null && filters.size() > 0) {
			return new ArrayList<String>(filters);
		} else {
			return Settings.getStringList(SettingCodes.DEFAULT_DUTY_ROSTER_CALENDAR_FILTERS, Bundle.SETTINGS, DefaultSettings.DEFAULT_DUTY_ROSTER_CALENDAR_FILTERS);
		}
	}

	public synchronized Collection<String> getInventoryBookingCalendarFilters() {
		Collection<String> filters = null;
		if (logon != null && !otpRequired) {
			filters = logon.getInheritedUser().getInventoryBookingCalendarFilters();
		}
		if (filters != null && filters.size() > 0) {
			return new ArrayList<String>(filters);
		} else {
			return Settings.getStringList(SettingCodes.DEFAULT_INVENTORY_BOOKING_CALENDAR_FILTERS, Bundle.SETTINGS, DefaultSettings.DEFAULT_INVENTORY_BOOKING_CALENDAR_FILTERS);
		}
	}

	public synchronized TimeZone getTimeZone() {
		if (logon != null) { // && !otpRequired) {
			return CommonUtil.timeZoneFromString(logon.getInheritedUser().getTimeZone());
		}
		return TimeZone.getDefault();
	}

	public MenuModel getTrialEntityMenuModel() {
		return DynamicEntityMenu.getTrialEntityMenu()
				.createMenuModel(this, Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getTrialHomeMenuModel() {
		return DynamicHomeMenu.getTrialHomeMenu().createMenuModel(this, Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public synchronized UserOutVO getInheritedUser() {
		if (logon != null && !otpRequired) {
			return logon.getInheritedUser();
		}
		return null;
	}

	public MenuModel getUserEntityMenuModel() {
		return DynamicEntityMenu.getUserEntityMenu().createMenuModel(this, Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public MenuModel getUserHomeMenuModel() {
		return DynamicHomeMenu.getUserHomeMenu().createMenuModel(this, Settings.getInt(SettingCodes.MAX_RECENT_ENTITIES, Bundle.SETTINGS, DefaultSettings.MAX_RECENT_ENTITIES));
	}

	public synchronized StaffOutVO getUserIdentity() {
		if (logon != null && !otpRequired) {
			return logon.getInheritedUser().getIdentity();
		}
		return null;
	}

	public synchronized String getUserIdentityName() {
		if (logon != null && !otpRequired) {
			StaffOutVO identity = logon.getInheritedUser().getIdentity();
			if (identity != null) {
				return CommonUtil.staffOutVOToString(identity);
			}
		}
		return "";
	}

	public synchronized String getUserIdentityString() {
		if (logon != null && !otpRequired) {
			return WebUtil.getUserIdentityString(logon.getInheritedUser());
		}
		return "";
	}

	public synchronized MenuModel getUserMenuModel() {
		return createUserMenuModel();
	}

	public synchronized String getUsername() {
		return auth.getUsername();
	}

	public synchronized boolean isExperimentalUser() {
		String username = getUsername();
		if (CommonUtil.isEmptyString(username)) {
			return false;
		}
		ArrayList<String> users = Settings.getStringList(SettingCodes.EXPERIMENTAL_USERS, Bundle.SETTINGS, DefaultSettings.EXPERIMENTAL_USERS);
		if (users == null) {
			return false;
		}
		for (int i = 0; i < users.size(); i++) {
			if (username.equals(users.get(i))) {
				return true;
			}
		}
		return false;
	}

	@PostConstruct
	private void init() {
		initSets();
	}

	private void initSets() {
		resetChangePasswordInputs();
		filterBooleans = null;
		filterInverseBooleans = null;
		filterInputFieldTypes = null;
		filterSexes = null;
		filterVisitScheduleDateModes = null;
		filterVisitScheduleDurations = null;
		filterVisitScheduleOffsets = null;
		filterRandomizationModes = null;
		filterJobStates = null;
		filterVariablePeriods = null;
		filterVariablePeriodsWoExplicit = null;
		filterEventImportances = null;
		filterPaymentMethods = null;
		filterDepartments = null;
		filterInventoryCategories = null;
		filterStaffCategories = null;
		filterCourseCategories = null;
		filterProbandCategories = null;
		filterCourseParticipationStatusTypes = null;
		filterTrialStatusTypes = null;
		filterTrialTypes = null;
		filterSponsoringTypes = null;
		filterSurveyStatusTypes = null;
		filterCvSections = null;
		filterTrainingRecordSections = null;
		filterContactDetailTypes = null;
		filterLecturerCompetences = null;
		filterTeamMemberRoles = null;
		filterInventoryStatusTypes = null;
		filterStaffStatusTypes = null;
		filterProbandStatusTypes = null;
		filterMaintenanceTypes = null;
		filterTimelineEventTypes = null;
		filterPersonProbandListStatusTypes = null;
		filterAnimalProbandListStatusTypes = null;
		filterProbandListStatusTypes = null;
		filterVisitTypes = null;
		filterPrivacyConsentStatusTypes = null;
		filterAuthenticationTypes = null;
		filterOtpAuthenticatorTypes = null;
		filterAuthProviders = null;
		filterEcrfFieldStatusTypes = null;
		filterEcrfStatusTypes = null;
		filterMassMailStatusTypes = null;
		filterMassMailTypes = null;
		filterLocales = null;
		policy = null;
		inventoryTabTitleMap = null;
		staffTabTitleMap = null;
		courseTabTitleMap = null;
		trialTabTitleMap = null;
		inputFieldTabTitleMap = null;
		probandTabTitleMap = null;
		massMailTabTitleMap = null;
		userTabTitleMap = null;
		departmentTabTitleMap = null;
		inventoryVisibleTabSet = null;
		staffVisibleTabSet = null;
		courseVisibleTabSet = null;
		trialVisibleTabSet = null;
		inputFieldVisibleTabSet = null;
		probandVisibleTabSet = null;
		massMailVisibleTabSet = null;
		userVisibleTabSet = null;
		departmentVisibleTabSet = null;
	}

	public synchronized boolean isAuthenticationFailed() {
		return authenticationFailed;
	}

	public synchronized boolean isCaptchaRequired() {
		int logonAttemptsCaptchaRequiredLimit;
		if (WebUtil.isTrustedHost()) {
			logonAttemptsCaptchaRequiredLimit = Settings.getInt(SettingCodes.TRUSTED_HOST_LOGON_ATTEMPTS_CAPTCHA_REQUIRED_LIMIT, Bundle.SETTINGS,
					DefaultSettings.TRUSTED_HOST_LOGON_ATTEMPTS_CAPTCHA_REQUIRED_LIMIT);
		} else {
			logonAttemptsCaptchaRequiredLimit = Settings.getInt(SettingCodes.UNTRUSTED_HOST_LOGON_ATTEMPTS_CAPTCHA_REQUIRED_LIMIT, Bundle.SETTINGS,
					DefaultSettings.UNTRUSTED_HOST_LOGON_ATTEMPTS_CAPTCHA_REQUIRED_LIMIT);
		}
		return logonAttemptsCaptchaRequiredLimit >= 0 && failedAttempts >= logonAttemptsCaptchaRequiredLimit;
	}

	public synchronized boolean isLocalAuthMethod() {
		return isLocalAuthMethod(getLoggedInLogon());
	}

	private synchronized PasswordOutVO getLoggedInLogon() {
		return logon != null && !otpRequired ? logon : null;
	}

	private static boolean isLocalAuthMethod(PasswordOutVO logon) {
		if (logon != null) {
			Boolean isLocal = WebUtil.isLocalAuthMethod(logon.getInheritedUser());
			if (isLocal != null) {
				return isLocal;
			}
		}
		return true;
	}

	public synchronized boolean isOtpRequired() {
		return otpRequired;
	}

	/**
	 * Whether the logon sent a one-time code (2FA by e-mail or SMS) instead of asking for one of an authenticator app.
	 */
	public synchronized boolean isOtpSent() {
		return logon != null && otpRequired && !CommonUtil.isEmptyString(logon.getOtpToken());
	}

	public synchronized boolean isLocalPasswordRequired() {
		return localPasswordRequired || (isOidcPending() && !isOidcSubmit());
	}

	public synchronized boolean isLoggedIn() {
		return logon != null && !otpRequired;
	}

	/**
	 * The host is within the trusted ip ranges, or the session comes from a remembered device of the user. The device is
	 * checked by the core again (it may have expired since the logon), once per request.
	 */
	public boolean isTrustedHost() {
		if (WebUtil.isTrustedHost()) {
			return true;
		}
		AuthenticationVO deviceAuth = null;
		Long userId = null;
		synchronized (this) {
			if (isLoggedIn() && !CommonUtil.isEmptyString(auth.getDeviceToken())) {
				deviceAuth = getAuthentication();
				userId = logon.getInheritedUser().getId();
			}
		}
		if (deviceAuth == null) {
			return false;
		}
		FacesContext context = FacesContext.getCurrentInstance();
		Boolean trustedDevice = context != null ? (Boolean) context.getAttributes().get(TRUSTED_DEVICE_REQUEST_ATTRIBUTE) : null;
		if (trustedDevice == null) {
			trustedDevice = false;
			try {
				PasswordOutVO password = WebUtil.getServiceLocator().getUserService().getPassword(deviceAuth, userId);
				trustedDevice = password != null && password.getTrustedHost();
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (context != null) {
				context.getAttributes().put(TRUSTED_DEVICE_REQUEST_ATTRIBUTE, trustedDevice);
			}
		}
		return trustedDevice;
	}

	public boolean isShowStatusBarInfo() {
		// not synchronized, so the announcement service call does not block the other requests of the session.
		// works on a snapshot of the logon instead
		PasswordOutVO logon = getLoggedInLogon();
		if (logon != null) {
			if (logon.getKeyPairCheckFailed() || getAnnouncement() != null) {
				return true;
			}
			if (isLocalAuthMethod(logon)) {
				Boolean isPasswordExpired = WebUtil.isPasswordExpired(
						DateUtil.addDayMinuteDelta(new Date(), Settings.getInt(SettingCodes.EXPIRATION_INFO_DAYS, Bundle.SETTINGS, DefaultSettings.EXPIRATION_INFO_DAYS), 0),
						logon);
				if (isPasswordExpired != null && isPasswordExpired) {
					return true;
				}
				if (logon.getLimitLogons()) {
					long logonsLeft = logon.getMaxSuccessfulLogons() - logon.getSuccessfulLogons();
					if (logonsLeft <= Settings.getLong(SettingCodes.EXPIRATION_INFO_LOGONS_LEFT, Bundle.SETTINGS, DefaultSettings.EXPIRATION_INFO_LOGONS_LEFT) && logonsLeft >= 0) {
						return true;
					}
				}
			}
		}
		return false;
	}

	public synchronized boolean isShowTooltips() {
		if (logon != null) { // && !otpRequired) {
			return logon.getInheritedUser().getShowTooltips();
		}
		return true;
	}

	/**
	 * A new model for each menu bar: its menu items are components of the view that shows them, so one view must not get the items of another
	 * (two windows of a session rendering at the same time moved them between their menu bars: IndexOutOfBoundsException).
	 */
	private MenuModel createUserMenuModel() {
		MenuModel userMenuModel = new DefaultMenuModel();
		if (logon != null && !otpRequired) {
			int menuItemLabelClipMaxLength = Settings.getInt(SettingCodes.MENU_ITEM_LABEL_CLIP_MAX_LENGTH, Bundle.SETTINGS, DefaultSettings.MENU_ITEM_LABEL_CLIP_MAX_LENGTH);
			DefaultSubMenu userMenu = new DefaultSubMenu();
			userMenu.setLabel(CommonUtil.clipString(getUserIdentityString(), menuItemLabelClipMaxLength, CommonUtil.DEFAULT_ELLIPSIS, EllipsisPlacement.TRAILING));
			userMenu.setIcon(WebUtil.MENUBAR_ICON_STYLECLASS + " ctsms-icon-activeuser");
			// http://forum.primefaces.org/viewtopic.php?f=3&t=14924&p=67335#p67335
			userMenu.setId("userMenu");
			userMenuModel.getElements().add(userMenu);
			StaffOutVO identity = getUserIdentity();
			if (identity != null) {
				DefaultMenuItem identityMenuItem = new DefaultMenuItem();
				identityMenuItem.setValue(CommonUtil.clipString(identity.getNameWithTitles(), menuItemLabelClipMaxLength, CommonUtil.DEFAULT_ELLIPSIS, EllipsisPlacement.TRAILING));
				identityMenuItem.setOnclick(MessageFormat.format("openStaff({0})", Long.toString(identity.getId())));
				identityMenuItem.setUrl("#");
				identityMenuItem.setIcon(WebUtil.MENUBAR_ICON_STYLECLASS + " ctsms-icon-identity");
				identityMenuItem.setId("identityMenuItem");
				userMenu.getElements().add(identityMenuItem);
			}
			int i;
			Locale userLocale = null;
			if (Settings.getBoolean(SettingCodes.SHOW_LOCALE_MENU, Bundle.SETTINGS, DefaultSettings.SHOW_LOCALE_MENU)) {
				if (userLocale == null) {
					userLocale = getLocale();
				}
				DefaultSubMenu localesMenu = new DefaultSubMenu();
				localesMenu.setLabel(Messages.getMessage(MessageCodes.CURRENT_LOCALE_LABEL, CommonUtil.localeToDisplayString(userLocale, userLocale)));
				localesMenu.setIcon(WebUtil.MENUBAR_ICON_STYLECLASS + " ctsms-icon-locale");
				localesMenu.setId("localesMenu");
				userMenu.getElements().add(localesMenu);
				i = 0;
				Iterator<LocaleVO> localesIt = getLocales().iterator();
				while (localesIt.hasNext()) {
					LocaleVO locale = localesIt.next();
					DefaultMenuItem localeMenuItem = new DefaultMenuItem();
					localeMenuItem.setValue(CommonUtil.clipString(locale.getName(), menuItemLabelClipMaxLength, CommonUtil.DEFAULT_ELLIPSIS,
							EllipsisPlacement.TRAILING));
					localeMenuItem.setCommand("#{sessionScopeBean.updateLocale('" + locale.getLanguage() + "')}");
					localeMenuItem.setOncomplete("handleReload(xhr, status, args)");
					localeMenuItem.setId("localeMenuItem_" + Integer.toString(i));
					if (CommonUtil.localeFromString(locale.getLanguage()).equals(userLocale)) {
						localeMenuItem.setIcon(MENUITEM_CHECKED_STYLECLASS);
					}
					localesMenu.getElements().add(localeMenuItem);
					i++;
				}
			}
			if (Settings.getBoolean(SettingCodes.SHOW_TIMEZONE_MENU, Bundle.SETTINGS, DefaultSettings.SHOW_TIMEZONE_MENU)) {
				if (userLocale == null) {
					userLocale = getLocale();
				}
				TimeZone userTimeZone = getTimeZone();
				DefaultSubMenu timeZonesMenu = new DefaultSubMenu();
				timeZonesMenu.setLabel(Messages.getMessage(MessageCodes.CURRENT_TIME_ZONE_LABEL, CommonUtil.timeZoneToDisplayString(userTimeZone, userLocale)));
				timeZonesMenu.setIcon(WebUtil.MENUBAR_ICON_STYLECLASS + " ctsms-icon-timezone");
				timeZonesMenu.setId("timeZonesMenu");
				userMenu.getElements().add(timeZonesMenu);
				DefaultSubMenu westTimeZonesMenu = new DefaultSubMenu();
				westTimeZonesMenu.setLabel(Messages.getString(MessageCodes.WEST_TIME_ZONE_LABEL));
				westTimeZonesMenu.setId("westTimeZonesMenu");
				timeZonesMenu.getElements().add(westTimeZonesMenu);
				DefaultSubMenu eastTimeZonesMenu = new DefaultSubMenu();
				eastTimeZonesMenu.setLabel(Messages.getString(MessageCodes.EAST_TIME_ZONE_LABEL));
				eastTimeZonesMenu.setId("eastTimeZonesMenu");
				timeZonesMenu.getElements().add(eastTimeZonesMenu);
				i = 0;
				Map<Integer, ArrayList<TimeZoneVO>> timeZonesByOffset = DateUtil.getTimeZoneByOffsets(getTimeZones());
				Iterator<Integer> it = timeZonesByOffset.keySet().iterator();
				while (it.hasNext()) {
					Integer timeZoneOffset = it.next();
					DefaultSubMenu offsetTimeZonesMenu = new DefaultSubMenu();
					offsetTimeZonesMenu.setLabel(Messages.getMessage(MessageCodes.OFFSET_TIME_ZONE_LABEL, DateUtil.getSignSymbol(timeZoneOffset),
							DateUtil.getDurationString(timeZoneOffset / 1000, DurationUnitOfTime.HOURS, DurationUnitOfTime.MINUTES, 0)));
					offsetTimeZonesMenu.setId("offsetTimeZonesMenu_" + Integer.toString(i));
					int j = 0;
					boolean timeZoneFound = false;
					Iterator<TimeZoneVO> timeZonesIt = timeZonesByOffset.get(timeZoneOffset).iterator();
					while (timeZonesIt.hasNext()) {
						TimeZoneVO timeZone = timeZonesIt.next();
						DefaultMenuItem timeZoneMenuItem = new DefaultMenuItem();
						timeZoneMenuItem.setValue(CommonUtil.clipString(timeZone.getName(), menuItemLabelClipMaxLength,
								CommonUtil.DEFAULT_ELLIPSIS, EllipsisPlacement.TRAILING));
						timeZoneMenuItem.setCommand("#{sessionScopeBean.updateTimeZone('" + timeZone.getTimeZoneID()
								+ "')}");
						timeZoneMenuItem.setOncomplete("handleReload(xhr, status, args)");
						timeZoneMenuItem.setId("timeZoneMenuItem_" + Integer.toString(i) + "_" + Integer.toString(j));
						if (CommonUtil.timeZoneFromString(timeZone.getTimeZoneID()).equals(userTimeZone)) {
							timeZoneMenuItem.setIcon(MENUITEM_CHECKED_STYLECLASS);
							timeZoneFound = true;
						}
						offsetTimeZonesMenu.getElements().add(timeZoneMenuItem);
						j++;
					}
					if (timeZoneFound) {
						offsetTimeZonesMenu.setIcon(MENUITEM_CHECKED_STYLECLASS);
					}
					DefaultSubMenu hemispehreTimeZoneMenu = null;
					if (timeZoneOffset < 0) {
						hemispehreTimeZoneMenu = westTimeZonesMenu;
					} else {
						hemispehreTimeZoneMenu = eastTimeZonesMenu;
					}
					hemispehreTimeZoneMenu.getElements().add(offsetTimeZonesMenu);
					if (timeZoneFound) {
						hemispehreTimeZoneMenu.setIcon(MENUITEM_CHECKED_STYLECLASS);
					}
					i++;
				}
			}
			if (Settings.getBoolean(SettingCodes.SHOW_THEME_MENU, Bundle.SETTINGS, DefaultSettings.SHOW_THEME_MENU)) {
				String userTheme = getTheme();
				DefaultSubMenu themesMenu = new DefaultSubMenu();
				themesMenu.setIcon(WebUtil.MENUBAR_ICON_STYLECLASS + " ctsms-icon-theme");
				themesMenu.setId("themesMenu");
				userMenu.getElements().add(themesMenu);
				i = 0;
				Map<String, String> themeMap = Settings.getThemes();
				Iterator<String> themesIt = themeMap.keySet().iterator();
				while (themesIt.hasNext()) {
					String themeName = themesIt.next();
					String themeDisplayName = themeMap.get(themeName);
					DefaultMenuItem themeMenuItem = new DefaultMenuItem();
					themeMenuItem.setValue(CommonUtil.clipString(themeDisplayName, menuItemLabelClipMaxLength, CommonUtil.DEFAULT_ELLIPSIS, EllipsisPlacement.TRAILING));
					themeMenuItem.setCommand("#{sessionScopeBean.updateTheme('" + themeName + "')}");
					themeMenuItem.setOncomplete("handleReload(xhr, status, args)");
					themeMenuItem.setId("themeMenuItem_" + Integer.toString(i));
					if (themeName.equals(userTheme)) {
						themeMenuItem.setIcon(MENUITEM_CHECKED_STYLECLASS);
						themesMenu.setLabel(Messages.getMessage(MessageCodes.CURRENT_THEME_LABEL, themeDisplayName));
					}
					themesMenu.getElements().add(themeMenuItem);
					i++;
				}
			}
			if (Settings.getBoolean(SettingCodes.SHOW_TOOLTIPS_MENU, Bundle.SETTINGS, DefaultSettings.SHOW_TOOLTIPS_MENU)) {
				boolean showTooltips = isShowTooltips();
				DefaultMenuItem tooltipMenuItem = new DefaultMenuItem();
				tooltipMenuItem.setValue(CommonUtil.clipString(showTooltips ? Messages.getString(MessageCodes.HIDE_TOOLTIPS) : Messages.getString(MessageCodes.SHOW_TOOLTIPS),
						menuItemLabelClipMaxLength, CommonUtil.DEFAULT_ELLIPSIS, EllipsisPlacement.TRAILING));
				tooltipMenuItem.setCommand("#{sessionScopeBean.updateShowTooltips(" + Boolean.toString(!showTooltips) + ")}");
				tooltipMenuItem.setOncomplete("handleReload(xhr, status, args)");
				tooltipMenuItem.setIcon(WebUtil.MENUBAR_ICON_STYLECLASS + " ctsms-icon-tooltip");
				tooltipMenuItem.setId("tooltipMenuItem");
				userMenu.getElements().add(tooltipMenuItem);
			}
			DefaultMenuItem changeSettingsMenuItem = new DefaultMenuItem();
			changeSettingsMenuItem.setValue(Messages.getString(MessageCodes.CHANGE_SETTINGS_MENU_ITEM_LABEL));
			changeSettingsMenuItem.setOnclick("openChangeSettings()");
			changeSettingsMenuItem.setUrl("#");
			changeSettingsMenuItem.setIcon(WebUtil.MENUBAR_ICON_STYLECLASS + " ctsms-icon-settings");
			changeSettingsMenuItem.setId("changeSettingsMenuItem");
			userMenu.getElements().add(changeSettingsMenuItem);
			if (isLocalAuthMethod()) {
				DefaultMenuItem changePasswordMenuItem = new DefaultMenuItem();
				changePasswordMenuItem.setValue(Messages.getString(MessageCodes.CHANGE_PASSWORD_MENU_ITEM_LABEL));
				changePasswordMenuItem.setOnclick("openChangePassword()");
				changePasswordMenuItem.setUrl("#");
				changePasswordMenuItem.setIcon(WebUtil.MENUBAR_ICON_STYLECLASS + " ctsms-icon-key");
				changePasswordMenuItem.setId("changePasswordMenuItem");
				userMenu.getElements().add(changePasswordMenuItem);
			}
			DefaultMenuItem logoutMenuItem = new DefaultMenuItem();
			logoutMenuItem.setValue(CommonUtil.clipString(Messages.getMessage(MessageCodes.LOGOUT_LABEL, logon.getInheritedUser().getName()), menuItemLabelClipMaxLength,
					CommonUtil.DEFAULT_ELLIPSIS, EllipsisPlacement.MID));
			logoutMenuItem.setCommand("#{sessionScopeBean.logout()}"); // empty brackets required here...
			logoutMenuItem.setIcon(WebUtil.MENUBAR_ICON_STYLECLASS + " ctsms-icon-exit");
			logoutMenuItem.setId("logoutMenuItem");
			userMenu.getElements().add(logoutMenuItem);
		}
		return userMenuModel;
	}

	private static String currentSessionId() {
		FacesContext context = FacesContext.getCurrentInstance();
		if (context == null) {
			return null;
		}
		Object session = context.getExternalContext().getSession(false);
		if (session instanceof HttpSession) {
			return ((HttpSession) session).getId();
		}
		return null;
	}

	public synchronized String login() {
		clearPasswordReset();
		logon = null;
		otpRequired = false;
		auth.setJwt(null);
		oidcSubmit = false;
		if (isOidcPending()) {
			auth.setPassword(null);
			auth.setUnlockKey(WebUtil.getUnlockKey(auth.getUsername()));
		}
		auth.setHost(WebUtil.getRemoteHost());
		String outcome;
		try {
			boolean trustedHost2faRequired = Settings.getBoolean(SettingCodes.TRUSTED_HOST_2FA_REQUIRED, Bundle.SETTINGS, DefaultSettings.TRUSTED_HOST_2FA_REQUIRED);
			auth.setOtpRequired(trustedHost2faRequired || !WebUtil.isTrustedHost());
			// a device remembered after a 2FA logon needs no 2FA and may decrypt, unless 2FA is required everywhere:
			auth.setRememberDevice(!trustedHost2faRequired);
			auth.setDeviceToken(trustedHost2faRequired ? null : WebUtil.getTrustedDeviceToken(auth.getUsername()));
			auth.setUserAgent(WebUtil.getUserAgent());
			logon = WebUtil.getServiceLocator().getToolsService().logon(auth, true, WebUtil.getRestApiJwtValidityPeriodSecs());
			renewSession();
			auth.setLocalPassword(null);
			auth.setJwt(logon.getJwt());
			WebUtil.setUnlockKey(auth.getUsername(), auth.getUnlockKey());
			clearOidc();
			clearAuthenticationFailedMessage();
			if (logon.getOtpRequired()) {
				otpRequired = true;
				outcome = getLoginOutcome(false);
			} else {
				ApplicationScopeBean.registerActiveUser(currentSessionId(), logon.getInheritedUser());
				WebUtil.setSessionTimeout();
				renewRestApiJwtIfRequired();
				failedAttempts = 0;
				outcome = getLoginOutcome(true);
			}
		} catch (ServiceException e) {
			failedAttempts++;
			authenticationFailed = true;
			authenticationFailedMessage = e.getMessage();
			outcome = getLoginOutcome(false);
		} catch (AuthenticationException e) {
			authenticationFailed = true;
			if (isOidcPending()) {
				auth.setLocalPassword(null);
				if (!AuthenticationExceptionCodes.OIDC_LOCAL_PASSWORD_REQUIRED.equals(e.getErrorCode())
						&& !AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD.equals(e.getErrorCode())) {
					clearOidc();
				}
			}
			if (AuthenticationExceptionCodes.LOCAL_PASSWORD_REQUIRED.equals(e.getErrorCode())
					|| AuthenticationExceptionCodes.OIDC_LOCAL_PASSWORD_REQUIRED.equals(e.getErrorCode())) {
				failedAttempts = 0;
				localPasswordRequired = true;
				authenticationFailedMessage = e.getMessage();
			} else {
				failedAttempts++;
				authenticationFailedMessage = getAuthenticationFailedMessage(e);
			}
			outcome = getLoginOutcome(false);
		} catch (AuthorisationException e) {
			failedAttempts++;
			authenticationFailed = true;
			authenticationFailedMessage = e.getMessage();
			outcome = getLoginOutcome(false);
		} catch (IllegalArgumentException e) {
			failedAttempts++;
			authenticationFailed = true;
			authenticationFailedMessage = e.getMessage();
			outcome = getLoginOutcome(false);
		} finally {
			initSets();
		}
		return outcome;
	}

	private void clearPasswordReset() {
		passwordResetState = PasswordResetState.NONE;
		passwordResetDone = false;
		passwordResetCode = null;
		newPassword = null;
	}

	/**
	 * A refused password is an exception of the password policy, wrapped by the service.
	 */
	/**
	 * Nobody is logged in: only the language of the page, for the messages.
	 */
	private AuthenticationVO getPasswordResetAuthentication() {
		AuthenticationVO result = new AuthenticationVO();
		result.setLocale(CommonUtil.localeToString(getLocale()));
		return result;
	}

	/**
	 * Why a login failed is not told by default. That a one-time code was not checked yet is: it comes after the right
	 * password only, and the user has to know to wait.
	 */
	private static String getAuthenticationFailedMessage(AuthenticationException e) {
		if (Settings.getBoolean(SettingCodes.HIDE_DETAILED_AUTHENTICATION_ERROR, Bundle.SETTINGS, DefaultSettings.HIDE_DETAILED_AUTHENTICATION_ERROR)
				&& !AuthenticationExceptionCodes.OTP_NOT_CHECKED.equals(e.getErrorCode())) {
			return Messages.getString(MessageCodes.OPAQUE_AUTHENTICATION_ERROR_MESSAGE);
		}
		return e.getMessage();
	}

	private void setPasswordResetFailed(Exception e) {
		Throwable cause = e.getCause();
		setPasswordResetFailed(cause instanceof IllegalArgumentException || cause instanceof PasswordCheckBusyException ? cause.getMessage() : e.getMessage());
	}

	private void setPasswordResetFailed(String message) {
		authenticationFailed = true;
		authenticationFailedMessage = message;
	}

	/**
	 * The login page asks for the name of the user who forgot the password.
	 */
	public synchronized String startPasswordReset() {
		if (!isLoggedIn()) {
			resetLogin();
			if (PasswordReset.isEnabled()) {
				passwordResetState = PasswordResetState.REQUEST;
			}
		}
		return getLoginOutcome(false);
	}

	/**
	 * Requests a code to set a new password. The answer does not tell whether one was sent.
	 */
	public synchronized String requestPasswordReset() {
		if (isLoggedIn() || !isPasswordResetPending()) {
			return resetLoginInputs();
		}
		clearAuthenticationFailedMessage();
		String username = auth.getUsername();
		if (username != null && username.equals(passwordResetUsername)) {
			long wait = passwordResetTimestamp + PasswordReset.getRequestIntervalSecs() * 1000l - System.currentTimeMillis();
			if (wait > 0l) {
				// no further code is sent yet, so the one sent already is the one to enter
				if (passwordResetToken != null) {
					passwordResetState = PasswordResetState.CODE;
				} else {
					setPasswordResetFailed(Messages.getMessage(MessageCodes.PASSWORD_RESET_REQUEST_TOO_EARLY, Long.toString((wait + 999l) / 1000l)));
				}
				return getLoginOutcome(false);
			}
		}
		failedAttempts++;
		try {
			passwordResetToken = WebUtil.getServiceLocator().getToolsService().requestPasswordReset(getPasswordResetAuthentication(), username);
			passwordResetUsername = username;
			passwordResetTimestamp = System.currentTimeMillis();
			passwordResetCode = null;
			passwordResetState = PasswordResetState.CODE;
		} catch (ServiceException | AuthenticationException | AuthorisationException | IllegalArgumentException e) {
			setPasswordResetFailed(e);
		}
		return getLoginOutcome(false);
	}

	/**
	 * Sets the new password with the code. The user logs in with it then.
	 */
	public synchronized String resetPassword() {
		if (isLoggedIn() || !isPasswordResetCodeRequired()) {
			return resetLoginInputs();
		}
		clearAuthenticationFailedMessage();
		try {
			WebUtil.getServiceLocator().getToolsService().resetPassword(getPasswordResetAuthentication(), passwordResetUsername, passwordResetToken, passwordResetCode,
					newPassword);
			resetLogin();
			auth.setUsername(passwordResetUsername);
			passwordResetToken = null;
			passwordResetDone = true;
		} catch (ServiceException e) {
			if (ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG.equals(e.getErrorCode())) {
				// the code is used up
				failedAttempts++;
				passwordResetToken = null;
				passwordResetCode = null;
				passwordResetState = PasswordResetState.REQUEST;
			} else if (e.getCause() instanceof PasswordResetCodeUsedUpException) {
				// a password the user had before: the code is used up too
				passwordResetToken = null;
				passwordResetCode = null;
				passwordResetState = PasswordResetState.REQUEST;
			}
			setPasswordResetFailed(e);
		} catch (AuthenticationException | AuthorisationException | IllegalArgumentException e) {
			setPasswordResetFailed(e);
		} finally {
			newPassword = null;
		}
		return getLoginOutcome(false);
	}

	/**
	 * The login page shows the forgotten password dialog instead of the login.
	 */
	public synchronized boolean isPasswordResetPending() {
		return !PasswordResetState.NONE.equals(passwordResetState);
	}

	public synchronized boolean isPasswordResetCodeRequired() {
		return PasswordResetState.CODE.equals(passwordResetState);
	}

	/**
	 * The new password was set: the login page confirms it.
	 */
	public synchronized boolean isPasswordResetDone() {
		return passwordResetDone;
	}

	public synchronized String getPasswordResetCode() {
		return passwordResetCode;
	}

	public synchronized void setPasswordResetCode(String passwordResetCode) {
		this.passwordResetCode = passwordResetCode;
	}

	/**
	 * The single sign-on (OpenID Connect) providers, each with a button on the login page.
	 */
	public Collection<AuthProviderVO> getOidcProviders() {
		return WebUtil.getAuthProviders(AuthenticationType.OIDC);
	}

	public String getOidcLoginLabel(AuthProviderVO provider) {
		return Messages.getMessage(MessageCodes.OIDC_LOGIN_LABEL, provider.getName());
	}

	/**
	 * Sends the browser to the single sign-on (OpenID Connect) provider, it returns to the OidcServlet.
	 */
	public synchronized String startOidcLogin(String provider) {
		resetLoginInputs();
		try {
			oidcRequest = WebUtil.getServiceLocator().getToolsService().createOidcRequest(provider, WebUtil.getHttpBaseUrl() + Urls.OIDC.value());
			oidcRefererBase64 = WebUtil.getParamValue(GetParamNames.REFERER);
			FacesContext.getCurrentInstance().getExternalContext().redirect(oidcRequest.getUrl());
			return null;
		} catch (ServiceException | AuthenticationException | AuthorisationException | IllegalArgumentException | IOException e) {
			setOidcFailed(e);
		}
		return getLoginOutcome(false);
	}

	/**
	 * The browser is back from the single sign-on provider. The login page submits itself then (login()), a direct login
	 * would miss the SameSite cookies.
	 *
	 * @return the referer parameter for the login page
	 */
	public synchronized String completeOidcLogin(String state, String code) {
		OidcRequestVO request = oidcRequest;
		oidcRequest = null; // works once
		if (!isLoggedIn()) {
			resetLogin();
			try {
				if (request == null || !request.getState().equals(state) || CommonUtil.isEmptyString(code)) {
					setOidcFailed(null);
				} else {
					OidcTokenVO token = WebUtil.getServiceLocator().getToolsService().getOidcToken(request, code);
					auth.setUsername(token.getUsername());
					auth.setIdToken(token.getIdToken());
					auth.setIdTokenNonce(request.getNonce());
					oidcSubmit = true;
				}
			} catch (ServiceException | AuthenticationException | AuthorisationException | IllegalArgumentException e) {
				setOidcFailed(e);
			}
		}
		return oidcRefererBase64;
	}

	private void setOidcFailed(Exception e) {
		if (e != null) {
			logger.warn("single sign-on failed: {}", e.toString());
		}
		clearOidc();
		authenticationFailed = true;
		authenticationFailedMessage = e instanceof AuthenticationException ? e.getMessage() : Messages.getString(MessageCodes.OPAQUE_AUTHENTICATION_ERROR_MESSAGE);
	}

	private void clearOidc() {
		oidcRequest = null;
		auth.setIdToken(null);
		auth.setIdTokenNonce(null);
		auth.setUnlockKey(null);
		oidcSubmit = false;
	}

	/**
	 * Logged in at the single sign-on provider, but not yet here.
	 */
	public synchronized boolean isOidcPending() {
		return !CommonUtil.isEmptyString(auth.getIdToken());
	}

	/**
	 * The login page submits itself: back from the single sign-on provider, and no captcha to solve.
	 */
	public synchronized boolean isOidcSubmit() {
		return isOidcPending() && oidcSubmit && !isCaptchaRequired();
	}

	public synchronized String getOtpRegistrationInfo() {
		if (logon != null && otpRequired) {
			try {
				return WebUtil.getServiceLocator().getUserService().getOTPRegistrationInfo(auth, logon.getInheritedUser().getId(), null);
			} catch (ServiceException e) {
			} catch (AuthenticationException e) {
			} catch (AuthorisationException e) {
			} catch (IllegalArgumentException e) {
			}
		}
		return null;
	}

	public synchronized String verifyOtp() {
		String outcome;
		if (logon != null && otpRequired) {
			try {
				String deviceToken = WebUtil.getServiceLocator().getUserService().verifyOTP(auth, logon.getInheritedUser().getId(), logon.getOtpToken(), null);
				renewSession();
				if (deviceToken != null) {
					// remember this browser; the rest of the session already counts as a trusted device:
					WebUtil.setTrustedDeviceToken(auth.getUsername(), deviceToken);
					auth.setDeviceToken(deviceToken);
					logon.setTrustedHost(true);
				}
				ApplicationScopeBean.registerActiveUser(currentSessionId(), logon.getInheritedUser());
				WebUtil.setSessionTimeout();
				renewRestApiJwtIfRequired();
				failedAttempts = 0;
				outcome = getLoginOutcome(true);
			} catch (ServiceException e) {
				logon = null;
				failedAttempts++;
				authenticationFailed = true;
				authenticationFailedMessage = e.getMessage();
				outcome = getLoginOutcome(false);
			} catch (AuthenticationException e) {
				logon = null;
				failedAttempts++;
				authenticationFailed = true;
				authenticationFailedMessage = getAuthenticationFailedMessage(e);
				outcome = getLoginOutcome(false);
			} catch (AuthorisationException e) {
				logon = null;
				failedAttempts++;
				authenticationFailed = true;
				authenticationFailedMessage = e.getMessage();
				outcome = getLoginOutcome(false);
			} catch (IllegalArgumentException e) {
				logon = null;
				failedAttempts++;
				authenticationFailed = true;
				authenticationFailedMessage = e.getMessage();
				outcome = getLoginOutcome(false);
			} finally {
				otpRequired = false;
				auth.setOtp(null);
				if (logon == null) {
					auth.setJwt(null);
				}
				initSets();
			}
		} else {
			logon = null;
			otpRequired = false;
			auth.setUsername(null);
			auth.setPassword(null);
			auth.setLocalPassword(null);
			auth.setOtp(null);
			auth.setJwt(null);
			clearAuthenticationFailedMessage();
			initSets();
			outcome = getLoginOutcome(false);
			//logon = null;
			//failedAttempts++;
			//authenticationFailed = true;
			//authenticationFailedMessage = Messages.getString(MessageCodes.AUTHENTICATION_ERROR_MESSAGE);
			//outcome = getLoginOutcome(false);
		}
		return outcome;
	}

	public synchronized void logout() {
		FacesContext context = FacesContext.getCurrentInstance();
		logout(WebUtil.getRefererBase64((HttpServletRequest) context.getExternalContext().getRequest()), false);
	}

	/**
	 * Logout after the user's own password was changed: the login page confirms the change.
	 */
	public synchronized void logoutPasswordChanged() {
		FacesContext context = FacesContext.getCurrentInstance();
		logout(WebUtil.getRefererBase64((HttpServletRequest) context.getExternalContext().getRequest()), true);
	}

	public ColumnManagementBean getColumnManager() {
		return columnManager;
	}

	private void logout(String redirectUrlBase64, boolean passwordChanged) {
		ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
		HttpServletRequest request = (HttpServletRequest) externalContext.getRequest();
		StringBuilder url = new StringBuilder(Urls.LOGIN.toString(request));
		String separator = "?";
		if (passwordChanged) {
			url.append(separator);
			url.append(GetParamNames.PASSWORD_CHANGED);
			url.append("=true");
			separator = "&";
		}
		if (!CommonUtil.isEmptyString(redirectUrlBase64)) {
			url.append(separator);
			url.append(GetParamNames.REFERER);
			url.append("=");
			url.append(redirectUrlBase64);
		}
		externalContext.invalidateSession();
		try {
			externalContext.redirect(url.toString());
		} catch (IOException e) {
			logger.warn("redirect to " + url + " failed", e);
		}
	}

	public synchronized StreamedContent putImage(Object key, byte[] image, String mimeType) {
		if (image != null && image.length > 0 && mimeType != null && mimeType.length() > 0) {
			return imageStore.put(key, DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(image)).contentType(mimeType).build());
		} else {
			return imageStore.remove(key);
		}
	}

	public synchronized void resetChangePasswordInputs() {
		newPassword = null;
		oldPassword = null;
	}

	public synchronized String resetLoginInputs() {
		resetLogin();
		return getLoginOutcome(false);
	}

	private void resetLogin() {
		clearPasswordReset();
		clearOidc();
		logon = null;
		otpRequired = false;
		auth.setUsername(null);
		auth.setPassword(null);
		auth.setLocalPassword(null);
		auth.setOtp(null);
		auth.setJwt(null);
		clearAuthenticationFailedMessage();
		initSets();
	}

	public synchronized boolean setFilterMap(String id, Map<String, String> filterMap) {
		Map<String, String> oldFilterMap = getFilterComponentMap().get(id);
		boolean equal;
		if (oldFilterMap != null && filterMap != null) {
			equal = oldFilterMap.equals(filterMap);
		} else if (oldFilterMap == null && filterMap == null) {
			equal = true;
		} else {
			equal = false;
		}
		if (!equal) {
			getFilterComponentMap().put(id, filterMap);
			return true;
		}
		return false;
	}

	public synchronized void setLocalPassword(String localPassword) {
		auth.setLocalPassword(localPassword);
	}

	public synchronized void setOtp(String otp) {
		auth.setOtp(otp);
	}

	public synchronized String getOtp() {
		return auth.getOtp();
	}

	public synchronized void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public synchronized void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}

	public synchronized void setPassword(String password) {
		auth.setPassword(password);
	}

	public synchronized void setUsername(String username) {
		auth.setUsername(username);
	}

	public synchronized boolean testPassword(String passwordToTest) {
		if (CommonUtil.isEmptyString(passwordToTest) && CommonUtil.isEmptyString(auth.getPassword())) {
			return true;
		} else if (CommonUtil.isEmptyString(passwordToTest) && !CommonUtil.isEmptyString(auth.getPassword())) {
			return false;
		} else if (!CommonUtil.isEmptyString(passwordToTest) && CommonUtil.isEmptyString(auth.getPassword())) {
			return false;
		} else {
			return passwordToTest.equals(auth.getPassword());
		}
	}

	public synchronized long getSettingsVersion() {
		return settingsVersion;
	}

	private void setLogon(PasswordOutVO newLogon) {
		if (newLogon != null) {
			if (logon != null && CommonUtil.isEmptyString(newLogon.getJwt())) {
				newLogon.setJwt(logon.getJwt());
			}
			if (logon != null && logon.getKeyPairCheckFailed()) {
				// only the login checks it
				newLogon.setKeyPairCheckFailed(true);
			}
			logon = newLogon;
			ApplicationScopeBean.registerActiveUser(currentSessionId(), logon.getInheritedUser());
		}
	}

	private void setSettingsLogon(PasswordOutVO newLogon) {
		if (newLogon != null) {
			setLogon(newLogon);
			// time based, so a version of a previous session in the same browser is never mistaken for a newer one:
			settingsVersion = Math.max(settingsVersion + 1l, System.currentTimeMillis());
			// this request already works with the new settings, so it must not be reloaded as stale (SettingsVersionPhaseListener):
			FacesContext context = FacesContext.getCurrentInstance();
			if (context != null) {
				context.getAttributes().put(SettingsVersionPhaseListener.SETTINGS_CHANGED_ATTRIBUTE, Boolean.TRUE);
			}
		}
	}

	/**
	 * Reloads the logged in user (with the inherited settings and the identity) after it was saved, so the changes
	 * apply without a new login. The settings version is advanced only once the session holds the saved user.
	 *
	 * @param settingsChanged
	 *            true if settings changed which the pages are rendered with (locale, time zone, date format, ...), so
	 *            the pages of the session are reloaded (see {@link #getSettingsVersion()})
	 * @return false if the user could not be reloaded: the session still has the old user then, so the caller should
	 *         log out, like before
	 */
	public synchronized boolean refreshLogon(boolean settingsChanged) {
		if (!isLoggedIn()) {
			return false;
		}
		PasswordOutVO newLogon = null;
		try {
			newLogon = WebUtil.getServiceLocator().getUserService().getPassword(auth, logon.getInheritedUser().getId());
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		if (newLogon == null) {
			return false;
		}
		try {
			if (settingsChanged) {
				setSettingsLogon(newLogon);
			} else {
				setLogon(newLogon);
			}
		} finally {
			initSets();
		}
		return true;
	}

	public synchronized void updateLocale(String locale) {
		boolean success = false;
		try {
			setSettingsLogon(WebUtil.getServiceLocator().getUserService().updateLocale(auth, locale));
			success = true;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		} finally {
			initSets();
		}
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), success);
			if (success) {
				requestContext.ajax().addCallbackParam(JSValues.AJAX_SETTINGS_VERSION.toString(), settingsVersion);
			}
		}
	}

	public synchronized void updateShowTooltips(boolean showTooltips) {
		boolean success = false;
		try {
			setSettingsLogon(WebUtil.getServiceLocator().getUserService().updateShowTooltips(auth, showTooltips));
			success = true;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		} finally {
			initSets();
		}
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), success);
			if (success) {
				requestContext.ajax().addCallbackParam(JSValues.AJAX_SETTINGS_VERSION.toString(), settingsVersion);
			}
		}
	}

	public synchronized void updateTheme(String theme) {
		boolean success = false;
		try {
			setSettingsLogon(WebUtil.getServiceLocator().getUserService().updateTheme(auth, theme));
			success = true;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		} finally {
			initSets();
		}
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), success);
			if (success) {
				requestContext.ajax().addCallbackParam(JSValues.AJAX_SETTINGS_VERSION.toString(), settingsVersion);
			}
		}
	}

	public synchronized void updateTimeZone(String timeZone) {
		boolean success = false;
		try {
			setSettingsLogon(WebUtil.getServiceLocator().getUserService().updateTimeZone(auth, timeZone));
			success = true;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		} finally {
			initSets();
		}
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), success);
			if (success) {
				requestContext.ajax().addCallbackParam(JSValues.AJAX_SETTINGS_VERSION.toString(), settingsVersion);
			}
		}
	}

	private Map<String, String> inventoryTabTitleMap;
	private Map<String, String> staffTabTitleMap;
	private Map<String, String> courseTabTitleMap;
	private Map<String, String> trialTabTitleMap;
	private Map<String, String> inputFieldTabTitleMap;
	private Map<String, String> probandTabTitleMap;
	private Map<String, String> massMailTabTitleMap;
	private Map<String, String> userTabTitleMap;
	private Map<String, String> departmentTabTitleMap;
	private Set<String> inventoryVisibleTabSet;
	private Set<String> staffVisibleTabSet;
	private Set<String> courseVisibleTabSet;
	private Set<String> trialVisibleTabSet;
	private Set<String> inputFieldVisibleTabSet;
	private Set<String> probandVisibleTabSet;
	private Set<String> massMailVisibleTabSet;
	private Set<String> userVisibleTabSet;
	private Set<String> departmentVisibleTabSet;

	public synchronized Map getInventoryTabTitles() {
		if (inventoryTabTitleMap == null) {
			inventoryTabTitleMap = new LinkedHashMap<String, String>();
			inventoryTabTitleMap.put("inventorytags", Messages.getString(MessageCodes.INVENTORY_TAGS_TAB_TITLE));
			inventoryTabTitleMap.put("inventorystatus", Messages.getString(MessageCodes.INVENTORY_STATUS_TAB_TITLE));
			inventoryTabTitleMap.put("inventorymaintenance", Messages.getString(MessageCodes.MAINTENANCE_ITEMS_TAB_TITLE));
			inventoryTabTitleMap.put("inventorybookings", Messages.getString(MessageCodes.INVENTORY_BOOKINGS_TAB_TITLE));
			inventoryTabTitleMap.put("inventorybookingsummary", Messages.getString(MessageCodes.INVENTORY_BOOKING_SUMMARY_TAB_LABEL));
			inventoryTabTitleMap.put("inventoryhyperlinks", Messages.getString(MessageCodes.INVENTORY_HYPERLINKS_TAB_TITLE));
			inventoryTabTitleMap.put("inventoryfiles", Messages.getString(MessageCodes.INVENTORY_FILES_TAB_TITLE));
			inventoryTabTitleMap.put("inventoryjournal", Messages.getString(MessageCodes.INVENTORY_JOURNAL_TAB_TITLE));
		}
		return inventoryTabTitleMap;
	}

	public synchronized Map getStaffTabTitles() {
		if (staffTabTitleMap == null) {
			staffTabTitleMap = new LinkedHashMap<String, String>();
			staffTabTitleMap.put("staffimage", Messages.getString(MessageCodes.STAFF_IMAGE_TAB_TITLE));
			staffTabTitleMap.put("stafftags", Messages.getString(MessageCodes.STAFF_TAGS_TAB_TITLE));
			staffTabTitleMap.put("staffcontactdetails", Messages.getString(MessageCodes.STAFF_CONTACT_DETAILS_TAB_TITLE));
			staffTabTitleMap.put("staffaddresses", Messages.getString(MessageCodes.STAFF_ADDRESSES_TAB_TITLE));
			staffTabTitleMap.put("staffstatus", Messages.getString(MessageCodes.STAFF_STATUS_TAB_TITLE));
			staffTabTitleMap.put("staffdutyrosterturns", Messages.getString(MessageCodes.STAFF_DUTY_ROSTER_TURNS_TAB_TITLE));
			staffTabTitleMap.put("cvpositions", Messages.getString(MessageCodes.CV_POSITIONS_TAB_TITLE));
			staffTabTitleMap.put("courseparticipationstatus", Messages.getString(MessageCodes.COURSE_PARTICIPATION_STATUS_TAB_TITLE));
			staffTabTitleMap.put("staffassociations", Messages.getString(MessageCodes.STAFF_ASSOCIATIONS_TAB_LABEL));
			staffTabTitleMap.put("staffhyperlinks", Messages.getString(MessageCodes.STAFF_HYPERLINKS_TAB_TITLE));
			staffTabTitleMap.put("stafffiles", Messages.getString(MessageCodes.STAFF_FILES_TAB_TITLE));
			staffTabTitleMap.put("staffjournal", Messages.getString(MessageCodes.STAFF_JOURNAL_TAB_TITLE));
		}
		return staffTabTitleMap;
	}

	public synchronized Map getCourseTabTitles() {
		if (courseTabTitleMap == null) {
			courseTabTitleMap = new LinkedHashMap<String, String>();
			courseTabTitleMap.put("lecturers", Messages.getString(MessageCodes.LECTURERS_TAB_TITLE));
			courseTabTitleMap.put("courseinventorybookings", Messages.getString(MessageCodes.COURSE_INVENTORY_BOOKINGS_TAB_TITLE));
			courseTabTitleMap.put("admincourseparticipationstatus", Messages.getString(MessageCodes.ADMIN_COURSE_PARTICIPATION_STATUS_TAB_TITLE));
			courseTabTitleMap.put("coursehyperlinks", Messages.getString(MessageCodes.COURSE_HYPERLINKS_TAB_TITLE));
			courseTabTitleMap.put("coursefiles", Messages.getString(MessageCodes.COURSE_FILES_TAB_TITLE));
			courseTabTitleMap.put("coursejournal", Messages.getString(MessageCodes.COURSE_JOURNAL_TAB_TITLE));
		}
		return courseTabTitleMap;
	}

	public synchronized Map getTrialTabTitles() {
		if (trialTabTitleMap == null) {
			trialTabTitleMap = new LinkedHashMap<String, String>();
			trialTabTitleMap.put("trialtags", Messages.getString(MessageCodes.TRIAL_TAGS_TAB_TITLE));
			trialTabTitleMap.put("teammembers", Messages.getString(MessageCodes.TEAM_MEMBERS_TAB_TITLE));
			trialTabTitleMap.put("timelineevents", Messages.getString(MessageCodes.TIMELINE_EVENTS_TAB_TITLE));
			trialTabTitleMap.put("trialinventorybookings", Messages.getString(MessageCodes.TRIAL_INVENTORY_BOOKINGS_TAB_TITLE));
			trialTabTitleMap.put("visits", Messages.getString(MessageCodes.VISITS_TAB_TITLE));
			trialTabTitleMap.put("probandgroups", Messages.getString(MessageCodes.PROBAND_GROUPS_TAB_TITLE));
			trialTabTitleMap.put("visitschedule", Messages.getString(MessageCodes.VISIT_SCHEDULE_TAB_TITLE));
			trialTabTitleMap.put("trialdutyrosterturns", Messages.getString(MessageCodes.TRIAL_DUTY_ROSTER_TURNS_TAB_TITLE));
			trialTabTitleMap.put("probandlistentrytags", Messages.getString(MessageCodes.PROBAND_LIST_ENTRY_TAGS_TAB_TITLE));
			trialTabTitleMap.put("randomizationlists", Messages.getString(MessageCodes.STRATIFICATION_RANDOMIZATION_LISTS_TAB_TITLE));
			trialTabTitleMap.put("inquiries", Messages.getString(MessageCodes.INQUIRIES_TAB_TITLE));
			trialTabTitleMap.put("inquiryvaluesdummy", Messages.getString(MessageCodes.TRIAL_INQUIRY_VALUE_DUMMY_TAB_LABEL));
			trialTabTitleMap.put("ecrfs", Messages.getString(MessageCodes.ECRFS_TAB_TITLE));
			trialTabTitleMap.put("ecrffields", Messages.getString(MessageCodes.ECRF_FIELDS_TAB_TITLE));
			trialTabTitleMap.put("probandlistentries", Messages.getString(MessageCodes.PROBAND_LIST_TAB_TITLE));
			trialTabTitleMap.put("trialecrfstatusentries", Messages.getString(MessageCodes.TRIALECRFSTATUSENTRIES_TAB_LABEL));
			trialTabTitleMap.put("trialecrffieldstatusentries", Messages.getString(MessageCodes.ECRF_FIELD_STATUS_TAB_TITLE));
			trialTabTitleMap.put("reimbursements", Messages.getString(MessageCodes.REIMBURSEMENTS_TAB_LABEL));
			trialTabTitleMap.put("trialassociations", Messages.getString(MessageCodes.TRIAL_ASSOCIATIONS_TAB_LABEL));
			trialTabTitleMap.put("trialhyperlinks", Messages.getString(MessageCodes.TRIAL_HYPERLINKS_TAB_TITLE));
			trialTabTitleMap.put("trialjobs", Messages.getString(MessageCodes.TRIAL_JOBS_TAB_TITLE));
			trialTabTitleMap.put("trialfiles", Messages.getString(MessageCodes.TRIAL_FILES_TAB_TITLE));
			trialTabTitleMap.put("trialjournal", Messages.getString(MessageCodes.TRIAL_JOURNAL_TAB_TITLE));
		}
		return trialTabTitleMap;
	}

	public synchronized Map getInputFieldTabTitles() {
		if (inputFieldTabTitleMap == null) {
			inputFieldTabTitleMap = new LinkedHashMap<String, String>();
			inputFieldTabTitleMap.put("inputfieldselectionsetvalue", Messages.getString(MessageCodes.SELECTION_SET_VALUES_TAB_TITLE));
			inputFieldTabTitleMap.put("inputfieldunit", Messages.getString(MessageCodes.INPUT_FIELD_UNITS_TAB_TITLE));
			inputFieldTabTitleMap.put("inputfieldl10n", Messages.getString(MessageCodes.INPUT_FIELD_L10N_TAB_LABEL));
			inputFieldTabTitleMap.put("inputfielddummy", Messages.getString(MessageCodes.INPUT_FIELD_PREVIEW_TAB_LABEL));
			inputFieldTabTitleMap.put("inputfieldassociations", Messages.getString(MessageCodes.INPUT_FIELD_ASSOCIATIONS_TAB_LABEL));
			inputFieldTabTitleMap.put("inputfieldjobs", Messages.getString(MessageCodes.INPUT_FIELD_JOBS_TAB_TITLE));
			inputFieldTabTitleMap.put("inputfieldjournal", Messages.getString(MessageCodes.INPUT_FIELD_JOURNAL_TAB_TITLE));
		}
		return inputFieldTabTitleMap;
	}

	public synchronized Map getProbandTabTitles() {
		if (probandTabTitleMap == null) {
			probandTabTitleMap = new LinkedHashMap<String, String>();
			probandTabTitleMap.put("probandimage", Messages.getString(MessageCodes.PROBAND_IMAGE_TAB_TITLE));
			probandTabTitleMap.put("probandtags", Messages.getString(MessageCodes.PROBAND_TAGS_TAB_TITLE));
			probandTabTitleMap.put("probandcontactdetails", Messages.getString(MessageCodes.PROBAND_CONTACT_DETAILS_TAB_TITLE));
			probandTabTitleMap.put("probandrecipients", Messages.getString(MessageCodes.PROBAND_RECIPIENTS_TAB_TITLE));
			probandTabTitleMap.put("probandaddresses", Messages.getString(MessageCodes.PROBAND_ADDRESSES_TAB_TITLE));
			probandTabTitleMap.put("probandstatus", Messages.getString(MessageCodes.PROBAND_STATUS_TAB_TITLE));
			probandTabTitleMap.put("probandinventorybookings", Messages.getString(MessageCodes.PROBAND_INVENTORY_BOOKINGS_TAB_TITLE));
			probandTabTitleMap.put("diagnoses", Messages.getString(MessageCodes.DIAGNOSES_TAB_TITLE));
			probandTabTitleMap.put("procedures", Messages.getString(MessageCodes.PROCEDURES_TAB_TITLE));
			probandTabTitleMap.put("medications", Messages.getString(MessageCodes.MEDICATIONS_TAB_TITLE));
			probandTabTitleMap.put("inquiryvalues", Messages.getString(MessageCodes.INQUIRY_VALUES_TAB_LIST_TITLE));
			probandTabTitleMap.put("trialparticipations", Messages.getString(MessageCodes.TRIAL_PARTICIPATIONS_TAB_TITLE));
			probandTabTitleMap.put("probandvisitschedule", Messages.getString(MessageCodes.PROBAND_VISIT_SCHEDULE_TAB_TITLE));
			probandTabTitleMap.put("probandecrfstatusentries", Messages.getString(MessageCodes.PROBANDECRFSTATUSENTRIES_TAB_LABEL));
			probandTabTitleMap.put("probandecrfcharts", Messages.getString(MessageCodes.PROBANDECRFCHARTS_TAB_LABEL));
			probandTabTitleMap.put("bankaccounts", Messages.getString(MessageCodes.BANK_ACCOUNTS_TAB_TITLE));
			probandTabTitleMap.put("moneytransfers", Messages.getString(MessageCodes.MONEY_TRANSFERS_TAB_TITLE));
			probandTabTitleMap.put("probandjobs", Messages.getString(MessageCodes.PROBAND_JOBS_TAB_TITLE));
			probandTabTitleMap.put("probandfiles", Messages.getString(MessageCodes.PROBAND_FILES_TAB_TITLE));
			probandTabTitleMap.put("probandjournal", Messages.getString(MessageCodes.PROBAND_JOURNAL_TAB_TITLE));
		}
		return probandTabTitleMap;
	}

	public synchronized Map getMassMailTabTitles() {
		if (massMailTabTitleMap == null) {
			massMailTabTitleMap = new LinkedHashMap<String, String>();
			massMailTabTitleMap.put("massmailrecipients", Messages.getString(MessageCodes.MASS_MAIL_RECIPIENTS_TAB_TITLE));
			massMailTabTitleMap.put("massmailfiles", Messages.getString(MessageCodes.MASS_MAIL_FILES_TAB_TITLE));
			massMailTabTitleMap.put("massmailjournal", Messages.getString(MessageCodes.MASS_MAIL_JOURNAL_TAB_TITLE));
		}
		return massMailTabTitleMap;
	}

	public synchronized Map getUserTabTitles() {
		if (userTabTitleMap == null) {
			userTabTitleMap = new LinkedHashMap<String, String>();
			userTabTitleMap.put("setpassword", Messages.getString(MessageCodes.PASSWORD_TAB_TITLE));
			userTabTitleMap.put("trusteddevices", Messages.getString(MessageCodes.TRUSTED_DEVICES_TAB_TITLE));
			userTabTitleMap.put("authtokens", Messages.getString(MessageCodes.AUTH_TOKENS_TAB_TITLE));
			userTabTitleMap.put("setpermissions", Messages.getString(MessageCodes.USER_PERMISSION_PROFILES_TAB_TITLE));
			userTabTitleMap.put("userassociations", Messages.getString(MessageCodes.USER_ASSOCIATIONS_TAB_LABEL));
			userTabTitleMap.put("userjournal", Messages.getString(MessageCodes.USER_JOURNAL_TAB_TITLE));
		}
		return userTabTitleMap;
	}

	public synchronized Map getDepartmentTabTitles() {
		if (departmentTabTitleMap == null) {
			departmentTabTitleMap = new LinkedHashMap<String, String>();
			departmentTabTitleMap.put("departmentpassword", Messages.getString(MessageCodes.DEPARTMENT_PASSWORD_TAB_TITLE));
			departmentTabTitleMap.put("departmentl10n", Messages.getString(MessageCodes.DEPARTMENT_L10N_TAB_TITLE));
			departmentTabTitleMap.put("departmenttrustedhosts", Messages.getString(MessageCodes.DEPARTMENT_TRUSTED_HOSTS_TAB_TITLE));
			departmentTabTitleMap.put("departmentsignupsettings", Messages.getString(MessageCodes.DEPARTMENT_SIGNUP_SETTINGS_TAB_TITLE));
			departmentTabTitleMap.put("departmentsettings", Messages.getString(MessageCodes.DEPARTMENT_SETTINGS_TAB_TITLE));
			departmentTabTitleMap.put("departmentassociations", Messages.getString(MessageCodes.DEPARTMENT_ASSOCIATIONS_TAB_LABEL));
			departmentTabTitleMap.put("departmentjobs", Messages.getString(MessageCodes.DEPARTMENT_JOBS_TAB_TITLE));
			departmentTabTitleMap.put("departmentfiles", Messages.getString(MessageCodes.DEPARTMENT_FILES_TAB_TITLE));
			departmentTabTitleMap.put("departmentjournal", Messages.getString(MessageCodes.DEPARTMENT_JOURNAL_TAB_TITLE));
		}
		return departmentTabTitleMap;
	}

	private HashSet<String> getVisibleTabSet(String tabList) {
		HashSet<String> result = new HashSet<String>();
		if (tabList != null && tabList.length() > 0) {
			String[] tabIds = WebUtil.TAB_ID_SEPARATOR_REGEXP.split(tabList, -1);
			for (int i = 0; i < tabIds.length; i++) {
				if (tabIds[i].trim().length() > 0) {
					result.add(tabIds[i].trim());
				}
			}
		}
		return result;
	}

	public synchronized Set<String> getInventoryVisibleTabSet() {
		if (inventoryVisibleTabSet == null) {
			if (logon != null && !otpRequired) {
				inventoryVisibleTabSet = getVisibleTabSet(logon.getInheritedUser().getVisibleInventoryTabList());
			}
		}
		return inventoryVisibleTabSet;
	}

	public synchronized Set<String> getStaffVisibleTabSet() {
		if (staffVisibleTabSet == null) {
			if (logon != null && !otpRequired) {
				staffVisibleTabSet = getVisibleTabSet(logon.getInheritedUser().getVisibleStaffTabList());
			}
		}
		return staffVisibleTabSet;
	}

	public synchronized Set<String> getCourseVisibleTabSet() {
		if (courseVisibleTabSet == null) {
			if (logon != null && !otpRequired) {
				courseVisibleTabSet = getVisibleTabSet(logon.getInheritedUser().getVisibleCourseTabList());
			}
		}
		return courseVisibleTabSet;
	}

	public synchronized Set<String> getTrialVisibleTabSet() {
		if (trialVisibleTabSet == null) {
			if (logon != null && !otpRequired) {
				trialVisibleTabSet = getVisibleTabSet(logon.getInheritedUser().getVisibleTrialTabList());
			}
		}
		return trialVisibleTabSet;
	}

	public synchronized Set<String> getInputFieldVisibleTabSet() {
		if (inputFieldVisibleTabSet == null) {
			if (logon != null && !otpRequired) {
				inputFieldVisibleTabSet = getVisibleTabSet(logon.getInheritedUser().getVisibleInputFieldTabList());
			}
		}
		return inputFieldVisibleTabSet;
	}

	public synchronized Set<String> getProbandVisibleTabSet() {
		if (probandVisibleTabSet == null) {
			if (logon != null && !otpRequired) {
				probandVisibleTabSet = getVisibleTabSet(logon.getInheritedUser().getVisibleProbandTabList());
			}
		}
		return probandVisibleTabSet;
	}

	public synchronized Set<String> getMassMailVisibleTabSet() {
		if (massMailVisibleTabSet == null) {
			if (logon != null && !otpRequired) {
				massMailVisibleTabSet = getVisibleTabSet(logon.getInheritedUser().getVisibleMassMailTabList());
			}
		}
		return massMailVisibleTabSet;
	}

	public synchronized Set<String> getUserVisibleTabSet() {
		if (userVisibleTabSet == null) {
			if (logon != null && !otpRequired) {
				userVisibleTabSet = getVisibleTabSet(logon.getInheritedUser().getVisibleUserTabList());
			}
		}
		return userVisibleTabSet;
	}

	public synchronized Set<String> getDepartmentVisibleTabSet() {
		if (departmentVisibleTabSet == null) {
			if (logon != null && !otpRequired) {
				departmentVisibleTabSet = getVisibleTabSet(logon.getInheritedUser().getVisibleDepartmentTabList());
			}
		}
		return departmentVisibleTabSet;
	}
}
