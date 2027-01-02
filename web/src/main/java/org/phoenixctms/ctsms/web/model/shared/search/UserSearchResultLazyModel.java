package org.phoenixctms.ctsms.web.model.shared.search;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import jakarta.faces.application.FacesMessage;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.PasswordOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

public class UserSearchResultLazyModel extends SearchResultLazyModel<UserOutVO> {

	private static final Integer GRAPH_MAX_USER_INSTANCES = 2;
	// the latest password of the users of the loaded page (the password columns and the row colour read it), null if a user has none:
	private final HashMap<Long, PasswordOutVO> passwords = new HashMap<Long, PasswordOutVO>();

	@Override
	protected Collection<UserOutVO> getLazyResultWCount(PSFVO psf) {
		passwords.clear();
		if (!noCriteriaSet) {
			try {
				return WebUtil.getServiceLocator().getSearchService().searchUser(WebUtil.getAuthentication(), criteriaIn, criterionsIn, GRAPH_MAX_USER_INSTANCES, psf);
			} catch (ServiceException e) {
				Messages.addCriterionMessages(e.getData(), FacesMessage.SEVERITY_WARN, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_WARN, e.getMessage());
				WebUtil.publishException(e);
			} catch (AuthorisationException e) {
				Messages.addCriterionMessages(e.getData(), FacesMessage.SEVERITY_WARN, e.getMessage());
			} catch (IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_WARN, e.getMessage());
			}
		}
		return new ArrayList<UserOutVO>();
	}

	public PasswordOutVO getPassword(Long userId) throws AuthenticationException, AuthorisationException, ServiceException {
		if (passwords.containsKey(userId)) {
			return passwords.get(userId);
		}
		PasswordOutVO password = WebUtil.getServiceLocator().getUserService().getPassword(WebUtil.getAuthentication(), userId);
		passwords.put(userId, password);
		return password;
	}

	@Override
	protected UserOutVO getRowElement(Long id) {
		return WebUtil.getUser(id, null, null, null);
	}
}