package org.phoenixctms.ctsms.security;

import java.util.Arrays;

import javax.crypto.SecretKey;

/**
 * A department password as the key of what it protects: the department key, the private keys and the passwords of the
 * department's users. It belongs to the department password salt it was created for, so take it before the department
 * gets a new password (see {@link CryptoUtil#getDepartmentPasswordKey}). The master key is derived on first use and
 * kept, so the slow derivation runs once however many values are read or written.
 */
public final class DepartmentPasswordKey {

	private final String plainPassword;
	private final byte[] salt;
	private MasterKey masterKey;

	DepartmentPasswordKey(String plainPassword, byte[] salt, MasterKey masterKey) {
		this.plainPassword = plainPassword;
		this.salt = salt;
		this.masterKey = masterKey;
	}

	public String getPlainPassword() {
		return plainPassword;
	}

	byte[] getSalt() {
		return salt;
	}

	synchronized MasterKey getMasterKey() throws Exception {
		if (masterKey == null) {
			masterKey = CryptoUtil.deriveMasterKey(plainPassword, salt);
		}
		return masterKey;
	}

	/**
	 * The key of a value stored in the given version.
	 */
	SecretKey getWrappingKey(long cryptoVersion, String purpose, byte[] salt) throws Exception {
		if (cryptoVersion == CryptoUtil.CRYPTO_VERSION_LEGACY) {
			return CryptoUtil.createLegacyPBEKey(salt, plainPassword);
		}
		CryptoUtil.checkCryptoVersion(cryptoVersion);
		return getMasterKey().getWrappingKey(purpose, salt);
	}

	public boolean matches(String plainPassword, byte[] salt) {
		return plainPassword != null && this.salt != null && Arrays.equals(this.salt, salt) && CryptoUtil.isEqual(this.plainPassword, plainPassword);
	}

	public boolean matches(DepartmentPasswordKey other) {
		return other != null && matches(other.plainPassword, other.salt);
	}
}
