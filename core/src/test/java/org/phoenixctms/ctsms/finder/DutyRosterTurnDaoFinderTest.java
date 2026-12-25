// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_CATEGORY;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_CATEGORY_EXTERNAL;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_STATUS_IGNORED;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;

import java.sql.Timestamp;
import java.util.List;
import java.util.TreeSet;

import org.phoenixctms.ctsms.domain.DutyRosterTurnDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class DutyRosterTurnDaoFinderTest extends FinderTestBase {

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-12 12:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-06-14 12:00:00");
	private DutyRosterTurnDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(DutyRosterTurnDao.class);
	}

	@Test
	public void findByDepartmentCategoryCalendarInterval() throws Exception {
		call("all", () -> dao.findByDepartmentCategoryCalendarInterval(null, null, null, null, null, null));
		// the turns without a person too:
		call("department, interval", () -> dao.findByDepartmentCategoryCalendarInterval(DEPARTMENT_B, null, null, null, FROM, TO));
		call("category", () -> dao.findByDepartmentCategoryCalendarInterval(null, STAFF_CATEGORY_EXTERNAL, null, null, null, null));
		call("not allocatable, calendar", () -> dao.findByDepartmentCategoryCalendarInterval(null, null, false, "WARD", null, null));
		call("department, category, allocatable", () -> dao.findByDepartmentCategoryCalendarInterval(DEPARTMENT_A, STAFF_CATEGORY, true, null, FROM, TO));
	}

	@Test
	public void findByDepartmentStatusStaffTrialCalendarInterval() throws Exception {
		call("all", () -> dao.findByDepartmentStatusStaffTrialCalendarInterval(null, null, null, false, null, null, null, null));
		// the turns without a trial too:
		call("department, interval", () -> dao.findByDepartmentStatusStaffTrialCalendarInterval(DEPARTMENT_B, null, null, false, null, null, FROM, null));
		call("status", () -> dao.findByDepartmentStatusStaffTrialCalendarInterval(null, TRIAL_STATUS_IGNORED, null, false, null, null, null, null));
		call("trial, two calendars", () -> dao.findByDepartmentStatusStaffTrialCalendarInterval(null, null, null, false, TRIAL_1, new TreeSet<String>(List.of("free", "ward")), null, null));
		call("department, status, trial, no calendars",
				() -> dao.findByDepartmentStatusStaffTrialCalendarInterval(DEPARTMENT_B, 301l, null, false, TRIAL_2, new TreeSet<String>(), null, null));
		call("person", () -> dao.findByDepartmentStatusStaffTrialCalendarInterval(null, null, STAFF_2, false, null, null, null, null));
		call("person, or unassigned", () -> dao.findByDepartmentStatusStaffTrialCalendarInterval(null, null, STAFF_2, true, null, null, null, null));
		setUser(USER_A, STAFF_1);
		call("department, or team member", () -> dao.findByDepartmentStatusStaffTrialCalendarInterval(DEPARTMENT_B, null, null, false, null, null, null, null));
		setUser(USER_B, STAFF_1);
		call("only as team member", () -> dao.findByDepartmentStatusStaffTrialCalendarInterval(DEPARTMENT_B, null, null, false, null, null, null, null));
	}

	@Test
	public void findByStaff() throws Exception {
		call("all, first page by title", psf(0, 2, "title", true, "calendar", "study"), psf -> dao.findByStaff(null, psf));
		call("person, second page by start", psf(1, 1, "start", true), psf -> dao.findByStaff(STAFF_2, psf));
	}

	@Test
	public void findByStaffTrialCalendarInterval() throws Exception {
		call("all", () -> dao.findByStaffTrialCalendarInterval(null, null, null, null, null));
		call("person, trial", () -> dao.findByStaffTrialCalendarInterval(STAFF_2, TRIAL_1, null, null, null));
		call("calendar, interval", () -> dao.findByStaffTrialCalendarInterval(null, null, "ward", FROM, TO));
	}

	@Test
	public void findByTrial() throws Exception {
		call("all, last page by id", psf(12, 4, "id", true), psf -> dao.findByTrial(null, psf));
		call("trial", null, psf -> dao.findByTrial(TRIAL_1, psf));
	}

	@Test
	public void findCalendars() throws Exception {
		call("all", () -> dao.findCalendars(null, null, null, null, null));
		call("prefix, limit 1", () -> dao.findCalendars(null, null, null, "WARD", 1));
		call("trial", () -> dao.findCalendars(null, null, TRIAL_1, null, null));
		call("department", () -> dao.findCalendars(DEPARTMENT_B, null, null, null, null));
		call("department, trial, person", () -> dao.findCalendars(DEPARTMENT_B, STAFF_2, TRIAL_2, null, null));
	}

	@Test
	public void findTitles() throws Exception {
		call("all", () -> dao.findTitles(null, null, null, null, null));
		call("infix, limit 2", () -> dao.findTitles(null, null, null, "SHIFT", 2));
		call("trial", () -> dao.findTitles(null, null, TRIAL_1, null, null));
		call("department", () -> dao.findTitles(DEPARTMENT_B, null, null, null, null));
		call("department, trial, person", () -> dao.findTitles(DEPARTMENT_B, STAFF_2, TRIAL_2, null, null));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null));
		call("person, trial", () -> dao.getCount(STAFF_2, TRIAL_1));
	}
}
