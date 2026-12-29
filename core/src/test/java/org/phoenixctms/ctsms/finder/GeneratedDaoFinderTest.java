// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import org.andromda.spring.PaginationResult;
import org.phoenixctms.ctsms.Search;
import org.phoenixctms.ctsms.SearchParameter;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InventoryCategoryDao;
import org.phoenixctms.ctsms.domain.ProbandDao;
import org.phoenixctms.ctsms.domain.StaffDao;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.testng.annotations.Test;

/**
 * The finders each DAO has without being in the model: loadAll, search and searchUnique... of SpringHibernateDaoBase.vsl, with the search of PropertySearch.java.vsl and
 * HibernateSearch.vsl.
 */
public class GeneratedDaoFinderTest extends FinderTestBase {

	private static final int TRANSFORM_NONE = 0;
	private static final byte[] NO_DATA = { 1, 2, 3 };

	private static Object invoke(Object dao, Method method, Object... arguments) throws Exception {
		try {
			return method.invoke(dao, arguments);
		} catch (InvocationTargetException e) {
			throw e.getCause() instanceof Exception ? (Exception) e.getCause() : e;
		}
	}

	private static Object invoke(Class<?> daoInterface, String name, Class<?>[] types, Object... arguments) throws Exception {
		return invoke(getDao(daoInterface), daoInterface.getMethod(name, types), arguments);
	}

	private static Object loadAllSorted(Class<?> daoInterface, int pageNumber, int pageSize) throws Exception {
		return invoke(daoInterface, "loadAllSorted", new Class<?>[] { int.class, int.class }, pageNumber, pageSize);
	}

	private static Object search(Class<?> daoInterface, SearchParameter... parameters) throws Exception {
		return invoke(daoInterface, "search", new Class<?>[] { Search.class }, new Search(parameters));
	}

	/**
	 * The rows, and the count of all rows as the last one.
	 */
	private static List<Object> getPage(PaginationResult page) {
		ArrayList<Object> result = new ArrayList<Object>(Arrays.asList(page.getData()));
		result.add(page.getTotalSize());
		return result;
	}

	private static SearchParameter where(String name, Object value, int comparator) {
		return new SearchParameter(name, value, comparator);
	}

	private static SearchParameter where(String name, Object value, int comparator, int match) {
		return new SearchParameter(name, value, comparator, match);
	}

	@Test
	public void loadAll() throws Exception {
		for (Class<?> dao : getDaoInterfaces()) {
			call(dao.getSimpleName(), () -> invoke(dao, "loadAll", new Class<?>[0]));
		}
	}

	@Test
	public void loadAllPage() throws Exception {
		// without an order only pages that have all rows or none are the same each time
		call("all rows", () -> getDao(TrialDao.class).loadAll(1, 1000));
		call("no rows", () -> getDao(TrialDao.class).loadAll(TRANSFORM_NONE, 2, 1000));
		call("no page", () -> getDao(TrialDao.class).loadAll(TRANSFORM_NONE, 0, 1000));
	}

	@Test
	public void loadAllSorted() throws Exception {
		for (Class<?> dao : getDaoInterfaces()) {
			call(dao.getSimpleName(), () -> loadAllSorted(dao, 0, 0));
			call(dao.getSimpleName() + ", second page", () -> loadAllSorted(dao, 2, 2));
		}
	}

	@Test
	public void searchUnique() throws Exception {
		for (Class<?> dao : getDaoInterfaces()) {
			Method[] methods = dao.getMethods();
			Arrays.sort(methods, Comparator.comparing(Method::getName));
			Collection<?> rows = (Collection<?>) loadAllSorted(dao, 0, 0);
			for (Method method : methods) {
				if (!method.getName().startsWith("searchUnique") || method.getParameterCount() != 1) {
					continue;
				}
				Object value = method.getParameterTypes()[0] == byte[].class ? NO_DATA : null;
				for (Object row : rows) {
					if (value == null) {
						value = row.getClass().getMethod(method.getName().replace("searchUnique", "get")).invoke(row);
					}
				}
				if (value != null) {
					Object argument = value;
					call(dao.getSimpleName() + "." + method.getName(), () -> invoke(getDao(dao), method, argument));
				}
			}
		}
	}

	@Test
	public void searchById() throws Exception {
		for (Class<?> dao : getDaoInterfaces()) {
			for (Object row : (Collection<?>) loadAllSorted(dao, 1, 1)) {
				Object id = row.getClass().getMethod("getId").invoke(row);
				call(dao.getSimpleName(), () -> search(dao, where("id", id, SearchParameter.EQUAL_COMPARATOR)));
			}
		}
	}

	@Test
	public void searchByComparator() throws Exception {
		Class<?> dao = TrialDao.class;
		call("no parameters", () -> search(dao));
		call("equal, id as text", () -> search(dao, where("id", String.valueOf(FinderDataset.TRIAL_1), SearchParameter.EQUAL_COMPARATOR)));
		call("equal, value null ignored", () -> search(dao, where("name", null, SearchParameter.EQUAL_COMPARATOR)));
		call("equal, value null searched", () -> search(dao, new SearchParameter("description", null, SearchParameter.EQUAL_COMPARATOR, SearchParameter.MATCH_EXACT,
				SearchParameter.ORDER_UNSET, true)));
		call("not equal", () -> search(dao, where("id", FinderDataset.TRIAL_1, SearchParameter.NOT_EQUAL_COMPARATOR)));
		call("greater", () -> search(dao, where("id", FinderDataset.TRIAL_1, SearchParameter.GREATER_THAN_COMPARATOR)));
		call("greater or equal", () -> search(dao, where("id", FinderDataset.TRIAL_1, SearchParameter.GREATER_THAN_OR_EQUAL_COMPARATOR)));
		call("less", () -> search(dao, where("id", FinderDataset.TRIAL_2, SearchParameter.LESS_THAN_COMPARATOR)));
		call("less or equal", () -> search(dao, where("id", FinderDataset.TRIAL_2, SearchParameter.LESS_THAN_OR_EQUAL_COMPARATOR)));
		call("in", () -> search(dao, where("id", List.of(FinderDataset.TRIAL_1, FinderDataset.TRIAL_2), SearchParameter.IN_COMPARATOR)));
		call("in an array", () -> search(dao, where("id", new Long[] { FinderDataset.TRIAL_1, FinderDataset.TRIAL_2 }, SearchParameter.IN_COMPARATOR)));
		call("not in", () -> search(dao, where("id", List.of(FinderDataset.TRIAL_1), SearchParameter.NOT_IN_COMPARATOR)));
		call("null", () -> search(dao, new SearchParameter("description", SearchParameter.NULL_COMPARATOR)));
		call("not null", () -> search(dao, new SearchParameter("name", SearchParameter.NOT_NULL_COMPARATOR)));
		call("empty", () -> search(dao, new SearchParameter("groups", SearchParameter.EMPTY_COMPARATOR)));
		call("not empty", () -> search(dao, new SearchParameter("groups", SearchParameter.NOT_EMPTY_COMPARATOR)));
	}

	@Test
	public void searchByText() throws Exception {
		Class<?> dao = TrialDao.class;
		call("like", () -> search(dao, where("name", "TRIAL-T%", SearchParameter.LIKE_COMPARATOR)));
		call("like, anywhere", () -> search(dao, where("name", "IAL-F", SearchParameter.LIKE_COMPARATOR, SearchParameter.MATCH_ANYWHERE)));
		call("like, start", () -> search(dao, where("name", "TRIAL-T", SearchParameter.LIKE_COMPARATOR, SearchParameter.MATCH_START)));
		call("like, end", () -> search(dao, where("name", "E", SearchParameter.LIKE_COMPARATOR, SearchParameter.MATCH_END)));
		call("not like", () -> search(dao, where("name", "E", SearchParameter.NOT_LIKE_COMPARATOR, SearchParameter.MATCH_END)));
		call("insensitive", () -> search(dao, where("name", "trial-T", SearchParameter.INSENSITIVE_LIKE_COMPARATOR, SearchParameter.MATCH_START)));
		call("not insensitive", () -> search(dao, where("name", "trial-T", SearchParameter.NOT_INSENSITIVE_LIKE_COMPARATOR, SearchParameter.MATCH_START)));
	}

	@Test
	public void searchByAssociation() throws Exception {
		call("many to one", () -> search(StaffDao.class, where("department.id", FinderDataset.DEPARTMENT_A, SearchParameter.EQUAL_COMPARATOR)));
		call("in, null", () -> search(StaffDao.class, where("department.id", List.of(FinderDataset.DEPARTMENT_A, FinderDataset.DEPARTMENT_B), SearchParameter.IN_COMPARATOR),
				new SearchParameter("parent", SearchParameter.NULL_COMPARATOR)));
		call("several of the same", () -> search(StaffDao.class, where("category.person", true, SearchParameter.EQUAL_COMPARATOR),
				where("category.id", FinderDataset.STAFF_CATEGORY, SearchParameter.EQUAL_COMPARATOR), where("person", true, SearchParameter.EQUAL_COMPARATOR)));
		call("two steps", () -> search(ProbandDao.class, where("trialParticipations.trial.id", FinderDataset.TRIAL_1, SearchParameter.EQUAL_COMPARATOR)));
		// two groups of a trial:
		call("collection, each entity once", () -> search(TrialDao.class, where("groups.randomize", true, SearchParameter.EQUAL_COMPARATOR)));
		call("collection, not equal", () -> search(TrialDao.class, where("groups.randomize", true, SearchParameter.NOT_EQUAL_COMPARATOR)));
		call("eager", () -> getDao(TrialDao.class).search(new Search(new SearchParameter[] { where("department.id", FinderDataset.DEPARTMENT_A, SearchParameter.EQUAL_COMPARATOR) },
				true)));
	}

	@Test
	public void searchSorted() throws Exception {
		call("property", () -> getDao(TrialDao.class).search(new Search().addOrderBy("name")));
		call("descending, two", () -> getDao(TrialDao.class).search(new Search().addOrderBy("name", true).addOrderBy("id")));
		call("property of an association", () -> getDao(TrialDao.class).search(new Search().addOrderBy("department.nameL10nKey").addOrderBy("id")));
		call("restricted", () -> getDao(InputFieldDao.class).search(new Search(new SearchParameter[] {
				new SearchParameter("nameL10nKey", "field", SearchParameter.LIKE_COMPARATOR, SearchParameter.MATCH_START, SearchParameter.ORDER_ASC) })));
	}

	@Test
	public void searchPage() throws Exception {
		call("in memory", () -> getPage(getDao(TrialDao.class).search(2, 2, new Search().addOrderBy("id"))));
		call("in memory, with a transformation", () -> getPage(getDao(TrialDao.class).search(TRANSFORM_NONE, 1, 1, new Search().addOrderBy("id"))));
		call("in SQL", () -> getPage(getDao(InventoryCategoryDao.class).search(1, 1000, new Search(new SearchParameter[] {
				where("id", 0l, SearchParameter.GREATER_THAN_COMPARATOR) }).setUseSqlLimiting(true))));
		call("in SQL, association", () -> getPage(getDao(StaffDao.class).search(1, 1000, new Search(new SearchParameter[] {
				where("department.id", FinderDataset.DEPARTMENT_A, SearchParameter.EQUAL_COMPARATOR) }).setUseSqlLimiting(true))));
	}
}
