// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.lang.reflect.Array;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.util.date.DateCalc;

/**
 * Writes the result and the statements of a finder call as the text that is kept in the snapshot.
 */
final class FinderCallFormat {

	private static final long RUN_START = System.currentTimeMillis();
	// column aliases Hibernate makes from the column name and the number of the table: "this_.NAME as NAME34_0_"
	private static final Pattern COLUMN_ALIAS_REGEXP = Pattern.compile(" as (?!y\\d+_|col_)\\w+(?=,| from |$)");
	// four or more columns of the same table
	private static final Pattern COLUMN_RUN_REGEXP = Pattern.compile("\\b(\\w+)\\.\\w+(?:, ?\\1\\.\\w+){3,}");
	private static final Pattern IN_LIST_REGEXP = Pattern.compile("\\bin \\((\\?(?: ?, ?\\?)+)\\)");
	private static final Pattern CLAUSE_REGEXP = Pattern.compile(" (?=(from|(?<!left )join|left join|cross join|where|group by|order by|offset|fetch first) )");

	/**
	 * Entities as their class and ids, in the order of the finder if the finder sorts, else sorted by id: the order of rows of a statement without "order by" means nothing.
	 */
	static List<String> formatResult(Object result, Long rowCount, boolean sorted) throws Exception {
		ArrayList<String> lines = new ArrayList<String>();
		if (result instanceof Collection) {
			ArrayList<String> items = new ArrayList<String>();
			String entityName = null;
			for (Object item : (Collection<?>) result) {
				entityName = entityName != null ? entityName : getEntityName(item);
				items.add(formatItem(item, entityName));
			}
			if (!sorted) {
				Collections.sort(items);
			}
			lines.add("count: " + items.size());
			lines.add((entityName != null ? entityName + " " : "") + (sorted ? "in this order: " : "in any order: ") + String.join(" ", items));
		} else {
			String entityName = getEntityName(result);
			lines.add((entityName != null ? entityName + " " : "") + "value: " + formatItem(result, entityName));
		}
		if (rowCount != null) {
			lines.add("row count: " + rowCount);
		}
		return lines;
	}

	private static String getEntityName(Object item) {
		// the class of an entity, also of a proxy (ProbandImpl$HibernateProxy$x):
		String name = item != null ? item.getClass().getSimpleName() : "";
		int i = name.indexOf("Impl");
		return i > 0 ? name.substring(0, i) : null;
	}

	private static String formatItem(Object item, String entityName) throws Exception {
		if (item == null) {
			return "null";
		} else if (item instanceof Object[]) {
			ArrayList<String> parts = new ArrayList<String>();
			for (Object part : (Object[]) item) {
				parts.add(formatItem(part, getEntityName(part)));
			}
			return "(" + String.join(", ", parts) + ")";
		} else if (item instanceof Map) {
			// a row of a criteria with ALIAS_TO_ENTITY_MAP
			TreeMap<String, String> parts = new TreeMap<String, String>();
			for (Map.Entry<?, ?> part : ((Map<?, ?>) item).entrySet()) {
				parts.put(String.valueOf(part.getKey()), formatItem(part.getValue(), null));
			}
			return parts.toString();
		} else if (getEntityName(item) != null) {
			String id = String.valueOf(item.getClass().getMethod("getId").invoke(item));
			return getEntityName(item).equals(entityName) ? id : getEntityName(item) + " " + id;
		}
		return formatValue(item);
	}

	/**
	 * Statements with the same text are written once, with one line of parameters per execution: a finder that loads each entity of its result shows as such.
	 */
	static List<String> formatStatements(List<SqlRecorder.Execution> executions, boolean sorted, VariablePeriod period) {
		LinkedHashMap<String, List<String>> statements = new LinkedHashMap<String, List<String>>();
		for (SqlRecorder.Execution execution : executions) {
			ArrayList<String> values = new ArrayList<String>();
			for (Object value : execution.getParameters()) {
				values.add(formatParameter(value, period));
			}
			sortInLists(execution.getSql(), values);
			statements.computeIfAbsent(normalize(execution.getSql()), sql -> new ArrayList<String>()).add(String.join(", ", values));
		}
		ArrayList<String> lines = new ArrayList<String>();
		for (Map.Entry<String, List<String>> statement : statements.entrySet()) {
			List<String> rows = statement.getValue();
			lines.add("sql, executed " + rows.size() + "x:");
			for (String line : statement.getKey().split("\n")) {
				lines.add("  " + line);
			}
			if (!sorted) {
				// loaded in the order of the rows, see formatResult
				Collections.sort(rows);
			}
			for (String row : rows) {
				if (!row.isEmpty()) {
					lines.add("  -- " + row);
				}
			}
		}
		return lines;
	}

	/**
	 * The order of the values in "in (?, ?)" (in HQL "in (? , ?)") means nothing, and that of the ids of a batch fetch differs from run to run.
	 */
	private static void sortInLists(String sql, List<String> values) {
		Matcher list = IN_LIST_REGEXP.matcher(sql);
		while (list.find()) {
			int first = countParameters(sql.substring(0, list.start()));
			Collections.sort(values.subList(first, first + countParameters(list.group(1))));
		}
	}

	private static int countParameters(String sql) {
		return (int) sql.chars().filter(c -> c == '?').count();
	}

	/**
	 * Whether a statement on the table of the entities of the result has an "order by". Finders also read other tables sorted on their way.
	 */
	static boolean isSorted(Object result, List<SqlRecorder.Execution> executions) {
		String entityName = result instanceof Collection && !((Collection<?>) result).isEmpty() ? getEntityName(((Collection<?>) result).iterator().next()) : null;
		// PROBAND_GROUP of ProbandGroup, users of User:
		Pattern table = entityName != null ? Pattern.compile("(from|join) " + entityName + "s? ", Pattern.CASE_INSENSITIVE) : null;
		for (SqlRecorder.Execution execution : executions) {
			if (removeParentheses(execution.getSql()).contains(" order by ") && (table == null || table.matcher(execution.getSql().replace("_", "")).find())) {
				return true;
			}
		}
		return false;
	}

	private static String removeParentheses(String sql) {
		StringBuilder result = new StringBuilder();
		int depth = 0;
		for (char c : sql.toCharArray()) {
			depth -= c == ')' ? 1 : 0;
			if (depth == 0) {
				result.append(c);
			}
			depth += c == '(' ? 1 : 0;
		}
		return result.toString();
	}

	private static String normalize(String sql) {
		String text = sql.trim().replaceAll("\\s+", " ");
		text = COLUMN_ALIAS_REGEXP.matcher(text).replaceAll("");
		return CLAUSE_REGEXP.matcher(collapseColumns(text)).replaceAll("\n");
	}

	/**
	 * "this_.ID, this_.NAME, ..." becomes "this_.{25 columns}": which columns an entity has is a matter of the mapping, not of the finder.
	 */
	private static String collapseColumns(String sql) {
		StringBuilder result = new StringBuilder();
		int end = 0;
		// also those of subselects and unions:
		for (int select = sql.indexOf("select "); select >= 0; select = sql.indexOf("select ", end)) {
			result.append(sql, end, select);
			int from = sql.indexOf(" from ", select);
			end = from >= 0 ? from : sql.length();
			result.append(COLUMN_RUN_REGEXP.matcher(sql.substring(select, end)).replaceAll(run -> run.group(1) + ".{" + run.group().split(",").length + " columns}"));
		}
		return result.append(sql.substring(end)).toString();
	}

	private static String formatValue(Object value) {
		if (value instanceof String) {
			return "'" + ((String) value).replace("\n", "\\n") + "'";
		} else if (value instanceof byte[]) {
			return "x'" + HexFormat.of().formatHex((byte[]) value) + "'";
		} else if (value instanceof Date) {
			return formatDate((Date) value);
		} else if (value != null && value.getClass().isArray()) {
			return value.getClass().getComponentType().getSimpleName() + "[" + Array.getLength(value) + "]";
		} else if (value instanceof java.sql.Array) {
			// the ids of a batch
			try {
				return "array" + Arrays.toString((Object[]) ((java.sql.Array) value).getArray());
			} catch (SQLException e) {
				throw new IllegalArgumentException(e);
			}
		} else if (value == null || value instanceof Number || value instanceof Boolean) {
			return String.valueOf(value);
		}
		// its toString may differ from run to run
		throw new IllegalArgumentException("no format for " + value.getClass().getName());
	}

	private static String formatParameter(Object value, VariablePeriod period) {
		if (period != null && (value instanceof java.sql.Date || value instanceof Timestamp)) {
			Date runStart = new Date(RUN_START);
			Date now = new Date();
			if (value instanceof Timestamp && ((Date) value).getTime() == DateCalc.addInterval(DateCalc.getStartOfDay(now), period, null).getTime()) {
				return "<today + " + period + ">";
			} else if (value instanceof Timestamp && ((Date) value).getTime() == DateCalc.subInterval(DateCalc.getStartOfDay(now), period, null).getTime()) {
				return "<today - " + period + ">";
			} else if (isBetween((Date) value, DateCalc.addInterval(runStart, period, null), DateCalc.addInterval(now, period, null))) {
				return value instanceof Timestamp ? "<now + " + period + ">" : "<today + " + period + ">";
			} else if (isBetween((Date) value, DateCalc.subInterval(runStart, period, null), DateCalc.subInterval(now, period, null))) {
				return value instanceof Timestamp ? "<now - " + period + ">" : "<today - " + period + ">";
			}
		}
		return formatValue(value);
	}

	private static boolean isBetween(Date value, Date from, Date to) {
		if (value instanceof java.sql.Date) {
			return value.toString().equals(new java.sql.Date(to.getTime()).toString());
		}
		return value.getTime() >= from.getTime() && value.getTime() <= to.getTime();
	}

	private static String formatDate(Date value) {
		long now = System.currentTimeMillis();
		if (value instanceof Time) {
			return value.toString();
		} else if (value instanceof java.sql.Date) {
			String date = value.toString();
			return date.equals(new java.sql.Date(now).toString()) ? "<today>" : date;
		} else if (value.getTime() >= RUN_START && value.getTime() <= now) {
			return "<now>";
		} else if (value.getTime() >= getDayBefore(RUN_START) && value.getTime() <= getDayBefore(now)) {
			// recent_journal_entry_period in the settings:
			return "<a day ago>";
		} else if (value.equals(new Timestamp(DateCalc.getStartOfDay(new Date(now)).getTime()))) {
			return "<today>";
		}
		return new SimpleDateFormat(value instanceof Timestamp || value.getTime() % 1000 != 0 ? "yyyy-MM-dd HH:mm:ss.SSS" : "yyyy-MM-dd HH:mm:ss").format(value);
	}

	private static long getDayBefore(long time) {
		return DateCalc.subInterval(new Date(time), VariablePeriod.EXPLICIT, 1l).getTime();
	}

	private FinderCallFormat() {
	}
}
