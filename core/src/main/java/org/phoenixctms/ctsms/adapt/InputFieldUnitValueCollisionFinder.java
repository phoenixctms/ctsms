package org.phoenixctms.ctsms.adapt;

import java.util.Collection;

import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldUnit;
import org.phoenixctms.ctsms.domain.InputFieldUnitDao;
import org.phoenixctms.ctsms.vo.InputFieldUnitInVO;

public class InputFieldUnitValueCollisionFinder extends InputFieldUnitCollisionFinder {

	public InputFieldUnitValueCollisionFinder(InputFieldDao inputFieldDao, InputFieldUnitDao inputFieldUnitDao) {
		super(inputFieldDao, inputFieldUnitDao);
	}

	@Override
	protected Collection<InputFieldUnit> getCollidingItems(InputFieldUnitInVO in, InputField root) {
		return inputFieldUnitDao.findByFieldValue(in.getFieldId(), in.getValue());
	}
}
