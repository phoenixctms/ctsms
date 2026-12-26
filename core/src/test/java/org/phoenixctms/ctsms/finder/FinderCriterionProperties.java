// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionValueType;
import org.phoenixctms.ctsms.enumeration.DBModule;

/**
 * The criterion properties of the searches: those of the master data (finder-criterion-properties.csv), found by their name key.
 */
final class FinderCriterionProperties {

	static final class Property {

		final long id;
		final DBModule module;
		final String path;
		final CriterionValueType valueType;
		final String key;
		final Set<CriterionRestriction> restrictions = EnumSet.noneOf(CriterionRestriction.class);
		private final String[] fields;

		private Property(long id, String[] fields) {
			this.id = id;
			this.fields = fields;
			module = DBModule.valueOf(fields[0]);
			path = fields[1];
			valueType = CriterionValueType.valueOf(fields[2]);
			key = fields[6];
			for (String restriction : fields[7].split(",")) {
				if (!restriction.isEmpty()) {
					restrictions.add(CriterionRestriction.valueOf(restriction));
				}
			}
		}

		String getEntity() {
			return getField(3);
		}

		private String getField(int i) {
			return fields[i].isEmpty() ? null : fields[i];
		}
	}

	private static final String FILE = "/finder-criterion-properties.csv";
	private static final int FIELDS = 10;
	private static final long FIRST_ID = 10001;
	// properties with an id of their own, used by the tests of the DAOs:
	private static final Map<String, Long> IDS = Map.ofEntries(Map.entry("proband.id", FinderDataset.PROPERTY_PROBAND_ID),
			Map.entry("proband.person", FinderDataset.PROPERTY_PROBAND_PERSON), Map.entry("proband.department.id", FinderDataset.PROPERTY_PROBAND_DEPARTMENT),
			Map.entry("massMail.id", FinderDataset.PROPERTY_MASS_MAIL_ID), Map.entry("massMail.department.id", FinderDataset.PROPERTY_MASS_MAIL_DEPARTMENT),
			Map.entry("course.id", FinderDataset.PROPERTY_COURSE_ID), Map.entry("course.category.id", FinderDataset.PROPERTY_COURSE_CATEGORY),
			Map.entry("inputField.id", FinderDataset.PROPERTY_INPUT_FIELD_ID), Map.entry("department.id", FinderDataset.PROPERTY_DEPARTMENT_ID),
			Map.entry("inventory.id", FinderDataset.PROPERTY_INVENTORY_ID), Map.entry("staff.id", FinderDataset.PROPERTY_STAFF_ID),
			Map.entry("trial.id", FinderDataset.PROPERTY_TRIAL_ID), Map.entry("user.id", FinderDataset.PROPERTY_USER_ID));
	private static final Map<String, Property> PROPERTIES = read();

	private static Map<String, Property> read() {
		LinkedHashMap<String, Property> result = new LinkedHashMap<String, Property>();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(FinderCriterionProperties.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
			long id = FIRST_ID;
			for (String line = reader.readLine(); line != null; line = reader.readLine()) {
				if (!line.isEmpty() && !line.startsWith("#")) {
					String[] fields = java.util.Arrays.copyOf(line.split(";", -1), FIELDS);
					for (int i = 0; i < FIELDS; i++) {
						fields[i] = fields[i] != null ? fields[i] : "";
					}
					Property property = new Property(IDS.getOrDefault(fields[6], id++), fields);
					if (result.put(property.key, property) != null) {
						throw new IllegalStateException("twice: " + property.key);
					}
				}
			}
		} catch (java.io.IOException e) {
			throw new IllegalStateException(e);
		}
		return result;
	}

	static Property get(String key) {
		Property property = PROPERTIES.get(key);
		if (property == null) {
			throw new IllegalArgumentException("no criterion property " + key);
		}
		return property;
	}

	static Collection<Property> getAll(DBModule module) {
		ArrayList<Property> result = new ArrayList<Property>(PROPERTIES.values());
		result.removeIf(property -> !property.module.equals(module));
		return result;
	}

	static void insert(FinderDatasetWriter db) throws Exception {
		for (Property property : PROPERTIES.values()) {
			db.insert("criterion_property", property.id, "module", property.module.name(), "property", property.path, "value_type", property.valueType.name(), "entity_name",
					property.getField(3), "get_name_method_name", property.getField(4), "picker", property.getField(5), "name_l10n_key", property.key, "restriction_argument1",
					property.getField(8), "restriction_argument2", property.getField(9));
			for (CriterionRestriction restriction : property.restrictions) {
				db.link("valid_criterion_property_restriction", "criterion_properties_fk", property.id, "valid_restrictions_fk", FinderDataset.getRestrictionId(restriction));
			}
		}
	}

	private FinderCriterionProperties() {
	}
}
