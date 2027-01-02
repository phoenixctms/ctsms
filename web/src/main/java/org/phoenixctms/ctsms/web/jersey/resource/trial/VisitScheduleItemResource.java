package org.phoenixctms.ctsms.web.jersey.resource.trial;

import java.util.Collection;
import java.util.Date;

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
import jakarta.ws.rs.core.MediaType;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.VisitScheduleAppointmentVO;
import org.phoenixctms.ctsms.vo.VisitScheduleItemInVO;
import org.phoenixctms.ctsms.vo.VisitScheduleItemOutVO;
import org.phoenixctms.ctsms.web.jersey.resource.ResourceUtils;
import org.phoenixctms.ctsms.web.jersey.resource.StringConverter;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "trial")
@Path("/visitscheduleitem")
public class VisitScheduleItemResource {

	@Context
	AuthenticationVO auth;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public VisitScheduleItemOutVO addVisitScheduleItem(VisitScheduleItemInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().addVisitScheduleItem(auth, in);
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public VisitScheduleItemOutVO deleteVisitScheduleItem(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().deleteVisitScheduleItem(auth, id);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public VisitScheduleItemOutVO getVisitScheduleItem(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().getVisitScheduleItem(auth, id);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("interval")
	public Collection<VisitScheduleAppointmentVO> getVisitScheduleItemInterval(@QueryParam("trial_id") Long trialId, @QueryParam("proband_id") Long probandId,
			@QueryParam("from") String from,
			@QueryParam("to") String to, @QueryParam("sort") Boolean sort) throws Exception {
		return WebUtil.getServiceLocator().getTrialService().getVisitScheduleItemInterval(auth, trialId, null, null, probandId, null, null,
				(Date) (CommonUtil.isEmptyString(from) ? null : StringConverter.getConverter(Date.class).convert(from)),
				(Date) (CommonUtil.isEmptyString(to) ? null : StringConverter.getConverter(Date.class).convert(to)), sort != null && sort);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("interval/items")
	public Collection<VisitScheduleItemOutVO> getVisitScheduleItems(@QueryParam("trial_id") Long trialId, @QueryParam("department_id") Long departmentId,
			@QueryParam("from") String from,
			@QueryParam("to") String to, @QueryParam("id") Long id, @QueryParam("sort") Boolean sort) throws Exception {
		return WebUtil.getServiceLocator().getTrialService().getVisitScheduleItems(auth, trialId, departmentId,
				ResourceUtils.getDateQueryParam("from", from, false),
				ResourceUtils.getDateQueryParam("to", to, false), id, sort != null && sort);
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public VisitScheduleItemOutVO updateVisitScheduleItem(VisitScheduleItemInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().updateVisitScheduleItem(auth, in);
	}
}
