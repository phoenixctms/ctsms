// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_CATEGORY_EXTERNAL;

import java.sql.Timestamp;

import org.phoenixctms.ctsms.domain.StaffStatusEntryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StaffStatusEntryDaoFinderTest extends FinderTestBase {

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-12 12:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-06-14 12:00:00");
	private StaffStatusEntryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StaffStatusEntryDao.class);
	}

	@Test
	public void findByDepartmentCategoryInterval() throws Exception {
		call("all", () -> dao.findByDepartmentCategoryInterval(null, null, null, null, null, null, null, null));
		call("department, interval", () -> dao.findByDepartmentCategoryInterval(DEPARTMENT_B, null, FROM, TO, null, null, null, null));
		call("category", () -> dao.findByDepartmentCategoryInterval(null, STAFF_CATEGORY_EXTERNAL, null, null, null, null, null, null));
		call("allocatable, active", () -> dao.findByDepartmentCategoryInterval(null, null, FROM, TO, true, null, true, null));
		call("employee, availability hidden", () -> dao.findByDepartmentCategoryInterval(null, null, null, null, null, true, null, true));
		call("department, category, no employee, not allocatable, not active, availability not hidden",
				() -> dao.findByDepartmentCategoryInterval(DEPARTMENT_B, STAFF_CATEGORY_EXTERNAL, FROM, null, false, false, false, false));
	}

	@Test
	public void findByStaff() throws Exception {
		call("all, first page by id", psf(0, 3, "id", false), psf -> dao.findByStaff(null, psf));
		call("person, second page by start", psf(1, 1, "start", true), psf -> dao.findByStaff(STAFF_2, psf));
	}

	@Test
	public void findByStaffInterval() throws Exception {
		call("all", () -> dao.findByStaffInterval(null, null, null, null, null, null, null));
		call("person, interval, not active", () -> dao.findByStaffInterval(STAFF_2, FROM, TO, false, null, null, null));
		call("availability hidden, employee", () -> dao.findByStaffInterval(null, null, null, null, true, null, true));
		call("allocatable", () -> dao.findByStaffInterval(null, FROM, TO, null, null, true, null));
		call("active, availability not hidden, no employee, not allocatable", () -> dao.findByStaffInterval(null, null, null, true, false, false, false));
	}

	@Test
	public void findStaffStatus() throws Exception {
		call("all", null, psf -> dao.findStaffStatus(NOW, null, null, null, null, null, null, psf));
		call("person, department", null, psf -> dao.findStaffStatus(NOW, STAFF_2, DEPARTMENT_B, null, null, null, null, psf));
		call("category, no employee, active", null, psf -> dao.findStaffStatus(NOW, null, null, STAFF_CATEGORY_EXTERNAL, true, false, null, psf));
		call("availability not hidden, second page by id", psf(1, 1, "id", false), psf -> dao.findStaffStatus(NOW, null, DEPARTMENT_B, null, null, null, false, psf));
		// the joins of the arguments are the ones of the sort and the filter:
		call("department, sorted by category, filtered by type", psf(null, null, "staff.category.id", true, "type.staffActive", "false"),
				psf -> dao.findStaffStatus(NOW, null, DEPARTMENT_B, null, false, null, null, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("person", () -> dao.getCount(STAFF_2));
	}
}
