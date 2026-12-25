// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.AnnouncementDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AnnouncementDaoFinderTest extends FinderTestBase {

	private AnnouncementDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(AnnouncementDao.class);
	}

	@Test
	public void getAnnouncement() throws Exception {
		// the last visible one, of two at the same time the one with the higher id:
		call("last visible", () -> dao.getAnnouncement());
	}
}
