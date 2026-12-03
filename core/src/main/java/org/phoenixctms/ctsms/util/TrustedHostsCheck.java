package org.phoenixctms.ctsms.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Pattern;

import org.phoenixctms.ctsms.domain.Permission;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.IPAddressValidation;

/**
 * The checks of a trusted hosts text (the database overlay of ctsms-trustedhosts.properties) before it is saved, so a save
 * cannot lock out the system or the user who saves it:
 * <ul>
 * <li>every name the text defines resolves to valid IP addresses or ranges (an unknown name or a loop would match no host);</li>
 * <li>the names used by the permission definitions (IP ranges) and the trusted_ip_ranges setting still resolve to valid ranges;</li>
 * <li>the saving host stays trusted (trusted_ip_ranges) and within the IP ranges of the permissions of the save itself.</li>
 * </ul>
 * The texts of the .properties files stay below the saved text, key by key (as with the localization texts), so names
 * cannot be removed, only redefined.
 */
public final class TrustedHostsCheck {

	private final static Pattern ITEMS_SPLIT_REGEXP = Pattern.compile("\\s*,\\s*");

	/**
	 * The trusted host names with the saved text applied: the .properties texts, overridden key by key by the saved ones.
	 */
	public static Map<String, String> getTrustedHosts(Map<String, String> propertiesTexts, Map<String, String> savedTexts) {
		HashMap<String, String> result = new HashMap<String, String>(propertiesTexts);
		result.putAll(savedTexts);
		return result;
	}

	/**
	 * The names of trusted hosts used by the IP ranges of the permissions and the trusted_ip_ranges setting.
	 */
	private static Set<String> getReferencedNames(Collection<Permission> permissions, String trustedIpRanges, Map<String, String> trustedHosts) {
		LinkedHashSet<String> result = new LinkedHashSet<String>();
		ArrayList<String> ipRanges = new ArrayList<String>();
		if (permissions != null) {
			Iterator<Permission> it = permissions.iterator();
			while (it.hasNext()) {
				ipRanges.add(it.next().getIpRanges());
			}
		}
		ipRanges.add(trustedIpRanges);
		Iterator<String> it = ipRanges.iterator();
		while (it.hasNext()) {
			String ranges = it.next();
			if (!CommonUtil.isEmptyString(ranges)) {
				for (String item : ITEMS_SPLIT_REGEXP.split(ranges.trim())) {
					if (trustedHosts.containsKey(item)) {
						result.add(item);
					}
				}
			}
		}
		return result;
	}

	/**
	 * The first IP range a name resolves to that is no valid address or range (e.g. an unknown name, or a name of a loop),
	 * an empty string if it resolves to nothing, or null if all are valid.
	 */
	private static String getInvalidRange(String name, Map<String, String> trustedHosts) {
		ArrayList<String[]> ranges = IPAddressValidation.splitIpRanges(name, trustedHosts);
		if (ranges.size() == 0) {
			return "";
		}
		Iterator<String[]> it = ranges.iterator();
		while (it.hasNext()) {
			String[] range = it.next();
			if (!IPAddressValidation.isValidIpRange(range)) {
				return String.join("-", range);
			}
		}
		return null;
	}

	/**
	 * @param newText the text to save (with the changes of others merged in)
	 * @param propertiesTexts the texts of the .properties files
	 * @param oldTexts the latest saved texts (empty if there are none)
	 * @param permissions all permission definitions
	 * @param trustedIpRanges the trusted_ip_ranges setting
	 * @param saveServiceMethod the service method saving the text (its permissions' IP ranges must still admit the host)
	 * @param host the saving host (null if unknown, e.g. DBTool: not checked)
	 */
	public static void check(String newText, Map<String, String> propertiesTexts, Map<String, String> oldTexts, Collection<Permission> permissions,
			String trustedIpRanges, String saveServiceMethod, String host) throws Exception {
		LinkedHashMap<String, String> newTexts = InputFieldL10nTextUtil.parse(newText);
		Map<String, String> oldTrustedHosts = getTrustedHosts(propertiesTexts, oldTexts);
		Map<String, String> newTrustedHosts = getTrustedHosts(propertiesTexts, newTexts);
		// the names of the text:
		Iterator<Entry<String, String>> it = newTexts.entrySet().iterator();
		while (it.hasNext()) {
			Entry<String, String> entry = it.next();
			String invalid = getInvalidRange(entry.getKey(), newTrustedHosts);
			if (invalid != null) {
				throw initException(ServiceExceptionCodes.TRUSTED_HOSTS_INVALID_RANGE, entry.getKey(), invalid.length() > 0 ? invalid : "-");
			}
		}
		// the names in use:
		Iterator<String> namesIt = getReferencedNames(permissions, trustedIpRanges, oldTrustedHosts).iterator();
		while (namesIt.hasNext()) {
			String name = namesIt.next();
			String invalid = getInvalidRange(name, newTrustedHosts);
			if (invalid != null) {
				throw initException(ServiceExceptionCodes.TRUSTED_HOSTS_NAME_IN_USE_INVALID, name, invalid.length() > 0 ? invalid : "-");
			}
		}
		// the saving host:
		if (!CommonUtil.isEmptyString(host) && !CommonUtil.isEmptyString(trustedIpRanges) && CoreUtil.checkHostIp(host, trustedIpRanges, oldTrustedHosts)
				&& !CoreUtil.checkHostIp(host, trustedIpRanges, newTrustedHosts)) {
			throw initException(ServiceExceptionCodes.TRUSTED_HOSTS_HOST_EXCLUDED, host, trustedIpRanges);
		}
		if (!CommonUtil.isEmptyString(host) && permissions != null) {
			Iterator<Permission> permissionsIt = permissions.iterator();
			while (permissionsIt.hasNext()) {
				Permission permission = permissionsIt.next();
				if (saveServiceMethod.equals(permission.getServiceMethod()) && !CommonUtil.isEmptyString(permission.getIpRanges())
						&& CoreUtil.checkHostIp(host, permission.getIpRanges(), oldTrustedHosts)
						&& !CoreUtil.checkHostIp(host, permission.getIpRanges(), newTrustedHosts)) {
					throw initException(ServiceExceptionCodes.TRUSTED_HOSTS_HOST_EXCLUDED, host, permission.getIpRanges());
				}
			}
		}
	}

	private static ServiceException initException(String code, Object... args) {
		return L10nUtil.initServiceException(code, args);
	}

	private TrustedHostsCheck() {
	}
}
