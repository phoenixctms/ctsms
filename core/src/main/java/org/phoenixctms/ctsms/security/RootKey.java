package org.phoenixctms.ctsms.security;

/**
 * The result of the slow derivation of a user's password: stored nowhere. It gives two keys by HKDF, neither of which gives
 * the other one or the root key:
 * <ul>
 * <li>the access key ({@link MasterKey}) opens what the site may open too: it is stored for the site
 * (Password.encryptedPassword) and carried in JWTs</li>
 * <li>the {@link SigningKey} opens the private key of the user and seals the key pairs: only who knows the password has it</li>
 * </ul>
 */
final class RootKey {

	private static final String ACCESS_KEY_PURPOSE = "ctsms password access key";
	private static final String SIGNING_KEY_PURPOSE = "ctsms password signing key";
	private final byte[] key;

	RootKey(MasterKey derivedKey) {
		key = derivedKey.getEncoded();
	}

	MasterKey getAccessKey() throws Exception {
		return new MasterKey(CryptoUtil.hkdf(key, null, ACCESS_KEY_PURPOSE, MasterKey.LENGTH));
	}

	SigningKey getSigningKey() throws Exception {
		return new SigningKey(CryptoUtil.hkdf(key, null, SIGNING_KEY_PURPOSE, SigningKey.LENGTH));
	}
}
