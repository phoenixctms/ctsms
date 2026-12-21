package org.phoenixctms.ctsms.web.model.inputfield;

import java.util.ArrayList;
import java.util.Collection;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.InputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.web.model.LazyDataModelBase;
import org.phoenixctms.ctsms.web.util.WebUtil;

public class InputFieldUnitLazyModel extends LazyDataModelBase<InputFieldUnitOutVO> {

	private Long inputFieldId;

	public Long getInputFieldId() {
		return inputFieldId;
	}

	@Override
	protected Collection<InputFieldUnitOutVO> getLazyResult(PSFVO psf) {
		if (inputFieldId != null) {
			try {
				return WebUtil.getServiceLocator().getInputFieldService().getUnitList(WebUtil.getAuthentication(), inputFieldId, null, psf);
			} catch (ServiceException|AuthorisationException|IllegalArgumentException e) {
			} catch (AuthenticationException e) {
				WebUtil.publishException(e);
			}
		}
		return new ArrayList<InputFieldUnitOutVO>();
	}

	@Override
	protected InputFieldUnitOutVO getRowElement(Long id) {
		return WebUtil.getInputFieldUnit(id);
	}

	public void setInputFieldId(Long inputFieldId) {
		this.inputFieldId = inputFieldId;
	}
}
