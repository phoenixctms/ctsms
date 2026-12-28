// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

public class Conjunction extends Junction {

	Conjunction(Criterion... criterions) {
		super("and", criterions);
	}
}
