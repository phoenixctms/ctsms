// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_3;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_B;

import org.phoenixctms.ctsms.domain.SignatureDao;
import org.phoenixctms.ctsms.enumeration.SignatureModule;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class SignatureDaoFinderTest extends FinderTestBase {

	private SignatureDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(SignatureDao.class);
	}

	@Test
	public void findRecentSignature() throws Exception {
		call("all", () -> dao.findRecentSignature(null, null));
		call("id only, ignored", () -> dao.findRecentSignature(null, TRIAL_1));
		// the versions of a signature are one kind:
		call("trial, module of the first version", () -> dao.findRecentSignature(SignatureModule.TRIAL_SIGNATURE, TRIAL_1));
		call("trial signatures", () -> dao.findRecentSignature(SignatureModule.TRIAL_SIGNATURE_V5, null));
		call("eCRF status, module of the first version", () -> dao.findRecentSignature(SignatureModule.ECRF_SIGNATURE, 2504l));
		call("eCRF signatures", () -> dao.findRecentSignature(SignatureModule.ECRF_SIGNATURE_V4, null));
		call("trial without signatures", () -> dao.findRecentSignature(SignatureModule.TRIAL_SIGNATURE, TRIAL_3));
	}

	@Test
	public void getForeignKeyPairCount() throws Exception {
		call("user who signed with the key of another one", () -> dao.getForeignKeyPairCount(USER_A));
		call("user with own signatures only", () -> dao.getForeignKeyPairCount(USER_B));
	}
}
