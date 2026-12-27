// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms;

import java.lang.reflect.Field;

import org.springframework.beans.BeansException;
import org.springframework.context.ConfigurableApplicationContext;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class ContextRegistryTest {

	private static final String LOCATION = "contextRegistryTest.xml";

	private static ConfigurableApplicationContext getContext() {
		return (ConfigurableApplicationContext) ContextRegistry.getContext(LOCATION, "testContext");
	}

	/** Back to the default settings, which init(null, null) of the bean locator does not do without loading that context. */
	private static void reset(Object locator) throws Exception {
		for (String name : new String[] { "beanFactoryReferenceLocation", "beanRefFactoryReferenceId" }) {
			Field field = locator.getClass().getDeclaredField(name);
			field.setAccessible(true);
			field.set(locator, null);
		}
	}

	@AfterMethod(alwaysRun = true)
	public void close() throws Exception {
		ContextRegistry.close(LOCATION);
		reset(ServiceLocator.instance());
		reset(BeanLocator.instance());
	}

	@Test
	public void testLoadedOnce() {
		ConfigurableApplicationContext context = getContext();
		Assert.assertTrue(context.isActive());
		Assert.assertSame(getContext(), context);
	}

	@Test
	public void testLocatorsShareContext() {
		ServiceLocator.instance().init(LOCATION, "testContext");
		BeanLocator.instance().init(LOCATION, "testContext");
		ConfigurableApplicationContext context = (ConfigurableApplicationContext) ServiceLocator.instance().getContext();
		Assert.assertSame(BeanLocator.instance().getContext(), context);
		ServiceLocator.instance().shutdown();
		Assert.assertFalse(context.isActive());
	}

	@Test
	public void testLoadedAgainAfterClose() {
		ConfigurableApplicationContext context = getContext();
		ContextRegistry.close(LOCATION);
		Assert.assertFalse(context.isActive());
		ConfigurableApplicationContext other = getContext();
		Assert.assertNotSame(other, context);
		Assert.assertTrue(other.isActive());
	}

	@Test
	public void testMissingFile() {
		Assert.assertThrows(BeansException.class, () -> ContextRegistry.getContext("classpath:missing.xml", "testContext"));
		// no trace of the first attempt:
		Assert.assertThrows(BeansException.class, () -> ContextRegistry.getContext("classpath:missing.xml", "testContext"));
		ContextRegistry.close("classpath:missing.xml");
	}
}
