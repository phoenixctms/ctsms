// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataBuilder;
import org.hibernate.boot.model.relational.ColumnOrderingStrategyLegacy;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.spi.MetadataBuilderInitializer;
import org.hibernate.mapping.Column;
import org.hibernate.mapping.Constraint;
import org.hibernate.mapping.PersistentClass;
import org.hibernate.mapping.Property;
import org.hibernate.mapping.Table;
import org.hibernate.mapping.Value;

/**
 * The columns of a new table in the order of the properties in the model, instead of sorted by name. A join table starts with the columns of the first collection it is for, and
 * its primary key has the order of the table, which decides what the index of the key is good for. Only for DDL (SchemaScripts), Hibernate does not ask for it otherwise.
 */
public class ColumnOrder extends ColumnOrderingStrategyLegacy {

	/**
	 * Hibernate calls it each time it reads mappings, whoever asks for it (META-INF/services).
	 */
	public static class Initializer implements MetadataBuilderInitializer {

		@Override
		public void contribute(MetadataBuilder metadataBuilder, StandardServiceRegistry serviceRegistry) {
			metadataBuilder.applyColumnOrderingStrategy(new ColumnOrder());
		}
	}

	private static List<Property> getProperties(PersistentClass entity) {
		return MappingProperties.getPropertyNames(entity.getEntityName()).stream().map(entity::getProperty).collect(Collectors.toList());
	}

	private static void add(Value value, Collection<Column> tableColumns, Set<Column> result) {
		// a column of another table can be equal, so the ones of the table
		tableColumns.stream().filter(value.getColumns()::contains).forEach(result::add);
	}

	@Override
	public List<Column> orderTableColumns(Table table, Metadata metadata) {
		Collection<Column> columns = table.getColumns();
		Set<Column> result = new LinkedHashSet<Column>();
		List<PersistentClass> entities = metadata.getEntityBindings().stream().sorted(Comparator.comparing(PersistentClass::getEntityName)).collect(Collectors.toList());
		for (PersistentClass entity : entities) {
			if (entity.getTable() == table) {
				add(entity.getIdentifier(), columns, result);
			}
			for (Property property : getProperties(entity)) {
				if (property.getValue() instanceof org.hibernate.mapping.Collection) {
					org.hibernate.mapping.Collection collection = (org.hibernate.mapping.Collection) property.getValue();
					if (!collection.isOneToMany() && collection.getCollectionTable() == table) {
						add(collection.getKey(), columns, result);
						add(collection.getElement(), columns, result);
					}
				} else if (entity.getTable() == table) {
					add(property.getValue(), columns, result);
				}
			}
		}
		// the columns only the entity at the other end knows
		result.addAll(columns);
		return new ArrayList<Column>(result);
	}

	@Override
	public List<Column> orderConstraintColumns(Constraint constraint, Metadata metadata) {
		return orderTableColumns(constraint.getTable(), metadata).stream().filter(constraint.getColumns()::contains).collect(Collectors.toList());
	}
}
