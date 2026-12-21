// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import org.phoenixctms.ctsms.test.Random;
import org.testng.Assert;
import org.testng.annotations.Test;

public class Random_decimalsTest {

	@Test
	public void valuesAreWithinTheLimits() {
		Random random = new Random();
		double[][] limits = { { 0.4d, 0.5d }, { 100000001d, 100000002d }, { -1.5d, -1.1d }, { 1.1d, 1.1d } };
		for (int i = 0; i < limits.length; i++) {
			for (int j = 0; j < 1000; j++) {
				double value = random.getRandomDouble(limits[i][0], limits[i][1]);
				Assert.assertTrue(value >= limits[i][0] && value <= limits[i][1], value + " not in " + limits[i][0] + " - " + limits[i][1]);
			}
		}
	}
}
