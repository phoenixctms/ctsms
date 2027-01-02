package org.phoenixctms.ctsms.web.model.staff;

import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;

import org.phoenixctms.ctsms.web.model.ShiftDurationSummaryModel.ShiftDurationSummaryType;
import org.phoenixctms.ctsms.web.model.shared.ShiftDurationOverviewBeanBase;

@Named
@ViewScoped
public class StaffShiftDurationOverviewBean extends ShiftDurationOverviewBeanBase {

	public StaffShiftDurationOverviewBean() {
		super();
	}

	@Override
	protected ShiftDurationSummaryType getType() {
		return ShiftDurationSummaryType.STAFF_OVERVIEW;
	}
}
