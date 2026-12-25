// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.AspAtcCodeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AspAtcCodeDaoFinderTest extends FinderTestBase {

	private AspAtcCodeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(AspAtcCodeDao.class);
	}

	@Test
	public void findAspAtcCodeCodes() throws Exception {
		call("prefix", () -> dao.findAspAtcCodeCodes("n02ba", null));
		call("no prefix", () -> dao.findAspAtcCodeCodes(null, null));
		call("no prefix, limit 1", () -> dao.findAspAtcCodeCodes("", 1));
	}
}
