// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;


import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.KeyPair;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.KeyPairDao;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.SignatureDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.KeyPairAlgorithm;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.PasswordOutVO;
import org.phoenixctms.ctsms.vo.UserInheritedVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;


/**
 * The password check of every service call: a legacy password is stored in the current crypto version when it was
 * checked, and a wrong password counts also when the call is no logon.
 */
public class Authenticator_cryptoVersionTest {

	private static final String USER_PASSWORD = CryptoUtil_keyDerivationTest.USER_PASSWORD;
	private static final String DEPARTMENT_PASSWORD = CryptoUtil_keyDerivationTest.DEPARTMENT_PASSWORD;
	private static final String METHOD = "org.phoenixctms.ctsms.service.shared.SelectionSetService.getAllDepartments";
	private Authenticator authenticator;
	private User user;
	private Password lastPassword;
	private ArrayList<Password> updated;
	private Password storedMeanwhile;
	private ArrayList<KeyPair> keyPairs;
	private long foreignSignatures;
	private ArrayList<Object[]> journal;

	@BeforeMethod
	public void create() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(60000l, 100);
		updated = new ArrayList<Password>();
		keyPairs = new ArrayList<KeyPair>();
		foreignSignatures = 0l;
		journal = new ArrayList<Object[]>();
		authenticator = new Authenticator();
		authenticator.setUserDao((UserDao) Proxy.newProxyInstance(UserDao.class.getClassLoader(), new Class[] { UserDao.class }, (proxy, method, args) -> {
			switch (method.getName()) {
				case "searchUniqueName":
				case "load":
					return user;
				case "refresh":
				case "lock":
					return null;
				case "toUserInheritedVO":
					UserInheritedVO inheritedUser = new UserInheritedVO();
					inheritedUser.setLocked(false);
					inheritedUser.setLockedUntrusted(false);
					return inheritedUser;
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		}));
		PasswordDao passwordDao = (PasswordDao) Proxy.newProxyInstance(PasswordDao.class.getClassLoader(), new Class[] { PasswordDao.class }, (proxy, method, args) -> {
			switch (method.getName()) {
				case "findLastPassword":
					return lastPassword;
				case "refresh":
					if (storedMeanwhile != null) {
						// what the database holds by now
						Password stored = storedMeanwhile;
						storedMeanwhile = null;
						lastPassword.setCryptoVersion(stored.getCryptoVersion());
						lastPassword.setPasswordHash(stored.getPasswordHash());
						lastPassword.setPasswordHashSalt(stored.getPasswordHashSalt());
						lastPassword.setEncryptedDepartmentPassword(stored.getEncryptedDepartmentPassword());
						lastPassword.setDepartmentPasswordIv(stored.getDepartmentPasswordIv());
						lastPassword.setDepartmentPasswordSalt(stored.getDepartmentPasswordSalt());
						lastPassword.setEncryptedPassword(stored.getEncryptedPassword());
						lastPassword.setPasswordIv(stored.getPasswordIv());
						lastPassword.setPasswordSalt(stored.getPasswordSalt());
						lastPassword.setEncryptedOtpSecret(stored.getEncryptedOtpSecret());
						lastPassword.setOtpSecretIv(stored.getOtpSecretIv());
						lastPassword.setOtpSecretSalt(stored.getOtpSecretSalt());
					}
					return null;
				case "update":
					updated.add((Password) args[0]);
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
		authenticator.setPasswordDao(passwordDao);
		AuthTokenManager authTokenManager = new AuthTokenManager();
		authTokenManager.setPasswordDao(passwordDao);
		authenticator.setAuthTokenManager(authTokenManager);
		authenticator.setDepartmentDao((DepartmentDao) Proxy.newProxyInstance(DepartmentDao.class.getClassLoader(), new Class[] { DepartmentDao.class }, (proxy, method, args) -> {
			if ("refresh".equals(method.getName())) {
				return null;
			}
			throw new UnsupportedOperationException(method.getName());
		}));
		authenticator.setKeyPairDao((KeyPairDao) Proxy.newProxyInstance(KeyPairDao.class.getClassLoader(), new Class[] { KeyPairDao.class }, (proxy, method, args) -> {
			switch (method.getName()) {
				case "refresh":
				case "update":
					return null;
				case "create":
					KeyPair created = (KeyPair) args[0];
					created.setId(5000l + keyPairs.size());
					keyPairs.add(created);
					return created;
				case "search":
					ArrayList<KeyPair> owned = new ArrayList<KeyPair>(keyPairs);
					owned.removeIf(keyPair -> !user.equals(keyPair.getOwner()));
					return new LinkedHashSet<KeyPair>(owned);
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		}));
		authenticator.setSignatureDao((SignatureDao) Proxy.newProxyInstance(SignatureDao.class.getClassLoader(), new Class[] { SignatureDao.class }, (proxy, method, args) -> {
			if ("getForeignKeyPairCount".equals(method.getName())) {
				return foreignSignatures;
			}
			throw new UnsupportedOperationException(method.getName());
		}));
		authenticator.setJournalEntryDao(
				(JournalEntryDao) Proxy.newProxyInstance(JournalEntryDao.class.getClassLoader(), new Class[] { JournalEntryDao.class }, (proxy, method, args) -> {
					if ("addSystemMessage".equals(method.getName())) {
						journal.add(args);
						return null;
					}
					throw new UnsupportedOperationException(method.getName());
				}));
		storedMeanwhile = null;
	}

	@AfterMethod
	public void restore() {
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(null, null);
	}

	private AuthenticationVO auth(String plainPassword) {
		AuthenticationVO auth = new AuthenticationVO();
		auth.setUsername(user.getName());
		auth.setPassword(plainPassword);
		auth.setHost("127.0.0.1");
		return auth;
	}

	private String authenticationError(AuthenticationVO auth, boolean logon) throws Exception {
		CoreUtil.clearUserContext();
		try {
			if (logon) {
				authenticator.logon(auth, METHOD).count(); // countOnly: see LogonConcurrencyTest
			} else {
				authenticator.authenticate(auth, METHOD);
			}
		} catch (AuthenticationException e) {
			return e.getErrorCode();
		}
		return null;
	}

	private java.security.KeyPair createLegacyUser() throws Exception {
		Department department = CryptoUtil_keyDerivationTest.legacyDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		user = CryptoUtil_keyDerivationTest.user(department);
		user.setAuthMethod(AuthenticationType.LOCAL);
		java.security.KeyPair keys = CryptoUtil.createKeyPair();
		keyPairs.add(CryptoUtil_keyDerivationTest.legacyKeyPair(user, keys, DEPARTMENT_PASSWORD));
		lastPassword = CryptoUtil_keyDerivationTest.legacyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, CryptoUtil_keyDerivationTest.OTP_SECRET);
		return keys;
	}

	@Test
	public void testLegacyPasswordIsUpgradedAtItsCheck() throws Exception {
		java.security.KeyPair keys = createLegacyUser();
		KeyPair keyPair = user.getKeyPair();
		keyPair.setAlgorithm(CryptoUtil.KEY_PAIR_ALGORITHM);
		Department department = user.getDepartment();
		byte[] departmentKey = CryptoUtil.decryptDepartmentKey(department, DEPARTMENT_PASSWORD);
		// a wrong password upgrades nothing
		Assert.assertEquals(authenticationError(auth("wrong"), false), AuthenticationExceptionCodes.WRONG_PASSWORD);
		Assert.assertTrue(CryptoUtil.isLegacy(lastPassword));
		Assert.assertTrue(CryptoUtil.isLegacy(department));
		// an ordinary service call with the right one
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), false));
		Assert.assertFalse(CryptoUtil.isLegacy(lastPassword));
		Assert.assertFalse(CryptoUtil.isLegacy(department));
		Assert.assertSame(user.getKeyPair(), keyPair);
		Assert.assertFalse(CryptoUtil.isLegacy(keyPair));
		Assert.assertNotNull(keyPair.getUserSeal());
		Assert.assertTrue(updated.contains(lastPassword));
		UserContext userContext = CoreUtil.getUserContext();
		Assert.assertEquals(userContext.getPlainDepartmentPassword(), DEPARTMENT_PASSWORD);
		Assert.assertEquals(userContext.getDepartmentKey().getEncoded(), departmentKey);
		Assert.assertEquals(userContext.getPrivateKey().getEncoded(), keys.getPrivate().getEncoded());
		Assert.assertTrue(CryptoUtil.isConsistent(lastPassword, userContext.getDepartmentPasswordKey()));
		Assert.assertEquals(CryptoUtil.decryptOtpSecret(lastPassword, USER_PASSWORD), CryptoUtil_keyDerivationTest.OTP_SECRET);
		// the calls after it derive nothing
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), false));
		userContext = CoreUtil.getUserContext();
		Assert.assertEquals(userContext.getDepartmentKey().getEncoded(), departmentKey);
		Assert.assertEquals(userContext.getPrivateKey().getEncoded(), keys.getPrivate().getEncoded());
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
		Assert.assertTrue(authenticator.checkKeyPairs(lastPassword));
		// the department password opens the private key no more
		DepartmentPasswordKey departmentPasswordKey = CoreUtil.getUserContext().getDepartmentPasswordKey();
		Assert.assertThrows(Exception.class, () -> CryptoUtil.decryptPrivateKey(keyPair, departmentPasswordKey));
		// as after a restart: one derivation
		DerivedKeyCache.clear();
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), false));
		Assert.assertEquals(CoreUtil.getUserContext().getDepartmentKey().getEncoded(), departmentKey);
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations + 1l);
	}

	private static void assertUsable(KeyPair keyPair, User user) throws Exception {
		Assert.assertSame(user.getKeyPair(), keyPair);
		Assert.assertEquals(keyPair.getAlgorithm(), CryptoUtil.KEY_PAIR_ALGORITHM);
		Assert.assertSame(keyPair.getOwner(), user);
		Assert.assertNotNull(keyPair.getCreatedTimestamp());
		// usable in the same call
		Assert.assertEquals(((RSAPrivateKey) CoreUtil.getUserContext().getPrivateKey()).getModulus(),
				((RSAPublicKey) CryptoUtil.getPublicKey(keyPair.getPublicKey())).getModulus());
	}

	private void assertReplaced(KeyPair oldKeyPair, byte[] publicKey) {
		// it verifies the signatures made with it
		Assert.assertNotSame(user.getKeyPair(), oldKeyPair);
		Assert.assertEquals(oldKeyPair.getPublicKey(), publicKey);
		Assert.assertNull(oldKeyPair.getEncryptedPrivateKey());
		Assert.assertSame(oldKeyPair.getOwner(), user);
	}

	@Test
	public void testOutdatedKeyPairIsReplaced() throws Exception {
		java.security.KeyPair keys = createLegacyUser();
		KeyPair oldKeyPair = user.getKeyPair();
		// not by a wrong password
		Assert.assertEquals(authenticationError(auth("wrong"), true), AuthenticationExceptionCodes.WRONG_PASSWORD);
		Assert.assertSame(user.getKeyPair(), oldKeyPair);
		// with the legacy password, in every call
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), false));
		KeyPair keyPair = user.getKeyPair();
		assertReplaced(oldKeyPair, keys.getPublic().getEncoded());
		assertUsable(keyPair, user);
		Assert.assertTrue(authenticator.checkKeyPairs(lastPassword));
		// once
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), true));
		Assert.assertSame(user.getKeyPair(), keyPair);
		// with a password of the current version, at the logon
		keyPair.setAlgorithm(KeyPairAlgorithm.RSA_1024);
		// not if it is not what the user sealed
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), true));
		Assert.assertSame(user.getKeyPair(), keyPair);
		Assert.assertFalse(authenticator.checkKeyPairs(lastPassword));
		keyPair.setAlgorithm(CryptoUtil.KEY_PAIR_ALGORITHM);
		Assert.assertTrue(authenticator.checkKeyPairs(lastPassword));
		// the check cannot finish: not the same as nothing found
		byte[] publicKey = user.getKeyPair().getPublicKey();
		user.getKeyPair().setPublicKey(null);
		Assert.assertFalse(authenticator.checkKeyPairs(lastPassword));
		user.getKeyPair().setPublicKey(publicKey);
		Assert.assertTrue(authenticator.checkKeyPairs(lastPassword));
	}

	@Test
	public void testSwappedKeyPairIsReported() throws Exception {
		createLegacyUser();
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), true));
		Assert.assertTrue(authenticator.checkKeyPairs(lastPassword));
		Assert.assertTrue(journal.isEmpty());
		KeyPair oldKeyPair = keyPairs.get(0);
		KeyPair keyPair = user.getKeyPair();
		Assert.assertNotSame(keyPair, oldKeyPair);
		byte[] publicKey = oldKeyPair.getPublicKey();
		// the public key of an earlier key pair
		oldKeyPair.setPublicKey(CryptoUtil.createKeyPair().getPublic().getEncoded());
		assertReported("key pair id " + oldKeyPair.getId() + ",");
		oldKeyPair.setPublicKey(publicKey);
		// the seal of another one
		byte[] seal = oldKeyPair.getUserSeal();
		oldKeyPair.setUserSeal(keyPair.getUserSeal());
		assertReported("key pair id " + oldKeyPair.getId() + ",");
		oldKeyPair.setUserSeal(null);
		assertReported("key pair id " + oldKeyPair.getId() + ",");
		oldKeyPair.setUserSeal(seal);
		// one added
		KeyPair added = CryptoUtil_keyDerivationTest.legacyKeyPair(user, CryptoUtil.createKeyPair(), DEPARTMENT_PASSWORD);
		added.setUserSeal(seal);
		keyPairs.add(added);
		user.setKeyPair(keyPair);
		assertReported("key pair id " + added.getId() + ",");
		keyPairs.remove(added);
		// that of another user
		User other = CryptoUtil_keyDerivationTest.user(user.getDepartment());
		added.setOwner(other);
		user.setKeyPair(added);
		assertReported("current key pair of another user");
		user.setKeyPair(keyPair);
		// a signature made with the key pair of another user
		foreignSignatures = 2l;
		assertReported("signatures made with a key pair of another user: 2");
		foreignSignatures = 0l;
		Assert.assertTrue(authenticator.checkKeyPairs(lastPassword));
		Assert.assertTrue(journal.isEmpty());
	}

	private void assertReported(String comment) throws Exception {
		CoreUtil.clearUserContext();
		// the login goes on
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), true));
		Assert.assertFalse(authenticator.checkKeyPairs(lastPassword));
		Assert.assertEquals(journal.size(), 1);
		Object[] entry = journal.remove(0);
		Assert.assertSame(entry[0], user);
		Assert.assertEquals(entry[3], SystemMessageCodes.KEY_PAIR_CHECK_FAILED);
		String text = (String) ((Object[]) entry[5])[0];
		Assert.assertTrue(text.contains(comment), text);
	}

	@Test
	public void testLegacyKeyPairOfAConvertedPasswordIsNotTrusted() throws Exception {
		createLegacyUser();
		user.getKeyPair().setAlgorithm(CryptoUtil.KEY_PAIR_ALGORITHM);
		lastPassword = CryptoUtil_keyDerivationTest.currentPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		// somebody put it there: neither converted nor sealed
		assertReported("no valid seal: key pair id " + user.getKeyPair().getId() + ",");
		Assert.assertTrue(CryptoUtil.isLegacy(user.getKeyPair()));
		Assert.assertNull(user.getKeyPair().getUserSeal());
	}

	@Test
	public void testPrivateKeyTheDepartmentPasswordDoesNotOpen() throws Exception {
		java.security.KeyPair keys = createLegacyUser();
		KeyPair oldKeyPair = user.getKeyPair();
		oldKeyPair.setAlgorithm(CryptoUtil.KEY_PAIR_ALGORITHM);
		byte[] encryptedPrivateKey = oldKeyPair.getEncryptedPrivateKey();
		oldKeyPair.setEncryptedPrivateKey(Arrays.copyOf(encryptedPrivateKey, encryptedPrivateKey.length - 16));
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), true));
		assertReplaced(oldKeyPair, keys.getPublic().getEncoded());
		assertUsable(user.getKeyPair(), user);
		Assert.assertTrue(authenticator.checkKeyPairs(lastPassword));
	}

	@Test
	public void testFailedKeyPairIsNotSwallowed() throws Exception {
		createLegacyUser();
		// the password is stored in the current version by then: the transaction has to be rolled back
		authenticator.setKeyPairDao((KeyPairDao) Proxy.newProxyInstance(KeyPairDao.class.getClassLoader(), new Class[] { KeyPairDao.class }, (proxy, method, args) -> {
			throw new IllegalStateException("no database");
		}));
		Assert.assertThrows(IllegalStateException.class, () -> authenticationError(auth(USER_PASSWORD), false));
	}

	@Test
	public void testLegacyPasswordStoredAgainMeanwhileIsNotOverwritten() throws Exception {
		createLegacyUser();
		// the department password change of another transaction stored the row again after this call had read it
		storedMeanwhile = CryptoUtil_keyDerivationTest.derivedKeyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, CryptoUtil_keyDerivationTest.OTP_SECRET);
		byte[] passwordHash = storedMeanwhile.getPasswordHash();
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), false));
		// what was read before is not written back: the row is the one stored meanwhile, the others are left
		Assert.assertEquals(lastPassword.getPasswordHash(), passwordHash);
		Assert.assertFalse(updated.contains(lastPassword));
		Assert.assertTrue(CryptoUtil.isLegacy(user.getDepartment()));
		Assert.assertTrue(CryptoUtil.isLegacy(user.getKeyPair()));
		Assert.assertEquals(CoreUtil.getUserContext().getPlainDepartmentPassword(), DEPARTMENT_PASSWORD);
		// the next call stores them
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), false));
		Assert.assertFalse(CryptoUtil.isLegacy(user.getDepartment()));
		Assert.assertFalse(CryptoUtil.isLegacy(user.getKeyPair()));
	}

	@Test
	public void testWrongPasswordCountsInEveryCall() throws Exception {
		createLegacyUser();
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), true));
		lastPassword.setLimitWrongPasswordAttempts(true);
		lastPassword.setMaxWrongPasswordAttemptsSinceLastSuccessfulLogon(2l);
		updated.clear();
		Assert.assertEquals(authenticationError(auth("wrong 1"), false), AuthenticationExceptionCodes.WRONG_PASSWORD);
		Assert.assertEquals(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 1l);
		// saved by the call itself, there is no logon that does it
		Assert.assertTrue(updated.contains(lastPassword));
		// the right password does not reset the count (only a logon does), and still works
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), false));
		Assert.assertEquals(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 1l);
		Assert.assertEquals(authenticationError(auth("wrong 2"), false), AuthenticationExceptionCodes.WRONG_PASSWORD);
		Assert.assertEquals(authenticationError(auth("wrong 3"), false), AuthenticationExceptionCodes.WRONG_PASSWORD);
		Assert.assertEquals(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 3l);
		// the limit: no more guesses, and nothing is derived for them
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		Assert.assertEquals(authenticationError(auth("wrong 4"), false), AuthenticationExceptionCodes.WRONG_PASSWORD_ATTEMPT_LIMIT_EXCEEDED);
		Assert.assertEquals(authenticationError(auth("wrong 5"), true), AuthenticationExceptionCodes.WRONG_PASSWORD_ATTEMPT_LIMIT_EXCEEDED);
		Assert.assertEquals(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 3l);
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
	}

	@Test
	public void testPreviousPasswordOfAnOpenSessionIsNoGuess() throws Exception {
		createLegacyUser();
		Password previousPassword = lastPassword;
		lastPassword = CryptoUtil_keyDerivationTest.currentPassword(user, "the new password", DEPARTMENT_PASSWORD, null);
		lastPassword.setPreviousPassword(previousPassword);
		lastPassword.setLimitWrongPasswordAttempts(true);
		lastPassword.setMaxWrongPasswordAttemptsSinceLastSuccessfulLogon(2l);
		// the calls of a session that is still open with the password before
		Assert.assertEquals(authenticationError(auth(USER_PASSWORD), false), AuthenticationExceptionCodes.WRONG_PASSWORD);
		// after the first one they are known and need no derivation
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		for (int i = 0; i < 5; i++) {
			Assert.assertEquals(authenticationError(auth(USER_PASSWORD), false), AuthenticationExceptionCodes.WRONG_PASSWORD);
		}
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
		// another wrong password is a guess
		Assert.assertEquals(authenticationError(auth("a guess"), false), AuthenticationExceptionCodes.WRONG_PASSWORD);
		Assert.assertEquals(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 1l);
		lastPassword.setWrongPasswordAttemptsSinceLastSuccessfulLogon(0l);
		updated.clear();
		Assert.assertEquals(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 0l);
		Assert.assertTrue(updated.isEmpty());
		Assert.assertNull(authenticationError(auth("the new password"), true));
		// typed at the logon it counts like any wrong password
		Assert.assertEquals(authenticationError(auth(USER_PASSWORD), true), AuthenticationExceptionCodes.WRONG_PASSWORD);
		Assert.assertEquals(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 1l);
	}
}
