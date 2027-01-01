package org.phoenixctms.ctsms.web.model.inputfield;

import java.util.Collection;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;

import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.phoenixctms.ctsms.vo.BundleTextOutVO;
import org.phoenixctms.ctsms.vo.L10nMissingKeyVO;
import org.phoenixctms.ctsms.web.model.shared.L10nBeanBase;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The localization tab of an input field: the editable localization texts of all input field bundles in one locale,
 * and the keys of the input field (and its usages) that have no text in that locale.
 */
@Named
@ViewScoped
public class InputFieldL10nBean extends L10nBeanBase {

	public InputFieldL10nBean() {
		super();
	}

	@Override
	protected Collection<TextBundle> getBundles() {
		return CommonUtil.getInputFieldL10nBundles();
	}

	@Override
	protected GetParamNames getEntityIdParamName() {
		return GetParamNames.INPUT_FIELD_ID;
	}

	@PostConstruct
	private void init() {
		initL10n();
	}

	@Override
	protected Collection<L10nMissingKeyVO> loadL10nMissingKeys(Long entityId, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getInputFieldService().getInputFieldL10nMissingKeys(WebUtil.getAuthentication(), entityId, locale);
	}

	@Override
	protected BundleTextOutVO loadL10nText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getInputFieldService().getInputFieldL10nText(WebUtil.getAuthentication(), bundle, locale);
	}

	@Override
	protected String loadL10nPropertiesText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getInputFieldService().getInputFieldL10nPropertiesText(WebUtil.getAuthentication(), bundle, locale);
	}

	@Override
	protected BundleTextOutVO saveL10nText(BundleTextInVO in) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getInputFieldService().setInputFieldL10nText(WebUtil.getAuthentication(), in);
	}
}
