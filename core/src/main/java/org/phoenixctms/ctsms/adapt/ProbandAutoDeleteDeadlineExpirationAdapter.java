package org.phoenixctms.ctsms.adapt;

import java.util.Date;
import java.util.Map;

import org.phoenixctms.ctsms.enumeration.VariablePeriod;

/**
 * Auto-delete expiration of a proband given by its id and deadline only, so the due check
 * runs without loading the proband. The caller's query ensures the proband is active
 * (privacy consent controlled category and an auto-delete privacy consent status),
 * as {@link ProbandAutoDeleteExpirationAdapter#isActive()} checks for a loaded proband.
 */
public class ProbandAutoDeleteDeadlineExpirationAdapter extends ExpirationEntityAdapter {

	private Long probandId;
	private Date autoDeleteDeadline;

	public ProbandAutoDeleteDeadlineExpirationAdapter(Long probandId, Date autoDeleteDeadline, Date today) {
		setToday(today);
		setItem(probandId);
		this.autoDeleteDeadline = autoDeleteDeadline;
	}

	@Override
	public Date getDate() {
		return autoDeleteDeadline;
	}

	@Override
	public Object getItem() {
		return probandId;
	}

	@Override
	public VariablePeriod getReminderPeriod() {
		return null;
	}

	@Override
	public Long getReminderPeriodDays() {
		return null;
	}

	@Override
	public VariablePeriod getValidityPeriod() {
		return null;
	}

	@Override
	public Long getValidityPeriodDays() {
		return null;
	}

	@Override
	public boolean isActive() {
		return true;
	}

	@Override
	public boolean isNotify() {
		return true;
	}

	@Override
	public void setCaches(Map... caches) {
		// no cache required...
	}

	@Override
	protected void setItem(Object probandId) {
		this.probandId = (Long) probandId;
	}
}
