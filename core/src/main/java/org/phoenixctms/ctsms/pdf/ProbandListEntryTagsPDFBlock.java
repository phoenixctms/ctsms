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
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;

public class ProbandListEntryTagsPDFBlock extends InputFieldPDFBlock {

	public enum BlockType {
		PAGE_TITLE, NEW_LIST_ENTRY, INPUT_FIELD,
	}

	protected ProbandListEntryTagValueOutVO value;
	protected ProbandListEntryOutVO listEntry;
	protected BlockType type;
	protected boolean inserted = false;
	protected Date now;

	public ProbandListEntryTagsPDFBlock(BlockType type, boolean inserted) {
		super();
		this.type = type;
		this.inserted = inserted;
	}

	@Override
	protected String getTitleL10nKey() {
		return value.getTag().getTitleL10nKey();
	}

	public ProbandListEntryTagsPDFBlock(ProbandListEntryOutVO listEntry, Date now, boolean blank) {
		super();
		this.listEntry = listEntry;
		this.now = now;
		this.blank = blank;
		this.type = BlockType.NEW_LIST_ENTRY;
	}

	public ProbandListEntryTagsPDFBlock(ProbandListEntryTagsPDFBlock block, BlockType type, boolean inserted) {
		super(block);
		value = block.value;
		listEntry = block.listEntry;
		this.type = type;
		now = block.now;
		this.inserted = inserted;
	}

	public ProbandListEntryTagsPDFBlock(ProbandListEntryTagsPDFBlock block, boolean inserted) {
		this(block, block.type, inserted);
	}

	public ProbandListEntryTagsPDFBlock(ProbandListEntryTagValueOutVO value, PDFJpeg ximage, PDFJpeg illustration, boolean blank) {
		super(value.getTag().getField(), ximage, illustration, blank);
		this.value = value;
		this.type = BlockType.INPUT_FIELD;
	}

	@Override
	protected boolean getBooleanValue() {
		return value.getBooleanValue();
	}

	@Override
	protected String getComment() {
		return value.getTag().getComment();
	}

	@Override
	protected Date getDateValue() {
		return value.getDateValue();
	}

	@Override
	protected SimpleDateFormat getDateValueFormat(Long departmentId, boolean isUserTimezone) {
		return Settings.getSimpleDateFormat(ProbandListEntryTagsPDFSettingCodes.DATE_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.DATE_VALUE_PATTERN, Locales.PROBAND_LIST_ENTRY_TAGS_PDF, isUserTimezone);
	}

	@Override
	protected String getDateValueFormatPattern(Long departmentId) {
		return Settings.getString(ProbandListEntryTagsPDFSettingCodes.DATE_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.DATE_VALUE_PATTERN);
	}

	@Override
	protected String getDecimalSeparator(Long departmentId) {
		return Settings.getString(ProbandListEntryTagsPDFSettingCodes.DECIMAL_SEPARATOR, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFDefaultSettings.DECIMAL_SEPARATOR);
	}

	@Override
	protected float getFieldFrameLineWidth(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.FIELD_FRAME_LINE_WIDTH, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.FIELD_FRAME_LINE_WIDTH);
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
		return Settings.getDecimalFormat(ProbandListEntryTagsPDFSettingCodes.FLOAT_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.FLOAT_VALUE_PATTERN, Locales.PROBAND_LIST_ENTRY_TAGS_PDF);
	}

	@Override
	protected String getFloatValueFormatPattern(Long departmentId) {
		return Settings.getString(ProbandListEntryTagsPDFSettingCodes.FLOAT_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.FLOAT_VALUE_PATTERN);
	}

	@Override
	protected Color getFrameColor(Long departmentId) {
		return Settings.getColor(ProbandListEntryTagsPDFSettingCodes.FRAME_COLOR, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFDefaultSettings.FRAME_COLOR);
	}

	public float getHeight(ProbandListEntryTagsPDFBlockCursor cursor) throws Exception {
		return renderBlock(null, cursor);
	}

	/**
	 * A part of a field split across pages: the units [from, to) of it, to null for the last part.
	 */
	public ProbandListEntryTagsPDFBlock getPart(int from, Integer to) {
		ProbandListEntryTagsPDFBlock part = new ProbandListEntryTagsPDFBlock(this, false);
		part.setPart(from, to);
		return part;
	}

	@Override
	protected Float getHorizontalSelectionItemWidth(Long departmentId) {
		return Settings.getFloatNullable(ProbandListEntryTagsPDFSettingCodes.HORIZONTAL_SELECTION_ITEM_WIDTH, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.HORIZONTAL_SELECTION_ITEM_WIDTH);
	}

	@Override
	protected String getInputFieldTopCommentLabel(Long departmentId, String comment) {
		return L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFLabelCodes.INPUT_FIELD_TOP_COMMENT, PDFUtil.DEFAULT_LABEL,
				comment);
	}

	@Override
	protected String getInputFieldBottomCommentLabel(Long departmentId, String comment) {
		return L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFLabelCodes.INPUT_FIELD_BOTTOM_COMMENT, PDFUtil.DEFAULT_LABEL,
				comment);
	}

	@Override
	protected String getInputFieldNameLabel(Long departmentId, String name, String position) {
		return L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFLabelCodes.INPUT_FIELD_NAME, PDFUtil.DEFAULT_LABEL, name,
				position);
	}

	@Override
	protected String getInputFieldTitleLabel(Long departmentId, String position, String title) {
		return L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFLabelCodes.INPUT_FIELD_TITLE, PDFUtil.DEFAULT_LABEL, position,
				title);
	}

	@Override
	protected String getInputFieldTitleOptionalLabel(Long departmentId, String position, String title) {
		return L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFLabelCodes.INPUT_FIELD_TITLE_OPTIONAL, PDFUtil.DEFAULT_LABEL,
				position, title);
	}

	@Override
	protected String getInputFieldValidationErrorMessageLabel(Long departmentId, String validationErrorMessage) {
		return L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFLabelCodes.INPUT_FIELD_VALIDATION_ERROR_MESSAGE,
				PDFUtil.DEFAULT_LABEL, validationErrorMessage);
	}

	@Override
	protected DecimalFormat getIntegerValueFormat(Long departmentId) {
		return Settings.getDecimalFormat(ProbandListEntryTagsPDFSettingCodes.INTEGER_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.INTEGER_VALUE_PATTERN, Locales.PROBAND_LIST_ENTRY_TAGS_PDF);
	}

	@Override
	protected String getIntegerValueFormatPattern(Long departmentId) {
		return Settings.getString(ProbandListEntryTagsPDFSettingCodes.INTEGER_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.INTEGER_VALUE_PATTERN);
	}

	@Override
	protected Locales getLabelLocale() {
		return Locales.PROBAND_LIST_ENTRY_TAGS_PDF;
	}

	public ProbandListEntryOutVO getListEntry() {
		return listEntry;
	}

	@Override
	protected Long getLongValue() {
		return value.getLongValue();
	}

	@Override
	protected String getModifiedLabel(Long departmentId, String modifiedUser, String modifiedTimestamp) {
		return L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFLabelCodes.MODIFIED_LABEL, PDFUtil.DEFAULT_LABEL, modifiedUser,
				modifiedTimestamp);
	}

	@Override
	protected Date getModifiedTimestamp() {
		return value.getModifiedTimestamp();
	}

	@Override
	protected SimpleDateFormat getModifiedTimestampFormat(Long departmentId) {
		return Settings.getSimpleDateFormat(ProbandListEntryTagsPDFSettingCodes.MODIFIED_TIMESTAMP_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.MODIFIED_TIMESTAMP_PATTERN, Locales.PROBAND_LIST_ENTRY_TAGS_PDF,
				Settings.getBoolean(ProbandListEntryTagsPDFSettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
						ProbandListEntryTagsPDFDefaultSettings.DATE_TIME_USER_TIME_ZONE));
	}

	@Override
	protected UserOutVO getModifiedUser() {
		return value.getModifiedUser();
	}

	@Override
	protected float getMultiLineTextMinHeight(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.MULTI_LINE_TEXT_MIN_HEIGHT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.MULTI_LINE_TEXT_MIN_HEIGHT);
	}

	@Override
	protected long getPosition() {
		return value.getTag().getPosition();
	}

	@Override
	protected Color getPresetTextColor(Long departmentId) {
		return Settings.getColor(ProbandListEntryTagsPDFSettingCodes.PRESET_TEXT_COLOR, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.PRESET_TEXT_COLOR);
	}

	@Override
	protected boolean getRenderSketchImages(Long departmentId) {
		return Settings.getBoolean(ProbandListEntryTagsPDFSettingCodes.RENDER_SKETCH_IMAGES, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.RENDER_SKETCH_IMAGES);
	}

	@Override
	protected String getSelectionSetValueLabel(Long departmentId, String name, String value) {
		return L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFLabelCodes.SELECTION_SET_VALUE_NAME, PDFUtil.DEFAULT_LABEL,
				name, value);
	}

	@Override
	protected Collection<InputFieldSelectionSetValueOutVO> getSelectionValues() {
		return value.getSelectionValues();
	}

	protected String getStatusTypeName() {
		if (listEntry != null && listEntry.getLastStatus() != null) {
			return L10nUtil.getProbandListStatusTypeName(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, listEntry.getLastStatus().getStatus().getNameL10nKey());
		}
		return "";
	}

	@Override
	protected Color getTextColor(Long departmentId) {
		return Settings.getColor(ProbandListEntryTagsPDFSettingCodes.TEXT_COLOR, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFDefaultSettings.TEXT_COLOR);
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
		return Settings.getSimpleDateFormat(ProbandListEntryTagsPDFSettingCodes.TIMESTAMP_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.TIMESTAMP_VALUE_PATTERN, Locales.PROBAND_LIST_ENTRY_TAGS_PDF, isUserTimezone);
	}

	@Override
	protected String getTimestampValueFormatPattern(Long departmentId) {
		return Settings.getString(ProbandListEntryTagsPDFSettingCodes.TIMESTAMP_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.TIMESTAMP_VALUE_PATTERN);
	}

	@Override
	protected Date getTimeValue() {
		return value.getTimeValue();
	}

	@Override
	protected SimpleDateFormat getTimeValueFormat(Long departmentId, boolean isUserTimezone) {
		return Settings.getSimpleDateFormat(ProbandListEntryTagsPDFSettingCodes.TIME_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.TIME_VALUE_PATTERN, Locales.PROBAND_LIST_ENTRY_TAGS_PDF, isUserTimezone);
	}

	@Override
	protected String getTimeValueFormatPattern(Long departmentId) {
		return Settings.getString(ProbandListEntryTagsPDFSettingCodes.TIME_VALUE_PATTERN, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.TIME_VALUE_PATTERN);
	}

	public BlockType getType() {
		return type;
	}

	@Override
	protected Color getValidationErrorMessageTextColor(Long departmentId) {
		return Settings.getColor(ProbandListEntryTagsPDFSettingCodes.VALIDATION_ERROR_MESSAGE_TEXT_COLOR, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.VALIDATION_ERROR_MESSAGE_TEXT_COLOR);
	}

	@Override
	protected float getValueFrameLineWidth(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.VALUE_FRAME_LINE_WIDTH, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.VALUE_FRAME_LINE_WIDTH);
	}

	@Override
	protected float getXFieldColumnIndent(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_FIELD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.X_FIELD_COLUMN_INDENT);
	}

	@Override
	protected float getXFrameIndent(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_FRAME_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFDefaultSettings.X_FRAME_INDENT);
	}

	@Override
	protected float getXSelectionItemImageLabelOffset(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_SELECTION_ITEM_IMAGE_LABEL_OFFSET, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.X_SELECTION_ITEM_IMAGE_LABEL_OFFSET);
	}

	@Override
	protected float getXSelectionItemIndent(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_SELECTION_ITEM_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.X_SELECTION_ITEM_INDENT);
	}

	@Override
	protected float getXValueFrameIndent(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_VALUE_FRAME_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.X_VALUE_FRAME_INDENT);
	}

	@Override
	protected float getYFrameIndent(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.Y_FRAME_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId, ProbandListEntryTagsPDFDefaultSettings.Y_FRAME_INDENT);
	}

	@Override
	protected float getYSelectionItemImageLabelOffset(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.Y_SELECTION_ITEM_IMAGE_LABEL_OFFSET, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.Y_SELECTION_ITEM_IMAGE_LABEL_OFFSET);
	}

	@Override
	protected float getYSelectionItemIndent(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.Y_SELECTION_ITEM_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.Y_SELECTION_ITEM_INDENT);
	}

	@Override
	protected float getYValueFrameIndent(Long departmentId) {
		return Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.Y_VALUE_FRAME_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.Y_VALUE_FRAME_INDENT);
	}

	@Override
	protected boolean isDisabled() {
		return value.getTag().getDisabled();
	}

	@Override
	protected boolean isInputFieldLongTitle(Long departmentId) {
		String title = getInputFieldTitle(departmentId);
		if (title != null && title.length() > Settings.getInt(ProbandListEntryTagsPDFSettingCodes.LONG_TITLE_LENGTH, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.LONG_TITLE_LENGTH)) {
			return true;
		}
		return false;
	}

	@Override
	protected boolean isOptional() {
		return value.getTag().getOptional();
	}

	@Override
	protected boolean isPreset() {
		return value.getId() == null;
	}

	@Override
	protected boolean isShowModifiedLabel(Long departmentId) {
		return Settings.getBoolean(ProbandListEntryTagsPDFSettingCodes.SHOW_MODIFIED_LABEL, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.SHOW_MODIFIED_LABEL);
	}

	@Override
	protected boolean isShowPresetValues(Long departmentId) {
		return Settings.getBoolean(ProbandListEntryTagsPDFSettingCodes.SHOW_PRESET_VALUES, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, departmentId,
				ProbandListEntryTagsPDFDefaultSettings.SHOW_PRESET_VALUES);
	}

	public float renderBlock(PDPageContentStream contentStream, ProbandListEntryTagsPDFBlockCursor cursor) throws Exception {
		float x;
		float y;
		float y1;
		float height1;
		float height2;
		float height;
		float width;
		PDFJpeg ximage;
		switch (type) {
			case PAGE_TITLE:
				height = PDFUtil.renderMultilineText(contentStream, cursor.getFontB(), FontSize.BIG, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.PAGE_TITLE, PDFUtil.DEFAULT_LABEL,
								listEntry.getTrial().getName(),
								Long.toString(listEntry.getProband().getId()), listEntry
										.getProband()
										.getInitials(),
								listEntry.getProband().getName(),
								listEntry.getProband().getDateOfBirth() != null ? Settings.getSimpleDateFormat(
										ProbandListEntryTagsPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
										Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
										ProbandListEntryTagsPDFDefaultSettings.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
										Locales.PROBAND_LIST_ENTRY_TAGS_PDF) //no usertimezone
										.format(listEntry.getProband().getDateOfBirth()) : "",
								listEntry.getProband().getYearOfBirth() != null ? Integer.toString(listEntry.getProband().getYearOfBirth()) : "",
								listEntry.getProband().getAge() != null ? Integer.toString(listEntry.getProband().getAge()) : ""),
						cursor.getBlockX(),
						Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.PAGE_TITLE_Y, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
								ProbandListEntryTagsPDFDefaultSettings.PAGE_TITLE_Y),
						Alignment.TOP_LEFT,
						cursor.getBlockWidth());
				break;
			case NEW_LIST_ENTRY:
				width = (cursor.getBlockWidth() - 2.0f * Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
						ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN_INDENT)) / 2.0f;
				x = cursor.getBlockX();
				y = cursor.getBlockY();
				if (!inserted) {
					y -= Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.Y_HEADLINE_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
							ProbandListEntryTagsPDFDefaultSettings.Y_HEADLINE_INDENT);
					y -= PDFUtil.renderMultilineText(contentStream, cursor.getFontB(), FontSize.LARGE, getTextColor(cursor.getDepartmentId()),
							L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.HEADLINE, PDFUtil.DEFAULT_LABEL,
									listEntry.getTrial().getName(),
									Long.toString(listEntry.getProband().getId()), listEntry.getProband().getInitials(), listEntry.getProband().getName(),
									listEntry.getProband().getDateOfBirth() != null ? Settings.getSimpleDateFormat(
											ProbandListEntryTagsPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
											Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
											ProbandListEntryTagsPDFDefaultSettings.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
											Locales.PROBAND_LIST_ENTRY_TAGS_PDF) //no usertimezone
											.format(listEntry.getProband().getDateOfBirth()) : "",
									listEntry.getProband().getYearOfBirth() != null ? Integer.toString(listEntry.getProband().getYearOfBirth()) : "",
									listEntry.getProband().getAge() != null ? Integer.toString(listEntry.getProband().getAge()) : ""),
							cursor.getBlockCenterX(),
							y,
							Alignment.TOP_CENTER,
							cursor.getBlockWidth());
					y -= Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.Y_HEADLINE_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
							ProbandListEntryTagsPDFDefaultSettings.Y_HEADLINE_INDENT);
				}
				y1 = y;
				y -= getYFrameIndent(cursor.getDepartmentId());
				height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.PROBAND_NAME_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
								ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN_INDENT)
								- getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
						ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height1 = Math.max(
						PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontB(),
								FontSize.MEDIUM,
								getTextColor(cursor.getDepartmentId()),
								L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.PROBAND_NAME,
										PDFUtil.DEFAULT_LABEL,
										Long.toString(listEntry.getProband().getId()),
										CommonUtil.getProbandAlias(listEntry.getProband(),
												L10nUtil.getString(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, MessageCodes.NEW_BLINDED_PROBAND_NAME,
														DefaultMessages.NEW_BLINDED_PROBAND_NAME),
												L10nUtil.getString(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, MessageCodes.BLINDED_PROBAND_NAME, DefaultMessages.BLINDED_PROBAND_NAME)),
										listEntry.getProband().getInitials(), listEntry.getProband().getName()),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								width - getXFrameIndent(cursor.getDepartmentId())),
						height1);
				x += width;
				height2 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.PROBAND_DATE_OF_BIRTH_LABEL,
								PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
								ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN_INDENT)
								- getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
						ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height2 = Math.max(
						PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontA(),
								FontSize.MEDIUM,
								getTextColor(cursor.getDepartmentId()),
								L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.PROBAND_DATE_OF_BIRTH,
										PDFUtil.DEFAULT_LABEL,
										listEntry.getProband().getDateOfBirth() != null ? Settings.getSimpleDateFormat(
												ProbandListEntryTagsPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
												Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
												ProbandListEntryTagsPDFDefaultSettings.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
												Locales.PROBAND_LIST_ENTRY_TAGS_PDF) //no usertimezone
												.format(listEntry.getProband().getDateOfBirth()) : "",
										listEntry.getProband().getYearOfBirth() != null ? Integer.toString(listEntry.getProband().getYearOfBirth()) : "",
										listEntry.getProband().getAge() != null ? Integer.toString(listEntry.getProband().getAge()) : ""),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								width - getXFrameIndent(cursor.getDepartmentId())),
						height2);
				x = cursor.getBlockX();
				y -= Math.max(height1, height2) + getYFrameIndent(cursor.getDepartmentId());
				height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.PROBAND_LIST_ENTRY_LAST_STATUS_TYPE_LABEL,
								PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
								ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN_INDENT)
								- getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
						ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						blank ? L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
								ProbandListEntryTagsPDFLabelCodes.PROBAND_LIST_ENTRY_LAST_STATUS_TYPE_BLANK,
								PDFUtil.DEFAULT_LABEL, getStatusTypeName())
								: L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
										ProbandListEntryTagsPDFLabelCodes.PROBAND_LIST_ENTRY_LAST_STATUS_TYPE,
										PDFUtil.DEFAULT_LABEL,
										getStatusTypeName()),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height1);
				x += width;
				height2 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.CONTENT_TIMESTAMP_LABEL,
								PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
								ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN_INDENT)
								- getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
						ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height2 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.CONTENT_TIMESTAMP, PDFUtil.DEFAULT_LABEL,
								Settings
										.getSimpleDateFormat(
												ProbandListEntryTagsPDFSettingCodes.CONTENT_TIMESTAMP_DATETIME_PATTERN,
												Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
												ProbandListEntryTagsPDFDefaultSettings.CONTENT_TIMESTAMP_DATETIME_PATTERN,
												Locales.PROBAND_LIST_ENTRY_TAGS_PDF,
												Settings.getBoolean(ProbandListEntryTagsPDFSettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
														ProbandListEntryTagsPDFDefaultSettings.DATE_TIME_USER_TIME_ZONE))
										.format(now)),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height2);
				x = cursor.getBlockX();
				y -= Math.max(height1, height2) + getYFrameIndent(cursor.getDepartmentId());
				if (!inserted) {
					height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
							L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.TRIAL_TITLE_LABEL,
									PDFUtil.DEFAULT_LABEL),
							x + getXFrameIndent(cursor.getDepartmentId()),
							y,
							Alignment.TOP_LEFT,
							Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
									ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN1_INDENT)
									- getXFrameIndent(cursor.getDepartmentId()));
					x += Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
							ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN1_INDENT);
					height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontC(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
							listEntry.getTrial().getTitle(),
							x + getXFrameIndent(cursor.getDepartmentId()),
							y,
							Alignment.TOP_LEFT,
							cursor.getBlockWidth() - x - 2.0f * getXFrameIndent(cursor.getDepartmentId())), height1);
					if (!CommonUtil.isEmptyString(listEntry.getTrial().getDescription())) {
						x = cursor.getBlockX();
						y -= height1 + getYFrameIndent(cursor.getDepartmentId());
						height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
								L10nUtil.getProbandListEntryTagsPDFLabel(Locales.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(), ProbandListEntryTagsPDFLabelCodes.TRIAL_DESCRIPTION_LABEL,
										PDFUtil.DEFAULT_LABEL),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
										ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN1_INDENT)
										- getXFrameIndent(cursor.getDepartmentId()));
						x += Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
								ProbandListEntryTagsPDFDefaultSettings.X_HEAD_COLUMN1_INDENT);
						height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontC(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
								listEntry.getTrial().getDescription(),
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
						Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.HEAD_FRAME_LINE_WIDTH, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
								ProbandListEntryTagsPDFDefaultSettings.HEAD_FRAME_LINE_WIDTH));
				y -= Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
						ProbandListEntryTagsPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				height = cursor.getBlockY() - y;
				break;
			case INPUT_FIELD:
				height = renderInputFieldBlock(contentStream, cursor) +
						Settings.getFloat(ProbandListEntryTagsPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF, cursor.getDepartmentId(),
								ProbandListEntryTagsPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				break;
			default:
				height = 0.0f;
				break;
		}
		return height;
	}
}
