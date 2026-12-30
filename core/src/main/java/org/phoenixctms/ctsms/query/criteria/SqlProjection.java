// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import org.hibernate.type.BasicTypeReference;
import org.hibernate.type.BindableType;

/**
 * An expression in SQL to select. "{alias}.column" is a column of the root of the query, "{name}.column" one of the criteria with this alias.
 */
public class SqlProjection implements Projection {

	/** of Hibernate: SQL with the arguments in place of the question marks */
	private final static String SQL_FUNCTION = "sql";
	private final static Object[] NO_VALUES = new Object[0];
	private final static BindableType[] NO_TYPES = new BindableType[0];
	private final String sql;
	private final BasicTypeReference<?> type;

	/**
	 * @param sql with " as " and the alias of the column at its end
	 */
	SqlProjection(String sql, String[] columnAliases, BindableType[] types) {
		if (columnAliases.length != 1 || types.length != 1) {
			throw new IllegalArgumentException("not one column: " + sql);
		}
		String suffix = " as " + columnAliases[0];
		if (!sql.endsWith(suffix)) {
			throw new IllegalArgumentException("no column " + columnAliases[0] + ": " + sql);
		}
		if (!(types[0] instanceof BasicTypeReference)) {
			throw new IllegalArgumentException("no basic type: " + types[0]);
		}
		// HQL names the columns itself:
		this.sql = sql.substring(0, sql.length() - suffix.length());
		this.type = (BasicTypeReference<?>) types[0];
	}

	/**
	 * The expression, without the alias of the column.
	 */
	public String getSql() {
		return sql;
	}

	static String toHql(String sql, AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return new SqlRestriction(sql, NO_VALUES, NO_TYPES).toCall(SQL_FUNCTION, criteria, renderer);
	}

	@Override
	public String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return "cast(" + toHql(sql, criteria, renderer) + " as " + type.getName() + ")";
	}
}
