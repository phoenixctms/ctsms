// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;

import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.AuthToken;
import org.phoenixctms.ctsms.domain.AuthTokenDao;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.SecretStore;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.UserInheritedVO;
import org.springframework.ldap.CommunicationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.CompressionCodec;
import io.jsonwebtoken.CompressionCodecs;
import io.jsonwebtoken.Header;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

/**
 * JWTs: what they carry, what is refused, and the logins with them.
 */
public class AuthTokenManagerTest {

	private static final String USER_PASSWORD = CryptoUtil_keyDerivationTest.USER_PASSWORD;
	private static final String DEPARTMENT_PASSWORD = CryptoUtil_keyDerivationTest.DEPARTMENT_PASSWORD;
	private static final String METHOD = "org.phoenixctms.ctsms.service.shared.SelectionSetService.getAllDepartments";
	private static final String LOGON_METHOD = "org.phoenixctms.ctsms.service.shared.ToolsService.logon";
	private static final String ISSUE_JWT_METHOD = "org.phoenixctms.ctsms.service.shared.ToolsService.issueJwt";
	private AuthTokenManager authTokenManager;
	private Authenticator authenticator;
	private Department department;
	private User user;
	private Password password;
	private HashMap<Long, User> users;
	private HashMap<Long, Password> lastPasswords;
	private HashMap<String, AuthToken> authTokens;
	// what the directory (LDAP) says: the answer, or the exception
	private Object directory;
	private int directoryCalls;
	private long ids;
	private int touched;

	@BeforeMethod
	public void create() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(60000l, 100);
		users = new HashMap<Long, User>();
		lastPasswords = new HashMap<Long, Password>();
		authTokens = new HashMap<String, AuthToken>();
		ids = 1l;
		touched = 0;
		directory = true;
		directoryCalls = 0;
		PasswordDao passwordDao = (PasswordDao) Proxy.newProxyInstance(PasswordDao.class.getClassLoader(), new Class[] { PasswordDao.class }, (proxy, method, args) -> {
			switch (method.getName()) {
				case "findLastPassword":
					return lastPasswords.get(args[0]);
				case "refresh":
				case "update":
					return null;
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
		AuthTokenDao authTokenDao = (AuthTokenDao) Proxy.newProxyInstance(AuthTokenDao.class.getClassLoader(), new Class[] { AuthTokenDao.class }, (proxy, method, args) -> {
			switch (method.getName()) {
				case "create":
					AuthToken authToken = (AuthToken) args[0];
					authToken.setId(ids++);
					authTokens.put(authToken.getTokenHash(), authToken);
					return authToken;
				case "searchUniqueTokenHash":
					return authTokens.get(args[0]);
				case "findByPassword":
					return authTokens.values().stream().filter(token -> token.getPassword().getId().equals(args[0])).collect(java.util.stream.Collectors.toList());
				case "load":
					return authTokens.values().stream().filter(token -> token.getId().equals(args[0])).findFirst().orElse(null);
				case "update":
					touched++;
					return null;
				case "remove":
					authTokens.remove(((AuthToken) args[0]).getTokenHash());
					return null;
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
		UserDao userDao = (UserDao) Proxy.newProxyInstance(UserDao.class.getClassLoader(), new Class[] { UserDao.class }, (proxy, method, args) -> {
			switch (method.getName()) {
				case "searchUniqueName":
					return users.values().stream().filter(user -> user.getName().equals(args[1])).findFirst().orElse(null);
				case "load":
					return users.get(args[0]);
				case "refresh":
				case "lock":
					return null;
				case "toUserInheritedVO":
					UserInheritedVO inheritedUser = new UserInheritedVO();
					inheritedUser.setLocked(false);
					inheritedUser.setLockedUntrusted(false);
					return inheritedUser;
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
		authTokenManager = new AuthTokenManager();
		authTokenManager.setPasswordDao(passwordDao);
		authTokenManager.setAuthTokenDao(authTokenDao);
		authTokenManager.setTransactionManager((PlatformTransactionManager) Proxy.newProxyInstance(PlatformTransactionManager.class.getClassLoader(),
				new Class[] { PlatformTransactionManager.class }, (proxy, method, args) -> null));
		authenticator = new Authenticator();
		authenticator.setPasswordDao(passwordDao);
		authenticator.setUserDao(userDao);
		authenticator.setAuthTokenManager(authTokenManager);
		authenticator.setLdapService(new LdapService() {

			@Override
			public boolean authenticate(String provider, AuthenticationVO auth) {
				directoryCalls++;
				if (directory instanceof RuntimeException) {
					throw (RuntimeException) directory;
				}
				return (Boolean) directory;
			}
		});
		department = CryptoUtil_keyDerivationTest.currentDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		user = createUser();
		password = lastPasswords.get(user.getId());
	}

	@AfterMethod
	public void restore() {
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(null, null);
	}

	private User createUser() throws Exception {
		User user = CryptoUtil_keyDerivationTest.user(department);
		user.setAuthMethod(AuthenticationType.LOCAL);
		users.put(user.getId(), user);
		changePassword(user, USER_PASSWORD);
		return user;
	}

	private Password changePassword(User user, String plainPassword) throws Exception {
		Password password = CryptoUtil_keyDerivationTest.currentPassword(user, plainPassword, DEPARTMENT_PASSWORD, null);
		password.setPreviousPassword(lastPasswords.get(user.getId()));
		lastPasswords.put(user.getId(), password);
		user.addPasswords(password);
		return password;
	}

	private MasterKey masterKey(Password password) throws Exception {
		return CryptoUtil.decryptStoredKey(password, CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD));
	}

	private String issue(Password password, String audience, Long validityPeriodSecs) throws Exception {
		return authTokenManager.issue(password, audience == null ? masterKey(password) : null, audience, validityPeriodSecs, "test", null);
	}

	private void assertRefused(String jwt, String reason) {
		try {
			authTokenManager.verify(jwt);
		} catch (AuthenticationException e) {
			Assert.assertEquals(e.getErrorCode(), AuthenticationExceptionCodes.INVALID_JWT);
			if (reason != null) {
				Assert.assertEquals(e.getCause().getMessage(), reason);
			}
			return;
		}
		Assert.fail("accepted");
	}

	private static String payload(String jwt) {
		return new String(Base64.getUrlDecoder().decode(jwt.split("\\.")[1]), StandardCharsets.UTF_8);
	}

	private static String withPayload(String jwt, String payload) {
		String[] parts = jwt.split("\\.");
		return parts[0] + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + "." + parts[2];
	}

	private JwtBuilder forge(Password password) {
		return Jwts.builder().setSubject(Long.toString(password.getUser().getId())).claim("pid", Long.toString(password.getId()))
				.setIssuer(Settings.getInstanceName())
				.setExpiration(new Date(System.currentTimeMillis() + 60000l));
	}

	private String authenticationError(String jwt, String realm, String serviceMethod) throws Exception {
		CoreUtil.clearUserContext();
		AuthenticationVO auth = new AuthenticationVO();
		auth.setJwt(jwt);
		auth.setRealm(realm);
		auth.setHost("127.0.0.1");
		try {
			authenticator.authenticate(auth, serviceMethod);
		} catch (AuthenticationException e) {
			return e.getErrorCode();
		}
		Assert.assertNull(auth.getPassword());
		return null;
	}

	@Test
	public void testJwtCarriesNoPassword() throws Exception {
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		String jwt = issue(password, null, 60l);
		String payload = payload(jwt);
		Assert.assertFalse(payload.contains(USER_PASSWORD));
		Assert.assertFalse(payload.contains(Base64.getUrlEncoder().withoutPadding().encodeToString(masterKey(password).getEncoded())));
		Assert.assertEquals(new String(Base64.getUrlDecoder().decode(jwt.split("\\.")[0]), StandardCharsets.UTF_8), "{\"alg\":\"HS256\"}");
		Assert.assertEquals(AuthTokenManager.getSubject(jwt), Long.toString(user.getId()));
		Assert.assertEquals(AuthTokenManager.getUsername(jwt), user.getName());
		Assert.assertTrue(AuthTokenManager.isExpiring(jwt));
		Assert.assertTrue(authTokens.isEmpty());
		AuthTokenManager.Login login = authTokenManager.verify(jwt);
		Assert.assertSame(login.getUser(), user);
		Assert.assertEquals(login.getKeys().getDepartmentPasswordKey(password, null, department).getPlainPassword(), DEPARTMENT_PASSWORD);
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
	}

	@Test
	public void testTamperedJwtsAreRefused() throws Exception {
		String jwt = issue(password, null, 60l);
		Password other = lastPasswords.get(createUser().getId());
		assertRefused(null, null);
		assertRefused("", null);
		assertRefused("x", null);
		String[] parts = jwt.split("\\.");
		assertRefused(parts[0] + "." + parts[1] + ".", null);
		assertRefused(withPayload(jwt, payload(jwt).replace("\"exp\":", "\"exp\":9")), null);
		// another user, or another row
		assertRefused(withPayload(jwt, payload(jwt).replace("\"sub\":\"" + user.getId(), "\"sub\":\"" + other.getUser().getId())), "not of the last password of the user");
		assertRefused(withPayload(jwt, payload(jwt).replace("\"sub\":\"" + user.getId(), "\"sub\":\"" + other.getUser().getId())
				.replace("\"pid\":\"" + password.getId(), "\"pid\":\"" + other.getId())), null);
		// not signed
		assertRefused(forge(password).claim("key", "x").compact(), null);
		// signed with the key itself or another one
		assertRefused(forge(password).signWith(new javax.crypto.spec.SecretKeySpec(password.getTokenKey(), "HmacSHA256"), SignatureAlgorithm.HS256).compact(), null);
		assertRefused(forge(password).signWith(CryptoUtil.createTokenSignatureKey(other.getTokenKey()), SignatureAlgorithm.HS256).compact(), null);
		// expired
		assertRefused(issue(password, null, -1l), null);
	}

	/**
	 * A small JWT can be of any size decompressed: not even one with a passing signature is.
	 */
	@Test
	public void testCompressedJwtsAreRefused() throws Exception {
		java.security.Key signatureKey = CryptoUtil.createTokenSignatureKey(password.getTokenKey());
		for (CompressionCodec codec : new CompressionCodec[] { CompressionCodecs.DEFLATE, CompressionCodecs.GZIP }) {
			// the claims cannot be read without decompressing them
			assertRefused(forge(password).setAudience(CommonUtil.QUERY_TEXT_REALM).compressWith(codec).signWith(signatureKey, SignatureAlgorithm.HS256).compact(),
					"not a JWT of this format");
			// readable claims, but the header says compressed: refused by the parser, before the signature is checked
			String jwt = forge(password).setAudience(CommonUtil.QUERY_TEXT_REALM).setHeaderParam(Header.COMPRESSION_ALGORITHM, codec.getAlgorithmName())
					.signWith(signatureKey, SignatureAlgorithm.HS256).compact();
			assertRefused(jwt, "compressed");
			assertRefused(jwt.substring(0, jwt.lastIndexOf('.') + 1) + "x", "compressed");
		}
		// the same one without the header is fine
		authTokenManager.verify(forge(password).setAudience(CommonUtil.QUERY_TEXT_REALM).signWith(signatureKey, SignatureAlgorithm.HS256).compact());
	}

	@Test
	public void testJwtWithoutPassingKeyIsRefused() throws Exception {
		java.security.Key signatureKey = CryptoUtil.createTokenSignatureKey(password.getTokenKey());
		assertRefused(forge(password).signWith(signatureKey, SignatureAlgorithm.HS256).compact(), "no key of the password");
		assertRefused(forge(password).claim("key", "").signWith(signatureKey, SignatureAlgorithm.HS256).compact(), null);
		assertRefused(forge(password).setAudience("other").signWith(signatureKey, SignatureAlgorithm.HS256).compact(), "unknown audience");
		// the key of the same user in another row, encrypted with the same token key: bound to the row
		Password next = changePassword(user, USER_PASSWORD);
		next.setTokenKey(password.getTokenKey());
		String key = Base64.getUrlEncoder().withoutPadding().encodeToString(CryptoUtil.encryptTokenPasswordKey(password, masterKey(password)));
		assertRefused(forge(next).claim("key", key).signWith(signatureKey, SignatureAlgorithm.HS256).compact(), null);
		// a key that is not the one of the password is not even issued
		Assert.assertThrows(IllegalArgumentException.class, () -> CryptoUtil.encryptTokenPasswordKey(next, masterKey(password)));
		Assert.assertThrows(IllegalArgumentException.class, () -> authTokenManager.issue(next, null, null, 60l, null, null));
	}

	@Test
	public void testJwtWithoutExpiryEndsWithItsRow() throws Exception {
		String jwt = issue(password, null, null);
		String calendarJwt = issue(password, CommonUtil.DUTYROSTER_ICS_REALM, null);
		Assert.assertFalse(AuthTokenManager.isExpiring(jwt));
		Assert.assertEquals(authTokens.size(), 2);
		AuthTokenManager.Login login = authTokenManager.verify(jwt);
		Assert.assertEquals(login.getAuthToken().getDescription(), "test");
		Assert.assertTrue(authTokenManager.isRegistered(jwt, user));
		Assert.assertFalse(authTokenManager.isRegistered(jwt, createUser()));
		// the use is noted once an hour
		authTokenManager.touch(login.getAuthToken(), "10.0.0.1");
		authTokenManager.touch(login.getAuthToken(), "10.0.0.2");
		Assert.assertEquals(touched, 1);
		Assert.assertEquals(login.getAuthToken().getLastUsedHost(), "10.0.0.1");
		authTokenManager.remove(login.getAuthToken());
		assertRefused(jwt, "revoked");
		Assert.assertFalse(authTokenManager.isRegistered(jwt, user));
		// the others go on
		Assert.assertEquals(authTokenManager.verify(calendarJwt).getAudience(), CommonUtil.DUTYROSTER_ICS_REALM);
		// without the row a JWT that never expires cannot be made up
		assertRefused(Jwts.builder().setSubject(Long.toString(user.getId())).claim("pid", Long.toString(password.getId()))
				.setIssuer(Settings.getInstanceName())
				.setAudience(CommonUtil.DUTYROSTER_ICS_REALM).signWith(CryptoUtil.createTokenSignatureKey(password.getTokenKey()), SignatureAlgorithm.HS256).compact(), "revoked");
	}

	@Test
	public void testJwtEndsWithTheOneItWasObtainedWith() throws Exception {
		String jwt = issue(password, null, null);
		String other = issue(password, null, null);
		String obtained = obtain(jwt, null);
		// also over another one in between, and with an audience
		String next = obtain(obtained, null);
		String query = obtain(next, CommonUtil.QUERY_TEXT_REALM);
		String otherObtained = obtain(other, null);
		String independent = issue(password, null, 60l);
		String job = obtain(jwt, null, true);
		Long id = authTokenManager.verify(jwt).getAuthToken().getId();
		for (String issued : new String[] { obtained, next, query }) {
			AuthTokenManager.Login login = authTokenManager.verify(issued);
			Assert.assertNull(login.getAuthToken());
			Assert.assertEquals(login.getSourceAuthTokenId(), id);
			Assert.assertTrue(AuthTokenManager.isExpiring(issued));
		}
		Assert.assertNull(authTokenManager.verify(independent).getSourceAuthTokenId());
		authTokenManager.remove(authTokenManager.verify(jwt).getAuthToken());
		assertRefused(jwt, "revoked");
		for (String issued : new String[] { obtained, next, query }) {
			assertRefused(issued, "obtained with a revoked JWT");
		}
		for (String issued : new String[] { other, otherObtained, independent, job, obtain(job, null) }) {
			authTokenManager.verify(issued);
		}
	}

	/**
	 * A new JWT for a login with a JWT.
	 */
	private String obtain(String jwt, String realm) throws Exception {
		return obtain(jwt, realm, false);
	}

	private String obtain(String jwt, String realm, boolean job) throws Exception {
		CoreUtil.clearUserContext();
		AuthenticationVO auth = new AuthenticationVO();
		auth.setJwt(jwt);
		auth.setRealm(realm);
		auth.setHost("127.0.0.1");
		authenticator.authenticate(auth);
		try {
			return job ? authenticator.issueJobJwt() : authenticator.issueJwt(60l, null);
		} finally {
			CoreUtil.clearUserContext();
		}
	}

	@Test
	public void testPasswordChangeEndsAllJwts() throws Exception {
		String[] jwts = new String[] { issue(password, null, 60l), issue(password, null, null), issue(password, CommonUtil.DUTYROSTER_ICS_REALM, null) };
		// also with the same password again
		Password next = changePassword(user, USER_PASSWORD);
		authTokenManager.removePrevious(next);
		Assert.assertTrue(authTokens.isEmpty());
		for (String jwt : jwts) {
			assertRefused(jwt, "not of the last password of the user");
		}
	}

	@Test
	public void testDepartmentPasswordChangeKeepsJwts() throws Exception {
		String jwt = issue(password, null, null);
		DepartmentPasswordKey oldKey = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		DepartmentPasswordKey newKey = CryptoUtil.encryptDepartmentKey(department, CryptoUtil.decryptDepartmentKey(department, oldKey), "a new department password");
		CryptoUtil.reEncryptPasswords(password, oldKey, newKey);
		Assert.assertEquals(authTokenManager.verify(jwt).getKeys().getDepartmentPasswordKey(password, null, department).getPlainPassword(), "a new department password");
	}

	@Test
	public void testRowWithoutTokenKeyGetsOne() throws Exception {
		String jwt = issue(password, null, 60l);
		password.setTokenKey(null);
		assertRefused(jwt, "no JWT was issued for the password");
		jwt = issue(password, null, 60l);
		Assert.assertEquals(password.getTokenKey().length, 32);
		byte[] tokenKey = password.getTokenKey();
		authTokenManager.verify(jwt);
		issue(password, null, 60l);
		Assert.assertSame(password.getTokenKey(), tokenKey);
	}

	@Test
	public void testLoginWithJwt() throws Exception {
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		String jwt = issue(password, null, null);
		// neither the directory nor the OpenID provider is asked
		for (AuthenticationType method : Arrays.asList(AuthenticationType.LOCAL, AuthenticationType.LDAP)) {
			user.setAuthMethod(method);
			Assert.assertNull(authenticationError(jwt, null, METHOD));
			UserContext userContext = CoreUtil.getUserContext();
			Assert.assertSame(userContext.getUser(), user);
			Assert.assertNull(userContext.getPlainPassword());
			Assert.assertEquals(userContext.getPlainDepartmentPassword(), DEPARTMENT_PASSWORD);
			// a JWT gets none that lasts: longer ones are cut, not refused
			long max = AuthTokenManager.getJobValidityPeriodSecs();
			for (Long validityPeriodSecs : Arrays.asList(null, Long.MAX_VALUE, max * 2l)) {
				String issued = authenticator.issueJwt(validityPeriodSecs, null);
				Date expiration = Jwts.parserBuilder().setSigningKey(CryptoUtil.createTokenSignatureKey(password.getTokenKey())).build().parseClaimsJws(issued).getBody()
						.getExpiration();
				Assert.assertTrue(expiration.getTime() <= System.currentTimeMillis() + max * 1000l);
				authTokenManager.verify(issued);
			}
			Claims claims = Jwts.parserBuilder().setSigningKey(CryptoUtil.createTokenSignatureKey(password.getTokenKey())).build()
					.parseClaimsJws(authenticator.issueJwt(10l, null)).getBody();
			Assert.assertTrue(claims.getExpiration().getTime() <= System.currentTimeMillis() + 10000l);
			Assert.assertNotNull(AuthTokenManager.getSubject(authenticator.issueJobJwt()));
		}
		Assert.assertEquals(authTokens.size(), 1);
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations);
	}

	private AuthenticationVO ldapLogin(String jwt) {
		user.setAuthMethod(AuthenticationType.LDAP);
		user.setAuthProvider("test");
		AuthenticationVO auth = new AuthenticationVO();
		auth.setUsername(user.getName());
		auth.setPassword(USER_PASSWORD);
		auth.setJwt(jwt);
		auth.setHost("127.0.0.1");
		return auth;
	}

	private String logonError(AuthenticationVO auth) throws Exception {
		CoreUtil.clearUserContext();
		try {
			authenticator.logon(auth, LOGON_METHOD);
		} catch (AuthenticationException e) {
			return e.getErrorCode();
		}
		return null;
	}

	@Test
	public void testDirectoryNotAvailable() throws Exception {
		AuthenticationVO auth = ldapLogin(null);
		Assert.assertNull(logonError(auth));
		directory = new CommunicationException(new javax.naming.CommunicationException("10.1.2.3:389"));
		CoreUtil.clearUserContext();
		try {
			authenticator.logon(auth, LOGON_METHOD);
			Assert.fail("logged in without the directory");
		} catch (AuthenticationException e) {
			Assert.assertEquals(e.getErrorCode(), AuthenticationExceptionCodes.DIRECTORY_NOT_AVAILABLE);
			// the address is for the log only
			Assert.assertFalse(e.getMessage().contains("10.1.2.3"), e.getMessage());
			Assert.assertSame(e.getCause(), directory);
		}
		// other calls do not ask it
		int calls = directoryCalls;
		authenticator.authenticate(auth, METHOD);
		Assert.assertEquals(directoryCalls, calls);
		directory = false;
		Assert.assertEquals(logonError(auth), AuthenticationExceptionCodes.WRONG_REMOTE_PASSWORD);
	}

	/**
	 * A calendar link is a JWT to keep, also if its validity is set as short as the one of a session.
	 */
	@Test
	public void testCalendarLinkIsNoRenewal() {
		AuthenticationVO session = new AuthenticationVO();
		Assert.assertTrue(Authenticator.isRenewal(session, 60l));
		Assert.assertFalse(Authenticator.isRenewal(session, null));
		AuthenticationVO queryText = new AuthenticationVO();
		queryText.setRealm(CommonUtil.QUERY_TEXT_REALM);
		Assert.assertTrue(Authenticator.isRenewal(queryText, 60l));
		AuthenticationVO calendar = new AuthenticationVO();
		calendar.setRealm(CommonUtil.DUTYROSTER_ICS_REALM);
		Assert.assertFalse(Authenticator.isRenewal(calendar, 60l));
		Assert.assertFalse(Authenticator.isRenewal(calendar, null));
	}

	private String renewalError(String jwt, Long validityPeriodSecs) throws Exception {
		CoreUtil.clearUserContext();
		try {
			Assert.assertSame(authenticator.logonForJwt(ldapLogin(jwt), validityPeriodSecs, ISSUE_JWT_METHOD).getPassword(), lastPasswords.get(user.getId()));
		} catch (AuthenticationException e) {
			return e.getErrorCode();
		}
		// the new JWT has the key of the session's password
		authTokenManager.verify(authenticator.issueJwt(validityPeriodSecs, null));
		return null;
	}

	/**
	 * The directory is asked at the login only: an open session, which has the JWT of it, goes on without.
	 */
	@Test
	public void testOpenSessionGoesOnWithoutDirectory() throws Exception {
		String notAvailable = AuthenticationExceptionCodes.DIRECTORY_NOT_AVAILABLE;
		String jwt = issue(password, null, 60l);
		directory = new CommunicationException(new javax.naming.CommunicationException("10.1.2.3:389"));
		Assert.assertNull(renewalError(jwt, 60l));
		// a page opened after the JWT of the last one expired
		String expired = issue(password, null, -1l);
		Assert.assertNull(renewalError(expired, 60l));
		assertRefused(expired, null);
		Assert.assertEquals(directoryCalls, 0);
		// a user who was removed there
		directory = false;
		Assert.assertNull(renewalError(jwt, 60l));
		Assert.assertEquals(directoryCalls, 0);
		directory = new CommunicationException(new javax.naming.CommunicationException("10.1.2.3:389"));
		// not the login itself, whatever JWT is there
		Assert.assertEquals(logonError(ldapLogin(jwt)), notAvailable);
		// not without the JWT of a login: POST tools/login
		Assert.assertEquals(renewalError(null, 60l), notAvailable);
		// no JWT to keep
		Assert.assertEquals(renewalError(jwt, null), notAvailable);
		Assert.assertEquals(renewalError(jwt, AuthTokenManager.getJobValidityPeriodSecs() + 1l), notAvailable);
		// nor with one that is not of a session of the user
		Assert.assertEquals(renewalError("x", 60l), notAvailable);
		Assert.assertEquals(renewalError(withPayload(jwt, payload(jwt).replace("\"exp\":", "\"exp\":9")), 60l), notAvailable);
		Assert.assertEquals(renewalError(issue(password, CommonUtil.QUERY_TEXT_REALM, 60l), 60l), notAvailable);
		Assert.assertEquals(renewalError(issue(password, null, null), 60l), notAvailable);
		Assert.assertEquals(renewalError(issue(lastPasswords.get(createUser().getId()), null, 60l), 60l), notAvailable);
		// the local password is still checked
		AuthenticationVO wrong = ldapLogin(jwt);
		wrong.setPassword(USER_PASSWORD + "x");
		CoreUtil.clearUserContext();
		try {
			authenticator.logonForJwt(wrong, 60l, ISSUE_JWT_METHOD);
			Assert.fail("wrong password");
		} catch (AuthenticationException e) {
			Assert.assertEquals(e.getErrorCode(), AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD);
		}
		// it ends with the password
		changePassword(user, USER_PASSWORD);
		Assert.assertEquals(renewalError(jwt, 60l), notAvailable);
	}

	private String callError(String jwt, String plainPassword) throws Exception {
		CoreUtil.clearUserContext();
		AuthenticationVO auth = ldapLogin(jwt);
		auth.setPassword(plainPassword);
		try {
			authenticator.authenticate(auth, METHOD);
		} catch (AuthenticationException e) {
			return e.getErrorCode();
		}
		return null;
	}

	/**
	 * Wrong passwords of the calls of an LDAP user: only the local password is checked there, so the directory cannot lock.
	 */
	@Test
	public void testWrongPasswordsOfLdapUserAreLimited() throws Exception {
		String wrong = AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD;
		String limitExceeded = AuthenticationExceptionCodes.WRONG_PASSWORD_ATTEMPT_LIMIT_EXCEEDED;
		String jwt = issue(password, null, 60l);
		password.setWrongPasswordAttemptsSinceLastSuccessfulLogon(0l);
		password.setLimitWrongPasswordAttempts(false);
		for (int i = 1; i <= 10; i++) {
			Assert.assertEquals(callError(null, USER_PASSWORD + i), wrong);
			Assert.assertEquals(password.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), i);
		}
		// no limit
		Assert.assertNull(callError(null, USER_PASSWORD));
		password.setWrongPasswordAttemptsSinceLastSuccessfulLogon(0l);
		password.setLimitWrongPasswordAttempts(true);
		password.setMaxWrongPasswordAttemptsSinceLastSuccessfulLogon(3l);
		// these do not apply to LDAP users
		password.setLimitLogons(true);
		password.setMaxSuccessfulLogons(1l);
		password.setSuccessfulLogons(100l);
		for (int i = 0; i < 4; i++) {
			Assert.assertNull(callError(null, USER_PASSWORD));
			Assert.assertEquals(callError(null, USER_PASSWORD + i), wrong);
		}
		Assert.assertEquals(callError(null, USER_PASSWORD + "x"), limitExceeded);
		Assert.assertEquals(callError(null, USER_PASSWORD), limitExceeded);
		Assert.assertEquals(password.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 4l);
		// an open session goes on, with its password only
		Assert.assertNull(callError(jwt, USER_PASSWORD));
		Assert.assertEquals(callError(jwt, USER_PASSWORD + "x"), limitExceeded);
		Assert.assertNull(renewalError(jwt, 60l));
		Assert.assertEquals(directoryCalls, 0);
		// a login at the directory is never refused for it; one the directory refuses is not counted
		directory = false;
		Assert.assertEquals(logonError(ldapLogin(null)), AuthenticationExceptionCodes.WRONG_REMOTE_PASSWORD);
		Assert.assertEquals(password.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 4l);
		directory = true;
		CoreUtil.clearUserContext();
		authenticator.logon(ldapLogin(null), LOGON_METHOD).count();
		Assert.assertEquals(password.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 0l);
		Assert.assertNull(callError(null, USER_PASSWORD));
		// a client that still has the password before is not guessing
		Password next = changePassword(user, USER_PASSWORD + "2");
		next.setWrongPasswordAttemptsSinceLastSuccessfulLogon(0l);
		Assert.assertEquals(callError(null, USER_PASSWORD), wrong);
		Assert.assertEquals(next.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 0l);
		Assert.assertEquals(callError(null, USER_PASSWORD + "x"), wrong);
		Assert.assertEquals(next.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), 1l);
	}

	@Test
	public void testLoginWithJwtOfAnAudience() throws Exception {
		String jwt = issue(password, CommonUtil.DUTYROSTER_ICS_REALM, null);
		String icsMethod = "org.phoenixctms.ctsms.service.trial.TrialService.getDutyRosterInterval";
		Assert.assertNull(AuthTokenManager.getUsername("x"));
		Assert.assertFalse(payload(jwt).contains("\"key\""));
		// for no other method, whatever realm the call names
		Assert.assertNotNull(authenticationError(jwt, null, METHOD));
		Assert.assertNotNull(authenticationError(jwt, CommonUtil.DUTYROSTER_ICS_REALM, METHOD));
		Assert.assertNull(authenticationError(jwt, CommonUtil.DUTYROSTER_ICS_REALM, icsMethod));
		// a call that needs a key fails clearly
		UserContext userContext = CoreUtil.getUserContext();
		for (int i = 0; i < 2; i++) {
			try {
				if (i == 0) {
					userContext.getDepartmentKey();
				} else {
					userContext.getPlainDepartmentPassword();
				}
				Assert.fail("a key without a password");
			} catch (AuthenticationException e) {
				Assert.assertEquals(e.getErrorCode(), AuthenticationExceptionCodes.JWT_WITHOUT_KEY);
			}
		}
		// the JWTs of another instance, with a copy of the database
		String foreign = Jwts.builder().setSubject(Long.toString(user.getId())).claim("pid", Long.toString(password.getId())).setIssuer("other/instance")
				.setAudience(CommonUtil.QUERY_TEXT_REALM).setExpiration(new Date(System.currentTimeMillis() + 60000l))
				.signWith(CryptoUtil.createTokenSignatureKey(password.getTokenKey()), SignatureAlgorithm.HS256).compact();
		assertRefused(foreign, null);
		// the JWTs of the format of before
		String outdated = Jwts.builder().setSubject(Long.toString(user.getId())).claim("username", user.getName()).setHeaderParam("pwd", "x")
				.signWith(CryptoUtil.createTokenSignatureKey(password.getTokenKey()), SignatureAlgorithm.HS256).compact();
		Assert.assertEquals(authenticationError(outdated, null, METHOD), AuthenticationExceptionCodes.INVALID_JWT);
	}

	/**
	 * The secrets with JWTs: a password change replaces them, except revoked ones, the crypto upgrade those of the format
	 * of before.
	 */
	@Test
	public void testCredentialSecrets() throws Exception {
		Path directory = Files.createTempDirectory("ctsms-secrets");
		String previousSecretsPath = System.getProperty(SecretStore.SECRETS_PATH_VARIABLE);
		System.setProperty(SecretStore.SECRETS_PATH_VARIABLE, directory.toAbsolutePath().toString());
		try {
			CredentialSecretRefresh refresh = new CredentialSecretRefresh();
			refresh.setAuthTokenManager(authTokenManager);
			String outdated = Jwts.builder().setSubject(Long.toString(user.getId())).claim("username", user.getName())
					.setIssuer(Settings.getInstanceName()).setIssuedAt(new Date()).setHeaderParam("pwd", "x")
					.signWith(CryptoUtil.createTokenSignatureKey(password.getTokenKey()), SignatureAlgorithm.HS256).compact();
			String revoked = issue(password, null, null);
			authTokenManager.remove(authTokenManager.verify(revoked).getAuthToken());
			SecretStore.setSecret("cron/a", "# cron\njwt=" + outdated + "\n");
			SecretStore.setSecret("cron/b", "jwt=" + issue(password, CommonUtil.QUERY_TEXT_REALM, null) + "\n");
			SecretStore.setSecret("cron/c", "jwt=" + revoked + "\n");
			SecretStore.setSecret("cron/d", "jwt=" + issue(password, null, 60l) + "\n");
			String[] before = new String[] { null, SecretStore.getSecret("cron/b"), SecretStore.getSecret("cron/c"), SecretStore.getSecret("cron/d") };
			ArrayList<String> unreadable = new ArrayList<String>();
			Assert.assertEquals(CredentialSecretRefresh.getJwtSecrets(unreadable).get(user.getId()).size(), 4);
			Assert.assertTrue(unreadable.isEmpty());
			Assert.assertNotNull(refresh.getJwtSecretError("cron/a"));
			DepartmentPasswordKey key = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
			// the password was changed after it was issued: it was not accepted before the upgrade either
			String withOutdated = SecretStore.getSecret("cron/a");
			password.setTimestamp(new Timestamp(System.currentTimeMillis() + 60000l));
			refresh.replaceOutdatedJwts(user, key, CredentialSecretRefresh.getJwtSecrets(unreadable).get(user.getId()));
			Assert.assertEquals(SecretStore.getSecret("cron/a"), withOutdated);
			// the timestamp is the one of the password before: when it was changed is not known
			password.setTimestamp(new Timestamp(System.currentTimeMillis() - 60000l));
			Password previousPassword = Password.Factory.newInstance();
			previousPassword.setTimestamp(password.getTimestamp());
			password.setPreviousPassword(previousPassword);
			refresh.replaceOutdatedJwts(user, key, CredentialSecretRefresh.getJwtSecrets(unreadable).get(user.getId()));
			Assert.assertEquals(SecretStore.getSecret("cron/a"), withOutdated);
			password.setPreviousPassword(null);
			// the secret gets a JWT for another audience before the new one is written, after the commit
			HashSet<String> rows = new HashSet<String>(authTokens.keySet());
			String restricted = "jwt=" + issue(password, CommonUtil.QUERY_TEXT_REALM, null);
			TransactionSynchronizationManager.initSynchronization();
			try {
				refresh.replaceOutdatedJwts(user, key, CredentialSecretRefresh.getJwtSecrets(unreadable).get(user.getId()));
				SecretStore.setSecret("cron/a", restricted);
				for (TransactionSynchronization synchronization : TransactionSynchronizationManager.getSynchronizations()) {
					synchronization.afterCommit();
				}
			} finally {
				TransactionSynchronizationManager.clearSynchronization();
			}
			Assert.assertEquals(SecretStore.getSecret("cron/a"), restricted);
			SecretStore.setSecret("cron/a", withOutdated + "\n");
			authTokens.keySet().retainAll(rows);
			// the crypto upgrade
			refresh.replaceOutdatedJwts(user, key, CredentialSecretRefresh.getJwtSecrets(unreadable).get(user.getId()));
			Assert.assertNull(refresh.getJwtSecretError("cron/a"));
			Assert.assertTrue(SecretStore.getSecret("cron/a").startsWith("# cron\n"));
			String upgraded = SecretStore.getSecret("cron/a");
			Assert.assertEquals(SecretStore.getSecret("cron/b"), before[1]);
			Assert.assertEquals(SecretStore.getSecret("cron/c"), before[2]);
			Assert.assertEquals(refresh.getJwtSecretError("cron/c"), "revoked");
			Assert.assertNull(refresh.getJwtSecretError("cron/d"));
			// a second run changes nothing
			refresh.replaceOutdatedJwts(user, key, CredentialSecretRefresh.getJwtSecrets(unreadable).get(user.getId()));
			Assert.assertEquals(SecretStore.getSecret("cron/a"), upgraded);
			Assert.assertEquals(authTokens.size(), 2);
			// a password change
			changePassword(user, "the new password");
			refresh.afterUserPasswordChange(user, "the new password", DEPARTMENT_PASSWORD, null);
			Assert.assertNull(refresh.getJwtSecretError("cron/a"));
			Assert.assertNull(refresh.getJwtSecretError("cron/b"));
			Assert.assertEquals(AuthTokenManager.getJwtAudience(SecretStore.getSecret("cron/b").substring("jwt=".length())), CommonUtil.QUERY_TEXT_REALM);
			Assert.assertEquals(SecretStore.getSecret("cron/c"), before[2]);
			Assert.assertEquals(SecretStore.getSecret("cron/d"), before[3]);
			Assert.assertEquals(authTokens.size(), 2);
			for (AuthToken authToken : authTokens.values()) {
				Assert.assertSame(authToken.getPassword(), lastPasswords.get(user.getId()));
				Assert.assertTrue(authToken.getDescription().startsWith("cron/"));
			}
		} finally {
			if (previousSecretsPath != null) {
				System.setProperty(SecretStore.SECRETS_PATH_VARIABLE, previousSecretsPath);
			} else {
				System.clearProperty(SecretStore.SECRETS_PATH_VARIABLE);
			}
			try (java.util.stream.Stream<Path> files = Files.walk(directory)) {
				files.sorted(java.util.Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
			}
		}
	}
}
