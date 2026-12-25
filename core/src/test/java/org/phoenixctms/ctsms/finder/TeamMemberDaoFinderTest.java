// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TEAM_MEMBER_ROLE_HIDDEN;
import static org.phoenixctms.ctsms.finder.FinderDataset.TEAM_MEMBER_ROLE_VISIBLE;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;

import org.phoenixctms.ctsms.domain.TeamMemberDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TeamMemberDaoFinderTest extends FinderTestBase {

	private TeamMemberDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TeamMemberDao.class);
	}

	@Test
	public void findByTrialStaffRole() throws Exception {
		call("all, second page by id", psf(2, 3, "id", false), psf -> dao.findByTrialStaffRole(null, null, null, null, psf));
		call("trial, person", null, psf -> dao.findByTrialStaffRole(TRIAL_1, STAFF_1, null, null, psf));
		call("role", null, psf -> dao.findByTrialStaffRole(null, null, TEAM_MEMBER_ROLE_HIDDEN, null, psf));
		call("allocatable, filtered by person", psf(0, 5, "id", true, "staff.id", Long.toString(STAFF_1)), psf -> dao.findByTrialStaffRole(null, null, null, true, psf));
		call("trial, not allocatable", null, psf -> dao.findByTrialStaffRole(TRIAL_1, null, null, false, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null));
		call("trial, person", () -> dao.getCount(TRIAL_1, STAFF_1, null, null));
		call("role, not allocatable", () -> dao.getCount(null, null, TEAM_MEMBER_ROLE_VISIBLE, false));
	}

	@Test
	public void getSignCount() throws Exception {
		call("two", () -> dao.getSignCount(STAFF_1));
		call("none", () -> dao.getSignCount(STAFF_2));
	}
}
