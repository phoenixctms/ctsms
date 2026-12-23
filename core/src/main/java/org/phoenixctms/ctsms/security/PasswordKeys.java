package org.phoenixctms.ctsms.security;

import java.security.MessageDigest;
import java.security.PrivateKey;
import java.util.Arrays;

import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.KeyPair;
import org.phoenixctms.ctsms.domain.Password;

/**
 * What a user password opens, derived once: the access key and the signing key of the password, the department password, the
 * department key and the private key of the user. Kept per password in the {@link DerivedKeyCache}, so the calls after the first one of
 * a session cost one HMAC. It holds no plain user password; the verifier tells that a call presents the same password
 * again (null if the keys come from a JWT, those are not cached), and the copies of the row's salt and iv tell that the row was not written since.
 */
public final class PasswordKeys {

	private final Long passwordId;
	private final Long userId;
	private final Long departmentId;
	private final long cryptoVersion;
	private final byte[] verifier;
	private final byte[] passwordHashSalt;
	private final byte[] departmentPasswordIv;
	private MasterKey accessKey;
	private SigningKey signingKey;
	private volatile long lastAccess;
	private DepartmentPasswordKey departmentPasswordKey;
	private Long departmentKeyDepartmentId;
	private SecretKey departmentKey;
	private Long privateKeyKeyPairId;
	private PrivateKey privateKey;
	private Long refusedByPasswordId;
	private byte[] refusedByPasswordHashSalt;

	/**
	 * For a legacy password, and for a password that was not checked: the keys are derived on first use.
	 */
	PasswordKeys(Password password, byte[] verifier) {
		this(password, verifier, null, null);
	}

	/**
	 * @param signingKey null if the keys come from a JWT
	 */
	PasswordKeys(Password password, byte[] verifier, MasterKey accessKey, SigningKey signingKey) {
		passwordId = password.getId();
		userId = password.getUser() != null ? password.getUser().getId() : null;
		departmentId = password.getUser() != null && password.getUser().getDepartment() != null ? password.getUser().getDepartment().getId() : null;
		cryptoVersion = password.getCryptoVersion();
		this.verifier = verifier;
		passwordHashSalt = password.getPasswordHashSalt();
		departmentPasswordIv = password.getDepartmentPasswordIv();
		this.accessKey = accessKey;
		this.signingKey = signingKey;
		lastAccess = System.currentTimeMillis();
	}

	Long getPasswordId() {
		return passwordId;
	}

	Long getUserId() {
		return userId;
	}

	Long getDepartmentId() {
		return departmentId;
	}

	long getLastAccess() {
		return lastAccess;
	}

	void touch(long now) {
		lastAccess = now;
	}

	/**
	 * The password row is the one the keys were derived from, as it was then.
	 */
	boolean matches(Password password) {
		return passwordId != null && passwordId.equals(password.getId()) && cryptoVersion == password.getCryptoVersion()
				&& Arrays.equals(passwordHashSalt, password.getPasswordHashSalt()) && Arrays.equals(departmentPasswordIv, password.getDepartmentPasswordIv());
	}

	boolean matches(byte[] verifier) {
		return MessageDigest.isEqual(this.verifier, verifier);
	}

	/**
	 * The plain password of these keys was checked against a later password of the user and is not that one.
	 */
	synchronized void setRefusedBy(Password laterPassword) {
		refusedByPasswordId = laterPassword.getId();
		refusedByPasswordHashSalt = laterPassword.getPasswordHashSalt();
	}

	/**
	 * Whether the later password is still the row the plain password of these keys was refused by.
	 */
	synchronized boolean isRefusedBy(Password laterPassword) {
		return refusedByPasswordId != null && refusedByPasswordId.equals(laterPassword.getId())
				&& Arrays.equals(refusedByPasswordHashSalt, laterPassword.getPasswordHashSalt());
	}

	/**
	 * Takes the keys what the slow derivation of the password gives has for its row.
	 */
	synchronized void setDerivedKey(MasterKey derivedKey) throws Exception {
		accessKey = CryptoUtil.getRowKey(derivedKey, cryptoVersion);
		signingKey = cryptoVersion == CryptoUtil.PASSWORD_CRYPTO_VERSION ? new RootKey(derivedKey).getSigningKey() : null;
	}

	/**
	 * The key everything in the row hangs on: the access key, for a row of a former version what the derivation gives.
	 */
	synchronized MasterKey getAccessKey(Password password, String plainPassword) throws Exception {
		if (accessKey == null) {
			setDerivedKey(CryptoUtil.deriveMasterKey(plainPassword, password.getPasswordHashSalt()));
		}
		return accessKey;
	}

	/**
	 * The key for the private key of the user and the seals of the key pairs. Null if the keys come from a JWT, and for a row of
	 * a former version: its private key is stored for the department.
	 */
	synchronized SigningKey getSigningKey(Password password, String plainPassword) throws Exception {
		if (signingKey == null && plainPassword != null && !CryptoUtil.isLegacy(password)) {
			setDerivedKey(CryptoUtil.deriveMasterKey(plainPassword, password.getPasswordHashSalt()));
		}
		return signingKey;
	}

	/**
	 * The password of the user's department, stored with the user's password.
	 */
	public synchronized DepartmentPasswordKey getDepartmentPasswordKey(Password password, String plainPassword, Department department) throws Exception {
		if (departmentPasswordKey == null || !Arrays.equals(departmentPasswordKey.getSalt(), department.getDepartmentPasswordSalt())) {
			departmentPasswordKey = CryptoUtil.decryptDepartmentPasswordKey(password, plainPassword, this, department);
		}
		return departmentPasswordKey;
	}

	public synchronized SecretKey getDepartmentKey(Password password, String plainPassword, Department department) throws Exception {
		if (departmentKey == null || !department.getId().equals(departmentKeyDepartmentId)) {
			departmentKey = CryptoUtil.getDepartmentKey(CryptoUtil.decryptDepartmentKey(department, getDepartmentPasswordKey(password, plainPassword, department)));
			departmentKeyDepartmentId = department.getId();
		}
		return departmentKey;
	}

	/**
	 * Only a private key of a former version is opened by the department password.
	 */
	public synchronized PrivateKey getPrivateKey(Password password, String plainPassword, Department department, KeyPair keyPair) throws Exception {
		if (privateKey == null || !keyPair.getId().equals(privateKeyKeyPairId)) {
			byte[] plainPrivateKey;
			if (CryptoUtil.isLegacy(keyPair)) {
				plainPrivateKey = CryptoUtil.decryptPrivateKey(keyPair, getDepartmentPasswordKey(password, plainPassword, department));
			} else {
				SigningKey key = getSigningKey(password, plainPassword);
				if (key == null) {
					throw new IllegalStateException("only the password opens the private key");
				}
				plainPrivateKey = CryptoUtil.decryptPrivateKey(keyPair, key);
			}
			privateKey = CryptoUtil.getPrivateKey(plainPrivateKey);
			privateKeyKeyPairId = keyPair.getId();
		}
		return privateKey;
	}
}
