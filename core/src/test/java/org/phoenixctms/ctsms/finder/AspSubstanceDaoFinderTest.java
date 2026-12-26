// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ASP_REVISION;
import static org.phoenixctms.ctsms.finder.FinderDataset.ASP_REVISION_OLD;

import org.phoenixctms.ctsms.domain.AspSubstanceDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AspSubstanceDaoFinderTest extends FinderTestBase {

	private AspSubstanceDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(AspSubstanceDao.class);
	}

	@Test
	public void findAspSubstances() throws Exception {
		call("name", () -> dao.findAspSubstances("ACID", null));
		call("name of a product", () -> dao.findAspSubstances("thoma", null));
		call("registration number", () -> dao.findAspSubstances("1-300", null));
		call("ATC code of two products", () -> dao.findAspSubstances("n02ba01", null));
		call("substance without product", () -> dao.findAspSubstances("without", null));
		call("substance without ATC code", () -> dao.findAspSubstances("sodium", null));
		call("no name, limit 2", () -> dao.findAspSubstances(null, 2));
	}

	@Test
	public void findAspSubstanceNames() throws Exception {
		call("name", () -> dao.findAspSubstanceNames("para", null));
		call("name of a product, limit 1", () -> dao.findAspSubstanceNames("thoma", 1));
		call("no name", () -> dao.findAspSubstanceNames("", null));
	}

	@Test
	public void getMedicationCount() throws Exception {
		call("revision", () -> dao.getMedicationCount(ASP_REVISION));
		call("old revision", () -> dao.getMedicationCount(ASP_REVISION_OLD));
		call("no revision", () -> dao.getMedicationCount(null));
	}
}
