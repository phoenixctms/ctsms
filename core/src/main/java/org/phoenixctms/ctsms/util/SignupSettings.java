package org.phoenixctms.ctsms.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;

import org.phoenixctms.ctsms.exception.ServiceException;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;

/**
 * The settings of the Signup web app of bulk-processor (its settings.yml), edited on the signup settings tab of the site
 * module and fetched by Signup, which lays them over its own settings.yml: only the sites (ctsms_sites) can be set here,
 * a key of a site replaces that key of the same site of the file (a site not in the file is taken as it is). The other
 * settings (addresses, time zone, presets, refresh interval) stay in the settings.yml of the Signup host. ctsms only
 * checks the form (the values are Signup's).
 */
public final class SignupSettings {

	public final static String SITES_KEY = "ctsms_sites";

	private static Map<String, Object> parse(String text) throws ServiceException {
		if (CommonUtil.isEmptyString(text)) {
			return new java.util.LinkedHashMap<String, Object>();
		}
		Object data;
		try {
			LoaderOptions options = new LoaderOptions();
			options.setAllowDuplicateKeys(false);
			data = new Yaml(new SafeConstructor(options)).load(text);
		} catch (YAMLException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_INVALID, e.getMessage());
		}
		if (data == null) {
			return new java.util.LinkedHashMap<String, Object>();
		}
		if (!(data instanceof Map)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_INVALID, "not a mapping of settings");
		}
		Map<String, Object> result = (Map<String, Object>) data;
		Object sites = result.get(SITES_KEY);
		if (sites != null) {
			if (!(sites instanceof Map)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_INVALID, SITES_KEY + " is not a mapping of sites");
			}
			Iterator<Map.Entry<Object, Object>> it = ((Map<Object, Object>) sites).entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<Object, Object> site = it.next();
				if (!(site.getValue() instanceof Map)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_INVALID, SITES_KEY + ": " + site.getKey() + " is not a mapping");
				}
			}
		}
		return result;
	}

	/**
	 * Refuses a text that is no YAML mapping of settings, that has another key than ctsms_sites, or whose ctsms_sites is
	 * no mapping of site mappings.
	 */
	public static void check(String text) throws ServiceException {
		ArrayList<String> keys = new ArrayList<String>();
		Iterator<?> it = ((Map<?, ?>) parse(text)).keySet().iterator();
		while (it.hasNext()) {
			Object key = it.next();
			if (!SITES_KEY.equals(key)) {
				keys.add(String.valueOf(key));
			}
		}
		if (keys.size() > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_ONLY_SITES, String.join(", ", keys));
		}
	}

	/**
	 * The changed settings, for the journal: the sites (ctsms_sites) and other top-level keys (of settings saved before only
	 * ctsms_sites was allowed) that were added, changed or removed, without their values (they may hold passwords).
	 */
	public static String getChangesComment(String oldText, String newText) throws ServiceException {
		Map<String, Object> oldData;
		try {
			oldData = parse(oldText);
		} catch (ServiceException e) {
			oldData = new java.util.LinkedHashMap<String, Object>();
		}
		Map<String, Object> newData = parse(newText);
		ArrayList<String> keys = getChangedKeys(oldData, newData, SITES_KEY);
		ArrayList<String> sites = getChangedKeys(toMap(oldData.get(SITES_KEY)), toMap(newData.get(SITES_KEY)), null);
		StringBuilder comment = new StringBuilder();
		if (keys.size() > 0) {
			comment.append(String.join(", ", keys));
		}
		if (sites.size() > 0) {
			if (comment.length() > 0) {
				comment.append("\n");
			}
			comment.append(SITES_KEY).append(": ").append(String.join(", ", sites));
		}
		return comment.toString();
	}

	private static ArrayList<String> getChangedKeys(Map<?, ?> oldData, Map<?, ?> newData, String skipKey) {
		LinkedHashSet<Object> keys = new LinkedHashSet<Object>(oldData.keySet());
		keys.addAll(newData.keySet());
		ArrayList<String> result = new ArrayList<String>();
		Iterator<Object> it = keys.iterator();
		while (it.hasNext()) {
			Object key = it.next();
			if (skipKey != null && skipKey.equals(key)) {
				continue;
			}
			if (!Objects.equals(oldData.get(key), newData.get(key)) || oldData.containsKey(key) != newData.containsKey(key)) {
				result.add(String.valueOf(key));
			}
		}
		return result;
	}

	private static Map<?, ?> toMap(Object value) {
		return value instanceof Map ? (Map<?, ?>) value : new java.util.LinkedHashMap<Object, Object>();
	}

	private SignupSettings() {
	}
}
