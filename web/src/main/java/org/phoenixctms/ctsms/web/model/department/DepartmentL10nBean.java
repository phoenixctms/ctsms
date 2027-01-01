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
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The localization tab of a site: the site names in one locale (one list for all sites), and whether the shown
 * site has a name in that locale.
 */
@Named
@ViewScoped
public class DepartmentL10nBean extends L10nBeanBase {

	public DepartmentL10nBean() {
		super();
	}

	@Override
	protected Collection<TextBundle> getBundles() {
		ArrayList<TextBundle> result = new ArrayList<TextBundle>(1);
		result.add(TextBundle.DEPARTMENT_NAMES);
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
		return WebUtil.getServiceLocator().getDepartmentService().getDepartmentL10nMissingKeys(WebUtil.getAuthentication(), entityId, locale);
	}

	@Override
	protected BundleTextOutVO loadL10nText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getDepartmentL10nText(WebUtil.getAuthentication(), locale);
	}

	@Override
	protected String loadL10nPropertiesText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getDepartmentL10nPropertiesText(WebUtil.getAuthentication(), locale);
	}

	@Override
	protected BundleTextOutVO saveL10nText(BundleTextInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		BundleTextOutVO result = WebUtil.getServiceLocator().getDepartmentService().setDepartmentL10nText(WebUtil.getAuthentication(), in);
		// the site pickers and filters of this session list the names:
		WebUtil.getSessionScopeBean().clearDepartmentNames();
		return result;
	}
}
