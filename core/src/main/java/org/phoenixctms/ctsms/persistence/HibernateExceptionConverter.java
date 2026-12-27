// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import javax.sql.DataSource;

import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.exception.GenericJDBCException;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.support.SQLErrorCodeSQLExceptionTranslator;
import org.springframework.jdbc.support.SQLExceptionTranslator;
import org.springframework.jdbc.support.SQLStateSQLExceptionTranslator;
import org.springframework.orm.hibernate3.SessionFactoryUtils;

/**
 * Makes a DataAccessException of an exception of Hibernate, so that the callers of the DAOs see the same exceptions whatever the Hibernate version.
 */
class HibernateExceptionConverter {

	private final SessionFactory sessionFactory;
	private SQLExceptionTranslator jdbcExceptionTranslator;

	HibernateExceptionConverter(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}

	DataAccessException convert(HibernateException ex) {
		if (GenericJDBCException.class == ex.getClass()) {
			// Hibernate does not know what the error is, but Spring may know the code of the database:
			GenericJDBCException jdbcException = (GenericJDBCException) ex;
			return getJdbcExceptionTranslator().translate("Hibernate operation: " + jdbcException.getMessage(), jdbcException.getSQL(), jdbcException.getSQLException());
		}
		return SessionFactoryUtils.convertHibernateAccessException(ex);
	}

	// made when needed, as it asks the database for its name:
	private synchronized SQLExceptionTranslator getJdbcExceptionTranslator() {
		if (jdbcExceptionTranslator == null) {
			DataSource dataSource = SessionFactoryUtils.getDataSource(sessionFactory);
			jdbcExceptionTranslator = dataSource != null ? new SQLErrorCodeSQLExceptionTranslator(dataSource) : new SQLStateSQLExceptionTranslator();
		}
		return jdbcExceptionTranslator;
	}
}
