// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

import org.phoenixctms.ctsms.domain.BundleText;
import org.phoenixctms.ctsms.domain.BundleTextDao;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.CryptoUtil_keyDerivationTest;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.springframework.transaction.PlatformTransactionManager;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The texts of a department are kept apart from the ones for all departments, when they are saved and when they are looked up.
 */
public class BundleTextRevisionsTest {

	private static final TextBundle BUNDLE = TextBundle.CV_PDF_LABELS;
	private static final String BASENAME = "ctsms-cv-pdf-labels";
	private static final Timestamp NOW = new Timestamp(0l);
	private ArrayList<BundleText> revisions;
	private BundleTextDao bundleTextDao;
	private InputFieldL10nOverlay overlay;
	private long ids;

	private static <T> T proxy(Class<T> type, InvocationHandler handler) {
		return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class[] { type }, handler));
	}

	private static Department department(long id) {
		Department department = Department.Factory.newInstance();
		department.setId(id);
		return department;
	}

	private static Long getDepartmentId(BundleText revision) {
		return revision.getDepartment() != null ? revision.getDepartment().getId() : null;
	}

	private static BundleTextInVO in(Long departmentId, String text, Long version, String originalText) {
		BundleTextInVO in = new BundleTextInVO();
		in.setBundle(BUNDLE);
		in.setDepartmentId(departmentId);
		in.setText(text);
		in.setVersion(version);
		in.setOriginalText(originalText);
		return in;
	}

	private BundleText findLatest(TextBundle bundle, String locale, Long departmentId) {
		BundleText latest = null;
		for (BundleText revision : revisions) {
			if (revision.getBundle() == bundle && revision.getLocale().equals(locale) && Objects.equals(getDepartmentId(revision), departmentId)
					&& (latest == null || revision.getVersion() > latest.getVersion())) {
				latest = revision;
			}
		}
		return latest;
	}

	private BundleText save(Department department, String text, Long version, String originalText) throws Exception {
		return BundleTextRevisions.save(in(department != null ? department.getId() : null, text, version, originalText), department, bundleTextDao, NOW, null, null)
				.getRevision();
	}

	private void add(Department department, long version, String text) {
		BundleText revision = BundleText.Factory.newInstance();
		revision.setId(++ids);
		revision.setBundle(BUNDLE);
		revision.setLocale("");
		revision.setDepartment(department);
		revision.setVersion(version);
		revision.setText(text);
		revisions.add(revision);
	}

	@BeforeMethod
	public void setUp() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		Constructor<L10nUtil> l10n = L10nUtil.class.getDeclaredConstructor();
		l10n.setAccessible(true);
		l10n.newInstance().setCvPdfLabelsBundleBasename(BASENAME);
		ids = 0l;
		revisions = new ArrayList<BundleText>();
		bundleTextDao = proxy(BundleTextDao.class, (proxy, method, args) -> {
			switch (method.getName()) {
				case "findLatest":
					return findLatest((TextBundle) args[0], (String) args[1], (Long) args[2]);
				case "findAllLatest":
					ArrayList<BundleText> result = new ArrayList<BundleText>();
					for (BundleText revision : revisions) {
						if (revision == findLatest(revision.getBundle(), revision.getLocale(), getDepartmentId(revision))) {
							result.add(revision);
						}
					}
					return result;
				case "getCount":
					return (long) revisions.size();
				case "getMaxId":
					return revisions.stream().mapToLong(BundleText::getId).max().orElse(0l);
				case "create":
					((BundleText) args[0]).setId(++ids);
					revisions.add((BundleText) args[0]);
					return args[0];
				case "refresh":
					return null;
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
	}

	private void initOverlay() {
		overlay = new InputFieldL10nOverlay();
		overlay.setBundleTextDao(bundleTextDao);
		overlay.setTransactionManager(proxy(PlatformTransactionManager.class, (proxy, method, args) -> null));
		overlay.setReloadInterval(0l);
		overlay.init();
	}

	@AfterMethod(alwaysRun = true)
	public void tearDown() {
		if (overlay != null) {
			overlay.destroy();
			overlay = null;
		}
		BundleControl.setOverlayProvider(null);
		InputFieldL10nOverlay.clearResourceBundleCache();
	}

	@Test
	public void testRevisionsPerDepartment() throws Exception {
		initOverlay();
		Department a = department(1l);
		Department b = department(2l);
		Assert.assertEquals(save(null, "x=all", null, null).getVersion(), 0l);
		Assert.assertEquals(save(a, "x=a", null, null).getVersion(), 0l);
		Assert.assertEquals(save(a, "x=a2", 0l, "x=a").getVersion(), 1l);
		Assert.assertEquals(save(b, "x=b", null, null).getVersion(), 0l);
		Assert.assertEquals(revisions.size(), 4);
		Assert.assertEquals(findLatest(BUNDLE, "", null).getText(), "x=all");
		Assert.assertEquals(findLatest(BUNDLE, "", 1l).getText(), "x=a2");
		Assert.assertEquals(overlay.getDepartmentText(BUNDLE, "", 1l), "x=a2");
		Assert.assertEquals(overlay.getDepartmentText(BUNDLE, null, 2l), "x=b");
		Assert.assertEquals(overlay.getOverlay(BASENAME, Locale.ROOT), "x=all");
	}

	/**
	 * Two saves based on the same revision: merged within the department.
	 */
	@Test
	public void testMergePerDepartment() throws Exception {
		initOverlay();
		Department a = department(1l);
		save(null, "x=all\ny=all", null, null);
		save(a, "x=a\ny=a", null, null);
		save(a, "x=a2\ny=a", 0l, "x=a\ny=a");
		save(a, "x=a\ny=a3", 0l, "x=a\ny=a");
		Assert.assertEquals(InputFieldL10nTextUtil.parse(findLatest(BUNDLE, "", 1l).getText()).toString(), "{x=a2, y=a3}");
		Assert.assertEquals(findLatest(BUNDLE, "", null).getText(), "x=all\ny=all");
	}

	/**
	 * E.g. a department text given to a method that saves the texts for all departments.
	 */
	@Test
	public void testOtherDepartmentRefused() throws Exception {
		Department[] departments = new Department[] { null, department(2l) };
		for (Department department : departments) {
			try {
				BundleTextRevisions.save(in(1l, "x=a", null, null), department, bundleTextDao, NOW, null, null);
				Assert.fail("saved");
			} catch (ServiceException e) {
				Assert.assertEquals(e.getErrorCode(), ServiceExceptionCodes.INVALID_DEPARTMENT_ID);
			}
		}
		Assert.assertEquals(revisions.size(), 0);
	}

	@Test
	public void testOverlaySnapshot() throws Exception {
		add(null, 0l, "x=all0");
		add(null, 1l, "x=all1");
		add(department(1l), 0l, "x=a0");
		initOverlay();
		Assert.assertEquals(overlay.getOverlay(BASENAME, Locale.ROOT), "x=all1");
		Assert.assertEquals(overlay.getDepartmentText(BUNDLE, "", 1l), "x=a0");
		Assert.assertNull(overlay.getDepartmentText(BUNDLE, "", 2l));
		Assert.assertNull(overlay.getDepartmentText(BUNDLE, "de", 1l));
		Assert.assertNull(overlay.getDepartmentText(BUNDLE, "", null));
		// a revision older than the installed one is not taken:
		overlay.update(BUNDLE, "", 1l, "x=a5", 5l);
		overlay.update(BUNDLE, "", 1l, "x=a4", 4l);
		Assert.assertEquals(overlay.getDepartmentText(BUNDLE, "", 1l), "x=a5");
		Assert.assertEquals(CommonUtil.getBundle(BASENAME, Locale.ROOT).getString("x"), "all1");
	}

	/**
	 * Another JVM saved a text for all departments and deleted a department between two checks, so the number of revisions is
	 * the same.
	 */
	@Test
	public void testReloadAfterDepartmentDeletion() throws Exception {
		add(null, 0l, "x=all0");
		add(department(1l), 0l, "x=a0");
		initOverlay();
		Assert.assertEquals(CommonUtil.getBundle(BASENAME, Locale.ROOT).getString("x"), "all0");
		revisions.remove(1);
		add(null, 1l, "x=all1");
		Method reload = InputFieldL10nOverlay.class.getDeclaredMethod("reload", boolean.class);
		reload.setAccessible(true);
		reload.invoke(overlay, false);
		Assert.assertEquals(overlay.getOverlay(BASENAME, Locale.ROOT), "x=all1");
		Assert.assertEquals(CommonUtil.getBundle(BASENAME, Locale.ROOT).getString("x"), "all1");
	}

	/**
	 * A text of a department for a bundle without a text for all departments does not reach the bundle.
	 */
	@Test
	public void testDepartmentTextNotInBundle() throws Exception {
		add(department(1l), 0l, "x=a0");
		initOverlay();
		Assert.assertNull(overlay.getOverlay(BASENAME, Locale.ROOT));
		Assert.assertFalse(CommonUtil.getBundle(BASENAME, Locale.ROOT).containsKey("x"));
	}
}
