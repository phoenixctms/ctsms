package org.phoenixctms.ctsms.web.jersey.resource.course;

import java.util.Collection;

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

import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.HyperlinkModule;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.service.course.CourseService;
import org.phoenixctms.ctsms.util.MethodTransfilter;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CourseInVO;
import org.phoenixctms.ctsms.vo.CourseOutVO;
import org.phoenixctms.ctsms.vo.FileOutVO;
import org.phoenixctms.ctsms.vo.FilePDFVO;
import org.phoenixctms.ctsms.vo.HyperlinkOutVO;
import org.phoenixctms.ctsms.vo.JournalEntryOutVO;
import org.phoenixctms.ctsms.web.jersey.index.CourseListIndex;
import org.phoenixctms.ctsms.web.jersey.resource.PSFUriPart;
import org.phoenixctms.ctsms.web.jersey.resource.Page;
import org.phoenixctms.ctsms.web.jersey.resource.ResourceUtils;
import org.phoenixctms.ctsms.web.jersey.resource.ServiceResourceBase;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "course")
@Path("/course")
public final class CourseResource extends ServiceResourceBase {

	private final static FileModule fileModule = FileModule.COURSE_DOCUMENT;
	private final static JournalModule journalModule = JournalModule.COURSE_JOURNAL;
	private final static HyperlinkModule hyperlinkModule = HyperlinkModule.COURSE_HYPERLINK;
	private final static Class<?> SERVICE_INTERFACE = CourseService.class;
	private final static String ROOT_ENTITY_ID_METHOD_PARAM_NAME = "courseId";
	private static final MethodTransfilter GET_LIST_METHOD_NAME_TRANSFORMER = getGetListMethodNameTransformer(ROOT_ENTITY_ID_METHOD_PARAM_NAME, CourseOutVO.class);
	public final static CourseListIndex LIST_INDEX = new CourseListIndex(getListIndexNode(
			ResourceUtils.getMethodPath(CourseResource.class, "list").replaceFirst("/\\{resource\\}", ""), SERVICE_INTERFACE, GET_LIST_METHOD_NAME_TRANSFORMER,
			getArgsUriPart(SERVICE_INTERFACE, "", new AuthenticationVO(), ROOT_ENTITY_ID_METHOD_PARAM_NAME, GET_LIST_METHOD_NAME_TRANSFORMER, 0l, new PSFUriPart())));
	@Context
	AuthenticationVO auth;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public CourseOutVO addCourse(CourseInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getCourseService().addCourse(auth, in,
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_COURSE_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_COURSE_INSTANCES),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_PRECEDING_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_PRECEDING_DEPTH),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_RENEWALS_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_RENEWALS_DEPTH));
	}

	@GET
	@Path("{id}/files/pdf")
	public Response aggregatePDFFiles(@PathParam("id") Long id, @Context UriInfo uriInfo) throws AuthenticationException, AuthorisationException, ServiceException {
		FilePDFVO vo = WebUtil.getServiceLocator().getFileService().aggregatePDFFiles(auth, fileModule, id, null, false, WebUtil.getFileApproval(fileModule), null, null, new PSFUriPart(uriInfo));
		// http://stackoverflow.com/questions/9204287/how-to-return-a-png-image-from-jersey-rest-service-method-to-the-browser
		// non-streamed
		ResponseBuilder response = Response.ok(vo.getDocumentDatas(), vo.getContentType().getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, vo.getSize());
		return response.build();
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/files/pdf/head")
	public FilePDFVO aggregatePDFFilesHead(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		FilePDFVO result = WebUtil.getServiceLocator().getFileService().aggregatePDFFiles(auth, fileModule, id, null, false, WebUtil.getFileApproval(fileModule), null, null, new PSFUriPart(uriInfo));
		result.setDocumentDatas(null);
		return result;
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public CourseOutVO deleteCourse(@PathParam("id") Long id, @QueryParam("force") Boolean force, @QueryParam("reason") String reason)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getCourseService()
				.deleteCourse(auth, id, Settings.getBoolean(SettingCodes.COURSE_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.COURSE_DEFERRED_DELETE),
						force != null ? force : false, reason,
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_COURSE_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_COURSE_INSTANCES),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_PRECEDING_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_PRECEDING_DEPTH),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_RENEWALS_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_RENEWALS_DEPTH));
	}

	@Override
	protected AuthenticationVO getAuth() {
		return auth;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("interval")
	public Collection<CourseOutVO> getCourseInterval(
			@QueryParam("department_id") Long departmentId,
			@QueryParam("category_id") Long courseCategoryId,
			@QueryParam("from") String from,
			@QueryParam("to") String to) throws Exception {
		return WebUtil.getServiceLocator().getCourseService().getCourseInterval(auth, departmentId, courseCategoryId,
				ResourceUtils.getDateQueryParam("from", from, false),
				ResourceUtils.getDateQueryParam("to", to, false));
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public CourseOutVO getCourse(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getCourseService().getCourse(auth, id,
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_COURSE_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_COURSE_INSTANCES),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_PRECEDING_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_PRECEDING_DEPTH),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_RENEWALS_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_RENEWALS_DEPTH));
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	public Page<CourseOutVO> getCourseList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<CourseOutVO>(WebUtil.getServiceLocator().getCourseService()
				.getCourseList(auth, null, null, ResourceUtils.LIST_GRAPH_MAX_COURSE_INSTANCES, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/files/folders")
	public Page<String> getFileFolders(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<String>(WebUtil.getServiceLocator().getFileService().getFileFolders(auth, fileModule, id, null, false, WebUtil.getFileApproval(fileModule), null, null, psf = new PSFUriPart(uriInfo)), psf);
	}

	@Override
	protected FileModule getFileModule() {
		return fileModule;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/files")
	public Page<FileOutVO> getFiles(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<FileOutVO>(WebUtil.getServiceLocator().getFileService().getFiles(auth, fileModule, id, null, false, WebUtil.getFileApproval(fileModule), null, null, psf = new PSFUriPart(uriInfo)), psf);
	}

	@Override
	protected MethodTransfilter getGetListMethodNameTransformer() {
		return GET_LIST_METHOD_NAME_TRANSFORMER;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/links")
	public Page<HyperlinkOutVO> getHyperlinks(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<HyperlinkOutVO>(WebUtil.getServiceLocator().getHyperlinkService().getHyperlinks(auth, hyperlinkModule, id, null, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/journal")
	public Page<JournalEntryOutVO> getJournal(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<JournalEntryOutVO>(WebUtil.getServiceLocator().getJournalService().getJournal(auth, journalModule, id, false, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/preceding")
	public Collection<CourseOutVO> getPrecedingCourses(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getCourseService().getCourse(auth, id,
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_COURSE_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_COURSE_INSTANCES),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_PRECEDING_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_PRECEDING_DEPTH),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_RENEWALS_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_RENEWALS_DEPTH)).getPrecedingCourses();
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/renewals")
	public Collection<CourseOutVO> getRenewals(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getCourseService().getCourse(auth, id,
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_COURSE_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_COURSE_INSTANCES),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_PRECEDING_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_PRECEDING_DEPTH),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_RENEWALS_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_RENEWALS_DEPTH)).getRenewals();
	}

	@Override
	protected String getRootEntityIdMethodParamName() {
		return ROOT_ENTITY_ID_METHOD_PARAM_NAME;
	}

	@Override
	protected Object getService() {
		return WebUtil.getServiceLocator().getCourseService();
	}

	@Override
	protected Class<?> getServiceInterface() {
		return SERVICE_INTERFACE;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/list/{resource}")
	public Page list(@PathParam("id") Long id, @PathParam("resource") String resource, @Context UriInfo uriInfo) throws Throwable {
		return list(auth, id, resource, uriInfo);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("list")
	@ApiOperation(value = "list", hidden = true)
	public CourseListIndex listIndex() throws Exception {
		return LIST_INDEX;
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public CourseOutVO updateCourse(CourseInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getCourseService()
				.updateCourse(auth, in, Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_COURSE_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_COURSE_INSTANCES),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_PRECEDING_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_PRECEDING_DEPTH),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_RENEWALS_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_RENEWALS_DEPTH));
	}
}
