package org.phoenixctms.ctsms.web.jersey;

import java.util.Collections;

import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;

import com.fasterxml.jackson.core.JsonProcessingException;

import io.swagger.v3.jaxrs2.integration.JaxrsOpenApiContext;
import io.swagger.v3.oas.integration.OpenApiConfigurationException;
import io.swagger.v3.oas.integration.SwaggerConfiguration;
import io.swagger.v3.oas.integration.api.OpenApiContext;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

/**
 * The description of the REST API in OpenAPI 3, served as swagger.json and swagger.yaml.
 */
public class RestApiDocument {

	private static final String BASIC_AUTH = "basicAuth";
	private static final String BEARER_AUTH = "bearerAuth";
	private static final String OK = "200";

	/**
	 * With the authentication schemes the REST API accepts (see AuthenticationProvider), so clients like Swagger UI offer an
	 * "Authorize" dialog.
	 */
	private static OpenAPI createOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title(Settings.getString(SettingCodes.API_TITLE, Bundle.SETTINGS, DefaultSettings.API_TITLE))
						.version(Settings.getString(SettingCodes.API_VERSION, Bundle.SETTINGS, DefaultSettings.API_VERSION))
						.contact(new Contact().email(Settings.getContactEmail())))
				.addServersItem(new Server().url(WebUtil.getHttpScheme() + "://" + WebUtil.getHttpHost() + "/" + WebUtil.REST_API_PATH))
				.components(new Components()
						.addSecuritySchemes(BASIC_AUTH, new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")
								.description("username and password of a user"))
						.addSecuritySchemes(BEARER_AUTH, new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
								.description("JWT of a user")))
				// either one applies to all operations:
				.addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH))
				.addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
	}

	private final OpenApiContext context;
	private final OpenAPI openApi;

	public RestApiDocument() {
		try {
			context = new JaxrsOpenApiContext<>()
					.openApiConfiguration(new SwaggerConfiguration()
							.openAPI(createOpenApi())
							.resourcePackages(Collections.singleton(Settings.WEB_ROOT_PACKAGE_NAME + ".jersey.resource"))
							.readerClass(RestApiReader.class.getName())
							.modelConverterClasses(Collections.singleton(ByteArrayConverter.class.getName()))
							.defaultResponseCode(OK)
							.sortOutput(true))
					.init();
		} catch (OpenApiConfigurationException e) {
			throw new IllegalStateException(e);
		}
		openApi = context.read();
	}

	public byte[] getJson() throws JsonProcessingException {
		return context.getOutputJsonMapper().writeValueAsBytes(openApi);
	}

	public byte[] getYaml() throws JsonProcessingException {
		return context.getOutputYamlMapper().writeValueAsBytes(openApi);
	}
}
