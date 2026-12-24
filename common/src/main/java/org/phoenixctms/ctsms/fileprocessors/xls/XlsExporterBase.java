package org.phoenixctms.ctsms.fileprocessors.xls;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.phoenixctms.ctsms.fileprocessors.ProcessorJobOutput;
import org.phoenixctms.ctsms.util.CommonUtil;

public abstract class XlsExporterBase {

	protected ProcessorJobOutput jobOutput;

	private static final String DEFAULT_XLS_FILE_NAME = "export." + XlsArchive.XLSX_FILENAME_EXTENSION;

	private static void writeFile(String fileName, byte[] data) throws IOException {
		FileOutputStream stream = new FileOutputStream(fileName);
		try {
			stream.write(data);
			stream.flush();
		} finally {
			stream.close();
		}
	}

	// Excel would edit all selected sheets at once:
	private static void selectFirstSheet(Workbook workbook) {
		workbook.setActiveSheet(0);
		for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
			workbook.getSheetAt(i).setSelected(i == 0);
		}
	}

	protected void addEmailXlsAttachment(byte[] data) {
	}

	protected void addEmailZipAttachment(byte[] data) {
	}

	/**
	 * @return the name of the spreadsheet within a zip archive exported to the job
	 */
	protected String getJobXlsFileName() {
		return DEFAULT_XLS_FILE_NAME;
	}

	protected long printRows(XlsExporterContext context, String encoding, RowWriter writer) throws Throwable {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		try (Workbook workbook = new XSSFWorkbook()) {
			context.setWorkbook(workbook);
			writer.init();
			writer.printHeaderRow();
			writer.printRows();
			printAdditionalSheets(context);
			selectFirstSheet(workbook);
			workbook.write(buffer);
		} catch (Exception e) {
			throw new IllegalArgumentException("row " + (writer.getLineCount() + 1) + ": error writing row", e);
		}
		byte[] data = buffer.toByteArray();
		String fileName = context.getFileName();
		if (context.getFiles().size() > 0) {
			// bundle the files the rows reference (e.g. sketch background images) with the spreadsheet:
			String xlsFileName = CommonUtil.isEmptyString(fileName) ? getJobXlsFileName() : XlsArchive.getXlsFileName(new File(fileName).getName());
			data = XlsArchive.write(xlsFileName, data, context.getFiles());
			jobOutput.println(context.getFiles().size() + " files bundled with " + xlsFileName + " in a zip archive");
			if (!CommonUtil.isEmptyString(fileName)) {
				fileName = XlsArchive.getZipFileName(fileName);
				jobOutput.println("writing to file " + fileName);
				writeFile(fileName, data);
			} else {
				addEmailZipAttachment(data);
			}
		} else if (!CommonUtil.isEmptyString(fileName)) {
			jobOutput.println("writing to file " + fileName);
			writeFile(fileName, data);
		} else {
			addEmailXlsAttachment(data);
		}
		jobOutput.println(writer.getLineCount() + " rows exported");
		return writer.getLineCount();
	}

	/**
	 * Sheets written after the rows of the main writer, before the workbook is closed.
	 */
	protected void printAdditionalSheets(XlsExporterContext context) throws Throwable {
	}

	public void setJobOutput(ProcessorJobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
