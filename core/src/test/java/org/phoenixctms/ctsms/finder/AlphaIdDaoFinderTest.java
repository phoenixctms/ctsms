// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ALPHA_ID_REVISION;
import static org.phoenixctms.ctsms.finder.FinderDataset.ALPHA_ID_REVISION_OLD;

import org.phoenixctms.ctsms.domain.AlphaIdDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AlphaIdDaoFinderTest extends FinderTestBase {

	private AlphaIdDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(AlphaIdDao.class);
	}

	@Test
	public void findAlphaIds() throws Exception {
		call("text", () -> dao.findAlphaIds("CHOL", null));
		call("primary code", () -> dao.findAlphaIds("a00.1", null));
		call("part of a code", () -> dao.findAlphaIds("A00", null));
		call("no text, limit 2", () -> dao.findAlphaIds(null, 2));
		call("same text", () -> dao.findAlphaIds("typhoid", null));
		call("same text, limit 1", () -> dao.findAlphaIds("typhoid", 1));
	}

	@Test
	public void findAlphaIdTexts() throws Exception {
		call("text", () -> dao.findAlphaIdTexts("chol", null));
		call("code of two with the same text", () -> dao.findAlphaIdTexts("A01.0", null));
		call("no text, limit 2", () -> dao.findAlphaIdTexts("", 2));
	}

	@Test
	public void findAlphaIdCodes() throws Exception {
		call("prefix", () -> dao.findAlphaIdCodes("a00", null));
		call("no prefix", () -> dao.findAlphaIdCodes(null, null));
		call("no prefix, limit 1", () -> dao.findAlphaIdCodes("", 1));
	}

	@Test
	public void getDiagnosisCount() throws Exception {
		call("revision", () -> dao.getDiagnosisCount(ALPHA_ID_REVISION));
		call("old revision", () -> dao.getDiagnosisCount(ALPHA_ID_REVISION_OLD));
		call("no revision", () -> dao.getDiagnosisCount(null));
	}
}
