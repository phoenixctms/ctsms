// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.hibernate.NonUniqueResultException;
import org.hibernate.QueryException;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.phoenixctms.ctsms.query.criteria.CriteriaSpecification.ResultTransformer;

/**
 * A query built from objects, with the names and the rules of the criteria API Hibernate had until version 5. It is rendered as HQL (HqlRenderer).
 * <p>
 * As there, the settings and results of a join are those of the whole query. The entities of all joins are loaded with the root.
 */
public class Criteria extends AbstractCriteria<Criteria> {

	private static class Execution {

		private final Session session;
		private Integer firstResult;
		private Integer maxResults;
		private boolean cacheable;

		private Execution(Session session) {
			this.session = session;
		}
	}

	private final Execution execution;

	/**
	 * @param entityClass an entity or its interface
	 */
	public Criteria(Session session, Class<?> entityClass) {
		this(session, entityClass, CriteriaSpecification.ROOT_ALIAS);
	}

	public Criteria(Session session, Class<?> entityClass, String alias) {
		super(entityClass, alias);
		this.execution = new Execution(session);
	}

	private Criteria(Criteria parent, String path, String alias, int joinType, Criterion withClause) {
		super(parent, path, alias, joinType, withClause);
		this.execution = parent.execution;
	}

	@Override
	Criteria self() {
		return this;
	}

	@Override
	Criteria join(String associationPath, String alias, int joinType, Criterion withClause) {
		return new Criteria(this, associationPath, alias, joinType, withClause);
	}

	/**
	 * The join of an association of this criteria, null if there is none.
	 */
	public Criteria getJoin(String associationPath) {
		for (AbstractCriteria<?> join : query.joins) {
			if (join.parent == this && join.path.equals(associationPath)) {
				return (Criteria) join;
			}
		}
		return null;
	}

	/**
	 * Drops all conditions and joins of the query, and optionally what it is sorted by.
	 */
	public void reset(boolean resetSort) {
		query.restrictions.clear();
		query.joins.clear();
		if (resetSort) {
			query.orders.clear();
		}
	}

	/**
	 * The class of the entity of this criteria (the root or the joined one).
	 */
	public Class<?> getEntityClass() {
		return createRenderer().getEntity(this).getMappedClass();
	}

	/**
	 * The column of a property of this criteria, for a SQL condition: "{alias}." + column.
	 */
	public String getColumn(String propertyName) {
		return createRenderer().getEntity(this).getColumn(propertyName);
	}

	/**
	 * The column of a property of this criteria, for SQL that is used at another criteria of the query: "{alias of this criteria}.column".
	 */
	public String getSqlColumn(String propertyName) {
		if (getAlias() == null) {
			throw new QueryException("criteria without an alias: " + path);
		}
		if (SqlRestriction.OWN_ALIAS.equals(getAlias())) {
			// would be the criteria the SQL is used at:
			throw new QueryException("reserved name for an alias: " + getAlias());
		}
		return "{" + getAlias() + "}." + getColumn(propertyName);
	}

	public Criteria setResultTransformer(ResultTransformer resultTransformer) {
		query.resultTransformer = resultTransformer;
		return this;
	}

	public Criteria setFirstResult(int firstResult) {
		execution.firstResult = firstResult;
		return this;
	}

	public Criteria setMaxResults(int maxResults) {
		execution.maxResults = maxResults;
		return this;
	}

	public Criteria setCacheable(boolean cacheable) {
		execution.cacheable = cacheable;
		return this;
	}

	private HqlRenderer createRenderer() {
		return new HqlRenderer(query, new EntityMetadata.Factory(execution.session.getSessionFactory()));
	}

	/**
	 * The query as HQL.
	 */
	public String toHql() {
		return createRenderer().render();
	}

	public List list() {
		if (execution.maxResults != null && execution.maxResults == 0) {
			return new ArrayList<Object>();
		}
		HqlRenderer renderer = createRenderer();
		Query<?> hqlQuery = execution.session.createQuery(renderer.render());
		for (HqlRenderer.Parameter parameter : renderer.getParameters()) {
			if (parameter.value instanceof Collection) {
				hqlQuery.setParameterList(parameter.name, (Collection<?>) parameter.value);
			} else if (parameter.type != null) {
				hqlQuery.setParameter(parameter.name, parameter.value, parameter.type);
			} else {
				hqlQuery.setParameter(parameter.name, parameter.value);
			}
		}
		if (execution.firstResult != null && execution.firstResult > 0) {
			hqlQuery.setFirstResult(execution.firstResult);
		}
		if (execution.maxResults != null && execution.maxResults > 0) {
			hqlQuery.setMaxResults(execution.maxResults);
		}
		if (execution.cacheable) {
			hqlQuery.setCacheable(true);
		}
		return transform(hqlQuery.list(), renderer);
	}

	/**
	 * @return null if there is none
	 * @throws NonUniqueResultException if there are different ones
	 */
	public Object uniqueResult() {
		List<?> results = list();
		if (results.isEmpty()) {
			return null;
		}
		Object result = results.get(0);
		for (Object other : results) {
			if (other != result) {
				throw new NonUniqueResultException(results.size());
			}
		}
		return result;
	}

	/**
	 * Replaces the ids of associations by their entities, as references: the property itself in HQL would load them, and join their table.
	 */
	private Object toValues(Object row, List<EntityMetadata> entities) {
		if (!(row instanceof Object[])) {
			return toValue(row, entities.get(0));
		}
		Object[] values = (Object[]) row;
		for (int i = 0; i < values.length; i++) {
			values[i] = toValue(values[i], entities.get(i));
		}
		return values;
	}

	private Object toValue(Object value, EntityMetadata entity) {
		return entity != null && value != null ? execution.session.getReference(entity.getMappedClass(), value) : value;
	}

	private List<Object> transform(List<?> rows, HqlRenderer renderer) {
		List<Object> results = new ArrayList<Object>(rows.size());
		switch (query.resultTransformer) {
			case PROJECTION:
				List<EntityMetadata> entities = query.projection != null ? renderer.getSelectedEntities() : null;
				if (entities != null && entities.stream().anyMatch(Objects::nonNull)) {
					for (Object row : rows) {
						results.add(toValues(row, entities));
					}
				} else {
					results.addAll(rows);
				}
				break;
			case ALIAS_TO_ENTITY_MAP:
				for (Object row : rows) {
					results.add(toMap(row));
				}
				break;
			case DISTINCT_ROOT_ENTITY:
				Set<Object> roots = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
				for (Object row : rows) {
					if (roots.add(toRoot(row))) {
						results.add(toRoot(row));
					}
				}
				break;
			default:
				for (Object row : rows) {
					results.add(toRoot(row));
				}
				break;
		}
		return results;
	}

	private static Object toRoot(Object row) {
		return row instanceof Object[] ? ((Object[]) row)[0] : row;
	}

	private Map<String, Object> toMap(Object row) {
		Object[] entities = row instanceof Object[] ? (Object[]) row : new Object[] { row };
		Map<String, Object> result = new HashMap<String, Object>();
		if (query.root.getAlias() != null) {
			result.put(query.root.getAlias(), entities[0]);
		}
		for (int i = 0; i < query.joins.size(); i++) {
			String alias = query.joins.get(i).getAlias();
			if (alias != null) {
				result.put(alias, entities[i + 1]);
			}
		}
		return result;
	}
}
