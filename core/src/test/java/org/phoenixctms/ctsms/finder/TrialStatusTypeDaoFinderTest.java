// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_STATUS_INITIAL;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_STATUS_LOCKDOWN;

import org.phoenixctms.ctsms.domain.TrialStatusTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TrialStatusTypeDaoFinderTest extends FinderTestBase {

	private TrialStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TrialStatusTypeDao.class);
	}

	@Test
	public void findInitialStates() throws Exception {
		call("two", () -> dao.findInitialStates());
	}

	@Test
	public void findTransitions() throws Exception {
		call("three, itself among them", () -> dao.findTransitions(TRIAL_STATUS_INITIAL));
		call("none", () -> dao.findTransitions(TRIAL_STATUS_LOCKDOWN));
		call("unknown id", () -> dao.findTransitions(1l));
	}
}
