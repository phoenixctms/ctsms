package org.phoenixctms.ctsms.excel;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.TreeSet;
import java.util.Iterator;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.WorkbookUtil;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.util.CommonUtil;

public abstract class WorkbookWriter implements ExcelWriter, ExcelOutput {

	protected final static HashMap<String, Integer> getColumnIndexMap(ArrayList<String> columns) {
		if (columns != null) {
			HashMap<String, Integer> map = new HashMap<String, Integer>(columns.size());
			Iterator<String> it = columns.iterator();
			int i = 0;
			while (it.hasNext()) {
				map.put(it.next(), i);
				i++;
			}
			return map;
		}
		return null;
	}

	private final static String DEFAULT_SPREADSHEET_NAME = "Sheet1";
	private final static int MAX_SPREADSHEET_NAME_LENGTH = 31;
	/**
	 * The department whose settings and labels apply to the workbook (see DepartmentSettings), null for those of the files.
	 * It is given with the constructor, as the constructors read settings already.
	 */
	protected final Long departmentId;
	protected Date now;
	protected ByteArrayOutputStream buffer;
	private ArrayList<SpreadSheetWriter> spreadSheetWriters;
	private final TreeSet<String> writtenSpreadSheetNames = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER); // as poi compares them

	public WorkbookWriter() {
		this(null);
	}

	public WorkbookWriter(Long departmentId) {
		this.departmentId = departmentId;
		now = new Date();
		buffer = new ByteArrayOutputStream();
		spreadSheetWriters = null;
	}

	protected abstract void applySpreadsheetSettings(Sheet spreadSheet, int sheetIndex) throws Exception;

	protected void appendHeaderFooter(ExcelHeaderFooter header, ExcelHeaderFooter footer) throws Exception {
	}

	protected final void applyHeaderFooter(Sheet spreadSheet) throws Exception {
		ExcelHeaderFooter header = new ExcelHeaderFooter(spreadSheet.getHeader());
		ExcelHeaderFooter footer = new ExcelHeaderFooter(spreadSheet.getFooter());
		appendHeaderFooter(header, footer);
		header.apply();
		footer.apply();
	}

	protected static void setScaleFactor(Sheet spreadSheet, int scaleFactor) {
		spreadSheet.setFitToPage(false); // a template can have it, the scale would be ignored
		spreadSheet.getPrintSetup().setScale((short) scaleFactor);
	}

	/**
	 * The sheet of the template with this name (the first one without a name), or a new sheet. Each sheet is returned once only:
	 * names can become equal when they are cut to the length excel allows.
	 */
	Sheet getSpreadSheet(Workbook workbook, String spreadSheetName) {
		String name = CommonUtil.isEmptyString(spreadSheetName) ? (workbook.getNumberOfSheets() > 0 ? workbook.getSheetName(0) : DEFAULT_SPREADSHEET_NAME)
				: WorkbookUtil.createSafeSheetName(spreadSheetName);
		String uniqueName = name;
		for (int i = 2; writtenSpreadSheetNames.contains(uniqueName); i++) {
			String suffix = " (" + i + ")";
			uniqueName = name.substring(0, Math.min(name.length(), MAX_SPREADSHEET_NAME_LENGTH - suffix.length())).trim() + suffix;
		}
		writtenSpreadSheetNames.add(uniqueName);
		Sheet spreadSheet = workbook.getSheet(uniqueName);
		if (spreadSheet == null) {
			spreadSheet = workbook.createSheet(uniqueName);
			ExcelUtil.setPageDefaults(spreadSheet);
		}
		ExcelUtil.setAutoRowHeights(spreadSheet);
		return spreadSheet;
	}

	@Override
	public Long getDepartmentId() {
		return departmentId;
	}

	@Override
	public OutputStream getOutputStream() {
		return buffer;
	}

	public ArrayList<SpreadSheetWriter> getSpreadSheetWriters() {
		if (spreadSheetWriters == null) {
			spreadSheetWriters = new ArrayList<SpreadSheetWriter>();
		}
		return spreadSheetWriters;
	}

	@Override
	public void init() throws Exception {
		now.setTime(System.currentTimeMillis());
		buffer.reset();
		Iterator<SpreadSheetWriter> spreadSheetWriterIt = getSpreadSheetWriters().iterator();
		while (spreadSheetWriterIt.hasNext()) {
			spreadSheetWriterIt.next().init();
		}
		updateExcelVO();
	}

	public abstract void setSpreadSheetName(String spreadSheetName);

	public void setSpreadSheetWriters(
			ArrayList<SpreadSheetWriter> spreadSheetWriters) {
		this.spreadSheetWriters = spreadSheetWriters;
	}

	protected abstract void updateExcelVO();

	protected ArrayList<String> getGroupLabels(Object lastRow, Object row) {
		return null;
	}

	@Override
	public Color voToCellColor(Object vo, String columnName) {
		return null;
	}

	@Override
	public void writeSpreadSheets(Workbook workbook) throws Exception {
		Iterator<SpreadSheetWriter> spreadSheetWriterIt = getSpreadSheetWriters().iterator();
		int sheetIndex = 0;
		writtenSpreadSheetNames.clear();
		while (spreadSheetWriterIt.hasNext()) {
			applySpreadsheetSettings(spreadSheetWriterIt.next().writeSpreadSheet(workbook), sheetIndex);
			sheetIndex++;
		}
	}
}
