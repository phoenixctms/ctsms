// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.hibernate.type.BindableType;

public final class Restrictions {

	private final static int MAX_IN_LIST_SIZE = 1024;
	/** shorter lists keep their length */
	private final static int MIN_PADDED_IN_LIST_SIZE = 64;

	private static Criterion compare(String propertyName, String operator, Object value) {
		return (criteria, renderer) -> renderer.getConditionPath(criteria, propertyName) + " " + operator + " " + renderer.addParameter(value);
	}

	private static Criterion compareSize(String propertyName, String operator, int size) {
		return (criteria, renderer) -> "size(" + renderer.getCollectionPath(criteria, propertyName) + ") " + operator + " " + renderer.addParameter(size);
	}

	private static Criterion property(String propertyName, String condition) {
		return (criteria, renderer) -> renderer.getConditionPath(criteria, propertyName) + condition;
	}

	private static Criterion match(String propertyName, String operator, String pattern) {
		// not the "like" of HQL: Hibernate 6 and later append "escape ''" to it
		return (criteria, renderer) -> HqlRenderer.getSqlCall(SqlRestrictionFunction.NAME, "? " + operator + " ?", renderer.getConditionPath(criteria, propertyName),
				renderer.addParameter(pattern)) + " = true";
	}

	public static Criterion eq(String propertyName, Object value) {
		return compare(propertyName, "=", value);
	}

	public static Criterion ne(String propertyName, Object value) {
		return compare(propertyName, "<>", value);
	}

	public static Criterion gt(String propertyName, Object value) {
		return compare(propertyName, ">", value);
	}

	public static Criterion ge(String propertyName, Object value) {
		return compare(propertyName, ">=", value);
	}

	public static Criterion lt(String propertyName, Object value) {
		return compare(propertyName, "<", value);
	}

	public static Criterion le(String propertyName, Object value) {
		return compare(propertyName, "<=", value);
	}

	public static Criterion between(String propertyName, Object low, Object high) {
		return (criteria, renderer) -> renderer.getConditionPath(criteria, propertyName) + " between " + renderer.addParameter(low) + " and " + renderer.addParameter(high);
	}

	public static Criterion like(String propertyName, String value) {
		return like(propertyName, value, MatchMode.EXACT);
	}

	public static Criterion like(String propertyName, String value, MatchMode matchMode) {
		return match(propertyName, "like", matchMode.toMatchString(value));
	}

	public static Criterion ilike(String propertyName, String value) {
		return ilike(propertyName, value, MatchMode.EXACT);
	}

	public static Criterion ilike(String propertyName, String value, MatchMode matchMode) {
		return match(propertyName, "ilike", matchMode.toMatchString(value).toLowerCase(Locale.ROOT));
	}

	/**
	 * Nothing is in an empty list, and everything is not in it. Long lists are split, as HQL cannot be parsed with one of many thousand values. And they are filled up with their last value to a few lengths, as Hibernate
	 * keeps a translated query for each length.
	 */
	public static Criterion in(String propertyName, Collection<?> values) {
		List<List<Object>> parts = new ArrayList<List<Object>>();
		List<Object> copy = new ArrayList<Object>(values);
		for (int i = 0; i < copy.size(); i += MAX_IN_LIST_SIZE) {
			parts.add(pad(copy.subList(i, Math.min(i + MAX_IN_LIST_SIZE, copy.size()))));
		}
		return (criteria, renderer) -> {
			String path = renderer.getConditionPath(criteria, propertyName);
			if (parts.isEmpty()) {
				return "1 = 0"; // Hibernate 5 makes "in (null)" of it, which is not true when negated either
			}
			String hql = parts.stream().map(part -> path + " in (" + renderer.addParameter(part) + ")").collect(Collectors.joining(" or "));
			return parts.size() > 1 ? "(" + hql + ")" : hql;
		};
	}

	private static List<Object> pad(List<Object> values) {
		List<Object> result = new ArrayList<Object>(values);
		if (values.size() > MIN_PADDED_IN_LIST_SIZE) {
			int size = Integer.highestOneBit(values.size() - 1) << 1;
			while (result.size() < size) {
				result.add(values.get(values.size() - 1));
			}
		}
		return result;
	}

	public static Criterion in(String propertyName, Object... values) {
		return in(propertyName, Arrays.asList(values));
	}

	public static Criterion isNull(String propertyName) {
		return property(propertyName, " is null");
	}

	public static Criterion isNotNull(String propertyName) {
		return property(propertyName, " is not null");
	}

	public static Criterion eqProperty(String propertyName, String otherPropertyName) {
		return (criteria, renderer) -> renderer.getConditionPath(criteria, propertyName) + " = " + renderer.getConditionPath(criteria, otherPropertyName);
	}

	public static Criterion idEq(Object value) {
		return (criteria, renderer) -> renderer.getIdPath(criteria) + " = " + renderer.addParameter(value);
	}

	public static Criterion isEmpty(String propertyName) {
		return (criteria, renderer) -> renderer.getEmptyCondition(criteria, propertyName, true);
	}

	public static Criterion isNotEmpty(String propertyName) {
		return (criteria, renderer) -> renderer.getEmptyCondition(criteria, propertyName, false);
	}

	public static Criterion sizeEq(String propertyName, int size) {
		return compareSize(propertyName, "=", size);
	}

	public static Criterion sizeGt(String propertyName, int size) {
		return compareSize(propertyName, ">", size);
	}

	public static Criterion not(Criterion criterion) {
		return (criteria, renderer) -> "not (" + criterion.toHql(criteria, renderer) + ")";
	}

	public static Criterion and(Criterion... criterions) {
		return new Conjunction(criterions);
	}

	public static Criterion or(Criterion... criterions) {
		return new Disjunction(criterions);
	}

	public static Conjunction conjunction() {
		return new Conjunction();
	}

	public static Disjunction disjunction() {
		return new Disjunction();
	}

	/**
	 * A condition in SQL. "{alias}.column" is a column of the criteria it is added to, "{name}.column" one of the criteria with this alias, "?" a value.
	 */
	public static Criterion sqlRestriction(String sql) {
		return sqlRestriction(sql, new Object[0], new BindableType[0]);
	}

	public static Criterion sqlRestriction(String sql, Object value, BindableType type) {
		return sqlRestriction(sql, new Object[] { value }, new BindableType[] { type });
	}

	public static Criterion sqlRestriction(String sql, Object[] values, BindableType[] types) {
		return new SqlRestriction(sql, values, types);
	}

	private Restrictions() {
	}
}
