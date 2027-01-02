package org.phoenixctms.ctsms.web.model;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

import org.phoenixctms.ctsms.web.util.DateUtil;
import org.phoenixctms.ctsms.web.util.WebUtil.ColorOpacity;
import org.primefaces.model.ScheduleDisplayMode;
import org.primefaces.model.ScheduleEvent;

public abstract class ScheduleEventBase<IN> implements ScheduleEvent {

	protected enum InitSource {
		NONE, DEFAULT_VALUES, OUT, EVENT
	}

	protected final static ColorOpacity DEFAULT_COLOR_OPACITY = ColorOpacity.ALPHA50;
	protected IN in;
	private ScheduleEvent event;
	private String id;

	public ScheduleEventBase() {
		initIn(InitSource.DEFAULT_VALUES);
	}

	public ScheduleEventBase(IN in) {
		setIn(in);
	}

	public ScheduleEventBase(ScheduleEvent event) {
		setEvent(event);
	}

	private void copyEventToIn() {
		IN data = null;
		try {
			data = (IN) event.getData();
		} catch (ClassCastException e) {
		}
		if (data != null) {
			copyToIn(data);
		} else {
			initDefaultValues();
		}
	}

	protected abstract boolean copyOutToIn();

	protected abstract void copyToIn(IN source);

	protected abstract void createIn();

	@Override
	public Object getData() {
		return in;
	}

	public ScheduleEvent getEvent() {
		return event;
	}

	@Override
	public String getId() {
		return this.id;
	}

	protected abstract Date getStart();

	protected abstract Date getStop();

	@Override
	public final LocalDateTime getStartDate() {
		return DateUtil.toScheduleDate(getStart());
	}

	/**
	 * The calendar takes the end of an all day event as the first day after it, getStop() is its last day.
	 */
	@Override
	public final LocalDateTime getEndDate() {
		LocalDateTime end = DateUtil.toScheduleDate(getStop());
		return end != null && isAllDay() ? end.plusDays(1) : end;
	}

	/**
	 * The dates come from the value object. When an event is moved or resized, the bean shifts them.
	 */
	@Override
	public void setStartDate(LocalDateTime start) {
	}

	@Override
	public void setEndDate(LocalDateTime end) {
	}

	@Override
	public void setAllDay(boolean allDay) {
	}

	/**
	 * Whether the user can move and resize the event.
	 */
	public abstract boolean isEditable();

	@Override
	public Boolean isDraggable() {
		return isEditable();
	}

	@Override
	public Boolean isResizable() {
		return isEditable();
	}

	@Override
	public boolean isOverlapAllowed() {
		return true;
	}

	@Override
	public String getGroupId() {
		return null;
	}

	@Override
	public ScheduleDisplayMode getDisplay() {
		return null;
	}

	@Override
	public String getBackgroundColor() {
		return null;
	}

	@Override
	public String getBorderColor() {
		return null;
	}

	@Override
	public String getTextColor() {
		return null;
	}

	@Override
	public String getDescription() {
		return null;
	}

	@Override
	public String getUrl() {
		return null;
	}

	@Override
	public Map<String, Object> getDynamicProperties() {
		return null;
	}

	protected final Date getOpenStartDate(Date start) {
		if (start == null) {
			return new Date(DateUtil.getScheduleMinDateValue().getTime());
		} else {
			return DateUtil.sanitizeScheduleDate(true, start);
		}
	}

	protected final Date getOpenStartTimestamp(Date start) {
		if (start == null) {
			return new Date(DateUtil.getScheduleMinDateValue().getTime());
		} else {
			return DateUtil.sanitizeScheduleTimestamp(true, start);
		}
	}

	protected final Date getOpenStopDate(Date stop) {
		if (stop == null) {
			return new Date(DateUtil.getScheduleMaxDateValue().getTime());
		} else {
			return DateUtil.sanitizeScheduleDate(true, stop);
		}
	}

	protected final Date getOpenStopTimestamp(Date stop) {
		if (stop == null) {
			return new Date(DateUtil.getScheduleMaxDateValue().getTime());
		} else {
			return DateUtil.sanitizeScheduleTimestamp(true, stop);
		}
	}

	protected abstract void initDefaultValues();

	protected void initIn(InitSource initBy) {
		if (in == null) {
			createIn();
		}
		switch (initBy) {
			case DEFAULT_VALUES:
				initDefaultValues();
				break;
			case OUT:
				if (!copyOutToIn()) {
					initDefaultValues();
				}
				break;
			case EVENT:
				if (event != null) {
					copyEventToIn();
				} else {
					initDefaultValues();
				}
				break;
			default:
				// no init/change..
		}
	}

	public void setEvent(ScheduleEvent event) {
		this.event = event;
		this.initIn(InitSource.EVENT);
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	public void setIn(IN in) {
		initIn(InitSource.NONE);
		if (in != null) {
			copyToIn(in);
		} else {
			initDefaultValues();
		}
	}
}
