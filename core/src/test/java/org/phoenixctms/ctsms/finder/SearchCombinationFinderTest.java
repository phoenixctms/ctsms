// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.testng.annotations.Test;

/**
 * Every criterion property with every restriction the master data allows for it, with one or two values that some of the records have. The results only: the statements are in the
 * snapshots of SearchPropertyFinderTest and SearchRestrictionFinderTest.
 */
public class SearchCombinationFinderTest extends SearchTestBase {

	// the constants of enumerations the dataset has, by the last part of the property
	private static final Map<String, String> ENUMERATIONS = Map.of("randomization", "GROUP_COIN", "fieldType", "INTEGER", "gender", "FEMALE", "authMethod", "LOCAL", "otpType", "EMAIL",
			"blockingPeriod", "MONTH");
	private static final Map<String, Long> RECORDS = Map.of("Department", FinderDataset.DEPARTMENT_B, "Staff", FinderDataset.STAFF_1, "Trial", FinderDataset.TRIAL_1, "Proband",
			FinderDataset.PROBAND_ANNA, "User", FinderDataset.USER_A, "Course", FinderDataset.COURSE_1, "Inquiry", FinderDataset.INQUIRY_1, "ECRF", FinderDataset.ECRF_1, "Visit",
			FinderDataset.VISIT_1, "InputField", FinderDataset.FIELD_INTEGER);

	@Override
	protected boolean isRecorded(String sql) {
		return false;
	}

	private void searchAll(DBModule module) throws Exception {
		setUser(FinderDataset.USER_A, FinderDataset.STAFF_1);
		for (FinderCriterionProperties.Property property : FinderCriterionProperties.getAll(module)) {
			if (!property.key.startsWith("test.")) {
				call(property.key, () -> {
					List<String> outcomes = new ArrayList<String>();
					for (CriterionRestriction restriction : property.restrictions) {
						for (Object value : getValues(property, restriction)) {
							outcomes.add(restriction + (value != null ? " " + value : "") + ": " + getOutcome(() -> find(module, criteria(where(property.key, restriction, value)), null)));
						}
					}
					return outcomes;
				});
			}
		}
	}

	private static List<Object> getValues(FinderCriterionProperties.Property property, CriterionRestriction restriction) {
		String name = restriction.name();
		String lastPart = property.path.substring(property.path.lastIndexOf('.') + 1);
		if (name.endsWith("_PERIOD")) {
			return List.of(VariablePeriod.TEN_YEARS.name());
		} else if (name.startsWith("IS_") || name.startsWith("MATCHING_") || restriction == CriterionRestriction.TRUE) {
			return Collections.singletonList(null);
		} else if (name.startsWith("LENGTH_")) {
			return List.of("5");
		} else if (name.startsWith("HOUR_") || name.startsWith("MINUTE_")) {
			return List.of(10l);
		} else if (name.startsWith("SIZE_")) {
			return List.of(1l);
		}
		switch (property.valueType) {
			case BOOLEAN:
				return List.of(true);
			case LONG:
				if (property.getEntity() != null && RECORDS.containsKey(property.getEntity())) {
					return List.of(RECORDS.get(property.getEntity()));
				}
				return "id".equals(lastPart) ? List.of(1002l) : List.of(1l, Integer.MAX_VALUE + 1l);
			case FLOAT:
				return List.of(1.5);
			case DATE:
			case DATE_HASH:
				return List.of("2026-06-10");
			case TIME:
				return List.of("10:30:00");
			case TIMESTAMP:
				return List.of("2026-01-03 08:00:00");
			default:
				if (ENUMERATIONS.containsKey(lastPart)) {
					return List.of(ENUMERATIONS.get(lastPart), "x");
				}
				return name.endsWith("LIKE") ? List.of("%A%", "_%") : List.of("TRIAL-ONE");
		}
	}

	@Test
	public void inventory() throws Exception {
		searchAll(DBModule.INVENTORY_DB);
	}

	@Test
	public void staff() throws Exception {
		searchAll(DBModule.STAFF_DB);
	}

	@Test
	public void course() throws Exception {
		searchAll(DBModule.COURSE_DB);
	}

	@Test
	public void trial() throws Exception {
		searchAll(DBModule.TRIAL_DB);
	}

	@Test
	public void proband() throws Exception {
		searchAll(DBModule.PROBAND_DB);
	}

	@Test
	public void inputField() throws Exception {
		searchAll(DBModule.INPUT_FIELD_DB);
	}

	@Test
	public void user() throws Exception {
		searchAll(DBModule.USER_DB);
	}

	@Test
	public void massMail() throws Exception {
		searchAll(DBModule.MASS_MAIL_DB);
	}

	@Test
	public void department() throws Exception {
		searchAll(DBModule.DEPARTMENT_DB);
	}
}
