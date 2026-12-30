// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.hibernate.QueryException;
import org.hibernate.type.BindableType;

/**
 * Renders a criteria query as HQL. Only used once, as it collects the parameters.
 */
public class HqlRenderer {

	static class Parameter {

		final String name;
		final Object value;
		/** null for the one Hibernate finds */
		final BindableType type;

		private Parameter(String name, Object value, BindableType type) {
			this.name = name;
			this.value = value;
			this.type = type;
		}
	}

	private final static String PARAMETER_PREFIX = "p";
	private final static String ALIAS_SUFFIX = "_";
	private final static String COLLECTION_INDEX = "index";

	static String quote(String text) {
		return "'" + text.replace("'", "''") + "'";
	}

	private final CriteriaQuery query;
	private final EntityMetadata.Factory metadata;
	/** the one of the query around a subquery, or null */
	private final HqlRenderer outer;
	/** shared with the subqueries */
	private final List<Parameter> parameters;
	/** shared with the subqueries */
	private final Set<String> hqlAliases;
	private final Map<String, AbstractCriteria<?>> criteriaByAlias = new HashMap<String, AbstractCriteria<?>>();
	private final Map<AbstractCriteria<?>, String> hqlAliasByCriteria = new IdentityHashMap<AbstractCriteria<?>, String>();
	private final Map<String, String> hqlAliasBySelectAlias = new HashMap<String, String>();
	private final Map<AbstractCriteria<?>, EntityMetadata> entityByCriteria = new IdentityHashMap<AbstractCriteria<?>, EntityMetadata>();

	HqlRenderer(CriteriaQuery query, EntityMetadata.Factory metadata) {
		this(query, metadata, null, new ArrayList<Parameter>(), new HashSet<String>());
	}

	private HqlRenderer(CriteriaQuery query, EntityMetadata.Factory metadata, HqlRenderer outer, List<Parameter> parameters, Set<String> hqlAliases) {
		this.query = query;
		this.metadata = metadata;
		this.outer = outer;
		this.parameters = parameters;
		this.hqlAliases = hqlAliases;
		register(query.root, CriteriaSpecification.ROOT_ALIAS);
		for (AbstractCriteria<?> join : query.joins) {
			register(join, join.path.substring(join.path.lastIndexOf('.') + 1));
		}
		entityByCriteria.put(query.root, metadata.getEntity(query.entityClass));
	}

	private void register(AbstractCriteria<?> criteria, String defaultAlias) {
		String alias = criteria.getAlias();
		if (alias != null && criteriaByAlias.put(alias, criteria) != null) {
			throw new QueryException("duplicate alias: " + alias);
		}
		// "this" and many property names are words of HQL
		hqlAliasByCriteria.put(criteria, createHqlAlias(alias != null ? alias : defaultAlias));
	}

	private String createHqlAlias(String alias) {
		String name = alias + ALIAS_SUFFIX;
		String hqlAlias = name;
		for (int i = 1; !hqlAliases.add(hqlAlias.toLowerCase()); i++) {
			hqlAlias = name + i + ALIAS_SUFFIX;
		}
		return hqlAlias;
	}

	/**
	 * @return null if no column is selected with this alias
	 */
	String getSelectAlias(String alias) {
		return query.projection != null && query.projection.hasAlias(alias) ? hqlAliasBySelectAlias.computeIfAbsent(alias, this::createHqlAlias) : null;
	}

	/**
	 * For each column selected by a projection the entity it holds the id of, null for one that is returned as it is.
	 */
	List<EntityMetadata> getSelectedEntities() {
		return query.projection.getEntities(query.root, this);
	}

	List<Parameter> getParameters() {
		return parameters;
	}

	String render() {
		String from = getFrom();
		StringBuilder hql = new StringBuilder("select ").append(getSelect()).append(from);
		if (!query.restrictions.isEmpty()) {
			hql.append(query.restrictions.stream().map(restriction -> restriction.criterion.toHql(restriction.criteria, this))
					.collect(Collectors.joining(" and ", " where ", "")));
		}
		String group = query.projection != null ? query.projection.toGroupHql(query.root, this) : null;
		if (group != null) {
			hql.append(" group by ").append(group);
		}
		if (!query.orders.isEmpty()) {
			hql.append(query.orders.stream().map(sort -> sort.order.toHql(sort.criteria, this)).collect(Collectors.joining(", ", " order by ", "")));
		}
		return hql.toString();
	}

	private String getSelect() {
		if (query.projection != null) {
			return query.projection.toHql(query.root, this);
		}
		if (outer != null) {
			throw new QueryException("subquery without a projection: " + query.entityClass.getName());
		}
		// all of them, not only the root, to load them with one statement:
		StringBuilder select = new StringBuilder(getHqlAlias(query.root));
		for (AbstractCriteria<?> join : query.joins) {
			select.append(", ").append(getHqlAlias(join));
		}
		return select.toString();
	}

	private String getFrom() {
		StringBuilder from = new StringBuilder(" from ").append(getEntity(query.root).getEntityName()).append(" ").append(getHqlAlias(query.root));
		Set<String> associations = new HashSet<String>();
		for (AbstractCriteria<?> join : query.joins) {
			getEntity(join); // fails if it is no association
			String association = getAssociation(join);
			if (!associations.add(association)) {
				throw new QueryException("duplicate association path: " + association);
			}
		}
		for (AbstractCriteria<?> join : getJoins(query.root)) {
			List<String> conditions = new ArrayList<String>();
			from.append(join.joinType == CriteriaSpecification.LEFT_JOIN ? " left join " : " inner join ");
			if (isEntityJoin(join)) {
				from.append(getEntity(join).getEntityName());
				AbstractCriteria<?> owner = getJoinOwner(join);
				conditions.add(getIdPath(owner) + " = " + getColumnPath(join, getEntity(owner).getCollectionKeyColumn(getJoinProperty(join))));
			} else {
				from.append(getAssociation(join));
			}
			from.append(" ").append(getHqlAlias(join));
			if (join.withClause != null) {
				conditions.add(join.withClause.toHql(join, this));
			}
			if (!conditions.isEmpty()) {
				from.append(" with ").append(String.join(" and ", conditions));
			}
		}
		return from.toString();
	}

	/**
	 * If to join the entity of the elements instead of the collection: Hibernate 5 takes the property "index" of the elements for the index of the collection.
	 */
	private boolean isEntityJoin(AbstractCriteria<?> join) {
		EntityMetadata owner = getEntity(getJoinOwner(join));
		String propertyName = getJoinProperty(join);
		return owner.isCollection(propertyName) && owner.isOneToMany(propertyName) && getEntity(join).hasProperty(COLLECTION_INDEX);
	}

	/**
	 * The joins below a criteria, in the order the legacy API gave them: by the position of the association in the mapping, each followed by those below it.
	 * The order matters: PostgreSQL is set up to join in the order of the statement (join_collapse_limit = 1).
	 */
	private List<AbstractCriteria<?>> getJoins(AbstractCriteria<?> owner) {
		EntityMetadata entity = getEntity(owner);
		List<AbstractCriteria<?>> result = new ArrayList<AbstractCriteria<?>>();
		query.joins.stream().filter(join -> getJoinOwner(join) == owner).sorted(Comparator.comparingInt(join -> entity.getPropertyIndex(getJoinProperty(join))))
				.forEach(join -> {
					result.add(join);
					result.addAll(getJoins(join));
				});
		return result;
	}

	private String getAssociation(AbstractCriteria<?> join) {
		return getHqlAlias(getJoinOwner(join)) + "." + getJoinProperty(join);
	}

	/**
	 * The criteria an association belongs to: the parent, or the one of the alias in front of it.
	 */
	private AbstractCriteria<?> getJoinOwner(AbstractCriteria<?> join) {
		int i = join.path.indexOf('.');
		if (i < 0) {
			return join.parent;
		}
		AbstractCriteria<?> owner = criteriaByAlias.get(join.path.substring(0, i));
		if (owner == null) {
			throw new QueryException("no criteria for the association path: " + join.path);
		}
		return owner;
	}

	private static String getJoinProperty(AbstractCriteria<?> join) {
		return join.path.substring(join.path.indexOf('.') + 1);
	}

	private String getHqlAlias(AbstractCriteria<?> criteria) {
		String hqlAlias = hqlAliasByCriteria.get(criteria);
		if (hqlAlias == null) {
			throw new QueryException("criteria is not part of the query (any more)");
		}
		return hqlAlias;
	}

	EntityMetadata getEntity(AbstractCriteria<?> criteria) {
		EntityMetadata entity = entityByCriteria.get(criteria);
		if (entity == null) {
			EntityMetadata owner = getEntity(getJoinOwner(criteria));
			entity = owner.getAssociatedEntity(getJoinProperty(criteria));
			if (entity == null) {
				throw new QueryException("no association of " + owner.getEntityName() + ": " + criteria.path);
			}
			entityByCriteria.put(criteria, entity);
		}
		return entity;
	}

	/**
	 * A property in HQL. A name with an alias in front is one of that criteria. Names that are not found in a subquery are those of the query around it.
	 * Associations are not followed, except for their id: HQL would join them without being told so.
	 */
	String getPath(AbstractCriteria<?> criteria, String propertyName) {
		return getForeignKeyPath(findPath(criteria, propertyName));
	}

	/**
	 * A property in HQL, for an association the id of the other record.
	 */
	String getColumnValue(AbstractCriteria<?> criteria, String propertyName) {
		return getAssociatedEntity(criteria, propertyName) != null ? getForeignKey(findPath(criteria, propertyName)) : getPath(criteria, propertyName);
	}

	/**
	 * The id of an association as the foreign key. HQL takes the id of the other record if the association is joined, so its table would have to be read for the condition.
	 */
	private static String getForeignKeyPath(String path) {
		int i = path.lastIndexOf('.');
		return path.indexOf('.') < i ? getForeignKey(path.substring(0, i)) : path;
	}

	private static String getForeignKey(String association) {
		return "fk(" + association + ")";
	}

	private String findPath(AbstractCriteria<?> criteria, String propertyName) {
		String path = findPath(criteria, propertyName, false);
		if (path == null) {
			throw new QueryException("no property of " + getEntity(criteria).getEntityName() + ", or its association is not joined: " + propertyName);
		}
		return path;
	}

	/**
	 * The path of a property to aggregate or to group by. Not an association: HQL would join it, without the rows that have none.
	 */
	String getValuePath(AbstractCriteria<?> criteria, String propertyName) {
		if (getAssociatedEntity(criteria, propertyName) != null) {
			throw new QueryException("association instead of a value, use its id: " + propertyName);
		}
		return getPath(criteria, propertyName);
	}

	/**
	 * @return null if the property is no association
	 */
	EntityMetadata getAssociatedEntity(AbstractCriteria<?> criteria, String propertyName) {
		String path = findPath(criteria, propertyName);
		int i = path.indexOf('.');
		String name = path.substring(i + 1);
		return name.indexOf('.') < 0 ? getAssociatedEntity(path.substring(0, i), name) : null;
	}

	private EntityMetadata getAssociatedEntity(String hqlAlias, String name) {
		AbstractCriteria<?> criteria = getCriteria(hqlAlias);
		if (criteria != null) {
			return getEntity(criteria).getAssociatedEntity(name);
		}
		return outer != null ? outer.getAssociatedEntity(hqlAlias, name) : null;
	}

	String getCollectionPath(AbstractCriteria<?> criteria, String propertyName) {
		String path = findPath(criteria, propertyName, true);
		if (path == null) {
			throw new QueryException("no collection of " + getEntity(criteria).getEntityName() + ": " + propertyName);
		}
		return path;
	}

	/**
	 * The condition that a collection has no elements. Not with "is empty" for a many-to-many, as Hibernate 5 joins the table of the elements too then.
	 */
	String getEmptyCondition(AbstractCriteria<?> criteria, String propertyName, boolean empty) {
		String path = getCollectionPath(criteria, propertyName);
		int i = path.indexOf('.');
		AbstractCriteria<?> owner = getCriteria(path.substring(0, i));
		String collectionName = path.substring(i + 1);
		if (owner == null) {
			return outer.getEmptyCondition(outer.query.root, propertyName, empty);
		}
		if (getEntity(owner).isManyToMany(collectionName)) {
			return (empty ? "not " : "") + "exists elements(" + path + ")";
		}
		return path + (empty ? " is empty" : " is not empty");
	}

	private AbstractCriteria<?> getCriteria(String hqlAlias) {
		return hqlAliasByCriteria.entrySet().stream().filter(entry -> entry.getValue().equals(hqlAlias)).map(Map.Entry::getKey).findFirst().orElse(null);
	}

	private String findPath(AbstractCriteria<?> criteria, String propertyName, boolean collection) {
		AbstractCriteria<?> owner = criteria;
		String name = propertyName;
		int i = propertyName.indexOf('.');
		if (i > 0 && criteriaByAlias.containsKey(propertyName.substring(0, i))) {
			owner = criteriaByAlias.get(propertyName.substring(0, i));
			name = propertyName.substring(i + 1);
		}
		String path = findPath(getEntity(owner), name, collection);
		if (path != null) {
			return getHqlAlias(owner) + "." + path;
		}
		// only with an alias, a wrong name should not become one of the outer query
		return outer != null && i > 0 ? outer.findOuterPath(propertyName, collection) : null;
	}

	private String findOuterPath(String propertyName, boolean collection) {
		if (criteriaByAlias.containsKey(propertyName.substring(0, propertyName.indexOf('.')))) {
			return findPath(query.root, propertyName, collection);
		}
		return outer != null ? outer.findOuterPath(propertyName, collection) : null;
	}

	private static String findPath(EntityMetadata entity, String name, boolean collection) {
		int i = name.indexOf('.');
		String propertyName = i > 0 ? name.substring(0, i) : name;
		if (!entity.hasProperty(propertyName) || entity.isCollection(propertyName) != collection) {
			return null;
		}
		if (collection) {
			return i > 0 ? null : name;
		}
		if (i > 0) {
			EntityMetadata associated = entity.getAssociatedEntity(propertyName);
			return associated != null && name.substring(i + 1).equals(associated.getIdName()) ? name : null;
		}
		return name;
	}

	String getIdPath(AbstractCriteria<?> criteria) {
		return getHqlAlias(criteria) + "." + getEntity(criteria).getIdName();
	}

	String getColumnPath(AbstractCriteria<?> criteria, String column) {
		return getForeignKeyPath(getHqlAlias(criteria) + "." + getEntity(criteria).getColumnPath(column));
	}

	/**
	 * @param alias of the criteria the column is of ("alias" for the given one), in this query or in one around it
	 */
	String getColumnPath(AbstractCriteria<?> criteria, String alias, String column) {
		if (alias.equals(SqlRestriction.OWN_ALIAS)) {
			return getColumnPath(criteria, column);
		}
		for (HqlRenderer renderer = this; renderer != null; renderer = renderer.outer) {
			if (renderer.criteriaByAlias.containsKey(alias)) {
				return renderer.getColumnPath(renderer.criteriaByAlias.get(alias), column);
			}
		}
		throw new QueryException("no criteria with the alias: " + alias);
	}

	String addParameter(Object value) {
		return addParameter(value, null);
	}

	String addParameter(Object value, BindableType type) {
		String name = PARAMETER_PREFIX + (parameters.size() + 1);
		parameters.add(new Parameter(name, value, type));
		return ":" + name;
	}

	/**
	 * The call of a function for SQL.
	 *
	 * @param sql with a question mark for each argument
	 */
	static String getSqlCall(String function, String sql, String... arguments) {
		StringBuilder hql = new StringBuilder(function).append("(").append(quote(sql));
		for (String argument : arguments) {
			hql.append(", ").append(argument);
		}
		return hql.append(")").toString();
	}

	String getSubquery(AbstractCriteria<?> criteria, DetachedCriteria subQuery) {
		return new HqlRenderer(subQuery.query, metadata, this, parameters, hqlAliases).render();
	}
}
