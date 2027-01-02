package org.phoenixctms.ctsms.web.jersey.resource.user;

import java.util.Collection;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;

import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.PermissionProfileGroup;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.service.user.UserService;
import org.phoenixctms.ctsms.util.MethodTransfilter;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.JournalEntryOutVO;
import org.phoenixctms.ctsms.vo.PasswordOutVO;
import org.phoenixctms.ctsms.vo.UserInVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.UserPermissionProfileInVO;
import org.phoenixctms.ctsms.vo.UserPermissionProfileOutVO;
import org.phoenixctms.ctsms.web.jersey.index.UserListIndex;
import org.phoenixctms.ctsms.web.jersey.resource.PSFUriPart;
import org.phoenixctms.ctsms.web.jersey.resource.Page;
import org.phoenixctms.ctsms.web.jersey.resource.ResourceUtils;
import org.phoenixctms.ctsms.web.jersey.resource.ServiceResourceBase;
import org.phoenixctms.ctsms.web.jersey.wrapper.AddUserWrapper;
import org.phoenixctms.ctsms.web.jersey.wrapper.AdminSetPasswordWrapper;
import org.phoenixctms.ctsms.web.jersey.wrapper.NoShortcutSerializationWrapper;
import org.phoenixctms.ctsms.web.jersey.wrapper.SetPermissionProfilesWrapper;
import org.phoenixctms.ctsms.web.jersey.wrapper.UpdateUserWrapper;
import org.phoenixctms.ctsms.web.model.user.UserBean;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "user")
@Path("/user")
public class UserResource extends ServiceResourceBase {

	//private final static Integer MAX_GRAPH_USER_INSTANCES = 2;
	private final static JournalModule journalModule = JournalModule.USER_JOURNAL;
	private final static Class<?> SERVICE_INTERFACE = UserService.class;
	private final static String ROOT_ENTITY_ID_METHOD_PARAM_NAME = "userId";
	private static final MethodTransfilter GET_LIST_METHOD_NAME_TRANSFORMER = getGetListMethodNameTransformer(ROOT_ENTITY_ID_METHOD_PARAM_NAME, UserOutVO.class);
	public final static UserListIndex LIST_INDEX = new UserListIndex(
			getListIndexNode(ResourceUtils.getMethodPath(UserResource.class, "list").replaceFirst("/\\{resource\\}", ""), SERVICE_INTERFACE, GET_LIST_METHOD_NAME_TRANSFORMER,
					getArgsUriPart(SERVICE_INTERFACE, "", new AuthenticationVO(), ROOT_ENTITY_ID_METHOD_PARAM_NAME, GET_LIST_METHOD_NAME_TRANSFORMER, 0l, new PSFUriPart())));
	@Context
	AuthenticationVO auth;

	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public NoShortcutSerializationWrapper<UserOutVO> addUser(AddUserWrapper in) throws AuthenticationException, AuthorisationException, ServiceException {
		return new NoShortcutSerializationWrapper<UserOutVO>(
				WebUtil.getServiceLocator().getUserService().addUser(auth, in.getUser(), in.getPlainDepartmentPassword(),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_INSTANCES),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_PARENT_DEPTH),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_CHILDREN_DEPTH)));
	}

	@DELETE
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public NoShortcutSerializationWrapper<UserOutVO> deleteUser(@PathParam("id") Long id, @QueryParam("force") Boolean force, @QueryParam("reason") String reason)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return new NoShortcutSerializationWrapper<UserOutVO>(WebUtil.getServiceLocator().getUserService()
				.deleteUser(auth, id, Settings.getBoolean(SettingCodes.USER_DEFERRED_DELETE, Bundle.SETTINGS, DefaultSettings.USER_DEFERRED_DELETE), force != null ? force : false,
						reason,
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_INSTANCES),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_PARENT_DEPTH),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_CHILDREN_DEPTH)));
	}

	@Override
	protected AuthenticationVO getAuth() {
		return auth;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/children")
	public Collection<UserOutVO> getChildren(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil
				.getServiceLocator()
				.getUserService()
				.getUser(auth, id,
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_INSTANCES),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_PARENT_DEPTH),
						Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_CHILDREN_DEPTH))
				.getChildren();
	}

	/**
	 * The presets of a new user without a parent, as the user editor shows them (settings and the default language's message
	 * bundle).
	 */
	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("defaults")
	public UserInVO getDefaults() {
		UserInVO result = new UserInVO();
		UserBean.initUserDefaultValues(result, null);
		return result;
	}

	/**
	 * The current password of a user (its settings, not the password itself); no content if it has none.
	 */
	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/password")
	public PasswordOutVO getPassword(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getUserService().getPassword(auth, id);
	}

	/**
	 * Sets a new password of a user, as an admin in the password tab.
	 */
	@POST
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/password")
	public PasswordOutVO setPassword(@PathParam("id") Long id, AdminSetPasswordWrapper in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getUserService().adminSetPassword(auth, id, in.getPassword(), in.getPlainDepartmentPassword(), in.isResetOtpSecret(),
				in.getSignupSecret());
	}

	/**
	 * The permission profiles of a user, as the permission profiles tab lists them: its own profile records (id and version as
	 * needed to set them). With "effective", the records in effect instead: for each profile group the user inherits, those of
	 * the parent it inherits them from (so their userId is the parent's), its own for the other groups.
	 */
	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/permissionprofiles")
	public Collection<UserPermissionProfileOutVO> getPermissionProfiles(@PathParam("id") Long id, @QueryParam("profile_group") PermissionProfileGroup profileGroup,
			@QueryParam("active") Boolean active, @QueryParam("effective") Boolean effective)
			throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getUserService().getPermissionProfiles(auth, id, profileGroup, active, effective != null ? effective : false);
	}

	/**
	 * Adds or updates permission profiles of a user and sets the profile groups it inherits from its parent, as the permission
	 * profiles tab.
	 */
	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/permissionprofiles")
	public Collection<UserPermissionProfileOutVO> setPermissionProfiles(@PathParam("id") Long id, SetPermissionProfilesWrapper in)
			throws AuthenticationException, AuthorisationException, ServiceException {
		// the service stores the inherited groups for the users of the given profiles only:
		if (in.getProfiles() == null || in.getProfiles().isEmpty()) {
			throw new IllegalArgumentException("at least one profile required");
		}
		Iterator<UserPermissionProfileInVO> it = in.getProfiles().iterator();
		while (it.hasNext()) {
			it.next().setUserId(id);
		}
		return WebUtil.getServiceLocator().getUserService().setPermissionProfiles(auth, in.getProfiles(), in.getInheritedPermissionProfileGroups());
	}

	@Override
	protected FileModule getFileModule() {
		return null;
	}

	@Override
	protected MethodTransfilter getGetListMethodNameTransformer() {
		return GET_LIST_METHOD_NAME_TRANSFORMER;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}/journal")
	public Page<JournalEntryOutVO> getJournal(@PathParam("id") Long id, @Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		return new Page<JournalEntryOutVO>(WebUtil.getServiceLocator().getJournalService().getJournal(auth, journalModule, id, false, psf = new PSFUriPart(uriInfo)), psf);
	}

	@Override
	protected String getRootEntityIdMethodParamName() {
		return ROOT_ENTITY_ID_METHOD_PARAM_NAME;
	}

	@Override
	protected Object getService() {
		return WebUtil.getServiceLocator().getUserService();
	}

	@Override
	protected Class<?> getServiceInterface() {
		return SERVICE_INTERFACE;
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	@Path("{id}")
	public NoShortcutSerializationWrapper<UserOutVO> getUser(@PathParam("id") Long id) throws AuthenticationException, AuthorisationException, ServiceException {
		return new NoShortcutSerializationWrapper<UserOutVO>(WebUtil.getServiceLocator().getUserService().getUser(auth, id,
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_INSTANCES),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_PARENT_DEPTH),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_CHILDREN_DEPTH)));
	}

	@GET
	@Produces({ MediaType.APPLICATION_JSON })
	public Page<NoShortcutSerializationWrapper<UserOutVO>> getUserList(@Context UriInfo uriInfo)
			throws AuthenticationException, AuthorisationException, ServiceException {
		PSFUriPart psf;
		Collection result = WebUtil.getServiceLocator().getUserService().getUserList(auth, null, null, ResourceUtils.LIST_GRAPH_MAX_USER_INSTANCES, psf = new PSFUriPart(uriInfo));
		NoShortcutSerializationWrapper.transformVoCollection(result);
		return new Page<NoShortcutSerializationWrapper<UserOutVO>>(result, psf);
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
	public UserListIndex listIndex() throws Exception {
		return LIST_INDEX;
	}

	@PUT
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public NoShortcutSerializationWrapper<UserOutVO> updateUser(UpdateUserWrapper in) throws AuthenticationException, AuthorisationException, ServiceException {
		return new NoShortcutSerializationWrapper<UserOutVO>(WebUtil.getServiceLocator().getUserService().updateUser(auth, in.getUser(), in.getPlainNewDepartmentPassword(),
				in.getPlainOldDepartmentPassword(),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_INSTANCES, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_INSTANCES),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_PARENT_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_PARENT_DEPTH),
				Settings.getIntNullable(SettingCodes.API_GRAPH_MAX_USER_CHILDREN_DEPTH, Bundle.SETTINGS, DefaultSettings.API_GRAPH_MAX_USER_CHILDREN_DEPTH)));
	}
}
