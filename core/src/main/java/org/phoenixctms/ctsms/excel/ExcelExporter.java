package org.phoenixctms.ctsms.excel;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.apache.poi.poifs.crypt.temp.SXSSFWorkbookWithCustomZipEntrySource;
import org.apache.poi.poifs.filesystem.FileMagic;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelExporter {

	private static Workbook createWorkbook() {
		// streams the rows to temporary files, which are encrypted because the rows can hold proband data
		SXSSFWorkbook workbook = new SXSSFWorkbookWithCustomZipEntrySource();
		ExcelUtil.setNormalFont(workbook.getXSSFWorkbook());
		return workbook;
	}

	private static Workbook createWorkbook(File template) throws IOException {
		if (!FileMagic.OOXML.equals(FileMagic.valueOf(template))) {
			throw new IllegalArgumentException("excel template " + template + " is not an .xlsx file, open it in Excel and save it as .xlsx");
		}
		// not streamed: the cells of the template and their formats are read
		try (InputStream in = new FileInputStream(template)) {
			return new XSSFWorkbook(in);
		}
	}

	private ExcelWriter writer;
	private ExcelOutput output;

	public ExcelExporter() {
	}

	public ExcelExporter(ExcelWriter writer, ExcelOutput output) {
		this.writer = writer;
		this.output = output;
	}

	public ExcelOutput getOutput() {
		return output;
	}

	public ExcelWriter getWriter() {
		return writer;
	}

	public void setOutput(ExcelOutput output) {
		this.output = output;
	}

	public void setWriter(ExcelWriter writer) {
		this.writer = writer;
	}

	public boolean write() throws Exception {
		if (writer != null) {
			writer.init();
		}
		if (output != null && writer != null) {
			String templateFileName = writer.getTemplateFileName();
			Workbook workbook = templateFileName != null && templateFileName.length() > 0 ? createWorkbook(new File(templateFileName)) : createWorkbook();
			try {
				writer.writeSpreadSheets(workbook);
				workbook.write(output.getOutputStream());
			} finally {
				if (workbook instanceof SXSSFWorkbook) {
					((SXSSFWorkbook) workbook).dispose(); // deletes the temporary files
				}
				workbook.close();
			}
			return output.save();
		} else {
			return false;
		}
	}
}
