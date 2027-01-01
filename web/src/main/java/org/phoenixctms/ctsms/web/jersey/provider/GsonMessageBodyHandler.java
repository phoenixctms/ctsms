package org.phoenixctms.ctsms.web.jersey.provider;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.annotation.Annotation;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.MessageBodyReader;
import jakarta.ws.rs.ext.MessageBodyWriter;
import jakarta.ws.rs.ext.Provider;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.ECRFFieldValueInVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.InquiryValueInVO;
import org.phoenixctms.ctsms.vo.InquiryValueOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueOutVO;
import org.phoenixctms.ctsms.web.jersey.wrapper.NoShortcutSerializationWrapper;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.stream.JsonWriter;

import io.swagger.models.Swagger;

@Provider
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class GsonMessageBodyHandler implements MessageBodyReader<Object>, MessageBodyWriter<Object> {

	private final static boolean ENABLE_TIMEZONE_CONVERSION = true;
	private final static String API_JSON_SERIALIZE_VALUE_CHARSET = "UTF8";
	private final static String API_JSON_DESERIALIZE_VALUE_CHARSET = "UTF8";
	private final static String API_JSON_DATETIME_PATTERN = JsUtil.API_JSON_DATETIME_PATTERN;
	public static final String TIMEZONE_QUERY_PARAM = "tz";
	private final static String FIELD_VALUE_VO_TIMESTAMP_FIELD_NAME = "timestampValue";
	private final static String FIELD_VALUE_VO_DATE_FIELD_NAME = "dateValue";
	private final static String FIELD_VALUE_VO_TIME_FIELD_NAME = "timeValue";
	private final static String INVALID_JSON = "invalid JSON";
	private final static String INVALID_JSON_DATE = "dates have to be sent as '" + API_JSON_DATETIME_PATTERN + "'";
	private final static Pattern JSON_TOKENS_REGEXP = Pattern.compile("Expected (?:an? )?([A-Za-z_]+) but was ([A-Z_]+)");
	private final static Pattern JSON_LOCATION_REGEXP = Pattern.compile(" at line \\d+ column \\d+");
	private final Gson serializer = buildSerializer();
	private final Gson shortcutSerializer = buildShortcutSerializer();
	private final Gson deserializer = buildDeserializer();
	@Context
	UriInfo uriInfo;

	/**
	 * What is wrong and where, but not the text of the exception: it can have the content that was sent in it.
	 */
	static String getInvalidJsonMessage(JsonParseException e) {
		StringBuilder result = new StringBuilder(INVALID_JSON);
		String message = e.getMessage();
		if (message != null) {
			if (message.equals(INVALID_JSON_DATE)) {
				return result.append(": ").append(message).toString();
			}
			Matcher tokens = JSON_TOKENS_REGEXP.matcher(message);
			if (tokens.find()) {
				result.append(": expected ").append(tokens.group(1)).append(" but was ").append(tokens.group(2));
			}
			Matcher location = JSON_LOCATION_REGEXP.matcher(message);
			if (location.find()) {
				result.append(location.group());
			}
		}
		return result.toString();
	}

	public static TimeZone getTimezone(String timeZoneId) {
		if (ENABLE_TIMEZONE_CONVERSION && !CommonUtil.isEmptyString(timeZoneId)) {
			TimeZone timeZone = CommonUtil.timeZoneFromString(timeZoneId);
			if (timeZoneId.equals(timeZone.getID())) {
				return timeZone;
			} else {
				throw new IllegalArgumentException(
						Messages.getMessage(MessageCodes.UNKNOWN_TIMEZONE, timeZoneId));
			}
		}
		return null;
	}

	private TimeZone getTimezone() {
		MultivaluedMap<String, String> queryParams = uriInfo.getQueryParameters();
		return getTimezone(queryParams.getFirst(TIMEZONE_QUERY_PARAM));
	}

	//https://stackoverflow.com/questions/6873020/gson-date-format
	private JsonSerializer getDateSerializer() {
		return new JsonSerializer<Date>() {

			@Override
			public JsonElement serialize(Date src, Type typeOfSrc, JsonSerializationContext context) {
				if (src != null) {
					DateFormat dateFormat = new SimpleDateFormat(API_JSON_DATETIME_PATTERN);
					TimeZone timeZone = getTimezone();
					if (timeZone != null) {
						dateFormat.setTimeZone(timeZone);
					}
					return new JsonPrimitive(dateFormat.format(src));
				}
				return null;
			}
		};
	}

	private JsonDeserializer getDateDeserializer() {
		return new JsonDeserializer<Date>() {

			@Override
			public Date deserialize(JsonElement json, Type typeOfT,
					JsonDeserializationContext context) throws JsonParseException {
				if (json != null) {
					TimeZone timeZone = getTimezone();
					try {
						if (timeZone != null) {
							return CommonUtil.parseDate(json.getAsString(), API_JSON_DATETIME_PATTERN, timeZone);
						} else {
							return CommonUtil.parseDate(json.getAsString(), API_JSON_DATETIME_PATTERN);
						}
					} catch (RuntimeException e) {
						// the text of the exception has the value in it
						throw new JsonParseException(INVALID_JSON_DATE);
					}
				}
				return null;
			}
		};
	}

	private static void updateFieldValueVODateValue(JsonObject json, String fieldName, Date timestampValue) {
		if (json != null && timestampValue != null) {
			DateFormat dateFormat = new SimpleDateFormat(API_JSON_DATETIME_PATTERN);
			json.remove(fieldName);
			json.add(fieldName, new JsonPrimitive(dateFormat.format(timestampValue)));
		}
	}

	private static HashMap<Class, JsonSerializer> getFieldValueVOSerializers(final Gson gson) {
		HashMap<Class, JsonSerializer> serializations = new HashMap<Class, JsonSerializer>();
		serializations.put(ECRFFieldValueOutVO.class, new JsonSerializer<ECRFFieldValueOutVO>() {

			@Override
			public JsonElement serialize(ECRFFieldValueOutVO src, Type typeOfSrc, JsonSerializationContext context) {
				JsonObject json = (JsonObject) gson.toJsonTree(src);
				if (src != null) {
					if (!src.getEcrfField().getField().getUserTimeZone()) {
						updateFieldValueVODateValue(json, FIELD_VALUE_VO_TIMESTAMP_FIELD_NAME, src.getTimestampValue());
					}
					updateFieldValueVODateValue(json, FIELD_VALUE_VO_DATE_FIELD_NAME, src.getDateValue());
					updateFieldValueVODateValue(json, FIELD_VALUE_VO_TIME_FIELD_NAME, src.getTimeValue());
				}
				return json;
			}
		});
		serializations.put(ProbandListEntryTagValueOutVO.class, new JsonSerializer<ProbandListEntryTagValueOutVO>() {

			@Override
			public JsonElement serialize(ProbandListEntryTagValueOutVO src, Type typeOfSrc, JsonSerializationContext context) {
				JsonObject json = (JsonObject) gson.toJsonTree(src);
				if (src != null) {
					if (!src.getTag().getField().getUserTimeZone()) {
						updateFieldValueVODateValue(json, FIELD_VALUE_VO_TIMESTAMP_FIELD_NAME, src.getTimestampValue());
					}
					updateFieldValueVODateValue(json, FIELD_VALUE_VO_DATE_FIELD_NAME, src.getDateValue());
					updateFieldValueVODateValue(json, FIELD_VALUE_VO_TIME_FIELD_NAME, src.getTimeValue());
				}
				return json;
			}
		});
		serializations.put(InquiryValueOutVO.class, new JsonSerializer<InquiryValueOutVO>() {

			@Override
			public JsonElement serialize(InquiryValueOutVO src, Type typeOfSrc, JsonSerializationContext context) {
				JsonObject json = (JsonObject) gson.toJsonTree(src);
				if (src != null) {
					if (!src.getInquiry().getField().getUserTimeZone()) {
						updateFieldValueVODateValue(json, FIELD_VALUE_VO_TIMESTAMP_FIELD_NAME, src.getTimestampValue());
					}
					updateFieldValueVODateValue(json, FIELD_VALUE_VO_DATE_FIELD_NAME, src.getDateValue());
					updateFieldValueVODateValue(json, FIELD_VALUE_VO_TIME_FIELD_NAME, src.getTimeValue());
				}
				return json;
			}
		});
		return serializations;
	}

	private static HashMap<Class, JsonDeserializer> getFieldValueVODeserializers(final Gson gson) {
		HashMap<Class, JsonDeserializer> deserializations = new HashMap<Class, JsonDeserializer>();
		deserializations.put(ECRFFieldValueInVO.class, new JsonDeserializer<ECRFFieldValueInVO>() {

			@Override
			public ECRFFieldValueInVO deserialize(JsonElement json, Type typeOfT,
					JsonDeserializationContext context) throws JsonParseException {
				ECRFFieldValueInVO in = gson.fromJson(json, ECRFFieldValueInVO.class);
				if (in != null && json != null) {
					JsonElement value = json.getAsJsonObject().get(FIELD_VALUE_VO_TIMESTAMP_FIELD_NAME);
					if (value != null && !value.isJsonNull()) {
						boolean isUserTimeZone = false;
						try {
							isUserTimeZone = WebUtil.getServiceLocator().getToolsService().isEcrfFieldUserTimeZone(in.getEcrfFieldId());
						} catch (AuthenticationException | AuthorisationException | ServiceException e) {
						}
						if (!isUserTimeZone) {
							in.setTimestampValue(CommonUtil.parseDate(value.getAsString(), API_JSON_DATETIME_PATTERN));
						}
					} else {
						in.setTimestampValue(null);
					}
					// date and time values are not instants: always in the system time zone, like on output, regardless of the tz parameter
					value = json.getAsJsonObject().get(FIELD_VALUE_VO_DATE_FIELD_NAME);
					in.setDateValue(value != null && !value.isJsonNull() ? CommonUtil.parseDate(value.getAsString(), API_JSON_DATETIME_PATTERN) : null);
					value = json.getAsJsonObject().get(FIELD_VALUE_VO_TIME_FIELD_NAME);
					in.setTimeValue(value != null && !value.isJsonNull() ? CommonUtil.parseDate(value.getAsString(), API_JSON_DATETIME_PATTERN) : null);
				}
				return in;
			}
		});
		deserializations.put(ProbandListEntryTagValueInVO.class, new JsonDeserializer<ProbandListEntryTagValueInVO>() {

			@Override
			public ProbandListEntryTagValueInVO deserialize(JsonElement json, Type typeOfT,
					JsonDeserializationContext context) throws JsonParseException {
				ProbandListEntryTagValueInVO in = gson.fromJson(json, ProbandListEntryTagValueInVO.class);
				if (in != null && json != null) {
					JsonElement value = json.getAsJsonObject().get(FIELD_VALUE_VO_TIMESTAMP_FIELD_NAME);
					if (value != null && !value.isJsonNull()) {
						boolean isUserTimeZone = false;
						try {
							isUserTimeZone = WebUtil.getServiceLocator().getToolsService().isProbandListEntryTagUserTimeZone(in.getTagId());
						} catch (AuthenticationException | AuthorisationException | ServiceException e) {
						}
						if (!isUserTimeZone) {
							in.setTimestampValue(CommonUtil.parseDate(value.getAsString(), API_JSON_DATETIME_PATTERN));
						}
					} else {
						in.setTimestampValue(null);
					}
					// date and time values are not instants: always in the system time zone, like on output, regardless of the tz parameter
					value = json.getAsJsonObject().get(FIELD_VALUE_VO_DATE_FIELD_NAME);
					in.setDateValue(value != null && !value.isJsonNull() ? CommonUtil.parseDate(value.getAsString(), API_JSON_DATETIME_PATTERN) : null);
					value = json.getAsJsonObject().get(FIELD_VALUE_VO_TIME_FIELD_NAME);
					in.setTimeValue(value != null && !value.isJsonNull() ? CommonUtil.parseDate(value.getAsString(), API_JSON_DATETIME_PATTERN) : null);
				}
				return in;
			}
		});
		deserializations.put(InquiryValueInVO.class, new JsonDeserializer<InquiryValueInVO>() {

			@Override
			public InquiryValueInVO deserialize(JsonElement json, Type typeOfT,
					JsonDeserializationContext context) throws JsonParseException {
				InquiryValueInVO in = gson.fromJson(json, InquiryValueInVO.class);
				if (in != null && json != null) {
					JsonElement value = json.getAsJsonObject().get(FIELD_VALUE_VO_TIMESTAMP_FIELD_NAME);
					if (value != null && !value.isJsonNull()) {
						boolean isUserTimeZone = false;
						try {
							isUserTimeZone = WebUtil.getServiceLocator().getToolsService().isInquiryUserTimeZone(in.getInquiryId());
						} catch (AuthenticationException | AuthorisationException | ServiceException e) {
						}
						if (!isUserTimeZone) {
							in.setTimestampValue(CommonUtil.parseDate(value.getAsString(), API_JSON_DATETIME_PATTERN));
						}
					} else {
						in.setTimestampValue(null);
					}
					// date and time values are not instants: always in the system time zone, like on output, regardless of the tz parameter
					value = json.getAsJsonObject().get(FIELD_VALUE_VO_DATE_FIELD_NAME);
					in.setDateValue(value != null && !value.isJsonNull() ? CommonUtil.parseDate(value.getAsString(), API_JSON_DATETIME_PATTERN) : null);
					value = json.getAsJsonObject().get(FIELD_VALUE_VO_TIME_FIELD_NAME);
					in.setTimeValue(value != null && !value.isJsonNull() ? CommonUtil.parseDate(value.getAsString(), API_JSON_DATETIME_PATTERN) : null);
				}
				return in;
			}
		});
		return deserializations;
	}

	private Gson buildDeserializer() {
		GsonBuilder builder = new GsonBuilder();
		builder.registerTypeAdapter(Date.class, getDateDeserializer());
		// https://gist.github.com/miere/3202425
		builder.registerTypeAdapter(Collection.class, new JsonDeserializer<Collection<?>>() {

			@Override
			public Collection<?> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
				Type collectionType = ((ParameterizedType) typeOfT).getActualTypeArguments()[0];
				return parseAsArrayList(json, collectionType, context);
			}

			@SuppressWarnings("unchecked")
			public <T> ArrayList<T> parseAsArrayList(JsonElement collection, T type, JsonDeserializationContext context) {
				ArrayList<T> result = new ArrayList<T>();
				Iterator<JsonElement> it = collection.getAsJsonArray().iterator();
				while (it.hasNext()) {
					result.add((T) context.deserialize(it.next(), (Class<?>) type));
				}
				return result;
			}
		});
		JsUtil.registerTypeAdapters(builder, getFieldValueVODeserializers(builder.create()));
		return builder.create();
	}

	private Gson buildSerializer() {
		GsonBuilder builder = new GsonBuilder();
		builder.registerTypeAdapter(Date.class, getDateSerializer());
		builder.serializeNulls();
		builder.setExclusionStrategies(JsUtil.GSON_EXCLUSION_STRATEGIES);
		builder.registerTypeAdapter(NoShortcutSerializationWrapper.class, new JsonSerializer<NoShortcutSerializationWrapper<?>>() {

			@Override
			public JsonElement serialize(NoShortcutSerializationWrapper<?> src, Type typeOfSrc, JsonSerializationContext context) {
				return context.serialize(src.getVo());
			}
		});
		JsUtil.registerTypeAdapters(builder, getFieldValueVOSerializers(builder.create()));
		return builder.create();
	}

	private Gson buildShortcutSerializer() {
		GsonBuilder builder = new GsonBuilder();
		builder.registerTypeAdapter(Date.class, getDateSerializer());
		builder.serializeNulls();
		builder.setExclusionStrategies(JsUtil.GSON_EXCLUSION_STRATEGIES);
		builder.registerTypeAdapter(NoShortcutSerializationWrapper.class, new JsonSerializer<NoShortcutSerializationWrapper<?>>() {

			@Override
			public JsonElement serialize(NoShortcutSerializationWrapper<?> src, Type typeOfSrc, JsonSerializationContext context) {
				return serializer.toJsonTree(src.getVo()); // use regular serializer
			}
		});
		JsUtil.registerTypeAdapters(builder, JsUtil.GSON_SHORTCUT_SERIALIZATIONS);
		JsUtil.registerTypeAdapters(builder, getFieldValueVOSerializers(builder.create()));
		return builder.create();
	}

	@Override
	public long getSize(Object t, Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
		return -1;
	}

	@Override
	public boolean isReadable(Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
		// the content of an uploaded json file is taken as it is:
		return type != InputStream.class;
	}

	@Override
	public boolean isWriteable(Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
		// a json file to download is no object either, and the swagger.json is for SwaggerSerializers: both providers fit, and the order
		// in which Jersey finds them differs from start to start
		return !InputStream.class.isAssignableFrom(type) && !Swagger.class.isAssignableFrom(type);
	}

	@Override
	public Object readFrom(Class<Object> type, Type genericType, Annotation[] annotations, MediaType mediaType, MultivaluedMap<String, String> httpHeaders,
			InputStream entityStream) throws IOException, WebApplicationException {
		try {
			InputStreamReader r = new InputStreamReader(entityStream, API_JSON_DESERIALIZE_VALUE_CHARSET);
			return deserializer.fromJson(r, genericType);
		} catch (JsonParseException e) {
			// the client's error (400)
			throw new IllegalArgumentException(getInvalidJsonMessage(e));
		} catch (NumberFormatException | IllegalStateException | ClassCastException | UnsupportedOperationException e) {
			// another kind of element than expected, in an own deserializer
			throw new IllegalArgumentException(INVALID_JSON);
		}
	}

	@Override
	public void writeTo(Object t, Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType, MultivaluedMap<String, Object> httpHeaders,
			OutputStream entityStream) throws IOException, WebApplicationException {
		try {
			final Writer w = new OutputStreamWriter(entityStream, API_JSON_SERIALIZE_VALUE_CHARSET);
			final JsonWriter jsw = new JsonWriter(w);
			shortcutSerializer.toJson(t, type, jsw);
			jsw.close();
		} catch (IllegalArgumentException e) {
			throw new WebApplicationException(e);
		}
	}
}