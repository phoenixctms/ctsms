package org.phoenixctms.ctsms.web.jersey.resource.shared;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import jakarta.ws.rs.NotFoundException;

import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CourseOutVO;
import org.phoenixctms.ctsms.vo.CriteriaOutVO;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionOutVO;
import org.phoenixctms.ctsms.vo.CriterionPropertyVO;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.IntermediateSetSummaryVO;
import org.phoenixctms.ctsms.vo.InventoryOutVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.web.jersey.index.ResourceIndex;
import org.phoenixctms.ctsms.web.jersey.resource.PSFUriPart;
import org.phoenixctms.ctsms.web.jersey.resource.Page;
import org.phoenixctms.ctsms.web.jersey.resource.ResourceUtils;
import org.phoenixctms.ctsms.web.jersey.wrapper.CriterionInVOWrapper;
import org.phoenixctms.ctsms.web.jersey.wrapper.NoShortcutSerializationWrapper;
import org.phoenixctms.ctsms.web.model.shared.search.querytext.QueryTextTools;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@Tag(name = "shared")
@Path("/search")
public final class SearchResource {

	private static final String TEXT_PLAIN_UTF8 = MediaType.TEXT_PLAIN + ";charset=UTF-8";

	@Context
	AuthenticationVO auth;
	@Context
	HttpHeaders headers;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public CriteriaOutVO addCriteria(CriterionInVOWrapper criteria) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getSearchService().addCriteria(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()));
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public CriteriaOutVO deleteCriteria(@PathParam("id") Long id, @QueryParam("force") Boolean force, @QueryParam("reason") String reason)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getSearchService()
				.deleteCriteria(auth, id, Settings.getBoolean(SettingCodes.CRITERIA_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.CRITERIA_DEFERRED_DELETE),
						force != null ? force : false, reason);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("course")
	public Page<CriteriaOutVO> getCourseCriteriaList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CriteriaOutVO>(WebUtil.getServiceLocator().getSearchService().getCriteriaList(auth, DBModule.COURSE_DB, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public CriteriaOutVO getCriteria(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getSearchService().getCriteria(auth, id);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/criterions")
	public Collection<CriterionOutVO> getCriterions(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getSearchService().getCriteria(auth, id).getCriterions();
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("department")
	public Page<CriteriaOutVO> getDepartmentCriteriaList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CriteriaOutVO>(WebUtil.getServiceLocator().getSearchService().getCriteriaList(auth, DBModule.DEPARTMENT_DB, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("inputfield")
	public Page<CriteriaOutVO> getInputFieldCriteriaList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CriteriaOutVO>(WebUtil.getServiceLocator().getSearchService().getCriteriaList(auth, DBModule.INPUT_FIELD_DB, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/intermediatesets")
	public IntermediateSetSummaryVO getIntermediateSetsByCriteria(@PathParam("id") Long id, @Context UriInfo uriInfo) throws AuthenticationException, AuthorisationException,
			ServiceException {
		return WebUtil.getServiceLocator().getSearchService().getIntermediateSetsByCriteria(auth, id, new PSFUriPart(uriInfo));
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("inventory")
	public Page<CriteriaOutVO> getInventoryCriteriaList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CriteriaOutVO>(WebUtil.getServiceLocator().getSearchService().getCriteriaList(auth, DBModule.INVENTORY_DB, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("massmail")
	public Page<CriteriaOutVO> getMassMailCriteriaList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CriteriaOutVO>(WebUtil.getServiceLocator().getSearchService().getCriteriaList(auth, DBModule.MASS_MAIL_DB, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("proband")
	public Page<CriteriaOutVO> getProbandCriteriaList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CriteriaOutVO>(WebUtil.getServiceLocator().getSearchService().getCriteriaList(auth, DBModule.PROBAND_DB, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("staff")
	public Page<CriteriaOutVO> getStaffCriteriaList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CriteriaOutVO>(WebUtil.getServiceLocator().getSearchService().getCriteriaList(auth, DBModule.STAFF_DB, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("trial")
	public Page<CriteriaOutVO> getTrialCriteriaList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CriteriaOutVO>(WebUtil.getServiceLocator().getSearchService().getCriteriaList(auth, DBModule.TRIAL_DB, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("user")
	public Page<CriteriaOutVO> getUserCriteriaList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CriteriaOutVO>(WebUtil.getServiceLocator().getSearchService().getCriteriaList(auth, DBModule.USER_DB, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public ResourceIndex index(@Context Application application,
			@Context HttpServletRequest request) throws Exception {
		return new ResourceIndex(IndexResource.getResourceIndexNode(SearchResource.class, request));
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("course/search")
	public Page<CourseOutVO> searchCourse(CriterionInVOWrapper criteria, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CourseOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchCourse(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()), ResourceUtils.LIST_GRAPH_MAX_COURSE_INSTANCES,
						psf = new PSFUriPart(uriInfo)),
				psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("course/{id}/search")
	public Page<CourseOutVO> searchCourseByCriteria(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CourseOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchCourseByCriteria(auth, id, ResourceUtils.LIST_GRAPH_MAX_COURSE_INSTANCES, psf = new PSFUriPart(uriInfo)),
				psf);
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("department/search")
	public Page<DepartmentOutVO> searchDepartment(CriterionInVOWrapper criteria, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<DepartmentOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchDepartment(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()), psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("department/{id}/search")
	public Page<DepartmentOutVO> searchDepartmentByCriteria(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<DepartmentOutVO>(WebUtil.getServiceLocator().getSearchService().searchDepartmentByCriteria(auth, id, psf = new PSFUriPart(uriInfo)), psf);
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("inputfield/search")
	public Page<InputFieldOutVO> searchInputField(CriterionInVOWrapper criteria, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<InputFieldOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchInputField(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()), psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("inputfield/{id}/search")
	public Page<InputFieldOutVO> searchInputFieldByCriteria(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<InputFieldOutVO>(WebUtil.getServiceLocator().getSearchService().searchInputFieldByCriteria(auth, id, psf = new PSFUriPart(uriInfo)), psf);
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("inventory/search")
	public Page<InventoryOutVO> searchInventory(CriterionInVOWrapper criteria, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<InventoryOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchInventory(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()),
						ResourceUtils.LIST_GRAPH_MAX_INVENTORY_INSTANCES, psf = new PSFUriPart(uriInfo)),
				psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("inventory/{id}/search")
	public Page<InventoryOutVO> searchInventoryByCriteria(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<InventoryOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchInventoryByCriteria(auth, id, ResourceUtils.LIST_GRAPH_MAX_INVENTORY_INSTANCES, psf = new PSFUriPart(uriInfo)), psf);
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("proband/search")
	public Page<ProbandOutVO> searchProband(CriterionInVOWrapper criteria, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<ProbandOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchProband(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()),
						ResourceUtils.LIST_GRAPH_MAX_PROBAND_INSTANCES, psf = new PSFUriPart(uriInfo)),
				psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("proband/{id}/search")
	public Page<ProbandOutVO> searchProbandByCriteria(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<ProbandOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchProbandByCriteria(auth, id, ResourceUtils.LIST_GRAPH_MAX_PROBAND_INSTANCES, psf = new PSFUriPart(uriInfo)), psf);
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("staff/search")
	public Page<StaffOutVO> searchStaff(CriterionInVOWrapper criteria, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<StaffOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchStaff(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()), ResourceUtils.LIST_GRAPH_MAX_STAFF_INSTANCES,
						psf = new PSFUriPart(uriInfo)),
				psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("staff/{id}/search")
	public Page<StaffOutVO> searchStaffByCriteria(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<StaffOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchStaffByCriteria(auth, id, ResourceUtils.LIST_GRAPH_MAX_STAFF_INSTANCES, psf = new PSFUriPart(uriInfo)), psf);
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("trial/search")
	public Page<TrialOutVO> searchTrial(CriterionInVOWrapper criteria, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<TrialOutVO>(WebUtil.getServiceLocator().getSearchService()
				.searchTrial(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()), psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("trial/{id}/search")
	public Page<TrialOutVO> searchTrialByCriteria(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<TrialOutVO>(WebUtil.getServiceLocator().getSearchService().searchTrialByCriteria(auth, id, psf = new PSFUriPart(uriInfo)), psf);
	}

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("user/search")
	public Page<NoShortcutSerializationWrapper<UserOutVO>> searchUser(CriterionInVOWrapper criteria, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf = new PSFUriPart(uriInfo);
		Collection result = WebUtil.getServiceLocator().getSearchService()
				.searchUser(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()), ResourceUtils.LIST_GRAPH_MAX_USER_INSTANCES, psf);
		NoShortcutSerializationWrapper.transformVoCollection(result);
		return new Page<NoShortcutSerializationWrapper<UserOutVO>>(result, psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("user/{id}/search")
	public Page<NoShortcutSerializationWrapper<UserOutVO>> searchUserByCriteria(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf = new PSFUriPart(uriInfo);
		Collection result = WebUtil.getServiceLocator().getSearchService().searchUserByCriteria(auth, id, ResourceUtils.LIST_GRAPH_MAX_USER_INSTANCES, psf);
		NoShortcutSerializationWrapper.transformVoCollection(result);
		return new Page<NoShortcutSerializationWrapper<UserOutVO>>(result, psf);
	}

	@POST
	@Consumes({ MediaType.TEXT_PLAIN })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{module}/criteriontext")
	public Collection<CriterionInVO> parseCriterionText(@PathParam("module") String module, String text)
			throws AuthenticationException, AuthorisationException, ServiceException {
		DBModule dbModule = queryTextModule(module);
		if (dbModule == null) {
			throw new NotFoundException();
		}
		return WebUtil.getServiceLocator().getSearchService().parseCriterionText(auth, dbModule, text == null ? "" : text, true,
				Integer.valueOf(Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS)));
	}

	/**
	 * Called if the client accepts text, also if it accepts JSON too: then it gets what it names first.
	 */
	@GET
	@Produces({ TEXT_PLAIN_UTF8 })
	@Path("{module}/facet")
	@ApiResponse(responseCode = "200", description = "successful operation", content = @Content(schema = @Schema(implementation = String.class)))
	public Response collectFacet(@PathParam("module") String module, @QueryParam("name") String name, @QueryParam("term") List<String> terms,
			@QueryParam("json") boolean json)
			throws AuthenticationException, AuthorisationException, ServiceException {
		if (isJsonPreferred(headers.getAcceptableMediaTypes())) {
			return Response.ok(collectFacetJson(module, name, terms, json), MediaType.APPLICATION_JSON_TYPE).build();
		}
		return Response.ok(collectFacetText(module, name, terms, json), TEXT_PLAIN_UTF8).build();
	}

	private static boolean isJsonPreferred(List<MediaType> acceptableMediaTypes) {
		for (MediaType acceptableMediaType : acceptableMediaTypes) {
			if (acceptableMediaType.isCompatible(MediaType.TEXT_PLAIN_TYPE)) {
				return false;
			}
			if (acceptableMediaType.isCompatible(MediaType.APPLICATION_JSON_TYPE)) {
				return true;
			}
		}
		return false;
	}

	private String collectFacetText(String module, String name, List<String> terms, boolean json)
			throws AuthenticationException, AuthorisationException, ServiceException {
		DBModule dbModule = queryTextModule(module);
		if (dbModule == null) {
			throw new NotFoundException();
		}
		// the same collection the query agent of the UI calls, in the property names of the user's locale
		Collection<CriterionPropertyVO> properties = WebUtil.getServiceLocator().getSelectionSetService().getCriterionProperties(auth, dbModule);
		return new QueryTextTools(auth, dbModule, Integer.valueOf(Settings.getInt(SettingCodes.MAX_CRITERIONS, Bundle.SETTINGS, DefaultSettings.MAX_CRITERIONS)), properties, json)
				.collectFacetText(name, terms);
	}

	/**
	 * The same text for a client that only accepts JSON, as {"text": ...}, instead of failing with 406.
	 */
	@GET
	@Produces({ MediaType.APPLICATION_JSON + ";qs=0.5" }) // else see collectFacet
	@Path("{module}/facet")
	public Map<String, String> collectFacetJson(@PathParam("module") String module, @QueryParam("name") String name, @QueryParam("term") List<String> terms,
			@QueryParam("json") boolean json)
			throws AuthenticationException, AuthorisationException, ServiceException {
		Map<String, String> result = new LinkedHashMap<String, String>();
		result.put("text", collectFacetText(module, name, terms, json));
		return result;
	}

	private static DBModule queryTextModule(String module) {
		if (module == null) {
			return null;
		}
		DBModule[] modules = DBModule.values();
		for (int i = 0; i < modules.length; i++) {
			String value = modules[i].getValue();
			if (value != null && module.equals(value.replace("_", ""))) {
				return modules[i];
			}
		}
		return null;
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public CriteriaOutVO updateCriteria(CriterionInVOWrapper criteria) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getSearchService().updateCriteria(auth, criteria, new LinkedHashSet<CriterionInVO>(criteria.getCriterions()));
	}
}
