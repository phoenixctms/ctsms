// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.CRITERIA_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.ENTRY_OTHER_MODULE;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_INTEGER;
import static org.phoenixctms.ctsms.finder.FinderDataset.INPUT_FIELD_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.MASS_MAIL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.MASS_MAIL_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.MESSAGE_WITHOUT_MODULE;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_3;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_MESSAGES;
import static org.phoenixctms.ctsms.finder.FinderDataset.getCriteriaId;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.vo.JournalActivityCountVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class JournalEntryDaoFinderTest extends FinderTestBase {

	private JournalEntryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(JournalEntryDao.class);
	}

	private interface EntityModuleCall {

		void call(String name, JournalModule module, Long id, long firstMessageId) throws Exception;
	}

	/**
	 * Each module of the journal with one of its records.
	 */
	private static void forEachModule(EntityModuleCall call) throws Exception {
		call.call("inventory", JournalModule.INVENTORY_JOURNAL, INVENTORY_1, INVENTORY_MESSAGES);
		call.call("staff", JournalModule.STAFF_JOURNAL, STAFF_1, STAFF_MESSAGES);
		call.call("course", JournalModule.COURSE_JOURNAL, COURSE_1, COURSE_MESSAGES);
		call.call("user", JournalModule.USER_JOURNAL, USER_A, USER_MESSAGES);
		call.call("trial", JournalModule.TRIAL_JOURNAL, TRIAL_3, TRIAL_MESSAGES);
		call.call("proband", JournalModule.PROBAND_JOURNAL, PROBAND_ANNA, PROBAND_MESSAGES);
		call.call("criteria", JournalModule.CRITERIA_JOURNAL, getCriteriaId(DBModule.TRIAL_DB), CRITERIA_MESSAGES);
		call.call("input field", JournalModule.INPUT_FIELD_JOURNAL, FIELD_INTEGER, INPUT_FIELD_MESSAGES);
		call.call("mass mail", JournalModule.MASS_MAIL_JOURNAL, MASS_MAIL_1, MASS_MAIL_MESSAGES);
		call.call("department", JournalModule.DEPARTMENT_JOURNAL, DEPARTMENT_A, DEPARTMENT_MESSAGES);
	}

	@Test
	public void findActivity() throws Exception {
		call("all, last page by id", psf(44, 10, "id", true), psf -> dao.findActivity(null, null, null, null, false, psf));
		call("user, recent", null, psf -> dao.findActivity(null, USER_B, null, null, true, psf));
		forEachModule((name, module, id, messageId) -> {
			call(name + ", department", null, psf -> dao.findActivity(module, null, DBModule.TRIAL_DB, DEPARTMENT_B, false, psf));
			call(name + ", no department", null, psf -> dao.findActivity(module, null, null, null, true, psf));
		});
		call("trial, second page by id, filtered by code", psf(1, 1, "id", false, "systemMessageCode", "record"),
				psf -> dao.findActivity(JournalModule.TRIAL_JOURNAL, null, null, null, false, psf));
		call("module without records", null, psf -> dao.findActivity(JournalModule.ECRF_JOURNAL, null, null, DEPARTMENT_A, false, psf));
	}

	@Test
	public void findEcrfJournal() throws Exception {
		call("trial", () -> dao.findEcrfJournal(TRIAL_1, null));
		call("trial, system messages", () -> dao.findEcrfJournal(TRIAL_1, true));
		call("trial, entries of users", () -> dao.findEcrfJournal(TRIAL_1, false));
		call("trial without eCRFs", () -> dao.findEcrfJournal(TRIAL_3, null));
	}

	@Test
	public void findJournal() throws Exception {
		call("all, second page by id", psf(10, 10, "id", true), psf -> dao.findJournal(null, null, false, psf));
		forEachModule((name, module, id, messageId) -> {
			call(name, null, psf -> dao.findJournal(module, id, true, psf));
			call(name + ", all records", null, psf -> dao.findJournal(module, null, false, psf));
		});
		call("module without records", null, psf -> dao.findJournal(JournalModule.ECRF_JOURNAL, 1l, false, psf));
		call("trial, sorted by category", psf(null, null, "category.id", true, "title", "entry 1"), psf -> dao.findJournal(JournalModule.TRIAL_JOURNAL, TRIAL_1, false, psf));
	}

	@Test
	public void findJournalUsers() throws Exception {
		call("all", () -> dao.findJournalUsers(null, null, false));
		call("trial", () -> dao.findJournalUsers(JournalModule.TRIAL_JOURNAL, TRIAL_3, false));
		call("trial, recent", () -> dao.findJournalUsers(JournalModule.TRIAL_JOURNAL, TRIAL_3, true));
		call("entry without user", () -> dao.findJournalUsers(JournalModule.PROBAND_JOURNAL, PROBAND_BERTA, false));
	}

	@Test
	public void findRecent() throws Exception {
		forEachModule((name, module, id, messageId) -> {
			call(name + ", department", null, psf -> dao.findRecent(module, null, DBModule.TRIAL_DB, DEPARTMENT_A, false, psf));
			call(name + ", user, recent", null, psf -> dao.findRecent(module, USER_B, null, null, true, psf));
		});
		call("trial, second page by id", psf(1, 1, "id", false), psf -> dao.findRecent(JournalModule.TRIAL_JOURNAL, null, null, null, false, psf));
		// the last entry of the whole journal:
		call("module without records", null, psf -> dao.findRecent(JournalModule.ECRF_JOURNAL, null, null, null, false, psf));
	}

	@Test
	public void findRecentMax() throws Exception {
		forEachModule((name, module, id, messageId) -> {
			call(name + ", department, no maximum", () -> dao.findRecent(module, null, DBModule.TRIAL_DB, DEPARTMENT_A, -1, false));
			call(name + ", user, recent, maximum 2", () -> dao.findRecent(module, USER_B, null, null, 2, true));
		});
		call("trial, maximum 1", () -> dao.findRecent(JournalModule.TRIAL_JOURNAL, null, null, null, 1, false));
		call("trial, maximum 3", () -> dao.findRecent(JournalModule.TRIAL_JOURNAL, null, null, null, 3, false));
		call("trial, maximum 0", () -> dao.findRecent(JournalModule.TRIAL_JOURNAL, null, null, null, 0, false));
		callFails("module without records", NullPointerException.class, () -> dao.findRecent(JournalModule.ECRF_JOURNAL, null, null, null, 2, false));
	}

	@Test
	public void findSystemMessages() throws Exception {
		call("all, second page by id", psf(5, 5, "id", true), psf -> dao.findSystemMessages(null, null, "record_created", psf));
		call("user, logon", null, psf -> dao.findSystemMessages(JournalModule.USER_JOURNAL, USER_A, SystemMessageCodes.SUCCESSFUL_LOGON, psf));
		call("module", null, psf -> dao.findSystemMessages(JournalModule.PROBAND_JOURNAL, null, "record_created", psf));
	}

	@Test
	public void getActivityCount() throws Exception {
		call("all", () -> dao.getActivityCount(null, null, null, null, false));
		call("user, recent", () -> dao.getActivityCount(null, USER_B, null, null, true));
		forEachModule((name, module, id, messageId) -> {
			call(name + ", department", () -> dao.getActivityCount(module, null, DBModule.TRIAL_DB, DEPARTMENT_B, false));
			call(name + ", no department", () -> dao.getActivityCount(module, null, null, null, true));
		});
		call("module without records", () -> dao.getActivityCount(JournalModule.ECRF_JOURNAL, null, null, DEPARTMENT_A, false));
	}

	@Test
	public void getActivityCountOfEntry() throws Exception {
		forEachModule((name, module, id, messageId) -> call(name, () -> dao.getActivityCount(messageId, false)));
		call("trial, recent", () -> dao.getActivityCount(TRIAL_MESSAGES, true));
		call("entry of a user", () -> dao.getActivityCount(871l, false));
		call("message without module", () -> dao.getActivityCount(MESSAGE_WITHOUT_MODULE, false));
		call("module without records", () -> dao.getActivityCount(ENTRY_OTHER_MODULE, false));
	}

	private List<Object[]> getActivityCounts(Long departmentId, Long userId, Timestamp from, Timestamp to) throws Exception {
		ArrayList<Object[]> result = new ArrayList<Object[]>();
		for (JournalActivityCountVO count : dao.getActivityCounts(departmentId, userId, from, to)) {
			result.add(new Object[] { count.getDay(), count.getHour(), count.getModule() != null ? count.getModule().name() : null, count.getCount(), count.getLogonCount() });
		}
		return result;
	}

	@Test
	public void getActivityCounts() throws Exception {
		call("all", () -> getActivityCounts(null, null, null, null));
		call("user, from, to", () -> getActivityCounts(null, USER_A, Timestamp.valueOf("2020-02-01 10:00:00"), Timestamp.valueOf("2099-01-01 12:00:00")));
		call("department, from", () -> getActivityCounts(DEPARTMENT_B, null, Timestamp.valueOf("2099-01-01 00:00:00"), null));
		// but not the one written without a user:
		call("department, entries of a proband", () -> getActivityCounts(DEPARTMENT_A, null, Timestamp.valueOf("2099-01-01 18:00:00"), null));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null));
		forEachModule((name, module, id, messageId) -> call(name, () -> dao.getCount(module, id)));
		call("all probands", () -> dao.getCount(JournalModule.PROBAND_JOURNAL, null));
	}

	@Test
	public void getCountSafe() throws Exception {
		call("all, limit exceeded", () -> dao.getCountSafe(null, null, 10));
		call("proband", () -> dao.getCountSafe(JournalModule.PROBAND_JOURNAL, PROBAND_ANNA, null));
	}
}
