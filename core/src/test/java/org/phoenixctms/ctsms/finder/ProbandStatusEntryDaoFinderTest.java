// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CATEGORY_DELETE;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CATEGORY_KEEP;

import java.sql.Timestamp;

import org.phoenixctms.ctsms.domain.ProbandStatusEntryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandStatusEntryDaoFinderTest extends FinderTestBase {

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-12 12:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-06-14 12:00:00");
	private ProbandStatusEntryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandStatusEntryDao.class);
	}

	@Test
	public void findByDepartmentCategoryInterval() throws Exception {
		call("all", () -> dao.findByDepartmentCategoryInterval(null, null, null, null, null, null, null));
		call("department, interval", () -> dao.findByDepartmentCategoryInterval(DEPARTMENT_A, null, FROM, TO, null, null, null));
		call("department, category", () -> dao.findByDepartmentCategoryInterval(DEPARTMENT_A, PROBAND_CATEGORY_KEEP, null, null, null, null, null));
		// the category is not looked at without a department:
		call("category", () -> dao.findByDepartmentCategoryInterval(null, PROBAND_CATEGORY_KEEP, null, null, null, null, null));
		call("active", () -> dao.findByDepartmentCategoryInterval(null, null, null, null, true, null, null));
		call("not active, availability not hidden", () -> dao.findByDepartmentCategoryInterval(null, null, null, null, false, null, false));
		// probands have no such property:
		callFails("available", RuntimeException.class, () -> dao.findByDepartmentCategoryInterval(null, null, null, null, null, true, null));
		call("availability hidden", () -> dao.findByDepartmentCategoryInterval(null, null, null, null, null, null, true));
	}

	@Test
	public void findByProband() throws Exception {
		call("all, second page by start", psf(2, 2, "start", true), psf -> dao.findByProband(null, psf));
		call("proband", null, psf -> dao.findByProband(PROBAND_ANNA, psf));
	}

	@Test
	public void findByProbandInterval() throws Exception {
		call("all", () -> dao.findByProbandInterval(null, null, null, null, null));
		call("proband, interval, not active", () -> dao.findByProbandInterval(PROBAND_ANNA, FROM, TO, false, null));
		call("availability hidden", () -> dao.findByProbandInterval(null, FROM, null, null, true));
		call("active, availability not hidden", () -> dao.findByProbandInterval(null, null, null, true, false));
	}

	@Test
	public void findProbandStatus() throws Exception {
		call("all", null, psf -> dao.findProbandStatus(NOW, null, null, null, null, null, psf));
		call("proband", null, psf -> dao.findProbandStatus(NOW, PROBAND_ANNA, null, null, null, null, psf));
		call("department, category, not active", null, psf -> dao.findProbandStatus(NOW, null, DEPARTMENT_A, PROBAND_CATEGORY_DELETE, false, null, psf));
		call("availability not hidden, second page by start", psf(1, 2, "start", false), psf -> dao.findProbandStatus(NOW, null, null, null, null, false, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("proband", () -> dao.getCount(PROBAND_ANNA));
	}
}
