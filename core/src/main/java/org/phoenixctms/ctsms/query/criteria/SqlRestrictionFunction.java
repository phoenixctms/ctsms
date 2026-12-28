// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.List;

import org.hibernate.QueryException;
import org.hibernate.dialect.function.SQLFunction;
import org.hibernate.engine.spi.Mapping;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.Type;

/**
 * The HQL function "sql_restriction('sql with ? for each argument', argument, ...)": a condition in SQL. HQL has no functions as conditions, so it is used as
 * "sql_restriction(...) = true"; PostgreSQL drops the comparison when it plans the query.
 */
public class SqlRestrictionFunction implements SQLFunction {

	public final static String NAME = "sql_restriction";

	@Override
	public boolean hasArguments() {
		return true;
	}

	@Override
	public boolean hasParenthesesIfNoArguments() {
		return true;
	}

	@Override
	public Type getReturnType(Type firstArgumentType, Mapping mapping) throws QueryException {
		return StandardBasicTypes.BOOLEAN;
	}

	@Override
	public String render(Type firstArgumentType, List arguments, SessionFactoryImplementor factory) throws QueryException {
		String literal = (String) arguments.get(0);
		String pattern = literal.substring(1, literal.length() - 1).replace("''", "'");
		StringBuilder sql = new StringBuilder("(");
		int start = 0;
		for (int i = 1; i < arguments.size(); i++) {
			int end = pattern.indexOf('?', start);
			if (end < 0) {
				throw new QueryException("more arguments than question marks: " + pattern);
			}
			sql.append(pattern, start, end).append(arguments.get(i));
			start = end + 1;
		}
		if (pattern.indexOf('?', start) >= 0) {
			throw new QueryException("more question marks than arguments: " + pattern);
		}
		return sql.append(pattern, start, pattern.length()).append(")").toString();
	}
}
