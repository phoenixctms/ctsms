// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import javax.activation.DataHandler;
import javax.mail.MessagingException;
import javax.mail.Part;
import javax.mail.internet.ContentDisposition;
import javax.mail.internet.ContentType;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.ParameterList;
import javax.mail.util.ByteArrayDataSource;

/**
 * Names in e-mail headers in UTF-8. JavaMail encodes them with the default charset of the JVM, if none is given. That is Cp1252 in
 * dbtool, where characters such as "\u0141" become "?".
 */
public final class EmailUtil {

	private static final String HEADER_CHARSET = StandardCharsets.UTF_8.name();
	private static final String CONTENT_TYPE_HEADER = "Content-Type";
	private static final String CONTENT_DISPOSITION_HEADER = "Content-Disposition";

	public static MimeBodyPart createAttachment(byte[] data, String mimeType, String fileName) throws MessagingException {
		MimeBodyPart result = new MimeBodyPart();
		result.setDataHandler(new DataHandler(new ByteArrayDataSource(data, mimeType)));
		ContentDisposition contentDisposition = new ContentDisposition(Part.ATTACHMENT);
		if (fileName != null) {
			ContentType contentType = new ContentType(mimeType);
			contentType.setParameterList(setParameter(contentType.getParameterList(), "name", fileName));
			result.setHeader(CONTENT_TYPE_HEADER, contentType.toString());
			contentDisposition.setParameterList(setParameter(null, "filename", fileName));
		}
		result.setHeader(CONTENT_DISPOSITION_HEADER, contentDisposition.toString());
		return result;
	}

	private static ParameterList setParameter(ParameterList parameters, String name, String value) {
		ParameterList result = parameters != null ? parameters : new ParameterList();
		result.set(name, value, HEADER_CHARSET);
		return result;
	}

	public static InternetAddress createAddress(String address, String personalName) throws UnsupportedEncodingException {
		return new InternetAddress(address, personalName, HEADER_CHARSET);
	}

	/**
	 * Parses an address list such as "Name &lt;address&gt;, address". The names are encoded, the parser leaves them as they are.
	 */
	public static InternetAddress[] parseAddresses(String addresses, boolean strict) throws MessagingException, UnsupportedEncodingException {
		InternetAddress[] result = InternetAddress.parse(addresses, strict);
		for (int i = 0; i < result.length; i++) {
			String personalName = result[i].getPersonal();
			if (personalName != null) {
				result[i].setPersonal(personalName, HEADER_CHARSET);
			}
		}
		return result;
	}

	private EmailUtil() {
	}
}
