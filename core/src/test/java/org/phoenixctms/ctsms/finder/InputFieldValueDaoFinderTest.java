// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.FILE_PLAN;
import static org.phoenixctms.ctsms.finder.FinderDataset.SMOKER_NEVER;
import static org.phoenixctms.ctsms.finder.FinderDataset.UNIT_KILOGRAM;

import org.phoenixctms.ctsms.domain.InputFieldValueDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InputFieldValueDaoFinderTest extends FinderTestBase {

	private InputFieldValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InputFieldValueDao.class);
	}

	@Test
	public void findTextValues() throws Exception {
		call("all", () -> dao.findTextValues(null, null));
		call("infix", () -> dao.findTextValues("SUGAR", null));
		call("empty infix, limit 1", () -> dao.findTextValues("", 1));
	}

	@Test
	public void getCount() throws Exception {
		call("all with a selection", () -> dao.getCount(null));
		call("selection set value", () -> dao.getCount(SMOKER_NEVER));
	}

	@Test
	public void getUnitCount() throws Exception {
		call("all with a unit", () -> dao.getUnitCount(null));
		call("unit", () -> dao.getUnitCount(UNIT_KILOGRAM));
	}

	@Test
	public void getFileValueCount() throws Exception {
		call("all with a file", () -> dao.getFileValueCount(null));
		call("file", () -> dao.getFileValueCount(FILE_PLAN));
		call("none", () -> dao.getFileValueCount(0l));
	}
}
