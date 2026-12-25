// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;

import java.util.Set;

import org.phoenixctms.ctsms.domain.PermissionDao;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PermissionDaoFinderTest extends FinderTestBase {

	private PermissionDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(PermissionDao.class);
	}

	@Test
	public void findByServiceMethodUser() throws Exception {
		call("all", () -> dao.findByServiceMethodUser(null, null, null, null, null));
		call("method", () -> dao.findByServiceMethodUser("TrialService.getTrial", null, null, null, null));
		// a permission comes once for each of its profiles:
		call("active permissions", () -> dao.findByServiceMethodUser(null, null, true, null, null));
		call("method, user", () -> dao.findByServiceMethodUser("TrialService.getTrial", USER_B, null, null, null));
		call("user, all active", () -> dao.findByServiceMethodUser(null, USER_B, true, true, null));
		call("inactive profiles of the user", () -> dao.findByServiceMethodUser(null, USER_B, null, false, null));
		call("active profiles of all users", () -> dao.findByServiceMethodUser(null, null, null, true, null));
		call("profiles, active permissions", () -> dao.findByServiceMethodUser(null, null, true, null, Set.of(PermissionProfile.TRIAL_MASTER_ALL_DEPARTMENTS, PermissionProfile.TRIAL_MASTER_TEAM_MEMBER)));
		call("no profiles", () -> dao.findByServiceMethodUser(null, null, null, null, Set.of()));
		call("user, profiles ignored", () -> dao.findByServiceMethodUser(null, USER_B, null, null, Set.of(PermissionProfile.TRIAL_MASTER_ALL_DEPARTMENTS)));
	}
}
