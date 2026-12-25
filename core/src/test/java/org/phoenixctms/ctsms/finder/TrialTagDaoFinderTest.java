// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_TAG_HIDDEN;

import org.phoenixctms.ctsms.domain.TrialTagDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TrialTagDaoFinderTest extends FinderTestBase {

	private TrialTagDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TrialTagDao.class);
	}

	@Test
	public void findByNotifyMissing() throws Exception {
		call("all", () -> dao.findByNotifyMissing(null));
		call("notify", () -> dao.findByNotifyMissing(true));
	}

	@Test
	public void findByVisibleIdExcelPayoffs() throws Exception {
		call("all", () -> dao.findByVisibleIdExcelPayoffs(null, null, null, null));
		call("visible", () -> dao.findByVisibleIdExcelPayoffs(true, null, null, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleIdExcelPayoffs(true, TRIAL_TAG_HIDDEN, null, null));
		call("in Excel", () -> dao.findByVisibleIdExcelPayoffs(null, null, true, null));
		call("in Excel, not for payoffs", () -> dao.findByVisibleIdExcelPayoffs(null, null, true, false));
	}
}
