// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.support.DefaultTransactionStatus;

/**
 * The transaction manager of Spring, with other exceptions of a failed commit.
 */
public class HibernateTransactionManager extends org.springframework.orm.jpa.hibernate.HibernateTransactionManager {

	@Override
	protected void doCommit(DefaultTransactionStatus status) {
		try {
			super.doCommit(status);
		} catch (DataAccessResourceFailureException ex) {
			// The connection is gone, and the database may have done the commit before. With this exception Spring tells what was registered with the transaction that the outcome is
			// unknown; with the other one it would say "rolled back", and FileReEncrypter would delete the file which the database may refer to:
			throw new TransactionSystemException("Could not commit Hibernate transaction", ex);
		} catch (DataAccessException ex) {
			throw HibernateExceptionConverter.removeValues(ex);
		}
	}
}
