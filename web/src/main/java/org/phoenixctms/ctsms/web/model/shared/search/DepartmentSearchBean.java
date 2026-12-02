package org.phoenixctms.ctsms.web.model.shared.search;

import java.io.ByteArrayInputStream;
import java.util.HashSet;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.vo.SearchResultExcelVO;
import org.phoenixctms.ctsms.web.component.datatable.DataTable;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

@ManagedBean
@ViewScoped
public class DepartmentSearchBean extends SearchBeanBase {

	private DepartmentSearchResultLazyModel departmentResultModel;

	public DepartmentSearchBean() {
		super();
		departmentResultModel = new DepartmentSearchResultLazyModel();
	}

	@Override
	protected String getCriteriaCommentPreset() {
		return Messages.getString(MessageCodes.DEPARTMENT_CRITERIA_COMMENT_PRESET);
	}

	@Override
	protected String getCriteriaLabelPreset() {
		return Messages.getString(MessageCodes.DEPARTMENT_CRITERIA_LABEL_PRESET);
	}

	@Override
	protected String getCurrentPageIds() {
		return this.departmentResultModel.getCurrentPageIds();
	}

	@Override
	protected DBModule getDBModule() {
		return DBModule.DEPARTMENT_DB;
	}

	public boolean getEnableExports() {
		return Settings.getBoolean(SettingCodes.ENABLE_DEPARTMENT_SEARCH_EXPORTS, Bundle.SETTINGS, DefaultSettings.ENABLE_DEPARTMENT_SEARCH_EXPORTS);
	}

	public StreamedContent getExcelStreamedContent() throws Exception {
		try {
			SearchResultExcelVO excel = WebUtil.getServiceLocator().getSearchService()
					.exportDepartment(WebUtil.getAuthentication(), criteriaIn, new HashSet<CriterionInVO>(criterionsIn), null);
			return new DefaultStreamedContent(new ByteArrayInputStream(excel.getDocumentDatas()), excel.getContentType().getMimeType(), excel.getFileName());
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
			throw e;
		} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
			throw e;
		}
	}

	public DepartmentSearchResultLazyModel getDepartmentResultModel() {
		return departmentResultModel;
	}

	@Override
	public String getQueryResultTitle() {
		return getQueryResultTitle(departmentResultModel.getRowCount());
	}

	@Override
	protected String getResultItemLabel() {
		return Messages.getString(MessageCodes.SEARCH_RESULT_DEPARTMENT_ITEM_LABEL);
	}

	public String getSetPickerIDJSCall(DepartmentOutVO department) {
		return getSetPickerIDJSCall(department == null ? null : department.getId(), WebUtil.clipStringPicker(WebUtil.departmentOutVOToString(department)));
	}

	@Override
	public String getTitle(boolean operationSuccess) {
		return getTitle(MessageCodes.DEPARTMENT_CRITERIA_TITLE, MessageCodes.CREATE_NEW_DEPARTMENT_CRITERIA, operationSuccess);
	}

	@PostConstruct
	private void init() {
		initPickTarget();
		Long id = WebUtil.getLongParamValue(GetParamNames.CRITERIA_ID);
		if (id != null) {
			this.load(id);
		} else {
			loadDefault();
		}
	}

	@Override
	protected void initSpecificSets() {
	}

	@Override
	public boolean isMarkUnEncrypted() {
		return true;
	}

	@Override
	public String searchAction() {
		departmentResultModel.setCriteriaIn(criteriaIn);
		departmentResultModel.setCriterionsIn(getNewCriterions());
		updateInstantCriteria(true);
		departmentResultModel.updateRowCount();
		DataTable.clearFilters(getResultListId());
		return SEARCH_OUTCOME;
	}

	@Override
	public JobModule getJobModule() {
		return JobModule.DEPARTMENT_CRITERIA_JOB;
	}
}
