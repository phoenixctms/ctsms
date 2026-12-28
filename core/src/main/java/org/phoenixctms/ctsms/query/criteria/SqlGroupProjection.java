// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import org.hibernate.type.BasicType;
import org.hibernate.type.Type;

/**
 * An aggregate in SQL and what it is grouped by, also in SQL. "{alias}.column" is a column of the root of the query.
 */
class SqlGroupProjection implements Projection {

	private final static Object[] NO_VALUES = new Object[0];
	private final static Type[] NO_TYPES = new Type[0];
	private final String sql;
	private final String groupBy;
	private final Type type;

	/**
	 * @param sql with " as " and the alias of the column at its end
	 */
	SqlGroupProjection(String sql, String groupBy, String[] columnAliases, Type[] types) {
		if (columnAliases.length != 1 || types.length != 1) {
			throw new IllegalArgumentException("not one column: " + sql);
		}
		String suffix = " as " + columnAliases[0];
		if (!sql.endsWith(suffix)) {
			throw new IllegalArgumentException("no column " + columnAliases[0] + ": " + sql);
		}
		if (!(types[0] instanceof BasicType)) {
			throw new IllegalArgumentException("no basic type: " + types[0]);
		}
		// HQL names the columns itself:
		this.sql = sql.substring(0, sql.length() - suffix.length());
		this.groupBy = groupBy;
		this.type = types[0];
	}

	private static String toHql(String sql, AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return new SqlRestriction(sql, NO_VALUES, NO_TYPES).toCall(SqlExpressionFunction.NAME, criteria, renderer);
	}

	@Override
	public String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return "cast(" + toHql(sql, criteria, renderer) + " as " + type.getName() + ")";
	}

	@Override
	public String toGroupHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return toHql(groupBy, criteria, renderer);
	}
}
