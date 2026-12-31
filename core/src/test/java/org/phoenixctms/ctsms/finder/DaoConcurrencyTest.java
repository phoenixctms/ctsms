// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.hibernate.LockMode;
import org.hibernate.SessionFactory;
import org.phoenixctms.ctsms.domain.Country;
import org.phoenixctms.ctsms.domain.CountryDao;
import org.phoenixctms.ctsms.domain.CourseCategory;
import org.phoenixctms.ctsms.domain.CourseCategoryDao;
import org.phoenixctms.ctsms.domain.ErrorDao;
import org.phoenixctms.ctsms.domain.JournalEntryImpl;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.persistence.SessionInterceptor;
import org.phoenixctms.ctsms.service.shared.JournalServiceImpl;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.vo.UserInheritedVO;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Two users at once: each thread has a session and a connection of its own. What they see is that of Hibernate 5.6, where the outcomes were recorded, but for the hooks of calls
 * without a transaction (see testCommitFails). Runs with the finder tests, as it needs their database; it has no snapshot and removes its rows.
 */
public class DaoConcurrencyTest {

	private interface Step {

		void run() throws Exception;
	}

	/**
	 * The ways to lock a record.
	 */
	private enum Call {
		LOAD(false, "by a") {

			@Override
			Country lock(Country country, LockMode lockMode) {
				return dao.load(ID, lockMode);
			}
		},
		/**
		 * The late lock: the record keeps what was read before.
		 */
		LOAD_LOADED(true, "before") {

			@Override
			Country lock(Country country, LockMode lockMode) {
				return dao.load(ID, lockMode);
			}
		},
		LOCK(true, "before") {

			@Override
			Country lock(Country country, LockMode lockMode) {
				dao.lock(country, lockMode);
				return country;
			}
		},
		REFRESH(true, "by a") {

			@Override
			Country lock(Country country, LockMode lockMode) {
				dao.refresh(country, lockMode);
				return country;
			}
		};

		private final boolean loadedBefore;
		private final String seenName;

		private Call(boolean loadedBefore, String seenName) {
			this.loadedBefore = loadedBefore;
			this.seenName = seenName;
		}

		abstract Country lock(Country country, LockMode lockMode);
	}

	private static final String CODE = "concurrency test";
	private static final long ID = 9999010;
	private static final long OTHER_ID = 9999011;
	private static final long JOURNAL_CATEGORY_TRIAL = 807;
	private static final long TIMEOUT_SECONDS = 20;
	private static CountryDao dao;
	private static TransactionTemplate transaction;
	private ExecutorService threads;

	private static void execute(String... statements) throws Exception {
		try (Connection connection = FinderDatabase.openConnection(); Statement statement = connection.createStatement()) {
			for (String sql : statements) {
				statement.execute(sql);
			}
		}
	}

	private static String query(String sql) throws Exception {
		try (Connection connection = FinderDatabase.openConnection();
				Statement statement = connection.createStatement();
				ResultSet row = statement.executeQuery(sql)) {
			return row.next() ? row.getString(1) : null;
		}
	}

	private static void assertRow(String expected) throws Exception {
		Assert.assertEquals(query("select country_name || ', ' || country_code from country where id = " + ID), expected);
	}

	private static void insertRow(long id) throws Exception {
		execute("insert into country (id, country_name, country_code) values (" + id + ", 'before', '" + CODE + "')");
	}

	private static Country newCountry(String name) {
		return Country.Factory.newInstance(name, CODE);
	}

	@BeforeMethod
	public void createRows() throws Exception {
		dao = FinderTestBase.getDao(CountryDao.class);
		transaction = new TransactionTemplate(FinderTestBase.getBean(PlatformTransactionManager.class));
		threads = Executors.newCachedThreadPool();
		insertRow(ID);
		insertRow(OTHER_ID);
	}

	@AfterMethod(alwaysRun = true)
	public void removeRows() throws Exception {
		threads.shutdownNow();
		Assert.assertTrue(threads.awaitTermination(TIMEOUT_SECONDS, TimeUnit.SECONDS));
		execute("drop trigger if exists concurrency_test on country", "drop function if exists concurrency_test()", "delete from country where country_code like '" + CODE + "%'",
				"delete from error where username = '" + CODE + "'", "delete from journal_entry where title = '" + CODE + "'",
				"delete from course_category where name_l10n_key = '" + CODE + "'");
		FinderTestBase.getBean(SessionFactory.class).getCache().evictAllRegions();
	}

	private static void runInTransaction(Step step) {
		transaction.executeWithoutResult(status -> {
			try {
				step.run();
			} catch (RuntimeException e) {
				throw e;
			} catch (Exception e) {
				throw new IllegalStateException(e);
			}
		});
	}

	private Future<?> start(Step step) {
		return threads.submit(() -> FinderDataSource.callWithOwnConnections(() -> {
			Throwable failure = null;
			try {
				step.run();
			} catch (Throwable e) {
				failure = e;
				throw e;
			} finally {
				if (!TransactionSynchronizationManager.getResourceMap().isEmpty()) {
					throw new AssertionError("session left on the thread: " + TransactionSynchronizationManager.getResourceMap(), failure);
				}
			}
			return null;
		}));
	}

	private Future<?> startTransaction(Step step) {
		return start(() -> runInTransaction(step));
	}

	private static void await(CountDownLatch latch) throws InterruptedException {
		Assert.assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS), "the other session did not get so far");
	}

	private static void complete(Future<?>... calls) throws Exception {
		for (Future<?> call : calls) {
			call.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
		}
	}

	private static <T extends Throwable> T expect(Class<T> exceptionClass, Future<?> call) {
		return exceptionClass.cast(check(exceptionClass, Assert.expectThrows(ExecutionException.class, () -> complete(call)).getCause()));
	}

	private static Throwable check(Class<?> exceptionClass, Throwable e) {
		Assert.assertTrue(exceptionClass.isInstance(e), String.valueOf(e));
		return e;
	}

	/**
	 * Until a session waits for the lock of another one.
	 */
	private static void awaitWaiting() throws Exception {
		for (long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS); System.nanoTime() < end; Thread.sleep(20)) {
			if (!"0".equals(query("select count(*) from pg_stat_activity where datname = current_database() and wait_event_type = 'Lock'"))) {
				return;
			}
		}
		Assert.fail("no session waits for a lock");
	}

	@DataProvider
	public Object[][] calls() {
		return Arrays.stream(Call.values()).map(call -> new Object[] { call }).toArray(Object[][]::new);
	}

	/**
	 * User a changes the record under the lock user b waits for. A record that b had loaded before is not read again by the lock: b sees the old values, and writes them back.
	 */
	@Test(dataProvider = "calls")
	public void testWaitingLock(Call call) throws Exception {
		CountDownLatch loaded = new CountDownLatch(1);
		CountDownLatch locked = new CountDownLatch(1);
		CountDownLatch waiting = new CountDownLatch(1);
		Future<?> a = startTransaction(() -> {
			await(loaded);
			Country country = dao.load(ID, LockMode.PESSIMISTIC_WRITE);
			locked.countDown();
			await(waiting);
			country.setCountryName("by a");
		});
		Future<?> b = startTransaction(() -> {
			Country country = call.loadedBefore ? dao.load(ID) : null;
			loaded.countDown();
			await(locked);
			country = call.lock(country, LockMode.PESSIMISTIC_WRITE);
			Assert.assertEquals(country.getCountryName(), call.seenName);
			country.setCountryCode(CODE + " by b");
		});
		await(locked);
		awaitWaiting();
		waiting.countDown();
		complete(a, b);
		assertRow(call.seenName + ", " + CODE + " by b");
		// also what the cache has:
		runInTransaction(() -> Assert.assertEquals(dao.load(ID).getCountryName(), call.seenName));
	}

	@Test(dataProvider = "calls")
	public void testNowaitMessage(Call call) throws Exception {
		CountDownLatch locked = new CountDownLatch(1);
		CountDownLatch failed = new CountDownLatch(1);
		Future<?> a = startTransaction(() -> {
			dao.load(ID, LockMode.PESSIMISTIC_WRITE);
			locked.countDown();
			await(failed);
		});
		await(locked);
		CannotAcquireLockException e = expect(CannotAcquireLockException.class,
				startTransaction(() -> call.lock(call.loadedBefore ? dao.load(ID) : null, LockMode.UPGRADE_NOWAIT)));
		failed.countDown();
		complete(a);
		// it gets to the user, so it must not have the values of the record:
		Assert.assertTrue(e.getMessage().contains("could not obtain lock on row in relation \"country\""), e.getMessage());
		Assert.assertFalse(e.getMessage().contains(CODE), e.getMessage());
	}

	/**
	 * One of the two gets an exception, the other one goes on.
	 */
	@Test
	public void testDeadlock() throws Exception {
		CountDownLatch locked = new CountDownLatch(2);
		List<Future<?>> calls = new ArrayList<Future<?>>();
		for (long[] ids : new long[][] { { ID, OTHER_ID }, { OTHER_ID, ID } }) {
			calls.add(startTransaction(() -> {
				dao.load(ids[0], LockMode.PESSIMISTIC_WRITE).setCountryName("changed");
				locked.countDown();
				await(locked);
				dao.load(ids[1], LockMode.PESSIMISTIC_WRITE);
			}));
		}
		assertOneFails(calls);
		Assert.assertEquals(query("select count(*) from country where id in (" + ID + ", " + OTHER_ID + ") and country_name = 'changed'"), "1");
	}

	@Test
	public void testDeadlockOfUpdates() throws Exception {
		CountDownLatch locked = new CountDownLatch(2);
		List<Future<?>> calls = new ArrayList<Future<?>>();
		for (long[] ids : new long[][] { { ID, OTHER_ID }, { OTHER_ID, ID } }) {
			calls.add(startTransaction(() -> {
				Country other = dao.load(ids[1]);
				dao.load(ids[0], LockMode.PESSIMISTIC_WRITE);
				locked.countDown();
				await(locked);
				// written by the commit:
				other.setCountryName("changed");
			}));
		}
		assertOneFails(calls);
		Assert.assertEquals(query("select count(*) from country where id in (" + ID + ", " + OTHER_ID + ") and country_name = 'changed'"), "1");
	}

	private static void assertOneFails(List<Future<?>> calls) throws Exception {
		int failed = 0;
		for (Future<?> call : calls) {
			try {
				complete(call);
			} catch (ExecutionException e) {
				check(PessimisticLockingFailureException.class, e.getCause());
				Assert.assertFalse(e.getCause().getMessage().contains(CODE), e.getCause().getMessage());
				failed++;
			}
		}
		Assert.assertEquals(failed, 1);
	}

	/**
	 * There is no version column, and an update writes all columns: the last one wins.
	 */
	@Test
	public void testLastUpdateWins() throws Exception {
		CountDownLatch loaded = new CountDownLatch(2);
		CountDownLatch first = new CountDownLatch(1);
		Future<?> a = start(() -> {
			runInTransaction(() -> {
				Country country = dao.load(ID);
				loaded.countDown();
				await(loaded);
				country.setCountryName("by a");
			});
			first.countDown();
		});
		Future<?> b = startTransaction(() -> {
			Country country = dao.load(ID);
			loaded.countDown();
			await(first);
			country.setCountryCode(CODE + " by b");
		});
		complete(a, b);
		assertRow("before, " + CODE + " by b");
	}

	@Test
	public void testRemovedMeanwhile() throws Exception {
		assertRemovedMeanwhile(country -> Assert.assertSame(dao.load(ID), country), false);
		assertRemovedMeanwhile(country -> dao.remove(country), true);
		assertRemovedMeanwhile(country -> dao.remove(ID), true);
		assertRemovedMeanwhile(country -> country.setCountryName("changed"), true);
		assertRemovedMeanwhile(country -> dao.load(ID, LockMode.PESSIMISTIC_WRITE), true);
	}

	private void assertRemovedMeanwhile(java.util.function.Consumer<Country> call, boolean fails) throws Exception {
		execute("delete from country where id = " + ID);
		insertRow(ID);
		CountDownLatch loaded = new CountDownLatch(1);
		CountDownLatch removed = new CountDownLatch(1);
		Future<?> a = startTransaction(() -> {
			Country country = dao.load(ID);
			loaded.countDown();
			await(removed);
			call.accept(country);
		});
		await(loaded);
		complete(startTransaction(() -> dao.remove(ID)));
		removed.countDown();
		if (fails) {
			expect(ObjectOptimisticLockingFailureException.class, a);
		} else {
			complete(a);
		}
		assertRow(null);
	}

	/**
	 * Another entry of the trial is deleted, while the list of its entries in the cache still has it: that is no matter of this delete.
	 */
	@Test
	public void testDeleteJournalEntry() throws Exception {
		try (Connection connection = FinderDatabase.openConnection()) {
			FinderDatasetWriter db = new FinderDatasetWriter(connection);
			for (long id : new long[] { ID, OTHER_ID }) {
				db.insert("journal_entry", id, "title", CODE, "category_fk", JOURNAL_CATEGORY_TRIAL, "trial_fk", FinderDataset.TRIAL_1, "modified_user_fk", FinderDataset.USER_A);
			}
			db.flush(false);
		}
		complete(startTransaction(() -> Assert.assertTrue(FinderTestBase.getDao(TrialDao.class).load(FinderDataset.TRIAL_1).getJournalEntries().size() > 1)));
		execute("delete from journal_entry where id = " + OTHER_ID);
		FinderTestBase.getBean(SessionFactory.class).getCache().evict(JournalEntryImpl.class, OTHER_ID);
		complete(startTransaction(() -> {
			UserInheritedVO user = new UserInheritedVO();
			user.setDecrypt(true);
			CoreUtil.getUserContext().setUser(FinderTestBase.getDao(UserDao.class).load(FinderDataset.USER_A), user);
			try {
				FinderTestBase.getBean(JournalServiceImpl.class).deleteJournalEntry(null, ID);
			} finally {
				CoreUtil.clearUserContext();
			}
		}));
		Assert.assertEquals(query("select count(*) from journal_entry where title = '" + CODE + "'"), "0");
	}

	private static CourseCategory newCourseCategory() {
		CourseCategory category = CourseCategory.Factory.newInstance();
		category.setNameL10nKey(CODE);
		category.setNodeStyleClass(CODE);
		category.setColor(Color.AQUA);
		return category;
	}

	/**
	 * The second one waits for the first one, and fails as soon as that is stored.
	 */
	@Test
	public void testSameUniqueKey() throws Exception {
		CourseCategoryDao categoryDao = FinderTestBase.getDao(CourseCategoryDao.class);
		CountDownLatch inserted = new CountDownLatch(1);
		CountDownLatch waiting = new CountDownLatch(1);
		Future<?> a = startTransaction(() -> {
			categoryDao.create(newCourseCategory(), LockMode.NONE);
			inserted.countDown();
			await(waiting);
		});
		await(inserted);
		// written by the commit, and at once:
		Future<?> b = startTransaction(() -> categoryDao.create(newCourseCategory()));
		Future<?> c = startTransaction(() -> categoryDao.create(newCourseCategory(), LockMode.NONE));
		awaitWaiting();
		waiting.countDown();
		complete(a);
		for (Future<?> call : Arrays.asList(b, c)) {
			DataIntegrityViolationException e = expect(DataIntegrityViolationException.class, call);
			Assert.assertTrue(e.getMessage().contains("constraint [course_category_name_l10n_key_key"), e.getMessage());
			Assert.assertFalse(e.getMessage().contains(CODE), e.getMessage());
		}
		Assert.assertEquals(query("select count(*) from course_category where name_l10n_key = '" + CODE + "'"), "1");
	}

	/**
	 * All tables have the one sequence, and other programs use it too: each id is one value of it.
	 */
	@Test
	public void testSequence() throws Exception {
		int sessions = 8;
		int transactions = 5;
		int rows = 5;
		Set<Long> ids = Collections.synchronizedSet(new TreeSet<Long>());
		long before = Long.parseLong(query("select nextval('hibernate_sequence')"));
		Future<?>[] calls = new Future<?>[sessions];
		for (int i = 0; i < sessions; i++) {
			calls[i] = start(() -> {
				for (int j = 0; j < transactions; j++) {
					runInTransaction(() -> {
						for (int k = 0; k < rows; k++) {
							ids.add(dao.create(newCountry("sequence")).getId());
						}
					});
				}
			});
		}
		complete(calls);
		int count = sessions * transactions * rows;
		Assert.assertEquals(ids.size(), count);
		Assert.assertEquals(Long.parseLong(query("select nextval('hibernate_sequence')")) - before - 1, count);
		Assert.assertEquals(query("select count(*) from country where country_name = 'sequence'"), String.valueOf(count));
	}

	private static void register(List<String> hooks) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

			@Override
			public void afterCommit() {
				hooks.add("committed");
			}

			@Override
			public void afterCompletion(int status) {
				hooks.add("completed " + status);
			}
		});
	}

	/**
	 * A call of a DAO or service without a transaction, as dbtool does.
	 */
	@SuppressWarnings("unchecked")
	private static void runIntercepted(Step step) throws Exception {
		ProxyFactory proxyFactory = new ProxyFactory(Callable.class, FinderTestBase.getBean(SessionInterceptor.class));
		proxyFactory.setTarget((Callable<Object>) () -> {
			step.run();
			return null;
		});
		((Callable<Object>) proxyFactory.getProxy()).call();
	}

	@DataProvider
	public Object[][] inTransaction() {
		return new Object[][] { { true }, { false } };
	}

	private List<String> commit(boolean inTransaction, Class<? extends Throwable> exceptionClass, Step step) throws Exception {
		List<String> hooks = Collections.synchronizedList(new ArrayList<String>());
		Step call = () -> {
			register(hooks);
			step.run();
		};
		Future<?> result = start(() -> {
			if (inTransaction) {
				runInTransaction(call);
			} else {
				runIntercepted(call);
			}
		});
		if (exceptionClass != null) {
			expect(exceptionClass, result);
		} else {
			complete(result);
		}
		return hooks;
	}

	/**
	 * All is written, but the commit is refused: here by a constraint that is checked there. With Hibernate 5.6, hooks of a call without a transaction ran at once, before it.
	 */
	@Test(dataProvider = "inTransaction")
	public void testRefusedCommit(boolean inTransaction) throws Exception {
		execute("create function concurrency_test() returns trigger language plpgsql as 'begin if new.country_name = ''refused'' then raise exception ''refused'' using errcode = ''23514''; "
				+ "end if; return null; end'",
				"create constraint trigger concurrency_test after insert on country deferrable initially deferred for each row execute procedure concurrency_test()");
		Assert.assertEquals(commit(inTransaction, null, () -> dao.create(newCountry("accepted"))), Arrays.asList("committed", "completed " + TransactionSynchronization.STATUS_COMMITTED));
		Assert.assertEquals(commit(inTransaction, DataIntegrityViolationException.class, () -> {
			dao.create(newCountry("other"));
			dao.create(newCountry("refused"));
		}), Arrays.asList("completed " + TransactionSynchronization.STATUS_ROLLED_BACK));
		Assert.assertEquals(query("select count(*) from country where country_name in ('other', 'refused')"), "0");
	}

	/**
	 * An error of the database that is no broken constraint, with rows written in a batch: the statement with the values of the row does not get to the user, nor to the error log,
	 * where it would not fit.
	 */
	@Test
	public void testRefusedByTrigger() throws Exception {
		execute("create function concurrency_test() returns trigger language plpgsql as 'begin raise exception ''refused''; end'",
				"create trigger concurrency_test before insert on country for each row execute procedure concurrency_test()");
		// written by the commit, and at once:
		for (Step step : Arrays.<Step>asList(() -> dao.create(newCountry("other")), () -> dao.create(newCountry("other"), LockMode.NONE))) {
			DataAccessException e = expect(DataAccessException.class, startTransaction(step));
			Assert.assertFalse(e.getMessage().contains(CODE), e.getMessage());
			Assert.assertTrue(String.valueOf(e.getMostSpecificCause().getMessage()).contains("refused"), String.valueOf(e.getMostSpecificCause()));
		}
	}

	/**
	 * If the connection breaks at the commit, nobody knows whether the database did it: a file must not be deleted then, neither the new nor the old one (FileReEncrypter).
	 */
	@Test(dataProvider = "inTransaction")
	public void testConnectionLostAtCommit(boolean inTransaction) throws Exception {
		Assert.assertEquals(commit(inTransaction, TransactionSystemException.class, () -> {
			// written already, so there is nothing left to do but the commit:
			dao.create(newCountry("lost"), LockMode.NONE);
			execute("select pg_terminate_backend(pid) from pg_stat_activity where datname = current_database() and state = 'idle in transaction'");
			Thread.sleep(200);
		}), Arrays.asList("completed " + TransactionSynchronization.STATUS_UNKNOWN));
		// the next call has a connection that works:
		complete(startTransaction(() -> Assert.assertNotNull(dao.load(ID))));
		Assert.assertEquals(query("select count(*) from country where country_name = 'lost'"), "0");
	}

	/**
	 * The outer transaction has locks and rows written, but not committed, when it fails: the error is stored nevertheless.
	 */
	@Test
	public void testCreateErrorTxnBesideLocks() throws Exception {
		ErrorDao errorDao = FinderTestBase.getDao(ErrorDao.class);
		expect(IllegalArgumentException.class, startTransaction(() -> {
			dao.load(ID, LockMode.PESSIMISTIC_WRITE).setCountryName("outer");
			dao.create(newCountry("outer"), LockMode.NONE);
			org.phoenixctms.ctsms.domain.Error error = org.phoenixctms.ctsms.domain.Error.Factory.newInstance(new Timestamp(System.currentTimeMillis()));
			error.setUsername(CODE);
			errorDao.createTxn(error);
			Assert.assertEquals(query("select count(*) from error where username = '" + CODE + "'"), "1");
			throw new IllegalArgumentException();
		}));
		Assert.assertEquals(query("select count(*) from error where username = '" + CODE + "'"), "1");
		Assert.assertEquals(query("select count(*) from country where country_name = 'outer'"), "0");
	}

	private void assertNameInOtherSession(String expected) throws Exception {
		complete(startTransaction(() -> Assert.assertEquals(dao.load(ID).getCountryName(), expected)));
	}

	/**
	 * The second level cache: others see a change as soon as it is committed, and never one that is rolled back.
	 */
	@Test
	public void testCache() throws Exception {
		assertNameInOtherSession("before");
		CountDownLatch changed = new CountDownLatch(1);
		CountDownLatch read = new CountDownLatch(1);
		Future<?> a = startTransaction(() -> {
			Country country = dao.load(ID);
			country.setCountryName("changed");
			// writes it:
			dao.create(newCountry("other"), LockMode.NONE);
			changed.countDown();
			await(read);
		});
		await(changed);
		assertNameInOtherSession("before");
		read.countDown();
		complete(a);
		assertNameInOtherSession("changed");
		expect(IllegalArgumentException.class, startTransaction(() -> {
			dao.load(ID).setCountryName("rolled back");
			dao.create(newCountry("other"), LockMode.NONE);
			throw new IllegalArgumentException();
		}));
		assertNameInOtherSession("changed");
	}
}
