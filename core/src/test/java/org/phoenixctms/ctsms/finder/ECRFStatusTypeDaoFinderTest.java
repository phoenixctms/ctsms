// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_STATUS_DONE;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_STATUS_VERIFIED;

import org.phoenixctms.ctsms.domain.ECRFStatusTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ECRFStatusTypeDaoFinderTest extends FinderTestBase {

	private ECRFStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ECRFStatusTypeDao.class);
	}

	@Test
	public void findInitialStates() throws Exception {
		call("all", () -> dao.findInitialStates());
	}

	@Test
	public void findTransitions() throws Exception {
		call("three, itself among them", () -> dao.findTransitions(ECRF_STATUS_VERIFIED));
		call("none", () -> dao.findTransitions(ECRF_STATUS_DONE));
		call("unknown id", () -> dao.findTransitions(1l));
	}
}
