package org.phoenixctms.ctsms.web.model.inputfield;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldUnitInVO;
import org.phoenixctms.ctsms.vo.InputFieldUnitOutVO;
import org.phoenixctms.ctsms.web.component.datatable.DataTable;
import org.phoenixctms.ctsms.web.model.IDVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.model.shared.inputfield.InputFieldOutVOConfig;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.context.RequestContext;

@ManagedBean
@ViewScoped
public class InputFieldUnitBean extends ManagedBeanBase {

	public static void copyUnitOutToIn(InputFieldUnitInVO in, InputFieldUnitOutVO out) {
		if (in != null && out != null) {
			InputFieldOutVO fieldVO = out.getField();
			in.setFieldId(fieldVO == null ? null : fieldVO.getId());
			in.setId(out.getId());
			in.setLocalized(out.getLocalized());
			in.setName(out.getNameL10nKey());
			in.setPreset(out.getPreset());
			in.setValue(out.getValue());
			in.setPosition(out.getPosition());
			in.setLongLowerLimit(out.getLongLowerLimit());
			in.setLongUpperLimit(out.getLongUpperLimit());
			in.setFloatLowerLimit(out.getFloatLowerLimit());
			in.setFloatUpperLimit(out.getFloatUpperLimit());
			in.setValidationErrorMsg(out.getValidationErrorMsgL10nKey());
			in.setVersion(out.getVersion());
		}
	}

	private static Long getNextPosition(Long inputFieldId) {
		long position = CommonUtil.LIST_INITIAL_POSITION;
		if (inputFieldId != null) {
			try {
				for (InputFieldUnitOutVO unit : WebUtil.getServiceLocator().getInputFieldService().getUnitList(WebUtil.getAuthentication(), inputFieldId, null, null)) {
					position = Math.max(position, unit.getPosition() + 1L);
				}
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return position;
	}

	public static void initUnitDefaultValues(InputFieldUnitInVO in, Long inputFieldId) {
		if (in != null) {
			in.setFieldId(inputFieldId);
			in.setId(null);
			in.setPreset(false);
			in.setVersion(null);
			in.setLocalized(Settings.getBoolean(SettingCodes.INPUT_FIELD_UNIT_LOCALIZED_PRESET, Bundle.SETTINGS,
					DefaultSettings.INPUT_FIELD_UNIT_LOCALIZED_PRESET));
			in.setName(null);
			in.setValue(null);
			in.setPosition(getNextPosition(inputFieldId));
			in.setLongLowerLimit(null);
			in.setLongUpperLimit(null);
			in.setFloatLowerLimit(null);
			in.setFloatUpperLimit(null);
			in.setValidationErrorMsg(null);
		}
	}

	private InputFieldUnitInVO in;
	private InputFieldUnitOutVO out;
	private Long inputFieldId;
	private InputFieldOutVO inputField;
	private InputFieldOutVOConfig config;
	private InputFieldUnitLazyModel unitModel;
	private String deferredDeleteReason;

	public InputFieldUnitBean() {
		super();
		config = new InputFieldOutVOConfig();
		unitModel = new InputFieldUnitLazyModel();
	}

	@Override
	public String addAction() {
		InputFieldUnitInVO backup = new InputFieldUnitInVO(in);
		in.setId(null);
		in.setVersion(null);
		sanitizeInVals();
		try {
			out = WebUtil.getServiceLocator().getInputFieldService().addUnit(WebUtil.getAuthentication(), in);
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.ADD_OPERATION_SUCCESSFUL);
			WebUtil.addMissingPdfGlyphsMessage(out.getMissingPdfGlyphs());
			return ADD_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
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
		RequestContext requestContext = WebUtil.appendRequestContextCallbackTabTitleArgs(null, JSValues.AJAX_INPUT_FIELD_UNIT_TAB_TITLE_BASE64,
				JSValues.AJAX_INPUT_FIELD_UNIT_COUNT, MessageCodes.INPUT_FIELD_UNITS_TAB_TITLE, MessageCodes.INPUT_FIELD_UNITS_TAB_TITLE_WITH_COUNT, new Long(
						unitModel.getRowCount()));
		if (operationSuccess && in.getFieldId() != null) {
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_INPUT_FIELD_JOURNAL_TAB_TITLE_BASE64, JSValues.AJAX_INPUT_FIELD_JOURNAL_ENTRY_COUNT,
					MessageCodes.INPUT_FIELD_JOURNAL_TAB_TITLE, MessageCodes.INPUT_FIELD_JOURNAL_TAB_TITLE_WITH_COUNT,
					WebUtil.getJournalCountSafe(JournalModule.INPUT_FIELD_JOURNAL, in.getFieldId()));
		}
	}

	@Override
	protected String changeAction(Long id) {
		DataTable.clearFilters("unit_list");
		out = null;
		this.inputFieldId = id;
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
			out = WebUtil.getServiceLocator().getInputFieldService().deleteUnit(WebUtil.getAuthentication(), id,
					Settings.getBoolean(SettingCodes.INPUT_FIELD_UNIT_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.INPUT_FIELD_UNIT_DEFERRED_DELETE), false,
					deferredDeleteReason);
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

	public String getDeferredDeleteReason() {
		return deferredDeleteReason;
	}

	public InputFieldUnitInVO getIn() {
		return in;
	}

	public InputFieldOutVO getInputField() {
		return inputField;
	}

	public Long getInputFieldValueCount(InputFieldUnitOutVO unit) {
		if (unit != null) {
			try {
				return WebUtil.getServiceLocator().getInputFieldService().getUnitValueCount(WebUtil.getAuthentication(), unit.getId());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return null;
	}

	@Override
	public String getModifiedAnnotation() {
		if (out != null) {
			return WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
		} else {
			return super.getModifiedAnnotation();
		}
	}

	public InputFieldUnitOutVO getOut() {
		return out;
	}

	public IDVO getSelectedInputFieldUnit() {
		if (this.out != null) {
			return IDVO.transformVo(this.out);
		} else {
			return null;
		}
	}

	public InputFieldUnitLazyModel getUnitModel() {
		return unitModel;
	}

	@Override
	public String getTitle() {
		if (out != null) {
			return Messages.getMessage(MessageCodes.INPUT_FIELD_UNIT_TITLE, Long.toString(out.getId()), out.getUniqueName());
		} else {
			return Messages.getString(MessageCodes.CREATE_NEW_INPUT_FIELD_UNIT);
		}
	}

	@PostConstruct
	private void init() {
		Long id = WebUtil.getLongParamValue(GetParamNames.INPUT_FIELD_UNIT_ID);
		if (id != null) {
			this.load(id);
		} else {
			initIn();
			initSets();
		}
	}

	private void initIn() {
		if (in == null) {
			in = new InputFieldUnitInVO();
		}
		if (out != null) {
			copyUnitOutToIn(in, out);
			inputFieldId = in.getFieldId();
		} else {
			initUnitDefaultValues(in, inputFieldId);
		}
	}

	private void initSets() {
		unitModel.setInputFieldId(in.getFieldId());
		unitModel.updateRowCount();
		inputField = WebUtil.getInputField(in.getFieldId());
		config.setInputField(inputField);
		if (!config.isUnits()) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_INFO, MessageCodes.INPUT_FIELD_NOT_UNIT);
		}
		deferredDeleteReason = (out == null ? null : out.getDeferredDeleteReason());
		if (out != null && out.isDeferredDelete()) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.MARKED_FOR_DELETION, deferredDeleteReason);
		}
	}

	@Override
	public boolean isCreateable() {
		return in.getFieldId() != null && config.isUnits();
	}

	@Override
	public boolean isCreated() {
		return out != null;
	}

	public boolean isDeferredDelete() {
		return Settings.getBoolean(SettingCodes.INPUT_FIELD_UNIT_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.INPUT_FIELD_UNIT_DEFERRED_DELETE);
	}

	@Override
	public boolean isEditable() {
		return isCreated() && config.isUnits();
	}

	public boolean isInputVisible() {
		return isCreated() || config.isUnits();
	}

	@Override
	public boolean isRemovable() {
		return isCreated() && config.isUnits();
	}

	public boolean isInteger() {
		return config.isInteger();
	}

	public boolean isFloat() {
		return config.isFloat();
	}

	@Override
	public String loadAction() {
		return loadAction(in.getId());
	}

	@Override
	public String loadAction(Long id) {
		out = null;
		try {
			out = WebUtil.getServiceLocator().getInputFieldService().getUnit(WebUtil.getAuthentication(), id);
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

	@Override
	public String resetAction() {
		out = null;
		initIn();
		initSets();
		return RESET_OUTCOME;
	}

	protected void sanitizeInVals() {
		if (!isInteger()) {
			in.setLongLowerLimit(null);
			in.setLongUpperLimit(null);
		}
		if (!isFloat()) {
			in.setFloatLowerLimit(null);
			in.setFloatUpperLimit(null);
		}
		if ((!isInteger() && !isFloat()) || CommonUtil.isEmptyString(in.getValidationErrorMsg())) {
			in.setValidationErrorMsg(null);
		}
	}

	public void setDeferredDeleteReason(String deferredDeleteReason) {
		this.deferredDeleteReason = deferredDeleteReason;
	}

	public void setSelectedInputFieldUnit(IDVO inputFieldUnit) {
		if (inputFieldUnit != null) {
			this.out = (InputFieldUnitOutVO) inputFieldUnit.getVo();
			this.initIn();
			initSets();
		}
	}

	@Override
	public String updateAction() {
		InputFieldUnitInVO backup = new InputFieldUnitInVO(in);
		sanitizeInVals();
		try {
			out = WebUtil.getServiceLocator().getInputFieldService().updateUnit(WebUtil.getAuthentication(), in);
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			WebUtil.addMissingPdfGlyphsMessage(out.getMissingPdfGlyphs());
			return UPDATE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}
}
