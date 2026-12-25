// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.EVENT_TYPE_VISIT;

import org.phoenixctms.ctsms.domain.TimelineEventTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TimelineEventTypeDaoFinderTest extends FinderTestBase {

	private TimelineEventTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TimelineEventTypeDao.class);
	}

	@Test
	public void findByVisibleId() throws Exception {
		call("all", () -> dao.findByVisibleId(null, null));
		call("visible", () -> dao.findByVisibleId(true, null));
		call("visible, or the id of a hidden one", () -> dao.findByVisibleId(true, EVENT_TYPE_VISIT));
		call("id only", () -> dao.findByVisibleId(null, EVENT_TYPE_VISIT));
	}
}
