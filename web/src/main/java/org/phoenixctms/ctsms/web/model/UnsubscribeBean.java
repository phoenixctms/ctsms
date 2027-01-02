package org.phoenixctms.ctsms.web.model;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpServletRequest;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

@Named
@RequestScoped
public class UnsubscribeBean {

	private String beacon;
	private Throwable ex;

	public UnsubscribeBean() {
	}

	public String getBeacon() {
		return beacon;
	}

	public String getExceptionMessage() {
		return ex != null ? ex.getLocalizedMessage() : "";
	}

	@PostConstruct
	private void init() {
		beacon = WebUtil.getParamValue(GetParamNames.BEACON);
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
		if (!WebUtil.isTrustedReferer(request)) {
			try {
				WebUtil.getServiceLocator().getToolsService().unsubscribeProbandEmail(beacon);
			} catch (AuthorisationException | ServiceException | IllegalArgumentException | AuthenticationException e) {
				ex = e;
			}
		} else {
			ex = new Exception(Messages.getMessage(MessageCodes.REQUEST_FROM_TRUSTED_REFERER));
		}
	}
}
