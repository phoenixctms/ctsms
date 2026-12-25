package org.phoenixctms.ctsms.util;

import java.sql.Timestamp;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.domain.BundleText;
import org.phoenixctms.ctsms.domain.BundleTextDao;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Saving the texts of a bundle and language as revisions (BundleText), shared by the input field and the department
 * localization texts, the trusted hosts and the settings of a department. A text is for all departments or for one.
 * Every save stores a new revision; a save based on an older revision merges its changes into the latest one, unless both
 * changed the same key.
 */
public final class BundleTextRevisions {

	/**
	 * A saved revision (or the latest one, if the text did not change) and the changed keys.
	 */
	public static final class Saved {

		private final BundleText revision;
		private final LinkedHashMap<String, InputFieldL10nTextUtil.Change> changes;

		private Saved(BundleText revision, LinkedHashMap<String, InputFieldL10nTextUtil.Change> changes) {
			this.revision = revision;
			this.changes = changes;
		}

		public LinkedHashMap<String, InputFieldL10nTextUtil.Change> getChanges() {
			return changes;
		}

		public BundleText getRevision() {
			return revision;
		}
	}

	/**
	 * A check of a text before it is saved (e.g. the trusted hosts must stay valid).
	 */
	public interface TextCheck {

		void check(String newText, LinkedHashMap<String, String> latestEntries) throws Exception;
	}

	public final static int TEXT_MAX_LENGTH = 1048576;

	public static String checkLocale(String locale) throws ServiceException {
		if (CommonUtil.isEmptyString(locale)) {
			return "";
		}
		// English is no language of its own: its texts are the default ones. The texts are saved per language only (a
		// country or variant bundle such as de_AT gets them from its language), so a regional locale is refused:
		if (L10nUtil.getInputFieldL10nLocales().contains(locale) && locale.indexOf('_') < 0 && locale.indexOf('-') < 0) {
			return locale;
		}
		throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_LOCALE_NOT_SUPPORTED, locale);
	}

	public static String getChangesComment(Map<String, InputFieldL10nTextUtil.Change> changes) {
		StringBuilder comment = new StringBuilder();
		Iterator<Entry<String, InputFieldL10nTextUtil.Change>> it = changes.entrySet().iterator();
		while (it.hasNext()) {
			Entry<String, InputFieldL10nTextUtil.Change> change = it.next();
			if (comment.length() > 0) {
				comment.append("\n");
			}
			comment.append(change.getKey());
			comment.append(": ");
			comment.append(change.getValue().getOldValue() != null ? "\"" + change.getValue().getOldValue() + "\"" : "-");
			comment.append(" -> ");
			comment.append(change.getValue().getNewValue() != null ? "\"" + change.getValue().getNewValue() + "\"" : "-");
		}
		return comment.toString();
	}

	public static String getTextName(TextBundle bundle, String locale) {
		String baseName = L10nUtil.getInputFieldL10nBundleBasename(bundle);
		return CommonUtil.isEmptyString(locale) ? baseName : baseName + "_" + locale;
	}

	/**
	 * The latest revision of a text (of a department, or for all departments: null), locked, so saves of this text wait for
	 * each other (null if there is none yet). The lock neither re-reads nor checks the revision loaded before, and a save may
	 * have committed a newer revision while waiting for it, so the latest revision is read again after locking, until the
	 * locked one is still the latest.
	 */
	public static BundleText lockLatest(BundleTextDao bundleTextDao, TextBundle bundle, String locale, Long departmentId) {
		BundleText latest = bundleTextDao.findLatest(bundle, locale, departmentId);
		while (latest != null) {
			bundleTextDao.refresh(latest, LockMode.PESSIMISTIC_WRITE);
			BundleText reread = bundleTextDao.findLatest(bundle, locale, departmentId);
			if (reread == null || reread.getId().equals(latest.getId())) {
				break;
			}
			latest = reread;
		}
		return latest;
	}

	public static LinkedHashMap<String, String> parse(TextBundle bundle, String locale, String text) throws Exception {
		if (text != null && text.length() > TEXT_MAX_LENGTH) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_TEXT_TOO_LONG, getTextName(bundle, locale), TEXT_MAX_LENGTH);
		}
		try {
			return InputFieldL10nTextUtil.parse(text);
		} catch (IllegalArgumentException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_TEXT_INVALID, getTextName(bundle, locale), e.getMessage());
		}
	}

	/**
	 * Stores the edited text (for all departments) as a new revision and publishes it to the bundle overlay after the commit.
	 *
	 * @return the new revision and the changed keys; the latest revision and no changes if the text did not change
	 */
	public static Saved save(BundleTextInVO in, BundleTextDao bundleTextDao, Timestamp now, User user) throws Exception {
		return save(in, null, bundleTextDao, now, user, null);
	}

	/**
	 * @param department the department of the text, null for a text for all departments; it must be the one of the edited text
	 * @param textCheck checks the text to store (the edited text, or the latest one with the edited changes), or null
	 */
	public static Saved save(BundleTextInVO in, Department department, BundleTextDao bundleTextDao, Timestamp now, User user, TextCheck textCheck) throws Exception {
		Long departmentId = department != null ? department.getId() : null;
		if (!Objects.equals(in.getDepartmentId(), departmentId)) {
			// e.g. a department given to a method that saves the texts for all departments: never save it as such
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_DEPARTMENT_ID, String.valueOf(in.getDepartmentId()));
		}
		TextBundle bundle = in.getBundle();
		String locale = checkLocale(in.getLocale());
		String text = in.getText() != null ? in.getText() : "";
		String originalText = in.getOriginalText() != null ? in.getOriginalText() : "";
		LinkedHashMap<String, String> entries = parse(bundle, locale, text);
		BundleText latest = lockLatest(bundleTextDao, bundle, locale, departmentId);
		String latestText = latest != null ? latest.getText() : "";
		LinkedHashMap<String, String> latestEntries = InputFieldL10nTextUtil.parse(latestText);
		String newText;
		if (latest == null || Objects.equals(latest.getVersion(), in.getVersion())) {
			// nobody saved meanwhile (or there is no saved text to merge with): the text is stored as it was edited
			newText = text;
		} else {
			// somebody saved meanwhile: apply only the keys changed in the editor to the latest text
			LinkedHashMap<String, String> originalEntries = parse(bundle, locale, originalText);
			LinkedHashMap<String, InputFieldL10nTextUtil.Change> mine = InputFieldL10nTextUtil.diff(originalEntries, entries);
			LinkedHashMap<String, InputFieldL10nTextUtil.Change> theirs = InputFieldL10nTextUtil.diff(originalEntries, latestEntries);
			Set<String> conflicts = InputFieldL10nTextUtil.getConflicts(mine, theirs);
			if (conflicts.size() > 0) {
				if (latest.getModifiedUser() == null) {
					// written by an upgrade script, not by a user (e.g. the site names moved from the .properties files):
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_KEY_MODIFIED_SINCE_NO_USER, getTextName(bundle, locale),
							conflicts.iterator().next());
				}
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_KEY_MODIFIED_SINCE, getTextName(bundle, locale), conflicts.iterator().next(),
						latest.getModifiedUser().getName());
			}
			newText = InputFieldL10nTextUtil.apply(latestText, mine);
		}
		if (newText.equals(latestText)) {
			return new Saved(latest, new LinkedHashMap<String, InputFieldL10nTextUtil.Change>());
		}
		// the merged text too (two saves of different keys):
		if (newText.length() > TEXT_MAX_LENGTH) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_TEXT_TOO_LONG, getTextName(bundle, locale), TEXT_MAX_LENGTH);
		}
		if (textCheck != null) {
			textCheck.check(newText, latestEntries);
		}
		LinkedHashMap<String, InputFieldL10nTextUtil.Change> changes = InputFieldL10nTextUtil.diff(latestEntries, InputFieldL10nTextUtil.parse(newText));
		return new Saved(createRevision(bundleTextDao, bundle, locale, department, newText, latest, now, user), changes);
	}

	/**
	 * Stores a text (for all departments) computed by the application (e.g. a renamed key) as the next revision of the locked latest one.
	 */
	public static BundleText saveText(BundleTextDao bundleTextDao, TextBundle bundle, String locale, String newText, BundleText lockedLatest, Timestamp now,
			User user) throws Exception {
		return createRevision(bundleTextDao, bundle, locale, null, newText, lockedLatest, now, user);
	}

	private static BundleText createRevision(BundleTextDao bundleTextDao, TextBundle bundle, String locale, Department department, String newText, BundleText latest,
			Timestamp now, User user) throws Exception {
		BundleText revision = BundleText.Factory.newInstance();
		revision.setBundle(bundle);
		revision.setLocale(locale);
		revision.setDepartment(department);
		revision.setText(newText);
		revision.setVersion(latest != null ? latest.getVersion() + 1l : 0l);
		revision.setModifiedTimestamp(now);
		revision.setModifiedUser(user);
		if (latest != null) {
			revision = bundleTextDao.create(revision);
		} else {
			// the first revision has nothing to lock: of two first saves at the same time, the second one hits the
			// unique constraint or index (bundle, locale, version, department) when flushing, and is rolled back with a message
			try {
				revision = bundleTextDao.create(revision, LockMode.NONE);
			} catch (DataIntegrityViolationException e) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_TEXT_CREATED_MEANWHILE, getTextName(bundle, locale));
			}
		}
		InputFieldL10nOverlay overlay = InputFieldL10nOverlay.getInstance();
		if (overlay != null) {
			overlay.update(bundle, locale, department != null ? department.getId() : null, newText, revision.getVersion());
		}
		return revision;
	}

	private BundleTextRevisions() {
	}
}
