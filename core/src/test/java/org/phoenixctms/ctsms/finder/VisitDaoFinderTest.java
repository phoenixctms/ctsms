// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_EVENTS;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_SCREENING;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;

import org.phoenixctms.ctsms.domain.VisitDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class VisitDaoFinderTest extends FinderTestBase {

	private VisitDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(VisitDao.class);
	}

	@Test
	public void findByEcrfStatusEntry() throws Exception {
		call("all", () -> dao.findByEcrfStatusEntry(null));
		call("eCRF", () -> dao.findByEcrfStatusEntry(ECRF_EVENTS));
		call("eCRF without visit", () -> dao.findByEcrfStatusEntry(ECRF_SCREENING));
	}

	@Test
	public void findByTrial() throws Exception {
		call("all", null, psf -> dao.findByTrial(null, psf));
		call("trial", null, psf -> dao.findByTrial(TRIAL_1, psf));
		call("trial, second page by token", psf(1, 1, "token", true), psf -> dao.findByTrial(TRIAL_1, psf));
		call("filtered by type", psf(null, null, "id", false, "type.travel", "true"), psf -> dao.findByTrial(null, psf));
	}

	@Test
	public void findByTrialTitleToken() throws Exception {
		call("all", () -> dao.findByTrialTitleToken(null, null, null));
		call("trial, title, token", () -> dao.findByTrialTitleToken(TRIAL_1, "travel visit", "X3"));
		call("title", () -> dao.findByTrialTitleToken(null, "travel visit", null));
		call("token", () -> dao.findByTrialTitleToken(null, null, "V1"));
	}

	@Test
	public void findVisitsByTrial() throws Exception {
		call("all", () -> dao.findVisits(null, null, null, null));
		call("trial, token infix", () -> dao.findVisits(TRIAL_1, "w", null, null));
		call("trial, title infix, limit 1", () -> dao.findVisits(TRIAL_1, null, "visit", 1));
		call("token or title infix", () -> dao.findVisits(null, "1", "travel", null));
	}

	@Test
	public void findVisitsByName() throws Exception {
		call("no infix", () -> dao.findVisits(null, null));
		call("empty infix, limit 2", () -> dao.findVisits("", 2));
		call("token", () -> dao.findVisits("v2", null));
		call("title", () -> dao.findVisits("travel", null));
		call("trial name", () -> dao.findVisits("two", null));
		call("unique name", () -> dao.findVisits("trial-one - TRAVEL", null));
	}

	@Test
	public void findByInquiries() throws Exception {
		call("all", () -> dao.findByInquiries(null, null, null));
		call("trial, active", () -> dao.findByInquiries(TRIAL_1, true, null));
		call("trial, inactive", () -> dao.findByInquiries(TRIAL_1, false, null));
		call("active on signup", () -> dao.findByInquiries(null, null, true));
		call("trial, not on signup", () -> dao.findByInquiries(TRIAL_1, null, false));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("trial", () -> dao.getCount(TRIAL_1));
	}
}
