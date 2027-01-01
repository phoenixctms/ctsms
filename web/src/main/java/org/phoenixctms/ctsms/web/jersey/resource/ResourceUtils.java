package org.phoenixctms.ctsms.web.jersey.resource;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.ResponseBuilder;
import jakarta.ws.rs.core.UriInfo;

import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.util.AssociationPath;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.MethodTransfilter;
import org.phoenixctms.ctsms.vo.FileStreamOutVO;
import org.phoenixctms.ctsms.vo.MimeTypeVO;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

import org.glassfish.jersey.media.multipart.ContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataBodyPart;

public final class ResourceUtils {

	private static final String DATE_QUERY_PARAM_REQUIRED = "query parameter ''{0}'' is required";
	private static final String INVALID_DATE_QUERY_PARAM = "query parameter ''{0}'': cannot convert ''{1}'' to a date";
	private static final String JSON_PART_NAME = "json";
	private static final String DATA_PART_NAME = "data";
	private static final String PART_REQUIRED = "multipart part ''{0}'' required";
	private static final String PART_EMPTY = "multipart part ''{0}'' is empty";
	public static final Integer LIST_GRAPH_MAX_INVENTORY_INSTANCES = 2;
	public static final Integer LIST_GRAPH_MAX_STAFF_INSTANCES = 2;
	public static final Integer LIST_GRAPH_MAX_COURSE_INSTANCES = 1;
	public static final Integer LIST_GRAPH_MAX_USER_INSTANCES = 2;
	public static final Integer LIST_GRAPH_MAX_PROBAND_INSTANCES = 1;
	private static final MethodTransfilter RESOURCE_METHOD_TRANSFILTER = MethodTransfilter.DEFAULT_TRANSFILTER;
	private static final String CONTENT_DISPOSITION = "Content-Disposition";
	private static final String X_CONTENT_TYPE_OPTIONS = "X-Content-Type-Options";
	private static final Pattern ESCAPED_FILE_NAME_CHAR_REGEXP = Pattern.compile("\\\\([\"\\\\])");

	// an image or file that is stored with its record:
	public static Response getFileContentResponse(byte[] datas, MimeTypeVO contentType, Long fileSize) {
		if (datas == null) {
			return Response.status(Response.Status.NOT_FOUND).build();
		}
		ResponseBuilder response = Response.ok(new ByteArrayInputStream(datas), contentType.getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, fileSize);
		return response.build();
	}

	// content the user has no key for is an error, not an empty file:
	public static void checkDecrypted(boolean decrypted, String messageCode, String errorCode, Object... args) throws AuthorisationException {
		if (!decrypted) {
			AuthorisationException ex = new AuthorisationException(Messages.getMessage(messageCode, args));
			ex.setErrorCode(errorCode);
			throw ex;
		}
	}

	// serve uploaded files for download only, so the browser never renders them (e.g. html, svg) under the application's origin:
	public static Response getAttachmentFileStreamResponse(FileStreamOutVO stream) throws UnsupportedEncodingException {
		if (stream.getStream() == null) {
			// no readable content (e.g. a file without data), so do not announce a body that is never sent:
			return Response.status(Response.Status.NOT_FOUND).build();
		}
		ResponseBuilder response = Response.ok(stream.getStream(), stream.getContentType().getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, stream.getSize());
		response.header(CONTENT_DISPOSITION, WebUtil.getContentDisposition("attachment", stream.getFileName()));
		response.header(X_CONTENT_TYPE_OPTIONS, "nosniff");
		return response.build();
	}

	// the multipart parser reads part headers as ISO-8859-1, but clients send file names as UTF-8 (browsers, curl, bulk-processor).
	// names that are not valid UTF-8 are kept, so ISO-8859-1 names still work:
	/**
	 * A date query parameter ("yyyy-MM-dd HH:mm:ss"): a value that cannot be read, or a required one that is missing, is the
	 * client's error (400).
	 */
	public static Date getDateQueryParam(String name, String value, boolean required) {
		if (CommonUtil.isEmptyString(value)) {
			if (required) {
				throw new IllegalArgumentException(MessageFormat.format(DATE_QUERY_PARAM_REQUIRED, name));
			}
			return null;
		}
		try {
			return (Date) StringConverter.getConverter(Date.class).convert(value);
		} catch (Exception e) {
			throw new IllegalArgumentException(MessageFormat.format(INVALID_DATE_QUERY_PARAM, name, value), e);
		}
	}

	/**
	 * Reads the part "json" of a multipart call that uploads a file. A missing part "json" or "data" is the client's error (400).
	 */
	public static <T> T getJsonPart(FormDataBodyPart json, FormDataBodyPart data, Class<T> type) {
		if (json == null) {
			throw new IllegalArgumentException(MessageFormat.format(PART_REQUIRED, JSON_PART_NAME));
		}
		if (data == null) {
			throw new IllegalArgumentException(MessageFormat.format(PART_REQUIRED, DATA_PART_NAME));
		}
		json.setMediaType(MediaType.APPLICATION_JSON_TYPE);
		T in = json.getValueAs(type);
		if (in == null) {
			throw new IllegalArgumentException(MessageFormat.format(PART_EMPTY, JSON_PART_NAME));
		}
		return in;
	}

	public static String getUploadFileName(ContentDisposition contentDisposition) {
		String fileName = contentDisposition != null ? contentDisposition.getFileName() : null;
		if (fileName != null) {
			if (contentDisposition.getParameters().containsKey("filename*")) {
				// sent with its charset (RFC 5987) and decoded already:
				return fileName;
			}
			// ContentDisposition returns quotes and backslashes escaped:
			fileName = ESCAPED_FILE_NAME_CHAR_REGEXP.matcher(fileName).replaceAll("$1");
		}
		if (fileName == null || !StandardCharsets.ISO_8859_1.newEncoder().canEncode(fileName)) {
			return fileName;
		}
		try {
			return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(fileName.getBytes(StandardCharsets.ISO_8859_1))).toString();
		} catch (CharacterCodingException e) {
			return fileName;
		}
	}

	public static String getMethodPath(Class<?> resourceClass, String methodName) {
		StringBuilder sb = new StringBuilder(((Path) resourceClass.getAnnotation(Path.class)).value());
		sb.append("/");
		try {
			Path annotation = AssociationPath.findMethod(methodName, RESOURCE_METHOD_TRANSFILTER, true, resourceClass.getMethods()).getAnnotation(Path.class);
			if (annotation != null) {
				sb.append(annotation.value());
			}
		} catch (Exception e) {
			sb.append(methodName);
		}
		return sb.toString();
	}

	private static String getQueryParamValue(List<String> values) {
		if (values != null && values.iterator().hasNext()) {
			return values.iterator().next();
		}
		return null;
	}

	public static String getQueryParamValue(String parameter, MultivaluedMap<String, String> queryParameters) {
		return getQueryParamValue(queryParameters.get(parameter));
	}

	/**
	 * The decoded query parameters, to take values out of them: those of the UriInfo cannot be changed.
	 */
	public static MultivaluedMap<String, String> getQueryParameters(UriInfo uriInfo) {
		return new MultivaluedHashMap<String, String>(uriInfo.getQueryParameters(true));
	}

	public static String popQueryParamValue(String parameter, MultivaluedMap<String, String> queryParameters) {
		return getQueryParamValue(queryParameters.remove(parameter));
	}

	private ResourceUtils() {
	}
}
