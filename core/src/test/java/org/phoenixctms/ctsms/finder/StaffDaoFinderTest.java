// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROPERTY_STAFF_ID;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_FLORA_1980;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_ORGANISATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_STATUS_ACTIVE;
import static org.phoenixctms.ctsms.finder.FinderDataset.getRestrictionId;
import static org.phoenixctms.ctsms.finder.FinderDataset.getTieId;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.phoenixctms.ctsms.domain.StaffDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.NotificationType;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StaffDaoFinderTest extends FinderTestBase {

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-10 00:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-06-20 00:00:00");
	private StaffDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(StaffDao.class);
	}

	private static CriterionInstantVO criterion(long position, CriterionTie tie, long value) {
		CriterionInstantVO criterion = new CriterionInstantVO();
		criterion.setPosition(position);
		criterion.setTieId(tie != null ? getTieId(tie) : null);
		criterion.setPropertyId(PROPERTY_STAFF_ID);
		criterion.setRestrictionId(getRestrictionId(CriterionRestriction.EQ));
		criterion.setLongValue(value);
		return criterion;
	}

	private static CriteriaInstantVO getCriteria() {
		CriteriaInstantVO criteria = new CriteriaInstantVO();
		criteria.setCriterions(new ArrayList<CriterionInstantVO>(List.of(criterion(1, null, STAFF_1), criterion(2, CriterionTie.OR, STAFF_2))));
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
	public void findByDepartmentNotificationType() throws Exception {
		call("all", () -> dao.findByDepartmentNotificationType(null, null));
		call("department", () -> dao.findByDepartmentNotificationType(DEPARTMENT_A, null));
		call("notification type", () -> dao.findByDepartmentNotificationType(null, NotificationType.USER_ACCOUNT));
		call("department, notification type", () -> dao.findByDepartmentNotificationType(DEPARTMENT_B, NotificationType.VISIT_SCHEDULE_ITEM_REMINDER));
	}

	@Test
	public void findByIdDepartment() throws Exception {
		call("all, second page by id", psf(2, 3, "id", true), psf -> dao.findByIdDepartment(null, null, psf));
		call("id or department", null, psf -> dao.findByIdDepartment(STAFF_2, DEPARTMENT_A, psf));
	}

	@Test
	public void findByDepartmentStatusInterval() throws Exception {
		call("all, second page by id", psf(1, 1, "id", false), psf -> dao.findByDepartmentStatusInterval(null, FROM, TO, null, null, null, psf));
		call("no interval", null, psf -> dao.findByDepartmentStatusInterval(null, null, null, null, null, null, psf));
		call("department, active", null, psf -> dao.findByDepartmentStatusInterval(DEPARTMENT_B, FROM, TO, true, null, null, psf));
		call("allocatable", null, psf -> dao.findByDepartmentStatusInterval(null, FROM, TO, null, true, null, psf));
		call("not active, hidden availability", psf(0, 5, "id", true), psf -> dao.findByDepartmentStatusInterval(null, FROM, TO, false, null, true, psf));
		call("active, filtered by status type", psf(0, 5, "id", true, "statusEntries.type.id", Long.toString(STAFF_STATUS_ACTIVE)),
				psf -> dao.findByDepartmentStatusInterval(null, FROM, TO, true, null, null, psf));
	}

	@Test
	public void getCountByDepartmentStatusInterval() throws Exception {
		call("all", () -> dao.getCountByDepartmentStatusInterval(null, FROM, TO, null, null, null));
		call("department, active", () -> dao.getCountByDepartmentStatusInterval(DEPARTMENT_B, FROM, TO, true, null, null));
		call("allocatable", () -> dao.getCountByDepartmentStatusInterval(null, FROM, TO, null, true, null));
		call("hidden availability", () -> dao.getCountByDepartmentStatusInterval(null, FROM, TO, null, null, true));
		call("not active, hidden availability", () -> dao.getCountByDepartmentStatusInterval(null, FROM, TO, false, null, true));
	}

	@Test
	public void findPersonDuplicates() throws Exception {
		call("name", () -> dao.findPersonDuplicates("flora", "Winter", null, null, null));
		call("two first names", () -> dao.findPersonDuplicates("Flora Eva", "Winter", null, null, null));
		// also the one without a date of birth:
		call("name, date of birth", () -> dao.findPersonDuplicates("Flora", "Winter", FinderDataset.getDate("1980-03-04"), null, null));
		call("name, not the person itself, limit 1", () -> dao.findPersonDuplicates("Flora", "Winter", null, STAFF_FLORA_1980, 1));
		call("empty name", () -> dao.findPersonDuplicates("", "", null, null, null));
	}

	@Test
	public void findOrganisationDuplicates() throws Exception {
		call("name", () -> dao.findOrganisationDuplicates("institute", null, null));
		call("two words", () -> dao.findOrganisationDuplicates("Institute Vienna", null, null));
		call("two words, not the organisation itself", () -> dao.findOrganisationDuplicates("Institute Vienna", STAFF_ORGANISATION, null));
		call("two words, limit 1", () -> dao.findOrganisationDuplicates("Institute Vienna", null, 1));
		call("empty name", () -> dao.findOrganisationDuplicates("", null, null));
	}

	@Test
	public void getChildrenCount() throws Exception {
		call("two", () -> dao.getChildrenCount(STAFF_ORGANISATION));
		call("none", () -> dao.getChildrenCount(STAFF_1));
	}

	@Test
	public void getCount() throws Exception {
		call("department", () -> dao.getCount(DEPARTMENT_B));
	}
}
