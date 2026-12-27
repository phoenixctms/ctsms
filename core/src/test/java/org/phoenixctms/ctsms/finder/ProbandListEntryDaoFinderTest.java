// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ARM_PLACEBO;
import static org.phoenixctms.ctsms.finder.FinderDataset.ARM_VERUM;
import static org.phoenixctms.ctsms.finder.FinderDataset.CODE_FEMALE;
import static org.phoenixctms.ctsms.finder.FinderDataset.CODE_MALE;
import static org.phoenixctms.ctsms.finder.FinderDataset.CODE_TRIAL;
import static org.phoenixctms.ctsms.finder.FinderDataset.CODE_TRIAL_UNUSED;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_B;
import static org.phoenixctms.ctsms.finder.FinderDataset.GROUP_1A;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.LIST_ENTRY_ANNA_TRIAL_2;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.SEX_FEMALE;
import static org.phoenixctms.ctsms.finder.FinderDataset.SEX_MALE;
import static org.phoenixctms.ctsms.finder.FinderDataset.SITE_NORTH;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_2;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.phoenixctms.ctsms.domain.ProbandListEntryDao;
import org.phoenixctms.ctsms.domain.ProbandListEntryDaoImpl;
import org.phoenixctms.ctsms.domain.RandomizationListCodeDao;
import org.phoenixctms.ctsms.enumeration.ProbandListStatusLogLevel;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProbandListEntryDaoFinderTest extends FinderTestBase {

	private ProbandListEntryDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ProbandListEntryDao.class);
	}

	@Test
	public void findByTrialDepartmentGroupProbandCountPerson() throws Exception {
		call("all", null, psf -> dao.findByTrialDepartmentGroupProbandCountPerson(null, null, null, null, true, null, psf));
		call("trial, counted", null, psf -> dao.findByTrialDepartmentGroupProbandCountPerson(TRIAL_1, null, null, null, false, null, psf));
		call("group, department, persons", null, psf -> dao.findByTrialDepartmentGroupProbandCountPerson(null, DEPARTMENT_A, GROUP_1A, null, true, true, psf));
		call("proband", null, psf -> dao.findByTrialDepartmentGroupProbandCountPerson(null, null, null, PROBAND_ANNA, true, null, psf));
		call("animals", null, psf -> dao.findByTrialDepartmentGroupProbandCountPerson(null, null, null, null, true, false, psf));
		call("trial, second page by position, descending", psf(1, 2, "position", false), psf -> dao.findByTrialDepartmentGroupProbandCountPerson(TRIAL_1, null, null, null, true, null, psf));
		call("trial, second page by alias, filtered by alias", psf(1, 1, "proband.personParticulars.alias", true, "proband.personParticulars.alias", "p-"), psf -> dao.findByTrialDepartmentGroupProbandCountPerson(null, null, null, null, true, null, psf));
		call("counted, filtered by status, first page by position", psf(0, 2, "position", true, "lastStatus.status.count", "true"), psf -> dao.findByTrialDepartmentGroupProbandCountPerson(null, null, null, null, false, null, psf));
	}

	@Test
	public void findByTrialPosition() throws Exception {
		call("all", () -> dao.findByTrialPosition(null, null));
		call("trial, position", () -> dao.findByTrialPosition(TRIAL_1, 1302l));
		call("position", () -> dao.findByTrialPosition(null, 1308l));
	}

	@Test
	public void findByTrialProband() throws Exception {
		call("entry", () -> dao.findByTrialProband(TRIAL_1, PROBAND_ANNA));
		call("none", () -> dao.findByTrialProband(TRIAL_2, PROBAND_BERTA));
	}

	@Test
	public void findByTrialProbandDepartmentEcrfs() throws Exception {
		call("all", () -> dao.findByTrialProbandDepartmentEcrfs(null, null, null));
		call("trial, eCRFs", () -> dao.findByTrialProbandDepartmentEcrfs(TRIAL_1, null, true));
		call("trial, no eCRFs", () -> dao.findByTrialProbandDepartmentEcrfs(TRIAL_1, null, false));
		call("proband department", () -> dao.findByTrialProbandDepartmentEcrfs(null, DEPARTMENT_B, null));
	}

	@Test
	public void findByTrialProbandSorted() throws Exception {
		call("all", () -> dao.findByTrialProbandSorted(null, null));
		call("trial", () -> dao.findByTrialProbandSorted(TRIAL_1, null));
		call("proband", () -> dao.findByTrialProbandSorted(null, PROBAND_ANNA));
	}

	@Test
	public void findMaxPosition() throws Exception {
		call("all", () -> dao.findMaxPosition(null));
		call("trial", () -> dao.findMaxPosition(TRIAL_1));
		call("trial without entries", () -> dao.findMaxPosition(0l));
	}

	@Test
	public void getProbandList() throws Exception {
		call("all", () -> dao.getProbandList(null, null, null, false));
		call("trial, department", () -> dao.getProbandList(TRIAL_2, DEPARTMENT_B, null, true));
		call("any status with the log level", () -> dao.getProbandList(null, null, ProbandListStatusLogLevel.SCREENING, false));
		call("last status with the log level", () -> dao.getProbandList(null, null, ProbandListStatusLogLevel.SCREENING, true));
		call("trial, department, any status with the log level", () -> dao.getProbandList(TRIAL_2, DEPARTMENT_B, ProbandListStatusLogLevel.ENROLLMENT, false));
		call("trial, last status with the log level", () -> dao.getProbandList(TRIAL_1, null, ProbandListStatusLogLevel.ENROLLMENT, true));
	}

	@Test
	public void getTrialDepartmentGroupProbandCount() throws Exception {
		call("all", () -> dao.getTrialDepartmentGroupProbandCount(null, null, null, null, true));
		call("all, counted", () -> dao.getTrialDepartmentGroupProbandCount(null, null, null, null, false));
		call("trial, department, group", () -> dao.getTrialDepartmentGroupProbandCount(TRIAL_1, DEPARTMENT_A, GROUP_1A, null, true));
		call("proband, counted", () -> dao.getTrialDepartmentGroupProbandCount(null, null, null, PROBAND_ANNA, false));
	}

	@Test
	public void getTrialGroupStratificationTagValuesCount() throws Exception {
		call("no group", () -> dao.getTrialGroupStratificationTagValuesCount(null, null, null, null));
		call("no group, trial with locked randomization", () -> dao.getTrialGroupStratificationTagValuesCount(TRIAL_2, null, null, null));
		call("group with a randomized entry to delete", () -> dao.getTrialGroupStratificationTagValuesCount(null, 404l, null, null));
		call("group, exclude", () -> dao.getTrialGroupStratificationTagValuesCount(null, GROUP_1A, new TreeSet<Long>(), LIST_ENTRY_ANNA));
		call("trial, group, one value", () -> dao.getTrialGroupStratificationTagValuesCount(TRIAL_1, GROUP_1A, Set.of(SEX_FEMALE), null));
		call("trial, group, two values", () -> dao.getTrialGroupStratificationTagValuesCount(TRIAL_1, GROUP_1A, new TreeSet<Long>(List.of(SEX_FEMALE, SITE_NORTH)), null));
		call("values, exclude", () -> dao.getTrialGroupStratificationTagValuesCount(null, GROUP_1A, new TreeSet<Long>(List.of(SEX_FEMALE, SITE_NORTH)), LIST_ENTRY_ANNA));
	}

	@Test
	public void getTrialStratificationTagValuesCount() throws Exception {
		call("all", () -> dao.getTrialStratificationTagValuesCount(null, null, null));
		call("trial, department", () -> dao.getTrialStratificationTagValuesCount(TRIAL_1, DEPARTMENT_A, new TreeSet<Long>()));
		call("trial, value", () -> dao.getTrialStratificationTagValuesCount(TRIAL_1, null, Set.of(SITE_NORTH)));
		call("department, two values", () -> dao.getTrialStratificationTagValuesCount(null, DEPARTMENT_A, new TreeSet<Long>(List.of(SEX_MALE, SITE_NORTH))));
		call("value of a tag without stratification", () -> dao.getTrialStratificationTagValuesCount(null, null, Set.of(ARM_VERUM)));
	}

	@Test
	public void getByRandomizationListCode() throws Exception {
		RandomizationListCodeDao codeDao = getDao(RandomizationListCodeDao.class);
		call("code of the trial", () -> dao.getByRandomizationListCode(codeDao.load(CODE_TRIAL)));
		call("code of the trial, unused", () -> dao.getByRandomizationListCode(codeDao.load(CODE_TRIAL_UNUSED)));
		call("code of a stratification list", () -> dao.getByRandomizationListCode(codeDao.load(CODE_FEMALE)));
		call("code of a stratification list, used in another one", () -> dao.getByRandomizationListCode(codeDao.load(CODE_MALE)));
	}

	@Test
	public void getTrialRandomizeSelectStratificationTagValuesCount() throws Exception {
		call("no value", () -> dao.getTrialRandomizeSelectStratificationTagValuesCount(null, null, null, null));
		call("trial, no value", () -> dao.getTrialRandomizeSelectStratificationTagValuesCount(TRIAL_1, null, null, null));
		call("value, not of the entry to delete", () -> dao.getTrialRandomizeSelectStratificationTagValuesCount(null, ARM_VERUM, null, null));
		call("unused value", () -> dao.getTrialRandomizeSelectStratificationTagValuesCount(TRIAL_1, ARM_PLACEBO, new TreeSet<Long>(), null));
		call("trial, value, exclude", () -> dao.getTrialRandomizeSelectStratificationTagValuesCount(TRIAL_1, ARM_VERUM, null, LIST_ENTRY_ANNA));
		call("value, stratification", () -> dao.getTrialRandomizeSelectStratificationTagValuesCount(TRIAL_1, ARM_VERUM, new TreeSet<Long>(List.of(SEX_FEMALE, SITE_NORTH)), null));
		call("value, other stratification", () -> dao.getTrialRandomizeSelectStratificationTagValuesCount(TRIAL_1, ARM_VERUM, Set.of(SEX_MALE), null));
		call("no value, stratification", () -> dao.getTrialRandomizeSelectStratificationTagValuesCount(TRIAL_1, null, Set.of(SEX_MALE), null));
	}

	@Test
	public void getTrialRandomizeTextStratificationTagValuesCount() throws Exception {
		call("all", () -> dao.getTrialRandomizeTextStratificationTagValuesCount(null, null, null, null));
		call("trial, with text", () -> dao.getTrialRandomizeTextStratificationTagValuesCount(TRIAL_2, false, null, null));
		call("trial, without text", () -> dao.getTrialRandomizeTextStratificationTagValuesCount(TRIAL_2, true, null, null));
		call("with text, exclude", () -> dao.getTrialRandomizeTextStratificationTagValuesCount(null, false, new TreeSet<Long>(), LIST_ENTRY_ANNA_TRIAL_2));
		call("with text, stratification", () -> dao.getTrialRandomizeTextStratificationTagValuesCount(TRIAL_2, false, Set.of(SEX_FEMALE), null));
		call("stratification, exclude", () -> dao.getTrialRandomizeTextStratificationTagValuesCount(null, null, Set.of(SEX_FEMALE), LIST_ENTRY_ANNA));
	}

	private ProbandListEntryDaoImpl getDaoImpl() throws Exception {
		return getDaoImpl(ProbandListEntryDao.class, ProbandListEntryDaoImpl.class);
	}

	@Test
	public void findTrialRows() throws Exception {
		ProbandListEntryDaoImpl dao = getDaoImpl();
		call("all", () -> dao.findTrialRows(null, null));
		call("trial", () -> dao.findTrialRows(TRIAL_1, null));
		call("trial, department", () -> dao.findTrialRows(TRIAL_2, DEPARTMENT_A));
		call("department", () -> dao.findTrialRows(null, DEPARTMENT_B));
	}
}
