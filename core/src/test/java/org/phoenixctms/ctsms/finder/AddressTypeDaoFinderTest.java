// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ADDRESS_TYPE_HOME;
import static org.phoenixctms.ctsms.finder.FinderDataset.ADDRESS_TYPE_STABLE;

import org.phoenixctms.ctsms.domain.AddressTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AddressTypeDaoFinderTest extends FinderTestBase {

	private AddressTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(AddressTypeDao.class);
	}

	@Test
	public void findByStaffProbandAnimalId() throws Exception {
		call("all", () -> dao.findByStaffProbandAnimalId(null, null, null, null));
		call("staff", () -> dao.findByStaffProbandAnimalId(true, null, null, null));
		call("staff, or the id of one for animals", () -> dao.findByStaffProbandAnimalId(true, null, null, ADDRESS_TYPE_STABLE));
		call("proband", () -> dao.findByStaffProbandAnimalId(null, true, null, null));
		call("proband, or the id of one for animals", () -> dao.findByStaffProbandAnimalId(null, true, null, ADDRESS_TYPE_STABLE));
		call("animal", () -> dao.findByStaffProbandAnimalId(null, null, true, null));
		call("animal, or the id of one for staff", () -> dao.findByStaffProbandAnimalId(null, null, true, ADDRESS_TYPE_HOME));
		call("staff, not proband", () -> dao.findByStaffProbandAnimalId(true, false, null, null));
		call("id only, ignored", () -> dao.findByStaffProbandAnimalId(null, null, null, ADDRESS_TYPE_STABLE));
	}
}
