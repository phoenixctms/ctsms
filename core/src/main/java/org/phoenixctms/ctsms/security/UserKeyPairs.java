package org.phoenixctms.ctsms.security;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.interfaces.RSAKey;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import org.phoenixctms.ctsms.Search;
import org.phoenixctms.ctsms.SearchParameter;
import org.phoenixctms.ctsms.domain.KeyPair;
import org.phoenixctms.ctsms.domain.KeyPairDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.SignatureDao;
import org.phoenixctms.ctsms.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The key pairs of a user: User.keyPair is the current one, an earlier one keeps its public key to verify the signatures made
 * with it.
 * <p>
 * Only the password of the user opens the private key. The public keys are not encrypted: who can write to the database could
 * swap one. So every key pair has a seal (KeyPair.userSeal) made with a key only the password gives, see {@link SigningKey}. It is
 * checked when the user logs in with the password, and by nobody else: a signature is valid or not without it.
 * <p>
 * The callers that write hold the lock of the user.
 */
public final class UserKeyPairs {

	private final static Logger logger = LoggerFactory.getLogger(UserKeyPairs.class);
	private static final String SEAL_TEXT = "ctsms key pair 1";

	private interface PrivateKeyWriter {

		void write(KeyPair keyPair, byte[] plainPrivateKey) throws Exception;
	}

	/**
	 * All key pairs of the user as they are in the database, the oldest first.
	 */
	public static List<KeyPair> load(User user, KeyPairDao keyPairDao) {
		ArrayList<KeyPair> result = new ArrayList<KeyPair>();
		// saves the pending changes first
		Iterator it = keyPairDao.search(new Search(new SearchParameter[] {
				new SearchParameter("owner.id", user.getId(), SearchParameter.EQUAL_COMPARATOR) })).iterator();
		while (it.hasNext()) {
			KeyPair keyPair = (KeyPair) it.next();
			// not a cached one
			keyPairDao.refresh(keyPair);
			result.add(keyPair);
		}
		Collections.sort(result, Comparator.comparing(KeyPair::getId));
		return result;
	}

	/**
	 * What must not be changed of a key pair.
	 */
	private static byte[] getSealedText(KeyPair keyPair) throws IOException {
		ByteArrayOutputStream result = new ByteArrayOutputStream();
		DataOutputStream out = new DataOutputStream(result);
		out.writeUTF(SEAL_TEXT);
		out.writeLong(keyPair.getId());
		out.writeLong(keyPair.getOwner().getId());
		out.writeUTF(keyPair.getAlgorithm().name());
		String createdTimestamp = SignedContent.toTimestampText(keyPair.getCreatedTimestamp());
		out.writeUTF(createdTimestamp != null ? createdTimestamp : "");
		out.writeInt(keyPair.getPublicKey().length);
		out.write(keyPair.getPublicKey());
		return result.toByteArray();
	}

	static boolean isSealed(KeyPair keyPair, SigningKey signingKey) throws Exception {
		return keyPair.getUserSeal() != null && MessageDigest.isEqual(signingKey.seal(getSealedText(keyPair)), keyPair.getUserSeal());
	}

	private static void seal(KeyPair keyPair, SigningKey signingKey, KeyPairDao keyPairDao) throws Exception {
		keyPair.setUserSeal(signingKey.seal(getSealedText(keyPair)));
		keyPairDao.update(keyPair);
	}

	private static void sealAll(User user, SigningKey signingKey, KeyPairDao keyPairDao) throws Exception {
		Iterator<KeyPair> it = load(user, keyPairDao).iterator();
		while (it.hasNext()) {
			seal(it.next(), signingKey, keyPairDao);
		}
	}

	/**
	 * Makes a new current key pair, the one before keeps its public key only.
	 *
	 * @param user stored already: the key pair refers to its owner
	 */
	private static KeyPair replace(User user, PrivateKeyWriter privateKeyWriter, Timestamp now, KeyPairDao keyPairDao) throws Exception {
		KeyPair oldKeyPair = user.getKeyPair();
		java.security.KeyPair keys = CryptoUtil.createKeyPair();
		KeyPair keyPair = KeyPair.Factory.newInstance();
		keyPair.setAlgorithm(CryptoUtil.KEY_PAIR_ALGORITHM);
		keyPair.setCreatedTimestamp(now);
		keyPair.setPublicKey(keys.getPublic().getEncoded());
		privateKeyWriter.write(keyPair, keys.getPrivate().getEncoded());
		keyPair.setOwner(user);
		keyPair = keyPairDao.create(keyPair);
		user.setKeyPair(keyPair);
		keyPair.setUser(user);
		if (oldKeyPair != null) {
			oldKeyPair.setUser(null);
			CryptoUtil.removePrivateKey(oldKeyPair);
			keyPairDao.update(oldKeyPair);
		}
		return keyPair;
	}

	/**
	 * A new key pair in the former version, for dbtool -ucv: it signs again with the department password before the key pairs are
	 * converted.
	 */
	public static void replaceLegacy(User user, DepartmentPasswordKey departmentPasswordKey, Timestamp now, KeyPairDao keyPairDao) throws Exception {
		replace(user, (keyPair, plainPrivateKey) -> CryptoUtil.encryptPrivateKey(keyPair, plainPrivateKey, departmentPasswordKey), now, keyPairDao);
	}

	/**
	 * A new key pair for a user whose sealed current one has an outdated algorithm.
	 */
	static void replaceOutdated(User user, SigningKey signingKey, Timestamp now, KeyPairDao keyPairDao) throws Exception {
		seal(replace(user, (keyPair, plainPrivateKey) -> CryptoUtil.encryptPrivateKey(keyPair, plainPrivateKey, signingKey), now, keyPairDao), signingKey, keyPairDao);
	}

	/**
	 * A new key pair for a user whose password is new and the one before not known (the first password, or set by an admin): the
	 * private key is lost with the password before. The earlier key pairs are sealed as they are now.
	 *
	 * @return the earlier key pairs
	 */
	public static List<KeyPair> renew(User user, SigningKey signingKey, Timestamp now, KeyPairDao keyPairDao) throws Exception {
		KeyPair current = replace(user, (keyPair, plainPrivateKey) -> CryptoUtil.encryptPrivateKey(keyPair, plainPrivateKey, signingKey), now, keyPairDao);
		sealAll(user, signingKey, keyPairDao);
		List<KeyPair> result = load(user, keyPairDao);
		result.remove(current);
		return result;
	}

	/**
	 * Together with the last password of the user, when that is stored in the current version: the private key the department
	 * password opens is encrypted with the signing key, and all key pairs are sealed as they are now. The user gets a new key
	 * pair if there is none that can be used.
	 */
	public static void convert(User user, DepartmentPasswordKey departmentPasswordKey, SigningKey signingKey, Timestamp now, KeyPairDao keyPairDao) throws Exception {
		KeyPair keyPair = user.getKeyPair();
		byte[] plainPrivateKey = null;
		if (keyPair != null) {
			keyPairDao.refresh(keyPair);
			if (!CryptoUtil.isOutdated(keyPair) && CryptoUtil.isLegacy(keyPair)) {
				try {
					byte[] decrypted = CryptoUtil.decryptPrivateKey(keyPair, departmentPasswordKey);
					CryptoUtil.getPrivateKey(decrypted);
					plainPrivateKey = decrypted;
				} catch (Exception e) {
					logger.warn("the department password does not open the private key of user {}, a new key pair is made: {}", user.getName(), e.toString());
				}
			}
		}
		if (plainPrivateKey != null) {
			CryptoUtil.encryptPrivateKey(keyPair, plainPrivateKey, signingKey);
			keyPairDao.update(keyPair);
		} else {
			replace(user, (newKeyPair, newPrivateKey) -> CryptoUtil.encryptPrivateKey(newKeyPair, newPrivateKey, signingKey), now, keyPairDao);
		}
		sealAll(user, signingKey, keyPairDao);
	}

	/**
	 * Whether the signing key opens the private key, that belongs to the public key, and all seals are valid. For the check
	 * after an upgrade.
	 */
	public static boolean isConsistent(User user, SigningKey signingKey, KeyPairDao keyPairDao) throws Exception {
		Iterator<KeyPair> it = load(user, keyPairDao).iterator();
		while (it.hasNext()) {
			if (!isSealed(it.next(), signingKey)) {
				return false;
			}
		}
		KeyPair keyPair = user.getKeyPair();
		return ((RSAKey) CryptoUtil.getPrivateKey(CryptoUtil.decryptPrivateKey(keyPair, signingKey))).getModulus()
				.equals(((RSAKey) CryptoUtil.getPublicKey(keyPair.getPublicKey())).getModulus());
	}

	/**
	 * After a password change with the password before. A key pair without a valid seal does not get one: it is reported at the
	 * next login too.
	 *
	 * @param lastPassword     the password before
	 * @param lastPasswordKeys what its check returned
	 */
	public static void changePassword(User user, Password lastPassword, PasswordKeys lastPasswordKeys, SigningKey signingKey, DepartmentPasswordKey departmentPasswordKey,
			Timestamp now, KeyPairDao keyPairDao) throws Exception {
		if (CryptoUtil.isLegacy(lastPassword)) {
			// it could not be stored in the current version at the login
			convert(user, departmentPasswordKey, signingKey, now, keyPairDao);
			return;
		}
		SigningKey lastSigningKey = lastPasswordKeys.getSigningKey(lastPassword, null);
		Iterator<KeyPair> it = load(user, keyPairDao).iterator();
		while (it.hasNext()) {
			KeyPair keyPair = it.next();
			if (keyPair.equals(user.getKeyPair()) && keyPair.getEncryptedPrivateKey() != null && !CryptoUtil.isLegacy(keyPair)) {
				try {
					CryptoUtil.encryptPrivateKey(keyPair, CryptoUtil.decryptPrivateKey(keyPair, lastSigningKey), signingKey);
					keyPairDao.update(keyPair);
				} catch (Exception e) {
					logger.error("the password of user " + user.getName() + " does not open the private key, the user cannot sign", e);
				}
			}
			if (isSealed(keyPair, lastSigningKey)) {
				seal(keyPair, signingKey, keyPairDao);
			}
		}
	}

	/**
	 * Whether the key pairs are the ones the user sealed, and all signatures in the user's name are made with one of them.
	 *
	 * @return what is wrong, for the journal; empty if nothing is
	 */
	static List<String> check(User user, SigningKey signingKey, KeyPairDao keyPairDao, SignatureDao signatureDao) throws Exception {
		ArrayList<String> result = new ArrayList<String>();
		List<KeyPair> keyPairs = load(user, keyPairDao);
		Iterator<KeyPair> it = keyPairs.iterator();
		while (it.hasNext()) {
			KeyPair keyPair = it.next();
			if (!isSealed(keyPair, signingKey)) {
				result.add("no valid seal: " + toString(keyPair));
			} else if (CryptoUtil.isLegacy(keyPair)) {
				result.add("private key not stored for the password of the user: " + toString(keyPair));
			}
		}
		if (user.getKeyPair() != null && !keyPairs.contains(user.getKeyPair())) {
			result.add("current key pair of another user: " + toString(user.getKeyPair()));
		}
		long signatures = signatureDao.getForeignKeyPairCount(user.getId());
		if (signatures > 0l) {
			result.add("signatures made with a key pair of another user: " + signatures);
		}
		return result;
	}

	/**
	 * For the journal: the fingerprint tells whether it is still the same public key.
	 */
	private static String toString(KeyPair keyPair) throws Exception {
		return "key pair id " + keyPair.getId() + ", " + keyPair.getAlgorithm().name() + ", created " + SignedContent.toTimestampText(keyPair.getCreatedTimestamp())
				+ ", SHA-256 of the public key " + SignedContent.toHex(MessageDigest.getInstance("SHA-256").digest(keyPair.getPublicKey()));
	}

	public static String toString(List<KeyPair> keyPairs) throws Exception {
		StringBuilder result = new StringBuilder();
		Iterator<KeyPair> it = keyPairs.iterator();
		while (it.hasNext()) {
			result.append(result.length() > 0 ? "\n" : "").append(toString(it.next()));
		}
		return result.toString();
	}

	/**
	 * Removes the current and the earlier key pairs of a user to be deleted, or of one who never had a password.
	 */
	public static void remove(User user, KeyPairDao keyPairDao) throws Exception {
		user.setKeyPair(null);
		Iterator<KeyPair> it = load(user, keyPairDao).iterator();
		while (it.hasNext()) {
			keyPairDao.remove(it.next());
		}
	}

	private UserKeyPairs() {
	}
}
