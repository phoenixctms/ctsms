// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.StreetDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StreetDaoFinderTest extends FinderTestBase {

	private StreetDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StreetDao.class);
	}

	@Test
	public void findStreets() throws Exception {
		call("all", () -> dao.findStreets(null, null, null, null, null));
		call("no street, limit 2", () -> dao.findStreets("", "", "", "", 2));
		call("street", () -> dao.findStreets(null, null, null, "MAIN", null));
		call("country, city", () -> dao.findStreets("AUSTRIA", null, "Graz", null, null));
		call("zip code, street", () -> dao.findStreets(null, "8010", null, "lane", null));
	}

	@Test
	public void findStreetsByProvince() throws Exception {
		call("all", () -> dao.findStreets(null, null, null, null, null, null));
		call("empty arguments, limit 2", () -> dao.findStreets("", "", "", "", "", 2));
		call("province", () -> dao.findStreets(null, "Styria", null, null, null, null));
		call("country, zip code, city, street", () -> dao.findStreets("AUSTRIA", "Styria", "8020", "Graz", "road", null));
	}

	@Test
	public void findStreetNames() throws Exception {
		call("all", () -> dao.findStreetNames(null, null, null, null, null));
		call("street, limit 1", () -> dao.findStreetNames(null, null, null, "a", 1));
		call("country, zip code, city", () -> dao.findStreetNames("AUSTRIA", "8010", "Graz", null, null));
	}

	@Test
	public void findStreetNamesByProvince() throws Exception {
		call("all", () -> dao.findStreetNames(null, null, null, null, null, null));
		call("province, street", () -> dao.findStreetNames(null, "Styria", null, null, "road", null));
		call("country, province, zip code, city, limit 1", () -> dao.findStreetNames("AUSTRIA", "Styria", "8010", "Graz", null, 1));
	}

	@Test
	public void findZipCodes() throws Exception {
		call("all", () -> dao.findZipCodes(null, null, null, null, null));
		call("zip code, limit 1", () -> dao.findZipCodes(null, "80", null, null, 1));
		call("country, city, street", () -> dao.findZipCodes("AUSTRIA", null, "Graz", "Park lane", null));
	}

	@Test
	public void findZipCodesByProvince() throws Exception {
		call("all", () -> dao.findZipCodes(null, null, null, null, null, null));
		call("province, zip code", () -> dao.findZipCodes(null, "Bavaria", "80", null, null, null));
		call("country, province, city, street, limit 1", () -> dao.findZipCodes("AUSTRIA", "Styria", "", "Graz", "Station road", 1));
	}
}
