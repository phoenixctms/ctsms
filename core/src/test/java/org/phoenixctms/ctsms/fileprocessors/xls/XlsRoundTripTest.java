package org.phoenixctms.ctsms.fileprocessors.xls;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.phoenixctms.ctsms.fileprocessors.ProcessorJobOutput;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * The setup spreadsheets, written as .xlsx and read as .xlsx and .xls. Without spring and database.
 */
public class XlsRoundTripTest {

	private static class Output implements ProcessorJobOutput {

		private final StringBuilder lines = new StringBuilder();

		@Override
		public void println(String line) {
			lines.append(line).append('\n');
		}
	}

	private static class Writer extends RowWriter {

		private final String sheetName;
		private final int sheetNum;
		private final String[][] rows;
		private final Writer other;

		private Writer(String sheetName, int sheetNum, String[][] rows, Writer other) {
			this.sheetName = sheetName;
			this.sheetNum = sheetNum;
			this.rows = rows;
			this.other = other;
		}

		@Override
		public String getSheetName() {
			return sheetName;
		}

		@Override
		public int getSheetNum() {
			return sheetNum;
		}

		@Override
		public void printHeaderRow() throws Exception {
			printComment("name");
		}

		@Override
		public void printRows() throws Throwable {
			for (String[] row : rows) {
				printRow(row);
			}
			if (other != null) {
				other.init();
				other.printHeaderRow();
				other.printRows();
			}
		}
	}

	private static class Exporter extends XlsExporterBase {

		private byte[] data;
		private boolean zip;

		@Override
		protected void addEmailXlsAttachment(byte[] data) {
			this.data = data;
		}

		@Override
		protected void addEmailZipAttachment(byte[] data) {
			this.data = data;
			zip = true;
		}
	}

	private static class Processor extends RowProcessor {

		private final String sheetName;
		private final List<List<String>> rows = new ArrayList<List<String>>();

		private Processor(String sheetName) {
			this.sheetName = sheetName;
			setTrimValues(false);
		}

		@Override
		public String getSheetName() {
			return sheetName;
		}

		@Override
		protected int lineHashCode(String[] values) {
			return Arrays.hashCode(values);
		}

		@Override
		public void postProcess() throws Exception {
		}

		@Override
		protected boolean preCheck(String[] values) throws Throwable {
			return true;
		}

		@Override
		protected int processRow(String[] values, long rowNumber) throws Throwable {
			rows.add(Arrays.asList(values));
			return 1;
		}

		@Override
		protected boolean testNotNullRowFields(String[] values, long rowNumber) {
			return !isBlankRow(values);
		}
	}

	private static class Importer extends XlsImporterBase {

		private final byte[] data;

		private Importer(byte[] data) {
			this.data = data;
		}

		@Override
		protected InputStream getInputStream(String fileName, AuthenticationVO auth) {
			return new ByteArrayInputStream(data);
		}
	}

	private static final String LONG_TEXT = "x".repeat(40000);
	private static final String[][] ROWS = {
			{ "umlauts äöüß", "Příliš žluťoučký ≥ ≤ €", "日本語 \uD83D\uDE00" },
			{ "line\nbreak", "tab\tstop", " spaces  around " },
			{ "windows\r\nbreak", "<a href=\"x\">&amp;</a>", "_x0041_ stays" },
			{ "gap", null, "true" },
			{ null, null, null },
			{ "00123", "1.50", "=1+1" }
	};

	private static byte[] resource(String fileName) throws Exception {
		return Files.readAllBytes(new File(XlsRoundTripTest.class.getResource("/" + fileName).toURI()).toPath());
	}

	private static byte[] toBytes(Workbook workbook) throws Exception {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		workbook.write(out);
		workbook.close();
		return out.toByteArray();
	}

	private static Exporter export(Output output, String[][] rows, boolean file) throws Throwable {
		Exporter exporter = new Exporter();
		exporter.setJobOutput(output);
		XlsExporterContext context = new XlsExporterContext(exporter, null);
		Writer second = new Writer("second", 0, new String[][] { { "b" } }, null);
		Writer first = new Writer("first", 1, rows, second);
		for (Writer writer : new Writer[] { first, second }) {
			writer.setContext(context);
			writer.setJobOutput(output);
		}
		if (file) {
			context.addFile(XlsArchive.IMAGES_FOLDER, "body.png", new byte[] { 1, 2, 3 });
		}
		exporter.printRows(context, null, first);
		return exporter;
	}

	private static List<List<String>> read(byte[] data, String sheetName, String encoding) throws Throwable {
		Output output = new Output();
		Importer importer = new Importer(data);
		importer.setJobOutput(output);
		Processor processor = new Processor(sheetName);
		processor.setJobOutput(output);
		XlsImporterContext context = new XlsImporterContext(importer, "setup", encoding);
		context.setMandatory(processor, true);
		importer.readRows(context, encoding, processor);
		return processor.rows;
	}

	private static List<List<String>> expectedRows() {
		List<List<String>> expected = new ArrayList<List<String>>();
		for (String[] row : ROWS) {
			if (row[0] != null) {
				List<String> values = new ArrayList<String>();
				for (String value : row) {
					values.add(value != null ? value : "");
				}
				expected.add(values);
			}
		}
		return expected;
	}

	@Test(description = "Exported texts are read back unchanged.")
	public void testRoundTrip() throws Throwable {
		Exporter exporter = export(new Output(), ROWS, false);
		Assert.assertFalse(exporter.zip);
		Assert.assertFalse(XlsArchive.isArchive(exporter.data), "an .xlsx file is no archive");
		Assert.assertEquals(read(exporter.data, "first", null), expectedRows());
		Assert.assertEquals(read(exporter.data, "first", "windows-1252"), expectedRows());
	}

	@Test(description = "The sheets are in the order of their numbers, only the first one is selected.")
	public void testSheets() throws Throwable {
		try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(export(new Output(), ROWS, false).data))) {
			Assert.assertEquals(workbook.getNumberOfSheets(), 2);
			Assert.assertEquals(workbook.getSheetName(0), "second");
			Assert.assertEquals(workbook.getActiveSheetIndex(), 0);
			Assert.assertTrue(workbook.getSheetAt(0).isSelected());
			Assert.assertFalse(workbook.getSheetAt(1).isSelected());
		}
	}

	@Test(description = "A setup with files is a zip archive with an .xlsx file.")
	public void testArchive() throws Throwable {
		Exporter exporter = export(new Output(), ROWS, true);
		Assert.assertTrue(exporter.zip);
		Assert.assertTrue(XlsArchive.isArchive(exporter.data));
		XlsArchive archive = XlsArchive.read(exporter.data);
		Assert.assertEquals(archive.getXlsFileName(), "export.xlsx");
		Assert.assertEquals(archive.getFile("body.png"), new byte[] { 1, 2, 3 });
		Assert.assertEquals(read(exporter.data, "first", null), expectedRows());
	}

	@Test(description = "A text longer than a cell can hold is cut, with a warning.")
	public void testLongText() throws Throwable {
		Output output = new Output();
		Exporter exporter = export(output, new String[][] { { "a", LONG_TEXT } }, false);
		Assert.assertEquals(read(exporter.data, "first", null).get(0).get(1), LONG_TEXT.substring(0, 32767));
		Assert.assertTrue(output.lines.toString().contains("WARNING: first row 2, column 2"), output.lines.toString());
	}

	@Test(description = "The limit of a cell applies to the text, not to its escaped form.")
	public void testLongEscapedText() throws Throwable {
		String text = "a".repeat(32760) + "_x0041_";
		Output output = new Output();
		Assert.assertEquals(read(export(output, new String[][] { { text } }, false).data, "first", null).get(0).get(0), text);
		Assert.assertFalse(output.lines.toString().contains("WARNING"), output.lines.toString());
	}

	@Test(description = "An export that compresses to less than 1% can be imported.")
	public void testRepeatingTexts() throws Throwable {
		String[][] rows = new String[20][];
		for (int i = 0; i < rows.length; i++) {
			rows[i] = new String[] { "a".repeat(32000) + i };
		}
		Assert.assertEquals(read(export(new Output(), rows, false).data, "first", null).size(), rows.length);
	}

	@DataProvider
	public Object[][] workbooks() {
		return new Object[][] { { new HSSFWorkbook() }, { new XSSFWorkbook() } };
	}

	@Test(dataProvider = "workbooks", description = "Cells typed in Excel: numbers with all digits and a decimal point, booleans, dates as shown, results of formulas.")
	public void testTypedCells(Workbook workbook) throws Throwable {
		Sheet sheet = workbook.createSheet("s");
		sheet.createRow(0).createCell(0).setCellValue("#header");
		Row row = sheet.createRow(2); // the row between is missing
		row.createCell(0).setCellValue(12);
		row.createCell(1).setCellValue(0.12345);
		row.createCell(2).setCellValue(true);
		CellStyle style = workbook.createCellStyle();
		style.setDataFormat(workbook.createDataFormat().getFormat("yyyy-mm-dd hh:mm"));
		Cell date = row.createCell(4);
		date.setCellValue(LocalDateTime.of(2024, 3, 5, 14, 7));
		date.setCellStyle(style);
		row.createCell(5).setCellFormula("1+1.5");
		row.createCell(6).setCellFormula("\"a\"&\"b\"");
		row.createCell(7).setCellValue(1234567890123456d);
		row.createCell(8).setCellValue(-3);
		workbook.getCreationHelper().createFormulaEvaluator().evaluateAll();
		Assert.assertEquals(read(toBytes(workbook), "s", null), Arrays.asList(Arrays.asList("12", "0.12345", "true", "", "2024-03-05 14:07", "2.5", "ab", "1234567890123456", "-3")));
	}

	@Test(description = "Single byte texts of an .xls file are read with the encoding.")
	public void testEncoding() throws Throwable {
		HSSFWorkbook workbook = new HSSFWorkbook();
		workbook.createSheet("s").createRow(0).createCell(0).setCellValue("\u0080 \u0096 \u00e4"); // the bytes of the file
		byte[] data = toBytes(workbook);
		Assert.assertEquals(read(data, "s", null).get(0).get(0), "€ – ä");
		Assert.assertEquals(read(data, "s", "ISO-8859-5").get(0).get(0), "\u0080 \u0096 ф");
	}

	@Test(description = "Texts of an .xls file with two bytes per character are read without the encoding.")
	public void testWideTexts() throws Throwable {
		Assert.assertEquals(read(resource("jxl_text.xls"), "s", "ISO-8859-5").get(0).get(0), "\u00e4"); // written by jxl
	}

	@Test(description = "The .xls setup files of earlier versions are still read.")
	public void testEarlierFiles() throws Throwable {
		for (String[] file : new String[][] { { "ecrfs.xls", "ecrffields" }, { "input_fields.xls", "inputfields" }, { "inquiries.xls", "inquiries" } }) {
			byte[] data = resource(file[0]);
			Assert.assertTrue(read(data, file[1], null).size() > 1, file[0]);
		}
	}
}
