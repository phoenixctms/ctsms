// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

import jakarta.activation.DataHandler;
import jakarta.mail.MessagingException;
import jakarta.mail.Part;
import jakarta.mail.internet.ContentDisposition;
import jakarta.mail.internet.ContentType;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.ParameterList;
import jakarta.mail.util.ByteArrayDataSource;

/**
 * Names in e-mail headers in UTF-8. JavaMail encodes them with the default charset of the JVM, if none is given. That is Cp1252 in
 * dbtool, where characters such as "\u0141" become "?".
 */
public final class EmailUtil {

	private static final String HEADER_CHARSET = StandardCharsets.UTF_8.name();
	private static final String CONTENT_TYPE_HEADER = "Content-Type";
	private static final String CONTENT_DISPOSITION_HEADER = "Content-Disposition";

	private static final String TEXT_PRIMARY_TYPE = "text";
	private static final String CHARSET_PARAMETER = "charset";

	/**
	 * The Content-Type header is always set here, so JavaMail adds no charset of its own (the default charset of the JVM) to text
	 * attachments. A text attachment without a charset in its MIME type is marked UTF-8 if its data is UTF-8, otherwise it gets no
	 * charset: uploaded files can have any encoding.
	 */
	public static MimeBodyPart createAttachment(byte[] data, String mimeType, String fileName) throws MessagingException {
		MimeBodyPart result = new MimeBodyPart();
		ContentType contentType = new ContentType(mimeType);
		if (TEXT_PRIMARY_TYPE.equalsIgnoreCase(contentType.getPrimaryType()) && contentType.getParameter(CHARSET_PARAMETER) == null && isUtf8(data)) {
			contentType.setParameter(CHARSET_PARAMETER, HEADER_CHARSET);
		}
		result.setDataHandler(new DataHandler(new ByteArrayDataSource(data, contentType.toString())));
		ContentDisposition contentDisposition = new ContentDisposition(Part.ATTACHMENT);
		if (fileName != null) {
			contentType.setParameterList(setParameter(contentType.getParameterList(), "name", fileName));
			contentDisposition.setParameterList(setParameter(null, "filename", fileName));
		}
		result.setHeader(CONTENT_TYPE_HEADER, contentType.toString());
		result.setHeader(CONTENT_DISPOSITION_HEADER, contentDisposition.toString());
		return result;
	}

	private static boolean isUtf8(byte[] data) {
		try {
			StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
					.decode(ByteBuffer.wrap(data));
			return true;
		} catch (CharacterCodingException e) {
			return false;
		}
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
