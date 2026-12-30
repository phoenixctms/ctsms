// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import java.sql.BatchUpdateException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.sql.DataSource;

import org.hibernate.DetachedObjectException;
import org.hibernate.HibernateException;
import org.hibernate.JDBCException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.dialect.lock.PessimisticEntityLockException;
import org.hibernate.exception.GenericJDBCException;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.support.SQLErrorCodeSQLExceptionTranslator;
import org.springframework.jdbc.support.SQLExceptionTranslator;
import org.springframework.jdbc.support.SQLStateSQLExceptionTranslator;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.orm.jpa.hibernate.HibernateExceptionTranslator;

import jakarta.persistence.PersistenceException;

/**
 * Makes a DataAccessException of an exception of Hibernate, so that the callers of the DAOs see the same exceptions whatever the Hibernate version.
 */
class HibernateExceptionConverter {

	// PostgreSQL: lock not available (for update nowait), deadlock detected
	private static final Set<String> LOCK_SQL_STATES = new HashSet<String>(Arrays.asList("55P03", "40P01"));

	/**
	 * The exception of Hibernate in it, if there is one: when the session is flushed, Hibernate wraps its exceptions into those of JPA or of Java.
	 */
	static HibernateException getHibernateException(RuntimeException ex) {
		if (ex instanceof HibernateException) {
			return (HibernateException) ex;
		}
		if ((ex instanceof PersistenceException || ex instanceof IllegalStateException || ex instanceof IllegalArgumentException) && ex.getCause() instanceof HibernateException) {
			return (HibernateException) ex.getCause();
		}
		return null;
	}

	private static final HibernateExceptionTranslator HIBERNATE_EXCEPTION_TRANSLATOR = new HibernateExceptionTranslator();

	/**
	 * The same exception without the message of the database in its text, which would get to the user: for a batch this is the statement with the values of the row. It stays in
	 * the cause.
	 */
	static DataAccessException removeValues(DataAccessException ex) {
		if (ex.getCause() instanceof JDBCException) {
			JDBCException cause = (JDBCException) ex.getCause();
			String message = removeValues(String.valueOf(ex.getMessage()), cause);
			if (ex.getClass() == DataIntegrityViolationException.class) {
				return new DataIntegrityViolationException(message, cause);
			}
			if (ex.getClass() == CannotAcquireLockException.class) {
				return new CannotAcquireLockException(message, cause);
			}
			if (ex.getClass() == JpaSystemException.class) {
				return new JpaSystemException(new HibernateException(message, cause));
			}
		}
		return ex;
	}

	private static String removeValues(String message, JDBCException cause) {
		return message.replace(" [" + cause.getSQLException().getMessage() + "]", "");
	}

	/**
	 * The text of the exception of a batch is the statement with the values of the row, that of the database comes with the next one.
	 */
	private static SQLException getServerException(SQLException ex) {
		return ex instanceof BatchUpdateException && ex.getNextException() != null ? ex.getNextException() : ex;
	}

	private final SessionFactory sessionFactory;
	private SQLExceptionTranslator jdbcExceptionTranslator;

	HibernateExceptionConverter(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}

	/**
	 * @return ex itself if it does not come from Hibernate
	 */
	RuntimeException convert(RuntimeException ex) {
		HibernateException hibernateException = getHibernateException(ex);
		return hibernateException != null ? convertHibernateException(hibernateException) : ex;
	}

	private DataAccessException convertHibernateException(HibernateException ex) {
		if (ex instanceof PessimisticEntityLockException && ex.getCause() instanceof JDBCException) {
			// a record that is loaded already could not be locked. The text has all of its values, and the cause is the exception of any other lock:
			return convertHibernateException((JDBCException) ex.getCause());
		}
		if (GenericJDBCException.class == ex.getClass() || ex instanceof JDBCException && LOCK_SQL_STATES.contains(((JDBCException) ex).getSQLState())) {
			// Hibernate does not know what the error is, but Spring may know the code of the database. And Spring tells a lock that is not free from a deadlock by it:
			JDBCException jdbcException = (JDBCException) ex;
			String task = "Hibernate operation: " + removeValues(jdbcException.getMessage(), jdbcException);
			SQLException sqlException = getServerException(jdbcException.getSQLException());
			DataAccessException translated = getJdbcExceptionTranslator().translate(task, jdbcException.getSQL(), sqlException);
			// null if Spring does not know the code either
			return translated != null ? translated : new UncategorizedSQLException(task, jdbcException.getSQL(), sqlException);
		}
		if (ex instanceof DetachedObjectException) {
			// Spring does not know it. Like the other wrong uses of a session
			return new InvalidDataAccessApiUsageException(ex.getMessage(), ex);
		}
		return removeValues(HIBERNATE_EXCEPTION_TRANSLATOR.translateExceptionIfPossible(ex));
	}

	// made when needed, as it asks the database for its name:
	private synchronized SQLExceptionTranslator getJdbcExceptionTranslator() {
		if (jdbcExceptionTranslator == null) {
			DataSource dataSource = (DataSource) sessionFactory.getProperties().get(AvailableSettings.JAKARTA_NON_JTA_DATASOURCE);
			jdbcExceptionTranslator = dataSource != null ? new SQLErrorCodeSQLExceptionTranslator(dataSource) : new SQLStateSQLExceptionTranslator();
		}
		return jdbcExceptionTranslator;
	}
}
