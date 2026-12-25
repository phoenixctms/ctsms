// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.BANK_ACCOUNT_INACTIVE;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CARL;

import org.phoenixctms.ctsms.domain.BankAccountDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class BankAccountDaoFinderTest extends FinderTestBase {

	private BankAccountDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(BankAccountDao.class);
	}

	@Test
	public void findByProband() throws Exception {
		call("all, first page by id", psf(0, 2, "id", false), psf -> dao.findByProband(null, null, null, psf));
		call("proband", null, psf -> dao.findByProband(PROBAND_CARL, null, null, psf));
		call("not available", null, psf -> dao.findByProband(null, true, null, psf));
		call("active", null, psf -> dao.findByProband(null, null, true, psf));
		call("available, not active", null, psf -> dao.findByProband(null, false, false, psf));
	}

	@Test
	public void findByProbandActiveId() throws Exception {
		call("all", () -> dao.findByProbandActiveId(null, null, null));
		call("proband, active", () -> dao.findByProbandActiveId(PROBAND_CARL, true, null));
		call("proband, active, or the id of one that is not", () -> dao.findByProbandActiveId(PROBAND_CARL, true, BANK_ACCOUNT_INACTIVE));
		call("proband, id only", () -> dao.findByProbandActiveId(PROBAND_CARL, null, BANK_ACCOUNT_INACTIVE));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("proband", () -> dao.getCount(PROBAND_CARL));
	}
}
