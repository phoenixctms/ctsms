// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_CATEGORY_HIDDEN;

import org.phoenixctms.ctsms.domain.CourseCategoryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CourseCategoryDaoFinderTest extends FinderTestBase {

	private CourseCategoryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CourseCategoryDao.class);
	}

	@Test
	public void findByVisibleId() throws Exception {
		call("all", () -> dao.findByVisibleId(null, null));
		call("visible", () -> dao.findByVisibleId(true, null));
		call("not visible", () -> dao.findByVisibleId(false, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleId(true, COURSE_CATEGORY_HIDDEN));
		call("id only", () -> dao.findByVisibleId(null, COURSE_CATEGORY_HIDDEN));
	}
}
