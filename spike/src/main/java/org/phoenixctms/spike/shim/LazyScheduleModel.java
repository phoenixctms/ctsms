package org.phoenixctms.spike.shim;

import java.util.*;

public abstract class LazyScheduleModel {

	private final List<ScheduleEvent> events = new ArrayList<ScheduleEvent>();

	public void addEvent(ScheduleEvent event) {
		event.setId(UUID.randomUUID().toString());
		events.add(event);
	}

	public boolean deleteEvent(ScheduleEvent event) {
		return events.remove(event);
	}

	public List<ScheduleEvent> getEvents() {
		return events;
	}

	public ScheduleEvent getEvent(String id) {
		return null;
	}

	public void updateEvent(ScheduleEvent event) {
	}

	public int getEventCount() {
		return events.size();
	}

	public void clear() {
		events.clear();
	}

	public abstract void loadEvents(Date start, Date stop);
}
