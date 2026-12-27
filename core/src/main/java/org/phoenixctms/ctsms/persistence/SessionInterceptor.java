// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.orm.hibernate3.SessionFactoryUtils;
import org.springframework.orm.hibernate3.SessionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Stands in front of each DAO and service (applicationContext.xml.vsl). A call with a session on the thread, usually that of a transaction, uses it. Any other call gets a session
 * for its duration, whose changes are flushed after it: writes of a DAO without a transaction, as dbtool does many, are stored by this flush only.
 */
public class SessionInterceptor implements MethodInterceptor {

	private SessionFactory sessionFactory;
	private HibernateExceptionConverter exceptionConverter;

	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
		exceptionConverter = new HibernateExceptionConverter(sessionFactory);
	}

	@Override
	public Object invoke(MethodInvocation invocation) throws Throwable {
		if (TransactionSynchronizationManager.hasResource(sessionFactory)) {
			try {
				return invocation.proceed();
			} catch (HibernateException ex) {
				throw exceptionConverter.convert(ex);
			}
		}
		Session session = openSession();
		TransactionSynchronizationManager.bindResource(sessionFactory, new SessionHolder(session));
		try {
			Object result = invocation.proceed();
			session.flush();
			return result;
		} catch (HibernateException ex) {
			throw exceptionConverter.convert(ex);
		} finally {
			TransactionSynchronizationManager.unbindResource(sessionFactory);
			SessionFactoryUtils.closeSession(session);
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
