// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_CATEGORY_DEVICE;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_ROOM;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_ORGANISATION;

import java.sql.Timestamp;

import org.phoenixctms.ctsms.domain.MaintenanceScheduleItemDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class MaintenanceScheduleItemDaoFinderTest extends FinderTestBase {

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-13 00:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-07-05 00:00:00");
	private MaintenanceScheduleItemDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(MaintenanceScheduleItemDao.class);
	}

	@Test
	public void findByCompanyContact() throws Exception {
		call("all, first page by title", psf(0, 3, "title", true), psf -> dao.findByCompanyContact(null, psf));
		call("company", null, psf -> dao.findByCompanyContact(STAFF_ORGANISATION, psf));
	}

	@Test
	public void findByInventoryActive() throws Exception {
		call("all", null, psf -> dao.findByInventoryActive(null, null, psf));
		call("inventory, second page by title", psf(1, 1, "title", true), psf -> dao.findByInventoryActive(INVENTORY_ROOM, null, psf));
		call("inventory, active", null, psf -> dao.findByInventoryActive(INVENTORY_ROOM, true, psf));
	}

	@Test
	public void findByResponsiblePerson() throws Exception {
		call("all, last page by title", psf(5, 5, "title", false), psf -> dao.findByResponsiblePerson(null, null, psf));
		call("person", null, psf -> dao.findByResponsiblePerson(STAFF_1, null, psf));
		call("proxy", null, psf -> dao.findByResponsiblePerson(null, STAFF_1, psf));
		call("person or proxy", null, psf -> dao.findByResponsiblePerson(STAFF_1, STAFF_1, psf));
	}

	@Test
	public void findMaintenanceInterval() throws Exception {
		// not the item without recurrence of a date before the interval:
		call("all", () -> dao.findMaintenanceInterval(null, null, null, null, null, null, FROM, TO));
		call("from the date of the item without recurrence", () -> dao.findMaintenanceInterval(INVENTORY_1, null, null, null, null, null, Timestamp.valueOf("2026-06-10 00:00:00"), TO));
		call("inventory, notify", () -> dao.findMaintenanceInterval(INVENTORY_ROOM, null, null, null, null, true, FROM, TO));
		call("department, until before the recurrence", () -> dao.findMaintenanceInterval(null, DEPARTMENT_A, null, null, null, null, FROM, Timestamp.valueOf("2026-06-30 00:00:00")));
		call("category, no notify", () -> dao.findMaintenanceInterval(null, null, INVENTORY_CATEGORY_DEVICE, null, null, false, FROM, TO));
		call("person or proxy", () -> dao.findMaintenanceInterval(null, null, null, STAFF_2, STAFF_2, null, FROM, TO));
	}

	@Test
	public void findMaintenanceSchedule() throws Exception {
		call("all", null, psf -> dao.findMaintenanceSchedule(NOW, null, null, null, null, null, null, false, psf));
		call("already passed too", null, psf -> dao.findMaintenanceSchedule(NOW, null, null, null, null, null, null, true, psf));
		call("today, already passed too", null, psf -> dao.findMaintenanceSchedule(null, INVENTORY_1, null, null, null, null, null, true, psf));
		call("inventory, notify", null, psf -> dao.findMaintenanceSchedule(NOW, INVENTORY_ROOM, null, null, null, null, true, false, psf));
		call("department, category, no notify", null, psf -> dao.findMaintenanceSchedule(NOW, null, DEPARTMENT_B, INVENTORY_CATEGORY_DEVICE, null, null, false, false, psf));
		call("person or proxy", null, psf -> dao.findMaintenanceSchedule(NOW, null, null, null, STAFF_2, STAFF_2, null, false, psf));
		call("second page by title", psf(1, 1, "title", true), psf -> dao.findMaintenanceSchedule(NOW, null, null, null, null, null, null, false, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null));
		call("inventory, not active", () -> dao.getCount(INVENTORY_ROOM, false));
	}
}
