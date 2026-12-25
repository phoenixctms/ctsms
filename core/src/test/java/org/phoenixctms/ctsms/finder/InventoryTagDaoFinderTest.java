// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_TAG_HIDDEN;

import org.phoenixctms.ctsms.domain.InventoryTagDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InventoryTagDaoFinderTest extends FinderTestBase {

	private InventoryTagDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InventoryTagDao.class);
	}

	@Test
	public void findByVisibleIdExcel() throws Exception {
		call("all", () -> dao.findByVisibleIdExcel(null, null, null));
		call("visible", () -> dao.findByVisibleIdExcel(true, null, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleIdExcel(true, INVENTORY_TAG_HIDDEN, null));
		call("visible, in Excel", () -> dao.findByVisibleIdExcel(true, null, true));
	}
}
