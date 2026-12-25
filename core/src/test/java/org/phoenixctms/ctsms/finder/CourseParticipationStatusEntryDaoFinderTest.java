// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_CATEGORY_EXPIRING;
import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_EXPIRING_RENEWED;
import static org.phoenixctms.ctsms.finder.FinderDataset.CV_SECTION;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.PARTICIPATION_PASSED;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_CATEGORY_EXTERNAL;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRAINING_RECORD_SECTION;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;

import java.util.Set;

import org.phoenixctms.ctsms.domain.CourseParticipationStatusEntryDao;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CourseParticipationStatusEntryDaoFinderTest extends FinderTestBase {

	private CourseParticipationStatusEntryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CourseParticipationStatusEntryDao.class);
	}

	@Test
	public void findByCourseSorted() throws Exception {
		call("course", () -> dao.findByCourseSorted(COURSE_EXPIRING_RENEWED));
		call("all", () -> dao.findByCourseSorted(null).size());
	}

	@Test
	public void findByStaffCourseRelevantForCourseAppointments() throws Exception {
		call("all", () -> dao.findByStaffCourseRelevantForCourseAppointments(null, null, null));
		call("person, relevant", () -> dao.findByStaffCourseRelevantForCourseAppointments(STAFF_2, null, true));
		call("course, not relevant", () -> dao.findByStaffCourseRelevantForCourseAppointments(null, COURSE_EXPIRING_RENEWED, false));
	}

	@Test
	public void findByStaffCourseStatus() throws Exception {
		call("all, first page by id", psf(0, 2, "id", false), psf -> dao.findByStaffCourseStatus(null, null, null, psf));
		call("person, second page by course", psf(1, 1, "course.name", true), psf -> dao.findByStaffCourseStatus(STAFF_2, null, null, psf));
		call("course, status", null, psf -> dao.findByStaffCourseStatus(null, COURSE_EXPIRING_RENEWED, PARTICIPATION_PASSED, psf));
	}

	@Test
	public void findByStaffCvSection() throws Exception {
		call("all", null, psf -> dao.findByStaffCvSection(null, null, null, null, null, psf));
		call("person, section, shown", null, psf -> dao.findByStaffCvSection(STAFF_1, CV_SECTION, true, null, null, psf));
		call("passed, shown by default", null, psf -> dao.findByStaffCvSection(null, null, null, true, true, psf));
		call("not passed, not shown by default, second page by course", psf(1, 1, "course.name", true), psf -> dao.findByStaffCvSection(STAFF_1, null, null, false, false, psf));
	}

	@Test
	public void findByStaffTrialsTrainingRecordSection() throws Exception {
		call("all", null, psf -> dao.findByStaffTrialsTrainingRecordSection(null, null, null, null, null, null, psf));
		call("person, section, shown", null, psf -> dao.findByStaffTrialsTrainingRecordSection(STAFF_1, null, TRAINING_RECORD_SECTION, true, null, null, psf));
		call("two trials", null, psf -> dao.findByStaffTrialsTrainingRecordSection(null, Set.of(TRIAL_1, TRIAL_2), null, null, null, null, psf));
		call("no trials, passed, shown by default", null, psf -> dao.findByStaffTrialsTrainingRecordSection(null, Set.of(), null, null, true, true, psf));
		call("person, not shown by default, second page by course", psf(1, 1, "course.name", false),
				psf -> dao.findByStaffTrialsTrainingRecordSection(STAFF_1, null, null, null, null, false, psf));
	}

	@Test
	public void findExpiring() throws Exception {
		// not the one of a person who took the renewal, and not the cancelled one:
		call("not passed yet", null, psf -> dao.findExpiring(NOW, null, null, null, null, null, null, VariablePeriod.MONTH, null, false, psf));
		call("already passed too", null, psf -> dao.findExpiring(NOW, null, null, null, null, null, null, VariablePeriod.MONTH, null, true, psf));
		call("person", null, psf -> dao.findExpiring(NOW, null, null, null, null, STAFF_2, null, VariablePeriod.MONTH, null, true, psf));
		call("employee, department of the person", null, psf -> dao.findExpiring(NOW, null, null, DEPARTMENT_B, null, null, true, VariablePeriod.MONTH, null, true, psf));
		call("category of the person", null, psf -> dao.findExpiring(NOW, null, null, null, STAFF_CATEGORY_EXTERNAL, null, null, VariablePeriod.EXPLICIT, 30l, true, psf));
		call("department and category of the course, second page by id", psf(1, 1, "id", false),
				psf -> dao.findExpiring(NOW, DEPARTMENT_A, COURSE_CATEGORY_EXPIRING, null, null, null, null, VariablePeriod.MONTH, null, true, psf));
	}

	@Test
	public void getStaffCourseStatusCount() throws Exception {
		call("all", () -> dao.getStaffCourseStatusCount(null, null, null));
		call("person, course, status", () -> dao.getStaffCourseStatusCount(STAFF_2, COURSE_EXPIRING_RENEWED, PARTICIPATION_PASSED));
	}
}
