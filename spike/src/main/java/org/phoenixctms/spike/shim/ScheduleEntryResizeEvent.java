package org.phoenixctms.spike.shim;

public class ScheduleEntryResizeEvent extends jakarta.faces.event.AjaxBehaviorEvent {

	public ScheduleEntryResizeEvent(jakarta.faces.component.UIComponent c, jakarta.faces.component.behavior.Behavior b) {
		super(c, b);
	}

	public ScheduleEvent getScheduleEvent() {
		return null;
	}

	public int getDayDelta() {
		return 0;
	}

	public int getMinuteDelta() {
		return 0;
	}
}
