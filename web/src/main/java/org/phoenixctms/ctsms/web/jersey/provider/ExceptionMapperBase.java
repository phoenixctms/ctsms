package org.phoenixctms.ctsms.web.jersey.provider;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;
import javax.ws.rs.core.Response.Status;

import org.phoenixctms.ctsms.util.AuthenticationExceptionCodes;
import org.phoenixctms.ctsms.util.CommonUtil;

import com.google.gson.JsonSyntaxException;
import com.google.gson.annotations.SerializedName;

abstract class ExceptionMapperBase {

	protected class ExceptionJs {

		@SerializedName("exception")
		private String type;
		@SerializedName("message")
		private String message;
		@SerializedName("errorCode")
		private String code;
		@SerializedName("data")
		private Object data;

		public ExceptionJs(Throwable t) {
			if (t != null) {
				type = t.getClass().getName();
				if (t instanceof JsonSyntaxException && ((JsonSyntaxException) t).getCause() != null) {
					message = ((JsonSyntaxException) t).getCause().getMessage();
				} else if (t instanceof WebApplicationException && t.getCause() != null) {
					// the reason, instead of the text of the status:
					Throwable cause = t.getCause();
					while (cause.getCause() != null) {
						cause = cause.getCause();
					}
					message = cause.toString();
				} else {
					message = t.getMessage();
					try {
						code = (String) t.getClass().getMethod(EXCEPTION_ERROR_CODE_GETTER_METHOD_NAME).invoke(t);
					} catch (Exception e) {
					}
					try {
						data = t.getClass().getMethod(EXCEPTION_DATA_GETTER_METHOD_NAME).invoke(t);
					} catch (Exception e) {
					}
				}
			}
		}
	}

	private final static String EXCEPTION_ERROR_CODE_GETTER_METHOD_NAME = CommonUtil.GET_PROPERTY_METHOD_NAME_PREFIX + "ErrorCode";
	private final static String EXCEPTION_DATA_GETTER_METHOD_NAME = CommonUtil.GET_PROPERTY_METHOD_NAME_PREFIX + "Data";

	private final static String RETRY_AFTER_SECS = "1";

	/**
	 * Too many password checks at the moment (see CryptoUtil.deriveMasterKey): nothing is wrong with the credentials or
	 * the request, the client is to send it again.
	 */
	protected static boolean isPasswordCheckBusy(String errorCode) {
		return AuthenticationExceptionCodes.PASSWORD_CHECK_BUSY.equals(errorCode);
	}

	protected ResponseBuilder buildBusyResponse(Throwable t) {
		return buildJsonResponse(Status.SERVICE_UNAVAILABLE, t).header(HttpHeaders.RETRY_AFTER, RETRY_AFTER_SECS);
	}

	protected ResponseBuilder buildJsonResponse(int status, Throwable t) {
		return Response.status(status).type(MediaType.APPLICATION_JSON).entity(new ExceptionJs(t));
	}

	protected ResponseBuilder buildJsonResponse(Status status, Throwable t) {
		return Response.status(status).type(MediaType.APPLICATION_JSON).entity(new ExceptionJs(t));
	}
}
