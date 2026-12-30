// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.hibernate.SessionFactory;
import org.phoenixctms.ctsms.PrincipalStore;
import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.Staff;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.UserInheritedVO;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.testng.Assert;
import org.testng.IHookCallBack;
import org.testng.IHookable;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Base of the finder tests: a test method per finder, named like it, makes the calls. Each call runs in a transaction and Hibernate session of its own with an empty second
 * level cache. Its result and its SQL are compared with the snapshot of the test class, or written there (see tools/finder-tests/README.md).
 */
public abstract class FinderTestBase implements IHookable {

	interface FinderCall {

		Object call() throws Exception;
	}

	interface PagedFinderCall {

		Object call(PSFVO psf) throws Exception;
	}

	private static final boolean RECORD = "record".equals(System.getProperty("ctsms.finder.mode", "compare"));
	// after a rewrite of the finders the results have to be the same, not the SQL:
	private static final boolean COMPARE_SQL = !"results".equals(System.getProperty("ctsms.finder.compare", "all"));
	private static ClassPathXmlApplicationContext context;
	private FinderSnapshot expected;
	private FinderSnapshot actual;
	private String finder;
	private long userId;
	private Long identityId;
	private VariablePeriod period;
	private ArrayList<String> differences;
	private Set<String> completedFinders;

	private static synchronized ClassPathXmlApplicationContext getContext() throws Exception {
		if (context == null) {
			context = new ClassPathXmlApplicationContext("/applicationContext-finderTest.xml");
		}
		return context;
	}

	protected static <T> T getDao(Class<T> daoInterface) throws Exception {
		String name = daoInterface.getSimpleName();
		// the DAO and its proxy have the same type, the proxy has the name (eCRFDao, probandDao):
		return getContext().getBean(name.substring(0, 1).toLowerCase() + name.substring(1), daoInterface);
	}

	/**
	 * The interfaces of all DAOs, sorted by name.
	 */
	protected static List<Class<?>> getDaoInterfaces() throws Exception {
		TreeSet<String> names = new TreeSet<String>();
		for (String bean : getContext().getBeanDefinitionNames()) {
			// eCRFDao of ECRFDao, see getDao:
			if (bean.endsWith("Dao")) {
				names.add(Department.class.getPackageName() + "." + bean.substring(0, 1).toUpperCase() + bean.substring(1));
			}
		}
		ArrayList<Class<?>> result = new ArrayList<Class<?>>();
		for (String name : names) {
			result.add(Class.forName(name));
		}
		return result;
	}

	/**
	 * The one exception to the rule that the tests call the DAO interfaces only: a few queries are public methods of the implementation class and not in the model, the
	 * services get to them with ServiceUtil.unwrapDao too.
	 */
	protected static <T> T getDaoImpl(Class<?> daoInterface, Class<T> daoImplementation) throws Exception {
		return ServiceUtil.unwrapDao(getDao(daoInterface), daoImplementation);
	}

	/**
	 * A part of the application that is no DAO, like the parser of the searches.
	 */
	protected static <T> T getBean(Class<T> type) throws Exception {
		return getContext().getBean(type);
	}

	@AfterSuite(alwaysRun = true)
	public static synchronized void closeContext() {
		if (context != null) {
			context.close();
			context = null;
		}
	}

	private Path getSnapshotFile(String directory) {
		return FinderDatabase.getBaseDirectory().resolve(directory).resolve(getClass().getSimpleName().replaceFirst("FinderTest$", "") + ".txt");
	}

	@BeforeClass
	public void readSnapshot() throws Exception {
		getContext();
		expected = FinderSnapshot.read(getSnapshotFile("src/test/finder-snapshots"));
		actual = new FinderSnapshot();
		completedFinders = new TreeSet<String>();
	}

	@AfterClass(alwaysRun = true)
	public void writeSnapshot() throws Exception {
		if (actual == null) {
			return;
		}
		// to look at the differences with a diff tool:
		actual.write(getSnapshotFile("target/finder-snapshots"));
		if (RECORD) {
			// only some of the test methods may have run, and a failed one leaves its part of the snapshot as it is:
			Set<String> declared = getDeclaredFinders();
			for (String name : new ArrayList<String>(expected.getFinders())) {
				if (!declared.contains(name) || completedFinders.contains(name)) {
					expected.remove(name);
				}
			}
			for (String name : completedFinders) {
				actual.getCalls(name).forEach((call, lines) -> expected.put(name, call, lines));
			}
			expected.write(getSnapshotFile("src/test/finder-snapshots"));
		}
	}

	private Set<String> getDeclaredFinders() {
		TreeSet<String> result = new TreeSet<String>();
		for (Method method : getClass().getDeclaredMethods()) {
			if (method.isAnnotationPresent(Test.class)) {
				result.add(method.getName());
			}
		}
		return result;
	}

	/**
	 * A finder whose test was removed must not stay in the snapshot.
	 */
	@Test
	public void testSnapshotIsCurrent() {
		if (!RECORD) {
			TreeSet<String> names = new TreeSet<String>(expected.getFinders());
			names.removeAll(getDeclaredFinders());
			Assert.assertEquals(names, Collections.emptySet(), "finders in the snapshot without a test method");
		}
	}

	/**
	 * Runs a test method to its end and fails then with all of its differences.
	 */
	@Override
	public void run(IHookCallBack callBack, ITestResult testResult) {
		finder = testResult.getMethod().getMethodName();
		setUser(FinderDataset.USER_A, null);
		setPeriod(null);
		differences = new ArrayList<String>();
		callBack.runTestMethod(testResult);
		if (testResult.getThrowable() == null) {
			completedFinders.add(finder);
		}
		if (testResult.getThrowable() == null && !RECORD) {
			for (String call : expected.getCalls(finder).keySet()) {
				if (actual.get(finder, call) == null) {
					differences.add(finder + ": " + call + "\n  is in the snapshot, but was not called");
				}
			}
			if (!differences.isEmpty()) {
				throw new AssertionError(differences.size() + " calls differ from the snapshot:\n" + String.join("\n", differences));
			}
		}
	}

	/**
	 * The user of the following calls of the test method, and the person this user is (or null). By default it is user A, who is nobody.
	 */
	protected void setUser(long userId, Long staffId) {
		this.userId = userId;
		identityId = staffId;
	}

	/**
	 * The period before or after the time of the test run that the following calls of the test method have in their parameters, or null: written as "<now + MONTH>".
	 */
	protected void setPeriod(VariablePeriod period) {
		this.period = period;
	}

	/**
	 * Whether a statement is of interest for the snapshot.
	 */
	protected boolean isRecorded(String sql) {
		return true;
	}

	/**
	 * @param name what is special about the arguments
	 */
	protected void call(String name, FinderCall call) throws Exception {
		record(name, call, null, null);
	}

	protected void call(String name, PSFVO psf, PagedFinderCall call) throws Exception {
		record(name, () -> call.call(psf), psf, null);
	}

	/**
	 * A call that has to fail, like today. Any other error of a call fails the test, also when recording.
	 *
	 * @param error the class of the root cause
	 */
	protected void callFails(String name, Class<? extends Exception> error, FinderCall call) throws Exception {
		record(name, call, null, error);
	}

	/**
	 * Many calls as one, each in a transaction of its own as an error ends it.
	 *
	 * @return the sorted ids of the records, or the class of the root cause of the error
	 */
	protected static String getOutcome(FinderCall call) throws Exception {
		TransactionTemplate transaction = new TransactionTemplate(getContext().getBean("transactionManager", PlatformTransactionManager.class));
		transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		return transaction.execute(status -> {
			status.setRollbackOnly();
			try {
				return ((Collection<?>) call.call()).stream().map(FinderTestBase::getId).sorted().map(String::valueOf).collect(Collectors.joining(" "));
			} catch (Exception e) {
				return getRootCause(e).getClass().getSimpleName();
			}
		});
	}

	private static Long getId(Object record) {
		try {
			return (Long) record.getClass().getMethod("getId").invoke(record);
		} catch (ReflectiveOperationException e) {
			throw new IllegalArgumentException(e);
		}
	}

	private static Throwable getRootCause(Throwable error) {
		return error.getCause() != null ? getRootCause(error.getCause()) : error;
	}

	private void record(String name, FinderCall call, PSFVO psf, Class<? extends Exception> expectedError) throws Exception {
		TransactionTemplate transaction = new TransactionTemplate(getContext().getBean("transactionManager", PlatformTransactionManager.class));
		List<String> lines = transaction.execute(status -> {
			status.setRollbackOnly();
			try {
				return getLines(call, psf, expectedError);
			} catch (Exception e) {
				throw new IllegalStateException(finder + ": " + name, e);
			}
		});
		actual.put(finder, name, lines);
		if (!RECORD) {
			compare(name, expected.get(finder, name), lines);
		}
	}

	private List<String> getLines(FinderCall call, PSFVO psf, Class<? extends Exception> expectedError) throws Exception {
		clearCache();
		PrincipalStore.set(createUserContext());
		Object result = null;
		RuntimeException error = null;
		List<SqlRecorder.Execution> executions;
		SqlRecorder.start();
		try {
			result = call.call();
		} catch (RuntimeException e) {
			error = e;
		} finally {
			executions = SqlRecorder.stop();
			PrincipalStore.set(null);
		}
		executions.removeIf(execution -> !isRecorded(execution.getSql()));
		boolean sorted = FinderCallFormat.isSorted(result, executions);
		ArrayList<String> lines = new ArrayList<String>();
		if (error != null) {
			Throwable cause = getRootCause(error);
			if (expectedError == null || !expectedError.isInstance(cause)) {
				throw error;
			}
			// not its text, which changes with the versions of the libraries
			lines.add("error: " + cause.getClass().getSimpleName());
		} else if (expectedError != null) {
			throw new AssertionError(finder + ": no " + expectedError.getSimpleName());
		} else {
			lines.addAll(FinderCallFormat.formatResult(result, psf != null ? psf.getRowCount() : null, sorted));
		}
		lines.addAll(FinderCallFormat.formatStatements(executions, sorted, period));
		return lines;
	}

	// the only place that knows the Hibernate API:
	private static void clearCache() throws Exception {
		SessionFactory sessionFactory = getContext().getBean("sessionFactory", SessionFactory.class);
		sessionFactory.getCache().evictEntityData();
		sessionFactory.getCache().evictCollectionData();
		sessionFactory.getCache().evictDefaultQueryRegion();
		sessionFactory.getCache().evictQueryRegions();
	}

	/**
	 * The user of the call, not loaded, so that no statement of it is recorded.
	 */
	private UserContext createUserContext() throws Exception {
		Department department = Department.Factory.newInstance();
		department.setId(FinderDataset.DEPARTMENT_A);
		User user = User.Factory.newInstance();
		user.setId(userId);
		user.setName("user_" + userId);
		user.setDepartment(department);
		if (identityId != null) {
			Staff identity = Staff.Factory.newInstance();
			identity.setId(identityId);
			Department identityDepartment = Department.Factory.newInstance();
			identityDepartment.setId(FinderDataset.getStaffDepartmentId(identityId));
			identity.setDepartment(identityDepartment);
			user.setIdentity(identity);
		}
		UserInheritedVO inheritedUser = new UserInheritedVO();
		inheritedUser.setId(userId);
		inheritedUser.setLocale("en");
		inheritedUser.setTimeZone("UTC");
		inheritedUser.setDecimalSeparator(".");
		UserContext userContext = new UserContext();
		userContext.setUser(user, inheritedUser);
		userContext.setDepartmentKey(CryptoUtil.getDepartmentKey(FinderDataset.DEPARTMENT_KEY));
		return userContext;
	}

	private void compare(String name, List<String> expectedLines, List<String> actualLines) {
		if (expectedLines == null) {
			differences.add(finder + ": " + name + "\n  is not in the snapshot (record it)");
			return;
		}
		List<String> expectedCompared = COMPARE_SQL ? expectedLines : getResultLines(expectedLines);
		List<String> actualCompared = COMPARE_SQL ? actualLines : getResultLines(actualLines);
		if (!expectedCompared.equals(actualCompared)) {
			int i = 0;
			while (i < expectedCompared.size() && i < actualCompared.size() && expectedCompared.get(i).equals(actualCompared.get(i))) {
				i++;
			}
			differences.add(finder + ": " + name + "\n  expected: " + (i < expectedCompared.size() ? expectedCompared.get(i) : "(end)") + "\n  actual:   "
					+ (i < actualCompared.size() ? actualCompared.get(i) : "(end)"));
		}
	}

	private static List<String> getResultLines(List<String> lines) {
		for (int i = 0; i < lines.size(); i++) {
			if (lines.get(i).startsWith(FinderSnapshot.SQL_PREFIX)) {
				return lines.subList(0, i);
			}
		}
		return lines;
	}

	/**
	 * Page, sort and filter; the row count is updated.
	 */
	protected static PSFVO psf(Integer first, Integer pageSize, String sortField, boolean ascending, String... filters) {
		PSFVO psf = new PSFVO();
		psf.setFirst(first);
		psf.setPageSize(pageSize);
		psf.setSortField(sortField);
		psf.setSortOrder(ascending);
		psf.setUpdateRowCount(true);
		if (filters.length > 0) {
			java.util.LinkedHashMap<String, String> map = new java.util.LinkedHashMap<String, String>();
			for (int i = 0; i < filters.length; i += 2) {
				map.put(filters[i], filters[i + 1]);
			}
			psf.setFilters(map);
		}
		return psf;
	}
}
