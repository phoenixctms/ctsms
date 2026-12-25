// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.JOB_TYPE_HIDDEN;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;

import org.phoenixctms.ctsms.domain.JobTypeDao;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class JobTypeDaoFinderTest extends FinderTestBase {

	private JobTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(JobTypeDao.class);
	}

	@Test
	public void findByModuleTrialVisibleId() throws Exception {
		call("all", () -> dao.findByModuleTrialVisibleId(null, null, null, null));
		call("module", () -> dao.findByModuleTrialVisibleId(JobModule.TRIAL_JOB, null, null, null));
		// also the types for all trials:
		call("module, trial", () -> dao.findByModuleTrialVisibleId(JobModule.TRIAL_JOB, TRIAL_2, null, null));
		call("trial without a type of its own", () -> dao.findByModuleTrialVisibleId(null, TRIAL_1, null, null));
		call("visible, or the id of a hidden one", () -> dao.findByModuleTrialVisibleId(null, null, true, JOB_TYPE_HIDDEN));
	}
}
