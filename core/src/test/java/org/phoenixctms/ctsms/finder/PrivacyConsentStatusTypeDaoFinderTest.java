// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.CONSENT_AUTO_DELETE;
import static org.phoenixctms.ctsms.finder.FinderDataset.CONSENT_CONFIRMED;

import org.phoenixctms.ctsms.domain.PrivacyConsentStatusTypeDao;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PrivacyConsentStatusTypeDaoFinderTest extends FinderTestBase {

	private PrivacyConsentStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(PrivacyConsentStatusTypeDao.class);
	}

	@Test
	public void findInitialStates() throws Exception {
		call("all", () -> dao.findInitialStates());
	}

	@Test
	public void findConfirmState() throws Exception {
		call("all", () -> dao.findConfirmState());
	}

	@Test
	public void findTransitions() throws Exception {
		call("two, itself among them", () -> dao.findTransitions(CONSENT_AUTO_DELETE));
		call("none", () -> dao.findTransitions(CONSENT_CONFIRMED));
		call("unknown id", () -> dao.findTransitions(1l));
	}
}
