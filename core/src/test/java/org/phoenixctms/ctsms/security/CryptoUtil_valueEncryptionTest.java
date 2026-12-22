// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InvalidClassException;
import java.io.Serializable;
import java.security.GeneralSecurityException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.util.CoreUtil;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Values are written in AES-GCM, and read in AES-GCM and in the AES-CBC of before; external files stay AES-CBC; nothing
 * but the types stored is deserialized.
 */
public class CryptoUtil_valueEncryptionTest {

	private SecretKey key;

	/**
	 * A value as CryptoUtil wrote it before AES-GCM.
	 */
	public static CipherText legacyEncrypt(SecretKey key, byte[] plainText) throws Exception {
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		cipher.init(Cipher.ENCRYPT_MODE, key);
		return new CipherText(cipher.getIV(), cipher.doFinal(plainText));
	}

	@BeforeMethod
	public void setUp() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		key = CryptoUtil.createRandomKey();
		CoreUtil.getUserContext().setDepartmentKey(key);
	}

	@AfterMethod(alwaysRun = true)
	public void tearDown() {
		CoreUtil.clearUserContext();
	}

	@DataProvider
	public Object[][] values() {
		return new Object[][] { { null }, { "" }, { "M\u00fcller \u0141" }, { new Date(-86400000l) }, { new byte[0] }, { new byte[100000] } };
	}

	@Test(dataProvider = "values")
	public void test_currentAndLegacyValuesAreRead(Serializable value) throws Exception {
		CipherText current = CryptoUtil.encryptValue(value);
		Assert.assertEquals(current.getIv().length, 12);
		Assert.assertFalse(CryptoUtil.isLegacyValue(current.getIv()));
		Assert.assertEquals(CryptoUtil.decryptValue(current.getIv(), current.getCipherText()), value);
		CipherText legacy = legacyEncrypt(key, CoreUtil.serialize(value));
		Assert.assertEquals(legacy.getIv().length, 16);
		Assert.assertTrue(CryptoUtil.isLegacyValue(legacy.getIv()));
		Assert.assertEquals(CryptoUtil.decryptValue(legacy.getIv(), legacy.getCipherText()), value);
	}

	@Test
	public void test_everyNonceIsNew() throws Exception {
		HashSet<String> nonces = new HashSet<String>();
		for (int i = 0; i < 1000; i++) {
			Assert.assertTrue(nonces.add(Arrays.toString(CryptoUtil.encryptValue("same").getIv())));
		}
	}

	@Test
	public void test_everyChangedByteIsDetected() throws Exception {
		CipherText cipherText = CryptoUtil.encryptValue("a value");
		for (int i = 0; i < cipherText.getCipherText().length; i++) {
			byte[] changed = cipherText.getCipherText().clone();
			changed[i] ^= 1;
			Assert.assertThrows(AEADBadTagException.class, () -> CryptoUtil.decryptValue(cipherText.getIv(), changed));
		}
		byte[] changedIv = cipherText.getIv().clone();
		changedIv[0] ^= 1;
		Assert.assertThrows(AEADBadTagException.class, () -> CryptoUtil.decryptValue(changedIv, cipherText.getCipherText()));
	}

	@Test
	public void test_wrongKeyIsDetected() throws Exception {
		CipherText cipherText = CryptoUtil.encryptValue("a value");
		Assert.assertThrows(AEADBadTagException.class,
				() -> CryptoUtil.decryptValue(cipherText.getIv(), CryptoUtil.createRandomKey(), cipherText.getCipherText()));
	}

	@Test
	public void test_otherTypesAreNotDeserialized() throws Exception {
		Serializable[] values = new Serializable[] { new ArrayList<String>(), new HashMap<String, String>(), 1l, new String[] { "a" }, new Object[] { new Date() },
				new Timestamp(0l), Thread.State.NEW };
		for (Serializable value : values) {
			CipherText legacy = legacyEncrypt(key, CoreUtil.serialize(value));
			Assert.assertThrows(InvalidClassException.class, () -> CryptoUtil.decryptValue(legacy.getIv(), legacy.getCipherText()));
			// and are not stored
			Assert.assertThrows(IllegalArgumentException.class, () -> CryptoUtil.encryptValue(value));
		}
	}

	@Test
	public void test_externalFilesStayCbc() throws Exception {
		byte[] content = new byte[100000];
		Arrays.fill(content, (byte) 7);
		ByteArrayOutputStream file = new ByteArrayOutputStream();
		CipherStream stream = CryptoUtil.createEncryptionStream(file);
		stream.write(content);
		stream.close();
		Assert.assertEquals(stream.getIv().length, 16);
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		cipher.init(Cipher.DECRYPT_MODE, key, new javax.crypto.spec.IvParameterSpec(stream.getIv()));
		Assert.assertEquals(cipher.doFinal(file.toByteArray()), content);
		Assert.assertEquals(CryptoUtil.createDecryptionStream(stream.getIv(), new ByteArrayInputStream(file.toByteArray())).readAllBytes(), content);
	}

	@Test
	public void test_valuesAreReadAsStream() throws Exception {
		// a stored mass mail message, a file stored in the database
		byte[] content = new byte[100000];
		CipherText current = CryptoUtil.encrypt(content);
		CipherText legacy = legacyEncrypt(key, content);
		Assert.assertEquals(CryptoUtil.createDecryptionStream(current.getIv(), new ByteArrayInputStream(current.getCipherText())).readAllBytes(), content);
		Assert.assertEquals(CryptoUtil.createDecryptionStream(legacy.getIv(), new ByteArrayInputStream(legacy.getCipherText())).readAllBytes(), content);
		current.getCipherText()[5] ^= 1;
		try (InputStream changed = CryptoUtil.createDecryptionStream(current.getIv(), new ByteArrayInputStream(current.getCipherText()))) {
			Assert.assertThrows(IOException.class, () -> changed.readAllBytes());
		}
	}

	@Test
	public void test_searchHashIsTheSameForBothFormats() throws Exception {
		byte[] hash = CryptoUtil.hashForSearch(SearchHashColumn.FILE_TITLE, "Huber");
		CipherText legacy = legacyEncrypt(key, CoreUtil.serialize("Huber"));
		CipherText current = CryptoUtil.encryptValue("Huber");
		Assert.assertEquals(CryptoUtil.hashForSearch(key, SearchHashColumn.FILE_TITLE, CryptoUtil.decrypt(legacy.getIv(), key, legacy.getCipherText())), hash);
		Assert.assertEquals(CryptoUtil.hashForSearch(key, SearchHashColumn.FILE_TITLE, CryptoUtil.decrypt(current.getIv(), key, current.getCipherText())), hash);
	}

	@Test
	public void test_otherIvLengthsAreRefused() throws Exception {
		CipherText cipherText = CryptoUtil.encryptValue("a value");
		Assert.assertThrows(GeneralSecurityException.class, () -> CryptoUtil.decryptValue(new byte[8], cipherText.getCipherText()));
	}
}
