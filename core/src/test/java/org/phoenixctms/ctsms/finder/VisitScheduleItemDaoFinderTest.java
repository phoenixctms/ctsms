// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.GROUP_1A;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_DURATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_DURATION_ALL;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_DURATION_TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_STALE;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_STATIC;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_TAGS;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA_MARIA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BLINDED_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TAG_START;
import static org.phoenixctms.ctsms.finder.FinderDataset.TAG_STOP;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_TRAVEL;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_TYPE_TRAVEL;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.phoenixctms.ctsms.domain.VisitScheduleItem;
import org.phoenixctms.ctsms.domain.VisitScheduleItemDao;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.enumeration.VisitScheduleDateMode;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class VisitScheduleItemDaoFinderTest extends FinderTestBase {

	private VisitScheduleItemDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(VisitScheduleItemDao.class);
	}

	private static Timestamp time(String timestamp) {
		return Timestamp.valueOf(timestamp);
	}

	private static Object[] getInterval(VisitScheduleItem item) {
		return new Object[] { item, item.getStart(), item.getStop() };
	}

	/**
	 * The items with their start and stop, that the finder calculated for the items with tags.
	 */
	private static List<Object[]> getIntervals(Collection<VisitScheduleItem> items) {
		ArrayList<Object[]> result = new ArrayList<Object[]>();
		for (VisitScheduleItem item : items) {
			result.add(getInterval(item));
		}
		return result;
	}

	private static List<Object[]> getProbandIntervals(Collection<Object[]> rows) {
		ArrayList<Object[]> result = new ArrayList<Object[]>();
		for (Object[] row : rows) {
			result.add(new Object[] { row[1], getInterval((VisitScheduleItem) row[0]) });
		}
		return result;
	}

	/**
	 * The id of the proband, or null, with each of its items. Probands without items any more have null as item.
	 */
	private static List<Object[]> getSchedule(Map<?, ?> schedule) {
		ArrayList<Object[]> result = new ArrayList<Object[]>();
		for (Map.Entry<?, ?> entry : schedule.entrySet()) {
			Collection<?> items = (Collection<?>) entry.getValue();
			if (items.isEmpty()) {
				result.add(new Object[] { entry.getKey(), null });
			}
			for (Object item : items) {
				result.add(new Object[] { entry.getKey(), getInterval((VisitScheduleItem) item) });
			}
		}
		return result;
	}

	@Test
	public void findByDepartmentTravelInterval() throws Exception {
		call("all", () -> getIntervals(dao.findByDepartmentTravelInterval(null, null, null, null, null)));
		call("department", () -> getIntervals(dao.findByDepartmentTravelInterval(DEPARTMENT_B, null, null, null, null)));
		call("travel", () -> getIntervals(dao.findByDepartmentTravelInterval(null, true, null, null, null)));
		call("no travel, not internal", () -> getIntervals(dao.findByDepartmentTravelInterval(DEPARTMENT_A, false, false, null, null)));
		call("interval", () -> getIntervals(dao.findByDepartmentTravelInterval(null, null, null, time("2026-06-12 09:00:00"), time("2026-06-14 09:00:00"))));
		call("from", () -> getIntervals(dao.findByDepartmentTravelInterval(null, null, null, time("2026-06-19 08:30:00"), null)));
		call("until", () -> getIntervals(dao.findByDepartmentTravelInterval(null, null, null, null, time("2026-06-11 08:30:00"))));
		callFails("until before from", IllegalArgumentException.class, () -> dao.findByDepartmentTravelInterval(null, null, null, time("2026-06-14 00:00:00"), time("2026-06-12 00:00:00")));
	}

	@Test
	public void findByInterval() throws Exception {
		call("all", () -> getIntervals(dao.findByInterval(null, null, null, null, null, null)));
		call("trial, group, internal", () -> getIntervals(dao.findByInterval(TRIAL_1, GROUP_1A, null, true, null, null)));
		call("proband with group, interval", () -> getIntervals(dao.findByInterval(TRIAL_1, GROUP_1A, PROBAND_ANNA, false, time("2026-06-12 09:00:00"), time("2026-06-30 00:00:00"))));
		call("proband in two trials", () -> getIntervals(dao.findByInterval(null, null, PROBAND_ANNA, null, null, null)));
		call("proband without group", () -> getIntervals(dao.findByInterval(TRIAL_1, null, PROBAND_BLINDED_1, null, null, null)));
		call("group of another proband", () -> getIntervals(dao.findByInterval(TRIAL_1, 402l, PROBAND_ANNA, null, null, null)));
	}

	// an item with an interval per proband comes once, with the earliest of them
	@Test
	public void findByTrialDepartmentIntervalId() throws Exception {
		call("all", () -> getIntervals(dao.findByTrialDepartmentIntervalId(null, null, null, null, null, null)));
		call("trial, not internal, interval", () -> getIntervals(dao.findByTrialDepartmentIntervalId(TRIAL_1, null, false, time("2026-06-12 09:00:00"), time("2026-06-30 00:00:00"), null)));
		call("trial, or the item", () -> getIntervals(dao.findByTrialDepartmentIntervalId(TRIAL_1, null, null, null, null, ITEM_TRIAL_2)));
		call("interval, or the item", () -> getIntervals(dao.findByTrialDepartmentIntervalId(null, null, null, time("2026-06-25 00:00:00"), null, ITEM_STALE)));
		call("department", () -> getIntervals(dao.findByTrialDepartmentIntervalId(null, DEPARTMENT_B, null, null, null, null)));
		call("trial, department, or the item", () -> getIntervals(dao.findByTrialDepartmentIntervalId(TRIAL_2, DEPARTMENT_B, null, null, null, ITEM_STATIC)));
		setUser(USER_A, STAFF_2);
		call("department, or team member", () -> getIntervals(dao.findByTrialDepartmentIntervalId(null, DEPARTMENT_B, null, null, null, null)));
		setUser(USER_B, STAFF_2);
		call("department, team members only, or the item", () -> getIntervals(dao.findByTrialDepartmentIntervalId(null, DEPARTMENT_B, null, null, null, ITEM_TRIAL_2)));
	}

	@Test
	public void findByTrialDepartmentStatusTypeInterval() throws Exception {
		call("all", () -> getProbandIntervals(dao.findByTrialDepartmentStatusTypeInterval(null, null, null, null, null, null, null, null, null)));
		call("trial, status, not internal", () -> getProbandIntervals(dao.findByTrialDepartmentStatusTypeInterval(TRIAL_1, null, null, null, 301l, null, false, null, null)));
		call("status without trials", () -> getProbandIntervals(dao.findByTrialDepartmentStatusTypeInterval(null, null, null, null, 0l, null, null, null, null)));
		call("trial department, visit type", () -> getProbandIntervals(dao.findByTrialDepartmentStatusTypeInterval(null, DEPARTMENT_A, null, null, null, VISIT_TYPE_TRAVEL, null, null, null)));
		call("proband department", () -> getProbandIntervals(dao.findByTrialDepartmentStatusTypeInterval(null, null, DEPARTMENT_B, null, null, null, null, null, null)));
		call("proband, interval", () -> getProbandIntervals(dao.findByTrialDepartmentStatusTypeInterval(null, null, null, PROBAND_ANNA, null, null, null, time("2026-06-12 09:00:00"), time("2026-06-30 00:00:00"))));
		call("trial, proband", () -> getProbandIntervals(dao.findByTrialDepartmentStatusTypeInterval(TRIAL_1, null, null, PROBAND_BERTA, null, null, null, null, null)));
		setUser(USER_A, STAFF_2);
		call("trial department, or team member", () -> getProbandIntervals(dao.findByTrialDepartmentStatusTypeInterval(null, DEPARTMENT_B, null, null, null, null, null, null, null)));
	}

	@Test
	public void findByTrialGroupVisitProbandTravel() throws Exception {
		call("all", null, psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(null, null, null, null, null, null, false, psf)));
		call("trial, group, visit", null, psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, GROUP_1A, VISIT_1, null, null, null, false, psf)));
		call("proband", null, psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(null, null, null, PROBAND_ANNA, null, null, false, psf)));
		call("travel, not internal", null, psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, null, null, null, true, false, false, psf)));
		call("second page by token", psf(2, 2, "token", true, "token", "a"), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, null, null, null, null, null, false, psf)));
		call("first page by start", psf(0, 3, "start", true), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(null, null, null, null, null, null, false, psf)));
		call("second page by stop, descending", psf(3, 3, "stop", false), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(null, null, null, null, null, null, false, psf)));
		call("filtered by visit, no travel", psf(null, null, "id", true, "visit.title", "visit"), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, 402l, null, null, false, null, false, psf)));
	}

	// the items with an interval per proband
	@Test
	public void findByTrialGroupVisitProbandTravelExpanded() throws Exception {
		call("all", null, psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(null, null, null, null, null, null, true, psf)));
		call("proband, not internal", null, psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(null, null, null, PROBAND_ANNA, null, false, true, psf)));
		call("proband, travel", null, psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, null, null, PROBAND_ANNA_MARIA, true, null, true, psf)));
		call("by start", psf(null, null, "start", true), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(null, null, null, null, null, null, true, psf)));
		call("second page by start", psf(3, 4, "start", true), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, null, null, null, null, null, true, psf)));
		call("first page by stop, descending", psf(0, 5, "stop", false), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, null, null, null, null, null, true, psf)));
		call("proband, first page by start, filtered by start tag", psf(0, 1, "start", false, "startTag.titleL10nKey", "stay"), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, null, null, PROBAND_ANNA, null, null, true, psf)));
		call("no sort field, filtered by mode", psf(null, null, null, true, "mode", "STATIC"), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, null, null, null, null, null, true, psf)));
		call("proband, by token", psf(null, null, "token", true, "token", "a"), psf -> getIntervals(dao.findByTrialGroupVisitProbandTravel(TRIAL_1, null, null, PROBAND_ANNA, null, null, true, psf)));
	}

	@Test
	public void findByTrialSorted() throws Exception {
		call("all, sorted", null, psf -> dao.findByTrialSorted(null, true, psf));
		call("trial", null, psf -> dao.findByTrialSorted(TRIAL_1, false, psf));
		call("trial, first page sorted", psf(0, 3, null, true), psf -> dao.findByTrialSorted(TRIAL_1, true, psf));
		call("trial, filtered by visit and group, sorted", psf(null, null, null, true, "visit.token", "1", "group.token", "a"), psf -> dao.findByTrialSorted(TRIAL_1, true, psf));
	}

	@Test
	public void findCollidingTrialGroupVisit() throws Exception {
		call("no group, no visit", () -> dao.findCollidingTrialGroupVisit(null, null, null));
		call("trial, group, visit", () -> dao.findCollidingTrialGroupVisit(TRIAL_1, GROUP_1A, VISIT_1));
		call("trial, visit without group", () -> dao.findCollidingTrialGroupVisit(TRIAL_1, null, VISIT_2));
		call("trial, group without visit", () -> dao.findCollidingTrialGroupVisit(TRIAL_1, GROUP_1A, null));
	}

	@Test
	public void findExpandedDateModeProband() throws Exception {
		call("static", null, psf -> getProbandIntervals(dao.findExpandedDateMode(ITEM_STATIC, null, psf)));
		call("all probands", null, psf -> getProbandIntervals(dao.findExpandedDateMode(ITEM_DURATION_ALL, null, psf)));
		call("proband", null, psf -> getProbandIntervals(dao.findExpandedDateMode(ITEM_TAGS, PROBAND_ANNA, psf)));
		call("second page by start", psf(1, 2, "start", true), psf -> getProbandIntervals(dao.findExpandedDateMode(ITEM_DURATION_ALL, null, psf)));
		call("first page by stop, descending", psf(0, 2, "stop", false), psf -> getProbandIntervals(dao.findExpandedDateMode(ITEM_DURATION_ALL, null, psf)));
		call("same time for two probands", psf(1, 1, "start", false), psf -> getProbandIntervals(dao.findExpandedDateMode(ITEM_DURATION_TRIAL_2, null, psf)));
		call("filtered by start tag", psf(null, null, null, true, "startTag.titleL10nKey", "none"), psf -> getProbandIntervals(dao.findExpandedDateMode(ITEM_DURATION_ALL, null, psf)));
	}

	@Test
	public void findExpandedDateMode() throws Exception {
		call("static", () -> getIntervals(dao.findExpandedDateMode(ITEM_STATIC, null)));
		call("static, proband", () -> getIntervals(dao.findExpandedDateMode(ITEM_STATIC, PROBAND_ANNA)));
		call("static, proband of another group", () -> getIntervals(dao.findExpandedDateMode(ITEM_STATIC, PROBAND_BERTA)));
		call("tags", () -> getIntervals(dao.findExpandedDateMode(ITEM_TAGS, null)));
		call("tags, stop before start", () -> getIntervals(dao.findExpandedDateMode(ITEM_TAGS, PROBAND_BERTA)));
		call("duration of a group", () -> getIntervals(dao.findExpandedDateMode(ITEM_DURATION, null)));
		call("duration, proband", () -> getIntervals(dao.findExpandedDateMode(ITEM_DURATION_ALL, PROBAND_ANNA_MARIA)));
		call("stale", () -> getIntervals(dao.findExpandedDateMode(ITEM_STALE, null)));
	}

	@Test
	public void findExpandedDateModeGroup() throws Exception {
		call("group", () -> getIntervals(dao.findExpandedDateModeGroup(ITEM_DURATION, null, GROUP_1A)));
		call("group, proband", () -> getIntervals(dao.findExpandedDateModeGroup(ITEM_DURATION, PROBAND_ANNA, GROUP_1A)));
		call("other group", () -> getIntervals(dao.findExpandedDateModeGroup(ITEM_DURATION, null, 402l)));
		call("no group", () -> getIntervals(dao.findExpandedDateModeGroup(ITEM_DURATION_ALL, PROBAND_ANNA, null)));
		call("item of a group, no group", () -> getIntervals(dao.findExpandedDateModeGroup(ITEM_DURATION, null, null)));
	}

	@Test
	public void findMaxStop() throws Exception {
		call("no trial, no group, no visit", () -> dao.findMaxStop(null, null, null, null));
		call("trial, group, visit", () -> dao.findMaxStop(TRIAL_1, GROUP_1A, VISIT_1, null));
		call("tags", () -> dao.findMaxStop(TRIAL_1, null, VISIT_2, null));
		call("duration, proband", () -> dao.findMaxStop(TRIAL_1, GROUP_1A, VISIT_TRAVEL, PROBAND_ANNA));
		call("stale", () -> dao.findMaxStop(TRIAL_1, 402l, VISIT_TRAVEL, null));
	}

	@Test
	public void findMaxStopByToken() throws Exception {
		call("token", () -> dao.findMaxStop(TRIAL_1, GROUP_1A, VISIT_1, "a", null));
		call("no token", () -> dao.findMaxStop(TRIAL_1, null, null, null, PROBAND_ANNA));
		call("empty token", () -> dao.findMaxStop(TRIAL_1, 402l, VISIT_2, "", null));
		call("no trial, unknown token", () -> dao.findMaxStop(null, null, null, "unknown", null));
	}

	@Test
	public void findMinStart() throws Exception {
		call("no trial, no group, no visit", () -> dao.findMinStart(null, null, null, null));
		call("trial, group, visit", () -> dao.findMinStart(TRIAL_1, GROUP_1A, VISIT_1, null));
		call("tags", () -> dao.findMinStart(TRIAL_1, null, VISIT_2, null));
		call("duration, proband", () -> dao.findMinStart(TRIAL_1, GROUP_1A, VISIT_TRAVEL, PROBAND_ANNA));
		call("stale", () -> dao.findMinStart(TRIAL_1, 402l, VISIT_TRAVEL, null));
	}

	@Test
	public void findMinStartByToken() throws Exception {
		call("token", () -> dao.findMinStart(TRIAL_1, GROUP_1A, VISIT_1, "a", null));
		call("no token", () -> dao.findMinStart(TRIAL_1, null, null, null, PROBAND_ANNA));
		call("empty token", () -> dao.findMinStart(TRIAL_1, 402l, VISIT_2, "", null));
		call("no trial, unknown token", () -> dao.findMinStart(null, null, null, "unknown", null));
	}

	@Test
	public void findVisitScheduleItemSchedule() throws Exception {
		call("no date", () -> getSchedule(dao.findVisitScheduleItemSchedule(null, null, null, null, null, null, null, null, VariablePeriod.MONTH, null, true)));
		call("without reminder period", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, null, null, null, null, null, null, null, null, null, false)));
		call("without reminder period, already passed", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, null, null, null, null, null, null, null, null, null, true)));
		call("a month before", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, null, null, null, null, null, null, null, VariablePeriod.MONTH, null, false)));
		call("five days before", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, null, null, null, null, null, null, null, VariablePeriod.EXPLICIT, 5l, false)));
		call("item, proband", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, ITEM_DURATION_ALL, PROBAND_ANNA_MARIA, null, null, null, true, false, VariablePeriod.MONTH, null, false)));
		call("trial, trial department, not to notify", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, null, null, TRIAL_1, DEPARTMENT_A, null, false, null, VariablePeriod.MONTH, null, true)));
		call("proband department", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, null, null, null, null, DEPARTMENT_B, null, null, VariablePeriod.MONTH, null, true)));
		call("ignored timeline events", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, null, null, null, null, null, null, true, VariablePeriod.MONTH, null, true)));
	}

	@Test
	public void findVisitScheduleItemScheduleMassMails() throws Exception {
		call("no date", () -> getSchedule(dao.findVisitScheduleItemSchedule(null, null, null, null, null, VariablePeriod.MONTH, null, true)));
		call("mass mails", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, null, null, true, null, null, null, true)));
		call("no mass mails, trial department", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, DEPARTMENT_A, null, false, null, VariablePeriod.MONTH, null, false)));
		call("proband department, five days before", () -> getSchedule(dao.findVisitScheduleItemSchedule(NOW, null, DEPARTMENT_B, null, false, VariablePeriod.EXPLICIT, 5l, false)));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null, null, null, false));
		call("all, expanded", () -> dao.getCount(null, null, null, null, null, null, true));
		call("trial, group, visit", () -> dao.getCount(TRIAL_1, GROUP_1A, VISIT_1, null, null, null, false));
		call("travel, not internal", () -> dao.getCount(TRIAL_1, null, null, null, true, false, false));
		call("proband", () -> dao.getCount(null, null, null, PROBAND_ANNA, null, null, false));
		call("proband, expanded", () -> dao.getCount(null, null, null, PROBAND_ANNA, null, null, true));
	}

	@Test
	public void findVisitScheduleItems() throws Exception {
		call("all", () -> dao.findVisitScheduleItems(null, null, null));
		call("trial, limit 2", () -> dao.findVisitScheduleItems(TRIAL_1, null, 2));
		call("empty infix", () -> dao.findVisitScheduleItems(null, "", null));
		call("one token", () -> dao.findVisitScheduleItems(null, "a", null));
		call("two tokens, visit and item", () -> dao.findVisitScheduleItems(null, "W1:a", null));
		call("two tokens, group and item", () -> dao.findVisitScheduleItems(null, "A:gen", null));
		call("two tokens, group and visit", () -> dao.findVisitScheduleItems(null, "b:x", null));
		call("three tokens", () -> dao.findVisitScheduleItems(TRIAL_1, "A:W1:b", null));
		call("three tokens, no group", () -> dao.findVisitScheduleItems(TRIAL_1, ":V2:t", null));
	}

	@Test
	public void findByTagsModes() throws Exception {
		call("all", () -> dao.findByTagsModes(null, null, null));
		call("empty modes, start tag", () -> dao.findByTagsModes(TAG_START, null, Set.of()));
		call("stop tag, modes", () -> dao.findByTagsModes(null, TAG_STOP, new TreeSet<VisitScheduleDateMode>(List.of(VisitScheduleDateMode.TAGS, VisitScheduleDateMode.TAG_DURATION))));
		call("start tag, mode", () -> dao.findByTagsModes(TAG_START, null, Set.of(VisitScheduleDateMode.TAG_DURATION)));
	}
}
