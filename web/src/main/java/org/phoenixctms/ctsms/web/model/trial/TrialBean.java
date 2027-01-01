package org.phoenixctms.ctsms.web.model.trial;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;
import jakarta.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.HyperlinkModule;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.RandomizationMode;
import org.phoenixctms.ctsms.enumeration.TrialStatusAction;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.DepartmentVO;
import org.phoenixctms.ctsms.vo.SignatureVO;
import org.phoenixctms.ctsms.vo.TrialInVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.TrialRandomizationListVO;
import org.phoenixctms.ctsms.vo.TrialStatusActionVO;
import org.phoenixctms.ctsms.vo.TrialStatusTypeVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.web.model.IDVO;
import org.phoenixctms.ctsms.web.model.RandomizationModeSelector;
import org.phoenixctms.ctsms.web.model.RandomizationModeSelectorListener;
import org.phoenixctms.ctsms.web.model.VariablePeriodSelector;
import org.phoenixctms.ctsms.web.model.VariablePeriodSelectorListener;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.PrimeFaces;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;

@Named
@ViewScoped
public class TrialBean extends GenerateRandomListBean implements VariablePeriodSelectorListener, RandomizationModeSelectorListener {

	private static final int BLOCKING_PERIOD_PROPERTY_ID = 1;
	private static final int RANDOMIZATION_MODE_PROPERTY_ID = 1;

	public static void initTrialDefaultValues(TrialInVO in, UserOutVO user) {
		if (in != null) {
			in.setDepartmentId(user == null ? null : user.getDepartment().getId());
			in.setDescription(Messages.getString(MessageCodes.TRIAL_DESCRIPTION_PRESET));
			in.setSignupProbandList(Settings.getBoolean(SettingCodes.TRIAL_SIGNUP_PROBAND_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_SIGNUP_PROBAND_LIST_PRESET));
			in.setSignupInquiries(Settings.getBoolean(SettingCodes.TRIAL_SIGNUP_INQUIRIES_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_SIGNUP_INQUIRIES_PRESET));
			in.setSignupRandomize(Settings.getBoolean(SettingCodes.TRIAL_SIGNUP_RANDOMIZE_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_SIGNUP_RANDOMIZE_PRESET));
			in.setSignupDescription(Messages.getString(MessageCodes.TRIAL_SIGNUP_DESCRIPTION_PRESET));
			in.setId(null);
			in.setName(Messages.getString(MessageCodes.TRIAL_NAME_PRESET));
			in.setStatusId(null);
			in.setTitle(Messages.getString(MessageCodes.TRIAL_TITLE_PRESET));
			in.setVersion(null);
			in.setTypeId(null);
			in.setSponsoringId(null);
			in.setSurveyStatusId(null);
			in.setProbandAliasFormat(Messages.getString(MessageCodes.TRIAL_PROBAND_ALIAS_FORMAT_PRESET));
			in.setExclusiveProbands(Settings.getBoolean(SettingCodes.TRIAL_EXCLUSIVE_PROBANDS_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_EXCLUSIVE_PROBANDS_PRESET));
			in.setBlockingPeriod(Settings.getVariablePeriod(SettingCodes.TRIAL_BLOCKING_PERIOD_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_BLOCKING_PERIOD_PRESET));
			in.setBlockingPeriodDays(Settings.getLongNullable(SettingCodes.TRIAL_BLOCKING_PERIOD_DAYS_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_BLOCKING_PERIOD_DAYS_PRESET));
			in.setRecruitmentTarget(null);
			in.setRecruitmentStart(null);
			in.setRecruitmentEnd(null);
			in.setDutySelfAllocationLocked(Settings.getBoolean(SettingCodes.TRIAL_DUTY_SELF_ALLOCATION_LOCKED_PRESET, Bundle.SETTINGS,
					DefaultSettings.TRIAL_DUTY_SELF_ALLOCATION_LOCKED_PRESET));
			in.setDutySelfAllocationLockedUntil(null);
			in.setDutySelfAllocationLockedFrom(null);
			in.setRandomization(Settings.getRandomizationMode(SettingCodes.TRIAL_RANDOMIZATION_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_RANDOMIZATION_PRESET));
			in.setRandomizationList(null);
			in.setRandomizationLocked(Settings.getBoolean(SettingCodes.TRIAL_RANDOMIZATION_LOCKED_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_RANDOMIZATION_LOCKED_PRESET));
			in.setEcrfValueInputEnabled(
					Settings.getBoolean(SettingCodes.TRIAL_ECRF_VALUE_INPUT_ENABLED_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_ECRF_VALUE_INPUT_ENABLED_PRESET));
			in.setInquiryValueInputEnabled(
					Settings.getBoolean(SettingCodes.TRIAL_INQUIRY_VALUE_INPUT_ENABLED_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_INQUIRY_VALUE_INPUT_ENABLED_PRESET));
		}
	}

	private static Boolean statusTypeContainsAction(TrialStatusTypeVO statusType, TrialStatusAction statusAction) {
		if (statusType != null && statusAction != null) {
			Iterator<TrialStatusActionVO> it = statusType.getActions().iterator();
			while (it.hasNext()) {
				TrialStatusAction action = it.next().getAction();
				if (statusAction.equals(action)) {
					return true;
				}
			}
			return false;
		}
		return null;
	}

	private String password;
	private TrialInVO in;
	private TrialOutVO out;
	private SignatureVO signature;
	private ArrayList<SelectItem> statusTypes;
	private ArrayList<SelectItem> trialTypes;
	private ArrayList<SelectItem> sponsoringTypes;
	private ArrayList<SelectItem> surveyStatusTypes;
	private TrialStatusTypeVO trialStatusType;
	private HashMap<String, Object> tabCountMap;
	private HashMap<String, String> tabTitleMap;
	private VariablePeriodSelector blocking;
	private Collection<TrialStatusTypeVO> allStatusTypes;
	private String deferredDeleteReason;
	private RandomizationModeSelector randomizationMode;
	private TrialRandomizationListVO trialRandomizationList;
	private boolean randomizationListHidden;
	private DepartmentVO department;

	public TrialBean() {
		super();
		tabCountMap = new HashMap<String, Object>();
		tabTitleMap = new HashMap<String, String>();
		allStatusTypes = loadAllTrialStatusTypes();
		setBlocking(new VariablePeriodSelector(this, BLOCKING_PERIOD_PROPERTY_ID));
		setRandomization(new RandomizationModeSelector(this, RANDOMIZATION_MODE_PROPERTY_ID));
	}

	@Override
	public String addAction() {
		TrialInVO backup = new TrialInVO(in);
		in.setId(null);
		in.setVersion(null);
		sanitizeInVals();
		try {
			out = WebUtil.getServiceLocator().getTrialService().addTrial(WebUtil.getAuthentication(), in, null);
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.ADD_OPERATION_SUCCESSFUL);
			return ADD_OUTCOME;
		} catch (ServiceException | IllegalArgumentException | AuthorisationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} finally {
			password = null;
		}
		return ERROR_OUTCOME;
	}

	@Override
	protected void addGenerateRandomizationListWarnMessage() {
		if (getRandomizationMode() != null) {
			switch (getRandomizationMode()) {
				case GROUP_STRATIFIED:
				case TAG_SELECT_STRATIFIED:
					Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.STRATIFICATION_RANDOMIZATION_LIST_USED);
					break;
				default:
					break;
			}
		}
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_WINDOW_TITLE_BASE64.toString(), JsUtil.encodeBase64(getTitle(operationSuccess), false));
			requestContext.ajax().addCallbackParam(JSValues.AJAX_WINDOW_NAME.toString(), getWindowName(operationSuccess));
			requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
			requestContext.ajax().addCallbackParam(JSValues.AJAX_ROOT_ENTITY_CREATED.toString(), out != null);
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TRIAL_TAG_TAB_TITLE_BASE64, JSValues.AJAX_TRIAL_TAG_VALUE_COUNT,
					MessageCodes.TRIAL_TAGS_TAB_TITLE, MessageCodes.TRIAL_TAGS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_TRIAL_TAG_VALUE_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TEAM_MEMBER_TAB_TITLE_BASE64, JSValues.AJAX_TEAM_MEMBER_COUNT,
					MessageCodes.TEAM_MEMBERS_TAB_TITLE, MessageCodes.TEAM_MEMBERS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_TEAM_MEMBER_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TIMELINE_EVENT_TAB_TITLE_BASE64, JSValues.AJAX_TIMELINE_EVENT_COUNT,
					MessageCodes.TIMELINE_EVENTS_TAB_TITLE, MessageCodes.TIMELINE_EVENTS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_TIMELINE_EVENT_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TRIAL_INVENTORY_BOOKING_TAB_TITLE_BASE64, JSValues.AJAX_TRIAL_INVENTORY_BOOKING_COUNT,
					MessageCodes.TRIAL_INVENTORY_BOOKINGS_TAB_TITLE, MessageCodes.TRIAL_INVENTORY_BOOKINGS_TAB_TITLE_WITH_COUNT,
					tabCountMap.get(JSValues.AJAX_TRIAL_INVENTORY_BOOKING_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_VISIT_TAB_TITLE_BASE64, JSValues.AJAX_VISIT_COUNT, MessageCodes.VISITS_TAB_TITLE,
					MessageCodes.VISITS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_VISIT_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_PROBAND_GROUP_TAB_TITLE_BASE64, JSValues.AJAX_PROBAND_GROUP_COUNT,
					MessageCodes.PROBAND_GROUPS_TAB_TITLE, MessageCodes.PROBAND_GROUPS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_PROBAND_GROUP_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_VISIT_SCHEDULE_TAB_TITLE_BASE64, JSValues.AJAX_VISIT_SCHEDULE_ITEM_COUNT,
					MessageCodes.VISIT_SCHEDULE_TAB_TITLE, MessageCodes.VISIT_SCHEDULE_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_VISIT_SCHEDULE_ITEM_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TRIAL_DUTY_ROSTER_TURN_TAB_TITLE_BASE64, JSValues.AJAX_TRIAL_DUTY_ROSTER_TURN_COUNT,
					MessageCodes.TRIAL_DUTY_ROSTER_TURNS_TAB_TITLE, MessageCodes.TRIAL_DUTY_ROSTER_TURNS_TAB_TITLE_WITH_COUNT,
					tabCountMap.get(JSValues.AJAX_TRIAL_DUTY_ROSTER_TURN_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_PROBAND_LIST_ENTRY_TAG_TAB_TITLE_BASE64, JSValues.AJAX_PROBAND_LIST_ENTRY_TAG_COUNT,
					MessageCodes.PROBAND_LIST_ENTRY_TAGS_TAB_TITLE, MessageCodes.PROBAND_LIST_ENTRY_TAGS_TAB_TITLE_WITH_COUNT,
					tabCountMap.get(JSValues.AJAX_PROBAND_LIST_ENTRY_TAG_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_STRATIFICATION_RANDOMIZATION_LIST_TAB_TITLE_BASE64,
					JSValues.AJAX_STRATIFICATION_RANDOMIZATION_LIST_COUNT,
					MessageCodes.STRATIFICATION_RANDOMIZATION_LISTS_TAB_TITLE, MessageCodes.STRATIFICATION_RANDOMIZATION_LISTS_TAB_TITLE_WITH_COUNT,
					tabCountMap.get(JSValues.AJAX_STRATIFICATION_RANDOMIZATION_LIST_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_INQUIRY_TAB_TITLE_BASE64, JSValues.AJAX_INQUIRY_COUNT, MessageCodes.INQUIRIES_TAB_TITLE,
					MessageCodes.INQUIRIES_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_INQUIRY_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_ECRF_TAB_TITLE_BASE64, JSValues.AJAX_ECRF_COUNT,
					MessageCodes.ECRFS_TAB_TITLE, MessageCodes.ECRFS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_ECRF_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_ECRF_FIELD_TAB_TITLE_BASE64, JSValues.AJAX_ECRF_FIELD_COUNT,
					MessageCodes.ECRF_FIELDS_TAB_TITLE, MessageCodes.ECRF_FIELDS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_ECRF_FIELD_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_PROBAND_LIST_ENTRY_TAB_TITLE_BASE64, JSValues.AJAX_PROBAND_LIST_ENTRY_COUNT,
					MessageCodes.PROBAND_LIST_TAB_TITLE, MessageCodes.PROBAND_LIST_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_PROBAND_LIST_ENTRY_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_ECRF_FIELD_STATUS_TAB_TITLE_BASE64, JSValues.AJAX_ECRF_FIELD_STATUS_COUNT,
					MessageCodes.ECRF_FIELD_STATUS_TAB_TITLE, MessageCodes.ECRF_FIELD_STATUS_TAB_TITLE_WITH_COUNT,
					tabCountMap.get(JSValues.AJAX_ECRF_FIELD_STATUS_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TRIAL_HYPERLINK_TAB_TITLE_BASE64, JSValues.AJAX_TRIAL_HYPERLINK_COUNT,
					MessageCodes.TRIAL_HYPERLINKS_TAB_TITLE, MessageCodes.TRIAL_HYPERLINKS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_TRIAL_HYPERLINK_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TRIAL_JOB_TAB_TITLE_BASE64, JSValues.AJAX_TRIAL_JOB_COUNT,
					MessageCodes.TRIAL_JOBS_TAB_TITLE, MessageCodes.TRIAL_JOBS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_TRIAL_JOB_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TRIAL_FILE_TAB_TITLE_BASE64, JSValues.AJAX_TRIAL_FILE_COUNT,
					MessageCodes.TRIAL_FILES_TAB_TITLE, MessageCodes.TRIAL_FILES_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_TRIAL_FILE_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TRIAL_JOURNAL_TAB_TITLE_BASE64, JSValues.AJAX_TRIAL_JOURNAL_ENTRY_COUNT,
					MessageCodes.TRIAL_JOURNAL_TAB_TITLE, MessageCodes.TRIAL_JOURNAL_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_TRIAL_JOURNAL_ENTRY_COUNT.toString()));
		}
	}

	@Override
	protected String changeAction(Long id) {
		out = null;
		if (id != null) {
			try {
				out = WebUtil.getServiceLocator().getTrialService().getTrial(WebUtil.getAuthentication(), id);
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

	@Override
	public String deleteAction() {
		return deleteAction(in.getId());
	}

	@Override
	public String deleteAction(Long id) {
		try {
			out = WebUtil.getServiceLocator().getTrialService().deleteTrial(WebUtil.getAuthentication(), id,
					Settings.getBoolean(SettingCodes.TRIAL_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.TRIAL_DEFERRED_DELETE),
					false, deferredDeleteReason);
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

	public Collection<TrialStatusTypeVO> getAllStatusTypes() {
		return allStatusTypes;
	}

	public VariablePeriodSelector getBlocking() {
		return blocking;
	}

	public String getDeferredDeleteReason() {
		return deferredDeleteReason;
	}

	public TrialInVO getIn() {
		return in;
	}

	@Override
	public String getModifiedAnnotation() {
		if (out != null) {
			return WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
		} else {
			return super.getModifiedAnnotation();
		}
	}

	public TrialOutVO getOut() {
		return out;
	}

	public String getPassword() {
		return password;
	}

	@Override
	public VariablePeriod getPeriod(int property) {
		switch (property) {
			case BLOCKING_PERIOD_PROPERTY_ID:
				return this.in.getBlockingPeriod();
			default:
				return VariablePeriodSelectorListener.NO_SELECTION_VARIABLE_PERIOD;
		}
	}

	public RandomizationModeSelector getRandomization() {
		return randomizationMode;
	}

	@Override
	protected String getRandomizationList() {
		return in.getRandomizationList();
	}

	@Override
	protected RandomizationMode getRandomizationMode() {
		return this.in.getRandomization();
	}

	@Override
	public RandomizationMode getRandomizationMode(int property) {
		switch (property) {
			case RANDOMIZATION_MODE_PROPERTY_ID:
				return this.in.getRandomization();
			default:
				return RandomizationModeSelectorListener.NO_SELECTION_RANDOMIZATION_MODE;
		}
	}

	public boolean getShowTerminalStateMessage() {
		if (in.getStatusId() != null) {
			Collection<TrialStatusTypeVO> statusTypeVOs = null;
			try {
				statusTypeVOs = WebUtil.getServiceLocator().getSelectionSetService().getTrialStatusTypeTransitions(WebUtil.getAuthentication(), in.getStatusId());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (statusTypeVOs != null) {
				if (statusTypeVOs.size() > 1 || (statusTypeVOs.size() == 1 && !statusTypeVOs.iterator().next().getId().equals(in.getStatusId()))) {
					return false;
				} else {
					return true;
				}
			}
		}
		return false;
	}

	public SignatureVO getSignature() {
		return signature;
	}

	public ArrayList<SelectItem> getSponsoringTypes() {
		return sponsoringTypes;
	}

	public ArrayList<SelectItem> getStatusTypes() {
		return statusTypes;
	}

	public ArrayList<SelectItem> getSurveyStatusTypes() {
		return surveyStatusTypes;
	}

	public String getTabTitle(String tab) {
		return tabTitleMap.get(tab);
	}

	@Override
	public String getTitle() {
		return getTitle(WebUtil.getLongParamValue(GetParamNames.TRIAL_ID) == null);
	}

	private String getTitle(boolean operationSuccess) {
		if (out != null) {
			return Messages.getMessage(out.getDeferredDelete() ? MessageCodes.DELETED_TITLE : MessageCodes.TRIAL_TITLE, Long.toString(out.getId()),
					CommonUtil.trialOutVOToString(out));
		} else {
			return Messages.getString(operationSuccess ? MessageCodes.CREATE_NEW_TRIAL : MessageCodes.ERROR_LOADING_TRIAL);
		}
	}

	@Override
	protected Long getTrialId() {
		return this.in.getId();
	}

	public TrialStatusTypeVO getTrialStatusType() {
		return trialStatusType;
	}

	public boolean getTrialStatusTypePasswordRequired() {
		if (Settings.getBoolean(SettingCodes.TRIAL_STATUS_UPDATE_REQUIRES_PASSWORD, Bundle.SETTINGS,
				DefaultSettings.TRIAL_STATUS_UPDATE_REQUIRES_PASSWORD)) {
			return Boolean.TRUE.equals(statusTypeContainsAction(trialStatusType, TrialStatusAction.SIGN_TRIAL));
		} else {
			return false;
		}
	}

	public ArrayList<SelectItem> getTrialTypes() {
		return trialTypes;
	}

	@Override
	public String getWindowName() {
		return getWindowName(WebUtil.getLongParamValue(GetParamNames.TRIAL_ID) == null);
	}

	private String getWindowName(boolean operationSuccess) {
		if (out != null) {
			return String.format(JSValues.TRIAL_ENTITY_WINDOW_NAME.toString(), Long.toString(out.getId()), WebUtil.getWindowNameUniqueToken());
		} else {
			if (operationSuccess) {
				return String.format(JSValues.TRIAL_ENTITY_WINDOW_NAME.toString(), JSValues.NEW_ENTITY_WINDOW_NAME_SUFFIX.toString(), "");
			} else {
				Long trialId = WebUtil.getLongParamValue(GetParamNames.TRIAL_ID);
				if (trialId != null) {
					return String.format(JSValues.TRIAL_ENTITY_WINDOW_NAME.toString(), trialId.toString(), WebUtil.getWindowNameUniqueToken());
				} else {
					return String.format(JSValues.TRIAL_ENTITY_WINDOW_NAME.toString(), JSValues.NEW_ENTITY_WINDOW_NAME_SUFFIX.toString(), "");
				}
			}
		}
	}

	public void handleDutySelfAllocationLockedChange() {
	}

	public void handleStatusTypeChange() {
		loadTrialStatusType();
	}

	@PostConstruct
	private void init() {
		Long id = WebUtil.getLongParamValue(GetParamNames.TRIAL_ID);
		if (id != null) {
			this.load(id);
		} else {
			this.change();
		}
	}

	private void initIn() {
		if (in == null) {
			in = new TrialInVO();
		}
		if (out != null) {
			CommonUtil.copyTrialOutToIn(in, out);
		} else {
			initTrialDefaultValues(in, WebUtil.getUser());
		}
	}

	private void initSets() {
		password = null;
		tabCountMap.clear();
		tabTitleMap.clear();
		Object count = (out == null ? null : WebUtil.getTrialTagValueCount(in.getId()));
		tabCountMap.put(JSValues.AJAX_TRIAL_TAG_VALUE_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TRIAL_TAG_VALUE_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TRIAL_TAGS_TAB_TITLE, MessageCodes.TRIAL_TAGS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getTeamMemberCount(in.getId()));
		tabCountMap.put(JSValues.AJAX_TEAM_MEMBER_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TEAM_MEMBER_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TEAM_MEMBERS_TAB_TITLE, MessageCodes.TEAM_MEMBERS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getTimelineEventCount(in.getId()));
		tabCountMap.put(JSValues.AJAX_TIMELINE_EVENT_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TIMELINE_EVENT_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TIMELINE_EVENTS_TAB_TITLE, MessageCodes.TIMELINE_EVENTS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getTrialInventoryBookingCount(in.getId()));
		tabCountMap.put(JSValues.AJAX_TRIAL_INVENTORY_BOOKING_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TRIAL_INVENTORY_BOOKING_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TRIAL_INVENTORY_BOOKINGS_TAB_TITLE, MessageCodes.TRIAL_INVENTORY_BOOKINGS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getVisitCount(in.getId()));
		tabCountMap.put(JSValues.AJAX_VISIT_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_VISIT_COUNT.toString(), WebUtil.getTabTitleString(MessageCodes.VISITS_TAB_TITLE, MessageCodes.VISITS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getProbandGroupCount(in.getId()));
		tabCountMap.put(JSValues.AJAX_PROBAND_GROUP_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_PROBAND_GROUP_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.PROBAND_GROUPS_TAB_TITLE, MessageCodes.PROBAND_GROUPS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getVisitScheduleItemCount(in.getId(), null, false));
		tabCountMap.put(JSValues.AJAX_VISIT_SCHEDULE_ITEM_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_VISIT_SCHEDULE_ITEM_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.VISIT_SCHEDULE_TAB_TITLE, MessageCodes.VISIT_SCHEDULE_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getTrialDutyRosterCount(in.getId()));
		tabCountMap.put(JSValues.AJAX_TRIAL_DUTY_ROSTER_TURN_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TRIAL_DUTY_ROSTER_TURN_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TRIAL_DUTY_ROSTER_TURNS_TAB_TITLE, MessageCodes.TRIAL_DUTY_ROSTER_TURNS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getProbandListEntryTagCount(in.getId(), null));
		tabCountMap.put(JSValues.AJAX_PROBAND_LIST_ENTRY_TAG_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_PROBAND_LIST_ENTRY_TAG_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.PROBAND_LIST_ENTRY_TAGS_TAB_TITLE, MessageCodes.PROBAND_LIST_ENTRY_TAGS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getStratificationRandomizationListCount(in.getId()));
		tabCountMap.put(JSValues.AJAX_STRATIFICATION_RANDOMIZATION_LIST_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_STRATIFICATION_RANDOMIZATION_LIST_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.STRATIFICATION_RANDOMIZATION_LISTS_TAB_TITLE, MessageCodes.STRATIFICATION_RANDOMIZATION_LISTS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getInquiryTotalCount(in.getId(), null, null, false));
		tabCountMap.put(JSValues.AJAX_INQUIRY_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_INQUIRY_COUNT.toString(), WebUtil.getTabTitleString(MessageCodes.INQUIRIES_TAB_TITLE, MessageCodes.INQUIRIES_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getProbandListEntryCount(in.getId(), null, true));
		tabCountMap.put(JSValues.AJAX_PROBAND_LIST_ENTRY_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_PROBAND_LIST_ENTRY_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.PROBAND_LIST_TAB_TITLE, MessageCodes.PROBAND_LIST_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getEcrfCount(in.getId()));
		tabCountMap.put(JSValues.AJAX_ECRF_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_ECRF_COUNT.toString(), WebUtil.getTabTitleString(MessageCodes.ECRFS_TAB_TITLE, MessageCodes.ECRFS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getEcrfFieldCount(in.getId(), null));
		tabCountMap.put(JSValues.AJAX_ECRF_FIELD_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_ECRF_FIELD_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.ECRF_FIELDS_TAB_TITLE, MessageCodes.ECRF_FIELDS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null
				: WebUtil.getEcrfFieldStatusEntryCount(
						Settings.getEcrfFieldStatusQueue(SettingCodes.ECRF_FIELD_STATUS_QUEUE, Bundle.SETTINGS, DefaultSettings.ECRF_FIELD_STATUS_QUEUE), in.getId(), null, null,
						null, null,
						true));
		tabCountMap.put(JSValues.AJAX_ECRF_FIELD_STATUS_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_ECRF_FIELD_STATUS_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.ECRF_FIELD_STATUS_TAB_TITLE, MessageCodes.ECRF_FIELD_STATUS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getHyperlinkCount(HyperlinkModule.TRIAL_HYPERLINK, in.getId()));
		tabCountMap.put(JSValues.AJAX_TRIAL_HYPERLINK_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TRIAL_HYPERLINK_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TRIAL_HYPERLINKS_TAB_TITLE, MessageCodes.TRIAL_HYPERLINKS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getJobCount(JobModule.TRIAL_JOB, in.getId()));
		tabCountMap.put(JSValues.AJAX_TRIAL_JOB_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TRIAL_JOB_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TRIAL_JOBS_TAB_TITLE, MessageCodes.TRIAL_JOBS_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getFileCountSafe(FileModule.TRIAL_DOCUMENT, in.getId()));
		tabCountMap.put(JSValues.AJAX_TRIAL_FILE_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TRIAL_FILE_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TRIAL_FILES_TAB_TITLE, MessageCodes.TRIAL_FILES_TAB_TITLE_WITH_COUNT, count));
		count = (out == null ? null : WebUtil.getJournalCountSafe(JournalModule.TRIAL_JOURNAL, in.getId()));
		tabCountMap.put(JSValues.AJAX_TRIAL_JOURNAL_ENTRY_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_TRIAL_JOURNAL_ENTRY_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.TRIAL_JOURNAL_TAB_TITLE, MessageCodes.TRIAL_JOURNAL_TAB_TITLE_WITH_COUNT, count));
		loadDepartment();
		trialTypes = WebUtil.getVisibleTrialTypes(in.getTypeId());
		sponsoringTypes = WebUtil.getVisibleSponsoringTypes(in.getSponsoringId());
		surveyStatusTypes = WebUtil.getVisibleSurveyStatusTypes(in.getSurveyStatusId());
		Collection<TrialStatusTypeVO> statusTypeVOs = null;
		if (out != null) {
			try {
				statusTypeVOs = WebUtil.getServiceLocator().getSelectionSetService().getTrialStatusTypeTransitions(WebUtil.getAuthentication(), in.getStatusId());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		} else {
			try {
				statusTypeVOs = WebUtil.getServiceLocator().getSelectionSetService().getInitialTrialStatusTypes(WebUtil.getAuthentication());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		if (statusTypeVOs != null) {
			statusTypes = new ArrayList<SelectItem>(statusTypeVOs.size());
			Iterator<TrialStatusTypeVO> it = statusTypeVOs.iterator();
			while (it.hasNext()) {
				TrialStatusTypeVO typeVO = it.next();
				statusTypes.add(new SelectItem(typeVO.getId().toString(), typeVO.getName()));
			}
		} else {
			statusTypes = new ArrayList<SelectItem>();
		}
		loadTrialStatusType();
		loadTrialRandomizationList();
		loadSignature();
		if (trialRandomizationList != null && trialRandomizationList.getCodeCount() > 0) {
			Messages.addLocalizedMessageClientId("trialrandomizationlistMessages", FacesMessage.SEVERITY_WARN, MessageCodes.RANDOMIZATION_LIST_CODES_PRESENT,
					trialRandomizationList.getCodeCount());
		}
		deferredDeleteReason = (out == null ? null : out.getDeferredDeleteReason());
		if (out != null && out.isDeferredDelete()) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.MARKED_FOR_DELETION, deferredDeleteReason);
		}
	}

	public boolean isBlockingPeriodSelectorEnabled() {
		return this.in.isExclusiveProbands();
	}

	public boolean isBlockingPeriodSpinnerEnabled() {
		return (this.in.isExclusiveProbands() && (this.in.getBlockingPeriod() == null || VariablePeriod.EXPLICIT.equals(this.in.getBlockingPeriod())));
	}

	@Override
	public boolean isCreateable() {
		return WebUtil.getModuleEnabled(DBModule.TRIAL_DB);
	}

	@Override
	public boolean isCreated() {
		return out != null;
	}

	public boolean isDeferredDelete() {
		return Settings.getBoolean(SettingCodes.TRIAL_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.TRIAL_DEFERRED_DELETE);
	}

	@Override
	public boolean isEditable() {
		return WebUtil.getModuleEnabled(DBModule.TRIAL_DB) && super.isEditable();
	}

	@Override
	public boolean isRemovable() {
		return WebUtil.getModuleEnabled(DBModule.TRIAL_DB) && super.isRemovable();
	}

	public boolean isSignupRandomizeEnabled() {
		return this.in.getSignupProbandList();
	}

	public boolean isRandomizationLockedEnabled() {
		return this.in.getRandomization() != null;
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
			out = WebUtil.getServiceLocator().getTrialService().getTrial(WebUtil.getAuthentication(), id);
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

	private Collection<TrialStatusTypeVO> loadAllTrialStatusTypes() {
		try {
			return WebUtil.getServiceLocator().getSelectionSetService().getAllTrialStatusTypes(WebUtil.getAuthentication());
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		return new ArrayList<TrialStatusTypeVO>();
	}

	private void loadSignature() {
		signature = null;
		if (in.getId() != null) {
			try {
				signature = WebUtil.getServiceLocator().getTrialService().getTrialSignature(WebUtil.getAuthentication(), in.getId());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
	}

	private void loadTrialRandomizationList() {
		trialRandomizationList = null;
		randomizationListHidden = false;
		in.setRandomizationList(Settings.getString(SettingCodes.TRIAL_RANDOMIZATION_LIST_PRESET, Bundle.SETTINGS, DefaultSettings.TRIAL_RANDOMIZATION_LIST_PRESET));
		if (in.getId() != null) {
			try {
				trialRandomizationList = WebUtil.getServiceLocator().getTrialService().getTrialRandomizationList(WebUtil.getAuthentication(), in.getId());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				// not for this user: the list is neither shown nor sent with the trial, so saving the trial keeps it
				randomizationListHidden = true;
				in.setRandomizationList(null);
				if (in.getRandomization() != null) {
					switch (in.getRandomization()) {
						case GROUP_LIST:
						case TAG_SELECT_LIST:
						case TAG_TEXT_LIST:
							Messages.addMessageClientId("trialrandomizationlistMessages", FacesMessage.SEVERITY_INFO, e.getMessage());
							break;
						default:
							break;
					}
				}
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (trialRandomizationList != null) {
				in.setRandomizationList(trialRandomizationList.getRandomizationList());
			}
		}
	}

	/**
	 * If the user was allowed to see the list since the trial was loaded, saving it without the list would remove it.
	 */
	private void loadHiddenRandomizationList() {
		if (randomizationListHidden && in.getId() != null) {
			try {
				trialRandomizationList = WebUtil.getServiceLocator().getTrialService().getTrialRandomizationList(WebUtil.getAuthentication(), in.getId());
				randomizationListHidden = false;
				in.setRandomizationList(trialRandomizationList.getRandomizationList());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				// still hidden, the service keeps the list
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
	}

	public boolean isRandomizationListHidden() {
		return randomizationListHidden;
	}

	@Override
	public boolean isGenerateRandomizationListEnabled() {
		return !randomizationListHidden && super.isGenerateRandomizationListEnabled();
	}

	public TrialRandomizationListVO getTrialRandomizationList() {
		return trialRandomizationList;
	}

	private void loadTrialStatusType() {
		trialStatusType = WebUtil.getTrialStatusType(in.getStatusId());
	}

	@Override
	public String resetAction() {
		out = null;
		initIn();
		initSets();
		return RESET_OUTCOME;
	}

	private void sanitizeInVals() {
		if (department != null) {
			in.setDepartmentId(department.getId());
		} else {
			in.setDepartmentId(null);
		}
		if (!in.getDutySelfAllocationLocked()) {
			in.setDutySelfAllocationLockedUntil(null);
			in.setDutySelfAllocationLockedFrom(null);
		}
		if (in.getRandomization() == null) {
			in.setRandomizationList(null);
			in.setRandomizationLocked(false);
		}
		if (!in.getSignupProbandList()) {
			in.setSignupRandomize(false);
		}
		// signup...
	}

	public void setBlocking(VariablePeriodSelector validity) {
		this.blocking = validity;
	}

	public void setDeferredDeleteReason(String deferredDeleteReason) {
		this.deferredDeleteReason = deferredDeleteReason;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	@Override
	public void setPeriod(int property, VariablePeriod period) {
		switch (property) {
			case BLOCKING_PERIOD_PROPERTY_ID:
				this.in.setBlockingPeriod(period);
				break;
			default:
		}
	}

	public void setRandomization(RandomizationModeSelector randomizationMode) {
		this.randomizationMode = randomizationMode;
	}

	@Override
	protected void setRandomizationList(String randomizationList) {
		in.setRandomizationList(randomizationList);
	}

	@Override
	public void setRandomizationMode(int property, RandomizationMode mode) {
		switch (property) {
			case RANDOMIZATION_MODE_PROPERTY_ID:
				this.in.setRandomization(mode);
				break;
			default:
		}
	}

	@Override
	public String updateAction() {
		loadHiddenRandomizationList();
		sanitizeInVals();
		try {
			if (getTrialStatusTypePasswordRequired()) {
				WebUtil.testPassword(password);
			}
			out = WebUtil.getServiceLocator().getTrialService().updateTrial(WebUtil.getAuthentication(), in, null, false);
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			return UPDATE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} finally {
			password = null;
		}
		return ERROR_OUTCOME;
	}

	public void verifySignature() {
		try {
			signature = WebUtil.getServiceLocator().getTrialService().verifyTrialSignature(WebUtil.getAuthentication(), in.getId());
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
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

	public String getTrialSignupUrl() {
		if (out != null) {
			String signupUrlFormat = Settings.getString(SettingCodes.TRIAL_SIGNUP_URL, Bundle.SETTINGS, DefaultSettings.TRIAL_SIGNUP_URL);
			if (!CommonUtil.isEmptyString(signupUrlFormat)) {
				// {0} base URL, {1} trial id, {2} language of the user (e.g. for Signup's lang parameter)
				return MessageFormat.format(signupUrlFormat, WebUtil.getHttpBaseUrl(), Long.toString(out.getId()), WebUtil.getLocale().getLanguage());
			}
		}
		return null;
	}
}
