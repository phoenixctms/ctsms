package org.phoenixctms.ctsms.web;

import java.io.IOException;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;

import org.phoenixctms.ctsms.web.model.SessionScopeBean;
import org.phoenixctms.ctsms.web.util.WebUtil;

import com.sun.faces.renderkit.html_basic.FormRenderer;

/**
 * Every form gets the CSRF token of the session as hidden field (see CsrfFilter). It covers the submits that send no
 * request header: non-ajax submits and file uploads.
 */
public class CsrfFormRenderer extends FormRenderer {

	@Override
	public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
		if (component.isRendered()) {
			// by expression: it creates the bean of a new session
			SessionScopeBean sessionScopeBean = context.getApplication().evaluateExpressionGet(context, "#{sessionScopeBean}", SessionScopeBean.class);
			ResponseWriter writer = context.getResponseWriter();
			writer.startElement("input", component);
			writer.writeAttribute("type", "hidden", null);
			writer.writeAttribute("name", WebUtil.CSRF_TOKEN_PARAM_NAME, null);
			writer.writeAttribute("value", sessionScopeBean.getCsrfToken(), null);
			writer.writeAttribute("autocomplete", "off", null);
			writer.endElement("input");
		}
		super.encodeEnd(context, component);
	}
}
