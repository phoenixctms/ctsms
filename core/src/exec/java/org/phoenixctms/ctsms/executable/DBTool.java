package org.phoenixctms.ctsms.executable;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.GnuParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.ParseException;
import org.apache.commons.lang3.StringUtils;
import org.phoenixctms.ctsms.security.AuthTokenManager;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.ProbandListStatusLogLevel;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.fileprocessors.xls.XlsArchive;
import org.phoenixctms.ctsms.executable.DemoDataProvider.SearchCriteria;
import org.phoenixctms.ctsms.executable.claml.ClamlImporter;
import org.phoenixctms.ctsms.executable.csv.CsvExporter;
import org.phoenixctms.ctsms.executable.csv.CsvImporter;
import org.phoenixctms.ctsms.executable.migration.CryptoVersionUpgrader;
import org.phoenixctms.ctsms.executable.migration.EncryptedStringHashReindexLauncher;
import org.phoenixctms.ctsms.executable.migration.FileDecryptInitializer;
import org.phoenixctms.ctsms.executable.migration.JournalSystemMessageCodeInitializer;
import org.phoenixctms.ctsms.executable.migration.OrganisationNameNormalizedInitializer;
import org.phoenixctms.ctsms.executable.migration.PersonNameNormalizedInitializer;
import org.phoenixctms.ctsms.executable.migration.ProbandAddressProvinceInitializer;
import org.phoenixctms.ctsms.executable.migration.ProbandCommentInitializer;
import org.phoenixctms.ctsms.executable.migration.ProbandImageInitializer;
import org.phoenixctms.ctsms.executable.migration.ProbandListStatusEntryReasonDecryptInitializer;
import org.phoenixctms.ctsms.executable.migration.ProbandNameNormalizedInitializer;
import org.phoenixctms.ctsms.executable.xls.XlsExporter;
import org.phoenixctms.ctsms.executable.xls.XlsImporter;
import org.phoenixctms.ctsms.pdf.PDFFonts;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.Compile;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DBToolOptions;
import org.phoenixctms.ctsms.util.ExecDefaultSettings;
import org.phoenixctms.ctsms.util.ExecSettingCodes;
import org.phoenixctms.ctsms.util.ExecSettings;
import org.phoenixctms.ctsms.util.ExecUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.util.Logging;
import org.phoenixctms.ctsms.util.SecretStore;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class DBTool {

	static {
		// first, before anything logs (ctsms-logging.properties):
		Logging.init();
	}

	private static AuthenticationVO getAuthenticationOptionValue(CommandLine line) throws Exception {
		if (line.hasOption(DBToolOptions.AUTH_SECRET_OPT)) {
			return ExecUtil.getAuthenticationFromSecret(line.getOptionValue(DBToolOptions.AUTH_SECRET_OPT));
		}
		if (line.hasOption(DBToolOptions.AUTH_OPT)) {
			AuthenticationVO result = new AuthenticationVO();
			result.setHost("localhost");
			result.setRealm(CommonUtil.EXEC_REALM);
			result.setJwt(line.getOptionValue(DBToolOptions.AUTH_OPT));
			return result;
		}
		if (!line.hasOption(DBToolOptions.USERNAME_OPT) && !CommonUtil.isEmptyString(getEnvironmentJwt())) {
			// a job started by ctsms gets the JWT of the user who runs it in the environment, not on the command line:
			AuthenticationVO result = new AuthenticationVO();
			result.setHost("localhost");
			result.setRealm(CommonUtil.EXEC_REALM);
			result.setJwt(getEnvironmentJwt());
			return result;
		}
		if (!line.hasOption(DBToolOptions.USERNAME_OPT)) {
			throw new IllegalArgumentException("username required");
		}
		if (!line.hasOption(DBToolOptions.PASSWORD_OPT)) {
			throw new IllegalArgumentException("password required");
		}
		return new AuthenticationVO(line.getOptionValue(DBToolOptions.USERNAME_OPT), line.getOptionValue(DBToolOptions.PASSWORD_OPT), null, null, "localhost",
				CommonUtil.EXEC_REALM, null, false, null, null, null, false, null, null, null);
	}

	private static String getEnvironmentJwt() {
		try {
			return System.getenv(CoreUtil.JOB_JWT_ENVIRONMENT_VARIABLE);
		} catch (SecurityException e) {
			return null;
		}
	}

	private static String getUsernameOptionValue(CommandLine line) {
		if (line.hasOption(DBToolOptions.AUTH_SECRETS_OPT)) {
			return "secrets_" + line.getOptionValue(DBToolOptions.AUTH_SECRETS_OPT).replace('/', '_');
		}
		if (line.hasOption(DBToolOptions.AUTH_SECRET_OPT)) {
			return "secret_" + line.getOptionValue(DBToolOptions.AUTH_SECRET_OPT);
		}
		// a JWT login locks like a login of the user it names (the cron user of a department), so the jobs of two departments
		// do not share a lock, while two runs of a task for the same department still exclude each other:
		if (line.hasOption(DBToolOptions.AUTH_OPT)) {
			String jwtUsername = AuthTokenManager.getUsername(line.getOptionValue(DBToolOptions.AUTH_OPT));
			return jwtUsername != null ? jwtUsername : "jwt";
		}
		if (!line.hasOption(DBToolOptions.USERNAME_OPT) && !CommonUtil.isEmptyString(getEnvironmentJwt())) {
			String jwtUsername = AuthTokenManager.getUsername(getEnvironmentJwt());
			return jwtUsername != null ? jwtUsername : "jwt";
		}
		if (line.hasOption(DBToolOptions.USERNAME_OPT)) {
			return line.getOptionValue(DBToolOptions.USERNAME_OPT);
		}
		return null;
	}

	/**
	 * Secret store tasks run without the application context (and without a database connection).
	 *
	 * @return true if the task was a secret store task
	 */
	private static boolean processSecretTask(CommandLine line) {
		try {
			if (line.hasOption(DBToolOptions.SET_SECRET_OPT)) {
				String name = line.getOptionValue(DBToolOptions.SET_SECRET_OPT);
				SecretStore.checkName(name);
				String value = ExecUtil.readSecretInput("value of secret " + name + ": ", true);
				if (value.isEmpty()) {
					// e.g. a pipe whose input was taken by another command (sudo -S)
					throw new IllegalArgumentException("empty value, secret " + name + " not stored");
				}
				SecretStore.setSecret(name, value);
				System.out.println("secret " + name + " stored in " + SecretStore.getDirectory() + ", refer to it with " + SecretStore.SECRET_REFERENCE_PREFIX + name);
				return true;
			} else if (line.hasOption(DBToolOptions.DELETE_SECRET_OPT)) {
				String name = line.getOptionValue(DBToolOptions.DELETE_SECRET_OPT);
				System.out.println(SecretStore.delete(name) ? "secret " + name + " deleted" : "secret " + name + " not found");
				return true;
			} else if (line.hasOption(DBToolOptions.LIST_SECRETS_OPT)) {
				List<String> names = SecretStore.list(null);
				Iterator<String> it = names.iterator();
				while (it.hasNext()) {
					System.out.println(it.next());
				}
				System.out.println(names.size() + " secrets in " + SecretStore.getDirectory());
				return true;
			}
		} catch (Exception e) {
			System.out.println(e.getMessage());
			System.exit(1);
		}
		return false;
	}

	private static Option getTaskAndLockProcess(String opt, CommandLine line) {
		return DBToolOptions.getTaskAndLockProcess(opt, getUsernameOptionValue(line));
	}

	private static String getDepartmentL10nKeyOptionValue(CommandLine line, boolean required) throws Exception {
		if (required && !line.hasOption(DBToolOptions.DEPARTMENT_L10N_KEY_OPT)) {
			throw new IllegalArgumentException("department l10n name required");
		}
		String departmentL1nKey = line.getOptionValue(DBToolOptions.DEPARTMENT_L10N_KEY_OPT);
		if (!CommonUtil.isEmptyString(departmentL1nKey)) {
			return departmentL1nKey;
		} else if (required) {
			throw new IllegalArgumentException("empty department l10n name");
		} else {
			return null;
		}
	}

	private static String getDepartmentPassword(CommandLine line) throws Exception {
		if (!line.hasOption(DBToolOptions.DEPARTMENT_PASSWORD_OPT)) {
			throw new IllegalArgumentException("department password required");
		}
		return line.getOptionValue(DBToolOptions.DEPARTMENT_PASSWORD_OPT);
	}

	private static Long getIdOptionValue(CommandLine line, boolean required) throws Exception {
		if (required && !line.hasOption(DBToolOptions.ID_OPT)) {
			throw new IllegalArgumentException("entity id required");
		}
		try {
			return Long.parseLong(line.getOptionValue(DBToolOptions.ID_OPT));
		} catch (NumberFormatException e) {
			// a given id that is no number is an error, also where the id is optional: no id means e.g. all trials
			if (required || !CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.ID_OPT))) {
				throw new IllegalArgumentException("entity id: number required");
			} else {
				return null;
			}
		}
	}

	private static List<Long> getIdsOptionValue(CommandLine line, boolean required) throws Exception {
		if (required && !line.hasOption(DBToolOptions.ID_OPT)) {
			throw new IllegalArgumentException("entity id required");
		}
		ArrayList<Long> result;
		String opt = line.getOptionValue(DBToolOptions.ID_OPT);
		if (opt != null && opt.length() > 0) {
			String[] list = opt.split("[,;]");
			result = new ArrayList<Long>(list.length);
			for (int i = 0; i < list.length; i++) {
				if (list[i].trim().length() > 0) {
					try {
						result.add(Long.parseLong(list[i].trim()));
					} catch (NumberFormatException e) {
						if (required) {
							throw new IllegalArgumentException("entity id: number required");
						}
					}
				}
			}
		} else {
			if (required) {
				throw new IllegalArgumentException("entity id (or list of ids) required");
			} else {
				result = new ArrayList<Long>();
			}
		}
		return result;
	}

	private static Long getJobIdOptionValue(CommandLine line, boolean required) throws Exception {
		if (required && !line.hasOption(DBToolOptions.JOB_ID_OPT)) {
			throw new IllegalArgumentException("job id required");
		}
		try {
			return Long.parseLong(line.getOptionValue(DBToolOptions.JOB_ID_OPT));
		} catch (NumberFormatException e) {
			if (required) {
				throw new IllegalArgumentException("job id: number required");
			} else {
				return null;
			}
		}
	}

	private static Integer getLimitOptionValue(CommandLine line, boolean required) throws Exception {
		if (required && !line.hasOption(DBToolOptions.LIMIT_OPT)) {
			throw new IllegalArgumentException("limit required");
		}
		try {
			return Integer.parseInt(line.getOptionValue(DBToolOptions.LIMIT_OPT));
		} catch (NumberFormatException e) {
			if (required) {
				throw new IllegalArgumentException("limit: number required");
			} else {
				return null;
			}
		}
	}

	private static String getNewDepartmentPassword(CommandLine line) throws Exception {
		if (!line.hasOption(DBToolOptions.NEW_DEPARTMENT_PASSWORD_OPT)) {
			// prompted twice on a terminal, else the whole stdin:
			return ExecUtil.readSecretInput("new department password: ", true);
		}
		return line.getOptionValue(DBToolOptions.NEW_DEPARTMENT_PASSWORD_OPT);
	}

	private static ProbandListStatusLogLevel getProbandListStatusLogLevelOptionValue(CommandLine line, boolean required) throws Exception {
		if (required && !line.hasOption(DBToolOptions.PROBAND_LIST_STATUS_LOG_LEVEL_OPT)) {
			throw new IllegalArgumentException("proband list status log level required");
		}
		String option = line.getOptionValue(DBToolOptions.PROBAND_LIST_STATUS_LOG_LEVEL_OPT);
		if (!CommonUtil.isEmptyString(option)) {
			try {
				return ProbandListStatusLogLevel.fromString(option);
			} catch (IllegalArgumentException e) {
				throw new IllegalArgumentException("proband list status log level: level name required, one of " + StringUtils.join(ProbandListStatusLogLevel.names(), ", "));
			}
		} else if (required) {
			throw new IllegalArgumentException("empty proband list status log level");
		} else {
			return null;
		}
	}

	private static Object[] getVariablePeriodOptionValue(CommandLine line, boolean required) throws Exception {
		if (required && !line.hasOption(DBToolOptions.VARIABLE_PERIOD_OPT)) {
			throw new IllegalArgumentException("period required");
		}
		String option = line.getOptionValue(DBToolOptions.VARIABLE_PERIOD_OPT);
		if (!CommonUtil.isEmptyString(option)) {
			VariablePeriod period;
			try {
				period = VariablePeriod.fromString(option);
			} catch (IllegalArgumentException e) {
				throw new IllegalArgumentException("period: period name required, one of " + StringUtils.join(VariablePeriod.names(), ", "));
			}
			Long explicitDays = null;
			if (VariablePeriod.EXPLICIT.equals(period)) {
				if (!line.hasOption(DBToolOptions.VARIABLE_PERIOD_EXPLICIT_DAYS_OPT)) {
					throw new IllegalArgumentException("explicit days required");
				}
				option = line.getOptionValue(DBToolOptions.VARIABLE_PERIOD_EXPLICIT_DAYS_OPT);
				try {
					explicitDays = Long.parseLong(option);
				} catch (NumberFormatException e) {
					throw new IllegalArgumentException("explicit days: number required");
				}
			}
			return new Object[] { period, explicitDays };
		} else if (required) {
			throw new IllegalArgumentException("empty period");
		} else {
			return new Object[] { null, null };
		}
	}

	public static void main(String[] args) {
		CommandLineParser parser = new GnuParser();
		DBTool dbTool = null;
		CommandLine line = null;
		Option job = null;
		boolean sendEmail = false;
		try {
			line = parser.parse(DBToolOptions.options, args);
			if (processSecretTask(line)) {
				// no application context: the database password itself may be a secret that is just being set
				System.exit(0);
			}
			dbTool = new DBTool(); // hibernate starts a long time...
			try {
				setPropertiesFile(line);
				if (line.hasOption(DBToolOptions.INIT_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INIT_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - master data records will be (re-)created!")) {
						dbTool.getProductionDataProvider().initializeDB();
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_CRITERION_PROPERTIES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_CRITERION_PROPERTIES_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadCriterionProperties(line.getOptionValue(DBToolOptions.IMPORT_CRITERION_PROPERTIES_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), true) > 0l;
				} else if (line.hasOption(DBToolOptions.SCAN_MISSING_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.SCAN_MISSING_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getExternalFileChecker().scanMissingExternalFiles(false) > 0l;
				} else if (line.hasOption(DBToolOptions.SCAN_ORPHANED_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.SCAN_ORPHANED_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getExternalFileChecker().scanOrphanedExternalFiles(false) > 0l;
				} else if (line.hasOption(DBToolOptions.DELETE_MISSING_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_MISSING_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - file records will be deleted!")) {
						sendEmail = dbTool.getExternalFileChecker().scanMissingExternalFiles(true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_ORPHANED_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_ORPHANED_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "file system will be modified - files will be deleted!")) {
						sendEmail = dbTool.getExternalFileChecker().scanOrphanedExternalFiles(true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_BANK_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_BANK_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadBankIdentifications(line.getOptionValue(DBToolOptions.IMPORT_BANK_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), true) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_COUNTRY_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_COUNTRY_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter()
							.loadCountries(line.getOptionValue(DBToolOptions.IMPORT_COUNTRY_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT), true) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_TITLE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_TITLE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadTitles(line.getOptionValue(DBToolOptions.IMPORT_TITLE_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT), true) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_STREET_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_STREET_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadStreets(line.getOptionValue(DBToolOptions.IMPORT_STREET_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
							true) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_ZIP_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_ZIP_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadZips(line.getOptionValue(DBToolOptions.IMPORT_ZIP_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT), true) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_INVENTORY_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_INVENTORY_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_INVENTORY_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), FileModule.INVENTORY_DOCUMENT, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_STAFF_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_STAFF_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_STAFF_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
							FileModule.STAFF_DOCUMENT, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_COURSE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_COURSE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_COURSE_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
							FileModule.COURSE_DOCUMENT, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_TRIAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_TRIAL_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_TRIAL_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
							FileModule.TRIAL_DOCUMENT, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_PROBAND_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_PROBAND_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_PROBAND_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
							FileModule.PROBAND_DOCUMENT, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_INPUT_FIELD_IMAGE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_INPUT_FIELD_IMAGE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_INPUT_FIELD_IMAGE_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), FileModule.INPUT_FIELD_IMAGE, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_INPUT_FIELD_VALUE_FILE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_INPUT_FIELD_VALUE_FILE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_INPUT_FIELD_VALUE_FILE_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), FileModule.INPUT_FIELD_VALUE_FILE, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_STAFF_IMAGE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_STAFF_IMAGE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_STAFF_IMAGE_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), FileModule.STAFF_IMAGE, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_PROBAND_IMAGE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_PROBAND_IMAGE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_PROBAND_IMAGE_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), FileModule.PROBAND_IMAGE, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_JOB_FILE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_JOB_FILE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_JOB_FILE_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), FileModule.JOB_FILE, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_COURSE_CERTIFICATE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_COURSE_CERTIFICATE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_COURSE_CERTIFICATE_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), FileModule.COURSE_CERTIFICATE, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_MASS_MAIL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_MASS_MAIL_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_MASS_MAIL_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT),
							FileModule.MASS_MAIL_DOCUMENT, false) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MIME_DEPARTMENT_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MIME_DEPARTMENT_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadMimeTypes(line.getOptionValue(DBToolOptions.IMPORT_MIME_DEPARTMENT_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT),
							FileModule.DEPARTMENT_DOCUMENT, false) > 0l;
				} else if (line.hasOption(DBToolOptions.CHANGE_DEPARTMENT_PASSWORD_INTERACTIVE_OPT)) {
					dbTool.getJobOutput().printPrelude(getTaskAndLockProcess(DBToolOptions.CHANGE_DEPARTMENT_PASSWORD_INTERACTIVE_OPT, line));
					dbTool.getDepartmentManager().interactiveChangeDepartmentPassword(line.getOptionValue(DBToolOptions.DEPARTMENT_PASSWORD_SECRET_OPT));
				} else if (line.hasOption(DBToolOptions.CREATE_DEPARTMENT_INTERACTIVE_OPT)) {
					dbTool.getJobOutput().printPrelude(getTaskAndLockProcess(DBToolOptions.CREATE_DEPARTMENT_INTERACTIVE_OPT, line));
					dbTool.getDepartmentManager().interactiveCreateDepartment();
				} else if (line.hasOption(DBToolOptions.CREATE_USER_INTERACTIVE_OPT)) {
					dbTool.getJobOutput().printPrelude(getTaskAndLockProcess(DBToolOptions.CREATE_USER_INTERACTIVE_OPT, line));
					dbTool.getDepartmentManager().interactiveCreateUser();
				} else if (line.hasOption(DBToolOptions.CHANGE_DEPARTMENT_PASSWORD_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.CHANGE_DEPARTMENT_PASSWORD_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					String departmentL10nKey = getDepartmentL10nKeyOptionValue(line, true);
					// before the passwords are prompted:
					dbTool.getDepartmentManager().checkDepartmentPasswordSecret(line.getOptionValue(DBToolOptions.DEPARTMENT_PASSWORD_SECRET_OPT));
					if (!line.hasOption(DBToolOptions.OLD_DEPARTMENT_PASSWORD_OPT) && !line.hasOption(DBToolOptions.NEW_DEPARTMENT_PASSWORD_OPT) && !ExecUtil.isTerminal()) {
						// without a terminal the whole stdin is one value:
						throw new IllegalArgumentException("old and new department password required: without a terminal, give -" + DBToolOptions.OLD_DEPARTMENT_PASSWORD_OPT
								+ " or -" + DBToolOptions.NEW_DEPARTMENT_PASSWORD_OPT);
					}
					String oldDepartmentPassword = line.hasOption(DBToolOptions.OLD_DEPARTMENT_PASSWORD_OPT) ? line.getOptionValue(DBToolOptions.OLD_DEPARTMENT_PASSWORD_OPT)
							: ExecUtil.readSecretInput("current password of department " + departmentL10nKey + ": ", false);
					dbTool.getDepartmentManager().changeDepartmentPassword(departmentL10nKey, getNewDepartmentPassword(line), oldDepartmentPassword,
							line.getOptionValue(DBToolOptions.DEPARTMENT_PASSWORD_SECRET_OPT));
				} else if (line.hasOption(DBToolOptions.CHANGE_DEPARTMENT_PASSWORD_USER_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.CHANGE_DEPARTMENT_PASSWORD_USER_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					dbTool.getDepartmentManager().checkDepartmentPasswordSecret(line.getOptionValue(DBToolOptions.DEPARTMENT_PASSWORD_SECRET_OPT));
					dbTool.getDepartmentManager().changeDepartmentPassword(getAuthenticationOptionValue(line), getNewDepartmentPassword(line),
							line.getOptionValue(DBToolOptions.DEPARTMENT_PASSWORD_SECRET_OPT));
				} else if (line.hasOption(DBToolOptions.CREATE_DEPARTMENT_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.CREATE_DEPARTMENT_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					dbTool.getDepartmentManager().createDepartment(getDepartmentL10nKeyOptionValue(line, true), getDepartmentPassword(line));
				} else if (line.hasOption(DBToolOptions.CREATE_USER_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.CREATE_USER_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (!line.hasOption(DBToolOptions.USERNAME_OPT)) {
						throw new IllegalArgumentException("new username required");
					}
					if (!line.hasOption(DBToolOptions.PASSWORD_OPT)) {
						throw new IllegalArgumentException("password for new user required");
					}
					dbTool.getDepartmentManager().createUser(getDepartmentL10nKeyOptionValue(line, true), getDepartmentPassword(line),
							line.getOptionValue(DBToolOptions.USERNAME_OPT), line.getOptionValue(DBToolOptions.PASSWORD_OPT),
							line.getOptionValue(DBToolOptions.USER_LANG_OPT), line.getOptionValue(DBToolOptions.PERMISSION_PROFILES_OPT));
				} else if (line.hasOption(DBToolOptions.UPDATE_PROBAND_DEPARTMENT_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.UPDATE_PROBAND_DEPARTMENT_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					dbTool.getServiceMethods().updateProbandDepartment(
							getAuthenticationOptionValue(line),
							getIdOptionValue(line, true), getDepartmentL10nKeyOptionValue(line, true),
							line.getOptionValue(DBToolOptions.NEW_DEPARTMENT_PASSWORD_OPT),
							line.getOptionValue(DBToolOptions.OLD_DEPARTMENT_PASSWORD_OPT));
				} else if (line.hasOption(DBToolOptions.LOAD_DEMO_DATA_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.LOAD_DEMO_DATA_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - created test data records will remain!")) {
						dbTool.getDemoDataProvider().createDepartmentsAndUsers(3, 5);
						dbTool.getDemoDataProvider().createStaff(10);
						dbTool.getDemoDataProvider().createInventory(10);
						dbTool.getDemoDataProvider().createCourses(5);
						dbTool.getDemoDataProvider().createProbands(30);
						dbTool.getDemoDataProvider().createTrials(2,
								new DemoDataProvider.SearchCriteria[] { SearchCriteria.SUBJECTS_1 },
								new Integer[] { 4 },
								new Integer[] { 2 },
								new Integer[] { 2 });
						dbTool.getDemoDataProvider().createFormScriptingTrial();
						dbTool.getDemoDataProvider().createGroupCoinRandomizationTrial(5, 100);
						dbTool.getDemoDataProvider().createCriterias();
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_INVENTORY_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_INVENTORY_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getFileSystemLoader().importFiles(getAuthenticationOptionValue(line),
							line.getOptionValue(DBToolOptions.IMPORT_INVENTORY_DOCUMENT_FILES_OPT),
							FileModule.INVENTORY_DOCUMENT, getIdOptionValue(line, true)) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_STAFF_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_STAFF_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getFileSystemLoader().importFiles(getAuthenticationOptionValue(line), line.getOptionValue(DBToolOptions.IMPORT_STAFF_DOCUMENT_FILES_OPT),
							FileModule.STAFF_DOCUMENT, getIdOptionValue(line, true)) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_COURSE_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_COURSE_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getFileSystemLoader().importFiles(getAuthenticationOptionValue(line), line.getOptionValue(DBToolOptions.IMPORT_COURSE_DOCUMENT_FILES_OPT),
							FileModule.COURSE_DOCUMENT, getIdOptionValue(line, true)) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_TRIAL_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_TRIAL_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getFileSystemLoader().importFiles(getAuthenticationOptionValue(line), line.getOptionValue(DBToolOptions.IMPORT_TRIAL_DOCUMENT_FILES_OPT),
							FileModule.TRIAL_DOCUMENT, getIdOptionValue(line, true)) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_PROBAND_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_PROBAND_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getFileSystemLoader().importFiles(getAuthenticationOptionValue(line), line.getOptionValue(DBToolOptions.IMPORT_PROBAND_DOCUMENT_FILES_OPT),
							FileModule.PROBAND_DOCUMENT, getIdOptionValue(line, true)) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_MASS_MAIL_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_MASS_MAIL_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getFileSystemLoader().importFiles(getAuthenticationOptionValue(line),
							line.getOptionValue(DBToolOptions.IMPORT_MASS_MAIL_DOCUMENT_FILES_OPT),
							FileModule.MASS_MAIL_DOCUMENT, getIdOptionValue(line, true)) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_DEPARTMENT_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_DEPARTMENT_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getFileSystemLoader().importFiles(getAuthenticationOptionValue(line),
							line.getOptionValue(DBToolOptions.IMPORT_DEPARTMENT_DOCUMENT_FILES_OPT),
							FileModule.DEPARTMENT_DOCUMENT, getIdOptionValue(line, true)) > 0l;
				} else if (line.hasOption(DBToolOptions.REMOVE_INVENTORY_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.REMOVE_INVENTORY_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB and file system will be modified - records and files will be deleted!")) {
						sendEmail = dbTool.getFileSystemLoader().deleteFileRecords(FileModule.INVENTORY_DOCUMENT, getIdOptionValue(line, true), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.REMOVE_STAFF_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.REMOVE_STAFF_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB and file system will be modified - records and files will be deleted!")) {
						sendEmail = dbTool.getFileSystemLoader().deleteFileRecords(FileModule.STAFF_DOCUMENT, getIdOptionValue(line, true), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.REMOVE_COURSE_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.REMOVE_COURSE_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB and file system will be modified - records and files will be deleted!")) {
						sendEmail = dbTool.getFileSystemLoader().deleteFileRecords(FileModule.COURSE_DOCUMENT, getIdOptionValue(line, true), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.REMOVE_TRIAL_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.REMOVE_TRIAL_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB and file system will be modified - records and files will be deleted!")) {
						sendEmail = dbTool.getFileSystemLoader().deleteFileRecords(FileModule.TRIAL_DOCUMENT, getIdOptionValue(line, true), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.REMOVE_PROBAND_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.REMOVE_PROBAND_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB and file system will be modified - records and files will be deleted!")) {
						sendEmail = dbTool.getFileSystemLoader().deleteFileRecords(FileModule.PROBAND_DOCUMENT, getIdOptionValue(line, true), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.REMOVE_MASS_MAIL_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.REMOVE_MASS_MAIL_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB and file system will be modified - records and files will be deleted!")) {
						sendEmail = dbTool.getFileSystemLoader().deleteFileRecords(FileModule.MASS_MAIL_DOCUMENT, getIdOptionValue(line, true), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.REMOVE_DEPARTMENT_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.REMOVE_DEPARTMENT_DOCUMENT_FILES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB and file system will be modified - records and files will be deleted!")) {
						sendEmail = dbTool.getFileSystemLoader().deleteFileRecords(FileModule.DEPARTMENT_DOCUMENT, getIdOptionValue(line, true), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PURGE_INVENTORY_JOURNAL)) {
					job = getTaskAndLockProcess(DBToolOptions.PURGE_INVENTORY_JOURNAL, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - records will be deleted!")) {
						Object[] period = getVariablePeriodOptionValue(line, true);
						sendEmail = dbTool.getJournalPurger().removeJournalEntries((VariablePeriod) period[0], (Long) period[1], JournalModule.INVENTORY_JOURNAL,
								getIdOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PURGE_STAFF_JOURNAL)) {
					job = getTaskAndLockProcess(DBToolOptions.PURGE_STAFF_JOURNAL, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - records will be deleted!")) {
						Object[] period = getVariablePeriodOptionValue(line, true);
						sendEmail = dbTool.getJournalPurger().removeJournalEntries((VariablePeriod) period[0], (Long) period[1], JournalModule.STAFF_JOURNAL,
								getIdOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PURGE_COURSE_JOURNAL)) {
					job = getTaskAndLockProcess(DBToolOptions.PURGE_COURSE_JOURNAL, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - records will be deleted!")) {
						Object[] period = getVariablePeriodOptionValue(line, true);
						sendEmail = dbTool.getJournalPurger().removeJournalEntries((VariablePeriod) period[0], (Long) period[1], JournalModule.COURSE_JOURNAL,
								getIdOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PURGE_TRIAL_JOURNAL)) {
					job = getTaskAndLockProcess(DBToolOptions.PURGE_TRIAL_JOURNAL, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - records will be deleted!")) {
						Object[] period = getVariablePeriodOptionValue(line, true);
						sendEmail = dbTool.getJournalPurger().removeJournalEntries((VariablePeriod) period[0], (Long) period[1], JournalModule.TRIAL_JOURNAL,
								getIdOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PURGE_PROBAND_JOURNAL)) {
					job = getTaskAndLockProcess(DBToolOptions.PURGE_PROBAND_JOURNAL, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - records will be deleted!")) {
						Object[] period = getVariablePeriodOptionValue(line, true);
						sendEmail = dbTool.getJournalPurger().removeJournalEntries((VariablePeriod) period[0], (Long) period[1], JournalModule.PROBAND_JOURNAL,
								getIdOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PURGE_INPUT_FIELD_JOURNAL)) {
					job = getTaskAndLockProcess(DBToolOptions.PURGE_INPUT_FIELD_JOURNAL, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - records will be deleted!")) {
						Object[] period = getVariablePeriodOptionValue(line, true);
						sendEmail = dbTool.getJournalPurger().removeJournalEntries((VariablePeriod) period[0], (Long) period[1], JournalModule.INPUT_FIELD_JOURNAL,
								getIdOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PURGE_USER_JOURNAL)) {
					job = getTaskAndLockProcess(DBToolOptions.PURGE_USER_JOURNAL, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - records will be deleted!")) {
						Object[] period = getVariablePeriodOptionValue(line, true);
						sendEmail = dbTool.getJournalPurger().removeJournalEntries((VariablePeriod) period[0], (Long) period[1], JournalModule.USER_JOURNAL,
								getIdOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PURGE_CRITERIA_JOURNAL)) {
					job = getTaskAndLockProcess(DBToolOptions.PURGE_CRITERIA_JOURNAL, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - records will be deleted!")) {
						Object[] period = getVariablePeriodOptionValue(line, true);
						sendEmail = dbTool.getJournalPurger().removeJournalEntries((VariablePeriod) period[0], (Long) period[1], JournalModule.CRITERIA_JOURNAL,
								getIdOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PURGE_MASS_MAIL_JOURNAL)) {
					job = getTaskAndLockProcess(DBToolOptions.PURGE_MASS_MAIL_JOURNAL, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - records will be deleted!")) {
						Object[] period = getVariablePeriodOptionValue(line, true);
						sendEmail = dbTool.getJournalPurger().removeJournalEntries((VariablePeriod) period[0], (Long) period[1], JournalModule.MASS_MAIL_JOURNAL,
								getIdOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PREPARE_NOTIFICATIONS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PREPARE_NOTIFICATIONS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getNotificationSender().prepareNotifications(getDepartmentL10nKeyOptionValue(line, false)) > 0l;
				} else if (line.hasOption(DBToolOptions.SEND_NOTIFICATIONS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.SEND_NOTIFICATIONS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getNotificationSender().processNotifications(getDepartmentL10nKeyOptionValue(line, false), getLimitOptionValue(line, false)) > 0l;
				} else if (line.hasOption(DBToolOptions.PREPARE_MASS_MAIL_RECIPIENTS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PREPARE_MASS_MAIL_RECIPIENTS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getMassMailSender().prepareRecipients(getAuthenticationOptionValue(line), getDepartmentL10nKeyOptionValue(line, false)) > 0l;
				} else if (line.hasOption(DBToolOptions.SEND_MASS_MAILS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.SEND_MASS_MAILS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getMassMailSender().processMassMails(getAuthenticationOptionValue(line), getDepartmentL10nKeyOptionValue(line, false),
							getLimitOptionValue(line, false)) > 0l;
				} else if (line.hasOption(DBToolOptions.REMOVE_PROBANDS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.REMOVE_PROBANDS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - probands will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().deleteProbands(getDepartmentL10nKeyOptionValue(line, false), getLimitOptionValue(line, false)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_INVENTORY_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_INVENTORY_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - inventory will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteInventory(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_INVENTORY_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_INVENTORY_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - inventory items will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performInventoryDeferredDelete(getAuthenticationOptionValue(line), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_STAFF_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_STAFF_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - person/organisation will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteStaff(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_STAFF_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_STAFF_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - persons/organisations will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performStaffDeferredDelete(getAuthenticationOptionValue(line), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_COURSE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_COURSE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - course will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteCourse(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_COURSE_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_COURSE_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - courses will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performCourseDeferredDelete(getAuthenticationOptionValue(line), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_TRIAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_TRIAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - trial will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteTrial(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_TRIAL_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_TRIAL_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - trials will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performTrialDeferredDelete(getAuthenticationOptionValue(line), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_INQUIRY_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_INQUIRY_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - inquiry will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteInquiry(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.DELETE_ECRF_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_ECRF_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - eCRFs will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteEcrf(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.DELETE_ECRF_FIELD_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_ECRF_FIELD_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - eCRF fields will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteEcrfField(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_INQUIRY_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_INQUIRY_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - inquiries will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performInquiryDeferredDelete(getAuthenticationOptionValue(line), getIdOptionValue(line, false), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_ECRF_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_ECRF_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - eCRFs will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performEcrfDeferredDelete(getAuthenticationOptionValue(line), getIdOptionValue(line, false), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_ECRF_FIELD_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_ECRF_FIELD_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - eCRF fields will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performEcrfFieldDeferredDelete(getAuthenticationOptionValue(line), getIdOptionValue(line, false), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_PROBAND_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_PROBAND_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - proband will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteProband(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_PROBAND_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_PROBAND_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - probands will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performProbandDeferredDelete(getAuthenticationOptionValue(line), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_MASS_MAIL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_MASS_MAIL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - mass mail will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteMassMail(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_MASS_MAIL_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_MASS_MAIL_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - mass mails will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performMassMailDeferredDelete(getAuthenticationOptionValue(line), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_USER_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_USER_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - user will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteUser(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_USER_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_USER_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - users will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performUserDeferredDelete(getAuthenticationOptionValue(line), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_INPUT_FIELD_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_INPUT_FIELD_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - input field will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteInputField(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_INPUT_FIELD_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_INPUT_FIELD_DEFERRED_DELETE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - input fields will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performInputFieldDeferredDelete(getAuthenticationOptionValue(line), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_SELECTION_SET_VALUE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_SELECTION_SET_VALUE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - selection set value will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteSelectionSetValue(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_SELECTION_SET_VALUE_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_SELECTION_SET_VALUE_DEFERRED_DELETE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - selection set values will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performSelectionSetValueDeferredDelete(getAuthenticationOptionValue(line), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_INPUT_FIELD_UNIT_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_INPUT_FIELD_UNIT_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - input field unit will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteUnit(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_INPUT_FIELD_UNIT_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_INPUT_FIELD_UNIT_DEFERRED_DELETE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - input field units will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performUnitDeferredDelete(getAuthenticationOptionValue(line), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.DELETE_CRITERIA_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.DELETE_CRITERIA_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - criteria will be deleted!")) {
						AuthenticationVO auth = getAuthenticationOptionValue(line);
						Iterator<Long> it = getIdsOptionValue(line, true).iterator();
						while (it.hasNext()) {
							dbTool.getServiceMethods().deleteCriteria(auth, it.next());
						}
					}
				} else if (line.hasOption(DBToolOptions.PERFORM_CRITERIA_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_CRITERIA_DEFERRED_DELETE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - criteria items will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performCriteriaDeferredDelete(getAuthenticationOptionValue(line), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.SCAN_ALL_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.SCAN_ALL_DEFERRED_DELETE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getServiceMethods().performAllDeferredDelete(null, null, false) > 0l;
				} else if (line.hasOption(DBToolOptions.PERFORM_ALL_DEFERRED_DELETE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PERFORM_ALL_DEFERRED_DELETE_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - items will be deleted!")) {
						sendEmail = dbTool.getServiceMethods().performAllDeferredDelete(getAuthenticationOptionValue(line), dbTool.getServiceMethods().getDepartmentId(getDepartmentL10nKeyOptionValue(line, false)), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_PERMISSION_DEFINITIONS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_PERMISSION_DEFINITIONS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadPermissionDefinitions(line.getOptionValue(DBToolOptions.IMPORT_PERMISSION_DEFINITIONS_OPT),
							line.getOptionValue(DBToolOptions.ENCODING_OPT), true) > 0l;
				} else if (line.hasOption(DBToolOptions.PATCH_USER_IDENTITY_DEPARTMENT_PERMISSION_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.PATCH_USER_IDENTITY_DEPARTMENT_PERMISSION_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testOverwriteFile(line, ExecUtil.formatFileName(line.getOptionValue(DBToolOptions.PATCH_USER_IDENTITY_DEPARTMENT_PERMISSION_OPT), "{0}_new.{1}"))) {
						sendEmail = dbTool.getFileExporter().exportPermissionDefinitions(
								ExecUtil.formatFileName(line.getOptionValue(DBToolOptions.PATCH_USER_IDENTITY_DEPARTMENT_PERMISSION_OPT), "{0}_new.{1}"),
								line.getOptionValue(DBToolOptions.ENCODING_OPT),
								dbTool.getCsvImporter().readPermissionDefinitionsPatchUserIdentityDepartmentPermission(
										line.getOptionValue(DBToolOptions.PATCH_USER_IDENTITY_DEPARTMENT_PERMISSION_OPT),
										line.getOptionValue(DBToolOptions.ENCODING_OPT))) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_PERMISSION_DEFINITION_TEMPLATE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_PERMISSION_DEFINITION_TEMPLATE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_PERMISSION_DEFINITION_TEMPLATE_OPT))) {
						sendEmail = dbTool.getFileExporter().exportPermissionTemplate(line.getOptionValue(DBToolOptions.EXPORT_PERMISSION_DEFINITION_TEMPLATE_OPT),
								line.getOptionValue(DBToolOptions.ENCODING_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_PERMISSION_DEFINITIONS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_PERMISSION_DEFINITIONS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_PERMISSION_DEFINITIONS_OPT))) {
						sendEmail = dbTool.getFileExporter().exportPermissionDefinitions(line.getOptionValue(DBToolOptions.EXPORT_PERMISSION_DEFINITIONS_OPT),
								line.getOptionValue(DBToolOptions.ENCODING_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.INITIALIZE_PROBAND_IMAGE_FIELDS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INITIALIZE_PROBAND_IMAGE_FIELDS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getProbandImageInitializer().update(getAuthenticationOptionValue(line)) > 0l;
				} else if (line.hasOption(DBToolOptions.INITIALIZE_PROBAND_COMMENT_FIELDS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INITIALIZE_PROBAND_COMMENT_FIELDS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getProbandCommentInitializer().update(getAuthenticationOptionValue(line)) > 0l;
				} else if (line.hasOption(DBToolOptions.INITIALIZE_PROBAND_NAME_NORMALIZED_FIELDS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INITIALIZE_PROBAND_NAME_NORMALIZED_FIELDS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getProbandNameNormalizedInitializer().update(getAuthenticationOptionValue(line)) > 0l;
				} else if (line.hasOption(DBToolOptions.REINDEX_ENCRYPTED_STRING_HASHES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.REINDEX_ENCRYPTED_STRING_HASHES_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getEncryptedStringHashReindexLauncher().update(getAuthenticationOptionValue(line)) > 0l;
				} else if (line.hasOption(DBToolOptions.UPGRADE_CRYPTO_VERSION_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.UPGRADE_CRYPTO_VERSION_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCryptoVersionUpgrader().upgrade(getDepartmentL10nKeyOptionValue(line, false),
							line.getOptionValue(DBToolOptions.DEPARTMENT_PASSWORD_OPT), line.hasOption(DBToolOptions.REMOVE_CHANGED_SIGNATURES_OPT)) > 0l;
				} else if (line.hasOption(DBToolOptions.VERIFY_SIGNATURES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.VERIFY_SIGNATURES_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCryptoVersionUpgrader().verifySignatures(getDepartmentL10nKeyOptionValue(line, false),
							line.getOptionValue(DBToolOptions.DEPARTMENT_PASSWORD_OPT)) > 0l;
				} else if (line.hasOption(DBToolOptions.INITIALIZE_STAFF_NAME_NORMALIZED_FIELDS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INITIALIZE_STAFF_NAME_NORMALIZED_FIELDS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getPersonNameNormalizedInitializer().update() > 0l;
				} else if (line.hasOption(DBToolOptions.INITIALIZE_ORGANISATION_NAME_NORMALIZED_FIELDS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INITIALIZE_ORGANISATION_NAME_NORMALIZED_FIELDS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getOrganisationNameNormalizedInitializer().update() > 0l;
				} else if (line.hasOption(DBToolOptions.INITIALIZE_PROBAND_ADDRESS_PROVINCE_FIELDS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INITIALIZE_PROBAND_ADDRESS_PROVINCE_FIELDS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getProbandAddressProvinceInitializer().update(getAuthenticationOptionValue(line)) > 0l;
				} else if (line.hasOption(DBToolOptions.INITIALIZE_DECRYPTED_TRIAL_DOCUMENT_FILES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INITIALIZE_DECRYPTED_TRIAL_DOCUMENT_FILES_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getFileDecryptInitializer().update(getAuthenticationOptionValue(line)) > 0l;
				} else if (line.hasOption(DBToolOptions.INITIALIZE_DECRYPTED_PROBAND_LIST_STATUS_REASONS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INITIALIZE_DECRYPTED_PROBAND_LIST_STATUS_REASONS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getProbandListStatusEntryReasonDecryptInitializer().update(getAuthenticationOptionValue(line)) > 0l;
				} else if (line.hasOption(DBToolOptions.INITIALIZE_JOURNAL_SYSTEM_MESSAGE_CODE_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.INITIALIZE_JOURNAL_SYSTEM_MESSAGE_CODE_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getJournalSystemMessageCodeInitializer().update(getAuthenticationOptionValue(line)) > 0l;
				} else if (line.hasOption(DBToolOptions.CREATE_ANNOUNCEMENT_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.CREATE_ANNOUNCEMENT_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getAnnouncementManager().createAnnouncement(line.getOptionValue(DBToolOptions.CREATE_ANNOUNCEMENT_OPT)) != null;
				} else if (line.hasOption(DBToolOptions.HIDE_ANNOUNCEMENTS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.HIDE_ANNOUNCEMENTS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					// an -id that is no number must fail, not hide all announcements
					sendEmail = dbTool.getAnnouncementManager().hideAnnouncements(getIdOptionValue(line, line.hasOption(DBToolOptions.ID_OPT))) > 0l;
				} else if (line.hasOption(DBToolOptions.CREATE_JWT_SECRET_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.CREATE_JWT_SECRET_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (!line.hasOption(DBToolOptions.USERNAME_OPT)) {
						throw new IllegalArgumentException("username required");
					}
					String password = line.hasOption(DBToolOptions.PASSWORD_OPT) ? line.getOptionValue(DBToolOptions.PASSWORD_OPT)
							: ExecUtil.readSecretInput("password of " + line.getOptionValue(DBToolOptions.USERNAME_OPT) + ": ", false);
					dbTool.getDepartmentManager().createJwtSecret(new AuthenticationVO(line.getOptionValue(DBToolOptions.USERNAME_OPT), password, null, null, "localhost",
							CommonUtil.EXEC_REALM, null, false, null, null, null, false, null, null, null), line.getOptionValue(DBToolOptions.CREATE_JWT_SECRET_OPT));
				} else if (line.hasOption(DBToolOptions.LIST_ANNOUNCEMENTS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.LIST_ANNOUNCEMENTS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getAnnouncementManager().listAnnouncements() > 0l;
				} else if (line.hasOption(DBToolOptions.HELP_OPT)) {
					dbTool.getJobOutput().printPrelude(getTaskAndLockProcess(DBToolOptions.HELP_OPT, line));
					HelpFormatter formatter = new HelpFormatter();
					formatter.printHelp(2 * formatter.getWidth(), "dbtool [task <arg>] [option1 <arg> option2 <arg> ...]", "", DBToolOptions.options, "");
				} else if (line.hasOption(DBToolOptions.IMPORT_ICD_SYSTEMATICS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_ICD_SYSTEMATICS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getClamlImporter().loadIcdSyst(line.getOptionValue(DBToolOptions.IMPORT_ICD_SYSTEMATICS_OPT),
							line.hasOption(DBToolOptions.FLUSH_REVISION_OPT),
							line.getOptionValue(DBToolOptions.ICD_SYSTEMATICS_REVISION_OPT), line.getOptionValue(DBToolOptions.SYSTEMATICS_LANG_OPT)) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_ALPHA_IDS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_ALPHA_IDS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadAlphaIds(line.getOptionValue(DBToolOptions.IMPORT_ALPHA_IDS_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
							line.hasOption(DBToolOptions.FLUSH_REVISION_OPT), line.getOptionValue(DBToolOptions.ALPHA_ID_REVISION_OPT),
							line.getOptionValue(DBToolOptions.ICD_SYSTEMATICS_REVISION_OPT)) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_OPS_SYSTEMATICS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_OPS_SYSTEMATICS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getClamlImporter().loadOpsSyst(line.getOptionValue(DBToolOptions.IMPORT_OPS_SYSTEMATICS_OPT),
							line.hasOption(DBToolOptions.FLUSH_REVISION_OPT),
							line.getOptionValue(DBToolOptions.OPS_SYSTEMATICS_REVISION_OPT), line.getOptionValue(DBToolOptions.SYSTEMATICS_LANG_OPT)) > 0l;
				} else if (line.hasOption(DBToolOptions.IMPORT_OPS_CODES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_OPS_CODES_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getCsvImporter().loadOpsCodes(line.getOptionValue(DBToolOptions.IMPORT_OPS_CODES_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
							line.hasOption(DBToolOptions.FLUSH_REVISION_OPT), line.getOptionValue(DBToolOptions.OPS_CODE_REVISION_OPT),
							line.getOptionValue(DBToolOptions.OPS_SYSTEMATICS_REVISION_OPT)) > 0l;
				} else if (line.hasOption(DBToolOptions.EXPORT_CRITERIA_RESULT_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_CRITERIA_RESULT_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_RESULT_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_RESULT_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportCriteriaResults(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_RESULT_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_CRITERIA_COURSE_PARTICIPANT_LISTS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_CRITERIA_COURSE_PARTICIPANT_LISTS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_COURSE_PARTICIPANT_LISTS_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_COURSE_PARTICIPANT_LISTS_OPT))) {
						sendEmail = dbTool.getServiceMethods().renderCourseParticipantListPDFs(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_COURSE_PARTICIPANT_LISTS_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_CRITERIA_CVS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_CRITERIA_CVS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_CVS_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_CVS_OPT))) {
						sendEmail = dbTool.getServiceMethods().renderCvPDFs(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_CVS_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_CRITERIA_PROBAND_LETTERS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_CRITERIA_PROBAND_LETTERS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_PROBAND_LETTERS_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_PROBAND_LETTERS_OPT))) {
						sendEmail = dbTool.getServiceMethods().renderProbandLetterPDFs(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_PROBAND_LETTERS_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_PROBAND_LIST_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_PROBAND_LIST_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_PROBAND_LIST_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_PROBAND_LIST_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportProbandList(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								getProbandListStatusLogLevelOptionValue(line, false),
								line.getOptionValue(DBToolOptions.EXPORT_PROBAND_LIST_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_INPUT_FIELDS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_INPUT_FIELDS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - input fields and selection set values will be updated!")) {
						sendEmail = dbTool.getXlsImporter().loadInputFields(line.getOptionValue(DBToolOptions.IMPORT_INPUT_FIELDS_OPT),
								line.getOptionValue(DBToolOptions.ENCODING_OPT), getAuthenticationOptionValue(line)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_ECRFS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_ECRFS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - eCRFs, eCRF fields, input fields and selection set values will be updated!")) {
						sendEmail = dbTool.getXlsImporter().loadEcrfs(line.getOptionValue(DBToolOptions.IMPORT_ECRFS_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
								getAuthenticationOptionValue(line),
								getIdOptionValue(line, true)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_INPUT_FIELD_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_PROBAND_LIST_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_INPUT_FIELD_OPT))
							|| dbTool.testOverwriteSetupFile(line, line.getOptionValue(DBToolOptions.EXPORT_INPUT_FIELD_OPT))) {
						sendEmail = dbTool.getXlsExporter().exportInputField(
								line.getOptionValue(DBToolOptions.EXPORT_INPUT_FIELD_OPT),
								line.getOptionValue(DBToolOptions.ENCODING_OPT),
								getAuthenticationOptionValue(line), getIdOptionValue(line, true)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_ECRFS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_ECRFS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_ECRFS_OPT))
							|| dbTool.testOverwriteSetupFile(line, line.getOptionValue(DBToolOptions.EXPORT_ECRFS_OPT))) {
						sendEmail = dbTool.getXlsExporter().exportEcrfs(
								line.getOptionValue(DBToolOptions.EXPORT_ECRFS_OPT),
								line.getOptionValue(DBToolOptions.ENCODING_OPT),
								getAuthenticationOptionValue(line), getIdOptionValue(line, true)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_INQUIRIES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_INQUIRIES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - inquiries, input fields and selection set values will be updated!")) {
						sendEmail = dbTool.getXlsImporter().loadInquiries(line.getOptionValue(DBToolOptions.IMPORT_INQUIRIES_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
								getAuthenticationOptionValue(line),
								getIdOptionValue(line, true)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_INQUIRIES_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_INQUIRIES_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_INQUIRIES_OPT))
							|| dbTool.testOverwriteSetupFile(line, line.getOptionValue(DBToolOptions.EXPORT_INQUIRIES_OPT))) {
						sendEmail = dbTool.getXlsExporter().exportInquiries(
								line.getOptionValue(DBToolOptions.EXPORT_INQUIRIES_OPT),
								line.getOptionValue(DBToolOptions.ENCODING_OPT),
								getAuthenticationOptionValue(line), getIdOptionValue(line, true)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_PROBAND_LIST_ENTRY_TAGS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_PROBAND_LIST_ENTRY_TAGS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - proband list attributes, input fields and selection set values will be updated!")) {
						sendEmail = dbTool.getXlsImporter().loadProbandListEntryTags(line.getOptionValue(DBToolOptions.IMPORT_PROBAND_LIST_ENTRY_TAGS_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
								getAuthenticationOptionValue(line),
								getIdOptionValue(line, true)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_PROBAND_LIST_ENTRY_TAGS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_PROBAND_LIST_ENTRY_TAGS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_PROBAND_LIST_ENTRY_TAGS_OPT))
							|| dbTool.testOverwriteSetupFile(line, line.getOptionValue(DBToolOptions.EXPORT_PROBAND_LIST_ENTRY_TAGS_OPT))) {
						sendEmail = dbTool.getXlsExporter().exportProbandListEntryTags(
								line.getOptionValue(DBToolOptions.EXPORT_PROBAND_LIST_ENTRY_TAGS_OPT),
								line.getOptionValue(DBToolOptions.ENCODING_OPT),
								getAuthenticationOptionValue(line), getIdOptionValue(line, true)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_RANDOMIZATION_LISTS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_RANDOMIZATION_LISTS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (dbTool.testForced(line, "DB will be modified - randomization lists will be updated!")) {
						sendEmail = dbTool.getXlsImporter().loadRandomizationLists(line.getOptionValue(DBToolOptions.IMPORT_RANDOMIZATION_LISTS_OPT),
								line.getOptionValue(DBToolOptions.ENCODING_OPT),
								getAuthenticationOptionValue(line), getIdOptionValue(line, true), true) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_RANDOMIZATION_LISTS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_RANDOMIZATION_LISTS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_RANDOMIZATION_LISTS_OPT))
							|| dbTool.testOverwriteSetupFile(line, line.getOptionValue(DBToolOptions.EXPORT_RANDOMIZATION_LISTS_OPT))) {
						sendEmail = dbTool.getXlsExporter().exportRandomizationLists(
								line.getOptionValue(DBToolOptions.EXPORT_RANDOMIZATION_LISTS_OPT),
								line.getOptionValue(DBToolOptions.ENCODING_OPT),
								getAuthenticationOptionValue(line), getIdOptionValue(line, true)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.IMPORT_ASPS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.IMPORT_ASPS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					sendEmail = dbTool.getXlsImporter().loadAsps(line.getOptionValue(DBToolOptions.IMPORT_ASPS_OPT), line.getOptionValue(DBToolOptions.ENCODING_OPT),
							line.hasOption(DBToolOptions.FLUSH_REVISION_OPT), line.getOptionValue(DBToolOptions.ASP_REVISION_OPT)) > 0l;
				} else if (line.hasOption(DBToolOptions.EXPORT_ECRF_PDFS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_ECRF_PDFS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_ECRF_PDFS_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_ECRF_PDFS_OPT))) {
						sendEmail = dbTool.getServiceMethods().renderEcrfPDFs(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_ECRF_PDFS_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_DONE_ECRF_PDFS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_DONE_ECRF_PDFS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_DONE_ECRF_PDFS_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_DONE_ECRF_PDFS_OPT))) {
						sendEmail = dbTool.getServiceMethods().renderDoneEcrfPDFs(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_DONE_ECRF_PDFS_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.VALIDATE_PENDING_ECRFS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.VALIDATE_PENDING_ECRFS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					sendEmail = dbTool.getServiceMethods().validatePendingTrialEcrfs(getAuthenticationOptionValue(line), getIdOptionValue(line, false)) > 0l;
				} else if (line.hasOption(DBToolOptions.EXPORT_AUDIT_TRAIL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_AUDIT_TRAIL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_AUDIT_TRAIL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_AUDIT_TRAIL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportAuditTrail(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_AUDIT_TRAIL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_INVENTORY_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_INVENTORY_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_INVENTORY_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_INVENTORY_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportInventoryJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_INVENTORY_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_STAFF_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_STAFF_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_STAFF_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_STAFF_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportStaffJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_STAFF_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_COURSE_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_COURSE_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_COURSE_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_COURSE_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportCourseJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_COURSE_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_TRIAL_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_TRIAL_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_TRIAL_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_TRIAL_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportTrialJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_TRIAL_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_ECRF_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_ECRF_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_ECRF_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_ECRF_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportEcrfJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_ECRF_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_PROBAND_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_PROBAND_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_PROBAND_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_PROBAND_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportProbandJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_PROBAND_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_INPUT_FIELD_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_INPUT_FIELD_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_INPUT_FIELD_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_INPUT_FIELD_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportInputFieldJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_INPUT_FIELD_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_MASS_MAIL_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_MASS_MAIL_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_MASS_MAIL_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_MASS_MAIL_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportMassMailJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_MASS_MAIL_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_USER_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_USER_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_USER_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_USER_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportUserJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_USER_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_CRITERIA_JOURNAL_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_CRITERIA_JOURNAL_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_JOURNAL_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_JOURNAL_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportCriteriaJournal(getAuthenticationOptionValue(line), getIdOptionValue(line, true),
								line.getOptionValue(DBToolOptions.EXPORT_CRITERIA_JOURNAL_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_PROBAND_INVENTORY_BOOKINGS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_PROBAND_INVENTORY_BOOKINGS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_PROBAND_INVENTORY_BOOKINGS_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_PROBAND_INVENTORY_BOOKINGS_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportProbandInventoryBookings(getAuthenticationOptionValue(line), getIdOptionValue(line, false),
								line.getOptionValue(DBToolOptions.EXPORT_PROBAND_INVENTORY_BOOKINGS_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OPT, line);
					dbTool.initJob(line).printPrelude(job);
					if (CommonUtil.isEmptyString(line.getOptionValue(DBToolOptions.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OPT))
							|| dbTool.testOverwriteFile(line, line.getOptionValue(DBToolOptions.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OPT))) {
						sendEmail = dbTool.getServiceMethods().exportVisitScheduleAppointments(getAuthenticationOptionValue(line), getIdOptionValue(line, false),
								line.getOptionValue(DBToolOptions.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OPT)) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.RUN_FREQUENT_JOBS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.RUN_FREQUENT_JOBS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (line.hasOption(DBToolOptions.AUTH_SECRETS_OPT)) {
						sendEmail = dbTool.getJobRunner().processJobsOfSecrets(line.getOptionValue(DBToolOptions.AUTH_SECRETS_OPT), line.getOptionValue(DBToolOptions.PROPERTIES_FILE_OPT), true, null, null, null) > 0l;
					} else {
						sendEmail = dbTool.getJobRunner().processJobs(getAuthenticationOptionValue(line), true, null, null, null) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.RUN_DAILY_JOBS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.RUN_DAILY_JOBS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (line.hasOption(DBToolOptions.AUTH_SECRETS_OPT)) {
						sendEmail = dbTool.getJobRunner().processJobsOfSecrets(line.getOptionValue(DBToolOptions.AUTH_SECRETS_OPT), line.getOptionValue(DBToolOptions.PROPERTIES_FILE_OPT), null, true, null, null) > 0l;
					} else {
						sendEmail = dbTool.getJobRunner().processJobs(getAuthenticationOptionValue(line), null, true, null, null) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.RUN_WEEKLY_JOBS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.RUN_WEEKLY_JOBS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (line.hasOption(DBToolOptions.AUTH_SECRETS_OPT)) {
						sendEmail = dbTool.getJobRunner().processJobsOfSecrets(line.getOptionValue(DBToolOptions.AUTH_SECRETS_OPT), line.getOptionValue(DBToolOptions.PROPERTIES_FILE_OPT), null, null, true, null) > 0l;
					} else {
						sendEmail = dbTool.getJobRunner().processJobs(getAuthenticationOptionValue(line), null, null, true, null) > 0l;
					}
				} else if (line.hasOption(DBToolOptions.RUN_MONTHLY_JOBS_OPT)) {
					job = getTaskAndLockProcess(DBToolOptions.RUN_MONTHLY_JOBS_OPT, line);
					dbTool.getJobOutput().printPrelude(job);
					if (line.hasOption(DBToolOptions.AUTH_SECRETS_OPT)) {
						sendEmail = dbTool.getJobRunner().processJobsOfSecrets(line.getOptionValue(DBToolOptions.AUTH_SECRETS_OPT), line.getOptionValue(DBToolOptions.PROPERTIES_FILE_OPT), null, null, null, true) > 0l;
					} else {
						sendEmail = dbTool.getJobRunner().processJobs(getAuthenticationOptionValue(line), null, null, null, true) > 0l;
					}
				}
			} catch (Throwable t) {
				if (job == null) { //lockexception
					try {
						dbTool.initJob(line);
					} catch (Exception e) {
					}
				}
				dbTool.getJobOutput().printExecutionTime(true);
				dbTool.getJobOutput().println(JobOutput.getErrorStackTrace(t));
				if (job != null && !CommonUtil.isEmptyString(job.getDescription())) {
					try {
						int toCount = dbTool.getJobOutput().send("ERROR - {0}", job, line, true);
						if (toCount > 0) {
							dbTool.getJobOutput().println("email sent to " + toCount + " recipients");
						}
					} catch (Exception e) {
						dbTool.getJobOutput().println(JobOutput.getErrorMessage(e));
					}
				}
				dbTool.getJobOutput().flushJob(JobStatus.FAILED);
				dbTool.closeContext();
				System.exit(1);
			}
		} catch (ParseException e) {
			(new JobOutput()).println(e.getMessage());
			System.exit(1);
		}
		if (job != null && !CommonUtil.isEmptyString(job.getDescription())) {
			dbTool.getJobOutput().printExecutionTime(false);
			try {
				int toCount = dbTool.getJobOutput().send("success - {0}", job, line, sendEmail);
				if (toCount > 0) {
					dbTool.getJobOutput().println("email sent to " + toCount + " recipients");
				}
			} catch (Exception e) {
				dbTool.getJobOutput().println(JobOutput.getErrorMessage(e));
			}
		}
		dbTool.getJobOutput().flushJob(JobStatus.OK);
		dbTool.closeContext();
		System.exit(0);
	}

	private static void setPropertiesFile(CommandLine line) throws Exception {
		if (line.hasOption(DBToolOptions.PROPERTIES_FILE_OPT)) {
			try {
				ExecSettings.setBundleFilename(line.getOptionValue(DBToolOptions.PROPERTIES_FILE_OPT));
			} catch (Exception e) {
				throw new IllegalArgumentException("error loading the specified properties file", e);
			}
		}
	}

	private ApplicationContext context;
	private ProductionDataProvider productionDataProvider;
	private ExternalFileChecker externalFileChecker;
	private CsvImporter csvImporter;
	private CsvExporter csvExporter;
	private XlsImporter xlsImporter;
	private XlsExporter xlsExporter;
	private DepartmentManager departmentManager;
	private CryptoVersionUpgrader cryptoVersionUpgrader;
	private DemoDataProvider demoDataProvider;
	private FileSystemLoader fileSystemLoader;
	private NotificationSender notificationSender;
	private MassMailSender massMailSender;
	private ServiceMethods serviceMethods;
	private ClamlImporter clamlImporter;
	private ProbandImageInitializer probandImageInitializer;
	private ProbandCommentInitializer probandCommentInitializer;
	private ProbandNameNormalizedInitializer probandNameNormalizedInitializer;
	private EncryptedStringHashReindexLauncher encryptedStringHashReindexLauncher;
	private PersonNameNormalizedInitializer personNameNormalizedInitializer;
	private OrganisationNameNormalizedInitializer organisationNameNormalizedInitializer;
	private ProbandAddressProvinceInitializer probandAddressProvinceInitializer;
	private FileDecryptInitializer fileDecryptInitializer;
	private ProbandListStatusEntryReasonDecryptInitializer probandListStatusEntryReasonDecryptInitializer;
	private JournalSystemMessageCodeInitializer journalSystemMessageCodeInitializer;
	private JournalPurger journalPurger;
	private AnnouncementManager announcementManager;
	private JobOutput jobOutput;
	private JobRunner jobRunner;

	private DBTool() {
		Date start = new Date();
		(new JobOutput()).printStarting();
		initContext();
		getJobOutput().setStart(start);
	}

	private void closeContext() {
		if (context != null) {
			((ClassPathXmlApplicationContext) context).close();
		}
	}

	private ClamlImporter getClamlImporter() {
		if (clamlImporter == null) {
			clamlImporter = context.getBean(ClamlImporter.class);
			clamlImporter.setJobOutput(getJobOutput());
		}
		return clamlImporter;
	}

	private CsvImporter getCsvImporter() {
		if (csvImporter == null) {
			csvImporter = context.getBean(CsvImporter.class);
			csvImporter.setJobOutput(getJobOutput());
		}
		return csvImporter;
	}

	private JobRunner getJobRunner() {
		if (jobRunner == null) {
			jobRunner = context.getBean(JobRunner.class);
			jobRunner.setJobOutput(jobOutput);
		}
		return jobRunner;
	}

	private DemoDataProvider getDemoDataProvider() {
		if (demoDataProvider == null) {
			demoDataProvider = context.getBean(DemoDataProvider.class);
			demoDataProvider.setJobOutput(getJobOutput());
		}
		return demoDataProvider;
	}

	private DepartmentManager getDepartmentManager() {
		if (departmentManager == null) {
			departmentManager = context.getBean(DepartmentManager.class);
			departmentManager.setJobOutput(getJobOutput());
		}
		return departmentManager;
	}

	private ExternalFileChecker getExternalFileChecker() {
		if (externalFileChecker == null) {
			externalFileChecker = context.getBean(ExternalFileChecker.class);
			externalFileChecker.setJobOutput(getJobOutput());
		}
		return externalFileChecker;
	}

	private FileDecryptInitializer getFileDecryptInitializer() {
		if (fileDecryptInitializer == null) {
			fileDecryptInitializer = context.getBean(FileDecryptInitializer.class);
			fileDecryptInitializer.setJobOutput(getJobOutput());
		}
		return fileDecryptInitializer;
	}

	private CsvExporter getFileExporter() {
		if (csvExporter == null) {
			csvExporter = context.getBean(CsvExporter.class);
			csvExporter.setJobOutput(getJobOutput());
		}
		return csvExporter;
	}

	private FileSystemLoader getFileSystemLoader() {
		if (fileSystemLoader == null) {
			fileSystemLoader = context.getBean(FileSystemLoader.class);
			fileSystemLoader.setJobOutput(getJobOutput());
		}
		return fileSystemLoader;
	}

	private JobOutput getJobOutput() {
		if (jobOutput == null) {
			jobOutput = context.getBean(JobOutput.class);
			// characters a PDF font has no glyph for:
			PDFFonts.setJobOutput(jobOutput);
		}
		return jobOutput;
	}

	private JobOutput initJob(CommandLine line) throws Exception {
		Long jobId = getJobIdOptionValue(line, false);
		if (jobId != null) {
			getJobOutput().setAuthentication(getAuthenticationOptionValue(line));
		} else {
			getJobOutput().setAuthentication(null);
		}
		jobOutput.setJobId(jobId);
		return jobOutput;
	}

	private AnnouncementManager getAnnouncementManager() {
		if (announcementManager == null) {
			announcementManager = context.getBean(AnnouncementManager.class);
			announcementManager.setJobOutput(getJobOutput());
		}
		return announcementManager;
	}

	private JournalPurger getJournalPurger() {
		if (journalPurger == null) {
			journalPurger = context.getBean(JournalPurger.class);
			journalPurger.setJobOutput(getJobOutput());
		}
		return journalPurger;
	}

	private JournalSystemMessageCodeInitializer getJournalSystemMessageCodeInitializer() {
		if (journalSystemMessageCodeInitializer == null) {
			journalSystemMessageCodeInitializer = context.getBean(JournalSystemMessageCodeInitializer.class);
			journalSystemMessageCodeInitializer.setJobOutput(getJobOutput());
		}
		return journalSystemMessageCodeInitializer;
	}

	private MassMailSender getMassMailSender() {
		if (massMailSender == null) {
			massMailSender = context.getBean(MassMailSender.class);
			massMailSender.setJobOutput(getJobOutput());
		}
		return massMailSender;
	}

	private NotificationSender getNotificationSender() {
		if (notificationSender == null) {
			notificationSender = context.getBean(NotificationSender.class);
			notificationSender.setJobOutput(getJobOutput());
		}
		return notificationSender;
	}

	private ProbandCommentInitializer getProbandCommentInitializer() {
		if (probandCommentInitializer == null) {
			probandCommentInitializer = context.getBean(ProbandCommentInitializer.class);
			probandCommentInitializer.setJobOutput(getJobOutput());
		}
		return probandCommentInitializer;
	}

	private ProbandNameNormalizedInitializer getProbandNameNormalizedInitializer() {
		if (probandNameNormalizedInitializer == null) {
			probandNameNormalizedInitializer = context.getBean(ProbandNameNormalizedInitializer.class);
			probandNameNormalizedInitializer.setJobOutput(getJobOutput());
		}
		return probandNameNormalizedInitializer;
	}

	private CryptoVersionUpgrader getCryptoVersionUpgrader() {
		if (cryptoVersionUpgrader == null) {
			cryptoVersionUpgrader = context.getBean(CryptoVersionUpgrader.class);
			cryptoVersionUpgrader.setJobOutput(getJobOutput());
		}
		return cryptoVersionUpgrader;
	}

	private EncryptedStringHashReindexLauncher getEncryptedStringHashReindexLauncher() {
		if (encryptedStringHashReindexLauncher == null) {
			encryptedStringHashReindexLauncher = context.getBean(EncryptedStringHashReindexLauncher.class);
			encryptedStringHashReindexLauncher.setJobOutput(getJobOutput());
		}
		return encryptedStringHashReindexLauncher;
	}

	private PersonNameNormalizedInitializer getPersonNameNormalizedInitializer() {
		if (personNameNormalizedInitializer == null) {
			personNameNormalizedInitializer = context.getBean(PersonNameNormalizedInitializer.class);
			personNameNormalizedInitializer.setJobOutput(getJobOutput());
		}
		return personNameNormalizedInitializer;
	}

	private OrganisationNameNormalizedInitializer getOrganisationNameNormalizedInitializer() {
		if (organisationNameNormalizedInitializer == null) {
			organisationNameNormalizedInitializer = context.getBean(OrganisationNameNormalizedInitializer.class);
			organisationNameNormalizedInitializer.setJobOutput(getJobOutput());
		}
		return organisationNameNormalizedInitializer;
	}

	private ProbandAddressProvinceInitializer getProbandAddressProvinceInitializer() {
		if (probandAddressProvinceInitializer == null) {
			probandAddressProvinceInitializer = context.getBean(ProbandAddressProvinceInitializer.class);
			probandAddressProvinceInitializer.setJobOutput(getJobOutput());
		}
		return probandAddressProvinceInitializer;
	}

	private ProbandImageInitializer getProbandImageInitializer() {
		if (probandImageInitializer == null) {
			probandImageInitializer = context.getBean(ProbandImageInitializer.class);
			probandImageInitializer.setJobOutput(getJobOutput());
		}
		return probandImageInitializer;
	}

	private ProbandListStatusEntryReasonDecryptInitializer getProbandListStatusEntryReasonDecryptInitializer() {
		if (probandListStatusEntryReasonDecryptInitializer == null) {
			probandListStatusEntryReasonDecryptInitializer = context.getBean(ProbandListStatusEntryReasonDecryptInitializer.class);
			probandListStatusEntryReasonDecryptInitializer.setJobOutput(getJobOutput());
		}
		return probandListStatusEntryReasonDecryptInitializer;
	}

	private ProductionDataProvider getProductionDataProvider() throws InstantiationException, IllegalAccessException, ClassNotFoundException {
		if (productionDataProvider == null) {
			String className = ExecSettings.getString(ExecSettingCodes.DATA_PROVIDER_CLASS, ExecDefaultSettings.DATA_PROVIDER_CLASS);
			if (CommonUtil.isEmptyString(className)) {
				productionDataProvider = context.getBean(ProductionDataProvider.class);
			} else {
				productionDataProvider = (ProductionDataProvider) Compile
						.loadClass(className, ExecSettings.getStringList(ExecSettingCodes.DATA_PROVIDER_SOURCE_FILES, ExecDefaultSettings.DATA_PROVIDER_SOURCE_FILES))
						.newInstance();
			}
			productionDataProvider.setJobOutput(getJobOutput());
		}
		return productionDataProvider;
	}

	private ServiceMethods getServiceMethods() {
		if (serviceMethods == null) {
			serviceMethods = context.getBean(ServiceMethods.class);
			serviceMethods.setJobOutput(getJobOutput());
		}
		return serviceMethods;
	}

	private XlsExporter getXlsExporter() {
		if (xlsExporter == null) {
			xlsExporter = context.getBean(XlsExporter.class);
			xlsExporter.setJobOutput(getJobOutput());
		}
		return xlsExporter;
	}

	private XlsImporter getXlsImporter() {
		if (xlsImporter == null) {
			xlsImporter = context.getBean(XlsImporter.class);
			xlsImporter.setJobOutput(getJobOutput());
		}
		return xlsImporter;
	}

	private void initContext() {
		if (context == null) {
			context = new ClassPathXmlApplicationContext(new String[] { "/applicationContext-exec.xml" });
		}
	}

	private boolean testForced(CommandLine line, String promptMsg) {
		if (!line.hasOption(DBToolOptions.FORCE_OPT)) {
			if (ExecUtil.confirmationPrompt(promptMsg)) {
				return true;
			}
		} else {
			getJobOutput().println(promptMsg + " (force option applied)");
			return true;
		}
		return false;
	}

	private boolean testOverwriteFile(CommandLine line, String fileName) {
		java.io.File file = new java.io.File(fileName);
		if (file.exists() && !testForced(line, fileName + " exists and will be overwritten!")) {
			return false;
		}
		return true;
	}

	// a setup export with sketch background images is written as zip archive (see XlsArchive) instead:
	private boolean testOverwriteSetupFile(CommandLine line, String fileName) {
		return testOverwriteFile(line, fileName) && testOverwriteFile(line, XlsArchive.getZipFileName(fileName));
	}
}
