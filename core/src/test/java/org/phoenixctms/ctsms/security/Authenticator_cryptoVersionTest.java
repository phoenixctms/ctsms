// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;

import javax.crypto.SecretKey;

import org.apache.commons.codec.binary.Base64;
import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.KeyPair;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.KeyPairDao;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.UserInheritedVO;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;

/**
 * The password check of every service call: a legacy password is stored in the current crypto version when it was
 * checked, a wrong password counts also when the call is no logon, and JWTs issued before the upgrade are accepted.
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

	@BeforeMethod
	public void create() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(60000l, 100);
		updated = new ArrayList<Password>();
		authenticator = new Authenticator();
		authenticator.setUserDao((UserDao) Proxy.newProxyInstance(UserDao.class.getClassLoader(), new Class[] { UserDao.class }, (proxy, method, args) -> {
			switch (method.getName()) {
				case "searchUniqueName":
				case "load":
					return user;
				case "refresh":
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
		authenticator.setPasswordDao((PasswordDao) Proxy.newProxyInstance(PasswordDao.class.getClassLoader(), new Class[] { PasswordDao.class }, (proxy, method, args) -> {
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
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		}));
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
					return args[0];
				default:
					throw new UnsupportedOperationException(method.getName());
			}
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
			authenticator.authenticate(auth, logon, METHOD);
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
		CryptoUtil_keyDerivationTest.legacyKeyPair(user, keys, DEPARTMENT_PASSWORD);
		lastPassword = CryptoUtil_keyDerivationTest.legacyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, CryptoUtil_keyDerivationTest.OTP_SECRET);
		return keys;
	}

	@Test
	public void testLegacyPasswordIsUpgradedAtItsCheck() throws Exception {
		java.security.KeyPair keys = createLegacyUser();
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
		Assert.assertFalse(CryptoUtil.isLegacy(user.getKeyPair()));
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
		// as after a restart: one derivation
		DerivedKeyCache.clear();
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), false));
		Assert.assertEquals(CoreUtil.getUserContext().getDepartmentKey().getEncoded(), departmentKey);
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations + 1l);
	}

	@Test
	public void testOutdatedKeyPairIsReplacedAtTheLogin() throws Exception {
		java.security.KeyPair keys = createLegacyUser();
		KeyPair oldKeyPair = user.getKeyPair();
		// neither a wrong password nor an ordinary service call
		Assert.assertEquals(authenticationError(auth("wrong"), true), AuthenticationExceptionCodes.WRONG_PASSWORD);
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), false));
		Assert.assertSame(user.getKeyPair(), oldKeyPair);
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), true));
		KeyPair keyPair = user.getKeyPair();
		Assert.assertNotSame(keyPair, oldKeyPair);
		Assert.assertEquals(keyPair.getAlgorithm(), CryptoUtil.KEY_PAIR_ALGORITHM);
		Assert.assertSame(keyPair.getOwner(), user);
		Assert.assertNotNull(keyPair.getCreatedTimestamp());
		// the new key is usable in the same call
		Assert.assertEquals(((RSAPrivateKey) CoreUtil.getUserContext().getPrivateKey()).getModulus(),
				((RSAPublicKey) CryptoUtil.getPublicKey(keyPair.getPublicKey())).getModulus());
		// the old one verifies the signatures made with it
		Assert.assertEquals(oldKeyPair.getPublicKey(), keys.getPublic().getEncoded());
		Assert.assertNull(oldKeyPair.getEncryptedPrivateKey());
		Assert.assertSame(oldKeyPair.getOwner(), user);
		// once
		Assert.assertNull(authenticationError(auth(USER_PASSWORD), true));
		Assert.assertSame(user.getKeyPair(), keyPair);
	}

	@Test
	public void testLegacyPasswordStoredAgainMeanwhileIsNotOverwritten() throws Exception {
		createLegacyUser();
		// the department password change of another transaction stored the row again after this call had read it
		storedMeanwhile = CryptoUtil_keyDerivationTest.currentPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, CryptoUtil_keyDerivationTest.OTP_SECRET);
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

	/**
	 * A JWT as Authenticator.buildJwt made it before the upgrade: no key version in the header, signed with the legacy
	 * key.
	 */
	private String buildLegacyJwt(String plainPassword, java.security.KeyPair keys, SecretKey departmentKey) throws Exception {
		JwtBuilder jwtBuilder = Jwts.builder();
		jwtBuilder.setId(CommonUtil.generateUUID());
		jwtBuilder.setSubject(Long.toString(user.getId()));
		jwtBuilder.claim("username", user.getName());
		jwtBuilder.setIssuedAt(new Date(System.currentTimeMillis()));
		jwtBuilder.setIssuer(Settings.getInstanceName());
		jwtBuilder.setHeaderParam("pwd", Base64.encodeBase64String(CryptoUtil.encrypt(keys.getPrivate(), plainPassword.getBytes(StandardCharsets.UTF_8))));
		jwtBuilder.signWith(CryptoUtil.createJwtKey(departmentKey, CryptoUtil.JWT_KEY_VERSION_LEGACY));
		return jwtBuilder.compact();
	}

	private AuthenticationVO jwtAuth(String jwt) {
		AuthenticationVO auth = new AuthenticationVO();
		auth.setJwt(jwt);
		auth.setHost("127.0.0.1");
		return auth;
	}

	@Test
	public void testJwtsIssuedBeforeAndAfter() throws Exception {
		java.security.KeyPair keys = createLegacyUser();
		SecretKey departmentKey = CryptoUtil.getDepartmentKey(CryptoUtil.decryptDepartmentKey(user.getDepartment(), DEPARTMENT_PASSWORD));
		String legacyJwt = buildLegacyJwt(USER_PASSWORD, keys, departmentKey);
		// a JWT from before, while the password is a legacy one, and after its upgrade by this very call
		Assert.assertNull(authenticationError(jwtAuth(legacyJwt), false));
		Assert.assertFalse(CryptoUtil.isLegacy(lastPassword));
		Assert.assertEquals(CoreUtil.getUserContext().getUser(), user);
		Assert.assertNull(authenticationError(jwtAuth(legacyJwt), false));
		// a JWT issued now
		String jwt = Authenticator.buildJwt(user, USER_PASSWORD, keys.getPrivate(), departmentKey, null, null);
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		Assert.assertNull(authenticationError(jwtAuth(jwt), false));
		Assert.assertNull(authenticationError(jwtAuth(legacyJwt), false));
		// both use the keys kept for the password
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
		// a JWT is signed with one key only: the other version of the key does not verify it
		String[] parts = jwt.split("\\.");
		String[] legacyParts = legacyJwt.split("\\.");
		Assert.assertEquals(authenticationError(jwtAuth(parts[0] + "." + parts[1] + "." + legacyParts[2]), false), AuthenticationExceptionCodes.INVALID_JWT);
		// a JWT with an earlier password of the user
		Assert.assertEquals(authenticationError(jwtAuth(buildLegacyJwt("an earlier password", keys, departmentKey)), false), AuthenticationExceptionCodes.INVALID_JWT);
		Assert.assertEquals(
				authenticationError(jwtAuth(Authenticator.buildJwt(user, "an earlier password", keys.getPrivate(), departmentKey, null, null)), false),
				AuthenticationExceptionCodes.INVALID_JWT);
	}
}
