// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.intercept;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import org.hibernate.StaleObjectStateException;
import org.hibernate.exception.ConstraintViolationException;
import org.phoenixctms.ctsms.domain.CriterionProperty;
import org.phoenixctms.ctsms.domain.CriterionPropertyDao;
import org.phoenixctms.ctsms.domain.ErrorDao;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.PasswordCheckBusyException;
import org.phoenixctms.ctsms.service.proband.ProbandService;
import org.phoenixctms.ctsms.service.proband.ProbandServiceException;
import org.phoenixctms.ctsms.service.shared.DepartmentService;
import org.phoenixctms.ctsms.service.shared.SearchService;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.service.user.UserService;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CriteriaInVO;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.OidcRequestVO;
import org.phoenixctms.ctsms.vo.SignupInstanceInVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * The database error log gets the arguments of a failed service method with passwords, tokens and personal data masked,
 * and the arguments themselves stay untouched.
 */
public class ErrorLoggerTest {

	private final static Class[] SERVICES = new Class[] { DepartmentService.class, ProbandService.class, SearchService.class, ToolsService.class, UserService.class };
	private final static long PROTECTED_PROPERTY_ID = 1L;
	private final static long OTHER_PROPERTY_ID = 2L;

	private static CriterionInVO createCriterion(long propertyId, String stringValue, Date dateValue) {
		CriterionInVO criterion = new CriterionInVO();
		criterion.setPropertyId(propertyId);
		criterion.setStringValue(stringValue);
		criterion.setDateValue(dateValue);
		return criterion;
	}

	private static CriterionPropertyDao createCriterionPropertyDao() {
		final ArrayList<CriterionProperty> properties = new ArrayList<CriterionProperty>();
		properties.add(createProperty(PROTECTED_PROPERTY_ID, "proband.personParticulars.dateOfBirthHash"));
		properties.add(createProperty(OTHER_PROPERTY_ID, "proband.id"));
		return (CriterionPropertyDao) Proxy.newProxyInstance(ErrorLoggerTest.class.getClassLoader(), new Class[] { CriterionPropertyDao.class },
				new InvocationHandler() {

					@Override
					public Object invoke(Object proxy, Method method, Object[] args) {
						if ("findByModule".equals(method.getName())) {
							return properties;
						}
						throw new UnsupportedOperationException(method.getName());
					}
				});
	}

	private static ErrorLogger createErrorLogger(final ArrayList<org.phoenixctms.ctsms.domain.Error> errors) {
		ErrorLogger errorLogger = new ErrorLogger();
		errorLogger.setErrorDao((ErrorDao) Proxy.newProxyInstance(ErrorLoggerTest.class.getClassLoader(), new Class[] { ErrorDao.class }, new InvocationHandler() {

			@Override
			public Object invoke(Object proxy, Method method, Object[] args) {
				errors.add((org.phoenixctms.ctsms.domain.Error) args[0]);
				return args[0];
			}
		}));
		return errorLogger;
	}

	@BeforeClass
	public void setUpBundles() throws Exception {
		Constructor<L10nUtil> constructor = L10nUtil.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		L10nUtil l10nUtil = constructor.newInstance();
		l10nUtil.setServiceExceptionMessagesBundleBasename("ctsms-serviceexceptionmessages");
		l10nUtil.setAuthenticationExceptionMessagesBundleBasename("ctsms-authenticationexceptionmessages");
	}

	private static CriterionProperty createProperty(long id, String property) {
		CriterionProperty result = CriterionProperty.Factory.newInstance();
		result.setId(id);
		result.setProperty(property);
		return result;
	}

	private static Method getSearchMethod() throws NoSuchMethodException {
		return SearchService.class.getMethod("searchProband", AuthenticationVO.class, CriteriaInVO.class, Set.class, Integer.class, PSFVO.class);
	}

	@Test
	public void testLoggedNameHasNoLineBreak() {
		Assert.assertNull(ErrorLogger.toLogValue(null));
		Assert.assertEquals(ErrorLogger.toLogValue("j.doe"), "j.doe");
		Assert.assertEquals(ErrorLogger.toLogValue("x): ok\r\n2026-12-23 WARN logon (user admin\t"), "x): ok__2026-12-23 WARN logon (user admin_");
		Assert.assertEquals(ErrorLogger.toLogValue("a\u0085b\u2028c\u2029d\u0000e"), "a_b_c_d_e");
		StringBuilder name = new StringBuilder();
		for (int i = 0; i < 500; i++) {
			name.append('a');
		}
		Assert.assertEquals(ErrorLogger.toLogValue(name.toString()).length(), 103);
	}

	/**
	 * The text of an exception of the database can have the statement and the values of the row in it: neither the caller nor the database error log gets it.
	 */
	@Test
	public void testDatabaseErrorWithoutValues() throws Exception {
		String statement = "insert into proband (comment) values ('SECRET')";
		SQLException sqlException = new SQLException("Batch entry 0 " + statement + " was aborted", "23505");
		ConstraintViolationException constraintViolation = new ConstraintViolationException("could not execute batch [" + sqlException.getMessage() + "]", sqlException, statement,
				"proband_key");
		Throwable[] exceptions = new Throwable[] {
				// wrapped by the service base class, which keeps the root cause only
				new ProbandServiceException("Error performing 'ProbandService.updateProband' --> " + constraintViolation, constraintViolation),
				// when the session is flushed after the method
				new DataIntegrityViolationException(constraintViolation.getMessage(), constraintViolation),
				new CannotAcquireLockException(statement, sqlException),
				new CannotCreateTransactionException(statement, sqlException),
				new StaleObjectStateException("SECRET", 1L),
				new IllegalStateException(statement, constraintViolation)
		};
		for (Throwable exception : exceptions) {
			ArrayList<org.phoenixctms.ctsms.domain.Error> errors = new ArrayList<org.phoenixctms.ctsms.domain.Error>();
			try {
				createErrorLogger(errors).afterThrowing(getSearchMethod(), new Object[] { null, null, null, null, null }, null, exception);
				Assert.fail(exception.getClass().getName());
			} catch (ServiceException e) {
				Assert.assertEquals(e.getErrorCode(), ServiceExceptionCodes.DATABASE_ERROR);
				Assert.assertTrue(!e.getMessage().contains("SECRET") && !e.getMessage().contains("insert into"), e.getMessage());
				Assert.assertNull(e.getCause());
			}
			Assert.assertEquals(errors.size(), 1);
			String logged = errors.get(0).getMessage() + errors.get(0).getStackTrace();
			Assert.assertFalse(logged.contains("SECRET") || logged.contains("insert into"), logged);
			Assert.assertTrue(errors.get(0).getMessage().contains(exception.getClass().getName()), errors.get(0).getMessage());
			Assert.assertTrue(errors.get(0).getStackTrace().contains("testDatabaseErrorWithoutValues"), errors.get(0).getStackTrace());
		}
		Assert.assertTrue(DatabaseErrors.getDescription(exceptions[1]).endsWith(", SQL state 23505, constraint proband_key"), DatabaseErrors.getDescription(exceptions[1]));
	}

	/**
	 * They have a text for the user, or do not come from the database.
	 */
	@Test
	public void testOtherExceptionsKept() throws Exception {
		ErrorLogger errorLogger = createErrorLogger(new ArrayList<org.phoenixctms.ctsms.domain.Error>());
		for (Throwable exception : new Throwable[] { new ServiceException("modified meanwhile", new SQLException("cause")), new AuthenticationException("a"),
				new AuthorisationException("b"), new ProbandServiceException("c", new NullPointerException()), new IllegalArgumentException("d") }) {
			errorLogger.afterThrowing(getSearchMethod(), new Object[] { null, null, null, null, null }, null, exception);
		}
	}

	/**
	 * A key derivation refused within a service method is no unexpected error for the caller: the text and the code of the
	 * refused password check, as an exception every service method declares.
	 */
	@Test
	public void testPasswordCheckBusyTranslated() throws Exception {
		ErrorLogger errorLogger = createErrorLogger(new ArrayList<org.phoenixctms.ctsms.domain.Error>());
		// as it is, and as the service wraps what its method does not declare:
		for (Throwable exception : new Throwable[] { new PasswordCheckBusyException("busy"),
				new ProbandServiceException("Error performing 'x' --> busy", new PasswordCheckBusyException("busy")),
				new ServiceException("outer", new IllegalStateException("inner", new PasswordCheckBusyException("busy"))) }) {
			try {
				errorLogger.afterThrowing(getSearchMethod(), new Object[] { null, null, null, null, null }, null, exception);
				Assert.fail("not translated");
			} catch (ServiceException e) {
				Assert.assertEquals(e.getErrorCode(), AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY);
				Assert.assertEquals(e.getMessage(), "too many password checks at the moment, please try again");
				Assert.assertNull(e.getCause());
			}
		}
	}

	@Test
	public void testLongMessageClipped() throws Exception {
		// the column has 1024 characters: with a longer message the error would not be stored
		ArrayList<org.phoenixctms.ctsms.domain.Error> errors = new ArrayList<org.phoenixctms.ctsms.domain.Error>();
		ErrorLogger errorLogger = createErrorLogger(errors);
		StringBuilder message = new StringBuilder("start");
		for (int i = 0; i < 2000; i++) {
			message.append('a');
		}
		errorLogger.afterThrowing(getSearchMethod(), new Object[] { null, null, null, null, null }, null, new IllegalStateException(message.toString()));
		errorLogger.afterThrowing(getSearchMethod(), new Object[] { null, null, null, null, null }, null, new IllegalStateException("short"));
		errorLogger.afterThrowing(getSearchMethod(), new Object[] { null, null, null, null, null }, null, new IllegalStateException());
		Assert.assertEquals(errors.size(), 3);
		Assert.assertEquals(errors.get(0).getMessage().length(), 1024);
		Assert.assertTrue(errors.get(0).getMessage().startsWith("starta"));
		Assert.assertEquals(errors.get(1).getMessage(), "short");
		Assert.assertNull(errors.get(2).getMessage());
	}

	@Test
	public void testProtectedParametersExist() {
		HashSet<String> found = new HashSet<String>();
		for (Class service : SERVICES) {
			for (Method method : service.getMethods()) {
				String key = ErrorLogger.getProtectedParametersKey(service, method.getName(), method.getParameterTypes().length);
				int[] positions = ErrorLogger.PROTECTED_PARAMETERS.get(key);
				if (positions != null) {
					found.add(key);
					for (int position : positions) {
						Class type = method.getParameterTypes()[position];
						Assert.assertTrue(String.class.equals(type) || Date.class.equals(type), key + " parameter " + position + " is " + type.getName());
					}
				}
			}
		}
		Set<String> missing = new HashSet<String>(ErrorLogger.PROTECTED_PARAMETERS.keySet());
		missing.removeAll(found);
		Assert.assertTrue(missing.isEmpty(), "no such service method: " + missing);
	}

	@Test
	public void testPasswordsAndTokensMasked() throws Exception {
		Method method = UserService.class.getMethod("setPassword", AuthenticationVO.class, String.class, String.class, boolean.class);
		AuthenticationVO auth = new AuthenticationVO();
		auth.setUsername("phoenix");
		auth.setPassword("secret");
		auth.setJwt("eyJhbGciOiJIUzI1NiJ9.e30.x");
		auth.setDeviceToken("device");
		Object[] args = new Object[] { auth, "newSecret", "oldSecret", true };
		Object[] logArgs = new ErrorLogger().getLogArguments(method, args);
		AuthenticationVO logAuth = (AuthenticationVO) logArgs[0];
		Assert.assertEquals(logAuth.getUsername(), "phoenix");
		Assert.assertEquals(logAuth.getPassword(), CoreUtil.OBFUSCATED_STRING);
		Assert.assertEquals(logAuth.getJwt(), CoreUtil.OBFUSCATED_STRING);
		Assert.assertEquals(logAuth.getDeviceToken(), CoreUtil.OBFUSCATED_STRING);
		Assert.assertEquals(logArgs[1], CoreUtil.OBFUSCATED_STRING);
		Assert.assertEquals(logArgs[2], CoreUtil.OBFUSCATED_STRING);
		Assert.assertEquals(logArgs[3], true);
		// the arguments the service method got stay as they are
		Assert.assertEquals(auth.getPassword(), "secret");
		Assert.assertEquals(auth.getJwt(), "eyJhbGciOiJIUzI1NiJ9.e30.x");
		Assert.assertEquals(args[1], "newSecret");
		String xml = CoreUtil.toXML(logArgs, true);
		Assert.assertFalse(xml.contains(">secret<") || xml.contains("Secret<") || xml.contains("eyJ") || xml.contains(">device<"), xml);
	}

	@Test
	public void testPasswordResetMasked() throws Exception {
		Method method = ToolsService.class.getMethod("resetPassword", AuthenticationVO.class, String.class, String.class, String.class, String.class);
		Object[] logArgs = new ErrorLogger().getLogArguments(method, new Object[] { null, "phoenix", "token", "123456", "newSecret" });
		Assert.assertEquals(Arrays.asList(logArgs),
				Arrays.asList(new Object[] { null, "phoenix", CoreUtil.OBFUSCATED_STRING, CoreUtil.OBFUSCATED_STRING, CoreUtil.OBFUSCATED_STRING }));
	}

	@Test
	public void testOidcMasked() throws Exception {
		Method method = ToolsService.class.getMethod("getOidcToken", OidcRequestVO.class, String.class);
		OidcRequestVO request = new OidcRequestVO();
		request.setUrl("https://idp/?state=secretState");
		request.setRedirectUri("https://ctsms/oidc.jsf");
		request.setState("secretState");
		request.setNonce("secretNonce");
		request.setCodeVerifier("secretVerifier");
		String xml = CoreUtil.toXML(new ErrorLogger().getLogArguments(method, new Object[] { request, "secretCode" }), true);
		Assert.assertFalse(xml.contains("secret"), xml);
		Assert.assertTrue(xml.contains("https://ctsms/oidc.jsf"), xml);
		Assert.assertEquals(request.getState(), "secretState");
		AuthenticationVO auth = new AuthenticationVO();
		auth.setIdToken("secretToken");
		auth.setUnlockKey("secretKey");
		xml = CoreUtil.toXML(new ErrorLogger().getLogArguments(null, new Object[] { auth }), true);
		Assert.assertFalse(xml.contains("secret"), xml);
	}

	@Test
	public void testSignupSettingsMasked() throws Exception {
		SignupInstanceInVO signupInstance = new SignupInstanceInVO();
		signupInstance.setName("host");
		signupInstance.setSettings("site:\n  credentials:\n    en:\n      password: 'hidden'\n");
		String xml = CoreUtil.toXML(new ErrorLogger().getLogArguments(null, new Object[] { signupInstance }), true);
		Assert.assertTrue(xml.contains("host"), xml);
		Assert.assertFalse(xml.contains("hidden"), xml);
	}

	@Test
	public void testEmptyCredentialsStayEmpty() throws Exception {
		Method method = UserService.class.getMethod("setPassword", AuthenticationVO.class, String.class, String.class, boolean.class);
		AuthenticationVO auth = new AuthenticationVO();
		auth.setPassword("");
		Object[] logArgs = new ErrorLogger().getLogArguments(method, new Object[] { auth, "", null, true });
		Assert.assertEquals(((AuthenticationVO) logArgs[0]).getPassword(), "");
		Assert.assertNull(((AuthenticationVO) logArgs[0]).getJwt());
		Assert.assertEquals(logArgs[1], "");
		Assert.assertNull(logArgs[2]);
	}

	@Test
	public void testProbandDuplicatesNameAndDateOfBirthMasked() throws Exception {
		Method method = ProbandService.class.getMethod("getProbandDuplicates", AuthenticationVO.class, String.class, String.class, Date.class, Long.class, Integer.class);
		Object[] logArgs = new ErrorLogger().getLogArguments(method, new Object[] { null, "Max", "Mustermann", new Date(0L), 5L, 10 });
		Assert.assertEquals(Arrays.asList(logArgs),
				Arrays.asList(new Object[] { null, CoreUtil.OBFUSCATED_STRING, CoreUtil.OBFUSCATED_STRING, CoreUtil.OBFUSCATED_STRING, 5L, 10 }));
	}

	@Test
	public void testProtectedCriterionValuesMasked() throws Exception {
		ErrorLogger errorLogger = new ErrorLogger();
		errorLogger.setCriterionPropertyDao(createCriterionPropertyDao());
		Date dateOfBirth = new Date(0L);
		LinkedHashSet<CriterionInVO> criterions = new LinkedHashSet<CriterionInVO>();
		criterions.add(createCriterion(PROTECTED_PROPERTY_ID, null, dateOfBirth));
		criterions.add(createCriterion(OTHER_PROPERTY_ID, "4711", null));
		criterions.add(null);
		Object[] logArgs = errorLogger.getLogArguments(getSearchMethod(), new Object[] { null, null, criterions, null, null });
		CriterionInVO[] logCriterions = ((Collection<CriterionInVO>) logArgs[2]).toArray(new CriterionInVO[0]);
		Assert.assertEquals(logCriterions.length, 3);
		Assert.assertNull(logCriterions[2]);
		Assert.assertNull(logCriterions[0].getDateValue());
		Assert.assertEquals(logCriterions[0].getStringValue(), CoreUtil.OBFUSCATED_STRING);
		Assert.assertEquals(logCriterions[1].getStringValue(), "4711");
		// the criterions the service method got stay as they are
		Assert.assertEquals(criterions.iterator().next().getDateValue(), dateOfBirth);
	}

	@Test
	public void testCriterionValuesMaskedWithoutProperties() throws Exception {
		// the property ids cannot be loaded: no value is kept
		ArrayList<CriterionInVO> criterions = new ArrayList<CriterionInVO>();
		criterions.add(createCriterion(OTHER_PROPERTY_ID, "4711", null));
		Object[] logArgs = new ErrorLogger().getLogArguments(getSearchMethod(), new Object[] { null, null, criterions, null, null });
		Assert.assertEquals(((Collection<CriterionInVO>) logArgs[2]).iterator().next().getStringValue(), CoreUtil.OBFUSCATED_STRING);
		Assert.assertEquals(criterions.get(0).getStringValue(), "4711");
	}
}
