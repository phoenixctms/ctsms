// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_3;

import org.phoenixctms.ctsms.domain.ECRFChartDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ECRFChartDaoFinderTest extends FinderTestBase {

	private ECRFChartDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ECRFChartDao.class);
	}

	@Test
	public void findByTrial() throws Exception {
		call("all, two at the same position", () -> dao.findByTrial(null));
		call("trial", () -> dao.findByTrial(TRIAL_1));
	}

	@Test
	public void findMaxPosition() throws Exception {
		call("all", () -> dao.findMaxPosition(null));
		call("trial", () -> dao.findMaxPosition(TRIAL_1));
		call("trial without charts", () -> dao.findMaxPosition(TRIAL_3));
	}
}
