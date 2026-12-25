// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The snapshot file of a test class: per finder (test method) its calls, and per call the lines of FinderCallFormat.
 */
final class FinderSnapshot {

	private static final String CALL_PREFIX = "== ";
	private static final String CALL_SEPARATOR = ": ";
	static final String SQL_PREFIX = "sql, ";

	// sorted by finder, so that the order the test methods run in does not matter:
	private final TreeMap<String, LinkedHashMap<String, List<String>>> finders = new TreeMap<String, LinkedHashMap<String, List<String>>>();

	static FinderSnapshot read(Path file) throws IOException {
		FinderSnapshot snapshot = new FinderSnapshot();
		if (Files.exists(file)) {
			List<String> lines = null;
			for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
				if (line.startsWith(CALL_PREFIX)) {
					int i = line.indexOf(CALL_SEPARATOR);
					lines = new ArrayList<String>();
					snapshot.put(line.substring(CALL_PREFIX.length(), i), line.substring(i + CALL_SEPARATOR.length()), lines);
				} else if (lines != null && !line.isEmpty()) {
					lines.add(line);
				}
			}
		}
		return snapshot;
	}

	void write(Path file) throws IOException {
		StringBuilder text = new StringBuilder();
		for (Map.Entry<String, LinkedHashMap<String, List<String>>> finder : finders.entrySet()) {
			for (Map.Entry<String, List<String>> call : finder.getValue().entrySet()) {
				text.append(CALL_PREFIX).append(finder.getKey()).append(CALL_SEPARATOR).append(call.getKey()).append('\n');
				for (String line : call.getValue()) {
					text.append(line).append('\n');
				}
				text.append('\n');
			}
		}
		Files.createDirectories(file.getParent());
		Files.writeString(file, text, StandardCharsets.UTF_8);
	}

	void put(String finder, String call, List<String> lines) {
		if (finders.computeIfAbsent(finder, name -> new LinkedHashMap<String, List<String>>()).put(call, lines) != null) {
			throw new IllegalArgumentException("two calls named '" + finder + CALL_SEPARATOR + call + "'");
		}
	}

	List<String> get(String finder, String call) {
		return getCalls(finder).get(call);
	}

	Map<String, List<String>> getCalls(String finder) {
		return finders.getOrDefault(finder, new LinkedHashMap<String, List<String>>());
	}

	Set<String> getFinders() {
		return finders.keySet();
	}

	void remove(String finder) {
		finders.remove(finder);
	}
}
