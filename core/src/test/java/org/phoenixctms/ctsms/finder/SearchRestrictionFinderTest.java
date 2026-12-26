// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.*;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;

import java.util.List;

import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.testng.annotations.Test;

/**
 * Searches with a single term: every restriction with every value type it is made for.
 */
public class SearchRestrictionFinderTest extends SearchTestBase {

	private static final List<CriterionRestriction> COMPARISONS = List.of(EQ, NE, GT, GE, LT, LE);

	private void searchEach(DBModule module, String key, Object value, List<CriterionRestriction> restrictions) throws Exception {
		for (CriterionRestriction restriction : restrictions) {
			search(restriction.name(), module, where(key, restriction, value));
		}
	}

	private static List<CriterionRestriction> getRestrictions(String regex) {
		return java.util.Arrays.stream(CriterionRestriction.values()).filter(restriction -> restriction.name().matches(regex)).toList();
	}

	@Test
	public void text() throws Exception {
		searchEach(DBModule.TRIAL_DB, "trial.name", "TRIAL-ONE", COMPARISONS);
		searchEach(DBModule.STAFF_DB, "staff.personParticulars.lastName", null, List.of(IS_NULL, IS_NOT_NULL));
		search("no value", DBModule.TRIAL_DB, where("trial.name", EQ));
	}

	@Test
	public void like() throws Exception {
		List<CriterionRestriction> restrictions = List.of(LIKE, ILIKE, NOT_LIKE, NOT_ILIKE);
		searchEach(DBModule.TRIAL_DB, "trial.name", "%T%o", restrictions);
		for (CriterionRestriction restriction : restrictions) {
			search(restriction + ", joined", DBModule.STAFF_DB, where("staff.personParticulars.lastName", restriction, "h_ber"));
		}
	}

	@Test
	public void length() throws Exception {
		searchEach(DBModule.TRIAL_DB, "trial.name", "9", getRestrictions("LENGTH_.*"));
		search("without a text", DBModule.STAFF_DB, where("staff.personParticulars.cvAcademicTitle", LENGTH_EQ, " 0 "));
		searchFails("no number", DBModule.TRIAL_DB, where("trial.name", LENGTH_EQ, "x"));
		searchFails("no value", DBModule.TRIAL_DB, where("trial.name", LENGTH_EQ));
		searchFails("negative", DBModule.TRIAL_DB, where("trial.name", LENGTH_EQ, "-1"));
		searchFails("of a number", DBModule.PROBAND_DB, where("proband.rating", LENGTH_EQ, 1l));
	}

	@Test
	public void flag() throws Exception {
		searchEach(DBModule.PROBAND_DB, "proband.person", true, List.of(EQ, NE));
		search("EQ false", DBModule.PROBAND_DB, where("proband.person", EQ, false));
	}

	@Test
	public void number() throws Exception {
		searchEach(DBModule.PROBAND_DB, "proband.rating", 2000 - PROBAND_ANNA - 3, COMPARISONS);
		searchEach(DBModule.PROBAND_DB, "proband.rating", null, List.of(IS_NULL, IS_NOT_NULL));
	}

	@Test
	public void decimal() throws Exception {
		searchEach(DBModule.INPUT_FIELD_DB, "inputField.floatPreset", 1.5, COMPARISONS);
		searchEach(DBModule.INPUT_FIELD_DB, "inputField.floatPreset", null, List.of(IS_NULL, IS_NOT_NULL));
	}

	@Test
	public void date() throws Exception {
		searchEach(DBModule.PROBAND_DB, "proband.autoDeleteDeadline", "2026-06-10", COMPARISONS);
		searchEach(DBModule.PROBAND_DB, "proband.autoDeleteDeadline", null, List.of(IS_NULL, IS_NOT_NULL));
	}

	@Test
	public void time() throws Exception {
		searchEach(DBModule.INPUT_FIELD_DB, "inputField.minTime", "10:30:00", COMPARISONS);
		searchEach(DBModule.INPUT_FIELD_DB, "inputField.minTime", null, List.of(IS_NULL, IS_NOT_NULL));
		searchEach(DBModule.PROBAND_DB, "proband.inquiryValues.value.timeValueByHourMinute", 10l, getRestrictions("(HOUR|MINUTE)_.*"));
	}

	@Test
	public void timestamp() throws Exception {
		// the one of Anna-Maria:
		searchEach(DBModule.PROBAND_DB, "proband.modifiedTimestamp", "2026-01-03 08:00:00", COMPARISONS);
		searchEach(DBModule.TRIAL_DB, "trial.dutySelfAllocationLockedUntil", null, List.of(IS_NULL, IS_NOT_NULL));
	}

	@Test
	public void id() throws Exception {
		searchEach(DBModule.PROBAND_DB, "proband.department.id", DEPARTMENT_B, List.of(EQ, NE));
		searchEach(DBModule.PROBAND_DB, "test.department", DEPARTMENT_B, List.of(ID_EQ, ID_NE));
		search("without the other record", DBModule.INVENTORY_DB, where("inventory.parent.id", IS_NULL));
		search("with the other record", DBModule.INVENTORY_DB, where("inventory.parent.id", IS_NOT_NULL));
		search("without the record of the other record", DBModule.USER_DB, where("user.identity.category.id", NE, 0l));
	}

	@Test
	public void collection() throws Exception {
		searchEach(DBModule.PROBAND_DB, "proband.diagnoses", 1l, getRestrictions("IS_(NOT_)?EMPTY|SIZE_.*"));
		search("IS_EMPTY of a joined record", DBModule.PROBAND_DB, where("proband.trialParticipations.tagValues", IS_EMPTY));
		search("SIZE_GE of a joined record", DBModule.PROBAND_DB, where("proband.trialParticipations.tagValues", SIZE_GE, 4l));
	}

	// the changes of the probands are in 2020 or in 2099
	@Test
	public void now() throws Exception {
		searchEach(DBModule.PROBAND_DB, "proband.journalEntries.modifiedTimestampByPeriod", null, getRestrictions("IS_.._NOW"));
		setPeriod(VariablePeriod.MONTH);
		searchEach(DBModule.PROBAND_DB, "proband.journalEntries.modifiedTimestampByPeriod", "MONTH", getRestrictions("IS_.._NOW_(PLUS|MINUS)_PERIOD"));
		setPeriod(VariablePeriod.TWO_YEARS);
		search("two years ago", DBModule.PROBAND_DB, where("proband.journalEntries.modifiedTimestampByPeriod", IS_LT_NOW_MINUS_PERIOD, "TWO_YEARS"));
		setPeriod(null);
		for (CriterionRestriction restriction : List.of(IS_LT_NOW_PLUS_PERIOD, IS_LT_NOW_MINUS_PERIOD, IS_LT_TODAY_PLUS_PERIOD, IS_LT_TODAY_MINUS_PERIOD)) {
			searchFails(restriction + ", explicit period", DBModule.PROBAND_DB, where("proband.journalEntries.modifiedTimestampByPeriod", restriction, "EXPLICIT"));
		}
		callFails("no period", NullPointerException.class,
				() -> find(DBModule.PROBAND_DB, criteria(where("proband.journalEntries.modifiedTimestampByPeriod", IS_LT_NOW_PLUS_PERIOD)), null));
	}

	@Test
	public void today() throws Exception {
		searchEach(DBModule.PROBAND_DB, "proband.journalEntries.modifiedTimestampByPeriod", null, getRestrictions("IS_.._TODAY"));
		setPeriod(VariablePeriod.MONTH);
		searchEach(DBModule.PROBAND_DB, "proband.journalEntries.modifiedTimestampByPeriod", "MONTH", getRestrictions("IS_.._TODAY_(PLUS|MINUS)_PERIOD"));
		// a date without a time:
		setPeriod(VariablePeriod.TEN_YEARS);
		search("date", DBModule.PROBAND_DB, where("proband.autoDeleteDeadlineByPeriod", IS_LT_TODAY_PLUS_PERIOD, "TEN_YEARS"));
	}

	@Test
	public void contextUser() throws Exception {
		setUser(USER_A, STAFF_1);
		searchEach(DBModule.PROBAND_DB, "proband.modifiedUser.id", null, getRestrictions("IS_(EQ|NE)_CONTEXT_USER_ID"));
		searchEach(DBModule.PROBAND_DB, "test.modifiedUser", null, getRestrictions("IS_ID_(EQ|NE)_CONTEXT_USER_ID"));
		searchEach(DBModule.PROBAND_DB, "proband.department.id", null, getRestrictions("IS_(EQ|NE)_CONTEXT_USER_DEPARTMENT_ID"));
		searchEach(DBModule.PROBAND_DB, "test.department", null, getRestrictions("IS_ID_(EQ|NE)_CONTEXT_USER_DEPARTMENT_ID"));
	}

	// the user, the identity and the time are looked up once for a search
	@Test
	public void contextTwice() throws Exception {
		setUser(USER_A, STAFF_1);
		for (CriterionRestriction restriction : List.of(IS_EQ_CONTEXT_USER_ID, IS_EQ_CONTEXT_USER_DEPARTMENT_ID, IS_EQ_CONTEXT_IDENTITY_ID, IS_EQ_CONTEXT_IDENTITY_DEPARTMENT_ID)) {
			search(restriction.name(), DBModule.PROBAND_DB, where("proband.id", restriction), or(where("proband.department.id", restriction)));
		}
		search("IS_GT_NOW", DBModule.PROBAND_DB, where("proband.journalEntries.modifiedTimestampByPeriod", IS_GT_NOW),
				and(where("proband.journalEntries.modifiedTimestampByPeriod", IS_GT_NOW)));
	}

	@Test
	public void contextIdentity() throws Exception {
		setUser(USER_A, STAFF_1);
		searchEach(DBModule.PROBAND_DB, "proband.physician.id", null, getRestrictions("IS_(EQ|NE)_CONTEXT_IDENTITY_ID"));
		searchEach(DBModule.PROBAND_DB, "test.physician", null, getRestrictions("IS_ID_(EQ|NE)_CONTEXT_IDENTITY_ID"));
		searchEach(DBModule.PROBAND_DB, "test.physician.department.id", null, getRestrictions("IS_(EQ|NE)_CONTEXT_IDENTITY_DEPARTMENT_ID"));
		searchEach(DBModule.PROBAND_DB, "test.physician.department", null, getRestrictions("IS_ID_(EQ|NE)_CONTEXT_IDENTITY_DEPARTMENT_ID"));
		search("twice", DBModule.PROBAND_DB, where("proband.physician.id", IS_EQ_CONTEXT_IDENTITY_ID), or(where("proband.physician.id", IS_EQ_CONTEXT_IDENTITY_ID)));
		setUser(USER_A, null);
		searchFails("user without identity", DBModule.PROBAND_DB, where("proband.physician.id", IS_EQ_CONTEXT_IDENTITY_ID));
		searchFails("user without identity, department", DBModule.PROBAND_DB, where("test.physician.department.id", IS_EQ_CONTEXT_IDENTITY_DEPARTMENT_ID));
	}

	@Test
	public void hash() throws Exception {
		searchEach(DBModule.PROBAND_DB, "proband.personParticulars.firstNameHash", "Anna", List.of(EQ, NE, LIKE, NOT_LIKE, IS_NULL, IS_NOT_NULL));
		// a hash is of the text as it is, or in lower case with a setting:
		searchFails("ILIKE", DBModule.PROBAND_DB, where("proband.personParticulars.firstNameHash", ILIKE, "Anna"));
		searchFails("NOT_ILIKE", DBModule.PROBAND_DB, where("proband.personParticulars.firstNameHash", NOT_ILIKE, "Anna"));
		for (CriterionRestriction restriction : List.of(EQ, LIKE, NOT_LIKE)) {
			search(restriction + ", empty", DBModule.PROBAND_DB, where("proband.personParticulars.firstNameHash", restriction, ""));
		}
		for (CriterionRestriction restriction : List.of(LIKE, NOT_LIKE)) {
			search(restriction + ", part", DBModule.PROBAND_DB, where("proband.personParticulars.firstNameHash", restriction, "Maria"));
		}
		search("normalized first name", DBModule.PROBAND_DB, where("proband.personParticulars.firstNameNormalizedHash", EQ, " Anna-Maria"));
		search("normalized last name", DBModule.PROBAND_DB, where("proband.personParticulars.lastNameNormalizedHash", EQ, "Oezt\u00fcrk"));
		for (CriterionRestriction restriction : List.of(EQ, NE, LIKE, NOT_LIKE)) {
			search("date " + restriction, DBModule.PROBAND_DB, where("proband.personParticulars.dateOfBirthHash", restriction, "1980-01-02"));
		}
	}

	@Test
	public void hashOtherTypes() throws Exception {
		search("flag", DBModule.PROBAND_DB, where("test.hash.BOOLEAN", EQ, true));
		search("number", DBModule.PROBAND_DB, where("test.hash.LONG", EQ, 1l));
		search("decimal", DBModule.PROBAND_DB, where("test.hash.FLOAT", EQ, 1.5));
		search("time", DBModule.PROBAND_DB, where("test.hash.TIME", EQ, "10:30:00"));
		search("timestamp", DBModule.PROBAND_DB, where("test.hash.TIMESTAMP", EQ, "2026-06-10 10:30:00"));
	}

	// the search text as it is stored
	@Test
	public void normalizedText() throws Exception {
		search("first name", DBModule.STAFF_DB, where("staff.personParticulars.firstNameNormalized", EQ, " DORIS "));
		search("last name", DBModule.STAFF_DB, where("staff.personParticulars.lastNameNormalized", EQ, "HUBER"));
		search("organisation", DBModule.STAFF_DB, where("staff.organisationParticulars.organisationNameNormalized", EQ, "VIENNA"));
		search("alias", DBModule.PROBAND_DB, where("proband.personParticulars.aliasNormalized", EQ, "p-001"));
	}

	@Test
	public void regex() throws Exception {
		searchEach(DBModule.TRIAL_DB, "test.regex", "T", List.of(REGEX, IREGEX, NOT_REGEX, NOT_IREGEX));
		search("lower case, REGEX", DBModule.TRIAL_DB, where("test.regex", REGEX, "one"));
		search("lower case, IREGEX", DBModule.TRIAL_DB, where("test.regex", IREGEX, "one"));
		search("special characters", DBModule.TRIAL_DB, where("test.regex", REGEX, "(ONE|TWO)"));
		searchFails("property without regular expression", DBModule.TRIAL_DB, where("trial.name", REGEX, "T"));
	}

	@Test
	public void departmentReferences() throws Exception {
		search("signup settings", DBModule.DEPARTMENT_DB, where("department.signupSettingsReference", MATCHING_SIGNUP_SETTINGS));
		search("signup settings by name", DBModule.DEPARTMENT_DB, where("department.signupSettingsReference", MATCHING_SIGNUP_SETTINGS, " signup "));
		search("texts", DBModule.DEPARTMENT_DB, where("department.l10nTextReference", MATCHING_LOCALIZED_TEXTS));
		search("texts of a language", DBModule.DEPARTMENT_DB, where("department.l10nTextReference", MATCHING_LOCALIZED_TEXTS, "de"));
		search("alias formats", DBModule.DEPARTMENT_DB, where("department.trialAliasFormatReference", MATCHING_TRIAL_ALIAS_FORMATS));
		search("alias formats by trial", DBModule.DEPARTMENT_DB, where("department.trialAliasFormatReference", MATCHING_TRIAL_ALIAS_FORMATS, "TRIAL-THREE"));
	}

	@Test
	public void departmentJobCount() throws Exception {
		searchEach(DBModule.DEPARTMENT_DB, "department.jobCount", 0l, COMPARISONS);
	}

	@Test
	public void all() throws Exception {
		search("TRUE", DBModule.DEPARTMENT_DB, where("department.id", TRUE));
	}

	// a code can be in more than one block, the last one is meant
	@Test
	public void lastBlockOrCategory() throws Exception {
		for (String key : List.of("proband.diagnoses.code.systematics.blocks.preferredRubricLabel", "proband.diagnoses.code.systematics.categories.preferredRubricLabel",
				"proband.procedures.code.systematics.blocks.preferredRubricLabel", "proband.procedures.code.systematics.categories.preferredRubricLabel")) {
			search(key, DBModule.PROBAND_DB, where(key, LIKE, "%"));
		}
	}

	@Test
	public void incomplete() throws Exception {
		callFails("no restriction", RuntimeException.class, () -> find(DBModule.TRIAL_DB, criteria(where("trial.name", null, "x")), null));
		callFails("value without a type", RuntimeException.class, () -> find(DBModule.TRIAL_DB, criteria(where("test.none", EQ, "x")), null));
		searchFails("invalid path", DBModule.TRIAL_DB, where("test.invalidPath", EQ, "x"));
		callFails("no value", NullPointerException.class, () -> find(DBModule.TRIAL_DB, criteria(where("trial.id", EQ)), null));
	}
}
