package org.phoenixctms.ctsms.web.model.department;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.faces.application.FacesMessage;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.service.shared.DepartmentService;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.web.model.LazyDataModelBase;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * One list of the site associations tab: the users, staff, inventory, courses, trials, probands or mass mails of a site.
 */
public class DepartmentAssociationLazyModel extends LazyDataModelBase<Object> {

	public enum Association {
		USERS,
		STAFF,
		INVENTORY,
		COURSES,
		TRIALS,
		PROBANDS,
		MASS_MAILS
	}

	private final Association association;
	private Long departmentId;

	public DepartmentAssociationLazyModel(Association association) {
		this.association = association;
	}

	public Association getAssociation() {
		return association;
	}

	public Long getDepartmentId() {
		return departmentId;
	}

	@Override
	protected Collection<Object> getLazyResult(PSFVO psf) {
		if (departmentId != null) {
			try {
				DepartmentService service = WebUtil.getServiceLocator().getDepartmentService();
				AuthenticationVO auth = WebUtil.getAuthentication();
				Collection result;
				switch (association) {
					case USERS:
						result = service.getDepartmentUserList(auth, departmentId, psf);
						break;
					case STAFF:
						result = service.getDepartmentStaffList(auth, departmentId, psf);
						break;
					case INVENTORY:
						result = service.getDepartmentInventoryList(auth, departmentId, psf);
						break;
					case COURSES:
						result = service.getDepartmentCourseList(auth, departmentId, psf);
						break;
					case TRIALS:
						result = service.getDepartmentTrialList(auth, departmentId, psf);
						break;
					case PROBANDS:
						result = service.getDepartmentProbandList(auth, departmentId, psf);
						break;
					case MASS_MAILS:
						result = service.getDepartmentMassMailList(auth, departmentId, psf);
						break;
					default:
						result = null;
						break;
				}
				if (result != null) {
					return result;
				}
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
		return new ArrayList<Object>();
	}

	@Override
	protected Object getRowElement(Long id) {
		// rows are not selected, they open the record in its own window
		return null;
	}

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}
}
