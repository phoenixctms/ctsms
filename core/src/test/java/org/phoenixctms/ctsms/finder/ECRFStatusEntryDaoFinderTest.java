// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_EVENTS;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_MEDICATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_SCREENING;
import static org.phoenixctms.ctsms.finder.FinderDataset.ECRF_STATUS_VERIFIED;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.VISIT_2;

import org.phoenixctms.ctsms.domain.ECRFStatusEntryDao;
import org.phoenixctms.ctsms.domain.ECRFStatusEntryDaoImpl;
import org.phoenixctms.ctsms.enumeration.ECRFValidationStatus;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ECRFStatusEntryDaoFinderTest extends FinderTestBase {

	private ECRFStatusEntryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ECRFStatusEntryDao.class);
	}

	@Test
	public void findByListEntryEcrfVisit() throws Exception {
		call("no visit", () -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_SCREENING, null, null));
		call("visit", () -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_EVENTS, VISIT_2, null));
		call("visit, repeat index", () -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l));
		call("repeatable, no repeat index", () -> dao.findByListEntryEcrfVisit(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, null));
	}

	@Test
	public void findByTrialListEntryDoneValidatedReviewVerified() throws Exception {
		call("all", null, psf -> dao.findByTrialListEntryDoneValidatedReviewVerified(null, null, null, null, null, null, psf));
		call("trial, second page by time", psf(2, 2, "modifiedTimestamp", true), psf -> dao.findByTrialListEntryDoneValidatedReviewVerified(TRIAL_1, null, null, null, null, null, psf));
		call("trial, done", null, psf -> dao.findByTrialListEntryDoneValidatedReviewVerified(TRIAL_1, null, true, null, null, null, psf));
		call("trial, not validated", null, psf -> dao.findByTrialListEntryDoneValidatedReviewVerified(TRIAL_1, null, null, false, null, null, psf));
		call("list entry, review", null, psf -> dao.findByTrialListEntryDoneValidatedReviewVerified(null, LIST_ENTRY_ANNA, null, null, true, null, psf));
		call("list entry, not verified", null, psf -> dao.findByTrialListEntryDoneValidatedReviewVerified(null, LIST_ENTRY_ANNA, null, null, null, false, psf));
		call("trial, done, filtered by proband", psf(null, null, "id", true, "listEntry.proband.id", String.valueOf(PROBAND_BERTA)),
				psf -> dao.findByTrialListEntryDoneValidatedReviewVerified(TRIAL_1, null, true, null, null, null, psf));
	}

	@Test
	public void findToSign() throws Exception {
		call("no identity", psf(0, 10, "id", true), psf -> dao.findToSign(null, null, null, psf));
		call("identity without permission to sign", null, psf -> dao.findToSign(STAFF_2, null, null, psf));
		call("all trials", null, psf -> dao.findToSign(STAFF_1, null, null, psf));
		call("trial, second page by time", psf(1, 1, "modifiedTimestamp", true), psf -> dao.findToSign(STAFF_1, TRIAL_1, null, psf));
		call("site of the proband", null, psf -> dao.findToSign(STAFF_1, null, DEPARTMENT_B, psf));
		call("trial, site of the proband", psf(null, null, "listEntry.proband.id", true), psf -> dao.findToSign(STAFF_1, TRIAL_2, DEPARTMENT_A, psf));
	}

	@Test
	public void findByTrialListEntryEcrfVisitValidationStatus() throws Exception {
		call("all", null, psf -> dao.findByTrialListEntryEcrfVisitValidationStatus(null, null, null, null, null, null, psf));
		call("trial, failed", null, psf -> dao.findByTrialListEntryEcrfVisitValidationStatus(TRIAL_1, null, null, null, null, ECRFValidationStatus.FAILED, psf));
		call("list entry, second page by time", psf(1, 1, "modifiedTimestamp", true),
				psf -> dao.findByTrialListEntryEcrfVisitValidationStatus(null, LIST_ENTRY_ANNA, null, null, null, ECRFValidationStatus.OK, psf));
		call("eCRF without visit", null, psf -> dao.findByTrialListEntryEcrfVisitValidationStatus(TRIAL_1, null, ECRF_SCREENING, null, null, null, psf));
		call("eCRF, visit, all repeat indexes", null, psf -> dao.findByTrialListEntryEcrfVisitValidationStatus(TRIAL_1, null, ECRF_MEDICATION, VISIT_1, null, null, psf));
		call("eCRF, visit, repeat index", null, psf -> dao.findByTrialListEntryEcrfVisitValidationStatus(TRIAL_1, null, ECRF_MEDICATION, VISIT_1, 0l, null, psf));
		call("visit without eCRF", null, psf -> dao.findByTrialListEntryEcrfVisitValidationStatus(null, LIST_ENTRY_ANNA, null, VISIT_2, null, null, psf));
	}

	@Test
	public void getCountByListEntryEcrfVisit() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null, null, null, null, null, null, null));
		call("list entry", () -> dao.getCount(LIST_ENTRY_ANNA, null, null, null, null, null, null, null, null, null));
		call("eCRF without visit", () -> dao.getCount(null, ECRF_SCREENING, null, null, null, null, null, null, null, null));
		call("eCRF, visit, all repeat indexes", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, null, null, null, null, null, null, null));
		call("eCRF, visit, repeat index", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1, 1l, null, null, null, null, null, null));
		call("status", () -> dao.getCount(LIST_ENTRY_ANNA, null, null, null, ECRF_STATUS_VERIFIED, null, null, null, null, null));
		call("value lockdown", () -> dao.getCount(LIST_ENTRY_ANNA, null, null, null, null, true, null, null, null, null));
		call("not done", () -> dao.getCount(LIST_ENTRY_ANNA, null, null, null, null, null, false, null, null, null));
		call("validated", () -> dao.getCount(LIST_ENTRY_ANNA, null, null, null, null, null, null, true, null, null));
		call("not in review", () -> dao.getCount(LIST_ENTRY_ANNA, null, null, null, null, null, null, null, false, null));
		call("verified", () -> dao.getCount(LIST_ENTRY_ANNA, null, null, null, null, null, null, null, null, true));
	}

	@Test
	public void getCountByListEntryEcrf() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null, null, null, null, null));
		call("list entry, eCRF, all visits", () -> dao.getCount(LIST_ENTRY_ANNA, ECRF_EVENTS, null, null, null, null, null, null));
		call("eCRF, status", () -> dao.getCount(null, ECRF_EVENTS, ECRF_STATUS_VERIFIED, null, null, null, null, null));
		call("list entry, value lockdown, verified", () -> dao.getCount(LIST_ENTRY_ANNA, null, null, true, null, null, null, true));
	}

	@Test
	public void getMaxRepeatIndex() throws Exception {
		call("visit", () -> dao.getMaxRepeatIndex(null, ECRF_MEDICATION, VISIT_1));
		call("list entry, visit", () -> dao.getMaxRepeatIndex(LIST_ENTRY_ANNA, ECRF_MEDICATION, VISIT_1));
		call("list entry without entries", () -> dao.getMaxRepeatIndex(LIST_ENTRY_BERTA, ECRF_MEDICATION, VISIT_1));
		call("not repeatable, no visit", () -> dao.getMaxRepeatIndex(LIST_ENTRY_ANNA, ECRF_SCREENING, null));
	}

	private ECRFStatusEntryDaoImpl getDaoImpl() throws Exception {
		return getDaoImpl(ECRFStatusEntryDao.class, ECRFStatusEntryDaoImpl.class);
	}

	@Test
	public void findTrialProgressStatusRows() throws Exception {
		ECRFStatusEntryDaoImpl dao = getDaoImpl();
		call("all", () -> dao.findTrialProgressStatusRows(null, null));
		call("trial", () -> dao.findTrialProgressStatusRows(TRIAL_1, null));
		call("trial, department", () -> dao.findTrialProgressStatusRows(TRIAL_2, DEPARTMENT_A));
		call("department", () -> dao.findTrialProgressStatusRows(null, DEPARTMENT_B));
	}
}
