// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import org.hibernate.type.BindableType;

/**
 * An expression in SQL to select and what the query is grouped by, also in SQL. "{alias}.column" is a column of the root of the query.
 */
class SqlGroupProjection extends SqlProjection {

	private final String groupBy;

	/**
	 * @param sql with " as " and the alias of the column at its end
	 */
	SqlGroupProjection(String sql, String groupBy, String[] columnAliases, BindableType[] types) {
		super(sql, columnAliases, types);
		this.groupBy = groupBy;
	}

	@Override
	public String toGroupHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return toHql(groupBy, criteria, renderer);
	}
}
