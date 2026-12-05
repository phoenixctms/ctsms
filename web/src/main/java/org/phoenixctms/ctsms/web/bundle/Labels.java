package org.phoenixctms.ctsms.web.bundle;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Locale;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.web.util.Settings;

public class Labels extends FacesBundle {

	private static final String BUNDLE_NAME = Settings.WEB_ROOT_PACKAGE_NAME + ".labels";

	@Override
	protected String getBundleName() {
		return BUNDLE_NAME;
	}

	public static String getMessageLocalized(String l10nKey, Object... args) {
		return getMessageLocalized(BUNDLE_NAME, l10nKey, args);
	}

	public static String getStringLocalized(String l10nKey) {
		return getStringLocalized(BUNDLE_NAME, l10nKey);
	}

	/**
	 * The texts of a label in English (the root bundle) and in every supported language, without duplicates, e.g. to recognize a
	 * heading written in another language than the current one.
	 */
	public static LinkedHashSet<String> getStringAllLocales(String l10nKey) {
		LinkedHashSet<String> result = new LinkedHashSet<String>();
		ArrayList<Locale> locales = CoreUtil.getSupportedLocales();
		locales.add(0, Locale.ROOT);
		Iterator<Locale> it = locales.iterator();
		while (it.hasNext()) {
			String text = CommonUtil.getString(l10nKey, CommonUtil.getBundle(BUNDLE_NAME, it.next()), null);
			if (!CommonUtil.isEmptyString(text)) {
				result.add(text);
			}
		}
		return result;
	}
}
