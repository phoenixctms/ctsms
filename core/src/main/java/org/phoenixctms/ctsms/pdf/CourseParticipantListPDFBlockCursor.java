package org.phoenixctms.ctsms.pdf;

import org.apache.pdfbox.pdmodel.font.PDFont;
import org.phoenixctms.ctsms.vo.CourseOutVO;

public class CourseParticipantListPDFBlockCursor extends PDFBlockCursor {

	protected CourseParticipantListPDFPainter painter;
	protected CourseOutVO course;

	public CourseParticipantListPDFBlockCursor(CourseParticipantListPDFPainter painter) {
		this.painter = painter;
	}

	@Override
	public Long getDepartmentId() {
		return painter.getDepartmentId();
	}

	public CourseOutVO getCourse() {
		return course;
	}

	public PDFont getFontA() {
		return painter.getFontA();
	}

	public PDFont getFontB() {
		return painter.getFontB();
	}

	public PDFont getFontC() {
		return painter.getFontC();
	}

	public void setCourse(CourseOutVO course) {
		this.course = course;
	}
}
