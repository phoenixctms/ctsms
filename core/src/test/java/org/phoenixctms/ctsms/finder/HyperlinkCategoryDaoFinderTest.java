// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.HYPERLINK_CATEGORY_HIDDEN;

import org.phoenixctms.ctsms.domain.HyperlinkCategoryDao;
import org.phoenixctms.ctsms.enumeration.HyperlinkModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class HyperlinkCategoryDaoFinderTest extends FinderTestBase {

	private HyperlinkCategoryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(HyperlinkCategoryDao.class);
	}

	@Test
	public void findByModuleVisibleId() throws Exception {
		call("all", () -> dao.findByModuleVisibleId(null, null, null));
		call("module", () -> dao.findByModuleVisibleId(HyperlinkModule.TRIAL_HYPERLINK, null, null));
		call("module, visible", () -> dao.findByModuleVisibleId(HyperlinkModule.TRIAL_HYPERLINK, true, null));
		call("module, visible, or the id of a hidden one", () -> dao.findByModuleVisibleId(HyperlinkModule.TRIAL_HYPERLINK, true, HYPERLINK_CATEGORY_HIDDEN));
	}
}
