// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Stream;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Secrets are files below CTSMS_SECRETS; settings refer to them with "secret:<name>".
 */
public class SecretStoreTest {

	private Path directory;
	private String previousSecretsPath;

	@BeforeMethod
	public void createDirectory() throws IOException {
		directory = Files.createTempDirectory("ctsms-secrets");
		previousSecretsPath = System.getProperty(SecretStore.SECRETS_PATH_VARIABLE);
		System.setProperty(SecretStore.SECRETS_PATH_VARIABLE, directory.toAbsolutePath().toString());
	}

	@AfterMethod
	public void deleteDirectory() throws IOException {
		if (previousSecretsPath != null) {
			System.setProperty(SecretStore.SECRETS_PATH_VARIABLE, previousSecretsPath);
		} else {
			System.clearProperty(SecretStore.SECRETS_PATH_VARIABLE);
		}
		try (Stream<Path> files = Files.walk(directory)) {
			files.sorted(Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
		}
	}

	private boolean isPosix() {
		return directory.getFileSystem().supportedFileAttributeViews().contains("posix");
	}

	@Test
	public void testSetAndResolve() throws IOException {
		SecretStore.setSecret("query_text_llm_api_key", "sk-a=b c\\d");
		Assert.assertEquals(SecretStore.getSecret("query_text_llm_api_key"), "sk-a=b c\\d");
		Assert.assertEquals(SecretStore.resolve("secret:query_text_llm_api_key"), "sk-a=b c\\d");
	}

	@Test
	public void testNewSubDirectoryGetsGroupPermissions() throws IOException {
		if (!isPosix()) {
			throw new SkipException("no POSIX file system");
		}
		Files.setPosixFilePermissions(directory, PosixFilePermissions.fromString("rwxr-x---"));
		SecretStore.setSecret("signup/user", "value");
		Assert.assertEquals(Files.getPosixFilePermissions(directory.resolve("signup")), PosixFilePermissions.fromString("rwxr-x---"));
		Assert.assertEquals(Files.getPosixFilePermissions(directory.resolve("signup/user")), PosixFilePermissions.fromString("rw-r-----"));
	}

	@Test
	public void testPlainValuesAreNotResolved() {
		Assert.assertEquals(SecretStore.resolve("plain value"), "plain value");
		Assert.assertEquals(SecretStore.resolve(""), "");
		Assert.assertNull(SecretStore.resolve(null));
	}

	@Test
	public void testOneTrailingLineBreakIsDropped() throws IOException {
		Files.write(directory.resolve("unix"), "value\n".getBytes(StandardCharsets.UTF_8));
		Files.write(directory.resolve("windows"), "value\r\n".getBytes(StandardCharsets.UTF_8));
		Files.write(directory.resolve("two"), "value\n\n".getBytes(StandardCharsets.UTF_8));
		restrict(directory.resolve("unix"), directory.resolve("windows"), directory.resolve("two"));
		Assert.assertEquals(SecretStore.getSecret("unix"), "value");
		Assert.assertEquals(SecretStore.getSecret("windows"), "value");
		Assert.assertEquals(SecretStore.getSecret("two"), "value\n");
	}

	@Test
	public void testSubDirectoryAndList() throws IOException {
		SecretStore.setSecret("cron/mydepartment", "jwt=abc\n");
		SecretStore.setSecret("database_password", "pw");
		Assert.assertEquals(SecretStore.list(null), Arrays.asList("cron/mydepartment", "database_password"));
		Assert.assertEquals(SecretStore.list("cron"), Arrays.asList("cron/mydepartment"));
		Assert.assertTrue(SecretStore.delete("cron/mydepartment"));
		Assert.assertFalse(SecretStore.delete("cron/mydepartment"));
		Assert.assertEquals(SecretStore.list(null), Arrays.asList("database_password"));
	}

	@Test
	public void testChangedFileIsReadAgain() throws IOException {
		SecretStore.setSecret("key", "old");
		Assert.assertEquals(SecretStore.getSecret("key"), "old");
		SecretStore.setSecret("key", "new value");
		Assert.assertEquals(SecretStore.getSecret("key"), "new value");
	}

	@Test
	public void testInvalidNamesAreRejected() {
		for (String name : new String[] { "", "../etc/passwd", "cron/../../x", "/abs", ".hidden", "a//b", "a b", "a\\b" }) {
			try {
				SecretStore.setSecret(name, "x");
				Assert.fail("name must be rejected: " + name);
			} catch (IllegalArgumentException | IOException e) {
			}
		}
	}

	@Test
	public void testMissingSecretFailsWithName() {
		try {
			SecretStore.resolve("secret:missing");
			Assert.fail("missing secret must fail");
		} catch (IllegalStateException e) {
			Assert.assertTrue(e.getMessage().contains("missing"), e.getMessage());
		}
	}

	@Test
	public void testExists() throws IOException {
		Assert.assertFalse(SecretStore.exists("departments/site"));
		SecretStore.setSecret("departments/site", "password");
		Assert.assertTrue(SecretStore.exists("departments/site"));
		Assert.assertTrue(SecretStore.delete("departments/site"));
		Assert.assertFalse(SecretStore.exists("departments/site"));
	}

	@Test
	public void testMissingDirectorySettingFails() {
		System.clearProperty(SecretStore.SECRETS_PATH_VARIABLE);
		if (System.getenv(SecretStore.SECRETS_PATH_VARIABLE) != null) {
			throw new SkipException(SecretStore.SECRETS_PATH_VARIABLE + " is set in the environment");
		}
		try {
			SecretStore.getSecret("key");
			Assert.fail("unset " + SecretStore.SECRETS_PATH_VARIABLE + " must fail");
		} catch (IOException e) {
			Assert.assertTrue(e.getMessage().contains(SecretStore.SECRETS_PATH_VARIABLE), e.getMessage());
		}
	}

	@Test
	public void testNewSecretIsOwnerOnly() throws IOException {
		if (!isPosix()) {
			throw new SkipException("no POSIX file permissions");
		}
		SecretStore.setSecret("cron/mydepartment", "jwt=abc");
		Assert.assertEquals(Files.getPosixFilePermissions(directory.resolve("cron/mydepartment")), PosixFilePermissions.fromString("rw-------"));
		Assert.assertEquals(Files.getPosixFilePermissions(directory.resolve("cron")), PosixFilePermissions.fromString("rwx------"));
	}

	@Test
	public void testOthersReadableSecretIsRefused() throws IOException {
		if (!isPosix()) {
			throw new SkipException("no POSIX file permissions");
		}
		Path file = directory.resolve("database_password");
		Files.write(file, "pw".getBytes(StandardCharsets.UTF_8));
		Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r--r--"));
		try {
			SecretStore.getSecret("database_password");
			Assert.fail("others readable secret must be refused");
		} catch (IOException e) {
			Assert.assertTrue(e.getMessage().contains("others"), e.getMessage());
		}
	}

	@Test
	public void testGroupReadIsAllowedAndKept() throws IOException {
		if (!isPosix()) {
			throw new SkipException("no POSIX file permissions");
		}
		SecretStore.setSecret("database_password", "old");
		Path file = directory.resolve("database_password");
		Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r-----"));
		Assert.assertEquals(SecretStore.getSecret("database_password"), "old");
		SecretStore.setSecret("database_password", "new");
		Assert.assertTrue(Files.getPosixFilePermissions(file).contains(PosixFilePermission.GROUP_READ));
		Assert.assertEquals(SecretStore.getSecret("database_password"), "new");
	}

	@Test
	public void testGroupWriteIsKept() throws IOException {
		if (!isPosix()) {
			throw new SkipException("no POSIX file permissions");
		}
		SecretStore.setSecret("cron/mydepartment", "jwt=old\n");
		Path file = directory.resolve("cron/mydepartment");
		Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-rw----"));
		SecretStore.setSecret("cron/mydepartment", "jwt=new\n");
		Assert.assertEquals(Files.getPosixFilePermissions(file), PosixFilePermissions.fromString("rw-rw----"));
		Assert.assertEquals(SecretStore.getSecret("cron/mydepartment"), "jwt=new");
	}

	@Test
	public void testNewSecretGetsGroupReadOfItsDirectory() throws IOException {
		if (!isPosix()) {
			throw new SkipException("no POSIX file permissions");
		}
		// like cron/ and departments/ (2770), whose secrets Tomcat updates through the group:
		Path cron = Files.createDirectory(directory.resolve("cron"));
		Files.setPosixFilePermissions(cron, PosixFilePermissions.fromString("rwxrwx---"));
		SecretStore.setSecret("cron/mydepartment", "jwt=abc\n");
		Path file = cron.resolve("mydepartment");
		Assert.assertEquals(Files.getPosixFilePermissions(file), PosixFilePermissions.fromString("rw-r-----"));
		Assert.assertEquals(Files.readAttributes(file, PosixFileAttributes.class).group(), Files.readAttributes(cron, PosixFileAttributes.class).group());
	}

	@Test
	public void testListReadable() throws IOException {
		SecretStore.setSecret("cron/mydepartment", "jwt=abc\n");
		SecretStore.setSecret("departments/site", "password");
		SecretStore.setSecret("future/sub/secret", "username=a\npassword=b");
		SecretStore.setSecret("database_password", "pw");
		ArrayList<String> unreadable = new ArrayList<String>();
		Assert.assertEquals(SecretStore.listReadable(unreadable), Arrays.asList("cron/mydepartment", "database_password", "departments/site", "future/sub/secret"));
		Assert.assertTrue(unreadable.isEmpty(), unreadable.toString());
	}

	@Test
	public void testListReadableSkipsUnreadableDirectory() throws IOException {
		if (!isPosix()) {
			throw new SkipException("no POSIX file permissions");
		}
		SecretStore.setSecret("cron/mydepartment", "jwt=abc\n");
		SecretStore.setSecret("departments/site", "password");
		Path cron = directory.resolve("cron");
		Files.setPosixFilePermissions(cron, PosixFilePermissions.fromString("---------"));
		try {
			if (Files.isReadable(cron)) {
				throw new SkipException("running as root");
			}
			ArrayList<String> unreadable = new ArrayList<String>();
			Assert.assertEquals(SecretStore.listReadable(unreadable), Arrays.asList("departments/site"));
			Assert.assertEquals(unreadable, Arrays.asList("cron/"));
		} finally {
			Files.setPosixFilePermissions(cron, PosixFilePermissions.fromString("rwx------"));
		}
	}

	private void restrict(Path... files) throws IOException {
		if (isPosix()) {
			for (Path file : files) {
				Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"));
			}
		}
	}
}
