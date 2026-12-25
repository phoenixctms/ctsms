// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.excel;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * What is taken as the Excel template of a setting: the path of an .xlsx file of the server, or the content of an .xlsx
 * file of a department.
 */
public class ExcelExporterTemplateTest {

	private static byte[] createWorkbook() throws Exception {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (XSSFWorkbook workbook = new XSSFWorkbook()) {
			workbook.createSheet("template");
			workbook.write(out);
		}
		return out.toByteArray();
	}

	private static void assertRefused(String templateFileName, byte[] data) {
		try {
			ExcelExporter.checkTemplate(templateFileName, data);
			Assert.fail("accepted: " + templateFileName);
		} catch (IllegalArgumentException e) {
			Assert.assertTrue(e.getMessage().contains(templateFileName), e.getMessage());
		}
	}

	@Test
	public void testDepartmentFile() throws Exception {
		ExcelExporter.checkTemplate("file:/02 - Excel Templates/list.xlsx", createWorkbook());
		assertRefused("file:/01 - PDF Templates/letter.pdf", "%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));
		assertRefused("file:/02 - Excel Templates/empty.xlsx", new byte[0]);
		// the start of a zip file only:
		assertRefused("file:/02 - Excel Templates/broken.xlsx", new byte[] { 'P', 'K', 3, 4, 0, 0, 0, 0, 0, 0 });
	}

	@Test
	public void testServerFile() throws Exception {
		File template = File.createTempFile("template", ".xlsx");
		try {
			try (FileOutputStream out = new FileOutputStream(template)) {
				out.write(createWorkbook());
			}
			ExcelExporter.checkTemplate(template.getAbsolutePath(), null);
			try (FileOutputStream out = new FileOutputStream(template)) {
				out.write("no workbook".getBytes(StandardCharsets.ISO_8859_1));
			}
			assertRefused(template.getAbsolutePath(), null);
		} finally {
			template.delete();
		}
		assertRefused(new File(template.getParentFile(), "no_such_template.xlsx").getAbsolutePath(), null);
		assertRefused(template.getParentFile().getAbsolutePath(), null); // a folder
	}
}
