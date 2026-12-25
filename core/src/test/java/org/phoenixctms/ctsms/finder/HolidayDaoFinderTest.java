// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.HolidayDao;
import org.phoenixctms.ctsms.enumeration.HolidayBaseDate;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class HolidayDaoFinderTest extends FinderTestBase {

	private HolidayDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(HolidayDao.class);
	}

	@Test
	public void findByBaseHolidayActive() throws Exception {
		call("all", () -> dao.findByBaseHolidayActive(null, null, null));
		call("base", () -> dao.findByBaseHolidayActive(HolidayBaseDate.EASTER_DATE, null, null));
		call("no holiday", () -> dao.findByBaseHolidayActive(null, false, null));
		call("base, holiday, active", () -> dao.findByBaseHolidayActive(HolidayBaseDate.EASTER_DATE, true, true));
	}
}
