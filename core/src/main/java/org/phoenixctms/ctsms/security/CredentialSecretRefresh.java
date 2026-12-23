package org.phoenixctms.ctsms.security;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.SecretStore;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Keeps the credential secrets (see {@link SecretStore}) in step with a password change, so jobs reading them do not fail
 * afterwards:
 * <ul>
 * <li>a user password: every secret with a non-expiring JWT of the user (jwt=, by the user id) gets a new one with the
 * same audience (e.g. a query text JWT stays restricted), except a revoked one; every secret with the user's name (username=) the new
 * password (password=);</li>
 * <li>a department password: the secret departments/&lt;department name l10n key&gt; (read by the account creator) gets
 * the new password;</li>
 * <li>a user rename: every secret with the old user name (username=) gets the new one (a JWT names the user by id and
 * stays valid);</li>
 * <li>the crypto upgrade (dbtool -ucv): the JWTs of the format of before, which are not accepted any more, get new ones, see
 * {@link #replaceOutdatedJwts};</li>
 * <li>a department name l10n key rename: departments/&lt;old key&gt; becomes departments/&lt;new key&gt;.</li>
 * </ul>
 * Only existing secrets are updated, none is created, except the Signup secret of a user (username= and password= lines,
 * read by a Signup on this host) and the department password secret departments/&lt;name l10n key&gt;: an admin setting
 * the password chooses to write it (created or updated) or to delete it. Both are deleted with the user or department.
 * The Signup secret is signup/&lt;user name&gt;; it keeps its file name if the user is renamed (the Signup settings refer
 * to it), so it is found by its username= line. The secrets are written after the change is committed,
 * so a change that is rolled back leaves them alone; each is read again then and changed only if it still exists and
 * still matches (e.g. not deleted or replaced meanwhile). A secret that cannot be written does not undo the change: the
 * outcome of each secret is journaled (user or department journal) and logged, never its value. Without a secrets
 * directory (CTSMS_SECRETS) nothing happens.
 *
 * Concurrent changes of the same password are not ordered: in that rare case a secret can end up with the older of the
 * two new passwords.
 */
public class CredentialSecretRefresh {

	public final static String DEPARTMENT_PASSWORD_SECRET_PREFIX = "departments/";
	public final static String SIGNUP_SECRET_PREFIX = "signup/";
	private final static Logger logger = LoggerFactory.getLogger(CredentialSecretRefresh.class);

	/**
	 * The user who changes the password, for the journal entries written after the commit: the service call clears the
	 * user context before (AuthenticationInterceptor). Null without a logged in user (e.g. dbtool -cdp).
	 */
	private static Long getModifiedUserId() {
		User user = CoreUtil.getUser();
		return user != null ? user.getId() : null;
	}

	/**
	 * The name of the Signup secret of a user: signup/&lt;user name&gt;, or the secret below signup/ with the user's name
	 * (username=) if the user was renamed. Null if there is none and none can be created: the user name is no valid secret
	 * name, or the secret signup/&lt;user name&gt; is the one of another (renamed) user.
	 */
	public static String getSignupSecretName(String userName) {
		if (CommonUtil.isEmptyString(userName)) {
			return null;
		}
		String name = getSecretName(SIGNUP_SECRET_PREFIX, userName);
		if (!isSecretStoreAvailable()) {
			return name;
		}
		boolean exists = isSecretExisting(name);
		if (exists && isSignupSecretOf(name, userName)) {
			return name;
		}
		try {
			Iterator<String> it = SecretStore.listReadable(new ArrayList<String>()).iterator();
			while (it.hasNext()) {
				String renamed = it.next();
				if (renamed.startsWith(SIGNUP_SECRET_PREFIX) && userName.equals(getSecretUserName(renamed))) {
					return renamed;
				}
			}
		} catch (IOException e) {
			logger.warn("the Signup secrets could not be listed: {}", e.getMessage());
		}
		return exists ? null : name;
	}

	private static String getSecretUserName(String name) {
		try {
			return CoreUtil.getCredentialSecretValue(SecretStore.getSecret(name), CoreUtil.CREDENTIAL_SECRET_USERNAME_KEY);
		} catch (IOException | IllegalArgumentException e) {
			return null;
		}
	}

	/**
	 * Whether an existing Signup secret is the one of the user: it has the user's name, or none (a password only). Not if it
	 * cannot be read.
	 */
	private static boolean isSignupSecretOf(String name, String userName) {
		try {
			String secretUserName = CoreUtil.getCredentialSecretValue(SecretStore.getSecret(name), CoreUtil.CREDENTIAL_SECRET_USERNAME_KEY);
			return secretUserName == null || secretUserName.equals(userName);
		} catch (IOException | IllegalArgumentException e) {
			logger.warn("secret {} could not be read: {}", name, e.getMessage());
			return false;
		}
	}

	/**
	 * @param name
	 *            the name of a Signup secret, see {@link #getSignupSecretName(String)}
	 */
	public static boolean isSignupSecretExisting(String name) {
		return isSecretExisting(name);
	}

	/**
	 * Whether the Signup secret is as requested with a password change (see {@link #afterUserPasswordChange}): it is written
	 * after the commit, so a failure does not reach the caller.
	 */
	public static boolean isSignupSecretApplied(String name, Boolean signupSecret, String plainPassword) {
		return isSecretApplied(name, signupSecret,
				secret -> plainPassword.equals(CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY)));
	}

	/**
	 * Whether the department password secret is as requested with a password change or a new department.
	 */
	public static boolean isDepartmentPasswordSecretApplied(String nameL10nKey, Boolean passwordSecret, String plainDepartmentPassword) {
		return isSecretApplied(getDepartmentPasswordSecretName(nameL10nKey), passwordSecret, secret -> plainDepartmentPassword.equals(secret));
	}

	private static boolean isSecretApplied(String name, Boolean requested, Predicate<String> current) {
		if (requested != null && !isSecretStoreAvailable()) {
			return false;
		}
		if (!isSecretExisting(name)) {
			return requested == null || !requested;
		}
		if (requested != null && !requested) {
			return false;
		}
		try {
			return current.test(SecretStore.getSecret(name));
		} catch (IOException | IllegalArgumentException e) {
			return false;
		}
	}

	/**
	 * Refuses a request to write the Signup secret of a user if that is not possible (no secrets directory, or no name for
	 * it, see {@link #getSignupSecretName(String)}).
	 */
	public static void checkSignupSecret(User user, Boolean signupSecret) throws ServiceException {
		if (signupSecret != null && signupSecret && (!isSecretStoreAvailable() || getSignupSecretName(user.getName()) == null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CREDENTIAL_SECRET_NOT_AVAILABLE, SIGNUP_SECRET_PREFIX + user.getName());
		}
	}

	/**
	 * Refuses a request to write the password secret of a department if that is not possible (no secrets directory, or the
	 * name l10n key is no valid secret name).
	 */
	public static void checkDepartmentPasswordSecret(String nameL10nKey, Boolean passwordSecret) throws ServiceException {
		if (passwordSecret != null && passwordSecret && (!isSecretStoreAvailable() || getDepartmentPasswordSecretName(nameL10nKey) == null)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CREDENTIAL_SECRET_NOT_AVAILABLE, DEPARTMENT_PASSWORD_SECRET_PREFIX + nameL10nKey);
		}
	}

	public static boolean isSecretStoreAvailable() {
		try {
			return Files.isDirectory(SecretStore.getDirectory());
		} catch (IOException e) {
			// CTSMS_SECRETS not set
			return false;
		}
	}

	private PlatformTransactionManager transactionManager;
	private JournalEntryDao journalEntryDao;
	private UserDao userDao;
	private DepartmentDao departmentDao;
	private AuthTokenManager authTokenManager;

	/**
	 * A change of a secret, applied after the commit. Returns the system message code of the journal entry, or null if it
	 * was skipped: the secret no longer exists or changed meanwhile.
	 */
	private interface SecretChange {

		String apply() throws Exception;
	}

	/**
	 * The outcome of a secret change: the system message code if it was applied, the cause if it failed.
	 */
	private final static class Outcome {

		private final String code;
		private final String cause;

		private Outcome(String code, String cause) {
			this.code = code;
			this.cause = cause;
		}
	}

	/**
	 * An existing secret, rewritten from its content as it is after the commit (the operator returns null to leave it).
	 */
	private static SecretChange update(String name, UnaryOperator<String> operator) {
		return () -> {
			if (!SecretStore.exists(name)) {
				return null;
			}
			String value = operator.apply(SecretStore.getSecret(name));
			if (value == null) {
				return null;
			}
			SecretStore.setSecret(name, value);
			return SystemMessageCodes.CREDENTIAL_SECRET_UPDATED;
		};
	}

	/**
	 * A secret written with the given value, created or overwritten.
	 */
	private static SecretChange writeSecret(String name, String value) {
		return () -> {
			String code = SecretStore.exists(name) ? SystemMessageCodes.CREDENTIAL_SECRET_UPDATED : SystemMessageCodes.CREDENTIAL_SECRET_WRITTEN;
			SecretStore.setSecret(name, value);
			return code;
		};
	}

	/**
	 * The Signup secret of a user, created (two lines without a trailing line break, like the ones written with DBTool
	 * -ss), or its password= line replaced, the other lines are kept.
	 *
	 * @param refresh
	 *            replaces the user's JWT, if the secret has one too (returns null if not), or null
	 */
	private static SecretChange writeSignupSecret(String name, String userName, String plainPassword, UnaryOperator<String> refresh) {
		return () -> {
			checkSignupSecretOf(name, userName);
			String value = null;
			if (SecretStore.exists(name)) {
				String secret = SecretStore.getSecret(name);
				if (CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_USERNAME_KEY) != null) {
					value = CoreUtil.setCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY, plainPassword);
					String refreshed = value != null && refresh != null ? refresh.apply(value) : null;
					if (refreshed != null) {
						value = refreshed;
					}
				}
			}
			if (value == null) {
				value = CoreUtil.CREDENTIAL_SECRET_USERNAME_KEY + "=" + userName + "\n" + CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY + "=" + plainPassword;
			}
			return writeSecret(name, value).apply();
		};
	}

	private static SecretChange deleteSignupSecret(String name, String userName) {
		return () -> {
			checkSignupSecretOf(name, userName);
			return deleteSecret(name).apply();
		};
	}

	private static void checkSignupSecretOf(String name, String userName) throws IOException {
		if (SecretStore.exists(name) && !isSignupSecretOf(name, userName)) {
			throw new IOException("secret " + name + " is the one of another user, or not readable");
		}
	}

	/**
	 * A secret deleted if it exists.
	 */
	private static SecretChange deleteSecret(String name) {
		return () -> SecretStore.delete(name) ? SystemMessageCodes.CREDENTIAL_SECRET_DELETED : null;
	}

	/**
	 * The name of the password secret of a department, departments/&lt;name l10n key&gt; (read by the account creator),
	 * or null if the key is no valid secret name.
	 */
	public static String getDepartmentPasswordSecretName(String nameL10nKey) {
		return getSecretName(DEPARTMENT_PASSWORD_SECRET_PREFIX, nameL10nKey);
	}

	/**
	 * @return true if the password secret departments/&lt;name l10n key&gt; exists
	 */
	public static boolean isDepartmentPasswordSecretExisting(String nameL10nKey) {
		return isSecretExisting(getDepartmentPasswordSecretName(nameL10nKey));
	}

	private static String getSecretName(String prefix, String suffix) {
		if (suffix == null) {
			return null;
		}
		String name = prefix + suffix;
		try {
			SecretStore.checkName(name);
		} catch (IllegalArgumentException e) {
			return null;
		}
		return name;
	}

	private static boolean isSecretExisting(String name) {
		if (name == null || !isSecretStoreAvailable()) {
			return false;
		}
		try {
			return SecretStore.exists(name);
		} catch (IOException e) {
			return false;
		}
	}

	/**
	 * The secrets the caller can read, by name; the others are logged.
	 */
	private static LinkedHashMap<String, String> readSecrets(String reason) throws IOException {
		LinkedHashMap<String, String> secrets = new LinkedHashMap<String, String>();
		ArrayList<String> unreadable = new ArrayList<String>();
		List<String> names = SecretStore.listReadable(unreadable);
		Iterator<String> it = unreadable.iterator();
		while (it.hasNext()) {
			logger.warn("secret {} is not readable, it was not checked after {}", it.next(), reason);
		}
		it = names.iterator();
		while (it.hasNext()) {
			String name = it.next();
			try {
				secrets.put(name, SecretStore.getSecret(name));
			} catch (IOException | IllegalArgumentException e) {
				logger.warn("secret {} could not be read, it was not checked after {}: {}", name, reason, e.getMessage());
			}
		}
		return secrets;
	}

	/**
	 * To be called in the transaction that created a department.
	 *
	 * @param passwordSecret
	 *            like for {@link #afterDepartmentPasswordChange}: a secret of that name can exist already (e.g. left from a
	 *            department deleted before), it must not keep another password
	 */
	public void afterDepartmentCreate(Department department, String plainDepartmentPassword, Boolean passwordSecret) {
		refreshDepartment(department, plainDepartmentPassword, passwordSecret, "the creation of department " + department.getId());
	}

	/**
	 * To be called in the transaction of a department password change, after the change.
	 *
	 * @param passwordSecret
	 *            true: the password secret departments/&lt;name l10n key&gt; is written with the new password (created or
	 *            overwritten), false: it is deleted if it exists, null: it is updated if it exists
	 */
	public void afterDepartmentPasswordChange(Department department, String plainNewDepartmentPassword, Boolean passwordSecret) {
		refreshDepartment(department, plainNewDepartmentPassword, passwordSecret, "the password change of department " + department.getId());
	}

	/**
	 * To be called in the transaction that deletes a department: departments/&lt;name l10n key&gt; is deleted.
	 */
	public void afterDepartmentDelete(Department department) {
		String name = getDepartmentPasswordSecretName(department.getNameL10nKey());
		if (isSecretExisting(name)) {
			LinkedHashMap<String, SecretChange> changes = new LinkedHashMap<String, SecretChange>();
			changes.put(name, deleteSecret(name));
			// the department's journal is gone, journaled on the user who deletes it:
			writeAfterCommit(changes, getModifiedUserId(), null, getModifiedUserId(), "the deletion of department " + department.getId());
		}
	}

	/**
	 * To be called in the transaction that deletes a user: the user's Signup secret is deleted. Only if it has the user's
	 * name: one with a password only can be the one of a renamed user.
	 */
	public void afterUserDelete(User user) {
		String userName = user.getName();
		String name = getSignupSecretName(userName);
		if (isSecretExisting(name) && userName.equals(getSecretUserName(name))) {
			LinkedHashMap<String, SecretChange> changes = new LinkedHashMap<String, SecretChange>();
			changes.put(name, deleteSignupSecret(name, userName));
			// the user's journal is gone, journaled on the user who deletes it:
			writeAfterCommit(changes, getModifiedUserId(), null, getModifiedUserId(), "the deletion of user " + user.getId());
		}
	}

	private void refreshDepartment(Department department, String plainNewDepartmentPassword, Boolean passwordSecret, String reason) {
		if (!isSecretStoreAvailable()) {
			return;
		}
		String name = getDepartmentPasswordSecretName(department.getNameL10nKey());
		if (name == null) {
			// the l10n key is no valid secret name: no secret to keep in step
			return;
		}
		LinkedHashMap<String, SecretChange> changes = new LinkedHashMap<String, SecretChange>();
		if (passwordSecret == null) {
			try {
				if (!SecretStore.exists(name)) {
					return;
				}
			} catch (IOException e) {
				return;
			}
			changes.put(name, update(name, current -> plainNewDepartmentPassword));
		} else if (passwordSecret) {
			changes.put(name, writeSecret(name, plainNewDepartmentPassword));
		} else {
			changes.put(name, deleteSecret(name));
		}
		writeAfterCommit(changes, null, department.getId(), getModifiedUserId(), reason);
	}

	/**
	 * To be called in the transaction of a department update that renamed its name l10n key: departments/&lt;old key&gt;
	 * becomes departments/&lt;new key&gt; (not if that exists already: a failure then).
	 */
	public void afterDepartmentRename(Department department, String oldNameL10nKey) {
		if (!isSecretStoreAvailable()) {
			return;
		}
		String oldName = DEPARTMENT_PASSWORD_SECRET_PREFIX + oldNameL10nKey;
		String newName = DEPARTMENT_PASSWORD_SECRET_PREFIX + department.getNameL10nKey();
		try {
			SecretStore.checkName(oldName);
			SecretStore.checkName(newName);
			if (!SecretStore.exists(oldName)) {
				return;
			}
		} catch (IOException | IllegalArgumentException e) {
			// a key that is no valid secret name (e.g. an old key with blanks): no secret to keep in step
			return;
		}
		LinkedHashMap<String, SecretChange> changes = new LinkedHashMap<String, SecretChange>();
		changes.put(oldName + " -> " + newName, () -> {
			if (!SecretStore.exists(oldName)) {
				return null;
			}
			if (SecretStore.exists(newName)) {
				throw new IOException("secret " + newName + " exists already");
			}
			SecretStore.setSecret(newName, SecretStore.getSecret(oldName));
			SecretStore.delete(oldName);
			return SystemMessageCodes.CREDENTIAL_SECRET_UPDATED;
		});
		writeAfterCommit(changes, null, department.getId(), getModifiedUserId(), "the rename of department " + department.getId());
	}

	/**
	 * To be called in the transaction of a user update that renamed the user: the username= lines with the old name get
	 * the new one.
	 */
	public void afterUserRename(User user, String oldName) {
		if (!isSecretStoreAvailable()) {
			return;
		}
		String reason = "the rename of user " + user.getId();
		String newName = user.getName();
		LinkedHashMap<String, SecretChange> changes = new LinkedHashMap<String, SecretChange>();
		try {
			Iterator<Map.Entry<String, String>> secretIt = readSecrets(reason).entrySet().iterator();
			while (secretIt.hasNext()) {
				Map.Entry<String, String> secret = secretIt.next();
				if (rename(secret.getValue(), oldName, newName) != null) {
					changes.put(secret.getKey(), update(secret.getKey(), current -> rename(current, oldName, newName)));
				}
			}
		} catch (Exception e) {
			logger.error("the credential secrets could not be checked after " + reason, e);
			return;
		}
		writeAfterCommit(changes, user.getId(), null, getModifiedUserId(), reason);
	}

	/**
	 * The secret with the new user name, or null if its username= line is not the old name.
	 */
	private static String rename(String secret, String oldName, String newName) {
		if (!oldName.equals(CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_USERNAME_KEY))) {
			return null;
		}
		// a trailing line break, as the secret had it (dropped when read):
		return CoreUtil.setCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_USERNAME_KEY, newName) + "\n";
	}

	/**
	 * To be called in the transaction of a user password change, after the change. The JWTs of the user without expiry end
	 * with it: their rows are removed, and those in the secrets get new ones.
	 *
	 * @param plainDepartmentPassword
	 *            the password of the user's department, to decrypt the key of the new password a new JWT carries
	 * @param signupSecret
	 *            true: the Signup secret (see {@link #getSignupSecretName(String)}) is written with the user name and the
	 *            new password (created or updated), false: it is deleted if it exists, null: it is updated like any other
	 *            secret with the user's name
	 */
	public void afterUserPasswordChange(User user, String plainNewPassword, String plainDepartmentPassword, Boolean signupSecret) {
		afterUserPasswordChange(user, plainNewPassword, plainDepartmentPassword, signupSecret, getModifiedUserId());
	}

	/**
	 * Like {@link #afterUserPasswordChange(User, String, String, Boolean)}, for a change without a logged in user.
	 *
	 * @param modifiedUserId
	 *            the author of the journal entries
	 */
	public void afterUserPasswordChange(User user, String plainNewPassword, String plainDepartmentPassword, Boolean signupSecret, Long modifiedUserId) {
		refreshUser(user, plainNewPassword, plainDepartmentPassword, signupSecret, modifiedUserId, "the password change of user " + user.getId());
		// not before: it tells which JWTs of the secrets were revoked
		authTokenManager.removePrevious(authTokenManager.getPassword(user));
	}

	/**
	 * To be called in the transaction that stores the passwords of a user in the current crypto version: the secrets with a
	 * JWT of the user in the format of before get a new one. Revoked ones, and those of a password before, are not of that
	 * format and stay as they are.
	 *
	 * @param secrets
	 *            the names of the secrets with a JWT of the user
	 */
	public void replaceOutdatedJwts(User user, DepartmentPasswordKey departmentPasswordKey, List<String> secrets) {
		LinkedHashMap<String, SecretChange> changes = new LinkedHashMap<String, SecretChange>();
		String userId = Long.toString(user.getId());
		String instanceName = Settings.getInstanceName();
		Iterator<String> it = secrets.iterator();
		while (it.hasNext()) {
			String name = it.next();
			try {
				String secret = SecretStore.getSecret(name);
				String audience = getRefreshedJwtAudience(secret, userId, instanceName);
				String outdated = CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_JWT_KEY);
				if (audience != null && AuthTokenManager.isOutdated(outdated)) {
					if (!AuthTokenManager.isIssuedSince(outdated, getPasswordChangeTimestamp(authTokenManager.getPassword(user)))) {
						// a password change ended it already: no access is given back. Reported as not accepted
						logger.warn("secret {}: its JWT is older than the password of user id {}, or that may be so, not replaced", name, userId);
						continue;
					}
					String jwt = issueJwt(user, departmentPasswordKey, audience, name);
					changes.put(name, update(name, current -> refreshJwt(current, userId, instanceName, jwt)));
				}
			} catch (Exception e) {
				changes.put(name, () -> {
					throw e;
				});
			}
		}
		writeAfterCommit(changes, user.getId(), null, getModifiedUserId(), "the crypto upgrade of user " + userId);
	}

	/**
	 * When the password was set. Null if that is not known: a password whose expiry goes on with the one before has the
	 * timestamp of that one.
	 */
	private static Timestamp getPasswordChangeTimestamp(Password password) {
		Password previousPassword = password.getPreviousPassword();
		return previousPassword != null && password.getTimestamp() != null && password.getTimestamp().equals(previousPassword.getTimestamp()) ? null
				: password.getTimestamp();
	}

	/**
	 * The names of the secrets with a JWT of this instance, by the id of its user. Secrets that cannot be read are added to
	 * the list given.
	 */
	public static Map<Long, List<String>> getJwtSecrets(List<String> unreadable) throws IOException {
		LinkedHashMap<Long, List<String>> result = new LinkedHashMap<Long, List<String>>();
		if (!isSecretStoreAvailable()) {
			return result;
		}
		String instanceName = Settings.getInstanceName();
		Iterator<String> it = SecretStore.listReadable(unreadable).iterator();
		while (it.hasNext()) {
			String name = it.next();
			try {
				String jwt = CoreUtil.getCredentialSecretValue(SecretStore.getSecret(name), CoreUtil.CREDENTIAL_SECRET_JWT_KEY);
				if (!CommonUtil.isEmptyString(jwt) && instanceName.equals(AuthTokenManager.getIssuer(jwt))) {
					result.computeIfAbsent(Long.valueOf(AuthTokenManager.getSubject(jwt)), userId -> new ArrayList<String>()).add(name);
				}
			} catch (IOException | IllegalArgumentException e) {
				unreadable.add(name);
			}
		}
		return result;
	}

	/**
	 * Why the JWT of a secret is not accepted, null if it is. Needs a transaction.
	 */
	public String getJwtSecretError(String name) {
		try {
			authTokenManager.verify(CoreUtil.getCredentialSecretValue(SecretStore.getSecret(name), CoreUtil.CREDENTIAL_SECRET_JWT_KEY));
			return null;
		} catch (AuthenticationException e) {
			return e.getCause() != null ? e.getCause().getMessage() : e.getErrorCode();
		} catch (IOException | IllegalArgumentException e) {
			return e.getMessage();
		}
	}

	/**
	 * A JWT without expiry for a secret, like DBTool -cjwt, from the key of the user's last password that is stored for the
	 * department.
	 */
	private String issueJwt(User user, DepartmentPasswordKey departmentPasswordKey, String audience, String secretName) throws Exception {
		Password lastPassword = authTokenManager.getPassword(user);
		return authTokenManager.issue(lastPassword, audience.length() > 0 ? null : CryptoUtil.decryptStoredKey(lastPassword, departmentPasswordKey),
				audience.length() > 0 ? audience : null, null, secretName, null);
	}

	private void refreshUser(User user, String plainNewPassword, String plainDepartmentPassword, Boolean signupSecret, Long modifiedUserId, String reason) {
		if (!isSecretStoreAvailable()) {
			return;
		}
		LinkedHashMap<String, SecretChange> changes = new LinkedHashMap<String, SecretChange>();
		String signupSecretName = signupSecret != null ? getSignupSecretName(user.getName()) : null;
		if (signupSecret != null && signupSecretName == null) {
			logger.warn("user {} has no Signup secret and none can be created, none written or deleted after {}", user.getName(), reason);
		}
		String deletedSecretName = signupSecret != null && !signupSecret ? signupSecretName : null;
		UnaryOperator<String> signupRefresh = null;
		try {
			String userId = Long.toString(user.getId());
			String userName = user.getName();
			String instanceName = Settings.getInstanceName();
			LinkedHashMap<String, String> secrets = readSecrets(reason);
			// the new JWTs by the name of the secret, built here with the key of the new password:
			HashMap<String, String> jwts = new HashMap<String, String>();
			Iterator<Map.Entry<String, String>> it = secrets.entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<String, String> secret = it.next();
				String audience = getRefreshedJwtAudience(secret.getValue(), userId, instanceName);
				if (audience != null && !secret.getKey().equals(deletedSecretName)) {
					String jwt = CoreUtil.getCredentialSecretValue(secret.getValue(), CoreUtil.CREDENTIAL_SECRET_JWT_KEY);
					if (AuthTokenManager.isOutdated(jwt)) {
						// of the format of before: it worked until now only if it is of the password that was just replaced
						Password previousPassword = authTokenManager.getPassword(user).getPreviousPassword();
						if (previousPassword == null || !AuthTokenManager.isIssuedSince(jwt, getPasswordChangeTimestamp(previousPassword))) {
							logger.warn("secret {}: its JWT is older than the password before of user id {}, or that may be so, no new one after {}", secret.getKey(), userId,
									reason);
							continue;
						}
					} else if (!authTokenManager.isRegistered(jwt, user)) {
						logger.info("secret {}: its JWT was revoked, no new one after {}", secret.getKey(), reason);
						continue;
					}
					try {
						jwts.put(secret.getKey(), issueJwt(user, CryptoUtil.getDepartmentPasswordKey(user.getDepartment(), plainDepartmentPassword), audience, secret.getKey()));
					} catch (Exception e) {
						// journaled as failed, the other secrets are updated:
						changes.put(secret.getKey(), () -> {
							throw e;
						});
					}
				}
			}
			signupRefresh = current -> refresh(current, userId, userName, instanceName, jwts.get(signupSecretName), plainNewPassword);
			Iterator<Map.Entry<String, String>> secretIt = secrets.entrySet().iterator();
			while (secretIt.hasNext()) {
				Map.Entry<String, String> secret = secretIt.next();
				if (secret.getKey().equals(signupSecretName) || changes.containsKey(secret.getKey())) {
					// written or deleted below, or no new JWT
					continue;
				}
				String jwt = jwts.get(secret.getKey());
				if (refresh(secret.getValue(), userId, userName, instanceName, jwt, plainNewPassword) != null) {
					// applied again to the secret as it is after the commit:
					changes.put(secret.getKey(), update(secret.getKey(), current -> refresh(current, userId, userName, instanceName, jwt, plainNewPassword)));
				}
			}
		} catch (Exception e) {
			logger.error("the credential secrets could not be checked after " + reason, e);
			changes.clear();
		}
		if (signupSecretName != null) {
			if (signupSecret) {
				// not if no new JWT could be built for it: journaled as failed
				changes.putIfAbsent(signupSecretName, writeSignupSecret(signupSecretName, user.getName(), plainNewPassword, signupRefresh));
			} else {
				changes.put(signupSecretName, deleteSignupSecret(signupSecretName, user.getName()));
			}
		}
		writeAfterCommit(changes, user.getId(), null, modifiedUserId, reason);
	}

	/**
	 * The audience of the secret's JWT ("" for none) if it is to be replaced: a non-expiring JWT of the user, issued by
	 * this instance. Null otherwise.
	 */
	private static String getRefreshedJwtAudience(String secret, String userId, String instanceName) {
		String jwt = CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_JWT_KEY);
		if (jwt != null && userId.equals(AuthTokenManager.getSubject(jwt)) && instanceName.equals(AuthTokenManager.getIssuer(jwt)) && !AuthTokenManager.isExpiring(jwt)) {
			String audience = AuthTokenManager.getJwtAudience(jwt);
			return audience != null ? audience : "";
		}
		return null;
	}

	/**
	 * Whether the secret, as it is now, has a JWT the new one can replace: of the user, and for the same audience. The
	 * secret can have been changed since the new JWT was issued.
	 */
	private static boolean isReplaceable(String secret, String userId, String instanceName, String jwt) {
		String audience = AuthTokenManager.getJwtAudience(jwt);
		return (audience != null ? audience : "").equals(getRefreshedJwtAudience(secret, userId, instanceName));
	}

	/**
	 * The secret with the user's JWT replaced, or null if it has none (any more).
	 */
	private static String refreshJwt(String secret, String userId, String instanceName, String jwt) {
		return isReplaceable(secret, userId, instanceName, jwt)
				? CoreUtil.setCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_JWT_KEY, jwt) + "\n"
				: null;
	}

	/**
	 * The secret with the user's JWT and password replaced, or null if nothing of it is the user's.
	 *
	 * @param jwt
	 *            null to leave the JWT
	 */
	private static String refresh(String secret, String userId, String userName, String instanceName, String jwt, String plainNewPassword) {
		String value = secret;
		if (jwt != null && isReplaceable(secret, userId, instanceName, jwt)) {
			value = CoreUtil.setCredentialSecretValue(value, CoreUtil.CREDENTIAL_SECRET_JWT_KEY, jwt);
		}
		if (userName.equals(CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_USERNAME_KEY))
				&& CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY) != null) {
			value = CoreUtil.setCredentialSecretValue(value, CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY, plainNewPassword);
		}
		// a trailing line break, like DBTool -cjwt writes it:
		return value.equals(secret) ? null : value + "\n";
	}

	private void journal(final Map<String, Outcome> outcomes, final Long userId, final Long departmentId, final Long modifiedUserId) {
		try {
			TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
			// the transaction of the password change is committed already:
			transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
			transactionTemplate.execute(new TransactionCallbackWithoutResult() {

				@Override
				protected void doInTransactionWithoutResult(TransactionStatus status) {
					try {
						Timestamp now = new Timestamp(System.currentTimeMillis());
						User modified = modifiedUserId != null ? userDao.load(modifiedUserId) : null;
						User user = null;
						Department department = null;
						String title;
						if (userId != null) {
							user = userDao.load(userId);
							title = CommonUtil.userOutVOToString(userDao.toUserOutVO(user));
						} else {
							department = departmentDao.load(departmentId);
							title = CommonUtil.departmentOutVOToString(departmentDao.toDepartmentOutVO(department));
						}
						Iterator<Map.Entry<String, Outcome>> it = outcomes.entrySet().iterator();
						while (it.hasNext()) {
							Map.Entry<String, Outcome> outcome = it.next();
							String code = outcome.getValue().code != null ? outcome.getValue().code : SystemMessageCodes.CREDENTIAL_SECRET_UPDATE_FAILED;
							Object[] titleArgs = new Object[] { title, outcome.getKey() };
							Object[] commentArgs = new Object[] { outcome.getKey(), outcome.getValue().cause };
							if (user != null) {
								journalEntryDao.addSystemMessage(user, now, modified, code, titleArgs, commentArgs);
							} else {
								journalEntryDao.addSystemMessage(department, now, modified, code, titleArgs, commentArgs);
							}
						}
					} catch (Exception e) {
						throw new RuntimeException(e);
					}
				}
			});
		} catch (Exception e) {
			logger.error("the outcome of the credential secret updates could not be journaled", e);
		}
	}

	public void setAuthTokenManager(AuthTokenManager authTokenManager) {
		this.authTokenManager = authTokenManager;
	}

	public void setDepartmentDao(DepartmentDao departmentDao) {
		this.departmentDao = departmentDao;
	}

	public void setJournalEntryDao(JournalEntryDao journalEntryDao) {
		this.journalEntryDao = journalEntryDao;
	}

	public void setTransactionManager(PlatformTransactionManager transactionManager) {
		this.transactionManager = transactionManager;
	}

	public void setUserDao(UserDao userDao) {
		this.userDao = userDao;
	}

	private void write(Map<String, SecretChange> changes, Long userId, Long departmentId, Long modifiedUserId, String reason) {
		LinkedHashMap<String, Outcome> outcomes = new LinkedHashMap<String, Outcome>();
		Iterator<Map.Entry<String, SecretChange>> it = changes.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, SecretChange> change = it.next();
			try {
				// only an existing secret that still matches is changed (none is created again, except a Signup secret):
				String code = change.getValue().apply();
				if (code == null) {
					logger.info("secret {} not changed after {}: it does not exist, or is not the one to update any more", change.getKey(), reason);
					continue;
				}
				outcomes.put(change.getKey(), new Outcome(code, null));
				logger.info("secret {} {} after {}", change.getKey(), SystemMessageCodes.CREDENTIAL_SECRET_DELETED.equals(code) ? "deleted"
						: (SystemMessageCodes.CREDENTIAL_SECRET_WRITTEN.equals(code) ? "written" : "updated"), reason);
			} catch (Exception e) {
				// the message names files only, never the value:
				String cause = e.toString();
				outcomes.put(change.getKey(), new Outcome(null, cause));
				logger.error("secret {} could not be updated after {}: {}", change.getKey(), reason, cause);
			}
		}
		// without a user to journal on (e.g. a deletion by dbtool) only logged
		if (outcomes.size() > 0 && (userId != null || departmentId != null)) {
			journal(outcomes, userId, departmentId, modifiedUserId);
		}
	}

	private void writeAfterCommit(final Map<String, SecretChange> changes, final Long userId, final Long departmentId, final Long modifiedUserId,
			final String reason) {
		if (changes.size() == 0) {
			return;
		}
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {

				@Override
				public void afterCommit() {
					write(changes, userId, departmentId, modifiedUserId, reason);
				}
			});
		} else {
			write(changes, userId, departmentId, modifiedUserId, reason);
		}
	}
}
