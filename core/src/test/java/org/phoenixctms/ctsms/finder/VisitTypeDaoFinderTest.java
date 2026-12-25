// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_TYPE_HIDDEN;

import org.phoenixctms.ctsms.domain.VisitTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class VisitTypeDaoFinderTest extends FinderTestBase {

	private VisitTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(VisitTypeDao.class);
	}

	@Test
	public void findByVisibleId() throws Exception {
		call("all", () -> dao.findByVisibleId(null, null));
		call("visible", () -> dao.findByVisibleId(true, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleId(true, VISIT_TYPE_HIDDEN));
		call("id only", () -> dao.findByVisibleId(null, VISIT_TYPE_HIDDEN));
	}
}
