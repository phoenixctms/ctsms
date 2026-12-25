// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import org.phoenixctms.ctsms.domain.MimeTypeDao;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class MimeTypeDaoFinderTest extends FinderTestBase {

	private MimeTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(MimeTypeDao.class);
	}

	@Test
	public void findByMimeTypeModule() throws Exception {
		call("all", () -> dao.findByMimeTypeModule(null, null));
		call("type", () -> dao.findByMimeTypeModule("image/png", null));
		call("type, module", () -> dao.findByMimeTypeModule("image/png", FileModule.STAFF_IMAGE));
		call("empty type, module", () -> dao.findByMimeTypeModule("", FileModule.TRIAL_DOCUMENT));
	}

	@Test
	public void findFileNameExtensions() throws Exception {
		call("all", () -> dao.findFileNameExtensions(null, null));
		call("module", () -> dao.findFileNameExtensions(FileModule.TRIAL_DOCUMENT, null));
		call("module, no images", () -> dao.findFileNameExtensions(FileModule.TRIAL_DOCUMENT, false));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null));
		call("type, module", () -> dao.getCount("image/png", FileModule.TRIAL_DOCUMENT));
		call("empty type", () -> dao.getCount("", null));
	}
}
