package org.phoenixctms.ctsms.security;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.Settings;

public class IPAddressValidation {

	private final static class TrustedHostsCache {

		private final ResourceBundle bundle;
		private final Map<String, String> trustedHosts;

		private TrustedHostsCache(ResourceBundle bundle, Map<String, String> trustedHosts) {
			this.bundle = bundle;
			this.trustedHosts = trustedHosts;
		}
	}

	private static volatile TrustedHostsCache trustedHostsCache = null;
	private final static java.util.regex.Pattern RANGES_SPLIT_PATTERN_REGEXP = Pattern.compile("\\s*,\\s*");
	private final static java.util.regex.Pattern RANGE_SPLIT_PATTERN_REGEXP = Pattern.compile("\\s*-\\s*");

	private static long ipToLong(InetAddress ip) {
		byte[] octets = ip.getAddress();
		long result = 0;
		for (byte octet : octets) {
			result <<= 8;
			result |= octet & 0xff;
		}
		return result;
	}

	private static boolean isValidIpRange(String ipToCheck) {
		if (CommonUtil.isEmptyString(ipToCheck)) {
			return false;
		}
		try {
			long ipToTest = ipToLong(InetAddress.getByName(ipToCheck));
			return (ipToTest > 0);
		} catch (UnknownHostException e) {
			return false;
		}
	}

	private static boolean isValidIpRange(String ipStart, String ipEnd) {
		if (CommonUtil.isEmptyString(ipStart) || CommonUtil.isEmptyString(ipEnd)) {
			return false;
		}
		try {
			long ipLo = ipToLong(InetAddress.getByName(ipStart));
			long ipHi = ipToLong(InetAddress.getByName(ipEnd));
			return (ipHi >= ipLo);
		} catch (UnknownHostException e) {
			return false;
		}
	}

	public static boolean isValidIpRange(String[] ipRange) {
		if (ipRange.length == 1) {
			return isValidIpRange(ipRange[0]);
		} else if (ipRange.length == 2) {
			return isValidIpRange(ipRange[0], ipRange[1]);
		}
		return false;
	}

	private static boolean isWithinIpRange(String ip,
			String ipToCheck) {
		try {
			long ipRef = ipToLong(InetAddress.getByName(ip));
			long ipToTest = ipToLong(InetAddress.getByName(ipToCheck));
			return (ipToTest == ipRef);
		} catch (UnknownHostException e) {
			return false;
		}
	}

	private static boolean isWithinIpRange(String ipStart, String ipEnd,
			String ipToCheck) {
		try {
			long ipLo = ipToLong(InetAddress.getByName(ipStart));
			long ipHi = ipToLong(InetAddress.getByName(ipEnd));
			long ipToTest = ipToLong(InetAddress.getByName(ipToCheck));
			return (ipToTest >= ipLo && ipToTest <= ipHi);
		} catch (UnknownHostException e) {
			return false;
		}
	}

	public static boolean isWithinIpRange(String[] ipRange,
			String ipToCheck) {
		if (ipRange.length == 1) {
			return isWithinIpRange(ipRange[0], ipToCheck);
		} else if (ipRange.length == 2) {
			return isWithinIpRange(ipRange[0], ipRange[1], ipToCheck);
		}
		return false;
	}

	/**
	 * The trusted host names (ctsms-trustedhosts.properties with the texts saved on the trusted hosts tab of the site module
	 * on top): read each time from the cached bundle, which is dropped when the saved texts change.
	 */
	public static Map<String, String> getTrustedHosts() {
		// the bundle comes from the ResourceBundle cache; its map is built again only when it is another bundle instance (after
		// the texts changed and the cache was dropped), not on every check:
		ResourceBundle bundle = Settings.getTrustedHostsBundle();
		TrustedHostsCache cache = trustedHostsCache;
		if (cache == null || cache.bundle != bundle) {
			cache = new TrustedHostsCache(bundle, Collections.unmodifiableMap(CommonUtil.getBundleSymbolMap(bundle, false)));
			trustedHostsCache = cache;
		}
		return cache.trustedHosts;
	}

	public static ArrayList<String[]> splitIpRanges(String ranges) {
		return splitIpRanges(ranges, getTrustedHosts());
	}

	/**
	 * The IP ranges of a list of ranges and trusted host names, resolving the names with the given trusted hosts.
	 */
	public static ArrayList<String[]> splitIpRanges(String ranges, Map<String, String> trustedHosts) {
		return splitIpRanges(ranges, trustedHosts, new HashSet<String>());
	}

	/**
	 * @param path the names being resolved (a name on it again is a loop: kept as the name, an invalid range); a name used
	 *            twice elsewhere is resolved twice
	 */
	private static ArrayList<String[]> splitIpRanges(String ranges, Map<String, String> trustedHosts, HashSet<String> path) {
		ArrayList<String[]> result = new ArrayList<String[]>();
		if (!CommonUtil.isEmptyString(ranges)) {
			String[] ipRanges = RANGES_SPLIT_PATTERN_REGEXP.split(ranges);
			String[] ips;
			if (ipRanges != null && ipRanges.length > 0) {
				for (int i = 0; i < ipRanges.length; i++) {
					ips = RANGE_SPLIT_PATTERN_REGEXP.split(ipRanges[i]);
					if (ips != null) {
						if (ips.length == 1) {
							if (trustedHosts.containsKey(ips[0])) {
								if (!path.contains(ips[0])) {
									path.add(ips[0]);
									result.addAll(splitIpRanges(trustedHosts.get(ips[0]), trustedHosts, path));
									path.remove(ips[0]);
								} else {
									result.add(ips);
								}
							} else {
								result.add(ips);
							}
						} else {
							result.add(ips);
						}
					}
				}
			}
		}
		return result;
	}
}
