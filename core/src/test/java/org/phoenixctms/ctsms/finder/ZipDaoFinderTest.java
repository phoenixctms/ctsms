// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.ZipDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ZipDaoFinderTest extends FinderTestBase {

	private ZipDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ZipDao.class);
	}

	@Test
	public void findZips() throws Exception {
		call("all", () -> dao.findZips(null, null, null, null));
		call("country", () -> dao.findZips("ustr", null, null, null));
		call("zip code, city, limit 1", () -> dao.findZips("", "80", "a", 1));
	}

	@Test
	public void findZipsByProvince() throws Exception {
		call("all", () -> dao.findZips(null, null, null, null, null));
		call("province", () -> dao.findZips(null, "STYR", null, null, null));
		call("country, province, zip code, city, limit 1", () -> dao.findZips("AUSTRIA", "Styria", "80", "Graz", 1));
	}

	@Test
	public void findZipCodes() throws Exception {
		call("all", () -> dao.findZipCodes(null, null, null, null));
		call("country", () -> dao.findZipCodes("ustr", null, null, null));
		call("zip code, city, limit 1", () -> dao.findZipCodes("", "80", "a", 1));
	}

	@Test
	public void findZipCodesByProvince() throws Exception {
		call("all", () -> dao.findZipCodes(null, null, null, null, null));
		call("province", () -> dao.findZipCodes(null, "STYR", null, null, null));
		call("country, province, zip code, city, limit 1", () -> dao.findZipCodes("AUSTRIA", "Styria", "80", "Graz", 1));
	}

	@Test
	public void findCityNames() throws Exception {
		call("all", () -> dao.findCityNames(null, null, null, null));
		call("country", () -> dao.findCityNames("ustr", null, null, null));
		call("zip code, city, limit 1", () -> dao.findCityNames("", "80", "a", 1));
	}

	@Test
	public void findCityNamesByProvince() throws Exception {
		call("all", () -> dao.findCityNames(null, null, null, null, null));
		call("province", () -> dao.findCityNames(null, "STYR", null, null, null));
		call("country, province, zip code, city, limit 1", () -> dao.findCityNames("AUSTRIA", "Styria", "80", "Graz", 1));
	}

	@Test
	public void findProvinces() throws Exception {
		call("all", () -> dao.findProvinces(null, null, null, null, null));
		call("province", () -> dao.findProvinces(null, "a", null, null, null));
		call("zip code, limit 1", () -> dao.findProvinces("", "", "80", "", 1));
	}
}
