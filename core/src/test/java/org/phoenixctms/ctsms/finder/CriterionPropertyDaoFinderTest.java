// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.CriterionPropertyDao;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CriterionPropertyDaoFinderTest extends FinderTestBase {

	private CriterionPropertyDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CriterionPropertyDao.class);
	}

	@Test
	public void findByModule() throws Exception {
		call("all", () -> dao.findByModule(null));
		call("module", () -> dao.findByModule(DBModule.MASS_MAIL_DB));
	}

	@Test
	public void findByNameL10nKey() throws Exception {
		call("name", () -> dao.findByNameL10nKey("inventory.id"));
		call("unknown name", () -> dao.findByNameL10nKey("inventory"));
		call("null", () -> dao.findByNameL10nKey(null));
	}
}
