package org.phoenixctms.ctsms.util;

import java.io.IOException;
import java.io.StringReader;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.phoenixctms.ctsms.enumeration.TextBundle;

/**
 * The settings and labels bundles as a department sees them: its own texts (BundleText with a department, see
 * {@link DepartmentSettings}) in front of the .properties files and the texts for all departments.
 *
 * ResourceBundle caches by base name and locale only, so the texts of a department cannot be a layer of the bundles
 * themselves. A bundle of a department is built here instead and kept until a text of a department or the bundles change.
 * Per language, the text of the department comes before the files: the German text of the files is used before the
 * default text of the department, as it is with the files alone.
 */
public final class DepartmentBundles {

	/**
	 * One language level of a department bundle: the texts of a layer, then those of the parent.
	 */
	private final static class Level extends ResourceBundle {

		private final ResourceBundle layer;

		private Level(ResourceBundle layer, ResourceBundle parent) {
			this.layer = layer;
			if (parent != null) {
				setParent(parent);
			}
		}

		@Override
		protected Object handleGetObject(String key) {
			// the layer has no parent of its own, so this asks the layer alone:
			return layer.containsKey(key) ? layer.getObject(key) : null;
		}

		@Override
		protected Set<String> handleKeySet() {
			return layer.keySet();
		}

		@Override
		public Enumeration<String> getKeys() {
			HashSet<String> keys = new HashSet<String>(layer.keySet());
			if (parent != null) {
				keys.addAll(parent.keySet());
			}
			return Collections.enumeration(keys);
		}
	}

	private final static String KEY_SEPARATOR = "\u0000";
	// replaced rather than cleared, so a bundle still being built when it is cleared ends up in the dropped map:
	private static volatile ConcurrentHashMap<String, ResourceBundle> cache = new ConcurrentHashMap<String, ResourceBundle>();

	/**
	 * Drops the bundles built so far: after a text of a department was saved, and whenever the ResourceBundle cache is cleared.
	 */
	public static void clear() {
		cache = new ConcurrentHashMap<String, ResourceBundle>();
	}

	/**
	 * The bundle for a department; without a department, or if it has no texts for this bundle, the bundle of the files.
	 */
	public static ResourceBundle getBundle(String baseName, Locale locale, Long departmentId) {
		InputFieldL10nOverlay overlay = InputFieldL10nOverlay.getInstance();
		if (departmentId == null || overlay == null || baseName == null) {
			return CommonUtil.getBundle(baseName, locale);
		}
		final Locale bundleLocale = locale != null ? locale : Locale.ROOT;
		return cache.computeIfAbsent(baseName + KEY_SEPARATOR + bundleLocale.toString() + KEY_SEPARATOR + departmentId.toString(),
				k -> createBundle(overlay, baseName, bundleLocale, departmentId));
	}

	private static ResourceBundle createBundle(InputFieldL10nOverlay overlay, String baseName, Locale locale, Long departmentId) {
		ResourceBundle filesBundle = CommonUtil.getBundle(baseName, locale);
		TextBundle textBundle = L10nUtil.getInputFieldL10nBundle(baseName);
		if (textBundle == null) {
			return filesBundle;
		}
		// most specific language first, the root at the end (as the bundles of the files are chained):
		List<Locale> candidates = CommonUtil.BUNDLE_CONTROL.getCandidateLocales(baseName, locale);
		boolean hasText = false;
		for (Locale candidate : candidates) {
			if (getDepartmentText(overlay, textBundle, candidate, departmentId) != null) {
				hasText = true;
				break;
			}
		}
		if (!hasText) {
			return filesBundle;
		}
		try {
			ResourceBundle result = null;
			for (int i = candidates.size() - 1; i >= 0; i--) {
				Locale candidate = candidates.get(i);
				// the files (and the texts for all departments) of this language alone, without its parents:
				ResourceBundle files = CommonUtil.BUNDLE_CONTROL.newBundle(baseName, candidate, "java.properties", CommonUtil.class.getClassLoader(), false);
				if (files != null) {
					result = new Level(files, result);
				}
				String text = getDepartmentText(overlay, textBundle, candidate, departmentId);
				if (text != null) {
					result = new Level(new PropertyResourceBundle(new StringReader(text)), result);
				}
			}
			return result != null ? result : filesBundle;
		} catch (IllegalAccessException | InstantiationException | IOException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * The texts are saved per language: a country or variant level (e.g. de_AT) has none, so the texts of its files still
	 * come before the text of the department for the language (as with the texts for all departments).
	 */
	private static String getDepartmentText(InputFieldL10nOverlay overlay, TextBundle textBundle, Locale candidate, Long departmentId) {
		if (candidate.getCountry().isEmpty() && candidate.getVariant().isEmpty()) {
			return overlay.getDepartmentText(textBundle, candidate.getLanguage(), departmentId);
		}
		return null;
	}

	private DepartmentBundles() {
	}
}
