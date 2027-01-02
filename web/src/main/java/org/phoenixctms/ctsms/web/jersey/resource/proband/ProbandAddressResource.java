package org.phoenixctms.ctsms.web.jersey.resource.proband;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.ResponseBuilder;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.ProbandAddressInVO;
import org.phoenixctms.ctsms.vo.ProbandAddressOutVO;
import org.phoenixctms.ctsms.vo.ProbandLetterPDFVO;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "proband")
@Path("/probandaddress")
public final class ProbandAddressResource {

	@Context
	AuthenticationVO auth;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public ProbandAddressOutVO addProbandAddress(ProbandAddressInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getProbandService().addProbandAddress(auth, in);
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public ProbandAddressOutVO deleteProbandAddress(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getProbandService().deleteProbandAddress(auth, id);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public ProbandAddressOutVO getProbandAddress(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getProbandService().getProbandAddress(auth, id);
	}

	@GET
	@Path("{id}/probandletterpdf")
	public Response renderProbandLetterPDF(@PathParam("id") Long id) throws AuthenticationException,
			AuthorisationException, ServiceException {
		ProbandLetterPDFVO vo = WebUtil.getServiceLocator().getProbandService().renderProbandLetterPDF(auth, id);
		// http://stackoverflow.com/questions/9204287/how-to-return-a-png-image-from-jersey-rest-service-method-to-the-browser
		// non-streamed
		ResponseBuilder response = Response.ok(vo.getDocumentDatas(), vo.getContentType().getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, vo.getSize());
		return response.build();
	}

	@HEAD
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/probandletterpdf")
	public ProbandLetterPDFVO renderProbandLetterPDFHead(@PathParam("id") Long id)
			throws AuthenticationException, AuthorisationException, ServiceException {
		ProbandLetterPDFVO result = WebUtil.getServiceLocator().getProbandService().renderProbandLetterPDF(auth, id);
		result.setDocumentDatas(null);
		return result;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/probandletterpdf/head")
	public ProbandLetterPDFVO renderProbandLetterPDFVO(@PathParam("id") Long id)
			throws AuthenticationException, AuthorisationException, ServiceException {
		ProbandLetterPDFVO result = WebUtil.getServiceLocator().getProbandService().renderProbandLetterPDF(auth, id);
		result.setDocumentDatas(null);
		return result;
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public ProbandAddressOutVO updateProbandAddress(ProbandAddressInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getProbandService().updateProbandAddress(auth, in);
	}
}
