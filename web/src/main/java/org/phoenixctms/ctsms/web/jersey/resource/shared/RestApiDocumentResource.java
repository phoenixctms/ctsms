package org.phoenixctms.ctsms.web.jersey.resource.shared;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import org.phoenixctms.ctsms.web.jersey.RestApiDocument;

import io.swagger.v3.oas.annotations.Hidden;

/**
 * The description of the REST API, without login. An InputStream, because it is JSON already (see GsonMessageBodyHandler).
 */
@Hidden
@Path("/")
public final class RestApiDocumentResource {

	private static final String APPLICATION_YAML = "application/yaml";
	@Context
	RestApiDocument document;

	@GET
	@Path("swagger.json")
	@Produces(MediaType.APPLICATION_JSON)
	public InputStream getJson() throws Exception {
		return new ByteArrayInputStream(document.getJson());
	}

	@GET
	@Path("swagger.yaml")
	@Produces(APPLICATION_YAML)
	public InputStream getYaml() throws Exception {
		return new ByteArrayInputStream(document.getYaml());
	}
}
