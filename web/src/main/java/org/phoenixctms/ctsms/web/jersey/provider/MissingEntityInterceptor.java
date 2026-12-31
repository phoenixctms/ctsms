package org.phoenixctms.ctsms.web.jersey.provider;

import java.io.IOException;

import javax.ws.rs.NotSupportedException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.ext.Provider;
import javax.ws.rs.ext.ReaderInterceptor;
import javax.ws.rs.ext.ReaderInterceptorContext;

/**
 * A call without body and content type for a method that expects one is refused; Jersey would pass null to the method.
 */
@Provider
public class MissingEntityInterceptor implements ReaderInterceptor {

	@Override
	public Object aroundReadFrom(ReaderInterceptorContext context) throws IOException, WebApplicationException {
		Object entity = context.proceed();
		if (entity == null && !context.getHeaders().containsKey(HttpHeaders.CONTENT_TYPE)) {
			throw new NotSupportedException();
		}
		return entity;
	}
}
