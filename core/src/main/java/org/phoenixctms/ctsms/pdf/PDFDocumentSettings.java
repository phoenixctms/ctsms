package org.phoenixctms.ctsms.pdf;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * The PDF settings that are read once per document, before the first page: fonts, images and their sizes (the images
 * of all pages are prepared up front, for the page layout of the files), the painter class, and what the services read
 * to load the data. A document can hold entities of several departments, so these settings are the ones of the files
 * for all departments: they are looked up without a department, and a department cannot have settings of its own for them
 * (see DepartmentSettings). All other settings are looked up with the department of the entity being drawn.
 *
 * A new setting belongs here if any of its lookups has no department at hand. Settings that are not read at all are
 * listed too.
 */
public final class PDFDocumentSettings {

	public final static Set<String> CV = set(
			CVPDFSettingCodes.GRAPH_MAX_STAFF_INSTANCES,
			CVPDFSettingCodes.POSITION_DATE_PATTERN,
			CVPDFSettingCodes.FONT_A,
			CVPDFSettingCodes.FONT_B,
			CVPDFSettingCodes.FONT_C,
			CVPDFSettingCodes.PAGE_UPPER_MARGIN,
			CVPDFSettingCodes.PAGE_FRAME_LINE_WIDTH,
			CVPDFSettingCodes.SHOW_IMAGES,
			CVPDFSettingCodes.IMAGE_WIDTH,
			CVPDFSettingCodes.IMAGE_HEIGHT,
			CVPDFSettingCodes.IMAGE_MAX_WIDTH,
			CVPDFSettingCodes.IMAGE_QUALITY,
			CVPDFSettingCodes.IMAGE_DPI,
			CVPDFSettingCodes.SHOW_PAGE_NUMBERS,
			CVPDFSettingCodes.PAINTER_CLASS,
			CVPDFSettingCodes.PAINTER_SOURCE_FILES,
			CVPDFSettingCodes.PASSED_COURSES_ONLY);

	public final static Set<String> TRAINING_RECORD = set(
			TrainingRecordPDFSettingCodes.GRAPH_MAX_STAFF_INSTANCES,
			TrainingRecordPDFSettingCodes.FONT_A,
			TrainingRecordPDFSettingCodes.FONT_B,
			TrainingRecordPDFSettingCodes.FONT_C,
			TrainingRecordPDFSettingCodes.SELECTION_ITEM_IMAGE_WIDTH,
			TrainingRecordPDFSettingCodes.SELECTION_ITEM_IMAGE_HEIGHT,
			TrainingRecordPDFSettingCodes.SELECTION_ITEM_IMAGE_QUALITY,
			TrainingRecordPDFSettingCodes.SELECTION_ITEM_IMAGE_DPI,
			TrainingRecordPDFSettingCodes.SELECTION_ITEM_IMAGE_BG_COLOR,
			TrainingRecordPDFSettingCodes.CHECKBOX_CHECKED_IMAGE_FILE_NAME,
			TrainingRecordPDFSettingCodes.CHECKBOX_UNCHECKED_IMAGE_FILE_NAME,
			TrainingRecordPDFSettingCodes.PAGE_UPPER_MARGIN,
			TrainingRecordPDFSettingCodes.SHOW_PAGE_NUMBERS,
			TrainingRecordPDFSettingCodes.PAINTER_CLASS,
			TrainingRecordPDFSettingCodes.PAINTER_SOURCE_FILES,
			TrainingRecordPDFSettingCodes.PASSED_COURSES_ONLY,
			TrainingRecordPDFSettingCodes.USER_TIME_ZONE);

	public final static Set<String> REIMBURSEMENTS = set(
			ReimbursementsPDFSettingCodes.FONT_A,
			ReimbursementsPDFSettingCodes.FONT_B,
			ReimbursementsPDFSettingCodes.FONT_C,
			ReimbursementsPDFSettingCodes.FONT_D,
			ReimbursementsPDFSettingCodes.FONT_E,
			ReimbursementsPDFSettingCodes.FONT_F,
			ReimbursementsPDFSettingCodes.PAGE_UPPER_MARGIN,
			ReimbursementsPDFSettingCodes.SHOW_PAGE_NUMBERS,
			ReimbursementsPDFSettingCodes.PAINTER_CLASS,
			ReimbursementsPDFSettingCodes.PAINTER_SOURCE_FILES);

	public final static Set<String> COURSE_PARTICIPANT_LIST = set(
			CourseParticipantListPDFSettingCodes.GRAPH_MAX_COURSE_INSTANCES,
			CourseParticipantListPDFSettingCodes.FONT_A,
			CourseParticipantListPDFSettingCodes.FONT_B,
			CourseParticipantListPDFSettingCodes.FONT_C,
			CourseParticipantListPDFSettingCodes.PAGE_FRAME_LINE_WIDTH,
			CourseParticipantListPDFSettingCodes.PAGE_UPPER_MARGIN,
			CourseParticipantListPDFSettingCodes.FRAME_COLOR,
			CourseParticipantListPDFSettingCodes.SHOW_PAGE_NUMBERS,
			CourseParticipantListPDFSettingCodes.PAINTER_CLASS,
			CourseParticipantListPDFSettingCodes.PAINTER_SOURCE_FILES);

	public final static Set<String> COURSE_CERTIFICATE = set(
			CourseCertificatePDFSettingCodes.FONT_A,
			CourseCertificatePDFSettingCodes.FONT_B,
			CourseCertificatePDFSettingCodes.FONT_C,
			CourseCertificatePDFSettingCodes.PAGE_UPPER_MARGIN,
			CourseCertificatePDFSettingCodes.GRAPH_MAX_STAFF_INSTANCES,
			CourseCertificatePDFSettingCodes.SHOW_PAGE_NUMBERS,
			CourseCertificatePDFSettingCodes.PAINTER_CLASS,
			CourseCertificatePDFSettingCodes.PAINTER_SOURCE_FILES);

	public final static Set<String> ECRF_SPECIFICATION = set(
			EcrfSpecificationPDFSettingCodes.Y_PAGE_TITLE_INDENT,
			EcrfSpecificationPDFSettingCodes.SHOW_PAGE_NUMBERS,
			EcrfSpecificationPDFSettingCodes.DATE_TIME_USER_TIME_ZONE);

	public final static Set<String> ECRF = set(
			EcrfPDFSettingCodes.FONT_A,
			EcrfPDFSettingCodes.FONT_B,
			EcrfPDFSettingCodes.FONT_C,
			EcrfPDFSettingCodes.FONT_D,
			EcrfPDFSettingCodes.LANDSCAPE,
			EcrfPDFSettingCodes.SHOW_PAGE_NUMBERS,
			EcrfPDFSettingCodes.PAGE_UPPER_MARGIN,
			EcrfPDFSettingCodes.BLOCKS_UPPER_MARGIN,
			EcrfPDFSettingCodes.BLOCKS_LOWER_MARGIN,
			EcrfPDFSettingCodes.BLOCKS_LEFT_MARGIN,
			EcrfPDFSettingCodes.BLOCKS_RIGHT_MARGIN,
			EcrfPDFSettingCodes.X_FRAME_INDENT,
			EcrfPDFSettingCodes.X_BOX_FRAME_INDENT,
			EcrfPDFSettingCodes.CHECKBOX_CHECKED_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.CHECKBOX_CHECKED_PRESET_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.CHECKBOX_UNCHECKED_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.RADIO_ON_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.RADIO_ON_PRESET_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.RADIO_OFF_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.SELECTBOX_CHECKED_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.SELECTBOX_CHECKED_PRESET_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.SELECTBOX_UNCHECKED_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_WIDTH,
			EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_HEIGHT,
			EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_QUALITY,
			EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_DPI,
			EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_BG_COLOR,
			EcrfPDFSettingCodes.SIGNATURE_VALID_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.SIGNATURE_INVALID_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.SIGNATURE_AVAILABLE_IMAGE_FILE_NAME,
			EcrfPDFSettingCodes.SIGNATURE_IMAGE_WIDTH,
			EcrfPDFSettingCodes.SIGNATURE_IMAGE_HEIGHT,
			EcrfPDFSettingCodes.SIGNATURE_IMAGE_QUALITY,
			EcrfPDFSettingCodes.SIGNATURE_IMAGE_DPI,
			EcrfPDFSettingCodes.SIGNATURE_IMAGE_BG_COLOR,
			EcrfPDFSettingCodes.SKETCH_IMAGE_QUALITY,
			EcrfPDFSettingCodes.SKETCH_IMAGE_DPI,
			EcrfPDFSettingCodes.SKETCH_IMAGE_BG_COLOR,
			EcrfPDFSettingCodes.RENDER_SKETCH_IMAGES,
			EcrfPDFSettingCodes.RENDER_FILE_IMAGES,
			EcrfPDFSettingCodes.FILE_IMAGE_MAX_HEIGHT,
			EcrfPDFSettingCodes.SKETCH_IMAGE_MAX_HEIGHT,
			EcrfPDFSettingCodes.SHOW_SKETCH_REGIONS,
			EcrfPDFSettingCodes.ECRF_FIELD_STATUS_QUEUES,
			EcrfPDFSettingCodes.AUDIT_TRAIL,
			EcrfPDFSettingCodes.SHOW_PROBAND_LIST_ENTRY_TAGS,
			EcrfPDFSettingCodes.SHOW_ALL_PROBAND_LIST_ENTRY_TAGS,
			EcrfPDFSettingCodes.PAINTER_CLASS,
			EcrfPDFSettingCodes.PAINTER_SOURCE_FILES);

	public final static Set<String> INQUIRIES = set(
			InquiriesPDFSettingCodes.FONT_A,
			InquiriesPDFSettingCodes.FONT_B,
			InquiriesPDFSettingCodes.FONT_C,
			InquiriesPDFSettingCodes.FONT_D,
			InquiriesPDFSettingCodes.LANDSCAPE,
			InquiriesPDFSettingCodes.SHOW_PAGE_NUMBERS,
			InquiriesPDFSettingCodes.PAGE_UPPER_MARGIN,
			InquiriesPDFSettingCodes.BLOCKS_UPPER_MARGIN,
			InquiriesPDFSettingCodes.BLOCKS_LOWER_MARGIN,
			InquiriesPDFSettingCodes.BLOCKS_LEFT_MARGIN,
			InquiriesPDFSettingCodes.BLOCKS_RIGHT_MARGIN,
			InquiriesPDFSettingCodes.INDEX_FRAME_LINE_WIDTH,
			InquiriesPDFSettingCodes.X_FRAME_INDENT,
			InquiriesPDFSettingCodes.X_BOX_FRAME_INDENT,
			InquiriesPDFSettingCodes.CHECKBOX_CHECKED_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.CHECKBOX_CHECKED_PRESET_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.CHECKBOX_UNCHECKED_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.RADIO_ON_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.RADIO_ON_PRESET_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.RADIO_OFF_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.SELECTBOX_CHECKED_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.SELECTBOX_CHECKED_PRESET_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.SELECTBOX_UNCHECKED_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_WIDTH,
			InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_HEIGHT,
			InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_QUALITY,
			InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_DPI,
			InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_BG_COLOR,
			InquiriesPDFSettingCodes.SIGNATURE_VALUE_LENGTH,
			InquiriesPDFSettingCodes.SIGNATURE_VALID_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.SIGNATURE_INVALID_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.SIGNATURE_AVAILABLE_IMAGE_FILE_NAME,
			InquiriesPDFSettingCodes.SIGNATURE_IMAGE_WIDTH,
			InquiriesPDFSettingCodes.SIGNATURE_IMAGE_HEIGHT,
			InquiriesPDFSettingCodes.SIGNATURE_IMAGE_QUALITY,
			InquiriesPDFSettingCodes.SIGNATURE_IMAGE_DPI,
			InquiriesPDFSettingCodes.SIGNATURE_IMAGE_BG_COLOR,
			InquiriesPDFSettingCodes.SKETCH_IMAGE_QUALITY,
			InquiriesPDFSettingCodes.SKETCH_IMAGE_DPI,
			InquiriesPDFSettingCodes.SKETCH_IMAGE_BG_COLOR,
			InquiriesPDFSettingCodes.RENDER_SKETCH_IMAGES,
			InquiriesPDFSettingCodes.RENDER_FILE_IMAGES,
			InquiriesPDFSettingCodes.FILE_IMAGE_MAX_HEIGHT,
			InquiriesPDFSettingCodes.SKETCH_IMAGE_MAX_HEIGHT,
			InquiriesPDFSettingCodes.SHOW_SKETCH_REGIONS,
			InquiriesPDFSettingCodes.PAINTER_CLASS,
			InquiriesPDFSettingCodes.PAINTER_SOURCE_FILES,
			InquiriesPDFSettingCodes.SHOW_QRCODE,
			InquiriesPDFSettingCodes.QRCODE_COLOR,
			InquiriesPDFSettingCodes.QRCODE_IMAGE_WIDTH,
			InquiriesPDFSettingCodes.QRCODE_IMAGE_HEIGHT,
			InquiriesPDFSettingCodes.QRCODE_IMAGE_MARGIN,
			InquiriesPDFSettingCodes.QRCODE_IMAGE_QUALITY,
			InquiriesPDFSettingCodes.QRCODE_IMAGE_DPI,
			InquiriesPDFSettingCodes.QRCODE_IMAGE_BG_COLOR);

	public final static Set<String> PROBAND_LETTER = set(
			ProbandLetterPDFSettingCodes.GRAPH_MAX_PROBAND_INSTANCES,
			ProbandLetterPDFSettingCodes.FONT_A,
			ProbandLetterPDFSettingCodes.FONT_B,
			ProbandLetterPDFSettingCodes.FONT_C,
			ProbandLetterPDFSettingCodes.X_FRAME_INDENT,
			ProbandLetterPDFSettingCodes.Y_FRAME_INDENT,
			ProbandLetterPDFSettingCodes.PAGE_UPPER_MARGIN,
			ProbandLetterPDFSettingCodes.SHOW_PAGE_NUMBERS,
			ProbandLetterPDFSettingCodes.PAINTER_CLASS,
			ProbandLetterPDFSettingCodes.PAINTER_SOURCE_FILES,
			ProbandLetterPDFSettingCodes.SHOW_QRCODE,
			ProbandLetterPDFSettingCodes.QRCODE_COLOR,
			ProbandLetterPDFSettingCodes.QRCODE_IMAGE_WIDTH,
			ProbandLetterPDFSettingCodes.QRCODE_IMAGE_HEIGHT,
			ProbandLetterPDFSettingCodes.QRCODE_IMAGE_MARGIN,
			ProbandLetterPDFSettingCodes.QRCODE_IMAGE_QUALITY,
			ProbandLetterPDFSettingCodes.QRCODE_IMAGE_DPI,
			ProbandLetterPDFSettingCodes.QRCODE_IMAGE_BG_COLOR);

	public final static Set<String> PROBAND_LIST_ENTRY_TAGS = set(
			ProbandListEntryTagsPDFSettingCodes.FONT_A,
			ProbandListEntryTagsPDFSettingCodes.FONT_B,
			ProbandListEntryTagsPDFSettingCodes.FONT_C,
			ProbandListEntryTagsPDFSettingCodes.FONT_D,
			ProbandListEntryTagsPDFSettingCodes.LANDSCAPE,
			ProbandListEntryTagsPDFSettingCodes.SHOW_PAGE_NUMBERS,
			ProbandListEntryTagsPDFSettingCodes.PAGE_UPPER_MARGIN,
			ProbandListEntryTagsPDFSettingCodes.BLOCKS_UPPER_MARGIN,
			ProbandListEntryTagsPDFSettingCodes.BLOCKS_LOWER_MARGIN,
			ProbandListEntryTagsPDFSettingCodes.BLOCKS_LEFT_MARGIN,
			ProbandListEntryTagsPDFSettingCodes.BLOCKS_RIGHT_MARGIN,
			ProbandListEntryTagsPDFSettingCodes.INDEX_FRAME_LINE_WIDTH,
			ProbandListEntryTagsPDFSettingCodes.X_FRAME_INDENT,
			ProbandListEntryTagsPDFSettingCodes.X_BOX_FRAME_INDENT,
			ProbandListEntryTagsPDFSettingCodes.CHECKBOX_CHECKED_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.CHECKBOX_CHECKED_PRESET_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.CHECKBOX_UNCHECKED_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.RADIO_ON_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.RADIO_ON_PRESET_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.RADIO_OFF_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.SELECTBOX_CHECKED_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.SELECTBOX_CHECKED_PRESET_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.SELECTBOX_UNCHECKED_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.SELECTION_ITEM_IMAGE_WIDTH,
			ProbandListEntryTagsPDFSettingCodes.SELECTION_ITEM_IMAGE_HEIGHT,
			ProbandListEntryTagsPDFSettingCodes.SELECTION_ITEM_IMAGE_QUALITY,
			ProbandListEntryTagsPDFSettingCodes.SELECTION_ITEM_IMAGE_DPI,
			ProbandListEntryTagsPDFSettingCodes.SELECTION_ITEM_IMAGE_BG_COLOR,
			ProbandListEntryTagsPDFSettingCodes.SIGNATURE_VALUE_LENGTH,
			ProbandListEntryTagsPDFSettingCodes.SIGNATURE_VALID_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.SIGNATURE_INVALID_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.SIGNATURE_AVAILABLE_IMAGE_FILE_NAME,
			ProbandListEntryTagsPDFSettingCodes.SIGNATURE_IMAGE_WIDTH,
			ProbandListEntryTagsPDFSettingCodes.SIGNATURE_IMAGE_HEIGHT,
			ProbandListEntryTagsPDFSettingCodes.SIGNATURE_IMAGE_QUALITY,
			ProbandListEntryTagsPDFSettingCodes.SIGNATURE_IMAGE_DPI,
			ProbandListEntryTagsPDFSettingCodes.SIGNATURE_IMAGE_BG_COLOR,
			ProbandListEntryTagsPDFSettingCodes.SKETCH_IMAGE_QUALITY,
			ProbandListEntryTagsPDFSettingCodes.SKETCH_IMAGE_DPI,
			ProbandListEntryTagsPDFSettingCodes.SKETCH_IMAGE_BG_COLOR,
			ProbandListEntryTagsPDFSettingCodes.RENDER_SKETCH_IMAGES,
			ProbandListEntryTagsPDFSettingCodes.RENDER_FILE_IMAGES,
			ProbandListEntryTagsPDFSettingCodes.FILE_IMAGE_MAX_HEIGHT,
			ProbandListEntryTagsPDFSettingCodes.SKETCH_IMAGE_MAX_HEIGHT,
			ProbandListEntryTagsPDFSettingCodes.SHOW_SKETCH_REGIONS,
			ProbandListEntryTagsPDFSettingCodes.PAINTER_CLASS,
			ProbandListEntryTagsPDFSettingCodes.PAINTER_SOURCE_FILES);

	private static Set<String> set(String... keys) {
		return Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(keys)));
	}

	private PDFDocumentSettings() {
	}
}
