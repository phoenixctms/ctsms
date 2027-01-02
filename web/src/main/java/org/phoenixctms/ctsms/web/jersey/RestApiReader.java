package org.phoenixctms.ctsms.web.jersey;

import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.glassfish.jersey.media.multipart.FormDataMultiPart;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.phoenixctms.ctsms.web.jersey.resource.InputFieldValueFileParts;

import com.fasterxml.jackson.annotation.JsonView;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.type.TypeFactory;

import io.swagger.v3.core.util.PathUtils;
import io.swagger.v3.jaxrs2.Reader;
import io.swagger.v3.jaxrs2.ResolvedParameter;
import io.swagger.v3.jaxrs2.ext.OpenAPIExtensions;
import io.swagger.v3.jaxrs2.util.ReaderUtils;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.BinarySchema;
import io.swagger.v3.oas.models.media.ByteArraySchema;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;

/**
 * Reads the resource classes into the document of the REST API (swagger.json).
 * <p>
 * The reader of Swagger keeps one operation per path and HTTP method, the last one it finds. Here, none gets lost:
 * <ul>
 * <li>A call that takes JSON or multipart/form-data can do and return different things (proband or image of the proband): the
 * path has the JSON form, and the multipart form is listed with a slash at the end of the path, which is the same address for
 * JAX-RS.</li>
 * <li>Methods that differ in what they return are one operation, with each content type they have.</li>
 * </ul>
 */
public class RestApiReader extends Reader {

	private static final String MULTIPART_OPERATION_ID_SUFFIX = "Multipart";
	private static final String PATH_DELIMITER = "/";
	private static final String NO_CONTENT = "204";
	private static final String SUCCESSFUL_OPERATION = "successful operation";
	// the preference of the server in @Produces is no part of the type
	private static final Pattern SERVER_QUALITY_REGEXP = Pattern.compile(";\\s*qs=[^;]*");
	// in the order they are read, which is by class and method name
	private final Map<Method, Operation> operations = new LinkedHashMap<Method, Operation>();

	private static boolean isMultipart(Method method) {
		Consumes consumes = method.getAnnotation(Consumes.class);
		return consumes != null && Arrays.asList(consumes.value()).contains(MediaType.MULTIPART_FORM_DATA);
	}

	private static String getPath(Method method) {
		return PathUtils.parsePath(ReaderUtils.getPath(method.getDeclaringClass().getAnnotation(Path.class), method.getAnnotation(Path.class), null, false),
				new LinkedHashMap<String, String>());
	}

	private static Parameter createJsonPart() {
		return new Parameter().name(InputFieldValueFileParts.JSON_PART_NAME).required(true).schema(new StringSchema());
	}

	@Override
	public OpenAPI read(Set<Class<?>> classes, Map<String, Object> resources) {
		OpenAPI result = super.read(classes, resources);
		Map<String, List<Method>> calls = new LinkedHashMap<String, List<Method>>();
		for (Method method : operations.keySet()) {
			String httpMethod = ReaderUtils.extractOperationMethod(method, OpenAPIExtensions.chain());
			if (httpMethod != null) {
				calls.computeIfAbsent(httpMethod + " " + getPath(method), key -> new ArrayList<Method>()).add(method);
			}
		}
		for (List<Method> methods : calls.values()) {
			if (methods.size() > 1) {
				separateOperations(result, methods);
			}
		}
		// the groups of the operations
		result.setTags(operations.values().stream().flatMap(operation -> operation.getTags().stream()).distinct().sorted().map(name -> new Tag().name(name))
				.collect(Collectors.toList()));
		result.getComponents().getSchemas().values().forEach(RestApiReader::setByteArrays);
		return result;
	}

	/**
	 * Swagger takes a byte[] for a base64 string, but Gson reads and writes it as an array of numbers (see GsonMessageBodyHandler).
	 */
	private static void setByteArrays(Schema<?> model) {
		if (model.getProperties() != null) {
			model.getProperties().replaceAll((name, property) -> property instanceof ByteArraySchema
					? new ArraySchema().items(new IntegerSchema().minimum(BigDecimal.valueOf(Byte.MIN_VALUE)).maximum(BigDecimal.valueOf(Byte.MAX_VALUE)))
					: property);
		}
	}

	/**
	 * The methods with the same path and HTTP method.
	 */
	private void separateOperations(OpenAPI openApi, List<Method> methods) {
		String path = getPath(methods.get(0));
		PathItem.HttpMethod httpMethod = PathItem.HttpMethod.valueOf(ReaderUtils.extractOperationMethod(methods.get(0), OpenAPIExtensions.chain()).toUpperCase());
		Operation operation = null;
		for (Method method : methods) {
			if (isMultipart(method)) {
				String operationId = method.getName();
				openApi.getPaths().computeIfAbsent(path + PATH_DELIMITER, key -> new PathItem()).operation(httpMethod, operations.get(method)
						.operationId(operationId.endsWith(MULTIPART_OPERATION_ID_SUFFIX) ? operationId : operationId + MULTIPART_OPERATION_ID_SUFFIX));
			} else if (operation == null) {
				operation = operations.get(method).operationId(method.getName());
				openApi.getPaths().get(path).operation(httpMethod, operation);
			} else {
				addContents(operation.getResponses(), operations.get(method).getResponses());
			}
		}
	}

	private static void addContents(ApiResponses responses, ApiResponses otherResponses) {
		for (Map.Entry<String, ApiResponse> otherResponse : otherResponses.entrySet()) {
			ApiResponse response = responses.putIfAbsent(otherResponse.getKey(), otherResponse.getValue());
			if (response != null) {
				otherResponse.getValue().getContent().forEach((mediaType, content) -> response.getContent().putIfAbsent(SERVER_QUALITY_REGEXP.matcher(mediaType).replaceFirst(""), content));
			}
		}
	}

	@Override
	public Operation parseMethod(Method method, List<Parameter> globalParameters, Produces methodProduces, Produces classProduces, Consumes methodConsumes,
			Consumes classConsumes, List<SecurityRequirement> classSecurityRequirements, Optional<ExternalDocumentation> classExternalDocs, Set<String> classTags,
			List<Server> classServers, boolean isSubresource, RequestBody parentRequestBody, ApiResponses parentResponses, JsonView jsonViewAnnotation,
			io.swagger.v3.oas.annotations.responses.ApiResponse[] classResponses, AnnotatedMethod annotatedMethod) {
		Operation result = super.parseMethod(method, globalParameters, methodProduces, classProduces, methodConsumes, classConsumes, classSecurityRequirements,
				classExternalDocs, classTags, classServers, isSubresource, parentRequestBody, parentResponses, jsonViewAnnotation, classResponses, annotatedMethod);
		if (void.class.equals(method.getReturnType())) {
			result.setResponses(new ApiResponses().addApiResponse(NO_CONTENT, new ApiResponse()));
		}
		result.getResponses().values().forEach(response -> response.setDescription(SUCCESSFUL_OPERATION));
		operations.put(method, result);
		return result;
	}

	/**
	 * The parts of an upload as the client sends them, not the classes Jersey hands them over with.
	 */
	@Override
	protected ResolvedParameter getParameters(Type type, List<Annotation> annotations, Operation operation, Consumes classConsumes, Consumes methodConsumes,
			JsonView jsonViewAnnotation) {
		Class<?> parameterClass = TypeFactory.defaultInstance().constructType(type).getRawClass();
		ResolvedParameter result = new ResolvedParameter();
		if (FormDataMultiPart.class.equals(parameterClass)) {
			// see InputFieldValueFileParts: the files are "data_<n>"
			Parameter json = createJsonPart();
			result.requestBody = new Parameter().required(true)
					.schema(new ObjectSchema().addProperty(json.getName(), json.getSchema()).addRequiredItem(json.getName()).additionalProperties(new BinarySchema()));
			return result;
		}
		for (Annotation annotation : annotations) {
			if (annotation instanceof FormDataParam) {
				// the file has more than one parameter: content, type and name
				String name = ((FormDataParam) annotation).value();
				if (InputFieldValueFileParts.JSON_PART_NAME.equals(name)) {
					result.formParameters.add(createJsonPart());
				} else if (InputStream.class.equals(parameterClass)) {
					result.formParameters.add(new Parameter().name(name).schema(new BinarySchema()));
				}
				return result;
			}
		}
		return super.getParameters(type, annotations, operation, classConsumes, methodConsumes, jsonViewAnnotation);
	}
}
