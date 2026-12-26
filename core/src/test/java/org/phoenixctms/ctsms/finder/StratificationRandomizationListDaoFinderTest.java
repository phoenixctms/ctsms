// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.SEX_FEMALE;
import static org.phoenixctms.ctsms.finder.FinderDataset.SITE_NORTH;
import static org.phoenixctms.ctsms.finder.FinderDataset.SITE_SOUTH;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;

import java.util.Set;

import org.phoenixctms.ctsms.domain.StratificationRandomizationListDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StratificationRandomizationListDaoFinderTest extends FinderTestBase {

	private StratificationRandomizationListDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StratificationRandomizationListDao.class);
	}

	@Test
	public void findByTrial() throws Exception {
		call("all, second page by id", psf(1, 1, "id", false), psf -> dao.findByTrial(null, psf));
		call("trial", null, psf -> dao.findByTrial(TRIAL_2, psf));
		call("filtered by selection set value", psf(0, 5, "id", true, "selectionSetValues.value", "x female"), psf -> dao.findByTrial(TRIAL_2, psf));
	}

	@Test
	public void findByTrialTagValues() throws Exception {
		call("trial, one value", () -> dao.findByTrialTagValues(TRIAL_2, Set.of(SEX_FEMALE)));
		call("two values", () -> dao.findByTrialTagValues(null, Set.of(SEX_FEMALE, SITE_NORTH)));
		// the list has a further value, so it does not match:
		call("trial, one of the two values of a list", () -> dao.findByTrialTagValues(TRIAL_1, Set.of(SITE_NORTH)));
		call("trial, value of another list", () -> dao.findByTrialTagValues(TRIAL_1, Set.of(SEX_FEMALE, SITE_SOUTH)));
		call("trial, no values", () -> dao.findByTrialTagValues(TRIAL_2, Set.of()));
		call("null", () -> dao.findByTrialTagValues(null, null));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("trial", () -> dao.getCount(TRIAL_2));
	}
}
