// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_STATUS_HIDDEN;

import org.phoenixctms.ctsms.domain.StaffStatusTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StaffStatusTypeDaoFinderTest extends FinderTestBase {

	private StaffStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StaffStatusTypeDao.class);
	}

	@Test
	public void findByVisibleId() throws Exception {
		call("all", () -> dao.findByVisibleId(null, null));
		call("visible", () -> dao.findByVisibleId(true, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleId(true, STAFF_STATUS_HIDDEN));
		call("id only", () -> dao.findByVisibleId(null, STAFF_STATUS_HIDDEN));
	}
}
