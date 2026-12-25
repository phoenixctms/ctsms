// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_STATUS_QUERY_RESOLVED;
import static org.phoenixctms.ctsms.finder.FinderDataset.FIELD_STATUS_VALIDATION_FAILED;

import org.phoenixctms.ctsms.domain.ECRFFieldStatusTypeDao;
import org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ECRFFieldStatusTypeDaoFinderTest extends FinderTestBase {

	private ECRFFieldStatusTypeDao dao;

	@BeforeClass
	public void setUp() throws Exception {
		dao = getDao(ECRFFieldStatusTypeDao.class);
	}

	@Test
	public void findByQueue() throws Exception {
		call("all", () -> dao.findByQueue(null, null));
		call("queue", () -> dao.findByQueue(ECRFFieldStatusQueue.QUERY, null));
		call("queue, system", () -> dao.findByQueue(ECRFFieldStatusQueue.VALIDATION, true));
		call("queue, not system", () -> dao.findByQueue(ECRFFieldStatusQueue.VALIDATION, false));
	}

	@Test
	public void findInitialStates() throws Exception {
		call("all", () -> dao.findInitialStates(null, null));
		call("queue", () -> dao.findInitialStates(ECRFFieldStatusQueue.QUERY, null));
		call("queue, system", () -> dao.findInitialStates(ECRFFieldStatusQueue.VALIDATION, true));
		call("not system", () -> dao.findInitialStates(null, false));
	}

	@Test
	public void findTransitions() throws Exception {
		call("all", () -> dao.findTransitions(FIELD_STATUS_VALIDATION_FAILED, null));
		call("system", () -> dao.findTransitions(FIELD_STATUS_VALIDATION_FAILED, true));
		call("not system", () -> dao.findTransitions(FIELD_STATUS_VALIDATION_FAILED, false));
		call("final status", () -> dao.findTransitions(FIELD_STATUS_QUERY_RESOLVED, null));
		call("unknown status", () -> dao.findTransitions(-1l, null));
	}

	@Test
	public void getValidationError() throws Exception {
		call("last one", () -> dao.getValidationError());
	}

	@Test
	public void getValidationFailed() throws Exception {
		call("last one", () -> dao.getValidationFailed());
	}

	@Test
	public void getValidationSuccess() throws Exception {
		call("last one", () -> dao.getValidationSuccess());
	}
}
