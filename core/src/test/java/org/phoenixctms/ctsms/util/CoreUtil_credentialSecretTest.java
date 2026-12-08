// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Credential secrets hold "jwt=..." or "username=..." and "password=..." lines. After a password change core replaces
 * one value and must keep everything else.
 */
public class CoreUtil_credentialSecretTest {

	@Test
	public void testValues() {
		String secret = "username= cron \npassword= p=w \r\n";
		Assert.assertEquals(CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_USERNAME_KEY), "cron");
		// a password is taken as is, "=" included:
		Assert.assertEquals(CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY), " p=w ");
		Assert.assertNull(CoreUtil.getCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_JWT_KEY));
		Assert.assertNull(CoreUtil.getCredentialSecretValue(null, CoreUtil.CREDENTIAL_SECRET_JWT_KEY));
	}

	@Test
	public void testLastLineCounts() {
		Assert.assertEquals(CoreUtil.getCredentialSecretValue("jwt=a\njwt=b", CoreUtil.CREDENTIAL_SECRET_JWT_KEY), "b");
	}

	@Test
	public void testSetKeepsOtherLinesAndLineBreaks() {
		String secret = "# cron user\r\nusername=cron\r\npassword=old\r\nextra=1";
		Assert.assertEquals(CoreUtil.setCredentialSecretValue(secret, CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY, "n=ew"),
				"# cron user\r\nusername=cron\r\npassword=n=ew\r\nextra=1");
		Assert.assertEquals(CoreUtil.setCredentialSecretValue("jwt=old\n", CoreUtil.CREDENTIAL_SECRET_JWT_KEY, "new"), "jwt=new\n");
		Assert.assertEquals(CoreUtil.setCredentialSecretValue("jwt=old", CoreUtil.CREDENTIAL_SECRET_JWT_KEY, "new"), "jwt=new");
	}

	@Test
	public void testSetWithoutKeyLine() {
		Assert.assertNull(CoreUtil.setCredentialSecretValue("plain database password", CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY, "new"));
		Assert.assertNull(CoreUtil.setCredentialSecretValue(null, CoreUtil.CREDENTIAL_SECRET_PASSWORD_KEY, "new"));
	}
}
