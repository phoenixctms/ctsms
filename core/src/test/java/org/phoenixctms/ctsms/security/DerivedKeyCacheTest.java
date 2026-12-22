// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The keys a password opens are kept in the JVM, so only the first call with a password runs the slow derivation. A
 * wrong password always does.
 */
public class DerivedKeyCacheTest {

	private static final String USER_PASSWORD = CryptoUtil_keyDerivationTest.USER_PASSWORD;
	private static final String DEPARTMENT_PASSWORD = CryptoUtil_keyDerivationTest.DEPARTMENT_PASSWORD;
	private Department department;
	private User user;
	private Password password;

	@BeforeMethod
	public void create() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(60000l, 100);
		department = CryptoUtil_keyDerivationTest.currentDepartment(DEPARTMENT_PASSWORD, CryptoUtil.createRandomKey().getEncoded());
		user = CryptoUtil_keyDerivationTest.user(department);
		password = CryptoUtil_keyDerivationTest.currentPassword(user, USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		CoreUtil.clearUserContext();
	}

	@AfterMethod
	public void restore() {
		CoreUtil.clearUserContext();
		DerivedKeyCache.configure(null, null);
	}

	/**
	 * The slow derivations of a password check, as a new call (no keys of the call before).
	 */
	private static long check(Password password, String plainPassword, boolean expected) throws Exception {
		CoreUtil.clearUserContext();
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		Assert.assertEquals(CryptoUtil.checkPassword(password, plainPassword), expected);
		return CryptoUtil.getMasterKeyDerivationCount() - derivations;
	}

	@Test
	public void testSecondCheckIsNotDerived() throws Exception {
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		Assert.assertEquals(DerivedKeyCache.size(), 1);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 0l);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 0l);
	}

	@Test
	public void testWrongPasswordIsAlwaysDerived() throws Exception {
		Assert.assertEquals(check(password, "wrong", false), 1l);
		// nothing kept for a wrong password
		Assert.assertEquals(DerivedKeyCache.size(), 0);
		Assert.assertEquals(check(password, "wrong", false), 1l);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		// also when the right one is kept, and it does not take the right one's keys away
		Assert.assertEquals(check(password, "wrong", false), 1l);
		Assert.assertEquals(check(password, "wrong", false), 1l);
		Assert.assertEquals(DerivedKeyCache.size(), 1);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 0l);
	}

	@Test
	public void testKeysAreKeptPerPassword() throws Exception {
		// the same plain password of another user
		Password other = CryptoUtil_keyDerivationTest.currentPassword(CryptoUtil_keyDerivationTest.user(department), USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		Assert.assertEquals(check(other, USER_PASSWORD, true), 1l);
		Assert.assertEquals(DerivedKeyCache.size(), 2);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 0l);
		Assert.assertEquals(check(other, USER_PASSWORD, true), 0l);
		Assert.assertNotSame(CryptoUtil.verifyPassword(password, USER_PASSWORD), CryptoUtil.verifyPassword(other, USER_PASSWORD));
	}

	@Test
	public void testIdleTimeout() throws Exception {
		final long[] now = new long[] { 1000000l };
		DerivedKeyCache.setClock(() -> now[0]);
		try {
			DerivedKeyCache.configure(300l, 100);
			Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
			now[0] += 299l;
			Assert.assertEquals(check(password, USER_PASSWORD, true), 0l);
			// used, so the time starts again
			now[0] += 299l;
			Assert.assertEquals(check(password, USER_PASSWORD, true), 0l);
			now[0] += 301l;
			Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
			Assert.assertEquals(check(password, USER_PASSWORD, true), 0l);
		} finally {
			DerivedKeyCache.setClock(null);
		}
	}

	@Test
	public void testSize() throws Exception {
		DerivedKeyCache.configure(60000l, 2);
		Password second = CryptoUtil_keyDerivationTest.currentPassword(CryptoUtil_keyDerivationTest.user(department), USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		Password third = CryptoUtil_keyDerivationTest.currentPassword(CryptoUtil_keyDerivationTest.user(department), USER_PASSWORD, DEPARTMENT_PASSWORD, null);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		Assert.assertEquals(check(second, USER_PASSWORD, true), 1l);
		// used again, so the second one is the least recently used
		Assert.assertEquals(check(password, USER_PASSWORD, true), 0l);
		Assert.assertEquals(check(third, USER_PASSWORD, true), 1l);
		Assert.assertEquals(DerivedKeyCache.size(), 2);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 0l);
		Assert.assertEquals(check(third, USER_PASSWORD, true), 0l);
		Assert.assertEquals(check(second, USER_PASSWORD, true), 1l);
	}

	@Test
	public void testOff() throws Exception {
		DerivedKeyCache.configure(0l, 100);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		Assert.assertEquals(DerivedKeyCache.size(), 0);
		DerivedKeyCache.configure(60000l, 0);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		Assert.assertEquals(DerivedKeyCache.size(), 0);
		// within a call the keys of the check are used all the same
		CoreUtil.clearUserContext();
		long derivations = CryptoUtil.getMasterKeyDerivationCount();
		PasswordKeys passwordKeys = CryptoUtil.verifyPassword(password, USER_PASSWORD);
		CoreUtil.getUserContext().setPasswordKeys(passwordKeys);
		Assert.assertEquals(CryptoUtil.decryptDepartmentPassword(password, USER_PASSWORD), DEPARTMENT_PASSWORD);
		Assert.assertTrue(CryptoUtil.checkDepartmentPassword(department, passwordKeys.getDepartmentPasswordKey(password, USER_PASSWORD, department)));
		Assert.assertEquals(CryptoUtil.getMasterKeyDerivationCount(), derivations + 1l);
	}

	@Test
	public void testRemovedOnChanges() throws Exception {
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		// a password change of the user, or its move to another department
		DerivedKeyCache.removeUser(user.getId());
		Assert.assertEquals(DerivedKeyCache.size(), 0);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		// a department password change
		DerivedKeyCache.removeDepartment(department.getId() + 1l);
		Assert.assertEquals(DerivedKeyCache.size(), 1);
		DerivedKeyCache.removeDepartment(department.getId());
		Assert.assertEquals(DerivedKeyCache.size(), 0);
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
	}

	@Test
	public void testRowWrittenElsewhereIsNotServed() throws Exception {
		// e.g. a department password change by dbtool while Tomcat runs: the row has new salts
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		DepartmentPasswordKey oldKey = CryptoUtil.getDepartmentPasswordKey(department, DEPARTMENT_PASSWORD);
		DepartmentPasswordKey newKey = CryptoUtil.encryptDepartmentKey(department, CryptoUtil.decryptDepartmentKey(department, oldKey), "a new department password");
		Assert.assertTrue(CryptoUtil.reEncryptPasswords(password, oldKey, newKey));
		Assert.assertEquals(check(password, USER_PASSWORD, true), 1l);
		CoreUtil.clearUserContext();
		Assert.assertEquals(CryptoUtil.decryptDepartmentPassword(password, USER_PASSWORD), "a new department password");
	}
}
