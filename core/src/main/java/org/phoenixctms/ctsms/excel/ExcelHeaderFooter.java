package org.phoenixctms.ctsms.excel;

import org.apache.poi.ss.usermodel.HeaderFooter;

/**
 * The left, centre and right part of a page header or footer. Starts with the parts of the sheet (e.g. of a template).
 */
public class ExcelHeaderFooter {

	public static class Part {

		private final StringBuilder text;

		private Part(String text) {
			this.text = new StringBuilder(text != null ? text : "");
		}

		public Part append(String s) {
			if (s != null) {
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

		private void removeLast() {
			text.setLength(text.length() - 1);
			int ampersands = 0;
			while (ampersands < text.length() && text.charAt(text.length() - 1 - ampersands) == '&') {
				ampersands++;
			}
			if (ampersands % 2 != 0) { // do not leave half of a code or of an escaped &
				text.setLength(text.length() - 1);
			}
		}

		@Override
		public String toString() {
			return text.toString();
		}
	}

	private final static int MAX_LENGTH = 255; // excel reports a file with a longer header or footer as damaged
	private final static int PART_CODE_LENGTH = 2; // &L, &C, &R
	private final HeaderFooter headerFooter;
	private final Part left;
	private final Part centre;
	private final Part right;

	public ExcelHeaderFooter(HeaderFooter headerFooter) {
		this.headerFooter = headerFooter;
		left = new Part(headerFooter.getLeft());
		centre = new Part(headerFooter.getCenter());
		right = new Part(headerFooter.getRight());
	}

	public void apply() {
		while (left.length() + centre.length() + right.length() > MAX_LENGTH) {
			Part longest = left.length() >= right.length() ? left : right;
			(centre.length() > longest.length() ? centre : longest).removeLast();
		}
		headerFooter.setLeft(left.toString());
		headerFooter.setCenter(centre.toString());
		headerFooter.setRight(right.toString());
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
