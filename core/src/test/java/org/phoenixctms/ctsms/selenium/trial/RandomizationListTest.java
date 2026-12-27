package org.phoenixctms.ctsms.selenium.trial;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.TreeMap;

import org.apache.poi.ss.usermodel.Sheet;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.phoenixctms.ctsms.enumeration.RandomizationMode;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.fileprocessors.xls.XlsReader;
import org.phoenixctms.ctsms.selenium.SeleniumTestBase;
import org.phoenixctms.ctsms.service.shared.InputFieldService;
import org.phoenixctms.ctsms.service.shared.JobService;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.service.trial.TrialService;
import org.phoenixctms.ctsms.test.InputFieldValuesEnum;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.randomization.Randomization;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.DepartmentVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.JobFileVO;
import org.phoenixctms.ctsms.vo.JobOutVO;
import org.phoenixctms.ctsms.vo.PasswordInVO;
import org.phoenixctms.ctsms.vo.ProbandGroupInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagOutVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.StratificationRandomizationListInVO;
import org.phoenixctms.ctsms.vo.StratificationRandomizationListOutVO;
import org.phoenixctms.ctsms.vo.TrialInVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.UserInVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.testng.Assert;
import org.testng.Assert.ThrowingRunnable;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * Round trip of the randomization list export and import jobs: the exported .xlsx of proband group and selection set
 * value lists, imported again, has to restore the lists. Lists of randomization codes are not exported.
 */
@Listeners(RandomizationListTest.class)
public class RandomizationListTest extends SeleniumTestBase {

	private enum Stratum implements InputFieldValuesEnum {
		MALE, FEMALE
	}

	private enum Arm implements InputFieldValuesEnum {
		ARM_X, ARM_Y
	}

	private final static String EXPORT_JOB = "export randomization list";
	private final static String IMPORT_JOB = "import randomization list";
	private final static String JOB_FORM = "tabView:trialjob_form";
	private final static String GROUP_A = "A";
	// "#" starts a comment in other imports, but has to stay literal in a list:
	private final static String GROUP_B = "B#1";
	// the stratified group lists, by the stratum (selection set value) they belong to:
	private final static LinkedHashMap<String, String> STRATIFIED_GROUP_LISTS = new LinkedHashMap<String, String>() {

		{
			put(Stratum.MALE.name(), "A;B#1;B#1;A;A;B#1");
			put(Stratum.FEMALE.name(), "B#1;A;A;B#1");
		}
	};
	private final static String SELECT_LIST = "ARM_X;ARM_Y;ARM_Y;ARM_X;ARM_X";
	private final static String TEXT_LIST = "code1;code2;code3";
	private String departmentPassword;
	private DepartmentVO department;
	private String userName;
	private String userPassword;
	private AuthenticationVO auth;
	private StaffOutVO identity;
	private TrialOutVO trial;
	private InputFieldOutVO stratificationField;
	private String exportFile;

	@BeforeClass(description = "Create a department for test user and trial.")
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
		identity = getTestDataProvider().createIdentity(user, "Test", userName);
		auth = createAuth(userName, userPassword);
	}

	@BeforeClass(description = "Create a test trial with two randomized proband groups, a stratification proband list attribute and a randomized selection proband list attribute.")
	public void init_02_setup_trial() throws Throwable {
		trial = createTrial("trial-" + getTestId(), department.getId());
		// the randomization lists are for team members with unblinding enabled only:
		getTestDataProvider().createTeamMember(trial, identity);
		createProbandGroup(trial, GROUP_A);
		createProbandGroup(trial, GROUP_B);
		stratificationField = getTestDataProvider().createSelectOneDropdownField("stratum-" + getTestId(), "stratum", new TreeMap<InputFieldValuesEnum, Boolean>() {

			{
				put(Stratum.MALE, false);
				put(Stratum.FEMALE, false);
			}
		});
		// re-read: the provider returns the field without the selection set values added after it:
		stratificationField = getApplicationContext().getBean("inputFieldService", InputFieldService.class).getInputField(auth, stratificationField.getId());
		createProbandListEntryTag(trial, stratificationField, 1l, true, false);
		InputFieldOutVO armField = getTestDataProvider().createSelectOneDropdownField("arm-" + getTestId(), "arm", new TreeMap<InputFieldValuesEnum, Boolean>() {

			{
				put(Arm.ARM_X, false);
				put(Arm.ARM_Y, false);
			}
		});
		createProbandListEntryTag(trial, armField, 2l, false, true);
	}

	@Test(description = "Try to open the trial page of the Phoenix CTMS test instance. It will redirect to the login page at first.")
	public void test_01_open_trial_page() {
		load(getUrl("/trial/trial.jsf?trialid=" + trial.getId()));
	}

	@Test(description = "Log in with the user created for this test.")
	public void test_02_login() {
		login(userName, userPassword);
	}

	@Test(description = "Stratified proband group randomization: execute the trial job for exporting the randomization lists. It has to export the group tokens of each stratum.")
	public void test_03_export_stratified_group_lists() throws Throwable {
		TrialService trialService = getTrialService();
		setRandomization(RandomizationMode.GROUP_STRATIFIED, null);
		Iterator<String> it = STRATIFIED_GROUP_LISTS.keySet().iterator();
		while (it.hasNext()) {
			String stratum = it.next();
			StratificationRandomizationListInVO in = new StratificationRandomizationListInVO();
			in.setTrialId(trial.getId());
			in.setRandomizationList(STRATIFIED_GROUP_LISTS.get(stratum));
			ArrayList<Long> selectionSetValueIds = new ArrayList<Long>();
			selectionSetValueIds.add(getSelectionSetValue(stratificationField, stratum).getId());
			in.setSelectionSetValueIds(selectionSetValueIds);
			trialService.addStratificationRandomizationList(auth, in, null);
		}
		load(getUrl("/trial/trial.jsf?trialid=" + trial.getId()));
		byte[] xls = runExportJob();
		List<String[]> rows = readRows(xls);
		Assert.assertEquals(rows.get(0)[1], stratificationField.getNameL10nKey(), "stratification column header:");
		LinkedHashMap<String, String> exported = new LinkedHashMap<String, String>();
		for (int i = 1; i < rows.size(); i++) {
			String[] row = rows.get(i);
			String list = exported.get(row[1]);
			exported.put(row[1], list == null ? row[0] : list + Randomization.RANDOMIZATION_BLOCK_SPLIT_SEPARATOR + row[0]);
		}
		Assert.assertEquals(exported, STRATIFIED_GROUP_LISTS, "exported stratified group lists:");
		testOK("stratified group lists exported to " + exportFile);
	}

	@Test(description = "While stratification randomization lists exist, the stratification proband list attribute cannot be deleted, lose its flag or get another input field. Other changes are saved.")
	public void test_04_stratification_attribute_kept() throws Throwable {
		TrialService trialService = getTrialService();
		InputFieldOutVO otherField = getTestDataProvider().createSelectOneDropdownField("stratum2-" + getTestId(), "stratum2", new TreeMap<InputFieldValuesEnum, Boolean>() {

			{
				put(Stratum.MALE, false);
				put(Stratum.FEMALE, false);
			}
		});
		assertStratificationAttributeKept(() -> trialService.deleteProbandListEntryTag(auth, getStratificationTag().getId()), "deleted");
		assertStratificationAttributeKept(() -> {
			ProbandListEntryTagInVO in = getStratificationTag();
			in.setStratification(false);
			trialService.updateProbandListEntryTag(auth, in);
		}, "without the flag");
		assertStratificationAttributeKept(() -> {
			ProbandListEntryTagInVO in = getStratificationTag();
			in.setFieldId(otherField.getId());
			trialService.updateProbandListEntryTag(auth, in);
		}, "with another input field");
		assertStratificationAttributeKept(() -> trialService.addUpdateProbandListEntryTags(auth, trial.getId(), new HashSet<ProbandListEntryTagInVO>()), "missing in the import");
		ProbandListEntryTagInVO in = getStratificationTag();
		in.setComment("changed");
		trialService.updateProbandListEntryTag(auth, in);
		Assert.assertEquals(getStratificationTag().getComment(), "changed", "comment of the stratification attribute:");
		// a further stratification attribute is refused while there are lists, one without the flag is not, and it cannot get the flag:
		ServiceException e = Assert.expectThrows(ServiceException.class, () -> createProbandListEntryTag(trial, otherField, 3l, true, false));
		Assert.assertEquals(e.getErrorCode(), ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_STRATIFICATION_ADDED_RANDOMIZATION_LISTS_EXIST, "second stratification attribute added:");
		createProbandListEntryTag(trial, otherField, 3l, false, false);
		ProbandListEntryTagInVO flagged = getTag("tag3", false);
		flagged.setStratification(true);
		e = Assert.expectThrows(ServiceException.class, () -> trialService.updateProbandListEntryTag(auth, flagged));
		Assert.assertEquals(e.getErrorCode(), ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_STRATIFICATION_ADDED_RANDOMIZATION_LISTS_EXIST, "stratification flag set on a second attribute:");
		assertStratificationAttributeKept(() -> trialService.deleteProbandListEntryTag(auth, getStratificationTag().getId()), "deleted, with a second attribute");
		trialService.deleteProbandListEntryTag(auth, getTag("tag3", false).getId());
		Assert.assertEquals(getStratifiedLists(), STRATIFIED_GROUP_LISTS, "stratified group lists after the second attribute was removed:");
		testOK("stratification attribute kept");
	}

	@Test(description = "Delete the stratification randomization lists, then import the exported file. It has to restore them.")
	public void test_05_import_stratified_group_lists() throws Throwable {
		TrialService trialService = getTrialService();
		Iterator<StratificationRandomizationListOutVO> it = trialService.getStratificationRandomizationListList(auth, trial.getId(), null).iterator();
		while (it.hasNext()) {
			trialService.deleteStratificationRandomizationList(auth, it.next().getId());
		}
		Assert.assertEquals(getStratifiedLists(), new LinkedHashMap<String, String>(), "stratified group lists deleted:");
		// without lists the flag of the attribute can be changed:
		ProbandListEntryTagInVO in = getStratificationTag();
		in.setStratification(false);
		in.setVersion(trialService.updateProbandListEntryTag(auth, in).getVersion());
		in.setStratification(true);
		trialService.updateProbandListEntryTag(auth, in);
		runImportJob(exportFile);
		Assert.assertEquals(getStratifiedLists(), STRATIFIED_GROUP_LISTS, "imported stratified group lists:");
		testOK("stratified group lists restored");
	}

	@Test(description = "Proband list attribute randomization with a list of selection set values: export the trial's randomization list, overwrite it, then import the exported file. It has to restore the list and remove the stratification lists.")
	public void test_06_select_list_round_trip() throws Throwable {
		setRandomization(RandomizationMode.TAG_SELECT_LIST, SELECT_LIST);
		load(getUrl("/trial/trial.jsf?trialid=" + trial.getId()));
		List<String[]> rows = readRows(runExportJob());
		StringBuilder exported = new StringBuilder();
		for (int i = 1; i < rows.size(); i++) {
			Assert.assertEquals(rows.get(i).length, 1, "columns of row " + i + ":");
			if (exported.length() > 0) {
				exported.append(Randomization.RANDOMIZATION_BLOCK_SPLIT_SEPARATOR);
			}
			exported.append(rows.get(i)[0]);
		}
		Assert.assertEquals(exported.toString(), SELECT_LIST, "exported selection set value list:");
		setRandomization(RandomizationMode.TAG_SELECT_LIST, Arm.ARM_Y.name());
		runImportJob(exportFile);
		Assert.assertEquals(getTrialList(), SELECT_LIST, "imported selection set value list:");
		Assert.assertEquals(getStratifiedLists(), new LinkedHashMap<String, String>(), "stratified lists removed by the import:");
		testOK("selection set value list restored");
	}

	@Test(description = "Randomization codes: the trial job for exporting the randomization list has to fail, as the code values are blinded.")
	public void test_07_no_code_list_export() throws Throwable {
		TrialOutVO codeTrial = createTrial("trial2-" + getTestId(), department.getId());
		getTestDataProvider().createTeamMember(codeTrial, identity);
		createProbandListEntryTag(codeTrial, getTestDataProvider().createSingleLineTextField("code-" + getTestId(), "code"), 1l, false, true);
		TrialInVO in = new TrialInVO();
		CommonUtil.copyTrialOutToIn(in, getTrialService().getTrial(auth, codeTrial.getId()));
		in.setRandomization(RandomizationMode.TAG_TEXT_LIST);
		in.setRandomizationList(TEXT_LIST);
		getTrialService().updateTrial(auth, in, null, false);
		load(getUrl("/trial/trial.jsf?trialid=" + codeTrial.getId()));
		clickTab("tabView:trialjobs");
		clickJobTypeSelectOneRadio(JOB_FORM, EXPORT_JOB);
		clickButton(JOB_FORM + ":addJob");
		if (waitForAddOperationSuccessful(JOB_FORM)) {
			Assert.assertFalse(waitForJobSuccessful(JOB_FORM, 60l), EXPORT_JOB + " of randomization codes successful:");
			// not successful has to mean failed, not still pending:
			Assert.assertEquals(getLastJob(codeTrial).getStatus().getJobStatus(), JobStatus.FAILED, EXPORT_JOB + " of randomization codes status:");
			testOK(EXPORT_JOB + " of randomization codes refused");
			return;
		}
		testFailed(EXPORT_JOB + " could not be added");
	}

	private byte[] runExportJob() throws Throwable {
		clickTab("tabView:trialjobs");
		clickJobTypeSelectOneRadio(JOB_FORM, EXPORT_JOB);
		clickButton(JOB_FORM + ":addJob");
		if (waitForAddOperationSuccessful(JOB_FORM)) {
			if (waitForJobSuccessful(JOB_FORM, 60l)) {
				JobService jobService = getApplicationContext().getBean("jobService", JobService.class);
				JobOutVO lastJob = getLastJob(trial);
				JobFileVO jobFile = jobService.getJobFile(auth, lastJob.getId());
				Assert.assertTrue(jobFile.getFileName().endsWith(".xlsx"), "exported file name " + jobFile.getFileName() + " ends with .xlsx:");
				File file = new File(getTestDirectory(), lastJob.getId() + "_" + jobFile.getFileName());
				Files.write(file.toPath(), jobFile.getDatas());
				exportFile = file.getCanonicalPath();
				return jobFile.getDatas();
			}
		}
		testFailed(EXPORT_JOB + " failed");
		return null;
	}

	private JobOutVO getLastJob(TrialOutVO trial) throws Exception {
		JobService jobService = getApplicationContext().getBean("jobService", JobService.class);
		JobOutVO lastJob = null;
		Iterator<JobOutVO> it = jobService.getJobs(auth, JobModule.TRIAL_JOB, trial.getId(), null).iterator();
		while (it.hasNext()) {
			JobOutVO trialJob = it.next();
			if (lastJob == null || trialJob.getId() > lastJob.getId()) {
				lastJob = trialJob;
			}
		}
		Assert.assertNotNull(lastJob, "job of trial " + trial.getName() + ":");
		return lastJob;
	}

	private void runImportJob(String file) throws Throwable {
		load(getUrl("/trial/trial.jsf?trialid=" + trial.getId()));
		clickTab("tabView:trialjobs");
		clickJobTypeSelectOneRadio(JOB_FORM, IMPORT_JOB);
		uploadFile(JOB_FORM + ":jobFileUpload", file);
		waitForUploadSuccessful(JOB_FORM);
		clickButton(JOB_FORM + ":addJob");
		if (waitForAddOperationSuccessful(JOB_FORM)) {
			if (waitForJobSuccessful(JOB_FORM, 60l)) {
				// the job changed the lists in another process:
				getApplicationContext().getBean("toolsService", ToolsService.class).clearHibernateCache();
				return;
			}
		}
		testFailed(IMPORT_JOB + " failed");
	}

	private static List<String[]> readRows(byte[] xls) throws Exception {
		ArrayList<String[]> rows = new ArrayList<String[]>();
		try (XlsReader reader = new XlsReader(xls, null)) {
			Sheet sheet = reader.getSheet(0);
			for (int i = 0; i < XlsReader.getRowCount(sheet); i++) {
				rows.add(reader.getRow(sheet, i));
			}
		}
		Assert.assertTrue(rows.size() > 1, "exported rows:");
		return rows;
	}

	/**
	 * The trial's stratification randomization lists by stratum, normalized (items joined by the separator).
	 */
	private LinkedHashMap<String, String> getStratifiedLists() throws Exception {
		TreeMap<String, String> lists = new TreeMap<String, String>();
		Iterator<StratificationRandomizationListOutVO> it = getTrialService().getStratificationRandomizationListList(auth, trial.getId(), null).iterator();
		while (it.hasNext()) {
			StratificationRandomizationListOutVO list = it.next();
			Assert.assertEquals(list.getSelectionSetValues().size(), 1, "stratum selection set values:");
			lists.put(list.getSelectionSetValues().iterator().next().getValue(), normalize(list.getRandomizationList()));
		}
		// compare in the order of the expected map:
		LinkedHashMap<String, String> result = new LinkedHashMap<String, String>();
		Iterator<String> strataIt = STRATIFIED_GROUP_LISTS.keySet().iterator();
		while (strataIt.hasNext()) {
			String stratum = strataIt.next();
			if (lists.containsKey(stratum)) {
				result.put(stratum, lists.remove(stratum));
			}
		}
		result.putAll(lists);
		return result;
	}

	private String getTrialList() throws Exception {
		return normalize(getTrialService().getTrialRandomizationList(auth, trial.getId()).getRandomizationList());
	}

	private static String normalize(String randomizationList) {
		StringBuilder result = new StringBuilder();
		Iterator<String> it = Randomization.splitRandomizationList(randomizationList).iterator();
		while (it.hasNext()) {
			if (result.length() > 0) {
				result.append(Randomization.RANDOMIZATION_BLOCK_SPLIT_SEPARATOR);
			}
			result.append(it.next());
		}
		return result.toString();
	}

	private ProbandListEntryTagInVO getStratificationTag() throws Exception {
		return getStratificationTag("tag1");
	}

	private ProbandListEntryTagInVO getStratificationTag(String ref) throws Exception {
		return getTag(ref, true);
	}

	private ProbandListEntryTagInVO getTag(String ref, Boolean stratification) throws Exception {
		ProbandListEntryTagOutVO tag = null;
		Iterator<ProbandListEntryTagOutVO> it = getTrialService().getProbandListEntryTagList(auth, trial.getId(), null, stratification).iterator();
		while (it.hasNext()) {
			ProbandListEntryTagOutVO stratificationTag = it.next();
			if (ref.equals(stratificationTag.getRef())) {
				tag = stratificationTag;
			}
		}
		Assert.assertNotNull(tag, "attribute " + ref + ":");
		ProbandListEntryTagInVO in = new ProbandListEntryTagInVO();
		in.setId(tag.getId());
		in.setVersion(tag.getVersion());
		in.setTrialId(tag.getTrial().getId());
		in.setFieldId(tag.getField().getId());
		in.setPosition(tag.getPosition());
		in.setRef(tag.getRef());
		in.setComment(tag.getCommentL10nKey());
		in.setOptional(tag.getOptional());
		in.setDisabled(tag.getDisabled());
		in.setExcelValue(tag.getExcelValue());
		in.setExcelDate(tag.getExcelDate());
		in.setEcrfValue(tag.getEcrfValue());
		in.setStratification(tag.getStratification());
		in.setRandomize(tag.getRandomize());
		return in;
	}

	private void assertStratificationAttributeKept(ThrowingRunnable change, String name) throws Exception {
		ProbandListEntryTagInVO before = getStratificationTag();
		ServiceException e = Assert.expectThrows(ServiceException.class, change);
		Assert.assertEquals(e.getErrorCode(), ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_STRATIFICATION_RANDOMIZATION_LISTS_EXIST, "attribute " + name + ":");
		ProbandListEntryTagInVO after = getStratificationTag();
		Assert.assertEquals(after.getId(), before.getId(), "attribute " + name + ", id:");
		Assert.assertEquals(after.getFieldId(), before.getFieldId(), "attribute " + name + ", input field:");
	}

	private void setRandomization(RandomizationMode mode, String randomizationList) throws Exception {
		TrialInVO in = new TrialInVO();
		CommonUtil.copyTrialOutToIn(in, getTrialService().getTrial(auth, trial.getId()));
		in.setRandomization(mode);
		in.setRandomizationList(randomizationList);
		trial = getTrialService().updateTrial(auth, in, null, false);
	}

	private TrialService getTrialService() {
		return getApplicationContext().getBean("trialService", TrialService.class);
	}

	private static InputFieldSelectionSetValueOutVO getSelectionSetValue(InputFieldOutVO field, String value) {
		Iterator<InputFieldSelectionSetValueOutVO> it = field.getSelectionSetValues().iterator();
		while (it.hasNext()) {
			InputFieldSelectionSetValueOutVO selectionSetValue = it.next();
			if (value.equals(selectionSetValue.getValue())) {
				return selectionSetValue;
			}
		}
		throw new IllegalArgumentException("selection set value " + value + " not found");
	}

	private void createProbandGroup(TrialOutVO trial, String token) throws Exception {
		ProbandGroupInVO in = new ProbandGroupInVO();
		in.setTrialId(trial.getId());
		in.setToken(token);
		in.setTitle("group " + token);
		in.setDescription(null);
		in.setRandomize(true);
		getTrialService().addProbandGroup(auth, in);
	}

	private void createProbandListEntryTag(TrialOutVO trial, InputFieldOutVO field, long position, boolean stratification, boolean randomize) throws Exception {
		ProbandListEntryTagInVO in = new ProbandListEntryTagInVO();
		in.setTrialId(trial.getId());
		in.setFieldId(field.getId());
		in.setPosition(position);
		in.setRef("tag" + position);
		in.setOptional(true);
		in.setDisabled(false);
		in.setExcelValue(false);
		in.setExcelDate(false);
		in.setEcrfValue(false);
		in.setStratification(stratification);
		in.setRandomize(randomize);
		getTrialService().addProbandListEntryTag(auth, in);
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
		newUser.setVisibleTrialTabList("trialjobs");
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
}
