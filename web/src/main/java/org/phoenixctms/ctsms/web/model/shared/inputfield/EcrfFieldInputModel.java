package org.phoenixctms.ctsms.web.model.shared.inputfield;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.ECRFFieldOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusEntryOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusTypeVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueInVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueJsonVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValuesOutVO;
import org.phoenixctms.ctsms.vo.FileContentInVO;
import org.phoenixctms.ctsms.vo.FileContentOutVO;
import org.phoenixctms.ctsms.vo.FileOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.web.adapt.EcrfFieldValueInVOStringAdapter;
import org.phoenixctms.ctsms.web.model.shared.EcrfFieldValueBean;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;

public class EcrfFieldInputModel extends InputModel {

	protected ECRFFieldValueInVO ecrfFieldValue;
	protected ECRFFieldOutVO ecrfField;
	protected Long visitId;
	private String modifiedAnnotation;
	private boolean unlockValue;
	// row colours of the issue states, like the flag icons: open (red), updated (orange), proposed resolution (blue), resolved (green)
	private final static String FIELD_STATUS_OPEN_STYLECLASS = "ctsms-inputfield-status-open";
	private final static String FIELD_STATUS_UPDATED_STYLECLASS = "ctsms-inputfield-status-updated";
	private final static String FIELD_STATUS_PROPOSED_STYLECLASS = "ctsms-inputfield-status-proposed";
	private final static String FIELD_STATUS_RESOLVED_STYLECLASS = "ctsms-inputfield-status-resolved";
	private String fieldStatusStyleClass;
	private ECRFFieldStatusEntryOutVO lastUnresolvedFieldStatusEntry;
	private EcrfFieldValueBean ecrfFieldValueBean;

	public EcrfFieldInputModel(ECRFFieldValueInVO ecrfFieldValue) {
		super();
		unlockValue = false;
		fieldStatusStyleClass = null;
		lastUnresolvedFieldStatusEntry = null;
		setEcrfFieldValue(ecrfFieldValue);
	}

	@Override
	public void applyPresets() {
		if (ecrfFieldValue != null && inputField != null && ecrfField != null) {
			ecrfFieldValue.setBooleanValue(inputField.getBooleanPreset());
			ecrfFieldValue.setDateValue(inputField.getDatePreset());
			ecrfFieldValue.setTimeValue(inputField.getTimePreset());
			ecrfFieldValue.setFloatValue(inputField.getFloatPreset());
			ecrfFieldValue.setUnitId(getPresetUnitId());
			ecrfFieldValue.setLongValue(inputField.getLongPreset());
			ecrfFieldValue.setTimestampValue(inputField.getTimestampPreset());
			ecrfFieldValue.setInkValues(null);
			ecrfFieldValue.setFileValueId(null);
			ecrfFieldValue.setFileValue(null);
			ecrfFieldValue.setReasonForChange(ecrfFieldValue.getId() == null || !ecrfField.getAuditTrail() ? null
					: Messages
							.getString(MessageCodes.ECRF_FIELD_VALUE_REASON_FOR_CHANGE_PRESET));
			ecrfFieldValue.getSelectionValueIds().clear();
			ecrfFieldValue.setTextValue(inputField.getTextPreset());
			Iterator<InputFieldSelectionSetValueOutVO> it = inputField.getSelectionSetValues().iterator();
			while (it.hasNext()) {
				InputFieldSelectionSetValueOutVO selectionValue = it.next();
				if (selectionValue.isPreset()) {
					ecrfFieldValue.getSelectionValueIds().add(selectionValue.getId());
				}
			}
		}
	}

	@Override
	protected Object check() {
		return null;
	}

	@Override
	public boolean getBooleanValue() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getBooleanValue();
	}

	@Override
	public String getComment() {
		if (ecrfField != null) {
			return ecrfField.getComment();
		}
		return null;
	}

	@Override
	public Date getDateValue() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getDateValue();
	}

	public Long getEcrfFieldId() {
		if (ecrfField != null) {
			return ecrfField.getId();
		}
		return null;
	}

	public Long getVisitId() {
		return visitId;
	}

	@Override
	protected Object getDraftValue() {
		return getEcrfFieldValue();
	}

	public ECRFFieldValueInVO getEcrfFieldValue() {
		return ecrfFieldValue;
	}

	@Override
	protected String getFieldStyleClass() {
		return fieldStatusStyleClass;
	}

	@Override
	public Double getFloatValue() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getFloatValue();
	}

	@Override
	protected FileContentInVO getFileValue() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getFileValue();
	}

	@Override
	protected void setFileValue(FileContentInVO value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setFileValue(value);
		}
	}

	@Override
	protected Long getFileValueId() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getFileValueId();
	}

	@Override
	protected void setFileValueId(Long value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setFileValueId(value);
		}
	}

	@Override
	protected FileOutVO loadFileValueVO() throws AuthenticationException, AuthorisationException, ServiceException {
		if (ecrfFieldValue != null && ecrfFieldValue.getId() != null) {
			return WebUtil.getServiceLocator().getTrialService().getEcrfFieldValueById(WebUtil.getAuthentication(), ecrfFieldValue.getId()).getFileValue();
		}
		return null;
	}

	@Override
	protected FileContentOutVO loadFileValueContent() throws AuthenticationException, AuthorisationException, ServiceException {
		if (ecrfFieldValue != null && ecrfFieldValue.getId() != null) {
			return WebUtil.getServiceLocator().getTrialService().getEcrfFieldValueFileContent(WebUtil.getAuthentication(), ecrfFieldValue.getId());
		}
		return null;
	}

	@Override
	public String getInkValue() throws UnsupportedEncodingException {
		return ecrfFieldValue == null ? null : CommonUtil.inkValueToString(ecrfFieldValue.getInkValues());
	}

	@Override
	public String getJsOutputExpression() {
		if (ecrfField != null) {
			return ecrfField.getJsOutputExpression();
		}
		return "";
	}

	@Override
	public String getJsValueExpression() {
		if (ecrfField != null) {
			return ecrfField.getJsValueExpression();
		}
		return "";
	}

	@Override
	public String getJsVariableName() {
		if (ecrfField != null) {
			return ecrfField.getJsVariableName();
		}
		return "";
	}

	@Override
	public Long getLongValue() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getLongValue();
	}

	@Override
	public String getModifiedAnnotation() {
		return modifiedAnnotation;
	}

	@Override
	public String getName() {
		if (ecrfFieldValue != null && ecrfField != null && inputField != null) {
			if (ecrfFieldValue.getId() != null) {
				return Messages.getMessage(MessageCodes.ECRF_FIELD_VALUE_INPUT_TITLE, Long.toString(ecrfField.getPosition()), super.getName(), getValueString());
			} else {
				return Messages.getMessage(MessageCodes.NEW_ECRF_FIELD_VALUE_INPUT_TITLE, Long.toString(ecrfField.getPosition()), super.getName());
			}
		}
		return null;
	}

	@Override
	public String getOutputId() {
		StringBuilder sb = new StringBuilder(JSValues.INPUT_FIELD_OUTPUT_ID_PREFIX.toString());
		sb.append(getEcrfFieldId());
		if (isSeries()) {
			sb.append(JSValues.INPUT_FIELD_OUTPUT_ID_INDEX_SEPARATOR.toString());
			sb.append(getSeriesIndex());
		}
		return sb.toString();
	}

	public Long getPosition() {
		if (ecrfField != null) {
			return ecrfField.getPosition();
		}
		return null;
	}

	@Override
	public String getReasonForChange() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getReasonForChange();
	}

	@Override
	public Long getSelectionValueId() {
		if (ecrfFieldValue != null) {
			Collection<Long> selectionValueIds = ecrfFieldValue.getSelectionValueIds();
			if (selectionValueIds != null && selectionValueIds.size() > 0) {
				return selectionValueIds.iterator().next();
			}
		}
		return null;
	}

	@Override
	public List<String> getSelectionValueIds() {
		ArrayList<String> result;
		if (ecrfFieldValue != null) {
			Collection<Long> selectionValueIds = ecrfFieldValue.getSelectionValueIds();
			result = new ArrayList<String>(selectionValueIds.size());
			Iterator<Long> it = selectionValueIds.iterator();
			while (it.hasNext()) {
				result.add(it.next().toString());
			}
		} else {
			result = new ArrayList<String>();
		}
		return result;
	}

	@Override
	public Long getSeriesIndex() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getIndex();
	}

	@Override
	public String getStatusComment() {
		return lastUnresolvedFieldStatusEntry != null && !CommonUtil.isEmptyString(lastUnresolvedFieldStatusEntry.getComment())
				&& Settings.getBoolean(SettingCodes.SHOW_LAST_UNRESOLVED_FIELD_STATUS, Bundle.SETTINGS, DefaultSettings.SHOW_LAST_UNRESOLVED_FIELD_STATUS)
						? Messages.getMessage(MessageCodes.ECRF_FIELD_VALUE_INPUT_STATUS_COMMENT, lastUnresolvedFieldStatusEntry.getStatus().getName(),
								lastUnresolvedFieldStatusEntry.getComment())
						: null;
	}

	@Override
	public String getTextValue() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getTextValue();
	}

	@Override
	public Date getTimestampValue() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getTimestampValue();
	}

	@Override
	public Date getTimeValue() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getTimeValue();
	}
	//	@Override
	//	public String getUniqueName() {
	//		if (ecrfField != null) {
	//			return ecrfField.getUniqueName();
	//		}
	//		return null;
	//	}

	@Override
	public String getValueString() {
		return (new EcrfFieldValueInVOStringAdapter(Settings.getInt(SettingCodes.INPUT_MODEL_VALUE_TEXT_CLIP_MAX_LENGTH, Bundle.SETTINGS,
				DefaultSettings.INPUT_MODEL_VALUE_TEXT_CLIP_MAX_LENGTH))).toString(inputField, ecrfFieldValue);
	}

	@Override
	protected Long getVersion() {
		return ecrfFieldValue != null ? ecrfFieldValue.getVersion() : null;
	}

	@Override
	public String getWidgetVar() {
		StringBuilder sb = new StringBuilder(JSValues.INPUT_FIELD_WIDGET_VAR_PREFIX.toString());
		sb.append(getEcrfFieldId());
		if (isSeries()) {
			sb.append(JSValues.INPUT_FIELD_WIDGET_VAR_INDEX_SEPARATOR.toString());
			sb.append(getSeriesIndex());
		}
		return sb.toString();
	}

	@Override
	public boolean isAuditTrail() {
		return true;
	}

	@Override
	public boolean isBooleanValue() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getBooleanValue();
	}

	@Override
	public boolean isCollapsed() {
		return !((ecrfFieldValue != null && ecrfFieldValue.getId() != null) || isError());
	}

	@Override
	public boolean isCreated() {
		return ecrfFieldValue != null && ecrfFieldValue.getId() != null;
	}

	@Override
	public boolean isDeferredDelete() {
		if (ecrfField != null) {
			return ecrfField.getDeferredDelete() || super.isDeferredDelete();
		}
		return super.isDeferredDelete();
	}

	@Override
	public boolean isDisabled() {
		if (ecrfField != null) {
			return ecrfField.getDisabled() || ecrfField.getEcrf().getDisabled();
		}
		return false;
	}

	@Override
	public boolean isEditable() {
		if (ecrfField != null) {
			return !ecrfField.getEcrf().getDisabled();
		}
		return true;
	}

	@Override
	public boolean isDummy() {
		return false;
	}

	@Override
	public boolean isJsVariable() {
		if (ecrfField != null) {
			return !CommonUtil.isEmptyString(ecrfField.getJsVariableName());
		}
		return false;
	}

	@Override
	public boolean isOptional() {
		if (ecrfField != null) {
			return ecrfField.getOptional();
		}
		return false;
	}

	@Override
	public boolean isReasonForChangeRequired() {
		return ecrfField == null ? false : isCreated() && ecrfField.isAuditTrail() && ecrfField.getReasonForChangeRequired();
	}

	@Override
	public boolean isSeries() {
		if (ecrfField != null) {
			return ecrfField.getSeries();
		}
		return false;
	}

	@Override
	public boolean isShowToolbar() {
		return true;
	}

	public boolean isUnlockValue() {
		return unlockValue;
	}

	@Override
	public Object load() {
		if (ecrfFieldValue != null) {
			setErrorMessage(null);
			// the issue state (row colour, unlocked input) is replaced only by a result: a refused save keeps it
			try {
				ECRFFieldValuesOutVO values = WebUtil.getServiceLocator().getTrialService()
						.getEcrfFieldValue(WebUtil.getAuthentication(), ecrfFieldValue.getListEntryId(), ecrfFieldValue.getVisitId(), ecrfFieldValue.getRepeatIndex(), ecrfFieldValue.getEcrfFieldId(),
								ecrfFieldValue.getIndex());
				ECRFFieldValueOutVO out = values.getPageValues().iterator().next();
				EcrfFieldValueBean.copyEcrfFieldValueOutToIn(ecrfFieldValue, out);
				ECRFFieldValueInVO savedValue = new ECRFFieldValueInVO();
				EcrfFieldValueBean.copyEcrfFieldValueOutToIn(savedValue, out);
				setSavedValue(savedValue);
				setLastFieldStatus(out);
				setModifiedAnnotation(out);
				return values.getJsValues();
			} catch (NoSuchElementException | ServiceException | AuthorisationException | IllegalArgumentException e) {
				setErrorMessage(e.getMessage());
			} catch (AuthenticationException e) {
				setErrorMessage(e.getMessage());
				WebUtil.publishException(e);
			}
		}
		return null;
	}

	@Override
	public Object reset() {
		setErrorMessage(null);
		applyPresets();
		if (isJsVariable()) {
			ECRFFieldValueJsonVO out = new ECRFFieldValueJsonVO();
			CommonUtil.copyEcrfFieldValueInToJson(out, ecrfFieldValue, ecrfField, visitId);
			return out;
		}
		return null;
	}

	public void sanitizeReasonForChange() {
		if (ecrfFieldValue != null && CommonUtil.isEmptyString(ecrfFieldValue.getReasonForChange())) {
			ecrfFieldValue.setReasonForChange(null);
		}
	}

	@Override
	public void setBooleanValue(boolean value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setBooleanValue(value);
		}
	}

	@Override
	public void setDateValue(Date value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setDateValue(value);
		}
	}

	public void setEcrfFieldValue(ECRFFieldValueInVO ecrfFieldValue) {
		this.ecrfFieldValue = ecrfFieldValue;
		ecrfField = null;
		visitId = null;
		setField(null);
		if (ecrfFieldValue != null) {
			ecrfField = WebUtil.getEcrfField(ecrfFieldValue.getEcrfFieldId());
			visitId = ecrfFieldValue.getVisitId();
			if (ecrfField != null) {
				setField(ecrfField.getField());
			}
		}
	}

	@Override
	protected void setErrorMessageFromServiceException(Object data, String exceptionMessage) {
		HashMap<Long, HashMap<Long, String>> errorMessagesMap;
		try {
			errorMessagesMap = (HashMap<Long, HashMap<Long, String>>) data;
		} catch (ClassCastException e) {
			errorMessagesMap = null;
		}
		if (errorMessagesMap != null && errorMessagesMap.size() > 0) {
			HashMap<Long, String> indexErrorMessagesMap = errorMessagesMap.get(getEcrfFieldId());
			String errorMessage = null;
			if (indexErrorMessagesMap != null) {
				errorMessage = indexErrorMessagesMap.get(getSeriesIndex());
			}
			setErrorMessage(errorMessage != null && errorMessage.length() > 0 ? errorMessage : exceptionMessage);
		} else {
			setErrorMessage(exceptionMessage); // refused for another reason than the value
		}
	}

	@Override
	public Long getUnitId() {
		return ecrfFieldValue == null ? null : ecrfFieldValue.getUnitId();
	}

	@Override
	public void setUnitId(Long value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setUnitId(value);
		}
	}

	@Override
	public void setFloatValue(Double value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setFloatValue(value);
		}
	}

	@Override
	public void setInkValue(String value) throws UnsupportedEncodingException {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setInkValues(CommonUtil.stringToInkValue(value));
		}
	}

	public void setLastFieldStatus(ECRFFieldValueOutVO out) {
		unlockValue = false;
		fieldStatusStyleClass = null;
		lastUnresolvedFieldStatusEntry = null;
		if (out != null) {
			lastUnresolvedFieldStatusEntry = out.getLastUnresolvedFieldStatusEntry();
			boolean initial = false;
			boolean updated = false;
			boolean proposed = false;
			boolean resolved = false;
			Iterator<ECRFFieldStatusTypeVO> it = out.getLastFieldStatuses().iterator();
			while (it.hasNext()) {
				ECRFFieldStatusTypeVO lastStatus = it.next();
				if (lastStatus.isInitial() && !lastStatus.isResolved()) {
					initial = true;
				}
				if (lastStatus.isUpdated()) {
					updated = true;
				}
				if (lastStatus.isProposed()) {
					proposed = true;
				}
				if (lastStatus.isResolved()) {
					resolved = true;
				}
				unlockValue |= lastStatus.getUnlockValue();
			}
			if (initial) {
				fieldStatusStyleClass = FIELD_STATUS_OPEN_STYLECLASS;
			} else if (updated) {
				fieldStatusStyleClass = FIELD_STATUS_UPDATED_STYLECLASS;
			} else if (proposed) {
				fieldStatusStyleClass = FIELD_STATUS_PROPOSED_STYLECLASS;
			} else if (resolved) {
				fieldStatusStyleClass = FIELD_STATUS_RESOLVED_STYLECLASS;
			}
		}
	}

	@Override
	public void setLongValue(Long value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setLongValue(value);
		}
	}

	public void setModifiedAnnotation(ECRFFieldValueOutVO out) {
		if (out != null && out.getId() != null) {
			modifiedAnnotation = WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
		} else {
			modifiedAnnotation = "";
		}
	}

	@Override
	public void setReasonForChange(String reasonForChange) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setReasonForChange(reasonForChange);
		}
	}

	@Override
	public void setSelectionValueId(Long value) {
		if (ecrfFieldValue != null) {
			ArrayList<Long> selectionValueIds;
			if (value != null) {
				selectionValueIds = new ArrayList<Long>(1);
				selectionValueIds.add(value);
			} else {
				selectionValueIds = new ArrayList<Long>();
			}
			ecrfFieldValue.setSelectionValueIds(selectionValueIds);
		}
	}

	@Override
	public void setSelectionValueIds(List<String> value) {
		if (ecrfFieldValue != null) {
			ArrayList<Long> selectionValueIds;
			if (value != null && value.size() > 0) {
				selectionValueIds = new ArrayList<Long>(value.size());
				Iterator<String> it = value.iterator();
				while (it.hasNext()) {
					Long id = WebUtil.stringToLong(it.next());
					if (id != null) {
						selectionValueIds.add(id);
					}
				}
			} else {
				selectionValueIds = new ArrayList<Long>();
			}
			ecrfFieldValue.setSelectionValueIds(selectionValueIds);
		}
	}

	@Override
	public void setTextValue(String value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setTextValue(value);
		}
	}

	@Override
	public void setTimestampValue(Date value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setTimestampValue(value);
		}
	}

	@Override
	public void setTimeValue(Date value) {
		if (ecrfFieldValue != null) {
			ecrfFieldValue.setTimeValue(value);
		}
	}

	public void setEcrfFieldValueBean(EcrfFieldValueBean ecrfFieldValueBean) {
		this.ecrfFieldValueBean = ecrfFieldValueBean;
	}

	@Override
	public Object update() {
		return update(false);
	}

	@Override
	public Object forceUpdate() {
		return update(true);
	}

	private Object update(boolean force) {
		if (ecrfFieldValue != null) {
			setErrorMessage(null);
			// the issue state (row colour, unlocked input) is replaced only by a result: a refused save keeps it
			sanitizeReasonForChange();
			HashSet<ECRFFieldValueInVO> ecrfFieldValues = new HashSet<ECRFFieldValueInVO>(1);
			ecrfFieldValues.add(ecrfFieldValue);
			try {
				ECRFFieldValuesOutVO values = WebUtil.getServiceLocator().getTrialService()
						.setEcrfFieldValues(WebUtil.getAuthentication(), ecrfFieldValues, ecrfFieldValueBean != null ? ecrfFieldValueBean.getEcrfStatusEntryId() : null, null, force,
								null, null);
				if (ecrfFieldValueBean != null) {
					ecrfFieldValueBean.setEcrfStatusEntryId(values.getEcrfStatusEntryId());
				}
				ECRFFieldValueOutVO out = values.getPageValues().iterator().next();
				EcrfFieldValueBean.copyEcrfFieldValueOutToIn(ecrfFieldValue, out);
				ECRFFieldValueInVO savedValue = new ECRFFieldValueInVO();
				EcrfFieldValueBean.copyEcrfFieldValueOutToIn(savedValue, out);
				setSavedValue(savedValue);
				setLastFieldStatus(out);
				setModifiedAnnotation(out);
				return values.getJsValues();
			} catch (NoSuchElementException | AuthorisationException | IllegalArgumentException e) {
				setErrorMessage(e.getMessage());
			} catch (ServiceException e) {
				setErrorMessageFromServiceException(e.getData(), e.getMessage());
			} catch (AuthenticationException e) {
				setErrorMessage(e.getMessage());
				WebUtil.publishException(e);
			}
		}
		return null;
	}

	@Override
	protected String getInputTitle() {
		if (ecrfField != null) {
			return ecrfField.getTitle();
		}
		return null;
	}

	@Override
	protected String getInputExternalId() {
		if (ecrfField != null) {
			return ecrfField.getExternalId();
		}
		return null;
	}
}
