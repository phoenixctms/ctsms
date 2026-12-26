// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_DURATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_STATIC_GROUP_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.ITEM_TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_STATUS_COUNT;
import static org.phoenixctms.ctsms.finder.FinderDataset.MASS_MAIL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.MASS_MAIL_STATUS_MAILS;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROPERTY_MASS_MAIL_DEPARTMENT;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROPERTY_MASS_MAIL_ID;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.getRestrictionId;
import static org.phoenixctms.ctsms.finder.FinderDataset.getTieId;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.phoenixctms.ctsms.domain.MassMailDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class MassMailDaoFinderTest extends FinderTestBase {

	private MassMailDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(MassMailDao.class);
	}

	private static CriterionInstantVO criterion(long position, CriterionTie tie, long propertyId, long value) {
		CriterionInstantVO criterion = new CriterionInstantVO();
		criterion.setPosition(position);
		criterion.setTieId(tie != null ? getTieId(tie) : null);
		criterion.setPropertyId(propertyId);
		criterion.setRestrictionId(getRestrictionId(CriterionRestriction.EQ));
		criterion.setLongValue(value);
		return criterion;
	}

	private static CriteriaInstantVO getMassMailsOfDepartment() {
		CriteriaInstantVO criteria = new CriteriaInstantVO();
		criteria.setCriterions(new ArrayList<CriterionInstantVO>(List.of(criterion(1, null, PROPERTY_MASS_MAIL_DEPARTMENT, DEPARTMENT_B),
				criterion(2, CriterionTie.OR, PROPERTY_MASS_MAIL_ID, MASS_MAIL_STATUS_MAILS))));
		return criteria;
	}

	// the query builder (QueryUtil) gets tests of its own, these are only its way through the DAO
	@Test
	public void findByCriteria() throws Exception {
		call("two criterions, no page", null, psf -> dao.findByCriteria(getMassMailsOfDepartment(), psf));
		call("two criterions, second page by name", psf(1, 1, "name", true), psf -> dao.findByCriteria(getMassMailsOfDepartment(), psf));
	}

	@Test
	public void getCountByCriteria() throws Exception {
		call("two criterions", null, psf -> dao.getCountByCriteria(getMassMailsOfDepartment(), psf));
	}

	@Test
	public void findByIdDepartment() throws Exception {
		call("all", null, psf -> dao.findByIdDepartment(null, null, psf));
		call("id", null, psf -> dao.findByIdDepartment(MASS_MAIL_1, null, psf));
		call("department", null, psf -> dao.findByIdDepartment(null, DEPARTMENT_B, psf));
		call("id or department, second page by name", psf(1, 1, "name", true), psf -> dao.findByIdDepartment(MASS_MAIL_STATUS_MAILS, DEPARTMENT_B, psf));
	}

	@Test
	public void findByTrialProbandListStatusTypeLocked() throws Exception {
		call("all", null, psf -> dao.findByTrialProbandListStatusTypeLocked(null, null, null, null, psf));
		call("trial, second page by name", psf(1, 1, "name", true), psf -> dao.findByTrialProbandListStatusTypeLocked(TRIAL_2, null, null, null, psf));
		call("trial, status, not locked", null, psf -> dao.findByTrialProbandListStatusTypeLocked(TRIAL_2, LIST_STATUS_COUNT, null, false, psf));
		call("status, sorted by status of the mass mail", psf(null, null, "status.id", false), psf -> dao.findByTrialProbandListStatusTypeLocked(null, LIST_STATUS_COUNT, null, null, psf));
		call("trial, item", null, psf -> dao.findByTrialProbandListStatusTypeLocked(TRIAL_1, null, Set.of(ITEM_DURATION), null, psf));
		// once, not for each of the items:
		call("trial, both items of a mass mail", psf(null, null, "id", true),
				psf -> dao.findByTrialProbandListStatusTypeLocked(TRIAL_1, null, Set.of(ITEM_STATIC_GROUP_B, ITEM_DURATION), null, psf));
		call("trial, without items", null, psf -> dao.findByTrialProbandListStatusTypeLocked(TRIAL_2, null, Set.of(), null, psf));
	}

	@Test
	public void findByVisitScheduleItemsLocked() throws Exception {
		call("null", () -> dao.findByVisitScheduleItemsLocked(null, null));
		call("no items", () -> dao.findByVisitScheduleItemsLocked(Set.of(), null));
		call("items of two mass mails", () -> dao.findByVisitScheduleItemsLocked(Set.of(ITEM_DURATION, ITEM_TRIAL_2), null));
		call("items of two mass mails, locked", () -> dao.findByVisitScheduleItemsLocked(Set.of(ITEM_DURATION, ITEM_TRIAL_2), true));
		// once, not for each of the items:
		call("both items of a mass mail", () -> dao.findByVisitScheduleItemsLocked(Set.of(ITEM_STATIC_GROUP_B, ITEM_DURATION), null));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null, null, null));
		call("trial, status, locked", () -> dao.getCount(TRIAL_2, LIST_STATUS_COUNT, null, true, null));
		call("trial, item", () -> dao.getCount(TRIAL_1, null, Set.of(ITEM_DURATION), null, null));
		// once, not for each of the items:
		call("both items of a mass mail", () -> dao.getCount(null, null, Set.of(ITEM_STATIC_GROUP_B, ITEM_DURATION), null, null));
		call("without items", () -> dao.getCount(null, null, Set.of(), null, null));
		call("resent, or proband is a recipient", () -> dao.getCount(null, null, null, null, PROBAND_ANNA_B));
	}

	@Test
	public void getCountByDepartment() throws Exception {
		call("department", () -> dao.getCount(DEPARTMENT_B));
	}
}
