package org.phoenixctms.ctsms.web.model.department;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.web.model.shared.ActivityDiagramsBeanBase;

/**
 * The activity tab of a site. The diagrams are loaded when the tab is opened.
 */
@ManagedBean
@ViewScoped
public class DepartmentActivityBean extends ActivityDiagramsBeanBase {

	public DepartmentActivityBean() {
		super();
	}

	@Override
	protected String changeAction(Long id) {
		setDepartmentId(id);
		loadActivityCounts();
		return CHANGE_OUTCOME;
	}

	@Override
	public boolean isCreated() {
		return getDepartmentId() != null;
	}

	@Override
	protected boolean isLoadable() {
		return isCreated();
	}
}
