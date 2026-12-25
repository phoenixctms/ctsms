// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ICD_REVISION;
import static org.phoenixctms.ctsms.finder.FinderDataset.ICD_REVISION_OLD;

import org.phoenixctms.ctsms.domain.IcdSystDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class IcdSystDaoFinderTest extends FinderTestBase {

	private IcdSystDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(IcdSystDao.class);
	}

	@Test
	public void findByIcdCode() throws Exception {
		call("primary code", () -> dao.findByIcdCode("A00.0", null, null, ICD_REVISION));
		call("primary code with a mark, old revision", () -> dao.findByIcdCode("A00.0+", null, null, ICD_REVISION_OLD));
		call("optional code", () -> dao.findByIcdCode("", null, "A00.0!", ICD_REVISION));
		call("asterisk code, ignored", () -> dao.findByIcdCode(null, "A00.0*", null, ICD_REVISION));
		call("code of a category that is not a last one", () -> dao.findByIcdCode("A00", null, null, ICD_REVISION));
		call("no code of the ICD", () -> dao.findByIcdCode("cholera", null, "A00.0", ICD_REVISION));
		call("no revision", () -> dao.findByIcdCode("A00.0", null, null, null));
	}

	@Test
	public void getDiagnosisCount() throws Exception {
		call("revision", () -> dao.getDiagnosisCount(ICD_REVISION));
		call("old revision", () -> dao.getDiagnosisCount(ICD_REVISION_OLD));
		call("no revision", () -> dao.getDiagnosisCount(null));
	}
}
