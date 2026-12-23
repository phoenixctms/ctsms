package org.phoenixctms.ctsms.executable;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Scanner;
import java.util.TimeZone;
import java.util.regex.Pattern;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.PermissionDao;
import org.phoenixctms.ctsms.domain.ProfilePermissionDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.domain.UserPermissionProfile;
import org.phoenixctms.ctsms.domain.UserPermissionProfileDao;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.phoenixctms.ctsms.enumeration.PermissionProfileGroup;
import org.phoenixctms.ctsms.security.Authenticator;
import org.phoenixctms.ctsms.security.CredentialSecretRefresh;
import org.phoenixctms.ctsms.security.PasswordPolicy;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DBToolOptions;
import org.phoenixctms.ctsms.util.ExecDefaultSettings;
import org.phoenixctms.ctsms.util.ExecSettingCodes;
import org.phoenixctms.ctsms.util.ExecSettings;
import org.phoenixctms.ctsms.util.ExecUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.PermissionProfileGrouping;
import org.phoenixctms.ctsms.util.SecretStore;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.DepartmentVO;
import org.phoenixctms.ctsms.vo.PasswordInVO;
import org.phoenixctms.ctsms.vo.PermissionProfileVO;
import org.phoenixctms.ctsms.vo.UserInVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

public class DepartmentManager {

	private static final Logger logger = LoggerFactory.getLogger(DepartmentManager.class);
	private static final String DEPARTMENT_NAME = "ID {0}: {1} - {2}";
	private static final String PROFILE_NAME = "{0}: {1} - {2}";
	private static final boolean DEFAULT_DEPARTMENT_VISIBLE = true;
	private static final boolean USER_ONE_TIME_LOGON = false;
	// the account creator's default secret name of a department password (bulk-processor: department_password_secret 'departments/%s'):
	private static final Pattern PROFILE_SEPARATOR_REGEXP = Pattern.compile(" *, *");

	private static String getDefaultLocale() {
		return CommonUtil.localeToString(Locale.getDefault());
	}

	@Autowired
	private DepartmentDao departmentDao;
	@Autowired
	private UserDao userDao;
	@Autowired
	private ToolsService toolsService;
	@Autowired
	private UserPermissionProfileDao userPermissionProfileDao;
	@Autowired
	private PermissionDao permissionDao;
	@Autowired
	private ProfilePermissionDao profilePermissionDao;
	@Autowired
	private PlatformTransactionManager transactionManager;
	private Authenticator authenticator;
	private JobOutput jobOutput;

	public DepartmentManager() {
	}

	private ArrayList<UserPermissionProfile> addUserPermissionProfiles(UserOutVO userVO, ArrayList<PermissionProfile> profiles) throws Exception {
		User user = userDao.load(userVO.getId());
		Timestamp now = new Timestamp(System.currentTimeMillis());
		ArrayList<UserPermissionProfile> result = new ArrayList<UserPermissionProfile>(profiles.size());
		Iterator<PermissionProfile> profilesIt = profiles.iterator();
		while (profilesIt.hasNext()) {
			PermissionProfile profile = profilesIt.next();
			UserPermissionProfile userPermissionProfile = UserPermissionProfile.Factory.newInstance();
			userPermissionProfile.setActive(true);
			userPermissionProfile.setProfile(profile);
			userPermissionProfile.setUser(user);
			CoreUtil.modifyVersion(userPermissionProfile, now, null);
			result.add(userPermissionProfileDao.create(userPermissionProfile));
			jobOutput.println("permission profile " + profile.toString() + " added");
		}
		return result;
	}

	/**
	 * Logs in outside of a service call. The check of the password reads the user, the department and the key pair of the
	 * password, and may store them again (see Authenticator.upgradeLegacy), so it needs a transaction.
	 *
	 * @return the l10n key of the department of the user
	 */
	public static String authenticate(PlatformTransactionManager transactionManager, Authenticator authenticator, AuthenticationVO auth) throws Exception {
		Exception[] failed = new Exception[1];
		String l10nKey = new TransactionTemplate(transactionManager).execute(status -> {
			try {
				authenticator.authenticate(auth, false);
				return CoreUtil.getUser().getDepartment().getNameL10nKey();
			} catch (Exception e) {
				// committed as in a service call: the wrong password is counted
				failed[0] = e;
				return null;
			}
		});
		if (failed[0] != null) {
			throw failed[0];
		}
		return l10nKey;
	}

	public void changeDepartmentPassword(AuthenticationVO auth, String plainNewDepartmentPassword, String secretName) throws Exception { // for password mutation job?
		checkDepartmentPasswordSecret(secretName);
		String l10nKey = authenticate(transactionManager, authenticator, auth);
		jobOutput.println("user: " + CoreUtil.getUser().getName());
		Department department = CoreUtil.getUser().getDepartment();
		jobOutput.println("department l10n key: " + l10nKey);
		toolsService.changeDepartmentPassword(department.getId(), plainNewDepartmentPassword, CoreUtil.getUserContext().getPlainDepartmentPassword());
		CoreUtil.getUserContext().reset();
		jobOutput.println("department password change successful");
		updateDepartmentPasswordSecret(l10nKey, secretName, plainNewDepartmentPassword);
	}

	/**
	 * After a department password change (committed): core has updated departments/<l10n key> already, if it exists (the
	 * secret the account creator of the bulk-processor reads the password from), which is checked here, so a failed update
	 * makes DBTool fail. A secret given with -dps is written here (created if missing). Installations without such a
	 * secret are left alone.
	 */
	private void updateDepartmentPasswordSecret(String l10nKey, String secretName, String plainNewDepartmentPassword) throws Exception {
		String name = CredentialSecretRefresh.DEPARTMENT_PASSWORD_SECRET_PREFIX + l10nKey;
		boolean exists;
		try {
			exists = SecretStore.exists(name);
		} catch (IOException | IllegalArgumentException e) {
			// CTSMS_SECRETS not set, or the l10n key is no valid secret name: no secret to keep in step
			exists = false;
		}
		String notUpdated = null;
		if (exists) {
			String value;
			try {
				value = SecretStore.getSecret(name);
			} catch (IOException e) {
				value = null;
			}
			if (!plainNewDepartmentPassword.equals(value)) {
				// reported after the -dps secret is written:
				notUpdated = "the department password was changed, but the secret " + name
						+ " was not updated (see the department journal or the log) - store the new password with: dbtool -" + DBToolOptions.SET_SECRET_OPT + " " + name;
			} else {
				jobOutput.println("secret " + name + " updated");
			}
		}
		if (!CommonUtil.isEmptyString(secretName)) {
			if (!(exists && name.equals(secretName))) {
				boolean created = !SecretStore.exists(secretName);
				try {
					SecretStore.setSecret(secretName, plainNewDepartmentPassword);
				} catch (Exception e) {
					throw new Exception((notUpdated != null ? notUpdated + "; " : "") + "the department password was changed, but the secret " + secretName + " could not be updated (" + e.getMessage()
							+ ") - store the new password with: dbtool -" + DBToolOptions.SET_SECRET_OPT + " " + secretName, e);
				}
				if (created) {
					jobOutput.println("secret " + secretName + " created in " + SecretStore.getDirectory()
							+ " - a job runs as the tomcat user (group ctsms), which reads and updates it: when DBTool runs as root, chown ctsms:ctsms the file and the directories it was created in");
				} else {
					jobOutput.println("secret " + secretName + " updated");
				}
			}
		} else if (!exists) {
			jobOutput.println("no secret " + name + ", no department password secret updated");
		}
		if (notUpdated != null) {
			throw new Exception(notUpdated);
		}
	}

	/**
	 * A secret given with -dps is written after the department password change: its name and the secret store are
	 * checked before, so a change never fails afterwards for them (nothing is changed then).
	 */
	public void checkDepartmentPasswordSecret(String secretName) throws Exception {
		if (!CommonUtil.isEmptyString(secretName)) {
			SecretStore.checkName(secretName);
			if (!java.nio.file.Files.isDirectory(SecretStore.getDirectory())) {
				throw new IOException("secrets directory " + SecretStore.getDirectory() + " does not exist");
			}
		}
	}

	/**
	 * Authenticates the user and stores a non-expiring JWT of it in the secret store, so cron lines
	 * and the job dispatcher can authenticate with -as <secret name> instead of a plain password.
	 * The JWT stops working when the user's password changes, the user is locked or the JWT is revoked.
	 */
	public void createJwtSecret(AuthenticationVO auth, String secretName) throws Exception {
		SecretStore.checkName(secretName);
		jobOutput.println("user: " + auth.getUsername());
		// validity null: the JWT does not expire
		SecretStore.setSecret(secretName, CoreUtil.CREDENTIAL_SECRET_JWT_KEY + "=" + toolsService.issueJwt(auth, null, secretName) + "\n");
		jobOutput.println("JWT stored as secret " + secretName);
	}

	public void changeDepartmentPassword(String l10nKey, String plainNewDepartmentPassword, String plainOldDepartmentPassword, String secretName) throws Exception {
		checkDepartmentPasswordSecret(secretName);
		jobOutput.println("department l10n key: " + l10nKey);
		toolsService.changeDepartmentPassword(ExecUtil.departmentL10nKeyToId(l10nKey, departmentDao, jobOutput), plainNewDepartmentPassword, plainOldDepartmentPassword);
		jobOutput.println("department password change successful");
		updateDepartmentPasswordSecret(l10nKey, secretName, plainNewDepartmentPassword);
	}

	private ArrayList<PermissionProfile> checkProfileList(String profileList) throws Exception {
		ArrayList<PermissionProfile> result = new ArrayList<PermissionProfile>();
		if (!CommonUtil.isEmptyString(profileList)) {
			String[] profiles = PROFILE_SEPARATOR_REGEXP.split(profileList, -1);
			HashSet<PermissionProfileGroup> groups = new HashSet<PermissionProfileGroup>();
			for (int i = 0; i < profiles.length; i++) {
				PermissionProfile profile = PermissionProfile.fromString(profiles[i]);
				PermissionProfileGroup group = PermissionProfileGrouping.getGroupFromPermissionProfile(profile);
				if (groups.add(group)) {
					result.add(profile);
				} else {
					throw new IllegalArgumentException("exactly one profile of group " + L10nUtil.getPermissionProfileGroupName(Locales.USER, group.name())
							+ " required - remove profile " + profile.toString() + " from list");
				}
			}
			PermissionProfileGroup[] profileGroups = PermissionProfileGroup.values();
			for (int i = 0; i < profileGroups.length; i++) {
				if (!groups.contains(profileGroups[i])) {
					throw new IllegalArgumentException("exactly one profile of group " + L10nUtil.getPermissionProfileGroupName(Locales.USER, profileGroups[i].name())
							+ " required");
				}
			}
		}
		return result;
	}

	private Department createDepartment(String nameL10nKey, boolean visible, String plainDepartmentPassword) throws Exception {
		Department department = ServiceUtil.createDepartment(nameL10nKey, visible, plainDepartmentPassword, new Timestamp(System.currentTimeMillis()), null,
				departmentDao);
		return department;
	}

	public void createDepartment(String nameL10nKey, String plainDepartmentPassword) throws Exception {
		jobOutput.println("l10n key: " + nameL10nKey);
		createDepartment(nameL10nKey, true, plainDepartmentPassword);
		jobOutput.println("department created");
	}

	public void createUser(String departmentL10nKey, String plainDepartmentPassword, String username, String password, String locale, String profileList) throws Exception {
		jobOutput.println("department l10n key: " + departmentL10nKey);
		jobOutput.println("username: " + username);
		if (CommonUtil.isEmptyString(locale)) {
			locale = getDefaultLocale();
		}
		jobOutput.println("langauge: " + locale);
		jobOutput.println("permission profiles: " + profileList);
		UserInVO newUser = getNewUser(ExecUtil.departmentL10nKeyToId(departmentL10nKey, departmentDao, jobOutput), username, locale);
		PasswordInVO newPassword = getNewPassword(password);
		ArrayList<PermissionProfile> profiles = checkProfileList(profileList);
		// one transaction, so an interrupted run leaves no user without (all) its permission profiles:
		TransactionStatus transaction = transactionManager.getTransaction(new DefaultTransactionDefinition());
		try {
			UserOutVO user = toolsService.addUser(newUser, newPassword, plainDepartmentPassword);
			jobOutput.println("user created");
			addUserPermissionProfiles(user, profiles);
		} catch (Throwable t) {
			transactionManager.rollback(transaction);
			throw t;
		}
		transactionManager.commit(transaction);
	}

	private PasswordInVO getNewPassword(String password) throws Exception {
		PasswordInVO newPassword = new PasswordInVO();
		ServiceUtil.applyLogonLimitations(newPassword);
		if (USER_ONE_TIME_LOGON) {
			ServiceUtil.applyOneTimeLogonLimitation(newPassword);
		}
		newPassword.setPassword(password);
		return newPassword;
	}

	private UserInVO getNewUser(Long departmentId, String name, String locale) throws Exception {
		UserInVO newUser = new UserInVO();
		newUser.setLocale(locale);
		newUser.setTimeZone(CommonUtil.timeZoneToString(TimeZone.getDefault()));
		newUser.setDateFormat(null);
		newUser.setDecimalSeparator(null);
		newUser.setLocked(false);
		newUser.setLockedUntrusted(false);
		newUser.setShowTooltips(true);
		newUser.setDecrypt(true);
		newUser.setDecryptUntrusted(false);
		newUser.setEnableInventoryModule(true);
		newUser.setVisibleInventoryTabList(
				ExecSettings.getString(ExecSettingCodes.USER_VISIBLE_INVENTORY_TAB_LIST_PRESET, ExecDefaultSettings.USER_VISIBLE_INVENTORY_TAB_LIST_PRESET));
		newUser.setEnableStaffModule(true);
		newUser.setVisibleStaffTabList(ExecSettings.getString(ExecSettingCodes.USER_VISIBLE_STAFF_TAB_LIST_PRESET, ExecDefaultSettings.USER_VISIBLE_STAFF_TAB_LIST_PRESET));
		newUser.setEnableCourseModule(true);
		newUser.setVisibleCourseTabList(ExecSettings.getString(ExecSettingCodes.USER_VISIBLE_COURSE_TAB_LIST_PRESET, ExecDefaultSettings.USER_VISIBLE_COURSE_TAB_LIST_PRESET));
		newUser.setEnableTrialModule(true);
		newUser.setVisibleTrialTabList(ExecSettings.getString(ExecSettingCodes.USER_VISIBLE_TRIAL_TAB_LIST_PRESET, ExecDefaultSettings.USER_VISIBLE_TRIAL_TAB_LIST_PRESET));
		newUser.setEnableInputFieldModule(true);
		newUser.setVisibleInputFieldTabList(
				ExecSettings.getString(ExecSettingCodes.USER_VISIBLE_INPUT_FIELD_TAB_LIST_PRESET, ExecDefaultSettings.USER_VISIBLE_INPUT_FIELD_TAB_LIST_PRESET));
		newUser.setEnableProbandModule(true);
		newUser.setVisibleProbandTabList(ExecSettings.getString(ExecSettingCodes.USER_VISIBLE_PROBAND_TAB_LIST_PRESET, ExecDefaultSettings.USER_VISIBLE_PROBAND_TAB_LIST_PRESET));
		newUser.setEnableMassMailModule(true);
		newUser.setVisibleMassMailTabList(
				ExecSettings.getString(ExecSettingCodes.USER_VISIBLE_MASS_MAIL_TAB_LIST_PRESET, ExecDefaultSettings.USER_VISIBLE_MASS_MAIL_TAB_LIST_PRESET));
		newUser.setEnableUserModule(true);
		newUser.setVisibleUserTabList(ExecSettings.getString(ExecSettingCodes.USER_VISIBLE_USER_TAB_LIST_PRESET, ExecDefaultSettings.USER_VISIBLE_USER_TAB_LIST_PRESET));
		newUser.setEnableDepartmentModule(false);
		newUser.setVisibleDepartmentTabList(
				ExecSettings.getString(ExecSettingCodes.USER_VISIBLE_DEPARTMENT_TAB_LIST_PRESET, ExecDefaultSettings.USER_VISIBLE_DEPARTMENT_TAB_LIST_PRESET));
		newUser.setAuthMethod(AuthenticationType.LOCAL);
		newUser.setDepartmentId(departmentId);
		newUser.setName(name);
		return newUser;
	}

	public void interactiveChangeDepartmentPassword(String secretName) throws Exception {
		checkDepartmentPasswordSecret(secretName);
		String l10nKey = null;
		String plainNewDepartmentPassword = null;
		Scanner in = ExecUtil.getScanner();
		try {
			printDepartments();
			System.out.print("enter department id for department password change:");
			long departmentId = in.nextLong();
			in.nextLine();
			String plainOldDepartmentPassword = ExecUtil.readPassword(in, "enter current department password:");
			printDepartmentPasswordPolicy();
			String plainPassword = readConfirmedPassword(in, "enter new department password:", "confirm new department password:");
			if (ExecUtil.confirmationPrompt(in, "ready.")) {
				toolsService.changeDepartmentPassword(departmentId, plainPassword, plainOldDepartmentPassword);
				System.out.println("department password change successful");
				l10nKey = departmentDao.load(departmentId).getNameL10nKey();
				plainNewDepartmentPassword = plainPassword;
			}
		} catch (Exception e) {
			logger.error("department password change failed", e);
		} finally {
			in.close();
		}
		if (l10nKey != null) {
			// outside the catch above: a failed secret update after the change makes dbtool fail (exit value 1)
			updateDepartmentPasswordSecret(l10nKey, secretName, plainNewDepartmentPassword);
		}
	}

	public void interactiveCreateDepartment() {
		Scanner in = ExecUtil.getScanner();
		try {
			printDepartments();
			System.out.print("enter new department name l10n key:");
			String nameL10nKey = in.nextLine();
			printDepartmentPasswordPolicy();
			String plainDepartmentPassword = readConfirmedPassword(in, "enter department password:", "confirm department password:");
			PasswordPolicy.DEPARTMENT.checkStrength(plainDepartmentPassword);
			createDepartment(nameL10nKey, DEFAULT_DEPARTMENT_VISIBLE, plainDepartmentPassword);
			System.out.println("department created");
		} catch (Exception e) {
			logger.error("creating the department failed", e);
		} finally {
			in.close();
		}
	}

	public void interactiveCreateUser() {
		Scanner in = ExecUtil.getScanner();
		try {
			printDepartments();
			System.out.print("enter department id for new user:");
			Long departmentId = in.nextLong();
			in.nextLine();
			String plainDepartmentPassword = ExecUtil.readPassword(in, "enter department password:");
			System.out.print("enter new username:");
			String username = in.nextLine();
			System.out.print("enter user language [" + getDefaultLocale() + "]:");
			UserInVO newUser = getNewUser(departmentId, username, in.nextLine());
			printPasswordPolicy();
			PasswordInVO newPassword = getNewPassword(ExecUtil.readPassword(in, "enter desired user password:"));
			printPermissionProfiles();
			System.out.print("enter separated list of permission profiles:");
			ArrayList<PermissionProfile> profiles = checkProfileList(in.nextLine());
			UserOutVO user = toolsService.addUser(newUser, newPassword, plainDepartmentPassword);
			System.out.println("user created");
			addUserPermissionProfiles(user, profiles);
		} catch (Exception e) {
			logger.error("creating the user failed", e);
		} finally {
			in.close();
		}
	}

	private void printDepartmentPasswordPolicy() throws NoSuchAlgorithmException {
		System.out.println("department password policy requirements:");
		System.out.println(PasswordPolicy.DEPARTMENT.getRequirements());
		System.out.println("a random passphrase that meets department password policy requirements:");
		System.out.println(PasswordPolicy.DEPARTMENT.getDummyPassword());
	}

	private void printDepartments() {
		System.out.println("departments:");
		Iterator<Department> it = departmentDao.loadAllSorted(0, 0).iterator();
		while (it.hasNext()) {
			DepartmentVO department = departmentDao.toDepartmentVO(it.next());
			System.out.println(MessageFormat.format(DEPARTMENT_NAME, Long.toString(department.getId()), department.getNameL10nKey(), department.getName()));
		}
	}

	private void printPasswordPolicy() throws NoSuchAlgorithmException {
		System.out.println("password policy requirements:");
		System.out.println(PasswordPolicy.USER.getRequirements());
		System.out.println("a random password that meets password policy requirements:");
		System.out.println(PasswordPolicy.USER.getDummyPassword());
	}

	private void printPermissionProfiles() throws Exception {
		System.out.println("permission profiles:");
		Iterator<PermissionProfileVO> profileIt = ServiceUtil.getPermissionProfiles(null, Locales.USER).iterator();
		while (profileIt.hasNext()) {
			PermissionProfileVO profileVO = profileIt.next();
			System.out
					.println(MessageFormat.format(PROFILE_NAME, profileVO.getProfile().toString(), profileVO.getProfileGroup().getProfileGroupName(), profileVO.getProfileName()));
		}
	}

	private String readConfirmedPassword(Scanner in, String prompt, String confirmationPrompt) throws IOException {
		String plainNewDepartmentPassword = ExecUtil.readPassword(in, prompt);
		String passwordConfirmation = ExecUtil.readPassword(in, confirmationPrompt);
		if (!plainNewDepartmentPassword.equals(passwordConfirmation)) {
			throw new IllegalArgumentException("password and confirmation differ");
		}
		return plainNewDepartmentPassword;
	}

	public void setAuthenticator(Authenticator authenticator) {
		this.authenticator = authenticator;
	}

	public void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
