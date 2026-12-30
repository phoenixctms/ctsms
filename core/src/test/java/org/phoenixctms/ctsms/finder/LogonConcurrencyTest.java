// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.hibernate.LockMode;
import org.hibernate.SessionFactory;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.security.Authenticator;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.service.shared.ToolsServiceImpl;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Logons and other calls of a user at the same time: each thread has a session and a connection of its own (see DaoConcurrencyTest). Runs with the finder tests, as it needs their
 * database; it has no snapshot and removes its rows.
 */
public class LogonConcurrencyTest {

	private interface Step {

		void run() throws Exception;
	}

	private static final String RIGHT = "the right password";
	private static final String WRONG = "a wrong password";
	private static final String DEPARTMENT_PASSWORD = "the department password";
	private static final long DEPARTMENT = 9999020;
	private static final long USER = 9999021;
	private static final long OTHER_USER = 9999022;
	private static final long TIMEOUT_SECONDS = 20;
	private static final int CALLS = 8;
	private static final int LIMIT = 3;
	private TransactionTemplate transaction;
	private ExecutorService threads;

	private static void execute(String... statements) throws Exception {
		try (Connection connection = FinderDatabase.openConnection(); Statement statement = connection.createStatement()) {
			for (String sql : statements) {
				statement.execute(sql);
			}
		}
	}

	private static long query(String sql) throws Exception {
		try (Connection connection = FinderDatabase.openConnection();
				Statement statement = connection.createStatement();
				ResultSet row = statement.executeQuery(sql)) {
			row.next();
			return row.getLong(1);
		}
	}

	private static long getCount(String column) throws Exception {
		return query("select " + column + " from password where user_fk = " + USER);
	}

	@BeforeMethod
	public void createUsers() throws Exception {
		transaction = new TransactionTemplate(FinderTestBase.getBean(PlatformTransactionManager.class));
		threads = Executors.newCachedThreadPool();
		try (Connection connection = FinderDatabase.openConnection()) {
			FinderDatasetWriter db = new FinderDatasetWriter(connection);
			db.insert("department", DEPARTMENT, "name_l10n_key", "logon_test", "visible", true);
			for (long id : new long[] { USER, OTHER_USER }) {
				db.insert("users", id, "name", getName(id), "locale", "en", "time_zone", "UTC", "auth_method", "LOCAL", "department_fk", DEPARTMENT);
			}
			db.flush(false);
		}
		complete(startTransaction(() -> {
			Department department = FinderTestBase.getDao(DepartmentDao.class).load(DEPARTMENT);
			CryptoUtil.encryptDepartmentKey(department, CryptoUtil.createRandomKey().getEncoded(), DEPARTMENT_PASSWORD);
			for (long id : new long[] { USER, OTHER_USER }) {
				User user = FinderTestBase.getDao(UserDao.class).load(id);
				Password password = Password.Factory.newInstance();
				CryptoUtil.encryptPasswords(password, RIGHT, CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD), null);
				password.setTimestamp(new Timestamp(System.currentTimeMillis()));
				password.setLimitWrongPasswordAttempts(true);
				password.setMaxWrongPasswordAttemptsSinceLastSuccessfulLogon((long) LIMIT);
				password.setUser(user);
				FinderTestBase.getDao(PasswordDao.class).create(password);
			}
		}));
	}

	@AfterMethod(alwaysRun = true)
	public void removeUsers() throws Exception {
		threads.shutdownNow();
		Assert.assertTrue(threads.awaitTermination(TIMEOUT_SECONDS, TimeUnit.SECONDS));
		String users = "(" + USER + ", " + OTHER_USER + ")";
		execute("delete from journal_entry where user_fk in " + users + " or modified_user_fk in " + users,
				"delete from auth_token where password_fk in (select id from password where user_fk in " + users + ")", "delete from password where user_fk in " + users,
				"delete from key_pair where owner_fk in " + users, "delete from users where id in " + users, "delete from department where id = " + DEPARTMENT);
		FinderTestBase.getBean(SessionFactory.class).getCache().evictAllRegions();
	}

	private static String getName(long userId) {
		return "logon_test_" + userId;
	}

	private Future<?> startTransaction(Step step) {
		return threads.submit(() -> FinderDataSource.callWithOwnConnections(() -> {
			CoreUtil.clearUserContext();
			try {
				transaction.executeWithoutResult(status -> {
					try {
						step.run();
					} catch (RuntimeException e) {
						throw e;
					} catch (Exception e) {
						throw new IllegalStateException(e);
					}
				});
			} finally {
				CoreUtil.clearUserContext();
			}
			return null;
		}));
	}

	private static void await(CountDownLatch latch) throws InterruptedException {
		Assert.assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS), "the other session did not get so far");
	}

	private static void complete(Future<?>... calls) throws Exception {
		for (Future<?> call : calls) {
			call.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
		}
	}

	private static void awaitWaiting() throws Exception {
		for (long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS); System.nanoTime() < end; Thread.sleep(20)) {
			if (query("select count(*) from pg_stat_activity where datname = current_database() and wait_event_type = 'Lock'") > 0) {
				return;
			}
		}
		Assert.fail("no session waits for a lock");
	}

	private static AuthenticationVO getAuth(long userId, String password) {
		AuthenticationVO auth = new AuthenticationVO();
		auth.setUsername(getName(userId));
		auth.setPassword(password);
		auth.setHost("127.0.0.1");
		return auth;
	}

	/**
	 * A failed authentication does not roll back, like in the application.
	 *
	 * @return the error code, null if there is none
	 */
	private static String logon(long userId, String password) throws Exception {
		try {
			FinderTestBase.getBean(ToolsServiceImpl.class).logon(getAuth(userId, password), false, null);
			return null;
		} catch (AuthenticationException e) {
			return e.getErrorCode();
		}
	}

	private static String call(long userId, String password) throws Exception {
		try {
			FinderTestBase.getBean(Authenticator.class).authenticate(getAuth(userId, password), false, "test");
			return null;
		} catch (AuthenticationException e) {
			return e.getErrorCode();
		}
	}

	private List<String> runAtOnce(boolean logon, String password) throws Exception {
		List<String> result = Collections.synchronizedList(new ArrayList<String>());
		CountDownLatch started = new CountDownLatch(CALLS);
		Future<?>[] calls = new Future<?>[CALLS];
		for (int i = 0; i < CALLS; i++) {
			calls[i] = startTransaction(() -> {
				started.countDown();
				await(started);
				result.add(logon ? logon(USER, password) : call(USER, password));
			});
		}
		complete(calls);
		return result;
	}

	private static void assertOutcome(List<String> outcome, String errorCode, int count, String otherErrorCode) {
		Assert.assertEquals(Collections.frequency(outcome, errorCode), count, outcome.toString());
		Assert.assertEquals(Collections.frequency(outcome, otherErrorCode), CALLS - count, outcome.toString());
	}

	@Test
	public void testWrongPasswordsAtOnce() throws Exception {
		assertOutcome(runAtOnce(true, WRONG), AuthenticationExceptionCodes.WRONG_PASSWORD, LIMIT, AuthenticationExceptionCodes.WRONG_PASSWORD_ATTEMPT_LIMIT_EXCEEDED);
		Assert.assertEquals(getCount("wrong_password_attempts_since_last_successful_logon"), LIMIT);
	}

	/**
	 * The calls after the logon have one more, as before.
	 */
	@Test
	public void testCallsWithWrongPasswordsAtOnce() throws Exception {
		assertOutcome(runAtOnce(false, WRONG), AuthenticationExceptionCodes.WRONG_PASSWORD, LIMIT + 1, AuthenticationExceptionCodes.WRONG_PASSWORD_ATTEMPT_LIMIT_EXCEEDED);
		Assert.assertEquals(getCount("wrong_password_attempts_since_last_successful_logon"), LIMIT + 1);
	}

	@Test
	public void testLogonsAtOnce() throws Exception {
		assertOutcome(runAtOnce(true, RIGHT), null, CALLS, AuthenticationExceptionCodes.SUCCESSFUL_LOGON_LIMIT_EXCEEDED);
		Assert.assertEquals(getCount("successful_logons"), CALLS);
		execute("update password set successful_logons = 0, limit_logons = true, max_successful_logons = " + LIMIT + " where user_fk = " + USER);
		assertOutcome(runAtOnce(true, RIGHT), null, LIMIT, AuthenticationExceptionCodes.SUCCESSFUL_LOGON_LIMIT_EXCEEDED);
		Assert.assertEquals(getCount("successful_logons"), LIMIT);
	}

	/**
	 * While a logon is not finished, another one of the user waits, but no other call of the user and nobody else.
	 */
	@Test
	public void testWhoWaits() throws Exception {
		CountDownLatch loggedOn = new CountDownLatch(1);
		CountDownLatch finish = new CountDownLatch(1);
		Future<?> logon = startTransaction(() -> {
			Assert.assertNull(logon(USER, RIGHT));
			loggedOn.countDown();
			await(finish);
		});
		await(loggedOn);
		complete(startTransaction(() -> Assert.assertNull(call(USER, RIGHT))), startTransaction(() -> Assert.assertNull(logon(OTHER_USER, RIGHT))),
				startTransaction(() -> Assert.assertEquals(logon(OTHER_USER, WRONG), AuthenticationExceptionCodes.WRONG_PASSWORD)));
		Future<?> otherLogon = startTransaction(() -> Assert.assertNull(logon(USER, RIGHT)));
		awaitWaiting();
		Assert.assertFalse(otherLogon.isDone());
		finish.countDown();
		complete(logon, otherLogon);
		Assert.assertEquals(getCount("successful_logons"), 2);
	}

	/**
	 * A call that has stored rows of the user can take long: the user can log on meanwhile.
	 */
	@Test
	public void testLogonBesideLongCall() throws Exception {
		CountDownLatch stored = new CountDownLatch(1);
		CountDownLatch finish = new CountDownLatch(1);
		Future<?> call = startTransaction(() -> {
			Assert.assertNull(logon(OTHER_USER, RIGHT));
			Password password = FinderTestBase.getDao(PasswordDao.class).findLastPassword(OTHER_USER);
			password.setUser(FinderTestBase.getDao(UserDao.class).load(USER));
			// writes it: the row refers to the user now
			FinderTestBase.getDao(PasswordDao.class).findLastPassword(OTHER_USER);
			password.setUser(FinderTestBase.getDao(UserDao.class).load(OTHER_USER));
			stored.countDown();
			await(finish);
		});
		await(stored);
		Assert.assertEquals(getCount("count(*)"), 1);
		complete(startTransaction(() -> Assert.assertNull(logon(USER, RIGHT))));
		finish.countDown();
		complete(call);
	}

	/**
	 * A password change locks the user and writes the password after it: the logon keeps to that order, so none of the two fails. It counts with what was stored.
	 */
	@Test
	public void testLogonBesidePasswordChange() throws Exception {
		CountDownLatch locked = new CountDownLatch(1);
		CountDownLatch waiting = new CountDownLatch(1);
		Future<?> change = startTransaction(() -> {
			FinderTestBase.getDao(UserDao.class).load(USER, LockMode.PESSIMISTIC_WRITE);
			locked.countDown();
			await(waiting);
			FinderTestBase.getDao(PasswordDao.class).findLastPassword(USER).setMaxWrongPasswordAttemptsSinceLastSuccessfulLogon(0l);
		});
		await(locked);
		Future<?> logon = startTransaction(() -> Assert.assertEquals(logon(USER, WRONG), AuthenticationExceptionCodes.WRONG_PASSWORD_ATTEMPT_LIMIT_EXCEEDED));
		awaitWaiting();
		waiting.countDown();
		complete(change, logon);
		Assert.assertEquals(getCount("wrong_password_attempts_since_last_successful_logon"), 0);
	}

	/**
	 * The first use of a token without expiry is noted in a transaction of its own, while the logon holds the password.
	 */
	@Test
	public void testLogonWithToken() throws Exception {
		AuthenticationVO auth = getAuth(USER, null);
		auth.setUsername(null);
		complete(startTransaction(() -> auth.setJwt(FinderTestBase.getBean(ToolsServiceImpl.class).issueJwt(getAuth(USER, RIGHT), null, "logon test"))));
		complete(startTransaction(() -> FinderTestBase.getBean(ToolsServiceImpl.class).logon(auth, false, null)));
		Assert.assertEquals(query("select count(*) from auth_token where last_used is not null and password_fk in (select id from password where user_fk = " + USER + ")"), 1);
		Assert.assertEquals(getCount("successful_logons"), 2);
	}

	/**
	 * The key pair is not sealed by the user: that is journaled for each logon, and none of them waits for another one that waits for it.
	 */
	@Test
	public void testLogonsAtOnceWithWrongKeyPair() throws Exception {
		try (Connection connection = FinderDatabase.openConnection()) {
			FinderDatasetWriter db = new FinderDatasetWriter(connection);
			db.insert("key_pair", USER, "algorithm", "RSA_3072", "owner_fk", USER, "created_timestamp", new Timestamp(0l));
			db.flush(false);
		}
		assertOutcome(runAtOnce(true, RIGHT), null, CALLS, AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY);
		Assert.assertEquals(getCount("successful_logons"), CALLS);
		// the logon itself is journaled as well
		Assert.assertEquals(query("select count(*) from journal_entry where user_fk = " + USER), 2 * CALLS);
	}
}
