// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Timestamp;

import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.SystemMessageCodes;

/**
 * The rows of the database of the finder tests, all made up. The ids are fixed and unique over all tables. Rows may be added for further DAOs: use a new range of ids and
 * record the snapshots again, the results of the finders that already have a test should not change by it.
 */
final class FinderDataset {

	// the date the auto delete deadlines etc. are seen from:
	static final Timestamp NOW = Timestamp.valueOf("2026-06-15 12:00:00");
	static final byte[] DEPARTMENT_KEY = "finder test key!".getBytes(StandardCharsets.US_ASCII);
	static final long DEPARTMENT_A = 101;
	static final long DEPARTMENT_B = 102;
	static final long USER_A = 121;
	static final long USER_B = 122;
	static final long STAFF_CATEGORY = 131;
	static final long STAFF_1 = 141;
	static final long STAFF_2 = 142;
	static final long PROBAND_CATEGORY_DELETE = 201;
	static final long PROBAND_CATEGORY_KEEP = 202;
	static final long PROBAND_CATEGORY_ANIMAL = 203;
	static final long CONSENT_AUTO_DELETE = 211;
	static final long CONSENT_CONFIRMED = 212;
	static final long LIST_STATUS_COUNT = 221;
	static final long LIST_STATUS_NO_COUNT = 222;
	static final long TRIAL_1 = 321;
	static final long TRIAL_2 = 322;
	static final long GROUP_1A = 401;
	static final long INQUIRY_1 = 601;
	static final long FIELD_INTEGER = 611;
	static final long FIELD_TEXT = 612;
	static final long FIELD_LOCALIZED = 613;
	static final long ECRF_1 = 881;
	static final long VISIT_1 = 2011;
	static final long VISIT_2 = 2012;
	static final long VISIT_TRIAL_2 = 2013;
	static final long FIELD_STATUS_ANNOTATION = 2021;
	static final long FIELD_STATUS_ANNOTATION_UPDATED = 2022;
	static final long FIELD_STATUS_VALIDATION_FAILED = 2023;
	static final long FIELD_STATUS_VALIDATION_SUCCESS = 2024;
	static final long FIELD_STATUS_VALIDATION_ERROR = 2025;
	static final long FIELD_STATUS_QUERY = 2026;
	static final long FIELD_STATUS_QUERY_PROPOSED = 2027;
	static final long FIELD_STATUS_QUERY_RESOLVED = 2028;
	static final long FIELD_STATUS_VALIDATION_CLOSED = 2029;
	static final long ECRF_STATUS_DRAFT = 2041;
	static final long ECRF_STATUS_DONE = 2042;
	static final long ECRF_STATUS_VALIDATED = 2043;
	static final long ECRF_STATUS_REVIEW = 2044;
	static final long ECRF_STATUS_VERIFIED = 2045;
	static final long ECRF_STATUS_SIGNED = 2046;
	static final long ECRF_STATUS_VERIFIED_FINAL = 2047;
	static final long FIELD_EXTERNAL_ID = 2091;
	static final long FIELD_LAB = 2092;
	// with visits and proband groups:
	static final long ECRF_EVENTS = 2101;
	// repeatable, with a visit:
	static final long ECRF_MEDICATION = 2102;
	static final long ECRF_INACTIVE = 2103;
	// without visit and proband group:
	static final long ECRF_SCREENING = 2104;
	static final long ECRF_TRIAL_2 = 2105;
	static final long SCREENING_AGE = 2201;
	static final long SCREENING_REMARK = 2202;
	static final long SCREENING_LAB = 2203;
	static final long SCREENING_LAB_VALUE = 2204;
	static final long EVENTS_EVENT = 2211;
	static final long EVENTS_GRADE = 2212;
	static final long EVENTS_GENERAL = 2213;
	static final long MEDICATION_DRUG = 2221;
	static final long MEDICATION_DOSE = 2222;
	static final long TRIAL_2_GENERAL = 2231;
	static final long VISIT_TYPE = 2001;
	static final long VISIT_TYPE_TRAVEL = 4001;
	static final long VISIT_TRAVEL = 4011;
	static final long FIELD_SEX = 4021;
	static final long FIELD_SITE = 4022;
	static final long FIELD_ARM = 4023;
	static final long FIELD_CODE = 4024;
	static final long FIELD_TIME = 4025;
	static final long FIELD_TRANSLATED = 4026;
	static final long SEX_FEMALE = 4031;
	static final long SEX_MALE = 4032;
	static final long SITE_NORTH = 4033;
	static final long SITE_SOUTH = 4034;
	static final long ARM_VERUM = 4035;
	static final long ARM_PLACEBO = 4036;
	static final long TAG_SEX = 4201;
	static final long TAG_SITE = 4202;
	static final long TAG_ARM = 4203;
	static final long TAG_START = 4205;
	static final long TAG_STOP = 4206;
	static final long TAG_START_TRIAL_2 = 4213;
	static final long CODE_TRIAL = 4501;
	static final long CODE_TRIAL_UNUSED = 4502;
	static final long CODE_FEMALE = 4503;
	static final long CODE_MALE = 4504;
	static final long ITEM_STATIC = 4601;
	static final long ITEM_STATIC_INTERNAL = 4602;
	static final long ITEM_STATIC_GROUP_B = 4603;
	static final long ITEM_TAGS = 4604;
	static final long ITEM_DURATION = 4605;
	static final long ITEM_DURATION_ALL = 4606;
	static final long ITEM_STALE = 4607;
	static final long ITEM_STATIC_ALL = 4608;
	static final long ITEM_TRIAL_2 = 4611;
	static final long ITEM_DURATION_TRIAL_2 = 4612;
	static final long TRIAL_3 = 5001;
	// its timeline events are ignored:
	static final long TRIAL_STATUS_IGNORED = 5002;
	static final long COURSE_1 = 831;
	static final long COURSE_B = 5003;
	static final long INVENTORY_1 = 5005;
	static final long INVENTORY_B = 5006;
	static final long MASS_MAIL_1 = 4701;
	private static final long CRITERIA = 5020;
	// the first of three system messages of each module, see insertSystemMessages:
	static final long INVENTORY_MESSAGES = 5101;
	static final long STAFF_MESSAGES = 5104;
	static final long COURSE_MESSAGES = 5107;
	static final long USER_MESSAGES = 5110;
	static final long TRIAL_MESSAGES = 5113;
	static final long PROBAND_MESSAGES = 5116;
	static final long CRITERIA_MESSAGES = 5119;
	static final long INPUT_FIELD_MESSAGES = 5122;
	static final long MASS_MAIL_MESSAGES = 5125;
	static final long DEPARTMENT_MESSAGES = 5128;
	static final long MESSAGE_WITHOUT_MODULE = 5133;
	static final long ENTRY_OTHER_MODULE = 5134;
	static final long FILE_PLAN = 5212;
	static final long NOTIFICATION_TYPE_REMINDER = 5301;
	static final long NOTIFICATION_TYPE_COURSE = 5302;
	static final long NOTIFICATION_TYPE_ACCOUNT = 5303;
	static final long MASS_MAIL_STATUS_MAILS = 5411;
	static final long MASS_MAIL_LOCKED = 5412;
	static final long MASS_MAIL_NO_TRIAL = 5413;
	static final long JOB_TYPE_TRIAL_DAILY = 5501;
	static final long JOB_TYPE_TRIAL_MONTHLY = 5502;
	static final long EVENT_TYPE_VISIT = 5601;
	static final long EVENT_PARENT = 5611;
	// relevant for all kinds of appointments, and for those of courses only:
	static final long INVENTORY_CATEGORY_ROOM = 6001;
	static final long INVENTORY_CATEGORY_DEVICE = 6002;
	static final long COURSE_CATEGORY_EXPIRING = 6003;
	static final long STAFF_CATEGORY_EXTERNAL = 6004;
	static final long STAFF_3 = 6011;
	static final long STAFF_ORGANISATION = 6012;
	static final long STAFF_STATUS_ACTIVE = 801;
	static final long STAFF_STATUS_HIDDEN = 6021;
	static final long INVENTORY_ROOM = 6041;
	static final long INVENTORY_DEVICE = 6042;
	static final long INVENTORY_STATUS_INACTIVE = 6052;
	static final long PARTICIPATION_REGISTERED = 6161;
	static final long PARTICIPATION_PASSED = 6162;
	static final long PARTICIPATION_CANCELLED = 6163;
	static final long CV_SECTION = 6171;
	static final long TRAINING_RECORD_SECTION = 6173;
	// see getCourseValues:
	static final long COURSE_EXPIRING = 831;
	static final long COURSE_RENEWED = 832;
	static final long COURSE_WITH_LECTURER = 833;
	static final long COURSE_RENEWAL = 834;
	static final long COURSE_EXPIRING_RENEWED = 837;
	static final long COURSE_SELF_REGISTRATION = 838;
	static final long FIELD_WEIGHT = 7001;
	static final long FIELD_SMOKER = 7002;
	static final long FIELD_SKETCH = 7003;
	static final long FIELD_NUTRITION = 7004;
	static final long SMOKER_NEVER = 7013;
	static final long SMOKER_DAILY = 7011;
	// of trial 3, without visits:
	static final long INQUIRY_WEIGHT = 7021;
	static final long INQUIRY_SMOKER = 7022;
	static final long INQUIRY_NUTRITION = 7023;
	static final long INQUIRY_SKETCH = 7024;
	// of trial 2, at its visit:
	static final long INQUIRY_SMOKER_VISIT = 7025;
	static final long UNIT_KILOGRAM = 7061;
	static final long BANK_ACCOUNT = 7081;
	static final long PROPERTY_INPUT_FIELD_ID = 7091;
	static final long COURSE_CATEGORY_HIDDEN = 802;
	static final long MASS_MAIL_STATUS_SENDING = 5403;
	static final long BANK_ACCOUNT_INACTIVE = 8276;
	static final long PROPERTY_DEPARTMENT_ID = 8001;
	static final long PROPERTY_INVENTORY_ID = 8002;
	// the revisions of the code tables in the settings, and the ones before:
	static final String ALPHA_ID_REVISION = "icd10gm2012_alphaid_edv_ascii_20110930";
	static final String ALPHA_ID_REVISION_OLD = "icd10gm2011_alphaid_edv_ascii_20100930";
	static final String ICD_REVISION = "icd10gm2012";
	static final String ICD_REVISION_OLD = "icd10gm2011";
	static final String OPS_CODE_REVISION = "ops2011alpha_edv_ascii_20111031";
	static final String OPS_CODE_REVISION_OLD = "ops2010alpha_edv_ascii_20101031";
	static final String OPS_REVISION = "ops2011";
	static final String OPS_REVISION_OLD = "ops2010";
	static final String ASP_REVISION = "asp_register_20181005";
	static final String ASP_REVISION_OLD = "asp_register_20171005";
	static final long ALPHA_ID_CHOLERA = 8011;
	static final long ASP_ASPIRIN = 8021;
	static final long SUBSTANCE_ACETYLSALICYLIC_ACID = 8031;
	static final long SUBSTANCE_PARACETAMOL = 8032;
	static final long DIAGNOSIS_BERTA = 8111;
	static final long DIAGNOSIS_BERTA_NO_START = 8113;
	static final long PROCEDURE_BERTA = 8121;
	static final long ADDRESS_TYPE_HOME = 8201;
	static final long ADDRESS_TYPE_STABLE = 8203;
	static final long CONTACT_DETAIL_TYPE_EMAIL = 8211;
	static final long CONTACT_DETAIL_TYPE_PHONE = 8212;
	static final long CONTACT_DETAIL_TYPE_CHIP = 8213;
	static final long HYPERLINK_CATEGORY_HIDDEN = 8225;
	static final long INVENTORY_TAG_SERIAL = 8231;
	static final long INVENTORY_TAG_HIDDEN = 8233;
	static final long LECTURER_COMPETENCE_VISIBLE = 804;
	static final long LECTURER_COMPETENCE_HIDDEN = 8241;
	static final long MAINTENANCE_TYPE_HIDDEN = 6141;
	static final long MASS_MAIL_TYPE_HIDDEN = 5401;
	static final long MASS_MAIL_STATUS_DRAFT = 4703;
	static final long CV_SECTION_HIDDEN = 8243;
	static final long JOB_TYPE_HIDDEN = 5503;
	static final long JOURNAL_CATEGORY_HIDDEN = 5012;
	static final long PASSWORD_LAST = 162;
	static final long PROBAND_STATUS_TYPE_ANIMAL = 8421;
	static final long PROBAND_TAG_PERSON = 8431;
	static final long PROBAND_TAG_ANIMAL = 8433;
	static final long SPONSORING_TYPE_HIDDEN = 8441;
	static final long PROPERTY_STAFF_ID = 8003;
	static final long PROPERTY_TRIAL_ID = 8004;
	static final long PROPERTY_USER_ID = 8005;
	static final long TRIAL_STATUS_INITIAL = 301;
	static final long TRIAL_STATUS_LOCKDOWN = 9001;
	static final long TRIAL_LOCKED = 9011;
	static final long TRIAL_SIGNUP = 9012;
	static final long TEAM_MEMBER_ROLE_VISIBLE = 803;
	static final long TEAM_MEMBER_ROLE_HIDDEN = 9021;
	static final long STAFF_FLORA_1980 = 9032;
	static final long STAFF_TAG_HIDDEN = 9063;
	static final long TRAINING_RECORD_SECTION_HIDDEN = 9131;
	static final long SURVEY_STATUS_TYPE_HIDDEN = 9132;
	static final long TRIAL_TYPE_HIDDEN = 9133;
	static final long VISIT_TYPE_HIDDEN = 9134;
	static final long STAFF_CATEGORY_ORGANISATION = 9136;
	static final long TRIAL_TAG_HIDDEN = 9143;
	static final long PROPERTY_PROBAND_ID = 701;
	static final long PROPERTY_PROBAND_PERSON = 702;
	static final long PROPERTY_PROBAND_DEPARTMENT = 703;
	static final long PROPERTY_MASS_MAIL_ID = 5015;
	static final long PROPERTY_MASS_MAIL_DEPARTMENT = 5016;
	static final long PROPERTY_COURSE_ID = 6005;
	static final long PROPERTY_COURSE_CATEGORY = 6006;
	private static final long TIES = 710;
	private static final long RESTRICTIONS = 720;
	static final long PROBAND_ANNA = 1001;
	static final long PROBAND_BERTA = 1002;
	static final long PROBAND_ANNA_MARIA = 1003;
	static final long PROBAND_CARL = 1004;
	static final long PROBAND_ANNA_B = 1005;
	static final long PROBAND_BLINDED_1 = 1006;
	static final long PROBAND_BLINDED_2 = 1007;
	static final long PROBAND_BLINDED_B = 1008;
	static final long PROBAND_REX = 1009;
	static final long PROBAND_MIA_B = 1010;
	static final long LIST_ENTRY_ANNA = 1301;
	static final long LIST_ENTRY_BERTA = 1302;
	static final long LIST_ENTRY_ANNA_MARIA = 1303;
	static final long LIST_ENTRY_BLINDED_1 = 1304;
	static final long LIST_ENTRY_BLINDED_2 = 1305;
	static final long LIST_ENTRY_REX = 1306;
	static final long LIST_ENTRY_ANNA_TRIAL_2 = 1307;
	static final long LIST_ENTRY_BLINDED_B = 1308;
	static final long LIST_ENTRY_MIA_B = 1309;

	static long getTieId(CriterionTie tie) {
		return TIES + tie.ordinal();
	}

	static long getRestrictionId(CriterionRestriction restriction) {
		return RESTRICTIONS + restriction.ordinal();
	}

	/**
	 * A saved search in the module.
	 */
	static long getCriteriaId(DBModule module) {
		return CRITERIA + module.ordinal();
	}

	static long getStaffDepartmentId(long staffId) {
		return staffId == STAFF_1 ? DEPARTMENT_A : DEPARTMENT_B;
	}

	static void insert(FinderDatasetWriter db) throws Exception {
		insertUsers(db);
		insertTypes(db);
		insertTrials(db);
		insertProbands(db);
		insertTrialParticipations(db);
		insertMoneyTransfers(db);
		insertInquiries(db);
		insertCriterionTypes(db);
		insertAppointments(db);
		insertJournal(db);
		insertEcrfs(db);
		insertEcrfStatusTypes(db);
		insertEcrfSetup(db);
		insertEcrfValues(db);
		insertEcrfFieldStatus(db);
		insertEcrfStatus(db);
		insertTimelineEvents(db);
		insertTexts(db);
		insertListEntryStatus(db);
		insertListEntryTags(db);
		insertListEntryTagValues(db);
		insertRandomizationCodes(db);
		insertVisitSchedule(db);
		insertOtherEntities(db);
		insertSystemMessages(db);
		insertFiles(db);
		insertFileFolderPresets(db);
		insertNotifications(db);
		insertMassMails(db);
		insertJobs(db);
		insertTimelineOfTrial3(db);
		insertOtherStaff(db);
		insertInventory(db);
		insertStatusEntries(db);
		insertInventoryBookings(db);
		insertDutyRoster(db);
		insertMaintenanceSchedule(db);
		insertCourseParticipations(db);
		insertInquiryFields(db);
		insertInquiriesOfTrial3(db);
		insertMoneyTransfersWithoutTrial(db);
		insertIcdCodes(db);
		insertOpsCodes(db);
		insertAsps(db);
		insertMedicalHistory(db);
		insertAddressTypes(db);
		insertHyperlinks(db);
		insertInventoryTags(db);
		insertOtherTypes(db);
		insertCvPositions(db);
		insertCountriesAndBanks(db);
		insertHolidays(db);
		insertPermissions(db);
		insertPasswordCredentials(db);
		insertUserSettings(db);
		insertEcrfCharts(db);
		insertProbandTypes(db);
		insertProbandDetails(db);
		insertBrokenCodes(db);
		insertSignatures(db);
		insertOtherTrials(db);
		insertStaffDetails(db);
		insertTrialTags(db);
		insertStreets(db);
		insertHiddenTypes(db);
		insertUsersOfStaff(db);
	}

	private static void insertUsers(FinderDatasetWriter db) throws Exception {
		db.insert("department", DEPARTMENT_A, "name_l10n_key", "department_a", "visible", true);
		db.insert("department", DEPARTMENT_B, "name_l10n_key", "department_b", "visible", false);
		insertUser(db, USER_A, 111, "user_a", DEPARTMENT_A);
		insertUser(db, USER_B, 112, "user_b", DEPARTMENT_B);
		insertPassword(db, 161, USER_A, "2026-04-01", true);
		insertPassword(db, 162, USER_A, "2026-04-02", true);
		insertPassword(db, 163, USER_B, "2026-04-20", false);
		db.insert("user_permission_profile", 171, "profile", "TRIAL_MASTER_TEAM_MEMBER", "active", true, "user_fk", USER_B);
		db.insert("user_permission_profile", 172, "profile", "COURSE_MASTER_LECTURER", "active", true, "user_fk", USER_B);
		db.insert("staff_category", STAFF_CATEGORY, "color", "WHITE", "person", true);
		insertStaff(db, STAFF_1, 151, "Doris", "Huber", getStaffDepartmentId(STAFF_1));
		insertStaff(db, STAFF_2, 152, "Emil", "Maier", getStaffDepartmentId(STAFF_2));
	}

	private static void insertUser(FinderDatasetWriter db, long id, long keyPairId, String name, long departmentId, Object... values) throws Exception {
		db.insert("key_pair", keyPairId, "algorithm", "RSA_3072", "owner_fk", id);
		db.insert("users", id, append(values, "name", name, "locale", "en", "time_zone", "UTC", "auth_method", "LOCAL", "department_fk", departmentId, "key_pair_fk", keyPairId));
	}

	private static void insertPassword(FinderDatasetWriter db, long id, long userId, String date, boolean prolongable) throws Exception {
		db.insert("password", id, "user_fk", userId, "timestamp", Timestamp.valueOf(date + " 00:00:00"), "expires", true, "prolongable", prolongable, "validity_period", "MONTH");
	}

	private static void insertStaff(FinderDatasetWriter db, long id, long particularsId, String firstName, String lastName, long departmentId) throws Exception {
		db.insert("person_contact_particulars", particularsId, "first_name", firstName, "first_name_normalized", CommonUtil.normalizeFirstName(firstName), "last_name", lastName,
				"last_name_normalized", CommonUtil.normalizeLastName(lastName), "gender", "NOT_KNOWN");
		db.insert("staff", id, "person", true, "employee", true, "allocatable", id == STAFF_1, "person_particulars_fk", particularsId, "department_fk", departmentId, "category_fk",
				STAFF_CATEGORY, "modified_user_fk", USER_A);
	}

	private static void insertTypes(FinderDatasetWriter db) throws Exception {
		db.insert("proband_category", PROBAND_CATEGORY_DELETE, "color", "WHITE", "person", true, "privacy_consent_control", true, "preset", true, "delete", true);
		db.insert("proband_category", PROBAND_CATEGORY_KEEP, "color", "WHITE", "person", true, "privacy_consent_control", true);
		db.insert("proband_category", PROBAND_CATEGORY_ANIMAL, "color", "WHITE", "animal", true, "preset", true);
		db.insert("privacy_consent_status_type", CONSENT_AUTO_DELETE, "color", "RED", "initial", true, "auto_delete", true);
		db.insert("privacy_consent_status_type", CONSENT_CONFIRMED, "color", "LIME", "confirm", true);
		db.insert("proband_list_status_type", LIST_STATUS_COUNT, "color", "LIME", "initial", true, "count", true, "person", true);
		db.insert("proband_list_status_type", LIST_STATUS_NO_COUNT, "color", "RED", "person", true);
	}

	private static void insertTrials(FinderDatasetWriter db) throws Exception {
		db.insert("trial_status_type", TRIAL_STATUS_INITIAL, "color", "LIME", "initial", true);
		db.insert("trial_type", 302, "visible", true, "person", true);
		db.insert("sponsoring_type", 303, "visible", true);
		db.insert("survey_status_type", 304, "visible", true);
		insertTrial(db, TRIAL_1, "TRIAL-ONE", DEPARTMENT_A, TRIAL_STATUS_INITIAL, "blocking_period", "MONTH", "randomization", "GROUP_COIN", "inquiry_value_input_enabled", true);
		insertTrial(db, TRIAL_2, "TRIAL-TWO", DEPARTMENT_B, TRIAL_STATUS_INITIAL, "randomization_locked", true, "signup_inquiries", true, "inquiry_value_input_enabled", true);
		insertGroup(db, GROUP_1A, TRIAL_1, "A", "Arm A", true);
		insertGroup(db, 402, TRIAL_1, "B", "Arm B", true);
		insertGroup(db, 403, TRIAL_1, "C", "Control 100%", false);
		insertGroup(db, 404, TRIAL_2, "D", "Arm A", false);
	}

	private static void insertTrial(FinderDatasetWriter db, long id, String name, long departmentId, long statusId, Object... values) throws Exception {
		db.insert("trial", id, append(values, "name", name, "title", name + " title", "department_fk", departmentId, "status_fk", statusId, "type_fk", 302, "sponsoring_fk", 303,
				"survey_status_fk", 304, "modified_user_fk", USER_A));
	}

	private static Object[] append(Object[] values, Object... others) {
		Object[] all = java.util.Arrays.copyOf(values, values.length + others.length);
		System.arraycopy(others, 0, all, values.length, others.length);
		return all;
	}

	private static void insertGroup(FinderDatasetWriter db, long id, long trialId, String token, String title, boolean randomize) throws Exception {
		db.insert("proband_group", id, "token", token, "title", title, "randomize", randomize, "trial_fk", trialId, "modified_user_fk", USER_A);
	}

	private static void insertProbands(FinderDatasetWriter db) throws Exception {
		insertPerson(db, PROBAND_ANNA, DEPARTMENT_A, "Anna", "Muster", "1980-01-02", PROBAND_CATEGORY_DELETE, CONSENT_AUTO_DELETE, "2026-06-01", STAFF_1);
		insertPerson(db, PROBAND_BERTA, DEPARTMENT_A, "Berta", "Muster", "1985-05-05", PROBAND_CATEGORY_DELETE, CONSENT_AUTO_DELETE, "2026-06-20", STAFF_1);
		insertPerson(db, PROBAND_ANNA_MARIA, DEPARTMENT_A, "Anna-Maria", "Beispiel", "1990-10-10", PROBAND_CATEGORY_KEEP, CONSENT_AUTO_DELETE, "2026-12-31", STAFF_2);
		insertPerson(db, PROBAND_CARL, DEPARTMENT_A, "Carl", "\u00d6zt\u00fcrk", "1975-07-07", PROBAND_CATEGORY_DELETE, CONSENT_CONFIRMED, "2026-06-01", null);
		insertPerson(db, PROBAND_ANNA_B, DEPARTMENT_B, "Anna", "Muster", "1980-01-02", PROBAND_CATEGORY_DELETE, CONSENT_AUTO_DELETE, "2026-06-10", STAFF_1);
		insertBlinded(db, PROBAND_BLINDED_1, DEPARTMENT_A, "P-001");
		insertBlinded(db, PROBAND_BLINDED_2, DEPARTMENT_A, "P-002", "deferred_delete", true);
		insertBlinded(db, PROBAND_BLINDED_B, DEPARTMENT_B, "P-010");
		insertAnimal(db, PROBAND_REX, DEPARTMENT_A, "Rex", "T-001");
		insertAnimal(db, PROBAND_MIA_B, DEPARTMENT_B, "Mia", "T-002", "deferred_delete", true);
		db.link("proband_children", "parents_fk", PROBAND_ANNA, "children_fk", PROBAND_BERTA);
		db.link("proband_children", "parents_fk", PROBAND_ANNA, "children_fk", PROBAND_ANNA_MARIA);
		db.link("proband_children", "parents_fk", PROBAND_CARL, "children_fk", PROBAND_BERTA);
	}

	private static byte[] hash(SearchHashColumn column, Serializable value) throws Exception {
		byte[] hash = CryptoUtil.hashForSearch(CryptoUtil.getDepartmentKey(DEPARTMENT_KEY), column, CoreUtil.serialize(value));
		if (hash == null) {
			throw new IllegalStateException("no search hashes (hash_for_search)");
		}
		return hash;
	}

	private static void insertPerson(FinderDatasetWriter db, long id, long departmentId, String firstName, String lastName, String dateOfBirth, long categoryId, long consentId,
			String autoDeleteDeadline, Long physicianId) throws Exception {
		long particularsId = id + 100;
		db.insert("proband_contact_particulars", particularsId, "gender", "FEMALE",
				"first_name_hash", hash(SearchHashColumn.PROBAND_CONTACT_PARTICULARS_FIRST_NAME, firstName),
				"first_name_normalized_hash", hash(SearchHashColumn.PROBAND_CONTACT_PARTICULARS_FIRST_NAME_NORMALIZED, CommonUtil.normalizeFirstName(firstName)),
				"last_name_hash", hash(SearchHashColumn.PROBAND_CONTACT_PARTICULARS_LAST_NAME, lastName),
				"last_name_normalized_hash", hash(SearchHashColumn.PROBAND_CONTACT_PARTICULARS_LAST_NAME_NORMALIZED, CommonUtil.normalizeLastName(lastName)),
				"date_of_birth_hash", hash(SearchHashColumn.PROBAND_CONTACT_PARTICULARS_DATE_OF_BIRTH, getDate(dateOfBirth)));
		// rating: a value that sorts otherwise than the id
		db.insert("proband", id, "person", true, "person_particulars_fk", particularsId, "department_fk", departmentId, "category_fk", categoryId, "privacy_consent_status_fk",
				consentId, "auto_delete_deadline", Date.valueOf(autoDeleteDeadline), "physician_fk", physicianId, "rating", 2000 - id, "modified_timestamp", getTimestamp(id),
				"modified_user_fk", USER_A);
	}

	private static void insertBlinded(FinderDatasetWriter db, long id, long departmentId, String alias, Object... values) throws Exception {
		long particularsId = id + 100;
		db.insert("proband_contact_particulars", particularsId, "gender", "MALE", "alias", alias, "alias_normalized", CommonUtil.normalizeAlias(alias));
		db.insert("proband", id, append(values, "person", true, "blinded", true, "person_particulars_fk", particularsId, "department_fk", departmentId, "category_fk",
				PROBAND_CATEGORY_DELETE, "privacy_consent_status_fk", CONSENT_AUTO_DELETE, "rating", 2000 - id, "modified_timestamp", getTimestamp(id), "modified_user_fk", USER_B));
	}

	private static void insertAnimal(FinderDatasetWriter db, long id, long departmentId, String name, String alias, Object... values) throws Exception {
		long particularsId = id + 100;
		db.insert("animal_contact_particulars", particularsId, "animal_name", name, "alias", alias);
		db.insert("proband", id, append(values, "animal_particulars_fk", particularsId, "department_fk", departmentId, "category_fk", PROBAND_CATEGORY_ANIMAL,
				"privacy_consent_status_fk", CONSENT_CONFIRMED, "rating", 2000 - id, "modified_timestamp", getTimestamp(id), "modified_user_fk", USER_B));
	}

	/**
	 * As it is parsed from the user's input (java.util.Date, the search hash is made from the serialized object).
	 */
	static java.util.Date getDate(String date) {
		return new java.util.Date(Date.valueOf(date).getTime());
	}

	// 2026-01-01 08:00 plus a day for each id
	private static Timestamp getTimestamp(long id) {
		return new Timestamp(Timestamp.valueOf("2026-01-01 08:00:00").getTime() + (id - PROBAND_ANNA) * 24L * 60L * 60L * 1000L);
	}

	private static void insertTrialParticipations(FinderDatasetWriter db) throws Exception {
		insertListEntry(db, 1301, TRIAL_1, PROBAND_ANNA, GROUP_1A, LIST_STATUS_COUNT);
		insertListEntry(db, 1302, TRIAL_1, PROBAND_BERTA, 402l, LIST_STATUS_COUNT);
		insertListEntry(db, 1303, TRIAL_1, PROBAND_ANNA_MARIA, GROUP_1A, LIST_STATUS_NO_COUNT);
		insertListEntry(db, 1304, TRIAL_1, PROBAND_BLINDED_1, null, LIST_STATUS_COUNT);
		insertListEntry(db, 1305, TRIAL_1, PROBAND_BLINDED_2, null, null);
		insertListEntry(db, 1306, TRIAL_1, PROBAND_REX, 403l, LIST_STATUS_COUNT);
		insertListEntry(db, 1307, TRIAL_2, PROBAND_ANNA, 404l, LIST_STATUS_COUNT);
		insertListEntry(db, 1308, TRIAL_2, PROBAND_BLINDED_B, null, LIST_STATUS_COUNT);
		// two more status entries, see insertListEntryStatus:
		insertListEntry(db, 1309, TRIAL_2, PROBAND_MIA_B, 404l, LIST_STATUS_COUNT, "last_status_fk", 4102, "randomized", true);
	}

	private static void insertListEntry(FinderDatasetWriter db, long id, long trialId, long probandId, Long groupId, Long statusTypeId, Object... values) throws Exception {
		long statusId = id + 100;
		if (statusTypeId != null) {
			db.insert("proband_list_status_entry", statusId, "status_fk", statusTypeId, "list_entry_fk", id, "modified_user_fk", USER_A);
		}
		Object[] entry = { "position", id, "trial_fk", trialId, "proband_fk", probandId, "group_fk", groupId, "last_status_fk", statusTypeId != null ? statusId : null, "modified_user_fk",
				USER_A };
		db.insert("proband_list_entry", id, append(entry, values));
	}

	private static void insertMoneyTransfers(FinderDatasetWriter db) throws Exception {
		insertMoneyTransfer(db, 501, PROBAND_ANNA, TRIAL_1, "PETTY_CASH", "travel", true);
		insertMoneyTransfer(db, 502, PROBAND_ANNA, TRIAL_1, "WIRE_TRANSFER", "travel", false);
		insertMoneyTransfer(db, 503, PROBAND_BERTA, TRIAL_1, "VOUCHER", null, true);
		insertMoneyTransfer(db, 504, PROBAND_ANNA_MARIA, TRIAL_1, "PETTY_CASH", "food", true);
		insertMoneyTransfer(db, 505, PROBAND_CARL, TRIAL_1, "PETTY_CASH", "food", true);
		insertMoneyTransfer(db, 506, PROBAND_REX, TRIAL_1, "PETTY_CASH", "food", true);
		insertMoneyTransfer(db, 507, PROBAND_ANNA, TRIAL_2, "PETTY_CASH", "travel", true);
	}

	private static void insertMoneyTransfer(FinderDatasetWriter db, long id, long probandId, Long trialId, String method, String costType, boolean paid, Object... values)
			throws Exception {
		db.insert("money_transfer", id, append(values, "proband_fk", probandId, "trial_fk", trialId, "method", method, "cost_type", costType, "paid", paid, "amount", id / 10.0,
				"modified_user_fk", USER_A));
	}

	private static void insertInquiries(FinderDatasetWriter db) throws Exception {
		db.insert("input_field", FIELD_INTEGER, "field_type", "INTEGER", "name_l10n_key", "field integer", "boolean_preset", true, "min_selections", 1, "float_preset", 1.5,
				"modified_user_fk", USER_A);
		db.insert("input_field", FIELD_TEXT, "field_type", "SINGLE_LINE_TEXT", "name_l10n_key", "field text", "modified_user_fk", USER_A);
		insertInquiry(db, INQUIRY_1, TRIAL_1, FIELD_INTEGER, "category 2", true, true);
		insertInquiry(db, 602, TRIAL_1, FIELD_TEXT, "category 1", true, false);
		insertInquiry(db, 603, TRIAL_1, FIELD_INTEGER, "category 1", false, false);
		insertInquiry(db, 604, TRIAL_2, FIELD_INTEGER, "category 1", true, true);
		insertInquiryValue(db, 631, INQUIRY_1, PROBAND_ANNA);
		insertInquiryValue(db, 632, 602, PROBAND_ANNA);
		insertInquiryValue(db, 633, 602, PROBAND_BERTA);
		insertInquiryValue(db, 634, 603, PROBAND_ANNA_MARIA);
		insertInquiryValue(db, 635, INQUIRY_1, PROBAND_ANNA_B);
		insertInquiryValue(db, 636, 604, PROBAND_BLINDED_B);
	}

	private static void insertInquiry(FinderDatasetWriter db, long id, long trialId, long fieldId, String category, boolean active, boolean activeSignup) throws Exception {
		db.insert("inquiry", id, "trial_fk", trialId, "field_fk", fieldId, "category", category, "position", id, "active", active, "active_signup", activeSignup, "modified_user_fk",
				USER_A);
	}

	private static void insertInquiryValue(FinderDatasetWriter db, long id, long inquiryId, long probandId) throws Exception {
		db.insert("input_field_value", id + 20, "long_value", id);
		db.insert("inquiry_value", id, "inquiry_fk", inquiryId, "proband_fk", probandId, "value_fk", id + 20, "modified_user_fk", USER_A);
	}

	private static void insertCriterionTypes(FinderDatasetWriter db) throws Exception {
		for (CriterionTie tie : CriterionTie.values()) {
			db.insert("criterion_tie", getTieId(tie), "tie", tie.name(), "name_l10n_key", tie.name());
		}
		for (CriterionRestriction restriction : CriterionRestriction.values()) {
			db.insert("criterion_restriction", getRestrictionId(restriction), "restriction", restriction.name(), "name_l10n_key", restriction.name());
		}
		insertCriterionProperty(db, PROPERTY_PROBAND_ID, "PROBAND_DB", "proband.id", "LONG");
		insertCriterionProperty(db, PROPERTY_PROBAND_PERSON, "PROBAND_DB", "proband.person", "BOOLEAN");
		insertCriterionProperty(db, PROPERTY_PROBAND_DEPARTMENT, "PROBAND_DB", "proband.department.id", "LONG");
	}

	private static void insertCriterionProperty(FinderDatasetWriter db, long id, String module, String property, String valueType) throws Exception {
		db.insert("criterion_property", id, "module", module, "property", property, "value_type", valueType, "name_l10n_key", property);
	}

	/**
	 * Intervals for the interval criterions of CriteriaUtil, seen from the interval 2026-06-10 to 2026-06-20.
	 */
	private static void insertAppointments(FinderDatasetWriter db) throws Exception {
		db.insert("staff_status_type", 801, "staff_active", true, "visible", true);
		String[][] intervals = {
				{ "2026-06-01", "2026-06-05" }, // before
				{ "2026-06-05", "2026-06-12" }, // over the start
				{ "2026-06-12", "2026-06-16" }, // inside
				{ "2026-06-18", "2026-06-25" }, // over the end
				{ "2026-06-25", "2026-06-30" }, // after
				{ "2026-06-01", "2026-06-30" }, // around
				{ "2026-06-05", "2026-06-10" }, // ends at the start
				{ "2026-06-20", "2026-06-25" } }; // starts at the end
		db.insert("course_category", 802, "color", "WHITE");
		db.insert("icd_syst", 806);
		db.insert("alpha_id", 805, "systematics_fk", 806);
		for (int i = 0; i < intervals.length; i++) {
			Timestamp start = Timestamp.valueOf(intervals[i][0] + " 00:00:00");
			Timestamp stop = Timestamp.valueOf(intervals[i][1] + " 00:00:00");
			db.insert("staff_status_entry", 811 + i, "start", start, "stop", stop, "type_fk", 801, "staff_fk", STAFF_1, "modified_user_fk", USER_A);
			db.insert("duty_roster_turn", 821 + i, "start", start, "stop", stop, "staff_fk", STAFF_1, "trial_fk", TRIAL_1, "modified_user_fk", USER_A);
			insertCourse(db, 831 + i, Date.valueOf(intervals[i][0]), Date.valueOf(intervals[i][1]));
			insertCourse(db, 841 + i, null, Date.valueOf(intervals[i][1]));
			insertDiagnosis(db, 851 + i, start, stop);
		}
		// without an end:
		db.insert("staff_status_entry", 819, "start", Timestamp.valueOf("2026-06-01 00:00:00"), "stop", null, "type_fk", 801, "staff_fk", STAFF_1, "modified_user_fk", USER_A);
		insertDiagnosis(db, 859, Timestamp.valueOf("2026-06-12 00:00:00"), null);
		db.insert("team_member_role", 803, "visible", true);
		db.insert("team_member", 861, "staff_fk", STAFF_2, "trial_fk", TRIAL_1, "role_fk", TEAM_MEMBER_ROLE_VISIBLE, "access", true, "modified_user_fk", USER_A);
		db.insert("lecturer_competence", 804, "visible", true);
		db.insert("lecturer", 862, "staff_fk", STAFF_2, "course_fk", 833, "competence_fk", 804, "modified_user_fk", USER_A);
	}

	private static void insertJournal(FinderDatasetWriter db) throws Exception {
		db.insert("journal_category", 807, "module", "TRIAL_JOURNAL", "color", "WHITE", "visible", true, "preset", true);
		for (int i = 0; i < 5; i++) {
			db.insert("journal_entry", 871 + i, "title", "entry " + i, "category_fk", 807, "trial_fk", TRIAL_1, "modified_user_fk", USER_A);
		}
	}

	private static void insertEcrfs(FinderDatasetWriter db) throws Exception {
		db.insert("input_field", FIELD_LOCALIZED, "field_type", "SELECT_ONE_DROPDOWN", "name_l10n_key", "field localized", "title_l10n_key", "title localized", "localized", true,
				"modified_user_fk", USER_A);
		db.insert("ecrf", ECRF_1, "trial_fk", TRIAL_1, "charge", 10.5, "modified_user_fk", USER_A);
		insertEcrfField(db, 891, FIELD_LOCALIZED, "section 1", 1);
		insertEcrfField(db, 892, FIELD_INTEGER, "section 1", 2);
		insertEcrfField(db, 893, FIELD_TEXT, "section 2", 1);
	}

	private static void insertEcrfField(FinderDatasetWriter db, long id, long fieldId, String section, long position) throws Exception {
		db.insert("ecrf_field", id, "trial_fk", TRIAL_1, "ecrf_fk", ECRF_1, "field_fk", fieldId, "section", section, "position", position, "title_l10n_key", "title " + id, "comment_l10n_key",
				"comment " + id, "modified_user_fk", USER_A);
	}

	private static void insertEcrfStatusTypes(FinderDatasetWriter db) throws Exception {
		insertFieldStatusType(db, FIELD_STATUS_ANNOTATION, "ANNOTATION", "initial", true);
		insertFieldStatusType(db, FIELD_STATUS_ANNOTATION_UPDATED, "ANNOTATION", "updated", true);
		insertFieldStatusType(db, FIELD_STATUS_VALIDATION_FAILED, "VALIDATION", "initial", true, "validation_failed", true);
		insertFieldStatusType(db, FIELD_STATUS_VALIDATION_SUCCESS, "VALIDATION", "resolved", true, "validation_success", true);
		insertFieldStatusType(db, FIELD_STATUS_VALIDATION_ERROR, "VALIDATION", "initial", true, "validation_error", true);
		insertFieldStatusType(db, FIELD_STATUS_QUERY, "QUERY", "initial", true);
		insertFieldStatusType(db, FIELD_STATUS_QUERY_PROPOSED, "QUERY", "proposed", true);
		insertFieldStatusType(db, FIELD_STATUS_QUERY_RESOLVED, "QUERY", "resolved", true);
		insertFieldStatusType(db, FIELD_STATUS_VALIDATION_CLOSED, "VALIDATION", "resolved", true);
		// the validation types with the highest id are the ones in use:
		insertFieldStatusType(db, 2030, "VALIDATION", "resolved", true, "validation_success", true);
		linkFieldStatusTransition(db, FIELD_STATUS_QUERY, FIELD_STATUS_QUERY_PROPOSED);
		linkFieldStatusTransition(db, FIELD_STATUS_QUERY, FIELD_STATUS_QUERY_RESOLVED);
		linkFieldStatusTransition(db, FIELD_STATUS_VALIDATION_FAILED, FIELD_STATUS_VALIDATION_FAILED);
		linkFieldStatusTransition(db, FIELD_STATUS_VALIDATION_FAILED, FIELD_STATUS_VALIDATION_SUCCESS);
		linkFieldStatusTransition(db, FIELD_STATUS_VALIDATION_FAILED, FIELD_STATUS_VALIDATION_ERROR);
		linkFieldStatusTransition(db, FIELD_STATUS_VALIDATION_FAILED, FIELD_STATUS_VALIDATION_CLOSED);
		insertEcrfStatusType(db, ECRF_STATUS_DRAFT, "initial", true);
		insertEcrfStatusType(db, ECRF_STATUS_DONE, "done", true);
		insertEcrfStatusType(db, ECRF_STATUS_VALIDATED, "done", true, "validated", true);
		insertEcrfStatusType(db, ECRF_STATUS_REVIEW, "done", true, "review", true);
		insertEcrfStatusType(db, ECRF_STATUS_VERIFIED, "done", true, "validated", true, "review", true, "verified", true);
		insertEcrfStatusType(db, ECRF_STATUS_SIGNED, "done", true, "validated", true, "review", true, "verified", true, "value_lockdown", true);
		insertEcrfStatusType(db, ECRF_STATUS_VERIFIED_FINAL, "done", true, "verified", true);
		db.insert("ecrf_status_action", 2051, "action", "NOTIFY_ECRF_STATUS");
		db.insert("ecrf_status_action", 2052, "action", "SIGN_ECRF");
		linkEcrfStatusAction(db, ECRF_STATUS_REVIEW, 2051);
		linkEcrfStatusAction(db, ECRF_STATUS_SIGNED, 2051);
		linkEcrfStatusAction(db, ECRF_STATUS_SIGNED, 2052);
		linkEcrfStatusTransition(db, ECRF_STATUS_DRAFT, ECRF_STATUS_DONE);
		linkEcrfStatusTransition(db, ECRF_STATUS_VERIFIED, ECRF_STATUS_VERIFIED);
		linkEcrfStatusTransition(db, ECRF_STATUS_VERIFIED, ECRF_STATUS_REVIEW);
		linkEcrfStatusTransition(db, ECRF_STATUS_VERIFIED, ECRF_STATUS_SIGNED);
		linkEcrfStatusTransition(db, ECRF_STATUS_SIGNED, ECRF_STATUS_SIGNED);
		linkEcrfStatusTransition(db, ECRF_STATUS_VERIFIED_FINAL, ECRF_STATUS_REVIEW);
	}

	private static void insertFieldStatusType(FinderDatasetWriter db, long id, String queue, Object... values) throws Exception {
		db.insert("ecrf_field_status_type", id, append(values, "queue", queue, "color", "WHITE"));
	}

	private static void linkFieldStatusTransition(FinderDatasetWriter db, long statusTypeId, long transitionId) throws Exception {
		db.link("ecrf_field_status_transition", "e_c_r_f_field_status_types_fk", statusTypeId, "transitions_fk", transitionId);
	}

	private static void insertEcrfStatusType(FinderDatasetWriter db, long id, Object... values) throws Exception {
		db.insert("ecrf_status_type", id, append(values, "color", "WHITE"));
	}

	private static void linkEcrfStatusTransition(FinderDatasetWriter db, long statusTypeId, long transitionId) throws Exception {
		db.link("ecrf_status_transition", "e_c_r_f_status_types_fk", statusTypeId, "transitions_fk", transitionId);
	}

	private static void linkEcrfStatusAction(FinderDatasetWriter db, long statusTypeId, long actionId) throws Exception {
		db.link("ecrf_status_type_action", "e_c_r_f_status_types_fk", statusTypeId, "actions_fk", actionId);
	}

	private static void insertEcrfSetup(FinderDatasetWriter db) throws Exception {
		db.insert("visit_type", VISIT_TYPE, "visible", true, "color", "WHITE");
		// tokens that sort otherwise than the ids:
		insertVisit(db, VISIT_1, TRIAL_1, "W1");
		insertVisit(db, VISIT_2, TRIAL_1, "V2");
		insertVisit(db, VISIT_TRIAL_2, TRIAL_2, "V1");
		db.insert("team_member", 2061, "staff_fk", STAFF_1, "trial_fk", TRIAL_1, "role_fk", 803, "sign", true, "modified_user_fk", USER_A);
		db.insert("team_member", 2062, "staff_fk", STAFF_1, "trial_fk", TRIAL_2, "role_fk", 803, "sign", true, "modified_user_fk", USER_A);
		db.insert("input_field", FIELD_EXTERNAL_ID, "field_type", "SINGLE_LINE_TEXT", "name_l10n_key", "field external", "title_l10n_key", "Haemoglobin", "external_id", "LOINC-718",
				"modified_user_fk", USER_A);
		db.insert("input_field", FIELD_LAB, "field_type", "SELECT_ONE_DROPDOWN", "name_l10n_key", "field lab", "title_l10n_key", "title lab", "localized", true,
				"modified_user_fk", USER_A);
		insertEcrf(db, ECRF_EVENTS, TRIAL_1, "events", "1.0", true);
		insertEcrf(db, ECRF_MEDICATION, TRIAL_1, "medication", null, true, "repeatable", true);
		insertEcrf(db, ECRF_INACTIVE, TRIAL_1, "examination", "", false);
		insertEcrf(db, ECRF_SCREENING, TRIAL_1, "screening", null, true);
		insertEcrf(db, ECRF_TRIAL_2, TRIAL_2, "baseline", "2", true);
		insertEcrf(db, 2106, TRIAL_2, "baseline", "10", false);
		insertEcrf(db, 2107, TRIAL_2, "baseline", null, false);
		db.link("ecrf_group", "ecrfs_fk", ECRF_EVENTS, "groups_fk", GROUP_1A);
		db.link("ecrf_group", "ecrfs_fk", ECRF_EVENTS, "groups_fk", 402);
		db.link("ecrf_group", "ecrfs_fk", ECRF_INACTIVE, "groups_fk", 403);
		db.link("ecrf_visit", "ecrfs_fk", ECRF_EVENTS, "visits_fk", VISIT_1);
		db.link("ecrf_visit", "ecrfs_fk", ECRF_EVENTS, "visits_fk", VISIT_2);
		db.link("ecrf_visit", "ecrfs_fk", ECRF_MEDICATION, "visits_fk", VISIT_1);
		db.link("ecrf_visit", "ecrfs_fk", ECRF_TRIAL_2, "visits_fk", VISIT_TRIAL_2);
		// no section, as null and as empty string:
		insertEcrfField(db, SCREENING_AGE, ECRF_SCREENING, FIELD_INTEGER, null, 1, "js_variable_name", "age", "external_id", "AGE-1", "ref", "ref age", "title_l10n_key", "Age in years");
		insertEcrfField(db, SCREENING_REMARK, ECRF_SCREENING, FIELD_TEXT, "", 2, "js_variable_name", "", "optional", true);
		insertEcrfField(db, SCREENING_LAB, ECRF_SCREENING, FIELD_LAB, "labs", 1, "series", true);
		insertEcrfField(db, SCREENING_LAB_VALUE, ECRF_SCREENING, FIELD_EXTERNAL_ID, "labs", 2, "series", true, "optional", true, "js_variable_name", "lab");
		insertEcrfField(db, EVENTS_EVENT, ECRF_EVENTS, FIELD_TEXT, "events", 1, "series", true, "js_variable_name", "event");
		insertEcrfField(db, EVENTS_GRADE, ECRF_EVENTS, FIELD_INTEGER, "events", 2, "series", true, "optional", true);
		insertEcrfField(db, EVENTS_GENERAL, ECRF_EVENTS, FIELD_INTEGER, null, 1);
		insertEcrfField(db, MEDICATION_DRUG, ECRF_MEDICATION, FIELD_TEXT, "drugs", 1, "js_variable_name", "drug");
		insertEcrfField(db, MEDICATION_DOSE, ECRF_MEDICATION, FIELD_INTEGER, "drugs", 2, "series", true);
		insertEcrfField(db, TRIAL_2_GENERAL, ECRF_TRIAL_2, FIELD_TEXT, "general", 1, "trial_fk", TRIAL_2, "js_variable_name", "age");
	}

	private static void insertVisit(FinderDatasetWriter db, long id, long trialId, String token) throws Exception {
		db.insert("visit", id, "trial_fk", trialId, "token", token, "type_fk", VISIT_TYPE, "modified_user_fk", USER_A);
	}

	private static void insertEcrf(FinderDatasetWriter db, long id, long trialId, String name, String revision, boolean active, Object... values) throws Exception {
		db.insert("ecrf", id, append(values, "trial_fk", trialId, "name", name, "title", "title of " + name, "revision", revision, "active", active, "modified_user_fk", USER_A));
	}

	private static void insertEcrfField(FinderDatasetWriter db, long id, long ecrfId, long fieldId, String section, long position, Object... values) throws Exception {
		db.insert("ecrf_field", id, append(new Object[] { "trial_fk", TRIAL_1, "ecrf_fk", ecrfId, "field_fk", fieldId, "section", section, "position", position, "modified_user_fk",
				USER_A }, values));
	}

	/**
	 * Values with an audit trail: of the ones with the same list entry, field, visit, repeat index and index the last one is the current value.
	 */
	private static void insertEcrfValues(FinderDatasetWriter db) throws Exception {
		insertEcrfValue(db, 2301, LIST_ENTRY_ANNA, SCREENING_AGE, null, null, null);
		insertEcrfValue(db, 2302, LIST_ENTRY_ANNA, SCREENING_AGE, null, null, null);
		insertEcrfValue(db, 2303, LIST_ENTRY_ANNA, SCREENING_REMARK, null, null, null);
		insertEcrfValue(db, 2304, LIST_ENTRY_ANNA, SCREENING_LAB, null, null, 0l);
		insertEcrfValue(db, 2305, LIST_ENTRY_ANNA, SCREENING_LAB, null, null, 1l);
		insertEcrfValue(db, 2306, LIST_ENTRY_ANNA, SCREENING_LAB, null, null, 1l);
		insertEcrfValue(db, 2307, LIST_ENTRY_ANNA, SCREENING_LAB_VALUE, null, null, 0l);
		insertEcrfValue(db, 2311, LIST_ENTRY_ANNA, EVENTS_EVENT, VISIT_1, null, 0l);
		insertEcrfValue(db, 2312, LIST_ENTRY_ANNA, EVENTS_EVENT, VISIT_1, null, 0l);
		insertEcrfValue(db, 2313, LIST_ENTRY_ANNA, EVENTS_EVENT, VISIT_1, null, 1l);
		insertEcrfValue(db, 2314, LIST_ENTRY_ANNA, EVENTS_GENERAL, VISIT_1, null, null);
		insertEcrfValue(db, 2315, LIST_ENTRY_ANNA, EVENTS_EVENT, VISIT_2, null, 0l);
		insertEcrfValue(db, 2321, LIST_ENTRY_ANNA, MEDICATION_DRUG, VISIT_1, 0l, null);
		insertEcrfValue(db, 2322, LIST_ENTRY_ANNA, MEDICATION_DOSE, VISIT_1, 0l, 0l);
		insertEcrfValue(db, 2323, LIST_ENTRY_ANNA, MEDICATION_DOSE, VISIT_1, 0l, 1l);
		insertEcrfValue(db, 2324, LIST_ENTRY_ANNA, MEDICATION_DRUG, VISIT_1, 1l, null);
		insertEcrfValue(db, 2325, LIST_ENTRY_ANNA, MEDICATION_DRUG, VISIT_1, 1l, null);
		insertEcrfValue(db, 2326, LIST_ENTRY_ANNA, MEDICATION_DOSE, VISIT_1, 1l, 0l);
		insertEcrfValue(db, 2331, LIST_ENTRY_BERTA, SCREENING_AGE, null, null, null);
		insertEcrfValue(db, 2332, LIST_ENTRY_BERTA, EVENTS_EVENT, VISIT_1, null, 0l);
		insertEcrfValue(db, 2333, LIST_ENTRY_BERTA, EVENTS_EVENT, VISIT_1, null, 0l);
		insertEcrfValue(db, 2334, LIST_ENTRY_BERTA, SCREENING_LAB, null, null, 2l);
		insertEcrfValue(db, 2341, LIST_ENTRY_ANNA_TRIAL_2, TRIAL_2_GENERAL, VISIT_TRIAL_2, null, null);
		insertEcrfValue(db, 2342, LIST_ENTRY_ANNA_TRIAL_2, TRIAL_2_GENERAL, VISIT_TRIAL_2, null, null);
	}

	private static void insertEcrfValue(FinderDatasetWriter db, long id, long listEntryId, long ecrfFieldId, Long visitId, Long repeatIndex, Long index) throws Exception {
		db.insert("input_field_value", id + 1000, "string_value", "value " + id);
		db.insert("ecrf_field_value", id, "list_entry_fk", listEntryId, "ecrf_field_fk", ecrfFieldId, "visit_fk", visitId, "repeat_index", repeatIndex, "index", index, "value_fk",
				id + 1000, "modified_user_fk", USER_A);
	}

	private static void insertEcrfFieldStatus(FinderDatasetWriter db) throws Exception {
		insertFieldStatus(db, 2401, LIST_ENTRY_ANNA, SCREENING_AGE, null, null, null, "ANNOTATION", FIELD_STATUS_ANNOTATION);
		insertFieldStatus(db, 2402, LIST_ENTRY_ANNA, SCREENING_AGE, null, null, null, "ANNOTATION", FIELD_STATUS_ANNOTATION_UPDATED);
		insertFieldStatus(db, 2403, LIST_ENTRY_ANNA, SCREENING_AGE, null, null, null, "QUERY", FIELD_STATUS_QUERY);
		insertFieldStatus(db, 2404, LIST_ENTRY_ANNA, SCREENING_AGE, null, null, null, "QUERY", FIELD_STATUS_QUERY_PROPOSED);
		insertFieldStatus(db, 2405, LIST_ENTRY_ANNA, SCREENING_AGE, null, null, null, "QUERY", FIELD_STATUS_QUERY_RESOLVED);
		insertFieldStatus(db, 2406, LIST_ENTRY_ANNA, SCREENING_AGE, null, null, null, "VALIDATION", FIELD_STATUS_VALIDATION_FAILED);
		insertFieldStatus(db, 2407, LIST_ENTRY_ANNA, SCREENING_LAB, null, null, 0l, "QUERY", FIELD_STATUS_QUERY);
		insertFieldStatus(db, 2408, LIST_ENTRY_ANNA, SCREENING_LAB, null, null, 1l, "VALIDATION", FIELD_STATUS_VALIDATION_FAILED);
		insertFieldStatus(db, 2409, LIST_ENTRY_ANNA, SCREENING_LAB, null, null, 1l, "VALIDATION", FIELD_STATUS_VALIDATION_SUCCESS);
		insertFieldStatus(db, 2410, LIST_ENTRY_ANNA, SCREENING_REMARK, null, null, null, "QUERY", FIELD_STATUS_QUERY);
		insertFieldStatus(db, 2411, LIST_ENTRY_ANNA, EVENTS_EVENT, VISIT_1, null, 0l, "QUERY", FIELD_STATUS_QUERY);
		insertFieldStatus(db, 2412, LIST_ENTRY_ANNA, EVENTS_EVENT, VISIT_1, null, 0l, "QUERY", FIELD_STATUS_QUERY_PROPOSED);
		insertFieldStatus(db, 2413, LIST_ENTRY_ANNA, EVENTS_GENERAL, VISIT_1, null, null, "ANNOTATION", FIELD_STATUS_ANNOTATION);
		insertFieldStatus(db, 2414, LIST_ENTRY_ANNA, EVENTS_EVENT, VISIT_2, null, 0l, "QUERY", FIELD_STATUS_QUERY);
		insertFieldStatus(db, 2421, LIST_ENTRY_ANNA, MEDICATION_DRUG, VISIT_1, 0l, null, "QUERY", FIELD_STATUS_QUERY);
		insertFieldStatus(db, 2422, LIST_ENTRY_ANNA, MEDICATION_DRUG, VISIT_1, 1l, null, "QUERY", FIELD_STATUS_QUERY);
		insertFieldStatus(db, 2423, LIST_ENTRY_ANNA, MEDICATION_DRUG, VISIT_1, 1l, null, "QUERY", FIELD_STATUS_QUERY_RESOLVED);
		insertFieldStatus(db, 2424, LIST_ENTRY_ANNA, MEDICATION_DOSE, VISIT_1, 0l, 0l, "VALIDATION", FIELD_STATUS_VALIDATION_ERROR);
		insertFieldStatus(db, 2431, LIST_ENTRY_BERTA, SCREENING_AGE, null, null, null, "QUERY", FIELD_STATUS_QUERY);
		insertFieldStatus(db, 2432, LIST_ENTRY_BERTA, EVENTS_EVENT, VISIT_1, null, 0l, "VALIDATION", FIELD_STATUS_VALIDATION_FAILED);
		insertFieldStatus(db, 2433, LIST_ENTRY_BERTA, EVENTS_EVENT, VISIT_1, null, 0l, "VALIDATION", FIELD_STATUS_VALIDATION_SUCCESS);
		insertFieldStatus(db, 2441, LIST_ENTRY_ANNA_TRIAL_2, TRIAL_2_GENERAL, VISIT_TRIAL_2, null, null, "QUERY", FIELD_STATUS_QUERY);
		insertFieldStatus(db, 2442, LIST_ENTRY_ANNA_TRIAL_2, TRIAL_2_GENERAL, VISIT_TRIAL_2, null, null, "QUERY", FIELD_STATUS_QUERY_PROPOSED);
		insertFieldStatus(db, 2443, LIST_ENTRY_BLINDED_B, TRIAL_2_GENERAL, VISIT_TRIAL_2, null, null, "QUERY", FIELD_STATUS_QUERY);
	}

	private static void insertFieldStatus(FinderDatasetWriter db, long id, long listEntryId, long ecrfFieldId, Long visitId, Long repeatIndex, Long index, String queue, long statusTypeId)
			throws Exception {
		db.insert("ecrf_field_status_entry", id, "list_entry_fk", listEntryId, "ecrf_field_fk", ecrfFieldId, "visit_fk", visitId, "repeat_index", repeatIndex, "index", index, "queue",
				queue, "status_fk", statusTypeId, "modified_user_fk", USER_A);
	}

	private static void insertEcrfStatus(FinderDatasetWriter db) throws Exception {
		insertEcrfStatusEntry(db, 2501, LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, ECRF_STATUS_VALIDATED, "OK");
		insertEcrfStatusEntry(db, 2502, LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, ECRF_STATUS_VERIFIED, "OK");
		insertEcrfStatusEntry(db, 2503, LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_2, null, ECRF_STATUS_DRAFT, "NOT_VALIDATED");
		insertEcrfStatusEntry(db, 2504, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, ECRF_STATUS_SIGNED, "OK");
		insertEcrfStatusEntry(db, 2505, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, ECRF_STATUS_VERIFIED, "FAILED");
		insertEcrfStatusEntry(db, 2506, LIST_ENTRY_BERTA, ECRF_SCREENING, null, null, ECRF_STATUS_DONE, "PENDING");
		insertEcrfStatusEntry(db, 2507, LIST_ENTRY_BERTA, ECRF_EVENTS, VISIT_1, null, ECRF_STATUS_VERIFIED, "OK");
		insertEcrfStatusEntry(db, 2508, LIST_ENTRY_ANNA_TRIAL_2, ECRF_TRIAL_2, VISIT_TRIAL_2, null, ECRF_STATUS_VERIFIED, "OK");
		insertEcrfStatusEntry(db, 2509, LIST_ENTRY_REX, ECRF_INACTIVE, null, null, ECRF_STATUS_REVIEW, "NOT_VALIDATED");
		insertEcrfStatusEntry(db, 2510, LIST_ENTRY_BLINDED_B, ECRF_TRIAL_2, VISIT_TRIAL_2, null, ECRF_STATUS_VERIFIED, "FAILED");
		insertEcrfStatusEntry(db, 2511, LIST_ENTRY_BLINDED_B, 2107, null, null, ECRF_STATUS_VERIFIED_FINAL, "OK");
	}

	private static void insertEcrfStatusEntry(FinderDatasetWriter db, long id, long listEntryId, long ecrfId, Long visitId, Long repeatIndex, long statusTypeId, String validationStatus)
			throws Exception {
		// times that sort otherwise than the ids:
		db.insert("ecrf_status_entry", id, "list_entry_fk", listEntryId, "ecrf_fk", ecrfId, "visit_fk", visitId, "repeat_index", repeatIndex, "status_fk", statusTypeId,
				"validation_status", validationStatus, "modified_timestamp", getTimestamp(PROBAND_ANNA + 2600 - id), "modified_user_fk", USER_A);
	}

	private static void insertTimelineEvents(FinderDatasetWriter db) throws Exception {
		db.insert("timeline_event_type", 808, "importance_preset", "NORMAL", "title_preset_type", "NONE", "color", "WHITE");
		insertTimelineEvent(db, 901, "2026-06-20", "HIGH");
		insertTimelineEvent(db, 902, "2026-06-25", "LOW");
		insertTimelineEvent(db, 903, "2026-06-30", "HIGH");
		insertTimelineEvent(db, 904, "2026-12-01", "HIGH");
	}

	private static void insertTimelineEvent(FinderDatasetWriter db, long id, String start, String importance) throws Exception {
		db.insert("timeline_event", id, "title", "event " + id, "start", Date.valueOf(start), "importance", importance, "notify", true, "reminder_period", "MONTH", "type_fk", 808,
				"trial_fk", TRIAL_1, "modified_user_fk", USER_A);
	}

	/**
	 * Translated texts, in an order that differs from the one of their keys.
	 */
	private static void insertTexts(FinderDatasetWriter db) throws Exception {
		insertText(db, 911, "DEPARTMENT_NAMES", "department_a=Alpha site\ndepartment_b=Beta site\n");
		insertText(db, 912, "INPUT_FIELD_NAMES", "field\\ localized=Blood pressure\nfield\\ lab=Laboratory\ntag\\ translated=Zone\ninquiry\\ nutrition=Food\n");
		insertText(db, 913, "INPUT_FIELD_TITLES", "title\\ localized=Pressure\ntitle\\ 891=Pressure of the field\ntitle\\ lab=Laboratory value\ntitle\\ nutrition=Diet\ntitle\\ 7023=Meal\n");
		insertText(db, 914, "ECRF_FIELD_SECTIONS", "section\\ 1=Vital signs\nsection\\ 2=Anamnesis\n");
		insertText(db, 915, "INQUIRY_CATEGORIES", "category\\ 1=Vital signs\ncategory\\ 2=Anamnesis\n");
		insertText(db, 7051, "SELECTION_SET_VALUE_NAMES", "value\\ low=Below normal\nvalue\\ high=Above normal\n");
	}

	private static void insertText(FinderDatasetWriter db, long id, String bundle, String text) throws Exception {
		db.insert("bundle_text", id, "bundle", bundle, "locale", "", "text", text);
	}

	private static void insertListEntryStatus(FinderDatasetWriter db) throws Exception {
		db.insert("proband_list_status_log_level", 4111, "log_level", "ENROLLMENT");
		db.insert("proband_list_status_log_level", 4112, "log_level", "SCREENING");
		db.link("proband_list_status_type_log_level", "proband_list_status_types_fk", LIST_STATUS_COUNT, "log_levels_fk", 4111);
		db.link("proband_list_status_type_log_level", "proband_list_status_types_fk", LIST_STATUS_NO_COUNT, "log_levels_fk", 4112);
		db.insert("proband_list_status_entry", 4101, "status_fk", LIST_STATUS_NO_COUNT, "list_entry_fk", LIST_ENTRY_MIA_B, "real_timestamp", Timestamp.valueOf("2026-03-01 09:00:00"),
				"modified_user_fk", USER_A);
		db.insert("proband_list_status_entry", 4102, "status_fk", LIST_STATUS_COUNT, "list_entry_fk", LIST_ENTRY_MIA_B, "real_timestamp", Timestamp.valueOf("2026-02-01 09:00:00"),
				"modified_user_fk", USER_A);
		db.link("proband_list_status_entry_visit_schedule_item", "proband_list_status_entries_fk", 4102, "visit_schedule_items_fk", ITEM_TRIAL_2);
		db.link("proband_list_status_entry_visit_schedule_item", "proband_list_status_entries_fk", 4102, "visit_schedule_items_fk", ITEM_DURATION_TRIAL_2);
	}

	private static void insertListEntryTags(FinderDatasetWriter db) throws Exception {
		insertTagField(db, FIELD_SEX, "SELECT_ONE_RADIO_V", "tag sex", "title_l10n_key", "Sex at birth");
		insertTagField(db, FIELD_SITE, "SELECT_ONE_DROPDOWN", "tag site", "external_id", "SNOMED-1");
		insertTagField(db, FIELD_ARM, "SELECT_ONE_DROPDOWN", "tag arm");
		insertTagField(db, FIELD_CODE, "SINGLE_LINE_TEXT", "tag code");
		insertTagField(db, FIELD_TIME, "TIMESTAMP", "tag time");
		insertTagField(db, FIELD_TRANSLATED, "SINGLE_LINE_TEXT", "tag translated", "title_l10n_key", "title translated", "localized", true);
		// names that sort otherwise than the ids:
		insertSelectionValue(db, SEX_FEMALE, FIELD_SEX, "x female");
		insertSelectionValue(db, SEX_MALE, FIELD_SEX, "male");
		insertSelectionValue(db, SITE_NORTH, FIELD_SITE, "north");
		insertSelectionValue(db, SITE_SOUTH, FIELD_SITE, "south");
		insertSelectionValue(db, ARM_VERUM, FIELD_ARM, "verum");
		insertSelectionValue(db, ARM_PLACEBO, FIELD_ARM, "placebo");
		insertTag(db, TAG_SEX, TRIAL_1, FIELD_SEX, 2, "stratification", true, "excel_value", true, "js_variable_name", "sex", "ref", "ref sex");
		insertTag(db, TAG_SITE, TRIAL_1, FIELD_SITE, 1, "stratification", true, "ecrf_value", true, "title_l10n_key", "Region");
		insertTag(db, TAG_ARM, TRIAL_1, FIELD_ARM, 3, "randomize", true, "js_variable_name", "", "external_id", "ARM-1");
		insertTag(db, TAG_START, TRIAL_1, FIELD_TIME, 5, "excel_date", true, "title_l10n_key", "Start of the stay");
		insertTag(db, TAG_STOP, TRIAL_1, FIELD_TIME, 6, "js_variable_name", "stop");
		// stratification without selection values:
		insertTag(db, 4207, TRIAL_1, FIELD_TRANSLATED, 7, "stratification", true, "title_l10n_key", "title of tag 4207", "comment_l10n_key", "comment of tag 4207");
		insertTag(db, 4211, TRIAL_2, FIELD_CODE, 1, "randomize", true, "js_variable_name", "code");
		insertTag(db, 4212, TRIAL_2, FIELD_SEX, 2, "stratification", true, "js_variable_name", "sex");
		insertTag(db, TAG_START_TRIAL_2, TRIAL_2, FIELD_TIME, 3);
	}

	private static void insertTagField(FinderDatasetWriter db, long id, String fieldType, String name, Object... values) throws Exception {
		db.insert("input_field", id, append(values, "field_type", fieldType, "name_l10n_key", name, "modified_user_fk", USER_A));
	}

	private static void insertSelectionValue(FinderDatasetWriter db, long id, long fieldId, String name) throws Exception {
		db.insert("input_field_selection_set_value", id, "field_fk", fieldId, "name_l10n_key", name, "value", name, "modified_user_fk", USER_A);
	}

	private static void insertTag(FinderDatasetWriter db, long id, long trialId, long fieldId, long position, Object... values) throws Exception {
		db.insert("proband_list_entry_tag", id, append(values, "trial_fk", trialId, "field_fk", fieldId, "position", position, "modified_user_fk", USER_A));
	}

	/**
	 * In trial 1 Anna has all values, Berta an empty arm and a stop before the start, Anna-Maria no arm and no stop, and Rex no values at all.
	 */
	private static void insertListEntryTagValues(FinderDatasetWriter db) throws Exception {
		insertSelectionTagValue(db, 4301, LIST_ENTRY_ANNA, TAG_SEX, SEX_FEMALE);
		insertSelectionTagValue(db, 4302, LIST_ENTRY_ANNA, TAG_SITE, SITE_NORTH);
		insertSelectionTagValue(db, 4303, LIST_ENTRY_ANNA, TAG_ARM, ARM_VERUM);
		insertTimeTagValue(db, 4304, LIST_ENTRY_ANNA, TAG_START, "2026-06-11 08:00:00");
		insertTimeTagValue(db, 4305, LIST_ENTRY_ANNA, TAG_STOP, "2026-06-13 08:00:00");
		insertSelectionTagValue(db, 4311, LIST_ENTRY_BERTA, TAG_SEX, SEX_MALE);
		insertSelectionTagValue(db, 4312, LIST_ENTRY_BERTA, TAG_SITE, SITE_NORTH);
		insertTagValue(db, 4313, LIST_ENTRY_BERTA, TAG_ARM);
		insertTimeTagValue(db, 4314, LIST_ENTRY_BERTA, TAG_START, "2026-06-14 08:00:00");
		insertTimeTagValue(db, 4315, LIST_ENTRY_BERTA, TAG_STOP, "2026-06-12 08:00:00");
		insertSelectionTagValue(db, 4321, LIST_ENTRY_ANNA_MARIA, TAG_SEX, SEX_FEMALE);
		insertSelectionTagValue(db, 4322, LIST_ENTRY_ANNA_MARIA, TAG_SITE, SITE_SOUTH);
		insertTimeTagValue(db, 4323, LIST_ENTRY_ANNA_MARIA, TAG_START, "2026-06-18 08:00:00");
		insertSelectionTagValue(db, 4331, LIST_ENTRY_BLINDED_1, TAG_SEX, SEX_FEMALE);
		insertTimeTagValue(db, 4332, LIST_ENTRY_BLINDED_1, TAG_START, "2026-07-01 08:00:00");
		insertTimeTagValue(db, 4333, LIST_ENTRY_BLINDED_1, TAG_STOP, "2026-07-03 08:00:00");
		insertSelectionTagValue(db, 4336, LIST_ENTRY_BLINDED_2, TAG_ARM, ARM_VERUM);
		insertTagValue(db, 4337, LIST_ENTRY_BLINDED_2, TAG_START);
		insertTagValue(db, 4341, LIST_ENTRY_ANNA_TRIAL_2, 4211, "string_value", "R-001");
		insertSelectionTagValue(db, 4342, LIST_ENTRY_ANNA_TRIAL_2, 4212, SEX_FEMALE);
		insertTimeTagValue(db, 4343, LIST_ENTRY_ANNA_TRIAL_2, TAG_START_TRIAL_2, "2026-06-20 08:00:00");
		insertTagValue(db, 4351, LIST_ENTRY_BLINDED_B, 4211, "string_value", "");
		insertTagValue(db, 4361, LIST_ENTRY_MIA_B, 4211, "string_value", "R-003");
		insertSelectionTagValue(db, 4362, LIST_ENTRY_MIA_B, 4212, SEX_MALE);
		insertTimeTagValue(db, 4363, LIST_ENTRY_MIA_B, TAG_START_TRIAL_2, "2026-06-20 08:00:00");
	}

	private static void insertTagValue(FinderDatasetWriter db, long id, long listEntryId, long tagId, Object... value) throws Exception {
		db.insert("input_field_value", id + 100, value);
		db.insert("proband_list_entry_tag_value", id, "list_entry_fk", listEntryId, "tag_fk", tagId, "value_fk", id + 100, "modified_user_fk", USER_A);
	}

	private static void insertSelectionTagValue(FinderDatasetWriter db, long id, long listEntryId, long tagId, long selectionValueId) throws Exception {
		insertTagValue(db, id, listEntryId, tagId);
		db.link("input_field_value_selection", "input_field_values_fk", id + 100, "selection_values_fk", selectionValueId);
	}

	private static void insertTimeTagValue(FinderDatasetWriter db, long id, long listEntryId, long tagId, String timestamp) throws Exception {
		insertTagValue(db, id, listEntryId, tagId, "timestamp_value", Timestamp.valueOf(timestamp));
	}

	private static void insertRandomizationCodes(FinderDatasetWriter db) throws Exception {
		insertRandomizationList(db, 4511, TRIAL_2, SEX_FEMALE);
		insertRandomizationList(db, 4512, TRIAL_2, SEX_MALE);
		insertRandomizationCode(db, CODE_TRIAL, "R-001", "trial_fk", TRIAL_2);
		insertRandomizationCode(db, CODE_TRIAL_UNUSED, "R-002", "trial_fk", TRIAL_2);
		insertRandomizationCode(db, CODE_FEMALE, "R-001", "randomization_list_fk", 4511);
		insertRandomizationCode(db, CODE_MALE, "R-001", "randomization_list_fk", 4512);
	}

	private static void insertRandomizationList(FinderDatasetWriter db, long id, long trialId, long... selectionValueIds) throws Exception {
		db.insert("stratification_randomization_list", id, "trial_fk", trialId, "modified_user_fk", USER_A);
		for (long selectionValueId : selectionValueIds) {
			db.link("stratification_randomization_list_selection_set_value", "selection_set_values_fk", selectionValueId, "randomization_lists_fk", id);
		}
	}

	private static void insertRandomizationCode(FinderDatasetWriter db, long id, String code, Object... values) throws Exception {
		db.insert("randomization_list_code", id, append(values, "code", code, "modified_user_fk", USER_A));
	}

	/**
	 * Items of all date modes, some of them for a proband group or a visit only.
	 */
	private static void insertVisitSchedule(FinderDatasetWriter db) throws Exception {
		db.insert("visit_type", VISIT_TYPE_TRAVEL, "visible", true, "color", "WHITE", "travel", true);
		db.insert("visit", VISIT_TRAVEL, "trial_fk", TRIAL_1, "token", "X3", "title", "travel visit", "type_fk", VISIT_TYPE_TRAVEL, "modified_user_fk", USER_A);
		db.link("inquiry_visit", "inquiries_fk", INQUIRY_1, "visits_fk", VISIT_2);
		db.link("inquiry_visit", "inquiries_fk", INQUIRY_1, "visits_fk", VISIT_TRAVEL);
		db.link("inquiry_visit", "inquiries_fk", 602, "visits_fk", VISIT_TRAVEL);
		db.link("inquiry_visit", "inquiries_fk", 603, "visits_fk", VISIT_1);
		db.link("inquiry_visit", "inquiries_fk", 604, "visits_fk", VISIT_TRIAL_2);
		insertVisitScheduleItem(db, ITEM_STATIC, TRIAL_1, GROUP_1A, VISIT_1, "a", "STATIC", "start", Timestamp.valueOf("2026-06-12 08:00:00"), "stop",
				Timestamp.valueOf("2026-06-12 10:00:00"), "notify", true);
		insertVisitScheduleItem(db, ITEM_STATIC_INTERNAL, TRIAL_1, GROUP_1A, VISIT_1, "b", "STATIC", "start", Timestamp.valueOf("2026-06-14 08:00:00"), "stop",
				Timestamp.valueOf("2026-06-16 12:00:00"), "internal", true);
		insertVisitScheduleItem(db, ITEM_STATIC_GROUP_B, TRIAL_1, 402l, VISIT_2, null, "STATIC", "start", Timestamp.valueOf("2026-06-25 08:00:00"), "stop",
				Timestamp.valueOf("2026-06-26 08:00:00"), "notify", true);
		insertVisitScheduleItem(db, ITEM_TAGS, TRIAL_1, null, VISIT_2, "tags", "TAGS", "start_tag_fk", TAG_START, "stop_tag_fk", TAG_STOP, "offset_seconds", 3600, "notify", true);
		insertVisitScheduleItem(db, ITEM_DURATION, TRIAL_1, GROUP_1A, VISIT_TRAVEL, "duration", "TAG_DURATION", "start_tag_fk", TAG_START, "duration", 7200);
		insertVisitScheduleItem(db, ITEM_DURATION_ALL, TRIAL_1, null, null, "", "TAG_DURATION", "start_tag_fk", TAG_START, "offset_seconds", 86400, "duration", 3600, "notify", true);
		insertVisitScheduleItem(db, ITEM_STALE, TRIAL_1, 402l, VISIT_TRAVEL, "stale", "STALE");
		insertVisitScheduleItem(db, ITEM_STATIC_ALL, TRIAL_1, null, null, "general", "STATIC", "start", Timestamp.valueOf("2026-06-01 08:00:00"), "stop",
				Timestamp.valueOf("2026-06-02 08:00:00"));
		insertVisitScheduleItem(db, ITEM_TRIAL_2, TRIAL_2, null, VISIT_TRIAL_2, null, "STATIC", "start", Timestamp.valueOf("2026-06-13 08:00:00"), "stop",
				Timestamp.valueOf("2026-06-14 08:00:00"), "internal", true);
		insertVisitScheduleItem(db, ITEM_DURATION_TRIAL_2, TRIAL_2, 404l, VISIT_TRIAL_2, "visit", "TAG_DURATION", "start_tag_fk", TAG_START_TRIAL_2, "duration", 3600, "notify", true);
		db.insert("mass_mail_type", 4702, "visible", true);
		db.insert("mass_mail_status_type", MASS_MAIL_STATUS_DRAFT, "color", "WHITE", "initial", true);
		db.insert("mass_mail", MASS_MAIL_1, "trial_fk", TRIAL_1, "department_fk", DEPARTMENT_A, "type_fk", 4702, "status_fk", 4703, "locale", "en", "modified_user_fk", USER_A);
		db.link("mass_mail_visit_schedule_item", "mass_mails_fk", MASS_MAIL_1, "visit_schedule_items_fk", ITEM_STATIC_GROUP_B);
		db.link("mass_mail_visit_schedule_item", "mass_mails_fk", MASS_MAIL_1, "visit_schedule_items_fk", ITEM_DURATION);
	}

	private static void insertVisitScheduleItem(FinderDatasetWriter db, long id, long trialId, Long groupId, Long visitId, String token, String mode, Object... values)
			throws Exception {
		db.insert("visit_schedule_item", id, append(values, "trial_fk", trialId, "group_fk", groupId, "visit_fk", visitId, "token", token, "mode", mode, "modified_user_fk", USER_A));
	}

	/**
	 * Entities of the departments A and B for the journal, files, notifications and jobs.
	 */
	private static void insertOtherEntities(FinderDatasetWriter db) throws Exception {
		db.insert("trial_status_type", TRIAL_STATUS_IGNORED, "color", "WHITE", "ignore_timeline_events", true);
		db.insert("trial", TRIAL_3, "name", "TRIAL-THREE", "title", "TRIAL-THREE title", "department_fk", DEPARTMENT_A, "status_fk", TRIAL_STATUS_IGNORED, "type_fk", 302, "sponsoring_fk",
				303, "survey_status_fk", 304, "signup_inquiries", true, "proband_alias_format", "T-{0}", "modified_user_fk", USER_A);
		db.insert("course", COURSE_B, "name", "course of site B", "stop", Date.valueOf("2020-01-31"), "department_fk", DEPARTMENT_B, "category_fk", 802, "modified_user_fk", USER_A);
		db.insert("inventory_category", 5004, "color", "WHITE");
		db.insert("inventory", INVENTORY_1, "department_fk", DEPARTMENT_A, "category_fk", 5004, "parent_fk", INVENTORY_ROOM, "owner_fk", STAFF_1, "modified_user_fk", USER_A);
		db.insert("inventory", INVENTORY_B, "department_fk", DEPARTMENT_B, "category_fk", 5004, "modified_user_fk", USER_A);
		for (DBModule module : DBModule.values()) {
			db.insert("criteria", getCriteriaId(module), "module", module.name(), "modified_user_fk", USER_A);
		}
	}

	private static void insertSystemMessages(FinderDatasetWriter db) throws Exception {
		insertSystemMessages(db, INVENTORY_MESSAGES, "INVENTORY_JOURNAL", "inventory_fk", INVENTORY_1, INVENTORY_B);
		insertSystemMessages(db, STAFF_MESSAGES, "STAFF_JOURNAL", "staff_fk", STAFF_1, STAFF_2);
		insertSystemMessages(db, COURSE_MESSAGES, "COURSE_JOURNAL", "course_fk", COURSE_1, COURSE_B);
		insertSystemMessages(db, USER_MESSAGES, "USER_JOURNAL", "user_fk", USER_A, USER_B);
		insertSystemMessages(db, TRIAL_MESSAGES, "TRIAL_JOURNAL", "trial_fk", TRIAL_3, TRIAL_2);
		insertSystemMessages(db, PROBAND_MESSAGES, "PROBAND_JOURNAL", "proband_fk", PROBAND_ANNA, PROBAND_ANNA_B);
		insertSystemMessages(db, CRITERIA_MESSAGES, "CRITERIA_JOURNAL", "criteria_fk", getCriteriaId(DBModule.TRIAL_DB), getCriteriaId(DBModule.PROBAND_DB));
		insertSystemMessages(db, INPUT_FIELD_MESSAGES, "INPUT_FIELD_JOURNAL", "input_field_fk", FIELD_INTEGER, FIELD_TEXT);
		insertSystemMessages(db, MASS_MAIL_MESSAGES, "MASS_MAIL_JOURNAL", "mass_mail_fk", MASS_MAIL_1, MASS_MAIL_LOCKED);
		insertSystemMessages(db, DEPARTMENT_MESSAGES, "DEPARTMENT_JOURNAL", "department_fk", DEPARTMENT_A, DEPARTMENT_B);
		db.insert("journal_category", 5011, "module", "PROBAND_JOURNAL", "color", "WHITE", "visible", true);
		db.insert("journal_category", 5012, "module", "ECRF_JOURNAL", "color", "WHITE");
		db.insert("journal_entry", 5131, "title", "remark", "category_fk", 5011, "proband_fk", PROBAND_ANNA, "modified_timestamp", getRecentTimestamp(5131), "modified_user_fk", USER_B);
		// written by a job, without a user:
		insertSystemMessage(db, 5132, "PROBAND_JOURNAL", "proband_fk", PROBAND_BERTA, "proband_updated", getRecentTimestamp(5132), null);
		db.insert("journal_entry", MESSAGE_WITHOUT_MODULE, "system_message", true, "modified_timestamp", getRecentTimestamp(5133), "modified_user_fk", USER_B);
		db.insert("journal_entry", ENTRY_OTHER_MODULE, "title", "other", "category_fk", 5012, "modified_timestamp", getRecentTimestamp(5133), "modified_user_fk", USER_B);
		insertSystemMessage(db, 5135, "USER_JOURNAL", "user_fk", USER_A, SystemMessageCodes.SUCCESSFUL_LOGON, getRecentTimestamp(5133), USER_A);
		// a search for each module:
		for (DBModule module : DBModule.values()) {
			insertSystemMessage(db, 5141 + module.ordinal(), "CRITERIA_JOURNAL", "criteria_fk", getCriteriaId(module), "search_executed", Timestamp.valueOf("2020-02-01 10:30:00"), USER_B);
		}
	}

	/**
	 * An old one and a recent one of the first record, and a recent one of the other record.
	 */
	private static void insertSystemMessages(FinderDatasetWriter db, long id, String module, String column, long entityId, long otherEntityId) throws Exception {
		insertSystemMessage(db, id, module, column, entityId, "record_created", Timestamp.valueOf("2020-02-01 10:00:00"), USER_A);
		insertSystemMessage(db, id + 1, module, column, entityId, "record_updated", getRecentTimestamp(id + 1), USER_B);
		insertSystemMessage(db, id + 2, module, column, otherEntityId, "record_created", getRecentTimestamp(id + 2), USER_A);
	}

	private static void insertSystemMessage(FinderDatasetWriter db, long id, String module, String column, long entityId, String code, Timestamp timestamp, Long userId)
			throws Exception {
		db.insert("journal_entry", id, "title", code, "system_message", true, "system_message_module", module, "system_message_code", code, column, entityId, "modified_timestamp",
				timestamp, "modified_user_fk", userId);
	}

	/**
	 * In the future, to be recent at the time of each test run.
	 */
	private static Timestamp getRecentTimestamp(long id) {
		return new Timestamp(Timestamp.valueOf("2099-01-01 08:00:00").getTime() + (id - INVENTORY_MESSAGES) * 20L * 60L * 1000L);
	}

	private static void insertFiles(FinderDatasetWriter db) throws Exception {
		db.insert("mime_type", 5201, "mime_type", "application/pdf", "module", "TRIAL_DOCUMENT", "file_name_extensions", "*.pdf");
		db.insert("mime_type", 5202, "mime_type", "image/png", "module", "TRIAL_DOCUMENT", "image", true, "file_name_extensions", "*.png");
		// titles that sort otherwise than the ids:
		insertFile(db, 5211, "TRIAL_DOCUMENT", "trial_fk", TRIAL_2, "/", "x", USER_B, "active", true, "all_departments", true, "public_file", true, "size", 10);
		insertFile(db, FILE_PLAN, "TRIAL_DOCUMENT", "trial_fk", TRIAL_2, "/plan/", "c", USER_B, "active", true, "content_type_fk", 5202, "size", 20, "data", new byte[] { 1, 2, 3 });
		insertFile(db, 5213, "TRIAL_DOCUMENT", "trial_fk", TRIAL_2, "/plan/a/", "d", USER_B, "active", true, "size", 40);
		insertFile(db, 5214, "TRIAL_DOCUMENT", "trial_fk", TRIAL_2, "/plan/b/c/", "a", USER_A, "size", 80);
		insertFile(db, 5215, "TRIAL_DOCUMENT", "trial_fk", TRIAL_2, "/plan_a/x/", "f", USER_A, "active", true, "external_file", true, "external_file_name", "external/5215", "size", 160);
		insertFile(db, 5216, "TRIAL_DOCUMENT", "trial_fk", TRIAL_2, "/planxa/y/", "b", USER_B, "all_departments", true, "content_type_fk", 5202, "size", 320);
		db.link("file_department", "files_fk", FILE_PLAN, "departments_fk", DEPARTMENT_A);
		db.link("file_department", "files_fk", 5213, "departments_fk", DEPARTMENT_B);
		insertFile(db, 5217, "DEPARTMENT_DOCUMENT", "department_fk", DEPARTMENT_A, "/", "g", USER_B, "active", true);
		insertFile(db, 5218, "DEPARTMENT_DOCUMENT", "department_fk", DEPARTMENT_B, "/", "h", USER_B, "active", true);
		insertFile(db, 5221, "INVENTORY_DOCUMENT", "inventory_fk", INVENTORY_1, "/", "i", USER_A);
		insertFile(db, 5222, "STAFF_DOCUMENT", "staff_fk", STAFF_1, "/zz/", "j", USER_A);
		insertFile(db, 10003, "STAFF_DOCUMENT", "staff_fk", STAFF_2, "/a/", "n", USER_A);
		insertFile(db, 5223, "COURSE_DOCUMENT", "course_fk", COURSE_1, "/", "k", USER_A);
		insertFile(db, 5224, "PROBAND_DOCUMENT", "proband_fk", PROBAND_ANNA, "/", "l", USER_A);
		insertFile(db, 5225, "MASS_MAIL_DOCUMENT", "mass_mail_fk", MASS_MAIL_1, "/", "m", USER_A);
	}

	private static void insertFile(FinderDatasetWriter db, long id, String module, String column, long entityId, String logicalPath, String title, long userId, Object... values)
			throws Exception {
		Object[] file = { "module", module, column, entityId, "logical_path", logicalPath, "title", title, "content_type_fk", 5201, "modified_user_fk", userId };
		db.insert("file", id, append(file, values));
	}

	private static void insertFileFolderPresets(FinderDatasetWriter db) throws Exception {
		db.insert("file_folder_preset", 5231, "module", "TRIAL_DOCUMENT", "logical_path", "/plan/a/deep/");
		db.insert("file_folder_preset", 5232, "module", "TRIAL_DOCUMENT", "logical_path", "/contracts/2026/");
		db.insert("file_folder_preset", 5233, "module", "TRIAL_DOCUMENT", "logical_path", "/plan/");
		// as many folders as the limit of the autocomplete, with two subfolders each:
		for (int i = 0; i < 100; i++) {
			db.insert("file_folder_preset", 5701 + i, "module", "STAFF_DOCUMENT", "logical_path", "/f" + i + "/x/");
			db.insert("file_folder_preset", 5801 + i, "module", "STAFF_DOCUMENT", "logical_path", "/f" + i + "/y/");
		}
	}

	private static void insertNotifications(FinderDatasetWriter db) throws Exception {
		db.insert("notification_type", NOTIFICATION_TYPE_REMINDER, "type", "VISIT_SCHEDULE_ITEM_REMINDER", "color", "WHITE", "send", true, "show", true);
		db.insert("notification_type", NOTIFICATION_TYPE_COURSE, "type", "NEW_COURSE", "color", "WHITE", "show", true);
		db.insert("notification_type", NOTIFICATION_TYPE_ACCOUNT, "type", "USER_ACCOUNT", "color", "WHITE", "send", true);
		// subjects that sort otherwise than the ids:
		insertNotification(db, 5311, NOTIFICATION_TYPE_REMINDER, "2026-06-15", "d", "visit_schedule_item_fk", ITEM_STATIC, "department_fk", DEPARTMENT_A);
		insertNotification(db, 5312, NOTIFICATION_TYPE_REMINDER, "2026-06-15", "c", "visit_schedule_item_fk", ITEM_STATIC, "proband_fk", PROBAND_ANNA, "department_fk", DEPARTMENT_A);
		insertNotification(db, 5313, NOTIFICATION_TYPE_REMINDER, "2026-06-14", "b", "visit_schedule_item_fk", ITEM_STATIC, "proband_fk", PROBAND_BERTA, "obsolete", true, "department_fk",
				DEPARTMENT_A);
		insertNotification(db, 5314, NOTIFICATION_TYPE_COURSE, "2026-06-15", "a", "course_fk", COURSE_B, "department_fk", DEPARTMENT_B);
		insertNotification(db, 5315, NOTIFICATION_TYPE_ACCOUNT, "2026-06-16", "e", "user_fk", USER_B);
		insertNotificationRecipient(db, 5321, 5311, STAFF_1, "sent", true);
		insertNotificationRecipient(db, 5322, 5311, STAFF_2, "sent", true);
		insertNotificationRecipient(db, 5323, 5312, STAFF_1);
		insertNotificationRecipient(db, 5324, 5312, STAFF_2, "dropped", true);
		insertNotificationRecipient(db, 5325, 5313, STAFF_1, "sent", true);
		insertNotificationRecipient(db, 5326, 5314, STAFF_1);
		insertNotificationRecipient(db, 5327, 5315, STAFF_2, "dropped", true);
		insertNotificationRecipient(db, 8381, 5312, STAFF_3, "times_processed", 9);
		insertNotificationRecipient(db, 8382, 5312, STAFF_ORGANISATION, "times_processed", 10);
	}

	private static void insertNotification(FinderDatasetWriter db, long id, long typeId, String date, String subject, Object... values) throws Exception {
		db.insert("notification", id, append(values, "type_fk", typeId, "date", Date.valueOf(date), "subject", subject));
	}

	private static void insertNotificationRecipient(FinderDatasetWriter db, long id, long notificationId, long staffId, Object... values) throws Exception {
		db.insert("notification_recipient", id, append(values, "notification_fk", notificationId, "staff_fk", staffId));
	}

	private static void insertMassMails(FinderDatasetWriter db) throws Exception {
		insertCriterionProperty(db, PROPERTY_MASS_MAIL_ID, "MASS_MAIL_DB", "massMail.id", "LONG");
		insertCriterionProperty(db, PROPERTY_MASS_MAIL_DEPARTMENT, "MASS_MAIL_DB", "massMail.department.id", "LONG");
		db.insert("mass_mail_type", 5401, "proband_list_status_required", true);
		db.insert("mass_mail_status_type", 5402, "color", "WHITE", "locked", true, "sending", true);
		db.insert("mass_mail_status_type", 5403, "color", "WHITE", "sending", true);
		// names that sort otherwise than the ids:
		insertMassMail(db, MASS_MAIL_STATUS_MAILS, "c", DEPARTMENT_A, 5401, 4703, "2026-06-01", "trial_fk", TRIAL_2, "proband_list_status_resend", true);
		insertMassMail(db, MASS_MAIL_LOCKED, "b", DEPARTMENT_B, 5401, 5402, "2026-06-10", "trial_fk", TRIAL_2);
		insertMassMail(db, MASS_MAIL_NO_TRIAL, "a", DEPARTMENT_B, 4702, 5403, "2026-06-20");
		db.link("mass_mail_proband_list_status", "mass_mails_fk", MASS_MAIL_STATUS_MAILS, "proband_list_states_fk", LIST_STATUS_COUNT);
		db.link("mass_mail_proband_list_status", "mass_mails_fk", MASS_MAIL_LOCKED, "proband_list_states_fk", LIST_STATUS_COUNT);
		db.link("mass_mail_proband_list_status", "mass_mails_fk", MASS_MAIL_LOCKED, "proband_list_states_fk", LIST_STATUS_NO_COUNT);
		db.link("mass_mail_visit_schedule_item", "mass_mails_fk", MASS_MAIL_LOCKED, "visit_schedule_items_fk", ITEM_TRIAL_2);
		insertMassMailRecipient(db, 5421, MASS_MAIL_LOCKED, PROBAND_ANNA);
		insertMassMailRecipient(db, 5422, MASS_MAIL_LOCKED, PROBAND_BLINDED_B, "sent", true);
		insertMassMailRecipient(db, 5423, MASS_MAIL_LOCKED, PROBAND_MIA_B, "cancelled", true);
		insertMassMailRecipient(db, 5424, MASS_MAIL_LOCKED, null, "times_processed", 9);
		insertMassMailRecipient(db, 5425, MASS_MAIL_LOCKED, PROBAND_BERTA, "times_processed", 10);
		insertMassMailRecipient(db, 5426, MASS_MAIL_NO_TRIAL, PROBAND_ANNA_B);
		insertMassMailRecipient(db, 5427, MASS_MAIL_STATUS_MAILS, PROBAND_BLINDED_B);
		insertMassMailRecipient(db, 5428, MASS_MAIL_1, PROBAND_ANNA, "sent", true);
	}

	private static void insertMassMail(FinderDatasetWriter db, long id, String name, long departmentId, long typeId, long statusId, String start, Object... values) throws Exception {
		db.insert("mass_mail", id, append(values, "name", name, "department_fk", departmentId, "type_fk", typeId, "status_fk", statusId, "start", Timestamp.valueOf(start + " 08:00:00"),
				"locale", "en", "modified_user_fk", USER_A));
	}

	private static void insertMassMailRecipient(FinderDatasetWriter db, long id, long massMailId, Long probandId, Object... values) throws Exception {
		db.insert("mass_mail_recipient", id, append(values, "mass_mail_fk", massMailId, "proband_fk", probandId, "modified_user_fk", USER_A));
	}

	private static void insertJobs(FinderDatasetWriter db) throws Exception {
		db.insert("job_type", JOB_TYPE_TRIAL_DAILY, "module", "TRIAL_JOB", "daily", true, "visible", true);
		db.insert("job_type", JOB_TYPE_TRIAL_MONTHLY, "module", "TRIAL_JOB", "monthly", true);
		db.insert("job_type", 5503, "module", "PROBAND_JOB", "weekly", true);
		db.insert("job_type", 5504, "module", "INPUT_FIELD_JOB", "frequent", true);
		db.insert("job_type", 5505, "module", "DEPARTMENT_JOB", "daily", true);
		db.insert("job_type", 5506, "module", "PROBAND_CRITERIA_JOB");
		// file names that sort otherwise than the ids:
		insertJob(db, 5511, JOB_TYPE_TRIAL_DAILY, "trial_fk", TRIAL_2, "OK", "c", USER_A);
		insertJob(db, 5512, JOB_TYPE_TRIAL_DAILY, "trial_fk", TRIAL_2, "FAILED", "a", USER_B);
		insertJob(db, 5513, JOB_TYPE_TRIAL_MONTHLY, "trial_fk", TRIAL_2, "CREATED", "b", USER_A);
		insertJob(db, 5514, JOB_TYPE_TRIAL_MONTHLY, "trial_fk", TRIAL_1, "PROCESSING", "d", USER_B);
		insertJob(db, 5515, 5503, "proband_fk", PROBAND_ANNA, "OK", "e", USER_A);
		insertJob(db, 5516, 5504, "input_field_fk", FIELD_INTEGER, "OK", "f", USER_A);
		// a job of department A saved by a user of department B:
		insertJob(db, 5517, 5505, "department_fk", DEPARTMENT_A, "OK", "g", USER_B);
		insertJob(db, 5518, 5505, "department_fk", DEPARTMENT_B, "OK", "h", USER_A);
		insertJob(db, 5519, 5506, "criteria_fk", getCriteriaId(DBModule.PROBAND_DB), "OK", "i", USER_B);
	}

	private static void insertJob(FinderDatasetWriter db, long id, long typeId, String column, long entityId, String status, String fileName, long userId) throws Exception {
		db.insert("job", id, "type_fk", typeId, column, entityId, "status", status, "file_name", fileName, "modified_user_fk", userId);
	}

	private static void insertTimelineOfTrial3(FinderDatasetWriter db) throws Exception {
		db.insert("team_member", 5602, "staff_fk", STAFF_1, "trial_fk", TRIAL_3, "role_fk", 803, "access", true, "notify_timeline_event", true, "modified_user_fk", USER_A);
		db.insert("team_member", 5603, "staff_fk", STAFF_2, "trial_fk", TRIAL_3, "role_fk", 803, "modified_user_fk", USER_A);
		db.insert("timeline_event_type", EVENT_TYPE_VISIT, "importance_preset", "NORMAL", "title_preset_type", "NONE", "color", "WHITE");
		// titles that sort otherwise than the ids:
		insertTimelineEvent(db, EVENT_PARENT, "monitoring 3", TRIAL_3, EVENT_TYPE_VISIT, "2026-06-12", "2026-06-22", "show", true, "notify", true);
		insertTimelineEvent(db, 5612, "monitoring 2", TRIAL_3, EVENT_TYPE_VISIT, "2026-06-14", null, "parent_fk", EVENT_PARENT);
		insertTimelineEvent(db, 5613, "monitoring 1", TRIAL_3, 808, "2026-06-16", null, "parent_fk", EVENT_PARENT, "dismissed", true, "notify", true);
		insertTimelineEvent(db, 5614, "report", TRIAL_3, 808, "2026-06-18", null, "show", true, "notify", true);
		insertTimelineEvent(db, 5615, "report", TRIAL_2, 808, "2026-06-17", null, "show", true, "notify", true);
	}

	private static void insertTimelineEvent(FinderDatasetWriter db, long id, String title, long trialId, long typeId, String start, String stop, Object... values) throws Exception {
		db.insert("timeline_event", id, append(values, "title", title, "trial_fk", trialId, "type_fk", typeId, "start", Date.valueOf(start), "stop", stop != null ? Date.valueOf(stop) : null,
				"importance", "NORMAL", "reminder_period", "MONTH", "modified_user_fk", USER_A));
	}

	private static void insertCourse(FinderDatasetWriter db, long id, Date start, Date stop) throws Exception {
		Object[] course = { "name", "course " + id, "start", start, "stop", stop, "department_fk", DEPARTMENT_A, "category_fk", 802, "modified_user_fk", USER_A };
		db.insert("course", id, append(course, getCourseValues(id)));
	}

	/**
	 * What is special about a course, seen from 2026-06-15. The other courses have none of it, their start and stop are the intervals of insertAppointments.
	 */
	private static Object[] getCourseValues(long id) {
		if (id == COURSE_EXPIRING) {
			// until 2026-07-05
			return new Object[] { "expires", true, "validity_period", "MONTH", "category_fk", COURSE_CATEGORY_EXPIRING, "institution_fk", STAFF_ORGANISATION, "trial_fk", TRIAL_1,
					"show_cv_preset", true, "show_training_record_preset", true };
		} else if (id == COURSE_RENEWED) {
			return new Object[] { "institution_fk", STAFF_ORGANISATION, "trial_fk", TRIAL_1 };
		} else if (id == COURSE_RENEWAL) {
			return new Object[] { "trial_fk", TRIAL_2 };
		} else if (id == 835) {
			// too late to register, the course is still to come
			return new Object[] { "self_registration", true, "participation_deadline", Timestamp.valueOf("2026-06-10 12:00:00") };
		} else if (id == 836) {
			return new Object[] { "self_registration", true };
		} else if (id == COURSE_EXPIRING_RENEWED) {
			// until 2026-07-10
			return new Object[] { "expires", true, "validity_period", "MONTH", "trial_fk", TRIAL_LOCKED };
		} else if (id == COURSE_SELF_REGISTRATION) {
			return new Object[] { "self_registration", true, "participation_deadline", Timestamp.valueOf("2026-06-20 12:00:00"), "trial_fk", TRIAL_LOCKED };
		} else if (id == 841) {
			// until 2026-06-10
			return new Object[] { "expires", true, "validity_period", "EXPLICIT", "validity_period_days", 5, "category_fk", COURSE_CATEGORY_EXPIRING };
		} else if (id == 842) {
			// until 2026-12-12
			return new Object[] { "expires", true, "validity_period", "SIX_MONTHS" };
		}
		return new Object[0];
	}

	private static void insertOtherStaff(FinderDatasetWriter db) throws Exception {
		db.insert("staff_category", STAFF_CATEGORY_EXTERNAL, "color", "WHITE", "person", true, "organisation", true);
		db.insert("person_contact_particulars", 6013, "first_name", "Clara", "first_name_normalized", CommonUtil.normalizeFirstName("Clara"), "last_name", "Huber", "last_name_normalized",
				CommonUtil.normalizeLastName("Huber"), "gender", "NOT_KNOWN");
		db.insert("staff", STAFF_3, "person", true, "parent_fk", STAFF_ORGANISATION, "person_particulars_fk", 6013, "department_fk", getStaffDepartmentId(STAFF_3), "category_fk", STAFF_CATEGORY_EXTERNAL,
				"modified_user_fk", USER_A);
		db.insert("organisation_contact_particulars", 6014, "organisation_name", "Institute", "organisation_name_normalized",
				CommonUtil.normalizeOrganisationName("Institute"));
		db.insert("staff", STAFF_ORGANISATION, "organisation_particulars_fk", 6014, "department_fk", getStaffDepartmentId(STAFF_ORGANISATION), "category_fk", STAFF_CATEGORY_EXTERNAL,
				"modified_user_fk", USER_A);
	}

	private static void insertInventory(FinderDatasetWriter db) throws Exception {
		db.insert("inventory_category", INVENTORY_CATEGORY_ROOM, "color", "WHITE", "visible", true, "relevant_for_course_appointments", true, "relevant_for_trial_appointments", true,
				"relevant_for_proband_appointments", true);
		db.insert("inventory_category", INVENTORY_CATEGORY_DEVICE, "color", "WHITE", "relevant_for_course_appointments", true);
		db.insert("inventory", INVENTORY_ROOM, "bookable", true, "department_fk", DEPARTMENT_A, "category_fk", INVENTORY_CATEGORY_ROOM, "modified_user_fk", USER_A);
		db.insert("inventory", INVENTORY_DEVICE, "bookable", true, "parent_fk", INVENTORY_ROOM, "owner_fk", STAFF_ORGANISATION, "department_fk", DEPARTMENT_B, "category_fk", INVENTORY_CATEGORY_DEVICE, "modified_user_fk", USER_A);
	}

	private static Timestamp getOptionalTimestamp(String date) {
		return date != null ? Timestamp.valueOf(date + " 00:00:00") : null;
	}

	/**
	 * Status entries of staff, inventory and probands. Those of person 1 are in insertAppointments.
	 */
	private static void insertStatusEntries(FinderDatasetWriter db) throws Exception {
		db.insert("staff_status_type", STAFF_STATUS_HIDDEN);
		db.insert("staff_status_type", 6022, "hide_availability", true);
		insertStatusEntry(db, "staff_status_entry", 6031, "staff_fk", STAFF_2, 6021, "2026-06-12", "2026-06-16");
		insertStatusEntry(db, "staff_status_entry", 6032, "staff_fk", STAFF_2, 6022, "2026-06-18", null);
		insertStatusEntry(db, "staff_status_entry", 6033, "staff_fk", STAFF_3, STAFF_STATUS_ACTIVE, "2026-06-01", null);
		insertStatusEntry(db, "staff_status_entry", 6034, "staff_fk", STAFF_3, 6021, "2026-06-14", "2026-06-25");
		db.insert("inventory_status_type", 6051, "inventory_active", true, "visible", true);
		db.insert("inventory_status_type", INVENTORY_STATUS_INACTIVE);
		db.insert("inventory_status_type", 6053, "hide_availability", true);
		insertStatusEntry(db, "inventory_status_entry", 6061, "inventory_fk", INVENTORY_ROOM, 6052, "2026-06-12", "2026-06-16", "originator_fk", STAFF_1, "addressee_fk", STAFF_2);
		insertStatusEntry(db, "inventory_status_entry", 6062, "inventory_fk", INVENTORY_ROOM, 6051, "2026-06-18", null, "originator_fk", STAFF_1);
		insertStatusEntry(db, "inventory_status_entry", 6063, "inventory_fk", INVENTORY_DEVICE, 6053, "2026-06-01", null, "originator_fk", STAFF_2, "addressee_fk", STAFF_1);
		insertStatusEntry(db, "inventory_status_entry", 6064, "inventory_fk", INVENTORY_1, 6052, "2026-06-14", "2026-06-25", "originator_fk", STAFF_2, "addressee_fk", STAFF_2);
		insertStatusEntry(db, "inventory_status_entry", 6065, "inventory_fk", INVENTORY_ROOM, 6052, "2026-06-01", "2026-06-05");
		db.insert("proband_status_type", 6071, "proband_active", true, "person", true);
		db.insert("proband_status_type", 6072, "person", true);
		db.insert("proband_status_type", 6073, "person", true, "hide_availability", true);
		insertStatusEntry(db, "proband_status_entry", 6081, "proband_fk", PROBAND_ANNA, 6072, "2026-06-12", "2026-06-16");
		insertStatusEntry(db, "proband_status_entry", 6082, "proband_fk", PROBAND_ANNA, 6071, "2026-06-18", null);
		insertStatusEntry(db, "proband_status_entry", 6083, "proband_fk", PROBAND_BERTA, 6073, "2026-06-01", null);
		insertStatusEntry(db, "proband_status_entry", 6084, "proband_fk", PROBAND_ANNA_B, 6072, "2026-06-14", "2026-06-25");
		insertStatusEntry(db, "proband_status_entry", 6085, "proband_fk", PROBAND_ANNA_MARIA, 6072, "2026-06-13", "2026-06-20");
		insertStatusEntry(db, "proband_status_entry", 6086, "proband_fk", PROBAND_BLINDED_B, 6071, "2026-06-11", "2026-06-17");
	}

	private static void insertStatusEntry(FinderDatasetWriter db, String table, long id, String column, long entityId, long typeId, String start, String stop, Object... values)
			throws Exception {
		db.insert(table, id, append(values, column, entityId, "type_fk", typeId, "start", getOptionalTimestamp(start), "stop", getOptionalTimestamp(stop), "modified_user_fk", USER_A));
	}

	private static void insertInventoryBookings(FinderDatasetWriter db) throws Exception {
		insertBooking(db, 6101, INVENTORY_ROOM, STAFF_1, "2026-06-12", "visits", "proband_fk", PROBAND_ANNA, "trial_fk", TRIAL_1);
		insertBooking(db, 6102, INVENTORY_ROOM, STAFF_1, "2026-06-13", "visits", "proband_fk", PROBAND_BERTA);
		insertBooking(db, 6103, INVENTORY_ROOM, STAFF_2, "2026-06-14", "courses", "course_fk", COURSE_WITH_LECTURER);
		insertBooking(db, 6104, INVENTORY_DEVICE, STAFF_1, "2026-06-15", "Courses 2", "course_fk", COURSE_RENEWAL);
		insertBooking(db, 6105, INVENTORY_DEVICE, STAFF_2, "2026-06-16", "", "trial_fk", TRIAL_2);
		insertBooking(db, 6106, INVENTORY_1, STAFF_1, "2026-06-17", null);
		insertBooking(db, 6107, INVENTORY_ROOM, STAFF_2, "2026-06-25", "visits site B", "proband_fk", PROBAND_ANNA_B, "trial_fk", TRIAL_2);
		insertBooking(db, 6108, INVENTORY_1, STAFF_2, "2026-06-18", "courses", "course_fk", COURSE_B);
		insertBooking(db, 6109, INVENTORY_ROOM, STAFF_2, "2026-06-01", "trials", "trial_fk", TRIAL_1);
	}

	/**
	 * From 8 to 10 o'clock.
	 */
	private static void insertBooking(FinderDatasetWriter db, long id, long inventoryId, long onBehalfOfId, String date, String calendar, Object... values) throws Exception {
		db.insert("inventory_booking", id, append(values, "inventory_fk", inventoryId, "on_behalf_of_fk", onBehalfOfId, "start", Timestamp.valueOf(date + " 08:00:00"), "stop",
				Timestamp.valueOf(date + " 10:00:00"), "calendar", calendar, "modified_user_fk", USER_A));
	}

	/**
	 * Turns with and without a person and a trial. Those of person 1 are in insertAppointments.
	 */
	private static void insertDutyRoster(FinderDatasetWriter db) throws Exception {
		insertTurn(db, 6121, STAFF_2, TRIAL_1, "2026-06-12", "early shift", "ward");
		insertTurn(db, 6122, null, TRIAL_1, "2026-06-13", "late shift", "ward");
		insertTurn(db, 6123, STAFF_2, TRIAL_2, "2026-06-14", "night shift", "study nurse");
		insertTurn(db, 6124, null, null, "2026-06-15", "early shift", "free");
		insertTurn(db, 6125, STAFF_2, null, "2026-06-16", null, null);
		insertTurn(db, 6126, STAFF_3, TRIAL_3, "2026-06-25", "Visit", "Ward 2");
	}

	private static void insertTurn(FinderDatasetWriter db, long id, Long staffId, Long trialId, String date, String title, String calendar) throws Exception {
		db.insert("duty_roster_turn", id, "staff_fk", staffId, "trial_fk", trialId, "start", Timestamp.valueOf(date + " 08:00:00"), "stop", Timestamp.valueOf(date + " 16:00:00"), "title",
				title, "calendar", calendar, "modified_user_fk", USER_A);
	}

	private static void insertMaintenanceSchedule(FinderDatasetWriter db) throws Exception {
		db.insert("maintenance_type", 6141);
		// titles that sort otherwise than the ids:
		insertMaintenanceItem(db, 6151, INVENTORY_ROOM, "2026-06-20", "c", "active", true, "notify", true, "responsible_person_fk", STAFF_1, "responsible_person_proxy_fk", STAFF_2,
				"company_contact_fk", STAFF_ORGANISATION);
		insertMaintenanceItem(db, 6152, INVENTORY_ROOM, "2026-05-01", "b", "active", true, "recurring", true, "recurrence_period", "MONTH", "notify", true, "responsible_person_fk", STAFF_2);
		insertMaintenanceItem(db, 6153, INVENTORY_DEVICE, "2026-06-18", "a", "active", true, "responsible_person_proxy_fk", STAFF_1);
		insertMaintenanceItem(db, 6154, INVENTORY_ROOM, "2026-06-17", "d", "responsible_person_fk", STAFF_1);
		insertMaintenanceItem(db, 6155, INVENTORY_1, "2026-06-10", "e", "active", true, "notify", true, "company_contact_fk", STAFF_ORGANISATION);
		insertMaintenanceItem(db, 6156, INVENTORY_DEVICE, "2026-06-19", "f", "active", true, "notify", true, "dismissed", true, "dismissed_timestamp",
				Timestamp.valueOf("2026-06-19 12:00:00"));
		// not due yet:
		insertMaintenanceItem(db, 6157, INVENTORY_DEVICE, "2026-08-20", "g", "active", true, "notify", true);
	}

	private static void insertMaintenanceItem(FinderDatasetWriter db, long id, long inventoryId, String date, String title, Object... values) throws Exception {
		db.insert("maintenance_schedule_item", id, append(values, "inventory_fk", inventoryId, "date", Date.valueOf(date), "title", title, "type_fk", 6141, "reminder_period", "MONTH",
				"modified_user_fk", USER_A));
	}

	private static void insertCourseParticipations(FinderDatasetWriter db) throws Exception {
		insertCriterionProperty(db, PROPERTY_COURSE_ID, "COURSE_DB", "course.id", "LONG");
		insertCriterionProperty(db, PROPERTY_COURSE_CATEGORY, "COURSE_DB", "course.category.id", "LONG");
		db.insert("course_category", COURSE_CATEGORY_EXPIRING, "color", "WHITE", "visible", true);
		// a renewal that is renewed by its preceding course again, by mistake:
		linkCourseRenewals(db, COURSE_RENEWAL, COURSE_RENEWED);
		linkCourseRenewals(db, COURSE_RENEWED, COURSE_RENEWAL, 835, 836, COURSE_SELF_REGISTRATION, 841, 842);
		linkCourseRenewals(db, COURSE_EXPIRING_RENEWED, COURSE_SELF_REGISTRATION);
		db.insert("course_participation_status_type", PARTICIPATION_REGISTERED, "color", "WHITE", "user_self_registration_initial", true, "admin_initial", true, "relevant_for_course_appointments", true);
		db.insert("course_participation_status_type", PARTICIPATION_PASSED, "color", "WHITE", "pass", true, "relevant_for_course_appointments", true);
		db.insert("course_participation_status_type", PARTICIPATION_CANCELLED, "color", "WHITE", "cancel", true);
		db.insert("cv_section", CV_SECTION, "position", 1, "visible", true);
		db.insert("cv_section", 6172, "position", 2, "visible", true);
		db.insert("training_record_section", TRAINING_RECORD_SECTION, "position", 1, "visible", true);
		db.insert("training_record_section", 6174, "position", 2, "visible", true);
		insertParticipation(db, 6181, COURSE_WITH_LECTURER, STAFF_2, PARTICIPATION_REGISTERED);
		insertParticipation(db, 6182, COURSE_EXPIRING, STAFF_1, PARTICIPATION_PASSED, "show_cv", true, "cv_section_fk", CV_SECTION, "show_training_record", true,
				"training_record_section_fk", TRAINING_RECORD_SECTION);
		insertParticipation(db, 6183, COURSE_EXPIRING_RENEWED, STAFF_1, PARTICIPATION_PASSED, "show_cv", true, "cv_section_fk", 6172, "show_training_record", true,
				"training_record_section_fk", 6174);
		insertParticipation(db, 6184, COURSE_SELF_REGISTRATION, STAFF_1, PARTICIPATION_REGISTERED, "cv_section_fk", CV_SECTION, "training_record_section_fk", TRAINING_RECORD_SECTION);
		insertParticipation(db, 6185, COURSE_EXPIRING_RENEWED, STAFF_2, PARTICIPATION_PASSED);
		insertParticipation(db, 6186, COURSE_EXPIRING_RENEWED, STAFF_3, PARTICIPATION_CANCELLED);
		insertParticipation(db, 6187, COURSE_RENEWAL, STAFF_2, PARTICIPATION_REGISTERED);
		insertParticipation(db, 6188, 841, STAFF_2, PARTICIPATION_PASSED);
		insertParticipation(db, 6189, COURSE_EXPIRING, STAFF_3, PARTICIPATION_REGISTERED);
		insertParticipation(db, 6190, COURSE_B, STAFF_1, PARTICIPATION_CANCELLED, "show_cv", true, "cv_section_fk", CV_SECTION);
	}

	private static void linkCourseRenewals(FinderDatasetWriter db, long courseId, long... renewalIds) throws Exception {
		for (long renewalId : renewalIds) {
			db.link("course_renewal", "preceding_courses_fk", courseId, "renewals_fk", renewalId);
		}
	}

	private static void insertParticipation(FinderDatasetWriter db, long id, long courseId, long staffId, long statusId, Object... values) throws Exception {
		db.insert("course_participation_status_entry", id, append(values, "course_fk", courseId, "staff_fk", staffId, "status_fk", statusId, "modified_user_fk", USER_A));
	}

	/**
	 * Input fields with categories, selection set values and units.
	 */
	private static void insertInquiryFields(FinderDatasetWriter db) throws Exception {
		insertCriterionProperty(db, PROPERTY_INPUT_FIELD_ID, "INPUT_FIELD_DB", "inputField.id", "LONG");
		insertField(db, FIELD_WEIGHT, "FLOAT", "inquiry weight", "title_l10n_key", "Weight in kg", "category", "vitals");
		insertField(db, FIELD_SMOKER, "SELECT_ONE_DROPDOWN", "inquiry smoker", "external_id", "HL7-9", "category", "habits");
		insertField(db, FIELD_SKETCH, "SKETCH", "inquiry sketch", "category", "Habits 2");
		insertField(db, FIELD_NUTRITION, "MULTI_LINE_TEXT", "inquiry nutrition", "localized", true, "title_l10n_key", "title nutrition", "top_comment_l10n_key", "top comment",
				"bottom_comment_l10n_key", "bottom comment", "text_preset_l10n_key", "preset text", "validation_error_msg_l10n_key", "error message", "category", "");
		// names that sort otherwise than the ids:
		insertSelectionValue(db, SMOKER_DAILY, FIELD_SMOKER, "smokes daily", "S3");
		insertSelectionValue(db, 7012, FIELD_SMOKER, "smokes at times", "S2", "preset", true);
		insertSelectionValue(db, SMOKER_NEVER, FIELD_SMOKER, "never smoked", "S1", "preset", true);
		insertSelectionValue(db, 7014, FIELD_SKETCH, "left", "L", "strokes_id", "stroke 1");
		insertSelectionValue(db, 7015, FIELD_SKETCH, "arm", "A", "strokes_id", "stroke 2");
		insertSelectionValue(db, 7016, FIELD_LAB, "value low", "1", "localized", true, "row_l10n_key", "row 1");
		insertSelectionValue(db, 7017, FIELD_LAB, "value high", "2", "localized", true, "column_l10n_key", "column 1");
		insertSelectionValue(db, 7018, FIELD_LOCALIZED, "other", "1");
		insertUnit(db, UNIT_KILOGRAM, FIELD_WEIGHT, "kilogram", "kg", 2, "preset", true);
		insertUnit(db, 7062, FIELD_WEIGHT, "gram", "g", 1);
		insertUnit(db, 7063, FIELD_WEIGHT, "pound", "lb", 2);
		insertUnit(db, 7064, FIELD_LAB, "unit lab", "mg", 1, "localized", true, "validation_error_msg_l10n_key", "unit error");
	}

	private static void insertField(FinderDatasetWriter db, long id, String fieldType, String name, Object... values) throws Exception {
		db.insert("input_field", id, append(values, "field_type", fieldType, "name_l10n_key", name, "modified_user_fk", USER_A));
	}

	private static void insertSelectionValue(FinderDatasetWriter db, long id, long fieldId, String name, String value, Object... values) throws Exception {
		db.insert("input_field_selection_set_value", id, append(values, "field_fk", fieldId, "name_l10n_key", name, "value", value, "modified_user_fk", USER_A));
	}

	private static void insertUnit(FinderDatasetWriter db, long id, long fieldId, String name, String value, long position, Object... values) throws Exception {
		db.insert("input_field_unit", id, append(values, "field_fk", fieldId, "name_l10n_key", name, "value", value, "position", position, "modified_user_fk", USER_A));
	}

	/**
	 * Inquiries without visits in trial 3, and more of them in trial 2. No category is null or an empty string.
	 */
	private static void insertInquiriesOfTrial3(FinderDatasetWriter db) throws Exception {
		insertInquiry(db, INQUIRY_WEIGHT, TRIAL_3, FIELD_WEIGHT, "body", 2, "active", true, "active_signup", true, "excel_value", true, "js_variable_name", "weight", "ref", "ref weight");
		insertInquiry(db, INQUIRY_SMOKER, TRIAL_3, FIELD_SMOKER, "body", 1, "active", true, "js_variable_name", "");
		insertInquiry(db, INQUIRY_NUTRITION, TRIAL_3, FIELD_NUTRITION, null, 3, "title_l10n_key", "title 7023", "comment_l10n_key", "comment 7023");
		insertInquiry(db, INQUIRY_SKETCH, TRIAL_3, FIELD_SKETCH, "", 4, "active", true, "active_signup", true, "excel_date", true, "js_variable_name", "sketch", "title_l10n_key",
				"Drawing", "external_id", "INQ-1");
		insertInquiry(db, INQUIRY_SMOKER_VISIT, TRIAL_2, FIELD_SMOKER, "body", 1, "active", true, "excel_value", true, "excel_date", true, "js_variable_name", "smoker");
		insertInquiry(db, 7026, TRIAL_2, FIELD_WEIGHT, "body", 2, "active", true, "js_variable_name", "weight");
		db.link("inquiry_visit", "inquiries_fk", INQUIRY_SMOKER_VISIT, "visits_fk", VISIT_TRIAL_2);
		insertInquiryValue(db, 7031, INQUIRY_WEIGHT, PROBAND_ANNA, null, "float_value", 70.5, "unit_fk", UNIT_KILOGRAM);
		insertInquiryValue(db, 7032, INQUIRY_SMOKER, PROBAND_ANNA, null);
		insertInquiryValue(db, 7033, INQUIRY_NUTRITION, PROBAND_ANNA, null, "string_value", "no salt", "truncated_string_value", "no salt");
		insertInquiryValue(db, 7034, INQUIRY_NUTRITION, PROBAND_CARL, null, "string_value", "No sugar", "truncated_string_value", "No sugar");
		insertInquiryValue(db, 7035, INQUIRY_NUTRITION, PROBAND_BERTA, null, "string_value", "no salt", "truncated_string_value", "no salt");
		insertInquiryValue(db, 7036, INQUIRY_WEIGHT, PROBAND_CARL, null, "float_value", 80.0, "unit_fk", 7062);
		insertInquiryValue(db, 7037, INQUIRY_SMOKER_VISIT, PROBAND_ANNA, VISIT_TRIAL_2);
		insertInquiryValue(db, 7038, INQUIRY_SMOKER_VISIT, PROBAND_BLINDED_B, VISIT_TRIAL_2);
		insertInquiryValue(db, 7039, INQUIRY_SKETCH, PROBAND_CARL, null, "file_value_fk", FILE_PLAN);
		linkSelectionValue(db, 7032, SMOKER_NEVER);
		linkSelectionValue(db, 7037, SMOKER_NEVER);
		linkSelectionValue(db, 7038, SMOKER_DAILY);
	}

	private static void insertInquiry(FinderDatasetWriter db, long id, long trialId, long fieldId, String category, long position, Object... values) throws Exception {
		db.insert("inquiry", id, append(values, "trial_fk", trialId, "field_fk", fieldId, "category", category, "position", position, "modified_user_fk", USER_A));
	}

	private static void insertInquiryValue(FinderDatasetWriter db, long id, long inquiryId, long probandId, Long visitId, Object... value) throws Exception {
		db.insert("input_field_value", id + 100, value);
		db.insert("inquiry_value", id, "inquiry_fk", inquiryId, "proband_fk", probandId, "visit_fk", visitId, "value_fk", id + 100, "modified_user_fk", USER_A);
	}

	private static void linkSelectionValue(FinderDatasetWriter db, long inquiryValueId, long selectionValueId) throws Exception {
		db.link("input_field_value_selection", "input_field_values_fk", inquiryValueId + 100, "selection_values_fk", selectionValueId);
	}

	private static void insertMoneyTransfersWithoutTrial(FinderDatasetWriter db) throws Exception {
		db.insert("bank_account", BANK_ACCOUNT, "active", true, "proband_fk", PROBAND_CARL, "modified_user_fk", USER_A);
		insertMoneyTransfer(db, 7071, PROBAND_ANNA, null, "PETTY_CASH", "meals 10", true);
		insertMoneyTransfer(db, 7072, PROBAND_ANNA, null, "WIRE_TRANSFER", "meals 2", false);
		insertMoneyTransfer(db, 7073, PROBAND_ANNA, null, "PETTY_CASH", null, false);
		insertMoneyTransfer(db, 7074, PROBAND_CARL, null, "WIRE_TRANSFER", "", true, "bank_account_fk", BANK_ACCOUNT);
		insertMoneyTransfer(db, 7075, PROBAND_ANNA_B, TRIAL_2, "PETTY_CASH", "Travel", true);
	}

	private static void insertDiagnosis(FinderDatasetWriter db, long id, Timestamp start, Timestamp stop) throws Exception {
		db.insert("diagnosis", id, "start", start, "stop", stop, "proband_fk", PROBAND_ANNA, "code_fk", 805, "modified_user_fk", USER_A);
	}

	/**
	 * Alpha ids with the revision of the settings, some of them without a primary code or not valid, and one of the revision before.
	 */
	private static void insertIcdCodes(FinderDatasetWriter db) throws Exception {
		insertIcdSyst(db, 8061, ICD_REVISION);
		insertIcdSyst(db, 8062, ICD_REVISION_OLD);
		insertRubric(db, "icd_syst_block", 8063, "icd_syst_fk", 8061, "A00-A09", "Intestinal infections", false);
		insertRubric(db, "icd_syst_block", 8064, "icd_syst_fk", 8061, "B00-B09", "Viral infections", true);
		// the same label again, and none:
		insertRubric(db, "icd_syst_block", 8065, "icd_syst_fk", 8062, "A00-A09", "Intestinal infections", false);
		insertRubric(db, "icd_syst_block", 8066, "icd_syst_fk", 8062, "C00-C09", "", false);
		insertRubric(db, "icd_syst_category", 8067, "icd_syst_fk", 8061, "A00", "Cholera", false);
		insertRubric(db, "icd_syst_category", 8068, "icd_syst_fk", 8061, "A00.0", "Classical cholera", true);
		insertRubric(db, "icd_syst_category", 8069, "icd_syst_fk", 8062, "A00.0", "Classical cholera", true);
		insertRubric(db, "icd_syst_category", 8070, "icd_syst_fk", 8062, "B00", "", true);
		insertAlphaId(db, ALPHA_ID_CHOLERA, 8061, ALPHA_ID_REVISION, "A00.0", "Cholera", true);
		insertAlphaId(db, 8012, 8061, ALPHA_ID_REVISION, "A00.1", "Acute cholera", true);
		insertAlphaId(db, 8013, 8061, ALPHA_ID_REVISION, "A01.0", "Typhoid fever", true);
		insertAlphaId(db, 8014, 8061, ALPHA_ID_REVISION, "A01.0", "Typhoid fever", true);
		insertAlphaId(db, 8015, 8061, ALPHA_ID_REVISION, "A00.9", "Cholera, not valid", false);
		insertAlphaId(db, 8016, 8061, ALPHA_ID_REVISION, null, "Cholera, no code", true);
		insertAlphaId(db, 8017, 8061, ALPHA_ID_REVISION, "", "Cholera, empty code", true);
		insertAlphaId(db, 8018, 8062, ALPHA_ID_REVISION_OLD, "A00.0", "Cholera, old", true);
	}

	private static void insertIcdSyst(FinderDatasetWriter db, long id, String revision) throws Exception {
		db.insert("icd_syst", id, "revision", revision, "hash", id);
	}

	private static void insertRubric(FinderDatasetWriter db, String table, long id, String systColumn, long systId, String code, String label, boolean last) throws Exception {
		db.insert(table, id, systColumn, systId, "code", code, "preferred_rubric_label", label, "last", last);
	}

	private static void insertAlphaId(FinderDatasetWriter db, long id, long systId, String revision, String code, String text, boolean valid) throws Exception {
		db.insert("alpha_id", id, "systematics_fk", systId, "revision", revision, "primary_code", code, "text", text, "valid", valid, "hash", id);
	}

	private static void insertOpsCodes(FinderDatasetWriter db) throws Exception {
		db.insert("ops_syst", 8081, "revision", OPS_REVISION, "hash", 8081);
		db.insert("ops_syst", 8082, "revision", OPS_REVISION_OLD, "hash", 8082);
		insertRubric(db, "ops_syst_block", 8083, "ops_syst_fk", 8081, "5-42...5-54", "Surgery of the digestive tract", false);
		insertRubric(db, "ops_syst_block", 8084, "ops_syst_fk", 8081, "1-63...1-65", "Endoscopy", true);
		insertRubric(db, "ops_syst_block", 8085, "ops_syst_fk", 8082, "1-63...1-65", "Endoscopy", true);
		insertRubric(db, "ops_syst_block", 8086, "ops_syst_fk", 8082, "1-70...1-79", "", true);
		insertRubric(db, "ops_syst_category", 8087, "ops_syst_fk", 8081, "5-470", "Appendectomy", false);
		insertRubric(db, "ops_syst_category", 8088, "ops_syst_fk", 8081, "5-470.0", "Open appendectomy", true);
		insertRubric(db, "ops_syst_category", 8089, "ops_syst_fk", 8082, "5-470.0", "Open appendectomy", true);
		insertRubric(db, "ops_syst_category", 8090, "ops_syst_fk", 8082, "1-632", "", true);
		insertOpsCode(db, 8071, 8081, OPS_CODE_REVISION, "5-470.0", "Open appendectomy");
		insertOpsCode(db, 8072, 8081, OPS_CODE_REVISION, "5-470.1", "Laparoscopic appendectomy");
		insertOpsCode(db, 8073, 8081, OPS_CODE_REVISION, "1-632", "Gastroscopy");
		insertOpsCode(db, 8074, 8081, OPS_CODE_REVISION, "1-632", "Gastroscopy");
		insertOpsCode(db, 8075, 8081, OPS_CODE_REVISION, null, "Appendectomy, no code");
		insertOpsCode(db, 8076, 8081, OPS_CODE_REVISION, "", "Appendectomy, empty code");
		insertOpsCode(db, 8077, 8082, OPS_CODE_REVISION_OLD, "5-470.0", "Appendectomy, old");
	}

	private static void insertOpsCode(FinderDatasetWriter db, long id, long systId, String revision, String code, String text) throws Exception {
		db.insert("ops_code", id, "systematics_fk", systId, "revision", revision, "type", "SINGLE_KEY", "first_code", code, "text", text, "hash", id);
	}

	/**
	 * Products with substances and ATC codes. Water has neither, Saline has no ATC code, and one product is of the revision before.
	 */
	private static void insertAsps(FinderDatasetWriter db) throws Exception {
		insertSubstance(db, SUBSTANCE_ACETYLSALICYLIC_ACID, "Acetylsalicylic acid", ASP_REVISION);
		insertSubstance(db, SUBSTANCE_PARACETAMOL, "Paracetamol", ASP_REVISION);
		insertSubstance(db, 8033, "Caffeine", ASP_REVISION);
		insertSubstance(db, 8034, "Substance without product", ASP_REVISION);
		insertSubstance(db, 8035, "Acetylsalicylic acid", ASP_REVISION_OLD);
		insertAsp(db, ASP_ASPIRIN, "Aspirin", "1-100", ASP_REVISION, SUBSTANCE_ACETYLSALICYLIC_ACID);
		insertAsp(db, 8022, "Thomapyrin", "1-200", ASP_REVISION, SUBSTANCE_ACETYLSALICYLIC_ACID, SUBSTANCE_PARACETAMOL, 8033);
		insertAsp(db, 8023, "Mexalen", "1-300", ASP_REVISION, SUBSTANCE_PARACETAMOL);
		insertAsp(db, 8024, "Water", "1-400", ASP_REVISION);
		insertSubstance(db, 10001, "Sodium chloride", ASP_REVISION);
		insertAsp(db, 10002, "Saline", "1-600", ASP_REVISION, 10001);
		insertAsp(db, 8025, "Aspirin old", "1-500", ASP_REVISION_OLD, 8035);
		insertAtcCode(db, 8041, ASP_ASPIRIN, "N02BA01", ASP_REVISION);
		insertAtcCode(db, 8042, ASP_ASPIRIN, "B01AC06", ASP_REVISION);
		insertAtcCode(db, 8043, 8022, "N02BA51", ASP_REVISION);
		insertAtcCode(db, 8044, 8022, "N02BA01", ASP_REVISION);
		insertAtcCode(db, 8045, 8023, "N02BE01", ASP_REVISION);
		insertAtcCode(db, 8046, 8023, "", ASP_REVISION);
		insertAtcCode(db, 8047, 8025, "N02BA99", ASP_REVISION_OLD);
	}

	private static void insertSubstance(FinderDatasetWriter db, long id, String name, String revision) throws Exception {
		db.insert("asp_substance", id, "name", name, "revision", revision);
	}

	private static void insertAsp(FinderDatasetWriter db, long id, String name, String registrationNumber, String revision, long... substanceIds) throws Exception {
		db.insert("asp", id, "name", name, "registration_number", registrationNumber, "revision", revision);
		for (long substanceId : substanceIds) {
			db.link("asp_ingredient", "asps_fk", id, "substances_fk", substanceId);
		}
	}

	private static void insertAtcCode(FinderDatasetWriter db, long id, long aspId, String code, String revision) throws Exception {
		db.insert("asp_atc_code", id, "asp_fk", aspId, "code", code, "revision", revision);
	}

	/**
	 * Diagnoses, procedures and medications of Berta, and a few of others. The diagnoses of Anna are in insertAppointments.
	 */
	private static void insertMedicalHistory(FinderDatasetWriter db) throws Exception {
		insertHistory(db, "diagnosis", DIAGNOSIS_BERTA, PROBAND_BERTA, "2026-06-12", "2026-06-16", "code_fk", ALPHA_ID_CHOLERA);
		insertHistory(db, "diagnosis", 8112, PROBAND_BERTA, "2026-06-14", null, "code_fk", 8013);
		insertHistory(db, "diagnosis", DIAGNOSIS_BERTA_NO_START, PROBAND_BERTA, null, null, "code_fk", ALPHA_ID_CHOLERA);
		insertHistory(db, "diagnosis", 8114, PROBAND_CARL, null, null, "code_fk", 8018);
		insertHistory(db, "procedure", PROCEDURE_BERTA, PROBAND_BERTA, "2026-06-12", "2026-06-16", "code_fk", 8071);
		insertHistory(db, "procedure", 8122, PROBAND_BERTA, "2026-06-14", null, "code_fk", 8073);
		insertHistory(db, "procedure", 8123, PROBAND_BERTA, null, null, "code_fk", 8071);
		insertHistory(db, "procedure", 8124, PROBAND_CARL, null, null, "code_fk", 8077);
		insertHistory(db, "medication", 8131, PROBAND_BERTA, "2026-06-12", "2026-06-16", "asp_fk", ASP_ASPIRIN, "dose_unit", "mg");
		insertHistory(db, "medication", 8132, PROBAND_BERTA, "2026-06-14", null, "dose_unit", "Mg/ml");
		insertHistory(db, "medication", 8133, PROBAND_BERTA, "2026-06-12", "2026-06-16", "diagnosis_fk", DIAGNOSIS_BERTA, "asp_fk", ASP_ASPIRIN, "dose_unit", "mg");
		insertHistory(db, "medication", 8134, PROBAND_BERTA, "2026-06-12", null, "procedure_fk", PROCEDURE_BERTA, "asp_fk", 8023, "dose_unit", "drops");
		insertHistory(db, "medication", 8135, PROBAND_BERTA, null, null, "dose_unit", "");
		insertHistory(db, "medication", 8136, PROBAND_CARL, null, null, "asp_fk", 8025);
		linkMedicationSubstances(db, 8131, SUBSTANCE_ACETYLSALICYLIC_ACID);
		linkMedicationSubstances(db, 8132, SUBSTANCE_ACETYLSALICYLIC_ACID, SUBSTANCE_PARACETAMOL);
		linkMedicationSubstances(db, 8135, SUBSTANCE_PARACETAMOL);
		linkMedicationSubstances(db, 8136, 8035);
	}

	private static void insertHistory(FinderDatasetWriter db, String table, long id, long probandId, String start, String stop, Object... values) throws Exception {
		db.insert(table, id, append(values, "proband_fk", probandId, "start", getOptionalTimestamp(start), "stop", getOptionalTimestamp(stop), "modified_user_fk", USER_A));
	}

	private static void linkMedicationSubstances(FinderDatasetWriter db, long medicationId, long... substanceIds) throws Exception {
		for (long substanceId : substanceIds) {
			db.link("medication_ingredient", "medications_fk", medicationId, "substances_fk", substanceId);
		}
	}

	private static void insertAddressTypes(FinderDatasetWriter db) throws Exception {
		db.insert("address_type", ADDRESS_TYPE_HOME, "staff", true, "proband", true);
		db.insert("address_type", 8202, "staff", true);
		db.insert("address_type", ADDRESS_TYPE_STABLE, "animal", true);
		db.insert("contact_detail_type", CONTACT_DETAIL_TYPE_EMAIL, "staff", true, "proband", true, "email", true);
		db.insert("contact_detail_type", CONTACT_DETAIL_TYPE_PHONE, "staff", true, "phone", true);
		db.insert("contact_detail_type", CONTACT_DETAIL_TYPE_CHIP, "animal", true);
	}

	private static void insertHyperlinks(FinderDatasetWriter db) throws Exception {
		db.insert("hyperlink_category", 8221, "module", "TRIAL_HYPERLINK", "visible", true);
		db.insert("hyperlink_category", 8222, "module", "INVENTORY_HYPERLINK", "visible", true);
		db.insert("hyperlink_category", 8223, "module", "STAFF_HYPERLINK", "visible", true);
		db.insert("hyperlink_category", 8224, "module", "COURSE_HYPERLINK", "visible", true);
		db.insert("hyperlink_category", HYPERLINK_CATEGORY_HIDDEN, "module", "TRIAL_HYPERLINK");
		// titles that sort otherwise than the ids:
		insertHyperlink(db, 8141, 8221, "trial_fk", TRIAL_1, "e", USER_B, "active", true, "all_departments", true);
		insertHyperlink(db, 8142, 8221, "trial_fk", TRIAL_1, "d", USER_B, "active", true);
		insertHyperlink(db, 8143, 8221, "trial_fk", TRIAL_1, "c", USER_B, "active", true);
		insertHyperlink(db, 8144, HYPERLINK_CATEGORY_HIDDEN, "trial_fk", TRIAL_1, "b", USER_A);
		insertHyperlink(db, 8145, 8221, "trial_fk", TRIAL_2, "a", USER_B);
		insertHyperlink(db, 8146, 8222, "inventory_fk", INVENTORY_1, "f", USER_B, "active", true, "all_departments", true);
		insertHyperlink(db, 8147, 8223, "staff_fk", STAFF_1, "g", USER_B, "active", true, "all_departments", true);
		insertHyperlink(db, 8148, 8224, "course_fk", COURSE_1, "h", USER_B, "active", true, "all_departments", true);
		db.link("hyperlink_department", "hyperlinks_fk", 8142, "departments_fk", DEPARTMENT_A);
		db.link("hyperlink_department", "hyperlinks_fk", 8143, "departments_fk", DEPARTMENT_B);
	}

	private static void insertHyperlink(FinderDatasetWriter db, long id, long categoryId, String column, long entityId, String title, long userId, Object... values) throws Exception {
		db.insert("hyperlink", id, append(values, "category_fk", categoryId, column, entityId, "title", title, "modified_user_fk", userId));
	}

	private static void insertInventoryTags(FinderDatasetWriter db) throws Exception {
		db.insert("inventory_tag", INVENTORY_TAG_SERIAL, "visible", true, "excel", true);
		db.insert("inventory_tag", 8232, "visible", true);
		db.insert("inventory_tag", INVENTORY_TAG_HIDDEN, "excel", true);
		insertInventoryTagValue(db, 8234, INVENTORY_ROOM, INVENTORY_TAG_SERIAL, "c");
		insertInventoryTagValue(db, 8235, INVENTORY_ROOM, 8232, "a");
		insertInventoryTagValue(db, 8236, INVENTORY_1, INVENTORY_TAG_SERIAL, "b");
	}

	private static void insertInventoryTagValue(FinderDatasetWriter db, long id, long inventoryId, long tagId, String value) throws Exception {
		db.insert("inventory_tag_value", id, "inventory_fk", inventoryId, "tag_fk", tagId, "value", value, "modified_user_fk", USER_A);
	}

	/**
	 * More rows of the tables of types, whose other rows are with the entities that use them.
	 */
	private static void insertOtherTypes(FinderDatasetWriter db) throws Exception {
		insertCriterionProperty(db, PROPERTY_DEPARTMENT_ID, "DEPARTMENT_DB", "department.id", "LONG");
		insertCriterionProperty(db, PROPERTY_INVENTORY_ID, "INVENTORY_DB", "inventory.id", "LONG");
		// for the tests of their DAOs:
		insertCriterionProperty(db, PROPERTY_STAFF_ID, "STAFF_DB", "staff.id", "LONG");
		insertCriterionProperty(db, PROPERTY_TRIAL_ID, "TRIAL_DB", "trial.id", "LONG");
		insertCriterionProperty(db, PROPERTY_USER_ID, "USER_DB", "user.id", "LONG");
		db.insert("lecturer_competence", LECTURER_COMPETENCE_HIDDEN);
		insertLecturer(db, 8245, COURSE_B, STAFF_3, LECTURER_COMPETENCE_HIDDEN);
		insertLecturer(db, 8246, COURSE_B, STAFF_ORGANISATION, LECTURER_COMPETENCE_VISIBLE);
		db.insert("maintenance_type", 8242, "visible", true);
		db.insert("cv_section", CV_SECTION_HIDDEN, "position", 0);
		db.insert("job_type", 8244, "module", "TRIAL_JOB", "visible", true, "trial_fk", TRIAL_2);
		linkMassMailStatusTransition(db, MASS_MAIL_STATUS_DRAFT, 5403);
		linkMassMailStatusTransition(db, MASS_MAIL_STATUS_DRAFT, MASS_MAIL_STATUS_DRAFT);
		linkMassMailStatusTransition(db, MASS_MAIL_STATUS_DRAFT, 5402);
		// not on the cancelled status, which would then count as a valid participation:
		db.insert("course_participation_status_type", 8247, "color", "WHITE", "admin_self_registration_initial", true, "user_initial", true);
		linkParticipationTransition(db, "admin", PARTICIPATION_REGISTERED, PARTICIPATION_PASSED, PARTICIPATION_REGISTERED, PARTICIPATION_CANCELLED);
		linkParticipationTransition(db, "admin_self_registration", PARTICIPATION_REGISTERED, PARTICIPATION_PASSED, PARTICIPATION_REGISTERED);
		linkParticipationTransition(db, "user", PARTICIPATION_REGISTERED, PARTICIPATION_REGISTERED);
		linkParticipationTransition(db, "user_self_registration", PARTICIPATION_REGISTERED, PARTICIPATION_CANCELLED, PARTICIPATION_REGISTERED);
	}

	private static void insertLecturer(FinderDatasetWriter db, long id, long courseId, long staffId, long competenceId) throws Exception {
		db.insert("lecturer", id, "course_fk", courseId, "staff_fk", staffId, "competence_fk", competenceId, "modified_user_fk", USER_A);
	}

	private static void linkMassMailStatusTransition(FinderDatasetWriter db, long statusTypeId, long transitionId) throws Exception {
		db.link("mass_mail_status_transition", "mass_mail_status_types_fk", statusTypeId, "transitions_fk", transitionId);
	}

	private static void linkParticipationTransition(FinderDatasetWriter db, String kind, long statusTypeId, long... transitionIds) throws Exception {
		for (long transitionId : transitionIds) {
			db.link("course_participation_" + kind + "_transition", "course_participation_status_types_fk", statusTypeId, kind + "_transitions_fk", transitionId);
		}
	}

	private static void insertCvPositions(FinderDatasetWriter db) throws Exception {
		// titles that sort otherwise than the ids:
		insertCvPosition(db, 8251, STAFF_1, CV_SECTION, STAFF_ORGANISATION, "c", true);
		insertCvPosition(db, 8252, STAFF_1, CV_SECTION, null, "b", false);
		insertCvPosition(db, 8253, STAFF_1, 6172, STAFF_ORGANISATION, "a", true);
		insertCvPosition(db, 8254, STAFF_2, CV_SECTION, STAFF_ORGANISATION, "d", true);
	}

	private static void insertCvPosition(FinderDatasetWriter db, long id, long staffId, long sectionId, Long institutionId, String title, boolean showCv) throws Exception {
		db.insert("cv_position", id, "staff_fk", staffId, "section_fk", sectionId, "institution_fk", institutionId, "title", title, "show_cv", showCv, "modified_user_fk", USER_A);
	}

	private static void insertCountriesAndBanks(FinderDatasetWriter db) throws Exception {
		db.insert("country", 8261, "country_name", "GREECE", "country_code", "GR");
		db.insert("country", 8262, "country_name", "GERMANY", "country_code", "DE");
		db.insert("country", 8263, "country_name", "AUSTRIA", "country_code", "AT");
		db.insert("country", 8264, "country_name", "", "country_code", "XX");
		insertBank(db, 8271, "Savings bank", "20111", "GIBAATWW");
		insertBank(db, 8272, "Savings bank", "20222", "SPKDAT21");
		insertBank(db, 8273, "Bank of Austria", "12000", "BKAUATWW");
		insertBank(db, 8274, "Farmers bank", "12000", null);
		insertBank(db, 8275, "", "", "");
		db.insert("bank_account", BANK_ACCOUNT_INACTIVE, "proband_fk", PROBAND_CARL, "modified_user_fk", USER_A);
		db.insert("bank_account", 8277, "na", true, "proband_fk", PROBAND_BERTA, "modified_user_fk", USER_A);
		db.insert("bank_account", 8278, "active", true, "na", true, "proband_fk", PROBAND_BERTA, "modified_user_fk", USER_A);
	}

	private static void insertBank(FinderDatasetWriter db, long id, String name, String bankCodeNumber, String bic) throws Exception {
		db.insert("bank_identification", id, "bank_name", name, "bank_code_number", bankCodeNumber, "bic", bic);
	}

	private static void insertHolidays(FinderDatasetWriter db) throws Exception {
		db.insert("holiday", 8281, "base", "STATIC_DATE", "holiday", true, "active", true);
		db.insert("holiday", 8282, "base", "EASTER_DATE", "holiday", true, "active", true);
		db.insert("holiday", 8283, "base", "EASTER_DATE", "holiday", true);
		db.insert("holiday", 8284, "base", "WEEKDAY", "weekday", "SUNDAY", "active", true);
	}

	/**
	 * User B has the first two profiles, see insertUsers.
	 */
	private static void insertPermissions(FinderDatasetWriter db) throws Exception {
		db.insert("user_permission_profile", 8291, "profile", "INVENTORY_VIEW_ALL_DEPARTMENTS", "user_fk", USER_B);
		db.insert("permission", 8292, "service_method", "TrialService.getTrial");
		db.insert("permission", 8293, "service_method", "TrialService.getTrial");
		db.insert("permission", 8294, "service_method", "InventoryService.getInventory");
		db.insert("permission", 8295, "service_method", "ToolsService.getVersion");
		insertProfilePermission(db, 8296, 8292, "TRIAL_MASTER_TEAM_MEMBER", true);
		insertProfilePermission(db, 8297, 8292, "COURSE_MASTER_LECTURER", true);
		insertProfilePermission(db, 8298, 8293, "TRIAL_MASTER_ALL_DEPARTMENTS", true);
		insertProfilePermission(db, 8299, 8293, "TRIAL_MASTER_TEAM_MEMBER", false);
		insertProfilePermission(db, 8300, 8294, "INVENTORY_VIEW_ALL_DEPARTMENTS", true);
	}

	private static void insertProfilePermission(FinderDatasetWriter db, long id, long permissionId, String profile, boolean active) throws Exception {
		db.insert("profile_permission", id, "permission_fk", permissionId, "profile", profile, "active", active);
	}

	private static void insertPasswordCredentials(FinderDatasetWriter db) throws Exception {
		String[] tables = { "auth_token", "password_unlock", "trusted_device" };
		long[] ids = { 8301, 8311, 9161 };
		for (int i = 0; i < tables.length; i++) {
			long id = ids[i];
			db.insert(tables[i], id, "password_fk", PASSWORD_LAST, "created", Timestamp.valueOf("2026-04-03 08:00:00"));
			db.insert(tables[i], id + 1, "password_fk", PASSWORD_LAST, "created", Timestamp.valueOf("2026-04-02 08:00:00"));
			// at the same time as the first one:
			db.insert(tables[i], id + 2, "password_fk", PASSWORD_LAST, "created", Timestamp.valueOf("2026-04-03 08:00:00"));
			db.insert(tables[i], id + 3, "password_fk", 163, "created", Timestamp.valueOf("2026-04-04 08:00:00"));
		}
	}

	private static void insertUserSettings(FinderDatasetWriter db) throws Exception {
		insertTableColumn(db, 8321, USER_A, "trial_list", "name");
		insertTableColumn(db, 8322, USER_A, "trial_list", "title");
		insertTableColumn(db, 8323, USER_A, "course_list", "name");
		insertTableColumn(db, 8324, USER_B, "trial_list", "name");
		db.insert("announcement", 8331, "visible", true, "timestamp", Timestamp.valueOf("2026-06-01 08:00:00"));
		db.insert("announcement", 8332, "visible", true, "timestamp", Timestamp.valueOf("2026-06-02 08:00:00"));
		db.insert("announcement", 8333, "visible", true, "timestamp", Timestamp.valueOf("2026-06-02 08:00:00"));
		db.insert("announcement", 8334, "timestamp", Timestamp.valueOf("2026-06-03 08:00:00"));
		// labels that sort otherwise than the ids:
		insertCriteria(db, 8341, "STAFF_DB", "c", "audit", true);
		insertCriteria(db, 8342, "STAFF_DB", "b", "Audit 2", false);
		insertCriteria(db, 8343, "STAFF_DB", "a", "audit", false);
		insertCriteria(db, 8344, "STAFF_DB", "d", "", true);
		insertCriteria(db, 8345, "USER_DB", "e", "logons", false);
		insertRevision(db, 8351, "de", 1, null);
		insertRevision(db, 8352, "de", 2, null);
		insertRevision(db, 8353, "", 1, null);
		insertRevision(db, 8354, "de", 1, DEPARTMENT_A);
		insertRevision(db, 8355, "de", 2, DEPARTMENT_A);
		insertRevision(db, 8356, "", 1, DEPARTMENT_A);
		insertRevision(db, 8357, "fr", 1, DEPARTMENT_B);
		db.insert("mime_type", 8361, "mime_type", "image/png", "module", "STAFF_IMAGE", "image", true, "file_name_extensions", "*.png");
	}

	private static void insertTableColumn(FinderDatasetWriter db, long id, long userId, String tableName, String columnName) throws Exception {
		db.insert("data_table_column", id, "user_fk", userId, "table_name", tableName, "column_name", columnName);
	}

	private static void insertCriteria(FinderDatasetWriter db, long id, String module, String label, String category, boolean loadByDefault) throws Exception {
		db.insert("criteria", id, "module", module, "label", label, "category", category, "load_by_default", loadByDefault, "modified_user_fk", USER_A);
	}

	/**
	 * A bundle whose texts do not show in the other tests.
	 */
	private static void insertRevision(FinderDatasetWriter db, long id, String locale, long version, Long departmentId) throws Exception {
		db.insert("bundle_text", id, "bundle", "CV_PDF_LABELS", "locale", locale, "text", "revision=" + id, "version", version, "department_fk", departmentId);
	}

	private static void insertEcrfCharts(FinderDatasetWriter db) throws Exception {
		insertEcrfChart(db, 8371, TRIAL_1, 2);
		insertEcrfChart(db, 8372, TRIAL_1, 1);
		insertEcrfChart(db, 8373, TRIAL_1, 1);
		insertEcrfChart(db, 8374, TRIAL_2, 3);
	}

	private static void insertEcrfChart(FinderDatasetWriter db, long id, long trialId, long position) throws Exception {
		db.insert("ecrf_chart", id, "trial_fk", trialId, "position", position, "type", "LINE", "modified_user_fk", USER_A);
	}

	private static void insertProbandTypes(FinderDatasetWriter db) throws Exception {
		db.insert("proband_category", 8401, "color", "WHITE", "person", true, "signup", true, "preset", true);
		db.insert("proband_list_status_type", 8411, "color", "WHITE", "initial", true, "signup", true, "person", true);
		db.insert("proband_list_status_type", 8412, "color", "WHITE", "initial", true);
		linkTransitions(db, "privacy_consent_status_transition", "privacy_consent_status_types_fk", CONSENT_AUTO_DELETE, CONSENT_CONFIRMED, CONSENT_AUTO_DELETE);
		linkTransitions(db, "proband_list_status_transition", "proband_list_status_types_fk", LIST_STATUS_COUNT, LIST_STATUS_NO_COUNT, LIST_STATUS_COUNT);
		db.insert("proband_status_type", PROBAND_STATUS_TYPE_ANIMAL, "proband_active", true, "animal", true);
		db.insert("proband_tag", PROBAND_TAG_PERSON, "person", true, "excel", true);
		db.insert("proband_tag", 8432, "person", true);
		db.insert("proband_tag", PROBAND_TAG_ANIMAL, "animal", true, "excel", true);
		db.insert("sponsoring_type", SPONSORING_TYPE_HIDDEN);
	}

	private static void linkTransitions(FinderDatasetWriter db, String table, String column, long statusTypeId, long... transitionIds) throws Exception {
		for (long transitionId : transitionIds) {
			db.link(table, column, statusTypeId, "transitions_fk", transitionId);
		}
	}

	private static void insertProbandDetails(FinderDatasetWriter db) throws Exception {
		insertProbandDetail(db, "proband_address", 8451, PROBAND_BERTA, ADDRESS_TYPE_HOME, "deliver", true, "wire_transfer", true);
		insertProbandDetail(db, "proband_address", 8452, PROBAND_BERTA, ADDRESS_TYPE_HOME, "deliver", true, "afnus", true);
		insertProbandDetail(db, "proband_address", 8453, PROBAND_CARL, ADDRESS_TYPE_HOME);
		insertProbandDetail(db, "proband_contact_detail_value", 8461, PROBAND_BERTA, CONTACT_DETAIL_TYPE_EMAIL, "notify", true);
		insertProbandDetail(db, "proband_contact_detail_value", 8462, PROBAND_BERTA, CONTACT_DETAIL_TYPE_EMAIL, "na", true);
		insertProbandDetail(db, "proband_contact_detail_value", 8463, PROBAND_BERTA, CONTACT_DETAIL_TYPE_PHONE, "notify", true);
		insertProbandDetail(db, "proband_contact_detail_value", 8464, PROBAND_CARL, CONTACT_DETAIL_TYPE_PHONE);
		db.insert("proband_tag_value", 8471, "tag_fk", PROBAND_TAG_PERSON, "proband_fk", PROBAND_BERTA, "modified_user_fk", USER_A);
		db.insert("proband_tag_value", 8472, "tag_fk", 8432, "proband_fk", PROBAND_BERTA, "modified_user_fk", USER_A);
		db.insert("proband_tag_value", 8473, "tag_fk", PROBAND_TAG_PERSON, "proband_fk", PROBAND_CARL, "modified_user_fk", USER_A);
	}

	private static void insertProbandDetail(FinderDatasetWriter db, String table, long id, long probandId, long typeId, Object... values) throws Exception {
		db.insert(table, id, append(values, "proband_fk", probandId, "type_fk", typeId, "modified_user_fk", USER_A));
	}

	private static void insertBrokenCodes(FinderDatasetWriter db) throws Exception {
		insertRandomizationCode(db, 8481, "R-009", "trial_fk", TRIAL_2, "broken", true, "break_user_fk", USER_A);
		insertRandomizationCode(db, 8482, "R-009", "randomization_list_fk", 4511, "broken", true, "break_user_fk", USER_A);
	}

	/**
	 * The last signature of a trial and of an eCRF is of another version than the one before, and user A signed once with the key of user B.
	 */
	private static void insertSignatures(FinderDatasetWriter db) throws Exception {
		insertSignature(db, 8491, "TRIAL_SIGNATURE", USER_A, 111, "trial_fk", TRIAL_1);
		insertSignature(db, 8492, "TRIAL_SIGNATURE_V5", USER_A, 112, "trial_fk", TRIAL_1);
		insertSignature(db, 8493, "ECRF_SIGNATURE", USER_A, 111, "ecrf_status_entry_fk", 2504);
		insertSignature(db, 8494, "ECRF_SIGNATURE_V4", USER_B, 112, "ecrf_status_entry_fk", 2504);
		insertSignature(db, 8495, "TRIAL_SIGNATURE_V5", USER_B, 112, "trial_fk", TRIAL_2);
		insertSignature(db, 8496, "ECRF_SIGNATURE_V4", USER_B, 112, "ecrf_status_entry_fk", 2502);
	}

	private static void insertSignature(FinderDatasetWriter db, long id, String module, long signeeId, long keyPairId, Object... values) throws Exception {
		db.insert("signature", id, append(values, "module", module, "algorithm", "SHA256_WITH_RSA", "signee_fk", signeeId, "key_pair_fk", keyPairId));
	}

	/**
	 * A locked trial and one with a public proband list. Signup by inquiries is set for trials 1 to 3, see there.
	 */
	private static void insertOtherTrials(FinderDatasetWriter db) throws Exception {
		db.insert("trial_status_type", TRIAL_STATUS_LOCKDOWN, "color", "WHITE", "lockdown", true, "relevant_for_courses", true);
		db.insert("trial_status_type", 9002, "color", "WHITE", "initial", true);
		linkTransitions(db, "trial_status_transition", "trial_status_types_fk", TRIAL_STATUS_INITIAL, TRIAL_STATUS_LOCKDOWN, TRIAL_STATUS_INITIAL, TRIAL_STATUS_IGNORED);
		insertTrial(db, TRIAL_LOCKED, "TRIAL-FOUR", DEPARTMENT_A, TRIAL_STATUS_LOCKDOWN, "signup_proband_list", true, "proband_alias_format", "");
		insertTrial(db, TRIAL_SIGNUP, "TRIAL-FIVE", DEPARTMENT_B, TRIAL_STATUS_INITIAL, "signup_proband_list", true, "proband_alias_format", "{0}");
		db.insert("team_member_role", TEAM_MEMBER_ROLE_HIDDEN);
		db.insert("team_member", 9022, "staff_fk", STAFF_3, "trial_fk", TRIAL_LOCKED, "role_fk", TEAM_MEMBER_ROLE_HIDDEN, "sign", true, "modified_user_fk", USER_A);
		// with a value of two attributes, the other lists have one:
		insertRandomizationList(db, 9023, TRIAL_1, SEX_FEMALE, SITE_NORTH);
	}

	private static void insertStaffDetails(FinderDatasetWriter db) throws Exception {
		db.link("send_department_staff_category", "send_department_notification_types_fk", NOTIFICATION_TYPE_ACCOUNT, "send_department_staff_categories_fk", STAFF_CATEGORY_EXTERNAL);
		db.link("send_department_staff_category", "send_department_notification_types_fk", NOTIFICATION_TYPE_REMINDER, "send_department_staff_categories_fk", STAFF_CATEGORY);
		insertFlora(db, 9031, null);
		insertFlora(db, STAFF_FLORA_1980, "1980-03-04");
		insertFlora(db, 9033, "1990-03-04");
		db.insert("organisation_contact_particulars", 9038, "organisation_name", "Vienna", "organisation_name_normalized", CommonUtil.normalizeOrganisationName("Vienna"));
		db.insert("staff", 9034, "organisation_particulars_fk", 9038, "parent_fk", STAFF_ORGANISATION, "department_fk", getStaffDepartmentId(9034), "category_fk", STAFF_CATEGORY_EXTERNAL,
				"modified_user_fk", USER_A);
		insertStaffDetail(db, "staff_address", 9041, STAFF_1, ADDRESS_TYPE_HOME, "cv", true, "deliver", true);
		insertStaffDetail(db, "staff_address", 9042, STAFF_1, 8202, "deliver", true, "afnus", true);
		insertStaffDetail(db, "staff_address", 9043, STAFF_2, ADDRESS_TYPE_HOME);
		insertStaffDetail(db, "staff_contact_detail_value", 9051, STAFF_1, CONTACT_DETAIL_TYPE_EMAIL, "notify", true);
		insertStaffDetail(db, "staff_contact_detail_value", 9052, STAFF_1, CONTACT_DETAIL_TYPE_EMAIL, "na", true);
		insertStaffDetail(db, "staff_contact_detail_value", 9053, STAFF_1, CONTACT_DETAIL_TYPE_PHONE, "notify", true);
		insertStaffDetail(db, "staff_contact_detail_value", 9054, STAFF_2, CONTACT_DETAIL_TYPE_PHONE);
		db.insert("staff_tag", 9061, "person", true, "excel", true, "training_record", true);
		db.insert("staff_tag", 9062, "person", true, "organisation", true);
		db.insert("staff_tag", STAFF_TAG_HIDDEN, "excel", true);
		// in another order than their tags:
		db.insert("staff_tag_value", 9071, "tag_fk", STAFF_TAG_HIDDEN, "staff_fk", STAFF_1, "value", "b", "modified_user_fk", USER_A);
		db.insert("staff_tag_value", 9072, "tag_fk", 9062, "staff_fk", STAFF_1, "value", "c", "modified_user_fk", USER_A);
		db.insert("staff_tag_value", 9073, "tag_fk", 9061, "staff_fk", STAFF_1, "value", "a", "modified_user_fk", USER_A);
		db.insert("staff_tag_value", 9074, "tag_fk", 9061, "staff_fk", STAFF_2, "value", "d", "modified_user_fk", USER_A);
	}

	private static void insertFlora(FinderDatasetWriter db, long id, String dateOfBirth) throws Exception {
		db.insert("person_contact_particulars", id + 4, "first_name", "Flora", "first_name_normalized", CommonUtil.normalizeFirstName("Flora"), "last_name", "Winter",
				"last_name_normalized", CommonUtil.normalizeLastName("Winter"), "gender", "NOT_KNOWN", "date_of_birth", dateOfBirth != null ? Date.valueOf(dateOfBirth) : null);
		db.insert("staff", id, "person", true, "person_particulars_fk", id + 4, "department_fk", getStaffDepartmentId(id), "category_fk", STAFF_CATEGORY_EXTERNAL, "modified_user_fk", USER_A);
	}

	private static void insertStaffDetail(FinderDatasetWriter db, String table, long id, long staffId, long typeId, Object... values) throws Exception {
		db.insert(table, id, append(values, "staff_fk", staffId, "type_fk", typeId, "modified_user_fk", USER_A));
	}

	private static void insertTrialTags(FinderDatasetWriter db) throws Exception {
		db.insert("trial_tag", 9141, "visible", true, "excel", true);
		db.insert("trial_tag", 9142, "visible", true, "payoffs", true, "notify_missing", true);
		db.insert("trial_tag", TRIAL_TAG_HIDDEN, "excel", true, "payoffs", true, "notify_missing", true);
		// in another order than their tags:
		insertTrialTagValue(db, 9151, TRIAL_1, TRIAL_TAG_HIDDEN, "b");
		insertTrialTagValue(db, 9152, TRIAL_1, 9142, "c");
		insertTrialTagValue(db, 9153, TRIAL_1, 9141, "a");
		insertTrialTagValue(db, 9154, TRIAL_2, 9141, "d");
	}

	private static void insertTrialTagValue(FinderDatasetWriter db, long id, long trialId, long tagId, String value) throws Exception {
		db.insert("trial_tag_value", id, "trial_fk", trialId, "tag_fk", tagId, "value", value, "modified_user_fk", USER_A);
	}

	private static void insertStreets(FinderDatasetWriter db) throws Exception {
		insertStreet(db, 9101, "AUSTRIA", "Vienna", "1010", "Vienna", "Main street");
		insertStreet(db, 9102, "AUSTRIA", "Styria", "8020", "Graz", "Station road");
		insertStreet(db, 9103, "AUSTRIA", "Styria", "8010", "Graz", "Park lane");
		insertStreet(db, 9104, "AUSTRIA", null, "8010", "Graz", "Main street");
		insertStreet(db, 9105, "GERMANY", "Bavaria", "80331", "Munich", "Main street");
		insertStreet(db, 9106, "GERMANY", "", "", "Munich", "Lake road");
		insertStreet(db, 9107, "GERMANY", "Bavaria", "80335", "Munich", "");
		insertZip(db, 9111, "AUSTRIA", null, "1010", "Vienna");
		insertZip(db, 9112, "AUSTRIA", "Styria", "8020", "Graz");
		insertZip(db, 9113, "AUSTRIA", "Styria", "8010", "Graz");
		insertZip(db, 9114, "GERMANY", "Bavaria", "80335", "Munich");
		insertZip(db, 9115, "GERMANY", "", "80331", "Munich");
		insertZip(db, 9116, "GREECE", "Attica", "", "Athens");
		db.insert("title", 9121, "title", "Mag.");
		db.insert("title", 9122, "title", "Dr.");
		db.insert("title", 9123, "title", "Dipl.-Ing.");
		db.insert("title", 9124, "title", "");
	}

	private static void insertStreet(FinderDatasetWriter db, long id, String countryName, String province, String zipCode, String cityName, String streetName) throws Exception {
		db.insert("street", id, "country_name", countryName, "province", province, "zip_code", zipCode, "city_name", cityName, "street_name", streetName);
	}

	private static void insertZip(FinderDatasetWriter db, long id, String countryName, String province, String zipCode, String cityName) throws Exception {
		db.insert("zip", id, "country_name", countryName, "province", province, "zip_code", zipCode, "city_name", cityName);
	}

	/**
	 * Types that cannot be selected any more, and a visible one of the timeline events, whose other types are hidden.
	 */
	private static void insertHiddenTypes(FinderDatasetWriter db) throws Exception {
		db.insert("training_record_section", TRAINING_RECORD_SECTION_HIDDEN, "position", 0);
		db.insert("survey_status_type", SURVEY_STATUS_TYPE_HIDDEN);
		db.insert("trial_type", TRIAL_TYPE_HIDDEN);
		db.insert("visit_type", VISIT_TYPE_HIDDEN, "color", "WHITE");
		db.insert("timeline_event_type", 9135, "importance_preset", "NORMAL", "title_preset_type", "NONE", "color", "WHITE", "visible", true);
		db.insert("staff_category", STAFF_CATEGORY_ORGANISATION, "color", "WHITE", "organisation", true);
	}

	/**
	 * Two users who are person 1, with the settings of user A.
	 */
	private static void insertUsersOfStaff(FinderDatasetWriter db) throws Exception {
		insertUser(db, 9171, 9173, "user_c", DEPARTMENT_A, "identity_fk", STAFF_1, "parent_fk", USER_A);
		insertUser(db, 9172, 9174, "user_d", DEPARTMENT_B, "identity_fk", STAFF_1, "parent_fk", USER_A);
	}

	private FinderDataset() {
	}
}
