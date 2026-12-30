package org.phoenixctms.ctsms.security;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputFilter;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordUnlock;
import org.phoenixctms.ctsms.enumeration.KeyPairAlgorithm;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;

public final class CryptoUtil {

	/**
	 * How a department or password unlock is stored, and up to version 1 a password row and a key pair. 0, the value of all rows from before the
	 * column existed: every key is its own PBKDF2-HMAC-SHA1 derivation with one iteration.
	 */
	public static final long CRYPTO_VERSION_LEGACY = 0l;
	/**
	 * One PBKDF2-HMAC-SHA512 derivation per password gives a master key; the value stored to check the password and the
	 * keys of the stored values come from it by HKDF-SHA256.
	 */
	public static final long CRYPTO_VERSION_MASTER_KEY = 1l;
	/**
	 * The version departments and password unlocks are written in. Every version is read.
	 */
	public static final long CRYPTO_VERSION = CRYPTO_VERSION_MASTER_KEY;
	/**
	 * Password rows only: like {@link #CRYPTO_VERSION_MASTER_KEY}, but the password is not stored any more, only the key
	 * derived from it (Password.encryptedPassword, encrypted for the department). Nobody can read a password back.
	 * <p>
	 * So the derivation cannot be changed for all rows at once any more: dbtool -ucv had the passwords for that. A later one
	 * is possible at the login only, when the password is known, or on top of the stored key (the new derivation gets the
	 * result of this one as input).
	 */
	private static final long PASSWORD_CRYPTO_VERSION_KEY_ONLY = 2l;
	/**
	 * Password rows only: everything in the row hangs on the access key, and that is what is stored for the department. What the
	 * derivation gives (up to version 2 the key of the row) is stored nowhere: it also gives the key of the private key,
	 * see {@link RootKey}.
	 */
	private static final long PASSWORD_CRYPTO_VERSION_ACCESS_KEY = 3l;
	/**
	 * The version password rows are written in. Every version is read.
	 */
	public static final long PASSWORD_CRYPTO_VERSION = PASSWORD_CRYPTO_VERSION_ACCESS_KEY;
	/**
	 * Key pairs only: the private key is encrypted with the signing key of the user's last password, no longer with the
	 * department password. Only the user opens it.
	 */
	private static final long KEY_PAIR_CRYPTO_VERSION_SIGNING_KEY = 2l;
	/**
	 * The version a private key is stored in together with a password row of {@link #PASSWORD_CRYPTO_VERSION}.
	 */
	public static final long KEY_PAIR_CRYPTO_VERSION = KEY_PAIR_CRYPTO_VERSION_SIGNING_KEY;
	private static final int LEGACY_PBE_KEY_ITERATIONS = 1;
	private static final String LEGACY_PBE_KEY_ALGORITHM = "PBKDF2WithHmacSHA1";
	private static final String MASTER_KEY_ALGORITHM = "PBKDF2WithHmacSHA512";
	// OWASP password storage cheat sheet, PBKDF2-HMAC-SHA512
	private static final int MASTER_KEY_ITERATIONS = 210000;
	private static final String HKDF_ALGORITHM = "HmacSHA256";
	private static final int HKDF_HASH_LENGTH = 32;
	static final int VERIFIER_LENGTH = 32;
	// what a derived key is for (the HKDF info), so no two uses of a master key share a key:
	private static final String PASSWORD_VERIFIER_PURPOSE = "ctsms password verifier";
	private static final String PASSWORD_DEPARTMENT_PASSWORD_PURPOSE = "ctsms password department password";
	private static final String PASSWORD_OTP_SECRET_PURPOSE = "ctsms password otp secret";
	private static final String DEPARTMENT_PASSWORD_VERIFIER_PURPOSE = "ctsms department password verifier";
	private static final String DEPARTMENT_KEY_PURPOSE = "ctsms department key";
	private static final String DEPARTMENT_PRIVATE_KEY_PURPOSE = "ctsms department private key";
	private static final String DEPARTMENT_USER_PASSWORD_PURPOSE = "ctsms department user password";
	private static final String PASSWORD_UNLOCK_PURPOSE = "ctsms password unlock";
	private static final String TOKEN_SIGNATURE_PURPOSE = "ctsms token signature";
	private static final String TOKEN_PASSWORD_KEY_PURPOSE = "ctsms token password key";
	private static final String SEARCH_HASH_PURPOSE = "ctsms search hash";
	private static final String SEARCH_HASH_ALGORITHM = "HmacSHA256";
	private static final String PASSWORD_RESET_PURPOSE = "ctsms password reset code";
	private static final String PASSWORD_RESET_ALGORITHM = "HmacSHA256";
	private static final String SYMMETRIC_ALGORITHM = "AES";
	/**
	 * External files, and all values from before {@link #SYMMETRIC_ALGORITHM_VALUE_MODE}: not authenticated.
	 */
	private static final String SYMMETRIC_ALGORITHM_MODE = SYMMETRIC_ALGORITHM + "/CBC/PKCS5Padding";
	/**
	 * What values in the database are written in: a changed value, or one of another key, is not decrypted.
	 */
	private static final String SYMMETRIC_ALGORITHM_VALUE_MODE = SYMMETRIC_ALGORITHM + "/GCM/NoPadding";
	// the length of the IV stored with a value tells its mode: 12 bytes GCM, 16 bytes (the AES block) CBC
	static final int VALUE_IV_LENGTH = 12;
	public static final int LEGACY_VALUE_IV_LENGTH = 16;
	private static final int VALUE_TAG_LENGTH = 128;
	static final int SYMMETRIC_KEY_LENGTH = 128;
	private static final int SALT_LENGTH = 16;
	private static final String ASYMMETRIC_ALGORITHM = "RSA";
	/**
	 * What new key pairs are. A key pair of another algorithm is replaced when its user logs in with the password, or for
	 * all users by dbtool -ucv; it signs nothing any more, what it signed is still verified.
	 */
	public static final KeyPairAlgorithm KEY_PAIR_ALGORITHM = KeyPairAlgorithm.RSA_3072;
	private static final int ASYMMETRIC_KEY_LENGTH = 3072;
	private static final String TOKEN_SIGNATURE_ALGORITHM = "HMACSHA256";
	private static final int TOKEN_KEY_LENGTH = 32;
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final AtomicLong MASTER_KEY_DERIVATIONS = new AtomicLong();
	private static final AtomicInteger MASTER_KEY_DERIVATIONS_PENDING = new AtomicInteger();
	private static final int DEFAULT_MASTER_KEY_DERIVATION_MAX_PARALLEL_LIMIT = 8;
	private static Semaphore masterKeyDerivationPermits;
	private static int masterKeyDerivationMaxParallel;
	// running and waiting, 0: no limit
	private static volatile int masterKeyDerivationMaxPending;

	static void checkCryptoVersion(long cryptoVersion) {
		if (cryptoVersion != CRYPTO_VERSION_LEGACY && cryptoVersion != CRYPTO_VERSION_MASTER_KEY) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_CRYPTO_VERSION, DefaultMessages.UNSUPPORTED_CRYPTO_VERSION,
					new Object[] { Long.toString(cryptoVersion) }));
		}
	}

	private static void checkPasswordCryptoVersion(long cryptoVersion) {
		if (cryptoVersion != PASSWORD_CRYPTO_VERSION_KEY_ONLY && cryptoVersion != PASSWORD_CRYPTO_VERSION_ACCESS_KEY) {
			checkCryptoVersion(cryptoVersion);
		}
	}

	private static void checkPasswordNotEmpty(String password) {
		if (password == null || password.length() == 0) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.PBE_PASSWORD_ZERO_LENGTH_ERROR, DefaultMessages.PBE_PASSWORD_ZERO_LENGTH_ERROR));
		}
	}

	static boolean isEqual(String a, String b) {
		return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
	}

	public static boolean isLegacy(Department department) {
		return department.getCryptoVersion() != CRYPTO_VERSION;
	}

	/**
	 * The department password still opens the private key. A replaced key pair has none.
	 */
	public static boolean isLegacy(org.phoenixctms.ctsms.domain.KeyPair keyPair) {
		return keyPair.getEncryptedPrivateKey() != null && keyPair.getCryptoVersion() != KEY_PAIR_CRYPTO_VERSION;
	}

	/**
	 * Whether the user of the key pair needs a new one, see {@link #KEY_PAIR_ALGORITHM}.
	 */
	public static boolean isOutdated(org.phoenixctms.ctsms.domain.KeyPair keyPair) {
		return !KEY_PAIR_ALGORITHM.equals(keyPair.getAlgorithm());
	}

	public static boolean isLegacy(Password password) {
		return password.getCryptoVersion() != PASSWORD_CRYPTO_VERSION;
	}

	/**
	 * Whether the row is a former password of its user that was cleared (see {@link #clearFormerPassword}): it opens
	 * nothing, and nothing of it is stored again.
	 */
	public static boolean isCleared(Password password) {
		return password.getEncryptedDepartmentPassword() == null;
	}

	/**
	 * A password that is not the password of its user any more keeps only what tells that a password presented is this one
	 * (the value to check it, for the password history and for the sessions that go on presenting it), and its dates. What
	 * it opened is removed: the department password stored with it, the authenticator secret, the key stored for the
	 * department, the token key and the pending codes. So a copy of the database does not give the department password to
	 * who finds a password the user had once.
	 * <p>
	 * A row of crypto version 0 loses the value to check it too: it costs one iteration to try a password against it.
	 *
	 * @return false if there was nothing to do
	 */
	public static boolean clearFormerPassword(Password password) {
		boolean legacyVerifier = password.getCryptoVersion() == CRYPTO_VERSION_LEGACY && password.getPasswordHash() != null;
		if (isCleared(password) && password.getEncryptedPassword() == null && password.getEncryptedOtpSecret() == null && password.getTokenKey() == null
				&& password.getOtpCodeToken() == null && password.getResetCodeToken() == null && !legacyVerifier) {
			return false;
		}
		password.setDepartmentPasswordSalt(null);
		password.setDepartmentPasswordIv(null);
		password.setEncryptedDepartmentPassword(null);
		password.setPasswordSalt(null);
		password.setPasswordIv(null);
		password.setEncryptedPassword(null);
		setOtpSecret(password, null);
		password.setTokenKey(null);
		password.setOtpCodeToken(null);
		password.setOtpCodeHash(null);
		password.setOtpCodeTimestamp(null);
		password.setResetCodeToken(null);
		password.setResetCodeHash(null);
		password.setResetCodeTimestamp(null);
		if (password.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			password.setPasswordHashSalt(null);
			password.setPasswordHash(null);
		}
		return true;
	}

	public static boolean isLegacy(PasswordUnlock unlock) {
		return unlock.getCryptoVersion() != CRYPTO_VERSION;
	}

	/**
	 * The key of a value of crypto version 0: its own derivation with one iteration.
	 */
	static SecretKey createLegacyPBEKey(byte[] salt, String password) throws NoSuchAlgorithmException, InvalidKeySpecException {
		checkPasswordNotEmpty(password);
		SecretKeyFactory factory = SecretKeyFactory.getInstance(LEGACY_PBE_KEY_ALGORITHM);
		PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, LEGACY_PBE_KEY_ITERATIONS, SYMMETRIC_KEY_LENGTH);
		try {
			return getSymmetricKey(factory.generateSecret(spec).getEncoded());
		} finally {
			spec.clearPassword();
		}
	}

	/**
	 * For tests: the derivations running and waiting.
	 */
	static int getMasterKeyDerivationsPending() {
		return MASTER_KEY_DERIVATIONS_PENDING.get();
	}

	static synchronized Semaphore getMasterKeyDerivationPermits() {
		if (masterKeyDerivationPermits == null) {
			configureMasterKeyDerivation(
					Settings.getInt(SettingCodes.MASTER_KEY_DERIVATION_MAX_PARALLEL, Bundle.SETTINGS, DefaultSettings.MASTER_KEY_DERIVATION_MAX_PARALLEL),
					Settings.getInt(SettingCodes.MASTER_KEY_DERIVATION_MAX_WAITING, Bundle.SETTINGS, DefaultSettings.MASTER_KEY_DERIVATION_MAX_WAITING));
		}
		return masterKeyDerivationPermits;
	}

	/**
	 * Fixed values instead of the settings: for a batch job in a JVM of its own (dbtool -ucv), and for tests.
	 */
	public static synchronized void configureMasterKeyDerivation(int permits, int waiting) {
		if (permits <= 0) {
			// not more than that by default: a derivation holds a database connection (c3p0.maxPoolSize)
			permits = Math.max(1, Math.min(Runtime.getRuntime().availableProcessors() / 2, DEFAULT_MASTER_KEY_DERIVATION_MAX_PARALLEL_LIMIT));
		}
		masterKeyDerivationMaxParallel = permits;
		masterKeyDerivationMaxPending = waiting > 0 ? permits + waiting : 0;
		masterKeyDerivationPermits = new Semaphore(permits, true);
	}

	/**
	 * The slow derivation, once per password and salt: about a quarter of a second of one processor. Only so many run at
	 * the same time (master_key_derivation_max_parallel), the others wait, so wrong passwords in a row cannot take all
	 * processors. Only so many wait (master_key_derivation_max_waiting): a waiting call holds its database connection, and
	 * more of them than the pool has would stop the calls of everybody else, so further ones are refused at once.
	 *
	 * @throws PasswordCheckBusyException too many derivations are running and waiting
	 */
	static MasterKey deriveMasterKey(String password, byte[] salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
		checkPasswordNotEmpty(password);
		Semaphore permits = getMasterKeyDerivationPermits();
		int maxPending = masterKeyDerivationMaxPending;
		try {
			if (MASTER_KEY_DERIVATIONS_PENDING.incrementAndGet() > maxPending && maxPending > 0) {
				throw new PasswordCheckBusyException(L10nUtil.getMessage(MessageCodes.PASSWORD_CHECK_BUSY, DefaultMessages.PASSWORD_CHECK_BUSY));
			}
			permits.acquireUninterruptibly();
			try {
				SecretKeyFactory factory = SecretKeyFactory.getInstance(MASTER_KEY_ALGORITHM);
				PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, MASTER_KEY_ITERATIONS, MasterKey.LENGTH * 8);
				try {
					return new MasterKey(factory.generateSecret(spec).getEncoded());
				} finally {
					spec.clearPassword();
					MASTER_KEY_DERIVATIONS.incrementAndGet();
				}
			} finally {
				permits.release();
			}
		} finally {
			MASTER_KEY_DERIVATIONS_PENDING.decrementAndGet();
		}
	}

	/**
	 * Waits for the lock on the password of a user (see Authenticator). A waiting call holds its database connection like one
	 * that waits for a derivation, so it is counted with those. A logon is refused earlier than a derivation, as many as
	 * may run remain for other users.
	 *
	 * @param refuse false to wait in any case
	 * @throws PasswordCheckBusyException too many calls are waiting
	 */
	static <T> T waitForPasswordLock(Supplier<T> lock, boolean refuse) {
		getMasterKeyDerivationPermits();
		int maxPending = masterKeyDerivationMaxPending;
		int maxWaiting = maxPending - masterKeyDerivationMaxParallel;
		try {
			if (MASTER_KEY_DERIVATIONS_PENDING.incrementAndGet() > maxWaiting && maxPending > 0 && refuse) {
				throw new PasswordCheckBusyException(L10nUtil.getMessage(MessageCodes.PASSWORD_CHECK_BUSY, DefaultMessages.PASSWORD_CHECK_BUSY));
			}
			return lock.get();
		} finally {
			MASTER_KEY_DERIVATIONS_PENDING.decrementAndGet();
		}
	}

	/**
	 * The slow derivations of this JVM so far.
	 */
	public static long getMasterKeyDerivationCount() {
		return MASTER_KEY_DERIVATIONS.get();
	}

	/**
	 * HKDF-SHA256 (RFC 5869).
	 */
	static byte[] hkdf(byte[] inputKey, byte[] salt, String purpose, int length) throws NoSuchAlgorithmException, InvalidKeyException {
		return hkdf(inputKey, salt, purpose != null ? purpose.getBytes(StandardCharsets.UTF_8) : new byte[0], length);
	}

	static byte[] hkdf(byte[] inputKey, byte[] salt, byte[] info, int length) throws NoSuchAlgorithmException, InvalidKeyException {
		if (length <= 0 || length > 255 * HKDF_HASH_LENGTH) {
			throw new IllegalArgumentException("unsupported derived key length " + length);
		}
		Mac mac = Mac.getInstance(HKDF_ALGORITHM);
		mac.init(new SecretKeySpec(salt != null && salt.length > 0 ? salt : new byte[HKDF_HASH_LENGTH], HKDF_ALGORITHM));
		byte[] pseudoRandomKey = mac.doFinal(inputKey);
		mac.init(new SecretKeySpec(pseudoRandomKey, HKDF_ALGORITHM));
		byte[] result = new byte[length];
		byte[] block = new byte[0];
		int position = 0;
		int counter = 1;
		while (position < length) {
			mac.update(block);
			mac.update(info);
			mac.update((byte) counter++);
			block = mac.doFinal();
			int count = Math.min(block.length, length - position);
			System.arraycopy(block, 0, result, position, count);
			position += count;
		}
		return result;
	}

	// ---- tokens ----

	/**
	 * The token key of a password row (Password.tokenKey), see AuthTokenManager.
	 */
	static byte[] createTokenKey() {
		return createRandomBytes(TOKEN_KEY_LENGTH);
	}

	/**
	 * The key that signs the JWTs of a password row.
	 */
	static SecretKey createTokenSignatureKey(byte[] tokenKey) throws NoSuchAlgorithmException, InvalidKeyException {
		return new SecretKeySpec(hkdf(tokenKey, null, TOKEN_SIGNATURE_PURPOSE, HKDF_HASH_LENGTH), TOKEN_SIGNATURE_ALGORITHM);
	}

	/**
	 * The key of the hashes of the codes sent to reset a forgotten password, from the key of the department, see PasswordReset.
	 */
	static SecretKey createPasswordResetKey(byte[] departmentKey) throws NoSuchAlgorithmException, InvalidKeyException {
		return new SecretKeySpec(hkdf(departmentKey, null, PASSWORD_RESET_PURPOSE, HKDF_HASH_LENGTH), PASSWORD_RESET_ALGORITHM);
	}

	/**
	 * The user and the password row the key in a JWT belongs to: with other ones it is not decrypted.
	 */
	private static byte[] getTokenPasswordKeyContext(Password password) {
		return ByteBuffer.allocate(2 * Long.BYTES).putLong(password.getUser().getId()).putLong(password.getId()).array();
	}

	private static SecretKey createTokenPasswordKeyKey(Password password) throws Exception {
		return getSymmetricKey(hkdf(password.getTokenKey(), null, TOKEN_PASSWORD_KEY_PURPOSE, SYMMETRIC_KEY_LENGTH / 8));
	}

	/**
	 * The access key of a password row as its JWTs carry it: {iv, cipher text}. A row of a former version has none, its key
	 * would also open the private key.
	 */
	static byte[] encryptTokenPasswordKey(Password password, MasterKey accessKey) throws Exception {
		if (accessKey == null || isLegacy(password) || !isKeyOf(password, accessKey)) {
			// it would not be accepted
			throw new IllegalArgumentException("key of the password required");
		}
		Cipher cipher = getEncryptionCipher(createTokenPasswordKeyKey(password));
		cipher.updateAAD(getTokenPasswordKeyContext(password));
		byte[] cipherText = encrypt(cipher, accessKey.getEncoded());
		return ByteBuffer.allocate(VALUE_IV_LENGTH + cipherText.length).put(cipher.getIV()).put(cipherText).array();
	}

	/**
	 * Checks the key in a JWT like a password, without the slow derivation.
	 *
	 * @return the keys it opens, null if it is not the key of the password
	 */
	static PasswordKeys verifyTokenPasswordKey(Password password, byte[] encryptedKey) throws Exception {
		Cipher cipher = getDecryptionCipher(Arrays.copyOf(encryptedKey, VALUE_IV_LENGTH), createTokenPasswordKeyKey(password));
		cipher.updateAAD(getTokenPasswordKeyContext(password));
		MasterKey accessKey = new MasterKey(decrypt(cipher, Arrays.copyOfRange(encryptedKey, VALUE_IV_LENGTH, encryptedKey.length)));
		return !isLegacy(password) && isKeyOf(password, accessKey) ? new PasswordKeys(password, null, accessKey, null) : null;
	}

	/**
	 * Whether the key is the one everything in the row hangs on.
	 */
	private static boolean isKeyOf(Password password, MasterKey key) throws Exception {
		return password.getCryptoVersion() != CRYPTO_VERSION_LEGACY && MessageDigest.isEqual(key.getVerifier(PASSWORD_VERIFIER_PURPOSE), password.getPasswordHash());
	}

	// ---- department password ----

	/**
	 * The department password as key (see {@link DepartmentPasswordKey}): the same one for the same password during a
	 * call, so its master key is derived once.
	 */
	public static DepartmentPasswordKey getDepartmentPasswordKey(Department department, String plainDepartmentPassword) {
		return getDepartmentPasswordKey(department.getDepartmentPasswordSalt(), plainDepartmentPassword);
	}

	private static DepartmentPasswordKey getDepartmentPasswordKey(byte[] salt, String plainDepartmentPassword) {
		if (salt == null || plainDepartmentPassword == null) {
			return new DepartmentPasswordKey(plainDepartmentPassword, salt, null);
		}
		UserContext userContext = CoreUtil.getUserContext();
		DepartmentPasswordKey key = userContext.findDepartmentPasswordKey(plainDepartmentPassword, salt);
		if (key == null) {
			key = new DepartmentPasswordKey(plainDepartmentPassword, salt, null);
			userContext.addDepartmentPasswordKey(key);
		}
		return key;
	}

	private static DepartmentPasswordKey getDepartmentPasswordKey(Department department, DepartmentPasswordKey key) {
		if (Arrays.equals(key.getSalt(), department.getDepartmentPasswordSalt())) {
			return key;
		}
		return getDepartmentPasswordKey(department, key.getPlainPassword());
	}

	public static boolean checkDepartmentPassword(Department department, String plainDepartmentPassword) throws Exception {
		return checkDepartmentPassword(department, getDepartmentPasswordKey(department, plainDepartmentPassword));
	}

	public static boolean checkDepartmentPassword(Department department, DepartmentPasswordKey key) throws Exception {
		if (department.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			return MessageDigest.isEqual(createLegacyPBEKey(department.getDepartmentPasswordSalt(), key.getPlainPassword()).getEncoded(),
					department.getDepartmentPasswordHash());
		}
		checkCryptoVersion(department.getCryptoVersion());
		checkPasswordNotEmpty(key.getPlainPassword());
		return MessageDigest.isEqual(getDepartmentPasswordKey(department, key).getMasterKey().getVerifier(DEPARTMENT_PASSWORD_VERIFIER_PURPOSE),
				department.getDepartmentPasswordHash());
	}

	public static byte[] decryptDepartmentKey(Department department, String plainDepartmentPassword) throws Exception {
		return decryptDepartmentKey(department, getDepartmentPasswordKey(department, plainDepartmentPassword));
	}

	public static byte[] decryptDepartmentKey(Department department, DepartmentPasswordKey key) throws Exception {
		return decrypt(getDecryptionCipher(department.getKeyIv(),
				getDepartmentPasswordKey(department, key).getWrappingKey(department.getCryptoVersion(), DEPARTMENT_KEY_PURPOSE, department.getKeySalt())),
				department.getEncryptedKey());
	}

	/**
	 * A new department, or a new department password: a new salt, so everything the old password protects has to be
	 * encrypted again with the key returned ({@link #reEncryptPasswords}, and a private key of a former version).
	 */
	public static DepartmentPasswordKey encryptDepartmentKey(Department department, byte[] plainKey, String plainDepartmentPassword) throws Exception {
		DepartmentPasswordKey key = getDepartmentPasswordKey(createSalt(), plainDepartmentPassword);
		writeDepartmentKey(department, plainKey, key);
		return key;
	}

	/**
	 * The fields are set at the end, so an exception leaves the department as it was.
	 */
	private static void writeDepartmentKey(Department department, byte[] plainKey, DepartmentPasswordKey key) throws Exception {
		byte[] verifier = key.getMasterKey().getVerifier(DEPARTMENT_PASSWORD_VERIFIER_PURPOSE);
		byte[] salt = createSalt();
		Cipher cipher = getEncryptionCipher(key.getWrappingKey(CRYPTO_VERSION, DEPARTMENT_KEY_PURPOSE, salt));
		byte[] encryptedKey = encrypt(cipher, plainKey);
		department.setDepartmentPasswordSalt(key.getSalt());
		department.setDepartmentPasswordHash(verifier);
		department.setKeyIv(cipher.getIV());
		department.setKeySalt(salt);
		department.setEncryptedKey(encryptedKey);
		department.setCryptoVersion(CRYPTO_VERSION);
	}

	/**
	 * Stores the password check value and the department key of a legacy department in the current version. The
	 * department password salt stays, so what was stored in the current version for its users before stays readable.
	 *
	 * @return false if there was nothing to do
	 */
	public static boolean upgradeDepartment(Department department, DepartmentPasswordKey key) throws Exception {
		if (!isLegacy(department)) {
			return false;
		}
		key = getDepartmentPasswordKey(department, key);
		if (!checkDepartmentPassword(department, key)) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.CRYPTO_UPGRADE_DEPARTMENT_PASSWORD_WRONG, DefaultMessages.CRYPTO_UPGRADE_DEPARTMENT_PASSWORD_WRONG));
		}
		writeDepartmentKey(department, decryptDepartmentKey(department, key), key);
		return true;
	}

	// ---- private key ----

	/**
	 * For a private key of a former version only, see {@link #isLegacy(org.phoenixctms.ctsms.domain.KeyPair)}.
	 */
	public static byte[] decryptPrivateKey(org.phoenixctms.ctsms.domain.KeyPair keyPair, DepartmentPasswordKey key) throws Exception {
		return decrypt(getDecryptionCipher(keyPair.getPrivateKeyIv(),
				key.getWrappingKey(keyPair.getCryptoVersion(), DEPARTMENT_PRIVATE_KEY_PURPOSE, keyPair.getPrivateKeySalt())), keyPair.getEncryptedPrivateKey());
	}

	/**
	 * In the former version, for the department password: only until the user logs in, or between the steps of dbtool -ucv.
	 */
	public static void encryptPrivateKey(org.phoenixctms.ctsms.domain.KeyPair keyPair, byte[] plainPrivateKey, DepartmentPasswordKey key) throws Exception {
		setPrivateKey(keyPair, wrap(salt -> key.getWrappingKey(CRYPTO_VERSION_MASTER_KEY, DEPARTMENT_PRIVATE_KEY_PURPOSE, salt), plainPrivateKey), CRYPTO_VERSION_MASTER_KEY);
	}

	static byte[] decryptPrivateKey(org.phoenixctms.ctsms.domain.KeyPair keyPair, SigningKey key) throws Exception {
		if (keyPair.getCryptoVersion() != KEY_PAIR_CRYPTO_VERSION) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_CRYPTO_VERSION, DefaultMessages.UNSUPPORTED_CRYPTO_VERSION,
					new Object[] { Long.toString(keyPair.getCryptoVersion()) }));
		}
		return decrypt(getDecryptionCipher(keyPair.getPrivateKeyIv(), key.getPrivateKeyKey(keyPair.getPrivateKeySalt())), keyPair.getEncryptedPrivateKey());
	}

	static void encryptPrivateKey(org.phoenixctms.ctsms.domain.KeyPair keyPair, byte[] plainPrivateKey, SigningKey key) throws Exception {
		setPrivateKey(keyPair, wrap(key::getPrivateKeyKey, plainPrivateKey), KEY_PAIR_CRYPTO_VERSION);
	}

	private static void setPrivateKey(org.phoenixctms.ctsms.domain.KeyPair keyPair, byte[][] wrapped, long cryptoVersion) {
		keyPair.setPrivateKeySalt(wrapped[0]);
		keyPair.setPrivateKeyIv(wrapped[1]);
		keyPair.setEncryptedPrivateKey(wrapped[2]);
		keyPair.setCryptoVersion(cryptoVersion);
	}

	/**
	 * Verifying needs the public key only.
	 */
	public static void removePrivateKey(org.phoenixctms.ctsms.domain.KeyPair keyPair) {
		keyPair.setPrivateKeyIv(null);
		keyPair.setPrivateKeySalt(null);
		keyPair.setEncryptedPrivateKey(null);
	}

	// ---- user password ----

	/**
	 * Checks the password of a user.
	 *
	 * @return the keys the password opens, null if it is wrong
	 */
	public static PasswordKeys verifyPassword(Password lastPassword, String plainPassword) throws Exception {
		checkPasswordNotEmpty(plainPassword);
		if (lastPassword.getPasswordHashSalt() == null) {
			// a former password of crypto version 0, see clearFormerPassword
			return null;
		}
		byte[] verifier = DerivedKeyCache.getVerifier(lastPassword, plainPassword);
		PasswordKeys keys = DerivedKeyCache.get(lastPassword, verifier);
		if (keys != null) {
			return keys;
		}
		if (lastPassword.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			if (!MessageDigest.isEqual(createLegacyPBEKey(lastPassword.getPasswordHashSalt(), plainPassword).getEncoded(), lastPassword.getPasswordHash())) {
				return null;
			}
			// not kept: the password gets the current version right away
			return new PasswordKeys(lastPassword, verifier);
		}
		checkPasswordCryptoVersion(lastPassword.getCryptoVersion());
		keys = createPasswordKeys(lastPassword, verifier, deriveMasterKey(plainPassword, lastPassword.getPasswordHashSalt()));
		if (!isKeyOf(lastPassword, keys.getAccessKey(lastPassword, plainPassword))) {
			return null;
		}
		DerivedKeyCache.put(keys);
		return keys;
	}

	private static PasswordKeys createPasswordKeys(Password password, byte[] verifier, MasterKey derivedKey) throws Exception {
		PasswordKeys keys = new PasswordKeys(password, verifier);
		keys.setDerivedKey(derivedKey);
		return keys;
	}

	public static boolean checkPassword(Password lastPassword, String plainPassword) throws Exception {
		return verifyPassword(lastPassword, plainPassword) != null;
	}

	/**
	 * Whether a password that is wrong for the user's password is the one before it: what a session or a client from
	 * before a password change goes on presenting. A slow derivation, but only once: the answer is kept with the
	 * keys of the password before (see {@link #isKnownPreviousPassword}).
	 */
	public static boolean isPreviousPassword(Password lastPassword, String plainPassword) throws Exception {
		Password previousPassword = lastPassword != null ? lastPassword.getPreviousPassword() : null;
		if (previousPassword == null) {
			return false;
		}
		PasswordKeys keys = verifyPassword(previousPassword, plainPassword);
		if (keys == null) {
			return false;
		}
		keys.setRefusedBy(lastPassword);
		// also those of a legacy password, which are not kept otherwise
		DerivedKeyCache.put(keys);
		return true;
	}

	/**
	 * Whether the password was presented before, is the one before the user's password and was wrong for the user's
	 * password as it is stored now. No derivation, so the calls of an open session after a password change cost nothing.
	 */
	public static boolean isKnownPreviousPassword(Password lastPassword, String plainPassword) throws Exception {
		Password previousPassword = lastPassword != null ? lastPassword.getPreviousPassword() : null;
		if (previousPassword == null || plainPassword == null || plainPassword.length() == 0) {
			return false;
		}
		PasswordKeys keys = DerivedKeyCache.get(previousPassword, DerivedKeyCache.getVerifier(previousPassword, plainPassword));
		return keys != null && keys.isRefusedBy(lastPassword);
	}

	/**
	 * The keys of a password that is not checked here: those of an earlier check with the same password, if there are
	 * any.
	 */
	public static PasswordKeys getPasswordKeys(Password password, String plainPassword) throws Exception {
		checkPasswordNotEmpty(plainPassword);
		byte[] verifier = DerivedKeyCache.getVerifier(password, plainPassword);
		PasswordKeys keys = CoreUtil.getUserContext().peekPasswordKeys();
		if (keys != null && keys.matches(password) && keys.matches(verifier)) {
			return keys;
		}
		keys = DerivedKeyCache.get(password, verifier);
		return keys != null ? keys : new PasswordKeys(password, verifier);
	}

	public static String decryptDepartmentPassword(Password password, String plainPassword) throws Exception {
		return decryptDepartmentPasswordKey(password, plainPassword, getPasswordKeys(password, plainPassword), null).getPlainPassword();
	}

	/**
	 * The department password stored with a user password.
	 *
	 * @param department the department of the user, null if only the plain department password is needed
	 */
	static DepartmentPasswordKey decryptDepartmentPasswordKey(Password password, String plainPassword, PasswordKeys keys, Department department) throws Exception {
		byte[] departmentSalt = department != null ? department.getDepartmentPasswordSalt() : null;
		if (isCleared(password)) {
			// e.g. a call that was checked before the password change
			throw new IllegalArgumentException("password id " + password.getId() + " is not the password of the user any more");
		}
		if (password.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			return getDepartmentPasswordKey(departmentSalt, (String) deserializeValue(decrypt(getDecryptionCipher(password.getDepartmentPasswordIv(),
					createLegacyPBEKey(password.getDepartmentPasswordSalt(), plainPassword)), password.getEncryptedDepartmentPassword())));
		}
		checkPasswordCryptoVersion(password.getCryptoVersion());
		// the department password salt and the master key of the department password come with it, so a call needs no
		// second slow derivation:
		ByteBuffer plain = ByteBuffer.wrap(decrypt(getDecryptionCipher(password.getDepartmentPasswordIv(),
				keys.getAccessKey(password, plainPassword).getWrappingKey(PASSWORD_DEPARTMENT_PASSWORD_PURPOSE, password.getDepartmentPasswordSalt())),
				password.getEncryptedDepartmentPassword()));
		byte[] salt = new byte[plain.get() & 0xff];
		plain.get(salt);
		byte[] masterKey = new byte[MasterKey.LENGTH];
		plain.get(masterKey);
		byte[] plainDepartmentPassword = new byte[plain.remaining()];
		plain.get(plainDepartmentPassword);
		if (departmentSalt == null || Arrays.equals(salt, departmentSalt)) {
			return new DepartmentPasswordKey(new String(plainDepartmentPassword, StandardCharsets.UTF_8), salt, new MasterKey(masterKey));
		}
		// the department has another salt than the one this password was stored for:
		return getDepartmentPasswordKey(departmentSalt, new String(plainDepartmentPassword, StandardCharsets.UTF_8));
	}

	/**
	 * A value encrypted with a new salt: {salt, iv, cipher text}.
	 */
	private static byte[][] wrap(SecretKeyProvider keyProvider, byte[] plainText) throws Exception {
		byte[] salt = createSalt();
		Cipher cipher = getEncryptionCipher(keyProvider.getKey(salt));
		return new byte[][] { salt, cipher.getIV(), encrypt(cipher, plainText) };
	}

	private interface SecretKeyProvider {

		SecretKey getKey(byte[] salt) throws Exception;
	}

	private static byte[][] wrapDepartmentPassword(MasterKey accessKey, DepartmentPasswordKey key) throws Exception {
		if (key.getSalt() == null || key.getSalt().length > 255) {
			throw new IllegalArgumentException("department password salt required");
		}
		byte[] plainDepartmentPassword = key.getPlainPassword().getBytes(StandardCharsets.UTF_8);
		ByteBuffer plain = ByteBuffer.allocate(1 + key.getSalt().length + MasterKey.LENGTH + plainDepartmentPassword.length);
		plain.put((byte) key.getSalt().length);
		plain.put(key.getSalt());
		plain.put(key.getMasterKey().getEncoded());
		plain.put(plainDepartmentPassword);
		return wrap(salt -> accessKey.getWrappingKey(PASSWORD_DEPARTMENT_PASSWORD_PURPOSE, salt), plain.array());
	}

	private static void setDepartmentPassword(Password password, byte[][] wrapped) {
		password.setDepartmentPasswordSalt(wrapped[0]);
		password.setDepartmentPasswordIv(wrapped[1]);
		password.setEncryptedDepartmentPassword(wrapped[2]);
	}

	private static void setUserPassword(Password password, byte[][] wrapped) {
		password.setPasswordSalt(wrapped[0]);
		password.setPasswordIv(wrapped[1]);
		password.setEncryptedPassword(wrapped[2]);
	}

	private static void setOtpSecret(Password password, byte[][] wrapped) {
		password.setOtpSecretSalt(wrapped != null ? wrapped[0] : null);
		password.setOtpSecretIv(wrapped != null ? wrapped[1] : null);
		password.setEncryptedOtpSecret(wrapped != null ? wrapped[2] : null);
	}

	/**
	 * What is stored for the department of a user password: the password itself in the rows of crypto version 0, else the
	 * key of the row.
	 */
	private static byte[] decryptUserPassword(Password password, DepartmentPasswordKey key) throws Exception {
		checkPasswordCryptoVersion(password.getCryptoVersion());
		return decrypt(getDecryptionCipher(password.getPasswordIv(),
				key.getWrappingKey(password.getCryptoVersion() == CRYPTO_VERSION_LEGACY ? CRYPTO_VERSION_LEGACY : CRYPTO_VERSION_MASTER_KEY,
						DEPARTMENT_USER_PASSWORD_PURPOSE, password.getPasswordSalt())),
				password.getEncryptedPassword());
	}

	private static String decryptLegacyPassword(Password password, DepartmentPasswordKey key) throws Exception {
		return (String) deserializeValue(decryptUserPassword(password, key));
	}

	/**
	 * The key everything in the row hangs on, for who has the password of the user's department: the access key, in a row of a
	 * former version what the derivation gave.
	 */
	static MasterKey decryptStoredKey(Password password, DepartmentPasswordKey key) throws Exception {
		if (password.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_CRYPTO_VERSION, DefaultMessages.UNSUPPORTED_CRYPTO_VERSION,
					new Object[] { Long.toString(password.getCryptoVersion()) }));
		}
		byte[] plain = decryptUserPassword(password, key);
		// the rows of crypto version 1 hold the password after the key
		return new MasterKey(password.getCryptoVersion() == CRYPTO_VERSION_MASTER_KEY ? Arrays.copyOf(plain, MasterKey.LENGTH) : plain);
	}

	/**
	 * With the key, the department side (a department password change, the OTP check, a new JWT of a credential secret)
	 * needs neither the password nor a slow derivation.
	 */
	private static byte[][] wrapUserPassword(MasterKey accessKey, DepartmentPasswordKey key) throws Exception {
		return wrap(salt -> key.getWrappingKey(CRYPTO_VERSION_MASTER_KEY, DEPARTMENT_USER_PASSWORD_PURPOSE, salt), accessKey.getEncoded());
	}

	/**
	 * Whether what is stored for the department belongs to the password the user logs in with. Needs no slow derivation.
	 */
	public static boolean checkStoredPassword(Password password, DepartmentPasswordKey key) throws Exception {
		if (password.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			return checkPassword(password, decryptLegacyPassword(password, key));
		}
		return isKeyOf(password, decryptStoredKey(password, key));
	}

	public static String decryptOtpSecret(Password password, String plainPassword) throws Exception {
		if (password.getEncryptedOtpSecret() == null) {
			return null;
		}
		if (password.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			return decryptLegacyOtpSecret(password, plainPassword);
		}
		checkPasswordCryptoVersion(password.getCryptoVersion());
		return decryptOtpSecret(password, getPasswordKeys(password, plainPassword).getAccessKey(password, plainPassword));
	}

	/**
	 * The authenticator secret of a user's password, for who has the department password and not the user's.
	 */
	public static String decryptOtpSecret(Password password, DepartmentPasswordKey key) throws Exception {
		if (password.getEncryptedOtpSecret() == null) {
			return null;
		}
		if (password.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			return decryptLegacyOtpSecret(password, decryptLegacyPassword(password, key));
		}
		return decryptOtpSecret(password, decryptStoredKey(password, key));
	}

	private static String decryptLegacyOtpSecret(Password password, String plainPassword) throws Exception {
		return (String) deserializeValue(decrypt(getDecryptionCipher(password.getOtpSecretIv(), createLegacyPBEKey(password.getOtpSecretSalt(), plainPassword)),
				password.getEncryptedOtpSecret()));
	}

	private static String decryptOtpSecret(Password password, MasterKey accessKey) throws Exception {
		if (password.getEncryptedOtpSecret() == null) {
			return null;
		}
		return new String(decrypt(getDecryptionCipher(password.getOtpSecretIv(), accessKey.getWrappingKey(PASSWORD_OTP_SECRET_PURPOSE, password.getOtpSecretSalt())),
				password.getEncryptedOtpSecret()), StandardCharsets.UTF_8);
	}

	/**
	 * The authenticator secret of an existing password, encrypted with the password (null: none).
	 */
	public static void encryptOtpSecret(Password password, String plainPassword, String otpSecret) throws Exception {
		if (otpSecret == null) {
			setOtpSecret(password, null);
		} else if (password.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			// the row as a whole has one version
			setOtpSecret(password, wrap(salt -> createLegacyPBEKey(salt, plainPassword), CoreUtil.serialize(otpSecret)));
		} else {
			checkPasswordCryptoVersion(password.getCryptoVersion());
			setOtpSecret(password, wrapOtpSecret(getPasswordKeys(password, plainPassword).getAccessKey(password, plainPassword), otpSecret));
		}
	}

	private static byte[][] wrapOtpSecret(MasterKey accessKey, String otpSecret) throws Exception {
		if (otpSecret == null) {
			return null;
		}
		return wrap(salt -> accessKey.getWrappingKey(PASSWORD_OTP_SECRET_PURPOSE, salt), otpSecret.getBytes(StandardCharsets.UTF_8));
	}

	/**
	 * Stores a password in the current version: the value to check it, the department password for the user, the access key for
	 * the department and the authenticator secret (null: none).
	 *
	 * @return the key for the private key of the user and the seals of the key pairs, see {@link UserKeyPairs}
	 */
	public static SigningKey encryptPasswords(Password password, String plainPassword, DepartmentPasswordKey key, String otpSecret) throws Exception {
		byte[] salt = createSalt();
		MasterKey derivedKey = deriveMasterKey(plainPassword, salt);
		writePassword(password, salt, derivedKey, key, otpSecret, PASSWORD_CRYPTO_VERSION);
		return new RootKey(derivedKey).getSigningKey();
	}

	/**
	 * @param derivedKey    what the slow derivation of the password with the salt gives
	 * @param cryptoVersion tells the key of the row, see {@link #getRowKey}
	 */
	static void writePassword(Password password, byte[] salt, MasterKey derivedKey, DepartmentPasswordKey key, String otpSecret, long cryptoVersion) throws Exception {
		MasterKey rowKey = getRowKey(derivedKey, cryptoVersion);
		byte[] verifier = rowKey.getVerifier(PASSWORD_VERIFIER_PURPOSE);
		byte[][] departmentPassword = wrapDepartmentPassword(rowKey, key);
		byte[][] userPassword = wrapUserPassword(rowKey, key);
		byte[][] wrappedOtpSecret = wrapOtpSecret(rowKey, otpSecret);
		// set at the end, so an exception leaves the password as it was:
		password.setPasswordHashSalt(salt);
		password.setPasswordHash(verifier);
		setDepartmentPassword(password, departmentPassword);
		setUserPassword(password, userPassword);
		setOtpSecret(password, wrappedOtpSecret);
		password.setCryptoVersion(cryptoVersion);
		if (password.getTokenKey() == null) {
			password.setTokenKey(createTokenKey());
		}
	}

	/**
	 * The key everything in a password row hangs on.
	 */
	static MasterKey getRowKey(MasterKey derivedKey, long cryptoVersion) throws Exception {
		return cryptoVersion == PASSWORD_CRYPTO_VERSION_ACCESS_KEY ? new RootKey(derivedKey).getAccessKey() : derivedKey;
	}

	/**
	 * Stores a password of a former version, which was just checked, in the current one. The private key of the user has to be
	 * stored with it, see {@link UserKeyPairs#convert}. JWTs with the key of the former version end.
	 *
	 * @param keys what the check returned
	 * @return the keys of the password as it is stored now
	 */
	public static PasswordKeys upgradePassword(Password password, String plainPassword, PasswordKeys keys, DepartmentPasswordKey key) throws Exception {
		MasterKey derivedKey = upgradePassword(password, password.getCryptoVersion() == CRYPTO_VERSION_LEGACY ? null : keys.getAccessKey(password, plainPassword), plainPassword,
				key);
		keys = createPasswordKeys(password, DerivedKeyCache.getVerifier(password, plainPassword), derivedKey);
		DerivedKeyCache.put(keys);
		return keys;
	}

	/**
	 * Like {@link #upgradePassword(Password, String, PasswordKeys, DepartmentPasswordKey)}, for who has the department password
	 * and not the user's: a row of a former version still holds the password, or what the derivation gave.
	 *
	 * @return the key for the private key of the user. It cannot be had this way again
	 */
	public static SigningKey upgradePassword(Password password, DepartmentPasswordKey key) throws Exception {
		if (!isLegacy(password)) {
			throw new IllegalArgumentException("password id " + password.getId() + " is stored in the current crypto version");
		}
		boolean plain = password.getCryptoVersion() == CRYPTO_VERSION_LEGACY;
		return new RootKey(upgradePassword(password, plain ? null : decryptStoredKey(password, key), plain ? decryptLegacyPassword(password, key) : null, key)).getSigningKey();
	}

	/**
	 * @param derivedKey null for a password of crypto version 0: a slow derivation
	 */
	private static MasterKey upgradePassword(Password password, MasterKey derivedKey, String plainPassword, DepartmentPasswordKey key) throws Exception {
		byte[] salt = password.getPasswordHashSalt();
		String otpSecret;
		if (derivedKey == null) {
			otpSecret = password.getEncryptedOtpSecret() != null ? decryptLegacyOtpSecret(password, plainPassword) : null;
			salt = createSalt();
			derivedKey = deriveMasterKey(plainPassword, salt);
		} else {
			otpSecret = decryptOtpSecret(password, derivedKey);
		}
		writePassword(password, salt, derivedKey, key, otpSecret, PASSWORD_CRYPTO_VERSION);
		return derivedKey;
	}

	/**
	 * Stores a password of a user for another department password (a department password change, or the user's move to
	 * another department). Only a password of crypto version 0 needs a slow derivation: the others keep the value to check them
	 * and their authenticator secret. JWTs stay valid.
	 * <p>
	 * A row of a former version stays one: the current version needs the private key of the user stored with it, which is up
	 * to the login of the user (or dbtool -ucv).
	 *
	 * @return false if there was nothing to do
	 */
	public static boolean reEncryptPasswords(Password password, DepartmentPasswordKey oldKey, DepartmentPasswordKey newKey) throws Exception {
		if (oldKey.matches(newKey) || isCleared(password)) {
			// a former password holds nothing of the department, see clearFormerPassword
			return false;
		}
		if (password.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			String plainPassword = decryptLegacyPassword(password, oldKey);
			byte[] salt = createSalt();
			writePassword(password, salt, deriveMasterKey(plainPassword, salt), newKey,
					password.getEncryptedOtpSecret() != null ? decryptLegacyOtpSecret(password, plainPassword) : null, PASSWORD_CRYPTO_VERSION_KEY_ONLY);
			return true;
		}
		MasterKey rowKey = decryptStoredKey(password, oldKey);
		byte[][] departmentPassword = wrapDepartmentPassword(rowKey, newKey);
		setUserPassword(password, wrapUserPassword(rowKey, newKey));
		setDepartmentPassword(password, departmentPassword);
		if (password.getCryptoVersion() == CRYPTO_VERSION_MASTER_KEY) {
			// the password itself is gone
			password.setCryptoVersion(PASSWORD_CRYPTO_VERSION_KEY_ONLY);
		}
		if (password.getTokenKey() == null) {
			password.setTokenKey(createTokenKey());
		}
		return true;
	}

	/**
	 * Whether a password stored in the current version is what the department password opens: the value to check the
	 * password, the department password stored for the user and the authenticator secret all belong to the access key
	 * stored for the department. Needs no slow derivation. For the check after an upgrade.
	 */
	public static boolean isConsistent(Password password, DepartmentPasswordKey key) throws Exception {
		if (isLegacy(password)) {
			return false;
		}
		MasterKey accessKey = decryptStoredKey(password, key);
		if (!isKeyOf(password, accessKey)) {
			return false;
		}
		ByteBuffer plain = ByteBuffer.wrap(decrypt(getDecryptionCipher(password.getDepartmentPasswordIv(),
				accessKey.getWrappingKey(PASSWORD_DEPARTMENT_PASSWORD_PURPOSE, password.getDepartmentPasswordSalt())), password.getEncryptedDepartmentPassword()));
		byte[] salt = new byte[plain.get() & 0xff];
		plain.get(salt);
		byte[] departmentMasterKey = new byte[MasterKey.LENGTH];
		plain.get(departmentMasterKey);
		byte[] plainDepartmentPassword = new byte[plain.remaining()];
		plain.get(plainDepartmentPassword);
		if (!Arrays.equals(salt, key.getSalt()) || !MessageDigest.isEqual(departmentMasterKey, key.getMasterKey().getEncoded())
				|| !MessageDigest.isEqual(plainDepartmentPassword, key.getPlainPassword().getBytes(StandardCharsets.UTF_8))) {
			return false;
		}
		decryptOtpSecret(password, accessKey);
		return true;
	}

	/**
	 * How many slow derivations run at the same time (master_key_derivation_max_parallel).
	 */
	public static int getMasterKeyDerivationMaxParallel() {
		getMasterKeyDerivationPermits();
		return masterKeyDerivationMaxParallel;
	}

	// ---- password unlock ----

	/**
	 * The local password of a user who logs in at an OpenID provider, encrypted with the unlock key (see
	 * PasswordUnlocker). The key is random, so no slow derivation.
	 */
	public static void encryptUnlockPassword(PasswordUnlock unlock, String key, String plainPassword) throws Exception {
		byte[][] wrapped = wrap(salt -> getSymmetricKey(hkdf(key.getBytes(StandardCharsets.UTF_8), salt, PASSWORD_UNLOCK_PURPOSE, SYMMETRIC_KEY_LENGTH / 8)),
				plainPassword.getBytes(StandardCharsets.UTF_8));
		unlock.setSalt(wrapped[0]);
		unlock.setIv(wrapped[1]);
		unlock.setEncryptedPassword(wrapped[2]);
		unlock.setCryptoVersion(CRYPTO_VERSION);
	}

	public static String decryptUnlockPassword(PasswordUnlock unlock, String key) throws Exception {
		if (unlock.getCryptoVersion() == CRYPTO_VERSION_LEGACY) {
			return (String) deserializeValue(decrypt(getDecryptionCipher(unlock.getIv(), createLegacyPBEKey(unlock.getSalt(), key)), unlock.getEncryptedPassword()));
		}
		checkCryptoVersion(unlock.getCryptoVersion());
		return new String(decrypt(getDecryptionCipher(unlock.getIv(),
				getSymmetricKey(hkdf(key.getBytes(StandardCharsets.UTF_8), unlock.getSalt(), PASSWORD_UNLOCK_PURPOSE, SYMMETRIC_KEY_LENGTH / 8))),
				unlock.getEncryptedPassword()), StandardCharsets.UTF_8);
	}
	public static InputStream createDecryptionStream(byte[] iv, InputStream inputStream) throws Exception {
		return new CipherInputStream(inputStream, getDecryptionCipher(iv));
	}

	public static InputStream createDecryptionStream(byte[] iv, SecretKey departmentKey, InputStream inputStream) throws Exception {
		return new CipherInputStream(inputStream, getDecryptionCipher(iv, departmentKey));
	}

	/**
	 * For external files only, which stay AES-CBC: they are read as a stream, and AES-GCM gives out nothing before the
	 * whole file is read. The MD5 in the database tells a changed file.
	 */
	public static CipherStream createEncryptionStream(OutputStream outputStream) throws Exception {
		return createEncryptionStream(getDepartmentKey(), outputStream);
	}

	public static CipherStream createEncryptionStream(SecretKey departmentKey, OutputStream outputStream) throws Exception {
		return new CipherStream(outputStream, getStreamEncryptionCipher(departmentKey));
	}

	public static KeyPair createKeyPair() throws NoSuchAlgorithmException {
		KeyPairGenerator keyGen = KeyPairGenerator.getInstance(ASYMMETRIC_ALGORITHM);
		keyGen.initialize(ASYMMETRIC_KEY_LENGTH);
		return keyGen.genKeyPair();
	}

	public static SecretKeySpec createRandomKey() throws NoSuchAlgorithmException {
		KeyGenerator kgen = KeyGenerator.getInstance(SYMMETRIC_ALGORITHM);
		kgen.init(SYMMETRIC_KEY_LENGTH);
		return new SecretKeySpec(kgen.generateKey().getEncoded(), SYMMETRIC_ALGORITHM);
	}

	static byte[] createRandomBytes(int length) {
		byte[] result = new byte[length];
		RANDOM.nextBytes(result);
		return result;
	}

	public static byte[] createSalt() {
		byte[] salt = new byte[SALT_LENGTH];
		RANDOM.nextBytes(salt);
		return salt;
	}

	public static byte[] decrypt(byte[] iv, byte[] cipherText) throws Exception {
		return decrypt(getDecryptionCipher(iv), cipherText);
	}

	public static byte[] decrypt(byte[] iv, SecretKey departmentKey, byte[] cipherText) throws Exception {
		return decrypt(getDecryptionCipher(iv, departmentKey), cipherText);
	}

	private static byte[] decrypt(Cipher cipher, byte[] cipherText) throws ShortBufferException, IllegalBlockSizeException, BadPaddingException {
		// http://stackoverflow.com/questions/6181524/getting-nearly-double-the-length-when-reading-byte-from-postgres-with-jpa
		int ctLength = cipherText.length;
		byte[] plainText = new byte[cipher.getOutputSize(ctLength)];
		int ptLength = cipher.update(cipherText, 0, ctLength, plainText, 0);
		ptLength += cipher.doFinal(plainText, ptLength);
		return Arrays.copyOf(plainText, ptLength);
	}

	public static Object decryptValue(byte[] iv, byte[] encryptedValue) throws Exception {
		return deserializeValue(decrypt(iv, encryptedValue));
	}

	public static Object decryptValue(byte[] iv, SecretKey departmentKey, byte[] encryptedValue) throws Exception {
		return deserializeValue(decrypt(iv, departmentKey, encryptedValue));
	}

	/**
	 * Whether a value is stored in the AES-CBC format of before AES-GCM.
	 */
	public static boolean isLegacyValue(byte[] iv) {
		return iv != null && iv.length == LEGACY_VALUE_IV_LENGTH;
	}

	/**
	 * The types {@link #encryptValue} stores, nothing else is deserialized: a String (not a class to the filter), a Date
	 * or a byte array.
	 */
	private static ObjectInputFilter.Status checkValueClass(ObjectInputFilter.FilterInfo info) {
		Class<?> valueClass = info.serialClass();
		if (valueClass == null) {
			return ObjectInputFilter.Status.UNDECIDED;
		}
		return isValueClass(valueClass) ? ObjectInputFilter.Status.ALLOWED : ObjectInputFilter.Status.REJECTED;
	}

	private static boolean isValueClass(Class<?> valueClass) {
		return String.class.equals(valueClass) || Date.class.equals(valueClass) || byte[].class.equals(valueClass);
	}

	/**
	 * A value that could not be read again is refused when it is stored.
	 */
	private static byte[] serializeValue(Serializable value) throws IOException {
		if (value != null && !isValueClass(value.getClass())) {
			throw new IllegalArgumentException("unsupported type of an encrypted value: " + value.getClass().getName());
		}
		return CoreUtil.serialize(value);
	}

	public static Object deserializeValue(byte[] plainText) throws IOException, ClassNotFoundException {
		return CoreUtil.deserialize(plainText, CryptoUtil::checkValueClass);
	}

	public static CipherText encrypt(byte[] plainText) throws Exception {
		Cipher cipher = getEncryptionCipher();
		return new CipherText(cipher.getIV(), encrypt(cipher, plainText));
	}

	public static CipherText encrypt(SecretKey departmentKey, byte[] plainText) throws Exception {
		Cipher cipher = getEncryptionCipher(departmentKey);
		return new CipherText(cipher.getIV(), encrypt(cipher, plainText));
	}

	private static byte[] encrypt(Cipher cipher, byte[] plainText) throws ShortBufferException, IllegalBlockSizeException, BadPaddingException {
		byte[] cipherText = new byte[cipher.getOutputSize(plainText.length)];
		int ctLength = cipher.update(plainText, 0, plainText.length, cipherText, 0);
		ctLength += cipher.doFinal(cipherText, ctLength);
		return Arrays.copyOf(cipherText, ctLength);
	}

	public static CipherText encryptValue(Serializable value) throws Exception {
		return encrypt(serializeValue(value));
	}

	private static Cipher getDecryptionCipher(byte[] iv) throws Exception {
		return getDecryptionCipher(iv, getDepartmentKey());
	}

	private static Cipher getDecryptionCipher(byte[] iv, SecretKey key) throws Exception {
		if (iv.length == VALUE_IV_LENGTH) {
			Cipher cipher = Cipher.getInstance(SYMMETRIC_ALGORITHM_VALUE_MODE);
			cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(VALUE_TAG_LENGTH, iv));
			return cipher;
		}
		Cipher cipher = Cipher.getInstance(SYMMETRIC_ALGORITHM_MODE);
		IvParameterSpec spec = new IvParameterSpec(iv);
		cipher.init(Cipher.DECRYPT_MODE, key, spec);
		return cipher;
	}

	private static SecretKey getDepartmentKey() throws Exception {
		return CoreUtil.getUserContext().getDepartmentKey();
	}

	public static SecretKey getDepartmentKey(byte[] departmentKey) throws Exception {
		return getSymmetricKey(departmentKey);
	}

	static SecretKey getSymmetricKey(byte[] key) {
		return new SecretKeySpec(key, SYMMETRIC_ALGORITHM);
	}

	private static Cipher getEncryptionCipher() throws Exception {
		return getEncryptionCipher(getDepartmentKey());
	}

	/**
	 * For values in the database. The nonce is always a new random one: using one twice with a key breaks AES-GCM.
	 */
	private static Cipher getEncryptionCipher(SecretKey key) throws Exception {
		byte[] iv = new byte[VALUE_IV_LENGTH];
		RANDOM.nextBytes(iv);
		Cipher cipher = Cipher.getInstance(SYMMETRIC_ALGORITHM_VALUE_MODE);
		cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(VALUE_TAG_LENGTH, iv));
		return cipher;
	}

	private static Cipher getStreamEncryptionCipher(SecretKey key) throws Exception {
		Cipher cipher = Cipher.getInstance(SYMMETRIC_ALGORITHM_MODE);
		cipher.init(Cipher.ENCRYPT_MODE, key);
		return cipher;
	}

	private static byte[] getMD5Digest(byte[] data) throws NoSuchAlgorithmException {
		MessageDigest md5 = MessageDigest.getInstance("MD5");
		md5.update(data, 0, data.length);
		return md5.digest();
	}

	private static PrivateKey getPrivateKey() throws Exception {
		return CoreUtil.getUserContext().getPrivateKey();
	}

	public static PrivateKey getPrivateKey(byte[] privateKey) throws Exception {
		return KeyFactory.getInstance(ASYMMETRIC_ALGORITHM).generatePrivate(new PKCS8EncodedKeySpec(privateKey));
	}

	private static PublicKey getPublicKey() throws Exception {
		return CoreUtil.getUserContext().getPublicKey();
	}

	public static PublicKey getPublicKey(byte[] publicKey) throws Exception {
		return KeyFactory.getInstance(ASYMMETRIC_ALGORITHM).generatePublic(new X509EncodedKeySpec(publicKey));
	}

	private static CommonUtil.WordSubstringMatchMode getHashForSearchWordSubstringMatchMode() {
		return CommonUtil.WordSubstringMatchMode.fromString(
				Settings.getString(SettingCodes.HASH_FOR_SEARCH_WORD_SUBSTRING_MATCH_MODE, Bundle.SETTINGS,
						DefaultSettings.HASH_FOR_SEARCH_WORD_SUBSTRING_MATCH_MODE),
				CommonUtil.WordSubstringMatchMode.ANYWHERE);
	}

	private static List<String> getHashForSearchWordSubstrings(String text) {
		Integer minLength = Settings.getIntNullable(SettingCodes.HASH_FOR_SEARCH_WORD_SUBSTRING_MIN_LENGTH, Bundle.SETTINGS,
				DefaultSettings.HASH_FOR_SEARCH_WORD_SUBSTRING_MIN_LENGTH);
		return CommonUtil.generateWordSubstrings(text, minLength, getHashForSearchWordSubstringMatchMode(), isHashForSearchWordSubstringCaseInsensitive());
	}

	public static boolean isHashForSearchWordSubstringCaseInsensitive() {
		if (!Settings.getBoolean(SettingCodes.HASH_FOR_SEARCH_WORD_SUBSTRING_CASE_INSENSITIVE, Bundle.SETTINGS,
				DefaultSettings.HASH_FOR_SEARCH_WORD_SUBSTRING_CASE_INSENSITIVE)) {
			return false;
		}
		return Settings.getIntNullable(SettingCodes.HASH_FOR_SEARCH_WORD_SUBSTRING_MIN_LENGTH, Bundle.SETTINGS,
				DefaultSettings.HASH_FOR_SEARCH_WORD_SUBSTRING_MIN_LENGTH) != null;
	}

	public static List<String> getHashForSearchFilterTextVariants(String text) {
		ArrayList<String> variants = new ArrayList<String>();
		if (CommonUtil.isEmptyString(text)) {
			return variants;
		}
		variants.add(text);
		if (isHashForSearchWordSubstringCaseInsensitive()) {
			String lower = text.toLowerCase();
			if (!lower.equals(text)) {
				variants.add(lower);
			}
		}
		return variants;
	}

	/**
	 * Makes the tokens of a search hash: HMAC-SHA256 over the column and the serialized value, cut to 16 bytes. Its key
	 * comes from the department key, so a token tells nothing without it, not even that two columns have the same value.
	 */
	private static final class SearchTokenizer {

		private final Mac mac;
		private final byte[] column;

		private SearchTokenizer(SecretKey departmentKey, SearchHashColumn column) throws NoSuchAlgorithmException, InvalidKeyException {
			mac = Mac.getInstance(SEARCH_HASH_ALGORITHM);
			mac.init(new SecretKeySpec(hkdf(departmentKey.getEncoded(), null, SEARCH_HASH_PURPOSE, HKDF_HASH_LENGTH), SEARCH_HASH_ALGORITHM));
			this.column = column.getQualifiedName().getBytes(StandardCharsets.UTF_8);
		}

		private byte[] getSerializedToken(byte[] serialized) {
			mac.update(column);
			// ends the name of the column
			mac.update((byte) 0);
			return Arrays.copyOf(mac.doFinal(serialized), SearchHashColumn.TOKEN_LENGTH);
		}

		private byte[] getToken(Serializable value) throws IOException {
			return getSerializedToken(CoreUtil.serialize(value));
		}

		private byte[] getTextHash(String text) throws IOException {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			if (CommonUtil.isEmptyString(text)) {
				out.writeBytes(getToken(null));
			} else {
				// Leading block = token of the whole text, so EQ can use position(? in col) = 1
				byte[] exact = getToken(text);
				out.writeBytes(exact);
				Iterator<String> it = getHashForSearchWordSubstrings(text).iterator();
				while (it.hasNext()) {
					byte[] token = getToken(it.next());
					if (!Arrays.equals(token, exact)) {
						out.writeBytes(token);
					}
				}
			}
			return close(out);
		}

		private static byte[] close(ByteArrayOutputStream out) {
			out.writeBytes(SearchHashColumn.FORMAT_SUFFIX);
			return out.toByteArray();
		}

		private byte[] getHash(Object value, byte[] serialized) throws IOException {
			if (value instanceof String) {
				return getTextHash((String) value);
			}
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			out.writeBytes(getSerializedToken(serialized));
			return close(out);
		}
	}

	public static boolean isHashForSearch() {
		return Settings.getBoolean(SettingCodes.HASH_FOR_SEARCH, Bundle.SETTINGS, DefaultSettings.HASH_FOR_SEARCH);
	}

	/**
	 * Whether a search hash is one of before (AES-ECB of MD5 digests), see SearchHashColumn.getLegacySql.
	 */
	public static boolean isLegacySearchHash(byte[] hash) {
		return hash != null && hash.length % SearchHashColumn.TOKEN_LENGTH == 0;
	}

	/**
	 * The search hash to store with an encrypted value: the token of the value, for a text followed by those of its word
	 * substrings, and a byte for the format.
	 *
	 * @return null if there are no search hashes (hash_for_search)
	 */
	public static byte[] hashForSearch(SearchHashColumn column, Serializable value) throws Exception {
		return isHashForSearch() ? new SearchTokenizer(getDepartmentKey(), column).getHash(value, CoreUtil.serialize(value)) : null;
	}

	/**
	 * @param plainText the serialized value
	 */
	public static byte[] hashForSearch(SecretKey departmentKey, SearchHashColumn column, byte[] plainText) throws Exception {
		return isHashForSearch() ? new SearchTokenizer(departmentKey, column).getHash(deserializeValue(plainText), plainText) : null;
	}

	/**
	 * The token to search the hashes of a column for.
	 */
	public static byte[] hashForSearchFilter(SearchHashColumn column, Serializable value) throws Exception {
		return isHashForSearch() ? new SearchTokenizer(getDepartmentKey(), column).getToken(value) : null;
	}

	/**
	 * The token to search the hashes of before for, the same for all columns. They are stored again by dbtool -ucv, or when
	 * the value is saved.
	 */
	public static byte[] legacyHashForSearchFilter(Serializable value) throws Exception {
		if (isHashForSearch()) {
			Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");
			cipher.init(Cipher.ENCRYPT_MODE, getDepartmentKey());
			return cipher.doFinal(getMD5Digest(CoreUtil.serialize(value)));
		}
		return null;
	}

	public static byte[] verifyMD5(byte[] data, String md5) throws NoSuchAlgorithmException, IOException {
		if (!CommonUtil.getHex(getMD5Digest(data)).equalsIgnoreCase(md5)) {
			throw new IOException(L10nUtil.getMessage(MessageCodes.MD5_CHECK_FAILED, DefaultMessages.MD5_CHECK_FAILED));
		}
		return data;
	}

	private CryptoUtil() {
	}
	// Using PKCS #5 padding is a handy way to detect errors in the ciphertext. It is also useful when decrypting with a key other than the one with which a message was encrypted.
	// In either case, the final block of recovered plaintext will most likely not be what was encrypted. It is unlikely that random decryption errors will result in a correctly
	// formatted PKCS #5 padding block.
	// https://developer-content.emc.com/docs/rsashare/share_for_java/1.1/dev_guide/group__LEARNJCE__ENCDEC__SYM__PAD.html
}
