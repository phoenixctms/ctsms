package org.phoenixctms.ctsms.web.model.department;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.model.SelectItem;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.SignupInstanceInVO;
import org.phoenixctms.ctsms.vo.SignupInstanceOutVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.context.RequestContext;

/**
 * The signup settings tab of the site module: the settings of each Signup web app of bulk-processor (YAML, like its
 * settings.yml), by its signup instance name (Signup's signup_instance_name). The same for all sites. Signup fetches its
 * settings and lays them over its settings.yml (a top-level key replaces the file's; under ctsms_sites a key of a site
 * replaces that key of the same site, a site not in the file is taken as it is).
 */
@ManagedBean
@ViewScoped
public class DepartmentSignupSettingsBean extends ManagedBeanBase {

	// "password: value" lines whose value is no secret reference (secret:<name>, resolved by Signup from its secret store):
	private final static Pattern PLAIN_PASSWORD_REGEXP = Pattern.compile("^\\s*password\\s*:\\s*(['\"]?)([^'\"#\\s][^'\"#]*?)\\1\\s*(#.*)?$", Pattern.MULTILINE);
	private final static String SECRET_REFERENCE_PREFIX = "secret:";

	private static int countPlainPasswords(String text) {
		int count = 0;
		if (text != null) {
			Matcher matcher = PLAIN_PASSWORD_REGEXP.matcher(text);
			while (matcher.find()) {
				if (!matcher.group(2).trim().startsWith(SECRET_REFERENCE_PREFIX)) {
					count++;
				}
			}
		}
		return count;
	}

	private SignupInstanceInVO in;
	private SignupInstanceOutVO out;
	private ArrayList<SelectItem> signupInstances;

	public DepartmentSignupSettingsBean() {
		super();
		in = new SignupInstanceInVO();
		signupInstances = new ArrayList<SelectItem>();
	}

	@Override
	public String addAction() {
		SignupInstanceInVO backup = copy(in);
		in.setId(null);
		in.setVersion(null);
		try {
			out = WebUtil.getServiceLocator().getDepartmentService().addSignupInstance(WebUtil.getAuthentication(), in);
			initIn();
			loadSignupInstances();
			addOperationSuccessMessage(MessageCodes.ADD_OPERATION_SUCCESSFUL);
			warnPlainPasswords();
			return ADD_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			in = backup;
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in = backup;
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		RequestContext requestContext = RequestContext.getCurrentInstance();
		if (requestContext != null) {
			requestContext.addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
		}
	}

	@Override
	protected String changeAction(Long id) {
		// the tab was shown: the list of the signup instances, the selected one kept
		loadSignupInstances();
		if (out != null) {
			load(out.getId());
		}
		return CHANGE_OUTCOME;
	}

	private static SignupInstanceInVO copy(SignupInstanceInVO source) {
		SignupInstanceInVO result = new SignupInstanceInVO();
		result.setId(source.getId());
		result.setName(source.getName());
		result.setSettings(source.getSettings());
		result.setVersion(source.getVersion());
		return result;
	}

	@Override
	public String deleteAction() {
		return deleteAction(in.getId());
	}

	@Override
	public String deleteAction(Long id) {
		try {
			WebUtil.getServiceLocator().getDepartmentService().deleteSignupInstance(WebUtil.getAuthentication(), id);
			out = null;
			initIn();
			loadSignupInstances();
			addOperationSuccessMessage(MessageCodes.DELETE_OPERATION_SUCCESSFUL);
			return DELETE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	public SignupInstanceInVO getIn() {
		return in;
	}

	@Override
	public String getModifiedAnnotation() {
		if (out != null) {
			return WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
		}
		return super.getModifiedAnnotation();
	}

	/**
	 * The selected signup instance (dropdown), null for a new one.
	 */
	public Long getSignupInstanceId() {
		return out != null ? out.getId() : null;
	}

	public ArrayList<SelectItem> getSignupInstances() {
		return signupInstances;
	}

	@PostConstruct
	private void init() {
		loadSignupInstances();
		initIn();
	}

	private void initIn() {
		if (out != null) {
			in.setId(out.getId());
			in.setName(out.getName());
			in.setSettings(out.getSettings());
			in.setVersion(out.getVersion());
		} else {
			in.setId(null);
			in.setName(null);
			in.setSettings(null);
			in.setVersion(null);
		}
	}

	@Override
	public boolean isCreateable() {
		return out == null;
	}

	@Override
	public boolean isCreated() {
		return out != null;
	}

	@Override
	public boolean isEditable() {
		return isCreated();
	}

	@Override
	public boolean isRemovable() {
		return isCreated();
	}

	@Override
	public String loadAction() {
		return loadAction(getSignupInstanceId());
	}

	@Override
	public String loadAction(Long id) {
		out = null;
		if (id != null) {
			try {
				out = WebUtil.getServiceLocator().getDepartmentService().getSignupInstance(WebUtil.getAuthentication(), id);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
		initIn();
		return LOAD_OUTCOME;
	}

	private void loadSignupInstances() {
		signupInstances = new ArrayList<SelectItem>();
		signupInstances.add(new SelectItem(null, Messages.getString(MessageCodes.DEPARTMENT_SIGNUP_INSTANCE_NEW_LABEL)));
		Collection<SignupInstanceOutVO> list = null;
		try {
			list = WebUtil.getServiceLocator().getDepartmentService().getSignupInstances(WebUtil.getAuthentication());
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		if (list != null) {
			Iterator<SignupInstanceOutVO> it = list.iterator();
			while (it.hasNext()) {
				SignupInstanceOutVO signupInstance = it.next();
				signupInstances.add(new SelectItem(signupInstance.getId(), signupInstance.getName()));
			}
		}
	}

	@Override
	public String resetAction() {
		out = null;
		initIn();
		return RESET_OUTCOME;
	}

	/**
	 * Selects a signup instance from the dropdown (null: a new one).
	 */
	public void setSignupInstanceId(Long signupInstanceId) {
		if (signupInstanceId == null ? out != null : (out == null || !signupInstanceId.equals(out.getId()))) {
			loadAction(signupInstanceId);
		}
	}

	@Override
	public String updateAction() {
		SignupInstanceInVO backup = copy(in);
		try {
			out = WebUtil.getServiceLocator().getDepartmentService().updateSignupInstance(WebUtil.getAuthentication(), in);
			initIn();
			loadSignupInstances();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			warnPlainPasswords();
			return UPDATE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			in = backup;
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in = backup;
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	private void warnPlainPasswords() {
		int plainPasswords = countPlainPasswords(in.getSettings());
		if (plainPasswords > 0) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.DEPARTMENT_SIGNUP_SETTINGS_PLAIN_PASSWORDS, plainPasswords);
		}
	}
}
