package org.phoenixctms.ctsms.security.otp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base32;
import org.apache.commons.codec.binary.Base64;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.PasswordDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.email.EmailSender;
import org.phoenixctms.ctsms.email.NotificationEmailSender;
import org.phoenixctms.ctsms.enumeration.OTPAuthenticatorType;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.PasswordInVO;

/**
 * One-time codes sent at each logon by e-mail (type EMAIL) or by SMS through the SMS gateway (type SMS, setting
 * sms_phone_to_email_format), to the contact details of the user's identity marked for notification.
 *
 * The password keeps the pending code only as an HMAC keyed with its OTP secret, together with a random token the
 * logon passes back and the time it was sent. A code is accepted once, within otp_code_validity_secs; a wrong code
 * uses it up as well. A new logon replaces the pending code.
 */
public class CodeAuthenticator extends OTPAuthenticator {

	private final static String TEMPLATE_ENCODING = "UTF-8";
	private static final String CODE_RANDOM_ALGORITHM = "SHA1PRNG";
	private static final String MAC_ALGORITHM = "HmacSHA256";
	private static final String HASH_INPUT_SEPARATOR = "|";
	private static final String OTP = "otp";
	private static final String OTP_VALIDITY_MINUTES = "otp_validity_minutes";
	private static final String USER_NAME = "user_name";
	private OTPAuthenticatorType type;
	private PasswordDao passwordDao;
	private NotificationEmailSender notificationEmailSender;

	protected CodeAuthenticator() {
		super();
	}

	private static String hashOtp(String otpSecret, String token, String otp) throws Exception {
		Mac mac = Mac.getInstance(MAC_ALGORITHM);
		mac.init(new SecretKeySpec(new Base32().decode(otpSecret), MAC_ALGORITHM));
		return Base64.encodeBase64String(mac.doFinal((token + HASH_INPUT_SEPARATOR + otp).getBytes(StandardCharsets.UTF_8)));
	}

	/**
	 * A random numeric code, also for the reset of a forgotten password.
	 */
	public static String createOtp() throws Exception {
		int length = Settings.getInt(SettingCodes.OTP_CODE_LENGTH, Bundle.SETTINGS, DefaultSettings.OTP_CODE_LENGTH);
		SecureRandom rand = SecureRandom.getInstance(CODE_RANDOM_ALGORITHM);
		StringBuilder otp = new StringBuilder(length);
		for (int i = 0; i < length; i++) {
			otp.append(rand.nextInt(10));
		}
		return otp.toString();
	}

	private static long getValiditySecs() {
		return Settings.getLong(SettingCodes.OTP_CODE_VALIDITY_SECS, Bundle.SETTINGS, DefaultSettings.OTP_CODE_VALIDITY_SECS);
	}

	private boolean isSms() {
		return OTPAuthenticatorType.SMS.equals(type);
	}

	@Override
	public void checkLogonLimitations(PasswordInVO password) throws ServiceException {
		if (isSms() && !EmailSender.isSmsEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_SMS_NOT_CONFIGURED);
		}
	}

	@Override
	public String sendOtp(Password password, String plainDepartmentPassword) throws Exception {
		User user = password.getUser();
		String otpSecret = CryptoUtil.decryptOtpSecret(password, CryptoUtil.getDepartmentPasswordKey(password.getUser().getDepartment(), plainDepartmentPassword));
		if (CommonUtil.isEmptyString(otpSecret)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_NOT_SENT, "no OTP secret");
		}
		if (isSms() && !EmailSender.isSmsEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_SMS_NOT_CONFIGURED);
		}
		String otp = createOtp();
		long validitySecs = getValiditySecs();
		Map messageParameters = CoreUtil.createEmptyTemplateModel();
		messageParameters.put(OTP, otp);
		messageParameters.put(OTP_VALIDITY_MINUTES, Long.toString((validitySecs + 59l) / 60l));
		messageParameters.put(USER_NAME, user.getName());
		String text = ServiceUtil.getVslFileMessage(velocityEngine, L10nUtil.getOTPMessageTemplate(Locales.USER, type.name()),
				createTemplateModel(messageParameters, null), TEMPLATE_ENCODING);
		String subject = isSms() ? null
				: L10nUtil.getMessage(Locales.USER, MessageCodes.OTP_EMAIL_SUBJECT, DefaultMessages.OTP_EMAIL_SUBJECT,
						Settings.getString(SettingCodes.APPLICATION_ABBREVIATION, Bundle.SETTINGS, null));
		int toCount;
		try {
			toCount = notificationEmailSender.sendText(user.getIdentity(), user.getDepartment().getId(), isSms(), subject, text);
		} catch (Exception e) {
			String error = e.getMessage();
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_NOT_SENT, CommonUtil.isEmptyString(error) ? e.getClass().getName() : error);
		}
		if (toCount == 0) {
			throw L10nUtil.initServiceException(isSms() ? ServiceExceptionCodes.OTP_NO_PHONE_CONTACT : ServiceExceptionCodes.OTP_NO_EMAIL_CONTACT, user.getName());
		}
		String token = CommonUtil.generateUUID();
		password.setOtpCodeToken(token);
		password.setOtpCodeHash(hashOtp(otpSecret, token, otp));
		password.setOtpCodeTimestamp(new Timestamp(System.currentTimeMillis()));
		passwordDao.update(password);
		return token;
	}

	@Override
	public boolean verifyOtp(Password password, String otpSecret, String otp, String otpToken) throws Exception {
		if (CommonUtil.isEmptyString(otpToken) || !otpToken.equals(password.getOtpCodeToken())) {
			return false; // not the pending code of this password (an older logon): leave the pending code alone
		}
		boolean valid = !CommonUtil.isEmptyString(otp) && !CommonUtil.isEmptyString(otpSecret) && password.getOtpCodeHash() != null
				&& password.getOtpCodeTimestamp() != null
				&& System.currentTimeMillis() <= password.getOtpCodeTimestamp().getTime() + getValiditySecs() * 1000l
				&& MessageDigest.isEqual(hashOtp(otpSecret, otpToken, otp.trim()).getBytes(StandardCharsets.US_ASCII),
						password.getOtpCodeHash().getBytes(StandardCharsets.US_ASCII));
		// one attempt per code: used up whether it was right or not
		password.setOtpCodeToken(null);
		password.setOtpCodeHash(null);
		password.setOtpCodeTimestamp(null);
		passwordDao.update(password);
		if (!valid) {
			passwordDao.commitAndResumeTransaction(); // the failed logon rolls back
		}
		return valid;
	}

	@Override
	protected OTPAuthenticatorType getType() {
		return type;
	}

	public void setNotificationEmailSender(NotificationEmailSender notificationEmailSender) {
		this.notificationEmailSender = notificationEmailSender;
	}

	public void setPasswordDao(PasswordDao passwordDao) {
		this.passwordDao = passwordDao;
	}

	public void setType(OTPAuthenticatorType type) {
		this.type = type;
	}
}
