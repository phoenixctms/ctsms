package org.primefaces.context;

import org.primefaces.PrimeFaces;

/** SPIKE: the API of PrimeFaces 3 on the one of 17. */
public class RequestContext {

	private final static RequestContext INSTANCE = new RequestContext();

	public static RequestContext getCurrentInstance() {
		return jakarta.faces.context.FacesContext.getCurrentInstance() != null ? INSTANCE : null;
	}

	public void addCallbackParam(String name, Object value) {
		PrimeFaces.current().ajax().addCallbackParam(name, value);
	}

	public void execute(String script) {
		PrimeFaces.current().executeScript(script);
	}

	public void update(String id) {
		PrimeFaces.current().ajax().update(id);
	}
}
