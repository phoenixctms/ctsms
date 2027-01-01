package org.phoenixctms.ctsms.util;

public interface AuthenticationExceptionCodes {

	public final static String AUTHENTICATION_REQUIRED = "authentication_required";
	public final static String LOCAL_PASSWORD_REQUIRED = "local_password_required";
	public final static String NO_LOCAL_PASSWORD_SET = "no_local_password_set";
	public final static String NO_PASSWORD_SET = "no_password_set";
	public final static String PASSWORD_EXPIRED = "password_expired";
	public final static String SUCCESSFUL_LOGON_LIMIT_EXCEEDED = "successful_logon_limit_exceeded";
	public final static String OIDC_LOGIN_REQUIRED = "oidc_login_required";
	public final static String OIDC_LOGIN_FAILED = "oidc_login_failed";
	public final static String OIDC_LOCAL_PASSWORD_REQUIRED = "oidc_local_password_required";
	public final static String NOT_OIDC_USER = "not_oidc_user";
	public final static String UNKNOWN_USER = "unknown_user";
	public final static String USER_MARKED_FOR_DELETION = "user_marked_for_deletion";
	public final static String USER_LOCKED = "user_locked";
	public final static String NO_HOST = "no_host";
	public final static String HOST_NOT_ALLOWED_OR_UNKNOWN_HOST = "host_not_allowed_or_unknown_host";
	public final static String WRONG_LOCAL_PASSWORD = "wrong_local_password";
	public static final String WRONG_PASSWORD = "wrong_password";
	public final static String WRONG_PASSWORD_ATTEMPT_LIMIT_EXCEEDED = "wrong_password_attempt_limit_exceeded";
	public final static String PASSWORD_CHECK_BUSY = "password_check_busy";
	public final static String WRONG_REMOTE_PASSWORD = "wrong_remote_password";
	public final static String DIRECTORY_NOT_AVAILABLE = "directory_not_available";
	public final static String INVALID_JWT = "invalid_jwt";
	public final static String JWT_WITHOUT_KEY = "jwt_without_key";
	public final static String INVALID_OTP = "invalid_otp";
	public final static String OTP_NOT_CHECKED = "otp_not_checked";
	public final static String API_2FA_NOT_SUPPORTED = "api_2fa_not_supported";
	public final static String UNSUPPORTED_LOCALE = "unsupported_locale";
}
