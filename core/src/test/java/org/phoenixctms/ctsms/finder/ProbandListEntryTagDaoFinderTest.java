// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_SEX;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA_MARIA;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValue;
import org.phoenixctms.ctsms.domain.ProbandListEntryTagDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandListEntryTagDaoFinderTest extends FinderTestBase {

	private ProbandListEntryTagDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandListEntryTagDao.class);
	}

	@Test
	public void findByL10nKeys() throws Exception {
		call("titles and comment", () -> dao.findByL10nKeys(new TreeSet<String>(List.of("title of tag 4207", "Region"))));
		call("comment", () -> dao.findByL10nKeys(Set.of("comment of tag 4207")));
		call("no keys", () -> dao.findByL10nKeys(Set.of()));
		callFails("null", NullPointerException.class, () -> dao.findByL10nKeys(null));
	}

	@Test
	public void findAllSorted() throws Exception {
		call("all", () -> dao.findAllSorted());
	}

	@Test
	public void findListEntryTags() throws Exception {
		call("all", () -> dao.findListEntryTags(null, null, null));
		call("trial, limit 2", () -> dao.findListEntryTags(TRIAL_1, "", 2));
		call("field name", () -> dao.findListEntryTags(null, "tag sex", null));
		call("field title", () -> dao.findListEntryTags(TRIAL_1, "birth", null));
		call("trial name", () -> dao.findListEntryTags(null, "two", null));
		call("title", () -> dao.findListEntryTags(null, "region", null));
		call("translated field name", () -> dao.findListEntryTags(null, "zone", null));
		call("unique name", () -> dao.findListEntryTags(null, "TRIAL-ONE - 1. tag", null));
	}

	@Test
	public void findByTrialExcelEcrfStratificationProbandSorted() throws Exception {
		call("all", () -> dao.findByTrialExcelEcrfStratificationProbandSorted(null, null, null, null, null));
		call("trial, Excel", () -> dao.findByTrialExcelEcrfStratificationProbandSorted(TRIAL_1, true, null, null, null));
		call("not in Excel", () -> dao.findByTrialExcelEcrfStratificationProbandSorted(null, false, null, null, null));
		call("eCRF, stratification", () -> dao.findByTrialExcelEcrfStratificationProbandSorted(null, null, true, true, null));
		call("trial, proband", () -> dao.findByTrialExcelEcrfStratificationProbandSorted(TRIAL_1, null, null, null, PROBAND_ANNA_MARIA));
		call("proband in two trials, no stratification", () -> dao.findByTrialExcelEcrfStratificationProbandSorted(null, null, false, false, PROBAND_ANNA));
	}

	@Test
	public void findByTrialFieldJs() throws Exception {
		call("all", null, psf -> dao.findByTrialFieldJs(null, null, false, null, psf));
		call("trial, sorted", null, psf -> dao.findByTrialFieldJs(TRIAL_1, null, true, null, psf));
		call("field, sorted", null, psf -> dao.findByTrialFieldJs(null, FIELD_SEX, true, null, psf));
		call("with variable, sorted", null, psf -> dao.findByTrialFieldJs(null, null, true, true, psf));
		call("without variable, sorted", null, psf -> dao.findByTrialFieldJs(TRIAL_1, null, true, false, psf));
		call("second page by id", psf(1, 2, "id", false), psf -> dao.findByTrialFieldJs(TRIAL_1, null, false, null, psf));
		call("filtered by field, sorted", psf(null, null, null, true, "field.fieldType", "TIMESTAMP"), psf -> dao.findByTrialFieldJs(null, null, true, null, psf));
	}

	@Test
	public void findByTrialFieldStratificationRandomize() throws Exception {
		call("all", () -> dao.findByTrialFieldStratificationRandomize(null, null, null, null));
		call("trial, stratification", () -> dao.findByTrialFieldStratificationRandomize(TRIAL_1, null, true, null));
		call("randomize", () -> dao.findByTrialFieldStratificationRandomize(null, null, null, true));
		call("field, not randomize", () -> dao.findByTrialFieldStratificationRandomize(null, FIELD_SEX, null, false));
	}

	/**
	 * The attributes come in no defined order.
	 */
	private static List<Object[]> sortAttributes(Collection<Object[]> permutations) {
		ArrayList<Object[]> result = new ArrayList<Object[]>();
		for (Object[] permutation : permutations) {
			Object[] values = permutation.clone();
			Arrays.sort(values, Comparator.comparing(value -> ((InputFieldSelectionSetValue) value).getId()));
			result.add(values);
		}
		return result;
	}

	@Test
	public void getTrialStratificationPermutations() throws Exception {
		call("two attributes", () -> sortAttributes(dao.getTrialStratificationPermutations(TRIAL_1)));
		call("one attribute", () -> sortAttributes(dao.getTrialStratificationPermutations(TRIAL_2)));
		call("all", () -> sortAttributes(dao.getTrialStratificationPermutations(null)));
		call("trial without attributes", () -> sortAttributes(dao.getTrialStratificationPermutations(0l)));
	}

	@Test
	public void findByTrialJsVariableName() throws Exception {
		call("trial, variable", () -> dao.findByTrialJsVariableName(TRIAL_1, "sex"));
		call("variable", () -> dao.findByTrialJsVariableName(null, "sex"));
		call("no variable", () -> dao.findByTrialJsVariableName(null, null));
	}

	@Test
	public void findByTrialPosition() throws Exception {
		call("all", () -> dao.findByTrialPosition(null, null));
		call("trial, position", () -> dao.findByTrialPosition(TRIAL_1, 2l));
		call("position", () -> dao.findByTrialPosition(null, 1l));
	}

	@Test
	public void findByTrialRef() throws Exception {
		call("all", () -> dao.findByTrialRef(null, null));
		call("trial, reference", () -> dao.findByTrialRef(TRIAL_1, "ref sex"));
		call("reference of another trial", () -> dao.findByTrialRef(TRIAL_2, "ref sex"));
	}

	@Test
	public void findMaxPosition() throws Exception {
		call("all", () -> dao.findMaxPosition(null));
		call("trial", () -> dao.findMaxPosition(TRIAL_2));
		call("trial without attributes", () -> dao.findMaxPosition(0l));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null));
		call("trial, start of items", () -> dao.getCount(TRIAL_1, true));
		call("trial, not the start of items", () -> dao.getCount(TRIAL_1, false));
	}

	@Test
	public void getCountByFieldStratificationRandomize() throws Exception {
		call("all", () -> dao.getCountByFieldStratificationRandomize(null, null, null));
		call("field, stratification", () -> dao.getCountByFieldStratificationRandomize(FIELD_SEX, true, null));
		call("randomize", () -> dao.getCountByFieldStratificationRandomize(null, null, true));
	}
}
