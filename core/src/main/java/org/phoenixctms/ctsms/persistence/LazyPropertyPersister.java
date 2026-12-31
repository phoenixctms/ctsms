// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.function.Consumer;

import org.hibernate.EntityNameResolver;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.bytecode.spi.ReflectionOptimizer;
import org.hibernate.cache.spi.access.EntityDataAccess;
import org.hibernate.cache.spi.access.NaturalIdDataAccess;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.mapping.BasicValue;
import org.hibernate.mapping.PersistentClass;
import org.hibernate.mapping.Property;
import org.hibernate.metamodel.RepresentationMode;
import org.hibernate.metamodel.spi.EntityInstantiator;
import org.hibernate.metamodel.spi.EntityRepresentationStrategy;
import org.hibernate.metamodel.spi.RuntimeModelCreationContext;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.persister.entity.SingleTableEntityPersister;
import org.hibernate.persister.internal.StandardPersisterClassResolver;
import org.hibernate.persister.spi.PersisterClassResolver;
import org.hibernate.property.access.spi.PropertyAccess;
import org.hibernate.proxy.HibernateProxy;
import org.hibernate.proxy.ProxyFactory;
import org.hibernate.service.spi.ServiceContributor;
import org.hibernate.type.CompositeType;
import org.hibernate.type.descriptor.java.JavaType;

/**
 * For the entities with the content of a file (&lt;basic fetch="LAZY"&gt;), whose classes are enhanced (LazyPropertyEnhancer). Hibernate 7 has no factory of proxies for an
 * enhanced class, because an object of it is a proxy itself. But it takes the lack of a factory as a reason to read the records of an association with lazy="false" one by one
 * (EntitySelectFetchInitializerBuilder): a list of probands would be a statement for the contact details of each. With a factory they are read in batches
 * (hibernate.default_batch_fetch_size), like all others.
 */
public class LazyPropertyPersister extends SingleTableEntityPersister {

	/**
	 * Hibernate calls it for each session factory it makes, whoever asks for it (META-INF/services).
	 */
	public static class Contributor implements ServiceContributor {

		@Override
		public void contribute(StandardServiceRegistryBuilder serviceRegistryBuilder) {
			serviceRegistryBuilder.addService(PersisterClassResolver.class, new StandardPersisterClassResolver() {

				@Override
				public Class<? extends EntityPersister> getEntityPersisterClass(PersistentClass entity) {
					Class<? extends EntityPersister> result = super.getEntityPersisterClass(entity);
					return result == SingleTableEntityPersister.class && entity.getProperties().stream().anyMatch(this::isLazyColumn) ? LazyPropertyPersister.class : result;
				}

				private boolean isLazyColumn(Property property) {
					return property.isLazy() && property.getValue() instanceof BasicValue;
				}
			});
		}
	}

	private static class EnhancedProxyFactory implements ProxyFactory {

		@Override
		public void postInstantiate(String entityName, Class<?> persistentClass, Set<Class<?>> interfaces, Method getIdentifierMethod, Method setIdentifierMethod,
				CompositeType componentIdType) {
		}

		@Override
		public HibernateProxy getProxy(Object id, SharedSessionContractImplementor session) {
			throw new UnsupportedOperationException("an object of an enhanced class is a proxy itself");
		}
	}

	private static class Representation implements EntityRepresentationStrategy {

		private static final ProxyFactory PROXY_FACTORY = new EnhancedProxyFactory();
		private final EntityRepresentationStrategy strategy;

		private Representation(EntityRepresentationStrategy strategy) {
			this.strategy = strategy;
		}

		@Override
		public ProxyFactory getProxyFactory() {
			return PROXY_FACTORY;
		}

		@Override
		public EntityInstantiator getInstantiator() {
			return strategy.getInstantiator();
		}

		@Override
		public boolean isBytecodeEnhanced() {
			return strategy.isBytecodeEnhanced();
		}

		@Override
		public JavaType<?> getProxyJavaType() {
			return strategy.getProxyJavaType();
		}

		@Override
		public JavaType<?> getLoadJavaType() {
			return strategy.getLoadJavaType();
		}

		@Override
		public void visitEntityNameResolvers(Consumer<EntityNameResolver> consumer) {
			strategy.visitEntityNameResolvers(consumer);
		}

		@Override
		public RepresentationMode getMode() {
			return strategy.getMode();
		}

		@Override
		@SuppressWarnings("removal")
		public ReflectionOptimizer getReflectionOptimizer() {
			return strategy.getReflectionOptimizer();
		}

		@Override
		public JavaType<?> getMappedJavaType() {
			return strategy.getMappedJavaType();
		}

		@Override
		public PropertyAccess resolvePropertyAccess(Property bootAttributeDescriptor) {
			return strategy.resolvePropertyAccess(bootAttributeDescriptor);
		}
	}

	// no value here: the constructor of the superclass asks for it already
	private EntityRepresentationStrategy representation;

	public LazyPropertyPersister(PersistentClass persistentClass, EntityDataAccess cacheAccess, NaturalIdDataAccess naturalIdAccess, RuntimeModelCreationContext creationContext) {
		super(persistentClass, cacheAccess, naturalIdAccess, creationContext);
	}

	@Override
	public EntityRepresentationStrategy getRepresentationStrategy() {
		if (representation == null) {
			EntityRepresentationStrategy strategy = super.getRepresentationStrategy();
			// without the enhancement of the build there are proxies like for other entities
			representation = getBytecodeEnhancementMetadata().isEnhancedForLazyLoading() ? new Representation(strategy) : strategy;
		}
		return representation;
	}
}
