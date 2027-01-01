package org.phoenixctms.ctsms.web.jersey.provider;

import java.io.IOException;

import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ext.ReaderInterceptor;
import jakarta.ws.rs.ext.ReaderInterceptorContext;

/**
 * A call without a body for a method that expects one is refused, no matter if it is empty or the JSON null; Jersey would
 * pass null to the method. The parts of a multipart call are not read through here.
 */
@Provider
public class MissingEntityInterceptor implements ReaderInterceptor {

	private static final String BODY_REQUIRED = "request body required, but it is empty or null";

	@Override
	public Object aroundReadFrom(ReaderInterceptorContext context) throws IOException, WebApplicationException {
		Object entity = context.proceed();
		if (entity == null) {
			if (!context.getHeaders().containsKey(HttpHeaders.CONTENT_TYPE)) {
				throw new NotSupportedException();
			}
			// the client's error (400)
			throw new IllegalArgumentException(BODY_REQUIRED);
		}
		return entity;
	}
}
