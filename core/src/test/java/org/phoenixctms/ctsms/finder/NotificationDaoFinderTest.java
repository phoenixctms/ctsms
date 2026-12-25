// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_STATIC;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_TAGS;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;

import org.phoenixctms.ctsms.domain.NotificationDao;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.VisitScheduleItem;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class NotificationDaoFinderTest extends FinderTestBase {

	private NotificationDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(NotificationDao.class);
	}

	@Test
	public void findByRecipient() throws Exception {
		call("all", null, psf -> dao.findByRecipient(null, null, null, null, null, null, null, psf));
		call("recipient", null, psf -> dao.findByRecipient(STAFF_1, null, null, null, null, null, null, psf));
		call("department, not obsolete", null, psf -> dao.findByRecipient(null, DEPARTMENT_A, false, null, null, null, null, psf));
		call("recipient, types to send", null, psf -> dao.findByRecipient(STAFF_1, null, null, true, null, null, null, psf));
		call("types to show, but not to send", null, psf -> dao.findByRecipient(null, null, null, false, true, null, null, psf));
		call("recipient, sent, not dropped", null, psf -> dao.findByRecipient(STAFF_1, null, null, null, null, true, false, psf));
		call("sent", null, psf -> dao.findByRecipient(null, null, null, null, null, true, null, psf));
		call("dropped", null, psf -> dao.findByRecipient(null, null, null, null, null, null, true, psf));
		call("not dropped, second page by subject", psf(1, 2, "subject", true), psf -> dao.findByRecipient(null, null, null, null, null, null, false, psf));
		call("recipient, not obsolete, filtered by type", psf(null, null, "subject", false, "type.send", "true"),
				psf -> dao.findByRecipient(STAFF_1, null, false, null, null, null, null, psf));
	}

	@Test
	public void getCountByDay() throws Exception {
		call("day", () -> dao.getCountByDay(NOW, null, null, null, null, null, null, null));
		call("today", () -> dao.getCountByDay(null, null, null, null, null, null, null, null));
		call("recipient", () -> dao.getCountByDay(NOW, STAFF_1, null, null, null, null, null, null));
		call("recipient, sent, not dropped", () -> dao.getCountByDay(NOW, STAFF_1, null, null, null, null, true, false));
		call("sent", () -> dao.getCountByDay(NOW, null, null, null, null, null, true, null));
		call("not dropped", () -> dao.getCountByDay(NOW, null, null, null, null, null, null, false));
		call("department, not obsolete", () -> dao.getCountByDay(NOW, null, DEPARTMENT_A, false, null, null, null, null));
		call("types to send", () -> dao.getCountByDay(NOW, null, null, null, true, null, null, null));
		call("types to show, but not to send", () -> dao.getCountByDay(NOW, null, null, null, false, true, null, null));
		call("types to show", () -> dao.getCountByDay(NOW, null, null, null, null, true, null, null));
	}

	private static VisitScheduleItem getVisitScheduleItem(long id) {
		VisitScheduleItem item = VisitScheduleItem.Factory.newInstance();
		item.setId(id);
		return item;
	}

	@Test
	public void getNotifications() throws Exception {
		Proband proband = Proband.Factory.newInstance();
		proband.setId(PROBAND_ANNA);
		call("item", () -> dao.getNotifications(getVisitScheduleItem(ITEM_STATIC), null));
		call("item, proband", () -> dao.getNotifications(getVisitScheduleItem(ITEM_STATIC), proband));
		call("none", () -> dao.getNotifications(getVisitScheduleItem(ITEM_TAGS), proband));
	}
}
