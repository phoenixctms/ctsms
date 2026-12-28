// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

public final class CriteriaSpecification {

	/**
	 * What a query returns per row.
	 */
	public enum ResultTransformer {
		ROOT_ENTITY,
		DISTINCT_ROOT_ENTITY,
		ALIAS_TO_ENTITY_MAP,
		PROJECTION
	}

	public static final int INNER_JOIN = 0;
	public static final int LEFT_JOIN = 1;
	/** the alias of a root without one */
	public static final String ROOT_ALIAS = "this";
	/** the root entity, once for each row */
	public static final ResultTransformer ROOT_ENTITY = ResultTransformer.ROOT_ENTITY;
	/** each root entity once */
	public static final ResultTransformer DISTINCT_ROOT_ENTITY = ResultTransformer.DISTINCT_ROOT_ENTITY;
	/** a map of the entities by their aliases (criteria without an alias are left out) */
	public static final ResultTransformer ALIAS_TO_ENTITY_MAP = ResultTransformer.ALIAS_TO_ENTITY_MAP;
	/** the projected values: one value, or an array of more; set by each setProjection */
	public static final ResultTransformer PROJECTION = ResultTransformer.PROJECTION;

	private CriteriaSpecification() {
	}
}
