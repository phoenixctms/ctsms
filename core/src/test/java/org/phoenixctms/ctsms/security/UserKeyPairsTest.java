// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.lang.reflect.Proxy;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.KeyPair;
import org.phoenixctms.ctsms.domain.KeyPairDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.SignatureDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.vo.UserInheritedVO;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The key pairs of a user through password changes, a new department password and the move to another department.
 */
public class UserKeyPairsTest {

	private static final String USER_PASSWORD = CryptoUtil_keyDerivationTest.USER_PASSWORD;
	private static final String DEPARTMENT_PASSWORD = CryptoUtil_keyDerivationTest.DEPARTMENT_PASSWORD;
	private static final Timestamp NOW = Timestamp.valueOf("2026-12-23 10:11:12.345");
	private Department department;
	private DepartmentPasswordKey key;
	private User user;
	private ArrayList<KeyPair> keyPairs;
	private KeyPairDao keyPairDao;
	private SignatureDao signatureDao;

	@BeforeMethod
	public void create() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(60000l, 100);
		keyPairs = new ArrayList<KeyPair>();
		keyPairDao = (KeyPairDao) Proxy.newProxyInstance(KeyPairDao.class.getClassLoader(), new Class[] { KeyPairDao.class }, (proxy, method, args) -> {
			switch (method.getName()) {
				case "refresh":
				case "update":
					return null;
				case "create":
					KeyPair created = (KeyPair) args[0];
					created.setId(5000l + keyPairs.size());
					keyPairs.add(created);
					return created;
				case "remove":
					keyPairs.remove(args[0]);
					return null;
				case "search":
					return new LinkedHashSet<KeyPair>(keyPairs);
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
		signatureDao = (SignatureDao) Proxy.newProxyInstance(SignatureDao.class.getClassLoader(), new Class[] { SignatureDao.class }, (proxy, method, args) -> 0l);
		department = CryptoUtil_keyDerivationTest.currentDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		key = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		user = CryptoUtil_keyDerivationTest.user(department);
	}

	@AfterMethod
	public void restore() {
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(null, null);
	}

	private Password password(String plainPassword) throws Exception {
		return CryptoUtil_keyDerivationTest.currentPassword(user, plainPassword, DEPARTMENT_PASSWORD, null);
	}

	private static SigningKey signingKey(Password password, String plainPassword) throws Exception {
		return CryptoUtil.verifyPassword(password, plainPassword).getSigningKey(password, plainPassword);
	}

	private byte[] privateKey(Password password, String plainPassword) throws Exception {
		PasswordKeys keys = CryptoUtil.verifyPassword(password, plainPassword);
		return keys.getPrivateKey(password, plainPassword, user.getDepartment(), user.getKeyPair()).getEncoded();
	}

	private boolean check(SigningKey signingKey) throws Exception {
		return UserKeyPairs.check(user, signingKey, keyPairDao, signatureDao).isEmpty();
	}

	@Test
	public void testFirstPasswordMakesTheKeyPair() throws Exception {
		Assert.assertNull(user.getKeyPair());
		Password password = password(USER_PASSWORD);
		SigningKey signingKey = signingKey(password, USER_PASSWORD);
		Assert.assertTrue(UserKeyPairs.renew(user, signingKey, NOW, keyPairDao).isEmpty());
		Assert.assertEquals(keyPairs.size(), 1);
		Assert.assertSame(user.getKeyPair(), keyPairs.get(0));
		Assert.assertEquals(user.getKeyPair().getCryptoVersion(), CryptoUtil.KEY_PAIR_CRYPTO_VERSION);
		Assert.assertEquals(user.getKeyPair().getCreatedTimestamp(), NOW);
		Assert.assertTrue(check(signingKey));
		Assert.assertTrue(UserKeyPairs.isConsistent(user, signingKey, keyPairDao));
		user.getKeyPair().setCryptoVersion(CryptoUtil.CRYPTO_VERSION);
		Assert.assertFalse(check(signingKey));
		user.getKeyPair().setCryptoVersion(CryptoUtil.KEY_PAIR_CRYPTO_VERSION);
		Assert.assertNotNull(privateKey(password, USER_PASSWORD));
		// neither the password of the site nor another password opens the private key
		Assert.assertThrows(Exception.class, () -> CryptoUtil.decryptPrivateKey(user.getKeyPair(), key));
		Assert.assertThrows(Exception.class, () -> CryptoUtil.decryptPrivateKey(user.getKeyPair(), signingKey(password("another"), "another")));
	}

	@Test
	public void testOwnPasswordChange() throws Exception {
		Password password = password(USER_PASSWORD);
		UserKeyPairs.renew(user, signingKey(password, USER_PASSWORD), NOW, keyPairDao);
		UserKeyPairs.renew(user, signingKey(password, USER_PASSWORD), NOW, keyPairDao);
		KeyPair keyPair = user.getKeyPair();
		KeyPair earlier = keyPairs.get(0);
		byte[] privateKey = privateKey(password, USER_PASSWORD);
		Password newPassword = password("a new password");
		SigningKey newSigningKey = signingKey(newPassword, "a new password");
		UserKeyPairs.changePassword(user, password, CryptoUtil.verifyPassword(password, USER_PASSWORD), newSigningKey, key, NOW, keyPairDao);
		Assert.assertSame(user.getKeyPair(), keyPair);
		Assert.assertEquals(keyPairs.size(), 2);
		Assert.assertEquals(privateKey(newPassword, "a new password"), privateKey);
		Assert.assertThrows(Exception.class, () -> CryptoUtil.decryptPrivateKey(keyPair, signingKey(password, USER_PASSWORD)));
		Assert.assertTrue(check(newSigningKey));
		Assert.assertFalse(check(signingKey(password, USER_PASSWORD)));
		// a wrong seal is not made right by a password change
		earlier.setPublicKey(CryptoUtil.createKeyPair().getPublic().getEncoded());
		Password nextPassword = password("the next password");
		UserKeyPairs.changePassword(user, newPassword, CryptoUtil.verifyPassword(newPassword, "a new password"), signingKey(nextPassword, "the next password"), key, NOW, keyPairDao);
		List<String> problems = UserKeyPairs.check(user, signingKey(nextPassword, "the next password"), keyPairDao, signatureDao);
		Assert.assertEquals(problems.size(), 1);
		Assert.assertTrue(problems.get(0).contains("key pair id " + earlier.getId() + ","), problems.get(0));
		Assert.assertEquals(privateKey(nextPassword, "the next password"), privateKey);
	}

	@Test
	public void testPasswordChangeOfALegacyPassword() throws Exception {
		java.security.KeyPair keys = CryptoUtil.createKeyPair();
		KeyPair keyPair = CryptoUtil_keyDerivationTest.legacyKeyPair(user, keys, DEPARTMENT_PASSWORD);
		keyPair.setAlgorithm(CryptoUtil.KEY_PAIR_ALGORITHM);
		keyPairs.add(keyPair);
		Password password = CryptoUtil_keyDerivationTest.derivedKeyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		Password newPassword = password("a new password");
		SigningKey signingKey = signingKey(newPassword, "a new password");
		UserKeyPairs.changePassword(user, password, CryptoUtil.verifyPassword(password, USER_PASSWORD), signingKey, key, NOW, keyPairDao);
		Assert.assertSame(user.getKeyPair(), keyPair);
		Assert.assertEquals(privateKey(newPassword, "a new password"), keys.getPrivate().getEncoded());
		Assert.assertTrue(check(signingKey));
	}

	@Test
	public void testPasswordSetByAnAdmin() throws Exception {
		Password password = password(USER_PASSWORD);
		UserKeyPairs.renew(user, signingKey(password, USER_PASSWORD), NOW, keyPairDao);
		KeyPair keyPair = user.getKeyPair();
		byte[] publicKey = keyPair.getPublicKey();
		Password newPassword = password("set by an admin");
		SigningKey signingKey = signingKey(newPassword, "set by an admin");
		List<KeyPair> earlier = UserKeyPairs.renew(user, signingKey, NOW, keyPairDao);
		Assert.assertEquals(earlier, List.of(keyPair));
		Assert.assertNotSame(user.getKeyPair(), keyPair);
		// the signatures made with it stay valid, nobody can make another one
		Assert.assertSame(keyPair.getPublicKey(), publicKey);
		Assert.assertNull(keyPair.getEncryptedPrivateKey());
		Assert.assertTrue(check(signingKey));
		Assert.assertNotNull(privateKey(newPassword, "set by an admin"));
		String text = UserKeyPairs.toString(earlier);
		Assert.assertTrue(text.startsWith("key pair id " + keyPair.getId() + ", RSA_3072, created 2026-12-23T10:11:12.345, SHA-256 of the public key "), text);
	}

	@Test
	public void testSiteChange() throws Exception {
		PasswordDao passwordDao = (PasswordDao) Proxy.newProxyInstance(PasswordDao.class.getClassLoader(), new Class[] { PasswordDao.class }, (proxy, method, args) -> null);
		Department newDepartment = CryptoUtil_keyDerivationTest.currentDepartment("another site", CryptoUtil.createRandomKey().getEncoded());
		DepartmentPasswordKey newKey = CryptoUtil.getDepartmentPasswordKey(newDepartment, "another site");
		// before the user logs in: the private key is stored again for the site
		java.security.KeyPair keys = CryptoUtil.createKeyPair();
		KeyPair keyPair = CryptoUtil_keyDerivationTest.legacyKeyPair(user, keys, DEPARTMENT_PASSWORD);
		keyPair.setAlgorithm(CryptoUtil.KEY_PAIR_ALGORITHM);
		keyPairs.add(keyPair);
		Password password = CryptoUtil_keyDerivationTest.legacyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, CryptoUtil_keyDerivationTest.OTP_SECRET);
		user.addPasswords(password);
		ServiceUtil.updateUserDepartmentPassword(user, newKey, key, keyPairDao, passwordDao);
		user.setDepartment(newDepartment);
		Assert.assertTrue(CryptoUtil.isLegacy(keyPair));
		Assert.assertTrue(CryptoUtil.isLegacy(password));
		Assert.assertEquals(CryptoUtil.decryptPrivateKey(keyPair, newKey), keys.getPrivate().getEncoded());
		// the login
		SigningKey signingKey = CryptoUtil.upgradePassword(password, USER_PASSWORD, CryptoUtil.verifyPassword(password, USER_PASSWORD), newKey).getSigningKey(password,
				USER_PASSWORD);
		UserKeyPairs.convert(user, newKey, signingKey, NOW, keyPairDao);
		Assert.assertTrue(check(signingKey));
		// after it: untouched
		byte[] encryptedPrivateKey = keyPair.getEncryptedPrivateKey();
		ServiceUtil.updateUserDepartmentPassword(user, key, newKey, keyPairDao, passwordDao);
		user.setDepartment(department);
		Assert.assertSame(keyPair.getEncryptedPrivateKey(), encryptedPrivateKey);
		DerivedKeyCache.clear();
		Assert.assertEquals(privateKey(password, USER_PASSWORD), keys.getPrivate().getEncoded());
		Assert.assertTrue(check(signingKey(password, USER_PASSWORD)));
		Assert.assertEquals(CryptoUtil.decryptOtpSecret(password, USER_PASSWORD), CryptoUtil_keyDerivationTest.OTP_SECRET);
	}

	@Test
	public void testJwtLoginCannotSign() throws Exception {
		Password password = password(USER_PASSWORD);
		UserKeyPairs.renew(user, signingKey(password, USER_PASSWORD), NOW, keyPairDao);
		// what a JWT carries
		PasswordKeys jwtKeys = new PasswordKeys(password, null, CryptoUtil.decryptStoredKey(password, key), null);
		Assert.assertEquals(jwtKeys.getDepartmentPasswordKey(password, null, department).getPlainPassword(), DEPARTMENT_PASSWORD);
		Assert.assertNull(jwtKeys.getSigningKey(password, null));
		Assert.assertThrows(IllegalStateException.class, () -> jwtKeys.getPrivateKey(password, null, department, user.getKeyPair()));
		UserContext userContext = CoreUtil.getUserContext();
		userContext.setUser(user, new UserInheritedVO());
		userContext.setLastPassword(password);
		userContext.setJwtLogin(true);
		userContext.setPasswordKeys(jwtKeys);
		try {
			userContext.getPrivateKey();
			Assert.fail("a login with a JWT opens the private key");
		} catch (ServiceException e) {
			Assert.assertEquals(e.getErrorCode(), ServiceExceptionCodes.SIGNATURE_PASSWORD_LOGIN_REQUIRED);
		}
	}

	@Test
	public void testRemove() throws Exception {
		SigningKey signingKey = signingKey(password(USER_PASSWORD), USER_PASSWORD);
		UserKeyPairs.renew(user, signingKey, NOW, keyPairDao);
		UserKeyPairs.renew(user, signingKey, NOW, keyPairDao);
		UserKeyPairs.remove(user, keyPairDao);
		Assert.assertNull(user.getKeyPair());
		Assert.assertTrue(keyPairs.isEmpty());
	}
}
