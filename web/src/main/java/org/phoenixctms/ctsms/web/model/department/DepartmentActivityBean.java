package org.phoenixctms.ctsms.web.model.department;

import org.phoenixctms.ctsms.web.model.shared.ActivityDiagramsBeanBase;

/**
 * The activity diagrams in the summaries of a site (DepartmentAssociationBean). They are loaded when their tab is opened.
 */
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
