// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_STATUS_COUNT;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_STATUS_NO_COUNT;

import org.phoenixctms.ctsms.domain.ProbandListStatusTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandListStatusTypeDaoFinderTest extends FinderTestBase {

	private ProbandListStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandListStatusTypeDao.class);
	}

	@Test
	public void findByPerson() throws Exception {
		call("all", () -> dao.findByPerson(null));
		call("person", () -> dao.findByPerson(true));
		call("animal", () -> dao.findByPerson(false));
	}

	@Test
	public void findInitialStates() throws Exception {
		call("all", () -> dao.findInitialStates(null, null));
		call("signup", () -> dao.findInitialStates(true, null));
		call("not signup, person", () -> dao.findInitialStates(false, true));
	}

	@Test
	public void findTransitions() throws Exception {
		call("two, itself among them", () -> dao.findTransitions(LIST_STATUS_COUNT));
		call("none", () -> dao.findTransitions(LIST_STATUS_NO_COUNT));
		call("unknown id", () -> dao.findTransitions(1l));
	}
}
