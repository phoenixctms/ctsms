package org.phoenixctms.ctsms.web.jersey.provider;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ExceptionExceptionMapper extends ExceptionMapperBase implements
		ExceptionMapper<Exception> {

	@Override
	public Response toResponse(Exception ex) {
		return buildJsonResponse(Status.INTERNAL_SERVER_ERROR, ex).build();
	}
}