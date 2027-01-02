package org.phoenixctms.ctsms.web.conversion;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.LdapEntryVO;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The LDAP server is the component's attribute "provider".
 */
@FacesConverter(value = LdapEntryConverter.CONVERTER_ID)
public class LdapEntryConverter implements Converter {

	public static final String CONVERTER_ID = "ctsms.LdapEntry";
	private static final String PROVIDER_ATTRIBUTE = "provider";

	@Override
	public Object getAsObject(FacesContext facesContext, UIComponent component, String submittedValue) {
		if (submittedValue.trim().equals(CommonUtil.NO_SELECTION_VALUE)) {
			return null;
		} else {
			return getLdapEntry((String) component.getAttributes().get(PROVIDER_ATTRIBUTE), submittedValue);
		}
	}

	@Override
	public String getAsString(FacesContext facesContext, UIComponent component, Object value) {
		if (value == null) {
			return CommonUtil.NO_SELECTION_VALUE;
		} else if (value instanceof String) {
			if (CommonUtil.NO_SELECTION_VALUE.equals(value)) {
				return CommonUtil.NO_SELECTION_VALUE;
			} else {
				return (String) value;
			}
		} else if (value instanceof LdapEntryVO) {
			return ((LdapEntryVO) value).getUsername();
		} else {
			return CommonUtil.NO_SELECTION_VALUE;
		}
	}

	private static Object getLdapEntry(String provider, String username) {
		try {
			return WebUtil.getServiceLocator().getToolsService().getLdapEntry(WebUtil.getAuthentication(), provider, username);
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		}
		return null;
	}
}
