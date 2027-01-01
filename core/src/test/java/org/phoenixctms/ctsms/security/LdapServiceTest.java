// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2027.
//
package org.phoenixctms.ctsms.security;

import java.lang.reflect.Constructor;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.springframework.ldap.NamingException;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * A directory that is stopped or does not answer: the login gets an exception after the timeouts of the settings.
 */
public class LdapServiceTest {

	private static final String PROVIDER = "test";
	private static int bundles = 0;
	private Path bundleFile;

	@BeforeMethod
	public void setBundles() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
	}

	@AfterMethod
	public void restore() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		if (bundleFile != null) {
			Files.deleteIfExists(bundleFile);
			bundleFile = null;
		}
	}

	/**
	 * A settings file of its own, as the bundles are cached by their name.
	 */
	private LdapService createLdapService(int port, String... settings) throws Exception {
		String baseName = "ctsms-settings-ldap-test-" + (bundles++);
		bundleFile = Paths.get(LdapServiceTest.class.getProtectionDomain().getCodeSource().getLocation().toURI()).resolve(baseName + ".properties");
		String content = "ldap_providers=" + PROVIDER + "\n"
				+ "ldap_test_url=ldap://127.0.0.1:" + port + "\n"
				+ "ldap_test_auth_filter_format=(uid={0})\n"
				+ "ldap_test_anonymous_read_only=true\n"
				+ String.join("\n", settings) + "\n";
		Files.write(bundleFile, content.getBytes(StandardCharsets.US_ASCII));
		Constructor<Settings> constructor = Settings.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		constructor.newInstance().setSettingsBundleBasename(baseName);
		return new LdapService();
	}

	private static long getMillisUntilFailure(LdapService ldapService) {
		AuthenticationVO auth = new AuthenticationVO();
		auth.setUsername("somebody");
		auth.setPassword("something");
		long start = System.nanoTime();
		Assert.assertThrows(NamingException.class, () -> ldapService.authenticate(PROVIDER, auth));
		return (System.nanoTime() - start) / 1000000l;
	}

	@Test
	public void testDefaultTimeouts() {
		Assert.assertEquals(Settings.getInt(SettingCodes.LDAP_CONNECT_TIMEOUT_SECS, Bundle.SETTINGS, -1), 10);
		Assert.assertEquals(Settings.getInt(SettingCodes.LDAP_READ_TIMEOUT_SECS, Bundle.SETTINGS, -1), 10);
		Assert.assertEquals(DefaultSettings.LDAP_CONNECT_TIMEOUT_SECS, 10);
		Assert.assertEquals(DefaultSettings.LDAP_READ_TIMEOUT_SECS, 10);
	}

	@Test(timeOut = 60000l)
	public void testReadTimeout() throws Exception {
		// connections are accepted by the system, but nobody answers
		try (ServerSocket directory = new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))) {
			for (int secs : new int[] { 1, 3 }) {
				long millis = getMillisUntilFailure(createLdapService(directory.getLocalPort(), "ldap_read_timeout_secs=" + secs));
				Assert.assertTrue(millis >= secs * 1000l - 100l && millis < secs * 1000l + 1900l, millis + " ms with a timeout of " + secs + " s");
				Files.deleteIfExists(bundleFile);
			}
		}
	}

	@Test(timeOut = 60000l)
	public void testStoppedDirectory() throws Exception {
		int port;
		try (ServerSocket directory = new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))) {
			port = directory.getLocalPort();
		}
		Assert.assertTrue(getMillisUntilFailure(createLdapService(port)) < 9000l);
	}
}
