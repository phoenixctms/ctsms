// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * A proband alias format depends on a site's name key if it selects on it or writes arg 0 ({0}) out.
 */
public class SelectMessageFormat_usesArgumentTest {

	@Test
	public void testPlainArgumentIsUsed() {
		Assert.assertTrue(SelectMessageFormat.usesArgument("{0}-{2,number,000}", "mydept"));
		Assert.assertTrue(SelectMessageFormat.usesArgument("{ 0 }", "mydept"));
	}

	@Test
	public void testCountersOnlyDoNotUseIt() {
		Assert.assertFalse(SelectMessageFormat.usesArgument("P{2,number,0000}", "mydept"));
		Assert.assertFalse(SelectMessageFormat.usesArgument("P{10}", "mydept"));
	}

	@Test
	public void testSelectCase() {
		String format = "{0,select,mydept{MD} other{X}}-{2}";
		Assert.assertTrue(SelectMessageFormat.usesArgument(format, "mydept"));
		Assert.assertFalse(SelectMessageFormat.usesArgument(format, "otherdept"));
		Assert.assertFalse(SelectMessageFormat.usesArgument(format, "mydep"));
	}

	@Test
	public void testOtherCasePassingTheArgumentThrough() {
		// a key without a case of its own selects other, which here contains the key itself:
		String format = "{0,select,siteA{A} other{{0}}}-{1}";
		Assert.assertTrue(SelectMessageFormat.usesArgument(format, "siteB"));
		Assert.assertTrue(SelectMessageFormat.usesArgument(format, "siteA"));
		// a constant other does not depend on the key:
		Assert.assertFalse(SelectMessageFormat.usesArgument("{0,select,siteA{A} other{X}}-{1}", "siteB"));
	}

	@Test
	public void testPlainArgumentNextToSelect() {
		Assert.assertTrue(SelectMessageFormat.usesArgument("{0,select,a{A} other{O}}{0}", "zz"));
	}

	@Test
	public void testNoFormat() {
		Assert.assertFalse(SelectMessageFormat.usesArgument(null, "mydept"));
		Assert.assertFalse(SelectMessageFormat.usesArgument("", "mydept"));
	}
}
