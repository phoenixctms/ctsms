package org.phoenixctms.ctsms.web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import org.phoenixctms.ctsms.util.Logging;

/**
 * Sets up the logging (ctsms-logging.properties, java.util.logging routed to it in Tomcat) when the web application starts,
 * and takes it down again when it stops. It is the first listener in web.xml, so it runs before the others and
 * before JSF, Jersey and Spring start.
 */
public class LoggingListener implements ServletContextListener {

	@Override
	public void contextInitialized(ServletContextEvent event) {
		Logging.initWebApplication();
	}

	@Override
	public void contextDestroyed(ServletContextEvent event) {
		Logging.shutdown();
	}
}
