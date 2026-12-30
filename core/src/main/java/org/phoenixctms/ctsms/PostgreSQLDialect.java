package org.phoenixctms.ctsms;

import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.dialect.Dialect;
import org.hibernate.dialect.unique.CreateTableUniqueDelegate;
import org.hibernate.dialect.unique.UniqueDelegate;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;
import org.hibernate.mapping.UniqueKey;
import org.hibernate.query.sqm.function.SqmFunctionRegistry;
import org.hibernate.type.BasicType;
import org.hibernate.type.BasicTypeRegistry;
import org.hibernate.type.StandardBasicTypes;
import org.phoenixctms.ctsms.query.criteria.SqlRestrictionFunction;
import org.phoenixctms.ctsms.security.SearchHashColumn;

public class PostgreSQLDialect extends org.hibernate.dialect.PostgreSQLDialect {

	/**
	 * Declares unique columns and keys within "create table", so that PostgreSQL gives the constraints their names, like in all existing databases.
	 */
	private static class InlineUniqueDelegate extends CreateTableUniqueDelegate {

		InlineUniqueDelegate(Dialect dialect) {
			super(dialect);
		}

		@Override
		protected void appendUniqueConstraint(StringBuilder fragment, UniqueKey uniqueKey) {
			fragment.append(", ").append(uniqueConstraintSql(uniqueKey));
		}
	}

	private final UniqueDelegate uniqueDelegate = new InlineUniqueDelegate(this);

	public PostgreSQLDialect() {
		super();
	}

	public PostgreSQLDialect(DialectResolutionInfo info) {
		super(info);
	}

	@Override
	public void initializeFunctionRegistry(FunctionContributions functionContributions) {
		super.initializeFunctionRegistry(functionContributions);
		SqmFunctionRegistry functions = functionContributions.getFunctionRegistry();
		BasicTypeRegistry types = functionContributions.getTypeConfiguration().getBasicTypeRegistry();
		BasicType<Boolean> booleanType = types.resolve(StandardBasicTypes.BOOLEAN);
		// the position of a token in a search hash; the first argument is the token for the hashes of before:
		functions.patternDescriptorBuilder("hashlocate", SearchHashColumn.getPositionSql("?1", "?2", "?3")).setExactArgumentCount(3)
				.setInvariantType(types.resolve(StandardBasicTypes.INTEGER)).register();
		// regular expressions of criteria:
		functions.namedDescriptorBuilder("textregexeq").setExactArgumentCount(2).setInvariantType(booleanType).register();
		functions.namedDescriptorBuilder("texticregexeq").setExactArgumentCount(2).setInvariantType(booleanType).register();
		functions.namedDescriptorBuilder("regexp_replace").setArgumentCountBetween(3, 4).setInvariantType(types.resolve(StandardBasicTypes.STRING)).register();
		// SQL within the queries of the criteria builder:
		functions.register(SqlRestrictionFunction.NAME, new SqlRestrictionFunction(functionContributions.getTypeConfiguration()));
	}

	/**
	 * Hibernate 7 has "for no key update", which does not lock out the insert of a row that refers to the locked one.
	 */
	@Override
	public String getForUpdateString() {
		return " for update";
	}

	@Override
	public UniqueDelegate getUniqueDelegate() {
		return uniqueDelegate;
	}
}
