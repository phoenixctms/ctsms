package org.phoenixctms.ctsms.web.jersey.resource.massmail;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Iterator;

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
import org.phoenixctms.ctsms.vo.EmailAttachmentVO;
import org.phoenixctms.ctsms.vo.EmailMessageVO;
import org.phoenixctms.ctsms.vo.MassMailRecipientInVO;
import org.phoenixctms.ctsms.vo.MassMailRecipientOutVO;
import org.phoenixctms.ctsms.web.jersey.resource.PSFUriPart;
import org.phoenixctms.ctsms.web.jersey.resource.Page;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "massmail")
@Path("/massmailrecipient")
public final class MassMailRecipientResource {

	@Context
	AuthenticationVO auth;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public MassMailRecipientOutVO addMassMailRecipient(MassMailRecipientInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getMassMailService().addMassMailRecipient(auth, in);
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public MassMailRecipientOutVO deleteMassMailRecipient(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getMassMailService().deleteMassMailRecipient(auth, id);
	}

	@GET
	@Path("{id}/mail/attachments/{index}")
	public Response getEmailAttachment(@PathParam("id") Long id, @PathParam("index") Integer index) throws AuthenticationException, AuthorisationException, ServiceException {
		EmailAttachmentVO out = (new ArrayList<EmailAttachmentVO>(WebUtil.getServiceLocator().getMassMailService().getEmailMessage(auth, id).getAttachments())).get(index);
		ResponseBuilder response = jakarta.ws.rs.core.Response.ok(new ByteArrayInputStream(out.getDatas()), out.getContentType().getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, out.getFileSize());
		return response.build();
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/mail/attachments/{index}/head")
	public EmailAttachmentVO getEmailAttachmentHead(@PathParam("id") Long id, @PathParam("index") Integer index)
			throws AuthenticationException, AuthorisationException, ServiceException {
		EmailAttachmentVO out = (new ArrayList<EmailAttachmentVO>(WebUtil.getServiceLocator().getMassMailService().getEmailMessage(auth, id).getAttachments())).get(index);
		out.setDatas(null);
		return out;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/mail")
	public EmailMessageVO getEmailMessage(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		EmailMessageVO out = WebUtil.getServiceLocator().getMassMailService().getEmailMessage(auth, id);
		Iterator<EmailAttachmentVO> it = out.getAttachments().iterator();
		while (it.hasNext()) {
			it.next().setDatas(null);
		}
		return out;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public MassMailRecipientOutVO getMassMailRecipient(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getMassMailService().getMassMailRecipient(auth, id);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	public Page<MassMailRecipientOutVO> getMassMailRecipientList(@Context UriInfo uriInfo) throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<MassMailRecipientOutVO>(WebUtil.getServiceLocator().getMassMailService().getMassMailRecipientList(auth, null, null, psf = new PSFUriPart(uriInfo)), psf);
	}

	@PUT
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/reset")
	public MassMailRecipientOutVO resetMassMailRecipient(@PathParam("id") Long id, @QueryParam("sent") Boolean sent, @QueryParam("version") Long version)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getMassMailService().resetMassMailRecipient(auth, id, sent, version);
	}
}
