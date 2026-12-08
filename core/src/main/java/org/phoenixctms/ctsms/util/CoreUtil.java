package org.phoenixctms.ctsms.util;

import java.awt.Dimension;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.io.Serializable;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Timestamp;
import java.text.MessageFormat;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.script.ScriptEngine;

import org.apache.commons.codec.binary.Base64;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;
import org.phoenixctms.ctsms.PrincipalStore;
import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.compare.AlphanumStringComparator;
import org.phoenixctms.ctsms.domain.Job;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.Authenticator;
import org.phoenixctms.ctsms.security.IPAddressValidation;
import org.phoenixctms.ctsms.service.shared.JobServiceImpl;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.util.diff_match_patch.Diff;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CourseCertificatePDFVO;
import org.phoenixctms.ctsms.vo.CourseParticipantListPDFVO;
import org.phoenixctms.ctsms.vo.CvPDFVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.ECRFPDFVO;
import org.phoenixctms.ctsms.vo.JournalEntryOutVO;
import org.phoenixctms.ctsms.vo.JournalExcelVO;
import org.phoenixctms.ctsms.vo.MimeTypeVO;
import org.phoenixctms.ctsms.vo.ProbandLetterPDFVO;
import org.phoenixctms.ctsms.vo.ProbandListExcelVO;
import org.phoenixctms.ctsms.vo.ReimbursementsExcelVO;
import org.phoenixctms.ctsms.vo.SearchResultExcelVO;
import org.phoenixctms.ctsms.vo.TeamMembersExcelVO;
import org.phoenixctms.ctsms.vo.VisitScheduleExcelVO;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import com.thoughtworks.xstream.XStream;

public final class CoreUtil implements ApplicationContextAware {

	public final static String OBFUSCATED_STRING = "********";
	public final static String RANDOM_ALGORITHM = "SHA1PRNG";
	//private final static String JAVASCRIPT_ENGINE_NAME = "JavaScript";
	public static final String PDF_FILENAME_EXTENSION = "pdf";
	public static final String PDF_MIMETYPE_STRING = "application/pdf"; // public for demodataprovider
	public static final String EXCEL_FILENAME_EXTENSION = "xls";
	public static final String EXCEL_MIMETYPE_STRING = "application/vnd.ms-excel";
	private final static ArrayList<String> DECIMAL_SEPARATORS = new ArrayList<String>();
	static {
		DECIMAL_SEPARATORS.add(".");
		DECIMAL_SEPARATORS.add(",");
	}
	private static final String DAO_LOAD_METHOD_NAME = "load";
	private static final String DAO_TRANSFORM_METHOD_PREFIX = "to";
	private static HashMap<Class, HashSet<String>> journalExcludedOutVOFieldMap = new HashMap<Class, HashSet<String>>();
	private static HashMap<Class, HashSet<String>> auditTrailExcludedOutVOFieldMap = new HashMap<Class, HashSet<String>>();
	static {
		addExcludedField(journalExcludedOutVOFieldMap, JournalEntryOutVO.class, "comment");
		addExcludedField(journalExcludedOutVOFieldMap, ECRFFieldValueOutVO.class, "changeComment");
		addExcludedField(journalExcludedOutVOFieldMap, CourseCertificatePDFVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, CourseParticipantListPDFVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, ReimbursementsExcelVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, VisitScheduleExcelVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, ProbandLetterPDFVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, JournalExcelVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, CourseParticipantListPDFVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, CvPDFVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, SearchResultExcelVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, ProbandListExcelVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, TeamMembersExcelVO.class, "documentData");
		addExcludedField(journalExcludedOutVOFieldMap, ECRFPDFVO.class, "documentData");
		addExcludedField(auditTrailExcludedOutVOFieldMap, ECRFFieldValueOutVO.class, "changeComment");
		addExcludedField(auditTrailExcludedOutVOFieldMap, ECRFFieldValueOutVO.class, "reasonForChange");
		addExcludedField(auditTrailExcludedOutVOFieldMap, ECRFFieldValueOutVO.class, "id");
	}
	private final static String VALUE_OBJECTS_PACKAGE_NAME = "org.phoenixctms.ctsms.vo";
	private final static String ENTITIES_PACKAGE_NAME = "org.phoenixctms.ctsms.domain";
	private final static String ENUMERATIONS_PACKAGE_NAME = "org.phoenixctms.ctsms.enumeration";
	private final static String OUT_VO_CLASS_SUFFIX = "OutVO";
	private final static String IN_VO_CLASS_SUFFIX = "InVO";
	private final static String VO_CLASS_SUFFIX = "VO";
	private final static String DAO_CLASS_SUFFIX = "Dao";
	public final static String URL_PATTERN = "^([hH][tT][tT][pP][sS]?|[fF][tT][pP])://[a-zA-Z0-9äöüÄÖÜß-]+(\\.[a-zA-Z0-9äöüÄÖÜß-]+)+([/?].+)?$"; // http://answers.oreilly.com/topic/280-how-to-validate-urls-with-regular-expressions/
	public final static String EMAIL_ADDRESS_PATTERN = "^[\\wäöüÄÖÜß-]+(\\.[\\wäöüÄÖÜß-]+)*@([a-zA-Z0-9äöüÄÖÜß-]+(\\.[a-zA-Z0-9-]+)*?\\.[a-zA-Z]{2,6}|(\\d{1,3}\\.){3}\\d{1,3})(:\\d{4})?$"; // http://regexlib.com/UserPatterns.aspx?authorId=2c58598d-b6ac-4952-9a6a-bf2e6ae7dddc
	public final static String PHONE_NUMBER_PATTERN = "\\+(9[976]\\d|8[987530]\\d|6[987]\\d|5[90]\\d|42\\d|3[875]\\d|2[98654321]\\d|9[8543210]|8[6421]|6[6543210]|5[87654321]|4[987654310]|3[9643210]|2[70]|7|1)\\d{1,14}$"; // http://stackoverflow.com/questions/2113908/what-regular-expression-will-match-valid-international-phone-numbers
	// String phoneNumberRegExp =
	// "^+(999|998|997|996|995|994|993|992|991|990|979|978|977|976|975|974|973|972|971|970|969|968|967|966|965|964|963|962|961|960|899|898|897|896|895|894|893|892|891|890|889|888|887|886|885|884|883|882|881|880|879|878|877|876|875|874|873|872|871|870|859|858|857|856|855|854|853|852|851|850|839|838|837|836|835|834|833|832|831|830|809|808|807|806|805|804|803|802|801|800|699|698|697|696|695|694|693|692|691|690|689|688|687|686|685|684|683|682|681|680|679|678|677|676|675|674|673|672|671|670|599|598|597|596|595|594|593|592|591|590|509|508|507|506|505|504|503|502|501|500|429|428|427|426|425|424|423|422|421|420|389|388|387|386|385|384|383|382|381|380|379|378|377|376|375|374|373|372|371|370|359|358|357|356|355|354|353|352|351|350|299|298|297|296|295|294|293|292|291|290|289|288|287|286|285|284|283|282|281|280|269|268|267|266|265|264|263|262|261|260|259|258|257|256|255|254|253|252|251|250|249|248|247|246|245|244|243|242|241|240|239|238|237|236|235|234|233|232|231|230|229|228|227|226|225|224|223|222|221|220|219|218|217|216|215|214|213|212|211|210|98|95|94|93|92|91|90|86|84|82|81|66|65|64|63|62|61|60|58|57|56|55|54|53|52|51|49|48|47|46|45|44|43|41|40|39|36|34|33|32|31|30|27|20|7|1)[0-9]{0,14}$";
	private final static Pattern EMAIL_ADDRESS_REGEXP = Pattern.compile(EMAIL_ADDRESS_PATTERN);
	private final static HashSet<String> PASS_DECRYPTION_METHODS = new HashSet<String>();
	static {
		// methods that return inserted data but suffer from CANNOT_DECRYPT_PROBAND when requested from untrusted hosts:
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addProband");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateProband");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addProbandTagValue");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateProbandTagValue");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addProbandStatusEntry");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateProbandStatusEntry");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addProbandContactDetailValue");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateProbandContactDetailValue");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addProbandAddress");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateProbandAddress");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addDiagnosis");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateDiagnosis");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addProcedure");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateProcedure");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addMedication");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateMedication");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addBankAccount");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateBankAccount");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.addMoneyTransfer");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.updateMoneyTransfer");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.setProbandImage");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.setProbandAddressWireTransfer");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.setMoneyTransferPaid");
		PASS_DECRYPTION_METHODS.add("org.phoenixctms.ctsms.service.proband.ProbandService.setAllMoneyTransfersPaid");
	}
	public final static HashSet<String> VO_VERSION_EQUALS_EXCLUDES = new HashSet<String>();
	static {
		VO_VERSION_EQUALS_EXCLUDES.addAll(CommonUtil.VO_EQUALS_EXCLUDES);
		VO_VERSION_EQUALS_EXCLUDES.add("*.getVersion");
		VO_VERSION_EQUALS_EXCLUDES.add("*.getModifiedUser");
		VO_VERSION_EQUALS_EXCLUDES.add("*.getModifiedTimestamp");
	}
	private static final String ENTITY_VERSION_GETTER_METHOD_NAME = CommonUtil.GET_PROPERTY_METHOD_NAME_PREFIX + "Version";
	private static final String ENTITY_VERSION_SETTER_METHOD_NAME = CommonUtil.SET_PROPERTY_METHOD_NAME_PREFIX + "Version";
	private static final String ENTITY_MODIFIED_USER_GETTER_METHOD_NAME = CommonUtil.GET_PROPERTY_METHOD_NAME_PREFIX + "ModifiedUser";
	private static final String ENTITY_MODIFIED_USER_SETTER_METHOD_NAME = CommonUtil.SET_PROPERTY_METHOD_NAME_PREFIX + "ModifiedUser";
	private static final String ENTITY_MODIFIED_TIMESTAMP_SETTER_METHOD_NAME = CommonUtil.SET_PROPERTY_METHOD_NAME_PREFIX + "ModifiedTimestamp";
	public final static Set<String> SYSTEM_MESSAGE_CODES = createSystemMessageCodeSet();
	private static String PRNG_CLASS_DESCRIPTION = "{0} ({1})";
	private final static long JOB_EXIST_VALUE_WAIT_MILLISECONDS = 1000l;
	private static ApplicationContext applicationContext;

	private static void addExcludedField(HashMap<Class, HashSet<String>> fieldMap, Class vo, String fieldName) {
		if (fieldMap.containsKey(vo)) {
			fieldMap.get(vo).add(fieldName);
		} else {
			HashSet<String> fieldNames = new HashSet<String>();
			fieldMap.put(vo, fieldNames);
			fieldNames.add(fieldName);
		}
	}

	public static boolean checkClassExists(String className) {
		try {
			Class.forName(className);
			return true;
		} catch (ClassNotFoundException e) {
		}
		return false;
	}

	public static void checkEmailAddress(String email, boolean allowResolveMailAddress) throws ServiceException {
		if (!EMAIL_ADDRESS_REGEXP.matcher(email).find()) {
			if (allowResolveMailAddress) {
				String resolveMailAddressDomainName = Settings.getString(SettingCodes.RESOLVE_MAIL_ADDRESS_DOMAIN_NAME, Bundle.SETTINGS,
						DefaultSettings.RESOLVE_MAIL_ADDRESS_DOMAIN_NAME);
				if (!CommonUtil.isEmptyString(resolveMailAddressDomainName)) {
					Pattern resolveMailAddressRegExp = Pattern.compile("^" + AssociationPath.ASSOCIATION_PATH_PATTERN + "@" + Pattern.quote(resolveMailAddressDomainName) + "$");
					if (resolveMailAddressRegExp.matcher(email).find()) {
						return;
					}
				}
			}
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_EMAIL_ADDRESS, email);
		}
	}

	public static boolean checkHostIp(String host, String ipRanges) {
		return checkHostIp(host, ipRanges, IPAddressValidation.getTrustedHosts());
	}

	/**
	 * Whether a host is within IP ranges, with the given trusted host names (e.g. those a save would result in).
	 */
	public static boolean checkHostIp(String host, String ipRanges, Map<String, String> trustedHosts) {
		if (!CommonUtil.isEmptyString(ipRanges)) {
			if (CommonUtil.isEmptyString(host)) {
				return false;
			}
			Iterator<String[]> it = IPAddressValidation.splitIpRanges(ipRanges, trustedHosts).iterator();
			boolean ipAllowed = false;
			while (it.hasNext()) {
				if (IPAddressValidation.isWithinIpRange(it.next(), host)) {
					ipAllowed = true;
					break;
				}
			}
			if (!ipAllowed) {
				return false;
			}
		}
		return true;
	}

	public static boolean checkHostIp(String host) {
		return checkHostIp(host, Settings.getString(SettingCodes.TRUSTED_IP_RANGES, Bundle.SETTINGS, DefaultSettings.TRUSTED_IP_RANGES));
	}

	public static boolean checkSupportedLocale(String language) {
		Locale locale = CommonUtil.localeFromString(language);
		Iterator<Locale> it = getSupportedLocales().iterator();
		while (it.hasNext()) {
			if (it.next().equals(locale)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * The language of the first of the given locales (e.g. from an Accept-Language
	 * header, ordered by preference) that is a supported locale.
	 *
	 * @return the language code, or null if none is supported
	 */
	public static String getFirstSupportedLanguage(Collection<Locale> locales) {
		if (locales != null) {
			Iterator<Locale> it = locales.iterator();
			while (it.hasNext()) {
				Locale locale = it.next();
				String language = locale == null ? null : locale.getLanguage();
				if (!CommonUtil.isEmptyString(language) && checkSupportedLocale(language)) {
					return language;
				}
			}
		}
		return null;
	}

	public static boolean checkSystemLocale(String language) {
		Locale locale = CommonUtil.localeFromString(language);
		Locale[] availableLocales = Locale.getAvailableLocales();
		for (int i = 0; i < availableLocales.length; i++) {
			if (availableLocales[i].equals(locale)) {
				return true;
			}
		}
		return false;
	}

	public static boolean checkTimeZone(String timeZoneID) {
		if (timeZoneID != null && ZoneId.SHORT_IDS.containsKey(timeZoneID)) {
			// deprecated three-letter ID, no longer listed but still accepted for existing settings
			return true;
		}
		TimeZone timeZone = CommonUtil.timeZoneFromString(timeZoneID);
		Iterator<TimeZone> it = getTimeZones().iterator();
		while (it.hasNext()) {
			if (it.next().equals(timeZone)) {
				return true;
			}
		}
		return false;
	}

	public static void clearUserContext() {
		PrincipalStore.set(null);
	}

	public static Map createEmptyTemplateModel() {
		return new HashMap<String, Object>();
	}

	public static String createExternalFileName(String prefix, String fileName) {
		FilePathSplitter filePath = new FilePathSplitter(fileName); //for extension only
		StringBuilder result = new StringBuilder();
		if (prefix != null && prefix.length() > 0) {
			result.append(prefix);
		}
		result.append(CommonUtil.generateUUID());
		String extension = filePath.getExtension();
		if (extension != null && extension.length() > 0) {
			result.append(".");
			result.append(extension);
		}
		return result.toString();
	}

	public static FileInputStream createFileServiceFileInputStream(String fileName) throws FileNotFoundException, IllegalArgumentException, IOException {
		return new FileInputStream(getFileServiceExternalFilename(fileName));
	}

	private final static Set<String> createSystemMessageCodeSet() {
		Field[] fields = SystemMessageCodes.class.getDeclaredFields();
		TreeSet<String> codes = new TreeSet<String>();
		for (int i = 0; i < fields.length; i++) {
			String code = null;
			try {
				code = (String) fields[i].get(null);
			} catch (Exception e) {
			}
			if (!CommonUtil.isEmptyString(code)) {
				codes.add(code);
			}
		}
		return codes;
	}

	public static Object deserialize(byte[] serialized) throws IOException, ClassNotFoundException {
		ByteArrayInputStream buffer = new ByteArrayInputStream(serialized);
		ObjectInputStream objectStream = new ObjectInputStream(buffer);
		Object value = objectStream.readObject();
		objectStream.close();
		buffer.close();
		return value;
	}

	private static String dumpAuditTrailVo(ArrayList<KeyValueString> voFields, Object vo, boolean enumerateEntities, boolean omitFields) throws Exception {
		StringBuilder result = new StringBuilder();
		String lineSeparator = Settings.getString(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_LINE_SEPARATOR, Bundle.SETTINGS,
				DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_LINE_SEPARATOR);
		String lineFormat = Settings.getString(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_SINGLE_LINE, Bundle.SETTINGS, DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_SINGLE_LINE);
		String multiLineHeadFormat = Settings.getString(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_MULTI_LINE_HEAD, Bundle.SETTINGS,
				DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_MULTI_LINE_HEAD);
		String multiLineTailFormat = Settings.getString(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_MULTI_LINE_TAIL, Bundle.SETTINGS,
				DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_MULTI_LINE_TAIL);
		boolean normalizeMultiLineSeparator = Settings.getBoolean(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_NORMALIZE_MULTI_LINE_SEPARATOR, Bundle.SETTINGS,
				DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_NORMALIZE_MULTI_LINE_SEPARATOR);
		String indent = Settings.getString(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_INDENT, Bundle.SETTINGS, DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_INDENT);
		String datetimePattern = Settings.getString(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_DATETIME_PATTERN, Bundle.SETTINGS,
				DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_DATETIME_PATTERN);
		String datePattern = Settings.getString(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_DATE_PATTERN, Bundle.SETTINGS, DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_DATE_PATTERN);
		String timePattern = Settings.getString(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_TIME_PATTERN, Bundle.SETTINGS, DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_TIME_PATTERN);
		boolean skipEmptyFields = Settings.getBoolean(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_SKIP_EMPTY_FIELDS, Bundle.SETTINGS,
				DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_SKIP_EMPTY_FIELDS);
		boolean skipFieldsWithoutLocalization = Settings.getBoolean(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_SKIP_FIELDS_WITHOUT_LOCALIZATION, Bundle.SETTINGS,
				DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_SKIP_FIELDS_WITHOUT_LOCALIZATION);
		ArrayList<String> referenceFields = new ArrayList<String>();
		ArrayList<String> deferredCollectionMapFields = new ArrayList<String>();
		Iterator<KeyValueString> voFieldIt = voFields.iterator();
		while (voFieldIt.hasNext()) {
			KeyValueString keyValuePair = voFieldIt.next();
			Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(vo).iterator();
			while (indexesKeysIt.hasNext()) {
				ArrayList<Object> indexesKeys = indexesKeysIt.next();
				String key = keyValuePair.getKey(indexesKeys);
				if (!skipFieldsWithoutLocalization || L10nUtil.containsAuditTrailChangeCommentFieldLabel(Locales.AUDIT_TRAIL, key)) {
					String value = keyValuePair.getValue(Locales.AUDIT_TRAIL, vo, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities, omitFields);
					if (!skipEmptyFields || (value != null && value.length() > 0)) {
						StringBuilder indentation = new StringBuilder();
						for (int i = 0; i < keyValuePair.getIndentation(); i++) {
							indentation.append(indent);
						}
						String line = formatDumpLine(L10nUtil.getAuditTrailChangeCommentFieldLabel(Locales.AUDIT_TRAIL, key),
								value,
								lineFormat,
								multiLineHeadFormat,
								multiLineTailFormat,
								indentation.toString(),
								indent,
								lineSeparator,
								normalizeMultiLineSeparator);
						if (indexesKeys.size() > 0) {
							deferredCollectionMapFields.add(line);
						} else {
							referenceFields.add(line);
						}
					}
				}
			}
		}
		AlphanumStringComparator stringComparator = new AlphanumStringComparator(true);
		Collections.sort(referenceFields, stringComparator);
		Iterator<String> referenceFieldsIt = referenceFields.iterator();
		while (referenceFieldsIt.hasNext()) {
			if (result.length() > 0) {
				result.append(lineSeparator);
			}
			result.append(referenceFieldsIt.next());
		}
		Collections.sort(deferredCollectionMapFields, stringComparator);
		Iterator<String> deferredCollectionMapFieldsIt = deferredCollectionMapFields.iterator();
		while (deferredCollectionMapFieldsIt.hasNext()) {
			if (result.length() > 0) {
				result.append(lineSeparator);
			}
			result.append(deferredCollectionMapFieldsIt.next());
		}
		return result.toString();
	}

	private static String dumpJournalVo(ArrayList<KeyValueString> voFields, Object vo, boolean enumerateEntities, boolean omitFields) throws Exception {
		StringBuilder result = new StringBuilder();
		String lineSeparator = Settings.getString(SettingCodes.JOURNAL_ENTRY_COMMENT_LINE_SEPARATOR, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_LINE_SEPARATOR);
		String lineFormat = Settings.getString(SettingCodes.JOURNAL_ENTRY_COMMENT_SINGLE_LINE, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_SINGLE_LINE);
		String multiLineHeadFormat = Settings.getString(SettingCodes.JOURNAL_ENTRY_COMMENT_MULTI_LINE_HEAD, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_MULTI_LINE_HEAD);
		String multiLineTailFormat = Settings.getString(SettingCodes.JOURNAL_ENTRY_COMMENT_MULTI_LINE_TAIL, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_MULTI_LINE_TAIL);
		boolean normalizeMultiLineSeparator = Settings.getBoolean(SettingCodes.JOURNAL_ENTRY_COMMENT_NORMALIZE_MULTI_LINE_SEPARATOR, Bundle.SETTINGS,
				DefaultSettings.JOURNAL_ENTRY_COMMENT_NORMALIZE_MULTI_LINE_SEPARATOR);
		String indent = Settings.getString(SettingCodes.JOURNAL_ENTRY_COMMENT_INDENT, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_INDENT);
		String datetimePattern = Settings.getString(SettingCodes.JOURNAL_ENTRY_COMMENT_DATETIME_PATTERN, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_DATETIME_PATTERN);
		String datePattern = Settings.getString(SettingCodes.JOURNAL_ENTRY_COMMENT_DATE_PATTERN, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_DATE_PATTERN);
		String timePattern = Settings.getString(SettingCodes.JOURNAL_ENTRY_COMMENT_TIME_PATTERN, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_TIME_PATTERN);
		boolean skipEmptyFields = Settings.getBoolean(SettingCodes.JOURNAL_ENTRY_COMMENT_SKIP_EMPTY_FIELDS, Bundle.SETTINGS,
				DefaultSettings.JOURNAL_ENTRY_COMMENT_SKIP_EMPTY_FIELDS);
		boolean skipFieldsWithoutLocalization = Settings.getBoolean(SettingCodes.JOURNAL_ENTRY_COMMENT_SKIP_FIELDS_WITHOUT_LOCALIZATION, Bundle.SETTINGS,
				DefaultSettings.JOURNAL_ENTRY_COMMENT_SKIP_FIELDS_WITHOUT_LOCALIZATION);
		ArrayList<String> referenceFields = new ArrayList<String>();
		ArrayList<String> deferredCollectionMapFields = new ArrayList<String>();
		Iterator<KeyValueString> voFieldIt = voFields.iterator();
		while (voFieldIt.hasNext()) {
			KeyValueString keyValuePair = voFieldIt.next();
			Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(vo).iterator();
			while (indexesKeysIt.hasNext()) {
				ArrayList<Object> indexesKeys = indexesKeysIt.next();
				String key = keyValuePair.getKey(indexesKeys);
				if (!skipFieldsWithoutLocalization || L10nUtil.containsSystemMessageCommentFieldLabel(Locales.JOURNAL, key)) {
					String value = keyValuePair.getValue(Locales.JOURNAL, vo, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities, omitFields);
					if (!skipEmptyFields || (value != null && value.length() > 0)) {
						StringBuilder indentation = new StringBuilder();
						for (int i = 0; i < keyValuePair.getIndentation(); i++) {
							indentation.append(indent);
						}
						String line = formatDumpLine(L10nUtil.getSystemMessageCommentFieldLabel(Locales.JOURNAL, key),
								value,
								lineFormat,
								multiLineHeadFormat,
								multiLineTailFormat,
								indentation.toString(),
								indent,
								lineSeparator,
								normalizeMultiLineSeparator);
						if (indexesKeys.size() > 0) {
							deferredCollectionMapFields.add(line);
						} else {
							referenceFields.add(line);
						}
					}
				}
			}
		}
		AlphanumStringComparator stringComparator = new AlphanumStringComparator(true);
		Collections.sort(referenceFields, stringComparator);
		Iterator<String> referenceFieldsIt = referenceFields.iterator();
		while (referenceFieldsIt.hasNext()) {
			if (result.length() > 0) {
				result.append(lineSeparator);
			}
			result.append(referenceFieldsIt.next());
		}
		Collections.sort(deferredCollectionMapFields, stringComparator);
		Iterator<String> deferredCollectionMapFieldsIt = deferredCollectionMapFields.iterator();
		while (deferredCollectionMapFieldsIt.hasNext()) {
			if (result.length() > 0) {
				result.append(lineSeparator);
			}
			result.append(deferredCollectionMapFieldsIt.next());
		}
		return result.toString();
	}

	public static Date forceDate(Date timestamp) {
		if (timestamp != null) {
			return new Date(timestamp.getTime());
		} else {
			return null;
		}
	}

	private static String formatDumpLine(String key, String value, String lineFormat, String multiLineHeadFormat, String multiLineTailFormat,
			String indentation, String indent, String lineSeparator, boolean normalizeLineSeparator) {
		if (CommonUtil.isMultiLineString(value)) {
			StringBuilder result = new StringBuilder(MessageFormat.format(multiLineHeadFormat, indentation, key, lineSeparator));
			String[] lines = CommonUtil.splitMultiLineString(value, true);
			for (int i = 0; i < lines.length; i = i + 2) {
				result.append(MessageFormat.format(multiLineTailFormat, indentation, indent, lines[i]));
				if (i < lines.length - 1) {
					if (normalizeLineSeparator) {
						result.append(lineSeparator);
					} else {
						result.append(lines[i + 1]);
					}
				}
			}
			return result.toString();
		} else {
			return MessageFormat.format(lineFormat, indentation, key, value);
		}
	}

	public static String getAuditTrailChangeCommentContent(Object vo, Object original, boolean excludeEncryptedFields) throws Exception {
		if (vo != null) { // department password change message sets a null user for journal comment...
			boolean enumerateEntities = Settings.getBoolean(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_ENUMERATE_ENTITIES, Bundle.SETTINGS,
					DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_ENUMERATE_ENTITIES);
			ArrayList<KeyValueString> voFields = KeyValueString
					.getKeyValuePairs(vo.getClass(),
							Settings.getInt(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_VO_DEPTH, Bundle.SETTINGS, DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_VO_DEPTH),
							excludeEncryptedFields,
							auditTrailExcludedOutVOFieldMap,
							enumerateEntities,
							Settings.getBoolean(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_ENUMERATE_REFERENCES, Bundle.SETTINGS,
									DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_ENUMERATE_REFERENCES),
							Settings.getBoolean(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_ENUMERATE_COLLECTIONS, Bundle.SETTINGS,
									DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_ENUMERATE_COLLECTIONS),
							Settings.getBoolean(SettingCodes.AUDIT_TRAIL_CHANGE_COMMENT_ENUMERATE_MAPS, Bundle.SETTINGS, DefaultSettings.AUDIT_TRAIL_CHANGE_COMMENT_ENUMERATE_MAPS),
							AssociationPath.ASSOCIATION_PATH_SEPARATOR,
							false);
			String voDump = dumpAuditTrailVo(voFields, vo, enumerateEntities, excludeEncryptedFields);
			if (original != null) {
				if (vo.getClass().equals(original.getClass())) {
					String originalDump = dumpAuditTrailVo(voFields, original, enumerateEntities, excludeEncryptedFields);
					diff_match_patch diff = new diff_match_patch();
					LinkedList<Diff> diffs = diff.diff_main(originalDump, voDump, true);
					diff.diff_cleanupSemantic(diffs);
					diff.diff_cleanupEfficiency(diffs);
					if (CommonUtil.HTML_AUDIT_TRAIL_CHANGE_COMMENTS) {
						return diff.diff_prettyHtml(diffs, false);
					} else {
						return diff.diff_text(diffs);
					}
				} else {
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.DIFFERRING_ORIGINAL_AND_UPDATED_VO_TYPES,
							DefaultMessages.DIFFERRING_ORIGINAL_AND_UPDATED_VO_TYPES, new Object[] { original.getClass().toString(), vo.getClass().toString() }));
				}
			} else {
				if (CommonUtil.HTML_AUDIT_TRAIL_CHANGE_COMMENTS) {
					return diff_match_patch.escapeHtml(voDump, false);
				} else {
					return voDump;
				}
			}
		}
		return "";
	}

	public static Method getDaoInVOTransformMethod(String entityName, Object dao) throws Exception {
		return getDaoTransformMethod(entityName, IN_VO_CLASS_SUFFIX, dao);
	}

	public static Method getDaoLoadMethod(Object dao) throws NoSuchMethodException, SecurityException {
		return dao.getClass().getMethod(DAO_LOAD_METHOD_NAME, Long.class);
	}

	public static String getDaoNameFromEntityName(String entityName) {
		StringBuilder daoName = new StringBuilder(entityName);
		daoName.append(DAO_CLASS_SUFFIX);
		return daoName.toString();
	}

	public static Method getDaoOutVOTransformMethod(String entityName, Object dao) throws Exception {
		return getDaoTransformMethod(entityName, OUT_VO_CLASS_SUFFIX, dao);
	}

	private static Method getDaoTransformMethod(String entityName, String voTypeSuffix, Object dao) throws Exception {
		return AssociationPath.findMethod(DAO_TRANSFORM_METHOD_PREFIX + getValueObjectNameFromEntityName(entityName, voTypeSuffix),
				getDaoTransformMethodTransfilter(getEntityClassNameFromEntityName(entityName)),
				false, dao.getClass().getMethods());
	}

	private final static MethodTransfilter getDaoTransformMethodTransfilter(final String entityClassName) {
		return new MethodTransfilter() {

			@Override
			public boolean include(Method method) {
				Class<?>[] parameterTypes = method.getParameterTypes();
				return parameterTypes.length == 1 && parameterTypes[0].getName().equals(entityClassName);
			}
		};
	}

	public static Method getDaoVOTransformMethod(String entityName, Object dao) throws Exception {
		return getDaoTransformMethod(entityName, VO_CLASS_SUFFIX, dao);
	}

	public static Collection<String> getDateFormats() {
		return Settings.getBundleMap(Bundle.DATE_FORMATS, true).values();
	}

	public static ArrayList<String> getDecimalSeparatos() {
		return new ArrayList<String>(CoreUtil.DECIMAL_SEPARATORS);
	}

	private static String getEntityClassNameFromEntityName(String entityName) {
		StringBuilder entityClassName = new StringBuilder(ENTITIES_PACKAGE_NAME);
		entityClassName.append(".");
		entityClassName.append(entityName);
		return entityClassName.toString();
	}

	public static String getEnumerationClassName(String enumName) {
		StringBuilder enumClassName = new StringBuilder(ENUMERATIONS_PACKAGE_NAME);
		enumClassName.append(".");
		enumClassName.append(enumName);
		return enumClassName.toString();
	}

	public static Object getEnumerationItem(String enumName, String enumItemName) throws Exception {
		return Class.forName(CoreUtil.getEnumerationClassName(enumName)).getMethod("fromString", String.class).invoke(null, enumItemName);
	}

	public static String getEnumerationValueObjectName(String enumName) {
		StringBuilder enumVoName = new StringBuilder(enumName);
		enumVoName.append(VO_CLASS_SUFFIX);
		return enumVoName.toString();
	}

	public static MimeTypeVO getExcelMimeType() {
		MimeTypeVO excel = new MimeTypeVO();
		excel.setMimeType(EXCEL_MIMETYPE_STRING);
		if (CommonUtil.FILE_EXTENSION_REGEXP_MODE) {
			excel.setFileNameExtensions(EXCEL_FILENAME_EXTENSION);
		} else {
			excel.setFileNameExtensions("*." + EXCEL_FILENAME_EXTENSION);
		}
		return excel;
	}

	public static String getExternalFileDirectoryPrefix(FileModule module) {
		StringBuilder result = new StringBuilder();
		result.append(module.getValue());
		result.append(java.io.File.separator);
		return result.toString();
	}

	public static String getFileServiceExternalFilename(String fileName) throws IllegalArgumentException, IOException {
		return (new java.io.File(Settings.getDirectory(SettingCodes.EXTERNAL_FILE_DATA_DIR, Bundle.SETTINGS, DefaultSettings.EXTERNAL_FILE_DATA_DIR),
				CommonUtil.sanitizeFilePath(fileName))).getCanonicalPath();
	}

	public static String getHost() {
		return getUserContext().getHost();
	}

	public static Dimension getImageDimension(byte[] imageData) {
		if (imageData != null && imageData.length > 0) {
			ImageInputStream in = null;
			try {
				in = ImageIO.createImageInputStream(new ByteArrayInputStream(imageData));
				final Iterator readers = ImageIO.getImageReaders(in);
				if (readers.hasNext()) {
					ImageReader reader = (ImageReader) readers.next();
					try {
						reader.setInput(in);
						return new Dimension(reader.getWidth(0), reader.getHeight(0));
					} finally {
						reader.dispose();
					}
				}
			} catch (Exception e) {
			} finally {
				if (in != null) {
					try {
						in.close();
					} catch (IOException e) {
					}
				}
			}
		}
		return null;
	}

	public static String getInVOClassNameFromEntityName(String entityName) {
		return getValueObjectClassNameFromEntityName(entityName, IN_VO_CLASS_SUFFIX);
	}

	public static ScriptEngine getJsEngine() {
		//ScriptEngineManager manager = new ScriptEngineManager();
		//return manager.getEngineByName(JAVASCRIPT_ENGINE_NAME);
		NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
		return factory.getScriptEngine();
	}

	public static Password getLastPassword() {
		return getUserContext().getLastPassword();
	}

	public static <E> long getNewVersionChecked(E original, long modifiedVersion) throws Exception {
		if (original != null) {
			long originalVersion = ((Long) original.getClass().getMethod(ENTITY_VERSION_GETTER_METHOD_NAME).invoke(original)).longValue();
			if (modifiedVersion != originalVersion) {
				User originalModifiedUser = (User) original.getClass().getMethod(ENTITY_MODIFIED_USER_GETTER_METHOD_NAME).invoke(original);
				if (originalModifiedUser == null) {
					// written by an upgrade script, not by a user (e.g. a site):
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_WAS_MODIFIED_SINCE_NO_USER);
				}
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_WAS_MODIFIED_SINCE, originalModifiedUser.getName());
			}
			return originalVersion + 1l;
		} else {
			if (modifiedVersion != 0l) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_VERSION_NOT_ZERO);
			}
			return 0l;
		}
	}

	public static String getOutVOClassNameFromEntityName(String entityName) {
		return getValueObjectClassNameFromEntityName(entityName, OUT_VO_CLASS_SUFFIX);
	}

	public static MimeTypeVO getPDFMimeType() {
		MimeTypeVO pdf = new MimeTypeVO();
		pdf.setMimeType(PDF_MIMETYPE_STRING);
		if (CommonUtil.FILE_EXTENSION_REGEXP_MODE) {
			pdf.setFileNameExtensions(PDF_FILENAME_EXTENSION);
		} else {
			pdf.setFileNameExtensions("*." + PDF_FILENAME_EXTENSION);
		}
		return pdf;
	}

	public static String getPrngClassDescription(Random random) {
		return MessageFormat.format(PRNG_CLASS_DESCRIPTION, random.getClass().getCanonicalName(), System.getProperty("java.version"));
	}

	public static Class getPropertyClass(Class entity, String propertyName) {
		if (propertyName != null && propertyName.length() > 0 && entity != null) {
			Method[] methods = entity.getMethods();
			String setterName = "set" + CommonUtil.capitalizeFirstChar(propertyName, true);
			String adderName = "add" + CommonUtil.capitalizeFirstChar(propertyName, true);
			if (methods != null) {
				Method setterMethod = null;
				Method adderMethod = null;
				for (int i = 0; i < methods.length; i++) {
					String methodName = methods[i].getName();
					if (methodName.equals(setterName)) {
						Class[] parameterTypes = methods[i].getParameterTypes();
						if (parameterTypes != null && parameterTypes.length == 1) {
							setterMethod = methods[i];
							if (adderMethod != null) {
								break;
							}
						}
					} else if (methodName.equals(adderName)) {
						Class[] parameterTypes = methods[i].getParameterTypes();
						if (parameterTypes != null && parameterTypes.length == 1) {
							adderMethod = methods[i];
							if (setterMethod != null) {
								break;
							}
						}
					}
				}
				if (adderMethod != null) {
					return adderMethod.getParameterTypes()[0];
				}
				if (setterMethod != null) {
					return setterMethod.getParameterTypes()[0];
				}
			}
		}
		// cannot determine property class.....
		throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.PROPERTY_NOT_FOUND_OR_INVALID_TYPE, DefaultMessages.PROPERTY_NOT_FOUND_OR_INVALID_TYPE, new Object[] {
				propertyName, entity == null ? null : entity.toString() }));
	}

	public static String getServiceMethodName(Method method) {
		StringBuilder result = new StringBuilder(method.getDeclaringClass().getName());
		result.append(AssociationPath.ASSOCIATION_PATH_SEPARATOR);
		result.append(method.getName());
		return result.toString();
	}

	public static String getServiceMethodName(Class<?> serviceClass, String methodName) {
		return serviceClass.getName() + AssociationPath.ASSOCIATION_PATH_SEPARATOR + methodName;
	}

	public static String getStackTrace(Throwable t) {
		final Writer result = new StringWriter();
		final PrintWriter printWriter = new PrintWriter(result);
		t.printStackTrace(printWriter);
		return result.toString();
	}

	public static <T> ArrayList<T> getSubList(List<T> list, int offset, int count) {
		if (list != null && offset >= 0 && count >= 0) {
			ArrayList<T> result = new ArrayList<T>(count);
			for (int i = offset; (i < offset + count) && (i < list.size()); i++) {
				result.add(list.get(i));
			}
			return result;
		} else {
			return new ArrayList<T>();
		}
	}

	public static ArrayList<Locale> getSupportedLocales() {
		ArrayList<String> localeList = Settings.getStringList(SettingCodes.SUPPORTED_LOCALES, Settings.Bundle.SETTINGS, null);
		ArrayList<Locale> locales = new ArrayList<Locale>(localeList.size());
		Iterator<String> it = localeList.iterator();
		while (it.hasNext()) {
			locales.add(CommonUtil.localeFromString(it.next()));
		}
		return locales;
	}

	public static String getSystemMessageCommentContent(Object vo, Object original, boolean excludeEncryptedFields) throws Exception {
		if (vo != null) { // department password change message sets a null user for journal comment...
			boolean enumerateEntities = Settings.getBoolean(SettingCodes.JOURNAL_ENTRY_COMMENT_ENUMERATE_ENTITIES, Bundle.SETTINGS,
					DefaultSettings.JOURNAL_ENTRY_COMMENT_ENUMERATE_ENTITIES);
			ArrayList<KeyValueString> voFields = KeyValueString.getKeyValuePairs(vo.getClass(),
					Settings.getInt(SettingCodes.JOURNAL_ENTRY_COMMENT_VO_DEPTH, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_VO_DEPTH),
					excludeEncryptedFields,
					journalExcludedOutVOFieldMap,
					enumerateEntities,
					Settings.getBoolean(SettingCodes.JOURNAL_ENTRY_COMMENT_ENUMERATE_REFERENCES, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_ENUMERATE_REFERENCES),
					Settings.getBoolean(SettingCodes.JOURNAL_ENTRY_COMMENT_ENUMERATE_COLLECTIONS, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_ENUMERATE_COLLECTIONS),
					Settings.getBoolean(SettingCodes.JOURNAL_ENTRY_COMMENT_ENUMERATE_MAPS, Bundle.SETTINGS, DefaultSettings.JOURNAL_ENTRY_COMMENT_ENUMERATE_MAPS),
					AssociationPath.ASSOCIATION_PATH_SEPARATOR,
					false);
			String voDump = dumpJournalVo(voFields, vo, enumerateEntities, excludeEncryptedFields);
			if (original != null) {
				if (vo.getClass().equals(original.getClass())) {
					String originalDump = dumpJournalVo(voFields, original, enumerateEntities, excludeEncryptedFields);
					diff_match_patch diff = new diff_match_patch();
					LinkedList<Diff> diffs = diff.diff_main(originalDump, voDump, true);
					diff.diff_cleanupSemantic(diffs);
					diff.diff_cleanupEfficiency(diffs);
					if (CommonUtil.HTML_SYSTEM_MESSAGES_COMMENTS) {
						return diff.diff_prettyHtml(diffs, false);
					} else {
						return diff.diff_text(diffs);
					}
				} else {
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.DIFFERRING_ORIGINAL_AND_UPDATED_VO_TYPES,
							DefaultMessages.DIFFERRING_ORIGINAL_AND_UPDATED_VO_TYPES, new Object[] { original.getClass().toString(), vo.getClass().toString() }));
				}
			} else {
				if (CommonUtil.HTML_SYSTEM_MESSAGES_COMMENTS) {
					return diff_match_patch.escapeHtml(voDump, false);
				} else {
					return voDump;
				}
			}
		}
		return "";
	}

	public static ArrayList<TimeZone> getTimeZones() {
		return getTimeZones(TimeZone.getAvailableIDs());
	}

	private static ArrayList<TimeZone> getTimeZones(String[] availableIDs) {
		ArrayList<TimeZone> result;
		if (availableIDs != null && availableIDs.length > 0) {
			result = new ArrayList<TimeZone>(availableIDs.length);
			for (int i = 0; i < availableIDs.length; i++) {
				// skip the deprecated three-letter IDs (EST, PST, MIT, ...): Java 25 logs a warning for each,
				// and they are ambiguous aliases of the region IDs that are listed anyway
				if (ZoneId.SHORT_IDS.containsKey(availableIDs[i])) {
					continue;
				}
				result.add(CommonUtil.timeZoneFromString(availableIDs[i]));
			}
		} else {
			result = new ArrayList<TimeZone>();
		}
		return result;
	}

	public static User getUser() {
		return getUserContext().getUser();
	}

	public static UserContext getUserContext() {
		UserContext userContext = (UserContext) PrincipalStore.get();
		if (userContext == null) {
			userContext = new UserContext();
			PrincipalStore.set(userContext);
		}
		return userContext;
	}

	private static String getValueObjectClassNameFromEntityName(String entityName, String voTypeSuffix) {
		StringBuilder voClassName = new StringBuilder(VALUE_OBJECTS_PACKAGE_NAME);
		voClassName.append(".");
		voClassName.append(getValueObjectNameFromEntityName(entityName, voTypeSuffix));
		return voClassName.toString();
	}

	public static String getValueObjectNameFromEntityName(String entityName, String voTypeSuffix) {
		StringBuilder voName = new StringBuilder(entityName);
		voName.append(voTypeSuffix);
		return voName.toString();
	}

	public static String getVOClassNameFromEntityName(String entityName) {
		return getValueObjectClassNameFromEntityName(entityName, VO_CLASS_SUFFIX);
	}

	public static boolean isEnumerationClass(String name) {
		return CommonUtil.isEnumerationClass(name);
	}

	public static boolean isPassDecryption() {
		UserContext userContext = getUserContext();
		if (CommonUtil.isEmptyString(userContext.getRealm()) || CommonUtil.EXEC_REALM.equals(userContext.getRealm())) {
			// skip trusted host check when using exec tools:
			return userContext.getInheritedUser().isDecrypt();
		} else if (PASS_DECRYPTION_METHODS.contains(userContext.getMethodName())
				&& Settings.getBoolean(SettingCodes.SIGNUP_FROM_UNTRUSTED_HOSTS, Bundle.SETTINGS, DefaultSettings.SIGNUP_FROM_UNTRUSTED_HOSTS)) {
			// skip trusted host check for method used by signup (if enabled):
			return userContext.getInheritedUser().isDecrypt();
		} else {
			if (userContext.getInheritedUser().isDecryptUntrusted()
					&& Settings.getBoolean(SettingCodes.DECRYPT_FROM_UNTRUSTED_HOSTS, Bundle.SETTINGS, DefaultSettings.DECRYPT_FROM_UNTRUSTED_HOSTS)) {
				return true;
			} else if (userContext.getInheritedUser().isDecrypt() && userContext.isTrustedHost()) {
				return true;
			} else {
				return false;
			}
		}
	}

	public static <E> void modifyVersion(E original, E modified, Timestamp now, User modifiedUser) throws Exception {
		if (original == null) {
			Long id = CommonUtil.getEntityId(modified);
			if (id != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_ID_NOT_NULL, id.toString());
			}
		}
		long modifiedVersion = ((Long) modified.getClass().getMethod(ENTITY_VERSION_GETTER_METHOD_NAME).invoke(modified)).longValue();
		long newVersion = getNewVersionChecked(original, modifiedVersion);
		updateEntity(modified, newVersion, now, modifiedUser);
	}

	public static void modifyVersion(Object entity, long version, Timestamp now, User modifiedUser) throws Exception {
		long newVersion = getNewVersionChecked(entity, version);
		updateEntity(entity, newVersion, now, modifiedUser);
	}

	public static void modifyVersion(Object newEntity, Timestamp now, User modifiedUser) throws Exception {
		modifyVersion(null, newEntity, now, modifiedUser);
	}

	public static byte[] serialize(Serializable value) throws IOException {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		ObjectOutputStream objectStream = new ObjectOutputStream(buffer);
		objectStream.writeObject(value);
		objectStream.close();
		return buffer.toByteArray();
	}

	public static void setUser(AuthenticationVO auth, UserDao userDao) {
		User user = null;
		if (auth != null) {
			try {
				user = (User) userDao.searchUniqueName(UserDao.TRANSFORM_NONE, auth.getUsername());
			} catch (Throwable t) {
			}
		}
		getUserContext().setUser(user, userDao.toUserInheritedVO(user));
	}

	public static String toXML(Object obj, boolean excludeEncryptedFields) throws Exception {
		XStream xstream = new XStream();
		if (excludeEncryptedFields) {
			OmittedFields.omitFields(xstream);
		}
		xstream.setMode(XStream.ID_REFERENCES);
		return xstream.toXML(obj);
	}

	private static <E> void updateEntity(E entity, long newVersion, Timestamp now, User modifiedUser) throws Exception {
		entity.getClass().getMethod(ENTITY_VERSION_SETTER_METHOD_NAME, long.class).invoke(entity, newVersion);
		entity.getClass().getMethod(ENTITY_MODIFIED_TIMESTAMP_SETTER_METHOD_NAME, Timestamp.class).invoke(entity, now);
		entity.getClass().getMethod(ENTITY_MODIFIED_USER_SETTER_METHOD_NAME, User.class).invoke(entity, modifiedUser);
	}

	private static String getJobJwt(Authenticator authenticator) throws Exception {
		return authenticator.buildJwtFromUserContext(Settings.getLongNullable(SettingCodes.JOB_JWT_VALIDITY_SECS, Bundle.SETTINGS, DefaultSettings.JOB_JWT_VALIDITY_SECS));
	}

	/**
	 * The environment variable a job process gets the JWT of the user who runs it in (DBTool and the bulk-processor
	 * job scripts read it when no credentials are given). Unlike a command line argument, the environment of a process
	 * is visible to processes of the same OS user only.
	 */
	public final static String JOB_JWT_ENVIRONMENT_VARIABLE = "CTSMS_JWT";

	/**
	 * A job's command line, and the JWT it runs with (passed in the environment).
	 */
	public final static class JobCommand {

		private final String[] arguments;
		private final String jwt;

		private JobCommand(String[] arguments, String jwt) {
			this.arguments = arguments;
			this.jwt = jwt;
		}

		public String[] getArguments() {
			return arguments;
		}

		public String getJwt() {
			return jwt;
		}
	}

	/**
	 * The DBTool command (setting db_tool) with the given arguments, e.g. for the job dispatcher starting one DBTool per department.
	 */
	public static String[] getDbToolCommand(String... arguments) {
		ArrayList<String> command = new ArrayList<String>(Arrays.asList(splitCommand(Settings.getString(SettingCodes.DB_TOOL, Bundle.SETTINGS, DefaultSettings.DB_TOOL))));
		command.addAll(Arrays.asList(arguments));
		return command.toArray(new String[command.size()]);
	}

	public static Process launchJob(AuthenticationVO auth, Job job, boolean blocking, Authenticator authenticator) throws IllegalArgumentException {
		return runJobCommand(getJobCommand(auth, job, authenticator), blocking);
	}

	/**
	 * Starts a job command built by {@link #getJobCommand}. It needs no database session, so a job run by the
	 * DBTool job dispatcher does not keep a transaction open while it runs.
	 */
	public static Process runJobCommand(JobCommand command, boolean blocking) throws IllegalArgumentException {
		try {
			HashMap<String, String> environment = new HashMap<String, String>();
			environment.put(JOB_JWT_ENVIRONMENT_VARIABLE, command.getJwt());
			return runProcess(command.getArguments(), environment, blocking);
		} catch (Exception e) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.START_JOB_ERROR, DefaultMessages.START_JOB_ERROR,
					new Object[] { e.getMessage() }), e);
		}
	}

	/**
	 * The command line of a job, with a JWT of the authenticated user. Needs a database session: the JWT is
	 * signed with the key of the user's department. The JWT is also the placeholder {4} of command formats that
	 * still pass it as an argument (-auth={4}).
	 */
	public static JobCommand getJobCommand(AuthenticationVO auth, Job job, Authenticator authenticator) throws IllegalArgumentException {
		Long id;
		switch (job.getType().getModule()) {
			case TRIAL_JOB:
				id = job.getTrial().getId();
				break;
			case PROBAND_JOB:
				id = job.getProband().getId();
				break;
			case INPUT_FIELD_JOB:
				id = job.getInputField().getId();
				break;
			case DEPARTMENT_JOB:
				id = job.getDepartment().getId();
				break;
			case INVENTORY_CRITERIA_JOB:
			case STAFF_CRITERIA_JOB:
			case COURSE_CRITERIA_JOB:
			case TRIAL_CRITERIA_JOB:
			case INPUT_FIELD_CRITERIA_JOB:
			case PROBAND_CRITERIA_JOB:
			case USER_CRITERIA_JOB:
			case MASS_MAIL_CRITERIA_JOB:
			case DEPARTMENT_CRITERIA_JOB:
				id = job.getCriteria().getId();
				break;
			default:
				// not supported for now...
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_JOB_MODULE, DefaultMessages.UNSUPPORTED_JOB_MODULE,
						new Object[] { job.getType().getModule().toString() }));
		}
		try {
			String username = auth.getUsername() != null ? auth.getUsername().trim() : "";
			String password = auth.getPassword() != null ? auth.getPassword().trim() : "";
			String jwtAuth = getJobJwt(authenticator);
			String command = MessageFormat.format(job.getType().getCommandFormat(),
					Settings.getString(SettingCodes.DB_TOOL, Bundle.SETTINGS, DefaultSettings.DB_TOOL),
					Long.toString(id),
					username,
					COMMAND_PASSWORD_PLACEHOLDER,
					jwtAuth,
					Long.toString(job.getId()),
					getUserContext().getTimeZone().getID(),
					null,
					null,
					null,
					Settings.getString(SettingCodes.ECRF_EXPORTER_PROCESS_PL, Bundle.SETTINGS, DefaultSettings.ECRF_EXPORTER_PROCESS_PL),
					Settings.getString(SettingCodes.INQUIRY_EXPORTER_PROCESS_PL, Bundle.SETTINGS, DefaultSettings.INQUIRY_EXPORTER_PROCESS_PL),
					Settings.getString(SettingCodes.ECRF_IMPORTER_PROCESS_PL, Bundle.SETTINGS, DefaultSettings.ECRF_IMPORTER_PROCESS_PL),
					Settings.getString(SettingCodes.INQUIRY_IMPORTER_PROCESS_PL, Bundle.SETTINGS, DefaultSettings.INQUIRY_IMPORTER_PROCESS_PL),
					Settings.getString(SettingCodes.DUPLICATES_PROCESS_PL, Bundle.SETTINGS, DefaultSettings.DUPLICATES_PROCESS_PL),
					// the name key of the site of a site job (e.g. -dlk "{15}" for tasks that take a site):
					job.getDepartment() != null ? job.getDepartment().getNameL10nKey() : null,
					Settings.getString(SettingCodes.ACCOUNT_CREATOR_PROCESS_PL, Bundle.SETTINGS, DefaultSettings.ACCOUNT_CREATOR_PROCESS_PL));
			return new JobCommand(splitCommand(command, password), jwtAuth);
		} catch (Exception e) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.START_JOB_ERROR, DefaultMessages.START_JOB_ERROR,
					new Object[] { e.getMessage() }), e);
		}
	}

	// Runtime.exec attaches stdout and stderr to pipes. Background jobs return after one second
	// without a reader, so the child blocks in write() once a pipe buffer fills (~64KB).
	private static final int PROCESS_STDERR_CAPTURE_LIMIT = 64 * 1024;
	private static final long PROCESS_DRAIN_JOIN_MILLISECONDS = 5000L;

	// Stands in for the password (placeholder {3}) while the command is split. It has no
	// whitespace or quote, so it stays inside its argument. The password goes into the split
	// arguments as is, and a quote or space in it can't change how the command is split.
	static final String COMMAND_PASSWORD_PLACEHOLDER = "password";

	// Whitespace splits arguments. Text inside double quotes stays in that argument, and the
	// quote characters are dropped. Backslashes are ordinary characters, so Windows paths
	// (also quoted or UNC paths) in the db_tool and process.pl settings are kept as they are.
	static String[] splitCommand(String command) {
		ArrayList<String> args = new ArrayList<String>();
		StringBuilder token = new StringBuilder();
		boolean quoted = false;
		boolean pending = false;
		for (int i = 0; i < command.length(); i++) {
			char c = command.charAt(i);
			if (quoted) {
				if (c == '"') {
					quoted = false;
				} else {
					token.append(c);
				}
				pending = true;
			} else if (c == '"') {
				quoted = true;
				pending = true;
			} else if (c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\f') {
				if (pending) {
					args.add(token.toString());
					token.setLength(0);
					pending = false;
				}
			} else {
				token.append(c);
				pending = true;
			}
		}
		if (quoted) {
			throw new IllegalArgumentException("Unclosed quote in command");
		}
		if (pending) {
			args.add(token.toString());
		}
		return args.toArray(new String[args.size()]);
	}

	static String[] splitCommand(String command, String password) {
		String[] args = splitCommand(command);
		for (int i = 0; i < args.length; i++) {
			args[i] = args[i].replace(COMMAND_PASSWORD_PLACEHOLDER, password);
		}
		return args;
	}

	// Keep the newest stderr, capped at captureLimit, so a late failure is what runProcess throws.
	private static void appendTail(StringBuffer sink, char[] buf, int n, int captureLimit) {
		if (sink == null || n <= 0 || captureLimit <= 0) {
			return;
		}
		if (n >= captureLimit) {
			sink.setLength(0);
			sink.append(buf, n - captureLimit, captureLimit);
			return;
		}
		int overflow = sink.length() + n - captureLimit;
		if (overflow > 0) {
			sink.delete(0, overflow);
		}
		sink.append(buf, 0, n);
	}

	private static Thread drainProcessStream(final InputStream in, final StringBuffer sink, final int captureLimit) {
		Thread thread = new Thread(new Runnable() {
			@Override
			public void run() {
				char[] buf = new char[4096];
				try (InputStreamReader reader = new InputStreamReader(in)) {
					int n;
					while ((n = reader.read(buf)) >= 0) {
						appendTail(sink, buf, n, captureLimit);
					}
				} catch (IOException e) {
					// The child closed the pipe, or the process was destroyed.
				}
			}
		}, sink == null ? "process-stdout-drain" : "process-stderr-drain");
		thread.setDaemon(true);
		thread.start();
		return thread;
	}

	private static Process runProcess(String[] command, boolean blocking) throws Exception {
		return runProcess(command, null, blocking);
	}

	private static Process runProcess(String[] command, Map<String, String> environment, boolean blocking) throws Exception {
		if (command == null || command.length == 0) {
			throw new IllegalArgumentException("Empty command");
		}
		ProcessBuilder processBuilder = new ProcessBuilder(command);
		if (environment != null) {
			Iterator<Map.Entry<String, String>> it = environment.entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<String, String> variable = it.next();
				if (variable.getValue() != null) {
					processBuilder.environment().put(variable.getKey(), variable.getValue());
				} else {
					processBuilder.environment().remove(variable.getKey());
				}
			}
		}
		Process process = processBuilder.start();
		StringBuffer stderr = new StringBuffer();
		Thread stdoutDrain = drainProcessStream(process.getInputStream(), null, 0);
		Thread stderrDrain = drainProcessStream(process.getErrorStream(), stderr, PROCESS_STDERR_CAPTURE_LIMIT);
		boolean finished;
		if (blocking) {
			process.waitFor();
			finished = true;
		} else {
			finished = process.waitFor(JOB_EXIST_VALUE_WAIT_MILLISECONDS, TimeUnit.MILLISECONDS);
		}
		if (finished) {
			stdoutDrain.join(PROCESS_DRAIN_JOIN_MILLISECONDS);
			stderrDrain.join(PROCESS_DRAIN_JOIN_MILLISECONDS);
			if (process.exitValue() != 0) {
				throw new Exception(stderr.toString());
			}
		}
		return process;
	}

	public static Process runProcess(String command, boolean blocking) throws Exception {
		if (command.length() == 0) {
			throw new IllegalArgumentException("Empty command");
		}
		return runProcess(splitCommand(command), blocking);
	}

	public static Process runProcess(boolean blocking, String... command) throws Exception {
		return runProcess(command, blocking);
	}

	public static final String CREDENTIAL_SECRET_JWT_KEY = "jwt";
	public static final String CREDENTIAL_SECRET_USERNAME_KEY = "username";
	public static final String CREDENTIAL_SECRET_PASSWORD_KEY = "password";
	private static final Pattern CREDENTIAL_SECRET_LINE_REGEXP = Pattern.compile("(?<=\n)");

	private static String getCredentialSecretLineKey(String line) {
		int separator = line.indexOf('=');
		return separator > 0 ? line.substring(0, separator).trim() : null;
	}

	private static String stripLineBreak(String line) {
		if (line.endsWith("\r\n")) {
			return line.substring(0, line.length() - 2);
		} else if (line.endsWith("\n")) {
			return line.substring(0, line.length() - 1);
		}
		return line;
	}

	/**
	 * A value of a credential secret ("jwt=..." or "username=..." and "password=..." lines, as read by DBTool -as, the
	 * job runner and the bulk-processor). Only the first "=" separates key and value, so a password can contain "="
	 * (no escapes, unlike .properties). A password is taken as is, other values are trimmed. If a key occurs more than
	 * once, the last line counts.
	 *
	 * @return null if the secret has no line with the key
	 */
	public static String getCredentialSecretValue(String secret, String key) {
		String result = null;
		if (secret != null) {
			String[] lines = secret.split("\r?\n");
			for (int i = 0; i < lines.length; i++) {
				if (key.equals(getCredentialSecretLineKey(lines[i]))) {
					String value = lines[i].substring(lines[i].indexOf('=') + 1);
					result = CREDENTIAL_SECRET_PASSWORD_KEY.equals(key) ? value : value.trim();
				}
			}
		}
		return result;
	}

	/**
	 * Replaces the value of every line of the key in a credential secret, keeping the other lines and the line breaks.
	 *
	 * @return the new secret, or null if it has no line with the key
	 */
	public static String setCredentialSecretValue(String secret, String key, String value) {
		if (secret == null) {
			return null;
		}
		StringBuilder result = new StringBuilder();
		boolean found = false;
		String[] lines = CREDENTIAL_SECRET_LINE_REGEXP.split(secret);
		for (int i = 0; i < lines.length; i++) {
			String line = stripLineBreak(lines[i]);
			if (key.equals(getCredentialSecretLineKey(line))) {
				result.append(line, 0, line.indexOf('=') + 1);
				result.append(value);
				result.append(lines[i].substring(line.length()));
				found = true;
			} else {
				result.append(lines[i]);
			}
		}
		return found ? result.toString() : null;
	}

	/**
	 * The user a JWT names (its username claim), e.g. for the lock names of DBTool tasks: the token is not verified here
	 * (the login verifies it). Null if the token cannot be read.
	 */
	public static String getJwtUsername(String jwt) {
		return getJwtStringClaim(jwt, "username");
	}

	/**
	 * The user id a JWT names (its subject claim), which stays the same when the user is renamed: not verified here (the
	 * login verifies it). Null if the token cannot be read.
	 */
	public static String getJwtSubject(String jwt) {
		return getJwtStringClaim(jwt, "sub");
	}

	/**
	 * The instance that issued a JWT (its issuer claim): not verified here. Null if the token cannot be read.
	 */
	public static String getJwtIssuer(String jwt) {
		return getJwtStringClaim(jwt, "iss");
	}

	/**
	 * The realm a JWT is restricted to (its audience claim, e.g. the query text or duty roster realm): not verified here.
	 * Null if it has none or the token cannot be read.
	 */
	public static String getJwtAudience(String jwt) {
		return getJwtStringClaim(jwt, "aud");
	}

	/**
	 * Whether a JWT expires (has an expiration claim): not verified here. False if the token cannot be read.
	 */
	public static boolean isJwtExpiring(String jwt) {
		com.google.gson.JsonObject payload = getJwtPayload(jwt);
		return payload != null && payload.has("exp") && !payload.get("exp").isJsonNull();
	}

	private static com.google.gson.JsonObject getJwtPayload(String jwt) {
		if (jwt == null) {
			return null;
		}
		String[] parts = jwt.split("\\.");
		if (parts.length < 2) {
			return null;
		}
		try {
			com.google.gson.JsonElement payload = new com.google.gson.JsonParser()
					.parse(new String(java.util.Base64.getUrlDecoder().decode(parts[1]), java.nio.charset.StandardCharsets.UTF_8));
			return payload.isJsonObject() ? payload.getAsJsonObject() : null;
		} catch (IllegalArgumentException | com.google.gson.JsonParseException e) {
			return null;
		}
	}

	private static String getJwtStringClaim(String jwt, String claim) {
		com.google.gson.JsonObject payload = getJwtPayload(jwt);
		if (payload == null || !payload.has(claim)) {
			return null;
		}
		com.google.gson.JsonElement value = payload.get(claim);
		return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() ? value.getAsString() : null;
	}

	private CoreUtil() {
	}

	@Override
	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		CoreUtil.applicationContext = applicationContext;
	}

	public static ApplicationContext getApplicationContext() {
		return applicationContext;
	}
}
