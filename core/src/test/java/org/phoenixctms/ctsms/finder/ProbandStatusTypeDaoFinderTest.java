// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_STATUS_TYPE_ANIMAL;

import org.phoenixctms.ctsms.domain.ProbandStatusTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandStatusTypeDaoFinderTest extends FinderTestBase {

	private ProbandStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandStatusTypeDao.class);
	}

	@Test
	public void findByPersonAnimalId() throws Exception {
		call("all", () -> dao.findByPersonAnimalId(null, null, null));
		call("person", () -> dao.findByPersonAnimalId(true, null, null));
		call("person, or the id of one for animals", () -> dao.findByPersonAnimalId(true, null, PROBAND_STATUS_TYPE_ANIMAL));
		call("animal", () -> dao.findByPersonAnimalId(null, true, null));
		call("animal, or the id of one for persons", () -> dao.findByPersonAnimalId(null, true, 6071l));
		call("person, not animal", () -> dao.findByPersonAnimalId(true, false, null));
		call("id only, ignored", () -> dao.findByPersonAnimalId(null, null, PROBAND_STATUS_TYPE_ANIMAL));
	}
}
