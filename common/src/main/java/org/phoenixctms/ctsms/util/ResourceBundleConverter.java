package org.phoenixctms.ctsms.util;

import java.util.Enumeration;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Properties;
import java.util.ResourceBundle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ResourceBundleConverter {

	private final static Logger logger = LoggerFactory.getLogger(ResourceBundleConverter.class);

	public static void copyToSystem(String basename) {
		populateProperties(System.getProperties(), basename, Locale.ROOT);
	}

	public static Properties populateProperties(Properties properties, String basename, Locale locale) {
		ResourceBundle bundle = CommonUtil.getBundle(basename, locale);
		if (bundle != null && properties != null) {
			Enumeration<String> keys = bundle.getKeys();
			while (keys.hasMoreElements()) {
				String key = keys.nextElement();
				String value;
				try {
					value = bundle.getString(key);
				} catch (MissingResourceException | ClassCastException e) {
					continue;
				}
				// "secret:<name>" values (database_password, mail sender and ldap passwords) come from the secret store;
				// a secret that cannot be read leaves its key out (reported), so a key that is not used does not stop the context:
				try {
					properties.setProperty(key, SecretStore.resolve(value));
				} catch (IllegalStateException e) {
					logger.warn("{}: {} left out: {}", basename, key, e.getMessage());
				}
			}
		}
		return properties;
	}

	private String basename;

	public String getBasename() {
		return basename;
	}

	public Properties getProperties() {
		return populateProperties(new Properties(), basename, Locale.ROOT);
	}

	public void setBasename(String basename) {
		this.basename = basename;
	}
}