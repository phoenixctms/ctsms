// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.Collections;
import java.util.List;

import org.hibernate.type.BindableType;

public final class Projections {

	private static final class GroupProjection implements Projection {

		private final String propertyName;

		private GroupProjection(String propertyName) {
			this.propertyName = propertyName;
		}

		@Override
		public String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
			return renderer.getValuePath(criteria, propertyName);
		}

		@Override
		public String toGroupHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
			return renderer.getValuePath(criteria, propertyName);
		}
	}

	private static final class PropertyProjection implements Projection {

		private final String propertyName;

		private PropertyProjection(String propertyName) {
			this.propertyName = propertyName;
		}

		@Override
		public String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
			EntityMetadata entity = renderer.getAssociatedEntity(criteria, propertyName);
			String path = renderer.getPath(criteria, propertyName);
			// HQL would join the table of the entity, without the rows that have none
			return entity != null ? path + "." + entity.getIdName() : path;
		}

		@Override
		public List<EntityMetadata> getEntities(AbstractCriteria<?> criteria, HqlRenderer renderer) {
			return Collections.singletonList(renderer.getAssociatedEntity(criteria, propertyName));
		}
	}

	private static Projection aggregate(String prefix, String propertyName) {
		return (criteria, renderer) -> prefix + renderer.getValuePath(criteria, propertyName) + ")";
	}

	public static Projection id() {
		return (criteria, renderer) -> renderer.getIdPath(criteria);
	}

	/**
	 * For an association its entities, not loaded yet unless the session has them.
	 */
	public static Projection property(String propertyName) {
		return new PropertyProjection(propertyName);
	}

	public static Projection groupProperty(String propertyName) {
		return new GroupProjection(propertyName);
	}

	public static Projection rowCount() {
		return (criteria, renderer) -> "count(*)";
	}

	public static Projection count(String propertyName) {
		return aggregate("count(", propertyName);
	}

	public static Projection countDistinct(String propertyName) {
		return aggregate("count(distinct ", propertyName);
	}

	public static Projection max(String propertyName) {
		return aggregate("max(", propertyName);
	}

	public static Projection min(String propertyName) {
		return aggregate("min(", propertyName);
	}

	public static Projection sum(String propertyName) {
		return aggregate("sum(", propertyName);
	}

	public static Projection distinct(Projection projection) {
		return new Projection() {

			@Override
			public String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
				return "distinct " + projection.toHql(criteria, renderer);
			}

			@Override
			public List<EntityMetadata> getEntities(AbstractCriteria<?> criteria, HqlRenderer renderer) {
				return projection.getEntities(criteria, renderer);
			}

			@Override
			public String toGroupHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
				return projection.toGroupHql(criteria, renderer);
			}
		};
	}

	/**
	 * An expression in SQL, one column with an alias ("sum({alias}.size) as total"). "{alias}.column" is a column of the root of the query, "{name}.column" one of the
	 * criteria with this alias.
	 */
	public static Projection sqlProjection(String sql, String[] columnAliases, BindableType[] types) {
		return new SqlProjection(sql, columnAliases, types);
	}

	/**
	 * An aggregate in SQL, one column with an alias ("max({alias}.id) as maxId"). "{alias}.column" is a column of the root of the query.
	 */
	public static Projection sqlGroupProjection(String sql, String groupBy, String[] columnAliases, BindableType[] types) {
		return new SqlGroupProjection(sql, groupBy, columnAliases, types);
	}

	public static ProjectionList projectionList() {
		return new ProjectionList();
	}

	private Projections() {
	}
}
