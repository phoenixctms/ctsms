package org.phoenixctms.ctsms.web.model.shared;

import java.util.ArrayList;
import java.util.Collection;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.web.model.LazyDataModelBase;
import org.phoenixctms.ctsms.web.util.WebUtil;

public class EcrfFieldValueAuditTrailLazyModel extends LazyDataModelBase<ECRFFieldValueOutVO> {

	private Long listEntryId;
	private Long ecrfFieldId;
	private Long index;
	private Long visitId;
	private Long repeatIndex;

	public EcrfFieldValueAuditTrailLazyModel() {
		super();
	}

	public Long getEcrfFieldId() {
		return ecrfFieldId;
	}

	public Long getIndex() {
		return index;
	}

	@Override
	protected Collection<ECRFFieldValueOutVO> getLazyResult(PSFVO psf) {
		if (listEntryId != null && ecrfFieldId != null) {
			try {
				return WebUtil.getServiceLocator().getTrialService().getEcrfFieldValue(WebUtil.getAuthentication(), listEntryId, visitId, repeatIndex, ecrfFieldId, index, true, false, psf)
						.getPageValues();
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return new ArrayList<ECRFFieldValueOutVO>();
	}

	public Long getListEntryId() {
		return listEntryId;
	}

	@Override
	protected ECRFFieldValueOutVO getRowElement(Long id) {
		return WebUtil.getEcrfFieldValue(id);
	}

	public void setEcrfFieldId(Long ecrfFieldId) {
		this.ecrfFieldId = ecrfFieldId;
	}

	public void setIndex(Long index) {
		this.index = index;
	}

	public void setListEntryId(Long listEntryId) {
		this.listEntryId = listEntryId;
	}

	@Override
	public boolean isStorePage() {
		return false;
	}

	public Long getVisitId() {
		return visitId;
	}

	public void setVisitId(Long visitId) {
		this.visitId = visitId;
	}

	public Long getRepeatIndex() {
		return repeatIndex;
	}

	public void setRepeatIndex(Long repeatIndex) {
		this.repeatIndex = repeatIndex;
	}
}
