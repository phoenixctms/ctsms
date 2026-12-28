// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

public class Order {

	public static Order asc(String propertyName) {
		return new Order(propertyName, true);
	}

	public static Order desc(String propertyName) {
		return new Order(propertyName, false);
	}

	private final String propertyName;
	private final boolean ascending;

	protected Order(String propertyName, boolean ascending) {
		this.propertyName = propertyName;
		this.ascending = ascending;
	}

	public String getPropertyName() {
		return propertyName;
	}

	public boolean isAscending() {
		return ascending;
	}

	/**
	 * What is sorted by, without the direction.
	 */
	protected String toExpressionHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return renderer.getPath(criteria, propertyName);
	}

	final String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return toExpressionHql(criteria, renderer) + (ascending ? " asc" : " desc");
	}
}
