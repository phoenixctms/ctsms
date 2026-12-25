// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CATEGORY_ANIMAL;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CATEGORY_KEEP;

import org.phoenixctms.ctsms.domain.ProbandCategoryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandCategoryDaoFinderTest extends FinderTestBase {

	private ProbandCategoryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandCategoryDao.class);
	}

	@Test
	public void findByPersonAnimalId() throws Exception {
		call("all", () -> dao.findByPersonAnimalId(null, null, null));
		call("person", () -> dao.findByPersonAnimalId(true, null, null));
		call("person, or the id of one for animals", () -> dao.findByPersonAnimalId(true, null, PROBAND_CATEGORY_ANIMAL));
		call("animal", () -> dao.findByPersonAnimalId(null, true, null));
		call("animal, or the id of one for persons", () -> dao.findByPersonAnimalId(null, true, PROBAND_CATEGORY_KEEP));
		call("person, not animal", () -> dao.findByPersonAnimalId(true, false, null));
		call("id only, ignored", () -> dao.findByPersonAnimalId(null, null, PROBAND_CATEGORY_ANIMAL));
	}

	@Test
	public void findPreset() throws Exception {
		call("person", () -> dao.findPreset(false, true));
		call("animal", () -> dao.findPreset(false, false));
		call("person, signup", () -> dao.findPreset(true, true));
		call("animal, signup, none", () -> dao.findPreset(true, false));
	}
}
