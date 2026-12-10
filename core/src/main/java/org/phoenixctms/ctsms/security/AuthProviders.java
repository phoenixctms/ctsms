package org.phoenixctms.ctsms.security;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.AuthProviderVO;

/**
 * The LDAP servers and OpenID providers users can log in at: the lists ldap_providers and oidc_providers name them, the
 * settings of a provider start with ldap_&lt;provider&gt;_ or oidc_&lt;provider&gt;_.
 */
public final class AuthProviders {

	public static boolean isRequired(AuthenticationType method) {
		return AuthenticationType.LDAP.equals(method) || AuthenticationType.OIDC.equals(method);
	}

	public static List<String> getProviders(AuthenticationType method) {
		ArrayList<String> result = new ArrayList<String>();
		if (isRequired(method)) {
			Iterator<String> it = Settings
					.getStringList(AuthenticationType.LDAP.equals(method) ? SettingCodes.LDAP_PROVIDERS : SettingCodes.OIDC_PROVIDERS, Bundle.SETTINGS, null).iterator();
			while (it.hasNext()) {
				String provider = it.next().trim();
				if (provider.length() > 0 && !result.contains(provider)) {
					result.add(provider);
				}
			}
		}
		return result;
	}

	public static boolean isConfigured(AuthenticationType method, String provider) {
		return getProviders(method).contains(provider);
	}

	/**
	 * A setting of a provider, the default value if it is missing or empty.
	 */
	public static String getSetting(AuthenticationType method, String provider, String name, String defaultValue) {
		String result = Settings.getString(getSettingCode(method, provider, name), Bundle.SETTINGS, defaultValue);
		return CommonUtil.isEmptyString(result) ? defaultValue : result;
	}

	public static String getSettingCode(AuthenticationType method, String provider, String name) {
		return (AuthenticationType.LDAP.equals(method) ? SettingCodes.LDAP_PROVIDER_PREFIX : SettingCodes.OIDC_PROVIDER_PREFIX) + provider + "_" + name;
	}

	/**
	 * The name shown to the users.
	 */
	public static String getName(AuthenticationType method, String provider) {
		return getSetting(method, provider, SettingCodes.AUTH_PROVIDER_NAME, provider);
	}

	public static List<AuthProviderVO> getProviderVOs(AuthenticationType method) {
		List<String> providers = getProviders(method);
		ArrayList<AuthProviderVO> result = new ArrayList<AuthProviderVO>(providers.size());
		Iterator<String> it = providers.iterator();
		while (it.hasNext()) {
			String provider = it.next();
			AuthProviderVO vo = new AuthProviderVO();
			vo.setMethod(method);
			vo.setKey(provider);
			vo.setName(getName(method, provider));
			vo.setIcon(getSetting(method, provider, SettingCodes.AUTH_PROVIDER_ICON, null));
			result.add(vo);
		}
		return result;
	}

	private AuthProviders() {
	}
}
