package org.phoenixctms.ctsms.query.criteria;

import java.util.List;
import org.hibernate.metamodel.model.domain.ReturnableType;
import org.hibernate.query.sqm.function.AbstractSqmSelfRenderingFunctionDescriptor;
import org.hibernate.query.sqm.produce.function.*;
import org.hibernate.sql.ast.SqlAstTranslator;
import org.hibernate.sql.ast.spi.SqlAppender;
import org.hibernate.sql.ast.tree.SqlAstNode;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.spi.TypeConfiguration;

/** sql_restriction of Hibernate 7.4: the builtin sql() as a boolean, in brackets */
public class SqlRestrictionFunction extends AbstractSqmSelfRenderingFunctionDescriptor {
	public final static String NAME = "sql_restriction";
	private final org.hibernate.dialect.function.SqlFunction sql = new org.hibernate.dialect.function.SqlFunction();

	public SqlRestrictionFunction(TypeConfiguration types) {
		super(NAME, StandardArgumentsValidators.min(1), StandardFunctionReturnTypeResolvers.invariant(types.getBasicTypeRegistry().resolve(StandardBasicTypes.BOOLEAN)), null);
	}

	public void render(SqlAppender appender, List<? extends SqlAstNode> arguments, ReturnableType<?> returnType, SqlAstTranslator<?> walker) {
		appender.appendSql("(");
		sql.render(appender, arguments, returnType, walker);
		appender.appendSql(")");
	}
}
