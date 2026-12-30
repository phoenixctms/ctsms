package org.phoenixctms.ctsms.test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.regex.Pattern;

import jakarta.mail.Address;
import jakarta.mail.Message.RecipientType;
import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import org.phoenixctms.ctsms.util.EmailUtil;
import org.phoenixctms.ctsms.vo.MimeTypeVO;

public abstract class JobEmailSenderBase {

	protected final static String EMAIL_ENCODING = "UTF-8";
	protected final static String DEFAULT_EMAIL_ADDRESS_SEPARATOR = ";";
	protected final static Pattern emailAddressSeparatorRegexp = Pattern.compile(DEFAULT_EMAIL_ADDRESS_SEPARATOR + "|,| ");

	private class EmailAttachment {

		private byte[] data;
		private String mimeType;
		private String fileName;

		public EmailAttachment(byte[] data, String mimeType, String fileName) {
			super();
			this.data = data;
			this.mimeType = mimeType;
			this.fileName = fileName;
		}

		public byte[] getData() {
			return data;
		}

		public String getFileName() {
			return fileName;
		}

		public String getMimeType() {
			return mimeType;
		}
	}

	private ArrayList<EmailAttachment> attachments;

	public void reset() {
		attachments = new ArrayList<EmailAttachment>();
	}

	public void addEmailAttachment(byte[] data, MimeTypeVO contentType, String fileName) {
		addEmailAttachment(data, contentType.getMimeType(), fileName);
	}

	public void addEmailAttachment(byte[] data, String mimeType, String fileName) {
		attachments.add(new EmailAttachment(data, mimeType, fileName));
	}

	public void addEmailAttachment(File file, String mimeType, String fileName) throws IOException {
		attachments.add(new EmailAttachment(Files.readAllBytes(file.toPath()), mimeType, fileName));
	}

	protected abstract String getEmailEncoding();

	protected int prepareMultipart(MimeMessage mimeMessage, String text) throws Exception {
		Address[] to = mimeMessage.getRecipients(RecipientType.TO);
		int toCount = to != null ? to.length : 0;
		if (toCount > 0) {
			if (attachments.size() > 0) {
				Multipart multipart = new MimeMultipart();
				Iterator<EmailAttachment> it = attachments.iterator();
				MimeBodyPart messageBodyPart = new MimeBodyPart();
				messageBodyPart.setText(text, getEmailEncoding());
				multipart.addBodyPart(messageBodyPart);
				while (it.hasNext()) {
					EmailAttachment attachment = it.next();
					multipart.addBodyPart(EmailUtil.createAttachment(attachment.getData(), attachment.getMimeType(), attachment.getFileName()));
				}
				mimeMessage.setContent(multipart);
			}
		}
		return toCount;
	}
}