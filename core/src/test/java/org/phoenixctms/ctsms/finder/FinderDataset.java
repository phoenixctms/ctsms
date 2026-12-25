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
		Object[] row = new Object[] { "name", name, "title", name + " title", "department_fk", departmentId, "status_fk", 301, "type_fk", 302, "sponsoring_fk", 303, "survey_status_fk",
				304, "modified_user_fk", USER_A };
		Object[] all = java.util.Arrays.copyOf(row, row.length + values.length);
		System.arraycopy(values, 0, all, row.length, values.length);
		db.insert("trial", id, all);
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
		insertText(db, 912, "INPUT_FIELD_NAMES", "field\\ localized=Blood pressure\n");
		insertText(db, 913, "INPUT_FIELD_TITLES", "title\\ localized=Pressure\ntitle\\ 891=Pressure of the field\n");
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
