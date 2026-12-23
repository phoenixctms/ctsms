package org.phoenixctms.ctsms.security;

import java.util.Arrays;

import javax.crypto.SecretKey;

/**
 * The key everything stored under a password hangs on: each value uses a key derived from it by HKDF, which costs nothing. Of a
 * department password it is the result of the slow derivation (see {@link CryptoUtil#deriveMasterKey}), of a user password
 * the access key (see {@link RootKey}). Up to crypto version 2 of a password row it was the result of the derivation too.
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
