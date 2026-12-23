package org.phoenixctms.ctsms.excel;

import java.util.HashMap;
import java.util.Map;

import org.apache.poi.ss.usermodel.Sheet;

/**
 * Column widths from the longest text of each column. Unlike the auto-size of POI, this needs neither the fonts on the server
 * nor the rows in memory.
 */
public class ExcelColumnWidths {

	private final static int WIDTH_UNITS_PER_CHAR = 256;
	private final static int MAX_CHARS = 255; // limit of excel
	private final static int NORMAL_FONT_SIZE = ExcelCellFormat.NORMAL_FONT_SIZE;
	private final static int EXTRA_CHARS = 1; // the cell margin
	private final static int BOLD_EXTRA_CHARS = 2;
	private final HashMap<Integer, Integer> widths = new HashMap<Integer, Integer>();

	public void add(int c, String text, ExcelCellFormat f) {
		if (text != null && text.length() > 0) {
			int chars = 0;
			for (String line : text.split(ExcelUtil.EXCEL_LINE_BREAK)) {
				chars = Math.max(chars, line.length());
			}
			int fontSize = f.isOverrideFormat() ? f.getFontSize() : NORMAL_FONT_SIZE;
			chars += f.isOverrideFormat() && f.isBold() ? BOLD_EXTRA_CHARS : EXTRA_CHARS;
			widths.merge(c, Math.min(MAX_CHARS * WIDTH_UNITS_PER_CHAR, chars * fontSize * WIDTH_UNITS_PER_CHAR / NORMAL_FONT_SIZE), Math::max);
		}
	}

	public void apply(Sheet spreadSheet) {
		for (Map.Entry<Integer, Integer> width : widths.entrySet()) {
			spreadSheet.setColumnWidth(width.getKey(), width.getValue());
		}
	}
}
