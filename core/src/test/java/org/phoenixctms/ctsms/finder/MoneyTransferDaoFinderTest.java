// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.BANK_ACCOUNT;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA_MARIA;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;

import java.util.Collection;

import org.phoenixctms.ctsms.domain.MoneyTransferDao;
import org.phoenixctms.ctsms.enumeration.PaymentMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class MoneyTransferDaoFinderTest extends FinderTestBase {

	private MoneyTransferDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(MoneyTransferDao.class);
	}

	@Test
	public void findByProbandNoTrialMethodCostTypePaid() throws Exception {
		call("proband", () -> dao.findByProbandNoTrialMethodCostTypePaid(PROBAND_ANNA, null, null, null));
		call("method", () -> dao.findByProbandNoTrialMethodCostTypePaid(PROBAND_ANNA, PaymentMethod.PETTY_CASH, null, null));
		call("cost type, not paid", () -> dao.findByProbandNoTrialMethodCostTypePaid(PROBAND_ANNA, null, "MEALS 2", false));
		call("empty cost type, paid", () -> dao.findByProbandNoTrialMethodCostTypePaid(PROBAND_ANNA, null, "", true));
	}

	@Test
	public void findByProbandTrialMethodCostTypePaidPerson() throws Exception {
		call("all, second page by amount", psf(4, 4, "amount", false), psf -> dao.findByProbandTrialMethodCostTypePaidPerson(null, null, null, null, null, null, null, null, psf));
		call("trial department, or no trial", null, psf -> dao.findByProbandTrialMethodCostTypePaidPerson(DEPARTMENT_B, null, null, null, null, null, null, null, psf));
		call("trial department, trial", null, psf -> dao.findByProbandTrialMethodCostTypePaidPerson(DEPARTMENT_A, TRIAL_1, null, null, null, null, null, null, psf));
		call("trial, method, paid", null, psf -> dao.findByProbandTrialMethodCostTypePaidPerson(null, TRIAL_1, null, null, PaymentMethod.PETTY_CASH, null, true, null, psf));
		call("proband department", null, psf -> dao.findByProbandTrialMethodCostTypePaidPerson(null, null, DEPARTMENT_B, null, null, null, null, null, psf));
		call("trial, proband, cost type", null, psf -> dao.findByProbandTrialMethodCostTypePaidPerson(null, TRIAL_1, null, PROBAND_ANNA, null, "travel", null, null, psf));
		call("trial, animals", null, psf -> dao.findByProbandTrialMethodCostTypePaidPerson(null, TRIAL_1, null, null, null, null, null, false, psf));
		call("trial department, persons, filtered by trial and proband", psf(null, null, "id", true, "trial.name", "one", "proband.id", "1001"),
				psf -> dao.findByProbandTrialMethodCostTypePaidPerson(DEPARTMENT_A, null, null, null, null, null, null, true, psf));
		setUser(USER_A, STAFF_2);
		call("team member, trial department", null, psf -> dao.findByProbandTrialMethodCostTypePaidPerson(DEPARTMENT_B, null, null, null, null, null, null, null, psf));
		call("team member, trial", null, psf -> dao.findByProbandTrialMethodCostTypePaidPerson(null, TRIAL_2, null, null, null, null, null, null, psf));
		setUser(USER_B, STAFF_2);
		call("only as team member, trial department", null, psf -> dao.findByProbandTrialMethodCostTypePaidPerson(DEPARTMENT_B, null, null, null, null, null, null, null, psf));
	}

	@Test
	public void findCostTypes() throws Exception {
		call("all", () -> dao.findCostTypes(null, null, null, null, null, null));
		call("trial department, or no trial", () -> dao.findCostTypes(DEPARTMENT_B, null, null, null, null, null));
		call("trial department, trial, prefix", () -> dao.findCostTypes(DEPARTMENT_A, TRIAL_1, null, null, "TRA", null));
		call("trial", () -> dao.findCostTypes(null, TRIAL_1, null, null, null, null));
		call("proband department", () -> dao.findCostTypes(null, null, DEPARTMENT_B, null, "", null));
		call("proband department, proband, limit 2", () -> dao.findCostTypes(null, null, DEPARTMENT_A, PROBAND_ANNA, null, 2));
		call("trial department, proband department", () -> dao.findCostTypes(DEPARTMENT_B, null, DEPARTMENT_A, null, null, null));
		call("trial, proband", () -> dao.findCostTypes(null, TRIAL_1, null, PROBAND_ANNA_MARIA, null, null));
		setUser(USER_A, STAFF_2);
		call("team member, trial department", () -> dao.findCostTypes(DEPARTMENT_B, null, null, null, null, null));
	}

	@Test
	public void getCostTypeCount() throws Exception {
		call("all", () -> dao.getCostTypeCount(null, null));
		call("proband", () -> dao.getCostTypeCount(PROBAND_ANNA, null));
		call("trial, one of them empty", () -> dao.getCostTypeCount(null, TRIAL_1));
	}

	@Test
	public void getCostTypeCountByCostType() throws Exception {
		call("cost type in two spellings", () -> dao.getCostTypeCount(null, null, "travel"));
		call("trial, cost type", () -> dao.getCostTypeCount(null, TRIAL_1, "food"));
		call("no cost type, null and empty", () -> dao.getCostTypeCount(null, null, null));
		call("proband, empty cost type", () -> dao.getCostTypeCount(PROBAND_ANNA, null, ""));
	}

	// sorted by the finder, not by its statement
	private static String inOrder(Collection<String> costTypes) {
		return String.join(" | ", costTypes);
	}

	@Test
	public void getCostTypes() throws Exception {
		call("all, numbers in order", () -> inOrder(dao.getCostTypes(null, null, null, null, null)));
		call("trial department, method", () -> inOrder(dao.getCostTypes(DEPARTMENT_A, null, null, null, PaymentMethod.PETTY_CASH)));
		call("proband", () -> inOrder(dao.getCostTypes(null, null, null, PROBAND_ANNA, null)));
		call("trial", () -> inOrder(dao.getCostTypes(null, TRIAL_1, null, null, null)));
	}

	@Test
	public void getCostTypesNoTrial() throws Exception {
		call("proband", () -> inOrder(dao.getCostTypesNoTrial(PROBAND_ANNA, null)));
		call("proband, method", () -> inOrder(dao.getCostTypesNoTrial(PROBAND_ANNA, PaymentMethod.WIRE_TRANSFER)));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null, null, null));
		call("trial, proband, method", () -> dao.getCount(TRIAL_1, PROBAND_ANNA, null, PaymentMethod.WIRE_TRANSFER, null, null));
		call("bank account", () -> dao.getCount(null, null, BANK_ACCOUNT, null, null, null));
		call("cost type, paid", () -> dao.getCount(null, null, null, null, "travel", true));
		call("empty cost type, not paid", () -> dao.getCount(null, null, null, null, "", false));
	}
}
