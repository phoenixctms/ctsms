// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.*;

import java.util.ArrayList;
import java.util.List;

import org.phoenixctms.ctsms.domain.ProbandDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.PaymentMethod;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandDaoFinderTest extends FinderTestBase {

	private ProbandDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandDao.class);
	}

	@Test
	public void getCountByAlias() throws Exception {
		call("persons of a trial", () -> dao.getCountByAlias(TRIAL_1, true, "P-%"));
		call("persons", () -> dao.getCountByAlias(null, true, "P-%"));
		call("animals of a trial", () -> dao.getCountByAlias(TRIAL_1, false, "T-%"));
		call("animals", () -> dao.getCountByAlias(null, false, "T-%"));
	}

	@Test
	public void getCountByAliasRegex() throws Exception {
		call("persons of a trial", () -> dao.getCountByAliasRegex(TRIAL_1, true, "^P-0+[12]$"));
		call("persons", () -> dao.getCountByAliasRegex(null, true, "^P-\\d+$"));
		call("animals of a trial", () -> dao.getCountByAliasRegex(TRIAL_1, false, "^T-"));
		call("animals, case", () -> dao.getCountByAliasRegex(null, false, "^t-"));
	}

	@Test
	public void findByMaxAlias() throws Exception {
		call("persons of a trial", () -> dao.findByMaxAlias(TRIAL_1, true, "P-%"));
		call("persons", () -> dao.findByMaxAlias(null, true, "P-%"));
		call("animals of a trial", () -> dao.findByMaxAlias(TRIAL_1, false, "T-%"));
		call("animals", () -> dao.findByMaxAlias(null, false, "T-%"));
		call("none", () -> dao.findByMaxAlias(null, true, "X-%"));
	}

	@Test
	public void findByMaxAliasRegex() throws Exception {
		call("persons of a trial", () -> dao.findByMaxAliasRegex(TRIAL_1, true, "^P-"));
		call("persons", () -> dao.findByMaxAliasRegex(null, true, "^P-"));
		call("animals of a trial", () -> dao.findByMaxAliasRegex(TRIAL_1, false, "^T-"));
		call("animals", () -> dao.findByMaxAliasRegex(null, false, "^T-"));
	}

	private static CriterionInstantVO criterion(long position, CriterionTie tie, Long propertyId, CriterionRestriction restriction, Long longValue, boolean booleanValue) {
		CriterionInstantVO criterion = new CriterionInstantVO();
		criterion.setPosition(position);
		criterion.setTieId(tie != null ? getTieId(tie) : null);
		criterion.setPropertyId(propertyId);
		criterion.setRestrictionId(restriction != null ? getRestrictionId(restriction) : null);
		criterion.setLongValue(longValue);
		criterion.setBooleanValue(booleanValue);
		return criterion;
	}

	private static CriteriaInstantVO criteria(CriterionInstantVO... criterions) {
		CriteriaInstantVO criteria = new CriteriaInstantVO();
		criteria.setCriterions(new ArrayList<CriterionInstantVO>(List.of(criterions)));
		return criteria;
	}

	private static CriteriaInstantVO getPersonsOfDepartment() {
		return criteria(criterion(1, null, PROPERTY_PROBAND_PERSON, CriterionRestriction.EQ, null, true),
				criterion(2, CriterionTie.AND, PROPERTY_PROBAND_DEPARTMENT, CriterionRestriction.EQ, DEPARTMENT_A, false));
	}

	// the query builder (QueryUtil) gets tests of its own, these are only its way through the DAO
	@Test
	public void findByCriteria() throws Exception {
		call("two criterions, no page", null, psf -> dao.findByCriteria(getPersonsOfDepartment(), psf));
		call("two criterions, second page by id", psf(2, 2, "id", true), psf -> dao.findByCriteria(getPersonsOfDepartment(), psf));
		call("union", psf(null, null, "id", false),
				psf -> dao.findByCriteria(criteria(criterion(1, null, PROPERTY_PROBAND_ID, CriterionRestriction.EQ, PROBAND_REX, false),
						criterion(2, CriterionTie.UNION, null, null, null, false),
						criterion(3, null, PROPERTY_PROBAND_ID, CriterionRestriction.EQ, PROBAND_ANNA, false)), psf));
	}

	@Test
	public void getCountByCriteria() throws Exception {
		call("two criterions", null, psf -> dao.getCountByCriteria(getPersonsOfDepartment(), psf));
		call("two criterions, page", psf(0, 1, null, true), psf -> dao.getCountByCriteria(getPersonsOfDepartment(), psf));
	}

	@Test
	public void findProbandDuplicatesByName() throws Exception {
		call("name, own site only", () -> dao.findProbandDuplicates("Anna", "Muster", null, null, null));
		call("name variants", () -> dao.findProbandDuplicates("Anna Maria", "Beispiel", null, null, null));
		call("name with diacritics", () -> dao.findProbandDuplicates("carl", "OZTURK", null, null, null));
		call("name, date of birth", () -> dao.findProbandDuplicates("Anna", "Muster", getDate("1980-01-02"), null, null));
		call("name, other date of birth", () -> dao.findProbandDuplicates("Anna", "Muster", getDate("1980-01-03"), null, null));
		call("name, excluded, limit 1", () -> dao.findProbandDuplicates("Anna", "Muster", null, PROBAND_ANNA, 1));
		call("last name only", () -> dao.findProbandDuplicates(null, "Muster", null, null, null));
		call("no name", () -> dao.findProbandDuplicates("", "", null, null, 2));
	}

	@Test
	public void findProbandDuplicatesByAlias() throws Exception {
		call("alias", () -> dao.findProbandDuplicates("p 001", null, null));
		call("alias, excluded", () -> dao.findProbandDuplicates("P-001", PROBAND_BLINDED_1, null));
		call("null", () -> dao.findProbandDuplicates(null, null, null));
		call("no alias, limit 2", () -> dao.findProbandDuplicates("", null, 2));
	}

	@Test
	public void findByInquiryValuesTrial() throws Exception {
		call("trial, no page", null, psf -> dao.findByInquiryValuesTrial(null, TRIAL_1, null, null, psf));
		call("department, active", null, psf -> dao.findByInquiryValuesTrial(DEPARTMENT_A, TRIAL_1, true, null, psf));
		call("inactive", null, psf -> dao.findByInquiryValuesTrial(null, TRIAL_1, false, null, psf));
		call("active on signup, first page by id", psf(0, 1, "id", true), psf -> dao.findByInquiryValuesTrial(null, TRIAL_1, null, true, psf));
	}

	@Test
	public void findByIdDepartment() throws Exception {
		call("all, by id", psf(null, null, "id", true), psf -> dao.findByIdDepartment(null, null, psf));
		call("department, no page", null, psf -> dao.findByIdDepartment(null, DEPARTMENT_B, psf));
		call("proband or department, by id descending", psf(0, 3, "id", false), psf -> dao.findByIdDepartment(PROBAND_ANNA, DEPARTMENT_B, psf));
		call("proband", null, psf -> dao.findByIdDepartment(PROBAND_ANNA, null, psf));
	}

	@Test
	public void findByMoneyTransferNoParticipation() throws Exception {
		call("trial", null, psf -> dao.findByMoneyTransferNoParticipation(TRIAL_1, null, null, null, null, false, null, psf));
		call("trial, total", null, psf -> dao.findByMoneyTransferNoParticipation(TRIAL_1, null, null, null, null, true, null, psf));
		call("department, method, paid, persons", null,
				psf -> dao.findByMoneyTransferNoParticipation(TRIAL_1, DEPARTMENT_A, PaymentMethod.PETTY_CASH, null, true, true, true, psf));
		call("cost type, animals", null, psf -> dao.findByMoneyTransferNoParticipation(TRIAL_1, null, null, "food", null, true, false, psf));
		call("total, by id descending", psf(0, 2, "id", false), psf -> dao.findByMoneyTransferNoParticipation(TRIAL_1, null, null, null, null, true, null, psf));
	}

	@Test
	public void findByPhysician() throws Exception {
		call("all", null, psf -> dao.findByPhysician(null, psf));
		call("physician, by rating", psf(1, 2, "rating", true), psf -> dao.findByPhysician(STAFF_1, psf));
	}

	@Test
	public void findToBeAutoDeleted() throws Exception {
		call("deadline today or passed", null, psf -> dao.findToBeAutoDeleted(NOW, null, null, null, null, null, true, psf));
		call("reminder a month ahead", null, psf -> dao.findToBeAutoDeleted(NOW, null, null, VariablePeriod.MONTH, null, null, true, psf));
		call("reminder a month ahead, not passed yet", null, psf -> dao.findToBeAutoDeleted(NOW, null, null, VariablePeriod.MONTH, null, null, false, psf));
		call("reminder 300 days ahead", null, psf -> dao.findToBeAutoDeleted(NOW, null, null, VariablePeriod.EXPLICIT, 300l, null, true, psf));
		call("department, category, delete", null,
				psf -> dao.findToBeAutoDeleted(NOW, DEPARTMENT_A, PROBAND_CATEGORY_DELETE, VariablePeriod.YEAR, null, true, true, psf));
		call("second page by id descending, filtered", psf(1, 2, "id", false, "person", "true"),
				psf -> dao.findToBeAutoDeleted(NOW, null, null, VariablePeriod.YEAR, null, null, true, psf));
		// all deadlines are within the 200 years, whatever day it is:
		call("today", null, psf -> dao.findToBeAutoDeleted(null, null, null, VariablePeriod.EXPLICIT, 73000l, false, true, psf));
	}

	@Test
	public void getChildrenCount() throws Exception {
		call("two children", () -> dao.getChildrenCount(PROBAND_ANNA));
		call("none", () -> dao.getChildrenCount(PROBAND_BERTA));
	}

	@Test
	public void getParentsCount() throws Exception {
		call("two parents", () -> dao.getParentsCount(PROBAND_BERTA));
		call("none", () -> dao.getParentsCount(PROBAND_ANNA));
	}

	@Test
	public void getCount() throws Exception {
		call("department", () -> dao.getCount(DEPARTMENT_A));
	}
}
