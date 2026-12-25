// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.ASP_ASPIRIN;
import static org.phoenixctms.ctsms.finder.FinderDataset.DIAGNOSIS_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROCEDURE_BERTA;
import static org.phoenixctms.ctsms.finder.FinderDataset.SUBSTANCE_ACETYLSALICYLIC_ACID;
import static org.phoenixctms.ctsms.finder.FinderDataset.SUBSTANCE_PARACETAMOL;

import java.sql.Timestamp;
import java.util.Set;

import org.phoenixctms.ctsms.domain.MedicationDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class MedicationDaoFinderTest extends FinderTestBase {

	private static final Timestamp FROM = Timestamp.valueOf("2026-06-10 00:00:00");
	private static final Timestamp TO = Timestamp.valueOf("2026-06-20 00:00:00");
	private MedicationDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(MedicationDao.class);
	}

	@Test
	public void findByProband() throws Exception {
		call("all, second page by id", psf(2, 3, "id", true), psf -> dao.findByProband(null, psf));
		call("proband", null, psf -> dao.findByProband(PROBAND_BERTA, psf));
	}

	@Test
	public void findCollidingProbandDiagnosisProcedureAspSubstancesInterval() throws Exception {
		call("no start", () -> dao.findCollidingProbandDiagnosisProcedureAspSubstancesInterval(PROBAND_BERTA, null, null, null, null, null, null));
		// the medication with both substances comes twice:
		call("interval, substances", () -> dao.findCollidingProbandDiagnosisProcedureAspSubstancesInterval(PROBAND_BERTA, null, null, null, Set.of(SUBSTANCE_ACETYLSALICYLIC_ACID, SUBSTANCE_PARACETAMOL), FROM, TO));
		call("interval, product, no substances", () -> dao.findCollidingProbandDiagnosisProcedureAspSubstancesInterval(PROBAND_BERTA, null, null, ASP_ASPIRIN, Set.of(), FROM, TO));
		call("diagnosis, no end", () -> dao.findCollidingProbandDiagnosisProcedureAspSubstancesInterval(PROBAND_BERTA, DIAGNOSIS_BERTA, null, null, null, FROM, null));
		call("procedure, interval", () -> dao.findCollidingProbandDiagnosisProcedureAspSubstancesInterval(PROBAND_BERTA, null, PROCEDURE_BERTA, null, null, FROM, TO));
	}

	@Test
	public void getCount() throws Exception {
		call("all", () -> dao.getCount(null, null, null));
		call("proband", () -> dao.getCount(PROBAND_BERTA, null, null));
		call("diagnosis", () -> dao.getCount(null, DIAGNOSIS_BERTA, null));
		call("procedure", () -> dao.getCount(null, null, PROCEDURE_BERTA));
	}

	@Test
	public void findDoseUnits() throws Exception {
		call("prefix", () -> dao.findDoseUnits("M", null));
		call("no prefix", () -> dao.findDoseUnits(null, null));
		call("no prefix, limit 1", () -> dao.findDoseUnits("", 1));
	}
}
