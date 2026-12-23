package org.phoenixctms.ctsms.security;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.domain.AuthToken;
import org.phoenixctms.ctsms.domain.AuthTokenDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.ProtectedMessageArgument;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

/**
 * Issues and checks the JWTs. A JWT belongs to one row of the user's passwords and ends with it (a password change); it
 * never carries the password. The random token key of the row (Password.tokenKey) gives two keys: one signs the JWT, the
 * other encrypts the key it carries. The token key protects JWTs only, never stored data.
 * <ul>
 * <li>A JWT with an audience (calendar link, Query Agent) carries no key: it is good for a few methods which decrypt
 * nothing (see Authenticator).</li>
 * <li>Every other JWT carries the access key of the password row, which is stored for the site too (see
 * RootKey), bound to the user and the row. It is checked against the value that checks the password,
 * so no slow derivation is needed. It does not open the private key of the user: a login with a JWT cannot sign.</li>
 * <li>A JWT without expiry is accepted only while its row exists (AuthToken, found by the hash of the JWT's id), so it can
 * be revoked.</li>
 * <li>A JWT obtained with a login by such a JWT expires, and names the row of that one (also if there are others in
 * between): it ends with the row too. Except the JWT of a job, which only the process of the job gets: a job that is
 * running can go on and report its result.</li>
 * </ul>
 */
public class AuthTokenManager {

	/**
	 * A JWT that was checked.
	 */
	static final class Login {

		private final Password password;
		private final PasswordKeys keys;
		private final String audience;
		private final AuthToken authToken;
		private final Long sourceAuthTokenId;
		private final Date renewalStart;

		private Login(Password password, PasswordKeys keys, String audience, AuthToken authToken, Long sourceAuthTokenId, Date renewalStart) {
			this.password = password;
			this.keys = keys;
			this.audience = audience;
			this.authToken = authToken;
			this.sourceAuthTokenId = sourceAuthTokenId;
			this.renewalStart = renewalStart;
		}

		User getUser() {
			return password.getUser();
		}

		Password getPassword() {
			return password;
		}

		/**
		 * Null for a JWT with an audience.
		 */
		PasswordKeys getKeys() {
			return keys;
		}

		String getAudience() {
			return audience;
		}

		/**
		 * The row of a JWT without expiry, null if it expires.
		 */
		AuthToken getAuthToken() {
			return authToken;
		}

		/**
		 * The row the JWTs issued to this login end with: the one of the JWT itself, or the one it names. Null if there is
		 * none.
		 */
		Long getSourceAuthTokenId() {
			return authToken != null ? authToken.getId() : sourceAuthTokenId;
		}

		/**
		 * When the JWT this one was obtained with, or the one before that and so on, was issued to a login with a password.
		 * Null if the JWT does not say so (one without expiry, or one from before that was noted).
		 */
		Date getRenewalStart() {
			return renewalStart;
		}
	}

	private final static Logger logger = LoggerFactory.getLogger(AuthTokenManager.class);
	private final static SignatureAlgorithm SIGNATURE_ALGORITHM = SignatureAlgorithm.HS256;
	private final static String USERNAME_CLAIM = "username";
	// the row of the user's passwords the JWT was issued for
	private final static String PASSWORD_ID_CLAIM = "pid";
	private final static String KEY_CLAIM = "key";
	// the row (AuthToken) of the JWT without expiry this one was obtained with
	private final static String SOURCE_AUTH_TOKEN_ID_CLAIM = "tid";
	// when the first of the JWTs was issued that were obtained one with the other (seconds)
	private final static String RENEWAL_START_CLAIM = "rst";
	private final static long LAST_USED_INTERVAL_MILLIS = 60l * 60l * 1000l;
	private final static HashSet<String> AUDIENCES = new HashSet<String>(Arrays.asList(CommonUtil.DUTYROSTER_ICS_REALM, CommonUtil.QUERY_TEXT_REALM));

	/**
	 * The audience of the JWTs issued in a realm, null for JWTs that are not restricted.
	 */
	static String getAudience(String realm) {
		return AUDIENCES.contains(realm) ? realm : null;
	}

	/**
	 * The user a JWT names (its username claim), e.g. for the lock names of DBTool tasks: the token is not verified here
	 * (the login verifies it). Null if the token cannot be read.
	 */
	public static String getUsername(String jwt) {
		return getStringClaim(jwt, USERNAME_CLAIM);
	}

	/**
	 * The user id a JWT names (its subject claim), which stays the same when the user is renamed: not verified here (the
	 * login verifies it). Null if the token cannot be read.
	 */
	public static String getSubject(String jwt) {
		return getStringClaim(jwt, Claims.SUBJECT);
	}

	/**
	 * The instance that issued a JWT (its issuer claim): not verified here. Null if the token cannot be read.
	 */
	public static String getIssuer(String jwt) {
		return getStringClaim(jwt, Claims.ISSUER);
	}

	/**
	 * The realm a JWT is restricted to (its audience claim, e.g. the query text or duty roster realm): not verified here.
	 * Null if it has none or the token cannot be read.
	 */
	public static String getJwtAudience(String jwt) {
		return getStringClaim(jwt, Claims.AUDIENCE);
	}

	/**
	 * Whether a JWT expires (has an expiration claim): not verified here. False if the token cannot be read.
	 */
	public static boolean isExpiring(String jwt) {
		JsonObject payload = getPayload(jwt);
		return payload != null && payload.has(Claims.EXPIRATION) && !payload.get(Claims.EXPIRATION).isJsonNull();
	}

	/**
	 * Whether a JWT is of the format of before, which carried the password and is not accepted any more: not verified here.
	 */
	static boolean isOutdated(String jwt) {
		return getPayload(jwt) != null && getStringClaim(jwt, PASSWORD_ID_CLAIM) == null;
	}

	/**
	 * Whether a JWT says that it was issued after the time given (null if not known: false): not verified here. It has
	 * seconds only, and the JWT of a secret is replaced in the second the password changes: the same second counts.
	 */
	static boolean isIssuedSince(String jwt, Date time) {
		JsonObject payload = getPayload(jwt);
		if (payload == null || !payload.has(Claims.ISSUED_AT) || time == null) {
			return false;
		}
		JsonElement issuedAt = payload.get(Claims.ISSUED_AT);
		return issuedAt.isJsonPrimitive() && issuedAt.getAsJsonPrimitive().isNumber() && issuedAt.getAsLong() >= time.getTime() / 1000l;
	}

	private static JsonObject getPayload(String jwt) {
		if (jwt == null) {
			return null;
		}
		String[] parts = jwt.split("\\.");
		if (parts.length < 2) {
			return null;
		}
		try {
			JsonElement payload = new JsonParser().parse(new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8));
			return payload.isJsonObject() ? payload.getAsJsonObject() : null;
		} catch (IllegalArgumentException | JsonParseException e) {
			return null;
		}
	}

	private static String getStringClaim(String jwt, String claim) {
		JsonObject payload = getPayload(jwt);
		if (payload == null || !payload.has(claim)) {
			return null;
		}
		JsonElement value = payload.get(claim);
		return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() ? value.getAsString() : null;
	}

	/**
	 * The validity of the JWT of a job, and the longest one a login with a JWT gets a new JWT for. Always one: the setting
	 * may be empty.
	 */
	public static long getJobValidityPeriodSecs() {
		Long validityPeriodSecs = Settings.getLongNullable(SettingCodes.JOB_JWT_VALIDITY_SECS, Bundle.SETTINGS, DefaultSettings.JOB_JWT_VALIDITY_SECS);
		return validityPeriodSecs != null && validityPeriodSecs > 0l ? validityPeriodSecs : DefaultSettings.JOB_JWT_VALIDITY_SECS;
	}

	/**
	 * How long a JWT that expires can be renewed with itself (a login with it gets a new one, and so on), counted from the
	 * login with the password. Not for the JWTs that go back to one without expiry: they end when that one is revoked.
	 */
	public static long getMaxRenewalPeriodSecs() {
		Long maxRenewalPeriodSecs = Settings.getLongNullable(SettingCodes.JWT_MAX_RENEWAL_PERIOD_SECS, Bundle.SETTINGS, DefaultSettings.JWT_MAX_RENEWAL_PERIOD_SECS);
		return maxRenewalPeriodSecs != null && maxRenewalPeriodSecs > 0l ? maxRenewalPeriodSecs : DefaultSettings.JWT_MAX_RENEWAL_PERIOD_SECS;
	}

	private static void remove(AuthToken authToken, AuthTokenDao authTokenDao) {
		Password password = authToken.getPassword();
		password.removeAuthTokens(authToken);
		authToken.setPassword(null);
		authTokenDao.remove(authToken);
	}

	private PasswordDao passwordDao;
	private AuthTokenDao authTokenDao;
	private PlatformTransactionManager transactionManager;

	/**
	 * A password row from before the token keys gets one. Two calls at the same time do it in turn, the second one takes the
	 * key of the first. The row must have no unsaved changes, it is read again. A caller that locks the user later has to
	 * do it before (see Authenticator).
	 */
	public void createMissingTokenKey(Password password) {
		if (password.getTokenKey() != null) {
			return;
		}
		passwordDao.refresh(password, LockMode.PESSIMISTIC_WRITE);
		if (password.getTokenKey() == null) {
			password.setTokenKey(CryptoUtil.createTokenKey());
			passwordDao.update(password);
		}
	}

	/**
	 * @param password the last password of the user
	 * @param accessKey the key the JWT carries, null for a JWT with an audience
	 * @param validityPeriodSecs null for a JWT that does not expire
	 * @param description what a JWT without expiry is for
	 * @param sourceAuthTokenId the row the JWT ends with, for a login with a JWT (see Login.getSourceAuthTokenId)
	 */
	String issue(Password password, MasterKey accessKey, String audience, Long validityPeriodSecs, String description, Long sourceAuthTokenId) throws Exception {
		return issue(password, accessKey, audience, validityPeriodSecs, description, sourceAuthTokenId, null);
	}

	/**
	 * @param renewalStart for a JWT that expires and is obtained with one that expires (see Login.getRenewalStart), null if
	 *            the renewals start with this JWT
	 */
	String issue(Password password, MasterKey accessKey, String audience, Long validityPeriodSecs, String description, Long sourceAuthTokenId, Date renewalStart)
			throws Exception {
		createMissingTokenKey(password);
		User user = password.getUser();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		String id = CommonUtil.generateUUID();
		JwtBuilder jwtBuilder = Jwts.builder();
		//prevent attacks that use signed claims as starting point:
		jwtBuilder.setId(id);
		jwtBuilder.setSubject(Long.toString(user.getId()));
		jwtBuilder.claim(USERNAME_CLAIM, user.getName());
		jwtBuilder.claim(PASSWORD_ID_CLAIM, Long.toString(password.getId()));
		//prevent using JWT across instances:
		jwtBuilder.setIssuer(Settings.getInstanceName());
		if (audience != null) {
			jwtBuilder.setAudience(audience);
		} else {
			jwtBuilder.claim(KEY_CLAIM, Base64.getUrlEncoder().withoutPadding().encodeToString(CryptoUtil.encryptTokenPasswordKey(password, accessKey)));
		}
		if (sourceAuthTokenId != null) {
			jwtBuilder.claim(SOURCE_AUTH_TOKEN_ID_CLAIM, Long.toString(sourceAuthTokenId));
		}
		if (validityPeriodSecs != null) {
			jwtBuilder.setExpiration(new Date(now.getTime() + validityPeriodSecs * 1000l));
			jwtBuilder.claim(RENEWAL_START_CLAIM, (renewalStart != null ? renewalStart : now).getTime() / 1000l);
		} else {
			jwtBuilder.setIssuedAt(now);
			AuthToken authToken = AuthToken.Factory.newInstance();
			authToken.setTokenHash(TrustedDeviceUtil.hashToken(id));
			authToken.setAudience(audience);
			authToken.setDescription(TrustedDeviceUtil.clipColumnValue(description));
			authToken.setCreated(now);
			authToken.setPassword(password);
			password.addAuthTokens(authTokenDao.create(authToken));
		}
		jwtBuilder.signWith(CryptoUtil.createTokenSignatureKey(password.getTokenKey()), SIGNATURE_ALGORITHM);
		return jwtBuilder.compact();
	}

	/**
	 * Checks a JWT: the signature before anything else it says is used.
	 *
	 * @throws AuthenticationException invalid_jwt, with the reason as cause
	 */
	Login verify(String jwt) throws AuthenticationException {
		try {
			// the claims that tell which key to check the signature with; they are checked with it
			String userId = getSubject(jwt);
			String passwordId = getStringClaim(jwt, PASSWORD_ID_CLAIM);
			if (userId == null || passwordId == null) {
				throw new IllegalArgumentException("not a JWT of this format");
			}
			Password password = passwordDao.findLastPassword(Long.parseLong(userId));
			if (password == null || !passwordId.equals(Long.toString(password.getId()))) {
				throw new IllegalArgumentException("not of the last password of the user");
			}
			if (password.getTokenKey() == null) {
				throw new IllegalArgumentException("no JWT was issued for the password");
			}
			Jws<Claims> jws = Jwts.parserBuilder().setSigningKey(CryptoUtil.createTokenSignatureKey(password.getTokenKey()))
					// a copy of the database has the key and the rows too: a JWT revoked here would go on there, and vice versa.
					// So a new instance name ends all JWTs
					.requireIssuer(Settings.getInstanceName()).build().parseClaimsJws(jwt);
			Claims claims = jws.getBody();
			if (!SIGNATURE_ALGORITHM.getValue().equals(jws.getHeader().getAlgorithm()) || !userId.equals(claims.getSubject())
					|| !passwordId.equals(claims.get(PASSWORD_ID_CLAIM, String.class))) {
				throw new IllegalArgumentException("unexpected signature algorithm or claims");
			}
			String audience = claims.getAudience();
			PasswordKeys keys = null;
			if (audience == null) {
				String key = claims.get(KEY_CLAIM, String.class);
				keys = key != null ? CryptoUtil.verifyTokenPasswordKey(password, Base64.getUrlDecoder().decode(key)) : null;
				if (keys == null) {
					throw new IllegalArgumentException("no key of the password");
				}
			} else if (!AUDIENCES.contains(audience)) {
				throw new IllegalArgumentException("unknown audience");
			}
			AuthToken authToken = null;
			if (claims.getExpiration() == null) {
				authToken = claims.getId() != null ? authTokenDao.searchUniqueTokenHash(TrustedDeviceUtil.hashToken(claims.getId())) : null;
				if (authToken == null || !password.equals(authToken.getPassword())) {
					throw new IllegalArgumentException("revoked");
				}
			}
			String sourceAuthTokenId = claims.get(SOURCE_AUTH_TOKEN_ID_CLAIM, String.class);
			if (sourceAuthTokenId != null) {
				// by a query: a row loaded by its id can come from the cache of this process, also if another one revoked it
				if (authTokenDao.findByPassword(password.getId()).stream().noneMatch(row -> sourceAuthTokenId.equals(Long.toString(row.getId())))) {
					throw new IllegalArgumentException("obtained with a revoked JWT");
				}
			}
			Number renewalStart = claims.getExpiration() != null ? claims.get(RENEWAL_START_CLAIM, Number.class) : null;
			return new Login(password, keys, audience, authToken, sourceAuthTokenId != null ? Long.valueOf(sourceAuthTokenId) : null,
					renewalStart != null ? new Date(renewalStart.longValue() * 1000l) : null);
		} catch (Exception e) {
			AuthenticationException exception = L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.INVALID_JWT, new ProtectedMessageArgument(jwt));
			exception.initCause(e);
			throw exception;
		}
	}

	/**
	 * Notes the use of a JWT without expiry, at most once an hour. In a transaction of its own: the call can take long, and
	 * must not hold the row meanwhile.
	 */
	void touch(AuthToken authToken, String host) {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		if (!isTouchDue(authToken, now)) {
			return;
		}
		Long authTokenId = authToken.getId();
		try {
			TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
			transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
			transactionTemplate.execute(status -> {
				AuthToken used = authTokenDao.load(authTokenId, LockMode.PESSIMISTIC_WRITE);
				// revoked, or noted by another call meanwhile
				if (used != null && isTouchDue(used, now)) {
					used.setLastUsed(now);
					used.setLastUsedHost(TrustedDeviceUtil.clipColumnValue(host));
					authTokenDao.update(used);
				}
				return null;
			});
		} catch (RuntimeException e) {
			// the call goes on
			logger.warn("the use of token id {} could not be noted: {}", authTokenId, e.toString());
		}
	}

	private static boolean isTouchDue(AuthToken authToken, Timestamp now) {
		return authToken.getLastUsed() == null || now.getTime() - authToken.getLastUsed().getTime() >= LAST_USED_INTERVAL_MILLIS;
	}

	/**
	 * The password the JWTs of a user are issued for, and checked with.
	 */
	public Password getPassword(User user) {
		return passwordDao.findLastPassword(user.getId());
	}

	/**
	 * Whether a JWT without expiry of the user was not revoked: its row exists, for the last password or one before. Not
	 * verified otherwise.
	 */
	boolean isRegistered(String jwt, User user) {
		String id = getStringClaim(jwt, Claims.ID);
		AuthToken authToken = id != null ? authTokenDao.searchUniqueTokenHash(TrustedDeviceUtil.hashToken(id)) : null;
		return authToken != null && authToken.getPassword() != null && user.equals(authToken.getPassword().getUser());
	}

	/**
	 * Revokes a JWT without expiry, and with it those obtained with it.
	 */
	public void remove(AuthToken authToken) {
		remove(authToken, authTokenDao);
	}

	/**
	 * Revokes the JWTs without expiry of a password.
	 */
	public void removeAll(Password password) {
		Iterator<AuthToken> it = new ArrayList<AuthToken>(password.getAuthTokens()).iterator();
		while (it.hasNext()) {
			remove(it.next(), authTokenDao);
		}
	}

	/**
	 * After a password change: the JWTs of the passwords before ended with it.
	 */
	void removePrevious(Password lastPassword) {
		Password password = lastPassword != null ? lastPassword.getPreviousPassword() : null;
		HashSet<Long> seen = new HashSet<Long>();
		while (password != null && seen.add(password.getId())) {
			removeAll(password);
			password = password.getPreviousPassword();
		}
	}

	public void setAuthTokenDao(AuthTokenDao authTokenDao) {
		this.authTokenDao = authTokenDao;
	}

	public void setPasswordDao(PasswordDao passwordDao) {
		this.passwordDao = passwordDao;
	}

	public void setTransactionManager(PlatformTransactionManager transactionManager) {
		this.transactionManager = transactionManager;
	}
}
