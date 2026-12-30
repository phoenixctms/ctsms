// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.Callable;

import org.springframework.jdbc.datasource.SingleConnectionDataSource;

/**
 * One connection for all calls of the finder tests, which run one after the other. The tests of concurrent sessions get a new connection for each session, like from the pool of
 * the application.
 */
public class FinderDataSource extends SingleConnectionDataSource {

	private static final ThreadLocal<Boolean> OWN_CONNECTIONS = new ThreadLocal<Boolean>();

	/**
	 * Runs the call with a connection for each session the thread opens.
	 */
	static <T> T callWithOwnConnections(Callable<T> call) throws Exception {
		OWN_CONNECTIONS.set(true);
		try {
			return call.call();
		} finally {
			OWN_CONNECTIONS.remove();
		}
	}

	@Override
	public Connection getConnection() throws SQLException {
		return OWN_CONNECTIONS.get() != null ? FinderDatabase.openConnection() : super.getConnection();
	}
}
