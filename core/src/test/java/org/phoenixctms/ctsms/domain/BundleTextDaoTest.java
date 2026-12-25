// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.domain;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.phoenixctms.ctsms.vo.BundleTextOutVO;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * The finders of the texts with and without a department, in the database of CTSMS_PROPERTIES. It needs a database with at
 * least two departments, so it is skipped unless it is asked for; everything it writes is rolled back:
 *
 * <pre>
 * JAVA_TOOL_OPTIONS="-Dctsms.test.database=true" tools/selenium/run.sh unit -Dtest=BundleTextDaoTest
 * </pre>
 */
public class BundleTextDaoTest {

	private static final TextBundle BUNDLE = TextBundle.JOURNAL_EXCEL_LABELS; // files only, unless it is edited for a department
	private ClassPathXmlApplicationContext context;
	private BundleTextDao bundleTextDao;
	private DepartmentDao departmentDao;
	private FileDao fileDao;
	private TransactionTemplate transactionTemplate;

	private interface Work {

		void run(Department a, Department b) throws Exception;
	}

	@BeforeClass
	public void setUp() {
		if (!Boolean.getBoolean("ctsms.test.database")) {
			throw new SkipException("no database (ctsms.test.database)");
		}
		context = new ClassPathXmlApplicationContext(new String[] { "/applicationContextTest.xml" });
		bundleTextDao = context.getBean("bundleTextDao", BundleTextDao.class);
		departmentDao = context.getBean("departmentDao", DepartmentDao.class);
		fileDao = context.getBean("fileDao", FileDao.class);
		transactionTemplate = new TransactionTemplate(context.getBean("transactionManager", PlatformTransactionManager.class));
	}

	@AfterClass(alwaysRun = true)
	public void tearDown() {
		if (context != null) {
			context.close();
		}
	}

	private void rollback(Work work) {
		transactionTemplate.execute((TransactionStatus status) -> {
			status.setRollbackOnly();
			Iterator<Department> it = departmentDao.loadAll().iterator();
			try {
				work.run(it.next(), it.next());
			} catch (RuntimeException e) {
				throw e;
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
			return null;
		});
	}

	private BundleText create(String locale, Department department, long version, String text) {
		BundleText revision = BundleText.Factory.newInstance();
		revision.setBundle(BUNDLE);
		revision.setLocale(locale);
		revision.setDepartment(department);
		revision.setVersion(version);
		revision.setText(text);
		revision.setModifiedTimestamp(new Timestamp(System.currentTimeMillis()));
		return bundleTextDao.create(revision, LockMode.NONE);
	}

	private static String texts(Collection<BundleText> revisions) {
		StringBuilder result = new StringBuilder();
		for (BundleText revision : revisions) {
			if (BUNDLE.equals(revision.getBundle())) {
				result.append(revision.getText()).append(' ');
			}
		}
		return result.toString().trim();
	}

	@Test
	public void testFinders() {
		rollback((a, b) -> {
			long count = bundleTextDao.getCount();
			create("", null, 0l, "all0");
			create("", null, 1l, "all1");
			create("de", null, 0l, "all_de0");
			create("", a, 0l, "a0");
			create("", a, 1l, "a1");
			create("", a, 2l, "a2");
			create("de", a, 0l, "a_de0");
			BundleText newest = create("", b, 0l, "b0");
			Assert.assertEquals(bundleTextDao.getMaxId(), newest.getId().longValue());
			Assert.assertEquals(bundleTextDao.getCount(), count + 8l);
			Assert.assertEquals(bundleTextDao.findLatest(BUNDLE, "", null).getText(), "all1");
			Assert.assertEquals(bundleTextDao.findLatest(BUNDLE, null, null).getText(), "all1");
			Assert.assertEquals(bundleTextDao.findLatest(BUNDLE, "", a.getId()).getText(), "a2");
			Assert.assertEquals(bundleTextDao.findLatest(BUNDLE, "de", a.getId()).getText(), "a_de0");
			Assert.assertEquals(bundleTextDao.findLatest(BUNDLE, "", b.getId()).getText(), "b0");
			Assert.assertNull(bundleTextDao.findLatest(BUNDLE, "de", b.getId()));
			Assert.assertEquals(texts(bundleTextDao.findRevisions(BUNDLE, null, null)), "all0 all1 all_de0");
			Assert.assertEquals(texts(bundleTextDao.findRevisions(BUNDLE, "", a.getId())), "a0 a1 a2");
			Assert.assertEquals(texts(bundleTextDao.findByDepartment(b.getId())), "b0");
			int found = 0;
			for (BundleText latest : bundleTextDao.findAllLatest()) {
				Department department = latest.getDepartment();
				BundleText expected = bundleTextDao.findLatest(latest.getBundle(), latest.getLocale(), department != null ? department.getId() : null);
				Assert.assertTrue(Objects.equals(latest.getId(), expected.getId()));
				found += BUNDLE.equals(latest.getBundle()) ? 1 : 0;
			}
			Assert.assertEquals(found, 5);
		});
	}

	@Test
	public void testUniqueWithoutDepartment() {
		rollback((a, b) -> {
			create("", null, 0l, "all0");
			create("", a, 0l, "a0");
			Assert.assertThrows(DataIntegrityViolationException.class, () -> create("", null, 0l, "again"));
		});
	}

	@Test
	public void testUniqueWithDepartment() {
		rollback((a, b) -> {
			create("", a, 0l, "a0");
			create("", b, 0l, "b0");
			Assert.assertThrows(DataIntegrityViolationException.class, () -> create("", a, 0l, "again"));
		});
	}

	@Test
	public void testValueObjects() {
		rollback((a, b) -> {
			BundleTextOutVO out = bundleTextDao.toBundleTextOutVO(create("", a, 0l, "a0"));
			Assert.assertEquals(out.getDepartment().getId(), a.getId());
			Assert.assertNull(bundleTextDao.toBundleTextOutVO(create("", null, 0l, "all0")).getDepartment());
			BundleTextInVO in = new BundleTextInVO();
			in.setBundle(BUNDLE);
			in.setDepartmentId(b.getId());
			Assert.assertEquals(bundleTextDao.bundleTextInVOToEntity(in).getDepartment().getId(), b.getId());
		});
	}

	@Test
	public void testFilesOfDepartment() {
		rollback((a, b) -> Assert.assertEquals(fileDao.getCount(FileModule.DEPARTMENT_DOCUMENT, a.getId(), null, false, null, null, null, null, null), 0l));
	}
}
