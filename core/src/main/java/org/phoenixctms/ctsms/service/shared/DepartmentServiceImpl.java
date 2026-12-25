// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2017.
/**
 * This is only generated once! It will never be overwritten.
 * You can (and have to!) safely modify it by hand.
 * TEMPLATE:    SpringServiceImpl.vsl in andromda-spring cartridge
 * MODEL CLASS: AndroMDAModel::ctsms::org.phoenixctms.ctsms::service::shared::DepartmentService
 * STEREOTYPE:  Service
 */
package org.phoenixctms.ctsms.service.shared;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.MissingResourceException;
import java.util.Set;
import java.util.regex.Pattern;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.domain.BundleText;
import org.phoenixctms.ctsms.domain.BundleTextDao;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.FileDao;
import org.phoenixctms.ctsms.domain.JournalEntry;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.Permission;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.SignupInstance;
import org.phoenixctms.ctsms.domain.SignupInstanceDao;
import org.phoenixctms.ctsms.domain.SignupInstanceDaoImpl;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.enumeration.DepartmentNameL10nKeyUsageType;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.security.CredentialSecretRefresh;
import org.phoenixctms.ctsms.security.PasswordPolicy;
import org.phoenixctms.ctsms.util.BundleControl;
import org.phoenixctms.ctsms.util.BundleTextRevisions;
import org.phoenixctms.ctsms.util.CheckIDUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.DepartmentSettings;
import org.phoenixctms.ctsms.util.InputFieldL10nTextUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.SelectMessageFormat;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.util.SignupSettings;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.util.TrustedHostsCheck;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.BundleTextInVO;
import org.phoenixctms.ctsms.vo.BundleTextOutVO;
import org.phoenixctms.ctsms.vo.CourseOutVO;
import org.phoenixctms.ctsms.vo.DepartmentAssociationCountsVO;
import org.phoenixctms.ctsms.vo.DepartmentInVO;
import org.phoenixctms.ctsms.vo.DepartmentNameL10nKeyUsageVO;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.vo.DepartmentProbandVO;
import org.phoenixctms.ctsms.vo.DepartmentSettingsBundleVO;
import org.phoenixctms.ctsms.vo.InventoryOutVO;
import org.phoenixctms.ctsms.vo.L10nMissingKeyVO;
import org.phoenixctms.ctsms.vo.MassMailOutVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.PasswordPolicyVO;
import org.phoenixctms.ctsms.vo.SignupInstanceInVO;
import org.phoenixctms.ctsms.vo.SignupInstanceOutVO;
import org.phoenixctms.ctsms.vo.SignupInstanceReportInVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;

/**
 * Departments (sites): create, edit, hide or delete (only while nothing refers to them), department password, names in
 * every language (DEPARTMENT_NAMES localization texts), and what belongs to a department.
 *
 * @see org.phoenixctms.ctsms.service.shared.DepartmentService
 */
public class DepartmentServiceImpl
		extends DepartmentServiceBase {

	private CredentialSecretRefresh credentialSecretRefresh;

	// a host name or a name like it (Signup's signup_instance_name):
	private final static Pattern SIGNUP_INSTANCE_NAME_REGEXP = Pattern.compile("[A-Za-z0-9][A-Za-z0-9_.:-]*");
	// SIGNUP_INSTANCE.REPORTER CHARACTER VARYING(1024):
	private final static int REPORTER_MAX_LENGTH = 1024;
	private final static String UNKNOWN_REPORT_MESSAGE = "?";
	private final static String SET_TRUSTED_HOSTS_TEXT_SERVICE_METHOD = DepartmentService.class.getCanonicalName() + ".setTrustedHostsText";

	private final static String USAGE_SEPARATOR = ", ";

	private static DepartmentNameL10nKeyUsageVO createUsage(DepartmentNameL10nKeyUsageType type, TrialOutVO trial, String key, String bundle) {
		DepartmentNameL10nKeyUsageVO usage = new DepartmentNameL10nKeyUsageVO();
		usage.setType(type);
		usage.setTrial(trial);
		usage.setKey(key);
		usage.setBundle(bundle);
		return usage;
	}

	private static String usagesToString(Collection<DepartmentNameL10nKeyUsageVO> usages) {
		StringBuilder result = new StringBuilder();
		Iterator<DepartmentNameL10nKeyUsageVO> it = usages.iterator();
		while (it.hasNext()) {
			DepartmentNameL10nKeyUsageVO usage = it.next();
			if (result.length() > 0) {
				result.append(USAGE_SEPARATOR);
			}
			if (usage.getTrial() != null) {
				result.append(CommonUtil.trialOutVOToString(usage.getTrial()));
			} else {
				result.append(usage.getKey());
			}
		}
		return result.toString();
	}

	private void checkDepartmentInput(DepartmentInVO departmentIn, Department original) throws Exception {
		String nameL10nKey = departmentIn.getNameL10nKey();
		// the syntax applies to a new or changed key; an existing one (e.g. "department abcd 1" of the demo data) stays valid
		boolean keyChanged = original == null || !original.getNameL10nKey().equals(nameL10nKey);
		if (nameL10nKey == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_NAME_L10N_KEY_INVALID, nameL10nKey);
		} else if (keyChanged) {
			ServiceUtil.checkDepartmentNameL10nKey(nameL10nKey);
		}
		Department existing = this.getDepartmentDao().searchUniqueNameL10nKey(nameL10nKey);
		if (existing != null && (original == null || !existing.getId().equals(original.getId()))) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_NAME_L10N_KEY_ALREADY_EXISTS, nameL10nKey);
		}
		if (original != null && !original.getNameL10nKey().equals(nameL10nKey)) {
			Collection<DepartmentNameL10nKeyUsageVO> usages = getNameL10nKeyUsages(original.getNameL10nKey());
			if (usages.size() > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_NAME_L10N_KEY_IN_USE, original.getNameL10nKey(), usagesToString(usages));
			}
			// the names move to the new key in every language (renameNameL10nKey); a text the new key already has would be
			// taken over instead, so the rename is refused before anything is saved:
			String locale = getLocaleWithNameText(nameL10nKey);
			if (locale != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_NAME_L10N_KEY_HAS_TEXT, nameL10nKey,
						locale.length() > 0 ? locale : L10nUtil.INPUT_FIELD_L10N_ROOT_LANGUAGE);
			}
		}
	}

	/**
	 * The first language whose saved site names (DEPARTMENT_NAMES) have a text for the key ("" for the default texts), or null.
	 */
	private String getLocaleWithNameText(String nameL10nKey) throws Exception {
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		ArrayList<String> locales = new ArrayList<String>();
		locales.add("");
		locales.addAll(L10nUtil.getInputFieldL10nLocales());
		Iterator<String> localesIt = locales.iterator();
		while (localesIt.hasNext()) {
			String locale = localesIt.next();
			BundleText latest = bundleTextDao.findLatest(TextBundle.DEPARTMENT_NAMES, locale, null);
			if (latest != null && InputFieldL10nTextUtil.parse(latest.getText()).containsKey(nameL10nKey)) {
				return locale;
			}
		}
		return null;
	}

	/**
	 * Where a department name key is used other than as the key of its names: proband alias formats that select on it or write
	 * it out ({0}), and department specific settings (<setting key>_<name key>, e.g. the PDF template files of a site).
	 * Renaming the key would silently change what these produce.
	 */
	private Collection<DepartmentNameL10nKeyUsageVO> getNameL10nKeyUsages(String nameL10nKey) throws Exception {
		ArrayList<DepartmentNameL10nKeyUsageVO> result = new ArrayList<DepartmentNameL10nKeyUsageVO>();
		TrialDao trialDao = this.getTrialDao();
		Iterator<Trial> trialsIt = trialDao.findByProbandAliasFormatNotEmpty().iterator();
		while (trialsIt.hasNext()) {
			Trial trial = trialsIt.next();
			if (SelectMessageFormat.usesArgument(trial.getProbandAliasFormat(), nameL10nKey)) {
				result.add(createUsage(DepartmentNameL10nKeyUsageType.PROBAND_ALIAS_FORMAT, trialDao.toTrialOutVO(trial), null, null));
			}
		}
		String suffix = "_" + nameL10nKey;
		for (Bundle bundle : Bundle.values()) {
			Map<String, String> settings = Settings.getBundleMap(bundle, true);
			Iterator<String> keysIt = settings.keySet().iterator();
			while (keysIt.hasNext()) {
				String key = keysIt.next();
				if (key.length() > suffix.length() && key.endsWith(suffix) && settings.containsKey(key.substring(0, key.length() - suffix.length()))) {
					result.add(createUsage(DepartmentNameL10nKeyUsageType.SETTING, null, key, bundle.name()));
				}
			}
		}
		return result;
	}

	/**
	 * Keeps the names of a department in every language when its key is renamed: the key is renamed in the latest
	 * DEPARTMENT_NAMES text of each language (a new revision). A name that exists only in the .properties files of a language
	 * (which cannot be renamed) is saved under the new key. A language whose .properties files have the new key already, but
	 * not the old one, gets the name it showed (e.g. from the default texts) saved, so it does not show that other text.
	 */
	private void renameNameL10nKey(String oldKey, String newKey, Timestamp now, User user) throws Exception {
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		String baseName = L10nUtil.getInputFieldL10nBundleBasename(TextBundle.DEPARTMENT_NAMES);
		ArrayList<String> locales = new ArrayList<String>();
		locales.add("");
		locales.addAll(L10nUtil.getInputFieldL10nLocales());
		// the names shown before the rename (with the fallback to the default texts), read before anything is saved:
		HashMap<String, String> shownNames = new HashMap<String, String>();
		Iterator<String> localesIt = locales.iterator();
		while (localesIt.hasNext()) {
			String locale = localesIt.next();
			try {
				shownNames.put(locale, L10nUtil.getInputFieldL10nBundle(TextBundle.DEPARTMENT_NAMES, locale).getString(oldKey));
			} catch (MissingResourceException e) {
			}
		}
		localesIt = locales.iterator();
		while (localesIt.hasNext()) {
			String locale = localesIt.next();
			BundleText latest = BundleTextRevisions.lockLatest(bundleTextDao, TextBundle.DEPARTMENT_NAMES, locale, null);
			String latestText = latest != null ? latest.getText() : "";
			LinkedHashMap<String, String> entries = InputFieldL10nTextUtil.parse(latestText);
			if (entries.containsKey(newKey)) {
				continue;
			}
			LinkedHashMap<String, InputFieldL10nTextUtil.Change> changes = new LinkedHashMap<String, InputFieldL10nTextUtil.Change>();
			if (entries.containsKey(oldKey)) {
				changes.put(oldKey, new InputFieldL10nTextUtil.Change(entries.get(oldKey), null));
				changes.put(newKey, new InputFieldL10nTextUtil.Change(null, entries.get(oldKey)));
			} else {
				Map<String, String> propertiesTexts = BundleControl.getPropertiesTexts(baseName,
						locale.length() > 0 ? CommonUtil.localeFromString(locale) : Locale.ROOT, CommonUtil.class.getClassLoader());
				String name = propertiesTexts.get(oldKey);
				if (name == null && propertiesTexts.containsKey(newKey)) {
					// the new key has a text of its own in this language: keep the name it showed (from the default texts)
					name = shownNames.get(locale);
				}
				if (name == null) {
					continue;
				}
				changes.put(newKey, new InputFieldL10nTextUtil.Change(null, name));
			}
			BundleTextRevisions.saveText(bundleTextDao, TextBundle.DEPARTMENT_NAMES, locale, InputFieldL10nTextUtil.apply(latestText, changes), latest, now, user);
		}
	}

	private DepartmentProbandVO toDepartmentProbandVO(Proband proband) {
		DepartmentProbandVO result = new DepartmentProbandVO();
		result.setId(proband.getId());
		result.setCategory(this.getProbandCategoryDao().toProbandCategoryVO(proband.getCategory()));
		result.setPerson(proband.isPerson());
		result.setBlinded(proband.isBlinded());
		result.setDeferredDelete(proband.isDeferredDelete());
		result.setModifiedTimestamp(proband.getModifiedTimestamp());
		return result;
	}

	@Override
	protected DepartmentOutVO handleAddDepartment(AuthenticationVO auth, DepartmentInVO newDepartment, String plainNewDepartmentPassword, Boolean passwordSecret)
			throws Exception {
		checkDepartmentInput(newDepartment, null);
		CredentialSecretRefresh.checkDepartmentPasswordSecret(newDepartment.getNameL10nKey(), passwordSecret);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		PasswordPolicy.DEPARTMENT.checkStrength(plainNewDepartmentPassword);
		DepartmentDao departmentDao = this.getDepartmentDao();
		Department department = ServiceUtil.createDepartment(newDepartment.getNameL10nKey(), newDepartment.getVisible(), plainNewDepartmentPassword, now, user,
				departmentDao);
		DepartmentOutVO result = departmentDao.toDepartmentOutVO(department);
		ServiceUtil.logSystemMessage(department, result, now, user, SystemMessageCodes.DEPARTMENT_CREATED, result, null, this.getJournalEntryDao());
		credentialSecretRefresh.afterDepartmentCreate(department, plainNewDepartmentPassword, passwordSecret);
		return result;
	}

	@Override
	protected DepartmentOutVO handleUpdateDepartment(AuthenticationVO auth, DepartmentInVO modifiedDepartment) throws Exception {
		DepartmentDao departmentDao = this.getDepartmentDao();
		Department originalDepartment = CheckIDUtil.checkDepartmentId(modifiedDepartment.getId(), departmentDao, LockMode.PESSIMISTIC_WRITE);
		checkDepartmentInput(modifiedDepartment, originalDepartment);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		DepartmentOutVO original = departmentDao.toDepartmentOutVO(originalDepartment);
		String oldNameL10nKey = originalDepartment.getNameL10nKey();
		departmentDao.evict(originalDepartment);
		Department department = departmentDao.departmentInVOToEntity(modifiedDepartment);
		CoreUtil.modifyVersion(originalDepartment, department, now, user);
		departmentDao.update(department);
		boolean renamed = !oldNameL10nKey.equals(department.getNameL10nKey());
		if (renamed) {
			renameNameL10nKey(oldNameL10nKey, department.getNameL10nKey(), now, user);
			credentialSecretRefresh.afterDepartmentRename(department, oldNameL10nKey);
		}
		DepartmentOutVO result = departmentDao.toDepartmentOutVO(department);
		if (renamed && department.getNameL10nKey().equals(result.getName()) && !oldNameL10nKey.equals(original.getName())) {
			// the moved names reach the bundle overlay only after the commit, so the name is still the one under the old key:
			result.setName(original.getName());
		}
		ServiceUtil.logSystemMessage(department, result, now, user, SystemMessageCodes.DEPARTMENT_UPDATED, result, original, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected DepartmentOutVO handleDeleteDepartment(AuthenticationVO auth, Long departmentId) throws Exception {
		DepartmentDao departmentDao = this.getDepartmentDao();
		Department department = CheckIDUtil.checkDepartmentId(departmentId, departmentDao, LockMode.PESSIMISTIC_WRITE);
		DepartmentOutVO result = departmentDao.toDepartmentOutVO(department);
		DepartmentAssociationCountsVO counts = getAssociationCounts(departmentId);
		String inUse = associationCountsToString(counts);
		if (inUse.length() > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_IN_USE, result.getName(), inUse);
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Iterator<JournalEntry> journalEntriesIt = journalEntryDao.findJournal(JournalModule.DEPARTMENT_JOURNAL, departmentId, false, null).iterator();
		while (journalEntriesIt.hasNext()) {
			JournalEntry journalEntry = journalEntriesIt.next();
			journalEntry.setDepartment(null);
			journalEntryDao.remove(journalEntry);
		}
		// the settings of the department (its files count as associated, see getAssociationCounts):
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		bundleTextDao.remove(bundleTextDao.findByDepartment(departmentId));
		credentialSecretRefresh.afterDepartmentDelete(department);
		departmentDao.remove(department);
		ServiceUtil.logSystemMessage(user, this.getUserDao().toUserOutVO(user), now, user, SystemMessageCodes.DEPARTMENT_DELETED, result, null, journalEntryDao);
		return result;
	}

	private DepartmentAssociationCountsVO getAssociationCounts(Long departmentId) {
		DepartmentAssociationCountsVO result = new DepartmentAssociationCountsVO();
		result.setUsers(this.getUserDao().getCount(departmentId));
		result.setStaff(this.getStaffDao().getCount(departmentId));
		result.setInventory(this.getInventoryDao().getCount(departmentId));
		result.setCourses(this.getCourseDao().getCount(departmentId));
		result.setTrials(this.getTrialDao().getCount(departmentId));
		result.setProbands(this.getProbandDao().getCount(departmentId));
		result.setMassMails(this.getMassMailDao().getCount(departmentId));
		result.setFiles(this.getFileDao().getCount(FileModule.DEPARTMENT_DOCUMENT, departmentId, null, false, null, null, null, null, null));
		return result;
	}

	private static String associationCountsToString(DepartmentAssociationCountsVO counts) {
		StringBuilder result = new StringBuilder();
		appendCount(result, counts.getUsers(), "users");
		appendCount(result, counts.getStaff(), "staff");
		appendCount(result, counts.getInventory(), "inventory");
		appendCount(result, counts.getCourses(), "courses");
		appendCount(result, counts.getTrials(), "trials");
		appendCount(result, counts.getProbands(), "probands");
		appendCount(result, counts.getMassMails(), "mass mails");
		appendCount(result, counts.getFiles(), "files");
		return result.toString();
	}

	private static void appendCount(StringBuilder result, Long count, String what) {
		if (count != null && count > 0l) {
			if (result.length() > 0) {
				result.append(USAGE_SEPARATOR);
			}
			result.append(count);
			result.append(" ");
			result.append(what);
		}
	}

	@Override
	protected DepartmentOutVO handleGetDepartment(AuthenticationVO auth, Long departmentId) throws Exception {
		DepartmentDao departmentDao = this.getDepartmentDao();
		return departmentDao.toDepartmentOutVO(CheckIDUtil.checkDepartmentId(departmentId, departmentDao));
	}

	@Override
	protected Collection<DepartmentOutVO> handleGetDepartmentList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		DepartmentDao departmentDao = this.getDepartmentDao();
		Collection departments;
		if (departmentId != null) {
			// restricted to one department (e.g. the user's own)
			departments = new ArrayList<Department>();
			departments.add(CheckIDUtil.checkDepartmentId(departmentId, departmentDao));
			if (psf != null) {
				psf.setRowCount(1l);
			}
		} else {
			departments = departmentDao.findDepartments(null, psf);
		}
		departmentDao.toDepartmentOutVOCollection(departments);
		return departments;
	}

	@Override
	protected DepartmentOutVO handleChangeDepartmentPassword(AuthenticationVO auth, Long departmentId, String plainNewDepartmentPassword,
			String plainOldDepartmentPassword, Boolean passwordSecret) throws Exception {
		DepartmentDao departmentDao = this.getDepartmentDao();
		// lock the department before its users, so concurrent changes cannot both pass the old password check:
		Department department = CheckIDUtil.checkDepartmentId(departmentId, departmentDao, LockMode.PESSIMISTIC_WRITE);
		CredentialSecretRefresh.checkDepartmentPasswordSecret(department.getNameL10nKey(), passwordSecret);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		DepartmentOutVO original = departmentDao.toDepartmentOutVO(department);
		ServiceUtil.changeDepartmentPassword(department, plainNewDepartmentPassword, plainOldDepartmentPassword, now, user, departmentDao, this.getUserDao(),
				this.getKeyPairDao(), this.getPasswordDao(), this.getJournalEntryDao());
		CoreUtil.modifyVersion(department, department.getVersion(), now, user);
		departmentDao.update(department);
		DepartmentOutVO result = departmentDao.toDepartmentOutVO(department);
		ServiceUtil.logSystemMessage(department, result, now, user, SystemMessageCodes.DEPARTMENT_PASSWORD_CHANGED, result, original, this.getJournalEntryDao());
		credentialSecretRefresh.afterDepartmentPasswordChange(department, plainNewDepartmentPassword, passwordSecret);
		return result;
	}

	@Override
	protected PasswordPolicyVO handleGetDepartmentPasswordPolicy(AuthenticationVO auth) throws Exception {
		return PasswordPolicy.DEPARTMENT.getPasswordPolicyVO();
	}

	@Override
	protected Collection<DepartmentNameL10nKeyUsageVO> handleGetDepartmentNameL10nKeyUsages(AuthenticationVO auth, Long departmentId) throws Exception {
		return getNameL10nKeyUsages(CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao()).getNameL10nKey());
	}

	@Override
	protected BundleTextOutVO handleGetDepartmentL10nText(AuthenticationVO auth, String locale) throws Exception {
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		BundleText latest = bundleTextDao.findLatest(TextBundle.DEPARTMENT_NAMES, BundleTextRevisions.checkLocale(locale), null);
		return latest != null ? bundleTextDao.toBundleTextOutVO(latest) : null;
	}

	@Override
	protected String handleGetDepartmentL10nPropertiesText(AuthenticationVO auth, String locale) throws Exception {
		return L10nUtil.getInputFieldL10nPropertiesText(TextBundle.DEPARTMENT_NAMES, BundleTextRevisions.checkLocale(locale));
	}

	@Override
	protected BundleTextOutVO handleSetDepartmentL10nText(AuthenticationVO auth, BundleTextInVO l10nText) throws Exception {
		if (!TextBundle.DEPARTMENT_NAMES.equals(l10nText.getBundle())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED, String.valueOf(l10nText.getBundle()));
		}
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		BundleTextRevisions.Saved saved = BundleTextRevisions.save(l10nText, bundleTextDao, now, user);
		if (saved.getChanges().size() > 0) {
			// a journal entry for each department whose name changed:
			DepartmentDao departmentDao = this.getDepartmentDao();
			JournalEntryDao journalEntryDao = this.getJournalEntryDao();
			String textName = BundleTextRevisions.getTextName(TextBundle.DEPARTMENT_NAMES, saved.getRevision().getLocale());
			Iterator<Entry<String, InputFieldL10nTextUtil.Change>> it = saved.getChanges().entrySet().iterator();
			while (it.hasNext()) {
				Entry<String, InputFieldL10nTextUtil.Change> change = it.next();
				Department department = departmentDao.searchUniqueNameL10nKey(change.getKey());
				if (department != null) {
					LinkedHashMap<String, InputFieldL10nTextUtil.Change> departmentChanges = new LinkedHashMap<String, InputFieldL10nTextUtil.Change>();
					departmentChanges.put(change.getKey(), change.getValue());
					journalEntryDao.addSystemMessage(department, now, user, SystemMessageCodes.DEPARTMENT_L10N_TEXT_UPDATED,
							new Object[] { CommonUtil.departmentOutVOToString(departmentDao.toDepartmentOutVO(department)), textName },
							new Object[] { BundleTextRevisions.getChangesComment(departmentChanges) });
				}
			}
		}
		return saved.getRevision() != null ? bundleTextDao.toBundleTextOutVO(saved.getRevision()) : null;
	}

	@Override
	protected BundleTextOutVO handleGetTrustedHostsText(AuthenticationVO auth) throws Exception {
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		BundleText latest = bundleTextDao.findLatest(TextBundle.TRUSTED_HOSTS, "", null);
		return latest != null ? bundleTextDao.toBundleTextOutVO(latest) : null;
	}

	@Override
	protected String handleGetTrustedHostsPropertiesText(AuthenticationVO auth) throws Exception {
		return L10nUtil.getInputFieldL10nPropertiesText(TextBundle.TRUSTED_HOSTS, "");
	}

	/**
	 * The trusted hosts are global (the same for every site) and have no languages: one text, on top of
	 * ctsms-trustedhosts.properties key by key. A save is checked first, so it cannot lock out the system or the saving host
	 * (see {@link TrustedHostsCheck}); it is journaled on the site of the saving user.
	 */
	@Override
	protected BundleTextOutVO handleSetTrustedHostsText(AuthenticationVO auth, BundleTextInVO l10nText) throws Exception {
		if (!TextBundle.TRUSTED_HOSTS.equals(l10nText.getBundle())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.L10N_BUNDLE_NOT_SUPPORTED, String.valueOf(l10nText.getBundle()));
		}
		if (!CommonUtil.isEmptyString(l10nText.getLocale())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_L10N_LOCALE_NOT_SUPPORTED, l10nText.getLocale());
		}
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		final Map<String, String> propertiesTexts = BundleControl.getPropertiesTexts(Settings.getTrustedHostsBundleBasename(), Locale.ROOT,
				CommonUtil.class.getClassLoader());
		final Collection<Permission> permissions = this.getPermissionDao().loadAll();
		final String host = CoreUtil.getHost();
		final String trustedIpRanges = Settings.getString(SettingCodes.TRUSTED_IP_RANGES, Bundle.SETTINGS, DefaultSettings.TRUSTED_IP_RANGES);
		BundleTextRevisions.Saved saved = BundleTextRevisions.save(l10nText, null, bundleTextDao, now, user,
				(newText, latestEntries) -> TrustedHostsCheck.check(newText, propertiesTexts, latestEntries, permissions, trustedIpRanges,
						SET_TRUSTED_HOSTS_TEXT_SERVICE_METHOD, host));
		if (saved.getChanges().size() > 0) {
			this.getJournalEntryDao().addSystemMessage(user.getDepartment(), now, user, SystemMessageCodes.TRUSTED_HOSTS_UPDATED, new Object[] {},
					new Object[] { BundleTextRevisions.getChangesComment(saved.getChanges()) });
		}
		return saved.getRevision() != null ? bundleTextDao.toBundleTextOutVO(saved.getRevision()) : null;
	}

	/**
	 * The bundles a department can have settings (or labels) of its own for, in the order they are offered.
	 */
	@Override
	protected Collection<DepartmentSettingsBundleVO> handleGetDepartmentSettingsBundles(AuthenticationVO auth) throws Exception {
		ArrayList<DepartmentSettingsBundleVO> result = new ArrayList<DepartmentSettingsBundleVO>();
		Iterator<TextBundle> it = DepartmentSettings.getEditableBundles().iterator();
		while (it.hasNext()) {
			result.add(DepartmentSettings.toBundleVO(it.next()));
		}
		return result;
	}

	@Override
	protected BundleTextOutVO handleGetDepartmentSettingsText(AuthenticationVO auth, Long departmentId, TextBundle bundle, String locale) throws Exception {
		CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		String textLocale = DepartmentSettings.checkBundleLocale(bundle, locale);
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		BundleText latest = bundleTextDao.findLatest(bundle, textLocale, departmentId);
		return latest != null ? bundleTextDao.toBundleTextOutVO(latest) : null;
	}

	/**
	 * The settings (or labels) of the .properties files that the texts of the departments take precedence over.
	 */
	@Override
	protected String handleGetDepartmentSettingsPropertiesText(AuthenticationVO auth, TextBundle bundle, String locale) throws Exception {
		return L10nUtil.getInputFieldL10nPropertiesText(bundle, DepartmentSettings.checkBundleLocale(bundle, locale));
	}

	@Override
	protected BundleTextOutVO handleSetDepartmentSettingsText(AuthenticationVO auth, BundleTextInVO settingsText) throws Exception {
		// locked, so the first saves of a text wait for each other too, and none comes in between a deletion of the department:
		Department department = CheckIDUtil.checkDepartmentId(settingsText.getDepartmentId(), this.getDepartmentDao(), LockMode.PESSIMISTIC_WRITE);
		DepartmentSettings.checkBundleLocale(settingsText.getBundle(), settingsText.getLocale());
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		final FileDao fileDao = this.getFileDao();
		final TextBundle bundle = settingsText.getBundle();
		final Long departmentId = department.getId();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		BundleTextRevisions.Saved saved = BundleTextRevisions.save(settingsText, department, bundleTextDao, now, user,
				(newText, latestEntries) -> DepartmentSettings.check(bundle, newText, departmentId, fileDao));
		if (saved.getChanges().size() > 0) {
			this.getJournalEntryDao().addSystemMessage(department, now, user, SystemMessageCodes.DEPARTMENT_SETTINGS_UPDATED,
					new Object[] { BundleTextRevisions.getTextName(bundle, settingsText.getLocale()) },
					new Object[] { BundleTextRevisions.getChangesComment(saved.getChanges()) });
		}
		return saved.getRevision() != null ? bundleTextDao.toBundleTextOutVO(saved.getRevision()) : null;
	}

	/**
	 * The signup instances: the settings of each Signup web app of bulk-processor (YAML, by its signup instance name), fetched
	 * by Signup and laid over its settings.yml. Global (not per site); journaled on the site of the saving user.
	 */
	@Override
	protected Collection<SignupInstanceOutVO> handleGetSignupInstances(AuthenticationVO auth) throws Exception {
		SignupInstanceDao signupInstanceDao = this.getSignupInstanceDao();
		ArrayList<SignupInstance> signupInstances = new ArrayList<SignupInstance>(signupInstanceDao.loadAll());
		signupInstances.sort((a, b) -> a.getName().compareTo(b.getName()));
		ArrayList<SignupInstanceOutVO> result = new ArrayList<SignupInstanceOutVO>(signupInstances.size());
		Iterator<SignupInstance> it = signupInstances.iterator();
		while (it.hasNext()) {
			result.add(signupInstanceDao.toSignupInstanceOutVO(it.next()));
		}
		return result;
	}

	@Override
	protected SignupInstanceOutVO handleGetSignupInstance(AuthenticationVO auth, Long signupInstanceId) throws Exception {
		SignupInstanceDao signupInstanceDao = this.getSignupInstanceDao();
		return signupInstanceDao.toSignupInstanceOutVO(checkSignupInstanceId(signupInstanceId, null));
	}

	/**
	 * The settings of a Signup web app by its signup instance name (REST, for Signup itself); null if there are none.
	 */
	@Override
	protected SignupInstanceOutVO handleGetSignupInstanceByName(AuthenticationVO auth, String name) throws Exception {
		SignupInstanceDao signupInstanceDao = this.getSignupInstanceDao();
		SignupInstance signupInstance = CommonUtil.isEmptyString(name) ? null : signupInstanceDao.searchUniqueName(name.trim());
		return signupInstance != null ? signupInstanceDao.toSignupInstanceOutVO(signupInstance) : null;
	}

	/**
	 * The report of a Signup web app (REST, for Signup itself) on the settings it fetched last: their version, null as message
	 * if it applied them, else why not, the site keys of its settings.yml and its host name. Not a change of the settings:
	 * version, modified user and timestamp stay (an editor open meanwhile can still save), and nothing is journaled.
	 */
	@Override
	protected SignupInstanceOutVO handleReportSignupInstance(AuthenticationVO auth, String name, SignupInstanceReportInVO report) throws Exception {
		SignupInstanceDao signupInstanceDao = this.getSignupInstanceDao();
		SignupInstance signupInstance = CommonUtil.isEmptyString(name) ? null : signupInstanceDao.searchUniqueName(name.trim());
		if (signupInstance == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_INSTANCE_NAME_NOT_FOUND, name);
		}
		if (report == null || report.getReportedVersion() == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_INSTANCE_REPORT_VERSION_REQUIRED);
		}
		// all columns are written: read them again under the lock, so settings saved meanwhile are not overwritten
		Long signupInstanceId = signupInstance.getId();
		signupInstanceDao.evict(signupInstance);
		signupInstance = checkSignupInstanceId(signupInstanceId, LockMode.PESSIMISTIC_WRITE);
		if (signupInstance.getReportedVersion() != null && report.getReportedVersion() < signupInstance.getReportedVersion()) {
			// a slower Signup process reports an older version than another one already did
			return signupInstanceDao.toSignupInstanceOutVO(signupInstance);
		}
		String reportMessage = clipReportText(report.getReportMessage(), BundleTextRevisions.TEXT_MAX_LENGTH);
		if (reportMessage == null && report.getReportMessage() != null) {
			// not applied, for an unknown reason: no message would mean applied
			reportMessage = UNKNOWN_REPORT_MESSAGE;
		}
		signupInstance.setReportedVersion(report.getReportedVersion());
		signupInstance.setReportTimestamp(new Timestamp(System.currentTimeMillis()));
		signupInstance.setReportMessage(reportMessage);
		signupInstance.setReportedSiteList(clipReportText(SignupInstanceDaoImpl.toReportedSiteList(report.getReportedSites()), BundleTextRevisions.TEXT_MAX_LENGTH));
		signupInstance.setReporter(clipReportText(report.getReporter(), REPORTER_MAX_LENGTH));
		signupInstanceDao.update(signupInstance);
		return signupInstanceDao.toSignupInstanceOutVO(signupInstance);
	}

	private static String clipReportText(String text, int maxLength) {
		if (CommonUtil.isEmptyString(text)) {
			return null;
		}
		text = text.trim();
		return text.length() > maxLength ? text.substring(0, maxLength) : text;
	}

	@Override
	protected SignupInstanceOutVO handleAddSignupInstance(AuthenticationVO auth, SignupInstanceInVO newSignupInstance) throws Exception {
		checkSignupInstanceInput(newSignupInstance, null);
		SignupInstanceDao signupInstanceDao = this.getSignupInstanceDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		SignupInstance signupInstance = signupInstanceDao.signupInstanceInVOToEntity(newSignupInstance);
		CoreUtil.modifyVersion(signupInstance, now, user);
		signupInstance = signupInstanceDao.create(signupInstance);
		SignupInstanceOutVO result = signupInstanceDao.toSignupInstanceOutVO(signupInstance);
		logSignupInstance(SystemMessageCodes.SIGNUP_INSTANCE_CREATED, result.getName(), SignupSettings.getChangesComment("", result.getSettings()), now, user);
		return result;
	}

	@Override
	protected SignupInstanceOutVO handleUpdateSignupInstance(AuthenticationVO auth, SignupInstanceInVO modifiedSignupInstance) throws Exception {
		SignupInstanceDao signupInstanceDao = this.getSignupInstanceDao();
		SignupInstance originalSignupInstance = checkSignupInstanceId(modifiedSignupInstance.getId(), LockMode.PESSIMISTIC_WRITE);
		checkSignupInstanceInput(modifiedSignupInstance, originalSignupInstance);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		String originalName = originalSignupInstance.getName();
		String originalSettings = originalSignupInstance.getSettings();
		signupInstanceDao.evict(originalSignupInstance);
		SignupInstance signupInstance = signupInstanceDao.signupInstanceInVOToEntity(modifiedSignupInstance);
		if (!originalName.equals(signupInstance.getName())) {
			// the report is the one of the Signup web app with the old name
			signupInstance.setReportedVersion(null);
			signupInstance.setReportTimestamp(null);
			signupInstance.setReportMessage(null);
			signupInstance.setReportedSiteList(null);
			signupInstance.setReporter(null);
		}
		CoreUtil.modifyVersion(originalSignupInstance, signupInstance, now, user);
		signupInstanceDao.update(signupInstance);
		SignupInstanceOutVO result = signupInstanceDao.toSignupInstanceOutVO(signupInstance);
		String comment = SignupSettings.getChangesComment(originalSettings, result.getSettings());
		if (!originalName.equals(result.getName())) {
			comment = originalName + " -> " + result.getName() + (comment.length() > 0 ? "\n" + comment : "");
		}
		logSignupInstance(SystemMessageCodes.SIGNUP_INSTANCE_UPDATED, result.getName(), comment, now, user);
		return result;
	}

	@Override
	protected SignupInstanceOutVO handleDeleteSignupInstance(AuthenticationVO auth, Long signupInstanceId) throws Exception {
		SignupInstanceDao signupInstanceDao = this.getSignupInstanceDao();
		SignupInstance signupInstance = checkSignupInstanceId(signupInstanceId, LockMode.PESSIMISTIC_WRITE);
		SignupInstanceOutVO result = signupInstanceDao.toSignupInstanceOutVO(signupInstance);
		signupInstanceDao.remove(signupInstance);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		logSignupInstance(SystemMessageCodes.SIGNUP_INSTANCE_DELETED, result.getName(), "", now, CoreUtil.getUser());
		return result;
	}

	private SignupInstance checkSignupInstanceId(Long signupInstanceId, LockMode lockMode) throws ServiceException {
		SignupInstance signupInstance = signupInstanceId == null ? null
				: (lockMode != null ? this.getSignupInstanceDao().load(signupInstanceId, lockMode) : this.getSignupInstanceDao().load(signupInstanceId));
		if (signupInstance == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_SIGNUP_INSTANCE_ID, signupInstanceId == null ? null : signupInstanceId.toString());
		}
		return signupInstance;
	}

	/**
	 * The name (Signup's signup_instance_name, by default its host name) must be given and unique; the settings must be a YAML
	 * mapping of settings (see {@link SignupSettings}).
	 */
	private void checkSignupInstanceInput(SignupInstanceInVO in, SignupInstance original) throws Exception {
		String name = in.getName() != null ? in.getName().trim() : null;
		if (CommonUtil.isEmptyString(name) || !SIGNUP_INSTANCE_NAME_REGEXP.matcher(name).matches()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_INSTANCE_NAME_INVALID, in.getName());
		}
		in.setName(name);
		SignupInstance existing = this.getSignupInstanceDao().searchUniqueName(name);
		if (existing != null && (original == null || !existing.getId().equals(original.getId()))) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_INSTANCE_NAME_ALREADY_EXISTS, name);
		}
		if (in.getSettings() != null && in.getSettings().length() > BundleTextRevisions.TEXT_MAX_LENGTH) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNUP_SETTINGS_INVALID, "longer than " + BundleTextRevisions.TEXT_MAX_LENGTH + " characters");
		}
		SignupSettings.check(in.getSettings());
	}

	private void logSignupInstance(String systemMessageCode, String name, String comment, Timestamp now, User user) throws Exception {
		this.getJournalEntryDao().addSystemMessage(user.getDepartment(), now, user, systemMessageCode, new Object[] { name }, new Object[] { comment });
	}

	@Override
	protected Collection<L10nMissingKeyVO> handleGetDepartmentL10nMissingKeys(AuthenticationVO auth, Long departmentId, String locale) throws Exception {
		locale = BundleTextRevisions.checkLocale(locale);
		DepartmentDao departmentDao = this.getDepartmentDao();
		Collection<Department> departments;
		if (departmentId != null) {
			departments = new ArrayList<Department>();
			departments.add(CheckIDUtil.checkDepartmentId(departmentId, departmentDao));
		} else {
			departments = departmentDao.findDepartments(null, null);
		}
		Set<String> ownKeys = L10nUtil.getInputFieldL10nOwnKeys(TextBundle.DEPARTMENT_NAMES, locale);
		ArrayList<L10nMissingKeyVO> result = new ArrayList<L10nMissingKeyVO>();
		Iterator<Department> it = departments.iterator();
		while (it.hasNext()) {
			Department department = it.next();
			if (!ownKeys.contains(department.getNameL10nKey())) {
				result.add(new L10nMissingKeyVO(TextBundle.DEPARTMENT_NAMES, department.getNameL10nKey(), null, null, departmentDao.toDepartmentVO(department)));
			}
		}
		return result;
	}

	@Override
	protected DepartmentAssociationCountsVO handleGetDepartmentAssociationCounts(AuthenticationVO auth, Long departmentId) throws Exception {
		CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		return getAssociationCounts(departmentId);
	}

	@Override
	protected Collection<UserOutVO> handleGetDepartmentUserList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		Collection users = this.getUserDao().findByIdDepartment(null, departmentId, psf);
		this.getUserDao().toUserOutVOCollection(users);
		return users;
	}

	@Override
	protected Collection<StaffOutVO> handleGetDepartmentStaffList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		Collection staff = this.getStaffDao().findByIdDepartment(null, departmentId, psf);
		this.getStaffDao().toStaffOutVOCollection(staff);
		return staff;
	}

	@Override
	protected Collection<InventoryOutVO> handleGetDepartmentInventoryList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		Collection inventory = this.getInventoryDao().findByIdDepartment(null, departmentId, psf);
		this.getInventoryDao().toInventoryOutVOCollection(inventory);
		return inventory;
	}

	@Override
	protected Collection<CourseOutVO> handleGetDepartmentCourseList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		Collection courses = this.getCourseDao().findByIdDepartment(null, departmentId, psf);
		this.getCourseDao().toCourseOutVOCollection(courses);
		return courses;
	}

	@Override
	protected Collection<TrialOutVO> handleGetDepartmentTrialList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		Collection trials = this.getTrialDao().findByIdDepartment(null, departmentId, psf);
		this.getTrialDao().toTrialOutVOCollection(trials);
		return trials;
	}

	@Override
	protected Collection<DepartmentProbandVO> handleGetDepartmentProbandList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		// no names: probands of another department cannot be decrypted
		CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		ArrayList<DepartmentProbandVO> result = new ArrayList<DepartmentProbandVO>();
		Iterator<Proband> it = this.getProbandDao().findByIdDepartment(null, departmentId, psf).iterator();
		while (it.hasNext()) {
			result.add(toDepartmentProbandVO(it.next()));
		}
		return result;
	}

	@Override
	protected Collection<MassMailOutVO> handleGetDepartmentMassMailList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		Collection massMails = this.getMassMailDao().findByIdDepartment(null, departmentId, psf);
		this.getMassMailDao().toMassMailOutVOCollection(massMails);
		return massMails;
	}

	public void setCredentialSecretRefresh(CredentialSecretRefresh credentialSecretRefresh) {
		this.credentialSecretRefresh = credentialSecretRefresh;
	}
}
