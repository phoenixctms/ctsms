package org.phoenixctms.ctsms.intercept;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.exception.ConstraintViolationException;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.TransactionException;

import jakarta.persistence.PersistenceException;

/**
 * The exceptions of the database layer. Their texts can have the statement, its parameters and the values of the row in them.
 */
public final class DatabaseErrors {

	/**
	 * What failed, without the texts of the exceptions: their classes, the SQL state and the constraint.
	 */
	public static String getDescription(Throwable ex) {
		StringBuilder result = new StringBuilder("database error: ");
		String sqlState = null;
		String constraint = null;
		String separator = "";
		for (Throwable t : getChain(ex)) {
			result.append(separator).append(t.getClass().getName());
			separator = ", caused by ";
			if (t instanceof SQLException && !CommonUtil.isEmptyString(((SQLException) t).getSQLState())) {
				sqlState = ((SQLException) t).getSQLState();
			}
			if (t instanceof ConstraintViolationException && !CommonUtil.isEmptyString(((ConstraintViolationException) t).getConstraintName())) {
				constraint = ((ConstraintViolationException) t).getConstraintName();
			}
		}
		if (sqlState != null) {
			result.append(", SQL state ").append(sqlState);
		}
		if (constraint != null) {
			result.append(", constraint ").append(constraint);
		}
		return result.toString();
	}

	/**
	 * Where it failed, without the texts of the exceptions.
	 */
	public static String getStackTrace(Throwable ex) {
		StringBuilder result = new StringBuilder(getDescription(ex));
		for (StackTraceElement element : ex.getStackTrace()) {
			result.append("\n\tat ").append(element);
		}
		return result.toString();
	}

	/**
	 * Not the intended exceptions of the services, which have a text for the user: the generated service base classes wrap any other one into a subclass of ServiceException.
	 */
	public static boolean isDatabaseError(Throwable ex) {
		if (ex == null || ex.getClass() == ServiceException.class || ex instanceof AuthenticationException || ex instanceof AuthorisationException) {
			return false;
		}
		for (Throwable t : getChain(ex)) {
			if (t instanceof SQLException || t instanceof HibernateException || t instanceof PersistenceException || t instanceof DataAccessException
					|| t instanceof TransactionException) {
				return true;
			}
		}
		return false;
	}

	private static List<Throwable> getChain(Throwable ex) {
		List<Throwable> result = new ArrayList<Throwable>();
		for (Throwable t = ex; t != null && !result.contains(t); t = t.getCause()) {
			result.add(t);
		}
		return result;
	}

	private DatabaseErrors() {
	}
}
