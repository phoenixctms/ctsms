package org.phoenixctms.ctsms.excel;

import java.util.ArrayList;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.util.CommonUtil;

public class ExcelCellFormat {

	private enum BorderLineStyles {

		NONE(BorderStyle.NONE),
		THIN(BorderStyle.THIN),
		MEDIUM(BorderStyle.MEDIUM),
		DASHED(BorderStyle.DASHED),
		DOTTED(BorderStyle.DOTTED),
		THICK(BorderStyle.THICK),
		DOUBLE(BorderStyle.DOUBLE),
		HAIR(BorderStyle.HAIR),
		MEDIUM_DASHED(BorderStyle.MEDIUM_DASHED),
		DASH_DOT(BorderStyle.DASH_DOT),
		MEDIUM_DASH_DOT(BorderStyle.MEDIUM_DASH_DOT),
		DASH_DOT_DOT(BorderStyle.DASH_DOT_DOT),
		MEDIUM_DASH_DOT_DOT(BorderStyle.MEDIUM_DASH_DOT_DOT),
		SLANTED_DASH_DOT(BorderStyle.SLANTED_DASH_DOT);

		private final BorderStyle style;

		private BorderLineStyles(final BorderStyle style) {
			this.style = style;
		}

		public BorderStyle getStyle() {
			return style;
		}

		@Override
		public String toString() {
			return style.toString();
		}
	}

	public enum Border {
		NONE,
		ALL,
		TOP,
		BOTTOM,
		LEFT,
		RIGHT
	}

	private enum Alignments {

		GENERAL(HorizontalAlignment.GENERAL),
		LEFT(HorizontalAlignment.LEFT),
		CENTRE(HorizontalAlignment.CENTER),
		CENTER(HorizontalAlignment.CENTER),
		RIGHT(HorizontalAlignment.RIGHT),
		FILL(HorizontalAlignment.FILL),
		JUSTIFY(HorizontalAlignment.JUSTIFY);

		private final HorizontalAlignment alignment;

		private Alignments(final HorizontalAlignment alignment) {
			this.alignment = alignment;
		}

		public HorizontalAlignment getAlignment() {
			return alignment;
		}

		@Override
		public String toString() {
			return alignment.toString();
		}
	}

	private enum VerticalAlignments {

		TOP(VerticalAlignment.TOP),
		CENTRE(VerticalAlignment.CENTER),
		CENTER(VerticalAlignment.CENTER),
		BOTTOM(VerticalAlignment.BOTTOM),
		JUSTIFY(VerticalAlignment.JUSTIFY);

		private final VerticalAlignment verticalAlignment;

		private VerticalAlignments(final VerticalAlignment verticalAlignment) {
			this.verticalAlignment = verticalAlignment;
		}

		public VerticalAlignment getVerticalAlignment() {
			return verticalAlignment;
		}

		@Override
		public String toString() {
			return verticalAlignment.toString();
		}
	}

	public static ExcelCellFormat fromStringList(ArrayList<String> format) throws Exception {
		try {
			return fromString(
					format.get(0),
					format.get(1),
					format.get(2),
					format.get(3),
					format.get(4),
					format.get(5),
					format.get(6),
					format.get(7),
					format.get(8),
					Boolean.parseBoolean(format.get(9)),
					// format.get(10): user time zone for date-only values, no longer used (dates are never shifted)
					Boolean.parseBoolean(format.get(11)));
		} catch (Exception e) {
			return fromString(format.get(0), format.get(1), format.get(2), format.get(3), format.get(4), format.get(5), format.get(6), format.get(7), format.get(8),
					DEFAULT_TIME_USER_TIMEZONE,
					DEFAULT_DATE_TIME_USER_TIMEZONE);
		}
	}

	private static ExcelCellFormat fromString(String fontName, String fontSize, String bold, String bgColor, String border, String borderStyle,
			String alignment,
			String verticalAlignment,
			String overrideFormat,
			boolean isTimeUserTimezone, boolean isDateTimeUserTimezone) throws Exception {
		return new ExcelCellFormat(
				fontName,
				Integer.parseInt(fontSize),
				Boolean.parseBoolean(bold),
				bgColor != null && bgColor.length() > 0 && !CommonUtil.getIsValueNull(bgColor) ? Color.fromString(bgColor) : null,
				border != null && border.length() > 0 && !CommonUtil.getIsValueNull(border) ? Border.valueOf(border) : null,
				borderStyle != null && borderStyle.length() > 0 && !CommonUtil.getIsValueNull(borderStyle)
						? BorderLineStyles.valueOf(borderStyle).getStyle()
						: null,
				alignment != null && alignment.length() > 0 && !CommonUtil.getIsValueNull(alignment) ? Alignments.valueOf(alignment).getAlignment() : null,
				verticalAlignment != null && verticalAlignment.length() > 0 && !CommonUtil.getIsValueNull(verticalAlignment)
						? VerticalAlignments.valueOf(verticalAlignment).getVerticalAlignment()
						: null,
				Boolean.parseBoolean(overrideFormat), isTimeUserTimezone, isDateTimeUserTimezone);
	}

	public static final String NORMAL_FONT_NAME = "Arial";
	public static final int NORMAL_FONT_SIZE = 10;
	private String fontName;
	private int fontSize;
	private boolean bold;
	private Color bgColor;
	private Border border;
	private BorderStyle borderStyle;
	private HorizontalAlignment alignment;
	private VerticalAlignment verticalAlignment;
	private boolean overrideFormat;
	private boolean isTimeUserTimezone;
	private boolean isDateTimeUserTimezone;
	private static final String DEFAULT_HEAD_FONT_NAME = NORMAL_FONT_NAME;
	private static final int DEFAULT_HEAD_FONT_SIZE = NORMAL_FONT_SIZE;
	private static final Color DEFAULT_HEAD_BG_COLOR = Color.LIGHTGRAY;
	private static final HorizontalAlignment DEFAULT_HEAD_ALIGNMENT = null;
	private static final VerticalAlignment DEFAULT_HEAD_VERTICAL_ALIGNMENT = null;
	private static final Border DEFAULT_HEAD_BORDER = null; //Border.NONE;
	private static final BorderStyle DEFAULT_HEAD_BORDER_STYLE = null; //BorderStyle.NONE;
	private static final boolean DEFAULT_HEAD_BOLD = true;
	private static final ExcelCellFormat DEFAULT_HEAD_FORMAT = new ExcelCellFormat(DEFAULT_HEAD_FONT_NAME, DEFAULT_HEAD_FONT_SIZE, DEFAULT_HEAD_BOLD, DEFAULT_HEAD_BG_COLOR,
			DEFAULT_HEAD_BORDER, DEFAULT_HEAD_BORDER_STYLE, DEFAULT_HEAD_ALIGNMENT, DEFAULT_HEAD_VERTICAL_ALIGNMENT, true,
			false, false);
	private static final String DEFAULT_GROUP_LABEL_FONT_NAME = NORMAL_FONT_NAME;
	private static final int DEFAULT_GROUP_LABEL_FONT_SIZE = 14;
	private static final Color DEFAULT_GROUP_LABEL_BG_COLOR = Color.LIGHTGRAY;
	private static final HorizontalAlignment DEFAULT_GROUP_LABEL_ALIGNMENT = null;
	private static final VerticalAlignment DEFAULT_GROUP_LABEL_VERTICAL_ALIGNMENT = null;
	private static final Border DEFAULT_GROUP_LABEL_BORDER = null; //Border.NONE;
	private static final BorderStyle DEFAULT_GROUP_LABEL_BORDER_STYLE = null; //BorderStyle.NONE;
	private static final boolean DEFAULT_GROUP_LABEL_BOLD = true;
	private static final ExcelCellFormat DEFAULT_GROUP_LABEL_FORMAT = new ExcelCellFormat(DEFAULT_GROUP_LABEL_FONT_NAME, DEFAULT_GROUP_LABEL_FONT_SIZE, DEFAULT_GROUP_LABEL_BOLD,
			DEFAULT_GROUP_LABEL_BG_COLOR,
			DEFAULT_GROUP_LABEL_BORDER, DEFAULT_GROUP_LABEL_BORDER_STYLE, DEFAULT_GROUP_LABEL_ALIGNMENT, DEFAULT_GROUP_LABEL_VERTICAL_ALIGNMENT, true,
			false, false);
	private static final boolean DEFAULT_TIME_USER_TIMEZONE = true;
	private static final boolean DEFAULT_DATE_TIME_USER_TIMEZONE = true;
	private static final String DEFAULT_ROW_FONT_NAME = NORMAL_FONT_NAME;
	private static final int DEFAULT_ROW_FONT_SIZE = 10;
	private static final Border DEFAULT_ROW_BORDER = null; //Border.NONE;
	private static final BorderStyle DEFAULT_ROW_BORDER_STYLE = null; //BorderStyle.NONE;
	private static final HorizontalAlignment DEFAULT_ROW_ALIGNMENT = null;
	private static final VerticalAlignment DEFAULT_ROW_VERTICAL_ALIGNMENT = null;
	private static final Color DEFAULT_ROW_BG_COLOR = null;
	private static final boolean DEFAULT_ROW_BOLD = false;
	private static final ExcelCellFormat DEFAULT_ROW_FORMAT = new ExcelCellFormat(DEFAULT_ROW_FONT_NAME, DEFAULT_ROW_FONT_SIZE, DEFAULT_ROW_BOLD, DEFAULT_ROW_BG_COLOR,
			DEFAULT_ROW_BORDER,
			DEFAULT_ROW_BORDER_STYLE, DEFAULT_ROW_ALIGNMENT, DEFAULT_ROW_VERTICAL_ALIGNMENT, true,
			DEFAULT_TIME_USER_TIMEZONE, DEFAULT_DATE_TIME_USER_TIMEZONE);

	public static ExcelCellFormat getDefaultHeadFormat() {
		return new ExcelCellFormat(DEFAULT_HEAD_FORMAT);
	}

	public static ExcelCellFormat getDefaultGroupLabelFormat() {
		return new ExcelCellFormat(DEFAULT_GROUP_LABEL_FORMAT);
	}

	public static ExcelCellFormat getDefaultRowFormat() {
		return new ExcelCellFormat(DEFAULT_ROW_FORMAT);
	}

	private ExcelCellFormat(ExcelCellFormat f) {
		this.fontName = f.fontName;
		this.fontSize = f.fontSize;
		this.bold = f.bold;
		this.bgColor = f.bgColor;
		this.border = f.border;
		this.borderStyle = f.borderStyle;
		this.alignment = f.alignment;
		this.verticalAlignment = f.verticalAlignment;
		this.overrideFormat = f.overrideFormat;
		this.isTimeUserTimezone = f.isTimeUserTimezone;
		this.isDateTimeUserTimezone = f.isDateTimeUserTimezone;
	}

	public ExcelCellFormat(String fontName, int fontSize, boolean bold,
			Color bgColor, Border border, BorderStyle borderStyle, HorizontalAlignment alignment, VerticalAlignment verticalAlignment, boolean overrideFormat, boolean isTimeUserTimezone,
			boolean isDateTimeUserTimezone) {
		this.fontName = fontName;
		this.fontSize = fontSize;
		this.bold = bold;
		this.bgColor = bgColor;
		this.border = border;
		this.borderStyle = borderStyle;
		this.alignment = alignment;
		this.verticalAlignment = verticalAlignment;
		this.overrideFormat = overrideFormat;
		this.isTimeUserTimezone = isTimeUserTimezone;
		this.isDateTimeUserTimezone = isDateTimeUserTimezone;
	}

	public Color getBgColor() {
		return bgColor;
	}

	public String getFontName() {
		return fontName;
	}

	public int getFontSize() {
		return fontSize;
	}

	public boolean isBold() {
		return bold;
	}

	public boolean isOverrideFormat() {
		return overrideFormat;
	}

	public void setBgColor(Color bgColor) {
		this.bgColor = bgColor;
	}

	public void setBold(boolean bold) {
		this.bold = bold;
	}

	public void setFontName(String fontName) {
		this.fontName = fontName;
	}

	public void setFontSize(int fontSize) {
		this.fontSize = fontSize;
	}

	public void setOverrideFormat(boolean overrideFormat) {
		this.overrideFormat = overrideFormat;
	}

	public boolean isTimeUserTimezone() {
		return isTimeUserTimezone;
	}

	public void setTimeUserTimezone(boolean isTimeUserTimezone) {
		this.isTimeUserTimezone = isTimeUserTimezone;
	}

	public boolean isDateTimeUserTimezone() {
		return isDateTimeUserTimezone;
	}

	public void setDateTimeUserTimezone(boolean isDateTimeUserTimezone) {
		this.isDateTimeUserTimezone = isDateTimeUserTimezone;
	}

	public Border getBorder() {
		return border;
	}

	public void setBorder(Border border) {
		this.border = border;
	}

	public BorderStyle getBorderStyle() {
		return borderStyle;
	}

	public void setBorderStyle(BorderStyle borderStyle) {
		this.borderStyle = borderStyle;
	}

	public HorizontalAlignment getAlignment() {
		return alignment;
	}

	public void setAlignment(HorizontalAlignment alignment) {
		this.alignment = alignment;
	}

	public VerticalAlignment getVerticalAlignment() {
		return verticalAlignment;
	}

	public void setVerticalAlignment(VerticalAlignment verticalAlignment) {
		this.verticalAlignment = verticalAlignment;
	}
}
