// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;

import org.phoenixctms.ctsms.PrincipalStore;
import org.phoenixctms.ctsms.domain.HyperlinkDao;
import org.phoenixctms.ctsms.enumeration.HyperlinkModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class HyperlinkDaoFinderTest extends FinderTestBase {

	private HyperlinkDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(HyperlinkDao.class);
	}

	@Test
	public void findHyperlinks() throws Exception {
		call("all, second page by title", psf(3, 3, "title", true), psf -> dao.findHyperlinks(null, null, null, psf));
		call("module", null, psf -> dao.findHyperlinks(HyperlinkModule.TRIAL_HYPERLINK, null, null, psf));
		call("inventory", null, psf -> dao.findHyperlinks(HyperlinkModule.INVENTORY_HYPERLINK, INVENTORY_1, null, psf));
		call("staff", null, psf -> dao.findHyperlinks(HyperlinkModule.STAFF_HYPERLINK, STAFF_1, null, psf));
		call("course", null, psf -> dao.findHyperlinks(HyperlinkModule.COURSE_HYPERLINK, COURSE_1, null, psf));
		call("trial, filtered by category", psf(null, null, null, true, "category.visible", "true"), psf -> dao.findHyperlinks(HyperlinkModule.TRIAL_HYPERLINK, TRIAL_1, null, psf));
		// also the one user A saved:
		call("trial, active", null, psf -> dao.findHyperlinks(HyperlinkModule.TRIAL_HYPERLINK, TRIAL_1, true, psf));
		call("not active", null, psf -> dao.findHyperlinks(null, null, false, psf));
		setUser(USER_B, null);
		call("not active, user who saved the others", null, psf -> dao.findHyperlinks(null, null, false, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null));
		call("trial, active", () -> dao.getCount(HyperlinkModule.TRIAL_HYPERLINK, TRIAL_1, true));
		call("module, not active", () -> dao.getCount(HyperlinkModule.TRIAL_HYPERLINK, null, false));
		call("active, without a user", () -> {
			PrincipalStore.set(null);
			return dao.getCount(null, null, true);
		});
	}
}
