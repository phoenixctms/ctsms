package org.phoenixctms.ctsms.pdf;

import java.io.File;
import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.phoenixctms.ctsms.util.DepartmentFiles;

/**
 * The PDF a document is printed onto: a file of the server (template_file_name with a path), or a file of a department
 * (template_file_name with a "file:" reference, see {@link DepartmentFiles}).
 */
public final class PDFTemplate {

	private final String fileName;
	private final Long departmentId;
	private final String reference;

	public static PDFTemplate ofServerFile(String fileName) {
		return new PDFTemplate(fileName, null, null);
	}

	public static PDFTemplate ofDepartmentFile(Long departmentId, String reference) {
		return new PDFTemplate(null, departmentId, reference);
	}

	private PDFTemplate(String fileName, Long departmentId, String reference) {
		this.fileName = fileName;
		this.departmentId = departmentId;
		this.reference = reference;
	}

	/**
	 * Tells templates apart, so a document loads each of its templates once.
	 */
	public String getKey() {
		return fileName != null ? fileName : (reference + "\u0000" + departmentId);
	}

	public PDDocument load() throws IOException {
		if (fileName != null) {
			return Loader.loadPDF(new File(fileName));
		}
		return Loader.loadPDF(DepartmentFiles.load(departmentId, reference));
	}
}
