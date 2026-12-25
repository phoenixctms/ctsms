package org.phoenixctms.ctsms.util;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.phoenixctms.ctsms.domain.BundleText;
import org.phoenixctms.ctsms.domain.BundleTextDao;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Puts the latest database revisions of the editable texts on top of the .properties bundles (see {@link BundleControl}).
 * The texts of a department are no part of the bundles, as these are cached by name and locale only: they are looked up
 * with {@link #getDepartmentText}.
 *
 * The texts are kept in memory, so loading a bundle never touches the database: the snapshot is
 * read on startup, and each save in this JVM pushes its new text afterwards. Texts saved by another
 * JVM (e.g. a DBTool import job, or another application instance) are picked up by checking the number
 * of revisions every reloadInterval seconds, and reloading the snapshot when it changed.
 */
public class InputFieldL10nOverlay implements BundleOverlayProvider {

	private final static Logger logger = LoggerFactory.getLogger(InputFieldL10nOverlay.class);
	private final static String KEY_SEPARATOR = "\u0000";
	private static InputFieldL10nOverlay instance = null;
	private final ConcurrentHashMap<String, String> texts = new ConcurrentHashMap<String, String>();
	// the revision version of each text: a reload installs a text only if it is not older than the one installed (a save
	// published while the snapshot was read is kept)
	private final HashMap<String, Long> versions = new HashMap<String, Long>();
	private BundleTextDao bundleTextDao;
	private PlatformTransactionManager transactionManager;
	private long reloadInterval = 60l; // seconds, 0 for no checks
	// the number of revisions and the newest one when the snapshot was read; the number alone is not enough, as the deletion of a
	// department removes revisions, which can make up for new ones:
	private long revisionCount = -1l;
	private long maxRevisionId = -1l;
	private ScheduledExecutorService reloadExecutor = null;

	private static String getKey(TextBundle bundle, String locale, Long departmentId) {
		return bundle.name() + KEY_SEPARATOR + (locale == null ? "" : locale) + KEY_SEPARATOR + (departmentId == null ? "" : departmentId.toString());
	}

	public static InputFieldL10nOverlay getInstance() {
		return instance;
	}

	/**
	 * Drops all cached bundles, so the next lookup sees the current texts.
	 */
	public static void clearResourceBundleCache() {
		ResourceBundle.clearCache(InputFieldL10nOverlay.class.getClassLoader());
		ResourceBundle.clearCache(CommonUtil.class.getClassLoader());
		Compile.clearResourceBundleCache();
		L10nUtil.clearInputFieldL10nOwnKeysCache();
		// built from the bundles just dropped:
		DepartmentBundles.clear();
	}

	@Override
	public String getOverlay(String baseName, Locale locale) {
		TextBundle bundle = L10nUtil.getInputFieldL10nBundle(baseName);
		// the texts are saved per language: a country or variant bundle (e.g. de_AT) gets them from its parent (de) instead,
		// so its own .properties texts still take precedence for it
		if (bundle != null && (locale == null || (locale.getCountry().isEmpty() && locale.getVariant().isEmpty() && locale.getScript().isEmpty()))) {
			return texts.get(getKey(bundle, locale == null ? "" : CommonUtil.localeToString(locale), null));
		}
		return null;
	}

	/**
	 * The latest text of a department for a bundle and language ("" or null for the root bundle), null if it has none.
	 */
	public String getDepartmentText(TextBundle bundle, String locale, Long departmentId) {
		return bundle != null && departmentId != null ? texts.get(getKey(bundle, locale, departmentId)) : null;
	}

	/**
	 * Loads the snapshot, installs this provider and starts the checks for texts saved elsewhere (Spring init-method).
	 */
	public void init() {
		reload(true);
		instance = this;
		BundleControl.setOverlayProvider(this);
		clearResourceBundleCache();
		if (reloadInterval > 0l) {
			reloadExecutor = Executors.newSingleThreadScheduledExecutor(runnable -> {
				Thread thread = new Thread(runnable, "input field l10n overlay reload");
				thread.setDaemon(true);
				return thread;
			});
			reloadExecutor.scheduleWithFixedDelay(() -> {
				try {
					reload(false);
				} catch (Throwable t) {
					// tried again with the next check:
					logger.warn("input field l10n overlay reload failed", t);
				}
			}, reloadInterval, reloadInterval, TimeUnit.SECONDS);
		}
	}

	/**
	 * Stops the checks (Spring destroy-method).
	 */
	public void destroy() {
		if (reloadExecutor != null) {
			reloadExecutor.shutdownNow();
			reloadExecutor = null;
		}
	}

	/**
	 * Reads the snapshot again if revisions were added or removed (or always), and drops the cached bundles if a text changed.
	 */
	private void reload(final boolean always) {
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setReadOnly(true);
		transactionTemplate.execute(new TransactionCallback<Object>() {

			@Override
			public Object doInTransaction(TransactionStatus status) {
				long count = bundleTextDao.getCount();
				long maxId = bundleTextDao.getMaxId();
				if (always || count != revisionCount || maxId != maxRevisionId) {
					boolean changed = false;
					boolean departmentChanged = false;
					Iterator<BundleText> it = bundleTextDao.findAllLatest().iterator();
					// a reload only adds or replaces texts; the texts of a deleted department may stay, as
					// nothing asks for them any more
					synchronized (texts) {
						while (it.hasNext()) {
							BundleText text = it.next();
							Department department = text.getDepartment();
							boolean installed = install(getKey(text.getBundle(), text.getLocale(), department != null ? department.getId() : null), text.getText(),
									text.getVersion());
							// the bundles have the texts for all departments only:
							changed |= installed && department == null;
							departmentChanged |= installed && department != null;
						}
						revisionCount = count;
						maxRevisionId = maxId;
					}
					if (changed && !always) {
						clearResourceBundleCache();
					} else if (departmentChanged) {
						DepartmentBundles.clear();
					}
				}
				return null;
			}
		});
	}

	public void setBundleTextDao(BundleTextDao bundleTextDao) {
		this.bundleTextDao = bundleTextDao;
	}

	public void setReloadInterval(long reloadInterval) {
		this.reloadInterval = reloadInterval;
	}

	public void setTransactionManager(PlatformTransactionManager transactionManager) {
		this.transactionManager = transactionManager;
	}

	/**
	 * Installs a text unless an equal or newer revision is installed already; true if it was installed.
	 */
	private boolean install(String key, String text, long version) {
		Long installed = versions.get(key);
		if (installed != null && installed.longValue() >= version && texts.containsKey(key)) {
			return false;
		}
		versions.put(key, version);
		boolean changed = !text.equals(texts.get(key));
		texts.put(key, text);
		return changed;
	}

	/**
	 * Publishes a saved text (a revision of the given version). Inside a transaction, this happens after its commit only.
	 */
	public void update(final TextBundle bundle, final String locale, final Long departmentId, final String text, final long version) {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {

				@Override
				public void afterCommit() {
					put(bundle, locale, departmentId, text, version);
				}
			});
		} else {
			put(bundle, locale, departmentId, text, version);
		}
	}

	private void put(TextBundle bundle, String locale, Long departmentId, String text, long version) {
		synchronized (texts) {
			install(getKey(bundle, locale, departmentId), text != null ? text : "", version);
		}
		if (departmentId == null) {
			clearResourceBundleCache();
		} else {
			DepartmentBundles.clear();
		}
	}
}
