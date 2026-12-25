// license-header java merge-point
/**
 * This is only generated once! It will never be overwritten.
 * You can (and have to!) safely modify it by hand.
 * TEMPLATE:    SpringServiceImpl.vsl in andromda-spring cartridge
 * MODEL CLASS: AndroMDAModel::ctsms::org.phoenixctms.ctsms::service::shared::InputFieldService
 * STEREOTYPE:  Service
 */
package org.phoenixctms.ctsms.service.shared;

import java.awt.Dimension;
import java.io.UnsupportedEncodingException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.adapt.InputFieldCollisionFinder;
import org.phoenixctms.ctsms.adapt.InputFieldSelectionSetValueMatrixCellCollisionFinder;
import org.phoenixctms.ctsms.adapt.InputFieldSelectionSetValueMatrixRowPresetCollisionFinder;
import org.phoenixctms.ctsms.adapt.InputFieldSelectionSetValueNameCollisionFinder;
import org.phoenixctms.ctsms.adapt.InputFieldSelectionSetValuePresetCollisionFinder;
import org.phoenixctms.ctsms.adapt.InputFieldSelectionSetValueStrokesIdCollisionFinder;
import org.phoenixctms.ctsms.adapt.InputFieldSelectionSetValueValueCollisionFinder;
import org.phoenixctms.ctsms.adapt.InputFieldUnitNameCollisionFinder;
import org.phoenixctms.ctsms.adapt.InputFieldUnitPresetCollisionFinder;
import org.phoenixctms.ctsms.adapt.InputFieldUnitValueCollisionFinder;
import org.phoenixctms.ctsms.domain.ECRF;
import org.phoenixctms.ctsms.domain.ECRFDao;
import org.phoenixctms.ctsms.domain.ECRFField;
import org.phoenixctms.ctsms.domain.ECRFFieldDao;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntryDao;
import org.phoenixctms.ctsms.domain.ECRFFieldValue;
import org.phoenixctms.ctsms.domain.ECRFFieldValueDao;
import org.phoenixctms.ctsms.domain.ECRFStatusEntryDao;
import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldUnit;
import org.phoenixctms.ctsms.domain.InputFieldUnitDao;
import org.phoenixctms.ctsms.domain.BundleText;
import org.phoenixctms.ctsms.domain.BundleTextDao;
import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValue;
import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValueDao;
import org.phoenixctms.ctsms.domain.InputFieldValue;
import org.phoenixctms.ctsms.domain.InputFieldValueDao;
import org.phoenixctms.ctsms.domain.Inquiry;
import org.phoenixctms.ctsms.domain.InquiryDao;
import org.phoenixctms.ctsms.domain.InquiryValue;
import org.phoenixctms.ctsms.domain.InquiryValueDao;
import org.phoenixctms.ctsms.domain.Job;
import org.phoenixctms.ctsms.domain.JobDao;
import org.phoenixctms.ctsms.domain.JournalEntry;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.MimeType;
import org.phoenixctms.ctsms.domain.MimeTypeDao;
import org.phoenixctms.ctsms.domain.NotificationDao;
import org.phoenixctms.ctsms.domain.NotificationRecipientDao;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.ProbandListEntryTag;
import org.phoenixctms.ctsms.domain.ProbandListEntryTagDao;
import org.phoenixctms.ctsms.domain.ProbandListEntryTagValue;
import org.phoenixctms.ctsms.domain.ProbandListEntryTagValueDao;
import org.phoenixctms.ctsms.domain.RandomizationListCodeDao;
import org.phoenixctms.ctsms.domain.RandomizationListCodeValueDao;
import org.phoenixctms.ctsms.domain.StratificationRandomizationList;
import org.phoenixctms.ctsms.domain.StratificationRandomizationListDao;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.VisitScheduleItemDao;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.pdf.PDFGlyphCheck;
import org.phoenixctms.ctsms.util.CheckIDUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.InputFieldL10nKeyUsage;
import org.phoenixctms.ctsms.util.InputFieldL10nOverlay;
import org.phoenixctms.ctsms.util.InputFieldL10nTextUtil;
import org.phoenixctms.ctsms.util.InputFieldUnits;
import org.phoenixctms.ctsms.util.BundleTextRevisions;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.util.randomization.Randomization;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.ECRFFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldInVO;
import org.phoenixctms.ctsms.vo.InputFieldUnitInVO;
import org.phoenixctms.ctsms.vo.InputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.L10nKeyLocalesVO;
import org.phoenixctms.ctsms.vo.L10nMissingKeyVO;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.phoenixctms.ctsms.vo.BundleTextOutVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueInVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.InputFieldValueVO;
import org.phoenixctms.ctsms.vo.InquiryOutVO;
import org.phoenixctms.ctsms.vo.LocaleVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagOutVO;
import org.phoenixctms.ctsms.vo.StratificationRandomizationListOutVO;
import org.springframework.dao.DataIntegrityViolationException;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

/**
 * @see org.phoenixctms.ctsms.service.shared.InputFieldService
 */
public class InputFieldServiceImpl
		extends InputFieldServiceBase {

	private final static String STROKES_ID_JSON_KEY = "strokes-id";
	private final static HashMap<InputFieldType, HashSet<InputFieldType>> FIELD_TYPE_TRANSITION_MAP = new HashMap<InputFieldType, HashSet<InputFieldType>>();
	static {
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.SINGLE_LINE_TEXT, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.SINGLE_LINE_TEXT,
				InputFieldType.MULTI_LINE_TEXT,
				InputFieldType.AUTOCOMPLETE)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.MULTI_LINE_TEXT, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.MULTI_LINE_TEXT)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.SELECT_ONE_DROPDOWN, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.SELECT_ONE_DROPDOWN,
				InputFieldType.SELECT_ONE_RADIO_H,
				InputFieldType.SELECT_ONE_RADIO_V,
				InputFieldType.SELECT_MANY_H,
				InputFieldType.SELECT_MANY_V,
				InputFieldType.SELECT_MATRIX_ONE,
				InputFieldType.SELECT_MATRIX_MANY)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.SELECT_ONE_RADIO_H, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.SELECT_ONE_DROPDOWN,
				InputFieldType.SELECT_ONE_RADIO_H,
				InputFieldType.SELECT_ONE_RADIO_V,
				InputFieldType.SELECT_MANY_H,
				InputFieldType.SELECT_MANY_V,
				InputFieldType.SELECT_MATRIX_ONE,
				InputFieldType.SELECT_MATRIX_MANY)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.SELECT_ONE_RADIO_V, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.SELECT_ONE_DROPDOWN,
				InputFieldType.SELECT_ONE_RADIO_H,
				InputFieldType.SELECT_ONE_RADIO_V,
				InputFieldType.SELECT_MANY_H,
				InputFieldType.SELECT_MANY_V,
				InputFieldType.SELECT_MATRIX_ONE,
				InputFieldType.SELECT_MATRIX_MANY)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.SELECT_MATRIX_ONE, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.SELECT_MATRIX_ONE,
				InputFieldType.SELECT_MATRIX_MANY,
				InputFieldType.SELECT_MANY_H,
				InputFieldType.SELECT_MANY_V)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.SELECT_MATRIX_MANY, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.SELECT_MATRIX_MANY,
				InputFieldType.SELECT_MANY_H,
				InputFieldType.SELECT_MANY_V)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.AUTOCOMPLETE, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.AUTOCOMPLETE,
				InputFieldType.SINGLE_LINE_TEXT)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.SELECT_MANY_H, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.SELECT_MANY_H,
				InputFieldType.SELECT_MANY_V,
				InputFieldType.SELECT_MATRIX_MANY)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.SELECT_MANY_V, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.SELECT_MANY_H,
				InputFieldType.SELECT_MANY_V,
				InputFieldType.SELECT_MATRIX_MANY)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.CHECKBOX, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.CHECKBOX)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.INTEGER, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.INTEGER)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.FLOAT, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.FLOAT)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.DATE, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.DATE)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.TIME, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.TIME)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.TIMESTAMP, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.TIMESTAMP)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.SKETCH, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.SKETCH,
				InputFieldType.SELECT_MANY_H,
				InputFieldType.SELECT_MANY_V)));
		FIELD_TYPE_TRANSITION_MAP.put(InputFieldType.FILE, new HashSet<InputFieldType>(Arrays.asList(
				InputFieldType.FILE)));
	}

	private static JournalEntry logSystemMessage(Proband proband, InputFieldOutVO inputFieldVO, Timestamp now, User modified, String systemMessageCode, Object result,
			Object original, JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(proband, now, modified, systemMessageCode, new Object[] { CommonUtil.inputFieldOutVOToString(inputFieldVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.PROBAND_JOURNAL, null)) });
	}

	private static JournalEntry logSystemMessage(Trial trial, InputFieldOutVO inputFieldVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(trial, now, modified, systemMessageCode, new Object[] { CommonUtil.inputFieldOutVOToString(inputFieldVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.PROBAND_JOURNAL, null)) });
	}

	private static JournalEntry logSystemMessage(Trial trial, InputFieldSelectionSetValueOutVO selectionSetValueVO, Timestamp now, User modified, String systemMessageCode,
			Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(trial, now, modified, systemMessageCode, new Object[] { selectionSetValueVO.getUniqueName() },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.PROBAND_JOURNAL, null)) });
	}

	private static JournalEntry logSystemMessage(User user, InputFieldOutVO inputFieldVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		if (user == null) {
			return null;
		}
		return journalEntryDao.addSystemMessage(user, now, modified, systemMessageCode, new Object[] { CommonUtil.inputFieldOutVOToString(inputFieldVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.USER_JOURNAL, null)) });
	}

	private void checkAddInputFieldInput(InputFieldInVO modifiedInputField) throws ServiceException {
		checkInputFieldInput(modifiedInputField);
	}

	private void checkAddSelectionSetValueInput(InputFieldSelectionSetValueInVO selectionSetValueIn, boolean checkDeferredConstraints) throws ServiceException {
		InputField inputField = CheckIDUtil.checkInputFieldId(selectionSetValueIn.getFieldId(), this.getInputFieldDao());
		checkSelectionSetValueInput(inputField, selectionSetValueIn, checkDeferredConstraints);
	}

	private void checkAllowedMimeTypes(InputFieldInVO inputFieldIn) throws ServiceException {
		Collection<Long> allowedMimeTypeIds = inputFieldIn.getAllowedMimeTypeIds();
		if (allowedMimeTypeIds != null && allowedMimeTypeIds.size() > 0) {
			MimeTypeDao mimeTypeDao = this.getMimeTypeDao();
			HashSet<Long> dupeCheck = new HashSet<Long>(allowedMimeTypeIds.size());
			Iterator<Long> it = allowedMimeTypeIds.iterator();
			while (it.hasNext()) {
				Long id = it.next();
				if (id == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_ALLOWED_MIME_TYPE_ID_IS_NULL);
				}
				MimeType mimeType = mimeTypeDao.load(id);
				if (mimeType == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_INVALID_ALLOWED_MIME_TYPE_ID, id.toString());
				}
				if (!FileModule.INPUT_FIELD_VALUE_FILE.equals(mimeType.getModule())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_ALLOWED_MIME_TYPE_WRONG_MODULE, mimeType.getMimeType());
				}
				if (!dupeCheck.add(mimeType.getId())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_DUPLICATE_ALLOWED_MIME_TYPE, mimeType.getMimeType());
				}
			}
		}
	}

	private void checkDateLimits(InputFieldInVO inputFieldIn) throws ServiceException {
		Date minDate = inputFieldIn.getMinDate();
		Date maxDate = inputFieldIn.getMaxDate();
		if (minDate != null && maxDate != null && DateCalc.getStartOfDay(minDate).compareTo(DateCalc.getStartOfDay(maxDate)) > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_MIN_DATE_LIMIT_GREATER_THAN_MAX_DATE_LIMIT);
		}
		checkValidationErrorMsg(minDate != null || maxDate != null, inputFieldIn.getValidationErrorMsg());
	}

	private void checkFloatLimits(InputFieldInVO inputFieldIn) throws ServiceException {
		Double lowerLimit = inputFieldIn.getFloatLowerLimit();
		Double upperLimit = inputFieldIn.getFloatUpperLimit();
		if (lowerLimit != null && upperLimit != null && lowerLimit > upperLimit) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_MIN_FLOAT_LIMIT_GREATER_THAN_MAX_FLOAT_LIMIT);
		}
		checkValidationErrorMsg(lowerLimit != null || upperLimit != null, inputFieldIn.getValidationErrorMsg());
	}

	private void checkFloatPrecision(InputFieldInVO inputFieldIn) throws ServiceException {
		Integer precision = inputFieldIn.getFloatPrecision();
		if (precision != null) {
			if (!InputFieldType.FLOAT.equals(inputFieldIn.getFieldType())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FLOAT_PRECISION_NOT_NULL);
			}
			if (precision < CommonUtil.MIN_FLOAT_PRECISION || precision > CommonUtil.MAX_FLOAT_PRECISION) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FLOAT_PRECISION_INVALID, CommonUtil.MIN_FLOAT_PRECISION, CommonUtil.MAX_FLOAT_PRECISION);
			}
			if (InputFieldUnits.exceedsPrecision(inputFieldIn.getFloatLowerLimit(), precision)
					|| InputFieldUnits.exceedsPrecision(inputFieldIn.getFloatUpperLimit(), precision)
					|| InputFieldUnits.exceedsPrecision(inputFieldIn.getFloatPreset(), precision)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FLOAT_LIMITS_OR_PRESET_PRECISION_EXCEEDED, precision);
			}
		}
	}

	private static boolean hasLimits(InputField inputField) {
		return inputField.getLongLowerLimit() != null || inputField.getLongUpperLimit() != null
				|| inputField.getFloatLowerLimit() != null || inputField.getFloatUpperLimit() != null;
	}

	/**
	 * With several units, only the units can have limits.
	 */
	private void checkInputFieldLimitsWithUnits(InputField inputField, long unitCount) throws ServiceException {
		if (unitCount > 1 && hasLimits(inputField)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_LIMITS_WITH_UNITS);
		}
	}

	/**
	 * The units an input field has must still suit its changed type, precision and limits.
	 */
	private void checkInputFieldUnitsOfModified(InputFieldInVO modifiedInputField, Collection<InputFieldUnit> units) throws ServiceException {
		if (units.size() == 0) {
			return;
		}
		if (!InputFieldUnits.isUnitType(modifiedInputField.getFieldType())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNITS_NOT_ALLOWED);
		}
		if (units.size() > 1 && (modifiedInputField.getLongLowerLimit() != null || modifiedInputField.getLongUpperLimit() != null
				|| modifiedInputField.getFloatLowerLimit() != null || modifiedInputField.getFloatUpperLimit() != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_LIMITS_WITH_UNITS);
		}
		Iterator<InputFieldUnit> it = units.iterator();
		while (it.hasNext()) {
			InputFieldUnit unit = it.next();
			checkUnitLimits(modifiedInputField.getFieldType(), modifiedInputField.getFloatPrecision(), unit.getNameL10nKey(), unit.getLongLowerLimit(), unit.getLongUpperLimit(),
					unit.getFloatLowerLimit(), unit.getFloatUpperLimit(), unit.getValidationErrorMsgL10nKey());
		}
	}

	private void checkUnitLimits(InputFieldType fieldType, Integer precision, String name, Long longLowerLimit, Long longUpperLimit, Double floatLowerLimit,
			Double floatUpperLimit, String validationErrorMsg) throws ServiceException {
		if (!InputFieldType.INTEGER.equals(fieldType) && (longLowerLimit != null || longUpperLimit != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_LONG_LIMITS_NOT_NULL);
		}
		if (!InputFieldType.FLOAT.equals(fieldType) && (floatLowerLimit != null || floatUpperLimit != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_FLOAT_LIMITS_NOT_NULL);
		}
		if ((longLowerLimit != null && longUpperLimit != null && longLowerLimit > longUpperLimit)
				|| (floatLowerLimit != null && floatUpperLimit != null && floatLowerLimit > floatUpperLimit)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_LOWER_LIMIT_GREATER_THAN_UPPER_LIMIT, name);
		}
		if (InputFieldUnits.exceedsPrecision(floatLowerLimit, precision) || InputFieldUnits.exceedsPrecision(floatUpperLimit, precision)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_LIMITS_PRECISION_EXCEEDED, name, precision);
		}
		if (longLowerLimit != null || longUpperLimit != null || floatLowerLimit != null || floatUpperLimit != null) {
			if (CommonUtil.isEmptyString(validationErrorMsg)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_VALIDATION_ERROR_MESSAGE_REQUIRED, name);
			}
		} else if (validationErrorMsg != null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_VALIDATION_ERROR_MESSAGE_NOT_NULL, name);
		}
	}

	private void checkUnitInput(InputField inputField, InputFieldUnitInVO unitIn, boolean checkDeferredConstraints) throws ServiceException {
		if (!InputFieldUnits.isUnitType(inputField.getFieldType())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNITS_NOT_ALLOWED);
		}
		if (this.getProbandListEntryTagDao().getCountByFieldStratificationRandomize(inputField.getId(), null, true) > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNITS_RANDOMIZE);
		}
		String value = unitIn.getValue();
		if (CommonUtil.isEmptyString(value)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_VALUE_REQUIRED);
		}
		if (!value.trim().equals(value)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_INPUT_FIELD_UNIT_VALUE, value);
		}
		String name = unitIn.getName();
		if (CommonUtil.isEmptyString(name)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_NAME_REQUIRED);
		}
		if (!name.trim().equals(name)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_INPUT_FIELD_UNIT_NAME, name);
		}
		checkUnitLimits(inputField.getFieldType(), inputField.getFloatPrecision(), name, unitIn.getLongLowerLimit(), unitIn.getLongUpperLimit(), unitIn.getFloatLowerLimit(),
				unitIn.getFloatUpperLimit(), unitIn.getValidationErrorMsg());
		if (checkDeferredConstraints) {
			checkUnitInputDeferredConstraints(unitIn);
		}
	}

	private void checkUnitInputDeferredConstraints(InputFieldUnitInVO unitIn) throws ServiceException {
		if ((new InputFieldUnitValueCollisionFinder(this.getInputFieldDao(), this.getInputFieldUnitDao())).collides(unitIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_VALUE_ALREADY_EXISTS, unitIn.getValue());
		}
		if ((new InputFieldUnitNameCollisionFinder(this.getInputFieldDao(), this.getInputFieldUnitDao())).collides(unitIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_NAME_ALREADY_EXISTS, unitIn.getName());
		}
		if (unitIn.getPreset() && (new InputFieldUnitPresetCollisionFinder(this.getInputFieldDao(), this.getInputFieldUnitDao())).collides(unitIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_MULTIPLE_PRESET_VALUES);
		}
	}

	/**
	 * The value and name give the numbers saved with the unit their meaning: they are fixed as soon as such a number is locked.
	 */
	private void checkUpdateUnitInput(InputFieldUnit originalUnit, InputFieldUnitInVO unitIn, boolean checkProbandTrialLocked, boolean checkDeferredConstraints)
			throws ServiceException {
		InputField inputField = CheckIDUtil.checkInputFieldId(unitIn.getFieldId(), this.getInputFieldDao());
		if (!inputField.equals(originalUnit.getField())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_INPUT_FIELD_CHANGED);
		}
		checkUnitInput(inputField, unitIn, checkDeferredConstraints);
		if ((!originalUnit.getValue().equals(unitIn.getValue()) || !originalUnit.getNameL10nKey().equals(unitIn.getName()) || originalUnit.isLocalized() != unitIn.getLocalized())
				&& this.getInputFieldValueDao().getUnitCount(originalUnit.getId()) > 0) {
			if (checkProbandTrialLocked) {
				Iterator<Inquiry> inquiriesIt = inputField.getInquiries().iterator();
				while (inquiriesIt.hasNext()) {
					Inquiry inquiry = inquiriesIt.next();
					Iterator<InquiryValue> inquiryValuesIt = inquiry.getInquiryValues().iterator();
					while (inquiryValuesIt.hasNext()) {
						InquiryValue inquiryValue = inquiryValuesIt.next();
						if (originalUnit.equals(inquiryValue.getValue().getUnit())) {
							ServiceUtil.checkTrialLocked(inquiry.getTrial());
							ServiceUtil.checkProbandLocked(inquiryValue.getProband());
						}
					}
				}
				Iterator<ProbandListEntryTag> listEntryTagsIt = inputField.getListEntryTags().iterator();
				while (listEntryTagsIt.hasNext()) {
					Iterator<ProbandListEntryTagValue> tagValuesIt = listEntryTagsIt.next().getTagValues().iterator();
					while (tagValuesIt.hasNext()) {
						ProbandListEntryTagValue tagValue = tagValuesIt.next();
						if (originalUnit.equals(tagValue.getValue().getUnit())) {
							ServiceUtil.checkTrialLocked(tagValue.getListEntry().getTrial());
							ServiceUtil.checkProbandLocked(tagValue.getListEntry().getProband());
						}
					}
				}
			}
			ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
			ECRFDao ecrfDao = this.getECRFDao();
			Iterator<ECRFField> ecrfFieldsIt = inputField.getEcrfFields().iterator();
			while (ecrfFieldsIt.hasNext()) {
				ECRFField ecrfField = ecrfFieldsIt.next();
				boolean used = false;
				Iterator<ECRFFieldValue> fieldValuesIt = ecrfField.getFieldValues().iterator();
				while (fieldValuesIt.hasNext()) {
					ECRFFieldValue fieldValue = fieldValuesIt.next();
					if (originalUnit.equals(fieldValue.getValue().getUnit())) {
						used = true;
						if (checkProbandTrialLocked) {
							ServiceUtil.checkTrialLocked(fieldValue.getListEntry().getTrial());
							ServiceUtil.checkProbandLocked(fieldValue.getListEntry().getProband());
						}
					}
				}
				if (used) {
					ServiceUtil.checkLockedEcrfs(ecrfField.getEcrf(), ecrfStatusEntryDao, ecrfDao);
				}
			}
		}
	}

	private void checkInputFieldInput(InputFieldInVO inputFieldIn) throws ServiceException {
		if (inputFieldIn.getName() != null && !inputFieldIn.getName().trim().equals(inputFieldIn.getName())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_INPUT_FIELD_NAME, inputFieldIn.getName());
		}
		if ((new InputFieldCollisionFinder(this.getInputFieldDao())).collides(inputFieldIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.FIELD_NAME_ALREADY_EXISTS);
		}
		InputFieldType fieldType = inputFieldIn.getFieldType();
		switch (fieldType) {
			case SINGLE_LINE_TEXT:
				checkRegExp(inputFieldIn);
				break;
			case MULTI_LINE_TEXT:
				checkRegExp(inputFieldIn);
				break;
			case SELECT_ONE_DROPDOWN:
			case SELECT_ONE_RADIO_H:
			case SELECT_ONE_RADIO_V:
				checkValidationErrorMsg(false, inputFieldIn.getValidationErrorMsg());
				break;
			case AUTOCOMPLETE:
				if (inputFieldIn.getLearn() && inputFieldIn.getStrict()) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_AUTOCOMPLETE_STRICT_AND_LEARN_SET);
				}
				checkValidationErrorMsg(false, inputFieldIn.getValidationErrorMsg());
				break;
			case SELECT_MANY_H:
			case SELECT_MANY_V:
			case SELECT_MATRIX_MANY:
				checkSelectionLimits(inputFieldIn);
				break;
			case SELECT_MATRIX_ONE:
				checkValidationErrorMsg(false, inputFieldIn.getValidationErrorMsg());
				break;
			case CHECKBOX:
				checkValidationErrorMsg(false, inputFieldIn.getValidationErrorMsg());
				break;
			case INTEGER:
				checkIntegerLimits(inputFieldIn);
				break;
			case FLOAT:
				checkFloatLimits(inputFieldIn);
				break;
			case DATE:
				checkDateLimits(inputFieldIn);
				break;
			case TIME:
				checkTimeLimits(inputFieldIn);
				break;
			case TIMESTAMP:
				checkTimestampLimits(inputFieldIn);
				break;
			case SKETCH:
				checkSelectionLimits(inputFieldIn);
				checkSketchParameters(inputFieldIn);
				break;
			case FILE:
				checkValidationErrorMsg(false, inputFieldIn.getValidationErrorMsg());
				checkAllowedMimeTypes(inputFieldIn);
				break;
			default:
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_INPUT_FIELD_TYPE, DefaultMessages.UNSUPPORTED_INPUT_FIELD_TYPE,
						new Object[] { fieldType.toString() }));
		}
		if (!(InputFieldType.SINGLE_LINE_TEXT.equals(fieldType) || InputFieldType.MULTI_LINE_TEXT.equals(fieldType)) && (inputFieldIn.getRegExp() != null ||
				inputFieldIn.getTextPreset() != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_REGEXP_OR_TEXT_PRESET_NOT_NULL);
		}
		if (!ServiceUtil.isInputFieldTypeSelectionLimits(fieldType) && (inputFieldIn.getMinSelections() != null ||
				inputFieldIn.getMaxSelections() != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SELECTION_LIMITS_NOT_NULL);
		}
		if (!(InputFieldType.AUTOCOMPLETE.equals(fieldType)) && (inputFieldIn.getLearn() == true ||
				inputFieldIn.getStrict() == true)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_AUTOCOMPLETE_STRICT_LEARN_NOT_FALSE);
		}
		if (!(InputFieldType.CHECKBOX.equals(fieldType)) && (inputFieldIn.getBooleanPreset() == true)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_CHECKBOX_PRESET_NOT_FALSE);
		}
		if (!(InputFieldType.INTEGER.equals(fieldType)) && (inputFieldIn.getLongLowerLimit() != null ||
				inputFieldIn.getLongUpperLimit() != null ||
				inputFieldIn.getLongPreset() != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_INTEGER_LIMITS_OR_PRESET_NOT_NULL);
		}
		if (!(InputFieldType.FLOAT.equals(fieldType)) && (inputFieldIn.getFloatLowerLimit() != null ||
				inputFieldIn.getFloatUpperLimit() != null ||
				inputFieldIn.getFloatPreset() != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FLOAT_LIMITS_OR_PRESET_NOT_NULL); // "float limits and preset must not be set");
		}
		checkFloatPrecision(inputFieldIn);
		if (!(InputFieldType.DATE.equals(fieldType)) && (inputFieldIn.getMinDate() != null ||
				inputFieldIn.getMaxDate() != null ||
				inputFieldIn.getDatePreset() != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_DATE_LIMITS_OR_PRESET_NOT_NULL);
		}
		if (!(InputFieldType.TIME.equals(fieldType)) && (inputFieldIn.getMinTime() != null ||
				inputFieldIn.getMaxTime() != null ||
				inputFieldIn.getTimePreset() != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_TIME_LIMITS_OR_PRESET_NOT_NULL);
		}
		if (!(InputFieldType.TIMESTAMP.equals(fieldType)) && (inputFieldIn.getMinTimestamp() != null ||
				inputFieldIn.getMaxTimestamp() != null ||
				inputFieldIn.getTimestampPreset() != null ||
				inputFieldIn.getUserTimeZone() == true)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_TIMESTAMP_LIMITS_OR_PRESET_NOT_NULL);
		}
		// every field type can carry an image (an illustration, for a sketch the drawing canvas), only the canvas size is sketch specific:
		if (!(InputFieldType.SKETCH.equals(fieldType)) && (inputFieldIn.getWidth() != null ||
				inputFieldIn.getHeight() != null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SKETCH_PARAMETERS_NOT_NULL);
		}
		checkInputFieldImage(inputFieldIn);
		if (!(InputFieldType.FILE.equals(fieldType))) {
			if (inputFieldIn.isPhoto()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_PHOTO_NOT_FALSE);
			}
			if (inputFieldIn.getAllowedMimeTypeIds() != null && inputFieldIn.getAllowedMimeTypeIds().size() > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_ALLOWED_MIME_TYPES_NOT_EMPTY);
			}
		}
		if (!ServiceUtil.isInputFieldTypeSelectMatrix(fieldType) && inputFieldIn.isMatrixTransposed()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_MATRIX_TRANSPOSED_NOT_FALSE);
		}
		// preset values remain unchecked for now...
	}

	private void checkInputFieldInputFieldTypeChanged(Long inputFieldId, InputFieldType oldFieldType, InputFieldType newFieldType, boolean checkSelectionSetValues)
			throws ServiceException {
		if (!oldFieldType.equals(newFieldType)) {
			if (this.getInquiryValueDao().getCountByField(inputFieldId) > 0
					|| this.getProbandListEntryTagValueDao().getCountByField(inputFieldId) > 0
					|| this.getECRFFieldValueDao().getCountByField(inputFieldId) > 0) {
				if (FIELD_TYPE_TRANSITION_MAP.containsKey(oldFieldType)) {
					if (!FIELD_TYPE_TRANSITION_MAP.get(oldFieldType).contains(newFieldType)) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_TYPE_CHANGED,
								L10nUtil.getInputFieldTypeName(Locales.USER, oldFieldType.name()),
								L10nUtil.getInputFieldTypeName(Locales.USER, newFieldType.name()));
					}
				}
			} else {
				switch (newFieldType) {
					case AUTOCOMPLETE:
					case SELECT_ONE_DROPDOWN:
					case SELECT_ONE_RADIO_H:
					case SELECT_ONE_RADIO_V:
						if (this.getInputFieldSelectionSetValueDao().getCount(inputFieldId, true) > 1) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_MULTIPLE_PRESET_VALUES);
						}
						// no break!
					case SELECT_MANY_H:
					case SELECT_MANY_V:
					case SELECT_MATRIX_ONE:
					case SELECT_MATRIX_MANY:
						if (InputFieldType.SKETCH.equals(oldFieldType) && this.getInputFieldSelectionSetValueDao().getCount(inputFieldId) > 0) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUES_NOT_FOR_SELECT);
						}
						break;
					case SKETCH:
						if (this.getInputFieldSelectionSetValueDao().getCount(inputFieldId) > 0) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUES_NOT_FOR_SKETCH);
						}
						break;
					default:
						if (this.getInputFieldSelectionSetValueDao().getCount(inputFieldId) > 0) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUES_ALLOWED_FOR_SELECTION_INPUTS_ONLY);
						}
						break;
				}
			}
			if (checkSelectionSetValues && ServiceUtil.isInputFieldTypeSelectMatrix(newFieldType)) {
				checkSelectionSetValuesMatrix(inputFieldId, newFieldType);
			}
			if ((ServiceUtil.isInputFieldTypeSelectManySketch(newFieldType) || ServiceUtil.isInputFieldTypeSelectMatrix(newFieldType))
					&& this.getProbandListEntryTagDao().getCountByFieldStratificationRandomize(inputFieldId, true, null) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_TYPE_CHANGED_STRATIFICATION);
			}
			if ((ServiceUtil.isInputFieldTypeSelectManySketch(newFieldType) || ServiceUtil.isInputFieldTypeSelectMatrix(newFieldType) ||
					InputFieldType.MULTI_LINE_TEXT.equals(newFieldType) ||
					InputFieldType.AUTOCOMPLETE.equals(newFieldType))
					&& this.getProbandListEntryTagDao().getCountByFieldStratificationRandomize(inputFieldId, null, true) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_TYPE_CHANGED_RANDOMIZE);
			}
		}
	}

	private void checkSelectionSetValueMatrixDeferredConstraints(InputField inputField, InputFieldSelectionSetValueInVO selectionSetValueIn) throws ServiceException {
		if ((new InputFieldSelectionSetValueMatrixCellCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao())).collides(selectionSetValueIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_MATRIX_CELL_ALREADY_EXISTS, selectionSetValueIn.getRow(),
					selectionSetValueIn.getColumn());
		}
		if (InputFieldType.SELECT_MATRIX_ONE.equals(inputField.getFieldType()) && selectionSetValueIn.getPreset()
				&& (new InputFieldSelectionSetValueMatrixRowPresetCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao()))
						.collides(selectionSetValueIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_MULTIPLE_ROW_PRESET_VALUES, selectionSetValueIn.getRow());
		}
	}

	private void checkSelectionSetValuesMatrix(Long inputFieldId, InputFieldType fieldType) throws ServiceException {
		HashSet<String> cells = new HashSet<String>();
		HashSet<String> presetRows = new HashSet<String>();
		Iterator<InputFieldSelectionSetValue> it = this.getInputFieldSelectionSetValueDao().findByFieldPreset(inputFieldId, null, null).iterator();
		while (it.hasNext()) {
			InputFieldSelectionSetValue selectionSetValue = it.next();
			String row = selectionSetValue.getRowL10nKey();
			String column = selectionSetValue.getColumnL10nKey();
			if (CommonUtil.isEmptyString(row) || CommonUtil.isEmptyString(column)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUES_ROW_COLUMN_REQUIRED,
						L10nUtil.getInputFieldTypeName(Locales.USER, fieldType.name()));
			}
			if (!cells.add(row + "\u0000" + column)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_MATRIX_CELL_ALREADY_EXISTS, row, column);
			}
			if (InputFieldType.SELECT_MATRIX_ONE.equals(fieldType) && selectionSetValue.isPreset() && !presetRows.add(row)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_MULTIPLE_ROW_PRESET_VALUES, row);
			}
		}
	}

	private void checkInputFieldUserTimeZoneChanged(Long inputFieldId, boolean oldIsUserTimeZone, boolean newIsUserTimeZone) throws ServiceException {
		if (oldIsUserTimeZone != newIsUserTimeZone) {
			if (this.getInquiryValueDao().getCountByField(inputFieldId) > 0
					|| this.getProbandListEntryTagValueDao().getCountByField(inputFieldId) > 0
					|| this.getECRFFieldValueDao().getCountByField(inputFieldId) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_USER_TIMEZONE_CHANGED);
			}
		}
	}

	private void checkIntegerLimits(InputFieldInVO inputFieldIn) throws ServiceException {
		Long lowerLimit = inputFieldIn.getLongLowerLimit();
		Long upperLimit = inputFieldIn.getLongUpperLimit();
		if (lowerLimit != null && upperLimit != null && lowerLimit > upperLimit) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_MIN_INTEGER_LIMIT_GREATER_THAN_MAX_INTEGER_LIMIT);
		}
		checkValidationErrorMsg(lowerLimit != null || upperLimit != null, inputFieldIn.getValidationErrorMsg());
	}

	private void checkRegExp(InputFieldInVO inputFieldIn) throws ServiceException {
		String regExp = inputFieldIn.getRegExp();
		if (regExp != null && regExp.length() > 0) {
			try {
				Pattern.compile(regExp);
			} catch (PatternSyntaxException e) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_INVALID_REGEXP_PATTERN, inputFieldIn.getName(), e.getMessage());
			}
			checkValidationErrorMsg(true, inputFieldIn.getValidationErrorMsg());
		} else {
			checkValidationErrorMsg(false, inputFieldIn.getValidationErrorMsg());
		}
	}

	private void checkSelectionLimits(InputFieldInVO inputFieldIn) throws ServiceException {
		Integer minSelections = inputFieldIn.getMinSelections();
		Integer maxSelections = inputFieldIn.getMaxSelections();
		if (minSelections != null && maxSelections != null && minSelections > maxSelections) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_MIN_SELECTION_LIMIT_GREATER_THAN_MAX_SELECTION_LIMIT);
		}
		checkValidationErrorMsg(minSelections != null || maxSelections != null, inputFieldIn.getValidationErrorMsg());
	}

	private void checkSelectionSetValueInput(InputField inputField, InputFieldSelectionSetValueInVO selectionSetValueIn, boolean checkDeferredConstraints) throws ServiceException {
		if (selectionSetValueIn.getName() != null && !selectionSetValueIn.getName().trim().equals(selectionSetValueIn.getName())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_INPUT_FIELD_SELECTION_SET_VALUE_NAME, selectionSetValueIn.getName());
		}
		if (checkDeferredConstraints
				&& (new InputFieldSelectionSetValueNameCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao())).collides(selectionSetValueIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_NAME_ALREADY_EXISTS, selectionSetValueIn.getName());
		}
		String value = selectionSetValueIn.getValue();
		if (value != null) {
			if (!value.trim().equals(value)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_INPUT_FIELD_SELECTION_SET_VALUE_VALUE, value);
			}
			if (checkDeferredConstraints
					&& (new InputFieldSelectionSetValueValueCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao())).collides(selectionSetValueIn)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_VALUE_ALREADY_EXISTS, value);
			}
		} else {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_VALUE_REQUIRED);
		}
		String row = selectionSetValueIn.getRow();
		if (row != null && !row.trim().equals(row)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_INPUT_FIELD_SELECTION_SET_VALUE_ROW, row);
		}
		String column = selectionSetValueIn.getColumn();
		if (column != null && !column.trim().equals(column)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_INPUT_FIELD_SELECTION_SET_VALUE_COLUMN, column);
		}
		switch (inputField.getFieldType()) {
			case SELECT_MATRIX_ONE:
			case SELECT_MATRIX_MANY:
				if (CommonUtil.isEmptyString(row)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_ROW_REQUIRED);
				}
				if (CommonUtil.isEmptyString(column)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_COLUMN_REQUIRED);
				}
				if (checkDeferredConstraints) {
					checkSelectionSetValueMatrixDeferredConstraints(inputField, selectionSetValueIn);
				}
				if (selectionSetValueIn.getInkRegions() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_INK_REGION_NOT_NULL);
				}
				if (selectionSetValueIn.getStrokesId() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_STROKES_ID_NOT_NULL);
				}
				break;
			case AUTOCOMPLETE:
			case SELECT_ONE_DROPDOWN:
			case SELECT_ONE_RADIO_H:
			case SELECT_ONE_RADIO_V:
				if (selectionSetValueIn.getPreset()) {
					if (checkDeferredConstraints && (new InputFieldSelectionSetValuePresetCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao()))
							.collides(selectionSetValueIn)) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_MULTIPLE_PRESET_VALUES);
					}
				}
				// no break!
			case SELECT_MANY_H:
			case SELECT_MANY_V:
				if (selectionSetValueIn.getInkRegions() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_INK_REGION_NOT_NULL);
				}
				if (selectionSetValueIn.getStrokesId() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_STROKES_ID_NOT_NULL);
				}
				break;
			case SKETCH:
				if (selectionSetValueIn.getPreset()) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_PRESET_NOT_FALSE);
				}
				String strokesId = selectionSetValueIn.getStrokesId();
				if (strokesId != null && strokesId.length() > 0) {
					if (checkDeferredConstraints && (new InputFieldSelectionSetValueStrokesIdCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao()))
							.collides(selectionSetValueIn)) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_MULTIPLE_STROKES_IDS);
					}
				} else {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_STROKES_ID_REQUIRED);
				}
				byte[] inkRegions = selectionSetValueIn.getInkRegions();
				if (inkRegions == null || inkRegions.length == 0) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_INK_REGION_REQUIRED);
				}
				if (!isStrokesOf(inkRegions, strokesId)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_INK_REGION_INVALID, strokesId);
				}
				break;
			default:
				throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUES_ALLOWED_FOR_SELECTION_INPUTS_ONLY);
		}
		Randomization.checkInputFieldSelectionSetValueInput(selectionSetValueIn, this.getProbandListEntryTagDao());
	}

	/**
	 * A drawing selects the value whose "strokes-id" the region it hits carries, so a region with the id of another value would select that one.
	 */
	private static boolean isStrokesOf(byte[] inkRegions, String strokesId) {
		try {
			for (JsonElement stroke : new JsonParser().parse(CommonUtil.inkValueToString(inkRegions)).getAsJsonArray()) {
				JsonElement id = stroke.getAsJsonObject().get(STROKES_ID_JSON_KEY);
				if (!new JsonPrimitive(strokesId).equals(id)) {
					return false;
				}
			}
			return true;
		} catch (UnsupportedEncodingException | JsonParseException | IllegalStateException | UnsupportedOperationException e) {
			return false;
		}
	}

	private void checkSelectionSetValueInputDeferredConstraints(InputField inputField, InputFieldSelectionSetValueInVO selectionSetValueIn) throws ServiceException {
		if ((new InputFieldSelectionSetValueNameCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao())).collides(selectionSetValueIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_NAME_ALREADY_EXISTS, selectionSetValueIn.getName());
		}
		if ((new InputFieldSelectionSetValueValueCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao())).collides(selectionSetValueIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_VALUE_ALREADY_EXISTS, selectionSetValueIn.getValue());
		}
		switch (inputField.getFieldType()) {
			case SELECT_MATRIX_ONE:
			case SELECT_MATRIX_MANY:
				checkSelectionSetValueMatrixDeferredConstraints(inputField, selectionSetValueIn);
				break;
			case AUTOCOMPLETE:
			case SELECT_ONE_DROPDOWN:
			case SELECT_ONE_RADIO_H:
			case SELECT_ONE_RADIO_V:
				if (selectionSetValueIn.getPreset()) {
					if ((new InputFieldSelectionSetValuePresetCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao())).collides(selectionSetValueIn)) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_MULTIPLE_PRESET_VALUES);
					}
				}
				// no break!
			case SELECT_MANY_H:
			case SELECT_MANY_V:
				break;
			case SKETCH:
				String strokesId = selectionSetValueIn.getStrokesId();
				if (strokesId != null && strokesId.length() > 0) {
					if ((new InputFieldSelectionSetValueStrokesIdCollisionFinder(this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao()))
							.collides(selectionSetValueIn)) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_MULTIPLE_STROKES_IDS);
					}
				}
				break;
			default:
				throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUES_ALLOWED_FOR_SELECTION_INPUTS_ONLY);
		}
	}

	private void checkInputFieldImage(InputFieldInVO inputFieldIn) throws ServiceException {
		if (inputFieldIn.getDatas() != null && inputFieldIn.getDatas().length > 0) {
			Integer inputFieldInputSizeLimit = Settings.getIntNullable(SettingCodes.INPUT_FIELD_IMAGE_SIZE_LIMIT, Bundle.SETTINGS, DefaultSettings.INPUT_FIELD_IMAGE_SIZE_LIMIT);
			if (inputFieldInputSizeLimit != null && inputFieldIn.getDatas().length > inputFieldInputSizeLimit) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_IMAGE_SIZE_LIMIT_EXCEEDED,
						CommonUtil.humanReadableByteCount(inputFieldInputSizeLimit, CoreUtil.getUser().getDecimalSeparator()));
			}
			if (inputFieldIn.getMimeType() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_IMAGE_MIME_TYPE_REQUIRED);
			}
			Iterator<MimeType> it = this.getMimeTypeDao().findByMimeTypeModule(inputFieldIn.getMimeType(), FileModule.INPUT_FIELD_IMAGE).iterator();
			if (!it.hasNext()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_IMAGE_MIME_TYPE_UNKNOWN, inputFieldIn.getMimeType());
			}
			if (!it.next().isImage()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_IMAGE_MIME_TYPE_NO_IMAGE, inputFieldIn.getMimeType());
			}
			Dimension imageDimension = CoreUtil.getImageDimension(inputFieldIn.getDatas());
			if (imageDimension == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_IMAGE_CANNOT_READ_DIMENSIONS);
			}
		}
	}

	private void checkSketchParameters(InputFieldInVO inputFieldIn) throws ServiceException {
		if (inputFieldIn.getDatas() == null || inputFieldIn.getDatas().length == 0) {
			if (inputFieldIn.getWidth() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SKETCH_WIDTH_REQUIRED);
			}
			if (inputFieldIn.getHeight() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SKETCH_HEIGHT_REQUIRED);
			}
		}
		if (inputFieldIn.getWidth() != null && inputFieldIn.getWidth() <= 0l) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SKETCH_WIDTH_LESS_THAN_OR_EQUAL_TO_ZERO);
		}
		if (inputFieldIn.getHeight() != null && inputFieldIn.getHeight() <= 0l) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SKETCH_HEIGHT_LESS_THAN_OR_EQUAL_TO_ZERO);
		}
	}

	private void checkTimeLimits(InputFieldInVO inputFieldIn) throws ServiceException {
		Date minTime = inputFieldIn.getMinTime();
		Date maxTime = inputFieldIn.getMaxTime();
		if (minTime != null && maxTime != null && minTime.compareTo(maxTime) > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_MIN_TIME_LIMIT_GREATER_THAN_MAX_TIME_LIMIT);
		}
		checkValidationErrorMsg(minTime != null || maxTime != null, inputFieldIn.getValidationErrorMsg());
	}

	private void checkTimestampLimits(InputFieldInVO inputFieldIn) throws ServiceException {
		Date minTimestamp = inputFieldIn.getMinTimestamp();
		Date maxTimestamp = inputFieldIn.getMaxTimestamp();
		if (minTimestamp != null && maxTimestamp != null && minTimestamp.compareTo(maxTimestamp) > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_MIN_TIMESTAMP_LIMIT_GREATER_THAN_MAX_TIMESTAMP_LIMIT);
		}
		checkValidationErrorMsg(minTimestamp != null || maxTimestamp != null, inputFieldIn.getValidationErrorMsg());
	}

	private void checkUpdateInputFieldInput(InputFieldInVO modifiedInputField, InputField originalInputField, boolean checkSelectionSetValues, boolean checkUnits)
			throws ServiceException {
		checkInputFieldInput(modifiedInputField);
		if (checkUnits) {
			checkInputFieldUnitsOfModified(modifiedInputField, originalInputField.getUnits());
		}
		checkInputFieldInputFieldTypeChanged(modifiedInputField.getId(), originalInputField.getFieldType(), modifiedInputField.getFieldType(), checkSelectionSetValues);
		checkInputFieldUserTimeZoneChanged(modifiedInputField.getId(), originalInputField.isUserTimeZone(), modifiedInputField.getUserTimeZone());
		if (!Objects.equals(originalInputField.getNameL10nKey(), modifiedInputField.getName())
				|| !Objects.equals(originalInputField.getTitleL10nKey(), modifiedInputField.getTitle())) {
			boolean checkProbandTrialLocked = Settings.getBoolean(SettingCodes.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED, Bundle.SETTINGS,
					DefaultSettings.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED);
			if (checkProbandTrialLocked) {
				Iterator<Inquiry> inquiriesIt = originalInputField.getInquiries().iterator();
				while (inquiriesIt.hasNext()) {
					Inquiry inquiry = inquiriesIt.next();
					ServiceUtil.checkTrialLocked(inquiry.getTrial());
					Iterator<InquiryValue> inquiryValuesIt = inquiry.getInquiryValues().iterator();
					while (inquiryValuesIt.hasNext()) {
						InquiryValue inquiryValue = inquiryValuesIt.next();
						ServiceUtil.checkProbandLocked(inquiryValue.getProband());
					}
				}
				Iterator<ProbandListEntryTag> listEntryTagsIt = originalInputField.getListEntryTags().iterator();
				while (listEntryTagsIt.hasNext()) {
					ProbandListEntryTag listEntryTag = listEntryTagsIt.next();
					ServiceUtil.checkTrialLocked(listEntryTag.getTrial());
					Iterator<ProbandListEntryTagValue> tagValuesIt = listEntryTag.getTagValues().iterator();
					while (tagValuesIt.hasNext()) {
						ProbandListEntryTagValue tagValue = tagValuesIt.next();
						ServiceUtil.checkProbandLocked(tagValue.getListEntry().getProband());
					}
				}
			}
			Iterator<ECRFField> ecrfFieldsIt = originalInputField.getEcrfFields().iterator();
			ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
			ECRFDao ecrfDao = this.getECRFDao();
			while (ecrfFieldsIt.hasNext()) {
				ECRFField ecrfField = ecrfFieldsIt.next();
				if (checkProbandTrialLocked) {
					ServiceUtil.checkTrialLocked(ecrfField.getTrial());
					Iterator<ECRFFieldValue> fieldValuesIt = ecrfField.getFieldValues().iterator();
					while (fieldValuesIt.hasNext()) {
						ECRFFieldValue fieldValue = fieldValuesIt.next();
						ServiceUtil.checkProbandLocked(fieldValue.getListEntry().getProband());
					}
				}
				ServiceUtil.checkLockedEcrfs(ecrfField.getEcrf(), ecrfStatusEntryDao, ecrfDao);
			}
		}
	}

	private void checkUpdateSelectionSetValueInput(InputFieldSelectionSetValue originalSelectionSetValue, InputFieldSelectionSetValueInVO selectionSetValueIn,
			boolean checkProbandTrialLocked, boolean checkDeferredConstraints)
			throws ServiceException {
		InputField inputField = CheckIDUtil.checkInputFieldId(selectionSetValueIn.getFieldId(), this.getInputFieldDao());
		if (!inputField.equals(originalSelectionSetValue.getField())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_INPUT_FIELD_CHANGED);
		}
		checkSelectionSetValueInput(inputField, selectionSetValueIn, checkDeferredConstraints);
		boolean rowChanged = !Objects.equals(originalSelectionSetValue.getRowL10nKey(), selectionSetValueIn.getRow());
		boolean columnChanged = !Objects.equals(originalSelectionSetValue.getColumnL10nKey(), selectionSetValueIn.getColumn());
		// moving a selected value to another option group would break the per-row rules of saved answers
		if (rowChanged && ServiceUtil.isInputFieldTypeSelectMatrix(inputField.getFieldType())
				&& this.getInputFieldValueDao().getCount(originalSelectionSetValue.getId()) > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_ROW_CHANGED, originalSelectionSetValue.getRowL10nKey());
		}
		// the row and column give a selected matrix cell its meaning, like the value
		if (!originalSelectionSetValue.getValue().equals(selectionSetValueIn.getValue()) || rowChanged || columnChanged) {
			if (checkProbandTrialLocked) {
				Iterator<Inquiry> inquiriesIt = inputField.getInquiries().iterator();
				while (inquiriesIt.hasNext()) {
					Inquiry inquiry = inquiriesIt.next();
					Iterator<InquiryValue> inquiryValuesIt = inquiry.getInquiryValues().iterator();
					while (inquiryValuesIt.hasNext()) {
						InquiryValue inquiryValue = inquiryValuesIt.next();
						InputFieldValue value = inquiryValue.getValue();
						if (value.getSelectionValues().contains(originalSelectionSetValue)) {
							ServiceUtil.checkTrialLocked(inquiryValue.getInquiry().getTrial());
							ServiceUtil.checkProbandLocked(inquiryValue.getProband());
						}
					}
				}
				Iterator<ProbandListEntryTag> listEntryTagsIt = inputField.getListEntryTags().iterator();
				while (listEntryTagsIt.hasNext()) {
					ProbandListEntryTag listEntryTag = listEntryTagsIt.next();
					Iterator<ProbandListEntryTagValue> tagValuesIt = listEntryTag.getTagValues().iterator();
					while (tagValuesIt.hasNext()) {
						ProbandListEntryTagValue tagValue = tagValuesIt.next();
						InputFieldValue value = tagValue.getValue();
						if (value.getSelectionValues().contains(originalSelectionSetValue)) {
							ServiceUtil.checkTrialLocked(tagValue.getListEntry().getTrial());
							ServiceUtil.checkProbandLocked(tagValue.getListEntry().getProband());
						}
					}
				}
			}
			ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
			ECRFDao ecrfDao = this.getECRFDao();
			Iterator<ECRFField> ecrfFieldsIt = inputField.getEcrfFields().iterator();
			while (ecrfFieldsIt.hasNext()) {
				ECRFField ecrfField = ecrfFieldsIt.next();
				Iterator<ECRFFieldValue> fieldValuesIt = ecrfField.getFieldValues().iterator();
				while (fieldValuesIt.hasNext()) {
					ECRFFieldValue fieldValue = fieldValuesIt.next();
					InputFieldValue value = fieldValue.getValue();
					if (value.getSelectionValues().contains(originalSelectionSetValue)) {
						if (checkProbandTrialLocked) {
							ServiceUtil.checkTrialLocked(fieldValue.getListEntry().getTrial());
							ServiceUtil.checkProbandLocked(fieldValue.getListEntry().getProband());
						}
						ServiceUtil.checkLockedEcrfs(ecrfField.getEcrf(), ecrfStatusEntryDao, ecrfDao);
					}
				}
			}
		}
	}

	private void lockInputFieldParents(InputField inputField) {
		ArrayList<Trial> trials = new ArrayList<Trial>();
		TreeMap<Long, ECRF> ecrfs = new TreeMap<Long, ECRF>();
		Iterator<Inquiry> inquiriesIt = inputField.getInquiries().iterator();
		while (inquiriesIt.hasNext()) {
			trials.add(inquiriesIt.next().getTrial());
		}
		Iterator<ProbandListEntryTag> listEntryTagsIt = inputField.getListEntryTags().iterator();
		while (listEntryTagsIt.hasNext()) {
			trials.add(listEntryTagsIt.next().getTrial());
		}
		Iterator<ECRFField> ecrfFieldsIt = inputField.getEcrfFields().iterator();
		while (ecrfFieldsIt.hasNext()) {
			ECRFField ecrfField = ecrfFieldsIt.next();
			trials.add(ecrfField.getTrial());
			ecrfs.put(ecrfField.getEcrf().getId(), ecrfField.getEcrf());
		}
		Iterator<InputFieldSelectionSetValue> selectionSetValuesIt = inputField.getSelectionSetValues().iterator();
		while (selectionSetValuesIt.hasNext()) {
			Iterator<StratificationRandomizationList> randomizationListsIt = selectionSetValuesIt.next().getRandomizationLists().iterator();
			while (randomizationListsIt.hasNext()) {
				trials.add(randomizationListsIt.next().getTrial());
			}
		}
		lockTrials(trials);
		ECRFDao ecrfDao = this.getECRFDao();
		Iterator<ECRF> ecrfsIt = ecrfs.values().iterator();
		while (ecrfsIt.hasNext()) {
			ecrfDao.lock(ecrfsIt.next(), LockMode.PESSIMISTIC_WRITE);
		}
	}

	private void lockTrials(Collection<Trial> trials) {
		// by id, so concurrent writes locking several trials cannot deadlock
		TreeMap<Long, Trial> trialMap = new TreeMap<Long, Trial>();
		Iterator<Trial> it = trials.iterator();
		while (it.hasNext()) {
			Trial trial = it.next();
			trialMap.put(trial.getId(), trial);
		}
		TrialDao trialDao = this.getTrialDao();
		Iterator<Trial> trialsIt = trialMap.values().iterator();
		while (trialsIt.hasNext()) {
			trialDao.lock(trialsIt.next(), LockMode.PESSIMISTIC_WRITE);
		}
	}

	private void checkValidationErrorMsg(boolean required, String validationErrorMsg) throws ServiceException {
		if (required) {
			if (CommonUtil.isEmptyString(validationErrorMsg)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALIDATION_ERROR_MESSAGE_REQUIRED);
			}
		} else {
			if (validationErrorMsg != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALIDATION_ERROR_MESSAGE_NOT_NULL);
			}
		}
	}

	private InputFieldSelectionSetValueOutVO deleteSelectionSetValueHelper(InputField inputField, Long selectionSetValueId, boolean deleteCascade, boolean checkProbandTrialLocked,
			Timestamp now, User user) throws Exception {
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		InputFieldSelectionSetValueDao selectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		InputFieldSelectionSetValue selectionSetValue = CheckIDUtil.checkInputFieldSelectionSetValueId(selectionSetValueId, selectionSetValueDao);
		InputFieldSelectionSetValueOutVO result = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
		if (inputField == null) {
			inputField = selectionSetValue.getField();
		}
		if (deleteCascade) {
			InquiryValueDao inquiryValueDao = this.getInquiryValueDao();
			Iterator<Inquiry> inquiriesIt = inputField.getInquiries().iterator();
			while (inquiriesIt.hasNext()) {
				Inquiry inquiry = inquiriesIt.next();
				boolean removed = false;
				Iterator<InquiryValue> inquiryValuesIt = inquiry.getInquiryValues().iterator();
				while (inquiryValuesIt.hasNext()) {
					InquiryValue inquiryValue = inquiryValuesIt.next();
					InputFieldValue value = inquiryValue.getValue();
					if (value.removeSelectionValues(selectionSetValue)) {
						if (checkProbandTrialLocked) {
							ServiceUtil.checkTrialLocked(inquiryValue.getInquiry().getTrial());
							ServiceUtil.checkProbandLocked(inquiryValue.getProband());
						}
						logSystemMessage(inquiryValue.getProband(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_DELETED, result, null, journalEntryDao);
						CoreUtil.modifyVersion(inquiryValue, inquiryValue.getVersion(), now, user);
						inquiryValueDao.update(inquiryValue);
						removed = true;
					}
				}
				if (removed) {
					logSystemMessage(inquiry.getTrial(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_DELETED, result, null, journalEntryDao);
				}
			}
			StratificationRandomizationListDao stratificationRandomizationListDao = this.getStratificationRandomizationListDao();
			RandomizationListCodeDao randomizationListCodeDao = this.getRandomizationListCodeDao();
			RandomizationListCodeValueDao randomizationListCodeValueDao = this.getRandomizationListCodeValueDao();
			Iterator<StratificationRandomizationList> randomizationListsIt = selectionSetValue.getRandomizationLists().iterator();
			while (randomizationListsIt.hasNext()) {
				StratificationRandomizationList randomizationList = randomizationListsIt.next();
				Trial trial = randomizationList.getTrial();
				if (checkProbandTrialLocked) {
					ServiceUtil.checkTrialLocked(trial);
				}
				StratificationRandomizationListOutVO randomizationListVO = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(randomizationList);
				logSystemMessage(trial, result, now, user, SystemMessageCodes.SELECTION_SET_VALUE_DELETED_STRATIFICATION_RANDOMIZATION_LIST_DELETED, randomizationListVO, null,
						journalEntryDao);
				trial.removeRandomizationLists(randomizationList);
				ServiceUtil.removeStratificationRandomizationList(randomizationList, true, stratificationRandomizationListDao,
						randomizationListCodeDao, randomizationListCodeValueDao);
			}
			selectionSetValue.getRandomizationLists().clear();
			ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
			Iterator<ProbandListEntryTag> listEntryTagsIt = inputField.getListEntryTags().iterator();
			while (listEntryTagsIt.hasNext()) {
				ProbandListEntryTag listEntryTag = listEntryTagsIt.next();
				boolean removed = false;
				Iterator<ProbandListEntryTagValue> tagValuesIt = listEntryTag.getTagValues().iterator();
				while (tagValuesIt.hasNext()) {
					ProbandListEntryTagValue tagValue = tagValuesIt.next();
					InputFieldValue value = tagValue.getValue();
					if (value.removeSelectionValues(selectionSetValue)) {
						if (checkProbandTrialLocked) {
							ServiceUtil.checkTrialLocked(tagValue.getListEntry().getTrial());
							ServiceUtil.checkProbandLocked(tagValue.getListEntry().getProband());
						}
						logSystemMessage(tagValue.getListEntry().getProband(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_DELETED, result, null,
								journalEntryDao);
						CoreUtil.modifyVersion(tagValue, tagValue.getVersion(), now, user);
						probandListEntryTagValueDao.update(tagValue);
						removed = true;
					}
				}
				if (removed) {
					logSystemMessage(listEntryTag.getTrial(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_DELETED, result, null, journalEntryDao);
				}
			}
			ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
			ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
			ECRFDao ecrfDao = this.getECRFDao();
			Iterator<ECRFField> ecrfFieldsIt = inputField.getEcrfFields().iterator();
			while (ecrfFieldsIt.hasNext()) {
				ECRFField ecrfField = ecrfFieldsIt.next();
				boolean removed = false;
				Iterator<ECRFFieldValue> fieldValuesIt = ecrfField.getFieldValues().iterator();
				while (fieldValuesIt.hasNext()) {
					ECRFFieldValue fieldValue = fieldValuesIt.next();
					InputFieldValue value = fieldValue.getValue();
					if (value.removeSelectionValues(selectionSetValue)) {
						if (checkProbandTrialLocked) {
							ServiceUtil.checkTrialLocked(fieldValue.getListEntry().getTrial());
							ServiceUtil.checkProbandLocked(fieldValue.getListEntry().getProband());
						}
						ServiceUtil.checkLockedEcrfs(ecrfField.getEcrf(), ecrfStatusEntryDao, ecrfDao);
						logSystemMessage(fieldValue.getListEntry().getProband(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_DELETED, result, null,
								journalEntryDao);
						CoreUtil.modifyVersion(fieldValue, fieldValue.getVersion(), now, user);
						ecrfFieldValueDao.update(fieldValue);
						removed = true;
					}
				}
				if (removed) {
					logSystemMessage(ecrfField.getTrial(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_DELETED, result, null, journalEntryDao);
				}
			}
		}
		inputField.removeSelectionSetValues(selectionSetValue);
		selectionSetValue.setField(null);
		selectionSetValueDao.remove(selectionSetValue);
		ServiceUtil.logSystemMessage(inputField, result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_DELETED, result, null, journalEntryDao);
		return result;
	}

	@Override
	protected InputFieldOutVO handleAddInputField(AuthenticationVO auth, InputFieldInVO newInputField)
			throws Exception {
		checkAddInputFieldInput(newInputField);
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		InputField inputField = inputFieldDao.inputFieldInVOToEntity(newInputField);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(inputField, now, user);
		inputField = inputFieldDao.create(inputField);
		InputFieldOutVO result = inputFieldDao.toInputFieldOutVO(inputField);
		ServiceUtil.logSystemMessage(inputField, result, now, user, SystemMessageCodes.INPUT_FIELD_CREATED, result, null, this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(newInputField.getName(), newInputField.getTitle(), newInputField.getTopComment(), newInputField.getBottomComment(), newInputField.getTextPreset(), newInputField.getValidationErrorMsg()));
		return result;
	}

	@Override
	protected InputFieldSelectionSetValueOutVO handleAddSelectionSetValue(
			AuthenticationVO auth, InputFieldSelectionSetValueInVO newSelectionSetValue)
			throws Exception {
		// lock the field first, like updateSelectionSetValue, so its type and existing values checked below cannot change meanwhile
		CheckIDUtil.checkInputFieldId(newSelectionSetValue.getFieldId(), this.getInputFieldDao(), LockMode.PESSIMISTIC_WRITE);
		checkAddSelectionSetValueInput(newSelectionSetValue, true);
		InputFieldSelectionSetValueDao selectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		InputFieldSelectionSetValue selectionSetValue = selectionSetValueDao.inputFieldSelectionSetValueInVOToEntity(newSelectionSetValue);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(selectionSetValue, now, user);
		selectionSetValue = selectionSetValueDao.create(selectionSetValue);
		InputFieldSelectionSetValueOutVO result = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
		ServiceUtil.logSystemMessage(selectionSetValue.getField(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_CREATED, result, null,
				this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(newSelectionSetValue.getName(), newSelectionSetValue.getRow(), newSelectionSetValue.getColumn()));
		return result;
	}

	@Override
	protected InputFieldOutVO handleAddUpdateInputField(AuthenticationVO auth, InputFieldInVO modifiedInputField, Set<InputFieldSelectionSetValueInVO> modifiedSelectionSetValues,
			Set<InputFieldUnitInVO> modifiedUnits)
			throws Exception {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		HashSet<Long> originalSelectionSetValueIds;
		HashSet<Long> originalUnitIds = new HashSet<Long>();
		InputFieldOutVO original;
		InputField inputField;
		boolean update;
		if (modifiedInputField.getId() != null) {
			InputField originalInputField = CheckIDUtil.checkInputFieldId(modifiedInputField.getId(), inputFieldDao, LockMode.PESSIMISTIC_WRITE);
			checkUpdateInputFieldInput(modifiedInputField, originalInputField, false, modifiedUnits == null); // the replaced selection set values and units are checked one by one below
			original = inputFieldDao.toInputFieldOutVO(originalInputField);
			Collection<InputFieldSelectionSetValue> originalSelectionSetValues = originalInputField.getSelectionSetValues();
			originalSelectionSetValueIds = new HashSet<Long>(originalSelectionSetValues.size());
			Iterator<InputFieldSelectionSetValue> it = originalSelectionSetValues.iterator();
			while (it.hasNext()) {
				originalSelectionSetValueIds.add(it.next().getId());
			}
			Iterator<InputFieldUnit> originalUnitsIt = originalInputField.getUnits().iterator();
			while (originalUnitsIt.hasNext()) {
				originalUnitIds.add(originalUnitsIt.next().getId());
			}
			inputFieldDao.evict(originalInputField);
			inputField = inputFieldDao.inputFieldInVOToEntity(modifiedInputField);
			CoreUtil.modifyVersion(originalInputField, inputField, now, user);
			inputFieldDao.update(inputField);
			update = true;
		} else {
			checkAddInputFieldInput(modifiedInputField);
			originalSelectionSetValueIds = new HashSet<Long>();
			original = null;
			inputField = inputFieldDao.inputFieldInVOToEntity(modifiedInputField);
			CoreUtil.modifyVersion(inputField, now, user);
			inputField = inputFieldDao.create(inputField, LockMode.PESSIMISTIC_WRITE); // required here, as load(..,lockMode) will not work with created entities
			update = false;
		}
		InputFieldSelectionSetValueDao selectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Iterator<Long> originalSelectionSetValueIdsIt;
		if (modifiedSelectionSetValues != null && modifiedSelectionSetValues.size() > 0) {
			HashSet<Long> selectionSetValueIdDupeCheck = new HashSet<Long>(modifiedSelectionSetValues.size());
			Iterator<InputFieldSelectionSetValueInVO> it = modifiedSelectionSetValues.iterator();
			ArrayList<InputFieldSelectionSetValueInVO> selectionSetValueIns = new ArrayList<InputFieldSelectionSetValueInVO>(modifiedSelectionSetValues.size());
			while (it.hasNext()) {
				InputFieldSelectionSetValueInVO modifiedSelectionSetValue = it.next();
				if (modifiedSelectionSetValue != null) {
					if (modifiedSelectionSetValue.getId() != null) {
						if (!update) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_ID_NOT_NULL, modifiedSelectionSetValue.getId().toString());
						}
						if (!selectionSetValueIdDupeCheck.add(modifiedSelectionSetValue.getId())) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_DUPLICATE_ID, modifiedSelectionSetValue.getId().toString());
						}
						originalSelectionSetValueIds.remove(modifiedSelectionSetValue.getId());
						selectionSetValueIns.add(modifiedSelectionSetValue);
					} else {
						if (update) {
							InputField selectionSetValueInputField = CheckIDUtil.checkInputFieldId(modifiedSelectionSetValue.getFieldId(), inputFieldDao);
							if (!inputField.equals(selectionSetValueInputField)) {
								throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_FOR_WRONG_INPUT_FIELD,
										CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(selectionSetValueInputField)));
							}
							selectionSetValueIns.add(modifiedSelectionSetValue);
						} else {
							if (modifiedSelectionSetValue.getFieldId() != null) {
								throw L10nUtil.initServiceException(ServiceExceptionCodes.SELECTION_SET_VALUE_FIELD_ID_NOT_NULL, modifiedSelectionSetValue.getFieldId().toString());
							}
							InputFieldSelectionSetValueInVO newSelectionSetValue = new InputFieldSelectionSetValueInVO(modifiedSelectionSetValue);
							newSelectionSetValue.setFieldId(inputField.getId());
							selectionSetValueIns.add(newSelectionSetValue);
						}
					}
				}
			}
			originalSelectionSetValueIdsIt = originalSelectionSetValueIds.iterator();
			while (originalSelectionSetValueIdsIt.hasNext()) {
				deleteSelectionSetValueHelper(inputField, originalSelectionSetValueIdsIt.next(), true, false, now, user);
			}
			it = selectionSetValueIns.iterator();
			while (it.hasNext()) {
				InputFieldSelectionSetValueInVO modifiedSelectionSetValue = it.next();
				InputFieldSelectionSetValue selectionSetValue;
				InputFieldSelectionSetValueOutVO selectionSetValueVO;
				if (modifiedSelectionSetValue.getId() != null) {
					InputFieldSelectionSetValue originalSelectionSetValue = CheckIDUtil.checkInputFieldSelectionSetValueId(modifiedSelectionSetValue.getId(),
							selectionSetValueDao);
					checkUpdateSelectionSetValueInput(originalSelectionSetValue, modifiedSelectionSetValue, false, false);
					InputFieldSelectionSetValueOutVO originalSelectionSetValueVO = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(originalSelectionSetValue);
					selectionSetValueDao.evict(originalSelectionSetValue);
					selectionSetValue = selectionSetValueDao.inputFieldSelectionSetValueInVOToEntity(modifiedSelectionSetValue);
					CoreUtil.modifyVersion(originalSelectionSetValue, selectionSetValue, now, user);
					selectionSetValueDao.update(selectionSetValue);
					selectionSetValueVO = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
					if (ServiceUtil.LOG_ADD_UPDATE_INPUT_FIELD_NO_DIFF
							|| !InputFieldSelectionSetValueOutVO.equalsExcluding(originalSelectionSetValueVO, selectionSetValueVO, CoreUtil.VO_VERSION_EQUALS_EXCLUDES, true,
									true)) {
						ServiceUtil.logSystemMessage(selectionSetValue.getField(), selectionSetValueVO.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_UPDATED,
								selectionSetValueVO, originalSelectionSetValueVO,
								journalEntryDao);
					}
				} else {
					checkAddSelectionSetValueInput(modifiedSelectionSetValue, false);
					selectionSetValue = selectionSetValueDao.inputFieldSelectionSetValueInVOToEntity(modifiedSelectionSetValue);
					CoreUtil.modifyVersion(selectionSetValue, now, user);
					selectionSetValue = selectionSetValueDao.create(selectionSetValue);
					selectionSetValueVO = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
					ServiceUtil.logSystemMessage(selectionSetValue.getField(), selectionSetValueVO.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_CREATED,
							selectionSetValueVO, null,
							journalEntryDao);
					modifiedSelectionSetValue.setId(selectionSetValue.getId()); //for deferred constraints checks
				}
			}
			it = selectionSetValueIns.iterator();
			while (it.hasNext()) {
				InputFieldSelectionSetValueInVO modifiedSelectionSetValue = it.next();
				checkSelectionSetValueInputDeferredConstraints(inputField, modifiedSelectionSetValue);
			}
		} else {
			if (!InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType()) || !inputField.getLearn()) { // dont't drop learned values
				originalSelectionSetValueIdsIt = originalSelectionSetValueIds.iterator();
				while (originalSelectionSetValueIdsIt.hasNext()) {
					deleteSelectionSetValueHelper(inputField, originalSelectionSetValueIdsIt.next(), true, false, now, user);
				}
			}
		}
		if (modifiedUnits != null) { // null: a client that does not know units leaves them as they are
			setUnits(inputField, modifiedUnits, originalUnitIds, update, now, user);
		}
		CoreUtil.getUserContext().voMapClear();
		InputFieldOutVO result = inputFieldDao.toInputFieldOutVO(inputField);
		if (!update || ServiceUtil.LOG_ADD_UPDATE_INPUT_FIELD_NO_DIFF || !InputFieldOutVO.equalsExcluding(original, result, CoreUtil.VO_VERSION_EQUALS_EXCLUDES, true, true)) {
			ServiceUtil.logSystemMessage(inputField, result, now, user, update ? SystemMessageCodes.INPUT_FIELD_UPDATED : SystemMessageCodes.INPUT_FIELD_CREATED, result,
					original, journalEntryDao);
		}
		return result;
	}

	/**
	 * Replaces the units of the input field: the ones not given are deleted, which is refused if values use them.
	 */
	private void setUnits(InputField inputField, Set<InputFieldUnitInVO> modifiedUnits, HashSet<Long> originalUnitIds, boolean update, Timestamp now, User user) throws Exception {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		InputFieldUnitDao unitDao = this.getInputFieldUnitDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		HashSet<Long> unitIdDupeCheck = new HashSet<Long>(modifiedUnits.size());
		ArrayList<InputFieldUnitInVO> unitIns = new ArrayList<InputFieldUnitInVO>(modifiedUnits.size());
		Iterator<InputFieldUnitInVO> it = modifiedUnits.iterator();
		while (it.hasNext()) {
			InputFieldUnitInVO modifiedUnit = it.next();
			if (modifiedUnit == null) {
				continue;
			}
			if (modifiedUnit.getId() != null) {
				if (!update) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_ID_NOT_NULL, modifiedUnit.getId().toString());
				}
				if (!unitIdDupeCheck.add(modifiedUnit.getId())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_DUPLICATE_ID, modifiedUnit.getId().toString());
				}
				originalUnitIds.remove(modifiedUnit.getId());
				unitIns.add(modifiedUnit);
			} else if (update) {
				InputField unitInputField = CheckIDUtil.checkInputFieldId(modifiedUnit.getFieldId(), inputFieldDao);
				if (!inputField.equals(unitInputField)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_FOR_WRONG_INPUT_FIELD,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(unitInputField)));
				}
				unitIns.add(new InputFieldUnitInVO(modifiedUnit));
			} else {
				if (modifiedUnit.getFieldId() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_FIELD_ID_NOT_NULL, modifiedUnit.getFieldId().toString());
				}
				InputFieldUnitInVO newUnit = new InputFieldUnitInVO(modifiedUnit);
				newUnit.setFieldId(inputField.getId());
				unitIns.add(newUnit);
			}
		}
		Iterator<Long> originalUnitIdsIt = originalUnitIds.iterator();
		while (originalUnitIdsIt.hasNext()) {
			deleteUnitHelper(inputField, originalUnitIdsIt.next(), now, user);
		}
		checkInputFieldLimitsWithUnits(inputField, unitIns.size());
		it = unitIns.iterator();
		while (it.hasNext()) {
			InputFieldUnitInVO modifiedUnit = it.next();
			if (modifiedUnit.getId() != null) {
				InputFieldUnit originalUnit = CheckIDUtil.checkInputFieldUnitId(modifiedUnit.getId(), unitDao);
				checkUpdateUnitInput(originalUnit, modifiedUnit, false, false);
				InputFieldUnitOutVO originalUnitVO = unitDao.toInputFieldUnitOutVO(originalUnit);
				unitDao.evict(originalUnit);
				InputFieldUnit unit = unitDao.inputFieldUnitInVOToEntity(modifiedUnit);
				CoreUtil.modifyVersion(originalUnit, unit, now, user);
				unitDao.update(unit);
				InputFieldUnitOutVO unitVO = unitDao.toInputFieldUnitOutVO(unit);
				if (ServiceUtil.LOG_ADD_UPDATE_INPUT_FIELD_NO_DIFF
						|| !InputFieldUnitOutVO.equalsExcluding(originalUnitVO, unitVO, CoreUtil.VO_VERSION_EQUALS_EXCLUDES, true, true)) {
					ServiceUtil.logSystemMessage(unit.getField(), unitVO.getField(), now, user, SystemMessageCodes.INPUT_FIELD_UNIT_UPDATED, unitVO, originalUnitVO, journalEntryDao);
				}
			} else {
				checkUnitInput(inputField, modifiedUnit, false);
				InputFieldUnit unit = unitDao.inputFieldUnitInVOToEntity(modifiedUnit);
				CoreUtil.modifyVersion(unit, now, user);
				unit = unitDao.create(unit);
				InputFieldUnitOutVO unitVO = unitDao.toInputFieldUnitOutVO(unit);
				ServiceUtil.logSystemMessage(unit.getField(), unitVO.getField(), now, user, SystemMessageCodes.INPUT_FIELD_UNIT_CREATED, unitVO, null, journalEntryDao);
				modifiedUnit.setId(unit.getId()); // for the deferred constraints checks
			}
		}
		it = unitIns.iterator();
		while (it.hasNext()) {
			checkUnitInputDeferredConstraints(it.next());
		}
	}

	private void checkUnitNotUsed(InputFieldUnit unit) throws ServiceException {
		long valueCount = this.getInputFieldValueDao().getUnitCount(unit.getId());
		if (valueCount > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_IN_USE, InputFieldUnits.getName(unit), valueCount);
		}
	}

	private InputFieldUnitOutVO deleteUnitHelper(InputField inputField, Long unitId, Timestamp now, User user) throws Exception {
		InputFieldUnitDao unitDao = this.getInputFieldUnitDao();
		InputFieldUnit unit = CheckIDUtil.checkInputFieldUnitId(unitId, unitDao);
		checkUnitNotUsed(unit);
		InputFieldUnitOutVO result = unitDao.toInputFieldUnitOutVO(unit);
		ServiceUtil.removeFromInverseCollection(inputField.getUnits(), unit);
		unit.setField(null);
		unitDao.remove(unit);
		ServiceUtil.logSystemMessage(inputField, result.getField(), now, user, SystemMessageCodes.INPUT_FIELD_UNIT_DELETED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected InputFieldUnitOutVO handleAddUnit(AuthenticationVO auth, InputFieldUnitInVO newUnit) throws Exception {
		// lock the field first, like the value writes do, so its type, limits and existing units checked below cannot change meanwhile
		InputField inputField = CheckIDUtil.checkInputFieldId(newUnit.getFieldId(), this.getInputFieldDao(), LockMode.PESSIMISTIC_WRITE);
		checkUnitInput(inputField, newUnit, true);
		InputFieldUnitDao unitDao = this.getInputFieldUnitDao();
		checkInputFieldLimitsWithUnits(inputField, unitDao.getCount(inputField.getId()) + 1l);
		InputFieldUnit unit = unitDao.inputFieldUnitInVOToEntity(newUnit);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(unit, now, user);
		unit = unitDao.create(unit);
		InputFieldUnitOutVO result = unitDao.toInputFieldUnitOutVO(unit);
		ServiceUtil.logSystemMessage(unit.getField(), result.getField(), now, user, SystemMessageCodes.INPUT_FIELD_UNIT_CREATED, result, null, this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(newUnit.getName()));
		return result;
	}

	@Override
	protected InputFieldUnitOutVO handleUpdateUnit(AuthenticationVO auth, InputFieldUnitInVO modifiedUnit) throws Exception {
		// lock the field first, like the value writes do, so the saved values checked below cannot change meanwhile
		CheckIDUtil.checkInputFieldId(modifiedUnit.getFieldId(), this.getInputFieldDao(), LockMode.PESSIMISTIC_WRITE);
		InputFieldUnitDao unitDao = this.getInputFieldUnitDao();
		InputFieldUnit originalUnit = CheckIDUtil.checkInputFieldUnitId(modifiedUnit.getId(), unitDao);
		checkUpdateUnitInput(originalUnit, modifiedUnit,
				Settings.getBoolean(SettingCodes.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED, Bundle.SETTINGS, DefaultSettings.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED),
				true);
		InputFieldUnitOutVO original = unitDao.toInputFieldUnitOutVO(originalUnit);
		unitDao.evict(originalUnit);
		InputFieldUnit unit = unitDao.inputFieldUnitInVOToEntity(modifiedUnit);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalUnit, unit, now, user);
		unitDao.update(unit);
		CoreUtil.getUserContext().voMapClear(); // the field is cached with the original unit
		InputFieldUnitOutVO result = unitDao.toInputFieldUnitOutVO(unit);
		ServiceUtil.logSystemMessage(unit.getField(), result.getField(), now, user, SystemMessageCodes.INPUT_FIELD_UNIT_UPDATED, result, original, this.getJournalEntryDao());
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(modifiedUnit.getName()));
		return result;
	}

	/**
	 * A unit saved with a value cannot be deleted at all, as the value would lose its meaning.
	 */
	@Override
	protected InputFieldUnitOutVO handleDeleteUnit(AuthenticationVO auth, Long unitId, boolean defer, boolean force, String deferredDeleteReason) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		InputFieldUnitDao unitDao = this.getInputFieldUnitDao();
		InputFieldUnit unit = CheckIDUtil.checkInputFieldUnitId(unitId, unitDao);
		InputField inputField = CheckIDUtil.checkInputFieldId(unit.getField().getId(), this.getInputFieldDao(), LockMode.PESSIMISTIC_WRITE);
		if (force || !defer) {
			return deleteUnitHelper(inputField, unitId, now, user);
		}
		unitDao.refresh(unit);
		checkUnitNotUsed(unit);
		if (CommonUtil.isEmptyString(deferredDeleteReason)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.DEFERRED_DELETE_REASON_REQUIRED);
		}
		InputFieldUnitOutVO original = unitDao.toInputFieldUnitOutVO(unit);
		unit.setDeferredDelete(true);
		unit.setDeferredDeleteReason(deferredDeleteReason);
		CoreUtil.modifyVersion(unit, unit.getVersion(), now, user); // no opt. locking
		unitDao.update(unit);
		InputFieldUnitOutVO result = unitDao.toInputFieldUnitOutVO(unit);
		ServiceUtil.logSystemMessage(inputField, result.getField(), now, user, SystemMessageCodes.INPUT_FIELD_UNIT_MARKED_FOR_DELETION, result, original, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected InputFieldUnitOutVO handleGetUnit(AuthenticationVO auth, Long unitId) throws Exception {
		InputFieldUnitDao unitDao = this.getInputFieldUnitDao();
		return unitDao.toInputFieldUnitOutVO(CheckIDUtil.checkInputFieldUnitId(unitId, unitDao));
	}

	@Override
	protected Collection<InputFieldUnitOutVO> handleGetUnitList(AuthenticationVO auth, Long fieldId, Boolean preset, PSFVO psf) throws Exception {
		if (fieldId != null) {
			CheckIDUtil.checkInputFieldId(fieldId, this.getInputFieldDao());
		}
		InputFieldUnitDao unitDao = this.getInputFieldUnitDao();
		Collection units = unitDao.findByFieldPreset(fieldId, preset, psf);
		unitDao.toInputFieldUnitOutVOCollection(units);
		return units;
	}

	@Override
	protected long handleGetUnitCount(AuthenticationVO auth, Long fieldId) throws Exception {
		if (fieldId != null) {
			CheckIDUtil.checkInputFieldId(fieldId, this.getInputFieldDao());
		}
		return this.getInputFieldUnitDao().getCount(fieldId);
	}

	@Override
	protected long handleGetUnitValueCount(AuthenticationVO auth, Long unitId) throws Exception {
		CheckIDUtil.checkInputFieldUnitId(unitId, this.getInputFieldUnitDao());
		return this.getInputFieldValueDao().getUnitCount(unitId);
	}

	@Override
	protected void handleCheckInputFieldValue(
			AuthenticationVO auth, InputFieldValueVO dummyInputFieldValue) throws Exception {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		InputField inputField = CheckIDUtil.checkInputFieldId(dummyInputFieldValue.getFieldId(), inputFieldDao);
		Long unitId = InputFieldUnits.resolveUnitId(inputField, dummyInputFieldValue.getUnitId(), dummyInputFieldValue.getTextValue(), dummyInputFieldValue.getLongValue(),
				dummyInputFieldValue.getFloatValue(), null);
		ServiceUtil.checkInputFieldUnit(inputField, unitId, dummyInputFieldValue.getTextValue(), dummyInputFieldValue.getLongValue(), dummyInputFieldValue.getFloatValue(), null,
				inputFieldDao, this.getInputFieldUnitDao());
		ServiceUtil.checkInputFieldTextValue(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getTextValue(), inputFieldDao,
				this.getInputFieldSelectionSetValueDao());
		ServiceUtil.checkInputFieldBooleanValue(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getBooleanValue(), inputFieldDao);
		ServiceUtil.checkInputFieldLongValue(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getLongValue(), unitId, inputFieldDao);
		ServiceUtil.checkInputFieldFloatValue(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getFloatValue(), unitId, null, inputFieldDao);
		ServiceUtil.checkInputFieldDateValue(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getDateValue(), inputFieldDao);
		ServiceUtil.checkInputFieldTimeValue(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getTimeValue(), inputFieldDao);
		ServiceUtil.checkInputFieldTimestampValue(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getTimestampValue(), inputFieldDao);
		ServiceUtil.checkInputFieldInkValue(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getInkValues(), inputFieldDao);
		ServiceUtil.checkInputFieldFileValue(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getFileValueId(), dummyInputFieldValue.getFileValue(), null,
				inputFieldDao, this.getMimeTypeDao());
		ServiceUtil.checkInputFieldSelectionSetValues(inputField, dummyInputFieldValue.isOptional(), dummyInputFieldValue.getSelectionValueIds(), inputFieldDao,
				this.getInputFieldSelectionSetValueDao());
	}

	@Override
	protected InputFieldOutVO handleCloneInputField(AuthenticationVO auth, Long fieldId, String newName) throws Exception {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		InputField originalInputField = CheckIDUtil.checkInputFieldId(fieldId, inputFieldDao, LockMode.PESSIMISTIC_WRITE);
		InputFieldOutVO originalInputFieldVO = inputFieldDao.toInputFieldOutVO(originalInputField);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		InputFieldInVO inputFieldIn = new InputFieldInVO();
		inputFieldIn.setName(newName);
		if ((new InputFieldCollisionFinder(this.getInputFieldDao())).collides(inputFieldIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.FIELD_NAME_ALREADY_EXISTS);
		}
		InputField newInputField = InputField.Factory.newInstance();
		newInputField.setBooleanPreset(originalInputField.getBooleanPreset());
		newInputField.setTopCommentL10nKey(originalInputField.getTopCommentL10nKey());
		newInputField.setBottomCommentL10nKey(originalInputField.getBottomCommentL10nKey());
		newInputField.setDatePreset(originalInputField.getDatePreset());
		newInputField.setFieldType(originalInputField.getFieldType());
		newInputField.setFloatLowerLimit(originalInputField.getFloatLowerLimit());
		newInputField.setFloatPreset(originalInputField.getFloatPreset());
		newInputField.setFloatUpperLimit(originalInputField.getFloatUpperLimit());
		newInputField.setFloatPrecision(originalInputField.getFloatPrecision());
		newInputField.setLongLowerLimit(originalInputField.getLongLowerLimit());
		newInputField.setLongPreset(originalInputField.getLongPreset());
		newInputField.setLongUpperLimit(originalInputField.getLongUpperLimit());
		newInputField.setMaxDate(originalInputField.getMaxDate());
		newInputField.setMaxSelections(originalInputField.getMaxSelections());
		newInputField.setMaxTimestamp(originalInputField.getMaxTimestamp());
		newInputField.setUserTimeZone(originalInputField.isUserTimeZone());
		newInputField.setMaxTime(originalInputField.getMaxTime());
		newInputField.setMinDate(originalInputField.getMinDate());
		newInputField.setMinSelections(originalInputField.getMinSelections());
		newInputField.setMinTimestamp(originalInputField.getMinTimestamp());
		newInputField.setMinTime(originalInputField.getMinTime());
		newInputField.setLocalized(originalInputField.isLocalized());
		newInputField.setNameL10nKey(newName);
		newInputField.setExternalId(originalInputField.getExternalId());
		newInputField.setCategory(originalInputField.getCategory());
		newInputField.setRegExp(originalInputField.getRegExp());
		newInputField.setTextPresetL10nKey(originalInputField.getTextPresetL10nKey());
		newInputField.setTimestampPreset(originalInputField.getTimestampPreset());
		newInputField.setTimePreset(originalInputField.getTimePreset());
		newInputField.setTitleL10nKey(originalInputField.getTitleL10nKey());
		newInputField.setValidationErrorMsgL10nKey(originalInputField.getValidationErrorMsgL10nKey());
		newInputField.setLearn(originalInputField.getLearn());
		newInputField.setStrict(originalInputField.getStrict());
		newInputField.setWidth(originalInputField.getWidth());
		newInputField.setHeight(originalInputField.getHeight());
		newInputField.setFileName(originalInputField.getFileName());
		newInputField.setContentType(originalInputField.getContentType());
		newInputField.setData(originalInputField.getData());
		newInputField.setFileSize(originalInputField.getFileSize());
		newInputField.setPhoto(originalInputField.getPhoto());
		newInputField.setMatrixTransposed(originalInputField.getMatrixTransposed());
		newInputField.setAllowedMimeTypes(new ArrayList<MimeType>(originalInputField.getAllowedMimeTypes()));
		CoreUtil.modifyVersion(newInputField, now, user);
		newInputField = inputFieldDao.create(newInputField);
		InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Iterator<InputFieldSelectionSetValue> originalInputFieldSelectionSetValuesIt = originalInputField.getSelectionSetValues().iterator();
		while (originalInputFieldSelectionSetValuesIt.hasNext()) {
			InputFieldSelectionSetValue originalInputFieldSelectionSetValue = originalInputFieldSelectionSetValuesIt.next();
			InputFieldSelectionSetValueOutVO originalInputFieldSelectionSetValueVO = inputFieldSelectionSetValueDao
					.toInputFieldSelectionSetValueOutVO(originalInputFieldSelectionSetValue);
			InputFieldSelectionSetValue newInputFieldSelectionSetValue = InputFieldSelectionSetValue.Factory.newInstance();
			newInputFieldSelectionSetValue.setInkRegion(originalInputFieldSelectionSetValue.getInkRegion());
			newInputFieldSelectionSetValue.setLocalized(originalInputFieldSelectionSetValue.isLocalized());
			newInputFieldSelectionSetValue.setNameL10nKey(originalInputFieldSelectionSetValue.getNameL10nKey());
			newInputFieldSelectionSetValue.setPreset(originalInputFieldSelectionSetValue.isPreset());
			newInputFieldSelectionSetValue.setStrokesId(originalInputFieldSelectionSetValue.getStrokesId());
			newInputFieldSelectionSetValue.setRowL10nKey(originalInputFieldSelectionSetValue.getRowL10nKey());
			newInputFieldSelectionSetValue.setColumnL10nKey(originalInputFieldSelectionSetValue.getColumnL10nKey());
			newInputFieldSelectionSetValue.setValue(originalInputFieldSelectionSetValue.getValue());
			newInputFieldSelectionSetValue.setField(newInputField);
			newInputField.addSelectionSetValues(newInputFieldSelectionSetValue);
			CoreUtil.modifyVersion(newInputFieldSelectionSetValue, now, user);
			newInputFieldSelectionSetValue = inputFieldSelectionSetValueDao.create(newInputFieldSelectionSetValue);
			InputFieldSelectionSetValueOutVO newInputFieldSelectionSetValueVO = inputFieldSelectionSetValueDao.toInputFieldSelectionSetValueOutVO(newInputFieldSelectionSetValue);
			ServiceUtil.logSystemMessage(newInputFieldSelectionSetValue.getField(), newInputFieldSelectionSetValueVO.getField(), now, user,
					SystemMessageCodes.SELECTION_SET_VALUE_CLONED, newInputFieldSelectionSetValueVO,
					originalInputFieldSelectionSetValueVO,
					journalEntryDao);
		}
		InputFieldUnitDao unitDao = this.getInputFieldUnitDao();
		Iterator<InputFieldUnit> originalUnitsIt = InputFieldUnits.getUnits(originalInputField).iterator();
		while (originalUnitsIt.hasNext()) {
			InputFieldUnit originalUnit = originalUnitsIt.next();
			InputFieldUnit newUnit = InputFieldUnit.Factory.newInstance();
			newUnit.setValue(originalUnit.getValue());
			newUnit.setLocalized(originalUnit.isLocalized());
			newUnit.setNameL10nKey(originalUnit.getNameL10nKey());
			newUnit.setPreset(originalUnit.isPreset());
			newUnit.setPosition(originalUnit.getPosition());
			newUnit.setLongLowerLimit(originalUnit.getLongLowerLimit());
			newUnit.setLongUpperLimit(originalUnit.getLongUpperLimit());
			newUnit.setFloatLowerLimit(originalUnit.getFloatLowerLimit());
			newUnit.setFloatUpperLimit(originalUnit.getFloatUpperLimit());
			newUnit.setValidationErrorMsgL10nKey(originalUnit.getValidationErrorMsgL10nKey());
			newUnit.setField(newInputField);
			newInputField.addUnits(newUnit);
			CoreUtil.modifyVersion(newUnit, now, user);
			newUnit = unitDao.create(newUnit);
			InputFieldUnitOutVO newUnitVO = unitDao.toInputFieldUnitOutVO(newUnit);
			ServiceUtil.logSystemMessage(newInputField, newUnitVO.getField(), now, user, SystemMessageCodes.INPUT_FIELD_UNIT_CLONED, newUnitVO,
					unitDao.toInputFieldUnitOutVO(originalUnit), journalEntryDao);
		}
		InputFieldOutVO result = inputFieldDao.toInputFieldOutVO(newInputField);
		ServiceUtil.logSystemMessage(newInputField, result, now, user, SystemMessageCodes.INPUT_FIELD_CLONED, result, originalInputFieldVO, journalEntryDao);
		return result;
	}

	@Override
	protected InputFieldOutVO handleDeleteInputField(AuthenticationVO auth, Long inputFieldId,
			boolean defer, boolean force, String deferredDeleteReason) throws Exception {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		InputFieldOutVO result;
		// lock the field before counting its eCRF fields, inquiries and proband list attributes. if it may be deleted, lock the trials and eCRFs
		// the cascade changes first, top-down like the trial service writes adding them, so neither can race nor deadlock:
		InputField lockInputField = CheckIDUtil.checkInputFieldId(inputFieldId, inputFieldDao);
		if (force || !defer) {
			lockInputFieldParents(lockInputField);
		}
		inputFieldDao.refresh(lockInputField, LockMode.PESSIMISTIC_WRITE); // reload its collections, a child may have been added meanwhile
		if (!force && (defer
				|| this.getInquiryDao().getCountByField(inputFieldId) > 0
				|| this.getProbandListEntryTagDao().getCountByFieldStratificationRandomize(inputFieldId, null, null) > 0
				|| this.getECRFFieldDao().getCountByField(inputFieldId) > 0)) {
			InputField originalInputField = CheckIDUtil.checkInputFieldId(inputFieldId, inputFieldDao);
			InputFieldOutVO original = inputFieldDao.toInputFieldOutVO(originalInputField);
			inputFieldDao.evict(originalInputField);
			InputField inputField = CheckIDUtil.checkInputFieldId(inputFieldId, inputFieldDao, LockMode.PESSIMISTIC_WRITE);
			if (CommonUtil.isEmptyString(deferredDeleteReason)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEFERRED_DELETE_REASON_REQUIRED);
			}
			inputField.setDeferredDelete(true);
			inputField.setDeferredDeleteReason(deferredDeleteReason);
			CoreUtil.modifyVersion(inputField, inputField.getVersion(), now, user); // no opt. locking
			inputFieldDao.update(inputField);
			result = inputFieldDao.toInputFieldOutVO(inputField);
			ServiceUtil.logSystemMessage(inputField, result, now, user, SystemMessageCodes.INPUT_FIELD_MARKED_FOR_DELETION, result, original, journalEntryDao);
		} else {
			InputField inputField = CheckIDUtil.checkInputFieldId(inputFieldId, inputFieldDao, LockMode.PESSIMISTIC_WRITE);
			result = inputFieldDao.toInputFieldOutVO(inputField);
			boolean checkProbandTrialLocked = Settings.getBoolean(SettingCodes.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED, Bundle.SETTINGS,
					DefaultSettings.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED);
			InquiryDao inquiryDao = this.getInquiryDao();
			InquiryValueDao inquiryValueDao = this.getInquiryValueDao();
			InputFieldValueDao inputFieldValueDao = this.getInputFieldValueDao();
			Iterator<Inquiry> inquiriesIt = inputField.getInquiries().iterator();
			while (inquiriesIt.hasNext()) {
				Inquiry inquiry = inquiriesIt.next();
				Trial trial = inquiry.getTrial();
				if (checkProbandTrialLocked) {
					ServiceUtil.checkTrialLocked(trial);
				}
				trial.removeInquiries(inquiry);
				ServiceUtil.removeInquiry(inquiry, true, checkProbandTrialLocked, now, user, true, true, inquiryValueDao, inputFieldValueDao, journalEntryDao,
						inquiryDao);
			}
			inputField.getInquiries().clear();
			ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
			ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
			VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
			Iterator<ProbandListEntryTag> listEntryTagsIt = inputField.getListEntryTags().iterator();
			while (listEntryTagsIt.hasNext()) {
				ProbandListEntryTag probandListEntryTag = listEntryTagsIt.next();
				Trial trial = probandListEntryTag.getTrial();
				if (checkProbandTrialLocked) {
					ServiceUtil.checkTrialLocked(trial);
				}
				trial.removeListEntryTags(probandListEntryTag);
				ServiceUtil.removeProbandListEntryTag(probandListEntryTag, true, checkProbandTrialLocked, now, user, true, true, probandListEntryTagValueDao,
						inputFieldValueDao,
						journalEntryDao,
						probandListEntryTagDao,
						visitScheduleItemDao);
			}
			inputField.getListEntryTags().clear();
			ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
			NotificationDao notificationDao = this.getNotificationDao();
			NotificationRecipientDao notificationRecipientDao = this.getNotificationRecipientDao();
			ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
			ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
			ECRFDao ecrfDao = this.getECRFDao();
			Iterator<ECRFField> ecrfFieldsIt = inputField.getEcrfFields().iterator();
			while (ecrfFieldsIt.hasNext()) {
				ECRFField ecrfField = ecrfFieldsIt.next();
				Trial trial = ecrfField.getTrial();
				if (checkProbandTrialLocked) {
					ServiceUtil.checkTrialLocked(trial);
				}
				ServiceUtil.checkLockedEcrfs(ecrfField.getEcrf(), ecrfStatusEntryDao, ecrfDao);
				trial.removeEcrfFields(ecrfField);
				ecrfField.getEcrf().removeEcrfFields(ecrfField);
				ServiceUtil.removeEcrfField(ecrfField, true, checkProbandTrialLocked, now, user, true, true, ecrfFieldValueDao, ecrfFieldStatusEntryDao, inputFieldValueDao,
						journalEntryDao,
						ecrfFieldDao, notificationDao, notificationRecipientDao);
			}
			inputField.getEcrfFields().clear();
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao = this.getInputFieldSelectionSetValueDao();
			StratificationRandomizationListDao stratificationRandomizationListDao = this.getStratificationRandomizationListDao();
			RandomizationListCodeDao randomizationListCodeDao = this.getRandomizationListCodeDao();
			RandomizationListCodeValueDao randomizationListCodeValueDao = this.getRandomizationListCodeValueDao();
			Iterator<InputFieldSelectionSetValue> selectionSetValuesit = inputField.getSelectionSetValues().iterator();
			while (selectionSetValuesit.hasNext()) {
				InputFieldSelectionSetValue selectionSetValue = selectionSetValuesit.next();
				selectionSetValue.setField(null);
				Iterator<StratificationRandomizationList> randomizationListsIt = selectionSetValue.getRandomizationLists().iterator();
				while (randomizationListsIt.hasNext()) {
					StratificationRandomizationList randomizationList = randomizationListsIt.next();
					Trial trial = randomizationList.getTrial();
					if (checkProbandTrialLocked) {
						ServiceUtil.checkTrialLocked(trial);
					}
					StratificationRandomizationListOutVO randomizationListVO = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(randomizationList);
					logSystemMessage(trial, result, now, user, SystemMessageCodes.INPUT_FIELD_DELETED_STRATIFICATION_RANDOMIZATION_LIST_DELETED, randomizationListVO, null,
							journalEntryDao);
					trial.removeRandomizationLists(randomizationList);
					ServiceUtil.removeStratificationRandomizationList(randomizationList, true, stratificationRandomizationListDao,
							randomizationListCodeDao, randomizationListCodeValueDao);
				}
				selectionSetValue.getRandomizationLists().clear();
				inputFieldSelectionSetValueDao.remove(selectionSetValue);
			}
			inputField.getSelectionSetValues().clear();
			InputFieldUnitDao unitDao = this.getInputFieldUnitDao();
			Iterator<InputFieldUnit> unitsIt = inputField.getUnits().iterator();
			while (unitsIt.hasNext()) {
				InputFieldUnit unit = unitsIt.next();
				unit.setField(null);
				unitDao.remove(unit); // the values using it were removed above
			}
			inputField.getUnits().clear();
			JobDao jobDao = this.getJobDao();
			Iterator<Job> jobsIt = inputField.getJobs().iterator();
			while (jobsIt.hasNext()) {
				Job job = jobsIt.next();
				job.setInputField(null);
				jobDao.remove(job);
			}
			inputField.getJobs().clear();
			Iterator<JournalEntry> journalEntriesIt = inputField.getJournalEntries().iterator();
			while (journalEntriesIt.hasNext()) {
				JournalEntry journalEntry = journalEntriesIt.next();
				journalEntry.setInputField(null);
				journalEntryDao.remove(journalEntry);
			}
			inputField.getJournalEntries().clear();
			inputFieldDao.remove(inputField);
			logSystemMessage(user, result, now, user, SystemMessageCodes.INPUT_FIELD_DELETED, result, null, journalEntryDao);
		}
		return result;
	}

	@Override
	protected InputFieldSelectionSetValueOutVO handleDeleteSelectionSetValue(
			AuthenticationVO auth, Long selectionSetValueId, boolean defer, boolean force, String deferredDeleteReason) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		InputFieldSelectionSetValueOutVO result;
		// lock the trials of the stratification randomization lists removed below, then the field, like the answer writes do,
		// so the saved answers counted and stripped below cannot change meanwhile:
		InputFieldSelectionSetValue lockSelectionSetValue = CheckIDUtil.checkInputFieldSelectionSetValueId(selectionSetValueId, this.getInputFieldSelectionSetValueDao());
		ArrayList<Trial> randomizationListTrials = new ArrayList<Trial>();
		Iterator<StratificationRandomizationList> randomizationListsIt = lockSelectionSetValue.getRandomizationLists().iterator();
		while (randomizationListsIt.hasNext()) {
			randomizationListTrials.add(randomizationListsIt.next().getTrial());
		}
		lockTrials(randomizationListTrials);
		CheckIDUtil.checkInputFieldId(lockSelectionSetValue.getField().getId(), this.getInputFieldDao(), LockMode.PESSIMISTIC_WRITE);
		this.getInputFieldSelectionSetValueDao().refresh(lockSelectionSetValue); // a randomization list may have been added meanwhile
		if (!force && (defer
				|| this.getInputFieldValueDao().getCount(selectionSetValueId) > 0)) {
			InputFieldSelectionSetValueDao selectionSetValueDao = this.getInputFieldSelectionSetValueDao();
			InputFieldSelectionSetValue originalSelectionSetValue = CheckIDUtil.checkInputFieldSelectionSetValueId(selectionSetValueId, selectionSetValueDao);
			InputFieldSelectionSetValueOutVO original = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(originalSelectionSetValue);
			selectionSetValueDao.evict(originalSelectionSetValue);
			InputFieldSelectionSetValue selectionSetValue = CheckIDUtil.checkInputFieldSelectionSetValueId(selectionSetValueId, selectionSetValueDao);
			if (CommonUtil.isEmptyString(deferredDeleteReason)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEFERRED_DELETE_REASON_REQUIRED);
			}
			selectionSetValue.setDeferredDelete(true);
			selectionSetValue.setDeferredDeleteReason(deferredDeleteReason);
			CoreUtil.modifyVersion(selectionSetValue, selectionSetValue.getVersion(), now, user); // no opt. locking
			selectionSetValueDao.update(selectionSetValue);
			result = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
			ServiceUtil.logSystemMessage(selectionSetValue.getField(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_MARKED_FOR_DELETION, result, original,
					this.getJournalEntryDao());
		} else {
			result = deleteSelectionSetValueHelper(null, selectionSetValueId, true,
					Settings.getBoolean(SettingCodes.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED, Bundle.SETTINGS,
							DefaultSettings.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED),
					now, user);
		}
		return result;
	}

	@Override
	protected Collection<ECRFFieldOutVO> handleGetEcrfFieldList(AuthenticationVO auth, Long fieldId, PSFVO psf) throws Exception {
		if (fieldId != null) {
			CheckIDUtil.checkInputFieldId(fieldId, this.getInputFieldDao());
		}
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		Collection ecrfFields = ecrfFieldDao.findByTrialField(null, fieldId, psf);
		ecrfFieldDao.toECRFFieldOutVOCollection(ecrfFields);
		return ecrfFields;
	}

	@Override
	protected long handleGetEcrfFieldMaxSelectionSetValueCount(AuthenticationVO auth, Long trialId) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		return this.getInputFieldDao().getEcrfFieldMaxSelectionSetValueCount(trialId);
	}

	@Override
	protected long handleGetInquiryMaxSelectionSetValueCount(AuthenticationVO auth, Long trialId) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		return this.getInputFieldDao().getInquiryMaxSelectionSetValueCount(trialId);
	}

	@Override
	protected long handleGetEcrfFieldValueCount(AuthenticationVO auth, Long ecrfFieldId, boolean excludeAuditTrail) throws Exception {
		CheckIDUtil.checkEcrfFieldId(ecrfFieldId, this.getECRFFieldDao());
		return this.getECRFFieldValueDao().getCount(ecrfFieldId, excludeAuditTrail);
	}

	@Override
	protected InputFieldOutVO handleGetInputField(AuthenticationVO auth, Long inputFieldId)
			throws Exception {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		InputField inputField = CheckIDUtil.checkInputFieldId(inputFieldId, inputFieldDao);
		InputFieldOutVO result = inputFieldDao.toInputFieldOutVO(inputField);
		return result;
	}

	@Override
	protected Collection<InputFieldOutVO> handleGetInputFieldList(AuthenticationVO auth, Long fieldId, PSFVO psf) throws Exception {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		if (fieldId != null) {
			CheckIDUtil.checkInputFieldId(fieldId, inputFieldDao);
		}
		Collection inputFields = inputFieldDao.findById(fieldId, psf);
		inputFieldDao.toInputFieldOutVOCollection(inputFields);
		return inputFields;
	}

	@Override
	protected long handleGetInputFieldValueCount(AuthenticationVO auth, Long selectionSetValueId) throws Exception {
		CheckIDUtil.checkInputFieldSelectionSetValueId(selectionSetValueId, this.getInputFieldSelectionSetValueDao());
		return this.getInputFieldValueDao().getCount(selectionSetValueId);
	}

	@Override
	protected Collection<InquiryOutVO> handleGetInquiryList(AuthenticationVO auth, Long fieldId,
			PSFVO psf) throws Exception {
		if (fieldId != null) {
			CheckIDUtil.checkInputFieldId(fieldId, this.getInputFieldDao());
		}
		InquiryDao inquiryDao = this.getInquiryDao();
		Collection inquiries = inquiryDao.findByTrialField(null, fieldId, psf);
		inquiryDao.toInquiryOutVOCollection(inquiries);
		return inquiries;
	}

	@Override
	protected long handleGetInquiryValueCount(AuthenticationVO auth, Long inquiryId) throws Exception {
		CheckIDUtil.checkInquiryId(inquiryId, this.getInquiryDao());
		return this.getInquiryValueDao().getCount(inquiryId);
	}

	@Override
	protected Collection<ProbandListEntryTagOutVO> handleGetProbandListEntryTagList(
			AuthenticationVO auth, Long fieldId, PSFVO psf) throws Exception {
		if (fieldId != null) {
			CheckIDUtil.checkInputFieldId(fieldId, this.getInputFieldDao());
		}
		ProbandListEntryTagDao listEntryTagDao = this.getProbandListEntryTagDao();
		Collection listEntryTags = listEntryTagDao.findByTrialFieldJs(null, fieldId, false, null, psf);
		listEntryTagDao.toProbandListEntryTagOutVOCollection(listEntryTags);
		return listEntryTags;
	}

	@Override
	protected long handleGetProbandListEntryTagValueCount(AuthenticationVO auth, Long probandListEntryTagId) throws Exception {
		CheckIDUtil.checkProbandListEntryTagId(probandListEntryTagId, this.getProbandListEntryTagDao());
		return this.getProbandListEntryTagValueDao().getCount(null, probandListEntryTagId);
	}

	@Override
	protected InputFieldSelectionSetValueOutVO handleGetSelectionSetValue(
			AuthenticationVO auth, Long selectionSetValueId) throws Exception {
		InputFieldSelectionSetValueDao selectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		InputFieldSelectionSetValue selectionSetValue = CheckIDUtil.checkInputFieldSelectionSetValueId(selectionSetValueId, selectionSetValueDao);
		InputFieldSelectionSetValueOutVO result = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
		return result;
	}

	@Override
	protected long handleGetSelectionSetValueCount(AuthenticationVO auth, Long fieldId, Boolean preset) throws Exception {
		if (fieldId != null) {
			CheckIDUtil.checkInputFieldId(fieldId, this.getInputFieldDao());
		}
		return this.getInputFieldSelectionSetValueDao().getCount(fieldId, preset);
	}

	@Override
	protected Collection<InputFieldSelectionSetValueOutVO> handleGetSelectionSetValueList(AuthenticationVO auth, Long fieldId, Boolean preset,
			PSFVO psf) throws Exception {
		if (fieldId != null) {
			CheckIDUtil.checkInputFieldId(fieldId, this.getInputFieldDao());
		}
		InputFieldSelectionSetValueDao selectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		Collection selectionSetValues = selectionSetValueDao.findByFieldPreset(fieldId, preset, psf);
		selectionSetValueDao.toInputFieldSelectionSetValueOutVOCollection(selectionSetValues);
		return selectionSetValues;
	}

	@Override
	protected InputFieldOutVO handleUpdateInputField(
			AuthenticationVO auth, InputFieldInVO modifiedInputField) throws Exception {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		InputField originalInputField = CheckIDUtil.checkInputFieldId(modifiedInputField.getId(), inputFieldDao, LockMode.PESSIMISTIC_WRITE);
		checkUpdateInputFieldInput(modifiedInputField, originalInputField, true, true);
		InputFieldOutVO original = inputFieldDao.toInputFieldOutVO(originalInputField);
		inputFieldDao.evict(originalInputField);
		InputField inputField = inputFieldDao.inputFieldInVOToEntity(modifiedInputField);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalInputField, inputField, now, user);
		inputFieldDao.update(inputField);
		InputFieldOutVO result = inputFieldDao.toInputFieldOutVO(inputField);
		ServiceUtil.logSystemMessage(inputField, result, now, user, SystemMessageCodes.INPUT_FIELD_UPDATED, result, original, this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(modifiedInputField.getName(), modifiedInputField.getTitle(), modifiedInputField.getTopComment(), modifiedInputField.getBottomComment(), modifiedInputField.getTextPreset(), modifiedInputField.getValidationErrorMsg()));
		return result;
	}

	@Override
	protected InputFieldSelectionSetValueOutVO handleUpdateSelectionSetValue(
			AuthenticationVO auth, InputFieldSelectionSetValueInVO modifiedSelectionSetValue)
			throws Exception {
		// lock the field first, like the answer writes do, so the saved answers checked below cannot change meanwhile
		CheckIDUtil.checkInputFieldId(modifiedSelectionSetValue.getFieldId(), this.getInputFieldDao(), LockMode.PESSIMISTIC_WRITE);
		InputFieldSelectionSetValueDao selectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		InputFieldSelectionSetValue originalSelectionSetValue = CheckIDUtil.checkInputFieldSelectionSetValueId(modifiedSelectionSetValue.getId(),
				selectionSetValueDao);
		checkUpdateSelectionSetValueInput(originalSelectionSetValue, modifiedSelectionSetValue,
				Settings.getBoolean(SettingCodes.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED, Bundle.SETTINGS, DefaultSettings.UPDATE_INPUT_FIELD_CHECK_PROBAND_TRIAL_LOCKED),
				true);
		InputFieldSelectionSetValueOutVO original = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(originalSelectionSetValue);
		selectionSetValueDao.evict(originalSelectionSetValue);
		InputFieldSelectionSetValue selectionSetValue = selectionSetValueDao.inputFieldSelectionSetValueInVOToEntity(modifiedSelectionSetValue);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalSelectionSetValue, selectionSetValue, now, user);
		selectionSetValueDao.update(selectionSetValue);
		InputFieldSelectionSetValueOutVO result = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
		ServiceUtil.logSystemMessage(selectionSetValue.getField(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_UPDATED, result, original,
				this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(modifiedSelectionSetValue.getName(), modifiedSelectionSetValue.getRow(), modifiedSelectionSetValue.getColumn()));
		return result;
	}

	private static void addL10nKeyUsages(HashMap<InputField, TreeMap<String, InputFieldL10nTextUtil.Change>> result, InputField field,
			Collection<InputFieldL10nKeyUsage> keys, TextBundle bundle, Map<String, InputFieldL10nTextUtil.Change> changes) {
		Iterator<InputFieldL10nKeyUsage> it = keys.iterator();
		while (it.hasNext()) {
			InputFieldL10nKeyUsage key = it.next();
			if (key.getBundle() == bundle && changes.containsKey(key.getKey())) {
				TreeMap<String, InputFieldL10nTextUtil.Change> fieldChanges = result.get(field);
				if (fieldChanges == null) {
					fieldChanges = new TreeMap<String, InputFieldL10nTextUtil.Change>();
					result.put(field, fieldChanges);
				}
				fieldChanges.put(key.getKey(), changes.get(key.getKey()));
			}
		}
	}

	/**
	 * The input fields of the units holding a changed key.
	 */
	private void addUnitL10nKeyUsages(HashMap<InputField, TreeMap<String, InputFieldL10nTextUtil.Change>> result, Set<String> keys, TextBundle bundle,
			Map<String, InputFieldL10nTextUtil.Change> changes) throws Exception {
		Iterator<InputFieldUnit> it = this.getInputFieldUnitDao().findByL10nKeys(keys).iterator();
		while (it.hasNext()) {
			InputField field = it.next().getField();
			addL10nKeyUsages(result, field, InputFieldL10nKeyUsage.getKeys(field), bundle, changes);
		}
	}

	/**
	 * The input fields that apply one of the changed keys, through their own properties, selection set values, units or usages.
	 */
	private HashMap<InputField, TreeMap<String, InputFieldL10nTextUtil.Change>> getL10nKeyUsages(TextBundle bundle,
			Map<String, InputFieldL10nTextUtil.Change> changes) throws Exception {
		HashMap<InputField, TreeMap<String, InputFieldL10nTextUtil.Change>> result = new HashMap<InputField, TreeMap<String, InputFieldL10nTextUtil.Change>>();
		HashSet<String> keys = new HashSet<String>(changes.keySet());
		switch (bundle) {
			case INPUT_FIELD_NAMES:
			case INPUT_FIELD_TITLES:
			case INPUT_FIELD_COMMENTS:
			case INPUT_FIELD_TEXT_PRESETS:
			case INPUT_FIELD_VALIDATION_ERROR_MSGS:
				// the input fields holding a changed key:
				Iterator<InputField> fieldsIt = this.getInputFieldDao().findByL10nKeys(keys).iterator();
				while (fieldsIt.hasNext()) {
					InputField field = fieldsIt.next();
					addL10nKeyUsages(result, field, InputFieldL10nKeyUsage.getKeys(field), bundle, changes);
				}
				if (TextBundle.INPUT_FIELD_VALIDATION_ERROR_MSGS.equals(bundle)) {
					addUnitL10nKeyUsages(result, keys, bundle, changes);
				}
				break;
			case INPUT_FIELD_UNIT_NAMES:
				addUnitL10nKeyUsages(result, keys, bundle, changes);
				break;
			case SELECTION_SET_VALUE_NAMES:
			case SELECTION_SET_VALUE_ROWS:
			case SELECTION_SET_VALUE_COLUMNS:
				// the input fields of the selection set values holding a changed key:
				Iterator<InputFieldSelectionSetValue> valuesIt = this.getInputFieldSelectionSetValueDao().findByL10nKeys(keys).iterator();
				while (valuesIt.hasNext()) {
					InputField field = valuesIt.next().getField();
					addL10nKeyUsages(result, field, InputFieldL10nKeyUsage.getKeys(field), bundle, changes);
				}
				break;
			default:
				// eCRF sections and inquiry categories belong to no input field; the eCRF audit trail lists their changes
				return result;
		}
		switch (bundle) {
			case INPUT_FIELD_TITLES:
			case INPUT_FIELD_COMMENTS:
				// the input fields of the eCRF fields, inquiries and proband list entry tags holding a changed key:
				Iterator<ECRFField> ecrfFieldsIt = this.getECRFFieldDao().findByL10nKeys(keys).iterator();
				while (ecrfFieldsIt.hasNext()) {
					ECRFField ecrfField = ecrfFieldsIt.next();
					addL10nKeyUsages(result, ecrfField.getField(), InputFieldL10nKeyUsage.getUsageKeys(ecrfField), bundle, changes);
				}
				Iterator<Inquiry> inquiriesIt = this.getInquiryDao().findByL10nKeys(keys).iterator();
				while (inquiriesIt.hasNext()) {
					Inquiry inquiry = inquiriesIt.next();
					addL10nKeyUsages(result, inquiry.getField(), InputFieldL10nKeyUsage.getUsageKeys(inquiry), bundle, changes);
				}
				Iterator<ProbandListEntryTag> tagsIt = this.getProbandListEntryTagDao().findByL10nKeys(keys).iterator();
				while (tagsIt.hasNext()) {
					ProbandListEntryTag tag = tagsIt.next();
					addL10nKeyUsages(result, tag.getField(), InputFieldL10nKeyUsage.getUsageKeys(tag), bundle, changes);
				}
				break;
			default:
		}
		return result;
	}

	@Override
	protected BundleTextOutVO handleGetInputFieldL10nText(AuthenticationVO auth, TextBundle bundle, String locale) throws Exception {
		if (!CommonUtil.isInputFieldL10nBundle(bundle)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED, String.valueOf(bundle));
		}
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		BundleText latest = bundleTextDao.findLatest(bundle, BundleTextRevisions.checkLocale(locale), null);
		return latest != null ? bundleTextDao.toBundleTextOutVO(latest) : null;
	}

	@Override
	protected String handleGetInputFieldL10nPropertiesText(AuthenticationVO auth, TextBundle bundle, String locale) throws Exception {
		if (!CommonUtil.isInputFieldL10nBundle(bundle)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED, String.valueOf(bundle));
		}
		return L10nUtil.getInputFieldL10nPropertiesText(bundle, BundleTextRevisions.checkLocale(locale));
	}

	@Override
	protected Collection<L10nKeyLocalesVO> handleGetInputFieldL10nKeyLocales(AuthenticationVO auth, TextBundle bundle, Set<String> l10nKeys)
			throws Exception {
		ArrayList<L10nKeyLocalesVO> result = new ArrayList<L10nKeyLocalesVO>();
		if (l10nKeys != null) {
			Locale userLocale = L10nUtil.getLocale(Locales.USER);
			HashMap<String, LocaleVO> localeVOs = new HashMap<String, LocaleVO>();
			Iterator<String> it = l10nKeys.iterator();
			while (it.hasNext()) {
				String l10nKey = it.next();
				L10nKeyLocalesVO keyLocales = new L10nKeyLocalesVO();
				keyLocales.setBundle(bundle);
				keyLocales.setL10nKey(l10nKey);
				// English (first) stands for the default texts, it has no texts of its own:
				ArrayList<LocaleVO> locales = new ArrayList<LocaleVO>();
				Iterator<String> languagesIt = L10nUtil.getInputFieldL10nLocales(bundle, l10nKey).iterator();
				while (languagesIt.hasNext()) {
					locales.add(localeVOs.computeIfAbsent(languagesIt.next(), language -> {
						Locale locale = CommonUtil.localeFromString(language);
						LocaleVO localeVO = new LocaleVO();
						localeVO.setLanguage(CommonUtil.localeToString(locale));
						localeVO.setName(CommonUtil.localeToDisplayString(locale, userLocale));
						return localeVO;
					}));
				}
				keyLocales.setLocales(locales);
				result.add(keyLocales);
			}
		}
		return result;
	}

	@Override
	protected Collection<L10nMissingKeyVO> handleGetInputFieldL10nMissingKeys(AuthenticationVO auth, Long inputFieldId, String locale) throws Exception {
		locale = BundleTextRevisions.checkLocale(locale);
		InputField field = CheckIDUtil.checkInputFieldId(inputFieldId, this.getInputFieldDao());
		LinkedHashSet<L10nMissingKeyVO> result = new LinkedHashSet<L10nMissingKeyVO>();
		HashMap<TextBundle, Set<String>> bundles = new HashMap<TextBundle, Set<String>>(); // the keys with a text in the locale itself
		addMissingL10nKeys(result, bundles, locale, InputFieldL10nKeyUsage.getKeys(field), null);
		if (!field.isLocalized()) {
			// the usages of an input field that is not localized show their keys as they are, except for eCRF sections and inquiry categories,
			// which are no matter of this input field:
			return new ArrayList<L10nMissingKeyVO>(result);
		}
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		Iterator<ECRFField> ecrfFieldsIt = field.getEcrfFields().iterator();
		while (ecrfFieldsIt.hasNext()) {
			ECRFField ecrfField = ecrfFieldsIt.next();
			addMissingL10nKeys(result, bundles, locale, InputFieldL10nKeyUsage.getUsageKeys(ecrfField), () -> ecrfFieldDao.toECRFFieldOutVO(ecrfField).getUniqueName());
		}
		InquiryDao inquiryDao = this.getInquiryDao();
		Iterator<Inquiry> inquiriesIt = field.getInquiries().iterator();
		while (inquiriesIt.hasNext()) {
			Inquiry inquiry = inquiriesIt.next();
			addMissingL10nKeys(result, bundles, locale, InputFieldL10nKeyUsage.getUsageKeys(inquiry), () -> inquiryDao.toInquiryOutVO(inquiry).getUniqueName());
		}
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		Iterator<ProbandListEntryTag> tagsIt = field.getListEntryTags().iterator();
		while (tagsIt.hasNext()) {
			ProbandListEntryTag tag = tagsIt.next();
			addMissingL10nKeys(result, bundles, locale, InputFieldL10nKeyUsage.getUsageKeys(tag),
					() -> probandListEntryTagDao.toProbandListEntryTagOutVO(tag).getUniqueName());
		}
		return new ArrayList<L10nMissingKeyVO>(result);
	}

	private static void addMissingL10nKeys(Set<L10nMissingKeyVO> result, HashMap<TextBundle, Set<String>> bundles, String locale,
			Collection<InputFieldL10nKeyUsage> keys, Supplier<String> usage) {
		String usageName = null;
		Iterator<InputFieldL10nKeyUsage> it = keys.iterator();
		while (it.hasNext()) {
			InputFieldL10nKeyUsage key = it.next();
			Set<String> ownKeys = bundles.get(key.getBundle());
			if (ownKeys == null) {
				// a language counts as without a text for a key that only the default texts have, as it still needs a translation:
				ownKeys = L10nUtil.getInputFieldL10nOwnKeys(key.getBundle(), locale);
				bundles.put(key.getBundle(), ownKeys);
			}
			if (!ownKeys.contains(key.getKey())) {
				if (usage != null && usageName == null) {
					usageName = usage.get();
				}
				L10nMissingKeyVO missing = new L10nMissingKeyVO(key.getBundle(), key.getKey(), usageName,
						L10nUtil.createInputFieldL10nTargetVO(Locales.USER, key.getTarget()), null);
				if (!containsMissingKey(result, missing)) {
					result.add(missing);
				}
			}
		}
	}

	private static boolean containsMissingKey(Set<L10nMissingKeyVO> result, L10nMissingKeyVO missing) {
		Iterator<L10nMissingKeyVO> it = result.iterator();
		while (it.hasNext()) {
			L10nMissingKeyVO other = it.next();
			if (other.getBundle() == missing.getBundle() && other.getTarget().getTarget() == missing.getTarget().getTarget() && other.getL10nKey().equals(missing.getL10nKey())
					&& Objects.equals(other.getUsage(), missing.getUsage())) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected BundleTextOutVO handleSetInputFieldL10nText(AuthenticationVO auth, BundleTextInVO inputFieldL10nText) throws Exception {
		if (!CommonUtil.isInputFieldL10nBundle(inputFieldL10nText.getBundle())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED, String.valueOf(inputFieldL10nText.getBundle()));
		}
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		BundleTextRevisions.Saved saved = BundleTextRevisions.save(inputFieldL10nText, bundleTextDao, now, user);
		LinkedHashMap<String, InputFieldL10nTextUtil.Change> changes = saved.getChanges();
		if (changes.size() > 0) {
			TextBundle bundle = saved.getRevision().getBundle();
			InputFieldDao inputFieldDao = this.getInputFieldDao();
			JournalEntryDao journalEntryDao = this.getJournalEntryDao();
			String textName = BundleTextRevisions.getTextName(bundle, saved.getRevision().getLocale());
			Iterator<Entry<InputField, TreeMap<String, InputFieldL10nTextUtil.Change>>> it = getL10nKeyUsages(bundle, changes).entrySet().iterator();
			while (it.hasNext()) {
				Entry<InputField, TreeMap<String, InputFieldL10nTextUtil.Change>> fieldChanges = it.next();
				journalEntryDao.addSystemMessage(fieldChanges.getKey(), now, user, SystemMessageCodes.INPUT_FIELD_L10N_TEXT_UPDATED,
						new Object[] { CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(fieldChanges.getKey())), textName },
						new Object[] { BundleTextRevisions.getChangesComment(fieldChanges.getValue()) });
			}
		}
		BundleTextOutVO result = saved.getRevision() != null ? bundleTextDao.toBundleTextOutVO(saved.getRevision()) : null;
		if (result != null && changes.size() > 0) {
			// characters of the changed texts that the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the texts are saved):
			LinkedHashMap<String, String> texts = new LinkedHashMap<String, String>();
			Iterator<Entry<String, InputFieldL10nTextUtil.Change>> changeIt = changes.entrySet().iterator();
			while (changeIt.hasNext()) {
				Entry<String, InputFieldL10nTextUtil.Change> change = changeIt.next();
				texts.put(change.getKey(), change.getValue().getNewValue());
			}
			ArrayList<String> missingPdfGlyphs = new ArrayList<String>();
			Iterator<PDFGlyphCheck.MissingGlyph> missingIt = PDFGlyphCheck.check(texts).iterator();
			while (missingIt.hasNext()) {
				missingPdfGlyphs.add(missingIt.next().getCharacterTexts());
			}
			result.setMissingPdfGlyphs(missingPdfGlyphs);
		}
		return result;
	}

}