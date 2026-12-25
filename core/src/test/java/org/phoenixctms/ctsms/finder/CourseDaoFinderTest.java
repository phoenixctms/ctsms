// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_CATEGORY_EXPIRING;
import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_EXPIRING;
import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_RENEWED;
import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_SELF_REGISTRATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.NOW;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROPERTY_COURSE_CATEGORY;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROPERTY_COURSE_ID;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_3;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_ORGANISATION;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.getRestrictionId;
import static org.phoenixctms.ctsms.finder.FinderDataset.getTieId;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.phoenixctms.ctsms.domain.CourseDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CourseDaoFinderTest extends FinderTestBase {

	// of course 834:
	private static final Timestamp LAST_DAY = Timestamp.valueOf("2026-06-25 12:00:00");
	private CourseDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(CourseDao.class);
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

	private static CriteriaInstantVO getExpiringCourses() {
		CriteriaInstantVO criteria = new CriteriaInstantVO();
		criteria.setCriterions(new ArrayList<CriterionInstantVO>(List.of(criterion(1, null, PROPERTY_COURSE_CATEGORY, COURSE_CATEGORY_EXPIRING),
				criterion(2, CriterionTie.OR, PROPERTY_COURSE_ID, COURSE_B))));
		return criteria;
	}

	// the query builder (QueryUtil) gets tests of its own, these are only its way through the DAO
	@Test
	public void findByCriteria() throws Exception {
		call("two criterions, no page", null, psf -> dao.findByCriteria(getExpiringCourses(), psf));
		call("two criterions, second page by name", psf(1, 1, "name", true), psf -> dao.findByCriteria(getExpiringCourses(), psf));
	}

	@Test
	public void getCountByCriteria() throws Exception {
		call("two criterions", null, psf -> dao.getCountByCriteria(getExpiringCourses(), psf));
	}

	// the intervals and the lecturers are in CriteriaUtilFinderTest
	@Test
	public void findByDepartmentCategoryInterval() throws Exception {
		call("department", () -> dao.findByDepartmentCategoryInterval(DEPARTMENT_B, null, null, null));
		call("category, until", () -> dao.findByDepartmentCategoryInterval(null, COURSE_CATEGORY_EXPIRING, null, Timestamp.valueOf("2026-06-03 00:00:00")));
	}

	@Test
	public void findByIdDepartment() throws Exception {
		call("all, last page by name", psf(15, 5, "name", true), psf -> dao.findByIdDepartment(null, null, psf));
		call("id or department", null, psf -> dao.findByIdDepartment(COURSE_EXPIRING, DEPARTMENT_B, psf));
	}

	@Test
	public void findByInstitution() throws Exception {
		call("all, first page by name", psf(0, 2, "name", false), psf -> dao.findByInstitution(null, psf));
		call("institution", null, psf -> dao.findByInstitution(STAFF_ORGANISATION, psf));
	}

	@Test
	public void findByTrial() throws Exception {
		call("all, first page by name", psf(0, 2, "name", true), psf -> dao.findByTrial(null, psf));
		call("trial", null, psf -> dao.findByTrial(TRIAL_1, psf));
	}

	@Test
	public void findExpiring() throws Exception {
		call("not passed yet", null, psf -> dao.findExpiring(NOW, null, null, VariablePeriod.MONTH, null, false, psf));
		call("already passed too", null, psf -> dao.findExpiring(NOW, null, null, VariablePeriod.MONTH, null, true, psf));
		call("reminder period in days", null, psf -> dao.findExpiring(NOW, null, null, VariablePeriod.EXPLICIT, 200l, false, psf));
		call("department", null, psf -> dao.findExpiring(NOW, DEPARTMENT_B, null, VariablePeriod.MONTH, null, true, psf));
		call("category, second page by name", psf(1, 1, "name", false), psf -> dao.findExpiring(NOW, null, COURSE_CATEGORY_EXPIRING, VariablePeriod.MONTH, null, true, psf));
		call("no reminder period", null, psf -> dao.findExpiring(Timestamp.valueOf("2026-07-05 00:00:00"), null, null, null, null, false, psf));
	}

	@Test
	public void findUpcoming() throws Exception {
		// also the one of which the participation deadline has passed (835):
		call("all", null, psf -> dao.findUpcoming(NOW, null, null, psf));
		call("department, category", null, psf -> dao.findUpcoming(Timestamp.valueOf("2026-06-01 12:00:00"), DEPARTMENT_A, COURSE_CATEGORY_EXPIRING, psf));
		call("second page by name", psf(2, 2, "name", true), psf -> dao.findUpcoming(NOW, null, null, psf));
		call("now", null, psf -> dao.findUpcoming(null, DEPARTMENT_B, null, psf));
	}

	@Test
	public void findUpcomingByStaff() throws Exception {
		call("person who participates", null, psf -> dao.findUpcoming(NOW, STAFF_2, psf));
		call("person who does not, second page by name", psf(1, 1, "name", true), psf -> dao.findUpcoming(NOW, STAFF_3, psf));
		call("last day", null, psf -> dao.findUpcoming(LAST_DAY, STAFF_2, psf));
		call("now", null, psf -> dao.findUpcoming(null, STAFF_ORGANISATION, psf));
	}

	@Test
	public void findUpcomingRenewals() throws Exception {
		call("course", () -> dao.findUpcomingRenewals(NOW, COURSE_RENEWED, null));
		call("person who participates", () -> dao.findUpcomingRenewals(NOW, COURSE_RENEWED, STAFF_2));
		call("person who does not", () -> dao.findUpcomingRenewals(NOW, COURSE_RENEWED, STAFF_1));
		// without the course that stops on this day, findUpcoming has it:
		call("last day, person who participates", () -> dao.findUpcomingRenewals(LAST_DAY, COURSE_RENEWED, STAFF_2));
		call("all over", () -> dao.findUpcomingRenewals(Timestamp.valueOf("2026-07-01 12:00:00"), COURSE_RENEWED, null));
		call("no renewals", () -> dao.findUpcomingRenewals(NOW, COURSE_EXPIRING, null));
		call("now", () -> dao.findUpcomingRenewals(null, COURSE_EXPIRING, null));
	}

	@Test
	public void getCount() throws Exception {
		call("department", () -> dao.getCount(DEPARTMENT_A));
	}

	@Test
	public void getPrecedingCoursesCount() throws Exception {
		call("two", () -> dao.getPrecedingCoursesCount(COURSE_SELF_REGISTRATION));
		call("none", () -> dao.getPrecedingCoursesCount(COURSE_EXPIRING));
	}

	@Test
	public void getRenewalsCount() throws Exception {
		call("six", () -> dao.getRenewalsCount(COURSE_RENEWED));
		call("none", () -> dao.getRenewalsCount(COURSE_EXPIRING));
	}
}
