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
 * Only the sites (ctsms_sites) of the Signup settings can be saved in ctsms; within a site every key is allowed.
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
	public void testSitesOnly() {
		Assert.assertNull(checkError(""));
		Assert.assertNull(checkError("# nothing set\n"));
		Assert.assertNull(checkError("ctsms_sites:\n  my_site:\n    default: 1\n    uri: 'https://other.example.org'\n    credentials:\n      en:\n        username: 'u'\n        password: 'secret:signup/u'\n"));
	}

	@Test
	public void testOtherTopLevelKeysRefused() {
		String error = checkError("ctsms_settings_refresh_secs: 0\nctsms_sites:\n  my_site:\n    default: 1\nsystem_timezone: 'UTC'\n");
		Assert.assertNotNull(error);
		Assert.assertTrue(error.contains("ctsms_settings_refresh_secs, system_timezone"), error);
	}

	@Test
	public void testInvalidStillRefused() {
		Assert.assertNotNull(checkError("ctsms_sites: 1\n"));
		Assert.assertNotNull(checkError("ctsms_sites:\n  my_site: 1\n"));
		Assert.assertNotNull(checkError("- a list\n"));
	}
}
