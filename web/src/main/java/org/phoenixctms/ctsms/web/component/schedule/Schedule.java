package org.phoenixctms.ctsms.web.component.schedule;

import org.phoenixctms.ctsms.web.util.DateUtil;
import jakarta.faces.component.FacesComponent;

/**
 * The PrimeFaces schedule, with javascript for a click on a week number, a day or the month in the title. It gets the variables "time"
 * (milliseconds) and "label", see ctsmsScheduleExtender in primefacesOverrides.js.
 */
@FacesComponent(Schedule.COMPONENT_TYPE)
public class Schedule extends org.primefaces.component.schedule.Schedule {

	public static final String COMPONENT_TYPE = "ctsms.Schedule";

	protected enum PropertyKeys {
		weekNumberOnClick, dateOnClick, monthOnClick
	}

	private static String getFunction(String javaScript) {
		return javaScript != null ? "function(time,label){" + javaScript + "}" : "null";
	}

	/**
	 * Called by the widget before it creates the calendar.
	 */
	@Override
	public String getExtender() {
		return "function(){ctsmsScheduleExtender(this," + getFunction(getWeekNumberOnClick()) + "," + getFunction(getDateOnClick()) + "," + getFunction(getMonthOnClick()) + ");}";
	}

	/**
	 * The zone of the dates in our schedule models (DateUtil.toScheduleDate()).
	 */
	@Override
	public Object getTimeZone() {
		return DateUtil.getClientTimeZone().toZoneId();
	}

	public String getWeekNumberOnClick() {
		return (String) getStateHelper().eval(PropertyKeys.weekNumberOnClick, null);
	}

	public void setWeekNumberOnClick(String weekNumberOnClick) {
		getStateHelper().put(PropertyKeys.weekNumberOnClick, weekNumberOnClick);
	}

	public String getDateOnClick() {
		return (String) getStateHelper().eval(PropertyKeys.dateOnClick, null);
	}

	public void setDateOnClick(String dateOnClick) {
		getStateHelper().put(PropertyKeys.dateOnClick, dateOnClick);
	}

	public String getMonthOnClick() {
		return (String) getStateHelper().eval(PropertyKeys.monthOnClick, null);
	}

	public void setMonthOnClick(String monthOnClick) {
		getStateHelper().put(PropertyKeys.monthOnClick, monthOnClick);
	}
}
