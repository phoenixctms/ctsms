// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.BankIdentificationDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class BankIdentificationDaoFinderTest extends FinderTestBase {

	private BankIdentificationDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(BankIdentificationDao.class);
	}

	@Test
	public void findBankIdentifications() throws Exception {
		call("bank code number", () -> dao.findBankIdentifications("120", null, null, null));
		call("BIC", () -> dao.findBankIdentifications(null, "bkau", "", null));
		call("name", () -> dao.findBankIdentifications(null, null, "BANK OF", null));
		call("bank code number, name, limit 1", () -> dao.findBankIdentifications("12", null, "bank", 1));
		call("same name", () -> dao.findBankIdentifications(null, null, "savings", null));
		call("same name, limit 1", () -> dao.findBankIdentifications(null, null, "savings", 1));
	}

	@Test
	public void findBankCodeNumbers() throws Exception {
		call("bank code number", () -> dao.findBankCodeNumbers("2", null, null, null));
		call("no arguments", () -> dao.findBankCodeNumbers(null, null, null, null));
		call("name, limit 1", () -> dao.findBankCodeNumbers(null, null, "savings", 1));
	}

	@Test
	public void findBics() throws Exception {
		call("BIC", () -> dao.findBics(null, "GIBA", null, null));
		call("no arguments", () -> dao.findBics("", "", "", null));
		call("name, limit 1", () -> dao.findBics(null, null, "savings", 1));
	}

	@Test
	public void findBankNames() throws Exception {
		call("two banks with the same name", () -> dao.findBankNames(null, null, "savings", null));
		// with the one that has no BIC:
		call("no arguments", () -> dao.findBankNames(null, null, null, null));
		call("BIC, limit 1", () -> dao.findBankNames(null, "s", null, 1));
	}
}
