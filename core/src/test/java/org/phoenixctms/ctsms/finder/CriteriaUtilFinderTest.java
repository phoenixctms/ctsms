// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.*;

import java.sql.Timestamp;
import java.util.List;
import java.util.TreeSet;

import org.phoenixctms.ctsms.domain.BankAccountDao;
import org.phoenixctms.ctsms.domain.CourseDao;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.DiagnosisDao;
import org.phoenixctms.ctsms.domain.DutyRosterTurnDao;
import org.phoenixctms.ctsms.domain.ECRFFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InquiryDao;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.ProbandDao;
import org.phoenixctms.ctsms.domain.ProbandListEntryDao;
import org.phoenixctms.ctsms.domain.StaffStatusEntryDao;
import org.phoenixctms.ctsms.domain.TimelineEventDao;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.testng.annotations.Test;

/**
 * Paging, sorting, filtering and the interval criterions of CriteriaUtil, through finders that use them.
 */
public class CriteriaUtilFinderTest extends FinderTestBase {

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-10 00:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-06-20 00:00:00");

	private void callProbands(String name, PSFVO psf) throws Exception {
		call(name, psf, page -> getDao(ProbandDao.class).findByIdDepartment(null, null, page));
	}

	private void callFiltered(String field, String value) throws Exception {
		callProbands(field + " = " + value, psf(null, null, "id", true, field, value));
	}

	@Test
	public void page() throws Exception {
		callProbands("first", psf(0, 3, "id", true));
		callProbands("last, not full", psf(8, 4, "id", true));
		callProbands("after the last", psf(20, 5, "id", true));
		callProbands("size only", psf(null, 2, "id", true));
		callProbands("first row only", psf(7, null, "id", true));
		PSFVO noCount = psf(0, 3, "id", true);
		noCount.setUpdateRowCount(false);
		callProbands("without row count", noCount);
	}

	@Test
	public void sort() throws Exception {
		callProbands("property", psf(0, 4, "rating", true));
		callProbands("property descending", psf(0, 4, "rating", false));
		// probands without particulars of a person stay in the list:
		call("property of an association", psf(null, null, "personParticulars.id", true), psf -> getDao(ProbandDao.class).findByIdDepartment(null, DEPARTMENT_A, psf));
		callProbands("sorted and filtered by the same association", psf(null, null, "personParticulars.alias", false, "personParticulars.alias", "p-"));
		callFails("no such property", IllegalArgumentException.class, () -> getDao(ProbandDao.class).findByIdDepartment(null, null, psf(null, null, "nothing", true)));
	}

	@Test
	public void filterByType() throws Exception {
		callFiltered("id", "1003");
		callFiltered("person", "false");
		callFiltered("rating", "998");
		callFiltered("personParticulars.alias", "P-00");
		callFiltered("autoDeleteDeadline", "2026-06-01");
		callFiltered("modifiedTimestamp", "2026-01-03");
		callFiltered("modifiedTimestamp", "2026-01-03 08:00");
		callFiltered("autoDeleteDeadline", "2026-06-01 00:00");
		callFiltered("tagValues.tag.maxOccurrence", "1");
		callFiltered("moneyTransfers.amount", "50.3");
		callFiltered("inquiryValues.inquiry.field.minSelections", "1");
		callFiltered("inquiryValues.inquiry.field.floatPreset", "1.5");
		callFiltered("trialParticipations.trial.randomization", "GROUP_COIN");
		callFiltered("trialParticipations.trial.blockingPeriod", "MONTH");
		callFiltered("trialParticipations.trial.events.importance", "LOW");
		callFiltered("trialParticipations.trial.visitScheduleItems.mode", "STATIC");
		callFiltered("trialParticipations.trial.hyperlinks.category.module", "TRIAL_HYPERLINK");
		callFiltered("trialParticipations.trial.randomizationCodes.code", "ABC");
		callFiltered("personParticulars.gender", "MALE");
		callFiltered("category.color", "WHITE");
		callFiltered("moneyTransfers.method", "VOUCHER");
		callFiltered("modifiedUser.authMethod", "LOCAL");
		callFiltered("modifiedUser.passwords.otpType", "TOTP");
		callFiltered("inquiryValues.inquiry.field.fieldType", "SINGLE_LINE_TEXT");
		callFiltered("journalEntries.category.module", "TRIAL_JOURNAL");
		callFiltered("files.module", "TRIAL_DOCUMENT");
		callFiltered("jobs.status", "OK");
		callFiltered("jobs.criteria.module", "PROBAND_DB");
	}

	@Test
	public void filterByTimeZone() throws Exception {
		for (String field : new String[] { "modifiedTimestamp", "autoDeleteDeadline" }) {
			for (String value : new String[] { "2026-01-03", "2026-01-03 03:00" }) {
				PSFVO psf = psf(null, null, "id", true, field, value);
				psf.setFilterTimeZone("America/New_York");
				callProbands(field + " = " + value, psf);
			}
		}
	}

	@Test
	public void filterBySearchHash() throws Exception {
		callFiltered("personParticulars.firstNameHash", "Anna");
		callFiltered("personParticulars.firstNameHash", "anna");
		callFiltered("personParticulars.lastNameHash", "Muster");
		callFiltered("personParticulars.lastNameHash", "P-002");
		callFiltered("personParticulars.lastNameHash", "");
		callFiltered("personParticulars.dateOfBirthHash", "1980-01-02");
		callFiltered("personParticulars.dateOfBirthHash", "1980-01-02 10:00");
		callFiltered("personParticulars.commentHash", "12");
		callFiltered("personParticulars.commentHash", "10:30");
	}

	@Test
	public void filterByAlternatives() throws Exception {
		callFiltered("animalParticulars.animalName", "t-00");
		callFiltered("physician.personParticulars.lastName", "hub");
		callFiltered("physician.personParticulars.lastName", "Emil");
		callFiltered("physician.personParticulars.lastName", "");
	}

	@Test
	public void filterByDepartmentName() throws Exception {
		callFiltered("department.nameL10nKey", "department_b");
		callFiltered("department.nameL10nKey", "alpha");
		callFiltered("department.name", "beta");
		// the name of something that is no department:
		callFiltered("trialParticipations.trial.name", "two");
		call("name of the root department", psf(null, null, "id", true, "name", "site"), psf -> getDao(DepartmentDao.class).findDepartments(null, psf));
		callProbands("flag of the REST API", psf(null, null, "id", true, "any_department", "true"));
	}

	@Test
	public void filterTwice() throws Exception {
		callProbands("two filters", psf(0, 2, "id", false, "person", "true", "personParticulars.gender", "FEMALE"));
		callProbands("two filters of an association", psf(null, null, "id", false, "trialParticipations.trial.id", "321", "trialParticipations.group.token", "A"));
	}

	@Test
	public void filterByTranslation() throws Exception {
		call("name of the input field", psf(null, null, "id", true, "nameL10nKey", "blood"), psf -> getDao(InputFieldDao.class).findById(null, psf));
		call("title of the eCRF field", psf(null, null, "id", true, "titleL10nKey", "pressure"), psf -> getDao(ECRFFieldDao.class).findByTrialField(TRIAL_1, null, psf));
		call("section", psf(null, null, "id", true, "section", "anamnesis"), psf -> getDao(ECRFFieldDao.class).findByTrialField(TRIAL_1, null, psf));
		call("section, no translation matches", psf(null, null, "id", true, "section", "section"), psf -> getDao(ECRFFieldDao.class).findByTrialField(TRIAL_1, null, psf));
	}

	@Test
	public void sortByTranslation() throws Exception {
		call("section", psf(null, null, "section", true), psf -> getDao(ECRFFieldDao.class).findByTrialEcrfSeriesJs(TRIAL_1, ECRF_1, true, null, null, psf));
		call("section translated", psf(null, null, "sectionLocalized", true),
				psf -> getDao(ECRFFieldDao.class).findByTrialEcrfSeriesJs(TRIAL_1, ECRF_1, true, null, null, psf));
		call("category translated, descending", psf(null, null, "categoryLocalized", false),
				psf -> getDao(InquiryDao.class).findByTrialActiveJs(TRIAL_1, null, null, true, null, psf));
	}

	private void callListEntries(String name, PSFVO psf) throws Exception {
		call(name, psf, page -> getDao(ProbandListEntryDao.class).findByTrialDepartmentGroupProbandCountPerson(TRIAL_1, null, null, null, true, null, page));
	}

	// select distinct, first the ids and then the rows
	@Test
	public void distinct() throws Exception {
		callListEntries("filter, no sort", psf(null, null, null, true, "proband.person", "true"));
		callListEntries("filter, sort by property", psf(1, 2, "position", false, "proband.person", "true"));
		callListEntries("filter and sort by the same association", psf(null, null, "proband.rating", true, "proband.person", "true"));
		callListEntries("filter and sort by the same property", psf(null, null, "proband.rating", false, "proband.rating", "998"));
		call("filter by the id of the sort association", psf(null, null, "proband.department", true, "proband.department.id", "101"),
				psf -> getDao(ProbandListEntryDao.class).findByTrialDepartmentGroupProbandCountPerson(TRIAL_2, null, null, null, true, null, psf));
		callListEntries("sort by another association", psf(null, null, "lastStatus.id", true, "proband.person", "true"));
		callListEntries("filter below the sort association", psf(null, null, "proband.rating", true, "proband.moneyTransfers.paid", "true"));
		callListEntries("nothing found", psf(null, null, "position", true, "proband.id", "1"));
		PSFVO noCount = psf(null, 2, "position", true, "proband.person", "true");
		noCount.setUpdateRowCount(false);
		callListEntries("without row count", noCount);
	}

	private void callInquiries(String name, PSFVO psf) throws Exception {
		call(name, psf, page -> getDao(InquiryDao.class).findByTrialActiveJs(TRIAL_1, null, null, false, null, page));
	}

	@Test
	public void distinctRoot() throws Exception {
		callInquiries("no page", null);
		callInquiries("sort", psf(1, 1, "position", true));
		callInquiries("sort descending by an association", psf(null, null, "field.nameL10nKey", false));
		callInquiries("sort by the id of an association", psf(null, null, "field.id", true));
		callInquiries("filter and sort by the same association", psf(null, null, "field.nameL10nKey", true, "field.nameL10nKey", "text"));
		callInquiries("filter and sort by different associations", psf(null, null, "position", true, "field.nameL10nKey", "integer"));
		callInquiries("flag of the REST API", psf(null, null, "position", true, "any_department", "true"));
		PSFVO noCount = psf(null, null, "position", true);
		noCount.setUpdateRowCount(false);
		callInquiries("without row count", noCount);
	}

	@Test
	public void countLimit() throws Exception {
		JournalEntryDao dao = getDao(JournalEntryDao.class);
		call("limit not reached", () -> dao.getCountSafe(JournalModule.TRIAL_JOURNAL, TRIAL_1, 5));
		call("limit exceeded", () -> dao.getCountSafe(JournalModule.TRIAL_JOURNAL, TRIAL_1, 3));
		call("limit of the settings", () -> dao.getCountSafe(JournalModule.TRIAL_JOURNAL, TRIAL_1, null));
		// limitCount casts the row count, a Long, to Integer:
		callFails("no limit", ClassCastException.class, () -> dao.getCountSafe(JournalModule.TRIAL_JOURNAL, TRIAL_1, -1));
		call("page of a limited list", psf(2, 2, "id", true), psf -> dao.findJournal(JournalModule.TRIAL_JOURNAL, TRIAL_1, true, psf));
		call("page after the limit", psf(1000, 2, "id", true), psf -> dao.findJournal(JournalModule.TRIAL_JOURNAL, TRIAL_1, true, psf));
		call("list without limit", psf(2, 2, "id", true), psf -> dao.findJournal(JournalModule.TRIAL_JOURNAL, TRIAL_1, false, psf));
	}

	// a page cut from the list of the due events
	@Test
	public void pageOfReminders() throws Exception {
		TimelineEventDao dao = getDao(TimelineEventDao.class);
		call("no page", null, psf -> dao.findTimelineSchedule(NOW, TRIAL_1, null, null, null, null, false, psf));
		call("sort only", psf(null, null, "id", false), psf -> dao.findTimelineSchedule(NOW, TRIAL_1, null, null, true, null, false, psf));
		call("second page", psf(1, 1, "id", true), psf -> dao.findTimelineSchedule(NOW, TRIAL_1, null, STAFF_2, null, null, false, psf));
		call("after the last", psf(10, 2, "id", true), psf -> dao.findTimelineSchedule(NOW, TRIAL_1, null, null, null, null, true, psf));
		call("notify off", null, psf -> dao.findTimelineSchedule(NOW, TRIAL_1, null, null, false, null, false, psf));
	}

	private interface IntervalCall {

		Object call(Timestamp from, Timestamp to) throws Exception;
	}

	private void callIntervals(IntervalCall finder) throws Exception {
		call("from, to", () -> finder.call(FROM, TO));
		call("from", () -> finder.call(FROM, null));
		call("to", () -> finder.call(null, TO));
		call("no interval", () -> finder.call(null, null));
		callFails("to before from", IllegalArgumentException.class, () -> finder.call(TO, FROM));
	}

	@Test
	public void closedInterval() throws Exception {
		callIntervals((from, to) -> getDao(DutyRosterTurnDao.class).findByStaffTrialCalendarInterval(STAFF_1, null, null, from, to));
	}

	@Test
	public void stopOpenInterval() throws Exception {
		callIntervals((from, to) -> getDao(StaffStatusEntryDao.class).findByStaffInterval(STAFF_1, from, to, null, null, null, null));
	}

	@Test
	public void startOptionalInterval() throws Exception {
		callIntervals((from, to) -> getDao(CourseDao.class).findByDepartmentCategoryInterval(null, null, from, to));
	}

	// without a start of the interval the finder looks for entries without a start
	@Test
	public void stopOptionalInterval() throws Exception {
		DiagnosisDao dao = getDao(DiagnosisDao.class);
		call("from, to", () -> dao.findCollidingProbandCodeInterval(PROBAND_ANNA, null, FROM, TO));
		call("from", () -> dao.findCollidingProbandCodeInterval(PROBAND_ANNA, null, FROM, null));
		callFails("to before from", IllegalArgumentException.class, () -> dao.findCollidingProbandCodeInterval(PROBAND_ANNA, null, TO, FROM));
	}

	@Test
	public void currentStatus() throws Exception {
		StaffStatusEntryDao dao = getDao(StaffStatusEntryDao.class);
		call("at a time", null, psf -> dao.findStaffStatus(FROM, STAFF_1, null, null, null, null, null, psf));
		call("at the end of entries", null, psf -> dao.findStaffStatus(Timestamp.valueOf("2026-06-25 00:00:00"), STAFF_1, null, null, null, null, null, psf));
	}

	@Test
	public void identityTeamMember() throws Exception {
		TrialDao dao = getDao(TrialDao.class);
		call("no identity, no department", null, psf -> dao.findByDepartmentPayoffs(null, null, psf));
		call("no identity, department", null, psf -> dao.findByDepartmentPayoffs(DEPARTMENT_B, null, psf));
		setUser(USER_A, STAFF_2);
		call("team member, no department", null, psf -> dao.findByDepartmentPayoffs(null, null, psf));
		call("team member, department", null, psf -> dao.findByDepartmentPayoffs(DEPARTMENT_B, null, psf));
		setUser(USER_B, STAFF_2);
		call("only as team member, department", null, psf -> dao.findByDepartmentPayoffs(DEPARTMENT_B, null, psf));
	}

	@Test
	public void identityLecturer() throws Exception {
		CourseDao dao = getDao(CourseDao.class);
		call("no identity, department", () -> dao.findByDepartmentCategoryInterval(DEPARTMENT_B, null, null, null));
		setUser(USER_A, STAFF_2);
		call("lecturer, department", () -> dao.findByDepartmentCategoryInterval(DEPARTMENT_A, null, null, null));
		setUser(USER_B, STAFF_2);
		call("only as lecturer, department", () -> dao.findByDepartmentCategoryInterval(DEPARTMENT_A, null, null, null));
	}

	@Test
	public void visibleId() throws Exception {
		DepartmentDao dao = getDao(DepartmentDao.class);
		call("all", () -> dao.findByVisibleId(null, null));
		call("visible", () -> dao.findByVisibleId(true, null));
		call("visible or id", () -> dao.findByVisibleId(true, DEPARTMENT_B));
		// applyVisibleIdCriterion needs a property named visible, bank accounts have "active" only:
		callFails("active or not, or id", RuntimeException.class, () -> getDao(BankAccountDao.class).findByProbandActiveId(PROBAND_ANNA, null, 1l));
		call("id", () -> dao.findByVisibleId(null, DEPARTMENT_B));
	}

	@Test
	public void events() throws Exception {
		TimelineEventDao dao = getDao(TimelineEventDao.class);
		call("from, to", () -> dao.findByTrialDepartmentMemberInterval(TRIAL_1, null, null, null, null, FROM, TO));
		call("notify", () -> dao.findByTrialDepartmentMemberInterval(TRIAL_1, null, null, true, null, FROM, Timestamp.valueOf("2026-06-30 00:00:00")));
		call("no notify", () -> dao.findByTrialDepartmentMemberInterval(TRIAL_1, null, null, false, null, FROM, TO));
		call("team member", () -> dao.findByTrialDepartmentMemberInterval(TRIAL_1, null, STAFF_2, null, null, FROM, TO));
	}

	// the newest password of a user, a month valid
	@Test
	public void expirations() throws Exception {
		PasswordDao dao = getDao(PasswordDao.class);
		Timestamp today = Timestamp.valueOf("2026-05-10 00:00:00");
		call("already passed too", null, psf -> dao.findExpiring(today, null, null, VariablePeriod.MONTH, null, null, true, psf));
		call("not passed yet", null, psf -> dao.findExpiring(today, null, null, VariablePeriod.MONTH, null, null, false, psf));
		call("notify", psf(0, 5, "id", true), psf -> dao.findExpiring(today, null, null, VariablePeriod.MONTH, null, true, true, psf));
		call("no notify", null, psf -> dao.findExpiring(today, null, null, VariablePeriod.MONTH, null, false, true, psf));
	}

	@Test
	public void autocompleteByTranslation() throws Exception {
		call("eCRF fields, title and section", () -> getDao(ECRFFieldDao.class).findAllSorted("pressure", null));
		call("eCRF fields, section", () -> getDao(ECRFFieldDao.class).findAllSorted("anamnesis", null));
		call("eCRF fields, limit", () -> getDao(ECRFFieldDao.class).findAllSorted("", 2));
		call("inquiries, no limit", () -> getDao(InquiryDao.class).findAllSorted("vital", -1));
		call("keys of eCRF fields", () -> getDao(ECRFFieldDao.class).findByL10nKeys(new TreeSet<String>(List.of("title 891", "section 2"))));
		// comments are bound as streams, so this finds its row only if the recorder leaves them readable:
		call("key of a comment", () -> getDao(ECRFFieldDao.class).findByL10nKeys(new TreeSet<String>(List.of("comment 891"))));
	}
}
