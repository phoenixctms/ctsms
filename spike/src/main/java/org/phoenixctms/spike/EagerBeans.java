package org.phoenixctms.spike;

import jakarta.faces.context.FacesContext;
import jakarta.faces.event.SystemEvent;
import jakarta.faces.event.SystemEventListener;

/** SPIKE: replacement of @ManagedBean(eager = true). */
public class EagerBeans implements SystemEventListener {

	@Override
	public void processEvent(SystemEvent event) {
		FacesContext context = FacesContext.getCurrentInstance();
		context.getApplication().evaluateExpressionGet(context, "#{applicationScopeBean.metaDescription}", Object.class);
	}

	@Override
	public boolean isListenerForSource(Object source) {
		return true;
	}
}
