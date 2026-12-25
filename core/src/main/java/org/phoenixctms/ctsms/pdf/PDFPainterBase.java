package org.phoenixctms.ctsms.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentCatalog;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDMetadata;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.xmpbox.XMPMetadata;
import org.apache.xmpbox.schema.AdobePDFSchema;
import org.apache.xmpbox.schema.DublinCoreSchema;
import org.apache.xmpbox.schema.XMPBasicSchema;
import org.apache.xmpbox.xml.XmpSerializer;
import org.phoenixctms.ctsms.vo.CourseOutVO;
import org.phoenixctms.ctsms.vo.DepartmentVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;

public abstract class PDFPainterBase implements PDFContentPainter {

	protected Date now;
	private ArrayList<Integer> totalPageCounts;
	private int pageNum;
	private int templatePageNum;
	private boolean drawPageNumbers;
	// the department whose settings and labels apply to what is drawn next, null for the ones of the files:
	private Long departmentId;
	private ArrayList<Long> pageDepartmentIds;
	protected final static String DEFAULT_BASE_FONT = "Helvetica";

	protected PDFPainterBase() {
		now = new Date();
		totalPageCounts = new ArrayList<Integer>();
		pageDepartmentIds = new ArrayList<Long>();
	}

	/**
	 * The department of the entity the cursor is at. Each painter sets it in updateCursor, and passes it to every lookup
	 * of a setting or label that may differ per department. Settings read once per document (fonts, images) are looked
	 * up without it.
	 */
	public Long getDepartmentId() {
		return departmentId;
	}

	protected void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	protected static Long getDepartmentId(DepartmentVO department) {
		return department != null ? department.getId() : null;
	}

	protected static Long getDepartmentId(StaffOutVO staff) {
		return staff != null ? getDepartmentId(staff.getDepartment()) : null;
	}

	protected static Long getDepartmentId(CourseOutVO course) {
		return course != null ? getDepartmentId(course.getDepartment()) : null;
	}

	protected static Long getDepartmentId(TrialOutVO trial) {
		return trial != null ? getDepartmentId(trial.getDepartment()) : null;
	}

	protected static Long getDepartmentId(ProbandOutVO proband) {
		return proband != null ? getDepartmentId(proband.getDepartment()) : null;
	}

	@Override
	public void drawPageBreakNewPage(PDPageContentStream contentStream) throws Exception {
	}

	@Override
	public void drawPageBreakOldPage(PDPageContentStream contentStream) throws Exception {
	}

	@Override
	public void splitNextBlock() throws Exception {
	}

	protected abstract void drawPageNumber(PDFImprinter writer, PDPage page, int pageNumber, int totalPages) throws IOException;

	@Override
	public void drawPageNumbers(PDFImprinter writer)
			throws Exception {
		if (drawPageNumbers) {
			int i = 1;
			int j = 0;
			int page = 0;
			Long cursorDepartmentId = departmentId;
			try {
				Iterator<PDPage> it = writer.getDocument().getPages().iterator();
				while (it.hasNext()) {
					int totalPages = totalPageCounts.get(j);
					// the number of a page is drawn with the settings of the department the page was started for:
					departmentId = page < pageDepartmentIds.size() ? pageDepartmentIds.get(page) : null;
					drawPageNumber(writer, it.next(), i, totalPages);
					page++;
					i++;
					if (i > totalPages) {
						j++;
						i = 1;
					}
				}
			} finally {
				departmentId = cursorDepartmentId;
			}
		}
	}

	@Override
	public int getTemplatePageNum() {
		return templatePageNum;
	}

	@Override
	public void reset() {
		now.setTime(System.currentTimeMillis());
		pageNum = 0;
		templatePageNum = 0;
		totalPageCounts.clear();
		departmentId = null;
		pageDepartmentIds.clear();
	}

	public void setDrawPageNumbers(boolean drawPageNumbers) {
		this.drawPageNumbers = drawPageNumbers;
	}

	public void setMetadata(PDDocument doc) throws Exception {
		PDDocumentCatalog catalog = doc.getDocumentCatalog();
		PDDocumentInformation info = doc.getDocumentInformation();
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(now);
		XMPMetadata metadata = XMPMetadata.createXMPMetadata();
		AdobePDFSchema pdfSchema = metadata.createAndAddAdobePDFSchema();
		if (info.getKeywords() != null) {
			pdfSchema.setKeywords(info.getKeywords());
		}
		if (info.getProducer() != null) {
			pdfSchema.setProducer(info.getProducer());
		}
		XMPBasicSchema basicSchema = metadata.createAndAddXMPBasicSchema();
		basicSchema.setModifyDate(cal);
		basicSchema.setCreateDate(cal);
		if (info.getCreator() != null) {
			basicSchema.setCreatorTool(info.getCreator());
		}
		basicSchema.setMetadataDate(cal);
		DublinCoreSchema dcSchema = metadata.createAndAddDublinCoreSchema();
		if (info.getTitle() != null) {
			dcSchema.setTitle(info.getTitle());
		}
		dcSchema.addCreator("PDFBox");
		if (info.getSubject() != null) {
			dcSchema.setDescription(info.getSubject());
		}
		ByteArrayOutputStream xmp = new ByteArrayOutputStream();
		new XmpSerializer().serialize(metadata, xmp, true);
		PDMetadata metadataStream = new PDMetadata(doc);
		metadataStream.importXMPMetadata(xmp.toByteArray());
		catalog.setMetadata(metadataStream);
	}

	protected void startNewPage(boolean reset) {
		startNewPage(reset, reset);
	}

	protected void startNewPage(boolean resetTemplate, boolean resetPageCount) {
		pageNum++;
		pageDepartmentIds.add(departmentId);
		if (resetTemplate) {
			templatePageNum = 1;
		} else {
			templatePageNum++;
		}
		if (resetPageCount) {
			totalPageCounts.add(1);
		} else {
			totalPageCounts.set(totalPageCounts.size() - 1, totalPageCounts.get(totalPageCounts.size() - 1) + 1);
		}
	}

	public Collection<byte[]> getAppendDocuments() {
		return null;
	}

	private final static float SKETCH_IMAGE_MAX_HEIGHT_RATIO = 0.75f;

	/**
	 * The height a sketch image is scaled down to, so a sketch field fits on a page together with the page headers:
	 * the configured height, else a part of the printable height of the page.
	 */
	protected static float getSketchImageMaxHeight(Float maxHeight, PDRectangle pageSize, boolean landscape, float upperMargin, float lowerMargin) {
		if (maxHeight != null) {
			return maxHeight;
		}
		return SKETCH_IMAGE_MAX_HEIGHT_RATIO * ((landscape ? pageSize.getWidth() : pageSize.getHeight()) - upperMargin - lowerMargin);
	}

	public void startNewPages(int pageCount) {
		pageNum += pageCount;
		for (int i = 0; i < pageCount; i++) {
			pageDepartmentIds.add(departmentId);
		}
		totalPageCounts.set(totalPageCounts.size() - 1, totalPageCounts.get(totalPageCounts.size() - 1) + pageCount);
	}
}
