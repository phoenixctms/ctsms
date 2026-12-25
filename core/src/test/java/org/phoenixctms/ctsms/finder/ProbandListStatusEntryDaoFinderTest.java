// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_DURATION_TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_BLINDED_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_MIA_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA_MARIA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_MIA_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.phoenixctms.ctsms.domain.ProbandListStatusEntryDao;
import org.phoenixctms.ctsms.vo.ProbandListStatusChartEntryVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandListStatusEntryDaoFinderTest extends FinderTestBase {

	private ProbandListStatusEntryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandListStatusEntryDao.class);
	}

	@Test
	public void findByListEntry() throws Exception {
		call("all", null, psf -> dao.findByListEntry(null, psf));
		call("list entry", null, psf -> dao.findByListEntry(LIST_ENTRY_MIA_B, psf));
		call("list entry, second page by time, descending", psf(1, 1, "realTimestamp", false), psf -> dao.findByListEntry(LIST_ENTRY_MIA_B, psf));
		call("filtered by status", psf(null, null, "id", true, "status.count", "false"), psf -> dao.findByListEntry(null, psf));
	}

	@Test
	public void findByTrialProband() throws Exception {
		call("all", null, psf -> dao.findByTrialProband(null, null, null, false, null, psf));
		call("trial, last", null, psf -> dao.findByTrialProband(TRIAL_2, null, null, true, null, psf));
		call("proband", null, psf -> dao.findByTrialProband(null, PROBAND_MIA_B, null, false, null, psf));
		call("department, initial", null, psf -> dao.findByTrialProband(null, null, DEPARTMENT_B, false, true, psf));
		call("trial, proband, last, not initial", null, psf -> dao.findByTrialProband(TRIAL_1, PROBAND_ANNA_MARIA, null, true, false, psf));
		call("trial, second page by position, descending", psf(1, 2, "listEntry.position", false), psf -> dao.findByTrialProband(TRIAL_1, null, null, true, null, psf));
	}

	private static List<Object[]> getRows(Collection<ProbandListStatusChartEntryVO> entries) {
		ArrayList<Object[]> result = new ArrayList<Object[]>();
		for (ProbandListStatusChartEntryVO entry : entries) {
			result.add(new Object[] { entry.getId(), entry.getRealTimestamp(), entry.getStatusId(), entry.getProbandId(), entry.getDepartmentId() });
		}
		return result;
	}

	@Test
	public void findChartEntriesByTrial() throws Exception {
		call("all", () -> getRows(dao.findChartEntriesByTrial(null, null)));
		call("trial, initial", () -> getRows(dao.findChartEntriesByTrial(TRIAL_1, true)));
		call("trial, not initial", () -> getRows(dao.findChartEntriesByTrial(TRIAL_2, false)));
	}

	@Test
	public void findLastStatus() throws Exception {
		call("list entry", () -> dao.findLastStatus(LIST_ENTRY_MIA_B));
		call("list entry without status", () -> dao.findLastStatus(LIST_ENTRY_BLINDED_2));
	}

	@Test
	public void findRecentStatus() throws Exception {
		call("all", () -> dao.findRecentStatus(null, null, null, null));
		call("trial, proband", () -> dao.findRecentStatus(TRIAL_2, PROBAND_MIA_B, null, null));
		call("proband, until", () -> dao.findRecentStatus(null, PROBAND_MIA_B, null, Timestamp.valueOf("2026-02-15 00:00:00")));
		call("trial, items", () -> dao.findRecentStatus(TRIAL_2, null, new TreeSet<Long>(List.of(ITEM_TRIAL_2, ITEM_DURATION_TRIAL_2)), null));
		call("proband, no items", () -> dao.findRecentStatus(null, PROBAND_MIA_B, Set.of(), null));
		call("none", () -> dao.findRecentStatus(TRIAL_1, null, Set.of(ITEM_TRIAL_2), null));
	}
}
