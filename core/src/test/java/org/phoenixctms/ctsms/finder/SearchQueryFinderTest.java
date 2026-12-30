// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.EQ;
import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.GE;
import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.GT;
import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.IS_NOT_NULL;
import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.LE;
import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.NE;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.AND;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.EXCEPT;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.INTERSECT;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.OR;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.UNION;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.INQUIRY_NUTRITION;
import static org.phoenixctms.ctsms.finder.FinderDataset.INQUIRY_SMOKER;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CARL;
import static org.phoenixctms.ctsms.finder.FinderDataset.SMOKER_DAILY;
import static org.phoenixctms.ctsms.finder.FinderDataset.SMOKER_NEVER;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;

import java.sql.SQLException;
import java.util.List;

import org.phoenixctms.ctsms.domain.CriterionTieDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.query.QueryUtil;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.testng.annotations.Test;

/**
 * How a search is put together: its terms, brackets and set operations, joins, pages, order, count and column filters.
 */
public class SearchQueryFinderTest extends SearchTestBase {

	private interface TermsSupplier {

		CriterionInstantVO[] get();
	}

	/**
	 * The records found, their count and the parsed set operations: made of the same terms, a search changes them.
	 */
	private void searchAndCount(String name, DBModule module, TermsSupplier terms) throws Exception {
		search(name, module, terms.get());
		call(name + ", count", () -> count(module, criteria(terms.get()), null));
		call(name + ", set operations", () -> parse(module, criteria(terms.get())));
	}

	private static Object[] parse(DBModule module, CriteriaInstantVO criteria) throws Exception {
		QueryUtil.parseSearchQuery(criteria, module, getDao(CriterionTieDao.class));
		return new Object[] { criteria.getSetOperationExpression(), criteria.getSelectStatementCount(), format(List.copyOf(criteria.getCriterions())) };
	}

	private static CriterionInstantVO proband(long id) {
		return where("proband.id", EQ, id);
	}

	@Test
	public void modules() throws Exception {
		for (DBModule module : DBModule.values()) {
			call(module + ", null", null, psf -> find(module, null, psf));
			call(module + ", no terms", psf(1, 2, "id", false), psf -> find(module, criteria(), psf));
			call(module + ", count", psf(null, null, null, true), psf -> count(module, criteria(), psf));
		}
	}

	@Test
	public void terms() throws Exception {
		searchAndCount("and", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { where("proband.id", GE, PROBAND_BERTA), and(where("proband.id", LE, PROBAND_CARL)) });
		searchAndCount("or", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { proband(PROBAND_ANNA), or(proband(PROBAND_CARL)) });
		searchAndCount("and before or", DBModule.PROBAND_DB,
				() -> new CriterionInstantVO[] { proband(PROBAND_ANNA), or(proband(PROBAND_CARL)), and(where("proband.person", NE, true)) });
		searchAndCount("brackets", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA), or(proband(PROBAND_CARL)), tie(RIGHT_PARENTHESIS),
				and(where("proband.person", NE, true)) });
		searchAndCount("brackets at the end", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { where("proband.person", EQ, true), tie(AND), tie(LEFT_PARENTHESIS),
				proband(PROBAND_ANNA), or(proband(PROBAND_CARL)), tie(RIGHT_PARENTHESIS) });
	}

	@Test
	public void termsWithErrors() throws Exception {
		callFails("missing bracket", RuntimeException.class, () -> find(DBModule.PROBAND_DB, criteria(tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA)), null));
		callFails("missing term", RuntimeException.class, () -> find(DBModule.PROBAND_DB, criteria(proband(PROBAND_ANNA), tie(AND)), null));
		callFails("missing tie", RuntimeException.class, () -> find(DBModule.PROBAND_DB, criteria(proband(PROBAND_ANNA), proband(PROBAND_CARL)), null));
	}

	@Test
	public void sets() throws Exception {
		searchAndCount("union", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { proband(PROBAND_ANNA), tie(UNION), proband(PROBAND_CARL) });
		searchAndCount("intersect", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { where("proband.person", EQ, true), tie(INTERSECT), where("proband.id", GE, PROBAND_CARL) });
		searchAndCount("except", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { where("proband.person", EQ, true), tie(EXCEPT), where("proband.id", GE, PROBAND_CARL) });
		searchAndCount("three, with ties of their own", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { where("proband.person", EQ, true), and(where("proband.id", GE, PROBAND_CARL)),
				tie(EXCEPT), proband(PROBAND_CARL), or(proband(PROBAND_ANNA)), tie(UNION), proband(PROBAND_BERTA) });
	}

	@Test
	public void setsWithBrackets() throws Exception {
		searchAndCount("right", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { where("proband.person", EQ, true), tie(EXCEPT), tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA),
				tie(UNION), proband(PROBAND_CARL), tie(RIGHT_PARENTHESIS) });
		searchAndCount("left", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { tie(LEFT_PARENTHESIS), where("proband.person", EQ, true), tie(EXCEPT), proband(PROBAND_ANNA),
				tie(RIGHT_PARENTHESIS), tie(INTERSECT), where("proband.id", LE, PROBAND_CARL) });
		searchAndCount("nested", DBModule.PROBAND_DB,
				() -> new CriterionInstantVO[] { where("proband.person", EQ, true), tie(EXCEPT), tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA), tie(UNION), tie(LEFT_PARENTHESIS),
						where("proband.id", GE, PROBAND_CARL), tie(EXCEPT), proband(PROBAND_CARL), tie(RIGHT_PARENTHESIS), tie(RIGHT_PARENTHESIS) });
		searchAndCount("of the terms", DBModule.PROBAND_DB, () -> new CriterionInstantVO[] { tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA), or(proband(PROBAND_CARL)),
				tie(RIGHT_PARENTHESIS), tie(UNION), tie(LEFT_PARENTHESIS), proband(PROBAND_BERTA), tie(RIGHT_PARENTHESIS) });
		searchFails("unbalanced at the end", DBModule.PROBAND_DB, proband(PROBAND_ANNA), tie(UNION), tie(LEFT_PARENTHESIS), proband(PROBAND_CARL));
		callFails("unbalanced at the begin", RuntimeException.class,
				() -> find(DBModule.PROBAND_DB, criteria(tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA), tie(UNION), proband(PROBAND_CARL)), null));
		// a set without terms is all records, the syntax check of the parser does not let it through:
		search("without terms", DBModule.PROBAND_DB, proband(PROBAND_ANNA), tie(UNION));
	}

	@Test
	public void setsOnlyParsed() throws Exception {
		call("null", () -> parse(DBModule.PROBAND_DB, criteria()));
		CriteriaInstantVO criteria = criteria(proband(PROBAND_ANNA), tie(UNION), proband(PROBAND_CARL));
		criteria.setSetOperationExpression("A or B");
		criteria.getCriterions().iterator().next().setSelectStatementIndex(7);
		call("expression and index set before", () -> parse(DBModule.PROBAND_DB, criteria));
		// terms in the order of their positions:
		CriteriaInstantVO reversed = criteria(proband(PROBAND_ANNA), tie(UNION), proband(PROBAND_CARL), tie(EXCEPT), where("proband.person", EQ, true));
		long position = 9;
		for (CriterionInstantVO criterion : reversed.getCriterions()) {
			criterion.setPosition(position--);
		}
		call("sorted by position", () -> find(DBModule.PROBAND_DB, reversed, null));
	}

	@Test
	public void joins() throws Exception {
		search("same path twice", DBModule.PROBAND_DB, where("proband.trialParticipations.trial.id", EQ, TRIAL_1), and(where("proband.trialParticipations.group.id", IS_NOT_NULL)));
		search("paths with a common begin", DBModule.PROBAND_DB, where("proband.trialParticipations.trial.id", EQ, TRIAL_1),
				and(where("proband.trialParticipations.tagValues.value.timestampValue", GT, "2026-06-12 00:00:00")));
		search("different paths", DBModule.TRIAL_DB, where("trial.members.staff.id", EQ, FinderDataset.STAFF_1), or(where("trial.probandListEntries.proband.id", EQ, PROBAND_ANNA)));
		search("same path in each set", DBModule.PROBAND_DB, where("proband.trialParticipations.trial.id", EQ, TRIAL_1), tie(INTERSECT),
				where("proband.trialParticipations.trial.id", EQ, TRIAL_2));
		// a record is found once, also with several joined ones:
		call("page of joined records", psf(1, 2, "id", true), psf -> find(DBModule.PROBAND_DB, criteria(where("proband.trialParticipations.trial.id", NE, 0l)), psf));
	}

	/**
	 * The selected items of values, whose join is left out if the ID of the item is all that is asked for.
	 */
	@Test
	public void items() throws Exception {
		String inquiry = "proband.inquiryValues.inquiry.id";
		String items = "proband.inquiryValues.value.selectionValues";
		String item = items + ".id";
		search("item of an inquiry", DBModule.PROBAND_DB, where(inquiry, EQ, INQUIRY_SMOKER), and(where(item, EQ, SMOKER_NEVER)));
		search("item, or a number", DBModule.PROBAND_DB, where(item, EQ, SMOKER_DAILY), or(where("proband.inquiryValues.value.floatValue", GT, 75d)));
		search("item, or another inquiry", DBModule.PROBAND_DB, where(item, EQ, SMOKER_DAILY), or(where(inquiry, EQ, INQUIRY_NUTRITION)));
		// both are for the same item:
		search("two items", DBModule.PROBAND_DB, where(item, NE, SMOKER_NEVER), and(where(item, NE, SMOKER_DAILY)));
		search("one of two items", DBModule.PROBAND_DB, where(item, EQ, SMOKER_NEVER), or(where(item, EQ, SMOKER_DAILY)));
		search("item and its value", DBModule.PROBAND_DB, where(item, EQ, SMOKER_NEVER), and(where(items + ".value", NE, "x")));
		search("no other item", DBModule.PROBAND_DB, where(item, NE, SMOKER_NEVER), and(where(items, CriterionRestriction.SIZE_EQ, 1l)));
		search("number of items", DBModule.PROBAND_DB, where(inquiry, EQ, INQUIRY_NUTRITION), and(where(items, CriterionRestriction.SIZE_LT, 1l)));
		search("no items", DBModule.PROBAND_DB, where(items, CriterionRestriction.IS_EMPTY));
		search("no items, sets", DBModule.PROBAND_DB, where(items, CriterionRestriction.IS_NOT_EMPTY), tie(EXCEPT), where(items, CriterionRestriction.IS_EMPTY), tie(UNION),
				where(item, EQ, SMOKER_DAILY));
		search("children of another record", DBModule.PROBAND_DB, where("proband.trialParticipations.trial.members", CriterionRestriction.SIZE_GE, 1l),
				and(where("proband.trialParticipations.trial.id", NE, TRIAL_2)));
	}

	@Test
	public void pages() throws Exception {
		search("first page", DBModule.PROBAND_DB, psf(0, 3, "id", true), where("proband.person", EQ, true));
		search("second page", DBModule.PROBAND_DB, psf(3, 3, "id", true), where("proband.person", EQ, true));
		search("after the last", DBModule.PROBAND_DB, psf(30, 3, "id", true), where("proband.person", EQ, true));
		search("first only", DBModule.PROBAND_DB, psf(6, null, "id", true), where("proband.person", EQ, true));
		search("size only", DBModule.PROBAND_DB, psf(null, 2, "id", true), where("proband.person", EQ, true));
		search("page of a set", DBModule.PROBAND_DB, psf(1, 1, "id", false), proband(PROBAND_ANNA), tie(UNION), where("proband.id", GE, PROBAND_CARL));
		PSFVO noCount = psf(0, 3, "id", true);
		noCount.setUpdateRowCount(false);
		search("without row count", DBModule.PROBAND_DB, noCount, where("proband.person", EQ, true));
	}

	@Test
	public void sorting() throws Exception {
		search("ascending", DBModule.PROBAND_DB, psf(null, null, "rating", true), where("proband.person", EQ, true));
		search("descending", DBModule.PROBAND_DB, psf(null, null, "rating", false), where("proband.person", EQ, true));
		search("no field", DBModule.PROBAND_DB, psf(null, null, "", true), where("proband.person", EQ, true));
		search("key of the other record, page", DBModule.STAFF_DB, psf(0, 1, "personParticulars.id", true));
		search("sorted set", DBModule.PROBAND_DB, psf(null, null, "rating", true), proband(PROBAND_ANNA), tie(UNION), where("proband.id", GE, PROBAND_CARL));
		search("property of the other record", DBModule.TRIAL_DB, psf(null, null, "department.nameL10nKey", true));
		callFails("unknown property", RuntimeException.class, () -> find(DBModule.TRIAL_DB, criteria(), psf(null, null, "unknown", true)));
		callFails("unknown property of the other record", RuntimeException.class, () -> find(DBModule.TRIAL_DB, criteria(), psf(null, null, "department.unknown", true)));
		callFails("property of a value", RuntimeException.class, () -> find(DBModule.TRIAL_DB, criteria(), psf(null, null, "title.length", true)));
		callFails("collection", RuntimeException.class, () -> find(DBModule.TRIAL_DB, criteria(), psf(null, null, "members.staff", true)));
		callFails("no property", RuntimeException.class,
				() -> find(DBModule.TRIAL_DB, criteria(), psf(null, null, "id, (select count(u.id) from UserImpl u)", true)));
		callFails("no property in a path", RuntimeException.class,
				() -> find(DBModule.TRIAL_DB, criteria(), psf(null, null, "department where 1 = 1 or _root.title", true)));
	}

	private void sortByColumns(DBModule module, String key, long id, String... fields) throws Exception {
		for (String field : fields) {
			// a single record, since many have the same value
			search(module + ", " + field, module, psf(null, null, field, true), where(key, EQ, id));
		}
	}

	// the columns the result tables (*Searcher.xhtml) can be sorted by
	@Test
	public void sortColumns() throws Exception {
		sortByColumns(DBModule.INVENTORY_DB, "inventory.id", FinderDataset.INVENTORY_ROOM, "category", "department", "id", "maxOverlappingBookings", "name", "owner",
				"parent", "pieces");
		sortByColumns(DBModule.STAFF_DB, "staff.id", FinderDataset.STAFF_1, "category", "department", "employee", "id", "maxOverlappingShifts", "parent", "person");
		sortByColumns(DBModule.COURSE_DB, "course.id", FinderDataset.COURSE_1, "category", "department", "expires", "id", "name", "selfRegistration", "stop", "trial");
		sortByColumns(DBModule.TRIAL_DB, "trial.id", TRIAL_1, "blockingPeriod", "department", "dutySelfAllocationLockedUntil", "id", "name", "status", "title",
				"type");
		sortByColumns(DBModule.PROBAND_DB, "proband.id", PROBAND_ANNA, "category", "department", "id", "privacyConsentStatus", "rating");
		sortByColumns(DBModule.INPUT_FIELD_DB, "inputField.id", FinderDataset.FIELD_INTEGER, "category", "externalId", "fieldType", "id", "localized", "nameL10nKey",
				"titleL10nKey");
		sortByColumns(DBModule.USER_DB, "user.id", FinderDataset.USER_A, "decrypt", "decryptUntrusted", "department", "id", "locked", "name", "parent");
		sortByColumns(DBModule.MASS_MAIL_DB, "massMail.id", FinderDataset.MASS_MAIL_LOCKED, "department", "html", "id", "locale", "name", "physicianTo", "probandTo",
				"start", "status", "storeMessages", "trial", "type");
		sortByColumns(DBModule.DEPARTMENT_DB, "department.id", DEPARTMENT_A, "detectDuplicateProbandsJob", "id", "jobCount", "modifiedTimestamp", "nameL10nKey",
				"performDeferredDeleteAllJob", "prepareMassMailRecipientsJob", "prepareNotificationsJob", "removeProbandsJob", "sendMassMailsJob", "sendNotificationsJob",
				"validateAllPendingEcrfsJob", "visible");
		// a value of another record:
		for (String field : List.of("personParticulars.yearOfBirth", "animalParticulars.animalName", "animalParticulars.dateOfBirth", "category.locked")) {
			search(field, DBModule.PROBAND_DB, psf(null, null, field, true));
		}
	}

	@Test
	public void counting() throws Exception {
		call("row count", psf(3, 2, "id", true), psf -> count(DBModule.PROBAND_DB, criteria(where("proband.person", EQ, true)), psf));
		PSFVO noCount = psf(null, null, null, true);
		noCount.setUpdateRowCount(false);
		call("without row count", noCount, psf -> count(DBModule.PROBAND_DB, criteria(where("proband.person", EQ, true)), psf));
		call("filtered", psf(null, null, null, true, "department.id", String.valueOf(DEPARTMENT_B)),
				psf -> count(DBModule.PROBAND_DB, criteria(where("proband.person", EQ, true)), psf));
	}

	private void filter(String name, DBModule module, String... filters) throws Exception {
		search(name, module, psf(null, null, "id", true, filters));
	}

	private void filterFails(String name, DBModule module, String... filters) throws Exception {
		callFails(name, Exception.class, () -> find(module, criteria(), psf(null, null, "id", true, filters)));
	}

	@Test
	public void filters() throws Exception {
		filter("text", DBModule.TRIAL_DB, "name", "t-o");
		filter("two", DBModule.TRIAL_DB, "name", "trial", "department.id", String.valueOf(DEPARTMENT_A));
		// only the searches of departments take it:
		filterFails("with the name of the module", DBModule.TRIAL_DB, "trial.name", "one");
		search("with a term", DBModule.TRIAL_DB, psf(null, null, "id", true, "name", "o"), where("trial.department.id", EQ, DEPARTMENT_A));
		search("with sets", DBModule.TRIAL_DB, psf(null, null, "id", true, "name", "o"), where("trial.id", EQ, TRIAL_1), tie(UNION), where("trial.id", EQ, TRIAL_2));
		search("path of a term too", DBModule.PROBAND_DB, psf(null, null, "id", true, "trialParticipations.group.token", "a"),
				where("proband.trialParticipations.trial.id", EQ, TRIAL_1));
	}

	@Test
	public void filterNumbers() throws Exception {
		filter("Long", DBModule.PROBAND_DB, "rating", "999");
		filter("long", DBModule.TRIAL_DB, "version", "0");
		filter("Integer", DBModule.INPUT_FIELD_DB, "minSelections", "1");
		filter("int", DBModule.PROBAND_DB, "diagnoses.code.systematics.blocks.level", "1");
		filter("Double", DBModule.INPUT_FIELD_DB, "floatPreset", "1.5");
		filter("Boolean", DBModule.INPUT_FIELD_DB, "booleanPreset", "true");
		filter("boolean", DBModule.PROBAND_DB, "person", "false");
		filterFails("no number", DBModule.PROBAND_DB, "rating", "x");
	}

	@Test
	public void filterTimes() throws Exception {
		filter("date", DBModule.PROBAND_DB, "autoDeleteDeadline", "2026-06-10");
		filter("date with time", DBModule.PROBAND_DB, "autoDeleteDeadline", "2026-06-10 00:00");
		filter("timestamp, day", DBModule.PROBAND_DB, "modifiedTimestamp", "2026-01-03");
		filter("timestamp, minute", DBModule.PROBAND_DB, "modifiedTimestamp", "2026-01-03 08:00");
		// by the hour:
		filter("time", DBModule.INPUT_FIELD_DB, "minTime", "10:30");
		filter("time, another hour", DBModule.INPUT_FIELD_DB, "minTime", "11:15");
		filter("time of a joined record", DBModule.PROBAND_DB, "inquiryValues.value.timeValue", "14:00");
		filterFails("no time", DBModule.INPUT_FIELD_DB, "minTime", "x");
		for (String value : List.of("2026-01-03", "2026-01-03 08:00")) {
			PSFVO psf = psf(null, null, "id", true, "modifiedTimestamp", value);
			psf.setFilterTimeZone("Europe/Vienna");
			search("timestamp in a time zone, " + value, DBModule.PROBAND_DB, psf);
			PSFVO datePsf = psf(null, null, "id", true, "autoDeleteDeadline", value);
			datePsf.setFilterTimeZone("Europe/Vienna");
			search("date in a time zone, " + value, DBModule.PROBAND_DB, datePsf);
		}
		filterFails("no date", DBModule.PROBAND_DB, "autoDeleteDeadline", "x");
	}

	@Test
	public void filterEnumerations() throws Exception {
		filter("VariablePeriod", DBModule.TRIAL_DB, "blockingPeriod", "MONTH");
		filter("RandomizationMode", DBModule.TRIAL_DB, "randomization", "GROUP_COIN");
		filter("EventImportance", DBModule.TRIAL_DB, "events.importance", "HIGH");
		filter("JobStatus", DBModule.TRIAL_DB, "jobs.status", "OK");
		filter("HyperlinkModule", DBModule.TRIAL_DB, "hyperlinks.category.module", "TRIAL_HYPERLINK");
		filter("FileModule", DBModule.TRIAL_DB, "files.module", "TRIAL_DOCUMENT");
		filter("JournalModule", DBModule.TRIAL_DB, "journalEntries.systemMessageModule", "TRIAL_JOURNAL");
		filter("Color", DBModule.TRIAL_DB, "status.color", "WHITE");
		filter("DBModule", DBModule.TRIAL_DB, "jobs.criteria.module", "PROBAND_DB");
		filter("Sex", DBModule.PROBAND_DB, "personParticulars.gender", "FEMALE");
		filter("InputFieldType", DBModule.INPUT_FIELD_DB, "fieldType", "INTEGER");
		filter("AuthenticationType", DBModule.USER_DB, "authMethod", "LOCAL");
		filter("OTPAuthenticatorType", DBModule.USER_DB, "lastPassword.otpType", "EMAIL");
		filter("PaymentMethod", DBModule.PROBAND_DB, "moneyTransfers.method", "VOUCHER");
		filter("VisitScheduleDateMode", DBModule.TRIAL_DB, "visitScheduleItems.mode", "TAGS");
		filterFails("other type", DBModule.TRIAL_DB, "department", "1");
	}

	@Test
	public void filterNames() throws Exception {
		filter("proband, last name", DBModule.PROBAND_DB, "personParticulars.lastNameHash", "Muster");
		filter("proband, first name", DBModule.PROBAND_DB, "personParticulars.lastNameHash", "Anna-Maria");
		filter("proband, alias", DBModule.PROBAND_DB, "personParticulars.lastNameHash", "P-001");
		filter("proband, number", DBModule.PROBAND_DB, "personParticulars.lastNameHash", "12");
		filter("proband, blank", DBModule.PROBAND_DB, "personParticulars.lastNameHash", " ");
		filter("proband, date of birth", DBModule.PROBAND_DB, "personParticulars.dateOfBirthHash", "1980-01-02");
		filter("proband, time", DBModule.PROBAND_DB, "personParticulars.firstNameHash", "10:30");
		PSFVO psf = psf(null, null, "id", true, "personParticulars.firstNameHash", "2026-06-10 10:30");
		psf.setFilterTimeZone("UTC");
		search("proband, date and time", DBModule.PROBAND_DB, psf);
		filter("proband, address", DBModule.PROBAND_DB, "addresses.zipCodeHash", "1010");
		filter("organisation", DBModule.STAFF_DB, "organisationParticulars.organisationName", "Vienna");
		filter("animal", DBModule.PROBAND_DB, "animalParticulars.animalName", "t-0");
		filter("staff", DBModule.STAFF_DB, "personParticulars.lastName", "Doris");
		filter("person of a user", DBModule.USER_DB, "identity.personParticulars.lastName", "hub");
	}

	@Test
	public void filterDepartment() throws Exception {
		filter("name", DBModule.DEPARTMENT_DB, "name", "alpha");
		filter("name key", DBModule.DEPARTMENT_DB, "department.nameL10nKey", "department_a");
		filter("name, both", DBModule.DEPARTMENT_DB, "nameL10nKey", "site");
		filter("name, unknown", DBModule.DEPARTMENT_DB, "nameL10nKey", "unknown");
		filter("name of the other record's department", DBModule.TRIAL_DB, "department.name", "beta");
		filter("name of another entity", DBModule.STAFF_DB, "trialMemberships.trial.name", "one");
		filter("number of jobs", DBModule.DEPARTMENT_DB, "jobCount", "1");
		filter("job", DBModule.DEPARTMENT_DB, "sendMassMailsJob", "true");
		filter("no job", DBModule.DEPARTMENT_DB, "department.sendMassMailsJob", "false");
		filter("two jobs and a name", DBModule.DEPARTMENT_DB, "sendMassMailsJob", "false", "removeProbandsJob", "false", "name", "beta");
		search("job and a term", DBModule.DEPARTMENT_DB, psf(null, null, "id", true, "sendMassMailsJob", "false"), where("department.visible", EQ, true));
	}

	@Test
	public void sortDepartment() throws Exception {
		search("number of jobs", DBModule.DEPARTMENT_DB, psf(0, 1, "jobCount", true));
		search("number of jobs, descending, of a set", DBModule.DEPARTMENT_DB, psf(null, null, "department.jobCount", false), where("department.id", EQ, DEPARTMENT_A), tie(UNION),
				where("department.id", EQ, DEPARTMENT_B));
		search("job", DBModule.DEPARTMENT_DB, psf(null, null, "removeProbandsJob", false, "sendMassMailsJob", "false"));
	}
}
