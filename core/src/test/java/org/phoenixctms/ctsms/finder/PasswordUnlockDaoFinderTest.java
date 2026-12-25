// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.PASSWORD_LAST;

import org.phoenixctms.ctsms.domain.PasswordUnlockDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PasswordUnlockDaoFinderTest extends FinderTestBase {

	private PasswordUnlockDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(PasswordUnlockDao.class);
	}

	@Test
	public void findByPassword() throws Exception {
		call("password, last one first", () -> dao.findByPassword(PASSWORD_LAST));
	}
}
