package org.phoenixctms.ctsms.web.model.trial;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;

import org.phoenixctms.ctsms.enumeration.ECRFStatusAction;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.ECRFPDFVO;
import org.phoenixctms.ctsms.vo.ECRFStatusActionVO;
import org.phoenixctms.ctsms.vo.ECRFStatusEntryVO;
import org.phoenixctms.ctsms.vo.ECRFStatusTypeVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

/**
 * "eCRFs to sign": the verified eCRFs of all trials the user's identity signs in as a team member, signed in one go.
 */
@Named
@ViewScoped
public class EcrfSignOverviewBean extends ManagedBeanBase {

	private static ECRFStatusTypeVO getSignTransition(ECRFStatusTypeVO statusType, Collection<ECRFStatusTypeVO> transitions) {
		if (transitions != null) {
			Iterator<ECRFStatusTypeVO> it = transitions.iterator();
			while (it.hasNext()) {
				ECRFStatusTypeVO transition = it.next();
				// the transition of a signed status to itself re-signs, eCRFs to sign go to another status:
				if (!transition.getId().equals(statusType.getId()) && hasAction(transition, ECRFStatusAction.SIGN_ECRF)) {
					return transition;
				}
			}
		}
		return null;
	}

	private static boolean hasAction(ECRFStatusTypeVO statusType, ECRFStatusAction statusAction) {
		Iterator<ECRFStatusActionVO> it = statusType.getActions().iterator();
		while (it.hasNext()) {
			if (statusAction.equals(it.next().getAction())) {
				return true;
			}
		}
		return false;
	}

	private EcrfStatusEntryToSignLazyModel ecrfStatusEntryModel;
	// status entry id -> checked; the rows checked on other pages stay checked:
	private HashMap<Long, Boolean> selection;
	// status type id -> sign transition, the same few status types repeat in every row:
	private HashMap<Long, ECRFStatusTypeVO> signTransitionCache;
	private String password;

	public EcrfSignOverviewBean() {
		super();
		ecrfStatusEntryModel = new EcrfStatusEntryToSignLazyModel();
		selection = new HashMap<Long, Boolean>();
		signTransitionCache = new HashMap<Long, ECRFStatusTypeVO>();
	}

	public void clearSelection() {
		selection.clear();
	}

	public EcrfStatusEntryToSignLazyModel getEcrfStatusEntryModel() {
		return ecrfStatusEntryModel;
	}

	public StreamedContent getEcrfPdfStreamedContent(ECRFStatusEntryVO ecrfStatusEntry) throws Exception {
		try {
			ECRFPDFVO ecrfPdf = WebUtil.getServiceLocator().getTrialService().renderEcrfs(WebUtil.getAuthentication(), null, ecrfStatusEntry.getListEntry().getId(),
					ecrfStatusEntry.getEcrf().getId(), ecrfStatusEntry.getVisit() != null ? ecrfStatusEntry.getVisit().getId() : null, ecrfStatusEntry.getRepeatIndex(), null, null,
					null, null, null, null, false);
			return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(ecrfPdf.getDocumentDatas())).contentType(ecrfPdf.getContentType().getMimeType()).name(ecrfPdf.getFileName()).build();
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
			throw e;
		} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
			throw e;
		}
	}

	public String getPassword() {
		return password;
	}

	public String getRowLabel(ECRFStatusEntryVO ecrfStatusEntry) {
		StringBuilder sb = new StringBuilder();
		sb.append(ecrfStatusEntry.getListEntry().getTrial().getName());
		sb.append(", ");
		sb.append(ecrfStatusEntry.getListEntry().getProband().getId());
		sb.append(", ");
		sb.append(CommonUtil.getEcrfVisitName(ecrfStatusEntry.getEcrf(), ecrfStatusEntry.getVisit(), ecrfStatusEntry.getRepeatIndex()));
		return sb.toString();
	}

	public String getSignButtonLabel() {
		return Messages.getMessage(MessageCodes.SIGN_SELECTED_ECRFS_BUTTON_LABEL, getSelectionCount());
	}

	public HashMap<Long, Boolean> getSelection() {
		return selection;
	}

	public long getSelectionCount() {
		long count = 0l;
		Iterator<Boolean> it = selection.values().iterator();
		while (it.hasNext()) {
			if (Boolean.TRUE.equals(it.next())) {
				count++;
			}
		}
		return count;
	}

	private ECRFStatusTypeVO getSignTransition(ECRFStatusTypeVO statusType) throws AuthenticationException, AuthorisationException, ServiceException {
		if (!signTransitionCache.containsKey(statusType.getId())) {
			signTransitionCache.put(statusType.getId(), getSignTransition(statusType,
					WebUtil.getServiceLocator().getSelectionSetService().getEcrfStatusTypeTransitions(WebUtil.getAuthentication(), statusType.getId())));
		}
		return signTransitionCache.get(statusType.getId());
	}

	@PostConstruct
	private void init() {
		initSets();
	}

	private void initSets() {
		signTransitionCache.clear();
		// the rows shown before are kept with the version the user saw: a checked row of another page that changed
		// meanwhile is refused when signing (version check), not signed blindly
		ecrfStatusEntryModel.updateRowCount();
		Iterator<Long> it = new ArrayList<Long>(selection.keySet()).iterator();
		while (it.hasNext()) {
			Long id = it.next();
			if (!Boolean.TRUE.equals(selection.get(id))) {
				selection.remove(id);
			}
		}
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	@Override
	public boolean isCreated() {
		return false;
	}

	@Override
	public String loadAction() {
		initSets();
		return LOAD_OUTCOME;
	}

	public void selectPage() {
		Iterator<ECRFStatusEntryVO> it = ecrfStatusEntryModel.getPageRows().iterator();
		while (it.hasNext()) {
			selection.put(it.next().getId(), true);
		}
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void signSelected() {
		actionPostProcess(signSelectedAction());
	}

	public String signSelectedAction() {
		try {
			WebUtil.testPassword(password);
		} catch (IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			return ERROR_OUTCOME;
		} finally {
			password = null;
		}
		// in the order the rows were shown:
		LinkedHashMap<Long, ECRFStatusEntryVO> rows = new LinkedHashMap<Long, ECRFStatusEntryVO>();
		Iterator<Long> idIt = selection.keySet().iterator();
		while (idIt.hasNext()) {
			Long id = idIt.next();
			if (Boolean.TRUE.equals(selection.get(id))) {
				ECRFStatusEntryVO row = ecrfStatusEntryModel.getShownRow(id);
				if (row != null) {
					rows.put(id, row);
				}
			}
		}
		int signed = 0;
		ArrayList<String> errors = new ArrayList<String>();
		Iterator<ECRFStatusEntryVO> rowIt = rows.values().iterator();
		while (rowIt.hasNext()) {
			ECRFStatusEntryVO row = rowIt.next();
			try {
				ECRFStatusTypeVO signStatus = getSignTransition(row.getStatus());
				if (signStatus == null) {
					errors.add(Messages.getMessage(MessageCodes.ECRF_SIGN_OVERVIEW_ROW_ERROR, getRowLabel(row),
							Messages.getString(MessageCodes.ECRF_SIGN_OVERVIEW_NO_SIGN_TRANSITION)));
					selection.remove(row.getId());
					continue;
				}
				// one transaction per eCRF, with the version shown: an eCRF changed meanwhile is refused, not signed blindly
				WebUtil.getServiceLocator().getTrialService().setEcrfStatusEntry(WebUtil.getAuthentication(), row.getListEntry().getId(), row.getEcrf().getId(),
						row.getVisit() != null ? row.getVisit().getId() : null, row.getRepeatIndex(), row.getId(), row.getVersion(), signStatus.getId(), null);
				selection.remove(row.getId());
				signed++;
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				errors.add(Messages.getMessage(MessageCodes.ECRF_SIGN_OVERVIEW_ROW_ERROR, getRowLabel(row), e.getMessage()));
				// a refused eCRF (e.g. changed or signed meanwhile) is no longer checked: if it is still listed after the reload,
				// it shows its current version and can be checked again
				selection.remove(row.getId());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
				break;
			}
		}
		initSets();
		Messages.addLocalizedMessage(errors.size() == 0 && signed > 0 ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_WARN,
				errors.size() == 0 && signed > 0 ? MessageCodes.BULK_UPDATE_OPERATION_SUCCESSFUL : MessageCodes.BULK_UPDATE_OPERATION_INCOMPLETE, signed);
		Iterator<String> errorIt = errors.iterator();
		while (errorIt.hasNext()) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, errorIt.next());
		}
		return signed > 0 ? BULK_UPDATE_OUTCOME : ERROR_OUTCOME;
	}
}
