// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;

import java.sql.Timestamp;

import org.phoenixctms.ctsms.domain.ProcedureDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProcedureDaoFinderTest extends FinderTestBase {

	private ProcedureDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProcedureDao.class);
	}

	@Test
	public void findByProband() throws Exception {
		call("all, second page by id", psf(1, 2, "id", true), psf -> dao.findByProband(null, psf));
		call("proband", null, psf -> dao.findByProband(PROBAND_BERTA, psf));
	}

	@Test
	public void findCollidingProbandCodeInterval() throws Exception {
		call("no start", () -> dao.findCollidingProbandCodeInterval(PROBAND_BERTA, null, null, null));
		call("no end", () -> dao.findCollidingProbandCodeInterval(PROBAND_BERTA, null, Timestamp.valueOf("2026-06-15 00:00:00"), null));
		call("interval, code", () -> dao.findCollidingProbandCodeInterval(PROBAND_BERTA, 8071l, Timestamp.valueOf("2026-06-10 00:00:00"), Timestamp.valueOf("2026-06-20 00:00:00")));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("proband", () -> dao.getCount(PROBAND_BERTA));
	}
}
