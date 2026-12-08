// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * The claims of a JWT read without verifying it (e.g. which user a credential secret is for).
 */
public class Authenticator_jwtClaimsTest {

	private static String jwt(String payload) {
		Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
		return encoder.encodeToString("{\"alg\":\"HS256\"}".getBytes(StandardCharsets.UTF_8)) + "."
				+ encoder.encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + ".signature";
	}

	@Test
	public void testJwtClaims() {
		String token = jwt("{\"jti\":\"x\",\"sub\":\"1234\",\"username\":\"cron\",\"iat\":1700000000,\"iss\":\"phoenix\"}");
		Assert.assertEquals(Authenticator.getJwtSubject(token), "1234");
		Assert.assertEquals(Authenticator.getJwtUsername(token), "cron");
		Assert.assertEquals(Authenticator.getJwtIssuer(token), "phoenix");
		Assert.assertNull(Authenticator.getJwtAudience(token));
		Assert.assertFalse(Authenticator.isJwtExpiring(token));
		Assert.assertNull(Authenticator.getJwtSubject("not a token"));
		Assert.assertNull(Authenticator.getJwtSubject(null));
		Assert.assertFalse(Authenticator.isJwtExpiring(null));
	}

	@Test
	public void testJwtAudienceAndExpiry() {
		String token = jwt("{\"sub\":\"1234\",\"exp\":1700000000,\"aud\":\"query_text\"}");
		Assert.assertEquals(Authenticator.getJwtAudience(token), "query_text");
		Assert.assertTrue(Authenticator.isJwtExpiring(token));
	}

	@Test
	public void testJwtClaimIsDecoded() {
		// JSON escapes in a claim (e.g. an instance name with quotes) are decoded:
		Assert.assertEquals(Authenticator.getJwtIssuer(jwt("{\"iss\":\"Phoenix \\\"West\\\" \\u00e4\"}")), "Phoenix \"West\" \u00e4");
		// a number is no string claim:
		Assert.assertNull(Authenticator.getJwtSubject(jwt("{\"sub\":1234}")));
	}
}
