// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CARL;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_REX;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROPERTY_TRIAL_ID;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_SIGNUP;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_STATUS_INITIAL;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.getRestrictionId;
import static org.phoenixctms.ctsms.finder.FinderDataset.getTieId;

import java.util.ArrayList;
import java.util.List;

import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.PaymentMethod;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class TrialDaoFinderTest extends FinderTestBase {

	private TrialDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(TrialDao.class);
	}

	private static CriterionInstantVO criterion(long position, CriterionTie tie, long value) {
		CriterionInstantVO criterion = new CriterionInstantVO();
		criterion.setPosition(position);
		criterion.setTieId(tie != null ? getTieId(tie) : null);
		criterion.setPropertyId(PROPERTY_TRIAL_ID);
		criterion.setRestrictionId(getRestrictionId(CriterionRestriction.EQ));
		criterion.setLongValue(value);
		return criterion;
	}

	private static CriteriaInstantVO getCriteria() {
		CriteriaInstantVO criteria = new CriteriaInstantVO();
		criteria.setCriterions(new ArrayList<CriterionInstantVO>(List.of(criterion(1, null, TRIAL_1), criterion(2, CriterionTie.OR, TRIAL_SIGNUP))));
		return criteria;
	}

	@Test
	public void findByCriteria() throws Exception {
		// the query builder (QueryUtil) gets tests of its own, these are only its way through the DAO
		call("two criterions, no page", null, psf -> dao.findByCriteria(getCriteria(), psf));
		call("two criterions, second page by id", psf(1, 1, "id", false), psf -> dao.findByCriteria(getCriteria(), psf));
	}

	@Test
	public void getCountByCriteria() throws Exception {
		call("two criterions", null, psf -> dao.getCountByCriteria(getCriteria(), psf));
	}

	@Test
	public void findByIdDepartment() throws Exception {
		call("all, second page by name", psf(2, 2, "name", true), psf -> dao.findByIdDepartment(null, null, psf));
		call("id or department", null, psf -> dao.findByIdDepartment(TRIAL_2, DEPARTMENT_A, psf));
	}

	@Test
	public void findByDepartmentPayoffs() throws Exception {
		call("all, second page by name", psf(2, 2, "name", true), psf -> dao.findByDepartmentPayoffs(null, null, psf));
		call("payoffs", null, psf -> dao.findByDepartmentPayoffs(null, true, psf));
		call("department, no payoffs", null, psf -> dao.findByDepartmentPayoffs(DEPARTMENT_A, false, psf));
		// returns all trials to a member of any trial, as the condition does not refer to the trial of the row:
		setUser(USER_A, STAFF_2);
		call("department or team member", null, psf -> dao.findByDepartmentPayoffs(DEPARTMENT_B, null, psf));
		// with a profile for the trials of a team member only:
		setUser(USER_B, STAFF_2);
		call("team member only", null, psf -> dao.findByDepartmentPayoffs(DEPARTMENT_B, null, psf));
	}

	@Test
	public void findByEcrfs() throws Exception {
		call("all, first page by name", psf(0, 1, "name", false), psf -> dao.findByEcrfs(null, false, psf));
		call("with charge", null, psf -> dao.findByEcrfs(null, true, psf));
		call("department", null, psf -> dao.findByEcrfs(DEPARTMENT_B, false, psf));
		setUser(USER_A, STAFF_2);
		call("department or team member", null, psf -> dao.findByEcrfs(DEPARTMENT_B, false, psf));
		// with a profile for the trials of a team member only:
		setUser(USER_B, STAFF_2);
		call("team member only", null, psf -> dao.findByEcrfs(DEPARTMENT_B, false, psf));
	}

	@Test
	public void findBySignup() throws Exception {
		call("all, second page by name", psf(1, 1, "name", true), psf -> dao.findBySignup(null, false, psf));
		call("department", null, psf -> dao.findBySignup(DEPARTMENT_B, false, psf));
		call("also without signup inquiries", null, psf -> dao.findBySignup(null, true, psf));
		call("filtered by status", psf(0, 5, "name", true, "status.id", Long.toString(TRIAL_STATUS_INITIAL)), psf -> dao.findBySignup(null, false, psf));
	}

	@Test
	public void findByStaffCoursesSorted() throws Exception {
		// two of the courses are of the same trial:
		call("person", () -> dao.findByStaffCoursesSorted(STAFF_1, null));
		call("person, relevant for courses", () -> dao.findByStaffCoursesSorted(STAFF_1, true));
		call("person, not relevant for courses", () -> dao.findByStaffCoursesSorted(STAFF_1, false));
	}

	@Test
	public void findByInquiryValuesProbandSorted() throws Exception {
		// trials 1 and 2 are open for values, trial 3 is not:
		call("proband with values in trial 3", () -> dao.findByInquiryValuesProbandSorted(null, PROBAND_CARL, null, null));
		call("proband without values", () -> dao.findByInquiryValuesProbandSorted(null, PROBAND_REX, null, null));
		call("department", () -> dao.findByInquiryValuesProbandSorted(DEPARTMENT_A, PROBAND_CARL, null, null));
		// has a value of an inactive inquiry in trial 3:
		call("active", () -> dao.findByInquiryValuesProbandSorted(null, PROBAND_BERTA, true, null));
		call("not active", () -> dao.findByInquiryValuesProbandSorted(null, PROBAND_BERTA, false, null));
		call("active, signup", () -> dao.findByInquiryValuesProbandSorted(null, PROBAND_CARL, true, true));
	}

	@Test
	public void findByParticipatingProbandSorted() throws Exception {
		call("two trials", () -> dao.findByParticipatingProbandSorted(PROBAND_ANNA));
		call("none", () -> dao.findByParticipatingProbandSorted(PROBAND_CARL));
	}

	@Test
	public void findByReimbursementProbandSorted() throws Exception {
		// two of the payments are of the same trial:
		call("proband", () -> dao.findByReimbursementProbandSorted(PROBAND_ANNA, null, null, null));
		call("method", () -> dao.findByReimbursementProbandSorted(PROBAND_ANNA, PaymentMethod.WIRE_TRANSFER, null, null));
		call("cost type, paid", () -> dao.findByReimbursementProbandSorted(PROBAND_ANNA, null, "travel", true));
		call("cost type, not paid", () -> dao.findByReimbursementProbandSorted(PROBAND_ANNA, null, "travel", false));
		call("other cost type", () -> dao.findByReimbursementProbandSorted(PROBAND_ANNA, null, "food", null));
	}

	@Test
	public void findByProbandAliasFormatNotEmpty() throws Exception {
		call("two", () -> dao.findByProbandAliasFormatNotEmpty());
	}

	@Test
	public void getCount() throws Exception {
		call("department", () -> dao.getCount(DEPARTMENT_A));
	}
}
