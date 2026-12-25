package org.phoenixctms.ctsms.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.DepartmentSettingsBundleVO;

/**
 * The settings and labels bundles a department can have texts of its own for (BundleText with a department), which take
 * precedence over the .properties files for this department only.
 */
public final class DepartmentSettings {

	/**
	 * The bundles offered for editing. A bundle belongs here only once its settings are looked up with a department;
	 * none is so far, so no department text can be saved yet.
	 */
	private final static Set<TextBundle> EDITABLE_BUNDLES = Collections.unmodifiableSet(EnumSet.noneOf(TextBundle.class));

	public static Set<TextBundle> getEditableBundles() {
		return EDITABLE_BUNDLES;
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
		if (bundle == null || !EDITABLE_BUNDLES.contains(bundle)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED, String.valueOf(bundle));
		}
		if (!isLocalized(bundle) && !CommonUtil.isEmptyString(locale)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_LOCALE_NOT_SUPPORTED, locale);
		}
		return BundleTextRevisions.checkLocale(locale);
	}

	/**
	 * The bundle with its known keys, i.e. the ones of the .properties files.
	 */
	public static DepartmentSettingsBundleVO toBundleVO(TextBundle bundle) throws IOException {
		DepartmentSettingsBundleVO result = new DepartmentSettingsBundleVO();
		result.setBundle(bundle);
		result.setLocalized(isLocalized(bundle));
		result.setKeys(new ArrayList<String>(new TreeSet<String>(
				BundleControl.getPropertiesTexts(L10nUtil.getInputFieldL10nBundleBasename(bundle), Locale.ROOT, CommonUtil.class.getClassLoader()).keySet())));
		result.setFileKeys(new ArrayList<String>()); // no setting accepts a department file yet
		return result;
	}

	private DepartmentSettings() {
	}
}
