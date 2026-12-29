package org.phoenixctms.ctsms.executable;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.tool.schema.spi.SchemaManagementToolCoordinator;

/**
 * Writes the scripts that create and drop the database schema (core/db/schema-create.sql, schema-drop.sql) from the mapping files. No database is needed. Run by the
 * exec-maven-plugin in a built source tree, see core/pom.xml:
 * <p>
 * mvn -f core/pom.xml exec:java@schema-scripts
 * <p>
 * The names of the settings are those both Hibernate 5.6 and 7 know, or each ignores what only the other one knows.
 */
public final class SchemaScripts {

	/**
	 * Arguments: directory with the mapping files, their extension, class of the dialect, output file of the create script, output file of the drop script.
	 */
	public static void main(String[] args) throws Exception {
		write(Path.of(args[0]), args[1], args[2], Path.of(args[3]), Path.of(args[4]));
	}

	public static void write(Path mappingsDir, String extension, String dialectClass, Path createFile, Path dropFile) throws IOException {
		StringWriter create = new StringWriter();
		StringWriter drop = new StringWriter();
		generate(getMappingFiles(mappingsDir, extension), dialectClass, create, drop);
		// not before both are complete
		replace(createFile, create.toString());
		replace(dropFile, drop.toString());
	}

	private static void generate(List<Path> mappingFiles, String dialectClass, StringWriter create, StringWriter drop) {
		Map<String, Object> settings = new HashMap<String, Object>();
		settings.put("hibernate.dialect", dialectClass);
		// without a connection to the database, for Hibernate 5 and 7
		settings.put("hibernate.temp.use_jdbc_metadata_defaults", "false");
		settings.put("hibernate.boot.allow_jdbc_metadata_access", "false");
		// Hibernate 7 would sort the columns of the keys
		settings.put("hibernate.column_ordering_strategy", "legacy");
		settings.put("hibernate.format_sql", "true");
		settings.put("hibernate.hbm2ddl.delimiter", ";");
		settings.put("hibernate.hbm2ddl.halt_on_error", "true");
		settings.put("jakarta.persistence.schema-generation.scripts.action", "drop-and-create");
		settings.put("jakarta.persistence.schema-generation.scripts.create-target", create);
		settings.put("jakarta.persistence.schema-generation.scripts.drop-target", drop);
		StandardServiceRegistry registry = new StandardServiceRegistryBuilder().applySettings(settings).build();
		try {
			MetadataSources sources = new MetadataSources(registry);
			for (Path file : mappingFiles) {
				sources.addFile(file.toFile());
			}
			Metadata metadata = sources.buildMetadata();
			SchemaManagementToolCoordinator.process(metadata, registry, settings, null);
		} finally {
			StandardServiceRegistryBuilder.destroy(registry);
		}
	}

	/**
	 * Sorted, because the order of the columns of the join tables follows it.
	 */
	private static List<Path> getMappingFiles(Path directory, String extension) throws IOException {
		if (Files.isDirectory(directory)) {
			try (Stream<Path> paths = Files.walk(directory)) {
				List<Path> files = paths.filter(path -> path.toString().endsWith("." + extension)).sorted().collect(Collectors.toList());
				if (!files.isEmpty()) {
					return files;
				}
			}
		}
		throw new IllegalStateException("no *." + extension + " in " + directory + ", build the source tree first (mvn install -DskipTests)");
	}

	private static void replace(Path file, String script) throws IOException {
		if (script.isBlank()) {
			throw new IllegalStateException("nothing to write to " + file);
		}
		Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
		Files.write(temporary, script.getBytes(StandardCharsets.UTF_8));
		Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
		System.out.println("written: " + file);
	}

	private SchemaScripts() {
	}
}
