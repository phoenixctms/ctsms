package org.phoenixctms.ctsms.web.model.shared;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import jakarta.faces.application.FacesMessage;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.AuditTrailExcelVO;
import org.phoenixctms.ctsms.vo.ECRFFieldOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueInVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueJsonVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValuesOutVO;
import org.phoenixctms.ctsms.vo.ECRFOutVO;
import org.phoenixctms.ctsms.vo.ECRFPDFVO;
import org.phoenixctms.ctsms.vo.ECRFSectionProgressVO;
import org.phoenixctms.ctsms.vo.ECRFStatusEntryVO;
import org.phoenixctms.ctsms.vo.FileJsonVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.ProbandGroupOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueJsonVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;
import org.phoenixctms.ctsms.vo.VisitScheduleItemOutVO;
import org.phoenixctms.ctsms.web.conversion.EcrfSectionProgressItemValue;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.model.Paginator;
import org.phoenixctms.ctsms.web.model.shared.inputfield.EcrfFieldInputModel;
import org.phoenixctms.ctsms.web.model.shared.inputfield.EcrfFieldInputModelList;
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

public class EcrfFieldValueBean extends ManagedBeanBase {

	private static int MAX_INPUT_FIELDS_PER_ROW = 10;

	public static void copyEcrfFieldValueOutToIn(ECRFFieldValueInVO in, ECRFFieldValueOutVO out) {
		if (in != null && out != null) {
			ProbandListEntryOutVO listEntryVO = out.getListEntry();
			ECRFFieldOutVO ecrfFieldVO = out.getEcrfField();
			VisitOutVO visitVO = out.getVisit();
			Collection<InputFieldSelectionSetValueOutVO> ecrfFieldValueVOs = out.getSelectionValues();
			in.setBooleanValue(out.getBooleanValue());
			in.setDateValue(out.getDateValue());
			in.setTimeValue(out.getTimeValue());
			in.setFloatValue(out.getFloatValue());
			in.setUnitId(CommonUtil.getEnteredUnitId(ecrfFieldVO == null ? null : ecrfFieldVO.getField(), out.getUnit(), out.getTextValue(), out.getLongValue(),
					out.getFloatValue()));
			in.setId(out.getId());
			in.setIndex(out.getIndex());
			in.setReasonForChange(out.getId() == null || ecrfFieldVO == null || !ecrfFieldVO.getAuditTrail() ? null
					: Messages
							.getString(MessageCodes.ECRF_FIELD_VALUE_REASON_FOR_CHANGE_PRESET));
			in.setListEntryId(listEntryVO == null ? null : listEntryVO.getId());
			in.setVisitId(visitVO != null ? visitVO.getId() : null);
			in.setRepeatIndex(out.getRepeatIndex());
			in.setLongValue(out.getLongValue());
			ArrayList<Long> selectionValueIds = new ArrayList<Long>(ecrfFieldValueVOs.size());
			Iterator<InputFieldSelectionSetValueOutVO> ecrfFieldValueVOsIt = ecrfFieldValueVOs.iterator();
			while (ecrfFieldValueVOsIt.hasNext()) {
				selectionValueIds.add(ecrfFieldValueVOsIt.next().getId());
			}
			in.setSelectionValueIds(selectionValueIds);
			in.setEcrfFieldId(ecrfFieldVO == null ? null : ecrfFieldVO.getId());
			in.setTextValue(out.getTextValue());
			in.setTimestampValue(out.getTimestampValue());
			in.setInkValues(out.getInkValues());
			in.setFileValueId(out.getFileValue() != null ? out.getFileValue().getId() : null);
			in.setFileValue(null);
			in.setVersion(out.getVersion());
		}
	}

	public static void copyEcrfFieldValuesInToJson(ArrayList<ECRFFieldValueJsonVO> ecrfFieldValuesOut, ArrayList<ECRFFieldValueInVO> ecrfFieldValuesIn,
			HashMap<Long, ECRFFieldOutVO> ecrfFieldVOsMap, Long visitId, HashMap<Long, FileJsonVO> fileValueMap) {
		if (ecrfFieldValuesOut != null) {
			ecrfFieldValuesOut.clear();
			if (ecrfFieldValuesIn != null && ecrfFieldVOsMap != null) {
				ecrfFieldValuesOut.ensureCapacity(ecrfFieldValuesIn.size());
				Iterator<ECRFFieldValueInVO> it = ecrfFieldValuesIn.iterator();
				while (it.hasNext()) {
					ECRFFieldValueInVO in = it.next();
					if (ecrfFieldVOsMap.containsKey(in.getEcrfFieldId())) {
						ECRFFieldValueJsonVO out = new ECRFFieldValueJsonVO();
						CommonUtil.copyEcrfFieldValueInToJson(out, in, ecrfFieldVOsMap.get(in.getEcrfFieldId()), visitId);
						if (out.getFileValue() == null && in.getFileValueId() != null && fileValueMap != null) {
							out.setFileValue(fileValueMap.get(in.getFileValueId()));
						}
						ecrfFieldValuesOut.add(out);
					}
				}
			}
		}
	}

	public static void copyEcrfFieldValuesOutToIn(ArrayList<ECRFFieldValueInVO> ecrfFieldValuesIn, Collection<ECRFFieldValueOutVO> ecrfFieldValuesOut,
			boolean keepEcrfFieldValuesIn) {
		if (ecrfFieldValuesIn != null) {
			HashMap<Long, HashMap<Long, ECRFFieldValueInVO>> ecrfFieldValuesInMap = new HashMap<Long, HashMap<Long, ECRFFieldValueInVO>>(ecrfFieldValuesIn.size());
			if (keepEcrfFieldValuesIn) {
				Iterator<ECRFFieldValueInVO> it = ecrfFieldValuesIn.iterator();
				while (it.hasNext()) {
					ECRFFieldValueInVO in = it.next();
					HashMap<Long, ECRFFieldValueInVO> indexMap;
					if (ecrfFieldValuesInMap.containsKey(in.getEcrfFieldId())) {
						indexMap = ecrfFieldValuesInMap.get(in.getEcrfFieldId());
					} else {
						indexMap = new HashMap<Long, ECRFFieldValueInVO>();
						ecrfFieldValuesInMap.put(in.getEcrfFieldId(), indexMap);
					}
					indexMap.put(in.getIndex(), in);
				}
			}
			ecrfFieldValuesIn.clear();
			if (ecrfFieldValuesOut != null) {
				ecrfFieldValuesIn.ensureCapacity(ecrfFieldValuesOut.size());
				Iterator<ECRFFieldValueOutVO> it = ecrfFieldValuesOut.iterator();
				while (it.hasNext()) {
					ECRFFieldValueOutVO out = it.next();
					ECRFFieldValueInVO in;
					if (ecrfFieldValuesInMap.containsKey(out.getEcrfField().getId()) && ecrfFieldValuesInMap.get(out.getEcrfField().getId()).containsKey(out.getIndex())) {
						in = ecrfFieldValuesInMap.get(out.getEcrfField().getId()).get(out.getIndex());
					} else {
						in = new ECRFFieldValueInVO();
						copyEcrfFieldValueOutToIn(in, out);
					}
					ecrfFieldValuesIn.add(in);
				}
			}
		}
	}

	private ProbandListEntryOutVO probandListEntry;
	private ECRFOutVO ecrf;
	private VisitOutVO visit;
	private Long repeatIndex;
	private ECRFStatusEntryVO ecrfStatus;
	// the form the shown values belong to, sent with each change: 0 if it does not exist yet, null if not known (no check)
	private Long ecrfStatusEntryId;
	private Collection<VisitScheduleItemOutVO> visitScheduleItems;
	private Collection<ProbandGroupOutVO> probandGroups;
	private Collection<ProbandListEntryTagValueJsonVO> probandListEntryTagValues;
	//private Collection<InquiryValueJsonVO> inquiryValuesOut;
	private Paginator paginator;
	private ArrayList<ECRFFieldValueInVO> ecrfFieldValuesIn;
	private Collection<ECRFFieldValueOutVO> ecrfFieldValuesOut;
	private Collection<ECRFFieldValueJsonVO> jsEcrfFieldValuesOut;
	private HashMap<EcrfFieldSection, EcrfFieldInputModelList> inputModelsMap;
	private HashMap<EcrfFieldSection, Boolean> sectionCollapsedMap;
	private HashMap<EcrfFieldSection, Boolean> sectionCreatedMap;
	private HashMap<EcrfFieldSection, Boolean> sectionUnlockValueMap;
	private Collection<EcrfFieldSection> sections;
	private HashMap<EcrfFieldSection, List<Object[]>> paddedInputModelsMap;
	private String deltaErrorMessageId;
	private String filterSection;
	private String fieldQuery;
	private ECRFSectionProgressVO filterSectionProgress;
	private Long filterIndex;
	private boolean includeDrafts;
	private final InputValueDrafts<String, ECRFFieldValueInVO> drafts = new InputValueDrafts<String, ECRFFieldValueInVO>() {

		@Override
		protected String getKey(ECRFFieldValueInVO value) {
			return getDraftKey(value);
		}

		@Override
		protected boolean isEqual(ECRFFieldValueInVO value, ECRFFieldValueInVO savedValue) {
			return ECRFFieldValueInVO.equalsExcluding(value, savedValue, EQUALS_EXCLUDES, true, true)
					&& isSameTime(value.getDateValue(), savedValue.getDateValue())
					&& isSameTime(value.getTimestampValue(), savedValue.getTimestampValue())
					&& isSameTime(value.getTimeValue(), savedValue.getTimeValue());
		}
	};
	// the eCRF fields of the values loaded so far, by draft key: gives the section and the variable of a draft that is not shown
	private final HashMap<String, ECRFFieldOutVO> draftFields = new HashMap<String, ECRFFieldOutVO>();

	public EcrfFieldValueBean() {
		super();
		probandListEntry = null;
		ecrf = null;
		visit = null;
		repeatIndex = null;
		ecrfStatus = null;
		sections = new ArrayList<EcrfFieldSection>();
		inputModelsMap = new HashMap<EcrfFieldSection, EcrfFieldInputModelList>();
		sectionCollapsedMap = new HashMap<EcrfFieldSection, Boolean>();
		sectionCreatedMap = new HashMap<EcrfFieldSection, Boolean>();
		sectionUnlockValueMap = new HashMap<EcrfFieldSection, Boolean>();
		paddedInputModelsMap = new HashMap<EcrfFieldSection, List<Object[]>>();
		filterSection = null;
		fieldQuery = null;
		filterSectionProgress = null;
		filterIndex = null;
		deltaErrorMessageId = null;
		paginator = new Paginator(this) {

			@Override
			protected Long getCount(Long... ids) {
				if (ids[0] != null && ids[1] != null) {
					if (CommonUtil.isEmptyString(((EcrfFieldValueBean) bean).getFilterSection())) {
						try {
							return WebUtil.getServiceLocator().getTrialService().getEcrfFieldValueCount(
									WebUtil.getAuthentication(), ids[0], ids[1], ids[2], ids[3],
									((EcrfFieldValueBean) bean).getFieldQuery());
						} catch (AuthenticationException e) {
							WebUtil.publishException(e);
						} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
						}
					} else {
						try {
							return WebUtil.getServiceLocator().getTrialService()
									.getEcrfFieldValueCount(WebUtil.getAuthentication(), ids[0], ids[1], ids[2], ids[3], ((EcrfFieldValueBean) bean).getFilterSection(),
											((EcrfFieldValueBean) bean).getFilterIndex(), ((EcrfFieldValueBean) bean).getFieldQuery());
						} catch (AuthenticationException e) {
							WebUtil.publishException(e);
						} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
						}
					}
				}
				return null;
			}

			@Override
			protected int getDefaultFieldsPerRow() {
				return Settings.getInt(SettingCodes.ECRF_FIELD_VALUES_DEFAULT_FIELDS_PER_ROW, Bundle.SETTINGS,
						DefaultSettings.ECRF_FIELD_VALUES_DEFAULT_FIELDS_PER_ROW);
			}

			@Override
			protected int getDefaultPageSize() {
				return Settings.getInt(SettingCodes.ECRF_FIELD_VALUES_DEFAULT_PAGE_SIZE, Bundle.SETTINGS,
						DefaultSettings.ECRF_FIELD_VALUES_DEFAULT_PAGE_SIZE);
			}

			@Override
			protected String getFirstPageButtonLabel() {
				ECRFSectionProgressVO sectionProgress = ((EcrfFieldValueBean) bean).getFilterSectionProgress();
				if (sectionProgress != null && sectionProgress.getSeries()) {
					return MessageCodes.ECRF_FIELD_VALUES_FIRST_PAGE_INDEX_BUTTON_LABEL;
				}
				return MessageCodes.ECRF_FIELD_VALUES_FIRST_PAGE_BUTTON_LABEL;
			}

			@Override
			protected String getLoadLabel() {
				return MessageCodes.ECRF_FIELD_VALUES_LOAD_LABEL;
			}

			@Override
			protected int getMaxFieldsPerRow() {
				return MAX_INPUT_FIELDS_PER_ROW;
			}

			@Override
			protected String getPageButtonLabel() {
				ECRFSectionProgressVO sectionProgress = ((EcrfFieldValueBean) bean).getFilterSectionProgress();
				if (sectionProgress != null && sectionProgress.getSeries()) {
					return MessageCodes.ECRF_FIELD_VALUES_PAGE_INDEX_BUTTON_LABEL;
				}
				return MessageCodes.ECRF_FIELD_VALUES_PAGE_BUTTON_LABEL;
			}

			@Override
			protected String getPageButtonLabelSeriesIndex(int i, int pageSize) {
				Long filterIndex = ((EcrfFieldValueBean) bean).getFilterIndex();
				if (filterIndex != null) {
					return filterIndex.toString();
				}
				ECRFSectionProgressVO sectionProgress = ((EcrfFieldValueBean) bean).getFilterSectionProgress();
				if (sectionProgress != null && sectionProgress.getSeries() && sectionProgress.getFieldCount() > 0l) {
					long pageStart = i * pageSize + 1;
					long pageEnd = (i + 1) * pageSize;
					StringBuilder sb = new StringBuilder();
					Long lastIndex = null;
					long maxIndex = (sectionProgress.getIndex() != null ? sectionProgress.getIndex() : 0l);
					for (long j = pageStart; j <= pageEnd; j = j + 1l) {
						long index = (long) Math.floor((double) (j - 1l) / (double) sectionProgress.getFieldCount());
						if (index > maxIndex) {
							break;
						}
						if (lastIndex == null || !lastIndex.equals(index)) {
							if (sb.length() > 0) {
								sb.append(", ");
							}
							sb.append(Long.toString(index));
							lastIndex = index;
						}
					}
					return sb.toString();
				}
				return null;
			}

			@Override
			protected ArrayList<String> getPageSizeStrings() {
				return Settings.getStringList(SettingCodes.ECRF_FIELD_VALUES_PAGE_SIZES, Bundle.SETTINGS,
						DefaultSettings.ECRF_FIELD_VALUES_PAGE_SIZES);
			}

			@Override
			public boolean isPagesEnabled() {
				return this.psf.getRowCount() != null && this.psf.getRowCount() > 0l;
			}
		};
		this.change();
	}

	@Override
	public void appendRequestContextCallbackArgs(boolean operationSuccess) {
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
			if (ecrfFieldValuesIn != null && ecrfFieldValuesOut != null && ecrfFieldValuesOut.size() > 0
					&& jsEcrfFieldValuesOut != null && jsEcrfFieldValuesOut.size() > 0) {
				ProbandListEntryOutVO listEntry = null;
				VisitOutVO ecrfVisit = null;
				Collection<ProbandListEntryTagValueJsonVO> tagValues = null;
				Collection<VisitScheduleItemOutVO> visitSchedule = null;
				Collection<ProbandGroupOutVO> groups = null;
				//Collection<InquiryValueJsonVO> inquiryValues = null;
				ArrayList<ECRFFieldValueJsonVO> out = new ArrayList<ECRFFieldValueJsonVO>(jsEcrfFieldValuesOut.size());
				HashMap<Long, ECRFFieldOutVO> ecrfFieldVOsMap = new HashMap<Long, ECRFFieldOutVO>(ecrfFieldValuesOut.size());
				HashMap<Long, HashSet<Long>> visibleIndexMap = new HashMap<Long, HashSet<Long>>(ecrfFieldValuesOut.size());
				HashMap<Long, FileJsonVO> fileValueMap = new HashMap<Long, FileJsonVO>();
				Iterator<ECRFFieldValueOutVO> ecrfFieldIt = ecrfFieldValuesOut.iterator();
				while (ecrfFieldIt.hasNext()) {
					ECRFFieldValueOutVO ecrfFieldValueVO = ecrfFieldIt.next();
					if (ecrfFieldValueVO.getFileValue() != null) {
						fileValueMap.put(ecrfFieldValueVO.getFileValue().getId(), CommonUtil.fileOutVOToFileJsonVO(ecrfFieldValueVO.getFileValue()));
					}
					listEntry = ecrfFieldValueVO.getListEntry();
					ecrfVisit = ecrfFieldValueVO.getVisit();
					ECRFFieldOutVO ecrfFieldVO = ecrfFieldValueVO.getEcrfField();
					if (!CommonUtil.isEmptyString(ecrfFieldVO.getJsVariableName())) {
						ecrfFieldVOsMap.put(ecrfFieldVO.getId(), ecrfFieldVO);
						if (visibleIndexMap.containsKey(ecrfFieldVO.getId())) {
							visibleIndexMap.get(ecrfFieldVO.getId()).add(ecrfFieldValueVO.getIndex());
						} else {
							HashSet<Long> visibleIndexes = new HashSet<Long>();
							visibleIndexes.add(ecrfFieldValueVO.getIndex());
							visibleIndexMap.put(ecrfFieldVO.getId(), visibleIndexes);
						}
					}
				}
				copyEcrfFieldValuesInToJson(out, ecrfFieldValuesIn, ecrfFieldVOsMap, ecrfVisit != null ? ecrfVisit.getId() : null, fileValueMap);
				// the drafts of fields that are not shown replace their saved values, as while they were entered:
				Iterator<ECRFFieldValueJsonVO> jsFileValueIt = jsEcrfFieldValuesOut.iterator();
				while (jsFileValueIt.hasNext()) {
					FileJsonVO fileValue = jsFileValueIt.next().getFileValue();
					if (fileValue != null) {
						fileValueMap.put(fileValue.getId(), fileValue);
					}
				}
				HashMap<String, ECRFFieldValueJsonVO> hiddenDrafts = new HashMap<String, ECRFFieldValueJsonVO>();
				Iterator<ECRFFieldValueInVO> draftIt = drafts.getDrafts().iterator();
				while (draftIt.hasNext()) {
					ECRFFieldValueInVO draft = draftIt.next();
					String draftKey = getDraftKey(draft);
					ECRFFieldOutVO draftFieldVO = draftFields.get(draftKey);
					if (draftFieldVO != null && !CommonUtil.isEmptyString(draftFieldVO.getJsVariableName())
							&& !(visibleIndexMap.containsKey(draft.getEcrfFieldId()) && visibleIndexMap.get(draft.getEcrfFieldId()).contains(draft.getIndex()))) {
						ECRFFieldValueJsonVO jsDraft = new ECRFFieldValueJsonVO();
						CommonUtil.copyEcrfFieldValueInToJson(jsDraft, draft, draftFieldVO, ecrfVisit != null ? ecrfVisit.getId() : null);
						if (jsDraft.getFileValue() == null && draft.getFileValueId() != null) {
							jsDraft.setFileValue(fileValueMap.get(draft.getFileValueId()));
						}
						hiddenDrafts.put(draftKey, jsDraft);
					}
				}
				// add non visible values from jsEcrfFieldValuesOut:
				Iterator<ECRFFieldValueJsonVO> jsEcrfFieldValueIt = jsEcrfFieldValuesOut.iterator();
				while (jsEcrfFieldValueIt.hasNext()) {
					ECRFFieldValueJsonVO jsEcrfFieldValue = jsEcrfFieldValueIt.next();
					if (!visibleIndexMap.containsKey(jsEcrfFieldValue.getEcrfFieldId())
							|| !visibleIndexMap.get(jsEcrfFieldValue.getEcrfFieldId()).contains(jsEcrfFieldValue.getIndex())) {
						ECRFFieldValueJsonVO jsDraft = hiddenDrafts.remove(jsEcrfFieldValue.getEcrfFieldId() + ":" + jsEcrfFieldValue.getIndex());
						out.add(jsDraft != null ? jsDraft : jsEcrfFieldValue);
					}
				}
				out.addAll(hiddenDrafts.values()); // of a new series index
				if (listEntry != null) {
					if (probandListEntry != null) {
						if (listEntry.getId() != probandListEntry.getId()) {
							tagValues = loadProbandListEntryTagValues(listEntry);
							visitSchedule = loadVisitScheduleItems(listEntry, ecrfVisit);
							groups = loadProbandGroups(listEntry);
							//inquiryValues = loadInquiryValues(listEntry);
						} else {
							tagValues = probandListEntryTagValues;
							visitSchedule = visitScheduleItems;
							groups = probandGroups;
							//inquiryValues = inquiryValuesOut;
						}
					} else {
						tagValues = loadProbandListEntryTagValues(null);
						visitSchedule = loadVisitScheduleItems(null, null);
						groups = loadProbandGroups(null);
						//inquiryValues = loadInquiryValues(null);
					}
				}
				if (!CommonUtil.isEmptyString(deltaErrorMessageId)) {
					requestContext.ajax().addCallbackParam(JSValues.AJAX_FIELD_DELTA_ERROR_MESSAGE_ID.toString(), deltaErrorMessageId);
				}
				requestContext.ajax().addCallbackParam(JSValues.AJAX_INPUT_FIELD_VARIABLE_VALUES_BASE64.toString(),
						JsUtil.encodeBase64(JsUtil.inputFieldVariableValueToJson(out), false));
				requestContext.ajax().addCallbackParam(JSValues.AJAX_INPUT_FIELD_PROBAND_LIST_ENTRY_TAG_VALUES_BASE64.toString(),
						JsUtil.encodeBase64(JsUtil.inputFieldVariableValueToJson(tagValues), false));
				requestContext.ajax().addCallbackParam(JSValues.AJAX_INPUT_FIELD_PROBAND_LIST_ENTRY_BASE64.toString(),
						JsUtil.encodeBase64(JsUtil.voToJson(listEntry), false));
				requestContext.ajax().addCallbackParam(JSValues.AJAX_INPUT_FIELD_VISIT_SCHEDULE_ITEMS_BASE64.toString(), JsUtil.encodeBase64(JsUtil.voToJson(visitSchedule), false));
				requestContext.ajax().addCallbackParam(JSValues.AJAX_INPUT_FIELD_PROBAND_GROUPS_BASE64.toString(), JsUtil.encodeBase64(JsUtil.voToJson(groups), false));
				//requestContext.ajax().addCallbackParam(JSValues.AJAX_INPUT_FIELD_INQUIRY_VALUES_BASE64.toString(),
				//		JsUtil.encodeBase64(JsUtil.inputFieldVariableValueToJson(inquiryValues), false));
				requestContext.ajax().addCallbackParam(JSValues.AJAX_INPUT_FIELD_ACTIVE_USER_BASE64.toString(),
						JsUtil.encodeBase64(JsUtil.voToJson(WebUtil.getUser()), false));
			}
			WebUtil.appendRestApiJwtCallbackParam(requestContext, true);
		}
	}

	private static String getDraftKey(ECRFFieldValueInVO value) {
		return value.getEcrfFieldId() + ":" + value.getIndex();
	}

	/**
	 * @return keys of the shown values a page save leaves out (new series sections without input)
	 */
	private HashSet<String> getNotSaveableDraftKeys() {
		HashSet<String> saveableKeys = new HashSet<String>();
		Iterator<ECRFFieldValueInVO> it = getEcrfFieldInValues(true).iterator();
		while (it.hasNext()) {
			saveableKeys.add(getDraftKey(it.next()));
		}
		HashSet<String> result = new HashSet<String>();
		it = ecrfFieldValuesIn.iterator();
		while (it.hasNext()) {
			String key = getDraftKey(it.next());
			if (!saveableKeys.contains(key)) {
				result.add(key);
			}
		}
		return result;
	}

	public int getHiddenDraftCount() {
		return drafts.getHiddenDraftCount(ecrfFieldValuesIn);
	}

	/**
	 * @return the number of shown values that differ from their saved value (the fields marked unsaved).
	 *         The inputs send their values on change, so these are the values as entered.
	 */
	public int getShownUnsavedCount() {
		int result = 0;
		Iterator<ECRFFieldValueInVO> it = ecrfFieldValuesIn.iterator();
		while (it.hasNext()) {
			if (drafts.isUnsaved(it.next())) {
				result++;
			}
		}
		return result;
	}

	/**
	 * @return the number of hidden drafts in a section (of an index of a series section), or of the whole form if no section is given.
	 *         Unlike {@link #getHiddenDraftCount()}, this includes the drafts of a new series index, which a page save leaves out.
	 */
	public int getSectionHiddenDraftCount(ECRFSectionProgressVO sectionProgress) {
		String section = sectionProgress != null ? sectionProgress.getSection() : null;
		Long index = sectionProgress instanceof EcrfSectionProgressItemValue ? ((EcrfSectionProgressItemValue) sectionProgress).getSelectionIndex() : null;
		HashSet<String> shownKeys = new HashSet<String>();
		Iterator<ECRFFieldValueInVO> it = ecrfFieldValuesIn.iterator();
		while (it.hasNext()) {
			shownKeys.add(getDraftKey(it.next()));
		}
		int result = 0;
		it = drafts.getDrafts().iterator();
		while (it.hasNext()) {
			ECRFFieldValueInVO draft = it.next();
			if (!shownKeys.contains(getDraftKey(draft)) && (CommonUtil.isEmptyString(section) || isSectionDraft(draft, section, index))) {
				result++;
			}
		}
		return result;
	}

	private boolean isSectionDraft(ECRFFieldValueInVO draft, String section, Long index) {
		ECRFFieldOutVO ecrfField = draftFields.get(getDraftKey(draft));
		return ecrfField != null && section.equals(ecrfField.getSection()) && (index == null || index.equals(draft.getIndex()));
	}

	private void clearDrafts() {
		drafts.clear();
		draftFields.clear();
	}

	/**
	 * Forget the drafts of a section (of an index of a series section) whose values were cleared.
	 * With the last index, those of a new index after it are forgotten too: the cleared index is the new one now.
	 */
	private void removeSectionDrafts(String section, Long index) {
		ArrayList<ECRFFieldValueInVO> sectionDrafts = new ArrayList<ECRFFieldValueInVO>();
		Iterator<ECRFFieldValueInVO> it = drafts.getDrafts().iterator();
		while (it.hasNext()) {
			ECRFFieldValueInVO draft = it.next();
			if (isSectionDraft(draft, section, index)
					|| (CommonUtil.ECRF_FIELD_VALUES_CLEAR_LAST_INDEX_ONLY && index != null && draft.getIndex() != null && draft.getIndex() > index
							&& isSectionDraft(draft, section, null))) {
				sectionDrafts.add(draft);
			}
		}
		drafts.remove(sectionDrafts);
	}

	public boolean isIncludeDrafts() {
		return includeDrafts;
	}

	public void setIncludeDrafts(boolean includeDrafts) {
		this.includeDrafts = includeDrafts;
	}

	@Override
	protected String changeAction(Long id) {
		clearDrafts();
		ecrfFieldValuesOut = null;
		jsEcrfFieldValuesOut = null;
		this.ecrf = WebUtil.getEcrf(id);
		initPages(true);
		initIn(true, false);
		initSets();
		return CHANGE_OUTCOME;
	}

	private ArrayList<ECRFFieldValueInVO> clearFromEcrfFieldValuesIn(EcrfFieldSection sectionToRemove) {
		ArrayList<ECRFFieldValueInVO> result = new ArrayList<ECRFFieldValueInVO>(ecrfFieldValuesIn.size());
		if (sectionToRemove != null) {
			Set<ECRFFieldValueInVO> sectionIn = inputModelsMap.get(sectionToRemove).getEcrfFieldValues();
			HashSet<Long> sectionEcrfIds = new HashSet<Long>(sectionIn.size());
			Iterator<ECRFFieldValueInVO> sectionInIt = sectionIn.iterator();
			while (sectionInIt.hasNext()) {
				sectionEcrfIds.add(sectionInIt.next().getEcrfFieldId());
			}
			Iterator<ECRFFieldValueInVO> ecrfFieldValuesInIt = ecrfFieldValuesIn.iterator();
			while (ecrfFieldValuesInIt.hasNext()) {
				ECRFFieldValueInVO in = ecrfFieldValuesInIt.next();
				if (sectionEcrfIds.contains(in.getEcrfFieldId())) {
					if (in.getIndex() == null) {
						if (sectionToRemove.getSeriesIndex() != null) {
							result.add(in);
						}
					} else if (!in.getIndex().equals(sectionToRemove.getSeriesIndex())) {
						result.add(in);
					}
				} else {
					result.add(in);
				}
			}
		} else {
			result.addAll(ecrfFieldValuesIn);
		}
		return result;
	}

	private void clearInputModelErrorMsgs() {
		Iterator<EcrfFieldInputModelList> modelListIt = inputModelsMap.values().iterator();
		while (modelListIt.hasNext()) {
			Iterator<EcrfFieldInputModel> modelIt = modelListIt.next().iterator();
			while (modelIt.hasNext()) {
				modelIt.next().setErrorMessage(null);
			}
		}
	}

	private void clearInputModelModifiedAnnotations() {
		Iterator<EcrfFieldInputModelList> modelListIt = inputModelsMap.values().iterator();
		while (modelListIt.hasNext()) {
			Iterator<EcrfFieldInputModel> modelIt = modelListIt.next().iterator();
			while (modelIt.hasNext()) {
				modelIt.next().setModifiedAnnotation(null);
			}
		}
	}

	@Override
	public String deleteAction() {
		return clearAction(false);
	}

	public final void deleteSection() {
		actionPostProcess(clearAction(true));
	}

	private String clearAction(boolean wholeSection) {
		try {
			Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
			Long ecrfId = ecrf == null ? null : ecrf.getId();
			Long visitId = visit != null ? visit.getId() : null;
			Long clearedIndex = wholeSection ? null : filterIndex;
			if (CommonUtil.isEmptyString(filterSection)) {
				WebUtil.getServiceLocator().getTrialService().clearEcrfFieldValues(WebUtil.getAuthentication(), listEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId);
			} else if (!wholeSection && filterIndex != null) {
				WebUtil.getServiceLocator().getTrialService().clearEcrfFieldValues(WebUtil.getAuthentication(), listEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId, filterSection,
						filterIndex);
			} else {
				WebUtil.getServiceLocator().getTrialService().clearEcrfFieldValues(WebUtil.getAuthentication(), listEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId, filterSection);
			}
			if (ecrfStatusEntryId != null && ecrfStatusEntryId.longValue() == 0l) {
				ecrfStatusEntryId = null; // the clear created the form
			}
			if (!CommonUtil.isEmptyString(filterSection) && filterIndex != null) {
				// the cleared index is gone: load the previous one (the section's empty index 0 after clearing it all),
				// the status entry bean then selects the matching menu item without loading again
				filterIndex = wholeSection ? 0l : Math.max(0l, filterIndex - 1l);
			}
			portionEcrfFieldValues(null);
			if (CommonUtil.isEmptyString(filterSection)) {
				clearDrafts();
			} else {
				// drafts of the other sections stay
				removeSectionDrafts(filterSection, clearedIndex);
			}
			initPages(true);
			// the cleared values are gone, the drafts of the index shown now stay:
			ecrfFieldValuesIn.clear();
			initIn(true, true);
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

	public StreamedContent getAuditTrailExcelStreamedContent() throws Exception {
		try {
			Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
			Long ecrfId = ecrf == null ? null : ecrf.getId();
			Long visitId = visit != null ? visit.getId() : null;
			AuditTrailExcelVO auditTrailExcel = WebUtil.getServiceLocator().getTrialService().exportAuditTrail(WebUtil.getAuthentication(), null, listEntryId, ecrfId, visitId, repeatIndex);
			return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(auditTrailExcel.getDocumentDatas())).contentType(auditTrailExcel.getContentType().getMimeType()).name(auditTrailExcel.getFileName()).build();
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
			throw e;
		} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
			throw e;
		}
	}

	public ECRFOutVO getEcrf() {
		return ecrf;
	}

	private Set<ECRFFieldValueInVO> getEcrfFieldInValues(boolean excludeNewSeries) {
		HashSet<ECRFFieldValueInVO> in;
		if (excludeNewSeries) {
			in = new HashSet<ECRFFieldValueInVO>(ecrfFieldValuesIn.size());
			Iterator<EcrfFieldSection> sectionsIt = sections.iterator();
			while (sectionsIt.hasNext()) {
				EcrfFieldSection ecrfFieldSection = sectionsIt.next();
				if (!ecrfFieldSection.isSeries()) {
					in.addAll(inputModelsMap.get(ecrfFieldSection).getEcrfFieldValues());
				} else if (sectionCreatedMap.get(ecrfFieldSection) || isSectionUnsaved(ecrfFieldSection)) {
					// a new index of a series section is left out, unless something was entered
					in.addAll(inputModelsMap.get(ecrfFieldSection).getEcrfFieldValues());
				}
			}
		} else {
			in = new HashSet<ECRFFieldValueInVO>(ecrfFieldValuesIn);
		}
		return in;
	}

	/**
	 * @return the shown values of the fields unlocked by their issues, and of the new index of a series section unlocked by its issues if something was entered
	 */
	private Set<ECRFFieldValueInVO> getUnlockedEcrfFieldInValues() {
		HashSet<ECRFFieldValueInVO> in = new HashSet<ECRFFieldValueInVO>();
		Iterator<EcrfFieldSection> sectionsIt = sections.iterator();
		while (sectionsIt.hasNext()) {
			EcrfFieldSection ecrfFieldSection = sectionsIt.next();
			boolean sectionUnlocked = Boolean.TRUE.equals(sectionUnlockValueMap.get(ecrfFieldSection))
					&& (!ecrfFieldSection.isSeries() || sectionCreatedMap.get(ecrfFieldSection) || isSectionUnsaved(ecrfFieldSection));
			Iterator<EcrfFieldInputModel> modelIt = inputModelsMap.get(ecrfFieldSection).iterator();
			while (modelIt.hasNext()) {
				EcrfFieldInputModel model = modelIt.next();
				if (sectionUnlocked || model.isUnlockValue()) {
					in.add(model.getEcrfFieldValue());
				}
			}
		}
		return in;
	}

	/**
	 * @return true if a shown value of the section differs from the value as loaded
	 */
	private boolean isSectionUnsaved(EcrfFieldSection section) {
		Iterator<ECRFFieldValueInVO> it = inputModelsMap.get(section).getEcrfFieldValues().iterator();
		while (it.hasNext()) {
			if (drafts.isUnsaved(it.next())) {
				return true;
			}
		}
		return false;
	}

	private Set<ECRFFieldValueInVO> getEcrfFieldInValues(EcrfFieldSection section) {
		return inputModelsMap.get(section).getEcrfFieldValues();
	}

	public StreamedContent getDoneEcrfPdfStreamedContent(boolean section) throws Exception {
		try {
			Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
			Long ecrfId = ecrf == null ? null : ecrf.getId();
			Long visitId = visit != null ? visit.getId() : null;
			ECRFPDFVO ecrfPdf;
			if (!section || CommonUtil.isEmptyString(filterSection)) {
				ecrfPdf = WebUtil.getServiceLocator().getTrialService().renderEcrfs(WebUtil.getAuthentication(), null, listEntryId, ecrfId, visitId, repeatIndex, null, null, true, null, null,
						null, false);
			} else {
				ecrfPdf = WebUtil.getServiceLocator().getTrialService().renderEcrf(WebUtil.getAuthentication(), listEntryId, ecrfId, visitId, repeatIndex, filterSection, false);
			}
			return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(ecrfPdf.getDocumentDatas())).contentType(ecrfPdf.getContentType().getMimeType()).name(ecrfPdf.getFileName()).build();
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
			throw e;
		} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
			throw e;
		}
	}

	public StreamedContent getEcrfPdfStreamedContent(boolean blank, boolean section) throws Exception {
		try {
			Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
			Long ecrfId = ecrf == null ? null : ecrf.getId();
			Long visitId = visit != null ? visit.getId() : null;
			ECRFPDFVO ecrfPdf;
			if (!section || CommonUtil.isEmptyString(filterSection)) {
				ecrfPdf = WebUtil.getServiceLocator().getTrialService().renderEcrfs(WebUtil.getAuthentication(), null, listEntryId, ecrfId, visitId, repeatIndex, null, null, null, null, null,
						null, blank);
			} else {
				ecrfPdf = WebUtil.getServiceLocator().getTrialService().renderEcrf(WebUtil.getAuthentication(), listEntryId, ecrfId, visitId, repeatIndex, filterSection, blank);
			}
			return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(ecrfPdf.getDocumentDatas())).contentType(ecrfPdf.getContentType().getMimeType()).name(ecrfPdf.getFileName()).build();
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
			throw e;
		} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
			throw e;
		}
	}

	public ECRFStatusEntryVO getEcrfStatus() {
		return ecrfStatus;
	}

	public boolean getEditable(boolean unlockValue) {
		return ecrfFieldValuesIn.size() > 0 && isEntryEditable(unlockValue);
	}

	/**
	 * @return true if hidden drafts can be saved, also when no field is shown (Find fields without hits)
	 */
	public boolean isDraftsSaveable() {
		return isEntryEditable(false) && getHiddenDraftCount() > 0;
	}

	/**
	 * @return true if the form's values are locked (e.g. a review status), but shown fields are unlocked by their issues:
	 *         the page can be saved, the server refuses changes of the locked fields
	 */
	public boolean isUnlockedFieldsSaveable() {
		if (ecrfFieldValuesIn.size() == 0 || !isEntryEditable(true)) {
			return false;
		}
		if (sectionUnlockValueMap.containsValue(Boolean.TRUE)) {
			return true;
		}
		Iterator<EcrfFieldInputModelList> modelListIt = inputModelsMap.values().iterator();
		while (modelListIt.hasNext()) {
			Iterator<EcrfFieldInputModel> modelIt = modelListIt.next().iterator();
			while (modelIt.hasNext()) {
				if (modelIt.next().isUnlockValue()) {
					return true;
				}
			}
		}
		return false;
	}

	private boolean isEntryEditable(boolean unlockValue) {
		if (probandListEntry == null || ecrf == null) {
			return false;
		} else if (WebUtil.isTrialLocked(probandListEntry)) {
			return false;
		} else if (WebUtil.isProbandLocked(probandListEntry)) {
			return false;
		} else if (ecrf.getDisabled()) {
			return false;
		} else if (!probandListEntry.getTrial().getEcrfValueInputEnabled()) {
			return false;
		} else if (probandListEntry.getLastStatus() != null && !probandListEntry.getLastStatus().getStatus().getEcrfValueInputEnabled()) {
			return false;
		} else if (ecrfStatus != null && ecrfStatus.getStatus().getValueLockdown()) {
			return unlockValue;
		}
		return true;
	}

	public Long getFilterIndex() {
		return filterIndex;
	}

	public String getFilterSection() {
		return filterSection;
	}

	public ECRFSectionProgressVO getFilterSectionProgress() {
		return filterSectionProgress;
	}

	public HashMap<EcrfFieldSection, List<Object[]>> getInputModelsMap() {
		return paddedInputModelsMap;
	}

	@Override
	public String getModifiedAnnotation() {
		if (ecrfFieldValuesOut != null && ecrfFieldValuesOut.size() > 0) {
			Long version = null;
			UserOutVO modifiedUser = null;
			Date modifiedTimestamp = null;
			Iterator<ECRFFieldValueOutVO> it = ecrfFieldValuesOut.iterator();
			while (it.hasNext()) {
				ECRFFieldValueOutVO ecrfFieldValueVO = it.next();
				Date ecrfFieldValueModifiedTimestamp = ecrfFieldValueVO.getModifiedTimestamp();
				if (modifiedTimestamp == null || (ecrfFieldValueModifiedTimestamp != null && modifiedTimestamp.compareTo(ecrfFieldValueModifiedTimestamp) < 0)) {
					modifiedUser = ecrfFieldValueVO.getModifiedUser();
					modifiedTimestamp = ecrfFieldValueModifiedTimestamp;
				}
				if (version == null) {
					version = ecrfFieldValueVO.getVersion();
				} else {
					version = Math.max(version.longValue(), ecrfFieldValueVO.getVersion());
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

	public Paginator getPaginator() {
		return paginator;
	}

	public ProbandListEntryOutVO getProbandListEntry() {
		return probandListEntry;
	}

	public HashMap<EcrfFieldSection, Boolean> getSectionCollapsedMap() {
		return sectionCollapsedMap;
	}

	public HashMap<EcrfFieldSection, Boolean> getSectionCreatedMap() {
		return sectionCreatedMap;
	}

	public Collection<EcrfFieldSection> getSections() {
		return sections;
	}

	public HashMap<EcrfFieldSection, Boolean> getSectionUnlockValueMap() {
		return sectionUnlockValueMap;
	}

	public void handleFieldsPerRowChange() {
		updateInputModelsMap();
		updateInputModelModifiedAnnotations();
		appendRequestContextCallbackArgs(true);
	}

	/**
	 * Another section of the form is selected: the unsaved values of the section left are kept as drafts.
	 */
	public void handleFilterSectionChange() {
		initPages(true);
		if (probandListEntry == null || ecrf == null || loadEcrfFieldValues(true, true)) {
			initIn(true, true);
		} else {
			// nothing is shown for the section that failed to load, not the fields of the section left; their unsaved values are kept as drafts:
			drafts.capture(ecrfFieldValuesIn, getNotSaveableDraftKeys());
			drafts.setSavedValues(null);
			ecrfFieldValuesIn.clear();
			ecrfFieldValuesOut = new ArrayList<ECRFFieldValueOutVO>();
			jsEcrfFieldValuesOut = new ArrayList<ECRFFieldValueJsonVO>();
		}
		updateInputModelsMap();
		updateInputModelModifiedAnnotations();
		appendRequestContextCallbackArgs(true);
	}

	public void handleFieldQueryChange() {
		initPages(true);
		reloadEcrfFieldValuesKeepingIn();
		updateInputModelsMap();
		updateInputModelModifiedAnnotations();
		appendRequestContextCallbackArgs(true);
	}

	public void handleFirstPage() {
		paginator.setToFirstPage();
		handlePageChange();
	}

	public void handleLastPage() {
		paginator.setToLastPage();
		handlePageChange();
	}

	public void handleNextPage() {
		paginator.setToNextPage();
		handlePageChange();
	}

	public void handlePageChange() {
		initPages(false);
		reloadEcrfFieldValuesKeepingIn();
		updateInputModelsMap();
		updateInputModelModifiedAnnotations();
		appendRequestContextCallbackArgs(true);
	}

	public void handlePageSizeChange() {
		initPages(false);
		reloadEcrfFieldValuesKeepingIn();
		updateInputModelsMap();
		updateInputModelModifiedAnnotations();
		appendRequestContextCallbackArgs(true);
	}

	public void handlePrevPage() {
		paginator.setToPrevPage();
		handlePageChange();
	}

	protected void initIn(boolean loadAllJsValues, boolean keepEcrfFieldValuesIn) {
		if (ecrfFieldValuesIn == null) {
			ecrfFieldValuesIn = new ArrayList<ECRFFieldValueInVO>();
		}
		if (probandListEntry == null || ecrf == null) {
			ecrfFieldValuesIn.clear();
			clearDrafts();
			drafts.setSavedValues(null);
			if (ecrfFieldValuesOut != null) {
				ecrfFieldValuesOut.clear();
			}
			if (jsEcrfFieldValuesOut != null) {
				jsEcrfFieldValuesOut.clear();
			}
		} else {
			if (keepEcrfFieldValuesIn) {
				drafts.capture(ecrfFieldValuesIn, getNotSaveableDraftKeys());
			}
			if (ecrfFieldValuesOut == null || jsEcrfFieldValuesOut == null) {
				loadEcrfFieldValues(loadAllJsValues, false);
			}
			copyEcrfFieldValuesOutToIn(ecrfFieldValuesIn, ecrfFieldValuesOut, false);
			ArrayList<ECRFFieldValueInVO> savedValues = new ArrayList<ECRFFieldValueInVO>();
			copyEcrfFieldValuesOutToIn(savedValues, ecrfFieldValuesOut, false);
			drafts.setSavedValues(savedValues);
			if (keepEcrfFieldValuesIn) {
				drafts.restore(ecrfFieldValuesIn);
			} else {
				drafts.remove(ecrfFieldValuesIn);
			}
		}
	}

	private boolean loadEcrfFieldValues(boolean loadAllJsValues, boolean reportErrors) {
		try {
			if (CommonUtil.isEmptyString(filterSection)) {
				portionEcrfFieldValues(WebUtil.getServiceLocator().getTrialService()
						.getEcrfFieldValues(WebUtil.getAuthentication(), probandListEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, true,
								loadAllJsValues && ecrf.getEnableBrowserFieldCalculation(), fieldQuery, paginator.getPsf()));
			} else {
				portionEcrfFieldValues(WebUtil.getServiceLocator().getTrialService()
						.getEcrfFieldValues(WebUtil.getAuthentication(), probandListEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, filterSection,
								filterIndex, true,
								loadAllJsValues && ecrf.getEnableBrowserFieldCalculation(), fieldQuery, paginator.getPsf()));
			}
			return true;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			if (reportErrors) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			}
		} catch (AuthenticationException e) {
			if (reportErrors) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			}
			WebUtil.publishException(e);
		}
		return false;
	}

	private void reloadEcrfFieldValuesKeepingIn() {
		// a failed load leaves ecrfFieldValuesOut untouched, so the displayed inputs including pending edits are kept:
		if (probandListEntry == null || ecrf == null || loadEcrfFieldValues(false, true)) {
			initIn(false, true);
		}
	}

	private void initPages(boolean resetSelectedPage) {
		paginator.initPages(resetSelectedPage,
				probandListEntry == null ? null : probandListEntry.getId(),
				ecrf == null ? null : ecrf.getId(),
				visit != null ? visit.getId() : null,
				repeatIndex);
	}

	private void initSets() {
		probandListEntryTagValues = loadProbandListEntryTagValues(probandListEntry);
		visitScheduleItems = loadVisitScheduleItems(probandListEntry, visit);
		probandGroups = loadProbandGroups(probandListEntry);
		//inquiryValuesOut = loadInquiryValues(probandListEntry);
		updateInputModelsMap();
		updateInputModelModifiedAnnotations();
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	@Override
	public boolean isCreated() {
		if (ecrfFieldValuesOut != null && ecrfFieldValuesOut.size() > 0) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public boolean isEditable() {
		return getEditable(false);
	}

	public boolean isReasonForChangeRequired() {
		return ecrfStatus == null ? false : ecrfStatus.getStatus().getAuditTrail() && ecrfStatus.getStatus().getReasonForChangeRequired();
	}

	public boolean isFilterSeriesSection() {
		return !CommonUtil.isEmptyString(filterSection) && filterIndex != null;
	}

	public boolean isFilterSeriesSectionClearable() {
		return isFilterSeriesSection() && isEditable();
	}

	public boolean isFilterSectionClearable() {
		if (CommonUtil.isEmptyString(filterSection) || !isEditable()) {
			return false;
		}
		if (filterIndex == null || !CommonUtil.ECRF_FIELD_VALUES_CLEAR_LAST_INDEX_ONLY) {
			return true;
		}
		return filterSectionProgress instanceof EcrfSectionProgressItemValue
				&& filterIndex.equals(((EcrfSectionProgressItemValue) filterSectionProgress).getMaxIndex());
	}

	@Override
	public boolean isRemovable() {
		return false;
	}

	@Override
	public String loadAction() {
		clearDrafts();
		ecrfFieldValuesOut = null;
		jsEcrfFieldValuesOut = null;
		try {
			PSFVO psf = paginator.getPsfCopy(true);
			Long listEntryId = probandListEntry == null ? null : probandListEntry.getId();
			Long ecrfId = ecrf == null ? null : ecrf.getId();
			Long visitId = visit != null ? visit.getId() : null;
			if (CommonUtil.isEmptyString(filterSection)) {
				portionEcrfFieldValues(WebUtil.getServiceLocator().getTrialService()
						.getEcrfFieldValues(WebUtil.getAuthentication(), listEntryId, ecrfId, visitId, repeatIndex, true, true, fieldQuery, psf));
			} else {
				portionEcrfFieldValues(WebUtil.getServiceLocator().getTrialService()
						.getEcrfFieldValues(WebUtil.getAuthentication(), listEntryId, ecrfId, visitId, repeatIndex, filterSection, filterIndex, true, true,
								fieldQuery, psf));
			}
			paginator.initPages(psf, false);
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

	private Collection<ProbandGroupOutVO> loadProbandGroups(ProbandListEntryOutVO listEntry) {
		if (listEntry != null) {
			try {
				return WebUtil
						.getServiceLocator()
						.getTrialService().getProbandGroupList(WebUtil.getAuthentication(), listEntry.getTrial().getId(), null);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return null;
	}

	private Collection<ProbandListEntryTagValueJsonVO> loadProbandListEntryTagValues(ProbandListEntryOutVO listEntry) {
		if (listEntry != null) {
			try {
				return WebUtil
						.getServiceLocator()
						.getTrialService()
						.getProbandListEntryTagJsonValues(WebUtil.getAuthentication(), listEntry.getId(), true, null);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return null;
	}
	//	private Collection<InquiryValueJsonVO> loadInquiryValues(ProbandListEntryOutVO listEntry) {
	//		if (listEntry != null) {
	//			try {
	//				return WebUtil.getServiceLocator().getProbandService().getInquiryJsonValues(WebUtil.getAuthentication(), listEntry.getTrial().getId(),
	//						listEntry.getProband().getId(), true, null);
	//			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
	//			} catch (AuthenticationException e) {
	//				WebUtil.publishException(e);
	//			}
	//		}
	//		return null;
	//	}

	private Collection<VisitScheduleItemOutVO> loadVisitScheduleItems(ProbandListEntryOutVO listEntry, VisitOutVO ecrfVisit) {
		if (listEntry != null) { // && listEntry.getGroup() != null) {
			try {
				return WebUtil
						.getServiceLocator()
						.getTrialService()
						.getVisitScheduleItemList(WebUtil.getAuthentication(), listEntry.getTrial().getId(), listEntry.getGroup() != null ? listEntry.getGroup().getId() : null,
								ecrfVisit != null ? ecrfVisit.getId() : null, listEntry.getProband().getId(), //narrow ecrf visit?
								true, null);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return null;
	}

	private void portionEcrfFieldValues(ECRFFieldValuesOutVO ecrfFieldValues) {
		if (ecrfFieldValues != null) {
			ecrfFieldValuesOut = ecrfFieldValues.getPageValues();
			jsEcrfFieldValuesOut = ecrfFieldValues.getJsValues();
			if (ecrfFieldValues.getEcrfStatusEntryId() != null) {
				ecrfStatusEntryId = ecrfFieldValues.getEcrfStatusEntryId(); // saved
			}
			if (ecrfFieldValuesOut != null) {
				Iterator<ECRFFieldValueOutVO> it = ecrfFieldValuesOut.iterator();
				while (it.hasNext()) {
					ECRFFieldValueOutVO out = it.next();
					draftFields.put(out.getEcrfField().getId() + ":" + out.getIndex(), out.getEcrfField());
				}
			}
		} else {
			ecrfFieldValuesOut = null;
			jsEcrfFieldValuesOut = null;
		}
	}

	@Override
	public String resetAction() {
		// the shown values are reset, the drafts of the other sections and pages stay
		ecrfFieldValuesOut = null;
		jsEcrfFieldValuesOut = null;
		initIn(true, false);
		initSets();
		// a locked form (review status) resets only the fields unlocked by their issues, the others keep their saved values
		boolean editable = isEditable();
		Iterator<Entry<EcrfFieldSection, EcrfFieldInputModelList>> sectionIt = inputModelsMap.entrySet().iterator();
		while (sectionIt.hasNext()) {
			Entry<EcrfFieldSection, EcrfFieldInputModelList> section = sectionIt.next();
			boolean sectionUnlocked = editable || Boolean.TRUE.equals(sectionUnlockValueMap.get(section.getKey()));
			Iterator<EcrfFieldInputModel> modelIt = section.getValue().iterator();
			while (modelIt.hasNext()) {
				EcrfFieldInputModel model = modelIt.next();
				if (sectionUnlocked || model.isUnlockValue()) {
					model.applyPresets();
				}
			}
		}
		return RESET_OUTCOME;
	}

	public void setDeltaErrorMessageId(String deltaErrorMessageId) {
		this.deltaErrorMessageId = deltaErrorMessageId;
	}

	public void setEcrf(ECRFOutVO ecrf) {
		this.ecrf = ecrf;
	}

	public VisitOutVO getVisit() {
		return visit;
	}

	public void setVisit(VisitOutVO visit) {
		this.visit = visit;
	}

	public Long getRepeatIndex() {
		return repeatIndex;
	}

	public void setRepeatIndex(Long repeatIndex) {
		this.repeatIndex = repeatIndex;
	}

	public void setEcrfStatus(ECRFStatusEntryVO ecrfStatus) {
		this.ecrfStatus = ecrfStatus;
		ecrfStatusEntryId = ecrfStatus != null ? ecrfStatus.getId() : 0l;
	}

	public Long getEcrfStatusEntryId() {
		return ecrfStatusEntryId;
	}

	public void setEcrfStatusEntryId(Long ecrfStatusEntryId) {
		this.ecrfStatusEntryId = ecrfStatusEntryId;
	}

	public void setFilterIndex(Long filterIndex) {
		this.filterIndex = filterIndex;
	}

	public String getFieldQuery() {
		return fieldQuery;
	}

	public void setFieldQuery(String fieldQuery) {
		this.fieldQuery = fieldQuery;
	}

	public void setFilterSection(String filterSection) {
		this.filterSection = filterSection;
	}

	public void setFilterSectionProgress(ECRFSectionProgressVO filterSectionProgress) {
		this.filterSectionProgress = filterSectionProgress;
		this.filterSection = (filterSectionProgress != null ? filterSectionProgress.getSection() : null);
		if (filterSectionProgress instanceof EcrfSectionProgressItemValue) {
			this.filterIndex = ((EcrfSectionProgressItemValue) filterSectionProgress).getSelectionIndex();
		} else {
			this.filterIndex = null;
		}
	}

	public void setInputModelErrorMsgs(Object data) {
		HashMap<Long, HashMap<Long, String>> errorMessagesMap;
		try {
			errorMessagesMap = (HashMap<Long, HashMap<Long, String>>) data;
		} catch (ClassCastException e) {
			errorMessagesMap = null;
		}
		if (errorMessagesMap != null && errorMessagesMap.size() > 0) {
			Iterator<EcrfFieldInputModelList> modelListIt = inputModelsMap.values().iterator();
			while (modelListIt.hasNext()) {
				Iterator<EcrfFieldInputModel> modelIt = modelListIt.next().iterator();
				while (modelIt.hasNext()) {
					EcrfFieldInputModel inputModel = modelIt.next();
					HashMap<Long, String> indexErrorMessagesMap = errorMessagesMap.get(inputModel.getEcrfFieldId());
					if (indexErrorMessagesMap != null && indexErrorMessagesMap.containsKey(inputModel.getSeriesIndex())) {
						inputModel.setErrorMessage(indexErrorMessagesMap.get(inputModel.getSeriesIndex()));
					} else {
						inputModel.setErrorMessage(null);
					}
				}
			}
		} else {
			clearInputModelErrorMsgs();
		}
	}

	public void setProbandListEntry(ProbandListEntryOutVO probandListEntry) {
		this.probandListEntry = probandListEntry;
	}

	@Override
	public String updateAction() {
		try {
			// a locked form (review status) saves only the fields unlocked by their issues: the others, e.g. calculated values, would refuse the whole save
			Set<ECRFFieldValueInVO> inValues = isEditable() ? getEcrfFieldInValues(true) : getUnlockedEcrfFieldInValues();
			boolean withDrafts = includeDrafts;
			ArrayList<ECRFFieldValueInVO> hiddenDrafts = withDrafts ? drafts.getHiddenDrafts(ecrfFieldValuesIn) : null;
			if (withDrafts) {
				inValues.addAll(hiddenDrafts);
			}
			if (inValues.size() > 0) {
				PSFVO psf = paginator.getPsfCopy(true);
				if (CommonUtil.isEmptyString(filterSection)) {
					portionEcrfFieldValues(WebUtil.getServiceLocator().getTrialService()
							.setEcrfFieldValues(WebUtil.getAuthentication(), inValues, ecrfStatusEntryId, true, false, fieldQuery, psf));
				} else {
					portionEcrfFieldValues(WebUtil.getServiceLocator().getTrialService()
							.setEcrfFieldValues(WebUtil.getAuthentication(), inValues, ecrfStatusEntryId, filterSection, filterIndex, true, false, fieldQuery, psf));
				}
				paginator.initPages(psf, false);
				if (withDrafts) {
					// drafts that were not saved stay:
					drafts.remove(hiddenDrafts);
				}
				initIn(false, false);
				initSets();
				addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
				return UPDATE_OUTCOME;
			} else {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_ERROR, MessageCodes.NO_ECRF_FIELD_VALUES_TO_SAVE);
			}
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

	private void updateInputModelModifiedAnnotations() {
		if (ecrfFieldValuesOut != null && ecrfFieldValuesOut.size() > 0) {
			HashMap<Long, HashMap<Long, ECRFFieldValueOutVO>> ecrfFieldValuesOutMap = new HashMap<Long, HashMap<Long, ECRFFieldValueOutVO>>();
			Iterator<ECRFFieldValueOutVO> ecrfFieldValuesOutIt = ecrfFieldValuesOut.iterator();
			while (ecrfFieldValuesOutIt.hasNext()) {
				ECRFFieldValueOutVO out = ecrfFieldValuesOutIt.next();
				if (ecrfFieldValuesOutMap.containsKey(out.getEcrfField().getId())) {
					ecrfFieldValuesOutMap.get(out.getEcrfField().getId()).put(out.getIndex(), out);
				} else {
					HashMap<Long, ECRFFieldValueOutVO> indexEcrfFieldValuesOutMap = new HashMap<Long, ECRFFieldValueOutVO>();
					indexEcrfFieldValuesOutMap.put(out.getIndex(), out);
					ecrfFieldValuesOutMap.put(out.getEcrfField().getId(), indexEcrfFieldValuesOutMap);
				}
			}
			Iterator<EcrfFieldInputModelList> modelListIt = inputModelsMap.values().iterator();
			while (modelListIt.hasNext()) {
				Iterator<EcrfFieldInputModel> modelIt = modelListIt.next().iterator();
				while (modelIt.hasNext()) {
					EcrfFieldInputModel inputModel = modelIt.next();
					HashMap<Long, ECRFFieldValueOutVO> indexEcrfFieldValuesOutMap = ecrfFieldValuesOutMap.get(inputModel.getEcrfFieldId());
					if (indexEcrfFieldValuesOutMap != null && indexEcrfFieldValuesOutMap.containsKey(inputModel.getSeriesIndex())) {
						inputModel.setModifiedAnnotation(indexEcrfFieldValuesOutMap.get(inputModel.getSeriesIndex()));
					} else {
						inputModel.setModifiedAnnotation(null);
					}
				}
			}
		} else {
			clearInputModelModifiedAnnotations();
		}
	}

	protected void updateInputModelsMap() {
		HashMap<Long, ECRFFieldOutVO> ecrfFieldVOsMap;
		HashMap<Long, HashMap<Long, ECRFFieldValueOutVO>> ecrfFieldValuesOutMap;
		if (ecrfFieldValuesOut != null) {
			ecrfFieldVOsMap = new HashMap<Long, ECRFFieldOutVO>(ecrfFieldValuesOut.size());
			ecrfFieldValuesOutMap = new HashMap<Long, HashMap<Long, ECRFFieldValueOutVO>>(ecrfFieldValuesOut.size());
			Iterator<ECRFFieldValueOutVO> it = ecrfFieldValuesOut.iterator();
			while (it.hasNext()) {
				ECRFFieldValueOutVO out = it.next();
				ECRFFieldOutVO ecrfFieldVO = out.getEcrfField();
				ecrfFieldVOsMap.put(ecrfFieldVO.getId(), ecrfFieldVO);
				HashMap<Long, ECRFFieldValueOutVO> indexMap;
				if (ecrfFieldValuesOutMap.containsKey(ecrfFieldVO.getId())) {
					indexMap = ecrfFieldValuesOutMap.get(ecrfFieldVO.getId());
				} else {
					indexMap = new HashMap<Long, ECRFFieldValueOutVO>();
					ecrfFieldValuesOutMap.put(ecrfFieldVO.getId(), indexMap);
				}
				indexMap.put(out.getIndex(), out);
			}
		} else {
			ecrfFieldVOsMap = new HashMap<Long, ECRFFieldOutVO>();
			ecrfFieldValuesOutMap = new HashMap<Long, HashMap<Long, ECRFFieldValueOutVO>>();
		}
		sections.clear();
		int sectionRowIndex = 0;
		HashMap<String, HashMap<Long, ArrayList<ECRFFieldValueInVO>>> ecrfFieldValuesMap = new HashMap<String, HashMap<Long, ArrayList<ECRFFieldValueInVO>>>();
		Iterator<ECRFFieldValueInVO> ecrfFieldValueIt = ecrfFieldValuesIn.iterator();
		while (ecrfFieldValueIt.hasNext()) {
			ECRFFieldValueInVO ecrfFieldValue = ecrfFieldValueIt.next();
			ECRFFieldOutVO ecrfFieldVO = ecrfFieldVOsMap.get(ecrfFieldValue.getEcrfFieldId());
			if (ecrfFieldVO != null) {
				String section = ecrfFieldVO.getSection();
				ArrayList<ECRFFieldValueInVO> ecrfFieldValues;
				HashMap<Long, ArrayList<ECRFFieldValueInVO>> indexEcrfFieldValuesMap;
				if (ecrfFieldValuesMap.containsKey(section)) {
					indexEcrfFieldValuesMap = ecrfFieldValuesMap.get(section);
				} else {
					indexEcrfFieldValuesMap = new HashMap<Long, ArrayList<ECRFFieldValueInVO>>();
					ecrfFieldValuesMap.put(section, indexEcrfFieldValuesMap);
				}
				if (indexEcrfFieldValuesMap.containsKey(ecrfFieldValue.getIndex())) {
					ecrfFieldValues = indexEcrfFieldValuesMap.get(ecrfFieldValue.getIndex());
				} else {
					ecrfFieldValues = new ArrayList<ECRFFieldValueInVO>();
					indexEcrfFieldValuesMap.put(ecrfFieldValue.getIndex(), ecrfFieldValues);
					EcrfFieldSection ecrfFieldSection = new EcrfFieldSection(section, ecrfFieldValue.getIndex(), sectionRowIndex);
					ecrfFieldSection.setSectionLocalized(ecrfFieldVO.getSectionLocalized());
					sections.add(ecrfFieldSection);
					sectionRowIndex++;
				}
				ecrfFieldValues.add(ecrfFieldValue);
			}
		}
		inputModelsMap.clear();
		paddedInputModelsMap.clear();
		sectionCollapsedMap.clear();
		sectionCreatedMap.clear();
		sectionUnlockValueMap.clear();
		Iterator<Entry<String, HashMap<Long, ArrayList<ECRFFieldValueInVO>>>> indexSectionIt = ecrfFieldValuesMap.entrySet().iterator();
		while (indexSectionIt.hasNext()) {
			Entry<String, HashMap<Long, ArrayList<ECRFFieldValueInVO>>> indexSection = indexSectionIt.next();
			String section = indexSection.getKey();
			Iterator<Entry<Long, ArrayList<ECRFFieldValueInVO>>> indexValueIt = indexSection.getValue().entrySet().iterator();
			while (indexValueIt.hasNext()) {
				Entry<Long, ArrayList<ECRFFieldValueInVO>> indexValue = indexValueIt.next();
				Long index = indexValue.getKey();
				EcrfFieldInputModelList inputModelList = new EcrfFieldInputModelList(indexValue.getValue());
				EcrfFieldSection ecrfFieldSection = new EcrfFieldSection(section, index);
				inputModelsMap.put(ecrfFieldSection, inputModelList);
				sectionRowIndex++;
				Iterator<EcrfFieldInputModel> modelsIt = inputModelList.iterator();
				boolean collapsed = true;
				boolean created = true;
				boolean unlockValue = false;
				while (modelsIt.hasNext()) {
					EcrfFieldInputModel model = modelsIt.next();
					model.setDrafts(drafts);
					model.setEcrfFieldValueBean(this);
					model.setLastFieldStatus(ecrfFieldValuesOutMap.get(model.getEcrfFieldValue().getEcrfFieldId()).get(index));
					collapsed = collapsed && model.isCollapsed();
					created = created && model.isCreated();
					if (!created) {
						unlockValue = unlockValue || model.isUnlockValue();
					}
				}
				sectionCollapsedMap.put(ecrfFieldSection, collapsed);
				sectionCreatedMap.put(ecrfFieldSection, created);
				sectionUnlockValueMap.put(ecrfFieldSection, unlockValue);
				paddedInputModelsMap.put(ecrfFieldSection,
						inputModelList.createPaddedList(paginator.getFieldsPerRow(), MAX_INPUT_FIELDS_PER_ROW,
								Settings.getInt(SettingCodes.ECRF_FIELD_INPUTS_GRID_COLUMNS_THRESHOLD_WIDTH, Bundle.SETTINGS,
										DefaultSettings.ECRF_FIELD_INPUTS_GRID_COLUMNS_THRESHOLD_WIDTH)));
			}
		}
	}

	public final void updateSection(EcrfFieldSection section) {
		actionPostProcess(updateSectionAction(section));
	}

	private void refreshFilterSectionProgress(Collection<ECRFSectionProgressVO> sectionProgresses) {
		// the section's summary row comes first, followed by one row per series index:
		Iterator<ECRFSectionProgressVO> it = sectionProgresses.iterator();
		if (!it.hasNext()) {
			return;
		}
		ECRFSectionProgressVO summary = it.next();
		if (filterIndex == null) {
			filterSectionProgress.copy(summary);
			return;
		}
		while (it.hasNext()) {
			ECRFSectionProgressVO indexProgress = it.next();
			if (filterIndex.equals(indexProgress.getIndex())) {
				filterSectionProgress.copy(indexProgress);
				break;
			}
		}
		if (filterSectionProgress instanceof EcrfSectionProgressItemValue) {
			((EcrfSectionProgressItemValue) filterSectionProgress).setMaxIndex(summary.getIndex());
		}
	}

	public String updateSectionAction(EcrfFieldSection section) {
		try {
			PSFVO psf = paginator.getPsfCopy(true);
			if (CommonUtil.isEmptyString(filterSection)) {
				portionEcrfFieldValues(WebUtil.getServiceLocator().getTrialService()
						.setEcrfFieldValues(WebUtil.getAuthentication(), getEcrfFieldInValues(section), ecrfStatusEntryId, true, false, fieldQuery, psf));
			} else {
				portionEcrfFieldValues(WebUtil.getServiceLocator().getTrialService()
						.setEcrfFieldValues(WebUtil.getAuthentication(), getEcrfFieldInValues(section), ecrfStatusEntryId, filterSection, filterIndex, true, false, fieldQuery, psf));
				if (filterSectionProgress != null && filterSectionProgress.getSeries()) {
					try {
						refreshFilterSectionProgress(WebUtil.getServiceLocator().getTrialService()
								.getEcrfProgress(WebUtil.getAuthentication(), probandListEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, filterSection)
								.getSections());
					} catch (Exception e) {
					}
				}
			}
			paginator.initPages(psf, false);
			drafts.remove(getEcrfFieldInValues(section));
			ecrfFieldValuesIn = clearFromEcrfFieldValuesIn(section);
			initIn(false, true);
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
}
