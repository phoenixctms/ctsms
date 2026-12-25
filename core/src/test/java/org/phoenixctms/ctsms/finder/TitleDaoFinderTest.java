// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.TitleDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TitleDaoFinderTest extends FinderTestBase {

	private TitleDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TitleDao.class);
	}

	@Test
	public void findTitles() throws Exception {
		call("prefix", () -> dao.findTitles("d", null));
		call("no prefix", () -> dao.findTitles(null, null));
		call("no prefix, limit 1", () -> dao.findTitles("", 1));
	}
}
