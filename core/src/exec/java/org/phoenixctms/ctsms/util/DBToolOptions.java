package org.phoenixctms.ctsms.util;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;

import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionBuilder;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;

public final class DBToolOptions {

	private enum LockId {

		DEFAULT_LOCK_ID("dbtool"),
		// department password changes one at a time, so the secret of the last change is the one stored:
		DEPARTMENT_PASSWORD_LOCK_ID("dbtool.departmentpassword"),
		// per user: the notifications of each department are a site job of its own
		NOTIFICATION_LOCK_ID("dbtool.notification.{0}"),
		MASS_MAIL_LOCK_ID("dbtool.massmail.{0}"),
		VALIDATE_ECRF_LOCK_ID("dbtool.validateecrf.{0}"),
		// one lock per schedule, so e.g. a long daily run does not make the weekly run that starts a minute later fail:
		JOB_LOCK_ID("dbtool.job.{0}"),
		WEEKLY_JOB_LOCK_ID("dbtool.weeklyjob.{0}"),
		MONTHLY_JOB_LOCK_ID("dbtool.monthlyjob.{0}"),
		// frequent jobs (e.g. sending mass mails every few minutes) do not wait for a long daily/weekly/monthly run:
		FREQUENT_JOB_LOCK_ID("dbtool.frequentjob.{0}");

		private final String fileNamePrefix;

		private LockId(final String fileNamePrefix) {
			this.fileNamePrefix = fileNamePrefix;
		}

		@Override
		public String toString() {
			return fileNamePrefix;
		}
	}

	public static final String VARIABLE_PERIOD_OPT = "vp";
	public static final String PROBAND_LIST_STATUS_LOG_LEVEL_OPT = "ll";
	public static final String VARIABLE_PERIOD_EXPLICIT_DAYS_OPT = "ed";
	public static final String ENCODING_OPT = "e";
	public static final String FORCE_OPT = "f";
	public static final String DEPARTMENT_L10N_KEY_OPT = "dlk";
	public static final String DEPARTMENT_PASSWORD_OPT = "dp";
	public static final String OLD_DEPARTMENT_PASSWORD_OPT = "odp";
	public static final String NEW_DEPARTMENT_PASSWORD_OPT = "ndp";
	public static final String DEPARTMENT_PASSWORD_SECRET_OPT = "dps";
	public static final String USERNAME_OPT = "u";
	public static final String PASSWORD_OPT = "p";
	public static final String AUTH_OPT = "auth";
	public static final String AUTH_SECRET_OPT = "as";
	public static final String AUTH_SECRETS_OPT = "asd";
	public static final String ID_OPT = "id";
	public static final String JOB_ID_OPT = "jid";
	public static final String LIMIT_OPT = "l";
	public static final String FLUSH_REVISION_OPT = "fr";
	public static final String EMAIL_RECIPIENTS_OPT = "er";
	public static final String EMAIL_RECIPIENTS_IF_COUNT_GT_ZERO_OPT = "ericgtz";
	public static final String PROPERTIES_FILE_OPT = "pf";
	public static final String HELP_OPT = "h";
	public static final String PERMISSION_PROFILES_OPT = "pp";
	public static final String ALPHA_ID_REVISION_OPT = "air";
	public static final String ASP_REVISION_OPT = "ar";
	public static final String ICD_SYSTEMATICS_REVISION_OPT = "isr";
	public static final String SYSTEMATICS_LANG_OPT = "sl";
	public static final String OPS_CODE_REVISION_OPT = "ocr";
	public static final String OPS_SYSTEMATICS_REVISION_OPT = "osr";
	public static final String USER_LANG_OPT = "ul";
	public static final String IMPORT_MIME_INVENTORY_OPT = "imi";
	public static final String IMPORT_MIME_STAFF_OPT = "ims";
	public static final String IMPORT_MIME_COURSE_OPT = "imc";
	public static final String IMPORT_MIME_TRIAL_OPT = "imt";
	public static final String IMPORT_MIME_PROBAND_OPT = "imp";
	public static final String IMPORT_MIME_MASS_MAIL_OPT = "immm";
	public static final String IMPORT_MIME_DEPARTMENT_OPT = "imd";
	public static final String IMPORT_MIME_INPUT_FIELD_IMAGE_OPT = "imifi";
	public static final String IMPORT_MIME_INPUT_FIELD_VALUE_FILE_OPT = "imifv";
	public static final String IMPORT_MIME_STAFF_IMAGE_OPT = "imsi";
	public static final String IMPORT_MIME_PROBAND_IMAGE_OPT = "impi";
	public static final String IMPORT_MIME_JOB_FILE_OPT = "imjf";
	public static final String IMPORT_MIME_COURSE_CERTIFICATE_OPT = "imcc";
	public static final String IMPORT_ZIP_OPT = "iz";
	public static final String IMPORT_STREET_OPT = "is";
	public static final String IMPORT_TITLE_OPT = "it";
	public static final String IMPORT_COUNTRY_OPT = "ic";
	public static final String IMPORT_BANK_OPT = "ib";
	public static final String DELETE_MISSING_OPT = "dm";
	public static final String DELETE_ORPHANED_OPT = "do";
	public static final String SCAN_ORPHANED_OPT = "so";
	public static final String SCAN_MISSING_OPT = "sm";
	public static final String INIT_OPT = "i";
	public static final String IMPORT_CRITERION_PROPERTIES_OPT = "icp";
	public static final String CHANGE_DEPARTMENT_PASSWORD_INTERACTIVE_OPT = "cdpi";
	public static final String CREATE_DEPARTMENT_INTERACTIVE_OPT = "cdi";
	public static final String CREATE_USER_INTERACTIVE_OPT = "cui";
	public static final String CHANGE_DEPARTMENT_PASSWORD_OPT = "cdp";
	public static final String CHANGE_DEPARTMENT_PASSWORD_USER_OPT = "cdpu";
	public static final String CREATE_DEPARTMENT_OPT = "cd";
	public static final String CREATE_USER_OPT = "cu";
	public static final String UPDATE_PROBAND_DEPARTMENT_OPT = "upd";
	public static final String LOAD_DEMO_DATA_OPT = "ldd";
	public static final String IMPORT_INVENTORY_DOCUMENT_FILES_OPT = "iidf";
	public static final String IMPORT_STAFF_DOCUMENT_FILES_OPT = "isdf";
	public static final String IMPORT_COURSE_DOCUMENT_FILES_OPT = "icdf";
	public static final String IMPORT_TRIAL_DOCUMENT_FILES_OPT = "itdf";
	public static final String IMPORT_PROBAND_DOCUMENT_FILES_OPT = "ipdf";
	public static final String IMPORT_MASS_MAIL_DOCUMENT_FILES_OPT = "immdf";
	public static final String IMPORT_DEPARTMENT_DOCUMENT_FILES_OPT = "iddf";
	public static final String REMOVE_INVENTORY_DOCUMENT_FILES_OPT = "ridf";
	public static final String REMOVE_STAFF_DOCUMENT_FILES_OPT = "rsdf";
	public static final String REMOVE_COURSE_DOCUMENT_FILES_OPT = "rcdf";
	public static final String REMOVE_TRIAL_DOCUMENT_FILES_OPT = "rtdf";
	public static final String REMOVE_PROBAND_DOCUMENT_FILES_OPT = "rpdf";
	public static final String REMOVE_MASS_MAIL_DOCUMENT_FILES_OPT = "rmmdf";
	public static final String REMOVE_DEPARTMENT_DOCUMENT_FILES_OPT = "rddf";
	public static final String PREPARE_NOTIFICATIONS_OPT = "pn";
	public static final String SEND_NOTIFICATIONS_OPT = "sn";
	public static final String SEND_MASS_MAILS_OPT = "smm";
	public static final String PREPARE_MASS_MAIL_RECIPIENTS_OPT = "pmmr";
	public static final String REMOVE_PROBANDS_OPT = "rp";
	public static final String DELETE_INVENTORY_OPT = "idi";
	public static final String PERFORM_INVENTORY_DEFERRED_DELETE_OPT = "pdidi";
	public static final String DELETE_STAFF_OPT = "sds";
	public static final String PERFORM_STAFF_DEFERRED_DELETE_OPT = "pdsds";
	public static final String DELETE_COURSE_OPT = "cdc";
	public static final String PERFORM_COURSE_DEFERRED_DELETE_OPT = "pdcdc";
	public static final String DELETE_TRIAL_OPT = "tdt";
	public static final String PERFORM_TRIAL_DEFERRED_DELETE_OPT = "pdtdt";
	public static final String DELETE_INQUIRY_OPT = "tdi";
	public static final String PERFORM_INQUIRY_DEFERRED_DELETE_OPT = "pdtdi";
	public static final String DELETE_ECRF_OPT = "tde";
	public static final String PERFORM_ECRF_DEFERRED_DELETE_OPT = "pdtde";
	public static final String DELETE_ECRF_FIELD_OPT = "tdef";
	public static final String PERFORM_ECRF_FIELD_DEFERRED_DELETE_OPT = "pdtdef";
	public static final String DELETE_PROBAND_OPT = "pdp";
	public static final String PERFORM_PROBAND_DEFERRED_DELETE_OPT = "pdpdp";
	public static final String DELETE_MASS_MAIL_OPT = "mmdmm";
	public static final String PERFORM_MASS_MAIL_DEFERRED_DELETE_OPT = "pdmmdmm";
	public static final String DELETE_USER_OPT = "udu";
	public static final String PERFORM_USER_DEFERRED_DELETE_OPT = "pdudu";
	public static final String DELETE_INPUT_FIELD_OPT = "ifdif";
	public static final String PERFORM_INPUT_FIELD_DEFERRED_DELETE_OPT = "pdifdif";
	public static final String DELETE_SELECTION_SET_VALUE_OPT = "ifdssv";
	public static final String PERFORM_SELECTION_SET_VALUE_DEFERRED_DELETE_OPT = "pdifdssv";
	public static final String DELETE_INPUT_FIELD_UNIT_OPT = "ifud";
	public static final String PERFORM_INPUT_FIELD_UNIT_DEFERRED_DELETE_OPT = "pdifud";
	public static final String DELETE_CRITERIA_OPT = "sdc";
	public static final String PERFORM_CRITERIA_DEFERRED_DELETE_OPT = "pdsdc";
	public static final String SCAN_ALL_DEFERRED_DELETE_OPT = "sda";
	public static final String PERFORM_ALL_DEFERRED_DELETE_OPT = "pda";
	public static final String IMPORT_PERMISSION_DEFINITIONS_OPT = "ipd";
	public static final String PATCH_USER_IDENTITY_DEPARTMENT_PERMISSION_OPT = "puidp";
	public static final String EXPORT_PERMISSION_DEFINITION_TEMPLATE_OPT = "epdt";
	public static final String EXPORT_PERMISSION_DEFINITIONS_OPT = "epd";
	public final static String INITIALIZE_PROBAND_IMAGE_FIELDS_OPT = "ipif";
	public final static String INITIALIZE_DECRYPTED_TRIAL_DOCUMENT_FILES_OPT = "idtdf";
	public final static String INITIALIZE_DECRYPTED_PROBAND_LIST_STATUS_REASONS_OPT = "idplsr";
	public final static String INITIALIZE_PROBAND_COMMENT_FIELDS_OPT = "ipcf";
	public final static String INITIALIZE_PROBAND_NAME_NORMALIZED_FIELDS_OPT = "ipnnf";
	public final static String REINDEX_ENCRYPTED_STRING_HASHES_OPT = "resh";
	public final static String UPGRADE_CRYPTO_VERSION_OPT = "ucv";
	public final static String VERIFY_SIGNATURES_OPT = "vs";
	public final static String REMOVE_CHANGED_SIGNATURES_OPT = "rcs";
	public final static String INITIALIZE_STAFF_NAME_NORMALIZED_FIELDS_OPT = "isnnf";
	public final static String INITIALIZE_ORGANISATION_NAME_NORMALIZED_FIELDS_OPT = "ionnf";
	public final static String INITIALIZE_JOURNAL_SYSTEM_MESSAGE_CODE_OPT = "ijsmc";
	public final static String INITIALIZE_PROBAND_ADDRESS_PROVINCE_FIELDS_OPT = "ipapf";
	public static final String IMPORT_ALPHA_IDS_OPT = "iai";
	public static final String IMPORT_ICD_SYSTEMATICS_OPT = "iis";
	public static final String IMPORT_OPS_CODES_OPT = "ioc";
	public static final String IMPORT_OPS_SYSTEMATICS_OPT = "ios";
	public static final String PURGE_INVENTORY_JOURNAL = "pij";
	public static final String PURGE_STAFF_JOURNAL = "psj";
	public static final String PURGE_COURSE_JOURNAL = "pcj";
	public static final String PURGE_TRIAL_JOURNAL = "ptj";
	public static final String PURGE_PROBAND_JOURNAL = "ppj";
	public static final String PURGE_INPUT_FIELD_JOURNAL = "pifj";
	public static final String PURGE_USER_JOURNAL = "puj";
	public static final String PURGE_CRITERIA_JOURNAL = "pscj";
	public static final String PURGE_MASS_MAIL_JOURNAL = "pmmj";
	public static final String EXPORT_CRITERIA_RESULT_OPT = "ecr";
	public static final String EXPORT_PROBAND_LIST_OPT = "epl";
	public static final String EXPORT_CRITERIA_COURSE_PARTICIPANT_LISTS_OPT = "eccpl";
	public static final String EXPORT_CRITERIA_CVS_OPT = "eccv";
	public static final String EXPORT_CRITERIA_PROBAND_LETTERS_OPT = "ecpl";
	public static final String EXPORT_ECRF_PDFS_OPT = "eep";
	public static final String EXPORT_DONE_ECRF_PDFS_OPT = "edep";
	public static final String EXPORT_AUDIT_TRAIL_OPT = "eat";
	public static final String IMPORT_INPUT_FIELDS_OPT = "iif";
	public static final String EXPORT_INPUT_FIELD_OPT = "eif";
	public static final String EXPORT_ECRFS_OPT = "ee";
	public static final String IMPORT_ECRFS_OPT = "ie";
	public static final String EXPORT_INQUIRIES_OPT = "eiq";
	public static final String IMPORT_INQUIRIES_OPT = "iiq";
	public static final String EXPORT_PROBAND_LIST_ENTRY_TAGS_OPT = "eplet";
	public static final String IMPORT_PROBAND_LIST_ENTRY_TAGS_OPT = "iplet";
	public static final String IMPORT_ASPS_OPT = "ia";
	public static final String VALIDATE_PENDING_ECRFS_OPT = "vpe";
	public static final String IMPORT_RANDOMIZATION_LISTS_OPT = "irl";
	public static final String EXPORT_RANDOMIZATION_LISTS_OPT = "erl";
	public static final String EXPORT_INVENTORY_JOURNAL_OPT = "eij";
	public static final String EXPORT_STAFF_JOURNAL_OPT = "esj";
	public static final String EXPORT_COURSE_JOURNAL_OPT = "ecj";
	public static final String EXPORT_TRIAL_JOURNAL_OPT = "etj";
	public static final String EXPORT_ECRF_JOURNAL_OPT = "eej";
	public static final String EXPORT_PROBAND_JOURNAL_OPT = "epj";
	public static final String EXPORT_INPUT_FIELD_JOURNAL_OPT = "eifj";
	public static final String EXPORT_MASS_MAIL_JOURNAL_OPT = "emmj";
	public static final String EXPORT_USER_JOURNAL_OPT = "euj";
	public static final String EXPORT_CRITERIA_JOURNAL_OPT = "escj";
	public static final String EXPORT_PROBAND_INVENTORY_BOOKINGS_OPT = "epib";
	public static final String EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OPT = "evsa";
	public static final String RUN_FREQUENT_JOBS_OPT = "rfj";
	public static final String RUN_DAILY_JOBS_OPT = "rdj";
	public static final String RUN_WEEKLY_JOBS_OPT = "rwj";
	public static final String RUN_MONTHLY_JOBS_OPT = "rmj";
	public static final String CREATE_ANNOUNCEMENT_OPT = "ca";
	public static final String HIDE_ANNOUNCEMENTS_OPT = "ha";
	public static final String LIST_ANNOUNCEMENTS_OPT = "la";
	public static final String SET_SECRET_OPT = "ss";
	public static final String DELETE_SECRET_OPT = "ds";
	public static final String LIST_SECRETS_OPT = "lsc";
	public static final String CREATE_JWT_SECRET_OPT = "cjwt";
	// the secret the account creator (bulk-processor) reads the department password from:
	public static final String DEFAULT_DEPARTMENT_PASSWORD_SECRET = "departments/<department l10n key>";
	private static final String DEPARTMENT_PASSWORD_SECRET_HELP = "; then stores the new password in the secret given by -" + DEPARTMENT_PASSWORD_SECRET_OPT
			+ " (created if missing), without -" + DEPARTMENT_PASSWORD_SECRET_OPT + " in " + DEFAULT_DEPARTMENT_PASSWORD_SECRET + " if that exists";
	private final static HashMap<String, Option> taskOptionMap = new HashMap<String, Option>();
	private final static HashMap<String, Option> optionalOptionMap = new HashMap<String, Option>();
	private final static HashMap<String, LinkedHashSet<LockId>> taskLockIdsMap = new HashMap<String, LinkedHashSet<LockId>>();
	public final static Options options = new Options();
	static {
		OptionGroup tasks = new OptionGroup();
		tasks.addOption(registerTaskOption(INIT_OPT, "init", "initialize db by insertig required setup records", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_CRITERION_PROPERTIES_OPT, "import_criterion_properties", "import criterion properties tables", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(SCAN_MISSING_OPT, "scan_missing", "scan for missing external files", 0));
		tasks.addOption(registerTaskOption(SCAN_ORPHANED_OPT, "scan_orphaned", "scan for orphaned external files", 0));
		tasks.addOption(registerTaskOption(DELETE_MISSING_OPT, "delete_missing", "scan for missing external files and delete references from DB", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(DELETE_ORPHANED_OPT, "delete_orphaned", "scan for orphaned external files and delete them", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_BANK_OPT, "import_bank", "import bank identifications from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_COUNTRY_OPT, "import_country", "import country names from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_TITLE_OPT, "import_title", "import titles from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_STREET_OPT, "import_street", "import street names from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_ZIP_OPT, "import_zip", "import zip codes from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_INVENTORY_OPT, "import_mime_inventory", "import inventory file mime types from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_STAFF_OPT, "import_mime_staff", "import staff file mime types from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_COURSE_OPT, "import_mime_course", "import course file mime types from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_TRIAL_OPT, "import_mime_trial", "import trial file mime types from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_PROBAND_OPT, "import_mime_proband", "import proband file mime types from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_MASS_MAIL_OPT, "import_mime_mass_mail", "import mass mail file mime types from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_DEPARTMENT_OPT, "import_mime_department", "import department file mime types from csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_INPUT_FIELD_IMAGE_OPT, "import_mime_input_field_image", "import input field image file mime types from csv/text file", 1,
				LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_INPUT_FIELD_VALUE_FILE_OPT, "import_mime_input_field_value_file", "import input field value file mime types from csv/text file", 1,
				LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_STAFF_IMAGE_OPT, "import_mime_staff_image", "import input staff image file mime types from csv/text file", 1,
				LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_PROBAND_IMAGE_OPT, "import_mime_input_field_image", "import proband image file mime types from csv/text file", 1,
				LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_MIME_JOB_FILE_OPT, "import_mime_job_file", "import job data file mime types from csv/text file", 1,
				LockId.DEFAULT_LOCK_ID));
		tasks.addOption(
				registerTaskOption(IMPORT_MIME_COURSE_CERTIFICATE_OPT, "import_mime_course_certificate_file", "import course certificate file mime types from csv/text file", 1,
						LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(HELP_OPT, "help", "print help", 0));
		tasks.addOption(registerTaskOption(CHANGE_DEPARTMENT_PASSWORD_INTERACTIVE_OPT, "change_department_password_interactive",
				"change department password (interactive)" + DEPARTMENT_PASSWORD_SECRET_HELP, 0, LockId.DEPARTMENT_PASSWORD_LOCK_ID));
		tasks.addOption(registerTaskOption(CREATE_DEPARTMENT_INTERACTIVE_OPT, "create_department_interactive", "create new department (interactive)", 0));
		tasks.addOption(registerTaskOption(CREATE_USER_INTERACTIVE_OPT, "create_user_interactive", "create new user (interactive)", 0));
		tasks.addOption(registerTaskOption(CHANGE_DEPARTMENT_PASSWORD_OPT, "change_department_password",
				"change the password of the department given by -" + DEPARTMENT_L10N_KEY_OPT + " (-" + OLD_DEPARTMENT_PASSWORD_OPT + "/-" + NEW_DEPARTMENT_PASSWORD_OPT
						+ " are prompted if not given)" + DEPARTMENT_PASSWORD_SECRET_HELP,
				0, LockId.DEPARTMENT_PASSWORD_LOCK_ID));
		tasks.addOption(registerTaskOption(CHANGE_DEPARTMENT_PASSWORD_USER_OPT, "change_department_password_user",
				"change department password (user authentication, -" + NEW_DEPARTMENT_PASSWORD_OPT + " is prompted if not given)" + DEPARTMENT_PASSWORD_SECRET_HELP, 0,
				LockId.DEFAULT_LOCK_ID, LockId.DEPARTMENT_PASSWORD_LOCK_ID));
		tasks.addOption(registerTaskOption(CREATE_DEPARTMENT_OPT, "create_department", "create new department", 0));
		tasks.addOption(registerTaskOption(CREATE_USER_OPT, "create_user", "create new user", 0));
		tasks.addOption(registerTaskOption(UPDATE_PROBAND_DEPARTMENT_OPT, "update_proband_department", "migrate a proband to another department", 0));
		tasks.addOption(registerTaskOption(LOAD_DEMO_DATA_OPT, "load_demo_data", "load db with demo data records", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_INVENTORY_DOCUMENT_FILES_OPT, "import_inventory_document_files", "import documents and files for an inventory entity", 1));
		tasks.addOption(registerTaskOption(IMPORT_STAFF_DOCUMENT_FILES_OPT, "import_staff_documents_files", "import documents and files for a staff entity", 1));
		tasks.addOption(registerTaskOption(IMPORT_COURSE_DOCUMENT_FILES_OPT, "import_course_documents_files", "import documents and files for a course entity", 1));
		tasks.addOption(registerTaskOption(IMPORT_TRIAL_DOCUMENT_FILES_OPT, "import_trial_documents_files", "import documents and files for a trial entity", 1));
		tasks.addOption(registerTaskOption(IMPORT_PROBAND_DOCUMENT_FILES_OPT, "import_proband_documents_files", "import documents and files for a proband entity", 1));
		tasks.addOption(registerTaskOption(IMPORT_MASS_MAIL_DOCUMENT_FILES_OPT, "import_mass_mail_documents_files", "import documents and files for a mass mail entity", 1));
		tasks.addOption(registerTaskOption(IMPORT_DEPARTMENT_DOCUMENT_FILES_OPT, "import_department_documents_files", "import documents and files for a department entity", 1));
		tasks.addOption(registerTaskOption(REMOVE_INVENTORY_DOCUMENT_FILES_OPT, "remove_inventory_documents_files", "remove all files of an inventory entity", 0));
		tasks.addOption(registerTaskOption(REMOVE_STAFF_DOCUMENT_FILES_OPT, "remove_staff_documents_files", "remove all files of a staff entity", 0));
		tasks.addOption(registerTaskOption(REMOVE_COURSE_DOCUMENT_FILES_OPT, "remove_course_documents_files", "remove all files of a course entity", 0));
		tasks.addOption(registerTaskOption(REMOVE_TRIAL_DOCUMENT_FILES_OPT, "remove_trial_documents_files", "remove all files of a trial entity", 0));
		tasks.addOption(registerTaskOption(REMOVE_PROBAND_DOCUMENT_FILES_OPT, "remove_proband_documents_files", "remove all files of a proband entity", 0));
		tasks.addOption(registerTaskOption(REMOVE_MASS_MAIL_DOCUMENT_FILES_OPT, "remove_mass_mail_documents_files", "remove all files of a mass mail entity", 0));
		tasks.addOption(registerTaskOption(REMOVE_DEPARTMENT_DOCUMENT_FILES_OPT, "remove_department_documents_files", "remove all files of a department entity", 0));
		tasks.addOption(registerTaskOption(PREPARE_NOTIFICATIONS_OPT, "prepare_notifications", "prepare notifications", 0, LockId.NOTIFICATION_LOCK_ID));
		tasks.addOption(registerTaskOption(SEND_NOTIFICATIONS_OPT, "send_notifications", "send notifications", 0, LockId.NOTIFICATION_LOCK_ID));
		tasks.addOption(registerTaskOption(SEND_MASS_MAILS_OPT, "send_mass_mails", "send mass mails", 0, LockId.MASS_MAIL_LOCK_ID));
		tasks.addOption(registerTaskOption(PREPARE_MASS_MAIL_RECIPIENTS_OPT, "prepare_mass_mail_recipients", "prepare mass mail recipients", 0, LockId.MASS_MAIL_LOCK_ID));
		tasks.addOption(registerTaskOption(RUN_FREQUENT_JOBS_OPT, "run_frequent_jobs", "execute frequent jobs (every few minutes)", 0, LockId.FREQUENT_JOB_LOCK_ID));
		tasks.addOption(registerTaskOption(RUN_DAILY_JOBS_OPT, "rund_daily_jobs", "execute daily jobs", 0, LockId.JOB_LOCK_ID));
		tasks.addOption(registerTaskOption(RUN_WEEKLY_JOBS_OPT, "rund_weekly_jobs", "execute weekly jobs", 0, LockId.WEEKLY_JOB_LOCK_ID));
		tasks.addOption(registerTaskOption(RUN_MONTHLY_JOBS_OPT, "rund_monthly_jobs", "execute monthly jobs", 0, LockId.MONTHLY_JOB_LOCK_ID));
		tasks.addOption(registerTaskOption(REMOVE_PROBANDS_OPT, "remove_probands", "remove probands pending for auto-delete", 0));
		tasks.addOption(registerTaskOption(DELETE_INVENTORY_OPT, "delete_inventory", "delete inventory", 0));
		tasks.addOption(registerTaskOption(PERFORM_INVENTORY_DEFERRED_DELETE_OPT, "perform_deferred_delete_inventory", "perform deferred delete of inventory items", 0));
		tasks.addOption(registerTaskOption(DELETE_STAFF_OPT, "delete_staff", "delete staff", 0));
		tasks.addOption(registerTaskOption(PERFORM_STAFF_DEFERRED_DELETE_OPT, "perform_deferred_delete_staff", "perform deferred delete of staff items", 0));
		tasks.addOption(registerTaskOption(DELETE_COURSE_OPT, "delete_course", "delete course", 0));
		tasks.addOption(registerTaskOption(PERFORM_COURSE_DEFERRED_DELETE_OPT, "perform_deferred_delete_course", "perform deferred delete of course items", 0));
		tasks.addOption(registerTaskOption(DELETE_TRIAL_OPT, "delete_trial", "delete trial", 0));
		tasks.addOption(registerTaskOption(PERFORM_TRIAL_DEFERRED_DELETE_OPT, "perform_deferred_delete_trial", "perform deferred delete of trial items", 0));
		tasks.addOption(registerTaskOption(DELETE_INQUIRY_OPT, "delete_inquiry", "delete inquiry", 0));
		tasks.addOption(registerTaskOption(PERFORM_INQUIRY_DEFERRED_DELETE_OPT, "perform_deferred_delete_inquiry", "perform deferred delete of inquiry items", 0));
		tasks.addOption(registerTaskOption(DELETE_ECRF_OPT, "delete_ecrf", "delete eCRF", 0));
		tasks.addOption(registerTaskOption(PERFORM_ECRF_DEFERRED_DELETE_OPT, "perform_deferred_delete_ecrf", "perform deferred delete of eCRF items", 0));
		tasks.addOption(registerTaskOption(DELETE_ECRF_FIELD_OPT, "delete_ecrf_field", "delete eCRF field", 0));
		tasks.addOption(registerTaskOption(PERFORM_ECRF_FIELD_DEFERRED_DELETE_OPT, "perform_deferred_delete_ecrf_field", "perform deferred delete of eCRF field items", 0));
		tasks.addOption(registerTaskOption(DELETE_PROBAND_OPT, "delete_proband", "delete proband", 0));
		tasks.addOption(registerTaskOption(PERFORM_PROBAND_DEFERRED_DELETE_OPT, "perform_deferred_delete_proband", "perform deferred delete of proband items", 0));
		tasks.addOption(registerTaskOption(DELETE_MASS_MAIL_OPT, "delete_mass_mail", "delete mass mail", 0));
		tasks.addOption(
				registerTaskOption(PERFORM_MASS_MAIL_DEFERRED_DELETE_OPT, "perform_deferred_delete_mass_mail", "perform deferred delete of mass mail items", 0));
		tasks.addOption(registerTaskOption(DELETE_USER_OPT, "delete_user", "delete user", 0));
		tasks.addOption(registerTaskOption(PERFORM_USER_DEFERRED_DELETE_OPT, "perform_deferred_delete_user", "perform deferred delete of user items", 0));
		tasks.addOption(registerTaskOption(DELETE_INPUT_FIELD_OPT, "delete_input_field", "delete input field", 0));
		tasks.addOption(registerTaskOption(PERFORM_INPUT_FIELD_DEFERRED_DELETE_OPT, "perform_deferred_delete_input_field", "perform deferred delete of input field items", 0));
		tasks.addOption(registerTaskOption(DELETE_SELECTION_SET_VALUE_OPT, "delete_selection_set_value", "delete selection set value", 0));
		tasks.addOption(registerTaskOption(PERFORM_SELECTION_SET_VALUE_DEFERRED_DELETE_OPT, "perform_deferred_delete_selection_set_value",
				"perform deferred delete of selection set value items", 0));
		tasks.addOption(registerTaskOption(DELETE_INPUT_FIELD_UNIT_OPT, "delete_input_field_unit", "delete input field unit", 0));
		tasks.addOption(registerTaskOption(PERFORM_INPUT_FIELD_UNIT_DEFERRED_DELETE_OPT, "perform_deferred_delete_input_field_unit",
				"perform deferred delete of input field unit items", 0));
		tasks.addOption(registerTaskOption(DELETE_CRITERIA_OPT, "delete_criteria", "delete criteria", 0));
		tasks.addOption(registerTaskOption(PERFORM_CRITERIA_DEFERRED_DELETE_OPT, "perform_deferred_delete_criteria", "perform deferred delete of criteria items", 0));
		tasks.addOption(registerTaskOption(SCAN_ALL_DEFERRED_DELETE_OPT, "scan_deferred_delete_all", "scan deferred delete of all entity items", 0));
		tasks.addOption(registerTaskOption(PERFORM_ALL_DEFERRED_DELETE_OPT, "perform_deferred_delete_all", "perform deferred delete of all items", 0));
		tasks.addOption(registerTaskOption(IMPORT_PERMISSION_DEFINITIONS_OPT, "import_permission_definitions", "import permission definitions from csv/text file", 1,
				LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(PATCH_USER_IDENTITY_DEPARTMENT_PERMISSION_OPT, "patch_user_identity_department_permissions",
				"(migration) import permission definitions from csv/text file, add the user identity department permission and export as csv/text file", 1,
				LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(EXPORT_PERMISSION_DEFINITION_TEMPLATE_OPT, "export_permission_definition_template",
				"export permission definition template as csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(EXPORT_PERMISSION_DEFINITIONS_OPT, "export_permission_definitions",
				"export permission definitions as csv/text file", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(INITIALIZE_PROBAND_IMAGE_FIELDS_OPT, "initialize_proband_image_fields", "(migration) initialize proband image fields", 0,
				LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(INITIALIZE_DECRYPTED_TRIAL_DOCUMENT_FILES_OPT, "initialize_decrypted_trial_documents_files",
				"(migration) initialize decrypted trial documents and files", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(INITIALIZE_DECRYPTED_PROBAND_LIST_STATUS_REASONS_OPT, "initialize_decrypted_proband_list_status_reasons",
				"(migration) initialize decrypted enrollment status 'reason'", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(
				registerTaskOption(INITIALIZE_PROBAND_COMMENT_FIELDS_OPT, "initialize_proband_comment_fields", "(migration) initialize proband comment fields", 0,
						LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(INITIALIZE_JOURNAL_SYSTEM_MESSAGE_CODE_OPT, "initialize_journal_system_message_codes",
				"(migration) initialize journal system message code fields",
				0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(INITIALIZE_PROBAND_ADDRESS_PROVINCE_FIELDS_OPT, "initialize_proband_address_province_fields",
				"(migration) initialize proband address province fields",
				0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(
				registerTaskOption(INITIALIZE_PROBAND_NAME_NORMALIZED_FIELDS_OPT, "initialize_proband_name_normalized_fields",
						"(migration) initialize proband normalized firstname, lastname, alias fields", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(
				registerTaskOption(REINDEX_ENCRYPTED_STRING_HASHES_OPT, "reindex_encrypted_string_hashes",
						"(migration) reindex encrypted string search hashes", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(
				registerTaskOption(UPGRADE_CRYPTO_VERSION_OPT, "upgrade_crypto_version",
						"(migration) store the department keys and passwords of all departments with the current key derivation, make new key pairs for the"
								+ " users, recreate the eCRF signatures of former versions (forms changed after they were signed are"
								+ " left, or their signatures removed with -" + REMOVE_CHANGED_SIGNATURES_OPT + "), remove the trial signatures of former versions, and store the encrypted"
								+ " values of the database with authenticated encryption and their search hashes with a keyed hash per column, and replace the"
								+ " JWTs of the credential secrets that are of the format of before (all other JWTs issued before end); the department"
								+ " passwords are read from the secrets " + DEFAULT_DEPARTMENT_PASSWORD_SECRET + ", departments without one are skipped. With -"
								+ DEPARTMENT_L10N_KEY_OPT + " only that department, its password from -" + DEPARTMENT_PASSWORD_OPT + " if given",
						0, LockId.DEFAULT_LOCK_ID, LockId.DEPARTMENT_PASSWORD_LOCK_ID));
		tasks.addOption(
				registerTaskOption(VERIFY_SIGNATURES_OPT, "verify_signatures",
						"verify the current signature of every eCRF form and trial, and list the ones -" + UPGRADE_CRYPTO_VERSION_OPT
								+ " would leave or cannot recreate; nothing is changed. The department passwords are read as for -" + UPGRADE_CRYPTO_VERSION_OPT,
						0));
		tasks.addOption(
				registerTaskOption(INITIALIZE_STAFF_NAME_NORMALIZED_FIELDS_OPT, "initialize_staff_name_normalized_fields",
						"(migration) initialize staff normalized firstname, lastname fields", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(
				registerTaskOption(INITIALIZE_ORGANISATION_NAME_NORMALIZED_FIELDS_OPT, "initialize_staff_organisation_name_normalized_fields",
						"(migration) initialize staff normalized organisation name fields", 0, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_ICD_SYSTEMATICS_OPT, "import_icd_systematics", "import icd systematics", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_ALPHA_IDS_OPT, "import_alpha_ids", "import alpha ids", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_OPS_SYSTEMATICS_OPT, "import_ops_systematics", "import ops systematics", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(IMPORT_OPS_CODES_OPT, "import_ops_codes", "import ops codes", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(PURGE_INVENTORY_JOURNAL, "purge_inventory_journal", "purge old inventory journal records", 0));
		tasks.addOption(registerTaskOption(PURGE_STAFF_JOURNAL, "purge_staff_journal", "purge old staff journal records", 0));
		tasks.addOption(registerTaskOption(PURGE_COURSE_JOURNAL, "purge_course_journal", "purge old course journal records", 0));
		tasks.addOption(registerTaskOption(PURGE_TRIAL_JOURNAL, "purge_trial_journal", "purge old trial journal records", 0));
		tasks.addOption(registerTaskOption(PURGE_PROBAND_JOURNAL, "purge_proband_journal", "purge old proband journal records", 0));
		tasks.addOption(registerTaskOption(PURGE_INPUT_FIELD_JOURNAL, "purge_input_field_journal", "purge old input field journal records", 0));
		tasks.addOption(registerTaskOption(PURGE_USER_JOURNAL, "purge_user_journal", "purge old user journal records", 0));
		tasks.addOption(registerTaskOption(PURGE_CRITERIA_JOURNAL, "purge_criteria_journal", "purge old criteria journal records", 0));
		tasks.addOption(registerTaskOption(PURGE_MASS_MAIL_JOURNAL, "purge_mass_mail_journal", "purge old mass mail journal records", 0));
		tasks.addOption(registerTaskOption(EXPORT_CRITERIA_RESULT_OPT, "export_criteria_result",
				"export search results", 1));
		tasks.addOption(registerTaskOption(EXPORT_PROBAND_LIST_OPT, "export_proband_list",
				"export a trial's proband list", 1));
		tasks.addOption(registerTaskOption(EXPORT_CRITERIA_COURSE_PARTICIPANT_LISTS_OPT, "export_criteria_course_participant_lists",
				"export course participant lists by criteria", 1));
		tasks.addOption(registerTaskOption(EXPORT_CRITERIA_CVS_OPT, "export_criteria_cvs",
				"export CVs by criteria", 1));
		tasks.addOption(registerTaskOption(EXPORT_CRITERIA_PROBAND_LETTERS_OPT, "export_criteria_proband_letters",
				"export proband letters by criteria", 1));
		tasks.addOption(registerTaskOption(EXPORT_ECRF_PDFS_OPT, "export_ecrf_pdfs",
				"export eCRFs by trial", 1));
		tasks.addOption(registerTaskOption(EXPORT_DONE_ECRF_PDFS_OPT, "export_done_ecrf_pdfs",
				"export done eCRFs by trial", 1));
		tasks.addOption(registerTaskOption(EXPORT_AUDIT_TRAIL_OPT, "export_audit_trail",
				"export eCRF audit trail", 1));
		tasks.addOption(registerTaskOption(IMPORT_INPUT_FIELDS_OPT, "import_input_fields",
				"import input fields and selection set values", 1));
		tasks.addOption(registerTaskOption(EXPORT_INPUT_FIELD_OPT, "export_input_field",
				"export input field and selection set values", 1));
		tasks.addOption(registerTaskOption(IMPORT_ECRFS_OPT, "import_ecrfs",
				"import eCRFs, eCRF fields, input fields and selection set values", 1));
		tasks.addOption(registerTaskOption(IMPORT_RANDOMIZATION_LISTS_OPT, "import_randomization_lists",
				"import (stratification) randomization lists (including blinded data)", 1));
		tasks.addOption(registerTaskOption(EXPORT_RANDOMIZATION_LISTS_OPT, "export_randomization_lists",
				"export (stratification) randomization lists of proband groups or selection set values", 1));
		tasks.addOption(registerTaskOption(EXPORT_ECRFS_OPT, "export_ecrfs",
				"export eCRFs, eCRF fields, input fields and selection set values", 1));
		tasks.addOption(registerTaskOption(IMPORT_INQUIRIES_OPT, "import_inquiries",
				"import inquiries, input fields and selection set values", 1));
		tasks.addOption(registerTaskOption(EXPORT_INQUIRIES_OPT, "export_inquiries",
				"export inquiries, input fields and selection set values", 1));
		tasks.addOption(registerTaskOption(IMPORT_PROBAND_LIST_ENTRY_TAGS_OPT, "import_proband_list_entry_tags",
				"import proband list attributes, input fields and selection set values", 1));
		tasks.addOption(registerTaskOption(EXPORT_PROBAND_LIST_ENTRY_TAGS_OPT, "export_proband_list_entry_tags",
				"export proband list attributes, input fields and selection set values", 1));
		tasks.addOption(registerTaskOption(IMPORT_ASPS_OPT, "import_asps",
				"import asp and substances", 1, LockId.DEFAULT_LOCK_ID));
		tasks.addOption(registerTaskOption(VALIDATE_PENDING_ECRFS_OPT, "validate_pending_ecrfs", "validate pending ecrfs", 0, LockId.VALIDATE_ECRF_LOCK_ID));
		tasks.addOption(registerTaskOption(EXPORT_INVENTORY_JOURNAL_OPT, "export_inventory_journal",
				"export inventory journal", 1));
		tasks.addOption(registerTaskOption(EXPORT_STAFF_JOURNAL_OPT, "export_staff_journal",
				"export staff journal", 1));
		tasks.addOption(registerTaskOption(EXPORT_COURSE_JOURNAL_OPT, "export_course_journal",
				"export course journal", 1));
		tasks.addOption(registerTaskOption(EXPORT_TRIAL_JOURNAL_OPT, "export_trial_journal",
				"export trial journal", 1));
		tasks.addOption(registerTaskOption(EXPORT_ECRF_JOURNAL_OPT, "export_ecrf_journal",
				"export ecrf journal of a trial", 1));
		tasks.addOption(registerTaskOption(EXPORT_PROBAND_JOURNAL_OPT, "export_proband_journal",
				"export proband journal", 1));
		tasks.addOption(registerTaskOption(EXPORT_INPUT_FIELD_JOURNAL_OPT, "export_input_field_journal",
				"export input field journal", 1));
		tasks.addOption(registerTaskOption(EXPORT_MASS_MAIL_JOURNAL_OPT, "export_mass_mail_journal",
				"export mass mail journal", 1));
		tasks.addOption(registerTaskOption(EXPORT_USER_JOURNAL_OPT, "export_user_journal",
				"export user journal", 1));
		tasks.addOption(registerTaskOption(EXPORT_CRITERIA_JOURNAL_OPT, "export_criteria_journal",
				"export criteria journal", 1));
		tasks.addOption(registerTaskOption(EXPORT_PROBAND_INVENTORY_BOOKINGS_OPT, "export_proband_inventory_bookings",
				"export proband inventory bookings of trials", 1));
		tasks.addOption(registerTaskOption(EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OPT, "export_visit_schedule_appointments",
				"export visit schedule appointments", 1));
		tasks.addOption(registerTaskOption(CREATE_ANNOUNCEMENT_OPT, "create_announcement",
				"create an announcement for the status bar of logged-in users, e.g. a planned downtime (the newest visible one is shown; max. 1024 characters, HTML allowed)", 1));
		tasks.addOption(registerTaskOption(HIDE_ANNOUNCEMENTS_OPT, "hide_announcements", "hide all visible announcements, or the one given by -" + ID_OPT, 0));
		tasks.addOption(registerTaskOption(LIST_ANNOUNCEMENTS_OPT, "list_announcements", "list all announcements", 0));
		tasks.addOption(registerTaskOption(SET_SECRET_OPT, "set_secret",
				"store a secret (password, API key) under the given name in the " + SecretStore.SECRETS_PATH_VARIABLE + " directory, the value is read from the console or stdin; settings refer to it with "
						+ SecretStore.SECRET_REFERENCE_PREFIX + "<name>",
				1));
		tasks.addOption(registerTaskOption(DELETE_SECRET_OPT, "delete_secret", "delete the secret with the given name", 1));
		tasks.addOption(registerTaskOption(LIST_SECRETS_OPT, "list_secrets", "list the names of the stored secrets", 0));
		tasks.addOption(registerTaskOption(CREATE_JWT_SECRET_OPT, "create_jwt_secret",
				"authenticate the user given by -" + USERNAME_OPT + " (password prompted) and store a non-expiring JWT of it (until it is revoked or the password changes) as secret with the given name, for -" + AUTH_SECRET_OPT,
				1));
		tasks.setRequired(true);
		options.addOptionGroup(tasks);
		options.addOption(registerOptionalOption(FORCE_OPT, "force", "skip confirmation promt", 0));
		options.addOption(registerOptionalOption(EMAIL_RECIPIENTS_OPT, "email_recipients", "send output to email recipients", 1));
		options.addOption(registerOptionalOption(EMAIL_RECIPIENTS_IF_COUNT_GT_ZERO_OPT, "email_recipients_if_count_gt_zero",
				"send output to email recipients, if number of processed items is greater than zero", 1));
		options.addOption(registerOptionalOption(PROPERTIES_FILE_OPT, "properties_file",
				"use a explicit properties file", 1));
		options.addOption(registerOptionalOption(DEPARTMENT_L10N_KEY_OPT, "department_l10n_key", "department l10n name", 1));
		options.addOption(registerOptionalOption(LIMIT_OPT, "limit", "limit for number of (processed) records", 1));
		options.addOption(registerOptionalOption(FLUSH_REVISION_OPT, "flush_revision", "flush alpha id, ops code, asp, asp, icd or ops systematics records prior to import",
				0));
		options.addOption(registerOptionalOption(ENCODING_OPT, "encoding", "encoding of file to import/export", 1));
		options.addOption(registerOptionalOption(AUTH_OPT, "auth", "JWT", 1));
		options.addOption(registerOptionalOption(AUTH_SECRET_OPT, "auth_secret", "name of a secret holding the credentials (jwt=... or username=... and password=... lines)", 1));
		options.addOption(registerOptionalOption(AUTH_SECRETS_OPT, "auth_secrets",
				"secrets directory with the credentials of the cron user of each department (e.g. cron): -" + RUN_FREQUENT_JOBS_OPT + "/-" + RUN_DAILY_JOBS_OPT + "/-" + RUN_WEEKLY_JOBS_OPT + "/-" + RUN_MONTHLY_JOBS_OPT + " run the jobs of every department", 1));
		options.addOption(registerOptionalOption(USERNAME_OPT, "username", "username", 1));
		options.addOption(registerOptionalOption(PASSWORD_OPT, "password", "user password", 1));
		options.addOption(registerOptionalOption(PERMISSION_PROFILES_OPT, "permission_profiles", "list of permission profiles", 1));
		options.addOption(registerOptionalOption(ID_OPT, "entity_id", "record id of entity", 1));
		options.addOption(registerOptionalOption(JOB_ID_OPT, "job_id", "job id", 1));
		options.addOption(registerOptionalOption(DEPARTMENT_PASSWORD_OPT, "department_password", "department password", 1));
		options.addOption(registerOptionalOption(REMOVE_CHANGED_SIGNATURES_OPT, "remove_changed_signatures",
				"remove all signatures of the eCRF forms whose values or issues were modified after the current signature (-" + UPGRADE_CRYPTO_VERSION_OPT + ")", 0));
		options.addOption(registerOptionalOption(OLD_DEPARTMENT_PASSWORD_OPT, "old_department_password", "old department password", 1));
		options.addOption(registerOptionalOption(NEW_DEPARTMENT_PASSWORD_OPT, "new_department_password", "new department password", 1));
		options.addOption(registerOptionalOption(DEPARTMENT_PASSWORD_SECRET_OPT, "department_password_secret",
				"name of the secret to store the new department password in (created if missing), instead of " + DEFAULT_DEPARTMENT_PASSWORD_SECRET + " if that exists", 1));
		options.addOption(registerOptionalOption(ALPHA_ID_REVISION_OPT, "alpha_id_revision", "alpha id catalogue revision", 1));
		options.addOption(registerOptionalOption(ICD_SYSTEMATICS_REVISION_OPT, "icd_systematics_revision", "icd systematics catalogue revision", 1));
		options.addOption(registerOptionalOption(SYSTEMATICS_LANG_OPT, "systematics_lang", "icd/ops systematics label language", 1));
		options.addOption(registerOptionalOption(OPS_CODE_REVISION_OPT, "ops_code_revision", "ops catalogue revision", 1));
		options.addOption(registerOptionalOption(OPS_SYSTEMATICS_REVISION_OPT, "ops_systematics_revision", "ops systematics catalogue revision", 1));
		options.addOption(registerOptionalOption(OPS_SYSTEMATICS_REVISION_OPT, "ops_systematics_revision", "ops systematics catalogue revision", 1));
		options.addOption(registerOptionalOption(VARIABLE_PERIOD_OPT, "period", "time period", 1));
		options.addOption(registerOptionalOption(VARIABLE_PERIOD_EXPLICIT_DAYS_OPT, "period_explicit_days", "time period in days", 1));
		options.addOption(registerOptionalOption(PROBAND_LIST_STATUS_LOG_LEVEL_OPT, "proband_list_status_log_level", "proband list status log level", 1));
		options.addOption(registerOptionalOption(ASP_REVISION_OPT, "asp_revision", "asp and substances catalogue revision", 1));
		options.addOption(registerOptionalOption(USER_LANG_OPT, "user_lang", "user language", 1));
	}

	public static Option getTaskAndLockProcess(String opt, String username) {
		Iterator<LockId> lockIdsIt = taskLockIdsMap.get(opt).iterator();
		while (lockIdsIt.hasNext()) {
			ExecUtil.lockProcess(MessageFormat.format(MessageFormat.format(
					ExecSettings.getString(ExecSettingCodes.DBTOOL_LOCK_FILE_NAME,
							ExecDefaultSettings.DBTOOL_LOCK_FILE_NAME),
					lockIdsIt.next().toString()), CommonUtil.getSafeFilename(username)));
		}
		return taskOptionMap.get(opt);
	}

	private static Option registerOptionalOption(String opt, String longOpt, String description, int numArgs) {
		Option option = OptionBuilder.create(opt);
		option.setRequired(false);
		option.setDescription("option: " + description);
		option.setLongOpt(longOpt);
		option.setArgs(numArgs);
		optionalOptionMap.put(opt, option);
		return option;
	}

	private static Option registerTaskOption(String opt, String longOpt, String description, int numArgs, LockId... lockIds) {
		Option option = OptionBuilder.create(opt);
		option.setRequired(false);
		option.setDescription("task: " + description);
		option.setLongOpt(longOpt);
		option.setArgs(numArgs);
		taskOptionMap.put(opt, option);
		LinkedHashSet<LockId> taskLockIdMap = new LinkedHashSet<LockId>();
		if (lockIds != null) {
			for (int i = 0; i < lockIds.length; i++) {
				if (lockIds[i] != null) {
					taskLockIdMap.add(lockIds[i]);
				}
			}
		}
		taskLockIdsMap.put(opt, taskLockIdMap);
		return option;
	}

	private DBToolOptions() {
	}
}
