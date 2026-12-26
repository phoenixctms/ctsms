// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_EVENTS;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_SCREENING;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_TEXT;
import static org.phoenixctms.ctsms.finder.FinderDataset.SCREENING_AGE;
import static org.phoenixctms.ctsms.finder.FinderDataset.SCREENING_LAB_VALUE;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;

import java.util.List;
import java.util.TreeSet;

import org.phoenixctms.ctsms.domain.ECRFFieldDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ECRFFieldDaoFinderTest extends FinderTestBase {

	private ECRFFieldDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ECRFFieldDao.class);
	}

	@Test
	public void findByL10nKeys() throws Exception {
		call("title and comment", () -> dao.findByL10nKeys(new TreeSet<String>(List.of("title 891", "comment 891"))));
		call("field that is not localized", () -> dao.findByL10nKeys(new TreeSet<String>(List.of("title 892"))));
		call("no keys", () -> dao.findByL10nKeys(new TreeSet<String>()));
		call("null", () -> dao.findByL10nKeys(null));
	}

	@Test
	public void findAllSorted() throws Exception {
		call("all", () -> dao.findAllSorted());
	}

	@Test
	public void findAllSortedByName() throws Exception {
		call("no infix, limit 3", () -> dao.findAllSorted(null, 3));
		call("empty infix", () -> dao.findAllSorted("", null));
		call("section", () -> dao.findAllSorted("LAB", null));
		call("translated section", () -> dao.findAllSorted("anamnesis", null));
		call("name of the input field", () -> dao.findAllSorted("field ext", null));
		call("title of the input field", () -> dao.findAllSorted("globin", null));
		call("eCRF name", () -> dao.findAllSorted("medic", null));
		call("trial name", () -> dao.findAllSorted("two", null));
		call("title", () -> dao.findAllSorted("in years", null));
		call("name with revision and section", () -> dao.findAllSorted("events (1.0) - events - 2. field", null));
		call("name with section", () -> dao.findAllSorted("medication - drugs - 1. field", null));
		call("name with revision", () -> dao.findAllSorted("events (1.0) - 1. field", null));
		call("name without revision and section", () -> dao.findAllSorted("screening - 1. field", null));
	}

	@Test
	public void findByEcrfJsVariableName() throws Exception {
		call("eCRF", () -> dao.findByEcrfJsVariableName(ECRF_SCREENING, "age"));
		call("all eCRFs", () -> dao.findByEcrfJsVariableName(null, "age"));
	}

	@Test
	public void findByEcrfSectionPosition() throws Exception {
		call("eCRF, section, position", () -> dao.findByEcrfSectionPosition(ECRF_SCREENING, "labs", 2l));
		call("eCRF, no section", () -> dao.findByEcrfSectionPosition(ECRF_SCREENING, null, null));
		call("all eCRFs, empty section, position", () -> dao.findByEcrfSectionPosition(null, "", 1l));
	}

	@Test
	public void findFirst() throws Exception {
		call("section", () -> dao.findFirst(ECRF_SCREENING, "labs", null));
		call("section, field excluded", () -> dao.findFirst(ECRF_SCREENING, "labs", SCREENING_LAB_VALUE));
		call("empty section", () -> dao.findFirst(ECRF_SCREENING, "", null));
	}

	@Test
	public void findByEcrfRef() throws Exception {
		call("eCRF", () -> dao.findByEcrfRef(ECRF_SCREENING, null));
		call("eCRF, ref", () -> dao.findByEcrfRef(ECRF_SCREENING, "ref age"));
		call("ref, all eCRFs", () -> dao.findByEcrfRef(null, "ref age"));
	}

	@Test
	public void findByTrialEcrfSectionSeriesJs() throws Exception {
		call("no section", null, psf -> dao.findByTrialEcrfSectionSeriesJs(null, null, null, false, null, null, psf));
		call("trial, eCRF, section, sorted", null, psf -> dao.findByTrialEcrfSectionSeriesJs(TRIAL_1, ECRF_SCREENING, "labs", true, null, null, psf));
		call("trial, empty section, not series, second page by id", psf(1, 2, "id", false),
				psf -> dao.findByTrialEcrfSectionSeriesJs(TRIAL_1, null, "", false, false, null, psf));
		call("eCRF, no section, with variable", null, psf -> dao.findByTrialEcrfSectionSeriesJs(null, ECRF_SCREENING, null, false, null, true, psf));
		call("eCRF, section, without variable, filtered by eCRF name", psf(null, null, null, true, "ecrf.name", "screen"),
				psf -> dao.findByTrialEcrfSectionSeriesJs(null, ECRF_SCREENING, "labs", true, true, false, psf));
	}

	@Test
	public void findByTrialEcrfSeriesJs() throws Exception {
		call("all, sorted", null, psf -> dao.findByTrialEcrfSeriesJs(null, null, true, null, null, psf));
		call("trial, series, second page by id", psf(2, 2, "id", true), psf -> dao.findByTrialEcrfSeriesJs(TRIAL_1, null, false, true, null, psf));
		call("eCRF, with variable", null, psf -> dao.findByTrialEcrfSeriesJs(null, ECRF_SCREENING, false, null, true, psf));
		call("eCRF, without variable", null, psf -> dao.findByTrialEcrfSeriesJs(null, ECRF_SCREENING, false, null, false, psf));
	}

	@Test
	public void findByTrialField() throws Exception {
		call("all", null, psf -> dao.findByTrialField(null, null, psf));
		call("trial, field, second page by id", psf(1, 2, "id", false), psf -> dao.findByTrialField(TRIAL_1, FIELD_TEXT, psf));
	}

	@Test
	public void findMaxPosition() throws Exception {
		call("eCRF, section", () -> dao.findMaxPosition(ECRF_EVENTS, "events"));
		call("eCRF, no section", () -> dao.findMaxPosition(ECRF_EVENTS, null));
		call("all eCRFs, empty section", () -> dao.findMaxPosition(null, ""));
		call("unknown section", () -> dao.findMaxPosition(ECRF_EVENTS, "x"));
	}

	@Test
	public void findSections() throws Exception {
		call("all", () -> dao.findSections(null, null, null, null));
		call("trial, prefix", () -> dao.findSections(TRIAL_1, null, "Sec", null));
		call("eCRF", () -> dao.findSections(null, ECRF_SCREENING, "", null));
		call("trial, limit 2", () -> dao.findSections(TRIAL_1, null, null, 2));
	}

	@Test
	public void getCountByTrialEcrf() throws Exception {
		call("all", () -> dao.getCount((Long) null, (Long) null, (Boolean) null, null));
		call("trial, series", () -> dao.getCount(TRIAL_1, null, true, null));
		call("eCRF, not optional", () -> dao.getCount(null, ECRF_SCREENING, null, false));
	}

	@Test
	public void getCountByTrialEcrfSection() throws Exception {
		call("no section", () -> dao.getCount(null, null, null, null, null));
		call("trial, empty section, optional", () -> dao.getCount(TRIAL_1, null, "", null, true));
		call("eCRF, section, series", () -> dao.getCount(null, ECRF_SCREENING, "labs", true, null));
	}

	@Test
	public void getCountByEcrfSectionField() throws Exception {
		call("section", () -> dao.getCount(ECRF_SCREENING, "labs", (Long) null));
		call("no section", () -> dao.getCount(ECRF_SCREENING, null, (Long) null));
		call("empty section, field", () -> dao.getCount(ECRF_SCREENING, "", SCREENING_AGE));
		call("section of another field", () -> dao.getCount(ECRF_SCREENING, "labs", SCREENING_AGE));
	}

	@Test
	public void getCountByField() throws Exception {
		call("all", () -> dao.getCountByField(null));
		call("input field", () -> dao.getCountByField(FIELD_TEXT));
	}
}
