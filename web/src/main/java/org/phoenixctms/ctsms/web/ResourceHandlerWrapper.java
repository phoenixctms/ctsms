package org.phoenixctms.ctsms.web;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Map;

import javax.el.ELContext;
import javax.el.ValueExpression;
import javax.faces.application.ResourceHandler;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

import org.primefaces.application.PrimeResourceHandler;
import org.primefaces.model.StreamedContent;
import org.primefaces.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ResourceHandlerWrapper extends PrimeResourceHandler {

	private final static Logger logger = LoggerFactory.getLogger(ResourceHandlerWrapper.class);
	private static final HashSet<String> ALLOWED_EXPRESSIONS = new HashSet<String>();
	static {
		ALLOWED_EXPRESSIONS.add("#{sessionScopeBean.getImage()}");
	}

	public ResourceHandlerWrapper(ResourceHandler wrapped) {
		super(wrapped);
	}

	@Override
	public void handleResourceRequest(FacesContext context) throws IOException {
		Map<String, String> params = context.getExternalContext().getRequestParameterMap();
		String library = params.get("ln");
		String dynamicContentId = params.get(Constants.DYNAMIC_CONTENT_PARAM);
		if (dynamicContentId != null && library != null && library.equals("primefaces")) {
			Map<String, Object> session = context.getExternalContext().getSessionMap();
			try {
				String dynamicContentEL = (String) session.get(dynamicContentId);
				if (dynamicContentEL == null) {
					// the address was requested before (each one serves once) or belongs to another session:
					((HttpServletResponse) context.getExternalContext().getResponse()).setStatus(HttpServletResponse.SC_NOT_FOUND);
					context.responseComplete();
					return;
				}
				if (!ALLOWED_EXPRESSIONS.contains(dynamicContentEL)) {
					throw new Exception("prevented EL " + dynamicContentEL);
				}
				ELContext elContext = context.getELContext();
				ValueExpression ve = context.getApplication().getExpressionFactory().createValueExpression(context.getELContext(), dynamicContentEL, StreamedContent.class);
				StreamedContent content = (StreamedContent) ve.getValue(elContext);
				HttpServletResponse response = (HttpServletResponse) context.getExternalContext().getResponse();
				InputStream inputStream = content != null ? content.getStream() : null;
				if (inputStream == null) {
					// no (longer an) image for the request, e.g. a preview that was replaced meanwhile:
					response.setStatus(HttpServletResponse.SC_NOT_FOUND);
					context.responseComplete();
					return;
				}
				response.setContentType(content.getContentType());
				byte[] buffer = new byte[2048];
				int length;
				while ((length = (inputStream.read(buffer))) >= 0) {
					response.getOutputStream().write(buffer, 0, length);
				}
				response.setStatus(200);
				response.getOutputStream().flush();
				context.responseComplete();
			} catch (Exception e) {
				logger.error("error in streaming dynamic resource: {}", e.getMessage());
			} finally {
				session.remove(dynamicContentId);
			}
		} else {
			super.handleResourceRequest(context);
		}
	}
}
