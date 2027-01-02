package org.phoenixctms.ctsms.web.model.shared.inputfield;

import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.Image;
import org.phoenixctms.ctsms.util.JavaScriptCompressor;
import org.phoenixctms.ctsms.util.SelectionMatrix;
import org.phoenixctms.ctsms.vo.FileContentInVO;
import org.phoenixctms.ctsms.vo.FileContentOutVO;
import org.phoenixctms.ctsms.vo.FileJsonVO;
import org.phoenixctms.ctsms.vo.FileOutVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.MimeTypeVO;
import org.phoenixctms.ctsms.web.model.shared.InputValueDrafts;
import org.phoenixctms.ctsms.web.util.DateUtil;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.PrimeFaces;
import org.primefaces.event.CaptureEvent;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.shaded.json.JSONArray;
import org.primefaces.shaded.json.JSONException;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

public abstract class InputModel extends InputFieldOutVOConfigBase {

	private final static String INPUT_FIELD_CREATED_COLOR_STYLECLASS_PREFIX = "ctsms-inputfield-created-color-";
	private final static long MAX_INPUT_FIELD_CREATED_COLORS = 3l; // 16l;
	private final static String CAPTURE_MIME_TYPE = CommonUtil.INPUT_FIELD_PHOTO_MIME_TYPE;
	private final static String CAPTURE_FILE_NAME_EXTENSION = "jpg";
	private final static String IMAGE_MIME_TYPE_PREFIX = "image/";
	private final static String FILE_ICON_STYLECLASS = "ctsms-field-icon ctsms-mimetype-unknown";
	private final static String UNSAVED_TRACKED_STYLECLASS = "ctsms-input-unsaved-tracked";
	private final static String UNSAVED_STYLECLASS = "ctsms-input-unsaved";
	// the unit dropdown next to the input, see INPUT_FIELD_UNIT_WIDGET_VAR_SUFFIX in fieldCalculation.js
	private final static String UNIT_WIDGET_VAR_SUFFIX = "_unit";
	private final static int FILE_IMAGE_PREVIEW_WIDTH = 320;
	private final static int FILE_IMAGE_PREVIEW_HEIGHT = 240;
	private final static String TOOLTIP_LINE_SEPARATOR = "<br/>";
	private final static long FILE_IMAGE_PREVIEW_MAX_PIXELS = 4096L * 4096L;
	private final static Color FILE_IMAGE_PREVIEW_BG_COLOR = Color.WHITE;
	private final static String FILE_IMAGE_PREVIEW_FORMAT = "jpg";
	private final static String FILE_IMAGE_PREVIEW_DATA_URL_PREFIX = "data:image/jpeg;base64,";
	private int rowIndex;
	private String errorMessage;
	protected InputFieldOutVO inputField;
	private SelectionMatrixModel selectionMatrix;
	private InputFieldOutVO selectionMatrixInputField;
	private FileOutVO fileValueVO;
	private String allowTypes;
	private Integer uploadSizeLimit;
	private boolean uploadSizeLimitLoaded;
	private ArrayList<MimeTypeVO> fileValueMimeTypes;
	private Object fileImagePreviewKey;
	private String fileImagePreview;
	private InputValueDrafts drafts;

	protected InputModel() {
		errorMessage = null;
		inputField = null;
		fileValueVO = null;
		allowTypes = null;
	}

	protected void actionPostProcess(Object out) {
		if (out == null) {
		} else if (out instanceof Collection) {
			if (((Collection) out).size() > 0) {
				appendRequestContextCallbackArgs(out);
			}
		} else {
			ArrayList collection = new ArrayList();
			collection.add(out);
			appendRequestContextCallbackArgs(collection);
		}
	}

	protected void appendRequestContextCallbackArgs(Object out) {
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_INPUT_FIELD_VARIABLE_VALUES_BASE64.toString(),
					JsUtil.encodeBase64(JsUtil.inputFieldVariableValueToJson(out), false));
		}
	}

	public abstract void applyPresets();

	protected abstract Object check();

	public final void check(ActionEvent actionEvent) {
		actionPostProcess(check());
	}

	public List<String> completeValue(String query) {
		setTextValue(query);
		Collection<String> values = null;
		if (inputField != null && isAutocomplete()) {
			try {
				values = WebUtil.getServiceLocator().getToolsService().completeInputFieldSelectionSetValueValue(WebUtil.getAuthentication(), query, inputField.getId(), null);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (values != null) {
				try {
					return ((List<String>) values);
				} catch (ClassCastException e) {
				}
			}
		}
		return new ArrayList<String>();
	}

	public abstract boolean getBooleanValue();

	public String getColor(boolean optional) {
		String fieldStyleClass = getFieldStyleClass();
		if (fieldStyleClass != null || (isEditable() && !isDisabled())) {
			if (fieldStyleClass != null) {
				return fieldStyleClass;
			} else {
				if (isCreated()) {
					Color createdColor = Settings.getColor(SettingCodes.INPUT_MODEL_CREATED_COLOR, Bundle.SETTINGS, DefaultSettings.INPUT_MODEL_CREATED_COLOR);
					if (createdColor != null) {
						return WebUtil.colorToStyleClass(createdColor);
					} else {
						return INPUT_FIELD_CREATED_COLOR_STYLECLASS_PREFIX + Math.min(getVersion() == null ? 0l : getVersion(), MAX_INPUT_FIELD_CREATED_COLORS);
					}
				} else {
					if (optional) {
						return "";
					} else {
						return WebUtil.colorToStyleClass(Settings.getColor(SettingCodes.INPUT_MODEL_NEW_COLOR, Bundle.SETTINGS, DefaultSettings.INPUT_MODEL_NEW_COLOR));
					}
				}
			}
		} else {
			return WebUtil.colorToStyleClass(Settings.getColor(SettingCodes.INPUT_MODEL_NOT_EDITABLE_COLOR, Bundle.SETTINGS, DefaultSettings.INPUT_MODEL_NOT_EDITABLE_COLOR));
		}
	}

	public abstract String getComment();

	public abstract Date getDateValue();

	public String getErrorMessage() {
		return errorMessage;
	}

	public String getEventJSCall(String functionName) {
		return getEventJSCall(functionName, getWidgetVar());
	}

	private String getEventJSCall(String functionName, String widgetVar) {
		if (isJsVariable()) {
			StringBuilder sb = new StringBuilder(functionName);
			sb.append("('");
			sb.append(getJsVariableName());
			sb.append("',");
			sb.append(getSeriesIndex());
			sb.append(',');
			sb.append(widgetVar);
			sb.append(",");
			sb.append(WebUtil.quoteJSString(getOutputId(), true));
			sb.append(")");
			return sb.toString();
		}
		return null;
	}

	protected Color getFieldColor() {
		return null;
	}

	/**
	 * @return the style class of a field's own color (e.g. an eCRF field's issue state), or null for the colors of new, saved and not editable fields
	 */
	protected String getFieldStyleClass() {
		Color fieldColor = getFieldColor();
		return fieldColor != null ? WebUtil.colorToStyleClass(fieldColor) : null;
	}

	public abstract Double getFloatValue();

	protected FileContentInVO getFileValue() {
		return null;
	}

	protected void setFileValue(FileContentInVO value) {
	}

	protected Long getFileValueId() {
		return null;
	}

	protected void setFileValueId(Long value) {
	}

	protected FileOutVO loadFileValueVO() throws AuthenticationException, AuthorisationException, ServiceException {
		return null;
	}

	protected FileContentOutVO loadFileValueContent() throws AuthenticationException, AuthorisationException, ServiceException {
		return null;
	}

	private FileOutVO getFileValueVO() {
		Long fileValueId = getFileValueId();
		if (fileValueId == null) {
			fileValueVO = null;
		} else if (fileValueVO == null || fileValueVO.getId() != fileValueId.longValue()) {
			fileValueVO = null;
			try {
				fileValueVO = loadFileValueVO();
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return fileValueVO;
	}

	// a small jpeg data url of an image file value. decoded with bounds, and converted so that no svg or other markup reaches the page:
	public String getFileImagePreview() {
		FileContentInVO fileValue = getFileValue();
		Object key = fileValue != null ? fileValue : getFileValueId();
		if (key == null) {
			fileImagePreviewKey = null;
			fileImagePreview = null;
		} else if (key != fileImagePreviewKey && !key.equals(fileImagePreviewKey)) {
			fileImagePreviewKey = key;
			fileImagePreview = null;
			byte[] data = null;
			try {
				if (fileValue != null) {
					if (fileValue.getMimeType() != null && fileValue.getMimeType().startsWith(IMAGE_MIME_TYPE_PREFIX)) {
						data = fileValue.getDatas();
					}
				} else {
					FileOutVO fileValueVO = getFileValueVO();
					if (fileValueVO != null && fileValueVO.getContentType() != null && fileValueVO.getContentType().getImage()) {
						FileContentOutVO content = loadFileValueContent();
						data = content != null ? content.getDatas() : null;
					}
				}
				if (data != null && data.length > 0) {
					Image image = new Image(data, FILE_IMAGE_PREVIEW_WIDTH, FILE_IMAGE_PREVIEW_HEIGHT, FILE_IMAGE_PREVIEW_MAX_PIXELS, FILE_IMAGE_PREVIEW_BG_COLOR);
					int width = image.getImage().getWidth();
					int height = image.getImage().getHeight();
					float factor = Math.min(1.0f, Math.min((float) FILE_IMAGE_PREVIEW_WIDTH / width, (float) FILE_IMAGE_PREVIEW_HEIGHT / height));
					if (factor < 1.0f) {
						image.scale(Math.max(1, Math.round(width * factor)), Math.max(1, Math.round(height * factor)));
					}
					fileImagePreview = new StringBuilder(FILE_IMAGE_PREVIEW_DATA_URL_PREFIX)
							.append(Base64.getEncoder().encodeToString(image.convert(FILE_IMAGE_PREVIEW_FORMAT))).toString();
				}
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			} catch (Exception e) {
				// no preview for images that cannot be decoded
			}
		}
		return fileImagePreview;
	}

	// the file type icon of the file value, like the file link on the job page:
	public String getFileIconStyleClass() {
		String nodeStyleClass = null;
		FileContentInVO fileValue = getFileValue();
		if (fileValue != null) {
			if (fileValueMimeTypes == null) {
				fileValueMimeTypes = WebUtil.getMimeTypes(FileModule.INPUT_FIELD_VALUE_FILE);
			}
			Iterator<MimeTypeVO> it = fileValueMimeTypes.iterator();
			while (it.hasNext()) {
				MimeTypeVO mimeType = it.next();
				if (mimeType.getMimeType().equals(fileValue.getMimeType())) {
					nodeStyleClass = mimeType.getNodeStyleClass();
					break;
				}
			}
		} else if (getFileValueId() != null) {
			FileOutVO fileValueVO = getFileValueVO();
			if (fileValueVO != null && fileValueVO.getContentType() != null) {
				nodeStyleClass = fileValueVO.getContentType().getNodeStyleClass();
			} else {
				return "";
			}
		} else {
			return "";
		}
		StringBuilder sb = new StringBuilder(FILE_ICON_STYLECLASS);
		if (!CommonUtil.isEmptyString(nodeStyleClass)) {
			sb.append(' ');
			sb.append(nodeStyleClass);
		}
		return sb.toString();
	}

	public boolean isHasFile() {
		return getFileValue() != null || getFileValueId() != null;
	}

	public String getFileDownloadLinkLabel() {
		FileContentInVO fileValue = getFileValue();
		String fileName = null;
		long fileSize = 0l;
		if (fileValue != null) {
			fileName = fileValue.getFileName();
			fileSize = fileValue.getDatas() != null ? fileValue.getDatas().length : 0l;
		} else {
			FileOutVO fileValueVO = getFileValueVO();
			if (fileValueVO != null) {
				fileName = fileValueVO.getFileName();
				fileSize = fileValueVO.getSize();
			}
		}
		if (fileName != null) {
			return Messages.getMessage(MessageCodes.INPUT_FIELD_FILE_LINK_LABEL, fileName, CommonUtil.humanReadableByteCount(fileSize, WebUtil.getDecimalSeparator()));
		}
		return Messages.getString(MessageCodes.NO_FILE_LINK_LABEL);
	}

	public StreamedContent getFileStreamedContent() throws Exception {
		FileContentInVO fileValue = getFileValue();
		if (fileValue != null) {
			return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(fileValue.getDatas())).contentType(fileValue.getMimeType()).name(fileValue.getFileName()).build();
		} else if (getFileValueId() != null) {
			FileContentOutVO content = loadFileValueContent();
			if (content != null) {
				return DefaultStreamedContent.builder().stream(() -> new ByteArrayInputStream(content.getDatas())).contentType(content.getContentType().getMimeType()).name(content.getFileName()).build();
			}
		}
		return null;
	}

	public void handleFileUpload(FileUploadEvent event) {
		UploadedFile uploadedFile = event.getFile();
		Integer uploadSizeLimit = getUploadSizeLimit();
		if (!uploadSizeLimitLoaded) {
			// the limit could not be determined, so do not load the contents into memory:
			setErrorMessage(Messages.getString(MessageCodes.INPUT_FIELD_FILE_SIZE_LIMIT_UNKNOWN));
			return;
		}
		if (uploadSizeLimit != null && uploadedFile.getSize() > uploadSizeLimit) {
			// reject before the contents are loaded into memory:
			setErrorMessage(Messages.getMessage(MessageCodes.INPUT_FIELD_FILE_SIZE_LIMIT_EXCEEDED,
					CommonUtil.humanReadableByteCount(uploadSizeLimit, WebUtil.getDecimalSeparator())));
			return;
		}
		setFileValue(new FileContentInVO(uploadedFile.getFileName(), uploadedFile.getContentType(), uploadedFile.getContent()));
		setErrorMessage(null);
		executeFileOnChange();
	}

	public void onCapture(CaptureEvent captureEvent) {
		setFileValue(new FileContentInVO(Messages.getMessage(MessageCodes.WEBCAM_FILE_NAME, DateUtil.getDigitsOnlyDateTimeFormat().format(new Date()),
				CAPTURE_FILE_NAME_EXTENSION), CAPTURE_MIME_TYPE, captureEvent.getData()));
		setErrorMessage(null);
		executeFileOnChange();
	}

	public void clearFile(ActionEvent actionEvent) {
		setFileValue(null);
		setFileValueId(null);
		executeFileOnChange();
	}

	private void executeFileOnChange() {
		if (isJsVariable()) {
			PrimeFaces requestContext = PrimeFaces.current();
			if (requestContext != null) {
				StringBuilder sb = new StringBuilder("FieldCalculation.fileOnChange('");
				sb.append(getJsVariableName());
				sb.append("',");
				sb.append(getSeriesIndex());
				sb.append(',');
				sb.append(getFileJsonValue());
				sb.append(");");
				requestContext.executeScript(sb.toString());
			}
		}
	}

	// FileJsonVO as JSON (id 0 and image by "image/" prefix for not yet saved uploads)
	private String getFileJsonValue() {
		FileJsonVO fileJsonValue;
		FileContentInVO fileValue = getFileValue();
		if (fileValue != null) {
			fileJsonValue = CommonUtil.fileContentInVOToFileJsonVO(fileValue);
		} else {
			fileJsonValue = CommonUtil.fileOutVOToFileJsonVO(getFileValueVO());
		}
		return fileJsonValue != null ? JsUtil.inputFieldVariableValueToJson(fileJsonValue) : "null";
	}

	public boolean isPhoto() {
		if (inputField != null) {
			return inputField.getPhoto();
		}
		return false;
	}

	public String getAllowTypes() {
		if (allowTypes == null && inputField != null) {
			StringBuilder sb = new StringBuilder();
			HashSet<String> dupeCheck = new HashSet<String>();
			// the allowed file types are not honoured for photo capture fields, which accept any image type instead:
			Iterator<MimeTypeVO> it = (inputField.isPhoto() ? new ArrayList<MimeTypeVO>() : inputField.getAllowedMimeTypes()).iterator();
			while (it.hasNext()) {
				String fileNameExtensions = it.next().getFileNameExtensions();
				if (!CommonUtil.isEmptyString(fileNameExtensions) && dupeCheck.add(fileNameExtensions)) {
					if (sb.length() > 0) {
						sb.append(CommonUtil.FILE_EXTENSION_REGEXP_MODE ? "|" : ";");
					}
					sb.append(CommonUtil.FILE_EXTENSION_REGEXP_MODE ? "(" + fileNameExtensions + ")" : fileNameExtensions);
				}
			}
			if (sb.length() > 0) {
				allowTypes = CommonUtil.FILE_EXTENSION_REGEXP_MODE ? "/(\\.|\\/)(" + sb.toString() + ")$/i" : sb.toString();
			} else {
				allowTypes = WebUtil.getAllowedFileExtensionsPattern(FileModule.INPUT_FIELD_VALUE_FILE, inputField.isPhoto() ? true : null);
			}
		}
		return allowTypes;
	}

	public Integer getUploadSizeLimit() {
		if (!uploadSizeLimitLoaded) {
			try {
				uploadSizeLimit = WebUtil.getServiceLocator().getToolsService().getInputFieldValueFileUploadSizeLimit();
				uploadSizeLimitLoaded = true;
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return uploadSizeLimit;
	}

	public int getHeight() {
		if (inputField != null) {
			Long height = inputField.getHeight();
			if (height != null) {
				return CommonUtil.safeLongToInt(height);
			}
		}
		return 0;
	}

	public List<String> getInkRegions() throws UnsupportedEncodingException {
		if (inputField != null) {
			Collection<InputFieldSelectionSetValueOutVO> selectionSetValueVOs = inputField.getSelectionSetValues();
			ArrayList<String> inkRegions = new ArrayList<String>(selectionSetValueVOs.size());
			Iterator<InputFieldSelectionSetValueOutVO> it = selectionSetValueVOs.iterator();
			while (it.hasNext()) {
				inkRegions.add(CommonUtil.inkValueToString(it.next().getInkRegions()));
			}
			return inkRegions;
		}
		return new ArrayList<String>();
	}

	protected abstract String getInkValue() throws UnsupportedEncodingException;

	public String getInkValueWithSelections() throws JSONException, UnsupportedEncodingException {
		JSONArray inkValueJson;
		String inkValue = getInkValue();
		if (inkValue != null && inkValue.length() > 0) {
			inkValueJson = new JSONArray(inkValue);
		} else {
			inkValueJson = new JSONArray();
		}
		StringBuilder selectionSetValueIds = new StringBuilder();
		HashMap<String, String> selectionSetValueIdToStrokesIdMap = getSelectionSetValueIdToStrokesIdMap();
		Iterator<String> it = getSelectionValueIds().iterator();
		while (it.hasNext()) {
			if (selectionSetValueIds.length() > 0) {
				selectionSetValueIds.append(WebUtil.ID_SEPARATOR_STRING);
			}
			String selectionSetValueId = it.next();
			if (selectionSetValueIdToStrokesIdMap.containsKey(selectionSetValueId)) {
				selectionSetValueIds.append(selectionSetValueIdToStrokesIdMap.get(selectionSetValueId));
			}
		}
		inkValueJson.put(selectionSetValueIds.toString());
		StringWriter output = new StringWriter();
		inkValueJson.write(output);
		return output.toString();
	}

	@Override
	public InputFieldOutVO getInputField() {
		return inputField;
	}

	public abstract String getJsOutputExpression();

	public abstract String getJsValueExpression();

	public abstract String getJsVariableName();

	protected abstract String getInputTitle();

	public final String getLabel() {
		String title = getInputTitle();
		if (CommonUtil.isEmptyString(title)) {
			title = super.getFieldTitle();
		}
		// the title is optional: no "null" label
		return title == null ? "" : title;
	}

	protected abstract String getInputExternalId();

	public String getName() {
		String externalId = getInputExternalId();
		if (CommonUtil.isEmptyString(externalId)) {
			return super.getName();
		} else {
			return externalId;
		}
	}

	public abstract Long getLongValue();

	public abstract String getModifiedAnnotation();

	public abstract String getOutputId();

	public abstract String getReasonForChange();

	public final String getRequiredMessage() {
		if (inputField != null) {
			if (!this.isOptional()) {
				return Messages.getMessage(MessageCodes.INPUT_FIELD_REQUIRED_MESSAGE, inputField.getName());
			}
		}
		return null;
	}

	public int getRowIndex() {
		return rowIndex;
	}

	private final HashMap<String, String> getSelectionSetValueIdToStrokesIdMap() {
		if (inputField != null) {
			Collection<InputFieldSelectionSetValueOutVO> selectionSetValueVOs = inputField.getSelectionSetValues();
			HashMap<String, String> selectionSetValueIdToStrokesIdMap = new HashMap<String, String>(selectionSetValueVOs.size());
			Iterator<InputFieldSelectionSetValueOutVO> it = selectionSetValueVOs.iterator();
			while (it.hasNext()) {
				InputFieldSelectionSetValueOutVO selectionSetValueVO = it.next();
				selectionSetValueIdToStrokesIdMap.put(Long.toString(selectionSetValueVO.getId()), selectionSetValueVO.getStrokesId());
			}
			return selectionSetValueIdToStrokesIdMap;
		}
		return new HashMap<String, String>();
	}

	public final SelectionMatrixModel getSelectionMatrix() {
		if (selectionMatrix == null || selectionMatrixInputField != inputField) {
			selectionMatrixInputField = inputField;
			selectionMatrix = new SelectionMatrixModel(this, new SelectionMatrix(inputField != null ? inputField.getSelectionSetValues() : null),
					isSelectMatrixTransposed());
		}
		return selectionMatrix;
	}

	public final ArrayList<SelectItem> getSelectionSetValues() {
		if (inputField != null) {
			Collection<InputFieldSelectionSetValueOutVO> selectionSetValueVOs = inputField.getSelectionSetValues();
			ArrayList<SelectItem> selectionSetValues = new ArrayList<SelectItem>(selectionSetValueVOs.size());
			Iterator<InputFieldSelectionSetValueOutVO> it = selectionSetValueVOs.iterator();
			while (it.hasNext()) {
				InputFieldSelectionSetValueOutVO selectionSetValueVO = it.next();
				selectionSetValues.add(new SelectItem(Long.toString(selectionSetValueVO.getId()), selectionSetValueVO.getName()));
			}
			return selectionSetValues;
		}
		return new ArrayList<SelectItem>();
	}

	private final HashMap<String, String> getSelectionSetValueStrokesIdToIdMap() {
		if (inputField != null) {
			Collection<InputFieldSelectionSetValueOutVO> selectionSetValueVOs = inputField.getSelectionSetValues();
			HashMap<String, String> selectionSetValueStrokesIdToIdMap = new HashMap<String, String>(selectionSetValueVOs.size());
			Iterator<InputFieldSelectionSetValueOutVO> it = selectionSetValueVOs.iterator();
			while (it.hasNext()) {
				InputFieldSelectionSetValueOutVO selectionSetValueVO = it.next();
				selectionSetValueStrokesIdToIdMap.put(selectionSetValueVO.getStrokesId(), Long.toString(selectionSetValueVO.getId()));
			}
			return selectionSetValueStrokesIdToIdMap;
		}
		return new HashMap<String, String>();
	}

	public abstract Long getSelectionValueId();

	public abstract List<String> getSelectionValueIds();

	public abstract Long getSeriesIndex();

	public abstract String getStatusComment();

	public abstract String getTextValue();

	public abstract Date getTimestampValue();

	public abstract Date getTimeValue();

	@Override
	public final String getTitle() {
		String title = getLabel();
		if (isOptional()) {
			return Messages.getMessage(MessageCodes.OPTIONAL_INPUT_FIELD_TITLE, title);
		} else {
			return Messages.getMessage(MessageCodes.REQUIRED_INPUT_FIELD_TITLE, title);
		}
	}

	private Collection<LightInputFieldUnitOutVO> getInputFieldUnits() {
		return inputField != null && isUnits() ? inputField.getUnits() : Collections.<LightInputFieldUnitOutVO> emptyList();
	}

	protected final Long getPresetUnitId() {
		LightInputFieldUnitOutVO unit = CommonUtil.getInputFieldPresetUnit(inputField);
		return unit != null ? unit.getId() : null;
	}

	public abstract Long getUnitId();

	public abstract void setUnitId(Long value);

	/**
	 * A single unit is shown as text next to the input.
	 */
	public final String getUnitName() {
		Collection<LightInputFieldUnitOutVO> units = getInputFieldUnits();
		return units.size() == 1 ? units.iterator().next().getName() : null;
	}

	public final boolean isUnitLabel() {
		return getInputFieldUnits().size() == 1;
	}

	public final boolean isUnitDropdown() {
		return getInputFieldUnits().size() > 1;
	}

	public final ArrayList<SelectItem> getUnitItems() {
		Collection<LightInputFieldUnitOutVO> units = getInputFieldUnits();
		ArrayList<SelectItem> result = new ArrayList<SelectItem>(units.size());
		Iterator<LightInputFieldUnitOutVO> it = units.iterator();
		while (it.hasNext()) {
			LightInputFieldUnitOutVO unit = it.next();
			result.add(new SelectItem(Long.toString(unit.getId()), unit.getName()));
		}
		return result;
	}

	public final String getUnitWidgetVar() {
		String widgetVar = getWidgetVar();
		return CommonUtil.isEmptyString(widgetVar) ? "" : widgetVar + UNIT_WIDGET_VAR_SUFFIX;
	}

	public final String getUnitEventJSCall() {
		return getEventJSCall("FieldCalculation.unitOnChange", getUnitWidgetVar());
	}

	/**
	 * The number of decimals and the validation messages of the units, below the text of the input field itself.
	 */
	public final String getTooltip() {
		StringBuilder tooltip = new StringBuilder(getInputFieldTooltip());
		if (inputField != null) {
			if (isFloat() && inputField.getFloatPrecision() != null) {
				tooltip.append(TOOLTIP_LINE_SEPARATOR);
				tooltip.append(Messages.getMessage(MessageCodes.INPUT_FIELD_TOOLTIP_FLOAT_PRECISION, Integer.toString(inputField.getFloatPrecision())));
			}
			Iterator<LightInputFieldUnitOutVO> it = getInputFieldUnits().iterator();
			while (it.hasNext()) {
				LightInputFieldUnitOutVO unit = it.next();
				if (!CommonUtil.isEmptyString(unit.getValidationErrorMsg())) {
					tooltip.append(TOOLTIP_LINE_SEPARATOR);
					tooltip.append(Messages.getMessage(MessageCodes.INPUT_FIELD_TOOLTIP_UNIT, WebUtil.escapeHtml(unit.getName()), unit.getValidationErrorMsg()));
				}
			}
		}
		return tooltip.toString();
	}

	private String getInputFieldTooltip() {
		if (inputField != null) {
			String validationErrorMsg = inputField.getValidationErrorMsg();
			String fieldTypeName;
			if (isTimestamp()) {
				if (inputField.getUserTimeZone()) {
					fieldTypeName = Messages.getMessage(MessageCodes.INPUT_FIELD_TOOLTIP_FIELDTYPE_USER_TIMEZONE, inputField.getFieldType().getName(),
							CommonUtil.timeZoneToDisplayString(WebUtil.getTimeZone(), WebUtil.getLocale()));
				} else {
					fieldTypeName = Messages.getMessage(MessageCodes.INPUT_FIELD_TOOLTIP_FIELDTYPE_SYSTEM_TIMEZONE, inputField.getFieldType().getName(),
							CommonUtil.timeZoneToDisplayString(WebUtil.getDefaultTimeZone(), WebUtil.getLocale()));
				}
			} else {
				fieldTypeName = Messages.getMessage(MessageCodes.INPUT_FIELD_TOOLTIP_FIELDTYPE, inputField.getFieldType().getName());
			}
			if (this.isOptional()) {
				if (validationErrorMsg != null && validationErrorMsg.length() > 0) {
					return Messages.getMessage(MessageCodes.INPUT_FIELD_OPTIONAL_VALIDATION_TOOLTIP, fieldTypeName, validationErrorMsg);
				} else {
					return Messages.getMessage(MessageCodes.INPUT_FIELD_OPTIONAL_NO_VALIDATION_TOOLTIP, fieldTypeName);
				}
			} else {
				if (validationErrorMsg != null && validationErrorMsg.length() > 0) {
					return Messages.getMessage(MessageCodes.INPUT_FIELD_REQUIRED_VALIDATION_TOOLTIP, fieldTypeName, validationErrorMsg);
				} else {
					return Messages.getMessage(MessageCodes.INPUT_FIELD_REQUIRED_NO_VALIDATION_TOOLTIP, fieldTypeName);
				}
			}
		}
		return "";
	}
	//public abstract String getUniqueName();

	public abstract String getValueString();

	protected abstract Long getVersion();

	public abstract String getWidgetVar();

	public int getWidth() {
		if (inputField != null) {
			Long width = inputField.getWidth();
			if (width != null) {
				return CommonUtil.safeLongToInt(width);
			}
		}
		return 0;
	}

	public abstract boolean isAuditTrail();

	public abstract boolean isBooleanValue();

	public abstract boolean isCollapsed();

	public final boolean isCommentEmpty() {
		return CommonUtil.isEmptyString(getComment());
	}

	public abstract boolean isCreated();

	public boolean isDeferredDelete() {
		if (inputField != null) {
			return inputField.getDeferredDelete();
		}
		return false;
	}

	public abstract boolean isDisabled();

	public abstract boolean isDummy();

	public boolean isEditable() {
		return !isDisabled();
	}

	/**
	 * @return the value VO compared with its saved value to mark unsaved fields
	 */
	protected Object getDraftValue() {
		return null;
	}

	public void setDrafts(InputValueDrafts drafts) {
		this.drafts = drafts;
	}

	protected void setSavedValue(Object savedValue) {
		if (drafts != null) {
			drafts.setSavedValue(savedValue);
		}
	}

	public boolean isUnsaved() {
		return drafts != null && drafts.isUnsaved(getDraftValue());
	}

	public String getUnsavedStyleClass() {
		if (drafts == null || isDisabled()) {
			return "";
		}
		return isUnsaved() ? UNSAVED_TRACKED_STYLECLASS + " " + UNSAVED_STYLECLASS : UNSAVED_TRACKED_STYLECLASS;
	}

	public boolean isError() {
		if (errorMessage != null && errorMessage.length() > 0) {
			return true;
		}
		return false;
	}

	// the image of a sketch is its drawing canvas, of all other field types a display-only illustration
	public final boolean isIllustration() {
		return inputField != null && inputField.getHasImage() && !isSketch();
	}

	public final boolean isTopCommentEmpty() {
		return CommonUtil.isEmptyString(getTopComment());
	}

	public final boolean isBottomCommentEmpty() {
		return CommonUtil.isEmptyString(getBottomComment());
	}

	public final boolean isHasOutput() {
		return !CommonUtil.isEmptyString(getJsVariableName());
	}

	public final boolean isJsValueExpressionEmpty() {
		return JavaScriptCompressor.isEffectivelyEmpty(getJsValueExpression());
	}

	public abstract boolean isJsVariable();

	public abstract boolean isOptional();

	public abstract boolean isReasonForChangeRequired();

	public abstract boolean isSeries();

	public abstract boolean isShowToolbar();

	public final boolean isShowTooltip() {
		return !isCheckBox();
	}

	public final boolean isStatusCommentEmpty() {
		return CommonUtil.isEmptyString(getStatusComment());
	}

	protected abstract Object load();

	public final void load(ActionEvent actionEvent) {
		actionPostProcess(load());
	}

	protected abstract Object reset();

	public final void reset(ActionEvent actionEvent) {
		actionPostProcess(reset());
	}

	public abstract void setBooleanValue(boolean value);

	public abstract void setDateValue(Date value);

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	protected void setErrorMessageFromServiceException(Object data, String exceptionMessage) {
		HashMap<Long, String> errorMessagesMap;
		try {
			errorMessagesMap = (HashMap<Long, String>) data;
		} catch (ClassCastException e) {
			errorMessagesMap = null;
		}
		if (errorMessagesMap != null && errorMessagesMap.size() > 0) {
			String errorMessage = errorMessagesMap.values().iterator().next();
			setErrorMessage(errorMessage != null && errorMessage.length() > 0 ? errorMessage : exceptionMessage);
		} else {
			setErrorMessage(exceptionMessage); // refused for another reason than the value
		}
	}

	protected void setField(InputFieldOutVO inputField) {
		this.inputField = inputField;
		allowTypes = null;
	}

	public abstract void setFloatValue(Double value);

	protected abstract void setInkValue(String value) throws UnsupportedEncodingException;

	public void setInkValueWithSelections(String value) throws JSONException, UnsupportedEncodingException {
		if (value != null && value.length() > 0) {
			JSONArray inkValueJson = new JSONArray(value);
			if (inkValueJson.length() > 0) {
				String strokesIdsString;
				try {
					inkValueJson.getJSONObject(inkValueJson.length() - 1);
					strokesIdsString = null;
				} catch (JSONException e) {
					strokesIdsString = inkValueJson.getString(inkValueJson.length() - 1);
					inkValueJson.remove(inkValueJson.length() - 1);
				}
				StringWriter inkValue = new StringWriter();
				inkValueJson.write(inkValue);
				// an untouched empty sketch stays without value ("[]" would be an unsaved change):
				setInkValue(inkValueJson.length() == 0 && CommonUtil.isEmptyString(getInkValue()) ? null : inkValue.toString());
				ArrayList<String> selectionSetValueIds = new ArrayList<String>();
				HashMap<String, String> selectionSetValueStrokesIdToIdMap = getSelectionSetValueStrokesIdToIdMap();
				if (strokesIdsString != null && strokesIdsString.length() > 0) {
					String[] strokesIds = WebUtil.ID_SEPARATOR_REGEXP.split(strokesIdsString, -1);
					for (int i = 0; i < strokesIds.length; i++) {
						if (strokesIds[i].length() > 0 && selectionSetValueStrokesIdToIdMap.containsKey(strokesIds[i])) {
							selectionSetValueIds.add(selectionSetValueStrokesIdToIdMap.get(strokesIds[i]));
						}
					}
				}
				setSelectionValueIds(selectionSetValueIds);
				return;
			}
		}
		setInkValue(null);
		setSelectionValueIds(null);
	}

	public abstract void setLongValue(Long value);

	public abstract void setReasonForChange(String reasonForChange);

	public void setRowIndex(int rowIndex) {
		this.rowIndex = rowIndex;
	}

	public abstract void setSelectionValueId(Long value);

	public abstract void setSelectionValueIds(List<String> value);

	public abstract void setTextValue(String value);

	public abstract void setTimestampValue(Date value);

	public abstract void setTimeValue(Date value);

	protected abstract Object update();

	public final void update(ActionEvent actionEvent) {
		actionPostProcess(update());
	}

	protected abstract Object forceUpdate();

	public final void forceUpdate(ActionEvent actionEvent) {
		actionPostProcess(forceUpdate());
	}
}
