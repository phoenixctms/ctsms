// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.CriteriaDao;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CriteriaDaoFinderTest extends FinderTestBase {

	private CriteriaDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CriteriaDao.class);
	}

	@Test
	public void findByModule() throws Exception {
		call("all, last page by label", psf(2, 5, "label", false, "module", "STAFF_DB"), psf -> dao.findByModule(null, null, psf));
		call("module", null, psf -> dao.findByModule(DBModule.USER_DB, null, psf));
		call("module, load by default", null, psf -> dao.findByModule(DBModule.STAFF_DB, true, psf));
		call("module, not by default, second page by label", psf(1, 1, "label", true), psf -> dao.findByModule(DBModule.STAFF_DB, false, psf));
	}

	@Test
	public void findByModuleCategory() throws Exception {
		call("module, category", null, psf -> dao.findByModuleCategory(DBModule.STAFF_DB, "audit", null, psf));
		call("category, load by default", null, psf -> dao.findByModuleCategory(null, "audit", true, psf));
		call("module, no category", null, psf -> dao.findByModuleCategory(DBModule.STAFF_DB, null, null, psf));
		call("module, empty category, first page by label", psf(0, 1, "label", true), psf -> dao.findByModuleCategory(DBModule.STAFF_DB, "", null, psf));
	}

	@Test
	public void findCategories() throws Exception {
		call("prefix", () -> dao.findCategories(null, "AUD", null));
		call("module, no prefix", () -> dao.findCategories(DBModule.USER_DB, null, null));
		call("no prefix, limit 1", () -> dao.findCategories(null, "", 1));
	}
}
