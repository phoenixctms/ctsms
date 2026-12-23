package org.phoenixctms.ctsms;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.TimeZone;

import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.DepartmentPasswordKey;
import org.phoenixctms.ctsms.security.PasswordKeys;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.vo.UserInheritedVO;

public class UserContext extends VOCacheContext {

	private static final long serialVersionUID = 1L;
	private User user;
	private UserInheritedVO inheritedUser;
	private Password lastPassword;
	private String plainPassword;
	private String host;
	private String realm;
	private String methodName;
	private boolean jwtLogin;
	private String jwtAudience;
	private Long sourceAuthTokenId;
	private Date jwtRenewalStart;
	private Locale locale;
	private TimeZone timeZone;
	private String dateFormat;
	private String decimalSeparator;
	private transient PasswordKeys passwordKeys;
	private transient DepartmentPasswordKey departmentPasswordKey;
	// the department passwords used in this call, each with its master key once it was derived:
	private transient ArrayList<DepartmentPasswordKey> departmentPasswordKeys;
	private String plainDepartmentPassword;
	private SecretKey departmentKey;
	private PrivateKey privateKey;
	private PublicKey publicKey;
	private boolean isLocaleSet;
	private boolean isTimeZoneSet;
	private boolean isDateFormatSet;
	private boolean isDecimalSeparatorSet;
	private boolean isPlainDepartmentPasswordSet;
	private boolean isDepartmentKeySet;
	private boolean isPrivateKeySet;
	private boolean isPublicKeySet;
	private Boolean isTrustedHost;
	private boolean trustedDevice;

	public UserContext() {
		super();
		reset();
	}

	public UserContext(User user, UserInheritedVO inheritedUser, Password lastPassword, String plainPassword, String host, String realm) {
		super();
		reset();
		this.user = user;
		this.inheritedUser = inheritedUser;
		this.lastPassword = lastPassword;
		this.plainPassword = plainPassword;
		this.host = host;
		this.realm = realm;
	}

	public String getDateFormat() {
		if (!isDateFormatSet && inheritedUser != null) {
			dateFormat = inheritedUser.getDateFormat();
			isDateFormatSet = true;
		}
		return dateFormat;
	}

	public String getDecimalSeparator() {
		if (!isDecimalSeparatorSet && inheritedUser != null) {
			decimalSeparator = inheritedUser.getDecimalSeparator();
			isDecimalSeparatorSet = true;
		}
		return decimalSeparator;
	}

	public SecretKey getDepartmentKey() throws Exception {
		if (!isDepartmentKeySet && user != null) {
			PasswordKeys keys = getPasswordKeys();
			if (keys != null) {
				departmentKey = keys.getDepartmentKey(lastPassword, plainPassword, user.getDepartment());
			} else {
				departmentKey = CryptoUtil.getDepartmentKey(CryptoUtil.decryptDepartmentKey(user.getDepartment(), getPlainDepartmentPassword()));
			}
			isDepartmentKeySet = true;
		}
		return departmentKey;
	}

	public String getHost() {
		return host;
	}

	public Password getLastPassword() {
		return lastPassword;
	}

	public Locale getLocale() {
		if (!isLocaleSet && inheritedUser != null) {
			try {
				locale = CommonUtil.localeFromString(inheritedUser.getLocale());
			} catch (Exception e) {
				locale = null;
			}
			isLocaleSet = true;
		}
		return locale;
	}

	@Override
	public String getName() {
		return user == null ? null : user.getName();
	}

	public String getPlainDepartmentPassword() throws Exception {
		getDepartmentPasswordKey();
		return plainDepartmentPassword;
	}

	/**
	 * The password of the user's department as key (see DepartmentPasswordKey), null without a password of the user.
	 */
	public DepartmentPasswordKey getDepartmentPasswordKey() throws Exception {
		if (!isPlainDepartmentPasswordSet && lastPassword != null) {
			departmentPasswordKey = getPasswordKeys().getDepartmentPasswordKey(lastPassword, plainPassword, lastPassword.getUser().getDepartment());
			plainDepartmentPassword = departmentPasswordKey.getPlainPassword();
			isPlainDepartmentPasswordSet = true;
		}
		return departmentPasswordKey;
	}

	/**
	 * The keys the user's password opens (see PasswordKeys): those of the password check of this call, or of an earlier
	 * call with the same password, or of the JWT.
	 *
	 * @throws AuthenticationException for a login with a JWT that carries no key (calendar link, Query Agent)
	 */
	public PasswordKeys getPasswordKeys() throws Exception {
		if (passwordKeys == null && lastPassword != null) {
			if (jwtLogin) {
				throw L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.JWT_WITHOUT_KEY);
			}
			passwordKeys = CryptoUtil.getPasswordKeys(lastPassword, plainPassword);
		}
		return passwordKeys;
	}

	public PasswordKeys peekPasswordKeys() {
		return passwordKeys;
	}

	public void setPasswordKeys(PasswordKeys passwordKeys) {
		resetDecrypted();
		this.passwordKeys = passwordKeys;
	}

	/**
	 * A department password that was used in this call before, null if it was not.
	 */
	public DepartmentPasswordKey findDepartmentPasswordKey(String plainDepartmentPassword, byte[] salt) {
		if (departmentPasswordKey != null && departmentPasswordKey.matches(plainDepartmentPassword, salt)) {
			return departmentPasswordKey;
		}
		Iterator<DepartmentPasswordKey> it = departmentPasswordKeys != null ? departmentPasswordKeys.iterator() : null;
		while (it != null && it.hasNext()) {
			DepartmentPasswordKey key = it.next();
			if (key.matches(plainDepartmentPassword, salt)) {
				return key;
			}
		}
		return null;
	}

	public void addDepartmentPasswordKey(DepartmentPasswordKey key) {
		if (departmentPasswordKeys == null) {
			departmentPasswordKeys = new ArrayList<DepartmentPasswordKey>();
		}
		departmentPasswordKeys.add(key);
	}

	/**
	 * @throws ServiceException for a login with a JWT: only the password opens the private key
	 */
	public void checkSigning() throws ServiceException {
		if (jwtLogin) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNATURE_PASSWORD_LOGIN_REQUIRED);
		}
	}

	/**
	 * To sign with: null if the user has no key pair.
	 *
	 * @throws ServiceException for a login with a JWT, see {@link #checkSigning}
	 */
	public PrivateKey getPrivateKey() throws Exception {
		if (!isPrivateKeySet && user != null) {
			checkSigning();
			PasswordKeys keys = getPasswordKeys();
			privateKey = user.getKeyPair() != null ? keys.getPrivateKey(lastPassword, plainPassword, user.getDepartment(), user.getKeyPair()) : null;
			isPrivateKeySet = true;
		}
		return privateKey;
	}

	public PublicKey getPublicKey() throws Exception {
		if (!isPublicKeySet && user != null) {
			publicKey = user.getKeyPair() != null ? CryptoUtil.getPublicKey(user.getKeyPair().getPublicKey()) : null;
			isPublicKeySet = true;
		}
		return publicKey;
	}

	public String getMethodName() {
		return methodName;
	}

	public String getRealm() {
		return realm;
	}

	/**
	 * The call is authenticated by a JWT alone: the password is not known.
	 */
	public boolean isJwtLogin() {
		return jwtLogin;
	}

	public void setJwtLogin(boolean jwtLogin) {
		this.jwtLogin = jwtLogin;
	}

	public String getJwtAudience() {
		return jwtAudience;
	}

	public TimeZone getTimeZone() {
		if (!isTimeZoneSet && inheritedUser != null) {
			timeZone = CommonUtil.timeZoneFromString(inheritedUser.getTimeZone());
			isTimeZoneSet = true;
		}
		return timeZone;
	}

	public User getUser() {
		return user;
	}

	public UserInheritedVO getInheritedUser() {
		return inheritedUser;
	}

	/**
	 * The host is within the trusted ip ranges, or the call comes from a remembered device of the user.
	 */
	public boolean isTrustedHost() {
		return trustedDevice || isTrustedHostIp();
	}

	/**
	 * The host is within the trusted ip ranges.
	 */
	public boolean isTrustedHostIp() {
		if (isTrustedHost == null) {
			isTrustedHost = CoreUtil.checkHostIp(host);
		}
		return isTrustedHost;
	}

	/**
	 * The call carries the token of a device remembered after a 2FA logon of the user (see TrustedDeviceUtil).
	 */
	public boolean isTrustedDevice() {
		return trustedDevice;
	}

	public void setTrustedDevice(boolean trustedDevice) {
		this.trustedDevice = trustedDevice;
	}

	@Override
	public void reset() {
		super.reset();
		this.user = null;
		this.inheritedUser = null;
		this.lastPassword = null;
		this.plainPassword = null;
		this.host = null;
		this.realm = null;
		this.methodName = null;
		this.jwtLogin = false;
		this.jwtAudience = null;
		this.sourceAuthTokenId = null;
		this.jwtRenewalStart = null;
		isTrustedHost = null;
		trustedDevice = false;
		locale = null;
		isLocaleSet = false;
		timeZone = null;
		isTimeZoneSet = false;
		dateFormat = null;
		isDateFormatSet = false;
		decimalSeparator = null;
		isDecimalSeparatorSet = false;
		publicKey = null;
		isPublicKeySet = false;
		resetDecrypted();
	}

	private void resetDecrypted() {
		passwordKeys = null;
		departmentPasswordKey = null;
		departmentPasswordKeys = null;
		plainDepartmentPassword = null;
		departmentKey = null;
		privateKey = null;
		isPlainDepartmentPasswordSet = false;
		isDepartmentKeySet = false;
		isPrivateKeySet = false;
	}

	public void setDepartmentKey(SecretKey departmentKey) throws Exception {
		this.departmentKey = departmentKey;
		isDepartmentKeySet = true;
	}

	public boolean isDepartmentKeySet() {
		return isDepartmentKeySet;
	}

	public void setHost(String host) {
		this.host = host;
		isTrustedHost = null;
		trustedDevice = false;
	}

	public void setLastPassword(Password lastPassword) {
		resetDecrypted();
		this.lastPassword = lastPassword;
	}

	/**
	 * Null for a login with a JWT.
	 */
	public String getPlainPassword() {
		return plainPassword;
	}

	public void setPlainPassword(String plainPassword) {
		resetDecrypted();
		this.plainPassword = plainPassword;
	}

	/**
	 * After the user got a new key pair.
	 */
	public void resetKeyPair() {
		privateKey = null;
		isPrivateKeySet = false;
		publicKey = null;
		isPublicKeySet = false;
	}

	public void setPrivateKey(PrivateKey privateKey) throws Exception {
		this.privateKey = privateKey;
		isPrivateKeySet = true;
	}

	public void setPublicKey(PublicKey publicKey) throws Exception {
		this.publicKey = publicKey;
		isPublicKeySet = true;
	}

	/**
	 * Localizes the results of this call in the given language instead of the user's own
	 * (see AuthenticationVO.locale).
	 */
	public void setLocale(Locale locale) {
		this.locale = locale;
		isLocaleSet = true;
	}

	public void setMethodName(String methodName) {
		this.methodName = methodName;
	}

	public void setRealm(String realm) {
		this.realm = realm;
	}

	public void setJwtAudience(String jwtAudience) {
		this.jwtAudience = jwtAudience;
	}

	/**
	 * The row (AuthToken) of the JWT without expiry the login goes back to: the JWTs issued now end with it. Null if there
	 * is none.
	 */
	public Long getSourceAuthTokenId() {
		return sourceAuthTokenId;
	}

	public void setSourceAuthTokenId(Long sourceAuthTokenId) {
		this.sourceAuthTokenId = sourceAuthTokenId;
	}

	/**
	 * Since when the JWT of the login is renewed with itself (see AuthTokenManager): null if it is none of those.
	 */
	public Date getJwtRenewalStart() {
		return jwtRenewalStart;
	}

	public void setJwtRenewalStart(Date jwtRenewalStart) {
		this.jwtRenewalStart = jwtRenewalStart;
	}

	public void setUser(User user, UserInheritedVO inheritedUser) {
		reset();
		this.user = user;
		this.inheritedUser = inheritedUser;
	}

	public UserContext copyForThread() {
		UserContext copy = new UserContext(user, inheritedUser, lastPassword, plainPassword, host, realm);
		copy.isLocaleSet = isLocaleSet;
		copy.locale = locale;
		copy.isTimeZoneSet = isTimeZoneSet;
		copy.timeZone = timeZone;
		copy.isDateFormatSet = isDateFormatSet;
		copy.dateFormat = dateFormat;
		copy.isDecimalSeparatorSet = isDecimalSeparatorSet;
		copy.decimalSeparator = decimalSeparator;
		copy.passwordKeys = passwordKeys;
		copy.departmentPasswordKey = departmentPasswordKey;
		copy.departmentPasswordKeys = departmentPasswordKeys != null ? new ArrayList<DepartmentPasswordKey>(departmentPasswordKeys) : null;
		copy.isPlainDepartmentPasswordSet = isPlainDepartmentPasswordSet;
		copy.plainDepartmentPassword = plainDepartmentPassword;
		copy.isDepartmentKeySet = isDepartmentKeySet;
		copy.departmentKey = departmentKey;
		copy.isPrivateKeySet = isPrivateKeySet;
		copy.privateKey = privateKey;
		copy.isPublicKeySet = isPublicKeySet;
		copy.publicKey = publicKey;
		copy.isTrustedHost = isTrustedHost;
		copy.trustedDevice = trustedDevice;
		copy.methodName = methodName;
		copy.jwtLogin = jwtLogin;
		copy.jwtAudience = jwtAudience;
		copy.sourceAuthTokenId = sourceAuthTokenId;
		return copy;
	}

	@Override
	public String toString() {
		return getName();
	}
}
