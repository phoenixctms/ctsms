package org.phoenixctms.ctsms.web.model.shared;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.LinkedHashMap;

import javax.faces.application.FacesMessage;
import javax.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.vo.JournalActivityCountVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.DateUtil;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;

import com.google.gson.Gson;

/**
 * The activity diagrams (journal entries and logins per hour, entries per module) of the users of a site, or of all sites.
 * No string concatenation and lambdas (invokedynamic), see JsfAnnotationScanCheck.
 */
public abstract class ActivityDiagramsBeanBase extends ManagedBeanBase {

	private static int getDefaultDays() {
		return Math.max(1, Settings.getInt(SettingCodes.ACTIVITY_DAYS_PRESET, Bundle.SETTINGS, DefaultSettings.ACTIVITY_DAYS_PRESET));
	}

	private Long departmentId;
	private Date from;
	private Date to;
	private Date shownFrom;
	private Date shownTo;
	private boolean denied;
	private Collection<JournalActivityCountVO> activityCounts;

	protected ActivityDiagramsBeanBase() {
		super();
		to = DateCalc.getStartOfDay(new Date());
		GregorianCalendar start = new GregorianCalendar();
		start.setTime(to);
		start.add(Calendar.DAY_OF_MONTH, 1 - getDefaultDays());
		from = start.getTime();
	}

	public Long getDepartmentId() {
		return departmentId;
	}

	public long getEntryCount() {
		long result = 0l;
		if (activityCounts != null) {
			for (JournalActivityCountVO activityCount : activityCounts) {
				result += activityCount.getCount();
			}
		}
		return result;
	}

	public Date getFrom() {
		return from;
	}

	/**
	 * The data of activityDiagrams.js, "null" if there is nothing to show.
	 */
	public String getJson() {
		if (activityCounts == null || activityCounts.isEmpty()) {
			return WebUtil.JS_NULL;
		}
		ArrayList<String> days = new ArrayList<String>();
		HashMap<Long, Integer> dayIndexes = new HashMap<Long, Integer>();
		DateFormat dateFormat = DateUtil.getDateFormat();
		GregorianCalendar day = new GregorianCalendar();
		day.setTime(shownFrom);
		int firstWeekday = (day.get(Calendar.DAY_OF_WEEK) + 5) % 7; // Monday: 0
		while (!day.getTime().after(shownTo)) {
			dayIndexes.put(day.getTimeInMillis(), days.size());
			days.add(dateFormat.format(day.getTime()));
			day.add(Calendar.DAY_OF_MONTH, 1);
		}
		ArrayList<HashMap<String, String>> modules = new ArrayList<HashMap<String, String>>();
		HashMap<String, Integer> moduleIndexes = new HashMap<String, Integer>();
		for (SelectItem journalModule : WebUtil.getJournalModules()) {
			HashMap<String, String> module = new HashMap<String, String>();
			module.put("id", (String) journalModule.getValue());
			module.put("label", journalModule.getLabel());
			moduleIndexes.put((String) journalModule.getValue(), modules.size());
			modules.add(module);
		}
		ArrayList<long[]> counts = new ArrayList<long[]>(activityCounts.size());
		for (JournalActivityCountVO activityCount : activityCounts) {
			Integer dayIndex = dayIndexes.get(activityCount.getDay().getTime());
			if (dayIndex != null) {
				JournalModule journalModule = activityCount.getModule();
				Integer moduleIndex = journalModule != null ? moduleIndexes.get(journalModule.name()) : null;
				counts.add(new long[] { dayIndex.longValue(), activityCount.getHour(), moduleIndex != null ? moduleIndex.longValue() : -1l, activityCount.getCount(),
						activityCount.getLogonCount() });
			}
		}
		HashMap<String, String> texts = new HashMap<String, String>();
		texts.put("entries", Messages.getString(MessageCodes.ACTIVITY_DIAGRAM_ENTRIES_TITLE));
		texts.put("entriesUnit", Messages.getString(MessageCodes.ACTIVITY_DIAGRAM_ENTRIES_UNIT));
		texts.put("logons", Messages.getString(MessageCodes.ACTIVITY_DIAGRAM_LOGONS_TITLE));
		texts.put("logonsUnit", Messages.getString(MessageCodes.ACTIVITY_DIAGRAM_LOGONS_UNIT));
		texts.put("modulesDaily", Messages.getString(MessageCodes.ACTIVITY_DIAGRAM_MODULES_DAILY_TITLE));
		texts.put("modulesWeekly", Messages.getString(MessageCodes.ACTIVITY_DIAGRAM_MODULES_WEEKLY_TITLE));
		texts.put("total", Messages.getString(MessageCodes.ACTIVITY_DIAGRAM_TOTAL));
		LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
		data.put("from", new SimpleDateFormat("yyyy-MM-dd").format(shownFrom));
		data.put("days", days);
		data.put("defaultDays", getDefaultDays());
		data.put("firstWeekday", firstWeekday);
		data.put("modules", modules);
		data.put("counts", counts);
		data.put("texts", texts);
		return new Gson().toJson(data);
	}

	public Date getTo() {
		return to;
	}

	public void handleFilterChange() {
		loadActivityCounts();
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	/**
	 * The user may not see the site (or all sites).
	 */
	public boolean isDenied() {
		return denied;
	}

	public boolean isEmptyPeriod() {
		return activityCounts != null && activityCounts.isEmpty();
	}

	protected boolean isLoadable() {
		return true;
	}

	protected void loadActivityCounts() {
		activityCounts = null;
		denied = false;
		if (!isLoadable()) {
			return;
		}
		try {
			activityCounts = WebUtil.getServiceLocator().getJournalService().getActivityCounts(WebUtil.getAuthentication(), departmentId, from, to);
			shownFrom = from;
			shownTo = to;
		} catch (AuthorisationException e) {
			denied = true;
		} catch (ServiceException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
	}

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	public void setFrom(Date from) {
		this.from = DateCalc.getStartOfDay(from);
	}

	public void setTo(Date to) {
		this.to = DateCalc.getStartOfDay(to);
	}
}
