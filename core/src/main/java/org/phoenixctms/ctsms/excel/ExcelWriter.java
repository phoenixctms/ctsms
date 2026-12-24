package org.phoenixctms.ctsms.excel;

import org.apache.poi.ss.usermodel.Workbook;
import org.phoenixctms.ctsms.enumeration.Color;

public interface ExcelWriter {

	public String getColumnTitle(String l10nKey);

	public String getTemplateFileName() throws Exception;

	public void init() throws Exception;

	public Color voToRowColor(Object vo);

	public Color voToCellColor(Object vo, String columnName);

	public void writeSpreadSheets(Workbook workbook) throws Exception;
}
