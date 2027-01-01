package org.phoenixctms.ctsms.web.model.department;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;

import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.phoenixctms.ctsms.vo.BundleTextOutVO;
import org.phoenixctms.ctsms.vo.L10nMissingKeyVO;
import org.phoenixctms.ctsms.web.model.shared.L10nBeanBase;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The trusted hosts tab of the site module: the named IP ranges (ctsms-trustedhosts.properties) used by the permissions
 * and the trusted_ip_ranges setting. Global (the same for every site) and without languages: one text, on top of the
 * .properties files key by key.
 */
@Named
@ViewScoped
public class DepartmentTrustedHostsBean extends L10nBeanBase {

	public DepartmentTrustedHostsBean() {
		super();
	}

	@Override
	protected Collection<TextBundle> getBundles() {
		ArrayList<TextBundle> result = new ArrayList<TextBundle>(1);
		result.add(TextBundle.TRUSTED_HOSTS);
		return result;
	}

	@Override
	protected GetParamNames getEntityIdParamName() {
		return GetParamNames.DEPARTMENT_ID;
	}

	@PostConstruct
	private void init() {
		initL10n();
	}

	@Override
	protected Collection<L10nMissingKeyVO> loadL10nMissingKeys(Long entityId, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return new ArrayList<L10nMissingKeyVO>();
	}

	@Override
	protected BundleTextOutVO loadL10nText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getTrustedHostsText(WebUtil.getAuthentication());
	}

	@Override
	protected String loadL10nPropertiesText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getTrustedHostsPropertiesText(WebUtil.getAuthentication());
	}

	@Override
	protected BundleTextOutVO saveL10nText(BundleTextInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		in.setLocale(null); // no languages
		return WebUtil.getServiceLocator().getDepartmentService().setTrustedHostsText(WebUtil.getAuthentication(), in);
	}

	/**
	 * "Trusted hosts from the .properties files ...", without the explanation of the editor label.
	 */
	@Override
	public String getPropertiesEditorLabel(TextBundle bundle) {
		return Messages.getMessage(MessageCodes.L10N_PROPERTIES_EDITOR_LABEL, getBundleLabel(bundle));
	}

	@Override
	protected String getSavedMessageCode() {
		return MessageCodes.DEPARTMENT_TRUSTED_HOSTS_SAVED;
	}

	@Override
	protected String getUnchangedMessageCode() {
		return MessageCodes.DEPARTMENT_TRUSTED_HOSTS_UNCHANGED;
	}

	@Override
	public void setLocale(String locale) {
		super.setLocale(null); // no languages
	}
}
