// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_CATEGORY_DEVICE;

import org.phoenixctms.ctsms.domain.InventoryCategoryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InventoryCategoryDaoFinderTest extends FinderTestBase {

	private InventoryCategoryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InventoryCategoryDao.class);
	}

	@Test
	public void findByVisibleId() throws Exception {
		call("all", () -> dao.findByVisibleId(null, null));
		call("visible", () -> dao.findByVisibleId(true, null));
		call("not visible", () -> dao.findByVisibleId(false, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleId(true, INVENTORY_CATEGORY_DEVICE));
		call("id only", () -> dao.findByVisibleId(null, INVENTORY_CATEGORY_DEVICE));
	}
}
