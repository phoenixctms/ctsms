// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.LECTURER_COMPETENCE_VISIBLE;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;

import org.phoenixctms.ctsms.domain.LecturerDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class LecturerDaoFinderTest extends FinderTestBase {

	private LecturerDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(LecturerDao.class);
	}

	@Test
	public void findByCourseStaffCompetence() throws Exception {
		call("all, second page by id", psf(1, 1, "id", true), psf -> dao.findByCourseStaffCompetence(null, null, null, psf));
		call("course", null, psf -> dao.findByCourseStaffCompetence(COURSE_B, null, null, psf));
		call("person", null, psf -> dao.findByCourseStaffCompetence(null, STAFF_2, null, psf));
		call("course, competence", null, psf -> dao.findByCourseStaffCompetence(COURSE_B, null, LECTURER_COMPETENCE_VISIBLE, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null));
		call("course", () -> dao.getCount(COURSE_B, null, null));
		call("person, competence", () -> dao.getCount(null, STAFF_2, LECTURER_COMPETENCE_VISIBLE));
	}
}
