package org.phoenixctms.ctsms.pdf;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The fonts of the PDF exports.
 *
 * A font setting (font_a, font_b, ...) is either the name of one of the 14 standard PDF fonts or the path of a TrueType font file.
 *
 * The standard fonts only know the WinAnsi (cp1252) characters, so the names the settings use are served by fonts bundled with
 * core (Liberation, SIL Open Font License 1.1, see fonts/LICENSE-Liberation-Fonts.txt): Liberation Sans has the widths of
 * Helvetica and Liberation Mono those of Courier, so layouts stay the same, and both cover Latin, Cyrillic and Greek. A font file
 * is embedded the same way. Only the glyphs used are embedded (subset), with Identity-H encoding.
 *
 * A character the font has no glyph for is printed as {@link #MISSING_GLYPH_PLACEHOLDER} (or "?" if the font has no glyph for that
 * either, like the standard Type1 fonts) and logged as a warning (once per font and character in a document), so it is never
 * replaced silently by a wrong glyph. Scripts like Chinese, Japanese or Korean need
 * a font file with these glyphs in the font settings. Scripts that need glyph shaping or right-to-left order (Arabic, Hindi) are
 * not supported by the PDF exports.
 */
public final class PDFFonts {

	private final static Logger logger = LoggerFactory.getLogger(PDFFonts.class);
	public final static String MISSING_GLYPH_PLACEHOLDER = "□"; // white square
	private final static String MISSING_GLYPH_PLACEHOLDER_FALLBACK = "?";
	private final static String BUNDLED_FONTS_PATH = "/org/phoenixctms/ctsms/pdf/fonts/";
	private final static Map<FontName, String> BUNDLED_FONTS = new HashMap<FontName, String>();
	static {
		BUNDLED_FONTS.put(FontName.HELVETICA, "LiberationSans-Regular.ttf");
		BUNDLED_FONTS.put(FontName.HELVETICA_BOLD, "LiberationSans-Bold.ttf");
		BUNDLED_FONTS.put(FontName.HELVETICA_OBLIQUE, "LiberationSans-Italic.ttf");
		BUNDLED_FONTS.put(FontName.COURIER_BOLD, "LiberationMono-Bold.ttf");
	}
	private final static Map<String, byte[]> bundledFontData = new HashMap<String, byte[]>();
	// the standard font whose metrics (line height) a bundled font keeps:
	private final static Map<PDFont, PDFont> metricsFonts = Collections.synchronizedMap(new WeakHashMap<PDFont, PDFont>());
	// per font: whether it has a glyph for a code point:
	private final static Map<PDFont, Map<Integer, Boolean>> glyphs = Collections.synchronizedMap(new WeakHashMap<PDFont, Map<Integer, Boolean>>());

	private static byte[] getBundledFontData(String fileName) throws IOException {
		synchronized (bundledFontData) {
			byte[] data = bundledFontData.get(fileName);
			if (data == null) {
				InputStream is = PDFFonts.class.getResourceAsStream(BUNDLED_FONTS_PATH + fileName);
				if (is == null) {
					throw new IOException("bundled font " + fileName + " not found");
				}
				try {
					data = is.readAllBytes();
				} finally {
					is.close();
				}
				bundledFontData.put(fileName, data);
			}
			return data;
		}
	}

	/**
	 * The standard font of the name, or null.
	 */
	public static FontName getStandardFontName(String fontName) {
		if (fontName != null) {
			for (FontName name : FontName.values()) {
				if (name.getName().equals(fontName)) {
					return name;
				}
			}
		}
		return null;
	}

	/**
	 * Whether the name is one of the 14 standard PDF fonts.
	 */
	public static boolean isStandardFontName(String fontName) {
		return getStandardFontName(fontName) != null;
	}

	/**
	 * The font of the setting value (a standard font name or a TrueType font file path) for a document, or the default font if
	 * the value is empty.
	 */
	public static PDFont loadFont(String fontName, PDDocument doc, String defaultFontName) throws IOException {
		if (CommonUtil.isEmptyString(fontName)) {
			fontName = defaultFontName;
		}
		FontName standardFontName = getStandardFontName(fontName);
		if (standardFontName != null) {
			String bundledFont = BUNDLED_FONTS.get(standardFontName);
			if (bundledFont != null) {
				PDFont font = PDType0Font.load(doc, new ByteArrayInputStream(getBundledFontData(bundledFont)));
				metricsFonts.put(font, new PDType1Font(standardFontName));
				return font;
			}
			return new PDType1Font(standardFontName);
		}
		return PDType0Font.load(doc, new File(fontName));
	}

	/**
	 * Loads a TrueType font file into a document, to check it.
	 */
	public static void checkFontFile(File file) throws IOException {
		PDDocument doc = new PDDocument();
		try {
			PDType0Font.load(doc, file);
		} finally {
			doc.close();
		}
	}

	/**
	 * The font whose metrics are used for the line height: the standard font a bundled font replaces, else the font itself.
	 */
	public static PDFont getMetricsFont(PDFont font) {
		PDFont metricsFont = metricsFonts.get(font);
		return metricsFont != null ? metricsFont : font;
	}

	private static boolean hasGlyph(PDFont font, int codePoint, boolean report) {
		Map<Integer, Boolean> fontGlyphs;
		synchronized (glyphs) {
			fontGlyphs = glyphs.get(font);
			if (fontGlyphs == null) {
				fontGlyphs = new HashMap<Integer, Boolean>();
				glyphs.put(font, fontGlyphs);
			}
		}
		synchronized (fontGlyphs) {
			Boolean result = fontGlyphs.get(codePoint);
			if (result == null) {
				try {
					font.encode(new String(Character.toChars(codePoint)));
					result = true;
				} catch (IllegalArgumentException | IOException e) {
					result = false;
					if (report) {
						logger.warn("PDF font {} has no glyph for character U+{} ('{}'), it is printed as a placeholder", font.getName(),
								String.format("%04X", codePoint), new String(Character.toChars(codePoint)));
					}
				}
				fontGlyphs.put(codePoint, result);
			}
			return result;
		}
	}

	/**
	 * The text as the font can print it: composed (NFC), without control characters, and with characters the font has no glyph
	 * for replaced by the placeholder.
	 */
	public static String getPrintableText(PDFont font, String text) {
		if (text == null || text.length() == 0) {
			return text;
		}
		String normalized = Normalizer.normalize(text, Normalizer.Form.NFC);
		StringBuilder sb = new StringBuilder(normalized.length());
		int i = 0;
		while (i < normalized.length()) {
			int codePoint = normalized.codePointAt(i);
			i += Character.charCount(codePoint);
			if (Character.isISOControl(codePoint)) {
				continue;
			}
			if (hasGlyph(font, codePoint, true)) {
				sb.appendCodePoint(codePoint);
			} else if (hasGlyph(font, MISSING_GLYPH_PLACEHOLDER.codePointAt(0), false)) {
				sb.append(MISSING_GLYPH_PLACEHOLDER);
			} else {
				sb.append(MISSING_GLYPH_PLACEHOLDER_FALLBACK);
			}
		}
		return sb.toString();
	}

	private PDFFonts() {
	}
}
