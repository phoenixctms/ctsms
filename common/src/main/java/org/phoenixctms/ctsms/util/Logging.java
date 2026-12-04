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
 */
public final class Logging {

	public static final String CONFIGURATION_FILE_NAME = "ctsms-logging.properties";
	private static final String ROOT_LOGGER_KEY = "log4j.rootLogger";
	private static final String LOGGER_KEY_PREFIX = "log4j.logger.";
	private static boolean initialized = false;
	// java.util.logging holds its loggers weakly, so a level set on one would get lost with it:
	private static final ArrayList<java.util.logging.Logger> julLoggers = new ArrayList<java.util.logging.Logger>();

	private static Level getJulLevel(String log4jLevelAndAppenders) {
		String level = log4jLevelAndAppenders.split(",", 2)[0].trim().toUpperCase();
		if ("ALL".equals(level)) {
			return Level.ALL;
		} else if ("TRACE".equals(level)) {
			return Level.FINEST;
		} else if ("DEBUG".equals(level)) {
			return Level.FINE;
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
	 * Configures log4j and routes java.util.logging to it. Further calls do nothing until {@link #shutdown()}.
	 */
	public static synchronized void init() {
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
		routeJavaUtilLogging(properties);
		Logger logger = LoggerFactory.getLogger(Logging.class);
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
		SLF4JBridgeHandler.removeHandlersForRootLogger();
		SLF4JBridgeHandler.install();
		java.util.logging.Logger root = java.util.logging.Logger.getLogger("");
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
		SLF4JBridgeHandler.uninstall();
		julLoggers.clear();
		LogManager.shutdown();
		initialized = false;
	}

	private Logging() {
	}
}
