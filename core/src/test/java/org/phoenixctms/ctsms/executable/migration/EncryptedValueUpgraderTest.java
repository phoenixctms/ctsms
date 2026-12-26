// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.executable.migration;

import java.io.InvalidClassException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.enumeration.SignatureModule;
import org.phoenixctms.ctsms.security.CipherText;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.CryptoUtil_keyDerivationTest;
import org.phoenixctms.ctsms.security.CryptoUtil_valueEncryptionTest;
import org.phoenixctms.ctsms.security.EcrfSignature;
import org.phoenixctms.ctsms.security.EntitySignature;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.phoenixctms.ctsms.security.TrialSignature;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.testng.Assert;
import org.testng.annotations.Test;

public class EncryptedValueUpgraderTest {

	@Test
	public void test_valueStaysTheSameWithTheKeyThatOpensIt() throws Exception {
		SecretKey key = CryptoUtil.createRandomKey();
		SecretKey other = CryptoUtil.createRandomKey();
		List<SecretKey> keys = Arrays.asList(CryptoUtil.createRandomKey(), key);
		byte[] plainText = CoreUtil.serialize("a value");
		// also with padding that is right by chance for a wrong key:
		for (int i = 0; i < 2000; i++) {
			CipherText legacy = CryptoUtil_valueEncryptionTest.legacyEncrypt(key, plainText);
			CipherText current = EncryptedValueUpgrader.upgradeValue(legacy.getIv(), legacy.getCipherText(), null, i % 2 == 0 ? other : null, keys);
			Assert.assertFalse(CryptoUtil.isLegacyValue(current.getIv()));
			Assert.assertEquals(CryptoUtil.decrypt(current.getIv(), key, current.getCipherText()), plainText);
		}
	}

	@Test
	public void test_valueOfAnotherDepartmentIsLeft() throws Exception {
		CipherText legacy = CryptoUtil_valueEncryptionTest.legacyEncrypt(CryptoUtil.createRandomKey(), CoreUtil.serialize("a value"));
		Assert.assertNull(EncryptedValueUpgrader.upgradeValue(legacy.getIv(), legacy.getCipherText(), null, null, Arrays.asList(CryptoUtil.createRandomKey())));
	}

	@Test
	public void test_fileContentIsCheckedByItsMd5() throws Exception {
		SecretKey key = CryptoUtil.createRandomKey();
		CipherText legacy = CryptoUtil_valueEncryptionTest.legacyEncrypt(key, "content".getBytes(StandardCharsets.UTF_8));
		CipherText current = EncryptedValueUpgrader.upgradeValue(legacy.getIv(), legacy.getCipherText(), "9a0364b9e99bb480dd25e1f0284c8555", key, Arrays.asList(key));
		Assert.assertEquals(CryptoUtil.decrypt(current.getIv(), key, current.getCipherText()), "content".getBytes(StandardCharsets.UTF_8));
		Assert.assertNull(EncryptedValueUpgrader.upgradeValue(legacy.getIv(), legacy.getCipherText(), "00000000000000000000000000000000", key, Arrays.asList(key)));
	}

	@Test
	public void test_unexpectedTypeIsReported() throws Exception {
		SecretKey key = CryptoUtil.createRandomKey();
		CipherText legacy = CryptoUtil_valueEncryptionTest.legacyEncrypt(key, CoreUtil.serialize(1l));
		Assert.assertThrows(InvalidClassException.class,
				() -> EncryptedValueUpgrader.upgradeValue(legacy.getIv(), legacy.getCipherText(), null, key, Arrays.asList(key)));
	}

	/**
	 * Every encrypted column of the schema is upgraded, or left on purpose.
	 */
	@Test
	public void test_allEncryptedColumnsAreCovered() throws Exception {
		TreeSet<String> expected = new TreeSet<String>();
		String table = null;
		Matcher matcher = Pattern.compile("create table (\\w+)|^\\s+(\\w+)_IV BYTEA", Pattern.MULTILINE)
				.matcher(new String(Files.readAllBytes(Paths.get("db/schema-create.sql")), StandardCharsets.UTF_8));
		while (matcher.find()) {
			if (matcher.group(1) != null) {
				table = matcher.group(1).toLowerCase();
			} else {
				expected.add(table + "." + matcher.group(2).toLowerCase() + "_iv");
			}
		}
		Assert.assertTrue(expected.size() > 40, expected.toString());
		// the keys and passwords, by crypto version (CryptoVersionUpgrader):
		expected.removeIf(column -> column.startsWith("department.") || column.startsWith("key_pair.") || column.startsWith("password."));
		// large, stay as they are:
		Assert.assertTrue(expected.remove("job.data_iv"));
		Assert.assertTrue(expected.remove("mass_mail_recipient.mime_message_data_iv"));
		// newer than the authenticated encryption:
		Assert.assertTrue(expected.remove("signature.subject_salt_iv"));
		TreeSet<String> covered = new TreeSet<String>();
		TreeSet<String> signed = new TreeSet<String>();
		for (EncryptedValueUpgrader.ValueTable valueTable : EncryptedValueUpgrader.TABLES) {
			for (EncryptedValueUpgrader.Value value : valueTable.values) {
				Assert.assertTrue(covered.add(valueTable.name + "." + value.ivColumn), value.ivColumn);
				if (valueTable.signed) {
					signed.add(valueTable.name + "." + value.column);
				}
			}
		}
		Assert.assertEquals(covered, expected);
		Assert.assertEquals(signed, new TreeSet<String>(Arrays.asList("proband_contact_particulars.encrypted_first_name", "proband_contact_particulars.encrypted_last_name",
				"proband_contact_particulars.encrypted_date_of_birth")));
	}

	/**
	 * The hashes are stored again with the value they are made of, each once.
	 */
	@Test
	public void test_allSearchHashesAreCovered() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		SecretKey key = CryptoUtil.createRandomKey();
		TreeSet<SearchHashColumn> covered = new TreeSet<SearchHashColumn>();
		for (EncryptedValueUpgrader.ValueTable valueTable : EncryptedValueUpgrader.TABLES) {
			for (EncryptedValueUpgrader.Value value : valueTable.values) {
				for (EncryptedValueUpgrader.Hash hash : value.hashes) {
					Assert.assertTrue(covered.add(hash.column), hash.column.name());
					Assert.assertEquals(hash.column.getTableName(), valueTable.name);
					String text = "M\u00fcller-Huber";
					String hashed = text;
					if (hash.column == SearchHashColumn.PROBAND_CONTACT_PARTICULARS_FIRST_NAME_NORMALIZED) {
						hashed = CommonUtil.normalizeFirstName(text);
					} else if (hash.column == SearchHashColumn.PROBAND_CONTACT_PARTICULARS_LAST_NAME_NORMALIZED) {
						hashed = CommonUtil.normalizeLastName(text);
					} else {
						Assert.assertEquals(hash.column.getColumnName(), value.column.replace("encrypted_", "") + "_hash");
					}
					Assert.assertEquals(hash.getHash(key, CoreUtil.serialize(text)), CryptoUtil.hashForSearch(key, hash.column, CoreUtil.serialize(hashed)));
				}
			}
		}
		Assert.assertEquals(covered, new TreeSet<SearchHashColumn>(Arrays.asList(SearchHashColumn.values())));
	}

	@Test
	public void test_signedValuesWaitForTheSignatures() {
		Assert.assertNotNull(EncryptedValueUpgrader.getSignedReason(Collections.<SignatureModule> emptySet(), "1 ECRF_SIGNATURE"));
		// none yet, but the next one would be made of the encrypted values
		Assert.assertNotNull(EncryptedValueUpgrader.getSignedReason(Collections.singleton(SignatureModule.ECRF_SIGNATURE_V3), null));
		Assert.assertNull(EncryptedValueUpgrader.getSignedReason(Collections.<SignatureModule> emptySet(), null));
	}

	/**
	 * A new signature version: does it still sign encrypted values? Then it belongs to CIPHERTEXT_MODULES, otherwise it is
	 * an exception here.
	 */
	@Test
	public void test_allSignatureModulesAreKnown() {
		TreeSet<SignatureModule> modules = new TreeSet<SignatureModule>(Arrays.asList(SignatureModule.values()));
		modules.removeAll(Arrays.asList(SignatureModule.ECRF_SIGNATURE_V4, SignatureModule.TRIAL_SIGNATURE_V5, SignatureModule.TRIAL_SIGNATURE_V6));
		Assert.assertEquals(EntitySignature.CIPHERTEXT_MODULES, modules);
		// those of new signatures: the values are stored again as soon as the former signatures are gone
		Assert.assertNull(EncryptedValueUpgrader.getSignedReason(EnumSet.of(EcrfSignature.MODULE, TrialSignature.MODULE), null));
	}
}
