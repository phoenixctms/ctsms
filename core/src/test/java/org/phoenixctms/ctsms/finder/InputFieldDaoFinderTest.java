// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_SKETCH;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_WEIGHT;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROPERTY_INPUT_FIELD_ID;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_3;
import static org.phoenixctms.ctsms.finder.FinderDataset.getRestrictionId;
import static org.phoenixctms.ctsms.finder.FinderDataset.getTieId;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class InputFieldDaoFinderTest extends FinderTestBase {

	private InputFieldDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(InputFieldDao.class);
	}

	private static CriterionInstantVO criterion(long position, CriterionTie tie, long value) {
		CriterionInstantVO criterion = new CriterionInstantVO();
		criterion.setPosition(position);
		criterion.setTieId(tie != null ? getTieId(tie) : null);
		criterion.setPropertyId(PROPERTY_INPUT_FIELD_ID);
		criterion.setRestrictionId(getRestrictionId(CriterionRestriction.EQ));
		criterion.setLongValue(value);
		return criterion;
	}

	private static CriteriaInstantVO getTwoFields() {
		CriteriaInstantVO criteria = new CriteriaInstantVO();
		criteria.setCriterions(new ArrayList<CriterionInstantVO>(List.of(criterion(1, null, FIELD_WEIGHT), criterion(2, CriterionTie.OR, FIELD_SKETCH))));
		return criteria;
	}

	// the query builder (QueryUtil) gets tests of its own, these are only its way through the DAO
	@Test
	public void findByCriteria() throws Exception {
		call("two criterions, no page", null, psf -> dao.findByCriteria(getTwoFields(), psf));
		call("two criterions, second page by name", psf(1, 1, "nameL10nKey", true), psf -> dao.findByCriteria(getTwoFields(), psf));
	}

	@Test
	public void getCountByCriteria() throws Exception {
		call("two criterions", null, psf -> dao.getCountByCriteria(getTwoFields(), psf));
	}

	@Test
	public void findByL10nKeys() throws Exception {
		call("name, title", () -> dao.findByL10nKeys(Set.of("inquiry nutrition", "title lab")));
		call("comments", () -> dao.findByL10nKeys(Set.of("top comment", "bottom comment")));
		call("text preset, error message", () -> dao.findByL10nKeys(Set.of("preset text", "error message")));
		call("key of a field that is not localized", () -> dao.findByL10nKeys(Set.of("inquiry weight")));
		call("no keys", () -> dao.findByL10nKeys(Set.of()));
		callFails("null", NullPointerException.class, () -> dao.findByL10nKeys(null));
	}

	// the filter by a translated name is in CriteriaUtilFinderTest
	@Test
	public void findById() throws Exception {
		call("all, second page by name", psf(3, 3, "nameL10nKey", true), psf -> dao.findById(null, psf));
		call("id", null, psf -> dao.findById(FIELD_WEIGHT, psf));
	}

	@Test
	public void findByNameL10nKeyLocalized() throws Exception {
		call("name", () -> dao.findByNameL10nKeyLocalized("inquiry nutrition", null));
		call("name, localized", () -> dao.findByNameL10nKeyLocalized("inquiry nutrition", true));
		call("name, not localized", () -> dao.findByNameL10nKeyLocalized("inquiry nutrition", false));
	}

	@Test
	public void findCategories() throws Exception {
		call("no prefix", () -> dao.findCategories(null, null, null));
		call("prefix, limit 1", () -> dao.findCategories(null, "HAB", 1));
		call("type", () -> dao.findCategories(InputFieldType.FLOAT, "", null));
		call("type, prefix, none", () -> dao.findCategories(InputFieldType.FLOAT, "hab", null));
	}

	@Test
	public void findUsedByEcrfFieldsSorted() throws Exception {
		call("all", () -> dao.findUsedByEcrfFieldsSorted());
	}

	@Test
	public void findUsedByEcrfFieldsSortedByName() throws Exception {
		call("infix", () -> dao.findUsedByEcrfFieldsSorted("LOCAL", null));
		call("empty infix", () -> dao.findUsedByEcrfFieldsSorted("", null));
		call("limit 1, ignored", () -> dao.findUsedByEcrfFieldsSorted(null, 1));
		call("used elsewhere", () -> dao.findUsedByEcrfFieldsSorted("tag sex", null));
	}

	@Test
	public void findUsedByInquiriesSorted() throws Exception {
		call("all", () -> dao.findUsedByInquiriesSorted());
	}

	@Test
	public void findUsedByInquiriesSortedByName() throws Exception {
		call("infix", () -> dao.findUsedByInquiriesSorted("smo", null));
		call("empty infix", () -> dao.findUsedByInquiriesSorted("", null));
		call("limit 1, ignored", () -> dao.findUsedByInquiriesSorted(null, 1));
		call("used elsewhere", () -> dao.findUsedByInquiriesSorted("tag sex", null));
	}

	@Test
	public void findUsedByListEntryTagsSorted() throws Exception {
		call("all", () -> dao.findUsedByListEntryTagsSorted());
	}

	@Test
	public void findUsedByListEntryTagsSortedByName() throws Exception {
		call("infix", () -> dao.findUsedByListEntryTagsSorted("SEX", null));
		call("empty infix", () -> dao.findUsedByListEntryTagsSorted("", null));
		call("limit 1, ignored", () -> dao.findUsedByListEntryTagsSorted(null, 1));
		call("used elsewhere", () -> dao.findUsedByListEntryTagsSorted("inquiry", null));
	}

	@Test
	public void getEcrfFieldMaxSelectionSetValueCount() throws Exception {
		call("trial", () -> dao.getEcrfFieldMaxSelectionSetValueCount(TRIAL_1));
		call("trial without such fields", () -> dao.getEcrfFieldMaxSelectionSetValueCount(TRIAL_2));
	}

	@Test
	public void getInquiryMaxSelectionSetValueCount() throws Exception {
		call("trial", () -> dao.getInquiryMaxSelectionSetValueCount(TRIAL_3));
		call("trial without such fields", () -> dao.getInquiryMaxSelectionSetValueCount(TRIAL_1));
	}
}
