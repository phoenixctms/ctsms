// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;

import org.phoenixctms.ctsms.domain.StaffTagValueDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StaffTagValueDaoFinderTest extends FinderTestBase {

	private StaffTagValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StaffTagValueDao.class);
	}

	@Test
	public void findByStaff() throws Exception {
		call("all, second page by value", psf(1, 2, "value", true), psf -> dao.findByStaff(null, psf));
		call("person", null, psf -> dao.findByStaff(STAFF_1, psf));
	}

	@Test
	public void findByStaffExcelTrainingRecordSorted() throws Exception {
		call("person", () -> dao.findByStaffExcelTrainingRecordSorted(STAFF_1, null, null));
		call("person, in Excel", () -> dao.findByStaffExcelTrainingRecordSorted(STAFF_1, true, null));
		call("person, not in the training record", () -> dao.findByStaffExcelTrainingRecordSorted(STAFF_1, null, false));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("person", () -> dao.getCount(STAFF_1));
	}
}
