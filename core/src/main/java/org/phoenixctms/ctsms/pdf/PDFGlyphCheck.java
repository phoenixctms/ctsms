package org.phoenixctms.ctsms.pdf;

import java.io.File;
import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Checks texts of input fields (titles, comments, selection values, localization texts) against the fonts of the PDFs that
 * print them: eCRF, eCRF specification, inquiry and proband list attribute PDFs. A character none of these fonts has a
 * glyph for prints as a placeholder (□) in them, so setup imports and the localization editor report it when the text comes
 * in, not only when a PDF is rendered.
 */
public final class PDFGlyphCheck {

	private final static Logger logger = LoggerFactory.getLogger(PDFGlyphCheck.class);

	/**
	 * A character that a PDF font cannot print, with the fonts that lack it and the texts that contain it.
	 */
	public static class MissingGlyph {

		private final int codePoint;
		private final LinkedHashSet<String> fonts = new LinkedHashSet<String>();
		private final LinkedHashSet<String> texts = new LinkedHashSet<String>();

		private MissingGlyph(int codePoint) {
			this.codePoint = codePoint;
		}

		public int getCodePoint() {
			return codePoint;
		}

		/**
		 * The character with its code point, e.g. "ქ (U+10E5)".
		 */
		public String getCharacter() {
			return new String(Character.toChars(codePoint)) + " (" + String.format("U+%04X", codePoint) + ")";
		}

		public Collection<String> getFonts() {
			return fonts;
		}

		public Collection<String> getTexts() {
			return texts;
		}

		/**
		 * The character and the texts that contain it, e.g. "ქ (U+10E5): pu.text.title, pu.area.title", for a message in the UI.
		 */
		public String getCharacterTexts() {
			return getCharacter() + ": " + join(texts, MAX_LISTED);
		}

		/**
		 * One line for a job output, e.g. "ქ (U+10E5): no glyph in PDF font Helvetica, Helvetica-Bold - in pu.text.title (ka), ...".
		 */
		@Override
		public String toString() {
			return getCharacter() + ": no glyph in PDF font " + join(fonts, MAX_LISTED) + ", prints as " + PDFFonts.MISSING_GLYPH_PLACEHOLDER + " - in "
					+ join(texts, MAX_LISTED);
		}
	}

	private final static int MAX_LISTED = 5;
	// the PDFs that print input field texts, with the font settings their painters load (see loadFonts of each painter):
	private final static LinkedHashMap<Bundle, String[]> PDF_FONT_SETTINGS = new LinkedHashMap<Bundle, String[]>();
	static {
		PDF_FONT_SETTINGS.put(Bundle.ECRF_PDF, new String[] { EcrfPDFSettingCodes.FONT_A, EcrfPDFSettingCodes.FONT_B, EcrfPDFSettingCodes.FONT_C,
				EcrfPDFSettingCodes.FONT_D });
		PDF_FONT_SETTINGS.put(Bundle.ECRF_SPECIFICATION_PDF, new String[] { CVPDFSettingCodes.FONT_A, CVPDFSettingCodes.FONT_B, CVPDFSettingCodes.FONT_C });
		PDF_FONT_SETTINGS.put(Bundle.INQUIRIES_PDF, new String[] { InquiriesPDFSettingCodes.FONT_A, InquiriesPDFSettingCodes.FONT_B,
				InquiriesPDFSettingCodes.FONT_C, InquiriesPDFSettingCodes.FONT_D });
		PDF_FONT_SETTINGS.put(Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, new String[] { ProbandListEntryTagsPDFSettingCodes.FONT_A,
				ProbandListEntryTagsPDFSettingCodes.FONT_B, ProbandListEntryTagsPDFSettingCodes.FONT_C, ProbandListEntryTagsPDFSettingCodes.FONT_D });
	}

	/**
	 * The characters of the texts that a font of the input field PDFs cannot print, in the order of their first occurrence.
	 *
	 * @param texts
	 *            the texts by a name that tells where they are, e.g. "pu.text.title (cs)" or "eCRF field row 12 title"
	 * @return nothing if the fonts cannot be loaded (logged): the check is a hint and must not fail a save or an import
	 */
	public static Collection<MissingGlyph> check(Map<String, String> texts) {
		LinkedHashMap<Integer, MissingGlyph> missing = new LinkedHashMap<Integer, MissingGlyph>();
		if (texts == null || texts.size() == 0) {
			return missing.values();
		}
		PDDocument doc = new PDDocument();
		try {
			TreeMap<String, PDFont> fonts;
			try {
				fonts = loadFonts(doc);
			} catch (Exception e) {
				logger.warn("PDF fonts could not be loaded to check texts: " + e.getMessage(), e);
				return missing.values();
			}
			Iterator<Entry<String, String>> textIt = texts.entrySet().iterator();
			while (textIt.hasNext()) {
				Entry<String, String> text = textIt.next();
				if (CommonUtil.isEmptyString(text.getValue())) {
					continue;
				}
				String normalized = Normalizer.normalize(text.getValue(), Normalizer.Form.NFC);
				int i = 0;
				while (i < normalized.length()) {
					int codePoint = normalized.codePointAt(i);
					i += Character.charCount(codePoint);
					if (Character.isISOControl(codePoint)) {
						continue; // tabs print as spaces, other control characters are left out
					}
					Iterator<Entry<String, PDFont>> fontIt = fonts.entrySet().iterator();
					while (fontIt.hasNext()) {
						Entry<String, PDFont> font = fontIt.next();
						if (!PDFFonts.hasGlyph(font.getValue(), codePoint)) {
							MissingGlyph missingGlyph = missing.get(codePoint);
							if (missingGlyph == null) {
								missingGlyph = new MissingGlyph(codePoint);
								missing.put(codePoint, missingGlyph);
							}
							missingGlyph.fonts.add(font.getKey());
							missingGlyph.texts.add(text.getKey());
						}
					}
				}
			}
		} finally {
			try {
				doc.close();
			} catch (IOException e) {
			}
		}
		return missing.values();
	}

	/**
	 * The characters of the texts that the fonts of the input field PDFs cannot print, e.g. "(U+10E5)" with the character before it, for the result of a
	 * save in an editor (the user just typed the texts); null if there are none.
	 */
	public static ArrayList<String> getMissingCharacters(String... texts) {
		LinkedHashMap<String, String> textMap = new LinkedHashMap<String, String>();
		for (int i = 0; i < texts.length; i++) {
			if (!CommonUtil.isEmptyString(texts[i])) {
				textMap.put(Integer.toString(i), texts[i]);
			}
		}
		Collection<MissingGlyph> missing = check(textMap);
		if (missing.size() == 0) {
			return null;
		}
		ArrayList<String> result = new ArrayList<String>(missing.size());
		Iterator<MissingGlyph> it = missing.iterator();
		while (it.hasNext()) {
			result.add(it.next().getCharacter());
		}
		return result;
	}

	/**
	 * The lines for a job output or a message list: one per character, the texts listed up to a limit.
	 */
	public static ArrayList<String> toStrings(Collection<MissingGlyph> missing) {
		ArrayList<String> result = new ArrayList<String>(missing.size());
		Iterator<MissingGlyph> it = missing.iterator();
		while (it.hasNext()) {
			result.add(it.next().toString());
		}
		return result;
	}

	private static String join(Collection<String> items, int max) {
		StringBuilder sb = new StringBuilder();
		Iterator<String> it = items.iterator();
		int count = 0;
		while (it.hasNext() && count < max) {
			if (count > 0) {
				sb.append(", ");
			}
			sb.append(it.next());
			count++;
		}
		if (items.size() > max) {
			sb.append(" (+").append(items.size() - max).append(")");
		}
		return sb.toString();
	}

	/**
	 * The distinct fonts of the input field PDFs, by setting value (a standard font name or the file name of a TrueType font).
	 */
	private static TreeMap<String, PDFont> loadFonts(PDDocument doc) throws Exception {
		TreeMap<String, PDFont> fonts = new TreeMap<String, PDFont>();
		Iterator<Entry<Bundle, String[]>> it = PDF_FONT_SETTINGS.entrySet().iterator();
		while (it.hasNext()) {
			Entry<Bundle, String[]> pdf = it.next();
			for (int f = 0; f < pdf.getValue().length; f++) {
				String fontName = Settings.getPDFFontName(pdf.getValue()[f], pdf.getKey(), null);
				if (CommonUtil.isEmptyString(fontName)) {
					fontName = PDFPainterBase.DEFAULT_BASE_FONT;
				}
				String displayName = PDFFonts.isStandardFontName(fontName) ? fontName : new File(fontName).getName();
				if (!fonts.containsKey(displayName)) {
					fonts.put(displayName, PDFFonts.loadFont(fontName, doc, PDFPainterBase.DEFAULT_BASE_FONT));
				}
			}
		}
		return fonts;
	}

	private PDFGlyphCheck() {
	}
}
