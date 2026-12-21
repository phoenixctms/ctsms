package org.phoenixctms.ctsms.adapt;

import org.hibernate.LockMode;

import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldUnit;
import org.phoenixctms.ctsms.domain.InputFieldUnitDao;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CheckIDUtil;
import org.phoenixctms.ctsms.vo.InputFieldUnitInVO;

public abstract class InputFieldUnitCollisionFinder extends CollisionFinder<InputFieldUnitInVO, InputFieldUnit, InputField> {

	private InputFieldDao inputFieldDao;
	protected InputFieldUnitDao inputFieldUnitDao;

	public InputFieldUnitCollisionFinder(InputFieldDao inputFieldDao, InputFieldUnitDao inputFieldUnitDao) {
		this.inputFieldUnitDao = inputFieldUnitDao;
		this.inputFieldDao = inputFieldDao;
	}

	@Override
	protected InputField aquireWriteLock(InputFieldUnitInVO in) throws ServiceException {
		return CheckIDUtil.checkInputFieldId(in.getFieldId(), inputFieldDao, LockMode.PESSIMISTIC_WRITE);
	}

	@Override
	protected boolean equals(InputFieldUnitInVO in, InputFieldUnit existing) {
		return in.getId().equals(existing.getId());
	}

	@Override
	protected boolean isNew(InputFieldUnitInVO in) {
		return in.getId() == null;
	}
}
