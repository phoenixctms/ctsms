package org.phoenixctms.ctsms.security.otp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base32;
import org.apache.commons.codec.binary.Base64;
import org.hibernate.LockMode;
import org.phoenixctms.ctsms.domain.MassMail;
import org.phoenixctms.ctsms.domain.MassMailDao;
import org.phoenixctms.ctsms.domain.MassMailRecipient;
import org.phoenixctms.ctsms.domain.MassMailRecipientDao;
import org.phoenixctms.ctsms.domain.Password;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.email.MassMailEmailSender;
import org.phoenixctms.ctsms.enumeration.OTPAuthenticatorType;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CheckIDUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.PasswordInVO;

/**
 * One-time codes sent by a mass mail of a one-time code mass mail type (e-mail, or SMS through the mass mail's
 * phone-to-email format) at each logon.
 *
 * Each sent code is a recipient row of the mass mail (user instead of proband). The row keeps the code only as an
 * HMAC keyed with the password's OTP secret (in its token column), and the row's beacon is the token the logon
 * passes back. A code is accepted once, within otp_mass_mail_validity_secs of sending; a wrong code uses it up
 * as well.
 */
public class MassMailAuthenticator extends OTPAuthenticator {

	private final static OTPAuthenticatorType TYPE = OTPAuthenticatorType.MASS_MAIL;
	public final static String BEAN_NAME = "massMailAuthenticator";
	private static final String CODE_RANDOM_ALGORITHM = "SHA1PRNG";
	private static final String MAC_ALGORITHM = "HmacSHA256";
	private static final String HASH_INPUT_SEPARATOR = "|";
	private MassMailDao massMailDao;
	private MassMailRecipientDao massMailRecipientDao;
	private MassMailEmailSender massMailEmailSender;

	protected MassMailAuthenticator() {
		super();
	}

	private static String hashOtp(String otpSecret, String beacon, String otp) throws Exception {
		Mac mac = Mac.getInstance(MAC_ALGORITHM);
		mac.init(new SecretKeySpec(new Base32().decode(otpSecret), MAC_ALGORITHM));
		return Base64.encodeBase64String(mac.doFinal((beacon + HASH_INPUT_SEPARATOR + otp).getBytes(StandardCharsets.UTF_8)));
	}

	private static String createOtp() throws Exception {
		int length = Settings.getInt(SettingCodes.OTP_MASS_MAIL_CODE_LENGTH, Bundle.SETTINGS, DefaultSettings.OTP_MASS_MAIL_CODE_LENGTH);
		SecureRandom rand = SecureRandom.getInstance(CODE_RANDOM_ALGORITHM);
		StringBuilder otp = new StringBuilder(length);
		for (int i = 0; i < length; i++) {
			otp.append(rand.nextInt(10));
		}
		return otp.toString();
	}

	private static long getValiditySecs() {
		return Settings.getLong(SettingCodes.OTP_MASS_MAIL_VALIDITY_SECS, Bundle.SETTINGS, DefaultSettings.OTP_MASS_MAIL_VALIDITY_SECS);
	}

	/**
	 * Whether the mass mail can send the one-time codes of the users of the department departmentId.
	 */
	public static boolean isOtpMassMail(MassMail massMail, Long departmentId) {
		return massMail != null && massMail.getType().isOtp() && !massMail.isDeferredDelete()
				&& (departmentId == null || departmentId.equals(massMail.getDepartment().getId()));
	}

	@Override
	public void checkLogonLimitations(PasswordInVO password, Long departmentId) throws ServiceException {
		Long massMailId = password.getOtpMassMailId();
		if (massMailId == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_MASS_MAIL_REQUIRED);
		}
		MassMail massMail = CheckIDUtil.checkMassMailId(massMailId, massMailDao, LockMode.PESSIMISTIC_WRITE); // serialize with mass mail updates (MassMailServiceImpl.checkOtpMassMailUnused)
		if (!isOtpMassMail(massMail, departmentId)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_MASS_MAIL_INVALID, massMail.getName());
		}
	}

	@Override
	public String sendOtp(Password password, String plainDepartmentPassword) throws Exception {
		User user = password.getUser();
		MassMail massMail = password.getOtpMassMail();
		if (massMail == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_MASS_MAIL_REQUIRED);
		}
		if (!isOtpMassMail(massMail, user.getDepartment().getId())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_MASS_MAIL_INVALID, massMail.getName());
		}
		String otpSecret = CryptoUtil.decryptOtpSecret(password, CryptoUtil.decryptPassword(password, plainDepartmentPassword));
		if (CommonUtil.isEmptyString(otpSecret)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_NOT_SENT, "no OTP secret");
		}
		String otp = createOtp();
		long validitySecs = getValiditySecs();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		MassMailRecipient recipient = MassMailRecipient.Factory.newInstance();
		recipient.setMassMail(massMail); // no massMail.addRecipients: would load all recipients of the mass mail
		recipient.setUser(user);
		recipient.setBeacon(CommonUtil.generateUUID());
		recipient.setToken(hashOtp(otpSecret, recipient.getBeacon(), otp));
		recipient.setCancelled(true); // never pending, even before it is sent
		recipient.setSent(false);
		recipient.setTimesProcessed(0l);
		recipient.setMimeMessageSize(0l);
		recipient.setRead(0l);
		recipient.setUnsubscribed(0l);
		recipient.setConfirmed(0l);
		CoreUtil.modifyVersion(recipient, now, user);
		recipient = massMailRecipientDao.create(recipient);
		String error = null;
		try {
			if (massMailEmailSender.sendOtp(massMail, recipient, otp, validitySecs) == 0) {
				error = L10nUtil.initServiceException(ServiceExceptionCodes.OTP_NO_CONTACT_DETAILS, user.getName()).getMessage();
			}
		} catch (Throwable t) {
			error = t.getMessage();
			if (CommonUtil.isEmptyString(error)) {
				error = t.getClass().getName();
			}
		}
		now = new Timestamp(System.currentTimeMillis());
		recipient.setTimesProcessed(1l);
		recipient.setProcessedTimestamp(now);
		recipient.setSent(error == null);
		recipient.setCancelled(error != null);
		recipient.setErrorMessage(error);
		CoreUtil.modifyVersion(recipient, recipient.getVersion(), now, user);
		massMailRecipientDao.update(recipient);
		if (error != null) {
			// keep the row (and the logon attempt) although the ServiceException rolls back the logon:
			massMailRecipientDao.commitAndResumeTransaction();
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OTP_NOT_SENT, error);
		}
		return recipient.getBeacon();
	}

	@Override
	public boolean verifyOtp(Password password, String otpSecret, String otp, String otpToken) throws Exception {
		if (CommonUtil.isEmptyString(otpToken) || CommonUtil.isEmptyString(otp) || CommonUtil.isEmptyString(otpSecret)) {
			return false;
		}
		MassMailRecipient recipient = massMailRecipientDao.searchUniqueBeacon(otpToken);
		if (recipient == null) {
			return false;
		}
		massMailRecipientDao.refresh(recipient, LockMode.PESSIMISTIC_WRITE);
		User user = password.getUser();
		if (!user.equals(recipient.getUser()) || !recipient.isSent() || recipient.getConfirmed() > 0l || recipient.getErrorMessage() != null
				|| recipient.getProcessedTimestamp() == null || recipient.getToken() == null) {
			return false;
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		boolean valid = now.getTime() <= recipient.getProcessedTimestamp().getTime() + getValiditySecs() * 1000l
				&& MessageDigest.isEqual(hashOtp(otpSecret, recipient.getBeacon(), otp.trim()).getBytes(StandardCharsets.US_ASCII),
						recipient.getToken().getBytes(StandardCharsets.US_ASCII));
		if (valid) {
			recipient.setConfirmed(1l);
			recipient.setConfirmedTimestamp(now);
		} else {
			// one attempt per code: a wrong or late code uses it up
			recipient.setErrorMessage(L10nUtil.initAuthenticationException(AuthenticationExceptionCodes.INVALID_OTP).getMessage());
		}
		CoreUtil.modifyVersion(recipient, recipient.getVersion(), now, user);
		massMailRecipientDao.update(recipient);
		return valid;
	}

	@Override
	protected OTPAuthenticatorType getType() {
		return TYPE;
	}

	public void setMassMailDao(MassMailDao massMailDao) {
		this.massMailDao = massMailDao;
	}

	public void setMassMailEmailSender(MassMailEmailSender massMailEmailSender) {
		this.massMailEmailSender = massMailEmailSender;
	}

	public void setMassMailRecipientDao(MassMailRecipientDao massMailRecipientDao) {
		this.massMailRecipientDao = massMailRecipientDao;
	}
}
