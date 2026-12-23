// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.util.SecretStore;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The Signup secret of a user and the password secret of a department follow the user and the department. Without a
 * transaction the secrets are written at once (the journal entries fail here, which is only logged).
 */
public class CredentialSecretRefreshTest {

	private Path directory;
	private String previousSecretsPath;
	private CredentialSecretRefresh credentialSecretRefresh;

	@BeforeMethod
	public void createDirectory() throws IOException {
		directory = Files.createTempDirectory("ctsms-secrets");
		previousSecretsPath = System.getProperty(SecretStore.SECRETS_PATH_VARIABLE);
		System.setProperty(SecretStore.SECRETS_PATH_VARIABLE, directory.toAbsolutePath().toString());
		credentialSecretRefresh = new CredentialSecretRefresh();
		AuthTokenManager authTokenManager = new AuthTokenManager();
		// the users have no password row
		authTokenManager.setPasswordDao((PasswordDao) Proxy.newProxyInstance(PasswordDao.class.getClassLoader(), new Class[] { PasswordDao.class }, (proxy, method, args) -> null));
		credentialSecretRefresh.setAuthTokenManager(authTokenManager);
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

	private static User createUser(long id, String name) {
		User user = User.Factory.newInstance();
		user.setId(id);
		user.setName(name);
		return user;
	}

	private static Department createDepartment(long id, String nameL10nKey) {
		Department department = Department.Factory.newInstance();
		department.setId(id);
		department.setNameL10nKey(nameL10nKey);
		return department;
	}

	@Test
	public void testSignupSecretWrittenAndDeleted() throws Exception {
		User user = createUser(1L, "signup_de");
		Assert.assertEquals(CredentialSecretRefresh.getSignupSecretName("signup_de"), "signup/signup_de");
		credentialSecretRefresh.afterUserPasswordChange(user, "new", null, true);
		Assert.assertEquals(SecretStore.getSecret("signup/signup_de"), "username=signup_de\npassword=new");
		Assert.assertTrue(CredentialSecretRefresh.isSignupSecretApplied("signup/signup_de", true, "new"));
		Assert.assertFalse(CredentialSecretRefresh.isSignupSecretApplied("signup/signup_de", true, "other"));
		credentialSecretRefresh.afterUserPasswordChange(user, "new", null, false);
		Assert.assertFalse(SecretStore.exists("signup/signup_de"));
		Assert.assertTrue(CredentialSecretRefresh.isSignupSecretApplied("signup/signup_de", false, "new"));
		Assert.assertFalse(CredentialSecretRefresh.isSignupSecretApplied("signup/signup_de", true, "new"));
	}

	@Test
	public void testSignupSecretKeepsOtherLines() throws Exception {
		SecretStore.setSecret("signup/signup_de", "# the German site\nusername=signup_de\npassword=old\n");
		credentialSecretRefresh.afterUserPasswordChange(createUser(1L, "signup_de"), "new", null, true);
		Assert.assertEquals(SecretStore.getSecret("signup/signup_de"), "# the German site\nusername=signup_de\npassword=new");
	}

	@Test
	public void testPasswordOnlySignupSecretIsReplaced() throws Exception {
		SecretStore.setSecret("signup/signup_de", "old");
		credentialSecretRefresh.afterUserPasswordChange(createUser(1L, "signup_de"), "new", null, true);
		Assert.assertEquals(SecretStore.getSecret("signup/signup_de"), "username=signup_de\npassword=new");
	}

	@Test
	public void testRenamedUserKeepsSignupSecret() throws Exception {
		SecretStore.setSecret("signup/old_name", "username=old_name\npassword=p1");
		User renamed = createUser(1L, "new_name");
		credentialSecretRefresh.afterUserRename(renamed, "old_name");
		Assert.assertEquals(CredentialSecretRefresh.getSignupSecretName("new_name"), "signup/old_name");
		// a new user with the name that became free does not get the file of the renamed one
		User other = createUser(2L, "old_name");
		Assert.assertNull(CredentialSecretRefresh.getSignupSecretName("old_name"));
		credentialSecretRefresh.afterUserPasswordChange(other, "p2", null, true);
		credentialSecretRefresh.afterUserPasswordChange(other, "p2", null, false);
		credentialSecretRefresh.afterUserDelete(other);
		Assert.assertEquals(SecretStore.getSecret("signup/old_name"), "username=new_name\npassword=p1");
		// the renamed user's file is updated and deleted under its name
		credentialSecretRefresh.afterUserPasswordChange(renamed, "p3", null, true);
		Assert.assertEquals(SecretStore.getSecret("signup/old_name"), "username=new_name\npassword=p3");
		Assert.assertFalse(SecretStore.exists("signup/new_name"));
		credentialSecretRefresh.afterUserDelete(renamed);
		Assert.assertFalse(SecretStore.exists("signup/old_name"));
	}

	@Test
	public void testPasswordOnlySignupSecretIsNotDeletedWithUser() throws Exception {
		// can be the one of a renamed user
		SecretStore.setSecret("signup/old_name", "p1");
		credentialSecretRefresh.afterUserDelete(createUser(2L, "old_name"));
		Assert.assertEquals(SecretStore.getSecret("signup/old_name"), "p1");
	}

	@Test
	public void testNotAppliedWithoutSecretsDirectory() throws Exception {
		System.setProperty(SecretStore.SECRETS_PATH_VARIABLE, directory.resolve("missing").toAbsolutePath().toString());
		Assert.assertFalse(CredentialSecretRefresh.isSignupSecretApplied("signup/signup_de", true, "new"));
		Assert.assertFalse(CredentialSecretRefresh.isSignupSecretApplied("signup/signup_de", false, "new"));
		Assert.assertTrue(CredentialSecretRefresh.isSignupSecretApplied("signup/signup_de", null, "new"));
	}

	@Test
	public void testDepartmentPasswordSecretFollowsDepartment() throws Exception {
		Department department = createDepartment(1L, "site");
		credentialSecretRefresh.afterDepartmentCreate(department, "p1", null);
		Assert.assertFalse(SecretStore.exists("departments/site"));
		credentialSecretRefresh.afterDepartmentPasswordChange(department, "p2", true);
		Assert.assertEquals(SecretStore.getSecret("departments/site"), "p2");
		credentialSecretRefresh.afterDepartmentDelete(department);
		Assert.assertFalse(SecretStore.exists("departments/site"));
	}

	@Test
	public void testLeftDepartmentPasswordSecretGetsNewPassword() throws Exception {
		// left from a site deleted before: the new site of that name has another password
		SecretStore.setSecret("departments/site", "old");
		credentialSecretRefresh.afterDepartmentCreate(createDepartment(2L, "site"), "new", null);
		Assert.assertEquals(SecretStore.getSecret("departments/site"), "new");
	}
}
