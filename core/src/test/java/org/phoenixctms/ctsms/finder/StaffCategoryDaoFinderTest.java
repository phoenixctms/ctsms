// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_CATEGORY;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_CATEGORY_ORGANISATION;

import org.phoenixctms.ctsms.domain.StaffCategoryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StaffCategoryDaoFinderTest extends FinderTestBase {

	private StaffCategoryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StaffCategoryDao.class);
	}

	@Test
	public void findByPersonOrganisationId() throws Exception {
		call("all", () -> dao.findByPersonOrganisationId(null, null, null));
		call("person", () -> dao.findByPersonOrganisationId(true, null, null));
		call("person, or the id of another one", () -> dao.findByPersonOrganisationId(true, null, STAFF_CATEGORY_ORGANISATION));
		call("organisation", () -> dao.findByPersonOrganisationId(null, true, null));
		call("organisation, or the id of another one", () -> dao.findByPersonOrganisationId(null, true, STAFF_CATEGORY));
		call("person and organisation", () -> dao.findByPersonOrganisationId(true, true, null));
		// not used without the other arguments:
		call("id only", () -> dao.findByPersonOrganisationId(null, null, STAFF_CATEGORY));
	}
}
