// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;

import org.phoenixctms.ctsms.domain.StaffContactDetailValueDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StaffContactDetailValueDaoFinderTest extends FinderTestBase {

	private StaffContactDetailValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StaffContactDetailValueDao.class);
	}

	@Test
	public void findByStaff() throws Exception {
		call("all, second page by id", psf(2, 2, "id", false), psf -> dao.findByStaff(null, null, null, null, null, psf));
		call("person, notify", null, psf -> dao.findByStaff(STAFF_1, true, null, null, null, psf));
		call("not available", null, psf -> dao.findByStaff(null, null, true, null, null, psf));
		call("e-mail", null, psf -> dao.findByStaff(null, null, null, true, null, psf));
		call("phone, filtered by type", psf(0, 5, "id", true, "type.email", "false"), psf -> dao.findByStaff(null, null, null, null, true, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null, null));
		call("person, notify", () -> dao.getCount(STAFF_1, true, null, null, null));
		call("available, e-mail", () -> dao.getCount(null, null, false, true, null));
		call("phone", () -> dao.getCount(null, null, null, null, true));
	}
}
