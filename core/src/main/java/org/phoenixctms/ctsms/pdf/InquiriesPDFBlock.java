package org.phoenixctms.ctsms.pdf;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;

import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.pdf.PDFUtil.Alignment;
import org.phoenixctms.ctsms.pdf.PDFUtil.FontSize;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.InquiryValueOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;

public class InquiriesPDFBlock extends InputFieldPDFBlock {

	public enum BlockType {
		PAGE_TITLE,
		NEW_PROBAND_TRIAL,
		NEW_CATEGORY,
		INPUT_FIELD,
		END_OF_CATEGORY,
	}

	protected InquiryValueOutVO value;
	protected ProbandOutVO proband;
	protected TrialOutVO trial;
	protected VisitOutVO visit;
	protected String category;
	protected BlockType type;
	protected boolean inserted = false;
	protected Date now;

	public InquiriesPDFBlock(BlockType type, boolean inserted) {
		super();
		this.type = type;
		this.inserted = inserted;
	}

	@Override
	protected String getTitleL10nKey() {
		return value.getInquiry().getTitleL10nKey();
	}

	public InquiriesPDFBlock(InquiriesPDFBlock block, BlockType type, boolean inserted) {
		super(block);
		value = block.value;
		proband = block.proband;
		trial = block.trial;
		visit = block.visit;
		category = block.category;
		this.type = type;
		now = block.now;
		this.inserted = inserted;
	}

	public InquiriesPDFBlock(InquiriesPDFBlock block, boolean inserted) {
		this(block, block.type, inserted);
	}

	public InquiriesPDFBlock(InquiryValueOutVO value, PDFJpeg ximage, PDFJpeg illustration, boolean blank) {
		super(value.getInquiry().getField(), ximage, illustration, blank);
		this.value = value;
		this.type = BlockType.INPUT_FIELD;
	}

	public InquiriesPDFBlock(ProbandOutVO proband, TrialOutVO trial, VisitOutVO visit, PDFJpeg ximage, Date now, boolean blank) {
		super();
		this.proband = proband;
		this.trial = trial;
		this.visit = visit;
		this.ximage = ximage;
		this.now = now;
		this.blank = blank;
		this.type = BlockType.NEW_PROBAND_TRIAL;
	}

	public InquiriesPDFBlock(String category) {
		super();
		this.category = category;
		this.type = BlockType.NEW_CATEGORY;
	}

	@Override
	protected boolean getBooleanValue() {
		return value.getBooleanValue();
	}

	public String getCategory() {
		return category;
	}

	@Override
	protected String getComment() {
		return value.getInquiry().getComment();
	}

	@Override
	protected Date getDateValue() {
		return value.getDateValue();
	}

	@Override
	protected SimpleDateFormat getDateValueFormat(Long departmentId, boolean isUserTimezone) {
		return Settings.getSimpleDateFormat(InquiriesPDFSettingCodes.DATE_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.DATE_VALUE_PATTERN,
				Locales.INQUIRIES_PDF, isUserTimezone);
	}

	@Override
	protected String getDateValueFormatPattern(Long departmentId) {
		return Settings.getString(InquiriesPDFSettingCodes.DATE_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.DATE_VALUE_PATTERN);
	}

	@Override
	protected String getDecimalSeparator(Long departmentId) {
		return Settings.getString(InquiriesPDFSettingCodes.DECIMAL_SEPARATOR, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.DECIMAL_SEPARATOR);
	}

	@Override
	protected float getFieldFrameLineWidth(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.FIELD_FRAME_LINE_WIDTH, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.FIELD_FRAME_LINE_WIDTH);
	}

	@Override
	protected String getFileName() {
		return value != null && value.getFileValue() != null ? value.getFileValue().getFileName() : null;
	}

	@Override
	protected Long getFileSize() {
		return value != null && value.getFileValue() != null ? value.getFileValue().getSize() : null;
	}

	@Override
	protected Double getFloatValue() {
		return value.getFloatValue();
	}

	@Override
	protected DecimalFormat getFloatValueFormat(Long departmentId) {
		return Settings
				.getDecimalFormat(InquiriesPDFSettingCodes.FLOAT_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.FLOAT_VALUE_PATTERN, Locales.INQUIRIES_PDF);
	}

	@Override
	protected String getFloatValueFormatPattern(Long departmentId) {
		return Settings.getString(InquiriesPDFSettingCodes.FLOAT_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.FLOAT_VALUE_PATTERN);
	}

	@Override
	protected Color getFrameColor(Long departmentId) {
		return Settings.getColor(InquiriesPDFSettingCodes.FRAME_COLOR, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.FRAME_COLOR);
	}

	public float getHeight(InquiriesPDFBlockCursor cursor) throws Exception {
		return renderBlock(null, cursor);
	}

	/**
	 * A part of a field split across pages: the units [from, to) of it, to null for the last part.
	 */
	public InquiriesPDFBlock getPart(int from, Integer to) {
		InquiriesPDFBlock part = new InquiriesPDFBlock(this, false);
		part.setPart(from, to);
		return part;
	}

	@Override
	protected Float getHorizontalSelectionItemWidth(Long departmentId) {
		return Settings.getFloatNullable(InquiriesPDFSettingCodes.HORIZONTAL_SELECTION_ITEM_WIDTH, Bundle.INQUIRIES_PDF, departmentId,
				InquiriesPDFDefaultSettings.HORIZONTAL_SELECTION_ITEM_WIDTH);
	}

	@Override
	protected String getInputFieldTopCommentLabel(Long departmentId, String comment) {
		return L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, departmentId, InquiriesPDFLabelCodes.INPUT_FIELD_TOP_COMMENT, PDFUtil.DEFAULT_LABEL, comment);
	}

	@Override
	protected String getInputFieldBottomCommentLabel(Long departmentId, String comment) {
		return L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, departmentId, InquiriesPDFLabelCodes.INPUT_FIELD_BOTTOM_COMMENT, PDFUtil.DEFAULT_LABEL, comment);
	}

	@Override
	protected String getInputFieldNameLabel(Long departmentId, String name, String position) {
		return L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, departmentId, InquiriesPDFLabelCodes.INPUT_FIELD_NAME, PDFUtil.DEFAULT_LABEL, name, position);
	}

	@Override
	protected String getInputFieldTitleLabel(Long departmentId, String position, String title) {
		return L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, departmentId, InquiriesPDFLabelCodes.INPUT_FIELD_TITLE, PDFUtil.DEFAULT_LABEL, position, title);
	}

	@Override
	protected String getInputFieldTitleOptionalLabel(Long departmentId, String position, String title) {
		return L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, departmentId, InquiriesPDFLabelCodes.INPUT_FIELD_TITLE_OPTIONAL, PDFUtil.DEFAULT_LABEL, position, title);
	}

	@Override
	protected String getInputFieldValidationErrorMessageLabel(Long departmentId, String validationErrorMessage) {
		return L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, departmentId, InquiriesPDFLabelCodes.INPUT_FIELD_VALIDATION_ERROR_MESSAGE, PDFUtil.DEFAULT_LABEL, validationErrorMessage);
	}

	@Override
	protected DecimalFormat getIntegerValueFormat(Long departmentId) {
		return Settings.getDecimalFormat(InquiriesPDFSettingCodes.INTEGER_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.INTEGER_VALUE_PATTERN,
				Locales.INQUIRIES_PDF);
	}

	@Override
	protected String getIntegerValueFormatPattern(Long departmentId) {
		return Settings.getString(InquiriesPDFSettingCodes.INTEGER_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.INTEGER_VALUE_PATTERN);
	}

	@Override
	protected Locales getLabelLocale() {
		return Locales.INQUIRIES_PDF;
	}

	@Override
	protected Long getLongValue() {
		return value.getLongValue();
	}

	@Override
	protected String getModifiedLabel(Long departmentId, String modifiedUser, String modifiedTimestamp) {
		return L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, departmentId, InquiriesPDFLabelCodes.MODIFIED_LABEL, PDFUtil.DEFAULT_LABEL, modifiedUser, modifiedTimestamp);
	}

	@Override
	protected Date getModifiedTimestamp() {
		return value.getModifiedTimestamp();
	}

	@Override
	protected SimpleDateFormat getModifiedTimestampFormat(Long departmentId) {
		return Settings.getSimpleDateFormat(InquiriesPDFSettingCodes.MODIFIED_TIMESTAMP_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.MODIFIED_TIMESTAMP_PATTERN,
				Locales.INQUIRIES_PDF,
				Settings.getBoolean(InquiriesPDFSettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.DATE_TIME_USER_TIME_ZONE));
	}

	@Override
	protected UserOutVO getModifiedUser() {
		return value.getModifiedUser();
	}

	@Override
	protected float getMultiLineTextMinHeight(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.MULTI_LINE_TEXT_MIN_HEIGHT, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.MULTI_LINE_TEXT_MIN_HEIGHT);
	}

	@Override
	protected long getPosition() {
		return value.getInquiry().getPosition();
	}

	@Override
	protected Color getPresetTextColor(Long departmentId) {
		return Settings.getColor(InquiriesPDFSettingCodes.PRESET_TEXT_COLOR, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.PRESET_TEXT_COLOR);
	}

	public ProbandOutVO getProband() {
		return proband;
	}

	@Override
	protected boolean getRenderSketchImages(Long departmentId) {
		return Settings.getBoolean(InquiriesPDFSettingCodes.RENDER_SKETCH_IMAGES, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.RENDER_SKETCH_IMAGES);
	}

	@Override
	protected String getSelectionSetValueLabel(Long departmentId, String name, String value) {
		return L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, departmentId, InquiriesPDFLabelCodes.SELECTION_SET_VALUE_NAME, PDFUtil.DEFAULT_LABEL, name, value);
	}

	@Override
	protected Collection<InputFieldSelectionSetValueOutVO> getSelectionValues() {
		return value.getSelectionValues();
	}

	protected String getStatusTypeName() {
		if (trial != null && trial.getStatus() != null) {
			return L10nUtil.getTrialStatusTypeName(Locales.INQUIRIES_PDF, trial.getStatus().getNameL10nKey());
		}
		return "";
	}

	@Override
	protected Color getTextColor(Long departmentId) {
		return Settings.getColor(InquiriesPDFSettingCodes.TEXT_COLOR, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.TEXT_COLOR);
	}

	@Override
	protected String getTextValue() {
		return value.getTextValue();
	}

	@Override
	protected LightInputFieldUnitOutVO getUnit() {
		return value.getUnit();
	}

	@Override
	protected Date getTimestampValue() {
		return value.getTimestampValue();
	}

	@Override
	protected SimpleDateFormat getTimestampValueFormat(Long departmentId, boolean isUserTimezone) {
		return Settings.getSimpleDateFormat(InquiriesPDFSettingCodes.TIMESTAMP_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.TIMESTAMP_VALUE_PATTERN,
				Locales.INQUIRIES_PDF, isUserTimezone);
	}

	@Override
	protected String getTimestampValueFormatPattern(Long departmentId) {
		return Settings.getString(InquiriesPDFSettingCodes.TIMESTAMP_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.TIMESTAMP_VALUE_PATTERN);
	}

	@Override
	protected Date getTimeValue() {
		return value.getTimeValue();
	}

	@Override
	protected SimpleDateFormat getTimeValueFormat(Long departmentId, boolean isUserTimezone) {
		return Settings.getSimpleDateFormat(InquiriesPDFSettingCodes.TIME_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.TIME_VALUE_PATTERN,
				Locales.INQUIRIES_PDF, isUserTimezone);
	}

	@Override
	protected String getTimeValueFormatPattern(Long departmentId) {
		return Settings.getString(InquiriesPDFSettingCodes.TIME_VALUE_PATTERN, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.TIME_VALUE_PATTERN);
	}

	public TrialOutVO getTrial() {
		return trial;
	}

	public VisitOutVO getVisit() {
		return visit;
	}

	/**
	 * The trial name, for the inquiries of a visit the visit's name (it contains the trial name).
	 */
	protected String getTrialVisitName() {
		return visit != null ? visit.getUniqueName() : trial.getName();
	}

	public BlockType getType() {
		return type;
	}

	@Override
	protected Color getValidationErrorMessageTextColor(Long departmentId) {
		return Settings.getColor(InquiriesPDFSettingCodes.VALIDATION_ERROR_MESSAGE_TEXT_COLOR, Bundle.INQUIRIES_PDF, departmentId,
				InquiriesPDFDefaultSettings.VALIDATION_ERROR_MESSAGE_TEXT_COLOR);
	}

	@Override
	protected float getValueFrameLineWidth(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.VALUE_FRAME_LINE_WIDTH, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.VALUE_FRAME_LINE_WIDTH);
	}

	@Override
	protected float getXFieldColumnIndent(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.X_FIELD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.X_FIELD_COLUMN_INDENT);
	}

	@Override
	protected float getXFrameIndent(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.X_FRAME_INDENT, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.X_FRAME_INDENT);
	}

	@Override
	protected float getXSelectionItemImageLabelOffset(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.X_SELECTION_ITEM_IMAGE_LABEL_OFFSET, Bundle.INQUIRIES_PDF, departmentId,
				InquiriesPDFDefaultSettings.X_SELECTION_ITEM_IMAGE_LABEL_OFFSET);
	}

	@Override
	protected float getXSelectionItemIndent(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.X_SELECTION_ITEM_INDENT, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.X_SELECTION_ITEM_INDENT);
	}

	@Override
	protected float getXValueFrameIndent(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.X_VALUE_FRAME_INDENT, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.X_VALUE_FRAME_INDENT);
	}

	@Override
	protected float getYFrameIndent(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.Y_FRAME_INDENT, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.Y_FRAME_INDENT);
	}

	@Override
	protected float getYSelectionItemImageLabelOffset(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.Y_SELECTION_ITEM_IMAGE_LABEL_OFFSET, Bundle.INQUIRIES_PDF, departmentId,
				InquiriesPDFDefaultSettings.Y_SELECTION_ITEM_IMAGE_LABEL_OFFSET);
	}

	@Override
	protected float getYSelectionItemIndent(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.Y_SELECTION_ITEM_INDENT, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.Y_SELECTION_ITEM_INDENT);
	}

	@Override
	protected float getYValueFrameIndent(Long departmentId) {
		return Settings.getFloat(InquiriesPDFSettingCodes.Y_VALUE_FRAME_INDENT, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.Y_VALUE_FRAME_INDENT);
	}

	@Override
	protected boolean isDisabled() {
		return value.getInquiry().getDisabled();
	}

	@Override
	protected boolean isInputFieldLongTitle(Long departmentId) {
		String title = getInputFieldTitle(departmentId);
		if (title != null && title.length() > Settings.getInt(InquiriesPDFSettingCodes.LONG_TITLE_LENGTH, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.LONG_TITLE_LENGTH)) {
			return true;
		}
		return false;
	}

	@Override
	protected boolean isOptional() {
		return value.getInquiry().getOptional();
	}

	@Override
	protected boolean isPreset() {
		return value.getId() == null;
	}

	@Override
	protected boolean isShowModifiedLabel(Long departmentId) {
		return Settings.getBoolean(InquiriesPDFSettingCodes.SHOW_MODIFIED_LABEL, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.SHOW_MODIFIED_LABEL);
	}

	@Override
	protected boolean isShowPresetValues(Long departmentId) {
		return Settings.getBoolean(InquiriesPDFSettingCodes.SHOW_PRESET_VALUES, Bundle.INQUIRIES_PDF, departmentId, InquiriesPDFDefaultSettings.SHOW_PRESET_VALUES);
	}

	public float renderBlock(PDPageContentStream contentStream, InquiriesPDFBlockCursor cursor) throws Exception {
		float x;
		float y;
		float y1;
		float height1;
		float height2;
		float height;
		float width;
		switch (type) {
			case PAGE_TITLE:
				height = PDFUtil.renderMultilineText(contentStream, cursor.getFontB(), FontSize.BIG, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.PAGE_TITLE, PDFUtil.DEFAULT_LABEL,
								getTrialVisitName(),
								Long.toString(proband.getId()), proband.getInitials(), proband.getName(),
								proband.getDateOfBirth() != null ? Settings.getSimpleDateFormat(
										InquiriesPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
										Bundle.INQUIRIES_PDF, cursor.getDepartmentId(),
										InquiriesPDFDefaultSettings.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
										Locales.INQUIRIES_PDF) //no usertimezone
										.format(proband.getDateOfBirth()) : "",
								proband.getYearOfBirth() != null ? Integer.toString(proband.getYearOfBirth())
										: "",
								proband.getAge() != null ? Integer.toString(proband.getAge()) : ""),
						cursor.getBlockX(),
						Settings.getFloat(InquiriesPDFSettingCodes.PAGE_TITLE_Y, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.PAGE_TITLE_Y),
						Alignment.TOP_LEFT,
						cursor.getBlockWidth());
				break;
			case NEW_PROBAND_TRIAL:
				width = (cursor.getBlockWidth() - 2.0f * Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(),
						InquiriesPDFDefaultSettings.X_HEAD_COLUMN_INDENT)) / 2.0f;
				x = cursor.getBlockX();
				y = cursor.getBlockY();
				if (!inserted) {
					y -= Settings.getFloat(InquiriesPDFSettingCodes.Y_HEADLINE_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.Y_HEADLINE_INDENT);
					y -= PDFUtil.renderMultilineText(contentStream, cursor.getFontB(), FontSize.LARGE, getTextColor(cursor.getDepartmentId()),
							L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.HEADLINE, PDFUtil.DEFAULT_LABEL,
									getTrialVisitName(),
									Long.toString(proband.getId()), proband.getInitials(), proband.getName(),
									proband.getDateOfBirth() != null ? Settings.getSimpleDateFormat(
											InquiriesPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
											Bundle.INQUIRIES_PDF, cursor.getDepartmentId(),
											InquiriesPDFDefaultSettings.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
											Locales.INQUIRIES_PDF) //no usertimezone
											.format(proband.getDateOfBirth()) : "",
									proband.getYearOfBirth() != null ? Integer.toString(proband.getYearOfBirth()) : "",
									proband.getAge() != null ? Integer.toString(proband.getAge()) : ""),
							cursor.getBlockCenterX(),
							y,
							Alignment.TOP_CENTER,
							cursor.getBlockWidth());
					if (ximage != null) {
						y -= Settings.getFloat(InquiriesPDFSettingCodes.Y_HEADLINE_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.Y_HEADLINE_INDENT);
						PDFUtil.renderImage(contentStream, ximage, cursor.getBlockCenterX(), y, Alignment.TOP_CENTER);
						y -= ximage.getHeightPoints();
					}
					y -= Settings.getFloat(InquiriesPDFSettingCodes.Y_HEADLINE_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.Y_HEADLINE_INDENT);
				}
				y1 = y;
				y -= getYFrameIndent(cursor.getDepartmentId());
				height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.PROBAND_NAME_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN_INDENT)
								- getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height1 = Math.max(
						PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontB(),
								FontSize.MEDIUM,
								getTextColor(cursor.getDepartmentId()),
								L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.PROBAND_NAME, PDFUtil.DEFAULT_LABEL,
										Long.toString(proband.getId()),
										CommonUtil.getProbandAlias(proband,
												L10nUtil.getString(Locales.INQUIRIES_PDF, MessageCodes.NEW_BLINDED_PROBAND_NAME, DefaultMessages.NEW_BLINDED_PROBAND_NAME),
												L10nUtil.getString(Locales.INQUIRIES_PDF, MessageCodes.BLINDED_PROBAND_NAME, DefaultMessages.BLINDED_PROBAND_NAME)),
										proband.getInitials(), proband.getName()),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								width - getXFrameIndent(cursor.getDepartmentId())),
						height1);
				x += width;
				height2 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.PROBAND_DATE_OF_BIRTH_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN_INDENT)
								- getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height2 = Math.max(
						PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontA(),
								FontSize.MEDIUM,
								getTextColor(cursor.getDepartmentId()),
								L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.PROBAND_DATE_OF_BIRTH, PDFUtil.DEFAULT_LABEL,
										proband.getDateOfBirth() != null ? Settings.getSimpleDateFormat(
												InquiriesPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
												Bundle.INQUIRIES_PDF, cursor.getDepartmentId(),
												InquiriesPDFDefaultSettings.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
												Locales.INQUIRIES_PDF) //no usertimezone
												.format(proband.getDateOfBirth()) : "",
										proband.getYearOfBirth() != null ? Integer.toString(proband.getYearOfBirth()) : "",
										proband.getAge() != null ? Integer.toString(proband.getAge()) : ""),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								width - getXFrameIndent(cursor.getDepartmentId())),
						height2);
				x = cursor.getBlockX();
				y -= Math.max(height1, height2) + getYFrameIndent(cursor.getDepartmentId());
				height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(),
								visit != null ? InquiriesPDFLabelCodes.VISIT_TITLE_LABEL : InquiriesPDFLabelCodes.TRIAL_STATUS_TYPE_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN_INDENT)
								- getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						// the inquiries of a visit show the visit in place of the trial status
						visit != null ? L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.VISIT_TITLE, PDFUtil.DEFAULT_LABEL,
								visit.getToken(), CommonUtil.isEmptyString(visit.getTitle()) ? visit.getToken() : visit.getTitle())
								: (blank ? L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.TRIAL_STATUS_TYPE_BLANK, PDFUtil.DEFAULT_LABEL, getStatusTypeName())
										: L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.TRIAL_STATUS_TYPE, PDFUtil.DEFAULT_LABEL, getStatusTypeName())),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height1);
				x += width;
				height2 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.CONTENT_TIMESTAMP_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN_INDENT)
								- getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height2 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.CONTENT_TIMESTAMP, PDFUtil.DEFAULT_LABEL, Settings.getSimpleDateFormat(
								InquiriesPDFSettingCodes.CONTENT_TIMESTAMP_DATETIME_PATTERN,
								Bundle.INQUIRIES_PDF, cursor.getDepartmentId(),
								InquiriesPDFDefaultSettings.CONTENT_TIMESTAMP_DATETIME_PATTERN,
								Locales.INQUIRIES_PDF,
								Settings.getBoolean(InquiriesPDFSettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.DATE_TIME_USER_TIME_ZONE))
								.format(now)),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height2);
				x = cursor.getBlockX();
				y -= Math.max(height1, height2) + getYFrameIndent(cursor.getDepartmentId());
				if (!inserted) {
					height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
							L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.TRIAL_TITLE_LABEL, PDFUtil.DEFAULT_LABEL),
							x + getXFrameIndent(cursor.getDepartmentId()),
							y,
							Alignment.TOP_LEFT,
							Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN1_INDENT)
									- getXFrameIndent(cursor.getDepartmentId()));
					x += Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN1_INDENT);
					height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontC(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
							trial.getTitle(),
							x + getXFrameIndent(cursor.getDepartmentId()),
							y,
							Alignment.TOP_LEFT,
							cursor.getBlockWidth() - x - 2.0f * getXFrameIndent(cursor.getDepartmentId())), height1);
					if (!CommonUtil.isEmptyString(trial.getDescription())) {
						x = cursor.getBlockX();
						y -= height1 + getYFrameIndent(cursor.getDepartmentId());
						height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
								L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFLabelCodes.TRIAL_DESCRIPTION_LABEL, PDFUtil.DEFAULT_LABEL),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN1_INDENT)
										- getXFrameIndent(cursor.getDepartmentId()));
						x += Settings.getFloat(InquiriesPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.X_HEAD_COLUMN1_INDENT);
						height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontC(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
								trial.getDescription(),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								cursor.getBlockWidth() - x - 2.0f * getXFrameIndent(cursor.getDepartmentId())), height1);
					}
					x = cursor.getBlockX();
					y -= height1 + getYFrameIndent(cursor.getDepartmentId());
				}
				PDFUtil.renderFrame(
						contentStream,
						getFrameColor(cursor.getDepartmentId()),
						cursor.getBlockX(),
						y1,
						cursor.getBlockWidth(), y1 - y,
						Alignment.TOP_LEFT,
						Settings.getFloat(InquiriesPDFSettingCodes.HEAD_FRAME_LINE_WIDTH, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.HEAD_FRAME_LINE_WIDTH));
				y -= Settings.getFloat(InquiriesPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				height = cursor.getBlockY() - y;
				break;
			case NEW_CATEGORY:
				height = 0.0f;
				if (cursor.hasCategory()) {
					if (!inserted) {
						height += Settings.getFloat(InquiriesPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.Y_BOX_FRAME_INDENT);
						height += PDFUtil.renderTextLine(
								contentStream,
								cursor.getFontB(),
								FontSize.BIG,
								getTextColor(cursor.getDepartmentId()),
								cursor.getCategoryLabel(),
								cursor.getBlockX(),
								cursor.getBlockY()
										- Settings.getFloat(InquiriesPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.Y_BOX_FRAME_INDENT),
								Alignment.TOP_LEFT);
					}
					height += Settings.getFloat(InquiriesPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				}
				break;
			case END_OF_CATEGORY:
				height = 0.0f;
				if (cursor.hasCategory()) {
					height += Settings.getFloat(InquiriesPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				}
				break;
			case INPUT_FIELD:
				height = renderInputFieldBlock(contentStream, cursor) +
						Settings.getFloat(InquiriesPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.INQUIRIES_PDF, cursor.getDepartmentId(), InquiriesPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				break;
			default:
				height = 0.0f;
				break;
		}
		return height;
	}
}
