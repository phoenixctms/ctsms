package org.phoenixctms.ctsms.util;

import java.util.ArrayList;
import java.util.Iterator;

import org.phoenixctms.ctsms.domain.BundleTextDao;
import org.phoenixctms.ctsms.domain.File;
import org.phoenixctms.ctsms.domain.FileDao;
import org.phoenixctms.ctsms.enumeration.FileModule;

/**
 * The files of a department (Files tab of the department, FileModule.DEPARTMENT_DOCUMENT) that its settings name instead
 * of a path of the server: "file:&lt;logical path&gt;&lt;file name&gt;", e.g. "file:/01 - PDF Templates/letter.pdf".
 *
 * An export runs as any user, also one who may not open the files of the department: the files are read here, not
 * through the FileService.
 */
public class DepartmentFiles {

	public final static String REFERENCE_PREFIX = "file:";
	private static DepartmentFiles instance = null;
	private FileDao fileDao;
	private BundleTextDao bundleTextDao;

	public static boolean isReference(String value) {
		return value != null && value.startsWith(REFERENCE_PREFIX);
	}

	public static String toReference(String logicalPath, String fileName) {
		return REFERENCE_PREFIX + CommonUtil.fixLogicalPathFolderName(logicalPath) + fileName;
	}

	/**
	 * Spring init-method.
	 */
	public void init() {
		instance = this;
	}

	public void setFileDao(FileDao fileDao) {
		this.fileDao = fileDao;
	}

	public void setBundleTextDao(BundleTextDao bundleTextDao) {
		this.bundleTextDao = bundleTextDao;
	}

	/**
	 * Refuses to take a file away (delete, rename, move) that settings of its department name, unless another file of
	 * the same folder and name stays. The caller holds the lock of the department, as a save of its settings does.
	 */
	public static void checkNotInUse(Long departmentId, Long fileId, String logicalPath, String fileName) throws Exception {
		if (departmentId == null || CommonUtil.isEmptyString(fileName)) {
			return;
		}
		if (instance == null || instance.bundleTextDao == null) {
			throw new IllegalStateException("department files are not initialized");
		}
		String reference = toReference(logicalPath, fileName);
		ArrayList<String> settings = DepartmentSettings.getFileReferences(instance.bundleTextDao, departmentId).get(reference);
		if (settings == null) {
			return;
		}
		Iterator<File> it = getFileDao().findFiles(FileModule.DEPARTMENT_DOCUMENT, departmentId, CommonUtil.fixLogicalPathFolderName(logicalPath), false, null, null, null, null,
				null, null).iterator();
		while (it.hasNext()) {
			File other = it.next();
			if (!other.getId().equals(fileId) && fileName.equals(other.getFileName())) {
				return;
			}
		}
		StringBuilder names = new StringBuilder();
		Iterator<String> settingsIt = settings.iterator();
		while (settingsIt.hasNext()) {
			if (names.length() > 0) {
				names.append(", ");
			}
			names.append(settingsIt.next());
		}
		throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_FILE_IN_USE, reference.substring(REFERENCE_PREFIX.length()), names.toString());
	}

	private static FileDao getFileDao() {
		if (instance == null || instance.fileDao == null) {
			throw new IllegalStateException("department files are not initialized");
		}
		return instance.fileDao;
	}

	private static String getFileName(String reference) {
		String path = reference.substring(REFERENCE_PREFIX.length());
		return path.substring(path.lastIndexOf(CommonUtil.LOGICAL_PATH_SEPARATOR) + 1);
	}

	private static String getLogicalPath(String reference) {
		String path = reference.substring(REFERENCE_PREFIX.length());
		int separator = path.lastIndexOf(CommonUtil.LOGICAL_PATH_SEPARATOR);
		return CommonUtil.fixLogicalPathFolderName(separator >= 0 ? path.substring(0, separator + 1) : null);
	}

	/**
	 * A reference in the form of {@link #toReference}, so the references to one file are equal ("file:a.pdf" and
	 * "file:/a.pdf"). Null if the value is no reference or names no file.
	 */
	public static String normalize(String value) {
		if (!isReference(value)) {
			return null;
		}
		String fileName = getFileName(value);
		return fileName.length() > 0 ? toReference(getLogicalPath(value), fileName) : null;
	}

	/**
	 * The file a reference names: of its folder, the newest one with this name. Fails if there is none, or without a department.
	 */
	public static File find(Long departmentId, String reference) throws IllegalArgumentException {
		File file = departmentId != null ? find(getFileDao(), departmentId, reference) : null;
		if (file == null) {
			throw new IllegalArgumentException(departmentId != null
					? L10nUtil.getMessage(MessageCodes.DEPARTMENT_FILE_NOT_FOUND, DefaultMessages.DEPARTMENT_FILE_NOT_FOUND, reference)
					: L10nUtil.getMessage(MessageCodes.DEPARTMENT_FILE_NO_DEPARTMENT, DefaultMessages.DEPARTMENT_FILE_NO_DEPARTMENT, reference));
		}
		return file;
	}

	/**
	 * The file a reference names, null if the department has none.
	 */
	public static File find(FileDao fileDao, Long departmentId, String reference) {
		if (!isReference(reference) || departmentId == null) {
			return null;
		}
		String fileName = getFileName(reference);
		if (fileName.length() == 0) {
			return null;
		}
		String logicalPath = getLogicalPath(reference);
		File result = null;
		// all files of the folder, also the ones not released (the department names the file itself):
		Iterator<File> it = fileDao.findFiles(FileModule.DEPARTMENT_DOCUMENT, departmentId, logicalPath, false, null, null, null, null, null, null).iterator();
		while (it.hasNext()) {
			File file = it.next();
			if (fileName.equals(file.getFileName()) && (result == null || file.getId() > result.getId())) {
				result = file;
			}
		}
		return result;
	}

	/**
	 * The content of the file a reference names.
	 */
	public static byte[] load(Long departmentId, String reference) throws IllegalArgumentException {
		byte[] data = getFileDao().toFileContentOutVO(find(departmentId, reference)).getDatas();
		if (data == null) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.DEPARTMENT_FILE_NOT_FOUND, DefaultMessages.DEPARTMENT_FILE_NOT_FOUND, reference));
		}
		return data;
	}
}
