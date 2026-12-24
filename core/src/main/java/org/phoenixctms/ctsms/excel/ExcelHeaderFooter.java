package org.phoenixctms.ctsms.excel;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.poi.ss.usermodel.Header;
import org.apache.poi.ss.usermodel.HeaderFooter;
import org.apache.poi.xssf.usermodel.extensions.XSSFHeaderFooter;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTHeaderFooter;

/**
 * The left, centre and right part of a page header or footer. Starts with the parts of the sheet (e.g. of a template).
 */
public class ExcelHeaderFooter {

	public static class Part {

		private final StringBuilder text = new StringBuilder();

		public Part append(String s) {
			if (s != null) {
				if (s.length() > 0 && Character.isDigit(s.charAt(0)) && FONT_SIZE_AT_END.matcher(text).find()) {
					text.append(" "); // the digit would belong to the font size
				}
				text.append(s.replace("&", "&&")); // a single & starts a format code
			}
			return this;
		}

		public Part appendPageNumber() {
			text.append(org.apache.poi.hssf.usermodel.HeaderFooter.page());
			return this;
		}

		public Part appendTotalPages() {
			text.append(org.apache.poi.hssf.usermodel.HeaderFooter.numPages());
			return this;
		}

		public void clear() {
			text.setLength(0);
		}

		private int length() {
			return text.length() > 0 ? text.length() + PART_CODE_LENGTH : 0;
		}

		private void clip(int maxLength) {
			int length = 0;
			Matcher token = TOKEN.matcher(text);
			while (token.find() && token.end() <= maxLength) {
				length = token.end();
			}
			text.setLength(length);
		}

		private String toString(String partCode) {
			return text.length() > 0 ? partCode + text : "";
		}
	}

	private final static int MAX_LENGTH = 255; // excel reports a file with a longer header or footer as damaged
	// a font, colour or font size code, any other code or an escaped &, a character:
	private final static Pattern TOKEN = Pattern.compile("&\"[^\"]*\"|&K(?:[0-9A-Fa-f]{6}|[0-9]{2}[+-][0-9]{3})|&[0-9]{1,3}|&.|.", Pattern.DOTALL);
	private final static Pattern FONT_SIZE_AT_END = Pattern.compile("(?<!&)(?:&&)*&[0-9]{1,3}$");
	private final static int PART_CODE_LENGTH = 2; // &L, &C, &R
	private final HeaderFooter headerFooter;
	private final Part left = new Part();
	private final Part centre = new Part();
	private final Part right = new Part();

	public ExcelHeaderFooter(HeaderFooter headerFooter) {
		this.headerFooter = headerFooter;
		// not by the getters of poi: they take the &C of an escaped &&C as the centre part
		CTHeaderFooter xml = ((XSSFHeaderFooter) headerFooter).getHeaderFooter();
		String text = headerFooter instanceof Header ? xml.getOddHeader() : xml.getOddFooter();
		Part part = centre; // of a text without a part code
		Matcher token = TOKEN.matcher(text != null ? text : "");
		while (token.find()) {
			switch (token.group()) {
				case "&L":
					part = left;
					break;
				case "&C":
					part = centre;
					break;
				case "&R":
					part = right;
					break;
				default:
					part.text.append(token.group());
					break;
			}
		}
	}

	public void apply() {
		if (left.length() + centre.length() + right.length() > MAX_LENGTH) { // the longest parts are cut to the same length
			int maxLength = MAX_LENGTH;
			while (Math.min(left.length(), maxLength) + Math.min(centre.length(), maxLength) + Math.min(right.length(), maxLength) > MAX_LENGTH) {
				maxLength--;
			}
			left.clip(maxLength - PART_CODE_LENGTH);
			centre.clip(maxLength - PART_CODE_LENGTH);
			right.clip(maxLength - PART_CODE_LENGTH);
		}
		// at once: the setters of poi read the parts written before again, and take the &C of an escaped &&C as the centre part
		String text = left.toString("&L") + centre.toString("&C") + right.toString("&R");
		CTHeaderFooter xml = ((XSSFHeaderFooter) headerFooter).getHeaderFooter();
		if (headerFooter instanceof Header) {
			xml.setOddHeader(text);
		} else {
			xml.setOddFooter(text);
		}
	}

	public Part getCentre() {
		return centre;
	}

	public Part getLeft() {
		return left;
	}

	public Part getRight() {
		return right;
	}
}
