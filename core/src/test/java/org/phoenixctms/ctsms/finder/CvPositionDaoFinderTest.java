// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.CV_SECTION;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_ORGANISATION;

import org.phoenixctms.ctsms.domain.CvPositionDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CvPositionDaoFinderTest extends FinderTestBase {

	private CvPositionDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CvPositionDao.class);
	}

	@Test
	public void findByInstitution() throws Exception {
		call("all, second page by title", psf(2, 2, "title", true), psf -> dao.findByInstitution(null, psf));
		call("institution", null, psf -> dao.findByInstitution(STAFF_ORGANISATION, psf));
	}

	@Test
	public void findByStaffSection() throws Exception {
		call("all, first page by title", psf(0, 3, "title", false), psf -> dao.findByStaffSection(null, null, null, psf));
		call("person", null, psf -> dao.findByStaffSection(STAFF_1, null, null, psf));
		call("section", null, psf -> dao.findByStaffSection(null, CV_SECTION, null, psf));
		call("person, section, not shown", null, psf -> dao.findByStaffSection(STAFF_1, CV_SECTION, false, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null));
		call("person, section, shown", () -> dao.getCount(STAFF_1, CV_SECTION, true));
	}
}
