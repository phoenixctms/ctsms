// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.executable.migration;

import java.security.PrivateKey;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

import javax.crypto.SecretKey;
import javax.sql.DataSource;

import org.hibernate.LockMode;
import org.hibernate.SessionFactory;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntryDao;
import org.phoenixctms.ctsms.domain.ECRFFieldValueDao;
import org.phoenixctms.ctsms.domain.ECRFStatusEntry;
import org.phoenixctms.ctsms.domain.ECRFStatusEntryDao;
import org.phoenixctms.ctsms.domain.JournalEntry;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.Signature;
import org.phoenixctms.ctsms.domain.SignatureDao;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.enumeration.SignatureModule;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.DepartmentPasswordKey;
import org.phoenixctms.ctsms.security.EcrfSignature;
import org.phoenixctms.ctsms.security.EntitySignature;
import org.phoenixctms.ctsms.security.SignatureVerification;
import org.phoenixctms.ctsms.security.TrialSignature;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DBToolOptions;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/**
 * Recreates the signatures of former modules, which are made of the encrypted values themselves: as long as there is one,
 * the values cannot be stored again (see {@link EncryptedValueUpgrader}).
 * <p>
 * An eCRF signature is replaced in its row by one of the current module, with the signee and the time it had, made with
 * the new key of the signee. Each form is a transaction of its own with an entry in the journal of the trial and of the
 * subject, so a run that is stopped goes on where it was, and a second run changes nothing. An earlier signature of a form
 * is made of the values up to its time. A form whose values or issues were modified after its current signature is
 * left and listed: signing the values of now would hide the change. The signatures of trials are removed.
 */
public class SignatureUpgrader {

	/**
	 * The keys of the departments whose password is at hand, by department id.
	 */
	static final class DepartmentKeys {

		final Map<Long, SecretKey> departmentKeys;
		final Map<Long, DepartmentPasswordKey> passwordKeys;

		DepartmentKeys(Map<Long, SecretKey> departmentKeys, Map<Long, DepartmentPasswordKey> passwordKeys) {
			this.departmentKeys = departmentKeys;
			this.passwordKeys = passwordKeys;
		}
	}

	private static final class Result {

		private final AtomicLong forms = new AtomicLong();
		private final AtomicLong recreated = new AtomicLong();
		private final AtomicLong removed = new AtomicLong();
		private final AtomicLong current = new AtomicLong();
		private final AtomicLong currentValid = new AtomicLong();
		private final List<Long> otherSites = Collections.synchronizedList(new ArrayList<Long>());
		private final List<String> changed = Collections.synchronizedList(new ArrayList<String>());
		private final List<String> failed = Collections.synchronizedList(new ArrayList<String>());
		private final List<String> notValid = Collections.synchronizedList(new ArrayList<String>());
	}

	private interface FormTask {

		void process(Long ecrfStatusEntryId, Result result) throws Exception;
	}

	/**
	 * A signature cannot be recreated as long as this is not solved.
	 */
	private static final class NotRecreatableException extends Exception {

		private static final long serialVersionUID = 1L;
		private final boolean keyMissing;

		private NotRecreatableException(String message, boolean keyMissing) {
			super(message);
			this.keyMissing = keyMissing;
		}
	}

	@Autowired
	private ECRFStatusEntryDao eCRFStatusEntryDao; // varnames must match bean ids in applicationContext.xml
	@Autowired
	private ECRFFieldValueDao eCRFFieldValueDao;
	@Autowired
	private ECRFFieldStatusEntryDao eCRFFieldStatusEntryDao;
	@Autowired
	private SignatureDao signatureDao;
	@Autowired
	private TrialDao trialDao;
	@Autowired
	private JournalEntryDao journalEntryDao;
	@Autowired
	private SessionFactory sessionFactory;
	@Autowired
	private DataSource dataSource;
	@Autowired
	private PlatformTransactionManager transactionManager;
	private JobOutput jobOutput;

	public SignatureUpgrader() {
	}

	/**
	 * @param readOnly always rolled back
	 */
	private <T> T inTransaction(boolean readOnly, Callable<T> work) throws Exception {
		TransactionStatus transaction = transactionManager.getTransaction(new DefaultTransactionDefinition());
		T result;
		try {
			result = work.call();
		} catch (Throwable t) {
			transactionManager.rollback(transaction);
			if (t instanceof Exception) {
				throw (Exception) t;
			}
			throw (Error) t;
		}
		if (readOnly) {
			transactionManager.rollback(transaction);
		} else {
			transactionManager.commit(transaction);
		}
		return result;
	}

	private static String getModules(boolean ecrf, boolean formerOnly) {
		StringBuilder result = new StringBuilder();
		SignatureModule[] modules = SignatureModule.values();
		for (int i = 0; i < modules.length; i++) {
			if ((ecrf ? EcrfSignature.isEcrfSignature(modules[i]) : TrialSignature.isTrialSignature(modules[i])) && (!formerOnly || isFormer(modules[i]))) {
				result.append(result.length() > 0 ? ", '" : "'").append(modules[i].name()).append("'");
			}
		}
		return result.toString();
	}

	private static boolean isFormer(SignatureModule module) {
		return !EcrfSignature.MODULE.equals(module) && !TrialSignature.MODULE.equals(module);
	}

	private ArrayList<Long> getIds(String sql) throws SQLException {
		ArrayList<Long> result = new ArrayList<Long>();
		try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement(); ResultSet rows = statement.executeQuery(sql)) {
			while (rows.next()) {
				result.add(rows.getLong(1));
			}
		}
		return result;
	}

	private static String getLabel(ECRFStatusEntry form) {
		return "eCRF " + form.getEcrf().getName() + (form.getVisit() != null ? "@" + form.getVisit().getToken() : "")
				+ (form.getRepeatIndex() != null ? "[" + form.getRepeatIndex() + "]" : "") + ", subject " + form.getListEntry().getProband().getId();
	}

	private static String getOutputLabel(ECRFStatusEntry form) {
		return "trial " + form.getListEntry().getTrial().getName() + ", " + getLabel(form) + " (form id " + form.getId() + ")";
	}

	private static List<Signature> getSignatures(ECRFStatusEntry form) {
		ArrayList<Signature> result = new ArrayList<Signature>(form.getSignatures());
		Collections.sort(result, Comparator.comparing(Signature::getId));
		return result;
	}

	private static SecretKey getSubjectKey(Proband proband, DepartmentKeys keys) {
		return EcrfSignature.isSubjectKeyRequired(proband) ? keys.departmentKeys.get(proband.getDepartment().getId()) : null;
	}

	private SignatureVerification verify(Signature signature, SecretKey subjectKey, Timestamp to) throws Exception {
		return EcrfSignature.verify(signature, subjectKey, to, null, eCRFFieldValueDao, eCRFFieldStatusEntryDao);
	}

	/**
	 * What the signature was before it is replaced, for the journal.
	 */
	private String getSummary(Signature signature) throws Exception {
		Proband proband = signature.getEcrfStatusEntry().getListEntry().getProband();
		String code;
		String defaultMessage;
		if (verify(signature, null, null).isValid()) {
			code = MessageCodes.SIGNATURE_SUMMARY_VALID;
			defaultMessage = DefaultMessages.SIGNATURE_SUMMARY_VALID;
		} else if (verify(signature, null, signature.getTimestamp()).isValid()) {
			code = MessageCodes.SIGNATURE_SUMMARY_VALID_AT_ITS_TIME;
			defaultMessage = DefaultMessages.SIGNATURE_SUMMARY_VALID_AT_ITS_TIME;
		} else if (proband.getModifiedTimestamp().compareTo(signature.getTimestamp()) > 0) {
			code = MessageCodes.SIGNATURE_SUMMARY_NOT_VALID_SUBJECT_SAVED;
			defaultMessage = DefaultMessages.SIGNATURE_SUMMARY_NOT_VALID_SUBJECT_SAVED;
		} else {
			code = MessageCodes.SIGNATURE_SUMMARY_NOT_VALID;
			defaultMessage = DefaultMessages.SIGNATURE_SUMMARY_NOT_VALID;
		}
		return EntitySignature.getSummary(signature, Locales.JOURNAL, code, defaultMessage);
	}

	/**
	 * Fails if the signature cannot be made again.
	 */
	private static void checkRecreatable(Signature signature, DepartmentKeys keys, boolean newKeyPair) throws NotRecreatableException {
		User signee = signature.getSignee();
		if (!keys.passwordKeys.containsKey(signee.getDepartment().getId())) {
			throw new NotRecreatableException("no password of site " + signee.getDepartment().getNameL10nKey() + " of the signee " + signee.getName(), true);
		}
		Proband proband = signature.getEcrfStatusEntry().getListEntry().getProband();
		// for the digest of the subject and for its journal
		if (!keys.departmentKeys.containsKey(proband.getDepartment().getId())) {
			throw new NotRecreatableException("no password of site " + proband.getDepartment().getNameL10nKey() + " of the subject " + proband.getId(), true);
		}
		if (signee.getKeyPair() != null && signee.getKeyPair().getEncryptedPrivateKey() != null && !CryptoUtil.isLegacy(signee.getKeyPair())) {
			throw new NotRecreatableException("only the password of the signee " + signee.getName() + " opens the private key (the user logged in before this task)", false);
		}
		if (newKeyPair && (signee.getKeyPair() == null || CryptoUtil.isOutdated(signee.getKeyPair()))) {
			throw new NotRecreatableException("no new key pair of the signee " + signee.getName(), false);
		}
	}

	private static PrivateKey getPrivateKey(User signee, DepartmentKeys keys, Map<Long, PrivateKey> privateKeys) throws Exception {
		PrivateKey result = privateKeys.get(signee.getId());
		if (result == null) {
			result = CryptoUtil.getPrivateKey(CryptoUtil.decryptPrivateKey(signee.getKeyPair(), keys.passwordKeys.get(signee.getDepartment().getId())));
			privateKeys.put(signee.getId(), result);
		}
		return result;
	}

	private void upgradeForm(Long id, DepartmentKeys keys, boolean removeChanged, Map<Long, PrivateKey> privateKeys, Result result) throws Exception {
		ArrayList<String> changed = new ArrayList<String>();
		long[] counts = inTransaction(false, () -> {
			ECRFStatusEntry form = eCRFStatusEntryDao.load(id, LockMode.PESSIMISTIC_WRITE);
			List<Signature> signatures = getSignatures(form);
			Proband proband = form.getListEntry().getProband();
			Signature current = signatures.get(signatures.size() - 1);
			boolean remove = false;
			if (isFormer(current.getModule()) && EcrfSignature.isModifiedAfter(form, current.getTimestamp(), eCRFFieldValueDao, eCRFFieldStatusEntryDao)) {
				changed.add(getOutputLabel(form) + ", signed " + current.getTimestamp() + " by " + current.getSignee().getName());
				if (!removeChanged) {
					return new long[] { 0l, 0l };
				}
				remove = true;
			}
			SecretKey subjectKey = getSubjectKey(proband, keys);
			StringBuilder summary = new StringBuilder();
			ArrayList<Signature> processed = new ArrayList<Signature>();
			Iterator<Signature> it = signatures.iterator();
			while (it.hasNext()) {
				Signature signature = it.next();
				if (!isFormer(signature.getModule())) {
					if (!remove) {
						continue;
					}
				} else {
					summary.append(summary.length() > 0 ? "\n" : "").append(getSummary(signature));
				}
				processed.add(signature);
			}
			it = processed.iterator();
			while (it.hasNext()) {
				Signature signature = it.next();
				if (remove) {
					form.removeSignatures(signature);
					signature.setEcrfStatusEntry(null);
					signatureDao.remove(signature);
				} else {
					checkRecreatable(signature, keys, true);
					EcrfSignature.sign(signature, getPrivateKey(signature.getSignee(), keys, privateKeys), subjectKey, signature.getTimestamp(), eCRFFieldValueDao,
							eCRFFieldStatusEntryDao);
					signatureDao.update(signature);
				}
			}
			addJournalEntries(form, current.getSignee(), summary.toString(), remove ? SystemMessageCodes.ECRF_SIGNATURES_REMOVED : SystemMessageCodes.ECRF_SIGNATURES_RECREATED, keys);
			sessionFactory.getCurrentSession().flush();
			if (!remove) {
				it = processed.iterator();
				while (it.hasNext()) {
					Signature updated = it.next();
					// as it is in the database
					sessionFactory.getCurrentSession().evict(updated);
					Signature signature = signatureDao.load(updated.getId());
					SignatureVerification verification = verify(signature, subjectKey, updated == current ? null : signature.getTimestamp());
					if (!verification.isValid()) {
						throw new NotRecreatableException("signature id " + signature.getId() + " is " + verification + " after it was made again", false);
					}
				}
			}
			return new long[] { remove ? 0l : processed.size(), remove ? processed.size() : 0l };
		});
		// after the commit
		result.recreated.addAndGet(counts[0]);
		result.removed.addAndGet(counts[1]);
		result.changed.addAll(changed);
	}

	/**
	 * The journals of trials and subjects are encrypted.
	 */
	private static void setJournalKey(SecretKey departmentKey) throws Exception {
		CoreUtil.getUserContext().setDepartmentKey(departmentKey);
	}

	private static SecretKey getTrialJournalKey(Trial trial, User signee, DepartmentKeys keys) throws NotRecreatableException {
		SecretKey departmentKey = keys.departmentKeys.get(trial.getDepartment().getId());
		if (departmentKey == null) {
			// the entries of a user are encrypted for the site of the user
			departmentKey = keys.departmentKeys.get(signee.getDepartment().getId());
		}
		if (departmentKey == null) {
			throw new NotRecreatableException("no password of site " + trial.getDepartment().getNameL10nKey() + " or " + signee.getDepartment().getNameL10nKey()
					+ " for the journal of the trial " + trial.getName(), true);
		}
		return departmentKey;
	}

	private void addTrialJournalEntry(Trial trial, User signee, String systemMessageCode, String title, String comment, DepartmentKeys keys) throws Exception {
		setJournalKey(getTrialJournalKey(trial, signee, keys));
		checkAdded(journalEntryDao.addSystemMessage(trial, new Timestamp(System.currentTimeMillis()), null, systemMessageCode, new Object[] { title }, new Object[] { comment }));
	}

	private static void checkAdded(JournalEntry journalEntry) {
		if (journalEntry == null) {
			throw new IllegalStateException("no journal entry");
		}
	}

	private void addJournalEntries(ECRFStatusEntry form, User signee, String summary, String systemMessageCode, DepartmentKeys keys) throws Exception {
		Trial trial = form.getListEntry().getTrial();
		addTrialJournalEntry(trial, signee, systemMessageCode, getLabel(form), summary, keys);
		Proband proband = form.getListEntry().getProband();
		SecretKey departmentKey = keys.departmentKeys.get(proband.getDepartment().getId());
		if (departmentKey == null) {
			throw new NotRecreatableException("no password of site " + proband.getDepartment().getNameL10nKey() + " for the journal of the subject " + proband.getId(), true);
		}
		setJournalKey(departmentKey);
		checkAdded(journalEntryDao.addSystemMessage(proband, new Timestamp(System.currentTimeMillis()), null, systemMessageCode,
				new Object[] { "trial " + trial.getName() + ", " + getLabel(form) }, new Object[] { summary }));
	}

	private void verifyForm(Long id, DepartmentKeys keys, Result result) throws Exception {
		inTransaction(true, () -> {
			ECRFStatusEntry form = eCRFStatusEntryDao.load(id);
			List<Signature> signatures = getSignatures(form);
			Signature current = signatures.get(signatures.size() - 1);
			result.current.incrementAndGet();
			boolean changed = isFormer(current.getModule()) && EcrfSignature.isModifiedAfter(form, current.getTimestamp(), eCRFFieldValueDao, eCRFFieldStatusEntryDao);
			if (changed) {
				result.changed.add(getOutputLabel(form) + ", signed " + current.getTimestamp() + " by " + current.getSignee().getName());
			}
			SignatureVerification verification = verify(current, getSubjectKey(form.getListEntry().getProband(), keys), null);
			if (verification.isValid()) {
				result.currentValid.incrementAndGet();
			} else {
				boolean subjectSaved = isFormer(current.getModule()) && form.getListEntry().getProband().getModifiedTimestamp().compareTo(current.getTimestamp()) > 0;
				result.notValid.add(getOutputLabel(form) + ", " + current.getModule() + ": " + verification + (changed ? ", values or issues modified after it" : "")
						+ (subjectSaved ? ", subject saved after it" : ""));
			}
			if (!changed) {
				Iterator<Signature> it = signatures.iterator();
				while (it.hasNext()) {
					Signature signature = it.next();
					if (isFormer(signature.getModule())) {
						try {
							checkRecreatable(signature, keys, false);
						} catch (NotRecreatableException e) {
							result.failed.add(getOutputLabel(form) + ": " + e.getMessage());
							break;
						}
					}
				}
			}
			return null;
		});
	}

	private void processForms(List<Long> ids, FormTask task, boolean singleDepartment, Result result, ExecutorService executor) throws Exception {
		ArrayList<Future<?>> futures = new ArrayList<Future<?>>(ids.size());
		Iterator<Long> idsIt = ids.iterator();
		while (idsIt.hasNext()) {
			Long id = idsIt.next();
			futures.add(executor.submit(() -> {
				JobOutput.setLinePrefixThreadNumber(JobOutput.getCurrentThreadNumber());
				CoreUtil.clearUserContext();
				try {
					task.process(id, result);
					result.forms.incrementAndGet();
				} catch (NotRecreatableException e) {
					if (e.keyMissing && singleDepartment) {
						// those of the other sites are not up to this run
						result.otherSites.add(id);
					} else {
						result.failed.add("form id " + id + ": " + e.getMessage());
					}
				} catch (Exception e) {
					// rolled back: the signatures of the form stay as they were, the others go on
					result.failed.add("form id " + id + ": " + JobOutput.getErrorText(e));
				} finally {
					CoreUtil.clearUserContext();
					JobOutput.clearLinePrefixThreadNumber();
				}
			}));
		}
		Iterator<Future<?>> futuresIt = futures.iterator();
		while (futuresIt.hasNext()) {
			try {
				futuresIt.next().get();
			} catch (ExecutionException e) {
				if (e.getCause() instanceof Error) {
					throw (Error) e.getCause();
				}
				throw (Exception) e.getCause();
			}
		}
	}

	private void printList(String title, List<String> lines) {
		if (!lines.isEmpty()) {
			jobOutput.println(title + ": " + lines.size());
			ArrayList<String> sorted = new ArrayList<String>(lines);
			Collections.sort(sorted);
			Iterator<String> it = sorted.iterator();
			while (it.hasNext()) {
				jobOutput.println("  " + it.next());
			}
		}
	}

	private void printChanged(Result result, boolean removed) {
		printList("forms with values or issues modified after the current signature" + (removed ? ", their signatures are removed" : ", their signatures are left as they are (-"
				+ DBToolOptions.REMOVE_CHANGED_SIGNATURES_OPT + " removes them)"), result.changed);
	}

	/**
	 * @param departmentId  the only department of the run, null if it runs for all
	 * @param removeChanged removes all signatures of the forms with values or issues modified after the current signature
	 * @param leftSigneeIds gets the users with signatures a run for another site has to recreate: their private keys are needed
	 *                      for that
	 * @return the number of signatures recreated or removed
	 * @throws IllegalStateException if one could not be recreated, after the others are done
	 */
	long upgrade(DepartmentKeys keys, Long departmentId, boolean removeChanged, Set<Long> leftSigneeIds, ExecutorService executor) throws Exception {
		Result result = new Result();
		ConcurrentHashMap<Long, PrivateKey> privateKeys = new ConcurrentHashMap<Long, PrivateKey>();
		processForms(getIds("select distinct ecrf_status_entry_fk from signature where module in (" + getModules(true, true) + ") order by 1"),
				(id, formResult) -> upgradeForm(id, keys, removeChanged, privateKeys, formResult), departmentId != null, result, executor);
		removeTrialSignatures(keys, departmentId, result);
		long keyPairs = removeUnusedKeyPairs();
		jobOutput.println("signatures: " + result.recreated.get() + " recreated, " + result.removed.get() + " removed; " + keyPairs + " key pairs without signatures deleted");
		if (!result.otherSites.isEmpty()) {
			jobOutput.println("forms signed by users or with subjects of other sites, left as they are: " + result.otherSites.size());
			Iterator<Long> it = result.otherSites.iterator();
			while (it.hasNext()) {
				leftSigneeIds.addAll(getIds("select distinct signee_fk from signature where ecrf_status_entry_fk = " + it.next() + " and module in (" + getModules(true, true) + ")"));
			}
		}
		printChanged(result, removeChanged);
		printList("NOT recreated", result.failed);
		if (!result.failed.isEmpty()) {
			throw new IllegalStateException("signatures of " + result.failed.size() + " forms or trials could not be recreated or removed, the encrypted values are not stored again."
					+ " Start the task again when the cause is fixed");
		}
		return result.recreated.get() + result.removed.get();
	}

	private void removeTrialSignatures(DepartmentKeys keys, Long departmentId, Result result) throws Exception {
		Iterator<Long> it = getIds("select distinct trial.id from signature join trial on trial.id = signature.trial_fk where module in (" + getModules(false, true) + ")"
				+ (departmentId != null ? " and trial.department_fk = " + departmentId : "") + " order by 1").iterator();
		while (it.hasNext()) {
			Long id = it.next();
			try {
				result.removed.addAndGet(inTransaction(false, () -> {
					Trial trial = trialDao.load(id, LockMode.PESSIMISTIC_WRITE);
					ArrayList<Signature> signatures = new ArrayList<Signature>(trial.getSignatures());
					Collections.sort(signatures, Comparator.comparing(Signature::getId));
					long removed = 0l;
					Iterator<Signature> signaturesIt = signatures.iterator();
					while (signaturesIt.hasNext()) {
						Signature signature = signaturesIt.next();
						if (!isFormer(signature.getModule())) {
							continue;
						}
						boolean valid = isTrialSignatureValid(signature);
						addTrialJournalEntry(trial, signature.getSignee(), SystemMessageCodes.TRIAL_SIGNATURE_REMOVED, trial.getName(),
								EntitySignature.getSummary(signature, Locales.JOURNAL, valid ? MessageCodes.SIGNATURE_SUMMARY_VALID : MessageCodes.SIGNATURE_SUMMARY_NOT_VALID,
										valid ? DefaultMessages.SIGNATURE_SUMMARY_VALID : DefaultMessages.SIGNATURE_SUMMARY_NOT_VALID),
								keys);
						trial.removeSignatures(signature);
						signature.setTrial(null);
						signatureDao.remove(signature);
						removed++;
					}
					return removed;
				}));
			} catch (Exception e) {
				result.failed.add("trial id " + id + ": " + (e instanceof NotRecreatableException ? e.getMessage() : JobOutput.getErrorText(e)));
			} finally {
				CoreUtil.clearUserContext();
			}
		}
	}

	private void checkTrialSignaturesRemovable(DepartmentKeys keys, boolean singleDepartment, Result result) throws Exception {
		Iterator<Long> it = getIds("select id from signature where module in (" + getModules(false, true) + ") order by 1").iterator();
		while (it.hasNext()) {
			Long id = it.next();
			inTransaction(true, () -> {
				Signature signature = signatureDao.load(id);
				if (singleDepartment && !keys.departmentKeys.containsKey(signature.getTrial().getDepartment().getId())) {
					// not up to a run for this site
					return null;
				}
				try {
					getTrialJournalKey(signature.getTrial(), signature.getSignee(), keys);
				} catch (NotRecreatableException e) {
					result.failed.add("trial id " + signature.getTrial().getId() + ": " + e.getMessage());
				}
				return null;
			});
		}
	}

	private static boolean isTrialSignatureValid(Signature signature) {
		try {
			return TrialSignature.verify(signature, null).isValid();
		} catch (Exception e) {
			// a former module cannot always read the trial
			return false;
		}
	}

	/**
	 * An earlier key pair has no private key: it only verifies the signatures made with it.
	 */
	private long removeUnusedKeyPairs() throws SQLException {
		try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
			connection.setAutoCommit(true);
			return statement.executeUpdate("delete from key_pair where encrypted_private_key is null and not exists (select 1 from users where users.key_pair_fk = key_pair.id)"
					+ " and not exists (select 1 from signature where signature.key_pair_fk = key_pair.id)");
		}
	}

	/**
	 * Verifies the current signature of every form and trial and prints the lists of {@link #upgrade}, without changing
	 * anything.
	 *
	 * @return the number of current signatures that are not valid
	 */
	long verify(DepartmentKeys keys, boolean singleDepartment, ExecutorService executor) throws Exception {
		Result result = new Result();
		processForms(getIds("select distinct ecrf_status_entry_fk from signature where module in (" + getModules(true, false) + ") order by 1"),
				(id, formResult) -> verifyForm(id, keys, formResult), singleDepartment, result, executor);
		jobOutput.println("current eCRF signatures: " + result.current.get() + ", valid: " + result.currentValid.get());
		printList("current eCRF signatures that are not valid", result.notValid);
		printChanged(result, false);
		checkTrialSignaturesRemovable(keys, singleDepartment, result);
		printList("cannot be recreated or removed", result.failed);
		long trials = 0l;
		ArrayList<String> trialsNotValid = new ArrayList<String>();
		Iterator<Long> it = getIds("select max(id) from signature where module in (" + getModules(false, false) + ") group by trial_fk order by 1").iterator();
		while (it.hasNext()) {
			Long id = it.next();
			trials++;
			String notValid = inTransaction(true, () -> {
				Signature signature = signatureDao.load(id);
				String label = "trial " + signature.getTrial().getName() + ", " + signature.getModule() + ": ";
				if (isFormer(signature.getModule())) {
					return isTrialSignatureValid(signature) ? null : label + "not valid";
				}
				SignatureVerification verification = TrialSignature.verify(signature, null);
				return verification.isValid() ? null : label + verification;
			});
			if (notValid != null) {
				trialsNotValid.add(notValid);
			}
		}
		jobOutput.println("current trial signatures: " + trials + ", valid: " + (trials - trialsNotValid.size()));
		printList("current trial signatures that are not valid", trialsNotValid);
		return result.notValid.size() + trialsNotValid.size();
	}

	void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
