// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.OpsSystBlockDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class OpsSystBlockDaoFinderTest extends FinderTestBase {

	private OpsSystBlockDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(OpsSystBlockDao.class);
	}

	@Test
	public void findBlockPreferredRubricLabels() throws Exception {
		call("label", () -> dao.findBlockPreferredRubricLabels("ENDO", null));
		call("no label", () -> dao.findBlockPreferredRubricLabels(null, null));
		call("no label, limit 1", () -> dao.findBlockPreferredRubricLabels("", 1));
	}
}
