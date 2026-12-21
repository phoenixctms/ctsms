package org.phoenixctms.ctsms.security;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.HashSet;

import org.phoenixctms.ctsms.domain.DutyRosterTurn;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntry;
import org.phoenixctms.ctsms.domain.ECRFFieldValue;
import org.phoenixctms.ctsms.domain.ECRFStatusEntry;
import org.phoenixctms.ctsms.domain.InputFieldValue;
import org.phoenixctms.ctsms.domain.Inquiry;
import org.phoenixctms.ctsms.domain.InquiryValue;
import org.phoenixctms.ctsms.domain.JournalEntry;
import org.phoenixctms.ctsms.domain.Notification;
import org.phoenixctms.ctsms.domain.Signature;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.Visit;
import org.phoenixctms.ctsms.enumeration.SignatureModule;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;

public class TrialSignature extends EntitySignature {

	// every attribute within the depth that is not listed below is signed (field names and values, also empty ones), so a new
	// attribute of the trial or its related records changes the signed fields: it needs a new module literal, and the class of
	// the previous literal has to omit it. Signatures are verified with the fields of their module.
	// TRIAL_SIGNATURE: without the repeat index of eCRF field status entries
	// TRIAL_SIGNATURE_V2: with it
	// TRIAL_SIGNATURE_V3: with the visits of inquiries and the visit of inquiry values
	// TRIAL_SIGNATURE_V4: with the unit of field values, and decimals (reimbursements, charges, amounts, field values) are signed as double instead of float
	public final static SignatureModule MODULE = SignatureModule.TRIAL_SIGNATURE_V4;

	public static class V3 extends TrialSignature {

		@Override
		protected Serializable toSignedValue(Serializable value) {
			return toFloatValue(super.toSignedValue(value));
		}

		@Override
		protected boolean isFieldOmitted(Class graph, String field) {
			return super.isFieldOmitted(graph, field) || fieldMapContains(V3_OMITTED_FIELDS_MAP, graph, field);
		}
	}

	public static class V2 extends V3 {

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
		addFieldToMap(V1_OMITTED_FIELDS_MAP, ECRFFieldStatusEntry.class, "repeatIndex");
	}
	private final static HashMap<Class, HashSet<String>> V2_OMITTED_FIELDS_MAP = new HashMap<Class, HashSet<String>>();
	static {
		addFieldToMap(V2_OMITTED_FIELDS_MAP, Inquiry.class, "visits");
		addFieldToMap(V2_OMITTED_FIELDS_MAP, Visit.class, "inquiries");
		addFieldToMap(V2_OMITTED_FIELDS_MAP, Visit.class, "inquiryValues");
		addFieldToMap(V2_OMITTED_FIELDS_MAP, InquiryValue.class, "visit");
	}
	private final static HashMap<Class, HashSet<String>> V3_OMITTED_FIELDS_MAP = new HashMap<Class, HashSet<String>>();
	static {
		addFieldToMap(V3_OMITTED_FIELDS_MAP, InputFieldValue.class, "unit");
	}
	private final static HashMap<Class, HashSet<String>> FIELDS_BLACKLIST_MAP = new HashMap<Class, HashSet<String>>();
	static {
		addFieldToMap(FIELDS_BLACKLIST_MAP, Signature.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, Notification.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, JournalEntry.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, DutyRosterTurn.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, ECRFFieldValue.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, ECRFStatusEntry.class, null);
		// the recruitment plan is not signed, so signatures made before it existed can still be verified (saving the trial changes
		// its version anyway, like any other change)
		addFieldToMap(FIELDS_BLACKLIST_MAP, Trial.class, "recruitmentTarget");
		addFieldToMap(FIELDS_BLACKLIST_MAP, Trial.class, "recruitmentStart");
		addFieldToMap(FIELDS_BLACKLIST_MAP, Trial.class, "recruitmentEnd");
	}

	private static Class getSignatureClass(SignatureModule module) {
		switch (module) {
			case TRIAL_SIGNATURE:
				return V1.class;
			case TRIAL_SIGNATURE_V2:
				return V2.class;
			case TRIAL_SIGNATURE_V3:
				return V3.class;
			case TRIAL_SIGNATURE_V4:
				return TrialSignature.class;
			default:
				throw new IllegalArgumentException("no trial signature: " + module);
		}
	}

	public static boolean isTrialSignature(SignatureModule module) {
		return SignatureModule.TRIAL_SIGNATURE.equals(module) || SignatureModule.TRIAL_SIGNATURE_V2.equals(module) || SignatureModule.TRIAL_SIGNATURE_V3.equals(module)
				|| SignatureModule.TRIAL_SIGNATURE_V4.equals(module);
	}

	public static byte[] sign(Trial trial, Timestamp now, StringBuilder comment) throws Exception {
		return sign(TrialSignature.class, trial, now, Settings.getInt(SettingCodes.TRIAL_SIGNATURE_ENTITY_DEPTH, Bundle.SETTINGS, DefaultSettings.TRIAL_SIGNATURE_ENTITY_DEPTH),
				comment);
	}

	public static boolean verify(Signature signature, StringBuilder comment) throws Exception {
		return verify(getSignatureClass(signature.getModule()), signature.getSignatureData(), signature.getTrial(), signature.getSignee(), signature.getTimestamp(),
				Settings.getInt(SettingCodes.TRIAL_SIGNATURE_ENTITY_DEPTH, Bundle.SETTINGS, DefaultSettings.TRIAL_SIGNATURE_ENTITY_DEPTH), comment);
	}

	@Override
	protected boolean isFieldOmitted(Class graph, String field) {
		return fieldMapContains(FIELDS_BLACKLIST_MAP, graph, field);
	}
}
