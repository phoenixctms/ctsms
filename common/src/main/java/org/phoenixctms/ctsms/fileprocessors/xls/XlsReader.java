package org.phoenixctms.ctsms.fileprocessors.xls;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.apache.poi.hssf.record.SSTRecord;
import org.apache.poi.hssf.record.common.UnicodeString;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.openxml4j.util.ZipSecureFile;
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
	private static final double MAX_WHOLE_NUMBER = 1e18; // fits a long
	static {
		// poi refuses files that compress to less than 1%, which setups with repeating texts can reach. Limit the size instead:
		ZipSecureFile.setMinInflateRatio(0.0d);
		ZipSecureFile.setMaxEntrySize(XlsArchive.DEFAULT_SIZE_LIMIT);
	}
	private final Workbook workbook;
	private final Charset charset;
	private final DataFormatter formatter;
	private final Set<String> wideTexts; // Latin-1 texts an .xls file stores with two bytes per character

	/**
	 * @param encoding the encoding of the texts an .xls file stores as single bytes, or null for the default. An .xlsx file
	 *            does not need it.
	 */
	public XlsReader(byte[] data, String encoding) throws IOException {
		charset = Charset.forName(CommonUtil.isEmptyString(encoding) ? CommonUtil.XLS_ENCODING : encoding);
		workbook = WorkbookFactory.create(new ByteArrayInputStream(data));
		wideTexts = getWideTexts(workbook);
		formatter = new DataFormatter(Locale.ENGLISH); // the rows are parsed with a decimal point
		formatter.setUseCachedValuesForFormulaCells(true);
	}

	private static Set<String> getWideTexts(Workbook workbook) {
		Set<String> texts = new HashSet<String>();
		if (workbook instanceof HSSFWorkbook) {
			SSTRecord record = (SSTRecord) ((HSSFWorkbook) workbook).getInternalWorkbook().findFirstRecordBySid(SSTRecord.sid);
			for (int i = 0; record != null && i < record.getNumUniqueStrings(); i++) {
				UnicodeString text = record.getString(i);
				if ((text.getOptionFlags() & 1) != 0 && isLatin1(text.getString())) {
					texts.add(text.getString());
				}
			}
		}
		return texts;
	}

	private static boolean isLatin1(String text) {
		return text.chars().allMatch(c -> c <= 0xff);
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
					double number = cell.getNumericCellValue();
					if (number == Math.rint(number) && Math.abs(number) < MAX_WHOLE_NUMBER) {
						return Long.toString((long) number);
					}
					return NumberToTextConverter.toText(number); // all digits, not only those Excel shows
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
		if (!(workbook instanceof HSSFWorkbook) || !isLatin1(text) || wideTexts.contains(text) || text.chars().allMatch(c -> c < 0x80)) {
			return text;
		}
		try {
			return charset.newDecoder().decode(ByteBuffer.wrap(text.getBytes(StandardCharsets.ISO_8859_1))).toString();
		} catch (CharacterCodingException e) {
			return text;
		}
	}
}
