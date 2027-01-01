package org.phoenixctms.ctsms.security.otp;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.commons.codec.binary.Base32;
import org.apache.velocity.app.VelocityEngine;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.enumeration.OTPAuthenticatorType;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.KeyValueString;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.PasswordInVO;

public abstract class OTPAuthenticator {

	private final static String TEMPLATE_ENCODING = "UTF-8";
	protected VelocityEngine velocityEngine;

	private static final String SECRET_RANDOM_ALGORITHM = "SHA1PRNG";
	private static final int SECRET_LENGTH = 20;
	private static final Pattern CODE_PATTERN_REGEXP = Pattern.compile("^[0-9\\s]{1,16}$");
	private static final String EMAIL_CODE_AUTHENTICATOR_BEAN_NAME = "emailCodeAuthenticator";
	private static final String SMS_CODE_AUTHENTICATOR_BEAN_NAME = "smsCodeAuthenticator";

	/**
	 * A new random secret (Base32) for the password, stored encrypted with it.
	 */
	public String createOtpSecret() throws Exception {
		// 128 bits at least. we dont use scratch codes.
		SecureRandom rand = SecureRandom.getInstance(SECRET_RANDOM_ALGORITHM);
		byte[] secret = new byte[SECRET_LENGTH];
		rand.nextBytes(secret);
		Base32 codec = new Base32();
		return codec.encodeToString(secret);
	}

	/**
	 * Whether the text looks like a one-time code: digits only, in groups or not.
	 */
	public static boolean isCode(String otp) {
		return otp != null && CODE_PATTERN_REGEXP.matcher(otp).matches();
	}

	/**
	 * Checks the code entered at a logon.
	 *
	 * @param otpToken what {@link #sendOtp(Password, String)} returned for this logon, if anything
	 */
	public abstract boolean verifyOtp(Password password, String otpSecret, String otp, String otpToken) throws Exception;

	/**
	 * Sends a one-time code at a logon, if the authenticator sends codes.
	 *
	 * @return a token the logon passes back to {@link #verifyOtp(Password, String, String, String)}, or null
	 */
	public String sendOtp(Password password, String plainDepartmentPassword) throws Exception {
		return null;
	}

	/**
	 * Whether the user has to register the secret (e.g. in an authenticator app) before the first logon.
	 */
	public boolean hasOtpRegistrationInfo() {
		return false;
	}

	public String getOtpRegistrationInfo(Password password, String plainDepartmentPassword) throws Exception {
		return null;
	}

	public final static OTPAuthenticator getInstance(OTPAuthenticatorType type) {
		switch (type) {
			case TOTP:
				return (OTPAuthenticator) CoreUtil.getApplicationContext().getBean(TotpAuthenticator.BEAN_NAME);
			case EMAIL:
				return (OTPAuthenticator) CoreUtil.getApplicationContext().getBean(EMAIL_CODE_AUTHENTICATOR_BEAN_NAME);
			case SMS:
				return (OTPAuthenticator) CoreUtil.getApplicationContext().getBean(SMS_CODE_AUTHENTICATOR_BEAN_NAME);
			default:
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_OTP_AUTHENTICATOR_TYPE, DefaultMessages.UNSUPPORTED_OTP_AUTHENTICATOR_TYPE, type));
		}
	}

	public void setVelocityEngine(VelocityEngine velocityEngine) {
		this.velocityEngine = velocityEngine;
	}

	protected String getOtpPRegistrationInfoMessage(Map messageParameters) throws Exception {
		return ServiceUtil.getVslFileMessage(velocityEngine, L10nUtil.getOTPRegistrationInfoMessageTemplate(Locales.USER, getType().name()),
				messageParameters, TEMPLATE_ENCODING);
	}

	protected abstract OTPAuthenticatorType getType();

	protected Map createTemplateModel(Map messageParameters, Object vo) throws Exception {
		Map model = CoreUtil.createEmptyTemplateModel();
		if (vo != null) {
			boolean enumerateEntities = Settings.getBoolean(SettingCodes.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_ENUMERATE_ENTITIES, Bundle.SETTINGS,
					DefaultSettings.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_ENUMERATE_ENTITIES);
			boolean excludeEncryptedFields = Settings.getBoolean(SettingCodes.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_OMIT_ENCRYPTED_FIELDS, Bundle.SETTINGS,
					DefaultSettings.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_OMIT_ENCRYPTED_FIELDS);
			String datetimePattern = Settings.getString(SettingCodes.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_DATETIME_PATTERN, Bundle.SETTINGS,
					DefaultSettings.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_DATETIME_PATTERN);
			String datePattern = Settings.getString(SettingCodes.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_DATE_PATTERN, Bundle.SETTINGS,
					DefaultSettings.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_DATE_PATTERN);
			String timePattern = Settings.getString(SettingCodes.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_TIME_PATTERN, Bundle.SETTINGS,
					DefaultSettings.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_TIME_PATTERN);
			Iterator<KeyValueString> voFieldIt = KeyValueString
					.getKeyValuePairs(
							vo.getClass(),
							Settings.getInt(SettingCodes.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_VO_DEPTH, Bundle.SETTINGS,
									DefaultSettings.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_VO_DEPTH),
							excludeEncryptedFields,
							null,
							enumerateEntities,
							Settings.getBoolean(SettingCodes.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_ENUMERATE_REFERENCES, Bundle.SETTINGS,
									DefaultSettings.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_ENUMERATE_REFERENCES),
							Settings.getBoolean(SettingCodes.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_ENUMERATE_COLLECTIONS, Bundle.SETTINGS,
									DefaultSettings.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_ENUMERATE_COLLECTIONS),
							Settings.getBoolean(SettingCodes.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_ENUMERATE_MAPS, Bundle.SETTINGS,
									DefaultSettings.OTP_REGISTRATION_INFO_TEMPLATE_MODEL_ENUMERATE_MAPS),
							OTPRegistrationInfoMessageTemplateParameters.TEMPLATE_MODEL_FIELD_NAME_ASSOCIATION_PATH_SEPARATOR,
							OTPRegistrationInfoMessageTemplateParameters.TEMPLATE_MODEL_LOWER_CASE_FIELD_NAMES)
					.iterator();
			while (voFieldIt.hasNext()) {
				KeyValueString keyValuePair = voFieldIt.next();
				Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(vo).iterator();
				while (indexesKeysIt.hasNext()) {
					ArrayList<Object> indexesKeys = indexesKeysIt.next();
					messageParameters.put(keyValuePair.getKey(indexesKeys),
							keyValuePair.getValue(Locales.USER, vo, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
									excludeEncryptedFields));
				}
			}
			//messageParameters.put(OTPRegistrationInfoMessageTemplateParameters.PASSWORD, passwordVO);
		}
		//		model.put(
		//				NotificationMessageTemplateParameters.GENERATED_ON,
		//				Settings.getSimpleDateFormat(SettingCodes.NOTIFICATION_TEMPLATE_MODEL_DATETIME_PATTERN, Bundle.SETTINGS,
		//						DefaultSettings.NOTIFICATION_TEMPLATE_MODEL_DATETIME_PATTERN, Locales.NOTIFICATION).format(today));
		model.put(OTPRegistrationInfoMessageTemplateParameters.APPLICATION_ABBREVIATION,
				Settings.getString(SettingCodes.APPLICATION_ABBREVIATION, Bundle.SETTINGS, null));
		model.put(
				OTPRegistrationInfoMessageTemplateParameters.INSTANCE_NAME, Settings.getInstanceName());
		model.put(
				OTPRegistrationInfoMessageTemplateParameters.HTTP_BASE_URL, Settings.getHttpBaseUrl());
		//model.put(
		//		OTPRegistrationInfoMessageTemplateParameters.HTTP_DOMAIN_NAME, Settings.getHttpDomainName());
		model.put(OTPRegistrationInfoMessageTemplateParameters.TEMPLATE_ENCODING, TEMPLATE_ENCODING);
		model.put(OTPRegistrationInfoMessageTemplateParameters.STRING_UTILS, ServiceUtil.VELOCITY_STRING_UTILS);
		if (messageParameters != null && messageParameters.size() > 0) {
			model.putAll(messageParameters);
		}
		return model;
	}

	/**
	 * Checks the 2FA settings of a new password.
	 */
	public void checkLogonLimitations(PasswordInVO password) throws ServiceException {
	}
}
