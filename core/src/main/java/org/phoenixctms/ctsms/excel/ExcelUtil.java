package org.phoenixctms.ctsms.excel;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

import javax.xml.namespace.QName;

import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.FontScheme;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.PageMargin;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.xmlbeans.XmlCursor;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTSheetFormatPr;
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
import org.phoenixctms.ctsms.excel.ExcelCellFormat.Border;
import org.phoenixctms.ctsms.vo.FileOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;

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
	private final static String BOOLEAN_TRUE = "\u2612"; //empty for the excel boolean
	private final static String BOOLEAN_FALSE = "\u2610"; //empty for the excel boolean
	private final static int EXCEL_MIN_YEAR = 1900; // earlier dates are written as text
	private final static float DEFAULT_ROW_HEIGHT = 12.75f; // of the normal font
	private final static short SHORT_DATE_FORMAT = 14; // the short date of the regional settings
	private final static String STYLE_TYPE_ROW = "r";
	// written by excel, which takes the row heights of the file as fitted already then
	private final static QName ROW_HEIGHTS_FITTED_ATTRIBUTE = new QName("http://schemas.microsoft.com/office/spreadsheetml/2009/9/ac", "dyDescent");
	private final static Set<Class> TEXT_TYPES = Set.of(String.class, VariablePeriod.class, AuthenticationType.class, Sex.class, RandomizationMode.class, DBModule.class,
			HyperlinkModule.class, JournalModule.class, FileModule.class, Color.class, InputFieldType.class, EventImportance.class, JobStatus.class);
	private final static Set<Class> INTEGER_TYPES = Set.of(Long.class, Long.TYPE, Integer.class, Integer.TYPE);
	private final static Set<Class> FLOAT_TYPES = Set.of(Float.class, Float.TYPE, Double.class, Double.TYPE);
	private final static Set<Class> BOOLEAN_TYPES = Set.of(Boolean.class, Boolean.TYPE);
	private final static Set<Class> DATE_TYPES = Set.of(Date.class, Timestamp.class, Time.class); // the sql types should not be used by any out vo
	private final static HashMap<Color, IndexedColors> COLOR_MAPPING = new HashMap<Color, IndexedColors>();
	static {
		// lighter entries of the excel 2003 palette than the web/css colours for softer excel backgrounds
		COLOR_MAPPING.put(Color.LIGHTYELLOW, IndexedColors.LEMON_CHIFFON);
		COLOR_MAPPING.put(Color.YELLOW, IndexedColors.LIGHT_YELLOW);
		COLOR_MAPPING.put(Color.ORANGE, IndexedColors.LIGHT_ORANGE);
		COLOR_MAPPING.put(Color.DARKORANGE, IndexedColors.LIGHT_ORANGE);
		COLOR_MAPPING.put(Color.SPRINGGREEN, IndexedColors.LIGHT_GREEN);
		COLOR_MAPPING.put(Color.LIMEGREEN, IndexedColors.LIGHT_GREEN);
		COLOR_MAPPING.put(Color.LIME, IndexedColors.LIGHT_GREEN);
		COLOR_MAPPING.put(Color.TOMATO, IndexedColors.CORAL);
		COLOR_MAPPING.put(Color.MEDIUMSEAGREEN, IndexedColors.SEA_GREEN);
		COLOR_MAPPING.put(Color.RED, IndexedColors.ROSE);
		COLOR_MAPPING.put(Color.ORANGERED, IndexedColors.TAN);
		COLOR_MAPPING.put(Color.CYAN, IndexedColors.LIGHT_TURQUOISE);
		COLOR_MAPPING.put(Color.LIGHTGRAY, IndexedColors.GREY_25_PERCENT);
		COLOR_MAPPING.put(Color.GREEN, IndexedColors.LIGHT_GREEN);
		COLOR_MAPPING.put(Color.GAINSBORO, IndexedColors.GREY_50_PERCENT);
		COLOR_MAPPING.put(Color.SALMON, IndexedColors.CORAL);
		COLOR_MAPPING.put(Color.LIGHTSKYBLUE, IndexedColors.SKY_BLUE);
		COLOR_MAPPING.put(Color.OLIVE, IndexedColors.GOLD);
		COLOR_MAPPING.put(Color.YELLOWGREEN, IndexedColors.GOLD);
		COLOR_MAPPING.put(Color.KHAKI, IndexedColors.LIGHT_YELLOW);
		COLOR_MAPPING.put(Color.ORCHID, IndexedColors.ROSE);
	}

	public static IndexedColors convertColor(org.phoenixctms.ctsms.enumeration.Color color) {
		return COLOR_MAPPING.get(color);
	}

	private enum CellKind {

		TEXT("@", null),
		GENERAL("General", null),
		INTEGER("0", null),
		FLOAT("0.00", null),
		DATE("dd\\.mm\\.yyyy", EXCEL_DATE_PATTERN),
		DATE_TIME("dd\\.mm\\.yyyy\\ hh:mm", EXCEL_DATE_TIME_PATTERN),
		TIME("hh:mm", EXCEL_TIME_PATTERN);

		private final String dataFormat; // format code of excel
		private final DateTimeFormatter dateTimeFormatter;

		private CellKind(String dataFormat, String dateTimePattern) {
			this.dataFormat = dataFormat;
			this.dateTimeFormatter = dateTimePattern != null ? DateTimeFormatter.ofPattern(dateTimePattern) : null;
		}
	}

	private static CellKind getCellKind(Class returnType, Object value, Boolean dateOnly) {
		if (returnType == null) {
			return null;
		} else if (TEXT_TYPES.contains(returnType)) {
			return CellKind.TEXT;
		} else if (INTEGER_TYPES.contains(returnType)) {
			return CellKind.INTEGER;
		} else if (FLOAT_TYPES.contains(returnType)) {
			return CellKind.FLOAT;
		} else if (BOOLEAN_TYPES.contains(returnType)) {
			return CellKind.GENERAL;
		} else if (LocalDateTime.class.equals(returnType)) { // a wall clock time, e.g. a user time zone timestamp of an export column
			return CellKind.DATE_TIME;
		} else if (DATE_TYPES.contains(returnType)) {
			if (!Boolean.TRUE.equals(dateOnly) && value != null && DateCalc.isTime((Date) value)) {
				return CellKind.TIME;
			} else if (dateOnly != null ? !dateOnly : (value == null || DateCalc.isDatetime((Date) value))) {
				// without property metadata (dateOnly null), a value at 00:00 is taken as a date-only value
				return CellKind.DATE_TIME;
			}
			return CellKind.DATE;
		}
		return null;
	}

	private static LocalDateTime getWallClock(CellKind kind, Object value, ExcelCellFormat f, boolean isUserTimezone) {
		if (value instanceof LocalDateTime) {
			return (LocalDateTime) value;
		}
		if (isUserTimezone && (CellKind.TIME.equals(kind) && f.isTimeUserTimezone() || CellKind.DATE_TIME.equals(kind) && f.isDateTimeUserTimezone())) {
			return toUserWallClock((Date) value);
		}
		// date-only values are calendar days: never shifted to the user's time zone
		return toWallClock((Date) value, TimeZone.getDefault());
	}

	private static Cell createCell(Sheet spreadSheet, int c, int r) {
		if (r > SpreadsheetVersion.EXCEL2007.getLastRowIndex()) {
			throw new IllegalArgumentException("too many rows for an excel sheet, the limit is " + SpreadsheetVersion.EXCEL2007.getMaxRows());
		}
		Row row = spreadSheet.getRow(r);
		if (row == null) {
			row = spreadSheet.createRow(r);
		}
		Cell cell = row.getCell(c);
		if (cell == null) {
			return row.createCell(c);
		}
		if (CellType.FORMULA.equals(cell.getCellType())) { // of the template, it would replace the value when excel calculates
			if (cell.isPartOfArrayFormulaGroup()) {
				spreadSheet.removeArrayFormula(cell); // of all its cells, a part of it cannot be replaced
			} else {
				cell.removeFormula();
			}
		}
		return cell;
	}

	/**
	 * @return the text excel shows (for the column width)
	 */
	private static String setValue(Cell cell, CellKind kind, Object value, ExcelCellFormat f, boolean isUserTimezone) {
		if (value == null) {
			cell.setBlank();
			return null;
		}
		String text;
		switch (kind) {
			case INTEGER:
				cell.setCellValue(((Number) value).doubleValue());
				return value.toString();
			case FLOAT:
				cell.setCellValue(value instanceof Float ? floatToDouble((Float) value) : ((Number) value).doubleValue());
				return f.isOverrideFormat() ? String.format(Locale.ROOT, "%.2f", ((Number) value).doubleValue()) : value.toString();
			case GENERAL:
				text = (Boolean) value ? BOOLEAN_TRUE : BOOLEAN_FALSE;
				if (CommonUtil.isEmptyString(text)) {
					cell.setCellValue((Boolean) value);
					return value.toString();
				}
				break;
			case DATE:
			case DATE_TIME:
			case TIME:
				LocalDateTime wallClock = getWallClock(kind, value, f, isUserTimezone);
				text = kind.dateTimeFormatter.format(wallClock);
				if (wallClock.getYear() >= EXCEL_MIN_YEAR) {
					cell.setCellValue(wallClock);
					return text;
				}
				break;
			default:
				text = CommonUtil.clipString(value instanceof Enum ? ((Enum) value).name() : (String) value, EXCEL_MAX_CELL_TEXT_LENGTH);
				break;
		}
		cell.setCellValue(text);
		return text;
	}

	private static String write(Sheet spreadSheet, int c, int r, String styleType, CellKind kind, Object value, ExcelCellFormat f, HashMap<String, CellStyle> cellFormats,
			boolean isUserTimezone) {
		Cell cell = createCell(spreadSheet, c, r);
		cell.setCellStyle(f.isOverrideFormat() ? getCellStyle(spreadSheet.getWorkbook(), styleType, kind, f, cellFormats)
				: getTemplateCellStyle(spreadSheet.getWorkbook(), cell.getCellStyle(), kind, f, cellFormats));
		return setValue(cell, kind, value, f, isUserTimezone);
	}

	private static double floatToDouble(float value) {
		try {
			return Double.parseDouble(Float.toString(value));
		} catch (NumberFormatException e) {
			return ((Float) value).doubleValue();
		}
	}

	private static String getFormatCode(String prefix, CellKind kind, ExcelCellFormat f) {
		return prefix + "-" + kind + "-" + f.getBgColor() + "-" + f.getBorder() + "-" + f.getAlignment() + "-" + f.getVerticalAlignment();
	}

	private static CellStyle getCellStyle(Workbook workbook, String type, CellKind kind, ExcelCellFormat f, HashMap<String, CellStyle> cellFormats) {
		return cellFormats.computeIfAbsent(getFormatCode(type, kind, f), formatCode -> {
			CellStyle cellStyle = workbook.createCellStyle();
			cellStyle.setFont(getFont(workbook, f.getFontName(), f.getFontSize(), f.isBold()));
			cellStyle.setDataFormat(workbook.createDataFormat().getFormat(kind.dataFormat));
			cellStyle.setWrapText(STYLE_TYPE_ROW.equals(type) && CellKind.TEXT.equals(kind));
			applyFormat(cellStyle, f);
			return cellStyle;
		});
	}

	/**
	 * The format of the cell in the template, with the colour, border and alignments of the settings.
	 */
	private static CellStyle getTemplateCellStyle(Workbook workbook, CellStyle templateCellStyle, CellKind kind, ExcelCellFormat f, HashMap<String, CellStyle> cellFormats) {
		return cellFormats.computeIfAbsent(getFormatCode("t" + templateCellStyle.getIndex(), kind, f), formatCode -> {
			CellStyle cellStyle = workbook.createCellStyle();
			cellStyle.cloneStyleFrom(templateCellStyle);
			if (templateCellStyle.getIndex() == 0) { // no cell in the template
				cellStyle.setFont(getFont(workbook, ExcelCellFormat.NORMAL_FONT_NAME, ExcelCellFormat.NORMAL_FONT_SIZE, false));
			}
			if (kind.dateTimeFormatter != null && cellStyle.getDataFormat() == 0) { // a date would show as a number
				if (templateCellStyle.getIndex() == 0 && !CellKind.TIME.equals(kind)) {
					cellStyle.setDataFormat(SHORT_DATE_FORMAT);
				} else {
					cellStyle.setDataFormat(workbook.createDataFormat().getFormat(kind.dataFormat));
				}
			}
			applyFormat(cellStyle, f);
			return cellStyle;
		});
	}

	private static Font getFont(Workbook workbook, String name, int size, boolean bold) {
		Font font = workbook.findFont(bold, IndexedColors.BLACK.getIndex(), (short) (size * Font.TWIPS_PER_POINT), name, false, false, Font.SS_NONE, Font.U_NONE);
		if (font == null) {
			font = workbook.createFont();
			font.setFontName(name);
			font.setFontHeightInPoints((short) size);
			font.setBold(bold);
		}
		return font;
	}

	/**
	 * The font of the "Normal" style, which excel takes for the row heights and the unit of the column widths.
	 */
	static void setNormalFont(XSSFWorkbook workbook) {
		XSSFFont font = workbook.getFontAt(0);
		font.setFontName(ExcelCellFormat.NORMAL_FONT_NAME);
		font.setFontHeightInPoints((short) ExcelCellFormat.NORMAL_FONT_SIZE);
		font.setScheme(FontScheme.NONE);
	}

	/**
	 * Lets excel fit the height of the rows to their text when the file is opened (rows with a fixed height keep it).
	 */
	static void setAutoRowHeights(Sheet spreadSheet) {
		XSSFSheet sheet = spreadSheet instanceof SXSSFSheet ? ((SXSSFSheet) spreadSheet).getWorkbook().getXSSFWorkbook().getSheet(spreadSheet.getSheetName())
				: (XSSFSheet) spreadSheet;
		CTSheetFormatPr format = sheet.getCTWorksheet().getSheetFormatPr();
		if (format != null) {
			if (format.isSetCustomHeight()) { // set by poi together with the default height
				format.unsetCustomHeight();
			}
			try (XmlCursor cursor = format.newCursor()) {
				cursor.removeAttribute(ROW_HEIGHTS_FITTED_ATTRIBUTE);
			}
		}
	}

	static void setPageDefaults(Sheet spreadSheet) {
		spreadSheet.setDefaultRowHeightInPoints(DEFAULT_ROW_HEIGHT);
		spreadSheet.getPrintSetup().setPaperSize(PrintSetup.A4_PAPERSIZE);
		spreadSheet.setMargin(PageMargin.LEFT, 0.75);
		spreadSheet.setMargin(PageMargin.RIGHT, 0.75);
		spreadSheet.setMargin(PageMargin.TOP, 1.0);
		spreadSheet.setMargin(PageMargin.BOTTOM, 1.0);
		spreadSheet.setMargin(PageMargin.HEADER, 0.5);
		spreadSheet.setMargin(PageMargin.FOOTER, 0.5);
	}

	private static LocalDateTime toWallClock(Date date, TimeZone timeZone) {
		return LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), timeZone.toZoneId());
	}

	/**
	 * The wall clock time of a timestamp in the user's time zone, for excel cells (they have no time zone).
	 */
	public static LocalDateTime toUserWallClock(Date date) {
		if (date == null) {
			return null;
		}
		TimeZone timeZone = CoreUtil.getUserContext().getTimeZone();
		return toWallClock(date, timeZone != null ? timeZone : TimeZone.getDefault());
	}

	public static boolean isWriteableType(Class returnType) {
		return getCellKind(returnType, null, null) != null;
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

	private static void applyFormat(CellStyle cellStyle, ExcelCellFormat f) {
		IndexedColors color = f.getBgColor() != null ? convertColor(f.getBgColor()) : null;
		if (color != null) {
			// as RGB: a template can have a palette of its own
			byte[] rgb = DefaultIndexedColorMap.getDefaultRGB(color.getIndex());
			((XSSFCellStyle) cellStyle).setFillForegroundColor(new XSSFColor(rgb, null));
			cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		}
		if (f.getBorder() != null) {
			setBorder(cellStyle, f.getBorder(), f.getBorderStyle() != null ? f.getBorderStyle() : BorderStyle.THIN);
		}
		if (f.getAlignment() != null) {
			cellStyle.setAlignment(f.getAlignment());
		}
		if (f.getVerticalAlignment() != null) {
			cellStyle.setVerticalAlignment(f.getVerticalAlignment());
		}
	}

	private static void setBorder(CellStyle cellStyle, Border border, BorderStyle borderStyle) {
		boolean all = Border.ALL.equals(border) || Border.NONE.equals(border);
		BorderStyle style = Border.NONE.equals(border) ? BorderStyle.NONE : borderStyle;
		short black = IndexedColors.BLACK.getIndex();
		if (all || Border.TOP.equals(border)) {
			cellStyle.setBorderTop(style);
			cellStyle.setTopBorderColor(black);
		}
		if (all || Border.BOTTOM.equals(border)) {
			cellStyle.setBorderBottom(style);
			cellStyle.setBottomBorderColor(black);
		}
		if (all || Border.LEFT.equals(border)) {
			cellStyle.setBorderLeft(style);
			cellStyle.setLeftBorderColor(black);
		}
		if (all || Border.RIGHT.equals(border)) {
			cellStyle.setBorderRight(style);
			cellStyle.setRightBorderColor(black);
		}
	}

	public static String writeCell(Sheet spreadSheet, int c, int r, Class returnType, Object value, ExcelCellFormat f, HashMap<String, CellStyle> cellFormats,
			boolean isUserTimezone)
			throws Exception {
		return writeCell(spreadSheet, c, r, returnType, value, f, cellFormats, isUserTimezone, null);
	}

	/**
	 * @param dateOnly whether a Date value is a date-only value (see DateOnlyFields), null to take values at 00:00 as date-only
	 * @return the text excel shows
	 */
	public static String writeCell(Sheet spreadSheet, int c, int r, Class returnType, Object value, ExcelCellFormat f, HashMap<String, CellStyle> cellFormats,
			boolean isUserTimezone, Boolean dateOnly)
			throws Exception {
		CellKind kind = getCellKind(returnType, value, dateOnly);
		return kind != null ? write(spreadSheet, c, r, STYLE_TYPE_ROW, kind, value, f, cellFormats, isUserTimezone) : null;
	}

	public static String writeHead(Sheet spreadSheet, int c, int r, String columnName, ExcelCellFormat f, HashMap<String, CellStyle> cellFormats) throws Exception {
		return write(spreadSheet, c, r, "h", CellKind.TEXT, columnName, f, cellFormats, false);
	}

	public static String writeGroupLabel(Sheet spreadSheet, int c, int r, String group, ExcelCellFormat f, HashMap<String, CellStyle> cellFormats) throws Exception {
		return write(spreadSheet, c, r, "g", CellKind.TEXT, group, f, cellFormats, false);
	}

	private ExcelUtil() {
	}
}
