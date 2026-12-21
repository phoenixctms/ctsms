package org.phoenixctms.ctsms.compare;

import java.util.Comparator;

import org.phoenixctms.ctsms.domain.InputFieldUnit;

public class InputFieldUnitComparator implements Comparator<InputFieldUnit> {

	@Override
	public int compare(InputFieldUnit a, InputFieldUnit b) {
		int result = Long.compare(a.getPosition(), b.getPosition());
		if (result == 0 && a.getId() != null && b.getId() != null) {
			result = a.getId().compareTo(b.getId());
		}
		return result;
	}
}
