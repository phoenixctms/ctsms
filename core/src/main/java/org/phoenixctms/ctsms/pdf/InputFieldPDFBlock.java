package org.phoenixctms.ctsms.pdf;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.pdf.PDFUtil.Alignment;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.SelectionMatrix;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;

public abstract class InputFieldPDFBlock {

	private final static String UNIT_OPTIONS_SEPARATOR = " / ";

	private final static float SELECTION_MATRIX_LABEL_WIDTH_RATIO = 0.35f;
	private final static float SELECTION_MATRIX_VERTICAL_HEAD_MAX_LENGTH = 120.0f; // pt
	private final static float SELECTION_MATRIX_VERTICAL_HEAD_BASELINE_RATIO = 0.75f;
	private final static float SELECTION_MATRIX_HEAD_MAX_HEIGHT = 200.0f; // pt, well below the printable height of a page
	private InputFieldOutVO inputField;
	protected boolean blank;
	protected PDFJpeg ximage;
	// the image of a field type other than sketch, rendered below the top comment:
	protected PDFJpeg illustration;
	// a field taller than a page is rendered in parts: the units (matrix lines, selection options or text lines)
	// [partFrom, partTo) of it, partTo null for the last part. the first part has the top comment, the last the comments.
	protected int partFrom;
	protected Integer partTo;

	/**
	 * Measures the height of a part of a field: the units [from, to) of it, to null for the last part.
	 */
	public interface PartHeight {

		public float getHeight(int from, Integer to) throws Exception;
	}

	protected InputFieldPDFBlock() {
		this.inputField = null;
		this.ximage = null;
		this.illustration = null;
		this.blank = false;
		this.partFrom = 0;
		this.partTo = null;
	}

	protected InputFieldPDFBlock(InputFieldOutVO inputField, PDFJpeg ximage, PDFJpeg illustration, boolean blank) {
		this.inputField = inputField;
		this.ximage = ximage;
		this.illustration = illustration;
		this.blank = blank;
		this.partFrom = 0;
		this.partTo = null;
	}

	protected InputFieldPDFBlock(InputFieldPDFBlock block) {
		this.inputField = block.inputField;
		this.ximage = block.ximage;
		this.illustration = block.illustration;
		this.blank = block.blank;
		this.partFrom = block.partFrom;
		this.partTo = block.partTo;
	}

	/**
	 * Where to cut a field that does not fit on an empty page: the end (exclusive) of the units of its next part, so
	 * that the part fills the space left on the page, or else an empty page. null if the field is not split.
	 *
	 * @param from
	 *            the first unit of the field left to render
	 * @param count
	 *            the number of units of the whole field
	 * @param available
	 *            the height left on the current page
	 * @param pageCapacity
	 *            the height available on an empty page
	 */
	public static Integer getSplitPartEnd(int from, int count, float available, float pageCapacity, PartHeight partHeight) throws Exception {
		if (count - from < 2 || partHeight.getHeight(from, null) < pageCapacity) {
			return null;
		}
		Integer end = getFittingPartEnd(from, count, available, partHeight);
		if (end == null) {
			end = getFittingPartEnd(from, count, pageCapacity, partHeight);
		}
		return end;
	}

	private static Integer getFittingPartEnd(int from, int count, float height, PartHeight partHeight) throws Exception {
		// the height of a part grows with its units: find the most units [from, end) that fit, at least one, never all.
		int low = from + 1;
		int high = count - 1;
		if (partHeight.getHeight(from, low) >= height) {
			return null;
		}
		while (low < high) {
			int mid = (low + high + 1) / 2;
			if (partHeight.getHeight(from, mid) < height) {
				low = mid;
			} else {
				high = mid - 1;
			}
		}
		return low;
	}

	public int getPartFrom() {
		return partFrom;
	}

	public Integer getPartTo() {
		return partTo;
	}

	public void setPart(int from, Integer to) {
		this.partFrom = from;
		this.partTo = to;
	}

	protected boolean isFirstPart() {
		return partFrom <= 0;
	}

	protected boolean isLastPart() {
		return partTo == null;
	}

	private int getPartEnd(int count) {
		return partTo == null ? count : Math.min(partTo, count);
	}

	/**
	 * The number of units a field can be split into across pages: matrix lines, selection options or text lines
	 * of the value. 0 if the field cannot be split.
	 */
	public int getPartUnitCount(InputFieldPDFBlockCursor cursor) throws Exception {
		if (inputField == null) {
			return 0;
		}
		switch (inputField.getFieldType().getType()) {
			case SELECT_MATRIX_ONE:
			case SELECT_MATRIX_MANY:
				return getSelectionMatrixLineLabels(createSelectionMatrix()).size();
			case SELECT_ONE_DROPDOWN:
			case SELECT_ONE_RADIO_H:
			case SELECT_ONE_RADIO_V:
			case SELECT_MANY_H:
			case SELECT_MANY_V:
				return inputField.getSelectionSetValues().size();
			case SKETCH:
				return getRenderSketchImages(cursor.getDepartmentId()) ? 0 : inputField.getSelectionSetValues().size();
			case AUTOCOMPLETE:
			case SINGLE_LINE_TEXT:
			case MULTI_LINE_TEXT:
				return PDFUtil.wrapText(cursor.getFontB(), PDFUtil.FontSize.MEDIUM, getTextValue(cursor.getDepartmentId(), blank),
						getTextValueWidth(cursor.getBlockIndentedX() + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), cursor)).size();
			default:
				return 0;
		}
	}

	protected abstract boolean getBooleanValue();

	private boolean getBooleanValue(Long departmentId, boolean preset) {
		if (preset) {
			if (isShowPresetValues(departmentId)) {
				return inputField.getBooleanPreset();
			} else {
				return false;
			}
		} else {
			return getBooleanValue();
		}
	}

	protected abstract String getComment();

	protected abstract Date getDateValue();

	private Date getDateValue(Long departmentId, boolean preset) {
		if (preset) {
			if (isShowPresetValues(departmentId)) {
				return inputField.getDatePreset();
			} else {
				return null;
			}
		} else {
			return getDateValue();
		}
	}

	protected abstract SimpleDateFormat getDateValueFormat(Long departmentId, boolean isUserTimeZone);

	protected abstract String getDateValueFormatPattern(Long departmentId);

	protected abstract String getDecimalSeparator(Long departmentId);

	protected abstract float getFieldFrameLineWidth(Long departmentId);

	protected String getFileName() {
		return null;
	}

	protected Long getFileSize() {
		return null;
	}

	private String getFileValueString(Long departmentId) {
		String fileName = getFileName();
		if (fileName != null) {
			Long fileSize = getFileSize();
			if (fileSize != null) {
				return fileName + " (" + CommonUtil.humanReadableByteCount(fileSize, getDecimalSeparator(departmentId)) + ")";
			}
			return fileName;
		}
		return null;
	}

	protected abstract Double getFloatValue();

	private Double getFloatValue(Long departmentId, boolean preset) {
		if (preset) {
			if (isShowPresetValues(departmentId)) {
				return inputField.getFloatPreset();
			} else {
				return null;
			}
		} else {
			return getFloatValue();
		}
	}

	protected abstract DecimalFormat getFloatValueFormat(Long departmentId);

	protected abstract String getFloatValueFormatPattern(Long departmentId);

	private String getFloatValuePattern(Long departmentId) {
		Integer precision = inputField.getFloatPrecision();
		if (precision == null) {
			return getFloatValueFormatPattern(departmentId);
		}
		StringBuilder sb = new StringBuilder("#");
		for (int i = 0; i < precision; i++) {
			sb.append(i == 0 ? ".#" : "#");
		}
		return sb.toString();
	}

	protected abstract Color getFrameColor(Long departmentId);

	protected abstract Float getHorizontalSelectionItemWidth(Long departmentId);

	private String getInputFieldTopComment(Long departmentId) {
		String comment;
		if (inputField.getLocalized()) {
			comment = CommonUtil.isEmptyString(inputField.getTopCommentL10nKey()) ? "" : L10nUtil.getInputFieldComment(getLabelLocale(), inputField.getTopCommentL10nKey());
		} else {
			comment = inputField.getTopCommentL10nKey();
		}
		if (comment == null) {
			comment = "";
		}
		return getInputFieldTopCommentLabel(departmentId, comment);
	}

	protected abstract String getInputFieldTopCommentLabel(Long departmentId, String comment);

	private String getInputFieldBottomComment(Long departmentId) {
		String comment;
		if (inputField.getLocalized()) {
			comment = CommonUtil.isEmptyString(inputField.getBottomCommentL10nKey()) ? ""
					: L10nUtil.getInputFieldComment(getLabelLocale(), inputField.getBottomCommentL10nKey());
		} else {
			comment = inputField.getBottomCommentL10nKey();
		}
		if (comment == null) {
			comment = "";
		}
		return getInputFieldBottomCommentLabel(departmentId, comment);
	}

	protected abstract String getInputFieldBottomCommentLabel(Long departmentId, String comment);

	private String getInputFieldName(Long departmentId) {
		String name;
		if (inputField.getLocalized()) {
			name = CommonUtil.isEmptyString(inputField.getNameL10nKey()) ? "" : L10nUtil.getInputFieldName(getLabelLocale(), inputField.getNameL10nKey());
		} else {
			name = inputField.getNameL10nKey();
		}
		return getInputFieldNameLabel(departmentId, name, Long.toString(getPosition()));
	}

	protected abstract String getInputFieldNameLabel(Long departmentId, String name, String position);

	protected abstract String getTitleL10nKey();

	protected String getInputFieldTitle(Long departmentId) {
		String title;
		if (inputField.getLocalized()) {
			// an empty key (e.g. no title of its own for the eCRF field) has no text, so the input field's title is used:
			title = CommonUtil.isEmptyString(getTitleL10nKey()) ? "" : L10nUtil.getInputFieldTitle(getLabelLocale(), getTitleL10nKey());
		} else {
			title = getTitleL10nKey();
		}
		if (CommonUtil.isEmptyString(title)) {
			if (inputField.getLocalized()) {
				title = CommonUtil.isEmptyString(inputField.getTitleL10nKey()) ? "" : L10nUtil.getInputFieldTitle(getLabelLocale(), inputField.getTitleL10nKey());
			} else {
				title = inputField.getTitleL10nKey();
			}
		}
		if (title == null) {
			title = "";
		}
		if (isOptional()) {
			return getInputFieldTitleOptionalLabel(departmentId, title, Long.toString(getPosition()));
		} else {
			return getInputFieldTitleLabel(departmentId, title, Long.toString(getPosition()));
		}
	}

	protected abstract String getInputFieldTitleLabel(Long departmentId, String position, String title);

	protected abstract String getInputFieldTitleOptionalLabel(Long departmentId, String position, String title);

	private String getInputFieldValidationErrorMessage(Long departmentId) {
		String validationErrorMessage;
		if (inputField.getLocalized()) {
			validationErrorMessage = CommonUtil.isEmptyString(inputField.getValidationErrorMsgL10nKey()) ? ""
					: L10nUtil.getInputFieldValidationErrorMsg(getLabelLocale(), inputField.getValidationErrorMsgL10nKey());
		} else {
			validationErrorMessage = inputField.getValidationErrorMsgL10nKey();
		}
		if (validationErrorMessage == null) {
			validationErrorMessage = "";
		}
		// the units with limits have a message of their own:
		StringBuilder messages = new StringBuilder(validationErrorMessage);
		if (inputField.getUnits() != null) {
			Iterator<LightInputFieldUnitOutVO> it = inputField.getUnits().iterator();
			while (it.hasNext()) {
				LightInputFieldUnitOutVO unit = it.next();
				if (!CommonUtil.isEmptyString(unit.getValidationErrorMsgL10nKey())) {
					if (messages.length() > 0) {
						messages.append(PDFUtil.PDF_LINE_BREAK);
					}
					messages.append(getUnitName(unit)).append(": ").append(unit.isLocalized()
							? L10nUtil.getInputFieldValidationErrorMsg(getLabelLocale(), unit.getValidationErrorMsgL10nKey())
							: unit.getValidationErrorMsgL10nKey());
				}
			}
		}
		return getInputFieldValidationErrorMessageLabel(departmentId, messages.toString());
	}

	protected abstract String getInputFieldValidationErrorMessageLabel(Long departmentId, String validationErrorMessage);

	protected abstract DecimalFormat getIntegerValueFormat(Long departmentId);

	protected abstract String getIntegerValueFormatPattern(Long departmentId);

	protected abstract Locales getLabelLocale();

	protected abstract Long getLongValue();

	private Long getLongValue(Long departmentId, boolean preset) {
		if (preset) {
			if (isShowPresetValues(departmentId)) {
				return inputField.getLongPreset();
			} else {
				return null;
			}
		} else {
			return getLongValue();
		}
	}

	protected abstract String getModifiedLabel(Long departmentId, String modifiedUser, String modifiedTimestamp);

	protected String getModifiedLabel(Long departmentId, UserOutVO modifiedUser, Date modifiedTimestamp) {
		if (modifiedUser != null && modifiedTimestamp != null) {
			StaffOutVO identity = modifiedUser.getIdentity();
			String user;
			if (identity != null) {
				user = identity.getName();
			} else {
				user = modifiedUser.getName();
			}
			return getModifiedLabel(departmentId, user, getModifiedTimestampFormat(departmentId).format(modifiedTimestamp));
		}
		return "";
	}

	protected abstract Date getModifiedTimestamp();

	protected abstract SimpleDateFormat getModifiedTimestampFormat(Long departmentId);

	protected abstract UserOutVO getModifiedUser();

	protected abstract float getMultiLineTextMinHeight(Long departmentId);

	protected abstract long getPosition();

	protected abstract Color getPresetTextColor(Long departmentId);

	protected abstract boolean getRenderSketchImages(Long departmentId);

	private final boolean getDateTimeUserTimeZone() {
		return inputField.getUserTimeZone();
	}

	private final boolean getDateUserTimeZone() {
		return false;
	}

	private final boolean getTimeUserTimeZone() {
		return false;
	}

	protected abstract String getSelectionSetValueLabel(Long departmentId, String name, String value);

	private Map<Long, String> getSelectionSetValueMap(Long departmentId) {
		Collection<InputFieldSelectionSetValueOutVO> selectionSetValues = inputField.getSelectionSetValues();
		LinkedHashMap<Long, String> result = new LinkedHashMap<Long, String>(selectionSetValues.size());
		Iterator<InputFieldSelectionSetValueOutVO> it = selectionSetValues.iterator();
		while (it.hasNext()) {
			InputFieldSelectionSetValueOutVO selectionValue = it.next();
			String name;
			if (selectionValue.getLocalized()) {
				name = L10nUtil.getInputFieldSelectionSetValueName(getLabelLocale(), selectionValue.getNameL10nKey());
			} else {
				name = selectionValue.getName();
			}
			result.put(selectionValue.getId(), getSelectionSetValueLabel(departmentId, name, selectionValue.getValue()));
		}
		return result;
	}

	private Set<Long> getSelectionValueIds(Long departmentId, boolean preset) {
		Collection<InputFieldSelectionSetValueOutVO> selectionValues = getSelectionValues(departmentId, preset);
		HashSet<Long> result = new HashSet<Long>(selectionValues.size());
		Iterator<InputFieldSelectionSetValueOutVO> it = selectionValues.iterator();
		while (it.hasNext()) {
			result.add(it.next().getId());
		}
		return result;
	}

	protected abstract Collection<InputFieldSelectionSetValueOutVO> getSelectionValues();

	private Collection<InputFieldSelectionSetValueOutVO> getSelectionValues(Long departmentId, boolean preset) {
		if (preset) {
			if (isShowPresetValues(departmentId)) {
				Collection<InputFieldSelectionSetValueOutVO> selectionSetValues = inputField.getSelectionSetValues();
				ArrayList<InputFieldSelectionSetValueOutVO> result = new ArrayList<InputFieldSelectionSetValueOutVO>(selectionSetValues.size());
				Iterator<InputFieldSelectionSetValueOutVO> it = selectionSetValues.iterator();
				while (it.hasNext()) {
					InputFieldSelectionSetValueOutVO selectionSetValue = it.next();
					if (selectionSetValue.getPreset()) {
						result.add(selectionSetValue);
					}
				}
				return result;
			} else {
				return new ArrayList<InputFieldSelectionSetValueOutVO>();
			}
		} else {
			return getSelectionValues();
		}
	}

	protected abstract Color getTextColor(Long departmentId);

	protected abstract String getTextValue();

	private String getTextValue(Long departmentId, boolean preset) {
		if (preset) {
			if (isShowPresetValues(departmentId)) {
				if (InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType().getType())) {
					return inputField.getTextPreset();
				} else {
					if (inputField.isLocalized()) {
						return CommonUtil.isEmptyString(inputField.getTextPresetL10nKey()) ? ""
								: L10nUtil.getInputFieldTextPreset(getLabelLocale(), inputField.getTextPresetL10nKey());
					} else {
						return inputField.getTextPresetL10nKey();
					}
				}
			} else {
				return null;
			}
		} else {
			return getTextValue();
		}
	}

	protected abstract LightInputFieldUnitOutVO getUnit();

	private String getUnitName(LightInputFieldUnitOutVO unit) {
		return unit.isLocalized() ? L10nUtil.getInputFieldUnitName(getLabelLocale(), unit.getNameL10nKey()) : unit.getNameL10nKey();
	}

	private boolean isNoValue() {
		if (blank) {
			return true;
		}
		switch (inputField.getFieldType().getType()) {
			case SINGLE_LINE_TEXT:
				return CommonUtil.isEmptyString(getTextValue());
			case INTEGER:
				return getLongValue() == null;
			case FLOAT:
				return getFloatValue() == null;
			default:
				return false;
		}
	}

	/**
	 * The unit saved with the value, or without a value all units to choose from.
	 */
	private String getUnitText() {
		Collection<LightInputFieldUnitOutVO> units = inputField.getUnits();
		if (units == null || units.size() == 0) {
			return "";
		}
		if (!isNoValue()) {
			LightInputFieldUnitOutVO unit = getUnit();
			return unit != null ? getUnitName(unit) : "";
		}
		StringBuilder sb = new StringBuilder();
		Iterator<LightInputFieldUnitOutVO> it = units.iterator();
		while (it.hasNext()) {
			if (sb.length() > 0) {
				sb.append(UNIT_OPTIONS_SEPARATOR);
			}
			sb.append(getUnitName(it.next()));
		}
		return sb.toString();
	}

	private float getUnitIndent(Long departmentId) {
		return 3.0f * getXValueFrameIndent(departmentId);
	}

	/**
	 * The width of the value column taken by the unit after a text value.
	 */
	private float getUnitWidth(float x, InputFieldPDFBlockCursor cursor) throws Exception {
		String unitText = getUnitText();
		if (CommonUtil.isEmptyString(unitText)) {
			return 0.0f;
		}
		float width = cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - x - getXFrameIndent(cursor.getDepartmentId());
		return Math.min(PDFUtil.getStringWidth(unitText, cursor.getFontA(), PDFUtil.FontSize.MEDIUM) + getUnitIndent(cursor.getDepartmentId()) + 1.0f, width / 2.0f);
	}

	/**
	 * The unit to the right of the value's frame.
	 */
	private float renderUnit(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		String unitText = getUnitText();
		if (!isFirstPart() || CommonUtil.isEmptyString(unitText)) {
			return 0.0f;
		}
		return PDFUtil.renderMultilineText(
				contentStream,
				cursor.getFontA(),
				PDFUtil.FontSize.MEDIUM,
				getTextColor(cursor.getDepartmentId()),
				unitText,
				x + getUnitIndent(cursor.getDepartmentId()),
				y,
				PDFUtil.Alignment.TOP_LEFT,
				cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - x - getUnitIndent(cursor.getDepartmentId()) - getXFrameIndent(cursor.getDepartmentId()));
	}

	protected abstract Date getTimestampValue();

	private Date getTimestampValue(Long departmentId, boolean preset) {
		if (preset) {
			if (isShowPresetValues(departmentId)) {
				return inputField.getTimestampPreset();
			} else {
				return null;
			}
		} else {
			return getTimestampValue();
		}
	}

	protected abstract SimpleDateFormat getTimestampValueFormat(Long departmentId, boolean isUserTimeZone);

	protected abstract String getTimestampValueFormatPattern(Long departmentId);

	protected abstract Date getTimeValue();

	private Date getTimeValue(Long departmentId, boolean preset) {
		if (preset) {
			if (isShowPresetValues(departmentId)) {
				return inputField.getTimePreset();
			} else {
				return null;
			}
		} else {
			return getTimeValue();
		}
	}

	protected abstract SimpleDateFormat getTimeValueFormat(Long departmentId, boolean isUserTimeZone);

	protected abstract String getTimeValueFormatPattern(Long departmentId);

	protected abstract Color getValidationErrorMessageTextColor(Long departmentId);

	protected abstract float getValueFrameLineWidth(Long departmentId);

	protected abstract float getXFieldColumnIndent(Long departmentId);

	protected abstract float getXFrameIndent(Long departmentId);

	protected abstract float getXSelectionItemImageLabelOffset(Long departmentId);

	protected abstract float getXSelectionItemIndent(Long departmentId);

	protected abstract float getXValueFrameIndent(Long departmentId);

	protected abstract float getYFrameIndent(Long departmentId);

	protected abstract float getYSelectionItemImageLabelOffset(Long departmentId);

	protected abstract float getYSelectionItemIndent(Long departmentId);

	protected abstract float getYValueFrameIndent(Long departmentId);

	protected abstract boolean isDisabled();

	protected abstract boolean isInputFieldLongTitle(Long departmentId);

	protected abstract boolean isOptional();

	protected abstract boolean isPreset();

	protected abstract boolean isShowModifiedLabel(Long departmentId);

	protected abstract boolean isShowPresetValues(Long departmentId);

	private float renderBooleanValue(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		boolean isPresetColor = isPreset() || blank;
		PDFJpeg ximage;
		if (getBooleanValue(cursor.getDepartmentId(), blank)) {
			ximage = isPresetColor ? cursor.getCheckboxCheckedPresetImage() : cursor.getCheckboxCheckedImage();
		} else {
			ximage = cursor.getCheckboxUncheckedImage();
		}
		PDFUtil.renderImage(contentStream, ximage, x, y, Alignment.TOP_LEFT);
		return ximage.getHeightPoints();
	}

	private float renderTopComment(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		if (!isFirstPart()) {
			return 0.0f;
		}
		float y1 = y;
		String inputFieldTopComment = getInputFieldTopComment(cursor.getDepartmentId());
		if (!CommonUtil.isEmptyString(inputFieldTopComment)) {
			y1 -= PDFUtil.renderMultilineText(
					contentStream,
					cursor.getFontC(),
					PDFUtil.FontSize.SMALL,
					getTextColor(cursor.getDepartmentId()),
					inputFieldTopComment,
					x + getXFrameIndent(cursor.getDepartmentId()),
					y1,
					PDFUtil.Alignment.TOP_LEFT,
					cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent(cursor.getDepartmentId()));
			y1 -= getYFrameIndent(cursor.getDepartmentId());
		}
		return y - y1;
	}

	private float renderComments(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		if (!isLastPart()) {
			return 0.0f;
		}
		float y1 = y;
		if (blank) {
			String validationErrorMessage = getInputFieldValidationErrorMessage(cursor.getDepartmentId());
			if (!CommonUtil.isEmptyString(validationErrorMessage)) {
				y1 -= PDFUtil.renderMultilineText(
						contentStream,
						cursor.getFontA(),
						PDFUtil.FontSize.SMALL,
						getValidationErrorMessageTextColor(cursor.getDepartmentId()),
						validationErrorMessage,
						x + cursor.getBlockIndentedWidth() - getXFrameIndent(cursor.getDepartmentId()),
						y1,
						PDFUtil.Alignment.TOP_RIGHT,
						cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent(cursor.getDepartmentId()));
				y1 -= getYFrameIndent(cursor.getDepartmentId());
			}
		}
		String inputFieldBottomComment = getInputFieldBottomComment(cursor.getDepartmentId());
		if (!CommonUtil.isEmptyString(inputFieldBottomComment)) {
			y1 -= PDFUtil.renderMultilineText(
					contentStream,
					cursor.getFontC(),
					PDFUtil.FontSize.SMALL,
					getTextColor(cursor.getDepartmentId()),
					inputFieldBottomComment,
					x + getXFrameIndent(cursor.getDepartmentId()),
					y1,
					PDFUtil.Alignment.TOP_LEFT,
					cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent(cursor.getDepartmentId()));
			y1 -= getYFrameIndent(cursor.getDepartmentId());
		}
		String comment = getComment();
		if (!CommonUtil.isEmptyString(comment)) {
			y1 -= PDFUtil.renderMultilineText(
					contentStream,
					cursor.getFontC(),
					PDFUtil.FontSize.SMALL,
					getTextColor(cursor.getDepartmentId()),
					comment,
					x + getXFrameIndent(cursor.getDepartmentId()),
					y1,
					PDFUtil.Alignment.TOP_LEFT,
					cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent(cursor.getDepartmentId()));
			y1 -= getYFrameIndent(cursor.getDepartmentId());
		}
		if (!blank && isShowModifiedLabel(cursor.getDepartmentId())) {
			String modifiedLabel = getModifiedLabel(cursor.getDepartmentId(), getModifiedUser(), getModifiedTimestamp());
			if (!CommonUtil.isEmptyString(modifiedLabel)) {
				y1 -= PDFUtil.renderTextLine(
						contentStream,
						cursor.getFontA(),
						PDFUtil.FontSize.TINY,
						getTextColor(cursor.getDepartmentId()),
						modifiedLabel,
						x + getXFrameIndent(cursor.getDepartmentId()),
						y1,
						PDFUtil.Alignment.TOP_LEFT);
				y1 -= getYFrameIndent(cursor.getDepartmentId());
			}
		}
		return y - y1;
	}

	private float renderFormattedValue(float x, float y, InputFieldType fieldType, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		Object value;
		String string;
		float width;
		boolean isPresetColor = isPreset() || blank;
		DecimalFormat numberFormat;
		SimpleDateFormat dateFormat;
		switch (fieldType) {
			case INTEGER:
				value = getLongValue(cursor.getDepartmentId(), blank);
				numberFormat = getIntegerValueFormat(cursor.getDepartmentId());
				if (value != null) {
					string = numberFormat.format(value);
				} else {
					string = (isShowPresetValues(cursor.getDepartmentId()) ? getIntegerValueFormatPattern(cursor.getDepartmentId()) : null);
					isPresetColor = true;
				}
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getIntegerValueFormatPattern(cursor.getDepartmentId()), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case FLOAT:
				value = getFloatValue(cursor.getDepartmentId(), blank);
				numberFormat = getFloatValueFormat(cursor.getDepartmentId());
				if (value != null) {
					string = inputField.getFloatPrecision() != null ? CommonUtil.formatDouble((Double) value, inputField.getFloatPrecision(), null)
							: numberFormat.format(new BigDecimal(value.toString()));
				} else {
					string = (isShowPresetValues(cursor.getDepartmentId()) ? getFloatValuePattern(cursor.getDepartmentId()) : null);
					isPresetColor = true;
				}
				string = CommonUtil.formatDecimal(string, getDecimalSeparator(cursor.getDepartmentId()));
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getFloatValuePattern(cursor.getDepartmentId()), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case DATE:
				value = getDateValue(cursor.getDepartmentId(), blank);
				dateFormat = getDateValueFormat(cursor.getDepartmentId(), getDateUserTimeZone());
				if (value != null) {
					string = dateFormat.format((Date) value);
				} else {
					string = (isShowPresetValues(cursor.getDepartmentId()) ? getDateValueFormatPattern(cursor.getDepartmentId()) : null);
					isPresetColor = true;
				}
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getDateValueFormatPattern(cursor.getDepartmentId()), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case TIMESTAMP:
				value = getTimestampValue(cursor.getDepartmentId(), blank);
				dateFormat = getTimestampValueFormat(cursor.getDepartmentId(), getDateTimeUserTimeZone());
				if (value != null) {
					string = dateFormat.format((Date) value);
				} else {
					string = (isShowPresetValues(cursor.getDepartmentId()) ? getTimestampValueFormatPattern(cursor.getDepartmentId()) : null);
					isPresetColor = true;
				}
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getTimestampValueFormatPattern(cursor.getDepartmentId()), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case TIME:
				value = getTimeValue(cursor.getDepartmentId(), blank);
				dateFormat = getTimeValueFormat(cursor.getDepartmentId(), getTimeUserTimeZone());
				if (value != null) {
					string = dateFormat.format((Date) value);
				} else {
					string = (isShowPresetValues(cursor.getDepartmentId()) ? getTimeValueFormatPattern(cursor.getDepartmentId()) : null);
					isPresetColor = true;
				}
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getTimeValueFormatPattern(cursor.getDepartmentId()), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case FILE:
				string = blank ? null : getFileValueString(cursor.getDepartmentId());
				isPresetColor = false;
				if (string != null) {
					width = PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM);
				} else {
					// no file: empty frame over the value column, like an empty text field
					width = cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - x - getXFrameIndent(cursor.getDepartmentId());
				}
				break;
			default:
				return 0.0f;
		}
		float height = PDFUtil.renderTextLine(
				contentStream,
				cursor.getFontD(),
				PDFUtil.FontSize.MEDIUM,
				isPresetColor ? getPresetTextColor(cursor.getDepartmentId()) : getTextColor(cursor.getDepartmentId()),
				string,
				x,
				y,
				PDFUtil.Alignment.TOP_LEFT);
		PDFUtil.renderFrame(contentStream, getFrameColor(cursor.getDepartmentId()),
				x - getXValueFrameIndent(cursor.getDepartmentId()),
				y + getYValueFrameIndent(cursor.getDepartmentId()),
				width + 2.0f * getXValueFrameIndent(cursor.getDepartmentId()),
				height + 2.0f * getYValueFrameIndent(cursor.getDepartmentId()),
				PDFUtil.Alignment.TOP_LEFT, getValueFrameLineWidth(cursor.getDepartmentId()));
		return Math.max(height, renderUnit(x + width, y, contentStream, cursor));
	}

	private void renderFrame(float height, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		PDFUtil.renderFrame(contentStream, getFrameColor(cursor.getDepartmentId()),
				cursor.getBlockIndentedX(), cursor.getBlockY(), cursor.getBlockIndentedWidth(), height,
				PDFUtil.Alignment.TOP_LEFT, getFieldFrameLineWidth(cursor.getDepartmentId()));
	}

	protected float renderInputFieldBlock(PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		float x;
		float y;
		float y1;
		float y2;
		float height;
		InputFieldType fieldType = inputField.getFieldType().getType();
		switch (fieldType) {
			case AUTOCOMPLETE:
			case SINGLE_LINE_TEXT:
			case MULTI_LINE_TEXT:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent(cursor.getDepartmentId());
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle(cursor.getDepartmentId())) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
					y -= renderTextValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y, fieldType, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderTextValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y2, fieldType, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent(cursor.getDepartmentId());
				}
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case INTEGER:
			case FLOAT:
			case DATE:
			case TIMESTAMP:
			case TIME:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent(cursor.getDepartmentId());
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle(cursor.getDepartmentId())) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
					y -= renderFormattedValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y, fieldType, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderFormattedValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y2, fieldType, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent(cursor.getDepartmentId());
				}
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case SELECT_ONE_DROPDOWN:
			case SELECT_ONE_RADIO_H:
			case SELECT_ONE_RADIO_V:
			case SELECT_MANY_H:
			case SELECT_MANY_V:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent(cursor.getDepartmentId());
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle(cursor.getDepartmentId())) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
					y -= renderSelectionValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y, fieldType, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderSelectionValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y2, fieldType, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent(cursor.getDepartmentId());
				}
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case SELECT_MATRIX_ONE:
			case SELECT_MATRIX_MANY:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent(cursor.getDepartmentId());
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
				y -= renderSelectionMatrix(x + getXFrameIndent(cursor.getDepartmentId()), y, fieldType, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case CHECKBOX:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent(cursor.getDepartmentId());
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle(cursor.getDepartmentId())) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
					y -= renderBooleanValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderBooleanValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y2, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent(cursor.getDepartmentId());
				}
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case SKETCH:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent(cursor.getDepartmentId());
				y -= renderTopComment(x, y, contentStream, cursor);
				if (isInputFieldLongTitle(cursor.getDepartmentId())) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
					y -= (getRenderSketchImages(cursor.getDepartmentId()) ? 0.0f : renderSelectionValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y, fieldType, contentStream, cursor))
							+ getYFrameIndent(cursor.getDepartmentId());
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= (getRenderSketchImages(cursor.getDepartmentId()) ? 0.0f : renderSelectionValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y2, fieldType, contentStream, cursor));
					y = Math.min(y1, y2) - getYFrameIndent(cursor.getDepartmentId());
				}
				if (getRenderSketchImages(cursor.getDepartmentId())) {
					y -= renderSketchImage(cursor.getBlockIndentedCenterX(), y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
				}
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case FILE:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent(cursor.getDepartmentId());
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle(cursor.getDepartmentId())) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
					y -= renderFormattedValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y, fieldType, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderFormattedValue(x + getXFieldColumnIndent(cursor.getDepartmentId()) + getXFrameIndent(cursor.getDepartmentId()), y2, fieldType, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent(cursor.getDepartmentId());
				}
				if (ximage != null && !blank) {
					y -= renderSketchImage(cursor.getBlockIndentedCenterX(), y, contentStream, cursor) + getYFrameIndent(cursor.getDepartmentId());
				}
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			default:
				height = 0.0f;
				break;
		}
		return height;
	}

	private float renderSelectionValue(float x, float y, InputFieldType fieldType, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		float y1 = y;
		float x1 = x;
		float height;
		float rowHeight = 0.0f;
		Float horizontalSelectionItemWidth = getHorizontalSelectionItemWidth(cursor.getDepartmentId());
		boolean isPresetColor = isPreset() || blank;
		Set<Long> selectionSetValueIds = getSelectionValueIds(cursor.getDepartmentId(), blank);
		Map<Long, String> selectionSetValueMap = getSelectionSetValueMap(cursor.getDepartmentId());
		int end = getPartEnd(selectionSetValueMap.size());
		int index = -1;
		Iterator<Entry<Long, String>> it = selectionSetValueMap.entrySet().iterator();
		while (it.hasNext()) {
			Entry<Long, String> selectionSetValue = it.next();
			index++;
			if (index < partFrom || index >= end) {
				// option of another part of a field split across pages
				continue;
			}
			Long id = selectionSetValue.getKey();
			String string = selectionSetValue.getValue();
			boolean horizontal = false;
			boolean last = (index == end - 1);
			PDFJpeg ximage;
			switch (fieldType) {
				case SELECT_ONE_RADIO_H:
					horizontal = true;
				case SELECT_ONE_DROPDOWN:
				case SELECT_ONE_RADIO_V:
					if (selectionSetValueIds.contains(id)) {
						ximage = isPresetColor ? cursor.getRadioOnPresetImage() : cursor.getRadioOnImage();
					} else {
						ximage = cursor.getRadioOffImage();
					}
					break;
				case SKETCH:
				case SELECT_MANY_H:
					horizontal = true;
				case SELECT_MANY_V:
					if (selectionSetValueIds.contains(id)) {
						ximage = isPresetColor ? cursor.getSelectboxCheckedPresetImage() : cursor.getSelectboxCheckedImage();
					} else {
						ximage = cursor.getSelectboxUncheckedImage();
					}
					break;
				default:
					return 0.0f;
			}
			if (horizontal) {
				float width;
				if (horizontalSelectionItemWidth != null) {
					width = horizontalSelectionItemWidth;
				} else {
					width = PDFUtil.getStringWidth(string, cursor.getFontA(), PDFUtil.FontSize.MEDIUM) + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset(cursor.getDepartmentId());
				}
				if ((x1 + width) > (cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - getXFrameIndent(cursor.getDepartmentId()))) { // new row
					y1 -= rowHeight + getYSelectionItemIndent(cursor.getDepartmentId());
					x1 = x;
					rowHeight = 0.0f;
				}
				PDFUtil.renderImage(contentStream, ximage, x1, y1, Alignment.TOP_LEFT);
				if (horizontalSelectionItemWidth != null) {
					height = PDFUtil.renderMultilineText(
							contentStream,
							cursor.getFontA(),
							PDFUtil.FontSize.MEDIUM,
							getTextColor(cursor.getDepartmentId()),
							string,
							x1 + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset(cursor.getDepartmentId()),
							y1 - getYSelectionItemImageLabelOffset(cursor.getDepartmentId()),
							PDFUtil.Alignment.TOP_LEFT,
							width - ximage.getWidthPoints() + getXSelectionItemImageLabelOffset(cursor.getDepartmentId()));
				} else {
					height = PDFUtil.renderTextLine(
							contentStream,
							cursor.getFontA(),
							PDFUtil.FontSize.MEDIUM,
							getTextColor(cursor.getDepartmentId()),
							string,
							x1 + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset(cursor.getDepartmentId()),
							y1 - getYSelectionItemImageLabelOffset(cursor.getDepartmentId()),
							PDFUtil.Alignment.TOP_LEFT);
				}
				height = Math.max(height + getYSelectionItemImageLabelOffset(cursor.getDepartmentId()), ximage.getHeightPoints());
				x1 += width + getXSelectionItemIndent(cursor.getDepartmentId());
				rowHeight = Math.max(rowHeight, height);
				if (last) {
					y1 -= rowHeight;
				}
			} else {
				PDFUtil.renderImage(contentStream, ximage, x1, y1, Alignment.TOP_LEFT);
				height = Math.max(PDFUtil.renderMultilineText(
						contentStream,
						cursor.getFontA(),
						PDFUtil.FontSize.MEDIUM,
						getTextColor(cursor.getDepartmentId()),
						string,
						x1 + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset(cursor.getDepartmentId()),
						y1 - getYSelectionItemImageLabelOffset(cursor.getDepartmentId()),
						PDFUtil.Alignment.TOP_LEFT,
						cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - (x1 + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset(cursor.getDepartmentId())) - getXFrameIndent(cursor.getDepartmentId()))
						+ getYSelectionItemImageLabelOffset(cursor.getDepartmentId()), ximage.getHeightPoints());
				y1 -= height;
				if (!last) {
					y1 -= getYSelectionItemIndent(cursor.getDepartmentId());
				}
			}
		}
		return y - y1;
	}

	private SelectionMatrix createSelectionMatrix() {
		return new SelectionMatrix(inputField.getSelectionSetValues(),
				selectionValue -> (selectionValue.getLocalized() && selectionValue.getRowL10nKey() != null)
						? L10nUtil.getInputFieldSelectionSetValueRow(getLabelLocale(), selectionValue.getRowL10nKey())
						: selectionValue.getRow(),
				selectionValue -> (selectionValue.getLocalized() && selectionValue.getColumnL10nKey() != null)
						? L10nUtil.getInputFieldSelectionSetValueColumn(getLabelLocale(), selectionValue.getColumnL10nKey())
						: selectionValue.getColumn());
	}

	private List<String> getSelectionMatrixLineLabels(SelectionMatrix matrix) {
		return inputField.getMatrixTransposed() ? matrix.getColumnLabels() : matrix.getRowLabels();
	}

	private float renderSelectionMatrix(float x, float y, InputFieldType fieldType, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		SelectionMatrix matrix = createSelectionMatrix();
		boolean transposed = inputField.getMatrixTransposed();
		List<String> headLabels = transposed ? matrix.getRowLabels() : matrix.getColumnLabels();
		List<String> lineLabels = getSelectionMatrixLineLabels(matrix);
		if (headLabels.size() == 0 || lineLabels.size() == 0) {
			return 0.0f;
		}
		boolean isPresetColor = isPreset() || blank;
		Set<Long> selectionSetValueIds = getSelectionValueIds(cursor.getDepartmentId(), blank);
		float width = cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - getXFrameIndent(cursor.getDepartmentId()) - x;
		float labelWidth = width * SELECTION_MATRIX_LABEL_WIDTH_RATIO;
		float cellWidth = (width - labelWidth) / headLabels.size();
		float textWidth = cellWidth - getXSelectionItemIndent(cursor.getDepartmentId());
		float y1 = y;
		float headHeight = 0.0f;
		boolean verticalHead = headLabels.size() > Settings.getInt(SettingCodes.SELECT_MATRIX_VERTICAL_HEAD_COUNT, Bundle.SETTINGS,
				DefaultSettings.SELECT_MATRIX_VERTICAL_HEAD_COUNT);
		// vertical heads use a smaller font when even one rotated line is wider than a column
		PDFUtil.FontSize headFontSize = PDFUtil.FontSize.MEDIUM;
		if (verticalHead) {
			for (PDFUtil.FontSize fontSize : new PDFUtil.FontSize[] { PDFUtil.FontSize.SMALL, PDFUtil.FontSize.TINY }) {
				if (getLineStep(headFontSize, cursor) <= cellWidth) {
					break;
				}
				headFontSize = fontSize;
			}
		}
		// height of one text line incl. spacing
		float lineStep = getLineStep(headFontSize, cursor);
		ArrayList<ArrayList<String>> wrappedHeadLabels = new ArrayList<ArrayList<String>>(headLabels.size());
		for (int c = 0; c < headLabels.size(); c++) {
			String label = getSingleLine(headLabels.get(c));
			ArrayList<String> lines;
			if (verticalHead) {
				// as many vertical lines as fit side by side in the column: longer lines instead of overlapping the next column,
				// but never longer than the maximum head height. labels that do not fit are cut with an ellipsis.
				int maxLines = Math.max(1, (int) Math.floor(cellWidth / lineStep));
				float labelLength = PDFUtil.getStringWidth(label, cursor.getFontA(), headFontSize);
				float maxLength = Math.min(SELECTION_MATRIX_VERTICAL_HEAD_MAX_LENGTH, SELECTION_MATRIX_HEAD_MAX_HEIGHT);
				lines = wrapLine(label, maxLength, headFontSize, cursor);
				while (lines.size() > maxLines && maxLength < Math.min(labelLength, SELECTION_MATRIX_HEAD_MAX_HEIGHT)) {
					maxLength = Math.min(maxLength * 1.25f, SELECTION_MATRIX_HEAD_MAX_HEIGHT);
					lines = wrapLine(label, maxLength, headFontSize, cursor);
				}
				lines = fitLines(lines, maxLines, maxLength, headFontSize, cursor);
			} else {
				// wrapped to the column width, at most as many lines as fit the maximum head height
				lines = fitLines(wrapLine(label, textWidth, headFontSize, cursor), Math.max(1, (int) Math.floor(SELECTION_MATRIX_HEAD_MAX_HEIGHT / lineStep)),
						textWidth, headFontSize, cursor);
			}
			wrappedHeadLabels.add(lines);
			if (verticalHead) {
				for (int l = 0; l < lines.size(); l++) {
					headHeight = Math.max(headHeight, PDFUtil.getStringWidth(lines.get(l), cursor.getFontA(), headFontSize));
				}
			} else {
				headHeight = Math.max(headHeight, lines.size() * lineStep);
			}
		}
		for (int c = 0; c < headLabels.size(); c++) {
			ArrayList<String> lines = wrappedHeadLabels.get(c);
			float cellCenterX = x + labelWidth + (c + 0.5f) * cellWidth;
			for (int l = 0; l < lines.size(); l++) {
				if (verticalHead) {
					// many columns: read bottom-up; the block of lines is centered in the column.
					// the rotated glyphs extend left of their baseline by about the ascent.
					float baselineX = cellCenterX - lines.size() * lineStep / 2.0f + (l + SELECTION_MATRIX_VERTICAL_HEAD_BASELINE_RATIO) * lineStep;
					PDFUtil.renderTextLine(contentStream, cursor.getFontA(), headFontSize, getTextColor(cursor.getDepartmentId()), lines.get(l),
							baselineX, y1 - headHeight, PDFUtil.Alignment.TOP_LEFT, PDFUtil.TextDecoration.NONE, PDFUtil.Rotation.CCW90);
				} else {
					PDFUtil.renderTextLine(contentStream, cursor.getFontA(), headFontSize, getTextColor(cursor.getDepartmentId()), lines.get(l),
							cellCenterX, y1 - l * lineStep, PDFUtil.Alignment.TOP_CENTER);
				}
			}
		}
		y1 -= headHeight + getYSelectionItemIndent(cursor.getDepartmentId());
		// a field split across pages repeats the head on every part, followed by its lines:
		int end = getPartEnd(lineLabels.size());
		for (int r = partFrom; r < end; r++) {
			float lineHeight = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), PDFUtil.FontSize.MEDIUM, getTextColor(cursor.getDepartmentId()),
					lineLabels.get(r), x, y1 - getYSelectionItemImageLabelOffset(cursor.getDepartmentId()), PDFUtil.Alignment.TOP_LEFT, labelWidth - getXSelectionItemIndent(cursor.getDepartmentId()))
					+ getYSelectionItemImageLabelOffset(cursor.getDepartmentId());
			for (int c = 0; c < headLabels.size(); c++) {
				InputFieldSelectionSetValueOutVO cell = transposed ? matrix.getCell(c, r) : matrix.getCell(r, c);
				if (cell != null) {
					PDFJpeg ximage;
					if (InputFieldType.SELECT_MATRIX_ONE.equals(fieldType)) {
						if (selectionSetValueIds.contains(cell.getId())) {
							ximage = isPresetColor ? cursor.getRadioOnPresetImage() : cursor.getRadioOnImage();
						} else {
							ximage = cursor.getRadioOffImage();
						}
					} else {
						if (selectionSetValueIds.contains(cell.getId())) {
							ximage = isPresetColor ? cursor.getSelectboxCheckedPresetImage() : cursor.getSelectboxCheckedImage();
						} else {
							ximage = cursor.getSelectboxUncheckedImage();
						}
					}
					PDFUtil.renderImage(contentStream, ximage, x + labelWidth + (c + 0.5f) * cellWidth, y1, Alignment.TOP_CENTER);
					lineHeight = Math.max(lineHeight, ximage.getHeightPoints());
				}
			}
			y1 -= lineHeight;
			if (r < end - 1) {
				y1 -= getYSelectionItemIndent(cursor.getDepartmentId());
			}
		}
		return y - y1;
	}

	private static String getSingleLine(String label) {
		return label == null ? "" : label.replaceAll("[\\r\\n]+", " ");
	}

	private float getLineStep(PDFUtil.FontSize fontSize, InputFieldPDFBlockCursor cursor) throws Exception {
		return PDFUtil.renderTextLine(null, cursor.getFontA(), fontSize, getTextColor(cursor.getDepartmentId()), "", 0.0f, 0.0f, PDFUtil.Alignment.TOP_LEFT);
	}

	/**
	 * Keeps at most maxLines lines of at most maxWidth each. A label cut this way ends with an ellipsis.
	 */
	private static ArrayList<String> fitLines(ArrayList<String> lines, int maxLines, float maxWidth, PDFUtil.FontSize fontSize, InputFieldPDFBlockCursor cursor)
			throws Exception {
		ArrayList<String> result = new ArrayList<String>(Math.min(lines.size(), maxLines));
		for (int l = 0; l < lines.size() && l < maxLines; l++) {
			String line = lines.get(l);
			boolean cut = (l == maxLines - 1 && lines.size() > maxLines);
			if (cut || PDFUtil.getStringWidth(line, cursor.getFontA(), fontSize) > maxWidth) {
				while (line.length() > 0 && PDFUtil.getStringWidth(line + CommonUtil.DEFAULT_ELLIPSIS, cursor.getFontA(), fontSize) > maxWidth) {
					line = line.substring(0, line.length() - 1);
				}
				line = line.trim() + CommonUtil.DEFAULT_ELLIPSIS;
			}
			result.add(line);
		}
		return result;
	}

	private static ArrayList<String> wrapLine(String text, float maxWidth, PDFUtil.FontSize fontSize, InputFieldPDFBlockCursor cursor) throws Exception {
		ArrayList<String> lines = new ArrayList<String>();
		StringBuilder line = new StringBuilder();
		for (String word : text.trim().split(" +")) {
			String candidate = line.length() > 0 ? line + " " + word : word;
			if (line.length() > 0 && PDFUtil.getStringWidth(candidate, cursor.getFontA(), fontSize) > maxWidth) {
				lines.add(line.toString());
				line.setLength(0);
				line.append(word);
			} else {
				line.setLength(0);
				line.append(candidate);
			}
		}
		lines.add(line.toString());
		return lines;
	}

	private float renderIllustration(float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		if (illustration != null && isFirstPart()) {
			PDFUtil.renderImage(contentStream, illustration, cursor.getBlockIndentedCenterX(), y, Alignment.TOP_CENTER);
			return illustration.getHeightPoints() + getYFrameIndent(cursor.getDepartmentId());
		}
		return 0.0f;
	}

	private float renderSketchImage(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		PDFUtil.renderImage(contentStream, ximage, x, y, Alignment.TOP_CENTER);
		return ximage.getHeightPoints();
	}

	private float getTextValueWidth(float x, InputFieldPDFBlockCursor cursor) throws Exception {
		return cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - x - getXFrameIndent(cursor.getDepartmentId()) - getUnitWidth(x, cursor);
	}

	private float renderTextValue(float x, float y, InputFieldType fieldType, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		float width = getTextValueWidth(x, cursor);
		String text = getTextValue(cursor.getDepartmentId(), blank);
		if (!isFirstPart() || !isLastPart()) {
			// the text lines of this part of a field split across pages:
			ArrayList<String> lines = PDFUtil.wrapText(cursor.getFontB(), PDFUtil.FontSize.MEDIUM, text, width);
			text = PDFUtil.getLinesText(lines.subList(Math.min(partFrom, lines.size()), getPartEnd(lines.size())));
		}
		float height = Math.max(PDFUtil.renderMultilineText(
				contentStream,
				cursor.getFontB(),
				PDFUtil.FontSize.MEDIUM,
				isPreset() || blank ? getPresetTextColor(cursor.getDepartmentId()) : getTextColor(cursor.getDepartmentId()),
				text,
				x,
				y,
				PDFUtil.Alignment.TOP_LEFT,
				width), InputFieldType.MULTI_LINE_TEXT.equals(fieldType) && isLastPart() ? getMultiLineTextMinHeight(cursor.getDepartmentId()) : 0.0f);
		PDFUtil.renderFrame(contentStream, getFrameColor(cursor.getDepartmentId()),
				x - getXValueFrameIndent(cursor.getDepartmentId()),
				y + getYValueFrameIndent(cursor.getDepartmentId()),
				width + 2.0f * getXValueFrameIndent(cursor.getDepartmentId()),
				height + 2.0f * getYValueFrameIndent(cursor.getDepartmentId()),
				PDFUtil.Alignment.TOP_LEFT, getValueFrameLineWidth(cursor.getDepartmentId()));
		return Math.max(height, renderUnit(x + width, y, contentStream, cursor));
	}

	private float renderTitle(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		return PDFUtil.renderMultilineText(
				contentStream,
				cursor.getFontA(),
				PDFUtil.FontSize.MEDIUM,
				getTextColor(cursor.getDepartmentId()),
				getInputFieldTitle(cursor.getDepartmentId()),
				x + getXFrameIndent(cursor.getDepartmentId()),
				y,
				PDFUtil.Alignment.TOP_LEFT,
				isInputFieldLongTitle(cursor.getDepartmentId()) ? (cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent(cursor.getDepartmentId())) : (getXFieldColumnIndent(cursor.getDepartmentId()) - getXFrameIndent(cursor.getDepartmentId())));
	}
}