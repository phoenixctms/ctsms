package org.phoenixctms.ctsms.selenium.proband;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TimeZone;
import java.util.TreeMap;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.phoenixctms.ctsms.selenium.SeleniumTestBase;
import org.phoenixctms.ctsms.service.proband.ProbandService;
import org.phoenixctms.ctsms.service.shared.SelectionSetService;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.service.trial.TrialService;
import org.phoenixctms.ctsms.test.InputFieldValuesEnum;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.DepartmentVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.InquiryInVO;
import org.phoenixctms.ctsms.vo.InquiryOutVO;
import org.phoenixctms.ctsms.vo.InquiryValueOutVO;
import org.phoenixctms.ctsms.vo.PasswordInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.TrialInVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.UserInVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.VisitInVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * ePRO: a subject fills in the inquiry form of a visit in the Signup web app of the bulk processor, opened by the link of
 * the subject's inquiry tab.
 * <p>
 * Signup finds its site by the department of the subject, so the test user and the subject belong to the department of a
 * configured Signup site, not to a department of this test.
 */
@Listeners(EproTest.class)
public class EproTest extends SeleniumTestBase {

	private enum SelectionValues implements InputFieldValuesEnum {

		NONE("none"),
		MILD("mild"),
		SEVERE("severe");

		private final String value;

		private SelectionValues(final String value) {
			this.value = value;
		}

		@Override
		public String toString() {
			return value;
		}
	}

	private final static String INQUIRY_CATEGORY = "01 - ePRO";
	private final static String[] VISIT_TOKENS = { "V1", "V2" };
	private final static String SIGNUP_INQUIRY_PATH = "/inquiry?";
	// as entered, in the date and number format of the Signup site:
	private final static String TEXT_VALUE = "Kopfschmerz & \u00dcbelkeit <b>";
	private final static String INTEGER_VALUE = "42";
	private final static String FLOAT_VALUE = "36.6";
	private final static String DATE_VALUE = "24.12.2026";
	private final static String OTHER_VISIT_INTEGER_VALUE = "7";

	private String signupUrl;
	private DepartmentVO department;
	private String userName;
	private String userPassword;
	private AuthenticationVO auth;
	private TrialOutVO trial;
	private ProbandListEntryOutVO listEntry;
	private VisitOutVO[] visits = new VisitOutVO[VISIT_TOKENS.length];
	private String[] links = new String[VISIT_TOKENS.length];
	private InquiryOutVO textInquiry;
	private InquiryOutVO integerInquiry;
	private InquiryOutVO floatInquiry;
	private InquiryOutVO dateInquiry;
	private InquiryOutVO checkboxInquiry;
	private InquiryOutVO dropdownInquiry;
	private InquiryOutVO radioInquiry;

	@BeforeClass(description = "Look up the department of the Signup site.")
	public void init_00_setup_department() throws Exception {
		signupUrl = System.getProperty("ctsms.test.signupurl");
		if (CommonUtil.isEmptyString(signupUrl)) {
			String reason = "ePRO test skipped: no Signup web app configured (ctsms.test.signupurl, CTSMS_TEST_SIGNUPURL of tools/selenium/run.sh)";
			info(reason);
			throw new SkipException(reason);
		}
		while (signupUrl.endsWith("/")) {
			signupUrl = signupUrl.substring(0, signupUrl.length() - 1);
		}
		department = getTestDataProvider().getDepartment(System.getProperty("ctsms.test.signupdepartment", "my_department"));
	}

	@BeforeClass(description = "Create a test user in the department of the Signup site.")
	public void init_01_setup_user() throws Exception {
		userName = "user-" + getTestId();
		userPassword = userName;
		createUser(userName, userPassword, department.getId(), System.getProperty("ctsms.test.signupdepartmentpassword"));
		setProviderAuth(userName, userPassword);
		auth = createAuth(userName, userPassword);
	}

	@BeforeClass(description = "Create a test trial with two visits, an inquiry form assigned to both, and a subject.")
	public void init_02_setup_trial() throws Throwable {
		trial = createTrial("trial-" + getTestId(), department.getId());
		TrialService trialService = getApplicationContext().getBean("trialService", TrialService.class);
		SelectionSetService selectionSetService = getApplicationContext().getBean("selectionSetService", SelectionSetService.class);
		Long visitTypeId = selectionSetService.getAllVisitTypes(auth).iterator().next().getId();
		for (int i = 0; i < VISIT_TOKENS.length; i++) {
			VisitInVO newVisit = new VisitInVO();
			newVisit.setTrialId(trial.getId());
			newVisit.setToken(VISIT_TOKENS[i]);
			newVisit.setTitle("visit " + VISIT_TOKENS[i] + " " + getTestId());
			newVisit.setTypeId(visitTypeId);
			newVisit.setReimbursement(0.0d);
			visits[i] = trialService.addVisit(auth, newVisit);
		}
		// Signup shows 5 inquiries per page, so these make two pages:
		textInquiry = createInquiry(getTestDataProvider().createSingleLineTextField("text-" + getTestId(), "text " + getTestId()), 1l);
		integerInquiry = createInquiry(getTestDataProvider().createIntegerField("integer-" + getTestId(), "integer " + getTestId()), 2l);
		floatInquiry = createInquiry(getTestDataProvider().createFloatField("float-" + getTestId(), "float " + getTestId()), 3l);
		dateInquiry = createInquiry(getTestDataProvider().createDateField("date-" + getTestId(), "date " + getTestId()), 4l);
		checkboxInquiry = createInquiry(getTestDataProvider().createCheckBoxField("checkbox-" + getTestId(), "checkbox " + getTestId()), 5l);
		dropdownInquiry = createInquiry(
				getTestDataProvider().createSelectOneDropdownField("dropdown-" + getTestId(), "dropdown " + getTestId(), getSelectionSetValues()), 6l);
		radioInquiry = createInquiry(getTestDataProvider().createSelectOneRadioField("radio-" + getTestId(), "radio " + getTestId(), getSelectionSetValues()), 7l);
		// creates the subject, too:
		ProbandListEntryInVO newListEntry = new ProbandListEntryInVO();
		newListEntry.setTrialId(trial.getId());
		newListEntry.setPosition(1l);
		listEntry = trialService.addProbandListEntry(auth, true, false, false, newListEntry);
		info("proband ID " + listEntry.getProband().getId() + " created");
	}

	@Test(description = "Open the inquiry form of the subject in Phoenix CTMS. It will redirect to the login page at first.")
	public void test_01_open_inquiry_form() {
		load(getUrl("/proband/proband.jsf?probandid=" + listEntry.getProband().getId()));
		login(userName, userPassword);
		clickTab("tabView:inquiryvalues");
		clickSelectOneMenu("tabView:inquiryvalue_form:inquiriestrial", trial.getName());
	}

	@Test(description = "Pick up the ePRO link of each visit from the inquiry form.")
	public void test_02_get_epro_links() {
		for (int i = 0; i < visits.length; i++) {
			clickSelectOneMenu("tabView:inquiryvalue_form:inquiriesvisitmenu", visits[i].getTitle());
			String link = getChromeDriver().findElement(By.id("tabView:inquiryvalue_form:inquirysignuplink")).getAttribute("href");
			info("ePRO link of visit " + visits[i].getToken() + ": " + link);
			Assert.assertTrue(link.contains("beacon=" + listEntry.getBeacon()), "ePRO link " + link + " contains the beacon of the subject list entry:");
			Assert.assertTrue(link.endsWith("&visit=" + visits[i].getId()), "ePRO link " + link + " ends with the visit ID " + visits[i].getId() + ":");
			int path = link.indexOf(SIGNUP_INQUIRY_PATH);
			Assert.assertTrue(path >= 0, "ePRO link " + link + " opens the inquiry page of Signup:");
			// the link starts with the web address of Phoenix CTMS, where the test instance does not need to serve Signup:
			links[i] = signupUrl + link.substring(path);
		}
	}

	@Test(description = "Open the ePRO link of the first visit, and enter values on the first page.")
	public void test_03_enter_first_page() {
		openInquiryPage(0);
		sendSignupKeys(getTextId(), TEXT_VALUE);
		sendSignupKeys(getIntegerId(), INTEGER_VALUE);
		sendSignupKeys(getFloatId(), FLOAT_VALUE);
		// TAB closes the calendar, which covers the next fields:
		sendSignupKeys(getDateId(), DATE_VALUE, Keys.TAB);
		clickSignup(By.xpath("//input[@id='" + getCheckboxId() + "']/ancestor::div[contains(@class, 'ui-chkbox')][1]/div[contains(@class, 'ui-chkbox-box')]"));
		Assert.assertTrue(getChromeDriver().findElements(By.id(getDropdownId())).isEmpty(), "the dropdown is not on the first page:");
	}

	@Test(description = "Go to the second page, which saves the first page, and enter values.")
	public void test_04_enter_second_page() throws Throwable {
		clickSignup(By.xpath("//div[@id='inquiries']//span[contains(@class, 'ui-paginator-next')]"));
		waitForSignupPage(getDropdownId());
		assertValues(0, getFirstPageValues());
		clickSignup(By.xpath("//select[@id='" + getDropdownId() + "']/ancestor::div[contains(@class, 'ui-dropdown')][1]/div[contains(@class, 'ui-dropdown-trigger')]"));
		clickSignup(By.xpath("//div[contains(@class, 'ui-dropdown-panel') and not(contains(@style, 'display: none'))]//li[@data-label='" + SelectionValues.MILD + "']"));
		clickSignup(By.xpath("//div[@id='" + radioInquiry.getId() + "_select_one_radio']//label[text()='" + SelectionValues.SEVERE + "']"));
	}

	@Test(description = "Submit the completed form, and check the values saved for the first visit. The second visit has none.")
	public void test_05_submit_first_visit() throws Throwable {
		clickSignup(By.id("save_next_btn"));
		waitForSignupPage("finish_btn");
		assertValues(0, getAllValues());
		assertValues(1, getNoValues());
	}

	@Test(description = "Open the ePRO link of the second visit. The form is empty, and submitting it with missing values has to be confirmed.")
	public void test_06_submit_second_visit_incomplete() throws Throwable {
		openInquiryPage(1);
		Assert.assertEquals(getSignupValue(getTextId()), "", "text of the second visit:");
		Assert.assertEquals(getSignupValue(getIntegerId()), "", "integer of the second visit:");
		sendSignupKeys(getIntegerId(), OTHER_VISIT_INTEGER_VALUE);
		clickSignup(By.id("save_next_btn"));
		WebElement dialog = new WebDriverWait(getChromeDriver(), WEB_DRIVER_WAIT).until(ExpectedConditions.visibilityOfElementLocated(By.id("incomplete_dlg")));
		createScreenshot();
		// yes, then no:
		dialog.findElements(By.xpath(".//button")).get(0).click();
		waitForSignupPage("finish_btn");
		Map<InquiryOutVO, Object> expected = getNoValues();
		expected.put(integerInquiry, Long.valueOf(OTHER_VISIT_INTEGER_VALUE));
		assertValues(1, expected);
		assertValues(0, getAllValues());
	}

	@Test(description = "Open the ePRO link of the first visit again. The saved values are shown.")
	public void test_07_reopen_first_visit() {
		openInquiryPage(0);
		Assert.assertEquals(getSignupValue(getTextId()), TEXT_VALUE, "text:");
		Assert.assertEquals(getSignupValue(getIntegerId()), INTEGER_VALUE, "integer:");
		Assert.assertEquals(Double.valueOf(getSignupValue(getFloatId())), Double.valueOf(FLOAT_VALUE), "float:");
		Assert.assertEquals(getSignupValue(getDateId()), DATE_VALUE, "date:");
		Assert.assertTrue(getChromeDriver().findElement(By.id(getCheckboxId())).isSelected(), "checkbox checked:");
	}

	@Test(description = "Submit the form once more and finish. The ePRO link gets a new beacon.")
	public void test_08_finish() throws Throwable {
		clickSignup(By.id("save_next_btn"));
		waitForSignupPage("finish_btn");
		clickSignup(By.id("finish_btn"));
		waitForSignupPage("sites");
		assertValues(0, getAllValues());
		ProbandListEntryOutVO finished = getApplicationContext().getBean("trialService", TrialService.class).getProbandListEntry(auth, listEntry.getId());
		Assert.assertNotEquals(finished.getBeacon(), listEntry.getBeacon(), "beacon of the subject list entry after finishing:");
	}

	@Test(description = "Open the previous ePRO link. It does not show the inquiry form any more.")
	public void test_09_open_expired_link() {
		load(links[0]);
		String message = new WebDriverWait(getChromeDriver(), WEB_DRIVER_WAIT)
				.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='messages' and (contains(@class, 'ui-messages-warn') or contains(@class, 'ui-messages-error'))]")))
				.getText();
		info(message);
		Assert.assertTrue(message.contains(listEntry.getBeacon()), "message '" + message + "' names the unknown beacon:");
		Assert.assertTrue(getChromeDriver().findElements(By.id("inquiries")).isEmpty(), "no inquiry form shown:");
	}

	@Test(description = "Open the inquiry form of the subject in Phoenix CTMS. It shows the values entered by ePRO.")
	public void test_10_check_inquiry_form() {
		String formId = "tabView:inquiryvalue_form";
		load(getUrl("/proband/proband.jsf?probandid=" + listEntry.getProband().getId()));
		clickTab("tabView:inquiryvalues");
		clickSelectOneMenu(formId + ":inquiriestrial", trial.getName());
		clickSelectOneMenu(formId + ":inquiriesvisitmenu", visits[0].getTitle());
		Assert.assertEquals(getFormValue(formId, textInquiry), TEXT_VALUE, "text of the first visit:");
		Assert.assertEquals(getFormValue(formId, integerInquiry), INTEGER_VALUE, "integer of the first visit:");
		clickSelectOneMenu(formId + ":inquiriesvisitmenu", visits[1].getTitle());
		Assert.assertEquals(getFormValue(formId, textInquiry), "", "text of the second visit:");
		Assert.assertEquals(getFormValue(formId, integerInquiry), OTHER_VISIT_INTEGER_VALUE, "integer of the second visit:");
	}

	private String getFormValue(String formId, InquiryOutVO inquiry) {
		String id = getFieldIdByLabel(formId, inquiry.getField().getTitle());
		return findElementByAltId(id, id + "_input").getAttribute("value");
	}

	private String getTextId() {
		return textInquiry.getId() + "_single_line_text";
	}

	private String getIntegerId() {
		return integerInquiry.getId() + "_spinner";
	}

	private String getFloatId() {
		return floatInquiry.getId() + "_decimal";
	}

	private String getDateId() {
		return dateInquiry.getId() + "_date_picker";
	}

	private String getCheckboxId() {
		return checkboxInquiry.getId() + "_checkbox";
	}

	private String getDropdownId() {
		return dropdownInquiry.getId() + "_select_one_dropdown";
	}

	private void openInquiryPage(int visit) {
		load(links[visit]);
		waitForSignupPage(getTextId());
	}

	/**
	 * Waits until the page shows the element, its requests are done and the wait dialog is closed.
	 */
	private void waitForSignupPage(String id) {
		new WebDriverWait(getChromeDriver(), WEB_DRIVER_WAIT).until(ExpectedConditions.presenceOfElementLocated(By.id(id)));
		waitForAjax();
		new WebDriverWait(getChromeDriver(), WEB_DRIVER_WAIT).until(ExpectedConditions.invisibilityOfElementLocated(By.id("wait_dlg")));
		info("Signup page loaded: " + getChromeDriver().getCurrentUrl());
	}

	private void clickSignup(By by) {
		new WebDriverWait(getChromeDriver(), WEB_DRIVER_WAIT).until(ExpectedConditions.elementToBeClickable(by)).click();
		info("clicked: " + by);
	}

	private void sendSignupKeys(String id, CharSequence... keysToSend) {
		WebElement element = new WebDriverWait(getChromeDriver(), WEB_DRIVER_WAIT).until(ExpectedConditions.elementToBeClickable(By.id(id)));
		element.click();
		element.sendKeys(keysToSend);
		info("'" + keysToSend[0] + "' entered: " + id);
	}

	private String getSignupValue(String id) {
		return getChromeDriver().findElement(By.id(id)).getAttribute("value");
	}

	private Map<InquiryOutVO, Object> getNoValues() {
		LinkedHashMap<InquiryOutVO, Object> result = new LinkedHashMap<InquiryOutVO, Object>();
		result.put(textInquiry, null);
		result.put(integerInquiry, null);
		result.put(floatInquiry, null);
		result.put(dateInquiry, null);
		result.put(checkboxInquiry, false);
		result.put(dropdownInquiry, null);
		result.put(radioInquiry, null);
		return result;
	}

	private Map<InquiryOutVO, Object> getFirstPageValues() {
		Map<InquiryOutVO, Object> result = getNoValues();
		result.put(textInquiry, TEXT_VALUE);
		result.put(integerInquiry, Long.valueOf(INTEGER_VALUE));
		result.put(floatInquiry, Double.valueOf(FLOAT_VALUE));
		result.put(dateInquiry, DATE_VALUE);
		result.put(checkboxInquiry, true);
		return result;
	}

	private Map<InquiryOutVO, Object> getAllValues() {
		Map<InquiryOutVO, Object> result = getFirstPageValues();
		result.put(dropdownInquiry, SelectionValues.MILD.toString());
		result.put(radioInquiry, SelectionValues.SEVERE.toString());
		return result;
	}

	private void assertValues(int visit, Map<InquiryOutVO, Object> expected) throws Throwable {
		// Signup saves in the process of the web app, so drop the stale entities of this process' 2nd level cache:
		getApplicationContext().getBean("toolsService", ToolsService.class).clearHibernateCache();
		ProbandService probandService = getApplicationContext().getBean("probandService", ProbandService.class);
		Iterator<Entry<InquiryOutVO, Object>> it = expected.entrySet().iterator();
		while (it.hasNext()) {
			Entry<InquiryOutVO, Object> entry = it.next();
			InquiryOutVO inquiry = entry.getKey();
			InquiryValueOutVO value = probandService.getInquiryValue(auth, listEntry.getProband().getId(), inquiry.getId(), visits[visit].getId()).getPageValues().iterator().next();
			Assert.assertEquals(getValue(inquiry, value), entry.getValue(), "saved value of " + inquiry.getUniqueName() + ", visit " + visits[visit].getToken() + ":");
		}
		info("saved values of visit " + visits[visit].getToken() + " OK");
	}

	private Object getValue(InquiryOutVO inquiry, InquiryValueOutVO value) {
		switch (inquiry.getField().getFieldType().getType()) {
			case SINGLE_LINE_TEXT:
				return CommonUtil.isEmptyString(value.getTextValue()) ? null : value.getTextValue();
			case INTEGER:
				return value.getLongValue();
			case FLOAT:
				return value.getFloatValue();
			case DATE:
				return value.getDateValue() == null ? null : CommonUtil.formatDate(value.getDateValue(), "dd.MM.yyyy");
			case CHECKBOX:
				return value.getBooleanValue();
			default:
				Collection<InputFieldSelectionSetValueOutVO> selectionValues = value.getSelectionValues();
				return selectionValues.isEmpty() ? null : selectionValues.iterator().next().getName();
		}
	}

	private static TreeMap<InputFieldValuesEnum, Boolean> getSelectionSetValues() {
		TreeMap<InputFieldValuesEnum, Boolean> result = new TreeMap<InputFieldValuesEnum, Boolean>();
		for (SelectionValues value : SelectionValues.values()) {
			result.put(value, false);
		}
		return result;
	}

	private InquiryOutVO createInquiry(InputFieldOutVO field, long position) throws Exception {
		ArrayList<Long> visitIds = new ArrayList<Long>();
		for (int i = 0; i < visits.length; i++) {
			visitIds.add(visits[i].getId());
		}
		InquiryInVO newInquiry = new InquiryInVO();
		newInquiry.setTrialId(trial.getId());
		newInquiry.setFieldId(field.getId());
		newInquiry.setCategory(INQUIRY_CATEGORY);
		newInquiry.setPosition(position);
		newInquiry.setRef(CommonUtil.generateShortUUID());
		newInquiry.setActive(true);
		newInquiry.setActiveSignup(true);
		newInquiry.setOptional(true);
		newInquiry.setDisabled(false);
		newInquiry.setExcelValue(true);
		newInquiry.setExcelDate(false);
		newInquiry.setVisitIds(visitIds);
		InquiryOutVO out = getApplicationContext().getBean("trialService", TrialService.class).addInquiry(auth, newInquiry);
		info("inquiry ID " + out.getId() + " created: " + out.getUniqueName());
		return out;
	}

	private UserOutVO createUser(String name, String password, long departmentId, String departmentPassword) throws Exception {
		UserInVO newUser = new UserInVO();
		// the test looks for the english labels and messages:
		newUser.setLocale(CommonUtil.localeToString(Locale.ENGLISH));
		newUser.setTimeZone(CommonUtil.timeZoneToString(TimeZone.getDefault()));
		newUser.setLocked(false);
		newUser.setLockedUntrusted(false);
		newUser.setShowTooltips(false);
		newUser.setDecrypt(true);
		newUser.setDecryptUntrusted(false);
		newUser.setEnableInventoryModule(true);
		newUser.setEnableStaffModule(true);
		newUser.setEnableCourseModule(true);
		newUser.setEnableTrialModule(true);
		newUser.setEnableInputFieldModule(true);
		newUser.setEnableProbandModule(true);
		newUser.setVisibleProbandTabList("inquiryvalues");
		newUser.setEnableMassMailModule(true);
		newUser.setEnableUserModule(true);
		newUser.setAuthMethod(AuthenticationType.LOCAL);
		newUser.setDepartmentId(departmentId);
		newUser.setName(name);
		PasswordInVO newPassword = new PasswordInVO();
		ServiceUtil.applyLogonLimitations(newPassword);
		newPassword.setPassword(password);
		newPassword.setEnable2fa(false);
		ArrayList<PermissionProfile> profiles = new ArrayList<PermissionProfile>();
		profiles.add(PermissionProfile.TRIAL_MASTER_ALL_DEPARTMENTS);
		profiles.add(PermissionProfile.PROBAND_MASTER_ALL_DEPARTMENTS);
		profiles.add(PermissionProfile.USER_ALL_DEPARTMENTS);
		profiles.add(PermissionProfile.INPUT_FIELD_MASTER);
		profiles.add(PermissionProfile.TRIAL_MASTER_SEARCH);
		profiles.add(PermissionProfile.PROBAND_MASTER_SEARCH);
		profiles.add(PermissionProfile.INPUT_FIELD_MASTER_SEARCH);
		return getTestDataProvider().createUser(newUser, newPassword, departmentPassword, profiles);
	}

	private TrialOutVO createTrial(String name, long departmentId) throws Exception {
		TrialInVO newTrial = new TrialInVO();
		newTrial.setDepartmentId(departmentId);
		newTrial.setName(name);
		newTrial.setTitle(newTrial.getName());
		newTrial.setSignupProbandList(false);
		newTrial.setSignupInquiries(false);
		newTrial.setSignupRandomize(false);
		newTrial.setExclusiveProbands(false);
		newTrial.setEcrfValueInputEnabled(true);
		newTrial.setInquiryValueInputEnabled(true);
		newTrial.setRandomizationLocked(false);
		newTrial.setDutySelfAllocationLocked(false);
		return getTestDataProvider().createTrial(newTrial, "migration_started", "na", "na", "na");
	}
}
