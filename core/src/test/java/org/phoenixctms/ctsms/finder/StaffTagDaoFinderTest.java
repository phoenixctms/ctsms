// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_TAG_HIDDEN;

import org.phoenixctms.ctsms.domain.StaffTagDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StaffTagDaoFinderTest extends FinderTestBase {

	private StaffTagDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StaffTagDao.class);
	}

	@Test
	public void findByPersonOrganisationIdExcelTrainingRecord() throws Exception {
		call("all", () -> dao.findByPersonOrganisationIdExcelTrainingRecord(null, null, null, null, null));
		call("person", () -> dao.findByPersonOrganisationIdExcelTrainingRecord(true, null, null, null, null));
		call("person, or the id of another one", () -> dao.findByPersonOrganisationIdExcelTrainingRecord(true, null, STAFF_TAG_HIDDEN, null, null));
		call("organisation", () -> dao.findByPersonOrganisationIdExcelTrainingRecord(null, true, null, null, null));
		call("organisation, or the id of another one", () -> dao.findByPersonOrganisationIdExcelTrainingRecord(null, true, STAFF_TAG_HIDDEN, null, null));
		call("in Excel, not in the training record", () -> dao.findByPersonOrganisationIdExcelTrainingRecord(null, null, null, true, false));
	}
}
