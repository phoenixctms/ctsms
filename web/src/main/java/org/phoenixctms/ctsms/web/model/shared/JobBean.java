package org.phoenixctms.ctsms.web.model.shared;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;
import jakarta.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.CriteriaOutVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.JobAddVO;
import org.phoenixctms.ctsms.vo.JobFileVO;
import org.phoenixctms.ctsms.vo.JobOutVO;
import org.phoenixctms.ctsms.vo.JobTypeVO;
import org.phoenixctms.ctsms.vo.MimeTypeVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.web.component.datatable.DataTable;
import org.phoenixctms.ctsms.web.model.IDVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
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
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

@Named
@ViewScoped
public class JobBean extends ManagedBeanBase {

	public static void initJobDefaultValues(JobAddVO in, Long entityId, JobModule module, Long typeId) {
		if (in != null) {
			in.setDatas(null);
			in.setFileName(null);
			in.setMimeType(null);
			in.setEmailRecipients(null);
			in.setTypeId(typeId);
			in.setTrialId(JobModule.TRIAL_JOB.equals(module) ? entityId : null);
			in.setProbandId(JobModule.PROBAND_JOB.equals(module) ? entityId : null);
			in.setInputFieldId(JobModule.INPUT_FIELD_JOB.equals(module) ? entityId : null);
			in.setDepartmentId(JobModule.DEPARTMENT_JOB.equals(module) ? entityId : null);
			in.setCriteriaId(isCriteriaJob(module) ? entityId : null);
		}
	}

	private JobAddVO in;
	private JobOutVO out;
	private Long entityId;
	private JobModule module;
	private TrialOutVO trial;
	private ProbandOutVO proband;
	private InputFieldOutVO inputField;
	private CriteriaOutVO criteria;
	private ArrayList<SelectItem> types;
	private ArrayList<JobTypeGroup> typeGroups;
	private ArrayList<SelectItem> filterTypes;
	private JobTypeVO type;
	private JobLazyModel jobModel;
	private Integer uploadSizeLimit;
	private String allowTypes;
	private JobFileVO jobFile;
	private boolean decrypted;
	// the user uploaded or cleared a file since the selected job's file was loaded
	private boolean inFileChanged;

	public JobBean() {
		super();
		jobModel = new JobLazyModel();
		decrypted = true;
	}

	@Override
	public String addAction() {
		JobAddVO backup = new JobAddVO(in);
		sanitizeInVals();
		try {
			out = WebUtil.getServiceLocator().getJobService().addJob(WebUtil.getAuthentication(), in);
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
		}
		return ERROR_OUTCOME;
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		if (module != null) {
			PrimeFaces requestContext;
			switch (module) {
				case TRIAL_JOB:
					requestContext = WebUtil.appendRequestContextCallbackTabTitleArgs(null, JSValues.AJAX_TRIAL_JOB_TAB_TITLE_BASE64,
							JSValues.AJAX_TRIAL_JOB_COUNT, MessageCodes.TRIAL_JOBS_TAB_TITLE, MessageCodes.TRIAL_JOBS_TAB_TITLE_WITH_COUNT, new Long(
									jobModel.getRowCount()));
					if (operationSuccess && in.getTrialId() != null) {
						WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_TRIAL_JOURNAL_TAB_TITLE_BASE64,
								JSValues.AJAX_TRIAL_JOURNAL_ENTRY_COUNT, MessageCodes.TRIAL_JOURNAL_TAB_TITLE, MessageCodes.TRIAL_JOURNAL_TAB_TITLE_WITH_COUNT,
								WebUtil.getJournalCountSafe(JournalModule.TRIAL_JOURNAL, in.getTrialId()));
					}
					break;
				case PROBAND_JOB:
					requestContext = WebUtil.appendRequestContextCallbackTabTitleArgs(null, JSValues.AJAX_PROBAND_JOB_TAB_TITLE_BASE64, JSValues.AJAX_PROBAND_JOB_COUNT,
							MessageCodes.PROBAND_JOBS_TAB_TITLE, MessageCodes.PROBAND_JOBS_TAB_TITLE_WITH_COUNT, new Long(jobModel.getRowCount()));
					if (operationSuccess && in.getProbandId() != null) {
						WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_PROBAND_JOURNAL_TAB_TITLE_BASE64, JSValues.AJAX_PROBAND_JOURNAL_ENTRY_COUNT,
								MessageCodes.PROBAND_JOURNAL_TAB_TITLE, MessageCodes.PROBAND_JOURNAL_TAB_TITLE_WITH_COUNT,
								WebUtil.getJournalCountSafe(JournalModule.PROBAND_JOURNAL, in.getProbandId()));
					}
					break;
				case INPUT_FIELD_JOB:
					requestContext = WebUtil.appendRequestContextCallbackTabTitleArgs(null, JSValues.AJAX_INPUT_FIELD_JOB_TAB_TITLE_BASE64, JSValues.AJAX_INPUT_FIELD_JOB_COUNT,
							MessageCodes.INPUT_FIELD_JOBS_TAB_TITLE, MessageCodes.INPUT_FIELD_JOBS_TAB_TITLE_WITH_COUNT, new Long(jobModel.getRowCount()));
					if (operationSuccess && in.getInputFieldId() != null) {
						WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_INPUT_FIELD_JOURNAL_TAB_TITLE_BASE64,
								JSValues.AJAX_INPUT_FIELD_JOURNAL_ENTRY_COUNT,
								MessageCodes.INPUT_FIELD_JOURNAL_TAB_TITLE, MessageCodes.INPUT_FIELD_JOURNAL_TAB_TITLE_WITH_COUNT,
								WebUtil.getJournalCountSafe(JournalModule.INPUT_FIELD_JOURNAL, in.getInputFieldId()));
					}
					break;
				case DEPARTMENT_JOB:
					requestContext = WebUtil.appendRequestContextCallbackTabTitleArgs(null, JSValues.AJAX_DEPARTMENT_JOB_TAB_TITLE_BASE64, JSValues.AJAX_DEPARTMENT_JOB_COUNT,
							MessageCodes.DEPARTMENT_JOBS_TAB_TITLE, MessageCodes.DEPARTMENT_JOBS_TAB_TITLE_WITH_COUNT, new Long(jobModel.getRowCount()));
					if (operationSuccess && in.getDepartmentId() != null) {
						WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_DEPARTMENT_JOURNAL_TAB_TITLE_BASE64,
								JSValues.AJAX_DEPARTMENT_JOURNAL_ENTRY_COUNT,
								MessageCodes.DEPARTMENT_JOURNAL_TAB_TITLE, MessageCodes.DEPARTMENT_JOURNAL_TAB_TITLE_WITH_COUNT,
								WebUtil.getJournalCountSafe(JournalModule.DEPARTMENT_JOURNAL, in.getDepartmentId()));
					}
					break;
				case INVENTORY_CRITERIA_JOB:
				case STAFF_CRITERIA_JOB:
				case COURSE_CRITERIA_JOB:
				case TRIAL_CRITERIA_JOB:
				case INPUT_FIELD_CRITERIA_JOB:
				case PROBAND_CRITERIA_JOB:
				case USER_CRITERIA_JOB:
				case MASS_MAIL_CRITERIA_JOB:
				case DEPARTMENT_CRITERIA_JOB:
					requestContext = WebUtil.appendRequestContextCallbackTabTitleArgs(null, JSValues.AJAX_CRITERIA_JOB_TAB_TITLE_BASE64, JSValues.AJAX_CRITERIA_JOB_COUNT,
							MessageCodes.CRITERIA_JOBS_TAB_TITLE, MessageCodes.CRITERIA_JOBS_TAB_TITLE_WITH_COUNT, new Long(jobModel.getRowCount()));
					if (operationSuccess && in.getCriteriaId() != null) {
						WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_CRITERIA_JOURNAL_TAB_TITLE_BASE64,
								JSValues.AJAX_CRITERIA_JOURNAL_ENTRY_COUNT,
								MessageCodes.CRITERIA_JOURNAL_TAB_TITLE, MessageCodes.CRITERIA_JOURNAL_TAB_TITLE_WITH_COUNT,
								WebUtil.getJournalCountSafe(JournalModule.CRITERIA_JOURNAL, in.getCriteriaId()));
					}
					break;
				default:
					break;
			}
		}
	}

	public String changeAction(String param, JobModule module) {
		DataTable.clearFilters("job_list");
		out = null;
		this.entityId = WebUtil.stringToLong(param);
		this.module = module;
		initIn();
		initSets();
		return CHANGE_OUTCOME;
	}

	public void changeTrial(String param) {
		actionPostProcess(changeTrialAction(param));
	}

	public String changeTrialAction(String param) {
		return changeAction(param, JobModule.TRIAL_JOB);
	}

	public void changeProband(String param) {
		actionPostProcess(changeProbandAction(param));
	}

	public String changeProbandAction(String param) {
		return changeAction(param, JobModule.PROBAND_JOB);
	}

	public void changeDepartment(String param) {
		actionPostProcess(changeDepartmentAction(param));
	}

	public String changeDepartmentAction(String param) {
		return changeAction(param, JobModule.DEPARTMENT_JOB);
	}

	public void changeInputField(String param) {
		actionPostProcess(changeInputFieldAction(param));
	}

	public String changeInputFieldAction(String param) {
		return changeAction(param, JobModule.INPUT_FIELD_JOB);
	}

	public void changeCriteria(String param, JobModule module) {
		actionPostProcess(changeAction(param, module));
	}

	@Override
	public String deleteAction() {
		return deleteAction(out.getId());
	}

	@Override
	public String deleteAction(Long id) {
		try {
			out = WebUtil.getServiceLocator().getJobService().deleteJob(WebUtil.getAuthentication(), id);
			initIn();
			initSets();
			out = null;
			addOperationSuccessMessage(MessageCodes.DELETE_OPERATION_SUCCESSFUL);
			return DELETE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	public JobLazyModel getJobModel() {
		return jobModel;
	}

	public JobAddVO getIn() {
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

	public JobOutVO getOut() {
		return out;
	}

	public IDVO getSelectedJob() {
		if (this.out != null) {
			return IDVO.transformVo(this.out);
		} else {
			return null;
		}
	}

	@Override
	public String getTitle() {
		if (out != null) {
			return Messages.getMessage(MessageCodes.JOB_TITLE, Long.toString(out.getId()), out.getType().getName());
		} else {
			return Messages.getString(MessageCodes.CREATE_NEW_JOB);
		}
	}

	@PostConstruct
	private void init() {
		Long id = WebUtil.getLongParamValue(GetParamNames.JOB_ID);
		if (id != null) {
			this.load(id);
		} else {
			initIn();
			initSets();
		}
	}

	private void initIn() {
		if (in == null) {
			in = new JobAddVO();
		}
		initJobDefaultValues(in, entityId, module, out != null ? out.getType().getId() : null);
		if (out != null) {
			in.setEmailRecipients(out.getEmailRecipients());
		}
	}

	public void clearFile() {
		in.setFileName(null);
		in.setMimeType(null);
		in.setDatas(null);
		jobFile = null;
		inFileChanged = true;
	}

	public JobFileVO getJobFile() {
		return jobFile;
	}

	public String getFileDownloadLinkLabel() {
		if (isHasFile()) {
			return in.getFileName();
		} else {
			return Messages.getString(MessageCodes.NO_FILE_LINK_LABEL);
		}
	}

	public StreamedContent getFileStreamedContent() throws Exception {
		if (isHasFile()) {
			return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(in.getDatas())).contentType(in.getMimeType()).name(in.getFileName()).build();
		}
		return null;
	}

	public Integer getUploadSizeLimit() {
		return uploadSizeLimit;
	}

	public void handleFileUpload(FileUploadEvent event) {
		UploadedFile uploadedFile = event.getFile();
		in.setFileName(uploadedFile.getFileName());
		in.setMimeType(WebUtil.getUploadMimeType(uploadedFile.getContentType(), uploadedFile.getFileName()));
		in.setDatas(uploadedFile.getContent());
		inFileChanged = true;
		addOperationSuccessMessage(MessageCodes.UPLOAD_OPERATION_SUCCESSFUL);
	}

	public boolean isDecrypted() {
		return decrypted;
	}

	private void loadJobFile() {
		decrypted = true;
		jobFile = null;
		inFileChanged = false;
		if (out != null) {
			try {
				jobFile = WebUtil.getServiceLocator().getJobService().getJobFile(WebUtil.getAuthentication(), out.getId());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (jobFile != null) {
				MimeTypeVO contentTypeVO = jobFile.getContentType();
				in.setFileName(jobFile.getFileName());
				in.setMimeType(contentTypeVO == null ? null : contentTypeVO.getMimeType());
				in.setDatas(jobFile.getDatas());
				decrypted = jobFile.isDecrypted();
			}
		}
	}

	private void initSets() {
		loadJobFile();
		allowTypes = WebUtil.getAllowedFileExtensionsPattern(FileModule.JOB_FILE, false);
		uploadSizeLimit = null;
		try {
			uploadSizeLimit = WebUtil.getServiceLocator().getToolsService().getJobFileUploadSizeLimit();
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		trial = (JobModule.TRIAL_JOB.equals(module) ? WebUtil.getTrial(entityId) : null);
		proband = (JobModule.PROBAND_JOB.equals(module) ? WebUtil.getProband(entityId, null, null, null) : null);
		inputField = (JobModule.INPUT_FIELD_JOB.equals(module) ? WebUtil.getInputField(entityId) : null);
		criteria = (isCriteriaJob(module) ? WebUtil.getCriteria(entityId) : null);
		jobModel.setEntityId(entityId);
		jobModel.setModule(module);
		jobModel.updateRowCount();
		initTypes(WebUtil.getAvailableJobTypes(module, in.getTypeId(), JobModule.TRIAL_JOB.equals(module) ? entityId : null));
		filterTypes = new ArrayList<SelectItem>(types);
		filterTypes.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		loadSelectedType();
	}

	@Override
	public boolean isCreateable() {
		return module != null;
	}

	@Override
	public boolean isCreated() {
		return out != null;
	}

	@Override
	public boolean isEditable() {
		return false;
	}

	@Override
	public String loadAction() {
		return loadAction(out.getId());
	}

	@Override
	public String loadAction(Long id) {
		out = null;
		try {
			out = WebUtil.getServiceLocator().getJobService().getJob(WebUtil.getAuthentication(), id);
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

	private void initTypes(ArrayList<JobTypeVO> typeVOs) {
		types = new ArrayList<SelectItem>(typeVOs.size());
		typeGroups = new ArrayList<JobTypeGroup>();
		JobTypeGroup group = null;
		for (JobTypeVO typeVO : typeVOs) {
			if (group == null || group.getCategory() != typeVO.getCategory()) {
				group = new JobTypeGroup(typeVO.getCategory());
				typeGroups.add(group);
			}
			group.getItems().add(new JobTypeGroup.Item(types.size(), typeVO.getName(), typeVO.getTrial() != null));
			types.add(new SelectItem(typeVO.getId().toString(), typeVO.getName()));
		}
	}

	public ArrayList<SelectItem> getTypes() {
		return types;
	}

	public ArrayList<JobTypeGroup> getTypeGroups() {
		return typeGroups;
	}

	public boolean isTypeGroupsShown() {
		return typeGroups != null && typeGroups.size() > 1;
	}

	public ArrayList<SelectItem> getFilterTypes() {
		return filterTypes;
	}

	private void sanitizeInVals() {
		if (!isInputFile() || !decrypted) {
			clearFile();
		}
		if (type != null && !type.isEmailRecipients()) {
			in.setEmailRecipients(null);
		}
	}

	public void handleTypeChange() {
		loadSelectedType();
	}

	private void loadSelectedType() {
		type = null;
		if (in.getTypeId() != null) {
			try {
				type = WebUtil.getServiceLocator().getSelectionSetService().getJobType(WebUtil.getAuthentication(), in.getTypeId());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
	}

	public void setSelectedJob(IDVO job) {
		if (job != null) {
			this.out = (JobOutVO) job.getVo();
			this.initIn();
			initSets();
		}
	}

	public boolean isHasFile() {
		byte[] data = in.getDatas();
		if (data != null && data.length > 0) {
			return true;
		}
		return false;
	}

	public boolean isInputFile() {
		return type != null ? type.getInputFile() : false;
	}

	public boolean isEmailRecipients() {
		return type != null ? type.getEmailRecipients() : false;
	}

	public JobTypeVO getType() {
		return type;
	}

	private static boolean isCriteriaJob(JobModule module) {
		if (JobModule.INVENTORY_CRITERIA_JOB.equals(module)
				|| JobModule.STAFF_CRITERIA_JOB.equals(module)
				|| JobModule.COURSE_CRITERIA_JOB.equals(module)
				|| JobModule.TRIAL_CRITERIA_JOB.equals(module)
				|| JobModule.INPUT_FIELD_CRITERIA_JOB.equals(module)
				|| JobModule.PROBAND_CRITERIA_JOB.equals(module)
				|| JobModule.USER_CRITERIA_JOB.equals(module)
				|| JobModule.MASS_MAIL_CRITERIA_JOB.equals(module)
				|| JobModule.DEPARTMENT_CRITERIA_JOB.equals(module)) {
			return true;
		}
		return false;
	}

	public boolean isCriteriaJob() {
		return isCriteriaJob(module);
	}

	public String getAllowTypes() {
		return allowTypes;
	}

	public String getProgressLabel(JobOutVO jobVO) {
		if (jobVO != null && jobVO.getProgress() != null && jobVO.getProgressMax() != null && jobVO.getProgressMax() > 0l) {
			return Messages.getMessage(MessageCodes.JOB_PROGRESS_LABEL, jobVO.getProgress(),
					jobVO.getProgressMax());
			//return Messages.getMessage(MessageCodes.JOB_PROGRESS_LABEL, JobStatus.OK.equals(jobVO.getStatus().getJobStatus()) ? jobVO.getProgressMax() : jobVO.getProgress(),
			//		jobVO.getProgressMax());
		}
		return null;
	}

	public boolean isRunning(JobOutVO jobVO) {
		if (jobVO != null && jobVO.getStatus() != null && jobVO.getType() != null) {
			JobTypeVO jobType = jobVO.getType();
			if (jobType.isDaily() || jobType.isWeekly() || jobType.isMonthly()) {
				// scheduled jobs stay created until the cron run picks them up
				return false;
			}
			JobStatus status = jobVO.getStatus().getJobStatus();
			return JobStatus.CREATED.equals(status) || JobStatus.PROCESSING.equals(status);
		}
		return false;
	}

	private static boolean hasJobOutput(JobOutVO jobVO) {
		return jobVO != null && !CommonUtil.isEmptyString(jobVO.getJobOutput());
	}

	public void pollJobs(String namingContainer) {
		if (!isRunning(out)) {
			return;
		}
		boolean hadJobOutput = hasJobOutput(out);
		try {
			out = WebUtil.getServiceLocator().getJobService().getJob(WebUtil.getAuthentication(), out.getId());
			if (!isRunning(out) && !inFileChanged) {
				// the job just finished: pick up its file, unless the user uploaded or
				// cleared a file for the next job in the meantime
				loadJobFile();
			}
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			// getJob throws a ServiceException only for a job that no longer exists
			out = null;
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
			return;
		}
		String clientIdPrefix = (namingContainer.startsWith(":") ? namingContainer.substring(1) : namingContainer) + ":";
		PrimeFaces requestContext = PrimeFaces.current();
		if (!isRunning(out) || hadJobOutput != hasJobOutput(out)) {
			// the output fieldset appears, disappears or gets its final collapsed state
			requestContext.ajax().update(clientIdPrefix + "job_output");
		} else if (hasJobOutput(out)) {
			// refresh just the text, so a fieldset the user expanded stays open
			requestContext.ajax().update(clientIdPrefix + "job_output_text");
		}
	}

	public int getProgressValue(JobOutVO jobVO) {
		if (jobVO != null && jobVO.getProgress() != null && jobVO.getProgressMax() != null && jobVO.getProgressMax() > 0l) {
			return Math.round(((float) Settings.getInt(SettingCodes.PROGRESS_BAR_MAX_VALUE, Bundle.SETTINGS, DefaultSettings.PROGRESS_BAR_MAX_VALUE)
					* jobVO.getProgress()) / (jobVO.getProgressMax()));
			//return JobStatus.OK.equals(jobVO.getStatus().getJobStatus())
			//		? Settings.getInt(SettingCodes.PROGRESS_BAR_MAX_VALUE, Bundle.SETTINGS, DefaultSettings.PROGRESS_BAR_MAX_VALUE)
			//		: Math.round(((float) Settings.getInt(SettingCodes.PROGRESS_BAR_MAX_VALUE, Bundle.SETTINGS, DefaultSettings.PROGRESS_BAR_MAX_VALUE)
			//				* jobVO.getProgress()) / (jobVO.getProgressMax()));
		}
		return 0;
	}
}
