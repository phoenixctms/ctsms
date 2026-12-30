package org.phoenixctms.ctsms.util;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.ListResourceBundle;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.phoenixctms.ctsms.domain.BundleText;
import org.phoenixctms.ctsms.domain.BundleTextDao;
import org.phoenixctms.ctsms.domain.File;
import org.phoenixctms.ctsms.domain.FileDao;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.excel.ExcelCellFormat;
import org.phoenixctms.ctsms.excel.ExcelExporter;
import org.phoenixctms.ctsms.excel.AuditTrailExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.AuditTrailExcelLabelCodes;
import org.phoenixctms.ctsms.excel.AuditTrailExcelSettingCodes;
import org.phoenixctms.ctsms.excel.JournalExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.JournalExcelLabelCodes;
import org.phoenixctms.ctsms.excel.JournalExcelSettingCodes;
import org.phoenixctms.ctsms.excel.ProbandListExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.ProbandListExcelLabelCodes;
import org.phoenixctms.ctsms.excel.ProbandListExcelSettingCodes;
import org.phoenixctms.ctsms.excel.ReimbursementsExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.ReimbursementsExcelLabelCodes;
import org.phoenixctms.ctsms.excel.ReimbursementsExcelSettingCodes;
import org.phoenixctms.ctsms.excel.TeamMembersExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.TeamMembersExcelLabelCodes;
import org.phoenixctms.ctsms.excel.TeamMembersExcelSettingCodes;
import org.phoenixctms.ctsms.excel.VisitScheduleExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.VisitScheduleExcelLabelCodes;
import org.phoenixctms.ctsms.excel.VisitScheduleExcelSettingCodes;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.pdf.CVPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.CVPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.CVPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.CourseCertificatePDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.CourseCertificatePDFLabelCodes;
import org.phoenixctms.ctsms.pdf.CourseCertificatePDFSettingCodes;
import org.phoenixctms.ctsms.pdf.CourseParticipantListPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.CourseParticipantListPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.CourseParticipantListPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.EcrfPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.EcrfPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.EcrfPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.EcrfSpecificationPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.EcrfSpecificationPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.EcrfSpecificationPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.InquiriesPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.InquiriesPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.InquiriesPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.ProbandLetterPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.ProbandLetterPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.ProbandLetterPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.ProbandListEntryTagsPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.ProbandListEntryTagsPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.ProbandListEntryTagsPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.ReimbursementsPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.ReimbursementsPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.ReimbursementsPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.TrainingRecordPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.TrainingRecordPDFLabelCodes;
import org.phoenixctms.ctsms.pdf.TrainingRecordPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.PDFDocumentSettings;
import org.phoenixctms.ctsms.vo.DepartmentSettingsBundleVO;

/**
 * The settings and labels bundles a department can have texts of its own for (BundleText with a department), which take
 * precedence over the .properties files for this department only (see {@link DepartmentBundles}).
 *
 * A bundle is offered once its settings are looked up with a department. Within a bundle, the settings that are read
 * once per document cannot be set per department (see {@link PDFDocumentSettings}), nor those of exports that have no
 * department (the journal of an input field, for example). Of the settings of the server (ctsms-settings), only the
 * listed keys can be set per department.
 */
public final class DepartmentSettings {

	/**
	 * What is known about the keys of a bundle: the constants of its keys, and for settings the constants of the defaults
	 * (their types are the types of the values) and the keys that need more than that.
	 */
	private final static class BundleKeys {

		private final Class<?> codes;
		private final Class<?> defaults;
		private final Set<String> perDocument;
		private final Set<String> datePatterns;
		private final Set<String> decimalPatterns;
		private final Set<String> pdfTemplates;
		private final Set<String> excelTemplates;
		private final Set<String> filesOnly;
		// the numbers of an Excel export are rows, columns, a scale and depths: none can be negative
		private boolean nonNegativeNumbers = false;
		// the only keys a department can set (null: all but the ones above), see whitelist():
		private Set<String> perDepartment = null;
		private Set<String> messageFormats = Collections.<String> emptySet();
		private Set<String> emailAddresses = Collections.<String> emptySet();
		private Set<String> regexps = Collections.<String> emptySet();

		private BundleKeys(Class<?> codes) {
			this(codes, Collections.<String> emptySet());
		}

		/**
		 * Labels, of which some belong to exports without a department.
		 */
		private BundleKeys(Class<?> codes, Set<String> filesOnly) {
			this(codes, null, Collections.<String> emptySet(), Collections.<String> emptySet(), Collections.<String> emptySet(), Collections.<String> emptySet(),
					Collections.<String> emptySet(), filesOnly);
		}

		private BundleKeys(Class<?> codes, Class<?> defaults, Set<String> perDocument, Set<String> datePatterns, Set<String> decimalPatterns, Set<String> pdfTemplates) {
			this(codes, defaults, perDocument, datePatterns, decimalPatterns, pdfTemplates, Collections.<String> emptySet(), Collections.<String> emptySet());
		}

		private BundleKeys(Class<?> codes, Class<?> defaults, Set<String> perDocument, Set<String> datePatterns, Set<String> decimalPatterns, Set<String> pdfTemplates,
				Set<String> excelTemplates, Set<String> filesOnly) {
			this.codes = codes;
			this.defaults = defaults;
			this.perDocument = perDocument;
			this.datePatterns = datePatterns;
			this.decimalPatterns = decimalPatterns;
			this.pdfTemplates = pdfTemplates;
			this.excelTemplates = excelTemplates;
			this.filesOnly = filesOnly;
		}

		/**
		 * The settings of an Excel export. A workbook has one department, so all its settings can be set per department,
		 * except the writer class (it is code of the server) and what belongs to exports without a department.
		 */
		private static BundleKeys excelSettings(Class<?> codes, Class<?> defaults, Set<String> writerClass, Set<String> filesOnly) {
			HashSet<String> excelTemplates = new HashSet<String>();
			Iterator<String> it = getCodes(codes).iterator();
			while (it.hasNext()) {
				String key = it.next();
				if (key.endsWith(EXCEL_TEMPLATE_KEY_SUFFIX) && !filesOnly.contains(key)) {
					excelTemplates.add(key);
				}
			}
			HashSet<String> notPerDepartment = new HashSet<String>(filesOnly);
			notPerDepartment.addAll(writerClass);
			BundleKeys result = new BundleKeys(codes, defaults, Collections.<String> emptySet(), Collections.<String> emptySet(), Collections.<String> emptySet(),
					Collections.<String> emptySet(), Collections.unmodifiableSet(excelTemplates), Collections.unmodifiableSet(notPerDepartment));
			result.nonNegativeNumbers = true;
			return result;
		}

		/**
		 * Settings of which a department can set the listed keys only: every other key belongs to the files.
		 *
		 * @param messageFormats the keys with a MessageFormat pattern as value
		 * @param emailAddresses the keys of those with an e-mail address as value ({0} is the e-mail domain)
		 * @param regexps the keys with a regular expression as value
		 */
		private static BundleKeys whitelist(Class<?> codes, Class<?> defaults, Set<String> perDepartment, Set<String> messageFormats, Set<String> emailAddresses,
				Set<String> regexps) {
			BundleKeys result = new BundleKeys(codes, defaults, Collections.<String> emptySet(), Collections.<String> emptySet(), Collections.<String> emptySet(),
					Collections.<String> emptySet());
			result.perDepartment = perDepartment;
			result.messageFormats = messageFormats;
			result.emailAddresses = emailAddresses;
			result.regexps = regexps;
			return result;
		}

		/**
		 * Whether the key is one of the files only: an export without a department reads it, or it is not on the list
		 * of the keys a department can set.
		 */
		private boolean isFilesOnly(String key) {
			return filesOnly.contains(key) || (perDepartment != null && !perDepartment.contains(key));
		}

		private Set<String> getTemplates() {
			HashSet<String> result = new HashSet<String>(pdfTemplates);
			result.addAll(excelTemplates);
			return result;
		}

		private boolean isSettings() {
			return defaults != null;
		}
	}

	private final static String EXCEL_TEMPLATE_KEY_SUFFIX = "template_file_name";
	/**
	 * The journal exports of entities without a department (see JournalServiceImpl.getJournalExcelDepartmentId): their
	 * settings and labels start with these.
	 */
	private final static String[] JOURNAL_EXCEL_FILES_ONLY_KEY_PREFIXES = new String[] { "input_field_", "criteria_", "mass_mail_" };

	/**
	 * The settings of the server (ctsms-settings) a department can set. The files hold the settings of the whole
	 * installation (hosts, passwords, limits), so only the keys listed here are shown, suggested and accepted.
	 *
	 * To add a key: look it up with the department it belongs to at every place it is read
	 * (Settings.get...(key, Bundle.SETTINGS, departmentId, default)), then list it here (and with the keys of its kind
	 * below, if its value is a pattern, an address or a regular expression). A key that is read somewhere without a
	 * department at hand cannot be listed.
	 *
	 * The department of each key:
	 * - sender of notification mails: the department of the notification (for a one-time password and the password
	 *   reset mail: of the receiving user)
	 * - sender of job output mails: the department of the job (its own one, or the one of its trial or proband)
	 * - SMS sender and reply-to address: the department of the receiving user (or staff)
	 * - home countries: the department of the proband
	 * - zip code pattern: the department of the proband or the person the address belongs to
	 * - Signup link of the inquiries: the department of the proband
	 */
	private final static Set<String> SETTINGS_PER_DEPARTMENT = set(
			SettingCodes.EMAIL_NOTIFICATION_FROM_ADDRESS,
			SettingCodes.EMAIL_NOTIFICATION_FROM_NAME,
			SettingCodes.EMAIL_EXEC_FROM_ADDRESS,
			SettingCodes.EMAIL_EXEC_FROM_NAME,
			SettingCodes.SMS_FROM_ADDRESS,
			SettingCodes.SMS_REPLY_TO_ADDRESS,
			SettingCodes.INLAND,
			SettingCodes.ZIP_CODE_REGEXP,
			SettingCodes.INQUIRY_SIGNUP_URL);
	private final static Set<String> SETTINGS_MESSAGE_FORMATS = set(
			SettingCodes.EMAIL_NOTIFICATION_FROM_ADDRESS,
			SettingCodes.EMAIL_NOTIFICATION_FROM_NAME,
			SettingCodes.EMAIL_EXEC_FROM_ADDRESS,
			SettingCodes.EMAIL_EXEC_FROM_NAME,
			SettingCodes.SMS_FROM_ADDRESS,
			SettingCodes.SMS_REPLY_TO_ADDRESS,
			SettingCodes.INQUIRY_SIGNUP_URL);
	private final static Set<String> SETTINGS_EMAIL_ADDRESSES = set(
			SettingCodes.EMAIL_NOTIFICATION_FROM_ADDRESS,
			SettingCodes.EMAIL_EXEC_FROM_ADDRESS,
			SettingCodes.SMS_FROM_ADDRESS,
			SettingCodes.SMS_REPLY_TO_ADDRESS);
	// without a value there is no SMS sender of its own (the notification sender is used) and no reply-to address:
	private final static Set<String> SETTINGS_OPTIONAL_EMAIL_ADDRESSES = set(
			SettingCodes.SMS_FROM_ADDRESS,
			SettingCodes.SMS_REPLY_TO_ADDRESS);
	private final static Set<String> SETTINGS_REGEXPS = set(SettingCodes.ZIP_CODE_REGEXP);
	private final static Pattern URL_SCHEME_REGEXP = Pattern.compile("^([A-Za-z][A-Za-z0-9+.-]*):");
	private final static Pattern CONTROL_AND_SPACE_REGEXP = Pattern.compile("[\\x00-\\x20\\x7f]");

	private static Set<String> set(String... keys) {
		return Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(keys)));
	}

	private static Set<String> getJournalExcelFilesOnlyKeys(Class<?> codes) {
		HashSet<String> result = new HashSet<String>();
		Iterator<String> it = getCodes(codes).iterator();
		while (it.hasNext()) {
			String key = it.next();
			for (int i = 0; i < JOURNAL_EXCEL_FILES_ONLY_KEY_PREFIXES.length; i++) {
				if (key.startsWith(JOURNAL_EXCEL_FILES_ONLY_KEY_PREFIXES[i])) {
					result.add(key);
					break;
				}
			}
		}
		return Collections.unmodifiableSet(result);
	}

	/**
	 * The bundles offered for editing, in the order they are offered.
	 */
	private final static Map<TextBundle, BundleKeys> EDITABLE_BUNDLES = createEditableBundles();

	private static Map<TextBundle, BundleKeys> createEditableBundles() {
		LinkedHashMap<TextBundle, BundleKeys> bundles = new LinkedHashMap<TextBundle, BundleKeys>();
		bundles.put(TextBundle.SETTINGS, BundleKeys.whitelist(SettingCodes.class, DefaultSettings.class, SETTINGS_PER_DEPARTMENT, SETTINGS_MESSAGE_FORMATS,
				SETTINGS_EMAIL_ADDRESSES, SETTINGS_REGEXPS));
		bundles.put(TextBundle.CV_PDF_SETTINGS, new BundleKeys(CVPDFSettingCodes.class, CVPDFDefaultSettings.class, PDFDocumentSettings.CV,
				set(CVPDFSettingCodes.DATE_OF_BIRTH_DATE_PATTERN, CVPDFSettingCodes.SIGNATURE_DATE_PATTERN, CVPDFSettingCodes.POSITION_DATE_PATTERN), set(),
				set(CVPDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.CV_PDF_LABELS, new BundleKeys(CVPDFLabelCodes.class));
		bundles.put(TextBundle.TRAINING_RECORD_PDF_SETTINGS, new BundleKeys(TrainingRecordPDFSettingCodes.class, TrainingRecordPDFDefaultSettings.class,
				PDFDocumentSettings.TRAINING_RECORD,
				set(TrainingRecordPDFSettingCodes.COURSE_STOP_DATE_PATTERN, TrainingRecordPDFSettingCodes.SIGNATURE_DATE_PATTERN), set(),
				set(TrainingRecordPDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.TRAINING_RECORD_PDF_LABELS, new BundleKeys(TrainingRecordPDFLabelCodes.class));
		bundles.put(TextBundle.COURSE_CERTIFICATE_PDF_SETTINGS, new BundleKeys(CourseCertificatePDFSettingCodes.class, CourseCertificatePDFDefaultSettings.class,
				PDFDocumentSettings.COURSE_CERTIFICATE,
				set(CourseCertificatePDFSettingCodes.COURSE_DATE_PATTERN), set(), set(CourseCertificatePDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.COURSE_CERTIFICATE_PDF_LABELS, new BundleKeys(CourseCertificatePDFLabelCodes.class));
		bundles.put(TextBundle.COURSE_PARTICIPANT_LIST_PDF_SETTINGS, new BundleKeys(CourseParticipantListPDFSettingCodes.class, CourseParticipantListPDFDefaultSettings.class,
				PDFDocumentSettings.COURSE_PARTICIPANT_LIST,
				set(CourseParticipantListPDFSettingCodes.NOW_DATE_PATTERN, CourseParticipantListPDFSettingCodes.COURSE_DATE_PATTERN,
						CourseParticipantListPDFSettingCodes.BOOKING_DATE_TIME_PATTERN),
				set(), set(CourseParticipantListPDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.COURSE_PARTICIPANT_LIST_PDF_LABELS, new BundleKeys(CourseParticipantListPDFLabelCodes.class));
		bundles.put(TextBundle.ECRF_PDF_SETTINGS, new BundleKeys(EcrfPDFSettingCodes.class, EcrfPDFDefaultSettings.class, PDFDocumentSettings.ECRF,
				set(EcrfPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN, EcrfPDFSettingCodes.CONTENT_TIMESTAMP_DATETIME_PATTERN, EcrfPDFSettingCodes.MODIFIED_TIMESTAMP_PATTERN,
						EcrfPDFSettingCodes.DATE_VALUE_PATTERN, EcrfPDFSettingCodes.TIMESTAMP_VALUE_PATTERN, EcrfPDFSettingCodes.TIME_VALUE_PATTERN),
				set(EcrfPDFSettingCodes.FLOAT_VALUE_PATTERN, EcrfPDFSettingCodes.INTEGER_VALUE_PATTERN), set(EcrfPDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.ECRF_PDF_LABELS, new BundleKeys(EcrfPDFLabelCodes.class));
		bundles.put(TextBundle.ECRF_SPECIFICATION_PDF_SETTINGS, new BundleKeys(EcrfSpecificationPDFSettingCodes.class, EcrfSpecificationPDFDefaultSettings.class,
				PDFDocumentSettings.ECRF_SPECIFICATION,
				set(EcrfSpecificationPDFSettingCodes.NOW_DATE_PATTERN), set(), set(EcrfSpecificationPDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.ECRF_SPECIFICATION_PDF_LABELS, new BundleKeys(EcrfSpecificationPDFLabelCodes.class));
		bundles.put(TextBundle.PROBAND_LIST_ENTRY_TAGS_PDF_SETTINGS, new BundleKeys(ProbandListEntryTagsPDFSettingCodes.class, ProbandListEntryTagsPDFDefaultSettings.class,
				PDFDocumentSettings.PROBAND_LIST_ENTRY_TAGS,
				set(ProbandListEntryTagsPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN, ProbandListEntryTagsPDFSettingCodes.CONTENT_TIMESTAMP_DATETIME_PATTERN,
						ProbandListEntryTagsPDFSettingCodes.MODIFIED_TIMESTAMP_PATTERN, ProbandListEntryTagsPDFSettingCodes.DATE_VALUE_PATTERN,
						ProbandListEntryTagsPDFSettingCodes.TIMESTAMP_VALUE_PATTERN, ProbandListEntryTagsPDFSettingCodes.TIME_VALUE_PATTERN),
				set(ProbandListEntryTagsPDFSettingCodes.FLOAT_VALUE_PATTERN, ProbandListEntryTagsPDFSettingCodes.INTEGER_VALUE_PATTERN),
				set(ProbandListEntryTagsPDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.PROBAND_LIST_ENTRY_TAGS_PDF_LABELS, new BundleKeys(ProbandListEntryTagsPDFLabelCodes.class));
		bundles.put(TextBundle.INQUIRIES_PDF_SETTINGS, new BundleKeys(InquiriesPDFSettingCodes.class, InquiriesPDFDefaultSettings.class, PDFDocumentSettings.INQUIRIES,
				set(InquiriesPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN, InquiriesPDFSettingCodes.CONTENT_TIMESTAMP_DATETIME_PATTERN,
						InquiriesPDFSettingCodes.MODIFIED_TIMESTAMP_PATTERN, InquiriesPDFSettingCodes.DATE_VALUE_PATTERN, InquiriesPDFSettingCodes.TIMESTAMP_VALUE_PATTERN,
						InquiriesPDFSettingCodes.TIME_VALUE_PATTERN),
				set(InquiriesPDFSettingCodes.FLOAT_VALUE_PATTERN, InquiriesPDFSettingCodes.INTEGER_VALUE_PATTERN), set(InquiriesPDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.INQUIRIES_PDF_LABELS, new BundleKeys(InquiriesPDFLabelCodes.class));
		bundles.put(TextBundle.PROBAND_LETTER_PDF_SETTINGS, new BundleKeys(ProbandLetterPDFSettingCodes.class, ProbandLetterPDFDefaultSettings.class,
				PDFDocumentSettings.PROBAND_LETTER,
				set(ProbandLetterPDFSettingCodes.DATE_PATTERN), set(), set(ProbandLetterPDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.PROBAND_LETTER_PDF_LABELS, new BundleKeys(ProbandLetterPDFLabelCodes.class));
		bundles.put(TextBundle.REIMBURSEMENTS_PDF_SETTINGS, new BundleKeys(ReimbursementsPDFSettingCodes.class, ReimbursementsPDFDefaultSettings.class,
				PDFDocumentSettings.REIMBURSEMENTS,
				set(ReimbursementsPDFSettingCodes.DATE_PATTERN, ReimbursementsPDFSettingCodes.SIGNATURE_DATE_PATTERN), set(),
				set(ReimbursementsPDFSettingCodes.TEMPLATE_FILE_NAME)));
		bundles.put(TextBundle.REIMBURSEMENTS_PDF_LABELS, new BundleKeys(ReimbursementsPDFLabelCodes.class));
		// the Excel exports with a department (search results, inventory bookings: settings of the files only):
		bundles.put(TextBundle.AUDIT_TRAIL_EXCEL_SETTINGS, BundleKeys.excelSettings(AuditTrailExcelSettingCodes.class, AuditTrailExcelDefaultSettings.class,
				set(AuditTrailExcelSettingCodes.PAINTER_CLASS, AuditTrailExcelSettingCodes.PAINTER_SOURCE_FILES), set()));
		bundles.put(TextBundle.AUDIT_TRAIL_EXCEL_LABELS, new BundleKeys(AuditTrailExcelLabelCodes.class));
		bundles.put(TextBundle.TEAM_MEMBERS_EXCEL_SETTINGS, BundleKeys.excelSettings(TeamMembersExcelSettingCodes.class, TeamMembersExcelDefaultSettings.class,
				set(TeamMembersExcelSettingCodes.PAINTER_CLASS, TeamMembersExcelSettingCodes.PAINTER_SOURCE_FILES), set()));
		bundles.put(TextBundle.TEAM_MEMBERS_EXCEL_LABELS, new BundleKeys(TeamMembersExcelLabelCodes.class));
		bundles.put(TextBundle.PROBAND_LIST_EXCEL_SETTINGS, BundleKeys.excelSettings(ProbandListExcelSettingCodes.class, ProbandListExcelDefaultSettings.class,
				set(ProbandListExcelSettingCodes.PAINTER_CLASS, ProbandListExcelSettingCodes.PAINTER_SOURCE_FILES), set()));
		bundles.put(TextBundle.PROBAND_LIST_EXCEL_LABELS, new BundleKeys(ProbandListExcelLabelCodes.class));
		bundles.put(TextBundle.REIMBURSEMENTS_EXCEL_SETTINGS, BundleKeys.excelSettings(ReimbursementsExcelSettingCodes.class, ReimbursementsExcelDefaultSettings.class,
				set(ReimbursementsExcelSettingCodes.PAINTER_CLASS, ReimbursementsExcelSettingCodes.PAINTER_SOURCE_FILES), set()));
		bundles.put(TextBundle.REIMBURSEMENTS_EXCEL_LABELS, new BundleKeys(ReimbursementsExcelLabelCodes.class));
		bundles.put(TextBundle.VISIT_SCHEDULE_EXCEL_SETTINGS, BundleKeys.excelSettings(VisitScheduleExcelSettingCodes.class, VisitScheduleExcelDefaultSettings.class,
				set(VisitScheduleExcelSettingCodes.PAINTER_CLASS, VisitScheduleExcelSettingCodes.PAINTER_SOURCE_FILES), set()));
		bundles.put(TextBundle.VISIT_SCHEDULE_EXCEL_LABELS, new BundleKeys(VisitScheduleExcelLabelCodes.class));
		bundles.put(TextBundle.JOURNAL_EXCEL_SETTINGS, BundleKeys.excelSettings(JournalExcelSettingCodes.class, JournalExcelDefaultSettings.class,
				set(JournalExcelSettingCodes.PAINTER_CLASS, JournalExcelSettingCodes.PAINTER_SOURCE_FILES), getJournalExcelFilesOnlyKeys(JournalExcelSettingCodes.class)));
		bundles.put(TextBundle.JOURNAL_EXCEL_LABELS, new BundleKeys(JournalExcelLabelCodes.class, getJournalExcelFilesOnlyKeys(JournalExcelLabelCodes.class)));
		return Collections.unmodifiableMap(bundles);
	}

	public static Set<TextBundle> getEditableBundles() {
		return EDITABLE_BUNDLES.keySet();
	}

	/**
	 * The values of the String constants of a class of keys (setting or label codes).
	 */
	private static TreeSet<String> getCodes(Class<?> codes) {
		TreeSet<String> result = new TreeSet<String>();
		Field[] fields = codes.getFields();
		for (int i = 0; i < fields.length; i++) {
			if (Modifier.isStatic(fields[i].getModifiers()) && String.class.equals(fields[i].getType())) {
				try {
					result.add((String) fields[i].get(null));
				} catch (IllegalAccessException e) {
					throw new RuntimeException(e);
				}
			}
		}
		return result;
	}

	/**
	 * The type of the default of a setting (the constant of the same name as the one of its key), null if it has none.
	 */
	private static Class<?> getValueType(BundleKeys keys, String key) {
		Field[] fields = keys.codes.getFields();
		for (int i = 0; i < fields.length; i++) {
			try {
				if (Modifier.isStatic(fields[i].getModifiers()) && key.equals(fields[i].get(null))) {
					return keys.defaults.getField(fields[i].getName()).getType();
				}
			} catch (IllegalAccessException e) {
				throw new RuntimeException(e);
			} catch (NoSuchFieldException e) {
				return null;
			}
		}
		return null;
	}

	/**
	 * The keys of a bundle a department can set, sorted.
	 */
	public static ArrayList<String> getKeys(TextBundle bundle) {
		BundleKeys keys = EDITABLE_BUNDLES.get(bundle);
		TreeSet<String> result = new TreeSet<String>();
		if (keys != null) {
			result.addAll(getCodes(keys.codes));
			result.removeAll(keys.perDocument);
			result.removeAll(keys.filesOnly);
			if (keys.perDepartment != null) {
				result.retainAll(keys.perDepartment);
			}
		}
		return new ArrayList<String>(result);
	}

	/**
	 * The settings (or labels) of the .properties files that the texts of the departments take precedence over. Of a
	 * bundle with a list of keys for the departments, the listed keys only: the others are no matter of a department.
	 */
	public static String getPropertiesText(TextBundle bundle, String locale) throws Exception {
		BundleKeys keys = EDITABLE_BUNDLES.get(bundle);
		if (keys == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED, String.valueOf(bundle));
		}
		Map<String, String> texts = BundleControl.getPropertiesTexts(L10nUtil.getInputFieldL10nBundleBasename(bundle),
				CommonUtil.isEmptyString(locale) ? Locale.ROOT : CommonUtil.localeFromString(locale), CommonUtil.class.getClassLoader());
		if (keys.perDepartment != null) {
			texts.keySet().retainAll(keys.perDepartment);
		}
		return InputFieldL10nTextUtil.toText(texts);
	}

	/**
	 * Refuses a text of a department with a key that is unknown, is read once per document or belongs to the files
	 * only, or with a value its setting cannot take: no number, no true/false, no colour, no date or number pattern, no
	 * PDF or Excel template (a path of the server, or "file:..." for a file of the department).
	 */
	public static void check(TextBundle bundle, String newText, Long departmentId, FileDao fileDao) throws Exception {
		BundleKeys keys = EDITABLE_BUNDLES.get(bundle);
		if (keys == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED, String.valueOf(bundle));
		}
		Set<String> codes = getCodes(keys.codes);
		Iterator<Entry<String, String>> it = InputFieldL10nTextUtil.parse(newText).entrySet().iterator();
		while (it.hasNext()) {
			Entry<String, String> entry = it.next();
			String key = entry.getKey();
			// the value as the lookups get it, not trimmed: e.g. "true " is read as false
			String value = entry.getValue() != null ? entry.getValue() : "";
			if (!codes.contains(key)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_SETTINGS_UNKNOWN_KEY, key);
			}
			if (keys.perDocument.contains(key)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_PER_DOCUMENT, key);
			}
			if (keys.isFilesOnly(key)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_SETTINGS_KEY_FILES_ONLY, key);
			}
			if (!keys.isSettings()) {
				try {
					new MessageFormat(value);
				} catch (IllegalArgumentException e) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE, key, value);
				}
			} else if (SecretStore.isReference(value.trim())) {
				// the secrets of the installation are not for the texts of a department:
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE, key, value);
			} else if (keys.pdfTemplates.contains(key)) {
				checkPDFTemplate(key, value, departmentId, fileDao);
			} else if (keys.excelTemplates.contains(key)) {
				checkExcelTemplate(key, value, departmentId, fileDao);
			} else if (!isValid(keys, key, value)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE, key, value);
			}
		}
	}

	private static boolean isValid(BundleKeys keys, String key, String value) {
		try {
			if (keys.regexps.contains(key)) {
				Pattern.compile(value); // no value: no check
				return true;
			} else if (keys.messageFormats.contains(key)) {
				MessageFormat format = new MessageFormat(value);
				if (keys.emailAddresses.contains(key)) {
					return isValidEmailAddress(key, format);
				}
				// the lookups give texts for the arguments: a pattern that asks for a number or a date ("{0,number}") fails there
				String formatted = format.format(new Object[] { "https://example.invalid", "b", "c", "d" });
				if (SettingCodes.INQUIRY_SIGNUP_URL.equals(key)) {
					// a link the pages show: of the web, nothing else ("javascript:...")
					Matcher scheme = URL_SCHEME_REGEXP.matcher(CONTROL_AND_SPACE_REGEXP.matcher(formatted).replaceAll(""));
					return !scheme.find() || "http".equalsIgnoreCase(scheme.group(1)) || "https".equalsIgnoreCase(scheme.group(1));
				}
				return true;
			}
			if (keys.datePatterns.contains(key)) {
				new SimpleDateFormat(value);
				return value.length() > 0;
			} else if (keys.decimalPatterns.contains(key)) {
				new DecimalFormat(value);
				return value.length() > 0;
			}
			Class<?> type = getValueType(keys, key);
			if (type == null) {
				return true;
			} else if (Float.TYPE.equals(type)) {
				return isFinite(Float.parseFloat(value));
			} else if (Float.class.equals(type)) {
				return value.length() == 0 || CommonUtil.getIsValueNull(value) || isFinite(Float.parseFloat(value));
			} else if (Integer.TYPE.equals(type)) {
				return Integer.parseInt(value) >= 0 || !keys.nonNegativeNumbers;
			} else if (Integer.class.equals(type)) {
				if (value.length() > 0 && !CommonUtil.getIsValueNull(value)) {
					return Integer.parseInt(value) >= 0 || !keys.nonNegativeNumbers;
				}
			} else if (Boolean.TYPE.equals(type)) {
				return "true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value);
			} else if (Boolean.class.equals(type)) {
				return CommonUtil.getIsValueNull(value) || "true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value);
			} else if (ExcelCellFormat.class.equals(type)) {
				return isValidExcelCellFormat(key, value);
			} else if (AuditTrailExcelSettingCodes.class.equals(keys.codes) && AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_QUEUES.equals(key)) {
				// the names of eCRF issue queues:
				Iterator<String> it = getStringList(key, value).iterator();
				while (it.hasNext()) {
					ECRFFieldStatusQueue.fromString(it.next());
				}
			} else if (Color.class.equals(type)) {
				if (value.length() > 0) {
					Color.fromString(value);
				}
			}
			return true;
		} catch (IllegalArgumentException e) { // also NumberFormatException
			return false;
		}
	}

	/**
	 * The address a sender setting gives, with the e-mail domain of the installation for {0}.
	 */
	private static boolean isValidEmailAddress(String key, MessageFormat format) {
		String address = format.format(new Object[] { Settings.getEmailDomainName() });
		if (SETTINGS_OPTIONAL_EMAIL_ADDRESSES.contains(key)) {
			address = address.trim(); // as it is read
			if (address.length() == 0) {
				return true;
			}
		} else if (address.length() == 0 || !address.equals(address.trim())) {
			return false;
		}
		try {
			// one mailbox, no list and no group ("team: a@example.org;"):
			InternetAddress[] parsed = InternetAddress.parse(address, true);
			return parsed.length == 1 && !parsed[0].isGroup();
		} catch (AddressException e) {
			return false;
		}
	}

	/**
	 * A cell format is the list "font,size,bold,background colour,border,border style,alignment,vertical alignment,
	 * override format"; no value stands for the default format.
	 */
	private static boolean isValidExcelCellFormat(final String key, final String value) {
		ArrayList<String> format = getStringList(key, value);
		if (format.size() == 0) {
			return true;
		}
		try {
			ExcelCellFormat.fromStringList(format);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * The list of a value, as the lookups split it.
	 */
	private static ArrayList<String> getStringList(final String key, final String value) {
		return CommonUtil.getValueStringList(key, new ListResourceBundle() {

			@Override
			protected Object[][] getContents() {
				return new Object[][] { { key, value } };
			}
		}, null);
	}

	private static boolean isFinite(float value) {
		return !Float.isNaN(value) && !Float.isInfinite(value);
	}

	private static void checkPDFTemplate(String key, String value, Long departmentId, FileDao fileDao) throws Exception {
		if (value.length() == 0) {
			return; // no template for the department
		}
		try {
			if (DepartmentFiles.isReference(value)) {
				File file = DepartmentFiles.find(fileDao, departmentId, value);
				if (file == null) {
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.DEPARTMENT_FILE_NOT_FOUND, DefaultMessages.DEPARTMENT_FILE_NOT_FOUND, value));
				}
				byte[] data = fileDao.toFileContentOutVO(file).getDatas();
				PDDocument doc = null;
				try {
					doc = Loader.loadPDF(data);
					doc.getPage(0);
				} catch (Exception e) {
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.PDF_TEMPLATE_FILE_INVALID_PDF_ERROR,
							DefaultMessages.PDF_TEMPLATE_FILE_INVALID_PDF_ERROR, value), e);
				} finally {
					if (doc != null) {
						doc.close();
					}
				}
			} else {
				Settings.checkPDFTemplateFileName(value);
			}
		} catch (IllegalArgumentException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_FILE, key, e.getMessage());
		}
	}

	private static void checkExcelTemplate(String key, String value, Long departmentId, FileDao fileDao) throws Exception {
		if (value.length() == 0) {
			return; // no template for the department
		}
		try {
			byte[] data = null;
			if (DepartmentFiles.isReference(value)) {
				File file = DepartmentFiles.find(fileDao, departmentId, value);
				if (file != null) {
					data = fileDao.toFileContentOutVO(file).getDatas();
				}
				if (data == null) {
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.DEPARTMENT_FILE_NOT_FOUND, DefaultMessages.DEPARTMENT_FILE_NOT_FOUND, value));
				}
			}
			ExcelExporter.checkTemplate(value, data);
		} catch (IllegalArgumentException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_FILE, key, e.getMessage());
		}
	}

	/**
	 * The keys of a bundle that take a file of the department ("file:...") as value.
	 */
	public static ArrayList<String> getFileKeys(TextBundle bundle) {
		BundleKeys keys = EDITABLE_BUNDLES.get(bundle);
		return new ArrayList<String>(keys != null ? new TreeSet<String>(keys.getTemplates()) : new TreeSet<String>());
	}

	/**
	 * The settings of the department that name a file of it ("&lt;name of the bundle&gt;: &lt;key&gt;"), by file reference
	 * (in the form of {@link DepartmentFiles#toReference}: "file:a.pdf" and "file:/a.pdf" are the same file).
	 */
	public static Map<String, ArrayList<String>> getFileReferences(BundleTextDao bundleTextDao, Long departmentId) throws Exception {
		LinkedHashMap<String, ArrayList<String>> result = new LinkedHashMap<String, ArrayList<String>>();
		Iterator<Entry<TextBundle, BundleKeys>> bundlesIt = EDITABLE_BUNDLES.entrySet().iterator();
		while (bundlesIt.hasNext()) {
			Entry<TextBundle, BundleKeys> bundle = bundlesIt.next();
			Set<String> templates = bundle.getValue().getTemplates();
			if (templates.isEmpty()) {
				continue;
			}
			BundleText latest = bundleTextDao.findLatest(bundle.getKey(), "", departmentId);
			if (latest == null || CommonUtil.isEmptyString(latest.getText())) {
				continue;
			}
			LinkedHashMap<String, String> entries = InputFieldL10nTextUtil.parse(latest.getText());
			Iterator<String> keysIt = templates.iterator();
			while (keysIt.hasNext()) {
				String key = keysIt.next();
				String value = entries.get(key);
				String reference = DepartmentFiles.normalize(value);
				if (reference != null) {
					ArrayList<String> settings = result.get(reference);
					if (settings == null) {
						settings = new ArrayList<String>();
						result.put(reference, settings);
					}
					settings.add(BundleTextRevisions.getTextName(bundle.getKey(), null) + ": " + key);
				}
			}
		}
		return result;
	}

	/**
	 * Labels have a text per language, settings have a single one.
	 */
	public static boolean isLocalized(TextBundle bundle) {
		if (bundle != null) {
			switch (bundle) {
				case CV_PDF_LABELS:
				case TRAINING_RECORD_PDF_LABELS:
				case REIMBURSEMENTS_PDF_LABELS:
				case COURSE_PARTICIPANT_LIST_PDF_LABELS:
				case COURSE_CERTIFICATE_PDF_LABELS:
				case ECRF_SPECIFICATION_PDF_LABELS:
				case ECRF_PDF_LABELS:
				case INQUIRIES_PDF_LABELS:
				case PROBAND_LETTER_PDF_LABELS:
				case PROBAND_LIST_ENTRY_TAGS_PDF_LABELS:
				case AUDIT_TRAIL_EXCEL_LABELS:
				case TEAM_MEMBERS_EXCEL_LABELS:
				case PROBAND_LIST_EXCEL_LABELS:
				case REIMBURSEMENTS_EXCEL_LABELS:
				case VISIT_SCHEDULE_EXCEL_LABELS:
				case JOURNAL_EXCEL_LABELS:
					return true;
				default:
			}
		}
		return false;
	}

	/**
	 * Refuses a bundle that departments cannot edit, and a language for a bundle without languages.
	 *
	 * @return the locale to store the text with ("" for the root bundle)
	 */
	public static String checkBundleLocale(TextBundle bundle, String locale) throws ServiceException {
		if (bundle == null || !EDITABLE_BUNDLES.containsKey(bundle)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED, String.valueOf(bundle));
		}
		if (!isLocalized(bundle) && !CommonUtil.isEmptyString(locale)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_LOCALE_NOT_SUPPORTED, locale);
		}
		return BundleTextRevisions.checkLocale(locale);
	}

	/**
	 * The bundle with the keys a department can set.
	 */
	public static DepartmentSettingsBundleVO toBundleVO(TextBundle bundle) {
		DepartmentSettingsBundleVO result = new DepartmentSettingsBundleVO();
		result.setBundle(bundle);
		result.setLocalized(isLocalized(bundle));
		result.setKeys(getKeys(bundle));
		result.setFileKeys(getFileKeys(bundle));
		return result;
	}

	private DepartmentSettings() {
	}
}
