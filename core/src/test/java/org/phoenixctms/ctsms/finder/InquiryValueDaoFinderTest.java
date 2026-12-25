// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_SMOKER;
import static org.phoenixctms.ctsms.finder.FinderDataset.INQUIRY_NUTRITION;
import static org.phoenixctms.ctsms.finder.FinderDataset.INQUIRY_SMOKER_VISIT;
import static org.phoenixctms.ctsms.finder.FinderDataset.INQUIRY_WEIGHT;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BLINDED_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CARL;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_3;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_TRIAL_2;

import org.phoenixctms.ctsms.domain.InquiryValueDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InquiryValueDaoFinderTest extends FinderTestBase {

	private InquiryValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InquiryValueDao.class);
	}

	@Test
	public void findByProbandInquiry() throws Exception {
		call("all without a visit", () -> dao.findByProbandInquiry(null, null, null));
		call("proband, inquiry", () -> dao.findByProbandInquiry(PROBAND_ANNA, INQUIRY_WEIGHT, null));
		call("inquiry, visit", () -> dao.findByProbandInquiry(null, INQUIRY_SMOKER_VISIT, VISIT_TRIAL_2));
		call("proband, visit without values", () -> dao.findByProbandInquiry(PROBAND_ANNA, null, VISIT_1));
	}

	// the inquiries with the value of the proband, or without a value
	@Test
	public void findByProbandTrialActiveJs() throws Exception {
		call("no visit", null, psf -> dao.findByProbandTrialActiveJs(PROBAND_ANNA, TRIAL_3, null, null, null, false, null, psf));
		call("sorted", null, psf -> dao.findByProbandTrialActiveJs(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, psf));
		call("proband without values, active, on signup, sorted", null, psf -> dao.findByProbandTrialActiveJs(PROBAND_BERTA, TRIAL_3, null, true, true, true, null, psf));
		call("visit, sorted", null, psf -> dao.findByProbandTrialActiveJs(PROBAND_ANNA, TRIAL_2, VISIT_TRIAL_2, null, null, true, null, psf));
		call("with variable, sorted", null, psf -> dao.findByProbandTrialActiveJs(PROBAND_ANNA, TRIAL_3, null, null, null, true, true, psf));
		call("not on signup, without variable, sorted", null, psf -> dao.findByProbandTrialActiveJs(PROBAND_ANNA, TRIAL_3, null, null, false, true, false, psf));
		call("second page, sorted", psf(1, 1, null, true), psf -> dao.findByProbandTrialActiveJs(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, psf));
		call("visit, filtered by field", psf(null, null, "id", true, "field.fieldType", "SELECT_ONE_DROPDOWN"),
				psf -> dao.findByProbandTrialActiveJs(PROBAND_ANNA, TRIAL_2, VISIT_TRIAL_2, null, null, true, null, psf));
		call("visit, filtered by visit", psf(null, null, "id", true, "visits.token", "V1"),
				psf -> dao.findByProbandTrialActiveJs(PROBAND_ANNA, TRIAL_2, VISIT_TRIAL_2, null, null, true, null, psf));
		call("filtered by field, by id", psf(null, null, "id", false, "field.nameL10nKey", "smoker"),
				psf -> dao.findByProbandTrialActiveJs(PROBAND_ANNA, TRIAL_3, null, null, null, false, null, psf));
	}

	@Test
	public void findByProbandTrialActiveJsField() throws Exception {
		call("no query, sorted", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, null, psf));
		call("empty query", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, false, null, "", psf));
		call("title, sorted", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, "DRAW", psf));
		call("external id, sorted", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, "inq-1", psf));
		call("name of the field, not where an external id is shown, sorted", null,
				psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, "inquiry", psf));
		call("title of the field, sorted", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, "in kg", psf));
		call("external id of the field, sorted", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, "hl7", psf));
		call("translated name of the field, sorted", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, "food", psf));
		call("translated title, sorted", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, "meal", psf));
		call("active, on signup, with variable, query, sorted", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, true, true, true, true, "kg", psf));
		call("without variable, query, sorted", null, psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, false, "inquiry", psf));
		call("query, second page by field name", psf(1, 1, "field.nameL10nKey", true),
				psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, false, null, "inquiry", psf));
		call("query, filtered by field, sorted", psf(null, null, null, true, "field.fieldType", "FLOAT"),
				psf -> dao.findByProbandTrialActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, true, null, "inquiry", psf));
	}

	@Test
	public void findByProbandTrialCategoryActiveJs() throws Exception {
		call("category", null, psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_ANNA, TRIAL_3, "body", null, null, null, false, null, psf));
		call("no category, sorted", null, psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_ANNA, TRIAL_3, null, null, null, null, true, null, psf));
		call("proband without values, active, on signup, sorted", null,
				psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_BERTA, TRIAL_3, "body", null, true, true, true, null, psf));
		call("visit, sorted", null, psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_ANNA, TRIAL_2, "body", VISIT_TRIAL_2, null, null, true, null, psf));
		call("empty category, with variable, sorted", null, psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_ANNA, TRIAL_3, "", null, null, null, true, true, psf));
		call("not on signup, without variable, sorted", null, psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_ANNA, TRIAL_3, "body", null, null, false, true, false, psf));
		call("second page, sorted", psf(1, 1, null, true), psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_ANNA, TRIAL_3, "body", null, null, null, true, null, psf));
		call("visit, filtered by field", psf(null, null, "id", true, "field.fieldType", "SELECT_ONE_DROPDOWN"),
				psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_ANNA, TRIAL_2, "body", VISIT_TRIAL_2, null, null, true, null, psf));
		call("visit, filtered by visit", psf(null, null, "id", true, "visits.token", "V1"),
				psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_ANNA, TRIAL_2, "body", VISIT_TRIAL_2, null, null, true, null, psf));
		call("filtered by field, by id", psf(null, null, "id", false, "field.nameL10nKey", "smoker"),
				psf -> dao.findByProbandTrialCategoryActiveJs(PROBAND_ANNA, TRIAL_3, "body", null, null, null, false, null, psf));
	}

	@Test
	public void findByProbandTrialCategoryActiveJsField() throws Exception {
		call("category, no query, sorted", null, psf -> dao.findByProbandTrialCategoryActiveJsField(PROBAND_ANNA, TRIAL_3, "body", null, null, null, true, null, null, psf));
		call("no category, translated title", null, psf -> dao.findByProbandTrialCategoryActiveJsField(PROBAND_ANNA, TRIAL_3, null, null, null, null, false, null, "meal", psf));
		call("empty category, title, with variable, sorted", null,
				psf -> dao.findByProbandTrialCategoryActiveJsField(PROBAND_ANNA, TRIAL_3, "", null, true, true, true, true, "draw", psf));
		call("category, external id of the field, without variable", null,
				psf -> dao.findByProbandTrialCategoryActiveJsField(PROBAND_ANNA, TRIAL_3, "body", null, null, null, false, false, "hl7", psf));
		call("visit, category, query, sorted", null,
				psf -> dao.findByProbandTrialCategoryActiveJsField(PROBAND_BLINDED_B, TRIAL_2, "body", VISIT_TRIAL_2, null, null, true, null, "hl7", psf));
		call("category, query, first page by field name", psf(0, 1, "field.nameL10nKey", false),
				psf -> dao.findByProbandTrialCategoryActiveJsField(PROBAND_ANNA, TRIAL_3, "body", null, null, null, false, null, "i", psf));
	}

	@Test
	public void findByTrialActiveProbandField() throws Exception {
		call("all", () -> dao.findByTrialActiveProbandField(null, null, null, null, null));
		call("trial", () -> dao.findByTrialActiveProbandField(TRIAL_3, null, null, null, null));
		call("active, proband", () -> dao.findByTrialActiveProbandField(null, true, null, PROBAND_ANNA, null));
		call("not on signup", () -> dao.findByTrialActiveProbandField(null, null, false, null, null));
		call("field", () -> dao.findByTrialActiveProbandField(null, null, null, null, FIELD_SMOKER));
		call("proband", () -> dao.findByTrialActiveProbandField(null, null, null, PROBAND_CARL, null));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("inquiry", () -> dao.getCount(INQUIRY_NUTRITION));
	}

	@Test
	public void getCountByTrial() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null));
		call("trial", () -> dao.getCount(TRIAL_3, null, null, null));
		call("active, proband", () -> dao.getCount(null, true, null, PROBAND_ANNA));
		call("on signup", () -> dao.getCount(null, null, true, null));
	}

	@Test
	public void getCountByTrialCategory() throws Exception {
		call("no category", () -> dao.getCount(null, null, null, null, null));
		call("empty category, inactive", () -> dao.getCount(null, "", false, null, null));
		call("trial, category, active, on signup, proband", () -> dao.getCount(TRIAL_3, "body", true, true, PROBAND_ANNA));
	}

	@Test
	public void getCountByInquiryVisit() throws Exception {
		call("all without a visit", () -> dao.getCountByInquiryVisit(null, null));
		call("inquiry", () -> dao.getCountByInquiryVisit(INQUIRY_WEIGHT, null));
		call("inquiry, visit", () -> dao.getCountByInquiryVisit(INQUIRY_SMOKER_VISIT, VISIT_TRIAL_2));
	}

	@Test
	public void getCountByVisit() throws Exception {
		call("all without a visit", () -> dao.getCountByVisit(null, null, null, null, null));
		call("trial, visit, proband", () -> dao.getCountByVisit(TRIAL_2, VISIT_TRIAL_2, null, null, PROBAND_ANNA));
		call("active", () -> dao.getCountByVisit(null, null, true, null, null));
		call("not on signup", () -> dao.getCountByVisit(null, null, null, false, null));
	}

	@Test
	public void getCountByCategoryVisit() throws Exception {
		call("no category", () -> dao.getCountByVisit(null, null, null, null, null, null));
		call("trial, category, visit", () -> dao.getCountByVisit(TRIAL_2, "body", VISIT_TRIAL_2, null, null, null));
		call("empty category, active, on signup, proband", () -> dao.getCountByVisit(null, "", null, true, true, PROBAND_CARL));
	}

	@Test
	public void getCountField() throws Exception {
		call("no query", () -> dao.getCountField(TRIAL_3, null, null, null, PROBAND_ANNA, null));
		call("query", () -> dao.getCountField(TRIAL_3, null, null, null, PROBAND_ANNA, "inquiry"));
		call("visit", () -> dao.getCountField(TRIAL_2, VISIT_TRIAL_2, null, null, PROBAND_ANNA, ""));
		call("active, on signup, query", () -> dao.getCountField(TRIAL_3, null, true, true, PROBAND_BERTA, "kg"));
		callFails("no trial", NullPointerException.class, () -> dao.getCountField(null, null, null, null, PROBAND_ANNA, null));
		callFails("no proband", NullPointerException.class, () -> dao.getCountField(TRIAL_3, null, null, null, null, null));
	}

	@Test
	public void getCountFieldByCategory() throws Exception {
		call("no category", () -> dao.getCountField(TRIAL_3, null, null, null, null, PROBAND_ANNA, null));
		call("empty category, query", () -> dao.getCountField(TRIAL_3, "", null, null, null, PROBAND_ANNA, "draw"));
		call("category, visit", () -> dao.getCountField(TRIAL_2, "body", VISIT_TRIAL_2, null, null, PROBAND_ANNA, null));
		call("category, active, on signup, query", () -> dao.getCountField(TRIAL_3, "body", null, true, true, PROBAND_ANNA, "kg"));
		callFails("no trial, category", NullPointerException.class, () -> dao.getCountField(null, "body", null, null, null, PROBAND_ANNA, null));
		callFails("no proband", NullPointerException.class, () -> dao.getCountField(TRIAL_3, "body", null, null, null, null, null));
	}

	@Test
	public void getCountByField() throws Exception {
		call("all", () -> dao.getCountByField(null));
		call("field", () -> dao.getCountByField(FIELD_SMOKER));
	}
}
