// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.GROUP_1A;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;

import org.phoenixctms.ctsms.domain.ProbandGroupDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandGroupDaoFinderTest extends FinderTestBase {

	private ProbandGroupDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandGroupDao.class);
	}

	@Test
	public void findProbandGroupsByTrial() throws Exception {
		call("all", () -> dao.findProbandGroups(null, null, null, null));
		call("trial, token infix", () -> dao.findProbandGroups(TRIAL_1, "a", null, null));
		call("trial, title infix, limit 1", () -> dao.findProbandGroups(TRIAL_1, null, "arm", 1));
		call("token or title infix", () -> dao.findProbandGroups(null, "c", "arm", null));
	}

	@Test
	public void findProbandGroupsByName() throws Exception {
		call("no infix", () -> dao.findProbandGroups(null, null));
		call("empty infix, limit 2", () -> dao.findProbandGroups("", 2));
		call("title", () -> dao.findProbandGroups("arm a", null));
		call("trial name", () -> dao.findProbandGroups("two", null));
		call("trial name and title", () -> dao.findProbandGroups("TRIAL-ONE - Arm", null));
		call("no limit", () -> dao.findProbandGroups("a", -1));
	}

	@Test
	public void findByProbandSorted() throws Exception {
		call("all", () -> dao.findByProbandSorted(null));
		call("proband in two trials", () -> dao.findByProbandSorted(PROBAND_ANNA));
	}

	@Test
	public void findByTrial() throws Exception {
		call("all, no page", null, psf -> dao.findByTrial(null, psf));
		call("trial, no page", null, psf -> dao.findByTrial(TRIAL_1, psf));
		call("trial, second page by title", psf(1, 1, "title", true), psf -> dao.findByTrial(TRIAL_1, psf));
		call("trial, filtered by proband alias", psf(null, null, "id", false, "probandListEntries.proband.personParticulars.alias", "p-"), psf -> dao.findByTrial(TRIAL_1, psf));
	}

	@Test
	public void findByTrialRandomize() throws Exception {
		call("all", () -> dao.findByTrialRandomize(null, null));
		call("trial, randomize", () -> dao.findByTrialRandomize(TRIAL_1, true));
		call("no randomize", () -> dao.findByTrialRandomize(null, false));
	}

	@Test
	public void findByTrialTitleToken() throws Exception {
		call("all", () -> dao.findByTrialTitleToken(null, null, null));
		call("trial, title, token", () -> dao.findByTrialTitleToken(TRIAL_1, "Arm A", "A"));
		call("title", () -> dao.findByTrialTitleToken(null, "Arm A", null));
		call("token", () -> dao.findByTrialTitleToken(null, null, "B"));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("trial", () -> dao.getCount(TRIAL_1));
	}

	@Test
	public void load() throws Exception {
		call("group", () -> dao.load(GROUP_1A));
	}
}
