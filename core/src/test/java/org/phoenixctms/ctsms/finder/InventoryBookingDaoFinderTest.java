// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_RENEWAL;
import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_WITH_LECTURER;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_CATEGORY_DEVICE;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_CATEGORY_ROOM;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_ROOM;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;

import java.sql.Timestamp;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.phoenixctms.ctsms.domain.InventoryBookingDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InventoryBookingDaoFinderTest extends FinderTestBase {

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-13 09:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-06-17 09:00:00");
	private InventoryBookingDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InventoryBookingDao.class);
	}

	private static Set<String> calendars(String... names) {
		return new TreeSet<String>(List.of(names));
	}

	private void callAppointments(String name, Set<String> calendars, Boolean probandAppointment, Boolean relevantForProband, Boolean courseAppointment, Boolean relevantForCourse,
			Boolean trialAppointment, Boolean relevantForTrial) throws Exception {
		call(name, () -> dao.findByAppointmentDepartmentsCalendarInterval(null, null, null, calendars, null, null, probandAppointment, relevantForProband, courseAppointment,
				relevantForCourse, trialAppointment, relevantForTrial));
	}

	@Test
	public void findByAppointmentDepartmentsCalendarInterval() throws Exception {
		callAppointments("all", null, null, null, null, null, null, null);
		callAppointments("two calendars", calendars("courses", "visits"), null, null, null, null, null, null);
		callAppointments("no calendars", calendars(), null, null, null, null, null, null);
		callAppointments("empty calendar", calendars(""), null, null, null, null, null, null);
		callAppointments("proband, relevant", null, true, true, null, null, null, null);
		callAppointments("no proband, not relevant", null, false, false, null, null, null, null);
		callAppointments("course, relevant", null, null, null, true, true, null, null);
		callAppointments("trial, relevant", null, null, null, null, null, true, true);
		callAppointments("proband and trial", null, true, null, null, null, true, null);
		callFails("relevant for courses, not for trials", RuntimeException.class, () -> dao.findByAppointmentDepartmentsCalendarInterval(null, null, null, null, null, null, null, null, null, true,
				null, false));
		call("department of the proband, interval",
				() -> dao.findByAppointmentDepartmentsCalendarInterval(DEPARTMENT_A, null, null, null, FROM, TO, null, null, null, null, null, null));
		call("department of the course", () -> dao.findByAppointmentDepartmentsCalendarInterval(null, DEPARTMENT_B, null, null, null, null, null, null, null, null, null, null));
		call("department of the trial", () -> dao.findByAppointmentDepartmentsCalendarInterval(null, null, DEPARTMENT_B, null, null, null, null, null, null, null, null, null));
		// the trial of the user is of department A, as the course:
		setUser(USER_A, STAFF_2);
		call("department of the course, or lecturer", () -> dao.findByAppointmentDepartmentsCalendarInterval(null, DEPARTMENT_B, null, null, null, null, null, null, true, null, null, null));
		call("department of the trial, or team member", () -> dao.findByAppointmentDepartmentsCalendarInterval(null, null, DEPARTMENT_B, null, null, null, null, null, null, null, true, null));
		setUser(USER_B, STAFF_2);
		call("only as lecturer", () -> dao.findByAppointmentDepartmentsCalendarInterval(null, DEPARTMENT_B, null, null, null, null, null, null, true, null, null, null));
		call("only as team member", () -> dao.findByAppointmentDepartmentsCalendarInterval(null, null, DEPARTMENT_B, null, null, null, null, null, null, null, true, null));
	}

	@Test
	public void findByCourse() throws Exception {
		call("all, second page by start", psf(2, 2, "start", true), psf -> dao.findByCourse(null, psf));
		call("course", null, psf -> dao.findByCourse(COURSE_WITH_LECTURER, psf));
	}

	@Test
	public void findByCourseCalendarInterval() throws Exception {
		call("all", () -> dao.findByCourseCalendarInterval(null, null, null, null, null));
		call("course, calendar", () -> dao.findByCourseCalendarInterval(COURSE_WITH_LECTURER, "COURSES", null, null, true));
		call("calendar, interval, not relevant", () -> dao.findByCourseCalendarInterval(null, "courses", FROM, null, false));
	}

	@Test
	public void findByCourseParticipantDepartmentCategoryInterval() throws Exception {
		call("all", () -> dao.findByCourseParticipantDepartmentCategoryInterval(null, null, null, null, null, null));
		call("relevant, interval", () -> dao.findByCourseParticipantDepartmentCategoryInterval(null, null, null, FROM, TO, true));
		call("participant", () -> dao.findByCourseParticipantDepartmentCategoryInterval(STAFF_2, null, null, null, null, null));
		call("participant, category, relevant", () -> dao.findByCourseParticipantDepartmentCategoryInterval(STAFF_2, null, 802l, FROM, TO, true));
		call("category", () -> dao.findByCourseParticipantDepartmentCategoryInterval(null, null, 802l, null, null, null));
		call("department", () -> dao.findByCourseParticipantDepartmentCategoryInterval(null, DEPARTMENT_A, null, null, null, null));
		call("participant, department, category", () -> dao.findByCourseParticipantDepartmentCategoryInterval(STAFF_2, DEPARTMENT_A, 802l, FROM, TO, true));
		setUser(USER_A, STAFF_2);
		call("department, or lecturer", () -> dao.findByCourseParticipantDepartmentCategoryInterval(null, DEPARTMENT_B, null, null, null, null));
		setUser(USER_B, STAFF_2);
		call("only as lecturer", () -> dao.findByCourseParticipantDepartmentCategoryInterval(null, DEPARTMENT_B, null, null, null, null));
	}

	@Test
	public void findByCourseSorted() throws Exception {
		call("all", () -> dao.findByCourseSorted(null, null, false));
		call("relevant, sorted", () -> dao.findByCourseSorted(null, true, true));
		call("course, not relevant", () -> dao.findByCourseSorted(COURSE_B, false, true));
	}

	@Test
	public void findByDepartmentCategoryInventoryOnBehalfOfProbandCourseTrialCalendarInterval() throws Exception {
		call("all", () -> dao.findByDepartmentCategoryInventoryOnBehalfOfProbandCourseTrialCalendarInterval(null, null, null, null, null, null, null, null, null, null));
		call("department, interval", () -> dao.findByDepartmentCategoryInventoryOnBehalfOfProbandCourseTrialCalendarInterval(DEPARTMENT_A, null, null, null, null, null, null, null, FROM,
				TO));
		call("category", () -> dao.findByDepartmentCategoryInventoryOnBehalfOfProbandCourseTrialCalendarInterval(null, INVENTORY_CATEGORY_DEVICE, null, null, null, null, null, null, null,
				null));
		call("department, category, inventory", () -> dao.findByDepartmentCategoryInventoryOnBehalfOfProbandCourseTrialCalendarInterval(DEPARTMENT_A, INVENTORY_CATEGORY_ROOM,
				INVENTORY_ROOM, null, null, null, null, null, null, null));
		call("person, proband, trial", () -> dao.findByDepartmentCategoryInventoryOnBehalfOfProbandCourseTrialCalendarInterval(null, null, null, STAFF_1, PROBAND_ANNA, null, TRIAL_1, null,
				null, null));
		call("course", () -> dao.findByDepartmentCategoryInventoryOnBehalfOfProbandCourseTrialCalendarInterval(null, null, null, null, null, COURSE_B, null, null, null, null));
		call("two calendars", () -> dao.findByDepartmentCategoryInventoryOnBehalfOfProbandCourseTrialCalendarInterval(null, null, null, null, null, null, null,
				calendars("courses", "trials"), null, null));
		call("no calendars", () -> dao.findByDepartmentCategoryInventoryOnBehalfOfProbandCourseTrialCalendarInterval(null, null, INVENTORY_1, null, null, null, null, calendars(), null, null));
	}

	@Test
	public void findByInventory() throws Exception {
		call("all, filtered by calendar", psf(null, null, "start", false, "calendar", "visits"), psf -> dao.findByInventory(null, psf));
		call("inventory, second page by start", psf(2, 2, "start", true), psf -> dao.findByInventory(INVENTORY_ROOM, psf));
	}

	@Test
	public void findByInventoryCalendarInterval() throws Exception {
		call("all", () -> dao.findByInventoryCalendarInterval(null, null, null, null));
		call("inventory, calendar, interval", () -> dao.findByInventoryCalendarInterval(INVENTORY_ROOM, "Visits", FROM, TO));
	}

	@Test
	public void findByOnBehalfOf() throws Exception {
		call("all", null, psf -> dao.findByOnBehalfOf(null, psf));
		call("person, second page by start", psf(2, 2, "start", false), psf -> dao.findByOnBehalfOf(STAFF_2, psf));
	}

	@Test
	public void findByProband() throws Exception {
		call("all, first page by proband", psf(0, 2, "proband.id", true), psf -> dao.findByProband(null, psf));
		call("proband", null, psf -> dao.findByProband(PROBAND_ANNA, psf));
	}

	@Test
	public void findByProbandCalendarInterval() throws Exception {
		call("all", () -> dao.findByProbandCalendarInterval(null, null, null, null, null));
		call("proband, calendar, relevant", () -> dao.findByProbandCalendarInterval(PROBAND_BERTA, "visits", null, null, true));
		call("interval, not relevant", () -> dao.findByProbandCalendarInterval(null, null, FROM, TO, false));
	}

	@Test
	public void findByProbandTrial() throws Exception {
		call("all", () -> dao.findByProbandTrial(null, null, null, null, false));
		call("proband, relevant for probands, sorted", () -> dao.findByProbandTrial(PROBAND_ANNA, null, true, null, true));
		call("trial, not relevant for trials, sorted", () -> dao.findByProbandTrial(null, TRIAL_2, null, false, true));
		call("relevant for both, sorted", () -> dao.findByProbandTrial(null, null, true, true, true));
	}

	@Test
	public void findByTrial() throws Exception {
		call("all", null, psf -> dao.findByTrial(null, psf));
		call("trial, second page by start", psf(1, 1, "start", false), psf -> dao.findByTrial(TRIAL_1, psf));
	}

	@Test
	public void findByTrialCalendarInterval() throws Exception {
		call("all", () -> dao.findByTrialCalendarInterval(null, null, null, null, null));
		call("trial, calendar, relevant", () -> dao.findByTrialCalendarInterval(TRIAL_1, "trials", null, null, true));
		call("interval, not relevant", () -> dao.findByTrialCalendarInterval(null, null, FROM, TO, false));
	}

	@Test
	public void findByTrialDepartmentInterval() throws Exception {
		call("all", () -> dao.findByTrialDepartmentInterval(null, null, null, null, null));
		call("trial, interval, relevant", () -> dao.findByTrialDepartmentInterval(TRIAL_1, null, null, FROM, true));
		// the department is not looked at then:
		call("trial, other department", () -> dao.findByTrialDepartmentInterval(TRIAL_1, DEPARTMENT_B, null, null, null));
		call("department, not relevant", () -> dao.findByTrialDepartmentInterval(null, DEPARTMENT_B, null, null, false));
		setUser(USER_A, STAFF_2);
		call("department, or team member", () -> dao.findByTrialDepartmentInterval(null, DEPARTMENT_B, null, null, null));
	}

	@Test
	public void findCalendars() throws Exception {
		call("all", () -> dao.findCalendars(null, null, null, null, null, null, null));
		call("prefix", () -> dao.findCalendars(null, null, null, null, null, "VISITS", null));
		call("department, limit 2", () -> dao.findCalendars(DEPARTMENT_A, null, null, null, null, null, 2));
		call("inventory", () -> dao.findCalendars(null, INVENTORY_1, null, null, null, null, null));
		call("proband, trial", () -> dao.findCalendars(null, null, PROBAND_ANNA_B, null, TRIAL_2, null, null));
		call("course", () -> dao.findCalendars(null, null, null, COURSE_RENEWAL, null, null, null));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null, null));
		call("inventory, person", () -> dao.getCount(INVENTORY_ROOM, null, null, null, STAFF_2));
		call("proband, trial", () -> dao.getCount(null, PROBAND_ANNA, TRIAL_1, null, null));
		call("course", () -> dao.getCount(null, null, null, COURSE_B, null));
	}

	@Test
	public void getCourseIntervalCount() throws Exception {
		call("all", () -> dao.getCourseIntervalCount(null, null, null, null));
		call("course, relevant", () -> dao.getCourseIntervalCount(COURSE_WITH_LECTURER, FROM, TO, true));
	}
}
