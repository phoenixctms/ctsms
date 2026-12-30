package org.phoenixctms.ctsms.security;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;


import org.phoenixctms.ctsms.UserContext;
import org.hibernate.LockMode;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.KeyPairDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.SignatureDao;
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
	private SignatureDao signatureDao;
	private JournalEntryDao journalEntryDao;
	private LdapService ldapService;
	private OidcService oidcService;
	private CredentialSecretRefresh credentialSecretRefresh;
	private PasswordUnlocker passwordUnlocker;
	private AuthTokenManager authTokenManager;
	// the methods the JWTs of calendar links and of the Query Agent are good for. These JWTs carry no key, so none of the
	// methods may need to decrypt anything:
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

	/**
	 * A JWT of the authenticated user, restricted to the realm of the login if it is one of a calendar link or the Query
	 * Agent.
	 *
	 * @param validityPeriodSecs null for a JWT that does not expire. A login with a JWT gets none of these, and none for
	 *            longer than a job: a stolen JWT must not become a permanent one
	 * @param description what a JWT without expiry is for (listed to revoke it), null for the default of the realm
	 */
	public String issueJwt(Long validityPeriodSecs, String description) throws Exception {
		return issueJwt(validityPeriodSecs, description, CoreUtil.getUserContext().getSourceAuthTokenId());
	}

	private String issueJwt(Long validityPeriodSecs, String description, Long sourceAuthTokenId) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		Password lastPassword = userContext.getLastPassword();
		if (CoreUtil.getUser() == null || lastPassword == null) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.AUTHENTICATION_REQUIRED);
		}
		if (userContext.isJwtLogin()) {
			long maxValidityPeriodSecs = AuthTokenManager.getJobValidityPeriodSecs();
			validityPeriodSecs = validityPeriodSecs != null ? Math.min(validityPeriodSecs, maxValidityPeriodSecs) : maxValidityPeriodSecs;
		}
		String audience = AuthTokenManager.getAudience(userContext.getRealm());
		if (description == null && CommonUtil.DUTYROSTER_ICS_REALM.equals(audience)) {
			description = L10nUtil.getMessage(MessageCodes.CALENDAR_LINK_TOKEN_DESCRIPTION, DefaultMessages.CALENDAR_LINK_TOKEN_DESCRIPTION);
		}
		String jwt = authTokenManager.issue(lastPassword, audience == null ? userContext.getPasswordKeys().getAccessKey(lastPassword, userContext.getPlainPassword()) : null,
				audience, validityPeriodSecs, description, sourceAuthTokenId);
		if (validityPeriodSecs == null) {
			ServiceUtil.logAuthTokenAdded(CoreUtil.getUser(), passwordDao.toPasswordOutVO(lastPassword), description, new Timestamp(System.currentTimeMillis()), journalEntryDao);
		}
		return jwt;
	}

	/**
	 * A JWT of the authenticated user for a job: it always expires. It is given to the process of the job only, never to
	 * the caller, so it does not end with the JWT of the login: the job could not even report that it failed.
	 */
	public String issueJobJwt() throws Exception {
		return issueJwt(AuthTokenManager.getJobValidityPeriodSecs(), null, null);
	}

	private static AuthenticationException createInvalidJwtException(AuthenticationVO auth) {
		return L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.INVALID_JWT, new ProtectedMessageArgument(auth.getJwt()));
	}

	public Authenticator() {
	}

	public Password authenticate(AuthenticationVO auth, boolean logon) throws Exception {
		return authenticate(auth, logon, null);
	}

	public Password authenticate(AuthenticationVO auth, boolean logon, String methodName) throws Exception {
		if (auth != null && (auth.getUsername() != null || !CommonUtil.isEmptyString(auth.getJwt()))) {
			// a JWT alone is a login with the JWT, in every call that presents it: nothing of it is written into auth
			AuthTokenManager.Login jwtLogin = !CommonUtil.isEmptyString(auth.getJwt()) && CommonUtil.isEmptyString(auth.getUsername())
					? authTokenManager.verify(auth.getJwt())
					: null;
			String jwtAudience = jwtLogin != null ? jwtLogin.getAudience() : null;
			if (CommonUtil.DUTYROSTER_ICS_REALM.equals(jwtAudience)
					&& (methodName == null || !DUTYROSTER_ICS_METHODS.contains(methodName))) {
				throw createInvalidJwtException(auth);
			}
			if (CommonUtil.QUERY_TEXT_REALM.equals(jwtAudience)
					&& (methodName == null || !QUERY_TEXT_METHODS.contains(methodName))) {
				throw createInvalidJwtException(auth);
			}
			User user = null;
			if (jwtLogin != null) {
				user = jwtLogin.getUser();
			} else {
				try {
					user = (User) userDao.searchUniqueName(UserDao.TRANSFORM_NONE, auth.getUsername());
				} catch (Throwable t) {
					AuthenticationException e = L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.UNKNOWN_USER, auth.getUsername());
					e.initCause(t);
					throw e;
				}
			}
			String username = user != null ? user.getName() : auth.getUsername();
			UserContext userContext = CoreUtil.getUserContext();
			userContext.setUser(user, userDao.toUserInheritedVO(user));
			userContext.setHost(auth.getHost());
			userContext.setRealm(auth.getRealm());
			userContext.setMethodName(methodName);
			userContext.setJwtLogin(jwtLogin != null);
			userContext.setJwtAudience(jwtAudience);
			userContext.setSourceAuthTokenId(jwtLogin != null ? jwtLogin.getSourceAuthTokenId() : null);
			if (!CommonUtil.isEmptyString(auth.getLocale())) {
				if (!CoreUtil.checkSupportedLocale(auth.getLocale())) {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.UNSUPPORTED_LOCALE, auth.getLocale());
				}
				userContext.setLocale(CommonUtil.localeFromString(auth.getLocale()));
			}
			if (user == null) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.UNKNOWN_USER, username);
			}
			if (user.isDeferredDelete()) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.USER_MARKED_FOR_DELETION, username);
			}
			if (userContext.getInheritedUser().getLocked()) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.USER_LOCKED, username);
			}
			if (userContext.getInheritedUser().getLockedUntrusted() && !CoreUtil.checkHostIp(auth.getHost())) {
				if (CommonUtil.isEmptyString(auth.getHost())) {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NO_HOST, username);
				} else {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.HOST_NOT_ALLOWED_OR_UNKNOWN_HOST, username, auth.getHost());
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
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NOT_OIDC_USER, username);
			}
			if (jwtLogin != null) {
				return authenticateJwt(auth, jwtLogin, user, logon);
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
			checkTrustedDevice(auth, lastPassword, logon);
			if (logon) {
				replaceOutdatedKeyPair(lastPassword);
			}
			return lastPassword;
		} else {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.AUTHENTICATION_REQUIRED);
		}
	}

	/**
	 * The last password of the user for a login: read under a lock that is held until the login is saved, so logins of the
	 * user at the same time check the limits and count one after the other. Logins of other users do not wait.
	 * <p>
	 * The user is locked before the password, like by a password change. Shared if the login does not change the user: that
	 * keeps password changes out, but does not wait for a long call of the user, whose new rows refer to the user.
	 *
	 * @param storePassword whether the login may store a new password
	 * @return null if the user has no password
	 */
	private Password lockLastPassword(User user, boolean storePassword) throws AuthenticationException {
		Password password = passwordDao.findLastPassword(user.getId());
		if (password == null) {
			return null;
		}
		Department department = user.getDepartment();
		// see upgradeLegacy, replaceOutdatedKeyPair
		boolean changesUser = storePassword || CryptoUtil.isLegacy(password) || CryptoUtil.isLegacy(department)
				|| (user.getKeyPair() != null && CryptoUtil.isOutdated(user.getKeyPair()));
		try {
			password = CryptoUtil.waitForPasswordLock(() -> {
				if (CryptoUtil.isLegacy(department)) {
					departmentDao.refresh(department, LockMode.PESSIMISTIC_WRITE);
				}
				userDao.refresh(user, changesUser ? LockMode.PESSIMISTIC_WRITE : LockMode.PESSIMISTIC_READ);
				Password lastPassword = passwordDao.findLastPassword(user.getId());
				passwordDao.refresh(lastPassword, LockMode.PESSIMISTIC_WRITE);
				return lastPassword;
			}, true);
		} catch (PasswordCheckBusyException e) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY);
		}
		// before the login changes the row, which would save it as it was read
		authTokenManager.createMissingTokenKey(password);
		return password;
	}

	/**
	 * Counts a wrong password of a call other than the login. Those check without a lock, so the row is read again under it,
	 * and the limit may be reached meanwhile. A failed authentication does not roll back.
	 */
	private void countWrongPassword(Password lastPassword) throws AuthenticationException {
		CryptoUtil.waitForPasswordLock(() -> {
			passwordDao.refresh(lastPassword, LockMode.PESSIMISTIC_WRITE);
			return lastPassword;
		}, false);
		checkLogonLimitations(lastPassword, false);
		lastPassword.setWrongPasswordAttemptsSinceLastSuccessfulLogon(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon() + 1);
		passwordDao.update(lastPassword);
	}

	/**
	 * A login with a JWT, for all kinds of users: neither the directory (LDAP) nor the OpenID provider is asked, and the
	 * password is not known. The JWT gives the keys the password opens, except one with an audience.
	 */
	private Password authenticateJwt(AuthenticationVO auth, AuthTokenManager.Login jwtLogin, User user, boolean logon) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		Password lastPassword = jwtLogin.getPassword();
		if (logon && !lastPassword.equals(lockLastPassword(user, false))) {
			// the password was changed meanwhile
			throw createInvalidJwtException(auth);
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		userContext.setLastPassword(lastPassword);
		if (logon) {
			setLogonAttempt(lastPassword, auth, now);
		}
		if (!AuthenticationType.LDAP.equals(user.getAuthMethod())) {
			checkLogonLimitations(lastPassword, logon);
		}
		if (jwtLogin.getKeys() != null) {
			userContext.setPasswordKeys(jwtLogin.getKeys());
		}
		if (jwtLogin.getAuthToken() != null) {
			authTokenManager.touch(jwtLogin.getAuthToken(), auth.getHost());
		}
		if (logon) {
			setSuccessfullLogon(lastPassword, auth, now);
		}
		return lastPassword;
	}

	private Password authenticateLdap(AuthenticationVO auth, User user, boolean logon) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		Timestamp now;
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
			Password lastPassword = logon ? lockLastPassword(user, !CommonUtil.isEmptyString(auth.getLocalPassword()))
					: passwordDao.findLastPassword(user.getId());
			now = new Timestamp(System.currentTimeMillis());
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
						lastPassword = ServiceUtil.storePassword(false, false, passwordDao.passwordInVOToEntity(localPassword), user, now, lastPassword, auth.getPassword(),
								userContext.getPlainDepartmentPassword(), keys, CoreUtil.getUser(), passwordDao, keyPairDao, journalEntryDao);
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
		if (passwordDao.findLastPassword(user.getId()) == null) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NO_LOCAL_PASSWORD_SET, auth.getUsername());
		}
		Password lastPassword;
		Timestamp now;
		OidcService.Identity identity;
		try {
			// may ask the provider: not under the lock
			identity = oidcService.verifyIdToken(user.getAuthProvider(), auth.getIdToken(), auth.getIdTokenNonce());
		} finally {
			// a refused token is an attempt too
			lastPassword = lockLastPassword(user, false);
			now = new Timestamp(System.currentTimeMillis());
			userContext.setLastPassword(lastPassword);
			setLogonAttempt(lastPassword, auth, now);
		}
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
		// the calls after the logon change nothing, unless the password is wrong (see countWrongPassword): no lock, the calls
		// of a user do not wait for each other
		Password lastPassword = logon ? lockLastPassword(user, false) : passwordDao.findLastPassword(user.getId());
		Timestamp now = new Timestamp(System.currentTimeMillis());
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
			// limited there as well (the logon saves the password, the other calls here)
			if (logon) {
				lastPassword.setWrongPasswordAttemptsSinceLastSuccessfulLogon(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon() + 1);
			} else if (!isPreviousPassword(lastPassword, auth.getPassword())) {
				countWrongPassword(lastPassword);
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
	 * A password of a former crypto version (see CryptoUtil.PASSWORD_CRYPTO_VERSION) is stored again as soon as it was
	 * checked, the only moment the plain password is known, together with the key pairs of the user (see UserKeyPairs.convert);
	 * so are the department's password check value and key, which the department password opens. dbtool -ucv does it for all
	 * users of the departments whose password is in the secret store. The rows are saved with the call.
	 */
	private PasswordKeys upgradeLegacy(Password lastPassword, String plainPassword, PasswordKeys keys) {
		User user = lastPassword.getUser();
		Department department = user.getDepartment();
		if (!CryptoUtil.isLegacy(lastPassword) && !CryptoUtil.isLegacy(department)) {
			// a private key that is still stored for the department is left, and reported at the login
			return keys;
		}
		boolean passwordStored = false;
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
			if (!departmentId.equals(user.getDepartment().getId()) || cryptoVersion != lastPassword.getCryptoVersion()
					|| !Arrays.equals(passwordHash, lastPassword.getPasswordHash())
					|| !Arrays.equals(encryptedDepartmentPassword, lastPassword.getEncryptedDepartmentPassword())) {
				logger.info("the password of user {} was stored again meanwhile: checked again, nothing is stored in the current crypto version by this call", user.getName());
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
			if (CryptoUtil.isLegacy(lastPassword)) {
				keys = CryptoUtil.upgradePassword(lastPassword, plainPassword, keys, departmentPasswordKey);
				passwordStored = true;
				passwordDao.update(lastPassword);
				UserKeyPairs.convert(user, departmentPasswordKey, keys.getSigningKey(lastPassword, plainPassword), new Timestamp(System.currentTimeMillis()), keyPairDao);
				CoreUtil.getUserContext().resetKeyPair();
				logger.info("password and key pairs of user {} stored in crypto version {}", user.getName(), CryptoUtil.PASSWORD_CRYPTO_VERSION);
			}
		} catch (PasswordCheckBusyException e) {
			throw e;
		} catch (Exception e) {
			if (passwordStored) {
				// never the password without the key pairs: rolled back
				throw new IllegalStateException("the key pairs of user " + user.getName() + " could not be stored in the current crypto version", e);
			}
			// the password was right: the call goes on with what is stored
			logger.error("the password of user " + user.getName() + " could not be stored in the current crypto version", e);
		}
		return keys;
	}

	/**
	 * A user with a key pair of a former algorithm (see CryptoUtil.KEY_PAIR_ALGORITHM) gets a new one with the login. Only if
	 * the one before is the user's (see UserKeyPairs.check). With a password of a former version it is replaced when that is
	 * stored again.
	 */
	private void replaceOutdatedKeyPair(Password lastPassword) {
		User user = lastPassword.getUser();
		if (user.getKeyPair() == null || !CryptoUtil.isOutdated(user.getKeyPair()) || CryptoUtil.isLegacy(lastPassword)) {
			return;
		}
		try {
			UserContext userContext = CoreUtil.getUserContext();
			SigningKey signingKey = userContext.getPasswordKeys().getSigningKey(lastPassword, userContext.getPlainPassword());
			// a local password created by this login is not saved yet, and refreshing the user would undo it: a query on the
			// users saves the pending changes first
			userDao.searchUniqueName(UserDao.TRANSFORM_NONE, user.getName());
			// the lock password changes take:
			userDao.refresh(user, LockMode.PESSIMISTIC_WRITE);
			org.phoenixctms.ctsms.domain.KeyPair keyPair = user.getKeyPair();
			if (keyPair == null) {
				return;
			}
			keyPairDao.refresh(keyPair);
			if (!CryptoUtil.isOutdated(keyPair) || !UserKeyPairs.isSealed(keyPair, signingKey)) {
				return;
			}
			UserKeyPairs.replaceOutdated(user, signingKey, new Timestamp(System.currentTimeMillis()), keyPairDao);
			userContext.resetKeyPair();
			logger.info("new key pair ({}) for user {}", CryptoUtil.KEY_PAIR_ALGORITHM, user.getName());
		} catch (Exception e) {
			// the login goes on, only signing is refused
			logger.error("no new key pair for user " + user.getName(), e);
		}
	}

	/**
	 * After a login with the password, the only one who can do it: whether somebody changed the key pairs of the user, or added
	 * signatures in the user's name (see UserKeyPairs). That is journaled; the login goes on.
	 *
	 * @return false if something is wrong, or if the check could not finish: a changed row may be the reason
	 */
	public boolean checkKeyPairs(Password lastPassword) {
		User user = lastPassword.getUser();
		UserContext userContext = CoreUtil.getUserContext();
		if (userContext.isJwtLogin() || CryptoUtil.isLegacy(lastPassword)) {
			return true;
		}
		try {
			SigningKey signingKey = userContext.getPasswordKeys().getSigningKey(lastPassword, userContext.getPlainPassword());
			if (UserKeyPairs.check(user, signingKey, keyPairDao, signatureDao).isEmpty()) {
				return true;
			}
			// not if the password was changed during this login, which seals the key pairs again: once more under the lock that
			// waits for it. Shared, as the login has it already (see lockLastPassword): it holds the password too, so it must
			// not wait for another login here. A query on the users saves the pending changes first (see replaceOutdatedKeyPair)
			userDao.searchUniqueName(UserDao.TRANSFORM_NONE, user.getName());
			userDao.refresh(user, LockMode.PESSIMISTIC_READ);
			if (!lastPassword.equals(passwordDao.findLastPassword(user.getId()))) {
				return true;
			}
			List<String> problems = UserKeyPairs.check(user, signingKey, keyPairDao, signatureDao);
			if (problems.isEmpty()) {
				return true;
			}
			String comment = String.join("\n", problems);
			logger.error("key pairs or signatures of user {} were changed without the password of the user: {}", user.getName(), comment);
			ServiceUtil.logKeyPairMessage(user, passwordDao.toPasswordOutVO(lastPassword), SystemMessageCodes.KEY_PAIR_CHECK_FAILED, comment,
					new Timestamp(System.currentTimeMillis()), user, journalEntryDao);
			return false;
		} catch (Exception e) {
			logger.error("the key pairs of user " + user.getName() + " could not be checked", e);
			return false;
		}
	}

	public List<LdapEntryVO> search(String provider, Integer limit, String... filterArgs) {
		return ldapService.search(provider, limit, filterArgs);
	}

	public List<LdapEntryVO> searchAuth(String provider, String username) {
		return ldapService.searchAuth(provider, username);
	}

	public void setAuthTokenManager(AuthTokenManager authTokenManager) {
		this.authTokenManager = authTokenManager;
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

	public void setSignatureDao(SignatureDao signatureDao) {
		this.signatureDao = signatureDao;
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
