// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Build check (run by the exec-maven-plugin, see pom.xml): fails if a class uses the criteria API of Hibernate, which is gone in Hibernate 6. Queries are made with
 * org.phoenixctms.ctsms.query.criteria instead.
 * <p>
 * The sources show the imports, also unused ones. The class files show the calls that name no class of it, like session.createCriteria(...).list().
 */
public final class LegacyCriteriaCheck {

	private static final Pattern SOURCE_REGEXP = Pattern.compile("\\borg\\.hibernate\\.(criterion|Criteria|internal\\.CriteriaImpl|loader\\.criteria)\\b");
	private static final Pattern CLASS_REGEXP = Pattern.compile("org/hibernate/(criterion/|Criteria\\b|internal/CriteriaImpl\\b|loader/criteria/)");

	private static boolean isLegacy(Path file) throws IOException {
		// class files as well, of which only the names are of interest:
		String content = new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
		return (file.toString().endsWith(".java") ? SOURCE_REGEXP : CLASS_REGEXP).matcher(content).find();
	}

	/**
	 * @param args the directories with sources or class files
	 */
	public static void main(String[] args) throws Exception {
		int count = 0;
		TreeSet<String> found = new TreeSet<String>();
		for (String arg : args) {
			Path directory = Paths.get(arg);
			List<Path> files;
			try (Stream<Path> paths = Files.walk(directory)) {
				files = paths.filter(path -> path.toString().endsWith(".java") || path.toString().endsWith(".class")).collect(Collectors.toList());
			}
			if (files.isEmpty()) {
				throw new IllegalStateException("no sources or classes in " + directory);
			}
			for (Path file : files) {
				count++;
				if (isLegacy(file)) {
					found.add(file.toString());
				}
			}
		}
		if (!found.isEmpty()) {
			throw new IllegalStateException("criteria API of Hibernate (org.hibernate.Criteria, org.hibernate.criterion) used by " + found
					+ ". Use org.phoenixctms.ctsms.query.criteria, in a DAO with this.createCriteria(...). For a class without a source any more: mvn clean.");
		}
		System.out.println("Legacy criteria check: " + count + " files ok");
	}

	private LegacyCriteriaCheck() {
	}
}
