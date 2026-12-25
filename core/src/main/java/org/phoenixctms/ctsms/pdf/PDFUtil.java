package org.phoenixctms.ctsms.pdf;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.util.Matrix;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;

public final class PDFUtil {

	public enum Alignment {
		TOP_LEFT, TOP_CENTER, TOP_RIGHT, MIDDLE_LEFT, MIDDLE_CENTER, MIDDLE_RIGHT, BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT
	}

	public enum FontSize {
		TINY, SMALL, MEDIUM, BIG, LARGE, SIZE10, SIZE11, SIZE12
	}

	public enum LineStyle {
		SOLID, DASHED
	}

	public enum Rotation {
		NONE, HORIZONTAL, VERTICAL, CCW90, CW90
	}

	public enum TextDecoration {
		NONE, STRIKE_THROUGH, UNDERLINE
	}

	public final static String DEFAULT_LABEL = "<label>";

	/**
	 * Whether an address country is the home country, so letters leave out the country line: one of the names of the inland
	 * setting, e.g. AUSTRIA (the name of master-data countries.txt) and an older name that existing addresses still have.
	 * The home country is the one of the department of the proband, if it has an inland setting of its own.
	 */
	public static boolean isInland(Long departmentId, String countryName) {
		if (countryName == null) {
			return false;
		}
		Iterator<String> it = Settings.getStringList(SettingCodes.INLAND, Bundle.SETTINGS, departmentId, DefaultSettings.INLAND).iterator();
		while (it.hasNext()) {
			if (it.next().trim().equalsIgnoreCase(countryName.trim())) {
				return true;
			}
		}
		return false;
	}
	public final static String PDF_LINE_BREAK = "\r\n";
	private final static String LINE_BREAK_REGEXP_PATTERN = "(" + Pattern.quote(PDF_LINE_BREAK) + ")|(\\n)|(\\r)";
	private final static Pattern LINE_BREAK_REGEXP = Pattern.compile(LINE_BREAK_REGEXP_PATTERN);
	private final static float TINY_FONT_SIZE = 6.0f;
	private final static float TINY_FONT_LINE_SPACING = 2.0f;
	private final static float TINY_FONT_TEXT_DECORATION_LINE_WIDTH = 0.2f;
	private final static float SMALL_FONT_SIZE = 8.0f;
	private final static float SMALL_FONT_LINE_SPACING = 2.6666f;
	private final static float SMALL_FONT_TEXT_DECORATION_LINE_WIDTH = SMALL_FONT_SIZE / 10.0f;
	private final static float MEDIUM_FONT_SIZE = 10.0f;
	private final static float MEDIUM_FONT_LINE_SPACING = 3.333f;
	private final static float MEDIUM_FONT_TEXT_DECORATION_LINE_WIDTH = MEDIUM_FONT_SIZE / 10.0f;
	private final static float BIG_FONT_SIZE = 13.0f;
	private final static float BIG_FONT_LINE_SPACING = 4.3333f;
	private final static float BIG_FONT_TEXT_DECORATION_LINE_WIDTH = BIG_FONT_SIZE / 10.0f;
	private final static float LARGE_FONT_SIZE = 18.0f;
	private final static float LARGE_FONT_LINE_SPACING = 6.0f;
	private final static float LARGE_FONT_TEXT_DECORATION_LINE_WIDTH = LARGE_FONT_SIZE / 10.0f;
	private final static float SIZE10_FONT_SIZE = 10.0f;
	private final static float SIZE10_FONT_LINE_SPACING = 3.333f;
	private final static float SIZE10_FONT_TEXT_DECORATION_LINE_WIDTH = SIZE10_FONT_SIZE / 10.0f;
	private final static float SIZE11_FONT_SIZE = 11.0f;
	private final static float SIZE11_FONT_LINE_SPACING = 3.5f;
	private final static float SIZE11_FONT_TEXT_DECORATION_LINE_WIDTH = SIZE11_FONT_SIZE / 10.0f;
	private final static float SIZE12_FONT_SIZE = 12.0f;
	private final static float SIZE12_FONT_LINE_SPACING = 4.1f;
	private final static float SIZE12_FONT_TEXT_DECORATION_LINE_WIDTH = SIZE12_FONT_SIZE / 10.0f;
	private final static float STRIKE_THROUGH_DECORATION_LINE_OFFSET = 0.44f;
	private final static float UNDERLINE_DECORATION_LINE_OFFSET = -0.15f;
	private final static ArrayList<Character> WORD_BOUNDARY_CHARS = new ArrayList<Character>();
	static {
		WORD_BOUNDARY_CHARS.add(' ');
		WORD_BOUNDARY_CHARS.add('\t');
		WORD_BOUNDARY_CHARS.add('/');
		WORD_BOUNDARY_CHARS.add('-');
		WORD_BOUNDARY_CHARS.add(',');
		WORD_BOUNDARY_CHARS.add(';');
		WORD_BOUNDARY_CHARS.add('_');
		// WORD_BOUNDARY_CHARS.add('.');
	}

	/**
	 * Draws a text that went through {@link PDFFonts#getPrintableText(PDFont, String)}: the font encodes it.
	 */
	private static void drawString(PDPageContentStream contentStream, String text) throws IOException {
		if (contentStream != null && text != null && text.length() > 0) {
			contentStream.showText(text);
		}
	}

	private static float getFontSize(FontSize fontSize) {
		if (fontSize != null) {
			switch (fontSize) {
				case TINY:
					return TINY_FONT_SIZE;
				case SMALL:
					return SMALL_FONT_SIZE;
				case MEDIUM:
					return MEDIUM_FONT_SIZE;
				case BIG:
					return BIG_FONT_SIZE;
				case LARGE:
					return LARGE_FONT_SIZE;
				case SIZE10:
					return SIZE10_FONT_SIZE;
				case SIZE11:
					return SIZE11_FONT_SIZE;
				case SIZE12:
					return SIZE12_FONT_SIZE;
				default:
					break;
			}
		}
		return MEDIUM_FONT_SIZE;
	}

	private static float getLineHeight(PDFont font, FontSize fontSize) {
		return glyphUnitsToPoints(PDFFonts.getLineHeight(font), getFontSize(fontSize));
	}

	private static float getLineSpacing(FontSize lineSpacing) {
		if (lineSpacing != null) {
			switch (lineSpacing) {
				case TINY:
					return TINY_FONT_LINE_SPACING;
				case SMALL:
					return SMALL_FONT_LINE_SPACING;
				case MEDIUM:
					return MEDIUM_FONT_LINE_SPACING;
				case BIG:
					return BIG_FONT_LINE_SPACING;
				case LARGE:
					return LARGE_FONT_LINE_SPACING;
				case SIZE10:
					return SIZE10_FONT_LINE_SPACING;
				case SIZE11:
					return SIZE11_FONT_LINE_SPACING;
				case SIZE12:
					return SIZE12_FONT_LINE_SPACING;
				default:
					break;
			}
		}
		return MEDIUM_FONT_LINE_SPACING;
	}

	public static float getStringWidth(String string, PDFont font, FontSize fontSize) throws IOException {
		return glyphUnitsToPoints(font.getStringWidth(PDFFonts.getPrintableText(font, string)), getFontSize(fontSize));
	}

	private static float getTextDecorationLineWidth(FontSize lineWidth) {
		if (lineWidth != null) {
			switch (lineWidth) {
				case TINY:
					return TINY_FONT_TEXT_DECORATION_LINE_WIDTH;
				case SMALL:
					return SMALL_FONT_TEXT_DECORATION_LINE_WIDTH;
				case MEDIUM:
					return MEDIUM_FONT_TEXT_DECORATION_LINE_WIDTH;
				case BIG:
					return BIG_FONT_TEXT_DECORATION_LINE_WIDTH;
				case LARGE:
					return LARGE_FONT_TEXT_DECORATION_LINE_WIDTH;
				case SIZE10:
					return SIZE10_FONT_TEXT_DECORATION_LINE_WIDTH;
				case SIZE11:
					return SIZE11_FONT_TEXT_DECORATION_LINE_WIDTH;
				case SIZE12:
					return SIZE12_FONT_TEXT_DECORATION_LINE_WIDTH;
				default:
					break;
			}
		}
		return MEDIUM_FONT_TEXT_DECORATION_LINE_WIDTH;
	}

	private static float glyphUnitsToPoints(float glyphUnits, float fontSize) {
		return glyphUnits * fontSize / 1000.0f;
	}

	public static PDFont loadFont(String fontName, PDDocument doc, String defaultFontName) throws IOException {
		return PDFFonts.loadFont(fontName, doc, defaultFontName);
	}

	public static byte[] loadImage(String fileName) throws Exception {
		if (fileName != null && fileName.length() > 0) {
			return CommonUtil.inputStreamToByteArray(new FileInputStream(fileName));
		}
		return null;
	}

	public static void renderFrame(PDPageContentStream contentStream, org.phoenixctms.ctsms.enumeration.Color color, float x, float y, float width, float height, Alignment align,
			float lineWidth) throws IOException {
		renderFrame(contentStream, color, x, y, width, height, align, lineWidth, LineStyle.SOLID);
	}

	public static void renderFrame(PDPageContentStream contentStream, org.phoenixctms.ctsms.enumeration.Color color, float x, float y, float width, float height, Alignment align,
			float lineWidth, LineStyle lineStyle) throws IOException {
		if (contentStream != null && lineWidth > 0.0f) {
			float left = x;
			float bottom = y - height;
			if (align != null) {
				switch (align) {
					case TOP_CENTER:
						left = x - width / 2.0f;
						bottom = y - height;
						break;
					case TOP_RIGHT:
						left = x - width;
						bottom = y - height;
						break;
					case MIDDLE_LEFT:
						left = x;
						bottom = y - height / 2.0f;
						break;
					case MIDDLE_CENTER:
						left = x - width / 2.0f;
						bottom = y - height / 2.0f;
						break;
					case MIDDLE_RIGHT:
						left = x - width;
						bottom = y - height / 2.0f;
						break;
					case BOTTOM_LEFT:
						left = x;
						bottom = y;
						break;
					case BOTTOM_CENTER:
						left = x - width / 2.0f;
						bottom = y;
						break;
					case BOTTOM_RIGHT:
						left = x - width;
						bottom = y;
						break;
					default: // topleft else...
				}
			}
			contentStream.setStrokingColor(CommonUtil.convertColor(color));
			setLineDashPattern(contentStream, lineStyle);
			contentStream.setLineWidth(lineWidth);
			contentStream.addRect(left, bottom, width, height);
			contentStream.closeAndStroke();
		}
	}

	public static void renderImage(PDPageContentStream contentStream, PDFJpeg ximage, float x, float y, Alignment align) throws IOException {
		if (ximage != null && contentStream != null) {
			float imageHeight = ximage.getHeightPoints();
			float imageWidth = ximage.getWidthPoints();
			float left = x;
			float bottom = y - imageHeight;
			if (align != null) {
				switch (align) {
					case TOP_CENTER:
						left = x - imageWidth / 2.0f;
						bottom = y - imageHeight;
						break;
					case TOP_RIGHT:
						left = x - imageWidth;
						bottom = y - imageHeight;
						break;
					case MIDDLE_LEFT:
						left = x;
						bottom = y - imageHeight / 2.0f;
						break;
					case MIDDLE_CENTER:
						left = x - imageWidth / 2.0f;
						bottom = y - imageHeight / 2.0f;
						break;
					case MIDDLE_RIGHT:
						left = x - imageWidth;
						bottom = y - imageHeight / 2.0f;
						break;
					case BOTTOM_LEFT:
						left = x;
						bottom = y;
						break;
					case BOTTOM_CENTER:
						left = x - imageWidth / 2.0f;
						bottom = y;
						break;
					case BOTTOM_RIGHT:
						left = x - imageWidth;
						bottom = y;
						break;
					default: // topleft else...
				}
			}
			// http://stackoverflow.com/questions/15789954/pdfbox-pdjpeg-gets-drawn-in-wrong-colors-when-resized-adobe-reader-window
			contentStream.drawImage(ximage.getImage(), left, bottom, imageWidth, imageHeight);
		}
	}

	public static void renderLine(PDPageContentStream contentStream, org.phoenixctms.ctsms.enumeration.Color color, float xStart, float yStart, float xEnd, float yEnd,
			float lineWidth)
			throws IOException {
		renderLine(contentStream, color, xStart, yStart, xEnd, yEnd, lineWidth, LineStyle.SOLID);
	}

	public static void renderLine(PDPageContentStream contentStream, org.phoenixctms.ctsms.enumeration.Color color, float xStart, float yStart, float xEnd, float yEnd,
			float lineWidth, LineStyle lineStyle)
			throws IOException {
		if (contentStream != null && lineWidth > 0.0f) {
			contentStream.setStrokingColor(CommonUtil.convertColor(color));
			setLineDashPattern(contentStream, lineStyle);
			contentStream.setLineWidth(lineWidth);
			contentStream.moveTo(xStart, yStart);
			contentStream.lineTo(xEnd, yEnd);
			contentStream.closeAndStroke();
		}
	}

	public static float renderMultilineText(PDPageContentStream contentStream, PDFont font, FontSize fontSize, org.phoenixctms.ctsms.enumeration.Color color, String text, float x,
			float y, Alignment align, float textBlockWidth) throws IOException {
		return renderMultilineText(contentStream, font, fontSize, color, text, x, y, align, textBlockWidth, TextDecoration.NONE);
	}

	public static ArrayList<String> getTextLines(String text) {
		String[] lines;
		if (text != null) {
			lines = LINE_BREAK_REGEXP.split(text, -1);
			return new ArrayList<String>(Arrays.asList(lines));
		} else {
			return new ArrayList<String>();
		}
	}

	public static String getLinesText(List<String> lines) {
		if (lines != null) {
			return String.join(PDF_LINE_BREAK, lines);
		} else {
			return null;
		}
	}

	private static void wrapLine(String text, PDFont font, float size, float textBlockWidth, ArrayList<String> wrappedLines) throws IOException {
		char[] chars = text.toCharArray();
		StringBuilder line = new StringBuilder();
		StringBuilder word = new StringBuilder();
		for (int k = 0; k < chars.length; k++) {
			word.append(chars[k]);
			if (WORD_BOUNDARY_CHARS.contains(chars[k]) || k == chars.length - 1) {
				if (line.length() > 0 && glyphUnitsToPoints(font.getStringWidth(line.toString() + word.toString()), size) > textBlockWidth) {
					wrappedLines.add(line.toString());
					line.setLength(0);
				}
				// a word wider than the block cannot be wrapped: break it between characters
				while (word.length() > 1 && glyphUnitsToPoints(font.getStringWidth(word.toString()), size) > textBlockWidth) {
					// by code points, so a surrogate pair is neither measured nor cut in half; at least one per line
					int end = word.offsetByCodePoints(0, 1);
					while (end < word.length()) {
						int next = word.offsetByCodePoints(end, 1);
						if (glyphUnitsToPoints(font.getStringWidth(word.substring(0, next)), size) > textBlockWidth) {
							break;
						}
						end = next;
					}
					if (end >= word.length()) {
						break;
					}
					wrappedLines.add(word.substring(0, end));
					word.delete(0, end);
				}
				line.append(word);
				word.setLength(0);
			}
		}
		if (line.length() > 0) {
			wrappedLines.add(line.toString());
		}
	}

	/**
	 * The lines a text is rendered in by renderMultilineText: split at line breaks, and wrapped at word boundaries
	 * when a textBlockWidth greater than 0 is given.
	 */
	public static ArrayList<String> wrapText(PDFont font, FontSize fontSize, String text, float textBlockWidth) throws IOException {
		String[] lines;
		if (text != null) {
			lines = LINE_BREAK_REGEXP.split(text, -1);
			for (int i = 0; i < lines.length; i++) {
				lines[i] = PDFFonts.getPrintableText(font, lines[i]);
			}
		} else {
			lines = new String[1];
			lines[0] = "";
		}
		ArrayList<String> wrappedLines = new ArrayList<String>(lines.length);
		boolean wrapLines = textBlockWidth > 0.0f;
		float size = getFontSize(fontSize);
		for (int i = 0; i < lines.length; i++) {
			float width = glyphUnitsToPoints(font.getStringWidth(lines[i]), size);
			if (wrapLines) {
				if (lines[i].length() > 0) {
					if (width > textBlockWidth) {
						wrapLine(lines[i], font, size, textBlockWidth, wrappedLines);
					} else {
						wrappedLines.add(lines[i]);
					}
				} else {
					wrappedLines.add(lines[i]);
				}
			} else {
				wrappedLines.add(lines[i]);
			}
		}
		return wrappedLines;
	}

	public static float renderMultilineText(PDPageContentStream contentStream, PDFont font, FontSize fontSize, org.phoenixctms.ctsms.enumeration.Color color, String text, float x,
			float y, Alignment align, float textBlockWidth, TextDecoration decoration) throws IOException {
		ArrayList<String> wrappedLines = wrapText(font, fontSize, text, textBlockWidth);
		float size = getFontSize(fontSize);
		float maxWidth;
		if (textBlockWidth > 0.0f) {
			maxWidth = textBlockWidth;
		} else {
			maxWidth = 0.0f;
			for (int i = 0; i < wrappedLines.size(); i++) {
				maxWidth = Math.max(maxWidth, glyphUnitsToPoints(font.getStringWidth(wrappedLines.get(i)), size));
			}
		}
		float lineSpacing = getLineSpacing(fontSize);
		float lineHeight = getLineHeight(font, fontSize);
		float totalHeight = (lineHeight + lineSpacing) * wrappedLines.size();
		if (contentStream != null) {
			float left = x;
			float bottom = y - lineHeight - lineSpacing / 2.0f;
			if (align != null) {
				switch (align) {
					case TOP_CENTER:
						left = x - maxWidth / 2.0f;
						bottom = y - lineHeight - lineSpacing / 2.0f;
						break;
					case TOP_RIGHT:
						left = x - maxWidth;
						bottom = y - lineHeight - lineSpacing / 2.0f;
						break;
					case MIDDLE_LEFT:
						left = x;
						bottom = y + (totalHeight - lineSpacing) / 2.0f;
						break;
					case MIDDLE_CENTER:
						left = x - maxWidth / 2.0f;
						bottom = y + (totalHeight - lineSpacing) / 2.0f;
						break;
					case MIDDLE_RIGHT:
						left = x - maxWidth;
						bottom = y + (totalHeight - lineSpacing) / 2.0f;
						break;
					case BOTTOM_LEFT:
						left = x;
						bottom = y + totalHeight - lineHeight - lineSpacing / 2.0f;
						break;
					case BOTTOM_CENTER:
						left = x - maxWidth / 2.0f;
						bottom = y + totalHeight - lineHeight - lineSpacing / 2.0f;
						break;
					case BOTTOM_RIGHT:
						left = x - maxWidth;
						bottom = y + totalHeight - lineHeight - lineSpacing / 2.0f;
						break;
					default: // topleft else...
				}
			}
			contentStream.beginText();
			contentStream.setFont(font, size);
			contentStream.setNonStrokingColor(CommonUtil.convertColor(color));
			contentStream.newLineAtOffset(left, bottom);
			float l = left;
			float b = bottom;
			ArrayList<Float[]> decorationLines = new ArrayList<Float[]>(wrappedLines.size());
			Float decorationLineOffset = null;
			if (decoration != null) {
				switch (decoration) {
					case STRIKE_THROUGH:
						decorationLineOffset = STRIKE_THROUGH_DECORATION_LINE_OFFSET;
						break;
					case UNDERLINE:
						decorationLineOffset = UNDERLINE_DECORATION_LINE_OFFSET;
						break;
					default:
						break;
				}
			}
			Iterator<String> it = wrappedLines.iterator();
			while (it.hasNext()) {
				String line = it.next();
				float xOffset;
				float width = glyphUnitsToPoints(font.getStringWidth(line), size);
				if (align != null) {
					switch (align) {
						case TOP_CENTER:
						case MIDDLE_CENTER:
						case BOTTOM_CENTER:
							xOffset = (maxWidth - width) / 2.0f;
							contentStream.newLineAtOffset(xOffset, 0);
							l += xOffset;
							drawString(contentStream, line);
							if (decorationLineOffset != null) {
								decorationLines.add(new Float[] { l, b + lineHeight * decorationLineOffset, l + width, b + lineHeight * decorationLineOffset });
							}
							contentStream.newLineAtOffset(-1.0f * xOffset, 0);
							l -= xOffset;
							break;
						case TOP_RIGHT:
						case MIDDLE_RIGHT:
						case BOTTOM_RIGHT:
							xOffset = (maxWidth - width);
							contentStream.newLineAtOffset(xOffset, 0);
							l += xOffset;
							drawString(contentStream, line);
							if (decorationLineOffset != null) {
								decorationLines.add(new Float[] { l, b + lineHeight * decorationLineOffset, l + width, b + lineHeight * decorationLineOffset });
							}
							contentStream.newLineAtOffset(-1.0f * xOffset, 0);
							l -= xOffset;
							break;
						case TOP_LEFT:
						case MIDDLE_LEFT:
						case BOTTOM_LEFT:
						default: // topleft else...
							drawString(contentStream, line);
							if (decorationLineOffset != null) {
								decorationLines.add(new Float[] { l, b + lineHeight * decorationLineOffset, l + width, b + lineHeight * decorationLineOffset });
							}
							break;
					}
				} else {
					drawString(contentStream, line);
					if (decorationLineOffset != null) {
						decorationLines.add(new Float[] { l, b + lineHeight * decorationLineOffset, l + width, b + lineHeight * decorationLineOffset });
					}
				}
				contentStream.newLineAtOffset(0, -1.0f * (lineHeight + lineSpacing));
				b -= (lineHeight + lineSpacing);
			}
			contentStream.endText();
			if (decorationLines.size() > 0) {
				contentStream.setStrokingColor(CommonUtil.convertColor(color));
				setLineDashPattern(contentStream, LineStyle.SOLID);
				contentStream.setLineWidth(getTextDecorationLineWidth(fontSize));
				Iterator<Float[]> decorationLinesIt = decorationLines.iterator();
				while (decorationLinesIt.hasNext()) {
					Float[] decorationLine = decorationLinesIt.next();
					contentStream.moveTo(decorationLine[0], decorationLine[1]);
					contentStream.lineTo(decorationLine[2], decorationLine[3]);
					contentStream.stroke();
				}
			}
		}
		return totalHeight;
	}

	public static float renderTextLine(PDPageContentStream contentStream, PDFont font, FontSize fontSize, org.phoenixctms.ctsms.enumeration.Color color, String text, float x,
			float y,
			Alignment align) throws IOException {
		return renderTextLine(contentStream, font, fontSize, color, text, x, y, align, TextDecoration.NONE, Rotation.NONE);
	}

	public static float renderTextLine(PDPageContentStream contentStream, PDFont font, FontSize fontSize, org.phoenixctms.ctsms.enumeration.Color color, String text, float x,
			float y,
			Alignment align, TextDecoration decoration) throws IOException {
		return renderTextLine(contentStream, font, fontSize, color, text, x, y, align, decoration, Rotation.NONE);
	}

	public static float renderTextLine(PDPageContentStream contentStream, PDFont font, FontSize fontSize, org.phoenixctms.ctsms.enumeration.Color color, String text, float x,
			float y,
			Alignment align, TextDecoration decoration, Rotation rotate) throws IOException {
		float size = getFontSize(fontSize);
		float lineSpacing = getLineSpacing(fontSize);
		float lineHeight = getLineHeight(font, fontSize);
		if (contentStream != null) {
			String line;
			if (text != null) {
				line = PDFFonts.getPrintableText(font, text.replaceAll(LINE_BREAK_REGEXP_PATTERN, " "));
			} else {
				line = "";
			}
			float width = glyphUnitsToPoints(font.getStringWidth(line), size);
			float left = x;
			float bottom = y - lineHeight - lineSpacing / 2.0f;
			if (align != null) {
				switch (align) {
					case TOP_CENTER:
						left = x - width / 2.0f;
						bottom = y - lineHeight - lineSpacing / 2.0f;
						break;
					case TOP_RIGHT:
						left = x - width;
						bottom = y - lineHeight - lineSpacing / 2.0f;
						break;
					case MIDDLE_LEFT:
						left = x;
						bottom = y - lineHeight / 2.0f;
						break;
					case MIDDLE_CENTER:
						left = x - width / 2.0f;
						bottom = y - lineHeight / 2.0f;
						break;
					case MIDDLE_RIGHT:
						left = x - width;
						bottom = y - lineHeight / 2.0f;
						break;
					case BOTTOM_LEFT:
						left = x;
						bottom = y + lineSpacing / 2.0f;
						break;
					case BOTTOM_CENTER:
						left = x - width / 2.0f;
						bottom = y + lineSpacing / 2.0f;
						break;
					case BOTTOM_RIGHT:
						left = x - width;
						bottom = y + lineSpacing / 2.0f;
						break;
					default: // topleft else...
				}
			}
			contentStream.beginText();
			contentStream.setFont(font, size);
			contentStream.setNonStrokingColor(CommonUtil.convertColor(color));
			contentStream.newLineAtOffset(left, bottom);
			float l = left;
			float b = bottom;
			ArrayList<Float[]> decorationLines = new ArrayList<Float[]>(1);
			Float decorationLineOffset = null;
			if (decoration != null) {
				switch (decoration) {
					case STRIKE_THROUGH:
						decorationLineOffset = STRIKE_THROUGH_DECORATION_LINE_OFFSET;
						break;
					case UNDERLINE:
						decorationLineOffset = UNDERLINE_DECORATION_LINE_OFFSET;
						break;
					default:
						break;
				}
			}
			if (rotate != null) {
				switch (rotate) {
					case CW90:
						contentStream.setTextMatrix(Matrix.getRotateInstance(Math.PI / -2.0, x, y));
						if (decorationLineOffset != null) {
							decorationLines.add(new Float[] { l + lineHeight * decorationLineOffset, b, l + lineHeight * decorationLineOffset, b - width });
						}
						break;
					case VERTICAL:
					case CCW90:
						contentStream.setTextMatrix(Matrix.getRotateInstance(Math.PI / 2.0, x, y));
						if (decorationLineOffset != null) {
							decorationLines.add(new Float[] { l - lineHeight * decorationLineOffset, b, l - lineHeight * decorationLineOffset, b + width });
						}
						break;
					default: // none else...
						if (decorationLineOffset != null) {
							decorationLines.add(new Float[] { l, b + lineHeight * decorationLineOffset, l + width, b + lineHeight * decorationLineOffset });
						}
						break;
				}
			}
			drawString(contentStream, line);
			contentStream.endText();
			if (decorationLines.size() > 0) {
				contentStream.setStrokingColor(CommonUtil.convertColor(color));
				setLineDashPattern(contentStream, LineStyle.SOLID);
				contentStream.setLineWidth(getTextDecorationLineWidth(fontSize));
				Iterator<Float[]> decorationLinesIt = decorationLines.iterator();
				while (decorationLinesIt.hasNext()) {
					Float[] decorationLine = decorationLinesIt.next();
					contentStream.moveTo(decorationLine[0], decorationLine[1]);
					contentStream.lineTo(decorationLine[2], decorationLine[3]);
					contentStream.stroke();
				}
			}
		}
		return lineHeight + lineSpacing;
	}

	private static void setLineDashPattern(PDPageContentStream contentStream, LineStyle lineStyle) throws IOException {
		if (contentStream != null) {
			float[] pattern;
			float phase;
			switch (lineStyle) {
				case DASHED:
					pattern = new float[] { 3.0f };
					phase = 0.0f;
					break;
				default: //solid else...
					pattern = new float[] {};
					phase = 0.0f;
					break;
			}
			contentStream.setLineDashPattern(pattern, phase);
		}
	}

	private PDFUtil() {
	}
}
