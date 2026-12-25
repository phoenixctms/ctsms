// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;

import org.phoenixctms.ctsms.domain.ProbandContactDetailValueDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandContactDetailValueDaoFinderTest extends FinderTestBase {

	private ProbandContactDetailValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandContactDetailValueDao.class);
	}

	@Test
	public void findByProband() throws Exception {
		call("all, second page by id", psf(2, 2, "id", false), psf -> dao.findByProband(null, null, null, null, null, psf));
		call("proband, notify", null, psf -> dao.findByProband(PROBAND_BERTA, true, null, null, null, psf));
		call("not available", null, psf -> dao.findByProband(null, null, true, null, null, psf));
		call("e-mail", null, psf -> dao.findByProband(null, null, null, true, null, psf));
		call("phone, by type", psf(null, null, "id", false, "type.phone", "true"), psf -> dao.findByProband(null, null, null, null, true, psf));
		call("e-mail and phone, none", null, psf -> dao.findByProband(null, null, null, true, true, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null, null));
		call("proband, available, notify, e-mail", () -> dao.getCount(PROBAND_BERTA, true, false, true, null));
		call("phone", () -> dao.getCount(null, null, null, null, true));
	}
}
