package org.phoenixctms.ctsms.web.jersey.resource.shared;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Application;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;
import javax.ws.rs.core.UriInfo;

import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.DepartmentInVO;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.vo.FileOutVO;
import org.phoenixctms.ctsms.vo.FilePDFVO;
import org.phoenixctms.ctsms.web.jersey.index.ResourceIndex;
import org.phoenixctms.ctsms.web.jersey.resource.PSFUriPart;
import org.phoenixctms.ctsms.web.jersey.resource.Page;
import org.phoenixctms.ctsms.web.jersey.wrapper.AddDepartmentWrapper;
import org.phoenixctms.ctsms.web.jersey.wrapper.ChangeDepartmentPasswordWrapper;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.annotations.Api;

/**
 * Sites (departments): add, update, the site password and the files, as the site main, password and files tabs.
 */
@Api(value = "shared")
@Path("/department")
public final class DepartmentResource {

	private final static FileModule fileModule = FileModule.DEPARTMENT_DOCUMENT;

	// the PDF contains all files, not only a page of them
	private static PSFUriPart getUnpagedPSF(UriInfo uriInfo) {
		PSFUriPart psf = new PSFUriPart(uriInfo);
		psf.setFirst(null);
		psf.setPageSize(null);
		return psf;
	}
	@Context
	AuthenticationVO auth;

	/**
	 * Adds a site with its password; passwordSecret true writes the password secret departments/&lt;name l10n key&gt;.
	 */
	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public DepartmentOutVO addDepartment(AddDepartmentWrapper in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().addDepartment(auth, in.getDepartment(), in.getPlainNewDepartmentPassword(), in.getPasswordSecret());
	}

	/**
	 * Changes the site password; passwordSecret true writes the password secret departments/&lt;name l10n key&gt;, false
	 * deletes it, left out it is updated if it exists.
	 */
	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/password")
	public DepartmentOutVO changeDepartmentPassword(@PathParam("id") Long id, ChangeDepartmentPasswordWrapper in)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().changeDepartmentPassword(auth, id, in.getPlainNewDepartmentPassword(),
				in.getPlainOldDepartmentPassword(), in.getPasswordSecret());
	}

	@GET
	@Path("{id}/files/pdf")
	public Response aggregatePDFFiles(@PathParam("id") Long id, @Context UriInfo uriInfo) throws AuthenticationException, AuthorisationException, ServiceException {
		FilePDFVO vo = WebUtil.getServiceLocator().getFileService().aggregatePDFFiles(auth, fileModule, id, null, false, WebUtil.getFileApproval(fileModule), null, null, getUnpagedPSF(uriInfo));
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
		FilePDFVO result = WebUtil.getServiceLocator().getFileService().aggregatePDFFiles(auth, fileModule, id, null, false, WebUtil.getFileApproval(fileModule), null, null, getUnpagedPSF(uriInfo));
		result.setDocumentDatas(null);
		return result;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/files/folders")
	public Page<String> getFileFolders(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<String>(WebUtil.getServiceLocator().getFileService().getFileFolders(auth, fileModule, id, null, false, WebUtil.getFileApproval(fileModule), null, null, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/files")
	public Page<FileOutVO> getFiles(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<FileOutVO>(WebUtil.getServiceLocator().getFileService().getFiles(auth, fileModule, id, null, false, WebUtil.getFileApproval(fileModule), null, null, psf = new PSFUriPart(uriInfo)), psf);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public DepartmentOutVO getDepartment(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getDepartment(auth, id);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public ResourceIndex index(@Context Application application,
			@Context HttpServletRequest request) throws Exception {
		return new ResourceIndex(IndexResource.getResourceIndexNode(DepartmentResource.class, request));
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public DepartmentOutVO updateDepartment(DepartmentInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().updateDepartment(auth, in);
	}
}
