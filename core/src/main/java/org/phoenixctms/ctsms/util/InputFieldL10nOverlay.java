package org.phoenixctms.ctsms.util;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.phoenixctms.ctsms.domain.L10nText;
import org.phoenixctms.ctsms.domain.L10nTextDao;
import org.phoenixctms.ctsms.enumeration.L10nBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Puts the latest database revisions of the editable localization texts on top of the
 * .properties bundles (see {@link BundleControl}).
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
	private L10nTextDao l10nTextDao;
	private PlatformTransactionManager transactionManager;
	private long reloadInterval = 60l; // seconds, 0 for no checks
	private long revisionCount = -1l; // the number of revisions when the snapshot was read
	private ScheduledExecutorService reloadExecutor = null;

	private static String getKey(L10nBundle bundle, String locale) {
		return bundle.name() + KEY_SEPARATOR + (locale == null ? "" : locale);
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
	}

	@Override
	public String getOverlay(String baseName, Locale locale) {
		L10nBundle bundle = L10nUtil.getInputFieldL10nBundle(baseName);
		// the texts are saved per language: a country or variant bundle (e.g. de_AT) gets them from its parent (de) instead,
		// so its own .properties texts still take precedence for it
		if (bundle != null && (locale == null || (locale.getCountry().isEmpty() && locale.getVariant().isEmpty() && locale.getScript().isEmpty()))) {
			return texts.get(getKey(bundle, locale == null ? "" : CommonUtil.localeToString(locale)));
		}
		return null;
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
	 * Reads the snapshot again if the number of revisions changed (or always), and drops the cached bundles if a text changed.
	 */
	private void reload(final boolean always) {
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setReadOnly(true);
		transactionTemplate.execute(new TransactionCallback<Object>() {

			@Override
			public Object doInTransaction(TransactionStatus status) {
				long count = l10nTextDao.getCount();
				if (always || count != revisionCount) {
					boolean changed = false;
					Iterator<L10nText> it = l10nTextDao.findAllLatest().iterator();
					// revisions are only added (never deleted), so a reload adds or replaces texts, it removes none
					synchronized (texts) {
						while (it.hasNext()) {
							L10nText text = it.next();
							changed |= install(getKey(text.getBundle(), text.getLocale()), text.getText(), text.getVersion());
						}
						revisionCount = count;
					}
					if (changed && !always) {
						clearResourceBundleCache();
					}
				}
				return null;
			}
		});
	}

	public void setL10nTextDao(L10nTextDao l10nTextDao) {
		this.l10nTextDao = l10nTextDao;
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
	public void update(final L10nBundle bundle, final String locale, final String text, final long version) {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {

				@Override
				public void afterCommit() {
					put(bundle, locale, text, version);
				}
			});
		} else {
			put(bundle, locale, text, version);
		}
	}

	private void put(L10nBundle bundle, String locale, String text, long version) {
		synchronized (texts) {
			install(getKey(bundle, locale), text != null ? text : "", version);
		}
		clearResourceBundleCache();
	}
}
