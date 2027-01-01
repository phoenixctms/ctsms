package org.phoenixctms.ctsms.web.model.proband;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;
import jakarta.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.InquiriesPDFVO;
import org.phoenixctms.ctsms.vo.InquiryValueInVO;
import org.phoenixctms.ctsms.vo.InquiryValueOutVO;
import org.phoenixctms.ctsms.vo.ProbandAddressOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.TrialStatusTypeVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;
import org.phoenixctms.ctsms.web.model.shared.InputValueDrafts;
import org.phoenixctms.ctsms.web.model.shared.InquiryValueBeanBase;
import org.phoenixctms.ctsms.web.model.shared.inputfield.InquiryInputModel;
import org.phoenixctms.ctsms.web.model.shared.inputfield.InquiryInputModelList;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.PrimeFaces;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

@Named
@ViewScoped
public class InquiryValueBean extends InquiryValueBeanBase {

	private Long probandId;
	private ProbandOutVO proband;
	private ProbandListEntryOutVO probandListEntry;
	private Collection<ProbandAddressOutVO> probandAddresses;
	private ArrayList<SelectItem> trials;
	private Long trialsWithoutInquiryValuesCount;
	private Long inquiryValuesCount;
	private Object[] totalCounts;
	private ArrayList<SelectItem> visits;
	private boolean inquiriesWithoutVisit;
	private Long signupInquiryCount;

	public InquiryValueBean() {
		super();
		probandId = null;
		proband = null;
		probandAddresses = null;
		trialsWithoutInquiryValuesCount = null;
		inquiryValuesCount = null;
		totalCounts = new Object[3];
		trials = new ArrayList<SelectItem>();
		visits = new ArrayList<SelectItem>();
		inquiriesWithoutVisit = true;
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		PrimeFaces requestContext = WebUtil.appendRequestContextCallbackTabTitleArgs(null, JSValues.AJAX_INQUIRY_VALUE_TAB_TITLE_BASE64, JSValues.AJAX_INQUIRY_VALUE_COUNT,
				MessageCodes.INQUIRY_VALUES_TAB_TITLE, MessageCodes.INQUIRY_VALUES_TAB_TITLE_WITH_COUNT, trialsWithoutInquiryValuesCount, totalCounts);
		if (operationSuccess && probandId != null) {
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_PROBAND_JOURNAL_TAB_TITLE_BASE64, JSValues.AJAX_PROBAND_JOURNAL_ENTRY_COUNT,
					MessageCodes.PROBAND_JOURNAL_TAB_TITLE, MessageCodes.PROBAND_JOURNAL_TAB_TITLE_WITH_COUNT,
					WebUtil.getJournalCountSafe(JournalModule.PROBAND_JOURNAL, probandId));
		}
		appendRequestContextCallbackInputModelValuesOutArgs(operationSuccess);
	}

	private boolean includeDrafts;
	private final InputValueDrafts<Long, InquiryValueInVO> drafts = new InputValueDrafts<Long, InquiryValueInVO>() {

		@Override
		protected Long getKey(InquiryValueInVO value) {
			return value.getInquiryId();
		}

		@Override
		protected boolean isEqual(InquiryValueInVO value, InquiryValueInVO savedValue) {
			return InquiryValueInVO.equalsExcluding(value, savedValue, EQUALS_EXCLUDES, true, true)
					&& isSameTime(value.getDateValue(), savedValue.getDateValue())
					&& isSameTime(value.getTimestampValue(), savedValue.getTimestampValue())
					&& isSameTime(value.getTimeValue(), savedValue.getTimeValue());
		}
	};

	@Override
	protected String changeAction(Long id) {
		drafts.clear();
		inquiryValuesOut = null;
		jsInquiryValuesOut = null;
		this.trialId = null;
		this.visitId = null;
		this.probandId = id;
		setFieldQuery(null);
		paginator.initPages(true, trialId);
		initIn(true, false);
		initSets();
		return CHANGE_OUTCOME;
	}

	@Override
	protected int getDefaultFieldsPerRow() {
		return Settings.getInt(SettingCodes.INQUIRY_VALUES_DEFAULT_FIELDS_PER_ROW, Bundle.SETTINGS, DefaultSettings.INQUIRY_VALUES_DEFAULT_FIELDS_PER_ROW);
	}

	@Override
	protected int getDefaultPageSize() {
		return Settings.getInt(SettingCodes.INQUIRY_VALUES_DEFAULT_PAGE_SIZE, Bundle.SETTINGS, DefaultSettings.INQUIRY_VALUES_DEFAULT_PAGE_SIZE);
	}

	public StreamedContent getInquiriesPdfStreamedContent(boolean blank) throws Exception {
		if (probandId != null) {
			try {
				InquiriesPDFVO inquiriesPdf = WebUtil.getServiceLocator().getProbandService().renderInquiries(WebUtil.getAuthentication(), null, probandId, true, null, blank);
				return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(inquiriesPdf.getDocumentDatas())).contentType(inquiriesPdf.getContentType().getMimeType()).name(inquiriesPdf.getFileName()).build();
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
				throw e;
			} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
				throw e;
			}
		}
		return null;
	}

	@Override
	protected InquiryInputModelList getInquiryInputModelList(
			ArrayList<InquiryValueInVO> values) {
		InquiryInputModelList inputModelList = new InquiryInputModelList(values);
		Iterator<InquiryInputModel> it = inputModelList.iterator();
		while (it.hasNext()) {
			it.next().setDrafts(drafts);
		}
		return inputModelList;
	}

	public String getInquiryPdfButtonLabel(boolean blank) {
		if (blank) {
			return Messages.getMessage(MessageCodes.BLANK_INQUIRY_PDF_BUTTON_LABEL, CommonUtil.trialOutVOToString(trial));
		} else {
			return Messages.getMessage(MessageCodes.INQUIRY_PDF_BUTTON_LABEL, CommonUtil.trialOutVOToString(trial));
		}
	}

	public StreamedContent getInquiryPdfStreamedContent(boolean blank) throws Exception {
		if (trialId != null && probandId != null) {
			try {
				InquiriesPDFVO inquiryPdf = WebUtil.getServiceLocator().getProbandService().renderInquiries(WebUtil.getAuthentication(), trialId, probandId, true, null, blank);
				return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(inquiryPdf.getDocumentDatas())).contentType(inquiryPdf.getContentType().getMimeType()).name(inquiryPdf.getFileName()).build();
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
				throw e;
			} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
				throw e;
			}
		}
		return null;
	}

	@Override
	public String getModifiedAnnotation() {
		if (inquiryValuesOut != null && inquiryValuesOut.size() > 0) {
			Long version = null;
			UserOutVO modifiedUser = null;
			Date modifiedTimestamp = null;
			Iterator<InquiryValueOutVO> it = inquiryValuesOut.iterator();
			while (it.hasNext()) {
				InquiryValueOutVO inquiryValueVO = it.next();
				Date inquiryModifiedTimestamp = inquiryValueVO.getModifiedTimestamp();
				if (modifiedTimestamp == null || (inquiryModifiedTimestamp != null && modifiedTimestamp.compareTo(inquiryModifiedTimestamp) < 0)) {
					modifiedUser = inquiryValueVO.getModifiedUser();
					modifiedTimestamp = inquiryModifiedTimestamp;
				}
				if (version == null) {
					version = inquiryValueVO.getVersion();
				} else {
					version = Math.max(version.longValue(), inquiryValueVO.getVersion());
				}
			}
			if (version == null || modifiedUser == null || modifiedTimestamp == null) {
				return super.getModifiedAnnotation();
			} else {
				return WebUtil.getModifiedAnnotation(version.longValue(), modifiedUser, modifiedTimestamp);
			}
		} else {
			return super.getModifiedAnnotation();
		}
	}

	@Override
	protected ArrayList<String> getPageSizeStrings() {
		return Settings.getStringList(SettingCodes.INQUIRY_VALUES_PAGE_SIZES, Bundle.SETTINGS, DefaultSettings.INQUIRY_VALUES_PAGE_SIZES);
	}

	@Override
	protected ProbandOutVO getProband() {
		return proband;
	}

	public ProbandListEntryOutVO getProbandListEntry() {
		return probandListEntry;
	}

	@Override
	protected Collection<ProbandAddressOutVO> getProbandAddresses() {
		return probandAddresses;
	}

	public Long getTrialId() {
		return trialId;
	}

	public ArrayList<SelectItem> getTrials() {
		return trials;
	}

	/**
	 * The visits that inquiries of the selected trial are assigned to. Empty if the trial's inquiries have no visits.
	 */
	public ArrayList<SelectItem> getVisits() {
		return visits;
	}

	/**
	 * The Signup link of the selected visit's inquiries (without visit: of the inquiries that have no visits). None if
	 * none of these inquiries is shown in Signup/ePRO: Signup would only answer that there are no inquiries.
	 */
	public String getInquirySignupUrl() {
		return probandListEntry != null && signupInquiryCount != null && signupInquiryCount > 0l
				? CommonUtil.getInquirySignupUrl(probandListEntry.getInquirySignupUrl(), visitId)
				: null;
	}

	/**
	 * The "without visit" item of the visit menu: only if the selected trial has inquiries without visits.
	 */
	public List<String> getNoVisitItems() {
		return inquiriesWithoutVisit ? Collections.singletonList(CommonUtil.NO_SELECTION_VALUE) : Collections.<String> emptyList();
	}

	private void loadVisits() {
		visits.clear();
		inquiriesWithoutVisit = true;
		if (trialId != null) {
			try {
				Iterator<VisitOutVO> it = WebUtil.getServiceLocator().getProbandService().getInquiryVisits(WebUtil.getAuthentication(), trialId, true, null).iterator();
				while (it.hasNext()) {
					VisitOutVO visit = it.next();
					visits.add(new SelectItem(Long.toString(visit.getId()), visit.getTitle()));
				}
				if (visits.size() > 0) {
					inquiriesWithoutVisit = WebUtil.getServiceLocator().getProbandService().getInquiryCount(WebUtil.getAuthentication(), trialId, (Long) null, true, null) > 0l;
				}
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		if (visitId != null) {
			// the selected visit has no inquiries any more:
			boolean found = false;
			Iterator<SelectItem> it = visits.iterator();
			while (it.hasNext() && !found) {
				found = Long.toString(visitId).equals(it.next().getValue());
			}
			if (!found) {
				visitId = null;
			}
		}
		if (visitId == null && !inquiriesWithoutVisit && visits.size() > 0) {
			// all inquiries have visits: the first visit instead of an empty form (and a Signup link without inquiries)
			visitId = Long.valueOf((String) visits.get(0).getValue());
		}
	}

	/**
	 * The visit the subject is scheduled for today is preselected, if it is exactly one. Else the visit stays the one
	 * loadVisits chose (none, or the first if all inquiries have visits).
	 */
	private void preselectVisit() {
		if (trialId != null && probandId != null && visits.size() > 0) {
			try {
				Collection<VisitOutVO> scheduledVisits = WebUtil.getServiceLocator().getProbandService().getScheduledInquiryVisits(WebUtil.getAuthentication(), trialId,
						probandId);
				if (scheduledVisits.size() == 1) {
					String scheduledVisitId = Long.toString(scheduledVisits.iterator().next().getId());
					Iterator<SelectItem> it = visits.iterator();
					while (it.hasNext()) {
						// only a visit of the menu:
						if (scheduledVisitId.equals(it.next().getValue())) {
							visitId = Long.valueOf(scheduledVisitId);
							break;
						}
					}
				}
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
	}

	public void handleVisitChange() {
		drafts.clear();
		inquiryValuesOut = null;
		jsInquiryValuesOut = null;
		paginator.initPages(true, trialId);
		initIn(true, false);
		loadInquiryValuesCount();
		updateInputModelsMap();
		updateInputModelModifiedAnnotations();
		appendRequestContextCallbackInputModelValuesOutArgs(true);
	}

	public void handleTrialChange() {
		drafts.clear();
		inquiryValuesOut = null;
		jsInquiryValuesOut = null;
		visitId = null;
		loadVisits();
		preselectVisit();
		paginator.initPages(true, trialId);
		initIn(true, false);
		loadTrial();
		loadProbandListEntry();
		loadInquiryValuesCount();
		updateInputModelsMap();
		updateInputModelModifiedAnnotations();
		if (WebUtil.isProbandLocked(proband)) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.PROBAND_LOCKED);
		} else if (trial != null) {
			TrialStatusTypeVO trialStatusType = trial.getStatus();
			if (trialStatusType.getLockdown()) {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.TRIAL_LOCKED);
			} else if (!trial.getInquiryValueInputEnabled()) {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_INFO, MessageCodes.INQUIRY_VALUE_INPUT_DISABLED);
			}
		}
		appendRequestContextCallbackInputModelValuesOutArgs(true);
	}

	protected void loadProbandListEntry() {
		probandListEntry = WebUtil.getProbandListEntry(trialId, probandId);
	}

	protected void loadInquiryValuesCount() {
		inquiryValuesCount = null;
		signupInquiryCount = null;
		if (trialId != null) {
			try {
				inquiryValuesCount = WebUtil.getServiceLocator().getProbandService().getInquiryValueCount(WebUtil.getAuthentication(), trialId, visitId, null, null, probandId,
						null);
				// the inquiries of the selected visit (or without visit) that Signup shows, as Signup counts them:
				signupInquiryCount = WebUtil.getServiceLocator().getProbandService().getInquiryCount(WebUtil.getAuthentication(), trialId, visitId, null, true);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
	}

	@PostConstruct
	private void init() {
		initIn(true, false);
		initSets();
	}

	@Override
	protected void initIn(boolean loadAllJsValues, boolean keepInquiryValuesIn) {
		if (inquiryValuesIn == null) {
			inquiryValuesIn = new ArrayList<InquiryValueInVO>();
		}
		if (probandId == null || trialId == null) {
			inquiryValuesIn.clear();
			drafts.clear();
			drafts.setSavedValues(null);
			if (inquiryValuesOut != null) {
				inquiryValuesOut.clear();
			}
			if (jsInquiryValuesOut != null) {
				jsInquiryValuesOut.clear();
			}
		} else {
			if (keepInquiryValuesIn) {
				drafts.capture(inquiryValuesIn, null);
			}
			if (inquiryValuesOut == null || jsInquiryValuesOut == null) {
				try {
					portionInquiryValues(WebUtil.getServiceLocator().getProbandService()
							.getInquiryValues(WebUtil.getAuthentication(), trialId, visitId, true, null, probandId, true, loadAllJsValues, getFieldQuery(), paginator.getPsf()));
				} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				} catch (AuthenticationException e) {
					WebUtil.publishException(e);
				}
			}
			copyInquiryValuesOutToIn(inquiryValuesIn, inquiryValuesOut, false);
			ArrayList<InquiryValueInVO> savedValues = new ArrayList<InquiryValueInVO>();
			copyInquiryValuesOutToIn(savedValues, inquiryValuesOut, false);
			drafts.setSavedValues(savedValues);
			if (keepInquiryValuesIn) {
				drafts.restore(inquiryValuesIn);
			} else {
				drafts.remove(inquiryValuesIn);
			}
		}
	}

	@Override
	protected void initSpecificSets() {
		loadProband();
		loadProbandListEntry();
		probandAddresses = loadProbandAddresses();
		Long selectedVisitId = visitId;
		loadVisits();
		if (selectedVisitId == null ? visitId != null : !selectedVisitId.equals(visitId)) {
			// the selected visit lost its inquiries meanwhile, or the inquiries without visit are gone: show the inquiries of
			// the visit loadVisits chose
			inquiryValuesOut = null;
			jsInquiryValuesOut = null;
			paginator.initPages(true, trialId);
			initIn(true, false);
		}
		trialsWithoutInquiryValuesCount = WebUtil.getTrialsFromInquiryValues(probandId, true, null, trials, totalCounts);
		loadInquiryValuesCount();
		if (WebUtil.isProbandLocked(proband)) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.PROBAND_LOCKED);
		}
	}

	@Override
	public boolean isCreated() {
		if (inquiryValuesOut != null && inquiryValuesOut.size() > 0) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public boolean isEditable() {
		return inquiryValuesIn.size() > 0 && isProbandEditable();
	}

	/**
	 * @return true if hidden drafts can be saved, also when no field is shown (Find fields without hits)
	 */
	public boolean isDraftsSaveable() {
		return isProbandEditable() && getHiddenDraftCount() > 0;
	}

	private boolean isProbandEditable() {
		if (trial != null && proband != null) {
			TrialStatusTypeVO trialStatusType = trial.getStatus();
			if (!trialStatusType.getLockdown() && trial.getInquiryValueInputEnabled()) {
				return !WebUtil.isProbandLocked(proband);
			}
		}
		return false;
	}

	@Override
	public boolean isRemovable() {
		return inquiryValuesCount != null && inquiryValuesCount > 0l && isEditable();
	}

	@Override
	protected boolean isSignup() {
		return false;
	}

	@Override
	public String loadAction() {
		drafts.clear();
		inquiryValuesOut = null;
		jsInquiryValuesOut = null;
		try {
			portionInquiryValues(WebUtil.getServiceLocator().getProbandService()
					.getInquiryValues(WebUtil.getAuthentication(), trialId, visitId, true, null, probandId, true, true, getFieldQuery(), paginator.getPsf()));
			return LOAD_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} finally {
			initIn(true, false);
			initSets();
		}
		return ERROR_OUTCOME;
	}

	private void loadProband() {
		proband = WebUtil.getProband(probandId, null, null, null);
	}

	private Collection<ProbandAddressOutVO> loadProbandAddresses() {
		if (probandId != null) {
			try {
				return WebUtil.getServiceLocator().getProbandService().getProbandAddressList(WebUtil.getAuthentication(), probandId, null);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return null;
	}

	public void setTrialId(Long trialId) {
		this.trialId = trialId;
	}

	public int getHiddenDraftCount() {
		return drafts.getHiddenDraftCount(inquiryValuesIn);
	}

	@Override
	public String resetAction() {
		drafts.clear();
		return super.resetAction();
	}

	public void updateWithDrafts() {
		includeDrafts = true;
		try {
			update();
		} finally {
			includeDrafts = false;
		}
	}

	@Override
	public String updateAction() {
		try {
			boolean withDrafts = includeDrafts;
			HashSet<InquiryValueInVO> values = new HashSet<InquiryValueInVO>(inquiryValuesIn);
			if (withDrafts) {
				values.addAll(drafts.getHiddenDrafts(inquiryValuesIn));
			}
			portionInquiryValues(
					WebUtil.getServiceLocator().getProbandService().setInquiryValues(WebUtil.getAuthentication(), values, false));
			if (withDrafts) {
				// the saved drafts are not on this page, so reload it:
				drafts.clear();
				inquiryValuesOut = null;
				jsInquiryValuesOut = null;
			}
			initIn(false, false);
			initSets();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			return UPDATE_OUTCOME;
		} catch (ServiceException e) {
			setInputModelErrorMsgs(e.getData());
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} catch (AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		}
		return ERROR_OUTCOME;
	}

	@Override
	public String deleteAction() {
		try {
			Long trialId = trial == null ? null : trial.getId();
			Long probandId = proband == null ? null : proband.getId();
			WebUtil.getServiceLocator().getProbandService().clearInquiryValues(WebUtil.getAuthentication(), trialId, visitId, probandId);
			portionInquiryValues(null);
			drafts.clear();
			initIn(true, false);
			initSets();
			addOperationSuccessMessage(MessageCodes.DELETE_OPERATION_SUCCESSFUL);
			return DELETE_OUTCOME;
		} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}
}
