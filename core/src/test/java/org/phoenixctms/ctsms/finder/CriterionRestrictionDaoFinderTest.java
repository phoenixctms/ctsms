// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.CriterionRestrictionDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CriterionRestrictionDaoFinderTest extends FinderTestBase {

	private CriterionRestrictionDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CriterionRestrictionDao.class);
	}

	@Test
	public void findByRestriction() throws Exception {
		call("restriction", () -> dao.findByRestriction(CriterionRestriction.ILIKE));
		call("null", () -> dao.findByRestriction(null));
	}
}
