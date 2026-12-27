package org.phoenixctms.ctsms.excel;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

import org.apache.commons.compress.archivers.zip.Zip64Mode;
import org.apache.poi.poifs.crypt.temp.SXSSFWorkbookWithCustomZipEntrySource;
import org.apache.poi.poifs.filesystem.FileMagic;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.util.TempFile;
import org.apache.poi.util.TempFileCreationStrategy;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.phoenixctms.ctsms.util.DepartmentFiles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExcelExporter {

	private final static Logger LOGGER = LoggerFactory.getLogger(ExcelExporter.class);

	static {
		// not in the "poifiles" folder poi creates by default: it belongs to the first user who exports, tomcat or the one of dbtool
		TempFile.setTempFileCreationStrategy(new TempFileCreationStrategy() {

			@Override
			public File createTempDirectory(String prefix) throws IOException {
				return Files.createTempDirectory(prefix).toFile();
			}

			@Override
			public File createTempFile(String prefix, String suffix) throws IOException {
				return Files.createTempFile(prefix, suffix).toFile();
			}
		});
	}

	private static Workbook createWorkbook() {
		// streams the rows to temporary files, which are encrypted because the rows can hold proband data
		SXSSFWorkbook workbook = new SXSSFWorkbookWithCustomZipEntrySource();
		// no zip64 entries (for more than 4 GB): poi writes them by default, but not all readers can open them, eg. the one of the bulk processor
		workbook.setZip64Mode(Zip64Mode.Never);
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

	private static Workbook createWorkbook(byte[] template, String templateFileName) throws IOException {
		if (!FileMagic.OOXML.equals(FileMagic.valueOf(template))) {
			throw new IllegalArgumentException("excel template " + templateFileName + " is not an .xlsx file, open it in Excel and save it as .xlsx");
		}
		try (InputStream in = new ByteArrayInputStream(template)) {
			return new XSSFWorkbook(in);
		}
	}

	/**
	 * Refuses a template that cannot be used: the path of a file of the server that is missing or no .xlsx file, or the
	 * content of a file of a department that is no .xlsx file.
	 *
	 * @param data the content if the template is a file of a department, null for a path of the server
	 */
	public static void checkTemplate(String templateFileName, byte[] data) throws IllegalArgumentException {
		try {
			if (data != null) {
				createWorkbook(data, templateFileName).close();
			} else {
				File template = new File(templateFileName);
				if (!template.isFile() || !template.canRead()) {
					throw new IllegalArgumentException("excel template " + templateFileName + " does not exist or cannot be read");
				}
				createWorkbook(template).close();
			}
		} catch (Exception e) {
			if (e instanceof IllegalArgumentException && e.getMessage() != null && e.getMessage().contains(templateFileName)) {
				throw (IllegalArgumentException) e; // says what is wrong with the template already
			}
			// what poi throws for a broken file (also IllegalArgumentExceptions), without the name of the template:
			throw new IllegalArgumentException("excel template " + templateFileName + " cannot be opened: " + e.getMessage(), e);
		}
	}

	/**
	 * The workbook of a template: the path of a file of the server, or a file of the department ("file:...", see
	 * {@link DepartmentFiles}).
	 */
	public static Workbook createTemplateWorkbook(String templateFileName, Long departmentId) throws IOException {
		if (DepartmentFiles.isReference(templateFileName)) {
			return createWorkbook(DepartmentFiles.load(departmentId, templateFileName), templateFileName);
		}
		return createWorkbook(new File(templateFileName));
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
			Workbook workbook = templateFileName != null && templateFileName.length() > 0 ? createTemplateWorkbook(templateFileName, writer.getDepartmentId())
					: createWorkbook();
			try {
				writer.writeSpreadSheets(workbook);
				workbook.write(output.getOutputStream());
			} finally {
				if (workbook instanceof SXSSFWorkbook) {
					if (!((SXSSFWorkbook) workbook).dispose()) { // deletes the temporary files
						LOGGER.warn("temporary files of an excel export could not be deleted from " + System.getProperty("java.io.tmpdir"));
					}
				}
				workbook.close();
			}
			return output.save();
		} else {
			return false;
		}
	}
}
