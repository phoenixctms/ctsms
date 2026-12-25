// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_LAB;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_SKETCH;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_SMOKER;

import java.util.Set;

import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValueDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InputFieldSelectionSetValueDaoFinderTest extends FinderTestBase {

	private InputFieldSelectionSetValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InputFieldSelectionSetValueDao.class);
	}

	@Test
	public void findByL10nKeys() throws Exception {
		call("name", () -> dao.findByL10nKeys(Set.of("value low")));
		call("row, column", () -> dao.findByL10nKeys(Set.of("row 1", "column 1")));
		call("key of a value that is not localized", () -> dao.findByL10nKeys(Set.of("other")));
		call("no keys", () -> dao.findByL10nKeys(Set.of()));
		callFails("null", NullPointerException.class, () -> dao.findByL10nKeys(null));
	}

	@Test
	public void findByFieldNameL10nKeyLocalized() throws Exception {
		call("name", () -> dao.findByFieldNameL10nKeyLocalized(null, "value low", true));
		call("field, name", () -> dao.findByFieldNameL10nKeyLocalized(FIELD_SMOKER, "never smoked", false));
		call("localized, none", () -> dao.findByFieldNameL10nKeyLocalized(FIELD_SMOKER, "never smoked", true));
	}

	@Test
	public void findByFieldPreset() throws Exception {
		call("all, second page by id", psf(2, 3, "id", false), psf -> dao.findByFieldPreset(null, null, psf));
		call("field", null, psf -> dao.findByFieldPreset(FIELD_SMOKER, null, psf));
		call("field, preset", null, psf -> dao.findByFieldPreset(FIELD_SMOKER, true, psf));
		call("not preset, filtered by field", psf(null, null, "nameL10nKey", true, "field.nameL10nKey", "smoker"), psf -> dao.findByFieldPreset(null, false, psf));
	}

	@Test
	public void findByFieldValue() throws Exception {
		call("value", () -> dao.findByFieldValue(null, "1"));
		call("field, value", () -> dao.findByFieldValue(FIELD_LAB, "1"));
	}

	@Test
	public void findByStrokesId() throws Exception {
		call("strokes", () -> dao.findByStrokesId(null, "stroke 1"));
		call("field, strokes", () -> dao.findByStrokesId(FIELD_SKETCH, "stroke 2"));
		call("none", () -> dao.findByStrokesId(FIELD_SMOKER, "stroke 2"));
	}

	@Test
	public void findSelectionSetValues() throws Exception {
		call("field", () -> dao.findSelectionSetValues(FIELD_SMOKER, null, null));
		call("empty infix, limit 2", () -> dao.findSelectionSetValues(null, "", 2));
		call("name", () -> dao.findSelectionSetValues(null, "SMOKE", null));
		call("value", () -> dao.findSelectionSetValues(FIELD_SMOKER, "s3", null));
		call("translated name", () -> dao.findSelectionSetValues(null, "below", null));
	}

	@Test
	public void findUsedByEcrfFieldsSorted() throws Exception {
		call("all", () -> dao.findUsedByEcrfFieldsSorted());
	}

	@Test
	public void findUsedByEcrfFieldsSortedByName() throws Exception {
		call("infix", () -> dao.findUsedByEcrfFieldsSorted("LOCALIZED", null));
		call("unique name", () -> dao.findUsedByEcrfFieldsSorted("lab: value h", null));
		call("empty infix, limit 2", () -> dao.findUsedByEcrfFieldsSorted("", 2));
	}

	@Test
	public void findUsedByInquiriesSorted() throws Exception {
		call("all", () -> dao.findUsedByInquiriesSorted());
	}

	@Test
	public void findUsedByInquiriesSortedByName() throws Exception {
		call("infix", () -> dao.findUsedByInquiriesSorted("SMOKES", null));
		call("unique name", () -> dao.findUsedByInquiriesSorted("inquiry smoker: never", null));
		call("empty infix, limit 2", () -> dao.findUsedByInquiriesSorted("", 2));
		call("infix with two separators", () -> dao.findUsedByInquiriesSorted("inquiry smoker: never: smoked", null));
	}

	@Test
	public void findUsedByListEntryTagsSorted() throws Exception {
		call("all", () -> dao.findUsedByListEntryTagsSorted());
	}

	@Test
	public void findUsedByListEntryTagsSortedByName() throws Exception {
		call("infix", () -> dao.findUsedByListEntryTagsSorted("north", null));
		call("unique name", () -> dao.findUsedByListEntryTagsSorted("sex: ma", null));
		call("empty infix, limit 2", () -> dao.findUsedByListEntryTagsSorted("", 2));
	}

	@Test
	public void findValues() throws Exception {
		call("all", () -> dao.findValues(null, null, null));
		call("field", () -> dao.findValues(FIELD_SMOKER, "", null));
		call("infix, limit 1", () -> dao.findValues(null, "s", 1));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null));
		call("field", () -> dao.getCount(FIELD_SMOKER));
	}

	@Test
	public void getCountByPreset() throws Exception {
		call("all", () -> dao.getCount(null, (Boolean) null));
		call("field, preset", () -> dao.getCount(FIELD_SMOKER, true));
		call("not preset", () -> dao.getCount(null, false));
	}

	@Test
	public void getCountByValue() throws Exception {
		call("value", () -> dao.getCount(null, "1"));
		call("field, value", () -> dao.getCount(FIELD_SMOKER, "S1"));
	}

	@Test
	public void getFieldPreset() throws Exception {
		call("two presets", () -> dao.getFieldPreset(FIELD_SMOKER));
		call("none", () -> dao.getFieldPreset(FIELD_SKETCH));
	}
}
