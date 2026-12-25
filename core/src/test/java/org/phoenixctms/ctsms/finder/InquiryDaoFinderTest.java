// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_INTEGER;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_SMOKER;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_3;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_TRAVEL;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_TRIAL_2;

import java.util.Set;

import org.phoenixctms.ctsms.domain.InquiryDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InquiryDaoFinderTest extends FinderTestBase {

	private InquiryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InquiryDao.class);
	}

	@Test
	public void findByL10nKeys() throws Exception {
		call("title", () -> dao.findByL10nKeys(Set.of("title 7023", "Drawing")));
		call("comment", () -> dao.findByL10nKeys(Set.of("comment 7023")));
		call("no keys", () -> dao.findByL10nKeys(Set.of()));
		callFails("null", NullPointerException.class, () -> dao.findByL10nKeys(null));
	}

	@Test
	public void findAllSorted() throws Exception {
		call("all", () -> dao.findAllSorted());
	}

	// more of the translations is in CriteriaUtilFinderTest
	@Test
	public void findAllSortedByName() throws Exception {
		call("empty infix, limit 3", () -> dao.findAllSorted("", 3));
		call("category", () -> dao.findAllSorted("BODY", null));
		call("field name", () -> dao.findAllSorted("sketch", null));
		call("field title", () -> dao.findAllSorted("in kg", null));
		call("trial name", () -> dao.findAllSorted("three", null));
		call("title", () -> dao.findAllSorted("draw", null));
		call("translated category", () -> dao.findAllSorted("anamnesis", null));
		call("translated title", () -> dao.findAllSorted("meal", null));
		call("translated field name", () -> dao.findAllSorted("food", null));
		call("unique name with category", () -> dao.findAllSorted("TRIAL-THREE - body - 2. inquiry", null));
		call("unique name without category", () -> dao.findAllSorted("trial-three - 4. inquiry sk", null));
	}

	@Test
	public void findByDepartmentActiveExcelSorted() throws Exception {
		call("all", () -> dao.findByDepartmentActiveExcelSorted(null, null, null, null, null));
		call("department, active", () -> dao.findByDepartmentActiveExcelSorted(DEPARTMENT_A, true, null, null, null));
		call("inactive, not on signup", () -> dao.findByDepartmentActiveExcelSorted(null, false, false, null, null));
		call("Excel", () -> dao.findByDepartmentActiveExcelSorted(null, null, null, true, null));
		call("not in Excel", () -> dao.findByDepartmentActiveExcelSorted(null, null, null, false, null));
		call("with values", () -> dao.findByDepartmentActiveExcelSorted(DEPARTMENT_B, null, null, null, true));
		call("without values", () -> dao.findByDepartmentActiveExcelSorted(null, null, null, null, false));
	}

	@Test
	public void findByParticipantsActiveSorted() throws Exception {
		call("all", () -> dao.findByParticipantsActiveSorted(null, null, null));
		call("trial, inquiries of all trials of its participants", () -> dao.findByParticipantsActiveSorted(TRIAL_1, null, null));
		call("trial, active, on signup", () -> dao.findByParticipantsActiveSorted(TRIAL_2, true, true));
		call("inactive", () -> dao.findByParticipantsActiveSorted(null, false, null));
	}

	@Test
	public void findByTrialActiveExcelProbandSorted() throws Exception {
		call("all", () -> dao.findByTrialActiveExcelProbandSorted(null, null, null, null, null));
		call("trial, active, not on signup", () -> dao.findByTrialActiveExcelProbandSorted(TRIAL_3, true, false, null, null));
		call("trial, Excel", () -> dao.findByTrialActiveExcelProbandSorted(TRIAL_3, null, null, true, null));
		call("trial, not in Excel", () -> dao.findByTrialActiveExcelProbandSorted(TRIAL_3, null, null, false, null));
		call("proband", () -> dao.findByTrialActiveExcelProbandSorted(null, null, null, null, PROBAND_ANNA));
	}

	// the unsorted list is in CriteriaUtilFinderTest too
	@Test
	public void findByTrialActiveJs() throws Exception {
		call("all, sorted", null, psf -> dao.findByTrialActiveJs(null, null, null, true, null, psf));
		call("trial, active, on signup, sorted", null, psf -> dao.findByTrialActiveJs(TRIAL_3, true, true, true, null, psf));
		call("with variable, sorted", null, psf -> dao.findByTrialActiveJs(null, null, null, true, true, psf));
		call("without variable, sorted", null, psf -> dao.findByTrialActiveJs(TRIAL_3, null, null, true, false, psf));
		call("trial, second page, sorted", psf(1, 2, null, true), psf -> dao.findByTrialActiveJs(TRIAL_3, null, null, true, null, psf));
		call("trial, first page by field name", psf(0, 3, "field.nameL10nKey", true), psf -> dao.findByTrialActiveJs(TRIAL_3, null, null, false, null, psf));
		call("trial, filtered by visit", psf(null, null, "id", true, "visits.token", "X3"), psf -> dao.findByTrialActiveJs(TRIAL_1, null, null, false, null, psf));
	}

	@Test
	public void findByTrialCategoryActiveJs() throws Exception {
		call("no category", null, psf -> dao.findByTrialCategoryActiveJs(null, null, null, null, false, null, psf));
		call("trial, empty category, sorted", null, psf -> dao.findByTrialCategoryActiveJs(TRIAL_3, "", null, null, true, null, psf));
		call("category, sorted", null, psf -> dao.findByTrialCategoryActiveJs(null, "body", null, null, true, null, psf));
		call("trial, category, active, not on signup", null, psf -> dao.findByTrialCategoryActiveJs(TRIAL_3, "body", true, false, false, null, psf));
		call("category, with variable, sorted", null, psf -> dao.findByTrialCategoryActiveJs(null, "body", null, null, true, true, psf));
		call("category, without variable, sorted", null, psf -> dao.findByTrialCategoryActiveJs(null, "body", null, null, true, false, psf));
		call("category, second page by id", psf(1, 2, "id", false), psf -> dao.findByTrialCategoryActiveJs(null, "body", null, null, false, null, psf));
	}

	@Test
	public void findByTrialCategoryPosition() throws Exception {
		call("no category", () -> dao.findByTrialCategoryPosition(null, null, null));
		call("trial, category, position", () -> dao.findByTrialCategoryPosition(TRIAL_3, "body", 2l));
		call("empty category, position", () -> dao.findByTrialCategoryPosition(null, "", 4l));
	}

	@Test
	public void findByTrialField() throws Exception {
		call("all, first page by id", psf(0, 4, "id", false), psf -> dao.findByTrialField(null, null, psf));
		call("trial, field", null, psf -> dao.findByTrialField(TRIAL_1, FIELD_INTEGER, psf));
		call("field", null, psf -> dao.findByTrialField(null, FIELD_SMOKER, psf));
		call("trial, filtered by title", psf(null, null, "id", true, "titleL10nKey", "meal"), psf -> dao.findByTrialField(TRIAL_3, null, psf));
	}

	@Test
	public void findByTrialJsVariableName() throws Exception {
		call("trial, variable", () -> dao.findByTrialJsVariableName(TRIAL_3, "weight"));
		call("variable", () -> dao.findByTrialJsVariableName(null, "weight"));
		call("no variable", () -> dao.findByTrialJsVariableName(null, null));
	}

	@Test
	public void findByTrialRef() throws Exception {
		call("all", () -> dao.findByTrialRef(null, null));
		call("trial, reference", () -> dao.findByTrialRef(TRIAL_3, "ref weight"));
		call("reference of another trial", () -> dao.findByTrialRef(TRIAL_2, "ref weight"));
	}

	@Test
	public void findCategories() throws Exception {
		call("no prefix", () -> dao.findCategories(null, null, null, null, null));
		call("trial, active, prefix", () -> dao.findCategories(TRIAL_1, "CAT", true, null, null));
		call("on signup, limit 1", () -> dao.findCategories(null, "", null, true, 1));
		call("none", () -> dao.findCategories(TRIAL_1, "ategory", null, null, null));
	}

	@Test
	public void findMaxPosition() throws Exception {
		call("no category", () -> dao.findMaxPosition(null, null));
		call("trial, empty category", () -> dao.findMaxPosition(TRIAL_3, ""));
		call("trial, category", () -> dao.findMaxPosition(TRIAL_3, "body"));
		call("none", () -> dao.findMaxPosition(TRIAL_1, "body"));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null));
		call("trial, active", () -> dao.getCount(TRIAL_3, true, null));
		call("not on signup", () -> dao.getCount(null, null, false));
	}

	@Test
	public void getCountByCategory() throws Exception {
		call("no category", () -> dao.getCount(null, null, null, null));
		call("trial, category, active, on signup", () -> dao.getCount(TRIAL_3, "body", true, true));
		call("empty category", () -> dao.getCount(TRIAL_3, "", null, null));
	}

	@Test
	public void getCountByVisit() throws Exception {
		call("without visits", () -> dao.getCountByVisit(null, null, null, null));
		call("trial, visit", () -> dao.getCountByVisit(TRIAL_1, VISIT_TRAVEL, null, null));
		call("trial, visit, active, on signup", () -> dao.getCountByVisit(TRIAL_1, VISIT_TRAVEL, true, true));
		call("visit, inactive", () -> dao.getCountByVisit(null, VISIT_1, false, null));
	}

	@Test
	public void getCountByCategoryVisit() throws Exception {
		call("no category, without visits", () -> dao.getCountByVisit(null, null, null, null, null));
		call("trial, category, visit", () -> dao.getCountByVisit(TRIAL_2, "body", VISIT_TRIAL_2, null, null));
		call("trial, category, without visits, active, on signup", () -> dao.getCountByVisit(TRIAL_3, "body", null, true, true));
		call("empty category", () -> dao.getCountByVisit(TRIAL_3, "", null, null, null));
	}

	@Test
	public void getVisitSlotCount() throws Exception {
		call("all", () -> dao.getVisitSlotCount(null, null, null));
		call("trial, active, on signup, two visits", () -> dao.getVisitSlotCount(TRIAL_1, true, true));
		call("trial, without visits", () -> dao.getVisitSlotCount(TRIAL_3, null, null));
	}

	@Test
	public void getCountByField() throws Exception {
		call("all", () -> dao.getCountByField(null));
		call("field", () -> dao.getCountByField(FIELD_SMOKER));
	}
}
