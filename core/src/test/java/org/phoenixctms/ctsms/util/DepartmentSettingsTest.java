// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import java.lang.reflect.Proxy;
import java.util.ArrayList;

import org.phoenixctms.ctsms.domain.File;
import org.phoenixctms.ctsms.domain.FileDao;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.excel.AuditTrailExcelSettingCodes;
import org.phoenixctms.ctsms.excel.JournalExcelLabelCodes;
import org.phoenixctms.ctsms.excel.JournalExcelSettingCodes;
import org.phoenixctms.ctsms.excel.TeamMembersExcelSettingCodes;
import org.phoenixctms.ctsms.excel.VisitScheduleExcelSettingCodes;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.pdf.CVPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.CVPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.EcrfPDFSettingCodes;
import org.phoenixctms.ctsms.security.CryptoUtil_keyDerivationTest;
import org.phoenixctms.ctsms.vo.DepartmentSettingsBundleVO;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * What a department may save as settings and labels of its own.
 */
public class DepartmentSettingsTest {

	private ArrayList<File> files;
	private FileDao fileDao;

	@BeforeMethod
	public void setUp() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		files = new ArrayList<File>();
		fileDao = (FileDao) Proxy.newProxyInstance(FileDao.class.getClassLoader(), new Class[] { FileDao.class }, (proxy, method, args) -> {
			switch (method.getName()) {
				case "findFiles":
					ArrayList<File> result = new ArrayList<File>();
					for (File file : files) {
						if (FileModule.DEPARTMENT_DOCUMENT.equals(args[0]) && file.getDepartment().getId().equals(args[1])
								&& (args[2] == null || file.getLogicalPath().equals(args[2]))) {
							result.add(file);
						}
					}
					return result;
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
	}

	private void addFile(long id, long departmentId, String logicalPath, String fileName) {
		File file = File.Factory.newInstance();
		file.setId(id);
		file.setModule(FileModule.DEPARTMENT_DOCUMENT);
		file.setDepartment(org.phoenixctms.ctsms.domain.Department.Factory.newInstance());
		file.getDepartment().setId(departmentId);
		file.setLogicalPath(logicalPath);
		file.setFileName(fileName);
		files.add(file);
	}

	private void assertRefused(TextBundle bundle, String text, String errorCode) throws Exception {
		try {
			DepartmentSettings.check(bundle, text, 1l, fileDao);
			Assert.fail("accepted: " + text);
		} catch (ServiceException e) {
			Assert.assertEquals(e.getErrorCode(), errorCode, text);
		}
	}

	@Test
	public void testBundles() throws Exception {
		Assert.assertEquals(DepartmentSettings.getEditableBundles().size(), 33);
		Assert.assertTrue(DepartmentSettings.isLocalized(TextBundle.CV_PDF_LABELS));
		Assert.assertFalse(DepartmentSettings.isLocalized(TextBundle.CV_PDF_SETTINGS));
		DepartmentSettingsBundleVO settings = DepartmentSettings.toBundleVO(TextBundle.CV_PDF_SETTINGS);
		Assert.assertTrue(settings.getKeys().contains(CVPDFSettingCodes.PAGE_LEFT_MARGIN));
		Assert.assertTrue(settings.getKeys().contains(CVPDFSettingCodes.TEMPLATE_FILE_NAME));
		// read once per document:
		Assert.assertFalse(settings.getKeys().contains(CVPDFSettingCodes.FONT_A));
		Assert.assertFalse(settings.getKeys().contains(CVPDFSettingCodes.PAINTER_CLASS));
		Assert.assertEquals(settings.getFileKeys().toString(), "[" + CVPDFSettingCodes.TEMPLATE_FILE_NAME + "]");
		DepartmentSettingsBundleVO labels = DepartmentSettings.toBundleVO(TextBundle.CV_PDF_LABELS);
		Assert.assertTrue(labels.getKeys().contains(CVPDFLabelCodes.PAGE_NUMBER));
		Assert.assertTrue(labels.getFileKeys().isEmpty());
		try {
			DepartmentSettings.checkBundleLocale(TextBundle.TRUSTED_HOSTS, "");
			Assert.fail("accepted");
		} catch (ServiceException e) {
			Assert.assertEquals(e.getErrorCode(), ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED);
		}
	}

	@Test
	public void testSettingsCheck() throws Exception {
		DepartmentSettings.check(TextBundle.CV_PDF_SETTINGS, "", 1l, fileDao);
		DepartmentSettings.check(TextBundle.CV_PDF_SETTINGS, "# comment\n" + CVPDFSettingCodes.PAGE_LEFT_MARGIN + "=60.5\n" + CVPDFSettingCodes.LANDSCAPE + " = true\n"
				+ CVPDFSettingCodes.TEXT_COLOR + "=RED\n" + CVPDFSettingCodes.SIGNATURE_DATE_PATTERN + "=d. MMMM yyyy\n" + CVPDFSettingCodes.TEMPLATE_FILE_NAME + "=", 1l,
				fileDao);
		DepartmentSettings.check(TextBundle.ECRF_PDF_SETTINGS, EcrfPDFSettingCodes.FLOAT_VALUE_PATTERN + "=0.####", 1l, fileDao);
		assertRefused(TextBundle.CV_PDF_SETTINGS, "no_such_setting=1", ServiceExceptionCodes.DEPARTMENT_SETTINGS_UNKNOWN_KEY);
		// the key of a department under the convention before (template_file_name_<department key>):
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.TEMPLATE_FILE_NAME + "_abc=/x.pdf", ServiceExceptionCodes.DEPARTMENT_SETTINGS_UNKNOWN_KEY);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.FONT_A + "=Helvetica", ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_PER_DOCUMENT);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.SHOW_PAGE_NUMBERS + "=true", ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_PER_DOCUMENT);
		assertRefused(TextBundle.ECRF_PDF_SETTINGS, EcrfPDFSettingCodes.BLOCKS_UPPER_MARGIN + "=10", ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_PER_DOCUMENT);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.PAGE_LEFT_MARGIN + "=wide", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.PAGE_LEFT_MARGIN + "=", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.PAGE_LEFT_MARGIN + "=NaN", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.LANDSCAPE + "=yes", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.TEXT_COLOR + "=NOCOLOUR", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.SIGNATURE_DATE_PATTERN + "=bbb", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.ECRF_PDF_SETTINGS, EcrfPDFSettingCodes.FLOAT_VALUE_PATTERN + "=0.0;;0", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		// the value is checked as it is read: with the space after it, "true " would be read as false
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.LANDSCAPE + "=true ", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		// a setting that can be unset takes "null", one that cannot does not:
		DepartmentSettings.check(TextBundle.ECRF_PDF_SETTINGS, EcrfPDFSettingCodes.HORIZONTAL_SELECTION_ITEM_WIDTH + "=null", 1l, fileDao);
		DepartmentSettings.check(TextBundle.ECRF_PDF_SETTINGS, EcrfPDFSettingCodes.HORIZONTAL_SELECTION_ITEM_WIDTH + "=120.0", 1l, fileDao);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.PAGE_LEFT_MARGIN + "=null", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		// the secrets of the installation are not for the texts of a department:
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.SIGNATURE_DATE_PATTERN + "=secret:db_password", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.ECRF_PDF_SETTINGS, EcrfPDFSettingCodes.DECIMAL_SEPARATOR + "=secret:db_password", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
	}

	/**
	 * Of the settings of the server, a department sees and sets the listed keys only.
	 */
	@Test
	public void testServerSettings() throws Exception {
		Assert.assertFalse(DepartmentSettings.isLocalized(TextBundle.SETTINGS));
		DepartmentSettingsBundleVO settings = DepartmentSettings.toBundleVO(TextBundle.SETTINGS);
		Assert.assertEquals(settings.getKeys().toString(),
				"[" + SettingCodes.EMAIL_EXEC_FROM_ADDRESS + ", " + SettingCodes.EMAIL_EXEC_FROM_NAME + ", " + SettingCodes.EMAIL_NOTIFICATION_FROM_ADDRESS + ", "
						+ SettingCodes.EMAIL_NOTIFICATION_FROM_NAME + ", " + SettingCodes.INLAND + ", " + SettingCodes.INQUIRY_SIGNUP_URL + ", " + SettingCodes.SMS_FROM_ADDRESS + ", "
						+ SettingCodes.SMS_REPLY_TO_ADDRESS + ", " + SettingCodes.ZIP_CODE_REGEXP + "]");
		Assert.assertTrue(settings.getFileKeys().isEmpty());
		// the text of the files shown next to the editor holds the listed keys only:
		ArrayList<String> fileKeys = new ArrayList<String>(InputFieldL10nTextUtil.parse(DepartmentSettings.getPropertiesText(TextBundle.SETTINGS, "")).keySet());
		Assert.assertTrue(fileKeys.contains(SettingCodes.INLAND), fileKeys.toString());
		Assert.assertTrue(settings.getKeys().containsAll(fileKeys), fileKeys.toString());
		DepartmentSettings.check(TextBundle.SETTINGS, "", 1l, fileDao);
		DepartmentSettings.check(TextBundle.SETTINGS, SettingCodes.EMAIL_NOTIFICATION_FROM_ADDRESS + "=site-a@{0}\n" + SettingCodes.EMAIL_NOTIFICATION_FROM_NAME
				+ "={0} site A ({1})\n" + SettingCodes.EMAIL_EXEC_FROM_ADDRESS + "=jobs@site-a.example.org\n" + SettingCodes.EMAIL_EXEC_FROM_NAME + "=Site A jobs\n"
				+ SettingCodes.SMS_FROM_ADDRESS + "=sms@{0}\n" + SettingCodes.SMS_REPLY_TO_ADDRESS + "=\n" + SettingCodes.INLAND + "=LATVIA,Latvija\n"
				+ SettingCodes.ZIP_CODE_REGEXP + "=^LV-[0-9]{4}$\n" + SettingCodes.INQUIRY_SIGNUP_URL + "=https://signup.site-a.example.org/inquiry/{1}?lang={3}", 1l, fileDao);
		DepartmentSettings.check(TextBundle.SETTINGS, SettingCodes.ZIP_CODE_REGEXP + "=\n" + SettingCodes.INQUIRY_SIGNUP_URL + "=\n" + SettingCodes.INLAND + "=", 1l,
				fileDao);
		// the settings of the installation:
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_DOMAIN_NAME + "=example.org", ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_FILES_ONLY);
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_NOTIFICATIONS_ENABLED + "=false", ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_FILES_ONLY);
		// the pages read the currency for all departments:
		assertRefused(TextBundle.SETTINGS, SettingCodes.CURRENCY_SYMBOL + "=CHF", ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_FILES_ONLY);
		assertRefused(TextBundle.SETTINGS, "no_such_setting=1", ServiceExceptionCodes.DEPARTMENT_SETTINGS_UNKNOWN_KEY);
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_NOTIFICATION_FROM_ADDRESS + "=", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_NOTIFICATION_FROM_ADDRESS + "=no address", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_EXEC_FROM_ADDRESS + "=jobs@{0", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.SMS_FROM_ADDRESS + "=sms@", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_NOTIFICATION_FROM_NAME + "={0", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		// the arguments of the patterns are texts:
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_NOTIFICATION_FROM_NAME + "={0,number}", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_EXEC_FROM_ADDRESS + "=jobs@{0,number}", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.INQUIRY_SIGNUP_URL + "=https://signup/{2,number}", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		// the Signup link is a link of the web:
		assertRefused(TextBundle.SETTINGS, SettingCodes.INQUIRY_SIGNUP_URL + "=javascript:alert(1)", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.INQUIRY_SIGNUP_URL + "=java\\tscript:alert({1})", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		DepartmentSettings.check(TextBundle.SETTINGS, SettingCodes.INQUIRY_SIGNUP_URL + "={0}/signup/inquiry?beacon={1}", 1l, fileDao);
		DepartmentSettings.check(TextBundle.SETTINGS, SettingCodes.INQUIRY_SIGNUP_URL + "=/signup/inquiry?beacon={1}&t=12:30", 1l, fileDao);
		// a sender is one mailbox:
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_EXEC_FROM_ADDRESS + "=team: jobs@example.org;", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.SMS_FROM_ADDRESS + "=a@example.org, b@example.org", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.ZIP_CODE_REGEXP + "=^[0-9", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.INQUIRY_SIGNUP_URL + "=https://signup/{1", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.SETTINGS, SettingCodes.EMAIL_NOTIFICATION_FROM_NAME + "=secret:smtp_password", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
	}

	@Test
	public void testExcelBundles() throws Exception {
		Assert.assertTrue(DepartmentSettings.isLocalized(TextBundle.JOURNAL_EXCEL_LABELS));
		Assert.assertFalse(DepartmentSettings.isLocalized(TextBundle.JOURNAL_EXCEL_SETTINGS));
		DepartmentSettingsBundleVO settings = DepartmentSettings.toBundleVO(TextBundle.VISIT_SCHEDULE_EXCEL_SETTINGS);
		// a workbook has one department, so its settings can be set per department:
		Assert.assertTrue(settings.getKeys().contains(VisitScheduleExcelSettingCodes.VISIT_PLAN_AUTOSIZE));
		Assert.assertTrue(settings.getKeys().contains(VisitScheduleExcelSettingCodes.VISIT_PLAN_TEMPLATE_FILE_NAME));
		// all but the writer class, which is code of the server:
		Assert.assertFalse(settings.getKeys().contains(VisitScheduleExcelSettingCodes.PAINTER_CLASS));
		Assert.assertFalse(settings.getKeys().contains(VisitScheduleExcelSettingCodes.PAINTER_SOURCE_FILES));
		Assert.assertEquals(settings.getFileKeys().size(), 6); // one template per style
		Assert.assertTrue(settings.getFileKeys().contains(VisitScheduleExcelSettingCodes.PROBAND_APPOINTMENT_SCHEDULE_TEMPLATE_FILE_NAME));
		// the journals of input fields, criteria and mass mails have no department:
		settings = DepartmentSettings.toBundleVO(TextBundle.JOURNAL_EXCEL_SETTINGS);
		Assert.assertTrue(settings.getKeys().contains(JournalExcelSettingCodes.TRIAL_TEMPLATE_FILE_NAME));
		Assert.assertTrue(settings.getKeys().contains(JournalExcelSettingCodes.DEPARTMENT_TEMPLATE_FILE_NAME));
		Assert.assertTrue(settings.getFileKeys().contains(JournalExcelSettingCodes.ECRF_TEMPLATE_FILE_NAME));
		Assert.assertFalse(settings.getKeys().contains(JournalExcelSettingCodes.INPUT_FIELD_TEMPLATE_FILE_NAME));
		Assert.assertFalse(settings.getFileKeys().contains(JournalExcelSettingCodes.CRITERIA_TEMPLATE_FILE_NAME));
		Assert.assertFalse(settings.getFileKeys().contains(JournalExcelSettingCodes.MASS_MAIL_TEMPLATE_FILE_NAME));
		Assert.assertEquals(settings.getFileKeys().size(), 8);
		DepartmentSettingsBundleVO labels = DepartmentSettings.toBundleVO(TextBundle.JOURNAL_EXCEL_LABELS);
		Assert.assertTrue(labels.getKeys().contains(JournalExcelLabelCodes.PROBAND_VO_FIELD_COLUMNS));
		Assert.assertFalse(labels.getKeys().contains(JournalExcelLabelCodes.INPUT_FIELD_VO_FIELD_COLUMNS));
	}

	@Test
	public void testExcelSettingsCheck() throws Exception {
		DepartmentSettings.check(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.AUTOSIZE + "=false\n" + TeamMembersExcelSettingCodes.PAGE_BREAK_AT_ROW
				+ "=40\n" + TeamMembersExcelSettingCodes.SCALE_FACTOR + "=null\n" + TeamMembersExcelSettingCodes.HEAD_FORMAT + "=Arial,6,true,LIGHTGRAY,null,null,null,null,true\n"
				+ TeamMembersExcelSettingCodes.ROW_FORMAT + "=\n" + TeamMembersExcelSettingCodes.TEMPLATE_FILE_NAME + "=", 1l, fileDao);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.AUTOSIZE + "=yes", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.PAGE_BREAK_AT_ROW + "=many", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.HEAD_FORMAT + "=Arial,big,true,LIGHTGRAY,null,null,null,null,true",
				ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.HEAD_FORMAT + "=Arial,6,true,NOCOLOUR,null,null,null,null,true",
				ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.HEAD_FORMAT + "=Arial,6", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		// rows, columns and scales are not negative:
		DepartmentSettings.check(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.ROW_OFFSET_FIRST_PAGE + "=0", 1l, fileDao);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.ROW_OFFSET_FIRST_PAGE + "=-1", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.COL_OFFSET + "=-2", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.VO_GRAPH_RECURSION_DEPTH + "=-1",
				ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		// the queues of the audit trail are names of eCRF issue queues:
		DepartmentSettings.check(TextBundle.AUDIT_TRAIL_EXCEL_SETTINGS, AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_QUEUES + "=QUERY,VALIDATION", 1l, fileDao);
		DepartmentSettings.check(TextBundle.AUDIT_TRAIL_EXCEL_SETTINGS, AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_QUEUES + "=", 1l, fileDao);
		assertRefused(TextBundle.AUDIT_TRAIL_EXCEL_SETTINGS, AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_QUEUES + "=QUERY,NOT_A_QUEUE",
				ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, "no_such_setting=1", ServiceExceptionCodes.DEPARTMENT_SETTINGS_UNKNOWN_KEY);
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.PAINTER_CLASS + "=org.phoenixctms.ctsms.excel.MyWriter",
				ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_FILES_ONLY);
		assertRefused(TextBundle.JOURNAL_EXCEL_SETTINGS, JournalExcelSettingCodes.INPUT_FIELD_TEMPLATE_FILE_NAME + "=", ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_FILES_ONLY);
		assertRefused(TextBundle.JOURNAL_EXCEL_LABELS, JournalExcelLabelCodes.CRITERIA_VO_FIELD_COLUMNS + "=id", ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_FILES_ONLY);
		DepartmentSettings.check(TextBundle.JOURNAL_EXCEL_LABELS, JournalExcelLabelCodes.TRIAL_VO_FIELD_COLUMNS + "=id,title", 1l, fileDao);
		// neither a file of the server nor one of the department, and the file of another department:
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.TEMPLATE_FILE_NAME + "=/no/such/template.xlsx",
				ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_FILE);
		addFile(1l, 2l, "/02 - Excel Templates/", "team.xlsx");
		assertRefused(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, TeamMembersExcelSettingCodes.TEMPLATE_FILE_NAME + "=file:/02 - Excel Templates/team.xlsx",
				ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_FILE);
	}

	@Test
	public void testLabelsCheck() throws Exception {
		DepartmentSettings.check(TextBundle.CV_PDF_LABELS, CVPDFLabelCodes.PAGE_NUMBER + "=page {0} / {1}", 1l, fileDao);
		assertRefused(TextBundle.CV_PDF_LABELS, "no_such_label=x", ServiceExceptionCodes.DEPARTMENT_SETTINGS_UNKNOWN_KEY);
		assertRefused(TextBundle.CV_PDF_LABELS, CVPDFLabelCodes.PAGE_NUMBER + "=page {0", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE);
		assertRefused(TextBundle.TRUSTED_HOSTS, "x=y", ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED);
	}

	@Test
	public void testTemplateCheck() throws Exception {
		// neither a file of the server nor one of the department:
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.TEMPLATE_FILE_NAME + "=/no/such/template.pdf", ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_FILE);
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.TEMPLATE_FILE_NAME + "=file:/01 - PDF Templates/cv.pdf",
				ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_FILE);
		// the file of another department:
		addFile(1l, 2l, "/01 - PDF Templates/", "cv.pdf");
		assertRefused(TextBundle.CV_PDF_SETTINGS, CVPDFSettingCodes.TEMPLATE_FILE_NAME + "=file:/01 - PDF Templates/cv.pdf",
				ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_FILE);
	}

	@Test
	public void testFileReferences() throws Exception {
		Assert.assertTrue(DepartmentFiles.isReference("file:/a.pdf"));
		Assert.assertFalse(DepartmentFiles.isReference("/ctsms/pdf_templates/a.pdf"));
		Assert.assertFalse(DepartmentFiles.isReference(null));
		Assert.assertEquals(DepartmentFiles.toReference("/01 - PDF Templates/", "a.pdf"), "file:/01 - PDF Templates/a.pdf");
		Assert.assertEquals(DepartmentFiles.toReference("/", "a.pdf"), "file:/a.pdf");
		// the references to one file are equal once normalized:
		Assert.assertEquals(DepartmentFiles.normalize("file:a.pdf"), "file:/a.pdf");
		Assert.assertEquals(DepartmentFiles.normalize("file:/a.pdf"), "file:/a.pdf");
		Assert.assertEquals(DepartmentFiles.normalize("file:01 - PDF Templates/a.pdf"), DepartmentFiles.normalize("file:/01 - PDF Templates/a.pdf"));
		Assert.assertNull(DepartmentFiles.normalize("file:/01 - PDF Templates/"));
		Assert.assertNull(DepartmentFiles.normalize("/ctsms/pdf_templates/a.pdf"));
		addFile(1l, 1l, "/01 - PDF Templates/", "a.pdf");
		addFile(2l, 1l, "/01 - PDF Templates/", "a.pdf");
		addFile(3l, 1l, "/", "a.pdf");
		addFile(4l, 2l, "/01 - PDF Templates/", "b.pdf");
		// the newest file of the folder with this name:
		Assert.assertEquals(DepartmentFiles.find(fileDao, 1l, "file:/01 - PDF Templates/a.pdf").getId(), Long.valueOf(2l));
		Assert.assertEquals(DepartmentFiles.find(fileDao, 1l, "file:/a.pdf").getId(), Long.valueOf(3l));
		Assert.assertEquals(DepartmentFiles.find(fileDao, 1l, "file:a.pdf").getId(), Long.valueOf(3l));
		Assert.assertNull(DepartmentFiles.find(fileDao, 1l, "file:/01 - PDF Templates/b.pdf"));
		Assert.assertNull(DepartmentFiles.find(fileDao, 1l, "file:/01 - PDF Templates/"));
		Assert.assertNull(DepartmentFiles.find(fileDao, null, "file:/a.pdf"));
	}
}
