package org.phoenixctms.ctsms.security;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;


import org.phoenixctms.ctsms.UserContext;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.KeyPairDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.PasswordImpl;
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
import org.springframework.ldap.NamingException;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaUpdate;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;


public class Authenticator {

	private final static Logger logger = LoggerFactory.getLogger(Authenticator.class);

	private static String obfuscateWrongPassword(String password) {
		return CoreUtil.OBFUSCATED_STRING;
	}

	private PasswordDao passwordDao;
	private SessionFactory sessionFactory;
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

	/**
	 * A call other than the login.
	 */
	public Password authenticate(AuthenticationVO auth) throws Exception {
		return authenticate(auth, null);
	}

	public Password authenticate(AuthenticationVO auth, String methodName) throws Exception {
		try {
			return authenticate(auth, false, false, methodName).getPassword();
		} catch (PasswordCheckBusyException e) {
			throw createBusyException();
		}
	}

	/**
	 * Every key derivation of the authentication can be refused (see CryptoUtil.deriveMasterKey), also those of the
	 * unlock key and of the department password: the caller gets the same answer for all of them.
	 */
	private static AuthenticationException createBusyException() {
		return L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY);
	}

	/**
	 * A login: the password is checked. The caller has to count it, see {@link Logon#count()}.
	 */
	public Logon logon(AuthenticationVO auth, String methodName) throws Exception {
		try {
			return authenticate(auth, true, false, methodName);
		} catch (PasswordCheckBusyException e) {
			throw createBusyException();
		}
	}

	/**
	 * A login to get a JWT. An open session gets a new one with each of its pages, which is no new login: it presents the JWT
	 * before together with the password, and the directory (LDAP) is not asked again. So a session goes on while the directory
	 * is not available, and until its end if the user is removed there. A JWT to keep (e.g. of a calendar link) always needs
	 * the directory.
	 */
	public Logon logonForJwt(AuthenticationVO auth, Long validityPeriodSecs, String methodName) throws Exception {
		try {
			return authenticate(auth, true, isRenewal(auth, validityPeriodSecs), methodName);
		} catch (PasswordCheckBusyException e) {
			throw createBusyException();
		}
	}

	/**
	 * Whether the JWT asked for is one for the calls of a session. The one of a calendar link is to keep, whatever its
	 * validity is set to.
	 */
	static boolean isRenewal(AuthenticationVO auth, Long validityPeriodSecs) {
		return AuthTokenManager.isShortLived(validityPeriodSecs) && (auth == null || !CommonUtil.DUTYROSTER_ICS_REALM.equals(auth.getRealm()));
	}

	private Logon authenticate(AuthenticationVO auth, boolean logon, boolean renewal, String methodName) throws Exception {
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
			Logon login;
			switch (user.getAuthMethod()) {
				case LOCAL:
					login = authenticateLocal(auth, user, logon);
					break;
				case LDAP:
					login = authenticateLdap(auth, user, logon && !(renewal && authTokenManager.isSessionJwt(auth.getJwt(), user)));
					break;
				case OIDC:
					// a new JWT is no new login: the provider is not asked again
					if (logon && !CoreUtil.getServiceMethodName(ToolsService.class, "issueJwt").equals(methodName)) {
						login = authenticateOidc(auth, user);
					} else {
						login = authenticateLocal(auth, user, logon);
					}
					break;
				default:
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_AUTHENTICATION_TYPE, DefaultMessages.UNSUPPORTED_AUTHENTICATION_TYPE,
							new Object[] { user.getAuthMethod().toString() }));
			}
			checkTrustedDevice(auth, login.password, logon);
			if (logon) {
				replaceOutdatedKeyPair(login.password);
			}
			return login;
		} else {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.AUTHENTICATION_REQUIRED);
		}
	}

	/**
	 * Who is authenticated, and the counting of a login.
	 * <p>
	 * A login checks the password first, without a lock: that can take long. To count it, the row is locked and read again, and
	 * the limits are checked again. The lock is held until the login is saved, so that comes as late as possible: logins of
	 * the user at the same time wait for each other for that part only.
	 */
	public final class Logon {

		private final AuthenticationVO auth;
		private final User user;
		private Password password;
		private Timestamp now;
		private boolean locked = false;
		// whether the limits of the password apply: not if the directory (LDAP) has checked the login, which has its own
		private final boolean limited;

		private Logon(AuthenticationVO auth, User user, Password password) {
			this(auth, user, password, !AuthenticationType.LDAP.equals(user.getAuthMethod()));
		}

		private Logon(AuthenticationVO auth, User user, Password password, boolean limited) {
			this.limited = limited;
			this.auth = auth;
			this.user = user;
			this.password = password;
			CoreUtil.getUserContext().setLastPassword(password);
		}

		public Password getPassword() {
			return password;
		}

		/**
		 * Counts the successful login with a single statement, if the password is still the one that was checked and no limit is
		 * reached. So other logins of the user wait for the end of this one only, not for reading the row as well.
		 * <p>
		 * The password is not read again: afterwards it must not be changed any more, and its counters are those before.
		 *
		 * @return false if it was not counted: {@link #count()} has to decide
		 */
		public boolean countOnly(Timestamp now) {
			if (locked || password.getTokenKey() == null) {
				return false;
			}
			Session session = sessionFactory.getCurrentSession();
			// what the login has stored so far, before others wait
			session.flush();
			// see lock
			userDao.lock(user, LockMode.PESSIMISTIC_READ);
			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaUpdate<PasswordImpl> update = builder.createCriteriaUpdate(PasswordImpl.class);
			Root<PasswordImpl> root = update.from(PasswordImpl.class);
			Path<Long> successfulLogons = root.get("successfulLogons");
			update.set(successfulLogons, builder.sum(successfulLogons, 1l));
			update.set(root.<Long> get("wrongPasswordAttemptsSinceLastSuccessfulLogon"), 0l);
			update.set(root.<String> get("lastLogonAttemptHost"), auth.getHost());
			update.set(root.<Date> get("lastLogonAttemptTimestamp"), now);
			update.set(root.<String> get("lastSuccessfulLogonHost"), auth.getHost());
			update.set(root.<Date> get("lastSuccessfulLogonTimestamp"), now);
			List<Predicate> unchanged = new ArrayList<Predicate>();
			unchanged.add(builder.equal(root.get("id"), password.getId()));
			unchanged.add(builder.equal(root.get("passwordHash"), password.getPasswordHash()));
			unchanged.add(builder.equal(root.get("encryptedDepartmentPassword"), password.getEncryptedDepartmentPassword()));
			if (limited) {
				// see checkLogonLimitations
				if (password.isLimitLogons() && !AuthenticationType.LDAP.equals(user.getAuthMethod())) {
					unchanged.add(builder.lt(successfulLogons, password.getMaxSuccessfulLogons()));
				}
				if (password.isLimitWrongPasswordAttempts()) {
					unchanged.add(builder.lt(root.<Long> get("wrongPasswordAttemptsSinceLastSuccessfulLogon"),
							password.getMaxWrongPasswordAttemptsSinceLastSuccessfulLogon()));
				}
			}
			update.where(unchanged.toArray(new Predicate[0]));
			return session.createMutationQuery(update).executeUpdate() == 1;
		}

		/**
		 * Counts the successful login, with the password read again under the lock.
		 *
		 * @return the password, which stays locked: changes of it are saved with the login
		 */
		public Password count() throws AuthenticationException {
			UserContext userContext = CoreUtil.getUserContext();
			AuthenticationType authMethod = user.getAuthMethod();
			if (!lock(false) && !userContext.isJwtLogin()) {
				PasswordKeys keys = checkLocalPassword(password, userContext.getPlainPassword());
				if (keys == null) {
					if (limited) {
						checkLogonLimitations(password, true);
						countWrongPassword();
					}
					throw L10nUtil.initAuthenticationException(AuthenticationType.LOCAL.equals(authMethod) ? AuthenticationExceptionCodes.WRONG_PASSWORD
							: AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD, obfuscateWrongPassword(userContext.getPlainPassword()));
				}
				userContext.setPasswordKeys(keys);
			}
			if (limited) {
				checkLogonLimitations(password, true);
			}
			password.setSuccessfulLogons(password.getSuccessfulLogons() + 1);
			password.setWrongPasswordAttemptsSinceLastSuccessfulLogon(0);
			password.setLastSuccessfulLogonHost(auth.getHost());
			password.setLastSuccessfulLogonTimestamp(now);
			return password;
		}

		/**
		 * The limits before the password is checked. If one is reached, others may have counted meanwhile: once more under the
		 * lock.
		 */
		private void checkLimitations() throws AuthenticationException {
			try {
				checkLogonLimitations(password, true);
			} catch (AuthenticationException e) {
				lock(false);
				checkLogonLimitations(password, true);
			}
		}

		/**
		 * Locks the password until the login is saved, and notes the attempt.
		 * <p>
		 * The user is locked before the password, like by a password change. Shared if the login does not change the user after
		 * it: that keeps password changes out, but neither waits for other logins nor for a long call of the user, whose new
		 * rows refer to the user.
		 *
		 * @param changesUser whether the login is going to store a new password or key pair after it
		 * @return false if the password is not the one that was checked any more: it has to be checked again
		 */
		private boolean lock(boolean changesUser) throws AuthenticationException {
			if (locked) {
				return true;
			}
			byte[] passwordHash = password.getPasswordHash();
			byte[] encryptedDepartmentPassword = password.getEncryptedDepartmentPassword();
			if (changesUser) {
				userDao.refresh(user, LockMode.PESSIMISTIC_WRITE);
			} else {
				userDao.lock(user, LockMode.PESSIMISTIC_READ);
			}
			passwordDao.refresh(password, LockMode.PESSIMISTIC_WRITE);
			boolean unchanged = Arrays.equals(passwordHash, password.getPasswordHash())
					&& Arrays.equals(encryptedDepartmentPassword, password.getEncryptedDepartmentPassword());
			if (!unchanged && CryptoUtil.isCleared(password)) {
				// not the last one any more, see CryptoUtil.clearFormerPassword. A JWT and a remembered device belong to that one
				if (CoreUtil.getUserContext().isJwtLogin()) {
					throw createInvalidJwtException(auth);
				}
				CoreUtil.getUserContext().setTrustedDevice(false);
				password = passwordDao.findLastPassword(user.getId());
				passwordDao.refresh(password, LockMode.PESSIMISTIC_WRITE);
				CoreUtil.getUserContext().setLastPassword(password);
			}
			locked = true;
			// before the login changes the row, which would save it as it was read
			authTokenManager.createMissingTokenKey(password);
			now = new Timestamp(System.currentTimeMillis());
			password.setLastLogonAttemptHost(auth.getHost());
			password.setLastLogonAttemptTimestamp(now);
			return unchanged;
		}

		private void countWrongPassword() {
			password.setWrongPasswordAttemptsSinceLastSuccessfulLogon(password.getWrongPasswordAttemptsSinceLastSuccessfulLogon() + 1);
		}
	}

	/**
	 * Counts a wrong password of a call other than the login. The row is locked and read again, as the limit may be reached
	 * meanwhile. A failed authentication does not roll back.
	 */
	private void countWrongPassword(Password lastPassword) throws AuthenticationException {
		passwordDao.refresh(lastPassword, LockMode.PESSIMISTIC_WRITE);
		checkLogonLimitations(lastPassword, false);
		lastPassword.setWrongPasswordAttemptsSinceLastSuccessfulLogon(lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon() + 1);
		passwordDao.update(lastPassword);
	}

	/**
	 * A login with a JWT, for all kinds of users: neither the directory (LDAP) nor the OpenID provider is asked, and the
	 * password is not known. The JWT gives the keys the password opens, except one with an audience.
	 */
	private Logon authenticateJwt(AuthenticationVO auth, AuthTokenManager.Login jwtLogin, User user, boolean logon) throws Exception {
		Logon login = new Logon(auth, user, jwtLogin.getPassword());
		if (!AuthenticationType.LDAP.equals(user.getAuthMethod())) {
			if (logon) {
				login.checkLimitations();
			} else {
				checkLogonLimitations(login.password, false);
			}
		}
		if (jwtLogin.getKeys() != null) {
			CoreUtil.getUserContext().setPasswordKeys(jwtLogin.getKeys());
		}
		if (jwtLogin.getAuthToken() != null) {
			authTokenManager.touch(jwtLogin.getAuthToken(), auth.getHost());
		}
		return login;
	}

	/**
	 * @param askDirectory for a login; the calls of a session only check the local password
	 */
	private Logon authenticateLdap(AuthenticationVO auth, User user, boolean askDirectory) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		boolean ldapFailover = false;
		boolean remoteAuthenticated = false;
		if (askDirectory) {
			try {
				// http://docs.spring.io/spring-ldap/docs/1.3.x/reference/html/user-authentication.html
				remoteAuthenticated = ldapService.authenticate(user.getAuthProvider(), auth);
			} catch (Exception e) {
				ldapFailover = Settings.getBoolean(SettingCodes.LDAP_FAILOVER, Bundle.SETTINGS, DefaultSettings.LDAP_FAILOVER);
				if (!ldapFailover) {
					if (e instanceof NamingException) {
						// stopped, no answer, Phoenix refused by the directory: the reason is for the administrators only
						logger.warn("LDAP authentication of user {} failed, the directory {} is not available: {}", auth.getUsername(), user.getAuthProvider(), e.toString());
						AuthenticationException notAvailable = L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.DIRECTORY_NOT_AVAILABLE);
						notAvailable.initCause(e);
						throw notAvailable;
					}
					throw L10nUtil.initAuthenticationException(e.getMessage());
				}
				logger.warn("LDAP authentication of user {} failed, the local password is checked instead (ldap failover): {}", auth.getUsername(), e.toString());
			}
		}
		if (!askDirectory || remoteAuthenticated || ldapFailover) {
			Password lastPassword = passwordDao.findLastPassword(user.getId());
			userContext.setLastPassword(lastPassword);
			if (lastPassword == null) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NO_LOCAL_PASSWORD_SET, auth.getUsername());
			}
			if (askDirectory) {
				return logonLdap(new Logon(auth, user, lastPassword, ldapFailover), ldapFailover);
			}
			// the directory does not see the wrong passwords of these calls, so guessing is limited here. Until the next login at
			// the directory, which is never refused for it; an open session goes on too
			try {
				checkLogonLimitations(lastPassword, false);
			} catch (AuthenticationException e) {
				if (!authTokenManager.isSessionJwt(auth.getJwt(), user)) {
					throw e;
				}
			}
			PasswordKeys keys = isKnownPreviousPassword(lastPassword, auth.getPassword()) ? null : checkLocalPassword(lastPassword, auth.getPassword());
			if (keys == null) {
				if (!isPreviousPassword(lastPassword, auth.getPassword())) {
					countWrongPassword(lastPassword);
				}
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD, obfuscateWrongPassword(auth.getLocalPassword()));
			}
			// fine!
			userContext.setPlainPassword(auth.getPassword());
			userContext.setPasswordKeys(keys);
			return new Logon(auth, user, lastPassword);
		} else {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_REMOTE_PASSWORD, obfuscateWrongPassword(auth.getPassword()));
		}
	}

	private Logon logonLdap(Logon login, boolean ldapFailover) throws Exception {
		AuthenticationVO auth = login.auth;
		User user = login.user;
		UserContext userContext = CoreUtil.getUserContext();
		try {
			if (ldapFailover) {
				login.checkLimitations();
			}
			PasswordKeys keys = checkLocalPassword(login.password, auth.getPassword());
			if (keys == null && ldapFailover) {
				// like a login with a local password, see logonLocal
				if (!login.lock(false)) {
					keys = checkLocalPassword(login.password, auth.getPassword());
				}
				checkLogonLimitations(login.password, true);
				if (keys == null) {
					login.countWrongPassword();
				}
			}
			boolean storePassword = keys == null && !ldapFailover && !CommonUtil.isEmptyString(auth.getLocalPassword())
					&& checkLocalPassword(login.password, auth.getLocalPassword()) != null;
			if (storePassword && !login.lock(true)) {
				// e.g. another login of the user has stored the new password
				keys = checkLocalPassword(login.password, auth.getPassword());
			}
			if (keys != null) {
				// fine!
				userContext.setPlainPassword(auth.getPassword());
				userContext.setPasswordKeys(keys);
			} else if (!ldapFailover) {
				if (CommonUtil.isEmptyString(auth.getLocalPassword())) {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.LOCAL_PASSWORD_REQUIRED);
				}
				keys = storePassword ? checkLocalPassword(login.password, auth.getLocalPassword()) : null;
				if (keys == null) {
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD, obfuscateWrongPassword(auth.getLocalPassword()));
				}
				userContext.setPlainPassword(auth.getLocalPassword());
				userContext.setPasswordKeys(keys);
				PasswordInVO localPassword = new PasswordInVO();
				ServiceUtil.applyLogonLimitations(localPassword, login.password);
				login.password = ServiceUtil.storePassword(false, false, passwordDao.passwordInVOToEntity(localPassword), user, login.now, login.password, auth.getPassword(),
						userContext.getPlainDepartmentPassword(), keys, CoreUtil.getUser(), passwordDao, keyPairDao, journalEntryDao);
				userContext.setLastPassword(login.password);
				userContext.setPlainPassword(auth.getPassword());
				DerivedKeyCache.removeUser(user.getId());
				credentialSecretRefresh.afterUserPasswordChange(user, auth.getPassword(), userContext.getPlainDepartmentPassword(), null);
				PasswordOutVO passwordVO = passwordDao.toPasswordOutVO(login.password);
				ServiceUtil.logSystemMessage(user, passwordVO.getInheritedUser(), login.now, CoreUtil.getUser(), SystemMessageCodes.LOCAL_PASSWORD_CREATED, passwordVO, null,
						journalEntryDao);
			} else {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD, obfuscateWrongPassword(auth.getLocalPassword()));
			}
			return login;
		} catch (AuthenticationException e) {
			// a failed login is an attempt too
			login.lock(false);
			throw e;
		}
	}

	/**
	 * Login at the OpenID provider: the ID token tells who the user is, the local password needed to decrypt is stored with
	 * an unlock key (see PasswordUnlocker) or asked for. All other calls only check the local password.
	 */
	private Logon authenticateOidc(AuthenticationVO auth, User user) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		Password lastPassword = passwordDao.findLastPassword(user.getId());
		if (lastPassword == null) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NO_LOCAL_PASSWORD_SET, auth.getUsername());
		}
		Logon login = new Logon(auth, user, lastPassword);
		try {
			OidcService.Identity identity = oidcService.verifyIdToken(user.getAuthProvider(), auth.getIdToken(), auth.getIdTokenNonce());
			if (!user.getName().equals(identity.getUsername())) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.OIDC_LOGIN_FAILED);
			}
			login.checkLimitations();
			String unlockKey = identity.getUnlockKey() != null ? identity.getUnlockKey() : auth.getUnlockKey();
			boolean typed = !CommonUtil.isEmptyString(auth.getLocalPassword());
			String plainPassword = typed ? auth.getLocalPassword() : passwordUnlocker.unlock(login.password, unlockKey, new Timestamp(System.currentTimeMillis()));
			// the stored password was checked when it was unlocked; here it gets its keys:
			PasswordKeys keys = plainPassword != null ? checkLocalPassword(login.password, plainPassword) : null;
			if (typed) {
				// see replaceOutdatedKeyPair
				if (!login.lock(user.getKeyPair() != null && CryptoUtil.isOutdated(user.getKeyPair()))) {
					keys = checkLocalPassword(login.password, plainPassword);
				}
				checkLogonLimitations(login.password, true);
				if (keys == null) {
					login.countWrongPassword();
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_LOCAL_PASSWORD, obfuscateWrongPassword(plainPassword));
				}
				unlockKey = passwordUnlocker.store(login.password, identity.getUnlockKey(), plainPassword, login.now);
			} else if (keys == null) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.OIDC_LOCAL_PASSWORD_REQUIRED);
			}
			// for the further calls of the session; only a key of the browser is handed out:
			auth.setPassword(plainPassword);
			auth.setUnlockKey(identity.getUnlockKey() == null ? unlockKey : null);
			userContext.setPlainPassword(plainPassword);
			userContext.setPasswordKeys(keys);
			return login;
		} catch (AuthenticationException e) {
			// a refused token is an attempt too
			login.lock(false);
			throw e;
		}
	}

	private Logon authenticateLocal(AuthenticationVO auth, User user, boolean logon) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		Password lastPassword = passwordDao.findLastPassword(user.getId());
		userContext.setLastPassword(lastPassword);
		if (lastPassword == null) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.NO_PASSWORD_SET, auth.getUsername());
		}
		if (logon) {
			return logonLocal(new Logon(auth, user, lastPassword));
		}
		// the calls after the logon change nothing, unless the password is wrong
		checkLogonLimitations(lastPassword, false);
		// the password before, which was refused already: no slow check again with every call of the session
		PasswordKeys keys = isKnownPreviousPassword(lastPassword, auth.getPassword()) ? null : checkLocalPassword(lastPassword, auth.getPassword());
		if (keys == null) {
			// every service and REST call presents the password, so guessing is limited here as well
			if (!isPreviousPassword(lastPassword, auth.getPassword())) {
				countWrongPassword(lastPassword);
			}
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_PASSWORD, obfuscateWrongPassword(auth.getPassword()));
		}
		userContext.setPlainPassword(auth.getPassword());
		userContext.setPasswordKeys(keys);
		return new Logon(auth, user, lastPassword);
	}

	private Logon logonLocal(Logon login) throws Exception {
		String plainPassword = login.auth.getPassword();
		try {
			login.checkLimitations();
			PasswordKeys keys = checkLocalPassword(login.password, plainPassword);
			if (keys == null) {
				if (!login.lock(false)) {
					keys = checkLocalPassword(login.password, plainPassword);
				}
				checkLogonLimitations(login.password, true);
				if (keys == null) {
					login.countWrongPassword();
					throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_PASSWORD, obfuscateWrongPassword(plainPassword));
				}
			}
			CoreUtil.getUserContext().setPlainPassword(plainPassword);
			CoreUtil.getUserContext().setPasswordKeys(keys);
			return login;
		} catch (AuthenticationException e) {
			// a failed login is an attempt too
			login.lock(false);
			throw e;
		}
	}

	/**
	 * Logons left, wrong password attempts and expiry of the local password. Of a user of a directory (LDAP), only the wrong
	 * password attempts.
	 */
	private static void checkLogonLimitations(Password lastPassword, boolean logon) throws AuthenticationException {
		boolean ldap = AuthenticationType.LDAP.equals(lastPassword.getUser().getAuthMethod());
		if (!ldap && lastPassword.isLimitLogons() && (lastPassword.getSuccessfulLogons() - (logon ? 0 : 1)) >= lastPassword.getMaxSuccessfulLogons()) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.SUCCESSFUL_LOGON_LIMIT_EXCEEDED, lastPassword.getSuccessfulLogons(),
					lastPassword.getMaxSuccessfulLogons());
		}
		if (lastPassword.isLimitWrongPasswordAttempts()
				&& (lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon() - (logon ? 0 : 1)) >= lastPassword.getMaxWrongPasswordAttemptsSinceLastSuccessfulLogon()) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.WRONG_PASSWORD_ATTEMPT_LIMIT_EXCEEDED,
					lastPassword.getWrongPasswordAttemptsSinceLastSuccessfulLogon(), lastPassword.getMaxWrongPasswordAttemptsSinceLastSuccessfulLogon());
		}
		if (!ldap && lastPassword.isExpires()) {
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
			passwordDao.refresh(lastPassword);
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
				// saves it: a login reads the row again (see Logon.lock)
				passwordDao.findLastPassword(user.getId());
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
			// takes. A query on the users saves the pending changes first (see replaceOutdatedKeyPair)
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

	public void setOidcService(OidcService oidcService) {
		this.oidcService = oidcService;
	}

	public void setPasswordUnlocker(PasswordUnlocker passwordUnlocker) {
		this.passwordUnlocker = passwordUnlocker;
	}

	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}

	public void setPasswordDao(PasswordDao passwordDao) {
		this.passwordDao = passwordDao;
	}

	public void setTrustedDeviceDao(TrustedDeviceDao trustedDeviceDao) {
		this.trustedDeviceDao = trustedDeviceDao;
	}

	public void setUserDao(UserDao userDao) {
		this.userDao = userDao;
	}
}
