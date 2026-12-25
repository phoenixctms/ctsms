// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;

import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PasswordDaoFinderTest extends FinderTestBase {

	private static final java.util.Date TODAY = FinderDataset.getDate("2026-04-25");
	private static final java.util.Date LATER = FinderDataset.getDate("2026-05-10");
	private PasswordDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(PasswordDao.class);
	}

	// valid for a month: the last password of user A until 2026-05-02, that of user B until 2026-05-20
	@Test
	public void findExpiring() throws Exception {
		call("reminder period of a month", null, psf -> dao.findExpiring(TODAY, null, null, VariablePeriod.MONTH, null, null, false, psf));
		call("reminder period in days", null, psf -> dao.findExpiring(TODAY, null, null, VariablePeriod.EXPLICIT, 10l, null, false, psf));
		call("one already passed", null, psf -> dao.findExpiring(LATER, null, null, VariablePeriod.MONTH, null, null, false, psf));
		call("already passed too, second page by user", psf(1, 1, "user.name", true), psf -> dao.findExpiring(LATER, null, null, VariablePeriod.MONTH, null, null, true, psf));
		call("department, local", null, psf -> dao.findExpiring(TODAY, DEPARTMENT_B, AuthenticationType.LOCAL, VariablePeriod.MONTH, null, null, false, psf));
		call("LDAP", null, psf -> dao.findExpiring(TODAY, null, AuthenticationType.LDAP, VariablePeriod.MONTH, null, null, false, psf));
		call("prolongable", null, psf -> dao.findExpiring(TODAY, null, null, VariablePeriod.MONTH, null, true, false, psf));
		call("not prolongable", null, psf -> dao.findExpiring(TODAY, null, null, VariablePeriod.MONTH, null, false, false, psf));
		call("now, all passed", null, psf -> dao.findExpiring(null, null, null, null, null, null, true, psf));
	}

	@Test
	public void findLastPassword() throws Exception {
		call("user with two passwords", () -> dao.findLastPassword(USER_A));
	}

	@Test
	public void getCount() throws Exception {
		call("user with two passwords", () -> dao.getCount(USER_A));
	}
}
