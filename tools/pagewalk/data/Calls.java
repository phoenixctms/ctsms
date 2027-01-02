import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Runs the service calls of a file (written by fill.py) with the libraries of the deployed application:
 *   Calls <calls.jsonl> <ids.json>
 * One call per line: {"s":"trial","m":"addVisit","vo":{...},"a":{"name":value},"save":"visit","u":"user","p":"password"}
 *   vo    the value object argument (the first parameter whose type ends with InVO), by property name
 *   a     other arguments by parameter name; what is missing is null, 0 or false
 *   save  keeps the id of the result; "$visit" is that id in a later call, "${visit}" within a text
 * or a statement: {"sql":"update ..."}, or ids known before: {"ids":{"department":1}}. Lines that fail are printed, the others go on. The saved ids go to ids.json.
 */
public class Calls {

	private static final String[] SERVICES = { "inventory", "staff", "course", "trial", "proband", "massMail", "user", "inputField", "department", "journal", "file",
			"hyperlink", "job", "search", "selectionSet", "tools" };
	private static final Pattern VARIABLE = Pattern.compile("\\$\\{([^}]+)\\}");
	private static final Map<String, Object> ids = new TreeMap<String, Object>();

	private static Object id(String name) {
		Object o = ids.get(name);
		if (o == null) {
			throw new IllegalStateException("no id " + name);
		}
		return o;
	}

	private static String text(String s) {
		return VARIABLE.matcher(s).replaceAll(m -> String.valueOf(id(m.group(1))));
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private static Object convert(JsonElement v, Type t) throws Exception {
		Class<?> c = t instanceof ParameterizedType ? (Class<?>) ((ParameterizedType) t).getRawType() : (Class<?>) t;
		if (v == null || v.isJsonNull()) {
			if (c == boolean.class) {
				return false;
			}
			if (c == int.class) {
				return 0;
			}
			return c == long.class ? 0L : null;
		}
		if (v.isJsonPrimitive() && v.getAsJsonPrimitive().isString() && v.getAsString().matches("\\$[\\w.]+")) {
			return id(v.getAsString().substring(1));
		}
		if (c == Long.class || c == long.class) {
			return v.getAsLong();
		} else if (c == Integer.class || c == int.class) {
			return v.getAsInt();
		} else if (c == Double.class || c == double.class) {
			return v.getAsDouble();
		} else if (c == Boolean.class || c == boolean.class) {
			return v.getAsBoolean();
		} else if (c == String.class) {
			return text(v.getAsString());
		} else if (c == Date.class) {
			return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(v.getAsString());
		} else if (c == byte[].class) {
			return Base64.getDecoder().decode(v.getAsString());
		} else if (c.isEnum()) {
			return Enum.valueOf((Class) c, v.getAsString());
		} else if (Collection.class.isAssignableFrom(c)) {
			Collection<Object> result = List.class.isAssignableFrom(c) ? new ArrayList<Object>() : new LinkedHashSet<Object>();
			Type element = ((ParameterizedType) t).getActualTypeArguments()[0];
			for (JsonElement e : v.getAsJsonArray()) {
				result.add(convert(e, element));
			}
			return result;
		}
		Constructor<?> constructor = c.getConstructor();
		Object o = constructor.newInstance();
		for (Map.Entry<String, JsonElement> e : v.getAsJsonObject().entrySet()) {
			Method setter = null;
			for (Method m : c.getMethods()) {
				if (m.getParameterCount() == 1 && m.getName().equalsIgnoreCase("set" + e.getKey())) {
					setter = m;
				}
			}
			if (setter == null) {
				throw new IllegalArgumentException("no property " + e.getKey() + " in " + c.getSimpleName());
			}
			setter.invoke(o, convert(e.getValue(), setter.getGenericParameterTypes()[0]));
		}
		return o;
	}

	private static String[] names(Method m) throws Exception {
		for (java.lang.annotation.Annotation a : m.getAnnotations()) {
			if (a.annotationType().getSimpleName().equals("MethodParameterNames")) {
				return (String[]) a.annotationType().getMethod("value").invoke(a);
			}
		}
		return new String[0];
	}

	private static Object call(Object service, String serviceName, JsonObject c) throws Throwable {
		String name = c.get("m").getAsString();
		JsonObject a = c.has("a") ? c.getAsJsonObject("a") : new JsonObject();
		Method method = null;
		for (Class<?> i : service.getClass().getInterfaces()) {
			if (i.getSimpleName().equalsIgnoreCase(serviceName + "Service")) {
				for (Method m : i.getMethods()) {
					if (m.getName().equals(name) && new HashSet<String>(Arrays.asList(names(m))).containsAll(a.keySet())
							&& (method == null || m.getParameterCount() < method.getParameterCount())) {
						method = m;
					}
				}
			}
		}
		if (method == null) {
			throw new IllegalArgumentException("no method " + serviceName + "." + name + " " + a.keySet());
		}
		String user = c.has("u") ? c.get("u").getAsString() : "walk";
		String password = c.has("p") ? c.get("p").getAsString() : "walk-password";
		String[] names = names(method);
		Type[] types = method.getGenericParameterTypes();
		Object[] args = new Object[types.length];
		boolean vo = c.has("vo");
		for (int i = 0; i < types.length; i++) {
			if (types[i] == AuthenticationVO.class) {
				args[i] = new AuthenticationVO(user, password, null, null, "localhost", CommonUtil.EXEC_REALM, null, false, null, null, null, false, null, null, null);
			} else if (vo && types[i] instanceof Class && ((Class<?>) types[i]).getSimpleName().matches(".*(InVO|AddVO)")) {
				args[i] = convert(c.get("vo"), types[i]);
				vo = false;
			} else {
				args[i] = convert(a.get(names[i]), types[i]);
			}
		}
		try {
			return method.invoke(service, args);
		} catch (InvocationTargetException e) {
			throw e.getCause();
		}
	}

	private static void save(String name, Object result) throws Exception {
		if (result instanceof Collection) {
			result = ((Collection<?>) result).isEmpty() ? null : ((Collection<?>) result).iterator().next();
		}
		if (result != null) {
			for (String property : new String[] { "Id", "Version" }) {
				try {
					ids.put(name + (property.equals("Id") ? "" : ".version"), result.getClass().getMethod("get" + property).invoke(result));
				} catch (NoSuchMethodException e) {
					// e.g. the result of setEcrfFieldValues
				}
			}
		}
	}

	public static void main(String[] args) throws Throwable {
		ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext(new String[] { "/applicationContext-exec.xml" });
		Map<String, Object> services = new HashMap<String, Object>();
		for (String s : SERVICES) {
			services.put(s, context.getBean(s + "Service"));
		}
		org.hibernate.SessionFactory sessionFactory = context.getBean(org.hibernate.SessionFactory.class);
		javax.sql.DataSource dataSource = context.getBean(javax.sql.DataSource.class);
		int count = 0, failed = 0;
		for (String line : Files.readAllLines(Path.of(args[0]))) {
			if (line.isBlank()) {
				continue;
			}
			JsonObject c = JsonParser.parseString(line).getAsJsonObject();
			count++;
			try {
				if (c.has("ids")) {
					for (Map.Entry<String, JsonElement> e : c.getAsJsonObject("ids").entrySet()) {
						ids.put(e.getKey(), e.getValue().getAsLong());
					}
				} else if (c.has("sql")) {
					try (java.sql.Connection connection = dataSource.getConnection(); java.sql.Statement statement = connection.createStatement()) {
						statement.executeUpdate(text(c.get("sql").getAsString()));
						if (!connection.getAutoCommit()) {
							connection.commit();
						}
					}
					sessionFactory.getCache().evictAllRegions();
				} else {
					String s = c.get("s").getAsString();
					Object result = call(services.get(s), s, c);
					if (c.has("save")) {
						save(c.get("save").getAsString(), result);
					}
				}
			} catch (Throwable e) {
				failed++;
				System.out.println("FAILED " + e.getClass().getSimpleName() + ": " + e.getMessage() + " <- " + line.substring(0, Math.min(260, line.length())));
			}
		}
		Map<String, Object> result = new LinkedHashMap<String, Object>(ids);
		result.keySet().removeIf(k -> k.endsWith(".version"));
		Files.writeString(new File(args[1]).toPath(), new Gson().toJson(result));
		System.out.println("calls: " + count + ", failed: " + failed);
		context.close();
		System.exit(failed == 0 ? 0 : 1);
	}
}
