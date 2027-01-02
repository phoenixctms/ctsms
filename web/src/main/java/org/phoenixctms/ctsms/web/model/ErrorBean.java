package org.phoenixctms.ctsms.web.model;

import java.util.Map;

import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.RequestScoped;
import jakarta.faces.context.FacesContext;

@Named
@RequestScoped
public class ErrorBean {

	public ErrorBean() {
	}

	public String getExceptionMessage() {
		// Get the current JSF context
		FacesContext context = FacesContext.getCurrentInstance();
		Map requestMap = context.getExternalContext().getRequestMap();
		// Fetch the exception
		Throwable ex = (Throwable) requestMap.get("jakarta.servlet.error.exception");
		return ex != null ? ex.getLocalizedMessage() : "";
	}
}
