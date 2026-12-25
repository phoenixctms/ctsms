// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_INTEGER;
import static org.phoenixctms.ctsms.finder.FinderDataset.JOB_TYPE_TRIAL_DAILY;
import static org.phoenixctms.ctsms.finder.FinderDataset.JOB_TYPE_TRIAL_MONTHLY;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.getCriteriaId;

import org.phoenixctms.ctsms.domain.JobDao;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class JobDaoFinderTest extends FinderTestBase {

	private JobDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(JobDao.class);
	}

	@Test
	public void findByType() throws Exception {
		call("all", () -> dao.findByType(null, null, null));
		call("type", () -> dao.findByType(null, null, JOB_TYPE_TRIAL_DAILY));
		call("trial", () -> dao.findByType(JobModule.TRIAL_JOB, TRIAL_2, null));
		call("trial, type", () -> dao.findByType(JobModule.TRIAL_JOB, TRIAL_2, JOB_TYPE_TRIAL_MONTHLY));
	}

	@Test
	public void findJobs() throws Exception {
		call("all", null, psf -> dao.findJobs(null, null, psf));
		call("module", null, psf -> dao.findJobs(JobModule.TRIAL_JOB, null, psf));
		call("trial, second page by file name", psf(1, 1, "fileName", true), psf -> dao.findJobs(JobModule.TRIAL_JOB, TRIAL_2, psf));
		call("trial, filtered by type", psf(null, null, "fileName", true, "type.daily", "true"), psf -> dao.findJobs(JobModule.TRIAL_JOB, TRIAL_2, psf));
		call("proband", null, psf -> dao.findJobs(JobModule.PROBAND_JOB, PROBAND_ANNA, psf));
		call("input field", null, psf -> dao.findJobs(JobModule.INPUT_FIELD_JOB, FIELD_INTEGER, psf));
		call("department", null, psf -> dao.findJobs(JobModule.DEPARTMENT_JOB, DEPARTMENT_A, psf));
		call("criteria", null, psf -> dao.findJobs(JobModule.PROBAND_CRITERIA_JOB, getCriteriaId(DBModule.PROBAND_DB), psf));
	}

	@Test
	public void findPending() throws Exception {
		call("all", () -> dao.findPending(null, null, null, null, null));
		call("department", () -> dao.findPending(DEPARTMENT_A, null, null, null, null));
		call("frequent", () -> dao.findPending(null, true, null, null, null));
		call("department, daily", () -> dao.findPending(DEPARTMENT_B, null, true, null, null));
		call("weekly", () -> dao.findPending(null, null, null, true, null));
		call("monthly", () -> dao.findPending(null, null, null, null, true));
		call("on demand", () -> dao.findPending(null, false, false, false, false));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null));
		call("trial", () -> dao.getCount(JobModule.TRIAL_JOB, TRIAL_2));
		call("module", () -> dao.getCount(JobModule.TRIAL_JOB, null));
	}
}
