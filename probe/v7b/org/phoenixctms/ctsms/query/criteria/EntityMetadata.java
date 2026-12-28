// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.Arrays;

import org.hibernate.MappingException;
import org.hibernate.QueryException;
import org.hibernate.SessionFactory;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.persister.collection.AbstractCollectionPersister;
import org.hibernate.persister.entity.AbstractEntityPersister;
import org.hibernate.type.AssociationType;
import org.hibernate.type.CollectionType;
import org.hibernate.type.Type;

/**
 * What the builder needs to know of the mapping of an entity: the only part of it that uses the internals of Hibernate.
 */
class EntityMetadata {

	static class Factory {

		private final SessionFactoryImplementor sessionFactory;

		Factory(SessionFactory sessionFactory) {
			this.sessionFactory = sessionFactory.unwrap(SessionFactoryImplementor.class);
		}

		/**
		 * @param entityClass an entity or its interface
		 */
		EntityMetadata getEntity(Class<?> entityClass) {
			java.util.List<String> names = new java.util.ArrayList<String>();
			sessionFactory.getMappingMetamodel().forEachEntityDescriptor(entity -> {
				if (entityClass.isAssignableFrom(entity.getMappedClass())) {
					names.add(entity.getEntityName());
				}
			});
			String[] implementors = names.toArray(new String[0]);
			if (implementors.length != 1) {
				throw new QueryException(implementors.length + " entities of " + entityClass.getName());
			}
			return getEntity(implementors[0]);
		}

		private EntityMetadata getEntity(String entityName) {
			return new EntityMetadata(this, (AbstractEntityPersister) sessionFactory.getMappingMetamodel().getEntityDescriptor(entityName));
		}
	}

	private final Factory factory;
	private final AbstractEntityPersister persister;

	private EntityMetadata(Factory factory, AbstractEntityPersister persister) {
		this.factory = factory;
		this.persister = persister;
	}

	String getEntityName() {
		return persister.getEntityName();
	}

	Class<?> getMappedClass() {
		return persister.getMappedClass();
	}

	String getIdName() {
		return persister.getIdentifierPropertyName();
	}

	/**
	 * @return null if there is no such property
	 */
	private Type getType(String propertyName) {
		if (propertyName.equals(getIdName())) {
			return persister.getIdentifierType();
		}
		int index = Arrays.asList(persister.getPropertyNames()).indexOf(propertyName);
		return index >= 0 ? persister.getPropertyTypes()[index] : null;
	}

	/**
	 * @return the position in the mapping, -1 if there is no such property (or it is the id)
	 */
	private static final java.util.Map<Class<?>, java.util.List<String>> MAPPED_NAMES = new java.util.concurrent.ConcurrentHashMap<>();
	/** Hibernate 7 sorts the properties by name, this is the order in the mapping file */
	private java.util.List<String> getMappedNames() {
		return MAPPED_NAMES.computeIfAbsent(persister.getMappedClass(), c -> {
			java.util.List<String> names = new java.util.ArrayList<>();
			try (java.io.InputStream in = c.getResourceAsStream("/" + c.getName().replace('.', '/').replaceAll("Impl$", "") + ".hbm.xml")) {
				java.util.regex.Matcher m = java.util.regex.Pattern.compile("<(?:property|many-to-one|one-to-one|set|bag|list|map)\\s+(?:[a-z-]+=\"[^\"]*\"\\s+)*?name=\"([^\"]+)\"").matcher(new String(in.readAllBytes(), "UTF-8"));
				while (m.find()) names.add(m.group(1));
			} catch (java.io.IOException e) { throw new RuntimeException(e); }
			return names;
		});
	}
	int getPropertyIndex(String propertyName) {
		return getMappedNames().indexOf(propertyName) >= 0 && Arrays.asList(persister.getPropertyNames()).contains(propertyName) ? getMappedNames().indexOf(propertyName) : -1;
	}

	boolean hasProperty(String propertyName) {
		return getType(propertyName) != null;
	}

	boolean isCollection(String propertyName) {
		Type type = getType(propertyName);
		return type != null && type.isCollectionType();
	}

	/**
	 * The entity (or the one of the elements) of an association.
	 *
	 * @return null if the property is no association
	 */
	EntityMetadata getAssociatedEntity(String propertyName) {
		Type type = getType(propertyName);
		if (type == null || !type.isAssociationType()) {
			return null;
		}
		try {
			return factory.getEntity(((AssociationType) type).getAssociatedEntityName(factory.sessionFactory));
		} catch (MappingException e) {
			// a collection of values
			return null;
		}
	}

	private AbstractCollectionPersister getCollection(String propertyName) {
		return (AbstractCollectionPersister) factory.sessionFactory.getMappingMetamodel().getCollectionDescriptor(((CollectionType) getType(propertyName)).getRole());
	}

	boolean isManyToMany(String collectionName) {
		return getCollection(collectionName).isManyToMany();
	}

	boolean isOneToMany(String collectionName) {
		return getCollection(collectionName).isOneToMany();
	}

	String getCollectionTable(String collectionName) {
		return getCollection(collectionName).getTableName();
	}

	/**
	 * The column of the collection table with the id of this entity.
	 */
	String getCollectionKeyColumn(String collectionName) {
		return getCollection(collectionName).getKeyColumnNames()[0];
	}

	String getColumn(String propertyName) {
		Type type = getType(propertyName);
		if (type == null || type.isCollectionType()) {
			throw new QueryException("no column of " + getEntityName() + ": " + propertyName);
		}
		return persister.getPropertyColumnNames(propertyName)[0];
	}

	/**
	 * The path of the property a column belongs to: the property itself, or the id of an association.
	 */
	String getColumnPath(String column) {
		if (column.equalsIgnoreCase(getColumn(getIdName()))) {
			return getIdName();
		}
		for (String propertyName : persister.getPropertyNames()) {
			Type type = getType(propertyName);
			if (!type.isCollectionType() && type.getColumnSpan(factory.sessionFactory.getRuntimeMetamodels()) == 1 && column.equalsIgnoreCase(getColumn(propertyName))) {
				return type.isAssociationType() ? propertyName + "." + getAssociatedEntity(propertyName).getIdName() : propertyName;
			}
		}
		throw new QueryException("no property of " + getEntityName() + " with the column " + column);
	}
}
