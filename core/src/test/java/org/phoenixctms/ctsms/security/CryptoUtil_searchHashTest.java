// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.phoenixctms.ctsms.util.CoreUtil;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Search hashes: HMAC-SHA256 tokens per column, told from the AES-ECB ones of before by their length.
 */
public class CryptoUtil_searchHashTest {

	private SecretKey key;

	private static byte[] hmac(byte[] key, byte[]... data) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(key, "HmacSHA256"));
		for (int i = 0; i < data.length; i++) {
			mac.update(data[i]);
		}
		return mac.doFinal();
	}

	/**
	 * A search hash of a value without word substrings, as CryptoUtil wrote it before.
	 */
	public static byte[] legacyHash(SecretKey key, Serializable value) throws Exception {
		Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");
		cipher.init(Cipher.ENCRYPT_MODE, key);
		return cipher.doFinal(MessageDigest.getInstance("MD5").digest(CoreUtil.serialize(value)));
	}

	private static byte[] stored(byte[] token) {
		byte[] result = Arrays.copyOf(token, token.length + 1);
		result[token.length] = 1;
		return result;
	}

	@BeforeMethod
	public void setUp() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		key = CryptoUtil.createRandomKey();
		CoreUtil.getUserContext().setDepartmentKey(key);
		Assert.assertTrue(CryptoUtil.isHashForSearch());
	}

	@AfterMethod(alwaysRun = true)
	public void tearDown() {
		CoreUtil.clearUserContext();
	}

	@DataProvider
	public Object[][] values() {
		return new Object[][] { { null }, { "Huber" }, { "M\u00fcller \u0141" }, { new Date(-86400000l) } };
	}

	/**
	 * Computed here from the RFCs: a change of the key derivation or of the input makes all stored hashes useless.
	 */
	@Test(dataProvider = "values")
	public void test_tokenIsHmacOfColumnAndValue(Serializable value) throws Exception {
		byte[] indexKey = hmac(hmac(new byte[32], key.getEncoded()), "ctsms search hash".getBytes(StandardCharsets.UTF_8), new byte[] { 1 });
		byte[] expected = Arrays.copyOf(
				hmac(indexKey, "bank_account.iban_hash".getBytes(StandardCharsets.UTF_8), new byte[1], CoreUtil.serialize(value)), 16);
		Assert.assertEquals(CryptoUtil.hashForSearchFilter(SearchHashColumn.BANK_ACCOUNT_IBAN, value), expected);
		Assert.assertEquals(CryptoUtil.hashForSearch(SearchHashColumn.BANK_ACCOUNT_IBAN, value), stored(expected));
		Assert.assertEquals(CryptoUtil.hashForSearch(key, SearchHashColumn.BANK_ACCOUNT_IBAN, CoreUtil.serialize(value)), stored(expected));
	}

	@Test(dataProvider = "values")
	public void test_legacyTokenFindsLegacyHashes(Serializable value) throws Exception {
		Assert.assertEquals(CryptoUtil.legacyHashForSearchFilter(value), legacyHash(key, value));
	}

	@Test
	public void test_everyColumnAndDepartmentHasOtherTokens() throws Exception {
		HashSet<String> tokens = new HashSet<String>();
		for (SearchHashColumn column : SearchHashColumn.values()) {
			Assert.assertTrue(tokens.add(Arrays.toString(CryptoUtil.hashForSearchFilter(column, "Huber"))));
		}
		CoreUtil.getUserContext().setDepartmentKey(CryptoUtil.createRandomKey());
		Assert.assertTrue(tokens.add(Arrays.toString(CryptoUtil.hashForSearchFilter(SearchHashColumn.FILE_TITLE, "Huber"))));
	}

	@Test
	public void test_formatIsKnownByTheLength() throws Exception {
		Assert.assertFalse(CryptoUtil.isLegacySearchHash(null));
		for (int substrings = 1; substrings < 40; substrings++) {
			Assert.assertTrue(CryptoUtil.isLegacySearchHash(new byte[16 * substrings]));
			Assert.assertFalse(CryptoUtil.isLegacySearchHash(new byte[16 * substrings + 1]));
		}
		Assert.assertFalse(CryptoUtil.isLegacySearchHash(CryptoUtil.hashForSearch(SearchHashColumn.FILE_TITLE, "Huber")));
		Assert.assertEquals(SearchHashColumn.getPositionSql("?", "?", "a.b"), "position(case when octet_length(a.b) % 16 = 0 then ? else ? end in a.b)");
	}

	/**
	 * Every search hash of the schema is known, and has a property of its entity.
	 */
	@Test
	public void test_allColumnsOfTheSchema() throws Exception {
		TreeSet<String> expected = new TreeSet<String>();
		String table = null;
		Matcher matcher = Pattern.compile("create table (\\w+)|^\\s+(\\w+_HASH) BYTEA", Pattern.MULTILINE)
				.matcher(new String(Files.readAllBytes(Paths.get("db/schema-create.sql")), StandardCharsets.UTF_8));
		while (matcher.find()) {
			if (matcher.group(1) != null) {
				table = matcher.group(1).toLowerCase();
			} else {
				expected.add(table + "." + matcher.group(2).toLowerCase());
			}
		}
		expected.removeIf(column -> column.startsWith("department.") || column.startsWith("password."));
		// never written:
		Assert.assertTrue(expected.remove("proband_contact_particulars.data_hash"));
		TreeSet<String> columns = new TreeSet<String>();
		for (SearchHashColumn column : SearchHashColumn.values()) {
			columns.add(column.getQualifiedName());
			Assert.assertSame(SearchHashColumn.fromColumn(column.getTableName(), column.getColumnName()), column);
			Class<?> entity = Class.forName("org.phoenixctms.ctsms.domain." + column.getEntityName());
			Assert.assertEquals(CoreUtil.getPropertyClass(entity, column.getPropertyName()), byte[].class, column.name());
			Assert.assertSame(SearchHashColumn.fromProperty(entity, column.getPropertyName()), column);
			Assert.assertSame(SearchHashColumn.fromProperty(Class.forName(entity.getName() + "Impl"), column.getPropertyName()), column);
		}
		Assert.assertEquals(columns, expected);
		Assert.assertNull(SearchHashColumn.fromProperty(org.phoenixctms.ctsms.domain.Department.class, "departmentPasswordHash"));
	}
}
