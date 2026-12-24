package org.phoenixctms.ctsms.fileprocessors.xls;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.phoenixctms.ctsms.util.CommonUtil;

/**
 * Reads the cells of a setup spreadsheet (.xls or .xlsx, recognized by the content) as texts.
 */
public final class XlsReader implements AutoCloseable {

	private static final String GENERAL_FORMAT = "General";
	private final Workbook workbook;
	private final Charset charset;
	private final DataFormatter formatter;

	/**
	 * @param encoding the encoding of the texts an .xls file stores as single bytes, or null for the default. An .xlsx file
	 *            does not need it.
	 */
	public XlsReader(byte[] data, String encoding) throws IOException {
		charset = Charset.forName(CommonUtil.isEmptyString(encoding) ? CommonUtil.XLS_ENCODING : encoding);
		workbook = WorkbookFactory.create(new ByteArrayInputStream(data));
		formatter = new DataFormatter(Locale.ENGLISH); // the rows are parsed with a decimal point
		formatter.setUseCachedValuesForFormulaCells(true);
	}

	@Override
	public void close() throws IOException {
		workbook.close();
	}

	/**
	 * @return the sheet, or null if there is none of that name
	 */
	public Sheet getSheet(String name) {
		return workbook.getSheet(name);
	}

	/**
	 * @return the sheet, or null if there are fewer sheets
	 */
	public Sheet getSheet(int index) {
		return index >= 0 && index < workbook.getNumberOfSheets() ? workbook.getSheetAt(index) : null;
	}

	public static int getRowCount(Sheet sheet) {
		return sheet.getLastRowNum() + 1;
	}

	/**
	 * @return the texts of the cells up to the last one of the row, empty if there is no such row
	 */
	public String[] getRow(Sheet sheet, int index) {
		Row row = sheet.getRow(index);
		if (row == null || row.getLastCellNum() < 0) {
			return new String[0];
		}
		String[] values = new String[row.getLastCellNum()];
		for (int i = 0; i < values.length; i++) {
			values[i] = getText(row.getCell(i));
		}
		return values;
	}

	private String getText(Cell cell) {
		if (cell == null) {
			return "";
		}
		CellType type = CellType.FORMULA.equals(cell.getCellType()) ? cell.getCachedFormulaResultType() : cell.getCellType();
		switch (type) {
			case STRING:
				return decode(cell.getStringCellValue());
			case BOOLEAN:
				return Boolean.toString(cell.getBooleanCellValue());
			case NUMERIC:
				if (GENERAL_FORMAT.equalsIgnoreCase(cell.getCellStyle().getDataFormatString())) {
					return NumberToTextConverter.toText(cell.getNumericCellValue()); // all digits, not only those Excel shows
				}
				return formatter.formatCellValue(cell);
			case ERROR:
				return formatter.formatCellValue(cell);
			default:
				return "";
		}
	}

	// poi reads the single byte texts of .xls files as Latin-1:
	private String decode(String text) {
		if (!(workbook instanceof HSSFWorkbook)) {
			return text;
		}
		boolean ascii = true;
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c > 0xff) {
				return text; // not stored as single bytes
			}
			ascii &= c < 0x80;
		}
		if (ascii) {
			return text;
		}
		try {
			return charset.newDecoder().decode(ByteBuffer.wrap(text.getBytes(StandardCharsets.ISO_8859_1))).toString();
		} catch (CharacterCodingException e) {
			return text;
		}
	}
}
