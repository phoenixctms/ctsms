// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Credential secrets hold "jwt=..." or "username=..." and "password=..." lines. After a password change core replaces
 * one value and must keep everything else.
 */
public class CoreUtil_credentialSecretTest {

	private static String jwt(String payload) {
		Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
		return encoder.encodeToString("{\"alg\":\"HS256\"}".getBytes(StandardCharsets.UTF_8)) + "."
				+ encoder.encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + ".signature";
	}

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

	@Test
	public void testJwtClaims() {
		String token = jwt("{\"jti\":\"x\",\"sub\":\"1234\",\"username\":\"cron\",\"iat\":1700000000,\"iss\":\"phoenix\"}");
		Assert.assertEquals(CoreUtil.getJwtSubject(token), "1234");
		Assert.assertEquals(CoreUtil.getJwtUsername(token), "cron");
		Assert.assertEquals(CoreUtil.getJwtIssuer(token), "phoenix");
		Assert.assertNull(CoreUtil.getJwtAudience(token));
		Assert.assertFalse(CoreUtil.isJwtExpiring(token));
		Assert.assertNull(CoreUtil.getJwtSubject("not a token"));
		Assert.assertNull(CoreUtil.getJwtSubject(null));
		Assert.assertFalse(CoreUtil.isJwtExpiring(null));
	}

	@Test
	public void testJwtAudienceAndExpiry() {
		String token = jwt("{\"sub\":\"1234\",\"exp\":1700000000,\"aud\":\"query_text\"}");
		Assert.assertEquals(CoreUtil.getJwtAudience(token), "query_text");
		Assert.assertTrue(CoreUtil.isJwtExpiring(token));
	}

	@Test
	public void testJwtClaimIsDecoded() {
		// JSON escapes in a claim (e.g. an instance name with quotes) are decoded:
		Assert.assertEquals(CoreUtil.getJwtIssuer(jwt("{\"iss\":\"Phoenix \\\"West\\\" \\u00e4\"}")), "Phoenix \"West\" \u00e4");
		// a number is no string claim:
		Assert.assertNull(CoreUtil.getJwtSubject(jwt("{\"sub\":1234}")));
	}
}
