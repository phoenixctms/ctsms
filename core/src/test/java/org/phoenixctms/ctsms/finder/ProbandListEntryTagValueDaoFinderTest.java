// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_SEX;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_TIME;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_ANNA_MARIA;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_REX;
import static org.phoenixctms.ctsms.finder.FinderDataset.TAG_SEX;
import static org.phoenixctms.ctsms.finder.FinderDataset.TAG_SITE;
import static org.phoenixctms.ctsms.finder.FinderDataset.TAG_START;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;

import org.phoenixctms.ctsms.domain.ProbandListEntryTagValueDao;
import org.phoenixctms.ctsms.domain.ProbandListEntryTagValueDaoImpl;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandListEntryTagValueDaoFinderTest extends FinderTestBase {

	private ProbandListEntryTagValueDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandListEntryTagValueDao.class);
	}

	@Test
	public void findByListEntryField() throws Exception {
		call("all", () -> dao.findByListEntryField(null, null));
		call("list entry", () -> dao.findByListEntryField(LIST_ENTRY_BERTA, null));
		call("list entry, field of two attributes", () -> dao.findByListEntryField(LIST_ENTRY_ANNA, FIELD_TIME));
		call("field", () -> dao.findByListEntryField(null, FIELD_SEX));
	}

	@Test
	public void findByListEntryJs() throws Exception {
		call("no sort", null, psf -> dao.findByListEntryJs(LIST_ENTRY_ANNA, false, null, psf));
		call("sorted", null, psf -> dao.findByListEntryJs(LIST_ENTRY_ANNA_MARIA, true, null, psf));
		call("entry without values, with variable, sorted", null, psf -> dao.findByListEntryJs(LIST_ENTRY_REX, true, true, psf));
		call("without variable, sorted", null, psf -> dao.findByListEntryJs(LIST_ENTRY_ANNA, true, false, psf));
		call("second page, sorted", psf(1, 2, null, true), psf -> dao.findByListEntryJs(LIST_ENTRY_ANNA, true, null, psf));
	}

	@Test
	public void findByListEntryJsField() throws Exception {
		call("empty query, sorted", null, psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, true, null, "", psf));
		call("title, sorted", null, psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, true, null, "REGION", psf));
		call("external id, sorted", null, psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, true, null, "arm-1", psf));
		call("name of the field, not where an external id is shown, sorted", null, psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, true, null, "tag", psf));
		call("title of the field, sorted", null, psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, true, null, "birth", psf));
		call("external id of the field, sorted", null, psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, true, null, "snomed", psf));
		call("translated name of the field, sorted", null, psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, true, null, "zone", psf));
		call("no query", null, psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, false, null, null, psf));
		call("query, with variable, filtered by field", psf(null, null, null, true, "field.nameL10nKey", "sex"), psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, true, true, "birth", psf));
		call("query, second page by field name", psf(1, 1, "field.nameL10nKey", true), psf -> dao.findByListEntryJsField(LIST_ENTRY_ANNA, false, false, "s", psf));
	}

	@Test
	public void findByListEntryListEntryTag() throws Exception {
		call("all", () -> dao.findByListEntryListEntryTag(null, null));
		call("list entry, attribute", () -> dao.findByListEntryListEntryTag(LIST_ENTRY_ANNA, TAG_SEX));
		call("attribute", () -> dao.findByListEntryListEntryTag(null, TAG_START));
		call("none", () -> dao.findByListEntryListEntryTag(LIST_ENTRY_REX, TAG_SEX));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null));
		call("list entry", () -> dao.getCount(LIST_ENTRY_ANNA, null));
		call("list entry, attribute", () -> dao.getCount(LIST_ENTRY_ANNA, TAG_SEX));
		call("attribute", () -> dao.getCount(null, TAG_START));
	}

	@Test
	public void getCountField() throws Exception {
		call("all", () -> dao.getCountField(null, null, null));
		call("list entry", () -> dao.getCountField(LIST_ENTRY_REX, null, null));
		call("list entry, attribute", () -> dao.getCountField(LIST_ENTRY_ANNA, TAG_SEX, null));
		call("list entry, query", () -> dao.getCountField(LIST_ENTRY_ANNA, null, "birth"));
		call("attribute, empty query", () -> dao.getCountField(null, TAG_START, ""));
		call("query", () -> dao.getCountField(null, null, "birth"));
		call("attribute, query", () -> dao.getCountField(null, TAG_SITE, "birth"));
	}

	@Test
	public void getCountByField() throws Exception {
		call("all", () -> dao.getCountByField(null));
		call("field", () -> dao.getCountByField(FIELD_TIME));
	}

	private ProbandListEntryTagValueDaoImpl getDaoImpl() throws Exception {
		return getDaoImpl(ProbandListEntryTagValueDao.class, ProbandListEntryTagValueDaoImpl.class);
	}

	@Test
	public void findTrialSelectionRows() throws Exception {
		ProbandListEntryTagValueDaoImpl dao = getDaoImpl();
		call("all", () -> dao.findTrialSelectionRows(null));
		call("trial", () -> dao.findTrialSelectionRows(TRIAL_1));
	}
}
