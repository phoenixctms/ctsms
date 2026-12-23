package org.phoenixctms.ctsms.web.model.user;

import java.util.Collection;
import java.util.Iterator;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.UserSettingsInVO;
import org.phoenixctms.ctsms.web.model.SessionScopeBean;
import org.phoenixctms.ctsms.web.model.shared.UserSettingsBeanBase;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.context.RequestContext;

@ManagedBean
@ViewScoped
public class UserSettingsBean extends UserSettingsBeanBase {

	private static final Integer GRAPH_MAX_USER_INSTANCES = 2;
	private static final Integer GRAPH_MAX_USER_PARENT_DEPTH = 1;
	private static final Integer GRAPH_MAX_USER_CHILDREN_DEPTH = 0;

	public static void copyUserOutToIn(UserSettingsInVO in, UserOutVO out) {
		if (in != null && out != null) {
			in.setId(out.getId());
			in.setLocale(out.getLocale());
			in.setShowTooltips(out.getShowTooltips());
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
				if (CommonUtil.USER_SETTINGS_INHERITABLE_PROPERTIES.contains(property)) {
					in.getInheritedProperties().add(property);
				}
			}
		}
	}

	private UserSettingsInVO in;
	private UserOutVO out;
	private String googleCalendarIcsUrl;
	private boolean googleCalendarIcsUrlFailed;
	private Long settingsVersion;
	private boolean logoutRequired;

	public UserSettingsBean() {
		super();
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess, String outcome) {
		if (logoutRequired) {
			// the saved settings could not be loaded into the session, so they apply with the next logon:
			logoutRequired = false;
			settingsVersion = null;
			WebUtil.logout();
			return;
		}
		RequestContext requestContext = RequestContext.getCurrentInstance();
		if (requestContext != null) {
			requestContext.addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
			if (settingsVersion != null) {
				// handleReload() reloads this page and tells the other windows to reload:
				requestContext.addCallbackParam(JSValues.AJAX_SETTINGS_VERSION.toString(), settingsVersion);
			}
		}
		settingsVersion = null;
	}

	@Override
	public String clearTableColumnsAction() {
		String outcome = super.clearTableColumnsAction();
		if (UPDATE_OUTCOME.equals(outcome) && WebUtil.isUserIdLoggedIn(getUserId())) {
			// tables already loaded keep their columns until the page is reloaded:
			WebUtil.getSessionScopeBean().getColumnManager().clear();
		}
		return outcome;
	}

	public UserSettingsInVO getIn() {
		return in;
	}

	public UserOutVO getOut() {
		return out;
	}

	@PostConstruct
	private void init() {
		loadUser();
		initIn();
		initSets();
	}

	private void initIn() {
		if (in == null) {
			in = new UserSettingsInVO();
		}
		copyUserOutToIn(in, out);
	}

	private void loadUser() {
		out = null;
		UserOutVO user = WebUtil.getUser();
		if (user != null) {
			out = WebUtil.getUser(user.getId(), GRAPH_MAX_USER_INSTANCES, GRAPH_MAX_USER_PARENT_DEPTH, GRAPH_MAX_USER_CHILDREN_DEPTH);
		}
	}

	@Override
	public String resetAction() {
		loadUser();
		initIn();
		initSets();
		return RESET_OUTCOME;
	}

	@Override
	public String updateAction() {
		UserSettingsInVO backup = new UserSettingsInVO(in);
		sanitizeInVals();
		try {
			out = WebUtil.getServiceLocator().getUserService().updateUserSettings(WebUtil.getAuthentication(), in);
			if (WebUtil.isUserIdLoggedIn(out.getId())) {
				// apply the new settings to the session, instead of a logout:
				SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean();
				if (sessionScopeBean.refreshLogon(true)) {
					settingsVersion = sessionScopeBean.getSettingsVersion();
				} else {
					logoutRequired = true;
				}
			}
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			return UPDATE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	@Override
	protected Long getUserId() {
		return in != null ? in.getId() : null;
	}

	@Override
	protected Long getParentId() {
		if (out != null && out.getParent() != null) {
			return out.getParent().getId();
		}
		return null;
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

	@Override
	protected void initSpecificSets() {
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	@Override
	public boolean isCreated() {
		return WebUtil.getSessionScopeBean().isLoggedIn();
	}

	@Override
	protected Collection<String> getInheritedProperties() {
		return in != null ? in.getInheritedProperties() : null;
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

	public boolean isShowGoogleCalendarUrl() {
		return WebUtil.isShowDutyRosterGoogleCalendarUrl();
	}

	/**
	 * The link holds a token that (by default) does not expire, so it is made on demand and not with every page.
	 */
	public void createGoogleCalendarIcsUrl() {
		googleCalendarIcsUrl = WebUtil.getDutyRosterGoogleCalendarIcsUrl();
		googleCalendarIcsUrlFailed = !isGoogleCalendarIcsUrlCreated();
	}

	public boolean isGoogleCalendarIcsUrlFailed() {
		return googleCalendarIcsUrlFailed;
	}

	public boolean isGoogleCalendarIcsUrlCreated() {
		return !CommonUtil.isEmptyString(googleCalendarIcsUrl);
	}

	public String getGoogleCalendarIcsUrl() {
		return googleCalendarIcsUrl;
	}
}
