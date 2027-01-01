// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.KeyPair;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordUnlock;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.enumeration.KeyPairAlgorithm;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.Settings;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Passwords, department keys, private keys and password unlocks are read in the legacy crypto version (0) and in the
 * current one, written in the current one, and a legacy row is stored again without losing anything. The legacy rows
 * are made here the way CryptoUtil made them before the upgrade; the reference values come from another implementation
 * (Python hashlib).
 */
public class CryptoUtil_keyDerivationTest {

	static final String USER_PASSWORD = "correct horse";
	static final String DEPARTMENT_PASSWORD = "battery staple 2026";
	static final String OTP_SECRET = "JBSWY3DPEHPK3PXP";
	private static final HexFormat HEX = HexFormat.of();
	private static long ids = 1000l;

	// ---- the legacy format, as CryptoUtil wrote it ----
	static SecretKey legacyKey(byte[] salt, String password) throws Exception {
		return new SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(new PBEKeySpec(password.toCharArray(), salt, 1, 128)).getEncoded(),
				"AES");
	}

	/**
	 * @return {salt, iv, cipher text}
	 */
	static byte[][] legacyEncrypt(String password, byte[] plainText) throws Exception {
		byte[] salt = CryptoUtil.createSalt();
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		cipher.init(Cipher.ENCRYPT_MODE, legacyKey(salt, password));
		return new byte[][] { salt, cipher.getIV(), cipher.doFinal(plainText) };
	}

	static Department legacyDepartment(String plainDepartmentPassword, byte[] departmentKey) throws Exception {
		Department department = Department.Factory.newInstance();
		department.setId(ids++);
		department.setNameL10nKey("department_" + department.getId());
		byte[][] key = legacyEncrypt(plainDepartmentPassword, departmentKey);
		department.setKeySalt(key[0]);
		department.setKeyIv(key[1]);
		department.setEncryptedKey(key[2]);
		byte[] salt = CryptoUtil.createSalt();
		department.setDepartmentPasswordSalt(salt);
		department.setDepartmentPasswordHash(legacyKey(salt, plainDepartmentPassword).getEncoded());
		return department;
	}

	static User user(Department department) {
		User user = User.Factory.newInstance();
		user.setId(ids++);
		user.setName("user_" + user.getId());
		user.setDepartment(department);
		return user;
	}

	static KeyPair legacyKeyPair(User user, java.security.KeyPair keys, String plainDepartmentPassword) throws Exception {
		KeyPair keyPair = KeyPair.Factory.newInstance();
		keyPair.setId(ids++);
		keyPair.setPublicKey(keys.getPublic().getEncoded());
		byte[][] privateKey = legacyEncrypt(plainDepartmentPassword, keys.getPrivate().getEncoded());
		keyPair.setPrivateKeySalt(privateKey[0]);
		keyPair.setPrivateKeyIv(privateKey[1]);
		keyPair.setEncryptedPrivateKey(privateKey[2]);
		keyPair.setAlgorithm(KeyPairAlgorithm.RSA_1024);
		keyPair.setOwner(user);
		keyPair.setUser(user);
		user.setKeyPair(keyPair);
		return keyPair;
	}

	static Password legacyPassword(User user, String plainPassword, String plainDepartmentPassword, String otpSecret) throws Exception {
		Password password = Password.Factory.newInstance();
		password.setId(ids++);
		byte[] salt = CryptoUtil.createSalt();
		password.setPasswordHashSalt(salt);
		password.setPasswordHash(legacyKey(salt, plainPassword).getEncoded());
		byte[][] departmentPassword = legacyEncrypt(plainPassword, CoreUtil.serialize(plainDepartmentPassword));
		password.setDepartmentPasswordSalt(departmentPassword[0]);
		password.setDepartmentPasswordIv(departmentPassword[1]);
		password.setEncryptedDepartmentPassword(departmentPassword[2]);
		byte[][] userPassword = legacyEncrypt(plainDepartmentPassword, CoreUtil.serialize(plainPassword));
		password.setPasswordSalt(userPassword[0]);
		password.setPasswordIv(userPassword[1]);
		password.setEncryptedPassword(userPassword[2]);
		if (otpSecret != null) {
			byte[][] secret = legacyEncrypt(plainPassword, CoreUtil.serialize(otpSecret));
			password.setOtpSecretSalt(secret[0]);
			password.setOtpSecretIv(secret[1]);
			password.setEncryptedOtpSecret(secret[2]);
		}
		password.setUser(user);
		return password;
	}

	static Password currentPassword(User user, String plainPassword, String plainDepartmentPassword, String otpSecret) throws Exception {
		Password password = Password.Factory.newInstance();
		password.setId(ids++);
		CryptoUtil.encryptPasswords(password, plainPassword, CryptoUtil.getDepartmentPasswordKey(user.getDepartment(), plainDepartmentPassword), otpSecret);
		password.setUser(user);
		return password;
	}

	/**
	 * As crypto version 2 stored it: everything hangs on what the derivation gives.
	 */
	static Password derivedKeyPassword(User user, String plainPassword, String plainDepartmentPassword, String otpSecret) throws Exception {
		Password password = Password.Factory.newInstance();
		password.setId(ids++);
		byte[] salt = CryptoUtil.createSalt();
		CryptoUtil.writePassword(password, salt, CryptoUtil.deriveMasterKey(plainPassword, salt), CryptoUtil.getDepartmentPasswordKey(user.getDepartment(), plainDepartmentPassword),
				otpSecret, 2l);
		password.setUser(user);
		return password;
	}

	/**
	 * As crypto version 1 stored it: the password follows its key in what the department password opens, and there is no
	 * token key.
	 */
	static Password masterKeyPassword(User user, String plainPassword, String plainDepartmentPassword, String otpSecret) throws Exception {
		Password password = derivedKeyPassword(user, plainPassword, plainDepartmentPassword, otpSecret);
		DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(user.getDepartment(), plainDepartmentPassword);
		byte[] masterKey = CryptoUtil.decryptStoredKey(password, key).getEncoded();
		byte[] plainPasswordBytes = plainPassword.getBytes(StandardCharsets.UTF_8);
		byte[] plain = Arrays.copyOf(masterKey, masterKey.length + plainPasswordBytes.length);
		System.arraycopy(plainPasswordBytes, 0, plain, masterKey.length, plainPasswordBytes.length);
		byte[] salt = CryptoUtil.createSalt();
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		cipher.init(Cipher.ENCRYPT_MODE, key.getWrappingKey(CryptoUtil.CRYPTO_VERSION_MASTER_KEY, "ctsms department user password", salt));
		password.setPasswordSalt(salt);
		password.setPasswordIv(cipher.getIV());
		password.setEncryptedPassword(cipher.doFinal(plain));
		password.setCryptoVersion(CryptoUtil.CRYPTO_VERSION_MASTER_KEY);
		password.setTokenKey(null);
		return password;
	}

	static Department currentDepartment(String plainDepartmentPassword, byte[] departmentKey) throws Exception {
		Department department = Department.Factory.newInstance();
		department.setId(ids++);
		department.setNameL10nKey("department_" + department.getId());
		CryptoUtil.encryptDepartmentKey(department, departmentKey, plainDepartmentPassword);
		return department;
	}

	/**
	 * The bundles Spring sets in the application.
	 */
	public static void setBundles() throws Exception {
		Constructor<Settings> settings = Settings.class.getDeclaredConstructor();
		settings.setAccessible(true);
		settings.newInstance().setSettingsBundleBasename("ctsms-settings");
		Constructor<L10nUtil> l10n = L10nUtil.class.getDeclaredConstructor();
		l10n.setAccessible(true);
		L10nUtil l10nUtil = l10n.newInstance();
		l10nUtil.setMessagesBundleBasename("ctsms-messages");
		l10nUtil.setServiceExceptionMessagesBundleBasename("ctsms-serviceexceptionmessages");
		l10nUtil.setDepartmentsBundleBasename("ctsms-departments");
		l10nUtil.setAuthenticationExceptionMessagesBundleBasename("ctsms-authenticationexceptionmessages");
	}

	@BeforeMethod
	public void reset() throws Exception {
		setBundles();
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(60000l, 100);
	}

	@AfterMethod
	public void restore() {
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(null, null);
		CryptoUtil.configureMasterKeyDerivation(DefaultSettings.MASTER_KEY_DERIVATION_MAX_PARALLEL, DefaultSettings.MASTER_KEY_DERIVATION_MAX_WAITING);
	}

	private static void assertReadable(Password password, Department department, String plainPassword, String plainDepartmentPassword, String otpSecret) throws Exception {
		Assert.assertTrue(CryptoUtil.checkPassword(password, plainPassword));
		Assert.assertFalse(CryptoUtil.checkPassword(password, plainPassword + "x"));
		Assert.assertEquals(CryptoUtil.decryptDepartmentPassword(password, plainPassword), plainDepartmentPassword);
		DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(department, plainDepartmentPassword);
		Assert.assertTrue(CryptoUtil.checkStoredPassword(password, key));
		Assert.assertEquals(CryptoUtil.decryptOtpSecret(password, plainPassword), otpSecret);
		Assert.assertEquals(CryptoUtil.decryptOtpSecret(password, key), otpSecret);
	}

	@Test
	public void testHkdfRfc5869() throws Exception {
		byte[] inputKey = new byte[22];
		Arrays.fill(inputKey, (byte) 0x0b);
		Assert.assertEquals(HEX.formatHex(CryptoUtil.hkdf(inputKey, HEX.parseHex("000102030405060708090a0b0c"), HEX.parseHex("f0f1f2f3f4f5f6f7f8f9"), 42)),
				"3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf34007208d5b887185865");
		Assert.assertEquals(HEX.formatHex(CryptoUtil.hkdf(inputKey, new byte[0], new byte[0], 42)),
				"8da4e775a563c18f715f802a063c5a31b8a11f5c5ee1879ec3454e5f3c738d2d9d201395faa4b61a96c8");
	}

	@Test
	public void testReferenceValues() throws Exception {
		byte[] salt = HEX.parseHex("000102030405060708090a0b0c0d0e0f");
		// PBKDF2-HMAC-SHA1, 1 iteration, 16 bytes
		Assert.assertEquals(HEX.formatHex(CryptoUtil.createLegacyPBEKey(salt, USER_PASSWORD).getEncoded()), "ebc326d438035e6106936404c1e138b7");
		// PBKDF2-HMAC-SHA512, 210000 iterations, 32 bytes
		MasterKey masterKey = CryptoUtil.deriveMasterKey(USER_PASSWORD, salt);
		Assert.assertEquals(HEX.formatHex(masterKey.getEncoded()), "978a6aaf4515ab18961276c60c157ffe1cde55c07b660b059ebe59f926582188");
		Password password = Password.Factory.newInstance();
		password.setId(1l);
		password.setCryptoVersion(CryptoUtil.CRYPTO_VERSION_MASTER_KEY);
		password.setPasswordHashSalt(salt);
		password.setPasswordHash(HEX.parseHex("36503c9dcb7b3695e735b00abad280a654e4b38efb06f5ee15f255de660d0cca"));
		Assert.assertTrue(CryptoUtil.checkPassword(password, USER_PASSWORD));
		password.setCryptoVersion(CryptoUtil.CRYPTO_VERSION_LEGACY);
		password.setPasswordHash(HEX.parseHex("ebc326d438035e6106936404c1e138b7"));
		Assert.assertTrue(CryptoUtil.checkPassword(password, USER_PASSWORD));
		// HKDF-SHA256
		byte[] tokenKey = HEX.parseHex("000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f");
		Assert.assertEquals(HEX.formatHex(CryptoUtil.createTokenSignatureKey(tokenKey).getEncoded()), "8af4bfd1e52668b5e32bd05942a163ea0c6fa316ea1ad216498478af36516102");
	}

	@Test
	public void testUnknownVersionRefused() throws Exception {
		Password password = Password.Factory.newInstance();
		password.setId(1l);
		password.setCryptoVersion(4l);
		password.setPasswordHashSalt(CryptoUtil.createSalt());
		Assert.assertThrows(IllegalArgumentException.class, () -> CryptoUtil.checkPassword(password, USER_PASSWORD));
		Assert.assertThrows(IllegalArgumentException.class, () -> CryptoUtil.checkPassword(password, ""));
	}

	/**
	 * Two departments with the same plain password: the password check passes for both, but the key of one wraps nothing
	 * the other can open (dbtool -ucv and a user moved to the other department meanwhile).
	 */
	@Test
	public void testKeyOfAnotherDepartmentWithTheSamePassword() throws Exception {
		Department department = legacyDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		Department other = legacyDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		Assert.assertTrue(CryptoUtil.upgradeDepartment(department, key));
		Assert.assertTrue(CryptoUtil.upgradeDepartment(other, CryptoUtil.getDepartmentPasswordKey(other, DEPARTMENT_PASSWORD)));
		Assert.assertTrue(CryptoUtil.checkDepartmentPassword(department, key));
		Assert.assertTrue(CryptoUtil.isDepartmentPasswordKey(department, key));
		Assert.assertTrue(CryptoUtil.checkDepartmentPassword(other, key));
		Assert.assertFalse(CryptoUtil.isDepartmentPasswordKey(other, key));
	}

	@Test
	public void testLegacyRowsAreRead() throws Exception {
		byte[] departmentKey = CryptoUtil.createRandomKey().getEncoded();
		Department department = legacyDepartment(DEPARTMENT_PASSWORD, departmentKey);
		User user = user(department);
		java.security.KeyPair keys = CryptoUtil.createKeyPair();
		KeyPair keyPair = legacyKeyPair(user, keys, DEPARTMENT_PASSWORD);
		Password password = legacyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		Assert.assertTrue(CryptoUtil.isLegacy(department));
		Assert.assertTrue(CryptoUtil.isLegacy(keyPair));
		Assert.assertTrue(CryptoUtil.isLegacy(password));
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		Assert.assertTrue(CryptoUtil.checkDepartmentPassword(department, DEPARTMENT_PASSWORD));
		Assert.assertFalse(CryptoUtil.checkDepartmentPassword(department, DEPARTMENT_PASSWORD + "x"));
		Assert.assertEquals(CryptoUtil.decryptDepartmentKey(department, DEPARTMENT_PASSWORD), departmentKey);
		Assert.assertEquals(CryptoUtil.decryptPrivateKey(keyPair, CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD)), keys.getPrivate().getEncoded());
		assertReadable(password, department, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		// legacy rows need no slow derivation
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
	}

	@Test
	public void testCurrentRowsAreWrittenAndRead() throws Exception {
		byte[] departmentKey = CryptoUtil.createRandomKey().getEncoded();
		Department department = currentDepartment(DEPARTMENT_PASSWORD, departmentKey);
		Assert.assertEquals(department.getCryptoVersion(), CryptoUtil.CRYPTO_VERSION);
		Assert.assertEquals(department.getDepartmentPasswordHash().length, 32);
		Assert.assertTrue(CryptoUtil.checkDepartmentPassword(department, DEPARTMENT_PASSWORD));
		Assert.assertFalse(CryptoUtil.checkDepartmentPassword(department, DEPARTMENT_PASSWORD + "x"));
		Assert.assertEquals(CryptoUtil.decryptDepartmentKey(department, DEPARTMENT_PASSWORD), departmentKey);
		User user = user(department);
		java.security.KeyPair keys = CryptoUtil.createKeyPair();
		KeyPair keyPair = KeyPair.Factory.newInstance();
		DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		// for the department password: until the user logs in
		CryptoUtil.encryptPrivateKey(keyPair, keys.getPrivate().getEncoded(), key);
		Assert.assertTrue(CryptoUtil.isLegacy(keyPair));
		Assert.assertEquals(CryptoUtil.decryptPrivateKey(keyPair, key), keys.getPrivate().getEncoded());
		Password password = currentPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		Assert.assertEquals(password.getCryptoVersion(), CryptoUtil.PASSWORD_CRYPTO_VERSION);
		Assert.assertEquals(password.getTokenKey().length, 32);
		Assert.assertEquals(password.getPasswordHash().length, 32);
		assertReadable(password, department, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		Assert.assertTrue(CryptoUtil.isConsistent(password, key));
		// a password without authenticator secret, and a secret added later
		Password plain = currentPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		assertReadable(plain, department, USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		CryptoUtil.encryptOtpSecret(plain, USER_PASSWORD, OTP_SECRET);
		assertReadable(plain, department, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
	}

	@Test
	public void testOneSlowDerivationPerSession() throws Exception {
		Department department = currentDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		User user = user(department);
		java.security.KeyPair keys = CryptoUtil.createKeyPair();
		KeyPair keyPair = KeyPair.Factory.newInstance();
		keyPair.setId(ids++);
		Password password = currentPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		CryptoUtil.encryptPrivateKey(keyPair, keys.getPrivate().getEncoded(), CryptoUtil.verifyPassword(password, USER_PASSWORD).getSigningKey(password, USER_PASSWORD));
		// as in a new JVM: nothing derived yet
		CoreUtil.clearUserContext();
		DerivedKeyCache.clear();
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		PasswordKeys passwordKeys = CryptoUtil.verifyPassword(password, USER_PASSWORD);
		Assert.assertNotNull(passwordKeys);
		Assert.assertEquals(passwordKeys.getDepartmentPasswordKey(password, USER_PASSWORD, department).getPlainPassword(), DEPARTMENT_PASSWORD);
		Assert.assertNotNull(passwordKeys.getDepartmentKey(password, USER_PASSWORD, department));
		Assert.assertEquals(passwordKeys.getPrivateKey(password, USER_PASSWORD, department, keyPair).getEncoded(), keys.getPrivate().getEncoded());
		Assert.assertTrue(CryptoUtil.checkDepartmentPassword(department, passwordKeys.getDepartmentPasswordKey(password, USER_PASSWORD, department)));
		// the password; the master key of the department password comes with the department password
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations + 1l);
		// the next call
		CoreUtil.clearUserContext();
		Assert.assertSame(CryptoUtil.verifyPassword(password, USER_PASSWORD), passwordKeys);
		Assert.assertEquals(CryptoUtil.decryptDepartmentPassword(password, USER_PASSWORD), DEPARTMENT_PASSWORD);
		Assert.assertEquals(CryptoUtil.decryptOtpSecret(password, USER_PASSWORD), OTP_SECRET);
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations + 1l);
	}

	@Test
	public void testReplacedKeyPairKeepsItsPublicKeyOnly() throws Exception {
		User user = user(legacyDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded()));
		java.security.KeyPair keys = CryptoUtil.createKeyPair();
		Assert.assertEquals(((RSAPublicKey) keys.getPublic()).getModulus().bitLength(), 3072);
		KeyPair keyPair = legacyKeyPair(user, keys, DEPARTMENT_PASSWORD);
		Assert.assertTrue(CryptoUtil.isOutdated(keyPair));
		Assert.assertTrue(CryptoUtil.isLegacy(keyPair));
		CryptoUtil.removePrivateKey(keyPair);
		Assert.assertNull(keyPair.getEncryptedPrivateKey());
		Assert.assertNull(keyPair.getPrivateKeyIv());
		Assert.assertNull(keyPair.getPrivateKeySalt());
		Assert.assertEquals(keyPair.getPublicKey(), keys.getPublic().getEncoded());
		// nothing is left to upgrade
		Assert.assertFalse(CryptoUtil.isLegacy(keyPair));
		keyPair.setAlgorithm(CryptoUtil.KEY_PAIR_ALGORITHM);
		Assert.assertFalse(CryptoUtil.isOutdated(keyPair));
	}

	@Test
	public void testLegacyDepartmentUpgrade() throws Exception {
		byte[] departmentKey = CryptoUtil.createRandomKey().getEncoded();
		Department department = legacyDepartment(DEPARTMENT_PASSWORD, departmentKey);
		byte[] salt = department.getDepartmentPasswordSalt();
		DepartmentPasswordKey wrongKey = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD + "x");
		Assert.assertThrows(IllegalArgumentException.class, () -> CryptoUtil.upgradeDepartment(department, wrongKey));
		Assert.assertTrue(CryptoUtil.isLegacy(department));
		DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		Assert.assertTrue(CryptoUtil.upgradeDepartment(department, key));
		Assert.assertFalse(CryptoUtil.isLegacy(department));
		// the salt stays, so passwords stored in the current version before the department stay readable
		Assert.assertEquals(department.getDepartmentPasswordSalt(), salt);
		Assert.assertTrue(CryptoUtil.checkDepartmentPassword(department, DEPARTMENT_PASSWORD));
		Assert.assertFalse(CryptoUtil.checkDepartmentPassword(department, DEPARTMENT_PASSWORD + "x"));
		Assert.assertEquals(CryptoUtil.decryptDepartmentKey(department, DEPARTMENT_PASSWORD), departmentKey);
		// a second run changes nothing
		byte[] encryptedKey = department.getEncryptedKey();
		Assert.assertFalse(CryptoUtil.upgradeDepartment(department, key));
		Assert.assertSame(department.getEncryptedKey(), encryptedKey);
	}

	@Test
	public void testLegacyPasswordUpgradeByDepartmentPassword() throws Exception {
		// what dbtool -ucv does: the department password opens the passwords of the users, also the earlier ones
		Department department = legacyDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		User user = user(department);
		Password earlier = legacyPassword(user, "an earlier password", DEPARTMENT_PASSWORD, null);
		Password password = legacyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		// a current password under a legacy department
		CryptoUtil.upgradePassword(earlier, key);
		CryptoUtil.upgradePassword(password, key);
		Assert.assertFalse(CryptoUtil.isLegacy(password));
		Assert.assertTrue(CryptoUtil.isConsistent(password, key));
		Assert.assertTrue(CryptoUtil.isConsistent(earlier, key));
		assertReadable(password, department, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		assertReadable(earlier, department, "an earlier password", DEPARTMENT_PASSWORD, null);
		Assert.assertTrue(CryptoUtil.upgradeDepartment(department, key));
		assertReadable(password, department, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		// nothing to do for the same department password
		byte[] hash = password.getPasswordHash();
		byte[] encryptedPassword = password.getEncryptedPassword();
		byte[] encryptedDepartmentPassword = password.getEncryptedDepartmentPassword();
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		Assert.assertFalse(CryptoUtil.reEncryptPasswords(password, key, key));
		Assert.assertSame(password.getPasswordHash(), hash);
		Assert.assertSame(password.getEncryptedPassword(), encryptedPassword);
		Assert.assertSame(password.getEncryptedDepartmentPassword(), encryptedDepartmentPassword);
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
	}

	private static byte[] seal(SigningKey signingKey) throws Exception {
		return signingKey.seal(new byte[] { 1 });
	}

	@Test
	public void testDerivedKeyIsRemovedWithoutDerivation() throws Exception {
		Department department = currentDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		User user = user(department);
		DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		Password[] passwords = new Password[] { masterKeyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET),
				derivedKeyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET) };
		for (Password password : passwords) {
			// by dbtool -ucv
			Assert.assertTrue(CryptoUtil.isLegacy(password));
			Assert.assertFalse(CryptoUtil.isConsistent(password, key));
			assertReadable(password, department, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
			byte[] salt = password.getPasswordHashSalt();
			byte[] tokenKey = password.getTokenKey();
			byte[] derivedKey = CryptoUtil.decryptStoredKey(password, key).getEncoded();
			long derivations = CryptoUtil.getMasterKeyDerivationCount();
			SigningKey signingKey = CryptoUtil.upgradePassword(password, key);
			Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
			Assert.assertFalse(CryptoUtil.isLegacy(password));
			Assert.assertTrue(CryptoUtil.isConsistent(password, key));
			Assert.assertSame(password.getPasswordHashSalt(), salt);
			Assert.assertEquals(password.getTokenKey().length, 32);
			if (tokenKey != null) {
				Assert.assertSame(password.getTokenKey(), tokenKey);
			}
			// the access key and nothing else: 32 bytes and one block of padding
			Assert.assertEquals(password.getEncryptedPassword().length, 48);
			Assert.assertNotEquals(CryptoUtil.decryptStoredKey(password, key).getEncoded(), derivedKey);
			assertReadable(password, department, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
			// the password gives the same signing key
			CoreUtil.clearUserContext();
			Assert.assertEquals(seal(CryptoUtil.verifyPassword(password, USER_PASSWORD).getSigningKey(password, USER_PASSWORD)), seal(signingKey));
			Assert.assertThrows(IllegalArgumentException.class, () -> CryptoUtil.upgradePassword(password, key));
		}
		// at the check
		Password checked = masterKeyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		PasswordKeys keys = CryptoUtil.verifyPassword(checked, USER_PASSWORD);
		Assert.assertNull(keys.getSigningKey(checked, USER_PASSWORD));
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		keys = CryptoUtil.upgradePassword(checked, USER_PASSWORD, keys, key);
		Assert.assertNotNull(keys.getSigningKey(checked, USER_PASSWORD));
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
		Assert.assertFalse(CryptoUtil.isLegacy(checked));
		assertReadable(checked, department, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		// a token key stays: the JWTs of the row go on
		Password password = passwords[0];
		byte[] tokenKey = password.getTokenKey();
		DepartmentPasswordKey newKey = CryptoUtil.encryptDepartmentKey(department, CryptoUtil.decryptDepartmentKey(department, key), "a new department password");
		Assert.assertTrue(CryptoUtil.reEncryptPasswords(password, key, newKey));
		Assert.assertSame(password.getTokenKey(), tokenKey);
		Assert.assertFalse(CryptoUtil.isLegacy(password));
		assertReadable(password, department, USER_PASSWORD, "a new department password", OTP_SECRET);
	}

	@Test
	public void testAccessKeyGivesNeitherRootNorSigningKey() throws Exception {
		Department department = currentDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		Password password = currentPassword(user(department), USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		MasterKey derivedKey = CryptoUtil.deriveMasterKey(USER_PASSWORD, password.getPasswordHashSalt());
		byte[] accessKey = CryptoUtil.decryptStoredKey(password, CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD)).getEncoded();
		Assert.assertEquals(new RootKey(derivedKey).getAccessKey().getEncoded(), accessKey);
		Assert.assertNotEquals(derivedKey.getEncoded(), accessKey);
		// what the site has, taken as a root key or a signing key, is none
		byte[] seal = seal(new RootKey(derivedKey).getSigningKey());
		Assert.assertNotEquals(seal(new RootKey(new MasterKey(accessKey)).getSigningKey()), seal);
		Assert.assertNotEquals(seal(new SigningKey(accessKey)), seal);
	}

	@Test
	public void testLegacyPasswordUpgradeAtCheck() throws Exception {
		Department department = legacyDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		User user = user(department);
		Password password = legacyPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		PasswordKeys legacyKeys = CryptoUtil.verifyPassword(password, USER_PASSWORD);
		Assert.assertNotNull(legacyKeys);
		// keys of a legacy password are not kept
		Assert.assertEquals(DerivedKeyCache.size(), 0);
		PasswordKeys passwordKeys = CryptoUtil.upgradePassword(password, USER_PASSWORD, legacyKeys, legacyKeys.getDepartmentPasswordKey(password, USER_PASSWORD, department));
		Assert.assertFalse(CryptoUtil.isLegacy(password));
		Assert.assertEquals(DerivedKeyCache.size(), 1);
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		CoreUtil.clearUserContext();
		Assert.assertSame(CryptoUtil.verifyPassword(password, USER_PASSWORD), passwordKeys);
		assertReadable(password, department, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		// the wrong password of assertReadable, and the department password given there as text, in a call without user
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations + 2l);
	}

	@Test
	public void testDepartmentPasswordChange() throws Exception {
		byte[] departmentKey = CryptoUtil.createRandomKey().getEncoded();
		Department department = currentDepartment(DEPARTMENT_PASSWORD, departmentKey);
		User user = user(department);
		Password password = currentPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		Password legacy = legacyPassword(user, "an earlier password", DEPARTMENT_PASSWORD, OTP_SECRET);
		byte[] hash = password.getPasswordHash();
		DepartmentPasswordKey oldKey = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		DepartmentPasswordKey newKey = CryptoUtil.encryptDepartmentKey(department, CryptoUtil.decryptDepartmentKey(department, oldKey), "a new department password");
		Assert.assertEquals(CryptoUtil.decryptDepartmentKey(department, "a new department password"), departmentKey);
		Assert.assertFalse(CryptoUtil.checkDepartmentPassword(department, DEPARTMENT_PASSWORD));
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		Assert.assertTrue(CryptoUtil.reEncryptPasswords(password, oldKey, newKey));
		// a password of the current version needs no slow derivation for a new department password
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
		Assert.assertSame(password.getPasswordHash(), hash);
		Assert.assertTrue(CryptoUtil.isConsistent(password, newKey));
		// a legacy one stays one, like the private key stored with it: its user has to log in. The password itself is gone
		Assert.assertTrue(CryptoUtil.reEncryptPasswords(legacy, oldKey, newKey));
		Assert.assertTrue(CryptoUtil.isLegacy(legacy));
		Assert.assertEquals(legacy.getEncryptedPassword().length, 48);
		Password masterKeyPassword = masterKeyPassword(user, USER_PASSWORD, "a new department password", OTP_SECRET);
		Assert.assertTrue(CryptoUtil.reEncryptPasswords(masterKeyPassword, newKey, oldKey));
		Assert.assertTrue(CryptoUtil.isLegacy(masterKeyPassword));
		Assert.assertEquals(masterKeyPassword.getEncryptedPassword().length, 48);
		Assert.assertTrue(CryptoUtil.reEncryptPasswords(masterKeyPassword, oldKey, newKey));
		assertReadable(masterKeyPassword, department, USER_PASSWORD, "a new department password", OTP_SECRET);
		CoreUtil.clearUserContext();
		DerivedKeyCache.clear();
		assertReadable(password, department, USER_PASSWORD, "a new department password", OTP_SECRET);
		assertReadable(legacy, department, "an earlier password", "a new department password", OTP_SECRET);
	}

	@Test
	public void testPasswordUnlock() throws Exception {
		String key = TrustedDeviceUtil.createToken();
		PasswordUnlock legacy = PasswordUnlock.Factory.newInstance();
		byte[][] encrypted = legacyEncrypt(key, CoreUtil.serialize(USER_PASSWORD));
		legacy.setSalt(encrypted[0]);
		legacy.setIv(encrypted[1]);
		legacy.setEncryptedPassword(encrypted[2]);
		Assert.assertTrue(CryptoUtil.isLegacy(legacy));
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		Assert.assertEquals(CryptoUtil.decryptUnlockPassword(legacy, key), USER_PASSWORD);
		CryptoUtil.encryptUnlockPassword(legacy, key, USER_PASSWORD);
		Assert.assertFalse(CryptoUtil.isLegacy(legacy));
		Assert.assertEquals(CryptoUtil.decryptUnlockPassword(legacy, key), USER_PASSWORD);
		String opened;
		try {
			opened = CryptoUtil.decryptUnlockPassword(legacy, TrustedDeviceUtil.createToken());
		} catch (Exception e) {
			// the padding tells a wrong key most of the time
			opened = null;
		}
		Assert.assertNotEquals(opened, USER_PASSWORD);
		// the key is random: no slow derivation
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
	}

	@Test
	public void testWaitingDerivationsAreLimited() throws Exception {
		// one runs, two wait, the others are refused at once: waiting calls hold a database connection each
		CryptoUtil.configureMasterKeyDerivation(1, 2);
		final byte[] salt = CryptoUtil.createSalt();
		final AtomicInteger derived = new AtomicInteger();
		final AtomicInteger failed = new AtomicInteger();
		// the test holds the one permit, so the calls stay where they are
		Semaphore permits = CryptoUtil.getMasterKeyDerivationPermits();
		permits.acquire();
		Thread[] threads = new Thread[3];
		try {
			for (int i = 0; i < threads.length; i++) {
				final String plainPassword = "guess " + i;
				threads[i] = new Thread(new Runnable() {

					@Override
					public void run() {
						try {
							CryptoUtil.deriveMasterKey(plainPassword, salt);
							derived.incrementAndGet();
						} catch (Exception e) {
							failed.incrementAndGet();
						}
					}
				});
				threads[i].start();
			}
			long timeout = System.currentTimeMillis() + 30000l;
			while (CryptoUtil.getMasterKeyDerivationsPending() < threads.length && System.currentTimeMillis() < timeout) {
				Thread.sleep(5l);
			}
			Assert.assertEquals(CryptoUtil.getMasterKeyDerivationsPending(), threads.length);
			long derivations = CryptoUtil.getMasterKeyDerivationCount();
			for (int i = 0; i < 3; i++) {
				try {
					CryptoUtil.deriveMasterKey(USER_PASSWORD, salt);
					Assert.fail("not refused");
				} catch (PasswordCheckBusyException e) {
					// refused at once
				}
			}
			Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
			Assert.assertEquals(CryptoUtil.getMasterKeyDerivationsPending(), threads.length);
		} finally {
			permits.release();
		}
		for (Thread thread : threads) {
			thread.join();
		}
		Assert.assertEquals(failed.get(), 0);
		Assert.assertEquals(derived.get(), threads.length);
		// nothing is left counted as waiting
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationsPending(), 0);
		Assert.assertNotNull(CryptoUtil.deriveMasterKey(USER_PASSWORD, salt));
		// 0: no limit
		CryptoUtil.configureMasterKeyDerivation(1, 0);
		Assert.assertNotNull(CryptoUtil.deriveMasterKey(USER_PASSWORD, salt));
	}

	@Test
	public void testPasswordsWithUmlauts() throws Exception {
		String plainPassword = "p\u00e4ssw\u00f6rt \u20ac \u0416";
		String plainDepartmentPassword = "Abteilung \u00fc\u00df 2026";
		Department department = currentDepartment(plainDepartmentPassword, CryptoUtil.createRandomKey().getEncoded());
		User user = user(department);
		assertReadable(currentPassword(user, plainPassword, plainDepartmentPassword, OTP_SECRET), department, plainPassword, plainDepartmentPassword, OTP_SECRET);
		Department legacyDepartment = legacyDepartment(plainDepartmentPassword, CryptoUtil.createRandomKey().getEncoded());
		Password legacy = legacyPassword(user(legacyDepartment), plainPassword, plainDepartmentPassword, OTP_SECRET);
		assertReadable(legacy, legacyDepartment, plainPassword, plainDepartmentPassword, OTP_SECRET);
		DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(legacyDepartment, plainDepartmentPassword);
		CryptoUtil.upgradePassword(legacy, key);
		assertReadable(legacy, legacyDepartment, plainPassword, plainDepartmentPassword, OTP_SECRET);
		Assert.assertEquals(new String(plainPassword.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8), plainPassword);
	}

	@Test
	public void testFormerPasswordCleared() throws Exception {
		Department department = currentDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		User user = user(department);
		DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		Password former = currentPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, OTP_SECRET);
		former.setTokenKey(CryptoUtil.createTokenKey());
		former.setOtpCodeToken("otp");
		former.setOtpCodeHash("otp hash");
		former.setResetCodeToken("reset");
		former.setResetCodeHash("reset hash");
		byte[] hash = former.getPasswordHash();
		Assert.assertFalse(CryptoUtil.isCleared(former));
		Assert.assertTrue(CryptoUtil.clearFormerPassword(former));
		Assert.assertTrue(CryptoUtil.isCleared(former));
		// nothing is left of what it opened
		Assert.assertNull(former.getDepartmentPasswordSalt());
		Assert.assertNull(former.getDepartmentPasswordIv());
		Assert.assertNull(former.getEncryptedDepartmentPassword());
		Assert.assertNull(former.getPasswordSalt());
		Assert.assertNull(former.getPasswordIv());
		Assert.assertNull(former.getEncryptedPassword());
		Assert.assertNull(former.getOtpSecretSalt());
		Assert.assertNull(former.getOtpSecretIv());
		Assert.assertNull(former.getEncryptedOtpSecret());
		Assert.assertNull(former.getTokenKey());
		Assert.assertNull(former.getOtpCodeToken());
		Assert.assertNull(former.getOtpCodeHash());
		Assert.assertNull(former.getResetCodeToken());
		Assert.assertNull(former.getResetCodeHash());
		// a second time there is nothing to do
		Assert.assertFalse(CryptoUtil.clearFormerPassword(former));
		// it still tells that a password is this one (password history, sessions from before the change)
		Assert.assertSame(former.getPasswordHash(), hash);
		CoreUtil.clearUserContext();
		DerivedKeyCache.clear();
		Assert.assertTrue(CryptoUtil.checkPassword(former, USER_PASSWORD));
		Assert.assertFalse(CryptoUtil.checkPassword(former, USER_PASSWORD + "x"));
		// but the right password opens nothing any more
		Assert.assertThrows(IllegalArgumentException.class, () -> CryptoUtil.decryptDepartmentPassword(former, USER_PASSWORD));
		Assert.assertNull(CryptoUtil.decryptOtpSecret(former, USER_PASSWORD));
		// and a department password change leaves it alone
		DepartmentPasswordKey newKey = CryptoUtil.encryptDepartmentKey(department, CryptoUtil.decryptDepartmentKey(department, key), "a new department password");
		Assert.assertFalse(CryptoUtil.reEncryptPasswords(former, key, newKey));
		Assert.assertTrue(CryptoUtil.isCleared(former));
		// crypto version 0: the value to check it costs one iteration a try, so it goes too
		Password legacy = legacyPassword(user, "an earlier password", DEPARTMENT_PASSWORD, OTP_SECRET);
		Assert.assertTrue(CryptoUtil.checkPassword(legacy, "an earlier password"));
		Assert.assertTrue(CryptoUtil.clearFormerPassword(legacy));
		Assert.assertNull(legacy.getPasswordHash());
		Assert.assertNull(legacy.getPasswordHashSalt());
		Assert.assertFalse(CryptoUtil.checkPassword(legacy, "an earlier password"));
		Assert.assertFalse(CryptoUtil.reEncryptPasswords(legacy, key, newKey));
		Assert.assertFalse(CryptoUtil.clearFormerPassword(legacy));
	}
}
