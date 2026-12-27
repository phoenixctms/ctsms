// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * The database of the finder tests: every run drops its schema and builds it again from core/db/schema-create.sql and the rows of FinderDataset. Written with JDBC only, so
 * that the rows and their ids do not depend on the Hibernate version under test.
 */
public final class FinderDatabase {

	private static final String URL = System.getProperty("ctsms.finder.jdbcUrl", "jdbc:postgresql://localhost/ctsms_daotest");
	private static final String USERNAME = System.getProperty("ctsms.finder.username", "ctsms_daotest");
	private static final String PASSWORD = System.getProperty("ctsms.finder.password", "ctsms_daotest");
	// the schema of the database is dropped, so its name has to say that it is one for these tests:
	private static final long LOCK_ID = 7238461;
	private static final String REQUIRED_NAME_SUFFIX = "_daotest";

	// keeps the lock until destroy()
	private Connection lockConnection;

	public void create() throws Exception {
		lockConnection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
		try (Statement statement = lockConnection.createStatement(); ResultSet row = statement.executeQuery("select pg_try_advisory_lock(" + LOCK_ID + ")")) {
			row.next();
			if (!row.getBoolean(1)) {
				throw new IllegalStateException("another run of the finder tests uses this database, " + URL);
			}
		}
		try (Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD); Statement statement = connection.createStatement()) {
			checkDatabase(statement);
			ArrayList<String> tables = new ArrayList<String>();
			ArrayList<String> foreignKeys = new ArrayList<String>();
			for (String sql : Files.readString(getBaseDirectory().resolve("db/schema-create.sql"), StandardCharsets.UTF_8).split(";")) {
				if (!sql.isBlank()) {
					(sql.contains("foreign key") ? foreignKeys : tables).add(sql);
				}
			}
			connection.setAutoCommit(false);
			statement.execute("drop schema public cascade");
			statement.execute("create schema public");
			statement.execute(String.join(";", tables));
			// users and key pairs refer to each other, so the foreign keys follow the rows (and check them):
			FinderDatasetWriter rows = new FinderDatasetWriter(connection);
			FinderDataset.insert(rows);
			rows.flush(Boolean.getBoolean("ctsms.finder.reversed"));
			statement.execute(String.join(";", foreignKeys));
			connection.commit();
			connection.setAutoCommit(true);
			// the plans must not depend on whether autovacuum was here already:
			statement.execute("analyze");
		}
	}

	/**
	 * A connection of its own, which sees only what is committed.
	 */
	static Connection openConnection() throws SQLException {
		return DriverManager.getConnection(URL, USERNAME, PASSWORD);
	}

	public void destroy() throws SQLException {
		if (lockConnection != null) {
			lockConnection.close();
		}
	}

	private static void checkDatabase(Statement statement) throws SQLException {
		try (ResultSet row = statement.executeQuery("select datname, datcollate from pg_database where datname = current_database()")) {
			row.next();
			if (!row.getString(1).endsWith(REQUIRED_NAME_SUFFIX)) {
				throw new IllegalStateException("the finder tests drop all tables, so they only run in a database named *" + REQUIRED_NAME_SUFFIX + ", not in " + row.getString(1));
			}
			if (!"C".equals(row.getString(2))) {
				throw new IllegalStateException("the snapshots are sorted with collation C, but " + row.getString(1) + " has " + row.getString(2));
			}
		}
	}

	/**
	 * The directory of the core module.
	 */
	static Path getBaseDirectory() {
		return Path.of(System.getProperty("basedir", "."));
	}
}
