package org.phoenixctms.ctsms.web.model.shared.search;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;

import jakarta.faces.application.FacesMessage;

import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.DepartmentAssociationCountsVO;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.vo.JobOutVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.web.model.department.DepartmentBean;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

public class DepartmentSearchResultLazyModel extends SearchResultLazyModel<DepartmentOutVO> {

	// the counts of the summaries tab, one service call per shown row (the count columns):
	private HashMap<Long, DepartmentAssociationCountsVO> associationCounts;
	// the site jobs of each shown row (the jobs column and the flags of the site job types), null if they cannot be read:
	private HashMap<Long, Collection<JobOutVO>> jobs;

	public DepartmentSearchResultLazyModel() {
		super();
		associationCounts = new HashMap<Long, DepartmentAssociationCountsVO>();
		jobs = new HashMap<Long, Collection<JobOutVO>>();
	}

	private Collection<JobOutVO> getJobs(Long departmentId) {
		if (departmentId == null) {
			return null;
		}
		if (!jobs.containsKey(departmentId)) {
			Collection<JobOutVO> departmentJobs = null;
			try {
				departmentJobs = WebUtil.getServiceLocator().getJobService().getJobs(WebUtil.getAuthentication(), JobModule.DEPARTMENT_JOB, departmentId, null);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
			jobs.put(departmentId, departmentJobs);
		}
		return jobs.get(departmentId);
	}

	/**
	 * The number of jobs of the site, null if they cannot be read (e.g. no permission).
	 */
	public Integer getJobCount(Long departmentId) {
		Collection<JobOutVO> departmentJobs = getJobs(departmentId);
		return departmentJobs != null ? departmentJobs.size() : null;
	}

	/**
	 * Whether the site has a job of the type (its name key, e.g. send_notifications); null if its jobs cannot be read.
	 */
	public Boolean hasJob(Long departmentId, String jobTypeNameL10nKey) {
		Collection<JobOutVO> departmentJobs = getJobs(departmentId);
		if (departmentJobs == null) {
			return null;
		}
		Iterator<JobOutVO> it = departmentJobs.iterator();
		while (it.hasNext()) {
			JobOutVO job = it.next();
			if (job.getType() != null && jobTypeNameL10nKey.equals(job.getType().getNameL10nKey())) {
				return true;
			}
		}
		return false;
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
		jobs.clear();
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
