// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_WEIGHT;

import java.util.Set;

import org.phoenixctms.ctsms.domain.InputFieldUnitDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InputFieldUnitDaoFinderTest extends FinderTestBase {

	private InputFieldUnitDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InputFieldUnitDao.class);
	}

	@Test
	public void findByL10nKeys() throws Exception {
		call("name", () -> dao.findByL10nKeys(Set.of("unit lab")));
		call("error message", () -> dao.findByL10nKeys(Set.of("unit error", "kilogram")));
		call("no keys", () -> dao.findByL10nKeys(Set.of()));
		callFails("null", NullPointerException.class, () -> dao.findByL10nKeys(null));
	}

	@Test
	public void findByFieldNameL10nKeyLocalized() throws Exception {
		call("name, localized", () -> dao.findByFieldNameL10nKeyLocalized(null, "unit lab", true));
		call("field, name", () -> dao.findByFieldNameL10nKeyLocalized(FIELD_WEIGHT, "gram", false));
		call("localized, none", () -> dao.findByFieldNameL10nKeyLocalized(FIELD_WEIGHT, "gram", true));
	}

	@Test
	public void findByFieldPreset() throws Exception {
		call("field, by position", null, psf -> dao.findByFieldPreset(FIELD_WEIGHT, null, psf));
		call("preset", null, psf -> dao.findByFieldPreset(null, true, psf));
		call("field, not preset, second page", psf(1, 1, null, true), psf -> dao.findByFieldPreset(FIELD_WEIGHT, false, psf));
		call("empty sort field", psf(null, null, "", true), psf -> dao.findByFieldPreset(FIELD_WEIGHT, null, psf));
		call("all by name, descending", psf(null, 3, "nameL10nKey", false), psf -> dao.findByFieldPreset(null, null, psf));
	}

	@Test
	public void findByFieldValue() throws Exception {
		call("value", () -> dao.findByFieldValue(null, "mg"));
		call("field, value", () -> dao.findByFieldValue(FIELD_WEIGHT, "kg"));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("field", () -> dao.getCount(FIELD_WEIGHT));
	}
}
