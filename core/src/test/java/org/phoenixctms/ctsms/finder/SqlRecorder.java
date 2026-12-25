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
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.MethodExecutionContext;
import net.ttddyy.dsproxy.listener.MethodExecutionListener;
import net.ttddyy.dsproxy.listener.QueryExecutionListener;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;

/**
 * Listens at the data source (below Hibernate, so it does not depend on its version) and keeps the statements of one finder call with their bound parameters.
 */
public final class SqlRecorder implements QueryExecutionListener, MethodExecutionListener {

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
		return ProxyDataSourceBuilder.create(dataSource).listener(INSTANCE).methodListener(INSTANCE).build();
	}

	static void start() {
		INSTANCE.executions = new ArrayList<Execution>();
		INSTANCE.streamContents.clear();
	}

	static List<Execution> stop() {
		List<Execution> executions = INSTANCE.executions;
		INSTANCE.executions = null;
		return executions;
	}

	private List<Execution> executions;
	private final Map<Object, Object> streamContents = new IdentityHashMap<Object, Object>();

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
					parameters[(Integer) args[0] - 1] = ParameterSetOperation.isSetNullParameterOperation(operation) ? null : streamContents.getOrDefault(args[1], args[1]);
				}
				executions.add(new Execution(query.getQuery(), java.util.Arrays.asList(parameters)));
			}
		}
	}

	/**
	 * Hibernate binds long texts and binaries as streams. The driver may read them as soon as they are set, so their content is taken before that, and they are set back to
	 * their start.
	 */
	@Override
	public void beforeMethod(MethodExecutionContext execution) {
		if (executions == null || execution.getMethodArgs() == null) {
			return;
		}
		for (Object arg : execution.getMethodArgs()) {
			try {
				if (arg instanceof StringReader) {
					StringWriter content = new StringWriter();
					((StringReader) arg).transferTo(content);
					((StringReader) arg).reset();
					streamContents.put(arg, content.toString());
				} else if (arg instanceof ByteArrayInputStream) {
					streamContents.put(arg, ((ByteArrayInputStream) arg).readAllBytes());
					((ByteArrayInputStream) arg).reset();
				}
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
	}

	@Override
	public void afterMethod(MethodExecutionContext execution) {
	}

	@Override
	public void afterQuery(ExecutionInfo execution, List<QueryInfo> queries) {
	}
}
