// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.Collections;
import java.util.List;

/**
 * What a query selects instead of the root entity. Its property names refer to the root of the query.
 */
public interface Projection {

	/**
	 * @return as many columns as getEntities returns elements
	 */
	String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer);

	/**
	 * For each column the entity it holds the id of, null for one that is returned as it is.
	 */
	default List<EntityMetadata> getEntities(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return Collections.singletonList(null);
	}

	/**
	 * If a column has this alias (Projections.alias).
	 */
	default boolean hasAlias(String alias) {
		return false;
	}

	/**
	 * @return null if the query is not grouped by it
	 */
	default String toGroupHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return null;
	}
}
