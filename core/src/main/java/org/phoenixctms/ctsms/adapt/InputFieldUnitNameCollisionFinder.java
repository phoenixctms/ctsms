package org.phoenixctms.ctsms.adapt;

import java.util.ArrayList;
import java.util.Collection;

import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldUnit;
import org.phoenixctms.ctsms.domain.InputFieldUnitDao;
import org.phoenixctms.ctsms.vo.InputFieldUnitInVO;

public class InputFieldUnitNameCollisionFinder extends InputFieldUnitCollisionFinder {

	public InputFieldUnitNameCollisionFinder(InputFieldDao inputFieldDao, InputFieldUnitDao inputFieldUnitDao) {
		super(inputFieldDao, inputFieldUnitDao);
	}

	@Override
	protected Collection<InputFieldUnit> getCollidingItems(InputFieldUnitInVO in, InputField root) {
		// a name must not be used twice, localized or not:
		ArrayList<InputFieldUnit> result = new ArrayList<InputFieldUnit>(inputFieldUnitDao.findByFieldNameL10nKeyLocalized(in.getFieldId(), in.getName(), true));
		result.addAll(inputFieldUnitDao.findByFieldNameL10nKeyLocalized(in.getFieldId(), in.getName(), false));
		return result;
	}
}
