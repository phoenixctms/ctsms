package org.phoenixctms.ctsms.selenium.trial;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.poi.ss.usermodel.Sheet;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.fileprocessors.ProcessorJobOutput;
import org.phoenixctms.ctsms.fileprocessors.xls.XlsArchive;
import org.phoenixctms.ctsms.fileprocessors.xls.XlsReader;
import org.phoenixctms.ctsms.selenium.SeleniumTestBase;
import org.phoenixctms.ctsms.service.shared.InputFieldService;
import org.phoenixctms.ctsms.service.shared.JobService;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.service.trial.TrialService;
import org.phoenixctms.ctsms.test.EcrfValidationTestVector;
import org.phoenixctms.ctsms.test.InkStroke;
import org.phoenixctms.ctsms.test.InputFieldValuesEnum;
import org.phoenixctms.ctsms.test.xls.XlsImporter;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.Compress;
import org.phoenixctms.ctsms.util.InputFieldL10nTextUtil;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.phoenixctms.ctsms.vo.BundleTextOutVO;
import org.phoenixctms.ctsms.vo.DepartmentVO;
import org.phoenixctms.ctsms.vo.ECRFFieldInVO;
import org.phoenixctms.ctsms.vo.ECRFFieldOutVO;
import org.phoenixctms.ctsms.vo.ECRFInVO;
import org.phoenixctms.ctsms.vo.ECRFOutVO;
import org.phoenixctms.ctsms.vo.InputFieldImageVO;
import org.phoenixctms.ctsms.vo.InputFieldInVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.JobFileVO;
import org.phoenixctms.ctsms.vo.JobOutVO;
import org.phoenixctms.ctsms.vo.PasswordInVO;
import org.phoenixctms.ctsms.vo.TrialInVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.UserInVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@Listeners(EcrfDataEntryTest.class)
public class EcrfDataEntryTest extends SeleniumTestBase implements ProcessorJobOutput {

	private final static String ECRF_FILE = "ecrfs.xls";
	private final static String ECRF_FILE_ENCODING = null;
	private String departmentPassword;
	private DepartmentVO department;
	private String userName;
	private String userPassword;
	private TrialOutVO trial;
	private Long probandId;
	private XlsImporter xlsImporter;
	// the localization texts of the sketch field's eCRF section, carried by the eCRF setup export and import:
	private final static String L10N_SECTION = "sketch";
	private final static String L10N_LOCALE = "de";
	private final static String L10N_SECTIONS_SHEET = "l10n_ecrffieldsections";
	private final static String L10N_CHANGED_TEXT = "changed";
	private String sectionText;
	private String sectionTextLocalized;
	private final static String ECRF_FIELD_TITLE = "sketch title";
	private final static String ECRF_FIELD_COMMENT = "sketch comment";
	private final static Pattern FILE_NAME_ID_REGEXP = Pattern.compile("'([0-9a-z._-]+)' \\(file ID (\\d+)\\)");
	private final static int FILE_DOWNLOAD_TIMEOUT_MS = 60_000;
	private final static String EXPORT_FILES_FILE_NAME_PREFIX = "ecrf_files_";
	// exported FILE values are "<zip entry path> (<md5>)", the entry path being "<proband id>/<column name>/<file name>":
	private final static Pattern EXPORTED_FILE_VALUE_REGEXP = Pattern.compile("^(.+) \\(([0-9a-fA-F]{32})\\)$");
	private String exportFile;
	private String exportFilesFile;
	private HashMap<String, String> exportedFileMd5s = new LinkedHashMap<String, String>();
	private Connection connection;
	private final static String SKETCH_BACKGROUND_FILE = "sketch_background.png";
	private final static int INPUT_FIELD_NAME_COLUMN_INDEX = 0;
	private final static int INPUT_FIELD_SKETCH_BACKGROUND_COLUMN_INDEX = 14;
	private AuthenticationVO auth;
	private InputFieldOutVO sketchField;
	// a field type other than sketch with an image (illustration):
	private InputFieldOutVO illustratedField;
	private String exportSetupFile;
	// a repeatable eCRF, entered twice:
	private final static String REPEATABLE_ECRF_NAME = "repeatable ecrf";
	private final static String REPEATABLE_ECRF_SECTION = "repeated section";
	private final static String[] REPEATABLE_ECRF_VALUES = { "first entry", "second entry" };
	private final static String ECRF_LIST_ID = "tabView:trialecrfstatusentry_form:trialecrfstatus_ecrf_list";
	private ECRFOutVO repeatableEcrf;
	private ECRFFieldOutVO repeatableEcrfField;

	private XlsImporter getXlsImporter() {
		if (xlsImporter == null) {
			xlsImporter = getApplicationContext().getBean(XlsImporter.class);
			xlsImporter.setJobOutput(this);
		}
		return xlsImporter;
	}

	@BeforeClass(description = "Create a department for test user, subjects and trial.")
	public void init_00_setup_department() throws Exception {
		String departmentName = "dept-" + getTestId();
		departmentPassword = departmentName;
		department = getTestDataProvider().createDepartment(departmentName, true, departmentPassword);
	}

	@BeforeClass(description = "Create a test user.")
	public void init_01_setup_user() throws Exception {
		userName = "user-" + getTestId();
		userPassword = userName;
		UserOutVO user = createUser(userName, userPassword, department.getId(), departmentPassword);
		setProviderAuth(userName, userPassword);
		auth = createAuth(userName, userPassword);
		getXlsImporter().setAuth(auth);
	}

	@BeforeClass(description = "Create a test trial.")
	public void init_02_setup_trial() throws Exception {
		String trialName = "trial-" + getTestId();
		trial = createTrial(trialName, department.getId());
	}

	@Test(description = "Try to open the trial page of the Phoenix CTMS test instance. It will redirect to the login page at first.")
	public void test_01_open_trial_page() {
		load(getUrl("/trial/trial.jsf?trialid=" + trial.getId()));
	}

	@Test(description = "Log in with the user created for this test.")
	public void test_02_login() {
		login(userName, userPassword);
	}

	@Test(description = "Execute trial job for importing a predefined eCRF setup (ecrf.xls).")
	public void test_03_import_ecrf_setup_job() throws Throwable {
		clickTab("tabView:trialjobs");
		String job = "import eCRF setup";
		clickJobTypeSelectOneRadio("tabView:trialjob_form", job);
		uploadFile("tabView:trialjob_form:jobFileUpload", getResourceFilePath(ECRF_FILE));
		waitForUploadSuccessful("tabView:trialjob_form");
		clickButton("tabView:trialjob_form:addJob");
		if (waitForAddOperationSuccessful("tabView:trialjob_form")) {
			if (waitForJobSuccessful("tabView:trialjob_form", 60l)) {
				info("loading eCRF validation test data from " + getResourceFilePath(ECRF_FILE));
				getXlsImporter().loadEcrfValidationVectors(getResourceFilePath(ECRF_FILE), ECRF_FILE_ENCODING, trial.getId());
				return;
			}
		}
		testFailed(job + " failed");
	}

	@Test(description = "Enroll a new blinded subject (with auto-generated alias) in the trial's subject list.")
	public void test_04_enroll_subject() throws IOException {
		clickTab("tabView:probandlistentries");
		clickButton("tabView:probandlist_form:probandListTabView:addProbandListEntryCreateProband");
		if (waitForAddOperationSuccessful("tabView:probandlist_form")) {
			String subjectId = getTabTitle("tabView:probandlist_form:probandListTabView:probandListEntryMain").replaceFirst("^Proband:\\s*", "");
			probandId = getTestDataProvider().getProband(subjectId).getId();
			testOK("proband ID " + probandId.toString() + " enrolled: " + subjectId);
			return;
		}
		testFailed("enrolling subject failed");
	}

	@Test(description = "Enter eCRF data provided by the 'validation' spreadsheet of the eCRF setup (ecrf.xls).")
	public void test_05_enter_ecrf_values() throws IOException {
		clickTab("tabView:trialecrfstatusentries");
		filterDatatable("tabView:trialecrfstatusentry_form:trialecrfstatus_proband_list", "Proband ID", probandId.toString());
		if (getCountFromDatatableHead("tabView:trialecrfstatusentry_form:trialecrfstatus_proband_list") == 1l) {
			clickDatatableRow("tabView:trialecrfstatusentry_form:trialecrfstatus_proband_list", 0);
			Long ecrfCount = getCountFromDatatableHead("tabView:trialecrfstatusentry_form:trialecrfstatus_ecrf_list");
			for (int i = 0; i < ecrfCount; i++) {
				clickDatatableRow("tabView:trialecrfstatusentry_form:trialecrfstatus_ecrf_list", i);
				String ecrfName = getTdLabelValue("tabView:trialecrfstatusentry_form:ecrf_detail", "eCRF name");
				String ecrfRevision = getTdLabelValue("tabView:trialecrfstatusentry_form:ecrf_detail", "eCRF revision");
				clickSelectOneMenu("tabView:trialecrfstatusentry_form:section_filter", 0);
				waitForAjax();
				List<EcrfValidationTestVector> vectors = getXlsImporter().getEcrfValidationTestVectors(ecrfName, ecrfRevision);
				if (vectors != null && vectors.size() > 0) {
					Iterator<EcrfValidationTestVector> it = vectors.iterator();
					while (it.hasNext()) {
						enterValue(it.next());
					}
					clickButton("tabView:trialecrfstatusentry_form:update");
					if (!waitForUpdateOperationSuccessful("tabView:trialecrfstatusentry_form")) {
						testFailed("saving eCRF values failed");
						return;
					}
				}
			}
			testOK("eCRF values saved");
			return;
		} else {
			testFailed("cannot select proband ID " + probandId.toString() + " for eCRF data entry");
		}
	}

	@Test(description = "Execute trial jobs for exporting eCRF data as SQLite database and the uploaded files as zip.")
	public void test_06_export_ecrf_data_job() throws Throwable {
		setSkipScreenshot(true);
		exportEcrfData();
	}

	/**
	 * Runs the eCRF data export jobs of the trial (SQLite database, uploaded files zip) and downloads the exported files.
	 */
	private void exportEcrfData() throws Throwable {
		closeSqliteConnection();
		exportFile = null;
		exportFilesFile = null;
		clickTab("tabView:trialjobs");
		runEcrfDataExportJob("export eCRF data: SQLite");
		if (CommonUtil.isEmptyString(exportFile)) {
			testFailed("SQLite export file not downloaded");
		}
		runEcrfDataExportJob("export eCRF data: uploaded files (.zip)");
	}

	private void runEcrfDataExportJob(String job) throws Throwable {
		clickJobTypeSelectOneRadio("tabView:trialjob_form", job);
		clickButton("tabView:trialjob_form:addJob");
		if (waitForAddOperationSuccessful("tabView:trialjob_form")) {
			if (waitForJobSuccessful("tabView:trialjob_form", 60l)) {
				Matcher matcher = FILE_NAME_ID_REGEXP.matcher(getJobOutput("tabView:trialjob_form"));
				while (matcher.find()) {
					String fileName = matcher.group(1);
					String fileId = matcher.group(2);
					if (!isExportedEcrfFile(fileName)) {
						info("skipping non-export file '" + fileName + "' (file ID " + fileId + ")");
						continue;
					}
					File file = new File(getTestDirectory(), fileName);
					downloadFile(fileId, file);
					if (CommonUtil.getMimeType(file).equals("application/x-sqlite3")) {
						exportFile = file.getCanonicalPath();
					} else if (fileName.startsWith(EXPORT_FILES_FILE_NAME_PREFIX) && fileName.endsWith(".zip")) {
						exportFilesFile = file.getCanonicalPath();
					}
					info("file " + file.getCanonicalPath() + " saved");
				}
				return;
			}
		}
		testFailed(job + " failed");
	}

	private static boolean isExportedEcrfFile(String fileName) {
		String lower = fileName.toLowerCase();
		return lower.endsWith(".db") || lower.endsWith(".csv") || lower.endsWith(".xlsx") || lower.endsWith(".xls") || lower.endsWith(".zip");
	}

	/**
	 * Downloads a file of the trial as the test user. The exported files are public (file servlet) only if the bulk processor is
	 * configured so.
	 */
	private void downloadFile(String fileId, File file) throws IOException {
		HttpURLConnection connection = (HttpURLConnection) (new URL(getUrl("rest/file/" + fileId))).openConnection();
		connection.setRequestProperty("Authorization",
				"Basic " + Base64.getEncoder().encodeToString((userName + ":" + userPassword).getBytes(StandardCharsets.UTF_8)));
		connection.setConnectTimeout(FILE_DOWNLOAD_TIMEOUT_MS);
		connection.setReadTimeout(FILE_DOWNLOAD_TIMEOUT_MS);
		if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
			testFailed("download of " + file.getName() + " failed: HTTP " + connection.getResponseCode());
		}
		try (InputStream in = connection.getInputStream()) {
			Files.copy(in, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
	}

	@Test(description = "Verify exported values found in the SQLite database with the expected values provided by the 'validation' spreadsheet of the eCRF setup (ecrf.xls).")
	public void test_07_verify_exported_ecrf_values() throws Throwable {
		setSkipScreenshot(true);
		List<EcrfValidationTestVector> vectors = getXlsImporter().getEcrfValidationTestVectors();
		if (vectors != null && vectors.size() > 0) {
			Iterator<EcrfValidationTestVector> it = vectors.iterator();
			getSqliteConnection().setAutoCommit(false);
			while (it.hasNext()) {
				checkExportedValue(it.next());
			}
			checkNoUnexpectedExportValues();
			getSqliteConnection().rollback();
		}
	}

	private Connection getSqliteConnection() throws SQLException {
		if (connection == null) {
			String url = "jdbc:sqlite:" + exportFile;
			connection = DriverManager.getConnection(url);
			info("SQLite database " + exportFile + " connected");
		}
		return connection;
	}

	@Override
	@AfterClass(alwaysRun = true)
	public void tearDown() {
		closeSqliteConnection();
		super.tearDown();
	}

	private void closeSqliteConnection() {
		if (connection != null) {
			try {
				connection.close();
				info("SQLite database " + exportFile + " disconnected");
			} catch (SQLException ex) {
				debug(ex.getMessage());
			}
			connection = null;
		}
	}

	@Test(description = "Verify the files of the exported FILE values in the zip file uploaded by the eCRF data export, with the file names and MD5s found in the SQLite database.")
	public void test_08_verify_exported_ecrf_files() throws Throwable {
		setSkipScreenshot(true);
		if (exportedFileMd5s.size() > 0) {
			if (CommonUtil.isEmptyString(exportFilesFile)) {
				testFailed("eCRF files zip not downloaded");
				return;
			}
			HashMap<String, String> entryMd5s = new HashMap<String, String>();
			ZipInputStream zip = new ZipInputStream(new FileInputStream(exportFilesFile));
			try {
				ZipEntry entry;
				while ((entry = zip.getNextEntry()) != null) {
					if (!entry.isDirectory()) {
						entryMd5s.put(entry.getName(), getMd5(zip.readAllBytes()));
					}
				}
			} finally {
				zip.close();
			}
			Iterator<String> it = exportedFileMd5s.keySet().iterator();
			while (it.hasNext()) {
				String entryPath = it.next();
				Assert.assertTrue(entryMd5s.containsKey(entryPath), "zip entry " + entryPath + " exists:");
				Assert.assertEquals(entryMd5s.get(entryPath), exportedFileMd5s.get(entryPath), "zip entry " + entryPath + " MD5:");
				info("zip entry " + entryPath + " OK");
			}
			Assert.assertEquals(entryMd5s.size(), exportedFileMd5s.size(), "zip entry count:");
		} else {
			info("no exported files");
		}
	}

	@Test(description = "Add a sketch field with a background image (sketch_background.png) to the trial's first eCRF.")
	public void test_09_add_sketch_field() throws Throwable {
		setSkipScreenshot(true);
		sketchField = getTestDataProvider().createSketchField("sketch-" + getTestId(), "import test", "sketch with background image", null, SKETCH_BACKGROUND_FILE,
				new TreeMap<InputFieldValuesEnum, InkStroke>(), null, null, null);
		TrialService trialService = getApplicationContext().getBean("trialService", TrialService.class);
		ECRFOutVO ecrf = trialService.getEcrfList(auth, trial.getId(), null, true, null).iterator().next();
		long position = 1l;
		Iterator<ECRFFieldOutVO> it = trialService.getEcrfFieldList(auth, trial.getId(), ecrf.getId(), false, null).iterator();
		while (it.hasNext()) {
			position = Math.max(position, it.next().getPosition() + 1l);
		}
		ECRFFieldInVO newEcrfField = new ECRFFieldInVO();
		newEcrfField.setTrialId(trial.getId());
		newEcrfField.setEcrfId(ecrf.getId());
		newEcrfField.setFieldId(sketchField.getId());
		newEcrfField.setSection("sketch");
		newEcrfField.setPosition(position);
		newEcrfField.setRef(CommonUtil.generateShortUUID());
		newEcrfField.setOptional(true);
		// a title and comment of its own, which the eCRF setup export and import have to carry (the imported setup has none):
		newEcrfField.setTitle(ECRF_FIELD_TITLE);
		newEcrfField.setComment(ECRF_FIELD_COMMENT);
		ECRFFieldOutVO ecrfField = trialService.addEcrfField(auth, newEcrfField);
		Assert.assertEquals(ecrfField.getTitleL10nKey(), ECRF_FIELD_TITLE, "title of eCRF field " + ecrfField.getUniqueName() + ":");
		Assert.assertEquals(ecrfField.getCommentL10nKey(), ECRF_FIELD_COMMENT, "comment of eCRF field " + ecrfField.getUniqueName() + ":");
		// texts of its section, for the eCRF setup export and import:
		sectionText = "sketch section " + getTestId();
		sectionTextLocalized = "Skizzenabschnitt " + getTestId();
		setSectionText("", sectionText);
		setSectionText(L10N_LOCALE, sectionTextLocalized);
		Assert.assertEquals(getSectionText(""), sectionText, "default text of section " + L10N_SECTION + ":");
		Assert.assertEquals(getSectionText(L10N_LOCALE), sectionTextLocalized, L10N_LOCALE + " text of section " + L10N_SECTION + ":");
		testOK("eCRF field " + ecrfField.getUniqueName() + " with sketch background image added, section texts saved");
	}

	@Test(description = "Add a text field with an illustration image (sketch_background.png) to the trial's first eCRF. Every field type can carry an image.")
	public void test_09b_add_illustrated_field() throws Throwable {
		setSkipScreenshot(true);
		InputFieldService inputFieldService = getApplicationContext().getBean("inputFieldService", InputFieldService.class);
		illustratedField = inputFieldService.addInputField(auth, getIllustratedField(null, null, "illustrated-" + getTestId(), true));
		Assert.assertTrue(illustratedField.getHasImage(), "input field " + illustratedField.getName() + " has an image:");
		// an illustration has no canvas size:
		Assert.assertNull(illustratedField.getWidth(), "width of input field " + illustratedField.getName() + ":");
		Assert.assertNull(illustratedField.getHeight(), "height of input field " + illustratedField.getName() + ":");
		TrialService trialService = getApplicationContext().getBean("trialService", TrialService.class);
		ECRFOutVO ecrf = trialService.getEcrfList(auth, trial.getId(), null, true, null).iterator().next();
		long position = 1l;
		Iterator<ECRFFieldOutVO> it = trialService.getEcrfFieldList(auth, trial.getId(), ecrf.getId(), false, null).iterator();
		while (it.hasNext()) {
			position = Math.max(position, it.next().getPosition() + 1l);
		}
		ECRFFieldInVO newEcrfField = new ECRFFieldInVO();
		newEcrfField.setTrialId(trial.getId());
		newEcrfField.setEcrfId(ecrf.getId());
		newEcrfField.setFieldId(illustratedField.getId());
		newEcrfField.setSection("illustration");
		newEcrfField.setPosition(position);
		newEcrfField.setRef(CommonUtil.generateShortUUID());
		newEcrfField.setOptional(true);
		ECRFFieldOutVO ecrfField = trialService.addEcrfField(auth, newEcrfField);
		testOK("eCRF field " + ecrfField.getUniqueName() + " with illustration image added");
	}

	@Test(description = "Add a repeatable eCRF with a text field to the trial. The eCRF setup export and import have to carry its 'repeatable' flag.")
	public void test_09a_add_repeatable_ecrf() throws Throwable {
		setSkipScreenshot(true);
		InputFieldOutVO textField = getTestDataProvider().createSingleLineTextField("repeatable-" + getTestId(), "import test", "text of a repeatable eCRF", null, null,
				null, null);
		TrialService trialService = getApplicationContext().getBean("trialService", TrialService.class);
		ECRFInVO newEcrf = new ECRFInVO();
		newEcrf.setTrialId(trial.getId());
		newEcrf.setName(REPEATABLE_ECRF_NAME);
		newEcrf.setRevision("v1");
		newEcrf.setTitle(REPEATABLE_ECRF_NAME);
		newEcrf.setDescription(null);
		newEcrf.setActive(true);
		newEcrf.setDisabled(false);
		newEcrf.setEnableBrowserFieldCalculation(true);
		newEcrf.setRepeatable(true);
		newEcrf.setCharge(0.0d);
		repeatableEcrf = trialService.addEcrf(auth, newEcrf);
		Assert.assertTrue(repeatableEcrf.getRepeatable(), "eCRF " + repeatableEcrf.getUniqueName() + " repeatable:");
		ECRFFieldInVO newEcrfField = new ECRFFieldInVO();
		newEcrfField.setTrialId(trial.getId());
		newEcrfField.setEcrfId(repeatableEcrf.getId());
		newEcrfField.setFieldId(textField.getId());
		newEcrfField.setSection(REPEATABLE_ECRF_SECTION);
		newEcrfField.setPosition(1l);
		newEcrfField.setRef(CommonUtil.generateShortUUID());
		newEcrfField.setOptional(true);
		newEcrfField.setAuditTrail(true);
		repeatableEcrfField = trialService.addEcrfField(auth, newEcrfField);
		testOK("repeatable eCRF " + repeatableEcrf.getUniqueName() + " with eCRF field " + repeatableEcrfField.getUniqueName() + " added");
	}

	@Test(description = "Execute trial job for exporting the eCRF setup. With the sketch background image, it has to be a zip archive containing the .xlsx and the image.")
	public void test_10_export_ecrf_setup_job() throws Throwable {
		clickTab("tabView:trialjobs");
		String job = "export eCRF setup";
		clickJobTypeSelectOneRadio("tabView:trialjob_form", job);
		clickButton("tabView:trialjob_form:addJob");
		if (waitForAddOperationSuccessful("tabView:trialjob_form")) {
			if (waitForJobSuccessful("tabView:trialjob_form", 60l)) {
				JobService jobService = getApplicationContext().getBean("jobService", JobService.class);
				JobOutVO lastJob = null;
				Iterator<JobOutVO> it = jobService.getJobs(auth, JobModule.TRIAL_JOB, trial.getId(), null).iterator();
				while (it.hasNext()) {
					JobOutVO trialJob = it.next();
					if (lastJob == null || trialJob.getId() > lastJob.getId()) {
						lastJob = trialJob;
					}
				}
				JobFileVO jobFile = jobService.getJobFile(auth, lastJob.getId());
				Assert.assertEquals(jobFile.getContentType().getMimeType(), Compress.ZIP_MIMETYPE_STRING, "exported eCRF setup mime type:");
				Assert.assertTrue(jobFile.getFileName().endsWith(".zip"), "exported eCRF setup file name " + jobFile.getFileName() + " ends with .zip:");
				XlsArchive archive = XlsArchive.read(jobFile.getDatas());
				info("exported eCRF setup " + jobFile.getFileName() + " contains " + archive.getXlsFileName() + " and " + archive.getFileCount() + " files");
				Assert.assertTrue(archive.getXlsFileName().endsWith(".xlsx"), "exported spreadsheet name " + archive.getXlsFileName() + " ends with .xlsx:");
				String backgroundPath = getSketchBackgroundPath(archive.getXlsData(), sketchField.getName());
				Assert.assertNotNull(backgroundPath, "sketch background file name (param5) of input field " + sketchField.getName() + ":");
				byte[] background = archive.getFile(backgroundPath);
				Assert.assertNotNull(background, "zip entry " + backgroundPath + " exists:");
				Assert.assertEquals(getMd5(background), getMd5(Files.readAllBytes(new File(getResourceFilePath(SKETCH_BACKGROUND_FILE)).toPath())),
						"zip entry " + backgroundPath + " MD5:");
				String illustrationPath = getSketchBackgroundPath(archive.getXlsData(), illustratedField.getName());
				Assert.assertNotNull(illustrationPath, "illustration file name (param5) of input field " + illustratedField.getName() + ":");
				byte[] illustration = archive.getFile(illustrationPath);
				Assert.assertNotNull(illustration, "zip entry " + illustrationPath + " exists:");
				Assert.assertEquals(getMd5(illustration), getMd5(Files.readAllBytes(new File(getResourceFilePath(SKETCH_BACKGROUND_FILE)).toPath())),
						"zip entry " + illustrationPath + " MD5:");
				String[] sectionTexts = getExportedSectionTexts(archive.getXlsData());
				Assert.assertNotNull(sectionTexts, "row of section " + L10N_SECTION + " in sheet " + L10N_SECTIONS_SHEET + ":");
				Assert.assertEquals(sectionTexts[0], sectionText, "exported default text of section " + L10N_SECTION + ":");
				Assert.assertEquals(sectionTexts[1], sectionTextLocalized, "exported " + L10N_LOCALE + " text of section " + L10N_SECTION + ":");
				File file = new File(getTestDirectory(), jobFile.getFileName());
				Files.write(file.toPath(), jobFile.getDatas());
				exportSetupFile = file.getCanonicalPath();
				testOK("eCRF setup exported to " + exportSetupFile + ", sketch background image " + backgroundPath);
				return;
			}
		}
		testFailed(job + " failed");
	}

	/**
	 * Saves the text of the sketch section key in a language ("" for the default texts), keeping the other keys.
	 */
	private void setSectionText(String locale, String text) throws Exception {
		InputFieldService inputFieldService = getApplicationContext().getBean("inputFieldService", InputFieldService.class);
		BundleTextOutVO current = inputFieldService.getInputFieldL10nText(auth, TextBundle.ECRF_FIELD_SECTIONS, locale);
		String currentText = current != null ? current.getText() : "";
		LinkedHashMap<String, InputFieldL10nTextUtil.Change> changes = new LinkedHashMap<String, InputFieldL10nTextUtil.Change>();
		changes.put(L10N_SECTION, new InputFieldL10nTextUtil.Change(InputFieldL10nTextUtil.parse(currentText).get(L10N_SECTION), text));
		BundleTextInVO in = new BundleTextInVO();
		in.setBundle(TextBundle.ECRF_FIELD_SECTIONS);
		in.setLocale(locale);
		in.setOriginalText(currentText);
		in.setText(InputFieldL10nTextUtil.apply(currentText, changes));
		in.setVersion(current != null ? current.getVersion() : null);
		inputFieldService.setInputFieldL10nText(auth, in);
	}

	/**
	 * The saved text of the sketch section key in a language ("" for the default texts).
	 */
	private String getSectionText(String locale) throws Exception {
		InputFieldService inputFieldService = getApplicationContext().getBean("inputFieldService", InputFieldService.class);
		BundleTextOutVO current = inputFieldService.getInputFieldL10nText(auth, TextBundle.ECRF_FIELD_SECTIONS, locale);
		return current != null ? InputFieldL10nTextUtil.parse(current.getText()).get(L10N_SECTION) : null;
	}

	/**
	 * The default and localized text of the sketch section key in the eCRF sections sheet of an exported eCRF setup.
	 */
	private static String[] getExportedSectionTexts(byte[] xlsData) throws Exception {
		try (XlsReader reader = new XlsReader(xlsData, null)) {
			Sheet sheet = reader.getSheet(L10N_SECTIONS_SHEET);
			if (sheet == null || XlsReader.getRowCount(sheet) == 0) {
				return null;
			}
			String[] header = reader.getRow(sheet, 0);
			int defaultColumn = -1;
			int localeColumn = -1;
			for (int c = 0; c < header.length; c++) {
				String head = header[c].trim();
				if ("default".equals(head)) {
					defaultColumn = c;
				} else if (L10N_LOCALE.equals(head)) {
					localeColumn = c;
				}
			}
			for (int i = 1; i < XlsReader.getRowCount(sheet); i++) {
				String[] row = reader.getRow(sheet, i);
				if (row.length > 0 && L10N_SECTION.equals(row[0])) {
					return new String[] {
							defaultColumn >= 0 && row.length > defaultColumn ? row[defaultColumn] : null,
							localeColumn >= 0 && row.length > localeColumn ? row[localeColumn] : null };
				}
			}
			return null;
		}
	}

	private static String getSketchBackgroundPath(byte[] xlsData, String inputFieldName) throws Exception {
		try (XlsReader reader = new XlsReader(xlsData, null)) {
			Sheet sheet = reader.getSheet("inputfields");
			for (int i = 1; i < XlsReader.getRowCount(sheet); i++) {
				String[] row = reader.getRow(sheet, i);
				if (row.length > INPUT_FIELD_SKETCH_BACKGROUND_COLUMN_INDEX && inputFieldName.equals(row[INPUT_FIELD_NAME_COLUMN_INDEX])) {
					String path = row[INPUT_FIELD_SKETCH_BACKGROUND_COLUMN_INDEX];
					return CommonUtil.isEmptyString(path) ? null : path;
				}
			}
			return null;
		}
	}

	@Test(description = "Clear the sketch background image, then execute trial job for importing the exported eCRF setup zip archive into a second trial. It has to restore the image.")
	public void test_11_import_ecrf_setup_zip_job() throws Throwable {
		if (CommonUtil.isEmptyString(exportSetupFile)) {
			testFailed("eCRF setup zip archive not exported");
			return;
		}
		InputFieldService inputFieldService = getApplicationContext().getBean("inputFieldService", InputFieldService.class);
		ToolsService toolsService = getApplicationContext().getBean("toolsService", ToolsService.class);
		inputFieldService.updateInputField(auth, getSketchFieldWithoutImage(inputFieldService.getInputField(auth, sketchField.getId())));
		Assert.assertFalse(toolsService.getInputFieldImage(sketchField.getId()).getHasImage(), "sketch background image cleared:");
		InputFieldOutVO illustratedFieldCleared = inputFieldService.updateInputField(auth,
				getIllustratedField(illustratedField.getId(), inputFieldService.getInputField(auth, illustratedField.getId()).getVersion(), illustratedField.getNameL10nKey(), false));
		Assert.assertFalse(illustratedFieldCleared.getHasImage(), "illustration image cleared:");
		// the import has to restore the exported section texts:
		setSectionText("", L10N_CHANGED_TEXT);
		setSectionText(L10N_LOCALE, L10N_CHANGED_TEXT);
		TrialOutVO trial2 = createTrial("trial2-" + getTestId(), department.getId());
		load(getUrl("/trial/trial.jsf?trialid=" + trial2.getId()));
		clickTab("tabView:trialjobs");
		String job = "import eCRF setup";
		clickJobTypeSelectOneRadio("tabView:trialjob_form", job);
		uploadFile("tabView:trialjob_form:jobFileUpload", exportSetupFile);
		waitForUploadSuccessful("tabView:trialjob_form");
		clickButton("tabView:trialjob_form:addJob");
		if (waitForAddOperationSuccessful("tabView:trialjob_form")) {
			if (waitForJobSuccessful("tabView:trialjob_form", 60l)) {
				// the job updated the input field in another process, so drop the stale (image cleared) entity of this
				// process' 2nd level cache:
				toolsService.clearHibernateCache();
				InputFieldImageVO image = toolsService.getInputFieldImage(sketchField.getId());
				Assert.assertTrue(image.getHasImage(), "sketch background image restored:");
				Assert.assertEquals(image.getContentType().getMimeType(), "image/png", "sketch background image mime type:");
				Assert.assertEquals(image.getFileName(), SKETCH_BACKGROUND_FILE, "sketch background image file name:");
				Assert.assertEquals(getMd5(image.getDatas()), getMd5(Files.readAllBytes(new File(getResourceFilePath(SKETCH_BACKGROUND_FILE)).toPath())),
						"sketch background image MD5:");
				InputFieldImageVO illustration = toolsService.getInputFieldImage(illustratedField.getId());
				Assert.assertTrue(illustration.getHasImage(), "illustration image restored:");
				Assert.assertEquals(illustration.getFileName(), SKETCH_BACKGROUND_FILE, "illustration image file name:");
				Assert.assertEquals(getMd5(illustration.getDatas()), getMd5(Files.readAllBytes(new File(getResourceFilePath(SKETCH_BACKGROUND_FILE)).toPath())),
						"illustration image MD5:");
				Assert.assertNull(illustration.getWidth(), "width of the restored illustration:");
				boolean found = false;
				TrialService trialService = getApplicationContext().getBean("trialService", TrialService.class);
				Iterator<ECRFFieldOutVO> it = trialService.getEcrfFieldList(auth, trial2.getId(), null, false, null).iterator();
				while (it.hasNext()) {
					if (it.next().getField().getId() == sketchField.getId()) {
						found = true;
					}
				}
				Assert.assertTrue(found, "eCRF field of input field " + sketchField.getName() + " imported:");
				// every imported eCRF field has the title and comment (keys) of its exported one:
				HashMap<String, ECRFFieldOutVO> exportedEcrfFields = new HashMap<String, ECRFFieldOutVO>();
				it = trialService.getEcrfFieldList(auth, trial.getId(), null, false, null).iterator();
				while (it.hasNext()) {
					ECRFFieldOutVO ecrfField = it.next();
					exportedEcrfFields.put(getEcrfFieldKey(ecrfField), ecrfField);
				}
				int count = 0;
				it = trialService.getEcrfFieldList(auth, trial2.getId(), null, false, null).iterator();
				while (it.hasNext()) {
					ECRFFieldOutVO ecrfField = it.next();
					ECRFFieldOutVO exportedEcrfField = exportedEcrfFields.get(getEcrfFieldKey(ecrfField));
					Assert.assertNotNull(exportedEcrfField, "exported eCRF field of imported eCRF field " + ecrfField.getUniqueName() + ":");
					Assert.assertEquals(emptyIfNull(ecrfField.getTitleL10nKey()), emptyIfNull(exportedEcrfField.getTitleL10nKey()),
							"title of imported eCRF field " + ecrfField.getUniqueName() + ":");
					Assert.assertEquals(emptyIfNull(ecrfField.getCommentL10nKey()), emptyIfNull(exportedEcrfField.getCommentL10nKey()),
							"comment of imported eCRF field " + ecrfField.getUniqueName() + ":");
					if (ecrfField.getField().getId() == sketchField.getId()) {
						Assert.assertEquals(ecrfField.getTitleL10nKey(), ECRF_FIELD_TITLE, "title of imported eCRF field " + ecrfField.getUniqueName() + ":");
						Assert.assertEquals(ecrfField.getCommentL10nKey(), ECRF_FIELD_COMMENT, "comment of imported eCRF field " + ecrfField.getUniqueName() + ":");
					}
					count++;
				}
				Assert.assertEquals(count, exportedEcrfFields.size(), "number of imported eCRF fields:");
				// only the repeatable eCRF is repeatable in the second trial, too:
				Iterator<ECRFOutVO> ecrfsIt = trialService.getEcrfList(auth, trial2.getId(), null, true, null).iterator();
				boolean repeatableEcrfFound = false;
				while (ecrfsIt.hasNext()) {
					ECRFOutVO ecrf = ecrfsIt.next();
					boolean repeatable = REPEATABLE_ECRF_NAME.equals(ecrf.getName());
					repeatableEcrfFound |= repeatable;
					Assert.assertEquals(ecrf.getRepeatable(), repeatable, "imported eCRF " + ecrf.getUniqueName() + " repeatable:");
				}
				Assert.assertTrue(repeatableEcrfFound, "eCRF " + REPEATABLE_ECRF_NAME + " imported:");
				Assert.assertEquals(getSectionText(""), sectionText, "imported default text of section " + L10N_SECTION + ":");
				Assert.assertEquals(getSectionText(L10N_LOCALE), sectionTextLocalized, "imported " + L10N_LOCALE + " text of section " + L10N_SECTION + ":");
				testOK("eCRF setup zip archive imported, sketch background image, illustration image and section texts restored");
				return;
			}
		}
		testFailed(job + " failed");
	}

	@Test(description = "Enter two entries of the repeatable eCRF: the first one by selecting the eCRF, the second one with 'Add another form'. Each entry has to keep its own value.")
	public void test_12_enter_repeatable_ecrf_entries() throws Throwable {
		load(getUrl("/trial/trial.jsf?trialid=" + trial.getId()));
		clickTab("tabView:trialecrfstatusentries");
		filterDatatable("tabView:trialecrfstatusentry_form:trialecrfstatus_proband_list", "Proband ID", probandId.toString());
		clickDatatableRow("tabView:trialecrfstatusentry_form:trialecrfstatus_proband_list", 0);
		// without an entry the repeatable eCRF has one (blank) row:
		filterDatatable(ECRF_LIST_ID, "Name", REPEATABLE_ECRF_NAME);
		Assert.assertEquals(getEcrfListEntryNumbers().toString(), "[#1]", "eCRF list rows without an entry:");
		int rowNum = 0;
		clickDatatableRow(ECRF_LIST_ID, rowNum);
		Assert.assertEquals(getTdLabelValue("tabView:trialecrfstatusentry_form:ecrf_detail", "eCRF name"), REPEATABLE_ECRF_NAME + " #1", "eCRF name of row " + rowNum + ":");
		if (!saveRepeatableEcrfValue(REPEATABLE_ECRF_VALUES[0])) {
			return;
		}
		Assert.assertEquals(getEcrfListEntryNumbers().toString(), "[#1]", "eCRF list rows with one entry:");
		clickButton("tabView:trialecrfstatusentry_form:addEcrfEntry_button");
		Assert.assertEquals(getTdLabelValue("tabView:trialecrfstatusentry_form:ecrf_detail", "eCRF name"), REPEATABLE_ECRF_NAME + " #2", "eCRF name of the second form:");
		Assert.assertEquals(getRepeatableEcrfValue(), "", "value of the new entry:");
		if (!saveRepeatableEcrfValue(REPEATABLE_ECRF_VALUES[1])) {
			return;
		}
		Assert.assertEquals(getEcrfListEntryNumbers().toString(), "[#1, #2]", "eCRF list rows with two entries:");
		for (int i = 0; i < REPEATABLE_ECRF_VALUES.length; i++) {
			clickDatatableRow(ECRF_LIST_ID, rowNum + i);
			Assert.assertEquals(getTdLabelValue("tabView:trialecrfstatusentry_form:ecrf_detail", "eCRF name"), REPEATABLE_ECRF_NAME + " #" + (i + 1), "eCRF name of row " + (rowNum + i) + ":");
			Assert.assertEquals(getRepeatableEcrfValue(), REPEATABLE_ECRF_VALUES[i], "value of entry " + (i + 1) + ":");
		}
		testOK(REPEATABLE_ECRF_VALUES.length + " entries of eCRF " + REPEATABLE_ECRF_NAME + " saved");
	}

	/**
	 * The "Form" column of the rows shown in the eCRF list.
	 */
	private ArrayList<String> getEcrfListEntryNumbers() {
		ArrayList<String> result = new ArrayList<String>();
		int index = 0;
		Iterator<WebElement> it = getChromeDriver().findElements(By.xpath("//div[@id='" + ECRF_LIST_ID + "']//thead//tr[@role='row']//th")).iterator();
		while (it.hasNext() && !"Form".equals(it.next().getText())) {
			index++;
		}
		it = getChromeDriver().findElements(By.xpath("//tbody[@id='" + ECRF_LIST_ID + "_data']/tr[@data-ri]")).iterator();
		while (it.hasNext()) {
			result.add(it.next().findElements(By.xpath("./td")).get(index).getText());
		}
		info("entries in the eCRF list: " + result.toString());
		return result;
	}

	private String getRepeatableEcrfFieldId() {
		return getFieldIdBySectionPositionName(REPEATABLE_ECRF_SECTION, repeatableEcrfField.getPosition(), repeatableEcrfField.getField().getName());
	}

	private String getRepeatableEcrfValue() {
		return getChromeDriver().findElement(By.id(getRepeatableEcrfFieldId())).getAttribute("value");
	}

	private boolean saveRepeatableEcrfValue(String value) {
		sendKeys(getRepeatableEcrfFieldId(), value);
		clickButton("tabView:trialecrfstatusentry_form:update");
		if (!waitForUpdateOperationSuccessful("tabView:trialecrfstatusentry_form")) {
			testFailed("saving eCRF value '" + value + "' failed");
			return false;
		}
		return true;
	}

	@Test(description = "Execute trial job for exporting eCRF data again. The SQLite database has to contain one value per entry of the repeatable eCRF, with its repeat index.")
	public void test_13_verify_exported_repeatable_ecrf_values() throws Throwable {
		setSkipScreenshot(true);
		exportEcrfData();
		if (CommonUtil.isEmptyString(exportFile)) {
			return;
		}
		PreparedStatement ps = getSqliteConnection()
				.prepareStatement("select repeat_index, value from ecrf_data_vertical where ecrf_field_id = ? order by (repeat_index + 0)");
		ps.setString(1, Long.toString(repeatableEcrfField.getId()));
		ResultSet rs = ps.executeQuery();
		int count = 0;
		while (rs.next()) {
			Assert.assertTrue(count < REPEATABLE_ECRF_VALUES.length, "exported entries of eCRF " + REPEATABLE_ECRF_NAME + ":");
			Assert.assertEquals(Integer.parseInt(rs.getString("repeat_index")), count, "exported repeat index of entry " + (count + 1) + ":");
			Assert.assertEquals(rs.getString("value"), REPEATABLE_ECRF_VALUES[count], "exported value of entry " + (count + 1) + ":");
			count++;
		}
		rs.close();
		ps.close();
		Assert.assertEquals(count, REPEATABLE_ECRF_VALUES.length, "exported entries of eCRF " + REPEATABLE_ECRF_NAME + ":");
		// the other eCRFs have no repeat index:
		ps = getSqliteConnection().prepareStatement("select count(*) from ecrf_data_vertical where ecrf_id <> ? and repeat_index is not null and repeat_index <> ''");
		ps.setString(1, Long.toString(repeatableEcrf.getId()));
		rs = ps.executeQuery();
		rs.next();
		Assert.assertEquals(rs.getInt(1), 0, "exported values of other eCRFs with a repeat index:");
		rs.close();
		ps.close();
		testOK(count + " exported entries of eCRF " + REPEATABLE_ECRF_NAME + " OK");
	}

	/**
	 * Identifies an eCRF field across the exporting and the importing trial: eCRF name and revision, section and position.
	 */
	private static String getEcrfFieldKey(ECRFFieldOutVO ecrfField) {
		return ecrfField.getEcrf().getName() + "|" + emptyIfNull(ecrfField.getEcrf().getRevision()) + "|" + emptyIfNull(ecrfField.getSection()) + "|"
				+ ecrfField.getPosition();
	}

	/**
	 * Empty cells of the setup sheets are imported as empty strings.
	 */
	private static String emptyIfNull(String value) {
		return value != null ? value : "";
	}

	private InputFieldInVO getIllustratedField(Long id, Long version, String name, boolean withImage) throws Throwable {
		InputFieldInVO result = new InputFieldInVO();
		result.setId(id);
		result.setVersion(version);
		result.setFieldType(InputFieldType.SINGLE_LINE_TEXT);
		result.setName(name);
		result.setTitle("text with illustration");
		result.setCategory("import test");
		if (withImage) {
			byte[] data = Files.readAllBytes(new File(getResourceFilePath(SKETCH_BACKGROUND_FILE)).toPath());
			result.setDatas(data);
			result.setMimeType(CommonUtil.getMimeType(data, SKETCH_BACKGROUND_FILE));
			result.setFileName(SKETCH_BACKGROUND_FILE);
		}
		return result;
	}

	private static InputFieldInVO getSketchFieldWithoutImage(InputFieldOutVO inputField) {
		InputFieldInVO result = new InputFieldInVO();
		result.setId(inputField.getId());
		result.setVersion(inputField.getVersion());
		result.setFieldType(InputFieldType.SKETCH);
		result.setLocalized(inputField.getLocalized());
		result.setName(inputField.getNameL10nKey());
		result.setTitle(inputField.getTitleL10nKey());
		result.setCategory(inputField.getCategory());
		result.setExternalId(inputField.getExternalId());
		result.setTopComment(inputField.getTopCommentL10nKey());
		result.setBottomComment(inputField.getBottomCommentL10nKey());
		result.setValidationErrorMsg(inputField.getValidationErrorMsgL10nKey());
		result.setMinSelections(inputField.getMinSelections());
		result.setMaxSelections(inputField.getMaxSelections());
		// without an image, width and height are required:
		result.setWidth(inputField.getWidth());
		result.setHeight(inputField.getHeight());
		return result;
	}

	private static String getMd5(byte[] data) throws Exception {
		return CommonUtil.getHex(MessageDigest.getInstance("MD5").digest(data)).toLowerCase();
	}

	private static boolean isFile(EcrfValidationTestVector vector) {
		return InputFieldType.FILE.equals(vector.getEcrfField().getField().getFieldType().getType());
	}

	// the validation sheet holds the uploaded test resource file as input value, and its name as exported value:
	private void checkExportedFileValue(EcrfValidationTestVector vector, String value) throws Exception {
		String label = vector.toString();
		Matcher matcher = EXPORTED_FILE_VALUE_REGEXP.matcher(value != null ? value : "");
		Assert.assertTrue(matcher.find(), label + " exported value '" + value + "' format:");
		String entryPath = matcher.group(1);
		String md5 = matcher.group(2).toLowerCase();
		Assert.assertTrue(entryPath.startsWith(probandId.toString() + "/"), label + " exported file path '" + entryPath + "' proband ID:");
		Assert.assertEquals(entryPath.substring(entryPath.lastIndexOf('/') + 1), vector.getExportedValue(), label + " exported file name:");
		Assert.assertEquals(md5, getMd5(Files.readAllBytes(new File(getResourceFilePath(vector.getInputValue())).toPath())), label + " exported file MD5:");
		exportedFileMd5s.put(entryPath, md5);
	}

	private void checkExportedValue(EcrfValidationTestVector vector) throws Exception {
		String label = vector.toString();
		String selectSql = "select value from ecrf_data_vertical where ecrf_field_id = ?";
		String deleteSql = "delete from ecrf_data_vertical where ecrf_field_id = ?";
		if (vector.hasIndex()) {
			selectSql += " and (series_index + 0) = (? + 0)";
			deleteSql += " and (series_index + 0) = (? + 0)";
		}
		PreparedStatement selectPs = getSqliteConnection().prepareStatement(selectSql);
		PreparedStatement deletePs = getSqliteConnection().prepareStatement(deleteSql);
		selectPs.setString(1, Long.toString(vector.getEcrfField().getId()));
		deletePs.setString(1, Long.toString(vector.getEcrfField().getId()));
		if (vector.hasIndex()) {
			selectPs.setString(2, vector.getIndex());
			deletePs.setString(2, vector.getIndex());
		}
		ResultSet rs = selectPs.executeQuery();
		int count = 0;
		while (rs.next()) {
			if (isFile(vector)) {
				checkExportedFileValue(vector, rs.getString("value"));
			} else {
				Assert.assertEquals(rs.getString("value"), vector.getExportedValue(), label + " exported value:");
			}
			count++;
		}
		Assert.assertEquals(count, 1, label + " exported value count:");
		deletePs.execute();
		rs.close();
		selectPs.close();
		deletePs.close();
		info(label + " exported value OK: '" + vector.getExportedValue() + "'");
	}

	private void checkNoUnexpectedExportValues() throws SQLException {
		String sql = "select horizontal_colnames,series_index,value from ecrf_data_vertical";
		Statement s = getSqliteConnection().createStatement();
		ResultSet rs = s.executeQuery(sql);
		int count = 0;
		while (rs.next()) {
			info("unexpected export value " + rs.getString("horizontal_colnames") + ": '" + rs.getString("value") + "'");
			//Assert.assertEquals(rs.getString("value"), vector.getExportedValue(), label + " exported value: ");
			count++;
		}
		Assert.assertEquals(count, 0, "unexpected export values:");
		rs.close();
		s.close();
		info("no unexpected export values");
	}

	private String getFieldId(EcrfValidationTestVector vector) {
		return getFieldIdBySectionPositionName(
				vector.getEcrfField().getSection(),
				vector.getEcrfField().getPosition(),
				vector.getEcrfField().getField().getName(),
				vector.getIndex());
	}

	private void enterValue(EcrfValidationTestVector vector) throws IOException {
		switch (vector.getEcrfField().getField().getFieldType().getType()) {
			case SINGLE_LINE_TEXT:
			case MULTI_LINE_TEXT:
			case AUTOCOMPLETE:
			case INTEGER:
			case FLOAT:
				new TrialEcrfFieldEntry() {

					@Override
					protected void entry() {
						String fieldId = getFieldId(vector);
						sendKeys(fieldId, vector.getInputValue());
						saveSeriesSection(fieldId, vector.hasIndex());
					}
				}.enter();
				break;
			case CHECKBOX:
				new TrialEcrfFieldEntry() {

					@Override
					protected void entry() {
						String fieldId = getFieldId(vector);
						if (Boolean.parseBoolean(vector.getInputValue())) {
							clickCheckbox(fieldId);
						}
						saveSeriesSection(fieldId, vector.hasIndex());
					}
				}.enter();
				break;
			case DATE:
			case TIME:
			case TIMESTAMP:
				new TrialEcrfFieldEntry() {

					@Override
					protected void entry() {
						String fieldId = getFieldId(vector);
						//sendKeys(fieldId,Keys.chord(Keys.CONTROL, "a"));
						//sendKeys(fieldId,Keys.DELETE);
						sendKeys(fieldId, vector.getInputValue());
						sendKeys(fieldId, Keys.ESCAPE); //close the dateselector popup as it can hide a button to click next
						saveSeriesSection(fieldId, vector.hasIndex());
					}
				}.enter();
				break;
			//case SKETCH:
			//break;
			case FILE:
				// the input value is the name of a test resource file to upload:
				final String filePath = getResourceFilePath(vector.getInputValue());
				new TrialEcrfFieldEntry() {

					@Override
					protected void entry() {
						String fieldId = getFieldId(vector);
						// the label is for the download link of the field, its upload control is next to it:
						uploadFile(fieldId.replace("filedownload", "fileupload"), filePath);
						// wait until the link shows the uploaded file:
						new WebDriverWait(getChromeDriver(), WEB_DRIVER_WAIT)
								.until(ExpectedConditions.textToBePresentInElementLocated(By.id(fieldId), new File(filePath).getName()));
						saveSeriesSection(fieldId, vector.hasIndex());
					}
				}.enter();
				break;
			case SELECT_MANY_H:
			case SELECT_MANY_V:
				new TrialEcrfFieldEntry() {

					@Override
					protected void entry() {
						String fieldId = getFieldId(vector);
						String[] values = vector.getInputValue().split("\n");
						for (int i = 0; i < values.length; i++) {
							clickSelectMany(fieldId, values[i]);
						}
						saveSeriesSection(fieldId, vector.hasIndex());
					}
				}.enter();
				break;
			case SELECT_ONE_RADIO_H:
			case SELECT_ONE_RADIO_V:
				new TrialEcrfFieldEntry() {

					@Override
					protected void entry() {
						String fieldId = getFieldId(vector);
						clickSelectOneRadio(fieldId, vector.getInputValue());
						saveSeriesSection(fieldId, vector.hasIndex());
					}
				}.enter();
				break;
			case SELECT_ONE_DROPDOWN:
				new TrialEcrfFieldEntry() {

					@Override
					protected void entry() {
						String fieldId = getFieldId(vector);
						clickSelectOneMenu(fieldId, vector.getInputValue());
						saveSeriesSection(fieldId, vector.hasIndex());
					}
				}.enter();
				break;
			default:
				throw new IllegalArgumentException(vector.getEcrfField().getField().getFieldType().getType().name() + " input field type not supported");
		}
	}

	private UserOutVO createUser(String name, String password, long departmentId, String departmentPassword) throws Exception {
		UserInVO newUser = new UserInVO();
		// the tests look for the english labels and messages:
		newUser.setLocale(CommonUtil.localeToString(Locale.ENGLISH));
		newUser.setTimeZone(CommonUtil.timeZoneToString(TimeZone.getDefault()));
		newUser.setDateFormat(null);
		newUser.setDecimalSeparator(null);
		newUser.setLocked(false);
		newUser.setLockedUntrusted(false);
		newUser.setShowTooltips(false);
		newUser.setDecrypt(true);
		newUser.setDecryptUntrusted(false);
		newUser.setEnableInventoryModule(true);
		newUser.setVisibleInventoryTabList(null);
		newUser.setEnableStaffModule(true);
		newUser.setVisibleStaffTabList(null);
		newUser.setEnableCourseModule(true);
		newUser.setVisibleCourseTabList(null);
		newUser.setEnableTrialModule(true);
		newUser.setVisibleTrialTabList("probandlistentries,trialjobs,trialecrfstatusentries"); //,trialfiles");
		newUser.setEnableInputFieldModule(true);
		newUser.setVisibleInputFieldTabList(null);
		newUser.setEnableProbandModule(true);
		newUser.setVisibleProbandTabList(null);
		newUser.setEnableMassMailModule(true);
		newUser.setVisibleMassMailTabList(null);
		newUser.setEnableUserModule(true);
		newUser.setVisibleUserTabList(null);
		newUser.setAuthMethod(AuthenticationType.LOCAL);
		newUser.setParentId(null);
		PasswordInVO newPassword = new PasswordInVO();
		ServiceUtil.applyLogonLimitations(newPassword);
		newUser.setDepartmentId(departmentId);
		newUser.setName(name);
		newPassword.setPassword(password);
		newPassword.setEnable2fa(false);
		return getTestDataProvider().createUser(newUser, newPassword, departmentPassword, new ArrayList<PermissionProfile>() {

			{
				add(PermissionProfile.INVENTORY_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.STAFF_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.COURSE_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.TRIAL_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.PROBAND_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.USER_ALL_DEPARTMENTS);
				add(PermissionProfile.INPUT_FIELD_MASTER);
				add(PermissionProfile.MASS_MAIL_DETAIL_ALL_DEPARTMENTS);
				add(PermissionProfile.INVENTORY_MASTER_SEARCH);
				add(PermissionProfile.STAFF_MASTER_SEARCH);
				add(PermissionProfile.COURSE_MASTER_SEARCH);
				add(PermissionProfile.TRIAL_MASTER_SEARCH);
				add(PermissionProfile.PROBAND_MASTER_SEARCH);
				add(PermissionProfile.USER_MASTER_SEARCH);
				add(PermissionProfile.INPUT_FIELD_MASTER_SEARCH);
				add(PermissionProfile.MASS_MAIL_MASTER_SEARCH);
			}
		});
	}

	private TrialOutVO createTrial(String name, long departmentId) throws Exception {
		TrialInVO newTrial = new TrialInVO();
		newTrial.setDepartmentId(departmentId);
		newTrial.setName(name);
		newTrial.setTitle(newTrial.getName());
		newTrial.setDescription(null);
		newTrial.setSignupProbandList(false);
		newTrial.setSignupInquiries(false);
		newTrial.setSignupRandomize(false);
		newTrial.setSignupDescription(null);
		newTrial.setExclusiveProbands(false);
		newTrial.setEcrfValueInputEnabled(true);
		newTrial.setInquiryValueInputEnabled(true);
		newTrial.setRandomizationLocked(false);
		newTrial.setProbandAliasFormat("subject-{9,number,000}-" + getTestId());
		newTrial.setDutySelfAllocationLocked(false);
		return getTestDataProvider().createTrial(newTrial, "migration_started", "na", "na", "na");
	}

	@Override
	public void println(String line) {
		info("    " + line);
	}
}
