package org.phoenixctms.ctsms.email;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

import jakarta.mail.internet.MimeMessage;

import org.phoenixctms.ctsms.domain.ContactDetailType;
import org.phoenixctms.ctsms.domain.Notification;
import org.phoenixctms.ctsms.domain.Staff;
import org.phoenixctms.ctsms.domain.StaffContactDetailValue;
import org.phoenixctms.ctsms.domain.StaffDao;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.EmailAttachmentVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.springframework.mail.javamail.MimeMessageHelper;

public class NotificationEmailSender extends EmailSender<Notification, Staff> {

	private final static boolean HTML = false;
	private StaffDao staffDao;

	@Override
	protected void addAttachments(Notification notification, Staff recipient, ArrayList<EmailAttachmentVO> attachments) throws Exception {
	}

	@Override
	protected boolean isHtml(Notification notification) {
		return HTML;
	}

	@Override
	protected MimeMessage loadMessage(Notification entity, Staff recipient, Date now) throws Exception {
		return null;
	}

	@Override
	protected void prepareMessage(MimeMessage mimeMessage, Notification notification, Staff recipient, StringBuilder text, Date now) throws Exception {
		if (!Settings.getBoolean(SettingCodes.EMAIL_NOTIFICATIONS_ENABLED, Bundle.SETTINGS, DefaultSettings.EMAIL_NOTIFICATIONS_ENABLED)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.EMAIL_NOTIFICATIONS_DISABLED);
		}
		MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, false, getEncoding());
		String subject = notification.getSubject();
		if (!CommonUtil.isEmptyString(subject)) {
			mimeMessageHelper.setSubject(subject);
			//		} else {
			//			throw L10nUtil.initServiceException(ServiceExceptionCodes.EMAIL_EMPTY_SUBJECT);
		}
		String message = notification.getMessage();
		if (!CommonUtil.isEmptyString(message)) {
			mimeMessageHelper.setText(message, isHtml(notification));
			text.append(message);
		} else {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.EMAIL_EMPTY_MESSAGE);
		}
		// the sender of the department of the notification:
		Long departmentId = notification.getDepartment() != null ? notification.getDepartment().getId() : null;
		mimeMessageHelper.setFrom(Settings.getEmailNotificationFromAddress(departmentId), Settings.getEmailNotificationFromName(departmentId));
		StaffOutVO recipientVO = staffDao.toStaffOutVO(recipient);
		Iterator<StaffContactDetailValue> contactsIt = recipient.getContactDetailValues().iterator();
		while (contactsIt.hasNext()) {
			StaffContactDetailValue contact = contactsIt.next();
			ContactDetailType contactType;
			if (!contact.isNa() && contact.isNotify() && (contactType = contact.getType()).isEmail()) {
				mimeMessageHelper.addTo(contact.getValue(),
						MessageFormat.format(EMAIL_TO_PERSONAL_NAME, recipientVO.getName(), L10nUtil.getContactDetailTypeName(Locales.NOTIFICATION, contactType.getNameL10nKey())));
			}
		}
	}

	/**
	 * Sends a plain text right away, without the queue and without storing it: to the e-mail addresses of the staff
	 * marked for notification, or (sms) to the SMS gateway addresses of its phone numbers marked for notification.
	 * The senders are those of the department of the receiving user (or staff), if it has senders of its own.
	 *
	 * @return the number of "to" addresses (0: none, nothing sent)
	 */
	public int sendText(Staff staff, Long departmentId, boolean sms, String subject, String text) throws Exception {
		ArrayList<String> to = getNotifyAddresses(staff, sms);
		if (to.size() == 0) {
			return 0;
		}
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, false, getEncoding());
		String smsFromAddress = sms ? Settings.getSmsFromAddress(departmentId) : null;
		if (smsFromAddress != null) {
			mimeMessageHelper.setFrom(smsFromAddress); // the sender the SMS gateway accepts
		} else {
			mimeMessageHelper.setFrom(Settings.getEmailNotificationFromAddress(departmentId), Settings.getEmailNotificationFromName(departmentId));
		}
		String smsReplyToAddress = sms ? Settings.getSmsReplyToAddress(departmentId) : null;
		if (smsReplyToAddress != null) {
			mimeMessageHelper.setReplyTo(smsReplyToAddress);
		}
		if (!CommonUtil.isEmptyString(subject)) {
			mimeMessageHelper.setSubject(subject);
		}
		mimeMessageHelper.setText(text, false);
		Iterator<String> toIt = to.iterator();
		while (toIt.hasNext()) {
			mimeMessageHelper.addTo(toIt.next());
		}
		return send(mimeMessage);
	}

	/**
	 * Sends the SMS text of a notification (of a notification type with an SMS template) to the phone numbers of the
	 * recipient marked for notification, if an SMS gateway is configured.
	 *
	 * @return the number of SMS gateway addresses (0: none, nothing sent)
	 */
	public int sendSms(Notification notification, Staff recipient) throws Exception {
		if (CommonUtil.isEmptyString(notification.getSmsMessage()) || !isSmsEnabled()) {
			return 0;
		}
		if (!Settings.getBoolean(SettingCodes.EMAIL_NOTIFICATIONS_ENABLED, Bundle.SETTINGS, DefaultSettings.EMAIL_NOTIFICATIONS_ENABLED)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.EMAIL_NOTIFICATIONS_DISABLED);
		}
		return sendText(recipient, recipient.getDepartment() != null ? recipient.getDepartment().getId() : null, true, null, notification.getSmsMessage());
	}

	public void setStaffDao(StaffDao staffDao) {
		this.staffDao = staffDao;
	}

	@Override
	protected void storeMessage(MimeMessage mimeMessage, Notification entity, Staff recipient, Date now) throws Exception {
	}
}
