package org.phoenixctms.ctsms.fileprocessors.xls;

import java.util.regex.Pattern;

import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.phoenixctms.ctsms.fileprocessors.ProcessorJobOutput;

public abstract class RowWriter {

	private final static String DEFAULT_COMMENT_CHAR = "#";
	// .xlsx files escape characters as _xHHHH_, so a text that looks like it has its underscore escaped:
	private final static Pattern ESCAPE_PATTERN = Pattern.compile("_(?=x[0-9A-Fa-f]{4}_)");
	private final static String ESCAPED_UNDERSCORE = "_x005F_";
	protected ProcessorJobOutput jobOutput;
	private String commentChar;
	protected int lineNumber;
	protected XlsExporterContext context;

	protected RowWriter() {
		setCommentChar(DEFAULT_COMMENT_CHAR);
		context = null;
	}

	public String getCommentChar() {
		return commentChar;
	}

	public XlsExporterContext getContext() {
		return context;
	}

	public int getLineCount() {
		return lineNumber;
	}

	public String getSheetName() {
		return null;
	}

	public int getSheetNum() {
		return 0;
	}

	public void init() {
		lineNumber = 0;
	}

	private Cell createCell(int c) {
		Sheet sheet = context.getSpreadSheet(this);
		Row row = sheet.getRow(lineNumber);
		return (row != null ? row : sheet.createRow(lineNumber)).createCell(c);
	}

	private void printTextCell(int c, String text) {
		int maxLength = SpreadsheetVersion.EXCEL2007.getMaxTextLength();
		if (text.length() > maxLength) {
			jobOutput.println("WARNING: " + getSheetName() + " row " + (lineNumber + 1) + ", column " + (c + 1) + ": text of " + text.length()
					+ " characters cut to the " + maxLength + " a cell can hold");
			text = text.substring(0, maxLength);
		}
		createCell(c).setCellValue(new XSSFRichTextString(ESCAPE_PATTERN.matcher(text).replaceAll(ESCAPED_UNDERSCORE))); // the limit applies to the unescaped text
	}

	private final void printBlankCell(int c) throws Exception {
		createCell(c);
	}

	protected final void printBlankRow() throws Exception {
		printBlankCell(0);
		lineNumber++;
	}

	protected final void printComment(String line) throws Exception {
		printRow(new String[] { line }, true);
	}

	protected final void printRow(String[] values) throws Exception {
		printRow(values, false);
	}

	protected final void printRow(String[] values, boolean isComment) throws Exception {
		if (values != null) {
			if (values.length > 0) {
				for (int c = 0; c < values.length; c++) {
					StringBuilder sb = new StringBuilder();
					if (c == 0 && isComment) {
						sb.append(getCommentChar());
					} else {
						isComment = false;
					}
					if (values[c] != null) {
						sb.append(values[c]);
					}
					if (values[c] == null && !isComment) {
						printBlankCell(c);
					} else {
						printTextCell(c, sb.toString());
					}
				}
			} else {
				printBlankCell(0);
			}
			lineNumber++;
		}
	}

	public abstract void printRows() throws Throwable;

	public void printHeaderRow() throws Exception {
	}

	public void setCommentChar(String commentChar) {
		this.commentChar = commentChar;
	}

	public void setContext(XlsExporterContext context) {
		this.context = context;
	}

	public void setJobOutput(ProcessorJobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
