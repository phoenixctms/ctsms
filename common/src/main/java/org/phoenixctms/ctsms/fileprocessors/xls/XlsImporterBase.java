package org.phoenixctms.ctsms.fileprocessors.xls;

import java.io.FileNotFoundException;
import java.io.InputStream;

import org.apache.poi.ss.usermodel.Sheet;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.fileprocessors.ProcessorJobOutput;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;

public abstract class XlsImporterBase {

	protected ProcessorJobOutput jobOutput;

	protected abstract InputStream getInputStream(String fileName, AuthenticationVO auth) throws AuthenticationException,
			AuthorisationException, ServiceException, FileNotFoundException;

	/**
	 * Reads the input once per import (the sheets are read one after another from the same input). A zip archive
	 * (see {@link XlsArchive}) provides the spreadsheet plus the files its rows reference.
	 */
	private byte[] getWorkbookData(XlsImporterContext context) throws Exception {
		if (context.getWorkbookData() == null) {
			byte[] data = CommonUtil.inputStreamToByteArray(getInputStream(context.getFileName(), context.getAuth()));
			if (XlsArchive.isArchive(data)) {
				XlsArchive archive = XlsArchive.read(data);
				jobOutput.println("zip archive: reading " + archive.getXlsFileName() + " (" + archive.getFileCount() + " other files)");
				context.setArchive(archive);
				data = archive.getXlsData();
			}
			context.setWorkbookData(data);
		}
		return context.getWorkbookData();
	}

	protected long readRows(XlsImporterContext context, String encoding, RowProcessor processor) throws Throwable {
		processor.init();
		long rowCount = 0l;
		long lineNumber = 1l;
		XlsReader reader = null;
		try {
			if (!CommonUtil.isEmptyString(encoding)) {
				jobOutput.println("using " + encoding + " encoding");
			}
			reader = new XlsReader(getWorkbookData(context), encoding);
			Sheet sheet;
			String sheetName = processor.getSheetName();
			if (sheetName != null) {
				sheet = reader.getSheet(sheetName);
			} else {
				sheet = reader.getSheet(processor.getSheetNum());
			}
			if (sheet != null) {
				sheetName = sheet.getSheetName();
				if (!CommonUtil.isEmptyString(sheetName)) {
					jobOutput.println("processing sheet '" + sheetName + "'");
				}
				int sheetRowCount = XlsReader.getRowCount(sheet);
				if (sheetRowCount > 0) {
					String[] row = reader.getRow(sheet, 0);
					if (!processor.processHeaderCells(row)) {
						rowCount += processor.processCells(row, lineNumber);
					}
					lineNumber++;
					for (int i = 1; i < sheetRowCount; i++) {
						row = reader.getRow(sheet, i);
						if (!processor.preCheckCells(row)) {
							break;
						}
					}
					for (int i = 1; i < sheetRowCount; i++) {
						row = reader.getRow(sheet, i);
						rowCount += processor.processCells(row, lineNumber);
						lineNumber++;
					}
				}
			} else {
				if (context.isMandatory(processor)) {
					throw new IllegalArgumentException("spreadsheet not found");
				} else {
					jobOutput.println("spreadsheet not found, skipping");
				}
			}
		} catch (Exception e) {
			throw new IllegalArgumentException("line " + lineNumber + ": error reading line", e);
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
		processor.postProcess();
		jobOutput.println(rowCount + " rows processed");
		return rowCount;
	}

	public void setJobOutput(ProcessorJobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
