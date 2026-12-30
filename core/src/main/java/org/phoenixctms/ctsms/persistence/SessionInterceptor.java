// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.hibernate.FlushMode;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.orm.jpa.hibernate.SessionHolder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Stands in front of each DAO and service (applicationContext.xml.vsl). A call with a session on the thread, usually that of a transaction, uses it. Any other call gets a
 * transaction (and with it a session) for its duration, as Hibernate writes nothing without one: dbtool calls many DAOs without a transaction. It is one of the transaction manager,
 * so what is registered to run after the commit does so. The methods named ...Txn begin and end a transaction themselves. They get a session of their own even within a
 * transaction, whose changes they must neither commit nor depend on (ErrorDao.createTxn).
 */
public class SessionInterceptor implements MethodInterceptor {

	private static final String OWN_TRANSACTION_SUFFIX = "Txn";

	private static boolean hasOwnTransaction(MethodInvocation invocation) {
		return invocation.getMethod().getName().endsWith(OWN_TRANSACTION_SUFFIX);
	}

	private SessionFactory sessionFactory;
	private PlatformTransactionManager transactionManager;
	private HibernateExceptionConverter exceptionConverter;

	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
		exceptionConverter = new HibernateExceptionConverter(sessionFactory);
	}

	public void setTransactionManager(PlatformTransactionManager transactionManager) {
		this.transactionManager = transactionManager;
	}

	@Override
	public Object invoke(MethodInvocation invocation) throws Throwable {
		boolean ownTransaction = hasOwnTransaction(invocation);
		try {
			if (!ownTransaction && TransactionSynchronizationManager.hasResource(sessionFactory)) {
				return invocation.proceed();
			}
			return ownTransaction ? invokeWithNewSession(invocation) : invokeWithNewTransaction(invocation);
		} catch (RuntimeException ex) {
			throw exceptionConverter.convert(ex);
		}
	}

	private Object invokeWithNewTransaction(MethodInvocation invocation) throws Throwable {
		TransactionStatus transaction = transactionManager.getTransaction(new DefaultTransactionDefinition());
		boolean completed = false;
		try {
			Object result = invocation.proceed();
			flush();
			completed = true;
			return result;
		} finally {
			if (completed) {
				transactionManager.commit(transaction);
			} else {
				rollback(transaction);
			}
		}
	}

	/**
	 * Not left to the commit: after an exception there, the transaction manager does not tell what was registered with the transaction that it was rolled back, and it converts the
	 * exception in its own way.
	 */
	private void flush() {
		Session session = sessionFactory.getCurrentSession();
		session.flush();
		// the commit need not look for changes again
		session.setHibernateFlushMode(FlushMode.MANUAL);
	}

	private Object invokeWithNewSession(MethodInvocation invocation) throws Throwable {
		Session session = openSession();
		SessionHolder sessionHolder = new SessionHolder(session);
		// it is closed here, not at the end of a transaction around the call:
		sessionHolder.setSynchronizedWithTransaction(true);
		Object suspended = TransactionSynchronizationManager.unbindResourceIfPossible(sessionFactory);
		TransactionSynchronizationManager.bindResource(sessionFactory, sessionHolder);
		try {
			return invocation.proceed();
		} finally {
			TransactionSynchronizationManager.unbindResource(sessionFactory);
			if (suspended != null) {
				TransactionSynchronizationManager.bindResource(sessionFactory, suspended);
			}
			session.close();
		}
	}

	private void rollback(TransactionStatus transaction) {
		try {
			transactionManager.rollback(transaction);
		} catch (RuntimeException ex) {
			// the exception that led to it is the one to report
		}
	}

	private Session openSession() {
		try {
			return sessionFactory.openSession();
		} catch (HibernateException ex) {
			throw new DataAccessResourceFailureException("Could not open Hibernate Session", ex);
		}
	}
}
