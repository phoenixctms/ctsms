// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.Staff;
import org.phoenixctms.ctsms.domain.TeamMemberDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.OTPAuthenticatorType;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.SecretStore;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.vo.PasswordOutVO;
import org.phoenixctms.ctsms.vo.UserInheritedVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The code to reset a forgotten password: who gets one, and when it is accepted. The password change itself needs a
 * database.
 */
public class PasswordResetTest {

	private static final String DEPARTMENT_PASSWORD = CryptoUtil_keyDerivationTest.DEPARTMENT_PASSWORD;
	private static final String NEW_PASSWORD = "Another-Horse-2026";
	private static final String SECRET = "departments/reset_test";
	private Path directory;
	private String previousSecretsPath;
	private User user;
	private Password password;
	private boolean locked;
	private long signCount;
	private int notifyAddresses;
	private boolean mailFails;
	private List<String> codes;
	private List<Object> journal;
	private int commits;
	private PasswordReset passwordReset;

	@SuppressWarnings("unchecked")
	private static <T> T proxy(Class<T> type, InvocationHandler handler) {
		return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class[] { type }, handler);
	}

	@BeforeMethod
	public void create() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(60000l, 100);
		directory = Files.createTempDirectory("ctsms-secrets");
		previousSecretsPath = System.getProperty(SecretStore.SECRETS_PATH_VARIABLE);
		System.setProperty(SecretStore.SECRETS_PATH_VARIABLE, directory.toAbsolutePath().toString());
		SecretStore.setSecret(SECRET, DEPARTMENT_PASSWORD);
		locked = false;
		signCount = 0l;
		notifyAddresses = 1;
		mailFails = false;
		codes = new ArrayList<String>();
		journal = new ArrayList<Object>();
		commits = 0;
		Department department = CryptoUtil_keyDerivationTest.currentDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		department.setNameL10nKey("reset_test");
		user = CryptoUtil_keyDerivationTest.user(department);
		user.setAuthMethod(AuthenticationType.LOCAL);
		Staff identity = Staff.Factory.newInstance();
		identity.setId(5l);
		user.setIdentity(identity);
		password = CryptoUtil_keyDerivationTest.currentPassword(user, CryptoUtil_keyDerivationTest.USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		UserDao userDao = proxy(UserDao.class, (proxy, method, args) -> {
			switch (method.getName()) {
				case "searchUniqueName":
					return user.getName().equals(args[1]) ? user : null;
				case "refresh":
					return null;
				case "toUserInheritedVO":
					UserInheritedVO inheritedUser = new UserInheritedVO();
					inheritedUser.setLocked(locked);
					return inheritedUser;
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
		PasswordDao passwordDao = proxy(PasswordDao.class, (proxy, method, args) -> {
			switch (method.getName()) {
				case "findLastPassword":
					return password;
				case "refresh":
				case "update":
					return null;
				case "commitAndResumeTransaction":
					commits++;
					return null;
				case "toPasswordOutVO":
					PasswordOutVO passwordVO = new PasswordOutVO();
					UserOutVO userVO = new UserOutVO();
					userVO.setName(user.getName());
					passwordVO.setInheritedUser(userVO);
					return passwordVO;
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
		passwordReset = new PasswordReset() {

			@Override
			void sendCodeLater(String username, String token, Timestamp requested) {
				try {
					sendCode(username, token, requested);
				} catch (Exception e) {
					// logged only
				}
			}

			@Override
			int sendEmail(User user, String code) throws Exception {
				if (mailFails) {
					throw new IOException("no mail server");
				}
				if (notifyAddresses > 0) {
					codes.add(code);
				}
				return notifyAddresses;
			}
		};
		passwordReset.setUserDao(userDao);
		passwordReset.setPasswordDao(passwordDao);
		passwordReset.setTeamMemberDao(proxy(TeamMemberDao.class, (proxy, method, args) -> {
			Assert.assertEquals(method.getName(), "getSignCount");
			return signCount;
		}));
		passwordReset.setJournalEntryDao(proxy(JournalEntryDao.class, (proxy, method, args) -> {
			Assert.assertEquals(method.getName(), "addSystemMessage");
			Assert.assertSame(args[0], user);
			Assert.assertSame(args[2], user, "the author");
			journal.add(Arrays.deepToString(new Object[] { args[3], args[4], args[5] }));
			return null;
		}));
	}

	@AfterMethod
	public void restore() throws IOException {
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(null, null);
		if (previousSecretsPath != null) {
			System.setProperty(SecretStore.SECRETS_PATH_VARIABLE, previousSecretsPath);
		} else {
			System.clearProperty(SecretStore.SECRETS_PATH_VARIABLE);
		}
		try (Stream<Path> files = Files.walk(directory)) {
			files.sorted(Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
		}
	}

	private void assertNoCode(String username) throws Exception {
		assertNoCode(username, false);
	}

	/**
	 * @param noted the request counts for the time until the next one
	 */
	private void assertNoCode(String username, boolean noted) throws Exception {
		Assert.assertNotNull(passwordReset.request(username));
		Assert.assertTrue(codes.isEmpty());
		Assert.assertTrue(journal.isEmpty());
		Assert.assertNull(password.getResetCodeToken());
		Assert.assertNull(password.getResetCodeHash());
		Assert.assertEquals(password.getResetCodeTimestamp() != null, noted);
		password.setResetCodeTimestamp(null);
	}

	private String getError(String token, String code, String newPassword) throws Exception {
		try {
			passwordReset.reset(user.getName(), token, code, newPassword);
		} catch (ServiceException e) {
			return e.getErrorCode();
		}
		throw new AssertionError("not refused");
	}

	private static String wrong(String code) {
		return (code.charAt(0) == '0' ? '1' : '0') + code.substring(1);
	}

	@Test
	public void testRequest() throws Exception {
		String token = passwordReset.request(user.getName());
		Assert.assertEquals(codes.size(), 1);
		Assert.assertEquals(password.getResetCodeToken(), token);
		Assert.assertNotNull(password.getResetCodeTimestamp());
		Assert.assertFalse(password.getResetCodeHash().contains(codes.get(0)));
		Assert.assertEquals(journal.size(), 1);
		Assert.assertTrue(journal.get(0).toString().contains("password_reset_requested"), journal.toString());
		Assert.assertFalse(journal.toString().contains(codes.get(0)) || journal.toString().contains(token), journal.toString());
	}

	@Test
	public void testNotEligible() throws Exception {
		assertNoCode("nobody");
		user.setAuthMethod(AuthenticationType.LDAP);
		assertNoCode(user.getName());
		user.setAuthMethod(AuthenticationType.OIDC);
		assertNoCode(user.getName());
		user.setAuthMethod(AuthenticationType.LOCAL);
		user.setDeferredDelete(true);
		assertNoCode(user.getName());
		user.setDeferredDelete(false);
		locked = true;
		assertNoCode(user.getName());
		locked = false;
		Staff identity = user.getIdentity();
		user.setIdentity(null);
		assertNoCode(user.getName());
		user.setIdentity(identity);
		notifyAddresses = 0;
		assertNoCode(user.getName(), true);
		notifyAddresses = 1;
		mailFails = true;
		assertNoCode(user.getName(), true);
		mailFails = false;
		SecretStore.setSecret(SECRET, "another password");
		assertNoCode(user.getName(), true);
		SecretStore.delete(SECRET);
		assertNoCode(user.getName(), true);
		SecretStore.setSecret(SECRET, DEPARTMENT_PASSWORD);
		passwordReset.request(user.getName());
		Assert.assertEquals(codes.size(), 1);
	}

	@Test
	public void testLimitsOfThePasswordHold() throws Exception {
		password.setLimitLogons(true);
		password.setMaxSuccessfulLogons(5l);
		password.setSuccessfulLogons(5l);
		assertNoCode(user.getName());
		password.setSuccessfulLogons(4l);
		String token = passwordReset.request(user.getName());
		Assert.assertEquals(codes.size(), 1);
		// used up meanwhile
		password.setSuccessfulLogons(5l);
		Assert.assertEquals(getError(token, codes.get(0), NEW_PASSWORD), ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
		password.setLimitLogons(false);
		Assert.assertFalse(PasswordReset.isLimitReached(password, System.currentTimeMillis()));
		// wrong attempts are what a forgotten password looks like
		password.setLimitWrongPasswordAttempts(true);
		password.setMaxWrongPasswordAttemptsSinceLastSuccessfulLogon(3l);
		password.setWrongPasswordAttemptsSinceLastSuccessfulLogon(3l);
		Assert.assertFalse(PasswordReset.isLimitReached(password, System.currentTimeMillis()));
		password.setExpires(true);
		password.setValidityPeriod(VariablePeriod.MONTH);
		password.setTimestamp(new Timestamp(System.currentTimeMillis()));
		Assert.assertFalse(PasswordReset.isLimitReached(password, System.currentTimeMillis()));
		Assert.assertTrue(PasswordReset.isLimitReached(password, System.currentTimeMillis() + 40l * 86400000l));
	}

	@Test
	public void testSigneeNeedsSecondFactor() throws Exception {
		signCount = 1l;
		assertNoCode(user.getName());
		password.setEnable2fa(true);
		password.setOtpType(OTPAuthenticatorType.EMAIL);
		assertNoCode(user.getName());
		password.setOtpType(OTPAuthenticatorType.TOTP);
		// not registered yet: the next login would show the secret
		password.setShowOtpRegistrationInfo(true);
		assertNoCode(user.getName());
		password.setShowOtpRegistrationInfo(false);
		password.setEnable2fa(false);
		assertNoCode(user.getName());
		password.setEnable2fa(true);
		// no secret: the new password would get one to register
		password.setEncryptedOtpSecret(null);
		assertNoCode(user.getName());
		password.setEncryptedOtpSecret(new byte[0]);
		assertNoCode(user.getName());
		password.setEncryptedOtpSecret(new byte[] { 1 });
		passwordReset.request(user.getName());
		Assert.assertEquals(codes.size(), 1);
		password.setResetCodeTimestamp(null);
		password.setOtpType(OTPAuthenticatorType.SMS);
		passwordReset.request(user.getName());
		Assert.assertEquals(codes.size(), 2);
	}

	@Test
	public void testRequestInterval() throws Exception {
		String token = passwordReset.request(user.getName());
		Assert.assertNotEquals(passwordReset.request(user.getName()), token);
		Assert.assertEquals(codes.size(), 1);
		// the first code still works
		Assert.assertEquals(password.getResetCodeToken(), token);
		// also after it was used up
		Assert.assertEquals(getError(token, wrong(codes.get(0)), NEW_PASSWORD), ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
		passwordReset.request(user.getName());
		Assert.assertEquals(codes.size(), 1);
		long sent = password.getResetCodeTimestamp().getTime();
		Assert.assertFalse(PasswordReset.isRequestDue(password, sent + PasswordReset.getRequestIntervalSecs() * 1000l - 1l));
		Assert.assertTrue(PasswordReset.isRequestDue(password, sent + PasswordReset.getRequestIntervalSecs() * 1000l));
	}

	@Test
	public void testCodeValid() throws Exception {
		SecretKey key = CryptoUtil.createPasswordResetKey(CryptoUtil.createRandomKey().getEncoded());
		password.setResetCodeHash(PasswordReset.hashCode(key, "token", "123456"));
		password.setResetCodeTimestamp(new Timestamp(1000000l));
		Assert.assertTrue(PasswordReset.isCodeValid(password, key, "token", " 123456 ", 1000000l));
		Assert.assertTrue(PasswordReset.isCodeValid(password, key, "token", "123456", 1000000l + 600000l));
		Assert.assertFalse(PasswordReset.isCodeValid(password, key, "token", "123456", 1000000l + 600001l));
		Assert.assertFalse(PasswordReset.isCodeValid(password, key, "token", "123457", 1000000l));
		Assert.assertFalse(PasswordReset.isCodeValid(password, key, "token2", "123456", 1000000l));
		Assert.assertFalse(PasswordReset.isCodeValid(password, key, "token", "", 1000000l));
		Assert.assertFalse(PasswordReset.isCodeValid(password, key, "token", null, 1000000l));
		Assert.assertFalse(PasswordReset.isCodeValid(password, CryptoUtil.createPasswordResetKey(CryptoUtil.createRandomKey().getEncoded()), "token", "123456", 1000000l));
		password.setResetCodeHash(null);
		Assert.assertFalse(PasswordReset.isCodeValid(password, key, "token", "123456", 1000000l));
	}

	@Test
	public void testOneAttempt() throws Exception {
		String token = passwordReset.request(user.getName());
		Assert.assertEquals(getError(token, wrong(codes.get(0)), NEW_PASSWORD), ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
		Assert.assertEquals(commits, 1);
		Assert.assertNull(password.getResetCodeToken());
		Assert.assertNull(password.getResetCodeHash());
		Assert.assertNotNull(password.getResetCodeTimestamp());
		Assert.assertEquals(getError(token, codes.get(0), NEW_PASSWORD), ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
	}

	@Test
	public void testExpiredCodeRefused() throws Exception {
		String token = passwordReset.request(user.getName());
		password.setResetCodeTimestamp(new Timestamp(System.currentTimeMillis() - 601000l));
		Assert.assertEquals(getError(token, codes.get(0), NEW_PASSWORD), ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
	}

	@Test
	public void testWrongTokenLeavesCode() throws Exception {
		String token = passwordReset.request(user.getName());
		Assert.assertEquals(getError("guessed", codes.get(0), NEW_PASSWORD), ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
		Assert.assertEquals(getError(null, codes.get(0), NEW_PASSWORD), ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
		Assert.assertEquals(commits, 0);
		Assert.assertEquals(password.getResetCodeToken(), token);
		Assert.assertNotNull(password.getResetCodeHash());
	}

	@Test
	public void testNotEligibleAnyMore() throws Exception {
		String token = passwordReset.request(user.getName());
		locked = true;
		Assert.assertEquals(getError(token, codes.get(0), NEW_PASSWORD), ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
		locked = false;
		signCount = 1l;
		Assert.assertEquals(getError(token, codes.get(0), NEW_PASSWORD), ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
	}

	@Test
	public void testWeakPasswordKeepsCode() throws Exception {
		String token = passwordReset.request(user.getName());
		Assert.expectThrows(IllegalArgumentException.class, () -> passwordReset.reset(user.getName(), token, codes.get(0), "a"));
		Assert.assertEquals(password.getResetCodeToken(), token);
		Assert.assertNotNull(password.getResetCodeHash());
		Assert.assertEquals(commits, 0);
	}
}
