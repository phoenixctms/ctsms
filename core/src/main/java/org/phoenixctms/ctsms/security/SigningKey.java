package org.phoenixctms.ctsms.security;

import java.util.Arrays;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

/**
 * The key only the password of a user gives (see {@link RootKey}), never stored and in no JWT: it encrypts the private key of the
 * user, and seals the user's key pairs (see {@link UserKeyPairs}).
 */
public final class SigningKey {

	static final int LENGTH = 32;
	private static final String PRIVATE_KEY_PURPOSE = "ctsms user private key";
	private static final String SEAL_PURPOSE = "ctsms user key pair seal";
	private static final String SEAL_ALGORITHM = "HmacSHA256";
	private final byte[] key;

	SigningKey(byte[] key) {
		if (key == null || key.length != LENGTH) {
			throw new IllegalArgumentException("signing key of " + LENGTH + " bytes required");
		}
		this.key = Arrays.copyOf(key, key.length);
	}

	/**
	 * The key that encrypts the private key.
	 *
	 * @param salt the salt stored with it
	 */
	SecretKey getPrivateKeyKey(byte[] salt) throws Exception {
		return CryptoUtil.getSymmetricKey(CryptoUtil.hkdf(key, salt, PRIVATE_KEY_PURPOSE, CryptoUtil.SYMMETRIC_KEY_LENGTH / 8));
	}

	byte[] seal(byte[] text) throws Exception {
		Mac mac = Mac.getInstance(SEAL_ALGORITHM);
		mac.init(new SecretKeySpec(CryptoUtil.hkdf(key, null, SEAL_PURPOSE, LENGTH), SEAL_ALGORITHM));
		return mac.doFinal(text);
	}
}
