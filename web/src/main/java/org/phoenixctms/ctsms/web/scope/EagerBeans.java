package org.phoenixctms.ctsms.web.scope;

import jakarta.faces.context.FacesContext;
import jakarta.faces.event.SystemEvent;
import jakarta.faces.event.SystemEventListener;

/**
 * Creates the application scoped beans that are needed from the start of the application on.
 */
public class EagerBeans implements SystemEventListener {

	private static final String[] BEAN_NAMES = { "applicationScopeBean" };

	@Override
	public void processEvent(SystemEvent event) {
		FacesContext context = FacesContext.getCurrentInstance();
		for (String beanName : BEAN_NAMES) {
			context.getApplication().evaluateExpressionGet(context, "#{" + beanName + "}", Object.class);
		}
	}

	@Override
	public boolean isListenerForSource(Object source) {
		return true;
	}
}
