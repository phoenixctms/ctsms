// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;

import org.phoenixctms.ctsms.domain.TrialTagValueDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TrialTagValueDaoFinderTest extends FinderTestBase {

	private TrialTagValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TrialTagValueDao.class);
	}

	@Test
	public void findByTrial() throws Exception {
		call("all, second page by value", psf(1, 2, "value", true), psf -> dao.findByTrial(null, psf));
		call("trial", null, psf -> dao.findByTrial(TRIAL_1, psf));
	}

	@Test
	public void findByTrialExcelPayoffsSorted() throws Exception {
		call("trial", () -> dao.findByTrialExcelPayoffsSorted(TRIAL_1, null, null));
		call("trial, in Excel", () -> dao.findByTrialExcelPayoffsSorted(TRIAL_1, true, null));
		call("trial, payoffs", () -> dao.findByTrialExcelPayoffsSorted(TRIAL_1, null, true));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null));
		call("trial", () -> dao.getCount(TRIAL_1, null, null));
		// payoffs before Excel, unlike in the finder:
		call("payoffs", () -> dao.getCount(null, true, null));
		call("in Excel", () -> dao.getCount(null, null, true));
		call("payoffs, not in Excel", () -> dao.getCount(null, true, false));
	}
}
