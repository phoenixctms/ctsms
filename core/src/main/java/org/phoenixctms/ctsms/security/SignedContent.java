// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

import org.apache.commons.codec.binary.Hex;

/**
 * Names and values as a fixed text, for the digests and the text of a signature. The text must never change: a change
 * makes the existing signatures fail. It depends neither on Java serialization nor on the time zone (dates are local
 * date-time text, as they are stored).
 * <p>
 * Each value is a line {@code name=type length:text}, so no text can be taken for another line.
 */
final class SignedContent {

	// fixed patterns, no settings:
	private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS");
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd");
	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
	private final MessageDigest digest;
	// readable, only shown
	private final StringBuilder comment;
	private final String commentKeyValueSeparator;
	private final String commentLineSeparator;

	SignedContent() throws NoSuchAlgorithmException {
		this(null, null, null);
	}

	SignedContent(StringBuilder comment, String commentKeyValueSeparator, String commentLineSeparator) throws NoSuchAlgorithmException {
		digest = MessageDigest.getInstance("SHA-256");
		this.comment = comment;
		this.commentKeyValueSeparator = commentKeyValueSeparator;
		this.commentLineSeparator = commentLineSeparator;
	}

	static String line(String name, char type, String text) {
		// the length in UTF-16 units
		return text == null ? name + "=-\n" : name + "=" + type + text.length() + ":" + text + "\n";
	}

	private static LocalDateTime toLocalDateTime(Date date) {
		return new Timestamp(date.getTime()).toLocalDateTime();
	}

	static String toTimestampText(Date timestamp) {
		return timestamp != null ? TIMESTAMP_FORMAT.format(toLocalDateTime(timestamp)) : null;
	}

	static String toDateText(Date date) {
		return date != null ? DATE_FORMAT.format(toLocalDateTime(date)) : null;
	}

	static String toTimeText(Date time) {
		return time != null ? TIME_FORMAT.format(toLocalDateTime(time)) : null;
	}

	static String toHex(byte[] bytes) {
		return bytes != null ? Hex.encodeHexString(bytes) : null;
	}

	private SignedContent add(String name, char type, String text, Object shown) {
		digest.update(line(name, type, text).getBytes(StandardCharsets.UTF_8));
		if (comment != null) {
			if (comment.length() > 0) {
				comment.append(commentLineSeparator);
			}
			comment.append(name).append(commentKeyValueSeparator).append(shown);
		}
		return this;
	}

	SignedContent text(String name, String value) {
		return add(name, 's', value, value);
	}

	SignedContent number(String name, Number value) {
		if (value instanceof Double || value instanceof Float) {
			throw new IllegalArgumentException("decimal: " + name);
		}
		return add(name, 'n', value != null ? value.toString() : null, value);
	}

	/**
	 * Exact, and not the decimal text of the JDK, which is another one since JDK 19.
	 */
	SignedContent decimal(String name, Double value) {
		return add(name, 'f', value != null ? Double.toHexString(value) : null, value);
	}

	SignedContent bool(String name, Boolean value) {
		return add(name, 'b', value != null ? value.toString() : null, value);
	}

	/**
	 * The name of an enumeration literal.
	 */
	SignedContent literal(String name, Enum<?> value) {
		return add(name, 'e', value != null ? value.name() : null, value != null ? value.name() : null);
	}

	SignedContent timestamp(String name, Date value) {
		String text = toTimestampText(value);
		return add(name, 't', text, text);
	}

	/**
	 * A date-only value.
	 */
	SignedContent date(String name, Date value) {
		String text = toDateText(value);
		return add(name, 'd', text, text);
	}

	/**
	 * A time-only value.
	 */
	SignedContent time(String name, Date value) {
		String text = toTimeText(value);
		return add(name, 'c', text, text);
	}

	/**
	 * Binary data by its SHA-256.
	 */
	SignedContent data(String name, byte[] value) throws NoSuchAlgorithmException {
		String text = value != null ? toHex(MessageDigest.getInstance("SHA-256").digest(value)) : null;
		return add(name, 'h', text, text);
	}

	/**
	 * Ids in ascending order.
	 */
	SignedContent ids(String name, Collection<Long> ids) {
		ArrayList<Long> sorted = new ArrayList<Long>(ids);
		Collections.sort(sorted);
		StringBuilder text = new StringBuilder();
		Iterator<Long> it = sorted.iterator();
		while (it.hasNext()) {
			text.append(text.length() > 0 ? "," : "").append(it.next());
		}
		return add(name, 'i', text.toString(), text);
	}

	byte[] getDigest() {
		return digest.digest();
	}

	/**
	 * The records in the order of their ids.
	 */
	static <E> List<E> sort(Collection<E> entities, Function<E, Long> id) {
		ArrayList<E> result = new ArrayList<E>(entities);
		Collections.sort(result, Comparator.comparing(id));
		return result;
	}

	static <E> List<Long> getIds(Collection<E> entities, Function<E, Long> id) {
		ArrayList<Long> result = new ArrayList<Long>(entities.size());
		Iterator<E> it = entities.iterator();
		while (it.hasNext()) {
			result.add(id.apply(it.next()));
		}
		return result;
	}
}
