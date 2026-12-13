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
import javax.ws.rs.core.MediaType;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.DepartmentInVO;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.web.jersey.index.ResourceIndex;
import org.phoenixctms.ctsms.web.jersey.wrapper.AddDepartmentWrapper;
import org.phoenixctms.ctsms.web.jersey.wrapper.ChangeDepartmentPasswordWrapper;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.annotations.Api;

/**
 * Sites (departments): add, update and the site password, as the site main and password tabs.
 */
@Api(value = "shared")
@Path("/department")
public final class DepartmentResource {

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
