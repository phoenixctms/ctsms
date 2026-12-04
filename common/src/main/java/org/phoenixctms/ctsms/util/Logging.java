package org.phoenixctms.ctsms.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Properties;
import java.util.logging.Handler;
import java.util.logging.Level;

import org.apache.log4j.LogManager;
import org.apache.log4j.PropertyConfigurator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.bridge.SLF4JBridgeHandler;

/**
 * The logging setup of all ctsms programs (web application, dbtool).
 * <p>
 * The configuration is the classpath ctsms-logging.properties (core), with the keys of a
 * ctsms-logging.properties in the CTSMS_PROPERTIES directories on top, like the other ctsms-*.properties.
 * java.util.logging (JSF, PrimeFaces, Jersey, ...) is routed to the same log4j configuration, and the levels
 * of its loggers are taken from the log4j.logger.* keys.
 * <p>
 * {@link #init()} has to run before anything logs: the configuration file is not named log4j.properties,
 * so log4j does not configure itself.
 * <p>
 * java.util.logging is only routed where its root logger belongs to ctsms: in dbtool (own JVM) and in Tomcat, which
 * gives each web application its own (JULI). In other servers (e.g. Payara) the root logger and its handlers are the
 * server's, so java.util.logging is left to the server's log there.
 */
public final class Logging {

	public static final String CONFIGURATION_FILE_NAME = "ctsms-logging.properties";
	private static final String ROOT_LOGGER_KEY = "log4j.rootLogger";
	private static final String LOGGER_KEY_PREFIX = "log4j.logger.";
	private static final String TOMCAT_LOG_MANAGER = "org.apache.juli.ClassLoaderLogManager";
	private static boolean initialized = false;
	private static boolean julRouted = false;
	private static final ArrayList<Handler> julRootHandlers = new ArrayList<Handler>();
	private static Level julRootLevel = null;
	// java.util.logging holds its loggers weakly, so a level set on one would get lost with it:
	private static final ArrayList<java.util.logging.Logger> julLoggers = new ArrayList<java.util.logging.Logger>();

	private static Level getJulLevel(String log4jLevelAndAppenders) {
		String level = log4jLevelAndAppenders.split(",", 2)[0].trim().toUpperCase();
		if ("ALL".equals(level)) {
			return Level.ALL;
		} else if ("TRACE".equals(level)) {
			return Level.FINEST;
		} else if ("DEBUG".equals(level)) {
			// the bridge passes FINE and FINER as DEBUG
			return Level.FINER;
		} else if ("INFO".equals(level)) {
			return Level.INFO;
		} else if ("WARN".equals(level)) {
			return Level.WARNING;
		} else if ("ERROR".equals(level) || "FATAL".equals(level)) {
			return Level.SEVERE;
		} else if ("OFF".equals(level)) {
			return Level.OFF;
		}
		// no level, only appenders (inherited):
		return null;
	}

	/**
	 * Configures log4j and routes java.util.logging to it, for a program with its own JVM (dbtool). Further calls do
	 * nothing until {@link #shutdown()}.
	 */
	public static void init() {
		init(true);
	}

	/**
	 * Configures log4j for the web application; java.util.logging is routed to it only in Tomcat (see above).
	 */
	public static void initWebApplication() {
		init(TOMCAT_LOG_MANAGER.equals(java.util.logging.LogManager.getLogManager().getClass().getName()));
	}

	private static synchronized void init(boolean routeJavaUtilLogging) {
		if (initialized) {
			return;
		}
		initialized = true;
		ArrayList<String> problems = new ArrayList<String>();
		Properties properties = new Properties();
		InputStream stream = Logging.class.getClassLoader().getResourceAsStream(CONFIGURATION_FILE_NAME);
		if (stream != null) {
			try {
				loadProperties(properties, stream);
			} catch (IOException e) {
				problems.add("cannot read classpath " + CONFIGURATION_FILE_NAME + ": " + e);
			}
		} else {
			problems.add("classpath " + CONFIGURATION_FILE_NAME + " not found");
		}
		// the defaults first: looking up the CTSMS_PROPERTIES directories already logs
		PropertyConfigurator.configure(properties);
		ArrayList<String> files = new ArrayList<String>();
		Iterator<String> it = FileOverloads.PROPERTIES_SEARCH_PATHS.iterator();
		while (it.hasNext()) {
			File file = new File(it.next(), CONFIGURATION_FILE_NAME);
			if (file.isFile()) {
				try {
					loadProperties(properties, new FileInputStream(file));
					files.add(file.getPath());
				} catch (IOException | SecurityException e) {
					problems.add("cannot read " + file.getPath() + ": " + e);
				}
			}
		}
		if (files.size() > 0) {
			LogManager.resetConfiguration();
			PropertyConfigurator.configure(properties);
		}
		Logger logger = LoggerFactory.getLogger(Logging.class);
		if (routeJavaUtilLogging) {
			routeJavaUtilLogging(properties);
		} else {
			logger.info("java.util.logging is left to the server ({})", java.util.logging.LogManager.getLogManager().getClass().getName());
		}
		if (files.size() > 0) {
			logger.info("logging configured with {}", files);
		}
		Iterator<String> problemsIt = problems.iterator();
		while (problemsIt.hasNext()) {
			logger.warn(problemsIt.next());
		}
	}

	private static void loadProperties(Properties properties, InputStream stream) throws IOException {
		try {
			properties.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
		} finally {
			stream.close();
		}
	}

	private static void routeJavaUtilLogging(Properties properties) {
		java.util.logging.Logger root = java.util.logging.Logger.getLogger("");
		// the console handler of WEB-INF/classes/logging.properties (Tomcat) or of the JRE (dbtool), restored by shutdown():
		Handler[] handlers = root.getHandlers();
		for (int i = 0; i < handlers.length; i++) {
			root.removeHandler(handlers[i]);
			julRootHandlers.add(handlers[i]);
		}
		julRootLevel = root.getLevel();
		SLF4JBridgeHandler.install();
		julRouted = true;
		Level rootLevel = getJulLevel(properties.getProperty(ROOT_LOGGER_KEY, "INFO"));
		// a level below INFO lets java.util.logging create a record for every FINE call, only to have it dropped:
		root.setLevel(rootLevel != null ? rootLevel : Level.INFO);
		julLoggers.add(root);
		Iterator<String> it = properties.stringPropertyNames().iterator();
		while (it.hasNext()) {
			String key = it.next();
			if (key.startsWith(LOGGER_KEY_PREFIX)) {
				Level level = getJulLevel(properties.getProperty(key));
				if (level != null) {
					java.util.logging.Logger logger = java.util.logging.Logger.getLogger(key.substring(LOGGER_KEY_PREFIX.length()));
					logger.setLevel(level);
					julLoggers.add(logger);
				}
			}
		}
	}

	/**
	 * Removes the java.util.logging route and closes the log4j appenders (web application undeploy).
	 */
	public static synchronized void shutdown() {
		if (!initialized) {
			return;
		}
		if (julRouted) {
			SLF4JBridgeHandler.uninstall();
			java.util.logging.Logger root = java.util.logging.Logger.getLogger("");
			Iterator<Handler> it = julRootHandlers.iterator();
			while (it.hasNext()) {
				root.addHandler(it.next());
			}
			root.setLevel(julRootLevel);
			julRootHandlers.clear();
			julRootLevel = null;
			julRouted = false;
		}
		julLoggers.clear();
		LogManager.shutdown();
		initialized = false;
	}

	private Logging() {
	}
}
