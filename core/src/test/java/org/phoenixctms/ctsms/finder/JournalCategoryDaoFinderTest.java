// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.JOURNAL_CATEGORY_HIDDEN;

import org.phoenixctms.ctsms.domain.JournalCategoryDao;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class JournalCategoryDaoFinderTest extends FinderTestBase {

	private JournalCategoryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(JournalCategoryDao.class);
	}

	@Test
	public void findByModuleVisibleId() throws Exception {
		call("all", () -> dao.findByModuleVisibleId(null, null, null));
		call("module", () -> dao.findByModuleVisibleId(JournalModule.PROBAND_JOURNAL, null, null));
		call("visible, or the id of a hidden one", () -> dao.findByModuleVisibleId(null, true, JOURNAL_CATEGORY_HIDDEN));
	}

	@Test
	public void findPreset() throws Exception {
		call("all", () -> dao.findPreset(null));
		call("module", () -> dao.findPreset(JournalModule.TRIAL_JOURNAL));
		call("module without a preset", () -> dao.findPreset(JournalModule.PROBAND_JOURNAL));
	}
}
