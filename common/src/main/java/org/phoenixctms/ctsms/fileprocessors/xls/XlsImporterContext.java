package org.phoenixctms.ctsms.fileprocessors.xls;

import java.util.HashMap;
import java.util.LinkedHashMap;

import org.phoenixctms.ctsms.vo.AuthenticationVO;

public class XlsImporterContext {

	private XlsImporterBase importer;
	private String fileName;
	private String encoding;
	private AuthenticationVO auth;
	private Long entityId;
	private HashMap<RowProcessor, Boolean> mandatoryMap;
	private byte[] workbookData;
	private XlsArchive archive;
	// the texts of the imported rows that PDFs print, by where they come from (checked against the PDF fonts after the import):
	private LinkedHashMap<String, String> pdfTexts;

	public XlsImporterContext(XlsImporterBase importer, String fileName, String encoding) {
		this.importer = importer;
		this.fileName = fileName;
		this.encoding = encoding;
		this.auth = null;
		this.entityId = null;
		mandatoryMap = new HashMap<RowProcessor, Boolean>();
		pdfTexts = new LinkedHashMap<String, String>();
	}

	/**
	 * Notes a text of an imported row that PDFs print (empty texts are ignored), e.g. an eCRF field title.
	 */
	public void addPdfText(RowProcessor processor, long rowNumber, String column, String text) {
		if (text != null && text.trim().length() > 0) {
			pdfTexts.put(processor.getSheetName() + " row " + rowNumber + " " + column, text);
		}
	}

	public LinkedHashMap<String, String> getPdfTexts() {
		return pdfTexts;
	}

	public AuthenticationVO getAuth() {
		return auth;
	}

	/**
	 * @return the file bundled with the spreadsheet in a zip archive, or null if not found or the input is no zip archive
	 */
	public byte[] getArchiveFile(String path) {
		return archive != null ? archive.getFile(path) : null;
	}

	public boolean isArchive() {
		return archive != null;
	}

	protected void setArchive(XlsArchive archive) {
		this.archive = archive;
	}

	protected byte[] getWorkbookData() {
		return workbookData;
	}

	protected void setWorkbookData(byte[] workbookData) {
		this.workbookData = workbookData;
	}

	public Long getEntityId() {
		return entityId;
	}

	public String getFileName() {
		return fileName;
	}

	public String getEncoding() {
		return encoding;
	}

	public XlsImporterBase getImporter() {
		return importer;
	}

	public boolean isMandatory(RowProcessor processor) {
		if (mandatoryMap.containsKey(processor)) {
			return mandatoryMap.get(processor);
		}
		return false;
	}

	public void setAuth(AuthenticationVO auth) {
		this.auth = auth;
	}

	public void setEntityId(Long entityId) {
		this.entityId = entityId;
	}

	public void setMandatory(RowProcessor processor, boolean mandatory) {
		mandatoryMap.put(processor, mandatory);
	}
}
