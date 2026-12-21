// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Decimals are stored as double: sums and products of them have to give the number a person would write.
 */
public class CommonUtil_decimalsTest {

	@Test
	public void testAddDecimals() {
		Assert.assertEquals(CommonUtil.addDecimals(0.1d, 0.2d), 0.3d);
		Assert.assertEquals(CommonUtil.addDecimals(), 0.0d);
		Assert.assertEquals(CommonUtil.addDecimals(19.99d, 5.01d, 0.0d, 12.35d), 37.35d);
		double total = 0.0d;
		for (int i = 0; i < 1000; i++) {
			total = CommonUtil.addDecimals(total, 0.1d);
		}
		Assert.assertEquals(total, 100.0d);
	}

	@Test
	public void testAddDecimals_notFinite() {
		Assert.assertEquals(CommonUtil.addDecimals(1.0d, Double.POSITIVE_INFINITY), Double.POSITIVE_INFINITY);
		Assert.assertTrue(Double.isNaN(CommonUtil.addDecimals(1.0d, Double.NaN)));
	}

	@Test
	public void testMultiplyDecimals() {
		Assert.assertEquals(CommonUtil.multiplyDecimals(1.1d, 1.1d), 1.21d);
		Assert.assertEquals(CommonUtil.multiplyDecimals(24.6d, 0.42d), 10.332d);
		Assert.assertEquals(CommonUtil.multiplyDecimals(Double.MAX_VALUE, 10.0d), Double.POSITIVE_INFINITY);
	}

	@Test
	public void testParseFormatDouble() {
		Assert.assertEquals(CommonUtil.formatDouble(CommonUtil.parseDouble("123456,789", ","), ","), "123456,789");
		Assert.assertEquals(CommonUtil.formatDouble(CommonUtil.parseDouble("1.1", "."), "."), "1.1");
	}

	@Test
	public void testFormatDouble_precision() {
		Assert.assertEquals(CommonUtil.formatDouble(1.5d, 2, ","), "1,50");
		Assert.assertEquals(CommonUtil.formatDouble(3.0d, 0, "."), "3");
		Assert.assertEquals(CommonUtil.formatDouble(-0.5d, 3, "."), "-0.500");
		Assert.assertEquals(CommonUtil.formatDouble(100.0d, 0, "."), "100");
		// never rounded
		Assert.assertEquals(CommonUtil.formatDouble(1.255d, 2, "."), "1.255");
		Assert.assertEquals(CommonUtil.formatDouble(1.5d, null, "."), "1.5");
		Assert.assertNull(CommonUtil.formatDouble(null, 2, "."));
	}
}
