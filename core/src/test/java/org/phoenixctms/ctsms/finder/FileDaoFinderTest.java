// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_INTEGER;
import static org.phoenixctms.ctsms.finder.FinderDataset.FILE_PLAN;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.MASS_MAIL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;

import org.phoenixctms.ctsms.PrincipalStore;
import org.phoenixctms.ctsms.domain.FileDao;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class FileDaoFinderTest extends FinderTestBase {

	private FileDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(FileDao.class);
	}

	private interface FileCall {

		Object call(FileModule module, Long id, String logicalPath, boolean subTree, Boolean approval, Boolean active, Boolean publicFile, Boolean image, String mimeType)
				throws Exception;
	}

	/**
	 * The arguments that the finders of files, their count and the sum of their sizes have in common.
	 */
	private void callFiles(FileCall finder) throws Exception {
		call("all", () -> finder.call(null, null, null, false, null, null, null, null, null));
		call("module", () -> finder.call(FileModule.TRIAL_DOCUMENT, null, "", false, null, null, null, null, ""));
		call("inventory", () -> finder.call(FileModule.INVENTORY_DOCUMENT, INVENTORY_1, null, false, null, null, null, null, null));
		call("staff", () -> finder.call(FileModule.STAFF_DOCUMENT, STAFF_1, null, false, null, null, null, null, null));
		call("course", () -> finder.call(FileModule.COURSE_DOCUMENT, COURSE_1, null, false, null, null, null, null, null));
		call("trial", () -> finder.call(FileModule.TRIAL_DOCUMENT, TRIAL_2, null, false, null, null, null, null, null));
		call("proband", () -> finder.call(FileModule.PROBAND_DOCUMENT, PROBAND_ANNA, null, false, null, null, null, null, null));
		call("mass mail", () -> finder.call(FileModule.MASS_MAIL_DOCUMENT, MASS_MAIL_1, null, false, null, null, null, null, null));
		call("department", () -> finder.call(FileModule.DEPARTMENT_DOCUMENT, DEPARTMENT_A, null, false, null, null, null, null, null));
		call("module without records", () -> finder.call(FileModule.INPUT_FIELD_IMAGE, FIELD_INTEGER, null, false, null, null, null, null, null));
		call("folder", () -> finder.call(FileModule.TRIAL_DOCUMENT, TRIAL_2, "plan", false, null, null, null, null, null));
		call("folder with subfolders", () -> finder.call(FileModule.TRIAL_DOCUMENT, TRIAL_2, "/plan/", true, null, null, null, null, null));
		call("public", () -> finder.call(null, null, null, false, null, null, true, null, null));
		call("not public, images", () -> finder.call(null, null, null, false, null, null, false, true, null));
		call("mime type, no images", () -> finder.call(FileModule.TRIAL_DOCUMENT, null, null, false, null, null, null, false, "application/pdf"));
		call("mime type", () -> finder.call(null, null, null, false, null, null, null, null, "image/png"));
		call("active", () -> finder.call(null, null, null, false, null, true, null, null, null));
		call("not active", () -> finder.call(null, null, null, false, null, false, null, null, null));
		call("no approval, active", () -> finder.call(null, null, null, false, false, true, null, null, null));
		call("approval, active", () -> finder.call(null, null, null, false, true, true, null, null, null));
		call("approval, not active", () -> finder.call(null, null, null, false, true, false, null, null, null));
		setUser(USER_A, STAFF_2);
		call("approval, active, user with an identity of another department", () -> finder.call(null, null, null, false, true, true, null, null, null));
		setUser(USER_A, null);
		call("approval, active, without a user", () -> {
			PrincipalStore.set(null);
			return finder.call(null, null, null, false, true, true, null, null, null);
		});
	}

	@Test
	public void findByExternalFileName() throws Exception {
		call("file", () -> dao.findByExternalFileName("external/5215"));
		call("none", () -> dao.findByExternalFileName("x"));
	}

	@Test
	public void findData() throws Exception {
		call("file", () -> dao.findData(FILE_PLAN));
		call("file without data", () -> dao.findData(5211l));
		call("none", () -> dao.findData(1l));
		call("no id", () -> dao.findData(null));
	}

	@Test
	public void findFileFolders() throws Exception {
		call("presets", null, psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, null, null, false, null, null, null, null, psf));
		call("trial", null, psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, TRIAL_2, "", false, null, null, null, null, psf));
		call("trial, folder", null, psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, TRIAL_2, "/plan/", false, null, null, null, null, psf));
		// without the folders of /planxa/ and /plan/a/, _ stands for itself only:
		call("trial, folder with underscore", null, psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, TRIAL_2, "/plan_a/", false, null, null, null, null, psf));
		call("trial, begin of a folder", null, psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, TRIAL_2, "/pl", true, null, null, null, null, psf));
		call("trial, begin of a folder with underscore", null, psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, TRIAL_2, "/plan_", true, null, null, null, null, psf));
		call("trial, active", null, psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, TRIAL_2, null, false, null, true, null, null, psf));
		call("trial, approval, active, not public, no images", null, psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, TRIAL_2, null, false, true, true, false, false, psf));
		call("trial, filtered by title", psf(0, 1, "title", true, "title", "f"), psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, TRIAL_2, null, false, null, null, null, null, psf));
		call("trial, page without filter", psf(0, 1, "title", true), psf -> dao.findFileFolders(FileModule.TRIAL_DOCUMENT, TRIAL_2, null, false, null, null, null, null, psf));
		// the presets reach the limit, so the folder of the file is left out if it is the last one by name:
		call("staff, limit reached", null, psf -> dao.findFileFolders(FileModule.STAFF_DOCUMENT, STAFF_1, null, true, null, null, null, null, psf));
		call("staff, limit reached, folder of the file is the first", null,
				psf -> dao.findFileFolders(FileModule.STAFF_DOCUMENT, STAFF_2, null, true, null, null, null, null, psf));
		call("staff, no limit", null, psf -> dao.findFileFolders(FileModule.STAFF_DOCUMENT, STAFF_1, null, false, null, null, null, null, psf));
	}

	@Test
	public void findFiles() throws Exception {
		callFiles((module, id, logicalPath, subTree, approval, active, publicFile, image, mimeType) -> dao.findFiles(module, id, logicalPath, subTree, approval, active, publicFile, image,
				mimeType, null));
		call("trial, second page by title", psf(2, 2, "title", true), psf -> dao.findFiles(FileModule.TRIAL_DOCUMENT, TRIAL_2, null, false, null, null, null, null, null, psf));
		call("images, filtered by mime type", psf(null, null, "title", true, "contentType.mimeType", "png"),
				psf -> dao.findFiles(null, null, null, false, null, null, null, true, null, psf));
	}

	@Test
	public void getCount() throws Exception {
		callFiles((module, id, logicalPath, subTree, approval, active, publicFile, image, mimeType) -> dao.getCount(module, id, logicalPath, subTree, approval, active, publicFile, image,
				mimeType));
	}

	@Test
	public void getCountByExternalFileName() throws Exception {
		call("file", () -> dao.getCount("external/5215"));
		call("none", () -> dao.getCount("x"));
	}

	@Test
	public void getCountSafe() throws Exception {
		callFiles((module, id, logicalPath, subTree, approval, active, publicFile, image, mimeType) -> dao.getCountSafe(module, id, logicalPath, subTree, approval, active, publicFile,
				image, mimeType, 4));
	}

	@Test
	public void getFileSizeSum() throws Exception {
		callFiles((module, id, logicalPath, subTree, approval, active, publicFile, image, mimeType) -> dao.getFileSizeSum(module, id, logicalPath, subTree, approval, active, publicFile,
				image, mimeType));
	}
}
