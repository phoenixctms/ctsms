package org.phoenixctms.ctsms.web.model.trial;

import jakarta.inject.Named;
import org.phoenixctms.ctsms.web.scope.ViewScoped;

import org.phoenixctms.ctsms.web.model.ShiftDurationSummaryModel.ShiftDurationSummaryType;
import org.phoenixctms.ctsms.web.model.shared.ShiftDurationOverviewBeanBase;

@Named
@ViewScoped
public class TrialShiftDurationOverviewBean extends ShiftDurationOverviewBeanBase {

	public TrialShiftDurationOverviewBean() {
		super();
	}

	@Override
	protected ShiftDurationSummaryType getType() {
		return ShiftDurationSummaryType.TRIAL_OVERVIEW;
	}
}
