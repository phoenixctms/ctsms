// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_ROOM;

import org.phoenixctms.ctsms.domain.InventoryTagValueDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InventoryTagValueDaoFinderTest extends FinderTestBase {

	private InventoryTagValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InventoryTagValueDao.class);
	}

	@Test
	public void findByInventory() throws Exception {
		call("all, second page by value", psf(1, 1, "value", true), psf -> dao.findByInventory(null, psf));
		call("inventory", null, psf -> dao.findByInventory(INVENTORY_ROOM, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("inventory", () -> dao.getCount(INVENTORY_ROOM));
	}
}
