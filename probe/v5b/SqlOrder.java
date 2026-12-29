// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

/**
 * Sorts by terms in SQL, each with its direction ("lower({alias}.name) asc, {alias}.id desc"). "{alias}.column" is a column of the criteria it is added to, "{name}.column" one of
 * the criteria with this alias.
 */
public class SqlOrder extends Order {

	private final String sql;

	public SqlOrder(String sql) {
		super(sql, true);
		this.sql = sql;
	}

	@Override
	String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return SqlProjection.toHql(sql, criteria, renderer);
	}
}
