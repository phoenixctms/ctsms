package org.phoenixctms.ctsms.security;

import java.util.Arrays;

import javax.crypto.SecretKey;

/**
 * The result of the one slow derivation of a password (see {@link CryptoUtil#deriveMasterKey}). Everything the password
 * protects uses a key derived from it by HKDF, which costs nothing.
 */
final class MasterKey {

	static final int LENGTH = 32;
	private final byte[] key;

	MasterKey(byte[] key) {
		if (key == null || key.length != LENGTH) {
			throw new IllegalArgumentException("master key of " + LENGTH + " bytes required");
		}
		this.key = key;
	}

	byte[] getEncoded() {
		return Arrays.copyOf(key, key.length);
	}

	/**
	 * The value stored to check the password.
	 */
	byte[] getVerifier(String purpose) throws Exception {
		return CryptoUtil.hkdf(key, null, purpose, CryptoUtil.VERIFIER_LENGTH);
	}

	/**
	 * The key that encrypts one stored value.
	 *
	 * @param salt the salt stored with the value
	 */
	SecretKey getWrappingKey(String purpose, byte[] salt) throws Exception {
		return CryptoUtil.getSymmetricKey(CryptoUtil.hkdf(key, salt, purpose, CryptoUtil.SYMMETRIC_KEY_LENGTH / 8));
	}
}
