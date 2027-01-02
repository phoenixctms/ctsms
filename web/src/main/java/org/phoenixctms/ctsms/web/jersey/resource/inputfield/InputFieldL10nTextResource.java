package org.phoenixctms.ctsms.web.jersey.resource.inputfield;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.phoenixctms.ctsms.vo.BundleTextOutVO;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The input field localization texts (one .properties text per bundle and language), like the input field "Multi-language (L10n)" tab.
 * PUT takes the whole text with the version and text it was based on: changed keys are merged when somebody saved meanwhile.
 */
@Tag(name = "inputfield")
@Path("/inputfieldl10ntext")
public class InputFieldL10nTextResource {

	@Context
	AuthenticationVO auth;

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{bundle}/{locale}")
	public BundleTextOutVO getInputFieldL10nText(@PathParam("bundle") TextBundle bundle, @PathParam("locale") String locale)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getInputFieldService().getInputFieldL10nText(auth, bundle, locale);
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public BundleTextOutVO setInputFieldL10nText(BundleTextInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getInputFieldService().setInputFieldL10nText(auth, in);
	}
}
