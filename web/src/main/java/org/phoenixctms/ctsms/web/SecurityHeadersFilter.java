package org.phoenixctms.ctsms.web;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

/**
 * Response headers for every response of the application: nothing may be shown in a frame (clickjacking), no plugin
 * content, no foreign base URL, and browsers do not guess content types.
 * No script or style sources are restricted: PrimeFaces renders inline scripts and evaluates script responses.
 */
public class SecurityHeadersFilter implements Filter {

	private final static String X_FRAME_OPTIONS = "X-Frame-Options";
	private final static String X_FRAME_OPTIONS_DENY = "DENY";
	private final static String CONTENT_SECURITY_POLICY = "Content-Security-Policy";
	private final static String CONTENT_SECURITY_POLICY_VALUE = "frame-ancestors 'none'; base-uri 'self'; object-src 'none'";
	private final static String X_CONTENT_TYPE_OPTIONS = "X-Content-Type-Options";
	private final static String X_CONTENT_TYPE_OPTIONS_NOSNIFF = "nosniff";

	@Override
	public void destroy() {
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {
		// before the chain: a committed response takes no more headers
		HttpServletResponse response = (HttpServletResponse) res;
		setHeaders(response);
		chain.doFilter(req, new HttpServletResponseWrapper(response) {

			// the file servlets reset the response before they stream a file
			@Override
			public void reset() {
				super.reset();
				setHeaders((HttpServletResponse) getResponse());
			}
		});
	}

	private static void setHeaders(HttpServletResponse response) {
		response.setHeader(X_FRAME_OPTIONS, X_FRAME_OPTIONS_DENY);
		response.setHeader(CONTENT_SECURITY_POLICY, CONTENT_SECURITY_POLICY_VALUE);
		response.setHeader(X_CONTENT_TYPE_OPTIONS, X_CONTENT_TYPE_OPTIONS_NOSNIFF);
	}

	@Override
	public void init(FilterConfig config) throws ServletException {
	}
}
