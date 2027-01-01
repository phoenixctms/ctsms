package org.phoenixctms.ctsms.web.jersey.resource.shared;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.TreeSet;
import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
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
import jakarta.ws.rs.core.Response.ResponseBuilder;
import jakarta.ws.rs.core.UriInfo;

import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.util.AssociationPath;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.MethodTransfilter;
import org.phoenixctms.ctsms.vo.AnnouncementVO;
import org.phoenixctms.ctsms.vo.AuthProviderVO;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.FileStreamOutVO;
import org.phoenixctms.ctsms.vo.PasswordInVO;
import org.phoenixctms.ctsms.vo.PasswordOutVO;
import org.phoenixctms.ctsms.vo.PasswordPolicyVO;
import org.phoenixctms.ctsms.vo.SignupInstanceOutVO;
import org.phoenixctms.ctsms.vo.SignupInstanceReportInVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.web.jersey.index.CompleteIndex;
import org.phoenixctms.ctsms.web.jersey.index.IndexBase;
import org.phoenixctms.ctsms.web.jersey.index.ResourceIndex;
import org.phoenixctms.ctsms.web.jersey.resource.ArgsUriPart;
import org.phoenixctms.ctsms.web.jersey.resource.ResourceUtils;
import org.phoenixctms.ctsms.web.jersey.wrapper.AddUserPasswordWrapper;
import org.phoenixctms.ctsms.web.jersey.wrapper.NoShortcutSerializationWrapper;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;

import com.google.gson.JsonElement;
import jakarta.ws.rs.NotFoundException;

import io.swagger.annotations.Api;

@Api(value = "shared", hidden = true)
@Path("/tools")
public final class ToolsResource {

	private final static Pattern COMPLETE_METHOD_NAME_REGEXP = Pattern.compile("^complete");
	private static final MethodTransfilter COMPLETE_METHOD_NAME_TRANSFORMER = new MethodTransfilter() {

		@Override
		public boolean include(Method method) {
			return COMPLETE_METHOD_NAME_REGEXP.matcher(method.getName()).lookingAt();
		};

		@Override
		public String transform(String methodName) {
			if (methodName != null && methodName.length() > 0) {
				return COMPLETE_METHOD_NAME_REGEXP.matcher(methodName).replaceAll("").toLowerCase();
			}
			return methodName;
		}
	};
	private final static Class<?> SERVICE_INTERFACE = ToolsService.class;
	public final static CompleteIndex COMPLETE_INDEX = new CompleteIndex(getCompleteIndexNode(
			ResourceUtils.getMethodPath(ToolsResource.class, "complete").replaceFirst("/\\{resource\\}", ""), getArgsUriPart("")));

	private static ArgsUriPart getArgsUriPart(String resource) {
		ArgsUriPart args = new ArgsUriPart(SERVICE_INTERFACE, resource, COMPLETE_METHOD_NAME_TRANSFORMER);
		return args;
	}

	private static ArgsUriPart getArgsUriPart(String resource, AuthenticationVO auth) {
		ArgsUriPart args = new ArgsUriPart(SERVICE_INTERFACE, resource, COMPLETE_METHOD_NAME_TRANSFORMER);
		args.getOverrides().put("auth", auth);
		return args;
	}

	private static JsonElement getCompleteIndexNode(String pathPrefix, ArgsUriPart args) {
		try {
			return IndexResource.getResourceMethodIndexNode(pathPrefix,
					AssociationPath.listMethods(SERVICE_INTERFACE, COMPLETE_METHOD_NAME_TRANSFORMER), args, false);
		} catch (Exception e) {
			return IndexBase.EMPTY_INDEX_NODE;
		}
	}

	@Context
	AuthenticationVO auth;
	@Context
	HttpServletRequest request;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("user")
	public NoShortcutSerializationWrapper<UserOutVO> addUser(AddUserPasswordWrapper in) throws Exception {
		return new NoShortcutSerializationWrapper<UserOutVO>(
				WebUtil.getServiceLocator().getToolsService().addUser(in.getUser(), in.getPassword(), in.getPlainDepartmentPassword()));
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("complete/{resource}")
	public Collection complete(@PathParam("resource") String resource, @Context UriInfo uriInfo) throws Throwable {
		if (AssociationPath.methodExists(ToolsService.class, resource, COMPLETE_METHOD_NAME_TRANSFORMER)) {
			ArgsUriPart args = getArgsUriPart(resource, auth);
			try {
				return (Collection<?>) AssociationPath.invoke(resource,
						WebUtil.getServiceLocator().getToolsService(),
						ToolsService.class,
						COMPLETE_METHOD_NAME_TRANSFORMER, true, args.getArgs(uriInfo));
			} catch (InvocationTargetException e) {
				throw e.getCause();
			} catch (Exception e) {
				throw e;
			}
		}
		throw new NotFoundException();
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("complete")
	public CompleteIndex completeIndex() throws Exception {
		return COMPLETE_INDEX;
	}

	@POST
	@Path("clearresourcebundlecache")
	public void clearResourceBundleCache() throws Exception {
		WebUtil.clearResourceBundleCache();
	}

	@POST
	@Path("clearhibernatecache")
	public void clearHibernateCache() throws Exception {
		WebUtil.getServiceLocator().getToolsService().clearHibernateCache();
	}

	@POST
	@Path("cleanjavaclasses")
	public void cleanJavaClasses() throws Exception {
		WebUtil.getServiceLocator().getToolsService().cleanJavaClasses();
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("announcement")
	public AnnouncementVO getAnnouncement() throws AuthorisationException, ServiceException, AuthenticationException {
		return WebUtil.getServiceLocator().getToolsService().getAnnouncement();
	}

	/**
	 * A new password with the policy and the logon limitation presets, as the Generate button of the password tab.
	 */
	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("newpassword")
	public PasswordInVO getNewPassword() throws AuthorisationException, ServiceException, AuthenticationException {
		return WebUtil.getServiceLocator().getToolsService().getNewPassword(auth);
	}

	/**
	 * The names of the user properties a user can inherit from its parent (UserInVO.inheritedProperties).
	 */
	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("userinheritableproperties")
	public Collection<String> getUserInheritableProperties() {
		return new TreeSet<String>(CommonUtil.USER_INHERITABLE_PROPERTIES);
	}

	/**
	 * The LDAP servers or OpenID providers of the settings (ldap_providers, oidc_providers), with their names.
	 */
	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("authproviders/{method}")
	public Collection<AuthProviderVO> getAuthProviders(@PathParam("method") AuthenticationType method)
			throws AuthorisationException, ServiceException, AuthenticationException {
		return WebUtil.getServiceLocator().getToolsService().getAuthProviders(method);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("passwordpolicy")
	public PasswordPolicyVO getPasswordPolicy() throws AuthorisationException, ServiceException, AuthenticationException {
		return WebUtil.getServiceLocator().getToolsService().getPasswordPolicy(auth);
	}

	/**
	 * The settings of a Signup web app by its signup instance name (site module, signup settings tab), which Signup lays over
	 * its settings.yml; no content if there are none. Requires the permission of DepartmentService.getSignupInstanceByName
	 * (the signup users of Signup).
	 */
	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("signupsettings/{name}")
	public SignupInstanceOutVO getSignupSettings(@PathParam("name") String name) throws AuthorisationException, ServiceException, AuthenticationException {
		return WebUtil.getServiceLocator().getDepartmentService().getSignupInstanceByName(auth, name);
	}

	/**
	 * Signup's report on the settings it fetched last (their version, null as message if it applied them, else why not, the
	 * site keys of its settings.yml, its host name), shown on the signup settings tab. Requires the permission of
	 * DepartmentService.reportSignupInstance (the signup users of Signup).
	 */
	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("signupsettings/{name}/report")
	public SignupInstanceOutVO reportSignupSettings(@PathParam("name") String name, SignupInstanceReportInVO in)
			throws AuthorisationException, ServiceException, AuthenticationException {
		return WebUtil.getServiceLocator().getDepartmentService().reportSignupInstance(auth, name, in);
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("inputfieldvaluefileuploadsizelimit")
	public Integer getInputFieldValueFileUploadSizeLimit() throws AuthorisationException, ServiceException, AuthenticationException {
		return WebUtil.getServiceLocator().getToolsService().getInputFieldValueFileUploadSizeLimit();
	}

	@GET
	@Path("file/{id}")
	public Response getPublicFileStream(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		FileStreamOutVO stream = WebUtil.getServiceLocator().getToolsService().getPublicFileStream(id);
		ResponseBuilder response = jakarta.ws.rs.core.Response.ok(stream.getStream(), stream.getContentType().getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, stream.getSize());
		return response.build();
	}

	/**
	 * A public file of a trial by its logical path and file name (eg. "/scripts/utils.js"), as loaded by the field
	 * calculation function loadExpressionUtilsByPath.
	 */
	@GET
	@Path("trial/{id}/file")
	public Response getPublicTrialFileStream(@PathParam("id") Long id, @QueryParam("logical_path") String logicalPath)
			throws AuthenticationException, AuthorisationException, ServiceException {
		FileStreamOutVO stream = WebUtil.getServiceLocator().getToolsService().getPublicTrialFileStream(id, logicalPath);
		ResponseBuilder response = jakarta.ws.rs.core.Response.ok(stream.getStream(), stream.getContentType().getMimeType());
		response.header(HttpHeaders.CONTENT_LENGTH, stream.getSize());
		return response.build();
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public ResourceIndex index(@Context Application application,
			@Context HttpServletRequest request) throws Exception {
		return new ResourceIndex(IndexResource.getResourceIndexNode(ToolsResource.class, request));
	}

	@POST
	@Produces(MediaType.APPLICATION_JSON)
	@Path("logon")
	public PasswordOutVO logon(@QueryParam("jwt") @DefaultValue("false") boolean jwt,
			@QueryParam("validity_secs") Long validityPeriodSecs) throws AuthenticationException, AuthorisationException, ServiceException {
		if (jwt && validityPeriodSecs == null) {
			validityPeriodSecs = WebUtil.getRestApiJwtValidityPeriodSecs(request);
		}
		auth.setOtpRequired(Settings.getBoolean(SettingCodes.API_TRUSTED_HOST_2FA_REQUIRED, Bundle.SETTINGS, DefaultSettings.API_TRUSTED_HOST_2FA_REQUIRED)
				|| !WebUtil.isTrustedHost(request));
		PasswordOutVO result = WebUtil.getServiceLocator().getToolsService().logon(auth, jwt, validityPeriodSecs);
		if (result.getOtpRequired()) {
			// the second factor cannot be given here: no JWT without it (see API_2FA_NOT_SUPPORTED of the other calls)
			result.setJwt(null);
		}
		return result;
	}

	@POST
	@Produces(MediaType.APPLICATION_JSON)
	@Path("login")
	public Response issueJwt(@QueryParam("validity_secs") Long validityPeriodSecs) throws AuthenticationException, AuthorisationException, ServiceException {
		if (validityPeriodSecs == null) {
			validityPeriodSecs = WebUtil.getRestApiJwtValidityPeriodSecs(request);
		}
		try {
			return Response.ok(WebUtil.getServiceLocator().getToolsService().issueJwt(auth, validityPeriodSecs, null)).build();
		} catch (AuthenticationException e) {
			// Browser RestApi JWT can expire while the JSF session is still idle-valid.
			// Fall back to the session JWT (renewed with session credentials if needed).
			String sessionJwt = WebUtil.getRestApiJwt(request);
			if (!CommonUtil.isEmptyString(sessionJwt)) {
				return Response.ok(sessionJwt).build();
			}
			throw e;
		}
	}
}
