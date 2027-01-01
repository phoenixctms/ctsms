package org.phoenixctms.spike.shim;

import java.util.Date;

/** SPIKE: the schedule event with dates of PrimeFaces 3, the schedule is not part of the spike. */
public interface ScheduleEvent {

	String getId();

	void setId(String id);

	Object getData();

	String getTitle();

	Date getStartDate();

	Date getEndDate();

	boolean isAllDay();

	String getStyleClass();

	boolean isEditable();
}
