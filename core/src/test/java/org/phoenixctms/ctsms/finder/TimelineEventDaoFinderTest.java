// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.EVENT_PARENT;
import static org.phoenixctms.ctsms.finder.FinderDataset.EVENT_TYPE_VISIT;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_3;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_STATUS_IGNORED;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;

import java.sql.Timestamp;

import org.phoenixctms.ctsms.domain.TimelineEventDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TimelineEventDaoFinderTest extends FinderTestBase {

	private TimelineEventDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TimelineEventDao.class);
	}

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-13 00:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-06-18 00:00:00");

	@Test
	public void findByTrial() throws Exception {
		call("all", null, psf -> dao.findByTrial(null, psf));
		call("trial", null, psf -> dao.findByTrial(TRIAL_3, psf));
		call("trial, second page by start", psf(1, 1, "start", false), psf -> dao.findByTrial(TRIAL_3, psf));
		call("filtered by children", psf(null, null, "id", true, "children.title", "monitoring"), psf -> dao.findByTrial(null, psf));
	}

	@Test
	public void findByTrialDepartmentMemberInterval() throws Exception {
		call("all", () -> dao.findByTrialDepartmentMemberInterval(null, null, null, null, null, FROM, TO));
		call("trial, notify", () -> dao.findByTrialDepartmentMemberInterval(TRIAL_3, null, null, true, null, FROM, TO));
		call("department", () -> dao.findByTrialDepartmentMemberInterval(null, DEPARTMENT_B, null, null, null, FROM, TO));
		call("ignored", () -> dao.findByTrialDepartmentMemberInterval(null, null, null, null, true, FROM, TO));
		call("not ignored", () -> dao.findByTrialDepartmentMemberInterval(null, null, null, null, false, FROM, TO));
		call("team member", () -> dao.findByTrialDepartmentMemberInterval(null, null, STAFF_1, null, null, FROM, TO));
		call("team member, notify", () -> dao.findByTrialDepartmentMemberInterval(null, null, STAFF_1, true, null, FROM, TO));
		call("team member, no notify", () -> dao.findByTrialDepartmentMemberInterval(null, null, STAFF_2, false, null, FROM, TO));
		setUser(USER_A, STAFF_1);
		call("department, user is a team member", () -> dao.findByTrialDepartmentMemberInterval(null, DEPARTMENT_B, null, null, null, FROM, TO));
	}

	@Test
	public void findByTrialDepartmentStatusTypeShowInterval() throws Exception {
		call("all", () -> dao.findByTrialDepartmentStatusTypeShowInterval(null, null, null, null, null, FROM, TO));
		call("trial, type", () -> dao.findByTrialDepartmentStatusTypeShowInterval(TRIAL_3, null, null, EVENT_TYPE_VISIT, null, FROM, TO));
		call("department, shown", () -> dao.findByTrialDepartmentStatusTypeShowInterval(null, DEPARTMENT_A, null, null, true, FROM, TO));
		call("status, not shown", () -> dao.findByTrialDepartmentStatusTypeShowInterval(null, null, TRIAL_STATUS_IGNORED, null, false, FROM, TO));
	}

	@Test
	public void findTimelineEvents() throws Exception {
		call("all", () -> dao.findTimelineEvents(null, null, null));
		call("trial, title infix", () -> dao.findTimelineEvents(TRIAL_3, "MONI", null));
		call("same title, limit 1", () -> dao.findTimelineEvents(null, "report", 1));
	}

	@Test
	public void findTimelineSchedule() throws Exception {
		call("all", null, psf -> dao.findTimelineSchedule(NOW, null, null, null, null, null, false, psf));
		call("today, already passed too", null, psf -> dao.findTimelineSchedule(null, TRIAL_3, null, null, null, null, true, psf));
		call("department, notify", null, psf -> dao.findTimelineSchedule(NOW, null, DEPARTMENT_A, null, true, null, false, psf));
		call("ignored", null, psf -> dao.findTimelineSchedule(NOW, null, null, null, null, true, false, psf));
		call("department, not ignored", null, psf -> dao.findTimelineSchedule(NOW, null, DEPARTMENT_B, null, null, false, false, psf));
		call("team member", null, psf -> dao.findTimelineSchedule(NOW, null, null, STAFF_1, null, null, false, psf));
		call("team member, notify", null, psf -> dao.findTimelineSchedule(NOW, null, null, STAFF_1, true, null, false, psf));
		call("team member, second page by id", psf(1, 1, "id", false), psf -> dao.findTimelineSchedule(NOW, TRIAL_3, null, STAFF_2, null, null, false, psf));
		// the row count is the one of the children, the rows are the parents:
		call("filtered by children", psf(null, null, "id", true, "children.title", "monitoring"), psf -> dao.findTimelineSchedule(NOW, TRIAL_3, null, null, null, null, true, psf));
		call("filtered by children, first page", psf(0, 2, "id", true, "children.title", "monitoring"), psf -> dao.findTimelineSchedule(NOW, TRIAL_3, null, null, null, null, true, psf));
	}

	@Test
	public void getChildrenCount() throws Exception {
		call("parent", () -> dao.getChildrenCount(EVENT_PARENT));
		call("none", () -> dao.getChildrenCount(901l));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("trial", () -> dao.getCount(TRIAL_3));
	}
}
