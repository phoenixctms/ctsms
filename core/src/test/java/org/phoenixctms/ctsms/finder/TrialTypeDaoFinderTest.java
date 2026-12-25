// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_TYPE_HIDDEN;

import org.phoenixctms.ctsms.domain.TrialTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TrialTypeDaoFinderTest extends FinderTestBase {

	private TrialTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TrialTypeDao.class);
	}

	@Test
	public void findByVisibleId() throws Exception {
		call("all", () -> dao.findByVisibleId(null, null));
		call("visible", () -> dao.findByVisibleId(true, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleId(true, TRIAL_TYPE_HIDDEN));
		call("id only", () -> dao.findByVisibleId(null, TRIAL_TYPE_HIDDEN));
	}
}
