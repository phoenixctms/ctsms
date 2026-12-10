package org.phoenixctms.ctsms.security;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.HashSet;

import org.phoenixctms.ctsms.domain.DutyRosterTurn;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntry;
import org.phoenixctms.ctsms.domain.ECRFFieldValue;
import org.phoenixctms.ctsms.domain.ECRFStatusEntry;
import org.phoenixctms.ctsms.domain.JournalEntry;
import org.phoenixctms.ctsms.domain.Notification;
import org.phoenixctms.ctsms.domain.Signature;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;

public class TrialSignature extends EntitySignature {

	private final static HashMap<Class, HashSet<String>> FIELDS_BLACKLIST_MAP = new HashMap<Class, HashSet<String>>();
	static {
		addFieldToMap(FIELDS_BLACKLIST_MAP, Signature.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, Notification.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, JournalEntry.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, DutyRosterTurn.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, ECRFFieldValue.class, null);
		addFieldToMap(FIELDS_BLACKLIST_MAP, ECRFStatusEntry.class, null);
		// every other attribute within the depth is signed, so a new one changes the signed fields of existing signatures: new attributes are listed here
		addFieldToMap(FIELDS_BLACKLIST_MAP, ECRFFieldStatusEntry.class, "repeatIndex");
	}

	public static byte[] sign(Trial trial, Timestamp now, StringBuilder comment) throws Exception {
		return sign(TrialSignature.class, trial, now, Settings.getInt(SettingCodes.TRIAL_SIGNATURE_ENTITY_DEPTH, Bundle.SETTINGS, DefaultSettings.TRIAL_SIGNATURE_ENTITY_DEPTH),
				comment);
	}

	public static boolean verify(Signature signature, StringBuilder comment) throws Exception {
		return verify(TrialSignature.class, signature.getSignatureData(), signature.getTrial(), signature.getSignee(), signature.getTimestamp(),
				Settings.getInt(SettingCodes.TRIAL_SIGNATURE_ENTITY_DEPTH, Bundle.SETTINGS, DefaultSettings.TRIAL_SIGNATURE_ENTITY_DEPTH), comment);
	}

	@Override
	protected boolean isFieldOmitted(Class graph, String field) {
		return fieldMapContains(FIELDS_BLACKLIST_MAP, graph, field);
	}
}
