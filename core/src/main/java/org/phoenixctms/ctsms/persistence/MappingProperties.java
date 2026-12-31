// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.hibernate.MappingException;

/**
 * The generated files beside the mapping files, for what the format of the mapping files has no place for (see hibernate.hbm.xml.vsl).
 */
public final class MappingProperties {

	/**
	 * The names of the properties by entity, in the order of the model.
	 */
	private static final String PROPERTY_ORDER = "property-order.properties";
	/**
	 * How a collection is cached, by its role. Collections without a cache are not in there.
	 */
	public static final String COLLECTION_CACHE = "collection-cache.properties";

	private static final Properties ORDER = load(PROPERTY_ORDER);

	public static Properties load(String fileName) {
		Properties properties = new Properties();
		try (InputStream in = MappingProperties.class.getClassLoader().getResourceAsStream(fileName)) {
			if (in == null) {
				throw new MappingException("no " + fileName + " beside the mapping files");
			}
			properties.load(in);
		} catch (IOException e) {
			throw new MappingException("cannot read " + fileName, e);
		}
		return properties;
	}

	/**
	 * @return in the order of the model
	 */
	public static List<String> getPropertyNames(String entityName) {
		String names = ORDER.getProperty(entityName);
		if (names == null) {
			throw new MappingException(entityName + " is not in " + PROPERTY_ORDER);
		}
		return Arrays.asList(names.split(","));
	}

	private MappingProperties() {
	}
}
