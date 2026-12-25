// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;

import org.phoenixctms.ctsms.domain.ProbandTagValueDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandTagValueDaoFinderTest extends FinderTestBase {

	private ProbandTagValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandTagValueDao.class);
	}

	@Test
	public void findByProband() throws Exception {
		call("all, second page by id", psf(1, 1, "id", false), psf -> dao.findByProband(null, psf));
		call("proband", null, psf -> dao.findByProband(PROBAND_BERTA, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("proband", () -> dao.getCount(PROBAND_BERTA));
	}
}
