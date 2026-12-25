// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;

import org.phoenixctms.ctsms.domain.RandomizationListCodeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class RandomizationListCodeDaoFinderTest extends FinderTestBase {

	private RandomizationListCodeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(RandomizationListCodeDao.class);
	}

	@Test
	public void findByTrialBroken() throws Exception {
		call("all, second page by id", psf(1, 2, "id", true), psf -> dao.findByTrialBroken(null, null, psf));
		// also the codes of the randomization lists of the trial:
		call("trial", null, psf -> dao.findByTrialBroken(TRIAL_2, null, psf));
		call("trial without codes", null, psf -> dao.findByTrialBroken(TRIAL_1, null, psf));
		call("trial, broken, first page by id", psf(0, 1, "id", false), psf -> dao.findByTrialBroken(TRIAL_2, true, psf));
	}

	@Test
	public void findByTrialRandomizationListCode() throws Exception {
		call("code", () -> dao.findByTrialRandomizationListCode(null, null, "R-001"));
		call("trial", () -> dao.findByTrialRandomizationListCode(TRIAL_2, null, "R-001"));
		call("randomization list", () -> dao.findByTrialRandomizationListCode(null, 4511l, "R-001"));
		call("unknown code", () -> dao.findByTrialRandomizationListCode(TRIAL_2, null, "R"));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null));
		// without the codes of the randomization lists of the trial:
		call("trial", () -> dao.getCount(TRIAL_2, null, null));
		call("randomization list, not broken", () -> dao.getCount(null, 4511l, false));
	}
}
