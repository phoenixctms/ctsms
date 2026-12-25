// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;

import org.phoenixctms.ctsms.domain.NotificationRecipientDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class NotificationRecipientDaoFinderTest extends FinderTestBase {

	private NotificationRecipientDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(NotificationRecipientDao.class);
	}

	@Test
	public void findPending() throws Exception {
		// without the one that was tried ten times (email_process_notifications_max):
		call("all, first page by id", psf(0, 1, "id", false), psf -> dao.findPending(null, null, psf));
		call("notification", null, psf -> dao.findPending(5312l, null, psf));
		call("department", null, psf -> dao.findPending(null, DEPARTMENT_B, psf));
		call("department, by the name of the person", psf(null, null, "staff.personParticulars.lastName", true), psf -> dao.findPending(null, DEPARTMENT_A, psf));
	}
}
