package org.phoenixctms.ctsms.web.component.photocam;

import java.io.IOException;
import java.util.Base64;
import java.util.Map;

import jakarta.faces.application.ResourceDependencies;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.event.PhaseId;
import jakarta.faces.render.FacesRenderer;

import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.primefaces.event.CaptureEvent;
import org.primefaces.renderkit.CoreRenderer;
import org.primefaces.expression.SearchExpressionUtils;
import org.primefaces.util.ComponentScriptBuilder;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

@ResourceDependencies({
		@ResourceDependency(library = "primefaces", name = "components.css"),
		@ResourceDependency(library = "css", name = "photoCam.min.css"),
		@ResourceDependency(library = "primefaces", name = "jquery/jquery.js"),
		@ResourceDependency(library = "primefaces", name = "core.js"),
		@ResourceDependency(library = "primefaces", name = "components.js"),
		@ResourceDependency(library = "js", name = "photoCam.min.js")
})
@FacesRenderer(componentFamily = "jakarta.faces.Input", rendererType = "ctsms.PhotoCam")
public class PhotoCamRenderer extends CoreRenderer<PhotoCam> {

	private final static String DATA_URL_PREFIX = "data:image/jpeg;base64,";

	private static String getDataParameterName(PhotoCam cam, FacesContext context) {
		return cam.getClientId(context) + "_data";
	}

	private static void addMessage(JsonObject messages, String name, String messageCode) {
		messages.addProperty(name, Messages.getString(messageCode));
	}

	@Override
	public void decode(FacesContext context, PhotoCam cam) {
		Map<String, String> params = context.getExternalContext().getRequestParameterMap();
		String dataUrl = params.get(getDataParameterName(cam, context));
		if (dataUrl != null && dataUrl.startsWith(DATA_URL_PREFIX)) {
			String image = dataUrl.substring(DATA_URL_PREFIX.length());
			byte[] data;
			try {
				data = Base64.getMimeDecoder().decode(image);
			} catch (IllegalArgumentException e) {
				return;
			}
			if (data != null && data.length > 0) {
				CaptureEvent event = new CaptureEvent(cam, data, image);
				event.setPhaseId(PhaseId.INVOKE_APPLICATION);
				cam.queueEvent(event);
			}
		}
	}

	@Override
	public void encodeEnd(FacesContext context, PhotoCam cam) throws IOException {
		encodeMarkup(context, cam);
		encodeScript(context, cam);
	}

	protected void encodeMarkup(FacesContext context, PhotoCam cam) throws IOException {
		ResponseWriter writer = context.getResponseWriter();
		String clientId = cam.getClientId(context);
		String styleClass = cam.getStyleClass();
		styleClass = styleClass == null ? PhotoCam.CONTAINER_CLASS : PhotoCam.CONTAINER_CLASS + " " + styleClass;
		writer.startElement("div", cam);
		writer.writeAttribute("id", clientId, "id");
		writer.writeAttribute("class", styleClass, "styleClass");
		String style = cam.isAutoStart() ? cam.getStyle() : "display:none;" + (cam.getStyle() != null ? cam.getStyle() : "");
		if (style != null) {
			writer.writeAttribute("style", style, "style");
		}
		writer.startElement("div", null);
		writer.writeAttribute("class", "ctsms-photocam-viewport", null);
		writer.writeAttribute("style", "max-width:" + cam.getDisplayWidth() + "px;aspect-ratio:" + cam.getWidth() + " / " + cam.getHeight() + ";", null);
		writer.startElement("video", null);
		writer.writeAttribute("id", clientId + "_video", null);
		writer.writeAttribute("class", "ctsms-photocam-video", null);
		writer.writeAttribute("autoplay", "autoplay", null);
		writer.writeAttribute("playsinline", "playsinline", null);
		writer.writeAttribute("muted", "muted", null);
		writer.endElement("video");
		writer.startElement("span", null);
		writer.writeAttribute("id", clientId + "_status", null);
		writer.writeAttribute("class", "ctsms-photocam-status", null);
		writer.writeAttribute("style", "display:none", null);
		writer.endElement("span");
		writer.endElement("div");
		writer.startElement("select", null);
		writer.writeAttribute("id", clientId + "_devices", null);
		writer.writeAttribute("class", "ctsms-photocam-devices", null);
		writer.writeAttribute("style", "display:none", null);
		writer.endElement("select");
		writer.endElement("div");
	}

	protected void encodeScript(FacesContext context, PhotoCam cam) throws IOException {
		ComponentScriptBuilder script = getComponentScriptBuilder(context).init("PhotoCam", cam)
				.attr("dataParam", getDataParameterName(cam, context))
				.attr("width", cam.getWidth())
				.attr("height", cam.getHeight())
				.attr("autoStart", cam.isAutoStart());
		if (cam.getUpdate() != null) {
			script.attr("update", SearchExpressionUtils.resolveClientIdsForClientSide(context, cam, cam.getUpdate()));
		}
		if (cam.getProcess() != null) {
			script.attr("process", SearchExpressionUtils.resolveClientIdsForClientSide(context, cam, cam.getProcess()));
		}
		JsonObject messages = new JsonObject();
		addMessage(messages, "notSupported", MessageCodes.PHOTO_CAM_NOT_SUPPORTED);
		addMessage(messages, "insecureContext", MessageCodes.PHOTO_CAM_INSECURE_CONTEXT);
		addMessage(messages, "permissionDenied", MessageCodes.PHOTO_CAM_PERMISSION_DENIED);
		addMessage(messages, "noDevice", MessageCodes.PHOTO_CAM_NO_DEVICE);
		addMessage(messages, "notReadable", MessageCodes.PHOTO_CAM_NOT_READABLE);
		addMessage(messages, "notReady", MessageCodes.PHOTO_CAM_NOT_READY);
		addMessage(messages, "error", MessageCodes.PHOTO_CAM_ERROR);
		addMessage(messages, "device", MessageCodes.PHOTO_CAM_DEVICE_LABEL);
		// Gson escapes the characters with a meaning in HTML
		script.nativeAttr("msgs", new Gson().toJson(messages)).finish();
	}
}
