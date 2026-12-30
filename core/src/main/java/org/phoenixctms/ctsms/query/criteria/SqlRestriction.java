// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.hibernate.type.BindableType;

/**
 * A condition in SQL, rendered as a call of the function "sql_restriction" (SqlRestrictionFunction): its columns and values become the arguments.
 * "{alias}.column" is a column of the criteria it is added to, "{name}.column" one of the criteria with this alias.
 */
class SqlRestriction implements Criterion {

	/** in braces, for the criteria itself */
	final static String OWN_ALIAS = "alias";
	private final static Pattern ARGUMENT_REGEXP = Pattern.compile("'(?:[^']|'')*'|\\?|\\{(\\w+)\\}\\.(\\w+)|\\{\\w+\\}");
	private final String sql;
	private final Object[] values;
	private final BindableType[] types;

	SqlRestriction(String sql, Object[] values, BindableType[] types) {
		if (values.length != types.length) {
			throw new IllegalArgumentException(values.length + " values, but " + types.length + " types: " + sql);
		}
		this.sql = sql;
		this.values = values;
		this.types = types;
	}

	@Override
	public String toHql(AbstractCriteria<?> criteria, HqlRenderer renderer) {
		return toCall(SqlRestrictionFunction.NAME, criteria, renderer) + " = true";
	}

	String toCall(String function, AbstractCriteria<?> criteria, HqlRenderer renderer) {
		StringBuilder pattern = new StringBuilder();
		List<String> arguments = new ArrayList<String>();
		int valueCount = 0;
		Matcher matcher = ARGUMENT_REGEXP.matcher(sql);
		while (matcher.find()) {
			String token = matcher.group();
			if (token.startsWith("'")) {
				if (token.indexOf('?') >= 0) {
					// Hibernate would take it for an argument
					throw new IllegalArgumentException("question mark in a text of SQL: " + sql);
				}
				matcher.appendReplacement(pattern, Matcher.quoteReplacement(token));
			} else if (token.equals("?")) {
				if (valueCount == values.length) {
					throw new IllegalArgumentException("more than " + values.length + " parameters: " + sql);
				}
				arguments.add(renderer.addParameter(values[valueCount], types[valueCount]));
				valueCount++;
				matcher.appendReplacement(pattern, "?");
			} else {
				if (matcher.group(2) == null) {
					throw new IllegalArgumentException("alias without a column: " + sql);
				}
				arguments.add(renderer.getColumnPath(criteria, matcher.group(1), matcher.group(2)));
				matcher.appendReplacement(pattern, "?");
			}
		}
		matcher.appendTail(pattern);
		if (valueCount != values.length) {
			throw new IllegalArgumentException(values.length + " values, but " + valueCount + " parameters: " + sql);
		}
		return HqlRenderer.getSqlCall(function, pattern.toString(), arguments.toArray(new String[0]));
	}
}
