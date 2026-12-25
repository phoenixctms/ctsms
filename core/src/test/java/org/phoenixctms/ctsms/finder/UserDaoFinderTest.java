// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROPERTY_USER_ID;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.getRestrictionId;
import static org.phoenixctms.ctsms.finder.FinderDataset.getTieId;

import java.util.ArrayList;
import java.util.List;

import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class UserDaoFinderTest extends FinderTestBase {

	private UserDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(UserDao.class);
	}

	private static CriterionInstantVO criterion(long position, CriterionTie tie, long value) {
		CriterionInstantVO criterion = new CriterionInstantVO();
		criterion.setPosition(position);
		criterion.setTieId(tie != null ? getTieId(tie) : null);
		criterion.setPropertyId(PROPERTY_USER_ID);
		criterion.setRestrictionId(getRestrictionId(CriterionRestriction.EQ));
		criterion.setLongValue(value);
		return criterion;
	}

	private static CriteriaInstantVO getCriteria() {
		CriteriaInstantVO criteria = new CriteriaInstantVO();
		criteria.setCriterions(new ArrayList<CriterionInstantVO>(List.of(criterion(1, null, USER_A), criterion(2, CriterionTie.OR, USER_B))));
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
		call("all, second page by name", psf(1, 2, "name", true), psf -> dao.findByIdDepartment(null, null, psf));
		call("id or department", null, psf -> dao.findByIdDepartment(USER_B, DEPARTMENT_A, psf));
	}

	@Test
	public void findByIdentity() throws Exception {
		call("all, second page by name", psf(1, 2, "name", false), psf -> dao.findByIdentity(null, psf));
		call("person", null, psf -> dao.findByIdentity(STAFF_1, psf));
	}

	@Test
	public void getChildrenCount() throws Exception {
		call("two", () -> dao.getChildrenCount(USER_A));
		call("none", () -> dao.getChildrenCount(USER_B));
	}

	@Test
	public void getCount() throws Exception {
		call("department", () -> dao.getCount(DEPARTMENT_B));
	}
}
