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
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;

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
	static final long PROPERTY_PROBAND_ID = 701;
	static final long PROPERTY_PROBAND_PERSON = 702;
	static final long PROPERTY_PROBAND_DEPARTMENT = 703;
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
	static final long LIST_ENTRY_BLINDED_1 = 1304;
	static final long LIST_ENTRY_REX = 1306;
	static final long LIST_ENTRY_ANNA_TRIAL_2 = 1307;
	static final long LIST_ENTRY_BLINDED_B = 1308;

	static long getTieId(CriterionTie tie) {
		return TIES + tie.ordinal();
	}

	static long getRestrictionId(CriterionRestriction restriction) {
		return RESTRICTIONS + restriction.ordinal();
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
		insertStaff(db, STAFF_1, 151, "Doris", "Huber", DEPARTMENT_A);
		insertStaff(db, STAFF_2, 152, "Emil", "Maier", DEPARTMENT_B);
	}

	private static void insertUser(FinderDatasetWriter db, long id, long keyPairId, String name, long departmentId) throws Exception {
		db.insert("key_pair", keyPairId, "algorithm", "RSA_3072", "owner_fk", id);
		db.insert("users", id, "name", name, "locale", "en", "time_zone", "UTC", "auth_method", "LOCAL", "department_fk", departmentId, "key_pair_fk", keyPairId);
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
		db.insert("proband_category", PROBAND_CATEGORY_ANIMAL, "color", "WHITE", "animal", true);
		db.insert("privacy_consent_status_type", CONSENT_AUTO_DELETE, "color", "RED", "initial", true, "auto_delete", true);
		db.insert("privacy_consent_status_type", CONSENT_CONFIRMED, "color", "LIME", "confirm", true);
		db.insert("proband_list_status_type", LIST_STATUS_COUNT, "color", "LIME", "initial", true, "count", true, "person", true);
		db.insert("proband_list_status_type", LIST_STATUS_NO_COUNT, "color", "RED", "person", true);
	}

	private static void insertTrials(FinderDatasetWriter db) throws Exception {
		db.insert("trial_status_type", 301, "color", "LIME", "initial", true);
		db.insert("trial_type", 302, "visible", true, "person", true);
		db.insert("sponsoring_type", 303, "visible", true);
		db.insert("survey_status_type", 304, "visible", true);
		insertTrial(db, TRIAL_1, "TRIAL-ONE", DEPARTMENT_A, "blocking_period", "MONTH", "randomization", "GROUP_COIN");
		insertTrial(db, TRIAL_2, "TRIAL-TWO", DEPARTMENT_B);
		insertGroup(db, GROUP_1A, TRIAL_1, "A", "Arm A", true);
		insertGroup(db, 402, TRIAL_1, "B", "Arm B", true);
		insertGroup(db, 403, TRIAL_1, "C", "Control 100%", false);
		insertGroup(db, 404, TRIAL_2, "D", "Arm A", false);
	}

	private static void insertTrial(FinderDatasetWriter db, long id, String name, long departmentId, Object... values) throws Exception {
		db.insert("trial", id, append(values, "name", name, "title", name + " title", "department_fk", departmentId, "status_fk", 301, "type_fk", 302, "sponsoring_fk", 303,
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
		insertBlinded(db, PROBAND_BLINDED_2, DEPARTMENT_A, "P-002");
		insertBlinded(db, PROBAND_BLINDED_B, DEPARTMENT_B, "P-010");
		insertAnimal(db, PROBAND_REX, DEPARTMENT_A, "Rex", "T-001");
		insertAnimal(db, PROBAND_MIA_B, DEPARTMENT_B, "Mia", "T-002");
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

	private static void insertBlinded(FinderDatasetWriter db, long id, long departmentId, String alias) throws Exception {
		long particularsId = id + 100;
		db.insert("proband_contact_particulars", particularsId, "gender", "MALE", "alias", alias, "alias_normalized", CommonUtil.normalizeAlias(alias));
		db.insert("proband", id, "person", true, "blinded", true, "person_particulars_fk", particularsId, "department_fk", departmentId, "category_fk", PROBAND_CATEGORY_DELETE,
				"privacy_consent_status_fk", CONSENT_AUTO_DELETE, "rating", 2000 - id, "modified_timestamp", getTimestamp(id), "modified_user_fk", USER_B);
	}

	private static void insertAnimal(FinderDatasetWriter db, long id, long departmentId, String name, String alias) throws Exception {
		long particularsId = id + 100;
		db.insert("animal_contact_particulars", particularsId, "animal_name", name, "alias", alias);
		db.insert("proband", id, "animal_particulars_fk", particularsId, "department_fk", departmentId, "category_fk", PROBAND_CATEGORY_ANIMAL, "privacy_consent_status_fk",
				CONSENT_CONFIRMED, "rating", 2000 - id, "modified_timestamp", getTimestamp(id), "modified_user_fk", USER_B);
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
		insertListEntry(db, 1309, TRIAL_2, PROBAND_MIA_B, 404l, LIST_STATUS_COUNT);
	}

	private static void insertListEntry(FinderDatasetWriter db, long id, long trialId, long probandId, Long groupId, Long statusTypeId) throws Exception {
		long statusId = id + 100;
		if (statusTypeId != null) {
			db.insert("proband_list_status_entry", statusId, "status_fk", statusTypeId, "list_entry_fk", id, "modified_user_fk", USER_A);
		}
		db.insert("proband_list_entry", id, "position", id, "trial_fk", trialId, "proband_fk", probandId, "group_fk", groupId, "last_status_fk", statusTypeId != null ? statusId : null,
				"modified_user_fk", USER_A);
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

	private static void insertMoneyTransfer(FinderDatasetWriter db, long id, long probandId, long trialId, String method, String costType, boolean paid) throws Exception {
		db.insert("money_transfer", id, "proband_fk", probandId, "trial_fk", trialId, "method", method, "cost_type", costType, "paid", paid, "amount", id / 10.0, "modified_user_fk",
				USER_A);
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
		insertCriterionProperty(db, PROPERTY_PROBAND_ID, "proband.id", "LONG");
		insertCriterionProperty(db, PROPERTY_PROBAND_PERSON, "proband.person", "BOOLEAN");
		insertCriterionProperty(db, PROPERTY_PROBAND_DEPARTMENT, "proband.department.id", "LONG");
	}

	private static void insertCriterionProperty(FinderDatasetWriter db, long id, String property, String valueType) throws Exception {
		db.insert("criterion_property", id, "module", "PROBAND_DB", "property", property, "value_type", valueType, "name_l10n_key", property);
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
		db.insert("team_member", 861, "staff_fk", STAFF_2, "trial_fk", TRIAL_1, "role_fk", 803, "access", true, "modified_user_fk", USER_A);
		db.insert("lecturer_competence", 804, "visible", true);
		db.insert("lecturer", 862, "staff_fk", STAFF_2, "course_fk", 833, "competence_fk", 804, "modified_user_fk", USER_A);
	}

	private static void insertJournal(FinderDatasetWriter db) throws Exception {
		db.insert("journal_category", 807, "module", "TRIAL_JOURNAL", "color", "WHITE", "visible", true);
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
		db.insert("visit_type", 2001, "visible", true, "color", "WHITE");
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
		db.insert("visit", id, "trial_fk", trialId, "token", token, "type_fk", 2001, "modified_user_fk", USER_A);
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
		db.insert("timeline_event_type", 808, "importance_preset", "NORMAL", "color", "WHITE");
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
		insertText(db, 912, "INPUT_FIELD_NAMES", "field\\ localized=Blood pressure\nfield\\ lab=Laboratory\n");
		insertText(db, 913, "INPUT_FIELD_TITLES", "title\\ localized=Pressure\ntitle\\ 891=Pressure of the field\ntitle\\ lab=Laboratory value\n");
		insertText(db, 914, "ECRF_FIELD_SECTIONS", "section\\ 1=Vital signs\nsection\\ 2=Anamnesis\n");
		insertText(db, 915, "INQUIRY_CATEGORIES", "category\\ 1=Vital signs\ncategory\\ 2=Anamnesis\n");
	}

	private static void insertText(FinderDatasetWriter db, long id, String bundle, String text) throws Exception {
		db.insert("bundle_text", id, "bundle", bundle, "locale", "", "text", text);
	}

	private static void insertCourse(FinderDatasetWriter db, long id, Date start, Date stop) throws Exception {
		db.insert("course", id, "name", "course " + id, "start", start, "stop", stop, "department_fk", DEPARTMENT_A, "category_fk", 802, "modified_user_fk", USER_A);
	}

	private static void insertDiagnosis(FinderDatasetWriter db, long id, Timestamp start, Timestamp stop) throws Exception {
		db.insert("diagnosis", id, "start", start, "stop", stop, "proband_fk", PROBAND_ANNA, "code_fk", 805, "modified_user_fk", USER_A);
	}

	private FinderDataset() {
	}
}
