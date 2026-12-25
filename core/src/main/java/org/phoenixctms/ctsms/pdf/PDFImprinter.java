package org.phoenixctms.ctsms.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream.AppendMode;
import org.apache.pdfbox.pdmodel.PDPageTree;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.util.Matrix;
import org.phoenixctms.ctsms.pdf.PDFContentPainter.PageOrientation;

public class PDFImprinter {

	private PDFContentPainter painter;
	private PDFOutput output;
	private ByteArrayOutputStream pdfStream;
	private PDDocument doc;
	private PDFMergerUtility appender;
	private PDPage page;
	private PDPageContentStream contentStream;
	// the templates loaded for the document (a document can use the templates of several departments):
	private HashMap<String, PDDocument> templateDocs;
	private ArrayList<PDDocument> appendedDocs;

	public PDFImprinter() {
	}

	public PDFImprinter(PDFContentPainter painter, PDFOutput output) {
		this.painter = painter;
		this.output = output;
	}

	public void closeContentStream() throws IOException {
		contentStream.close();
	}

	private void createPage(int pageNum) throws Exception {
		PDFTemplate template = painter != null ? painter.getTemplate() : null;
		if (template != null) {
			PDDocument templateDoc = templateDocs.get(template.getKey());
			if (templateDoc == null) {
				templateDoc = template.load();
				templateDocs.put(template.getKey(), templateDoc);
			}
			PDPageTree templatePages = templateDoc.getPages();
			if (pageNum > templatePages.getCount()) {
				page = doc.importPage(templatePages.get(templatePages.getCount() - 1));
			} else if (pageNum > 0) {
				page = doc.importPage(templatePages.get(pageNum - 1));
			} else {
				page = new PDPage(PDRectangle.A4);
				doc.addPage(page);
			}
		} else {
			if (painter != null) {
				page = new PDPage(painter.getDefaultPageSize());
				if (PageOrientation.LANDSCAPE.equals(painter.getPageOrientation())) {
					page.setRotation(90);
				}
			} else {
				page = new PDPage(PDRectangle.A4);
			}
			doc.addPage(page);
		}
	}

	public PDDocument getDocument() {
		return doc;
	}

	public PDFOutput getOutput() {
		return output;
	}

	public PDFContentPainter getPainter() {
		return painter;
	}

	private void openContentStream() throws IOException {
		openContentStream(page, true, true);
	}

	public PDPageContentStream openContentStream(PDPage page) throws IOException {
		// the page's earlier content is wrapped in q/Q (graphics state reset), so the landscape transform has to be applied again
		return openContentStream(page, true, true);
	}

	private PDPageContentStream openContentStream(PDPage page, boolean setPageSize, boolean applyPageOrientation) throws IOException {
		// reset the graphics state: a template page may leave e.g. a character spacing (Tc) set, which the text would inherit
		contentStream = new PDPageContentStream(doc, page, AppendMode.APPEND, false, true);
		if (painter != null) {
			PDRectangle pageSize = page.getMediaBox();
			if (PageOrientation.LANDSCAPE.equals(painter.getPageOrientation())) {
				if (setPageSize) {
					painter.setPageHeight(pageSize.getWidth());
					painter.setPageWidth(pageSize.getHeight());
				}
				if (applyPageOrientation) {
					contentStream.transform(new Matrix(0, 1, -1, 0, pageSize.getWidth(), 0)); // cos(theta) sin(theta) -sin(theta) cos(theta) 0 0 cm
				}
			} else {
				if (setPageSize) {
					painter.setPageHeight(pageSize.getHeight());
					painter.setPageWidth(pageSize.getWidth());
				}
			}
		}
		return contentStream;
	}

	public boolean render() throws Exception {
		templateDocs = new HashMap<String, PDDocument>();
		appendedDocs = new ArrayList<PDDocument>();
		doc = null;
		appender = null;
		page = null;
		contentStream = null;
		try {
			doc = new PDDocument();
			if (output != null) {
				output.setMetadata(doc);
			}
			if (painter != null) {
				painter.reset();
				painter.loadFonts(doc);
				// https://issues.apache.org/jira/browse/PDFBOX-1394
				painter.loadImages(doc);
				painter.populateBlocks();
				if (painter.hasNextBlock()) {
					painter.updateCursor();
				}
				painter.startNewPage();
				createPage(painter.getTemplatePageNum());
				openContentStream();
				while (painter.hasNextBlock()) {
					painter.splitNextBlock();
					if (!painter.nextBlockFitsOnPage()) {
						painter.drawPageBreakOldPage(contentStream);
						painter.drawPage(contentStream);
						closeContentStream();
						painter.updateCursor();
						painter.startNewPage();
						createPage(painter.getTemplatePageNum());
						openContentStream();
						painter.drawPageBreakNewPage(contentStream);
					}
					painter.drawNextBlock(contentStream);
				}
				painter.drawPage(contentStream);
				closeContentStream();
				appendPages();
			} else {
				createPage(1);
			}
			if (painter != null) {
				painter.drawPageNumbers(this);
			}
			pdfStream = new ByteArrayOutputStream();
			doc.save(pdfStream);
			if (output != null) {
				return output.save(pdfStream);
			} else {
				return false;
			}
		} finally {
			if (templateDocs != null) {
				for (PDDocument templateDoc : templateDocs.values()) {
					try {
						templateDoc.close();
					} catch (IOException e) {
						// the other templates and the document are still to close
					}
				}
				templateDocs = null;
			}
			if (doc != null) {
				doc.close();
				doc = null;
			}
			if (appendedDocs != null) {
				for (PDDocument appendedDoc : appendedDocs) {
					appendedDoc.close();
				}
				appendedDocs = null;
			}
			if (pdfStream != null) {
				pdfStream.close();
				pdfStream = null;
			}
		}
	}

	public void setOutput(PDFOutput output) {
		this.output = output;
	}

	public void setPainter(PDFContentPainter painter) {
		this.painter = painter;
	}

	private PDFMergerUtility getAppender() {
		if (appender == null) {
			appender = new PDFMergerUtility();
			appender.setIgnoreAcroFormErrors(true);
		}
		return appender;
	}

	private void appendPages() throws Exception {
		if (painter != null) {
			Collection<byte[]> documentDatas = painter.getAppendDocuments();
			if (documentDatas != null) {
				Iterator<byte[]> it = documentDatas.iterator();
				while (it.hasNext()) {
					PDDocument document = Loader.loadPDF(it.next());
					// appended documents must stay open until the document is saved:
					appendedDocs.add(document);
					getAppender().appendDocument(doc, document);
					painter.startNewPages(document.getNumberOfPages());
				}
			}
		}
	}
}
