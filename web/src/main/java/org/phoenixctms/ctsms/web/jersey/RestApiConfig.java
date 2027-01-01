package org.phoenixctms.ctsms.web.jersey;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;

import org.glassfish.jersey.media.multipart.FormDataParam;

import io.swagger.jaxrs.Reader;
import io.swagger.jaxrs.config.BeanConfig;
import io.swagger.models.Model;
import io.swagger.models.Operation;
import io.swagger.models.Swagger;
import io.swagger.models.parameters.FormParameter;
import io.swagger.models.properties.Property;
import io.swagger.util.PathUtils;

/**
 * Makes swagger.json the same at each start. The reader takes the methods of a resource class as the JVM lists them, which
 * changes from start to start, and keeps one operation per path and HTTP method.
 * <p>
 * So a call that takes JSON or multipart/form-data had one of the two forms, by chance. Swagger 2.0 has no operation with
 * both: the path has the JSON form, and the multipart form is listed with a slash at the end of the path, which is the same
 * address for JAX-RS.
 */
public class RestApiConfig extends BeanConfig {

	private static final String MULTIPART_OPERATION_ID_SUFFIX = "Multipart";
	private static final String PATH_DELIMITER = "/";
	private static final String JSON_PART = "json";

	/**
	 * The HTTP method like the names in a path of the document (get, put ..), null if the method is no operation.
	 */
	private static String getHttpMethod(Method method) {
		for (Annotation annotation : method.getAnnotations()) {
			HttpMethod httpMethod = annotation.annotationType().getAnnotation(HttpMethod.class);
			if (httpMethod != null) {
				return httpMethod.value().toLowerCase();
			}
		}
		return null;
	}

	private static String getPath(Class<?> resourceClass, Method method) {
		StringBuilder result = new StringBuilder();
		for (Path path : new Path[] { resourceClass.getAnnotation(Path.class), method.getAnnotation(Path.class) }) {
			String value = path != null ? path.value().replaceAll("^/|/$", "") : "";
			if (!value.isEmpty()) {
				result.append(PATH_DELIMITER).append(value);
			}
		}
		// without the regular expressions of the parameters, like in the document
		return PathUtils.parsePath(result.toString(), new HashMap<String, String>());
	}

	private static boolean isMultipart(Method method) {
		Consumes consumes = method.getAnnotation(Consumes.class);
		return consumes != null && Arrays.asList(consumes.value()).contains(MediaType.MULTIPART_FORM_DATA);
	}

	private static boolean hasJsonPart(Method method) {
		return Arrays.stream(method.getParameterAnnotations()).flatMap(Arrays::stream)
				.anyMatch(annotation -> annotation instanceof FormDataParam && JSON_PART.equals(((FormDataParam) annotation).value()));
	}

	/**
	 * The reader leaves out the part with the values, which the call needs, because of its type.
	 */
	private static void addJsonPart(Swagger swagger, String path, String httpMethod) {
		Operation operation = getOperation(swagger, path + PATH_DELIMITER, httpMethod);
		if (operation == null) {
			operation = getOperation(swagger, path, httpMethod);
		}
		if (operation != null && operation.getParameters().stream().noneMatch(parameter -> JSON_PART.equals(parameter.getName()))) {
			FormParameter parameter = new FormParameter().name(JSON_PART).type("string");
			parameter.setRequired(true);
			operation.getParameters().add(0, parameter);
		}
	}

	private static Operation getOperation(Swagger swagger, String path, String httpMethod) {
		io.swagger.models.Path operations = swagger.getPath(path);
		return operations != null ? getOperation(operations, httpMethod) : null;
	}

	private static Operation getOperation(io.swagger.models.Path operations, String httpMethod) {
		return operations.getOperationMap().entrySet().stream().filter(operation -> operation.getKey().name().equalsIgnoreCase(httpMethod)).map(Map.Entry::getValue).findFirst()
				.orElse(null);
	}

	/**
	 * Called with the document the classes were read into, before it is served.
	 */
	@Override
	public Swagger configure(Swagger swagger) {
		Swagger result = super.configure(swagger);
		if (result != null && result.getPaths() != null) {
			complete(result);
		}
		return result;
	}

	private void complete(Swagger swagger) {
		Reader reader = new Reader(swagger);
		for (Class<?> resourceClass : classes()) {
			// the operations of the class by path and HTTP method:
			TreeMap<String, List<Method>> operations = new TreeMap<String, List<Method>>();
			for (Method method : resourceClass.getMethods()) {
				String httpMethod = getHttpMethod(method);
				if (httpMethod != null) {
					operations.computeIfAbsent(getPath(resourceClass, method) + " " + httpMethod, key -> new ArrayList<Method>()).add(method);
				}
			}
			for (List<Method> methods : operations.values()) {
				if (methods.size() > 1) {
					separateOperations(reader, swagger, resourceClass, methods);
				}
			}
			sortOperationIds(swagger, resourceClass, operations);
			for (List<Method> methods : operations.values()) {
				methods.stream().filter(RestApiConfig::hasJsonPart).forEach(method -> addJsonPart(swagger, getPath(resourceClass, method), getHttpMethod(method)));
			}
		}
		swagger.setPaths(new TreeMap<String, io.swagger.models.Path>(swagger.getPaths()));
		if (swagger.getDefinitions() != null) {
			swagger.setDefinitions(new TreeMap<String, Model>(swagger.getDefinitions()));
			for (Model definition : swagger.getDefinitions().values()) {
				sort(definition.getProperties());
			}
		}
	}

	/**
	 * The map keeps the order in which the properties are added.
	 */
	private static void sort(Map<String, Property> properties) {
		if (properties != null) {
			TreeMap<String, Property> sorted = new TreeMap<String, Property>(properties);
			properties.clear();
			properties.putAll(sorted);
		}
	}

	/**
	 * The methods with the same path and HTTP method.
	 */
	private static void separateOperations(Reader reader, Swagger swagger, Class<?> resourceClass, List<Method> methods) {
		Method multipartMethod = methods.stream().filter(RestApiConfig::isMultipart).findFirst().orElse(null);
		Method method = methods.stream().filter(otherMethod -> !isMultipart(otherMethod)).findFirst().orElse(null);
		if (method == null) {
			return;
		}
		String path = getPath(resourceClass, method);
		String httpMethod = getHttpMethod(method);
		// whichever of them it is:
		Operation listed = getOperation(swagger, path, httpMethod);
		if (listed == null) {
			return;
		}
		if (multipartMethod == null) {
			// they differ in what they return: the first by name
			method = methods.stream().min(Comparator.comparing(Method::getName)).get();
			swagger.getPath(path).set(httpMethod, read(reader, method, listed, method.getName()));
			return;
		}
		String multipartPath = path + PATH_DELIMITER;
		if (swagger.getPath(multipartPath) == null) {
			swagger.path(multipartPath, new io.swagger.models.Path());
		}
		swagger.getPath(path).set(httpMethod, read(reader, method, listed, method.getName()));
		String operationId = multipartMethod.getName();
		swagger.getPath(multipartPath).set(httpMethod,
				read(reader, multipartMethod, listed, operationId.endsWith(MULTIPART_OPERATION_ID_SUFFIX) ? operationId : operationId + MULTIPART_OPERATION_ID_SUFFIX));
	}

	private static Operation read(Reader reader, Method method, Operation listed, String operationId) {
		Operation result = reader.parseMethod(method);
		// of the class, not of the method:
		result.setTags(listed.getTags());
		result.setOperationId(operationId);
		return result;
	}

	/**
	 * Methods of a class with the same name have numbered ids: in the order of their paths.
	 */
	private static void sortOperationIds(Swagger swagger, Class<?> resourceClass, TreeMap<String, List<Method>> operations) {
		TreeMap<String, List<Operation>> overloads = new TreeMap<String, List<Operation>>();
		for (List<Method> methods : operations.values()) {
			Method method = methods.get(0);
			Operation operation = methods.size() == 1 ? getOperation(swagger, getPath(resourceClass, method), getHttpMethod(method)) : null;
			if (operation != null) {
				overloads.computeIfAbsent(method.getName(), key -> new ArrayList<Operation>()).add(operation);
			}
		}
		for (List<Operation> overload : overloads.values()) {
			List<String> operationIds = new ArrayList<String>();
			for (Operation operation : overload) {
				operationIds.add(operation.getOperationId());
			}
			operationIds.sort(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));
			Iterator<String> it = operationIds.iterator();
			for (Operation operation : overload) {
				operation.setOperationId(it.next());
			}
		}
	}
}
