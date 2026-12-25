// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_DEVICE;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_ROOM;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROPERTY_INVENTORY_ID;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_ORGANISATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.getRestrictionId;
import static org.phoenixctms.ctsms.finder.FinderDataset.getTieId;

import java.util.ArrayList;
import java.util.List;

import org.phoenixctms.ctsms.domain.InventoryDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InventoryDaoFinderTest extends FinderTestBase {

	private InventoryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InventoryDao.class);
	}

	private static CriterionInstantVO criterion(long position, CriterionTie tie, long value) {
		CriterionInstantVO criterion = new CriterionInstantVO();
		criterion.setPosition(position);
		criterion.setTieId(tie != null ? getTieId(tie) : null);
		criterion.setPropertyId(PROPERTY_INVENTORY_ID);
		criterion.setRestrictionId(getRestrictionId(CriterionRestriction.EQ));
		criterion.setLongValue(value);
		return criterion;
	}

	private static CriteriaInstantVO getCriteria() {
		CriteriaInstantVO criteria = new CriteriaInstantVO();
		criteria.setCriterions(new ArrayList<CriterionInstantVO>(List.of(criterion(1, null, INVENTORY_1), criterion(2, CriterionTie.OR, INVENTORY_ROOM))));
		return criteria;
	}

	@Test
	public void findByIdDepartment() throws Exception {
		call("all, second page by name", psf(2, 2, "name", true), psf -> dao.findByIdDepartment(null, null, psf));
		call("id or department", null, psf -> dao.findByIdDepartment(INVENTORY_DEVICE, DEPARTMENT_A, psf));
	}

	@Test
	public void findByOwner() throws Exception {
		call("all, first page by name", psf(0, 3, "name", false), psf -> dao.findByOwner(null, psf));
		call("owner", null, psf -> dao.findByOwner(STAFF_ORGANISATION, psf));
	}

	@Test
	public void getChildrenCount() throws Exception {
		call("two", () -> dao.getChildrenCount(INVENTORY_ROOM));
		call("none", () -> dao.getChildrenCount(INVENTORY_1));
	}

	@Test
	public void getCount() throws Exception {
		call("department", () -> dao.getCount(DEPARTMENT_A));
	}

	// the query builder (QueryUtil) gets tests of its own, these are only its way through the DAO
	@Test
	public void findByCriteria() throws Exception {
		call("two criterions, no page", null, psf -> dao.findByCriteria(getCriteria(), psf));
		call("two criterions, second page by name", psf(1, 1, "name", true), psf -> dao.findByCriteria(getCriteria(), psf));
	}

	@Test
	public void getCountByCriteria() throws Exception {
		call("two criterions", null, psf -> dao.getCountByCriteria(getCriteria(), psf));
	}
}
