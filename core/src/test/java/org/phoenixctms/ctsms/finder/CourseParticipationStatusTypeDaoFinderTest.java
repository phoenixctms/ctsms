// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.PARTICIPATION_CANCELLED;
import static org.phoenixctms.ctsms.finder.FinderDataset.PARTICIPATION_REGISTERED;

import org.phoenixctms.ctsms.domain.CourseParticipationStatusTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CourseParticipationStatusTypeDaoFinderTest extends FinderTestBase {

	private CourseParticipationStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CourseParticipationStatusTypeDao.class);
	}

	@Test
	public void findInitialStates() throws Exception {
		call("admin", () -> dao.findInitialStates(true, false));
		call("admin, self registration", () -> dao.findInitialStates(true, true));
		call("user", () -> dao.findInitialStates(false, false));
		call("user, self registration", () -> dao.findInitialStates(false, true));
	}

	@Test
	public void findTransitions() throws Exception {
		call("admin", () -> dao.findTransitions(PARTICIPATION_REGISTERED, true, false));
		call("admin, self registration", () -> dao.findTransitions(PARTICIPATION_REGISTERED, true, true));
		call("user", () -> dao.findTransitions(PARTICIPATION_REGISTERED, false, false));
		call("user, self registration", () -> dao.findTransitions(PARTICIPATION_REGISTERED, false, true));
		call("none", () -> dao.findTransitions(PARTICIPATION_CANCELLED, true, false));
		call("unknown id", () -> dao.findTransitions(1l, true, false));
	}
}
