package org.phoenixctms.ctsms.security;

import java.text.MessageFormat;
import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.SearchControls;

import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.LdapEntryVO;
import org.springframework.ldap.CommunicationException;
import org.springframework.ldap.ServiceUnavailableException;
import org.springframework.ldap.TimeLimitExceededException;
import org.springframework.ldap.UncategorizedLdapException;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.AuthenticationErrorCallback;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.support.LdapNameBuilder;

/**
 * The LDAP servers (see AuthProviders).
 */
public class LdapService {

	private final static String USERNAME_ATTRIBUTE_ID = "cn";
	// by default the JDK waits without end for a directory that does not answer, and each waiting login holds a database
	// connection:
	private final static String CONNECT_TIMEOUT_PROPERTY = "com.sun.jndi.ldap.connect.timeout";
	private final static String READ_TIMEOUT_PROPERTY = "com.sun.jndi.ldap.read.timeout";
	private final ConcurrentHashMap<String, LdapTemplate> ldapTemplates = new ConcurrentHashMap<String, LdapTemplate>();

	private static String getSetting(String provider, String name, String defaultValue) {
		return AuthProviders.getSetting(AuthenticationType.LDAP, provider, name, defaultValue);
	}

	private static String getRequiredSetting(String provider, String name) {
		String result = getSetting(provider, name, null);
		if (result == null) {
			throw new IllegalStateException("the setting " + AuthProviders.getSettingCode(AuthenticationType.LDAP, provider, name) + " is missing");
		}
		return result;
	}

	private static String getTimeoutMillis(String settingCode, int defaultSecs) {
		return Long.toString(Duration.ofSeconds(Settings.getInt(settingCode, Bundle.SETTINGS, defaultSecs)).toMillis());
	}

	private static LdapTemplate createLdapTemplate(String provider) {
		LdapContextSource contextSource = new LdapContextSource();
		contextSource.setUrl(getRequiredSetting(provider, SettingCodes.LDAP_URL));
		contextSource.setBase(getSetting(provider, SettingCodes.LDAP_BASE, ""));
		contextSource.setUserDn(getSetting(provider, SettingCodes.LDAP_USER_DN, ""));
		contextSource.setPassword(getSetting(provider, SettingCodes.LDAP_PASSWORD, ""));
		contextSource.setAnonymousReadOnly(Settings.getBoolean(AuthProviders.getSettingCode(AuthenticationType.LDAP, provider, SettingCodes.LDAP_ANONYMOUS_READ_ONLY),
				Bundle.SETTINGS, DefaultSettings.LDAP_ANONYMOUS_READ_ONLY));
		contextSource.setPooled(Settings.getBoolean(AuthProviders.getSettingCode(AuthenticationType.LDAP, provider, SettingCodes.LDAP_POOLED),
				Bundle.SETTINGS, DefaultSettings.LDAP_POOLED));
		Map<String, Object> environment = new HashMap<String, Object>();
		environment.put(CONNECT_TIMEOUT_PROPERTY, getTimeoutMillis(SettingCodes.LDAP_CONNECT_TIMEOUT_SECS, DefaultSettings.LDAP_CONNECT_TIMEOUT_SECS));
		environment.put(READ_TIMEOUT_PROPERTY, getTimeoutMillis(SettingCodes.LDAP_READ_TIMEOUT_SECS, DefaultSettings.LDAP_READ_TIMEOUT_SECS));
		contextSource.setBaseEnvironmentProperties(environment);
		contextSource.afterPropertiesSet();
		return new LdapTemplate(contextSource);
	}

	private LdapTemplate getLdapTemplate(String provider) {
		if (!AuthProviders.isConfigured(AuthenticationType.LDAP, provider)) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNKNOWN_LDAP_SERVICE, DefaultMessages.UNKNOWN_LDAP_SERVICE, new Object[] { provider }));
		}
		return ldapTemplates.computeIfAbsent(provider, LdapService::createLdapTemplate);
	}

	/**
	 * @return false if the directory refuses the password (or does not know the user)
	 * @throws org.springframework.ldap.NamingException the directory could not be asked
	 */
	public boolean authenticate(String provider, AuthenticationVO auth) {
		// the template returns false for every failure of the login with the password of the user, also if the directory stops
		// answering at that step, which is no wrong password (the search for the user before it throws by itself):
		final Exception[] failure = new Exception[1];
		boolean authenticated = getLdapTemplate(provider).authenticate(getBase(provider), getAuthFilter(provider, auth.getUsername()), auth.getPassword(),
				new AuthenticationErrorCallback() {

					@Override
					public void execute(Exception e) {
						failure[0] = e;
					}
				});
		if (!authenticated && isNotAvailable(failure[0])) {
			throw (org.springframework.ldap.NamingException) failure[0];
		}
		return authenticated;
	}

	/**
	 * Whether the failure of a login says that the directory could not be asked: no connection, no service, no answer in time,
	 * or something the directory client does not know (an answer that does not come in time is of this kind). Everything else
	 * is an answer of the directory, so the password counts as refused.
	 */
	static boolean isNotAvailable(Exception failure) {
		return failure instanceof CommunicationException
				|| failure instanceof ServiceUnavailableException
				|| failure instanceof TimeLimitExceededException
				|| failure instanceof UncategorizedLdapException;
	}

	private AttributesMapper getAttributeMapper(final String provider) {
		final List<String> searchResultAttributes = Settings
				.getStringList(AuthProviders.getSettingCode(AuthenticationType.LDAP, provider, SettingCodes.LDAP_SEARCH_RESULT_ATTRIBUTES), Bundle.SETTINGS, null);
		return new AttributesMapper() {

			@Override
			public Object mapFromAttributes(Attributes attrs) throws NamingException {
				LdapEntryVO entry = new LdapEntryVO();
				entry.setUsername((String) attrs.get(USERNAME_ATTRIBUTE_ID).get());
				entry.setAbsoluteDn(LdapNameBuilder.newInstance(getBase(provider)).add(USERNAME_ATTRIBUTE_ID, entry.getUsername()).build().toString());
				Map<String, Object> attributes = new LinkedHashMap<String, Object>();
				for (String searchResultAttribute : searchResultAttributes) {
					Attribute attr = attrs.get(searchResultAttribute.trim());
					if (attr != null) {
						attributes.put(searchResultAttribute.trim(), attr.get());
					}
				}
				entry.setAttributes(attributes);
				return entry;
			}
		};
	}

	private static String getAuthFilter(String provider, Object... args) {
		return MessageFormat.format(getRequiredSetting(provider, SettingCodes.LDAP_AUTH_FILTER_FORMAT), args);
	}

	private static String getBase(String provider) {
		return MessageFormat.format(getSetting(provider, SettingCodes.LDAP_BASE_FORMAT, DefaultSettings.LDAP_BASE_FORMAT), new Object[0]);
	}

	private static String getSearchFilter(String provider, Object... args) {
		return MessageFormat.format(getRequiredSetting(provider, SettingCodes.LDAP_SEARCH_FILTER_FORMAT), args);
	}

	public List<LdapEntryVO> search(String provider, final Integer limit, String... filterArgs) {
		SearchControls searchControls = new SearchControls();
		Integer defaultLimit;
		if (limit != null) {
			if (limit >= 0) {
				searchControls.setCountLimit(limit);
			} else {
				searchControls.setCountLimit(0l);
			}
		} else if ((defaultLimit = Settings.getIntNullable(SettingCodes.LDAP_ENTRIES_AUTOCOMPLETE_DEFAULT_RESULT_LIMIT, Bundle.SETTINGS,
				DefaultSettings.LDAP_ENTRIES_AUTOCOMPLETE_DEFAULT_RESULT_LIMIT)) != null) {
			if (defaultLimit >= 0) {
				searchControls.setCountLimit(defaultLimit);
			} else {
				searchControls.setCountLimit(0l);
			}
		} else {
			searchControls.setCountLimit(0l);
		}
		return getLdapTemplate(provider).search(getBase(provider), getSearchFilter(provider, (Object[]) filterArgs), searchControls, getAttributeMapper(provider));
	}

	public List<LdapEntryVO> searchAuth(String provider, String username) {
		return getLdapTemplate(provider).search(getBase(provider), getAuthFilter(provider, username), getAttributeMapper(provider));
	}
}
