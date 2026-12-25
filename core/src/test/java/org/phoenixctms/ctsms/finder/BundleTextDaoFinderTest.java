// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;

import org.phoenixctms.ctsms.domain.BundleTextDao;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class BundleTextDaoFinderTest extends FinderTestBase {

	private BundleTextDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(BundleTextDao.class);
	}

	@Test
	public void findLatest() throws Exception {
		call("locale", () -> dao.findLatest(TextBundle.CV_PDF_LABELS, "de", null));
		call("no locale", () -> dao.findLatest(TextBundle.CV_PDF_LABELS, null, null));
		call("department", () -> dao.findLatest(TextBundle.CV_PDF_LABELS, "de", DEPARTMENT_A));
		call("department, empty locale", () -> dao.findLatest(TextBundle.CV_PDF_LABELS, "", DEPARTMENT_A));
		call("none", () -> dao.findLatest(TextBundle.CV_PDF_LABELS, "fr", null));
	}

	@Test
	public void findRevisions() throws Exception {
		call("all locales", () -> dao.findRevisions(TextBundle.CV_PDF_LABELS, null, null));
		call("locale", () -> dao.findRevisions(TextBundle.CV_PDF_LABELS, "de", null));
		call("empty locale", () -> dao.findRevisions(TextBundle.CV_PDF_LABELS, "", null));
		call("department", () -> dao.findRevisions(TextBundle.CV_PDF_LABELS, null, DEPARTMENT_A));
	}

	@Test
	public void findAllLatest() throws Exception {
		// texts of the same bundle and locale have no defined order, the callers put them into a map:
		call("ids, sorted", () -> dao.findAllLatest().stream().map(text -> text.getId()).sorted().toList());
	}

	@Test
	public void findByDepartment() throws Exception {
		call("department", () -> dao.findByDepartment(DEPARTMENT_A));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount());
	}

	@Test
	public void getMaxId() throws Exception {
		call("all", () -> dao.getMaxId());
	}
}
