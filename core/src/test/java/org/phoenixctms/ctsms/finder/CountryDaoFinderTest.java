// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.CountryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CountryDaoFinderTest extends FinderTestBase {

	private CountryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CountryDao.class);
	}

	@Test
	public void findCountries() throws Exception {
		call("name", () -> dao.findCountries("ustr", null, null));
		call("code", () -> dao.findCountries(null, "g", null));
		call("name and code", () -> dao.findCountries("g", "DE", null));
		call("no arguments, limit 2", () -> dao.findCountries("", "", 2));
	}

	@Test
	public void findCountryNames() throws Exception {
		call("name", () -> dao.findCountryNames("GRE", null));
		call("no name", () -> dao.findCountryNames(null, null));
		call("no name, limit 1", () -> dao.findCountryNames("", 1));
	}
}
