package org.phoenixctms.ctsms.security;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.SecretStore;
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
 * <li>a user password: every secret with a JWT of the user (jwt=, by the user id) gets a new non-expiring JWT, every
 * secret with the user's name (username=) the new password (password=);</li>
 * <li>a department password: the secret departments/&lt;department name l10n key&gt; (read by the account creator) gets
 * the new password.</li>
 * </ul>
 * Only existing secrets are updated, none is created. The secrets are written after the password change is committed,
 * so a change that is rolled back leaves them alone. A secret that cannot be written does not undo the change: the
 * outcome of each secret is journaled (user or department journal) and logged, never its value. Without a secrets
 * directory (CTSMS_SECRETS) nothing happens.
 *
 * Concurrent changes of the same password are not ordered: in that rare case a secret can end up with the older of the
 * two new passwords.
 */
public class CredentialSecretRefresh {

	public final static String DEPARTMENT_PASSWORD_SECRET_PREFIX = "departments/";
	private final static Logger logger = LoggerFactory.getLogger(CredentialSecretRefresh.class);

	/**
	 * The user who changes the password, for the journal entries written after the commit: the service call clears the
	 * user context before (AuthenticationInterceptor). Null without a logged in user (e.g. dbtool -cdp).
	 */
	private static Long getModifiedUserId() {
		User user = CoreUtil.getUser();
		return user != null ? user.getId() : null;
	}

	private static boolean isSecretStoreAvailable() {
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

	/**
	 * To be called in the transaction of a department password change, after the change.
	 */
	public void afterDepartmentPasswordChange(Department department, String plainNewDepartmentPassword) {
		if (!isSecretStoreAvailable()) {
			return;
		}
		String name = DEPARTMENT_PASSWORD_SECRET_PREFIX + department.getNameL10nKey();
		try {
			SecretStore.checkName(name);
			if (!SecretStore.exists(name)) {
				return;
			}
		} catch (IOException | IllegalArgumentException e) {
			// the l10n key is no valid secret name: no secret to keep in step
			return;
		}
		LinkedHashMap<String, String> updates = new LinkedHashMap<String, String>();
		updates.put(name, plainNewDepartmentPassword);
		writeAfterCommit(updates, null, department.getId(), getModifiedUserId());
	}

	/**
	 * To be called in the transaction of a user password change, after the change.
	 *
	 * @param plainDepartmentPassword
	 *            the password of the user's department, to decrypt the keys a new JWT is built with
	 */
	public void afterUserPasswordChange(User user, String plainNewPassword, String plainDepartmentPassword) {
		if (!isSecretStoreAvailable()) {
			return;
		}
		LinkedHashMap<String, String> updates = new LinkedHashMap<String, String>();
		try {
			ArrayList<String> unreadable = new ArrayList<String>();
			List<String> names = SecretStore.listReadable(unreadable);
			Iterator<String> it = unreadable.iterator();
			while (it.hasNext()) {
				logger.warn("secret {} is not readable, it was not checked after the password change of user {}", it.next(), user.getName());
			}
			String userId = Long.toString(user.getId());
			String instanceName = Settings.getInstanceName();
			String jwt = null;
			it = names.iterator();
			while (it.hasNext()) {
				String name = it.next();
				String secret;
				try {
					secret = SecretStore.getSecret(name);
				} catch (IOException | IllegalArgumentException e) {
					logger.warn("secret {} could not be read, it was not checked after the password change of user {}: {}", name, user.getName(), e.getMessage());
					continue;
				}
				String value = secret;
				String secretJwt = CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_JWT_KEY);
				if (secretJwt != null && userId.equals(CoreUtil.getJwtSubject(secretJwt)) && instanceName.equals(CoreUtil.getJwtIssuer(secretJwt))) {
					if (jwt == null) {
						// like DBTool -cjwt: no expiry, no audience
						jwt = Authenticator.buildJwt(user, plainNewPassword,
								CryptoUtil.getPrivateKey(CryptoUtil.decryptPrivateKey(user.getKeyPair(), plainDepartmentPassword)),
								CryptoUtil.getDepartmentKey(CryptoUtil.decryptDepartmentKey(user.getDepartment(), plainDepartmentPassword)), null, null);
					}
					value = CoreUtil.setCredentialSecretValue(value, CoreUtil.CREDENTIAL_SECRET_JWT_KEY, jwt);
				}
				if (user.getName().equals(CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_USERNAME_KEY))
						&& CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY) != null) {
					value = CoreUtil.setCredentialSecretValue(value, CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY, plainNewPassword);
				}
				if (!value.equals(secret)) {
					// a trailing line break, like DBTool -cjwt writes it
					updates.put(name, value + "\n");
				}
			}
		} catch (Exception e) {
			logger.error("the credential secrets could not be checked after the password change of user " + user.getName(), e);
			return;
		}
		writeAfterCommit(updates, user.getId(), null, getModifiedUserId());
	}

	private void journal(final Map<String, String> outcomes, final Long userId, final Long departmentId, final Long modifiedUserId) {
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
						Iterator<Map.Entry<String, String>> it = outcomes.entrySet().iterator();
						while (it.hasNext()) {
							Map.Entry<String, String> outcome = it.next();
							String code = outcome.getValue() == null ? SystemMessageCodes.CREDENTIAL_SECRET_UPDATED : SystemMessageCodes.CREDENTIAL_SECRET_UPDATE_FAILED;
							Object[] titleArgs = new Object[] { title, outcome.getKey() };
							Object[] commentArgs = new Object[] { outcome.getKey(), outcome.getValue() };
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

	private void write(Map<String, String> updates, Long userId, Long departmentId, Long modifiedUserId) {
		String owner = userId != null ? "user " + userId : "department " + departmentId;
		LinkedHashMap<String, String> outcomes = new LinkedHashMap<String, String>();
		Iterator<Map.Entry<String, String>> it = updates.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, String> update = it.next();
			try {
				SecretStore.setSecret(update.getKey(), update.getValue());
				outcomes.put(update.getKey(), null);
				logger.info("secret {} updated after the password change of {}", update.getKey(), owner);
			} catch (Exception e) {
				// the message names files only, never the value:
				String cause = e.toString();
				outcomes.put(update.getKey(), cause);
				logger.error("secret {} could not be updated after the password change of {}: {}", update.getKey(), owner, cause);
			}
		}
		journal(outcomes, userId, departmentId, modifiedUserId);
	}

	private void writeAfterCommit(final Map<String, String> updates, final Long userId, final Long departmentId, final Long modifiedUserId) {
		if (updates.size() == 0) {
			return;
		}
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {

				@Override
				public void afterCommit() {
					write(updates, userId, departmentId, modifiedUserId);
				}
			});
		} else {
			write(updates, userId, departmentId, modifiedUserId);
		}
	}
}
