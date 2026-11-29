package org.phoenixctms.ctsms.web.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits a text into the SMS messages it is sent as, like SMS gateways do:
 * GSM-7 encoding if every character is in the GSM 03.38 basic or extension table
 * (extension characters take two septets), UCS-2 otherwise. A text that fits into one
 * SMS takes the single message length, a longer one is sent as concatenated messages
 * with the (shorter) multi message length each.
 */
public class SmsSegments {

	public static class Segment {

		private int index;
		private int length;
		private int capacity;

		private Segment(int index, int capacity) {
			this.index = index;
			this.capacity = capacity;
			this.length = 0;
		}

		public int getCapacity() {
			return capacity;
		}

		public int getIndex() {
			return index;
		}

		public int getLength() {
			return length;
		}

		public int getProgressValue() {
			return capacity > 0 ? Math.min(100, Math.round(100.0f * length / capacity)) : 0;
		}
	}

	public final static String GSM_7 = "GSM-7";
	public final static String UCS_2 = "UCS-2";
	private final static String GSM_7_BASIC_CHARACTERS = "@\u00A3$\u00A5\u00E8\u00E9\u00F9\u00EC\u00F2\u00C7\n\u00D8\u00F8\r\u00C5\u00E5"
			+ "\u0394_\u03A6\u0393\u039B\u03A9\u03A0\u03A8\u03A3\u0398\u039E\u00C6\u00E6\u00DF\u00C9"
			+ " !\"#\u00A4%&'()*+,-./0123456789:;<=>?"
			+ "\u00A1ABCDEFGHIJKLMNOPQRSTUVWXYZ\u00C4\u00D6\u00D1\u00DC\u00A7"
			+ "\u00BFabcdefghijklmnopqrstuvwxyz\u00E4\u00F6\u00F1\u00FC\u00E0";
	private final static String GSM_7_EXTENSION_CHARACTERS = "\f^{}\\[~]|\u20AC";

	private static boolean isGsm7(String text) {
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (GSM_7_BASIC_CHARACTERS.indexOf(c) < 0 && GSM_7_EXTENSION_CHARACTERS.indexOf(c) < 0) {
				return false;
			}
		}
		return true;
	}

	private String encoding;
	private int length;
	private ArrayList<Segment> segments;
	private Integer maxCount;

	public SmsSegments(String text, int gsm7SingleLength, int gsm7MultiLength, int ucs2SingleLength, int ucs2MultiLength, Integer maxCount) {
		if (text == null) {
			text = "";
		}
		this.maxCount = maxCount;
		segments = new ArrayList<Segment>();
		boolean gsm7 = isGsm7(text);
		encoding = gsm7 ? GSM_7 : UCS_2;
		// units per character: septets for GSM-7, UTF-16 code units for UCS-2
		int[] units = new int[text.length()];
		length = 0;
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			units[i] = (gsm7 && GSM_7_EXTENSION_CHARACTERS.indexOf(c) >= 0) ? 2 : 1;
			length += units[i];
		}
		if (length > 0) {
			int singleLength = gsm7 ? gsm7SingleLength : ucs2SingleLength;
			if (length <= singleLength) {
				Segment segment = new Segment(1, singleLength);
				segment.length = length;
				segments.add(segment);
			} else {
				int multiLength = Math.max(2, gsm7 ? gsm7MultiLength : ucs2MultiLength);
				Segment segment = new Segment(1, multiLength);
				segments.add(segment);
				for (int i = 0; i < text.length(); i++) {
					// an escaped extension character or a surrogate pair is never split over two messages:
					int needed = units[i];
					if (!gsm7 && Character.isHighSurrogate(text.charAt(i)) && i + 1 < text.length() && Character.isLowSurrogate(text.charAt(i + 1))) {
						needed = 2;
					}
					if (segment.length + needed > multiLength) {
						segment = new Segment(segments.size() + 1, multiLength);
						segments.add(segment);
					}
					segment.length += needed;
					if (needed == 2 && !gsm7) {
						i++;
					}
				}
			}
		}
	}

	public int getCount() {
		return segments.size();
	}

	public String getEncoding() {
		return encoding;
	}

	public int getLength() {
		return length;
	}

	public Integer getMaxCount() {
		return maxCount;
	}

	public List<Segment> getSegments() {
		return segments;
	}

	public boolean isExceeded() {
		return maxCount != null && segments.size() > maxCount;
	}
}
