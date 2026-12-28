// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.Map;

/**
 * Sorts a property that holds localization keys by their texts (e.g. eCRF sections, inquiry categories),
 * rendered as "case property when 'key' then 'text' ... else property end". Keys without a text sort by the key itself.
 */
public class L10nOrder extends Order {

	private final Map<String, String> texts; // key -> text, only keys with a text that differs from the key

	public L10nOrder(String propertyName, boolean ascending, Map<String, String> texts) {
		super(propertyName, ascending);
		this.texts = texts;
	}

	@Override
	protected String toExpressionHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		String path = super.toExpressionHql(criteria, renderer);
		if (texts == null || texts.isEmpty()) {
			return path;
		}
		StringBuilder hql = new StringBuilder("case ").append(path);
		for (Map.Entry<String, String> text : texts.entrySet()) {
			hql.append(" when ").append(HqlRenderer.quote(text.getKey())).append(" then ").append(HqlRenderer.quote(text.getValue()));
		}
		return hql.append(" else ").append(path).append(" end").toString();
	}
}
