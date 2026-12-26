// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ASP_REVISION;
import static org.phoenixctms.ctsms.finder.FinderDataset.ASP_REVISION_OLD;

import org.phoenixctms.ctsms.domain.AspDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AspDaoFinderTest extends FinderTestBase {

	private AspDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(AspDao.class);
	}

	@Test
	public void findAsps() throws Exception {
		call("name", () -> dao.findAsps("ASPIRIN", null));
		call("registration number", () -> dao.findAsps("1-200", null));
		call("name of a substance", () -> dao.findAsps("paracet", null));
		call("ATC code of two products", () -> dao.findAsps("n02ba01", null));
		// has neither a substance nor an ATC code:
		call("product without substances", () -> dao.findAsps("water", null));
		call("product without ATC code", () -> dao.findAsps("saline", null));
		call("no name", () -> dao.findAsps(null, null));
		call("no name, limit 2", () -> dao.findAsps("", 2));
	}

	@Test
	public void findAspNames() throws Exception {
		call("name", () -> dao.findAspNames("aspirin", null));
		call("name of a substance, limit 1", () -> dao.findAspNames("acetyl", 1));
		call("no name", () -> dao.findAspNames(null, null));
	}

	@Test
	public void getMedicationCount() throws Exception {
		call("revision", () -> dao.getMedicationCount(ASP_REVISION));
		call("old revision", () -> dao.getMedicationCount(ASP_REVISION_OLD));
		call("no revision", () -> dao.getMedicationCount(null));
	}
}
