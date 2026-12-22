package org.phoenixctms.ctsms.security;

import java.io.Serializable;
import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.domain.ECRF;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntry;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntryDao;
import org.phoenixctms.ctsms.domain.ECRFFieldValue;
import org.phoenixctms.ctsms.domain.ECRFFieldValueDao;
import org.phoenixctms.ctsms.domain.ECRFStatusEntry;
import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValue;
import org.phoenixctms.ctsms.domain.InputFieldValue;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.Signature;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.enumeration.SignatureModule;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;

public class EcrfSignature extends EntitySignature {

	static class EcrfFieldValues implements Serializable {

		private ECRF ecrf;
		private Proband proband;
		private Collection<ECRFFieldValue> values;
		private Collection<ECRFFieldStatusEntry> statusEntries;

		public EcrfFieldValues(ECRF ecrf, Proband proband, Collection<ECRFFieldValue> values, Collection<ECRFFieldStatusEntry> statusEntries) {
			this.ecrf = ecrf;
			this.proband = proband;
			this.values = values;
			this.statusEntries = statusEntries;
		}

		public ECRF getEcrf() {
			return ecrf;
		}

		public Proband getProband() {
			return proband;
		}

		public Collection<ECRFFieldStatusEntry> getStatusEntries() {
			return statusEntries;
		}

		public Collection<ECRFFieldValue> getValues() {
			return values;
		}
	}

	// the signed fields are fixed per signature module: a change of the fields below needs a new module literal
	// (the field names and values of every field value are signed, also empty ones), signatures are verified with the fields of their module.
	// ECRF_SIGNATURE: the time value of a field is not signed
	// ECRF_SIGNATURE_V2: with the time value
	// ECRF_SIGNATURE_V3: with the unit of the value, and the float value is signed as double instead of float
	// ECRF_SIGNATURE_V4: digests of the same fields (users by their id), with the eCRF field of each value and issue; the name and
	// the date of birth of the subject instead of their encrypted values, see SignedSubject. The fields are listed in getContent.
	// The classes and maps below are those of the former modules: they only verify.
	public final static SignatureModule MODULE = SignatureModule.ECRF_SIGNATURE_V4;

	public static class V2 extends EcrfSignature {

		@Override
		protected Serializable toSignedValue(Serializable value) {
			return toFloatValue(super.toSignedValue(value));
		}

		@Override
		protected boolean isFieldOmitted(Class graph, String field) {
			return super.isFieldOmitted(graph, field) || fieldMapContains(V2_OMITTED_FIELDS_MAP, graph, field);
		}
	}

	public static class V1 extends V2 {

		@Override
		protected boolean isFieldOmitted(Class graph, String field) {
			return super.isFieldOmitted(graph, field) || fieldMapContains(V1_OMITTED_FIELDS_MAP, graph, field);
		}
	}

	private final static HashMap<Class, HashSet<String>> V1_OMITTED_FIELDS_MAP = new HashMap<Class, HashSet<String>>();
	static {
		addFieldToMap(V1_OMITTED_FIELDS_MAP, InputFieldValue.class, "timeValue");
	}
	private final static HashMap<Class, HashSet<String>> V2_OMITTED_FIELDS_MAP = new HashMap<Class, HashSet<String>>();
	static {
		addFieldToMap(V2_OMITTED_FIELDS_MAP, InputFieldValue.class, "unit");
	}
	private final static HashMap<Class, HashSet<String>> FIELDS_WHITELIST_MAP = new HashMap<Class, HashSet<String>>();
	static {
		addFieldToMap(FIELDS_WHITELIST_MAP, EcrfFieldValues.class, "values");
		addFieldToMap(FIELDS_WHITELIST_MAP, EcrfFieldValues.class, "statusEntries");
		addFieldToMap(FIELDS_WHITELIST_MAP, EcrfFieldValues.class, "proband");
		addFieldToMap(FIELDS_WHITELIST_MAP, EcrfFieldValues.class, "ecrf");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRF.class, "title");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldValue.class, "index");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldValue.class, "value");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldValue.class, "modifiedTimestamp");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldValue.class, "version");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldValue.class, "modifiedUser");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldValue.class, "reasonForChange");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldValue.class, "changeComment");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "stringValue");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "booleanValue");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "longValue");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "floatValue");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "unit");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "dateValue");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "timestampValue");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "timeValue");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "inkValue");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldValue.class, "selectionValues");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldSelectionSetValue.class, "value");
		addFieldToMap(FIELDS_WHITELIST_MAP, InputFieldSelectionSetValue.class, "nameL10nKey");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldStatusEntry.class, "index");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldStatusEntry.class, "modifiedTimestamp");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldStatusEntry.class, "version");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldStatusEntry.class, "modifiedUser");
		addFieldToMap(FIELDS_WHITELIST_MAP, ECRFFieldStatusEntry.class, "comment");
	}

	// the values and field status of one entry; the repeat index itself is not signed (as the visit), so earlier signatures stay valid
	private static EcrfFieldValues getEntity(ECRFStatusEntry statusEntry, Date to, ECRFFieldValueDao ecrfFieldValueDao, ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) {
		Collection<ECRFFieldValue> values = ecrfFieldValueDao.findByListEntryEcrfVisit(statusEntry.getListEntry().getId(), statusEntry.getEcrf().getId(),
				statusEntry.getVisit() != null ? statusEntry.getVisit().getId() : null, statusEntry.getRepeatIndex(), true, null);
		Collection<ECRFFieldStatusEntry> statusEntries = ecrfFieldStatusEntryDao.findByListEntryEcrfVisit(statusEntry.getListEntry().getId(), statusEntry.getEcrf().getId(),
				statusEntry.getVisit() != null ? statusEntry.getVisit().getId() : null, statusEntry.getRepeatIndex(), true, null);
		if (to != null) {
			values = new ArrayList<ECRFFieldValue>(values);
			values.removeIf(value -> value.getModifiedTimestamp().compareTo(to) > 0);
			statusEntries = new ArrayList<ECRFFieldStatusEntry>(statusEntries);
			statusEntries.removeIf(entry -> entry.getModifiedTimestamp().compareTo(to) > 0);
		}
		return new EcrfFieldValues(statusEntry.getEcrf(), statusEntry.getListEntry().getProband(), values, statusEntries);
	}

	/**
	 * The digest of the values and issues of a form.
	 */
	static byte[] getContentDigest(EcrfFieldValues form, StringBuilder comment) throws Exception {
		SignedContent content = createContent(comment);
		content.number("ecrf.id", form.getEcrf().getId()).text("ecrf.title", form.getEcrf().getTitle());
		if (comment != null) {
			// the subject has a digest of its own
			comment.append(Settings.getString(SettingCodes.SIGNATURE_COMMENT_LINE_SEPARATOR, Bundle.SETTINGS, DefaultSettings.SIGNATURE_COMMENT_LINE_SEPARATOR)).append("proband.id")
					.append(Settings.getString(SettingCodes.SIGNATURE_COMMENT_KEY_VALUE_SEPARATOR, Bundle.SETTINGS, DefaultSettings.SIGNATURE_COMMENT_KEY_VALUE_SEPARATOR))
					.append(form.getProband().getId());
		}
		content.ids("values", SignedContent.getIds(form.getValues(), ECRFFieldValue::getId));
		Iterator<ECRFFieldValue> valuesIt = SignedContent.sort(form.getValues(), ECRFFieldValue::getId).iterator();
		while (valuesIt.hasNext()) {
			ECRFFieldValue value = valuesIt.next();
			String prefix = "values[" + value.getId() + "].";
			content.number(prefix + "ecrfField.id", value.getEcrfField().getId()).number(prefix + "index", value.getIndex());
			addFieldValue(content, prefix + "value.", value.getValue());
			content.timestamp(prefix + "modifiedTimestamp", value.getModifiedTimestamp()).number(prefix + "version", value.getVersion())
					.number(prefix + "modifiedUser.id", value.getModifiedUser() != null ? value.getModifiedUser().getId() : null)
					.text(prefix + "reasonForChange", value.getReasonForChange()).text(prefix + "changeComment", value.getChangeComment());
		}
		content.ids("statusEntries", SignedContent.getIds(form.getStatusEntries(), ECRFFieldStatusEntry::getId));
		Iterator<ECRFFieldStatusEntry> statusEntriesIt = SignedContent.sort(form.getStatusEntries(), ECRFFieldStatusEntry::getId).iterator();
		while (statusEntriesIt.hasNext()) {
			ECRFFieldStatusEntry entry = statusEntriesIt.next();
			String prefix = "statusEntries[" + entry.getId() + "].";
			content.number(prefix + "ecrfField.id", entry.getEcrfField().getId()).number(prefix + "index", entry.getIndex()).text(prefix + "comment", entry.getComment())
					.timestamp(prefix + "modifiedTimestamp", entry.getModifiedTimestamp()).number(prefix + "version", entry.getVersion())
					.number(prefix + "modifiedUser.id", entry.getModifiedUser() != null ? entry.getModifiedUser().getId() : null);
		}
		return content.getDigest();
	}

	private static Class getSignatureClass(SignatureModule module) {
		switch (module) {
			case ECRF_SIGNATURE:
				return V1.class;
			case ECRF_SIGNATURE_V2:
				return V2.class;
			case ECRF_SIGNATURE_V3:
				return EcrfSignature.class;
			default:
				throw new IllegalArgumentException("no eCRF signature: " + module);
		}
	}

	public static boolean isEcrfSignature(SignatureModule module) {
		return SignatureModule.ECRF_SIGNATURE.equals(module) || SignatureModule.ECRF_SIGNATURE_V2.equals(module) || SignatureModule.ECRF_SIGNATURE_V3.equals(module)
				|| SignatureModule.ECRF_SIGNATURE_V4.equals(module);
	}

	/**
	 * The key of the subject's site, null for a user of another site.
	 */
	private static SecretKey getSubjectKey(Proband proband) {
		User user = CoreUtil.getUser();
		if (user == null || !SignedSubject.isEncrypted(proband) || !proband.getDepartment().getId().equals(user.getDepartment().getId())) {
			return null;
		}
		try {
			return CoreUtil.getUserContext().getDepartmentKey();
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * Signs for the current user: sets everything but the record, the signee and the time.
	 */
	public static void sign(Signature signature, ECRFFieldValueDao ecrfFieldValueDao, ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) throws Exception {
		Proband proband = signature.getEcrfStatusEntry().getListEntry().getProband();
		SecretKey subjectKey = getSubjectKey(proband);
		if (subjectKey == null && SignedSubject.isEncrypted(proband)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CANNOT_SIGN_PROBAND_OF_OTHER_DEPARTMENT, Long.toString(proband.getId()),
					L10nUtil.getDepartmentName(Locales.USER, proband.getDepartment().getNameL10nKey()));
		}
		sign(signature, CoreUtil.getUserContext().getPrivateKey(), subjectKey, null, ecrfFieldValueDao, ecrfFieldStatusEntryDao);
	}

	/**
	 * @param privateKey of the signee's current key pair
	 * @param subjectKey the key of the subject's site, null if the subject is not signed with encrypted values
	 * @param to         only the values and issues up to this time, null for all
	 */
	public static void sign(Signature signature, PrivateKey privateKey, SecretKey subjectKey, Date to, ECRFFieldValueDao ecrfFieldValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) throws Exception {
		signature.setModule(MODULE);
		signature.setContentDigest(getContentDigest(getEntity(signature.getEcrfStatusEntry(), to, ecrfFieldValueDao, ecrfFieldStatusEntryDao), null));
		SignedSubject.sign(signature, signature.getEcrfStatusEntry().getListEntry().getProband(), subjectKey);
		signDigests(signature, privateKey);
	}

	/**
	 * Verifies for the current user.
	 */
	public static SignatureVerification verify(Signature signature, StringBuilder comment, ECRFFieldValueDao ecrfFieldValueDao, ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao)
			throws Exception {
		return verify(signature, getSubjectKey(signature.getEcrfStatusEntry().getListEntry().getProband()), null, comment, ecrfFieldValueDao, ecrfFieldStatusEntryDao);
	}

	/**
	 * @param subjectKey the key of the subject's site, null if it is not at hand
	 * @param to         with the values and issues up to this time, null for all
	 */
	public static SignatureVerification verify(Signature signature, SecretKey subjectKey, Date to, StringBuilder comment, ECRFFieldValueDao ecrfFieldValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) throws Exception {
		EcrfFieldValues form = getEntity(signature.getEcrfStatusEntry(), to, ecrfFieldValueDao, ecrfFieldStatusEntryDao);
		if (MODULE.equals(signature.getModule())) {
			Boolean subjectChanged = SignedSubject.isChanged(signature, form.getProband(), subjectKey);
			return new SignatureVerification(isAuthentic(signature), !Arrays.equals(getContentDigest(form, comment), signature.getContentDigest()), subjectChanged,
					subjectChanged != null);
		}
		return new SignatureVerification(verify(getSignatureClass(signature.getModule()), signature, form,
				Settings.getInt(SettingCodes.ECRF_SIGNATURE_ENTITY_DEPTH, Bundle.SETTINGS, DefaultSettings.ECRF_SIGNATURE_ENTITY_DEPTH), comment));
	}

	/**
	 * A value or an issue of the form was modified after the given time.
	 */
	public static boolean isModifiedAfter(ECRFStatusEntry statusEntry, Date timestamp, ECRFFieldValueDao ecrfFieldValueDao, ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) {
		EcrfFieldValues all = getEntity(statusEntry, null, ecrfFieldValueDao, ecrfFieldStatusEntryDao);
		return all.getValues().stream().anyMatch(value -> value.getModifiedTimestamp().compareTo(timestamp) > 0)
				|| all.getStatusEntries().stream().anyMatch(entry -> entry.getModifiedTimestamp().compareTo(timestamp) > 0);
	}

	/**
	 * The subject moves to another site: only its users can check the subject of a signature.
	 */
	public static boolean reEncryptSubjectSalt(Signature signature, SecretKey oldDepartmentKey, SecretKey newDepartmentKey) throws Exception {
		return SignedSubject.reEncryptSalt(signature, oldDepartmentKey, newDepartmentKey);
	}

	/**
	 * The form is given to a subject of another site: the subject of the signature is changed.
	 */
	public static boolean removeSubjectSalt(Signature signature) {
		return SignedSubject.removeSalt(signature);
	}

	public static boolean isSubjectKeyRequired(Proband proband) {
		return SignedSubject.isEncrypted(proband);
	}

	@Override
	protected boolean isFieldOmitted(Class graph, String field) {
		return !fieldMapContains(FIELDS_WHITELIST_MAP, graph, field);
	}
}
