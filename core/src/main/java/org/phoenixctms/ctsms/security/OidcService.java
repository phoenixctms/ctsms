package org.phoenixctms.ctsms.security;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.vo.OidcRequestVO;
import org.phoenixctms.ctsms.vo.OidcTokenVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;

/**
 * Login at an OpenID Connect provider (see AuthProviders): authorization code flow with PKCE. The provider only confirms who
 * the user is, the local password is still needed to decrypt (see Authenticator).
 */
public class OidcService {

	/**
	 * What a verified ID token says: the user name, and the unlock key if the provider delivers one.
	 */
	public static final class Identity {

		private final String username;
		private final String unlockKey;

		private Identity(String username, String unlockKey) {
			this.username = username;
			this.unlockKey = unlockKey;
		}

		public String getUnlockKey() {
			return unlockKey;
		}

		public String getUsername() {
			return username;
		}
	}

	/**
	 * The provider's endpoints and keys.
	 */
	private static final class Provider {

		private final String issuerSetting;
		private final String issuer;
		private final String authorizationEndpoint;
		private final String tokenEndpoint;
		private final boolean secretInBody;
		private final JWKSource<SecurityContext> keys;

		private Provider(String issuerSetting, JsonObject metadata) throws IOException {
			this.issuerSetting = issuerSetting;
			issuer = getRequired(metadata, "issuer");
			if (!trimSlash(issuer).equals(trimSlash(issuerSetting))) {
				throw new IOException("the OpenID provider's issuer " + issuer + " is not the configured one");
			}
			authorizationEndpoint = getRequired(metadata, "authorization_endpoint");
			tokenEndpoint = getRequired(metadata, "token_endpoint");
			// client_secret_basic is the default of the specification
			JsonElement methods = metadata.get("token_endpoint_auth_methods_supported");
			boolean basic = true;
			boolean post = false;
			if (methods != null && methods.isJsonArray()) {
				basic = contains(methods.getAsJsonArray(), "client_secret_basic");
				post = contains(methods.getAsJsonArray(), "client_secret_post");
			}
			secretInBody = post && !basic;
			// the keys are cached, but not refreshed by a background thread that would have to be shut down
			keys = JWKSourceBuilder.create(URI.create(getRequired(metadata, "jwks_uri")).toURL()).refreshAheadCache(false).build();
		}

		private static boolean contains(JsonArray values, String value) {
			for (JsonElement element : values) {
				if (value.equals(element.getAsString())) {
					return true;
				}
			}
			return false;
		}
	}

	private final static Logger logger = LoggerFactory.getLogger(OidcService.class);
	private final static Duration TIMEOUT = Duration.ofSeconds(10);
	private final static int CLOCK_SKEW_SECS = 60;
	private final static int MIN_UNLOCK_KEY_LENGTH = 32;
	// asymmetric only: the provider's public keys verify the signature
	private final static Set<JWSAlgorithm> ALGORITHMS = new HashSet<JWSAlgorithm>(Arrays.asList(
			JWSAlgorithm.RS256, JWSAlgorithm.RS384, JWSAlgorithm.RS512,
			JWSAlgorithm.PS256, JWSAlgorithm.PS384, JWSAlgorithm.PS512,
			JWSAlgorithm.ES256, JWSAlgorithm.ES384, JWSAlgorithm.ES512));

	private static String getRequired(JsonObject object, String name) throws IOException {
		JsonElement value = object.get(name);
		if (value == null || !value.isJsonPrimitive()) {
			throw new IOException("the OpenID provider's response has no " + name);
		}
		return value.getAsString();
	}

	private static String trimSlash(String url) {
		return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
	}

	private static String encode(Map<String, String> params) {
		StringBuilder result = new StringBuilder();
		for (Map.Entry<String, String> param : params.entrySet()) {
			if (result.length() > 0) {
				result.append('&');
			}
			result.append(encode(param.getKey())).append('=').append(encode(param.getValue()));
		}
		return result.toString();
	}

	private static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

	private static String getSetting(String providerKey, String name, String defaultValue) {
		return AuthProviders.getSetting(AuthenticationType.OIDC, providerKey, name, defaultValue);
	}

	private static String getClientId(String providerKey) throws IOException {
		String result = getSetting(providerKey, SettingCodes.OIDC_CLIENT_ID, null);
		if (result == null) {
			throw new IOException("the setting " + AuthProviders.getSettingCode(AuthenticationType.OIDC, providerKey, SettingCodes.OIDC_CLIENT_ID) + " is missing");
		}
		return result;
	}

	private static AuthenticationException failed(String message, Exception cause) {
		if (cause instanceof InterruptedException) {
			Thread.currentThread().interrupt();
		}
		logger.warn("{}: {}", message, cause.toString());
		AuthenticationException result = L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.OIDC_LOGIN_FAILED);
		result.initCause(cause);
		return result;
	}

	private static String getUnlockKey(String providerKey, JWTClaimsSet claims) throws Exception {
		String claim = getSetting(providerKey, SettingCodes.OIDC_UNLOCK_KEY_CLAIM, null);
		if (claim == null) {
			return null;
		}
		String result = claims.getStringClaim(claim);
		if (CommonUtil.isEmptyString(result)) {
			return null;
		}
		if (result.length() < MIN_UNLOCK_KEY_LENGTH) {
			logger.warn("the unlock key claim {} is shorter than {} characters and not used", claim, MIN_UNLOCK_KEY_LENGTH);
			return null;
		}
		return result;
	}

	private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
	private final ConcurrentHashMap<String, Provider> providers = new ConcurrentHashMap<String, Provider>();

	private JsonObject send(HttpRequest request) throws IOException, InterruptedException {
		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
		if (response.statusCode() != 200) {
			throw new IOException("HTTP status " + response.statusCode() + " from " + request.uri());
		}
		JsonElement result = new JsonParser().parse(response.body());
		if (!result.isJsonObject()) {
			// getAsJsonObject() would put the response, which can contain tokens, into the exception
			throw new IOException("no JSON object from " + request.uri());
		}
		return result.getAsJsonObject();
	}

	private Provider getProvider(String providerKey) throws AuthenticationException {
		String issuer = AuthProviders.isConfigured(AuthenticationType.OIDC, providerKey) ? getSetting(providerKey, SettingCodes.OIDC_ISSUER, null) : null;
		if (issuer == null) {
			throw failed("the OpenID login is not configured", new IOException("no OpenID provider " + providerKey + " with an issuer"));
		}
		Provider result = providers.get(providerKey);
		if (result == null || !result.issuerSetting.equals(issuer)) {
			try {
				result = new Provider(issuer,
						send(HttpRequest.newBuilder(URI.create(trimSlash(issuer) + "/.well-known/openid-configuration")).timeout(TIMEOUT).GET().build()));
			} catch (Exception e) {
				throw failed("the OpenID provider's configuration cannot be read", e);
			}
			providers.put(providerKey, result);
		}
		return result;
	}

	/**
	 * The address to send the browser to, and the values the login is completed with (kept in the session).
	 */
	public OidcRequestVO createRequest(String providerKey, String redirectUri) throws Exception {
		Provider oidcProvider = getProvider(providerKey);
		OidcRequestVO result = new OidcRequestVO();
		result.setProvider(providerKey);
		result.setRedirectUri(redirectUri);
		result.setState(TrustedDeviceUtil.createToken());
		result.setNonce(TrustedDeviceUtil.createToken());
		result.setCodeVerifier(TrustedDeviceUtil.createToken());
		LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
		params.put("response_type", "code");
		try {
			params.put("client_id", getClientId(providerKey));
		} catch (IOException e) {
			throw failed("the OpenID login is not configured", e);
		}
		params.put("redirect_uri", redirectUri);
		params.put("scope", getSetting(providerKey, SettingCodes.OIDC_SCOPES, DefaultSettings.OIDC_SCOPES));
		params.put("state", result.getState());
		params.put("nonce", result.getNonce());
		params.put("code_challenge", Base64.getUrlEncoder().withoutPadding()
				.encodeToString(MessageDigest.getInstance("SHA-256").digest(result.getCodeVerifier().getBytes(StandardCharsets.US_ASCII))));
		params.put("code_challenge_method", "S256");
		result.setUrl(oidcProvider.authorizationEndpoint + (oidcProvider.authorizationEndpoint.contains("?") ? "&" : "?") + encode(params));
		return result;
	}

	/**
	 * Exchanges the code the browser came back with for the ID token.
	 */
	public OidcTokenVO getToken(OidcRequestVO request, String code) throws Exception {
		String providerKey = request.getProvider();
		Provider oidcProvider = getProvider(providerKey);
		String idToken;
		try {
			LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
			params.put("grant_type", "authorization_code");
			params.put("code", code);
			params.put("redirect_uri", request.getRedirectUri());
			params.put("code_verifier", request.getCodeVerifier());
			HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(oidcProvider.tokenEndpoint)).timeout(TIMEOUT)
					.header("Content-Type", "application/x-www-form-urlencoded").header("Accept", "application/json");
			String clientId = getClientId(providerKey);
			String clientSecret = getSetting(providerKey, SettingCodes.OIDC_CLIENT_SECRET, null);
			if (CommonUtil.isEmptyString(clientSecret)) {
				params.put("client_id", clientId);
			} else if (oidcProvider.secretInBody) {
				params.put("client_id", clientId);
				params.put("client_secret", clientSecret);
			} else {
				builder.header("Authorization", "Basic "
						+ Base64.getEncoder().encodeToString((encode(clientId) + ":" + encode(clientSecret)).getBytes(StandardCharsets.UTF_8)));
			}
			idToken = getRequired(send(builder.POST(HttpRequest.BodyPublishers.ofString(encode(params))).build()), "id_token");
		} catch (Exception e) {
			throw failed("the OpenID provider did not issue a token", e);
		}
		OidcTokenVO result = new OidcTokenVO();
		result.setIdToken(idToken);
		result.setUsername(verifyIdToken(providerKey, idToken, request.getNonce()).getUsername());
		return result;
	}

	/**
	 * Verifies an ID token (signature, issuer, audience, expiry, nonce).
	 */
	public Identity verifyIdToken(String providerKey, String idToken, String nonce) throws AuthenticationException {
		if (CommonUtil.isEmptyString(idToken) || CommonUtil.isEmptyString(nonce)) {
			throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.OIDC_LOGIN_REQUIRED);
		}
		Provider oidcProvider = getProvider(providerKey);
		try {
			String clientId = getClientId(providerKey);
			DefaultJWTClaimsVerifier<SecurityContext> claimsVerifier = new DefaultJWTClaimsVerifier<SecurityContext>(clientId,
					new JWTClaimsSet.Builder().issuer(oidcProvider.issuer).claim("nonce", nonce).build(),
					new HashSet<String>(Arrays.asList("sub", "iat", "exp")));
			claimsVerifier.setMaxClockSkew(CLOCK_SKEW_SECS);
			DefaultJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<SecurityContext>();
			processor.setJWSKeySelector(new JWSVerificationKeySelector<SecurityContext>(ALGORITHMS, oidcProvider.keys));
			processor.setJWTClaimsSetVerifier(claimsVerifier);
			JWTClaimsSet claims = processor.process(idToken, null);
			String authorizedParty = claims.getStringClaim("azp");
			List<String> audience = claims.getAudience();
			if (authorizedParty != null ? !authorizedParty.equals(clientId) : audience.size() > 1) {
				throw new IOException("the ID token was issued to another client");
			}
			String usernameClaim = getSetting(providerKey, SettingCodes.OIDC_USERNAME_CLAIM, DefaultSettings.OIDC_USERNAME_CLAIM);
			String username = claims.getStringClaim(usernameClaim);
			if (CommonUtil.isEmptyString(username)) {
				throw new IOException("the ID token has no claim " + usernameClaim);
			}
			return new Identity(username, getUnlockKey(providerKey, claims));
		} catch (Exception e) {
			throw failed("ID token rejected", e);
		}
	}
}
