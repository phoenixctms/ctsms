package org.phoenixctms.ctsms.security;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordUnlock;
import org.phoenixctms.ctsms.domain.PasswordUnlockDao;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;

/**
 * Users who log in at an OpenID provider type their local password only once: it is stored encrypted with an unlock key,
 * which is a cookie of the browser or a claim of the provider. Only a hash of the key is stored, so neither the database
 * nor the key alone reveals the password. A new local password makes the stored ones worthless.
 */
public class PasswordUnlocker {

	private static final long MILLIS_PER_DAY = 24l * 60l * 60l * 1000l;
	// browsers per user
	private static final int MAX_UNLOCKS = 10;

	private static long getDays() {
		return Settings.getLong(SettingCodes.PASSWORD_UNLOCK_DAYS, Bundle.SETTINGS, DefaultSettings.PASSWORD_UNLOCK_DAYS);
	}

	/**
	 * With the user id, so the same (misconfigured) claim value of two users is no conflict.
	 */
	private static String hashKey(Password password, String key) {
		return TrustedDeviceUtil.hashToken(password.getUser().getId() + ":" + key);
	}

	private static boolean isExpired(PasswordUnlock unlock, Timestamp now) {
		Timestamp used = unlock.getLastUsed() != null ? unlock.getLastUsed() : unlock.getCreated();
		return now.getTime() >= used.getTime() + getDays() * MILLIS_PER_DAY;
	}

	public static void remove(Collection<PasswordUnlock> unlocks, PasswordUnlockDao passwordUnlockDao) {
		Iterator<PasswordUnlock> it = new ArrayList<PasswordUnlock>(unlocks).iterator();
		while (it.hasNext()) {
			PasswordUnlock unlock = it.next();
			ServiceUtil.removeFromInverseCollection(unlock.getPassword().getPasswordUnlocks(), unlock);
			unlock.setPassword(null);
			passwordUnlockDao.remove(unlock);
		}
	}

	private PasswordUnlockDao passwordUnlockDao;

	/**
	 * The local password stored with the key, null if there is none (any more).
	 */
	public String unlock(Password lastPassword, String key, Timestamp now) throws Exception {
		if (CommonUtil.isEmptyString(key)) {
			return null;
		}
		PasswordUnlock unlock = passwordUnlockDao.searchUniqueKeyHash(hashKey(lastPassword, key));
		if (unlock == null || !lastPassword.equals(unlock.getPassword()) || isExpired(unlock, now)) {
			return null;
		}
		String plainPassword = CryptoUtil.decryptUnlockPassword(unlock, key);
		if (!CryptoUtil.checkPassword(lastPassword, plainPassword)) {
			return null;
		}
		if (CryptoUtil.isLegacy(unlock)) {
			// stored again with the current key derivation
			CryptoUtil.encryptUnlockPassword(unlock, key, plainPassword);
		}
		unlock.setLastUsed(now);
		passwordUnlockDao.update(unlock);
		return plainPassword;
	}

	/**
	 * Stores the local password the user had to type.
	 *
	 * @param claimKey the key from the provider, null to create one for the browser
	 * @return the key the password was stored with, null if passwords are not stored
	 */
	public String store(Password lastPassword, String claimKey, String plainPassword, Timestamp now) throws Exception {
		if (getDays() <= 0l) {
			return null;
		}
		String key = claimKey != null ? claimKey : TrustedDeviceUtil.createToken();
		String keyHash = hashKey(lastPassword, key);
		PasswordUnlock unlock = passwordUnlockDao.searchUniqueKeyHash(keyHash);
		// those of earlier passwords are worthless. A key of the provider replaces all others, a key of the browser those
		// that are expired or too many:
		Password password = lastPassword;
		while (password != null) {
			removeOthers(password, unlock, claimKey != null || !password.equals(lastPassword), now);
			password = password.getPreviousPassword();
		}
		boolean create = unlock == null;
		if (create) {
			unlock = PasswordUnlock.Factory.newInstance();
			unlock.setKeyHash(keyHash);
		} else {
			// the key of the provider stays the same when the local password changes
			unlock.getPassword().removePasswordUnlocks(unlock);
		}
		unlock.setCreated(now);
		unlock.setLastUsed(null);
		CryptoUtil.encryptUnlockPassword(unlock, key, plainPassword);
		unlock.setPassword(lastPassword);
		if (create) {
			unlock = passwordUnlockDao.create(unlock);
		} else {
			passwordUnlockDao.update(unlock);
		}
		lastPassword.addPasswordUnlocks(unlock);
		return key;
	}

	private void removeOthers(Password password, PasswordUnlock keep, boolean all, Timestamp now) {
		ArrayList<PasswordUnlock> removed = new ArrayList<PasswordUnlock>();
		int count = 0;
		// newest first
		Iterator<PasswordUnlock> it = passwordUnlockDao.findByPassword(password.getId()).iterator();
		while (it.hasNext()) {
			PasswordUnlock unlock = it.next();
			if (!unlock.equals(keep) && (all || isExpired(unlock, now) || ++count >= MAX_UNLOCKS)) {
				removed.add(unlock);
			}
		}
		remove(removed, passwordUnlockDao);
	}

	public void setPasswordUnlockDao(PasswordUnlockDao passwordUnlockDao) {
		this.passwordUnlockDao = passwordUnlockDao;
	}
}
