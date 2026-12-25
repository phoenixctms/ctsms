// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.Locale;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.SecretKey;

import org.apache.commons.codec.binary.Base64;
import org.apache.velocity.app.VelocityEngine;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.hibernate.LockMode;
import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.KeyPairDao;
import org.phoenixctms.ctsms.domain.NotificationDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.Staff;
import org.phoenixctms.ctsms.domain.TeamMemberDao;
import org.phoenixctms.ctsms.domain.TrustedDevice;
import org.phoenixctms.ctsms.domain.TrustedDeviceDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.email.NotificationEmailSender;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.OTPAuthenticatorType;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.otp.CodeAuthenticator;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.SecretStore;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.vo.PasswordInVO;
import org.phoenixctms.ctsms.vo.PasswordOutVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forgot password: a user with local authentication sets a new password with a code sent to the e-mail addresses of the
 * user's identity marked for notification. Nobody is logged in, so the password is stored like one set by an admin: with
 * the password of the site, which comes from the secret departments/&lt;name l10n key&gt;, and without the password before.
 * The user gets a new key pair therefore, the earlier ones still verify the signatures made with them (see
 * {@link UserKeyPairs#renew}).
 * <p>
 * The answer to a request is the same whether a code was sent or not. The password row keeps the pending code only as an
 * HMAC keyed for this purpose with the key of the site, together with a random token the caller passes back and the time
 * it was sent. A code works once, a wrong one uses it up as well, and so does a new password the user had before. The
 * code is sent after the call, so the time the call takes tells nothing either.
 */
public class PasswordReset {

	private final static Logger logger = LoggerFactory.getLogger(PasswordReset.class);
	private static final String TEMPLATE_ENCODING = "UTF-8";
	private static final String HASH_INPUT_SEPARATOR = "|";
	private static final String CODE = "code";
	private static final String CODE_VALIDITY_MINUTES = "code_validity_minutes";
	private static final String USER_NAME = "user_name";
	private static final String APPLICATION_ABBREVIATION = "application_abbreviation";
	private static final String INSTANCE_NAME = "instance_name";
	private static final int MAX_WAITING_REQUESTS = 100;

	public static boolean isEnabled() {
		return Settings.getBoolean(SettingCodes.PASSWORD_RESET_ENABLED, Bundle.SETTINGS, DefaultSettings.PASSWORD_RESET_ENABLED);
	}

	/**
	 * The time after a code during which no further one is sent to the user.
	 */
	public static long getRequestIntervalSecs() {
		return Settings.getLong(SettingCodes.PASSWORD_RESET_REQUEST_INTERVAL_SECS, Bundle.SETTINGS, DefaultSettings.PASSWORD_RESET_REQUEST_INTERVAL_SECS);
	}

	/**
	 * Full minutes, so the e-mail never promises more than there is.
	 */
	static long getCodeValidityMinutes() {
		return Math.max(1l, getCodeValiditySecs() / 60l);
	}

	private static boolean hasOtpSecret(Password password) {
		return password.getEncryptedOtpSecret() != null && password.getEncryptedOtpSecret().length > 0;
	}

	private static long getCodeValiditySecs() {
		return Settings.getLong(SettingCodes.PASSWORD_RESET_CODE_VALIDITY_SECS, Bundle.SETTINGS, DefaultSettings.PASSWORD_RESET_CODE_VALIDITY_SECS);
	}

	private static void checkEnabled() throws ServiceException {
		if (!isEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_RESET_NOT_ENABLED);
		}
	}

	/**
	 * The one error for whatever is wrong with the code, the token or the user.
	 */
	private static ServiceException createCodeWrongException() {
		return L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_RESET_CODE_WRONG);
	}

	static String hashCode(SecretKey key, String token, String code) throws Exception {
		Mac mac = Mac.getInstance(key.getAlgorithm());
		mac.init(key);
		return Base64.encodeBase64String(mac.doFinal((token + HASH_INPUT_SEPARATOR + code).getBytes(StandardCharsets.UTF_8)));
	}

	/**
	 * The limits an admin gave the password hold for the one that replaces it: a password that has expired, or whose
	 * logons are used up, is renewed by an admin only. Wrong password attempts do not count, that is what a forgotten
	 * password looks like.
	 */
	static boolean isLimitReached(Password password, long now) {
		if (password.isLimitLogons() && password.getSuccessfulLogons() >= password.getMaxSuccessfulLogons()) {
			return true;
		}
		return password.isExpires() && now >= ServiceUtil.getLogonExpirationDate(password).getTime();
	}

	private static boolean isEqual(String a, String b) {
		return a != null && b != null && MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
	}

	/**
	 * The time counts from the last code sent, also if that was used up.
	 */
	static boolean isRequestDue(Password password, long now) {
		return password.getResetCodeTimestamp() == null || now >= password.getResetCodeTimestamp().getTime() + getRequestIntervalSecs() * 1000l;
	}

	static boolean isCodeValid(Password password, SecretKey key, String token, String code, long now) throws Exception {
		return !CommonUtil.isEmptyString(code) && password.getResetCodeHash() != null && password.getResetCodeTimestamp() != null
				&& now <= password.getResetCodeTimestamp().getTime() + getCodeValiditySecs() * 1000l
				&& isEqual(hashCode(key, token, code.trim()), password.getResetCodeHash());
	}

	private UserDao userDao;
	private PasswordDao passwordDao;
	private KeyPairDao keyPairDao;
	private JournalEntryDao journalEntryDao;
	private NotificationDao notificationDao;
	private TrustedDeviceDao trustedDeviceDao;
	private TeamMemberDao teamMemberDao;
	private NotificationEmailSender notificationEmailSender;
	private CredentialSecretRefresh credentialSecretRefresh;
	private VelocityEngine velocityEngine;
	private PlatformTransactionManager transactionManager;
	// one after the other, and only so many wait
	private final ThreadPoolExecutor sender = new ThreadPoolExecutor(1, 1, 0l, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<Runnable>(MAX_WAITING_REQUESTS), runnable -> {
		Thread thread = new Thread(runnable, "password-reset-code");
		thread.setDaemon(true);
		return thread;
	});

	/**
	 * The user with the name, read again under the lock of the user, if there is one that may reset the password. Null
	 * otherwise.
	 */
	private User lockEligibleUser(String username) throws Exception {
		if (CommonUtil.isEmptyString(username)) {
			return null;
		}
		User user = (User) userDao.searchUniqueName(UserDao.TRANSFORM_NONE, username);
		if (user == null) {
			return null;
		}
		userDao.refresh(user, LockMode.PESSIMISTIC_WRITE);
		return AuthenticationType.LOCAL.equals(user.getAuthMethod()) && !user.isDeferredDelete() && !userDao.toUserInheritedVO(user).getLocked()
				&& user.getIdentity() != null ? user : null;
	}

	/**
	 * To be called under the lock of the user.
	 */
	private Password getLastPassword(User user) throws Exception {
		Password password = passwordDao.findLastPassword(user.getId());
		if (password != null) {
			passwordDao.refresh(password, LockMode.PESSIMISTIC_WRITE);
		}
		return password;
	}

	/**
	 * Who controls the mailbox could sign in the name of the user after a reset. So a signing team member of a trial needs
	 * a second factor that does not come with the mailbox: SMS, or an authenticator app that is registered already (the
	 * next login would show the secret to register it otherwise). Without a secret, the new password would get one to
	 * register.
	 */
	private boolean isSigneeAllowed(User user, Password lastPassword) throws Exception {
		if (!Settings.getBoolean(SettingCodes.PASSWORD_RESET_SIGNEE_REQUIRES_2FA, Bundle.SETTINGS, DefaultSettings.PASSWORD_RESET_SIGNEE_REQUIRES_2FA)) {
			return true;
		}
		if (lastPassword.isEnable2fa() && (OTPAuthenticatorType.SMS.equals(lastPassword.getOtpType())
				|| (OTPAuthenticatorType.TOTP.equals(lastPassword.getOtpType()) && !lastPassword.isShowOtpRegistrationInfo() && hasOtpSecret(lastPassword)))) {
			return true;
		}
		Staff identity = user.getIdentity();
		return teamMemberDao.getSignCount(identity.getId()) == 0l;
	}

	/**
	 * The password of the user's site from its secret, null if there is none or it is not the password of the site.
	 */
	private static String getPlainDepartmentPassword(User user) throws Exception {
		String nameL10nKey = user.getDepartment().getNameL10nKey();
		if (!CredentialSecretRefresh.isDepartmentPasswordSecretExisting(nameL10nKey)) {
			return null;
		}
		String plainDepartmentPassword = SecretStore.getSecret(CredentialSecretRefresh.getDepartmentPasswordSecretName(nameL10nKey));
		if (CommonUtil.isEmptyString(plainDepartmentPassword) || !CryptoUtil.checkDepartmentPassword(user.getDepartment(), plainDepartmentPassword)) {
			logger.warn("no password reset for users of site {}: the secret is not the password of the site", nameL10nKey);
			return null;
		}
		return plainDepartmentPassword;
	}

	private static SecretKey getKey(User user, String plainDepartmentPassword) throws Exception {
		return CryptoUtil.createPasswordResetKey(CryptoUtil.decryptDepartmentKey(user.getDepartment(), plainDepartmentPassword));
	}

	/**
	 * Sends a code if the user may reset the password.
	 *
	 * @return the token for {@link #reset}, a random one that fits nothing if no code was sent
	 */
	public String request(String username) throws Exception {
		checkEnabled();
		String token = CommonUtil.generateUUID();
		sendCodeLater(username, token, new Timestamp(System.currentTimeMillis()));
		return token;
	}

	/**
	 * Not in the call, and in a transaction of its own: the caller must not see a difference, and how long the call takes
	 * would be one (a user that gets a code needs the key of the site and the mail server).
	 *
	 * @param requested the time of the call: the time until the next request counts from it, as the caller counts it
	 */
	void sendCodeLater(String username, String token, Timestamp requested) {
		try {
			sender.execute(() -> {
				try {
					TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
					transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
					transactionTemplate.execute(status -> {
						try {
							sendCode(username, token, requested);
						} catch (RuntimeException e) {
							throw e;
						} catch (Exception e) {
							throw new IllegalStateException(e);
						}
						return null;
					});
				} catch (RuntimeException e) {
					logger.error("the password reset code could not be sent: {}", e.toString());
				} finally {
					CoreUtil.clearUserContext();
				}
			});
		} catch (RejectedExecutionException e) {
			logger.warn("too many password reset requests are waiting, one is dropped");
		}
	}

	/**
	 * Ends the thread that sends the codes, with the application.
	 */
	public void destroy() {
		sender.shutdownNow();
	}

	/**
	 * To be called in a transaction.
	 *
	 * @param now when the code was requested
	 */
	void sendCode(String username, String token, Timestamp now) throws Exception {
		User user = lockEligibleUser(username);
		Password password = user != null ? getLastPassword(user) : null;
		if (password == null || !isRequestDue(password, now.getTime()) || isLimitReached(password, now.getTime()) || !isSigneeAllowed(user, password)) {
			return;
		}
		String code = null;
		String hash = null;
		String plainDepartmentPassword = getPlainDepartmentPassword(user);
		if (plainDepartmentPassword != null) {
			code = CodeAuthenticator.createOtp();
			hash = hashCode(getKey(user, plainDepartmentPassword), token, code);
			try {
				if (sendEmail(user, code) == 0) {
					code = null; // no e-mail address marked for notification
				}
			} catch (Exception e) {
				logger.error("the password reset code could not be sent: {}", e.toString());
				code = null;
			}
		}
		// the time also if no code went out: the next attempt has to wait as well. A code from before ends, its time is gone
		password.setResetCodeToken(code != null ? token : null);
		password.setResetCodeHash(code != null ? hash : null);
		password.setResetCodeTimestamp(now);
		passwordDao.update(password);
		if (code != null) {
			ServiceUtil.logSystemMessage(user, passwordDao.toPasswordOutVO(password).getInheritedUser(), now, user, SystemMessageCodes.PASSWORD_RESET_REQUESTED, null, null,
					journalEntryDao);
		}
	}

	/**
	 * In the language of the user, nobody is logged in.
	 */
	int sendEmail(User user, String code) throws Exception {
		UserContext userContext = CoreUtil.getUserContext();
		Locale callerLocale = userContext.getLocale();
		String subject;
		String text;
		try {
			userContext.setLocale(CommonUtil.localeFromString(userDao.toUserInheritedVO(user).getLocale()));
			String applicationAbbreviation = Settings.getString(SettingCodes.APPLICATION_ABBREVIATION, Bundle.SETTINGS, null);
			Map model = CoreUtil.createEmptyTemplateModel();
			model.put(CODE, code);
			model.put(CODE_VALIDITY_MINUTES, Long.toString(getCodeValidityMinutes()));
			model.put(USER_NAME, user.getName());
			model.put(APPLICATION_ABBREVIATION, applicationAbbreviation);
			model.put(INSTANCE_NAME, Settings.getInstanceName());
			text = ServiceUtil.getVslFileMessage(velocityEngine, L10nUtil.getPasswordResetMessageTemplate(Locales.USER), model, TEMPLATE_ENCODING);
			subject = L10nUtil.getMessage(Locales.USER, MessageCodes.PASSWORD_RESET_EMAIL_SUBJECT, DefaultMessages.PASSWORD_RESET_EMAIL_SUBJECT, applicationAbbreviation);
		} finally {
			userContext.setLocale(callerLocale);
		}
		return notificationEmailSender.sendText(user.getIdentity(), user.getDepartment().getId(), false, subject, text);
	}

	/**
	 * Sets the new password, if the code is the one sent for the token.
	 */
	public void reset(String username, String token, String code, String plainNewPassword) throws Exception {
		checkEnabled();
		// before the code is touched: it still works after a weak password
		PasswordPolicy.USER.checkStrength(plainNewPassword);
		User user = lockEligibleUser(username);
		Password lastPassword = user != null ? getLastPassword(user) : null;
		if (lastPassword == null || CommonUtil.isEmptyString(token) || !isEqual(token, lastPassword.getResetCodeToken())) {
			// not the pending code of this password: leave that alone, or anybody could use it up
			throw createCodeWrongException();
		}
		String plainDepartmentPassword = !isLimitReached(lastPassword, System.currentTimeMillis()) && isSigneeAllowed(user, lastPassword) ? getPlainDepartmentPassword(user)
				: null;
		boolean valid = plainDepartmentPassword != null
				&& isCodeValid(lastPassword, getKey(user, plainDepartmentPassword), token, code, System.currentTimeMillis());
		// one attempt per code: used up whether it was right or not. The time stays, for the request interval
		lastPassword.setResetCodeToken(null);
		lastPassword.setResetCodeHash(null);
		passwordDao.update(lastPassword);
		if (!valid) {
			passwordDao.commitAndResumeTransaction(); // the exception rolls back
			throw createCodeWrongException();
		}
		try {
			PasswordPolicy.USER.checkHistory(plainNewPassword, lastPassword);
		} catch (IllegalArgumentException e) {
			// the code is used up by this too: with one code, the passwords of the user could be guessed otherwise
			passwordDao.commitAndResumeTransaction(); // the exception rolls back
			throw new PasswordResetCodeUsedUpException(e.getMessage());
		}
		PasswordInVO newPassword = new PasswordInVO();
		ServiceUtil.applyLogonLimitations(newPassword, lastPassword);
		ServiceUtil.checkLogonLimitations(newPassword);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		// like a password the user changes: the logons and the expiry go on, unless a new password prolongs them
		PasswordOutVO result = ServiceUtil.createPassword(false, false, passwordDao.passwordInVOToEntity(newPassword), user, now, lastPassword, plainNewPassword,
				plainDepartmentPassword, null, user, passwordDao, keyPairDao, journalEntryDao);
		ServiceUtil.logSystemMessage(user, result.getInheritedUser(), now, user, SystemMessageCodes.PASSWORD_RESET, null, null, journalEntryDao);
		DerivedKeyCache.removeUser(user.getId());
		removeTrustedDevices(lastPassword);
		ServiceUtil.notifyPasswordChanged(passwordDao.load(result.getId()), lastPassword, false, false, notificationDao);
		credentialSecretRefresh.afterUserPasswordChange(user, plainNewPassword, plainDepartmentPassword, null, user.getId());
	}

	/**
	 * They count only for the password they were remembered with, so none is left for the new one.
	 */
	private void removeTrustedDevices(Password lastPassword) throws Exception {
		Password password = lastPassword;
		HashSet<Long> seen = new HashSet<Long>();
		while (password != null && seen.add(password.getId())) {
			Iterator<TrustedDevice> it = new ArrayList<TrustedDevice>(trustedDeviceDao.findByPassword(password.getId())).iterator();
			while (it.hasNext()) {
				TrustedDeviceUtil.remove(it.next(), trustedDeviceDao);
			}
			password = password.getPreviousPassword();
		}
	}

	public void setCredentialSecretRefresh(CredentialSecretRefresh credentialSecretRefresh) {
		this.credentialSecretRefresh = credentialSecretRefresh;
	}

	public void setJournalEntryDao(JournalEntryDao journalEntryDao) {
		this.journalEntryDao = journalEntryDao;
	}

	public void setKeyPairDao(KeyPairDao keyPairDao) {
		this.keyPairDao = keyPairDao;
	}

	public void setNotificationDao(NotificationDao notificationDao) {
		this.notificationDao = notificationDao;
	}

	public void setNotificationEmailSender(NotificationEmailSender notificationEmailSender) {
		this.notificationEmailSender = notificationEmailSender;
	}

	public void setPasswordDao(PasswordDao passwordDao) {
		this.passwordDao = passwordDao;
	}

	public void setTeamMemberDao(TeamMemberDao teamMemberDao) {
		this.teamMemberDao = teamMemberDao;
	}

	public void setTrustedDeviceDao(TrustedDeviceDao trustedDeviceDao) {
		this.trustedDeviceDao = trustedDeviceDao;
	}

	public void setUserDao(UserDao userDao) {
		this.userDao = userDao;
	}

	public void setTransactionManager(PlatformTransactionManager transactionManager) {
		this.transactionManager = transactionManager;
	}

	public void setVelocityEngine(VelocityEngine velocityEngine) {
		this.velocityEngine = velocityEngine;
	}
}
