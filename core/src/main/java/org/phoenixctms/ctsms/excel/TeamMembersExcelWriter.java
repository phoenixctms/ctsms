package org.phoenixctms.ctsms.excel;

import java.io.File;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;

import org.apache.poi.ss.usermodel.Sheet;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.TeamMembersExcelVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;

public class TeamMembersExcelWriter extends WorkbookWriter {

	public enum Styles {
		// the team member list
		TEAM_MEMBERS,
		// the input file of the account creator (bulk processor Projects/ETL/AccountCreator): one row per person, the
		// account creator's fixed column order, the head row commented out ("#site": rows starting with "#" are skipped)
		ACCOUNTS
	}

	public static final String ACCOUNTS_SITE_COLUMN = "#site";
	public static final String ACCOUNTS_PREFIXED_TITLE_COLUMN = "prefixed_title";
	public static final String ACCOUNTS_FIRST_NAME_COLUMN = "first_name";
	public static final String ACCOUNTS_LAST_NAME_COLUMN = "last_name";
	public static final String ACCOUNTS_POSTPOSITIONED_TITLE_COLUMN = "postpositioned_title";
	public static final String ACCOUNTS_DATE_OF_BIRTH_COLUMN = "date_of_birth";
	public static final String ACCOUNTS_SEX_COLUMN = "sex";
	public static final String ACCOUNTS_CATEGORY_COLUMN = "category";
	public static final String ACCOUNTS_EMAIL_COLUMN = "email";
	public static final String ACCOUNTS_MOBILE_COLUMN = "mobile";
	public static final String ACCOUNTS_INSTITUTION_COLUMN = "institution";
	public static final String ACCOUNTS_DEPARTMENT_COLUMN = "department";
	public static final String ACCOUNTS_TRIAL_COLUMN = "trial";
	public static final String ACCOUNTS_USER_SITE_COLUMN = "user_site";
	public static final String ACCOUNTS_LANGUAGE_COLUMN = "language";
	public static final String ACCOUNTS_OTP_TYPE_COLUMN = "otp_type";
	public static final String ACCOUNTS_PASSWORD_VALIDITY_COLUMN = "password_validity";
	public static final String ACCOUNTS_ROLE_COLUMN = "role";
	public static final String ACCOUNTS_USERNAME_COLUMN = "username";
	public static final String ACCOUNTS_AUTH_METHOD_COLUMN = "auth_method";
	public static final String ACCOUNTS_AUTH_PROVIDER_COLUMN = "auth_provider";
	public static final String ACCOUNTS_PARENT_USER_COLUMN = "parent_user";
	public static final String ACCOUNTS_SIGN_COLUMN = "sign";
	public static final String ACCOUNTS_RESOLVE_COLUMN = "resolve";
	public static final String ACCOUNTS_VERIFY_COLUMN = "verify";
	public static final String ACCOUNTS_UNBLIND_COLUMN = "unblind";
	public static final String ACCOUNTS_SETUP_COLUMN = "setup";
	public static final String ACCOUNTS_YES = "yes";
	public static final String ACCOUNTS_NO = "no";
	public static final String ACCOUNTS_NO_OTP = "NONE";
	public static final String ACCOUNTS_NEVER_EXPIRES = "NEVER";
	public static final String ACCOUNTS_DATE_PATTERN = "yyyy-MM-dd";
	private static final String[] ACCOUNTS_COLUMNS = new String[] {
			ACCOUNTS_SITE_COLUMN,
			ACCOUNTS_PREFIXED_TITLE_COLUMN,
			ACCOUNTS_FIRST_NAME_COLUMN,
			ACCOUNTS_LAST_NAME_COLUMN,
			ACCOUNTS_POSTPOSITIONED_TITLE_COLUMN,
			ACCOUNTS_DATE_OF_BIRTH_COLUMN,
			ACCOUNTS_SEX_COLUMN,
			ACCOUNTS_CATEGORY_COLUMN,
			ACCOUNTS_EMAIL_COLUMN,
			ACCOUNTS_MOBILE_COLUMN,
			ACCOUNTS_INSTITUTION_COLUMN,
			ACCOUNTS_DEPARTMENT_COLUMN,
			ACCOUNTS_TRIAL_COLUMN,
			ACCOUNTS_USER_SITE_COLUMN,
			ACCOUNTS_LANGUAGE_COLUMN,
			ACCOUNTS_OTP_TYPE_COLUMN,
			ACCOUNTS_PASSWORD_VALIDITY_COLUMN,
			ACCOUNTS_ROLE_COLUMN,
			ACCOUNTS_USERNAME_COLUMN,
			ACCOUNTS_AUTH_METHOD_COLUMN,
			ACCOUNTS_AUTH_PROVIDER_COLUMN,
			ACCOUNTS_PARENT_USER_COLUMN,
			"address_for",
			"street",
			"house_number",
			"entrance",
			"door_number",
			"zip_code",
			"city",
			"province",
			"country",
			ACCOUNTS_SIGN_COLUMN,
			ACCOUNTS_RESOLVE_COLUMN,
			ACCOUNTS_VERIFY_COLUMN,
			ACCOUNTS_UNBLIND_COLUMN,
			ACCOUNTS_SETUP_COLUMN,
	};
	protected static final String ACCOUNTS_EXCEL_FILENAME_PREFIX = "team_member_accounts_";
	protected static final String ACCOUNTS_SPREADSHEET_NAME = "accounts";

	public static ArrayList<String> getAccountsColumnNames() {
		return new ArrayList<String>(Arrays.asList(ACCOUNTS_COLUMNS));
	}

	public static String getCityNamesColumnName(Long departmentId) {
		return L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.CITY_NAMES_HEAD, ExcelUtil.DEFAULT_LABEL);
	}

	public static String getCvAddressBlockColumnName(Long departmentId) {
		return L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.CV_ADDRESS_BLOCK_HEAD, ExcelUtil.DEFAULT_LABEL);
	}

	protected TeamMembersExcelVO excelVO;
	protected TrialOutVO trial;
	protected Styles style;
	protected static final String TEAM_MEMBERS_EXCEL_FILENAME_PREFIX = "team_members_";

	public static String getEmailContactDetailsColumnName(Long departmentId) {
		return L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.EMAIL_CONTACT_DETAILS_HEAD, ExcelUtil.DEFAULT_LABEL);
	}

	public static String getPhoneContactDetailsColumnName(Long departmentId) {
		return L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.PHONE_CONTACT_DETAILS_HEAD, ExcelUtil.DEFAULT_LABEL);
	}

	public static String getStreetsColumnName(Long departmentId) {
		return L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.STREETS_HEAD, ExcelUtil.DEFAULT_LABEL);
	}

	public static String getProvincesColumnName(Long departmentId) {
		return L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.PROVINCES_HEAD, ExcelUtil.DEFAULT_LABEL);
	}

	public static String getZipCodesColumnName(Long departmentId) {
		return L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.ZIP_CODES_HEAD, ExcelUtil.DEFAULT_LABEL);
	}

	protected TeamMembersExcelWriter() {
		super();
	}

	public TeamMembersExcelWriter(Long departmentId, boolean omitFields, Styles style) {
		super(departmentId);
		this.style = style;
		excelVO = new TeamMembersExcelVO();
		switch (style) {
			case ACCOUNTS:
				// no VO field columns: every column is a distinct column, the rows are the distinct field rows of the VOs
				getSpreadSheetWriters()
						.add(new SpreadSheetWriter(
								this,
								new HashMap<String, Integer>(),
								0,
								omitFields,
								Settings.getBoolean(TeamMembersExcelSettingCodes.AUTOSIZE, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.AUTOSIZE),
								true,
								null,
								null,
								null,
								null,
								false,
								Settings.getExcelCellFormat(TeamMembersExcelSettingCodes.HEAD_FORMAT, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.HEAD_FORMAT),
								Settings.getExcelCellFormat(TeamMembersExcelSettingCodes.GROUP_LABEL_FORMAT, Bundle.TEAM_MEMBERS_EXCEL, departmentId,
										TeamMembersExcelDefaultSettings.GROUP_LABEL_FORMAT),
								Settings.getExcelCellFormat(TeamMembersExcelSettingCodes.ROW_FORMAT, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.ROW_FORMAT)));
				setDistinctColumnNames(getAccountsColumnNames());
				return;
			default:
				break;
		}
		getSpreadSheetWriters()
				.add(new SpreadSheetWriter(
						this,
						getColumnIndexMap(L10nUtil.getTeamMembersExcelColumns(Locales.USER, departmentId, TeamMembersExcelLabelCodes.VO_FIELD_COLUMNS,
								TeamMembersExcelDefaultSettings.VO_FIELD_COLUMNS)),
						Settings.getInt(TeamMembersExcelSettingCodes.VO_GRAPH_RECURSION_DEPTH, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.VO_GRAPH_RECURSION_DEPTH),
						omitFields,
						Settings.getBoolean(TeamMembersExcelSettingCodes.AUTOSIZE, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.AUTOSIZE),
						Settings.getBoolean(TeamMembersExcelSettingCodes.WRITEHEAD, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.WRITEHEAD),
						Settings.getIntNullable(TeamMembersExcelSettingCodes.PAGE_BREAK_AT_ROW, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.PAGE_BREAK_AT_ROW),
						Settings.getIntNullable(TeamMembersExcelSettingCodes.ROW_OFFSET_FIRST_PAGE, Bundle.TEAM_MEMBERS_EXCEL, departmentId,
								TeamMembersExcelDefaultSettings.ROW_OFFSET_FIRST_PAGE),
						Settings.getIntNullable(TeamMembersExcelSettingCodes.ROW_OFFSET_OTHER_PAGES, Bundle.TEAM_MEMBERS_EXCEL, departmentId,
								TeamMembersExcelDefaultSettings.ROW_OFFSET_OTHER_PAGES),
						Settings.getIntNullable(TeamMembersExcelSettingCodes.COL_OFFSET, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.COL_OFFSET),
						Settings.getBoolean(TeamMembersExcelSettingCodes.ROW_COLORS, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.ROW_COLORS),
						Settings.getExcelCellFormat(TeamMembersExcelSettingCodes.HEAD_FORMAT, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.HEAD_FORMAT),
						Settings.getExcelCellFormat(TeamMembersExcelSettingCodes.GROUP_LABEL_FORMAT, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.GROUP_LABEL_FORMAT),
						Settings.getExcelCellFormat(TeamMembersExcelSettingCodes.ROW_FORMAT, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.ROW_FORMAT)));
	}

	@Override
	protected void appendHeaderFooter(ExcelHeaderFooter header, ExcelHeaderFooter footer) throws Exception {
		String temp;
		header.getLeft().clear();
		temp = CommonUtil.trialOutVOToString(trial);
		if (!CommonUtil.isEmptyString(temp)) {
			header.getLeft().append(L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.TRIAL_NAME_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL, temp));
		}
		header.getCentre().clear();
		temp = excelVO.getFileName();
		if (!CommonUtil.isEmptyString(temp)) {
			header.getCentre().append(L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.FILE_NAME_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL, temp));
		}
		header.getRight().clear();
		temp = getTemplateFileName();
		if (!CommonUtil.isEmptyString(temp)) {
			header.getRight()
					.append(L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.TEMPLATE_FILENAME_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL,
							(new File(temp)).getName()));
		}
		footer.getLeft().clear();
		footer.getLeft().append(L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.VERSION_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL));
		footer.getCentre().clear();
		footer.getCentre().append(L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.PAGE_NUMBER_HEADER_FOOTER_1, ExcelUtil.DEFAULT_LABEL));
		footer.getCentre().appendPageNumber();
		footer.getCentre().append(L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.PAGE_NUMBER_HEADER_FOOTER_2, ExcelUtil.DEFAULT_LABEL));
		footer.getCentre().appendTotalPages();
		footer.getRight().clear();
		temp = excelVO.getRequestingUser() != null ? CommonUtil.staffOutVOToString(excelVO.getRequestingUser().getIdentity()) : null;
		if (!CommonUtil.isEmptyString(temp)) {
			footer.getRight().append(
					L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, TeamMembersExcelLabelCodes.DATE_REQUESTING_USER_HEADER_FOOTER, ExcelUtil.DEFAULT_LABEL, temp,
							CommonUtil.formatDate(excelVO.getContentTimestamp() != null ? excelVO.getContentTimestamp() : now, ExcelUtil.EXCEL_DATE_PATTERN,
									L10nUtil.getLocale(Locales.USER))));
		}
	}

	@Override
	public void applySpreadsheetSettings(Sheet spreadSheet, int sheetIndex) throws Exception {
		if (Styles.ACCOUNTS.equals(style)) {
			return;
		}
		Integer scaleFactor = Settings.getIntNullable(TeamMembersExcelSettingCodes.SCALE_FACTOR, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.SCALE_FACTOR);
		if (Settings.getBoolean(TeamMembersExcelSettingCodes.APPEND_HEADER_FOOTER, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.APPEND_HEADER_FOOTER)) {
			applyHeaderFooter(spreadSheet);
		}
		if (scaleFactor != null && scaleFactor.intValue() > 0) {
			setScaleFactor(spreadSheet, scaleFactor);
		}
	}

	@Override
	public String getColumnTitle(String l10nKey) {
		if (Styles.ACCOUNTS.equals(style)) {
			return l10nKey;
		}
		return L10nUtil.getTeamMembersExcelLabel(Locales.USER, departmentId, l10nKey, ExcelUtil.DEFAULT_LABEL);
	}

	public ArrayList<String> getDistinctColumnNames() {
		return getSpreadSheetWriters().get(0).getDistinctColumnNames();
	}

	public HashMap<Long, HashMap<String, Object>> getDistinctFieldRows() {
		return getSpreadSheetWriters().get(0).getDistinctFieldRows();
	}

	public TeamMembersExcelVO getExcelVO() {
		return excelVO;
	}

	@Override
	public String getTemplateFileName() throws Exception {
		if (Styles.ACCOUNTS.equals(style)) {
			return null;
		}
		return Settings.getString(TeamMembersExcelSettingCodes.TEMPLATE_FILE_NAME, Bundle.TEAM_MEMBERS_EXCEL, departmentId, TeamMembersExcelDefaultSettings.TEMPLATE_FILE_NAME);
	}

	public TrialOutVO getTrial() {
		return trial;
	}

	public Collection getVOs() {
		return getSpreadSheetWriters().get(0).getVOs();
	}

	@Override
	public boolean save() throws Exception {
		byte[] documentData = buffer.toByteArray();
		excelVO.setMd5(CommonUtil.getHex(MessageDigest.getInstance("MD5").digest(documentData)));
		excelVO.setSize(documentData.length);
		excelVO.setDocumentDatas(documentData);
		return true;
	}

	public void setDistinctColumnNames(ArrayList<String> distinctColumnNames) {
		getSpreadSheetWriters().get(0).setDistinctColumnNames(distinctColumnNames);
	}

	public void setDistinctFieldRows(
			HashMap<Long, HashMap<String, Object>> distinctFieldRows) {
		getSpreadSheetWriters().get(0).setDistinctFieldRows(distinctFieldRows);
	}

	@Override
	public void setSpreadSheetName(String spreadSheetName) {
		if (Styles.ACCOUNTS.equals(style)) {
			getSpreadSheetWriters().get(0).setSpreadSheetName(ACCOUNTS_SPREADSHEET_NAME);
			return;
		}
		String templateSpreadSheetName = Settings.getString(TeamMembersExcelSettingCodes.SPREADSHEET_NAME, Bundle.TEAM_MEMBERS_EXCEL, departmentId,
				TeamMembersExcelDefaultSettings.SPREADSHEET_NAME);
		if (CommonUtil.isEmptyString(templateSpreadSheetName)) {
			getSpreadSheetWriters().get(0).setSpreadSheetName(spreadSheetName);
		} else {
			getSpreadSheetWriters().get(0).setSpreadSheetName(templateSpreadSheetName);
		}
	}

	public void setTrial(TrialOutVO trial) {
		this.trial = trial;
		setSpreadSheetName(CommonUtil.trialOutVOToString(trial));
	}

	public void setVOs(Collection VOs) {
		getSpreadSheetWriters().get(0).setVOs(VOs);
	}

	@Override
	protected void updateExcelVO() {
		excelVO.setContentTimestamp(now);
		excelVO.setContentType(CoreUtil.getExcelMimeType());
		excelVO.setTrial(trial);
		excelVO.setRowCount(getVOs().size());
		StringBuilder fileName = new StringBuilder(Styles.ACCOUNTS.equals(style) ? ACCOUNTS_EXCEL_FILENAME_PREFIX : TEAM_MEMBERS_EXCEL_FILENAME_PREFIX);
		if (trial != null) {
			fileName.append(trial.getId());
			fileName.append("_");
		}
		fileName.append(CommonUtil.formatDate(now, CommonUtil.DIGITS_ONLY_DATETIME_PATTERN));
		fileName.append(".");
		fileName.append(CoreUtil.EXCEL_FILENAME_EXTENSION);
		excelVO.setFileName(fileName.toString());
	}

	@Override
	public Color voToRowColor(Object vo) {
		return null;
	}
}