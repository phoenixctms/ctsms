package org.phoenixctms.ctsms.web.model.shared.search;

import java.lang.reflect.InvocationTargetException;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.model.SelectItem;
import jakarta.servlet.http.HttpServletRequest;

import org.phoenixctms.ctsms.compare.VOPositionComparator;
import org.phoenixctms.ctsms.enumeration.CriterionValueType;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.util.AssociationPath;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CommonUtil.EllipsisPlacement;
import org.phoenixctms.ctsms.util.CriterionTextSyntaxError;
import org.phoenixctms.ctsms.vo.CriteriaInVO;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriteriaOutVO;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.phoenixctms.ctsms.vo.CriterionOutVO;
import org.phoenixctms.ctsms.vo.CriterionPropertyVO;
import org.phoenixctms.ctsms.vo.CriterionRestrictionVO;
import org.phoenixctms.ctsms.vo.CriterionTieVO;
import org.phoenixctms.ctsms.vo.DBModuleVO;
import org.phoenixctms.ctsms.vo.IntermediateSetDetailVO;
import org.phoenixctms.ctsms.vo.IntermediateSetSummaryVO;
import org.phoenixctms.ctsms.web.component.datatable.DataTable;
import org.phoenixctms.ctsms.web.conversion.IDVOConverter;
import org.phoenixctms.ctsms.web.model.IDVO;
import org.phoenixctms.ctsms.web.model.PickerBeanBase;
import org.phoenixctms.ctsms.web.model.SessionScopeBean;
import org.phoenixctms.ctsms.web.model.shared.search.querytext.QueryTextAgent;
import org.phoenixctms.ctsms.web.model.shared.search.querytext.QueryTextAnswer;
import org.phoenixctms.ctsms.web.model.shared.search.querytext.QueryTextRun;
import org.phoenixctms.ctsms.web.model.shared.search.querytext.QueryTextStep;
import org.phoenixctms.ctsms.web.model.shared.search.querytext.QueryTextTools;
import org.phoenixctms.ctsms.web.model.shared.search.querytext.QueryTextValues;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.phoenixctms.ctsms.web.bundle.Labels;
import org.primefaces.PrimeFaces;

public abstract class SearchBeanBase extends PickerBeanBase {

	private static void copyCriteriaOutToIn(CriteriaInVO criteriaIn, ArrayList<CriterionInVO> criterionsIn, CriteriaOutVO out) {
		if (criteriaIn != null && criterionsIn != null && out != null) {
			Collection<CriterionOutVO> criterionVOs = out.getCriterions();
			criteriaIn.setCategory(out.getCategory());
			criteriaIn.setId(out.getId());
			criteriaIn.setVersion(out.getVersion());
			criteriaIn.setLabel(out.getLabel());
			criteriaIn.setComment(out.getComment());
			criteriaIn.setModule(out.getModule());
			criteriaIn.setLoadByDefault(out.getLoadByDefault());
			criterionsIn.clear();
			criterionsIn.ensureCapacity(criterionVOs.size());
			Iterator<CriterionOutVO> it = criterionVOs.iterator();
			while (it.hasNext()) {
				CriterionInVO criterionIn = new CriterionInVO();
				copyCriterionOutToIn(criterionIn, it.next());
				criterionsIn.add(criterionIn);
			}
			Collections.sort(criterionsIn, new VOPositionComparator(false));
			normalizeCriterionPositions(criterionsIn);
		}
	}

	private static void copyCriterionOutToIn(CriterionInVO criterionIn, CriterionOutVO criterionOut) {
		if (criterionIn != null && criterionOut != null) {
			CriterionPropertyVO criterionPropertyVO = criterionOut.getProperty();
			CriterionRestrictionVO criterionRestrictionVO = criterionOut.getRestriction();
			CriterionTieVO criterionTieVO = criterionOut.getTie();
			CriteriaOutVO criteriaVO = criterionOut.getCriteria();
			criterionIn.setBooleanValue(criterionOut.getBooleanValue());
			criterionIn.setDateValue(criterionOut.getDateValue());
			criterionIn.setTimeValue(criterionOut.getTimeValue());
			criterionIn.setFloatValue(criterionOut.getFloatValue());
			criterionIn.setLongValue(criterionOut.getLongValue());
			criterionIn.setPosition(criterionOut.getPosition());
			criterionIn.setPropertyId(criterionPropertyVO == null ? null : criterionPropertyVO.getId());
			criterionIn.setRestrictionId(criterionRestrictionVO == null ? null : criterionRestrictionVO.getId());
			criterionIn.setStringValue(criterionOut.getStringValue());
			criterionIn.setTieId(criterionTieVO == null ? null : criterionTieVO.getId());
			criterionIn.setTimestampValue(criterionOut.getTimestampValue());
		}
	}

	private static Integer getIndexAttribute() {
		try {
			return CommonUtil.safeLongToInt(Long.parseLong((String) UIComponent.getCurrentComponent(FacesContext.getCurrentInstance()).getAttributes().get("index")));
		} catch (Exception e) {
		}
		return null;
	}

	private static void initCriteriaDefaultValues(CriteriaInVO criteriaIn, ArrayList<CriterionInVO> criterionsIn, DBModule modulePreset, String labelPreset, String commentPreset) {
		if (criteriaIn != null && criterionsIn != null) {
			criteriaIn.setCategory(Messages.getString(MessageCodes.CRITERIA_CATEGORY_PRESET));
			criteriaIn.setId(null);
			criteriaIn.setVersion(null);
			criteriaIn.setLabel(labelPreset);
			criteriaIn.setComment(commentPreset);
			criteriaIn.setModule(modulePreset);
			criteriaIn.setLoadByDefault(false);
			criterionsIn.clear();
			CriterionInVO criterionIn = new CriterionInVO();
			initCriterionDefaultValues(criterionIn);
			criterionsIn.add(criterionIn);
			normalizeCriterionPositions(criterionsIn);
		}
	}

	private static void initCriterionDefaultValues(CriterionInVO criterionIn) {
		if (criterionIn != null) {
			criterionIn.setBooleanValue(false);
			criterionIn.setDateValue(null);
			criterionIn.setTimeValue(null);
			criterionIn.setFloatValue(null);
			criterionIn.setLongValue(null);
			criterionIn.setPosition(null);
			criterionIn.setPropertyId(null);
			criterionIn.setRestrictionId(null);
			criterionIn.setStringValue(null);
			criterionIn.setTieId(null);
			criterionIn.setTimestampValue(null);
		}
	}

	private static void normalizeCriterionPositions(ArrayList<CriterionInVO> criterionsIn) {
		updateCriterionPositions(criterionsIn, 0, criterionsIn.size() - 1);
	}

	private static void updateCriterionPositions(ArrayList<CriterionInVO> criterionsIn, int startPos, int endPos) {
		for (int i = startPos; i <= endPos; i++) {
			criterionsIn.get(i).setPosition(CommonUtil.LIST_INITIAL_POSITION + i);
		}
	}

	protected CriteriaInVO criteriaIn;
	protected ArrayList<CriterionInVO> criterionsIn;
	private CriteriaOutVO out;
	private ArrayList<SelectItem> categories;
	private CriteriaLazyModel criteriaModel;
	private ArrayList<SelectItem> ties;
	private ArrayList<SelectItem> properties;
	private ArrayList<SelectItem> booleans;
	private HashMap<Long, CriterionTieVO> tieVOsMap;
	private HashMap<Long, CriterionPropertyVO> propertyVOsMap;
	private HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictionVOsMap;
	private HashMap<Long, ArrayList<SelectItem>> restrictionsMap;
	private HashMap<Long, ArrayList<SelectItem>> selectionItemsMap;
	private HashMap<Long, ArrayList<String[]>> promptOptionMap;
	private HashMap<Long, Converter> converterMap;
	private CriteriaInstantVO instantCriteria;
	private boolean parsed;
	private HashMap<Long, CriterionInstantVO> instantCriterionsMap;
	private HashMap<String, Object> tabCountMap;
	private HashMap<String, String> tabTitleMap;
	private int selectionItemsNameClipMaxLength;
	private String[] criterionIndexes;
	private String deferredDeleteReason;
	private ArrayList<HashMap<String, Object>> intermediateSetStepRows;
	private ArrayList<HashMap<String, Object>> intermediateSetRows;
	private String intermediateSetTotal;
	private static final String QUERY_TEXT_FORMAT_EXPRESSION = "EXPRESSION";
	private static final String QUERY_TEXT_FORMAT_JSON = "JSON";
	// the query label is a short name; a longer title from a model is cut
	private static final int QUERY_TEXT_TITLE_MAX_LENGTH = 128;
	private static final String QUERY_TEXT_EDITOR_CLIENT_ID = "search_form:tabView:query_text";
	private static final String QUERY_TEXT_PANEL_CLIENT_ID = "search_form:tabView:query_text_panel";
	private static final String INTERMEDIATE_SETS_PANEL_CLIENT_ID = "search_form:tabView:intermediate_sets_panel";
	private static final String QUERY_TEXT_INQUIRY_PROPERTY = QueryTextTools.INQUIRY_PROPERTY;
	private static final String QUERY_TEXT_TAG_PROPERTY = QueryTextTools.PROBAND_LIST_ATTRIBUTE_PROPERTY;
	private static final String QUERY_TEXT_ECRF_FIELD_PROPERTY = QueryTextTools.ECRF_FIELD_PROPERTY;
	private String queryText;
	private String queryTextFormat;
	// holds the worker thread, so it is not serialized with the view
	private transient QueryTextRun queryTextRun;

	protected SearchBeanBase() {
		super();
		tabCountMap = new HashMap<String, Object>();
		tabTitleMap = new HashMap<String, String>();
		criteriaModel = new CriteriaLazyModel();
		selectionItemsNameClipMaxLength = Settings.getInt(SettingCodes.SELECTION_ITEMS_TEXT_CLIP_MAX_LENGTH, Bundle.SETTINGS, DefaultSettings.SELECTION_ITEMS_TEXT_CLIP_MAX_LENGTH);
		int maxCriterions = Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS);
		criterionIndexes = new String[maxCriterions];
		for (int i = 0; i < maxCriterions; i++) {
			criterionIndexes[i] = Integer.toString(i);
		}
		queryText = "";
		queryTextFormat = QUERY_TEXT_FORMAT_EXPRESSION;
	}

	@Override
	public String addAction() {
		CriteriaInVO backup = new CriteriaInVO(criteriaIn);
		criteriaIn.setId(null);
		criteriaIn.setVersion(null);
		try {
			out = WebUtil.getServiceLocator().getSearchService().addCriteria(WebUtil.getAuthentication(),
					criteriaIn, getNewCriterions()); // ok since position differs for each element...
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.ADD_OPERATION_SUCCESSFUL);
			return ADD_OUTCOME;
		} catch (ServiceException e) {
			criteriaIn.copy(backup);
			Messages.addCriterionMessages(e.getData(), FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			criteriaIn.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} catch (AuthorisationException | IllegalArgumentException e) {
			criteriaIn.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		}
		return ERROR_OUTCOME;
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_WINDOW_TITLE_BASE64.toString(), JsUtil.encodeBase64(getTitle(operationSuccess), false));
			requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
			requestContext.ajax().addCallbackParam(JSValues.AJAX_PICKER.toString(), isPicker());
			requestContext.ajax().addCallbackParam(JSValues.AJAX_ROOT_ENTITY_CREATED.toString(), out != null);
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_CRITERIA_JOB_TAB_TITLE_BASE64, JSValues.AJAX_CRITERIA_JOB_COUNT,
					MessageCodes.CRITERIA_JOBS_TAB_TITLE, MessageCodes.CRITERIA_JOBS_TAB_TITLE_WITH_COUNT,
					(out == null || isPicker()) ? null : WebUtil.getJobCount(getJobModule(), criteriaIn.getId()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_CRITERIA_JOURNAL_TAB_TITLE_BASE64, JSValues.AJAX_CRITERIA_JOURNAL_ENTRY_COUNT,
					MessageCodes.CRITERIA_JOURNAL_TAB_TITLE, MessageCodes.CRITERIA_JOURNAL_TAB_TITLE_WITH_COUNT,
					(out == null || isPicker()) ? null : WebUtil.getJournalCountSafe(JournalModule.CRITERIA_JOURNAL, criteriaIn.getId()));
		}
	}

	public abstract JobModule getJobModule();

	public void changeByRow() {
		Long criteriaId = WebUtil.getLongParamValue(GetParamNames.CRITERIA_ID);
		if (criteriaId != null) {
			load(criteriaId);
		} else {
			this.out = null;
			this.initIn();
			initSets();
			appendRequestContextCallbackArgs(true);
		}
	}

	public List<String> completeCategory(String query) {
		criteriaIn.setCategory(query);
		Collection<String> categories = null;
		try {
			categories = WebUtil.getServiceLocator().getSearchService().getCriteriaCategories(WebUtil.getAuthentication(), this.getDBModule(), query, null);
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		if (categories != null) {
			try {
				return ((List<String>) categories);
			} catch (ClassCastException e) {
			}
		}
		return new ArrayList<String>();
	}

	public List<String> completeTextValue(String query) {
		Integer index = getIndexAttribute();
		if (index != null) {
			CriterionInVO criterionVO = getCriterionIn(index);
			criterionVO.setStringValue(query);
			Collection completeMethodResult = getCompleteMethodResult(criterionVO, query);
			if (completeMethodResult != null) {
				try {
					return ((List<String>) completeMethodResult);
				} catch (ClassCastException e) {
				}
			}
		}
		return new ArrayList<String>();
	}

	public List<IDVO> completeVo(String query) {
		Integer index = getIndexAttribute();
		if (index != null) {
			CriterionInVO criterionVO = getCriterionIn(index);
			Collection completeMethodResult = getCompleteMethodResult(criterionVO, query);
			if (completeMethodResult != null) {
				try {
					IDVO.transformVoCollection(completeMethodResult);
					return (List<IDVO>) completeMethodResult;
				} catch (ClassCastException e) {
				}
			}
		}
		return new ArrayList<IDVO>();
	}

	@Override
	public String deleteAction() {
		return deleteAction(criteriaIn.getId());
	}

	@Override
	public String deleteAction(Long id) {
		try {
			out = WebUtil.getServiceLocator().getSearchService().deleteCriteria(WebUtil.getAuthentication(), id,
					Settings.getBoolean(SettingCodes.CRITERIA_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.CRITERIA_DEFERRED_DELETE),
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

	public void deleteCriterion(int criterionIndex) {
		if (testCriterionIndex(criterionIndex)) {
			criterionsIn.remove(criterionIndex);
			updateCriterionPositions(criterionIndex);
			updateInstantCriteria(true);
		}
	}

	public void dropCriterion() {
		Long indexSource = WebUtil.getLongParamValue(GetParamNames.SOURCE_INDEX);
		Long indexTarget = WebUtil.getLongParamValue(GetParamNames.TARGET_INDEX);
		if (indexSource != null && indexTarget != null) {
			int sourceIndex = CommonUtil.safeLongToInt(indexSource);
			int targetIndex = CommonUtil.safeLongToInt(indexTarget);
			if (testCriterionIndex(sourceIndex) && testCriterionIndex(targetIndex)) {
				if (sourceIndex > targetIndex) {
					for (int i = sourceIndex; i > targetIndex; i--) {
						moveDown(i);
					}
					updateCriterionPositions(targetIndex, sourceIndex);
					updateInstantCriteria(true);
				} else if (sourceIndex < targetIndex) {
					for (int i = sourceIndex; i < targetIndex; i++) {
						moveUp(i);
					}
					updateCriterionPositions(sourceIndex, targetIndex);
					updateInstantCriteria(true);
				}
			}
		}
	}

	public ArrayList<SelectItem> getBooleans() {
		return booleans;
	}

	public ArrayList<SelectItem> getCategories() {
		return categories;
	}

	public String getCompleteItemDetailHtml(Integer index, IDVO idvo) {
		Map<String, String> details = null;
		StringBuilder sb = new StringBuilder();
		try {
			details = ((IDVOConverter) getConverter().get(index)).getDetails(idvo);
		} catch (Exception e) {
		}
		if (details != null && details.size() > 0) {
			sb.append("<ul>");
			Iterator<Entry<String, String>> it = details.entrySet().iterator();
			while (it.hasNext()) {
				Entry<String, String> detail = it.next();
				sb.append("<li>");
				sb.append(CommonUtil.clipString(
						Messages.getMessage(detail.getKey(), WebUtil.escapeHtml(detail.getValue())),
						96, CommonUtil.DEFAULT_ELLIPSIS, EllipsisPlacement.TRAILING));
				sb.append("</li>");
			}
			sb.append("</ul>");
		}
		return sb.toString();
	}

	private Collection getCompleteMethodResult(CriterionInVO criterionVO, String query) {
		try {
			return (Collection) AssociationPath.invoke(getPropertyVO(criterionVO).getCompleteMethodName(), WebUtil.getServiceLocator().getToolsService(), true,
					WebUtil.getAuthentication(), query);
		} catch (InvocationTargetException e) {
			if (e.getCause() instanceof ServiceException) {
			} else if (e.getCause() instanceof AuthenticationException) {
				WebUtil.publishException((AuthenticationException) e.getCause());
			} else if (e.getCause() instanceof AuthorisationException) {
			} else if (e.getCause() instanceof IllegalArgumentException) {
			}
		} catch (Exception e) {
		}
		return null;
	}

	public List<Converter> getConverter() {
		return new CriterionConverterList(criterionsIn, propertyVOsMap, converterMap);
	}

	public List<String> getCourseName() {
		return new CriterionEntityNameList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.COURSE_DB);
	}

	protected abstract String getCriteriaCommentPreset();

	public CriteriaInVO getCriteriaIn() {
		return criteriaIn;
	}

	protected abstract String getCriteriaLabelPreset();

	public CriteriaLazyModel getCriteriaModel() {
		return criteriaModel;
	}

	private CriterionInVO getCriterionIn(int criterionIndex) {
		return (testCriterionIndex(criterionIndex) ? criterionsIn.get(criterionIndex) : null);
	}

	public String[] getCriterionIndexes() {
		return criterionIndexes;
	}

	public String getCriterionRowColorStyles() {
		return CriterionRowColorList.getStyles();
	}

	public List<String> getCriterionRowColor() {
		return new CriterionRowColorList(criterionsIn, instantCriteria, instantCriterionsMap, parsed);
	}

	public List<String> getCriterionRowSelectLabel() {
		return new CriterionRowSelectLabelList(criterionsIn, instantCriteria, instantCriterionsMap, parsed);
	}

	public ArrayList<CriterionInVO> getCriterionsIn() {
		return criterionsIn;
	}

	public String getCriterionsLabel() {
		Integer selectCount;
		if (parsed) {
			if (instantCriteria != null && (selectCount = instantCriteria.getSelectStatementCount()) != null) {
				return Messages.getMessage(MessageCodes.SEARCH_CRITERIONS_WITH_SET_OPS_LABEL, instantCriteria.getSetOperationExpression(), Integer.toString(selectCount));
			} else {
				return Messages.getMessage(MessageCodes.SEARCH_CRITERIONS_INVALID_LABEL);
			}
		} else {
			return Messages.getMessage(MessageCodes.SEARCH_CRITERIONS_UNCHECKED_LABEL);
		}
	}

	protected abstract DBModule getDBModule();

	public String getDeferredDeleteReason() {
		return deferredDeleteReason;
	}

	public List<String> getInputFieldName() {
		return new CriterionEntityNameList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.INPUT_FIELD_DB);
	}

	public List<String> getInventoryName() {
		return new CriterionEntityNameList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.INVENTORY_DB);
	}

	public List<Boolean> getIsBoolean() {
		return new CriterionIsBooleanList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<Boolean> getIsCoursePicker() {
		return new CriterionIsPickerList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.COURSE_DB);
	}

	public List<Boolean> getIsCriterionPropertyRendered() {
		return new CriterionPropertyIsRenderedList(criterionsIn, tieVOsMap);
	}

	public List<Boolean> getIsCriterionRowRendered() {
		return new CriterionRowIsRenderedList(criterionsIn);
	}

	public List<Boolean> getIsDate() {
		return new CriterionIsDateList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<Boolean> getIsFloat() {
		return new CriterionIsFloatList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<Boolean> getIsInputFieldPicker() {
		return new CriterionIsPickerList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.INPUT_FIELD_DB);
	}

	public List<Boolean> getIsInsertCriterionEnabled() {
		return new CriterionIsInsertCriterionEnabledList(criterionsIn);
	}

	public List<Boolean> getIsInteger() {
		return new CriterionIsIntegerList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<Boolean> getIsInventoryPicker() {
		return new CriterionIsPickerList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.INVENTORY_DB);
	}

	public List<Boolean> getIsMassMailPicker() {
		return new CriterionIsPickerList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.MASS_MAIL_DB);
	}

	public List<Boolean> getIsMoveCriterionDownEnabled() {
		return new CriterionIsMoveCriterionDownEnabledList(criterionsIn);
	}

	public List<Boolean> getIsMoveCriterionUpEnabled() {
		return new CriterionIsMoveCriterionUpEnabledList(criterionsIn);
	}

	public List<Boolean> getIsProbandPicker() {
		return new CriterionIsPickerList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.PROBAND_DB);
	}

	public List<Boolean> getIsSelection() {
		return new CriterionIsSelectionList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<Boolean> getIsFilterItems() {
		return new CriterionIsFilterItemsList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<Boolean> getIsStaffPicker() {
		return new CriterionIsPickerList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.STAFF_DB);
	}

	public List<Boolean> getIsText() {
		return new CriterionIsTextList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<Boolean> getIsTextAutocomplete() {
		return new CriterionIsAutocompleteList(criterionsIn, propertyVOsMap, restrictionVOsMap, converterMap, false);
	}

	public List<Boolean> getIsTime() {
		return new CriterionIsTimeList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<Boolean> getIsTimestamp() {
		return new CriterionIsTimestampList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<Boolean> getIsTrialPicker() {
		return new CriterionIsPickerList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.TRIAL_DB);
	}

	public List<Boolean> getIsUserPicker() {
		return new CriterionIsPickerList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.USER_DB);
	}

	public List<Boolean> getIsVoAutocomplete() {
		return new CriterionIsAutocompleteList(criterionsIn, propertyVOsMap, restrictionVOsMap, converterMap, true);
	}

	public List<String> getMassMailName() {
		return new CriterionEntityNameList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.MASS_MAIL_DB);
	}

	@Override
	public String getModifiedAnnotation() {
		if (out != null) {
			return WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
		} else {
			return super.getModifiedAnnotation();
		}
	}

	protected HashSet<CriterionInVO> getNewCriterions() {
		HashSet<CriterionInVO> newCriterions = new HashSet<CriterionInVO>(criterionsIn.size());
		for (int i = 0; i < criterionsIn.size(); i++) {
			CriterionInVO newCriterionVO = new CriterionInVO(criterionsIn.get(i));
			sanitizeCriterionVals(newCriterionVO, i);
			newCriterions.add(newCriterionVO);
		}
		return newCriterions;
	}

	public CriteriaOutVO getOut() {
		return out;
	}

	public String getPositionDigitsPattern() {
		int digits = Integer.toString(Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS)).length();
		return CommonUtil.repeatString("0", digits);
	}

	public List<String> getProbandName() {
		return new CriterionEntityNameList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.PROBAND_DB);
	}

	public ArrayList<SelectItem> getProperties() {
		return properties;
	}

	private CriterionPropertyVO getPropertyVO(CriterionInVO criterionVO) {
		return (criterionVO == null ? null : propertyVOsMap.get(criterionVO.getPropertyId()));
	}

	// stands for the row count in the result title, to split the title there:
	private final static String QUERY_RESULT_TITLE_ROW_COUNT = "\u0000";

	/**
	 * The result title before its row count. The page shows the row count as an element of its own, so it can
	 * follow the column filters of the result table (see primefacesOverrides.js, .ctsms-datatable-row-count).
	 */
	public String getQueryResultTitlePrefix() {
		String title = getQueryResultTitle(QUERY_RESULT_TITLE_ROW_COUNT);
		int index = title.indexOf(QUERY_RESULT_TITLE_ROW_COUNT);
		return index >= 0 ? title.substring(0, index) : title;
	}

	/**
	 * The result title after its row count.
	 */
	public String getQueryResultTitleSuffix() {
		String title = getQueryResultTitle(QUERY_RESULT_TITLE_ROW_COUNT);
		int index = title.indexOf(QUERY_RESULT_TITLE_ROW_COUNT);
		return index >= 0 ? title.substring(index + QUERY_RESULT_TITLE_ROW_COUNT.length()) : "";
	}

	private String getQueryResultTitle(String rowCount) {
		String label = criteriaIn.getLabel();
		if (label != null && label.length() > 0) {
			return Messages.getMessage(MessageCodes.SEARCH_RESULT_LIST_LABEL_HEADER, getResultItemLabel(), rowCount, label);
		}
		return Messages.getMessage(MessageCodes.SEARCH_RESULT_LIST_HEADER, getResultItemLabel(), rowCount);
	}

	private org.phoenixctms.ctsms.enumeration.CriterionRestriction getRestriction(CriterionInVO criterionVO) {
		return (criterionVO == null ? null : restrictionVOsMap.get(criterionVO.getRestrictionId()));
	}

	public List<ArrayList<SelectItem>> getRestrictions() {
		return new CriterionRestrictionsList(criterionsIn, propertyVOsMap, restrictionsMap);
	}

	protected abstract String getResultItemLabel();

	public String getSearchTitle() {
		return Messages.getMessage(MessageCodes.SEARCH_TITLE, WebUtil.getDBModuleVO(this.getDBModule()).getName());
	}

	public List<String> getTextValue() {
		return new CriterionTextValueList(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	public List<String> getSelectedItem() {
		return new CriterionSelectedItemList(criterionsIn, propertyVOsMap);
	}

	public List<ArrayList<SelectItem>> getSelectionItems() {
		return new CriterionSelectionItemsList(criterionsIn, propertyVOsMap, selectionItemsMap);
	}

	public List<String> getStaffName() {
		return new CriterionEntityNameList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.STAFF_DB);
	}

	public String getTabTitle(String tab) {
		return tabTitleMap.get(tab);
	}

	public ArrayList<SelectItem> getTies() {
		return ties;
	}

	private CriterionTieVO getTieVO(CriterionInVO criterionVO) {
		return (criterionVO == null ? null : tieVOsMap.get(criterionVO.getTieId()));
	}

	@Override
	public String getTitle() {
		return getTitle(WebUtil.getLongParamValue(GetParamNames.CRITERIA_ID) == null);
	}

	protected abstract String getTitle(boolean operationSuccess);

	protected String getTitle(String titleMessageCode, String createNewMessageCode, boolean operationSuccess) {
		// the label as the form has it, e.g. a title just taken from the query text by Apply in query builder, before it is saved
		String label = criteriaIn == null ? null : criteriaIn.getLabel();
		if (out != null) {
			return Messages.getMessage(out.getDeferredDelete() ? MessageCodes.DELETED_TITLE : titleMessageCode, Long.toString(out.getId()),
					CommonUtil.isEmptyString(label) ? CommonUtil.criteriaOutVOToString(out) : label);
		} else if (operationSuccess && !CommonUtil.isEmptyString(label) && !label.equals(getCriteriaLabelPreset())) {
			return Messages.getString(createNewMessageCode) + ": " + label;
		} else {
			return Messages.getString(operationSuccess ? createNewMessageCode : MessageCodes.ERROR_LOADING_CRITERIA);
		}
	}

	public List<String> getTrialName() {
		return new CriterionEntityNameList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.TRIAL_DB);
	}

	public List<String> getUserName() {
		return new CriterionEntityNameList(criterionsIn, propertyVOsMap, restrictionVOsMap, DBModule.USER_DB);
	}

	public List<IDVO> getVos() {
		return new CriterionIDVOList(criterionsIn, propertyVOsMap, converterMap);
	}

	public void handleCategoryChange() {
		criteriaModel.updateRowCount();
		DataTable dataTable = (DataTable) WebUtil.findComponentById("criteria_list");
		if (dataTable != null) {
			dataTable.setFirst(0);
		}
	}

	public void handlePropertyChange(int criterionIndex) {
		CriterionInVO newCriterionIn = getCriterionIn(criterionIndex);
		if (newCriterionIn != null) {
			newCriterionIn.setLongValue(null);
		}
		handlePropertyRestrictionTieChange(criterionIndex);
	}

	private void handlePropertyRestrictionTieChange(int criterionIndex) {
		sanitizeCriterionVals(getCriterionIn(criterionIndex), criterionIndex);
		updateInstantCriteria(false);
	}

	public void handleRestrictionChange(int criterionIndex) {
		handlePropertyRestrictionTieChange(criterionIndex);
	}

	public void handleTieChange(int criterionIndex) {
		handlePropertyRestrictionTieChange(criterionIndex);
	}

	protected void initIn() {
		// loading, saving, deleting or blanking a query leaves the query the agent works on
		cancelQueryText();
		if (criteriaIn == null) {
			criteriaIn = new CriteriaInVO();
		}
		if (criterionsIn == null) {
			criterionsIn = new ArrayList<CriterionInVO>();
		}
		if (out != null) {
			copyCriteriaOutToIn(criteriaIn, criterionsIn, out);
		} else {
			initCriteriaDefaultValues(criteriaIn, criterionsIn, getDBModule(), getCriteriaLabelPreset(), getCriteriaCommentPreset());
		}
		resetQueryTabs();
	}

	/**
	 * The query agent and intermediate sets tabs show the query that is now loaded, saved or blank: the agent log and the set steps
	 * of the previous query go, and both panels are rendered again, also when another tab is shown. The shown tab loads its content anew.
	 */
	private void resetQueryTabs() {
		queryTextRun = null;
		intermediateSetStepRows = null;
		intermediateSetRows = null;
		intermediateSetTotal = null;
		FacesContext facesContext = FacesContext.getCurrentInstance();
		PrimeFaces requestContext = PrimeFaces.current();
		if (facesContext == null || requestContext == null || !facesContext.getPartialViewContext().isAjaxRequest()) {
			return;
		}
		SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean();
		if (sessionScopeBean != null && sessionScopeBean.isExperimentalUser() && hasComponent(facesContext, QUERY_TEXT_PANEL_CLIENT_ID)) {
			refreshQueryText();
			requestContext.ajax().update(QUERY_TEXT_PANEL_CLIENT_ID);
		}
		if (!isPicker() && hasComponent(facesContext, INTERMEDIATE_SETS_PANEL_CLIENT_ID)) {
			requestContext.ajax().update(INTERMEDIATE_SETS_PANEL_CLIENT_ID);
		}
	}

	// the panels are only there for the search pages, a picker dialog may lack them
	private static boolean hasComponent(FacesContext facesContext, String clientId) {
		return facesContext.getViewRoot() != null && facesContext.getViewRoot().findComponent(":" + clientId) != null;
	}

	private void initSets() {
		tabCountMap.clear();
		tabTitleMap.clear();
		Object count = ((out == null || isPicker()) ? null : WebUtil.getJobCount(getJobModule(), criteriaIn.getId()));
		tabCountMap.put(JSValues.AJAX_CRITERIA_JOB_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_CRITERIA_JOB_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.CRITERIA_JOBS_TAB_TITLE, MessageCodes.CRITERIA_JOBS_TAB_TITLE_WITH_COUNT, count));
		count = ((out == null || isPicker()) ? null : WebUtil.getJournalCountSafe(JournalModule.CRITERIA_JOURNAL, criteriaIn.getId()));
		tabCountMap.put(JSValues.AJAX_CRITERIA_JOURNAL_ENTRY_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_CRITERIA_JOURNAL_ENTRY_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.CRITERIA_JOURNAL_TAB_TITLE, MessageCodes.CRITERIA_JOURNAL_TAB_TITLE_WITH_COUNT, count));
		criteriaModel.setCategory(criteriaIn.getCategory());
		criteriaModel.setModule(this.getDBModule());
		criteriaModel.updateRowCount();
		Collection<String> categoryStrings = null;
		try {
			categoryStrings = WebUtil.getServiceLocator().getSearchService().getCriteriaCategories(WebUtil.getAuthentication(), this.getDBModule(), null, null);
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		if (categoryStrings != null) {
			categories = new ArrayList<SelectItem>(categoryStrings.size());
			Iterator<String> it = categoryStrings.iterator();
			while (it.hasNext()) {
				String category = it.next();
				categories.add(new SelectItem(category, category));
			}
		} else {
			categories = new ArrayList<SelectItem>();
		}
		if (ties == null || tieVOsMap == null) {
			Collection<CriterionTieVO> tieVOs = null;
			try {
				tieVOs = WebUtil.getServiceLocator().getSelectionSetService().getAllCriterionTies(WebUtil.getAuthentication());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (tieVOs != null) {
				ties = new ArrayList<SelectItem>(tieVOs.size());
				tieVOsMap = new HashMap<Long, CriterionTieVO>(tieVOs.size());
				Iterator<CriterionTieVO> it = tieVOs.iterator();
				while (it.hasNext()) {
					CriterionTieVO tieVO = it.next();
					ties.add(new SelectItem(tieVO.getId().toString(), tieVO.getName()));
					tieVOsMap.put(tieVO.getId(), tieVO);
				}
			} else {
				ties = new ArrayList<SelectItem>();
				tieVOsMap = new HashMap<Long, CriterionTieVO>();
			}
		}
		if (restrictionVOsMap == null) {
			Collection<CriterionRestrictionVO> restrictionVOs = null;
			try {
				restrictionVOs = WebUtil.getServiceLocator().getSelectionSetService().getAllCriteriaRestrictions(WebUtil.getAuthentication());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (restrictionVOs != null) {
				restrictionVOsMap = new HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction>(restrictionVOs.size());
				Iterator<CriterionRestrictionVO> it = restrictionVOs.iterator();
				while (it.hasNext()) {
					CriterionRestrictionVO restrictionVO = it.next();
					restrictionVOsMap.put(restrictionVO.getId(), restrictionVO.getRestriction());
				}
			} else {
				restrictionVOsMap = new HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction>();
			}
		}
		if (booleans == null) {
			booleans = WebUtil.getBooleans(false, false);
		}
		if (properties == null || propertyVOsMap == null || restrictionsMap == null || selectionItemsMap == null || converterMap == null || promptOptionMap == null) {
			Collection<CriterionPropertyVO> propertyVOs = null;
			try {
				propertyVOs = WebUtil.getServiceLocator().getSelectionSetService().getCriterionProperties(WebUtil.getAuthentication(), this.getDBModule());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (propertyVOs != null) {
				properties = new ArrayList<SelectItem>(propertyVOs.size());
				propertyVOsMap = new HashMap<Long, CriterionPropertyVO>(propertyVOs.size());
				restrictionsMap = new HashMap<Long, ArrayList<SelectItem>>(propertyVOs.size());
				selectionItemsMap = new HashMap<Long, ArrayList<SelectItem>>(propertyVOs.size());
				promptOptionMap = new HashMap<Long, ArrayList<String[]>>(propertyVOs.size());
				converterMap = new HashMap<Long, Converter>(propertyVOs.size());
				Iterator<CriterionPropertyVO> propertyIt = propertyVOs.iterator();
				while (propertyIt.hasNext()) {
					CriterionPropertyVO propertyVO = propertyIt.next();
					properties.add(new SelectItem(propertyVO.getId().toString(), propertyVO.getName()));
					propertyVOsMap.put(propertyVO.getId(), propertyVO);
					ArrayList<SelectItem> restrictions = new ArrayList<SelectItem>(propertyVO.getValidRestrictions().size());
					Iterator<CriterionRestrictionVO> restrictionIt = propertyVO.getValidRestrictions().iterator();
					while (restrictionIt.hasNext()) {
						CriterionRestrictionVO restrictionVO = restrictionIt.next();
						restrictions.add(new SelectItem(restrictionVO.getId().toString(), restrictionVO.getName()));
					}
					restrictionsMap.put(propertyVO.getId(), restrictions);
					ArrayList<SelectItem> selectionItems = new ArrayList<SelectItem>();
					ArrayList<String[]> promptOptions = new ArrayList<String[]>();
					if (WebUtil.testSelectionSetServiceMethodName(propertyVO)) {
						Collection selectionSetServiceMethodResult = null;
						try {
							selectionSetServiceMethodResult = (Collection) AssociationPath.invoke(propertyVO.getSelectionSetServiceMethodName(), WebUtil.getServiceLocator()
									.getSelectionSetService(), true, WebUtil.getAuthentication());
						} catch (InvocationTargetException e) {
							if (e.getCause() instanceof ServiceException) {
							} else if (e.getCause() instanceof AuthenticationException) {
								WebUtil.publishException((AuthenticationException) e.getCause());
							} else if (e.getCause() instanceof AuthorisationException) {
							} else if (e.getCause() instanceof IllegalArgumentException) {
							}
						} catch (Exception e) {
						}
						if (selectionSetServiceMethodResult != null) {
							Iterator serviceResultIt = selectionSetServiceMethodResult.iterator();
							while (serviceResultIt.hasNext()) {
								Object vo = serviceResultIt.next();
								String name = null;
								try {
									name = (String) AssociationPath.invoke(propertyVO.getGetNameMethodName(), vo, false);
								} catch (Exception e) {
								}
								if (name != null) {
									Object valueObject = null;
									try {
										valueObject = AssociationPath.invoke(propertyVO.getGetValueMethodName(), vo, false);
									} catch (Exception e) {
									}
									String value = null;
									if (valueObject != null) {
										value = CommonUtil.inputValueToString(valueObject, WebUtil.getDateFormat(), WebUtil.getDecimalSeparator());
									} else {
										value = CommonUtil.NO_SELECTION_VALUE;
									}
									if (value != null) {
										promptOptions.add(new String[] { name, value });
										selectionItems.add(new SelectItem(value, CommonUtil.clipString(name, selectionItemsNameClipMaxLength, CommonUtil.DEFAULT_ELLIPSIS,
												EllipsisPlacement.MID)));
									}
								}
							}
						}
					} else if (WebUtil.testCompleteMethodName(propertyVO) && WebUtil.testConverter(propertyVO)) {
						try {
							converterMap.put(propertyVO.getId(), WebUtil.createConverter(propertyVO.getConverter()));
						} catch (Exception e) {
							converterMap.put(propertyVO.getId(), null);
						}
					} else if (WebUtil.testFilterItemsMethodName(propertyVO)) {
						// return eg. sessionScopeBean.visitScheduleDurations available in web-tier only
						Collection selectionSetServiceMethodResult = null;
						try {
							selectionItems = (ArrayList<SelectItem>) AssociationPath.invoke(propertyVO.getFilterItemsMethodName(), WebUtil.getSessionScopeBean(), false);
						} catch (Exception e) {
						}
						if (selectionItems != null) {
							Iterator<SelectItem> optionIt = selectionItems.iterator();
							while (optionIt.hasNext()) {
								SelectItem option = optionIt.next();
								if (option != null && option.getLabel() != null && option.getValue() != null) {
									promptOptions.add(new String[] { option.getLabel(), option.getValue().toString() });
								}
							}
						}
					}
					if (selectionItems == null) {
						selectionItems = new ArrayList<SelectItem>();
					}
					promptOptionMap.put(propertyVO.getId(), promptOptions);
					selectionItemsMap.put(propertyVO.getId(), selectionItems);
				}
			} else {
				properties = new ArrayList<SelectItem>();
				propertyVOsMap = new HashMap<Long, CriterionPropertyVO>();
				restrictionsMap = new HashMap<Long, ArrayList<SelectItem>>();
				selectionItemsMap = new HashMap<Long, ArrayList<SelectItem>>();
				promptOptionMap = new HashMap<Long, ArrayList<String[]>>();
				converterMap = new HashMap<Long, Converter>();
			}
		}
		updateInstantCriteria(true);
		initSpecificSets();
		deferredDeleteReason = (out == null ? null : out.getDeferredDeleteReason());
		if (out != null && out.isDeferredDelete()) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.MARKED_FOR_DELETION, deferredDeleteReason);
		}
		SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean();
		if (sessionScopeBean != null && sessionScopeBean.isExperimentalUser()) {
			refreshQueryText();
		}
	}

	protected abstract void initSpecificSets();

	public void insertCriterion(int criterionIndex) {
		if (testCriterionIndex(criterionIndex)) {
			if (criterionsIn.size() < Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS)) {
				CriterionInVO criterionIn = new CriterionInVO();
				initCriterionDefaultValues(criterionIn);
				if (criterionIndex < criterionsIn.size() - 1) {
					criterionsIn.add(criterionIndex + 1, criterionIn);
				} else {
					criterionsIn.add(criterionIn);
				}
				updateCriterionPositions(criterionIndex + 1);
				updateInstantCriteria(true);
			}
		}
	}

	@Override
	public boolean isCreateable() {
		return WebUtil.getModuleEnabled(getDBModule());
	}

	@Override
	public boolean isCreated() {
		return out != null;
	}

	public boolean isDeferredDelete() {
		return Settings.getBoolean(SettingCodes.CRITERIA_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.CRITERIA_DEFERRED_DELETE);
	}

	@Override
	public boolean isEditable() {
		return WebUtil.getModuleEnabled(getDBModule()) && super.isEditable();
	}

	public abstract boolean isMarkUnEncrypted();

	@Override
	public boolean isRemovable() {
		return WebUtil.getModuleEnabled(getDBModule()) && super.isRemovable();
	}

	public boolean isTabEmphasized(String tab) {
		return WebUtil.isTabCountEmphasized(tabCountMap.get(tab));
	}

	@Override
	public String loadAction() {
		return loadAction(criteriaIn.getId());
	}

	@Override
	public String loadAction(Long id) {
		return loadAction(id, false);
	}

	private String loadAction(Long id, boolean defaultCriteria) {
		out = null;
		int maxCriterions = Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS);
		try {
			if (defaultCriteria) {
				out = WebUtil.getServiceLocator().getSearchService().getDefaultCriteria(WebUtil.getAuthentication(), getDBModule());
				if (out == null) {
					return LOAD_OUTCOME;
				}
			} else {
				out = WebUtil.getServiceLocator().getSearchService().getCriteria(WebUtil.getAuthentication(), id);
				if (!out.getModule().equals(this.getDBModule())) {
					Messages.addLocalizedMessage(FacesMessage.SEVERITY_ERROR, MessageCodes.CRITERIA_MODULE_MISMATCH, WebUtil.getDBModuleVO(out.getModule()).getName(), WebUtil
							.getDBModuleVO(this.getDBModule()).getName());
					out = null;
					return ERROR_OUTCOME;
				}
			}
			if (out.getCriterions().size() > maxCriterions) {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_ERROR, MessageCodes.TOO_MANY_CRITERIONS, out.getCriterions().size(), maxCriterions);
				out = null;
				return ERROR_OUTCOME;
			}
			return LOAD_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} finally {
			initIn();
			initSets();
			searchAction();
		}
		return ERROR_OUTCOME;
	}

	public final void loadDefault() {
		actionPostProcess(loadDefaultAction());
	}

	public final String loadDefaultAction() {
		return loadAction(null, true);
	}

	public void moveCriterionDown(int criterionIndex) {
		if (testCriterionIndex(criterionIndex) && moveDown(criterionIndex)) {
			updateCriterionPositions(criterionIndex - 1, criterionIndex);
			updateInstantCriteria(true);
		}
	}

	public void moveCriterionUp(int criterionIndex) {
		if (testCriterionIndex(criterionIndex) && moveUp(criterionIndex)) {
			updateCriterionPositions(criterionIndex, criterionIndex + 1);
			updateInstantCriteria(true);
		}
	}

	private boolean moveDown(int criterionIndex) {
		if (criterionIndex > 0) {
			CriterionInVO swap = criterionsIn.set(criterionIndex - 1, criterionsIn.get(criterionIndex));
			criterionsIn.set(criterionIndex, swap);
			return true;
		}
		return false;
	}

	private boolean moveUp(int criterionIndex) {
		if (criterionIndex < criterionsIn.size() - 1) {
			CriterionInVO swap = criterionsIn.set(criterionIndex + 1, criterionsIn.get(criterionIndex));
			criterionsIn.set(criterionIndex, swap);
			return true;
		}
		return false;
	}

	@Override
	public String resetAction() {
		out = null;
		initIn();
		initSets();
		searchAction();
		return RESET_OUTCOME;
	}

	private void sanitizeCriterionVals(CriterionInVO newCriterionVO, int i) {
		CriterionPropertyVO propertyVO = getPropertyVO(newCriterionVO);
		CriterionTieVO tieVO = getTieVO(newCriterionVO);
		if (tieVO != null && CommonUtil.isBlankCriterionTie(tieVO.getTie())) {
			newCriterionVO.setFloatValue(null);
			newCriterionVO.setStringValue(null);
			newCriterionVO.setBooleanValue(false);
			newCriterionVO.setDateValue(null);
			newCriterionVO.setTimeValue(null);
			newCriterionVO.setTimestampValue(null);
			newCriterionVO.setLongValue(null);
			newCriterionVO.setPropertyId(null);
			newCriterionVO.setRestrictionId(null);
		}
		if (propertyVO != null) {
			if (CommonUtil.isUnaryCriterionRestriction(getRestriction(newCriterionVO)) || CriterionValueType.NONE.equals(propertyVO.getValueType())) {
				newCriterionVO.setFloatValue(null);
				newCriterionVO.setStringValue(null);
				newCriterionVO.setBooleanValue(false);
				newCriterionVO.setDateValue(null);
				newCriterionVO.setTimeValue(null);
				newCriterionVO.setTimestampValue(null);
				newCriterionVO.setLongValue(null);
			} else if (WebUtil.testPicker(propertyVO)) {
				newCriterionVO.setFloatValue(null);
				newCriterionVO.setStringValue(null);
				newCriterionVO.setBooleanValue(false);
				newCriterionVO.setDateValue(null);
				newCriterionVO.setTimeValue(null);
				newCriterionVO.setTimestampValue(null);
			} else {
				if (!(CriterionValueType.LONG.equals(propertyVO.getValueType()) || CriterionValueType.LONG_HASH.equals(propertyVO.getValueType()))) {
					newCriterionVO.setLongValue(null);
				}
				if (!(CriterionValueType.FLOAT.equals(propertyVO.getValueType()) || CriterionValueType.FLOAT_HASH.equals(propertyVO.getValueType()))) {
					newCriterionVO.setFloatValue(null);
				}
				if (!(CriterionValueType.STRING.equals(propertyVO.getValueType()) || CriterionValueType.STRING_HASH.equals(propertyVO.getValueType()))) {
					newCriterionVO.setStringValue(null);
				}
				if (!(CriterionValueType.BOOLEAN.equals(propertyVO.getValueType()) || CriterionValueType.BOOLEAN_HASH.equals(propertyVO.getValueType()))) {
					newCriterionVO.setBooleanValue(false);
				}
				if (!(CriterionValueType.DATE.equals(propertyVO.getValueType()) || CriterionValueType.DATE_HASH.equals(propertyVO.getValueType()))) {
					newCriterionVO.setDateValue(null);
				}
				if (!(CriterionValueType.TIME.equals(propertyVO.getValueType()) || CriterionValueType.TIME_HASH.equals(propertyVO.getValueType()))) {
					newCriterionVO.setTimeValue(null);
				}
				if (!(CriterionValueType.TIMESTAMP.equals(propertyVO.getValueType()) || CriterionValueType.TIMESTAMP_HASH.equals(propertyVO.getValueType()))) {
					newCriterionVO.setTimestampValue(null);
				}
			}
		}
	}

	public final void search() {
		actionPostProcess(searchAction());
	}

	public String searchAction() {
		return UNIMPLEMENTED_OUTCOME;
	}

	public void setDeferredDeleteReason(String deferredDeleteReason) {
		this.deferredDeleteReason = deferredDeleteReason;
	}

	private boolean testCriterionIndex(int criterionIndex) {
		return (criterionIndex >= 0 && criterionIndex < criterionsIn.size());
	}

	@Override
	public String updateAction() {
		try {
			out = WebUtil.getServiceLocator().getSearchService().updateCriteria(WebUtil.getAuthentication(), criteriaIn, getNewCriterions());
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			return UPDATE_OUTCOME;
		} catch (ServiceException e) {
			Messages.addCriterionMessages(e.getData(), FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} catch (AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		}
		return ERROR_OUTCOME;
	}

	private void updateCriterionPositions(int startPos) {
		updateCriterionPositions(criterionsIn, startPos, criterionsIn.size() - 1);
	}

	private void updateCriterionPositions(int startPos, int endPos) {
		updateCriterionPositions(criterionsIn, startPos, endPos);
	}

	protected void updateInstantCriteria() {
		if (instantCriteria != null) {
			Collection<CriterionInstantVO> instantCriterionVOs = instantCriteria.getCriterions();
			instantCriterionsMap = new HashMap<Long, CriterionInstantVO>(instantCriterionVOs.size());
			Iterator<CriterionInstantVO> instantCriterionVOsIt = instantCriterionVOs.iterator();
			while (instantCriterionVOsIt.hasNext()) {
				CriterionInstantVO instantCriterionVO = instantCriterionVOsIt.next();
				instantCriterionsMap.put(instantCriterionVO.getPosition(), instantCriterionVO);
			}
		} else {
			instantCriteria = new CriteriaInstantVO();
			instantCriterionsMap = new HashMap<Long, CriterionInstantVO>();
		}
	}

	protected void updateInstantCriteria(boolean parse) {
		instantCriteria = null;
		parsed = parse;
		if (parse) {
			try {
				instantCriteria = WebUtil.getServiceLocator().getSearchService().parseCriteria(WebUtil.getAuthentication(), getDBModule(), getNewCriterions(), false);
			} catch (ServiceException e) {
				if (e.getData() != null) {
					Messages.addCriterionMessages(e.getData(), FacesMessage.SEVERITY_ERROR, e.getMessage());
				}
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			} catch (AuthorisationException | IllegalArgumentException e) {
			}
		}
		updateInstantCriteria();
	}

	public String getResultListId() {
		return MessageFormat.format("{0}{1}_result_list", getDBModule().getValue(), isPicker() ? "_picker" : "");
	}

	// preRenderView of the search input: the criterion messages of the search run while the view was built (initial page load)
	public void addPendingCriterionMessages() {
		Messages.addPendingCriterionMessages();
	}

	public void updateIntermediateSets() {
		instantCriteria = null;
		parsed = true;
		Collection<IntermediateSetDetailVO> intermediateSets = null;
		intermediateSetStepRows = null;
		intermediateSetRows = null;
		intermediateSetTotal = null;
		boolean operationSuccess = false;
		try {
			IntermediateSetSummaryVO intermediateSetSummary = WebUtil.getServiceLocator().getSearchService().getIntermediateSets(WebUtil.getAuthentication(), getDBModule(),
					getNewCriterions(), null);
			operationSuccess = true;
			instantCriteria = intermediateSetSummary.getParsed();
			intermediateSets = intermediateSetSummary.getSets();
			updateIntermediateSetSteps(new IntermediateSetSteps(intermediateSetSummary, tieVOsMap));
		} catch (ServiceException e) {
			// at the criterion and once in the global messages (without a criterion index only there); a warning like the search's:
			Messages.addCriterionMessages(e.getData(), FacesMessage.SEVERITY_WARN, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} catch (AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		}
		updateInstantCriteria();
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
			requestContext.ajax().addCallbackParam(JSValues.AJAX_PICKER.toString(), isPicker());
			requestContext.ajax().addCallbackParam(JSValues.AJAX_ROOT_ENTITY_CREATED.toString(), out != null);
			requestContext.ajax().addCallbackParam(JSValues.AJAX_CRITERIA_RESULT_ITEM_LABEL_BASE64.toString(), JsUtil.encodeBase64(getResultItemLabel(), false));
			requestContext.ajax().addCallbackParam(JSValues.AJAX_CRITERION_TIE_MAP_BASE64.toString(), JsUtil.encodeBase64(JsUtil.voToJson(tieVOsMap), false));
			requestContext.ajax().addCallbackParam(JSValues.AJAX_CRITERION_ROW_COLORS_BASE64.toString(), JsUtil.encodeBase64(JsUtil.voToJson(getCriterionRowColor()), false));
			requestContext.ajax().addCallbackParam(JSValues.AJAX_INTERMEDIATE_SETS_BASE64.toString(), JsUtil.encodeBase64(JsUtil.voToJson(intermediateSets), false));
			requestContext.ajax().addCallbackParam(JSValues.AJAX_INTERMEDIATE_SET_STEPS_BASE64.toString(),
					JsUtil.encodeBase64(JsUtil.voToJson(intermediateSetStepRows), false));
		}
	}

	/**
	 * The rows of the step table under the chart. The chart gets the same rows, to title each step diagram and print its warnings.
	 */
	private void updateIntermediateSetSteps(IntermediateSetSteps steps) {
		String stepReference = Labels.getStringLocalized("search_intermediate_set_step_reference");
		intermediateSetStepRows = new ArrayList<HashMap<String, Object>>(steps.getSteps().size());
		Iterator<IntermediateSetSteps.Step> it = steps.getSteps().iterator();
		while (it.hasNext()) {
			IntermediateSetSteps.Step step = it.next();
			HashMap<String, Object> row = new HashMap<String, Object>();
			row.put("index", step.getIndex());
			row.put("number", step.getNumber());
			row.put("title", step.getShortExpression(stepReference));
			row.put("expression", step.getExpression());
			row.put("a", IntermediateSetSteps.operandName(step.getA(), stepReference));
			row.put("b", IntermediateSetSteps.operandName(step.getB(), stepReference));
			// the criteria of a single result set, shown when hovering its letter; an earlier step has its own row
			row.put("aCriteria", setCriteriaText(steps, step.getA()));
			row.put("bCriteria", setCriteriaText(steps, step.getB()));
			row.put("tie", step.getTie() == null ? null : step.getTie().name());
			row.put("aCount", step.getACount());
			row.put("bCount", step.getBCount());
			row.put("intersectionCount", step.getIntersectionCount());
			row.put("count", step.getCount());
			row.put("note", intermediateSetStepNote(step, stepReference));
			ArrayList<String> warnings = new ArrayList<String>(step.getWarnings().size());
			Iterator<IntermediateSetSteps.StepWarning> warningIt = step.getWarnings().iterator();
			while (warningIt.hasNext()) {
				warnings.add(intermediateSetWarning(warningIt.next(), stepReference));
			}
			row.put("warnings", warnings);
			row.put("warning", warnings.isEmpty() ? null : String.join(", ", warnings));
			intermediateSetStepRows.add(row);
		}
		intermediateSetRows = new ArrayList<HashMap<String, Object>>(steps.getSets().size());
		Iterator<IntermediateSetSteps.ResultSet> setIt = steps.getSets().iterator();
		while (setIt.hasNext()) {
			IntermediateSetSteps.ResultSet set = setIt.next();
			HashMap<String, Object> row = new HashMap<String, Object>();
			row.put("label", set.getLabel());
			row.put("count", set.getCount());
			row.put("criteria", set.getCriteriaText());
			row.put("colorStyleClass", set.getSelectStatementIndex() == null ? ""
					: CriterionRowColorList.getSelectColorStyleClass(set.getSelectStatementIndex().intValue(), steps.getSelectStatementCount()));
			intermediateSetRows.add(row);
		}
		if (!CommonUtil.isEmptyString(steps.getExpression())) {
			intermediateSetTotal =Labels.getMessageLocalized("search_intermediate_set_steps_total", steps.getExpression(), steps.getCount(), getResultItemLabel());
		} else {
			intermediateSetTotal = Labels.getMessageLocalized("search_intermediate_set_steps_total_all", steps.getCount(), getResultItemLabel());
		}
	}

	private static String intermediateSetStepNote(IntermediateSetSteps.Step step, String stepReference) {
		if (step.getTie() != null) {
			switch (step.getTie()) {
				case UNION:
					return Labels.getMessageLocalized("search_intermediate_set_union_note", IntermediateSetSteps.operandName(step.getA(), stepReference),
							step.getACount() - step.getIntersectionCount(), IntermediateSetSteps.operandName(step.getB(), stepReference),
							step.getBCount() - step.getIntersectionCount());
				case EXCEPT:
					return Labels.getMessageLocalized("search_intermediate_set_except_note", step.getIntersectionCount());
				default:
					break;
			}
		}
		return null;
	}

	private static String intermediateSetWarning(IntermediateSetSteps.StepWarning warning, String stepReference) {
		String operand = IntermediateSetSteps.operandName(warning.getOperand(), stepReference);
		switch (warning.getWarning()) {
			case EMPTY_OPERAND:
				return Labels.getMessageLocalized("search_intermediate_set_warning_empty_operand", operand);
			case EMPTY_RESULT:
				return Labels.getStringLocalized("search_intermediate_set_warning_empty_result");
			case ADDS_NOTHING:
				return Labels.getMessageLocalized("search_intermediate_set_warning_adds_nothing", operand);
			case REMOVES_NOTHING:
				return Labels.getMessageLocalized("search_intermediate_set_warning_removes_nothing", operand);
			case REMOVES_ALL:
				return Labels.getMessageLocalized("search_intermediate_set_warning_removes_all", operand);
			default:
				return warning.getWarning().name();
		}
	}

	private static String setCriteriaText(IntermediateSetSteps steps, String operand) {
		IntermediateSetSteps.ResultSet set = steps.getSet(operand);
		return set == null ? null : set.getCriteriaText();
	}

	public List<HashMap<String, Object>> getIntermediateSetStepRows() {
		return intermediateSetStepRows;
	}

	/**
	 * One row per result set (A, B, ...): its count and criteria, in the color of its query builder rows.
	 */
	public List<HashMap<String, Object>> getIntermediateSetRows() {
		return intermediateSetRows;
	}

	public String getIntermediateSetTotal() {
		return intermediateSetTotal;
	}

	public void applyQueryText() {
		SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean();
		if (sessionScopeBean == null || !sessionScopeBean.isExperimentalUser()) {
			return;
		}
		// the generated query replaces the editor text when the run ends
		if (isQueryTextRunning()) {
			return;
		}
		try {
			// without the syntax check, so a query with e.g. a missing tie still loads and the query builder marks the faulty row
			Collection<CriterionInVO> parsed = WebUtil.getServiceLocator().getSearchService().parseCriterionText(WebUtil.getAuthentication(), getDBModule(), queryText,
					false, Integer.valueOf(Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS)));
			criterionsIn.clear();
			if (parsed != null) {
				criterionsIn.addAll(parsed);
			}
			if (criterionsIn.isEmpty()) {
				CriterionInVO criterionIn = new CriterionInVO();
				initCriterionDefaultValues(criterionIn);
				criterionsIn.add(criterionIn);
			}
			normalizeCriterionPositions(criterionsIn);
			for (int i = 0; i < criterionsIn.size(); i++) {
				sanitizeCriterionVals(criterionsIn.get(i), i);
			}
			// before refreshQueryText, which prints the criteria without the comment lines
			applyQueryTextTitle();
			updateInstantCriteria(true);
			refreshQueryText();
			markQueryTextErrorLine();
		} catch (ServiceException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		} catch (AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		}
	}

	/**
	 * Hands the line where the editor text fails the syntax check to the page, which highlights it.
	 */
	private void markQueryTextErrorLine() {
		if (CommonUtil.isEmptyString(queryText)) {
			return;
		}
		try {
			WebUtil.getServiceLocator().getSearchService().parseCriterionText(WebUtil.getAuthentication(), getDBModule(), queryText, true,
					Integer.valueOf(Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS)));
		} catch (ServiceException e) {
			if (e.getData() instanceof CriterionTextSyntaxError && ((CriterionTextSyntaxError) e.getData()).getLine() != null) {
				PrimeFaces.current().ajax().addCallbackParam(JSValues.AJAX_QUERY_TEXT_ERROR_LINE.toString(), ((CriterionTextSyntaxError) e.getData()).getLine());
			}
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		} catch (AuthorisationException | IllegalArgumentException e) {
		}
	}

	public String getQueryText() {
		return queryText;
	}

	public String getQueryTextCodeMirrorMode() {
		return QUERY_TEXT_FORMAT_JSON.equals(queryTextFormat) ? "{name: 'javascript', json: true}" : "javascript";
	}

	public String getQueryTextFormat() {
		return queryTextFormat;
	}

	// the suggestions of the query text editor, loaded once its first suggestions are requested (search.js)
	public void loadQueryTextHints() {
		PrimeFaces.current().ajax().addCallbackParam(JSValues.AJAX_QUERY_TEXT_HINTS_BASE64.toString(), JsUtil.encodeBase64(getQueryTextHintsJson(), false));
	}

	// each with the name an expression uses and the key JSON uses, like the prompt lists them. The properties refer to the
	// restrictions by their index, as most properties share them
	private String getQueryTextHintsJson() {
		HashMap<String, Object> hints = new HashMap<String, Object>();
		ArrayList<HashMap<String, Object>> tieHints = new ArrayList<HashMap<String, Object>>();
		if (ties != null && tieVOsMap != null) {
			Iterator<SelectItem> it = ties.iterator();
			while (it.hasNext()) {
				CriterionTieVO tieVO = tieVOsMap.get(Long.valueOf(it.next().getValue().toString()));
				if (tieVO != null && tieVO.getTie() != null) {
					tieHints.add(queryTextHint(CommonUtil.isEmptyString(tieVO.getName()) ? tieVO.getTie().name() : tieVO.getName(), tieVO.getTie().name()));
				}
			}
		}
		hints.put("ties", tieHints);
		ArrayList<HashMap<String, Object>> restrictionHints = new ArrayList<HashMap<String, Object>>();
		HashMap<Long, Integer> restrictionIndexes = new HashMap<Long, Integer>();
		ArrayList<HashMap<String, Object>> propertyHints = new ArrayList<HashMap<String, Object>>();
		if (properties != null && propertyVOsMap != null) {
			Iterator<SelectItem> it = properties.iterator();
			while (it.hasNext()) {
				CriterionPropertyVO propertyVO = propertyVOsMap.get(Long.valueOf(it.next().getValue().toString()));
				if (propertyVO == null) {
					continue;
				}
				HashMap<String, Object> propertyHint = queryTextHint(CommonUtil.isEmptyString(propertyVO.getName()) ? propertyVO.getNameL10nKey() : propertyVO.getName(),
						propertyVO.getNameL10nKey());
				ArrayList<Integer> propertyRestrictions = new ArrayList<Integer>();
				ArrayList<SelectItem> restrictions = restrictionsMap == null ? null : restrictionsMap.get(propertyVO.getId());
				if (restrictions != null) {
					Iterator<SelectItem> restrictionIt = restrictions.iterator();
					while (restrictionIt.hasNext()) {
						SelectItem item = restrictionIt.next();
						Long restrictionId = Long.valueOf(item.getValue().toString());
						org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction = restrictionVOsMap == null ? null : restrictionVOsMap.get(restrictionId);
						if (restriction == null) {
							continue;
						}
						Integer index = restrictionIndexes.get(restrictionId);
						if (index == null) {
							HashMap<String, Object> restrictionHint = queryTextHint(CommonUtil.isEmptyString(item.getLabel()) ? restriction.name() : item.getLabel(),
									restriction.name());
							restrictionHint.put("unary", CommonUtil.isUnaryCriterionRestriction(restriction));
							index = restrictionHints.size();
							restrictionHints.add(restrictionHint);
							restrictionIndexes.put(restrictionId, index);
						}
						propertyRestrictions.add(index);
					}
				}
				propertyHint.put("restrictions", propertyRestrictions);
				propertyHint.put("noValue", CriterionValueType.NONE.equals(propertyVO.getValueType()));
				propertyHint.put("id", propertyVO.getId());
				// "name" values are looked up by loadQueryTextValueHints in both formats, "id" values only in expressions, as JSON takes their id
				if (QueryTextValues.isLookup(propertyVO)) {
					propertyHint.put("lookup", QueryTextValues.isEntityLookup(propertyVO) ? "id" : "name");
				}
				ArrayList<HashMap<String, Object>> valueHints = new ArrayList<HashMap<String, Object>>();
				ArrayList<String[]> options = promptOptionMap == null ? null : promptOptionMap.get(propertyVO.getId());
				if (options != null) {
					for (int i = 0; i < options.size(); i++) {
						String[] option = options.get(i);
						if (!CommonUtil.isEmptyString(option[0]) && !CommonUtil.isEmptyString(option[1])) {
							valueHints.add(queryTextHint(option[0], option[1]));
						}
					}
				}
				propertyHint.put("values", valueHints);
				propertyHints.add(propertyHint);
			}
		}
		hints.put("restrictions", restrictionHints);
		hints.put("properties", propertyHints);
		return JsUtil.voToJson(hints);
	}

	// the values of a property found by its complete method, for the value the query text editor's cursor is in (search.js)
	public void loadQueryTextValueHints() {
		Long propertyId = WebUtil.getLongParamValue(GetParamNames.CRITERION_PROPERTY_ID);
		String query = WebUtil.getParamValue(GetParamNames.VALUE_QUERY);
		HashMap<String, Object> hints = new HashMap<String, Object>();
		hints.put("id", propertyId);
		hints.put("query", query);
		ArrayList<HashMap<String, Object>> valueHints = new ArrayList<HashMap<String, Object>>();
		CriterionPropertyVO propertyVO = propertyId == null || propertyVOsMap == null ? null : propertyVOsMap.get(propertyId);
		if (propertyVO != null) {
			try {
				Iterator<QueryTextValues.Value> it = QueryTextValues.lookup(WebUtil.getAuthentication(), propertyVO, query).iterator();
				while (it.hasNext()) {
					QueryTextValues.Value value = it.next();
					valueHints.add(queryTextHint(value.getName(), value.getKey()));
				}
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		hints.put("values", valueHints);
		PrimeFaces.current().ajax().addCallbackParam(JSValues.AJAX_QUERY_TEXT_VALUE_HINTS_BASE64.toString(), JsUtil.encodeBase64(JsUtil.voToJson(hints), false));
	}

	private static HashMap<String, Object> queryTextHint(String name, String key) {
		HashMap<String, Object> hint = new HashMap<String, Object>();
		hint.put("name", name);
		hint.put("key", key);
		return hint;
	}

	public void loadQueryText() {
		refreshQueryText();
	}

	private void refreshQueryText() {
		if (!QUERY_TEXT_FORMAT_JSON.equals(queryTextFormat)) {
			queryTextFormat = QUERY_TEXT_FORMAT_EXPRESSION;
		}
		try {
			String text = WebUtil.getServiceLocator().getSearchService().formatCriterionText(WebUtil.getAuthentication(), getDBModule(), getNewCriterions(),
					QUERY_TEXT_FORMAT_JSON.equals(queryTextFormat));
			queryText = text == null ? "" : text;
		} catch (ServiceException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		} catch (AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		}
	}

	public void setQueryText(String queryText) {
		this.queryText = queryText;
	}

	public void setQueryTextFormat(String queryTextFormat) {
		this.queryTextFormat = queryTextFormat;
	}

	public boolean isQueryTextBlank() {
		return CommonUtil.isEmptyString(queryText);
	}

	public String getQueryTextPrompt() {
		return buildQueryTextPrompt(null);
	}

	public void setQueryTextPrompt(String queryTextPrompt) {
	}

	public boolean isQueryTextGenerateEnabled() {
		SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean();
		return sessionScopeBean != null && sessionScopeBean.isExperimentalUser() && QueryTextAgent.isConfigured();
	}

	public void generateQueryText() {
		SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean();
		if (sessionScopeBean == null || !sessionScopeBean.isExperimentalUser()) {
			return;
		}
		if (!QueryTextAgent.isConfigured()) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, Labels.getStringLocalized("search_query_text_llm_not_configured"));
			return;
		}
		if (CommonUtil.isEmptyString(queryText)) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, Labels.getStringLocalized("search_query_text_llm_blank"));
			return;
		}
		if (isQueryTextRunning()) {
			return;
		}
		Integer maxCriterions = Integer.valueOf(Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS));
		// text that does not parse is a request in natural language, which goes on top of the generated query as a comment
		String naturalLanguageRequest = null;
		try {
			// a query with a syntax error is still a query to improve
			WebUtil.getServiceLocator().getSearchService().parseCriterionText(WebUtil.getAuthentication(), getDBModule(), queryText, false, maxCriterions);
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			naturalLanguageRequest = queryText;
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
			return;
		}
		QueryTextRun run = new QueryTextRun(naturalLanguageRequest);
		try {
			// the prompt needs the faces context, so it is built here and not in the worker thread.
			// the worker gets its own copy of the session auth, as the session bean hands out copies only
			QueryTextTools tools = new QueryTextTools(WebUtil.getAuthentication(), getDBModule(), maxCriterions,
					propertyVOsMap == null ? null : new ArrayList<CriterionPropertyVO>(propertyVOsMap.values()), QUERY_TEXT_FORMAT_JSON.equals(queryTextFormat));
			QueryTextAgent.start(buildQueryTextPrompt(tools), queryText, Labels.getStringLocalized("search_query_text_agent_continue"),
					Labels.getStringLocalized("search_query_text_agent_recheck"), tools, run);
		} catch (Exception e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, Labels.getMessageLocalized("search_query_text_llm_failed",
					e.getMessage() != null ? e.getMessage() : e.getClass().getName()));
			return;
		}
		queryTextRun = run;
		PrimeFaces.current().ajax().addCallbackParam(JSValues.AJAX_QUERY_TEXT_RUNNING.toString(), true);
	}

	public void pollQueryText() {
		QueryTextRun run = queryTextRun;
		if (run != null) {
			run.touch();
		}
		if (run != null && run.isRunning()) {
			return;
		}
		// also stops the poll when the run is gone, e.g. the view was rebuilt
		PrimeFaces requestContext = PrimeFaces.current();
		requestContext.ajax().addCallbackParam(JSValues.AJAX_QUERY_TEXT_DONE.toString(), true);
		if (run == null || !run.markApplied()) {
			return;
		}
		if (run.getStatus() == QueryTextRun.Status.FAILED) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, Labels.getMessageLocalized("search_query_text_llm_failed", run.getError()));
		} else if (run.getStatus() == QueryTextRun.Status.DONE) {
			// the page highlights Apply in query builder while a generated query waits in the editor
			requestContext.ajax().addCallbackParam(JSValues.AJAX_QUERY_TEXT_GENERATED.toString(), applyGeneratedQueryText(run));
			requestContext.ajax().update(QUERY_TEXT_EDITOR_CLIENT_ID);
		}
	}

	public void cancelQueryText() {
		QueryTextRun run = queryTextRun;
		if (run != null) {
			run.cancel();
		}
	}

	public boolean isQueryTextRunning() {
		return queryTextRun != null && queryTextRun.isRunning();
	}

	public boolean isQueryTextRunShown() {
		return queryTextRun != null;
	}

	public List<QueryTextStep> getQueryTextRunSteps() {
		return queryTextRun != null ? queryTextRun.getSteps() : new ArrayList<QueryTextStep>();
	}

	/**
	 * The question above the Query Agent editor, such as which probands the user is looking for.
	 */
	public String getQueryTextQuestion() {
		DBModule dbModule = getDBModule();
		return dbModule == null ? "" : Labels.getStringLocalized("search_query_text_question_" + dbModule.name().toLowerCase(Locale.ROOT));
	}

	/**
	 * The title, description and Note of a finished run, shown in a box below the steps; empty lines are left out.
	 */
	public List<String> getQueryTextRunSummary() {
		ArrayList<String> summary = new ArrayList<String>();
		QueryTextRun run = queryTextRun;
		if (run != null && run.getStatus() == QueryTextRun.Status.DONE) {
			if (!CommonUtil.isEmptyString(run.getTitle())) {
				summary.add(Labels.getStringLocalized("search_query_text_llm_title_heading") + " " + oneLine(run.getTitle()));
			}
			if (!CommonUtil.isEmptyString(run.getDescription())) {
				summary.add(Labels.getStringLocalized("search_query_text_llm_description_heading") + " " + oneLine(run.getDescription()));
			}
			if (!CommonUtil.isEmptyString(run.getNote())) {
				summary.add(Labels.getStringLocalized("search_query_text_llm_note_heading") + " " + oneLine(run.getNote()));
			}
		}
		return summary;
	}

	public String getQueryTextRunStatus() {
		if (queryTextRun == null) {
			return "";
		}
		long seconds = queryTextRun.getElapsedMillis() / 1000l;
		String elapsed = String.format("%d:%02d", seconds / 60l, seconds % 60l);
		switch (queryTextRun.getStatus()) {
			case RUNNING:
				return Labels.getMessageLocalized("search_query_text_generate_running", elapsed);
			case DONE:
				return Labels.getMessageLocalized("search_query_text_generate_done", elapsed);
			case CANCELLED:
				return Labels.getMessageLocalized("search_query_text_generate_cancelled", elapsed);
			default:
				return Labels.getMessageLocalized("search_query_text_generate_failed", elapsed);
		}
	}

	/**
	 * Puts the generated query into the editor. Returns false if the run gave no query, e.g. only a note.
	 */
	private boolean applyGeneratedQueryText(QueryTextRun run) {
		// the prompt makes the model validate its final query, so the last accepted text is the answer.
		// it was parsed by the agent already, which can take long when values are looked up by name
		QueryTextAnswer answer = run.getAnswer();
		String note = answer.getNote();
		// only a complete answer that is just a note (nothing resolved) drops the last accepted text,
		// an empty or cut off answer after a successful parseQuery still keeps it, also if the model then only added its note when asked to go on
		boolean noteOnly = CommonUtil.isEmptyString(answer.getQuery()) && !CommonUtil.isEmptyString(answer.getNote()) && !run.isTruncated() && !run.isContinued();
		boolean validated = !noteOnly && !CommonUtil.isEmptyString(run.getLastValidText()) && run.getLastValidCriterions() != null;
		String result = validated ? run.getLastValidText() : answer.getQuery();
		if (CommonUtil.isEmptyString(result)) {
			if (run.isTruncated()) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, Labels.getStringLocalized("search_query_text_llm_truncated"));
			} else if (!CommonUtil.isEmptyString(note)) {
				Messages.addMessage(FacesMessage.SEVERITY_WARN, note);
			} else {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, Labels.getStringLocalized("search_query_text_llm_empty"));
			}
			return false;
		}
		if (validated && CommonUtil.isEmptyString(answer.getQuery())) {
			// the model ended without its query, so the editor gets the last one that parsed, which may be a probe and not the query it meant
			Messages.addMessage(FacesMessage.SEVERITY_WARN, Labels.getStringLocalized("search_query_text_llm_last_checked"));
		} else if (validated && run.isAnswerUnchecked()) {
			// the model changed its query after the last check and did not check the changed one when asked
			Messages.addMessage(FacesMessage.SEVERITY_WARN, Labels.getStringLocalized("search_query_text_llm_unchecked"));
		}
		Integer maxCriterions = Integer.valueOf(Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS));
		queryText = result;
		try {
			Collection<CriterionInVO> parsed = validated ? run.getLastValidCriterions()
					: WebUtil.getServiceLocator().getSearchService().parseCriterionText(WebUtil.getAuthentication(), getDBModule(), queryText, true, maxCriterions);
			validated = true;
			if (parsed != null && !parsed.isEmpty()) {
				// print it like a query loaded from the builder, in the selected format
				ArrayList<CriterionInVO> criterions = new ArrayList<CriterionInVO>(parsed);
				normalizeCriterionPositions(criterions);
				String formatted = WebUtil.getServiceLocator().getSearchService().formatCriterionText(WebUtil.getAuthentication(), getDBModule(),
						new HashSet<CriterionInVO>(criterions), QUERY_TEXT_FORMAT_JSON.equals(queryTextFormat));
				if (!CommonUtil.isEmptyString(formatted)) {
					queryText = formatted;
				}
			}
		} catch (ServiceException e) {
			Messages.addMessage(FacesMessage.SEVERITY_WARN, Labels.getMessageLocalized("search_query_text_llm_invalid", e.getMessage()));
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		} catch (AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_WARN, Labels.getMessageLocalized("search_query_text_llm_invalid", e.getMessage()));
		}
		boolean json = QUERY_TEXT_FORMAT_JSON.equals(queryTextFormat);
		StringBuilder leadingComments = new StringBuilder();
		if (!CommonUtil.isEmptyString(run.getNaturalLanguageRequest())) {
			leadingComments.append(commentQueryTextSection("search_query_text_llm_request_heading", run.getNaturalLanguageRequest(), json));
		}
		// Apply in query builder takes the query title and description from these sections
		if (!CommonUtil.isEmptyString(answer.getTitle())) {
			leadingComments.append(commentQueryTextSection("search_query_text_llm_title_heading", oneLine(answer.getTitle()), json));
		}
		if (!CommonUtil.isEmptyString(answer.getDescription())) {
			leadingComments.append(commentQueryTextSection("search_query_text_llm_description_heading", oneLine(answer.getDescription()), json));
		}
		if (!CommonUtil.isEmptyString(note)) {
			Messages.addMessage(FacesMessage.SEVERITY_WARN, note);
			leadingComments.append(commentQueryTextSection("search_query_text_llm_note_heading", note, json));
		}
		if (leadingComments.length() > 0) {
			queryText = leadingComments.toString() + queryText;
		}
		if (!validated) {
			// after the comment lines are on top, so the line matches the editor
			markQueryTextErrorLine();
		}
		return true;
	}

	private static String oneLine(String text) {
		return text == null ? null : text.replaceAll("\\s+", " ").trim();
	}

	/**
	 * Takes the query title and description from the # Title: and # Description: comments of the editor text, as the query agent
	 * (heading, then the text indented below) or an external model (one line) writes them. Keeps the label and comment if the text has none.
	 */
	private void applyQueryTextTitle() {
		String title = oneLine(QueryTextAnswer.findTitle(queryText));
		if (!CommonUtil.isEmptyString(title)) {
			criteriaIn.setLabel(title.length() > QUERY_TEXT_TITLE_MAX_LENGTH ? title.substring(0, QUERY_TEXT_TITLE_MAX_LENGTH).trim() : title);
		}
		String description = oneLine(QueryTextAnswer.findDescription(queryText));
		if (!CommonUtil.isEmptyString(description)) {
			criteriaIn.setComment(description);
		}
	}

	/**
	 * A comment section: the heading on its own line, then each line of the text indented below it, e.g.
	 *
	 * <pre>
	 * # Title:
	 * #   Type 1 diabetics on a pump
	 * </pre>
	 */
	private static String commentQueryTextSection(String headingKey, String text, boolean json) {
		StringBuilder section = new StringBuilder(Labels.getStringLocalized(headingKey));
		String[] lines = text.trim().split("\r\n|\n|\r");
		for (int i = 0; i < lines.length; i++) {
			section.append('\n');
			if (lines[i].trim().length() > 0) {
				section.append(QueryTextAnswer.SECTION_INDENT);
				section.append(lines[i]);
			}
		}
		return commentQueryText(section.toString(), json);
	}

	/**
	 * Turns each line of the text into a comment of the query format: # for expressions, // for JSON. The parser skips both at the top.
	 */
	private static String commentQueryText(String text, boolean json) {
		String prefix = json ? "//" : "#";
		StringBuilder comment = new StringBuilder();
		String[] lines = text.trim().split("\r\n|\n|\r");
		for (int i = 0; i < lines.length; i++) {
			String line = lines[i].replaceAll("\\s+$", "");
			comment.append(prefix);
			if (line.length() > 0) {
				// the blank keeps a line such as #Diagnoses from reading as a property name
				comment.append(' ');
				comment.append(line);
			}
			comment.append('\n');
		}
		return comment.toString();
	}

	private String queryTextRootName() {
		DBModuleVO module = WebUtil.getDBModuleVO(getDBModule());
		if (module != null && !CommonUtil.isEmptyString(module.getName())) {
			return module.getName();
		}
		return queryTextModulePath(getDBModule());
	}

	private String buildQueryTextPrompt(QueryTextTools tools) {
		boolean agent = tools != null;
		String template;
		if (agent) {
			template = Labels.getStringLocalized("search_query_text_agent_prompt_template");
			if (!tools.hasLookupProperties()) {
				// the line on looking up property values names a tool that this search does not get
				template = template.replaceAll("(?m)^.*" + QueryTextTools.SEARCH_PROPERTY_VALUES + ".*\\R?", "");
			}
		} else {
			template = Settings.getString(SettingCodes.QUERY_TEXT_LLM_PROMPT_TEMPLATE, Bundle.SETTINGS, DefaultSettings.QUERY_TEXT_LLM_PROMPT_TEMPLATE);
			if (CommonUtil.isEmptyString(template)) {
				template = Labels.getStringLocalized("search_query_text_prompt_template");
			}
		}
		boolean json = QUERY_TEXT_FORMAT_JSON.equals(queryTextFormat);
		// collecting facets across inquiries, eCRF fields and proband list attributes only fits modules that can bind them,
		// and goes first as it holds placeholders itself
		String facets;
		if (findQueryTextProperty(QUERY_TEXT_INQUIRY_PROPERTY) != null || findQueryTextProperty(QUERY_TEXT_TAG_PROPERTY) != null
				|| findQueryTextProperty(QUERY_TEXT_ECRF_FIELD_PROPERTY) != null) {
			facets = Labels.getStringLocalized(agent ? "search_query_text_agent_prompt_facets" : "search_query_text_prompt_facets");
		} else {
			// without it, a model asked for conditions or measurements in e.g. the trial search keeps looking for fields that this search cannot compare
			facets = Labels.getStringLocalized(agent ? "search_query_text_agent_prompt_no_fields" : "search_query_text_prompt_no_fields");
		}
		if (!CommonUtil.isEmptyString(facets)) {
			// a properties value loses its leading blanks, so the first line gets the indent of the composition lines back
			if (!facets.startsWith(" ")) {
				facets = "  " + facets;
			}
			if (!facets.endsWith("\n")) {
				facets += "\n";
			}
		}
		String prompt = template.replace("{facets}", facets == null ? "" : facets);
		prompt = prompt.replace("{format}", json ? "json" : "expression");
		prompt = prompt.replace("{root}", queryTextRootName());
		prompt = prompt.replace("{article}", json ? "a" : "an");
		prompt = prompt.replace("{comment}", json ? "//" : "#");
		// the model does not know the date, which an age needs
		SimpleDateFormat todayFormat = new SimpleDateFormat("yyyy-MM-dd");
		todayFormat.setTimeZone(WebUtil.getTimeZone());
		prompt = prompt.replace("{today}", todayFormat.format(new Date()));
		prompt = prompt.replace("{commentHint}",
				Labels.getStringLocalized(json ? "search_query_text_prompt_comment_json" : "search_query_text_prompt_comment_expression"));
		prompt = prompt.replace("{ties}", indentQueryTextLines(queryTextTieSection(json)));
		prompt = prompt.replace("{properties}", indentQueryTextLines(queryTextPropertySection(json, agent)));
		if (agent) {
			prompt = prompt.replace("{fieldLists}", indentQueryTextLines(queryTextAgentFieldListSection(json)));
		} else {
			String apiBase = queryTextApiBase();
			prompt = prompt.replace("{fieldLists}", indentQueryTextLines(queryTextFieldListSection(json, apiBase)));
			prompt = prompt.replace("{parseUrl}", queryTextParseUrl(apiBase));
			prompt = prompt.replace("{facetUrl}", queryTextFacetUrl(apiBase));
			prompt = prompt.replace("{jwt}", queryTextJwt());
			prompt = prompt.replace("{currentQuery}", "{{CTSMS_CURRENT_QUERY}}");
		}
		return prompt;
	}

	private static String indentQueryTextLines(String text) {
		if (CommonUtil.isEmptyString(text)) {
			return "";
		}
		String[] lines = text.split("\n", -1);
		boolean trailingBreak = text.endsWith("\n");
		int last = lines.length;
		if (last > 0 && lines[last - 1].length() == 0) {
			last--;
		}
		StringBuilder indented = new StringBuilder();
		for (int i = 0; i < last; i++) {
			if (i > 0) {
				indented.append('\n');
			}
			indented.append("  ");
			String line = lines[i];
			if (line.endsWith("\r")) {
				line = line.substring(0, line.length() - 1);
			}
			indented.append(line);
		}
		if (trailingBreak && indented.length() > 0) {
			indented.append('\n');
		}
		return indented.toString();
	}

	private String queryTextFieldListSection(boolean json, String apiBase) {
		CriterionPropertyVO inquiry = findQueryTextProperty(QUERY_TEXT_INQUIRY_PROPERTY);
		CriterionPropertyVO tag = findQueryTextProperty(QUERY_TEXT_TAG_PROPERTY);
		CriterionPropertyVO ecrfField = findQueryTextProperty(QUERY_TEXT_ECRF_FIELD_PROPERTY);
		if (inquiry == null && tag == null && ecrfField == null) {
			return "";
		}
		StringBuilder section = new StringBuilder();
		section.append(Labels.getMessageLocalized("search_query_text_prompt_field_lists_intro",
				Labels.getStringLocalized("search_query_text_prompt_value_name"),
				Labels.getStringLocalized("search_query_text_prompt_value_id")));
		appendQueryTextFieldListLine(section, inquiry, json, apiBase + "/trial/{trialId}/list/inquiry?sort=false");
		appendQueryTextFieldListLine(section, tag, json, apiBase + "/trial/{trialId}/list/probandlistentrytag");
		appendQueryTextFieldListLine(section, ecrfField, json, apiBase + "/trial/{trialId}/list/ecrffield?sort=false");
		section.append('\n');
		section.append(Labels.getStringLocalized("search_query_text_prompt_trial_id"));
		section.append('\n');
		section.append(Labels.getMessageLocalized("search_query_text_prompt_trial_search", apiBase + "/trial"));
		section.append('\n');
		section.append(Labels.getStringLocalized("search_query_text_prompt_field_list_filter"));
		section.append('\n');
		section.append(Labels.getStringLocalized("search_query_text_prompt_input_fields"));
		section.append(": ");
		section.append(apiBase);
		section.append("/inputfield");
		section.append('\n');
		section.append(Labels.getMessageLocalized("search_query_text_prompt_input_field_usage", apiBase + "/inputfield/{fieldId}/list"));
		section.append('\n');
		return section.toString();
	}

	private String queryTextAgentFieldListSection(boolean json) {
		CriterionPropertyVO inquiry = findQueryTextProperty(QUERY_TEXT_INQUIRY_PROPERTY);
		CriterionPropertyVO tag = findQueryTextProperty(QUERY_TEXT_TAG_PROPERTY);
		CriterionPropertyVO ecrfField = findQueryTextProperty(QUERY_TEXT_ECRF_FIELD_PROPERTY);
		if (inquiry == null && tag == null && ecrfField == null) {
			return "";
		}
		StringBuilder section = new StringBuilder();
		section.append(Labels.getMessageLocalized("search_query_text_prompt_field_lists_intro",
				Labels.getStringLocalized("search_query_text_prompt_value_name"),
				Labels.getStringLocalized("search_query_text_prompt_value_id")));
		appendQueryTextFieldListLine(section, inquiry, json, QueryTextTools.SEARCH_TRIAL_INQUIRIES);
		appendQueryTextFieldListLine(section, tag, json, QueryTextTools.SEARCH_TRIAL_PROBAND_LIST_ATTRIBUTES);
		appendQueryTextFieldListLine(section, ecrfField, json, QueryTextTools.SEARCH_TRIAL_ECRF_FIELDS);
		section.append('\n');
		section.append(Labels.getStringLocalized("search_query_text_agent_prompt_trial_id"));
		section.append('\n');
		return section.toString();
	}

	private void appendQueryTextFieldListLine(StringBuilder section, CriterionPropertyVO propertyVO, boolean json, String source) {
		if (propertyVO == null) {
			return;
		}
		String name = queryTextPropertyName(propertyVO, json);
		section.append('\n');
		section.append(name);
		section.append(": ");
		section.append(source);
	}

	// a criterion property is identified by its name key (several can share a property path); JSON names it so
	private static String queryTextPropertyName(CriterionPropertyVO propertyVO, boolean json) {
		return json || CommonUtil.isEmptyString(propertyVO.getName()) ? propertyVO.getNameL10nKey() : propertyVO.getName();
	}

	private CriterionPropertyVO findQueryTextProperty(String nameL10nKey) {
		if (propertyVOsMap == null || nameL10nKey == null) {
			return null;
		}
		Iterator<CriterionPropertyVO> it = propertyVOsMap.values().iterator();
		while (it.hasNext()) {
			CriterionPropertyVO propertyVO = it.next();
			if (propertyVO != null && nameL10nKey.equals(propertyVO.getNameL10nKey())) {
				return propertyVO;
			}
		}
		return null;
	}

	private String queryTextParseUrl(String apiBase) {
		String module = queryTextModulePath(getDBModule());
		if (CommonUtil.isEmptyString(apiBase) || CommonUtil.isEmptyString(module)) {
			return "";
		}
		return apiBase + "/search/" + module + "/criteriontext";
	}

	private String queryTextFacetUrl(String apiBase) {
		String module = queryTextModulePath(getDBModule());
		if (CommonUtil.isEmptyString(apiBase) || CommonUtil.isEmptyString(module)) {
			return "";
		}
		// ends with the query string, which already selects the format of the prompt, so an LLM does not ask for JSON groups in an expression query
		return apiBase + "/search/" + module + "/facet" + (QUERY_TEXT_FORMAT_JSON.equals(queryTextFormat) ? "?json=true&" : "?");
	}

	private static String queryTextModulePath(DBModule module) {
		if (module == null || module.getValue() == null) {
			return "";
		}
		return module.getValue().replace("_", "");
	}

	private static String queryTextApiBase() {
		FacesContext context = FacesContext.getCurrentInstance();
		if (context == null || context.getExternalContext() == null) {
			return "";
		}
		Object requestObject = context.getExternalContext().getRequest();
		if (!(requestObject instanceof HttpServletRequest)) {
			return "";
		}
		HttpServletRequest request = (HttpServletRequest) requestObject;
		StringBuffer url = request.getRequestURL();
		String uri = request.getRequestURI();
		if (url == null || uri == null || url.length() < uri.length()) {
			return "";
		}
		String contextPath = request.getContextPath();
		if (contextPath == null) {
			contextPath = "";
		}
		return url.substring(0, url.length() - uri.length()) + contextPath + "/" + WebUtil.REST_API_PATH;
	}

	private static String queryTextJwt() {
		String jwt = WebUtil.issueQueryTextJwt();
		return jwt == null ? "" : jwt;
	}

	private String queryTextTieSection(boolean json) {
		StringBuilder section = new StringBuilder();
		if (ties == null || tieVOsMap == null) {
			return "";
		}
		Iterator<SelectItem> it = ties.iterator();
		while (it.hasNext()) {
			SelectItem item = it.next();
			CriterionTieVO tieVO = tieVOsMap.get(Long.valueOf(item.getValue().toString()));
			if (tieVO == null) {
				continue;
			}
			if (section.length() > 0) {
				section.append('\n');
			}
			if (json && tieVO.getTie() != null) {
				section.append(tieVO.getTie().name());
			} else if (!CommonUtil.isEmptyString(tieVO.getName())) {
				section.append(tieVO.getName());
			} else if (tieVO.getTie() != null) {
				section.append(tieVO.getTie().name());
			}
		}
		return section.toString();
	}

	private String queryTextPropertySection(boolean json, boolean agent) {
		StringBuilder section = new StringBuilder();
		if (properties == null || propertyVOsMap == null) {
			return "";
		}
		Iterator<SelectItem> it = properties.iterator();
		while (it.hasNext()) {
			SelectItem item = it.next();
			Long id = Long.valueOf(item.getValue().toString());
			CriterionPropertyVO propertyVO = propertyVOsMap.get(id);
			if (propertyVO == null) {
				continue;
			}
			if (section.length() > 0) {
				section.append('\n');
			}
			section.append(queryTextPropertyLine(propertyVO, json, agent));
		}
		return section.toString();
	}

	private String queryTextPropertyLine(CriterionPropertyVO propertyVO, boolean json, boolean agent) {
		String name = queryTextPropertyName(propertyVO, json);
		ArrayList<SelectItem> restrictions = restrictionsMap == null ? null : restrictionsMap.get(propertyVO.getId());
		ArrayList<String> operators = new ArrayList<String>();
		HashSet<String> seen = new HashSet<String>();
		boolean needsValue = false;
		if (restrictions != null) {
			Iterator<SelectItem> it = restrictions.iterator();
			while (it.hasNext()) {
				SelectItem item = it.next();
				Long restrictionId = Long.valueOf(item.getValue().toString());
				org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction = restrictionVOsMap == null ? null : restrictionVOsMap.get(restrictionId);
				boolean unary = restriction != null && CommonUtil.isUnaryCriterionRestriction(restriction);
				if (!unary) {
					needsValue = true;
				}
				String token = json && restriction != null ? restriction.name() : item.getLabel();
				if (unary) {
					token = token + " (" + Labels.getStringLocalized("search_query_text_prompt_value_none") + ")";
				}
				if (!json && !seen.add(token)) {
					continue;
				}
				operators.add(token);
			}
		}
		StringBuilder line = new StringBuilder();
		line.append(name);
		line.append(" | ");
		line.append(joinQueryTextTokens(operators));
		line.append(" | ");
		line.append(queryTextValueDescription(propertyVO, json, needsValue));
		if (agent && needsValue && QueryTextValues.isLookup(propertyVO)) {
			line.append(' ');
			line.append(Labels.getMessageLocalized("search_query_text_agent_prompt_value_lookup", QueryTextTools.SEARCH_PROPERTY_VALUES));
		}
		return line.toString();
	}

	private String queryTextValueDescription(CriterionPropertyVO propertyVO, boolean json, boolean needsValue) {
		if (!needsValue || CriterionValueType.NONE.equals(propertyVO.getValueType())) {
			return Labels.getStringLocalized("search_query_text_prompt_value_none");
		}
		ArrayList<String[]> options = promptOptionMap == null ? null : promptOptionMap.get(propertyVO.getId());
		boolean namedEntity = WebUtil.testPicker(propertyVO)
				|| (!CommonUtil.isEmptyString(propertyVO.getEntityName()) && !CommonUtil.isEnumerationClass(propertyVO.getEntityName()));
		if ((options == null || options.isEmpty()) && namedEntity) {
			return (json ? queryTextValueField(propertyVO.getValueType()) + " " : "")
					+ Labels.getStringLocalized(json ? "search_query_text_prompt_value_id" : "search_query_text_prompt_value_name");
		}
		if (options != null && !options.isEmpty()) {
			ArrayList<String> tokens = new ArrayList<String>(options.size());
			for (int i = 0; i < options.size(); i++) {
				String[] option = options.get(i);
				tokens.add(json ? option[1] : option[0]);
			}
			String listed = joinQueryTextTokens(tokens);
			if (json) {
				return queryTextValueField(propertyVO.getValueType()) + " " + listed;
			}
			return listed;
		}
		String hint = queryTextScalarHint(propertyVO);
		if (json) {
			return queryTextValueField(propertyVO.getValueType()) + " " + hint;
		}
		return hint;
	}

	private String queryTextScalarHint(CriterionPropertyVO propertyVO) {
		CriterionValueType type = propertyVO.getValueType();
		String hint = queryTextScalarTypeHint(type);
		// an encrypted value, such as a proband's date of birth, compares only exactly: no ranges, so the model does not try > or like
		if (type != null && type.name().endsWith("_HASH")) {
			hint = hint + " (" + Labels.getStringLocalized(isQueryTextLike(propertyVO) ? "search_query_text_prompt_value_hash_like" : "search_query_text_prompt_value_hash") + ")";
		}
		return hint;
	}

	// the like operators of an encrypted text compare the hashes of the value and of its parts, so they take no wildcards
	private boolean isQueryTextLike(CriterionPropertyVO propertyVO) {
		ArrayList<SelectItem> restrictions = restrictionsMap == null ? null : restrictionsMap.get(propertyVO.getId());
		if (restrictions == null || restrictionVOsMap == null) {
			return false;
		}
		Iterator<SelectItem> it = restrictions.iterator();
		while (it.hasNext()) {
			org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction = restrictionVOsMap.get(Long.valueOf(it.next().getValue().toString()));
			if (org.phoenixctms.ctsms.enumeration.CriterionRestriction.LIKE.equals(restriction)
					|| org.phoenixctms.ctsms.enumeration.CriterionRestriction.ILIKE.equals(restriction)) {
				return true;
			}
		}
		return false;
	}

	private String queryTextScalarTypeHint(CriterionValueType type) {
		if (type == null) {
			return Labels.getStringLocalized("search_query_text_prompt_value_text");
		}
		switch (type) {
			case BOOLEAN:
			case BOOLEAN_HASH:
				return Labels.getStringLocalized("search_query_text_prompt_value_boolean");
			case LONG:
			case LONG_HASH:
				return Labels.getStringLocalized("search_query_text_prompt_value_number");
			case FLOAT:
			case FLOAT_HASH:
				return Labels.getStringLocalized("search_query_text_prompt_value_decimal");
			case DATE:
			case DATE_HASH:
				return queryTextPatternHint("search_query_text_prompt_value_date");
			case TIME:
			case TIME_HASH:
				return queryTextPatternHint("search_query_text_prompt_value_time");
			case TIMESTAMP:
			case TIMESTAMP_HASH:
				return queryTextPatternHint("search_query_text_prompt_value_timestamp");
			default:
				return Labels.getStringLocalized("search_query_text_prompt_value_text");
		}
	}

	private static String queryTextPatternHint(String labelKey) {
		String hint = Labels.getStringLocalized(labelKey);
		String pattern = WebUtil.getDateFormat();
		if (CommonUtil.isEmptyString(pattern)) {
			return hint;
		}
		return hint + " (" + pattern + ")";
	}

	private static String queryTextValueField(CriterionValueType type) {
		if (type == null) {
			return "stringValue";
		}
		switch (type) {
			case BOOLEAN:
			case BOOLEAN_HASH:
				return "booleanValue";
			case LONG:
			case LONG_HASH:
				return "longValue";
			case FLOAT:
			case FLOAT_HASH:
				return "floatValue";
			case DATE:
			case DATE_HASH:
				return "dateValue";
			case TIME:
			case TIME_HASH:
				return "timeValue";
			case TIMESTAMP:
			case TIMESTAMP_HASH:
				return "timestampValue";
			default:
				return "stringValue";
		}
	}

	private static String joinQueryTextTokens(List<String> tokens) {
		StringBuilder joined = new StringBuilder();
		if (tokens == null) {
			return "";
		}
		for (int i = 0; i < tokens.size(); i++) {
			String token = tokens.get(i);
			if (token == null || token.trim().length() == 0) {
				continue;
			}
			if (joined.length() > 0) {
				joined.append(", ");
			}
			joined.append(token.trim());
		}
		return joined.toString();
	}

}
