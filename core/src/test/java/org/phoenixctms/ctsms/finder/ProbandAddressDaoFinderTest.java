// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CARL;

import org.phoenixctms.ctsms.domain.ProbandAddressDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandAddressDaoFinderTest extends FinderTestBase {

	private ProbandAddressDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandAddressDao.class);
	}

	@Test
	public void findByProband() throws Exception {
		call("all, second page by id", psf(1, 1, "id", false), psf -> dao.findByProband(null, null, null, null, psf));
		call("proband", null, psf -> dao.findByProband(PROBAND_BERTA, null, null, null, psf));
		call("delivery", null, psf -> dao.findByProband(null, true, null, null, psf));
		call("proband, delivery, not afnus", null, psf -> dao.findByProband(PROBAND_BERTA, true, false, null, psf));
		call("wire transfer", null, psf -> dao.findByProband(null, null, null, true, psf));
	}

	@Test
	public void findByProbandWireTransfer() throws Exception {
		call("proband", () -> dao.findByProbandWireTransfer(PROBAND_BERTA));
		call("proband without one", () -> dao.findByProbandWireTransfer(PROBAND_CARL));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null));
		call("proband, delivery", () -> dao.getCount(PROBAND_BERTA, true, null, null));
		call("afnus, no wire transfer", () -> dao.getCount(null, null, true, false));
	}
}
