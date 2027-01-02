package org.phoenixctms.ctsms.web;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.phoenixctms.ctsms.web.model.SessionScopeBean;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.Urls;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Requests that change something (JSF postbacks) must carry the token of the session, as request header (ajax) or as
 * form field. The session cookie alone is sent by the browser for requests of foreign pages as well.
 */
public class CsrfFilter implements Filter {

	private final static Logger logger = LoggerFactory.getLogger(CsrfFilter.class);
	private final static String HTTP_POST_METHOD = "POST";
	private final static String FACES_REQUEST_HEADER_NAME = "Faces-Request";
	private final static String FACES_REQUEST_PARTIAL_AJAX = "partial/ajax";

	private static String escapeXml(String value) {
		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	@Override
	public void destroy() {
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest) req;
		if (HTTP_POST_METHOD.equals(request.getMethod())) {
			// without a session (expired) there is nothing to protect, JSF then reports the expired view:
			HttpSession session = request.getSession(false);
			SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean(session);
			if (sessionScopeBean != null && !WebUtil.isCsrfTokenValid(request, sessionScopeBean)) {
				logger.warn("request without valid CSRF token rejected: {} from {}", request.getRequestURI(), WebUtil.getRemoteHost(request));
				reject(request, (HttpServletResponse) res);
				return;
			}
		}
		chain.doFilter(req, res);
	}

	@Override
	public void init(FilterConfig config) throws ServletException {
	}

	/**
	 * Same answer as for an expired view: the login page (it shows the page again, if still logged in).
	 */
	private void reject(HttpServletRequest request, HttpServletResponse response) throws IOException {
		StringBuilder url = new StringBuilder(Urls.LOGIN.toString(request));
		url.append("?");
		url.append(GetParamNames.EXPIRED);
		url.append("=true");
		WebUtil.appendRefererParameter(url, request, "&");
		if (FACES_REQUEST_PARTIAL_AJAX.equals(request.getHeader(FACES_REQUEST_HEADER_NAME))) {
			response.setContentType("text/xml");
			response.setCharacterEncoding("UTF-8");
			response.setHeader("Cache-Control", "no-cache");
			response.getWriter().write("<?xml version='1.0' encoding='UTF-8'?>\n<partial-response><redirect url=\"" + escapeXml(url.toString())
					+ "\"></redirect></partial-response>");
		} else {
			response.sendRedirect(url.toString());
		}
	}
}
