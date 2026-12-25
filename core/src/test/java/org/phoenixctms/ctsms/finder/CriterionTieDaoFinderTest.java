// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.CriterionTieDao;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CriterionTieDaoFinderTest extends FinderTestBase {

	private CriterionTieDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CriterionTieDao.class);
	}

	@Test
	public void findByTie() throws Exception {
		call("tie", () -> dao.findByTie(CriterionTie.OR));
		call("null", () -> dao.findByTie(null));
	}
}
