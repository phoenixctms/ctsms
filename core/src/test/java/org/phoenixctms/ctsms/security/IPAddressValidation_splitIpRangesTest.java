// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.util.ArrayList;
import java.util.HashMap;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Trusted host names resolve to IP addresses and ranges; a name used several times is resolved each time, a name that
 * refers to itself (a loop) stays a name, which is no valid address.
 */
public class IPAddressValidation_splitIpRangesTest {

	private static String join(ArrayList<String[]> ranges) {
		StringBuilder result = new StringBuilder();
		for (String[] range : ranges) {
			if (result.length() > 0) {
				result.append(",");
			}
			result.append(String.join("-", range));
		}
		return result.toString();
	}

	@Test
	public void testNamesAndRanges() {
		HashMap<String, String> trustedHosts = new HashMap<String, String>();
		trustedHosts.put("office", "192.0.2.10, 192.0.2.20-192.0.2.30");
		Assert.assertEquals(join(IPAddressValidation.splitIpRanges("office,198.51.100.1", trustedHosts)), "192.0.2.10,192.0.2.20-192.0.2.30,198.51.100.1");
	}

	@Test
	public void testNameUsedTwiceIsNoLoop() {
		HashMap<String, String> trustedHosts = new HashMap<String, String>();
		trustedHosts.put("office_alias", "192.0.2.10");
		trustedHosts.put("first", "office_alias");
		trustedHosts.put("second", "office_alias");
		trustedHosts.put("combined", "first,second");
		Assert.assertEquals(join(IPAddressValidation.splitIpRanges("combined", trustedHosts)), "192.0.2.10,192.0.2.10");
	}

	@Test
	public void testLoopStaysAName() {
		HashMap<String, String> trustedHosts = new HashMap<String, String>();
		trustedHosts.put("a", "b");
		trustedHosts.put("b", "a");
		Assert.assertEquals(join(IPAddressValidation.splitIpRanges("a", trustedHosts)), "a");
	}
}
