// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_TAG_ANIMAL;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_TAG_PERSON;

import org.phoenixctms.ctsms.domain.ProbandTagDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandTagDaoFinderTest extends FinderTestBase {

	private ProbandTagDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandTagDao.class);
	}

	@Test
	public void findByPersonAnimalIdExcel() throws Exception {
		call("all", () -> dao.findByPersonAnimalIdExcel(null, null, null, null));
		call("person", () -> dao.findByPersonAnimalIdExcel(true, null, null, null));
		call("person, or the id of one for animals", () -> dao.findByPersonAnimalIdExcel(true, null, PROBAND_TAG_ANIMAL, null));
		call("animal", () -> dao.findByPersonAnimalIdExcel(null, true, null, null));
		call("animal, or the id of one for persons", () -> dao.findByPersonAnimalIdExcel(null, true, PROBAND_TAG_PERSON, null));
		call("person, not animal", () -> dao.findByPersonAnimalIdExcel(true, false, null, null));
		call("id only, ignored", () -> dao.findByPersonAnimalIdExcel(null, null, PROBAND_TAG_ANIMAL, null));
		call("excel", () -> dao.findByPersonAnimalIdExcel(null, null, null, true));
		call("person, or the id of one for animals, not excel", () -> dao.findByPersonAnimalIdExcel(true, null, PROBAND_TAG_ANIMAL, false));
	}
}
