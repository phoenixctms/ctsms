package org.phoenixctms.spike;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

/** SPIKE: ?spikeTheme=lara, ?spikeScheme=dark, ?spikeDensity=compact, ?spikeCss=none are kept in the session. */
public class SpikeFilter implements Filter {

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		for (String name : new String[] { "spikeTheme", "spikeScheme", "spikeDensity", "spikeCss" }) {
			String value = request.getParameter(name);
			if (value != null && value.matches("[a-z]*")) {
				((HttpServletRequest) request).getSession().setAttribute(name, value);
			}
		}
		chain.doFilter(request, response);
	}
}
