// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_EVENTS;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_MEDICATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_SCREENING;
import static org.phoenixctms.ctsms.finder.FinderDataset.EVENTS_EVENT;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_TEXT;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.MEDICATION_DOSE;
import static org.phoenixctms.ctsms.finder.FinderDataset.MEDICATION_DRUG;
import static org.phoenixctms.ctsms.finder.FinderDataset.SCREENING_AGE;
import static org.phoenixctms.ctsms.finder.FinderDataset.SCREENING_LAB;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_1;

import java.util.List;
import java.util.TreeSet;

import org.phoenixctms.ctsms.domain.ECRFFieldValueDao;
import org.phoenixctms.ctsms.domain.ECRFFieldValueDaoImpl;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ECRFFieldValueDaoFinderTest extends FinderTestBase {

	private ECRFFieldValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ECRFFieldValueDao.class);
	}

	@Test
	public void findByListEntryEcrfVisit() throws Exception {
		call("no visit", null, psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, false, psf));
		call("no visit, sorted", null, psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, psf));
		call("visit, second page by id", psf(1, 2, "id", false), psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, false, psf));
		call("visit, repeat index", null, psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, true, psf));
		call("filtered by section, sorted", psf(null, null, null, true, "ecrfField.section", "lab"),
				psf -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, psf));
	}

	@Test
	public void findByListEntryEcrfVisitSection() throws Exception {
		call("section", null, psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", false, psf));
		call("no section, sorted", null, psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null, true, psf));
		call("empty section, second page by id", psf(1, 1, "id", true), psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "", false, psf));
		call("visit, section", null, psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events", true, psf));
		call("visit, repeat index, section", null, psf -> dao.findByListEntryEcrfVisitSection(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "drugs", true, psf));
	}

	@Test
	public void findByListEntryEcrfFields() throws Exception {
		call("no fields", () -> dao.findByListEntryEcrfFields(LIST_ENTRY_ANNA, null));
		call("empty fields", () -> dao.findByListEntryEcrfFields(LIST_ENTRY_ANNA, new TreeSet<Long>()));
		call("fields", () -> dao.findByListEntryEcrfFields(LIST_ENTRY_ANNA, new TreeSet<Long>(List.of(SCREENING_AGE, EVENTS_EVENT, MEDICATION_DRUG))));
	}

	@Test
	public void findByListEntryVisitEcrfFieldIndex() throws Exception {
		call("audit trail", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, null, null, SCREENING_AGE, null, true, false, psf));
		call("current value", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, null, null, SCREENING_AGE, null, false, false, psf));
		call("current values of all indexes, sorted", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, null, false, true, psf));
		call("audit trail of an index, sorted", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, 0l, true, true, psf));
		call("current value of an index", null, psf -> dao.findByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, 0l, false, false, psf));
		call("repeat index, audit trail, second page by id", psf(1, 1, "id", true),
				psf -> dao.findByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, VISIT_1, 1l, MEDICATION_DRUG, null, true, false, psf));
	}

	// the eCRF fields with their current values, or without a value
	@Test
	public void findByListEntryEcrfVisitJsField() throws Exception {
		call("no visit", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, false, null, null, psf));
		call("no visit, sorted", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, "", psf));
		call("visit, sorted", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, true, null, null, psf));
		call("visit without values, sorted", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_BERTA, ECRF_MEDICATION, VISIT_1, 0l, true, null, null, psf));
		call("repeat index, with variable", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, true, true, null, psf));
		call("without variable", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, false, null, psf));
		call("second page, sorted", psf(1, 2, null, true), psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, null, psf));
		call("title", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, "YEARS", psf));
		call("external id", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, "age-1", psf));
		call("name of the input field, not where an external id is shown", null,
				psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, "field", psf));
		call("title of the input field", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, "haemo", psf));
		call("external id of the input field", null, psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, "loinc", psf));
		call("translated name and title, filtered by name", psf(null, null, null, true, "field.nameL10nKey", "lab"),
				psf -> dao.findByListEntryEcrfVisitJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, "laborat", psf));
	}

	@Test
	public void findByListEntryEcrfVisitSectionIndexJsField() throws Exception {
		call("no section, sorted", null, psf -> dao.findByListEntryEcrfVisitSectionIndexJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null, null, true, null, null, psf));
		call("empty section, with variable", null,
				psf -> dao.findByListEntryEcrfVisitSectionIndexJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "", null, false, true, null, psf));
		call("section, index", null, psf -> dao.findByListEntryEcrfVisitSectionIndexJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", 0l, true, null, null, psf));
		call("section, index with a missing value", null,
				psf -> dao.findByListEntryEcrfVisitSectionIndexJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", 1l, true, null, null, psf));
		call("visit, section, without variable", null,
				psf -> dao.findByListEntryEcrfVisitSectionIndexJsField(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events", null, true, false, null, psf));
		call("visit, repeat index, section, first page", psf(0, 2, null, true),
				psf -> dao.findByListEntryEcrfVisitSectionIndexJsField(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "drugs", null, true, null, null, psf));
		call("section, field query, page", psf(0, 10, null, true),
				psf -> dao.findByListEntryEcrfVisitSectionIndexJsField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", null, true, null, "globin", psf));
	}

	@Test
	public void getByListEntryVisitEcrfFieldIndex() throws Exception {
		call("no visit", () -> dao.getByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, null, null, SCREENING_AGE, null));
		call("visit, index", () -> dao.getByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, 0l));
		call("visit, repeat index", () -> dao.getByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, VISIT_1, 1l, MEDICATION_DRUG, null));
		call("none", () -> dao.getByListEntryVisitEcrfFieldIndex(LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT, 2l));
	}

	@Test
	public void getCountByEcrfField() throws Exception {
		call("all", () -> dao.getCount((Long) null, false));
		call("all, current values", () -> dao.getCount((Long) null, true));
		call("field, all visits", () -> dao.getCount(EVENTS_EVENT, false));
		call("field, all visits, current values", () -> dao.getCount(EVENTS_EVENT, true));
	}

	@Test
	public void getCountFieldByListEntryEcrf() throws Exception {
		call("no visit", () -> dao.getCountField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null));
		call("visit", () -> dao.getCountField(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, ""));
		call("visit, repeat index, field query", () -> dao.getCountField(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "integer"));
	}

	@Test
	public void getCountFieldByListEntryEcrfSection() throws Exception {
		call("no section", () -> dao.getCountField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null, null, null));
		call("empty section, field query", () -> dao.getCountField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "", null, "years"));
		call("section, index", () -> dao.getCountField(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", 1l, null));
	}

	@Test
	public void getCountByListEntryEcrf() throws Exception {
		call("no visit", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, false, null, null));
		call("no visit, current values", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, null, null));
		call("series, not optional, current values", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, true, true, false));
		call("visit", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, false, null, null));
		call("visit, repeat index, current values", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, true, null, null));
	}

	@Test
	public void getCountByListEntryEcrfSection() throws Exception {
		call("no section", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null, false, null));
		call("empty section, optional", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "", false, true));
		call("visit, section, current values", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events", true, null));
		call("visit, repeat index, section, current values", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, "drugs", true, null));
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
	public void getCountByField() throws Exception {
		call("all", () -> dao.getCountByField(null));
		call("input field", () -> dao.getCountByField(FIELD_TEXT));
	}

	// the values that were changed, with all of their versions
	@Test
	public void getLog() throws Exception {
		call("all", null, psf -> dao.getLog(null, null, null, null, null, false, psf));
		call("trial, sorted", null, psf -> dao.getLog(TRIAL_1, null, null, null, null, true, psf));
		call("list entry, second page by id", psf(2, 2, "id", true), psf -> dao.getLog(null, LIST_ENTRY_ANNA, null, null, null, false, psf));
		call("trial, filtered by visit", psf(null, null, "id", false, "visit.token", "W"), psf -> dao.getLog(TRIAL_1, null, null, null, null, false, psf));
		call("trial, eCRF without visit, sorted", null, psf -> dao.getLog(TRIAL_1, null, ECRF_SCREENING, null, null, true, psf));
		call("list entry, eCRF, visit", null, psf -> dao.getLog(null, LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, false, psf));
		call("list entry, eCRF, visit, all repeat indexes", null, psf -> dao.getLog(null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, null, false, psf));
		call("list entry, eCRF, visit, repeat index without changes", null, psf -> dao.getLog(null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, false, psf));
	}

	@Test
	public void getLogSection() throws Exception {
		call("all, section without eCRF", null, psf -> dao.getLog(null, null, null, null, null, "labs", false, psf));
		call("trial, list entry, sorted", null, psf -> dao.getLog(TRIAL_1, LIST_ENTRY_ANNA, null, null, null, null, true, psf));
		call("list entry, eCRF, no section", null, psf -> dao.getLog(null, LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null, false, psf));
		call("trial, eCRF, empty section", null, psf -> dao.getLog(TRIAL_1, null, ECRF_SCREENING, null, null, "", false, psf));
		call("trial, eCRF, visit, section, second page by id", psf(1, 2, "id", false),
				psf -> dao.getLog(TRIAL_1, null, ECRF_EVENTS, VISIT_1, null, "events", false, psf));
		call("list entry, eCRF, visit, repeat index, section, sorted", null, psf -> dao.getLog(null, LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, "drugs", true, psf));
	}

	@Test
	public void getMaxIndexByEcrfField() throws Exception {
		call("no visit", () -> dao.getMaxIndex(LIST_ENTRY_ANNA, null, null, SCREENING_LAB));
		call("visit", () -> dao.getMaxIndex(LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT));
		call("visit, repeat index", () -> dao.getMaxIndex(LIST_ENTRY_ANNA, VISIT_1, 0l, MEDICATION_DOSE));
		call("no series", () -> dao.getMaxIndex(LIST_ENTRY_ANNA, null, null, SCREENING_AGE));
	}

	@Test
	public void getMaxIndexBySection() throws Exception {
		call("section", () -> dao.getMaxIndex(null, ECRF_SCREENING, null, null, "labs"));
		call("list entry, section", () -> dao.getMaxIndex(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs"));
		call("list entry, no section", () -> dao.getMaxIndex(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, (String) null));
		call("list entry, empty section", () -> dao.getMaxIndex(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, ""));
		call("visit, section, all repeat indexes", () -> dao.getMaxIndex(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, null, "drugs"));
		call("visit, section, repeat index", () -> dao.getMaxIndex(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, "drugs"));
	}

	@Test
	public void getIndexes() throws Exception {
		call("no visit", () -> dao.getIndexes(LIST_ENTRY_ANNA, null, null, SCREENING_LAB));
		call("visit", () -> dao.getIndexes(LIST_ENTRY_ANNA, VISIT_1, null, EVENTS_EVENT));
		call("visit, repeat index", () -> dao.getIndexes(LIST_ENTRY_ANNA, VISIT_1, 0l, MEDICATION_DOSE));
	}

	private ECRFFieldValueDaoImpl getDaoImpl() throws Exception {
		return getDaoImpl(ECRFFieldValueDao.class, ECRFFieldValueDaoImpl.class);
	}

	@Test
	public void getSavedValueCountByIndex() throws Exception {
		ECRFFieldValueDaoImpl dao = getDaoImpl();
		call("section", () -> dao.getSavedValueCountByIndex(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", null));
		call("no section", () -> dao.getSavedValueCountByIndex(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null, null));
		call("empty section", () -> dao.getSavedValueCountByIndex(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "", null));
		call("visit, section", () -> dao.getSavedValueCountByIndex(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events", null));
		call("visit, repeat index, section", () -> dao.getSavedValueCountByIndex(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "drugs", null));
		call("other list entry", () -> dao.getSavedValueCountByIndex(LIST_ENTRY_BERTA, ECRF_EVENTS, VISIT_1, null, "events", null));
		call("section, mandatory", () -> dao.getSavedValueCountByIndex(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", false));
		call("section, optional", () -> dao.getSavedValueCountByIndex(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs", true));
	}

	@Test
	public void getSeriesIndexValueSummaries() throws Exception {
		ECRFFieldValueDaoImpl dao = getDaoImpl();
		call("section", () -> dao.getSeriesIndexValueSummaries(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, "labs"));
		call("no section", () -> dao.getSeriesIndexValueSummaries(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, null));
		call("empty section", () -> dao.getSeriesIndexValueSummaries(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null, ""));
		call("visit, section", () -> dao.getSeriesIndexValueSummaries(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_1, null, "events"));
		call("visit, repeat index, section", () -> dao.getSeriesIndexValueSummaries(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 0l, "drugs"));
		call("other list entry", () -> dao.getSeriesIndexValueSummaries(LIST_ENTRY_BERTA, ECRF_EVENTS, VISIT_1, null, "events"));
	}
}
