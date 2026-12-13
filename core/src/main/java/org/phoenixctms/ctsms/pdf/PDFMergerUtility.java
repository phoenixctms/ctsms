package org.phoenixctms.ctsms.pdf;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream.AppendMode;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.MessageCodes;

/**
 * Merges PDF documents into one and stamps the file name of each source onto its pages.
 *
 * The file names are stamped onto the merged document, so its font is embedded (as a subset) only once.
 */
public class PDFMergerUtility {

	private final static String FILE_NAME_FONT = "Helvetica";
	private final List<InputStream> sources = new ArrayList<InputStream>();
	private final List<String> fileNames = new ArrayList<String>();

	public PDFMergerUtility() {
	}

	/**
	 * Adds a source document and the file name to render on its pages (none if null).
	 */
	public void addSource(InputStream stream, String fileName) {
		sources.add(stream);
		fileNames.add(fileName);
	}

	public void mergeDocuments(OutputStream destinationStream) throws IOException {
		PDDocument destination = new PDDocument();
		ArrayList<PDDocument> sourceDocuments = new ArrayList<PDDocument>(sources.size());
		int i = 0;
		try {
			org.apache.pdfbox.multipdf.PDFMergerUtility appender = new org.apache.pdfbox.multipdf.PDFMergerUtility();
			appender.setIgnoreAcroFormErrors(true);
			PDFont font = null;
			while (i < sources.size()) {
				PDDocument source;
				InputStream stream = sources.get(i);
				try {
					source = Loader.loadPDF(new RandomAccessReadBuffer(stream));
				} finally {
					stream.close();
				}
				// the sources must stay open until the merged document is saved:
				sourceDocuments.add(source);
				int firstPage = destination.getNumberOfPages();
				appender.appendDocument(destination, source);
				String fileNameLabel = fileNames.get(i) != null
						? L10nUtil.getMessage(MessageCodes.AGGREGATED_PDF_FILENAMES_FORMAT, DefaultMessages.AGGREGATED_PDF_FILENAMES_FORMAT, fileNames.get(i))
						: null;
				if (!CommonUtil.isEmptyString(fileNameLabel)) {
					if (font == null) {
						font = PDFFonts.loadFont(FILE_NAME_FONT, destination, null);
					}
					for (int p = firstPage; p < destination.getNumberOfPages(); p++) {
						stampFileName(destination, destination.getPage(p), font, fileNameLabel);
					}
				}
				i++;
			}
			destination.save(destinationStream);
		} finally {
			destination.close();
			for (PDDocument source : sourceDocuments) {
				source.close();
			}
			// the streams of the sources not loaded (after an error):
			for (int j = i + 1; j < sources.size(); j++) {
				sources.get(j).close();
			}
		}
	}

	private static void stampFileName(PDDocument document, PDPage page, PDFont font, String fileNameLabel) throws IOException {
		// reset the graphics state, so existing page transformations (like scaling or rotation) do not move the text:
		PDPageContentStream contentStream = new PDPageContentStream(document, page, AppendMode.APPEND, true, true);
		try {
			PDRectangle mediaBox = page.getMediaBox();
			float x = 5.0f;
			float y = mediaBox.getHeight() - 10.0f;
			PDFUtil.renderTextLine(contentStream, font, PDFUtil.FontSize.MEDIUM, Color.BLACK, fileNameLabel, x, y, PDFUtil.Alignment.TOP_LEFT);
		} finally {
			contentStream.close();
		}
	}
}
