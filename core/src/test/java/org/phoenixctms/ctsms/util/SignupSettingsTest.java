// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import java.lang.reflect.Constructor;

import org.phoenixctms.ctsms.exception.ServiceException;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * The Signup settings saved in ctsms are the sites (by their key in ctsms_sites of settings.yml, without ctsms_sites);
 * within a site every key is allowed.
 */
public class SignupSettingsTest {

	@BeforeClass
	public void setUp() throws Exception {
		// the bundle of the exception messages, set by Spring in the application
		Constructor<L10nUtil> constructor = L10nUtil.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		constructor.newInstance().setServiceExceptionMessagesBundleBasename("ctsms-serviceexceptionmessages");
	}

	private static String checkError(String text) {
		try {
			SignupSettings.check(text);
			return null;
		} catch (ServiceException e) {
			return e.getMessage();
		}
	}

	@Test
	public void testSites() {
		Assert.assertNull(checkError(""));
		Assert.assertNull(checkError("# nothing set\n"));
		Assert.assertNull(checkError("my_site:\n  default: 1\n  uri: 'https://other.example.org'\n  credentials:\n    en:\n      username: 'u'\n      password: 'secret:signup/u'\nother_site:\n  default: 0\n"));
	}

	@Test
	public void testSettingsRefused() {
		// the sites below ctsms_sites (as in settings.yml), and settings that are no site
		String error = checkError("ctsms_sites:\n  my_site:\n    default: 1\n");
		Assert.assertNotNull(error);
		Assert.assertTrue(error.contains("without ctsms_sites"), error);
		error = checkError("my_site:\n  default: 1\nctsms_settings_refresh_secs: 0\n");
		Assert.assertNotNull(error);
		Assert.assertTrue(error.contains("ctsms_settings_refresh_secs"), error);
	}

	@Test
	public void testInvalidStillRefused() {
		Assert.assertNotNull(checkError("my_site: 1\n"));
		Assert.assertNotNull(checkError("- a list\n"));
	}

	@Test
	public void testChangesComment() throws ServiceException {
		Assert.assertEquals(SignupSettings.getChangesComment("a:\n  default: 1\nb:\n  default: 0\n", "a:\n  default: 1\nb:\n  default: 1\nc:\n  label: 'C'\n"), "b, c");
		// from the old form (the sites below ctsms_sites): only the changed sites
		Assert.assertEquals(SignupSettings.getChangesComment("ctsms_sites:\n  a:\n    default: 1\n", "a:\n  default: 1\n"), "");
		Assert.assertEquals(SignupSettings.getChangesComment("ctsms_sites:\n  a:\n    default: 1\n", "a:\n  default: 0\n"), "a");
	}
}
