package org.phoenixctms.ctsms.web.jersey;

import org.glassfish.jersey.internal.inject.AbstractBinder;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.glassfish.jersey.message.MessageProperties;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.web.jersey.provider.AuthenticationProvider;
import org.phoenixctms.ctsms.web.util.Settings;

public class Application extends ResourceConfig {

	public Application() {
		packages(Settings.WEB_ROOT_PACKAGE_NAME + ".jersey");
		register(MultiPartFeature.class);
		RestApiDocument document = new RestApiDocument();
		register(new AbstractBinder() {

			@Override
			protected void configure() {
				bindFactory(AuthenticationProvider.class).to(AuthenticationVO.class);
				bind(document).to(RestApiDocument.class);
			}
		});
		// GsonMessageBodyHandler writes all JSON, also a String:
		property(MessageProperties.LEGACY_WORKERS_ORDERING, true);
		// an error without body stays without one, no error page of the web application:
		property(ServerProperties.RESPONSE_SET_STATUS_OVER_SEND_ERROR, true);
	}
}
