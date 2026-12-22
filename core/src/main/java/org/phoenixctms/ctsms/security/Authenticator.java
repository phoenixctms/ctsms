package org.phoenixctms.ctsms.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.PrivateKey;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import javax.crypto.SecretKey;

import org.apache.commons.codec.binary.Base64;
import org.phoenixctms.ctsms.UserContext;
import org.hibernate.LockMode;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.KeyPairDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.TrustedDevice;
import org.phoenixctms.ctsms.domain.TrustedDeviceDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.service.shared.InputFieldService;
import org.phoenixctms.ctsms.service.shared.SearchService;
import org.phoenixctms.ctsms.service.shared.SelectionSetService;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.service.trial.TrialService;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CheckIDUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.ProtectedMessageArgument;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.LdapEntryVO;
import org.phoenixctms.ctsms.vo.PasswordInVO;
import org.phoenixctms.ctsms.vo.PasswordOutVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtParserBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SigningKeyResolverAdapter;

public class Authenticator {

	private final static Logger logger = LoggerFactory.getLogger(Authenticator.class);

	private static String obfuscateWrongPassword(String password) {
		return CoreUtil.OBFUSCATED_STRING;
	}

	private PasswordDao passwordDao;
	private TrustedDeviceDao trustedDeviceDao;
	private UserDao userDao;
	private DepartmentDao departmentDao;
	private KeyPairDao keyPairDao;
	private JournalEntryDao journalEntryDao;
	private LdapService ldapService;
	private OidcService oidcService;
	private CredentialSecretRefresh credentialSecretRefresh;
	private PasswordUnlocker passwordUnlocker;
	private final static String JWT_PWD_HEADER_KEY = "pwd";
	// how the signing key comes from the department key (see CryptoUtil.createJwtKey); JWTs from before have none
	private final static String JWT_KEY_VERSION_HEADER_KEY = "kv";
	private final static String JWT_USERNAME_CLAIM = "username";
	private final static HashSet<String> DUTYROSTER_ICS_METHODS = new HashSet<String>();
	static {
		DUTYROSTER_ICS_METHODS.add(CoreUtil.getServiceMethodName(TrialService.class, "getDutyRosterInterval"));
		// the identity and locale for the calendar name
		DUTYROSTER_ICS_METHODS.add(CoreUtil.getServiceMethodName(ToolsService.class, "getAuthenticatedUser"));
	}
	private final static HashSet<String> QUERY_TEXT_METHODS = new HashSet<String>();
	static {
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(TrialService.class, "getInquiryList"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(TrialService.class, "getProbandListEntryTagList"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(TrialService.class, "getEcrfFieldList"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(InputFieldService.class, "getInputFieldList"));
		// which inquiries, eCRF fields and proband list attributes use an input field, and the trials to look them up in
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(InputFieldService.class, "getInquiryList"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(InputFieldService.class, "getEcrfFieldList"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(InputFieldService.class, "getProbandListEntryTagList"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(TrialService.class, "getTrialList"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(SearchService.class, "parseCriterionText"));
		// search/{module}/facet: the property names, the options and stored texts matching a term, and the group as JSON
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(SelectionSetService.class, "getCriterionProperties"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(ToolsService.class, "completeInputFieldSelectionSetValue"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(ToolsService.class, "completeInputFieldTextValue"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(ToolsService.class, "completeAlphaIdCode"));
		// the visits and proband groups of the visit and group criteria
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(ToolsService.class, "completeTrialVisit"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(ToolsService.class, "completeTrialProbandGroup"));
		QUERY_TEXT_METHODS.add(CoreUtil.getServiceMethodName(SearchService.class, "formatCriterionText"));
	}

	public String issueJwt(AuthenticationVO auth, Long validityPeriodSecs) throws Exception {
		return buildJwtFromUserContext(validityPeriodSecs);
	}

	public String buildJwtFromUserContext(Long validityPeriodSecs) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		User user = CoreUtil.getUser();
		if (user == null) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.AUTHENTICATION_REQUIRED);
		}
		String plainPassword = userContext.getPlainPassword();
		if (plainPassword == null) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.AUTHENTICATION_REQUIRED);
		}
		String audience = null;
		if (CommonUtil.DUTYROSTER_ICS_REALM.equals(userContext.getRealm())
				|| CommonUtil.QUERY_TEXT_REALM.equals(userContext.getRealm())) {
			audience = userContext.getRealm();
		}
		return buildJwt(user, plainPassword, userContext.getPrivateKey(), userContext.getDepartmentKey(), validityPeriodSecs, audience);
	}

	/**
	 * The user a JWT names (its username claim), e.g. for the lock names of DBTool tasks: the token is not verified here
	 * (the login verifies it). Null if the token cannot be read.
	 */
	public static String getJwtUsername(String jwt) {
		return getJwtStringClaim(jwt, JWT_USERNAME_CLAIM);
	}

	/**
	 * The user id a JWT names (its subject claim), which stays the same when the user is renamed: not verified here (the
	 * login verifies it). Null if the token cannot be read.
	 */
	public static String getJwtSubject(String jwt) {
		return getJwtStringClaim(jwt, "sub");
	}

	/**
	 * The instance that issued a JWT (its issuer claim): not verified here. Null if the token cannot be read.
	 */
	public static String getJwtIssuer(String jwt) {
		return getJwtStringClaim(jwt, "iss");
	}

	/**
	 * The realm a JWT is restricted to (its audience claim, e.g. the query text or duty roster realm): not verified here.
	 * Null if it has none or the token cannot be read.
	 */
	public static String getJwtAudience(String jwt) {
		return getJwtStringClaim(jwt, "aud");
	}

	/**
	 * Whether a JWT expires (has an expiration claim): not verified here. False if the token cannot be read.
	 */
	public static boolean isJwtExpiring(String jwt) {
		com.google.gson.JsonObject payload = getJwtPayload(jwt);
		return payload != null && payload.has("exp") && !payload.get("exp").isJsonNull();
	}

	private static com.google.gson.JsonObject getJwtPayload(String jwt) {
		if (jwt == null) {
			return null;
		}
		String[] parts = jwt.split("\\.");
		if (parts.length < 2) {
			return null;
		}
		try {
			com.google.gson.JsonElement payload = new com.google.gson.JsonParser()
					.parse(new String(java.util.Base64.getUrlDecoder().decode(parts[1]), java.nio.charset.StandardCharsets.UTF_8));
			return payload.isJsonObject() ? payload.getAsJsonObject() : null;
		} catch (IllegalArgumentException | com.google.gson.JsonParseException e) {
			return null;
		}
	}

	private static String getJwtStringClaim(String jwt, String claim) {
		com.google.gson.JsonObject payload = getJwtPayload(jwt);
		if (payload == null || !payload.has(claim)) {
			return null;
		}
		com.google.gson.JsonElement value = payload.get(claim);
		return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() ? value.getAsString() : null;
	}

	/**
	 * A JWT of the given user: it carries the user's password, encrypted with the user's private key, and is signed with a
	 * key derived from the department key (both keys decrypted by the caller).
	 *
	 * @param validityPeriodSecs null for a JWT that does not expire
	 * @param audience the realm the JWT is restricted to, or null
	 */
	public static String buildJwt(User user, String plainPassword, PrivateKey privateKey, SecretKey departmentKey, Long validityPeriodSecs, String audience)
			throws Exception {
		JwtBuilder jwtBuilder = Jwts.builder();
		//prevent attacks that use signed claims as starting point:
		jwtBuilder.setId(CommonUtil.generateUUID());
		//user id to lookup when verifying:
		jwtBuilder.setSubject(Long.toString(user.getId()));
		jwtBuilder.claim(JWT_USERNAME_CLAIM, user.getName());
		if (validityPeriodSecs != null) {
			//expiry, if specified
			jwtBuilder.setExpiration(new Date(System.currentTimeMillis() + validityPeriodSecs * 1000l));
		} else {
			jwtBuilder.setIssuedAt(new Date(System.currentTimeMillis()));
		}
		//prevent using JWT across instances:
		jwtBuilder.setIssuer(Settings.getInstanceName());
		if (audience != null) {
			jwtBuilder.setAudience(audience);
		}
		//encrypt the user password with the user's private key, and add it to payload:
		jwtBuilder.setHeaderParam(JWT_PWD_HEADER_KEY,
				Base64.encodeBase64String(CryptoUtil.encrypt(privateKey, plainPassword.getBytes(StandardCharsets.UTF_8))));
		//sign payload with a key derived from the user department's department key:
		jwtBuilder.setHeaderParam(JWT_KEY_VERSION_HEADER_KEY, CryptoUtil.JWT_KEY_VERSION);
		jwtBuilder.signWith(CryptoUtil.createJwtKey(departmentKey, CryptoUtil.JWT_KEY_VERSION));
		return jwtBuilder.compact();
	}

	public String[] verifyJwt(String jwt) throws Exception {
		return verifyJwt(jwt, null);
	}

	private String[] verifyJwt(String jwt, String[] audienceOut) throws Exception {
		final String[] credentials = new String[2];
		try {
			JwtParserBuilder parserBuilder = Jwts.parserBuilder();
			parserBuilder.setSigningKeyResolver(new SigningKeyResolverAdapter() {

				@Override
				public Key resolveSigningKey(JwsHeader jwsHeader, Claims claims) {
					try {
						//check for valid user id:
						User user = CheckIDUtil.checkUserId(Long.parseLong(claims.getSubject()), userDao);
						credentials[0] = user.getName();
						//decrypt the user password using the user's public key:
						String plainPassword = new String(
								CryptoUtil.decrypt(CryptoUtil.getPublicKey(user.getKeyPair().getPublicKey()), Base64.decodeBase64((String) jwsHeader.get(JWT_PWD_HEADER_KEY))),
								StandardCharsets.UTF_8);
						credentials[1] = plainPassword;
						//get the jwt signing key from the user's department key (the keys are kept for the calls that follow):
						Password lastPassword = passwordDao.findLastPassword(user.getId());
						PasswordKeys keys = CryptoUtil.isKnownPreviousPassword(lastPassword, plainPassword) ? null
								: CryptoUtil.verifyPassword(lastPassword, plainPassword);
						if (keys == null) {
							// of an earlier password of the user. A JWT of the password before (e.g. a calendar link that is
							// still polled) is remembered, so its next calls need no derivation:
							CryptoUtil.isPreviousPassword(lastPassword, plainPassword);
							throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_PASSWORD, obfuscateWrongPassword(plainPassword));
						}
						Object keyVersion = jwsHeader.get(JWT_KEY_VERSION_HEADER_KEY);
						return CryptoUtil.createJwtKey(keys.getDepartmentKey(lastPassword, plainPassword, user.getDepartment()),
								keyVersion instanceof Number ? ((Number) keyVersion).longValue() : CryptoUtil.JWT_KEY_VERSION_LEGACY);
					} catch (Exception e) {
						throw new RuntimeException(e);
					}
				}
			});
			//verify if jwt is authentic:
			Jws<Claims> jws = parserBuilder.build().parseClaimsJws(jwt);
			if (audienceOut != null && audienceOut.length > 0) {
				audienceOut[0] = jws.getBody().getAudience();
			}
		} catch (Throwable t) {
			if (t instanceof RuntimeException && t.getCause() instanceof PasswordCheckBusyException) {
				// not the fault of the JWT
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY);
			}
			AuthenticationException e = L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.INVALID_JWT, new ProtectedMessageArgument(jwt));
			if (t instanceof RuntimeException) {
				e.initCause(t.getCause());
			} else {
				e.initCause(t);
			}
			throw e;
		}
		return credentials;
	}

	private String resolveCredentialsFromJwt(AuthenticationVO auth) throws Exception {
		if (!CommonUtil.isEmptyString(auth.getJwt()) && CommonUtil.isEmptyString(auth.getUsername())) {
			String[] audienceOut = new String[1];
			String[] credentials = verifyJwt(auth.getJwt(), audienceOut);
			auth.setUsername(credentials[0]);
			auth.setPassword(credentials[1]);
			// credentials of a jwt never come with a remembered device, also not when this object is authenticated again
			// (then username and password are already filled in):
			auth.setDeviceToken(null);
			return audienceOut[0];
		}
		return null;
	}

	public Authenticator() {
	}

	public Password authenticate(AuthenticationVO auth, boolean logon) throws Exception {
		return authenticate(auth, logon, null);
	}

	public Password authenticate(AuthenticationVO auth, boolean logon, String methodName) throws Exception {
		if (auth != null && (auth.getUsername() != null || !CommonUtil.isEmptyString(auth.getJwt()))) {
			boolean jwtCredentials = !CommonUtil.isEmptyString(auth.getJwt()) && CommonUtil.isEmptyString(auth.getUsername());
			String jwtAudience = resolveCredentialsFromJwt(auth);
			if (CommonUtil.DUTYROSTER_ICS_REALM.equals(jwtAudience)
					&& (methodName == null || !DUTYROSTER_ICS_METHODS.contains(methodName))) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.INVALID_JWT, new ProtectedMessageArgument(auth.getJwt()));
			}
			if (CommonUtil.QUERY_TEXT_REALM.equals(jwtAudience)
					&& (methodName == null || !QUERY_TEXT_METHODS.contains(methodName))) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.INVALID_JWT, new ProtectedMessageArgument(auth.getJwt()));
			}
			User user = null;
			try {
				user = (User) userDao.searchUniqueName(UserDao.TRANSFORM_NONE, auth.getUsername());
			} catch (Throwable t) {
				AuthenticationException e = L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.UNKNOWN_USER, auth.getUsername());
				e.initCause(t);
				throw e;
			}
			UserContext userContext = CoreUtil.getUserContext();
			userContext.setUser(user, userDao.toUserInheritedVO(user));
			userContext.setHost(auth.getHost());
			userContext.setRealm(auth.getRealm());
			userContext.setMethodName(methodName);
			userContext.setJwtAudience(jwtAudience);
			if (!CommonUtil.isEmptyString(auth.getLocale())) {
				if (!CoreUtil.checkSupportedLocale(auth.getLocale())) {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.UNSUPPORTED_LOCALE, auth.getLocale());
				}
				userContext.setLocale(CommonUtil.localeFromString(auth.getLocale()));
			}
			if (user == null) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.UNKNOWN_USER, auth.getUsername());
			}
			if (user.isDeferredDelete()) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.USER_MARKED_FOR_DELETION, auth.getUsername());
			}
			if (userContext.getInheritedUser().getLocked()) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.USER_LOCKED, auth.getUsername());
			}
			if (userContext.getInheritedUser().getLockedUntrusted() && !CoreUtil.checkHostIp(auth.getHost())) {
				if (CommonUtil.isEmptyString(auth.getHost())) {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NO_HOST, auth.getUsername());
				} else {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.HOST_NOT_ALLOWED_OR_UNKNOWN_HOST, auth.getUsername(), auth.getHost());
				}
			}
			// OTP challenge is started by ToolsService.logon; do not reject that path.
			if (auth.isOtpRequired()
					&& CommonUtil.isEmptyString(auth.getJwt())
					&& !CoreUtil.getServiceMethodName(ToolsService.class, "logon").equals(methodName)) {
				Password lastPassword = passwordDao.findLastPassword(user.getId());
				if (lastPassword != null && lastPassword.isEnable2fa()) {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.API_2FA_NOT_SUPPORTED);
				}
			}
			if (!CommonUtil.isEmptyString(auth.getIdToken()) && !AuthenticationType.OIDC.equals(user.getAuthMethod())) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NOT_OIDC_USER, auth.getUsername());
			}
			Password lastPassword;
			switch (user.getAuthMethod()) {
				case LOCAL:
					lastPassword = authenticateLocal(auth, user, logon);
					break;
				case LDAP:
					lastPassword = authenticateLdap(auth, user, logon);
					break;
				case OIDC:
					// a new JWT is no new login: the provider is not asked again
					if (logon && !CoreUtil.getServiceMethodName(ToolsService.class, "issueJwt").equals(methodName)) {
						lastPassword = authenticateOidc(auth, user);
					} else {
						lastPassword = authenticateLocal(auth, user, logon);
					}
					break;
				default:
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_AUTHENTICATION_TYPE, DefaultMessages.UNSUPPORTED_AUTHENTICATION_TYPE,
							new Object[] { user.getAuthMethod().toString() }));
			}
			if (!jwtCredentials) {
				checkTrustedDevice(auth, lastPassword, logon);
			}
			// not for a JWT, which would end itself with the first call:
			if (logon && CommonUtil.isEmptyString(auth.getJwt())) {
				replaceOutdatedKeyPair(lastPassword.getUser());
			}
			return lastPassword;
		} else {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.AUTHENTICATION_REQUIRED);
		}
	}

	private Password authenticateLdap(AuthenticationVO auth, User user, boolean logon) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		boolean ldapFailover = false;
		boolean remoteAuthenticated = false;
		if (logon && !ldapFailover) {
			try {
				// http://docs.spring.io/spring-ldap/docs/1.3.x/reference/html/user-authentication.html
				remoteAuthenticated = ldapService.authenticate(user.getAuthProvider(), auth);
			} catch (Exception e) {
				ldapFailover = Settings.getBoolean(SettingCodes.LDAP_FAILOVER, Bundle.SETTINGS, DefaultSettings.LDAP_FAILOVER);
				if (!ldapFailover) {
					throw L10nUtil.initAuthenticationException(e.getMessage());
				}
				logger.warn("LDAP authentication of user {} failed, the local password is checked instead (ldap failover): {}", auth.getUsername(), e.toString());
			}
		}
		if (!logon || remoteAuthenticated || ldapFailover) {
			Password lastPassword = passwordDao.findLastPassword(user.getId());
			userContext.setLastPassword(lastPassword);
			if (lastPassword == null) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NO_LOCAL_PASSWORD_SET, auth.getUsername());
			}
			if (logon) {
				setLogonAttempt(lastPassword, auth, now);
			}
			PasswordKeys keys = checkLocalPassword(lastPassword, auth.getPassword());
			if (keys != null) {
				// fine!
				userContext.setPlainPassword(auth.getPassword());
				userContext.setPasswordKeys(keys);
			} else if (logon && !ldapFailover) {
				if (auth.getLocalPassword() != null && auth.getLocalPassword().length() > 0) {
					keys = checkLocalPassword(lastPassword, auth.getLocalPassword());
					if (keys != null) {
						userContext.setPlainPassword(auth.getLocalPassword());
						userContext.setPasswordKeys(keys);
						PasswordInVO localPassword = new PasswordInVO();
						ServiceUtil.applyLogonLimitations(localPassword, lastPassword);
						lastPassword = ServiceUtil.createPassword(false, false, passwordDao.passwordInVOToEntity(localPassword), user, now, lastPassword, auth.getPassword(),
								userContext.getPlainDepartmentPassword(), passwordDao);
						userContext.setLastPassword(lastPassword);
						userContext.setPlainPassword(auth.getPassword());
						DerivedKeyCache.removeUser(user.getId());
						credentialSecretRefresh.afterUserPasswordChange(user, auth.getPassword(), userContext.getPlainDepartmentPassword(), null);
						PasswordOutVO passwordVO = passwordDao.toPasswordOutVO(lastPassword);
						ServiceUtil.logSystemMessage(user, passwordVO.getInheritedUser(), now, CoreUtil.getUser(), SystemMessageCodes.LOCAL_PASSWORD_CREATED, passwordVO, null,
								journalEntryDao);
					} else {
						throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD, obfuscateWrongPassword(auth.getLocalPassword()));
					}
				} else {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.LOCAL_PASSWORD_REQUIRED);
				}
			} else {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD, obfuscateWrongPassword(auth.getLocalPassword()));
			}
			if (logon) {
				setSuccessfullLogon(lastPassword, auth, now);
			}
			return lastPassword;
		} else {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_REMOTE_PASSWORD, obfuscateWrongPassword(auth.getPassword()));
		}
	}

	/**
	 * Login at the OpenID provider: the ID token tells who the user is, the local password needed to decrypt is stored with
	 * an unlock key (see PasswordUnlocker) or asked for. All other calls only check the local password.
	 */
	private Password authenticateOidc(AuthenticationVO auth, User user) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Password lastPassword = passwordDao.findLastPassword(user.getId());
		userContext.setLastPassword(lastPassword);
		if (lastPassword == null) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NO_LOCAL_PASSWORD_SET, auth.getUsername());
		}
		setLogonAttempt(lastPassword, auth, now);
		OidcService.Identity identity = oidcService.verifyIdToken(user.getAuthProvider(), auth.getIdToken(), auth.getIdTokenNonce());
		if (!user.getName().equals(identity.getUsername())) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.OIDC_LOGIN_FAILED);
		}
		checkLogonLimitations(lastPassword, true);
		String plainPassword;
		PasswordKeys keys;
		String unlockKey = identity.getUnlockKey() != null ? identity.getUnlockKey() : auth.getUnlockKey();
		if (!CommonUtil.isEmptyString(auth.getLocalPassword())) {
			plainPassword = auth.getLocalPassword();
			keys = checkLocalPassword(lastPassword, plainPassword);
			if (keys == null) {
				lastPassword.setWrongPasswordAttemptsSinceLastSuccessfulLogon(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon() + 1);
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD, obfuscateWrongPassword(plainPassword));
			}
			unlockKey = passwordUnlocker.store(lastPassword, identity.getUnlockKey(), plainPassword, now);
		} else {
			plainPassword = passwordUnlocker.unlock(lastPassword, unlockKey, now);
			// the stored password was checked when it was unlocked; here it gets its keys:
			keys = plainPassword != null ? checkLocalPassword(lastPassword, plainPassword) : null;
			if (keys == null) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.OIDC_LOCAL_PASSWORD_REQUIRED);
			}
		}
		// for the further calls of the session; only a key of the browser is handed out:
		auth.setPassword(plainPassword);
		auth.setUnlockKey(identity.getUnlockKey() == null ? unlockKey : null);
		userContext.setPlainPassword(plainPassword);
		userContext.setPasswordKeys(keys);
		setSuccessfullLogon(lastPassword, auth, now);
		return lastPassword;
	}

	private Password authenticateLocal(AuthenticationVO auth, User user, boolean logon) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Password lastPassword = passwordDao.findLastPassword(user.getId());
		userContext.setLastPassword(lastPassword);
		if (lastPassword == null) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NO_PASSWORD_SET, auth.getUsername());
		}
		if (logon) {
			setLogonAttempt(lastPassword, auth, now);
		}
		checkLogonLimitations(lastPassword, logon);
		// the password before, which was refused already: no slow check again with every call of the session
		PasswordKeys keys = !logon && isKnownPreviousPassword(lastPassword, auth.getPassword()) ? null : checkLocalPassword(lastPassword, auth.getPassword());
		if (keys == null) {
			// also for the calls after the logon: every service and REST call presents the password, so guessing is
			// limited there as well (the logon saves the password, the other calls here: a failed authentication does
			// not roll back)
			if (logon || !isPreviousPassword(lastPassword, auth.getPassword())) {
				lastPassword.setWrongPasswordAttemptsSinceLastSuccessfulLogon(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon() + 1);
				if (!logon) {
					passwordDao.update(lastPassword);
				}
			}
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_PASSWORD, obfuscateWrongPassword(auth.getPassword()));
		}
		userContext.setPlainPassword(auth.getPassword());
		userContext.setPasswordKeys(keys);
		if (logon) {
			setSuccessfullLogon(lastPassword, auth, now);
		}
		return lastPassword;
	}

	/**
	 * Logons left, wrong password attempts and expiry of the local password.
	 */
	private static void checkLogonLimitations(Password lastPassword, boolean logon) throws AuthenticationException {
		if (lastPassword.isLimitLogons() && (lastPassword.getSuccessfulLogons() - (logon ? 0 : 1)) >= lastPassword.getMaxSuccessfulLogons()) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.SUCCESSFUL_LOGON_LIMIT_EXCEEDED, lastPassword.getSuccessfulLogons(),
					lastPassword.getMaxSuccessfulLogons());
		}
		if (lastPassword.isLimitWrongPasswordAttempts()
				&& (lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon() - (logon ? 0 : 1)) >= lastPassword.getMaxWrongPasswordAttemptsSinceLastSuccessfulLogon()) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_PASSWORD_ATTEMPT_LIMIT_EXCEEDED,
					lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), lastPassword.getMaxWrongPasswordAttemptsSinceLastSuccessfulLogon());
		}
		if (lastPassword.isExpires()) {
			Date expiration = ServiceUtil.getLogonExpirationDate(lastPassword);
			if ((new Date()).compareTo(expiration) >= 0) {
				AuthenticationException exception = L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.PASSWORD_EXPIRED);
				exception.setData(expiration);
				throw exception;
			}
		}
	}

	/**
	 * Marks the call as coming from a remembered device of the user (see TrustedDeviceUtil), if it carries a valid
	 * device token and the host is outside the trusted ip ranges.
	 */
	private void checkTrustedDevice(AuthenticationVO auth, Password lastPassword, boolean logon) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		if (TrustedDeviceUtil.hasToken(auth.getDeviceToken()) && !userContext.isTrustedHostIp() && TrustedDeviceUtil.isEnabled()) {
			TrustedDevice device = trustedDeviceDao.searchUniqueDeviceToken(TrustedDeviceUtil.hashToken(auth.getDeviceToken()));
			Timestamp now = new Timestamp(System.currentTimeMillis());
			if (TrustedDeviceUtil.isValid(device, lastPassword, now)) {
				userContext.setTrustedDevice(true);
				if (logon) {
					device.setLastUsed(now);
					device.setLastUsedHost(TrustedDeviceUtil.clipColumnValue(auth.getHost()));
					trustedDeviceDao.update(device);
				}
			}
		}
	}

	/**
	 * A session or client that was open when the password changed goes on presenting the password before, with every
	 * call of a page: no guess, and counting those would lock the new password at once.
	 */
	private boolean isPreviousPassword(Password lastPassword, String plainPassword) throws AuthenticationException {
		try {
			return CryptoUtil.isPreviousPassword(lastPassword, plainPassword);
		} catch (PasswordCheckBusyException e) {
			// not checked: not counted as a guess either
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY);
		} catch (Exception e) {
			return false;
		}
	}

	private boolean isKnownPreviousPassword(Password lastPassword, String plainPassword) {
		try {
			return CryptoUtil.isKnownPreviousPassword(lastPassword, plainPassword);
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * Checks the local password of the user.
	 *
	 * @return the keys the password opens, null if it is wrong
	 */
	private PasswordKeys checkLocalPassword(Password lastPassword, String plainPassword) throws AuthenticationException {
		PasswordKeys keys;
		try {
			keys = CryptoUtil.verifyPassword(lastPassword, plainPassword);
		} catch (PasswordCheckBusyException e) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY);
		} catch (Exception e) {
			throw L10nUtil.initAuthenticationException(e.getMessage());
		}
		try {
			return keys != null ? upgradeLegacy(lastPassword, plainPassword, keys) : null;
		} catch (PasswordCheckBusyException e) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY);
		}
	}

	/**
	 * A password from before the current key derivation (see CryptoUtil.CRYPTO_VERSION) is stored again as soon as it was
	 * checked, the only moment the plain password is known; so are the private key of the user and the department's
	 * password check value and key, which the department password opens. dbtool -ucv does it for all users of the
	 * departments whose password is in the secret store. The rows are saved with the call: all their fields are written
	 * from one checked state, so concurrent calls doing the same leave any one of them readable.
	 */
	private PasswordKeys upgradeLegacy(Password lastPassword, String plainPassword, PasswordKeys keys) {
		User user = lastPassword.getUser();
		Department department = user.getDepartment();
		org.phoenixctms.ctsms.domain.KeyPair keyPair = user.getKeyPair();
		if (!CryptoUtil.isLegacy(lastPassword) && !CryptoUtil.isLegacy(department) && (keyPair == null || !CryptoUtil.isLegacy(keyPair))) {
			return keys;
		}
		try {
			// The rows were read without a lock, and a department password change or the move of the user to another
			// department stores them for another key: written back as they were read, they could not be opened any more.
			// So the locks those take (the department before the user), and everything is read again under them:
			Long departmentId = department.getId();
			long cryptoVersion = lastPassword.getCryptoVersion();
			byte[] passwordHash = lastPassword.getPasswordHash();
			byte[] encryptedDepartmentPassword = lastPassword.getEncryptedDepartmentPassword();
			if (CryptoUtil.isLegacy(department)) {
				departmentDao.refresh(department, LockMode.PESSIMISTIC_WRITE);
			}
			userDao.refresh(user, LockMode.PESSIMISTIC_WRITE);
			// the logon attempt of this call is set already, and not saved yet:
			String lastLogonAttemptHost = lastPassword.getLastLogonAttemptHost();
			Timestamp lastLogonAttemptTimestamp = lastPassword.getLastLogonAttemptTimestamp();
			passwordDao.refresh(lastPassword);
			lastPassword.setLastLogonAttemptHost(lastLogonAttemptHost);
			lastPassword.setLastLogonAttemptTimestamp(lastLogonAttemptTimestamp);
			if (keyPair != null) {
				keyPairDao.refresh(keyPair);
			}
			if (!departmentId.equals(user.getDepartment().getId()) || cryptoVersion != lastPassword.getCryptoVersion()
					|| !Arrays.equals(passwordHash, lastPassword.getPasswordHash())
					|| !Arrays.equals(encryptedDepartmentPassword, lastPassword.getEncryptedDepartmentPassword())) {
				logger.info("the password of user {} was stored again meanwhile: checked again, nothing is stored in crypto version {} by this call", user.getName(),
						CryptoUtil.CRYPTO_VERSION);
				return CryptoUtil.verifyPassword(lastPassword, plainPassword);
			}
			DepartmentPasswordKey departmentPasswordKey = keys.getDepartmentPasswordKey(lastPassword, plainPassword, department);
			if (!CryptoUtil.checkDepartmentPassword(department, departmentPasswordKey)) {
				logger.warn("the department password stored with the password of user {} is not the one of department {}: nothing is stored in the current crypto version",
						user.getName(), department.getNameL10nKey());
				return keys;
			}
			// attached entities, saved with the transaction:
			if (CryptoUtil.upgradeDepartment(department, departmentPasswordKey)) {
				logger.info("department {} stored in crypto version {}", department.getNameL10nKey(), CryptoUtil.CRYPTO_VERSION);
			}
			if (keyPair != null && CryptoUtil.upgradePrivateKey(keyPair, departmentPasswordKey)) {
				logger.info("private key of user {} stored in crypto version {}", user.getName(), CryptoUtil.CRYPTO_VERSION);
			}
			if (CryptoUtil.isLegacy(lastPassword)) {
				keys = CryptoUtil.upgradePassword(lastPassword, plainPassword, departmentPasswordKey);
				passwordDao.update(lastPassword);
				logger.info("password of user {} stored in crypto version {}", user.getName(), CryptoUtil.CRYPTO_VERSION);
			}
		} catch (PasswordCheckBusyException e) {
			throw e;
		} catch (Exception e) {
			// the password was right: the call goes on with what is stored
			logger.error("the password of user " + user.getName() + " could not be stored in crypto version " + CryptoUtil.CRYPTO_VERSION, e);
		}
		return keys;
	}

	/**
	 * A user with a key pair of a former algorithm (see CryptoUtil.KEY_PAIR_ALGORITHM) gets a new one with the login. dbtool
	 * -ucv does it for all users of the departments whose password is in the secret store.
	 */
	private void replaceOutdatedKeyPair(User user) {
		if (user.getKeyPair() == null || !CryptoUtil.isOutdated(user.getKeyPair())) {
			return;
		}
		try {
			UserContext userContext = CoreUtil.getUserContext();
			Long departmentId = user.getDepartment().getId();
			// a local password created by this login is not saved yet, and refreshing the user would undo it: a query on the
			// users saves the pending changes first
			userDao.searchUniqueName(UserDao.TRANSFORM_NONE, user.getName());
			// the lock password changes, department password changes and the move to another department take:
			userDao.refresh(user, LockMode.PESSIMISTIC_WRITE);
			if (!departmentId.equals(user.getDepartment().getId()) || user.getKeyPair() == null || !CryptoUtil.isOutdated(user.getKeyPair())) {
				return;
			}
			// a department password change that was committed before the lock:
			departmentDao.refresh(user.getDepartment());
			DepartmentPasswordKey departmentPasswordKey = userContext.getDepartmentPasswordKey();
			if (!CryptoUtil.checkDepartmentPassword(user.getDepartment(), departmentPasswordKey)) {
				logger.warn("the department password stored with the password of user {} is not the one of department {}: no new key pair", user.getName(),
						user.getDepartment().getNameL10nKey());
				return;
			}
			ServiceUtil.replaceKeyPair(user, departmentPasswordKey, new Timestamp(System.currentTimeMillis()), keyPairDao);
			userContext.resetKeyPair();
			logger.info("new key pair ({}) for user {}, JWTs issued before are not accepted any more", CryptoUtil.KEY_PAIR_ALGORITHM, user.getName());
		} catch (Exception e) {
			// the login goes on, only signing is refused
			logger.error("no new key pair for user " + user.getName(), e);
		}
	}

	public List<LdapEntryVO> search(String provider, Integer limit, String... filterArgs) {
		return ldapService.search(provider, limit, filterArgs);
	}

	public List<LdapEntryVO> searchAuth(String provider, String username) {
		return ldapService.searchAuth(provider, username);
	}

	public void setCredentialSecretRefresh(CredentialSecretRefresh credentialSecretRefresh) {
		this.credentialSecretRefresh = credentialSecretRefresh;
	}

	public void setDepartmentDao(DepartmentDao departmentDao) {
		this.departmentDao = departmentDao;
	}

	public void setKeyPairDao(KeyPairDao keyPairDao) {
		this.keyPairDao = keyPairDao;
	}

	public void setJournalEntryDao(JournalEntryDao journalEntryDao) {
		this.journalEntryDao = journalEntryDao;
	}

	public void setLdapService(LdapService ldapService) {
		this.ldapService = ldapService;
	}

	private void setLogonAttempt(Password lastPassword, AuthenticationVO auth, Timestamp now) {
		lastPassword.setLastLogonAttemptHost(auth.getHost());
		lastPassword.setLastLogonAttemptTimestamp(now);
	}

	public void setOidcService(OidcService oidcService) {
		this.oidcService = oidcService;
	}

	public void setPasswordUnlocker(PasswordUnlocker passwordUnlocker) {
		this.passwordUnlocker = passwordUnlocker;
	}

	public void setPasswordDao(PasswordDao passwordDao) {
		this.passwordDao = passwordDao;
	}

	private void setSuccessfullLogon(Password lastPassword, AuthenticationVO auth, Timestamp now) {
		lastPassword.setSuccessfulLogons(lastPassword.getSuccessfulLogons() + 1);
		lastPassword.setWrongPasswordAttemptsSinceLastSuccessfulLogon(0);
		lastPassword.setLastSuccessfulLogonHost(auth.getHost());
		lastPassword.setLastSuccessfulLogonTimestamp(now);
	}

	public void setTrustedDeviceDao(TrustedDeviceDao trustedDeviceDao) {
		this.trustedDeviceDao = trustedDeviceDao;
	}

	public void setUserDao(UserDao userDao) {
		this.userDao = userDao;
	}
}
