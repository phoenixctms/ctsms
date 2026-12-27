package org.phoenixctms.ctsms.excel;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.compress.archivers.zip.ZipShort;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.phoenixctms.ctsms.enumeration.Color;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTHeaderFooter;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * The .xlsx files of the report exports, read back. Without spring and database.
 */
public class ExcelExporterTest {

	private static class TestWriter extends WorkbookWriter {

		private String templateFileName;
		private Color rowColor;
		private String headerText = "";
		private Integer scaleFactor;

		@Override
		protected void appendHeaderFooter(ExcelHeaderFooter header, ExcelHeaderFooter footer) {
			header.getLeft().append(headerText);
			footer.getCentre().append("Page ").appendPageNumber().append(" of ").appendTotalPages();
		}

		@Override
		protected void applySpreadsheetSettings(Sheet spreadSheet, int sheetIndex) throws Exception {
			applyHeaderFooter(spreadSheet);
			if (scaleFactor != null) {
				setScaleFactor(spreadSheet, scaleFactor);
			}
		}

		@Override
		public String getColumnTitle(String l10nKey) {
			return l10nKey;
		}

		@Override
		protected ArrayList<String> getGroupLabels(Object lastRow, Object row) {
			Object group = ((Map) row).get(GROUP);
			Object lastGroup = lastRow != null ? ((Map) lastRow).get(GROUP) : null;
			return group == null || group.equals(lastGroup) ? null : new ArrayList<String>(Collections.singletonList(group.toString()));
		}

		@Override
		public String getTemplateFileName() {
			return templateFileName;
		}

		@Override
		public boolean save() {
			return true;
		}

		@Override
		public void setSpreadSheetName(String spreadSheetName) {
		}

		@Override
		protected void updateExcelVO() {
		}

		@Override
		public Color voToRowColor(Object vo) {
			return rowColor;
		}

		private XSSFWorkbook export() throws Exception {
			Assert.assertTrue(new ExcelExporter(this, this).write());
			return new XSSFWorkbook(new ByteArrayInputStream(buffer.toByteArray()));
		}
	}

	private static final String GROUP = "_group";
	private static final String HEAD_FORMAT = "Arial,10,true,LIGHTGRAY,null,null,null,null,true";
	private static final String ROW_FORMAT = "Arial,10,false,null,null,null,null,null,true,true,true,true";
	private static final String TEMPLATE_FORMAT = "Arial,10,false,null,null,null,null,null,false,true,true,true";

	private static ExcelCellFormat format(String format) throws Exception {
		return ExcelCellFormat.fromStringList(new ArrayList<String>(Arrays.asList(format.split(","))));
	}

	private static LinkedHashMap<Long, HashMap<String, Object>> rows(int count) {
		LinkedHashMap<Long, HashMap<String, Object>> rows = new LinkedHashMap<Long, HashMap<String, Object>>();
		for (int i = 0; i < count; i++) {
			rows.put((long) i, new HashMap<String, Object>(Collections.singletonMap("A", "row " + i)));
		}
		return rows;
	}

	private static LinkedHashMap<Long, HashMap<String, Object>> row(Object value) {
		LinkedHashMap<Long, HashMap<String, Object>> rows = rows(1);
		rows.get(0L).put("A", value);
		return rows;
	}

	private static void addSheet(TestWriter writer, String name, LinkedHashMap<Long, HashMap<String, Object>> rows, Integer pageBreakAtRow, String headFormat, String rowFormat)
			throws Exception {
		SpreadSheetWriter spreadSheetWriter = new SpreadSheetWriter(writer, null, 1, false, writer.templateFileName == null, true, pageBreakAtRow, null, null, null, true,
				format(headFormat), format("Arial,20,false,null,null,null,null,null,true"), format(rowFormat));
		spreadSheetWriter.setSpreadSheetName(name);
		spreadSheetWriter.setDistinctColumnNames(new ArrayList<String>(Collections.singletonList("A")));
		spreadSheetWriter.setDistinctFieldRows(rows);
		writer.getSpreadSheetWriters().add(spreadSheetWriter);
	}

	private static Cell exportCell(Object value) throws Exception {
		TestWriter writer = new TestWriter();
		addSheet(writer, "test", row(value), null, HEAD_FORMAT, ROW_FORMAT);
		return writer.export().getSheetAt(0).getRow(1).getCell(0);
	}

	private static File template(Workbook workbook, String suffix) throws Exception {
		File file = File.createTempFile("template", suffix);
		file.deleteOnExit();
		try (OutputStream out = new FileOutputStream(file)) {
			workbook.write(out);
		}
		return file;
	}

	@Test
	public void moreRowsThanXls() throws Exception {
		int count = 70000;
		TestWriter writer = new TestWriter();
		addSheet(writer, "journal", rows(count), null, HEAD_FORMAT, ROW_FORMAT);
		Sheet sheet = writer.export().getSheetAt(0);
		Assert.assertEquals(sheet.getLastRowNum(), count);
		for (int i = 0; i < count; i++) {
			Assert.assertEquals(sheet.getRow(i + 1).getCell(0).getStringCellValue(), "row " + i);
		}
	}

	/**
	 * Archive::Zip (Spreadsheet::ParseXLSX of the bulk processor) cannot open files with zip64 entries.
	 */
	@Test
	public void noZip64Entries() throws Exception {
		TestWriter writer = new TestWriter();
		addSheet(writer, "test", rows(1), null, HEAD_FORMAT, ROW_FORMAT);
		writer.export();
		byte[] file = writer.buffer.toByteArray();
		int count = 0;
		try (ZipFile zip = ZipFile.builder().setByteArray(file).get()) {
			for (ZipArchiveEntry entry : Collections.list(zip.getEntries())) {
				int header = (int) entry.getLocalHeaderOffset();
				Assert.assertEquals(new String(file, header, 4, StandardCharsets.ISO_8859_1), "PK\u0003\u0004", entry.getName());
				Assert.assertEquals(file[header + 4], 20, entry.getName()); // version needed to extract: 2.0, zip64 needs 4.5
				Assert.assertNull(entry.getExtraField(new ZipShort(1)), entry.getName()); // 1: the zip64 sizes
				count++;
			}
		}
		Assert.assertTrue(count > 1);
	}

	@Test
	public void temporaryFilesAreEncryptedAndDeleted() throws Exception {
		TestWriter writer = new TestWriter() {

			@Override
			protected void applySpreadsheetSettings(Sheet spreadSheet, int sheetIndex) throws Exception {
				((SXSSFSheet) spreadSheet).flushRows();
				for (File file : temporaryFiles()) {
					Assert.assertFalse(file.getParentFile().getName().equals("poifiles"));
					Assert.assertFalse(new String(Files.readAllBytes(file.toPath()), StandardCharsets.ISO_8859_1).contains("row 1"), file.getName());
				}
				Assert.assertFalse(temporaryFiles().isEmpty());
			}
		};
		addSheet(writer, "test", rows(5000), null, HEAD_FORMAT, ROW_FORMAT);
		List<File> before = temporaryFiles();
		writer.export();
		List<File> left = temporaryFiles();
		left.removeAll(before);
		Assert.assertEquals(left, Collections.emptyList());
	}

	private static List<File> temporaryFiles() {
		File[] files = new File(System.getProperty("java.io.tmpdir")).listFiles((dir, name) -> name.startsWith("poi-sxssf"));
		return new ArrayList<File>(Arrays.asList(files));
	}

	@Test
	public void cellTypes() throws Exception {
		Assert.assertEquals(exportCell("a & <b>\nc").getStringCellValue(), "a & <b>\nc");
		Assert.assertTrue(exportCell("text").getCellStyle().getWrapText());
		Assert.assertEquals(exportCell(null).getCellType(), CellType.BLANK);
		Assert.assertEquals(exportCell(42L).getNumericCellValue(), 42.0);
		Assert.assertEquals(exportCell(42).getCellStyle().getDataFormatString(), "0");
		Assert.assertEquals(exportCell(1.1f).getNumericCellValue(), 1.1);
		Assert.assertEquals(exportCell(1.25).getCellStyle().getDataFormatString(), "0.00");
		Assert.assertEquals(exportCell(true).getStringCellValue(), "\u2612");
		Assert.assertEquals(exportCell(false).getStringCellValue(), "\u2610");
		Assert.assertEquals(exportCell(Color.LIME).getStringCellValue(), "LIME");
		Cell day = exportCell(new GregorianCalendar(2026, 11, 23).getTime());
		Assert.assertEquals(day.getLocalDateTimeCellValue(), LocalDateTime.of(2026, 12, 23, 0, 0));
		Assert.assertEquals(day.getCellStyle().getDataFormatString().replace("\\", ""), "dd.mm.yyyy");
		Cell timestamp = exportCell(LocalDateTime.of(2026, 3, 29, 2, 30)); // does not exist in time zones with DST
		Assert.assertEquals(timestamp.getLocalDateTimeCellValue(), LocalDateTime.of(2026, 3, 29, 2, 30));
		Assert.assertEquals(timestamp.getCellStyle().getDataFormatString().replace("\\", ""), "dd.mm.yyyy hh:mm");
		Date early = new GregorianCalendar(1899, 0, 2).getTime();
		Assert.assertEquals(exportCell(early).getStringCellValue(), "02.01.1899");
	}

	@Test
	public void colorsAndWidths() throws Exception {
		TestWriter writer = new TestWriter();
		writer.rowColor = Color.YELLOW;
		addSheet(writer, "test", row("a text of twenty-nine letters"), null, HEAD_FORMAT, ROW_FORMAT);
		Sheet sheet = writer.export().getSheetAt(0);
		XSSFCellStyle head = (XSSFCellStyle) sheet.getRow(0).getCell(0).getCellStyle();
		XSSFCellStyle row = (XSSFCellStyle) sheet.getRow(1).getCell(0).getCellStyle();
		Assert.assertEquals(head.getFillForegroundColorColor().getARGBHex(), "FFC0C0C0");
		Assert.assertTrue(head.getFont().getBold());
		Assert.assertEquals(row.getFillForegroundColorColor().getARGBHex(), "FFFFFF99");
		Assert.assertEquals(row.getFont().getFontName(), "Arial");
		Assert.assertEquals(sheet.getColumnWidth(0), 30 * 256);
	}

	@Test
	public void pageBreaksRepeatHeadAndGroup() throws Exception {
		LinkedHashMap<Long, HashMap<String, Object>> rows = rows(12);
		for (HashMap<String, Object> row : rows.values()) {
			row.put(GROUP, "group");
		}
		TestWriter writer = new TestWriter();
		addSheet(writer, "test", rows, 9, HEAD_FORMAT, ROW_FORMAT);
		Sheet sheet = writer.export().getSheetAt(0);
		// head, group and 8 rows on the first page
		Assert.assertEquals(sheet.getRowBreaks(), new int[] { 9 });
		Assert.assertEquals(sheet.getRow(9).getCell(0).getStringCellValue(), "row 7");
		Assert.assertEquals(sheet.getRow(10).getCell(0).getStringCellValue(), "A");
		Assert.assertEquals(sheet.getRow(11).getCell(0).getStringCellValue(), "group");
		Assert.assertEquals(sheet.getRow(12).getCell(0).getStringCellValue(), "row 8");
	}

	@Test
	public void sheetNames() throws Exception {
		String name = "a name / with more than 31 characters";
		TestWriter writer = new TestWriter();
		addSheet(writer, name + " 1", rows(1), null, HEAD_FORMAT, ROW_FORMAT);
		addSheet(writer, name + " 2", rows(2), null, HEAD_FORMAT, ROW_FORMAT);
		Workbook workbook = writer.export();
		Assert.assertEquals(workbook.getNumberOfSheets(), 2);
		Assert.assertEquals(workbook.getSheetName(0), "a name   with more than 31 char");
		Assert.assertEquals(workbook.getSheetName(1), "a name   with more than 31 (2)");
		Assert.assertEquals(workbook.getSheetAt(1).getLastRowNum(), 2);
	}

	@Test
	public void headerFooter() throws Exception {
		TestWriter writer = new TestWriter();
		writer.headerText = "Trial A & B";
		writer.scaleFactor = 80;
		addSheet(writer, "test", rows(1), null, HEAD_FORMAT, ROW_FORMAT);
		Sheet sheet = writer.export().getSheetAt(0);
		Assert.assertEquals(sheet.getHeader().getLeft(), "Trial A && B");
		Assert.assertEquals(sheet.getFooter().getCenter(), "Page &P of &N");
		Assert.assertEquals(sheet.getPrintSetup().getScale(), 80);
		writer = new TestWriter();
		writer.headerText = String.join("", Collections.nCopies(200, "a&"));
		addSheet(writer, "test", rows(1), null, HEAD_FORMAT, ROW_FORMAT);
		String header = writer.export().getSheetAt(0).getHeader().getLeft();
		Assert.assertTrue(header.length() <= 253 && header.length() > 245, header);
		Assert.assertEquals(header.replace("a&&", "").replace("a", ""), "");
	}

	@Test
	public void templateFormats() throws Exception {
		XSSFWorkbook templateWorkbook = new XSSFWorkbook();
		Sheet templateSheet = templateWorkbook.createSheet("Template");
		templateSheet.setFitToPage(true);
		XSSFFont font = templateWorkbook.createFont();
		font.setFontName("Courier New");
		font.setItalic(true);
		CellStyle style = templateWorkbook.createCellStyle();
		style.setFont(font);
		style.setBorderBottom(BorderStyle.DOUBLE);
		for (int r = 0; r < 2; r++) {
			Row row = templateSheet.createRow(r);
			row.createCell(0).setCellStyle(style);
			row.createCell(1).setCellValue("kept");
		}
		TestWriter writer = new TestWriter();
		writer.templateFileName = template(templateWorkbook, ".xlsx").getPath();
		writer.rowColor = Color.YELLOW;
		writer.scaleFactor = 100;
		addSheet(writer, null, row(new GregorianCalendar(2026, 11, 23).getTime()), null, "Arial,10,true,null,ALL,MEDIUM,CENTER,CENTER,false", TEMPLATE_FORMAT);
		XSSFWorkbook workbook = writer.export();
		Assert.assertEquals(workbook.getNumberOfSheets(), 1);
		Sheet sheet = workbook.getSheet("Template");
		Assert.assertFalse(sheet.getFitToPage());
		XSSFCellStyle head = (XSSFCellStyle) sheet.getRow(0).getCell(0).getCellStyle();
		Assert.assertEquals(sheet.getRow(0).getCell(0).getStringCellValue(), "A");
		Assert.assertEquals(head.getFont().getFontName(), "Courier New");
		Assert.assertTrue(head.getFont().getItalic());
		Assert.assertEquals(head.getBorderBottom(), BorderStyle.MEDIUM);
		Assert.assertEquals(head.getAlignment(), HorizontalAlignment.CENTER);
		Cell cell = sheet.getRow(1).getCell(0);
		XSSFCellStyle row = (XSSFCellStyle) cell.getCellStyle();
		Assert.assertEquals(cell.getLocalDateTimeCellValue(), LocalDateTime.of(2026, 12, 23, 0, 0));
		Assert.assertEquals(row.getDataFormatString().replace("\\", ""), "dd.mm.yyyy");
		Assert.assertEquals(row.getBorderBottom(), BorderStyle.DOUBLE);
		Assert.assertEquals(row.getFillPattern(), FillPatternType.SOLID_FOREGROUND);
		Assert.assertEquals(sheet.getRow(1).getCell(1).getStringCellValue(), "kept");
	}

	@Test
	public void datesWithoutOverrideAndTemplate() throws Exception {
		TestWriter writer = new TestWriter();
		addSheet(writer, "test", row(LocalDateTime.of(2026, 12, 23, 9, 40)), null, HEAD_FORMAT, TEMPLATE_FORMAT);
		Cell cell = writer.export().getSheetAt(0).getRow(1).getCell(0);
		Assert.assertEquals(cell.getLocalDateTimeCellValue(), LocalDateTime.of(2026, 12, 23, 9, 40));
		Assert.assertEquals(cell.getCellStyle().getDataFormat(), 14);
	}

	@Test
	public void formulasOfWrittenCellsAreRemoved() throws Exception {
		XSSFWorkbook templateWorkbook = new XSSFWorkbook();
		Row templateRow = templateWorkbook.createSheet("Template").createRow(1);
		templateRow.createCell(0).setCellFormula("1+1");
		templateRow.createCell(1).setCellFormula("2+2");
		CellStyle style = templateWorkbook.createCellStyle();
		style.setBorderBottom(BorderStyle.DOUBLE);
		Sheet templateSheet = templateRow.getSheet();
		templateSheet.setArrayFormula("ROW(A3:A4)", CellRangeAddress.valueOf("A3:A4"));
		templateSheet.getRow(2).getCell(0).setCellStyle(style);
		TestWriter writer = new TestWriter();
		writer.templateFileName = template(templateWorkbook, ".xlsx").getPath();
		LinkedHashMap<Long, HashMap<String, Object>> rows = row(42L);
		rows.put(1L, row(43L).get(0L));
		addSheet(writer, null, rows, null, HEAD_FORMAT, TEMPLATE_FORMAT);
		Sheet sheet = writer.export().getSheetAt(0);
		Assert.assertEquals(sheet.getRow(2).getCell(0).getCellType(), CellType.NUMERIC);
		Assert.assertEquals(sheet.getRow(2).getCell(0).getNumericCellValue(), 43.0);
		Assert.assertEquals(sheet.getRow(2).getCell(0).getCellStyle().getBorderBottom(), BorderStyle.DOUBLE);
		Assert.assertEquals(sheet.getRow(3).getCell(0).getCellType(), CellType.BLANK);
		Row row = sheet.getRow(1);
		Assert.assertEquals(row.getCell(0).getCellType(), CellType.NUMERIC);
		Assert.assertEquals(row.getCell(0).getNumericCellValue(), 42.0);
		Assert.assertEquals(row.getCell(1).getCellFormula(), "2+2");
	}

	@Test
	public void headerWithCodes() throws Exception {
		TestWriter writer = new TestWriter();
		writer.headerText = "A &C B &R &L";
		addSheet(writer, "test", rows(1), null, HEAD_FORMAT, ROW_FORMAT);
		String header = writer.export().getSheetAt(0).getCTWorksheet().getHeaderFooter().getOddHeader();
		Assert.assertTrue(header.startsWith("&LA &&C B &&R &&L"), header);
		XSSFSheet sheet = new XSSFWorkbook().createSheet();
		sheet.getHeader().setLeft(String.join("", Collections.nCopies(80, "a")) + "&KFF0000");
		sheet.getHeader().setCenter(String.join("", Collections.nCopies(80, "b")));
		sheet.getHeader().setRight(String.join("", Collections.nCopies(90, "c")));
		new ExcelHeaderFooter(sheet.getHeader()).apply();
		header = sheet.getCTWorksheet().getHeaderFooter().getOddHeader();
		Assert.assertTrue(header.length() <= 255 && header.matches("&La+(&KFF0000)?&Cb+&Rc+"), header);
	}

	@Test
	public void headerOfTemplate() throws Exception {
		XSSFSheet sheet = new XSSFWorkbook().createSheet();
		CTHeaderFooter xml = sheet.getCTWorksheet().addNewHeaderFooter();
		xml.setOddHeader("&LR&&C Dept&C&\"Arial,Italic\"&12 Title&RPage &P");
		ExcelHeaderFooter header = new ExcelHeaderFooter(sheet.getHeader());
		header.getLeft().append(" Trial A");
		header.apply();
		Assert.assertEquals(xml.getOddHeader(), "&LR&&C Dept Trial A&C&\"Arial,Italic\"&12 Title&RPage &P");
		xml.setOddFooter("&L&12&CR&&12&R&12 ");
		ExcelHeaderFooter footer = new ExcelHeaderFooter(sheet.getFooter());
		footer.getLeft().append("2nd department");
		footer.getCentre().append("2nd department");
		footer.getRight().append("2nd department");
		footer.apply();
		Assert.assertEquals(xml.getOddFooter(), "&L&12 2nd department&CR&&122nd department&R&12 2nd department");
		long start = System.currentTimeMillis();
		header.getRight().append(String.join("", Collections.nCopies(100000, "calendar & ")));
		header.apply();
		Assert.assertTrue(System.currentTimeMillis() - start < 2000);
		Assert.assertTrue(xml.getOddHeader().length() <= 255 && xml.getOddHeader().length() > 250, xml.getOddHeader());
		Assert.assertTrue(xml.getOddHeader().startsWith("&LR&&C Dept Trial A&C&\"Arial,Italic\"&12 Title&RPage &Pcalendar && "), xml.getOddHeader());
	}

	@Test
	public void xlsTemplateIsRefused() throws Exception {
		Workbook templateWorkbook = new HSSFWorkbook();
		templateWorkbook.createSheet();
		TestWriter writer = new TestWriter();
		writer.templateFileName = template(templateWorkbook, ".xls").getPath();
		addSheet(writer, null, rows(1), null, HEAD_FORMAT, ROW_FORMAT);
		try {
			writer.export();
		} catch (IllegalArgumentException e) {
			Assert.assertTrue(e.getMessage().contains(writer.templateFileName) && e.getMessage().contains(".xlsx"), e.getMessage());
			return;
		}
		Assert.fail("an .xls template was accepted");
	}
}
