package org.phoenixctms.ctsms.fileprocessors.xls;

import java.util.HashSet;

import org.phoenixctms.ctsms.fileprocessors.ProcessorJobOutput;
import org.phoenixctms.ctsms.util.CommonUtil;

public abstract class RowProcessor {

	private final static String DEFAULT_COMMENT_CHAR = "#";
	private final static boolean DEFAULT_TRIM_VALUES = true;
	private final static boolean DEFAULT_FILTER_DUPES = true;
	private boolean trimValues;
	private String commentChar;
	private boolean useComments;
	protected Integer acceptCommentsIndex;
	protected boolean filterDupes;
	protected boolean multipleInsert;
	protected HashSet<Integer> dupeCheck;
	protected ProcessorJobOutput jobOutput;
	protected XlsImporterContext context;

	protected RowProcessor() {
		dupeCheck = new HashSet<Integer>();
		this.setTrimValues(DEFAULT_TRIM_VALUES);
		this.setFilterDupes(DEFAULT_FILTER_DUPES);
		this.setCommentChar(DEFAULT_COMMENT_CHAR);
		acceptCommentsIndex = null;
		multipleInsert = false;
		context = null;
	}

	/**
	 * @return true if all cells of the row are empty, which also applies to commented-out rows
	 */
	protected static boolean isBlankRow(String[] values) {
		if (values != null) {
			for (int i = 0; i < values.length; i++) {
				if (!CommonUtil.isEmptyString(values[i])) {
					return false;
				}
			}
		}
		return true;
	}

	protected String getColumnValue(String[] values, int index) {
		if (values != null && index >= 0 && index < values.length) {
			return values[index];
		} else {
			return null;
		}
	}

	public String getCommentChar() {
		return commentChar;
	}

	public XlsImporterContext getContext() {
		return context;
	}

	public boolean getFilterDupes() {
		return filterDupes;
	}

	public String getSheetName() {
		return null;
	}

	public int getSheetNum() {
		return 0;
	}

	public boolean getTrimValues() {
		return trimValues;
	}

	public void init() throws Throwable {
		dupeCheck.clear();
	}

	protected abstract int lineHashCode(String[] values);

	public abstract void postProcess() throws Exception;

	private String trim(String value) {
		return trimValues && value != null ? value.trim() : value;
	}

	/**
	 * @return the values of the cells, those from a comment on are empty
	 */
	private String[] getValues(String[] cells) {
		boolean commented = false;
		String[] values = new String[cells.length];
		for (int i = 0; i < cells.length; i++) {
			String value = "";
			if (cells[i] != null && !commented) {
				value = cells[i];
				if (useComments && (acceptCommentsIndex == null || acceptCommentsIndex == i)) {
					int commentPos = value.indexOf(commentChar);
					if (commentPos >= 0) {
						value = value.substring(0, commentPos);
						commented = true;
					}
				}
				value = trim(value);
			}
			values[i] = value;
		}
		return values;
	}

	public final boolean processHeaderCells(String[] cells) throws Throwable {
		if (cells != null && cells.length > 0) {
			String[] values = new String[cells.length];
			for (int i = 0; i < cells.length; i++) {
				values[i] = cells[i] != null ? trim(cells[i]) : "";
			}
			return processHeaderRow(values);
		}
		return false;
	}

	public final int processCells(String[] cells, long rowNumber) throws Throwable {
		if (cells != null && cells.length > 0) {
			String[] values = getValues(cells);
			if (testNotNullRowFields(values, rowNumber)) {
				if (multipleInsert || (!filterDupes || dupeCheck.add(lineHashCode(values)))) {
					return processRow(values, rowNumber);
				} else {
					jobOutput.println("row " + rowNumber + ": dupe ignored");
					return 0;
				}
			}
		}
		return 0;
	}

	protected abstract int processRow(String[] values, long rowNumber) throws Throwable;

	public final boolean preCheckCells(String[] cells) throws Throwable {
		if (cells != null && cells.length > 0) {
			return preCheck(getValues(cells));
		}
		return true;
	}

	protected boolean preCheck(String[] values) throws Throwable {
		return false; // stop
	}

	protected boolean processHeaderRow(String[] values) throws Throwable {
		return false;
	}

	public void setCommentChar(String commentChar) {
		this.commentChar = commentChar;
		useComments = !CommonUtil.isEmptyString(commentChar);
	}

	public void setContext(XlsImporterContext context) {
		this.context = context;
	}

	public void setFilterDupes(boolean filterDupes) {
		this.filterDupes = filterDupes;
	}

	public void setJobOutput(ProcessorJobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}

	public void setTrimValues(boolean trimValues) {
		this.trimValues = trimValues;
	}

	protected abstract boolean testNotNullRowFields(String[] values, long rowNumber);
}
