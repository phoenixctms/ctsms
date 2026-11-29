package org.phoenixctms.ctsms.web.model.shared.search;

import java.io.ByteArrayInputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.MassMailOutVO;
import org.phoenixctms.ctsms.vo.MassMailStatusTypeVO;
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
public class MassMailSearchBean extends SearchBeanBase {

	// pause/resume messages go to their own growl, not to the criteria messages (which would look like the query was saved)
	private final static String MASS_MAIL_STATUS_MESSAGES_ID = "massMailStatusMessages";

	private MassMailSearchResultLazyModel massMailResultModel;
	private HashMap<Long, MassMailStatusTypeVO> pauseStatusTypeCache;
	private HashMap<Long, MassMailStatusTypeVO> resumeStatusTypeCache;

	public MassMailSearchBean() {
		super();
		massMailResultModel = new MassMailSearchResultLazyModel();
		pauseStatusTypeCache = new HashMap<Long, MassMailStatusTypeVO>();
		resumeStatusTypeCache = new HashMap<Long, MassMailStatusTypeVO>();
	}

	private void changeMassMailStatus(MassMailOutVO massMail, MassMailStatusTypeVO newStatus) {
		if (massMail != null && newStatus != null) {
			try {
				WebUtil.getServiceLocator().getMassMailService().updateMassMailStatus(WebUtil.getAuthentication(), massMail.getId(), massMail.getVersion(), newStatus.getId());
				// the mass mail can leave the result set (e.g. criteria on the status), so the total has to be counted again:
				massMailResultModel.updateRowCount();
				addOperationSuccessMessage(MASS_MAIL_STATUS_MESSAGES_ID, MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessageClientId(MASS_MAIL_STATUS_MESSAGES_ID, FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessageClientId(MASS_MAIL_STATUS_MESSAGES_ID, FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
	}

	/**
	 * The status a mass mail moves to when paused or resumed: a transition of its current
	 * status that is not locked and has the wanted sending flag. None for a locked (closed) mass mail,
	 * or one already in such a status.
	 */
	private MassMailStatusTypeVO getStatusTypeTransition(MassMailOutVO massMail, boolean sending, HashMap<Long, MassMailStatusTypeVO> cache) {
		MassMailStatusTypeVO status = massMail != null ? massMail.getStatus() : null;
		if (status == null || status.isLocked() || status.isSending() == sending) {
			return null;
		}
		if (cache.containsKey(status.getId())) {
			return cache.get(status.getId());
		}
		Collection<MassMailStatusTypeVO> transitions = WebUtil.getMassMailStatusTypeTransitions(status.getId());
		if (transitions == null) {
			// lookup failed: no buttons this time, but don't cache it
			return null;
		}
		MassMailStatusTypeVO result = null;
		Iterator<MassMailStatusTypeVO> it = transitions.iterator();
		while (it.hasNext()) {
			MassMailStatusTypeVO transition = it.next();
			if (!transition.isLocked() && transition.isSending() == sending) {
				result = transition;
				break;
			}
		}
		cache.put(status.getId(), result);
		return result;
	}

	public boolean isMassMailPauseable(MassMailOutVO massMail) {
		return getStatusTypeTransition(massMail, false, pauseStatusTypeCache) != null;
	}

	public boolean isMassMailResumable(MassMailOutVO massMail) {
		return getStatusTypeTransition(massMail, true, resumeStatusTypeCache) != null;
	}

	public void pauseMassMail(MassMailOutVO massMail) {
		changeMassMailStatus(massMail, getStatusTypeTransition(massMail, false, pauseStatusTypeCache));
	}

	public void resumeMassMail(MassMailOutVO massMail) {
		changeMassMailStatus(massMail, getStatusTypeTransition(massMail, true, resumeStatusTypeCache));
	}

	@Override
	protected String getCriteriaCommentPreset() {
		return Messages.getString(MessageCodes.MASS_MAIL_CRITERIA_COMMENT_PRESET);
	}

	@Override
	protected String getCriteriaLabelPreset() {
		return Messages.getString(MessageCodes.MASS_MAIL_CRITERIA_LABEL_PRESET);
	}

	@Override
	protected String getCurrentPageIds() {
		return this.massMailResultModel.getCurrentPageIds();
	}

	@Override
	protected DBModule getDBModule() {
		return DBModule.MASS_MAIL_DB;
	}

	public boolean getEnableExports() {
		return Settings.getBoolean(SettingCodes.ENABLE_MASS_MAIL_SEARCH_EXPORTS, Bundle.SETTINGS, DefaultSettings.ENABLE_MASS_MAIL_SEARCH_EXPORTS);
	}

	public StreamedContent getExcelStreamedContent() throws Exception {
		try {
			SearchResultExcelVO excel = WebUtil.getServiceLocator().getSearchService()
					.exportMassMail(WebUtil.getAuthentication(), criteriaIn, new HashSet<CriterionInVO>(criterionsIn), null);
			return new DefaultStreamedContent(new ByteArrayInputStream(excel.getDocumentDatas()), excel.getContentType().getMimeType(), excel.getFileName());
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
			throw e;
		} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
			throw e;
		}
	}

	public String getMassMailProgressLabel(MassMailOutVO massMail) {
		return WebUtil.getMassMailProgressLabel(massMail, massMailResultModel.getMassMailProgress(massMail));
	}

	public int getMassMailProgressValue(MassMailOutVO massMail) {
		return WebUtil.getMassMailProgressValue(massMail, massMailResultModel.getMassMailProgress(massMail));
	}

	public MassMailSearchResultLazyModel getMassMailResultModel() {
		return massMailResultModel;
	}

	@Override
	public String getQueryResultTitle() {
		return getQueryResultTitle(massMailResultModel.getRowCount());
	}

	@Override
	protected String getResultItemLabel() {
		return Messages.getString(MessageCodes.SEARCH_RESULT_MASS_MAIL_ITEM_LABEL);
	}

	public String getSetPickerIDJSCall(MassMailOutVO massMail) {
		return getSetPickerIDJSCall(massMail == null ? null : massMail.getId(), WebUtil.clipStringPicker(WebUtil.massMailOutVOToString(massMail)));
	}

	@Override
	public String getTitle(boolean operationSuccess) {
		return getTitle(MessageCodes.MASS_MAIL_CRITERIA_TITLE, MessageCodes.CREATE_NEW_MASS_MAIL_CRITERIA, operationSuccess);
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
		massMailResultModel.setCriteriaIn(criteriaIn);
		massMailResultModel.setCriterionsIn(getNewCriterions());
		updateInstantCriteria(true);
		massMailResultModel.updateRowCount();
		DataTable.clearFilters(getResultListId());
		return SEARCH_OUTCOME;
	}

	@Override
	public JobModule getJobModule() {
		return JobModule.MASS_MAIL_CRITERIA_JOB;
	}
}
