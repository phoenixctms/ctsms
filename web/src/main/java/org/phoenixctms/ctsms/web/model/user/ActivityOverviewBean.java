package org.phoenixctms.ctsms.web.model.user;

import java.util.ArrayList;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.model.SelectItem;

import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.web.model.shared.ActivityDiagramsBeanBase;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The activity overview page, preset to the site of the user.
 */
@ManagedBean
@ViewScoped
public class ActivityOverviewBean extends ActivityDiagramsBeanBase {

	private ArrayList<SelectItem> departments;

	public ActivityOverviewBean() {
		super();
	}

	public ArrayList<SelectItem> getDepartments() {
		return departments;
	}

	@PostConstruct
	private void init() {
		UserOutVO user = WebUtil.getUser();
		if (user != null) {
			setDepartmentId(user.getDepartment().getId());
		}
		departments = WebUtil.getVisibleDepartments(getDepartmentId());
		loadActivityCounts();
	}

	@Override
	public boolean isCreated() {
		return false;
	}
}
