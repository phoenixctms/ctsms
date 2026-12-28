// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.ArrayList;
import java.util.List;

import org.phoenixctms.ctsms.query.criteria.CriteriaSpecification.ResultTransformer;

/**
 * What a criteria and all its joins have in common: the parts of the query, in the order they were added.
 */
class CriteriaQuery {

	static class Restriction {

		final AbstractCriteria<?> criteria;
		final Criterion criterion;

		Restriction(AbstractCriteria<?> criteria, Criterion criterion) {
			this.criteria = criteria;
			this.criterion = criterion;
		}
	}

	static class Sort {

		final AbstractCriteria<?> criteria;
		final Order order;

		Sort(AbstractCriteria<?> criteria, Order order) {
			this.criteria = criteria;
			this.order = order;
		}
	}

	final Class<?> entityClass;
	final AbstractCriteria<?> root;
	final List<AbstractCriteria<?>> joins = new ArrayList<AbstractCriteria<?>>();
	final List<Restriction> restrictions = new ArrayList<Restriction>();
	final List<Sort> orders = new ArrayList<Sort>();
	Projection projection;
	ResultTransformer resultTransformer = CriteriaSpecification.ROOT_ENTITY;

	CriteriaQuery(Class<?> entityClass, AbstractCriteria<?> root) {
		this.entityClass = entityClass;
		this.root = root;
	}
}
