package org.phoenixctms.ctsms.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;

import org.phoenixctms.ctsms.exception.ServiceException;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;

/**
 * The settings of the Signup web app of bulk-processor, edited on the signup settings tab of the site module and fetched
 * by Signup, which lays them over the sites (ctsms_sites) of its settings.yml: the text is a mapping of sites by their key
 * in ctsms_sites, a key of a site replaces that key of the same site of the file (a site not in the file is taken as it
 * is). The other settings stay in the settings.yml of the Signup host. ctsms only checks the form (the values are
 * Signup's).
 */
public final class SignupSettings {

	// the key of the sites in settings.yml; no site key here (the sites were saved below it before)
	private final static String SITES_KEY = "ctsms_sites";

	private static Map<Object, Object> parse(String text) throws ServiceException {
		if (CommonUtil.isEmptyString(text)) {
			return new LinkedHashMap<Object, Object>();
		}
		Object data;
		try {
			LoaderOptions options = new LoaderOptions();
			options.setAllowDuplicateKeys(false);
			data = new Yaml(new SafeConstructor(options)).load(text);
		} catch (YAMLException e) {
			// the message quotes the line, which may hold a password: masked in the error log
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_INVALID, new ProtectedMessageArgument(e.getMessage()));
		}
		if (data == null) {
			return new LinkedHashMap<Object, Object>();
		}
		if (!(data instanceof Map)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_INVALID, "not a mapping of sites");
		}
		return (Map<Object, Object>) data;
	}

	/**
	 * Refuses a text that is no YAML mapping of site mappings, or that has the sites below ctsms_sites (as in
	 * settings.yml).
	 */
	public static void check(String text) throws ServiceException {
		Iterator<Map.Entry<Object, Object>> it = parse(text).entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<Object, Object> site = it.next();
			if (SITES_KEY.equals(site.getKey())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_INVALID,
						"the sites are given at the top level, without " + SITES_KEY);
			}
			if (!(site.getValue() instanceof Map)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_INVALID, "site " + site.getKey() + " is not a mapping");
			}
		}
	}

	/**
	 * The changed settings, for the journal: the sites that were added, changed or removed, without their values (they
	 * may hold passwords).
	 */
	public static String getChangesComment(String oldText, String newText) throws ServiceException {
		Map<Object, Object> oldData;
		try {
			oldData = parse(oldText);
		} catch (ServiceException e) {
			oldData = new LinkedHashMap<Object, Object>();
		}
		if (oldData.get(SITES_KEY) instanceof Map) {
			// saved in the old form (the sites below ctsms_sites): its sites are compared
			oldData = (Map<Object, Object>) oldData.get(SITES_KEY);
		}
		Map<Object, Object> newData = parse(newText);
		LinkedHashSet<Object> keys = new LinkedHashSet<Object>(oldData.keySet());
		keys.addAll(newData.keySet());
		ArrayList<String> sites = new ArrayList<String>();
		Iterator<Object> it = keys.iterator();
		while (it.hasNext()) {
			Object key = it.next();
			if (!Objects.equals(oldData.get(key), newData.get(key)) || oldData.containsKey(key) != newData.containsKey(key)) {
				sites.add(String.valueOf(key));
			}
		}
		return String.join(", ", sites);
	}

	private SignupSettings() {
	}
}
