// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_STATUS_VERIFIED;
import static org.phoenixctms.ctsms.finder.FinderDataset.GROUP_1A;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_ANNA_TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_BLINDED_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_REX;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_2;

import org.phoenixctms.ctsms.domain.ECRFDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ECRFDaoFinderTest extends FinderTestBase {

	private ECRFDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ECRFDao.class);
	}

	@Test
	public void findByMaxRevision() throws Exception {
		call("numbers", () -> dao.findByMaxRevision(TRIAL_2, "baseline", "%"));
		call("pattern", () -> dao.findByMaxRevision(TRIAL_2, "baseline", "2%"));
		call("none", () -> dao.findByMaxRevision(TRIAL_1, "screening", "%"));
	}

	// the eCRFs with their visits and repeat indexes
	@Test
	public void findByListEntryActiveDoneValidatedReviewVerifiedSorted() throws Exception {
		call("list entry with group, sorted", null,
				psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, null, null, null, null, null, null, null, true, psf));
		call("list entry with group, active, first page by name", psf(0, 3, "name", true),
				psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, true, null, null, null, null, null, null, false, psf));
		call("list entry without group, active, sorted", psf(null, null, null, true),
				psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_BLINDED_1, true, null, null, null, null, null, null, true, psf));
		call("inactive eCRF with status", psf(null, null, "name", false),
				psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_REX, true, null, null, null, null, null, null, false, psf));
		call("no sort field", psf(null, null, null, true),
				psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, true, null, null, null, null, null, null, false, psf));
		call("filtered by visit", psf(0, 2, "visits.title", true, "visits.title", "V"),
				psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, true, null, null, null, null, null, null, false, psf));
		call("filtered by group", psf(null, null, "name", true, "groups.id", "402"),
				psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, true, null, null, null, null, null, null, false, psf));
		call("no page, not sorted",
				() -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, true, null, null, null, null, null, null, false, null));
		call("same name, sorted", null,
				psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA_TRIAL_2, null, null, null, null, null, null, null, true, psf));
		call("status", null,
				psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, null, ECRF_STATUS_VERIFIED, null, null, null, null, null, true, psf));
		call("value lockdown", null, psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, null, null, true, null, null, null, null, true, psf));
		call("not done", null, psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, null, null, null, false, null, null, null, true, psf));
		call("validated", null, psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, null, null, null, null, true, null, null, true, psf));
		call("not in review", null, psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, null, null, null, null, null, false, null, true, psf));
		call("verified", null, psf -> dao.findByListEntryActiveDoneValidatedReviewVerifiedSorted(LIST_ENTRY_ANNA, null, null, null, null, null, null, true, true, psf));
	}

	@Test
	public void findByTrialActiveSorted() throws Exception {
		call("all", null, psf -> dao.findByTrialActiveSorted(null, null, false, psf));
		call("trial, sorted", null, psf -> dao.findByTrialActiveSorted(TRIAL_1, null, true, psf));
		call("trial, active, second page, sorted", psf(1, 2, null, false), psf -> dao.findByTrialActiveSorted(TRIAL_1, true, true, psf));
		call("trial, same name, sorted", null, psf -> dao.findByTrialActiveSorted(TRIAL_2, null, true, psf));
		call("trial, same name, second page, sorted", psf(1, 1, null, true), psf -> dao.findByTrialActiveSorted(TRIAL_2, null, true, psf));
		call("trial, filtered by visit", psf(null, null, "id", false, "visits.token", "V2"), psf -> dao.findByTrialActiveSorted(TRIAL_1, null, false, psf));
	}

	@Test
	public void findByTrialGroupVisitActiveSorted() throws Exception {
		call("all", null, psf -> dao.findByTrialGroupVisitActiveSorted(null, null, null, null, false, psf));
		call("trial, group, sorted", null, psf -> dao.findByTrialGroupVisitActiveSorted(TRIAL_1, GROUP_1A, null, null, true, psf));
		call("trial, visit, active, sorted", psf(0, 2, null, false), psf -> dao.findByTrialGroupVisitActiveSorted(TRIAL_1, null, VISIT_1, true, true, psf));
		call("trial, same name, first page, sorted", psf(0, 2, null, true), psf -> dao.findByTrialGroupVisitActiveSorted(TRIAL_2, null, null, null, true, psf));
		call("group, visit, by id", psf(null, null, "id", false), psf -> dao.findByTrialGroupVisitActiveSorted(TRIAL_1, GROUP_1A, VISIT_2, null, false, psf));
	}

	@Test
	public void findCollidingTrialNameRevision() throws Exception {
		call("no revision", () -> dao.findCollidingTrialNameRevision(null, null, null));
		call("trial, name, revision", () -> dao.findCollidingTrialNameRevision(TRIAL_2, "baseline", "2"));
		call("trial, name, no revision", () -> dao.findCollidingTrialNameRevision(TRIAL_2, "baseline", ""));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null));
		call("trial, group", () -> dao.getCount(TRIAL_1, GROUP_1A, null, null));
		call("trial, visit, active", () -> dao.getCount(TRIAL_1, null, VISIT_2, true));
		call("trial, group, visit, inactive", () -> dao.getCount(TRIAL_1, GROUP_1A, VISIT_1, false));
	}

	@Test
	public void findEcrfs() throws Exception {
		call("all", () -> dao.findEcrfs(null, null, null));
		call("trial, empty infix, limit 2", () -> dao.findEcrfs(TRIAL_1, "", 2));
		call("name or title", () -> dao.findEcrfs(TRIAL_1, "MEDI", null));
		call("revision", () -> dao.findEcrfs(null, "10", null));
		call("trial name", () -> dao.findEcrfs(null, "two", null));
		call("trial name, name and revision", () -> dao.findEcrfs(null, "TRIAL-ONE - events (1.0)", null));
		call("trial name and name without revision", () -> dao.findEcrfs(null, "one - screening", null));
	}
}
