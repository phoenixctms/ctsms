// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.TRAINING_RECORD_SECTION_HIDDEN;

import org.phoenixctms.ctsms.domain.TrainingRecordSectionDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TrainingRecordSectionDaoFinderTest extends FinderTestBase {

	private TrainingRecordSectionDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TrainingRecordSectionDao.class);
	}

	@Test
	public void findByVisibleIdSorted() throws Exception {
		call("all", () -> dao.findByVisibleIdSorted(null, null));
		call("visible", () -> dao.findByVisibleIdSorted(true, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleIdSorted(true, TRAINING_RECORD_SECTION_HIDDEN));
		call("id only", () -> dao.findByVisibleIdSorted(null, TRAINING_RECORD_SECTION_HIDDEN));
	}
}
