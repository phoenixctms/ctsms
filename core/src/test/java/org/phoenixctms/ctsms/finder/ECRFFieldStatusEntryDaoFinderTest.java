// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue.ANNOTATION;
import static org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue.QUERY;
import static org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue.VALIDATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_EVENTS;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_MEDICATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_SCREENING;
import static org.phoenixctms.ctsms.finder.FinderDataset.EVENTS_EVENT;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.MEDICATION_DOSE;
import static org.phoenixctms.ctsms.finder.FinderDataset.MEDICATION_DRUG;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.SCREENING_AGE;
import static org.phoenixctms.ctsms.finder.FinderDataset.SCREENING_LAB;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntryDao;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntryDaoImpl;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusQueueCountVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ECRFFieldStatusEntryDaoFinderTest extends FinderTestBase {

	private interface FlagsCall {

		Object call(Boolean initial, Boolean updated, Boolean proposed, Boolean resolved) throws Exception;
	}

	private ECRFFieldStatusEntryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ECRFFieldStatusEntryDao.class);
	}

	private void callFlags(FlagsCall call) throws Exception {
		call("initial", () -> call.call(true, null, null, null));
		call("updated", () -> call.call(null, true, null, null));
		call("proposed", () -> call.call(null, null, true, null));
		call("resolved", () -> call.call(null, null, null, true));
		call("initial, not resolved", () -> call.call(true, null, null, false));
	}

	@Test
	public void findByListEntryEcrfVisit() throws Exception {
		call("no visit", null, psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, false, psf));
		call("no visit, sorted", null, psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, psf));
		call("visit, second page by id", psf(1, 1, "id", false), psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, false, psf));
		call("repeat index", null, psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, false, psf));
		call("repeatable, no repeat index", null, psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, null, false, psf));
		call("filtered by section, sorted", psf(null, null, null, true, "ecrfField.section", "lab"),
				psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, psf));
	}

	@Test
	public void findByListEntryEcrfVisitSection() throws Exception {
		call("section", null, psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", false, psf));
		call("no section, sorted", null, psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null, true, psf));
		call("empty section, first page by id", psf(0, 2, "id", true), psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "", false, psf));
		call("visit, section", null, psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events", true, psf));
		call("visit, repeat index, section", null, psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "drugs", true, psf));
	}

	@Test
	public void findByListEntryVisitEcrfFieldIndex() throws Exception {
		call("all queues", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(null, LIST_ENTRY_ANNA, null, null, SCREENING_AGE, null, false, false, psf));
		call("all queues, last ones, sorted", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(null, LIST_ENTRY_ANNA, null, null, SCREENING_AGE, null, true, true, psf));
		call("queue, second page by id", psf(1, 1, "id", true),
				psf -> dao.findByListEntryVisitEcrfFieldIndex(QUERY, LIST_ENTRY_ANNA, null, null, SCREENING_AGE, null, false, false, psf));
		call("queue, last one", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(QUERY, LIST_ENTRY_ANNA, null, null, SCREENING_AGE, null, true, false, psf));
		call("visit, index, sorted", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(QUERY, LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, 0l, false, true, psf));
		call("visit, index, last one", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(QUERY, LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, 0l, true, false, psf));
		call("repeat index, last one", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(null, LIST_ENTRY_ANNA, VISIT_1, 1l, MEDICATION_DRUG, null, true, false, psf));
	}

	@Test
	public void findLastStatus() throws Exception {
		call("all queues", () -> dao.findLastStatus(null, LIST_ENTRY_ANNA, null, null, SCREENING_AGE, null));
		call("queue", () -> dao.findLastStatus(ANNOTATION, LIST_ENTRY_ANNA, null, null, SCREENING_AGE, null));
		call("visit, index", () -> dao.findLastStatus(QUERY, LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, 0l));
		call("visit, repeat index", () -> dao.findLastStatus(QUERY, LIST_ENTRY_ANNA, VISIT_1, 1l, MEDICATION_DRUG, null));
		call("none", () -> dao.findLastStatus(VALIDATION, LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, 0l));
	}

	@Test
	public void getIndexes() throws Exception {
		call("no visit", () -> dao.getIndexes(LIST_ENTRY_ANNA, null, null, SCREENING_LAB));
		call("visit", () -> dao.getIndexes(LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT));
		call("visit, repeat index", () -> dao.getIndexes(LIST_ENTRY_ANNA, VISIT_1, 0l, MEDICATION_DOSE));
		call("no series", () -> dao.getIndexes(LIST_ENTRY_ANNA, null, null, SCREENING_AGE));
	}

	@Test
	public void getCountByListEntry() throws Exception {
		call("all queues", () -> dao.getCount(null, LIST_ENTRY_ANNA, false, null, null, null, null));
		call("queue", () -> dao.getCount(QUERY, LIST_ENTRY_ANNA, false, null, null, null, null));
		call("all queues, last ones", () -> dao.getCount(null, LIST_ENTRY_ANNA, true, null, null, null, null));
		callFlags((initial, updated, proposed, resolved) -> dao.getCount(null, LIST_ENTRY_ANNA, false, initial, updated, proposed, resolved));
		call("queue, last ones, resolved", () -> dao.getCount(QUERY, LIST_ENTRY_ANNA, true, null, null, null, true));
	}

	@Test
	public void getCountByListEntryEcrf() throws Exception {
		call("no visit", () -> dao.getCount(null, LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, false, null, null, null, null));
		call("no visit, last ones", () -> dao.getCount(null, LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, null, null, null));
		callFlags((initial, updated, proposed, resolved) -> dao.getCount(null, LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, false, initial, updated, proposed, resolved));
		call("queue, visit, last ones, proposed", () -> dao.getCount(QUERY, LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, true, null, null, true, null));
		call("visit, repeat index, last ones", () -> dao.getCount(null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, true, null, null, null, null));
	}

	@Test
	public void getCountByListEntryEcrfSection() throws Exception {
		call("no section", () -> dao.getCount(null, LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, (String) null, false, null, null, null, null));
		call("empty section, last ones", () -> dao.getCount(null, LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "", true, null, null, null, null));
		callFlags((initial, updated, proposed, resolved) -> dao.getCount(null, LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", false, initial, updated, proposed, resolved));
		call("queue, visit, section, last ones", () -> dao.getCount(QUERY, LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events", true, null, null, null, null));
		call("visit, repeat index, section", () -> dao.getCount(null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "drugs", false, null, null, null, null));
	}

	@Test
	public void getCountByListEntryEcrfField() throws Exception {
		call("all queues", () -> dao.getCount(null, LIST_ENTRY_ANNA, null, null, SCREENING_AGE, (Long) null, false, null, null, null, null));
		call("all queues, last ones", () -> dao.getCount(null, LIST_ENTRY_ANNA, null, null, SCREENING_AGE, (Long) null, true, null, null, null, null));
		callFlags((initial, updated, proposed, resolved) -> dao.getCount(null, LIST_ENTRY_ANNA, null, null, SCREENING_AGE, (Long) null, false, initial, updated, proposed, resolved));
		call("queue, visit, index, last ones", () -> dao.getCount(QUERY, LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, 0l, true, null, null, null, null));
		call("visit, repeat index", () -> dao.getCount(QUERY, LIST_ENTRY_ANNA, VISIT_1, 1l, MEDICATION_DRUG, (Long) null, false, null, null, null, null));
	}

	@Test
	public void getCountByTrial() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null, null, null, null, false));
		call("all, last ones", () -> dao.getCount(null, null, null, null, null, null, null, true));
		call("trial, department, queue, last ones", () -> dao.getCount(QUERY, TRIAL_2, DEPARTMENT_A, null, null, null, null, true));
		call("trial, eCRF without visit", () -> dao.getCount(null, TRIAL_1, null, null, ECRF_SCREENING, null, null, false));
		call("trial, eCRF without visit, last ones", () -> dao.getCount(null, TRIAL_1, null, null, ECRF_SCREENING, null, null, true));
		call("list entry, eCRF, visit, last ones", () -> dao.getCount(null, null, null, LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, true));
		call("list entry, eCRF, visit, all repeat indexes", () -> dao.getCount(null, null, null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, null, false));
		call("list entry, eCRF, visit, repeat index, last ones", () -> dao.getCount(null, null, null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, true));
		call("list entry, visit without eCRF", () -> dao.getCount(null, null, null, LIST_ENTRY_ANNA, null, VISIT_2, null, false));
	}

	@Test
	public void getCountByTrialSection() throws Exception {
		call("all, section without eCRF", () -> dao.getCount(null, null, null, null, null, null, null, "labs", false));
		call("all, last ones", () -> dao.getCount(null, null, null, null, null, null, null, null, true));
		call("trial, department, queue", () -> dao.getCount(QUERY, TRIAL_2, DEPARTMENT_B, null, null, null, null, null, false));
		call("trial, eCRF, no section", () -> dao.getCount(null, TRIAL_1, null, null, ECRF_SCREENING, null, null, null, false));
		call("trial, eCRF, empty section, last ones", () -> dao.getCount(null, TRIAL_1, null, null, ECRF_SCREENING, null, null, "", true));
		call("list entry, eCRF, visit, section, last ones", () -> dao.getCount(null, null, null, LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events", true));
		call("list entry, eCRF, visit, repeat index, section", () -> dao.getCount(null, null, null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "drugs", false));
	}

	@Test
	public void getCountByEcrfField() throws Exception {
		call("all", () -> dao.getCount((Long) null, false));
		call("all, last ones", () -> dao.getCount((Long) null, true));
		call("field, all visits", () -> dao.getCount(EVENTS_EVENT, false));
		call("field, all visits, last ones", () -> dao.getCount(EVENTS_EVENT, true));
	}

	@Test
	public void getCountByEcrfVisitSection() throws Exception {
		call("no visit, no section", () -> dao.getCount(ECRF_SCREENING, (Long) null, (String) null));
		call("no visit, empty section", () -> dao.getCount(ECRF_SCREENING, (Long) null, ""));
		call("visit, section", () -> dao.getCount(ECRF_EVENTS, VISIT_1, "events"));
	}

	@Test
	public void getCountByEcrfVisit() throws Exception {
		call("no visit", () -> dao.getCount(ECRF_SCREENING, (Long) null));
		call("visit", () -> dao.getCount(ECRF_EVENTS, VISIT_1));
	}

	@Test
	public void getCountByEcrfSection() throws Exception {
		call("no section", () -> dao.getCount(ECRF_SCREENING, (String) null));
		call("empty section", () -> dao.getCount(ECRF_SCREENING, ""));
		call("section, all visits", () -> dao.getCount(ECRF_EVENTS, "events"));
	}

	@Test
	public void getLog() throws Exception {
		call("all", null, psf -> dao.getLog(null, null, null, null, null, null, null, false, false, psf));
		call("trial, sorted", null, psf -> dao.getLog(null, TRIAL_1, null, null, null, null, null, false, true, psf));
		call("trial, last ones, sorted", null, psf -> dao.getLog(null, TRIAL_1, null, null, null, null, null, true, true, psf));
		call("trial, department, queue, last ones", null, psf -> dao.getLog(QUERY, TRIAL_2, DEPARTMENT_A, null, null, null, null, true, false, psf));
		call("department, filtered by proband", psf(null, null, "id", true, "listEntry.proband.id", String.valueOf(PROBAND_BERTA)),
				psf -> dao.getLog(null, null, DEPARTMENT_A, null, null, null, null, false, false, psf));
		call("last ones, filtered by visit, second page by id", psf(1, 2, "id", false, "visit.token", "W"),
				psf -> dao.getLog(null, null, null, null, null, null, null, true, false, psf));
		call("eCRF without visit, last ones", null, psf -> dao.getLog(null, TRIAL_1, null, null, ECRF_SCREENING, null, null, true, false, psf));
		call("list entry, eCRF, visit, last ones", null, psf -> dao.getLog(null, null, null, LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, true, true, psf));
		call("list entry, eCRF, visit, all repeat indexes, sorted", null, psf -> dao.getLog(null, null, null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, null, false, true, psf));
		call("list entry, eCRF, visit, repeat index", null, psf -> dao.getLog(null, null, null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, false, false, psf));
	}

	@Test
	public void getLogSection() throws Exception {
		call("all, section without eCRF", null, psf -> dao.getLog(null, null, null, null, null, null, null, "labs", false, false, psf));
		call("trial, last ones, sorted", null, psf -> dao.getLog(null, TRIAL_1, null, null, null, null, null, null, true, true, psf));
		call("trial, department, queue", null, psf -> dao.getLog(QUERY, TRIAL_2, DEPARTMENT_B, null, null, null, null, null, false, false, psf));
		call("eCRF, no section, sorted", null, psf -> dao.getLog(null, TRIAL_1, null, null, ECRF_SCREENING, null, null, null, false, true, psf));
		call("eCRF, empty section, last ones, second page by id", psf(2, 2, "id", true),
				psf -> dao.getLog(null, TRIAL_1, null, null, ECRF_SCREENING, null, null, "", true, false, psf));
		call("list entry, eCRF, visit, section, last ones", null, psf -> dao.getLog(null, null, null, LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events", true, false, psf));
		call("list entry, eCRF, visit, repeat index, section", null,
				psf -> dao.getLog(null, null, null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "drugs", false, false, psf));
	}

	private ECRFFieldStatusEntryDaoImpl getDaoImpl() throws Exception {
		return getDaoImpl(ECRFFieldStatusEntryDao.class, ECRFFieldStatusEntryDaoImpl.class);
	}

	@Test
	public void findTrialTrendRows() throws Exception {
		ECRFFieldStatusEntryDaoImpl dao = getDaoImpl();
		call("all", () -> format(dao.findTrialTrendRows(null, null)));
		call("trial", () -> format(dao.findTrialTrendRows(TRIAL_1, null)));
		call("trial, department", () -> format(dao.findTrialTrendRows(TRIAL_2, DEPARTMENT_A)));
		call("department", () -> format(dao.findTrialTrendRows(null, DEPARTMENT_B)));
	}

	// the rows as text: they hold the queue, an enumeration
	private static List<String> format(List<Object[]> rows) {
		return rows.stream().map(Arrays::toString).collect(Collectors.toList());
	}

	@Test
	public void getTrialQueueTotals() throws Exception {
		ECRFFieldStatusEntryDaoImpl dao = getDaoImpl();
		call("all", () -> format(dao.getTrialQueueTotals(null, null)));
		call("trial", () -> format(dao.getTrialQueueTotals(TRIAL_1, null)));
		call("trial, department", () -> format(dao.getTrialQueueTotals(TRIAL_2, DEPARTMENT_A)));
		call("department", () -> format(dao.getTrialQueueTotals(null, DEPARTMENT_B)));
	}

	@Test
	public void getTrialQueueLastFlagCounts() throws Exception {
		ECRFFieldStatusEntryDaoImpl dao = getDaoImpl();
		call("all", () -> format(dao.getTrialQueueLastFlagCounts(null, null)));
		call("trial", () -> format(dao.getTrialQueueLastFlagCounts(TRIAL_1, null)));
		call("trial, department", () -> format(dao.getTrialQueueLastFlagCounts(TRIAL_2, DEPARTMENT_A)));
		call("department", () -> format(dao.getTrialQueueLastFlagCounts(null, DEPARTMENT_B)));
	}

	private static Map<Long, Object> formatCounts(Map<Long, ArrayList<ECRFFieldStatusQueueCountVO>> counts) {
		TreeMap<Long, Object> result = new TreeMap<Long, Object>();
		counts.forEach((index, queues) -> result.put(index, queues.stream().map(count -> new Object[] { count.getQueue().name(), count.getTotal(), count.getInitial(),
				count.getUpdated(), count.getProposed(), count.getResolved(), count.getUnresolved() }).toArray()));
		return result;
	}

	@Test
	public void getSectionIndexStatusCounts() throws Exception {
		ECRFFieldStatusEntryDaoImpl dao = getDaoImpl();
		call("section", () -> formatCounts(dao.getSectionIndexStatusCounts(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs")));
		call("no section", () -> formatCounts(dao.getSectionIndexStatusCounts(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null)));
		call("empty section", () -> formatCounts(dao.getSectionIndexStatusCounts(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "")));
		call("visit, section", () -> formatCounts(dao.getSectionIndexStatusCounts(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events")));
		call("visit, repeat index, section", () -> formatCounts(dao.getSectionIndexStatusCounts(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "drugs")));
		call("other list entry", () -> formatCounts(dao.getSectionIndexStatusCounts(LIST_ENTRY_BERTA, ECRF_EVENTS, VISIT_1, null, "events")));
	}
}
