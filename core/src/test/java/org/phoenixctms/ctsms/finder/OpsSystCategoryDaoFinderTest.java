// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.OpsSystCategoryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class OpsSystCategoryDaoFinderTest extends FinderTestBase {

	private OpsSystCategoryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(OpsSystCategoryDao.class);
	}

	@Test
	public void findCategoryPreferredRubricLabels() throws Exception {
		call("label", () -> dao.findCategoryPreferredRubricLabels("OPEN", null));
		call("no label", () -> dao.findCategoryPreferredRubricLabels(null, null));
		call("no label, limit 1", () -> dao.findCategoryPreferredRubricLabels("", 1));
	}
}
