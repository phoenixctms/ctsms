package org.phoenixctms.ctsms.email;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.mail.Address;
import javax.mail.Multipart;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

import org.phoenixctms.ctsms.domain.ContactDetailType;
import org.phoenixctms.ctsms.domain.Staff;
import org.phoenixctms.ctsms.domain.StaffContactDetailValue;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.EmailAttachmentVO;
import org.springframework.mail.javamail.JavaMailSender;

public abstract class EmailSender<ENTITY, RECIPIENT> {

	protected final static String EMAIL_TO_PERSONAL_NAME = "{0} ({1})";
	private final static String EMAIL_ENCODING = "UTF-8";
	private static final String HTML_CONTENT_SUBTYPE = "html";
	private static final String PLAIN_CONTENT_SUBTYPE = "plain";
	protected JavaMailSender mailSender;

	private final static String PHONE_NUMBER_SEPARATORS_REGEXP = "[\\s\\-/().]";

	/**
	 * The e-mail address format of phone numbers of the SMS gateway (setting sms_phone_to_email_format, {0}: the
	 * number), or null if no SMS gateway is configured.
	 */
	public static String getSmsPhoneToEmailFormat() {
		String format = Settings.getString(SettingCodes.SMS_PHONE_TO_EMAIL_FORMAT, Bundle.SETTINGS, null);
		return CommonUtil.isEmptyString(format) ? null : format.trim();
	}

	public static boolean isSmsEnabled() {
		return getSmsPhoneToEmailFormat() != null;
	}

	/**
	 * The e-mail addresses (sms: the SMS gateway addresses of the phone numbers) of the contact details of the staff
	 * marked for notification.
	 */
	public static ArrayList<String> getNotifyAddresses(Staff staff, boolean sms) {
		ArrayList<String> result = new ArrayList<String>();
		String smsFormat = sms ? getSmsPhoneToEmailFormat() : null;
		if (staff == null || (sms && smsFormat == null)) {
			return result;
		}
		Iterator<StaffContactDetailValue> contactsIt = staff.getContactDetailValues().iterator();
		while (contactsIt.hasNext()) {
			StaffContactDetailValue contact = contactsIt.next();
			ContactDetailType contactType = contact.getType();
			if (contact.isNa() || !contact.isNotify() || CommonUtil.isEmptyString(contact.getValue())) {
				continue;
			}
			if (sms && contactType.isPhone()) {
				String number = contact.getValue().replaceAll(PHONE_NUMBER_SEPARATORS_REGEXP, "");
				if (number.length() > 0) {
					result.add(MessageFormat.format(smsFormat, number));
				}
			} else if (!sms && contactType.isEmail()) {
				result.add(contact.getValue().trim());
			}
		}
		return result;
	}

	protected abstract void addAttachments(ENTITY entity, RECIPIENT recipient, ArrayList<EmailAttachmentVO> attachments) throws Exception;

	private final MimeMessage createMessage(ENTITY entity, RECIPIENT recipient) throws Exception {
		Date now = new Date();
		MimeMessage mimeMessage = loadMessage(entity, recipient, now);
		if (mimeMessage != null) {
			return mimeMessage;
		} else {
			mimeMessage = mailSender.createMimeMessage();
			StringBuilder text = new StringBuilder();
			prepareMessage(mimeMessage, entity, recipient, text, now);
			if (getToCount(mimeMessage) > 0) {
				ArrayList<EmailAttachmentVO> attachments = new ArrayList<EmailAttachmentVO>();
				addAttachments(entity, recipient, attachments);
				if (attachments.size() > 0) {
					Multipart multipart = new MimeMultipart();
					Iterator<EmailAttachmentVO> it = attachments.iterator();
					MimeBodyPart messageBodyPart = new MimeBodyPart();
					messageBodyPart.setText(text.toString(), getEncoding(), isHtml(entity) ? HTML_CONTENT_SUBTYPE : PLAIN_CONTENT_SUBTYPE);
					multipart.addBodyPart(messageBodyPart);
					while (it.hasNext()) {
						EmailAttachmentVO attachment = it.next();
						messageBodyPart = new MimeBodyPart();
						DataSource source = new ByteArrayDataSource(attachment.getDatas(), attachment.getContentType().getMimeType());
						messageBodyPart.setDataHandler(new DataHandler(source));
						messageBodyPart.setFileName(attachment.getFileName());
						multipart.addBodyPart(messageBodyPart);
					}
					mimeMessage.setContent(multipart);
				}
				storeMessage(mimeMessage, entity, recipient, now);
			}
			return mimeMessage;
		}
	}

	protected String getEncoding() {
		String encoding = null;
		try {
			encoding = ((org.springframework.mail.javamail.JavaMailSenderImpl) mailSender).getDefaultEncoding();
		} catch (Exception e) {
		}
		if (CommonUtil.isEmptyString(encoding)) {
			encoding = EMAIL_ENCODING;
		}
		return encoding;
	}

	public JavaMailSender getMailSender() {
		return mailSender;
	}

	public final int getToCount(MimeMessage mimeMessage) throws Exception {
		if (mimeMessage != null) {
			Address[] to = mimeMessage.getRecipients(javax.mail.Message.RecipientType.TO);
			if (to != null) {
				return to.length;
			}
		}
		return 0;
	}

	protected abstract boolean isHtml(ENTITY entity);

	protected abstract MimeMessage loadMessage(ENTITY entity, RECIPIENT recipient, Date now) throws Exception;

	public final MimeMessage prepare(ENTITY entity, RECIPIENT recipient) throws Exception {
		return createMessage(entity, recipient);
	}

	public final int prepareAndSend(ENTITY entity, RECIPIENT recipient) throws Exception {
		return send(prepare(entity, recipient));
	}

	protected abstract void prepareMessage(MimeMessage mimeMessage, ENTITY entity, RECIPIENT recipient, StringBuilder text, Date now) throws Exception;

	public final int send(MimeMessage mimeMessage) throws Exception {
		int toCount = getToCount(mimeMessage);
		if (toCount > 0) {
			mailSender.send(mimeMessage);
		}
		return toCount;
	}

	public void setMailSender(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	protected abstract void storeMessage(MimeMessage mimeMessage, ENTITY entity, RECIPIENT recipient, Date now) throws Exception;
}
