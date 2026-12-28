package org.phoenixctms.ctsms.web.model.department;

import java.util.LinkedHashMap;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.web.bundle.DepartmentLabels;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.model.department.DepartmentAssociationLazyModel.Association;
import org.phoenixctms.ctsms.web.component.datatable.DataTable;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The associations tab of a site: what belongs to the site (users, staff, inventory, courses, trials, probands,
 * mass mails), one list each. A site can only be deleted while all lists are empty.
 */
@ManagedBean
@ViewScoped
public class DepartmentAssociationBean extends ManagedBeanBase {

	private Long departmentId;
	private LinkedHashMap<String, DepartmentAssociationLazyModel> models;
	private DepartmentActivityBean activityDiagramsBean;

	public DepartmentAssociationBean() {
		super();
		models = new LinkedHashMap<String, DepartmentAssociationLazyModel>();
		for (Association association : Association.values()) {
			models.put(association.name(), new DepartmentAssociationLazyModel(association));
		}
		activityDiagramsBean = new DepartmentActivityBean();
	}

	@Override
	protected String changeAction(Long id) {
		departmentId = id;
		initSets();
		return CHANGE_OUTCOME;
	}

	public DepartmentActivityBean getActivityDiagramsBean() {
		return activityDiagramsBean;
	}

	public DepartmentAssociationLazyModel getModel(String association) {
		return models.get(association);
	}

	// a StringBuilder, as the JSF 2.1 annotation scanner may miss a bean with string concatenation (invokedynamic), see JsfAnnotationScanCheck:
	public String getTabTitle(String association) {
		return DepartmentLabels.getStringLocalized(new StringBuilder("department_associations_").append(association.toLowerCase()).append("_tab_title").toString());
	}

	public void handleActivityDiagramsChange() {
		activityDiagramsBean.changeRootEntity(departmentId);
	}

	@PostConstruct
	private void init() {
		changeAction(WebUtil.getLongParamValue(GetParamNames.DEPARTMENT_ID));
	}

	private void initSets() {
		for (DepartmentAssociationLazyModel model : models.values()) {
			model.setDepartmentId(departmentId);
			model.updateRowCount();
		}
		// not the diagrams of the site shown before, they are loaded when their tab is opened:
		activityDiagramsBean.changeRootEntity(null);
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	@Override
	public boolean isCreated() {
		return departmentId != null;
	}

	public void refresh(String association, String tableId) {
		DepartmentAssociationLazyModel model = models.get(association);
		if (model != null) {
			model.updateRowCount();
		}
		DataTable.clearFilters(tableId);
	}
}
