package org.phoenixctms.ctsms.web.jersey.resource.trial;

import java.util.Collection;

import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.POST;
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
import org.phoenixctms.ctsms.vo.ECRFFieldValueJsonVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValuesOutVO;
import org.phoenixctms.ctsms.vo.ECRFPDFVO;
import org.phoenixctms.ctsms.vo.ECRFStatusEntryVO;
import org.phoenixctms.ctsms.web.jersey.resource.PSFUriPart;
import org.phoenixctms.ctsms.web.jersey.resource.Page;
import org.phoenixctms.ctsms.web.jersey.wrapper.JsValuesOutVOPage;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "trial")
@Path("/ecrfstatusentry")
public class EcrfStatusEntryResource {

	@Context
	AuthenticationVO auth;

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/{ecrfId}/ecrffieldvalues")
	public Collection<ECRFFieldValueOutVO> clearEcrfFieldValues(@PathParam("listEntryId") Long listEntryId,
			@PathParam("ecrfId") Long ecrfId, @QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex,
			@QueryParam("ecrf_status_entry_id") Long ecrfStatusEntryId, @QueryParam("section") String section)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().clearEcrfFieldValues(auth, listEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId, section);
	}
	//@GET
	//@Produces({ MediaType.APPLICATION_JSON })
	//@Path("{listEntryId}/ecrffieldvalue/{ecrfFieldId}")
	//public JsValuesOutVOPage<ECRFFieldValueOutVO, ECRFFieldValueJsonVO> getEcrfFieldValue(
	//		@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfFieldId") Long ecrfFieldId, 
	//		@QueryParam("visit_id") Long visitId)
	//		throws AuthenticationException, AuthorisationException, ServiceException {
	//	ECRFFieldValuesOutVO values = WebUtil.getServiceLocator().getTrialService().getEcrfFieldValue(auth, listEntryId, ecrfFieldId, null);
	//	return new JsValuesOutVOPage<ECRFFieldValueOutVO, ECRFFieldValueJsonVO>(values.getPageValues(), values.getJsValues(), null);
	//}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/ecrffieldvalue/{ecrfFieldId}") ///{index}")
	public JsValuesOutVOPage<ECRFFieldValueOutVO, ECRFFieldValueJsonVO> getEcrfFieldValue(
			@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfFieldId") Long ecrfFieldId,
			@QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex, @QueryParam("index") Long index)
			throws AuthenticationException, AuthorisationException, ServiceException {
		ECRFFieldValuesOutVO values = WebUtil.getServiceLocator().getTrialService().getEcrfFieldValue(auth, listEntryId, visitId, repeatIndex, ecrfFieldId, index);
		return new JsValuesOutVOPage<ECRFFieldValueOutVO, ECRFFieldValueJsonVO>(values.getPageValues(), values.getJsValues(), null);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/{ecrfId}/ecrffieldvalues")
	public JsValuesOutVOPage<ECRFFieldValueOutVO, ECRFFieldValueJsonVO> getEcrfFieldValues(@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfId") Long ecrfId,
			@QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex, @QueryParam("load_all_js_values") Boolean loadAllJsValues, @QueryParam("query") String query, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf = new PSFUriPart(uriInfo, "visit_id", "repeat_index", "load_all_js_values", "query");
		ECRFFieldValuesOutVO values = WebUtil.getServiceLocator().getTrialService().getEcrfFieldValues(auth, listEntryId, ecrfId, visitId, repeatIndex, true,
				loadAllJsValues == null ? false : loadAllJsValues.booleanValue(), query, psf);
		return new JsValuesOutVOPage<ECRFFieldValueOutVO, ECRFFieldValueJsonVO>(values.getPageValues(), values.getJsValues(), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/{ecrfId}/ecrffieldvalues/maxindex")
	public Long getEcrfFieldValuesSectionMaxIndex(@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfId") Long ecrfId,
			@QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex, @QueryParam("section") String section)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().getEcrfFieldValuesSectionMaxIndex(auth, listEntryId, ecrfId, visitId, repeatIndex, section);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/{ecrfId}/maxrepeatindex")
	public Long getEcrfMaxRepeatIndex(@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfId") Long ecrfId,
			@QueryParam("visit_id") Long visitId)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().getEcrfMaxRepeatIndex(auth, listEntryId, ecrfId, visitId);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("tosign")
	public Page<ECRFStatusEntryVO> getEcrfStatusEntriesToSign(@QueryParam("trial_id") Long trialId, @QueryParam("department_id") Long departmentId, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf = new PSFUriPart(uriInfo, "trial_id");
		return new Page<ECRFStatusEntryVO>(WebUtil.getServiceLocator().getTrialService().getEcrfStatusEntriesToSign(auth, trialId, departmentId, psf), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/{ecrfId}")
	public ECRFStatusEntryVO getEcrfStatusEntry(@PathParam("listEntryId") Long listEntryId,
			@PathParam("ecrfId") Long ecrfId, @QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().getEcrfStatusEntry(auth, listEntryId, ecrfId, visitId, repeatIndex);
	}

	@GET
	@Path("{listEntryId}/ecrfpdf/{ecrfId}")
	public Response renderEcrf(@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfId") Long ecrfId,
			@QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex, @QueryParam("blank") Boolean blank) throws AuthenticationException,
			AuthorisationException, ServiceException {
		ECRFPDFVO vo = WebUtil.getServiceLocator().getTrialService().renderEcrf(auth, listEntryId, ecrfId, visitId, repeatIndex, null, blank != null && blank.booleanValue());
		// http://stackoverflow.com/questions/9204287/how-to-return-a-png-image-from-jersey-rest-service-method-to-the-browser
		// non-streamed
		ResponseBuilder response = Response.ok(vo.getDocumentDatas(), vo.getContentType().getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, vo.getSize());
		return response.build();
	}

	@HEAD
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/ecrfpdf/{ecrfId}")
	public ECRFPDFVO renderEcrfHead(@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfId") Long ecrfId,
			@QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex, @QueryParam("blank") Boolean blank) throws AuthenticationException, AuthorisationException, ServiceException {
		ECRFPDFVO result = WebUtil.getServiceLocator().getTrialService().renderEcrf(auth, listEntryId, ecrfId, visitId, repeatIndex, null, blank != null && blank.booleanValue());
		result.setDocumentDatas(null);
		return result;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/ecrfpdf/{ecrfId}/head")
	public ECRFPDFVO renderEcrfVO(@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfId") Long ecrfId,
			@QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex, @QueryParam("blank") Boolean blank) throws AuthenticationException, AuthorisationException, ServiceException {
		ECRFPDFVO result = WebUtil.getServiceLocator().getTrialService().renderEcrf(auth, listEntryId, ecrfId, visitId, repeatIndex, null, blank != null && blank.booleanValue());
		result.setDocumentDatas(null);
		return result;
	}

	@GET
	@Path("{listEntryId}/ecrfpdf")
	public Response renderEcrfs(@PathParam("listEntryId") Long listEntryId,
			@QueryParam("done") Boolean done, @QueryParam("blank") Boolean blank) throws AuthenticationException, AuthorisationException, ServiceException {
		ECRFPDFVO vo = WebUtil.getServiceLocator().getTrialService().renderEcrfs(auth, null, listEntryId, null, null, null, null, null, done, null, null, null, blank != null && blank.booleanValue());
		// http://stackoverflow.com/questions/9204287/how-to-return-a-png-image-from-jersey-rest-service-method-to-the-browser
		// non-streamed
		ResponseBuilder response = Response.ok(vo.getDocumentDatas(), vo.getContentType().getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, vo.getSize());
		return response.build();
	}

	@HEAD
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/ecrfpdf")
	public ECRFPDFVO renderEcrfsHead(@PathParam("listEntryId") Long listEntryId,
			@QueryParam("done") Boolean done, @QueryParam("blank") Boolean blank) throws AuthenticationException, AuthorisationException, ServiceException {
		ECRFPDFVO result = WebUtil.getServiceLocator().getTrialService().renderEcrfs(auth, null, listEntryId, null, null, null, null, null, done, null, null, null, blank != null && blank.booleanValue());
		result.setDocumentDatas(null);
		return result;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/ecrfpdf/head")
	public ECRFPDFVO renderEcrfsVO(@PathParam("listEntryId") Long listEntryId,
			@QueryParam("done") Boolean done, @QueryParam("blank") Boolean blank) throws AuthenticationException, AuthorisationException, ServiceException {
		ECRFPDFVO result = WebUtil.getServiceLocator().getTrialService().renderEcrfs(auth, null, listEntryId, null, null, null, null, null, done, null, null, null, blank != null && blank.booleanValue());
		result.setDocumentDatas(null);
		return result;
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/{ecrfId}")
	public ECRFStatusEntryVO deleteEcrfStatusEntry(@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfId") Long ecrfId,
			@QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex, @QueryParam("ecrf_status_entry_id") Long ecrfStatusEntryId)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().deleteEcrfStatusEntry(auth, listEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId);
	}

	@POST
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/{ecrfId}")
	public ECRFStatusEntryVO setEcrfStatusEntry(@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfId") Long ecrfId,
			@QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex, @QueryParam("ecrf_status_entry_id") Long ecrfStatusEntryId,
			@QueryParam("version") Long version, @QueryParam("ecrf_status_type_id") Long ecrfStatusTypeId,
			@QueryParam("proband_list_status_entry_id") Long probandListStatusEntryId)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().setEcrfStatusEntry(auth, listEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId, version, ecrfStatusTypeId, probandListStatusEntryId);
	}

	@POST
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{listEntryId}/{ecrfId}/validate")
	public ECRFStatusEntryVO validateEcrf(@PathParam("listEntryId") Long listEntryId, @PathParam("ecrfId") Long ecrfId,
			@QueryParam("visit_id") Long visitId, @QueryParam("repeat_index") Long repeatIndex, @QueryParam("ecrf_status_entry_id") Long ecrfStatusEntryId)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().validateEcrf(auth, listEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId);
	}
}