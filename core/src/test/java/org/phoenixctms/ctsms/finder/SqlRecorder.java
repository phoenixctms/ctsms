// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.QueryExecutionListener;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;

/**
 * Listens at the data source (below Hibernate, so it does not depend on its version) and keeps the statements of one finder call with their bound parameters.
 */
public final class SqlRecorder implements QueryExecutionListener {

	static final class Execution {

		private final String sql;
		private final List<Object> parameters;

		private Execution(String sql, List<Object> parameters) {
			this.sql = sql;
			this.parameters = parameters;
		}

		String getSql() {
			return sql;
		}

		List<Object> getParameters() {
			return parameters;
		}
	}

	private static final SqlRecorder INSTANCE = new SqlRecorder();

	/**
	 * Used by applicationContext-finderTest.xml.
	 */
	public static DataSource proxy(DataSource dataSource) {
		return ProxyDataSourceBuilder.create(dataSource).listener(INSTANCE).build();
	}

	static void start() {
		INSTANCE.executions = new ArrayList<Execution>();
	}

	static List<Execution> stop() {
		List<Execution> executions = INSTANCE.executions;
		INSTANCE.executions = null;
		return executions;
	}

	private List<Execution> executions;

	private SqlRecorder() {
	}

	@Override
	public void beforeQuery(ExecutionInfo execution, List<QueryInfo> queries) {
		if (executions == null) {
			return;
		}
		for (QueryInfo query : queries) {
			// one list of parameters, more only for a batch:
			for (List<ParameterSetOperation> operations : query.getParametersList()) {
				Object[] parameters = new Object[operations.size()];
				for (ParameterSetOperation operation : operations) {
					Object[] args = operation.getArgs();
					// setNull(index, type) has the type as second argument, not a value:
					parameters[(Integer) args[0] - 1] = ParameterSetOperation.isSetNullParameterOperation(operation) ? null : getContent(args[1]);
				}
				executions.add(new Execution(query.getQuery(), java.util.Arrays.asList(parameters)));
			}
		}
	}

	/**
	 * Hibernate binds long texts and binaries as streams. They are read before the driver reads them, and set back to their start.
	 */
	private static Object getContent(Object parameter) {
		try {
			if (parameter instanceof StringReader) {
				StringReader reader = (StringReader) parameter;
				StringWriter content = new StringWriter();
				reader.transferTo(content);
				reader.reset();
				return content.toString();
			} else if (parameter instanceof ByteArrayInputStream) {
				ByteArrayInputStream stream = (ByteArrayInputStream) parameter;
				byte[] content = stream.readAllBytes();
				stream.reset();
				return content;
			}
			return parameter;
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@Override
	public void afterQuery(ExecutionInfo execution, List<QueryInfo> queries) {
	}
}
