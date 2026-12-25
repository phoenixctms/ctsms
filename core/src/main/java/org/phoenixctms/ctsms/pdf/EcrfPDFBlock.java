package org.phoenixctms.ctsms.pdf;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.phoenixctms.ctsms.adapt.InputFieldValueStringAdapterBase;
import org.phoenixctms.ctsms.domain.ECRFDaoImpl;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.pdf.PDFUtil.Alignment;
import org.phoenixctms.ctsms.pdf.PDFUtil.FontSize;
import org.phoenixctms.ctsms.pdf.PDFUtil.LineStyle;
import org.phoenixctms.ctsms.pdf.PDFUtil.TextDecoration;
import org.phoenixctms.ctsms.security.EntitySignature;
import org.phoenixctms.ctsms.security.SignatureVerification;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusEntryOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.ECRFOutVO;
import org.phoenixctms.ctsms.vo.ECRFStatusEntryVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueOutVO;
import org.phoenixctms.ctsms.vo.SignatureVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;

public class EcrfPDFBlock extends InputFieldPDFBlock {

	public enum BlockType {
		PAGE_TITLE, NEW_ECRF, LIST_ENTRY_TAG_VALUE, NEW_SECTION, NEW_INDEX, INPUT_FIELD, AUDIT_TRAIL_VALUE, FIELD_STATUS_ENTRY, END_OF_INDEX, END_OF_SECTION,
	}

	/**
	 * Formats the old values of audit trail entries, with the settings and labels a department sees.
	 */
	private static InputFieldValueStringAdapterBase<ECRFFieldValueOutVO> createInputFieldValueAdapter(final Long departmentId) {
		return new InputFieldValueStringAdapterBase<ECRFFieldValueOutVO>() {

			@Override
			protected boolean getBooleanValue(ECRFFieldValueOutVO value) {
				return value.getBooleanValue();
			}

			@Override
			protected String getCheckboxString(boolean value) {
				return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId,
						value ? EcrfPDFLabelCodes.INPUT_FIELD_VALUE_CHECKBOX_CHECKED : EcrfPDFLabelCodes.INPUT_FIELD_VALUE_CHECKBOX_UNCHECKED, PDFUtil.DEFAULT_LABEL);
			}

			@Override
			protected DateFormat getDateFormat(boolean isUserTimeZone) {
				return Settings.getSimpleDateFormat(EcrfPDFSettingCodes.DATE_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.DATE_VALUE_PATTERN, Locales.ECRF_PDF,
						isUserTimeZone);
			}

			@Override
			protected DateFormat getDateTimeFormat(boolean isUserTimeZone) {
				return Settings.getSimpleDateFormat(EcrfPDFSettingCodes.TIMESTAMP_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.TIMESTAMP_VALUE_PATTERN, Locales.ECRF_PDF,
						isUserTimeZone);
			}

			@Override
			protected Date getDateValue(ECRFFieldValueOutVO value) {
				return value.getDateValue();
			}

			@Override
			protected String getDecimalSeparator() {
				return Settings.getString(EcrfPDFSettingCodes.DECIMAL_SEPARATOR, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.DECIMAL_SEPARATOR);
			}

			@Override
			protected String getFileName(ECRFFieldValueOutVO value) {
				return value.getFileValue() != null ? value.getFileValue().getFileName() : null;
			}

			@Override
			protected Long getFileSize(ECRFFieldValueOutVO value) {
				return value.getFileValue() != null ? value.getFileValue().getSize() : null;
			}

			@Override
			protected Double getFloatValue(ECRFFieldValueOutVO value) {
				return value.getFloatValue();
			}

			@Override
			protected InputFieldOutVO getInputField(ECRFFieldValueOutVO value) {
				return value != null ? value.getEcrfField().getField() : null;
			}

			@Override
			protected Long getLongValue(ECRFFieldValueOutVO value) {
				return value.getLongValue();
			}

			@Override
			protected Collection<InputFieldSelectionSetValueOutVO> getSelectionSetValues(ECRFFieldValueOutVO value) {
				return value.getSelectionValues();
			}

			@Override
			protected String getSelectionSetValuesSeparator() {
				return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId, EcrfPDFLabelCodes.INPUT_FIELD_VALUE_SELECTION_SET_VALUES_SEPARATOR, PDFUtil.DEFAULT_LABEL);
			}

			@Override
			protected Integer getTextClipMaxLength() {
				return null;
			}

			@Override
			protected String getTextValue(ECRFFieldValueOutVO value) {
				return value.getTextValue();
			}

			@Override
			protected LightInputFieldUnitOutVO getUnit(ECRFFieldValueOutVO value) {
				return value.getUnit();
			}

			@Override
			protected DateFormat getTimeFormat(boolean isUserTimeZone) {
				return Settings.getSimpleDateFormat(EcrfPDFSettingCodes.TIME_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.TIME_VALUE_PATTERN, Locales.ECRF_PDF,
						isUserTimeZone);
			}

			@Override
			protected Date getTimestampValue(ECRFFieldValueOutVO value) {
				return value.getTimestampValue();
			}

			@Override
			protected Date getTimeValue(ECRFFieldValueOutVO value) {
				return value.getTimeValue();
			}
		};
	}
	protected ECRFFieldValueOutVO auditTrailValue;
	protected ECRFFieldStatusEntryOutVO fieldStatusEntry;
	protected ProbandListEntryTagValueOutVO listEntryTagValuesVO;
	protected ECRFFieldValueOutVO value;
	protected ProbandListEntryOutVO listEntry;
	protected ECRFOutVO ecrf;
	protected VisitOutVO visit;
	protected Long repeatIndex;
	protected ECRFStatusEntryVO statusEntry;
	protected SignatureVO signature;
	protected String section;
	protected Long index;
	protected BlockType type;
	protected boolean inserted = false;
	protected Date now;
	protected boolean hasNext = false;

	public EcrfPDFBlock(BlockType type, boolean inserted) {
		super();
		this.type = type;
		this.inserted = inserted;
	}

	public EcrfPDFBlock(ECRFFieldValueOutVO value, PDFJpeg ximage, PDFJpeg illustration, boolean blank, boolean hasNext) {
		super(value.getEcrfField().getField(), ximage, illustration, blank);
		this.value = value;
		this.hasNext = hasNext;
		this.type = BlockType.INPUT_FIELD;
	}

	public EcrfPDFBlock(EcrfPDFBlock block, BlockType type, boolean inserted) {
		super(block);
		value = block.value;
		listEntry = block.listEntry;
		ecrf = block.ecrf;
		visit = block.visit;
		repeatIndex = block.repeatIndex;
		statusEntry = block.statusEntry;
		signature = block.signature;
		section = block.section;
		index = block.index;
		auditTrailValue = block.auditTrailValue;
		fieldStatusEntry = block.fieldStatusEntry;
		listEntryTagValuesVO = block.listEntryTagValuesVO;
		hasNext = block.hasNext;
		this.type = type;
		now = block.now;
		this.inserted = inserted;
	}

	public EcrfPDFBlock(EcrfPDFBlock block, boolean inserted) {
		this(block, block.type, inserted);
	}

	public EcrfPDFBlock(Object logItem, boolean hasNext) {
		super();
		this.hasNext = hasNext;
		if (logItem instanceof ECRFFieldValueOutVO) {
			this.auditTrailValue = (ECRFFieldValueOutVO) logItem;
			this.type = BlockType.AUDIT_TRAIL_VALUE;
		} else if (logItem instanceof ECRFFieldStatusEntryOutVO) {
			this.fieldStatusEntry = (ECRFFieldStatusEntryOutVO) logItem;
			this.type = BlockType.FIELD_STATUS_ENTRY;
		}
	}

	public EcrfPDFBlock(ProbandListEntryOutVO listEntry, ECRFOutVO ecrf, VisitOutVO visit, Long repeatIndex, ECRFStatusEntryVO statusEntry, SignatureVO signature, Date now,
			boolean blank) {
		super();
		this.listEntry = listEntry;
		this.ecrf = ecrf;
		this.visit = visit;
		this.repeatIndex = repeatIndex;
		this.statusEntry = statusEntry;
		this.signature = signature;
		this.now = now;
		this.blank = blank;
		this.type = BlockType.NEW_ECRF;
	}

	public EcrfPDFBlock(ProbandListEntryTagValueOutVO listEntryTagValuesVO, PDFJpeg ximage, PDFJpeg illustration, boolean blank, boolean hasNext) {
		super();
		this.ximage = ximage;
		this.illustration = illustration;
		this.blank = blank;
		this.hasNext = hasNext;
		this.listEntryTagValuesVO = listEntryTagValuesVO;
		this.type = BlockType.LIST_ENTRY_TAG_VALUE;
	}

	public EcrfPDFBlock(String section) {
		super();
		this.section = section;
		this.type = BlockType.NEW_SECTION;
	}

	public EcrfPDFBlock(String section, Long index) {
		super();
		this.section = section;
		this.index = index;
		this.type = BlockType.NEW_INDEX;
	}

	@Override
	protected boolean getBooleanValue() {
		return value.getBooleanValue();
	}

	@Override
	protected String getComment() {
		return value.getEcrfField().getComment();
	}

	@Override
	protected Date getDateValue() {
		return value.getDateValue();
	}

	@Override
	protected SimpleDateFormat getDateValueFormat(Long departmentId, boolean isUserTimeZone) {
		return Settings.getSimpleDateFormat(EcrfPDFSettingCodes.DATE_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.DATE_VALUE_PATTERN, Locales.ECRF_PDF, isUserTimeZone);
	}

	@Override
	protected String getDateValueFormatPattern(Long departmentId) {
		return Settings.getString(EcrfPDFSettingCodes.DATE_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.DATE_VALUE_PATTERN);
	}

	@Override
	protected String getDecimalSeparator(Long departmentId) {
		return Settings.getString(EcrfPDFSettingCodes.DECIMAL_SEPARATOR, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.DECIMAL_SEPARATOR);
	}

	@Override
	protected float getFieldFrameLineWidth(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.FIELD_FRAME_LINE_WIDTH, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.FIELD_FRAME_LINE_WIDTH);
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
		return Settings.getDecimalFormat(EcrfPDFSettingCodes.FLOAT_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.FLOAT_VALUE_PATTERN, Locales.ECRF_PDF);
	}

	@Override
	protected String getFloatValueFormatPattern(Long departmentId) {
		return Settings.getString(EcrfPDFSettingCodes.FLOAT_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.FLOAT_VALUE_PATTERN);
	}

	@Override
	protected Color getFrameColor(Long departmentId) {
		return Settings.getColor(EcrfPDFSettingCodes.FRAME_COLOR, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.FRAME_COLOR);
	}

	public float getHeight(EcrfPDFBlockCursor cursor) throws Exception {
		return renderBlock(null, cursor);
	}

	private ProbandListEntryTagsPDFBlock getListEntryTagValueBlock() {
		ProbandListEntryTagsPDFBlock block = new ProbandListEntryTagsPDFBlock(listEntryTagValuesVO, this.ximage, this.illustration, blank);
		block.setPart(partFrom, partTo);
		return block;
	}

	@Override
	public int getPartUnitCount(InputFieldPDFBlockCursor cursor) throws Exception {
		if (BlockType.LIST_ENTRY_TAG_VALUE.equals(type)) {
			return getListEntryTagValueBlock().getPartUnitCount(cursor);
		} else if (BlockType.INPUT_FIELD.equals(type)) {
			return super.getPartUnitCount(cursor);
		} else if (BlockType.AUDIT_TRAIL_VALUE.equals(type) || BlockType.FIELD_STATUS_ENTRY.equals(type)) {
			return PDFUtil.wrapText(getLogTextFont(cursor), PDFUtil.FontSize.SMALL, getLogText(cursor.getDepartmentId()), getLogTextWidth(cursor)).size();
		}
		return 0;
	}

	/**
	 * A part of a field split across pages: the units [from, to) of it, to null for the last part.
	 */
	public EcrfPDFBlock getPart(int from, Integer to) {
		EcrfPDFBlock part = new EcrfPDFBlock(this, false);
		part.setPart(from, to);
		if (to != null && BlockType.INPUT_FIELD.equals(type)) {
			// the audit trail follows the last part only
			part.hasNext = false;
		} else if (to != null && (BlockType.AUDIT_TRAIL_VALUE.equals(type) || BlockType.FIELD_STATUS_ENTRY.equals(type))) {
			// the entry goes on with its next part
			part.hasNext = true;
		}
		return part;
	}

	/**
	 * The old value of an audit trail entry, or the comment of a field status entry.
	 */
	private String getLogText(Long departmentId) {
		if (BlockType.AUDIT_TRAIL_VALUE.equals(type)) {
			return createInputFieldValueAdapter(departmentId).toString(auditTrailValue);
		} else if (BlockType.FIELD_STATUS_ENTRY.equals(type)) {
			return fieldStatusEntry.getComment();
		}
		return null;
	}

	private PDFont getLogTextFont(InputFieldPDFBlockCursor cursor) {
		return BlockType.FIELD_STATUS_ENTRY.equals(type) ? cursor.getFontC() : cursor.getFontA();
	}

	private float getLogTextWidth(InputFieldPDFBlockCursor cursor) throws Exception {
		float x = cursor.getBlockIndentedX() + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId());
		return cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - x - getXFrameIndent(cursor.getDepartmentId());
	}

	/**
	 * The lines of the old value or comment in this part of a log entry split across pages.
	 */
	private String getLogTextPart(String text, InputFieldPDFBlockCursor cursor) throws Exception {
		if (isFirstPart() && isLastPart()) {
			return text;
		}
		ArrayList<String> lines = PDFUtil.wrapText(getLogTextFont(cursor), PDFUtil.FontSize.SMALL, text, getLogTextWidth(cursor));
		return PDFUtil.getLinesText(lines.subList(Math.min(partFrom, lines.size()), partTo == null ? lines.size() : Math.min(partTo, lines.size())));
	}

	@Override
	protected Float getHorizontalSelectionItemWidth(Long departmentId) {
		return Settings.getFloatNullable(EcrfPDFSettingCodes.HORIZONTAL_SELECTION_ITEM_WIDTH, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.HORIZONTAL_SELECTION_ITEM_WIDTH);
	}

	public Long getIndex() {
		return index;
	}

	@Override
	protected String getInputFieldTopCommentLabel(Long departmentId, String comment) {
		return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId, EcrfPDFLabelCodes.INPUT_FIELD_TOP_COMMENT, PDFUtil.DEFAULT_LABEL, comment);
	}

	@Override
	protected String getInputFieldBottomCommentLabel(Long departmentId, String comment) {
		return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId, EcrfPDFLabelCodes.INPUT_FIELD_BOTTOM_COMMENT, PDFUtil.DEFAULT_LABEL, comment);
	}

	@Override
	protected String getInputFieldNameLabel(Long departmentId, String name, String position) {
		return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId, EcrfPDFLabelCodes.INPUT_FIELD_NAME, PDFUtil.DEFAULT_LABEL, name, position);
	}

	@Override
	protected String getInputFieldTitleLabel(Long departmentId, String position, String title) {
		return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId, EcrfPDFLabelCodes.INPUT_FIELD_TITLE, PDFUtil.DEFAULT_LABEL, position, title);
	}

	@Override
	protected String getInputFieldTitleOptionalLabel(Long departmentId, String position, String title) {
		return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId, EcrfPDFLabelCodes.INPUT_FIELD_TITLE_OPTIONAL, PDFUtil.DEFAULT_LABEL, position, title);
	}

	@Override
	protected String getInputFieldValidationErrorMessageLabel(Long departmentId, String validationErrorMessage) {
		return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId, EcrfPDFLabelCodes.INPUT_FIELD_VALIDATION_ERROR_MESSAGE, PDFUtil.DEFAULT_LABEL, validationErrorMessage);
	}

	@Override
	protected DecimalFormat getIntegerValueFormat(Long departmentId) {
		return Settings.getDecimalFormat(EcrfPDFSettingCodes.INTEGER_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.INTEGER_VALUE_PATTERN, Locales.ECRF_PDF);
	}

	@Override
	protected String getIntegerValueFormatPattern(Long departmentId) {
		return Settings.getString(EcrfPDFSettingCodes.INTEGER_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.INTEGER_VALUE_PATTERN);
	}

	@Override
	protected Locales getLabelLocale() {
		return Locales.ECRF_PDF;
	}

	public ProbandListEntryOutVO getListEntry() {
		return listEntry;
	}

	protected float getLogFrameLineWidth(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.LOG_FRAME_LINE_WIDTH, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.LOG_FRAME_LINE_WIDTH);
	}

	@Override
	protected Long getLongValue() {
		return value.getLongValue();
	}

	@Override
	protected String getModifiedLabel(Long departmentId, String modifiedUser, String modifiedTimestamp) {
		return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId, EcrfPDFLabelCodes.MODIFIED_LABEL, PDFUtil.DEFAULT_LABEL, modifiedUser, modifiedTimestamp);
	}

	@Override
	protected Date getModifiedTimestamp() {
		return value.getModifiedTimestamp();
	}

	@Override
	protected SimpleDateFormat getModifiedTimestampFormat(Long departmentId) {
		return Settings.getSimpleDateFormat(EcrfPDFSettingCodes.MODIFIED_TIMESTAMP_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.MODIFIED_TIMESTAMP_PATTERN, Locales.ECRF_PDF,
				Settings.getBoolean(EcrfPDFSettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.DATE_TIME_USER_TIME_ZONE));
	}

	@Override
	protected UserOutVO getModifiedUser() {
		return value.getModifiedUser();
	}

	@Override
	protected float getMultiLineTextMinHeight(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.MULTI_LINE_TEXT_MIN_HEIGHT, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.MULTI_LINE_TEXT_MIN_HEIGHT);
	}

	@Override
	protected long getPosition() {
		return value.getEcrfField().getPosition();
	}

	@Override
	protected Color getPresetTextColor(Long departmentId) {
		return Settings.getColor(EcrfPDFSettingCodes.PRESET_TEXT_COLOR, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.PRESET_TEXT_COLOR);
	}

	@Override
	protected boolean getRenderSketchImages(Long departmentId) {
		return Settings.getBoolean(EcrfPDFSettingCodes.RENDER_SKETCH_IMAGES, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.RENDER_SKETCH_IMAGES);
	}

	public String getSection() {
		return section;
	}

	@Override
	protected String getSelectionSetValueLabel(Long departmentId, String name, String value) {
		return L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, departmentId, EcrfPDFLabelCodes.SELECTION_SET_VALUE_NAME, PDFUtil.DEFAULT_LABEL, name, value);
	}

	@Override
	protected Collection<InputFieldSelectionSetValueOutVO> getSelectionValues() {
		return value.getSelectionValues();
	}

	protected String getStatusTypeName() {
		if (statusEntry != null && statusEntry.getStatus() != null) {
			return L10nUtil.getEcrfStatusTypeName(Locales.ECRF_PDF, statusEntry.getStatus().getNameL10nKey());
		}
		return "";
	}

	protected String getStatusUser() {
		if (statusEntry != null && statusEntry.getModifiedUser() != null) {
			if (statusEntry.getModifiedUser().getIdentity() != null) {
				return CommonUtil.staffOutVOToString(statusEntry.getModifiedUser().getIdentity());
			} else {
				return CommonUtil.userOutVOToString(statusEntry.getModifiedUser());
			}
		}
		return "";
	}

	@Override
	protected Color getTextColor(Long departmentId) {
		return Settings.getColor(EcrfPDFSettingCodes.TEXT_COLOR, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.TEXT_COLOR);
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
	protected SimpleDateFormat getTimestampValueFormat(Long departmentId, boolean isUserTimeZone) {
		return Settings.getSimpleDateFormat(EcrfPDFSettingCodes.TIMESTAMP_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.TIMESTAMP_VALUE_PATTERN, Locales.ECRF_PDF,
				isUserTimeZone);
	}

	@Override
	protected String getTimestampValueFormatPattern(Long departmentId) {
		return Settings.getString(EcrfPDFSettingCodes.TIMESTAMP_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.TIMESTAMP_VALUE_PATTERN);
	}

	@Override
	protected Date getTimeValue() {
		return value.getTimeValue();
	}

	@Override
	protected SimpleDateFormat getTimeValueFormat(Long departmentId, boolean isUserTimeZone) {
		return Settings.getSimpleDateFormat(EcrfPDFSettingCodes.TIME_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.TIME_VALUE_PATTERN, Locales.ECRF_PDF, isUserTimeZone);
	}

	@Override
	protected String getTimeValueFormatPattern(Long departmentId) {
		return Settings.getString(EcrfPDFSettingCodes.TIME_VALUE_PATTERN, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.TIME_VALUE_PATTERN);
	}

	public BlockType getType() {
		return type;
	}

	@Override
	protected Color getValidationErrorMessageTextColor(Long departmentId) {
		return Settings.getColor(EcrfPDFSettingCodes.VALIDATION_ERROR_MESSAGE_TEXT_COLOR, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.VALIDATION_ERROR_MESSAGE_TEXT_COLOR);
	}

	@Override
	protected float getValueFrameLineWidth(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.VALUE_FRAME_LINE_WIDTH, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.VALUE_FRAME_LINE_WIDTH);
	}

	@Override
	protected float getXFieldColumnIndent(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.X_FIELD_COLUMN_INDENT, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.X_FIELD_COLUMN_INDENT);
	}

	@Override
	protected float getXFrameIndent(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.X_FRAME_INDENT, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.X_FRAME_INDENT);
	}

	@Override
	protected float getXSelectionItemImageLabelOffset(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.X_SELECTION_ITEM_IMAGE_LABEL_OFFSET, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.X_SELECTION_ITEM_IMAGE_LABEL_OFFSET);
	}

	@Override
	protected float getXSelectionItemIndent(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.X_SELECTION_ITEM_INDENT, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.X_SELECTION_ITEM_INDENT);
	}

	@Override
	protected float getXValueFrameIndent(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.X_VALUE_FRAME_INDENT, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.X_VALUE_FRAME_INDENT);
	}

	@Override
	protected float getYFrameIndent(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.Y_FRAME_INDENT, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.Y_FRAME_INDENT);
	}

	@Override
	protected float getYSelectionItemImageLabelOffset(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.Y_SELECTION_ITEM_IMAGE_LABEL_OFFSET, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.Y_SELECTION_ITEM_IMAGE_LABEL_OFFSET);
	}

	@Override
	protected float getYSelectionItemIndent(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.Y_SELECTION_ITEM_INDENT, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.Y_SELECTION_ITEM_INDENT);
	}

	@Override
	protected float getYValueFrameIndent(Long departmentId) {
		return Settings.getFloat(EcrfPDFSettingCodes.Y_VALUE_FRAME_INDENT, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.Y_VALUE_FRAME_INDENT);
	}

	@Override
	protected boolean isDisabled() {
		return value.getEcrfField().getDisabled();
	}

	@Override
	protected boolean isInputFieldLongTitle(Long departmentId) {
		String title = getInputFieldTitle(departmentId);
		if (title != null && title.length() > Settings.getInt(EcrfPDFSettingCodes.LONG_TITLE_LENGTH, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.LONG_TITLE_LENGTH)) {
			return true;
		}
		return false;
	}

	@Override
	protected boolean isOptional() {
		return value.getEcrfField().getOptional();
	}

	@Override
	protected boolean isPreset() {
		return value.getId() == null;
	}

	@Override
	protected boolean isShowModifiedLabel(Long departmentId) {
		return Settings.getBoolean(EcrfPDFSettingCodes.SHOW_MODIFIED_LABEL, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.SHOW_MODIFIED_LABEL);
	}

	@Override
	protected boolean isShowPresetValues(Long departmentId) {
		return Settings.getBoolean(EcrfPDFSettingCodes.SHOW_PRESET_VALUES, Bundle.ECRF_PDF, departmentId, EcrfPDFDefaultSettings.SHOW_PRESET_VALUES);
	}

	public float renderBlock(PDPageContentStream contentStream, EcrfPDFBlockCursor cursor) throws Exception {
		float x;
		float y;
		float y1;
		float height1;
		float height2;
		float height3;
		float height;
		float width;
		PDFJpeg ximage;
		switch (type) {
			case PAGE_TITLE:
				height = PDFUtil.renderMultilineText(contentStream, cursor.getFontB(), FontSize.BIG, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.PAGE_TITLE, PDFUtil.DEFAULT_LABEL, listEntry.getTrial().getName(),
								CommonUtil.getEcrfVisitName(ecrf, visit, repeatIndex),
								Long.toString(listEntry.getProband().getId()), listEntry
										.getProband()
										.getInitials(),
								listEntry.getProband().getName(),
								listEntry.getProband().getDateOfBirth() != null ? Settings.getSimpleDateFormat(
										EcrfPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
										Bundle.ECRF_PDF, cursor.getDepartmentId(),
										EcrfPDFDefaultSettings.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
										Locales.ECRF_PDF) //no usertimezone
										.format(listEntry.getProband().getDateOfBirth()) : "",
								listEntry.getProband().getYearOfBirth() != null ? Integer.toString(listEntry.getProband().getYearOfBirth()) : "",
								listEntry.getProband().getAge() != null ? Integer.toString(listEntry.getProband().getAge()) : ""),
						cursor.getBlockX(),
						Settings.getFloat(EcrfPDFSettingCodes.PAGE_TITLE_Y, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.PAGE_TITLE_Y),
						Alignment.TOP_LEFT,
						cursor.getBlockWidth());
				break;
			case NEW_ECRF:
				width = (cursor.getBlockWidth() - 3.0f * Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(),
						EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT)) / 3.0f;
				x = cursor.getBlockX();
				y = cursor.getBlockY();
				if (!inserted) {
					y -= Settings.getFloat(EcrfPDFSettingCodes.Y_HEADLINE_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_HEADLINE_INDENT);
					y -= PDFUtil.renderMultilineText(contentStream, cursor.getFontB(), FontSize.LARGE, getTextColor(cursor.getDepartmentId()),
							ECRFDaoImpl.getUniqueEcrfName(ecrf, visit, repeatIndex),
							cursor.getBlockCenterX(),
							y,
							Alignment.TOP_CENTER,
							cursor.getBlockWidth());
					y -= Settings.getFloat(EcrfPDFSettingCodes.Y_HEADLINE_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_HEADLINE_INDENT);
				}
				y1 = y;
				y -= getYFrameIndent(cursor.getDepartmentId());
				height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.TRIAL_NAME_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontB(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.TRIAL_NAME, PDFUtil.DEFAULT_LABEL, listEntry.getTrial().getName(), listEntry.getTrial()
								.getTitle()),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height1);
				x += width;
				height2 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.PROBAND_NAME_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height2 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontB(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.PROBAND_NAME, PDFUtil.DEFAULT_LABEL, Long.toString(listEntry.getProband().getId()),
								CommonUtil.getProbandAlias(listEntry.getProband(),
										L10nUtil.getString(Locales.ECRF_PDF, MessageCodes.NEW_BLINDED_PROBAND_NAME, DefaultMessages.NEW_BLINDED_PROBAND_NAME),
										L10nUtil.getString(Locales.ECRF_PDF, MessageCodes.BLINDED_PROBAND_NAME, DefaultMessages.BLINDED_PROBAND_NAME)),
								listEntry.getProband().getInitials(), listEntry.getProband().getName()),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height2);
				x += width;
				height3 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.PROBAND_DATE_OF_BIRTH_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height3 = Math.max(
						PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontA(),
								FontSize.MEDIUM,
								getTextColor(cursor.getDepartmentId()),
								L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.PROBAND_DATE_OF_BIRTH, PDFUtil.DEFAULT_LABEL,
										listEntry.getProband().getDateOfBirth() != null ? Settings.getSimpleDateFormat(
												EcrfPDFSettingCodes.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
												Bundle.ECRF_PDF, cursor.getDepartmentId(),
												EcrfPDFDefaultSettings.PROBAND_DATE_OF_BIRTH_DATE_PATTERN,
												Locales.ECRF_PDF) //no usertimezone
												.format(listEntry.getProband().getDateOfBirth()) : "",
										listEntry.getProband().getYearOfBirth() != null ? Integer.toString(listEntry.getProband().getYearOfBirth()) : "",
										listEntry.getProband().getAge() != null ? Integer.toString(listEntry.getProband().getAge()) : ""),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								width - getXFrameIndent(cursor.getDepartmentId())),
						height3);
				x = cursor.getBlockX();
				y -= Math.max(Math.max(height1, height2), height3) + getYFrameIndent(cursor.getDepartmentId());
				height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_NAME_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontB(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_NAME, PDFUtil.DEFAULT_LABEL, ecrf.getName()),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height1);
				x += width;
				height2 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.GROUP_TITLE_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height2 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.GROUP_TITLE, PDFUtil.DEFAULT_LABEL,
								listEntry.getGroup() != null ? listEntry.getGroup().getTitle() : ""),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height2);
				x += width;
				height3 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.VISIT_TITLE_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height3 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.VISIT_TITLE, PDFUtil.DEFAULT_LABEL, visit != null ? visit.getToken() : ""),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height3);
				x = cursor.getBlockX();
				y -= Math.max(Math.max(height1, height2), height3) + getYFrameIndent(cursor.getDepartmentId());
				height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_STATUS_TYPE_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						blank ? L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_STATUS_TYPE_BLANK, PDFUtil.DEFAULT_LABEL, getStatusTypeName())
								: L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_STATUS_TYPE, PDFUtil.DEFAULT_LABEL, getStatusTypeName()),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height1);
				x += width;
				height2 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_STATUS_USER_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height2 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_STATUS_USER, PDFUtil.DEFAULT_LABEL, getStatusUser()),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height2);
				x += width;
				height3 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.CONTENT_TIMESTAMP_LABEL, PDFUtil.DEFAULT_LABEL),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
				x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN_INDENT);
				height3 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.CONTENT_TIMESTAMP, PDFUtil.DEFAULT_LABEL, Settings.getSimpleDateFormat(
								EcrfPDFSettingCodes.CONTENT_TIMESTAMP_DATETIME_PATTERN,
								Bundle.ECRF_PDF, cursor.getDepartmentId(),
								EcrfPDFDefaultSettings.CONTENT_TIMESTAMP_DATETIME_PATTERN,
								Locales.ECRF_PDF,
								Settings.getBoolean(EcrfPDFSettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.DATE_TIME_USER_TIME_ZONE)).format(now)),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						Alignment.TOP_LEFT,
						width - getXFrameIndent(cursor.getDepartmentId())), height3);
				x = cursor.getBlockX();
				y -= Math.max(Math.max(height1, height2), height3) + getYFrameIndent(cursor.getDepartmentId());
				if (!inserted) {
					height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
							L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_TITLE_LABEL, PDFUtil.DEFAULT_LABEL),
							x + getXFrameIndent(cursor.getDepartmentId()),
							y,
							Alignment.TOP_LEFT,
							Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN1_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
					x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN1_INDENT);
					height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontC(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
							ecrf.getTitle(),
							x + getXFrameIndent(cursor.getDepartmentId()),
							y,
							Alignment.TOP_LEFT,
							cursor.getBlockWidth() - x - 2.0f * getXFrameIndent(cursor.getDepartmentId())), height1);
					if (!CommonUtil.isEmptyString(ecrf.getDescription())) {
						x = cursor.getBlockX();
						y -= height1 + getYFrameIndent(cursor.getDepartmentId());
						height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
								L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_DESCRIPTION_LABEL, PDFUtil.DEFAULT_LABEL),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN1_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
						x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN1_INDENT);
						height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontC(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
								ecrf.getDescription(),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								cursor.getBlockWidth() - x - 2.0f * getXFrameIndent(cursor.getDepartmentId())), height1);
					}
					if (!CommonUtil.isEmptyString(ecrf.getRevision())) {
						x = cursor.getBlockX();
						y -= height1 + getYFrameIndent(cursor.getDepartmentId());
						height1 = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
								L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.ECRF_REVISION_LABEL, PDFUtil.DEFAULT_LABEL),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN1_INDENT) - getXFrameIndent(cursor.getDepartmentId()));
						x += Settings.getFloat(EcrfPDFSettingCodes.X_HEAD_COLUMN1_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.X_HEAD_COLUMN1_INDENT);
						height1 = Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontC(), FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
								ecrf.getRevision(),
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
						cursor.getBlockWidth(),
						y1 - y,
						Alignment.TOP_LEFT,
						Settings.getFloat(EcrfPDFSettingCodes.HEAD_FRAME_LINE_WIDTH, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.HEAD_FRAME_LINE_WIDTH));
				y -= Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				height = cursor.getBlockY() - y;
				if (!inserted) {
					if (signature != null) {
						y1 = y;
						x = cursor.getBlockX() + getXFrameIndent(cursor.getDepartmentId());
						y -= getYFrameIndent(cursor.getDepartmentId());
						if (signature.getVerified()) {
							if (signature.getValid()) {
								ximage = cursor.getSignatureValidImage();
							} else if (SignatureVerification.isOnlySubjectNotCheckable(signature)) {
								ximage = cursor.getSignatureAvailableImage();
							} else {
								ximage = cursor.getSignatureInvalidImage();
							}
						} else {
							ximage = cursor.getSignatureAvailableImage();
						}
						PDFUtil.renderImage(contentStream, ximage, x, y, Alignment.TOP_LEFT);
						x += ximage.getWidthPoints();
						y -= Math.max(PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), FontSize.SMALL, getTextColor(cursor.getDepartmentId()),
								EntitySignature.getDescription(signature, Locales.ECRF_PDF,
										Settings.getIntNullable(EcrfPDFSettingCodes.SIGNATURE_VALUE_LENGTH, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.SIGNATURE_VALUE_LENGTH),
										false),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								Alignment.TOP_LEFT,
								cursor.getBlockWidth() - x - 2.0f * getXFrameIndent(cursor.getDepartmentId())), ximage.getHeightPoints());
						y -= getYFrameIndent(cursor.getDepartmentId());
						height += y1 - y;
						PDFUtil.renderFrame(contentStream,
								getFrameColor(cursor.getDepartmentId()),
								cursor.getBlockX(),
								y1,
								cursor.getBlockWidth(),
								y1 - y,
								Alignment.TOP_LEFT,
								Settings.getFloat(EcrfPDFSettingCodes.HEAD_FRAME_LINE_WIDTH, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.HEAD_FRAME_LINE_WIDTH));
					}
					height += Settings.getFloat(EcrfPDFSettingCodes.Y_HEADLINE_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_HEADLINE_INDENT);
				}
				break;
			case NEW_SECTION:
				height = 0.0f;
				if (cursor.hasSection() || contentStream == null) {
					if (!inserted) {
						height += Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT);
						height += PDFUtil.renderTextLine(contentStream, cursor.getFontB(), FontSize.BIG, getTextColor(cursor.getDepartmentId()), cursor.getSectionLabel(), cursor.getBlockX(),
								cursor.getBlockY() - Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT),
								Alignment.TOP_LEFT);
					}
					height += Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				}
				break;
			case NEW_INDEX:
				height = 0.0f;
				if (cursor.hasIndex() || contentStream == null) {
					if (!inserted) {
						height += Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT);
						height += PDFUtil.renderTextLine(contentStream, cursor.getFontA(), FontSize.BIG, getTextColor(cursor.getDepartmentId()), cursor.getIndexLabel(), cursor.getBlockIndentedX(),
								cursor.getBlockY() - Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT),
								Alignment.TOP_LEFT);
					}
					height += Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				}
				break;
			case END_OF_INDEX:
				height = 0.0f;
				if (cursor.hasIndex()) {
					PDFUtil.renderFrame(
							contentStream,
							getFrameColor(cursor.getDepartmentId()),
							cursor.getBlockX(),
							cursor.getIndexY(),
							cursor.getBlockWidth(),
							cursor.getIndexY() - cursor.getBlockY(),
							Alignment.TOP_LEFT,
							Settings.getFloat(EcrfPDFSettingCodes.INDEX_FRAME_LINE_WIDTH, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.INDEX_FRAME_LINE_WIDTH),
							LineStyle.DASHED);
					height += Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				}
				break;
			case END_OF_SECTION:
				height = 0.0f;
				if (cursor.hasSection()) {
					height += Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT);
				}
				break;
			case INPUT_FIELD:
				height = renderInputFieldBlock(contentStream, cursor) +
						(hasNext ? Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_LOG_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_LOG_FRAME_INDENT)
								: Settings
										.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT));
				break;
			case LIST_ENTRY_TAG_VALUE:
				height = getListEntryTagValueBlock().renderInputFieldBlock(contentStream, cursor) +
						(hasNext ? Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT)
								: Settings
										.getFloat(EcrfPDFSettingCodes.Y_HEADLINE_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_HEADLINE_INDENT));
				break;
			case AUDIT_TRAIL_VALUE:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent(cursor.getDepartmentId());
				y -= Math.max(PDFUtil.renderMultilineText(
						contentStream,
						cursor.getFontA(),
						PDFUtil.FontSize.SMALL,
						getTextColor(cursor.getDepartmentId()),
						L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.VALUE_SAVED_LABEL, PDFUtil.DEFAULT_LABEL, auditTrailValue.getVersion()),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						PDFUtil.Alignment.TOP_LEFT,
						getXFieldColumnIndent(cursor.getDepartmentId()) - getXFrameIndent(cursor.getDepartmentId())),
						PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontA(),
								PDFUtil.FontSize.SMALL,
								getTextColor(cursor.getDepartmentId()),
								getLogTextPart(getLogText(cursor.getDepartmentId()), cursor),
								x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()),
								y,
								PDFUtil.Alignment.TOP_LEFT,
								getLogTextWidth(cursor),
								TextDecoration.STRIKE_THROUGH))
						+ getYFrameIndent(cursor.getDepartmentId());
				// the user and the reason for change on the last part of an entry split across pages:
				y -= !isLastPart() ? 0.0f : Math.max(PDFUtil.renderMultilineText(
						contentStream,
						cursor.getFontA(),
						PDFUtil.FontSize.TINY,
						getTextColor(cursor.getDepartmentId()),
						getModifiedLabel(cursor.getDepartmentId(), auditTrailValue.getModifiedUser(), auditTrailValue.getModifiedTimestamp()),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						PDFUtil.Alignment.TOP_LEFT,
						getXFieldColumnIndent(cursor.getDepartmentId()) - getXFrameIndent(cursor.getDepartmentId())),
						PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontC(),
								PDFUtil.FontSize.SMALL,
								getTextColor(cursor.getDepartmentId()),
								auditTrailValue.getReasonForChange(),
								x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()),
								y,
								PDFUtil.Alignment.TOP_LEFT,
								cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - (x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId())) - getXFrameIndent(cursor.getDepartmentId())))
						+ getYFrameIndent(cursor.getDepartmentId());
				height = cursor.getBlockY() - y;
				PDFUtil.renderFrame(contentStream, getFrameColor(cursor.getDepartmentId()),
						cursor.getBlockIndentedX(), cursor.getBlockY(), cursor.getBlockIndentedWidth(), height,
						PDFUtil.Alignment.TOP_LEFT, getLogFrameLineWidth(cursor.getDepartmentId()));
				height += (hasNext ? Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_LOG_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_LOG_FRAME_INDENT)
						: Settings
								.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT));
				break;
			case FIELD_STATUS_ENTRY:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent(cursor.getDepartmentId());
				y -= Math.max(
						PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontA(),
								PDFUtil.FontSize.SMALL,
								fieldStatusEntry.getStatus().getColor(),
								L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFLabelCodes.FIELD_STATUS_LABEL, PDFUtil.DEFAULT_LABEL,
										L10nUtil.getEcrfFieldStatusTypeName(Locales.ECRF_PDF, fieldStatusEntry.getStatus().getNameL10nKey())),
								x + getXFrameIndent(cursor.getDepartmentId()),
								y,
								PDFUtil.Alignment.TOP_LEFT,
								getXFieldColumnIndent(cursor.getDepartmentId()) - getXFrameIndent(cursor.getDepartmentId())),
						PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontC(),
								PDFUtil.FontSize.SMALL,
								getTextColor(cursor.getDepartmentId()),
								getLogTextPart(getLogText(cursor.getDepartmentId()), cursor),
								x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()),
								y,
								PDFUtil.Alignment.TOP_LEFT,
								getLogTextWidth(cursor)))
						+ getYFrameIndent(cursor.getDepartmentId());
				y -= !isLastPart() ? 0.0f : PDFUtil.renderTextLine(
						contentStream,
						cursor.getFontA(),
						PDFUtil.FontSize.TINY,
						getTextColor(cursor.getDepartmentId()),
						getModifiedLabel(cursor.getDepartmentId(), fieldStatusEntry.getModifiedUser(), fieldStatusEntry.getModifiedTimestamp()),
						x + getXFrameIndent(cursor.getDepartmentId()),
						y,
						PDFUtil.Alignment.TOP_LEFT) + getYFrameIndent(cursor.getDepartmentId());
				height = cursor.getBlockY() - y;
				PDFUtil.renderFrame(contentStream, getFrameColor(cursor.getDepartmentId()),
						cursor.getBlockIndentedX(), cursor.getBlockY(), cursor.getBlockIndentedWidth(), height,
						PDFUtil.Alignment.TOP_LEFT, getLogFrameLineWidth(cursor.getDepartmentId()));
				height += (hasNext ? Settings.getFloat(EcrfPDFSettingCodes.Y_BOX_LOG_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_LOG_FRAME_INDENT)
						: Settings
								.getFloat(EcrfPDFSettingCodes.Y_BOX_FRAME_INDENT, Bundle.ECRF_PDF, cursor.getDepartmentId(), EcrfPDFDefaultSettings.Y_BOX_FRAME_INDENT));
				break;
			default:
				height = 0.0f;
				break;
		}
		return height;
	}

	@Override
	protected String getTitleL10nKey() {
		return value.getEcrfField().getTitleL10nKey();
	}
}
