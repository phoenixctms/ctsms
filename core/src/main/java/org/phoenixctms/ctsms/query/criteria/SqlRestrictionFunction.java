// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import java.util.List;

import org.hibernate.dialect.function.SqlFunction;
import org.hibernate.metamodel.model.domain.ReturnableType;
import org.hibernate.query.sqm.function.AbstractSqmSelfRenderingFunctionDescriptor;
import org.hibernate.query.sqm.produce.function.StandardArgumentsValidators;
import org.hibernate.query.sqm.produce.function.StandardFunctionReturnTypeResolvers;
import org.hibernate.sql.ast.SqlAstTranslator;
import org.hibernate.sql.ast.spi.SqlAppender;
import org.hibernate.sql.ast.tree.SqlAstNode;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.spi.TypeConfiguration;

/**
 * The function "sql_restriction" of HQL, a condition in SQL: like the function "sql" of Hibernate, but a boolean, and in brackets.
 */
public class SqlRestrictionFunction extends AbstractSqmSelfRenderingFunctionDescriptor {

	public final static String NAME = "sql_restriction";
	private final SqlFunction sql = new SqlFunction();

	public SqlRestrictionFunction(TypeConfiguration types) {
		super(NAME, StandardArgumentsValidators.min(1), StandardFunctionReturnTypeResolvers.invariant(types.getBasicTypeRegistry().resolve(StandardBasicTypes.BOOLEAN)), null);
	}

	@Override
	public void render(SqlAppender appender, List<? extends SqlAstNode> arguments, ReturnableType<?> returnType, SqlAstTranslator<?> translator) {
		appender.appendSql("(");
		sql.render(appender, arguments, returnType, translator);
		appender.appendSql(")");
	}
}
