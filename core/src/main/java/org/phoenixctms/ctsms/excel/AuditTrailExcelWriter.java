package org.phoenixctms.ctsms.excel;

import java.security.MessageDigest;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.TimeZone;

import org.apache.poi.ss.usermodel.Sheet;
import org.phoenixctms.ctsms.adapt.InputFieldValueStringAdapterBase;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.AuditTrailExcelVO;
import org.phoenixctms.ctsms.vo.ECRFFieldL10nTextChangeVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusEntryOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.ECRFOutVO;
import org.phoenixctms.ctsms.vo.ECRFProgressVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;

public class AuditTrailExcelWriter extends WorkbookWriter {

	protected static final String AUDIT_TRAIL_EXCEL_FILENAME_PREFIX = "audit_trail_";
	protected static final String AUDIT_TRAIL_EXCEL_FILENAME_TRIAL = "trial_";
	protected static final String AUDIT_TRAIL_EXCEL_FILENAME_PROBAND = "proband_";
	protected static final String AUDIT_TRAIL_EXCEL_FILENAME_ECRF = "ecrf_";
	protected static final String AUDIT_TRAIL_EXCEL_FILENAME_VISIT = "visit_";
	protected static final String AUDIT_TRAIL_EXCEL_FILENAME_REPEAT = "entry_";

	// values of fields with "user time zone" are shown in the time zone of the user, like in the eCRF form and the eCRF PDF
	private static DateFormat userTimeZoneFormat(DateFormat dateFormat, boolean isUserTimeZone) {
		if (isUserTimeZone) {
			TimeZone timeZone = CoreUtil.getUserContext().getTimeZone();
			if (timeZone != null) {
				dateFormat.setTimeZone(timeZone);
			}
		}
		return dateFormat;
	}

	// not static: the labels are those of the department of the workbook
	private final InputFieldValueStringAdapterBase inputFieldValueAdapter = new InputFieldValueStringAdapterBase<ECRFFieldValueOutVO>() {

		@Override
		protected boolean getBooleanValue(ECRFFieldValueOutVO value) {
			return value.getBooleanValue();
		}

		@Override
		protected String getCheckboxString(boolean value) {
			return L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, value ? AuditTrailExcelLabelCodes.CHECKBOX_CHECKED : AuditTrailExcelLabelCodes.CHECKBOX_UNCHECKED,
					ExcelUtil.DEFAULT_LABEL);
		}

		@Override
		protected DateFormat getDateFormat(boolean isUserTimeZone) {
			return userTimeZoneFormat(new SimpleDateFormat(ExcelUtil.EXCEL_DATE_PATTERN), isUserTimeZone);
		}

		@Override
		protected DateFormat getDateTimeFormat(boolean isUserTimeZone) {
			return userTimeZoneFormat(new SimpleDateFormat(ExcelUtil.EXCEL_DATE_TIME_PATTERN), isUserTimeZone);
		}

		@Override
		protected Date getDateValue(ECRFFieldValueOutVO value) {
			return value.getDateValue();
		}

		@Override
		protected String getDecimalSeparator() {
			return ExcelUtil.EXCEL_DECIMAL_SEPARATOR;
		}

		@Override
		protected String getFileName(ECRFFieldValueOutVO value) {
			return value.getFileValue() != null ? value.getFileValue().getFileName() : null;
		}

		@Override
		protected Long getFileSize(ECRFFieldValueOutVO value) {
			return value.getFileValue() != null ? value.getFileValue().getSize() : null;
		}

		@Override
		protected Double getFloatValue(ECRFFieldValueOutVO value) {
			return value.getFloatValue();
		}

		@Override
		protected InputFieldOutVO getInputField(ECRFFieldValueOutVO value) {
			return value != null ? value.getEcrfField().getField() : null;
		}

		@Override
		protected Long getLongValue(ECRFFieldValueOutVO value) {
			return value.getLongValue();
		}

		@Override
		protected Collection<InputFieldSelectionSetValueOutVO> getSelectionSetValues(ECRFFieldValueOutVO value) {
			return value.getSelectionValues();
		}

		@Override
		protected String getSelectionSetValuesSeparator() {
			return ExcelUtil.EXCEL_LINE_BREAK;
		}

		@Override
		protected Integer getTextClipMaxLength() {
			return null;
		}

		@Override
		protected String getTextValue(ECRFFieldValueOutVO value) {
			return value.getTextValue();
		}

		@Override
		protected LightInputFieldUnitOutVO getUnit(ECRFFieldValueOutVO value) {
			return value.getUnit();
		}

		@Override
		protected DateFormat getTimeFormat(boolean isUserTimeZone) {
			return userTimeZoneFormat(new SimpleDateFormat(ExcelUtil.EXCEL_TIME_PATTERN), isUserTimeZone);
		}

		@Override
		protected Date getTimestampValue(ECRFFieldValueOutVO value) {
			return value.getTimestampValue();
		}

		@Override
		protected Date getTimeValue(ECRFFieldValueOutVO value) {
			return value.getTimeValue();
		}
	};

	protected static String getEcrfFieldValueColumnName(Long departmentId) {
		return L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.ECRF_FIELD_VALUE_HEAD, ExcelUtil.DEFAULT_LABEL);
	}

	protected AuditTrailExcelVO excelVO;
	protected TrialOutVO trial;
	protected ProbandListEntryOutVO listEntry;
	protected ECRFOutVO ecrf;
	protected VisitOutVO visit;
	protected Long repeatIndex;
	protected LinkedHashMap<ECRFFieldStatusQueue, Integer> queueSheetIndexMap;

	protected AuditTrailExcelWriter() {
		super();
	}

	public AuditTrailExcelWriter(Long departmentId, boolean omitFields, ECRFFieldStatusQueue... queues) {
		super(departmentId);
		excelVO = new AuditTrailExcelVO();
		getSpreadSheetWriters().add(createAuditTrailSpreadSheetWriter(omitFields));
		getSpreadSheetWriters().add(createEcrfProgressSpreadSheetWriter(omitFields));
		queueSheetIndexMap = new LinkedHashMap<ECRFFieldStatusQueue, Integer>(queues.length);
		for (int i = 0; i < queues.length; i++) {
			getSpreadSheetWriters().add(createEcrfFieldStatusSpreadSheetWriter(omitFields));
			queueSheetIndexMap.put(queues[i], i + 2);
		}
		// appended last, so the sheet indexes above stay as they are:
		l10nTextChangesSheetIndex = getSpreadSheetWriters().size();
		getSpreadSheetWriters().add(createL10nTextChangesSpreadSheetWriter(omitFields));
	}

	protected int l10nTextChangesSheetIndex;

	protected SpreadSheetWriter createL10nTextChangesSpreadSheetWriter(boolean omitFields) {
		return new SpreadSheetWriter(this,
				getColumnIndexMap(L10nUtil.getAuditTrailExcelColumns(Locales.USER, departmentId, AuditTrailExcelLabelCodes.L10N_TEXT_CHANGES_VO_FIELD_COLUMNS,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_VO_FIELD_COLUMNS)),
				Settings.getInt(AuditTrailExcelSettingCodes.VO_GRAPH_RECURSION_DEPTH, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.VO_GRAPH_RECURSION_DEPTH),
				omitFields,
				Settings.getBoolean(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_AUTOSIZE, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_AUTOSIZE),
				Settings.getBoolean(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_WRITEHEAD, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_WRITEHEAD),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_PAGE_BREAK_AT_ROW, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_PAGE_BREAK_AT_ROW),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_ROW_OFFSET_FIRST_PAGE, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_ROW_OFFSET_FIRST_PAGE),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_ROW_OFFSET_OTHER_PAGES, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_ROW_OFFSET_OTHER_PAGES),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_COL_OFFSET, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_COL_OFFSET),
				Settings.getBoolean(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_ROW_COLORS, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_ROW_COLORS),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_HEAD_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_HEAD_FORMAT),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_GROUP_LABEL_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_GROUP_LABEL_FORMAT),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_ROW_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_ROW_FORMAT));
	}

	public Collection getL10nTextChangeVOs() {
		return getSpreadSheetWriters().get(l10nTextChangesSheetIndex).getVOs();
	}

	public void setL10nTextChangeVOs(Collection<ECRFFieldL10nTextChangeVO> VOs) {
		getSpreadSheetWriters().get(l10nTextChangesSheetIndex).setVOs(VOs);
	}

	@Override
	protected void appendHeaderFooter(ExcelHeaderFooter header, ExcelHeaderFooter footer) throws Exception {
		String temp;
		header.getLeft().clear();
		if (trial != null) {
			header.getLeft().append(
					L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.TRIAL_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL, CommonUtil.trialOutVOToString(trial)));
		} else {
			if (listEntry != null) {
				header.getLeft().append(
						L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.TRIAL_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL,
								CommonUtil.trialOutVOToString(listEntry.getTrial())));
			}
		}
		header.getCentre().clear();
		if (listEntry != null) {
			header.getCentre()
					.append(L10nUtil
							.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.PROBAND_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL,
									Long.toString(listEntry.getProband().getId())));
		}
		header.getRight().clear();
		if (ecrf != null) {
			header.getRight().append(L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.ECRF_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL,
					CommonUtil.getEcrfVisitName(ecrf, visit, repeatIndex)));
		}
		footer.getLeft().clear();
		temp = excelVO.getFileName();
		if (!CommonUtil.isEmptyString(temp)) {
			footer.getLeft().append(L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.FILE_NAME_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL, temp));
		}
		footer.getCentre().clear();
		footer.getCentre().append(L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.PAGE_NUMBER_HEADER_FOOTER_1, ExcelUtil.DEFAULT_LABEL));
		footer.getCentre().appendPageNumber();
		footer.getCentre().append(L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.PAGE_NUMBER_HEADER_FOOTER_2, ExcelUtil.DEFAULT_LABEL));
		footer.getCentre().appendTotalPages();
		footer.getRight().clear();
		temp = excelVO.getRequestingUser() != null ? CommonUtil.staffOutVOToString(excelVO.getRequestingUser().getIdentity()) : null;
		if (!CommonUtil.isEmptyString(temp)) {
			footer.getRight().append(
					L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.DATE_REQUESTING_USER_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL, temp,
							CommonUtil.formatDate(excelVO.getContentTimestamp() != null ? excelVO.getContentTimestamp() : now, ExcelUtil.EXCEL_DATE_PATTERN,
									L10nUtil.getLocale(Locales.USER))));
		}
	}

	@Override
	public void applySpreadsheetSettings(Sheet spreadSheet, int sheetIndex) throws Exception {
		Integer scaleFactor;
		if (sheetIndex == l10nTextChangesSheetIndex) {
			scaleFactor = Settings.getIntNullable(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_SCALE_FACTOR, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
					AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_SCALE_FACTOR);
			if (Settings.getBoolean(AuditTrailExcelSettingCodes.L10N_TEXT_CHANGES_APPEND_HEADER_FOOTER, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
					AuditTrailExcelDefaultSettings.L10N_TEXT_CHANGES_APPEND_HEADER_FOOTER)) {
				applyHeaderFooter(spreadSheet);
			}
			if (scaleFactor != null && scaleFactor.intValue() > 0) {
				setScaleFactor(spreadSheet, scaleFactor);
			}
			return;
		}
		switch (sheetIndex) {
			case 0:
				scaleFactor = Settings.getIntNullable(AuditTrailExcelSettingCodes.AUDIT_TRAIL_SCALE_FACTOR, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_SCALE_FACTOR);
				if (Settings.getBoolean(AuditTrailExcelSettingCodes.AUDIT_TRAIL_APPEND_HEADER_FOOTER, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_APPEND_HEADER_FOOTER)) {
					applyHeaderFooter(spreadSheet);
				}
				break;
			case 1:
				scaleFactor = Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_PROGRESS_SCALE_FACTOR, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_SCALE_FACTOR);
				if (Settings.getBoolean(AuditTrailExcelSettingCodes.ECRF_PROGRESS_APPEND_HEADER_FOOTER, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_APPEND_HEADER_FOOTER)) {
					applyHeaderFooter(spreadSheet);
				}
				break;
			default:
				scaleFactor = Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_SCALE_FACTOR, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_SCALE_FACTOR);
				if (Settings.getBoolean(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_APPEND_HEADER_FOOTER, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_APPEND_HEADER_FOOTER)) {
					applyHeaderFooter(spreadSheet);
				}
				break;
		}
		if (scaleFactor != null && scaleFactor.intValue() > 0) {
			setScaleFactor(spreadSheet, scaleFactor);
		}
	}

	protected SpreadSheetWriter createAuditTrailSpreadSheetWriter(boolean omitFields) {
		return new SpreadSheetWriter(this,
				getColumnIndexMap(L10nUtil.getAuditTrailExcelColumns(Locales.USER, departmentId, AuditTrailExcelLabelCodes.AUDIT_TRAIL_VO_FIELD_COLUMNS,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_VO_FIELD_COLUMNS)),
				Settings.getInt(AuditTrailExcelSettingCodes.VO_GRAPH_RECURSION_DEPTH, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.VO_GRAPH_RECURSION_DEPTH),
				omitFields,
				Settings.getBoolean(AuditTrailExcelSettingCodes.AUDIT_TRAIL_AUTOSIZE, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_AUTOSIZE),
				Settings.getBoolean(AuditTrailExcelSettingCodes.AUDIT_TRAIL_WRITEHEAD, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_WRITEHEAD),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.AUDIT_TRAIL_PAGE_BREAK_AT_ROW, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_PAGE_BREAK_AT_ROW),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.AUDIT_TRAIL_ROW_OFFSET_FIRST_PAGE, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_ROW_OFFSET_FIRST_PAGE),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.AUDIT_TRAIL_ROW_OFFSET_OTHER_PAGES, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_ROW_OFFSET_OTHER_PAGES),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.AUDIT_TRAIL_COL_OFFSET, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_COL_OFFSET),
				Settings.getBoolean(AuditTrailExcelSettingCodes.AUDIT_TRAIL_ROW_COLORS, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_ROW_COLORS),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.AUDIT_TRAIL_HEAD_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_HEAD_FORMAT),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.AUDIT_TRAIL_GROUP_LABEL_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_GROUP_LABEL_FORMAT),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.AUDIT_TRAIL_ROW_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.AUDIT_TRAIL_ROW_FORMAT));
	}

	protected SpreadSheetWriter createEcrfProgressSpreadSheetWriter(boolean omitFields) {
		return new SpreadSheetWriter(this,
				getColumnIndexMap(L10nUtil.getAuditTrailExcelColumns(Locales.USER, departmentId, AuditTrailExcelLabelCodes.ECRF_PROGRESS_VO_FIELD_COLUMNS,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_VO_FIELD_COLUMNS)),
				Settings.getInt(AuditTrailExcelSettingCodes.VO_GRAPH_RECURSION_DEPTH, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.VO_GRAPH_RECURSION_DEPTH),
				omitFields,
				Settings.getBoolean(AuditTrailExcelSettingCodes.ECRF_PROGRESS_AUTOSIZE, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_AUTOSIZE),
				Settings.getBoolean(AuditTrailExcelSettingCodes.ECRF_PROGRESS_WRITEHEAD, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_WRITEHEAD),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_PROGRESS_PAGE_BREAK_AT_ROW, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_PAGE_BREAK_AT_ROW),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_PROGRESS_ROW_OFFSET_FIRST_PAGE, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_ROW_OFFSET_FIRST_PAGE),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_PROGRESS_ROW_OFFSET_OTHER_PAGES, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_ROW_OFFSET_OTHER_PAGES),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_PROGRESS_COL_OFFSET, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_COL_OFFSET),
				Settings.getBoolean(AuditTrailExcelSettingCodes.ECRF_PROGRESS_ROW_COLORS, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_ROW_COLORS),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.ECRF_PROGRESS_HEAD_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_HEAD_FORMAT),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.ECRF_PROGRESS_GROUP_LABEL_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_GROUP_LABEL_FORMAT),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.ECRF_PROGRESS_ROW_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_PROGRESS_ROW_FORMAT));
	}

	protected SpreadSheetWriter createEcrfFieldStatusSpreadSheetWriter(boolean omitFields) {
		return new SpreadSheetWriter(this,
				getColumnIndexMap(L10nUtil.getAuditTrailExcelColumns(Locales.USER, departmentId, AuditTrailExcelLabelCodes.ECRF_FIELD_STATUS_VO_FIELD_COLUMNS,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_VO_FIELD_COLUMNS)),
				Settings.getInt(AuditTrailExcelSettingCodes.VO_GRAPH_RECURSION_DEPTH, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.VO_GRAPH_RECURSION_DEPTH),
				omitFields,
				Settings.getBoolean(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_AUTOSIZE, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_AUTOSIZE),
				Settings.getBoolean(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_WRITEHEAD, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_WRITEHEAD),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_PAGE_BREAK_AT_ROW, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_PAGE_BREAK_AT_ROW),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_ROW_OFFSET_FIRST_PAGE, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_ROW_OFFSET_FIRST_PAGE),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_ROW_OFFSET_OTHER_PAGES, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_ROW_OFFSET_OTHER_PAGES),
				Settings.getIntNullable(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_COL_OFFSET, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_COL_OFFSET),
				Settings.getBoolean(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_ROW_COLORS, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_ROW_COLORS),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_HEAD_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_HEAD_FORMAT),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_GROUP_LABEL_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_GROUP_LABEL_FORMAT),
				Settings.getExcelCellFormat(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_ROW_FORMAT, Bundle.AUDIT_TRAIL_EXCEL, departmentId,
						AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_ROW_FORMAT));
	}

	@Override
	public String getColumnTitle(String l10nKey) {
		return L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, l10nKey, ExcelUtil.DEFAULT_LABEL);
	}

	public ECRFOutVO getEcrf() {
		return ecrf;
	}

	public AuditTrailExcelVO getExcelVO() {
		return excelVO;
	}

	public ProbandListEntryOutVO getListEntry() {
		return listEntry;
	}

	@Override
	public String getTemplateFileName() throws Exception {
		return Settings.getString(AuditTrailExcelSettingCodes.TEMPLATE_FILE_NAME, Bundle.AUDIT_TRAIL_EXCEL, departmentId, AuditTrailExcelDefaultSettings.TEMPLATE_FILE_NAME);
	}

	public TrialOutVO getTrial() {
		return trial;
	}

	public Collection getFieldValueVOs() {
		return getSpreadSheetWriters().get(0).getVOs();
	}

	public Collection getEcrfProgressVOs() {
		return getSpreadSheetWriters().get(1).getVOs();
	}

	public Collection getFieldStatusVOs(ECRFFieldStatusQueue queue) {
		return getSpreadSheetWriters().get(queueSheetIndexMap.get(queue)).getVOs();
	}

	@Override
	public boolean save() throws Exception {
		byte[] documentData = buffer.toByteArray();
		excelVO.setMd5(CommonUtil.getHex(MessageDigest.getInstance("MD5").digest(documentData)));
		excelVO.setSize(documentData.length);
		excelVO.setDocumentDatas(documentData);
		return true;
	}

	public void setEcrf(ECRFOutVO ecrf) {
		this.ecrf = ecrf;
		setSpreadSheetName(CommonUtil.getEcrfVisitName(ecrf, visit, repeatIndex));
	}

	public void setListEntry(ProbandListEntryOutVO listEntry) {
		this.listEntry = listEntry;
		setSpreadSheetName(listEntry != null ? Long.toString(listEntry.getProband().getId()) : null);
	}

	@Override
	public void setSpreadSheetName(String spreadSheetName) {
		String labelCode = AuditTrailExcelLabelCodes.AUDIT_TRAIL_SPREADSHEET_NAME;
		getSpreadSheetWriters().get(0).setSpreadSheetName(
				L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, labelCode, ExcelUtil.DEFAULT_LABEL, spreadSheetName));
		labelCode = AuditTrailExcelLabelCodes.ECRF_PROGRESS_SPREADSHEET_NAME;
		getSpreadSheetWriters().get(1).setSpreadSheetName(
				L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, labelCode, ExcelUtil.DEFAULT_LABEL, spreadSheetName));
		Iterator<Entry<ECRFFieldStatusQueue, Integer>> it = queueSheetIndexMap.entrySet().iterator();
		while (it.hasNext()) {
			Entry<ECRFFieldStatusQueue, Integer> queueSheetIndex = it.next();
			switch (queueSheetIndex.getKey()) {
				case VALIDATION:
					labelCode = AuditTrailExcelLabelCodes.VALIDATION_ECRF_FIELD_STATUS_SPREADSHEET_NAME;
					break;
				case QUERY:
					labelCode = AuditTrailExcelLabelCodes.QUERY_ECRF_FIELD_STATUS_SPREADSHEET_NAME;
					break;
				case ANNOTATION:
					labelCode = AuditTrailExcelLabelCodes.ANNOTATION_ECRF_FIELD_STATUS_SPREADSHEET_NAME;
					break;
				default:
					continue;
			}
			getSpreadSheetWriters().get(queueSheetIndex.getValue()).setSpreadSheetName(
					L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, labelCode, ExcelUtil.DEFAULT_LABEL, spreadSheetName));
		}
		getSpreadSheetWriters().get(l10nTextChangesSheetIndex).setSpreadSheetName(
				L10nUtil.getAuditTrailExcelLabel(Locales.USER, departmentId, AuditTrailExcelLabelCodes.L10N_TEXT_CHANGES_SPREADSHEET_NAME, ExcelUtil.DEFAULT_LABEL, spreadSheetName));
	}

	public void setTrial(TrialOutVO trial) {
		this.trial = trial;
		setSpreadSheetName(CommonUtil.trialOutVOToString(trial));
	}

	public void setFieldValueVOs(Collection<ECRFFieldValueOutVO> VOs) {
		getSpreadSheetWriters().get(0).setVOs(VOs);
		ArrayList<String> distinctColumnNames = new ArrayList<String>();
		String fieldKey = getEcrfFieldValueColumnName(departmentId);
		distinctColumnNames.add(fieldKey);
		HashMap<Long, HashMap<String, Object>> distinctFieldRows = new HashMap<Long, HashMap<String, Object>>(VOs.size());
		Iterator<ECRFFieldValueOutVO> fieldValuesIt = VOs.iterator();
		while (fieldValuesIt.hasNext()) {
			ECRFFieldValueOutVO vo = fieldValuesIt.next();
			HashMap<String, Object> fieldRow = new HashMap<String, Object>(distinctColumnNames.size());
			fieldRow.put(fieldKey, inputFieldValueAdapter.toString(vo));
			distinctFieldRows.put(vo.getId(), fieldRow);
		}
		getSpreadSheetWriters().get(0).setDistinctColumnNames(distinctColumnNames);
		getSpreadSheetWriters().get(0).setDistinctFieldRows(distinctFieldRows);
	}

	public void setEcrfProgressVOs(Collection<ECRFProgressVO> VOs) {
		getSpreadSheetWriters().get(1).setVOs(VOs);
	}

	public void setFieldStatusVOs(ECRFFieldStatusQueue queue, Collection VOs) {
		getSpreadSheetWriters().get(queueSheetIndexMap.get(queue)).setVOs(VOs);
	}

	@Override
	protected void updateExcelVO() {
		excelVO.setContentTimestamp(now);
		excelVO.setContentType(CoreUtil.getExcelMimeType());
		excelVO.setTrial(trial);
		excelVO.setListEntry(listEntry);
		excelVO.setEcrf(ecrf);
		excelVO.setVisit(visit);
		excelVO.setAuditTrailRowCount(getFieldValueVOs().size());
		excelVO.setEcrfProgressRowCount(getEcrfProgressVOs().size());
		LinkedHashMap<ECRFFieldStatusQueue, Long> ecrfFieldStatusRowCountMap = new LinkedHashMap<ECRFFieldStatusQueue, Long>(queueSheetIndexMap.size());
		Iterator<ECRFFieldStatusQueue> it = queueSheetIndexMap.keySet().iterator();
		while (it.hasNext()) {
			ECRFFieldStatusQueue queue = it.next();
			ecrfFieldStatusRowCountMap.put(queue, new Long(getFieldStatusVOs(queue).size()));
		}
		excelVO.setEcrfFieldStatusRowCountMap(ecrfFieldStatusRowCountMap);
		excelVO.setL10nTextChangeRowCount(getL10nTextChangeVOs().size());
		StringBuilder fileName = new StringBuilder(AUDIT_TRAIL_EXCEL_FILENAME_PREFIX);
		if (trial != null) {
			fileName.append(AUDIT_TRAIL_EXCEL_FILENAME_TRIAL);
			fileName.append(trial.getId());
			fileName.append("_");
		}
		if (listEntry != null) {
			fileName.append(AUDIT_TRAIL_EXCEL_FILENAME_PROBAND);
			fileName.append(listEntry.getProband().getId());
			fileName.append("_");
		}
		if (ecrf != null) {
			fileName.append(AUDIT_TRAIL_EXCEL_FILENAME_ECRF);
			fileName.append(ecrf.getId());
			fileName.append("_");
			if (visit != null) {
				fileName.append(AUDIT_TRAIL_EXCEL_FILENAME_VISIT);
				fileName.append(visit.getId());
				fileName.append("_");
			}
			if (repeatIndex != null) {
				fileName.append(AUDIT_TRAIL_EXCEL_FILENAME_REPEAT);
				fileName.append(CommonUtil.getEcrfRepeatNumber(repeatIndex));
				fileName.append("_");
			}
		}
		fileName.append(CommonUtil.formatDate(now, CommonUtil.DIGITS_ONLY_DATETIME_PATTERN));
		fileName.append(".");
		fileName.append(CoreUtil.EXCEL_FILENAME_EXTENSION);
		excelVO.setFileName(fileName.toString());
	}

	@Override
	public Color voToRowColor(Object vo) {
		if (vo instanceof ECRFFieldStatusEntryOutVO) {
			return ((ECRFFieldStatusEntryOutVO) vo).getStatus().getColor();
		}
		return null;
	}

	public Long getRepeatIndex() {
		return repeatIndex;
	}

	public void setRepeatIndex(Long repeatIndex) {
		this.repeatIndex = repeatIndex;
		setSpreadSheetName(CommonUtil.getEcrfVisitName(ecrf, visit, repeatIndex));
	}

	public VisitOutVO getVisit() {
		return visit;
	}

	public void setVisit(VisitOutVO visit) {
		this.visit = visit;
		setSpreadSheetName(CommonUtil.getEcrfVisitName(ecrf, visit, repeatIndex));
	}
}
