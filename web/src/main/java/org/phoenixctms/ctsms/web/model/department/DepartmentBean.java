package org.phoenixctms.ctsms.web.model.department;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;

import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.js.JsUtil;
import org.phoenixctms.ctsms.security.CredentialSecretRefresh;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.DepartmentAssociationCountsVO;
import org.phoenixctms.ctsms.vo.DepartmentInVO;
import org.phoenixctms.ctsms.vo.DepartmentNameL10nKeyUsageVO;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.vo.PasswordPolicyVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.phoenixctms.ctsms.web.bundle.DepartmentLabels;
import org.primefaces.PrimeFaces;

/**
 * The main tab of a department (site): name key, visibility, and the site password when a new site is created.
 */
@Named
@ViewScoped
public class DepartmentBean extends ManagedBeanBase {

	public static void copyDepartmentOutToIn(DepartmentInVO in, DepartmentOutVO out) {
		if (in != null && out != null) {
			in.setId(out.getId());
			in.setVersion(out.getVersion());
			in.setNameL10nKey(out.getNameL10nKey());
			in.setVisible(out.getVisible());
		}
	}

	public static void initDepartmentDefaultValues(DepartmentInVO in) {
		if (in != null) {
			in.setId(null);
			in.setVersion(null);
			in.setNameL10nKey(null);
			in.setVisible(true);
		}
	}

	public static DepartmentAssociationCountsVO getAssociationCounts(Long departmentId) {
		if (departmentId != null) {
			try {
				return WebUtil.getServiceLocator().getDepartmentService().getDepartmentAssociationCounts(WebUtil.getAuthentication(), departmentId);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return null;
	}

	private DepartmentInVO in;
	private DepartmentOutVO out;
	private String newPassword;
	private String passwordConfirmation;
	private boolean passwordSecret;
	private PasswordPolicyVO passwordPolicy;
	private ArrayList<String> nameL10nKeyUsages;
	private HashMap<String, Object> tabCountMap;
	private HashMap<String, String> tabTitleMap;

	public DepartmentBean() {
		super();
		tabCountMap = new HashMap<String, Object>();
		tabTitleMap = new HashMap<String, String>();
		nameL10nKeyUsages = new ArrayList<String>();
	}

	@Override
	public String addAction() {
		DepartmentInVO backup = new DepartmentInVO(in);
		in.setId(null);
		in.setVersion(null);
		if (newPassword == null || !newPassword.equals(passwordConfirmation)) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_ERROR, MessageCodes.DEPARTMENT_PASSWORD_CONFIRMATION_MISMATCH);
			return ERROR_OUTCOME;
		}
		Boolean secret = passwordSecret ? Boolean.TRUE : null;
		try {
			out = WebUtil.getServiceLocator().getDepartmentService().addDepartment(WebUtil.getAuthentication(), in, newPassword, secret);
			boolean applied = CredentialSecretRefresh.isDepartmentPasswordSecretApplied(out.getNameL10nKey(), secret, newPassword);
			clearPasswords();
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.ADD_OPERATION_SUCCESSFUL);
			if (!applied) {
				Messages.addLocalizedMessage(FacesMessage.SEVERITY_WARN, MessageCodes.CREDENTIAL_SECRET_NOT_CHANGED, getPasswordSecretName(out.getNameL10nKey()));
			}
			// the site lists of the session (filters, pickers) list the names:
			WebUtil.getSessionScopeBean().clearDepartmentNames();
			return ADD_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		PrimeFaces requestContext = PrimeFaces.current();
		if (requestContext != null) {
			requestContext.ajax().addCallbackParam(JSValues.AJAX_WINDOW_TITLE_BASE64.toString(), JsUtil.encodeBase64(getTitle(operationSuccess), false));
			requestContext.ajax().addCallbackParam(JSValues.AJAX_WINDOW_NAME.toString(), getWindowName(operationSuccess));
			requestContext.ajax().addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
			requestContext.ajax().addCallbackParam(JSValues.AJAX_ROOT_ENTITY_CREATED.toString(), out != null);
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_DEPARTMENT_FILE_TAB_TITLE_BASE64, JSValues.AJAX_DEPARTMENT_FILE_COUNT,
					MessageCodes.DEPARTMENT_FILES_TAB_TITLE, MessageCodes.DEPARTMENT_FILES_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_DEPARTMENT_FILE_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_DEPARTMENT_JOB_TAB_TITLE_BASE64, JSValues.AJAX_DEPARTMENT_JOB_COUNT,
					MessageCodes.DEPARTMENT_JOBS_TAB_TITLE, MessageCodes.DEPARTMENT_JOBS_TAB_TITLE_WITH_COUNT, tabCountMap.get(JSValues.AJAX_DEPARTMENT_JOB_COUNT.toString()));
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_DEPARTMENT_JOURNAL_TAB_TITLE_BASE64, JSValues.AJAX_DEPARTMENT_JOURNAL_ENTRY_COUNT,
					MessageCodes.DEPARTMENT_JOURNAL_TAB_TITLE, MessageCodes.DEPARTMENT_JOURNAL_TAB_TITLE_WITH_COUNT,
					tabCountMap.get(JSValues.AJAX_DEPARTMENT_JOURNAL_ENTRY_COUNT.toString()));
		}
	}

	@Override
	protected String changeAction(Long id) {
		out = null;
		if (id != null) {
			try {
				out = WebUtil.getServiceLocator().getDepartmentService().getDepartment(WebUtil.getAuthentication(), id);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
		initIn();
		initSets();
		return CHANGE_OUTCOME;
	}

	private void clearPasswords() {
		newPassword = null;
		passwordConfirmation = null;
		passwordSecret = false;
	}

	/**
	 * A new site's password can be written to the secret departments/&lt;name l10n key&gt;: the ctsms host has a secrets
	 * directory.
	 */
	public boolean isPasswordSecretAvailable() {
		return CredentialSecretRefresh.isSecretStoreAvailable();
	}

	/**
	 * @param nameL10nKey the key typed on the new-site form, null if it was refused (e.g. emptied)
	 */
	public String getPasswordSecretName(String nameL10nKey) {
		String name = CredentialSecretRefresh.getDepartmentPasswordSecretName(nameL10nKey);
		return name != null ? name : CredentialSecretRefresh.DEPARTMENT_PASSWORD_SECRET_PREFIX + "...";
	}

	public boolean isPasswordSecret() {
		return passwordSecret;
	}

	public void setPasswordSecret(boolean passwordSecret) {
		this.passwordSecret = passwordSecret;
	}

	@Override
	public String deleteAction() {
		return deleteAction(in.getId());
	}

	@Override
	public String deleteAction(Long id) {
		try {
			out = WebUtil.getServiceLocator().getDepartmentService().deleteDepartment(WebUtil.getAuthentication(), id);
			out = null;
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.DELETE_OPERATION_SUCCESSFUL);
			// the site lists of the session (filters, pickers) list the names:
			WebUtil.getSessionScopeBean().clearDepartmentNames();
			return DELETE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	public DepartmentInVO getIn() {
		return in;
	}

	@Override
	public String getModifiedAnnotation() {
		if (out != null) {
			return WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
		} else {
			return super.getModifiedAnnotation();
		}
	}

	public ArrayList<String> getNameL10nKeyUsages() {
		return nameL10nKeyUsages;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public DepartmentOutVO getOut() {
		return out;
	}

	public String getPasswordConfirmation() {
		return passwordConfirmation;
	}

	public PasswordPolicyVO getPasswordPolicy() {
		if (passwordPolicy == null) {
			passwordPolicy = getDepartmentPasswordPolicy();
		}
		return passwordPolicy;
	}

	public static PasswordPolicyVO getDepartmentPasswordPolicy() {
		PasswordPolicyVO result = null;
		try {
			result = WebUtil.getServiceLocator().getDepartmentService().getDepartmentPasswordPolicy(WebUtil.getAuthentication());
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		return result != null ? result : new PasswordPolicyVO();
	}

	public String getPasswordPolicyMeterJson() {
		return WebUtil.getPasswordPolicyMeterJson(getPasswordPolicy());
	}

	public String getTabTitle(String tab) {
		return tabTitleMap.get(tab);
	}

	@Override
	public String getTitle() {
		return getTitle(WebUtil.getLongParamValue(GetParamNames.DEPARTMENT_ID) == null);
	}

	private String getTitle(boolean operationSuccess) {
		if (out != null) {
			return Messages.getMessage(MessageCodes.DEPARTMENT_TITLE, Long.toString(out.getId()), CommonUtil.departmentOutVOToString(out));
		} else {
			return Messages.getString(operationSuccess ? MessageCodes.CREATE_NEW_DEPARTMENT : MessageCodes.ERROR_LOADING_DEPARTMENT);
		}
	}

	@Override
	public String getWindowName() {
		return getWindowName(WebUtil.getLongParamValue(GetParamNames.DEPARTMENT_ID) == null);
	}

	private String getWindowName(boolean operationSuccess) {
		if (out != null) {
			return String.format(JSValues.DEPARTMENT_ENTITY_WINDOW_NAME.toString(), Long.toString(out.getId()), WebUtil.getWindowNameUniqueToken());
		} else {
			if (operationSuccess) {
				return String.format(JSValues.DEPARTMENT_ENTITY_WINDOW_NAME.toString(), JSValues.NEW_ENTITY_WINDOW_NAME_SUFFIX.toString(), "");
			} else {
				Long departmentId = WebUtil.getLongParamValue(GetParamNames.DEPARTMENT_ID);
				if (departmentId != null) {
					return String.format(JSValues.DEPARTMENT_ENTITY_WINDOW_NAME.toString(), departmentId.toString(), WebUtil.getWindowNameUniqueToken());
				} else {
					return String.format(JSValues.DEPARTMENT_ENTITY_WINDOW_NAME.toString(), JSValues.NEW_ENTITY_WINDOW_NAME_SUFFIX.toString(), "");
				}
			}
		}
	}

	@PostConstruct
	private void init() {
		Long id = WebUtil.getLongParamValue(GetParamNames.DEPARTMENT_ID);
		if (id != null) {
			this.load(id);
		} else {
			this.change();
		}
	}

	private void initIn() {
		if (in == null) {
			in = new DepartmentInVO();
		}
		if (out != null) {
			copyDepartmentOutToIn(in, out);
		} else {
			initDepartmentDefaultValues(in);
		}
	}

	private void initSets() {
		tabCountMap.clear();
		tabTitleMap.clear();
		Object fileCount = (out == null ? null : WebUtil.getFileCountSafe(FileModule.DEPARTMENT_DOCUMENT, in.getId()));
		tabCountMap.put(JSValues.AJAX_DEPARTMENT_FILE_COUNT.toString(), fileCount);
		tabTitleMap.put(JSValues.AJAX_DEPARTMENT_FILE_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.DEPARTMENT_FILES_TAB_TITLE, MessageCodes.DEPARTMENT_FILES_TAB_TITLE_WITH_COUNT, fileCount));
		Long count = (out == null ? null : WebUtil.getJobCount(JobModule.DEPARTMENT_JOB, in.getId()));
		tabCountMap.put(JSValues.AJAX_DEPARTMENT_JOB_COUNT.toString(), count);
		tabTitleMap.put(JSValues.AJAX_DEPARTMENT_JOB_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.DEPARTMENT_JOBS_TAB_TITLE, MessageCodes.DEPARTMENT_JOBS_TAB_TITLE_WITH_COUNT, count));
		Object journalCount = (out == null ? null : WebUtil.getJournalCountSafe(JournalModule.DEPARTMENT_JOURNAL, in.getId()));
		tabCountMap.put(JSValues.AJAX_DEPARTMENT_JOURNAL_ENTRY_COUNT.toString(), journalCount);
		tabTitleMap.put(JSValues.AJAX_DEPARTMENT_JOURNAL_ENTRY_COUNT.toString(),
				WebUtil.getTabTitleString(MessageCodes.DEPARTMENT_JOURNAL_TAB_TITLE, MessageCodes.DEPARTMENT_JOURNAL_TAB_TITLE_WITH_COUNT, journalCount));
		loadNameL10nKeyUsages();
	}

	private void loadNameL10nKeyUsages() {
		nameL10nKeyUsages.clear();
		if (out != null) {
			Collection<DepartmentNameL10nKeyUsageVO> usages = null;
			try {
				usages = WebUtil.getServiceLocator().getDepartmentService().getDepartmentNameL10nKeyUsages(WebUtil.getAuthentication(), out.getId());
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			if (usages != null) {
				Iterator<DepartmentNameL10nKeyUsageVO> it = usages.iterator();
				while (it.hasNext()) {
					DepartmentNameL10nKeyUsageVO usage = it.next();
					if (usage.getType() != null) {
						switch (usage.getType()) {
							case PROBAND_ALIAS_FORMAT:
								nameL10nKeyUsages.add(DepartmentLabels.getMessageLocalized("department_name_l10n_key_usage_proband_alias_format",
										CommonUtil.trialOutVOToString(usage.getTrial())));
								break;
							case SETTING:
								nameL10nKeyUsages.add(DepartmentLabels.getMessageLocalized("department_name_l10n_key_usage_setting", usage.getKey(), usage.getBundle()));
								break;
							default:
								break;
						}
					}
				}
			}
		}
	}

	@Override
	public boolean isCreateable() {
		return WebUtil.getModuleEnabled(DBModule.DEPARTMENT_DB);
	}

	@Override
	public boolean isCreated() {
		return out != null;
	}

	@Override
	public boolean isEditable() {
		return WebUtil.getModuleEnabled(DBModule.DEPARTMENT_DB) && super.isEditable();
	}

	public boolean isNameL10nKeyUsed() {
		return !nameL10nKeyUsages.isEmpty();
	}

	@Override
	public boolean isRemovable() {
		return WebUtil.getModuleEnabled(DBModule.DEPARTMENT_DB) && super.isRemovable();
	}

	public boolean isTabEmphasized(String tab) {
		return WebUtil.isTabCountEmphasized(tabCountMap.get(tab));
	}

	@Override
	public String loadAction() {
		return loadAction(in.getId());
	}

	@Override
	public String loadAction(Long id) {
		out = null;
		try {
			out = WebUtil.getServiceLocator().getDepartmentService().getDepartment(WebUtil.getAuthentication(), id);
			return LOAD_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} finally {
			initIn();
			initSets();
		}
		return ERROR_OUTCOME;
	}

	@Override
	public String resetAction() {
		out = null;
		clearPasswords();
		initIn();
		initSets();
		return RESET_OUTCOME;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public void setPasswordConfirmation(String passwordConfirmation) {
		this.passwordConfirmation = passwordConfirmation;
	}

	@Override
	public String updateAction() {
		try {
			out = WebUtil.getServiceLocator().getDepartmentService().updateDepartment(WebUtil.getAuthentication(), in);
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			// the site lists of the session (filters, pickers) list the names:
			WebUtil.getSessionScopeBean().clearDepartmentNames();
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
