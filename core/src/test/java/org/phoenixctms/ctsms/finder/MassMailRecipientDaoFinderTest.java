// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.MASS_MAIL_LOCKED;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA_B;

import java.sql.Timestamp;

import org.phoenixctms.ctsms.domain.MassMailRecipientDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class MassMailRecipientDaoFinderTest extends FinderTestBase {

	private MassMailRecipientDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(MassMailRecipientDao.class);
	}

	@Test
	public void findByDepartmentPending() throws Exception {
		call("all", null, psf -> dao.findByDepartmentPending(null, NOW, null, false, psf));
		call("department", null, psf -> dao.findByDepartmentPending(DEPARTMENT_A, NOW, null, false, psf));
		call("pending", null, psf -> dao.findByDepartmentPending(null, NOW, true, false, psf));
		call("not pending", null, psf -> dao.findByDepartmentPending(null, NOW, false, false, psf));
		call("department, pending, scheduled", null, psf -> dao.findByDepartmentPending(DEPARTMENT_B, NOW, true, true, psf));
		call("scheduled, second page by id", psf(2, 2, "id", false), psf -> dao.findByDepartmentPending(null, NOW, null, true, psf));
		call("department, filtered and sorted by mass mail", psf(null, null, "id", true, "massMail.name", "a"),
				psf -> dao.findByDepartmentPending(DEPARTMENT_B, NOW, null, false, psf));
	}

	@Test
	public void findByMassMailProband() throws Exception {
		call("recipient", () -> dao.findByMassMailProband(MASS_MAIL_LOCKED, PROBAND_ANNA));
		call("none", () -> dao.findByMassMailProband(MASS_MAIL_LOCKED, PROBAND_ANNA_B));
	}

	@Test
	public void findByMassMailProbandPage() throws Exception {
		call("all", null, psf -> dao.findByMassMailProband(null, null, psf));
		call("mass mail, second page by id", psf(2, 2, "id", true), psf -> dao.findByMassMailProband(MASS_MAIL_LOCKED, null, psf));
		call("proband", null, psf -> dao.findByMassMailProband(null, PROBAND_ANNA, psf));
	}

	@Test
	public void findPending() throws Exception {
		call("all", null, psf -> dao.findPending(null, null, null, NOW, false, psf));
		call("later", null, psf -> dao.findPending(null, null, null, Timestamp.valueOf("2026-06-21 00:00:00"), false, psf));
		call("mass mail, sorted", null, psf -> dao.findPending(MASS_MAIL_LOCKED, null, null, NOW, true, psf));
		call("sorted, first page", psf(0, 1, "massMail.name", false), psf -> dao.findPending(null, null, null, NOW, true, psf));
		call("department", null, psf -> dao.findPending(null, DEPARTMENT_A, null, NOW, false, psf));
		call("department, proband department", null, psf -> dao.findPending(null, DEPARTMENT_B, DEPARTMENT_A, NOW, false, psf));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, false));
		call("mass mail, pending", () -> dao.getCount(MASS_MAIL_LOCKED, null, true));
		call("proband", () -> dao.getCount(null, PROBAND_ANNA, false));
	}
}
