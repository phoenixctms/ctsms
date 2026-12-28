// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

/**
 * A subquery (Subqueries).
 */
public class DetachedCriteria extends AbstractCriteria<DetachedCriteria> {

	public static DetachedCriteria forClass(Class<?> entityClass) {
		return forClass(entityClass, CriteriaSpecification.ROOT_ALIAS);
	}

	public static DetachedCriteria forClass(Class<?> entityClass, String alias) {
		return new DetachedCriteria(entityClass, alias);
	}

	private DetachedCriteria(Class<?> entityClass, String alias) {
		super(entityClass, alias);
	}

	private DetachedCriteria(DetachedCriteria parent, String path, String alias, int joinType, Criterion withClause) {
		super(parent, path, alias, joinType, withClause);
	}

	@Override
	DetachedCriteria self() {
		return this;
	}

	@Override
	DetachedCriteria join(String associationPath, String alias, int joinType, Criterion withClause) {
		return new DetachedCriteria(this, associationPath, alias, joinType, withClause);
	}
}
