package org.phoenixctms.ctsms.web.jersey.resource.shared;

import java.io.ByteArrayInputStream;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.phoenixctms.ctsms.web.jersey.RestApiDocument;

import io.swagger.v3.oas.annotations.Hidden;

/**
 * The description of the REST API, without login.
 */
@Hidden
@Path("/swagger.{type:json|yaml}")
public final class RestApiDocumentResource {

	private static final String YAML = "yaml";
	private static final String APPLICATION_YAML = "application/yaml";
	@Context
	RestApiDocument document;

	@GET
	@Produces({ MediaType.APPLICATION_JSON, APPLICATION_YAML })
	public Response getDocument(@PathParam("type") String type) throws Exception {
		boolean yaml = YAML.equals(type);
		// as a stream, because it is JSON already (see GsonMessageBodyHandler)
		return Response.ok(new ByteArrayInputStream(yaml ? document.getYaml() : document.getJson()), yaml ? APPLICATION_YAML : MediaType.APPLICATION_JSON).build();
	}
}
