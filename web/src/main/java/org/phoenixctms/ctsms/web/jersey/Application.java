package org.phoenixctms.ctsms.web.jersey;

import org.glassfish.jersey.internal.inject.AbstractBinder;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.glassfish.jersey.message.MessageProperties;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.web.jersey.provider.AuthenticationProvider;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.jaxrs.config.BeanConfig;
import io.swagger.jaxrs.listing.ApiListingResource;
import io.swagger.jaxrs.listing.SwaggerSerializers;

public class Application extends ResourceConfig {

	public Application() {
		packages(Settings.WEB_ROOT_PACKAGE_NAME + ".jersey");
		register(MultiPartFeature.class);
		register(ApiListingResource.class);
		register(SwaggerSerializers.class);
		register(new AbstractBinder() {

			@Override
			protected void configure() {
				bindFactory(AuthenticationProvider.class).to(AuthenticationVO.class);
			}
		});
		// GsonMessageBodyHandler writes all JSON, also a String:
		property(MessageProperties.LEGACY_WORKERS_ORDERING, true);
		// an error without body stays without one, no error page of the web application:
		property(ServerProperties.RESPONSE_SET_STATUS_OVER_SEND_ERROR, true);
		BeanConfig beanConfig = new RestApiConfig();
		beanConfig.setSchemes(new String[] { WebUtil.getHttpScheme() });
		beanConfig.setHost(WebUtil.getHttpHost());
		beanConfig.setBasePath("/" + WebUtil.REST_API_PATH);
		beanConfig.setTitle(Settings.getString(SettingCodes.API_TITLE, Bundle.SETTINGS, DefaultSettings.API_TITLE));
		beanConfig.setVersion(Settings.getString(SettingCodes.API_VERSION, Bundle.SETTINGS, DefaultSettings.API_VERSION));
		beanConfig.setContact(Settings.getContactEmail());
		beanConfig.setResourcePackage(Settings.WEB_ROOT_PACKAGE_NAME + ".jersey.resource");
		beanConfig.setScan(true);
	}
}
