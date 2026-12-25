// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.MASS_MAIL_STATUS_DRAFT;
import static org.phoenixctms.ctsms.finder.FinderDataset.MASS_MAIL_STATUS_SENDING;

import org.phoenixctms.ctsms.domain.MassMailStatusTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class MassMailStatusTypeDaoFinderTest extends FinderTestBase {

	private MassMailStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(MassMailStatusTypeDao.class);
	}

	@Test
	public void findInitialStates() throws Exception {
		call("all", () -> dao.findInitialStates());
	}

	@Test
	public void findTransitions() throws Exception {
		call("three, itself among them", () -> dao.findTransitions(MASS_MAIL_STATUS_DRAFT));
		call("none", () -> dao.findTransitions(MASS_MAIL_STATUS_SENDING));
		call("unknown id", () -> dao.findTransitions(1l));
	}
}
