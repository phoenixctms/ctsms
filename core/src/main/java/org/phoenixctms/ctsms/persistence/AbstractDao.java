// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import java.io.Serializable;
import java.util.Collection;
import java.util.function.Function;

import org.hibernate.FlushMode;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Timeouts;
import org.phoenixctms.ctsms.PrincipalStore;
import org.phoenixctms.ctsms.VOCacheContext;
import org.phoenixctms.ctsms.query.criteria.Criteria;
import org.springframework.dao.InvalidDataAccessApiUsageException;

/**
 * Superclass of the generated DAO base classes (SpringHibernateDaoBase.vsl): all they do with a Hibernate session. The session is the one of the thread, opened by the transaction
 * manager or, without a transaction, by the SessionInterceptor in front of each DAO. A DAO without its proxy (ServiceUtil.unwrapDao) needs one of the two around it.
 */
public abstract class AbstractDao {

	private SessionFactory sessionFactory;
	private HibernateExceptionConverter exceptionConverter;

	public final void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
		exceptionConverter = new HibernateExceptionConverter(sessionFactory);
	}

	public final SessionFactory getSessionFactory() {
		return sessionFactory;
	}

	/**
	 * The session of the thread. Fails if there is none.
	 */
	protected final Session getSession() {
		return sessionFactory.getCurrentSession();
	}

	/**
	 * A query of the criteria builder.
	 *
	 * @param entityClass an entity or its interface
	 */
	protected final Criteria createCriteria(Class<?> entityClass) {
		return new Criteria(getSession(), entityClass);
	}

	protected final Criteria createCriteria(Class<?> entityClass, String alias) {
		return new Criteria(getSession(), entityClass, alias);
	}

	protected final RuntimeException convertHibernateAccessException(RuntimeException ex) {
		return exceptionConverter.convert(ex);
	}

	private <T> T execute(Function<Session, T> operation) {
		try {
			return operation.apply(getSession());
		} catch (RuntimeException ex) {
			throw convertHibernateAccessException(ex);
		}
	}

	private void write(Function<Session, ?> operation) {
		execute(session -> {
			if (session.getHibernateFlushMode().lessThan(FlushMode.COMMIT)) {
				// the change would get lost without an error
				throw new InvalidDataAccessApiUsageException("write operation in a read-only transaction");
			}
			return operation.apply(session);
		});
	}

	/**
	 * @param lockMode may be null
	 * @return null if there is no such row
	 */
	protected final <T> T getEntity(Class<T> entityClass, Serializable id, LockMode lockMode) {
		return execute(session -> {
			if (lockMode == null) {
				return session.find(entityClass, id);
			}
			// Hibernate 7 waits for the lock with UPGRADE_NOWAIT here
			return lockMode == LockMode.UPGRADE_NOWAIT ? session.find(entityClass, id, LockMode.PESSIMISTIC_WRITE, Timeouts.NO_WAIT) : session.find(entityClass, id, lockMode);
		});
	}

	protected final void saveEntity(Object entity) {
		write(session -> {
			session.persist(entity);
			return null;
		});
	}

	protected final void updateEntity(Object entity) {
		write(session -> {
			if (!session.contains(entity)) {
				session.merge(entity);
			}
			return null;
		});
	}

	protected final void deleteEntity(Object entity) {
		write(session -> {
			session.remove(entity);
			return null;
		});
	}

	protected final void deleteEntities(Collection<?> entities) {
		write(session -> {
			for (Object entity : entities) {
				session.remove(entity);
			}
			return null;
		});
	}

	protected final void evictEntity(Object entity) {
		execute(session -> {
			session.evict(entity);
			return null;
		});
	}

	protected final void lockEntity(Object entity, LockMode lockMode) {
		execute(session -> {
			session.lock(entity, lockMode);
			return null;
		});
	}

	/**
	 * @param lockMode may be null
	 */
	protected final void refreshEntity(Object entity, LockMode lockMode) {
		execute(session -> {
			if (lockMode == LockMode.UPGRADE_NOWAIT) {
				session.refresh(entity, LockMode.PESSIMISTIC_WRITE, Timeouts.NO_WAIT);
			} else if (lockMode != null) {
				session.refresh(entity, lockMode);
			} else {
				session.refresh(entity);
			}
			return null;
		});
	}

	protected final void flushSession() {
		execute(session -> {
			session.flush();
			return null;
		});
	}

	/**
	 * Commits the transaction of the caller, and goes on with a new one in the same session.
	 */
	public void commitAndResumeTransaction() {
		// http://forum.spring.io/forum/spring-projects/data/70262-how-to-have-multiple-commits-within-a-spring-transaction-with-hibernate
		Session session = getSession();
		session.getTransaction().commit();
		// the same object again, which Spring commits or rolls back at the end
		session.beginTransaction();
		VOCacheContext cache = (VOCacheContext) PrincipalStore.get();
		if (cache != null) {
			cache.voMapClear();
		}
	}
}
