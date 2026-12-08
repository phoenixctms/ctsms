package org.phoenixctms.ctsms.excel;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;

import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.TeamMembersExcelVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;

import jxl.WorkbookSettings;
import jxl.write.WritableSheet;

/**
 * The team members of a trial as input file of the account creator (bulk processor, Projects/ETL/AccountCreator): one
 * row per person, the account creator's fixed column order; the head row is commented out ("#site", the account creator
 * skips rows starting with "#").
 */
public class TeamMemberAccountsExcelWriter extends WorkbookWriter {

	public static final String SITE_COLUMN = "#site";
	public static final String PREFIXED_TITLE_COLUMN = "prefixed_title";
	public static final String FIRST_NAME_COLUMN = "first_name";
	public static final String LAST_NAME_COLUMN = "last_name";
	public static final String POSTPOSITIONED_TITLE_COLUMN = "postpositioned_title";
	public static final String DATE_OF_BIRTH_COLUMN = "date_of_birth";
	public static final String SEX_COLUMN = "sex";
	public static final String CATEGORY_COLUMN = "category";
	public static final String EMAIL_COLUMN = "email";
	public static final String MOBILE_COLUMN = "mobile";
	public static final String INSTITUTION_COLUMN = "institution";
	public static final String DEPARTMENT_COLUMN = "department";
	public static final String TRIAL_COLUMN = "trial";
	public static final String USER_SITE_COLUMN = "user_site";
	public static final String LANGUAGE_COLUMN = "language";
	public static final String OTP_TYPE_COLUMN = "otp_type";
	public static final String PASSWORD_VALIDITY_COLUMN = "password_validity";
	public static final String ROLE_COLUMN = "role";
	public static final String USERNAME_COLUMN = "username";
	public static final String AUTH_METHOD_COLUMN = "auth_method";
	public static final String PARENT_USER_COLUMN = "parent_user";
	public static final String SIGN_COLUMN = "sign";
	public static final String VERIFY_COLUMN = "verify";
	public static final String YES = "yes";
	public static final String NO = "no";
	public static final String DATE_PATTERN = "yyyy-MM-dd";
	// the account creator's column order
	private static final String[] COLUMNS = new String[] {
			SITE_COLUMN,
			PREFIXED_TITLE_COLUMN,
			FIRST_NAME_COLUMN,
			LAST_NAME_COLUMN,
			POSTPOSITIONED_TITLE_COLUMN,
			DATE_OF_BIRTH_COLUMN,
			SEX_COLUMN,
			CATEGORY_COLUMN,
			EMAIL_COLUMN,
			MOBILE_COLUMN,
			INSTITUTION_COLUMN,
			DEPARTMENT_COLUMN,
			TRIAL_COLUMN,
			USER_SITE_COLUMN,
			LANGUAGE_COLUMN,
			OTP_TYPE_COLUMN,
			PASSWORD_VALIDITY_COLUMN,
			ROLE_COLUMN,
			USERNAME_COLUMN,
			AUTH_METHOD_COLUMN,
			PARENT_USER_COLUMN,
			"address_for",
			"street",
			"house_number",
			"entrance",
			"door_number",
			"zip_code",
			"city",
			"province",
			"country",
			SIGN_COLUMN,
			VERIFY_COLUMN,
	};
	private static final String TEAM_MEMBER_ACCOUNTS_EXCEL_FILENAME_PREFIX = "team_member_accounts_";
	private static final String SPREADSHEET_NAME = "accounts";

	public static ArrayList<String> getColumnNames() {
		return new ArrayList<String>(Arrays.asList(COLUMNS));
	}

	private TeamMembersExcelVO excelVO;
	private TrialOutVO trial;

	public TeamMemberAccountsExcelWriter(boolean omitFields) {
		super();
		excelVO = new TeamMembersExcelVO();
		// no VO field columns: every column is a distinct column, the rows are the distinct field rows of the VOs
		getSpreadSheetWriters()
				.add(new SpreadSheetWriter(
						this,
						new HashMap<String, Integer>(),
						0,
						omitFields,
						Settings.getBoolean(TeamMembersExcelSettingCodes.AUTOSIZE, Bundle.TEAM_MEMBERS_EXCEL, TeamMembersExcelDefaultSettings.AUTOSIZE),
						true,
						null,
						null,
						null,
						null,
						false,
						Settings.getExcelCellFormat(TeamMembersExcelSettingCodes.HEAD_FORMAT, Bundle.TEAM_MEMBERS_EXCEL, TeamMembersExcelDefaultSettings.HEAD_FORMAT),
						Settings.getExcelCellFormat(TeamMembersExcelSettingCodes.GROUP_LABEL_FORMAT, Bundle.TEAM_MEMBERS_EXCEL, TeamMembersExcelDefaultSettings.GROUP_LABEL_FORMAT),
						Settings.getExcelCellFormat(TeamMembersExcelSettingCodes.ROW_FORMAT, Bundle.TEAM_MEMBERS_EXCEL, TeamMembersExcelDefaultSettings.ROW_FORMAT)));
		getSpreadSheetWriters().get(0).setSpreadSheetName(SPREADSHEET_NAME);
		getSpreadSheetWriters().get(0).setDistinctColumnNames(getColumnNames());
	}

	@Override
	public void applySpreadsheetSettings(WritableSheet spreadSheet, int sheetIndex) throws Exception {
	}

	@Override
	protected void applyWorkbookSettings(WorkbookSettings settings) {
	}

	@Override
	public String getColumnTitle(String l10nKey) {
		return l10nKey;
	}

	public TeamMembersExcelVO getExcelVO() {
		return excelVO;
	}

	@Override
	public String getTemplateFileName() throws Exception {
		return null;
	}

	@Override
	public boolean save() throws Exception {
		byte[] documentData = buffer.toByteArray();
		excelVO.setMd5(CommonUtil.getHex(MessageDigest.getInstance("MD5").digest(documentData)));
		excelVO.setSize(documentData.length);
		excelVO.setDocumentDatas(documentData);
		return true;
	}

	public void setDistinctFieldRows(HashMap<Long, HashMap<String, Object>> distinctFieldRows) {
		getSpreadSheetWriters().get(0).setDistinctFieldRows(distinctFieldRows);
	}

	@Override
	public void setSpreadSheetName(String spreadSheetName) {
		getSpreadSheetWriters().get(0).setSpreadSheetName(spreadSheetName);
	}

	public void setTrial(TrialOutVO trial) {
		this.trial = trial;
	}

	// the row order; the rows are the distinct field rows by the ids of the VOs
	public void setVOs(Collection VOs) {
		getSpreadSheetWriters().get(0).setVOs(VOs);
	}

	@Override
	protected void updateExcelVO() {
		excelVO.setContentTimestamp(now);
		excelVO.setContentType(CoreUtil.getExcelMimeType());
		excelVO.setTrial(trial);
		Collection VOs = getSpreadSheetWriters().get(0).getVOs();
		excelVO.setRowCount(VOs != null ? VOs.size() : 0);
		StringBuilder fileName = new StringBuilder(TEAM_MEMBER_ACCOUNTS_EXCEL_FILENAME_PREFIX);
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
