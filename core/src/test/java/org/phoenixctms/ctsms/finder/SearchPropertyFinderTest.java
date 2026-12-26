// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.util.List;

import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionValueType;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.testng.annotations.Test;

/**
 * A search by each criterion property of the master data: does its path lead to the same joins. The first restriction of the list that the property takes is used, the
 * restrictions themselves are in SearchRestrictionFinderTest.
 */
public class SearchPropertyFinderTest extends SearchTestBase {

	private static final List<CriterionRestriction> RESTRICTIONS = List.of(CriterionRestriction.IS_NOT_EMPTY, CriterionRestriction.IS_NOT_NULL, CriterionRestriction.HOUR_GE,
			// so far in the future that the rows found stay the same:
			CriterionRestriction.IS_GT_NOW_PLUS_PERIOD, CriterionRestriction.IS_GT_TODAY_PLUS_PERIOD, CriterionRestriction.NE, CriterionRestriction.MATCHING_SIGNUP_SETTINGS,
			CriterionRestriction.MATCHING_LOCALIZED_TEXTS, CriterionRestriction.MATCHING_TRIAL_ALIAS_FORMATS);

	private void searchProperties(DBModule module) throws Exception {
		setPeriod(VariablePeriod.TEN_YEARS);
		for (FinderCriterionProperties.Property property : FinderCriterionProperties.getAll(module)) {
			if (!property.key.startsWith("test.")) {
				CriterionRestriction restriction = RESTRICTIONS.stream().filter(property.restrictions::contains).findFirst().get();
				search(property.key + " " + restriction, module, where(property.key, restriction, getValue(property, restriction)));
			}
		}
	}

	private static Object getValue(FinderCriterionProperties.Property property, CriterionRestriction restriction) {
		if (restriction.name().endsWith("_PERIOD")) {
			return VariablePeriod.TEN_YEARS.name();
		} else if (restriction == CriterionRestriction.HOUR_GE) {
			return 0l;
		} else if (restriction != CriterionRestriction.NE) {
			return null;
		} else if (property.valueType == CriterionValueType.LONG) {
			return 0l;
		} else if (property.valueType == CriterionValueType.BOOLEAN) {
			return false;
		} else if (property.valueType == CriterionValueType.TIMESTAMP) {
			return "2000-01-01 00:00:00";
		} else if (property.valueType == CriterionValueType.DATE) {
			return "2000-01-01";
		}
		return "x";
	}

	@Test
	public void inventory() throws Exception {
		searchProperties(DBModule.INVENTORY_DB);
	}

	@Test
	public void staff() throws Exception {
		searchProperties(DBModule.STAFF_DB);
	}

	@Test
	public void course() throws Exception {
		searchProperties(DBModule.COURSE_DB);
	}

	@Test
	public void trial() throws Exception {
		searchProperties(DBModule.TRIAL_DB);
	}

	@Test
	public void proband() throws Exception {
		searchProperties(DBModule.PROBAND_DB);
	}

	@Test
	public void inputField() throws Exception {
		searchProperties(DBModule.INPUT_FIELD_DB);
	}

	@Test
	public void user() throws Exception {
		searchProperties(DBModule.USER_DB);
	}

	@Test
	public void massMail() throws Exception {
		searchProperties(DBModule.MASS_MAIL_DB);
	}

	@Test
	public void department() throws Exception {
		searchProperties(DBModule.DEPARTMENT_DB);
	}
}
