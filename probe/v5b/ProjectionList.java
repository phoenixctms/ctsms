// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ProjectionList implements Projection {

	private final List<Projection> projections = new ArrayList<Projection>();

	ProjectionList() {
	}

	public ProjectionList add(Projection projection) {
		projections.add(Objects.requireNonNull(projection));
		return this;
	}

	public int getLength() {
		return projections.size();
	}

	@Override
	public String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return projections.stream().map(projection -> projection.toHql(criteria, renderer)).collect(Collectors.joining(", "));
	}

	@Override
	public List<EntityMetadata> getEntities(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return projections.stream().flatMap(projection -> projection.getEntities(criteria, renderer).stream()).collect(Collectors.toList());
	}

	@Override
	public boolean hasAlias(String alias) {
		return projections.stream().anyMatch(projection -> projection.hasAlias(alias));
	}

	@Override
	public String toGroupHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		String group = projections.stream().map(projection -> projection.toGroupHql(criteria, renderer)).filter(Objects::nonNull).collect(Collectors.joining(", "));
		return group.isEmpty() ? null : group;
	}
}
