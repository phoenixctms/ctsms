package org.phoenixctms.ctsms.excel;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.TimeZone;

import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.EventImportance;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.HyperlinkModule;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.RandomizationMode;
import org.phoenixctms.ctsms.enumeration.Sex;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.util.AssociationPath;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.vo.FileOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;

import jxl.Cell;
import jxl.biff.DisplayFormat;
import jxl.format.Alignment;
import jxl.format.Border;
import jxl.format.BorderLineStyle;
import jxl.format.CellFormat;
import jxl.format.Colour;
import jxl.format.VerticalAlignment;
import jxl.write.NumberFormats;
import jxl.write.WritableCell;
import jxl.write.WritableCellFormat;
import jxl.write.WritableSheet;
import jxl.write.WriteException;

public final class ExcelUtil {

	public final static String DEFAULT_LABEL = "<label>";
	public final static String EXCEL_LINE_BREAK = "\n";
	public final static String EXCEL_HEADER_FOOTER_LINE_BREAK = "\n";
	public final static String EXCEL_DATE_PATTERN = "dd.MM.yyyy";
	public final static String EXCEL_DATE_TIME_PATTERN = "dd.MM.yyyy HH:mm";
	public final static String EXCEL_TIME_PATTERN = "HH:mm";
	public final static String EXCEL_DECIMAL_SEPARATOR = null;
	public final static String COLUMN_NAME_ASSOCIATION_PATH_SEPARATOR = AssociationPath.ASSOCIATION_PATH_SEPARATOR;
	public final static boolean COLUMN_NAME_LOWER_CASE_FIELD_NAMES = false;
	// http://office.microsoft.com/en-us/excel-help/excel-specifications-and-limits-HP005199291.aspx
	private final static int EXCEL_MAX_CELL_TEXT_LENGTH = 32737;
	private final static String BOOLEAN_TRUE = "\u2612"; //empty for jxl default
	private final static String BOOLEAN_FALSE = "\u2610"; //empty for jxl default
	private final static HashMap<Color, Colour> COLOR_MAPPING = new HashMap<Color, Colour>();
	static {
		// http://jexcelapi.sourceforge.net/resources/javadocs/2_6_10/docs/jxl/format/Colour.html
		// lighter JXL palette entries than the web/css colours for softer excel backgrounds
		COLOR_MAPPING.put(Color.LIGHTYELLOW, Colour.IVORY);
		COLOR_MAPPING.put(Color.YELLOW, Colour.VERY_LIGHT_YELLOW);
		COLOR_MAPPING.put(Color.ORANGE, Colour.LIGHT_ORANGE);
		COLOR_MAPPING.put(Color.DARKORANGE, Colour.LIGHT_ORANGE);
		COLOR_MAPPING.put(Color.SPRINGGREEN, Colour.LIGHT_GREEN);
		COLOR_MAPPING.put(Color.LIMEGREEN, Colour.LIGHT_GREEN);
		COLOR_MAPPING.put(Color.LIME, Colour.LIGHT_GREEN);
		COLOR_MAPPING.put(Color.TOMATO, Colour.CORAL);
		COLOR_MAPPING.put(Color.MEDIUMSEAGREEN, Colour.SEA_GREEN);
		COLOR_MAPPING.put(Color.RED, Colour.ROSE);
		COLOR_MAPPING.put(Color.ORANGERED, Colour.TAN);
		COLOR_MAPPING.put(Color.CYAN, Colour.LIGHT_TURQUOISE);
		COLOR_MAPPING.put(Color.LIGHTGRAY, Colour.GREY_25_PERCENT);
		COLOR_MAPPING.put(Color.GREEN, Colour.LIGHT_GREEN);
		COLOR_MAPPING.put(Color.GAINSBORO, Colour.GREY_50_PERCENT);
		COLOR_MAPPING.put(Color.SALMON, Colour.CORAL);
		COLOR_MAPPING.put(Color.LIGHTSKYBLUE, Colour.SKY_BLUE);
		COLOR_MAPPING.put(Color.OLIVE, Colour.GOLD);
		COLOR_MAPPING.put(Color.YELLOWGREEN, Colour.GOLD);
		COLOR_MAPPING.put(Color.KHAKI, Colour.VERY_LIGHT_YELLOW);
		COLOR_MAPPING.put(Color.ORCHID, Colour.ROSE);
	}

	private static void addCell(WritableCell cell, WritableSheet spreadSheet, int c, int r, ExcelCellFormat f) throws WriteException {
		if (cell != null) {
			if (!f.isOverrideFormat()) {
				WritableCellFormat cellFormat = getRowCellFormat(spreadSheet, c, r);
				if (cellFormat == null && (f.getBgColor() != null
						|| f.getBorder() != null
						|| f.getAlignment() != null
						|| f.getVerticalAlignment() != null)) {
					cellFormat = new WritableCellFormat();
				}
				if (f.getBgColor() != null) {
					setBgColor(cellFormat, f.getBgColor());
				}
				if (f.getBorder() != null) {
					setBorder(cellFormat, f.getBorder(), f.getBorderStyle());
				}
				if (f.getAlignment() != null) {
					setAlignment(cellFormat, f.getAlignment());
				}
				if (f.getVerticalAlignment() != null) {
					setVerticalAlignment(cellFormat, f.getVerticalAlignment());
				}
				if (cellFormat != null) {
					cell.setCellFormat(cellFormat);
				}
			}
			spreadSheet.addCell(cell);
		}
	}

	public static Colour convertColor(org.phoenixctms.ctsms.enumeration.Color color) {
		return COLOR_MAPPING.get(color);
	}

	private static WritableCell createCell(Class returnType, int c, int r, Object value, ExcelCellFormat f, HashMap<String, WritableCellFormat> cellFormats,
			boolean isUserTimezone, Boolean dateOnly) {
		if (returnType != null) {
			if (returnType.equals(String.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					try {
						cellFormat.setWrap(true);
					} catch (WriteException e) {
					}
					return new jxl.write.Label(c, r, CommonUtil.clipString((String) value, EXCEL_MAX_CELL_TEXT_LENGTH),
							cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, CommonUtil.clipString((String) value, EXCEL_MAX_CELL_TEXT_LENGTH));
				}
			} else if (returnType.equals(Long.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.INTEGER, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Number(c, r, ((Long) value).doubleValue(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Number(c, r, ((Long) value).doubleValue());
				}
			} else if (returnType.equals(java.lang.Long.TYPE)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.INTEGER, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Number(c, r, ((Long) value).doubleValue(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Number(c, r, ((Long) value).doubleValue());
				}
			} else if (returnType.equals(Integer.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.INTEGER, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Number(c, r, ((Integer) value).doubleValue(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Number(c, r, ((Integer) value).doubleValue());
				}
			} else if (returnType.equals(java.lang.Integer.TYPE)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.INTEGER, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Number(c, r, ((Integer) value).doubleValue(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Number(c, r, ((Integer) value).doubleValue());
				}
			} else if (returnType.equals(Boolean.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.DEFAULT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					boolean val = (java.lang.Boolean) value;
					if (val && CommonUtil.isEmptyString(BOOLEAN_TRUE)) {
						return new jxl.write.Boolean(c, r, true, cellFormat);
					} else if (!val && CommonUtil.isEmptyString(BOOLEAN_FALSE)) {
						return new jxl.write.Boolean(c, r, false, cellFormat);
					} else {
						return new jxl.write.Label(c, r, val ? BOOLEAN_TRUE : BOOLEAN_FALSE, cellFormat);
					}
					//return new jxl.write.Boolean(c, r, (java.lang.Boolean) value, cellFormat);
					//return new jxl.write.Label(c, r, (java.lang.Boolean) value ? "\u2612" : "\u2610", cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					boolean val = (java.lang.Boolean) value;
					if (val && CommonUtil.isEmptyString(BOOLEAN_TRUE)) {
						return new jxl.write.Boolean(c, r, true);
					} else if (!val && CommonUtil.isEmptyString(BOOLEAN_FALSE)) {
						return new jxl.write.Boolean(c, r, false);
					} else {
						return new jxl.write.Label(c, r, val ? BOOLEAN_TRUE : BOOLEAN_FALSE);
					}
					//return new jxl.write.Boolean(c, r, (java.lang.Boolean) value);
					//return new jxl.write.Label(c, r, (java.lang.Boolean) value ? "\u2612" : "\u2610");
				}
			} else if (returnType.equals(java.lang.Boolean.TYPE)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.DEFAULT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					boolean val = (java.lang.Boolean) value;
					if (val && CommonUtil.isEmptyString(BOOLEAN_TRUE)) {
						return new jxl.write.Boolean(c, r, true, cellFormat);
					} else if (!val && CommonUtil.isEmptyString(BOOLEAN_FALSE)) {
						return new jxl.write.Boolean(c, r, false, cellFormat);
					} else {
						return new jxl.write.Label(c, r, val ? BOOLEAN_TRUE : BOOLEAN_FALSE, cellFormat);
					}
					//return new jxl.write.Boolean(c, r, (java.lang.Boolean) value, cellFormat);
					//return new jxl.write.Label(c, r, (java.lang.Boolean) value ? "\u2611" : "\u2610", cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					boolean val = (java.lang.Boolean) value;
					if (val && CommonUtil.isEmptyString(BOOLEAN_TRUE)) {
						return new jxl.write.Boolean(c, r, true);
					} else if (!val && CommonUtil.isEmptyString(BOOLEAN_FALSE)) {
						return new jxl.write.Boolean(c, r, false);
					} else {
						return new jxl.write.Label(c, r, val ? BOOLEAN_TRUE : BOOLEAN_FALSE);
					}
					//return new jxl.write.Boolean(c, r, (java.lang.Boolean) value);
					//return new jxl.write.Label(c, r, (java.lang.Boolean) value ? "\u2611" : "\u2610");
				}
			} else if (returnType.equals(Float.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.FLOAT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Number(c, r, ((Float) value).doubleValue(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Number(c, r, floatToDouble((Float) value));
				}
			} else if (returnType.equals(java.lang.Float.TYPE)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.FLOAT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Number(c, r, ((Float) value).doubleValue(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Number(c, r, floatToDouble((Float) value));
				}
			} else if (returnType.equals(Double.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.FLOAT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Number(c, r, (Double) value, cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Number(c, r, (Double) value);
				}
			} else if (returnType.equals(java.lang.Double.TYPE)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.FLOAT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Number(c, r, (Double) value, cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Number(c, r, (Double) value);
				}
			} else if (returnType.equals(Date.class)
					|| returnType.equals(Timestamp.class) // should not be used by any out vo
					|| returnType.equals(Time.class)) { // should not be used by any out vo
				Date date = (Date) value;
				LocalDateTime wallClock = null;
				WritableCellFormat cellFormat = null;
				if (!Boolean.TRUE.equals(dateOnly) && value != null && DateCalc.isTime((Date) value)) {
					if (f.isOverrideFormat()) {
						//https://www.logikdev.com/2010/01/18/writablefont-doesnt-like-to-be-static/
						cellFormat = getRowCellFormat(new jxl.write.DateFormat(EXCEL_TIME_PATTERN), f, cellFormats);
					}
					if (isUserTimezone && f.isTimeUserTimezone()) {
						wallClock = toUserWallClock(date);
					}
				} else if (dateOnly != null ? !dateOnly : (value == null || DateCalc.isDatetime((Date) value))) {
					// without property metadata (dateOnly null), a value at 00:00 is taken as a date-only value
					if (f.isOverrideFormat()) {
						cellFormat = getRowCellFormat(new jxl.write.DateFormat(EXCEL_DATE_TIME_PATTERN), f, cellFormats);
					}
					if (isUserTimezone && f.isDateTimeUserTimezone()) {
						wallClock = toUserWallClock(date);
					}
				} else {
					// date-only values are calendar days: never shifted to the user's time zone
					if (f.isOverrideFormat()) {
						cellFormat = getRowCellFormat(new jxl.write.DateFormat(EXCEL_DATE_PATTERN), f, cellFormats);
					}
				}
				if (f.isOverrideFormat()) {
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					if (wallClock != null) {
						return createWallClockCell(c, r, wallClock, cellFormat);
					}
					return new jxl.write.DateTime(c, r, date, cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					if (wallClock != null) {
						return createWallClockCell(c, r, wallClock, null);
					}
					return new jxl.write.DateTime(c, r, date);
				}
			} else if (returnType.equals(LocalDateTime.class)) { // a wall clock time, e.g. a user time zone timestamp of an export column
				WritableCellFormat cellFormat = null;
				if (f.isOverrideFormat()) {
					cellFormat = getRowCellFormat(new jxl.write.DateFormat(EXCEL_DATE_TIME_PATTERN), f, cellFormats);
				}
				if (value == null) {
					return cellFormat != null ? new jxl.write.Blank(c, r, cellFormat) : new jxl.write.Blank(c, r);
				}
				return createWallClockCell(c, r, (LocalDateTime) value, cellFormat);
			} else if (returnType.equals(VariablePeriod.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((VariablePeriod) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((VariablePeriod) value).name());
				}
			} else if (returnType.equals(AuthenticationType.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((AuthenticationType) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((AuthenticationType) value).name());
				}
			} else if (returnType.equals(Sex.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((Sex) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((Sex) value).name());
				}
			} else if (returnType.equals(RandomizationMode.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((RandomizationMode) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((RandomizationMode) value).name());
				}
			} else if (returnType.equals(DBModule.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((DBModule) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((DBModule) value).name());
				}
			} else if (returnType.equals(HyperlinkModule.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((HyperlinkModule) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((HyperlinkModule) value).name());
				}
			} else if (returnType.equals(JournalModule.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((JournalModule) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((JournalModule) value).name());
				}
			} else if (returnType.equals(FileModule.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((FileModule) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((FileModule) value).name());
				}
			} else if (returnType.equals(Color.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((Color) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((Color) value).name());
				}
			} else if (returnType.equals(InputFieldType.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((InputFieldType) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((InputFieldType) value).name());
				}
			} else if (returnType.equals(EventImportance.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((EventImportance) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((EventImportance) value).name());
				}
			} else if (returnType.equals(JobStatus.class)) {
				if (f.isOverrideFormat()) {
					WritableCellFormat cellFormat = getRowCellFormat(NumberFormats.TEXT, f, cellFormats);
					if (value == null) {
						return new jxl.write.Blank(c, r, cellFormat);
					}
					return new jxl.write.Label(c, r, ((JobStatus) value).name(), cellFormat);
				} else {
					if (value == null) {
						return new jxl.write.Blank(c, r);
					}
					return new jxl.write.Label(c, r, ((JobStatus) value).name());
				}
			}
		}
		return null;
	}

	private static double floatToDouble(float value) {
		try {
			return Double.parseDouble(Float.toString(value));
		} catch (NumberFormatException e) {
			return ((Float) value).doubleValue();
		}
	}

	private static String getFormatCode(StringBuilder formatCode, DisplayFormat format, Color bgColor, Border border, Alignment alignemnt, VerticalAlignment verticalAlignment) {
		formatCode.append("-");
		if (format instanceof jxl.write.DateFormat) {
			formatCode.append("d");
			formatCode.append(format.hashCode());
		} else {
			formatCode.append(format.getFormatIndex());
		}
		if (bgColor != null) {
			formatCode.append("-");
			formatCode.append(bgColor.name());
		}
		if (border != null) {
			formatCode.append("-");
			formatCode.append(border.getDescription());
		}
		if (alignemnt != null) {
			formatCode.append("-");
			formatCode.append(alignemnt.getDescription());
		}
		if (verticalAlignment != null) {
			formatCode.append("-");
			formatCode.append(verticalAlignment.getDescription());
		}
		return formatCode.toString();
	}

	private static WritableCellFormat getCellFormat(DisplayFormat format, ExcelCellFormat f) {
		WritableCellFormat cellFormat = new WritableCellFormat(f.getFont(), format);
		if (f.getBgColor() != null) {
			setBgColor(cellFormat, f.getBgColor());
		}
		if (f.getBorder() != null) {
			setBorder(cellFormat, f.getBorder(), f.getBorderStyle());
		}
		if (f.getAlignment() != null) {
			setAlignment(cellFormat, f.getAlignment());
		}
		if (f.getVerticalAlignment() != null) {
			setVerticalAlignment(cellFormat, f.getVerticalAlignment());
		}
		return cellFormat;
	}

	private static WritableCellFormat getHeadCellFormat(ExcelCellFormat f, HashMap<String, WritableCellFormat> cellFormats) {
		WritableCellFormat cellFormat;
		String formatCode = getFormatCode(new StringBuilder("h"), NumberFormats.TEXT, f.getBgColor(), f.getBorder(), f.getAlignment(), f.getVerticalAlignment());
		if (!cellFormats.containsKey(formatCode)) {
			cellFormat = getCellFormat(NumberFormats.TEXT, f);
			cellFormats.put(formatCode, cellFormat);
		} else {
			cellFormat = cellFormats.get(formatCode);
		}
		return cellFormat;
	}

	private static WritableCellFormat getGroupLabelCellFormat(ExcelCellFormat f, HashMap<String, WritableCellFormat> cellFormats) {
		WritableCellFormat cellFormat;
		String formatCode = getFormatCode(new StringBuilder("g"), NumberFormats.TEXT, f.getBgColor(), f.getBorder(), f.getAlignment(), f.getVerticalAlignment());
		if (!cellFormats.containsKey(formatCode)) {
			cellFormat = getCellFormat(NumberFormats.TEXT, f);
			cellFormats.put(formatCode, cellFormat);
		} else {
			cellFormat = cellFormats.get(formatCode);
		}
		return cellFormat;
	}

	/**
	 * The wall clock time of a timestamp in the user's time zone, for excel cells (they have no time zone).
	 */
	public static LocalDateTime toUserWallClock(Date date) {
		if (date == null) {
			return null;
		}
		TimeZone timeZone = CoreUtil.getUserContext().getTimeZone();
		return LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), (timeZone != null ? timeZone : TimeZone.getDefault()).toZoneId());
	}

	// written as UTC fields with the GMT flag, so no time zone changes the wall clock time (a wall clock time in a DST gap of the system time zone would move by an hour)
	private static WritableCell createWallClockCell(int c, int r, LocalDateTime wallClock, WritableCellFormat cellFormat) {
		Date gmtDate = Date.from(wallClock.toInstant(ZoneOffset.UTC));
		if (cellFormat != null) {
			return new jxl.write.DateTime(c, r, gmtDate, cellFormat, jxl.write.DateTime.GMT);
		}
		return new jxl.write.DateTime(c, r, gmtDate, jxl.write.DateTime.GMT);
	}

	private static WritableCellFormat getRowCellFormat(DisplayFormat format, ExcelCellFormat f, HashMap<String, WritableCellFormat> cellFormats) {
		WritableCellFormat cellFormat;
		String formatCode = getFormatCode(new StringBuilder("r"), format, f.getBgColor(), f.getBorder(), f.getAlignment(), f.getVerticalAlignment());
		if (!cellFormats.containsKey(formatCode)) {
			cellFormat = getCellFormat(format, f);
			cellFormats.put(formatCode, cellFormat);
		} else {
			cellFormat = cellFormats.get(formatCode);
		}
		return cellFormat;
	}

	private static WritableCellFormat getRowCellFormat(WritableSheet spreadSheet, int c, int r) {
		if (spreadSheet != null) {
			Cell cell = spreadSheet.getCell(c, r);
			if (cell != null) {
				CellFormat cellFormat = cell.getCellFormat();
				if (cellFormat != null) {
					return new WritableCellFormat(cellFormat);
				}
			}
		}
		return null;
	}

	public static boolean isWriteableType(Class returnType, HashMap<String, WritableCellFormat> cellFormats) {
		return createCell(returnType, 0, 0, null, ExcelCellFormat.getDefaultRowFormat(), cellFormats, false, null) != null;
	}

	public static String selectionSetValuesToString(Collection<InputFieldSelectionSetValueOutVO> selectionSetValues) {
		StringBuilder sb = new StringBuilder();
		if (selectionSetValues != null && selectionSetValues.size() > 0) {
			Iterator<InputFieldSelectionSetValueOutVO> it = selectionSetValues.iterator();
			while (it.hasNext()) {
				InputFieldSelectionSetValueOutVO selectionSetValue = it.next();
				if (sb.length() > 0) {
					sb.append(EXCEL_LINE_BREAK);
				}
				if (selectionSetValue != null) {
					String value = selectionSetValue.getValue();
					if (value != null && value.length() > 0) {
						sb.append(value);
					}
				}
			}
		}
		return sb.toString();
	}

	public static String fileValueToString(FileOutVO fileValue) {
		if (fileValue != null) {
			User user = CoreUtil.getUser();
			return fileValue.getFileName() + " (" + CommonUtil.humanReadableByteCount(fileValue.getSize(), user != null ? user.getDecimalSeparator() : null) + ")";
		}
		return null;
	}

	private static void setBgColor(WritableCellFormat cellFormat, Color bgColor) {
		Colour colour = convertColor(bgColor);
		if (colour != null) {
			try {
				cellFormat.setBackground(colour);
			} catch (WriteException e) {
			}
		}
	}

	private static void setBorder(WritableCellFormat cellFormat, Border border, BorderLineStyle borderStyle) {
		try {
			cellFormat.setBorder(border, borderStyle != null ? borderStyle : BorderLineStyle.THIN);
		} catch (WriteException e) {
		}
	}

	private static void setAlignment(WritableCellFormat cellFormat, Alignment alignment) {
		try {
			cellFormat.setAlignment(alignment);
		} catch (WriteException e) {
		}
	}

	private static void setVerticalAlignment(WritableCellFormat cellFormat, VerticalAlignment verticalAlignment) {
		try {
			cellFormat.setVerticalAlignment(verticalAlignment);
		} catch (WriteException e) {
		}
	}

	public static void writeCell(WritableSheet spreadSheet, int c, int r, Class returnType, Object value, ExcelCellFormat f, HashMap<String, WritableCellFormat> cellFormats,
			boolean isUserTimezone)
			throws Exception {
		writeCell(spreadSheet, c, r, returnType, value, f, cellFormats, isUserTimezone, null);
	}

	/**
	 * @param dateOnly whether a Date value is a date-only value (see DateOnlyFields), null to take values at 00:00 as date-only
	 */
	public static void writeCell(WritableSheet spreadSheet, int c, int r, Class returnType, Object value, ExcelCellFormat f, HashMap<String, WritableCellFormat> cellFormats,
			boolean isUserTimezone, Boolean dateOnly)
			throws Exception {
		if (spreadSheet != null) {
			WritableCell cell = createCell(returnType, c, r, value, f, cellFormats, isUserTimezone, dateOnly);
			addCell(cell, spreadSheet, c, r, f);
		}
	}

	public static void writeHead(WritableSheet spreadSheet, int c, int r, String columnName, ExcelCellFormat f, HashMap<String, WritableCellFormat> cellFormats) throws Exception {
		if (spreadSheet != null) {
			WritableCell cell;
			if (f.isOverrideFormat()) {
				cell = new jxl.write.Label(c, r, columnName, getHeadCellFormat(f, cellFormats));
			} else {
				cell = new jxl.write.Label(c, r, columnName);
			}
			addCell(cell, spreadSheet, c, r, f);
		}
	}

	public static void writeGroupLabel(WritableSheet spreadSheet, int c, int r, String group, ExcelCellFormat f, HashMap<String, WritableCellFormat> cellFormats) throws Exception {
		if (spreadSheet != null) {
			WritableCell cell;
			if (f.isOverrideFormat()) {
				cell = new jxl.write.Label(c, r, group, getGroupLabelCellFormat(f, cellFormats));
			} else {
				cell = new jxl.write.Label(c, r, group);
			}
			addCell(cell, spreadSheet, c, r, f);
		}
	}

	private ExcelUtil() {
	}
}
