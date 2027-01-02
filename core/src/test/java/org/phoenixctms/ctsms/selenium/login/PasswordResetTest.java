package org.phoenixctms.ctsms.selenium.login;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.phoenixctms.ctsms.selenium.SeleniumTestBase;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * The states of the forgotten password dialog, for a user name that does not exist: it looks the same as for any other.
 * No mail server is needed. Setting a password with the code of the e-mail is not covered.
 */
@Listeners(PasswordResetTest.class)
public class PasswordResetTest extends SeleniumTestBase {

	private final static String FORM = "login_form:";
	private String userName;

	private boolean isPresent(String id) {
		return !getChromeDriver().findElements(By.id(FORM + id)).isEmpty();
	}

	/**
	 * The buttons of the login dialog post the page: goes on when the next page is there.
	 */
	private void submit(String id) {
		WebElement button = getChromeDriver().findElement(By.id(FORM + id));
		clickButton(FORM + id);
		WebDriverWait wait = new WebDriverWait(getChromeDriver(), WEB_DRIVER_WAIT);
		// while the page changes, chromedriver can also say that the node does not belong to the document: stale the next time it is asked
		new WebDriverWait(getChromeDriver(), WEB_DRIVER_WAIT).ignoring(WebDriverException.class).until(ExpectedConditions.stalenessOf(button));
		wait.until(ExpectedConditions.elementToBeClickable(By.id(FORM + "cancel_button")));
	}

	private void assertPresent(String... ids) {
		for (String id : ids) {
			Assert.assertTrue(isPresent(id), id);
		}
	}

	private void assertAbsent(String... ids) {
		for (String id : ids) {
			Assert.assertFalse(isPresent(id), id);
		}
	}

	private void assertError(String text) {
		StringBuilder errors = new StringBuilder();
		List<WebElement> elements = getChromeDriver().findElements(By.cssSelector(".p-messages-error-summary, .p-message-error-detail"));
		for (WebElement element : elements) {
			errors.append(element.getText()).append('\n');
		}
		Assert.assertTrue(errors.toString().contains(text), errors.toString());
	}

	private void enterCode(String code, String password, String confirmation) {
		getChromeDriver().findElement(By.id(FORM + "resetCode")).clear();
		sendKeys(FORM + "resetCode", code);
		sendKeys(FORM + "resetNewPassword", password);
		sendKeys(FORM + "resetPasswordConfirmation", confirmation);
		submit("reset_password_button");
	}

	@BeforeClass(description = "Load the settings, which the test report shows.")
	public void init_00_settings() {
		getApplicationContext();
	}

	@Test(description = "Open the forgotten password dialog and cancel it.")
	public void test_01_cancel() {
		load(getUrl("/login.jsf"));
		assertPresent("username", "password", "login_button", "forgot_password_link");
		submit("forgot_password_link");
		assertPresent("resetUsername", "request_password_reset_button", "cancel_button");
		assertAbsent("username", "password", "login_button", "forgot_password_link", "resetCode", "reset_password_button");
		submit("cancel_button");
		assertPresent("username", "password", "login_button", "forgot_password_link");
		assertAbsent("resetUsername", "request_password_reset_button");
		createScreenshot();
		testOK("forgotten password dialog cancelled");
	}

	@Test(description = "Request a code: the answer does not tell that there is no such user.")
	public void test_02_request() {
		userName = "nobody-" + getTestId();
		submit("forgot_password_link");
		submit("request_password_reset_button");
		assertPresent("resetUsername"); // the user name is required
		assertAbsent("resetCode");
		sendKeys(FORM + "resetUsername", userName);
		submit("request_password_reset_button");
		assertPresent("resetCode", "resetNewPassword", "resetPasswordConfirmation", "reset_password_button", "cancel_button");
		assertAbsent("resetUsername", "password", "request_password_reset_button");
		Assert.assertTrue(getChromeDriver().findElement(By.cssSelector(".ctsms-login-dialog")).getText().contains("If a new password can be set for this user"));
		createScreenshot();
		testOK("code requested");
	}

	@Test(description = "A refused password keeps the code, a wrong code leads back to the request.")
	public void test_03_wrong_code() {
		enterCode("123456", "Password-2026", "Password-2027");
		assertPresent("resetCode");
		enterCode("123456", "a", "a");
		assertPresent("resetCode");
		assertError("password");
		enterCode("123456", "Password-2026", "Password-2026");
		assertPresent("resetUsername", "request_password_reset_button");
		assertAbsent("resetCode", "reset_password_button");
		assertError("the code is wrong, expired or was already used");
		createScreenshot();
		testOK("wrong code refused");
	}
}
