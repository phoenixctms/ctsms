// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.OPS_CODE_REVISION;
import static org.phoenixctms.ctsms.finder.FinderDataset.OPS_CODE_REVISION_OLD;

import org.phoenixctms.ctsms.domain.OpsCodeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class OpsCodeDaoFinderTest extends FinderTestBase {

	private OpsCodeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(OpsCodeDao.class);
	}

	@Test
	public void findOpsCodes() throws Exception {
		call("text", () -> dao.findOpsCodes("APPEND", null));
		call("first code", () -> dao.findOpsCodes("5-470.1", null));
		call("part of a code", () -> dao.findOpsCodes("5-470", null));
		call("text, limit 1", () -> dao.findOpsCodes("append", 1));
		call("same text", () -> dao.findOpsCodes("gastro", null));
		call("same text, limit 1", () -> dao.findOpsCodes("gastro", 1));
	}

	@Test
	public void findOpsCodeTexts() throws Exception {
		call("text", () -> dao.findOpsCodeTexts("append", null));
		call("code of two with the same text", () -> dao.findOpsCodeTexts("1-632", null));
		call("no text, limit 2", () -> dao.findOpsCodeTexts("", 2));
	}

	@Test
	public void findOpsCodeCodes() throws Exception {
		call("prefix", () -> dao.findOpsCodeCodes("5-4", null));
		call("no prefix", () -> dao.findOpsCodeCodes(null, null));
		call("no prefix, limit 1", () -> dao.findOpsCodeCodes("", 1));
	}

	@Test
	public void getProcedureCount() throws Exception {
		call("revision", () -> dao.getProcedureCount(OPS_CODE_REVISION));
		call("old revision", () -> dao.getProcedureCount(OPS_CODE_REVISION_OLD));
		call("no revision", () -> dao.getProcedureCount(null));
	}
}
