package org.phoenixctms.ctsms.web.model.department;

import java.util.ArrayList;
import java.util.Collection;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.enumeration.L10nBundle;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.L10nMissingKeyVO;
import org.phoenixctms.ctsms.vo.L10nTextInVO;
import org.phoenixctms.ctsms.vo.L10nTextOutVO;
import org.phoenixctms.ctsms.web.model.shared.L10nBeanBase;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The localization tab of a site: the site names in one locale (one list for all sites), and whether the shown
 * site has a name in that locale.
 */
@ManagedBean
@ViewScoped
public class DepartmentL10nBean extends L10nBeanBase {

	public DepartmentL10nBean() {
		super();
	}

	@Override
	protected Collection<L10nBundle> getBundles() {
		ArrayList<L10nBundle> result = new ArrayList<L10nBundle>(1);
		result.add(L10nBundle.DEPARTMENT_NAMES);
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
	protected L10nTextOutVO loadL10nText(L10nBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getDepartmentL10nText(WebUtil.getAuthentication(), locale);
	}

	@Override
	protected String loadL10nPropertiesText(L10nBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getDepartmentService().getDepartmentL10nPropertiesText(WebUtil.getAuthentication(), locale);
	}

	@Override
	protected L10nTextOutVO saveL10nText(L10nTextInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		L10nTextOutVO result = WebUtil.getServiceLocator().getDepartmentService().setDepartmentL10nText(WebUtil.getAuthentication(), in);
		// the site pickers and filters of this session list the names:
		WebUtil.getSessionScopeBean().clearDepartmentNames();
		return result;
	}
}
