package org.phoenixctms.ctsms.excel;

import org.apache.poi.ss.usermodel.Workbook;
import org.phoenixctms.ctsms.enumeration.Color;

public interface ExcelWriter {

	public String getColumnTitle(String l10nKey);

	/**
	 * The department whose settings apply, null for the settings of the files. A template given as "file:..." is a
	 * file of this department.
	 */
	public Long getDepartmentId();

	/**
	 * The path of the template on the server, or "file:&lt;logical path&gt;&lt;file name&gt;" for a file of the
	 * department (see DepartmentFiles). Empty for none.
	 */
	public String getTemplateFileName() throws Exception;

	public void init() throws Exception;

	public Color voToRowColor(Object vo);

	public Color voToCellColor(Object vo, String columnName);

	public void writeSpreadSheets(Workbook workbook) throws Exception;
}
