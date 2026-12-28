// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

/**
 * What a query selects instead of the root entity. Its property names refer to the root of the query.
 */
public interface Projection {

	String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer);

	/**
	 * @return null if the query is not grouped by it
	 */
	default String toGroupHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return null;
	}
}
