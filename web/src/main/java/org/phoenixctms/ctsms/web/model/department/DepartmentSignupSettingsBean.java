package org.phoenixctms.ctsms.web.model.department;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.SignupInstanceInVO;
import org.phoenixctms.ctsms.vo.SignupInstanceOutVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.DateUtil;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.context.RequestContext;

import com.google.gson.Gson;

/**
 * The signup settings tab of the site module: the settings of each Signup web app of bulk-processor (YAML, like its
 * settings.yml), by its signup instance name (Signup's signup_instance_name). The same for all sites. Signup fetches its
 * settings and lays them over the sites (ctsms_sites) of its settings.yml: the settings are the sites by their key, a key
 * of a site replaces that key of the same site, a site not in the file is taken as it is; the other settings stay in
 * the file.
 */
@ManagedBean
@ViewScoped
public class DepartmentSignupSettingsBean extends ManagedBeanBase {

	// "password: value" lines whose value is no secret reference (secret:<name>, resolved by Signup from its secret store):
	private final static Pattern PLAIN_PASSWORD_REGEXP = Pattern.compile("^\\s*password\\s*:\\s*(['\"]?)([^'\"#\\s][^'\"#]*?)\\1\\s*(#.*)?$", Pattern.MULTILINE);
	private final static String SECRET_REFERENCE_PREFIX = "secret:";
	// the settings of a new signup instance: the keys Signup understands, commented out and described
	private final static String TEMPLATE_RESOURCE = "/org/phoenixctms/ctsms/web/department/signup-settings-template.yml";
	// a key line of the template (commented out, "#  key: value"); "##" lines describe the next key
	private final static Pattern TEMPLATE_KEY_REGEXP = Pattern.compile("^#( *)([A-Za-z0-9_]+):");
	// a template key line marked "# name": a name of the user's own (a site key, a language), "*" in the paths of the
	// completion, and its parent a key whose children are names
	private final static Pattern TEMPLATE_NAME_MARK_REGEXP = Pattern.compile("#\\s*name\\s*$");
	private static String template = null;
	private static String hintsJson = null;

	private static synchronized String getTemplate() {
		if (template == null) {
			try (InputStream in = DepartmentSignupSettingsBean.class.getResourceAsStream(TEMPLATE_RESOURCE)) {
				template = in != null ? new String(in.readAllBytes(), StandardCharsets.UTF_8) : "";
			} catch (IOException e) {
				template = "";
			}
		}
		return template;
	}

	/**
	 * The keys of the template by their parent path (e.g. "*" for a site, "*.credentials.*" for a language), and the keys
	 * whose children are names (marked "# name" in the template; "" for the top level, whose keys are the sites), as JSON
	 * for the key completion of the editor (Ctrl-Space): the template is the only place they are kept.
	 */
	public static synchronized String getHintsJson() {
		if (hintsJson == null) {
			LinkedHashMap<String, LinkedHashSet<String>> keys = new LinkedHashMap<String, LinkedHashSet<String>>();
			LinkedHashSet<String> namedChildren = new LinkedHashSet<String>();
			ArrayList<Integer> indents = new ArrayList<Integer>();
			ArrayList<String> path = new ArrayList<String>();
			for (String line : getTemplate().split("\\r?\\n")) {
				Matcher matcher = TEMPLATE_KEY_REGEXP.matcher(line);
				if (!matcher.find()) {
					continue;
				}
				int indent = matcher.group(1).length();
				while (indents.size() > 0 && indents.get(indents.size() - 1) >= indent) {
					indents.remove(indents.size() - 1);
					path.remove(path.size() - 1);
				}
				String parent = String.join(".", path);
				String key = matcher.group(2);
				if (TEMPLATE_NAME_MARK_REGEXP.matcher(line).find()) {
					namedChildren.add(path.size() > 0 ? path.get(path.size() - 1) : "");
					key = "*"; // a site key or a language: not suggested
				} else {
					// no lambda: the JSF 2.1 annotation scanner may miss a bean with invokedynamic (see JsfAnnotationScanCheck)
					LinkedHashSet<String> parentKeys = keys.get(parent);
					if (parentKeys == null) {
						parentKeys = new LinkedHashSet<String>();
						keys.put(parent, parentKeys);
					}
					parentKeys.add(key);
				}
				indents.add(indent);
				path.add(key);
			}
			LinkedHashMap<String, Object> hints = new LinkedHashMap<String, Object>();
			hints.put("keys", keys);
			hints.put("namedChildren", namedChildren);
			hintsJson = new Gson().toJson(hints);
		}
		return hintsJson;
	}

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
	// the saved signup instances: id by name
	private TreeMap<String, Long> signupInstanceIds;

	public DepartmentSignupSettingsBean() {
		super();
		in = new SignupInstanceInVO();
		signupInstanceIds = new TreeMap<String, Long>();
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

	public String getKeyHintsJson() {
		return getHintsJson();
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
	 * What the Signup web app reported on the settings it fetched last: applied or not (why not), and whether it has not fetched
	 * the saved version yet (it fetches every ctsms_settings_refresh_secs, 300 s by default); null for a new signup instance.
	 */
	public String getReportStatus() {
		if (out == null) {
			return null;
		}
		if (out.getReportTimestamp() == null) {
			return Messages.getMessage(MessageCodes.DEPARTMENT_SIGNUP_SETTINGS_NO_REPORT);
		}
		String reporter = out.getReporter() != null ? out.getReporter() : "";
		String reportedVersion = out.getReportedVersion() != null ? out.getReportedVersion().toString() : "";
		String reportTimestamp = DateUtil.getDateTimeFormat().format(out.getReportTimestamp());
		StringBuilder result = new StringBuilder();
		if (out.getReportMessage() == null) {
			result.append(Messages.getMessage(MessageCodes.DEPARTMENT_SIGNUP_SETTINGS_REPORT_APPLIED, reporter, reportedVersion, reportTimestamp));
		} else {
			result.append(Messages.getMessage(MessageCodes.DEPARTMENT_SIGNUP_SETTINGS_REPORT_NOT_APPLIED, reporter, reportedVersion, reportTimestamp,
					out.getReportMessage()));
		}
		if (out.getReportedVersion() == null || out.getReportedVersion() < out.getVersion()) {
			result.append(" ");
			result.append(Messages.getMessage(MessageCodes.DEPARTMENT_SIGNUP_SETTINGS_REPORT_OUTDATED, Long.toString(out.getVersion())));
		}
		return result.toString();
	}

	/**
	 * The style of the report status, like a job status: red if Signup did not apply the version it fetched, green if it did,
	 * none without a report.
	 */
	public String getReportStyleClass() {
		if (out == null || out.getReportTimestamp() == null) {
			return "";
		}
		return out.getReportMessage() != null ? "ctsms-text-red" : "ctsms-text-green";
	}

	/**
	 * The site keys of the Signup web app's settings.yml, as it reported them: Ctrl-Space suggests them at the top level of the
	 * editor (a key matching no site there is a new site, which needs credentials).
	 */
	public String getReportedSitesJson() {
		return new Gson().toJson(out != null ? out.getReportedSites() : new ArrayList<String>());
	}

	/**
	 * The names of the saved signup instances containing the query (case-insensitive); a name not in the list is a new one.
	 */
	public List<String> completeSignupInstanceName(String query) {
		ArrayList<String> result = new ArrayList<String>();
		String lowerCaseQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
		Iterator<String> it = signupInstanceIds.keySet().iterator();
		while (it.hasNext()) {
			String name = it.next();
			if (name.toLowerCase(Locale.ROOT).contains(lowerCaseQuery)) {
				result.add(name);
			}
		}
		return result;
	}

	/**
	 * The name was entered or picked: a saved signup instance of that name is loaded (to change or delete it), another name is
	 * a new one (to add): the settings in the editor are kept, so a signup instance can be copied (or renamed: added under the
	 * new name, the old one deleted).
	 */
	public void handleSignupInstanceNameChange() {
		String name = in.getName() != null ? in.getName().trim() : null;
		in.setName(name);
		Long id = name != null ? signupInstanceIds.get(name) : null;
		if (id != null) {
			if (out == null || !id.equals(out.getId())) {
				loadAction(id);
			}
		} else if (out != null) {
			out = null;
			in.setId(null);
			in.setVersion(null);
		}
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
			// a new signup instance starts with the keys Signup understands, commented out:
			in.setSettings(getTemplate());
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
		return loadAction(out != null ? out.getId() : null);
	}

	@Override
	public String loadAction(Long id) {
		if (id == null) {
			out = null;
			initIn();
			return LOAD_OUTCOME;
		}
		try {
			out = WebUtil.getServiceLocator().getDepartmentService().getSignupInstance(WebUtil.getAuthentication(), id);
			initIn();
			return LOAD_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		// the selected instance and the edited settings are kept
		return ERROR_OUTCOME;
	}

	private void loadSignupInstances() {
		signupInstanceIds = new TreeMap<String, Long>();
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
				signupInstanceIds.put(signupInstance.getName(), signupInstance.getId());
			}
		}
	}

	@Override
	public String resetAction() {
		out = null;
		initIn();
		return RESET_OUTCOME;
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
