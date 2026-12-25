// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Inserts rows with fixed ids. Only the columns a finder looks at have to be given; the other columns that must not be null get a value made from their type, table, name
 * and id. A reference that must not be null has no such value and has to be given.
 */
final class FinderDatasetWriter {

	private static final Timestamp DEFAULT_TIMESTAMP = Timestamp.valueOf("2020-01-01 00:00:00");

	private static final class Column {

		private final int type;
		private final boolean required;

		private Column(int type, boolean required) {
			this.type = type;
			this.required = required;
		}
	}

	private static final class Row {

		private final String table;
		private final LinkedHashMap<String, Object> values;

		private Row(String table, LinkedHashMap<String, Object> values) {
			this.table = table;
			this.values = values;
		}
	}

	private final Connection connection;
	private final ArrayList<Row> rows = new ArrayList<Row>();
	private final TreeMap<String, LinkedHashMap<String, Column>> tables = new TreeMap<String, LinkedHashMap<String, Column>>();

	FinderDatasetWriter(Connection connection) throws SQLException {
		this.connection = connection;
		try (ResultSet columns = connection.getMetaData().getColumns(null, "public", "%", "%")) {
			while (columns.next()) {
				tables.computeIfAbsent(columns.getString("TABLE_NAME"), name -> new LinkedHashMap<String, Column>()).put(columns.getString("COLUMN_NAME"),
						new Column(columns.getInt("DATA_TYPE"), "NO".equals(columns.getString("IS_NULLABLE"))));
			}
		}
	}

	/**
	 * @param values column name, value, column name, value ...
	 */
	void insert(String table, long id, Object... values) throws Exception {
		LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
		row.put("id", id);
		for (int i = 0; i < values.length; i += 2) {
			row.put((String) values[i], values[i + 1]);
		}
		for (Map.Entry<String, Column> column : getColumns(table).entrySet()) {
			if (column.getValue().required && !row.containsKey(column.getKey())) {
				row.put(column.getKey(), getDefault(table, column.getKey(), column.getValue().type, id));
			}
		}
		rows.add(new Row(table, row));
	}

	/**
	 * A row of a table without id (many to many).
	 */
	void link(String table, String column, long id, String otherColumn, long otherId) throws Exception {
		LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
		row.put(column, id);
		row.put(otherColumn, otherId);
		rows.add(new Row(table, row));
	}

	/**
	 * Writes the rows to the database.
	 *
	 * @param reversed in the reversed order, so statements without a complete "order by" are likely to return them differently
	 */
	void flush(boolean reversed) throws SQLException {
		if (reversed) {
			Collections.reverse(rows);
		}
		for (Row row : rows) {
			write(row.table, row.values);
		}
		rows.clear();
	}

	private Map<String, Column> getColumns(String table) {
		LinkedHashMap<String, Column> columns = tables.get(table.toLowerCase(Locale.ROOT));
		if (columns == null) {
			throw new IllegalArgumentException("no table " + table);
		}
		return columns;
	}

	private void write(String table, LinkedHashMap<String, Object> row) throws SQLException {
		String sql = "insert into " + table + " (" + String.join(", ", row.keySet()) + ") values (" + "?, ".repeat(row.size() - 1) + "?)";
		try (PreparedStatement statement = connection.prepareStatement(sql)) {
			int i = 1;
			for (Map.Entry<String, Object> value : row.entrySet()) {
				Column column = getColumns(table).get(value.getKey());
				if (column == null) {
					throw new IllegalArgumentException("no column " + table + "." + value.getKey());
				}
				statement.setObject(i++, value.getValue(), column.type);
			}
			statement.executeUpdate();
		}
	}

	private static Object getDefault(String table, String column, int type, long id) throws Exception {
		if (column.endsWith("_fk")) {
			throw new IllegalArgumentException(table + "." + column + " must be given (id " + id + ")");
		}
		String text = table + "." + column + "." + id;
		switch (type) {
			case Types.BIGINT:
			case Types.INTEGER:
			case Types.DOUBLE:
				return 0;
			case Types.BIT:
			case Types.BOOLEAN:
				return false;
			case Types.VARCHAR:
				return text;
			case Types.BINARY:
				// unique, as the encrypted columns are:
				return MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
			case Types.TIMESTAMP:
				return DEFAULT_TIMESTAMP;
			case Types.DATE:
				return new Date(DEFAULT_TIMESTAMP.getTime());
			case Types.TIME:
				return new Time(DEFAULT_TIMESTAMP.getTime());
			default:
				throw new IllegalArgumentException("no default for " + text + " (type " + type + ")");
		}
	}
}
