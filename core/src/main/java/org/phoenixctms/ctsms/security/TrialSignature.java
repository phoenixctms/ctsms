package org.phoenixctms.ctsms.security;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

import org.phoenixctms.ctsms.domain.Course;
import org.phoenixctms.ctsms.domain.DutyRosterTurn;
import org.phoenixctms.ctsms.domain.ECRF;
import org.phoenixctms.ctsms.domain.ECRFField;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntry;
import org.phoenixctms.ctsms.domain.ECRFFieldValue;
import org.phoenixctms.ctsms.domain.ECRFStatusEntry;
import org.phoenixctms.ctsms.domain.File;
import org.phoenixctms.ctsms.domain.Hyperlink;
import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValue;
import org.phoenixctms.ctsms.domain.InputFieldValue;
import org.phoenixctms.ctsms.domain.Inquiry;
import org.phoenixctms.ctsms.domain.InquiryValue;
import org.phoenixctms.ctsms.domain.InventoryBooking;
import org.phoenixctms.ctsms.domain.JournalEntry;
import org.phoenixctms.ctsms.domain.MoneyTransfer;
import org.phoenixctms.ctsms.domain.Notification;
import org.phoenixctms.ctsms.domain.ProbandGroup;
import org.phoenixctms.ctsms.domain.ProbandListEntry;
import org.phoenixctms.ctsms.domain.ProbandListEntryTag;
import org.phoenixctms.ctsms.domain.ProbandListEntryTagValue;
import org.phoenixctms.ctsms.domain.ProbandListStatusEntry;
import org.phoenixctms.ctsms.domain.RandomizationListCode;
import org.phoenixctms.ctsms.domain.RandomizationListCodeValue;
import org.phoenixctms.ctsms.domain.Signature;
import org.phoenixctms.ctsms.domain.StratificationRandomizationList;
import org.phoenixctms.ctsms.domain.TeamMember;
import org.phoenixctms.ctsms.domain.TimelineEvent;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.TrialTagValue;
import org.phoenixctms.ctsms.domain.Visit;
import org.phoenixctms.ctsms.domain.VisitScheduleItem;
import org.phoenixctms.ctsms.enumeration.SignatureModule;
import org.phoenixctms.ctsms.util.CoreUtil;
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
	// The attributes, the maps and the classes below are those of these former modules: they only verify.
	// TRIAL_SIGNATURE_V5: digest of the fields named in getContentDigest, subjects and users by their id, no encrypted values
	// TRIAL_SIGNATURE_V6: with the unblind and setup flags of team members
	public final static SignatureModule MODULE = SignatureModule.TRIAL_SIGNATURE_V6;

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
				|| SignatureModule.TRIAL_SIGNATURE_V4.equals(module) || SignatureModule.TRIAL_SIGNATURE_V5.equals(module)
				|| SignatureModule.TRIAL_SIGNATURE_V6.equals(module);
	}

	private static void addField(SignedContent content, String prefix, InputField field) {
		content.number(prefix + "id", field.getId()).text(prefix + "nameL10nKey", field.getNameL10nKey()).text(prefix + "titleL10nKey", field.getTitleL10nKey())
				.literal(prefix + "fieldType", field.getFieldType());
	}

	private static void addSetup(SignatureModule module, SignedContent content, Trial trial) throws Exception {
		content.ids("tagValues", SignedContent.getIds(trial.getTagValues(), TrialTagValue::getId));
		Iterator<TrialTagValue> tagValuesIt = SignedContent.sort(trial.getTagValues(), TrialTagValue::getId).iterator();
		while (tagValuesIt.hasNext()) {
			TrialTagValue tagValue = tagValuesIt.next();
			String prefix = "tagValues[" + tagValue.getId() + "].";
			content.number(prefix + "tag.id", tagValue.getTag() != null ? tagValue.getTag().getId() : null)
					.text(prefix + "tag.nameL10nKey", tagValue.getTag() != null ? tagValue.getTag().getNameL10nKey() : null).text(prefix + "value", tagValue.getValue());
		}
		content.ids("members", SignedContent.getIds(trial.getMembers(), TeamMember::getId));
		Iterator<TeamMember> membersIt = SignedContent.sort(trial.getMembers(), TeamMember::getId).iterator();
		while (membersIt.hasNext()) {
			TeamMember member = membersIt.next();
			String prefix = "members[" + member.getId() + "].";
			content.number(prefix + "staff.id", member.getStaff() != null ? member.getStaff().getId() : null)
					.number(prefix + "role.id", member.getRole() != null ? member.getRole().getId() : null)
					.text(prefix + "role.nameL10nKey", member.getRole() != null ? member.getRole().getNameL10nKey() : null)
					.bool(prefix + "access", member.isAccess()).bool(prefix + "sign", member.isSign()).bool(prefix + "resolve", member.isResolve())
					.bool(prefix + "verify", member.isVerify()).bool(prefix + "ecrfEntry", member.isEcrfEntry()).bool(prefix + "ecrfDesign", member.isEcrfDesign());
			if (!SignatureModule.TRIAL_SIGNATURE_V5.equals(module)) {
				content.bool(prefix + "unblind", member.isUnblind()).bool(prefix + "setup", member.isSetup());
			}
		}
		content.ids("events", SignedContent.getIds(trial.getEvents(), TimelineEvent::getId));
		Iterator<TimelineEvent> eventsIt = SignedContent.sort(trial.getEvents(), TimelineEvent::getId).iterator();
		while (eventsIt.hasNext()) {
			TimelineEvent event = eventsIt.next();
			String prefix = "events[" + event.getId() + "].";
			content.number(prefix + "type.id", event.getType() != null ? event.getType().getId() : null)
					.text(prefix + "type.nameL10nKey", event.getType() != null ? event.getType().getNameL10nKey() : null).text(prefix + "title", event.getTitle())
					.text(prefix + "description", event.getDescription()).date(prefix + "start", event.getStart()).date(prefix + "stop", event.getStop())
					.literal(prefix + "importance", event.getImportance()).number(prefix + "parent.id", event.getParent() != null ? event.getParent().getId() : null);
		}
		content.ids("groups", SignedContent.getIds(trial.getGroups(), ProbandGroup::getId));
		Iterator<ProbandGroup> groupsIt = SignedContent.sort(trial.getGroups(), ProbandGroup::getId).iterator();
		while (groupsIt.hasNext()) {
			ProbandGroup group = groupsIt.next();
			String prefix = "groups[" + group.getId() + "].";
			content.text(prefix + "token", group.getToken()).text(prefix + "title", group.getTitle()).text(prefix + "description", group.getDescription())
					.bool(prefix + "randomize", group.isRandomize());
		}
		content.ids("visits", SignedContent.getIds(trial.getVisits(), Visit::getId));
		Iterator<Visit> visitsIt = SignedContent.sort(trial.getVisits(), Visit::getId).iterator();
		while (visitsIt.hasNext()) {
			Visit visit = visitsIt.next();
			String prefix = "visits[" + visit.getId() + "].";
			content.text(prefix + "token", visit.getToken()).text(prefix + "title", visit.getTitle()).text(prefix + "description", visit.getDescription())
					.number(prefix + "type.id", visit.getType() != null ? visit.getType().getId() : null)
					.text(prefix + "type.nameL10nKey", visit.getType() != null ? visit.getType().getNameL10nKey() : null)
					.decimal(prefix + "reimbursement", visit.getReimbursement());
		}
		content.ids("visitScheduleItems", SignedContent.getIds(trial.getVisitScheduleItems(), VisitScheduleItem::getId));
		Iterator<VisitScheduleItem> visitScheduleItemsIt = SignedContent.sort(trial.getVisitScheduleItems(), VisitScheduleItem::getId).iterator();
		while (visitScheduleItemsIt.hasNext()) {
			VisitScheduleItem item = visitScheduleItemsIt.next();
			String prefix = "visitScheduleItems[" + item.getId() + "].";
			content.number(prefix + "group.id", item.getGroup() != null ? item.getGroup().getId() : null)
					.number(prefix + "visit.id", item.getVisit() != null ? item.getVisit().getId() : null).text(prefix + "token", item.getToken())
					.text(prefix + "description", item.getDescription()).literal(prefix + "mode", item.getMode()).timestamp(prefix + "start", item.getStart())
					.timestamp(prefix + "stop", item.getStop()).number(prefix + "duration", item.getDuration())
					.number(prefix + "offsetSeconds", item.getOffsetSeconds())
					.number(prefix + "startTag.id", item.getStartTag() != null ? item.getStartTag().getId() : null)
					.number(prefix + "stopTag.id", item.getStopTag() != null ? item.getStopTag().getId() : null).bool(prefix + "internal", item.isInternal());
		}
		content.ids("randomizationLists", SignedContent.getIds(trial.getRandomizationLists(), StratificationRandomizationList::getId));
		Iterator<StratificationRandomizationList> randomizationListsIt = SignedContent.sort(trial.getRandomizationLists(), StratificationRandomizationList::getId).iterator();
		while (randomizationListsIt.hasNext()) {
			StratificationRandomizationList list = randomizationListsIt.next();
			String prefix = "randomizationLists[" + list.getId() + "].";
			content.text(prefix + "randomizationList", list.getRandomizationList())
					.ids(prefix + "selectionSetValues", SignedContent.getIds(list.getSelectionSetValues(), InputFieldSelectionSetValue::getId));
		}
		content.ids("randomizationCodes", SignedContent.getIds(trial.getRandomizationCodes(), RandomizationListCode::getId));
		Iterator<RandomizationListCode> randomizationCodesIt = SignedContent.sort(trial.getRandomizationCodes(), RandomizationListCode::getId).iterator();
		while (randomizationCodesIt.hasNext()) {
			RandomizationListCode code = randomizationCodesIt.next();
			String prefix = "randomizationCodes[" + code.getId() + "].";
			content.text(prefix + "code", code.getCode())
					.number(prefix + "randomizationList.id", code.getRandomizationList() != null ? code.getRandomizationList().getId() : null);
			content.ids(prefix + "values", SignedContent.getIds(code.getValues(), RandomizationListCodeValue::getId));
			Iterator<RandomizationListCodeValue> valuesIt = SignedContent.sort(code.getValues(), RandomizationListCodeValue::getId).iterator();
			while (valuesIt.hasNext()) {
				RandomizationListCodeValue value = valuesIt.next();
				String valuePrefix = prefix + "values[" + value.getId() + "].";
				content.text(valuePrefix + "name", value.getName()).text(valuePrefix + "value", value.getValue()).bool(valuePrefix + "blinded", value.isBlinded());
			}
		}
	}

	private static void addForms(SignedContent content, Trial trial) throws Exception {
		content.ids("ecrfs", SignedContent.getIds(trial.getEcrfs(), ECRF::getId));
		Iterator<ECRF> ecrfsIt = SignedContent.sort(trial.getEcrfs(), ECRF::getId).iterator();
		while (ecrfsIt.hasNext()) {
			ECRF ecrf = ecrfsIt.next();
			String prefix = "ecrfs[" + ecrf.getId() + "].";
			content.text(prefix + "name", ecrf.getName()).text(prefix + "title", ecrf.getTitle()).text(prefix + "description", ecrf.getDescription())
					.text(prefix + "revision", ecrf.getRevision()).text(prefix + "externalId", ecrf.getExternalId()).bool(prefix + "active", ecrf.isActive())
					.bool(prefix + "disabled", ecrf.isDisabled()).bool(prefix + "repeatable", ecrf.isRepeatable()).decimal(prefix + "charge", ecrf.getCharge())
					.ids(prefix + "groups", SignedContent.getIds(ecrf.getGroups(), ProbandGroup::getId))
					.ids(prefix + "visits", SignedContent.getIds(ecrf.getVisits(), Visit::getId))
					.number(prefix + "probandListStatus.id", ecrf.getProbandListStatus() != null ? ecrf.getProbandListStatus().getId() : null)
					.text(prefix + "probandListStatus.nameL10nKey", ecrf.getProbandListStatus() != null ? ecrf.getProbandListStatus().getNameL10nKey() : null);
		}
		content.ids("ecrfFields", SignedContent.getIds(trial.getEcrfFields(), ECRFField::getId));
		Iterator<ECRFField> ecrfFieldsIt = SignedContent.sort(trial.getEcrfFields(), ECRFField::getId).iterator();
		while (ecrfFieldsIt.hasNext()) {
			ECRFField ecrfField = ecrfFieldsIt.next();
			String prefix = "ecrfFields[" + ecrfField.getId() + "].";
			content.number(prefix + "ecrf.id", ecrfField.getEcrf() != null ? ecrfField.getEcrf().getId() : null).text(prefix + "section", ecrfField.getSection())
					.number(prefix + "position", ecrfField.getPosition());
			addField(content, prefix + "field.", ecrfField.getField());
			content.text(prefix + "titleL10nKey", ecrfField.getTitleL10nKey()).text(prefix + "commentL10nKey", ecrfField.getCommentL10nKey())
					.text(prefix + "ref", ecrfField.getRef()).text(prefix + "externalId", ecrfField.getExternalId()).bool(prefix + "series", ecrfField.isSeries())
					.bool(prefix + "optional", ecrfField.isOptional()).bool(prefix + "disabled", ecrfField.isDisabled())
					.bool(prefix + "auditTrail", ecrfField.isAuditTrail()).bool(prefix + "reasonForChangeRequired", ecrfField.isReasonForChangeRequired())
					.text(prefix + "jsVariableName", ecrfField.getJsVariableName()).text(prefix + "jsValueExpression", ecrfField.getJsValueExpression())
					.text(prefix + "jsOutputExpression", ecrfField.getJsOutputExpression());
		}
		content.ids("inquiries", SignedContent.getIds(trial.getInquiries(), Inquiry::getId));
		Iterator<Inquiry> inquiriesIt = SignedContent.sort(trial.getInquiries(), Inquiry::getId).iterator();
		while (inquiriesIt.hasNext()) {
			Inquiry inquiry = inquiriesIt.next();
			String prefix = "inquiries[" + inquiry.getId() + "].";
			content.text(prefix + "category", inquiry.getCategory()).number(prefix + "position", inquiry.getPosition());
			addField(content, prefix + "field.", inquiry.getField());
			content.text(prefix + "titleL10nKey", inquiry.getTitleL10nKey()).text(prefix + "commentL10nKey", inquiry.getCommentL10nKey())
					.text(prefix + "ref", inquiry.getRef()).text(prefix + "externalId", inquiry.getExternalId()).bool(prefix + "active", inquiry.isActive())
					.bool(prefix + "activeSignup", inquiry.isActiveSignup()).bool(prefix + "optional", inquiry.isOptional())
					.bool(prefix + "disabled", inquiry.isDisabled()).ids(prefix + "visits", SignedContent.getIds(inquiry.getVisits(), Visit::getId))
					.text(prefix + "jsVariableName", inquiry.getJsVariableName()).text(prefix + "jsValueExpression", inquiry.getJsValueExpression())
					.text(prefix + "jsOutputExpression", inquiry.getJsOutputExpression());
		}
		content.ids("listEntryTags", SignedContent.getIds(trial.getListEntryTags(), ProbandListEntryTag::getId));
		Iterator<ProbandListEntryTag> listEntryTagsIt = SignedContent.sort(trial.getListEntryTags(), ProbandListEntryTag::getId).iterator();
		while (listEntryTagsIt.hasNext()) {
			ProbandListEntryTag listEntryTag = listEntryTagsIt.next();
			String prefix = "listEntryTags[" + listEntryTag.getId() + "].";
			content.number(prefix + "position", listEntryTag.getPosition());
			addField(content, prefix + "field.", listEntryTag.getField());
			content.text(prefix + "titleL10nKey", listEntryTag.getTitleL10nKey()).text(prefix + "commentL10nKey", listEntryTag.getCommentL10nKey())
					.text(prefix + "ref", listEntryTag.getRef()).text(prefix + "externalId", listEntryTag.getExternalId())
					.bool(prefix + "optional", listEntryTag.isOptional()).bool(prefix + "disabled", listEntryTag.isDisabled())
					.bool(prefix + "stratification", listEntryTag.isStratification()).bool(prefix + "randomize", listEntryTag.isRandomize())
					.bool(prefix + "ecrfValue", listEntryTag.isEcrfValue()).text(prefix + "jsVariableName", listEntryTag.getJsVariableName())
					.text(prefix + "jsValueExpression", listEntryTag.getJsValueExpression()).text(prefix + "jsOutputExpression", listEntryTag.getJsOutputExpression());
		}
	}

	private static void addSubjects(SignedContent content, Trial trial) throws Exception {
		content.ids("probandListEntries", SignedContent.getIds(trial.getProbandListEntries(), ProbandListEntry::getId));
		Iterator<ProbandListEntry> probandListEntriesIt = SignedContent.sort(trial.getProbandListEntries(), ProbandListEntry::getId).iterator();
		while (probandListEntriesIt.hasNext()) {
			ProbandListEntry listEntry = probandListEntriesIt.next();
			String prefix = "probandListEntries[" + listEntry.getId() + "].";
			content.number(prefix + "proband.id", listEntry.getProband() != null ? listEntry.getProband().getId() : null)
					.number(prefix + "position", listEntry.getPosition())
					.number(prefix + "group.id", listEntry.getGroup() != null ? listEntry.getGroup().getId() : null).number(prefix + "rating", listEntry.getRating())
					.number(prefix + "ratingMax", listEntry.getRatingMax()).bool(prefix + "randomized", listEntry.isRandomized());
			content.ids(prefix + "statusEntries", SignedContent.getIds(listEntry.getStatusEntries(), ProbandListStatusEntry::getId));
			Iterator<ProbandListStatusEntry> statusEntriesIt = SignedContent.sort(listEntry.getStatusEntries(), ProbandListStatusEntry::getId).iterator();
			while (statusEntriesIt.hasNext()) {
				ProbandListStatusEntry statusEntry = statusEntriesIt.next();
				String statusEntryPrefix = prefix + "statusEntries[" + statusEntry.getId() + "].";
				content.number(statusEntryPrefix + "status.id", statusEntry.getStatus() != null ? statusEntry.getStatus().getId() : null)
						.text(statusEntryPrefix + "status.nameL10nKey", statusEntry.getStatus() != null ? statusEntry.getStatus().getNameL10nKey() : null)
						.timestamp(statusEntryPrefix + "realTimestamp", statusEntry.getRealTimestamp())
						.timestamp(statusEntryPrefix + "modifiedTimestamp", statusEntry.getModifiedTimestamp())
						.number(statusEntryPrefix + "modifiedUser.id", statusEntry.getModifiedUser() != null ? statusEntry.getModifiedUser().getId() : null);
			}
			content.ids(prefix + "tagValues", SignedContent.getIds(listEntry.getTagValues(), ProbandListEntryTagValue::getId));
			Iterator<ProbandListEntryTagValue> tagValuesIt = SignedContent.sort(listEntry.getTagValues(), ProbandListEntryTagValue::getId).iterator();
			while (tagValuesIt.hasNext()) {
				ProbandListEntryTagValue tagValue = tagValuesIt.next();
				String tagValuePrefix = prefix + "tagValues[" + tagValue.getId() + "].";
				content.number(tagValuePrefix + "tag.id", tagValue.getTag() != null ? tagValue.getTag().getId() : null);
				addFieldValue(content, tagValuePrefix + "value.", tagValue.getValue());
				content.timestamp(tagValuePrefix + "modifiedTimestamp", tagValue.getModifiedTimestamp())
						.number(tagValuePrefix + "modifiedUser.id", tagValue.getModifiedUser() != null ? tagValue.getModifiedUser().getId() : null);
			}
			content.ids(prefix + "ecrfStatusEntries", SignedContent.getIds(listEntry.getEcrfStatusEntries(), ECRFStatusEntry::getId));
			Iterator<ECRFStatusEntry> ecrfStatusEntriesIt = SignedContent.sort(listEntry.getEcrfStatusEntries(), ECRFStatusEntry::getId).iterator();
			while (ecrfStatusEntriesIt.hasNext()) {
				ECRFStatusEntry ecrfStatusEntry = ecrfStatusEntriesIt.next();
				String ecrfStatusEntryPrefix = prefix + "ecrfStatusEntries[" + ecrfStatusEntry.getId() + "].";
				content.number(ecrfStatusEntryPrefix + "ecrf.id", ecrfStatusEntry.getEcrf() != null ? ecrfStatusEntry.getEcrf().getId() : null)
						.number(ecrfStatusEntryPrefix + "visit.id", ecrfStatusEntry.getVisit() != null ? ecrfStatusEntry.getVisit().getId() : null)
						.number(ecrfStatusEntryPrefix + "repeatIndex", ecrfStatusEntry.getRepeatIndex())
						.number(ecrfStatusEntryPrefix + "status.id", ecrfStatusEntry.getStatus() != null ? ecrfStatusEntry.getStatus().getId() : null)
						.text(ecrfStatusEntryPrefix + "status.nameL10nKey", ecrfStatusEntry.getStatus() != null ? ecrfStatusEntry.getStatus().getNameL10nKey() : null);
			}
		}
		Iterator<Inquiry> inquiriesIt = SignedContent.sort(trial.getInquiries(), Inquiry::getId).iterator();
		while (inquiriesIt.hasNext()) {
			Inquiry inquiry = inquiriesIt.next();
			String prefix = "inquiries[" + inquiry.getId() + "].";
			content.ids(prefix + "inquiryValues", SignedContent.getIds(inquiry.getInquiryValues(), InquiryValue::getId));
			Iterator<InquiryValue> inquiryValuesIt = SignedContent.sort(inquiry.getInquiryValues(), InquiryValue::getId).iterator();
			while (inquiryValuesIt.hasNext()) {
				InquiryValue inquiryValue = inquiryValuesIt.next();
				String inquiryValuePrefix = prefix + "inquiryValues[" + inquiryValue.getId() + "].";
				content.number(inquiryValuePrefix + "proband.id", inquiryValue.getProband() != null ? inquiryValue.getProband().getId() : null)
						.number(inquiryValuePrefix + "visit.id", inquiryValue.getVisit() != null ? inquiryValue.getVisit().getId() : null);
				addFieldValue(content, inquiryValuePrefix + "value.", inquiryValue.getValue());
				content.timestamp(inquiryValuePrefix + "modifiedTimestamp", inquiryValue.getModifiedTimestamp())
						.number(inquiryValuePrefix + "modifiedUser.id", inquiryValue.getModifiedUser() != null ? inquiryValue.getModifiedUser().getId() : null);
			}
		}
	}

	private static void addRecords(SignedContent content, Trial trial) throws Exception {
		content.ids("payoffs", SignedContent.getIds(trial.getPayoffs(), MoneyTransfer::getId));
		Iterator<MoneyTransfer> payoffsIt = SignedContent.sort(trial.getPayoffs(), MoneyTransfer::getId).iterator();
		while (payoffsIt.hasNext()) {
			MoneyTransfer payoff = payoffsIt.next();
			String prefix = "payoffs[" + payoff.getId() + "].";
			content.number(prefix + "proband.id", payoff.getProband() != null ? payoff.getProband().getId() : null).decimal(prefix + "amount", payoff.getAmount())
					.literal(prefix + "method", payoff.getMethod()).text(prefix + "costType", payoff.getCostType()).bool(prefix + "paid", payoff.isPaid())
					.timestamp(prefix + "transactionTimestamp", payoff.getTransactionTimestamp()).text(prefix + "reference", payoff.getReference())
					.text(prefix + "reasonForPayment", payoff.getReasonForPayment()).text(prefix + "voucherCode", payoff.getVoucherCode())
					.timestamp(prefix + "modifiedTimestamp", payoff.getModifiedTimestamp())
					.number(prefix + "modifiedUser.id", payoff.getModifiedUser() != null ? payoff.getModifiedUser().getId() : null);
		}
		content.ids("inventoryBookings", SignedContent.getIds(trial.getInventoryBookings(), InventoryBooking::getId));
		Iterator<InventoryBooking> inventoryBookingsIt = SignedContent.sort(trial.getInventoryBookings(), InventoryBooking::getId).iterator();
		while (inventoryBookingsIt.hasNext()) {
			InventoryBooking booking = inventoryBookingsIt.next();
			String prefix = "inventoryBookings[" + booking.getId() + "].";
			content.number(prefix + "inventory.id", booking.getInventory() != null ? booking.getInventory().getId() : null)
					.timestamp(prefix + "start", booking.getStart()).timestamp(prefix + "stop", booking.getStop()).text(prefix + "calendar", booking.getCalendar())
					.text(prefix + "comment", booking.getComment()).number(prefix + "proband.id", booking.getProband() != null ? booking.getProband().getId() : null)
					.number(prefix + "course.id", booking.getCourse() != null ? booking.getCourse().getId() : null)
					.number(prefix + "onBehalfOf.id", booking.getOnBehalfOf() != null ? booking.getOnBehalfOf().getId() : null);
		}
		content.ids("courses", SignedContent.getIds(trial.getCourses(), Course::getId));
		Iterator<Course> coursesIt = SignedContent.sort(trial.getCourses(), Course::getId).iterator();
		while (coursesIt.hasNext()) {
			Course course = coursesIt.next();
			String prefix = "courses[" + course.getId() + "].";
			content.text(prefix + "name", course.getName());
		}
		content.ids("files", SignedContent.getIds(trial.getFiles(), File::getId));
		Iterator<File> filesIt = SignedContent.sort(trial.getFiles(), File::getId).iterator();
		while (filesIt.hasNext()) {
			File file = filesIt.next();
			String prefix = "files[" + file.getId() + "].";
			content.text(prefix + "title", file.getTitle()).text(prefix + "logicalPath", file.getLogicalPath()).text(prefix + "fileName", file.getFileName())
					.number(prefix + "size", file.getSize()).text(prefix + "md5", file.getMd5());
		}
		content.ids("hyperlinks", SignedContent.getIds(trial.getHyperlinks(), Hyperlink::getId));
		Iterator<Hyperlink> hyperlinksIt = SignedContent.sort(trial.getHyperlinks(), Hyperlink::getId).iterator();
		while (hyperlinksIt.hasNext()) {
			Hyperlink hyperlink = hyperlinksIt.next();
			String prefix = "hyperlinks[" + hyperlink.getId() + "].";
			content.text(prefix + "title", hyperlink.getTitle()).text(prefix + "url", hyperlink.getUrl())
					.number(prefix + "category.id", hyperlink.getCategory() != null ? hyperlink.getCategory().getId() : null)
					.text(prefix + "category.nameL10nKey", hyperlink.getCategory() != null ? hyperlink.getCategory().getNameL10nKey() : null);
		}
	}

	/**
	 * The digest of the trial. What can still change once the trial is locked down is not signed (record versions, dismissed
	 * timeline events, broken randomization codes), nor are encrypted values. The eCRF values and issues have signatures of
	 * their own.
	 */
	static byte[] getContentDigest(SignatureModule module, Trial trial, StringBuilder comment) throws Exception {
		SignedContent content = createContent(comment);
		String prefix = "trial.";
		content.number(prefix + "id", trial.getId()).text(prefix + "name", trial.getName()).text(prefix + "title", trial.getTitle())
				.text(prefix + "description", trial.getDescription())
				.number(prefix + "department.id", trial.getDepartment() != null ? trial.getDepartment().getId() : null)
				.text(prefix + "department.nameL10nKey", trial.getDepartment() != null ? trial.getDepartment().getNameL10nKey() : null)
				.number(prefix + "status.id", trial.getStatus() != null ? trial.getStatus().getId() : null)
				.text(prefix + "status.nameL10nKey", trial.getStatus() != null ? trial.getStatus().getNameL10nKey() : null)
				.number(prefix + "type.id", trial.getType() != null ? trial.getType().getId() : null)
				.text(prefix + "type.nameL10nKey", trial.getType() != null ? trial.getType().getNameL10nKey() : null)
				.number(prefix + "sponsoring.id", trial.getSponsoring() != null ? trial.getSponsoring().getId() : null)
				.text(prefix + "sponsoring.nameL10nKey", trial.getSponsoring() != null ? trial.getSponsoring().getNameL10nKey() : null)
				.number(prefix + "surveyStatus.id", trial.getSurveyStatus() != null ? trial.getSurveyStatus().getId() : null)
				.text(prefix + "surveyStatus.nameL10nKey", trial.getSurveyStatus() != null ? trial.getSurveyStatus().getNameL10nKey() : null)
				.bool(prefix + "exclusiveProbands", trial.isExclusiveProbands()).text(prefix + "probandAliasFormat", trial.getProbandAliasFormat())
				.literal(prefix + "randomization", trial.getRandomization()).text(prefix + "randomizationList", trial.getRandomizationList())
				.text(prefix + "signupDescription", trial.getSignupDescription());
		addSetup(module, content, trial);
		addForms(content, trial);
		addSubjects(content, trial);
		addRecords(content, trial);
		return content.getDigest();
	}

	/**
	 * Signs for the current user: sets everything but the trial, the signee and the time.
	 */
	public static void sign(Signature signature) throws Exception {
		signature.setModule(MODULE);
		signature.setContentDigest(getContentDigest(MODULE, signature.getTrial(), null));
		signDigests(signature, CoreUtil.getUserContext().getPrivateKey());
	}

	public static SignatureVerification verify(Signature signature, StringBuilder comment) throws Exception {
		if (MODULE.equals(signature.getModule()) || SignatureModule.TRIAL_SIGNATURE_V5.equals(signature.getModule())) {
			return new SignatureVerification(isAuthentic(signature), !Arrays.equals(getContentDigest(signature.getModule(), signature.getTrial(), comment), signature.getContentDigest()),
					null, null);
		}
		return new SignatureVerification(verify(getSignatureClass(signature.getModule()), signature, signature.getTrial(),
				Settings.getInt(SettingCodes.TRIAL_SIGNATURE_ENTITY_DEPTH, Bundle.SETTINGS, DefaultSettings.TRIAL_SIGNATURE_ENTITY_DEPTH), comment));
	}

	@Override
	protected boolean isFieldOmitted(Class graph, String field) {
		return fieldMapContains(FIELDS_BLACKLIST_MAP, graph, field);
	}
}
