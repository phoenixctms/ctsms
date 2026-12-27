// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms;

import java.util.HashMap;
import java.util.Map;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternUtils;

/**
 * The application contexts of the generated ServiceLocator and BeanLocator, one for both. They are beans of a small context of their own (beanRefFactory.xml), which lists their
 * files, and are loaded when asked for the first time.
 */
final class ContextRegistry {

	// by location of the file that defines them:
	private static final Map<String, ClassPathXmlApplicationContext> definitions = new HashMap<String, ClassPathXmlApplicationContext>();

	private ContextRegistry() {
	}

	/**
	 * @param location the file with the definitions, on the class path if it is no URL
	 * @param id the bean there that is the application context
	 */
	static synchronized ApplicationContext getContext(String location, String id) {
		ClassPathXmlApplicationContext definition = definitions.get(location);
		if (definition == null) {
			definition = new ClassPathXmlApplicationContext(
					new String[] { ResourcePatternUtils.isUrl(location) ? location : ResourcePatternResolver.CLASSPATH_ALL_URL_PREFIX + location }, false);
			// before it is loaded: a bean that asks for the context meanwhile gets an error instead of loading it once more
			definitions.put(location, definition);
			boolean loaded = false;
			try {
				definition.refresh();
				loaded = true;
			} finally {
				if (!loaded) {
					definitions.remove(location);
				}
			}
		}
		return definition.getBean(id, ApplicationContext.class);
	}

	/**
	 * Closes the contexts defined in the file, if they were loaded. They are loaded again when asked for.
	 */
	static synchronized void close(String location) {
		ClassPathXmlApplicationContext definition = definitions.remove(location);
		if (definition != null) {
			definition.close();
		}
	}
}
