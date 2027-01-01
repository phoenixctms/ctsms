package org.phoenixctms.ctsms.web.jersey.provider;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.UriInfo;

import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;


/**
 * The user of a call, for the fields and parameters of the resources annotated with @Context.
 */
public class AuthenticationProvider implements Supplier<AuthenticationVO> {

	private final static String BASIC_AUTHENTICATION_SCHEME = "Basic";
	private final static String BEARER_AUTHENTICATION_SCHEME = "Bearer";
	@Context
	jakarta.servlet.http.HttpServletRequest request;
	@Context
	HttpHeaders headers;
	@Context
	UriInfo uriInfo;

	private String getDutyRosterIcsJwtQueryParam() {
		String path = uriInfo.getPath();
		if (path == null || !path.contains("dutyrosterturn") || !path.endsWith("ics")) {
			return null;
		}
		return uriInfo.getQueryParameters().getFirst(WebUtil.JWT_QUERY_PARAM);
	}

	/**
	 * Accept-Language: the first supported language selects the locale of localized names
	 * (status types etc.) in place of the user's locale. A header without a supported
	 * language (or a malformed one) is ignored, so the user's locale applies.
	 */
	private String getAcceptLanguage() {
		List<Locale> locales;
		try {
			locales = headers.getAcceptableLanguages();
		} catch (RuntimeException e) {
			return null;
		}
		return CoreUtil.getFirstSupportedLanguage(locales);
	}

	@Override
	public AuthenticationVO get() {
		AuthenticationVO result = getAuthentication();
		result.setLocale(getAcceptLanguage());
		return result;
	}

	private AuthenticationVO getAuthentication() {
		String authHeaderValue = headers.getHeaderString(HttpHeaders.AUTHORIZATION);
		String host = WebUtil.getRemoteHost(request);
		boolean otpRequired = Settings.getBoolean(SettingCodes.API_TRUSTED_HOST_2FA_REQUIRED, Bundle.SETTINGS, DefaultSettings.API_TRUSTED_HOST_2FA_REQUIRED)
				|| !WebUtil.isTrustedHost(request);
		if (authHeaderValue != null) {
			if (authHeaderValue.toLowerCase().startsWith(BASIC_AUTHENTICATION_SCHEME.toLowerCase() + " ")) {
				String[] credentials = JsUtil.decodeBase64(authHeaderValue.substring(BASIC_AUTHENTICATION_SCHEME.length()).trim()).split(":", 2);
				if (credentials.length == 2) {
					return new AuthenticationVO(credentials[0], credentials[1], null, null, host, CommonUtil.API_REALM, null, otpRequired, null, null, null, false, null, null, null);
				}
			} else if (authHeaderValue.toLowerCase().startsWith(BEARER_AUTHENTICATION_SCHEME.toLowerCase() + " ")) {
				AuthenticationVO result = new AuthenticationVO();
				result.setHost(host);
				result.setJwt(authHeaderValue.substring(BEARER_AUTHENTICATION_SCHEME.length()).trim());
				result.setRealm(CommonUtil.API_REALM);
				result.setOtpRequired(otpRequired);
				return result;
			}
		}
		String jwt = getDutyRosterIcsJwtQueryParam();
		if (!CommonUtil.isEmptyString(jwt)) {
			AuthenticationVO result = new AuthenticationVO();
			result.setHost(host);
			result.setJwt(jwt);
			result.setRealm(CommonUtil.API_REALM);
			result.setOtpRequired(otpRequired);
			return result;
		}
		AuthenticationVO result = new AuthenticationVO();
		result.setHost(host);
		result.setRealm(CommonUtil.API_REALM);
		result.setOtpRequired(otpRequired);
		return result;
	}
}
