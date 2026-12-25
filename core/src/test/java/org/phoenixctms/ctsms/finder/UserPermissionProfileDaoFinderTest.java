// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;

import org.phoenixctms.ctsms.domain.UserPermissionProfileDao;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.phoenixctms.ctsms.enumeration.PermissionProfileGroup;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class UserPermissionProfileDaoFinderTest extends FinderTestBase {

	private UserPermissionProfileDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(UserPermissionProfileDao.class);
	}

	@Test
	public void findByUserProfileGroup() throws Exception {
		call("all", () -> dao.findByUserProfileGroup(null, null, null, null));
		call("user", () -> dao.findByUserProfileGroup(USER_B, null, null, null));
		call("user without profiles", () -> dao.findByUserProfileGroup(USER_A, null, null, null));
		call("profile", () -> dao.findByUserProfileGroup(null, PermissionProfile.TRIAL_MASTER_TEAM_MEMBER, null, null));
		call("user, group, active", () -> dao.findByUserProfileGroup(USER_B, null, PermissionProfileGroup.COURSE, true));
		call("not active", () -> dao.findByUserProfileGroup(null, null, null, false));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null));
		call("user, profile", () -> dao.getCount(USER_B, PermissionProfile.TRIAL_MASTER_TEAM_MEMBER, null, null));
		call("group", () -> dao.getCount(null, null, PermissionProfileGroup.INVENTORY, null));
		call("active", () -> dao.getCount(null, null, null, true));
	}
}
