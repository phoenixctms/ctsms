// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.LECTURER_COMPETENCE_HIDDEN;

import org.phoenixctms.ctsms.domain.LecturerCompetenceDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class LecturerCompetenceDaoFinderTest extends FinderTestBase {

	private LecturerCompetenceDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(LecturerCompetenceDao.class);
	}

	@Test
	public void findByVisibleId() throws Exception {
		call("all", () -> dao.findByVisibleId(null, null));
		call("visible", () -> dao.findByVisibleId(true, null));
		call("not visible", () -> dao.findByVisibleId(false, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleId(true, LECTURER_COMPETENCE_HIDDEN));
		call("id only", () -> dao.findByVisibleId(null, LECTURER_COMPETENCE_HIDDEN));
	}
}
