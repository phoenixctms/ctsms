// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Conditions joined by "and" or "or". An empty one is no condition (always true).
 */
public class Junction implements Criterion {

	private final String operator;
	private final List<Criterion> conditions = new ArrayList<Criterion>();

	Junction(String operator, Criterion... criterions) {
		this.operator = operator;
		for (Criterion criterion : criterions) {
			add(criterion);
		}
	}

	public Junction add(Criterion criterion) {
		conditions.add(Objects.requireNonNull(criterion));
		return this;
	}

	@Override
	public String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		if (conditions.isEmpty()) {
			return "1 = 1";
		}
		return conditions.stream().map(criterion -> criterion.toHql(criteria, renderer)).collect(Collectors.joining(" " + operator + " ", "(", ")"));
	}
}
