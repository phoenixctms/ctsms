package org.phoenixctms.ctsms.util;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Named secrets (passwords, API keys, JWTs), one file per secret below the secrets directory
 * given by the CTSMS_SECRETS system property or environment variable (like CTSMS_PROPERTIES).
 *
 * A setting or application context property refers to a secret with the value "secret:<name>",
 * e.g. query_text_llm_api_key=secret:query_text_llm_api_key. Names may have sub-directories
 * (cron/mydepartment). The file holds the value as is, one trailing line break is dropped, so
 * other programs (bulk-processor) can read the same files.
 *
 * On POSIX file systems a secret file is refused if others can read or write it, and the
 * secrets directory if others can write it. Group read is allowed, so Tomcat and DBTool
 * (running as different users) can share a secret like the database password.
 */
public final class SecretStore {

	public final static String SECRET_REFERENCE_PREFIX = "secret:";
	public final static String SECRETS_PATH_VARIABLE = "CTSMS_SECRETS";
	private final static Pattern NAME_SEGMENT_REGEXP = Pattern.compile("^[A-Za-z0-9_][A-Za-z0-9_.-]*$");
	private final static Set<PosixFilePermission> SECRET_FILE_PERMISSIONS = PosixFilePermissions.fromString("rw-------");
	private final static Set<PosixFilePermission> SECRET_DIRECTORY_PERMISSIONS = PosixFilePermissions.fromString("rwx------");
	private final static ConcurrentHashMap<String, CachedSecret> CACHE = new ConcurrentHashMap<String, CachedSecret>();

	private final static class CachedSecret {

		private final long lastModified;
		private final long size;
		private final String value;

		private CachedSecret(long lastModified, long size, String value) {
			this.lastModified = lastModified;
			this.size = size;
			this.value = value;
		}
	}

	private static void checkDirectory(Path directory) throws IOException {
		if (!Files.isDirectory(directory)) {
			throw new IOException("secrets directory " + directory + " does not exist");
		}
		if (isPosix(directory)) {
			Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(directory);
			if (permissions.contains(PosixFilePermission.OTHERS_WRITE)) {
				throw new IOException("secrets directory " + directory + " is writable by others");
			}
		}
	}

	private static void checkFile(Path file) throws IOException {
		if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
			throw new IOException("secret " + file + " is not a regular file");
		}
		if (isPosix(file)) {
			Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(file, LinkOption.NOFOLLOW_LINKS);
			if (permissions.contains(PosixFilePermission.OTHERS_READ) || permissions.contains(PosixFilePermission.OTHERS_WRITE)) {
				throw new IOException("secret " + file + " is readable or writable by others (chmod o-rw)");
			}
		}
	}

	public static void checkName(String name) throws IllegalArgumentException {
		if (name == null || name.length() == 0) {
			throw new IllegalArgumentException("empty secret name");
		}
		String[] segments = name.split("/", -1);
		for (int i = 0; i < segments.length; i++) {
			if (!NAME_SEGMENT_REGEXP.matcher(segments[i]).matches()) {
				throw new IllegalArgumentException("invalid secret name " + name + ": letters, digits, _ . - separated by /, no leading dot");
			}
		}
	}

	public static boolean delete(String name) throws IOException {
		Path file = getFile(name);
		CACHE.remove(name);
		return Files.deleteIfExists(file);
	}

	public static Path getDirectory() throws IOException {
		String path = null;
		try {
			path = System.getProperty(SECRETS_PATH_VARIABLE);
		} catch (SecurityException e) {
		}
		if (path == null || path.trim().length() == 0) {
			try {
				path = System.getenv(SECRETS_PATH_VARIABLE);
			} catch (SecurityException e) {
			}
		}
		if (path == null || path.trim().length() == 0) {
			throw new IOException(SECRETS_PATH_VARIABLE + " is not set");
		}
		File directory = new File(path.trim());
		if (!directory.isAbsolute()) {
			throw new IOException(SECRETS_PATH_VARIABLE + " must be an absolute path: " + path);
		}
		return directory.getCanonicalFile().toPath();
	}

	private static Path getFile(String name) throws IOException {
		checkName(name);
		Path directory = getDirectory();
		Path file = directory.resolve(name.replace('/', File.separatorChar)).normalize();
		if (!file.startsWith(directory)) {
			throw new IllegalArgumentException("invalid secret name " + name);
		}
		return file;
	}

	public static String getSecret(String name) throws IOException {
		Path file = getFile(name);
		checkDirectory(getDirectory());
		if (!Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
			CACHE.remove(name);
			throw new IOException("secret " + name + " not found in " + getDirectory());
		}
		checkFile(file);
		long lastModified = Files.getLastModifiedTime(file, LinkOption.NOFOLLOW_LINKS).toMillis();
		long size = Files.size(file);
		CachedSecret cached = CACHE.get(name);
		if (cached != null && cached.lastModified == lastModified && cached.size == size) {
			return cached.value;
		}
		String value = stripTrailingLineBreak(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
		CACHE.put(name, new CachedSecret(lastModified, size, value));
		return value;
	}

	public static boolean isReference(String value) {
		return value != null && value.startsWith(SECRET_REFERENCE_PREFIX);
	}

	private static boolean isPosix(Path path) {
		return path.getFileSystem().supportedFileAttributeViews().contains("posix");
	}

	public static List<String> list(String subDirectory) throws IOException {
		Path directory = getDirectory();
		if (subDirectory != null && subDirectory.length() > 0) {
			directory = getFile(subDirectory);
		}
		// a missing directory is an error, so e.g. a typo in -asd does not end as "no secrets, nothing to do":
		if (!Files.isDirectory(directory)) {
			throw new IOException("secrets directory " + directory + " does not exist");
		}
		ArrayList<String> result = new ArrayList<String>();
		if (Files.isDirectory(directory)) {
			Path root = getDirectory();
			try (Stream<Path> files = Files.walk(directory)) {
				files.filter(file -> Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)).forEach(file -> {
					String name = root.relativize(file).toString().replace(File.separatorChar, '/');
					try {
						checkName(name);
						result.add(name);
					} catch (IllegalArgumentException e) {
						// temporary or hidden files
					}
				});
			}
		}
		Collections.sort(result);
		return result;
	}

	/**
	 * Resolves "secret:<name>" to the secret's value. Any other value is returned unchanged.
	 *
	 * @throws IllegalStateException if the secret cannot be read
	 */
	public static String resolve(String value) throws IllegalStateException {
		if (isReference(value)) {
			String name = value.substring(SECRET_REFERENCE_PREFIX.length()).trim();
			try {
				return getSecret(name);
			} catch (IOException | IllegalArgumentException e) {
				throw new IllegalStateException("cannot read secret " + name + ": " + e.getMessage(), e);
			}
		}
		return value;
	}

	public static void setSecret(String name, String value) throws IOException {
		Path file = getFile(name);
		Path root = getDirectory();
		boolean posix = isPosix(root);
		Path directory = file.getParent();
		if (!Files.isDirectory(directory)) {
			if (posix) {
				Files.createDirectories(directory, PosixFilePermissions.asFileAttribute(SECRET_DIRECTORY_PERMISSIONS));
			} else {
				Files.createDirectories(directory);
			}
		}
		checkDirectory(root);
		FileAttribute<?>[] attributes = posix ? new FileAttribute<?>[] { PosixFilePermissions.asFileAttribute(SECRET_FILE_PERMISSIONS) } : new FileAttribute<?>[0];
		Path temp = Files.createTempFile(directory, ".secret", ".tmp", attributes);
		try {
			Files.write(temp, (value == null ? "" : value).getBytes(StandardCharsets.UTF_8));
			if (posix && Files.exists(file, LinkOption.NOFOLLOW_LINKS)
					&& Files.getPosixFilePermissions(file, LinkOption.NOFOLLOW_LINKS).contains(PosixFilePermission.GROUP_READ)) {
				// keep a group read permission the operator granted (secrets shared by Tomcat and DBTool)
				Set<PosixFilePermission> permissions = EnumSet.copyOf(SECRET_FILE_PERMISSIONS);
				permissions.add(PosixFilePermission.GROUP_READ);
				Files.setPosixFilePermissions(temp, permissions);
			}
			try {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temp);
		}
		CACHE.remove(name);
	}

	private static String stripTrailingLineBreak(String value) {
		if (value.endsWith("\r\n")) {
			return value.substring(0, value.length() - 2);
		} else if (value.endsWith("\n")) {
			return value.substring(0, value.length() - 1);
		}
		return value;
	}

	private SecretStore() {
	}
}
