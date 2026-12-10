package org.phoenixctms.ctsms.web.model.user;

import java.util.Collection;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.JournalActivityCountVO;
import org.phoenixctms.ctsms.web.model.shared.ActivityDiagramsBeanBase;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The activity diagrams tab of a user. The diagrams are loaded when the tab is opened.
 */
@ManagedBean
@ViewScoped
public class UserActivityDiagramsBean extends ActivityDiagramsBeanBase {

	private Long userId;

	public UserActivityDiagramsBean() {
		super();
	}

	@Override
	protected String changeAction(Long id) {
		userId = id;
		loadActivityCounts();
		return CHANGE_OUTCOME;
	}

	@Override
	public boolean isCreated() {
		return userId != null;
	}

	@Override
	protected boolean isLoadable() {
		return isCreated();
	}

	@Override
	protected Collection<JournalActivityCountVO> queryActivityCounts() throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getJournalService().getUserActivityCounts(WebUtil.getAuthentication(), userId, getFrom(), getTo());
	}
}
