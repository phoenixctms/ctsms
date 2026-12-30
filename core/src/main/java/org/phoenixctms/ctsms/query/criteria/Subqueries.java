// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

/**
 * Conditions with a subquery. It needs a projection, and can refer to the properties and aliases of the outer query.
 */
public final class Subqueries {

	private static Criterion property(String propertyName, String operator, DetachedCriteria subQuery) {
		return (criteria, renderer) -> renderer.getConditionPath(criteria, propertyName) + " " + operator + " (" + renderer.getSubquery(criteria, subQuery) + ")";
	}

	public static Criterion exists(DetachedCriteria subQuery) {
		return (criteria, renderer) -> "exists (" + renderer.getSubquery(criteria, subQuery) + ")";
	}

	public static Criterion notExists(DetachedCriteria subQuery) {
		return (criteria, renderer) -> "not exists (" + renderer.getSubquery(criteria, subQuery) + ")";
	}

	public static Criterion propertyIn(String propertyName, DetachedCriteria subQuery) {
		return property(propertyName, "in", subQuery);
	}

	public static Criterion propertyEq(String propertyName, DetachedCriteria subQuery) {
		return property(propertyName, "=", subQuery);
	}

	/**
	 * The value is less than the one the subquery returns.
	 */
	public static Criterion lt(Object value, DetachedCriteria subQuery) {
		return (criteria, renderer) -> renderer.addParameter(value) + " < (" + renderer.getSubquery(criteria, subQuery) + ")";
	}

	private Subqueries() {
	}
}
