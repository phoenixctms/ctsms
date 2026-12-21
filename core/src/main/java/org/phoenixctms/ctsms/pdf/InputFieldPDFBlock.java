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
				return getRenderSketchImages() ? 0 : inputField.getSelectionSetValues().size();
			case AUTOCOMPLETE:
			case SINGLE_LINE_TEXT:
			case MULTI_LINE_TEXT:
				return PDFUtil.wrapText(cursor.getFontB(), PDFUtil.FontSize.MEDIUM, getTextValue(blank),
						getTextValueWidth(cursor.getBlockIndentedX() + getXFieldColumnIndent() + getXFrameIndent(), cursor)).size();
			default:
				return 0;
		}
	}

	protected abstract boolean getBooleanValue();

	private boolean getBooleanValue(boolean preset) {
		if (preset) {
			if (isShowPresetValues()) {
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

	private Date getDateValue(boolean preset) {
		if (preset) {
			if (isShowPresetValues()) {
				return inputField.getDatePreset();
			} else {
				return null;
			}
		} else {
			return getDateValue();
		}
	}

	protected abstract SimpleDateFormat getDateValueFormat(boolean isUserTimeZone);

	protected abstract String getDateValueFormatPattern();

	protected abstract String getDecimalSeparator();

	protected abstract float getFieldFrameLineWidth();

	protected String getFileName() {
		return null;
	}

	protected Long getFileSize() {
		return null;
	}

	private String getFileValueString() {
		String fileName = getFileName();
		if (fileName != null) {
			Long fileSize = getFileSize();
			if (fileSize != null) {
				return fileName + " (" + CommonUtil.humanReadableByteCount(fileSize, getDecimalSeparator()) + ")";
			}
			return fileName;
		}
		return null;
	}

	protected abstract Double getFloatValue();

	private Double getFloatValue(boolean preset) {
		if (preset) {
			if (isShowPresetValues()) {
				return inputField.getFloatPreset();
			} else {
				return null;
			}
		} else {
			return getFloatValue();
		}
	}

	protected abstract DecimalFormat getFloatValueFormat();

	protected abstract String getFloatValueFormatPattern();

	private String getFloatValuePattern() {
		Integer precision = inputField.getFloatPrecision();
		if (precision == null) {
			return getFloatValueFormatPattern();
		}
		StringBuilder sb = new StringBuilder("#");
		for (int i = 0; i < precision; i++) {
			sb.append(i == 0 ? ".#" : "#");
		}
		return sb.toString();
	}

	protected abstract Color getFrameColor();

	protected abstract Float getHorizontalSelectionItemWidth();

	private String getInputFieldTopComment() {
		String comment;
		if (inputField.getLocalized()) {
			comment = CommonUtil.isEmptyString(inputField.getTopCommentL10nKey()) ? "" : L10nUtil.getInputFieldComment(getLabelLocale(), inputField.getTopCommentL10nKey());
		} else {
			comment = inputField.getTopCommentL10nKey();
		}
		if (comment == null) {
			comment = "";
		}
		return getInputFieldTopCommentLabel(comment);
	}

	protected abstract String getInputFieldTopCommentLabel(String comment);

	private String getInputFieldBottomComment() {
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
		return getInputFieldBottomCommentLabel(comment);
	}

	protected abstract String getInputFieldBottomCommentLabel(String comment);

	private String getInputFieldName() {
		String name;
		if (inputField.getLocalized()) {
			name = CommonUtil.isEmptyString(inputField.getNameL10nKey()) ? "" : L10nUtil.getInputFieldName(getLabelLocale(), inputField.getNameL10nKey());
		} else {
			name = inputField.getNameL10nKey();
		}
		return getInputFieldNameLabel(name, Long.toString(getPosition()));
	}

	protected abstract String getInputFieldNameLabel(String name, String position);

	protected abstract String getTitleL10nKey();

	protected String getInputFieldTitle() {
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
			return getInputFieldTitleOptionalLabel(title, Long.toString(getPosition()));
		} else {
			return getInputFieldTitleLabel(title, Long.toString(getPosition()));
		}
	}

	protected abstract String getInputFieldTitleLabel(String position, String title);

	protected abstract String getInputFieldTitleOptionalLabel(String position, String title);

	private String getInputFieldValidationErrorMessage() {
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
		return getInputFieldValidationErrorMessageLabel(messages.toString());
	}

	protected abstract String getInputFieldValidationErrorMessageLabel(String validationErrorMessage);

	protected abstract DecimalFormat getIntegerValueFormat();

	protected abstract String getIntegerValueFormatPattern();

	protected abstract Locales getLabelLocale();

	protected abstract Long getLongValue();

	private Long getLongValue(boolean preset) {
		if (preset) {
			if (isShowPresetValues()) {
				return inputField.getLongPreset();
			} else {
				return null;
			}
		} else {
			return getLongValue();
		}
	}

	protected abstract String getModifiedLabel(String modifiedUser, String modifiedTimestamp);

	protected String getModifiedLabel(UserOutVO modifiedUser, Date modifiedTimestamp) {
		if (modifiedUser != null && modifiedTimestamp != null) {
			StaffOutVO identity = modifiedUser.getIdentity();
			String user;
			if (identity != null) {
				user = identity.getName();
			} else {
				user = modifiedUser.getName();
			}
			return getModifiedLabel(user, getModifiedTimestampFormat().format(modifiedTimestamp));
		}
		return "";
	}

	protected abstract Date getModifiedTimestamp();

	protected abstract SimpleDateFormat getModifiedTimestampFormat();

	protected abstract UserOutVO getModifiedUser();

	protected abstract float getMultiLineTextMinHeight();

	protected abstract long getPosition();

	protected abstract Color getPresetTextColor();

	protected abstract boolean getRenderSketchImages();

	private final boolean getDateTimeUserTimeZone() {
		return inputField.getUserTimeZone();
	}

	private final boolean getDateUserTimeZone() {
		return false;
	}

	private final boolean getTimeUserTimeZone() {
		return false;
	}

	protected abstract String getSelectionSetValueLabel(String name, String value);

	private Map<Long, String> getSelectionSetValueMap() {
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
			result.put(selectionValue.getId(), getSelectionSetValueLabel(name, selectionValue.getValue()));
		}
		return result;
	}

	private Set<Long> getSelectionValueIds(boolean preset) {
		Collection<InputFieldSelectionSetValueOutVO> selectionValues = getSelectionValues(preset);
		HashSet<Long> result = new HashSet<Long>(selectionValues.size());
		Iterator<InputFieldSelectionSetValueOutVO> it = selectionValues.iterator();
		while (it.hasNext()) {
			result.add(it.next().getId());
		}
		return result;
	}

	protected abstract Collection<InputFieldSelectionSetValueOutVO> getSelectionValues();

	private Collection<InputFieldSelectionSetValueOutVO> getSelectionValues(boolean preset) {
		if (preset) {
			if (isShowPresetValues()) {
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

	protected abstract Color getTextColor();

	protected abstract String getTextValue();

	private String getTextValue(boolean preset) {
		if (preset) {
			if (isShowPresetValues()) {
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

	private float getUnitIndent() {
		return 3.0f * getXValueFrameIndent();
	}

	/**
	 * The width of the value column taken by the unit after a text value.
	 */
	private float getUnitWidth(float x, InputFieldPDFBlockCursor cursor) throws Exception {
		String unitText = getUnitText();
		if (CommonUtil.isEmptyString(unitText)) {
			return 0.0f;
		}
		float width = cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - x - getXFrameIndent();
		return Math.min(PDFUtil.getStringWidth(unitText, cursor.getFontA(), PDFUtil.FontSize.MEDIUM) + getUnitIndent() + 1.0f, width / 2.0f);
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
				getTextColor(),
				unitText,
				x + getUnitIndent(),
				y,
				PDFUtil.Alignment.TOP_LEFT,
				cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - x - getUnitIndent() - getXFrameIndent());
	}

	protected abstract Date getTimestampValue();

	private Date getTimestampValue(boolean preset) {
		if (preset) {
			if (isShowPresetValues()) {
				return inputField.getTimestampPreset();
			} else {
				return null;
			}
		} else {
			return getTimestampValue();
		}
	}

	protected abstract SimpleDateFormat getTimestampValueFormat(boolean isUserTimeZone);

	protected abstract String getTimestampValueFormatPattern();

	protected abstract Date getTimeValue();

	private Date getTimeValue(boolean preset) {
		if (preset) {
			if (isShowPresetValues()) {
				return inputField.getTimePreset();
			} else {
				return null;
			}
		} else {
			return getTimeValue();
		}
	}

	protected abstract SimpleDateFormat getTimeValueFormat(boolean isUserTimeZone);

	protected abstract String getTimeValueFormatPattern();

	protected abstract Color getValidationErrorMessageTextColor();

	protected abstract float getValueFrameLineWidth();

	protected abstract float getXFieldColumnIndent();

	protected abstract float getXFrameIndent();

	protected abstract float getXSelectionItemImageLabelOffset();

	protected abstract float getXSelectionItemIndent();

	protected abstract float getXValueFrameIndent();

	protected abstract float getYFrameIndent();

	protected abstract float getYSelectionItemImageLabelOffset();

	protected abstract float getYSelectionItemIndent();

	protected abstract float getYValueFrameIndent();

	protected abstract boolean isDisabled();

	protected abstract boolean isInputFieldLongTitle();

	protected abstract boolean isOptional();

	protected abstract boolean isPreset();

	protected abstract boolean isShowModifiedLabel();

	protected abstract boolean isShowPresetValues();

	private float renderBooleanValue(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		boolean isPresetColor = isPreset() || blank;
		PDFJpeg ximage;
		if (getBooleanValue(blank)) {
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
		String inputFieldTopComment = getInputFieldTopComment();
		if (!CommonUtil.isEmptyString(inputFieldTopComment)) {
			y1 -= PDFUtil.renderMultilineText(
					contentStream,
					cursor.getFontC(),
					PDFUtil.FontSize.SMALL,
					getTextColor(),
					inputFieldTopComment,
					x + getXFrameIndent(),
					y1,
					PDFUtil.Alignment.TOP_LEFT,
					cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent());
			y1 -= getYFrameIndent();
		}
		return y - y1;
	}

	private float renderComments(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		if (!isLastPart()) {
			return 0.0f;
		}
		float y1 = y;
		if (blank) {
			String validationErrorMessage = getInputFieldValidationErrorMessage();
			if (!CommonUtil.isEmptyString(validationErrorMessage)) {
				y1 -= PDFUtil.renderMultilineText(
						contentStream,
						cursor.getFontA(),
						PDFUtil.FontSize.SMALL,
						getValidationErrorMessageTextColor(),
						validationErrorMessage,
						x + cursor.getBlockIndentedWidth() - getXFrameIndent(),
						y1,
						PDFUtil.Alignment.TOP_RIGHT,
						cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent());
				y1 -= getYFrameIndent();
			}
		}
		String inputFieldBottomComment = getInputFieldBottomComment();
		if (!CommonUtil.isEmptyString(inputFieldBottomComment)) {
			y1 -= PDFUtil.renderMultilineText(
					contentStream,
					cursor.getFontC(),
					PDFUtil.FontSize.SMALL,
					getTextColor(),
					inputFieldBottomComment,
					x + getXFrameIndent(),
					y1,
					PDFUtil.Alignment.TOP_LEFT,
					cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent());
			y1 -= getYFrameIndent();
		}
		String comment = getComment();
		if (!CommonUtil.isEmptyString(comment)) {
			y1 -= PDFUtil.renderMultilineText(
					contentStream,
					cursor.getFontC(),
					PDFUtil.FontSize.SMALL,
					getTextColor(),
					comment,
					x + getXFrameIndent(),
					y1,
					PDFUtil.Alignment.TOP_LEFT,
					cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent());
			y1 -= getYFrameIndent();
		}
		if (!blank && isShowModifiedLabel()) {
			String modifiedLabel = getModifiedLabel(getModifiedUser(), getModifiedTimestamp());
			if (!CommonUtil.isEmptyString(modifiedLabel)) {
				y1 -= PDFUtil.renderTextLine(
						contentStream,
						cursor.getFontA(),
						PDFUtil.FontSize.TINY,
						getTextColor(),
						modifiedLabel,
						x + getXFrameIndent(),
						y1,
						PDFUtil.Alignment.TOP_LEFT);
				y1 -= getYFrameIndent();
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
				value = getLongValue(blank);
				numberFormat = getIntegerValueFormat();
				if (value != null) {
					string = numberFormat.format(value);
				} else {
					string = (isShowPresetValues() ? getIntegerValueFormatPattern() : null);
					isPresetColor = true;
				}
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getIntegerValueFormatPattern(), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case FLOAT:
				value = getFloatValue(blank);
				numberFormat = getFloatValueFormat();
				if (value != null) {
					string = inputField.getFloatPrecision() != null ? CommonUtil.formatDouble((Double) value, inputField.getFloatPrecision(), null)
							: numberFormat.format(new BigDecimal(value.toString()));
				} else {
					string = (isShowPresetValues() ? getFloatValuePattern() : null);
					isPresetColor = true;
				}
				string = CommonUtil.formatDecimal(string, getDecimalSeparator());
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getFloatValuePattern(), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case DATE:
				value = getDateValue(blank);
				dateFormat = getDateValueFormat(getDateUserTimeZone());
				if (value != null) {
					string = dateFormat.format((Date) value);
				} else {
					string = (isShowPresetValues() ? getDateValueFormatPattern() : null);
					isPresetColor = true;
				}
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getDateValueFormatPattern(), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case TIMESTAMP:
				value = getTimestampValue(blank);
				dateFormat = getTimestampValueFormat(getDateTimeUserTimeZone());
				if (value != null) {
					string = dateFormat.format((Date) value);
				} else {
					string = (isShowPresetValues() ? getTimestampValueFormatPattern() : null);
					isPresetColor = true;
				}
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getTimestampValueFormatPattern(), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case TIME:
				value = getTimeValue(blank);
				dateFormat = getTimeValueFormat(getTimeUserTimeZone());
				if (value != null) {
					string = dateFormat.format((Date) value);
				} else {
					string = (isShowPresetValues() ? getTimeValueFormatPattern() : null);
					isPresetColor = true;
				}
				width = Math.max(PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM),
						PDFUtil.getStringWidth(getTimeValueFormatPattern(), cursor.getFontD(), PDFUtil.FontSize.MEDIUM));
				break;
			case FILE:
				string = blank ? null : getFileValueString();
				isPresetColor = false;
				if (string != null) {
					width = PDFUtil.getStringWidth(string, cursor.getFontD(), PDFUtil.FontSize.MEDIUM);
				} else {
					// no file: empty frame over the value column, like an empty text field
					width = cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - x - getXFrameIndent();
				}
				break;
			default:
				return 0.0f;
		}
		float height = PDFUtil.renderTextLine(
				contentStream,
				cursor.getFontD(),
				PDFUtil.FontSize.MEDIUM,
				isPresetColor ? getPresetTextColor() : getTextColor(),
				string,
				x,
				y,
				PDFUtil.Alignment.TOP_LEFT);
		PDFUtil.renderFrame(contentStream, getFrameColor(),
				x - getXValueFrameIndent(),
				y + getYValueFrameIndent(),
				width + 2.0f * getXValueFrameIndent(),
				height + 2.0f * getYValueFrameIndent(),
				PDFUtil.Alignment.TOP_LEFT, getValueFrameLineWidth());
		return Math.max(height, renderUnit(x + width, y, contentStream, cursor));
	}

	private void renderFrame(float height, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		PDFUtil.renderFrame(contentStream, getFrameColor(),
				cursor.getBlockIndentedX(), cursor.getBlockY(), cursor.getBlockIndentedWidth(), height,
				PDFUtil.Alignment.TOP_LEFT, getFieldFrameLineWidth());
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
				y = cursor.getBlockY() - getYFrameIndent();
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle()) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent();
					y -= renderTextValue(x + getXFieldColumnIndent() + getXFrameIndent(), y, fieldType, contentStream, cursor) + getYFrameIndent();
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderTextValue(x + getXFieldColumnIndent() + getXFrameIndent(), y2, fieldType, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent();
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
				y = cursor.getBlockY() - getYFrameIndent();
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle()) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent();
					y -= renderFormattedValue(x + getXFieldColumnIndent() + getXFrameIndent(), y, fieldType, contentStream, cursor) + getYFrameIndent();
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderFormattedValue(x + getXFieldColumnIndent() + getXFrameIndent(), y2, fieldType, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent();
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
				y = cursor.getBlockY() - getYFrameIndent();
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle()) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent();
					y -= renderSelectionValue(x + getXFieldColumnIndent() + getXFrameIndent(), y, fieldType, contentStream, cursor) + getYFrameIndent();
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderSelectionValue(x + getXFieldColumnIndent() + getXFrameIndent(), y2, fieldType, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent();
				}
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case SELECT_MATRIX_ONE:
			case SELECT_MATRIX_MANY:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent();
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent();
				y -= renderSelectionMatrix(x + getXFrameIndent(), y, fieldType, contentStream, cursor) + getYFrameIndent();
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case CHECKBOX:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent();
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle()) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent();
					y -= renderBooleanValue(x + getXFieldColumnIndent() + getXFrameIndent(), y, contentStream, cursor) + getYFrameIndent();
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderBooleanValue(x + getXFieldColumnIndent() + getXFrameIndent(), y2, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent();
				}
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case SKETCH:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent();
				y -= renderTopComment(x, y, contentStream, cursor);
				if (isInputFieldLongTitle()) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent();
					y -= (getRenderSketchImages() ? 0.0f : renderSelectionValue(x + getXFieldColumnIndent() + getXFrameIndent(), y, fieldType, contentStream, cursor))
							+ getYFrameIndent();
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= (getRenderSketchImages() ? 0.0f : renderSelectionValue(x + getXFieldColumnIndent() + getXFrameIndent(), y2, fieldType, contentStream, cursor));
					y = Math.min(y1, y2) - getYFrameIndent();
				}
				if (getRenderSketchImages()) {
					y -= renderSketchImage(cursor.getBlockIndentedCenterX(), y, contentStream, cursor) + getYFrameIndent();
				}
				y -= renderComments(x, y, contentStream, cursor);
				height = cursor.getBlockY() - y;
				renderFrame(height, contentStream, cursor);
				break;
			case FILE:
				x = cursor.getBlockIndentedX();
				y = cursor.getBlockY() - getYFrameIndent();
				y -= renderTopComment(x, y, contentStream, cursor);
				y -= renderIllustration(y, contentStream, cursor);
				if (isInputFieldLongTitle()) {
					y -= renderTitle(x, y, contentStream, cursor) + getYFrameIndent();
					y -= renderFormattedValue(x + getXFieldColumnIndent() + getXFrameIndent(), y, fieldType, contentStream, cursor) + getYFrameIndent();
				} else {
					y1 = y;
					y2 = y;
					y1 -= renderTitle(x, y1, contentStream, cursor);
					y2 -= renderFormattedValue(x + getXFieldColumnIndent() + getXFrameIndent(), y2, fieldType, contentStream, cursor);
					y = Math.min(y1, y2) - getYFrameIndent();
				}
				if (ximage != null && !blank) {
					y -= renderSketchImage(cursor.getBlockIndentedCenterX(), y, contentStream, cursor) + getYFrameIndent();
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
		Float horizontalSelectionItemWidth = getHorizontalSelectionItemWidth();
		boolean isPresetColor = isPreset() || blank;
		Set<Long> selectionSetValueIds = getSelectionValueIds(blank);
		Map<Long, String> selectionSetValueMap = getSelectionSetValueMap();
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
					width = PDFUtil.getStringWidth(string, cursor.getFontA(), PDFUtil.FontSize.MEDIUM) + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset();
				}
				if ((x1 + width) > (cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - getXFrameIndent())) { // new row
					y1 -= rowHeight + getYSelectionItemIndent();
					x1 = x;
					rowHeight = 0.0f;
				}
				PDFUtil.renderImage(contentStream, ximage, x1, y1, Alignment.TOP_LEFT);
				if (horizontalSelectionItemWidth != null) {
					height = PDFUtil.renderMultilineText(
							contentStream,
							cursor.getFontA(),
							PDFUtil.FontSize.MEDIUM,
							getTextColor(),
							string,
							x1 + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset(),
							y1 - getYSelectionItemImageLabelOffset(),
							PDFUtil.Alignment.TOP_LEFT,
							width - ximage.getWidthPoints() + getXSelectionItemImageLabelOffset());
				} else {
					height = PDFUtil.renderTextLine(
							contentStream,
							cursor.getFontA(),
							PDFUtil.FontSize.MEDIUM,
							getTextColor(),
							string,
							x1 + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset(),
							y1 - getYSelectionItemImageLabelOffset(),
							PDFUtil.Alignment.TOP_LEFT);
				}
				height = Math.max(height + getYSelectionItemImageLabelOffset(), ximage.getHeightPoints());
				x1 += width + getXSelectionItemIndent();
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
						getTextColor(),
						string,
						x1 + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset(),
						y1 - getYSelectionItemImageLabelOffset(),
						PDFUtil.Alignment.TOP_LEFT,
						cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - (x1 + ximage.getWidthPoints() + getXSelectionItemImageLabelOffset()) - getXFrameIndent())
						+ getYSelectionItemImageLabelOffset(), ximage.getHeightPoints());
				y1 -= height;
				if (!last) {
					y1 -= getYSelectionItemIndent();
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
		Set<Long> selectionSetValueIds = getSelectionValueIds(blank);
		float width = cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - getXFrameIndent() - x;
		float labelWidth = width * SELECTION_MATRIX_LABEL_WIDTH_RATIO;
		float cellWidth = (width - labelWidth) / headLabels.size();
		float textWidth = cellWidth - getXSelectionItemIndent();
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
					PDFUtil.renderTextLine(contentStream, cursor.getFontA(), headFontSize, getTextColor(), lines.get(l),
							baselineX, y1 - headHeight, PDFUtil.Alignment.TOP_LEFT, PDFUtil.TextDecoration.NONE, PDFUtil.Rotation.CCW90);
				} else {
					PDFUtil.renderTextLine(contentStream, cursor.getFontA(), headFontSize, getTextColor(), lines.get(l),
							cellCenterX, y1 - l * lineStep, PDFUtil.Alignment.TOP_CENTER);
				}
			}
		}
		y1 -= headHeight + getYSelectionItemIndent();
		// a field split across pages repeats the head on every part, followed by its lines:
		int end = getPartEnd(lineLabels.size());
		for (int r = partFrom; r < end; r++) {
			float lineHeight = PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), PDFUtil.FontSize.MEDIUM, getTextColor(),
					lineLabels.get(r), x, y1 - getYSelectionItemImageLabelOffset(), PDFUtil.Alignment.TOP_LEFT, labelWidth - getXSelectionItemIndent())
					+ getYSelectionItemImageLabelOffset();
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
				y1 -= getYSelectionItemIndent();
			}
		}
		return y - y1;
	}

	private static String getSingleLine(String label) {
		return label == null ? "" : label.replaceAll("[\\r\\n]+", " ");
	}

	private float getLineStep(PDFUtil.FontSize fontSize, InputFieldPDFBlockCursor cursor) throws Exception {
		return PDFUtil.renderTextLine(null, cursor.getFontA(), fontSize, getTextColor(), "", 0.0f, 0.0f, PDFUtil.Alignment.TOP_LEFT);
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
			return illustration.getHeightPoints() + getYFrameIndent();
		}
		return 0.0f;
	}

	private float renderSketchImage(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		PDFUtil.renderImage(contentStream, ximage, x, y, Alignment.TOP_CENTER);
		return ximage.getHeightPoints();
	}

	private float getTextValueWidth(float x, InputFieldPDFBlockCursor cursor) throws Exception {
		return cursor.getBlockIndentedX() + cursor.getBlockIndentedWidth() - x - getXFrameIndent() - getUnitWidth(x, cursor);
	}

	private float renderTextValue(float x, float y, InputFieldType fieldType, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		float width = getTextValueWidth(x, cursor);
		String text = getTextValue(blank);
		if (!isFirstPart() || !isLastPart()) {
			// the text lines of this part of a field split across pages:
			ArrayList<String> lines = PDFUtil.wrapText(cursor.getFontB(), PDFUtil.FontSize.MEDIUM, text, width);
			text = PDFUtil.getLinesText(lines.subList(Math.min(partFrom, lines.size()), getPartEnd(lines.size())));
		}
		float height = Math.max(PDFUtil.renderMultilineText(
				contentStream,
				cursor.getFontB(),
				PDFUtil.FontSize.MEDIUM,
				isPreset() || blank ? getPresetTextColor() : getTextColor(),
				text,
				x,
				y,
				PDFUtil.Alignment.TOP_LEFT,
				width), InputFieldType.MULTI_LINE_TEXT.equals(fieldType) && isLastPart() ? getMultiLineTextMinHeight() : 0.0f);
		PDFUtil.renderFrame(contentStream, getFrameColor(),
				x - getXValueFrameIndent(),
				y + getYValueFrameIndent(),
				width + 2.0f * getXValueFrameIndent(),
				height + 2.0f * getYValueFrameIndent(),
				PDFUtil.Alignment.TOP_LEFT, getValueFrameLineWidth());
		return Math.max(height, renderUnit(x + width, y, contentStream, cursor));
	}

	private float renderTitle(float x, float y, PDPageContentStream contentStream, InputFieldPDFBlockCursor cursor) throws Exception {
		return PDFUtil.renderMultilineText(
				contentStream,
				cursor.getFontA(),
				PDFUtil.FontSize.MEDIUM,
				getTextColor(),
				getInputFieldTitle(),
				x + getXFrameIndent(),
				y,
				PDFUtil.Alignment.TOP_LEFT,
				isInputFieldLongTitle() ? (cursor.getBlockIndentedWidth() - 2.0f * getXFrameIndent()) : (getXFieldColumnIndent() - getXFrameIndent()));
	}
}