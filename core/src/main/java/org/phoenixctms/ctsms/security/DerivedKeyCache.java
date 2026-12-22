package org.phoenixctms.ctsms.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.LongSupplier;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;

/**
 * The keys derived from the passwords of the users who are working, in the memory of this JVM only (see
 * {@link PasswordKeys}). Every service call presents the user password again; with a slow password derivation each call
 * would take a quarter of a second. An entry is found by the id of the password and opened by an HMAC of the presented
 * password with a key made up at start, so a wrong password never gets a cached answer: it always runs the slow check.
 * Entries are dropped when idle, when there are too many, and when the password, the department password or the
 * department of the user changes; an entry of a row that was written since is not used either.
 */
public final class DerivedKeyCache {

	// for tests: a clock that is set instead of waiting
	private static volatile LongSupplier clock = System::currentTimeMillis;

	private static final String VERIFIER_ALGORITHM = "HmacSHA256";
	private static final byte[] VERIFIER_KEY = new byte[32];
	static {
		new SecureRandom().nextBytes(VERIFIER_KEY);
	}
	// least recently used first
	private static final LinkedHashMap<Long, PasswordKeys> ENTRIES = new LinkedHashMap<Long, PasswordKeys>(16, 0.75f, true);
	private static Long idleMillisOverride;
	private static Integer sizeOverride;

	/**
	 * For tests: fixed values instead of the settings, null to use the settings again.
	 */
	static void configure(Long idleMillis, Integer size) {
		synchronized (ENTRIES) {
			idleMillisOverride = idleMillis;
			sizeOverride = size;
			ENTRIES.clear();
		}
	}

	private static long getIdleMillis() {
		if (idleMillisOverride != null) {
			return idleMillisOverride;
		}
		return Settings.getLong(SettingCodes.DERIVED_KEY_CACHE_IDLE_SECS, Bundle.SETTINGS, DefaultSettings.DERIVED_KEY_CACHE_IDLE_SECS) * 1000l;
	}

	private static int getSize() {
		if (sizeOverride != null) {
			return sizeOverride;
		}
		return Settings.getInt(SettingCodes.DERIVED_KEY_CACHE_SIZE, Bundle.SETTINGS, DefaultSettings.DERIVED_KEY_CACHE_SIZE);
	}

	/**
	 * What tells a presented password from another one, without keeping it: of no use outside this JVM.
	 */
	static byte[] getVerifier(Password password, String plainPassword) throws Exception {
		Mac mac = Mac.getInstance(VERIFIER_ALGORITHM);
		mac.init(new SecretKeySpec(VERIFIER_KEY, VERIFIER_ALGORITHM));
		mac.update(ByteBuffer.allocate(Long.BYTES).putLong(password.getId() != null ? password.getId() : 0l).array());
		return mac.doFinal(plainPassword.getBytes(StandardCharsets.UTF_8));
	}

	/**
	 * The keys of a password that was checked before with the same plain password, null if there are none.
	 */
	static PasswordKeys get(Password password, byte[] verifier) {
		if (password.getId() == null) {
			return null;
		}
		long idleMillis = getIdleMillis();
		long now = clock.getAsLong();
		synchronized (ENTRIES) {
			PasswordKeys keys = ENTRIES.get(password.getId());
			if (keys == null) {
				return null;
			}
			if (idleMillis <= 0l || getSize() <= 0 || now - keys.getLastAccess() >= idleMillis || !keys.matches(password)) {
				ENTRIES.remove(password.getId());
				return null;
			}
			if (!keys.matches(verifier)) {
				// stays: a wrong password must not make the user's next call slow
				return null;
			}
			keys.touch(now);
			return keys;
		}
	}

	static void put(PasswordKeys keys) {
		if (keys.getPasswordId() == null) {
			return;
		}
		long idleMillis = getIdleMillis();
		int size = getSize();
		long now = clock.getAsLong();
		synchronized (ENTRIES) {
			if (idleMillis <= 0l || size <= 0) {
				ENTRIES.clear();
				return;
			}
			keys.touch(now);
			ENTRIES.put(keys.getPasswordId(), keys);
			Iterator<Map.Entry<Long, PasswordKeys>> it = ENTRIES.entrySet().iterator();
			while (it.hasNext()) {
				PasswordKeys eldest = it.next().getValue();
				if (ENTRIES.size() > size || now - eldest.getLastAccess() >= idleMillis) {
					it.remove();
				} else {
					break;
				}
			}
		}
	}

	/**
	 * After a password change of the user, or its move to another department.
	 */
	public static void removeUser(Long userId) {
		synchronized (ENTRIES) {
			Iterator<PasswordKeys> it = ENTRIES.values().iterator();
			while (it.hasNext()) {
				if (userId != null && userId.equals(it.next().getUserId())) {
					it.remove();
				}
			}
		}
	}

	/**
	 * After a department password change.
	 */
	public static void removeDepartment(Long departmentId) {
		synchronized (ENTRIES) {
			Iterator<PasswordKeys> it = ENTRIES.values().iterator();
			while (it.hasNext()) {
				if (departmentId != null && departmentId.equals(it.next().getDepartmentId())) {
					it.remove();
				}
			}
		}
	}

	public static void clear() {
		synchronized (ENTRIES) {
			ENTRIES.clear();
		}
	}

	public static int size() {
		synchronized (ENTRIES) {
			return ENTRIES.size();
		}
	}

	private DerivedKeyCache() {
	}

	static void setClock(LongSupplier clock) {
		DerivedKeyCache.clock = clock != null ? clock : System::currentTimeMillis;
	}
}
