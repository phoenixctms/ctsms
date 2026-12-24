// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.executable.migration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.KeyPair;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.CryptoUtil_keyDerivationTest;
import org.phoenixctms.ctsms.security.DepartmentPasswordKey;
import org.phoenixctms.ctsms.util.SecretStore;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * A copy of the database and the password of a site open all encrypted data of the site, only not the private keys of the
 * users: no other key, file or secret is needed. Nothing is written. Needs a database (after dbtool -ucv), so it is skipped unless it is given, with the l10n key
 * of the site:
 *
 * <pre>
 * CTSMS_TEST_SITE_PASSWORD=... JAVA_TOOL_OPTIONS="-Dctsms.test.jdbcUrl=jdbc:postgresql://localhost/copy?user=...&amp;password=... -Dctsms.test.site=..."
 *     mvn -f core/pom.xml surefire:test -DskipTests=false -Dtest=SelfContainedDatabaseTest
 * </pre>
 *
 * (Not with -DargLine: the pom sets the argLine of the tests, so the one of the command line is not used and the test is skipped.)
 *
 * The signatures are checked by dbtool -vs. Not part of it are the local passwords of OpenID users (PasswordUnlock), which
 * the browser or the provider opens.
 */
public class SelfContainedDatabaseTest {

	private static final class Column {

		private final String table;
		private final String departmentSql;
		private final String column;
		private final String ivColumn;
		private final boolean serialized;

		private Column(String table, String departmentSql, String column, String ivColumn, boolean serialized) {
			this.table = table;
			this.departmentSql = departmentSql;
			this.column = column;
			this.ivColumn = ivColumn;
			this.serialized = serialized;
		}
	}

	private static List<Column> getColumns() {
		ArrayList<Column> result = new ArrayList<Column>();
		String userDepartment = null;
		for (EncryptedValueUpgrader.ValueTable table : EncryptedValueUpgrader.TABLES) {
			if ("job".equals(table.name)) {
				userDepartment = table.departmentSql;
			}
			for (EncryptedValueUpgrader.Value value : table.values) {
				result.add(new Column(table.name, table.departmentSql, value.column, value.ivColumn, value.md5Column == null));
			}
		}
		result.add(new Column("job", userDepartment, "data", "data_iv", false));
		result.add(new Column("mass_mail_recipient", "(select p.department_fk from proband p where p.id = t.proband_fk)", "encrypted_mime_message_data",
				"mime_message_data_iv", false));
		result.add(new Column("signature", "(select p.department_fk from proband p, proband_list_entry l, ecrf_status_entry s "
				+ "where s.id = t.ecrf_status_entry_fk and l.id = s.list_entry_fk and p.id = l.proband_fk)", "encrypted_subject_salt", "subject_salt_iv", false));
		return result;
	}

	private static boolean opens(SecretKey key, byte[] iv, byte[] encrypted, boolean serialized) {
		try {
			byte[] plainText = CryptoUtil.decrypt(iv, key, encrypted);
			if (serialized) {
				CryptoUtil.deserializeValue(plainText);
			}
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	private static Department getDepartment(Connection connection, String site) throws Exception {
		try (PreparedStatement statement = connection.prepareStatement("select * from department where name_l10n_key = ?")) {
			statement.setString(1, site);
			try (ResultSet row = statement.executeQuery()) {
				Assert.assertTrue(row.next(), site);
				Department department = Department.Factory.newInstance();
				department.setId(row.getLong("id"));
				department.setNameL10nKey(site);
				department.setCryptoVersion(row.getLong("crypto_version"));
				department.setKeySalt(row.getBytes("key_salt"));
				department.setKeyIv(row.getBytes("key_iv"));
				department.setEncryptedKey(row.getBytes("encrypted_key"));
				department.setDepartmentPasswordSalt(row.getBytes("department_password_salt"));
				department.setDepartmentPasswordHash(row.getBytes("department_password_hash"));
				return department;
			}
		}
	}

	private static Password getPassword(ResultSet row, Department department) throws Exception {
		User user = User.Factory.newInstance();
		user.setId(row.getLong("user_fk"));
		user.setDepartment(department);
		Password password = Password.Factory.newInstance();
		password.setId(row.getLong("id"));
		password.setUser(user);
		password.setCryptoVersion(row.getLong("crypto_version"));
		password.setPasswordHashSalt(row.getBytes("password_hash_salt"));
		password.setPasswordHash(row.getBytes("password_hash"));
		password.setPasswordSalt(row.getBytes("password_salt"));
		password.setPasswordIv(row.getBytes("password_iv"));
		password.setEncryptedPassword(row.getBytes("encrypted_password"));
		password.setDepartmentPasswordSalt(row.getBytes("department_password_salt"));
		password.setDepartmentPasswordIv(row.getBytes("department_password_iv"));
		password.setEncryptedDepartmentPassword(row.getBytes("encrypted_department_password"));
		password.setOtpSecretSalt(row.getBytes("otp_secret_salt"));
		password.setOtpSecretIv(row.getBytes("otp_secret_iv"));
		password.setEncryptedOtpSecret(row.getBytes("encrypted_otp_secret"));
		return password;
	}

	@Test
	public void test_sitePasswordOpensAllDataOfTheSite() throws Exception {
		String url = System.getProperty("ctsms.test.jdbcUrl");
		String site = System.getProperty("ctsms.test.site");
		String plainDepartmentPassword = System.getenv("CTSMS_TEST_SITE_PASSWORD");
		if (url == null || site == null || plainDepartmentPassword == null) {
			throw new SkipException("no database given");
		}
		CryptoUtil_keyDerivationTest.setBundles();
		// no secrets directory
		Assert.assertNull(System.getProperty(SecretStore.SECRETS_PATH_VARIABLE));
		Assert.assertNull(System.getenv(SecretStore.SECRETS_PATH_VARIABLE));
		ArrayList<String> failed = new ArrayList<String>();
		try (Connection connection = DriverManager.getConnection(url)) {
			connection.setReadOnly(true);
			connection.setAutoCommit(false);
			Department department = getDepartment(connection, site);
			Assert.assertTrue(CryptoUtil.checkDepartmentPassword(department, plainDepartmentPassword), "password of the site");
			SecretKey key = CryptoUtil.getDepartmentKey(CryptoUtil.decryptDepartmentKey(department, plainDepartmentPassword));
			checkPasswords(connection, department, CryptoUtil.getDepartmentPasswordKey(department, plainDepartmentPassword), failed);
			checkPrivateKeys(connection, department, CryptoUtil.getDepartmentPasswordKey(department, plainDepartmentPassword), failed);
			List<Column> columns = getColumns();
			checkAllColumnsAreRead(connection, columns);
			for (Column column : columns) {
				checkColumn(connection, department, key, column, failed);
			}
		}
		Assert.assertTrue(failed.isEmpty(), failed.toString());
	}

	private static void checkPasswords(Connection connection, Department department, DepartmentPasswordKey key, List<String> failed) throws Exception {
		long rows = 0l;
		long formerRows = 0l;
		long otpSecrets = 0l;
		// a former password (one with a successor) holds nothing of the site any more, see CryptoUtil.clearFormerPassword
		try (PreparedStatement statement = connection.prepareStatement("select p.*, exists (select 1 from password n where n.previous_password_fk = p.id) as former"
				+ " from password p, users u where u.id = p.user_fk and u.department_fk = ?")) {
			statement.setLong(1, department.getId());
			try (ResultSet row = statement.executeQuery()) {
				while (row.next()) {
					Password password = getPassword(row, department);
					if (row.getBoolean("former")) {
						if (!CryptoUtil.isCleared(password) || password.getEncryptedPassword() != null || row.getBytes("encrypted_otp_secret") != null
								|| row.getBytes("token_key") != null) {
							failed.add("password id " + password.getId() + ": a former password that is not cleared");
						}
						formerRows++;
						continue;
					}
					try {
						Assert.assertFalse(CryptoUtil.isLegacy(password), "crypto version");
						Assert.assertTrue(CryptoUtil.checkStoredPassword(password, key), "stored key");
						Assert.assertTrue(CryptoUtil.isConsistent(password, key), "department password");
						if (password.getEncryptedOtpSecret() != null) {
							Assert.assertFalse(CryptoUtil.decryptOtpSecret(password, key).isEmpty(), "authenticator secret");
							otpSecrets++;
						}
					} catch (Exception | AssertionError e) {
						failed.add("password id " + password.getId() + ": " + e.getMessage());
					}
					rows++;
				}
			}
		}
		System.out.println("passwords: " + rows + ", with authenticator secret: " + otpSecrets + ", former passwords (cleared): " + formerRows);
	}

	/**
	 * The exception: only the password of the user opens the private key.
	 */
	private static void checkPrivateKeys(Connection connection, Department department, DepartmentPasswordKey key, List<String> failed) throws Exception {
		long rows = 0l;
		try (PreparedStatement statement = connection
				.prepareStatement("select k.* from key_pair k, users u where u.key_pair_fk = k.id and k.encrypted_private_key is not null and u.department_fk = ?")) {
			statement.setLong(1, department.getId());
			try (ResultSet row = statement.executeQuery()) {
				while (row.next()) {
					KeyPair keyPair = KeyPair.Factory.newInstance();
					keyPair.setId(row.getLong("id"));
					keyPair.setPrivateKeySalt(row.getBytes("private_key_salt"));
					keyPair.setPrivateKeyIv(row.getBytes("private_key_iv"));
					keyPair.setEncryptedPrivateKey(row.getBytes("encrypted_private_key"));
					long[] cryptoVersions = new long[] { CryptoUtil.CRYPTO_VERSION_LEGACY, CryptoUtil.CRYPTO_VERSION_MASTER_KEY };
					for (long cryptoVersion : cryptoVersions) {
						keyPair.setCryptoVersion(cryptoVersion);
						try {
							CryptoUtil.getPrivateKey(CryptoUtil.decryptPrivateKey(keyPair, key));
							failed.add("key pair id " + keyPair.getId() + ": the password of the site opens the private key");
						} catch (Exception e) {
							// as it has to be
						}
					}
					if (row.getLong("crypto_version") != CryptoUtil.KEY_PAIR_CRYPTO_VERSION || row.getBytes("user_seal") == null) {
						failed.add("key pair id " + keyPair.getId() + ": not stored for the user only");
					}
					rows++;
				}
			}
		}
		System.out.println("private keys the password of the site does not open: " + rows);
	}

	/**
	 * A column added later is not forgotten.
	 */
	private static void checkAllColumnsAreRead(Connection connection, List<Column> columns) throws Exception {
		TreeSet<String> expected = new TreeSet<String>();
		try (PreparedStatement statement = connection
				.prepareStatement("select table_name || '.' || column_name from information_schema.columns where table_schema = 'public' and column_name like '%\\_iv' "
						+ "and table_name not in ('department', 'key_pair', 'password', 'password_unlock')");
				ResultSet row = statement.executeQuery()) {
			while (row.next()) {
				expected.add(row.getString(1));
			}
		}
		TreeSet<String> read = new TreeSet<String>();
		for (Column column : columns) {
			read.add(column.table + "." + column.ivColumn);
		}
		Assert.assertEquals(read, expected);
	}

	/**
	 * The department of a row is the one of its proband. Journal entries, jobs and enrollment status entries have none: the
	 * one of the user is taken, who can have been in another department at that time. So their values may stay closed, but
	 * not many; they are listed.
	 */
	private static void checkColumn(Connection connection, Department department, SecretKey key, Column column, List<String> failed) throws Exception {
		boolean ofProband = column.departmentSql.contains("proband p");
		long opened = 0l;
		ArrayList<Long> closed = new ArrayList<Long>();
		try (PreparedStatement statement = connection.prepareStatement("select t.id, t." + column.ivColumn + ", t." + column.column + " from " + column.table + " t where t."
				+ column.column + " is not null and t." + column.ivColumn + " is not null and " + column.departmentSql + " = ?")) {
			// file contents are large
			statement.setFetchSize(column.serialized ? 1000 : 1);
			statement.setLong(1, department.getId());
			try (ResultSet row = statement.executeQuery()) {
				while (row.next()) {
					if (opens(key, row.getBytes(2), row.getBytes(3), column.serialized)) {
						opened++;
					} else {
						closed.add(row.getLong(1));
					}
				}
			}
		}
		System.out.println(column.table + "." + column.column + ": " + opened + " opened, " + closed.size() + " not"
				+ (closed.isEmpty() ? "" : " " + closed.subList(0, Math.min(closed.size(), 10))));
		if (!closed.isEmpty() && (ofProband || closed.size() > opened)) {
			failed.add(column.table + "." + column.column + ": " + closed.size() + " values are not opened");
		}
	}
}
