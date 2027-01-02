package org.phoenixctms.ctsms.web.model.shared;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue;
import org.phoenixctms.ctsms.enumeration.ECRFStatusAction;
import org.phoenixctms.ctsms.enumeration.ECRFValidationStatus;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.AuditTrailExcelVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusQueueCountVO;
import org.phoenixctms.ctsms.vo.ECRFOutVO;
import org.phoenixctms.ctsms.vo.ECRFPDFVO;
import org.phoenixctms.ctsms.vo.ECRFProgressSummaryVO;
import org.phoenixctms.ctsms.vo.ECRFProgressVO;
import org.phoenixctms.ctsms.vo.ECRFSectionProgressVO;
import org.phoenixctms.ctsms.vo.ECRFStatusActionVO;
import org.phoenixctms.ctsms.vo.ECRFStatusEntryVO;
import org.phoenixctms.ctsms.vo.ECRFStatusTypeVO;
import org.phoenixctms.ctsms.vo.ECRFVisitVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.SignatureVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;
import org.phoenixctms.ctsms.web.component.datatable.DataTable;
import org.phoenixctms.ctsms.web.conversion.EcrfSectionProgressItemValue;
import org.phoenixctms.ctsms.web.model.IDVO;
import org.phoenixctms.ctsms.web.model.trial.EcrfVisitLazyModel;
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

public abstract class EcrfStatusEntryBeanBase extends EcrfDataEntryBeanBase {

	// preselect the first non-empty section when an eCRF is opened, to keep the initial load small.
	// the field values are paginated, so start with the empty filter showing all sections.
	private static final boolean SET_FIRST_FILTER_SECTION = false;

	private static void addEmptySeriesIndexFilterSection(ArrayList<SelectItem> filterSections, ECRFSectionProgressVO summary) {
		EcrfSectionProgressItemValue item = new EcrfSectionProgressItemValue(summary);
		item.setSelectionIndex(Long.valueOf(0l));
		item.setIndex(Long.valueOf(0l));
		item.setSavedValueCount(0l);
		item.setMandatorySavedValueCount(0l);
		item.setEcrfFieldStatusQueueCounts(new ArrayList<ECRFFieldStatusQueueCountVO>());
		filterSections.add(new SelectItem(item, seriesIndexFilterSectionLabel(item)));
	}

	private static void addSeriesIndexFilterSection(ArrayList<SelectItem> filterSections, ECRFSectionProgressVO indexProgress, Long maxIndex) {
		EcrfSectionProgressItemValue item = new EcrfSectionProgressItemValue(indexProgress);
		item.setSelectionIndex(indexProgress.getIndex());
		item.setMaxIndex(maxIndex);
		filterSections.add(new SelectItem(item, seriesIndexFilterSectionLabel(item)));
	}

	private static String seriesIndexFilterSectionLabel(EcrfSectionProgressItemValue item) {
		String label = Messages.getMessage(MessageCodes.ECRF_ENTRY_SECTION_SERIES_INDEX_LABEL, item.getSectionLocalized(), item.getSelectionIndex());
		if (!CommonUtil.isEmptyString(item.getValueSummary())) {
			label = label + " | " + item.getValueSummary();
		}
		return label;
	}

	private static LinkedHashMap<String, ArrayList<ECRFSectionProgressVO>> groupSectionProgress(Collection<ECRFSectionProgressVO> sections) {
		LinkedHashMap<String, ArrayList<ECRFSectionProgressVO>> grouped = new LinkedHashMap<String, ArrayList<ECRFSectionProgressVO>>();
		if (sections == null) {
			return grouped;
		}
		Iterator<ECRFSectionProgressVO> it = sections.iterator();
		while (it.hasNext()) {
			ECRFSectionProgressVO progress = it.next();
			String section = progress.getSection() != null ? progress.getSection() : "";
			ArrayList<ECRFSectionProgressVO> rows = grouped.get(section);
			if (rows == null) {
				rows = new ArrayList<ECRFSectionProgressVO>();
				grouped.put(section, rows);
			}
			rows.add(progress);
		}
		return grouped;
	}

	private static ArrayList<SelectItem> mergeEcrfFilterSections(ECRFProgressVO ecrfProgress, ECRFProgressVO sectionEcrfProgress) {
		ArrayList<SelectItem> filterSections = new ArrayList<SelectItem>();
		if (ecrfProgress != null && ecrfProgress.getSections() != null && ecrfProgress.getSections().size() > 0) {
			LinkedHashMap<String, ArrayList<ECRFSectionProgressVO>> grouped = groupSectionProgress(ecrfProgress.getSections());
			if (sectionEcrfProgress != null) {
				Iterator<Map.Entry<String, ArrayList<ECRFSectionProgressVO>>> refreshedIt = groupSectionProgress(sectionEcrfProgress.getSections()).entrySet().iterator();
				while (refreshedIt.hasNext()) {
					Map.Entry<String, ArrayList<ECRFSectionProgressVO>> refreshed = refreshedIt.next();
					grouped.put(refreshed.getKey(), refreshed.getValue());
				}
			}
			ecrfProgress.getSections().clear();
			Iterator<ArrayList<ECRFSectionProgressVO>> groups = grouped.values().iterator();
			while (groups.hasNext()) {
				ArrayList<ECRFSectionProgressVO> rows = groups.next();
				ecrfProgress.getSections().addAll(rows);
				ECRFSectionProgressVO summary = rows.get(0);
				if (Boolean.TRUE.equals(summary.getSeries())) {
					boolean addedIndex = false;
					for (int i = 1; i < rows.size(); i++) {
						ECRFSectionProgressVO indexProgress = rows.get(i);
						if (indexProgress.getIndex() == null) {
							continue;
						}
						addSeriesIndexFilterSection(filterSections, indexProgress, summary.getIndex());
						addedIndex = true;
					}
					if (!addedIndex) {
						addEmptySeriesIndexFilterSection(filterSections, summary);
					}
				} else {
					String closedLabel = summary.getSectionLocalized();
					if (CommonUtil.isEmptyString(closedLabel)) {
						closedLabel = summary.getSection();
					}
					filterSections.add(new SelectItem(new EcrfSectionProgressItemValue(summary), closedLabel));
				}
			}
		}
		if (ecrfProgress != null) {
			ECRFSectionProgressVO noSelectionSectionProgress = new EcrfSectionProgressItemValue();
			noSelectionSectionProgress.setSection(CommonUtil.NO_SELECTION_VALUE);
			noSelectionSectionProgress.setIndex(null);
			noSelectionSectionProgress.setSeries(false);
			if (sectionEcrfProgress != null) {
				noSelectionSectionProgress.setFieldCount(sectionEcrfProgress.getFieldCount());
				noSelectionSectionProgress.setSavedValueCount(sectionEcrfProgress.getSavedValueCount());
				noSelectionSectionProgress.setMandatoryFieldCount(sectionEcrfProgress.getMandatoryFieldCount());
				noSelectionSectionProgress.setMandatorySavedValueCount(sectionEcrfProgress.getMandatorySavedValueCount());
				noSelectionSectionProgress.setEcrfFieldStatusQueueCounts(sectionEcrfProgress.getEcrfFieldStatusQueueCounts());
			} else {
				noSelectionSectionProgress.setFieldCount(ecrfProgress.getFieldCount());
				noSelectionSectionProgress.setSavedValueCount(ecrfProgress.getSavedValueCount());
				noSelectionSectionProgress.setMandatoryFieldCount(ecrfProgress.getMandatoryFieldCount());
				noSelectionSectionProgress.setMandatorySavedValueCount(ecrfProgress.getMandatorySavedValueCount());
				noSelectionSectionProgress.setEcrfFieldStatusQueueCounts(ecrfProgress.getEcrfFieldStatusQueueCounts());
			}
			filterSections.add(0, new SelectItem(noSelectionSectionProgress, ""));
		} else {
			filterSections.add(0, new SelectItem(CommonUtil.NO_SELECTION_VALUE, ""));
		}
		return filterSections;
	}

	private static Boolean statusTypeContainsAction(ECRFStatusTypeVO statusType, ECRFStatusAction statusAction) {
		if (statusType != null && statusAction != null) {
			Iterator<ECRFStatusActionVO> it = statusType.getActions().iterator();
			while (it.hasNext()) {
				ECRFStatusAction action = it.next().getAction();
				if (statusAction.equals(action)) {
					return true;
				}
			}
			return false;
		}
		return null;
	}

	protected ProbandListEntryModel probandListEntryModel;
	protected EcrfVisitLazyModel ecrfVisitModel;
	private HashMap<Long, HashMap<Long, HashMap<String, EcrfFieldValueAuditTrailLogEagerModel>>> ecrfAuditTrailLogModelCache;
	private HashMap<ECRFFieldStatusQueue, HashMap<Long, HashMap<Long, HashMap<String, EcrfFieldStatusEntryLogEagerModel>>>> fieldStatusEntryLogModelCache;
	private Collection<ECRFStatusTypeVO> statusTypes;
	private Collection<ECRFStatusTypeVO> allStatusTypes;
	private ArrayList<SelectItem> filterSections;
	// the highest repeat index of the shown repeatable eCRF, to enable deleting the last form:
	private Long ecrfMaxRepeatIndex;
	private boolean ecrfMaxRepeatIndexLoaded;
	// a confirmation dialog stays clickable while it fades out: each time it is shown allows one clear or delete only
	private boolean clearValuesConfirmable;
	private Long deleteEcrfStatusEntryId;
	private ECRFProgressVO filterEcrfProgress;
	private SignatureVO signature;
	private HashMap<Long, HashMap<Long, HashMap<String, ECRFStatusEntryVO>>> ecrfStatusCache;
	private HashMap<Long, ECRFProgressSummaryVO> ecrfProgressSummaryCache;
	private HashMap<Long, HashMap<Long, HashMap<String, ECRFProgressVO>>> ecrfProgressCache;
	private String password;

	public EcrfStatusEntryBeanBase() {
		super();
		ecrfStatusCache = new HashMap<Long, HashMap<Long, HashMap<String, ECRFStatusEntryVO>>>();
		ecrfProgressSummaryCache = new HashMap<Long, ECRFProgressSummaryVO>();
		ecrfProgressCache = new HashMap<Long, HashMap<Long, HashMap<String, ECRFProgressVO>>>();
		filterEcrfProgress = null;
		probandListEntryModel = createProbandListEntryModel();
		ecrfVisitModel = new EcrfVisitLazyModel();
		ecrfAuditTrailLogModelCache = new HashMap<Long, HashMap<Long, HashMap<String, EcrfFieldValueAuditTrailLogEagerModel>>>();
		fieldStatusEntryLogModelCache = new HashMap<ECRFFieldStatusQueue, HashMap<Long, HashMap<Long, HashMap<String, EcrfFieldStatusEntryLogEagerModel>>>>();
		filterSections = new ArrayList<SelectItem>();
		statusTypes = new ArrayList<ECRFStatusTypeVO>();
		allStatusTypes = WebUtil.getEcrfStatusTypes();
		password = null;
	}

	@Override
	protected String changeAction(Long id) {
		DataTable.clearFilters(getProbandListEntryDataTableId());
		DataTable.clearFilters(getEcrfDataTableId());
		ecrf = null;
		visit = null;
		repeatIndex = null;
		probandListEntry = null;
		ecrfStatus = null;
		probandListEntryModel.clearSelectedColumns();
		ecrfVisitModel.setProbandListEntryId(null);
		ecrfVisitModel.setActive(true);
		ecrfVisitModel.updateRowCount();
		changeSpecific(id);
		probandListEntryModel.resetRows();
		probandListEntryModel.updateRowCount();
		ecrfFieldValueBean.setFieldQuery(null);
		initSets(false);
		return CHANGE_OUTCOME;
	}

	protected abstract void changeSpecific(Long id);

	private void clearCaches() {
		ecrfMaxRepeatIndexLoaded = false;
		ecrfStatusCache.clear();
		ecrfProgressSummaryCache.clear();
		ecrfProgressCache.clear();
		ecrfAuditTrailLogModelCache.clear();
		fieldStatusEntryLogModelCache.clear();
	}

	private void clearFromCache(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex) {
		ecrfMaxRepeatIndexLoaded = false;
		clearFromEcrfStatusCache(listEntryVO, ecrfVO, visitVO, repeatIndex);
		clearFromEcrfProgressSummaryCache(listEntryVO);
		clearFromEcrfProgressCache(listEntryVO, ecrfVO, visitVO, repeatIndex);
		clearFromEcrfAuditTrailLogModelCache(listEntryVO, ecrfVO, visitVO, repeatIndex);
		ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
		for (int i = 0; i < queues.length; i++) {
			clearFromFieldStatusEntryLogModelCache(queues[i], listEntryVO, ecrfVO, visitVO, repeatIndex);
		}
	}

	private EcrfFieldValueAuditTrailLogEagerModel clearFromEcrfAuditTrailLogModelCache(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex) {
		if (listEntryVO != null && ecrfVO != null) {
			if (ecrfAuditTrailLogModelCache.containsKey(listEntryVO.getId())) {
				HashMap<Long, HashMap<String, EcrfFieldValueAuditTrailLogEagerModel>> visitEcrfMap = ecrfAuditTrailLogModelCache.get(listEntryVO.getId());
				if (visitEcrfMap != null && visitEcrfMap.containsKey(ecrfVO.getId())) {
					HashMap<String, EcrfFieldValueAuditTrailLogEagerModel> ecrfMap = visitEcrfMap.get(ecrfVO.getId());
					Long visitId = visitVO != null ? visitVO.getId() : null;
					String entryKey = WebUtil.getEcrfEntryKey(visitId, repeatIndex);
					if (ecrfMap != null && ecrfMap.containsKey(entryKey)) {
						return ecrfMap.remove(entryKey);
					}
				}
			}
		}
		return null;
	}

	private ECRFProgressVO clearFromEcrfProgressCache(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex) {
		if (listEntryVO != null && ecrfVO != null) {
			if (ecrfProgressCache.containsKey(listEntryVO.getId())) {
				HashMap<Long, HashMap<String, ECRFProgressVO>> visitEcrfMap = ecrfProgressCache.get(listEntryVO.getId());
				if (visitEcrfMap != null && visitEcrfMap.containsKey(ecrfVO.getId())) {
					HashMap<String, ECRFProgressVO> ecrfMap = visitEcrfMap.get(ecrfVO.getId());
					Long visitId = visitVO != null ? visitVO.getId() : null;
					String entryKey = WebUtil.getEcrfEntryKey(visitId, repeatIndex);
					if (ecrfMap != null && ecrfMap.containsKey(entryKey)) {
						return ecrfMap.remove(entryKey);
					}
				}
			}
		}
		return null;
	}

	private ECRFProgressSummaryVO clearFromEcrfProgressSummaryCache(ProbandListEntryOutVO listEntryVO) {
		if (listEntryVO != null) {
			if (ecrfProgressSummaryCache.containsKey(listEntryVO.getId())) {
				return ecrfProgressSummaryCache.remove(listEntryVO.getId());
			}
		}
		return null;
	}

	private ECRFStatusEntryVO clearFromEcrfStatusCache(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex) {
		if (listEntryVO != null && ecrfVO != null) {
			if (ecrfStatusCache.containsKey(listEntryVO.getId())) {
				HashMap<Long, HashMap<String, ECRFStatusEntryVO>> visitEcrfMap = ecrfStatusCache.get(listEntryVO.getId());
				if (visitEcrfMap != null && visitEcrfMap.containsKey(ecrfVO.getId())) {
					HashMap<String, ECRFStatusEntryVO> ecrfMap = visitEcrfMap.get(ecrfVO.getId());
					Long visitId = visitVO != null ? visitVO.getId() : null;
					String entryKey = WebUtil.getEcrfEntryKey(visitId, repeatIndex);
					if (ecrfMap != null && ecrfMap.containsKey(entryKey)) {
						return ecrfMap.remove(entryKey);
					}
				}
			}
		}
		return null;
	}

	private EcrfFieldStatusEntryLogEagerModel clearFromFieldStatusEntryLogModelCache(ECRFFieldStatusQueue queue, ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO,
			VisitOutVO visitVO, Long repeatIndex) {
		if (queue != null && listEntryVO != null && ecrfVO != null) {
			if (fieldStatusEntryLogModelCache.containsKey(queue)) {
				HashMap<Long, HashMap<Long, HashMap<String, EcrfFieldStatusEntryLogEagerModel>>> queueVisitEcrfMap = fieldStatusEntryLogModelCache.get(queue);
				if (queueVisitEcrfMap != null && queueVisitEcrfMap.containsKey(listEntryVO.getId())) {
					HashMap<Long, HashMap<String, EcrfFieldStatusEntryLogEagerModel>> visitEcrfMap = queueVisitEcrfMap.get(listEntryVO.getId());
					if (visitEcrfMap != null && visitEcrfMap.containsKey(ecrfVO.getId())) {
						HashMap<String, EcrfFieldStatusEntryLogEagerModel> ecrfMap = visitEcrfMap.get(ecrfVO.getId());
						Long visitId = visitVO != null ? visitVO.getId() : null;
						String entryKey = WebUtil.getEcrfEntryKey(visitId, repeatIndex);
						if (ecrfMap != null && ecrfMap.containsKey(entryKey)) {
							return ecrfMap.remove(entryKey);
						}
					}
				}
			}
		}
		return null;
	}

	public void confirmClearValues() {
		clearValuesConfirmable = true;
	}

	public final void clearValues() {
		clearConfirmedValues(false);
	}

	public final void clearSectionValues() {
		clearConfirmedValues(true);
	}

	private void clearConfirmedValues(boolean wholeSection) {
		if (clearValuesConfirmable) {
			clearValuesConfirmable = false;
			actionPostProcess(clearValuesAction(wholeSection));
		} else {
			ignoreRepeatedConfirmation();
		}
	}

	private void ignoreRepeatedConfirmation() {
		// nothing changed, the page is shown again
		ecrfFieldValueBean.appendRequestContextCallbackArgs(true);
		appendRequestContextCallbackArgs(true);
	}

	private String clearValuesAction(boolean wholeSection) {
		String selectedSection = ecrfFieldValueBean.getFilterSection();
		if (wholeSection) {
			ecrfFieldValueBean.deleteSection();
		} else {
			ecrfFieldValueBean.delete();
		}
		Long selectedIndex = ecrfFieldValueBean.getFilterIndex(); // the index the value bean loaded after the clear
		initSpecificSets();
		password = null;
		clearFromCache(probandListEntry, ecrf, visit, repeatIndex);
		Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
		Long ecrfId = ecrf == null ? null : ecrf.getId();
		Long visitId = visit != null ? visit.getId() : null;
		filterSections = getEcrfFilterSections(listEntryId, ecrfId, visitId, repeatIndex, true);
		reselectFilterSection(selectedSection, selectedIndex);
		loadNewEcrfStatus();
		signature = loadSignature();
		addMessages();
		return UPDATE_OUTCOME;
	}

	public final void addEcrfEntry() {
		// the blank form of the next entry replaces the shown one
		if (checkUnsavedValues()) {
			actionPostProcess(addEcrfEntryAction());
		}
	}

	public String addEcrfEntryAction() {
		// a further entry of a repeatable eCRF: the blank form with the next repeat index, the entry is created when it is saved
		if (isAddEcrfEntryEnabled()) {
			try {
				if (ecrfStatus == null) {
					// no gaps: a shown form that was never saved is created first, with the initial status a first value save gives it ("in progress")
					Iterator<ECRFStatusTypeVO> initialStatusTypesIt = WebUtil.getServiceLocator().getSelectionSetService().getInitialEcrfStatusTypes(WebUtil.getAuthentication())
							.iterator();
					if (!initialStatusTypesIt.hasNext()) {
						return ERROR_OUTCOME;
					}
					WebUtil.getServiceLocator().getTrialService().setEcrfStatusEntry(WebUtil.getAuthentication(), probandListEntry.getId(), ecrf.getId(),
							visit != null ? visit.getId() : null, repeatIndex, ecrfFieldValueBean.getEcrfStatusEntryId(), 0l, initialStatusTypesIt.next().getId(), null);
					ecrfVisitModel.updateRowCount();
					clearFromCache(probandListEntry, ecrf, visit, repeatIndex);
				}
				Long maxRepeatIndex = WebUtil.getServiceLocator().getTrialService().getEcrfMaxRepeatIndex(WebUtil.getAuthentication(), probandListEntry.getId(), ecrf.getId(),
						visit != null ? visit.getId() : null);
				repeatIndex = (maxRepeatIndex != null ? maxRepeatIndex + 1l : 0l);
				ecrfFieldValueBean.setFieldQuery(null);
				initSets(SET_FIRST_FILTER_SECTION);
				return CHANGE_OUTCOME;
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
		return ERROR_OUTCOME;
	}

	public boolean isAddEcrfEntryEnabled() {
		// no gaps: a shown entry that does not exist yet is created when the next one is opened
		return ecrf != null && ecrf.getRepeatable() && isEditable();
	}

	public boolean isEcrfRepeatable() {
		return ecrf != null && ecrf.getRepeatable();
	}

	public final void deleteEcrfEntry() {
		if (deleteEcrfStatusEntryId != null) {
			actionPostProcess(deleteEcrfEntryAction());
		} else {
			ignoreRepeatedConfirmation();
		}
	}

	public void confirmDeleteEcrfEntry() {
		// the form named in the confirmation dialog
		deleteEcrfStatusEntryId = isDeleteEcrfEntryEnabled() ? ecrfStatus.getId() : null;
	}

	public String deleteEcrfEntryAction() {
		// the last form of a repeatable eCRF is deleted with its data; the form before is shown then.
		// each confirmation deletes the form it was shown for only, not the form before with a second click:
		Long confirmedEcrfStatusEntryId = deleteEcrfStatusEntryId;
		deleteEcrfStatusEntryId = null;
		if (confirmedEcrfStatusEntryId != null && isDeleteEcrfEntryEnabled() && confirmedEcrfStatusEntryId.equals(ecrfStatus.getId())) {
			try {
				WebUtil.getServiceLocator().getTrialService().deleteEcrfStatusEntry(WebUtil.getAuthentication(), probandListEntry.getId(), ecrf.getId(),
						visit != null ? visit.getId() : null, repeatIndex, confirmedEcrfStatusEntryId);
				repeatIndex = Math.max(0l, repeatIndex - 1l);
				ecrfVisitModel.updateRowCount();
				ecrfFieldValueBean.setFieldQuery(null);
				initSets(SET_FIRST_FILTER_SECTION);
				addOperationSuccessMessage(MessageCodes.DELETE_OPERATION_SUCCESSFUL);
				return DELETE_OUTCOME;
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
		return ERROR_OUTCOME;
	}

	public boolean isDeleteEcrfEntryEnabled() {
		// no gaps: only the last form can be deleted
		if (ecrf != null && ecrf.getRepeatable() && ecrfStatus != null && repeatIndex != null && isEditable()) {
			if (!ecrfMaxRepeatIndexLoaded) {
				ecrfMaxRepeatIndex = null;
				try {
					ecrfMaxRepeatIndex = WebUtil.getServiceLocator().getTrialService().getEcrfMaxRepeatIndex(WebUtil.getAuthentication(), probandListEntry.getId(), ecrf.getId(),
							visit != null ? visit.getId() : null);
				} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				} catch (AuthenticationException e) {
					WebUtil.publishException(e);
				}
				ecrfMaxRepeatIndexLoaded = true;
			}
			return repeatIndex.equals(ecrfMaxRepeatIndex);
		}
		return false;
	}

	public String getEcrfRepeatName() {
		return ecrf != null ? CommonUtil.getEcrfRepeatName(ecrf.getName(), repeatIndex) : null;
	}

	public String getEcrfRepeatTitle() {
		return ecrf != null ? CommonUtil.getEcrfRepeatName(ecrf.getTitle(), repeatIndex) : null;
	}

	protected abstract ProbandListEntryModel createProbandListEntryModel();

	public Collection<ECRFStatusTypeVO> getAllStatusTypes() {
		return allStatusTypes;
	}

	public StreamedContent getAuditTrailExcelStreamedContent(ProbandListEntryOutVO listEntry) throws Exception {
		if (listEntry != null) {
			try {
				AuditTrailExcelVO auditTrailExcel = WebUtil.getServiceLocator().getTrialService().exportAuditTrail(WebUtil.getAuthentication(), null, listEntry.getId(), null,
						null, null);
				return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(auditTrailExcel.getDocumentDatas())).contentType(auditTrailExcel.getContentType().getMimeType()).name(auditTrailExcel.getFileName()).build();
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
				throw e;
			} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
				throw e;
			}
		}
		return null;
	}

	private ECRFProgressVO getCachedEcrfProgress(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex) {
		if (listEntryVO != null && ecrfVO != null) {
			HashMap<Long, HashMap<String, ECRFProgressVO>> ecrfVisitMap;
			if (ecrfProgressCache.containsKey(listEntryVO.getId())) {
				ecrfVisitMap = ecrfProgressCache.get(listEntryVO.getId());
			} else {
				ecrfVisitMap = new HashMap<Long, HashMap<String, ECRFProgressVO>>();
				ecrfProgressCache.put(listEntryVO.getId(), ecrfVisitMap);
			}
			HashMap<String, ECRFProgressVO> ecrfMap;
			if (ecrfVisitMap.containsKey(ecrfVO.getId())) {
				ecrfMap = ecrfVisitMap.get(ecrfVO.getId());
			} else {
				ecrfMap = new HashMap<String, ECRFProgressVO>();
				ecrfVisitMap.put(ecrfVO.getId(), ecrfMap);
			}
			ECRFProgressVO ecrfProgressVO;
			Long visitId = visitVO != null ? visitVO.getId() : null;
			String entryKey = WebUtil.getEcrfEntryKey(visitId, repeatIndex);
			if (ecrfMap.containsKey(entryKey)) {
				ecrfProgressVO = ecrfMap.get(entryKey);
			} else {
				ecrfProgressVO = WebUtil.getEcrfProgress(listEntryVO.getId(), ecrfVO.getId(), visitId, repeatIndex, false);
				ecrfMap.put(entryKey, ecrfProgressVO);
			}
			return ecrfProgressVO;
		}
		return null;
	}

	private ECRFProgressSummaryVO getCachedEcrfProgressSummary(ProbandListEntryOutVO listEntryVO) {
		if (listEntryVO != null) {
			ECRFProgressSummaryVO ecrfProgressSummaryVO;
			if (ecrfProgressSummaryCache.containsKey(listEntryVO.getId())) {
				ecrfProgressSummaryVO = ecrfProgressSummaryCache.get(listEntryVO.getId());
			} else {
				ecrfProgressSummaryVO = WebUtil.getEcrfProgressSummary(listEntryVO.getId(), false, false);
				ecrfProgressSummaryCache.put(listEntryVO.getId(), ecrfProgressSummaryVO);
			}
			return ecrfProgressSummaryVO;
		}
		return null;
	}

	private ECRFStatusEntryVO getCachedEcrfStatusEntry(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex) {
		if (ecrfVO != null && listEntryVO != null) {
			HashMap<Long, HashMap<String, ECRFStatusEntryVO>> ecrfVisitMap;
			if (ecrfStatusCache.containsKey(listEntryVO.getId())) {
				ecrfVisitMap = ecrfStatusCache.get(listEntryVO.getId());
			} else {
				ecrfVisitMap = new HashMap<Long, HashMap<String, ECRFStatusEntryVO>>();
				ecrfStatusCache.put(listEntryVO.getId(), ecrfVisitMap);
			}
			HashMap<String, ECRFStatusEntryVO> ecrfMap;
			if (ecrfVisitMap.containsKey(ecrfVO.getId())) {
				ecrfMap = ecrfVisitMap.get(ecrfVO.getId());
			} else {
				ecrfMap = new HashMap<String, ECRFStatusEntryVO>();
				ecrfVisitMap.put(ecrfVO.getId(), ecrfMap);
			}
			ECRFStatusEntryVO statusEntryVO;
			Long visitId = visitVO != null ? visitVO.getId() : null;
			String entryKey = WebUtil.getEcrfEntryKey(visitId, repeatIndex);
			if (ecrfMap.containsKey(entryKey)) {
				statusEntryVO = ecrfMap.get(entryKey);
			} else {
				statusEntryVO = WebUtil.getEcrfStatusEntry(listEntryVO.getId(), ecrfVO.getId(), visitId, repeatIndex);
				ecrfMap.put(entryKey, statusEntryVO);
			}
			return statusEntryVO;
		}
		return null;
	}

	private long getDoneEcrfCount() {
		if (probandListEntry != null) {
			try {
				return WebUtil.getServiceLocator().getTrialService().getEcrfStatusEntryCount(WebUtil.getAuthentication(), probandListEntry.getId(), null, null, null, null, null, true,
						null,
						null, null);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return 0l;
	}

	public EcrfFieldValueAuditTrailLogEagerModel getEcrfAuditTrailLogModel(ECRFVisitVO ecrfVisit) {
		return EcrfFieldValueAuditTrailLogEagerModel.getCachedAuditTrailLogModel(probandListEntry, ecrfVisit.getEcrf(), ecrfVisit.getVisit(), ecrfVisit.getRepeatIndex(),
				ecrfAuditTrailLogModelCache);
	}

	protected abstract String getEcrfDataTableId();

	public ECRFFieldStatusQueueCountVO getEcrfFieldStatusCount(ECRFVisitVO ecrfVisit, String queues) {
		ECRFProgressVO ecrfProgress = getCachedEcrfProgress(probandListEntry, ecrfVisit.getEcrf(), ecrfVisit.getVisit(), ecrfVisit.getRepeatIndex());
		ECRFFieldStatusQueueCountVO result = null;
		if (ecrfProgress != null && ecrfProgress.getStatusEntry() != null) {
			ArrayList<Enum<ECRFFieldStatusQueue>> queuesToInclude = WebUtil.getEnumList(queues, ECRFFieldStatusQueue.class);
			result = new ECRFFieldStatusQueueCountVO();
			Iterator<ECRFFieldStatusQueueCountVO> it = ecrfProgress.getEcrfFieldStatusQueueCounts().iterator();
			while (it.hasNext()) {
				ECRFFieldStatusQueueCountVO queueCount = it.next();
				if (queuesToInclude.contains(queueCount.getQueue())) {
					result.setInitial(result.getInitial() + queueCount.getInitial());
					result.setUpdated(result.getUpdated() + queueCount.getUpdated());
					result.setProposed(result.getProposed() + queueCount.getProposed());
					result.setResolved(result.getResolved() + queueCount.getResolved());
					result.setUnresolved(result.getUnresolved() + queueCount.getUnresolved());
					result.setTotal(result.getTotal() + queueCount.getTotal());
				}
			}
		}
		return result;
	}

	private ArrayList<SelectItem> getEcrfFilterSections(Long listEntryId, Long ecrfId, Long visitId, Long repeatIndex, boolean update) {
		ECRFProgressVO sectionEcrfProgress = null;
		if (update && filterEcrfProgress != null) {
			if (!CommonUtil.isEmptyString(ecrfFieldValueBean.getFilterSection())) {
				try {
					sectionEcrfProgress = WebUtil.getServiceLocator().getTrialService().getEcrfProgress(WebUtil.getAuthentication(), listEntryId, ecrfId, visitId, repeatIndex,
							ecrfFieldValueBean.getFilterSection());
				} catch (AuthenticationException e) {
					WebUtil.publishException(e);
				} catch (AuthorisationException e) {
				} catch (ServiceException e) {
				} catch (IllegalArgumentException e) {
				}
			} else {
				filterEcrfProgress = WebUtil.getEcrfProgress(listEntryId, ecrfId, visitId, repeatIndex, true);
			}
		} else {
			filterEcrfProgress = WebUtil.getEcrfProgress(listEntryId, ecrfId, visitId, repeatIndex, true);
		}
		return mergeEcrfFilterSections(filterEcrfProgress, sectionEcrfProgress);
	}

	public EcrfVisitLazyModel getEcrfVisitModel() {
		return ecrfVisitModel;
	}

	public String getEcrfPdfButtonLabel(boolean blank) {
		if (ecrf != null) {
			if (blank) {
				return Messages.getMessage(MessageCodes.BLANK_ECRF_PDF_BUTTON_LABEL,
						CommonUtil.getEcrfVisitName(ecrf, visit, repeatIndex));
			} else {
				return Messages.getMessage(MessageCodes.ECRF_PDF_BUTTON_LABEL,
						CommonUtil.getEcrfVisitName(ecrf, visit, repeatIndex));
			}
		}
		return "";
	}

	public StreamedContent getEcrfPdfStreamedContent(ProbandListEntryOutVO listEntry, boolean blank) throws Exception {
		if (listEntry != null) {
			try {
				ECRFPDFVO ecrfPdf = WebUtil.getServiceLocator().getTrialService().renderEcrfs(WebUtil.getAuthentication(), null, listEntry.getId(), null, null, null, null, null, null,
						null, null, null, blank);
				return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(ecrfPdf.getDocumentDatas())).contentType(ecrfPdf.getContentType().getMimeType()).name(ecrfPdf.getFileName()).build();
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
				throw e;
			} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
				throw e;
			}
		}
		return null;
	}

	public StreamedContent getDoneEcrfPdfStreamedContent(ProbandListEntryOutVO listEntry) throws Exception {
		if (listEntry != null) {
			try {
				ECRFPDFVO ecrfPdf = WebUtil.getServiceLocator().getTrialService().renderEcrfs(WebUtil.getAuthentication(), null, listEntry.getId(), null, null, null, null, null, true,
						null, null, null, false);
				return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(ecrfPdf.getDocumentDatas())).contentType(ecrfPdf.getContentType().getMimeType()).name(ecrfPdf.getFileName()).build();
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
				throw e;
			} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
				throw e;
			}
		}
		return null;
	}

	public String getEcrfProgressLabel(ECRFVisitVO ecrfVisit) {
		ECRFProgressVO ecrfProgress = getCachedEcrfProgress(probandListEntry, ecrfVisit.getEcrf(), ecrfVisit.getVisit(), ecrfVisit.getRepeatIndex());
		if (ecrfProgress != null && ecrfProgress.getFieldCount() > 0l) {
			return Messages.getMessage(MessageCodes.ECRF_PROGRESS_LABEL, ecrfProgress.getSavedValueCount(), ecrfProgress.getFieldCount());
		}
		return null;
	}

	public ECRFProgressSummaryVO getEcrfProgressSummary(ProbandListEntryOutVO listEntryVO) {
		return getCachedEcrfProgressSummary(listEntryVO);
	}

	public String getEcrfProgressSummaryLabel(ProbandListEntryOutVO listEntryVO) {
		ECRFProgressSummaryVO progressSummary = getCachedEcrfProgressSummary(listEntryVO);
		if (progressSummary != null && progressSummary.getEcrfTotalCount() > 0l) {
			return Messages.getMessage(MessageCodes.ECRF_PROGRESS_SUMMARY_LABEL, progressSummary.getEcrfDoneCount(), progressSummary.getEcrfTotalCount());
		}
		return null;
	}

	public int getEcrfProgressSummaryValue(ProbandListEntryOutVO listEntryVO) {
		ECRFProgressSummaryVO progressSummary = getCachedEcrfProgressSummary(listEntryVO);
		if (progressSummary != null && progressSummary.getEcrfTotalCount() > 0l) {
			return Math.round(((float) Settings.getInt(SettingCodes.PROGRESS_BAR_MAX_VALUE, Bundle.SETTINGS, DefaultSettings.PROGRESS_BAR_MAX_VALUE) * progressSummary
					.getEcrfDoneCount()) / (progressSummary.getEcrfTotalCount()));
		}
		return 0;
	}

	public int getEcrfProgressValue(ECRFVisitVO ecrfVisit) {
		ECRFProgressVO ecrfProgress = getCachedEcrfProgress(probandListEntry, ecrfVisit.getEcrf(), ecrfVisit.getVisit(), ecrfVisit.getRepeatIndex());
		if (ecrfProgress != null && ecrfProgress.getFieldCount() > 0l) {
			return Math.round(((float) Settings.getInt(SettingCodes.PROGRESS_BAR_MAX_VALUE, Bundle.SETTINGS, DefaultSettings.PROGRESS_BAR_MAX_VALUE) * ecrfProgress
					.getSavedValueCount()) / (ecrfProgress.getFieldCount()));
		}
		return 0;
	}

	public String getEcrfSectionProgressLabel(ECRFSectionProgressVO sectionProgress) {
		if (sectionProgress != null) {
			if (selectionIndex(sectionProgress) != null) {
				if (sectionProgress.getFieldCount() > 0l) {
					return Messages.getMessage(MessageCodes.ECRF_SECTION_PROGRESS_LABEL, sectionProgress.getSavedValueCount(), sectionProgress.getFieldCount());
				}
			} else if (sectionProgress.getSeries()) {
				return Messages.getMessage(MessageCodes.ECRF_SECTION_PROGRESS_SERIES_LABEL, sectionProgress.getIndex() != null ? sectionProgress.getIndex().longValue() : 0l);
			} else if (sectionProgress.getFieldCount() > 0l) {
				return Messages.getMessage(MessageCodes.ECRF_SECTION_PROGRESS_LABEL, sectionProgress.getSavedValueCount(), sectionProgress.getFieldCount());
			}
		}
		return "";
	}

	public int getEcrfSectionProgressValue(ECRFSectionProgressVO sectionProgress) {
		if (sectionProgress != null) {
			if (selectionIndex(sectionProgress) != null) {
				if (sectionProgress.getFieldCount() > 0l) {
					return Math.round(((float) Settings.getInt(SettingCodes.PROGRESS_BAR_MAX_VALUE, Bundle.SETTINGS, DefaultSettings.PROGRESS_BAR_MAX_VALUE)
							* sectionProgress.getSavedValueCount()) / (sectionProgress.getFieldCount()));
				}
			} else if (sectionProgress.getSeries()) {
				return sectionProgress.getIndex() != null ? Settings.getInt(SettingCodes.PROGRESS_BAR_MAX_VALUE, Bundle.SETTINGS, DefaultSettings.PROGRESS_BAR_MAX_VALUE) : 0;
			} else if (sectionProgress.getFieldCount() > 0l) {
				return Math.round(((float) Settings.getInt(SettingCodes.PROGRESS_BAR_MAX_VALUE, Bundle.SETTINGS, DefaultSettings.PROGRESS_BAR_MAX_VALUE) * sectionProgress
						.getSavedValueCount()) / (sectionProgress.getFieldCount()));
			}
		}
		return 0;
	}

	public String getFilterSectionIndexLabel(ECRFSectionProgressVO sectionProgress) {
		Long index = selectionIndex(sectionProgress);
		if (index == null) {
			return "";
		}
		return Messages.getMessage(MessageCodes.ECRF_SECTION_PROGRESS_SERIES_LABEL, index);
	}

	public String getFilterSectionProgressId(ECRFSectionProgressVO sectionProgress) {
		if (sectionProgress == null) {
			return "";
		}
		String section = sectionProgress.getSection() != null ? sectionProgress.getSection() : "";
		Long index = selectionIndex(sectionProgress);
		if (index == null) {
			return section;
		}
		return section + "\u001f" + index;
	}

	public ECRFStatusEntryVO getEcrfStatusEntry(ECRFVisitVO ecrfVisit) {
		return getCachedEcrfStatusEntry(probandListEntry, ecrfVisit.getEcrf(), ecrfVisit.getVisit(), ecrfVisit.getRepeatIndex());
	}

	public String getEcrfStatusTypeButtonLabel(ECRFStatusTypeVO statusType) {
		return Messages.getMessage(MessageCodes.NO_ECRF_STATUS_TYPE_BUTTON_LABEL, getEcrfStatusTypeLabel(statusType));
	}

	public boolean getEcrfStatusTypeConfirmationRequired(ECRFStatusTypeVO statusType) {
		return Boolean.TRUE.equals(statusTypeContainsAction(statusType, ECRFStatusAction.CLEAR_VALUES));
	}

	public boolean getEcrfStatusTypePasswordRequired(ECRFStatusTypeVO statusType) {
		if (Settings.getBoolean(SettingCodes.ECRF_STATUS_UPDATE_REQUIRES_PASSWORD, Bundle.SETTINGS,
				DefaultSettings.ECRF_STATUS_UPDATE_REQUIRES_PASSWORD)) {
			return Boolean.TRUE.equals(statusTypeContainsAction(statusType, ECRFStatusAction.SIGN_ECRF));
		} else {
			return false;
		}
	}

	public EcrfFieldStatusEntryLogEagerModel getFieldStatusEntryLogModel(ECRFVisitVO ecrfVisit, ECRFFieldStatusQueue queue) {
		return EcrfFieldStatusEntryLogEagerModel.getCachedFieldStatusEntryLogModel(queue, probandListEntry, ecrfVisit.getEcrf(), ecrfVisit.getVisit(), ecrfVisit.getRepeatIndex(),
				fieldStatusEntryLogModelCache);
	}

	public String getFieldStatusEntryLogTabTitle(ECRFVisitVO ecrfVisit, ECRFFieldStatusQueue queue) {
		return WebUtil.getTabTitleString(MessageCodes.ECRF_FIELD_STATUS_ENTRY_TAB_TITLE, MessageCodes.ECRF_FIELD_STATUS_ENTRY_TAB_TITLE_WITH_COUNT,
				new Long(EcrfFieldStatusEntryLogEagerModel.getCachedFieldStatusEntryLogModel(queue, probandListEntry, ecrfVisit.getEcrf(), ecrfVisit.getVisit(), ecrfVisit.getRepeatIndex(),
				fieldStatusEntryLogModelCache)
						.getAllRowCount()),
				WebUtil.getEcrfFieldStatusQueueName(queue));
	}

	public ArrayList<SelectItem> getFilterSections() {
		return filterSections;
	}

	public String getPassword() {
		return password;
	}

	protected abstract String getProbandListEntryDataTableId();

	public ProbandListEntryModel getProbandListEntryModel() {
		return probandListEntryModel;
	}

	public ECRFFieldStatusQueueCountVO getSectionFieldStatusCount(ECRFSectionProgressVO sectionProgress, String queues) {
		ECRFFieldStatusQueueCountVO result = null;
		if (sectionProgress != null) {
			ArrayList<Enum<ECRFFieldStatusQueue>> queuesToInclude = WebUtil.getEnumList(queues, ECRFFieldStatusQueue.class);
			result = new ECRFFieldStatusQueueCountVO();
			Iterator<ECRFFieldStatusQueueCountVO> it = sectionProgress.getEcrfFieldStatusQueueCounts().iterator();
			while (it.hasNext()) {
				ECRFFieldStatusQueueCountVO queueCount = it.next();
				if (queuesToInclude.contains(queueCount.getQueue())) {
					result.setInitial(result.getInitial() + queueCount.getInitial());
					result.setUpdated(result.getUpdated() + queueCount.getUpdated());
					result.setProposed(result.getProposed() + queueCount.getProposed());
					result.setResolved(result.getResolved() + queueCount.getResolved());
					result.setUnresolved(result.getUnresolved() + queueCount.getUnresolved());
					result.setTotal(result.getTotal() + queueCount.getTotal());
				}
			}
			if (result.getTotal() == 0l) {
				result = null;
			}
		}
		return result;
	}

	public ECRFVisitVO getSelectedEcrfVisit() {
		if (ecrf != null) {
			return new ECRFVisitVO(repeatIndex, ecrf, visit);
		} else {
			return null;
		}
	}

	public IDVO getSelectedProbandListEntry() {
		if (probandListEntry != null) {
			return IDVO.transformVo(probandListEntry);
		} else {
			return null;
		}
	}

	public SignatureVO getSignature() {
		return signature;
	}

	public Collection<ECRFStatusTypeVO> getStatusTypes() {
		return statusTypes;
	}

	public ECRFFieldStatusQueueCountVO getSummaryFieldStatusCount(ProbandListEntryOutVO listEntryVO, String queues) {
		ECRFProgressSummaryVO progressSummary = getCachedEcrfProgressSummary(listEntryVO);
		ECRFFieldStatusQueueCountVO result = null;
		if (progressSummary != null && progressSummary.getEcrfStatusEntryCount() > 0l) {
			ArrayList<Enum<ECRFFieldStatusQueue>> queuesToInclude = WebUtil.getEnumList(queues, ECRFFieldStatusQueue.class);
			result = new ECRFFieldStatusQueueCountVO();
			Iterator<ECRFFieldStatusQueueCountVO> it = progressSummary.getEcrfFieldStatusQueueCounts().iterator();
			while (it.hasNext()) {
				ECRFFieldStatusQueueCountVO queueCount = it.next();
				if (queuesToInclude.contains(queueCount.getQueue())) {
					result.setInitial(result.getInitial() + queueCount.getInitial());
					result.setUpdated(result.getUpdated() + queueCount.getUpdated());
					result.setProposed(result.getProposed() + queueCount.getProposed());
					result.setResolved(result.getResolved() + queueCount.getResolved());
					result.setUnresolved(result.getUnresolved() + queueCount.getUnresolved());
					result.setTotal(result.getTotal() + queueCount.getTotal());
				}
			}
		}
		return result;
	}

	public HashMap<Long, Long> getSummaryStatusCountMap(ProbandListEntryOutVO listEntryVO) {
		ECRFProgressSummaryVO progressSummary = getCachedEcrfProgressSummary(listEntryVO);
		if (progressSummary != null && progressSummary.getEcrfStatusEntryCount() > 0l) {
			Iterator<ECRFProgressVO> it = progressSummary.getEcrfs().iterator();
			HashMap<Long, Long> countMap = new HashMap<Long, Long>();
			while (it.hasNext()) {
				ECRFStatusEntryVO statusEntry = it.next().getStatusEntry();
				Long id = (statusEntry != null ? statusEntry.getStatus().getId() : null);
				if (id != null) {
					Long count;
					if (countMap.containsKey(id)) {
						count = countMap.get(id);
					} else {
						count = 0l;
					}
					countMap.put(id, count + 1l);
				}
			}
			return countMap;
		}
		return null;
	}

	private long getVerfiedEcrfCount() {
		if (probandListEntry != null) {
			try {
				return WebUtil.getServiceLocator().getTrialService().getEcrfStatusEntryCount(WebUtil.getAuthentication(), probandListEntry.getId(), null, null, null, null, null, null,
						null,
						null, true);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return 0l;
	}

	public void handleFilterSectionChange() {
		// unsaved values of the section left are kept as drafts
		ecrfFieldValueBean.handleFilterSectionChange();
		addMessages();
	}

	protected void initSets(boolean setFirstSection) {
		initSpecificSets();
		password = null;
		clearCaches();
		Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
		Long ecrfId = ecrf == null ? null : ecrf.getId();
		Long visitId = visit != null ? visit.getId() : null;
		ecrfStatus = WebUtil.getEcrfStatusEntry(listEntryId, ecrfId, visitId, repeatIndex);
		statusTypes = loadEcrfStatusTypes();
		ecrfFieldValueBean.setEcrfStatus(ecrfStatus);
		if (ecrfStatus != null) {
			ecrf = ecrfStatus.getEcrf();
			visit = ecrfStatus.getVisit();
			probandListEntry = ecrfStatus.getListEntry();
		}
		ecrfFieldValueBean.setProbandListEntry(probandListEntry);
		ecrfFieldValueBean.setVisit(visit);
		ecrfFieldValueBean.setRepeatIndex(repeatIndex);
		ecrfFieldValueBean.setFilterSectionProgress(null);
		ecrfFieldValueBean.setFilterIndex(null);
		filterSections = getEcrfFilterSections(listEntryId, ecrfId, visitId, repeatIndex, false);
		if (setFirstSection) {
			setFirstFilterSection();
		}
		ecrfFieldValueBean.changeRootEntity(ecrfId);
		signature = loadSignature();
		addMessages();
	}

	protected abstract void initSpecificSets();
	//	public boolean isShowEcrfLog() {
	//		return Settings.getBoolean(SettingCodes.SHOW_ECRF_STATUS_ECRF_LOG, Bundle.SETTINGS, DefaultSettings.SHOW_ECRF_STATUS_ECRF_LOG);
	//	}

	public boolean isSignEcrfsVisible() {
		return getVerfiedEcrfCount() > 0l || getDoneEcrfCount() > 0l;
	}

	public boolean isSignVerifiedEcrfsEnabled() {
		return getVerfiedEcrfCount() > 0l;
	}

	@Override
	public String loadAction() {
		initSpecificSets();
		password = null;
		clearFromCache(probandListEntry, ecrf, visit, repeatIndex);
		Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
		Long ecrfId = ecrf == null ? null : ecrf.getId();
		Long visitId = visit != null ? visit.getId() : null;
		filterSections = getEcrfFilterSections(listEntryId, ecrfId, visitId, repeatIndex, false);
		ecrfStatus = WebUtil.getEcrfStatusEntry(listEntryId, ecrfId, visitId, repeatIndex);
		statusTypes = loadEcrfStatusTypes();
		ecrfFieldValueBean.setEcrfStatus(ecrfStatus);
		if (ecrfStatus != null) {
			ecrf = ecrfStatus.getEcrf();
			ecrfFieldValueBean.setEcrf(ecrf);
			visit = ecrfStatus.getVisit();
			ecrfFieldValueBean.setVisit(visit);
			ecrfFieldValueBean.setRepeatIndex(repeatIndex);
			probandListEntry = ecrfStatus.getListEntry();
			ecrfFieldValueBean.setProbandListEntry(probandListEntry);
		}
		ecrfFieldValueBean.load();
		signature = loadSignature();
		addMessages();
		return LOAD_OUTCOME;
	}

	private Collection<ECRFStatusTypeVO> loadEcrfStatusTypes() {
		try {
			if (ecrfStatus != null) {
				return WebUtil.getServiceLocator().getSelectionSetService()
						.getEcrfStatusTypeTransitions(WebUtil.getAuthentication(), ecrfStatus.getStatus().getId());
			} else {
				return WebUtil.getServiceLocator().getSelectionSetService().getInitialEcrfStatusTypes(WebUtil.getAuthentication());
			}
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		return new ArrayList<ECRFStatusTypeVO>();
	}

	private SignatureVO loadSignature() {
		if (probandListEntry != null && ecrf != null) {
			try {
				return WebUtil.getServiceLocator().getTrialService().getEcrfSignature(WebUtil.getAuthentication(), probandListEntry.getId(), ecrf.getId(),
						visit != null ? visit.getId() : null, repeatIndex);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return null;
	}

	public void refreshEcrfProgress() {
		clearFromCache(probandListEntry, ecrf, visit, repeatIndex);
		Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
		Long ecrfId = ecrf == null ? null : ecrf.getId();
		Long visitId = visit != null ? visit.getId() : null;
		filterSections = getEcrfFilterSections(listEntryId, ecrfId, visitId, repeatIndex, true);
		appendRequestContextCallbackArgs(true);
	}

	private void setFirstFilterSection() {
		if (filterSections != null && filterSections.size() > 0) {
			Iterator<SelectItem> it = filterSections.iterator();
			while (it.hasNext()) {
				Object value = it.next().getValue();
				if (value instanceof ECRFSectionProgressVO) {
					if (!CommonUtil.isEmptyString(((ECRFSectionProgressVO) value).getSection())) {
						ecrfFieldValueBean.setFilterSectionProgress((ECRFSectionProgressVO) value);
						return;
					}
				} else if (value instanceof String) {
					if (!CommonUtil.isEmptyString((String) value)) {
						ecrfFieldValueBean.setFilterSection((String) value);
						return;
					}
				}
			}
		}
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void setSelectedEcrfVisit(ECRFVisitVO ecrfVisit) {
		if (ecrfVisit != null) {
			this.ecrf = ecrfVisit.getEcrf();
			this.visit = ecrfVisit.getVisit();
			this.repeatIndex = ecrfVisit.getRepeatIndex();
			ecrfFieldValueBean.setFieldQuery(null);
			initSets(SET_FIRST_FILTER_SECTION);
		}
	}

	public void setSelectedProbandListEntry(IDVO probandListEntry) {
		DataTable.clearFilters(getEcrfDataTableId());
		if (probandListEntry != null) {
			this.probandListEntry = (ProbandListEntryOutVO) probandListEntry.getVo();
		} else {
			this.probandListEntry = null;
		}
		ecrf = null;
		visit = null;
		repeatIndex = null;
		if (this.probandListEntry != null) {
			ecrfVisitModel.setProbandListEntryId(probandListEntry.getId());
		} else {
			ecrfVisitModel.setProbandListEntryId(null);
		}
		ecrfVisitModel.updateRowCount();
		ecrfFieldValueBean.setFieldQuery(null);
		initSets(false);
	}

	public void signAllEcrfs() {
		if (checkUnsavedValues()) {
			actionPostProcess(signAllEcrfsAction());
		}
	}

	public String signAllEcrfsAction() {
		return signEcrfsAction(true);
	}

	private boolean checkUnsavedValues() {
		// the form is loaded again after a status change (or replaced by the next entry), the unsaved values shown and those of other sections and pages would be lost:
		int shownUnsavedCount = ecrfFieldValueBean.getShownUnsavedCount();
		int hiddenDraftCount = ecrfFieldValueBean.getSectionHiddenDraftCount(null);
		if (shownUnsavedCount > 0 || hiddenDraftCount > 0) {
			if (shownUnsavedCount > 0) {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_ERROR, MessageCodes.ECRF_SHOWN_UNSAVED_VALUES, shownUnsavedCount);
			}
			if (hiddenDraftCount > 0) {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_ERROR, MessageCodes.ECRF_HIDDEN_UNSAVED_VALUES, hiddenDraftCount);
			}
			password = null;
			// the page is as before, so are the variables of the field calculation:
			ecrfFieldValueBean.appendRequestContextCallbackArgs(true);
			appendRequestContextCallbackArgs(true);
			return false;
		}
		return true;
	}

	private String signEcrfsAction(boolean signAll) {
		try {
			WebUtil.testPassword(password);
			Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
			Long ecrfId = ecrf == null ? null : ecrf.getId();
			Long visitId = visit != null ? visit.getId() : null;
			int signed = 0;
			if (listEntryId != null) {
				Collection<ECRFStatusEntryVO> ecrfStatusEntries = WebUtil.getServiceLocator().getTrialService()
						.signVerifiedEcrfs(WebUtil.getAuthentication(), null, listEntryId, signAll);
				signed = ecrfStatusEntries.size();
				if (signed > 0) {
					initSpecificSets();
					Iterator<ECRFStatusEntryVO> it = ecrfStatusEntries.iterator();
					while (it.hasNext()) {
						ECRFStatusEntryVO updatedEcrfStatus = it.next();
						if (listEntryId != null && listEntryId.equals(updatedEcrfStatus.getListEntry().getId())
								&& ecrfId != null && ecrfId.equals(updatedEcrfStatus.getEcrf().getId())
								&& ((visitId != null && updatedEcrfStatus.getVisit() != null && visitId.equals(updatedEcrfStatus.getVisit().getId()))
										|| (visitId == null && updatedEcrfStatus.getVisit() == null))
								&& (repeatIndex != null ? repeatIndex.equals(updatedEcrfStatus.getRepeatIndex()) : updatedEcrfStatus.getRepeatIndex() == null)) {
							ecrfStatus = updatedEcrfStatus;
						}
						clearFromCache(updatedEcrfStatus.getListEntry(), updatedEcrfStatus.getEcrf(), updatedEcrfStatus.getVisit(), updatedEcrfStatus.getRepeatIndex());
					}
					if (ecrfStatus != null) {
						statusTypes = loadEcrfStatusTypes();
						ecrfFieldValueBean.setEcrfStatus(ecrfStatus);
						ecrf = ecrfStatus.getEcrf();
						ecrfFieldValueBean.setEcrf(ecrf);
						visit = ecrfStatus.getVisit();
						ecrfFieldValueBean.setVisit(visit);
						ecrfFieldValueBean.setRepeatIndex(repeatIndex);
						probandListEntry = ecrfStatus.getListEntry();
						listEntryId = probandListEntry == null ? null : probandListEntry.getId();
						ecrfId = ecrf == null ? null : ecrf.getId();
						visitId = visit != null ? visit.getId() : null;
						filterSections = getEcrfFilterSections(listEntryId, ecrfId, visitId, repeatIndex, false);
						ecrfFieldValueBean.setProbandListEntry(probandListEntry);
						ecrfFieldValueBean.getPaginator().setToFirstPage();
						ecrfFieldValueBean.getPaginator().updatePSF();
						ecrfFieldValueBean.load();
						signature = loadSignature();
					}
					addMessages();
				}
			}
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_INFO, signed > 0 ? MessageCodes.BULK_UPDATE_OPERATION_SUCCESSFUL : MessageCodes.BULK_UPDATE_OPERATION_INCOMPLETE,
					signed);
			return BULK_UPDATE_OUTCOME;
		} catch (ServiceException e) {
			ecrfFieldValueBean.setInputModelErrorMsgs(e.getData());
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} catch (AuthorisationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} finally {
			password = null;
		}
		return ERROR_OUTCOME;
	}

	public void signVerifiedEcrfs() {
		if (checkUnsavedValues()) {
			actionPostProcess(signVerifiedEcrfsAction());
		}
	}

	public String signVerifiedEcrfsAction() {
		return signEcrfsAction(false);
	}

	public void updateWithDrafts() {
		ecrfFieldValueBean.setIncludeDrafts(true);
		try {
			update();
		} finally {
			ecrfFieldValueBean.setIncludeDrafts(false);
		}
	}

	@Override
	public String updateAction() {
		String selectedSection = ecrfFieldValueBean.getFilterSection();
		Long selectedIndex = selectionIndex(ecrfFieldValueBean.getFilterSectionProgress());
		ecrfFieldValueBean.update();
		initSpecificSets();
		password = null;
		clearFromCache(probandListEntry, ecrf, visit, repeatIndex);
		Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
		Long ecrfId = ecrf == null ? null : ecrf.getId();
		Long visitId = visit != null ? visit.getId() : null;
		// slow?:
		// filterSections = WebUtil.getEcrfFilterSections(null, ecrfId, WebUtil.getEcrfProgress(ecrfId, listEntryId, true)); // getCachedEcrfProgress(ecrf, probandListEntry));
		// hidden unsaved values of other sections were saved too: the progress of all sections is loaded
		filterSections = getEcrfFilterSections(listEntryId, ecrfId, visitId, repeatIndex, !ecrfFieldValueBean.isIncludeDrafts());
		// a new index of a series section may have been saved: select its entry of the new list
		keepFilterSectionSelection(selectedSection, selectedIndex);
		loadNewEcrfStatus();
		signature = loadSignature();
		addMessages();
		return UPDATE_OUTCOME;
	}

	public void updateEcrfStatus() {
		if (checkUnsavedValues()) {
			actionPostProcess(updateEcrfStatusAction());
		}
	}

	public String updateEcrfStatusAction() {
		Long ecrfStatusTypeId = WebUtil.getLongParamValue(GetParamNames.ECRF_STATUS_TYPE_ID);
		try {
			if (getEcrfStatusTypePasswordRequired(WebUtil.getEcrfStatusType(ecrfStatusTypeId))) {
				WebUtil.testPassword(password);
			}
			Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
			Long ecrfId = ecrf == null ? null : ecrf.getId();
			Long visitId = visit != null ? visit.getId() : null;
			ecrfStatus = WebUtil.getServiceLocator().getTrialService()
					.setEcrfStatusEntry(WebUtil.getAuthentication(),
							listEntryId, ecrfId, visitId, repeatIndex, ecrfFieldValueBean.getEcrfStatusEntryId(), ecrfStatus == null ? 0l : ecrfStatus.getVersion(),
							ecrfStatusTypeId, null);
			ecrfVisitModel.updateRowCount(); // a new entry is a new row of the list
			initSpecificSets();
			clearFromCache(probandListEntry, ecrf, visit, repeatIndex);
			statusTypes = loadEcrfStatusTypes();
			ecrfFieldValueBean.setEcrfStatus(ecrfStatus);
			ecrf = ecrfStatus.getEcrf();
			ecrfFieldValueBean.setEcrf(ecrf);
			visit = ecrfStatus.getVisit();
			ecrfFieldValueBean.setVisit(visit);
			ecrfFieldValueBean.setRepeatIndex(repeatIndex);
			probandListEntry = ecrfStatus.getListEntry();
			listEntryId = probandListEntry == null ? null : probandListEntry.getId();
			ecrfId = ecrf == null ? null : ecrf.getId();
			visitId = visit != null ? visit.getId() : null;
			filterSections = getEcrfFilterSections(listEntryId, ecrfId, visitId, repeatIndex, false);
			ecrfFieldValueBean.setProbandListEntry(probandListEntry);
			ecrfFieldValueBean.getPaginator().setToFirstPage();
			ecrfFieldValueBean.getPaginator().updatePSF();
			ecrfFieldValueBean.load();
			signature = loadSignature();
			addMessages();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			return UPDATE_OUTCOME;
		} catch (ServiceException e) {
			ecrfFieldValueBean.setInputModelErrorMsgs(e.getData());
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} catch (AuthorisationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} finally {
			password = null;
		}
		return ERROR_OUTCOME;
	}

	/**
	 * @return true if the input validation can be run again without a status change (the states for review and input validation)
	 */
	public boolean isEcrfValidatable() {
		return ecrfStatus != null && (ecrfStatus.getStatus().isReview() || ecrfStatus.getStatus().isValidated());
	}

	public void validateEcrf() {
		if (checkUnsavedValues()) {
			actionPostProcess(validateEcrfAction());
		}
	}

	public String validateEcrfAction() {
		try {
			Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
			Long ecrfId = ecrf == null ? null : ecrf.getId();
			Long visitId = visit != null ? visit.getId() : null;
			ecrfStatus = WebUtil.getServiceLocator().getTrialService()
					.validateEcrf(WebUtil.getAuthentication(), listEntryId, ecrfId, visitId, repeatIndex, ecrfFieldValueBean.getEcrfStatusEntryId());
			initSpecificSets();
			clearFromCache(probandListEntry, ecrf, visit, repeatIndex);
			ecrfFieldValueBean.setEcrfStatus(ecrfStatus);
			// the issues of the fields changed: their colours, unlocked inputs and the issue counts of the sections
			filterSections = getEcrfFilterSections(listEntryId, ecrfId, visitId, repeatIndex, false);
			ecrfFieldValueBean.load();
			signature = loadSignature();
			addMessages();
			addValidationResultMessage();
			return UPDATE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	/**
	 * the result of running the input validation again, in the language of the user: the stored validation response is written in the
	 * notification language. A run that could not be executed keeps the stored response, as it holds the error of the script.
	 */
	private void addValidationResultMessage() {
		if (ecrfStatus.getValidationStatus() == null) {
			return;
		}
		if (ECRFValidationStatus.FAILED.equals(ecrfStatus.getValidationStatus().getValidationStatus())) {
			if (!CommonUtil.isEmptyString(ecrfStatus.getValidationResponseMsg())) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, ecrfStatus.getValidationResponseMsg());
			}
			return;
		}
		long unresolved = 0l;
		if (filterEcrfProgress != null) {
			Iterator<ECRFFieldStatusQueueCountVO> it = filterEcrfProgress.getEcrfFieldStatusQueueCounts().iterator();
			while (it.hasNext()) {
				ECRFFieldStatusQueueCountVO queueCount = it.next();
				if (ECRFFieldStatusQueue.VALIDATION.equals(queueCount.getQueue())) {
					unresolved += queueCount.getUnresolved();
				}
			}
		}
		if (unresolved > 0l) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_INFO, MessageCodes.ECRF_VALIDATION_UNRESOLVED_ISSUES, unresolved);
		} else {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_INFO, MessageCodes.ECRF_VALIDATION_NO_UNRESOLVED_ISSUES);
		}
	}

	private void loadNewEcrfStatus() {
		// saving or clearing a new form created it
		Long ecrfStatusEntryId = ecrfFieldValueBean.getEcrfStatusEntryId();
		if (ecrfStatus != null || (ecrfStatusEntryId != null && ecrfStatusEntryId.longValue() == 0l)) {
			return; // a form added by someone else meanwhile is not taken over, its values are not those shown
		}
		ECRFStatusEntryVO newEcrfStatus = WebUtil.getEcrfStatusEntry(probandListEntry == null ? null : probandListEntry.getId(), ecrf == null ? null : ecrf.getId(),
				visit != null ? visit.getId() : null, repeatIndex);
		if (newEcrfStatus == null || (ecrfStatusEntryId != null && !ecrfStatusEntryId.equals(newEcrfStatus.getId()))) {
			return;
		}
		ecrfStatus = newEcrfStatus;
		statusTypes = loadEcrfStatusTypes();
		ecrfFieldValueBean.setEcrfStatus(ecrfStatus);
		ecrfVisitModel.updateRowCount(); // a new entry is a new row of the list
		ecrf = ecrfStatus.getEcrf();
		ecrfFieldValueBean.setEcrf(ecrf);
		visit = ecrfStatus.getVisit();
		ecrfFieldValueBean.setVisit(visit);
		ecrfFieldValueBean.setRepeatIndex(repeatIndex);
		probandListEntry = ecrfStatus.getListEntry();
		ecrfFieldValueBean.setProbandListEntry(probandListEntry);
	}

	private static Long selectionIndex(ECRFSectionProgressVO sectionProgress) {
		if (sectionProgress instanceof EcrfSectionProgressItemValue) {
			return ((EcrfSectionProgressItemValue) sectionProgress).getSelectionIndex();
		}
		return null;
	}

	private void keepFilterSectionSelection(String section, Long selectionIndex) {
		if (filterSections == null) {
			return;
		}
		Iterator<SelectItem> it = filterSections.iterator();
		while (it.hasNext()) {
			Object value = it.next().getValue();
			if (value instanceof EcrfSectionProgressItemValue) {
				EcrfSectionProgressItemValue item = (EcrfSectionProgressItemValue) value;
				boolean sameSection = section == null ? item.getSection() == null : section.equals(item.getSection());
				if (sameSection && (selectionIndex == null ? item.getSelectionIndex() == null : selectionIndex.equals(item.getSelectionIndex()))) {
					ecrfFieldValueBean.setFilterSectionProgress(item);
					return;
				}
			}
		}
	}

	// after a clear, the selected index may be gone: select the highest remaining index of the section
	// not above the selected one (or the section's empty entry), and reload the values if it changed.
	private void reselectFilterSection(String section, Long selectionIndex) {
		if (filterSections == null || CommonUtil.isEmptyString(section)) {
			return;
		}
		EcrfSectionProgressItemValue sectionItem = null;
		EcrfSectionProgressItemValue match = null;
		Iterator<SelectItem> it = filterSections.iterator();
		while (it.hasNext()) {
			Object value = it.next().getValue();
			if (value instanceof EcrfSectionProgressItemValue) {
				EcrfSectionProgressItemValue item = (EcrfSectionProgressItemValue) value;
				if (!section.equals(item.getSection())) {
					continue;
				}
				if (sectionItem == null) {
					sectionItem = item;
				}
				Long itemIndex = item.getSelectionIndex();
				if (selectionIndex == null) {
					if (itemIndex == null) {
						match = item;
					}
				} else if (itemIndex != null && itemIndex <= selectionIndex && (match == null || itemIndex > match.getSelectionIndex())) {
					match = item;
				}
			}
		}
		if (match == null) {
			match = sectionItem;
		}
		if (match != null) {
			ecrfFieldValueBean.setFilterSectionProgress(match);
			Long matchIndex = match.getSelectionIndex();
			if (selectionIndex == null ? matchIndex != null : !selectionIndex.equals(matchIndex)) {
				ecrfFieldValueBean.handleFilterSectionChange();
			}
		}
	}

	public String updateSectionAction(EcrfFieldSection section) {
		String selectedSection = ecrfFieldValueBean.getFilterSection();
		Long selectedIndex = selectionIndex(ecrfFieldValueBean.getFilterSectionProgress());
		ecrfFieldValueBean.updateSection(section);
		initSpecificSets();
		password = null;
		clearFromCache(probandListEntry, ecrf, visit, repeatIndex);
		Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
		Long ecrfId = ecrf == null ? null : ecrf.getId();
		Long visitId = visit != null ? visit.getId() : null;
		filterSections = getEcrfFilterSections(listEntryId, ecrfId, visitId, repeatIndex, true);
		keepFilterSectionSelection(selectedSection, selectedIndex);
		loadNewEcrfStatus();
		signature = loadSignature();
		addMessages();
		return UPDATE_OUTCOME;
	}

	public void verifySignature() {
		try {
			signature = WebUtil.getServiceLocator().getTrialService()
					.verifyEcrfSignature(WebUtil.getAuthentication(), probandListEntry == null ? null : probandListEntry.getId(), ecrf == null ? null : ecrf.getId(),
							visit != null ? visit.getId() : null, repeatIndex);
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
	}
}
