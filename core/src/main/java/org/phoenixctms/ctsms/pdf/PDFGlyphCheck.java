package org.phoenixctms.ctsms.pdf;

import java.io.File;
import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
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
 * <p>
 * The fonts are loaded once and kept for the next checks, so the glyphs already probed (cached by PDFFonts per font) are not probed again. They are
 * loaded again when a font setting changes (the settings bundles can be reloaded at runtime) or a font file configured by path is replaced. The
 * document they are loaded into is only a holder for them (PDType0Font registers its TrueType font there for closing): nothing is added to it, it is
 * never saved, and the fonts are never handed to a PDF that is rendered. A font's encode(), which probes a glyph, uses only its character maps.
 */
public final class PDFGlyphCheck {

	private final static Logger logger = LoggerFactory.getLogger(PDFGlyphCheck.class);

	/**
	 * A character that a PDF font cannot print, with the fonts that lack it and the texts that contain it.
	 */
	public static class MissingGlyph {

		private final int codePoint;
		private final LinkedHashSet<String> fonts = new LinkedHashSet<String>();
		// the first texts that contain the character (the ones that are listed) and the number of the others
		private final ArrayList<String> texts = new ArrayList<String>(MAX_LISTED);
		private int otherTexts = 0;
		private String lastText = null;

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

		/**
		 * The first texts that contain the character, at most as many as are listed.
		 */
		public Collection<String> getTexts() {
			return texts;
		}

		// the occurrences of the character in a text are added one after the other (each text is checked as a whole), so a text is new
		// when it is not the last one added
		private void addText(String text) {
			if (!text.equals(lastText)) {
				lastText = text;
				if (texts.size() < MAX_LISTED) {
					texts.add(text);
				} else {
					otherTexts++;
				}
			}
		}

		/**
		 * The character and the texts that contain it, e.g. "ქ (U+10E5): pu.text.title, pu.area.title", for a message in the UI.
		 */
		public String getCharacterTexts() {
			return getCharacter() + ": " + join(texts, MAX_LISTED, otherTexts);
		}

		/**
		 * One line for a job output, e.g. "ქ (U+10E5): no glyph in PDF font Helvetica, Helvetica-Bold - in pu.text.title (ka), ...".
		 */
		@Override
		public String toString() {
			return getCharacter() + ": no glyph in PDF font " + join(fonts, MAX_LISTED, 0) + ", prints as " + PDFFonts.MISSING_GLYPH_PLACEHOLDER + " - in "
					+ join(texts, MAX_LISTED, otherTexts);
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
	// the loaded fonts, by the font settings they were loaded for; the lock also covers the probing, so a document is not closed while its fonts
	// are in use:
	private final static Object fontsLock = new Object();
	private static List<String> fontSettings = null;
	private static PDDocument fontsDoc = null;
	private static TreeMap<String, PDFont> loadedFonts = null;
	private static int fontLoads = 0;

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
		synchronized (fontsLock) {
			TreeMap<String, PDFont> fonts;
			try {
				fonts = getFonts();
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
							missingGlyph.addText(text.getKey());
						}
					}
				}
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

	private static String join(Collection<String> items, int max, int others) {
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
		others += Math.max(0, items.size() - max);
		if (others > 0) {
			sb.append(" (+").append(others).append(")");
		}
		return sb.toString();
	}

	/**
	 * The fonts of the input field PDFs, loaded again only if a font setting or a font file changed. Call with the lock held.
	 */
	private static TreeMap<String, PDFont> getFonts() throws Exception {
		List<String> settings = getFontSettings();
		if (loadedFonts != null && settings.equals(fontSettings)) {
			return loadedFonts;
		}
		closeFonts();
		PDDocument doc = new PDDocument();
		try {
			loadedFonts = loadFonts(doc);
		} catch (Exception e) {
			closeDocument(doc);
			throw e;
		}
		fontsDoc = doc;
		fontSettings = settings;
		fontLoads++;
		return loadedFonts;
	}

	// call with the lock held
	private static void closeFonts() {
		if (fontsDoc != null) {
			closeDocument(fontsDoc);
		}
		fontsDoc = null;
		loadedFonts = null;
		fontSettings = null;
	}

	private static void closeDocument(PDDocument doc) {
		try {
			doc.close();
		} catch (IOException e) {
		}
	}

	/**
	 * The values of the font settings as they are, with the time and size of a font file configured by path, to tell whether the fonts must be loaded again.
	 */
	private static List<String> getFontSettings() {
		ArrayList<String> settings = new ArrayList<String>();
		Iterator<Entry<Bundle, String[]>> it = PDF_FONT_SETTINGS.entrySet().iterator();
		while (it.hasNext()) {
			Entry<Bundle, String[]> pdf = it.next();
			for (int f = 0; f < pdf.getValue().length; f++) {
				String fontName = Settings.getString(pdf.getValue()[f], pdf.getKey(), null);
				if (!CommonUtil.isEmptyString(fontName) && !PDFFonts.isStandardFontName(fontName)) {
					File file = new File(fontName);
					fontName += " " + file.lastModified() + " " + file.length();
				}
				settings.add(fontName);
			}
		}
		return settings;
	}

	/**
	 * How often the fonts were loaded, for the test.
	 */
	static int getFontLoads() {
		synchronized (fontsLock) {
			return fontLoads;
		}
	}

	/**
	 * The distinct fonts of the input field PDFs (a standard font name, or the canonical path of a TrueType font file), by display name: the
	 * standard font name or the file name, the path if two different files have the same name or a file is named like a standard font.
	 */
	private static TreeMap<String, PDFont> loadFonts(PDDocument doc) throws Exception {
		LinkedHashMap<String, PDFont> fontsByName = new LinkedHashMap<String, PDFont>();
		HashMap<String, Integer> fileNameCounts = new HashMap<String, Integer>();
		Iterator<Entry<Bundle, String[]>> it = PDF_FONT_SETTINGS.entrySet().iterator();
		while (it.hasNext()) {
			Entry<Bundle, String[]> pdf = it.next();
			for (int f = 0; f < pdf.getValue().length; f++) {
				String fontName = Settings.getPDFFontName(pdf.getValue()[f], pdf.getKey(), null); // a file: its canonical path
				if (CommonUtil.isEmptyString(fontName)) {
					fontName = PDFPainterBase.DEFAULT_BASE_FONT;
				}
				if (!fontsByName.containsKey(fontName)) {
					fontsByName.put(fontName, PDFFonts.loadFont(fontName, doc, PDFPainterBase.DEFAULT_BASE_FONT));
					if (!PDFFonts.isStandardFontName(fontName)) {
						String fileName = new File(fontName).getName();
						fileNameCounts.put(fileName, fileNameCounts.containsKey(fileName) ? fileNameCounts.get(fileName) + 1 : 1);
					}
				}
			}
		}
		TreeMap<String, PDFont> fonts = new TreeMap<String, PDFont>();
		Iterator<Entry<String, PDFont>> fontIt = fontsByName.entrySet().iterator();
		while (fontIt.hasNext()) {
			Entry<String, PDFont> font = fontIt.next();
			String displayName = font.getKey();
			if (!PDFFonts.isStandardFontName(displayName)) {
				String fileName = new File(displayName).getName();
				if (fileNameCounts.get(fileName) == 1 && !PDFFonts.isStandardFontName(fileName)) {
					displayName = fileName;
				}
			}
			fonts.put(displayName, font.getValue());
		}
		return fonts;
	}

	private PDFGlyphCheck() {
	}
}
