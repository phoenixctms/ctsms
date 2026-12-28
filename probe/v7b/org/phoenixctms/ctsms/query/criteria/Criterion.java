// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

/**
 * A condition of a query. Its property names refer to the criteria it is added to.
 */
public interface Criterion {

	String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer);
}
