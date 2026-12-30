// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.domain.Country;
import org.phoenixctms.ctsms.domain.CountryDao;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * The row locks of the DAOs with a second connection that holds the lock: a lock waits for it, one with "no wait" fails at once. Runs with the finder tests, as it needs their
 * database; it has no snapshot and removes its row.
 */
public class DaoLockTest {

	private enum Call {
		LOAD {

			@Override
			void lock(CountryDao dao, LockMode lockMode) {
				dao.load(ID, lockMode);
			}
		},
		LOAD_LOADED {

			@Override
			void lock(CountryDao dao, LockMode lockMode) {
				dao.load(ID);
				dao.load(ID, lockMode);
			}
		},
		REFRESH {

			@Override
			void lock(CountryDao dao, LockMode lockMode) {
				dao.refresh(dao.load(ID), lockMode);
			}
		},
		LOCK {

			@Override
			void lock(CountryDao dao, LockMode lockMode) {
				dao.lock(dao.load(ID), lockMode);
			}
		};

		abstract void lock(CountryDao dao, LockMode lockMode);
	}

	private static final long ID = 9999002;
	private static final long WAITING_MILLIS = 300;
	private static final long TIMEOUT_SECONDS = 20;

	private static void execute(String sql) throws Exception {
		try (Connection connection = FinderDatabase.openConnection(); Statement statement = connection.createStatement()) {
			statement.execute(sql);
		}
	}

	@BeforeMethod
	public void createRow() throws Exception {
		// loads the dataset first, which removes other rows:
		FinderTestBase.getDao(CountryDao.class);
		execute("insert into country (id, country_name, country_code) values (" + ID + ", 'lock test', 'lock test')");
	}

	@AfterMethod(alwaysRun = true)
	public void removeRow() throws Exception {
		execute("delete from country where id = " + ID);
	}

	@DataProvider
	public Object[][] calls() {
		Object[][] calls = new Object[Call.values().length][];
		for (Call call : Call.values()) {
			calls[call.ordinal()] = new Object[] { call };
		}
		return calls;
	}

	/**
	 * Runs the call in a transaction, while a second connection holds the lock of the row.
	 *
	 * @return the call, which goes on as soon as the lock is free, if it waited for it
	 */
	private static Future<?> runWhileLocked(Call call, LockMode lockMode, String lockedFor, Consumer<Future<?>> check) throws Exception {
		CountryDao dao = FinderTestBase.getDao(CountryDao.class);
		TransactionTemplate transaction = new TransactionTemplate(FinderTestBase.getBean(PlatformTransactionManager.class));
		ExecutorService thread = Executors.newSingleThreadExecutor();
		try (Connection connection = FinderDatabase.openConnection(); Statement statement = connection.createStatement()) {
			connection.setAutoCommit(false);
			statement.execute("select id from country where id = " + ID + " for " + lockedFor);
			Future<?> result = thread.submit(() -> transaction.execute(status -> {
				call.lock(dao, lockMode);
				return null;
			}));
			check.accept(result);
			connection.rollback();
			return result;
		} finally {
			thread.shutdown();
		}
	}

	private static void assertWaits(Future<?> result) {
		Assert.assertThrows(TimeoutException.class, () -> result.get(WAITING_MILLIS, TimeUnit.MILLISECONDS));
	}

	@Test(dataProvider = "calls")
	public void testWriteLockWaits(Call call) throws Exception {
		// "for key share" is what the insert of a row with a foreign key to this one takes:
		runWhileLocked(call, LockMode.PESSIMISTIC_WRITE, "key share", DaoLockTest::assertWaits).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
	}

	@Test(dataProvider = "calls")
	public void testNowaitLockFailsAtOnce(Call call) throws Exception {
		runWhileLocked(call, LockMode.UPGRADE_NOWAIT, "key share", result -> {
			Throwable e = Assert.expectThrows(java.util.concurrent.ExecutionException.class, () -> result.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)).getCause();
			Assert.assertTrue(e instanceof CannotAcquireLockException, e.toString());
		});
	}

	@Test
	public void testReadLock() throws Exception {
		runWhileLocked(Call.LOCK, LockMode.PESSIMISTIC_READ, "update", DaoLockTest::assertWaits).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
		// does not wait for another one:
		runWhileLocked(Call.LOCK, LockMode.PESSIMISTIC_READ, "share", result -> {
			try {
				result.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
			} catch (Exception e) {
				throw new IllegalStateException(e);
			}
		});
	}

	@Test(dataProvider = "calls")
	public void testStatements(Call call) throws Exception {
		CountryDao dao = FinderTestBase.getDao(CountryDao.class);
		TransactionTemplate transaction = new TransactionTemplate(FinderTestBase.getBean(PlatformTransactionManager.class));
		for (LockMode lockMode : new LockMode[] { LockMode.PESSIMISTIC_WRITE, LockMode.UPGRADE_NOWAIT, LockMode.PESSIMISTIC_READ }) {
			String expected = lockMode == LockMode.PESSIMISTIC_WRITE ? " for update" : lockMode == LockMode.UPGRADE_NOWAIT ? " for update nowait" : " for share";
			List<SqlRecorder.Execution> executions = transaction.execute(status -> {
				SqlRecorder.start();
				call.lock(dao, lockMode);
				return SqlRecorder.stop();
			});
			String sql = executions.get(executions.size() - 1).getSql();
			// Hibernate 7 names the table: "for update of c1_0 nowait"
			Assert.assertTrue(sql.replaceAll(" of \\w+", "").endsWith(expected), sql);
		}
	}
}
