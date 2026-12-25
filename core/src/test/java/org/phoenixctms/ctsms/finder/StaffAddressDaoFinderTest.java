// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;

import org.phoenixctms.ctsms.domain.StaffAddressDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StaffAddressDaoFinderTest extends FinderTestBase {

	private StaffAddressDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StaffAddressDao.class);
	}

	@Test
	public void findByStaff() throws Exception {
		call("all, second page by id", psf(1, 1, "id", false), psf -> dao.findByStaff(null, null, null, null, psf));
		call("person", null, psf -> dao.findByStaff(STAFF_1, null, null, null, psf));
		call("cv", null, psf -> dao.findByStaff(null, true, null, null, psf));
		call("person, delivery, not afnus", null, psf -> dao.findByStaff(STAFF_1, null, true, false, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null));
		call("person, delivery", () -> dao.getCount(STAFF_1, null, true, null));
		call("not cv, afnus", () -> dao.getCount(null, false, null, true));
	}
}
