// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.TimeZone;

import org.phoenixctms.ctsms.enumeration.KeyPairAlgorithm;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * The text of the digests: it must never change, or the existing signatures fail. The reference value is made with another
 * implementation (Python hashlib) of the same text.
 */
public class SignedContentTest {

	private static final String REFERENCE = "b22fbfe2a768624a98db86cf0393e5a09c8f79c7b1fa1bb20a1f62d24305423f";

	private static SignedContent content() throws Exception {
		SignedContent content = new SignedContent();
		content.text("text", "a=b\nc").text("umlaut", "\u00e4\u20ac1").text("empty", "").text("none", null).number("number", 42l).decimal("decimal", 1.1d).bool("bool", true)
				.literal("literal", KeyPairAlgorithm.RSA_3072).timestamp("timestamp", Timestamp.valueOf("2026-03-29 12:34:56.789"))
				.date("date", new SimpleDateFormat("yyyy-MM-dd").parse("1940-04-01")).time("time", new SimpleDateFormat("HH:mm").parse("08:05")).data("data", new byte[] { 1, 2, 3 })
				.ids("ids", Arrays.asList(10l, 2l, 3l));
		return content;
	}

	@Test
	public void testDigestIsFixed() throws Exception {
		Assert.assertEquals(SignedContent.toHex(content().getDigest()), REFERENCE);
	}

	@Test
	public void testDigestDoesNotDependOnTheTimeZone() throws Exception {
		TimeZone timeZone = TimeZone.getDefault();
		try {
			String[] ids = { "UTC", "America/New_York", "Asia/Tokyo", "Europe/Vienna" };
			for (int i = 0; i < ids.length; i++) {
				TimeZone.setDefault(TimeZone.getTimeZone(ids[i]));
				Assert.assertEquals(SignedContent.toHex(content().getDigest()), REFERENCE, ids[i]);
			}
		} finally {
			TimeZone.setDefault(timeZone);
		}
	}

	@Test
	public void testValuesCannotBeTakenForOthers() throws Exception {
		Assert.assertNotEquals(new SignedContent().text("a", "1\nb=s1:2").getDigest(), new SignedContent().text("a", "1").text("b", "2").getDigest());
		Assert.assertNotEquals(new SignedContent().text("a", null).getDigest(), new SignedContent().text("a", "").getDigest());
		Assert.assertNotEquals(new SignedContent().text("a", "1").getDigest(), new SignedContent().number("a", 1l).getDigest());
		Assert.assertThrows(IllegalArgumentException.class, () -> new SignedContent().number("a", 1.5d));
	}

	@Test
	public void testCommentDoesNotChangeTheDigest() throws Exception {
		StringBuilder comment = new StringBuilder();
		byte[] digest = new SignedContent(comment, ": ", "\n").text("a", "1").decimal("b", 1.5d).getDigest();
		Assert.assertEquals(digest, new SignedContent().text("a", "1").decimal("b", 1.5d).getDigest());
		Assert.assertEquals(comment.toString(), "a: 1\nb: 1.5");
	}
}
