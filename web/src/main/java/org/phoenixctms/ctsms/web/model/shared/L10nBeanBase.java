package org.phoenixctms.ctsms.web.model.shared;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.phoenixctms.ctsms.vo.BundleTextOutVO;
import org.phoenixctms.ctsms.vo.L10nMissingKeyVO;
import org.phoenixctms.ctsms.web.component.datatable.DataTable;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.GetParamNames;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.context.RequestContext;

/**
 * A localization (L10n) tab: the editable localization texts of some bundles in one locale, and the keys of the
 * shown entity (and its usages) that have no text in that locale. The texts are saved as revisions on top of the
 * texts in the .properties files (see BundleTextRevisions in core).
 */
public abstract class L10nBeanBase extends ManagedBeanBase {

	/**
	 * The text of one bundle as loaded into the editor, and as edited.
	 */
	public static class L10nTextEditor {

		private final TextBundle bundle;
		private String text;
		private String originalText;
		private Long version;
		private BundleTextOutVO out;
		private String propertiesText;

		private L10nTextEditor(TextBundle bundle) {
			this.bundle = bundle;
		}

		public TextBundle getBundle() {
			return bundle;
		}

		public String getBundleName() {
			return bundle.name();
		}

		public String getModifiedAnnotation() {
			if (out != null) {
				return WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
			}
			return "";
		}

		public BundleTextOutVO getOut() {
			return out;
		}

		/**
		 * The texts of the .properties files in the locale (read-only; the database texts take precedence).
		 */
		public String getPropertiesText() {
			return propertiesText;
		}

		public String getText() {
			return text;
		}

		public boolean isPropertiesTextEmpty() {
			return propertiesText == null || propertiesText.trim().length() == 0;
		}

		private void load(BundleTextOutVO out, String propertiesText) {
			this.out = out;
			text = out != null ? out.getText() : "";
			originalText = text;
			version = out != null ? out.getVersion() : null;
			this.propertiesText = propertiesText;
		}

		public void setPropertiesText(String propertiesText) {
			// read-only: the posted value of the read-only editor is ignored
		}

		public void setText(String text) {
			this.text = text;
		}
	}

	private final static String ROOT_LOCALE = "";
	private final static String MISSING_KEYS_TABLE_ID = "l10nmissingkeys";
	private final static String ROOT_LANGUAGE = Locale.ENGLISH.getLanguage();

	private static boolean isFiltered(DataTable dataTable) {
		Map<String, String> filters = dataTable.getFilters();
		if (filters != null) {
			Iterator<String> it = filters.values().iterator();
			while (it.hasNext()) {
				String filter = it.next();
				if (filter != null && filter.trim().length() > 0) {
					return true;
				}
			}
		}
		return false;
	}

	private Long entityId;
	private String locale;
	private ArrayList<SelectItem> locales;
	private ArrayList<L10nTextEditor> editors;
	private Collection<L10nMissingKeyVO> missingKeys;

	protected L10nBeanBase() {
		super();
		locale = ROOT_LOCALE;
		editors = new ArrayList<L10nTextEditor>();
		resetEditors();
		missingKeys = new ArrayList<L10nMissingKeyVO>();
	}

	/**
	 * New, empty editors for the bundles of {@link #getBundles()}, for a bean whose bundles change (a bundle picker).
	 */
	protected final void resetEditors() {
		editors.clear();
		for (TextBundle bundle : getBundles()) {
			editors.add(new L10nTextEditor(bundle));
		}
	}

	/**
	 * Loads the texts of the editors again (e.g. after another bundle was picked).
	 */
	protected final void reloadTexts() {
		loadTexts();
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		RequestContext requestContext = RequestContext.getCurrentInstance();
		if (requestContext != null) {
			requestContext.addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
		}
	}

	@Override
	protected String changeAction(Long id) {
		entityId = id;
		DataTable.clearFilters(MISSING_KEYS_TABLE_ID);
		loadTexts();
		return CHANGE_OUTCOME;
	}

	/**
	 * Reloads the texts of the selected locale (locale dropdown).
	 */
	public void changeLocale() {
		DataTable.clearFilters(MISSING_KEYS_TABLE_ID);
		loadTexts();
		appendRequestContextCallbackArgs(true);
	}

	public String getAddKeyButtonTitle(TextBundle bundle) {
		return Messages.getMessage(MessageCodes.INPUT_FIELD_L10N_ADD_KEY_BUTTON_TITLE, getBundleTabTitle(bundle));
	}

	/**
	 * The label of an editor, naming the language of its texts (e.g. "Global list of eCRF section texts in German:").
	 */
	/**
	 * The label of the editor of the bundle, without its colon, followed by where the texts come from.
	 */
	public String getPropertiesEditorLabel(TextBundle bundle) {
		String editorLabel = getBundleEditorLabel(bundle).trim();
		if (editorLabel.endsWith(":")) {
			editorLabel = editorLabel.substring(0, editorLabel.length() - 1).trim();
		}
		return Messages.getMessage(MessageCodes.L10N_PROPERTIES_EDITOR_LABEL, editorLabel);
	}

	public String getBundleEditorLabel(TextBundle bundle) {
		return bundle != null ? Messages.getMessage(getBundleMessageCode(MessageCodes.INPUT_FIELD_L10N_BUNDLE_EDITOR_LABEL_PREFIX, bundle), getEditorLocaleLabel()) : "";
	}

	public String getBundleLabel(TextBundle bundle) {
		return bundle != null ? Messages.getString(getBundleMessageCode(MessageCodes.INPUT_FIELD_L10N_BUNDLE_LABEL_PREFIX, bundle)) : "";
	}

	// a StringBuilder, as the JSF 2.1 annotation scanner may miss a bean with string concatenation (invokedynamic), see JsfAnnotationScanCheck:
	private static String getBundleMessageCode(String prefix, TextBundle bundle) {
		return new StringBuilder(prefix).append(bundle.name().toLowerCase(Locale.ROOT)).toString();
	}

	protected String getSavedMessageCode() {
		return MessageCodes.INPUT_FIELD_L10N_TEXT_SAVED;
	}

	protected String getUnchangedMessageCode() {
		return MessageCodes.INPUT_FIELD_L10N_TEXT_UNCHANGED;
	}

	/**
	 * The bundles with an editor tab.
	 */
	protected abstract Collection<TextBundle> getBundles();

	public String getBundleTabTitle(TextBundle bundle) {
		return bundle != null ? Messages.getString(getBundleMessageCode(MessageCodes.INPUT_FIELD_L10N_BUNDLE_TAB_TITLE_PREFIX, bundle)) : "";
	}

	private L10nTextEditor getEditor(String bundleName) {
		Iterator<L10nTextEditor> it = editors.iterator();
		while (it.hasNext()) {
			L10nTextEditor editor = it.next();
			if (editor.getBundleName().equals(bundleName)) {
				return editor;
			}
		}
		return null;
	}

	public int getEditorIndex(TextBundle bundle) {
		for (int i = 0; i < editors.size(); i++) {
			if (editors.get(i).getBundle().equals(bundle)) {
				return i;
			}
		}
		return -1;
	}

	protected String getEditorLocaleLabel() {
		if (ROOT_LOCALE.equals(locale)) {
			return Messages.getString(MessageCodes.INPUT_FIELD_L10N_EDITOR_LABEL_ROOT_LOCALE);
		}
		String name = locale;
		Iterator<SelectItem> it = getLocales().iterator();
		while (it.hasNext()) {
			SelectItem item = it.next();
			if (locale.equals(item.getValue())) {
				name = item.getLabel();
				break;
			}
		}
		return Messages.getMessage(MessageCodes.INPUT_FIELD_L10N_EDITOR_LABEL_LOCALE, name);
	}

	public ArrayList<L10nTextEditor> getEditors() {
		return editors;
	}

	protected Long getEntityId() {
		return entityId;
	}

	/**
	 * The GET parameter with the ID of the shown entity.
	 */
	protected abstract GetParamNames getEntityIdParamName();

	/**
	 * The key escaped as in a .properties text (whitespace, separators, comment characters and backslashes),
	 * followed by "=", to paste as the start of a line into an editor.
	 */
	public String getKeyLine(String key) {
		StringBuilder line = new StringBuilder();
		if (key != null) {
			for (int i = 0; i < key.length(); i++) {
				char c = key.charAt(i);
				switch (c) {
					case '\t':
						line.append("\\t");
						break;
					case '\n':
						line.append("\\n");
						break;
					case '\r':
						line.append("\\r");
						break;
					case '\f':
						line.append("\\f");
						break;
					case ' ':
					case '=':
					case ':':
					case '#':
					case '!':
					case '\\':
						line.append('\\').append(c);
						break;
					default:
						line.append(c);
						break;
				}
			}
		}
		return line.append('=').toString();
	}

	public String getLocale() {
		return locale;
	}

	public ArrayList<SelectItem> getLocales() {
		if (locales == null) {
			locales = new ArrayList<SelectItem>();
			// the default (root) texts are the English ones and the fallback of every language, so English has no entry of its own:
			locales.add(new SelectItem(ROOT_LOCALE, Messages.getString(MessageCodes.INPUT_FIELD_L10N_ROOT_LOCALE_LABEL)));
			Iterator<SelectItem> it = WebUtil.getLocales().iterator();
			while (it.hasNext()) {
				SelectItem locale = it.next();
				if (!ROOT_LANGUAGE.equals(locale.getValue())) {
					locales.add(locale);
				}
			}
		}
		return locales;
	}

	public Collection<L10nMissingKeyVO> getMissingKeys() {
		return missingKeys;
	}

	/**
	 * Loads the entity ID from the GET parameter; to call from the @PostConstruct method of the bean.
	 */
	protected final void initL10n() {
		Long id = WebUtil.getLongParamValue(getEntityIdParamName());
		if (id != null) {
			this.load(id);
		} else {
			loadTexts();
		}
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	@Override
	public boolean isCreated() {
		return entityId != null;
	}

	@Override
	public boolean isEditable() {
		return isCreated();
	}

	public boolean isMissingKeysEmpty() {
		return missingKeys == null || missingKeys.isEmpty();
	}

	/**
	 * After the missing keys were reloaded (save, reload), moves the table back to its last page if the list
	 * became shorter than the shown page's row offset. The re-rendered table lists all keys without applying
	 * the filters again, so set filters are cleared (first page) rather than left in the filter inputs.
	 */
	private void keepMissingKeysPageInRange() {
		DataTable dataTable = (DataTable) WebUtil.findComponentById(MISSING_KEYS_TABLE_ID);
		if (dataTable != null) {
			int count = missingKeys != null ? missingKeys.size() : 0;
			if (isFiltered(dataTable)) {
				dataTable.clearFilters();
			} else if (dataTable.getFirst() >= count) {
				int rows = dataTable.getRows();
				dataTable.setFirst(rows > 0 && count > 0 ? ((count - 1) / rows) * rows : 0);
			}
		}
	}

	@Override
	public String loadAction() {
		return loadAction(entityId);
	}

	@Override
	public String loadAction(Long id) {
		if (id == null ? entityId != null : !id.equals(entityId)) {
			DataTable.clearFilters(MISSING_KEYS_TABLE_ID);
		}
		entityId = id;
		loadTexts();
		return LOAD_OUTCOME;
	}

	/**
	 * The keys of the entity (and its usages) without a text in the locale.
	 */
	protected abstract Collection<L10nMissingKeyVO> loadL10nMissingKeys(Long entityId, String locale)
			throws AuthenticationException, AuthorisationException, ServiceException;

	/**
	 * The latest saved text of the bundle in the locale, or null.
	 */
	protected abstract BundleTextOutVO loadL10nText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException;

	/**
	 * The texts of the .properties files of the bundle in the locale (classpath and CTSMS_PROPERTIES overloads, without the database texts).
	 */
	protected abstract String loadL10nPropertiesText(TextBundle bundle, String locale) throws AuthenticationException, AuthorisationException, ServiceException;

	private void loadMissingKeys() {
		missingKeys = new ArrayList<L10nMissingKeyVO>();
		if (entityId != null) {
			try {
				missingKeys = loadL10nMissingKeys(entityId, locale);
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
	}

	private void loadText(L10nTextEditor editor) {
		BundleTextOutVO out = null;
		String propertiesText = null;
		try {
			out = loadL10nText(editor.getBundle(), locale);
			propertiesText = loadL10nPropertiesText(editor.getBundle(), locale);
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		editor.load(out, propertiesText);
	}

	private void loadTexts() {
		Iterator<L10nTextEditor> it = editors.iterator();
		while (it.hasNext()) {
			loadText(it.next());
		}
		loadMissingKeys();
	}

	/**
	 * Reloads the text of one editor (its reload button), so unsaved edits in the other editors are kept.
	 */
	public void reload(String bundleName) {
		L10nTextEditor editor = getEditor(bundleName);
		if (editor != null) {
			loadText(editor);
			loadMissingKeys();
			keepMissingKeysPageInRange();
		}
		appendRequestContextCallbackArgs(editor != null);
	}

	public final void save(String bundleName) {
		actionPostProcess(saveAction(bundleName));
	}

	private String saveAction(String bundleName) {
		L10nTextEditor editor = getEditor(bundleName);
		if (editor == null) {
			return ERROR_OUTCOME;
		}
		BundleTextInVO in = new BundleTextInVO();
		in.setBundle(editor.getBundle());
		in.setLocale(locale);
		in.setText(editor.getText());
		in.setOriginalText(editor.originalText);
		in.setVersion(editor.version);
		try {
			BundleTextOutVO out = saveL10nText(in);
			Long previousVersion = editor.version;
			// a save does not change the .properties files:
			editor.load(out, editor.propertiesText);
			if (out != null && (previousVersion == null || out.getVersion() != previousVersion.longValue())) {
				addOperationSuccessMessage(getSavedMessageCode());
			} else {
				addOperationSuccessMessage(getUnchangedMessageCode());
			}
			// characters of the saved texts that the PDFs of input fields cannot print (the texts are saved anyway):
			if (out != null) {
				WebUtil.addMissingPdfGlyphsMessage(out.getMissingPdfGlyphs());
			}
			loadMissingKeys();
			keepMissingKeysPageInRange();
			return UPDATE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	/**
	 * Saves the text of a bundle as a new revision (merged with concurrent changes), returns the latest revision.
	 */
	protected abstract BundleTextOutVO saveL10nText(BundleTextInVO in) throws AuthenticationException, AuthorisationException, ServiceException;

	public void setLocale(String locale) {
		this.locale = locale != null ? locale : ROOT_LOCALE;
	}
}
