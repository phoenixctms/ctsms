// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.List;

import org.hibernate.QueryException;
import org.hibernate.engine.spi.Mapping;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.Type;

/**
 * The HQL function "sql_restriction('sql with ? for each argument', argument, ...)": a condition in SQL. HQL has no functions as conditions, so it is used as
 * "sql_restriction(...) = true"; PostgreSQL drops the comparison when it plans the query.
 */
public class SqlRestrictionFunction extends SqlExpressionFunction {

	public final static String NAME = "sql_restriction";

	@Override
	public Type getReturnType(Type firstArgumentType, Mapping mapping) throws QueryException {
		return StandardBasicTypes.BOOLEAN;
	}

	@Override
	public String render(Type firstArgumentType, List arguments, SessionFactoryImplementor factory) throws QueryException {
		return "(" + super.render(firstArgumentType, arguments, factory) + ")";
	}
}
