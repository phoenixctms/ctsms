package org.phoenixctms.ctsms.web.model.user;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.AuthTokenOutVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.context.RequestContext;

/**
 * The tokens without expiry of a user (calendar links, credential secrets), to revoke them.
 */
@ManagedBean
@ViewScoped
public class AuthTokenBean extends ManagedBeanBase {

	private Long userId;
	private AuthTokenOutVO selected;
	private List<AuthTokenOutVO> tokens;

	public AuthTokenBean() {
		tokens = new ArrayList<AuthTokenOutVO>();
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		RequestContext requestContext = WebUtil.appendRequestContextCallbackTabTitleArgs(null, JSValues.AJAX_AUTH_TOKEN_TAB_TITLE_BASE64,
				JSValues.AJAX_AUTH_TOKEN_COUNT, MessageCodes.AUTH_TOKENS_TAB_TITLE, MessageCodes.AUTH_TOKENS_TAB_TITLE_WITH_COUNT,
				new Long(tokens.size()));
		if (operationSuccess && userId != null) {
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_USER_JOURNAL_TAB_TITLE_BASE64, JSValues.AJAX_USER_JOURNAL_ENTRY_COUNT,
					MessageCodes.USER_JOURNAL_TAB_TITLE, MessageCodes.USER_JOURNAL_TAB_TITLE_WITH_COUNT,
					WebUtil.getJournalCountSafe(JournalModule.USER_JOURNAL, userId));
		}
	}

	@Override
	protected String changeAction(Long id) {
		selected = null;
		userId = id;
		loadTokens();
		return CHANGE_OUTCOME;
	}

	public void revokeAll() {
		actionPostProcess(revokeAllAction());
	}

	public String revokeAllAction() {
		if (userId == null) {
			return ERROR_OUTCOME;
		}
		try {
			WebUtil.getServiceLocator().getUserService().deleteAuthTokens(WebUtil.getAuthentication(), userId);
			selected = null;
			loadTokens();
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

	@Override
	public String deleteAction() {
		if (selected == null) {
			return ERROR_OUTCOME;
		}
		try {
			WebUtil.getServiceLocator().getUserService().deleteAuthToken(WebUtil.getAuthentication(), selected.getId());
			selected = null;
			loadTokens();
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

	public void revoke(AuthTokenOutVO token) {
		selected = token;
		delete();
	}

	/**
	 * What a token is good for: only calendar links are restricted, a token without audience can do what the user can.
	 */
	public String getAudienceLabel(AuthTokenOutVO token) {
		String audience = token != null ? token.getAudience() : null;
		if (CommonUtil.isEmptyString(audience)) {
			return Messages.getString(MessageCodes.AUTH_TOKEN_AUDIENCE_UNRESTRICTED);
		}
		return CommonUtil.DUTYROSTER_ICS_REALM.equals(audience) ? Messages.getString(MessageCodes.AUTH_TOKEN_AUDIENCE_CALENDAR) : audience;
	}

	public AuthTokenOutVO getSelected() {
		return selected;
	}

	public List<AuthTokenOutVO> getTokens() {
		return tokens;
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	@Override
	public boolean isCreated() {
		return selected != null;
	}

	public boolean isRevokeAllEnabled() {
		return userId != null && !tokens.isEmpty();
	}

	public void refresh() {
		selected = null;
		loadTokens();
		appendRequestContextCallbackArgs(false);
	}

	private void loadTokens() {
		tokens.clear();
		if (userId == null) {
			return;
		}
		try {
			Collection<AuthTokenOutVO> loaded = WebUtil.getServiceLocator().getUserService().getAuthTokens(WebUtil.getAuthentication(), userId);
			if (loaded != null) {
				tokens.addAll(loaded);
				// like the table: last used first, those never used at the end (newest first)
				Collections.sort(tokens, Comparator.comparing(AuthTokenOutVO::getLastUsed, Comparator.nullsLast(Comparator.reverseOrder())));
			}
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
	}
}
