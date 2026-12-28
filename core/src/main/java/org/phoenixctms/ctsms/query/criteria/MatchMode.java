// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

public enum MatchMode {

	EXACT("", ""),
	START("", "%"),
	END("%", ""),
	ANYWHERE("%", "%");

	private final String prefix;
	private final String suffix;

	private MatchMode(String prefix, String suffix) {
		this.prefix = prefix;
		this.suffix = suffix;
	}

	public String toMatchString(String pattern) {
		return prefix + pattern + suffix;
	}
}
