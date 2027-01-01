package org.phoenixctms.ctsms.executable.migration;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.Search;
import org.phoenixctms.ctsms.SearchParameter;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.KeyPair;
import org.phoenixctms.ctsms.domain.KeyPairDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.PasswordUnlock;
import org.phoenixctms.ctsms.domain.PasswordUnlockDao;
import org.phoenixctms.ctsms.domain.SignatureDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.security.CredentialSecretRefresh;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.DepartmentPasswordKey;
import org.phoenixctms.ctsms.security.SigningKey;
import org.phoenixctms.ctsms.security.UserKeyPairs;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DBToolOptions;
import org.phoenixctms.ctsms.util.ExecUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.util.SecretStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/**
 * The crypto upgrade: one task for everything that is stored again when the algorithms change. The steps run in this
 * order, each leaves out what is done already, so the task is started again after a failure:
 * <ol>
 * <li>department keys in the current crypto version, new key pairs for the users with an outdated one</li>
 * <li>the signatures of former modules, which are made of encrypted values, by those of the current ones: see
 * {@link SignatureUpgrader}. If one cannot be recreated the task ends here with an error</li>
 * <li>the passwords of the users in the current crypto version, and the private keys encrypted with a key only the password
 * gives. No signature can be recreated any more: nobody but the user opens the private key, see {@link UserKeyPairs}</li>
 * <li>the encrypted values of the database and their search hashes in one pass, see {@link EncryptedValueUpgrader}</li>
 * <li>the credential secrets with a JWT of the format of before, which is not accepted any more, get a new one. The secrets
 * whose JWT is not accepted at the end are listed: they need dbtool -cjwt</li>
 * </ol>
 * All passwords of a user (the current one and the earlier ones, with their authenticator secrets) are stored in the current
 * crypto version (see CryptoUtil.PASSWORD_CRYPTO_VERSION), and get a token key. The users do not have to type their passwords: the department
 * password opens what is stored of them, and it is read from the secret store. Without
 * this task a password is stored again when its user logs in, the earlier passwords of a user never.
 * <p>
 * It runs while the system is in use. Each user is a transaction of its own, so a run that is stopped goes on where it
 * was the next time, and a second run changes nothing.
 */
public class CryptoVersionUpgrader {

	private interface UserTask {

		/**
		 * @return the key pairs and the passwords stored again
		 */
		long[] process(Long userId) throws Exception;
	}

	private static final class DepartmentResult {

		private DepartmentPasswordKey key;
		private SecretKey departmentKey;
		private ArrayList<Long> userIds = new ArrayList<Long>();
		private long updated;
	}

	private static final int MAX_THREADS = 16;
	@Autowired
	private DepartmentDao departmentDao;
	@Autowired
	private UserDao userDao;
	@Autowired
	private KeyPairDao keyPairDao;
	@Autowired
	private PasswordDao passwordDao;
	@Autowired
	private SignatureDao signatureDao;
	@Autowired
	private PasswordUnlockDao passwordUnlockDao;
	@Autowired
	private PlatformTransactionManager transactionManager;
	@Autowired
	private EncryptedValueUpgrader encryptedValueUpgrader;
	@Autowired
	private SignatureUpgrader signatureUpgrader;
	@Autowired
	private CredentialSecretRefresh credentialSecretRefresh;
	private JobOutput jobOutput;

	public CryptoVersionUpgrader() {
	}

	private <T> T inTransaction(Callable<T> work) throws Exception {
		TransactionStatus transaction = transactionManager.getTransaction(new DefaultTransactionDefinition());
		T result;
		try {
			result = work.call();
		} catch (Throwable t) {
			transactionManager.rollback(transaction);
			if (t instanceof Exception) {
				throw (Exception) t;
			}
			throw (Error) t;
		}
		transactionManager.commit(transaction);
		return result;
	}

	/**
	 * @param departmentL10nKey         only this department, null for all
	 * @param plainDepartmentPassword   the password of that department, null to read it from the secret store
	 * @param removeChangedSignatures  removes the signatures of forms changed after they were signed, see SignatureUpgrader
	 * @return the number of rows stored again
	 */
	public long upgrade(String departmentL10nKey, String plainDepartmentPassword, boolean removeChangedSignatures) throws Exception {
		checkArguments(departmentL10nKey, plainDepartmentPassword);
		int threads = configureThreads();
		jobOutput.println("crypto version: " + CryptoUtil.CRYPTO_VERSION + ", of passwords: " + CryptoUtil.PASSWORD_CRYPTO_VERSION + ", of key pairs: " + CryptoUtil.KEY_PAIR_CRYPTO_VERSION);
		ArrayList<Long> departmentIds = getDepartmentIds(departmentL10nKey);
		long updated = 0l;
		// of the departments whose password is at hand
		HashMap<Long, SecretKey> departmentKeys = new HashMap<Long, SecretKey>();
		HashMap<Long, DepartmentPasswordKey> passwordKeys = new HashMap<Long, DepartmentPasswordKey>();
		LinkedHashMap<Long, List<Long>> userIds = new LinkedHashMap<Long, List<Long>>();
		HashSet<Long> leftSigneeIds = new HashSet<Long>();
		ExecutorService executor = Executors.newFixedThreadPool(threads);
		try {
			Iterator<Long> it = departmentIds.iterator();
			while (it.hasNext()) {
				Long departmentId = it.next();
				try {
					updated += upgradeDepartment(departmentId, plainDepartmentPassword, departmentKeys, passwordKeys, userIds, executor);
				} catch (Exception e) {
					// rolled back: the department stays as it was (its users are upgraded when they log in), the others go on
					jobOutput.println("department id " + departmentId + ": not upgraded: " + JobOutput.getErrorText(e));
				}
			}
			updated += signatureUpgrader.upgrade(new SignatureUpgrader.DepartmentKeys(departmentKeys, passwordKeys),
					CommonUtil.isEmptyString(departmentL10nKey) ? null : departmentIds.get(0), removeChangedSignatures, leftSigneeIds, executor);
			updated += convertUsers(passwordKeys, userIds, leftSigneeIds, executor);
			updated += encryptedValueUpgrader.upgrade(departmentKeys, executor);
			replaceJwtSecrets(departmentIds, passwordKeys);
		} finally {
			executor.shutdownNow();
			executor.awaitTermination(1, TimeUnit.HOURS);
		}
		jobOutput.println("total rows updated: " + updated);
		printLegacyRows(departmentIds);
		return updated;
	}

	/**
	 * Verifies the signatures and prints what {@link #upgrade} would list, without changing anything.
	 *
	 * @return the number of current signatures that are not valid
	 */
	public long verifySignatures(String departmentL10nKey, String plainDepartmentPassword) throws Exception {
		checkArguments(departmentL10nKey, plainDepartmentPassword);
		int threads = configureThreads();
		HashMap<Long, SecretKey> departmentKeys = new HashMap<Long, SecretKey>();
		HashMap<Long, DepartmentPasswordKey> passwordKeys = new HashMap<Long, DepartmentPasswordKey>();
		Iterator<Long> it = getDepartmentIds(departmentL10nKey).iterator();
		while (it.hasNext()) {
			Long departmentId = it.next();
			inTransaction(() -> {
				Department department = departmentDao.load(departmentId);
				DepartmentPasswordKey key = openDepartment(department, plainDepartmentPassword, "its signatures cannot be recreated");
				if (key != null) {
					passwordKeys.put(departmentId, key);
					departmentKeys.put(departmentId, CryptoUtil.getDepartmentKey(CryptoUtil.decryptDepartmentKey(department, key)));
				}
				return null;
			});
		}
		ExecutorService executor = Executors.newFixedThreadPool(threads);
		try {
			return signatureUpgrader.verify(new SignatureUpgrader.DepartmentKeys(departmentKeys, passwordKeys), !CommonUtil.isEmptyString(departmentL10nKey), executor);
		} finally {
			executor.shutdownNow();
			executor.awaitTermination(1, TimeUnit.HOURS);
		}
	}

	private static void checkArguments(String departmentL10nKey, String plainDepartmentPassword) {
		if (CommonUtil.isEmptyString(departmentL10nKey) && plainDepartmentPassword != null) {
			throw new IllegalArgumentException("a department password (-" + DBToolOptions.DEPARTMENT_PASSWORD_OPT + ") requires the department (-"
					+ DBToolOptions.DEPARTMENT_L10N_KEY_OPT + ")");
		}
	}

	private int configureThreads() {
		// One derivation per password, about a quarter of a second of a processor each: all processors, not the half of
		// them a running system (master_key_derivation_max_parallel) leaves to the other calls. This is a JVM of its own
		// that runs once, in the upgrade while nobody is logged in. Every thread holds a database connection.
		int threads = Math.min(Runtime.getRuntime().availableProcessors(), MAX_THREADS);
		CryptoUtil.configureMasterKeyDerivation(threads, 0);
		jobOutput.println("threads: " + threads);
		return threads;
	}

	private ArrayList<Long> getDepartmentIds(String departmentL10nKey) throws Exception {
		return inTransaction(() -> {
			ArrayList<Long> ids = new ArrayList<Long>();
			if (!CommonUtil.isEmptyString(departmentL10nKey)) {
				ids.add(ExecUtil.departmentL10nKeyToId(departmentL10nKey, departmentDao, jobOutput));
			} else {
				Iterator<Department> it = departmentDao.loadAllSorted(0, 0).iterator();
				while (it.hasNext()) {
					ids.add(it.next().getId());
				}
			}
			return ids;
		});
	}

	private String getDepartmentPassword(String l10nKey) throws Exception {
		String name = CredentialSecretRefresh.getDepartmentPasswordSecretName(l10nKey);
		if (name == null || !SecretStore.exists(name)) {
			return null;
		}
		return SecretStore.getSecret(name);
	}

	/**
	 * @return null if the password is not at hand
	 */
	private DepartmentPasswordKey openDepartment(Department department, String plainDepartmentPassword, String consequence) throws Exception {
		String l10nKey = department.getNameL10nKey();
		String plainPassword = plainDepartmentPassword != null ? plainDepartmentPassword : getDepartmentPassword(l10nKey);
		if (plainPassword == null) {
			jobOutput.println("department " + l10nKey + ": no secret " + CredentialSecretRefresh.DEPARTMENT_PASSWORD_SECRET_PREFIX + l10nKey + ", " + consequence);
			return null;
		}
		DepartmentPasswordKey result = CryptoUtil.getDepartmentPasswordKey(department, plainPassword);
		if (!CryptoUtil.checkDepartmentPassword(department, result)) {
			jobOutput.println("department " + l10nKey + ": "
					+ (plainDepartmentPassword != null ? "wrong department password"
							: "the secret " + CredentialSecretRefresh.DEPARTMENT_PASSWORD_SECRET_PREFIX + l10nKey + " is not the department password")
					+ ", " + consequence);
			return null;
		}
		return result;
	}

	private long upgradeDepartment(Long departmentId, String plainDepartmentPassword, Map<Long, SecretKey> departmentKeys, Map<Long, DepartmentPasswordKey> passwordKeys,
			Map<Long, List<Long>> userIds, ExecutorService executor) throws Exception {
		// the department, under the lock a department password change takes:
		DepartmentResult result = inTransaction(() -> {
			Department department = departmentDao.load(departmentId, LockMode.PESSIMISTIC_WRITE);
			String l10nKey = department.getNameL10nKey();
			DepartmentResult departmentResult = new DepartmentResult();
			departmentResult.key = openDepartment(department, plainDepartmentPassword, "not upgraded (give its password with -" + DBToolOptions.DEPARTMENT_L10N_KEY_OPT
					+ " and -" + DBToolOptions.DEPARTMENT_PASSWORD_OPT + "; otherwise the password and the key pair of a user are upgraded when the user logs in)");
			if (departmentResult.key == null) {
				return null;
			}
			if (CryptoUtil.upgradeDepartment(department, departmentResult.key)) {
				departmentDao.update(department);
				departmentResult.updated++;
			}
			departmentResult.departmentKey = CryptoUtil.getDepartmentKey(CryptoUtil.decryptDepartmentKey(department, departmentResult.key));
			Iterator<User> usersIt = department.getUsers().iterator();
			while (usersIt.hasNext()) {
				departmentResult.userIds.add(usersIt.next().getId());
			}
			jobOutput.println("department " + l10nKey + ": department key " + (departmentResult.updated > 0l ? "upgraded" : "is current") + ", "
					+ departmentResult.userIds.size() + " users");
			return departmentResult;
		});
		if (result == null) {
			return 0l;
		}
		departmentKeys.put(departmentId, result.departmentKey);
		passwordKeys.put(departmentId, result.key);
		userIds.put(departmentId, result.userIds);
		long keyPairs = processUsers(result.userIds, userId -> new long[] { replaceOutdatedKeyPair(userId, result.key), 0l }, executor)[0];
		if (keyPairs > 0l) {
			jobOutput.println(keyPairs + " new key pairs");
		}
		return result.updated + keyPairs;
	}

	/**
	 * Each user in a transaction, under the lock of the user.
	 *
	 * @return the key pairs and the passwords stored again, without those rolled back
	 */
	private long[] processUsers(List<Long> userIds, UserTask task, ExecutorService executor) throws Exception {
		ArrayList<Future<long[]>> futures = new ArrayList<Future<long[]>>(userIds.size());
		Iterator<Long> userIdsIt = userIds.iterator();
		while (userIdsIt.hasNext()) {
			Long userId = userIdsIt.next();
			futures.add(executor.submit(() -> processUserInThread(userId, task)));
		}
		long[] result = new long[] { 0l, 0l };
		Iterator<Future<long[]>> futuresIt = futures.iterator();
		while (futuresIt.hasNext()) {
			try {
				long[] updated = futuresIt.next().get();
				result[0] += updated[0];
				result[1] += updated[1];
			} catch (ExecutionException e) {
				if (e.getCause() instanceof Exception) {
					throw (Exception) e.getCause();
				}
				throw e;
			}
		}
		return result;
	}

	private long[] processUserInThread(Long userId, UserTask task) throws Exception {
		JobOutput.setLinePrefixThreadNumber(JobOutput.getCurrentThreadNumber());
		try {
			return inTransaction(() -> task.process(userId));
		} catch (Exception e) {
			// rolled back: the key pairs and the passwords of the user stay as they were, the others go on
			jobOutput.println("user id " + userId + ": not upgraded: " + JobOutput.getErrorText(e));
			return new long[] { 0l, 0l };
		} finally {
			CoreUtil.clearUserContext();
			JobOutput.clearLinePrefixThreadNumber();
		}
	}

	/**
	 * Under the lock password changes, department password changes and the move of a user to another department take.
	 * Everything is read from the database under it (the system is in use: a row read before, or cached, may have been stored
	 * for another department or department password meanwhile, and would be written back as it was).
	 *
	 * @return null if the department password is not the one of the user's department any more
	 */
	private User loadUser(Long userId, DepartmentPasswordKey key) throws Exception {
		User user = userDao.load(userId, LockMode.PESSIMISTIC_WRITE);
		if (user == null) {
			return null;
		}
		departmentDao.refresh(user.getDepartment());
		// the key itself is written with: a department with the same plain password has another salt
		if (!CryptoUtil.isDepartmentPasswordKey(user.getDepartment(), key) || !CryptoUtil.checkDepartmentPassword(user.getDepartment(), key)) {
			jobOutput.println("user " + user.getName() + ": moved to another department, or the department password changed meanwhile: not upgraded");
			return null;
		}
		if (user.getKeyPair() != null) {
			keyPairDao.refresh(user.getKeyPair());
		}
		return user;
	}

	/**
	 * The new key pair signs the signatures of former modules again, so the department password opens it until
	 * {@link #convertUser}. That of a user whose password is stored in the current version is replaced at the login.
	 */
	private long replaceOutdatedKeyPair(Long userId, DepartmentPasswordKey key) throws Exception {
		User user = loadUser(userId, key);
		if (user == null || user.getKeyPair() == null || !CryptoUtil.isOutdated(user.getKeyPair())) {
			return 0l;
		}
		Password lastPassword = passwordDao.findLastPassword(userId);
		if (lastPassword != null) {
			passwordDao.refresh(lastPassword);
			if (!CryptoUtil.isLegacy(lastPassword)) {
				return 0l;
			}
		}
		UserKeyPairs.replaceLegacy(user, key, new Timestamp(System.currentTimeMillis()), keyPairDao);
		return 1l;
	}

	/**
	 * After the signatures are recreated: the department password opens no private key any more.
	 */
	private long convertUsers(Map<Long, DepartmentPasswordKey> passwordKeys, Map<Long, List<Long>> userIds, Set<Long> leftSigneeIds, ExecutorService executor)
			throws Exception {
		long keyPairs = 0l;
		long passwords = 0l;
		Iterator<Map.Entry<Long, List<Long>>> it = userIds.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<Long, List<Long>> department = it.next();
			DepartmentPasswordKey key = passwordKeys.get(department.getKey());
			long[] updated = processUsers(department.getValue(), userId -> {
				if (leftSigneeIds.contains(userId)) {
					jobOutput.println("user id " + userId + ": not upgraded, signed forms with signatures of a former module a run for the other site has to recreate");
					return new long[] { 0l, 0l };
				}
				return convertUser(userId, key);
			}, executor);
			keyPairs += updated[0];
			passwords += updated[1];
		}
		jobOutput.println("users: " + keyPairs + " key pairs, " + passwords + " passwords upgraded");
		return keyPairs + passwords;
	}

	/**
	 * All passwords of the user in the current version, and with the last one the key pairs.
	 *
	 * @return the current key pairs and the passwords stored again
	 */
	private long[] convertUser(Long userId, DepartmentPasswordKey key) throws Exception {
		long[] result = new long[] { 0l, 0l };
		User user = loadUser(userId, key);
		if (user == null) {
			return result;
		}
		Password lastPassword = passwordDao.findLastPassword(userId);
		if (lastPassword == null) {
			if (user.getKeyPair() != null && !isKeyPairUsed(user)) {
				// made when the user was added. The first password makes one
				UserKeyPairs.remove(user, keyPairDao);
				result[0]++;
			}
			return result;
		}
		Iterator<Password> passwordsIt = user.getPasswords().iterator();
		while (passwordsIt.hasNext()) {
			Password password = passwordsIt.next();
			passwordDao.refresh(password);
			if (!CryptoUtil.isLegacy(password) || CryptoUtil.isCleared(password)) {
				// a former password that was cleared holds nothing to store again
				continue;
			}
			if (password.getEncryptedPassword() == null) {
				jobOutput.println("user " + user.getName() + ": password id " + password.getId() + " is not stored for the department, not upgraded");
				continue;
			}
			// the stored password has to be the one the user logs in with, or the upgrade would change that:
			if (!CryptoUtil.checkStoredPassword(password, key)) {
				jobOutput.println("user " + user.getName() + ": password id " + password.getId()
						+ " differs from the password stored for the department, not upgraded (it is upgraded when the user logs in)");
				continue;
			}
			SigningKey signingKey = CryptoUtil.upgradePassword(password, key);
			if (!CryptoUtil.isConsistent(password, key)) {
				throw new IllegalStateException("password id " + password.getId() + " of user " + user.getName() + " cannot be read after the upgrade");
			}
			passwordDao.update(password);
			result[1]++;
			if (password.equals(lastPassword)) {
				UserKeyPairs.convert(user, key, signingKey, new Timestamp(System.currentTimeMillis()), keyPairDao);
				if (!UserKeyPairs.isConsistent(user, signingKey, keyPairDao)) {
					throw new IllegalStateException("the key pairs of user " + user.getName() + " cannot be read after the upgrade");
				}
				result[0]++;
			}
		}
		return result;
	}

	private boolean isKeyPairUsed(User user) throws Exception {
		Iterator<KeyPair> it = UserKeyPairs.load(user, keyPairDao).iterator();
		while (it.hasNext()) {
			if (!signatureDao.search(new Search(new SearchParameter[] {
					new SearchParameter("keyPair.id", it.next().getId(), SearchParameter.EQUAL_COMPARATOR) })).isEmpty()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * The credential secrets with a JWT, e.g. of the cron users. Last: everything the users decrypt is stored again by then.
	 */
	private void replaceJwtSecrets(List<Long> departmentIds, Map<Long, DepartmentPasswordKey> passwordKeys) throws Exception {
		if (!CredentialSecretRefresh.isSecretStoreAvailable()) {
			jobOutput.println("no secrets directory, no credential secrets with a JWT");
			return;
		}
		ArrayList<String> unreadable = new ArrayList<String>();
		long accepted = 0l;
		long notAccepted = 0l;
		Iterator<Map.Entry<Long, List<String>>> it = CredentialSecretRefresh.getJwtSecrets(unreadable).entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<Long, List<String>> secrets = it.next();
			Long userId = secrets.getKey();
			boolean[] skipped = new boolean[1];
			try {
				inTransaction(() -> {
					User user = userDao.load(userId, LockMode.PESSIMISTIC_WRITE);
					if (user == null) {
						return null;
					}
					Long departmentId = user.getDepartment().getId();
					skipped[0] = !departmentIds.contains(departmentId);
					DepartmentPasswordKey key = passwordKeys.get(departmentId);
					if (key != null && passwordDao.findLastPassword(userId) != null) {
						credentialSecretRefresh.replaceOutdatedJwts(user, key, secrets.getValue());
					}
					return null;
				});
			} catch (Exception e) {
				jobOutput.println("user id " + userId + ": no new JWTs: " + JobOutput.getErrorText(e));
			}
			if (skipped[0]) {
				// only one department is upgraded, and it is not the one of the user
				continue;
			}
			Iterator<String> namesIt = secrets.getValue().iterator();
			while (namesIt.hasNext()) {
				String name = namesIt.next();
				String error = inTransaction(() -> credentialSecretRefresh.getJwtSecretError(name));
				if (error == null) {
					accepted++;
				} else {
					notAccepted++;
					jobOutput.println("secret " + name + " (user id " + userId + "): its JWT is NOT accepted (" + error + "), create it again with -"
							+ DBToolOptions.CREATE_JWT_SECRET_OPT);
				}
			}
		}
		Iterator<String> unreadableIt = unreadable.iterator();
		while (unreadableIt.hasNext()) {
			jobOutput.println("secret " + unreadableIt.next() + " could not be read, not checked for a JWT");
		}
		jobOutput.println("credential secrets with a JWT: " + accepted + " accepted, " + notAccepted + " not accepted");
	}

	private void printLegacyRows(List<Long> departmentIds) throws Exception {
		inTransaction(() -> {
			jobOutput.println("legacy rows left (crypto version below " + CryptoUtil.CRYPTO_VERSION + ", passwords below " + CryptoUtil.PASSWORD_CRYPTO_VERSION + ", private keys below "
					+ CryptoUtil.KEY_PAIR_CRYPTO_VERSION + "):");
			long total = 0l;
			Iterator<Long> it = departmentIds.iterator();
			while (it.hasNext()) {
				Department department = departmentDao.load(it.next());
				long privateKeys = 0l;
				long passwords = 0l;
				long passwordUnlocks = 0l;
				Iterator<User> usersIt = department.getUsers().iterator();
				while (usersIt.hasNext()) {
					User user = usersIt.next();
					if (user.getKeyPair() != null && CryptoUtil.isLegacy(user.getKeyPair())) {
						privateKeys++;
					}
					Iterator<Password> passwordsIt = user.getPasswords().iterator();
					while (passwordsIt.hasNext()) {
						Password password = passwordsIt.next();
						if (CryptoUtil.isLegacy(password) && !CryptoUtil.isCleared(password)) {
							passwords++;
						}
						Iterator<PasswordUnlock> unlocksIt = passwordUnlockDao.findByPassword(password.getId()).iterator();
						while (unlocksIt.hasNext()) {
							if (CryptoUtil.isLegacy(unlocksIt.next())) {
								passwordUnlocks++;
							}
						}
					}
				}
				long departmentRows = (CryptoUtil.isLegacy(department) ? 1l : 0l);
				total += departmentRows + privateKeys + passwords + passwordUnlocks;
				jobOutput.println("department " + department.getNameL10nKey() + ": department key " + departmentRows + ", private keys " + privateKeys + ", passwords "
						+ passwords + ", stored local passwords of OpenID users " + passwordUnlocks);
			}
			jobOutput.println("total legacy rows left: " + total
					+ " (the stored local passwords of OpenID users need the key of the browser or the provider: they are upgraded at the next login)");
			return null;
		});
	}

	public void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
		encryptedValueUpgrader.setJobOutput(jobOutput);
		signatureUpgrader.setJobOutput(jobOutput);
	}
}
