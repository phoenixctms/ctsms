// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.Objects;

/**
 * The root of a query, or the join of an association.
 *
 * @param <C> the class of its joins
 */
public abstract class AbstractCriteria<C extends AbstractCriteria<C>> {

	final CriteriaQuery query;
	/** the criteria the association belongs to, null for the root */
	final C parent;
	/** the association, null for the root */
	final String path;
	private final String alias;
	final int joinType;
	/** a further condition of the join, or null */
	final Criterion withClause;

	AbstractCriteria(Class<?> entityClass, String alias) {
		this.query = new CriteriaQuery(Objects.requireNonNull(entityClass), this);
		this.parent = null;
		this.path = null;
		this.alias = alias;
		this.joinType = CriteriaSpecification.INNER_JOIN;
		this.withClause = null;
	}

	AbstractCriteria(C parent, String path, String alias, int joinType, Criterion withClause) {
		if (joinType != CriteriaSpecification.INNER_JOIN && joinType != CriteriaSpecification.LEFT_JOIN) {
			throw new IllegalArgumentException("unsupported join type " + joinType);
		}
		this.query = parent.query;
		this.parent = parent;
		this.path = Objects.requireNonNull(path);
		this.alias = alias;
		this.joinType = joinType;
		this.withClause = withClause;
		query.joins.add(this);
	}

	abstract C self();

	abstract C join(String associationPath, String alias, int joinType, Criterion withClause);

	/**
	 * @return null for a join without an alias
	 */
	public String getAlias() {
		return alias;
	}

	public C add(Criterion criterion) {
		query.restrictions.add(new CriteriaQuery.Restriction(this, Objects.requireNonNull(criterion)));
		return self();
	}

	public C addOrder(Order order) {
		query.orders.add(new CriteriaQuery.Sort(this, Objects.requireNonNull(order)));
		return self();
	}

	/**
	 * @param projection null to select the entities again
	 */
	public C setProjection(Projection projection) {
		query.projection = projection;
		query.resultTransformer = CriteriaSpecification.PROJECTION;
		return self();
	}

	/**
	 * Joins an association.
	 *
	 * @return the join
	 */
	public C createCriteria(String associationPath) {
		return join(associationPath, null, CriteriaSpecification.INNER_JOIN, null);
	}

	public C createCriteria(String associationPath, int joinType) {
		return join(associationPath, null, joinType, null);
	}

	public C createCriteria(String associationPath, String alias) {
		return join(associationPath, alias, CriteriaSpecification.INNER_JOIN, null);
	}

	public C createCriteria(String associationPath, String alias, int joinType) {
		return join(associationPath, alias, joinType, null);
	}

	public C createCriteria(String associationPath, String alias, int joinType, Criterion withClause) {
		return join(associationPath, alias, joinType, withClause);
	}

	/**
	 * Joins an association.
	 *
	 * @return this criteria
	 */
	public C createAlias(String associationPath, String alias) {
		return createAlias(associationPath, alias, CriteriaSpecification.INNER_JOIN);
	}

	public C createAlias(String associationPath, String alias, int joinType) {
		join(associationPath, alias, joinType, null);
		return self();
	}
}
