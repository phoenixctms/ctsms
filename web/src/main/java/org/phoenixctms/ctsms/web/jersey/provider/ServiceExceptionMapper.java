package org.phoenixctms.ctsms.web.jersey.provider;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import org.phoenixctms.ctsms.exception.ServiceException;

@Provider
public class ServiceExceptionMapper extends ExceptionMapperBase implements
		ExceptionMapper<ServiceException> {

	private final static int UNPROCESSABLE_ENTITY_STATUS = 422;

	@Override
	public Response toResponse(ServiceException ex) {
		if (isPasswordCheckBusy(ex.getErrorCode())) {
			return buildBusyResponse(ex).build();
		}
		return buildJsonResponse(UNPROCESSABLE_ENTITY_STATUS, ex).build();
	}
}