package org.phoenixctms.ctsms.web.model.department;

import java.util.LinkedHashMap;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.phoenixctms.ctsms.vo.DepartmentAssociationCountsVO;
import org.phoenixctms.ctsms.web.bundle.DepartmentLabels;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.model.department.DepartmentAssociationLazyModel.Association;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.context.RequestContext;

/**
 * The associations tab of a site: what belongs to the site (users, staff, inventory, courses, trials, probands,
 * mass mails), one list each. A site can only be deleted while all lists are empty.
 */
@ManagedBean
@ViewScoped
public class DepartmentAssociationBean extends ManagedBeanBase {

	private Long departmentId;
	private DepartmentAssociationCountsVO counts;
	private LinkedHashMap<String, DepartmentAssociationLazyModel> models;

	public DepartmentAssociationBean() {
		super();
		models = new LinkedHashMap<String, DepartmentAssociationLazyModel>();
		for (Association association : Association.values()) {
			models.put(association.name(), new DepartmentAssociationLazyModel(association));
		}
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		RequestContext requestContext = RequestContext.getCurrentInstance();
		if (requestContext != null) {
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_DEPARTMENT_ASSOCIATIONS_TAB_TITLE_BASE64,
					JSValues.AJAX_DEPARTMENT_ASSOCIATION_COUNT, MessageCodes.DEPARTMENT_ASSOCIATIONS_TAB_TITLE, MessageCodes.DEPARTMENT_ASSOCIATIONS_TAB_TITLE_WITH_COUNT,
					DepartmentBean.getAssociationCount(counts));
		}
	}

	@Override
	protected String changeAction(Long id) {
		departmentId = id;
		initSets();
		return CHANGE_OUTCOME;
	}

	private Long getCount(Association association) {
		if (counts != null) {
			switch (association) {
				case USERS:
					return counts.getUsers();
				case STAFF:
					return counts.getStaff();
				case INVENTORY:
					return counts.getInventory();
				case COURSES:
					return counts.getCourses();
				case TRIALS:
					return counts.getTrials();
				case PROBANDS:
					return counts.getProbands();
				case MASS_MAILS:
					return counts.getMassMails();
				default:
					break;
			}
		}
		return null;
	}

	public DepartmentAssociationLazyModel getModel(String association) {
		return models.get(association);
	}

	// a StringBuilder, as the JSF 2.1 annotation scanner may miss a bean with string concatenation (invokedynamic), see JsfAnnotationScanCheck:
	public String getTabTitle(String association) {
		Long count = getCount(Association.valueOf(association));
		String prefix = new StringBuilder("department_associations_").append(association.toLowerCase()).toString();
		if (count != null) {
			return DepartmentLabels.getMessageLocalized(new StringBuilder(prefix).append("_tab_title_with_count").toString(), count);
		}
		return DepartmentLabels.getStringLocalized(new StringBuilder(prefix).append("_tab_title").toString());
	}

	@PostConstruct
	private void init() {
		changeAction(WebUtil.getLongParamValue(GetParamNames.DEPARTMENT_ID));
	}

	private void initSets() {
		counts = DepartmentBean.getAssociationCounts(departmentId);
		for (DepartmentAssociationLazyModel model : models.values()) {
			model.setDepartmentId(departmentId);
			model.updateRowCount();
		}
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	@Override
	public boolean isCreated() {
		return departmentId != null;
	}

	public boolean isTabEmphasized(String association) {
		Long count = getCount(Association.valueOf(association));
		return count != null && count.longValue() > 0l;
	}
}
