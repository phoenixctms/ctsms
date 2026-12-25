// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.OPS_REVISION;
import static org.phoenixctms.ctsms.finder.FinderDataset.OPS_REVISION_OLD;

import org.phoenixctms.ctsms.domain.OpsSystDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class OpsSystDaoFinderTest extends FinderTestBase {

	private OpsSystDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(OpsSystDao.class);
	}

	@Test
	public void findByOpsCode() throws Exception {
		call("first code", () -> dao.findByOpsCode("5-470.0", null, OPS_REVISION));
		call("first code with a mark, old revision", () -> dao.findByOpsCode("5-470.0#", null, OPS_REVISION_OLD));
		call("second code", () -> dao.findByOpsCode("", "5-470.0", OPS_REVISION));
		call("no codes", () -> dao.findByOpsCode(null, null, OPS_REVISION));
		call("code of a category that is not a last one", () -> dao.findByOpsCode("5-470", null, OPS_REVISION));
		call("no code of the OPS", () -> dao.findByOpsCode("appendectomy", "5-470.0", OPS_REVISION));
		call("no revision", () -> dao.findByOpsCode("5-470.0", null, null));
	}

	@Test
	public void getProcedureCount() throws Exception {
		call("revision", () -> dao.getProcedureCount(OPS_REVISION));
		call("old revision", () -> dao.getProcedureCount(OPS_REVISION_OLD));
		call("no revision", () -> dao.getProcedureCount(null));
	}
}
