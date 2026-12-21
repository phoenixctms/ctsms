package org.phoenixctms.ctsms.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.ResourceBundle.Control;
import java.util.TreeMap;

public class BundleControl extends Control {

	private static final String BUNDLE_EXTENSION = "properties";
	private static final String ENCODING = "UTF-8"; // "ISO-8859-1"

	public static PropertyResourceBundle newBundle(java.io.File propertiesFile) throws IOException {
		InputStream stream = new FileInputStream(propertiesFile);
		try {
			return new PropertyResourceBundle(new InputStreamReader(stream, ENCODING));
		} finally {
			stream.close();
		}
	}

	/**
	 * The bundles are per language: a locale with a script (e.g. sr-Latn, see CommonUtil.localeFromString) uses the
	 * bundles of the same locale without the script.
	 */
	private static Locale withoutScript(Locale locale) {
		return locale == null || locale.getScript().isEmpty() ? locale : new Locale(locale.getLanguage(), locale.getCountry(), locale.getVariant());
	}

	@Override
	public java.util.List<Locale> getCandidateLocales(String baseName, Locale locale) {
		return super.getCandidateLocales(baseName, withoutScript(locale));
	}

	@Override
	public String toBundleName(String baseName, Locale locale) {
		return super.toBundleName(baseName, withoutScript(locale));
	}

	@Override
	public Locale getFallbackLocale(String baseName, Locale locale) {
		if (baseName == null) {
			throw new NullPointerException();
		}
		Locale defaultLocale = new Locale("");
		return locale.equals(defaultLocale) ? null : defaultLocale;
	}

	/**
	 * The texts of the .properties files of exactly this locale (no fallback, no overlay provider): the classpath copy,
	 * overridden by the CTSMS_PROPERTIES overloads, sorted by key.
	 */
	public static TreeMap<String, String> getPropertiesTexts(String baseName, Locale locale, ClassLoader loader) throws IOException {
		TreeMap<String, String> result = new TreeMap<String, String>();
		BundleControl control = new BundleControl();
		Iterator<PropertyResourceBundle> it = control.getPropertiesLayers(control.toResourceName(control.toBundleName(baseName, locale), BUNDLE_EXTENSION), loader, true)
				.iterator();
		while (it.hasNext()) {
			PropertyResourceBundle layer = it.next();
			Enumeration<String> keys = layer.getKeys();
			while (keys.hasMoreElements()) {
				String key = keys.nextElement();
				result.put(key, layer.getString(key));
			}
		}
		return result;
	}

	@Override
	public ResourceBundle newBundle(String baseName, Locale locale, String format, ClassLoader loader, boolean reload)
			throws IllegalAccessException, InstantiationException, IOException {
		// the layers of this locale, lowest first: classpath copy, CTSMS_PROPERTIES overloads, overlay provider
		ArrayList<PropertyResourceBundle> layers = getPropertiesLayers(toResourceName(toBundleName(baseName, locale), BUNDLE_EXTENSION), loader, reload);
		BundleOverlayProvider provider = overlayProvider;
		if (provider != null) {
			String overlay = provider.getOverlay(baseName, withoutScript(locale)); // newBundle is also called directly (own keys check)
			if (overlay != null) {
				layers.add(new PropertyResourceBundle(new StringReader(overlay)));
			}
		}
		if (layers.isEmpty()) {
			return null;
		} else if (layers.size() == 1) {
			return layers.get(0);
		}
		// merged into one bundle without a parent, so the locale fallback (e.g. "de" -> root) is
		// attached to it by ResourceBundle and keys missing in all layers still fall back:
		return new LayeredResourceBundle(layers);
	}

	/**
	 * The .properties layers of a bundle resource, lowest first: classpath copy, CTSMS_PROPERTIES overloads.
	 */
	private ArrayList<PropertyResourceBundle> getPropertiesLayers(String resourceName, ClassLoader loader, boolean reload) throws IOException {
		InputStream stream = null;
		// The below code is copied from default Control#newBundle() implementation.
		// Only the PropertyResourceBundle line is changed to read the file as UTF-8.
		if (reload) {
			URL url = loader.getResource(resourceName);
			if (url != null) {
				URLConnection connection = url.openConnection();
				if (connection != null) {
					connection.setUseCaches(false);
					stream = connection.getInputStream();
				}
			}
		} else {
			stream = loader.getResourceAsStream(resourceName);
		}
		ArrayList<PropertyResourceBundle> layers = new ArrayList<PropertyResourceBundle>();
		if (stream != null) {
			try {
				layers.add(new PropertyResourceBundle(new InputStreamReader(stream, ENCODING)));
			} finally {
				stream.close();
			}
		}
		Iterator<String> it = FileOverloads.PROPERTIES_SEARCH_PATHS.iterator();
		while (it.hasNext()) {
			try {
				stream = new FileInputStream(new java.io.File(it.next(), resourceName));
				try {
					layers.add(new PropertyResourceBundle(new InputStreamReader(stream, ENCODING)));
				} catch (IOException e) {
				} finally {
					stream.close();
				}
			} catch (FileNotFoundException | SecurityException e) {
			}
		}
		return layers;
	}

	private static volatile BundleOverlayProvider overlayProvider = null;

	public static BundleOverlayProvider getOverlayProvider() {
		return overlayProvider;
	}

	/**
	 * Sets the provider of the top layer for all bundles loaded with this control. Bundles already cached
	 * are not affected until the ResourceBundle cache is cleared.
	 */
	public static void setOverlayProvider(BundleOverlayProvider provider) {
		overlayProvider = provider;
	}
}