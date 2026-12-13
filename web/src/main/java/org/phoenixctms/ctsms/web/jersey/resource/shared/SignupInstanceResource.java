package org.phoenixctms.ctsms.web.jersey.resource.shared;

import java.util.Collection;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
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
import org.phoenixctms.ctsms.vo.SignupInstanceInVO;
import org.phoenixctms.ctsms.vo.SignupInstanceOutVO;
import org.phoenixctms.ctsms.web.jersey.index.ResourceIndex;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.annotations.Api;

/**
 * Signup instances: the settings a Signup web app lays over its settings.yml, by its signup instance name, as the signup
 * settings tab of the site module. Signup itself reads them with tools/signupsettings/{name}.
 */
@Api(value = "shared")
@Path("/signupinstance")
public final class SignupInstanceResource {

	@Context
	AuthenticationVO auth;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public SignupInstanceOutVO addSignupInstance(SignupInstanceInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().addSignupInstance(auth, in);
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public SignupInstanceOutVO deleteSignupInstance(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().deleteSignupInstance(auth, id);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public SignupInstanceOutVO getSignupInstance(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getSignupInstance(auth, id);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("name/{name}")
	public SignupInstanceOutVO getSignupInstanceByName(@PathParam("name") String name) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getSignupInstanceByName(auth, name);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("list")
	public Collection<SignupInstanceOutVO> getSignupInstances() throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getSignupInstances(auth);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public ResourceIndex index(@Context Application application,
			@Context HttpServletRequest request) throws Exception {
		return new ResourceIndex(IndexResource.getResourceIndexNode(SignupInstanceResource.class, request));
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public SignupInstanceOutVO updateSignupInstance(SignupInstanceInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().updateSignupInstance(auth, in);
	}
}
