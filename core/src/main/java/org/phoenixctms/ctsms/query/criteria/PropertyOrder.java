// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.hibernate.MappingException;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.boot.spi.BootstrapContext;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.integrator.spi.Integrator;
import org.hibernate.mapping.PersistentClass;
import org.hibernate.mapping.Property;
import org.hibernate.service.Service;
import org.hibernate.service.spi.ServiceContributor;
import org.phoenixctms.ctsms.persistence.MappingProperties;

/**
 * The order of the properties of each entity in the model. Hibernate does not know it: the mapping files have them by kind, and it sorts them by name. So the order comes from a
 * file that is generated with the mapping files. Hibernate calls the Contributor for each session factory it makes, whoever asks for it (META-INF/services).
 */
class PropertyOrder implements Service {

	public static class Contributor implements ServiceContributor, Integrator {

		@Override
		public void contribute(StandardServiceRegistryBuilder serviceRegistryBuilder) {
			serviceRegistryBuilder.addService(PropertyOrder.class, new PropertyOrder());
		}

		@Override
		public void integrate(Metadata metadata, BootstrapContext bootstrapContext, SessionFactoryImplementor sessionFactory) {
			of(sessionFactory).read(metadata);
		}
	}

	static PropertyOrder of(SessionFactoryImplementor sessionFactory) {
		return sessionFactory.getServiceRegistry().requireService(PropertyOrder.class);
	}

	private final Map<String, List<String>> propertyNamesByEntity = new ConcurrentHashMap<String, List<String>>();

	private void read(Metadata metadata) {
		Properties order = MappingProperties.load(MappingProperties.PROPERTY_ORDER);
		for (PersistentClass entity : metadata.getEntityBindings()) {
			List<String> propertyNames = Arrays.asList(order.getProperty(entity.getEntityName(), "").split(","));
			Set<String> mapped = entity.getProperties().stream().map(Property::getName).collect(Collectors.toCollection(TreeSet::new));
			if (propertyNames.size() != mapped.size() || !mapped.equals(new TreeSet<String>(propertyNames))) {
				throw new MappingException(entity.getEntityName() + " has the properties " + mapped + ", but in " + MappingProperties.PROPERTY_ORDER + " are " + propertyNames);
			}
			propertyNamesByEntity.put(entity.getEntityName(), propertyNames);
		}
	}

	/**
	 * @return without the id
	 */
	List<String> getPropertyNames(String entityName) {
		return propertyNamesByEntity.get(entityName);
	}
}
