package org.phoenixctms.ctsms.web.jersey.resource.staff;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.StaffAddressInVO;
import org.phoenixctms.ctsms.vo.StaffAddressOutVO;
import org.phoenixctms.ctsms.web.model.staff.StaffAddressBean;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.annotations.Api;

@Api(value = "staff")
@Path("/staffaddress")
public final class StaffAddressResource {

	@Context
	AuthenticationVO auth;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public StaffAddressOutVO addStaffAddress(StaffAddressInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getStaffService().addStaffAddress(auth, in);
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public StaffAddressOutVO deleteStaffAddress(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getStaffService().deleteStaffAddress(auth, id);
	}

	/**
	 * The presets of a new address of a staff, as the address tab shows them.
	 */
	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("defaults")
	public StaffAddressInVO getDefaults(@QueryParam("staffId") Long staffId) {
		StaffAddressInVO result = new StaffAddressInVO();
		StaffAddressBean.initAddressDefaultValues(result, staffId);
		return result;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public StaffAddressOutVO getStaffAddress(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getStaffService().getStaffAddress(auth, id);
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public StaffAddressOutVO updateStaffAddress(StaffAddressInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getStaffService().updateStaffAddress(auth, in);
	}
}
