// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_STATUS_INACTIVE;

import org.phoenixctms.ctsms.domain.InventoryStatusTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InventoryStatusTypeDaoFinderTest extends FinderTestBase {

	private InventoryStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InventoryStatusTypeDao.class);
	}

	@Test
	public void findByVisibleId() throws Exception {
		call("all", () -> dao.findByVisibleId(null, null));
		call("visible", () -> dao.findByVisibleId(true, null));
		call("not visible", () -> dao.findByVisibleId(false, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleId(true, INVENTORY_STATUS_INACTIVE));
		call("id only", () -> dao.findByVisibleId(null, INVENTORY_STATUS_INACTIVE));
	}
}
