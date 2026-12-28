package org.phoenixctms.ctsms;

import java.util.Iterator;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.model.relational.SqlStringGenerationContext;
import org.hibernate.dialect.Dialect;
import org.hibernate.dialect.function.SQLFunctionTemplate;
import org.hibernate.dialect.function.StandardSQLFunction;
import org.hibernate.dialect.unique.DefaultUniqueDelegate;
import org.hibernate.dialect.unique.UniqueDelegate;
import org.hibernate.mapping.Column;
import org.hibernate.mapping.Table;
import org.hibernate.mapping.UniqueKey;
import org.hibernate.type.StandardBasicTypes;
import org.phoenixctms.ctsms.query.criteria.SqlExpressionFunction;
import org.phoenixctms.ctsms.query.criteria.SqlRestrictionFunction;
import org.phoenixctms.ctsms.security.SearchHashColumn;

//https://forum.hibernate.org/viewtopic.php?f=1&t=1003143&p=2426758&hilit=UPGRADE_NOWAIT#p2426758
public class PostgreSQLDialect extends org.hibernate.dialect.PostgreSQLDialect {

	/**
	 * Declares unique columns and keys within "create table", so that PostgreSQL gives the constraints their names, like in all existing databases. Hibernate itself would add them
	 * afterwards under names of its own.
	 */
	private static class InlineUniqueDelegate extends DefaultUniqueDelegate {

		InlineUniqueDelegate(Dialect dialect) {
			super(dialect);
		}

		@Override
		public String getAlterTableToAddUniqueKeyCommand(UniqueKey uniqueKey, Metadata metadata, SqlStringGenerationContext context) {
			return null;
		}

		@Override
		public String getAlterTableToDropUniqueKeyCommand(UniqueKey uniqueKey, Metadata metadata, SqlStringGenerationContext context) {
			return null;
		}

		@Override
		public String getColumnDefinitionUniquenessFragment(Column column, SqlStringGenerationContext context) {
			return " unique";
		}

		@Override
		public String getTableCreationUniqueConstraintsFragment(Table table, SqlStringGenerationContext context) {
			StringBuilder result = new StringBuilder();
			Iterator<UniqueKey> it = table.getUniqueKeyIterator();
			while (it.hasNext()) {
				UniqueKey uniqueKey = it.next();
				// Hibernate makes a key of each unique column too
				if (uniqueKey.getColumnSpan() > 1 || !uniqueKey.getColumn(0).isUnique()) {
					result.append(", ").append(uniqueConstraintSql(uniqueKey));
				}
			}
			return result.toString();
		}
	}

	private final UniqueDelegate uniqueDelegate;

	public PostgreSQLDialect() {
		super();
		uniqueDelegate = new InlineUniqueDelegate(this);
		registerFunction("minute", new SQLFunctionTemplate(StandardBasicTypes.INTEGER, "extract(minute from ?1)"));
		registerFunction("hour", new SQLFunctionTemplate(StandardBasicTypes.INTEGER, "extract(hour from ?1)"));
		// the position of a token in a search hash; the first argument is the token for the hashes of before:
		registerFunction("hashlocate", new SQLFunctionTemplate(StandardBasicTypes.INTEGER, SearchHashColumn.getPositionSql("?1", "?2", "?3")));
		// regular expressions of criteria (an unregistered regexp_replace inside a || concatenation loses its argument commas):
		registerFunction("textregexeq", new StandardSQLFunction("textregexeq", StandardBasicTypes.BOOLEAN));
		registerFunction("texticregexeq", new StandardSQLFunction("texticregexeq", StandardBasicTypes.BOOLEAN));
		registerFunction("regexp_replace", new StandardSQLFunction("regexp_replace", StandardBasicTypes.STRING));
		// SQL within the queries of the criteria builder:
		registerFunction(SqlExpressionFunction.NAME, new SqlExpressionFunction());
		registerFunction(SqlRestrictionFunction.NAME, new SqlRestrictionFunction());
	}

	@Override
	public String getForUpdateNowaitString() {
		return " for update nowait";
	}

	@Override
	public String getForUpdateNowaitString(String aliases) {
		return " for update of " + aliases + " nowait";
	}

	@Override
	public String getForUpdateString(String aliases) {
		return " for update of " + aliases;
	}

	@Override
	public UniqueDelegate getUniqueDelegate() {
		return uniqueDelegate;
	}
}
