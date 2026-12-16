package org.phoenixctms.ctsms.web.model.department;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.CredentialSecretRefresh;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.vo.PasswordPolicyVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.context.RequestContext;

/**
 * The site password tab: changes the password that protects the site's data key. The data key stays the same,
 * so nothing is re-encrypted; the users of the site get their copy of the key re-encrypted.
 */
@ManagedBean
@ViewScoped
public class DepartmentPasswordBean extends ManagedBeanBase {

	private Long departmentId;
	private DepartmentOutVO out;
	private String oldPassword;
	private String newPassword;
	private String passwordConfirmation;
	private String nameL10nKey;
	private boolean passwordSecret;
	private boolean passwordSecretExisting;
	private PasswordPolicyVO passwordPolicy;

	public DepartmentPasswordBean() {
		super();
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
		departmentId = id;
		out = null;
		DepartmentOutVO department = id != null ? WebUtil.getDepartmentOut(id) : null;
		nameL10nKey = department != null ? department.getNameL10nKey() : null;
		clearPasswords();
		return CHANGE_OUTCOME;
	}

	private void clearPasswords() {
		oldPassword = null;
		newPassword = null;
		passwordConfirmation = null;
		passwordSecretExisting = CredentialSecretRefresh.isDepartmentPasswordSecretExisting(nameL10nKey);
		passwordSecret = passwordSecretExisting;
	}

	/**
	 * The password secret departments/&lt;name l10n key&gt; can be written: the ctsms host has a secrets directory and the
	 * name l10n key is a valid secret name.
	 */
	public boolean isPasswordSecretAvailable() {
		return getPasswordSecretName() != null && CredentialSecretRefresh.isSecretStoreAvailable();
	}

	public String getPasswordSecretName() {
		return CredentialSecretRefresh.getDepartmentPasswordSecretName(nameL10nKey);
	}

	public boolean isPasswordSecret() {
		return passwordSecret;
	}

	public void setPasswordSecret(boolean passwordSecret) {
		this.passwordSecret = passwordSecret;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public String getOldPassword() {
		return oldPassword;
	}

	public String getPasswordConfirmation() {
		return passwordConfirmation;
	}

	public PasswordPolicyVO getPasswordPolicy() {
		if (passwordPolicy == null) {
			passwordPolicy = DepartmentBean.getDepartmentPasswordPolicy();
		}
		return passwordPolicy;
	}

	public String getPasswordPolicyMeterJson() {
		return WebUtil.getPasswordPolicyMeterJson(getPasswordPolicy());
	}

	@Override
	public String getModifiedAnnotation() {
		if (out != null) {
			return WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
		} else {
			return super.getModifiedAnnotation();
		}
	}

	@PostConstruct
	private void init() {
		changeAction(WebUtil.getLongParamValue(GetParamNames.DEPARTMENT_ID));
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	@Override
	public boolean isCreated() {
		return departmentId != null;
	}

	@Override
	public boolean isEditable() {
		return isCreated();
	}

	@Override
	public String resetAction() {
		clearPasswords();
		return RESET_OUTCOME;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}

	public void setPasswordConfirmation(String passwordConfirmation) {
		this.passwordConfirmation = passwordConfirmation;
	}

	@Override
	public String updateAction() {
		if (newPassword == null || !newPassword.equals(passwordConfirmation)) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_ERROR, MessageCodes.DEPARTMENT_PASSWORD_CONFIRMATION_MISMATCH);
			return ERROR_OUTCOME;
		}
		// not ticked: the file shown as existing is deleted; one that appeared since then is only updated
		Boolean secret = passwordSecret ? Boolean.TRUE : (passwordSecretExisting ? Boolean.FALSE : null);
		try {
			out = WebUtil.getServiceLocator().getDepartmentService().changeDepartmentPassword(WebUtil.getAuthentication(), departmentId, newPassword, oldPassword, secret);
			// the site could have been renamed since the tab was loaded:
			nameL10nKey = out.getNameL10nKey();
			boolean applied = CredentialSecretRefresh.isDepartmentPasswordSecretApplied(nameL10nKey, secret, newPassword);
			clearPasswords();
			addOperationSuccessMessage(MessageCodes.DEPARTMENT_PASSWORD_CHANGED);
			if (!applied) {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.CREDENTIAL_SECRET_NOT_CHANGED, getPasswordSecretName());
			}
			return UPDATE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}
}
