package org.phoenixctms.ctsms.web.model.department;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.TreeSet;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;
import jakarta.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DepartmentFiles;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.phoenixctms.ctsms.vo.BundleTextOutVO;
import org.phoenixctms.ctsms.vo.DepartmentSettingsBundleVO;
import org.phoenixctms.ctsms.vo.FileOutVO;
import org.phoenixctms.ctsms.vo.L10nMissingKeyVO;
import org.phoenixctms.ctsms.web.model.shared.L10nBeanBase;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

import com.google.gson.Gson;

/**
 * The settings tab of the site module: the settings and labels of documents (the *-settings.properties and
 * *-labels.properties files) a site sets for itself. One text per site and bundle (labels: and language), on top of the
 * .properties files key by key, for the documents of this site only. The bundle is picked from a list, as there are
 * many.
 */
@Named
@ViewScoped
public class DepartmentSettingsBean extends L10nBeanBase {

	private LinkedHashMap<TextBundle, DepartmentSettingsBundleVO> bundles;
	private TextBundle bundle;

	public DepartmentSettingsBean() {
		super();
	}

	/**
	 * Another bundle was picked.
	 */
	public void changeBundle() {
		if (!isLocalized()) {
			super.setLocale(null);
		}
		resetEditors();
		reloadTexts();
		appendRequestContextCallbackArgs(true);
	}

	public String getBundle() {
		return bundle != null ? bundle.name() : null;
	}

	@Override
	public String getBundleEditorLabel(TextBundle bundle) {
		if (isLocalized(bundle)) {
			return Messages.getMessage(MessageCodes.DEPARTMENT_SETTINGS_LABELS_EDITOR_LABEL, getBundleLabel(bundle), getEditorLocaleLabel());
		}
		return Messages.getMessage(MessageCodes.DEPARTMENT_SETTINGS_EDITOR_LABEL, getBundleLabel(bundle));
	}

	// a StringBuilder, as the JSF 2.1 annotation scanner may miss a bean with string concatenation (invokedynamic), see JsfAnnotationScanCheck:
	@Override
	public String getBundleLabel(TextBundle bundle) {
		return bundle != null
				? Messages.getString(new StringBuilder(MessageCodes.DEPARTMENT_SETTINGS_BUNDLE_LABEL_PREFIX).append(bundle.name().toLowerCase(Locale.ROOT)).toString())
				: "";
	}

	/**
	 * The bundles to pick from.
	 */
	public ArrayList<SelectItem> getBundleItems() {
		ArrayList<SelectItem> result = new ArrayList<SelectItem>();
		if (bundles != null) {
			Iterator<TextBundle> it = bundles.keySet().iterator();
			while (it.hasNext()) {
				TextBundle item = it.next();
				result.add(new SelectItem(item.name(), getBundleLabel(item)));
			}
		}
		return result;
	}

	/**
	 * Only the picked bundle has an editor. None before the bundles are loaded (the constructor of the base class asks).
	 */
	@Override
	protected Collection<TextBundle> getBundles() {
		ArrayList<TextBundle> result = new ArrayList<TextBundle>(1);
		if (bundle != null) {
			result.add(bundle);
		}
		return result;
	}

	/**
	 * "CV (PDF) - settings from the .properties files ...", without the explanation of the editor label.
	 */
	@Override
	public String getPropertiesEditorLabel(TextBundle bundle) {
		return Messages.getMessage(MessageCodes.L10N_PROPERTIES_EDITOR_LABEL, getBundleLabel(bundle));
	}

	@Override
	public String getBundleTabTitle(TextBundle bundle) {
		return getBundleLabel(bundle);
	}

	@Override
	protected GetParamNames getEntityIdParamName() {
		return GetParamNames.DEPARTMENT_ID;
	}

	/**
	 * What the editor suggests (Ctrl-Space), as JSON: the keys the site can set in the picked bundle, the keys among them
	 * that take a file, and the files of the site as the values of such a key ("file:&lt;folder&gt;&lt;file name&gt;").
	 */
	public String getHintsJson() {
		LinkedHashMap<String, Object> hints = new LinkedHashMap<String, Object>();
		DepartmentSettingsBundleVO bundleVO = bundle != null && bundles != null ? bundles.get(bundle) : null;
		hints.put("keys", bundleVO != null ? bundleVO.getKeys() : new ArrayList<String>());
		hints.put("fileKeys", bundleVO != null ? bundleVO.getFileKeys() : new ArrayList<String>());
		TreeSet<String> files = new TreeSet<String>();
		Long departmentId = getEntityId();
		if (departmentId != null && bundleVO != null && bundleVO.getFileKeys().size() > 0) {
			try {
				Iterator<FileOutVO> it = WebUtil.getServiceLocator().getFileService()
						.getFiles(WebUtil.getAuthentication(), FileModule.DEPARTMENT_DOCUMENT, departmentId, null, true, null, null, null, null).iterator();
				while (it.hasNext()) {
					FileOutVO file = it.next();
					if (!CommonUtil.isEmptyString(file.getFileName())) {
						// as it is written in a properties text: a backslash is doubled
						files.add(DepartmentFiles.toReference(file.getLogicalPath(), file.getFileName()).replace("\\", "\\\\"));
					}
				}
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				// no suggestions
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		hints.put("files", files);
		return new Gson().toJson(hints);
	}

	@PostConstruct
	private void init() {
		bundles = new LinkedHashMap<TextBundle, DepartmentSettingsBundleVO>();
		try {
			Iterator<DepartmentSettingsBundleVO> it = WebUtil.getServiceLocator().getDepartmentService().getDepartmentSettingsBundles(WebUtil.getAuthentication()).iterator();
			while (it.hasNext()) {
				DepartmentSettingsBundleVO bundleVO = it.next();
				bundles.put(bundleVO.getBundle(), bundleVO);
			}
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		bundle = bundles.size() > 0 ? bundles.keySet().iterator().next() : null;
		resetEditors();
		initL10n();
	}

	/**
	 * Labels have a text per language, settings have one.
	 */
	public boolean isLocalized() {
		return isLocalized(bundle);
	}

	private boolean isLocalized(TextBundle bundle) {
		DepartmentSettingsBundleVO bundleVO = bundle != null && bundles != null ? bundles.get(bundle) : null;
		return bundleVO != null && bundleVO.getLocalized();
	}

	@Override
	protected Collection<L10nMissingKeyVO> loadL10nMissingKeys(Long entityId, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return new ArrayList<L10nMissingKeyVO>();
	}

	@Override
	protected String loadL10nPropertiesText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getDepartmentSettingsPropertiesText(WebUtil.getAuthentication(), bundle, isLocalized(bundle) ? locale : null);
	}

	@Override
	protected BundleTextOutVO loadL10nText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		Long departmentId = getEntityId();
		if (departmentId == null) {
			return null;
		}
		return WebUtil.getServiceLocator().getDepartmentService().getDepartmentSettingsText(WebUtil.getAuthentication(), departmentId, bundle, isLocalized(bundle) ? locale : null);
	}

	@Override
	protected String getSavedMessageCode() {
		return MessageCodes.DEPARTMENT_SETTINGS_SAVED;
	}

	@Override
	protected String getUnchangedMessageCode() {
		return MessageCodes.DEPARTMENT_SETTINGS_UNCHANGED;
	}

	@Override
	protected BundleTextOutVO saveL10nText(BundleTextInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		in.setDepartmentId(getEntityId());
		if (!isLocalized(in.getBundle())) {
			in.setLocale(null);
		}
		return WebUtil.getServiceLocator().getDepartmentService().setDepartmentSettingsText(WebUtil.getAuthentication(), in);
	}

	public void setBundle(String name) {
		if (bundles != null && name != null) {
			Iterator<TextBundle> it = bundles.keySet().iterator();
			while (it.hasNext()) {
				TextBundle item = it.next();
				if (item.name().equals(name)) {
					bundle = item;
					return;
				}
			}
		}
	}

	@Override
	public void setLocale(String locale) {
		super.setLocale(isLocalized() ? locale : null);
	}
}
