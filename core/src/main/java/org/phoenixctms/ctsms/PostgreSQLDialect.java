package org.phoenixctms.ctsms;

import org.hibernate.Hibernate;
import org.hibernate.dialect.function.SQLFunctionTemplate;
import org.hibernate.dialect.function.StandardSQLFunction;
import org.phoenixctms.ctsms.security.SearchHashColumn;

//https://forum.hibernate.org/viewtopic.php?f=1&t=1003143&p=2426758&hilit=UPGRADE_NOWAIT#p2426758
public class PostgreSQLDialect extends org.hibernate.dialect.PostgreSQLDialect {

	public PostgreSQLDialect() {
		super();
		registerFunction("minute", new SQLFunctionTemplate(Hibernate.INTEGER, "extract(minute from ?1)"));
		registerFunction("hour", new SQLFunctionTemplate(Hibernate.INTEGER, "extract(hour from ?1)"));
		// the position of a token in a search hash; the first argument is the token for the hashes of before:
		registerFunction("hashlocate", new SQLFunctionTemplate(Hibernate.INTEGER, SearchHashColumn.getPositionSql("?1", "?2", "?3")));
		// regular expressions of criteria (an unregistered regexp_replace inside a || concatenation loses its argument commas):
		registerFunction("textregexeq", new StandardSQLFunction("textregexeq", Hibernate.BOOLEAN));
		registerFunction("texticregexeq", new StandardSQLFunction("texticregexeq", Hibernate.BOOLEAN));
		registerFunction("regexp_replace", new StandardSQLFunction("regexp_replace", Hibernate.STRING));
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
}