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
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.phoenixctms.ctsms.domain.BundleText;
import org.phoenixctms.ctsms.domain.BundleTextDao;
import org.phoenixctms.ctsms.domain.File;
import org.phoenixctms.ctsms.domain.FileDao;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.TextBundle;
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
 * once per document cannot be set per department (see {@link PDFDocumentSettings}).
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

		private BundleKeys(Class<?> codes) {
			this(codes, null, Collections.<String> emptySet(), Collections.<String> emptySet(), Collections.<String> emptySet(), Collections.<String> emptySet());
		}

		private BundleKeys(Class<?> codes, Class<?> defaults, Set<String> perDocument, Set<String> datePatterns, Set<String> decimalPatterns, Set<String> pdfTemplates) {
			this.codes = codes;
			this.defaults = defaults;
			this.perDocument = perDocument;
			this.datePatterns = datePatterns;
			this.decimalPatterns = decimalPatterns;
			this.pdfTemplates = pdfTemplates;
		}

		private boolean isSettings() {
			return defaults != null;
		}
	}

	private static Set<String> set(String... keys) {
		return Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(keys)));
	}

	/**
	 * The bundles offered for editing, in the order they are offered.
	 */
	private final static Map<TextBundle, BundleKeys> EDITABLE_BUNDLES = createEditableBundles();

	private static Map<TextBundle, BundleKeys> createEditableBundles() {
		LinkedHashMap<TextBundle, BundleKeys> bundles = new LinkedHashMap<TextBundle, BundleKeys>();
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
		}
		return new ArrayList<String>(result);
	}

	/**
	 * Refuses a text of a department with a key that is unknown or is read once per document, or with a value its
	 * setting cannot take: no number, no true/false, no colour, no date or number pattern, no PDF template (a path of
	 * the server, or "file:..." for a file of the department).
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
			} else if (!isValid(keys, key, value)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_SETTINGS_INVALID_VALUE, key, value);
			}
		}
	}

	private static boolean isValid(BundleKeys keys, String key, String value) {
		try {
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
				Integer.parseInt(value);
			} else if (Integer.class.equals(type)) {
				if (value.length() > 0 && !CommonUtil.getIsValueNull(value)) {
					Integer.parseInt(value);
				}
			} else if (Boolean.TYPE.equals(type)) {
				return "true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value);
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

	/**
	 * The keys of a bundle that take a file of the department ("file:...") as value.
	 */
	public static ArrayList<String> getFileKeys(TextBundle bundle) {
		BundleKeys keys = EDITABLE_BUNDLES.get(bundle);
		return new ArrayList<String>(keys != null ? new TreeSet<String>(keys.pdfTemplates) : new TreeSet<String>());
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
			if (bundle.getValue().pdfTemplates.isEmpty()) {
				continue;
			}
			BundleText latest = bundleTextDao.findLatest(bundle.getKey(), "", departmentId);
			if (latest == null || CommonUtil.isEmptyString(latest.getText())) {
				continue;
			}
			LinkedHashMap<String, String> entries = InputFieldL10nTextUtil.parse(latest.getText());
			Iterator<String> keysIt = bundle.getValue().pdfTemplates.iterator();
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
