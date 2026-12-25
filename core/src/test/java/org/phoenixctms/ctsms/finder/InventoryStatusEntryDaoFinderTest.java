// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_CATEGORY_ROOM;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_ROOM;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_STATUS_INACTIVE;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;

import java.sql.Timestamp;

import org.phoenixctms.ctsms.domain.InventoryStatusEntryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InventoryStatusEntryDaoFinderTest extends FinderTestBase {

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-12 12:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-06-14 12:00:00");
	private InventoryStatusEntryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InventoryStatusEntryDao.class);
	}

	@Test
	public void findByAddressee() throws Exception {
		call("all", null, psf -> dao.findByAddressee(null, psf));
		call("person, second page by start", psf(1, 1, "start", true), psf -> dao.findByAddressee(STAFF_2, psf));
	}

	@Test
	public void findByDepartmentCategoryInterval() throws Exception {
		call("all", () -> dao.findByDepartmentCategoryInterval(null, null, null, null, null, null, null, null));
		call("department, interval", () -> dao.findByDepartmentCategoryInterval(DEPARTMENT_A, null, FROM, TO, null, null, null, null));
		call("category, status", () -> dao.findByDepartmentCategoryInterval(null, INVENTORY_CATEGORY_ROOM, null, null, INVENTORY_STATUS_INACTIVE, null, null, null));
		call("bookable, active", () -> dao.findByDepartmentCategoryInterval(null, null, null, null, null, true, true, null));
		call("availability hidden", () -> dao.findByDepartmentCategoryInterval(null, null, null, null, null, null, null, true));
		call("department, category, not bookable, not active, availability not hidden",
				() -> dao.findByDepartmentCategoryInterval(DEPARTMENT_A, 5004l, null, null, null, false, false, false));
	}

	@Test
	public void findByInventory() throws Exception {
		call("all, first page by inventory", psf(0, 1, "inventory.id", true), psf -> dao.findByInventory(null, psf));
		call("inventory, second page by start", psf(1, 1, "start", false), psf -> dao.findByInventory(INVENTORY_ROOM, psf));
	}

	@Test
	public void findByInventoryInterval() throws Exception {
		call("all", () -> dao.findByInventoryInterval(null, null, null, null, null));
		call("inventory, interval, not active", () -> dao.findByInventoryInterval(INVENTORY_ROOM, FROM, TO, false, null));
		call("availability hidden", () -> dao.findByInventoryInterval(null, FROM, null, null, true));
		call("active, availability not hidden", () -> dao.findByInventoryInterval(null, null, null, true, false));
	}

	@Test
	public void findByOriginator() throws Exception {
		call("all", null, psf -> dao.findByOriginator(null, psf));
		call("person, first page by start", psf(0, 1, "start", false), psf -> dao.findByOriginator(STAFF_1, psf));
	}

	@Test
	public void findInventoryStatus() throws Exception {
		call("all", null, psf -> dao.findInventoryStatus(NOW, null, null, null, null, null, psf));
		call("inventory", null, psf -> dao.findInventoryStatus(NOW, INVENTORY_ROOM, null, null, null, null, psf));
		call("department, category, not active", null, psf -> dao.findInventoryStatus(NOW, null, DEPARTMENT_A, INVENTORY_CATEGORY_ROOM, false, null, psf));
		call("availability not hidden, second page by start", psf(1, 1, "start", true), psf -> dao.findInventoryStatus(NOW, null, null, null, null, false, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("inventory", () -> dao.getCount(INVENTORY_ROOM));
	}
}
