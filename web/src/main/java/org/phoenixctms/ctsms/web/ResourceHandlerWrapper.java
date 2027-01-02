package org.phoenixctms.ctsms.web;

import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.regex.Pattern;

import jakarta.faces.application.Resource;
import jakarta.faces.application.ResourceHandler;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpServletResponse;

import org.primefaces.application.resource.PrimeResourceHandler;
import org.primefaces.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ResourceHandlerWrapper extends PrimeResourceHandler {

	private final static Logger logger = LoggerFactory.getLogger(ResourceHandlerWrapper.class);
	private final static Pattern LOCALE_RESOURCE_REGEXP = Pattern.compile("^locales/locale-[a-z]+\\.js$");
	private final static String DEFAULT_LOCALE_RESOURCE = "locales/locale-en.js";
	private static final HashSet<String> ALLOWED_EXPRESSIONS = new HashSet<String>();
	static {
		ALLOWED_EXPRESSIONS.add("#{sessionScopeBean.getImage()}");
	}

	public ResourceHandlerWrapper(ResourceHandler wrapped) {
		super(wrapped);
	}

	/**
	 * PrimeFaces has no texts for some of our languages. Those without a file in resources/primefaces/locales either get the English ones.
	 */
	@Override
	public Resource createResource(String resourceName, String libraryName) {
		Resource resource = super.createResource(resourceName, libraryName);
		if (resource == null && Constants.LIBRARY.equals(libraryName) && LOCALE_RESOURCE_REGEXP.matcher(resourceName).find()) {
			return super.createResource(DEFAULT_LOCALE_RESOURCE, libraryName);
		}
		return resource;
	}

	/**
	 * PrimeFaces evaluates the expression it stored in the session when it rendered the address. Only the known ones are served.
	 */
	@Override
	public void handleResourceRequest(FacesContext context) throws IOException {
		String dynamicContentId = context.getExternalContext().getRequestParameterMap().get(Constants.DYNAMIC_CONTENT_PARAM);
		if (dynamicContentId != null) {
			Map<String, String> dynamicResources = (Map<String, String>) context.getExternalContext().getSessionMap().get(Constants.DYNAMIC_RESOURCES_MAPPING);
			String dynamicContentEL = dynamicResources != null ? dynamicResources.get(dynamicContentId) : null;
			if (!ALLOWED_EXPRESSIONS.contains(dynamicContentEL)) {
				if (dynamicContentEL != null) {
					logger.error("error in streaming dynamic resource: prevented EL {}", dynamicContentEL);
				}
				// unknown, or the address belongs to another session:
				context.getExternalContext().setResponseStatus(HttpServletResponse.SC_NOT_FOUND);
				context.responseComplete();
				return;
			}
		}
		super.handleResourceRequest(context);
	}
}
