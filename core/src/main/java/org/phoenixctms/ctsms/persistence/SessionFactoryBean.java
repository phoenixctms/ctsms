// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import java.io.IOException;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.BootstrapServiceRegistryBuilder;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.integrator.spi.Integrator;
import org.hibernate.service.spi.SessionFactoryServiceRegistry;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;

/**
 * The session factory of Spring that also keeps what Hibernate read from the mappings, as the session factory itself does not know all of it (the SQL types of the columns).
 */
public class SessionFactoryBean extends LocalSessionFactoryBean {

	private class MetadataKeeper implements Integrator {

		@Override
		public void integrate(Metadata metadata, SessionFactoryImplementor sessionFactory, SessionFactoryServiceRegistry serviceRegistry) {
			SessionFactoryBean.this.metadata = metadata;
		}

		@Override
		public void disintegrate(SessionFactoryImplementor sessionFactory, SessionFactoryServiceRegistry serviceRegistry) {
			SessionFactoryBean.this.metadata = null;
		}
	}

	private Metadata metadata;

	@Override
	public void afterPropertiesSet() throws IOException {
		// as LocalSessionFactoryBean makes them, plus the integrator:
		setMetadataSources(new MetadataSources(new BootstrapServiceRegistryBuilder()
				.applyClassLoader(getResourceLoader().getClassLoader())
				.applyIntegrator(new MetadataKeeper())
				.build()));
		super.afterPropertiesSet();
	}

	public Metadata getMetadata() {
		return metadata;
	}
}
