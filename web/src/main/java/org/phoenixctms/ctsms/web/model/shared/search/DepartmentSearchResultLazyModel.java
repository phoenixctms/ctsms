package org.phoenixctms.ctsms.web.model.shared.search;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import javax.faces.application.FacesMessage;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.DepartmentAssociationCountsVO;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.web.model.department.DepartmentBean;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

public class DepartmentSearchResultLazyModel extends SearchResultLazyModel<DepartmentOutVO> {

	// the counts of the summaries tab, one service call per shown row (the count columns):
	private HashMap<Long, DepartmentAssociationCountsVO> associationCounts;

	public DepartmentSearchResultLazyModel() {
		super();
		associationCounts = new HashMap<Long, DepartmentAssociationCountsVO>();
	}

	public DepartmentAssociationCountsVO getAssociationCounts(Long departmentId) {
		if (departmentId == null) {
			return null;
		}
		if (!associationCounts.containsKey(departmentId)) {
			associationCounts.put(departmentId, DepartmentBean.getAssociationCounts(departmentId));
		}
		return associationCounts.get(departmentId);
	}

	@Override
	protected Collection<DepartmentOutVO> getLazyResultWCount(PSFVO psf) {
		associationCounts.clear();
		if (!noCriteriaSet) {
			try {
				return WebUtil.getServiceLocator().getSearchService().searchDepartment(WebUtil.getAuthentication(), criteriaIn, criterionsIn, psf);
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
		return new ArrayList<DepartmentOutVO>();
	}

	@Override
	protected DepartmentOutVO getRowElement(Long id) {
		return WebUtil.getDepartmentOut(id);
	}
}
