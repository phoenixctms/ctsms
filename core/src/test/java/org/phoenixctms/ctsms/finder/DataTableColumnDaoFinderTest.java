// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;

import org.phoenixctms.ctsms.domain.DataTableColumnDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class DataTableColumnDaoFinderTest extends FinderTestBase {

	private DataTableColumnDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(DataTableColumnDao.class);
	}

	@Test
	public void findByUserTableColumn() throws Exception {
		call("user", () -> dao.findByUserTableColumn(USER_A, null, null));
		call("user, table", () -> dao.findByUserTableColumn(USER_A, "trial_list", null));
		call("user, column", () -> dao.findByUserTableColumn(USER_A, null, "name"));
		call("user, table, column", () -> dao.findByUserTableColumn(USER_A, "trial_list", "title"));
	}

	@Test
	public void getCount() throws Exception {
		call("user", () -> dao.getCount(USER_A, null, null));
		call("user, table, column", () -> dao.getCount(USER_A, "trial_list", "name"));
	}
}
