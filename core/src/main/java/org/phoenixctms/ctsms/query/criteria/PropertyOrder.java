// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.boot.spi.BootstrapContext;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.integrator.spi.Integrator;
import org.hibernate.mapping.PersistentClass;
import org.hibernate.mapping.Property;
import org.hibernate.service.Service;
import org.hibernate.service.spi.ServiceContributor;

/**
 * The order of the properties in the mapping of each entity. A session factory sorts them by name (Hibernate 6 and later), so they are read before that: Hibernate calls the
 * Contributor for each session factory it makes, whoever asks for it (META-INF/services).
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
		for (PersistentClass entity : metadata.getEntityBindings()) {
			propertyNamesByEntity.put(entity.getEntityName(), entity.getProperties().stream().map(Property::getName).collect(Collectors.toList()));
		}
	}

	/**
	 * @return without the id
	 */
	List<String> getPropertyNames(String entityName) {
		return propertyNamesByEntity.get(entityName);
	}
}
