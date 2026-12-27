// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.hibernate.FetchMode;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.boot.spi.MetadataImplementor;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;
import org.hibernate.id.IdentifierGenerator;
import org.hibernate.id.enhanced.NoopOptimizer;
import org.hibernate.id.enhanced.SequenceStructure;
import org.hibernate.id.enhanced.SequenceStyleGenerator;
import org.hibernate.mapping.Bag;
import org.hibernate.mapping.Collection;
import org.hibernate.mapping.Column;
import org.hibernate.mapping.ManyToOne;
import org.hibernate.mapping.OneToMany;
import org.hibernate.mapping.OneToOne;
import org.hibernate.mapping.PersistentClass;
import org.hibernate.mapping.Property;
import org.hibernate.mapping.RootClass;
import org.hibernate.mapping.Selectable;
import org.hibernate.mapping.Set;
import org.hibernate.mapping.SimpleValue;
import org.hibernate.mapping.ToOne;
import org.hibernate.mapping.Value;
import org.hibernate.tool.hbm2ddl.SchemaExport;
import org.hibernate.tool.schema.TargetType;
import org.hibernate.type.Type;

/**
 * Reads the mapping files as Hibernate does and writes the DDL of its schema export and what it made of the mappings. The only part of the snapshots that uses classes of
 * Hibernate, so the only one to change with it. Started by run.sh as a single source file.
 */
public final class SchemaSnapshot {

	private static final String DOMAIN_PACKAGE = "org.phoenixctms.ctsms.domain.";

	private final StandardServiceRegistry registry;
	private final MetadataImplementor metadata;
	private final PrintWriter out;

	/**
	 * Arguments: directory with the mapping files, their extension, class of the dialect, output file of the DDL, output file of the mappings.
	 */
	public static void main(String[] args) throws Exception {
		List<File> files = new ArrayList<File>();
		try (Stream<Path> paths = Files.walk(Path.of(args[0]))) {
			paths.filter(path -> path.toString().endsWith("." + args[1])).sorted().forEach(path -> files.add(path.toFile()));
		}
		if (files.isEmpty()) {
			throw new IllegalStateException("no *." + args[1] + " in " + args[0] + ", build the source tree first");
		}
		try (PrintWriter mappings = new PrintWriter(args[4], StandardCharsets.UTF_8)) {
			SchemaSnapshot snapshot = new SchemaSnapshot(files, args[2], mappings);
			snapshot.writeDdl(Path.of(args[3]));
			snapshot.writeEntities();
		}
	}

	private SchemaSnapshot(List<File> files, String dialectClass, PrintWriter out) {
		this.out = out;
		registry = new StandardServiceRegistryBuilder()
				.applySetting("hibernate.dialect", dialectClass)
				// without a connection to the database
				.applySetting("hibernate.temp.use_jdbc_metadata_defaults", "false")
				// as in the application
				.applySetting("javax.persistence.validation.mode", "none")
				.build();
		MetadataSources sources = new MetadataSources(registry);
		for (File file : files) {
			sources.addFile(file);
		}
		metadata = (MetadataImplementor) sources.buildMetadata();
	}

	private void writeDdl(Path file) throws Exception {
		// the class the schema goal runs
		Files.deleteIfExists(file);
		new SchemaExport().setOutputFile(file.toString()).setDelimiter(";").setHaltOnError(true).createOnly(EnumSet.of(TargetType.SCRIPT), metadata);
	}

	private void writeEntities() {
		TreeMap<String, PersistentClass> entities = new TreeMap<String, PersistentClass>();
		for (PersistentClass entity : metadata.getEntityBindings()) {
			entities.put(entity.getEntityName(), entity);
		}
		for (PersistentClass entity : entities.values()) {
			writeEntity(entity);
		}
	}

	private void writeEntity(PersistentClass entity) {
		out.println("== entity " + shorten(entity.getEntityName()));
		out.println("table: " + entity.getTable().getName());
		out.println("id " + entity.getIdentifierProperty().getName() + ": " + getColumns(entity.getIdentifier()) + ", " + getType(entity.getIdentifier()) + ", from "
				+ getGenerator((RootClass) entity));
		out.println("cache: " + entity.getCacheConcurrencyStrategy());
		List<String> options = new ArrayList<String>();
		add(options, entity.isVersioned(), "versioned");
		add(options, entity.isPolymorphic(), "polymorphic");
		add(options, !entity.isMutable(), "immutable");
		add(options, !entity.isLazy(), "not lazy");
		add(options, entity.useDynamicInsert(), "dynamic insert");
		add(options, entity.useDynamicUpdate(), "dynamic update");
		add(options, entity.hasSelectBeforeUpdate(), "select before update");
		add(options, entity.getBatchSize() > 1, "batch size " + entity.getBatchSize());
		add(options, entity.getWhere() != null, "where " + entity.getWhere());
		if (!options.isEmpty()) {
			out.println("options: " + String.join(", ", options));
		}
		TreeSet<String> lines = new TreeSet<String>();
		for (Property property : list(entity.getPropertyIterator(), Property.class)) {
			lines.add(getProperty(property));
		}
		lines.forEach(out::println);
		out.println();
	}

	private String getProperty(Property property) {
		Value value = property.getValue();
		List<String> options = new ArrayList<String>();
		String kind;
		if (value instanceof Collection) {
			kind = getCollection((Collection) value, options);
		} else if (value instanceof ToOne) {
			ToOne end = (ToOne) value;
			kind = value instanceof ManyToOne ? "many-to-one" : value instanceof OneToOne ? "one-to-one" : value.getClass().getName();
			options.add(shorten(end.getReferencedEntityName()));
			if (end.getColumnSpan() > 0) {
				options.add(getColumns(value));
			}
			add(options, end.getReferencedPropertyName() != null, "by its property " + end.getReferencedPropertyName());
			options.add(!end.isLazy() ? "not lazy" : end.isUnwrapProxy() ? "lazy without proxy" : "lazy");
			options.add("fetch " + getFetch(value));
		} else {
			kind = "property";
			options.add(getColumns(value));
			options.add(getType(value));
			// has an effect in enhanced classes only
			add(options, property.isLazy(), "lazy");
		}
		add(options, !(value instanceof Collection) && !value.isNullable(), "not null");
		add(options, property.getCascade() != null && !"none".equals(property.getCascade()), "cascade " + property.getCascade());
		add(options, !property.isInsertable(), "not inserted");
		add(options, !(value instanceof Collection) && !property.isUpdateable(), "not updated");
		add(options, !property.isOptimisticLocked(), "not optimistic locked");
		add(options, !"property".equals(property.getPropertyAccessorName()), "access " + property.getPropertyAccessorName());
		return kind + " " + property.getName() + ": " + String.join(", ", options);
	}

	private String getCollection(Collection collection, List<String> options) {
		Value element = collection.getElement();
		if (element instanceof OneToMany) {
			options.add("one-to-many " + shorten(((OneToMany) element).getReferencedEntityName()));
			add(options, ((OneToMany) element).isIgnoreNotFound(), "missing rows ignored");
		} else if (element instanceof ManyToOne) {
			options.add("many-to-many " + shorten(((ManyToOne) element).getReferencedEntityName()) + " by " + getColumns(element));
			options.add("fetch of the other end " + getFetch(element));
		} else {
			options.add("elements " + getColumns(element) + " " + getType(element));
		}
		options.add("table " + collection.getCollectionTable().getName());
		options.add("key " + getColumns(collection.getKey()));
		add(options, collection.isInverse(), "inverse");
		options.add(!collection.isLazy() ? "not lazy" : collection.isExtraLazy() ? "extra lazy" : "lazy");
		options.add("fetch " + getFetch(collection));
		options.add("cache " + collection.getCacheConcurrencyStrategy());
		add(options, collection.getBatchSize() > 1, "batch size " + collection.getBatchSize());
		add(options, collection.isSubselectLoadable(), "subselect");
		add(options, collection.isSorted(), "sorted");
		add(options, collection.getOrderBy() != null, "order by " + collection.getOrderBy());
		add(options, collection.getWhere() != null, "where " + collection.getWhere());
		add(options, collection.hasOrphanDelete(), "orphans deleted");
		add(options, !collection.isMutable(), "immutable");
		return collection instanceof Bag ? "bag" : collection instanceof Set ? "set" : collection.getClass().getName();
	}

	private String getGenerator(RootClass entity) {
		// the generator Hibernate makes of "native" with this dialect
		SimpleValue id = (SimpleValue) entity.getIdentifier();
		IdentifierGenerator generator = id.createIdentifierGenerator(metadata.getIdentifierGeneratorFactory(), registry.getService(JdbcEnvironment.class).getDialect(), entity);
		if (generator.getClass() == SequenceStyleGenerator.class) {
			SequenceStyleGenerator sequence = (SequenceStyleGenerator) generator;
			if (sequence.getDatabaseStructure() instanceof SequenceStructure && sequence.getOptimizer() instanceof NoopOptimizer) {
				// one id per nextval
				return "sequence " + sequence.getDatabaseStructure().getPhysicalName().getObjectName() + ", increment " + sequence.getDatabaseStructure().getIncrementSize();
			}
		}
		// Hibernate adds an object to the parameters of the mapping, which are strings
		TreeMap<String, String> parameters = new TreeMap<String, String>();
		if (id.getIdentifierGeneratorProperties() != null) {
			for (String name : id.getIdentifierGeneratorProperties().stringPropertyNames()) {
				parameters.put(name, id.getIdentifierGeneratorProperties().getProperty(name));
			}
		}
		return generator.getClass().getName() + " " + parameters;
	}

	private String getType(Value value) {
		Type type = value.getType();
		List<String> jdbcTypes = new ArrayList<String>();
		for (int code : type.sqlTypes(metadata)) {
			jdbcTypes.add(getJdbcTypeName(code));
		}
		return shorten(type.getReturnedClass().getTypeName()) + " as " + String.join(" ", jdbcTypes) + " by " + type.getName();
	}

	private static String getJdbcTypeName(int code) {
		try {
			return java.sql.JDBCType.valueOf(code).getName();
		} catch (IllegalArgumentException e) {
			return Integer.toString(code);
		}
	}

	private static String getFetch(Value value) {
		return value.getFetchMode() == FetchMode.JOIN ? "join" : "select";
	}

	private static String getColumns(Value value) {
		List<String> columns = new ArrayList<String>();
		for (Selectable column : list(value.getColumnIterator(), Selectable.class)) {
			columns.add(column instanceof Column ? ((Column) column).getName() : "formula " + column.getText());
		}
		return String.join(" ", columns);
	}

	private static String shorten(String className) {
		return className.startsWith(DOMAIN_PACKAGE) ? className.substring(DOMAIN_PACKAGE.length()) : className;
	}

	private static void add(List<String> options, boolean condition, String option) {
		if (condition) {
			options.add(option);
		}
	}

	private static <T> List<T> list(Iterator<?> iterator, Class<T> type) {
		List<T> result = new ArrayList<T>();
		while (iterator.hasNext()) {
			result.add(type.cast(iterator.next()));
		}
		return result;
	}
}
