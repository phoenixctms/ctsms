package org.phoenixctms.ctsms.security.otp;

import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;

/**
 * Against guessing one-time codes: after a wrong code, no code of the user is checked for some seconds, and the codes of
 * a user are checked one at a time. Nobody waits here, a code that comes too early is refused at once. In the memory of
 * this JVM only.
 */
public final class WrongCodeWait {

	private static final long CHECKING = Long.MAX_VALUE;
	// until when no code of the user is checked. only users of the last seconds, the others are removed
	private static final Map<Long, Long> ENTRIES = new HashMap<Long, Long>();
	// not the time of day, which can be set. for tests: a clock that is set instead of waiting
	private static volatile LongSupplier clock = WrongCodeWait::getMillis;

	private static long getMillis() {
		return System.nanoTime() / 1000000l;
	}

	private static long getWaitMillis() {
		return Settings.getLong(SettingCodes.OTP_WRONG_CODE_WAIT_SECS, Bundle.SETTINGS, DefaultSettings.OTP_WRONG_CODE_WAIT_SECS) * 1000l;
	}

	/**
	 * Before a code is checked. If this is true, {@link #end(Long)} has to follow in any case.
	 *
	 * @return false if the code must not be checked now
	 */
	public static boolean begin(Long userId) {
		long now = clock.getAsLong();
		synchronized (ENTRIES) {
			ENTRIES.values().removeIf(until -> until <= now);
			return ENTRIES.putIfAbsent(userId, CHECKING) == null;
		}
	}

	/**
	 * The code was wrong: the time starts.
	 */
	public static void wrong(Long userId) {
		long until = clock.getAsLong() + getWaitMillis();
		synchronized (ENTRIES) {
			ENTRIES.put(userId, until);
		}
	}

	/**
	 * The check is over. Without a wrong code, the next one can follow at once.
	 */
	public static void end(Long userId) {
		synchronized (ENTRIES) {
			ENTRIES.remove(userId, CHECKING);
		}
	}

	static int size() {
		synchronized (ENTRIES) {
			return ENTRIES.size();
		}
	}

	static void setClock(LongSupplier clock) {
		synchronized (ENTRIES) {
			ENTRIES.clear();
		}
		WrongCodeWait.clock = clock != null ? clock : WrongCodeWait::getMillis;
	}

	private WrongCodeWait() {
	}
}
