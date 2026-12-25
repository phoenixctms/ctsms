// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.IcdSystBlockDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class IcdSystBlockDaoFinderTest extends FinderTestBase {

	private IcdSystBlockDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(IcdSystBlockDao.class);
	}

	@Test
	public void findBlockPreferredRubricLabels() throws Exception {
		call("label", () -> dao.findBlockPreferredRubricLabels("INFECT", null));
		call("no label", () -> dao.findBlockPreferredRubricLabels(null, null));
		call("no label, limit 1", () -> dao.findBlockPreferredRubricLabels("", 1));
	}
}
