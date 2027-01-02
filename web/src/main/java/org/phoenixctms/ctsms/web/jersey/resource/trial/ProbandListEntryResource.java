package org.phoenixctms.ctsms.web.jersey.resource.trial;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.ResponseBuilder;
import jakarta.ws.rs.core.UriInfo;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueJsonVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValuesOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagsPDFVO;
import org.phoenixctms.ctsms.vo.ProbandListStatusEntryOutVO;
import org.phoenixctms.ctsms.web.jersey.resource.PSFUriPart;
import org.phoenixctms.ctsms.web.jersey.resource.Page;
import org.phoenixctms.ctsms.web.jersey.wrapper.JsValuesOutVOPage;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "trial")
@Path("/probandlistentry")
public class ProbandListEntryResource {

	@Context
	AuthenticationVO auth;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public ProbandListEntryOutVO addProbandListEntry(ProbandListEntryInVO in, @QueryParam("randomize") Boolean randomize, @QueryParam("createProband") Boolean createProband)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().addProbandListEntry(auth, createProband != null ? createProband.booleanValue() : false, false, randomize, in);
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("signup")
	public ProbandListEntryOutVO addProbandListEntrySignup(ProbandListEntryInVO in, @QueryParam("randomize") Boolean randomize, @QueryParam("createProband") Boolean createProband)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().addProbandListEntry(auth, createProband != null ? createProband.booleanValue() : false, true, randomize, in);
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id: \\d+}") // same template as the GET below, else Jersey matches the more specific regex GET and answers 405
	public ProbandListEntryOutVO deleteProbandListEntry(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().deleteProbandListEntry(auth, id);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id: \\d+}")
	public ProbandListEntryOutVO getProbandListEntry(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().getProbandListEntry(auth, id);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{beacon: [0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
	public ProbandListEntryOutVO findProbandListEntry(@PathParam("beacon") String beacon) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().findProbandListEntry(auth, beacon);
	}

	@PUT
	@Path("{beacon}/resetbeacon")
	public void resetProbandListEntry(@PathParam("beacon") String beacon) throws AuthenticationException, AuthorisationException, ServiceException {
		WebUtil.getServiceLocator().getTrialService().resetProbandListEntryBeacon(auth, beacon);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	public Page<ProbandListEntryOutVO> getProbandListEntryList(@Context UriInfo uriInfo) throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<ProbandListEntryOutVO>(
				WebUtil.getServiceLocator().getTrialService().getProbandListEntryList(auth, null, null, null, null, true, psf = new PSFUriPart(uriInfo)),
				psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/tagvalue/{tagId}")
	public JsValuesOutVOPage<ProbandListEntryTagValueOutVO, ProbandListEntryTagValueJsonVO> getProbandListEntryTagValue(@PathParam("id") Long id, @PathParam("tagId") Long tagId)
			throws AuthenticationException, AuthorisationException, ServiceException {
		ProbandListEntryTagValuesOutVO values = WebUtil.getServiceLocator().getTrialService()
				.getProbandListEntryTagValue(auth, id, tagId);
		return new JsValuesOutVOPage<ProbandListEntryTagValueOutVO, ProbandListEntryTagValueJsonVO>(values.getPageValues(), values.getJsValues(), null);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/tagvalues")
	public JsValuesOutVOPage<ProbandListEntryTagValueOutVO, ProbandListEntryTagValueJsonVO> getProbandListEntryTagValues(@PathParam("id") Long id,
			@QueryParam("sort") Boolean sort, @QueryParam("load_all_js_values") Boolean loadAllJsValues, @QueryParam("query") String query, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf = new PSFUriPart(uriInfo, "sort", "load_all_js_values", "query");
		ProbandListEntryTagValuesOutVO values = WebUtil.getServiceLocator().getTrialService()
				.getProbandListEntryTagValues(auth, id, sort == null ? true : sort.booleanValue(), loadAllJsValues == null ? false : loadAllJsValues.booleanValue(), query, psf);
		return new JsValuesOutVOPage<ProbandListEntryTagValueOutVO, ProbandListEntryTagValueJsonVO>(values.getPageValues(), values.getJsValues(), psf);
	}

	@GET
	@Path("{id}/tagvalues/pdf")
	public Response renderProbandListEntryTags(@PathParam("id") Long id, @QueryParam("blank") Boolean blank)
			throws AuthenticationException, AuthorisationException, ServiceException {
		ProbandListEntryTagsPDFVO vo = renderProbandListEntryTagsPDF(id, blank);
		// non-streamed
		ResponseBuilder response = Response.ok(vo.getDocumentDatas(), vo.getContentType().getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, vo.getSize());
		return response.build();
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/tagvalues/pdf/head")
	public ProbandListEntryTagsPDFVO renderProbandListEntryTagsHead(@PathParam("id") Long id, @QueryParam("blank") Boolean blank)
			throws AuthenticationException, AuthorisationException, ServiceException {
		ProbandListEntryTagsPDFVO result = renderProbandListEntryTagsPDF(id, blank);
		result.setDocumentDatas(null);
		return result;
	}

	private ProbandListEntryTagsPDFVO renderProbandListEntryTagsPDF(Long id, Boolean blank) throws AuthenticationException, AuthorisationException, ServiceException {
		ProbandListEntryOutVO listEntry = WebUtil.getServiceLocator().getTrialService().getProbandListEntry(auth, id);
		return WebUtil.getServiceLocator().getTrialService().renderProbandListEntryTags(auth, listEntry.getTrial().getId(), listEntry.getProband().getId(),
				blank != null && blank.booleanValue());
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/laststatus")
	public ProbandListStatusEntryOutVO getProbandListStatusEntryList(@PathParam("id") Long id)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().getProbandListEntry(auth, id).getLastStatus();
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/status")
	public Page<ProbandListStatusEntryOutVO> getProbandListStatusEntryList(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<ProbandListStatusEntryOutVO>(WebUtil.getServiceLocator().getTrialService().getProbandListStatusEntryList(auth, id, psf = new PSFUriPart(uriInfo)), psf);
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public ProbandListEntryOutVO updateProbandListEntry(ProbandListEntryInVO in, @QueryParam("randomize") Boolean randomize)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().updateProbandListEntry(auth, in, null, randomize);
	}
}