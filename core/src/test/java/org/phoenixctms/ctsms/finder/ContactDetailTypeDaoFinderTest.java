// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.CONTACT_DETAIL_TYPE_CHIP;
import static org.phoenixctms.ctsms.finder.FinderDataset.CONTACT_DETAIL_TYPE_PHONE;

import org.phoenixctms.ctsms.domain.ContactDetailTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ContactDetailTypeDaoFinderTest extends FinderTestBase {

	private ContactDetailTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ContactDetailTypeDao.class);
	}

	@Test
	public void findByStaffProbandAnimalId() throws Exception {
		call("all", () -> dao.findByStaffProbandAnimalId(null, null, null, null));
		call("staff", () -> dao.findByStaffProbandAnimalId(true, null, null, null));
		call("staff, or the id of one for animals", () -> dao.findByStaffProbandAnimalId(true, null, null, CONTACT_DETAIL_TYPE_CHIP));
		call("proband", () -> dao.findByStaffProbandAnimalId(null, true, null, null));
		call("proband, or the id of one for animals", () -> dao.findByStaffProbandAnimalId(null, true, null, CONTACT_DETAIL_TYPE_CHIP));
		call("animal", () -> dao.findByStaffProbandAnimalId(null, null, true, null));
		call("animal, or the id of one for staff", () -> dao.findByStaffProbandAnimalId(null, null, true, CONTACT_DETAIL_TYPE_PHONE));
		call("staff, not proband", () -> dao.findByStaffProbandAnimalId(true, false, null, null));
		call("id only, ignored", () -> dao.findByStaffProbandAnimalId(null, null, null, CONTACT_DETAIL_TYPE_CHIP));
	}
}
