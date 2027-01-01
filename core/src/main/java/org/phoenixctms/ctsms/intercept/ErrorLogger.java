package org.phoenixctms.ctsms.intercept;

import java.lang.reflect.Method;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.CriterionProperty;
import org.phoenixctms.ctsms.domain.CriterionPropertyDao;
import org.phoenixctms.ctsms.domain.ErrorDao;
import org.phoenixctms.ctsms.enumeration.ExceptionType;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.AuthTokenManager;
import org.phoenixctms.ctsms.service.proband.ProbandService;
import org.phoenixctms.ctsms.service.shared.DepartmentService;
import org.phoenixctms.ctsms.service.shared.SearchService;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.service.user.UserService;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.security.PasswordCheckBusyException;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.OmittedFields;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.OidcRequestVO;
import org.phoenixctms.ctsms.vo.PasswordInVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.ThrowsAdvice;

public class ErrorLogger implements ThrowsAdvice {

	private final static int MAX_MESSAGE_LENGTH = 1024;
	private final static int MAX_STACK_TRACE_LENGTH = 1024;
	// the log lines, one logger per type (ctsms-logging.properties); never with the arguments (personal data), they are
	// only in the database error log:
	private final static Logger serviceLogger = LoggerFactory.getLogger(ErrorLogger.class.getName() + ".service");
	private final static Logger authenticationLogger = LoggerFactory.getLogger(ErrorLogger.class.getName() + ".authentication");
	private final static Logger authorisationLogger = LoggerFactory.getLogger(ErrorLogger.class.getName() + ".authorisation");
	private final static int MAX_LOGGED_NAME_LENGTH = 100;
	private final static Logger otherLogger = LoggerFactory.getLogger(ErrorLogger.class.getName() + ".other");
	// the plain parameters (by position) that are masked in the database error log: passwords, tokens and personal data
	// (the fields of value objects are masked by OmittedFields). ErrorLoggerTest checks that the methods exist.
	final static HashMap<String, int[]> PROTECTED_PARAMETERS = new HashMap<String, int[]>();
	static {
		addProtectedParameters(DepartmentService.class, "addDepartment", 4, 2);
		addProtectedParameters(DepartmentService.class, "changeDepartmentPassword", 5, 2, 3);
		addProtectedParameters(ProbandService.class, "getProbandDuplicates", 6, 1, 2, 3);
		addProtectedParameters(ProbandService.class, "updateProbandDepartment", 5, 3, 4);
		addProtectedParameters(ProbandService.class, "updateProband", 7, 2, 3);
		addProtectedParameters(SearchService.class, "parseCriterionText", 5, 2);
		addProtectedParameters(ToolsService.class, "addUser", 3, 2);
		addProtectedParameters(ToolsService.class, "changeDepartmentPassword", 3, 1, 2);
		addProtectedParameters(ToolsService.class, "getOidcToken", 2, 1);
		addProtectedParameters(ToolsService.class, "resetPassword", 5, 2, 3, 4);
		addProtectedParameters(UserService.class, "addUser", 6, 2);
		addProtectedParameters(UserService.class, "adminSetPassword", 6, 3);
		addProtectedParameters(UserService.class, "getOTPRegistrationInfo", 3, 2);
		addProtectedParameters(UserService.class, "setPassword", 4, 1, 2);
		addProtectedParameters(UserService.class, "updateUser", 7, 2, 3);
		addProtectedParameters(UserService.class, "verifyOTP", 4, 2, 3);
	}

	private static void addProtectedParameters(Class service, String methodName, int parameterCount, int... positions) {
		PROTECTED_PARAMETERS.put(getProtectedParametersKey(service, methodName, parameterCount), positions);
	}

	private static AuthenticationVO getAuthentication(Object[] args) {
		if (args != null) {
			for (int i = 0; i < args.length; i++) {
				if (args[i] instanceof AuthenticationVO) {
					return (AuthenticationVO) args[i];
				}
			}
		}
		return null;
	}

	/**
	 * A name the caller sent, which nothing has checked: without control characters and line or paragraph separators, also
	 * those beyond ASCII (a line break would start a line of its own in the log), and not longer than a name is.
	 */
	static String toLogValue(String value) {
		if (value == null) {
			return null;
		}
		String result = value.replaceAll("[\\p{Cc}\\p{Zl}\\p{Zp}]", "_");
		return result.length() > MAX_LOGGED_NAME_LENGTH ? result.substring(0, MAX_LOGGED_NAME_LENGTH) + "..." : result;
	}

	private static String getMethodName(Method method) {
		return method != null ? method.getDeclaringClass().getSimpleName() + "." + method.getName() : "?";
	}

	static String getProtectedParametersKey(Class service, String methodName, int parameterCount) {
		return service.getName() + "." + methodName + "/" + parameterCount;
	}

	// criterions, maybe with null entries
	private static boolean isCriterionCollection(Object arg) {
		boolean result = false;
		if (arg instanceof Collection) {
			Iterator it = ((Collection) arg).iterator();
			while (it.hasNext()) {
				Object item = it.next();
				if (item instanceof CriterionInVO) {
					result = true;
				} else if (item != null) {
					return false;
				}
			}
		}
		return result;
	}

	/**
	 * Writes the log line of an exception of a service method: expected ones (service, authorisation) only at debug, a
	 * failed authentication (wrong password, LDAP, expired session) as warning with the user name and host, unexpected ones
	 * (bugs) as error with the whole stack trace. Independent of the database error log settings.
	 */
	private static void logLine(Method method, Object[] args, Throwable ex) {
		try {
			String user = CoreUtil.getUserContext().getName();
			if (ex instanceof ServiceException && ex.getClass() != ServiceException.class) {
				// the generated service base classes wrap any unexpected exception (e.g. a NullPointerException) into a
				// subclass (e.g. SearchServiceException), the intended ones are ServiceException with an error code:
				otherLogger.error(getMethodName(method) + " (" + user + "): " + ex.getMessage(), ex);
			} else if (ex instanceof ServiceException) {
				serviceLogger.debug("{} ({}): {}", getMethodName(method), user, L10nUtil.getLogMessage(ex));
			} else if (ex instanceof AuthorisationException) {
				authorisationLogger.debug("{} ({}): {}", getMethodName(method), user, ex.getMessage());
			} else if (ex instanceof AuthenticationException) {
				// the error code, not the message: the message can hold the submitted token (invalid_jwt)
				AuthenticationVO auth = getAuthentication(args);
				String errorCode = ((AuthenticationException) ex).getErrorCode();
				if (auth != null && !CommonUtil.isEmptyString(auth.getUsername())) {
					authenticationLogger.warn("{} (user {}, host {}): {}", getMethodName(method), toLogValue(auth.getUsername()), auth.getHost(), errorCode);
				} else if (auth != null && !CommonUtil.isEmptyString(auth.getJwt())) {
					// the user the token names, which is not verified
					authenticationLogger.warn("{} (token of user {}, host {}): {}", getMethodName(method), toLogValue(AuthTokenManager.getUsername(auth.getJwt())),
							auth.getHost(), errorCode);
				} else {
					// no credentials given (e.g. a request without login):
					authenticationLogger.debug("{}: {}", getMethodName(method), errorCode);
				}
			} else {
				otherLogger.error(getMethodName(method) + " (" + user + "): " + ex, ex);
			}
		} catch (Throwable t) {
		}
	}

	ErrorDao errorDao;
	CriterionPropertyDao criterionPropertyDao;

	public ErrorLogger() {
	}

	/**
	 * The caller gets the same exception, except for an error of the database: its text can have the statement and the values of the row in it, and the pages and the REST API show
	 * the text to the user. That one stays in the server log.
	 */
	public void afterThrowing(Method method, Object[] args, Object target, Throwable ex) throws ServiceException {
		logLine(method, args, ex);
		if (ex instanceof ServiceException) {
			if (Settings.getBoolean(SettingCodes.ENABLE_SERVICE_EXCEPTION_LOGGER, Bundle.SETTINGS, DefaultSettings.ENABLE_SERVICE_EXCEPTION_LOGGER)
					&& ((ServiceException) ex).isLogError()) {
				logError(method, args, ex, ExceptionType.SERVICE);
			}
		} else if (ex instanceof AuthenticationException) {
			if (Settings.getBoolean(SettingCodes.ENABLE_AUTHENTICATION_EXCEPTION_LOGGER, Bundle.SETTINGS, DefaultSettings.ENABLE_AUTHENTICATION_EXCEPTION_LOGGER)) {
				logError(method, args, ex, ExceptionType.AUTHENTICATION);
			}
		} else if (ex instanceof AuthorisationException) {
			if (Settings.getBoolean(SettingCodes.ENABLE_AUTHORISATION_EXCEPTION_LOGGER, Bundle.SETTINGS, DefaultSettings.ENABLE_AUTHORISATION_EXCEPTION_LOGGER)) {
				logError(method, args, ex, ExceptionType.AUTHORISATION);
			}
		} else {
			if (Settings.getBoolean(SettingCodes.ENABLE_OTHER_EXCEPTION_LOGGER, Bundle.SETTINGS, DefaultSettings.ENABLE_OTHER_EXCEPTION_LOGGER)) {
				logError(method, args, ex, ExceptionType.OTHER);
			}
		}
		// in the language of the user:
		ServiceException databaseError = DatabaseErrors.isDatabaseError(ex) ? L10nUtil.initServiceException(ServiceExceptionCodes.DATABASE_ERROR) : null;
		// a key derivation refused within the service method (the authentication reports its own, see Authenticator): the
		// same text and code, as an exception every service method declares. The service wraps what its method does not
		// declare, so it is looked for in the causes too
		ServiceException busy = null;
		if (isPasswordCheckBusy(ex)) {
			busy = new ServiceException(L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY).getMessage());
			busy.setErrorCode(AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY);
		}
		CoreUtil.clearUserContext();
		if (databaseError != null) {
			throw databaseError;
		}
		if (busy != null) {
			throw busy;
		}
	}

	private static boolean isPasswordCheckBusy(Throwable ex) {
		Throwable cause = ex;
		for (int i = 0; cause != null && i < 16; i++) {
			if (cause instanceof PasswordCheckBusyException) {
				return true;
			}
			cause = cause.getCause();
		}
		return false;
	}

	/**
	 * The arguments for the database error log, as copies with passwords, tokens and personal data masked: the protected
	 * plain parameters (PROTECTED_PARAMETERS), the credentials of the authentication, and the values of criterions of
	 * protected properties (the value object fields are omitted by CoreUtil.toXML).
	 */
	Object[] getLogArguments(Method method, Object[] args) {
		Object[] result = args.clone();
		Set<Long> protectedPropertyIds = null;
		for (int i = 0; i < result.length; i++) {
			if (result[i] instanceof AuthenticationVO) {
				AuthenticationVO auth = new AuthenticationVO((AuthenticationVO) result[i]);
				auth.setPassword(mask(auth.getPassword()));
				auth.setLocalPassword(mask(auth.getLocalPassword()));
				auth.setOtp(mask(auth.getOtp()));
				auth.setJwt(mask(auth.getJwt()));
				auth.setDeviceToken(mask(auth.getDeviceToken()));
				auth.setIdToken(mask(auth.getIdToken()));
				auth.setUnlockKey(mask(auth.getUnlockKey()));
				result[i] = auth;
			} else if (result[i] instanceof PasswordInVO) {
				PasswordInVO password = new PasswordInVO((PasswordInVO) result[i]);
				password.setPassword(mask(password.getPassword()));
				result[i] = password;
			} else if (result[i] instanceof OidcRequestVO) {
				// the url holds the state and nonce too
				OidcRequestVO request = new OidcRequestVO((OidcRequestVO) result[i]);
				request.setUrl(mask(request.getUrl()));
				request.setState(mask(request.getState()));
				request.setNonce(mask(request.getNonce()));
				request.setCodeVerifier(mask(request.getCodeVerifier()));
				result[i] = request;
			} else if (result[i] instanceof CriterionInVO) {
				if (protectedPropertyIds == null) {
					protectedPropertyIds = getProtectedCriterionPropertyIds();
				}
				result[i] = getLogCriterion((CriterionInVO) result[i], protectedPropertyIds);
			} else if (isCriterionCollection(result[i])) {
				if (protectedPropertyIds == null) {
					protectedPropertyIds = getProtectedCriterionPropertyIds();
				}
				Collection<CriterionInVO> criterions = result[i] instanceof Set ? new LinkedHashSet<CriterionInVO>() : new ArrayList<CriterionInVO>();
				Iterator<CriterionInVO> it = ((Collection<CriterionInVO>) result[i]).iterator();
				while (it.hasNext()) {
					criterions.add(getLogCriterion(it.next(), protectedPropertyIds));
				}
				result[i] = criterions;
			}
		}
		if (method != null) {
			int[] positions = PROTECTED_PARAMETERS.get(getProtectedParametersKey(method.getDeclaringClass(), method.getName(), method.getParameterTypes().length));
			if (positions != null) {
				for (int i = 0; i < positions.length; i++) {
					if (positions[i] < result.length && !isEmpty(result[positions[i]])) {
						result[positions[i]] = CoreUtil.OBFUSCATED_STRING;
					}
				}
			}
		}
		return result;
	}

	private static boolean isEmpty(Object value) {
		return value == null || (value instanceof String && ((String) value).length() == 0);
	}

	// an empty value stays empty, to not suggest one was given
	private static String mask(String value) {
		return isEmpty(value) ? value : CoreUtil.OBFUSCATED_STRING;
	}

	private static CriterionInVO getLogCriterion(CriterionInVO criterion, Set<Long> protectedPropertyIds) {
		if (criterion == null) {
			return null;
		}
		CriterionInVO result = new CriterionInVO(criterion);
		// without the property ids (failed to load), no value is kept
		if (protectedPropertyIds == null || protectedPropertyIds.contains(criterion.getPropertyId())) {
			OmittedFields.obfuscateValue(result);
		}
		return result;
	}

	/**
	 * @return the ids of the criterion properties whose values are personal data, or null if they cannot be loaded (this
	 *         runs outside the transaction of the service method)
	 */
	private Set<Long> getProtectedCriterionPropertyIds() {
		try {
			HashSet<Long> result = new HashSet<Long>();
			Iterator<CriterionProperty> it = criterionPropertyDao.findByModule(null).iterator();
			while (it.hasNext()) {
				CriterionProperty property = it.next();
				if (OmittedFields.isOmitted(property.getProperty())) {
					result.add(property.getId());
				}
			}
			return result;
		} catch (Exception e) {
			return null;
		}
	}

	private void logError(Method method, Object[] args, Throwable ex, ExceptionType type) {
		org.phoenixctms.ctsms.domain.Error error = org.phoenixctms.ctsms.domain.Error.Factory
				.newInstance();
		error.setType(type);
		try {
			error.setMethod(method.toString());
		} catch (Exception e) {
		}
		if (args != null) {
			try {
				error.setArguments(CoreUtil.toXML(getLogArguments(method, args), true));
			} catch (Exception e) {
			}
		}
		if (ex != null) {
			boolean databaseError = DatabaseErrors.isDatabaseError(ex);
			String message = ex.getMessage();
			String logMessage = databaseError ? DatabaseErrors.getDescription(ex) : L10nUtil.getLogMessage(ex);
			try {
				// a longer one would not be stored, and the error with it
				error.setMessage(logMessage != null ? CommonUtil.clipString(logMessage, MAX_MESSAGE_LENGTH) : null);
			} catch (Exception e) {
			}
			try {
				String stackTrace = databaseError ? DatabaseErrors.getStackTrace(ex) : CoreUtil.getStackTrace(ex);
				if (message != null && !message.equals(logMessage)) {
					// the stack trace starts with the exception and its message
					stackTrace = stackTrace.replace(message, logMessage);
				}
				error.setStackTrace(stackTrace.substring(0, Math.min(stackTrace.length(), MAX_STACK_TRACE_LENGTH - 1)));
			} catch (Exception e) {
			}
		}
		error.setTimestamp(new Timestamp(System.currentTimeMillis()));
		UserContext context = CoreUtil.getUserContext();
		error.setUsername(context.getName());
		if (!ExceptionType.AUTHENTICATION.equals(type) || !CommonUtil.isEmptyString(context.getName())) { // filter http auth
			try {
				errorDao.createTxn(error);
			} catch (Exception e) {
			}
		}
	}

	public void setCriterionPropertyDao(CriterionPropertyDao criterionPropertyDao) {
		this.criterionPropertyDao = criterionPropertyDao;
	}

	public void setErrorDao(ErrorDao errorDao) {
		this.errorDao = errorDao;
	}
}
