package org.phoenixctms.ctsms.web;

import java.io.IOException;
import java.util.Iterator;

import jakarta.el.ELException;
import jakarta.faces.FacesException;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.application.ViewExpiredException;
import jakarta.faces.context.ExceptionHandlerWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ExceptionQueuedEvent;
import jakarta.faces.event.ExceptionQueuedEventContext;
import jakarta.servlet.http.HttpServletRequest;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.web.model.SessionScopeBean;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.Urls;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExceptionHandler extends ExceptionHandlerWrapper {

	private final static Logger logger = LoggerFactory.getLogger(ExceptionHandler.class);
	private jakarta.faces.context.ExceptionHandler wrapped;

	public ExceptionHandler(jakarta.faces.context.ExceptionHandler wrapped) {
		this.wrapped = wrapped;
	}

	@Override
	public jakarta.faces.context.ExceptionHandler getWrapped() {
		return this.wrapped;
	}

	@Override
	public void handle() throws FacesException {
		Iterator<ExceptionQueuedEvent> it = getUnhandledExceptionQueuedEvents().iterator();
		ExceptionQueuedEventContext viewExpiredExceptionEventContext = null;
		ExceptionQueuedEventContext authenticationExceptionEventContext = null;
		while (it.hasNext()) {
			ExceptionQueuedEvent event = it.next();
			ExceptionQueuedEventContext eventContext = (ExceptionQueuedEventContext) event.getSource();
			Throwable e = eventContext.getException();
			if (e instanceof ViewExpiredException) {
				viewExpiredExceptionEventContext = eventContext;
				it.remove();
			} else if (e instanceof AuthenticationException) {
				if (AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY.equals(((AuthenticationException) e).getErrorCode())) {
					// the password was not checked, so the session stays: the page shows the message, the user tries again.
					// Most callers add the message themselves; for those that only pass the exception on it is added here
					FacesContext context = FacesContext.getCurrentInstance();
					if (context != null && context.getMessageList().isEmpty()) {
						context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), e.getMessage()));
					}
					it.remove();
					continue;
				}
				authenticationExceptionEventContext = eventContext;
				it.remove();
			} else if (e instanceof FacesException || e instanceof ELException) {
				// one line, the message names the page, line and EL expression (e.g. unknown property):
				Throwable rootCause = e;
				while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
					rootCause = rootCause.getCause();
				}
				logger.error(e.getClass().getName() + ": " + e.getMessage()
						+ (rootCause != e ? " (caused by " + rootCause.getClass().getName() + ": " + rootCause.getMessage() + ")" : ""));
			}
		}
		if (viewExpiredExceptionEventContext != null) {
			// an expired login form is redirected as well, the referer then is the page the login page would restore:
			try {
				FacesContext context = FacesContext.getCurrentInstance();
				HttpServletRequest request = (HttpServletRequest) viewExpiredExceptionEventContext.getContext().getExternalContext().getRequest();
				StringBuilder url = new StringBuilder(Urls.LOGIN.toString(request));
				url.append("?");
				url.append(GetParamNames.EXPIRED);
				url.append("=true");
				WebUtil.appendRefererParameter(url, request, "&");
				if (!context.getExternalContext().isResponseCommitted()) {
					context.getExternalContext().redirect(url.toString());
				}
			} catch (IOException | IllegalStateException e) {
			}
		} else if (authenticationExceptionEventContext != null) {
			AuthenticationException authenticationException = (AuthenticationException) authenticationExceptionEventContext.getException();
			try {
				if (!Urls.LOGIN.value().equals(authenticationExceptionEventContext.getAttributes().get(WebUtil.EVENT_CONTEXT_VIEW_ID))) {
					FacesContext context = FacesContext.getCurrentInstance();
					HttpServletRequest request = (HttpServletRequest) authenticationExceptionEventContext.getContext().getExternalContext().getRequest();
					StringBuilder url = new StringBuilder(Urls.LOGIN.toString(request));
					url.append("?");
					url.append(GetParamNames.AUTHENTICATION_FAILED);
					url.append("=true&");
					url.append(GetParamNames.AUTHENTICATION_FAILED_MESSAGE);
					url.append("=");
					url.append(JsUtil.encodeBase64(Settings.getBoolean(SettingCodes.HIDE_DETAILED_AUTHENTICATION_ERROR, Bundle.SETTINGS,
							DefaultSettings.HIDE_DETAILED_AUTHENTICATION_ERROR) ? Messages.getMessage(MessageCodes.OPAQUE_AUTHENTICATION_ERROR_MESSAGE)
									: authenticationException.getMessage(),
							true));
					WebUtil.appendRefererParameter(url, request, "&");
					if (!context.getExternalContext().isResponseCommitted()) {
						SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean();
						if (sessionScopeBean != null && WebUtil.getSessionScopeBean().isLoggedIn()) {
							context.getExternalContext().invalidateSession(); // invalidate before.... see http://jforum.icesoft.org/JForum/posts/list/3111.page
						}
						context = FacesContext.getCurrentInstance();
						context.getExternalContext().redirect(url.toString());
					}
				}
			} catch (IOException | IllegalStateException e) {
			}
		}
		getWrapped().handle();
	}
}