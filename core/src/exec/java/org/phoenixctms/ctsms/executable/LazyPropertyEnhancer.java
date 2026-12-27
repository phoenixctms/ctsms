package org.phoenixctms.ctsms.executable;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.hibernate.bytecode.enhance.spi.DefaultEnhancementContext;
import org.hibernate.bytecode.enhance.spi.Enhancer;
import org.hibernate.bytecode.enhance.spi.UnloadedClass;
import org.hibernate.bytecode.enhance.spi.UnloadedField;
import org.hibernate.bytecode.internal.bytebuddy.BytecodeProviderImpl;

/**
 * Build step (run by the exec-maven-plugin in the process-classes phase, see core/pom.xml): Hibernate only honours
 * &lt;property lazy="true"&gt; for entity classes enhanced at build time, and loads the column with the entity otherwise.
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
		private final Set<String> fieldNames;

		MappingEnhancementContext(String entityClassName, String baseClassName, Set<String> fieldNames) {
			this.entityClassName = entityClassName;
			this.baseClassName = baseClassName;
			this.fieldNames = fieldNames;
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
			return fieldNames.contains(field.getName());
		}
	}

	private final static Pattern CLASS_NAME_PATTERN = Pattern.compile("<class\\s+name=\"([^\"]+)\"");
	private final static Pattern LAZY_PROPERTY_PATTERN = Pattern.compile("<property\\s[^>]*lazy=\"true\"");
	private final static Pattern FIELD_PATTERN = Pattern.compile("<(?:id|property|many-to-one|one-to-one|bag|set|list|map)\\s+name=\"([^\"]+)\"");
	private final static String MAPPING_FILE_SUFFIX = ".hbm.xml";
	private final static String CLASS_FILE_SUFFIX = ".class";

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
		for (java.util.Map.Entry<String, String> mapping : getLazyPropertyMappings(mappingsDir).entrySet()) {
			String entityClassName = mapping.getKey();
			// not initialized, only its superclass is of interest:
			String baseClassName = Class.forName(entityClassName, false, LazyPropertyEnhancer.class.getClassLoader()).getSuperclass().getName();
			Set<String> fieldNames = new HashSet<String>();
			Matcher fieldMatcher = FIELD_PATTERN.matcher(mapping.getValue());
			while (fieldMatcher.find()) {
				fieldNames.add(fieldMatcher.group(1));
			}
			Enhancer enhancer = new BytecodeProviderImpl().getEnhancer(new MappingEnhancementContext(entityClassName, baseClassName, fieldNames));
			enhance(enhancer, classesDir, baseClassName);
			enhance(enhancer, classesDir, entityClassName);
		}
	}

	private LazyPropertyEnhancer() {
	}
}
