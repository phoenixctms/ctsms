// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import java.util.Properties;

import org.hibernate.boot.CacheRegionDefinition;
import org.hibernate.boot.CacheRegionDefinition.CacheRegionType;
import org.hibernate.boot.MetadataBuilder;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.spi.MetadataBuilderInitializer;

/**
 * Turns the cache of the collections on, for which the mapping files have no element. Hibernate calls it each time it reads mappings, whoever asks for it (META-INF/services),
 * and refuses the name of a collection it does not know.
 */
public class CollectionCaches implements MetadataBuilderInitializer {

	@Override
	public void contribute(MetadataBuilder metadataBuilder, StandardServiceRegistry serviceRegistry) {
		Properties usages = MappingProperties.load(MappingProperties.COLLECTION_CACHE);
		for (String role : usages.stringPropertyNames()) {
			// no name of the region: it is the one of the collection
			metadataBuilder.applyCacheRegionDefinition(new CacheRegionDefinition(CacheRegionType.COLLECTION, role, usages.getProperty(role), null, true));
		}
	}
}
