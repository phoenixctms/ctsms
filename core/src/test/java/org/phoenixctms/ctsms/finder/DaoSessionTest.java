// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.io.IOException;
import java.sql.BatchUpdateException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.Callable;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.domain.Asp;
import org.phoenixctms.ctsms.domain.AspAtcCode;
import org.phoenixctms.ctsms.domain.AspAtcCodeDao;
import org.phoenixctms.ctsms.domain.AspDao;
import org.phoenixctms.ctsms.domain.Country;
import org.phoenixctms.ctsms.domain.CountryDao;
import org.phoenixctms.ctsms.domain.ErrorDao;
import org.phoenixctms.ctsms.domain.IcdSystDao;
import org.phoenixctms.ctsms.domain.OpsSystDao;
import org.phoenixctms.ctsms.persistence.SessionInterceptor;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

/**
 * When the DAOs open, flush and close a Hibernate session, and what a transaction does to it. Most writes of dbtool (master data, importers) run without a transaction. Checked
 * with a second connection, which sees committed rows only. Runs with the finder tests, as it needs their database; it has no snapshot and removes its rows.
 */
public class DaoSessionTest {

	private static final String CODE = "session test";
	private static final long ID = 9999001;

	private static CountryDao getCountryDao() throws Exception {
		return FinderTestBase.getDao(CountryDao.class);
	}

	private static Country newCountry(String name) {
		return Country.Factory.newInstance(name, CODE);
	}

	private static TransactionTemplate newTransaction() throws Exception {
		return new TransactionTemplate(FinderTestBase.getBean(PlatformTransactionManager.class));
	}

	private static void execute(String... statements) throws Exception {
		try (Connection connection = FinderDatabase.openConnection(); Statement statement = connection.createStatement()) {
			for (String sql : statements) {
				statement.execute(sql);
			}
		}
	}

	private static long count(String table, String where) throws Exception {
		try (Connection connection = FinderDatabase.openConnection();
				Statement statement = connection.createStatement();
				ResultSet row = statement.executeQuery("select count(*) from " + table + " where " + where)) {
			row.next();
			return row.getLong(1);
		}
	}

	private static long countCountries(String name) throws Exception {
		try (Connection connection = FinderDatabase.openConnection();
				PreparedStatement statement = connection.prepareStatement("select count(*) from country where country_code = ? and country_name = ?")) {
			statement.setString(1, CODE);
			statement.setString(2, name);
			try (ResultSet row = statement.executeQuery()) {
				row.next();
				return row.getLong(1);
			}
		}
	}

	private static void assertNothingBound() {
		Assert.assertEquals(TransactionSynchronizationManager.getResourceMap(), Collections.emptyMap(), "session left on the thread");
	}

	@AfterMethod(alwaysRun = true)
	public void removeRows() throws Exception {
		execute("delete from country where country_code = '" + CODE + "'",
				"delete from error where username = '" + CODE + "'");
	}

	@Test
	public void testWriteWithoutTransactionIsStored() throws Exception {
		CountryDao dao = getCountryDao();
		Country country = dao.create(newCountry("created"));
		assertNothingBound();
		Assert.assertEquals(countCountries("created"), 1);
		// detached by now:
		country.setCountryName("updated");
		dao.update(country);
		assertNothingBound();
		Assert.assertEquals(countCountries("updated"), 1);
		dao.remove(country.getId());
		assertNothingBound();
		Assert.assertEquals(count("country", "country_code = '" + CODE + "'"), 0);
	}

	@Test
	public void testCollectionWithoutTransactionIsStored() throws Exception {
		CountryDao dao = getCountryDao();
		Country a = newCountry("a");
		Country b = newCountry("b");
		dao.create(Arrays.asList(a, b));
		assertNothingBound();
		Assert.assertEquals(count("country", "country_code = '" + CODE + "'"), 2);
		a.setCountryName("c");
		b.setCountryName("d");
		dao.update(Arrays.asList(a, b));
		Assert.assertEquals(countCountries("c") + countCountries("d"), 2);
		dao.remove(Arrays.asList(a, b));
		assertNothingBound();
		Assert.assertEquals(count("country", "country_code = '" + CODE + "'"), 0);
	}

	@Test
	public void testFailedWriteWithoutTransaction() throws Exception {
		CountryDao dao = getCountryDao();
		// found by Hibernate when saving:
		Assert.assertThrows(DataIntegrityViolationException.class, () -> dao.create(newCountry(null)));
		assertNothingBound();
		// found by the database when flushing:
		Assert.assertThrows(DataIntegrityViolationException.class, () -> dao.create(newCountry("x".repeat(1025))));
		assertNothingBound();
		Assert.assertEquals(count("country", "country_code = '" + CODE + "'"), 0);
	}

	@Test
	public void testRollback() throws Exception {
		CountryDao dao = getCountryDao();
		newTransaction().execute(status -> {
			dao.create(newCountry("rolled back"));
			status.setRollbackOnly();
			return null;
		});
		assertNothingBound();
		Assert.assertEquals(countCountries("rolled back"), 0);
	}

	@Test
	public void testCallsOfTransactionShareSession() throws Exception {
		CountryDao dao = getCountryDao();
		newTransaction().execute(status -> {
			Country country = dao.create(newCountry("created"));
			Assert.assertSame(dao.load(country.getId()), country);
			// written with the commit, without a call of the DAO:
			country.setCountryName("changed");
			return null;
		});
		assertNothingBound();
		Assert.assertEquals(countCountries("changed"), 1);
	}

	@Test
	public void testCommitAndResumeTransaction() throws Exception {
		CountryDao dao = getCountryDao();
		newTransaction().execute(status -> {
			dao.create(newCountry("before"));
			dao.commitAndResumeTransaction();
			try {
				Assert.assertEquals(countCountries("before"), 1);
			} catch (Exception e) {
				throw new IllegalStateException(e);
			}
			dao.create(newCountry("after"));
			status.setRollbackOnly();
			return null;
		});
		assertNothingBound();
		Assert.assertEquals(countCountries("before"), 1);
		Assert.assertEquals(countCountries("after"), 0);
		newTransaction().execute(status -> {
			dao.commitAndResumeTransaction();
			dao.create(newCountry("after"));
			return null;
		});
		Assert.assertEquals(countCountries("after"), 1);
	}

	@Test
	public void testWriteInReadOnlyTransactionFails() throws Exception {
		CountryDao dao = getCountryDao();
		TransactionTemplate transaction = newTransaction();
		transaction.setReadOnly(true);
		Assert.assertThrows(InvalidDataAccessApiUsageException.class, () -> transaction.execute(status -> dao.create(newCountry("read only"))));
		assertNothingBound();
		Assert.assertEquals(countCountries("read only"), 0);
	}

	@Test
	public void testCreateErrorTxn() throws Exception {
		ErrorDao dao = FinderTestBase.getDao(ErrorDao.class);
		org.phoenixctms.ctsms.domain.Error error = org.phoenixctms.ctsms.domain.Error.Factory.newInstance(new Timestamp(System.currentTimeMillis()));
		error.setUsername(CODE);
		dao.createTxn(error);
		assertNothingBound();
		Assert.assertEquals(count("error", "username = '" + CODE + "'"), 1);
		org.phoenixctms.ctsms.domain.Error invalid = org.phoenixctms.ctsms.domain.Error.Factory.newInstance();
		invalid.setUsername(CODE);
		RuntimeException e = Assert.expectThrows(RuntimeException.class, () -> dao.createTxn(invalid));
		Assert.assertFalse(e instanceof DataAccessException, e.toString());
		assertNothingBound();
		Assert.assertEquals(count("error", "username = '" + CODE + "'"), 1);
	}

	/**
	 * What ErrorLogger relies on: a service calls another one, which fails. The error is stored, and what the outer service did is neither stored nor lost with it.
	 */
	@Test
	public void testCreateErrorTxnWithinTransaction() throws Exception {
		CountryDao dao = getCountryDao();
		ErrorDao errorDao = FinderTestBase.getDao(ErrorDao.class);
		for (boolean rollback : new boolean[] { true, false }) {
			newTransaction().execute(status -> {
				Country country = dao.create(newCountry("outer " + rollback));
				org.phoenixctms.ctsms.domain.Error error = org.phoenixctms.ctsms.domain.Error.Factory.newInstance(new Timestamp(System.currentTimeMillis()));
				error.setUsername(CODE);
				errorDao.createTxn(error);
				try {
					Assert.assertEquals(countCountries("outer " + rollback), 0);
				} catch (Exception e) {
					throw new IllegalStateException(e);
				}
				// still the session of the transaction:
				Assert.assertSame(dao.load(country.getId()), country);
				if (rollback) {
					status.setRollbackOnly();
				}
				return null;
			});
			assertNothingBound();
		}
		Assert.assertEquals(count("error", "username = '" + CODE + "'"), 2);
		Assert.assertEquals(countCountries("outer true"), 0);
		Assert.assertEquals(countCountries("outer false"), 1);
	}

	@Test
	public void testExceptions() throws Exception {
		CountryDao dao = getCountryDao();
		// flushed by the DAO, as BundleTextRevisions does, with and without a transaction:
		assertThrowsInAndWithoutTransaction(DataIntegrityViolationException.class, () -> dao.create(newCountry("x".repeat(1025)), LockMode.NONE));
		assertThrowsInAndWithoutTransaction(ObjectOptimisticLockingFailureException.class, () -> dao.update(newMissingCountry()));
		// a record that is not of the session:
		assertThrowsInAndWithoutTransaction(InvalidDataAccessApiUsageException.class, () -> dao.lock(newMissingCountry(), LockMode.PESSIMISTIC_WRITE));
		assertThrowsInAndWithoutTransaction(InvalidDataAccessApiUsageException.class, () -> dao.refresh(newMissingCountry()));
		// a new record that refers to another new one:
		assertThrowsInAndWithoutTransaction(InvalidDataAccessApiUsageException.class, () -> {
			AspAtcCode code = AspAtcCode.Factory.newInstance();
			code.setCode(CODE);
			code.setAsp(Asp.Factory.newInstance());
			FinderTestBase.getDao(AspAtcCodeDao.class).create(code, LockMode.NONE);
		});
		Assert.assertEquals(count("country", "country_code = '" + CODE + "'"), 0);
	}

	/**
	 * Another user removes the record after it was read.
	 */
	@Test
	public void testRemovedMeanwhile() throws Exception {
		assertThrowsWhenRemoved(ObjectOptimisticLockingFailureException.class, country -> getCountryDao().lock(country, LockMode.PESSIMISTIC_WRITE));
		assertThrowsWhenRemoved(ObjectOptimisticLockingFailureException.class, country -> getCountryDao().lock(country, LockMode.UPGRADE_NOWAIT));
		assertThrowsWhenRemoved(ObjectRetrievalFailureException.class, country -> getCountryDao().refresh(country));
		assertThrowsWhenRemoved(ObjectRetrievalFailureException.class, country -> getCountryDao().refresh(country, LockMode.PESSIMISTIC_WRITE));
		assertThrowsWhenRemoved(ObjectOptimisticLockingFailureException.class, country -> country.setCountryName("changed"));
	}

	private interface CountryCall {

		void call(Country country) throws Exception;
	}

	private static void assertThrowsWhenRemoved(Class<? extends DataAccessException> exceptionClass, CountryCall call) throws Exception {
		execute("insert into country (id, country_name, country_code) values (" + ID + ", 'removed', '" + CODE + "')");
		TransactionTemplate transaction = newTransaction();
		Assert.assertThrows(exceptionClass, () -> transaction.execute(status -> {
			try {
				Country country = getCountryDao().load(ID);
				execute("delete from country where id = " + ID);
				call.call(country);
			} catch (RuntimeException e) {
				throw e;
			} catch (Exception e) {
				throw new IllegalStateException(e);
			}
			return null;
		}));
		assertNothingBound();
	}

	/**
	 * A call through the interceptor of the DAOs and services.
	 */
	private static <T> T callIntercepted(Callable<T> call) throws Exception {
		ProxyFactory proxyFactory = new ProxyFactory(Callable.class, FinderTestBase.getBean(SessionInterceptor.class));
		proxyFactory.setTarget(call);
		return ((Callable<T>) proxyFactory.getProxy()).call();
	}

	/**
	 * What runs after a commit, for a call without a transaction: it sees what was stored.
	 */
	@Test
	public void testHooksWithoutTransaction() throws Exception {
		ArrayList<String> hooks = new ArrayList<String>();
		callIntercepted(() -> {
			register(hooks);
			getCountryDao().create(newCountry("hook"));
			// the calls in it have the same session:
			Country country = getCountryDao().load(ID);
			Assert.assertNull(country);
			Assert.assertEquals(countCountries("hook"), 0);
			return null;
		});
		assertNothingBound();
		Assert.assertEquals(hooks, Arrays.asList("committed 1", "completed " + TransactionSynchronization.STATUS_COMMITTED));
	}

	@Test
	public void testHooksOfFailedCallWithoutTransaction() throws Exception {
		ArrayList<String> hooks = new ArrayList<String>();
		// the database refuses it when it is written, after the call:
		Assert.assertThrows(DataIntegrityViolationException.class, () -> callIntercepted(() -> {
			register(hooks);
			getCountryDao().create(newCountry("hook"));
			return getCountryDao().create(newCountry("x".repeat(1025)));
		}));
		assertNothingBound();
		// also a checked exception of the call:
		IOException error = new IOException();
		Assert.assertSame(Assert.expectThrows(IOException.class, () -> callIntercepted(() -> {
			register(hooks);
			getCountryDao().create(newCountry("hook"));
			throw error;
		})), error);
		assertNothingBound();
		Assert.assertEquals(hooks, Collections.nCopies(2, "completed " + TransactionSynchronization.STATUS_ROLLED_BACK));
		Assert.assertEquals(count("country", "country_code = '" + CODE + "'"), 0);
	}

	private static void register(ArrayList<String> hooks) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

			@Override
			public void afterCommit() {
				try {
					hooks.add("committed " + countCountries("hook"));
				} catch (Exception e) {
					throw new IllegalStateException(e);
				}
			}

			@Override
			public void afterCompletion(int status) {
				hooks.add("completed " + status);
			}
		});
	}

	@Test
	public void testCommitAndResumeWithoutTransaction() throws Exception {
		CountryDao dao = getCountryDao();
		dao.commitAndResumeTransaction();
		assertNothingBound();
		Assert.assertThrows(DataIntegrityViolationException.class, () -> callIntercepted(() -> {
			dao.create(newCountry("before"));
			dao.commitAndResumeTransaction();
			dao.create(newCountry("after"));
			return dao.create(newCountry("x".repeat(1025)));
		}));
		assertNothingBound();
		Assert.assertEquals(countCountries("before"), 1);
		Assert.assertEquals(countCountries("after"), 0);
	}

	@Test
	public void testBatches() throws Exception {
		DataIntegrityViolationException exception = Assert.expectThrows(DataIntegrityViolationException.class,
				() -> getCountryDao().create(Arrays.asList(newCountry("a"), newCountry("x".repeat(1025)))));
		// only a JDBC batch throws it (hibernate.jdbc.batch_size):
		Assert.assertTrue(exception.contains(BatchUpdateException.class));
		Assert.assertEquals(count("country", "country_code = '" + CODE + "'"), 0);
	}

	/**
	 * An error of the database that neither Hibernate nor Spring knows, here one of a trigger.
	 */
	@Test
	public void testUnknownDatabaseError() throws Exception {
		CountryDao dao = getCountryDao();
		execute("create function session_test() returns trigger language plpgsql as 'begin raise exception ''refused by trigger''; end'",
				"create trigger session_test before insert on country for each row execute procedure session_test()");
		try {
			assertThrowsInAndWithoutTransaction(UncategorizedSQLException.class, () -> dao.create(newCountry("refused"), LockMode.NONE));
			UncategorizedSQLException exception = Assert.expectThrows(UncategorizedSQLException.class, () -> dao.create(newCountry("refused")));
			Assert.assertTrue(exception.getMessage().contains("refused by trigger"), exception.getMessage());
		} finally {
			execute("drop trigger session_test on country", "drop function session_test()");
		}
		Assert.assertEquals(count("country", "country_code = '" + CODE + "'"), 0);
	}

	private static Country newMissingCountry() {
		Country country = newCountry("missing");
		country.setId(ID);
		return country;
	}

	private static void assertThrowsInAndWithoutTransaction(Class<? extends DataAccessException> exceptionClass, Assert.ThrowingRunnable call) throws Exception {
		Assert.assertThrows(exceptionClass, call);
		assertNothingBound();
		TransactionTemplate transaction = newTransaction();
		Assert.assertThrows(exceptionClass, () -> transaction.execute(status -> {
			try {
				call.run();
			} catch (RuntimeException e) {
				throw e;
			} catch (Throwable e) {
				throw new IllegalStateException(e);
			}
			return null;
		}));
		assertNothingBound();
	}

	@Test
	public void testRemoveAspTxn() throws Exception {
		execute("insert into asp (id, name, labeling, registration_number, registration_date, human) values (" + ID + ", 'a', 'a', 'a', '2026-01-01', true)",
				"insert into asp_substance (id, name) values (" + ID + ", 'a')",
				"insert into asp_ingredient (asps_fk, substances_fk) values (" + ID + ", " + ID + ")",
				"insert into asp_atc_code (id, code, asp_fk) values (" + ID + ", 'a', " + ID + ")");
		FinderTestBase.getDao(AspDao.class).removeTxn(ID);
		assertNothingBound();
		Assert.assertEquals(count("asp", "id = " + ID) + count("asp_substance", "id = " + ID) + count("asp_atc_code", "id = " + ID), 0);
	}

	@Test
	public void testRemoveIcdSystTxn() throws Exception {
		insertSystematics("icd_syst");
		execute("insert into alpha_id (id, alpha_id, valid, text, hash, systematics_fk) values (" + ID + ", 'a', true, 'a', " + ID + ", " + ID + ")");
		FinderTestBase.getDao(IcdSystDao.class).removeTxn(ID);
		assertNothingBound();
		Assert.assertEquals(countSystematics("icd_syst") + count("alpha_id", "id = " + ID), 0);
	}

	@Test
	public void testRemoveOpsSystTxn() throws Exception {
		insertSystematics("ops_syst");
		execute("insert into ops_code (id, type, dimdi_id, text, hash, systematics_fk) values (" + ID + ", 'SINGLE_KEY', 'a', 'a', " + ID + ", " + ID + ")");
		FinderTestBase.getDao(OpsSystDao.class).removeTxn(ID);
		assertNothingBound();
		Assert.assertEquals(countSystematics("ops_syst") + count("ops_code", "id = " + ID), 0);
	}

	private static void insertSystematics(String table) throws Exception {
		execute("insert into " + table + " (id, chapter_code, chapter_preferred_rubric_label, hash) values (" + ID + ", 'a', 'a', " + ID + ")",
				"insert into " + table + "_block (id, code, preferred_rubric_label, level, last, " + table + "_fk) values (" + ID + ", 'a', 'a', 1, true, " + ID + ")",
				"insert into " + table + "_category (id, code, preferred_rubric_label, level, last, " + table + "_fk) values (" + ID + ", 'a', 'a', 1, true, " + ID + ")",
				"insert into " + table + "_modifier (id, suffix, preferred_rubric_label, level, " + table + "_category_fk) values (" + ID + ", 'a', 'a', 1, " + ID + ")");
	}

	private static long countSystematics(String table) throws Exception {
		return count(table, "id = " + ID) + count(table + "_block", "id = " + ID) + count(table + "_category", "id = " + ID) + count(table + "_modifier", "id = " + ID);
	}
}
