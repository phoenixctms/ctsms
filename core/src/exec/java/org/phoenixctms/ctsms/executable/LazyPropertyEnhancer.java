package org.phoenixctms.ctsms.executable;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.hibernate.bytecode.enhance.spi.DefaultEnhancementContext;
import org.hibernate.bytecode.enhance.spi.Enhancer;
import org.hibernate.bytecode.enhance.spi.UnloadedClass;
import org.hibernate.bytecode.enhance.spi.UnloadedField;
import org.hibernate.bytecode.internal.bytebuddy.BytecodeProviderImpl;

/**
 * Build step (run by the exec-maven-plugin in the process-classes phase, see core/pom.xml): Hibernate only honours
 * &lt;basic fetch="LAZY"&gt; for entity classes enhanced at build time, and loads the column with the entity otherwise.
 * <p>
 * Enhances every entity with a lazy property in its mapping with Hibernate's own enhancer: the mapped Impl class as the
 * entity, and the AndroMDA base class that declares the fields as its mapped superclass. All mapped fields have to be
 * enhanced, not only the lazy ones: a reference to such an entity is not a proxy but an enhanced instance without its
 * values, and a field that is not enhanced would stay null without an error.
 */
public final class LazyPropertyEnhancer {

	private static class MappingEnhancementContext extends DefaultEnhancementContext {

		private final String entityClassName;
		private final String baseClassName;

		MappingEnhancementContext(String entityClassName, String baseClassName) {
			this.entityClassName = entityClassName;
			this.baseClassName = baseClassName;
		}

		@Override
		public boolean doBiDirectionalAssociationManagement(UnloadedField field) {
			return false;
		}

		@Override
		public boolean doDirtyCheckingInline(UnloadedClass classDescriptor) {
			return false;
		}

		@Override
		public boolean isCompositeClass(UnloadedClass classDescriptor) {
			return false;
		}

		@Override
		public boolean isEntityClass(UnloadedClass classDescriptor) {
			return entityClassName.equals(classDescriptor.getName());
		}

		@Override
		public boolean isMappedSuperclassClass(UnloadedClass classDescriptor) {
			return baseClassName.equals(classDescriptor.getName());
		}

		@Override
		public boolean isPersistentField(UnloadedField field) {
			// see checkFields()
			return true;
		}
	}

	private final static Pattern CLASS_NAME_PATTERN = Pattern.compile("<entity\\s+class=\"([^\"]+)\"");
	private final static Pattern LAZY_PROPERTY_PATTERN = Pattern.compile("<basic\\s[^>]*fetch=\"LAZY\"");
	private final static Pattern FIELD_PATTERN = Pattern.compile("<(?:id|basic|many-to-one|one-to-one|one-to-many|many-to-many)\\s+name=\"([^\"]+)\"");
	private final static String MAPPING_FILE_SUFFIX = ".orm.xml";
	private final static String CLASS_FILE_SUFFIX = ".class";

	/**
	 * The enhancer takes all fields for mapped ones and does not tell their names, so there must be no other.
	 */
	private static void checkFields(Class<?> entityClass, String mapping) {
		Set<String> mapped = new TreeSet<String>();
		Matcher fieldMatcher = FIELD_PATTERN.matcher(mapping);
		while (fieldMatcher.find()) {
			mapped.add(fieldMatcher.group(1));
		}
		Set<String> declared = new TreeSet<String>();
		for (Class<?> declaringClass : new Class<?>[] { entityClass, entityClass.getSuperclass() }) {
			for (Field field : declaringClass.getDeclaredFields()) {
				if (!Modifier.isStatic(field.getModifiers()) && !field.getName().startsWith("$$_hibernate_")) {
					declared.add(field.getName());
				}
			}
		}
		if (!declared.equals(mapped)) {
			throw new IllegalStateException(entityClass.getName() + " has the fields " + declared + ", but mapped are " + mapped);
		}
	}

	private static void enhance(Enhancer enhancer, File classesDir, String className) throws IOException {
		File file = new File(classesDir, className.replace('.', File.separatorChar) + CLASS_FILE_SUFFIX);
		// null if it is enhanced already
		byte[] enhanced = enhancer.enhance(className, Files.readAllBytes(file.toPath()));
		if (enhanced != null) {
			Files.write(file.toPath(), enhanced);
			System.out.println("enhanced " + className);
		}
	}

	/**
	 * The mappings with a lazy property, by the name of the entity class.
	 */
	private static TreeMap<String, String> getLazyPropertyMappings(File mappingsDir) throws IOException {
		TreeMap<String, String> mappings = new TreeMap<String, String>();
		File[] mappingFiles = mappingsDir.listFiles();
		if (mappingFiles != null) {
			for (int i = 0; i < mappingFiles.length; i++) {
				if (mappingFiles[i].getName().endsWith(MAPPING_FILE_SUFFIX)) {
					String mapping = new String(Files.readAllBytes(mappingFiles[i].toPath()), StandardCharsets.UTF_8);
					if (LAZY_PROPERTY_PATTERN.matcher(mapping).find()) {
						Matcher classNameMatcher = CLASS_NAME_PATTERN.matcher(mapping);
						if (!classNameMatcher.find()) {
							throw new IllegalStateException("no class name in " + mappingFiles[i]);
						}
						mappings.put(classNameMatcher.group(1), mapping);
					}
				}
			}
		}
		return mappings;
	}

	public static void main(String[] args) throws Exception {
		File classesDir = new File(args[0]);
		File mappingsDir = new File(classesDir, args[1].replace('.', File.separatorChar));
		for (Map.Entry<String, String> mapping : getLazyPropertyMappings(mappingsDir).entrySet()) {
			String entityClassName = mapping.getKey();
			// not initialized
			Class<?> entityClass = Class.forName(entityClassName, false, LazyPropertyEnhancer.class.getClassLoader());
			checkFields(entityClass, mapping.getValue());
			String baseClassName = entityClass.getSuperclass().getName();
			Enhancer enhancer = new BytecodeProviderImpl().getEnhancer(new MappingEnhancementContext(entityClassName, baseClassName));
			enhance(enhancer, classesDir, baseClassName);
			enhance(enhancer, classesDir, entityClassName);
		}
	}

	private LazyPropertyEnhancer() {
	}
}
