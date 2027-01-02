package org.phoenixctms.ctsms.web.servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.web.model.SessionScopeBean;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.Urls;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * Where the browser returns to from the single sign-on (OpenID Connect) provider, see SessionScopeBean.startOidcLogin().
 */
public class OidcServlet extends HttpServlet {

	private static final String STATE_PARAMETER = "state";
	private static final String CODE_PARAMETER = "code";

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		StringBuilder url = new StringBuilder(Urls.LOGIN.toString(request));
		HttpSession session = request.getSession(false);
		SessionScopeBean sessionScopeBean = session != null ? WebUtil.getSessionScopeBean(session) : null;
		if (sessionScopeBean != null) {
			String refererBase64 = sessionScopeBean.completeOidcLogin(request.getParameter(STATE_PARAMETER), request.getParameter(CODE_PARAMETER));
			if (!CommonUtil.isEmptyString(refererBase64)) {
				url.append("?");
				url.append(GetParamNames.REFERER);
				url.append("=");
				url.append(refererBase64);
			}
			if (sessionScopeBean.isOidcPending()) {
				// a session id known from before the login must not work after it
				request.changeSessionId();
			}
		}
		response.sendRedirect(url.toString());
	}
}
