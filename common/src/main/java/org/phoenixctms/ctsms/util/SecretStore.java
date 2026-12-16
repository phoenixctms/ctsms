package org.phoenixctms.ctsms.util;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystemException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Collection;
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
 * secrets directory or one of its sub-directories if others can write it (a sub-directory must not be a symbolic link).
 * Group read is allowed, so Tomcat and DBTool (running as different users) can share a secret like the database password.
 * A secret is replaced through a new file in its directory, so a user of the group can replace it if the directory is
 * group-writable (e.g. cron/ and departments/ 2770, whose credential secrets Tomcat updates after a password change); the
 * replacement keeps the group and the group permissions of the secret.
 */
public final class SecretStore {

	public final static String SECRET_REFERENCE_PREFIX = "secret:";
	public final static String SECRETS_PATH_VARIABLE = "CTSMS_SECRETS";
	private final static Pattern NAME_SEGMENT_REGEXP = Pattern.compile("^[A-Za-z0-9_][A-Za-z0-9_.-]*$");
	private final static Set<PosixFilePermission> SECRET_FILE_PERMISSIONS = PosixFilePermissions.fromString("rw-------");
	private final static Set<PosixFilePermission> SECRET_DIRECTORY_PERMISSIONS = PosixFilePermissions.fromString("rwx------");
	private final static ConcurrentHashMap<String, CachedSecret> CACHE = new ConcurrentHashMap<String, CachedSecret>();

	/**
	 * A secret read before, by the path of its file: valid while the file is the same (file key, e.g. the inode, the
	 * modification time in full precision, the size).
	 */
	private final static class CachedSecret {

		private final Object fileKey;
		private final FileTime lastModified;
		private final long size;
		private final String value;

		private CachedSecret(BasicFileAttributes attributes, String value) {
			this.fileKey = attributes.fileKey();
			this.lastModified = attributes.lastModifiedTime();
			this.size = attributes.size();
			this.value = value;
		}

		private boolean isOf(BasicFileAttributes attributes) {
			return fileKey != null && fileKey.equals(attributes.fileKey()) && lastModified.equals(attributes.lastModifiedTime()) && size == attributes.size();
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

	/**
	 * The secrets directory and the sub-directories below it down to the given one: not writable by others, and the
	 * sub-directories no symbolic links (they could lead out of the secrets directory).
	 */
	private static void checkDirectories(Path root, Path directory) throws IOException {
		checkDirectory(root);
		Path current = root;
		for (Path segment : root.relativize(directory)) {
			if (segment.toString().length() == 0) {
				continue;
			}
			current = current.resolve(segment);
			if (Files.isSymbolicLink(current)) {
				throw new IOException("secrets directory " + current + " is a symbolic link");
			}
			checkDirectory(current);
		}
	}

	/**
	 * Creates the missing sub-directories down to the given one, with the group and the group permissions of the directory
	 * above: whoever may read or replace the secrets there (e.g. the Apache user of Signup) can do so in a new sub-directory.
	 */
	private static void createDirectories(Path root, Path directory) throws IOException {
		Path current = root;
		for (Path segment : root.relativize(directory)) {
			Path parent = current;
			current = current.resolve(segment);
			if (Files.isDirectory(current)) {
				continue;
			}
			try {
				Files.createDirectory(current, PosixFilePermissions.asFileAttribute(SECRET_DIRECTORY_PERMISSIONS));
			} catch (FileAlreadyExistsException e) {
				// created meanwhile by another process (e.g. DBTool), checked by checkDirectories
				continue;
			}
			PosixFileAttributes template = Files.readAttributes(parent, PosixFileAttributes.class);
			Set<PosixFilePermission> permissions = EnumSet.copyOf(SECRET_DIRECTORY_PERMISSIONS);
			for (PosixFilePermission permission : new PosixFilePermission[] { PosixFilePermission.GROUP_READ, PosixFilePermission.GROUP_WRITE,
					PosixFilePermission.GROUP_EXECUTE }) {
				if (template.permissions().contains(permission)) {
					permissions.add(permission);
				}
			}
			try {
				PosixFileAttributeView view = Files.getFileAttributeView(current, PosixFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
				if (!view.readAttributes().group().equals(template.group())) {
					view.setGroup(template.group());
				}
				Files.setPosixFilePermissions(current, permissions);
			} catch (FileSystemException e) {
				// the writing user is not in that group: only this user has access then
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
		CACHE.remove(file.toString());
		return Files.deleteIfExists(file);
	}

	/**
	 * @return true if a secret (a file, no matter whether it is safe to read) of the given name exists
	 */
	public static boolean exists(String name) throws IOException {
		return Files.exists(getFile(name), LinkOption.NOFOLLOW_LINKS);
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
		Path root = getDirectory();
		String key = file.toString();
		if (!Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
			CACHE.remove(key);
			throw new IOException("secret " + name + " not found in " + root);
		}
		checkDirectories(root, file.getParent());
		checkFile(file);
		BasicFileAttributes attributes = Files.readAttributes(file, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
		CachedSecret cached = CACHE.get(key);
		if (cached != null && cached.isOf(attributes)) {
			return cached.value;
		}
		String value = stripTrailingLineBreak(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
		CACHE.put(key, new CachedSecret(attributes, value));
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
	 * The names of all secrets below the secrets directory, in all sub-directories. Unlike {@link #list(String)}, a
	 * sub-directory or a secret the running user cannot read is skipped (and its path added to unreadable), so one of them
	 * does not hide the others.
	 */
	public static List<String> listReadable(final Collection<String> unreadable) throws IOException {
		final Path root = getDirectory();
		checkDirectory(root);
		final ArrayList<String> result = new ArrayList<String>();
		Files.walkFileTree(root, new SimpleFileVisitor<Path>() {

			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
				if (attributes.isRegularFile()) {
					String name = root.relativize(file).toString().replace(File.separatorChar, '/');
					try {
						checkName(name);
					} catch (IllegalArgumentException e) {
						// temporary or hidden files
						return FileVisitResult.CONTINUE;
					}
					if (Files.isReadable(file)) {
						result.add(name);
					} else {
						unreadable.add(name);
					}
				}
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFileFailed(Path file, IOException e) {
				// e.g. a sub-directory that cannot be opened (cron/ 700 of another user): its secrets are skipped
				unreadable.add(root.relativize(file).toString().replace(File.separatorChar, '/') + (Files.isDirectory(file, LinkOption.NOFOLLOW_LINKS) ? "/" : ""));
				return FileVisitResult.CONTINUE;
			}
		});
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

	// synchronized: a new sub-directory has its group permissions before the next secret is written there
	public static synchronized void setSecret(String name, String value) throws IOException {
		Path file = getFile(name);
		Path root = getDirectory();
		boolean posix = isPosix(root);
		Path directory = file.getParent();
		if (!Files.isDirectory(directory)) {
			if (posix) {
				createDirectories(root, directory);
			} else {
				Files.createDirectories(directory);
			}
		}
		checkDirectories(root, directory);
		FileAttribute<?>[] attributes = posix ? new FileAttribute<?>[] { PosixFilePermissions.asFileAttribute(SECRET_FILE_PERMISSIONS) } : new FileAttribute<?>[0];
		Path temp = Files.createTempFile(directory, ".secret", ".tmp", attributes);
		try {
			Files.write(temp, (value == null ? "" : value).getBytes(StandardCharsets.UTF_8));
			if (posix) {
				// the replacement gets the group and the group permissions of the secret it replaces (e.g. ctsms:ctsms 640, replaced
				// by Tomcat or by DBTool running as root), a new secret the group of its directory, with group read if the directory
				// grants it (e.g. cron/ ctsms:ctsms 2770 -> 640): otherwise it would get the group of the writing user, and the
				// group (Tomcat, DBTool) could no longer read it
				boolean exists = Files.exists(file, LinkOption.NOFOLLOW_LINKS);
				PosixFileAttributes template = Files.readAttributes(exists ? file : directory, PosixFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
				Set<PosixFilePermission> permissions = EnumSet.copyOf(SECRET_FILE_PERMISSIONS);
				if (template.permissions().contains(PosixFilePermission.GROUP_READ)) {
					permissions.add(PosixFilePermission.GROUP_READ);
				}
				if (exists && template.permissions().contains(PosixFilePermission.GROUP_WRITE)) {
					permissions.add(PosixFilePermission.GROUP_WRITE);
				}
				PosixFileAttributeView view = Files.getFileAttributeView(temp, PosixFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
				PosixFileAttributes created = view.readAttributes();
				if (!created.group().equals(template.group())) {
					// fails if the writing user is not in the group: then the secret stays as it is
					view.setGroup(template.group());
				}
				Files.setPosixFilePermissions(temp, permissions);
				if (exists && !created.owner().equals(template.owner())) {
					// only root may give a file away: a secret replaced by another user of its group (e.g. Tomcat) is owned by
					// that user then, the group keeps its access
					try {
						view.setOwner(template.owner());
					} catch (FileSystemException e) {
					}
				}
			}
			try {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temp);
		}
		CACHE.remove(file.toString());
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
