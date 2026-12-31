package org.phoenixctms.ctsms.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.io.StringWriter;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.hibernate.Hibernate;
import org.hibernate.LockMode;
import org.hibernate.SessionFactory;
import org.hibernate.collection.spi.AbstractPersistentCollection;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.phoenixctms.ctsms.adapt.EcrfFieldValueInVOInputFieldValueEqualsAdapter;
import org.phoenixctms.ctsms.adapt.ExpirationEntityAdapter;
import org.phoenixctms.ctsms.adapt.InputFieldValueStringAdapterBase;
import org.phoenixctms.ctsms.adapt.InquiryValueInVOInputFieldValueEqualsAdapter;
import org.phoenixctms.ctsms.adapt.MassMailRecipientCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandListEntryTagValueInVOInputFieldValueEqualsAdapter;
import org.phoenixctms.ctsms.adapt.ProbandListStatusEntryCollisionFinder;
import org.phoenixctms.ctsms.compare.AlphanumStringComparator;
import org.phoenixctms.ctsms.compare.BankAccountOutVOComparator;
import org.phoenixctms.ctsms.compare.CourseParticipationStatusEntryOutVOComparator;
import org.phoenixctms.ctsms.compare.CvPositionPDFVOComparator;
import org.phoenixctms.ctsms.compare.EcrfFieldValueStatusEntryOutVOComparator;
import org.phoenixctms.ctsms.compare.EcrfOutVONameComparator;
import org.phoenixctms.ctsms.compare.MoneyTransferOutVOComparator;
import org.phoenixctms.ctsms.compare.ProbandOutVOComparator;
import org.phoenixctms.ctsms.compare.VisitOutVOTokenComparator;
import org.phoenixctms.ctsms.compare.VisitScheduleAppointmentIntervalComparator;
import org.phoenixctms.ctsms.compare.VisitScheduleItemIntervalComparator;
import org.phoenixctms.ctsms.compare.VisitScheduleItemOutVOComparator;
import org.phoenixctms.ctsms.domain.*;
import org.phoenixctms.ctsms.domain.InputFieldUnit;
import org.phoenixctms.ctsms.domain.InputFieldUnitDao;
import org.phoenixctms.ctsms.email.MassMailMessageTemplateParameters;
import org.phoenixctms.ctsms.email.NotificationMessageTemplateParameters;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.PaymentMethod;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.phoenixctms.ctsms.enumeration.PermissionProfileGroup;
import org.phoenixctms.ctsms.enumeration.SignatureModule;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.enumeration.VisitScheduleDateMode;
import org.phoenixctms.ctsms.excel.ExcelExporter;
import org.phoenixctms.ctsms.excel.ExcelUtil;
import org.phoenixctms.ctsms.excel.ExcelWriterFactory;
import org.phoenixctms.ctsms.excel.ReimbursementsExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.ReimbursementsExcelSettingCodes;
import org.phoenixctms.ctsms.excel.ReimbursementsExcelWriter;
import org.phoenixctms.ctsms.excel.VisitScheduleExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.VisitScheduleExcelSettingCodes;
import org.phoenixctms.ctsms.excel.VisitScheduleExcelWriter;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.pdf.CVPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.CVPDFPainter;
import org.phoenixctms.ctsms.pdf.CVPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.CourseCertificatePDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.CourseCertificatePDFPainter;
import org.phoenixctms.ctsms.pdf.CourseCertificatePDFSettingCodes;
import org.phoenixctms.ctsms.pdf.CourseParticipantListPDFPainter;
import org.phoenixctms.ctsms.pdf.EcrfPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.EcrfPDFPainter;
import org.phoenixctms.ctsms.pdf.EcrfPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.FileValueImageDataProvider;
import org.phoenixctms.ctsms.pdf.InquiriesPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.InquiriesPDFPainter;
import org.phoenixctms.ctsms.pdf.InquiriesPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.PDFImprinter;
import org.phoenixctms.ctsms.pdf.PDFPainterFactory;
import org.phoenixctms.ctsms.pdf.ProbandLetterPDFPainter;
import org.phoenixctms.ctsms.pdf.ProbandListEntryTagsPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.ProbandListEntryTagsPDFPainter;
import org.phoenixctms.ctsms.pdf.ProbandListEntryTagsPDFSettingCodes;
import org.phoenixctms.ctsms.pdf.ReimbursementsPDFPainter;
import org.phoenixctms.ctsms.pdf.TrainingRecordPDFDefaultSettings;
import org.phoenixctms.ctsms.pdf.TrainingRecordPDFPainter;
import org.phoenixctms.ctsms.pdf.TrainingRecordPDFSettingCodes;
import org.phoenixctms.ctsms.security.AuthProviders;
import org.phoenixctms.ctsms.security.CipherText;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.DepartmentPasswordKey;
import org.phoenixctms.ctsms.security.DerivedKeyCache;
import org.phoenixctms.ctsms.security.PasswordKeys;
import org.phoenixctms.ctsms.security.PasswordPolicy;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.NotificationDao;
import org.phoenixctms.ctsms.security.EcrfSignature;
import org.phoenixctms.ctsms.security.EntitySignature;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.phoenixctms.ctsms.security.SigningKey;
import org.phoenixctms.ctsms.security.UserKeyPairs;
import org.phoenixctms.ctsms.security.otp.OTPAuthenticator;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.util.date.BookingDuration;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.util.date.DateInterval;
import org.phoenixctms.ctsms.util.date.ShiftDuration;
import org.phoenixctms.ctsms.vo.*;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.phoenixctms.ctsms.vocycle.InputFieldSelectionSetValueGraph;
import org.phoenixctms.ctsms.vocycle.ProbandListEntryGraph;
import org.phoenixctms.ctsms.vocycle.UserReflexionGraph;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public final class ServiceUtil {

	private final static Pattern DEPARTMENT_NAME_L10N_KEY_REGEXP = Pattern.compile("^[A-Za-z0-9_][A-Za-z0-9_.\\-]*$");

	private final static String INPUT_FIELD_VALIDATION_ERROR_MESSAGE = "{0}: {1}";
	public final static Comparator<String> MONEY_TRANSFER_COST_TYPE_COMPARATOR = new AlphanumStringComparator(true);
	public final static String ECRF_FIELD_VALUE_DAO_ECRF_FIELD_ALIAS = "ecrfField0";
	public final static String ECRF_FIELD_VALUE_DAO_ECRF_FIELD_VALUE_ALIAS = "ecrfFieldValue0";
	public final static String INQUIRY_VALUE_DAO_INQUIRY_ALIAS = "inquiry0";
	public final static String INQUIRY_VALUE_DAO_INQUIRY_VALUE_ALIAS = "inquiryValue0";
	public final static String PROBAND_LIST_ENTRY_TAG_VALUE_DAO_PROBAND_LIST_ENTRY_TAG_ALIAS = "probandListEntryTag0";
	public final static String PROBAND_LIST_ENTRY_TAG_VALUE_DAO_PROBAND_LIST_ENTRY_TAG_VALUE_ALIAS = "tagValue0";
	public final static boolean LOG_ADD_UPDATE_ECRF_NO_DIFF = false;
	public final static boolean LOG_ADD_UPDATE_INPUT_FIELD_NO_DIFF = false;
	public final static VelocityStringUtils VELOCITY_STRING_UTILS = new VelocityStringUtils();
	public final static String BEACON_UNSUBSCRIBE_URL = "{0}/{1}/{2}"; // "{0}/{1}?{2}={3}";
	public final static String BEACON_CONFIRM_URL = "{0}/{1}/{2}"; // "{0}/{1}?{2}={3}";
	public final static String BEACON_IMAGE_HTML_ELEMENT = "<img src=\"{0}/{1}/{2}.{3}\"/>";
	public final static String DUMMY_BEACON = "dummy";
	private final static EcrfFieldValueInVOInputFieldValueEqualsAdapter ECRF_FIELD_VALUE_EQUALS_ADAPTER = new EcrfFieldValueInVOInputFieldValueEqualsAdapter();
	private final static ProbandListEntryTagValueInVOInputFieldValueEqualsAdapter PROBAND_LIST_ENTRY_TAG_VALUE_EQUALS_ADAPTER = new ProbandListEntryTagValueInVOInputFieldValueEqualsAdapter();
	private final static InquiryValueInVOInputFieldValueEqualsAdapter INQUIRY_VALUE_EQUALS_ADAPTER = new InquiryValueInVOInputFieldValueEqualsAdapter();
	public final static String GROUP_VISIT_SPLIT_SEPARATOR = ";";
	public final static String GROUP_VISIT_SPLIT_REGEX_PATTERN = Pattern.quote(GROUP_VISIT_SPLIT_SEPARATOR);
	private final static Pattern GROUP_VISIT_BLOCK_SPLIT_REGEXP = Pattern.compile(GROUP_VISIT_SPLIT_REGEX_PATTERN);
	public final static ArrayList<VisitScheduleDateMode> VISIT_SCHEDULE_DATE_MODES_DYNAMIC = new ArrayList<VisitScheduleDateMode>(
			Arrays.asList(VisitScheduleDateMode.TAGS, VisitScheduleDateMode.TAG_DURATION));

	public static void checkProbandGroupToken(String token) throws ServiceException {
		if (GROUP_VISIT_BLOCK_SPLIT_REGEXP.matcher(token).find()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_PROBAND_GROUP_TOKEN, token);
		}
		if (!token.trim().equals(token)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_PROBAND_GROUP_TOKEN, token);
		}
	}

	public static void checkVisitToken(String token) throws ServiceException {
		if (GROUP_VISIT_BLOCK_SPLIT_REGEXP.matcher(token).find()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_VISIT_TOKEN, token);
		}
		if (!token.trim().equals(token)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_VISIT_TOKEN, token);
		}
	}

	public static InputFieldSelectionSetValueOutVO addAutocompleteSelectionSetValue(InputField inputField, String textValue, Timestamp now, User user,
			InputFieldSelectionSetValueDao selectionSetValueDao, JournalEntryDao journalEntryDao) throws Exception {
		if (textValue != null && textValue.length() > 0 && inputField != null &&
				InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType()) && inputField.getLearn() &&
				selectionSetValueDao.getCount(inputField.getId(), textValue) == 0) {
			InputFieldSelectionSetValue selectionSetValue = InputFieldSelectionSetValue.Factory.newInstance();
			selectionSetValue.setField(inputField);
			inputField.addSelectionSetValues(selectionSetValue);
			selectionSetValue.setLocalized(false);
			selectionSetValue.setNameL10nKey(textValue);
			selectionSetValue.setPreset(false);
			selectionSetValue.setValue(textValue);
			CoreUtil.modifyVersion(selectionSetValue, now, user);
			selectionSetValue = selectionSetValueDao.create(selectionSetValue);
			InputFieldSelectionSetValueOutVO result = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
			logSystemMessage(selectionSetValue.getField(), result.getField(), now, user, SystemMessageCodes.SELECTION_SET_VALUE_CREATED, result, null, journalEntryDao);
			return result;
		}
		return null;
	}

	private static void addCostTypeDetailComment(MoneyTransfer mt, MoneyTransferByCostTypeSummaryDetailVO byCostTypeDetail) {
		if (mt.isShowComment()) {
			String comment;
			try {
				if (!CoreUtil.isPassDecryption()) {
					throw new Exception();
				}
				comment = (String) CryptoUtil.decryptValue(mt.getCommentIv(), mt.getEncryptedComment());
			} catch (Exception e) {
				comment = null;
				byCostTypeDetail.setDecrypted(false);
			}
			if (!CommonUtil.isEmptyString(comment)) {
				byCostTypeDetail.getComments().add(comment);
			}
		}
	}

	public static ArrayList<ECRFFieldStatusQueueCountVO> addEcrfFieldStatusEntryCounts(Collection<ECRFFieldStatusQueueCountVO> a, Collection<ECRFFieldStatusQueueCountVO> b) {
		ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
		HashMap<ECRFFieldStatusQueue, Long[]> aMap = new HashMap<ECRFFieldStatusQueue, Long[]>(queues.length);
		HashMap<ECRFFieldStatusQueue, Long[]> bMap = new HashMap<ECRFFieldStatusQueue, Long[]>(queues.length);
		ArrayList<ECRFFieldStatusQueueCountVO> result = new ArrayList<ECRFFieldStatusQueueCountVO>(queues.length);
		if (a != null) {
			Iterator<ECRFFieldStatusQueueCountVO> it = a.iterator();
			while (it.hasNext()) {
				ECRFFieldStatusQueueCountVO count = it.next();
				aMap.put(count.getQueue(),
						new Long[] { count.getTotal(), count.getInitial(), count.getUpdated(), count.getProposed(), count.getResolved(), count.getUnresolved() });
			}
		}
		if (b != null) {
			Iterator<ECRFFieldStatusQueueCountVO> it = b.iterator();
			while (it.hasNext()) {
				ECRFFieldStatusQueueCountVO count = it.next();
				bMap.put(count.getQueue(),
						new Long[] { count.getTotal(), count.getInitial(), count.getUpdated(), count.getProposed(), count.getResolved(), count.getUnresolved() });
			}
		}
		for (int i = 0; i < queues.length; i++) {
			if (!aMap.containsKey(queues[i])) {
				aMap.put(queues[i], new Long[] { 0l, 0l, 0l, 0l, 0l, 0l });
			}
			if (!bMap.containsKey(queues[i])) {
				bMap.put(queues[i], new Long[] { 0l, 0l, 0l, 0l, 0l, 0l });
			}
			ECRFFieldStatusQueueCountVO count = new ECRFFieldStatusQueueCountVO();
			count.setQueue(queues[i]);
			count.setTotal(aMap.get(queues[i])[0] + bMap.get(queues[i])[0]);
			count.setInitial(aMap.get(queues[i])[1] + bMap.get(queues[i])[1]);
			count.setUpdated(aMap.get(queues[i])[2] + bMap.get(queues[i])[2]);
			count.setProposed(aMap.get(queues[i])[3] + bMap.get(queues[i])[3]);
			count.setResolved(aMap.get(queues[i])[4] + bMap.get(queues[i])[4]);
			count.setUnresolved(aMap.get(queues[i])[5] + bMap.get(queues[i])[5]);
			result.add(count);
		}
		return result;
	}

	public static MassMailRecipientOutVO addMassMailRecipient(MassMailRecipientInVO newRecipient, Timestamp now, User user, MassMailDao massMailDao, ProbandDao probandDao,
			TrialDao trialDao,
			MassMailRecipientDao massMailRecipientDao, JournalEntryDao journalEntryDao) throws Exception {
		checkAddMassMailRecipientInput(newRecipient, massMailDao, probandDao, trialDao, massMailRecipientDao);
		if ((new MassMailRecipientCollisionFinder(massMailDao, massMailRecipientDao)).collides(newRecipient)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.MASS_MAIL_RECIPIENT_ALREADY_EXISTS, newRecipient.getProbandId().toString());
		}
		MassMailRecipient recipient = massMailRecipientDao.massMailRecipientInVOToEntity(newRecipient);
		recipient.setBeacon(CommonUtil.generateUUID());
		Proband proband = recipient.getProband();
		MassMail massMail = recipient.getMassMail();
		CoreUtil.modifyVersion(recipient, now, user);
		recipient = massMailRecipientDao.create(recipient);
		MassMailRecipientOutVO result = massMailRecipientDao.toMassMailRecipientOutVO(recipient);
		logSystemMessage(proband, result.getMassMail(), now, user, SystemMessageCodes.MASS_MAIL_RECIPIENT_CREATED, result, null, journalEntryDao);
		logSystemMessage(massMail, result.getProband(), now, user, SystemMessageCodes.MASS_MAIL_RECIPIENT_CREATED, result, null, journalEntryDao);
		return result;
	}

	public static ProbandListStatusEntryOutVO addProbandListStatusEntry(ProbandListEntry listEntry, Boolean signup, String reasonL10nKey, Object[] args, Timestamp realTimestamp,
			Long probandListStatusTypeId, ECRF ecrf, ECRFStatusType newState,
			Timestamp now, User user,
			ProbandDao probandDao, ProbandListEntryDao probandListEntryDao, ProbandListStatusEntryDao probandListStatusEntryDao, ProbandListStatusTypeDao probandListStatusTypeDao,
			TrialDao trialDao, VisitScheduleItemDao visitScheduleItemDao, MassMailDao massMailDao, MassMailRecipientDao massMailRecipientDao,
			JournalEntryDao journalEntryDao) throws Exception {
		if (L10nUtil.containsProbandListStatusReason(Locales.PROBAND_LIST_STATUS_ENTRY_REASON, reasonL10nKey)) {
			ProbandListStatusType statusType = null;
			if (probandListStatusTypeId != null) {
				statusType = CheckIDUtil.checkProbandListStatusTypeId(probandListStatusTypeId, probandListStatusTypeDao);
			} else {
				if (ecrf != null && newState != null && newState.isApplyEcrfProbandListStatus() && ecrf.getProbandListStatus() != null) {
					statusType = ecrf.getProbandListStatus();
				} else if (listEntry.getLastStatus() != null) {
					statusType = listEntry.getLastStatus().getStatus();
				}
			}
			if (statusType != null) {
				String reason = L10nUtil.getProbandListStatusReason(Locales.PROBAND_LIST_STATUS_ENTRY_REASON,
						reasonL10nKey, DefaultProbandListStatusReasons.DEFAULT_REASON, args);
				if (!statusType.isReasonRequired() || !CommonUtil.isEmptyString(reason)) {
					ProbandListStatusEntryInVO newProbandListStatusEntry = new ProbandListStatusEntryInVO();
					newProbandListStatusEntry.setListEntryId(listEntry.getId());
					newProbandListStatusEntry.setRealTimestamp(DateCalc.getMillisCleared(realTimestamp));
					newProbandListStatusEntry.setReason(reason);
					newProbandListStatusEntry.setStatusId(statusType.getId());
					return addProbandListStatusEntry(newProbandListStatusEntry, signup, now, user, false, false, probandDao, probandListEntryDao, probandListStatusEntryDao,
							probandListStatusTypeDao,
							trialDao, visitScheduleItemDao, massMailDao, massMailRecipientDao, journalEntryDao);
				}
			} else {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_STATUS_TYPE_REQUIRED);
			}
		}
		return null;
	}

	public static ProbandListStatusEntryOutVO addProbandListStatusEntry(ProbandListEntry listEntry, Boolean signup, String reasonL10nKey, Object[] args, Timestamp realTimestamp,
			Long probandListStatusTypeId,
			Timestamp now, User user,
			ProbandDao probandDao, ProbandListEntryDao probandListEntryDao, ProbandListStatusEntryDao probandListStatusEntryDao, ProbandListStatusTypeDao probandListStatusTypeDao,
			TrialDao trialDao, VisitScheduleItemDao visitScheduleItemDao, MassMailDao massMailDao, MassMailRecipientDao massMailRecipientDao,
			JournalEntryDao journalEntryDao) throws Exception {
		return addProbandListStatusEntry(listEntry, signup, reasonL10nKey, args, now, probandListStatusTypeId, null, null, now, user, probandDao, probandListEntryDao,
				probandListStatusEntryDao, probandListStatusTypeDao, trialDao, visitScheduleItemDao, massMailDao, massMailRecipientDao, journalEntryDao);
	}

	public static ProbandListStatusEntryOutVO addProbandListStatusEntry(ProbandListStatusEntryInVO newProbandListStatusEntry, Boolean signup, Timestamp now, User user,
			boolean logTrial,
			boolean logProband,
			ProbandDao probandDao, ProbandListEntryDao probandListEntryDao, ProbandListStatusEntryDao probandListStatusEntryDao, ProbandListStatusTypeDao probandListStatusTypeDao,
			TrialDao trialDao, VisitScheduleItemDao visitScheduleItemDao, MassMailDao massMailDao, MassMailRecipientDao massMailRecipientDao,
			JournalEntryDao journalEntryDao) throws Exception {
		checkAddProbandListStatusEntryInput(newProbandListStatusEntry, signup, trialDao, probandDao, probandListEntryDao, probandListStatusEntryDao, probandListStatusTypeDao,
				visitScheduleItemDao);
		ProbandListStatusEntry probandListStatusEntry = probandListStatusEntryDao.probandListStatusEntryInVOToEntity(newProbandListStatusEntry);
		CoreUtil.modifyVersion(probandListStatusEntry, now, user);
		probandListStatusEntry = probandListStatusEntryDao.create(probandListStatusEntry);
		ProbandListEntry listEntry = probandListStatusEntry.getListEntry();
		listEntry.setLastStatus(probandListStatusEntry);
		probandListEntryDao.update(listEntry);
		Iterator<MassMail> massMailsIt = massMailDao
				.findByTrialProbandListStatusTypeLocked(listEntry.getTrial().getId(), newProbandListStatusEntry.getStatusId(),
						new HashSet<Long>(newProbandListStatusEntry.getVisitScheduleItemIds()), false, null)
				.iterator();
		if (!massMailsIt.hasNext()) {
			massMailsIt = massMailDao
					.findByTrialProbandListStatusTypeLocked(listEntry.getTrial().getId(), newProbandListStatusEntry.getStatusId(),
							new HashSet<Long>(), false, null)
					.iterator();
		}
		while (massMailsIt.hasNext()) {
			MassMail massMail = massMailsIt.next();
			Proband proband = listEntry.getProband();
			if (massMail.getDepartment().equals(proband.getDepartment())) {
				addResetMassMailRecipient(massMail, proband, null, massMail.isProbandListStatusResend(), now, user, massMailDao, probandDao, trialDao,
						massMailRecipientDao, journalEntryDao);
			}
		}
		ProbandListStatusEntryOutVO result = probandListStatusEntryDao.toProbandListStatusEntryOutVO(probandListStatusEntry);
		if (logProband) {
			logSystemMessage(probandListStatusEntry.getListEntry().getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_STATUS_ENTRY_CREATED,
					result, null, journalEntryDao);
		}
		if (logTrial) {
			logSystemMessage(probandListStatusEntry.getListEntry().getTrial(), result.getListEntry().getProband(), now, user,
					SystemMessageCodes.PROBAND_LIST_STATUS_ENTRY_CREATED, result, null, journalEntryDao);
		}
		return result;
	}

	public static MassMailRecipientOutVO addResetMassMailRecipient(MassMail massMail, Proband proband, String token, boolean resend, Timestamp now, User user,
			MassMailDao massMailDao,
			ProbandDao probandDao,
			TrialDao trialDao,
			MassMailRecipientDao massMailRecipientDao, JournalEntryDao journalEntryDao) throws Exception {
		massMailDao.lock(massMail, LockMode.PESSIMISTIC_WRITE);
		MassMailRecipient recipient = massMailRecipientDao.findByMassMailProband(massMail.getId(), proband.getId());
		MassMailRecipientOutVO result = null;
		if (recipient == null) {
			MassMailRecipientInVO recipientIn = new MassMailRecipientInVO();
			recipientIn.setMassMailId(massMail.getId());
			recipientIn.setProbandId(proband.getId());
			recipientIn.setToken(token);
			checkAddMassMailRecipientInput(recipientIn, massMailDao, probandDao, trialDao, massMailRecipientDao);
			recipient = massMailRecipientDao.massMailRecipientInVOToEntity(recipientIn);
			recipient.setBeacon(CommonUtil.generateUUID());
			CoreUtil.modifyVersion(recipient, now, user);
			recipient = massMailRecipientDao.create(recipient);
			result = massMailRecipientDao.toMassMailRecipientOutVO(recipient);
			logSystemMessage(proband, result.getMassMail(), now, user, SystemMessageCodes.MASS_MAIL_RECIPIENT_CREATED, result, null, journalEntryDao);
			logSystemMessage(massMail, result.getProband(), now, user, SystemMessageCodes.MASS_MAIL_RECIPIENT_CREATED, result, null, journalEntryDao);
		} else if (resend || (token != null && !token.equals(recipient.getToken()))) {
			massMailRecipientDao.refresh(recipient, LockMode.PESSIMISTIC_WRITE);
			MassMailRecipientOutVO original = massMailRecipientDao.toMassMailRecipientOutVO(recipient);
			resetMassMailRecipient(recipient, original);
			if (token != null) {
				recipient.setToken(token);
			}
			CoreUtil.modifyVersion(recipient, recipient.getVersion(), now, user);
			massMailRecipientDao.update(recipient);
			result = massMailRecipientDao.toMassMailRecipientOutVO(recipient);
			logSystemMessage(recipient.getMassMail(), result.getProband(), now, user, SystemMessageCodes.MASS_MAIL_RECIPIENT_RESET, result, original, journalEntryDao);
			logSystemMessage(recipient.getProband(), result.getMassMail(), now, user, SystemMessageCodes.MASS_MAIL_RECIPIENT_RESET, result, original, journalEntryDao);
		}
		return result;
	}

	public static void addEcrfMassMailRecipients(ECRFStatusEntry statusEntry, Timestamp now, User user, MassMailDao massMailDao, ProbandDao probandDao, TrialDao trialDao,
			MassMailRecipientDao massMailRecipientDao, JournalEntryDao journalEntryDao, ECRFDao ecrfDao, VisitDao visitDao) throws Exception {
		ProbandListEntry listEntry = statusEntry.getListEntry();
		Proband proband = listEntry.getProband();
		ECRFOutVO ecrfVO = ecrfDao.toECRFOutVO(statusEntry.getEcrf());
		VisitOutVO visitVO = statusEntry.getVisit() != null ? visitDao.toVisitOutVO(statusEntry.getVisit()) : null;
		String token = ECRFDaoImpl.getUniqueEcrfName(ecrfVO, visitVO, statusEntry.getRepeatIndex());
		Iterator<MassMail> massMailsIt = statusEntry.getEcrf().getMassMails().iterator();
		while (massMailsIt.hasNext()) {
			MassMail massMail = massMailsIt.next();
			if (massMail.getStatus() != null && !massMail.getStatus().isLocked()) {
				if (statusEntry.getStatus() != null && massMail.getEcrfStates().contains(statusEntry.getStatus())) {
					addResetMassMailRecipient(massMail, proband, token, massMail.isEcrfStatusResend(), now, user, massMailDao, probandDao, trialDao, massMailRecipientDao,
							journalEntryDao);
				}
			}
		}
	}

	private static void appendCvStaffPath(StringBuilder staffPath, StaffOutVO staff, boolean first) {
		if (staff != null) {
			if (first || !staff.isPerson()) {
				if (staffPath.length() > 0) {
					staffPath.append(", ");
				}
				staffPath.append(CommonUtil.getCvStaffName(staff));
			}
			appendCvStaffPath(staffPath, staff.getParent(), false);
		}
	}

	public static void appendDistinctProbandContactColumnValues(Collection contactDetails,
			HashMap<String, Object> fieldRow,
			boolean aggregateContactDetails,
			String emailContactDetailsColumnName,
			String phoneContactDetailsColumnName) {
		Iterator<ProbandContactDetailValueOutVO> contactDetailsIt = contactDetails.iterator();
		String fieldKey;
		while (contactDetailsIt.hasNext()) {
			ProbandContactDetailValueOutVO contactDetailOutVO = contactDetailsIt.next();
			StringBuilder fieldValue;
			if (aggregateContactDetails) {
				if (contactDetailOutVO.getType().isEmail()) {
					fieldKey = emailContactDetailsColumnName;
				} else if (contactDetailOutVO.getType().isPhone()) {
					fieldKey = phoneContactDetailsColumnName;
				} else {
					continue;
				}
			} else {
				fieldKey = contactDetailOutVO.getType().getName();
			}
			if (fieldRow.containsKey(fieldKey)) {
				fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
			} else {
				fieldValue = new StringBuilder();
			}
			if (fieldValue.length() > 0) {
				fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
			}
			fieldValue.append(contactDetailOutVO.getValue());
			fieldRow.put(fieldKey, fieldValue.toString());
		}
	}

	public static void appendDistinctProbandAddressColumnValues(Collection addresses,
			HashMap<String, Object> fieldRow,
			boolean aggregateAddresses,
			String streetsColumnName,
			String provincesColumnName,
			String zipCodesColumnName,
			String cityNamesColumnName) {
		Iterator<ProbandAddressOutVO> addressesIt = addresses.iterator();
		String fieldKey;
		while (addressesIt.hasNext()) {
			ProbandAddressOutVO addressOutVO = addressesIt.next();
			StringBuilder fieldValue;
			if (aggregateAddresses) {
				fieldKey = streetsColumnName;
				if (fieldRow.containsKey(fieldKey)) {
					fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
				} else {
					fieldValue = new StringBuilder();
				}
				if (fieldValue.length() > 0) {
					fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
				}
				fieldValue
						.append(CommonUtil.getStreetString(addressOutVO.getStreetName(), addressOutVO.getHouseNumber(), addressOutVO.getEntrance(), addressOutVO.getDoorNumber()));
				fieldRow.put(fieldKey, fieldValue.toString());
				fieldKey = provincesColumnName;
				if (fieldRow.containsKey(fieldKey)) {
					fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
				} else {
					fieldValue = new StringBuilder();
				}
				if (fieldValue.length() > 0) {
					fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
				}
				fieldValue.append(addressOutVO.getProvince());
				fieldRow.put(fieldKey, fieldValue.toString());
				fieldKey = zipCodesColumnName;
				if (fieldRow.containsKey(fieldKey)) {
					fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
				} else {
					fieldValue = new StringBuilder();
				}
				if (fieldValue.length() > 0) {
					fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
				}
				fieldValue.append(addressOutVO.getZipCode());
				fieldRow.put(fieldKey, fieldValue.toString());
				fieldKey = cityNamesColumnName;
				if (fieldRow.containsKey(fieldKey)) {
					fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
				} else {
					fieldValue = new StringBuilder();
				}
				if (fieldValue.length() > 0) {
					fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
				}
				fieldValue.append(addressOutVO.getCityName());
				fieldRow.put(fieldKey, fieldValue.toString());
			} else {
				fieldKey = addressOutVO.getType().getName();
				if (fieldRow.containsKey(fieldKey)) {
					fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
				} else {
					fieldValue = new StringBuilder();
				}
				if (fieldValue.length() > 0) {
					fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
				}
				fieldValue.append(addressOutVO.getName());
				fieldRow.put(fieldKey, fieldValue.toString());
			}
		}
	}

	public static void applyLogonLimitations(PasswordInVO password) {
		password.setExpires(Settings.getBoolean(SettingCodes.LOGON_EXPIRES, Settings.Bundle.SETTINGS, false));
		password.setProlongable(password.isExpires() ? Settings.getBoolean(SettingCodes.LOGON_PROLONGABLE, Settings.Bundle.SETTINGS, true) : false);
		password.setValidityPeriod(password.isExpires() ? Settings.getVariablePeriod(SettingCodes.LOGON_VALIDITY_PERIOD, Settings.Bundle.SETTINGS, VariablePeriod.EXPLICIT) : null);
		password.setValidityPeriodDays(VariablePeriod.EXPLICIT.equals(password.getValidityPeriod()) ? Settings.getLongNullable(SettingCodes.LOGON_VALIDITY_PERIOD_DAYS,
				Settings.Bundle.SETTINGS, null) : null);
		password.setLimitLogons(Settings.getBoolean(SettingCodes.LOGON_LIMIT_LOGONS, Settings.Bundle.SETTINGS, false));
		password.setMaxSuccessfulLogons(password.isLimitLogons() ? Settings.getLongNullable(SettingCodes.LOGON_MAX_SUCCESSFUL_LOGONS, Settings.Bundle.SETTINGS, null) : null);
		password.setLimitWrongPasswordAttempts(Settings.getBoolean(SettingCodes.LOGON_LIMIT_WRONG_PASSWORD_ATTEMPTS, Settings.Bundle.SETTINGS, false));
		password.setMaxWrongPasswordAttemptsSinceLastSuccessfulLogon(password.isLimitWrongPasswordAttempts() ? Settings.getLongNullable(
				SettingCodes.LOGON_MAX_WRONG_PASSWORD_ATTEMPTS_SINCE_LAST_SUCCESSFUL_LOGON, Settings.Bundle.SETTINGS, null) : null);
		password.setEnable2fa(Settings.getBoolean(SettingCodes.LOGON_ENABLE2FA, Settings.Bundle.SETTINGS, false));
		password.setOtpType(password.isEnable2fa() ? Settings.getOtpAuthenticatorType(SettingCodes.LOGON_OTP_AUTHENTICATOR, Settings.Bundle.SETTINGS, null) : null);
	}

	public static void applyLogonLimitations(PasswordInVO password, Password lastPassword) {
		password.setExpires(lastPassword.isExpires());
		password.setProlongable(password.isExpires() ? lastPassword.isProlongable() : false);
		password.setValidityPeriod(password.isExpires() ? lastPassword.getValidityPeriod() : null);
		password.setValidityPeriodDays(VariablePeriod.EXPLICIT.equals(password.getValidityPeriod()) ? lastPassword.getValidityPeriodDays() : null);
		if (lastPassword.isProlongable()) {
			password.setLimitLogons(false);
			password.setMaxSuccessfulLogons(null);
		} else {
			password.setLimitLogons(lastPassword.isLimitLogons());
			password.setMaxSuccessfulLogons(password.isLimitLogons() ? lastPassword.getMaxSuccessfulLogons() : null);
		}
		password.setLimitWrongPasswordAttempts(lastPassword.isLimitWrongPasswordAttempts());
		password.setMaxWrongPasswordAttemptsSinceLastSuccessfulLogon(
				password.isLimitWrongPasswordAttempts() ? lastPassword.getMaxWrongPasswordAttemptsSinceLastSuccessfulLogon() : null);
		password.setEnable2fa(lastPassword.isEnable2fa());
		password.setOtpType(lastPassword.getOtpType());
	}

	public static void applyOneTimeLogonLimitation(PasswordInVO password) {
		password.setLimitLogons(true);
		password.setMaxSuccessfulLogons(1L);
	}

	public static String aspSubstanceIDsToString(Collection<Long> aspSubstanceIds, AspSubstanceDao aspSubstanceDao) {
		Collection<AspSubstanceVO> result = new ArrayList<AspSubstanceVO>(aspSubstanceIds.size());
		Iterator<Long> it = aspSubstanceIds.iterator();
		while (it.hasNext()) {
			result.add(aspSubstanceDao.toAspSubstanceVO(aspSubstanceDao.load(it.next())));
		}
		return CommonUtil.aspSubstanceVOCollectionToString(result);
	}

	public static void cancelNotifications(Collection<Notification> notifications, NotificationDao notificationDao,
			org.phoenixctms.ctsms.enumeration.NotificationType notificationType)
			throws Exception {
		Iterator<Notification> notificationsIt = notifications.iterator();
		while (notificationsIt.hasNext()) {
			Notification notification = notificationsIt.next();
			if (!notification.isObsolete() && (notificationType == null || notificationType.equals(notification.getType().getType()))) {
				notification.setObsolete(true);
				notificationDao.update(notification);
			}
		}
	}

	private static void checkAddCourseParticipationStatusEntryInputFile(byte[] data, String mimeType, String fileName, CourseParticipationStatusType statusType,
			MimeTypeDao mimeTypeDao) throws ServiceException {
		if (data == null || data.length == 0) {
			if (statusType.isFileRequired()) { //course.isCertificate() && 
				throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_FILE_REQUIRED);
			} else {
				if (mimeType != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_FILE_MIME_TYPE_NOT_NULL);
				}
				if (fileName != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_FILE_NAME_NOT_NULL);
				}
			}
		} else {
			Integer dataFileSizeLimit = Settings.getIntNullable(SettingCodes.COURSE_PARTICIPATION_FILE_SIZE_LIMIT, Bundle.SETTINGS,
					DefaultSettings.COURSE_PARTICIPATION_FILE_SIZE_LIMIT);
			if (dataFileSizeLimit != null && data.length > dataFileSizeLimit) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_FILE_SIZE_LIMIT_EXCEEDED,
						CommonUtil.humanReadableByteCount(dataFileSizeLimit, CoreUtil.getUser().getDecimalSeparator()));
			}
			if (mimeType == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_FILE_MIME_TYPE_REQUIRED);
			}
			Iterator<MimeType> it = mimeTypeDao.findByMimeTypeModule(mimeType, FileModule.COURSE_CERTIFICATE).iterator();
			if (!it.hasNext()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_FILE_MIME_TYPE_UNKNOWN, mimeType);
			}
			if (CommonUtil.isEmptyString(fileName)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_FILE_NAME_REQUIRED);
			}
		}
	}

	public static void checkAddCourseParticipationStatusEntryInput(CourseParticipationStatusEntryInVO courseParticipationIn, boolean admin, Boolean selfRegistration,
			StaffDao staffDao, CourseDao courseDao, CvSectionDao cvSectionDao, TrainingRecordSectionDao trainingRecordSectionDao,
			CourseParticipationStatusTypeDao courseParticipationStatusTypeDao,
			CourseParticipationStatusEntryDao courseParticipationStatusEntryDao,
			MimeTypeDao mimeTypeDao) throws ServiceException {
		// referential checks
		Staff staff = CheckIDUtil.checkStaffId(courseParticipationIn.getStaffId(), staffDao);
		Course course = CheckIDUtil.checkCourseId(courseParticipationIn.getCourseId(), courseDao, LockMode.PESSIMISTIC_WRITE);
		if (courseParticipationIn.getCvSectionId() != null) {
			CheckIDUtil.checkCvSectionId(courseParticipationIn.getCvSectionId(), cvSectionDao);
		}
		if (courseParticipationIn.getTrainingRecordSectionId() != null) {
			CheckIDUtil.checkTrainingRecordSectionId(courseParticipationIn.getTrainingRecordSectionId(), trainingRecordSectionDao);
		}
		CourseParticipationStatusType state = CheckIDUtil.checkCourseParticipationStatusTypeId(courseParticipationIn.getStatusId(), courseParticipationStatusTypeDao);
		// other input checks
		if (!staff.isPerson()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_STAFF_NOT_PERSON);
		}
		if (selfRegistration != null && selfRegistration.booleanValue() != course.isSelfRegistration()) {
			throw L10nUtil.initServiceException(selfRegistration ? ServiceExceptionCodes.COURSE_PARTICIPATION_COURSE_SELF_REGISTRATION
					: ServiceExceptionCodes.COURSE_PARTICIPATION_COURSE_ADMIN_REGISTRATION);
		}
		if (courseParticipationIn.getShowTrainingRecord() && !course.isShowTrainingRecordPreset()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_SHOW_TRAINING_RECORD_PRESET_DISABLED);
		}
		if (courseParticipationIn.getShowTrainingRecord() && courseParticipationIn.getTrainingRecordSectionId() == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_TRAINING_RECORD_SECTION_REQUIRED);
		}
		if (!courseParticipationIn.getShowTrainingRecord() && courseParticipationIn.getShowCommentTrainingRecord()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_SHOW_TRAINING_RECORD_DISABLED);
		}
		if (courseParticipationIn.getShowCv() && !course.isShowCvPreset()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_SHOW_CV_PRESET_DISABLED);
		}
		if (courseParticipationIn.getShowCv() && courseParticipationIn.getCvSectionId() == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_CV_SECTION_REQUIRED);
		}
		if (!courseParticipationIn.getShowCv() && courseParticipationIn.getShowCommentCv()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_SHOW_CV_DISABLED);
		}
		if (courseParticipationStatusEntryDao.getStaffCourseStatusCount(courseParticipationIn.getStaffId(), courseParticipationIn.getCourseId(), null) > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_ALREADY_PARTICIPATING, CommonUtil.staffOutVOToString(staffDao.toStaffOutVO(staff)));
		}
		if (course.isSelfRegistration() && !admin) {
			if (course.getMaxNumberOfParticipants() != null
					&& courseParticipationStatusEntryDao.getStaffCourseStatusCount(null, courseParticipationIn.getCourseId(), null) >= course.getMaxNumberOfParticipants()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_MAX_NUMBER_OF_PARTICIPANTS_EXCEEDED, course.getMaxNumberOfParticipants());
			}
			if (course.getParticipationDeadline() != null && course.getParticipationDeadline().compareTo(CommonUtil.dateToTimestamp(new Date())) < 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_DEADLINE_EXCEEDED);
			}
		}
		boolean validState = false;
		Iterator<CourseParticipationStatusType> statesIt = courseParticipationStatusTypeDao.findInitialStates(admin, course.isSelfRegistration()).iterator();
		while (statesIt.hasNext()) {
			if (state.equals(statesIt.next())) {
				validState = true;
				break;
			}
		}
		if (!validState) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_INVALID_INITIAL_PARTICIPATION_STATUS_TYPE,
					L10nUtil.getCourseParticipationStatusTypeName(Locales.USER, state.getNameL10nKey()));
		}
		checkAddCourseParticipationStatusEntryInputFile(courseParticipationIn.getDatas(), courseParticipationIn.getMimeType(), courseParticipationIn.getFileName(), state,
				mimeTypeDao);
	}

	private static void checkAddMassMailRecipientInput(MassMailRecipientInVO massMailRecipientIn, MassMailDao massMailDao, ProbandDao probandDao, TrialDao trialDao,
			MassMailRecipientDao massMailRecipientDao) throws ServiceException {
		// lock the mass mail before its locked status is checked; the collision finder locked it only afterwards:
		MassMail massMail = CheckIDUtil.checkMassMailId(massMailRecipientIn.getMassMailId(), massMailDao, LockMode.PESSIMISTIC_WRITE);
		checkMassMailLocked(massMail);
		Proband proband = CheckIDUtil.checkProbandId(massMailRecipientIn.getProbandId(), probandDao);
		checkProbandLocked(proband);
	}

	private static void checkAddProbandListStatusEntryInput(ProbandListStatusEntryInVO probandListStatusEntryIn, Boolean signup,
			TrialDao trialDao, ProbandDao probandDao, ProbandListEntryDao probandListEntryDao, ProbandListStatusEntryDao probandListStatusEntryDao,
			ProbandListStatusTypeDao probandListStatusTypeDao, VisitScheduleItemDao visitScheduleItemDao)
			throws ServiceException {
		// referential checks
		ProbandListEntry probandListEntry = CheckIDUtil.checkProbandListEntryId(probandListStatusEntryIn.getListEntryId(), probandListEntryDao);
		ProbandListStatusEntry lastStatus = probandListEntry.getLastStatus();
		ProbandListStatusType state = CheckIDUtil.checkProbandListStatusTypeId(probandListStatusEntryIn.getStatusId(), probandListStatusTypeDao);
		checkTrialLocked(probandListEntry.getTrial());
		checkProbandLocked(probandListEntry.getProband());
		boolean validState = false;
		if (lastStatus == null) {
			Iterator<ProbandListStatusType> statesIt = probandListStatusTypeDao.findInitialStates(signup, probandListEntry.getProband().isPerson()).iterator();
			while (statesIt.hasNext()) {
				if (state.equals(statesIt.next())) {
					validState = true;
					break;
				}
			}
			if (!validState) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_INITIAL_PROBAND_LIST_STATUS_TYPE,
						L10nUtil.getProbandListStatusTypeName(Locales.USER, state.getNameL10nKey()));
			}
		} else {
			ProbandListStatusType lastState = lastStatus.getStatus();
			Iterator<ProbandListStatusType> statesIt = probandListStatusTypeDao.findTransitions(lastState.getId()).iterator();
			while (statesIt.hasNext()) {
				if (state.equals(statesIt.next())) {
					validState = true;
					break;
				}
			}
			if (!validState) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_NEW_PROBAND_LIST_STATUS_TYPE,
						L10nUtil.getProbandListStatusTypeName(Locales.USER, state.getNameL10nKey()));
			}
			if (probandListStatusEntryIn.getRealTimestamp().compareTo(lastStatus.getRealTimestamp()) < 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_STATUS_REAL_DATE_LESS_THAN_LAST_DATE);
			}
		}
		if (signup != null && state.isSignup() && !probandListEntry.getTrial().isSignupProbandList()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_SIGNUP_DISABLED);
		}
		String reason = probandListStatusEntryIn.getReason();
		if (CommonUtil.isEmptyString(reason) && state.isReasonRequired()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_STATUS_ENTRY_REASON_REQUIRED);
		}
		Collection<Long> visitScheduleItemIds = probandListStatusEntryIn.getVisitScheduleItemIds();
		if (visitScheduleItemIds != null && visitScheduleItemIds.size() > 0) {
			//visitScheduleItemVOs = new ArrayList<VisitScheduleItemOutVO>(visitScheduleItemIds.size());
			Iterator<Long> it = visitScheduleItemIds.iterator();
			HashSet<Long> dupeCheck = new HashSet<Long>(visitScheduleItemIds.size());
			while (it.hasNext()) {
				Long id = it.next();
				if (id == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_STATUS_ENTRY_VISIT_SCHEDULE_ITEM_ID_IS_NULL);
				}
				VisitScheduleItem visitScheduleItem = CheckIDUtil.checkVisitScheduleItemId(id, visitScheduleItemDao);
				VisitScheduleItemOutVO visitScheduleItemVO = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
				if (!dupeCheck.add(visitScheduleItem.getId())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_STATUS_ENTRY_DUPLICATE_VISIT_SCHEDULE_ITEM,
							visitScheduleItemVO.getName());
				}
				if (!probandListEntry.getTrial().equals(visitScheduleItem.getTrial())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_STATUS_ENTRY_WRONG_VISIT_SCHEDULE_ITEM,
							visitScheduleItemVO.getName(),
							CommonUtil.trialOutVOToString(trialDao.toTrialOutVO(probandListEntry.getTrial())));
				}
				//visitScheduleItemVOs.add(visitScheduleItemVO);
			}
		}
		if ((new ProbandListStatusEntryCollisionFinder(probandDao, probandListEntryDao, probandListStatusEntryDao)).collides(probandListStatusEntryIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_PROBAND_BLOCKED, probandListEntry.getProband().getId().toString());
		}
	}

	public static void checkInputFieldBooleanValue(InputField inputField, boolean optional, boolean booleanValue, InputFieldDao inputFieldDao) throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (InputFieldType.CHECKBOX.equals(fieldType)) {
				} else if (booleanValue == true) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_BOOLEAN_VALUE_NOT_FALSE,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	public static void checkInputFieldDateValue(InputField inputField, boolean optional, Date dateValue, InputFieldDao inputFieldDao) throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (InputFieldType.DATE.equals(fieldType)) {
					if (!optional && dateValue == null) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_REQUIRED,
								CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
					}
					if (dateValue != null) {
						Date minDate = inputField.getMinDate();
						if (minDate != null && DateCalc.getStartOfDay(minDate).compareTo(DateCalc.getStartOfDay(dateValue)) > 0) {
							throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
						}
						Date maxDate = inputField.getMaxDate();
						if (maxDate != null && DateCalc.getStartOfDay(maxDate).compareTo(DateCalc.getStartOfDay(dateValue)) < 0) {
							throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
						}
					}
				} else if (dateValue != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_DATE_VALUE_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	/**
	 * The unit of a value: only for the field types with units, one of the input field, and required with several units. An unchanged value that was
	 * stored without a unit stays without.
	 */
	public static void checkInputFieldUnit(InputField inputField, Long unitId, String textValue, Long longValue, Double floatValue, InputFieldValue originalValue,
			InputFieldDao inputFieldDao, InputFieldUnitDao inputFieldUnitDao) throws ServiceException {
		if (inputField != null && inputField.getFieldType() != null) {
			if (unitId != null) {
				if (!InputFieldUnits.isUnitType(inputField.getFieldType())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
				InputFieldUnit unit = CheckIDUtil.checkInputFieldUnitId(unitId, inputFieldUnitDao);
				if (!inputField.equals(unit.getField())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_WRONG_FIELD,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)), inputFieldUnitDao.toLightInputFieldUnitOutVO(unit).getName());
				}
			} else if (InputFieldUnits.hasValue(inputField, textValue, longValue, floatValue) && InputFieldUnits.getUnits(inputField).size() > 1
					&& !(originalValue != null && originalValue.getUnit() == null
							&& InputFieldUnits.isValueUnchanged(inputField, textValue, longValue, floatValue, originalValue))) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNIT_REQUIRED,
						CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
			}
		}
	}

	private static void checkInputFieldLimits(InputField inputField, InputFieldUnit unit, boolean withinLimits, InputFieldDao inputFieldDao) throws ServiceException {
		if (!withinLimits) {
			InputFieldOutVO inputFieldVO = inputFieldDao.toInputFieldOutVO(inputField);
			LightInputFieldUnitOutVO unitVO = unit != null ? CommonUtil.getInputFieldUnit(inputFieldVO, unit.getId()) : null;
			if (unitVO != null) {
				throw L10nUtil.initServiceException(MessageFormat.format(INPUT_FIELD_VALIDATION_ERROR_MESSAGE, CommonUtil.inputFieldOutVOToString(inputFieldVO),
						unitVO.getValidationErrorMsg()));
			}
			throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldVO));
		}
	}

	/**
	 * The unit's limits count if it has any, otherwise those of the input field. The number of decimals is not checked for the value already stored.
	 */
	public static void checkInputFieldFloatValue(InputField inputField, boolean optional, Double floatValue, Long unitId, InputFieldValue originalValue,
			InputFieldDao inputFieldDao) throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (InputFieldType.FLOAT.equals(fieldType)) {
					if (!optional && floatValue == null) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_REQUIRED,
								CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
					}
					if (floatValue != null) {
						InputFieldUnit limitsUnit = InputFieldUnits.getEffectiveUnit(inputField, unitId);
						if (limitsUnit != null && !InputFieldUnits.hasLimits(limitsUnit)) {
							limitsUnit = null;
						}
						Double lowerLimit = limitsUnit != null ? limitsUnit.getFloatLowerLimit() : inputField.getFloatLowerLimit();
						Double upperLimit = limitsUnit != null ? limitsUnit.getFloatUpperLimit() : inputField.getFloatUpperLimit();
						checkInputFieldLimits(inputField, limitsUnit, (lowerLimit == null || lowerLimit.compareTo(floatValue) <= 0)
								&& (upperLimit == null || upperLimit.compareTo(floatValue) >= 0), inputFieldDao);
						if (InputFieldUnits.exceedsPrecision(floatValue, inputField.getFloatPrecision())
								&& !(originalValue != null && floatValue.equals(originalValue.getFloatValue()))) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FLOAT_VALUE_PRECISION_EXCEEDED,
									CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)), inputField.getFloatPrecision());
						}
					}
				} else if (floatValue != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FLOAT_VALUE_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	public static void checkInputFieldInkValue(InputField inputField, boolean optional, byte[] inkValue, InputFieldDao inputFieldDao) throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (InputFieldType.SKETCH.equals(fieldType)) {
					if (!optional && (inkValue == null || inkValue.length == 0)) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_REQUIRED,
								CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
					}
				} else if (inkValue != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_INK_VALUE_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	public static void checkInputFieldFileValue(InputField inputField, boolean optional, Long fileValueId, FileContentInVO fileValue, InputFieldValue originalValue,
			InputFieldDao inputFieldDao, MimeTypeDao mimeTypeDao) throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (InputFieldType.FILE.equals(fieldType)) {
					if (fileValue != null) {
						if (fileValue.getDatas() == null || fileValue.getDatas().length == 0) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_VALUE_EMPTY,
									CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
						}
						if (CommonUtil.isEmptyString(fileValue.getFileName())) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_VALUE_NAME_REQUIRED,
									CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
						}
						if (mimeTypeDao.getCount(fileValue.getMimeType(), FileModule.INPUT_FIELD_VALUE_FILE) == 0) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.UNKNOWN_MIME_TYPE, fileValue.getMimeType(), FileModule.INPUT_FIELD_VALUE_FILE);
						}
						// the allowed file types are kept, but not honoured for photo capture fields, which accept any image type instead:
						Collection<MimeType> allowedMimeTypes;
						if (Boolean.TRUE.equals(inputField.getPhoto())) {
							allowedMimeTypes = null;
							boolean image = false;
							Iterator<MimeType> it = mimeTypeDao.findByMimeTypeModule(fileValue.getMimeType(), FileModule.INPUT_FIELD_VALUE_FILE).iterator();
							while (it.hasNext()) {
								if (it.next().isImage()) {
									image = true;
									break;
								}
							}
							if (!image) {
								throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_VALUE_MIME_TYPE_NOT_ALLOWED,
										CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)), fileValue.getMimeType());
							}
						} else {
							allowedMimeTypes = inputField.getAllowedMimeTypes();
						}
						if (allowedMimeTypes != null && allowedMimeTypes.size() > 0) {
							boolean allowed = false;
							Iterator<MimeType> it = allowedMimeTypes.iterator();
							while (it.hasNext()) {
								if (it.next().getMimeType().equals(fileValue.getMimeType())) {
									allowed = true;
									break;
								}
							}
							if (!allowed) {
								throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_VALUE_MIME_TYPE_NOT_ALLOWED,
										CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)), fileValue.getMimeType());
							}
						}
						Integer fileSizeLimit = Settings.getIntNullable(SettingCodes.INPUT_FIELD_FILE_VALUE_SIZE_LIMIT, Bundle.SETTINGS,
								DefaultSettings.INPUT_FIELD_FILE_VALUE_SIZE_LIMIT);
						if (fileSizeLimit != null && fileValue.getDatas().length > fileSizeLimit) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_VALUE_SIZE_LIMIT_EXCEEDED,
									CommonUtil.humanReadableByteCount(fileSizeLimit, CoreUtil.getUser().getDecimalSeparator()));
						}
					} else if (fileValueId != null) {
						File originalFile = originalValue != null ? originalValue.getFileValue() : null;
						if (originalFile == null || !originalFile.getId().equals(fileValueId)) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_VALUE_ID_INVALID,
									CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)), fileValueId.toString());
						}
					} else if (!optional) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_REQUIRED,
								CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
					}
				} else if (fileValue != null || fileValueId != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_VALUE_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	public static File createInputFieldValueFile(FileContentInVO fileContent, Timestamp now, User user, FileDao fileDao, MimeTypeDao mimeTypeDao) throws Exception {
		FileInVO fileIn = new FileInVO();
		fileIn.setModule(FileModule.INPUT_FIELD_VALUE_FILE);
		fileIn.setLogicalPath(CommonUtil.LOGICAL_PATH_SEPARATOR);
		fileIn.setActive(true);
		fileIn.setPublicFile(false);
		File file = fileDao.fileInVOToEntity(fileIn);
		CoreUtil.modifyVersion(file, now, user);
		file.setContentType(mimeTypeDao.findByMimeTypeModule(fileContent.getMimeType(), FileModule.INPUT_FIELD_VALUE_FILE).iterator().next());
		file.setExternalFile(false);
		file.setExternalFileName(null);
		if (CommonUtil.getUseFileEncryption(FileModule.INPUT_FIELD_VALUE_FILE)) {
			CipherText cipherText = CryptoUtil.encrypt(fileContent.getDatas());
			file.setDataIv(cipherText.getIv());
			file.setData(cipherText.getCipherText());
			cipherText = CryptoUtil.encryptValue(fileContent.getFileName());
			file.setFileNameIv(cipherText.getIv());
			file.setEncryptedFileName(cipherText.getCipherText());
			file.setFileNameHash(CryptoUtil.hashForSearch(SearchHashColumn.FILE_FILE_NAME, fileContent.getFileName()));
			file.setFileName(null);
		} else {
			file.setFileName(fileContent.getFileName());
			file.setData(fileContent.getDatas());
		}
		file.setMd5(CommonUtil.getHex(MessageDigest.getInstance("MD5").digest(fileContent.getDatas())));
		file.setSize(fileContent.getDatas().length);
		return fileDao.create(file);
	}

	public static File getInputFieldValueFile(InputFieldValue value) throws ServiceException {
		File file = value != null ? value.getFileValue() : null;
		if (file == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_NO_FILE);
		}
		return file;
	}

	public static void removeOrphanInputFieldValueFile(File file, InputFieldValueDao inputFieldValueDao, FileDao fileDao) throws Exception {
		if (file != null && inputFieldValueDao.getFileValueCount(file.getId()) == 0l) {
			fileDao.remove(file);
		}
	}

	public static void setEcrfPDFFileValueImageDataMap(EcrfPDFPainter painter,
			HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>> valueVOMap,
			HashMap<Long, Collection<ProbandListEntryTagValueOutVO>> listEntryTagValuesVOMap, boolean blank, FileDao fileDao) throws Exception {
		if (!blank && Settings.getBoolean(EcrfPDFSettingCodes.RENDER_FILE_IMAGES, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.RENDER_FILE_IMAGES)) {
			FileValueImageDataProvider fileValueImageData = new FileValueImageDataProvider(fileDao);
			Iterator<HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>> listEntryEcrfVisitValuesIt = valueVOMap.values().iterator();
			while (listEntryEcrfVisitValuesIt.hasNext()) {
				Iterator<HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>> ecrfVisitValuesIt = listEntryEcrfVisitValuesIt.next().values().iterator();
				while (ecrfVisitValuesIt.hasNext()) {
					Iterator<HashMap<Long, Collection<ECRFFieldValueOutVO>>> visitValuesIt = ecrfVisitValuesIt.next().values().iterator();
					while (visitValuesIt.hasNext()) {
						Iterator<Collection<ECRFFieldValueOutVO>> repeatValuesIt = visitValuesIt.next().values().iterator();
						while (repeatValuesIt.hasNext()) {
							Iterator<ECRFFieldValueOutVO> valuesIt = repeatValuesIt.next().iterator();
							while (valuesIt.hasNext()) {
								fileValueImageData.add(valuesIt.next().getFileValue());
							}
						}
					}
				}
			}
			Iterator<Collection<ProbandListEntryTagValueOutVO>> listEntryTagValuesIt = listEntryTagValuesVOMap.values().iterator();
			while (listEntryTagValuesIt.hasNext()) {
				Iterator<ProbandListEntryTagValueOutVO> valuesIt = listEntryTagValuesIt.next().iterator();
				while (valuesIt.hasNext()) {
					fileValueImageData.add(valuesIt.next().getFileValue());
				}
			}
			painter.setFileValueImageData(fileValueImageData);
		}
	}

	public static void checkInputFieldLongValue(InputField inputField, boolean optional, Long longValue, Long unitId, InputFieldDao inputFieldDao) throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (InputFieldType.INTEGER.equals(fieldType)) {
					if (!optional && longValue == null) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_REQUIRED,
								CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
					}
					if (longValue != null) {
						InputFieldUnit limitsUnit = InputFieldUnits.getEffectiveUnit(inputField, unitId);
						if (limitsUnit != null && !InputFieldUnits.hasLimits(limitsUnit)) {
							limitsUnit = null;
						}
						Long lowerLimit = limitsUnit != null ? limitsUnit.getLongLowerLimit() : inputField.getLongLowerLimit();
						Long upperLimit = limitsUnit != null ? limitsUnit.getLongUpperLimit() : inputField.getLongUpperLimit();
						checkInputFieldLimits(inputField, limitsUnit, (lowerLimit == null || lowerLimit.compareTo(longValue) <= 0)
								&& (upperLimit == null || upperLimit.compareTo(longValue) >= 0), inputFieldDao);
					}
				} else if (longValue != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_LONG_VALUE_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	private static void checkInputFieldSelectionMatrix(InputField inputField, boolean optional, Collection<Long> selectionSetValueIds,
			InputFieldDao inputFieldDao, InputFieldSelectionSetValueDao selectionSetValueDao) throws ServiceException {
		boolean empty = selectionSetValueIds == null || selectionSetValueIds.size() == 0;
		if (optional && empty) {
			return;
		}
		LinkedHashMap<String, InputFieldSelectionSetValue> rows = new LinkedHashMap<String, InputFieldSelectionSetValue>();
		HashMap<String, Integer> rowCounts = new HashMap<String, Integer>();
		Iterator<InputFieldSelectionSetValue> fieldSelectionSetValuesIt = inputField.getSelectionSetValues().iterator();
		while (fieldSelectionSetValuesIt.hasNext()) {
			InputFieldSelectionSetValue selectionSetValue = fieldSelectionSetValuesIt.next();
			if (!rows.containsKey(selectionSetValue.getRowL10nKey())) {
				rows.put(selectionSetValue.getRowL10nKey(), selectionSetValue);
				rowCounts.put(selectionSetValue.getRowL10nKey(), 0);
			}
		}
		if (!empty) {
			Iterator<Long> it = selectionSetValueIds.iterator();
			while (it.hasNext()) {
				InputFieldSelectionSetValue selectionSetValue = CheckIDUtil.checkInputFieldSelectionSetValueId(it.next(), selectionSetValueDao);
				if (!inputField.equals(selectionSetValue.getField())) {
					InputFieldSelectionSetValueOutVO selectionSetValueVO = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SELECTION_SET_VALUE_WRONG_FIELD,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)), selectionSetValueVO.getName());
				}
				String row = selectionSetValue.getRowL10nKey();
				rowCounts.put(row, (rowCounts.containsKey(row) ? rowCounts.get(row) : 0) + 1);
			}
		}
		Integer minSelections = inputField.getMinSelections();
		Integer maxSelections = inputField.getMaxSelections();
		Iterator<Entry<String, InputFieldSelectionSetValue>> rowsIt = rows.entrySet().iterator();
		while (rowsIt.hasNext()) {
			Entry<String, InputFieldSelectionSetValue> row = rowsIt.next();
			int count = rowCounts.get(row.getKey());
			if (!optional && count == 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_MATRIX_ROW_SELECTION_REQUIRED,
						CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)),
						InputFieldSelectionSetValueGraph.getInputFieldSelectionSetValueRow(row.getValue()));
			}
			if (InputFieldType.SELECT_MATRIX_ONE.equals(inputField.getFieldType())) {
				if (count > 1) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_MATRIX_ROW_SINGLE_SELECTION_REQUIRED,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)),
							InputFieldSelectionSetValueGraph.getInputFieldSelectionSetValueRow(row.getValue()));
				}
			} else {
				if ((minSelections != null && minSelections.compareTo(count) > 0)
						|| (maxSelections != null && maxSelections.compareTo(count) < 0)) {
					throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	public static void checkInputFieldSelectionSetValues(InputField inputField, boolean optional, Collection<Long> selectionSetValueIds,
			InputFieldDao inputFieldDao, InputFieldSelectionSetValueDao selectionSetValueDao) throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (isLoadSelectionSet(fieldType)) {
					if (!optional && (selectionSetValueIds == null || selectionSetValueIds.size() == 0)) {
						if (!InputFieldType.SKETCH.equals(fieldType) || selectionSetValueDao.getCount(inputField.getId()) > 0) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SELECTION_REQUIRED,
									CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
						}
					}
					if (selectionSetValueIds != null && selectionSetValueIds.size() > 0) {
						if (InputFieldType.SELECT_ONE_DROPDOWN.equals(fieldType) || InputFieldType.SELECT_ONE_RADIO_H.equals(fieldType)
								|| InputFieldType.SELECT_ONE_RADIO_V.equals(fieldType)) {
							if (selectionSetValueIds.size() != 1) {
								throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SINGLE_SELECTION_REQUIRED,
										CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
							}
						} else if (isInputFieldTypeSelectMatrix(fieldType)) {
							// checked per row below
						} else {
							Integer minSelections = inputField.getMinSelections();
							if (minSelections != null && minSelections.compareTo(selectionSetValueIds.size()) > 0) {
								throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
							}
							Integer maxSelections = inputField.getMaxSelections();
							if (maxSelections != null && maxSelections.compareTo(selectionSetValueIds.size()) < 0) {
								throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
							}
						}
						Iterator<Long> it = selectionSetValueIds.iterator();
						HashSet<Long> dupeCheck = new HashSet<Long>(selectionSetValueIds.size());
						while (it.hasNext()) {
							Long id = it.next();
							if (id == null) {
								throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SELECTION_SET_VALUE_ID_IS_NULL,
										CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
							}
							InputFieldSelectionSetValue selectionSetValue = CheckIDUtil.checkInputFieldSelectionSetValueId(id, selectionSetValueDao);
							if (!dupeCheck.add(selectionSetValue.getId())) {
								InputFieldSelectionSetValueOutVO selectionSetValueVO = selectionSetValueDao.toInputFieldSelectionSetValueOutVO(selectionSetValue);
								throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_DUPLICATE_SELECTION,
										CommonUtil.inputFieldOutVOToString(selectionSetValueVO.getField()), selectionSetValueVO.getName());
							}
						}
					}
					if (isInputFieldTypeSelectMatrix(fieldType)) {
						checkInputFieldSelectionMatrix(inputField, optional, selectionSetValueIds, inputFieldDao, selectionSetValueDao);
					}
				} else if (selectionSetValueIds != null && selectionSetValueIds.size() > 0) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_SELECTION_NOT_EMTPY,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	public static void checkInputFieldTextValue(InputField inputField, boolean optional, String textValue, InputFieldDao inputFieldDao,
			InputFieldSelectionSetValueDao selectionSetValueDao)
			throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (InputFieldType.SINGLE_LINE_TEXT.equals(fieldType) || InputFieldType.MULTI_LINE_TEXT.equals(fieldType)) {
					if (!optional && CommonUtil.isEmptyString(textValue)) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_REQUIRED,
								CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
					}
					if (textValue != null && textValue.length() > 0) {
						String regExp = inputField.getRegExp();
						if (regExp != null && regExp.length() > 0) {
							java.util.regex.Pattern valuePattern = null;
							try {
								valuePattern = Pattern.compile(regExp);
							} catch (PatternSyntaxException e) {
								throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_INVALID_REGEXP_PATTERN,
										CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)), e.getMessage());
							}
							if (valuePattern != null && !valuePattern.matcher(textValue).find()) {
								throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
							}
						}
					}
				} else if (InputFieldType.AUTOCOMPLETE.equals(fieldType)) {
					if (!optional && CommonUtil.isEmptyString(textValue)) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_REQUIRED,
								CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
					}
					if (textValue != null && textValue.length() > 0) {
						if (inputField.getStrict() && !inputField.getLearn() && selectionSetValueDao.getCount(inputField.getId(), textValue) == 0) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_TEXT_VALUE_NOT_FOUND,
									CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
						}
					}
				} else if (textValue != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_TEXT_VALUE_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	public static void checkInputFieldTimestampValue(InputField inputField, boolean optional, Date timestampValue, InputFieldDao inputFieldDao) throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (InputFieldType.TIMESTAMP.equals(fieldType)) {
					if (!optional && timestampValue == null) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_REQUIRED,
								CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
					}
					if (timestampValue != null) {
						Date minTimestamp = inputField.getMinTimestamp();
						if (minTimestamp != null && minTimestamp.compareTo(timestampValue) > 0) {
							throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
						}
						Date maxTimestamp = inputField.getMaxTimestamp();
						if (maxTimestamp != null && maxTimestamp.compareTo(timestampValue) < 0) {
							throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
						}
					}
				} else if (timestampValue != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_TIMESTAMP_VALUE_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	public static void checkInputFieldTimeValue(InputField inputField, boolean optional, Date timeValue, InputFieldDao inputFieldDao) throws ServiceException {
		if (inputField != null) {
			InputFieldType fieldType = inputField.getFieldType();
			if (fieldType != null) {
				if (InputFieldType.TIME.equals(fieldType)) {
					if (!optional && timeValue == null) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_VALUE_REQUIRED,
								CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
					}
					if (timeValue != null) {
						Date minTime = inputField.getMinTime();
						if (minTime != null && minTime.compareTo(timeValue) > 0) {
							throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
						}
						Date maxTime = inputField.getMaxTime();
						if (maxTime != null && maxTime.compareTo(timeValue) < 0) {
							throw L10nUtil.initServiceException(getValidationErrorMsg(inputFieldDao.toInputFieldOutVO(inputField)));
						}
					}
				} else if (timeValue != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_TIME_VALUE_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
	}

	public static void checkLocale(String locale) throws ServiceException {
		if (!CoreUtil.checkSupportedLocale(locale)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_LOCALE);
		}
	}

	public static void checkLockedEcrfs(ECRF ecrf, ECRFStatusEntryDao ecrfStatusEntryDao, ECRFDao ecrfDao) throws ServiceException {
		long valuesLockedEcrfCount = ecrfStatusEntryDao.getCount(null, ecrf.getId(), null, true, null, null, null, null); // row lock order
		if (valuesLockedEcrfCount > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.LOCKED_ECRFS, ecrfDao.toECRFOutVO(ecrf).getUniqueName(), valuesLockedEcrfCount);
		}
	}

	public static void checkLockedEcrfs(ECRF ecrf, Visit visit, ECRFStatusEntryDao ecrfStatusEntryDao, ECRFDao ecrfDao, VisitDao visitDao) throws ServiceException {
		long valuesLockedEcrfCount = ecrfStatusEntryDao.getCount(null, ecrf.getId(), visit != null ? visit.getId() : null, null, null, true, null, null, null, null); // row lock order
		if (valuesLockedEcrfCount > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.LOCKED_ECRFS, ECRFDaoImpl.getUniqueEcrfName(ecrfDao.toECRFOutVO(ecrf), visitDao.toVisitOutVO(visit), null),
					valuesLockedEcrfCount);
		}
	}

	public static void checkLogonLimitations(PasswordInVO password) throws ServiceException {
		if (password.isExpires()) {
			if (password.getValidityPeriod() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_VALIDITY_PERIOD_REQUIRED);
			} else if (VariablePeriod.EXPLICIT.equals(password.getValidityPeriod())) {
				if (password.getValidityPeriodDays() == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_VALIDITY_PERIOD_EXPLICIT_DAYS_REQUIRED);
				} else if (password.getValidityPeriodDays() < 1) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_VALIDITY_PERIOD_EXPLICIT_DAYS_LESS_THAN_ONE);
				}
			}
		} else if (password.isProlongable()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_NOT_EXPIRING);
		}
		if (password.isLimitLogons()) {
			if (password.getMaxSuccessfulLogons() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_NUMBER_OF_MAX_SUCCESSFUL_LOGONS_REQUIRED);
			} else if (password.getMaxSuccessfulLogons() < 1) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_NUMBER_OF_MAX_SUCCESSFUL_LOGONS_LESS_THAN_ONE);
			}
		}
		if (password.isLimitWrongPasswordAttempts()) {
			if (password.getMaxWrongPasswordAttemptsSinceLastSuccessfulLogon() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_NUMBER_OF_MAX_WRONG_PASSWORD_ATTEMPTS_REQUIRED);
			} else if (password.getMaxWrongPasswordAttemptsSinceLastSuccessfulLogon() < 1) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_NUMBER_OF_MAX_WRONG_PASSWORD_ATTEMPTS_LESS_THAN_ONE);
			}
		}
		if (password.isEnable2fa()) {
			if (password.getOtpType() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PASSWORD_OTP_AUTHENTICATOR_REQUIRED);
			} else {
				OTPAuthenticator.getInstance(password.getOtpType()).checkLogonLimitations(password);
			}
		}
	}

	public static void checkMassMailLocked(MassMail massMail) throws ServiceException {
		if (massMail != null && massMail.getStatus().isLocked()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.MASS_MAIL_LOCKED, Long.toString(massMail.getId()),
					L10nUtil.getMassMailStatusTypeName(Locales.USER, massMail.getStatus().getNameL10nKey()));
		}
	}

	public static void checkProbandLocked(Proband proband) throws ServiceException {
		if (proband != null && proband.getCategory().isLocked()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LOCKED, Long.toString(proband.getId()),
					L10nUtil.getProbandCategoryName(Locales.USER, proband.getCategory().getNameL10nKey()));
		}
	}

	public static void checkReminderPeriod(VariablePeriod reminderPeriod, Long reminderPeriodDays) throws ServiceException {
		if (VariablePeriod.EXPLICIT.equals(reminderPeriod)) {
			if (reminderPeriodDays == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.REMINDER_PERIOD_EXPLICIT_DAYS_REQUIRED);
			} else if (reminderPeriodDays < 1) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.REMINDER_PERIOD_EXPLICIT_DAYS_LESS_THAN_ONE);
			}
		}
	}

	public static void checkTimeZone(String timeZone) throws ServiceException {
		if (!CoreUtil.checkTimeZone(timeZone)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_TIME_ZONE);
		}
	}

	/**
	 * A randomized subject of a trial with locked randomization: it must stay in the proband list.
	 */
	public static boolean isRandomizationLocked(ProbandListEntry probandListEntry) {
		return probandListEntry.isRandomized() && probandListEntry.getTrial().isRandomizationLocked();
	}

	/**
	 * The trial that keeps the proband from being deleted (see isRandomizationLocked), or null.
	 */
	public static Trial getRandomizationLockedTrial(Proband proband) {
		Iterator<ProbandListEntry> trialParticipationsIt = proband.getTrialParticipations().iterator();
		while (trialParticipationsIt.hasNext()) {
			ProbandListEntry probandListEntry = trialParticipationsIt.next();
			if (isRandomizationLocked(probandListEntry)) {
				return probandListEntry.getTrial();
			}
		}
		return null;
	}

	public static void checkProbandRandomizationLocked(Proband proband) throws ServiceException {
		Trial trial = getRandomizationLockedTrial(proband);
		if (trial != null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_RANDOMIZED_DELETE, trial.getName());
		}
	}

	/**
	 * Whether the person/organisation of the user is a team member of the trial who may break randomization codes and see or
	 * set the contents of the randomization lists.
	 */
	public static boolean isTeamMemberUnblind(Trial trial, User user) {
		Staff identity = user == null ? null : user.getIdentity();
		if (trial != null && identity != null) {
			Iterator<TeamMember> it = trial.getMembers().iterator();
			while (it.hasNext()) {
				TeamMember member = it.next();
				if (member.isUnblind() && identity.equals(member.getStaff())) {
					return true;
				}
			}
		}
		return false;
	}

	public static void checkTeamMemberUnblind(Trial trial, User user) throws ServiceException {
		if (user.getIdentity() == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.UNBLINDER_NO_ACTIVE_IDENTITY);
		}
		if (!isTeamMemberUnblind(trial, user)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.UNBLINDER_NO_UNBLIND_TEAM_MEMBER);
		}
	}

	public static void checkTrialLocked(Trial trial) throws ServiceException {
		if (trial != null && trial.getStatus().isLockdown()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_LOCKED, Long.toString(trial.getId()),
					L10nUtil.getTrialStatusTypeName(Locales.USER, trial.getStatus().getNameL10nKey()));
		}
	}

	public static void checkUpdateCourseParticipationStatusEntryInput(CourseParticipationStatusEntry originalCourseParticipation,
			CourseParticipationStatusEntryInVO courseParticipationIn, boolean admin,
			CvSectionDao cvSectionDao, TrainingRecordSectionDao trainingRecordSectionDao, CourseParticipationStatusTypeDao courseParticipationStatusTypeDao,
			CourseParticipationStatusEntryDao courseParticipationStatusEntryDao, MimeTypeDao mimeTypeDao) throws ServiceException {
		// referential checks
		if (courseParticipationIn.getCvSectionId() != null) {
			CheckIDUtil.checkCvSectionId(courseParticipationIn.getCvSectionId(), cvSectionDao);
		}
		if (courseParticipationIn.getTrainingRecordSectionId() != null) {
			CheckIDUtil.checkTrainingRecordSectionId(courseParticipationIn.getTrainingRecordSectionId(), trainingRecordSectionDao);
		}
		CourseParticipationStatusType state = CheckIDUtil.checkCourseParticipationStatusTypeId(courseParticipationIn.getStatusId(), courseParticipationStatusTypeDao);
		// other input checks
		Staff staff = originalCourseParticipation.getStaff();
		if (!staff.getId().equals(courseParticipationIn.getStaffId())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_STAFF_CHANGED);
		}
		Course course = originalCourseParticipation.getCourse();
		if (!course.getId().equals(courseParticipationIn.getCourseId())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_COURSE_CHANGED);
		}
		if (courseParticipationIn.getShowTrainingRecord() && !course.isShowTrainingRecordPreset()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_SHOW_TRAINING_RECORD_PRESET_DISABLED);
		}
		if (courseParticipationIn.getShowTrainingRecord() && courseParticipationIn.getTrainingRecordSectionId() == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_TRAINING_RECORD_SECTION_REQUIRED);
		}
		if (!courseParticipationIn.getShowTrainingRecord() && courseParticipationIn.getShowCommentTrainingRecord()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_SHOW_TRAINING_RECORD_DISABLED);
		}
		if (courseParticipationIn.getShowCv() && !course.isShowCvPreset()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_SHOW_CV_PRESET_DISABLED);
		}
		if (courseParticipationIn.getShowCv() && courseParticipationIn.getCvSectionId() == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_CV_SECTION_REQUIRED);
		}
		if (!courseParticipationIn.getShowCv() && courseParticipationIn.getShowCommentCv()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_SHOW_CV_DISABLED);
		}
		boolean validState = false;
		Iterator<CourseParticipationStatusType> statesIt = courseParticipationStatusTypeDao.findTransitions(originalCourseParticipation.getStatus().getId(), admin,
				course.isSelfRegistration()).iterator();
		while (statesIt.hasNext()) {
			if (state.equals(statesIt.next())) {
				validState = true;
				break;
			}
		}
		if (!validState) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.COURSE_PARTICIPATION_INVALID_NEW_PARTICIPATION_STATUS_TYPE,
					L10nUtil.getCourseParticipationStatusTypeName(Locales.USER, state.getNameL10nKey()));
		}
		checkAddCourseParticipationStatusEntryInputFile(courseParticipationIn.getDatas(), courseParticipationIn.getMimeType(), courseParticipationIn.getFileName(), state,
				mimeTypeDao);
	}

	public static void checkUserInput(UserInVO userIn, User originalUser, String plainDepartmentPassword, DepartmentDao departmentDao, StaffDao staffDao, UserDao userDao)
			throws Exception {
		Department department = CheckIDUtil.checkDepartmentId(userIn.getDepartmentId(), departmentDao);
		if (!CryptoUtil.checkDepartmentPassword(department, plainDepartmentPassword)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_PASSWORD_WRONG);
		}
		if (userIn.getIdentityId() != null) {
			CheckIDUtil.checkStaffId(userIn.getIdentityId(), staffDao);
		}
		if (userIn.getParentId() != null) {
			if (userDao.load(userIn.getParentId(), LockMode.PESSIMISTIC_WRITE) == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_PARENT_USER_ID, userIn.getParentId().toString());
			}
		}
		if (userIn.getDecryptUntrusted() && !userIn.getDecrypt()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.DECRYPT_FLAG_NOT_SET);
		}
		checkAuthProvider(userIn, originalUser);
		checkUserSettingsInput(userIn.getLocale(), userIn.getTimeZone(), userIn.getDecimalSeparator(), userIn.getDateFormat(), originalUser);
		Iterator<String> it = userIn.getInheritedProperties().iterator();
		while (it.hasNext()) {
			String inheritedProperty = it.next();
			if (!CommonUtil.USER_INHERITABLE_PROPERTIES.contains(inheritedProperty)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_INHERITED_USER_PROPERTY,
						inheritedProperty);
			}
		}
	}

	private static void checkAuthProvider(UserInVO userIn, User originalUser) throws ServiceException {
		String provider = userIn.getAuthProvider();
		if (CommonUtil.isEmptyString(provider)) {
			if (AuthProviders.isRequired(userIn.getAuthMethod())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.AUTH_PROVIDER_REQUIRED, L10nUtil.getAuthenticationTypeName(Locales.USER, userIn.getAuthMethod().name()));
			}
		} else if (!AuthProviders.isConfigured(userIn.getAuthMethod(), provider)
				&& (originalUser == null || !userIn.getAuthMethod().equals(originalUser.getAuthMethod()) || !provider.equals(originalUser.getAuthProvider()))) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.UNKNOWN_AUTH_PROVIDER, provider,
					L10nUtil.getAuthenticationTypeName(Locales.USER, userIn.getAuthMethod().name()));
		}
	}

	public static void checkUserSettingsInput(UserSettingsInVO userIn, User originalUser) throws Exception {
		checkUserSettingsInput(userIn.getLocale(), userIn.getTimeZone(), userIn.getDecimalSeparator(), userIn.getDateFormat(), originalUser);
		Iterator<String> it = userIn.getInheritedProperties().iterator();
		while (it.hasNext()) {
			String inheritedProperty = it.next();
			if (!CommonUtil.USER_SETTINGS_INHERITABLE_PROPERTIES.contains(inheritedProperty)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_INHERITED_USER_PROPERTY,
						inheritedProperty);
			}
		}
	}

	private static void checkUserSettingsInput(String locale, String timeZone, String decimalSeparator, String dateFormat, User originalUser) throws Exception {
		checkLocale(locale);
		checkTimeZone(timeZone);
		if (decimalSeparator != null) {
			if (!CoreUtil.getDecimalSeparatos().contains(decimalSeparator)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_DECIMAL_SEPARATOR, decimalSeparator);
			}
		}
		if (dateFormat != null) {
			HashSet<String> dateFormats = new HashSet<String>(CoreUtil.getDateFormats());
			if (originalUser != null && originalUser.getDateFormat() != null && originalUser.getDateFormat().length() > 0) {
				dateFormats.add(originalUser.getDateFormat());
			}
			if (!dateFormats.contains(dateFormat)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_DATE_FORMAT_PATTERN, dateFormat);
			}
		}
	}

	public static void checkUsernameExists(String username, UserDao userDao) throws ServiceException {
		if (userDao.searchUniqueName(username) != null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.USERNAME_ALREADY_EXISTS, username);
		}
	}

	public static CourseCertificatePDFPainter createCourseCertificatePDFPainter(Collection<CourseParticipationStatusEntryOutVO> participantVOs, StaffDao staffDao,
			StaffAddressDao staffAddressDao, LecturerDao lecturerDao, LecturerCompetenceDao competenceDao) throws Exception {
		CourseCertificatePDFPainter painter = PDFPainterFactory.createCourseCertificatePDFPainter();
		Collection allCompetences = competenceDao.loadAllSorted(0, 0);
		competenceDao.toLecturerCompetenceVOCollection(allCompetences);
		if (participantVOs != null) {
			HashMap<Long, StaffOutVO> institutionVOMap = new HashMap<Long, StaffOutVO>(participantVOs.size());
			HashMap<Long, StaffAddressOutVO> institutionAddressVOMap = new HashMap<Long, StaffAddressOutVO>(participantVOs.size());
			HashMap<Long, HashMap<Long, Collection<LecturerOutVO>>> lecturerVOMap = new HashMap<Long, HashMap<Long, Collection<LecturerOutVO>>>(participantVOs.size());
			Iterator<CourseParticipationStatusEntryOutVO> participantIt = participantVOs.iterator();
			while (participantIt.hasNext()) {
				CourseParticipationStatusEntryOutVO participationVO = participantIt.next();
				CourseOutVO courseVO = participationVO.getCourse();
				StaffOutVO institutionVO = courseVO.getInstitution();
				if (institutionVO != null && !institutionVOMap.containsKey(courseVO.getId())) {
					institutionVO = staffDao.toStaffOutVO(staffDao.load(institutionVO.getId()), Settings.getInt(CourseCertificatePDFSettingCodes.GRAPH_MAX_STAFF_INSTANCES,
							Bundle.COURSE_CERTIFICATE_PDF, CourseCertificatePDFDefaultSettings.GRAPH_MAX_STAFF_INSTANCES));
					institutionVOMap.put(courseVO.getId(), institutionVO);
					institutionAddressVOMap.put(courseVO.getId(), findOrganisationCvAddress(institutionVO, true, staffAddressDao));
				}
				if (!lecturerVOMap.containsKey(courseVO.getId())) {
					HashMap<Long, Collection<LecturerOutVO>> competenceLecturerVOMap = new HashMap<Long, Collection<LecturerOutVO>>(allCompetences.size());
					Iterator<LecturerCompetenceVO> competenceIt = allCompetences.iterator();
					while (competenceIt.hasNext()) {
						LecturerCompetenceVO competenceVO = competenceIt.next();
						Collection lecturers = lecturerDao.findByCourseStaffCompetence(courseVO.getId(), null, competenceVO.getId(), null);
						lecturerDao.toLecturerOutVOCollection(lecturers);
						competenceLecturerVOMap.put(competenceVO.getId(), lecturers);
					}
					lecturerVOMap.put(courseVO.getId(), competenceLecturerVOMap);
				}
			}
			painter.setInstitutionAddressVOMap(institutionAddressVOMap);
			painter.setInstitutionVOMap(institutionVOMap);
			painter.setLecturerVOMap(lecturerVOMap);
			painter.setParticipantVOs(participantVOs);
		}
		painter.setAllCompetenceVOs(allCompetences);
		return painter;
	}

	public static CourseParticipantListPDFPainter createCourseParticipantListPDFPainter(Collection<CourseOutVO> courseVOs, boolean blank, LecturerDao lecturerDao,
			LecturerCompetenceDao competenceDao, CourseParticipationStatusEntryDao courseParticipationDao, InventoryBookingDao bookingDao) throws Exception {
		CourseParticipantListPDFPainter painter = PDFPainterFactory.createCourseParticipantListPDFPainter();
		Collection allCompetences = competenceDao.loadAllSorted(0, 0);
		competenceDao.toLecturerCompetenceVOCollection(allCompetences);
		if (courseVOs != null) {
			HashMap<Long, Collection<CourseParticipationStatusEntryOutVO>> participationVOMap = new HashMap<Long, Collection<CourseParticipationStatusEntryOutVO>>(
					courseVOs.size());
			HashMap<Long, HashMap<Long, Collection<LecturerOutVO>>> lecturerVOMap = new HashMap<Long, HashMap<Long, Collection<LecturerOutVO>>>(courseVOs.size());
			HashMap<Long, Collection<InventoryBookingOutVO>> bookingVOMap = new HashMap<Long, Collection<InventoryBookingOutVO>>(allCompetences.size());
			Iterator<CourseOutVO> courseIt = courseVOs.iterator();
			while (courseIt.hasNext()) {
				CourseOutVO courseVO = courseIt.next();
				HashMap<Long, Collection<LecturerOutVO>> competenceLecturerVOMap = new HashMap<Long, Collection<LecturerOutVO>>(allCompetences.size());
				Iterator<LecturerCompetenceVO> competenceIt = allCompetences.iterator();
				while (competenceIt.hasNext()) {
					LecturerCompetenceVO competenceVO = competenceIt.next();
					Collection lecturers = lecturerDao.findByCourseStaffCompetence(courseVO.getId(), null, competenceVO.getId(), null);
					lecturerDao.toLecturerOutVOCollection(lecturers);
					competenceLecturerVOMap.put(competenceVO.getId(), lecturers);
				}
				lecturerVOMap.put(courseVO.getId(), competenceLecturerVOMap);
				Collection participations = blank ? new ArrayList<CourseParticipationStatusEntry>() : courseParticipationDao.findByCourseSorted(courseVO.getId());
				courseParticipationDao.toCourseParticipationStatusEntryOutVOCollection(participations);
				participationVOMap.put(courseVO.getId(), participations);
				Collection bookings = bookingDao.findByCourseSorted(courseVO.getId(), true, true);
				bookingDao.toInventoryBookingOutVOCollection(bookings);
				bookingVOMap.put(courseVO.getId(), bookings);
			}
			painter.setCourseVOs(courseVOs);
			painter.setLecturerVOMap(lecturerVOMap);
			painter.setParticipationVOMap(participationVOMap);
			painter.setBookingVOMap(bookingVOMap);
		}
		painter.setDrawPageNumbers(!blank);
		painter.setAllCompetenceVOs(allCompetences);
		return painter;
	}

	public static CVPDFPainter createCVPDFPainter(Collection<StaffOutVO> staffVOs, StaffDao staffDao, CvSectionDao cvSectionDao, CvPositionDao cvPositionDao,
			CourseParticipationStatusEntryDao courseParticipationDao, StaffAddressDao staffAddressDao) throws Exception {
		CVPDFPainter painter = PDFPainterFactory.createCVPDFPainter();
		Collection allCvSections = cvSectionDao.loadAllSorted(0, 0);
		cvSectionDao.toCvSectionVOCollection(allCvSections);
		if (staffVOs != null) {
			ArrayList<StaffOutVO> personVOs = new ArrayList<StaffOutVO>(staffVOs.size());
			HashMap<Long, StaffAddressOutVO> addressVOMap = new HashMap<Long, StaffAddressOutVO>(staffVOs.size());
			HashMap<Long, StaffImageOutVO> imageVOMap = new HashMap<Long, StaffImageOutVO>(staffVOs.size());
			HashMap<Long, HashMap<Long, Collection<CvPositionPDFVO>>> cvPositionVOMap = new HashMap<Long, HashMap<Long, Collection<CvPositionPDFVO>>>(staffVOs.size());
			Iterator<StaffOutVO> staffIt = staffVOs.iterator();
			while (staffIt.hasNext()) {
				StaffOutVO staffVO = staffIt.next();
				if (staffVO.isPerson()) {
					personVOs.add(staffVO);
					StaffAddressOutVO addressVO = findOrganisationCvAddress(staffVO, true, staffAddressDao);
					addressVOMap.put(staffVO.getId(), addressVO);
					imageVOMap.put(staffVO.getId(), staffDao.toStaffImageOutVO(staffDao.load(staffVO.getId())));
					HashMap<Long, Collection<CvPositionPDFVO>> staffPositionVOMap = new HashMap<Long, Collection<CvPositionPDFVO>>(allCvSections.size());
					Iterator<CvSectionVO> sectionIt = allCvSections.iterator();
					while (sectionIt.hasNext()) {
						CvSectionVO sectionVO = sectionIt.next();
						staffPositionVOMap.put(sectionVO.getId(), loadCvPositions(staffVO.getId(), sectionVO.getId(), cvPositionDao, courseParticipationDao));
					}
					cvPositionVOMap.put(staffVO.getId(), staffPositionVOMap);
				}
			}
			painter.setStaffVOs(personVOs);
			painter.setCvPositionVOMap(cvPositionVOMap);
			painter.setAddressVOMap(addressVOMap);
			painter.setImageVOMap(imageVOMap);
		}
		painter.setAllCvSectionVOs(allCvSections);
		return painter;
	}

	public static TrainingRecordPDFPainter createTrainingRecordPDFPainter(Collection<StaffOutVO> staffVOs, Set<Long> trialIds, boolean relevantTrialsOnly,
			boolean appendCertificates, StaffDao staffDao,
			TrialDao trialDao,
			StaffTagValueDao staffTagValueDao, TrainingRecordSectionDao trainingRecordSectionDao, CourseParticipationStatusEntryDao courseParticipationDao) throws Exception {
		TrainingRecordPDFPainter painter = PDFPainterFactory.createTrainingRecordPDFPainter();
		Collection allTrainingRecordSections = trainingRecordSectionDao.loadAllSorted(0, 0);
		trainingRecordSectionDao.toTrainingRecordSectionVOCollection(allTrainingRecordSections);
		HashSet<Long> allTrialIds = new HashSet<Long>();
		if (!relevantTrialsOnly && trialIds != null) {
			allTrialIds.addAll(trialIds);
		}
		if (staffVOs != null) {
			ArrayList<StaffOutVO> personVOs = new ArrayList<StaffOutVO>(staffVOs.size());
			//HashMap<Long, StaffAddressOutVO> addressVOMap = new HashMap<Long, StaffAddressOutVO>(staffVOs.size());
			HashMap<Long, Collection<StaffTagValueOutVO>> staffTagValueVOMap = new HashMap<Long, Collection<StaffTagValueOutVO>>(staffVOs.size());
			HashMap<Long, HashMap<Long, Collection<CourseParticipationStatusEntryOutVO>>> participationVOMap = new HashMap<Long, HashMap<Long, Collection<CourseParticipationStatusEntryOutVO>>>(
					staffVOs.size());
			HashMap<Long, Collection<CourseParticipationStatusEntryFileVO>> certificateFileVOMap = new HashMap<Long, Collection<CourseParticipationStatusEntryFileVO>>(
					staffVOs.size());
			Iterator<StaffOutVO> staffIt = staffVOs.iterator();
			while (staffIt.hasNext()) {
				StaffOutVO staffVO = staffIt.next();
				if (staffVO.isPerson()) {
					personVOs.add(staffVO);
					//StaffAddressOutVO addressVO = findOrganisationCvAddress(staffVO, true, staffAddressDao);
					//addressVOMap.put(staffVO.getId(), addressVO);
					if (relevantTrialsOnly) {
						Iterator<Trial> trialsIt = trialDao.findByStaffCoursesSorted(staffVO.getId(), true).iterator();
						trialIds = new HashSet<Long>();
						while (trialsIt.hasNext()) {
							Long trialId = trialsIt.next().getId();
							trialIds.add(trialId);
							allTrialIds.add(trialId);
						}
					}
					Collection staffTagValues = staffTagValueDao.findByStaffExcelTrainingRecordSorted(staffVO.getId(), null, true);
					staffTagValueDao.toStaffTagValueOutVOCollection(staffTagValues);
					staffTagValueVOMap.put(staffVO.getId(), staffTagValues);
					HashMap<Long, Collection<CourseParticipationStatusEntryOutVO>> staffParticipationVOMap = new HashMap<Long, Collection<CourseParticipationStatusEntryOutVO>>(
							allTrainingRecordSections.size());
					ArrayList<CourseParticipationStatusEntryFileVO> certificateFiles = null;
					if (appendCertificates) {
						certificateFiles = new ArrayList<CourseParticipationStatusEntryFileVO>();
					}
					Iterator<TrainingRecordSectionVO> sectionIt = allTrainingRecordSections.iterator();
					while (sectionIt.hasNext()) {
						TrainingRecordSectionVO sectionVO = sectionIt.next();
						staffParticipationVOMap.put(sectionVO.getId(),
								loadTrainingRecordParticipations(certificateFiles, staffVO.getId(), trialIds, sectionVO.getId(), courseParticipationDao, staffDao));
					}
					participationVOMap.put(staffVO.getId(), staffParticipationVOMap);
					certificateFileVOMap.put(staffVO.getId(), certificateFiles);
				}
			}
			ArrayList<TrialOutVO> trialVOs = new ArrayList<TrialOutVO>(allTrialIds.size());
			Iterator<Long> trialIdIt = allTrialIds.iterator();
			while (trialIdIt.hasNext()) {
				trialVOs.add(trialDao.toTrialOutVO(trialDao.load(trialIdIt.next())));
			}
			painter.setStaffVOs(personVOs);
			painter.setTrialVOs(trialVOs);
			painter.setParticipationVOMap(participationVOMap);
			painter.setCertificateFileVOMap(certificateFileVOMap);
			//painter.setAddressVOMap(addressVOMap);
			painter.setStaffTagValueVOMap(staffTagValueVOMap);
		}
		painter.setAllTrainingRecordSectionVOs(allTrainingRecordSections);
		return painter;
	}

	public static ECRFProgressVO createEcrfProgress(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex, boolean dueDetail, boolean signatureDetail,
			Date from, Date to,
			ECRFStatusEntryDao ecrfStatusEntryDao,
			//ECRFStatusTypeDao ecrfStatusTypeDao,
			SignatureDao signatureDao,
			ECRFFieldValueDao ecrfFieldValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao,
			VisitScheduleItemDao visitScheduleItemDao) throws Exception {
		Timestamp ecrfVisitScheduleItemDate = null;
		if (from != null || to != null) {
			if (Settings.getBoolean(SettingCodes.ECRF_CHARGE_DUE_ANNUAL, Bundle.SETTINGS,
					DefaultSettings.ECRF_CHARGE_DUE_ANNUAL)) {
				ecrfVisitScheduleItemDate = visitScheduleItemDao.findMinStart(
						ecrfVO.getTrial().getId(),
						//listEntryVO.getGroup() != null ? listEntryVO.getGroup().getId() : null,
						ecrfVO.getGroups().size() == 1 ? ecrfVO.getGroups().iterator().next().getId() : null,
						ecrfVO.getVisits().size() == 1 ? ecrfVO.getVisits().iterator().next().getId() : null,
						listEntryVO.getProband().getId());
			} else {
				ecrfVisitScheduleItemDate = visitScheduleItemDao.findMaxStop(
						ecrfVO.getTrial().getId(),
						//listEntryVO.getGroup() != null ? listEntryVO.getGroup().getId() : null,
						ecrfVO.getGroups().size() == 1 ? ecrfVO.getGroups().iterator().next().getId() : null,
						ecrfVO.getVisits().size() == 1 ? ecrfVO.getVisits().iterator().next().getId() : null,
						listEntryVO.getProband().getId());
			}
			if (ecrfVisitScheduleItemDate == null || !(new DateInterval(from, to, true)).contains(ecrfVisitScheduleItemDate)) {
				return null;
			}
		}
		ECRFProgressVO result = new ECRFProgressVO();
		result.setEcrf(ecrfVO);
		result.setListEntry(listEntryVO);
		result.setVisit(visitVO);
		result.setRepeatIndex(repeatIndex);
		result.setStatusEntry(null);
		result.setSignature(null);
		result.setCharge(0.0d);
		result.setOverdue(false);
		ECRFStatusEntry statusEntry = ecrfStatusEntryDao.findByListEntryEcrfVisit(listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex);
		if (statusEntry != null) {
			result.setStatusEntry(ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry));
			if (result.getStatusEntry().getStatus().isDone()) {
				if (signatureDetail) {
					Signature signature = signatureDao.findRecentSignature(SignatureModule.ECRF_SIGNATURE, statusEntry.getId());
					if (signature != null) {
						result.setSignature(getVerifiedEcrfSignatureVO(signature,
								signatureDao,
								ecrfFieldValueDao,
								ecrfFieldStatusEntryDao));
					}
				}
				result.setCharge(ecrfVO.getCharge());
				if (dueDetail) {
					Date dueDate = null;
					// https://github.com/phoenixctms/ctsms/issues/4#issuecomment-427608029
					if (Settings.getBoolean(SettingCodes.ECRF_CHARGE_DUE_ANNUAL, Bundle.SETTINGS,
							DefaultSettings.ECRF_CHARGE_DUE_ANNUAL)) {
						// "annual compliance bonus" mode: an ecrf is overdue, if it is not done until the year end
						// of the start timestamp of the first visit schedule
						if (from == null && to == null) {
							ecrfVisitScheduleItemDate = visitScheduleItemDao.findMinStart(
									ecrfVO.getTrial().getId(),
									//listEntryVO.getGroup() != null ? listEntryVO.getGroup().getId() : null,
									ecrfVO.getGroups().size() == 1 ? ecrfVO.getGroups().iterator().next().getId() : null,
									ecrfVO.getVisits().size() == 1 ? ecrfVO.getVisits().iterator().next().getId() : null,
									listEntryVO.getProband().getId());
						}
						dueDate = DateCalc.getEndOfYear(ecrfVisitScheduleItemDate);
					} else {
						VariablePeriod ecrfChargeDuePeriod = Settings.getVariablePeriod(SettingCodes.ECRF_CHARGE_DUE_PERIOD, Bundle.SETTINGS,
								DefaultSettings.ECRF_CHARGE_DUE_PERIOD);
						if (ecrfChargeDuePeriod != null) {
							// "period" mode: an ecrf is overdue, if it is not done until some period after
							// then stop timestamp of the last visit schedule
							if (from == null && to == null) {
								ecrfVisitScheduleItemDate = visitScheduleItemDao.findMaxStop(
										ecrfVO.getTrial().getId(),
										//listEntryVO.getGroup() != null ? listEntryVO.getGroup().getId() : null,
										ecrfVO.getGroups().size() == 1 ? ecrfVO.getGroups().iterator().next().getId() : null,
										ecrfVO.getVisits().size() == 1 ? ecrfVO.getVisits().iterator().next().getId() : null,
										listEntryVO.getProband().getId());
							}
							dueDate = DateCalc.addInterval(ecrfVisitScheduleItemDate,
									ecrfChargeDuePeriod, Settings.getLongNullable(SettingCodes.ECRF_CHARGE_DUE_PERIOD_DAYS, Bundle.SETTINGS,
											DefaultSettings.ECRF_CHARGE_DUE_PERIOD_DAYS));
						}
					}
					if (dueDate != null && statusEntry.getModifiedTimestamp().compareTo(dueDate) > 0) {
						result.setOverdue(true);
					}
				}
			}
		}
		return result;
	}

	/**
	 * Encrypts the passwords of a user for another department password: a new password of the user's department, or the password
	 * of the department the user moves to. The private key only if the user's password is not stored in the current version yet:
	 * otherwise the department password does not open it.
	 *
	 * @param oldDepartmentPasswordKey taken before the department got its new password
	 */
	public static void updateUserDepartmentPassword(User user, DepartmentPasswordKey newDepartmentPasswordKey, DepartmentPasswordKey oldDepartmentPasswordKey,
			KeyPairDao keyPairDao, PasswordDao passwordDao)
			throws Exception {
		KeyPair keyPair = user.getKeyPair();
		if (keyPair != null && CryptoUtil.isLegacy(keyPair)) {
			CryptoUtil.encryptPrivateKey(keyPair, CryptoUtil.decryptPrivateKey(keyPair, oldDepartmentPasswordKey), newDepartmentPasswordKey);
			keyPairDao.update(keyPair);
		}
		Iterator<Password> passwordsIt = user.getPasswords().iterator();
		while (passwordsIt.hasNext()) {
			Password password = passwordsIt.next();
			CryptoUtil.reEncryptPasswords(password, oldDepartmentPasswordKey, newDepartmentPasswordKey);
			passwordDao.update(password);
		}
	}

	private static Map createMassMailTemplateModel(MassMailOutVO massMail, ProbandOutVO proband, String beacon, String token, Date now, Map messageParameters,
			TrialTagValueDao trialTagValueDao,
			ProbandListEntryDao probandListEntryDao, ProbandListEntryTagValueDao probandListEntryTagValueDao, VisitScheduleItemDao visitScheduleItemDao,
			InventoryBookingDao inventoryBookingDao,
			ProbandTagValueDao probandTagValueDao,
			ProbandContactDetailValueDao probandContactDetailValueDao,
			ProbandAddressDao probandAddressDao,
			DiagnosisDao diagnosisDao,
			ProcedureDao procedureDao,
			MedicationDao medicationDao,
			BankAccountDao bankAccountDao,
			JournalEntryDao journalEntryDao,
			ECRFDao ecrfDao,
			ECRFStatusEntryDao ecrfStatusEntryDao,
			VisitDao visitDao) throws Exception {
		Map model = CoreUtil.createEmptyTemplateModel();
		boolean enumerateEntities = Settings.getBoolean(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_ENTITIES, Bundle.SETTINGS,
				DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_ENTITIES);
		boolean excludeEncryptedFields = Settings.getBoolean(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_OMIT_ENCRYPTED_FIELDS, Bundle.SETTINGS,
				DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_OMIT_ENCRYPTED_FIELDS);
		String datetimePattern = Settings.getString(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_DATETIME_PATTERN, Bundle.SETTINGS,
				DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_DATETIME_PATTERN);
		String datePattern = Settings.getString(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_DATE_PATTERN, Bundle.SETTINGS, DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_DATE_PATTERN);
		String timePattern = Settings.getString(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_TIME_PATTERN, Bundle.SETTINGS, DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_TIME_PATTERN);
		final Locales locale = L10nUtil.getLocales(massMail.getLocale());
		InputFieldValueStringAdapterBase listEntryTagFieldValueAdapter = new InputFieldValueStringAdapterBase<ProbandListEntryTagValueOutVO>() {

			private final static String SELECTION_SET_VALUES_SEPARATOR = ", ";

			@Override
			protected boolean getBooleanValue(ProbandListEntryTagValueOutVO value) {
				return value.getBooleanValue();
			}

			@Override
			protected String getCheckboxString(boolean value) {
				return L10nUtil.getString(locale,
						value ? MessageCodes.MASS_MAIL_INPUT_FIELD_VALUE_CHECKBOX_CHECKED : MessageCodes.MASS_MAIL_INPUT_FIELD_VALUE_CHECKBOX_UNCHECKED,
						value ? DefaultMessages.MASS_MAIL_INPUT_FIELD_VALUE_CHECKBOX_CHECKED : DefaultMessages.MASS_MAIL_INPUT_FIELD_VALUE_CHECKBOX_UNCHECKED);
			}

			@Override
			protected DateFormat getDateFormat(boolean isUserTimeZone) {
				return Settings.getSimpleDateFormat(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_DATE_PATTERN, Bundle.SETTINGS, DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_DATE_PATTERN,
						locale);
			}

			@Override
			protected DateFormat getDateTimeFormat(boolean isUserTimeZone) {
				return Settings.getSimpleDateFormat(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_DATETIME_PATTERN, Bundle.SETTINGS,
						DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_DATETIME_PATTERN, locale);
			}

			@Override
			protected Date getDateValue(ProbandListEntryTagValueOutVO value) {
				return value.getDateValue();
			}

			@Override
			protected String getDecimalSeparator() {
				return Settings.getString(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_DECIMAL_SEPARATOR, Bundle.SETTINGS, DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_DECIMAL_SEPARATOR);
			}

			@Override
			protected String getFileName(ProbandListEntryTagValueOutVO value) {
				return value.getFileValue() != null ? value.getFileValue().getFileName() : null;
			}

			@Override
			protected Long getFileSize(ProbandListEntryTagValueOutVO value) {
				return value.getFileValue() != null ? value.getFileValue().getSize() : null;
			}

			@Override
			protected Double getFloatValue(ProbandListEntryTagValueOutVO value) {
				return value.getFloatValue();
			}

			@Override
			protected InputFieldOutVO getInputField(ProbandListEntryTagValueOutVO value) {
				return value != null ? value.getTag().getField() : null;
			}

			@Override
			protected Long getLongValue(ProbandListEntryTagValueOutVO value) {
				return value.getLongValue();
			}

			@Override
			protected Collection<InputFieldSelectionSetValueOutVO> getSelectionSetValues(ProbandListEntryTagValueOutVO value) {
				return value.getSelectionValues();
			}

			@Override
			protected String getSelectionSetValuesSeparator() {
				return SELECTION_SET_VALUES_SEPARATOR;
			}

			@Override
			protected Integer getTextClipMaxLength() {
				return null;
			}

			@Override
			protected String getTextValue(ProbandListEntryTagValueOutVO value) {
				return value.getTextValue();
			}

			@Override
			protected DateFormat getTimeFormat(boolean isUserTimeZone) {
				return Settings.getSimpleDateFormat(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_TIME_PATTERN, Bundle.SETTINGS, DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_TIME_PATTERN,
						locale);
			}

			@Override
			protected Date getTimestampValue(ProbandListEntryTagValueOutVO value) {
				return value.getTimestampValue();
			}

			@Override
			protected Date getTimeValue(ProbandListEntryTagValueOutVO value) {
				return value.getTimeValue();
			}

			@Override
			protected LightInputFieldUnitOutVO getUnit(ProbandListEntryTagValueOutVO value) {
				return value.getUnit();
			}
		};
		Iterator<KeyValueString> voFieldIt = getMassMailTemplateModelKeyValueIterator(MassMailOutVO.class, enumerateEntities, excludeEncryptedFields);
		while (voFieldIt.hasNext()) {
			KeyValueString keyValuePair = voFieldIt.next();
			Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(massMail).iterator();
			while (indexesKeysIt.hasNext()) {
				ArrayList<Object> indexesKeys = indexesKeysIt.next();
				model.put(MassMailMessageTemplateParameters.MASS_MAIL_PREFIX + keyValuePair.getKey(indexesKeys),
						keyValuePair.getValue(locale, massMail, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
								excludeEncryptedFields));
			}
		}
		voFieldIt = getMassMailTemplateModelKeyValueIterator(ProbandOutVO.class, enumerateEntities, excludeEncryptedFields);
		while (voFieldIt.hasNext()) {
			KeyValueString keyValuePair = voFieldIt.next();
			Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(proband).iterator();
			while (indexesKeysIt.hasNext()) {
				ArrayList<Object> indexesKeys = indexesKeysIt.next();
				model.put(MassMailMessageTemplateParameters.PROBAND_PREFIX + keyValuePair.getKey(indexesKeys),
						keyValuePair.getValue(locale, proband, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
								excludeEncryptedFields));
			}
		}
		model.put(MassMailMessageTemplateParameters.PROBAND_CREATED_DATE, "");
		try {
			JournalEntry journalEntry = journalEntryDao.findSystemMessages(JournalModule.PROBAND_JOURNAL, proband.getId(), SystemMessageCodes.PROBAND_CREATED, null).iterator()
					.next();
			model.put(MassMailMessageTemplateParameters.PROBAND_CREATED_DATE,
					Settings.getSimpleDateFormat(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_DATE_PATTERN, Bundle.SETTINGS, DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_DATE_PATTERN,
							locale).format(journalEntry.getRealTimestamp() != null ? journalEntry.getRealTimestamp() : journalEntry.getModifiedTimestamp()));
		} catch (Exception e) {
		}
		model.put(MassMailMessageTemplateParameters.PROBAND_TAG_VALUES, new ArrayList());
		model.put(MassMailMessageTemplateParameters.PROBAND_CONTACT_DETAIL_VALUES, new ArrayList());
		model.put(MassMailMessageTemplateParameters.PROBAND_ADDRESSES, new ArrayList());
		model.put(MassMailMessageTemplateParameters.DIAGNOSES, new ArrayList());
		model.put(MassMailMessageTemplateParameters.PROCEDURES, new ArrayList());
		model.put(MassMailMessageTemplateParameters.MEDICATIONS, new ArrayList());
		model.put(MassMailMessageTemplateParameters.BANK_ACCOUNTS, new ArrayList());
		if (proband != null) {
			Collection models = new ArrayList();
			Collection probandTagValues = probandTagValueDao.findByProband(proband.getId(), null);
			probandTagValueDao.toProbandTagValueOutVOCollection(probandTagValues);
			Iterator probandTagValuesIt = probandTagValues.iterator();
			while (probandTagValuesIt.hasNext()) {
				ProbandTagValueOutVO probandTagValue = (ProbandTagValueOutVO) probandTagValuesIt.next();
				Map probandTagValueModel = CoreUtil.createEmptyTemplateModel();
				voFieldIt = getMassMailTemplateModelKeyValueIterator(ProbandTagValueOutVO.class, enumerateEntities, excludeEncryptedFields);
				while (voFieldIt.hasNext()) {
					KeyValueString keyValuePair = voFieldIt.next();
					Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(probandTagValue).iterator();
					while (indexesKeysIt.hasNext()) {
						ArrayList<Object> indexesKeys = indexesKeysIt.next();
						probandTagValueModel.put(keyValuePair.getKey(indexesKeys),
								keyValuePair.getValue(locale, probandTagValue, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
										excludeEncryptedFields));
					}
				}
				models.add(probandTagValueModel);
			}
			model.put(MassMailMessageTemplateParameters.PROBAND_TAG_VALUES, models);
			models = new ArrayList();
			Collection probandContactDetailValues = probandContactDetailValueDao.findByProband(proband.getId(), null, null, null, null, null);
			probandContactDetailValueDao.toProbandContactDetailValueOutVOCollection(probandContactDetailValues);
			Iterator probandContactDetailValuesIt = probandContactDetailValues.iterator();
			while (probandContactDetailValuesIt.hasNext()) {
				ProbandContactDetailValueOutVO probandContactDetailValue = (ProbandContactDetailValueOutVO) probandContactDetailValuesIt.next();
				Map probandContactDetailValueModel = CoreUtil.createEmptyTemplateModel();
				voFieldIt = getMassMailTemplateModelKeyValueIterator(ProbandContactDetailValueOutVO.class, enumerateEntities, excludeEncryptedFields);
				while (voFieldIt.hasNext()) {
					KeyValueString keyValuePair = voFieldIt.next();
					Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(probandContactDetailValue).iterator();
					while (indexesKeysIt.hasNext()) {
						ArrayList<Object> indexesKeys = indexesKeysIt.next();
						probandContactDetailValueModel.put(keyValuePair.getKey(indexesKeys),
								keyValuePair.getValue(locale, probandContactDetailValue, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
										excludeEncryptedFields));
					}
				}
				models.add(probandContactDetailValueModel);
			}
			model.put(MassMailMessageTemplateParameters.PROBAND_CONTACT_DETAIL_VALUES, models);
			models = new ArrayList();
			Collection probandAddresses = probandAddressDao.findByProband(proband.getId(), null, null, null, null);
			probandAddressDao.toProbandAddressOutVOCollection(probandAddresses);
			Iterator probandAddressesIt = probandAddresses.iterator();
			while (probandAddressesIt.hasNext()) {
				ProbandAddressOutVO probandAddress = (ProbandAddressOutVO) probandAddressesIt.next();
				Map probandAddressModel = CoreUtil.createEmptyTemplateModel();
				voFieldIt = getMassMailTemplateModelKeyValueIterator(ProbandAddressOutVO.class, enumerateEntities, excludeEncryptedFields);
				while (voFieldIt.hasNext()) {
					KeyValueString keyValuePair = voFieldIt.next();
					Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(probandAddress).iterator();
					while (indexesKeysIt.hasNext()) {
						ArrayList<Object> indexesKeys = indexesKeysIt.next();
						probandAddressModel.put(keyValuePair.getKey(indexesKeys),
								keyValuePair.getValue(locale, probandAddress, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
										excludeEncryptedFields));
					}
				}
				models.add(probandAddressModel);
			}
			model.put(MassMailMessageTemplateParameters.PROBAND_ADDRESSES, models);
			models = new ArrayList();
			Collection diagnoses = diagnosisDao.findByProband(proband.getId(), null);
			diagnosisDao.toDiagnosisOutVOCollection(diagnoses);
			Iterator diagnosesIt = diagnoses.iterator();
			while (diagnosesIt.hasNext()) {
				DiagnosisOutVO diagnosis = (DiagnosisOutVO) diagnosesIt.next();
				Map diagnosesModel = CoreUtil.createEmptyTemplateModel();
				voFieldIt = getMassMailTemplateModelKeyValueIterator(DiagnosisOutVO.class, enumerateEntities, excludeEncryptedFields);
				while (voFieldIt.hasNext()) {
					KeyValueString keyValuePair = voFieldIt.next();
					Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(diagnosis).iterator();
					while (indexesKeysIt.hasNext()) {
						ArrayList<Object> indexesKeys = indexesKeysIt.next();
						diagnosesModel.put(keyValuePair.getKey(indexesKeys),
								keyValuePair.getValue(locale, diagnosis, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
										excludeEncryptedFields));
					}
				}
				models.add(diagnosesModel);
			}
			model.put(MassMailMessageTemplateParameters.DIAGNOSES, models);
			models = new ArrayList();
			Collection procedures = procedureDao.findByProband(proband.getId(), null);
			procedureDao.toProcedureOutVOCollection(procedures);
			Iterator proceduresIt = procedures.iterator();
			while (proceduresIt.hasNext()) {
				ProcedureOutVO procedure = (ProcedureOutVO) proceduresIt.next();
				Map proceduresModel = CoreUtil.createEmptyTemplateModel();
				voFieldIt = getMassMailTemplateModelKeyValueIterator(ProcedureOutVO.class, enumerateEntities, excludeEncryptedFields);
				while (voFieldIt.hasNext()) {
					KeyValueString keyValuePair = voFieldIt.next();
					Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(procedure).iterator();
					while (indexesKeysIt.hasNext()) {
						ArrayList<Object> indexesKeys = indexesKeysIt.next();
						proceduresModel.put(keyValuePair.getKey(indexesKeys),
								keyValuePair.getValue(locale, procedure, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
										excludeEncryptedFields));
					}
				}
				models.add(proceduresModel);
			}
			model.put(MassMailMessageTemplateParameters.PROCEDURES, models);
			models = new ArrayList();
			Collection medications = medicationDao.findByProband(proband.getId(), null);
			medicationDao.toMedicationOutVOCollection(medications);
			Iterator medicationsIt = medications.iterator();
			while (medicationsIt.hasNext()) {
				MedicationOutVO medication = (MedicationOutVO) medicationsIt.next();
				Map medicationsModel = CoreUtil.createEmptyTemplateModel();
				voFieldIt = getMassMailTemplateModelKeyValueIterator(MedicationOutVO.class, enumerateEntities, excludeEncryptedFields);
				while (voFieldIt.hasNext()) {
					KeyValueString keyValuePair = voFieldIt.next();
					Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(medication).iterator();
					while (indexesKeysIt.hasNext()) {
						ArrayList<Object> indexesKeys = indexesKeysIt.next();
						medicationsModel.put(keyValuePair.getKey(indexesKeys),
								keyValuePair.getValue(locale, medication, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
										excludeEncryptedFields));
					}
				}
				models.add(medicationsModel);
			}
			model.put(MassMailMessageTemplateParameters.MEDICATIONS, models);
			models = new ArrayList();
			Collection bankAccounts = bankAccountDao.findByProband(proband.getId(), null, null, null);
			bankAccountDao.toBankAccountOutVOCollection(bankAccounts);
			Iterator bankAccountsIt = bankAccounts.iterator();
			while (bankAccountsIt.hasNext()) {
				BankAccountOutVO bankAccount = (BankAccountOutVO) bankAccountsIt.next();
				Map bankAccountsModel = CoreUtil.createEmptyTemplateModel();
				voFieldIt = getMassMailTemplateModelKeyValueIterator(BankAccountOutVO.class, enumerateEntities, excludeEncryptedFields);
				while (voFieldIt.hasNext()) {
					KeyValueString keyValuePair = voFieldIt.next();
					Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(bankAccount).iterator();
					while (indexesKeysIt.hasNext()) {
						ArrayList<Object> indexesKeys = indexesKeysIt.next();
						bankAccountsModel.put(keyValuePair.getKey(indexesKeys),
								keyValuePair.getValue(locale, bankAccount, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
										excludeEncryptedFields));
					}
				}
				models.add(bankAccountsModel);
			}
			model.put(MassMailMessageTemplateParameters.BANK_ACCOUNTS, models);
		}
		model.put(MassMailMessageTemplateParameters.TRIAL_TAG_VALUES, new ArrayList());
		model.put(MassMailMessageTemplateParameters.PROBAND_LIST_ENTRY_TAG_VALUES, new ArrayList());
		model.put(MassMailMessageTemplateParameters.TRIAL_INVENTORY_BOOKINGS, new ArrayList());
		model.put(MassMailMessageTemplateParameters.PROBAND_INVENTORY_BOOKINGS, new ArrayList());
		ProbandListEntryOutVO probandListEntry = null;
		if (massMail.getTrial() != null) {
			Collection models = new ArrayList();
			Collection trialTagValues = trialTagValueDao.findByTrial(massMail.getTrial().getId(), null);
			trialTagValueDao.toTrialTagValueOutVOCollection(trialTagValues);
			Iterator trialTagValuesIt = trialTagValues.iterator();
			while (trialTagValuesIt.hasNext()) {
				TrialTagValueOutVO trialTagValue = (TrialTagValueOutVO) trialTagValuesIt.next();
				Map trialTagValueModel = CoreUtil.createEmptyTemplateModel();
				voFieldIt = getMassMailTemplateModelKeyValueIterator(TrialTagValueOutVO.class, enumerateEntities, excludeEncryptedFields);
				while (voFieldIt.hasNext()) {
					KeyValueString keyValuePair = voFieldIt.next();
					Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(trialTagValue).iterator();
					while (indexesKeysIt.hasNext()) {
						ArrayList<Object> indexesKeys = indexesKeysIt.next();
						trialTagValueModel.put(keyValuePair.getKey(indexesKeys),
								keyValuePair.getValue(locale, trialTagValue, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
										excludeEncryptedFields));
					}
				}
				models.add(trialTagValueModel);
			}
			model.put(MassMailMessageTemplateParameters.TRIAL_TAG_VALUES, models);
			if (proband != null) {
				probandListEntry = probandListEntryDao.toProbandListEntryOutVO(probandListEntryDao.findByTrialProband(massMail.getTrial().getId(), proband.getId()));
				if (probandListEntry != null) {
					models = new ArrayList();
					Collection listEntryTagValues = probandListEntryTagValueDao.findByListEntryListEntryTag(probandListEntry.getId(), null);
					probandListEntryTagValueDao.toProbandListEntryTagValueOutVOCollection(listEntryTagValues);
					Iterator listEntryTagValuesIt = listEntryTagValues.iterator();
					while (listEntryTagValuesIt.hasNext()) {
						ProbandListEntryTagValueOutVO listEntryTagValue = (ProbandListEntryTagValueOutVO) listEntryTagValuesIt.next();
						Map listEntryTagValueModel = CoreUtil.createEmptyTemplateModel();
						voFieldIt = getMassMailTemplateModelKeyValueIterator(ProbandListEntryTagValueOutVO.class, enumerateEntities, excludeEncryptedFields);
						while (voFieldIt.hasNext()) {
							KeyValueString keyValuePair = voFieldIt.next();
							Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(listEntryTagValue).iterator();
							while (indexesKeysIt.hasNext()) {
								ArrayList<Object> indexesKeys = indexesKeysIt.next();
								listEntryTagValueModel.put(keyValuePair.getKey(indexesKeys),
										keyValuePair.getValue(locale, listEntryTagValue, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
												excludeEncryptedFields));
							}
						}
						listEntryTagValueModel.put(MassMailMessageTemplateParameters.PROBAND_LIST_ENTRY_TAG_VALUES_VALUE,
								listEntryTagFieldValueAdapter.toString(listEntryTagValue));
						models.add(listEntryTagValueModel);
					}
					model.put(MassMailMessageTemplateParameters.PROBAND_LIST_ENTRY_TAG_VALUES, models);
					models = new ArrayList();
					Iterator visitScheduleItemsIt = massMail.getVisitScheduleItems().iterator();
					HashSet<Long> visitScheduleItemIds = new HashSet<Long>();
					while (visitScheduleItemsIt.hasNext()) {
						visitScheduleItemIds.add(((VisitScheduleItemOutVO) visitScheduleItemsIt.next()).getId());
					}
					model.put(MassMailMessageTemplateParameters.VISIT_SCHEDULE_ITEM, CoreUtil.createEmptyTemplateModel());
					Collection visitScheduleItems = visitScheduleItemDao.findByInterval(massMail.getTrial().getId(),
							probandListEntry.getGroup() != null ? probandListEntry.getGroup().getId() : null, proband.getId(), false, null, null);
					visitScheduleItemDao.toVisitScheduleItemOutVOCollection(visitScheduleItems);
					visitScheduleItems = new ArrayList(visitScheduleItems);
					Collections.sort((ArrayList) visitScheduleItems, new VisitScheduleItemIntervalComparator(false));
					visitScheduleItemsIt = visitScheduleItems.iterator();
					while (visitScheduleItemsIt.hasNext()) {
						VisitScheduleItemOutVO visitScheduleItem = (VisitScheduleItemOutVO) visitScheduleItemsIt.next();
						Map visitScheduleItemModel = CoreUtil.createEmptyTemplateModel();
						voFieldIt = getMassMailTemplateModelKeyValueIterator(VisitScheduleItemOutVO.class, enumerateEntities, excludeEncryptedFields);
						while (voFieldIt.hasNext()) {
							KeyValueString keyValuePair = voFieldIt.next();
							Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(visitScheduleItem).iterator();
							while (indexesKeysIt.hasNext()) {
								ArrayList<Object> indexesKeys = indexesKeysIt.next();
								visitScheduleItemModel.put(keyValuePair.getKey(indexesKeys),
										keyValuePair.getValue(locale, visitScheduleItem, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
												excludeEncryptedFields));
							}
						}
						if (visitScheduleItemIds.contains(visitScheduleItem.getId())) {
							models.add(visitScheduleItemModel);
						}
						if (visitScheduleItem.getName().equals(token)) {
							model.put(MassMailMessageTemplateParameters.VISIT_SCHEDULE_ITEM, visitScheduleItemModel);
						}
					}
					model.put(MassMailMessageTemplateParameters.VISIT_SCHEDULE_ITEMS, models);
					//					visitScheduleItems = visitScheduleItemDao.findByInterval(massMail.getTrial().getId(),
					//							probandListEntry.getGroup() != null ? probandListEntry.getGroup().getId() : null, proband.getId(), false, CommonUtil.dateToTimestamp(now), null);
					//					visitScheduleItemDao.toVisitScheduleItemOutVOCollection(visitScheduleItems);
					//					visitScheduleItems = new ArrayList(visitScheduleItems);
					//					Collections.sort((ArrayList) visitScheduleItems, new VisitScheduleItemIntervalComparator(false));
					//					visitScheduleItemsIt = visitScheduleItems.iterator();
					//					Map visitScheduleItemModel = CoreUtil.createEmptyTemplateModel();
					//					while (visitScheduleItemsIt.hasNext()) {
					//						VisitScheduleItemOutVO visitScheduleItem = (VisitScheduleItemOutVO) visitScheduleItemsIt.next();
					//						if (visitScheduleItemIds.contains(visitScheduleItem.getId())) {
					//							voFieldIt = getMassMailTemplateModelKeyValueIterator(VisitScheduleItemOutVO.class, enumerateEntities, excludeEncryptedFields);
					//							while (voFieldIt.hasNext()) {
					//								KeyValueString keyValuePair = voFieldIt.next();
					//								Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(visitScheduleItem).iterator();
					//								while (indexesKeysIt.hasNext()) {
					//									ArrayList<Object> indexesKeys = indexesKeysIt.next();
					//									visitScheduleItemModel.put(keyValuePair.getKey(indexesKeys),
					//											keyValuePair.getValue(locale, visitScheduleItem, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
					//													excludeEncryptedFields));
					//								}
					//							}
					//							break;
					//						}
					//					}
					//					model.put(MassMailMessageTemplateParameters.NEXT_VISIT_SCHEDULE_ITEM, visitScheduleItemModel);
					model.put(MassMailMessageTemplateParameters.ECRF_STATUS_ENTRY, CoreUtil.createEmptyTemplateModel());
					if (token != null) {
						boolean ecrfStatusEntryFound = false;
						Iterator ecrfIt = ecrfDao.findByTrialActiveSorted(massMail.getTrial().getId(), null, true, null).iterator();
						while (!ecrfStatusEntryFound && ecrfIt.hasNext()) {
							ECRF ecrf = (ECRF) ecrfIt.next();
							ECRFOutVO ecrfVO = ecrfDao.toECRFOutVO(ecrf);
							ArrayList<Visit> visits = new ArrayList<Visit>(ecrf.getVisits());
							if (visits.size() == 0) {
								visits.add(null);
							}
							Iterator<Visit> visitIt = visits.iterator();
							while (!ecrfStatusEntryFound && visitIt.hasNext()) {
								Visit visit = visitIt.next();
								VisitOutVO visitVO = visitDao.toVisitOutVO(visit);
								Iterator<Long> repeatIndexIt = getEcrfRepeatIndexes(ecrf, probandListEntry.getId(), visit != null ? visit.getId() : null, null, false,
										ecrfStatusEntryDao).iterator();
								while (!ecrfStatusEntryFound && repeatIndexIt.hasNext()) {
									Long repeatIndex = repeatIndexIt.next();
									if (token.equals(ECRFDaoImpl.getUniqueEcrfName(ecrfVO, visitVO, repeatIndex))) {
										ECRFStatusEntry statusEntry = ecrfStatusEntryDao.findByListEntryEcrfVisit(probandListEntry.getId(), ecrf.getId(),
												visit != null ? visit.getId() : null, repeatIndex);
										if (statusEntry != null) {
											ECRFStatusEntryVO statusEntryVO = ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry);
											Map ecrfStatusEntryModel = CoreUtil.createEmptyTemplateModel();
											voFieldIt = getMassMailTemplateModelKeyValueIterator(ECRFStatusEntryVO.class, enumerateEntities, excludeEncryptedFields);
											while (voFieldIt.hasNext()) {
												KeyValueString keyValuePair = voFieldIt.next();
												Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(statusEntryVO).iterator();
												while (indexesKeysIt.hasNext()) {
													ArrayList<Object> indexesKeys = indexesKeysIt.next();
													ecrfStatusEntryModel.put(keyValuePair.getKey(indexesKeys),
															keyValuePair.getValue(locale, statusEntryVO, indexesKeys, datetimePattern, datePattern, timePattern,
																	enumerateEntities, excludeEncryptedFields));
												}
											}
											model.put(MassMailMessageTemplateParameters.ECRF_STATUS_ENTRY, ecrfStatusEntryModel);
											ecrfStatusEntryFound = true;
										}
									}
								}
							}
						}
					}
				}
				models = new ArrayList();
				Collection inventoryBookings = inventoryBookingDao.findByProbandTrial(proband.getId(), massMail.getTrial().getId(), true, null, true);
				inventoryBookingDao.toInventoryBookingOutVOCollection(inventoryBookings);
				Iterator inventoryBookingsIt = inventoryBookings.iterator();
				while (inventoryBookingsIt.hasNext()) {
					InventoryBookingOutVO inventoryBooking = (InventoryBookingOutVO) inventoryBookingsIt.next();
					Map inventoryBookingModel = CoreUtil.createEmptyTemplateModel();
					voFieldIt = getMassMailTemplateModelKeyValueIterator(InventoryBookingOutVO.class, enumerateEntities, excludeEncryptedFields);
					while (voFieldIt.hasNext()) {
						KeyValueString keyValuePair = voFieldIt.next();
						Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(inventoryBooking).iterator();
						while (indexesKeysIt.hasNext()) {
							ArrayList<Object> indexesKeys = indexesKeysIt.next();
							inventoryBookingModel.put(keyValuePair.getKey(indexesKeys),
									keyValuePair.getValue(locale, inventoryBooking, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
											excludeEncryptedFields));
						}
					}
					models.add(inventoryBookingModel);
				}
				model.put(MassMailMessageTemplateParameters.TRIAL_INVENTORY_BOOKINGS, models);
				model.put(MassMailMessageTemplateParameters.PROBAND_INVENTORY_BOOKINGS, models);
			}
		}
		voFieldIt = getMassMailTemplateModelKeyValueIterator(ProbandListEntryOutVO.class, enumerateEntities, excludeEncryptedFields);
		while (voFieldIt.hasNext()) {
			KeyValueString keyValuePair = voFieldIt.next();
			Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(probandListEntry).iterator();
			while (indexesKeysIt.hasNext()) {
				ArrayList<Object> indexesKeys = indexesKeysIt.next();
				model.put(MassMailMessageTemplateParameters.PROBAND_LIST_ENTRY_OUT_VO_PREFIX + keyValuePair.getKey(indexesKeys),
						keyValuePair.getValue(locale, probandListEntry, indexesKeys, datetimePattern, datePattern, timePattern, enumerateEntities,
								excludeEncryptedFields));
			}
		}
		model.put(MassMailMessageTemplateParameters.SUBJECT, "");
		model.put(MassMailMessageTemplateParameters.PROBAND_SALUTATION, "");
		model.put(MassMailMessageTemplateParameters.PHYSICIAN_SALUTATION, "");
		if (massMail != null) {
			model.put(MassMailMessageTemplateParameters.SUBJECT,
					getMassMailSubject(massMail.getSubjectFormat(), locale, massMail.getMaleSalutation(), massMail.getFemaleSalutation(), proband, massMail.getTrial(),
							massMail.getProbandListStates(), massMail.getEcrfStates(), token));
			model.put(MassMailMessageTemplateParameters.PROBAND_SALUTATION,
					CommonUtil.getGenderSpecificSalutation(proband, massMail.getMaleSalutation(), massMail.getFemaleSalutation()));
			if (proband != null) {
				model.put(MassMailMessageTemplateParameters.PHYSICIAN_SALUTATION,
						CommonUtil.getGenderSpecificSalutation(proband.getPhysician(), massMail.getMaleSalutation(), massMail.getFemaleSalutation()));
			}
		}
		model.put(
				MassMailMessageTemplateParameters.MASS_MAIL_BEACON_UNSUBSCRIBE_URL, MessageFormat.format(BEACON_UNSUBSCRIBE_URL, Settings.getHttpBaseUrl(),
						CommonUtil.UNSUBSCRIBE_PATH, beacon != null ? beacon : DUMMY_BEACON));
		model.put(
				MassMailMessageTemplateParameters.PROBAND_BEACON_UNSUBSCRIBE_URL, MessageFormat.format(BEACON_UNSUBSCRIBE_URL, Settings.getHttpBaseUrl(),
						CommonUtil.UNSUBSCRIBE_PATH, proband != null ? proband.getBeacon() : DUMMY_BEACON));
		model.put(
				MassMailMessageTemplateParameters.MASS_MAIL_BEACON_CONFIRM_URL, MessageFormat.format(BEACON_CONFIRM_URL, Settings.getHttpBaseUrl(),
						CommonUtil.CONFIRM_PATH, beacon != null ? beacon : DUMMY_BEACON));
		model.put(
				MassMailMessageTemplateParameters.PROBAND_BEACON_CONFIRM_URL, MessageFormat.format(BEACON_CONFIRM_URL, Settings.getHttpBaseUrl(),
						CommonUtil.CONFIRM_PATH, proband != null ? proband.getBeacon() : DUMMY_BEACON));
		model.put(
				MassMailMessageTemplateParameters.GENERATED_ON,
				Settings.getSimpleDateFormat(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_DATETIME_PATTERN, Bundle.SETTINGS,
						DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_DATETIME_PATTERN, locale).format(now));
		model.put(
				MassMailMessageTemplateParameters.INSTANCE_NAME, Settings.getInstanceName());
		model.put(
				MassMailMessageTemplateParameters.HTTP_BASE_URL, Settings.getHttpBaseUrl());
		model.put(
				MassMailMessageTemplateParameters.HTTP_DOMAIN_NAME, Settings.getHttpDomainName());
		model.put(MassMailMessageTemplateParameters.STRING_UTILS, VELOCITY_STRING_UTILS);
		if (messageParameters != null && messageParameters.size() > 0) {
			model.putAll(messageParameters);
		}
		// keep getMassMailTemplateModelVariables in line with the variables put here
		return model;
	}

	private static void addMassMailTemplateModelVariables(Collection<String> variables, String prefix, Class vo, boolean enumerateEntities, boolean excludeEncryptedFields)
			throws Exception {
		Iterator<KeyValueString> voFieldIt = getMassMailTemplateModelKeyValueIterator(vo, enumerateEntities, excludeEncryptedFields);
		while (voFieldIt.hasNext()) {
			KeyValueString keyValuePair = voFieldIt.next();
			Iterator<ArrayList<Object>> indexesKeysIt = keyValuePair.getIndexesKeys(null).iterator();
			while (indexesKeysIt.hasNext()) {
				variables.add(prefix + keyValuePair.getKey(indexesKeysIt.next()));
			}
		}
	}

	private static void addMassMailTemplateModelCollectionVariables(Collection<String> variables, String name, Class itemVo, boolean enumerateEntities,
			boolean excludeEncryptedFields) throws Exception {
		variables.add(name);
		addMassMailTemplateModelVariables(variables, name + MassMailMessageTemplateParameters.TEMPLATE_VARIABLE_MEMBER_SEPARATOR, itemVo, enumerateEntities,
				excludeEncryptedFields);
	}

	public static Collection<String> getMassMailTemplateModelVariables() throws Exception {
		boolean enumerateEntities = Settings.getBoolean(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_ENTITIES, Bundle.SETTINGS,
				DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_ENTITIES);
		boolean excludeEncryptedFields = Settings.getBoolean(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_OMIT_ENCRYPTED_FIELDS, Bundle.SETTINGS,
				DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_OMIT_ENCRYPTED_FIELDS);
		TreeSet<String> variables = new TreeSet<String>();
		addMassMailTemplateModelVariables(variables, MassMailMessageTemplateParameters.MASS_MAIL_PREFIX, MassMailOutVO.class, enumerateEntities, excludeEncryptedFields);
		addMassMailTemplateModelVariables(variables, MassMailMessageTemplateParameters.PROBAND_PREFIX, ProbandOutVO.class, enumerateEntities, excludeEncryptedFields);
		addMassMailTemplateModelVariables(variables, MassMailMessageTemplateParameters.PROBAND_LIST_ENTRY_OUT_VO_PREFIX, ProbandListEntryOutVO.class, enumerateEntities,
				excludeEncryptedFields);
		variables.add(MassMailMessageTemplateParameters.PROBAND_CREATED_DATE);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.PROBAND_TAG_VALUES, ProbandTagValueOutVO.class, enumerateEntities,
				excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.PROBAND_CONTACT_DETAIL_VALUES, ProbandContactDetailValueOutVO.class,
				enumerateEntities, excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.PROBAND_ADDRESSES, ProbandAddressOutVO.class, enumerateEntities,
				excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.DIAGNOSES, DiagnosisOutVO.class, enumerateEntities, excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.PROCEDURES, ProcedureOutVO.class, enumerateEntities, excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.MEDICATIONS, MedicationOutVO.class, enumerateEntities, excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.BANK_ACCOUNTS, BankAccountOutVO.class, enumerateEntities,
				excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.TRIAL_TAG_VALUES, TrialTagValueOutVO.class, enumerateEntities,
				excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.PROBAND_LIST_ENTRY_TAG_VALUES, ProbandListEntryTagValueOutVO.class,
				enumerateEntities, excludeEncryptedFields);
		variables.add(MassMailMessageTemplateParameters.PROBAND_LIST_ENTRY_TAG_VALUES + MassMailMessageTemplateParameters.TEMPLATE_VARIABLE_MEMBER_SEPARATOR
				+ MassMailMessageTemplateParameters.PROBAND_LIST_ENTRY_TAG_VALUES_VALUE);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.VISIT_SCHEDULE_ITEMS, VisitScheduleItemOutVO.class, enumerateEntities,
				excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.VISIT_SCHEDULE_ITEM, VisitScheduleItemOutVO.class, enumerateEntities,
				excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.ECRF_STATUS_ENTRY, ECRFStatusEntryVO.class, enumerateEntities,
				excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.TRIAL_INVENTORY_BOOKINGS, InventoryBookingOutVO.class, enumerateEntities,
				excludeEncryptedFields);
		addMassMailTemplateModelCollectionVariables(variables, MassMailMessageTemplateParameters.PROBAND_INVENTORY_BOOKINGS, InventoryBookingOutVO.class, enumerateEntities,
				excludeEncryptedFields);
		variables.add(MassMailMessageTemplateParameters.SUBJECT);
		variables.add(MassMailMessageTemplateParameters.PROBAND_SALUTATION);
		variables.add(MassMailMessageTemplateParameters.PHYSICIAN_SALUTATION);
		variables.add(MassMailMessageTemplateParameters.MASS_MAIL_BEACON_UNSUBSCRIBE_URL.toString());
		variables.add(MassMailMessageTemplateParameters.PROBAND_BEACON_UNSUBSCRIBE_URL.toString());
		variables.add(MassMailMessageTemplateParameters.MASS_MAIL_BEACON_CONFIRM_URL.toString());
		variables.add(MassMailMessageTemplateParameters.PROBAND_BEACON_CONFIRM_URL.toString());
		variables.add(MassMailMessageTemplateParameters.GENERATED_ON);
		variables.add(MassMailMessageTemplateParameters.INSTANCE_NAME);
		variables.add(MassMailMessageTemplateParameters.HTTP_BASE_URL);
		variables.add(MassMailMessageTemplateParameters.HTTP_DOMAIN_NAME);
		variables.add(MassMailMessageTemplateParameters.STRING_UTILS);
		return new ArrayList<String>(variables);
	}

	/**
	 * @param lastPasswordKeys what the check of the last password returned, null if that is not known: the private key is lost
	 *                         with it then, and the user gets a new key pair
	 * @param modified the author of the journal entries, null if there is none (e.g. dbtool)
	 */
	public static Password storePassword(boolean resetLogons, boolean resetOtpSecret, Password password, User user, Timestamp timestamp,
			Password lastPassword, String plainNewPassword,
			String plainDepartmentPassword,
			PasswordKeys lastPasswordKeys, User modified,
			PasswordDao passwordDao, KeyPairDao keyPairDao, JournalEntryDao journalEntryDao) throws Exception {
		String otpSecret = null;
		if (lastPassword != null) {
			password.setShowOtpRegistrationInfo(lastPassword.isShowOtpRegistrationInfo());
		} else {
			password.setShowOtpRegistrationInfo(false);
		}
		if (!resetOtpSecret && password.getOtpType() != null) {
			// no secret to take over (first password, or the last one had none): a new one, also without the reset flag
			if (lastPassword != null && lastPassword.getEncryptedOtpSecret() != null && lastPassword.getEncryptedOtpSecret().length > 0) {
				resetOtpSecret = !password.getOtpType().equals(lastPassword.getOtpType());
			} else {
				resetOtpSecret = true;
			}
		}
		if (resetOtpSecret) {
			if (password.getOtpType() != null) {
				OTPAuthenticator otpAuthenticator = OTPAuthenticator.getInstance(password.getOtpType());
				otpSecret = otpAuthenticator.createOtpSecret();
				password.setShowOtpRegistrationInfo(otpAuthenticator.hasOtpRegistrationInfo());
			}
		} else {
			if (lastPassword != null) {
				otpSecret = CryptoUtil.decryptOtpSecret(lastPassword, CryptoUtil.getDepartmentPasswordKey(user.getDepartment(), plainDepartmentPassword));
			}
		}
		DepartmentPasswordKey departmentPasswordKey = CryptoUtil.getDepartmentPasswordKey(user.getDepartment(), plainDepartmentPassword);
		SigningKey signingKey = CryptoUtil.encryptPasswords(password, plainNewPassword, departmentPasswordKey, otpSecret);
		password.setSuccessfulLogons((resetLogons || password.isProlongable() || lastPassword == null) ? 0l : lastPassword.getSuccessfulLogons());
		password.setWrongPasswordAttemptsSinceLastSuccessfulLogon(0l);
		password.setLastLogonAttemptHost(null);
		password.setLastLogonAttemptTimestamp(null);
		password.setLastSuccessfulLogonHost(null);
		password.setLastSuccessfulLogonTimestamp(null);
		password.setTimestamp((resetLogons || password.isProlongable() || lastPassword == null) ? timestamp : lastPassword.getTimestamp());
		password.setPreviousPassword(lastPassword);
		password.setUser(user);
		user.getPasswords().add(password);
		password = passwordDao.create(password);
		user.setLastPassword(password); // criteria path user.lastPassword (user search)
		Timestamp now = new Timestamp(System.currentTimeMillis());
		if (lastPassword != null && lastPasswordKeys != null) {
			UserKeyPairs.changePassword(user, lastPassword, lastPasswordKeys, signingKey, departmentPasswordKey, now, keyPairDao);
		} else {
			List<KeyPair> earlierKeyPairs = UserKeyPairs.renew(user, signingKey, now, keyPairDao);
			if (!earlierKeyPairs.isEmpty()) {
				// nobody can tell any more whether they are the user's
				logKeyPairMessage(user, passwordDao.toPasswordOutVO(password), SystemMessageCodes.KEY_PAIR_REPLACED, UserKeyPairs.toString(earlierKeyPairs), now, modified,
						journalEntryDao);
			}
		}
		// last: the authenticator secret and the key pairs were taken over from it
		if (lastPassword != null && CryptoUtil.clearFormerPassword(lastPassword)) {
			passwordDao.update(lastPassword);
		}
		return password;
	}

	/**
	 * A password with an OTP type but without an authenticator secret gets one. For passwords from before
	 * {@link #createPassword} made sure of it: they stayed without a secret until the next password change, so a logon
	 * from an untrusted host asked for a code that could not match. Called at the logon, where the plain password
	 * (the key of the secret) is known. The caller saves the password.
	 *
	 * @return true if a secret was created
	 */
	public static boolean isOtpSecretMissing(Password password, String plainPassword) {
		return password != null && password.getOtpType() != null && plainPassword != null
				&& (password.getEncryptedOtpSecret() == null || password.getEncryptedOtpSecret().length == 0);
	}

	public static boolean createMissingOtpSecret(Password password, String plainPassword) throws Exception {
		if (!isOtpSecretMissing(password, plainPassword)) {
			return false;
		}
		OTPAuthenticator otpAuthenticator = OTPAuthenticator.getInstance(password.getOtpType());
		CryptoUtil.encryptOtpSecret(password, plainPassword, otpAuthenticator.createOtpSecret());
		password.setShowOtpRegistrationInfo(otpAuthenticator.hasOtpRegistrationInfo());
		return true;
	}

	public static PasswordOutVO createPassword(boolean resetLogons, boolean resetOtpSecret, Password password, User user, Timestamp timestamp, Password lastPassword,
			String plainNewPassword,
			String plainDepartmentPassword,
			PasswordKeys lastPasswordKeys, User modified,
			PasswordDao passwordDao, KeyPairDao keyPairDao, JournalEntryDao journalEntryDao) throws Exception {
		password = storePassword(resetLogons, resetOtpSecret, password, user, timestamp, lastPassword, plainNewPassword, plainDepartmentPassword, lastPasswordKeys, modified,
				passwordDao, keyPairDao, journalEntryDao);
		PasswordOutVO result = passwordDao.toPasswordOutVO(password);
		logSystemMessage(user, result.getInheritedUser(), timestamp, modified, SystemMessageCodes.PASSWORD_CREATED, result, null, journalEntryDao);
		return result;
	}

	public static void notifyPasswordChanged(Password password, Password lastPassword, boolean byAdmin, boolean resetOtpSecret, NotificationDao notificationDao)
			throws Exception {
		if (lastPassword == null) {
			return; // the user's first password: see the user account notification
		}
		User user = password.getUser();
		boolean hadOtp = lastPassword.isEnable2fa();
		Map messageParameters = CoreUtil.createEmptyTemplateModel();
		messageParameters.put(NotificationMessageTemplateParameters.PASSWORD_CHANGED_BY_ADMIN, byAdmin);
		messageParameters.put(NotificationMessageTemplateParameters.LDAP_AUTH_METHOD,
				AuthenticationType.LDAP.equals(user.getAuthMethod()));
		messageParameters.put(NotificationMessageTemplateParameters.OTP_RESET,
				hadOtp && password.isEnable2fa() && (resetOtpSecret || !password.getOtpType().equals(lastPassword.getOtpType())));
		messageParameters.put(NotificationMessageTemplateParameters.OTP_DISABLED, hadOtp && !password.isEnable2fa());
		notificationDao.addPasswordChangedNotification(password, new Date(), messageParameters);
	}

	public static ECRFFieldValueInVO createPresetEcrfFieldInValue(ECRFField ecrfField, long listEntryId, Long visitId, Long repeatIndex, Long index,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) {
		ECRFFieldValueInVO ecrfFieldValueIn = new ECRFFieldValueInVO();
		InputField inputField = ecrfField.getField();
		if (ecrfField.isSeries()) {
			ecrfFieldValueIn.setIndex(index);
		} else {
			ecrfFieldValueIn.setIndex(null);
		}
		ecrfFieldValueIn.setEcrfFieldId(ecrfField.getId());
		ecrfFieldValueIn.setVisitId(visitId);
		ecrfFieldValueIn.setRepeatIndex(repeatIndex);
		ecrfFieldValueIn.setListEntryId(listEntryId);
		ecrfFieldValueIn.setReasonForChange(null);
		Boolean booleanPreset = inputField.getBooleanPreset();
		ecrfFieldValueIn.setBooleanValue(booleanPreset == null ? false : booleanPreset.booleanValue());
		ecrfFieldValueIn.setDateValue(CoreUtil.forceDate(inputField.getDatePreset()));
		ecrfFieldValueIn.setTimeValue(CoreUtil.forceDate(inputField.getTimePreset()));
		ecrfFieldValueIn.setFloatValue(inputField.getFloatPreset());
		ecrfFieldValueIn.setUnitId(InputFieldUnits.getPresetUnitId(inputField));
		ecrfFieldValueIn.setLongValue(inputField.getLongPreset());
		ecrfFieldValueIn.setTimestampValue(inputField.getTimestampPreset());
		ecrfFieldValueIn.setInkValues(null);
		if (InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType())) {
			ecrfFieldValueIn.setTextValue(getAutocompletePresetValue(inputField.getId(), inputFieldSelectionSetValueDao));
		} else {
			if (inputField.isLocalized()) {
				ecrfFieldValueIn.setTextValue(L10nUtil.getInputFieldTextPreset(Locales.USER, inputField.getTextPresetL10nKey()));
			} else {
				ecrfFieldValueIn.setTextValue(inputField.getTextPresetL10nKey());
			}
			if (isInputFieldTypeSelect(inputField.getFieldType())) {
				Iterator<InputFieldSelectionSetValue> it = inputFieldSelectionSetValueDao.findByFieldPreset(inputField.getId(), true, null).iterator();
				while (it.hasNext()) {
					ecrfFieldValueIn.getSelectionValueIds().add(it.next().getId());
				}
			}
		}
		return ecrfFieldValueIn;
	}

	public static ArrayList<ECRFFieldValueInVO> createPresetEcrfFieldInValues(long listEntryId, long ecrfId, Long visitId, Long repeatIndex, String section, Long index, ECRFFieldDao ecrfFieldDao,
			ECRFFieldValueDao ecrfFieldValueDao, InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) {
		ArrayList<ECRFFieldValueInVO> result = new ArrayList<ECRFFieldValueInVO>();
		Iterator<ECRFField> ecrfFieldIt = ecrfFieldDao.findByEcrfSectionPosition(ecrfId, section, null).iterator();
		while (ecrfFieldIt.hasNext()) {
			ECRFField ecrfField = ecrfFieldIt.next();
			if (ecrfFieldValueDao.getByListEntryVisitEcrfFieldIndex(listEntryId, visitId, repeatIndex, ecrfField.getId(), index) == null) {
				result.add(createPresetEcrfFieldInValue(ecrfField, listEntryId, visitId, repeatIndex, index, inputFieldSelectionSetValueDao));
			}
		}
		return result;
	}

	public static ECRFFieldValueJsonVO createPresetEcrfFieldJsonValue(ECRFField ecrfField, Long visitId, Long repeatIndex, Long index,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) {
		ECRFFieldValueJsonVO ecrfFieldValueVO = new ECRFFieldValueJsonVO();
		InputField inputField = ecrfField.getField();
		if (ecrfField.isSeries()) {
			ecrfFieldValueVO.setIndex(index);
			ecrfFieldValueVO.setSeries(true);
		} else {
			ecrfFieldValueVO.setIndex(null);
			ecrfFieldValueVO.setSeries(false);
		}
		ecrfFieldValueVO.setEcrfFieldId(ecrfField.getId());
		ecrfFieldValueVO.setVisitId(visitId);
		ecrfFieldValueVO.setRepeatIndex(repeatIndex);
		ecrfFieldValueVO.setPosition(ecrfField.getPosition());
		ecrfFieldValueVO.setJsVariableName(ecrfField.getJsVariableName());
		ecrfFieldValueVO.setJsValueExpression(ecrfField.getJsValueExpression());
		ecrfFieldValueVO.setJsOutputExpression(ecrfField.getJsOutputExpression());
		ecrfFieldValueVO.setDisabled(ecrfField.isDisabled());
		ecrfFieldValueVO.setSection(ecrfField.getSection());
		ecrfFieldValueVO.setSectionLocalized(L10nUtil.getEcrfFieldSection(Locales.USER, ecrfField.getSection()));
		//ecrfFieldValueVO.setRef(  ecrfField.getRef()   );
		ECRF ecrf = ecrfField.getEcrf();
		if (ecrf != null) {
			Iterator it = ecrf.getGroups().iterator();
			ecrfFieldValueVO.getProbandGroupTokens().clear();
			while (it.hasNext()) {
				ecrfFieldValueVO.getProbandGroupTokens().add(((ProbandGroup) it.next()).getToken());
			}
			it = ecrf.getVisits().iterator();
			ecrfFieldValueVO.getVisitTokens().clear();
			ecrfFieldValueVO.setVisitToken(null);
			while (it.hasNext()) {
				Visit visit = (Visit) it.next();
				ecrfFieldValueVO.getVisitTokens().add(visit.getToken());
				if (visit.getId().equals(visitId)) {
					ecrfFieldValueVO.setVisitToken(visit.getToken());
				}
			}
		}
		ecrfFieldValueVO.setInputFieldId(inputField.getId());
		ecrfFieldValueVO.setInputFieldType(inputField.getFieldType());
		ecrfFieldValueVO.setUserTimeZone(inputField.isUserTimeZone());
		if (inputField.isLocalized()) {
			ecrfFieldValueVO.setInputFieldName(L10nUtil.getInputFieldName(Locales.USER, inputField.getNameL10nKey()));
		} else {
			ecrfFieldValueVO.setInputFieldName(inputField.getNameL10nKey());
		}
		Boolean booleanPreset = inputField.getBooleanPreset();
		ecrfFieldValueVO.setBooleanValue(booleanPreset == null ? false : booleanPreset.booleanValue());
		ecrfFieldValueVO.setDateValue(CoreUtil.forceDate(inputField.getDatePreset()));
		ecrfFieldValueVO.setTimeValue(CoreUtil.forceDate(inputField.getTimePreset()));
		ecrfFieldValueVO.setFloatValue(inputField.getFloatPreset());
		ecrfFieldValueVO.setUnitId(InputFieldUnits.getPresetUnitId(inputField));
		ecrfFieldValueVO.setInputFieldFloatPrecision(inputField.getFloatPrecision());
		ecrfFieldValueVO.setInputFieldUnits(InputFieldUnits.toJsonVOs(inputField));
		ecrfFieldValueVO.setLongValue(inputField.getLongPreset());
		ecrfFieldValueVO.setTimestampValue(inputField.getTimestampPreset());
		ecrfFieldValueVO.setInkValues(null);
		if (InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType())) {
			ecrfFieldValueVO.setTextValue(getAutocompletePresetValue(inputField.getId(), inputFieldSelectionSetValueDao));
		} else {
			if (inputField.isLocalized()) {
				ecrfFieldValueVO.setTextValue(L10nUtil.getInputFieldTextPreset(Locales.USER, inputField.getTextPresetL10nKey()));
			} else {
				ecrfFieldValueVO.setTextValue(inputField.getTextPresetL10nKey());
			}
			if (isLoadSelectionSet(inputField.getFieldType())) {
				Iterator<InputFieldSelectionSetValue> it = inputField.getSelectionSetValues().iterator();
				while (it.hasNext()) {
					InputFieldSelectionSetValue selectionValue = it.next();
					if (selectionValue.isPreset()) {
						ecrfFieldValueVO.getSelectionValueIds().add(selectionValue.getId());
					}
					ecrfFieldValueVO.getInputFieldSelectionSetValues().add(inputFieldSelectionSetValueDao.toInputFieldSelectionSetValueJsonVO(selectionValue));
				}
			}
		}
		return ecrfFieldValueVO;
	}

	public static ECRFFieldValueOutVO createPresetEcrfFieldOutValue(ProbandListEntryOutVO listEntryVO, VisitOutVO visitVO, Long repeatIndex, ECRFFieldOutVO ecrfFieldVO, Long index, Locales locale,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao, ECRFFieldStatusTypeDao ecrfFieldStatusTypeDao) {
		ECRFFieldValueOutVO ecrfFieldValueVO = new ECRFFieldValueOutVO();
		if (ecrfFieldVO.getSeries()) {
			ecrfFieldValueVO.setIndex(index);
		} else {
			ecrfFieldValueVO.setIndex(null);
		}
		InputFieldOutVO inputField = ecrfFieldVO.getField();
		if (locale != null && inputField.getLocalized()) {
			InputFieldOutVO localizedInputField = new InputFieldOutVO();
			localizedInputField.copy(inputField);
			if (!InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType().getType())) {
				localizedInputField.setTextPreset(L10nUtil.getInputFieldTextPreset(locale, localizedInputField.getTextPresetL10nKey()));
			}
			localizedInputField.setName(L10nUtil.getInputFieldName(locale, localizedInputField.getNameL10nKey()));
			localizedInputField.setTitle(L10nUtil.getInputFieldTitle(locale, localizedInputField.getTitleL10nKey()));
			localizedInputField.setTopComment(L10nUtil.getInputFieldComment(locale, localizedInputField.getTopCommentL10nKey()));
			localizedInputField.setBottomComment(L10nUtil.getInputFieldComment(locale, localizedInputField.getBottomCommentL10nKey()));
			localizedInputField.setValidationErrorMsg(L10nUtil.getInputFieldValidationErrorMsg(locale, localizedInputField.getValidationErrorMsgL10nKey()));
			localizedInputField.setUnits(localizeInputFieldUnits(inputField, locale));
			inputField = localizedInputField;
			ECRFFieldOutVO localizedEcrfFieldVO = new ECRFFieldOutVO();
			localizedEcrfFieldVO.copy(ecrfFieldVO);
			localizedEcrfFieldVO.setField(localizedInputField);
			localizedEcrfFieldVO.setTitle(L10nUtil.getInputFieldTitle(locale, localizedEcrfFieldVO.getTitleL10nKey()));
			if (!CommonUtil.isEmptyString(localizedEcrfFieldVO.getCommentL10nKey())) {
				localizedEcrfFieldVO.setComment(L10nUtil.getInputFieldComment(locale, localizedEcrfFieldVO.getCommentL10nKey()));
			}
			ecrfFieldVO = localizedEcrfFieldVO;
		}
		if (locale != null) {
			// sections are localized regardless of the input field:
			ECRFFieldOutVO sectionLocalizedEcrfFieldVO = new ECRFFieldOutVO();
			sectionLocalizedEcrfFieldVO.copy(ecrfFieldVO);
			sectionLocalizedEcrfFieldVO.setSectionLocalized(L10nUtil.getEcrfFieldSection(locale, ecrfFieldVO.getSection()));
			ecrfFieldVO = sectionLocalizedEcrfFieldVO;
		}
		ecrfFieldValueVO.setEcrfField(ecrfFieldVO);
		ecrfFieldValueVO.setVisit(visitVO);
		ecrfFieldValueVO.setRepeatIndex(repeatIndex);
		ecrfFieldValueVO.setListEntry(listEntryVO);
		ecrfFieldValueVO.setBooleanValue(inputField.getBooleanPreset());
		ecrfFieldValueVO.setDateValue(inputField.getDatePreset());
		ecrfFieldValueVO.setTimeValue(inputField.getTimePreset());
		ecrfFieldValueVO.setFloatValue(inputField.getFloatPreset());
		ecrfFieldValueVO.setUnit(CommonUtil.getInputFieldPresetUnit(inputField));
		ecrfFieldValueVO.setLongValue(inputField.getLongPreset());
		ecrfFieldValueVO.setTimestampValue(inputField.getTimestampPreset());
		ecrfFieldValueVO.setInkValues(null);
		ecrfFieldValueVO.setTextValue(inputField.getTextPreset());
		Iterator<InputFieldSelectionSetValueOutVO> it = inputField.getSelectionSetValues().iterator();
		while (it.hasNext()) {
			InputFieldSelectionSetValueOutVO selectionValue = it.next();
			if (selectionValue.isPreset()) {
				if (locale != null && selectionValue.getLocalized()) {
					InputFieldSelectionSetValueOutVO localizedSelectionValue = new InputFieldSelectionSetValueOutVO();
					localizedSelectionValue.copy(selectionValue);
					localizedSelectionValue.setName(L10nUtil.getInputFieldSelectionSetValueName(locale, localizedSelectionValue.getNameL10nKey()));
					selectionValue = localizedSelectionValue;
				}
				ecrfFieldValueVO.getSelectionValues().add(selectionValue);
			}
		}
		if (listEntryVO != null && ecrfFieldVO != null) {
			ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
			for (int i = 0; i < queues.length; i++) {
				ECRFFieldStatusEntry lastStatus = ecrfFieldStatusEntryDao.findLastStatus(queues[i], listEntryVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex,
						ecrfFieldVO.getId(), ecrfFieldValueVO.getIndex());
				if (lastStatus != null) {
					ecrfFieldValueVO.getLastFieldStatuses().add(ecrfFieldStatusTypeDao.toECRFFieldStatusTypeVO(lastStatus.getStatus()));
					if (!lastStatus.getStatus().isResolved()
							&& (ecrfFieldValueVO.getLastUnresolvedFieldStatusEntry() == null
									|| ecrfFieldValueVO.getLastUnresolvedFieldStatusEntry().getId() < lastStatus.getId())) {
						ecrfFieldValueVO.setLastUnresolvedFieldStatusEntry(ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVO(lastStatus));
					}
				}
			}
		}
		return ecrfFieldValueVO;
	}

	public static InquiryValueInVO createPresetInquiryInValue(Inquiry inquiry, long probandId,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) {
		InquiryValueInVO inquiryValueIn = new InquiryValueInVO();
		InputField inputField = inquiry.getField();
		inquiryValueIn.setInquiryId(inquiry.getId());
		inquiryValueIn.setProbandId(probandId);
		Boolean booleanPreset = inputField.getBooleanPreset();
		inquiryValueIn.setBooleanValue(booleanPreset == null ? false : booleanPreset.booleanValue());
		inquiryValueIn.setDateValue(CoreUtil.forceDate(inputField.getDatePreset()));
		inquiryValueIn.setTimeValue(CoreUtil.forceDate(inputField.getTimePreset()));
		inquiryValueIn.setFloatValue(inputField.getFloatPreset());
		inquiryValueIn.setUnitId(InputFieldUnits.getPresetUnitId(inputField));
		inquiryValueIn.setLongValue(inputField.getLongPreset());
		inquiryValueIn.setTimestampValue(inputField.getTimestampPreset());
		inquiryValueIn.setInkValues(null);
		if (InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType())) {
			inquiryValueIn.setTextValue(getAutocompletePresetValue(inputField.getId(), inputFieldSelectionSetValueDao));
		} else {
			if (inputField.isLocalized()) {
				inquiryValueIn.setTextValue(L10nUtil.getInputFieldTextPreset(Locales.USER, inputField.getTextPresetL10nKey()));
			} else {
				inquiryValueIn.setTextValue(inputField.getTextPresetL10nKey());
			}
			if (isInputFieldTypeSelect(inputField.getFieldType())) {
				Iterator<InputFieldSelectionSetValue> it = inputFieldSelectionSetValueDao.findByFieldPreset(inputField.getId(), true, null).iterator();
				while (it.hasNext()) {
					inquiryValueIn.getSelectionValueIds().add(it.next().getId());
				}
			}
		}
		return inquiryValueIn;
	}

	public static InquiryValueJsonVO createPresetInquiryJsonValue(Inquiry inquiry, InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) {
		InquiryValueJsonVO inquiryValueVO = new InquiryValueJsonVO();
		InputField inputField = inquiry.getField();
		inquiryValueVO.setInquiryId(inquiry.getId());
		inquiryValueVO.setPosition(inquiry.getPosition());
		inquiryValueVO.setJsVariableName(inquiry.getJsVariableName());
		inquiryValueVO.setJsValueExpression(inquiry.getJsValueExpression());
		inquiryValueVO.setJsOutputExpression(inquiry.getJsOutputExpression());
		inquiryValueVO.setDisabled(inquiry.isDisabled());
		inquiryValueVO.setCategory(inquiry.getCategory());
		inquiryValueVO.setCategoryLocalized(L10nUtil.getInquiryCategory(Locales.USER, inquiry.getCategory()));
		inquiryValueVO.setInputFieldId(inputField.getId());
		inquiryValueVO.setInputFieldType(inputField.getFieldType());
		inquiryValueVO.setUserTimeZone(inputField.isUserTimeZone());
		if (inputField.isLocalized()) {
			inquiryValueVO.setInputFieldName(L10nUtil.getInputFieldName(Locales.USER, inputField.getNameL10nKey()));
		} else {
			inquiryValueVO.setInputFieldName(inputField.getNameL10nKey());
		}
		Boolean booleanPreset = inputField.getBooleanPreset();
		inquiryValueVO.setBooleanValue(booleanPreset == null ? false : booleanPreset.booleanValue());
		inquiryValueVO.setDateValue(CoreUtil.forceDate(inputField.getDatePreset()));
		inquiryValueVO.setTimeValue(CoreUtil.forceDate(inputField.getTimePreset()));
		inquiryValueVO.setFloatValue(inputField.getFloatPreset());
		inquiryValueVO.setUnitId(InputFieldUnits.getPresetUnitId(inputField));
		inquiryValueVO.setInputFieldFloatPrecision(inputField.getFloatPrecision());
		inquiryValueVO.setInputFieldUnits(InputFieldUnits.toJsonVOs(inputField));
		inquiryValueVO.setLongValue(inputField.getLongPreset());
		inquiryValueVO.setTimestampValue(inputField.getTimestampPreset());
		inquiryValueVO.setInkValues(null);
		if (InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType())) {
			inquiryValueVO.setTextValue(getAutocompletePresetValue(inputField.getId(), inputFieldSelectionSetValueDao));
		} else {
			if (inputField.isLocalized()) {
				inquiryValueVO.setTextValue(L10nUtil.getInputFieldTextPreset(Locales.USER, inputField.getTextPresetL10nKey()));
			} else {
				inquiryValueVO.setTextValue(inputField.getTextPresetL10nKey());
			}
			if (isLoadSelectionSet(inputField.getFieldType())) {
				Iterator<InputFieldSelectionSetValue> it = inputField.getSelectionSetValues().iterator();
				while (it.hasNext()) {
					InputFieldSelectionSetValue selectionValue = it.next();
					if (selectionValue.isPreset()) {
						inquiryValueVO.getSelectionValueIds().add(selectionValue.getId());
					}
					inquiryValueVO.getInputFieldSelectionSetValues().add(inputFieldSelectionSetValueDao.toInputFieldSelectionSetValueJsonVO(selectionValue));
				}
			}
		}
		return inquiryValueVO;
	}

	public static InquiryValueOutVO createPresetInquiryOutValue(ProbandOutVO probandVO, InquiryOutVO inquiryVO, VisitOutVO visitVO, Locales locale) {
		InquiryValueOutVO inquiryValueVO = new InquiryValueOutVO();
		InputFieldOutVO inputField = inquiryVO.getField();
		if (locale != null && inputField.getLocalized()) {
			InputFieldOutVO localizedInputField = new InputFieldOutVO();
			localizedInputField.copy(inputField);
			if (!InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType().getType())) {
				localizedInputField.setTextPreset(L10nUtil.getInputFieldTextPreset(locale, localizedInputField.getTextPresetL10nKey()));
			}
			localizedInputField.setName(L10nUtil.getInputFieldName(locale, localizedInputField.getNameL10nKey()));
			localizedInputField.setTitle(L10nUtil.getInputFieldTitle(locale, localizedInputField.getTitleL10nKey()));
			localizedInputField.setTopComment(L10nUtil.getInputFieldComment(locale, localizedInputField.getTopCommentL10nKey()));
			localizedInputField.setBottomComment(L10nUtil.getInputFieldComment(locale, localizedInputField.getBottomCommentL10nKey()));
			localizedInputField.setValidationErrorMsg(L10nUtil.getInputFieldValidationErrorMsg(locale, localizedInputField.getValidationErrorMsgL10nKey()));
			localizedInputField.setUnits(localizeInputFieldUnits(inputField, locale));
			inputField = localizedInputField;
			InquiryOutVO localizedInquiryVO = new InquiryOutVO();
			localizedInquiryVO.copy(inquiryVO);
			localizedInquiryVO.setField(localizedInputField);
			localizedInquiryVO.setTitle(L10nUtil.getInputFieldTitle(locale, localizedInquiryVO.getTitleL10nKey()));
			if (!CommonUtil.isEmptyString(localizedInquiryVO.getCommentL10nKey())) {
				localizedInquiryVO.setComment(L10nUtil.getInputFieldComment(locale, localizedInquiryVO.getCommentL10nKey()));
			}
			inquiryVO = localizedInquiryVO;
		}
		if (locale != null) {
			// categories are localized regardless of the input field:
			InquiryOutVO categoryLocalizedInquiryVO = new InquiryOutVO();
			categoryLocalizedInquiryVO.copy(inquiryVO);
			categoryLocalizedInquiryVO.setCategoryLocalized(L10nUtil.getInquiryCategory(locale, inquiryVO.getCategory()));
			inquiryVO = categoryLocalizedInquiryVO;
		}
		inquiryValueVO.setInquiry(inquiryVO);
		inquiryValueVO.setProband(probandVO);
		inquiryValueVO.setVisit(visitVO);
		inquiryValueVO.setBooleanValue(inputField.getBooleanPreset());
		inquiryValueVO.setDateValue(inputField.getDatePreset());
		inquiryValueVO.setTimeValue(inputField.getTimePreset());
		inquiryValueVO.setFloatValue(inputField.getFloatPreset());
		inquiryValueVO.setUnit(CommonUtil.getInputFieldPresetUnit(inputField));
		inquiryValueVO.setLongValue(inputField.getLongPreset());
		inquiryValueVO.setTimestampValue(inputField.getTimestampPreset());
		inquiryValueVO.setInkValues(null);
		inquiryValueVO.setTextValue(inputField.getTextPreset());
		Iterator<InputFieldSelectionSetValueOutVO> it = inputField.getSelectionSetValues().iterator();
		while (it.hasNext()) {
			InputFieldSelectionSetValueOutVO selectionValue = it.next();
			if (selectionValue.isPreset()) {
				if (locale != null && selectionValue.getLocalized()) {
					InputFieldSelectionSetValueOutVO localizedSelectionValue = new InputFieldSelectionSetValueOutVO();
					localizedSelectionValue.copy(selectionValue);
					localizedSelectionValue.setName(L10nUtil.getInputFieldSelectionSetValueName(locale, localizedSelectionValue.getNameL10nKey()));
					selectionValue = localizedSelectionValue;
				}
				inquiryValueVO.getSelectionValues().add(selectionValue);
			}
		}
		return inquiryValueVO;
	}

	public static ProbandListEntryTagValueInVO createPresetProbandListEntryTagInValue(ProbandListEntryTag listEntryTag, long listEntryId,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) {
		ProbandListEntryTagValueInVO probandListEntryTagValueIn = new ProbandListEntryTagValueInVO();
		InputField inputField = listEntryTag.getField();
		probandListEntryTagValueIn.setTagId(listEntryTag.getId());
		probandListEntryTagValueIn.setListEntryId(listEntryId);
		Boolean booleanPreset = inputField.getBooleanPreset();
		probandListEntryTagValueIn.setBooleanValue(booleanPreset == null ? false : booleanPreset.booleanValue());
		probandListEntryTagValueIn.setDateValue(CoreUtil.forceDate(inputField.getDatePreset()));
		probandListEntryTagValueIn.setTimeValue(CoreUtil.forceDate(inputField.getTimePreset()));
		probandListEntryTagValueIn.setFloatValue(inputField.getFloatPreset());
		probandListEntryTagValueIn.setUnitId(InputFieldUnits.getPresetUnitId(inputField));
		probandListEntryTagValueIn.setLongValue(inputField.getLongPreset());
		probandListEntryTagValueIn.setTimestampValue(inputField.getTimestampPreset());
		probandListEntryTagValueIn.setInkValues(null);
		if (InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType())) {
			probandListEntryTagValueIn.setTextValue(getAutocompletePresetValue(inputField.getId(), inputFieldSelectionSetValueDao));
		} else {
			if (inputField.isLocalized()) {
				probandListEntryTagValueIn.setTextValue(L10nUtil.getInputFieldTextPreset(Locales.USER, inputField.getTextPresetL10nKey()));
			} else {
				probandListEntryTagValueIn.setTextValue(inputField.getTextPresetL10nKey());
			}
			if (isInputFieldTypeSelect(inputField.getFieldType())) {
				Iterator<InputFieldSelectionSetValue> it = inputFieldSelectionSetValueDao.findByFieldPreset(inputField.getId(), true, null).iterator();
				while (it.hasNext()) {
					probandListEntryTagValueIn.getSelectionValueIds().add(it.next().getId());
				}
			}
		}
		return probandListEntryTagValueIn;
	}

	public static ProbandListEntryTagValueJsonVO createPresetProbandListEntryTagJsonValue(ProbandListEntryTag listEntryTag,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) {
		ProbandListEntryTagValueJsonVO listEntryTagValueVO = new ProbandListEntryTagValueJsonVO();
		InputField inputField = listEntryTag.getField();
		listEntryTagValueVO.setTagId(listEntryTag.getId());
		listEntryTagValueVO.setPosition(listEntryTag.getPosition());
		listEntryTagValueVO.setJsVariableName(listEntryTag.getJsVariableName());
		listEntryTagValueVO.setJsValueExpression(listEntryTag.getJsValueExpression());
		listEntryTagValueVO.setJsOutputExpression(listEntryTag.getJsOutputExpression());
		listEntryTagValueVO.setDisabled(listEntryTag.isDisabled());
		listEntryTagValueVO.setInputFieldId(inputField.getId());
		listEntryTagValueVO.setInputFieldType(inputField.getFieldType());
		listEntryTagValueVO.setUserTimeZone(inputField.isUserTimeZone());
		if (inputField.isLocalized()) {
			listEntryTagValueVO.setInputFieldName(L10nUtil.getInputFieldName(Locales.USER, inputField.getNameL10nKey()));
		} else {
			listEntryTagValueVO.setInputFieldName(inputField.getNameL10nKey());
		}
		Boolean booleanPreset = inputField.getBooleanPreset();
		listEntryTagValueVO.setBooleanValue(booleanPreset == null ? false : booleanPreset.booleanValue());
		listEntryTagValueVO.setDateValue(CoreUtil.forceDate(inputField.getDatePreset()));
		listEntryTagValueVO.setTimeValue(CoreUtil.forceDate(inputField.getTimePreset()));
		listEntryTagValueVO.setFloatValue(inputField.getFloatPreset());
		listEntryTagValueVO.setUnitId(InputFieldUnits.getPresetUnitId(inputField));
		listEntryTagValueVO.setInputFieldFloatPrecision(inputField.getFloatPrecision());
		listEntryTagValueVO.setInputFieldUnits(InputFieldUnits.toJsonVOs(inputField));
		listEntryTagValueVO.setLongValue(inputField.getLongPreset());
		listEntryTagValueVO.setTimestampValue(inputField.getTimestampPreset());
		listEntryTagValueVO.setInkValues(null);
		if (InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType())) {
			listEntryTagValueVO.setTextValue(getAutocompletePresetValue(inputField.getId(), inputFieldSelectionSetValueDao));
		} else {
			if (inputField.isLocalized()) {
				listEntryTagValueVO.setTextValue(L10nUtil.getInputFieldTextPreset(Locales.USER, inputField.getTextPresetL10nKey()));
			} else {
				listEntryTagValueVO.setTextValue(inputField.getTextPresetL10nKey());
			}
			if (isLoadSelectionSet(inputField.getFieldType())) {
				Iterator<InputFieldSelectionSetValue> it = inputField.getSelectionSetValues().iterator();
				while (it.hasNext()) {
					InputFieldSelectionSetValue selectionValue = it.next();
					if (selectionValue.isPreset()) {
						listEntryTagValueVO.getSelectionValueIds().add(selectionValue.getId());
					}
					listEntryTagValueVO.getInputFieldSelectionSetValues().add(inputFieldSelectionSetValueDao.toInputFieldSelectionSetValueJsonVO(selectionValue));
				}
			}
		}
		return listEntryTagValueVO;
	}

	public static ProbandListEntryTagValueOutVO createPresetProbandListEntryTagOutValue(ProbandListEntryOutVO probandListEntryVO, ProbandListEntryTagOutVO listEntryTagVO,
			Locales locale) {
		ProbandListEntryTagValueOutVO listEntryTagValueVO = new ProbandListEntryTagValueOutVO();
		InputFieldOutVO inputField = listEntryTagVO.getField();
		if (locale != null && inputField.getLocalized()) {
			InputFieldOutVO localizedInputField = new InputFieldOutVO();
			localizedInputField.copy(inputField);
			if (!InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType().getType())) {
				localizedInputField.setTextPreset(L10nUtil.getInputFieldTextPreset(locale, localizedInputField.getTextPresetL10nKey()));
			}
			localizedInputField.setName(L10nUtil.getInputFieldName(locale, localizedInputField.getNameL10nKey()));
			localizedInputField.setTitle(L10nUtil.getInputFieldTitle(locale, localizedInputField.getTitleL10nKey()));
			localizedInputField.setTopComment(L10nUtil.getInputFieldComment(locale, localizedInputField.getTopCommentL10nKey()));
			localizedInputField.setBottomComment(L10nUtil.getInputFieldComment(locale, localizedInputField.getBottomCommentL10nKey()));
			localizedInputField.setValidationErrorMsg(L10nUtil.getInputFieldValidationErrorMsg(locale, localizedInputField.getValidationErrorMsgL10nKey()));
			localizedInputField.setUnits(localizeInputFieldUnits(inputField, locale));
			inputField = localizedInputField;
			ProbandListEntryTagOutVO localizedListEntryTagVO = new ProbandListEntryTagOutVO();
			localizedListEntryTagVO.copy(listEntryTagVO);
			localizedListEntryTagVO.setField(localizedInputField);
			localizedListEntryTagVO.setTitle(L10nUtil.getInputFieldTitle(locale, localizedListEntryTagVO.getTitleL10nKey()));
			if (!CommonUtil.isEmptyString(localizedListEntryTagVO.getCommentL10nKey())) {
				localizedListEntryTagVO.setComment(L10nUtil.getInputFieldComment(locale, localizedListEntryTagVO.getCommentL10nKey()));
			}
			listEntryTagVO = localizedListEntryTagVO;
		}
		listEntryTagValueVO.setTag(listEntryTagVO);
		listEntryTagValueVO.setListEntry(probandListEntryVO);
		listEntryTagValueVO.setBooleanValue(inputField.getBooleanPreset());
		listEntryTagValueVO.setDateValue(inputField.getDatePreset());
		listEntryTagValueVO.setTimeValue(inputField.getTimePreset());
		listEntryTagValueVO.setFloatValue(inputField.getFloatPreset());
		listEntryTagValueVO.setUnit(CommonUtil.getInputFieldPresetUnit(inputField));
		listEntryTagValueVO.setLongValue(inputField.getLongPreset());
		listEntryTagValueVO.setTimestampValue(inputField.getTimestampPreset());
		listEntryTagValueVO.setInkValues(null);
		listEntryTagValueVO.setTextValue(inputField.getTextPreset());
		Iterator<InputFieldSelectionSetValueOutVO> it = inputField.getSelectionSetValues().iterator();
		while (it.hasNext()) {
			InputFieldSelectionSetValueOutVO selectionValue = it.next();
			if (selectionValue.isPreset()) {
				if (locale != null && selectionValue.getLocalized()) {
					InputFieldSelectionSetValueOutVO localizedSelectionValue = new InputFieldSelectionSetValueOutVO();
					localizedSelectionValue.copy(selectionValue);
					localizedSelectionValue.setName(L10nUtil.getInputFieldSelectionSetValueName(locale, localizedSelectionValue.getNameL10nKey()));
					selectionValue = localizedSelectionValue;
				}
				listEntryTagValueVO.getSelectionValues().add(selectionValue);
			}
		}
		return listEntryTagValueVO;
	}

	public static ProbandLetterPDFPainter createProbandLetterPDFPainter(Collection<ProbandOutVO> probandVOs, ProbandAddressDao probandAddressDao) throws Exception {
		ProbandLetterPDFPainter painter = PDFPainterFactory.createProbandLetterPDFPainter();
		if (probandVOs != null) {
			ArrayList<ProbandOutVO> VOs = new ArrayList<ProbandOutVO>(probandVOs.size());
			HashMap<Long, Collection<ProbandAddressOutVO>> addressVOMap = new HashMap<Long, Collection<ProbandAddressOutVO>>(probandVOs.size());
			Iterator<ProbandOutVO> probandIt = probandVOs.iterator();
			while (probandIt.hasNext()) {
				ProbandOutVO probandVO = probandIt.next();
				if (probandVO.isPerson()) {
					Collection addresses = probandAddressDao.findByProband(probandVO.getId(), true, false, null, null);
					if (addresses.size() > 0) {
						probandAddressDao.toProbandAddressOutVOCollection(addresses);
						addressVOMap.put(probandVO.getId(), addresses);
						VOs.add(probandVO);
					}
				}
			}
			painter.setProbandVOs(VOs);
			painter.setAddressVOMap(addressVOMap);
		}
		return painter;
	}

	public static ProbandLetterPDFPainter createProbandLetterPDFPainter(ProbandAddressOutVO probandAddress) throws Exception {
		ProbandLetterPDFPainter painter = PDFPainterFactory.createProbandLetterPDFPainter();
		if (probandAddress != null) {
			ProbandOutVO probandVO = probandAddress.getProband();
			HashMap<Long, Collection<ProbandAddressOutVO>> addressVOMap = new HashMap<Long, Collection<ProbandAddressOutVO>>(1);
			ArrayList<ProbandOutVO> probandVOs = new ArrayList<ProbandOutVO>(1);
			if (probandVO.isPerson()) {
				ArrayList<ProbandAddressOutVO> addresses = new ArrayList<ProbandAddressOutVO>(1);
				addresses.add(probandAddress);
				addressVOMap.put(probandVO.getId(), addresses);
				probandVOs.add(probandVO);
			}
			painter.setProbandVOs(probandVOs);
			painter.setAddressVOMap(addressVOMap);
		}
		return painter;
	}

	public static ReimbursementsExcelVO createReimbursementsExcel(Collection<MoneyTransfer> moneyTransfers, Collection<String> costTypes, TrialOutVO trialVO,
			ProbandOutVO probandVO, String costType, PaymentMethod method, Boolean paid,
			MoneyTransferDao moneyTransferDao,
			BankAccountDao bankAccountDao,
			ProbandAddressDao probandAddressDao,
			AddressTypeDao addressTypeDao,
			UserDao userDao) throws Exception {
		boolean passDecryption = CoreUtil.isPassDecryption();
		// the settings and labels of the trial's department apply, without a trial those of the proband's department:
		Long settingsDepartmentId = null;
		if (trialVO != null) {
			settingsDepartmentId = trialVO.getDepartment().getId();
		} else if (probandVO != null) {
			settingsDepartmentId = probandVO.getDepartment().getId();
		}
		ReimbursementsExcelWriter writer = ExcelWriterFactory.createReimbursementsExcelWriter(settingsDepartmentId, !passDecryption, method);
		writer.setCostType(costType);
		writer.setPaid(paid);
		writer.setTrial(trialVO);
		writer.setProband(probandVO);
		boolean showAddresses;
		boolean aggregateAddresses;
		if (method != null) {
			switch (method) {
				case PETTY_CASH:
					showAddresses = Settings.getBoolean(ReimbursementsExcelSettingCodes.PETTY_CASH_SHOW_ADDRESSES, Bundle.REIMBURSEMENTS_EXCEL, settingsDepartmentId,
							ReimbursementsExcelDefaultSettings.PETTY_CASH_SHOW_ADDRESSES);
					aggregateAddresses = Settings.getBoolean(ReimbursementsExcelSettingCodes.PETTY_CASH_AGGREGATE_ADDRESSES, Bundle.REIMBURSEMENTS_EXCEL, settingsDepartmentId,
							ReimbursementsExcelDefaultSettings.PETTY_CASH_AGGREGATE_ADDRESSES);
					break;
				case VOUCHER:
					showAddresses = Settings.getBoolean(ReimbursementsExcelSettingCodes.VOUCHER_SHOW_ADDRESSES, Bundle.REIMBURSEMENTS_EXCEL, settingsDepartmentId,
							ReimbursementsExcelDefaultSettings.VOUCHER_SHOW_ADDRESSES);
					aggregateAddresses = Settings.getBoolean(ReimbursementsExcelSettingCodes.VOUCHER_AGGREGATE_ADDRESSES, Bundle.REIMBURSEMENTS_EXCEL, settingsDepartmentId,
							ReimbursementsExcelDefaultSettings.VOUCHER_AGGREGATE_ADDRESSES);
					break;
				case WIRE_TRANSFER:
					showAddresses = Settings.getBoolean(ReimbursementsExcelSettingCodes.WIRE_TRANSFER_SHOW_ADDRESSES, Bundle.REIMBURSEMENTS_EXCEL, settingsDepartmentId,
							ReimbursementsExcelDefaultSettings.WIRE_TRANSFER_SHOW_ADDRESSES);
					aggregateAddresses = Settings.getBoolean(ReimbursementsExcelSettingCodes.WIRE_TRANSFER_AGGREGATE_ADDRESSES, Bundle.REIMBURSEMENTS_EXCEL, settingsDepartmentId,
							ReimbursementsExcelDefaultSettings.WIRE_TRANSFER_AGGREGATE_ADDRESSES);
					break;
				default:
					showAddresses = false;
					aggregateAddresses = false;
					break;
			}
		} else {
			showAddresses = Settings.getBoolean(ReimbursementsExcelSettingCodes.SHOW_ADDRESSES, Bundle.REIMBURSEMENTS_EXCEL, settingsDepartmentId, ReimbursementsExcelDefaultSettings.SHOW_ADDRESSES);
			aggregateAddresses = Settings.getBoolean(ReimbursementsExcelSettingCodes.AGGREGATE_ADDRESSES, Bundle.REIMBURSEMENTS_EXCEL, settingsDepartmentId,
					ReimbursementsExcelDefaultSettings.AGGREGATE_ADDRESSES);
		}
		Collection addressTypes = showAddresses ? addressTypeDao.findByStaffProbandAnimalId(null, true, null, null) : new ArrayList();
		addressTypeDao.toAddressTypeVOCollection(addressTypes);
		ArrayList<String> distinctColumnNames;
		if (passDecryption) {
			distinctColumnNames = new ArrayList<String>((aggregateAddresses ? 3 : addressTypes.size()));
			if (aggregateAddresses) {
				distinctColumnNames.add(ReimbursementsExcelWriter.getStreetsColumnName(settingsDepartmentId));
				distinctColumnNames.add(ReimbursementsExcelWriter.getZipCodesColumnName(settingsDepartmentId));
				distinctColumnNames.add(ReimbursementsExcelWriter.getCityNamesColumnName(settingsDepartmentId));
			} else {
				Iterator<AddressTypeVO> addressTypesIt = addressTypes.iterator();
				while (addressTypesIt.hasNext()) {
					distinctColumnNames.add(addressTypesIt.next().getName());
				}
			}
		} else {
			distinctColumnNames = new ArrayList<String>();
		}
		Collection VOs = null;
		Iterator VOIt;
		boolean listMoneyTransfers = false;
		HashMap<Long, HashMap<String, Object>> distinctFieldRows = null;
		if (method != null) {
			MoneyTransferSummaryVO summary;
			switch (method) {
				case PETTY_CASH:
					listMoneyTransfers = true;
					break;
				case VOUCHER:
					listMoneyTransfers = true;
					break;
				case WIRE_TRANSFER:
					summary = new MoneyTransferSummaryVO();
					summary.setListEntry(null);
					summary.setTrial(trialVO);
					summary.setProband(probandVO);
					if (probandVO != null) {
						summary.setId(probandVO.getId());
					} else if (trialVO != null) {
						summary.setId(trialVO.getId());
					}
					populateMoneyTransferSummary(summary, costTypes, moneyTransfers, false, false, true, false, bankAccountDao);
					VOs = summary.getTotalsByBankAccounts();
					distinctFieldRows = new HashMap<Long, HashMap<String, Object>>(VOs.size());
					VOIt = VOs.iterator();
					while (VOIt.hasNext()) {
						MoneyTransferByBankAccountSummaryDetailVO vo = (MoneyTransferByBankAccountSummaryDetailVO) VOIt.next();
						HashMap<String, Object> fieldRow = new HashMap<String, Object>(distinctColumnNames.size());
						Collection addresses = showAddresses ? probandAddressDao.findByProband(vo.getBankAccount().getProband().getId(), null, null, true, null)
								: new ArrayList<ProbandAddress>();
						probandAddressDao.toProbandAddressOutVOCollection(addresses);
						appendDistinctProbandAddressColumnValues(addresses,
								fieldRow,
								aggregateAddresses,
								ReimbursementsExcelWriter.getStreetsColumnName(settingsDepartmentId),
								ReimbursementsExcelWriter.getProvincesColumnName(settingsDepartmentId),
								ReimbursementsExcelWriter.getZipCodesColumnName(settingsDepartmentId),
								ReimbursementsExcelWriter.getCityNamesColumnName(settingsDepartmentId));
						distinctFieldRows.put(vo.getId(), fieldRow);
					}
					break;
				default:
					listMoneyTransfers = true;
			}
		} else {
			listMoneyTransfers = true;
		}
		if (listMoneyTransfers) {
			VOs = moneyTransfers;
			moneyTransferDao.toMoneyTransferOutVOCollection(VOs);
			distinctFieldRows = new HashMap<Long, HashMap<String, Object>>(VOs.size());
			VOIt = VOs.iterator();
			while (VOIt.hasNext()) {
				MoneyTransferOutVO vo = (MoneyTransferOutVO) VOIt.next();
				HashMap<String, Object> fieldRow = new HashMap<String, Object>(distinctColumnNames.size());
				Collection addresses = showAddresses ? probandAddressDao.findByProband(vo.getProband().getId(), null, null, true, null) : new ArrayList<ProbandAddress>();
				probandAddressDao.toProbandAddressOutVOCollection(addresses);
				appendDistinctProbandAddressColumnValues(addresses,
						fieldRow,
						aggregateAddresses,
						ReimbursementsExcelWriter.getStreetsColumnName(settingsDepartmentId),
						ReimbursementsExcelWriter.getProvincesColumnName(settingsDepartmentId),
						ReimbursementsExcelWriter.getZipCodesColumnName(settingsDepartmentId),
						ReimbursementsExcelWriter.getCityNamesColumnName(settingsDepartmentId));
				distinctFieldRows.put(vo.getId(), fieldRow);
			}
			VOs = new ArrayList<MoneyTransferOutVO>(VOs);
			Collections.sort((List<MoneyTransferOutVO>) VOs, new MoneyTransferOutVOComparator());
		}
		writer.setVOs(VOs);
		writer.setDistinctColumnNames(distinctColumnNames);
		writer.setDistinctFieldRows(distinctFieldRows);
		User user = CoreUtil.getUser();
		writer.getExcelVO().setRequestingUser(userDao.toUserOutVO(user));
		(new ExcelExporter(writer, writer)).write();
		return writer.getExcelVO();
	}

	/**
	 * The department whose settings and labels apply to a visit schedule export: the one of the trial, for the visit
	 * schedule of a proband over all trials the one of the proband, for the appointment schedule the department the
	 * trials are filtered by. Null (the settings of the files) if there is none.
	 */
	private static Long getVisitScheduleExcelDepartmentId(VisitScheduleExcelWriter.Styles style, ProbandOutVO probandVO, TrialOutVO trialVO, DepartmentVO trialDepartmentVO) {
		switch (style) {
			case PROBAND_VISIT_SCHEDULE:
				return probandVO != null ? probandVO.getDepartment().getId() : null;
			case PROBAND_APPOINTMENT_SCHEDULE:
				return trialDepartmentVO != null ? trialDepartmentVO.getId() : null;
			default:
				return trialVO != null ? trialVO.getDepartment().getId() : null;
		}
	}

	public static VisitScheduleExcelVO createVisitScheduleExcel(Collection visitScheduleItems, VisitScheduleExcelWriter.Styles style, ProbandOutVO probandVO,
			TrialOutVO trialVO, DepartmentVO trialDepartmentVO, Date from, Date to,
			VisitScheduleItemDao visitScheduleItemDao,
			ProbandListStatusEntryDao probandListStatusEntryDao,
			ProbandListEntryDao probandListEntryDao,
			ProbandAddressDao probandAddressDao,
			UserDao userDao) throws Exception {
		boolean passDecryption = CoreUtil.isPassDecryption();
		Long settingsDepartmentId = getVisitScheduleExcelDepartmentId(style, probandVO, trialVO, trialDepartmentVO);
		VisitScheduleExcelWriter writer = ExcelWriterFactory.createVisitScheduleExcelWriter(settingsDepartmentId, !passDecryption, style);
		writer.setTrial(trialVO);
		writer.setProband(probandVO);
		writer.setAddress(probandVO == null ? null : probandAddressDao.toProbandAddressOutVO(probandAddressDao.findByProbandWireTransfer(probandVO.getId())));
		ProbandListEntryOutVO listEntryVO = null;
		if (probandVO != null && trialVO != null) {
			listEntryVO = probandListEntryDao.toProbandListEntryOutVO(probandListEntryDao.findByTrialProband(trialVO.getId(), probandVO.getId()));
		}
		writer.setGroup(listEntryVO != null ? listEntryVO.getGroup() : null);
		writer.setTrialDepartment(trialDepartmentVO);
		writer.setFrom(from);
		writer.setTo(to);
		boolean showEnrollmentStatusReason = false;
		boolean showEnrollmentStatus = false;
		boolean showEnrollmentStatusTimestamp = false;
		boolean showEnrollmentStatusTypeIsCount = false;
		boolean showAliquotVisitReimbursement = false;
		boolean showFirstVisitReimbursement = false;
		boolean showVisitScheduleAppointmentsStartStop = false;
		switch (style) {
			case TRIAL_VISIT_SCHEDULE:
				showEnrollmentStatusReason = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON, Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON);
				showEnrollmentStatus = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS, Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS);
				showEnrollmentStatusTimestamp = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP);
				showEnrollmentStatusTypeIsCount = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT);
				showAliquotVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRIAL_VISIT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.TRIAL_VISIT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT);
				showFirstVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRIAL_VISIT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT, Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.TRIAL_VISIT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT);
				showVisitScheduleAppointmentsStartStop = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRIAL_VISIT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.TRIAL_VISIT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
				break;
			case PROBAND_VISIT_SCHEDULE:
				showEnrollmentStatusReason = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON, Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.PROBAND_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON);
				showEnrollmentStatus = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS, Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.PROBAND_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS);
				showEnrollmentStatusTimestamp = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP);
				showEnrollmentStatusTypeIsCount = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT);
				showAliquotVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_VISIT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_VISIT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT);
				showFirstVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_VISIT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_VISIT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT);
				showVisitScheduleAppointmentsStartStop = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_VISIT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.PROBAND_VISIT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
				break;
			case PROBAND_TRIAL_VISIT_SCHEDULE:
				showEnrollmentStatusReason = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON);
				showEnrollmentStatus = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS, Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS);
				showEnrollmentStatusTimestamp = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP);
				showEnrollmentStatusTypeIsCount = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT);
				showAliquotVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT);
				showFirstVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT);
				showVisitScheduleAppointmentsStartStop = Settings.getBoolean(
						VisitScheduleExcelSettingCodes.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.PROBAND_TRIAL_VISIT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
				break;
			case TRAVEL_EXPENSES_VISIT_SCHEDULE:
				showEnrollmentStatusReason = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON);
				showEnrollmentStatus = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS, Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS);
				showEnrollmentStatusTimestamp = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP);
				showEnrollmentStatusTypeIsCount = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT);
				showAliquotVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT);
				showFirstVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT);
				showVisitScheduleAppointmentsStartStop = Settings.getBoolean(
						VisitScheduleExcelSettingCodes.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.TRAVEL_EXPENSES_VISIT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
				break;
			case PROBAND_APPOINTMENT_SCHEDULE:
				showEnrollmentStatusReason = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ENROLLMENT_STATUS_REASON);
				showEnrollmentStatus = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ENROLLMENT_STATUS, Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ENROLLMENT_STATUS);
				showEnrollmentStatusTimestamp = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TIMESTAMP);
				showEnrollmentStatusTypeIsCount = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT);
				showAliquotVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_APPOINTMENT_SCHEDULE_SHOW_ALIQUOT_VISIT_REIMBURSEMENT);
				showFirstVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.PROBAND_APPOINTMENT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.PROBAND_APPOINTMENT_SCHEDULE_SHOW_FIRST_VISIT_REIMBURSEMENT);
				showVisitScheduleAppointmentsStartStop = Settings.getBoolean(
						VisitScheduleExcelSettingCodes.PROBAND_APPOINTMENT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.PROBAND_APPOINTMENT_SCHEDULE_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
				break;
			case VISIT_PLAN:
				showEnrollmentStatusReason = Settings.getBoolean(VisitScheduleExcelSettingCodes.VISIT_PLAN_SHOW_ENROLLMENT_STATUS_REASON,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.VISIT_PLAN_SHOW_ENROLLMENT_STATUS_REASON);
				showEnrollmentStatus = Settings.getBoolean(VisitScheduleExcelSettingCodes.VISIT_PLAN_SHOW_ENROLLMENT_STATUS, Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.VISIT_PLAN_SHOW_ENROLLMENT_STATUS);
				showEnrollmentStatusTimestamp = Settings.getBoolean(VisitScheduleExcelSettingCodes.VISIT_PLAN_SHOW_ENROLLMENT_STATUS_TIMESTAMP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.VISIT_PLAN_SHOW_ENROLLMENT_STATUS_TIMESTAMP);
				showEnrollmentStatusTypeIsCount = Settings.getBoolean(VisitScheduleExcelSettingCodes.VISIT_PLAN_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.VISIT_PLAN_SHOW_ENROLLMENT_STATUS_TYPE_IS_COUNT);
				showAliquotVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.VISIT_PLAN_SHOW_ALIQUOT_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.VISIT_PLAN_SHOW_ALIQUOT_VISIT_REIMBURSEMENT);
				showFirstVisitReimbursement = Settings.getBoolean(VisitScheduleExcelSettingCodes.VISIT_PLAN_SHOW_FIRST_VISIT_REIMBURSEMENT,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId, VisitScheduleExcelDefaultSettings.VISIT_PLAN_SHOW_FIRST_VISIT_REIMBURSEMENT);
				showVisitScheduleAppointmentsStartStop = Settings.getBoolean(VisitScheduleExcelSettingCodes.VISIT_PLAN_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
						Bundle.VISIT_SCHEDULE_EXCEL, settingsDepartmentId,
						VisitScheduleExcelDefaultSettings.VISIT_PLAN_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
				break;
			default:
		}
		ArrayList<String> distinctColumnNames;
		if (passDecryption) {
			distinctColumnNames = new ArrayList<String>(
					(showVisitScheduleAppointmentsStartStop ? 1 : 0) +
							(showEnrollmentStatusReason ? 1 : 0) +
							(showEnrollmentStatus ? 1 : 0) +
							(showEnrollmentStatusTimestamp ? 1 : 0) +
							(showEnrollmentStatusTypeIsCount ? 1 : 0) +
							(showAliquotVisitReimbursement ? 1 : 0) +
							(showFirstVisitReimbursement ? 1 : 0));
		} else {
			distinctColumnNames = new ArrayList<String>(
					(showVisitScheduleAppointmentsStartStop ? 1 : 0) +
							(!CommonUtil.ENCRPYTED_PROBAND_LIST_STATUS_ENTRY_REASON && showEnrollmentStatusReason ? 1 : 0) +
							(showEnrollmentStatus ? 1 : 0) +
							(showEnrollmentStatusTimestamp ? 1 : 0) +
							(showEnrollmentStatusTypeIsCount ? 1 : 0) +
							(showAliquotVisitReimbursement ? 1 : 0) +
							(showFirstVisitReimbursement ? 1 : 0));
		}
		if (showVisitScheduleAppointmentsStartStop) {
			distinctColumnNames.add(VisitScheduleExcelWriter.getVisitScheduleAppointmentsStartStopColumnName(settingsDepartmentId));
		}
		if ((!CommonUtil.ENCRPYTED_PROBAND_LIST_STATUS_ENTRY_REASON || passDecryption) && showEnrollmentStatusReason) {
			distinctColumnNames.add(VisitScheduleExcelWriter.getEnrollmentStatusReasonColumnName(settingsDepartmentId));
		}
		if (showEnrollmentStatus) {
			distinctColumnNames.add(VisitScheduleExcelWriter.getEnrollmentStatusColumnName(settingsDepartmentId));
		}
		if (showEnrollmentStatusTimestamp) {
			distinctColumnNames.add(VisitScheduleExcelWriter.getEnrollmentStatusTimestampColumnName(settingsDepartmentId));
		}
		if (showEnrollmentStatusTypeIsCount) {
			distinctColumnNames.add(VisitScheduleExcelWriter.getEnrollmentStatusTypeIsCountColumnName(settingsDepartmentId));
		}
		if (showAliquotVisitReimbursement) {
			distinctColumnNames.add(VisitScheduleExcelWriter.getAliquotVisitReimbursementColumnName(settingsDepartmentId));
		}
		if (showFirstVisitReimbursement) {
			distinctColumnNames.add(VisitScheduleExcelWriter.getFirstVisitReimbursementColumnName(settingsDepartmentId));
		}
		Collection VOs = new ArrayList(visitScheduleItems.size());
		String fieldKey;
		Object fieldValue;
		HashMap<Long, HashMap<String, Object>> distinctFieldRows = new HashMap<Long, HashMap<String, Object>>(VOs.size());
		Iterator visitScheduleItemsIt = visitScheduleItems.iterator();
		HashMap<Long, HashMap<Long, HashMap<Long, Integer>>> itemsPerGroupVisitCountProbandMap = new HashMap<Long, HashMap<Long, HashMap<Long, Integer>>>();
		Long id = 1l;
		while (visitScheduleItemsIt.hasNext()) {
			Object vo = visitScheduleItemsIt.next();
			VisitOutVO visitVO;
			ProbandGroupOutVO groupVO;
			Date stop;
			Long visitScheduleItemId;
			HashMap<String, Object> fieldRow = new HashMap<String, Object>(distinctColumnNames.size());
			fieldKey = VisitScheduleExcelWriter.getVisitScheduleAppointmentsStartStopColumnName(settingsDepartmentId);
			if (vo instanceof VisitScheduleAppointmentVO) {
				VisitScheduleAppointmentVO visitScheduleAppointmentVO = (VisitScheduleAppointmentVO) vo;
				probandVO = visitScheduleAppointmentVO.getProband();
				visitScheduleItemId = visitScheduleAppointmentVO.getId();
				visitScheduleAppointmentVO.setId(id);
				trialVO = visitScheduleAppointmentVO.getTrial();
				visitVO = visitScheduleAppointmentVO.getVisit();
				groupVO = visitScheduleAppointmentVO.getGroup();
				stop = visitScheduleAppointmentVO.getStop();
				if (showVisitScheduleAppointmentsStartStop) {
					fieldRow.put(fieldKey, VisitScheduleExcelWriter.getVisitScheduleAppointmentValue(settingsDepartmentId, visitScheduleAppointmentVO));
				}
			} else {
				VisitScheduleItemOutVO visitScheduleItemVO = visitScheduleItemDao.toVisitScheduleItemOutVO((VisitScheduleItem) vo);
				visitScheduleItemId = visitScheduleItemVO.getId();
				visitScheduleItemVO.setId(id);
				trialVO = visitScheduleItemVO.getTrial();
				visitVO = visitScheduleItemVO.getVisit();
				groupVO = visitScheduleItemVO.getGroup();
				vo = visitScheduleItemVO;
				stop = visitScheduleItemVO.getStop();
				if (showVisitScheduleAppointmentsStartStop) {
					fieldRow.put(fieldKey, VisitScheduleExcelWriter.getVisitScheduleAppointmentValue(settingsDepartmentId, visitScheduleItemVO));
				}
			}
			if (probandVO != null) {
				ProbandListStatusEntry probandListStatusEntry = probandListStatusEntryDao.findRecentStatus(trialVO.getId(), probandVO.getId(),
						new HashSet<Long>(Arrays.asList(visitScheduleItemId)), CommonUtil.dateToTimestamp(stop));
				if (probandListStatusEntry == null) {
					probandListStatusEntry = probandListStatusEntryDao.findRecentStatus(trialVO.getId(), probandVO.getId(),
							new HashSet<Long>(), CommonUtil.dateToTimestamp(stop));
				}
				ProbandListStatusEntryOutVO probandListStatusEntryVO = null;
				if (probandListStatusEntry != null) {
					probandListStatusEntryVO = probandListStatusEntryDao.toProbandListStatusEntryOutVO(probandListStatusEntry);
				}
				fieldKey = VisitScheduleExcelWriter.RECENT_PROBAND_LIST_STATUS_ENTRY;
				fieldValue = probandListStatusEntryVO;
				fieldRow.put(fieldKey, fieldValue); // for rowcolor
				if (showEnrollmentStatus) {
					fieldKey = VisitScheduleExcelWriter.getEnrollmentStatusColumnName(settingsDepartmentId);
					fieldValue = probandListStatusEntryVO == null ? "" : probandListStatusEntryVO.getStatus().getName();
					fieldRow.put(fieldKey, fieldValue);
				}
				if ((!CommonUtil.ENCRPYTED_PROBAND_LIST_STATUS_ENTRY_REASON || passDecryption) && showEnrollmentStatusReason) {
					fieldKey = VisitScheduleExcelWriter.getEnrollmentStatusReasonColumnName(settingsDepartmentId);
					fieldValue = probandListStatusEntryVO == null ? "" : probandListStatusEntryVO.getReason();
					fieldRow.put(fieldKey, fieldValue);
				}
				if (showEnrollmentStatusTimestamp) {
					fieldKey = VisitScheduleExcelWriter.getEnrollmentStatusTimestampColumnName(settingsDepartmentId);
					fieldValue = probandListStatusEntryVO == null ? null : probandListStatusEntryVO.getRealTimestamp();
					fieldRow.put(fieldKey, fieldValue);
				}
				if (showEnrollmentStatusTypeIsCount) {
					fieldKey = VisitScheduleExcelWriter.getEnrollmentStatusTypeIsCountColumnName(settingsDepartmentId);
					fieldValue = probandListStatusEntryVO == null ? null : probandListStatusEntryVO.getStatus().isCount();
					fieldRow.put(fieldKey, fieldValue);
				}
			}
			Long groupId = groupVO == null ? null : groupVO.getId();
			Long visitId = visitVO == null ? null : visitVO.getId();
			Long probandId = probandVO == null ? null : probandVO.getId();
			HashMap<Long, HashMap<Long, Integer>> itemsPerGroupVisitCountMap;
			if (itemsPerGroupVisitCountProbandMap.containsKey(probandId)) {
				itemsPerGroupVisitCountMap = itemsPerGroupVisitCountProbandMap.get(probandId);
			} else {
				itemsPerGroupVisitCountMap = new HashMap<Long, HashMap<Long, Integer>>();
				itemsPerGroupVisitCountProbandMap.put(probandId, itemsPerGroupVisitCountMap);
			}
			HashMap<Long, Integer> itemsPerVisitCountMap;
			int count = 0;
			if (itemsPerGroupVisitCountMap.containsKey(groupId)) {
				itemsPerVisitCountMap = itemsPerGroupVisitCountMap.get(groupId);
				if (itemsPerVisitCountMap.containsKey(visitId)) {
					count = itemsPerVisitCountMap.get(visitId);
				}
			} else {
				itemsPerVisitCountMap = new HashMap<Long, Integer>();
				itemsPerGroupVisitCountMap.put(groupId, itemsPerVisitCountMap);
			}
			itemsPerVisitCountMap.put(visitId, count + 1);
			distinctFieldRows.put(id, fieldRow);
			VOs.add(vo);
			id += 1l;
		}
		switch (style) {
			case TRIAL_VISIT_SCHEDULE:
				Collections.sort((List<VisitScheduleItemOutVO>) VOs, new VisitScheduleItemOutVOComparator(false));
				break;
			case PROBAND_VISIT_SCHEDULE:
				Collections.sort((List<VisitScheduleItemOutVO>) VOs, new VisitScheduleItemOutVOComparator(true));
				break;
			case PROBAND_TRIAL_VISIT_SCHEDULE:
				Collections.sort((List<VisitScheduleItemOutVO>) VOs, new VisitScheduleItemOutVOComparator(true));
				break;
			case TRAVEL_EXPENSES_VISIT_SCHEDULE:
				Collections.sort((List<VisitScheduleItemOutVO>) VOs, new VisitScheduleItemOutVOComparator(true));
				break;
			case PROBAND_APPOINTMENT_SCHEDULE:
				Collections.sort((List<VisitScheduleAppointmentVO>) VOs, new VisitScheduleAppointmentIntervalComparator(false));
				break;
			case VISIT_PLAN:
				Collections.sort((List<VisitScheduleItemOutVO>) VOs, new VisitScheduleItemOutVOComparator(true));
				break;
			default:
		}
		HashMap<Long, HashMap<Long, HashSet<Long>>> firstCheckProbandMap = new HashMap<Long, HashMap<Long, HashSet<Long>>>(itemsPerGroupVisitCountProbandMap.size());
		Iterator vosIt = VOs.iterator();
		while (vosIt.hasNext()) { // final VOs order is relevant here
			Object vo = vosIt.next();
			VisitOutVO visitVO;
			ProbandGroupOutVO groupVO;
			if (vo instanceof VisitScheduleAppointmentVO) {
				VisitScheduleAppointmentVO visitScheduleAppointmentVO = (VisitScheduleAppointmentVO) vo;
				visitVO = visitScheduleAppointmentVO.getVisit();
				groupVO = visitScheduleAppointmentVO.getGroup();
				probandVO = visitScheduleAppointmentVO.getProband();
				id = visitScheduleAppointmentVO.getId();
			} else {
				VisitScheduleItemOutVO visitScheduleItemVO = (VisitScheduleItemOutVO) vo;
				visitVO = visitScheduleItemVO.getVisit();
				groupVO = visitScheduleItemVO.getGroup();
				id = visitScheduleItemVO.getId();
			}
			HashMap<String, Object> fieldRow = distinctFieldRows.get(id);
			Long groupId = groupVO == null ? null : groupVO.getId();
			Long visitId = visitVO == null ? null : visitVO.getId();
			Long probandId = probandVO == null ? null : probandVO.getId();
			HashMap<Long, HashSet<Long>> firstCheckMap;
			if (firstCheckProbandMap.containsKey(probandId)) {
				firstCheckMap = firstCheckProbandMap.get(probandId);
			} else {
				firstCheckMap = new HashMap<Long, HashSet<Long>>();
				firstCheckProbandMap.put(probandId, firstCheckMap);
			}
			HashSet<Long> firstCheck;
			if (firstCheckMap.containsKey(groupId)) {
				firstCheck = firstCheckMap.get(groupId);
			} else {
				firstCheck = new HashSet<Long>();
				firstCheckMap.put(groupId, firstCheck);
			}
			boolean isFirstItemOfGroupVisit = firstCheck.add(visitId);
			if (showAliquotVisitReimbursement) {
				fieldKey = VisitScheduleExcelWriter.getAliquotVisitReimbursementColumnName(settingsDepartmentId);
				if (visitVO != null) {
					fieldValue = visitVO.getReimbursement() / ((double) itemsPerGroupVisitCountProbandMap.get(probandId).get(groupId).get(visitId));
				} else {
					fieldValue = null;
				}
				fieldRow.put(fieldKey, fieldValue);
			}
			if (showFirstVisitReimbursement) {
				fieldKey = VisitScheduleExcelWriter.getFirstVisitReimbursementColumnName(settingsDepartmentId);
				if (visitVO != null && isFirstItemOfGroupVisit) {
					fieldValue = visitVO.getReimbursement();
				} else {
					fieldValue = null;
				}
				fieldRow.put(fieldKey, fieldValue);
			}
		}
		writer.setVOs(VOs);
		writer.setDistinctColumnNames(distinctColumnNames);
		writer.setDistinctFieldRows(distinctFieldRows);
		User user = CoreUtil.getUser();
		writer.getExcelVO().setRequestingUser(userDao.toUserOutVO(user));
		(new ExcelExporter(writer, writer)).write();
		return writer.getExcelVO();
	}

	/**
	 * The value with the unit to store, see {@link InputFieldUnits#resolveUnitId}: a copy if the unit differs, the argument is not changed.
	 */
	public static ECRFFieldValueInVO resolveInputFieldUnit(ECRFFieldValueInVO value, InputField inputField, InputFieldValue originalValue) {
		Long unitId = InputFieldUnits.resolveUnitId(inputField, value.getUnitId(), value.getTextValue(), value.getLongValue(), value.getFloatValue(), originalValue);
		if (!Objects.equals(unitId, value.getUnitId())) {
			value = new ECRFFieldValueInVO(value);
			value.setUnitId(unitId);
		}
		return value;
	}

	public final static boolean ecrfFieldValueEquals(ECRFFieldValueInVO modified, InputFieldValue original, boolean force) {
		return !force && ECRF_FIELD_VALUE_EQUALS_ADAPTER.valueEquals(modified, original);
	}

	private static StaffAddressOutVO findOrganisationCvAddress(StaffOutVO staffVO, boolean first, StaffAddressDao staffAddressDao) {
		StaffAddressOutVO addressVO;
		if (staffVO != null) {
			try {
				if (first || !staffVO.isPerson()) {
					addressVO = staffAddressDao.toStaffAddressOutVO(staffAddressDao.findByStaff(staffVO.getId(), true, null, null, null).iterator().next());
				} else {
					throw new NoSuchElementException();
				}
			} catch (NoSuchElementException e) {
				addressVO = findOrganisationCvAddress(staffVO.getParent(), false, staffAddressDao);
			}
		} else {
			addressVO = null;
		}
		return addressVO;
	}

	private static ArrayList<LightInputFieldUnitOutVO> localizeInputFieldUnits(InputFieldOutVO inputField, Locales locale) {
		ArrayList<LightInputFieldUnitOutVO> result = new ArrayList<LightInputFieldUnitOutVO>(inputField.getUnits().size());
		Iterator<LightInputFieldUnitOutVO> it = inputField.getUnits().iterator();
		while (it.hasNext()) {
			LightInputFieldUnitOutVO unit = it.next();
			if (unit.getLocalized()) {
				unit = new LightInputFieldUnitOutVO(unit);
				unit.setName(L10nUtil.getInputFieldUnitName(locale, unit.getNameL10nKey()));
				unit.setValidationErrorMsg(L10nUtil.getInputFieldValidationErrorMsg(locale, unit.getValidationErrorMsgL10nKey()));
			}
			result.add(unit);
		}
		return result;
	}

	public static String getAutocompletePresetValue(Long inputFieldId, InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) {
		InputFieldSelectionSetValue preset = inputFieldSelectionSetValueDao.getFieldPreset(inputFieldId);
		if (preset != null) {
			return preset.getValue();
		}
		return null;
	}

	public static String getCvAddressBlock(StaffOutVO staff, String lineBreak, StaffAddressDao staffAddressDao) {
		return CommonUtil.getCvAddressBlock(findOrganisationCvAddress(staff, true, staffAddressDao), staff, lineBreak);
	}

	public static String getCvStaffPathString(StaffOutVO staff) {
		StringBuilder result = new StringBuilder();
		appendCvStaffPath(result, staff, true);
		return result.toString();
	}

	public static Collection<ECRFFieldValueJsonVO> getEcrfFieldJsonValues(Long visitId, Long repeatIndex, Collection<Map> ecrfFieldValues, HashMap<String, Long> maxSeriesIndexMap,
			HashMap<String, Long> fieldMaxPositionMap, HashMap<String, Long> fieldMinPositionMap,
			HashMap<String, Set<ECRFField>> seriesEcrfFieldMap, boolean filterJsValues, ECRFFieldValueDao ecrfFieldValueDao,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) throws Exception {
		ArrayList<ECRFFieldValueJsonVO> result = new ArrayList<ECRFFieldValueJsonVO>(ecrfFieldValues.size());
		Iterator<Map> ecrfFieldValuesIt = ecrfFieldValues.iterator(); // must be sorted by section and position!
		while (ecrfFieldValuesIt.hasNext()) {
			Map<String, Object> entities = ecrfFieldValuesIt.next();
			ECRFFieldValue ecrfFieldValue = (ECRFFieldValue) entities.get(ECRF_FIELD_VALUE_DAO_ECRF_FIELD_VALUE_ALIAS);
			ECRFField ecrfField;
			Set<ECRFField> seriesEcrfFields;
			if (ecrfFieldValue != null) {
				ecrfField = ecrfFieldValue.getEcrfField();
				if (!filterJsValues || !CommonUtil.isEmptyString(ecrfField.getJsVariableName())) {
					result.add(ecrfFieldValueDao.toECRFFieldValueJsonVO(ecrfFieldValue));
					Long maxSeriesIndex;
					Long fieldMaxPosition;
					if (ecrfField.isSeries()
							&& maxSeriesIndexMap != null && seriesEcrfFieldMap != null && fieldMaxPositionMap != null
							&& (maxSeriesIndex = maxSeriesIndexMap.get(ecrfField.getSection())) != null
							&& (fieldMaxPosition = fieldMaxPositionMap.get(ecrfField.getSection())) != null
							&& (seriesEcrfFields = seriesEcrfFieldMap.get(ecrfField.getSection())) != null
							&& maxSeriesIndex.equals(ecrfFieldValue.getIndex())
							&& seriesEcrfFields.contains(ecrfField)
							&& ecrfField.getPosition() == fieldMaxPosition.longValue()) {
						Iterator<ECRFField> seriesEcrfFieldsIt = seriesEcrfFields.iterator();
						while (seriesEcrfFieldsIt.hasNext()) {
							ECRFField seriesEcrfField = seriesEcrfFieldsIt.next();
							result.add(createPresetEcrfFieldJsonValue(seriesEcrfField, visitId, repeatIndex, maxSeriesIndex + 1l, inputFieldSelectionSetValueDao));
						}
					}
				}
			} else {
				ecrfField = (ECRFField) entities.get(ECRF_FIELD_VALUE_DAO_ECRF_FIELD_ALIAS);
				if (!filterJsValues || !CommonUtil.isEmptyString(ecrfField.getJsVariableName())) {
					Long fieldMinPosition;
					if (ecrfField.isSeries()) {
						if (seriesEcrfFieldMap != null && fieldMinPositionMap != null
								&& (fieldMinPosition = fieldMinPositionMap.get(ecrfField.getSection())) != null
								&& (seriesEcrfFields = seriesEcrfFieldMap.get(ecrfField.getSection())) != null
								&& seriesEcrfFields.contains(ecrfField)
								&& ecrfField.getPosition() == fieldMinPosition.longValue()) {
							Iterator<ECRFField> seriesEcrfFieldsIt = seriesEcrfFields.iterator();
							while (seriesEcrfFieldsIt.hasNext()) {
								ECRFField seriesEcrfField = seriesEcrfFieldsIt.next();
								result.add(createPresetEcrfFieldJsonValue(seriesEcrfField, visitId, repeatIndex, 0l, inputFieldSelectionSetValueDao));
							}
						}
					} else {
						result.add(createPresetEcrfFieldJsonValue(ecrfField, visitId, repeatIndex, null, inputFieldSelectionSetValueDao));
					}
				}
			}
		}
		return result;
	}

	public static ECRFFieldValuesOutVO getEcrfFieldValues(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex, boolean addSeries, boolean jsValues,
			boolean loadAllJsValues,
			String fieldQuery, PSFVO psf,
			ECRFFieldDao ecrfFieldDao,
			ECRFFieldValueDao ecrfFieldValueDao,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao,
			ECRFFieldStatusTypeDao ecrfFieldStatusTypeDao)
			throws Exception {
		ECRFFieldValuesOutVO result = new ECRFFieldValuesOutVO();
		if (listEntryVO != null && ecrfVO != null) {
			Collection<Map> ecrfFieldValues = ecrfFieldValueDao.findByListEntryEcrfVisitJsField(listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex, true,
					null,
					fieldQuery, psf);
			HashMap<String, Long> maxSeriesIndexMap = null;
			HashMap<String, Long> fieldMaxPositionMap = null;
			HashMap<String, Long> fieldMinPositionMap = null;
			HashMap<String, Set<ECRFField>> seriesEcrfFieldMap = null;
			if (addSeries && CommonUtil.isEmptyString(fieldQuery)) {
				maxSeriesIndexMap = new HashMap<String, Long>();
				fieldMaxPositionMap = new HashMap<String, Long>();
				fieldMinPositionMap = new HashMap<String, Long>();
				seriesEcrfFieldMap = new HashMap<String, Set<ECRFField>>();
				initSeriesEcrfFieldMaps(
						ecrfFieldDao.findByTrialEcrfSeriesJs(null, ecrfVO.getId(), true, true, null, null),
						listEntryVO.getId(),
						ecrfVO.getId(),
						visitVO != null ? visitVO.getId() : null,
						repeatIndex,
						maxSeriesIndexMap,
						fieldMaxPositionMap,
						fieldMinPositionMap,
						seriesEcrfFieldMap,
						ecrfFieldValueDao);
			}
			result.setPageValues(getEcrfFieldValues(listEntryVO, visitVO, repeatIndex, ecrfFieldValues, maxSeriesIndexMap, fieldMaxPositionMap, fieldMinPositionMap, seriesEcrfFieldMap,
					null,
					ecrfFieldDao,
					ecrfFieldValueDao,
					ecrfFieldStatusEntryDao,
					ecrfFieldStatusTypeDao));
			if (jsValues) {
				if (addSeries && CommonUtil.isEmptyString(fieldQuery)) {
					maxSeriesIndexMap.clear();
					fieldMaxPositionMap.clear();
					fieldMinPositionMap.clear();
					seriesEcrfFieldMap.clear();
					initSeriesEcrfFieldMaps(
							ecrfFieldDao.findByTrialEcrfSeriesJs(null, ecrfVO.getId(), true, true, true, null),
							listEntryVO.getId(),
							ecrfVO.getId(),
							visitVO != null ? visitVO.getId() : null,
							repeatIndex,
							maxSeriesIndexMap,
							fieldMaxPositionMap,
							fieldMinPositionMap,
							seriesEcrfFieldMap,
							ecrfFieldValueDao);
				}
				if (loadAllJsValues) {
					result.setJsValues(getEcrfFieldJsonValues(visitVO != null ? visitVO.getId() : null, repeatIndex,
							ecrfFieldValueDao.findByListEntryEcrfVisitJsField(listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex, true, true, null,
									null),
							maxSeriesIndexMap, fieldMaxPositionMap, fieldMinPositionMap, seriesEcrfFieldMap,
							false, ecrfFieldValueDao,
							inputFieldSelectionSetValueDao));
				} else {
					result.setJsValues(getEcrfFieldJsonValues(visitVO != null ? visitVO.getId() : null, repeatIndex, ecrfFieldValues, maxSeriesIndexMap, fieldMaxPositionMap,
							fieldMinPositionMap, seriesEcrfFieldMap,
							true, ecrfFieldValueDao,
							inputFieldSelectionSetValueDao));
				}
			}
		}
		return result;
	}

	public static Collection<ECRFFieldValueOutVO> getEcrfFieldValues(ProbandListEntryOutVO listEntryVO, VisitOutVO visitVO, Long repeatIndex, Collection<Map> ecrfFieldValues,
			HashMap<String, Long> maxSeriesIndexMap,
			HashMap<String, Long> fieldMaxPositionMap, HashMap<String, Long> fieldMinPositionMap,
			HashMap<String, Set<ECRFField>> seriesEcrfFieldMap, Locales locale, ECRFFieldDao ecrfFieldDao, ECRFFieldValueDao ecrfFieldValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao, ECRFFieldStatusTypeDao ecrfFieldStatusTypeDao) throws Exception {
		ArrayList<ECRFFieldValueOutVO> result = new ArrayList<ECRFFieldValueOutVO>(ecrfFieldValues.size());
		Iterator<Map> ecrfFieldValuesIt = ecrfFieldValues.iterator(); // must be sorted by section and position!
		while (ecrfFieldValuesIt.hasNext()) {
			Map<String, Object> entities = ecrfFieldValuesIt.next();
			ECRFFieldValue ecrfFieldValue = (ECRFFieldValue) entities.get(ECRF_FIELD_VALUE_DAO_ECRF_FIELD_VALUE_ALIAS);
			ECRFField ecrfField;
			Set<ECRFField> seriesEcrfFields;
			if (ecrfFieldValue != null) {
				ecrfField = ecrfFieldValue.getEcrfField();
				result.add(ecrfFieldValueDao.toECRFFieldValueOutVO(ecrfFieldValue));
				Long maxSeriesIndex;
				Long fieldMaxPosition;
				if (ecrfField.isSeries()
						&& maxSeriesIndexMap != null && seriesEcrfFieldMap != null && fieldMaxPositionMap != null
						&& (maxSeriesIndex = maxSeriesIndexMap.get(ecrfField.getSection())) != null
						&& (fieldMaxPosition = fieldMaxPositionMap.get(ecrfField.getSection())) != null
						&& (seriesEcrfFields = seriesEcrfFieldMap.get(ecrfField.getSection())) != null
						&& maxSeriesIndex.equals(ecrfFieldValue.getIndex())
						&& seriesEcrfFields.contains(ecrfField)
						&& ecrfField.getPosition() == fieldMaxPosition.longValue()) {
					Iterator<ECRFField> seriesEcrfFieldsIt = seriesEcrfFields.iterator();
					while (seriesEcrfFieldsIt.hasNext()) {
						ECRFField seriesEcrfField = seriesEcrfFieldsIt.next();
						// if (pageSize != null && result.size() >= pageSize) {
						// break;// new section will be incomplete, so dont use unless fields are optional..
						// } else {
						result.add(createPresetEcrfFieldOutValue(listEntryVO, visitVO, repeatIndex, ecrfFieldDao.toECRFFieldOutVO(seriesEcrfField), maxSeriesIndex + 1l, locale,
								ecrfFieldStatusEntryDao,
								ecrfFieldStatusTypeDao));
					}
				}
			} else {
				ecrfField = (ECRFField) entities.get(ECRF_FIELD_VALUE_DAO_ECRF_FIELD_ALIAS);
				Long fieldMinPosition;
				if (ecrfField.isSeries()) {
					if (seriesEcrfFieldMap != null && fieldMinPositionMap != null
							&& (fieldMinPosition = fieldMinPositionMap.get(ecrfField.getSection())) != null
							&& (seriesEcrfFields = seriesEcrfFieldMap.get(ecrfField.getSection())) != null
							&& seriesEcrfFields.contains(ecrfField)
							&& ecrfField.getPosition() == fieldMinPosition.longValue()) {
						Iterator<ECRFField> seriesEcrfFieldsIt = seriesEcrfFields.iterator();
						while (seriesEcrfFieldsIt.hasNext()) {
							ECRFField seriesEcrfField = seriesEcrfFieldsIt.next();
							result.add(createPresetEcrfFieldOutValue(listEntryVO, visitVO, repeatIndex, ecrfFieldDao.toECRFFieldOutVO(seriesEcrfField), 0l, locale, ecrfFieldStatusEntryDao,
									ecrfFieldStatusTypeDao));
						}
					}
				} else {
					result.add(createPresetEcrfFieldOutValue(listEntryVO, visitVO, repeatIndex, ecrfFieldDao.toECRFFieldOutVO(ecrfField), null, locale, ecrfFieldStatusEntryDao,
							ecrfFieldStatusTypeDao));
				}
			}
		}
		return result;
	}

	public static ArrayList getIndexFieldLog(long listEntryId, Long visitId, Long repeatIndex, long ecrfFieldId, Long index, boolean blank, boolean auditTrail, boolean skipMostRecentValue,
			boolean skipMostRecentStatus, ECRFFieldStatusQueue[] queues,
			ECRFFieldValueDao ecrfFieldValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) throws Exception {
		EcrfFieldValueStatusEntryOutVOComparator ecrfFieldValueStatusEntryOutVOComparator = new EcrfFieldValueStatusEntryOutVOComparator(true);
		ArrayList indexFieldLog = new ArrayList();
		Collection log;
		if (!blank && auditTrail) {
			log = ecrfFieldValueDao.findByListEntryVisitEcrfFieldIndex(listEntryId, visitId, repeatIndex, ecrfFieldId, index, true, true, null);
			Iterator logIt = log.iterator();
			if (skipMostRecentValue && logIt.hasNext()) {
				logIt.next();
			} // skip most actual element
			while (logIt.hasNext()) {
				indexFieldLog.add(ecrfFieldValueDao.toECRFFieldValueOutVO((ECRFFieldValue) logIt.next()));
			}
		}
		if (!blank && queues != null) {
			for (int i = 0; i < queues.length; i++) {
				log = ecrfFieldStatusEntryDao.findByListEntryVisitEcrfFieldIndex(queues[i], listEntryId, visitId, repeatIndex, ecrfFieldId, index, false, true, null);
				Iterator logIt = log.iterator();
				if (skipMostRecentStatus && logIt.hasNext()) {
					logIt.next();
				} // skip most actual element
				while (logIt.hasNext()) {
					indexFieldLog.add(ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVO((ECRFFieldStatusEntry) logIt.next()));
				}
			}
		}
		Collections.sort(indexFieldLog, ecrfFieldValueStatusEntryOutVOComparator);
		return indexFieldLog;
	}

	public static Collection<InquiryValueJsonVO> getInquiryJsonValues(Collection<Map> inquiryValues,
			boolean filterJsValues, InquiryValueDao inquiryValueDao,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) throws Exception {
		ArrayList<InquiryValueJsonVO> result = new ArrayList<InquiryValueJsonVO>(inquiryValues.size());
		Iterator<Map> inquiryValuesIt = inquiryValues.iterator();
		while (inquiryValuesIt.hasNext()) {
			Map<String, Object> entities = inquiryValuesIt.next();
			InquiryValue inquiryValue = (InquiryValue) entities.get(INQUIRY_VALUE_DAO_INQUIRY_VALUE_ALIAS);
			if (inquiryValue != null) {
				if (!filterJsValues || !CommonUtil.isEmptyString(inquiryValue.getInquiry().getJsVariableName())) {
					result.add(inquiryValueDao.toInquiryValueJsonVO(inquiryValue));
				}
			} else {
				Inquiry inquiry = (Inquiry) entities.get(INQUIRY_VALUE_DAO_INQUIRY_ALIAS);
				if (!filterJsValues || !CommonUtil.isEmptyString(inquiry.getJsVariableName())) {
					result.add(createPresetInquiryJsonValue(inquiry, inputFieldSelectionSetValueDao));
				}
			}
		}
		return result;
	}

	public static Collection<InquiryValueOutVO> getInquiryValues(ProbandOutVO probandVO, VisitOutVO visitVO, Collection<Map> inquiryValues, Locales locale,
			InquiryDao inquiryDao, InquiryValueDao inquiryValueDao) throws Exception {
		ArrayList<InquiryValueOutVO> result = new ArrayList<InquiryValueOutVO>(inquiryValues.size());
		Iterator<Map> inquiryValuesIt = inquiryValues.iterator();
		while (inquiryValuesIt.hasNext()) {
			Map<String, Object> entities = inquiryValuesIt.next();
			InquiryValueOutVO inquiryValueVO;
			InquiryValue inquiryValue = (InquiryValue) entities.get(INQUIRY_VALUE_DAO_INQUIRY_VALUE_ALIAS);
			if (inquiryValue != null) {
				inquiryValueVO = inquiryValueDao.toInquiryValueOutVO(inquiryValue);
			} else {
				InquiryOutVO inquiryVO = inquiryDao.toInquiryOutVO((Inquiry) entities.get(INQUIRY_VALUE_DAO_INQUIRY_ALIAS));
				inquiryValueVO = createPresetInquiryOutValue(probandVO, inquiryVO, visitVO, locale);
			}
			result.add(inquiryValueVO);
		}
		return result;
	}

	public static Collection<InquiryValue> getInquiryValues(Collection<Map> inquiryValues) throws Exception {
		ArrayList<InquiryValue> result = new ArrayList<InquiryValue>(inquiryValues.size());
		Iterator<Map> inquiryValuesIt = inquiryValues.iterator();
		while (inquiryValuesIt.hasNext()) {
			Map<String, Object> entities = inquiryValuesIt.next();
			InquiryValue inquiryValue = (InquiryValue) entities.get(INQUIRY_VALUE_DAO_INQUIRY_VALUE_ALIAS);
			if (inquiryValue != null) {
				result.add(inquiryValue);
			}
		}
		return result;
	}

	/**
	 * The views of a trial's inquiries: no visit (null, if there are inquiries without visits or none with visits),
	 * then the visits that inquiries are assigned to. A subject's values are read, counted and shown per view.
	 */
	public static ArrayList<Visit> getInquiryVisitViews(Trial trial, Boolean active, Boolean activeSignup, InquiryDao inquiryDao, VisitDao visitDao) {
		Collection<Visit> visits = visitDao.findByInquiries(trial.getId(), active, activeSignup);
		ArrayList<Visit> result = new ArrayList<Visit>(visits.size() + 1);
		if (visits.size() == 0 || inquiryDao.getCountByVisit(trial.getId(), (Long) null, active, activeSignup) > 0) {
			result.add(null);
		}
		result.addAll(visits);
		return result;
	}

	/**
	 * The visits a subject has a value of the inquiry for: the assigned visits, or one null entry if there are none.
	 */
	public static Collection<VisitOutVO> getInquiryVisitSlots(InquiryOutVO inquiryVO) {
		if (inquiryVO.getVisits().size() > 0) {
			return inquiryVO.getVisits();
		}
		ArrayList<VisitOutVO> result = new ArrayList<VisitOutVO>(1);
		result.add(null);
		return result;
	}

	public static String getInquiryVisitKey(Long inquiryId, Long visitId) {
		return visitId != null ? inquiryId + "_" + visitId : inquiryId.toString();
	}

	public static String getInquiryVisitKey(InquiryValue inquiryValue) {
		return getInquiryVisitKey(inquiryValue.getInquiry().getId(), inquiryValue.getVisit() != null ? inquiryValue.getVisit().getId() : null);
	}

	/**
	 * The visit of an inquiry view: null, or a visit of the trial.
	 */
	public static Visit checkInquiryVisit(Long visitId, Trial trial, VisitDao visitDao, TrialDao trialDao) throws ServiceException {
		if (visitId == null) {
			return null;
		}
		Visit visit = CheckIDUtil.checkVisitId(visitId, visitDao);
		if (!trial.equals(visit.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_WRONG_VISIT, visit.getTitle(),
					CommonUtil.trialOutVOToString(trialDao.toTrialOutVO(trial)));
		}
		return visit;
	}

	public static InquiryValuesOutVO getInquiryValues(Trial trial, ProbandOutVO probandVO, VisitOutVO visitVO, Boolean active, Boolean activeSignup, boolean jsValues,
			boolean loadAllJsValues,
			boolean sort,
			PSFVO psf, InquiryDao inquiryDao, InquiryValueDao inquiryValueDao, InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) throws Exception {
		return getInquiryValues(trial, probandVO, visitVO, active, activeSignup, jsValues, loadAllJsValues, sort, null, psf, inquiryDao, inquiryValueDao,
				inputFieldSelectionSetValueDao);
	}

	public static InquiryValuesOutVO getInquiryValues(Trial trial, ProbandOutVO probandVO, VisitOutVO visitVO, Boolean active, Boolean activeSignup, boolean jsValues,
			boolean loadAllJsValues,
			boolean sort, String fieldQuery,
			PSFVO psf, InquiryDao inquiryDao, InquiryValueDao inquiryValueDao, InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) throws Exception {
		InquiryValuesOutVO result = new InquiryValuesOutVO();
		Long visitId = visitVO != null ? visitVO.getId() : null;
		Collection<Map> inquiryValues = inquiryValueDao.findByProbandTrialActiveJsField(probandVO.getId(), trial.getId(), visitId, active, activeSignup, sort, null, fieldQuery,
				psf);
		result.setPageValues(getInquiryValues(probandVO, visitVO, inquiryValues, null,
				inquiryDao, inquiryValueDao));
		if (jsValues) {
			if (loadAllJsValues) {
				result.setJsValues(getInquiryJsonValues(
						inquiryValueDao.findByProbandTrialActiveJsField(probandVO.getId(), trial.getId(), visitId, active, activeSignup, sort, true, null, null),
						false, inquiryValueDao, inputFieldSelectionSetValueDao));
			} else {
				result.setJsValues(getInquiryJsonValues(inquiryValues,
						true, inquiryValueDao, inputFieldSelectionSetValueDao));
			}
		}
		return result;
	}

	public static Date getLogonExpirationDate(Password password) {
		return DateCalc.addInterval(getPasswordDate(password), password.getValidityPeriod(), password.getValidityPeriodDays());
	}

	public static String getVslFileMessage(VelocityEngine velocityEngine, String messageVslFileName, Map messageParameters, String encoding) throws Exception {
		if (messageVslFileName != null && messageVslFileName.length() > 0) {
			Iterator<String> it = FileOverloads.PROPERTIES_SEARCH_PATHS.iterator();
			while (it.hasNext()) {
				try {
					java.io.File messageVslFile = new java.io.File(it.next(), messageVslFileName);
					FileInputStream stream = new FileInputStream(messageVslFile);
					try {
						StringWriter result = new StringWriter();
						velocityEngine.evaluate(new VelocityContext(messageParameters), result, messageVslFile.getName(), new InputStreamReader(stream, encoding));
						return result.toString();
					} catch (IOException e) {
					} finally {
						stream.close();
					}
				} catch (FileNotFoundException e) {
				} catch (SecurityException e) {
				}
			}
			StringWriter result = new StringWriter();
			velocityEngine.mergeTemplate(messageVslFileName, encoding, new VelocityContext(messageParameters), result);
			return result.toString();
		} else {
			return null;
		}
	}

	public static String getMassMailMessage(VelocityEngine velocityEngine, MassMailOutVO massMail, ProbandOutVO proband, String beacon, String token, Date now,
			Map messageParameters,
			TrialTagValueDao trialTagValueDao, ProbandListEntryDao probandListEntryDao, ProbandListEntryTagValueDao probandListEntryTagValueDao,
			VisitScheduleItemDao visitScheduleItemDao,
			InventoryBookingDao inventoryBookingDao,
			ProbandTagValueDao probandTagValueDao,
			ProbandContactDetailValueDao probandContactDetailValueDao,
			ProbandAddressDao probandAddressDao,
			DiagnosisDao diagnosisDao,
			ProcedureDao procedureDao,
			MedicationDao medicationDao,
			BankAccountDao bankAccountDao,
			JournalEntryDao journalEntryDao,
			ECRFDao ecrfDao,
			ECRFStatusEntryDao ecrfStatusEntryDao,
			VisitDao visitDao)
			throws ServiceException {
		StringWriter result = new StringWriter();
		try {
			Map model = createMassMailTemplateModel(massMail, proband, beacon, token, now, messageParameters, trialTagValueDao, probandListEntryDao, probandListEntryTagValueDao,
					visitScheduleItemDao, inventoryBookingDao,
					probandTagValueDao,
					probandContactDetailValueDao,
					probandAddressDao,
					diagnosisDao,
					procedureDao,
					medicationDao,
					bankAccountDao,
					journalEntryDao,
					ecrfDao,
					ecrfStatusEntryDao,
					visitDao);
			velocityEngine.evaluate(new VelocityContext(model), result, massMail.getName(), massMail.getTextTemplate());
		} catch (Exception e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.MASS_MAIL_INVALID_TEXT_TEMPLATE, massMail.getTextTemplate(), e.getMessage());
		}
		return result.toString();
	}

	public static String getMassMailSubject(String format, Locales locale, String maleSalutation, String femaleSalutation, ProbandOutVO proband, TrialOutVO trial,
			Collection<ProbandListStatusTypeVO> probandListStates, Collection<ECRFStatusTypeVO> ecrfStates, String token) throws ServiceException {
		if (format != null) {
			Object[] args = new String[12];
			args[0] = CommonUtil.getGenderSpecificSalutation(proband, maleSalutation, femaleSalutation);
			if (proband != null) {
				args[1] = proband.getFirstName();
				args[2] = proband.getLastName();
			} else {
				args[1] = "";
				args[2] = "";
			}
			args[3] = CommonUtil.getProbandName(proband, true, false,
					L10nUtil.getString(MessageCodes.ENCRYPTED_PROBAND_NAME, DefaultMessages.ENCRYPTED_PROBAND_NAME),
					L10nUtil.getString(MessageCodes.NEW_BLINDED_PROBAND_NAME, DefaultMessages.NEW_BLINDED_PROBAND_NAME),
					L10nUtil.getString(MessageCodes.BLINDED_PROBAND_NAME, DefaultMessages.BLINDED_PROBAND_NAME));
			if (proband != null) {
				args[4] = CommonUtil.getGenderSpecificSalutation(proband.getPhysician(), maleSalutation, femaleSalutation);
				if (proband.getPhysician() != null) {
					args[5] = proband.getPhysician().getFirstName();
					args[6] = proband.getPhysician().getLastName();
				} else {
					args[5] = "";
					args[6] = "";
				}
				args[7] = CommonUtil.getStaffName(proband.getPhysician(), true, false);
			} else {
				args[4] = "";
				args[5] = "";
				args[6] = "";
				args[7] = "";
			}
			if (trial != null) {
				args[8] = trial.getName();
			} else {
				args[8] = "";
			}
			StringBuilder statusNames = new StringBuilder();
			if (probandListStates != null) {
				Iterator<ProbandListStatusTypeVO> it = probandListStates.iterator();
				while (it.hasNext()) {
					if (statusNames.length() > 0) {
						statusNames.append(", ");
					}
					statusNames.append(L10nUtil.getProbandListStatusTypeName(locale, it.next().getNameL10nKey()));
				}
			}
			args[9] = statusNames.toString();
			statusNames = new StringBuilder();
			if (ecrfStates != null) {
				Iterator<ECRFStatusTypeVO> it = ecrfStates.iterator();
				while (it.hasNext()) {
					if (statusNames.length() > 0) {
						statusNames.append(", ");
					}
					statusNames.append(L10nUtil.getEcrfStatusTypeName(locale, it.next().getNameL10nKey()));
				}
			}
			args[10] = statusNames.toString();
			args[11] = token != null ? token : "";
			try {
				return MessageFormat.format(format, args);
			} catch (Exception e) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.MASS_MAIL_INVALID_SUBJECT_FORMAT, format, e.getMessage());
			}
		}
		return "";
	}

	private static Iterator<KeyValueString> getMassMailTemplateModelKeyValueIterator(Class vo, boolean enumerateEntities, boolean excludeEncryptedFields) throws Exception {
		return KeyValueString
				.getKeyValuePairs(
						vo,
						Settings.getInt(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_VO_DEPTH, Bundle.SETTINGS, DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_VO_DEPTH),
						excludeEncryptedFields,
						null,
						enumerateEntities,
						Settings.getBoolean(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_REFERENCES, Bundle.SETTINGS,
								DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_REFERENCES),
						Settings.getBoolean(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_COLLECTIONS, Bundle.SETTINGS,
								DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_COLLECTIONS),
						Settings.getBoolean(SettingCodes.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_MAPS, Bundle.SETTINGS, DefaultSettings.MASS_MAIL_TEMPLATE_MODEL_ENUMERATE_MAPS),
						MassMailMessageTemplateParameters.TEMPLATE_MODEL_FIELD_NAME_ASSOCIATION_PATH_SEPARATOR,
						MassMailMessageTemplateParameters.TEMPLATE_MODEL_LOWER_CASE_FIELD_NAMES)
				.iterator();
	}

	public static Date getPasswordDate(Password password) {
		return DateCalc.getStartOfDay(password.getTimestamp());
	}

	public static Collection<PermissionProfileVO> getPermissionProfiles(PermissionProfileGroup profileGroup, Locales locale) {
		// in the order of PermissionProfileGrouping (the order of the permission tab), not of the enumeration, whose literals
		// of later modules (e.g. the site profiles) come last; profiles without a group (none) follow:
		LinkedHashSet<PermissionProfile> permissionProfiles = new LinkedHashSet<PermissionProfile>(PermissionProfileGrouping.getProfiles());
		permissionProfiles.addAll(Arrays.asList(PermissionProfile.values()));
		Collection<PermissionProfileVO> result = new ArrayList<PermissionProfileVO>(permissionProfiles.size());
		for (PermissionProfile permissionProfile : permissionProfiles) {
			PermissionProfileGroup group = PermissionProfileGrouping.getGroupFromPermissionProfile(permissionProfile);
			if (profileGroup == null || profileGroup.equals(group)) {
				result.add(L10nUtil.createPermissionProfileVO(locale, permissionProfile));
			}
		}
		return result;
	}

	public static boolean hasProbandAllDepartmentsAccount(Staff staff, UserPermissionProfileDao userPermissionProfileDao) {
		HashMap<Long, HashSet<PermissionProfileGroup>> inheritPermissionProfileGroupMap = new HashMap<Long, HashSet<PermissionProfileGroup>>();
		Iterator<User> accountsIt = staff.getAccounts().iterator();
		while (accountsIt.hasNext()) {
			Iterator<UserPermissionProfile> userPermissionProfilesIt = ServiceUtil.getInheritedUserPermissionProfiles(accountsIt.next(), PermissionProfileGroup.PROBAND,
					true, inheritPermissionProfileGroupMap, userPermissionProfileDao).iterator();
			while (userPermissionProfilesIt.hasNext()) {
				UserPermissionProfile permissionProfile = userPermissionProfilesIt.next();
				if (PermissionProfile.PROBAND_MASTER_ALL_DEPARTMENTS.equals(permissionProfile.getProfile())
						|| PermissionProfile.PROBAND_DETAIL_ALL_DEPARTMENTS.equals(permissionProfile.getProfile())
						|| PermissionProfile.PROBAND_VIEW_ALL_DEPARTMENTS.equals(permissionProfile.getProfile())) {
					return true;
				}
			}
		}
		return false;
	}

	public static boolean hasInheritedPermissionProfile(User user, PermissionProfileGroup profileGroup,
			UserPermissionProfileDao userPermissionProfileDao, PermissionProfile... profiles) {
		HashMap<Long, HashSet<PermissionProfileGroup>> inheritPermissionProfileGroupMap = new HashMap<Long, HashSet<PermissionProfileGroup>>();
		Iterator<UserPermissionProfile> userPermissionProfilesIt = ServiceUtil.getInheritedUserPermissionProfiles(CoreUtil.getUser(), profileGroup,
				true, inheritPermissionProfileGroupMap, userPermissionProfileDao).iterator();
		HashSet<PermissionProfile> profilesSet = new HashSet<PermissionProfile>(Arrays.asList(profiles));
		while (userPermissionProfilesIt.hasNext()) {
			if (profilesSet.contains(userPermissionProfilesIt.next().getProfile())) {
				return true;
			}
		}
		return false;
	}

	public static Collection<UserPermissionProfile> getInheritedUserPermissionProfiles(User user, PermissionProfileGroup profileGroup, Boolean active,
			HashMap<Long, HashSet<PermissionProfileGroup>> inheritPermissionProfileGroupMap, UserPermissionProfileDao userPermissionProfileDao) {
		if (isPermissionProfileGroupInherited(user, profileGroup, inheritPermissionProfileGroupMap)) {
			User parent = user.getParent();
			if (parent != null) {
				return getInheritedUserPermissionProfiles(parent, profileGroup, active, inheritPermissionProfileGroupMap, userPermissionProfileDao);
			}
		}
		return userPermissionProfileDao.findByUserProfileGroup(user.getId(), null, profileGroup, active);
	}

	private static boolean isPermissionProfileGroupInherited(User user, PermissionProfileGroup profileGroup,
			HashMap<Long, HashSet<PermissionProfileGroup>> inheritPermissionProfileGroupMap) {
		HashSet<PermissionProfileGroup> inheritedPermissionProfileGroupList;
		if (inheritPermissionProfileGroupMap.containsKey(user.getId())) {
			inheritedPermissionProfileGroupList = inheritPermissionProfileGroupMap.get(user.getId());
		} else {
			inheritedPermissionProfileGroupList = UserReflexionGraph.getInheritedPermissionProfileGroups(user.getInheritedPermissionProfileGroupList());
			inheritPermissionProfileGroupMap.put(user.getId(), inheritedPermissionProfileGroupList);
		}
		return inheritedPermissionProfileGroupList.contains(profileGroup);
	}

	public static Collection<ProbandListEntryTagValueJsonVO> getProbandListEntryTagJsonValues(Collection<Map> probandListEntryTagValues, boolean filterJsValues,
			ProbandListEntryTagValueDao probandListEntryTagValueDao, InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) throws Exception {
		ArrayList<ProbandListEntryTagValueJsonVO> result = new ArrayList<ProbandListEntryTagValueJsonVO>(probandListEntryTagValues.size());
		Iterator<Map> probandListEntryTagValuesIt = probandListEntryTagValues.iterator();
		while (probandListEntryTagValuesIt.hasNext()) {
			Map<String, Object> entities = probandListEntryTagValuesIt.next();
			ProbandListEntryTagValue listEntryTagValue = (ProbandListEntryTagValue) entities.get(PROBAND_LIST_ENTRY_TAG_VALUE_DAO_PROBAND_LIST_ENTRY_TAG_VALUE_ALIAS);
			if (listEntryTagValue != null) {
				if (!filterJsValues || !CommonUtil.isEmptyString(listEntryTagValue.getTag().getJsVariableName())) {
					result.add(probandListEntryTagValueDao.toProbandListEntryTagValueJsonVO(listEntryTagValue));
				}
			} else {
				ProbandListEntryTag listEntryTag = (ProbandListEntryTag) entities.get(PROBAND_LIST_ENTRY_TAG_VALUE_DAO_PROBAND_LIST_ENTRY_TAG_ALIAS);
				if (!filterJsValues || !CommonUtil.isEmptyString(listEntryTag.getJsVariableName())) {
					result.add(createPresetProbandListEntryTagJsonValue(listEntryTag, inputFieldSelectionSetValueDao));
				}
			}
		}
		return result;
	}

	/**
	 * The active public file of the trial with the given logical path and file name (eg. "/scripts/utils.js"),
	 * so that a field calculation can load a script without knowing the file ID.
	 */
	public static File getPublicTrialFile(Long trialId, String logicalPath, TrialDao trialDao, FileDao fileDao) throws ServiceException {
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		String path = CommonUtil.fixLogicalPathFolderName(logicalPath, false);
		int separatorIndex = path.lastIndexOf(CommonUtil.LOGICAL_PATH_SEPARATOR);
		String folder = path.substring(0, separatorIndex + 1);
		String fileName = path.substring(separatorIndex + 1);
		File result = null;
		if (fileName.length() > 0) {
			Iterator<File> filesIt = fileDao.findFiles(FileModule.TRIAL_DOCUMENT, trial.getId(), folder, false, null, true, true, null, null, null).iterator();
			while (filesIt.hasNext()) {
				File file = filesIt.next();
				if (fileName.equals(file.getFileName())) {
					if (result != null) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.PUBLIC_FILE_PATH_AMBIGUOUS, path, Long.toString(trial.getId()));
					}
					result = file;
				}
			}
		}
		if (result == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PUBLIC_FILE_PATH_NOT_FOUND, path, Long.toString(trial.getId()));
		}
		return result;
	}

	public static ProbandListEntryTagValuesOutVO getProbandListEntryTagValues(ProbandListEntryOutVO listEntryVO, boolean jsValues, boolean loadAllJsValues, boolean sort, PSFVO psf,
			ProbandListEntryTagDao probandListEntryTagDao, ProbandListEntryTagValueDao probandListEntryTagValueDao, InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao)
			throws Exception {
		return getProbandListEntryTagValues(listEntryVO, jsValues, loadAllJsValues, sort, null, psf, probandListEntryTagDao, probandListEntryTagValueDao,
				inputFieldSelectionSetValueDao);
	}

	public static ProbandListEntryTagValuesOutVO getProbandListEntryTagValues(ProbandListEntryOutVO listEntryVO, boolean jsValues, boolean loadAllJsValues, boolean sort,
			String fieldQuery, PSFVO psf,
			ProbandListEntryTagDao probandListEntryTagDao, ProbandListEntryTagValueDao probandListEntryTagValueDao, InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao)
			throws Exception {
		ProbandListEntryTagValuesOutVO result = new ProbandListEntryTagValuesOutVO();
		Collection<Map> tagValues = probandListEntryTagValueDao.findByListEntryJsField(listEntryVO.getId(), sort, null, fieldQuery, psf);
		result.setPageValues(getProbandListEntryTagValues(listEntryVO, tagValues, null,
				probandListEntryTagDao, probandListEntryTagValueDao));
		if (jsValues) {
			if (loadAllJsValues) {
				result.setJsValues(getProbandListEntryTagJsonValues(probandListEntryTagValueDao.findByListEntryJsField(listEntryVO.getId(), sort, true, null, null),
						false, probandListEntryTagValueDao, inputFieldSelectionSetValueDao));
			} else {
				result.setJsValues(getProbandListEntryTagJsonValues(tagValues,
						true, probandListEntryTagValueDao, inputFieldSelectionSetValueDao));
			}
		}
		return result;
	}

	public static Collection<ProbandListEntryTagValueOutVO> getProbandListEntryTagValues(ProbandListEntryOutVO probandListEntryVO, Collection<Map> probandListEntryTagValues,
			Locales locale, ProbandListEntryTagDao probandListEntryTagDao, ProbandListEntryTagValueDao probandListEntryTagValueDao) throws Exception {
		ArrayList<ProbandListEntryTagValueOutVO> result = new ArrayList<ProbandListEntryTagValueOutVO>(probandListEntryTagValues.size());
		Iterator<Map> probandListEntryTagValuesIt = probandListEntryTagValues.iterator();
		while (probandListEntryTagValuesIt.hasNext()) {
			Map<String, Object> entities = probandListEntryTagValuesIt.next();
			ProbandListEntryTagValue listEntryTagValue = (ProbandListEntryTagValue) entities.get(PROBAND_LIST_ENTRY_TAG_VALUE_DAO_PROBAND_LIST_ENTRY_TAG_VALUE_ALIAS);
			ProbandListEntryTagValueOutVO listEntryTagValueVO;
			if (listEntryTagValue != null) {
				listEntryTagValueVO = probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(listEntryTagValue);
			} else {
				ProbandListEntryTagOutVO listEntryTagVO = probandListEntryTagDao.toProbandListEntryTagOutVO((ProbandListEntryTag) entities
						.get(PROBAND_LIST_ENTRY_TAG_VALUE_DAO_PROBAND_LIST_ENTRY_TAG_ALIAS));
				listEntryTagValueVO = createPresetProbandListEntryTagOutValue(probandListEntryVO, listEntryTagVO, locale);
			}
			result.add(listEntryTagValueVO);
		}
		return result;
	}

	private static String getValidationErrorMsg(InputFieldOutVO inputField) {
		return MessageFormat.format(INPUT_FIELD_VALIDATION_ERROR_MESSAGE, CommonUtil.inputFieldOutVOToString(inputField), inputField.getValidationErrorMsg());
	}

	public static SignatureVO getVerifiedEcrfSignatureVO(Signature signature,
			SignatureDao signatureDao,
			ECRFFieldValueDao ecrfFieldValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) throws Exception {
		SignatureVO result = signatureDao.toSignatureVO(signature);
		StringBuilder comment = new StringBuilder();
		result.setVerificationTimestamp(new Date());
		EcrfSignature.verify(signature, comment, ecrfFieldValueDao, ecrfFieldStatusEntryDao).toSignatureVO(result);
		result.setVerified(true);
		result.setComment(comment.toString());
		result.setDescription(EntitySignature.getDescription(result));
		return result;
	}

	public static AuthorisationException initAuthorisationExceptionWithPosition(String errorCode, boolean logError, CriterionInstantVO criterion, Object... args)
			throws AuthorisationException {
		AuthorisationException exception = L10nUtil.initAuthorisationException(errorCode, args);
		if (criterion != null) {
			exception.setData(criterion.getPosition());
		}
		exception.setLogError(logError);
		return exception;
	}

	private static TreeMap<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO> initBankAccountMap() {
		return new TreeMap<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO>(new BankAccountOutVOComparator());
	}

	private static TreeMap<String, MoneyTransferByCostTypeSummaryDetailVO> initCostTypeMap(Collection<String> costTypes, boolean comments) {
		TreeMap<String, MoneyTransferByCostTypeSummaryDetailVO> map = new TreeMap<String, MoneyTransferByCostTypeSummaryDetailVO>(MONEY_TRANSFER_COST_TYPE_COMPARATOR);
		MoneyTransferByCostTypeSummaryDetailVO byCostTypeDetail;
		if (costTypes != null && costTypes.size() > 0) {
			Iterator<String> it = costTypes.iterator();
			while (it.hasNext()) {
				String costType = it.next();
				if (costType == null) {
					costType = "";
				}
				byCostTypeDetail = new MoneyTransferByCostTypeSummaryDetailVO();
				byCostTypeDetail.setTotal(0.0d);
				byCostTypeDetail.setCount(0l);
				byCostTypeDetail.setCostType(costType);
				byCostTypeDetail.setDecrypted(comments);
				map.put(costType, byCostTypeDetail);
			}
		} else {
			String costType = "";
			byCostTypeDetail = new MoneyTransferByCostTypeSummaryDetailVO();
			byCostTypeDetail.setTotal(0.0d);
			byCostTypeDetail.setCount(0l);
			byCostTypeDetail.setCostType(costType);
			byCostTypeDetail.setDecrypted(comments);
			map.put(costType, byCostTypeDetail);
		}
		return map;
	}

	private static LinkedHashMap<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO> initPaymentMethodMap() {
		PaymentMethod[] paymentMethods = PaymentMethod.values(); // same element order as SelectionSetService.handleGetPaymentMethods
		LinkedHashMap<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO> map = new LinkedHashMap<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO>(
				paymentMethods.length);
		MoneyTransferByPaymentMethodSummaryDetailVO byPaymentMethodDetail;
		for (int i = 0; i < paymentMethods.length; i++) {
			byPaymentMethodDetail = new MoneyTransferByPaymentMethodSummaryDetailVO();
			byPaymentMethodDetail.setTotal(0.0d);
			byPaymentMethodDetail.setCount(0l);
			byPaymentMethodDetail.setMethod(L10nUtil.createPaymentMethodVO(Locales.USER, paymentMethods[i]));
			map.put(paymentMethods[i], byPaymentMethodDetail);
		}
		return map;
	}

	public static void initSeriesEcrfFieldMaps(Collection<ECRFField> seriesEcrfFields, long probandListEntryId, long ecrfId, Long visitId, Long repeatIndex, HashMap<String, Long> maxSeriesIndexMap,
			HashMap<String, Long> fieldMaxPositionMap, HashMap<String, Long> fieldMinPositionMap, HashMap<String, Set<ECRFField>> seriesEcrfFieldMap,
			ECRFFieldValueDao ecrfFieldValueDao) {
		Iterator<ECRFField> it = seriesEcrfFields.iterator();
		while (it.hasNext()) {
			ECRFField seriesEcrfField = it.next();
			String section = seriesEcrfField.getSection();
			if (!maxSeriesIndexMap.containsKey(section)) {
				maxSeriesIndexMap.put(section, ecrfFieldValueDao.getMaxIndex(probandListEntryId, ecrfId, visitId, repeatIndex, section));
			}
			if (!fieldMaxPositionMap.containsKey(section)) {
				fieldMaxPositionMap.put(section, seriesEcrfField.getPosition());
			} else {
				if (seriesEcrfField.getPosition() > fieldMaxPositionMap.get(section)) {
					fieldMaxPositionMap.put(section, seriesEcrfField.getPosition());
				}
			}
			if (!fieldMinPositionMap.containsKey(section)) {
				fieldMinPositionMap.put(section, seriesEcrfField.getPosition());
			} else {
				if (seriesEcrfField.getPosition() < fieldMinPositionMap.get(section)) {
					fieldMinPositionMap.put(section, seriesEcrfField.getPosition());
				}
			}
			if (!seriesEcrfFieldMap.containsKey(section)) {
				seriesEcrfFieldMap.put(section, new LinkedHashSet<ECRFField>());
			}
			seriesEcrfFieldMap.get(section).add(seriesEcrfField);
		}
	}

	/**
	 * The value with the unit to store, see {@link InputFieldUnits#resolveUnitId}: a copy if the unit differs, the argument is not changed.
	 */
	public static InquiryValueInVO resolveInputFieldUnit(InquiryValueInVO value, InputField inputField, InputFieldValue originalValue) {
		Long unitId = InputFieldUnits.resolveUnitId(inputField, value.getUnitId(), value.getTextValue(), value.getLongValue(), value.getFloatValue(), originalValue);
		if (!Objects.equals(unitId, value.getUnitId())) {
			value = new InquiryValueInVO(value);
			value.setUnitId(unitId);
		}
		return value;
	}

	public final static boolean inquiryValueEquals(InquiryValueInVO modified, InputFieldValue original, boolean force) {
		return !force && INQUIRY_VALUE_EQUALS_ADAPTER.valueEquals(modified, original);
	}

	public static boolean isInputFieldType(ECRFFieldOutVO ecrfField, InputFieldType type) {
		if (ecrfField != null) {
			return isInputFieldType(ecrfField.getField(), type);
		}
		return false;
	}

	public static boolean isInputFieldType(InputField field, InputFieldType type) {
		if (field != null) {
			return field.getFieldType().equals(type);
		}
		return false;
	}

	public static boolean isInputFieldType(InputFieldOutVO field, InputFieldType type) {
		InputFieldTypeVO typeVO;
		if (field != null && (typeVO = field.getFieldType()) != null) {
			return typeVO.getType().equals(type);
		}
		return false;
	}

	public static boolean isInputFieldType(Inquiry inquiry, InputFieldType type) {
		if (inquiry != null) {
			return isInputFieldType(inquiry.getField(), type);
		}
		return false;
	}

	public static boolean isInputFieldType(InquiryOutVO inquiry, InputFieldType type) {
		if (inquiry != null) {
			return isInputFieldType(inquiry.getField(), type);
		}
		return false;
	}

	public static boolean isInputFieldType(ProbandListEntryTag tag, InputFieldType type) {
		if (tag != null) {
			return isInputFieldType(tag.getField(), type);
		}
		return false;
	}

	public static boolean isInputFieldType(ProbandListEntryTagOutVO tag, InputFieldType type) {
		if (tag != null) {
			return isInputFieldType(tag.getField(), type);
		}
		return false;
	}

	public static boolean isInputFieldTypeSelect(InputFieldType fieldType) {
		return isInputFieldTypeSelectOne(fieldType) || isInputFieldTypeSelectMany(fieldType) || isInputFieldTypeSelectMatrix(fieldType);
	}

	public static boolean isInputFieldTypeSelectMatrix(InputFieldType fieldType) {
		return InputFieldType.SELECT_MATRIX_ONE.equals(fieldType)
				|| InputFieldType.SELECT_MATRIX_MANY.equals(fieldType);
	}

	public static boolean isInputFieldTypeSelectionLimits(InputFieldType fieldType) {
		return isInputFieldTypeSelectManySketch(fieldType) || InputFieldType.SELECT_MATRIX_MANY.equals(fieldType);
	}

	public static boolean isInputFieldTypeSelectMany(InputFieldType fieldType) {
		return InputFieldType.SELECT_MANY_H.equals(fieldType)
				|| InputFieldType.SELECT_MANY_V.equals(fieldType);
	}

	public static boolean isInputFieldTypeSelectManySketch(InputFieldType fieldType) {
		return isInputFieldTypeSelectMany(fieldType) || InputFieldType.SKETCH.equals(fieldType);
	}

	public static boolean isInputFieldTypeSelectOne(InputFieldType fieldType) {
		return InputFieldType.SELECT_ONE_DROPDOWN.equals(fieldType)
				|| InputFieldType.SELECT_ONE_RADIO_H.equals(fieldType)
				|| InputFieldType.SELECT_ONE_RADIO_V.equals(fieldType);
	}

	public static boolean isLoadSelectionSet(InputFieldType fieldType) {
		return isInputFieldTypeSelectOne(fieldType) || isInputFieldTypeSelectManySketch(fieldType) || isInputFieldTypeSelectMatrix(fieldType);
	}

	public static boolean isMassMailRecipientPending(MassMailRecipient recipient) {
		if (recipient != null) {
			if (recipient.isSent() || recipient.isCancelled()) {
				return false;
			} else {
				Long processMassMailsMax = Settings.getLongNullable(SettingCodes.EMAIL_PROCESS_MASS_MAILS_MAX, Bundle.SETTINGS, DefaultSettings.EMAIL_PROCESS_MASS_MAILS_MAX);
				if (processMassMailsMax != null && recipient.getTimesProcessed() >= processMassMailsMax) {
					return false;
				}
				return true;
			}
		}
		return false;
	}

	public static Collection<CvPositionPDFVO> loadCvPositions(Long staffId, Long sectionId, CvPositionDao cvPositionDao, CourseParticipationStatusEntryDao courseParticipationDao)
			throws Exception {
		Collection cvPositions = cvPositionDao.findByStaffSection(staffId, sectionId, true, null);
		Collection courseParticipations = courseParticipationDao.findByStaffCvSection(staffId, sectionId, true,
				Settings.getBoolean(CVPDFSettingCodes.PASSED_COURSES_ONLY, Bundle.CV_PDF,
						CVPDFDefaultSettings.PASSED_COURSES_ONLY) ? true : null,
				true, null);
		cvPositionDao.toCvPositionPDFVOCollection(cvPositions);
		courseParticipationDao.toCvPositionPDFVOCollection(courseParticipations);
		ArrayList<CvPositionPDFVO> result = new ArrayList<CvPositionPDFVO>(cvPositions.size() + courseParticipations.size());
		result.addAll(cvPositions);
		result.addAll(courseParticipations);
		Collections.sort(result, new CvPositionPDFVOComparator());
		return result;
	}

	private static Collection<CourseParticipationStatusEntryOutVO> loadTrainingRecordParticipations(ArrayList<CourseParticipationStatusEntryFileVO> certificateFiles, Long staffId,
			Set<Long> trialIds, Long sectionId,
			CourseParticipationStatusEntryDao courseParticipationDao, StaffDao staffDao)
			throws Exception {
		Collection courseParticipations = courseParticipationDao.findByStaffTrialsTrainingRecordSection(staffId, trialIds, sectionId, true,
				Settings.getBoolean(TrainingRecordPDFSettingCodes.PASSED_COURSES_ONLY, Bundle.TRAINING_RECORD_PDF,
						TrainingRecordPDFDefaultSettings.PASSED_COURSES_ONLY) ? true : null,
				true, null);
		courseParticipationDao.toCourseParticipationStatusEntryOutVOCollection(courseParticipations);
		ArrayList<CourseParticipationStatusEntryOutVO> result = new ArrayList<CourseParticipationStatusEntryOutVO>(courseParticipations.size());
		Iterator it = courseParticipations.iterator();
		while (it.hasNext()) {
			CourseParticipationStatusEntryOutVO participationVO = ((CourseParticipationStatusEntryOutVO) it.next());
			if (participationVO.getCourse().getInstitution() != null) {
				participationVO.getCourse().setInstitution(staffDao.toStaffOutVO(staffDao.load(participationVO.getCourse().getInstitution().getId()),
						Settings.getInt(TrainingRecordPDFSettingCodes.GRAPH_MAX_STAFF_INSTANCES, Bundle.TRAINING_RECORD_PDF,
								TrainingRecordPDFDefaultSettings.GRAPH_MAX_STAFF_INSTANCES)));
			}
			if (certificateFiles != null && participationVO.getHasFile()) {
				certificateFiles.add(courseParticipationDao.toCourseParticipationStatusEntryFileVO(courseParticipationDao.load(participationVO.getId())));
			}
			result.add(participationVO);
		}
		Collections.sort(result, new CourseParticipationStatusEntryOutVOComparator());
		return result;
	}

	public static JournalEntry logSystemMessage(InputField inputField, InputFieldOutVO inputFieldVO, Timestamp now, User modified, String systemMessageCode, Object result,
			Object original, JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(inputField, now, modified, systemMessageCode, new Object[] { CommonUtil.inputFieldOutVOToString(inputFieldVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.INPUT_FIELD_JOURNAL, null)) });
	}

	private static JournalEntry logSystemMessage(Inventory inventory, ProbandOutVO probandVO, Timestamp now, User modified, String systemMessageCode, Object result,
			Object original, JournalEntryDao journalEntryDao) throws Exception {
		// we don't print proband name etc...
		boolean journalEncrypted = CommonUtil.getUseJournalEncryption(JournalModule.INVENTORY_JOURNAL, null);
		return journalEntryDao.addSystemMessage(inventory, now, modified, systemMessageCode, journalEncrypted ? new Object[] { CommonUtil.probandOutVOToString(probandVO) }
				: new Object[] { Long.toString(probandVO.getId()) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !journalEncrypted) });
	}

	/**
	 * A new department with a random department key, encrypted with the department password. The department key never
	 * changes; a new department password only encrypts it again. modifiedUser is null if no user exists yet (installation).
	 */
	/**
	 * Checks the syntax of a new or renamed department name key: it is a .properties key, the suffix of department
	 * specific settings (e.g. template_file_name_<key>) and the file name of the department password secret
	 * (departments/<key>, see SecretStore), so letters, digits, _ . - only, not starting with . or -.
	 */
	public static void checkDepartmentNameL10nKey(String nameL10nKey) throws ServiceException {
		if (nameL10nKey == null || !DEPARTMENT_NAME_L10N_KEY_REGEXP.matcher(nameL10nKey).matches()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.DEPARTMENT_NAME_L10N_KEY_INVALID, nameL10nKey);
		}
	}

	public static Department createDepartment(String nameL10nKey, boolean visible, String plainDepartmentPassword, Timestamp now, User modifiedUser,
			DepartmentDao departmentDao) throws Exception {
		checkDepartmentNameL10nKey(nameL10nKey);
		Department department = Department.Factory.newInstance();
		department.setNameL10nKey(nameL10nKey);
		department.setVisible(visible);
		CryptoUtil.encryptDepartmentKey(department, CryptoUtil.createRandomKey().getEncoded(), plainDepartmentPassword);
		CoreUtil.modifyVersion(department, now, modifiedUser);
		return departmentDao.create(department);
	}

	/**
	 * A new department password: encrypts the department key again (the key itself stays, so all encrypted data stays
	 * readable) and the department password stored for each user of the department. The department must be locked by the
	 * caller, before its users, so concurrent changes cannot both pass the old password check.
	 */
	public static void changeDepartmentPassword(Department department, String plainNewDepartmentPassword, String plainOldDepartmentPassword, Timestamp now,
			User modifiedUser, DepartmentDao departmentDao, UserDao userDao, KeyPairDao keyPairDao, PasswordDao passwordDao, JournalEntryDao journalEntryDao)
			throws Exception {
		PasswordPolicy.DEPARTMENT.checkStrength(plainNewDepartmentPassword);
		if (!CryptoUtil.checkDepartmentPassword(department, plainOldDepartmentPassword)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.OLD_DEPARTMENT_PASSWORD_WRONG);
		}
		// before the department gets the salt of its new password:
		DepartmentPasswordKey oldDepartmentPasswordKey = CryptoUtil.getDepartmentPasswordKey(department, plainOldDepartmentPassword);
		DepartmentPasswordKey newDepartmentPasswordKey = CryptoUtil.encryptDepartmentKey(department,
				CryptoUtil.decryptDepartmentKey(department, oldDepartmentPasswordKey), plainNewDepartmentPassword);
		departmentDao.update(department);
		DerivedKeyCache.removeDepartment(department.getId());
		Iterator<User> usersIt = department.getUsers().iterator();
		while (usersIt.hasNext()) {
			User user = usersIt.next();
			userDao.lock(user, LockMode.PESSIMISTIC_WRITE);
			updateUserDepartmentPassword(user, newDepartmentPasswordKey, oldDepartmentPasswordKey, keyPairDao, passwordDao);
			logSystemMessage(user, userDao.toUserOutVO(user), now, modifiedUser, SystemMessageCodes.DEPARTMENT_PASSWORD_CHANGED, null, null, journalEntryDao);
		}
	}

	public static JournalEntry logSystemMessage(Department department, DepartmentOutVO departmentVO, Timestamp now, User modified, String systemMessageCode,
			Object result, Object original, JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(department, now, modified, systemMessageCode, new Object[] { CommonUtil.departmentOutVOToString(departmentVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.DEPARTMENT_JOURNAL, null)) });
	}

	public static JournalEntry logSystemMessage(MassMail massMail, MassMailOutVO massMailVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(massMail, now, modified, systemMessageCode, new Object[] { CommonUtil.massMailOutVOToString(massMailVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.MASS_MAIL_JOURNAL, null)) });
	}

	public static JournalEntry logSystemMessage(MassMail massMail, ProbandOutVO probandVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		// we don't print proband name etc...
		boolean journalEncrypted = CommonUtil.getUseJournalEncryption(JournalModule.MASS_MAIL_JOURNAL, null);
		return journalEntryDao.addSystemMessage(massMail, now, modified, systemMessageCode, journalEncrypted ? new Object[] { CommonUtil.probandOutVOToString(probandVO) }
				: new Object[] { Long.toString(probandVO.getId()) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !journalEncrypted) });
	}

	public static JournalEntry logSystemMessage(Proband proband, MassMailOutVO massMailVO, Timestamp now, User user, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(proband, now, user, systemMessageCode, new Object[] { CommonUtil.massMailOutVOToString(massMailVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.PROBAND_JOURNAL, null)) });
	}

	public static JournalEntry logSystemMessage(Proband proband, ProbandOutVO probandVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		boolean journalEncrypted = CommonUtil.getUseJournalEncryption(JournalModule.PROBAND_JOURNAL, null);
		return journalEntryDao.addSystemMessage(proband, now, modified, systemMessageCode, journalEncrypted ? new Object[] { CommonUtil.probandOutVOToString(probandVO) }
				: new Object[] { Long.toString(probandVO.getId()) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !journalEncrypted) });
	}

	public static JournalEntry logSystemMessage(Criteria criteria, CriteriaOutVO criteriaVO, Timestamp now, User modified, String systemMessageCode, Object result,
			Object original, JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(criteria, now, modified, systemMessageCode, new Object[] { CommonUtil.criteriaOutVOToString(criteriaVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.CRITERIA_JOURNAL, null)) });
	}

	public static JournalEntry logSystemMessage(Proband proband, TrialOutVO trialVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(proband, now, modified, systemMessageCode, new Object[] { CommonUtil.trialOutVOToString(trialVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.PROBAND_JOURNAL, null)) });
	}

	public static JournalEntry logSystemMessage(Staff staff, ProbandOutVO probandVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		boolean journalEncrypted = CommonUtil.getUseJournalEncryption(JournalModule.STAFF_JOURNAL, null);
		return journalEntryDao.addSystemMessage(staff, now, modified, systemMessageCode, journalEncrypted ? new Object[] { CommonUtil.probandOutVOToString(probandVO) }
				: new Object[] { Long.toString(probandVO.getId()) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !journalEncrypted) });
	}

	public static JournalEntry logSystemMessage(Staff staff, TrialOutVO trialVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(staff, now, modified, systemMessageCode, new Object[] { CommonUtil.trialOutVOToString(trialVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.STAFF_JOURNAL, null)) });
	}

	public static JournalEntry logSystemMessage(Trial trial, ProbandOutVO probandVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		// we don't print proband name etc...
		boolean journalEncrypted = CommonUtil.getUseJournalEncryption(JournalModule.TRIAL_JOURNAL, null);
		return journalEntryDao.addSystemMessage(trial, now, modified, systemMessageCode, journalEncrypted ? new Object[] { CommonUtil.probandOutVOToString(probandVO) }
				: new Object[] { Long.toString(probandVO.getId()) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !journalEncrypted) });
	}

	public static JournalEntry logSystemMessage(Trial trial, StaffOutVO staffVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(trial, now, modified, systemMessageCode, new Object[] { CommonUtil.staffOutVOToString(staffVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.TRIAL_JOURNAL, null)) });
	}

	public static JournalEntry logSystemMessage(Trial trial, TrialOutVO trialVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(trial, now, modified, systemMessageCode, new Object[] { CommonUtil.trialOutVOToString(trialVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.TRIAL_JOURNAL, null)) });
	}

	private static JournalEntry logSystemMessage(User user, ProbandOutVO probandVO, Timestamp now, User modified, String systemMessageCode, ProbandOutVO result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		if (user == null) {
			return null;
		}
		// we don't print proband name etc...
		boolean journalEncrypted = CommonUtil.getUseJournalEncryption(JournalModule.USER_JOURNAL, null);
		return journalEntryDao.addSystemMessage(user, now, modified, systemMessageCode, journalEncrypted ? new Object[] { CommonUtil.probandOutVOToString(probandVO) }
				: new Object[] { Long.toString(probandVO.getId()) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !journalEncrypted) });
	}

	public static JournalEntry logSystemMessage(User user, UserOutVO userVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return logSystemMessage(user, userVO, now, modified, systemMessageCode, result, original, null, journalEntryDao);
	}

	public static JournalEntry logSystemMessage(User user, UserOutVO userVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			String otp, JournalEntryDao journalEntryDao) throws Exception {
		if (user == null) {
			return null;
		}
		String otpDetail = "";
		if (!CommonUtil.isEmptyString(otp)) {
			otpDetail = L10nUtil.getSystemMessageTitle(Locales.JOURNAL, "logon_otp_detail", new Object[] { otp });
		}
		return journalEntryDao.addSystemMessage(user, now, modified, systemMessageCode,
				new Object[] { CommonUtil.userOutVOToString(userVO), otpDetail },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.USER_JOURNAL, null)) });
	}

	public static JournalEntry logTrustedDeviceAdded(User user, PasswordOutVO passwordVO, TrustedDevice device, Timestamp now, JournalEntryDao journalEntryDao)
			throws Exception {
		return journalEntryDao.addSystemMessage(user, now, user, SystemMessageCodes.TRUSTED_DEVICE_ADDED,
				new Object[] { CommonUtil.userOutVOToString(passwordVO.getInheritedUser()), device.getCreatedHost(), device.getUserAgent() },
				new Object[] { CoreUtil.getSystemMessageCommentContent(passwordVO, null, !CommonUtil.getUseJournalEncryption(JournalModule.USER_JOURNAL, null)) });
	}

	public static JournalEntry logTrustedDeviceRemoved(User user, PasswordOutVO passwordVO, TrustedDevice device, Timestamp now, User modified, JournalEntryDao journalEntryDao)
			throws Exception {
		return journalEntryDao.addSystemMessage(user, now, modified, SystemMessageCodes.TRUSTED_DEVICE_REMOVED,
				new Object[] { CommonUtil.userOutVOToString(passwordVO.getInheritedUser()), device.getCreatedHost(), device.getUserAgent() },
				new Object[] { CoreUtil.getSystemMessageCommentContent(passwordVO, null, !CommonUtil.getUseJournalEncryption(JournalModule.USER_JOURNAL, null)) });
	}

	/**
	 * @param comment which key pairs: ids and fingerprints, nothing secret
	 */
	public static JournalEntry logKeyPairMessage(User user, PasswordOutVO passwordVO, String systemMessageCode, String comment, Timestamp now, User modified,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(user, now, modified, systemMessageCode, new Object[] { CommonUtil.userOutVOToString(passwordVO.getInheritedUser()) },
				new Object[] { comment });
	}

	public static JournalEntry logAuthTokenAdded(User user, PasswordOutVO passwordVO, String description, Timestamp now, JournalEntryDao journalEntryDao)
			throws Exception {
		return journalEntryDao.addSystemMessage(user, now, user, SystemMessageCodes.AUTH_TOKEN_ADDED,
				new Object[] { CommonUtil.userOutVOToString(passwordVO.getInheritedUser()), description },
				new Object[] { CoreUtil.getSystemMessageCommentContent(passwordVO, null, !CommonUtil.getUseJournalEncryption(JournalModule.USER_JOURNAL, null)) });
	}

	public static JournalEntry logAuthTokenRemoved(User user, PasswordOutVO passwordVO, String description, Timestamp now, User modified, JournalEntryDao journalEntryDao)
			throws Exception {
		return journalEntryDao.addSystemMessage(user, now, modified, SystemMessageCodes.AUTH_TOKEN_REMOVED,
				new Object[] { CommonUtil.userOutVOToString(passwordVO.getInheritedUser()), description },
				new Object[] { CoreUtil.getSystemMessageCommentContent(passwordVO, null, !CommonUtil.getUseJournalEncryption(JournalModule.USER_JOURNAL, null)) });
	}

	public static void notifyParticipationStatusUpdated(CourseParticipationStatusType oldStatus, CourseParticipationStatusEntry courseParticipation, boolean toLecturers, Date now,
			NotificationDao notificationDao) throws Exception {
		CourseParticipationStatusType newState = courseParticipation.getStatus();
		if (oldStatus == null || !oldStatus.equals(newState)) {
			if (newState.isNotify()) {
				notificationDao.addNotification(courseParticipation, false, toLecturers, now, null);
			}
		}
	}

	public static void populateBookingDurationSummary(boolean inventoryBreakDown, InventoryBookingDurationSummaryVO summary, InventoryBookingDao inventoryBookingDao,
			InventoryStatusEntryDao inventoryStatusEntryDao)
			throws Exception {
		ArrayList<InventoryBookingDurationSummaryDetailVO> assigned = new ArrayList<InventoryBookingDurationSummaryDetailVO>();
		InventoryBookingDurationSummaryDetailVO notAssigned = new InventoryBookingDurationSummaryDetailVO();
		HashMap<Long, InventoryBookingDurationSummaryDetailVO> durationSummaryDetailsMap = new HashMap<Long, InventoryBookingDurationSummaryDetailVO>();
		HashMap<Long, InventoryBookingDurationSummaryDetailVO> courseDurationSummaryDetailsMap = new HashMap<Long, InventoryBookingDurationSummaryDetailVO>();
		HashMap<Long, InventoryBookingDurationSummaryDetailVO> trialDurationSummaryDetailsMap = new HashMap<Long, InventoryBookingDurationSummaryDetailVO>();
		HashMap<Long, InventoryBookingDurationSummaryDetailVO> probandDurationSummaryDetailsMap = new HashMap<Long, InventoryBookingDurationSummaryDetailVO>();
		summary.setIntervalDuration((new DateInterval(summary.getStart(), summary.getStop())).getDuration());
		InventoryOutVO inventory;
		TrialOutVO trial;
		CourseOutVO course;
		ProbandOutVO proband;
		Iterator<InventoryBooking> it = null;
		boolean showDurationAndLoad = false;
		if (inventoryBreakDown) {
			if ((course = summary.getCourse()) != null) {
				it = inventoryBookingDao.findByCourseCalendarInterval(course.getId(), summary.getCalendar(), CommonUtil.dateToTimestamp(summary.getStart()),
						CommonUtil.dateToTimestamp(summary.getStop()), null).iterator();
			}
			if ((proband = summary.getProband()) != null) {
				it = inventoryBookingDao.findByProbandCalendarInterval(proband.getId(), summary.getCalendar(), CommonUtil.dateToTimestamp(summary.getStart()),
						CommonUtil.dateToTimestamp(summary.getStop()), null).iterator();
			} else if ((trial = summary.getTrial()) != null) {
				it = inventoryBookingDao.findByTrialCalendarInterval(trial.getId(), summary.getCalendar(), CommonUtil.dateToTimestamp(summary.getStart()),
						CommonUtil.dateToTimestamp(summary.getStop()), null).iterator();
			} else {
				it = inventoryBookingDao.findByInventoryCalendarInterval(null, summary.getCalendar(), CommonUtil.dateToTimestamp(summary.getStart()),
						CommonUtil.dateToTimestamp(summary.getStop())).iterator();
				showDurationAndLoad = CommonUtil.isEmptyString(summary.getCalendar());
			}
			summary.setInventory(null);
		} else {
			inventory = summary.getInventory();
			it = inventoryBookingDao.findByInventoryCalendarInterval(inventory == null ? null : inventory.getId(), summary.getCalendar(),
					CommonUtil.dateToTimestamp(summary.getStart()), CommonUtil.dateToTimestamp(summary.getStop())).iterator();
			summary.setCourse(null);
			summary.setTrial(null);
			summary.setProband(null);
			showDurationAndLoad = CommonUtil.isEmptyString(summary.getCalendar());
		}
		boolean fullBookings = Settings.getBoolean(SettingCodes.BOOKING_SUMMARY_FULL_BOOKINGS, Bundle.SETTINGS, DefaultSettings.BOOKING_SUMMARY_FULL_BOOKINGS);
		boolean fullUnavailabilities = Settings.getBoolean(SettingCodes.BOOKING_SUMMARY_FULL_UNAVAILABILITIES, Bundle.SETTINGS,
				DefaultSettings.BOOKING_SUMMARY_FULL_UNAVAILABILITIES);
		boolean mergeOverlapping = Settings.getBoolean(SettingCodes.BOOKING_SUMMARY_MERGE_OVERLAPPING, Bundle.SETTINGS, DefaultSettings.BOOKING_SUMMARY_MERGE_OVERLAPPING);
		summary.setBookingCount(0);
		if (!mergeOverlapping) {
			summary.setTotalDuration(0l);
		}
		summary.setInventoryStatusEntryCount(0);
		summary.setInventoryStatusEntryDuration(0);
		InventoryBookingOutVO booking;
		HashMap<Long, ArrayList<DateInterval>> inventoryIntervalsMap = new HashMap<Long, ArrayList<DateInterval>>();
		while (it.hasNext()) {
			booking = inventoryBookingDao.toInventoryBookingOutVO(it.next());
			if (inventoryBreakDown) {
				inventory = booking.getInventory();
				updateBookingSummaryDetail(inventory.getId(), durationSummaryDetailsMap, assigned, inventory, null, null, null, booking, summary, fullBookings,
						fullUnavailabilities, mergeOverlapping, inventoryStatusEntryDao);
			} else {
				course = booking.getCourse();
				boolean isAssigned = updateBookingSummaryDetail(course == null ? null : course.getId(), courseDurationSummaryDetailsMap, assigned, null, course, null, null,
						booking, summary, fullBookings, fullUnavailabilities, mergeOverlapping, inventoryStatusEntryDao);
				proband = booking.getProband();
				isAssigned = isAssigned
						| updateBookingSummaryDetail(proband == null ? null : proband.getId(), probandDurationSummaryDetailsMap, assigned, null, null, proband, null, booking,
								summary, fullBookings, fullUnavailabilities, mergeOverlapping, inventoryStatusEntryDao);
				trial = booking.getTrial();
				isAssigned = isAssigned
						| updateBookingSummaryDetail(trial == null ? null : trial.getId(), trialDurationSummaryDetailsMap, assigned, null, null, null, trial, booking, summary,
								fullBookings, fullUnavailabilities, mergeOverlapping, inventoryStatusEntryDao);
				if (!isAssigned) {
					notAssigned.setBookingCount(notAssigned.getBookingCount() + 1);
					if (!mergeOverlapping) {
						durationSummaryDetailsMap.put(booking.getInventory().getId(), null);
						notAssigned.setTotalDuration(notAssigned.getTotalDuration() + booking.getTotalDuration());
						if (summary.getIntervalDuration() > 0.0f) {
							int inventoryCount = durationSummaryDetailsMap.keySet().size();
							if (inventoryCount > 0) {
								notAssigned.setLoad(((float) notAssigned.getTotalDuration()) / ((float) (summary.getIntervalDuration() * inventoryCount)));
							}
						}
					}
				}
			}
			summary.setBookingCount(summary.getBookingCount() + 1);
			if (mergeOverlapping) {
				if (showDurationAndLoad) {
					ArrayList<DateInterval> intervals;
					if (inventoryIntervalsMap.containsKey(booking.getInventory().getId())) {
						intervals = inventoryIntervalsMap.get(booking.getInventory().getId());
					} else {
						intervals = new ArrayList<DateInterval>();
						inventoryIntervalsMap.put(booking.getInventory().getId(), intervals);
					}
					if (!fullBookings) {
						Date start = booking.getStart();
						Date stop = booking.getStop();
						if (summary.getStart() != null && booking.getStart().before(summary.getStart())) {
							start = summary.getStart();
						}
						if (summary.getStop() != null && booking.getStop().after(summary.getStop())) {
							stop = summary.getStop();
						}
						intervals.add(new DateInterval(start, stop));
					} else {
						intervals.add(new DateInterval(booking.getStart(), booking.getStop()));
					}
				}
			} else {
				summary.setTotalDuration(summary.getTotalDuration() + booking.getTotalDuration());
			}
		}
		if (mergeOverlapping) {
			if (showDurationAndLoad) {
				long totalDuration = 0l;
				int inventoryCount = 0;
				Iterator<Entry<Long, ArrayList<DateInterval>>> inventoryIntervalsIt = inventoryIntervalsMap.entrySet().iterator();
				while (inventoryIntervalsIt.hasNext()) {
					Entry<Long, ArrayList<DateInterval>> inventoryIntervals = inventoryIntervalsIt.next();
					Long inventoryId = inventoryIntervals.getKey();
					long duration = 0l;
					Iterator<DateInterval> intervalsIt = DateInterval.mergeIntervals(inventoryIntervals.getValue()).iterator();
					while (intervalsIt.hasNext()) {
						duration += intervalsIt.next().getDuration();
					}
					InventoryBookingDurationSummaryDetailVO durationSummaryDetail = durationSummaryDetailsMap.get(inventoryId);
					if (durationSummaryDetail != null) {
						durationSummaryDetail.setTotalDuration(duration);
						if (summary.getIntervalDuration() > 0.0f) {
							durationSummaryDetail.setLoad(((float) durationSummaryDetail.getTotalDuration()) / ((float) summary.getIntervalDuration()));
						}
					}
					totalDuration += duration;
					inventoryCount++;
				}
				summary.setTotalDuration(totalDuration);
				if (summary.getIntervalDuration() > 0.0f && inventoryCount > 0) {
					summary.setLoad(((float) summary.getTotalDuration()) / ((float) (summary.getIntervalDuration() * inventoryCount)));
				}
			}
		} else {
			if (summary.getIntervalDuration() > 0.0f) {
				int inventoryCount = inventoryBreakDown ? durationSummaryDetailsMap.keySet().size() : 1;
				if (inventoryCount > 0) {
					summary.setLoad(((float) summary.getTotalDuration()) / ((float) (summary.getIntervalDuration() * inventoryCount)));
				}
			}
		}
		summary.setAssigneds(assigned);
		summary.setNotAssigned(notAssigned);
	}

	public static void populateEcrfFieldStatusEntryCount(Collection<ECRFFieldStatusQueueCountVO> counts, Long listEntryId,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) {
		if (counts != null) {
			counts.clear();
			if (listEntryId != null) {
				ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
				for (int i = 0; i < queues.length; i++) {
					ECRFFieldStatusQueueCountVO count = new ECRFFieldStatusQueueCountVO();
					count.setQueue(queues[i]);
					count.setTotal(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, false, null, null, null, null));
					count.setInitial(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, true, true, null, null, false));
					count.setUpdated(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, true, null, true, null, null));
					count.setProposed(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, true, null, null, true, null));
					count.setResolved(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, true, null, null, null, true));
					count.setUnresolved(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, true, null, null, null, false));
					counts.add(count);
				}
			}
		}
	}

	private static void populateEcrfFieldStatusEntryCount(Collection<ECRFFieldStatusQueueCountVO> counts, Long listEntryId, Long ecrfId, Long visitId, Long repeatIndex,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) {
		if (counts != null) {
			counts.clear();
			if (listEntryId != null && ecrfId != null) {
				ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
				for (int i = 0; i < queues.length; i++) {
					ECRFFieldStatusQueueCountVO count = new ECRFFieldStatusQueueCountVO();
					count.setQueue(queues[i]);
					count.setTotal(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, false, null, null, null, null));
					count.setInitial(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, true, true, null, null, false));
					count.setUpdated(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, true, null, true, null, null));
					count.setProposed(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, true, null, null, true, null));
					count.setResolved(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, true, null, null, null, true));
					count.setUnresolved(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, true, null, null, null, false));
					counts.add(count);
				}
			}
		}
	}

	public static void populateEcrfFieldStatusEntryCount(Collection<ECRFFieldStatusQueueCountVO> counts, Long listEntryId, Long visitId, Long repeatIndex, Long ecrfFieldId, Long index,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) {
		if (counts != null) {
			counts.clear();
			if (listEntryId != null && ecrfFieldId != null) {
				ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
				for (int i = 0; i < queues.length; i++) {
					ECRFFieldStatusQueueCountVO count = new ECRFFieldStatusQueueCountVO();
					count.setQueue(queues[i]);
					count.setTotal(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, visitId, repeatIndex, ecrfFieldId, index, false, null, null, null, null));
					count.setInitial(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, visitId, repeatIndex, ecrfFieldId, index, true, true, null, null, false));
					count.setUpdated(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, visitId, repeatIndex, ecrfFieldId, index, true, null, true, null, null));
					count.setProposed(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, visitId, repeatIndex, ecrfFieldId, index, true, null, null, true, null));
					count.setResolved(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, visitId, repeatIndex, ecrfFieldId, index, true, null, null, null, true));
					count.setUnresolved(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, visitId, repeatIndex, ecrfFieldId, index, true, null, null, null, false));
					counts.add(count);
				}
			}
		}
	}

	private static void populateEcrfFieldStatusEntryCount(Collection<ECRFFieldStatusQueueCountVO> counts, Long listEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) {
		if (counts != null) {
			counts.clear();
			if (listEntryId != null && ecrfId != null) {
				ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
				for (int i = 0; i < queues.length; i++) {
					ECRFFieldStatusQueueCountVO count = new ECRFFieldStatusQueueCountVO();
					count.setQueue(queues[i]);
					count.setTotal(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, section, false, null, null, null, null));
					count.setInitial(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, section, true, true, null, null, false));
					count.setUpdated(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, section, true, null, true, null, null));
					count.setProposed(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, section, true, null, null, true, null));
					count.setResolved(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, section, true, null, null, null, true));
					count.setUnresolved(ecrfFieldStatusEntryDao.getCount(queues[i], listEntryId, ecrfId, visitId, repeatIndex, section, true, null, null, null, false));
					counts.add(count);
				}
			}
		}
	}

	public static void populateEcrfPDFVOMaps(
			ProbandListEntryOutVO listEntryVO,
			ECRFOutVO ecrfVO,
			VisitOutVO visitVO,
			Long repeatIndex,
			boolean blank,
			Collection<ECRFFieldValueOutVO> ecrfValues,
			LinkedHashSet<ProbandListEntryOutVO> listEntryVOs,
			TreeSet<ECRFOutVO> ecrfVOs,
			TreeSet<VisitOutVO> visitVOs,
			HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>> valueVOMap,
			HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>>> logVOMap,
			HashMap<Long, Collection<ProbandListEntryTagValueOutVO>> listEntryTagValuesVOMap,
			HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>>> statusEntryVOMap,
			HashMap<Long, SignatureVO> signatureVOMap,
			HashMap<Long, InputFieldImageVO> inputFieldImageVOMap,
			InputFieldDao inputFieldDao,
			ECRFFieldValueDao ecrfFieldValueDao,
			ECRFStatusEntryDao ecrfStatusEntryDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao,
			ProbandListEntryTagDao probandListEntryTagDao,
			ProbandListEntryTagValueDao probandListEntryTagValueDao,
			SignatureDao signatureDao) throws Exception {
		if (ecrfValues.size() > 0) {
			boolean auditTrail = Settings.getBoolean(EcrfPDFSettingCodes.AUDIT_TRAIL, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.AUDIT_TRAIL);
			ECRFFieldStatusQueue[] queues = Settings.getEcrfFieldStatusQueueList(EcrfPDFSettingCodes.ECRF_FIELD_STATUS_QUEUES, Bundle.ECRF_PDF,
					EcrfPDFDefaultSettings.ECRF_FIELD_STATUS_QUEUES).toArray(new ECRFFieldStatusQueue[0]);
			boolean showProbandListEntryTags = Settings.getBoolean(EcrfPDFSettingCodes.SHOW_PROBAND_LIST_ENTRY_TAGS, Bundle.ECRF_PDF,
					EcrfPDFDefaultSettings.SHOW_PROBAND_LIST_ENTRY_TAGS);
			boolean showAllProbandListEntryTags = Settings.getBoolean(EcrfPDFSettingCodes.SHOW_ALL_PROBAND_LIST_ENTRY_TAGS, Bundle.ECRF_PDF,
					EcrfPDFDefaultSettings.SHOW_ALL_PROBAND_LIST_ENTRY_TAGS);
			Long visitId = visitVO != null ? visitVO.getId() : null;
			visitVOs.add(visitVO);
			listEntryVOs.add(listEntryVO);
			if (!listEntryTagValuesVOMap.containsKey(listEntryVO.getId())) {
				Collection listEntryTags = showProbandListEntryTags ? probandListEntryTagDao.findByTrialExcelEcrfStratificationProbandSorted(listEntryVO.getTrial().getId(),
						null, showAllProbandListEntryTags
								? null
								: true,
						null, null) : new ArrayList();
				Collection<ProbandListEntryTagValueOutVO> listEntryTagValueVOs = new ArrayList<ProbandListEntryTagValueOutVO>(listEntryTags.size());
				listEntryTagValuesVOMap.put(listEntryVO.getId(), listEntryTagValueVOs);
				Iterator listEntryTagsIt = listEntryTags.iterator();
				while (listEntryTagsIt.hasNext()) {
					ProbandListEntryTag listEntryTag = (ProbandListEntryTag) listEntryTagsIt.next();
					Iterator<ProbandListEntryTagValue> listEntryTagValueIt = probandListEntryTagValueDao.findByListEntryListEntryTag(listEntryVO.getId(), listEntryTag.getId())
							.iterator();
					ProbandListEntryTagValueOutVO listEntryTagValueVO;
					if (listEntryTagValueIt.hasNext()) {
						listEntryTagValueVO = probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(listEntryTagValueIt.next());
					} else {
						listEntryTagValueVO = createPresetProbandListEntryTagOutValue(listEntryVO,
								probandListEntryTagDao.toProbandListEntryTagOutVO(listEntryTag), Locales.ECRF_PDF);
					}
					listEntryTagValueVOs.add(listEntryTagValueVO);
					InputFieldOutVO field = listEntryTagValueVO.getTag().getField();
					if ((InputFieldType.SKETCH.equals(field.getFieldType().getType()) || field.getHasImage()) && !inputFieldImageVOMap.containsKey(field.getId())) {
						inputFieldImageVOMap.put(field.getId(), inputFieldDao.toInputFieldImageVO(inputFieldDao.load(field.getId())));
					}
				}
			}
			// maps are keyed by list entry, eCRF, visit and repeat index (entries of a repeatable eCRF, in the order they are added):
			HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>> ecrfValueVisitsVOMap;
			if (valueVOMap.containsKey(listEntryVO.getId())) {
				ecrfValueVisitsVOMap = valueVOMap.get(listEntryVO.getId());
			} else {
				ecrfValueVisitsVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>();
				valueVOMap.put(listEntryVO.getId(), ecrfValueVisitsVOMap);
			}
			HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>> ecrfValueRepeatsVOMap;
			if (ecrfValueVisitsVOMap.containsKey(ecrfVO.getId())) {
				ecrfValueRepeatsVOMap = ecrfValueVisitsVOMap.get(ecrfVO.getId());
			} else {
				ecrfValueRepeatsVOMap = new HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>();
				ecrfValueVisitsVOMap.put(ecrfVO.getId(), ecrfValueRepeatsVOMap);
			}
			HashMap<Long, Collection<ECRFFieldValueOutVO>> ecrfValueVOMap;
			if (ecrfValueRepeatsVOMap.containsKey(visitId)) {
				ecrfValueVOMap = ecrfValueRepeatsVOMap.get(visitId);
			} else {
				ecrfValueVOMap = new LinkedHashMap<Long, Collection<ECRFFieldValueOutVO>>();
				ecrfValueRepeatsVOMap.put(visitId, ecrfValueVOMap);
			}
			ecrfValueVOMap.put(repeatIndex, ecrfValues);
			HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>> ecrfLogVisitsVOMap;
			if (logVOMap.containsKey(listEntryVO.getId())) {
				ecrfLogVisitsVOMap = logVOMap.get(listEntryVO.getId());
			} else {
				ecrfLogVisitsVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>>();
				logVOMap.put(listEntryVO.getId(), ecrfLogVisitsVOMap);
			}
			HashMap<Long, HashMap<Long, HashMap<Long, Collection>>> ecrfLogRepeatsVOMap;
			if (ecrfLogVisitsVOMap.containsKey(visitId)) {
				ecrfLogRepeatsVOMap = ecrfLogVisitsVOMap.get(visitId);
			} else {
				ecrfLogRepeatsVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>();
				ecrfLogVisitsVOMap.put(visitId, ecrfLogRepeatsVOMap);
			}
			HashMap<Long, HashMap<Long, Collection>> ecrfLogVOMap;
			if (ecrfLogRepeatsVOMap.containsKey(repeatIndex)) {
				ecrfLogVOMap = ecrfLogRepeatsVOMap.get(repeatIndex);
			} else {
				ecrfLogVOMap = new HashMap<Long, HashMap<Long, Collection>>();
				ecrfLogRepeatsVOMap.put(repeatIndex, ecrfLogVOMap);
			}
			Iterator<ECRFFieldValueOutVO> it = ecrfValues.iterator();
			while (it.hasNext()) {
				ECRFFieldValueOutVO value = it.next();
				HashMap<Long, Collection> fieldLogVOMap;
				if (ecrfLogVOMap.containsKey(value.getEcrfField().getId())) {
					fieldLogVOMap = ecrfLogVOMap.get(value.getEcrfField().getId());
				} else {
					fieldLogVOMap = new HashMap<Long, Collection>();
					ecrfLogVOMap.put(value.getEcrfField().getId(), fieldLogVOMap);
				}
				fieldLogVOMap.put(value.getIndex(), getIndexFieldLog(listEntryVO.getId(), visitId, repeatIndex,
						value.getEcrfField().getId(), value.getIndex(), blank, auditTrail, true, false, queues,
						ecrfFieldValueDao,
						ecrfFieldStatusEntryDao));
			}
			HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>> ecrfStatusEntryVisitsVOMap;
			if (statusEntryVOMap.containsKey(listEntryVO.getId())) {
				ecrfStatusEntryVisitsVOMap = statusEntryVOMap.get(listEntryVO.getId());
			} else {
				ecrfStatusEntryVisitsVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>>();
				statusEntryVOMap.put(listEntryVO.getId(), ecrfStatusEntryVisitsVOMap);
			}
			HashMap<Long, HashMap<Long, ECRFStatusEntryVO>> ecrfStatusEntryRepeatsVOMap;
			if (ecrfStatusEntryVisitsVOMap.containsKey(ecrfVO.getId())) {
				ecrfStatusEntryRepeatsVOMap = ecrfStatusEntryVisitsVOMap.get(ecrfVO.getId());
			} else {
				ecrfStatusEntryRepeatsVOMap = new HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>();
				ecrfStatusEntryVisitsVOMap.put(ecrfVO.getId(), ecrfStatusEntryRepeatsVOMap);
			}
			HashMap<Long, ECRFStatusEntryVO> ecrfStatusEntryVOMap;
			if (ecrfStatusEntryRepeatsVOMap.containsKey(visitId)) {
				ecrfStatusEntryVOMap = ecrfStatusEntryRepeatsVOMap.get(visitId);
			} else {
				ecrfStatusEntryVOMap = new LinkedHashMap<Long, ECRFStatusEntryVO>();
				ecrfStatusEntryRepeatsVOMap.put(visitId, ecrfStatusEntryVOMap);
			}
			ECRFStatusEntry statusEntry = ecrfStatusEntryDao.findByListEntryEcrfVisit(listEntryVO.getId(), ecrfVO.getId(), visitId, repeatIndex);
			if (statusEntry != null) {
				ecrfStatusEntryVOMap.put(repeatIndex, ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry));
				Signature signature = signatureDao.findRecentSignature(SignatureModule.ECRF_SIGNATURE, statusEntry.getId());
				if (!blank && signature != null) {
					signatureVOMap.put(statusEntry.getId(), getVerifiedEcrfSignatureVO(signature,
							signatureDao,
							ecrfFieldValueDao,
							ecrfFieldStatusEntryDao));
				} else {
					signatureVOMap.put(statusEntry.getId(), null);
				}
			} else {
				ecrfStatusEntryVOMap.put(repeatIndex, null);
			}
			ecrfVOs.add(ecrfVO);
			// every entry is scanned: a series section can have rows (and so its sketch field) in a later entry, visit or subject only
			Iterator<ECRFFieldValueOutVO> ecrfValuesIt = ecrfValues.iterator();
			while (ecrfValuesIt.hasNext()) {
				InputFieldOutVO field = ecrfValuesIt.next().getEcrfField().getField();
				if ((InputFieldType.SKETCH.equals(field.getFieldType().getType()) || field.getHasImage()) && !inputFieldImageVOMap.containsKey(field.getId())) {
					inputFieldImageVOMap.put(field.getId(), inputFieldDao.toInputFieldImageVO(inputFieldDao.load(field.getId())));
				}
			}
		}
	}

	public static ECRFProgressVO populateEcrfProgress(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex, boolean dueDetail, boolean signatureDetail,
			boolean sectionDetail, boolean seriesIndexDetail, Date from,
			Date to,
			ECRFStatusEntryDao ecrfStatusEntryDao, //ECRFStatusTypeDao ecrfStatusTypeDao,
			SignatureDao signatureDao,
			ECRFFieldDao ecrfFieldDao, ECRFFieldValueDao ecrfFieldValueDao, ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao, VisitScheduleItemDao visitScheduleItemDao)
			throws Exception {
		ECRFProgressVO result = createEcrfProgress(listEntryVO, ecrfVO, visitVO, repeatIndex, dueDetail, signatureDetail, from, to, ecrfStatusEntryDao, signatureDao, ecrfFieldValueDao,
				ecrfFieldStatusEntryDao,
				visitScheduleItemDao);
		if (result != null) {
			if (sectionDetail) {
				populateEcrfSectionProgress(ecrfFieldDao.findByTrialEcrfSeriesJs(null, ecrfVO.getId(), true, null, null, null), listEntryVO, ecrfVO, visitVO, repeatIndex, result, true, seriesIndexDetail,
						ecrfFieldValueDao,
						ecrfFieldStatusEntryDao);
			} else {
				populateEcrfProgress(listEntryVO, ecrfVO, visitVO, repeatIndex, result, ecrfFieldDao, ecrfFieldValueDao, ecrfFieldStatusEntryDao);
			}
		}
		return result;
	}

	public static ECRFProgressVO populateEcrfProgress(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex, boolean dueDetail, boolean signatureDetail,
			Date from, Date to,
			String section, boolean seriesIndexDetail,
			ECRFStatusEntryDao ecrfStatusEntryDao, SignatureDao signatureDao, // ECRFStatusTypeDao ecrfStatusTypeDao,
			ECRFFieldDao ecrfFieldDao, ECRFFieldValueDao ecrfFieldValueDao, ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao, VisitScheduleItemDao visitScheduleItemDao)
			throws Exception {
		ECRFProgressVO result = createEcrfProgress(listEntryVO, ecrfVO, visitVO, repeatIndex, dueDetail, signatureDetail, from, to, ecrfStatusEntryDao, signatureDao, ecrfFieldValueDao,
				ecrfFieldStatusEntryDao,
				visitScheduleItemDao);
		if (result != null) {
			populateEcrfSectionProgress(ecrfFieldDao.findByTrialEcrfSectionSeriesJs(null, ecrfVO.getId(), section, true, null, null, null), listEntryVO, ecrfVO, visitVO, repeatIndex, result,
					false, seriesIndexDetail,
					ecrfFieldValueDao, ecrfFieldStatusEntryDao);
			populateEcrfProgress(listEntryVO, ecrfVO, visitVO, repeatIndex, result, ecrfFieldDao, ecrfFieldValueDao, ecrfFieldStatusEntryDao);
		}
		return result;
	}

	private static void populateEcrfProgress(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex, ECRFProgressVO result,
			ECRFFieldDao ecrfFieldDao, ECRFFieldValueDao ecrfFieldValueDao, ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) throws Exception {
		result.setFieldCount(ecrfFieldDao.getCount(null, ecrfVO.getId(), false, null));
		result.setSavedValueCount(ecrfFieldValueDao.getCount(listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex, true, false, null));
		result.setMandatoryFieldCount(ecrfFieldDao.getCount(null, ecrfVO.getId(), false, false));
		result.setMandatorySavedValueCount(ecrfFieldValueDao.getCount(listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex, true, false, false));
		populateEcrfFieldStatusEntryCount(result.getEcrfFieldStatusQueueCounts(), listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex,
				ecrfFieldStatusEntryDao);
	}

	private static void populateEcrfSectionProgress(Collection<ECRFField> ecrfFields, ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex,
			ECRFProgressVO result,
			boolean increment, boolean seriesIndexDetail,
			ECRFFieldValueDao ecrfFieldValueDao, ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) throws Exception {
		if (increment) {
			result.setMandatoryFieldCount(0l);
			result.setMandatorySavedValueCount(0l);
			result.setFieldCount(0l);
			result.setSavedValueCount(0l);
		}
		Iterator<ECRFField> it = ecrfFields.iterator();
		HashMap<String, ECRFSectionProgressVO> sectionProgressMap = new HashMap<String, ECRFSectionProgressVO>();
		while (it.hasNext()) {
			ECRFField ecrfField = it.next();
			String section = ecrfField.getSection();
			ECRFSectionProgressVO sectionProgress;
			if (sectionProgressMap.containsKey(section)) {
				sectionProgress = sectionProgressMap.get(section);
				sectionProgress.setFieldCount(sectionProgress.getFieldCount() + 1l);
				sectionProgress.setMandatoryFieldCount(sectionProgress.getMandatoryFieldCount() + (ecrfField.isOptional() ? 0l : 1l));
			} else {
				sectionProgress = new ECRFSectionProgressVO();
				sectionProgress.setSection(section);
				sectionProgress.setSectionLocalized(L10nUtil.getEcrfFieldSection(Locales.USER, section));
				populateEcrfFieldStatusEntryCount(sectionProgress.getEcrfFieldStatusQueueCounts(), listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex,
						section, ecrfFieldStatusEntryDao);
				result.setEcrfFieldStatusQueueCounts(addEcrfFieldStatusEntryCounts(result.getEcrfFieldStatusQueueCounts(),
						sectionProgress.getEcrfFieldStatusQueueCounts()));
				sectionProgress.setFieldCount(1l);
				sectionProgress.setMandatoryFieldCount(ecrfField.isOptional() ? 0l : 1l);
				sectionProgress.setSavedValueCount(ecrfFieldValueDao.getCount(listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex, section, true, null));
				sectionProgress.setMandatorySavedValueCount(
						ecrfFieldValueDao.getCount(listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex, section, true, false));
				if (!ecrfField.isSeries()) {
					if (increment) {
						result.setSavedValueCount(result.getSavedValueCount() + sectionProgress.getSavedValueCount());
						result.setMandatorySavedValueCount(result.getMandatorySavedValueCount() + sectionProgress.getMandatorySavedValueCount());
					}
					sectionProgress.setIndex(null);
					sectionProgress.setSeries(false);
				} else {
					sectionProgress.setIndex(ecrfFieldValueDao.getMaxIndex(listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex, section));
					sectionProgress.setSeries(true);
				}
				sectionProgressMap.put(section, sectionProgress);
				result.getSections().add(sectionProgress);
			}
			if (increment && !ecrfField.isSeries()) {
				result.setFieldCount(result.getFieldCount() + 1l);
				result.setMandatoryFieldCount(result.getMandatoryFieldCount() + (ecrfField.isOptional() ? 0l : 1l));
			}
		}
		if (seriesIndexDetail) {
			// per series section: the section summary row, followed by one row per index (0..max index):
			appendSeriesIndexProgress(result, listEntryVO, ecrfVO, visitVO, repeatIndex, ecrfFieldValueDao, ecrfFieldStatusEntryDao);
		}
	}

	public static <T> T unwrapDao(Object dao, Class<T> type) {
		try {
			if (dao instanceof org.springframework.aop.framework.Advised) {
				Object target = ((org.springframework.aop.framework.Advised) dao).getTargetSource().getTarget();
				if (target != null && target != dao) {
					return unwrapDao(target, type);
				}
			}
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
		return type.cast(dao);
	}

	private static void appendSeriesIndexProgress(ECRFProgressVO result, ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex,
			ECRFFieldValueDao ecrfFieldValueDao, ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao) {
		ArrayList<ECRFSectionProgressVO> summaries = new ArrayList<ECRFSectionProgressVO>(result.getSections());
		Iterator<ECRFSectionProgressVO> it = summaries.iterator();
		while (it.hasNext()) {
			ECRFSectionProgressVO summary = it.next();
			Long maxIndex = summary.getIndex();
			if (!summary.getSeries() || maxIndex == null || maxIndex.longValue() < 0l) {
				continue;
			}
			Long listEntryId = listEntryVO.getId();
			Long ecrfId = ecrfVO.getId();
			Long visitId = visitVO != null ? visitVO.getId() : null;
			ECRFFieldValueDaoImpl valueDao = unwrapDao(ecrfFieldValueDao, ECRFFieldValueDaoImpl.class);
			ECRFFieldStatusEntryDaoImpl statusDao = unwrapDao(ecrfFieldStatusEntryDao, ECRFFieldStatusEntryDaoImpl.class);
			Map<Long, Long> savedCounts = valueDao.getSavedValueCountByIndex(listEntryId, ecrfId, visitId, repeatIndex, summary.getSection(), null);
			Map<Long, Long> mandatorySavedCounts = valueDao.getSavedValueCountByIndex(listEntryId, ecrfId, visitId, repeatIndex, summary.getSection(), Boolean.FALSE);
			Map<Long, ArrayList<ECRFFieldStatusQueueCountVO>> statusCounts = statusDao.getSectionIndexStatusCounts(listEntryId, ecrfId, visitId, repeatIndex, summary.getSection());
			Map<Long, String> valueSummaries = valueDao.getSeriesIndexValueSummaries(listEntryId, ecrfId, visitId, repeatIndex, summary.getSection());
			for (long i = 0l; i <= maxIndex.longValue(); i++) {
				Long index = Long.valueOf(i);
				ECRFSectionProgressVO indexProgress = new ECRFSectionProgressVO();
				indexProgress.setSection(summary.getSection());
				indexProgress.setSectionLocalized(summary.getSectionLocalized());
				indexProgress.setSeries(true);
				indexProgress.setIndex(index);
				indexProgress.setFieldCount(summary.getFieldCount());
				indexProgress.setMandatoryFieldCount(summary.getMandatoryFieldCount());
				Long savedCount = savedCounts.get(index);
				indexProgress.setSavedValueCount(savedCount != null ? savedCount.longValue() : 0l);
				Long mandatorySavedCount = mandatorySavedCounts.get(index);
				indexProgress.setMandatorySavedValueCount(mandatorySavedCount != null ? mandatorySavedCount.longValue() : 0l);
				ArrayList<ECRFFieldStatusQueueCountVO> counts = statusCounts.get(index);
				indexProgress.setEcrfFieldStatusQueueCounts(counts != null ? counts : new ArrayList<ECRFFieldStatusQueueCountVO>());
				indexProgress.setValueSummary(valueSummaries.get(index));
				result.getSections().add(indexProgress);
			}
		}
	}

	public static void populateInquiriesPDFVOMaps(
			Proband proband,
			ProbandOutVO probandVO,
			Trial trial,
			TrialOutVO trialVO,
			Collection<InquiryValueOutVO> inquiryValues,
			ArrayList<ProbandOutVO> probandVOs,
			HashMap<Long, Collection<TrialOutVO>> trialVOMap,
			Collection<ProbandListEntryOutVO> listEntryVOs,
			HashMap<Long, HashMap<Long, Collection<InquiryValueOutVO>>> valueVOMap,
			HashMap<Long, InputFieldImageVO> inputFieldImageVOMap,
			HashSet<Long> trialIds, ProbandListEntryDao listEntrydao, InputFieldDao inputFieldDao) throws Exception {
		if (inquiryValues.size() > 0) {
			Collection<TrialOutVO> trialVOs;
			if (trialVOMap.containsKey(proband.getId())) {
				trialVOs = trialVOMap.get(proband.getId());
			} else {
				trialVOs = new ArrayList<TrialOutVO>();
				trialVOMap.put(proband.getId(), trialVOs);
				probandVOs.add(probandVO);
			}
			trialVOs.add(trialVO);
			ProbandListEntry listEntry = listEntrydao.findByTrialProband(trial.getId(), proband.getId());
			ProbandListEntryOutVO listEntryVO = listEntrydao.toProbandListEntryOutVO(listEntry);
			if (listEntryVO != null) {
				// the QR code of the inquiry signup link opens Signup in the language of the PDF
				listEntryVO.setInquirySignupUrl(ProbandListEntryGraph.getInquirySignupUrl(listEntry, L10nUtil.getLocale(Locales.INQUIRIES_PDF)));
			}
			listEntryVOs.add(listEntryVO);
			HashMap<Long, Collection<InquiryValueOutVO>> inquiryValueVOMap;
			if (valueVOMap.containsKey(proband.getId())) {
				inquiryValueVOMap = valueVOMap.get(proband.getId());
			} else {
				inquiryValueVOMap = new HashMap<Long, Collection<InquiryValueOutVO>>();
				valueVOMap.put(proband.getId(), inquiryValueVOMap);
			}
			inquiryValueVOMap.put(trial.getId(), inquiryValues);
			if (trialIds.add(trial.getId())) {
				Iterator<InquiryValueOutVO> inquiryValuesIt = inquiryValues.iterator();
				while (inquiryValuesIt.hasNext()) {
					InputFieldOutVO field = inquiryValuesIt.next().getInquiry().getField();
					if ((InputFieldType.SKETCH.equals(field.getFieldType().getType()) || field.getHasImage()) && !inputFieldImageVOMap.containsKey(field.getId())) {
						inputFieldImageVOMap.put(field.getId(), inputFieldDao.toInputFieldImageVO(inputFieldDao.load(field.getId())));
					}
				}
			}
		}
	}

	public static void populateMoneyTransferSummary(MoneyTransferSummaryVO summary, Collection<String> costTypes, Collection<MoneyTransfer> moneyTransfers, boolean byCostType,
			boolean byPaymentMethod, boolean byBankAccount, boolean comments, BankAccountDao bankAccountDao) {
		TreeMap<String, MoneyTransferByCostTypeSummaryDetailVO> totalsByCostTypeMap = initCostTypeMap(costTypes, comments);
		HashMap<String, LinkedHashMap<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO>> byCostTypeByPaymentMethodMap = new HashMap<String, LinkedHashMap<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO>>(
				totalsByCostTypeMap.size());
		HashMap<String, TreeMap<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO>> byCostTypeByBankAccountMap = new HashMap<String, TreeMap<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO>>(
				totalsByCostTypeMap.size());
		LinkedHashMap<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO> totalsByPaymentMethodMap = initPaymentMethodMap();
		HashMap<PaymentMethod, TreeMap<String, MoneyTransferByCostTypeSummaryDetailVO>> byPaymentMethodByCostTypeMap = new HashMap<PaymentMethod, TreeMap<String, MoneyTransferByCostTypeSummaryDetailVO>>(
				totalsByPaymentMethodMap.size());
		HashMap<PaymentMethod, TreeMap<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO>> byPaymentMethodByBankAccountMap = new HashMap<PaymentMethod, TreeMap<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO>>(
				totalsByPaymentMethodMap.size());
		TreeMap<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO> totalsByBankAccountMap = initBankAccountMap();
		HashMap<Long, LinkedHashMap<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO>> byBankAccountByPaymentMethodMap = new HashMap<Long, LinkedHashMap<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO>>();
		HashMap<Long, TreeMap<String, MoneyTransferByCostTypeSummaryDetailVO>> byBankAccountByCostTypeMap = new HashMap<Long, TreeMap<String, MoneyTransferByCostTypeSummaryDetailVO>>();
		MoneyTransferByCostTypeSummaryDetailVO byCostTypeDetail;
		MoneyTransferByPaymentMethodSummaryDetailVO byPaymentMethodDetail;
		MoneyTransferByBankAccountSummaryDetailVO byBankAccountDetail;
		String costType;
		BankAccountOutVO bankAccount;
		Long bankAccountId;
		LinkedHashMap<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO> byPaymentMethodMap;
		TreeMap<String, MoneyTransferByCostTypeSummaryDetailVO> byCostTypeMap;
		TreeMap<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO> byBankAccountMap;
		summary.setTotal(0.0d);
		summary.setCount(0l);
		summary.setPaidCount(0l);
		Iterator<MoneyTransfer> it = moneyTransfers.iterator();
		while (it.hasNext()) {
			MoneyTransfer mt = it.next();
			if (byCostType) {
				costType = mt.getCostType() == null ? "" : mt.getCostType();
			} else {
				costType = ""; // initialize
			}
			if (byBankAccount) {
				bankAccount = bankAccountDao.toBankAccountOutVO(mt.getBankAccount());
				bankAccountId = bankAccount == null ? null : bankAccount.getId();
			} else {
				bankAccount = null; // initialize
				bankAccountId = null;
			}
			if (byCostType) {
				// update totals by cost type:
				if (totalsByCostTypeMap.containsKey(costType)) {
					byCostTypeDetail = totalsByCostTypeMap.get(costType);
				} else {
					byCostTypeDetail = new MoneyTransferByCostTypeSummaryDetailVO();
					byCostTypeDetail.setTotal(0.0d);
					byCostTypeDetail.setCount(0l);
					byCostTypeDetail.setCostType(costType);
					byCostTypeDetail.setDecrypted(comments);
					totalsByCostTypeMap.put(costType, byCostTypeDetail);
				}
				byCostTypeDetail.setTotal(CommonUtil.addDecimals(byCostTypeDetail.getTotal(), mt.getAmount()));
				byCostTypeDetail.setCount(byCostTypeDetail.getCount() + 1l);
				if (comments) {
					addCostTypeDetailComment(mt, byCostTypeDetail);
				}
				if (byPaymentMethod) {
					// update payment methods per cost type:
					if (byCostTypeByPaymentMethodMap.containsKey(costType)) {
						byPaymentMethodMap = byCostTypeByPaymentMethodMap.get(costType);
					} else {
						byPaymentMethodMap = initPaymentMethodMap();
						byCostTypeByPaymentMethodMap.put(costType, byPaymentMethodMap);
					}
					byPaymentMethodDetail = byPaymentMethodMap.get(mt.getMethod());
					byPaymentMethodDetail.setTotal(CommonUtil.addDecimals(byPaymentMethodDetail.getTotal(), mt.getAmount()));
					byPaymentMethodDetail.setCount(byPaymentMethodDetail.getCount() + 1l);
				}
				if (byBankAccount && bankAccountId != null) {
					// update bank accounts per cost type:
					if (byCostTypeByBankAccountMap.containsKey(costType)) {
						byBankAccountMap = byCostTypeByBankAccountMap.get(costType);
					} else {
						byBankAccountMap = initBankAccountMap();
						byCostTypeByBankAccountMap.put(costType, byBankAccountMap);
					}
					if (byBankAccountMap.containsKey(bankAccount)) {
						byBankAccountDetail = byBankAccountMap.get(bankAccount);
					} else {
						byBankAccountDetail = new MoneyTransferByBankAccountSummaryDetailVO();
						byBankAccountDetail.setTotal(0.0d);
						byBankAccountDetail.setCount(0l);
						byBankAccountDetail.setBankAccount(bankAccount);
						byBankAccountDetail.setId(bankAccountId);
						byBankAccountMap.put(bankAccount, byBankAccountDetail);
					}
					byBankAccountDetail.setTotal(CommonUtil.addDecimals(byBankAccountDetail.getTotal(), mt.getAmount()));
					byBankAccountDetail.setCount(byBankAccountDetail.getCount() + 1l);
				}
			}
			if (byPaymentMethod) {
				// update totals by payment method:
				byPaymentMethodDetail = totalsByPaymentMethodMap.get(mt.getMethod());
				byPaymentMethodDetail.setTotal(CommonUtil.addDecimals(byPaymentMethodDetail.getTotal(), mt.getAmount()));
				byPaymentMethodDetail.setCount(byPaymentMethodDetail.getCount() + 1l);
				if (byCostType) {
					// update cost types per payment method:
					if (byPaymentMethodByCostTypeMap.containsKey(mt.getMethod())) {
						byCostTypeMap = byPaymentMethodByCostTypeMap.get(mt.getMethod());
					} else {
						byCostTypeMap = initCostTypeMap(costTypes, comments);
						byPaymentMethodByCostTypeMap.put(mt.getMethod(), byCostTypeMap);
					}
					if (byCostTypeMap.containsKey(costType)) {
						byCostTypeDetail = byCostTypeMap.get(costType);
					} else {
						byCostTypeDetail = new MoneyTransferByCostTypeSummaryDetailVO();
						byCostTypeDetail.setTotal(0.0d);
						byCostTypeDetail.setCount(0l);
						byCostTypeDetail.setCostType(costType);
						byCostTypeDetail.setDecrypted(comments);
						byCostTypeMap.put(costType, byCostTypeDetail);
					}
					byCostTypeDetail.setTotal(CommonUtil.addDecimals(byCostTypeDetail.getTotal(), mt.getAmount()));
					byCostTypeDetail.setCount(byCostTypeDetail.getCount() + 1l);
					if (comments) {
						addCostTypeDetailComment(mt, byCostTypeDetail);
					}
				}
				if (byBankAccount && bankAccountId != null) {
					// update bank accounts per payment method:
					if (byPaymentMethodByBankAccountMap.containsKey(mt.getMethod())) {
						byBankAccountMap = byPaymentMethodByBankAccountMap.get(mt.getMethod());
					} else {
						byBankAccountMap = initBankAccountMap();
						byPaymentMethodByBankAccountMap.put(mt.getMethod(), byBankAccountMap);
					}
					if (byBankAccountMap.containsKey(bankAccount)) {
						byBankAccountDetail = byBankAccountMap.get(bankAccount);
					} else {
						byBankAccountDetail = new MoneyTransferByBankAccountSummaryDetailVO();
						byBankAccountDetail.setTotal(0.0d);
						byBankAccountDetail.setCount(0l);
						byBankAccountDetail.setBankAccount(bankAccount);
						byBankAccountDetail.setId(bankAccountId);
						byBankAccountMap.put(bankAccount, byBankAccountDetail);
					}
					byBankAccountDetail.setTotal(CommonUtil.addDecimals(byBankAccountDetail.getTotal(), mt.getAmount()));
					byBankAccountDetail.setCount(byBankAccountDetail.getCount() + 1l);
				}
			}
			if (byBankAccount && bankAccountId != null) {
				// update totals by bank account:
				if (totalsByBankAccountMap.containsKey(bankAccount)) {
					byBankAccountDetail = totalsByBankAccountMap.get(bankAccount);
				} else {
					byBankAccountDetail = new MoneyTransferByBankAccountSummaryDetailVO();
					byBankAccountDetail.setTotal(0.0d);
					byBankAccountDetail.setCount(0l);
					byBankAccountDetail.setBankAccount(bankAccount);
					byBankAccountDetail.setId(bankAccountId);
					totalsByBankAccountMap.put(bankAccount, byBankAccountDetail);
				}
				byBankAccountDetail.setTotal(CommonUtil.addDecimals(byBankAccountDetail.getTotal(), mt.getAmount()));
				byBankAccountDetail.setCount(byBankAccountDetail.getCount() + 1l);
				if (byPaymentMethod) {
					// update payment methods per bank account:
					if (byBankAccountByPaymentMethodMap.containsKey(bankAccountId)) {
						byPaymentMethodMap = byBankAccountByPaymentMethodMap.get(bankAccountId);
					} else {
						byPaymentMethodMap = initPaymentMethodMap();
						byBankAccountByPaymentMethodMap.put(bankAccountId, byPaymentMethodMap);
					}
					byPaymentMethodDetail = byPaymentMethodMap.get(mt.getMethod());
					byPaymentMethodDetail.setTotal(CommonUtil.addDecimals(byPaymentMethodDetail.getTotal(), mt.getAmount()));
					byPaymentMethodDetail.setCount(byPaymentMethodDetail.getCount() + 1l);
				}
				if (byCostType) {
					// update cost types per bank account:
					if (byBankAccountByCostTypeMap.containsKey(bankAccountId)) {
						byCostTypeMap = byBankAccountByCostTypeMap.get(bankAccountId);
					} else {
						byCostTypeMap = initCostTypeMap(costTypes, comments);
						byBankAccountByCostTypeMap.put(bankAccountId, byCostTypeMap);
					}
					if (byCostTypeMap.containsKey(costType)) {
						byCostTypeDetail = byCostTypeMap.get(costType);
					} else {
						byCostTypeDetail = new MoneyTransferByCostTypeSummaryDetailVO();
						byCostTypeDetail.setTotal(0.0d);
						byCostTypeDetail.setCount(0l);
						byCostTypeDetail.setCostType(costType);
						byCostTypeDetail.setDecrypted(comments);
						byCostTypeMap.put(costType, byCostTypeDetail);
					}
					byCostTypeDetail.setTotal(CommonUtil.addDecimals(byCostTypeDetail.getTotal(), mt.getAmount()));
					byCostTypeDetail.setCount(byCostTypeDetail.getCount() + 1l);
					if (comments) {
						addCostTypeDetailComment(mt, byCostTypeDetail);
					}
				}
			}
			// update totals:
			summary.setTotal(CommonUtil.addDecimals(summary.getTotal(), mt.getAmount()));
			summary.setCount(summary.getCount() + 1l);
			if (mt.isPaid()) {
				summary.setPaidCount(summary.getPaidCount() + 1l);
			}
		}
		Iterator<Entry<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO>> paymentMethodsIt;
		Iterator<Entry<String, MoneyTransferByCostTypeSummaryDetailVO>> costTypesIt;
		Iterator<Entry<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO>> bankAccountsIt;
		summary.getTotalsByCostTypes().clear();
		costTypesIt = totalsByCostTypeMap.entrySet().iterator();
		while (costTypesIt.hasNext()) {
			Entry<String, MoneyTransferByCostTypeSummaryDetailVO> totalsMap = costTypesIt.next();
			if (byCostTypeByPaymentMethodMap.containsKey(totalsMap.getKey())) {
				paymentMethodsIt = byCostTypeByPaymentMethodMap.get(totalsMap.getKey()).entrySet().iterator();
				while (paymentMethodsIt.hasNext()) {
					totalsMap.getValue().getByPaymentMethods().add(paymentMethodsIt.next().getValue());
				}
			}
			if (byCostTypeByBankAccountMap.containsKey(totalsMap.getKey())) {
				bankAccountsIt = byCostTypeByBankAccountMap.get(totalsMap.getKey()).entrySet().iterator();
				while (bankAccountsIt.hasNext()) {
					totalsMap.getValue().getByBankAccounts().add(bankAccountsIt.next().getValue());
				}
			}
			summary.getTotalsByCostTypes().add(totalsMap.getValue());
		}
		summary.getTotalsByPaymentMethods().clear();
		paymentMethodsIt = totalsByPaymentMethodMap.entrySet().iterator();
		while (paymentMethodsIt.hasNext()) {
			Entry<PaymentMethod, MoneyTransferByPaymentMethodSummaryDetailVO> totalsMap = paymentMethodsIt.next();
			if (byPaymentMethodByCostTypeMap.containsKey(totalsMap.getKey())) {
				costTypesIt = byPaymentMethodByCostTypeMap.get(totalsMap.getKey()).entrySet().iterator();
				while (costTypesIt.hasNext()) {
					totalsMap.getValue().getByCostTypes().add(costTypesIt.next().getValue());
				}
			}
			if (byPaymentMethodByBankAccountMap.containsKey(totalsMap.getKey())) {
				bankAccountsIt = byPaymentMethodByBankAccountMap.get(totalsMap.getKey()).entrySet().iterator();
				while (bankAccountsIt.hasNext()) {
					totalsMap.getValue().getByBankAccounts().add(bankAccountsIt.next().getValue());
				}
			}
			summary.getTotalsByPaymentMethods().add(totalsMap.getValue());
		}
		summary.getTotalsByBankAccounts().clear();
		bankAccountsIt = totalsByBankAccountMap.entrySet().iterator();
		while (bankAccountsIt.hasNext()) {
			Entry<BankAccountOutVO, MoneyTransferByBankAccountSummaryDetailVO> totalsMap = bankAccountsIt.next();
			if (byBankAccountByCostTypeMap.containsKey(totalsMap.getKey().getId())) {
				costTypesIt = byBankAccountByCostTypeMap.get(totalsMap.getKey().getId()).entrySet().iterator();
				while (costTypesIt.hasNext()) {
					totalsMap.getValue().getByCostTypes().add(costTypesIt.next().getValue());
				}
			}
			if (byBankAccountByPaymentMethodMap.containsKey(totalsMap.getKey().getId())) {
				paymentMethodsIt = byBankAccountByPaymentMethodMap.get(totalsMap.getKey().getId()).entrySet().iterator();
				while (paymentMethodsIt.hasNext()) {
					totalsMap.getValue().getByPaymentMethods().add(paymentMethodsIt.next().getValue());
				}
			}
			summary.getTotalsByBankAccounts().add(totalsMap.getValue());
		}
	}

	private static void populateProbandListEntryTagsPDFVOMaps(
			ProbandListEntry listEntry,
			ProbandListEntryOutVO listEntryVO,
			Collection<ProbandListEntryTagValueOutVO> probandListEntryTagValues,
			ArrayList<ProbandListEntryOutVO> listEntryVOs,
			HashMap<Long, Collection<ProbandListEntryTagValueOutVO>> valueVOMap,
			HashMap<Long, InputFieldImageVO> inputFieldImageVOMap, InputFieldDao inputFieldDao) throws Exception {
		if (probandListEntryTagValues.size() > 0) {
			listEntryVOs.add(listEntryVO);
			if (!valueVOMap.containsKey(listEntry.getId())) {
				valueVOMap.put(listEntry.getId(), probandListEntryTagValues);
				Iterator<ProbandListEntryTagValueOutVO> probandListEntryTagValuesIt = probandListEntryTagValues.iterator();
				while (probandListEntryTagValuesIt.hasNext()) {
					InputFieldOutVO field = probandListEntryTagValuesIt.next().getTag().getField();
					if ((InputFieldType.SKETCH.equals(field.getFieldType().getType()) || field.getHasImage()) && !inputFieldImageVOMap.containsKey(field.getId())) {
						inputFieldImageVOMap.put(field.getId(), inputFieldDao.toInputFieldImageVO(inputFieldDao.load(field.getId())));
					}
				}
			}
		}
	}

	public static void populateShiftDurationSummary(boolean trialBreakDown, ShiftDurationSummaryVO summary, DutyRosterTurnDao dutyRosterTurnDao, HolidayDao holidayDao,
			StaffStatusEntryDao staffStatusEntryDao) {
		ArrayList<ShiftDurationSummaryDetailVO> assigned = new ArrayList<ShiftDurationSummaryDetailVO>();
		ShiftDurationSummaryDetailVO notAssigned = new ShiftDurationSummaryDetailVO();
		HashMap<Long, ShiftDurationSummaryDetailVO> durationSummaryDetailsMap = new HashMap<Long, ShiftDurationSummaryDetailVO>();
		summary.setIntervalDuration((new DateInterval(summary.getStart(), summary.getStop())).getDuration());
		TrialOutVO trial;
		StaffOutVO staff;
		Iterator<DutyRosterTurn> it;
		if (trialBreakDown) {
			staff = summary.getStaff();
			it = dutyRosterTurnDao.findByStaffTrialCalendarInterval(staff == null ? null : staff.getId(), null, summary.getCalendar(),
					CommonUtil.dateToTimestamp(summary.getStart()), CommonUtil.dateToTimestamp(summary.getStop())).iterator();
			summary.setTrial(null);
		} else {
			trial = summary.getTrial();
			it = dutyRosterTurnDao.findByStaffTrialCalendarInterval(null, trial == null ? null : trial.getId(), summary.getCalendar(),
					CommonUtil.dateToTimestamp(summary.getStart()), CommonUtil.dateToTimestamp(summary.getStop())).iterator();
			summary.setStaff(null);
		}
		summary.setExtraShiftCount(0);
		summary.setNightShiftCount(0);
		summary.setShiftCount(0);
		summary.setTotalHolidayDuration(0);
		summary.setTotalNightDuration(0);
		summary.setTotalDuration(0);
		summary.setTotalWeightedDuration(0);
		summary.setStaffStatusEntryCount(0);
		summary.setStaffStatusEntryDuration(0);
		int extraShiftIncrement;
		int nightShiftIncrement;
		Long key;
		DutyRosterTurnOutVO dutyRosterTurn;
		boolean fullShifts = Settings.getBoolean(SettingCodes.SHIFT_SUMMARY_FULL_SHIFTS, Bundle.SETTINGS, DefaultSettings.SHIFT_SUMMARY_FULL_SHIFTS);
		boolean fullAbsences = Settings.getBoolean(SettingCodes.SHIFT_SUMMARY_FULL_ABSENCES, Bundle.SETTINGS, DefaultSettings.SHIFT_SUMMARY_FULL_ABSENCES);
		while (it.hasNext()) {
			dutyRosterTurn = dutyRosterTurnDao.toDutyRosterTurnOutVO(it.next());
			if (trialBreakDown) {
				trial = dutyRosterTurn.getTrial();
				key = trial == null ? null : trial.getId();
				staff = null;
			} else {
				staff = dutyRosterTurn.getStaff();
				key = staff == null ? null : staff.getId();
				trial = null;
			}
			ShiftDurationSummaryDetailVO durationSummaryDetail;
			if (key != null) {
				if (durationSummaryDetailsMap.containsKey(key)) {
					durationSummaryDetail = durationSummaryDetailsMap.get(key);
				} else {
					durationSummaryDetail = new ShiftDurationSummaryDetailVO();
					durationSummaryDetailsMap.put(key, durationSummaryDetail);
					assigned.add(durationSummaryDetail);
					if (trialBreakDown) {
						durationSummaryDetail.setStaff(null);
						durationSummaryDetail.setTrial(trial);
					} else {
						durationSummaryDetail.setStaff(staff);
						durationSummaryDetail.setTrial(null);
					}
					durationSummaryDetail.setExtraShiftCount(0);
					durationSummaryDetail.setNightShiftCount(0);
					durationSummaryDetail.setShiftCount(0);
					durationSummaryDetail.setTotalHolidayDuration(0);
					durationSummaryDetail.setTotalNightDuration(0);
					durationSummaryDetail.setTotalDuration(0);
					durationSummaryDetail.setTotalWeightedDuration(0);
					durationSummaryDetail.setStaffStatusEntryCount(0);
					durationSummaryDetail.setStaffStatusEntryDuration(0);
					if (!trialBreakDown && staff != null) {
						Iterator<StaffStatusEntry> statusEntryIt = staffStatusEntryDao.findByStaffInterval(staff.getId(), CommonUtil.dateToTimestamp(summary.getStart()),
								CommonUtil.dateToTimestamp(summary.getStop()), false, null, null, false).iterator();
						while (statusEntryIt.hasNext()) {
							StaffStatusEntry statusEntry = statusEntryIt.next();
							Date start = statusEntry.getStart();
							Date stop = statusEntry.getStop();
							if (!fullAbsences) {
								if (summary.getStart() != null && statusEntry.getStart().before(summary.getStart())) {
									start = summary.getStart();
								}
								if (summary.getStop() != null && statusEntry.getStop() != null && statusEntry.getStop().after(summary.getStop())) {
									stop = summary.getStop();
								}
							}
							DateInterval statusEntryDuration = new DateInterval(start, stop);
							if (!statusEntryDuration.isInfinite()) {
								durationSummaryDetail.setStaffStatusEntryCount(durationSummaryDetail.getStaffStatusEntryCount() + 1);
								durationSummaryDetail
										.setStaffStatusEntryDuration(durationSummaryDetail.getStaffStatusEntryDuration() + statusEntryDuration.getDuration());
							}
						}
						summary.setStaffStatusEntryCount(summary.getStaffStatusEntryCount() + durationSummaryDetail.getStaffStatusEntryCount());
						summary.setStaffStatusEntryDuration(summary.getStaffStatusEntryDuration() + durationSummaryDetail.getStaffStatusEntryDuration());
					}
				}
			} else {
				durationSummaryDetail = notAssigned;
			}
			if (!fullShifts) {
				Date start = dutyRosterTurn.getStart();
				Date stop = dutyRosterTurn.getStop();
				boolean exceeds = false;
				if (summary.getStart() != null && dutyRosterTurn.getStart().before(summary.getStart())) {
					start = summary.getStart();
					exceeds = true;
				}
				if (summary.getStop() != null && dutyRosterTurn.getStop().after(summary.getStop())) {
					stop = summary.getStop();
					exceeds = true;
				}
				if (exceeds) {
					ShiftDuration shiftDuration = new ShiftDuration();
					try {
						shiftDuration.add(start, stop, holidayDao);
						shiftDuration.updateDutyRosterTurn(dutyRosterTurn);
					} catch (Exception e) {
					}
				}
			}
			extraShiftIncrement = (dutyRosterTurn.isExtraShift() ? 1 : 0);
			nightShiftIncrement = (dutyRosterTurn.isNightShift() ? 1 : 0);
			durationSummaryDetail.setExtraShiftCount(durationSummaryDetail.getExtraShiftCount() + extraShiftIncrement);
			durationSummaryDetail.setNightShiftCount(durationSummaryDetail.getNightShiftCount() + nightShiftIncrement);
			durationSummaryDetail.setShiftCount(durationSummaryDetail.getShiftCount() + 1);
			durationSummaryDetail.setTotalHolidayDuration(durationSummaryDetail.getTotalHolidayDuration() + dutyRosterTurn.getHolidayDuration());
			durationSummaryDetail.setTotalNightDuration(durationSummaryDetail.getTotalNightDuration() + dutyRosterTurn.getNightDuration());
			durationSummaryDetail.setTotalDuration(durationSummaryDetail.getTotalDuration() + dutyRosterTurn.getTotalDuration());
			durationSummaryDetail.setTotalWeightedDuration(durationSummaryDetail.getTotalWeightedDuration() + dutyRosterTurn.getWeightedDuration());
			summary.setExtraShiftCount(summary.getExtraShiftCount() + extraShiftIncrement);
			summary.setNightShiftCount(summary.getNightShiftCount() + nightShiftIncrement);
			summary.setShiftCount(summary.getShiftCount() + 1);
			summary.setTotalHolidayDuration(summary.getTotalHolidayDuration() + dutyRosterTurn.getHolidayDuration());
			summary.setTotalNightDuration(summary.getTotalNightDuration() + dutyRosterTurn.getNightDuration());
			summary.setTotalDuration(summary.getTotalDuration() + dutyRosterTurn.getTotalDuration());
			summary.setTotalWeightedDuration(summary.getTotalWeightedDuration() + dutyRosterTurn.getWeightedDuration());
		}
		summary.setAssigneds(assigned);
		summary.setNotAssigned(notAssigned);
	}

	/**
	 * The value with the unit to store, see {@link InputFieldUnits#resolveUnitId}: a copy if the unit differs, the argument is not changed.
	 */
	public static ProbandListEntryTagValueInVO resolveInputFieldUnit(ProbandListEntryTagValueInVO value, InputField inputField, InputFieldValue originalValue) {
		Long unitId = InputFieldUnits.resolveUnitId(inputField, value.getUnitId(), value.getTextValue(), value.getLongValue(), value.getFloatValue(), originalValue);
		if (!Objects.equals(unitId, value.getUnitId())) {
			value = new ProbandListEntryTagValueInVO(value);
			value.setUnitId(unitId);
		}
		return value;
	}

	public final static boolean probandListEntryTagValueEquals(ProbandListEntryTagValueInVO modified, InputFieldValue original, boolean force) {
		return !force && PROBAND_LIST_ENTRY_TAG_VALUE_EQUALS_ADAPTER.valueEquals(modified, original);
	}

	public static void removeEcrfField(ECRFField ecrfField, boolean deleteCascade, boolean checkProbandLocked, Timestamp now, User user,
			boolean logTrial,
			boolean logProband,
			ECRFFieldValueDao ecrfFieldValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao,
			InputFieldValueDao inputFieldValueDao,
			JournalEntryDao journalEntryDao,
			ECRFFieldDao ecrfFieldDao,
			NotificationDao notificationDao, NotificationRecipientDao notificationRecipientDao) throws Exception {
		if (deleteCascade) {
			Iterator<ECRFFieldValue> fieldValuesIt = ecrfField.getFieldValues().iterator();
			while (fieldValuesIt.hasNext()) {
				ECRFFieldValue fieldValue = fieldValuesIt.next();
				ProbandListEntry listEntry = fieldValue.getListEntry();
				if (checkProbandLocked) {
					checkProbandLocked(listEntry.getProband());
				}
				// not removeFromInverseCollection: a trial deletion loads listEntry.ecrfValues later in the same session
				// (removeProbandListEntry), and an unflushed delete would still be listed there.
				listEntry.removeEcrfValues(fieldValue);
				removeEcrfFieldValue(fieldValue, now, user,
						logTrial && Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_VALUE_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_VALUE_TRIAL),
						logProband && Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_VALUE_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_VALUE_PROBAND),
						inputFieldValueDao,
						ecrfFieldValueDao, journalEntryDao);
			}
			ecrfField.getFieldValues().clear();
			Iterator<ECRFFieldStatusEntry> fieldStatusEntriesIt = ecrfField.getEcrfFieldStatusEntries().iterator();
			while (fieldStatusEntriesIt.hasNext()) {
				ECRFFieldStatusEntry fieldStatus = fieldStatusEntriesIt.next();
				ProbandListEntry listEntry = fieldStatus.getListEntry();
				if (checkProbandLocked) {
					checkProbandLocked(listEntry.getProband());
				}
				listEntry.removeEcrfFieldStatusEntries(fieldStatus); // see above
				removeEcrfFieldStatusEntry(fieldStatus, now, user,
						logTrial && Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL),
						logProband && Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND),
						ecrfFieldStatusEntryDao, journalEntryDao, notificationDao, notificationRecipientDao);
			}
			ecrfField.getEcrfFieldStatusEntries().clear();
		}
		ecrfField.setTrial(null);
		ecrfField.setField(null);
		ecrfField.setEcrf(null);
		ecrfFieldDao.remove(ecrfField);
	}

	public static ECRFFieldStatusEntryOutVO removeEcrfFieldStatusEntry(ECRFFieldStatusEntry fieldStatus, Timestamp now, User modifiedUser,
			boolean logTrial,
			boolean logProband,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao,
			JournalEntryDao journalEntryDao,
			NotificationDao notificationDao,
			NotificationRecipientDao notificationRecipientDao) throws Exception {
		ProbandListEntry listEntry = fieldStatus.getListEntry();
		ECRFFieldStatusEntryOutVO fieldStatusVO = null;
		if (logProband || logTrial) {
			fieldStatusVO = ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVO(fieldStatus);
		}
		removeNotifications(fieldStatus.getNotifications(), notificationDao, notificationRecipientDao);
		fieldStatus.setListEntry(null);
		Visit visit = fieldStatus.getVisit();
		if (visit != null) {
			removeFromInverseCollection(visit.getEcrfFieldStatusEntries(), fieldStatus);
		}
		fieldStatus.setEcrfField(null);
		ecrfFieldStatusEntryDao.remove(fieldStatus);
		if (logProband) {
			logSystemMessage(listEntry.getProband(), fieldStatusVO.getListEntry().getTrial(), now, modifiedUser, SystemMessageCodes.ECRF_FIELD_STATUS_ENTRY_DELETED, fieldStatusVO,
					null, journalEntryDao);
		}
		if (logTrial) {
			logSystemMessage(listEntry.getTrial(), fieldStatusVO.getListEntry().getProband(), now, modifiedUser, SystemMessageCodes.ECRF_FIELD_STATUS_ENTRY_DELETED, fieldStatusVO,
					null,
					journalEntryDao);
		}
		return fieldStatusVO;
	}

	public static ECRFFieldValueOutVO removeEcrfFieldValue(ECRFFieldValue fieldValue, Timestamp now, User modifiedUser,
			boolean logTrial,
			boolean logProband,
			InputFieldValueDao inputFieldValueDao,
			ECRFFieldValueDao ecrfFieldValueDao,
			JournalEntryDao journalEntryDao) throws Exception {
		InputFieldValue value = fieldValue.getValue();
		ProbandListEntry listEntry = fieldValue.getListEntry();
		ECRFFieldValueOutVO fieldValueVO = null;
		if (logProband || logTrial) {
			fieldValueVO = ecrfFieldValueDao.toECRFFieldValueOutVO(fieldValue);
		}
		fieldValue.setListEntry(null);
		fieldValue.setEcrfField(null);
		Visit visit = fieldValue.getVisit();
		if (visit != null) {
			removeFromInverseCollection(visit.getEcrfValues(), fieldValue);
		}
		ecrfFieldValueDao.remove(fieldValue);
		fieldValue.setValue(null);
		value.getSelectionValues().clear();
		inputFieldValueDao.remove(value);
		if (logProband) {
			logSystemMessage(listEntry.getProband(), fieldValueVO.getListEntry().getTrial(), now, modifiedUser, SystemMessageCodes.ECRF_FIELD_VALUE_DELETED, fieldValueVO,
					null, journalEntryDao);
		}
		if (logTrial) {
			logSystemMessage(listEntry.getTrial(), fieldValueVO.getListEntry().getProband(), now, modifiedUser, SystemMessageCodes.ECRF_FIELD_VALUE_DELETED, fieldValueVO, null,
					journalEntryDao);
		}
		return fieldValueVO;
	}

	public static void removeEcrfStatusEntry(ECRFStatusEntry ecrfStatusEntry, boolean deleteCascade,
			SignatureDao signatureDao,
			ECRFStatusEntryDao ecrfStatusEntryDao,
			NotificationDao notificationDao,
			NotificationRecipientDao notificationRecipientDao) throws Exception {
		if (deleteCascade) {
			Iterator<Signature> signaturesIt = ecrfStatusEntry.getSignatures().iterator();
			while (signaturesIt.hasNext()) {
				Signature signature = signaturesIt.next();
				signature.setEcrfStatusEntry(null);
				signatureDao.remove(signature);
			}
			ecrfStatusEntry.getSignatures().clear();
			removeNotifications(ecrfStatusEntry.getNotifications(), notificationDao, notificationRecipientDao);
		}
		ecrfStatusEntry.setEcrf(null);
		ecrfStatusEntry.setListEntry(null);
		Visit visit = ecrfStatusEntry.getVisit();
		if (visit != null) {
			removeFromInverseCollection(visit.getEcrfStatusEntries(), ecrfStatusEntry);
		}
		ecrfStatusEntryDao.remove(ecrfStatusEntry);
	}

	/**
	 * Removes an element from the inverse ("many") side collection of a one-to-many association,
	 * without loading the collection if it is not initialized yet.
	 * <p>
	 * The collection is inverse, so removing from it writes no SQL. It only keeps the in-memory
	 * collection and its 2nd level cache entry in line with the deleted element. Removing from an
	 * uninitialized Hibernate bag loads the whole collection first, which is very slow for large
	 * collections such as Visit.ecrfValues (all eCRF values of a visit across all probands).
	 * If the collection is not initialized, it is left alone and its 2nd level cache entry is evicted
	 * instead, so a stale cached collection cannot list the deleted element later. If the uninitialized
	 * collection holds queued additions of this session, it is initialized and the element removed as before.
	 * <p>
	 * The cache entry is evicted right away and once more after the transaction commits, because another
	 * session could load and cache the collection with the not yet committed delete in between.
	 * <p>
	 * Only use it if the collection is not iterated later in the same session: a later initialization
	 * runs no flush, so it could still list the deleted element.
	 */
	public static <E> boolean removeFromInverseCollection(Collection<E> collection, E element) {
		if (collection == null) {
			return false;
		}
		if (Hibernate.isInitialized(collection)) {
			return collection.remove(element);
		}
		if (collection instanceof AbstractPersistentCollection) {
			AbstractPersistentCollection persistentCollection = (AbstractPersistentCollection) collection;
			if (persistentCollection.hasQueuedOperations()) {
				return collection.remove(element);
			}
			SharedSessionContractImplementor session = persistentCollection.getSession();
			if (session != null && persistentCollection.getRole() != null && persistentCollection.getKey() != null) {
				evictCollectionCache(session.getFactory(), persistentCollection.getRole(), persistentCollection.getKey());
			}
		}
		return false;
	}

	private static final Object EVICT_COLLECTIONS_AFTER_COMMIT_KEY = new Object();

	private static void evictCollectionCache(final SessionFactory sessionFactory, String role, Object key) {
		sessionFactory.getCache().evictCollectionData(role, key);
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			@SuppressWarnings("unchecked")
			Map<String, Object[]> pending = (Map<String, Object[]>) TransactionSynchronizationManager.getResource(EVICT_COLLECTIONS_AFTER_COMMIT_KEY);
			if (pending == null) {
				final Map<String, Object[]> evictions = new LinkedHashMap<String, Object[]>();
				TransactionSynchronizationManager.bindResource(EVICT_COLLECTIONS_AFTER_COMMIT_KEY, evictions);
				TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

					@Override
					public void afterCommit() {
						Iterator<Object[]> it = evictions.values().iterator();
						while (it.hasNext()) {
							Object[] eviction = it.next();
							sessionFactory.getCache().evictCollectionData((String) eviction[0], (Serializable) eviction[1]);
						}
					}

					@Override
					public void afterCompletion(int status) {
						TransactionSynchronizationManager.unbindResourceIfPossible(EVICT_COLLECTIONS_AFTER_COMMIT_KEY);
					}
				});
				pending = evictions;
			}
			pending.put(role + "#" + key, new Object[] { role, key });
		}
	}

	public static void removeInquiry(Inquiry inquiry, boolean deleteCascade, boolean checkProbandLocked, Timestamp now, User user,
			boolean logTrial,
			boolean logProband,
			InquiryValueDao inquiryValueDao,
			InputFieldValueDao inputFieldValueDao,
			JournalEntryDao journalEntryDao,
			InquiryDao inquiryDao) throws Exception {
		if (deleteCascade) {
			Iterator<InquiryValue> inquiryValuesIt = inquiry.getInquiryValues().iterator();
			while (inquiryValuesIt.hasNext()) {
				InquiryValue inquiryValue = inquiryValuesIt.next();
				Proband proband = inquiryValue.getProband();
				if (checkProbandLocked) {
					checkProbandLocked(proband);
				}
				proband.removeInquiryValues(inquiryValue);
				removeInquiryValue(inquiryValue, now, user,
						logTrial && Settings.getBoolean(SettingCodes.LOG_INQUIRY_VALUE_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_INQUIRY_VALUE_TRIAL),
						logProband && Settings.getBoolean(SettingCodes.LOG_INQUIRY_VALUE_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_INQUIRY_VALUE_PROBAND), inputFieldValueDao,
						inquiryValueDao,
						journalEntryDao);
			}
			inquiry.getInquiryValues().clear();
		}
		inquiry.setTrial(null);
		inquiry.setField(null);
		inquiryDao.remove(inquiry);
	}

	public static void removeInquiryValue(InquiryValue inquiryValue, Timestamp now, User modifiedUser,
			boolean logTrial,
			boolean logProband,
			InputFieldValueDao inputFieldValueDao,
			InquiryValueDao inquiryValueDao,
			JournalEntryDao journalEntryDao) throws Exception {
		InputFieldValue value = inquiryValue.getValue();
		Proband proband = inquiryValue.getProband();
		Inquiry inquiry = inquiryValue.getInquiry();
		InquiryValueOutVO inquiryValueVO = null;
		if (logProband || logTrial) {
			inquiryValueVO = inquiryValueDao.toInquiryValueOutVO(inquiryValue);
		}
		inquiryValue.setProband(null);
		inquiryValue.setInquiry(null);
		inquiryValueDao.remove(inquiryValue);
		inquiryValue.setValue(null);
		value.getSelectionValues().clear();
		inputFieldValueDao.remove(value);
		if (logProband) {
			logSystemMessage(proband, inquiryValueVO.getInquiry().getTrial(), now, modifiedUser, SystemMessageCodes.INQUIRY_VALUE_DELETED, inquiryValueVO, null, journalEntryDao);
		}
		if (logTrial) {
			logSystemMessage(inquiry.getTrial(), inquiryValueVO.getProband(), now, modifiedUser, SystemMessageCodes.INQUIRY_VALUE_DELETED, inquiryValueVO, null,
					journalEntryDao);
		}
	}

	public static void removeNotifications(Collection<Notification> notificationsToRemove, NotificationDao notificationDao, NotificationRecipientDao notificationRecipientDao)
			throws Exception {
		Iterator<Notification> notificationsToRemoveIt = notificationsToRemove.iterator();
		while (notificationsToRemoveIt.hasNext()) {
			Notification notification = notificationsToRemoveIt.next();
			MaintenanceScheduleItem maintenanceScheduleItem = notification.getMaintenanceScheduleItem();
			InventoryStatusEntry inventoryStatusEntry = notification.getInventoryStatusEntry();
			InventoryBooking inventoryBooking = notification.getInventoryBooking();
			StaffStatusEntry staffStatusEntry = notification.getStaffStatusEntry();
			DutyRosterTurn dutyRosterTurn = notification.getDutyRosterTurn();
			ProbandStatusEntry probandStatusEntry = notification.getProbandStatusEntry();
			VisitScheduleItem visitScheduleItem = notification.getVisitScheduleItem();
			Course course = notification.getCourse();
			CourseParticipationStatusEntry courseParticipationStatusEntry = notification.getCourseParticipationStatusEntry();
			TimelineEvent timelineEvent = notification.getTimelineEvent();
			Proband proband = notification.getProband();
			Password password = notification.getPassword();
			Trial trial = notification.getTrial();
			ECRFStatusEntry ecrfStatusEntry = notification.getEcrfStatusEntry();
			ECRFFieldStatusEntry ecrfFieldStatusEntry = notification.getEcrfFieldStatusEntry();
			Staff staff = notification.getStaff();
			User user = notification.getUser();
			if (maintenanceScheduleItem != null) {
				Collection<Notification> notifications = maintenanceScheduleItem.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setMaintenanceScheduleItem(null);
			}
			if (inventoryStatusEntry != null) {
				Collection<Notification> notifications = inventoryStatusEntry.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setInventoryStatusEntry(null);
			}
			if (inventoryBooking != null) {
				Collection<Notification> notifications = inventoryBooking.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setInventoryBooking(null);
			}
			if (staffStatusEntry != null) {
				Collection<Notification> notifications = staffStatusEntry.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setStaffStatusEntry(null);
			}
			if (dutyRosterTurn != null) {
				Collection<Notification> notifications = dutyRosterTurn.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setDutyRosterTurn(null);
			}
			if (probandStatusEntry != null) {
				Collection<Notification> notifications = probandStatusEntry.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setProbandStatusEntry(null);
			}
			if (visitScheduleItem != null) {
				Collection<Notification> notifications = visitScheduleItem.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setVisitScheduleItem(null);
			}
			if (course != null) {
				Collection<Notification> notifications = course.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setCourse(null);
			}
			if (courseParticipationStatusEntry != null) {
				Collection<Notification> notifications = courseParticipationStatusEntry.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setCourseParticipationStatusEntry(null);
			}
			if (timelineEvent != null) {
				Collection<Notification> notifications = timelineEvent.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setTimelineEvent(null);
			}
			if (proband != null) {
				Collection<Notification> notifications = proband.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setProband(null);
			}
			if (password != null) {
				Collection<Notification> notifications = password.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setPassword(null);
			}
			if (trial != null) {
				Collection<Notification> notifications = trial.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setTrial(null);
			}
			if (ecrfStatusEntry != null) {
				Collection<Notification> notifications = ecrfStatusEntry.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setEcrfStatusEntry(null);
			}
			if (ecrfFieldStatusEntry != null) {
				Collection<Notification> notifications = ecrfFieldStatusEntry.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setEcrfFieldStatusEntry(null);
			}
			if (staff != null) {
				Collection<Notification> notifications = staff.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setStaff(null);
			}
			if (user != null) {
				Collection<Notification> notifications = user.getNotifications();
				if (!notificationsToRemove.equals(notifications)) {
					notifications.remove(notification);
				}
				notification.setUser(null);
			}
			Iterator<NotificationRecipient> recipientsIt = notification.getRecipients().iterator();
			while (recipientsIt.hasNext()) {
				NotificationRecipient recipient = recipientsIt.next();
				recipient.setStaff(null);
				recipient.setNotification(null);
				notificationRecipientDao.remove(recipient);
			}
			notification.getRecipients().clear();
			notificationDao.remove(notification);
		}
		notificationsToRemove.clear();
	}

	/**
	 * Locks what removeProband changes, top-down: the trials of the proband's money transfers, trial participations and inquiry values (like their writes),
	 * the parents (like updating a parent, which locks it before its children), the proband itself, then its children. Each group by id.
	 * The proband, the trials and the trial participations are re-read under the lock (for checkProbandRandomizationLocked).
	 */
	public static void lockProbandRemoval(Proband proband, ProbandDao probandDao, TrialDao trialDao, ProbandListEntryDao probandListEntryDao) {
		TreeMap<Long, Trial> trials = new TreeMap<Long, Trial>();
		Iterator<MoneyTransfer> moneyTransfersIt = proband.getMoneyTransfers().iterator();
		while (moneyTransfersIt.hasNext()) {
			Trial trial = moneyTransfersIt.next().getTrial();
			if (trial != null) {
				trials.put(trial.getId(), trial);
			}
		}
		Iterator<ProbandListEntry> trialParticipationsIt = proband.getTrialParticipations().iterator();
		while (trialParticipationsIt.hasNext()) {
			Trial trial = trialParticipationsIt.next().getTrial();
			trials.put(trial.getId(), trial);
		}
		Iterator<InquiryValue> inquiryValuesIt = proband.getInquiryValues().iterator();
		while (inquiryValuesIt.hasNext()) {
			Trial trial = inquiryValuesIt.next().getInquiry().getTrial();
			trials.put(trial.getId(), trial);
		}
		Iterator<Trial> trialsIt = trials.values().iterator();
		while (trialsIt.hasNext()) {
			trialDao.refresh(trialsIt.next(), LockMode.PESSIMISTIC_WRITE);
		}
		trialParticipationsIt = proband.getTrialParticipations().iterator();
		while (trialParticipationsIt.hasNext()) {
			probandListEntryDao.refresh(trialParticipationsIt.next());
		}
		lockProbands(proband.getParents(), probandDao);
		probandDao.refresh(proband, LockMode.PESSIMISTIC_WRITE);
		lockProbands(proband.getChildren(), probandDao);
	}

	/**
	 * Locks and re-reads input fields by id. Value saves check each value under its input field's lock; locking them up front by id keeps saves of different
	 * trials or eCRFs sharing input fields from deadlocking, as the values come in no particular order.
	 */
	public static void lockInputFields(Collection<InputField> inputFields, InputFieldDao inputFieldDao) {
		TreeMap<Long, InputField> inputFieldMap = new TreeMap<Long, InputField>();
		Iterator<InputField> it = inputFields.iterator();
		while (it.hasNext()) {
			InputField inputField = it.next();
			inputFieldMap.put(inputField.getId(), inputField);
		}
		Iterator<InputField> inputFieldsIt = inputFieldMap.values().iterator();
		while (inputFieldsIt.hasNext()) {
			inputFieldDao.refresh(inputFieldsIt.next(), LockMode.PESSIMISTIC_WRITE); // re-read: the checks use the field settings
		}
	}

	/**
	 * The lock a value save holds on an input field: shared (FOR SHARE), so saves of the same input field for different subjects do not wait for each
	 * other, while input field and eCRF/inquiry/attribute changes, which lock it exclusively, still wait for them and vice versa. Learning autocomplete
	 * fields are locked exclusively, as a save may add the text as a selection set value after checking it does not exist yet.
	 */
	public static LockMode getInputFieldValueLockMode(InputField inputField) {
		return InputFieldType.AUTOCOMPLETE.equals(inputField.getFieldType()) && inputField.getLearn() ? LockMode.PESSIMISTIC_WRITE : LockMode.PESSIMISTIC_READ;
	}

	/**
	 * Locks the input fields of a value save by id (see getInputFieldValueLockMode), then re-reads them, as the value checks use their settings.
	 * Refuses like a concurrent modification if one became a learning autocomplete field while waiting, instead of upgrading its shared lock.
	 */
	public static void lockInputFieldsForValues(Collection<InputField> inputFields, InputFieldDao inputFieldDao) throws ServiceException {
		TreeMap<Long, InputField> inputFieldMap = new TreeMap<Long, InputField>();
		Iterator<InputField> it = inputFields.iterator();
		while (it.hasNext()) {
			InputField inputField = it.next();
			inputFieldMap.put(inputField.getId(), inputField);
		}
		Iterator<InputField> inputFieldsIt = inputFieldMap.values().iterator();
		while (inputFieldsIt.hasNext()) {
			InputField inputField = inputFieldsIt.next();
			LockMode lockMode = getInputFieldValueLockMode(inputField);
			inputFieldDao.lock(inputField, lockMode); // session.lock maps PESSIMISTIC_READ to "for share"
			inputFieldDao.refresh(inputField);
			if (!lockMode.equals(getInputFieldValueLockMode(inputField))) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_WAS_MODIFIED_SINCE, inputField.getModifiedUser().getName());
			}
		}
	}

	private static void lockProbands(Collection<Proband> probands, ProbandDao probandDao) {
		TreeMap<Long, Proband> probandMap = new TreeMap<Long, Proband>();
		Iterator<Proband> it = probands.iterator();
		while (it.hasNext()) {
			Proband proband = it.next();
			probandMap.put(proband.getId(), proband);
		}
		Iterator<Proband> probandsIt = probandMap.values().iterator();
		while (probandsIt.hasNext()) {
			probandDao.lock(probandsIt.next(), LockMode.PESSIMISTIC_WRITE);
		}
	}

	public static void removeProband(Proband proband, ProbandOutVO result, boolean deleteCascade,
			User user,
			Timestamp now,
			ProbandDao probandDao,
			ProbandContactParticularsDao probandContactParticularsDao,
			AnimalContactParticularsDao animalContactParticularsDao,
			JournalEntryDao journalEntryDao,
			NotificationDao notificationDao,
			NotificationRecipientDao notificationRecipientDao,
			ProbandTagValueDao probandTagValueDao,
			ProbandContactDetailValueDao probandContactDetailValueDao,
			ProbandAddressDao probandAddressDao,
			ProbandStatusEntryDao probandStatusEntryDao,
			DiagnosisDao diagnosisDao,
			ProcedureDao procedureDao,
			MedicationDao medicationDao,
			InventoryBookingDao inventoryBookingDao,
			MoneyTransferDao moneyTransferDao,
			BankAccountDao bankAccountDao,
			ProbandListStatusEntryDao probandListStatusEntryDao,
			ProbandListEntryDao probandListEntryDao,
			ProbandListEntryTagValueDao probandListEntryTagValueDao,
			InputFieldValueDao inputFieldValueDao,
			InquiryValueDao inquiryValueDao,
			ECRFFieldValueDao ecrfFieldValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao,
			SignatureDao signatureDao,
			ECRFStatusEntryDao ecrfStatusEntryDao,
			MassMailRecipientDao massMailRecipientDao,
			JobDao jobDao,
			FileDao fileDao) throws Exception {
		if (deleteCascade) {
			boolean checkTrialLocked = Settings.getBoolean(SettingCodes.REMOVE_PROBAND_CHECK_TRIAL_LOCKED, Bundle.SETTINGS,
					DefaultSettings.REMOVE_PROBAND_CHECK_TRIAL_LOCKED);
			Iterator<ProbandTagValue> tagValuesIt = proband.getTagValues().iterator();
			while (tagValuesIt.hasNext()) {
				ProbandTagValue tagValue = tagValuesIt.next();
				tagValue.setProband(null);
				probandTagValueDao.remove(tagValue);
			}
			proband.getTagValues().clear();
			Iterator<ProbandContactDetailValue> contactDetailValuesIt = proband.getContactDetailValues().iterator();
			while (contactDetailValuesIt.hasNext()) {
				ProbandContactDetailValue contactDetailValue = contactDetailValuesIt.next();
				contactDetailValue.setProband(null);
				probandContactDetailValueDao.remove(contactDetailValue);
			}
			proband.getContactDetailValues().clear();
			Iterator<ProbandAddress> addressesIt = proband.getAddresses().iterator();
			while (addressesIt.hasNext()) {
				ProbandAddress address = addressesIt.next();
				address.setProband(null);
				probandAddressDao.remove(address);
			}
			proband.getAddresses().clear();
			Iterator<ProbandStatusEntry> statusEntriesIt = proband.getStatusEntries().iterator();
			while (statusEntriesIt.hasNext()) {
				ProbandStatusEntry statusEntry = statusEntriesIt.next();
				statusEntry.setProband(null);
				removeNotifications(statusEntry.getNotifications(), notificationDao, notificationRecipientDao);
				probandStatusEntryDao.remove(statusEntry);
			}
			proband.getStatusEntries().clear();
			Iterator<Medication> medicationsIt = proband.getMedications().iterator();
			while (medicationsIt.hasNext()) {
				Medication medication = medicationsIt.next();
				medication.setProband(null);
				Diagnosis diagnosis = medication.getDiagnosis();
				if (diagnosis != null) {
					diagnosis.removeMedications(medication);
					medication.setDiagnosis(null);
				}
				Procedure procedure = medication.getProcedure();
				if (procedure != null) {
					procedure.removeMedications(medication);
					medication.setProcedure(null);
				}
				medicationDao.remove(medication);
			}
			proband.getMedications().clear();
			Iterator<Diagnosis> diagnosesIt = proband.getDiagnoses().iterator();
			while (diagnosesIt.hasNext()) {
				Diagnosis diagnosis = diagnosesIt.next();
				AlphaId alphaId = diagnosis.getCode();
				alphaId.removeDiagnoses(diagnosis);
				diagnosis.setCode(null);
				diagnosis.setProband(null);
				diagnosisDao.remove(diagnosis);
			}
			proband.getDiagnoses().clear();
			Iterator<Procedure> proceduresIt = proband.getProcedures().iterator();
			while (proceduresIt.hasNext()) {
				Procedure procedure = proceduresIt.next();
				OpsCode opsCode = procedure.getCode();
				opsCode.removeProcedures(procedure);
				procedure.setCode(null);
				procedure.setProband(null);
				procedureDao.remove(procedure);
			}
			proband.getProcedures().clear();
			Iterator<InventoryBooking> bookingsIt = proband.getInventoryBookings().iterator();
			while (bookingsIt.hasNext()) {
				InventoryBooking booking = bookingsIt.next();
				InventoryBookingOutVO original = inventoryBookingDao.toInventoryBookingOutVO(booking);
				booking.setProband(null);
				CoreUtil.modifyVersion(booking, booking.getVersion(), now, user == null ? proband.getModifiedUser() : user); // if deleted by job...
				inventoryBookingDao.update(booking);
				InventoryBookingOutVO bookingVO = inventoryBookingDao.toInventoryBookingOutVO(booking);
				logSystemMessage(booking.getInventory(), result, now, user, SystemMessageCodes.PROBAND_DELETED_BOOKING_UPDATED, bookingVO, original, journalEntryDao);
			}
			proband.getInventoryBookings().clear();
			Iterator<MoneyTransfer> moneyTransfersIt = proband.getMoneyTransfers().iterator();
			while (moneyTransfersIt.hasNext()) {
				MoneyTransfer moneyTransfer = moneyTransfersIt.next();
				Trial trial = moneyTransfer.getTrial();
				if (trial != null) {
					if (checkTrialLocked) {
						checkTrialLocked(trial);
					}
					MoneyTransferOutVO moneyTransferVO = moneyTransferDao.toMoneyTransferOutVO(moneyTransfer);
					logSystemMessage(trial, result, now, user, SystemMessageCodes.PROBAND_DELETED_MONEY_TRANSFER_DELETED, moneyTransferVO, null, journalEntryDao);
					trial.removePayoffs(moneyTransfer);
					moneyTransfer.setTrial(null);
				}
				moneyTransfer.setProband(null);
				BankAccount bankAccount = moneyTransfer.getBankAccount();
				if (bankAccount != null) {
					bankAccount.removeMoneyTransfers(moneyTransfer);
					moneyTransfer.setBankAccount(null);
				}
				moneyTransferDao.remove(moneyTransfer);
			}
			proband.getMoneyTransfers().clear();
			Iterator<BankAccount> bankAccountIt = proband.getBankAccounts().iterator();
			while (bankAccountIt.hasNext()) {
				BankAccount bankAccount = bankAccountIt.next();
				bankAccount.setProband(null);
				bankAccountDao.remove(bankAccount);
			}
			proband.getBankAccounts().clear();
			Iterator<ProbandListEntry> trialParticipationsIt = proband.getTrialParticipations().iterator();
			while (trialParticipationsIt.hasNext()) {
				ProbandListEntry probandListEntry = trialParticipationsIt.next();
				Trial trial = probandListEntry.getTrial();
				if (checkTrialLocked) {
					checkTrialLocked(trial);
				}
				removeFromInverseCollection(trial.getProbandListEntries(), probandListEntry);
				ProbandGroup group = probandListEntry.getGroup();
				if (group != null) {
					removeFromInverseCollection(group.getProbandListEntries(), probandListEntry);
				}
				removeProbandListEntry(probandListEntry, true, now, user, true, false, probandListStatusEntryDao, probandListEntryTagValueDao, ecrfFieldValueDao,
						ecrfFieldStatusEntryDao, signatureDao,
						ecrfStatusEntryDao, inputFieldValueDao, journalEntryDao,
						probandListEntryDao, notificationDao, notificationRecipientDao);
			}
			proband.getTrialParticipations().clear();
			Iterator<InquiryValue> inquiryValuesIt = proband.getInquiryValues().iterator();
			while (inquiryValuesIt.hasNext()) {
				InquiryValue inquiryValue = inquiryValuesIt.next();
				Inquiry inquiry = inquiryValue.getInquiry();
				if (checkTrialLocked) {
					checkTrialLocked(inquiry.getTrial());
				}
				removeFromInverseCollection(inquiry.getInquiryValues(), inquiryValue);
				removeInquiryValue(inquiryValue, now, user, Settings.getBoolean(SettingCodes.LOG_INQUIRY_VALUE_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_INQUIRY_VALUE_TRIAL),
						false, inputFieldValueDao, inquiryValueDao, journalEntryDao);
			}
			proband.getInquiryValues().clear();
			boolean keepSentMassMailRecipients = Settings.getBoolean(SettingCodes.REMOVE_PROBAND_KEEP_SENT_MASS_MAIL_RECIPIENTS, Bundle.SETTINGS,
					DefaultSettings.REMOVE_PROBAND_KEEP_SENT_MASS_MAIL_RECIPIENTS);
			Iterator<MassMailRecipient> massMailReceiptsIt = proband.getMassMailReceipts().iterator();
			while (massMailReceiptsIt.hasNext()) {
				MassMailRecipient recipient = massMailReceiptsIt.next();
				massMailRecipientDao.lock(recipient, LockMode.PESSIMISTIC_WRITE);
				MassMailRecipientOutVO original = massMailRecipientDao.toMassMailRecipientOutVO(recipient);
				MassMail massMail = recipient.getMassMail();
				if (recipient.isSent() && keepSentMassMailRecipients) {
					recipient.setProband(null);
					CoreUtil.modifyVersion(recipient, recipient.getVersion(), now, user == null ? proband.getModifiedUser() : user);
					massMailRecipientDao.update(recipient);
					MassMailRecipientOutVO recipientVO = massMailRecipientDao.toMassMailRecipientOutVO(recipient);
					logSystemMessage(massMail, result, now, user, SystemMessageCodes.PROBAND_DELETED_MASS_MAIL_RECIPIENT_UPDATED, recipientVO, original, journalEntryDao);
				} else {
					logSystemMessage(massMail, result, now, user, SystemMessageCodes.PROBAND_DELETED_MASS_MAIL_RECIPIENT_DELETED, original, null, journalEntryDao);
					massMail.removeRecipients(recipient);
					recipient.setMassMail(null);
					recipient.setProband(null);
					massMailRecipientDao.remove(recipient);
				}
			}
			proband.getMassMailReceipts().clear();
			Iterator<Job> jobsIt = proband.getJobs().iterator();
			while (jobsIt.hasNext()) {
				Job job = jobsIt.next();
				job.setProband(null);
				jobDao.remove(job);
			}
			proband.getJobs().clear();
			Iterator<JournalEntry> journalEntriesIt = proband.getJournalEntries().iterator();
			while (journalEntriesIt.hasNext()) {
				JournalEntry journalEntry = journalEntriesIt.next();
				journalEntry.setProband(null);
				journalEntryDao.remove(journalEntry);
			}
			proband.getJournalEntries().clear();
			Iterator<File> filesIt = proband.getFiles().iterator();
			while (filesIt.hasNext()) {
				File file = filesIt.next();
				file.setProband(null);
				fileDao.remove(file);
			}
			proband.getFiles().clear();
			removeNotifications(proband.getNotifications(), notificationDao, notificationRecipientDao);
		}
		Iterator<Proband> childrenIt = proband.getChildren().iterator();
		while (childrenIt.hasNext()) {
			Proband child = childrenIt.next();
			child.removeParents(proband);
			CoreUtil.modifyVersion(child, child.getVersion(), now, user);
			probandDao.update(child);
			logSystemMessage(child, result, now, user, SystemMessageCodes.PROBAND_DELETED_PARENT_REMOVED, result, null, journalEntryDao);
		}
		proband.getChildren().clear();
		Iterator<Proband> parentsIt = proband.getParents().iterator();
		while (parentsIt.hasNext()) {
			Proband parent = parentsIt.next();
			parent.removeChildren(proband);
			probandDao.update(parent);
		}
		proband.getParents().clear();
		Staff physician = proband.getPhysician();
		if (physician != null) {
			logSystemMessage(physician, result, now, user, SystemMessageCodes.PROBAND_DELETED_PATIENT_REMOVED, result, null, journalEntryDao);
			physician.removePatients(proband);
			proband.setPhysician(null);
		}
		ProbandContactParticulars personParticulars = proband.getPersonParticulars();
		AnimalContactParticulars animalParticulars = proband.getAnimalParticulars();
		probandDao.remove(proband);
		if (personParticulars != null) {
			probandContactParticularsDao.remove(personParticulars);
		}
		if (animalParticulars != null) {
			animalContactParticularsDao.remove(animalParticulars);
		}
		logSystemMessage(user, result, now, user, SystemMessageCodes.PROBAND_DELETED, result, null, journalEntryDao);
	}

	public static void removeProbandListEntry(ProbandListEntry probandListEntry, boolean deleteCascade, Timestamp now, User user,
			boolean logTrial,
			boolean logProband,
			ProbandListStatusEntryDao probandListStatusEntryDao,
			ProbandListEntryTagValueDao probandListEntryTagValueDao,
			ECRFFieldValueDao ecrfFieldValueDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao,
			SignatureDao signatureDao,
			ECRFStatusEntryDao ecrfStatusEntryDao,
			InputFieldValueDao inputFieldValueDao,
			JournalEntryDao journalEntryDao,
			ProbandListEntryDao probandListEntryDao,
			NotificationDao notificationDao,
			NotificationRecipientDao notificationRecipientDao) throws Exception {
		if (deleteCascade) {
			Proband proband = probandListEntry.getProband();
			Trial trial = probandListEntry.getTrial();
			probandListEntry.setLastStatus(null);
			probandListEntryDao.update(probandListEntry);
			Iterator<ProbandListStatusEntry> statusEntriesIt = probandListEntry.getStatusEntries().iterator();
			while (statusEntriesIt.hasNext()) {
				ProbandListStatusEntry statusEntry = statusEntriesIt.next();
				ProbandListStatusEntryOutVO probandListStatusEntryVO = probandListStatusEntryDao.toProbandListStatusEntryOutVO(statusEntry);
				logSystemMessage(proband, probandListStatusEntryVO.getListEntry().getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_STATUS_ENTRY_DELETED,
						probandListStatusEntryVO, null, journalEntryDao);
				logSystemMessage(trial, probandListStatusEntryVO.getListEntry().getProband(), now, user, SystemMessageCodes.PROBAND_LIST_STATUS_ENTRY_DELETED,
						probandListStatusEntryVO, null, journalEntryDao);
				Iterator<VisitScheduleItem> visitScheduleItemsIt = statusEntry.getVisitScheduleItems().iterator();
				while (visitScheduleItemsIt.hasNext()) {
					VisitScheduleItem visitScheduleItem = visitScheduleItemsIt.next();
					visitScheduleItem.removeProbandListStatusEntries(statusEntry);
					//visitScheduleItemDao.update(visitScheduleItem);
				}
				statusEntry.getVisitScheduleItems().clear();
				statusEntry.setListEntry(null);
				probandListStatusEntryDao.remove(statusEntry);
			}
			probandListEntry.getStatusEntries().clear();
			Iterator<ECRFStatusEntry> ecrfStatusEntriesIt = probandListEntry.getEcrfStatusEntries().iterator();
			while (ecrfStatusEntriesIt.hasNext()) {
				ECRFStatusEntry statusEntry = ecrfStatusEntriesIt.next();
				removeFromInverseCollection(statusEntry.getEcrf().getEcrfStatusEntries(), statusEntry);
				removeEcrfStatusEntry(statusEntry, true, signatureDao, ecrfStatusEntryDao, notificationDao, notificationRecipientDao);
			}
			probandListEntry.getEcrfStatusEntries().clear();
			Iterator<ProbandListEntryTagValue> tagValuesIt = probandListEntry.getTagValues().iterator();
			while (tagValuesIt.hasNext()) {
				ProbandListEntryTagValue tagValue = tagValuesIt.next();
				removeFromInverseCollection(tagValue.getTag().getTagValues(), tagValue);
				removeProbandListEntryTagValue(tagValue, now, user,
						logTrial && Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL, Bundle.SETTINGS,
								DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL),
						logProband && Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND, Bundle.SETTINGS,
								DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND),
						inputFieldValueDao,
						probandListEntryTagValueDao, journalEntryDao);
			}
			probandListEntry.getTagValues().clear();
			Iterator<ECRFFieldValue> ecrfValuesIt = probandListEntry.getEcrfValues().iterator();
			while (ecrfValuesIt.hasNext()) {
				ECRFFieldValue fieldValue = ecrfValuesIt.next();
				removeFromInverseCollection(fieldValue.getEcrfField().getFieldValues(), fieldValue);
				removeEcrfFieldValue(fieldValue, now, user,
						logTrial && Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_VALUE_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_VALUE_TRIAL),
						logProband && Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_VALUE_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_VALUE_PROBAND),
						inputFieldValueDao,
						ecrfFieldValueDao, journalEntryDao);
			}
			probandListEntry.getEcrfValues().clear();
			Iterator<ECRFFieldStatusEntry> ecrfFieldStatusEntriesIt = probandListEntry.getEcrfFieldStatusEntries().iterator();
			while (ecrfFieldStatusEntriesIt.hasNext()) {
				ECRFFieldStatusEntry fieldStatus = ecrfFieldStatusEntriesIt.next();
				removeFromInverseCollection(fieldStatus.getEcrfField().getEcrfFieldStatusEntries(), fieldStatus);
				removeEcrfFieldStatusEntry(fieldStatus, now, user,
						logTrial && Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL),
						logProband && Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND),
						ecrfFieldStatusEntryDao, journalEntryDao, notificationDao, notificationRecipientDao);
			}
			probandListEntry.getEcrfFieldStatusEntries().clear();
		}
		probandListEntry.setProband(null);
		probandListEntry.setTrial(null);
		probandListEntry.setGroup(null);
		probandListEntryDao.remove(probandListEntry);
	}

	public static void removeProbandListEntryTag(ProbandListEntryTag probandListEntryTag, boolean deleteCascade, boolean checkProbandLocked, Timestamp now, User user,
			boolean logTrial,
			boolean logProband,
			ProbandListEntryTagValueDao probandListEntryTagValueDao,
			InputFieldValueDao inputFieldValueDao,
			JournalEntryDao journalEntryDao,
			ProbandListEntryTagDao probandListEntryTagDao,
			VisitScheduleItemDao visitScheduleItemDao) throws Exception {
		if (deleteCascade) {
			Iterator<VisitScheduleItem> visitScheduleItemsIt = probandListEntryTag.getStartDates().iterator();
			while (visitScheduleItemsIt.hasNext()) {
				VisitScheduleItem visitScheduleItem = visitScheduleItemsIt.next();
				VisitScheduleItemOutVO original = null;
				if (logTrial) {
					original = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
				}
				visitScheduleItem.setStartTag(null);
				visitScheduleItem.setMode(VisitScheduleDateMode.STALE);
				CoreUtil.modifyVersion(visitScheduleItem, visitScheduleItem.getVersion(), now, user);
				visitScheduleItemDao.update(visitScheduleItem);
				if (logTrial) {
					VisitScheduleItemOutVO result = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
					logSystemMessage(probandListEntryTag.getTrial(), original.getTrial(), now, user,
							SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_DELETED_VISIT_SCHEDULE_ITEM_UPDATED, result, original,
							journalEntryDao);
				}
			}
			probandListEntryTag.getStartDates().clear();
			visitScheduleItemsIt = probandListEntryTag.getStopDates().iterator();
			while (visitScheduleItemsIt.hasNext()) {
				VisitScheduleItem visitScheduleItem = visitScheduleItemsIt.next();
				VisitScheduleItemOutVO original = null;
				if (logTrial) {
					original = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
				}
				visitScheduleItem.setStopTag(null);
				visitScheduleItem.setMode(VisitScheduleDateMode.STALE);
				CoreUtil.modifyVersion(visitScheduleItem, visitScheduleItem.getVersion(), now, user);
				visitScheduleItemDao.update(visitScheduleItem);
				if (logTrial) {
					VisitScheduleItemOutVO result = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
					logSystemMessage(probandListEntryTag.getTrial(), original.getTrial(), now, user,
							SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_DELETED_VISIT_SCHEDULE_ITEM_UPDATED, result, original,
							journalEntryDao);
				}
			}
			probandListEntryTag.getStopDates().clear();
			Iterator<ProbandListEntryTagValue> tagValuesIt = probandListEntryTag.getTagValues().iterator();
			while (tagValuesIt.hasNext()) {
				ProbandListEntryTagValue tagValue = tagValuesIt.next();
				ProbandListEntry listEntry = tagValue.getListEntry();
				if (checkProbandLocked) {
					checkProbandLocked(listEntry.getProband());
				}
				listEntry.removeTagValues(tagValue);
				removeProbandListEntryTagValue(tagValue, now, user,
						logTrial && Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL, Bundle.SETTINGS,
								DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL),
						logProband && Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND, Bundle.SETTINGS,
								DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND),
						inputFieldValueDao,
						probandListEntryTagValueDao, journalEntryDao);
			}
			probandListEntryTag.getTagValues().clear();
		}
		probandListEntryTag.setTrial(null);
		probandListEntryTag.setField(null);
		probandListEntryTagDao.remove(probandListEntryTag);
	}

	public static void removeProbandListEntryTagValue(ProbandListEntryTagValue tagValue, Timestamp now, User modifiedUser,
			boolean logTrial,
			boolean logProband,
			InputFieldValueDao inputFieldValueDao,
			ProbandListEntryTagValueDao probandListEntryTagValueDao,
			JournalEntryDao journalEntryDao) throws Exception {
		InputFieldValue value = tagValue.getValue();
		ProbandListEntry listEntry = tagValue.getListEntry();
		ProbandListEntryTagValueOutVO tagValueVO = null;
		if (logProband || logTrial) {
			tagValueVO = probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(tagValue);
		}
		tagValue.setListEntry(null);
		tagValue.setTag(null);
		probandListEntryTagValueDao.remove(tagValue);
		tagValue.setValue(null);
		value.getSelectionValues().clear();
		inputFieldValueDao.remove(value);
		if (logProband) {
			logSystemMessage(listEntry.getProband(), tagValueVO.getListEntry().getTrial(), now, modifiedUser, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_VALUE_DELETED,
					tagValueVO,
					null, journalEntryDao);
		}
		if (logTrial) {
			logSystemMessage(listEntry.getTrial(), tagValueVO.getListEntry().getProband(), now, modifiedUser, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_VALUE_DELETED, tagValueVO,
					null,
					journalEntryDao);
		}
	}

	public static void removeRandomizationListCode(RandomizationListCode randomizationListCode, boolean deleteCascade,
			RandomizationListCodeDao randomizationListCodeDao,
			RandomizationListCodeValueDao randomizationListCodeValueDao) throws Exception {
		if (deleteCascade) {
			Iterator<RandomizationListCodeValue> valuesIt = randomizationListCode.getValues().iterator();
			while (valuesIt.hasNext()) {
				RandomizationListCodeValue value = valuesIt.next();
				value.setCode(null);
				randomizationListCodeValueDao.remove(value);
			}
			randomizationListCode.getValues().clear();
		}
		randomizationListCode.setRandomizationList(null);
		randomizationListCode.setTrial(null);
		randomizationListCodeDao.remove(randomizationListCode);
	}

	public static void createRandomizationListCodes(StratificationRandomizationList randomizationList, Collection<RandomizationListCodeInVO> codes,
			boolean purge, Timestamp now, User user,
			RandomizationListCodeDao randomizationListCodeDao,
			RandomizationListCodeValueDao randomizationListCodeValueDao) throws Exception {
		if (codes != null) {
			HashMap<String, RandomizationListCode> originalCodes = new HashMap<String, RandomizationListCode>();
			Iterator<RandomizationListCode> randomizationListCodesIt = randomizationList.getRandomizationCodes().iterator();
			while (randomizationListCodesIt.hasNext()) {
				RandomizationListCode randomizationListCode = randomizationListCodesIt.next();
				if (purge) {
					removeRandomizationListCode(randomizationListCode, true,
							randomizationListCodeDao, randomizationListCodeValueDao);
				} else {
					originalCodes.put(randomizationListCode.getCode(), randomizationListCode);
				}
			}
			if (purge) {
				randomizationList.getRandomizationCodes().clear();
			}
			Iterator<RandomizationListCodeInVO> codesIt = codes.iterator();
			while (codesIt.hasNext()) {
				RandomizationListCodeInVO codeIn = codesIt.next();
				RandomizationListCode code;
				if (originalCodes.containsKey(codeIn.getCode())) {
					code = originalCodes.remove(codeIn.getCode());
					Iterator<RandomizationListCodeValue> valuesIt = code.getValues().iterator();
					while (valuesIt.hasNext()) {
						RandomizationListCodeValue value = valuesIt.next();
						value.setCode(null);
						randomizationListCodeValueDao.remove(value);
					}
					code.getValues().clear();
					randomizationListCodeDao.randomizationListCodeInVOToEntity(codeIn, code, true);
					CoreUtil.modifyVersion(code, code.getVersion(), now, user);
					randomizationListCodeDao.update(code);
				} else {
					code = randomizationListCodeDao.randomizationListCodeInVOToEntity(codeIn);
					code.setRandomizationList(randomizationList);
					randomizationList.addRandomizationCodes(code);
					CoreUtil.modifyVersion(code, now, user);
					code = randomizationListCodeDao.create(code);
				}
				Iterator<RandomizationListCodeValueVO> valuesIt = codeIn.getValues().iterator();
				while (valuesIt.hasNext()) {
					RandomizationListCodeValueVO valueIn = valuesIt.next();
					RandomizationListCodeValue value = randomizationListCodeValueDao.randomizationListCodeValueVOToEntity(valueIn);
					value.setCode(code);
					code.addValues(value);
					value = randomizationListCodeValueDao.create(value);
				}
			}
			if (!purge) {
				randomizationListCodesIt = originalCodes.values().iterator();
				while (randomizationListCodesIt.hasNext()) {
					RandomizationListCode randomizationListCode = randomizationListCodesIt.next();
					randomizationList.removeRandomizationCodes(randomizationListCode);
					removeRandomizationListCode(randomizationListCode, true,
							randomizationListCodeDao, randomizationListCodeValueDao);
				}
			}
		}
	}

	public static void createRandomizationListCodes(Trial trial, Collection<RandomizationListCodeInVO> codes,
			boolean purge, Timestamp now, User user,
			RandomizationListCodeDao randomizationListCodeDao,
			RandomizationListCodeValueDao randomizationListCodeValueDao) throws Exception {
		if (codes != null) {
			HashMap<String, RandomizationListCode> originalCodes = new HashMap<String, RandomizationListCode>();
			Iterator<RandomizationListCode> randomizationListCodesIt = trial.getRandomizationCodes().iterator();
			while (randomizationListCodesIt.hasNext()) {
				RandomizationListCode randomizationListCode = randomizationListCodesIt.next();
				if (purge) {
					removeRandomizationListCode(randomizationListCode, true,
							randomizationListCodeDao, randomizationListCodeValueDao);
				} else {
					originalCodes.put(randomizationListCode.getCode(), randomizationListCode);
				}
			}
			if (purge) {
				trial.getRandomizationCodes().clear();
			}
			Iterator<RandomizationListCodeInVO> codesIt = codes.iterator();
			while (codesIt.hasNext()) {
				RandomizationListCodeInVO codeIn = codesIt.next();
				RandomizationListCode code;
				if (originalCodes.containsKey(codeIn.getCode())) {
					code = originalCodes.remove(codeIn.getCode());
					Iterator<RandomizationListCodeValue> valuesIt = code.getValues().iterator();
					while (valuesIt.hasNext()) {
						RandomizationListCodeValue value = valuesIt.next();
						value.setCode(null);
						randomizationListCodeValueDao.remove(value);
					}
					code.getValues().clear();
					randomizationListCodeDao.randomizationListCodeInVOToEntity(codeIn, code, true);
					CoreUtil.modifyVersion(code, code.getVersion(), now, user);
					randomizationListCodeDao.update(code);
				} else {
					code = randomizationListCodeDao.randomizationListCodeInVOToEntity(codeIn);
					code.setTrial(trial);
					trial.addRandomizationCodes(code);
					CoreUtil.modifyVersion(code, now, user);
					code = randomizationListCodeDao.create(code);
				}
				Iterator<RandomizationListCodeValueVO> valuesIt = codeIn.getValues().iterator();
				while (valuesIt.hasNext()) {
					RandomizationListCodeValueVO valueIn = valuesIt.next();
					RandomizationListCodeValue value = randomizationListCodeValueDao.randomizationListCodeValueVOToEntity(valueIn);
					value.setCode(code);
					code.addValues(value);
					value = randomizationListCodeValueDao.create(value);
				}
			}
			if (!purge) {
				randomizationListCodesIt = originalCodes.values().iterator();
				while (randomizationListCodesIt.hasNext()) {
					RandomizationListCode randomizationListCode = randomizationListCodesIt.next();
					trial.removeRandomizationCodes(randomizationListCode);
					removeRandomizationListCode(randomizationListCode, true,
							randomizationListCodeDao, randomizationListCodeValueDao);
				}
			}
		}
	}

	public static void removeStratificationRandomizationList(StratificationRandomizationList randomizationList, boolean deleteCascade,
			StratificationRandomizationListDao stratificationRandomizationListDao,
			RandomizationListCodeDao randomizationListCodeDao,
			RandomizationListCodeValueDao randomizationListCodeValueDao) throws Exception {
		if (deleteCascade) {
			Iterator<InputFieldSelectionSetValue> selectionSetValuesIt = randomizationList.getSelectionSetValues().iterator();
			while (selectionSetValuesIt.hasNext()) {
				selectionSetValuesIt.next().removeRandomizationLists(randomizationList);
			}
			randomizationList.getSelectionSetValues().clear();
			Iterator<RandomizationListCode> randomizationListCodesIt = randomizationList.getRandomizationCodes().iterator();
			while (randomizationListCodesIt.hasNext()) {
				RandomizationListCode randomizationListCode = randomizationListCodesIt.next();
				removeRandomizationListCode(randomizationListCode, true,
						randomizationListCodeDao, randomizationListCodeValueDao);
			}
			randomizationList.getRandomizationCodes().clear();
		}
		randomizationList.setTrial(null);
		stratificationRandomizationListDao.remove(randomizationList);
	}

		/**
	 * The entries (repeat indexes) of an eCRF of a subject: null for an eCRF that is not repeatable,
	 * the given one, or else those which exist (0 .. highest index).
	 *
	 * @param first
	 *            with no entry yet, give the first one (0)
	 */
	public static ArrayList<Long> getEcrfRepeatIndexes(ECRF ecrf, Long listEntryId, Long visitId, Long repeatIndex, boolean first, ECRFStatusEntryDao ecrfStatusEntryDao) {
		ArrayList<Long> result = new ArrayList<Long>();
		if (!ecrf.isRepeatable()) {
			result.add(null);
		} else if (repeatIndex != null) {
			result.add(repeatIndex);
		} else {
			Long maxRepeatIndex = ecrfStatusEntryDao.getMaxRepeatIndex(listEntryId, ecrf.getId(), visitId);
			if (maxRepeatIndex != null) {
				for (long i = 0l; i <= maxRepeatIndex.longValue(); i++) {
					result.add(i);
				}
			} else if (first) {
				result.add(0l);
			}
		}
		return result;
	}

	/**
	 * The forms to print for a subject, as eCRF, visit and repeat index: those of the given eCRF, or all of the subject.
	 * A blank form is printed once only.
	 */
	private static Collection<Object[]> getEcrfPDFEntries(ProbandListEntry listEntry, ECRF ecrf, Visit visit, Long repeatIndex, Long ecrfStatusTypeId, Boolean valueLockdown,
			Boolean done, Boolean validated, Boolean review, Boolean verified, boolean blank, ECRFDao ecrfDao, ECRFStatusEntryDao ecrfStatusEntryDao) throws Exception {
		ArrayList<Object[]> result = new ArrayList<Object[]>();
		if (ecrf != null) {
			Iterator<Long> repeatIndexIt;
			if (blank && ecrf.isRepeatable()) {
				repeatIndexIt = Collections.singletonList(repeatIndex != null ? repeatIndex : Long.valueOf(0l)).iterator();
			} else {
				repeatIndexIt = getEcrfRepeatIndexes(ecrf, listEntry.getId(), visit != null ? visit.getId() : null, repeatIndex, true, ecrfStatusEntryDao).iterator();
			}
			while (repeatIndexIt.hasNext()) {
				result.add(new Object[] { ecrf, visit, repeatIndexIt.next() });
			}
		} else {
			Iterator<Object[]> ecrfVisitIt = ecrfDao
					.findByListEntryActiveDoneValidatedReviewVerifiedSorted(listEntry.getId(), true, ecrfStatusTypeId, valueLockdown, done, validated, review, verified, true,
							null)
					.iterator();
			// a blank form is printed once per eCRF and visit, whichever of its entries match the filters
			HashSet<String> blankForms = new HashSet<String>();
			while (ecrfVisitIt.hasNext()) {
				Object[] ecrfVisit = ecrfVisitIt.next();
				Long entryRepeatIndex = (Long) ecrfVisit[2];
				if (!blank || entryRepeatIndex == null) {
					result.add(ecrfVisit);
				} else if (blankForms.add(((ECRF) ecrfVisit[0]).getId() + "/" + (ecrfVisit[1] != null ? ((Visit) ecrfVisit[1]).getId() : null))) {
					result.add(new Object[] { ecrfVisit[0], ecrfVisit[1], Long.valueOf(0l) });
				}
			}
		}
		return result;
	}

	public static ECRFPDFVO renderEcrfs(ProbandListEntry listEntry, Trial trial, ECRF ecrf, Visit visit, Long repeatIndex, Long ecrfStatusTypeId, Boolean valueLockdown, Boolean done,
			Boolean validated,
			Boolean review, Boolean verified, boolean blank, LinkedHashSet<ProbandListEntryOutVO> listEntryVOs,
			ProbandListEntryDao probandListEntryDao,
			ECRFDao ecrfDao,
			VisitDao visitDao,
			ECRFFieldDao ecrfFieldDao,
			ECRFFieldValueDao ecrfFieldValueDao,
			InputFieldDao inputFieldDao,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao,
			ECRFStatusEntryDao ecrfStatusEntryDao,
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao,
			ECRFFieldStatusTypeDao ecrfFieldStatusTypeDao,
			ProbandListEntryTagDao probandListEntryTagDao,
			ProbandListEntryTagValueDao probandListEntryTagValueDao,
			SignatureDao signatureDao,
			UserDao userDao, FileDao fileDao) throws Exception {
		if (listEntryVOs == null) {
			listEntryVOs = new LinkedHashSet<ProbandListEntryOutVO>();
		}
		TreeSet<ECRFOutVO> ecrfVOs = new TreeSet<ECRFOutVO>(new EcrfOutVONameComparator());
		TreeSet<VisitOutVO> visitVOs = new TreeSet<VisitOutVO>(new VisitOutVOTokenComparator());
		HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>> valueVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>>();
		HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>>> logVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>>>();
		HashMap<Long, Collection<ProbandListEntryTagValueOutVO>> listEntryTagValuesVOMap = new HashMap<Long, Collection<ProbandListEntryTagValueOutVO>>();
		HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>>> statusEntryVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>>>();
		HashMap<Long, SignatureVO> signatureVOMap = new HashMap<Long, SignatureVO>();
		HashMap<Long, InputFieldImageVO> inputFieldImageVOMap = new HashMap<Long, InputFieldImageVO>();
		Collection<ProbandListEntry> listEntries;
		if (listEntry != null) {
			listEntries = Collections.singletonList(listEntry);
		} else if (trial != null) {
			listEntries = probandListEntryDao.findByTrialProbandSorted(trial.getId(), null);
		} else {
			listEntries = new ArrayList<ProbandListEntry>();
		}
		HashMap<Long, ECRFOutVO> ecrfVOCache = new HashMap<Long, ECRFOutVO>();
		Iterator<ProbandListEntry> listEntryIt = listEntries.iterator();
		while (listEntryIt.hasNext()) {
			ProbandListEntry probandListEntry = listEntryIt.next();
			ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(probandListEntry);
			Iterator<Object[]> entryIt = getEcrfPDFEntries(probandListEntry, ecrf, visit, repeatIndex, ecrfStatusTypeId, valueLockdown, done, validated, review, verified, blank,
					ecrfDao, ecrfStatusEntryDao).iterator();
			while (entryIt.hasNext()) {
				Object[] entry = entryIt.next();
				ECRF entryEcrf = (ECRF) entry[0];
				ECRFOutVO ecrfVO = ecrfVOCache.get(entryEcrf.getId());
				if (ecrfVO == null) {
					ecrfVO = ecrfDao.toECRFOutVO(entryEcrf);
					ecrfVOCache.put(entryEcrf.getId(), ecrfVO);
				}
				VisitOutVO visitVO = visitDao.toVisitOutVO((Visit) entry[1]);
				Long entryRepeatIndex = (Long) entry[2];
				populateEcrfPDFVOMaps(listEntryVO, ecrfVO, visitVO, entryRepeatIndex, blank,
						getEcrfFieldValues(listEntryVO, ecrfVO, visitVO, entryRepeatIndex, blank, false, false, null, null,
								ecrfFieldDao,
								ecrfFieldValueDao,
								inputFieldSelectionSetValueDao,
								ecrfFieldStatusEntryDao,
								ecrfFieldStatusTypeDao).getPageValues(),
						listEntryVOs, ecrfVOs, visitVOs, valueVOMap, logVOMap, listEntryTagValuesVOMap, statusEntryVOMap, signatureVOMap, inputFieldImageVOMap,
						inputFieldDao,
						ecrfFieldValueDao,
						ecrfStatusEntryDao,
						ecrfFieldStatusEntryDao,
						probandListEntryTagDao,
						probandListEntryTagValueDao,
						signatureDao);
			}
		}
		EcrfPDFPainter painter = PDFPainterFactory.createEcrfPDFPainter();
		painter.setListEntryVOs(listEntryVOs);
		painter.setEcrfVOs(ecrfVOs);
		painter.setVisitVOs(visitVOs);
		painter.setValueVOMap(valueVOMap);
		painter.setLogVOMap(logVOMap);
		painter.setListEntryTagValuesVOMap(listEntryTagValuesVOMap);
		painter.setStatusEntryVOMap(statusEntryVOMap);
		painter.setSignatureVOMap(signatureVOMap);
		painter.setInputFieldImageVOMap(inputFieldImageVOMap);
		painter.setBlank(blank);
		setEcrfPDFFileValueImageDataMap(painter, valueVOMap, listEntryTagValuesVOMap, blank, fileDao);
		User user = CoreUtil.getUser();
		painter.getPdfVO().setRequestingUser(userDao.toUserOutVO(user));
		(new PDFImprinter(painter, painter)).render();
		return painter.getPdfVO();
	}

	public static InquiriesPDFVO renderInquiries(Proband proband, ProbandOutVO probandVO, Collection<Trial> trials, Boolean active, Boolean activeSignup, boolean blank,
			TrialDao trialDao, ProbandListEntryDao listEntrydao, InquiryDao inquiryDao, InquiryValueDao inquiryValueDao, InputFieldDao inputFieldDao,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao,
			UserDao userDao, FileDao fileDao, VisitDao visitDao) throws Exception {
		ArrayList<ProbandOutVO> probandVOs = new ArrayList<ProbandOutVO>();
		HashMap<Long, Collection<TrialOutVO>> trialVOMap = new HashMap<Long, Collection<TrialOutVO>>();
		HashMap<Long, HashMap<Long, Collection<InquiryValueOutVO>>> valueVOMap = new HashMap<Long, HashMap<Long, Collection<InquiryValueOutVO>>>();
		Collection<ProbandListEntryOutVO> listEntryVOs = new ArrayList<ProbandListEntryOutVO>();
		HashMap<Long, InputFieldImageVO> inputFieldImageVOMap = new HashMap<Long, InputFieldImageVO>();
		HashSet<Long> trialIds = new HashSet<Long>();
		Iterator<Trial> trialIt = trials.iterator();
		while (trialIt.hasNext()) {
			Trial trial = trialIt.next();
			TrialOutVO trialVO = trialDao.toTrialOutVO(trial);
			// the fields without visit, then those of each visit:
			ArrayList<InquiryValueOutVO> inquiryValues = new ArrayList<InquiryValueOutVO>();
			Iterator<Visit> visitIt = getInquiryVisitViews(trial, active, activeSignup, inquiryDao, visitDao).iterator();
			while (visitIt.hasNext()) {
				Visit visit = visitIt.next();
				inquiryValues.addAll(getInquiryValues(trial, probandVO, visit != null ? visitDao.toVisitOutVO(visit) : null, active, activeSignup, false, false, true, null,
						inquiryDao, inquiryValueDao, inputFieldSelectionSetValueDao).getPageValues());
			}
			populateInquiriesPDFVOMaps(proband, probandVO, trial, trialVO,
					inquiryValues,
					probandVOs, trialVOMap, listEntryVOs, valueVOMap, inputFieldImageVOMap, trialIds, listEntrydao, inputFieldDao);
		}
		InquiriesPDFPainter painter = PDFPainterFactory.createInquiriesPDFPainter();
		painter.setProbandVOs(probandVOs);
		painter.setTrialVOMap(trialVOMap);
		painter.setListEntryVOs(listEntryVOs);
		painter.setValueVOMap(valueVOMap);
		painter.setInputFieldImageVOMap(inputFieldImageVOMap);
		painter.setBlank(blank);
		if (!blank && Settings.getBoolean(InquiriesPDFSettingCodes.RENDER_FILE_IMAGES, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.RENDER_FILE_IMAGES)) {
			FileValueImageDataProvider fileValueImageData = new FileValueImageDataProvider(fileDao);
			Iterator<HashMap<Long, Collection<InquiryValueOutVO>>> probandValuesIt = valueVOMap.values().iterator();
			while (probandValuesIt.hasNext()) {
				Iterator<Collection<InquiryValueOutVO>> trialValuesIt = probandValuesIt.next().values().iterator();
				while (trialValuesIt.hasNext()) {
					Iterator<InquiryValueOutVO> valuesIt = trialValuesIt.next().iterator();
					while (valuesIt.hasNext()) {
						fileValueImageData.add(valuesIt.next().getFileValue());
					}
				}
			}
			painter.setFileValueImageData(fileValueImageData);
		}
		User user = CoreUtil.getUser();
		painter.getPdfVO().setRequestingUser(userDao.toUserOutVO(user));
		(new PDFImprinter(painter, painter)).render();
		return painter.getPdfVO();
	}

	public static ProbandListEntryTagsPDFVO renderProbandListEntryTags(Proband proband, Trial trial, boolean blank,
			ProbandListEntryDao probandListEntryDao, ProbandListEntryTagDao probandListEntryTagDao,
			ProbandListEntryTagValueDao probandListEntryTagValueDao, InputFieldDao inputFieldDao,
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao, UserDao userDao, FileDao fileDao) throws Exception {
		ProbandListEntry listEntry;
		ProbandListEntryOutVO listEntryVO;
		ArrayList<ProbandListEntryOutVO> listEntryVOs = new ArrayList<ProbandListEntryOutVO>();
		HashMap<Long, Collection<ProbandListEntryTagValueOutVO>> valueVOMap = new HashMap<Long, Collection<ProbandListEntryTagValueOutVO>>();
		HashMap<Long, InputFieldImageVO> inputFieldImageVOMap = new HashMap<Long, InputFieldImageVO>();
		if (trial != null) {
			listEntry = probandListEntryDao.findByTrialProband(trial.getId(), proband.getId());
			if (listEntry != null) {
				listEntryVO = probandListEntryDao.toProbandListEntryOutVO(listEntry);
				populateProbandListEntryTagsPDFVOMaps(listEntry, listEntryVO,
						getProbandListEntryTagValues(listEntryVO, false, false, true, null, probandListEntryTagDao, probandListEntryTagValueDao, inputFieldSelectionSetValueDao)
								.getPageValues(),
						listEntryVOs, valueVOMap, inputFieldImageVOMap, inputFieldDao);
			}
		} else {
			Iterator<ProbandListEntry> listEntryIt = probandListEntryDao.findByTrialProbandSorted(null, proband.getId()).iterator();
			while (listEntryIt.hasNext()) {
				listEntry = listEntryIt.next();
				listEntryVO = probandListEntryDao.toProbandListEntryOutVO(listEntry);
				populateProbandListEntryTagsPDFVOMaps(listEntry, listEntryVO,
						getProbandListEntryTagValues(listEntryVO, false, false, true, null, probandListEntryTagDao, probandListEntryTagValueDao, inputFieldSelectionSetValueDao)
								.getPageValues(),
						listEntryVOs, valueVOMap, inputFieldImageVOMap, inputFieldDao);
			}
		}
		ProbandListEntryTagsPDFPainter painter = PDFPainterFactory.createProbandListEntryTagsPDFPainter();
		painter.setListEntryVOs(listEntryVOs);
		painter.setValueVOMap(valueVOMap);
		painter.setInputFieldImageVOMap(inputFieldImageVOMap);
		painter.setBlank(blank);
		if (!blank && Settings.getBoolean(ProbandListEntryTagsPDFSettingCodes.RENDER_FILE_IMAGES, Bundle.PROBAND_LIST_ENTRY_TAGS_PDF,
				ProbandListEntryTagsPDFDefaultSettings.RENDER_FILE_IMAGES)) {
			FileValueImageDataProvider fileValueImageData = new FileValueImageDataProvider(fileDao);
			Iterator<Collection<ProbandListEntryTagValueOutVO>> listEntryValuesIt = valueVOMap.values().iterator();
			while (listEntryValuesIt.hasNext()) {
				Iterator<ProbandListEntryTagValueOutVO> valuesIt = listEntryValuesIt.next().iterator();
				while (valuesIt.hasNext()) {
					fileValueImageData.add(valuesIt.next().getFileValue());
				}
			}
			painter.setFileValueImageData(fileValueImageData);
		}
		User user = CoreUtil.getUser();
		painter.getPdfVO().setRequestingUser(userDao.toUserOutVO(user));
		(new PDFImprinter(painter, painter)).render();
		return painter.getPdfVO();
	}

	public static ReimbursementsPDFVO renderReimbursements(Proband proband, Trial trial, PaymentMethod method, Boolean paid,
			ProbandDao probandDao,
			TrialDao trialDao,
			MoneyTransferDao moneyTransferDao,
			TrialTagValueDao trialTagValueDao,
			BankAccountDao bankAccountDao,
			ProbandAddressDao probandAddressDao,
			UserDao userDao) throws Exception {
		TrialOutVO trialVO = null;
		Collection trialTagValues = null;
		Collection<String> costTypes = null;
		Iterator<MoneyTransfer> moneyTransfersIt = null;
		if (trial != null) {
			trialVO = trialDao.toTrialOutVO(trial);
			trialTagValues = trialTagValueDao.findByTrialExcelPayoffsSorted(trial.getId(), null, true);
			trialTagValueDao.toTrialTagValueOutVOCollection(trialTagValues);
			costTypes = moneyTransferDao.getCostTypes(null, trial.getId(), null, null, method);
			moneyTransfersIt = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, trialVO.getId(), null, proband == null ? null : proband.getId(), method, null,
					paid,
					true, null).iterator();
		} else if (proband != null) {
			costTypes = moneyTransferDao.getCostTypesNoTrial(proband.getId(), method);
			moneyTransfersIt = moneyTransferDao.findByProbandNoTrialMethodCostTypePaid(proband.getId(), method, null, paid).iterator();
		}
		TreeSet<ProbandOutVO> probandVOs = new TreeSet<ProbandOutVO>(new ProbandOutVOComparator());
		HashMap<Long, MoneyTransferSummaryVO> summaryMap = new HashMap<Long, MoneyTransferSummaryVO>();
		HashMap<Long, ProbandAddressOutVO> addressVOMap = new HashMap<Long, ProbandAddressOutVO>();
		if (moneyTransfersIt != null) {
			while (moneyTransfersIt.hasNext()) {
				MoneyTransfer moneyTransfer = moneyTransfersIt.next();
				Proband moneyTransferProband = moneyTransfer.getProband();
				if (moneyTransferProband.isPerson() && probandVOs.add(probandDao.toProbandOutVO(moneyTransferProband))) {
					MoneyTransferOutVO moneyTransferVO = moneyTransferDao.toMoneyTransferOutVO(moneyTransfer);
					MoneyTransferSummaryVO summary = new MoneyTransferSummaryVO();
					Collection<MoneyTransfer> moneyTransfers;
					if (trial != null) {
						moneyTransfers = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, trial.getId(), null, moneyTransferVO.getProband().getId(), method,
								null,
								paid, null, null);
					} else {
						moneyTransfers = moneyTransferDao.findByProbandNoTrialMethodCostTypePaid(moneyTransferVO.getProband().getId(), method, null, paid);
					}
					populateMoneyTransferSummary(summary, costTypes, moneyTransfers, true, true, true, true, bankAccountDao);
					summary.setListEntry(null);
					summary.setTrial(trialVO);
					summary.setProband(moneyTransferVO.getProband());
					summary.setId(moneyTransferVO.getProband().getId());
					addressVOMap.put(moneyTransferVO.getProband().getId(),
							probandAddressDao.toProbandAddressOutVO(probandAddressDao.findByProbandWireTransfer(moneyTransferVO.getProband().getId())));
					summaryMap.put(moneyTransferVO.getProband().getId(), summary);
				}
			}
		}
		ReimbursementsPDFPainter painter = PDFPainterFactory.createReimbursementsPDFPainter();
		painter.setTrialVO(trialVO);
		painter.setTrialTagValueVOs(trialTagValues);
		painter.setProbandVOs(probandVOs);
		painter.setSummaryMap(summaryMap);
		painter.setAddressVOMap(addressVOMap);
		User user = CoreUtil.getUser();
		painter.getPdfVO().setRequestingUser(userDao.toUserOutVO(user));
		(new PDFImprinter(painter, painter)).render();
		return painter.getPdfVO();
	}

	public static void resetMassMailRecipient(MassMailRecipient recipient, MassMailRecipientOutVO original) throws ServiceException {
		checkMassMailLocked(recipient.getMassMail());
		Proband proband = recipient.getProband();
		if (proband == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.MASS_MAIL_RECIPIENT_PROBAND_NULL);
		}
		checkProbandLocked(proband);
		recipient.setCancelled(false);
		recipient.setEncryptedMimeMessageData(null);
		recipient.setMimeMessageDataIv(null);
		recipient.setErrorMessage(null);
		recipient.setMimeMessageSize(0l);
		recipient.setMimeMessageTimestamp(null);
		recipient.setSent(false);
		recipient.setTimesProcessed(0l);
	}

	public static boolean testNotificationExists(Collection<Notification> notifications, org.phoenixctms.ctsms.enumeration.NotificationType notificationType, Boolean obsolete)
			throws Exception {
		Iterator<Notification> notificationsIt = notifications.iterator();
		while (notificationsIt.hasNext()) {
			Notification notification = notificationsIt.next();
			if ((obsolete == null || notification.isObsolete() == obsolete) && notification.getType().getType().equals(notificationType)) {
				return true;
			}
		}
		return false;
	}

	public static ArrayList<Long> toInputFieldSelectionSetValueIdCollection(Collection<InputFieldSelectionSetValue> selectionValues) { // lazyload persistentset prevention
		ArrayList<Long> result = new ArrayList<Long>(selectionValues.size());
		Iterator<InputFieldSelectionSetValue> it = selectionValues.iterator();
		while (it.hasNext()) {
			result.add(it.next().getId());
		}
		Collections.sort(result); // InVO ID sorting
		return result;
	}

	public static CriteriaInstantVO toInstant(Collection criterions, CriterionDao criterionDao) throws Exception {
		CriteriaInstantVO criteriaInstantVO = new CriteriaInstantVO();
		if (criterions != null) {
			Iterator it = criterions.iterator();
			while (it.hasNext()) {
				Object criterion = it.next();
				if (criterion != null) {
					if (criterion instanceof CriterionInVO) {
						criteriaInstantVO.getCriterions().add(toInstant((CriterionInVO) criterion));
					} else if (criterion instanceof CriterionOutVO) {
						criteriaInstantVO.getCriterions().add(toInstant((CriterionOutVO) criterion));
					} else if (criterion instanceof CriterionInstantVO) {
						criteriaInstantVO.getCriterions().add(new CriterionInstantVO((CriterionInstantVO) criterion));
					} else if (criterion instanceof Criterion) {
						criteriaInstantVO.getCriterions().add(criterionDao.toCriterionInstantVO((Criterion) criterion));
					} else {
						throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.CRITERION_CLASS_NOT_SUPPORTED, DefaultMessages.CRITERION_CLASS_NOT_SUPPORTED, criterion
								.getClass().toString()));
					}
				} else {
					criteriaInstantVO.getCriterions().add(null);
				}
			}
		}
		return criteriaInstantVO;
	}

	private static CriterionInstantVO toInstant(CriterionInVO criterion) {
		CriterionInstantVO criterionInstantVO = new CriterionInstantVO();
		criterionInstantVO.setBooleanValue(criterion.getBooleanValue());
		criterionInstantVO.setDateValue(criterion.getDateValue());
		criterionInstantVO.setTimeValue(criterion.getTimeValue());
		criterionInstantVO.setFloatValue(criterion.getFloatValue());
		criterionInstantVO.setLongValue(criterion.getLongValue());
		criterionInstantVO.setPosition(criterion.getPosition());
		criterionInstantVO.setPropertyId(criterion.getPropertyId());
		criterionInstantVO.setRestrictionId(criterion.getRestrictionId());
		criterionInstantVO.setStringValue(criterion.getStringValue());
		criterionInstantVO.setTieId(criterion.getTieId());
		criterionInstantVO.setTimestampValue(criterion.getTimestampValue());
		return criterionInstantVO;
	}

	private static CriterionInstantVO toInstant(CriterionOutVO criterion) {
		CriterionPropertyVO criterionPropertyVO = criterion.getProperty();
		CriterionRestrictionVO criterionRestrictionVO = criterion.getRestriction();
		CriterionTieVO criterionTieVO = criterion.getTie();
		CriterionInstantVO criterionInstantVO = new CriterionInstantVO();
		criterionInstantVO.setBooleanValue(criterion.getBooleanValue());
		criterionInstantVO.setDateValue(criterion.getDateValue());
		criterionInstantVO.setTimeValue(criterion.getTimeValue());
		criterionInstantVO.setFloatValue(criterion.getFloatValue());
		criterionInstantVO.setLongValue(criterion.getLongValue());
		criterionInstantVO.setPosition(criterion.getPosition());
		criterionInstantVO.setPropertyId(criterionPropertyVO == null ? null : criterionPropertyVO.getId());
		criterionInstantVO.setRestrictionId(criterionRestrictionVO == null ? null : criterionRestrictionVO.getId());
		criterionInstantVO.setStringValue(criterion.getStringValue());
		criterionInstantVO.setTieId(criterionTieVO == null ? null : criterionTieVO.getId());
		criterionInstantVO.setTimestampValue(criterion.getTimestampValue());
		return criterionInstantVO;
	}

	private static boolean updateBookingSummaryDetail(Long key,
			HashMap<Long, InventoryBookingDurationSummaryDetailVO> durationSummaryDetailsMap,
			ArrayList<InventoryBookingDurationSummaryDetailVO> assigned,
			InventoryOutVO inventory,
			CourseOutVO course,
			ProbandOutVO proband,
			TrialOutVO trial,
			InventoryBookingOutVO booking,
			InventoryBookingDurationSummaryVO summary,
			boolean fullBookings,
			boolean fullUnavailabilities,
			boolean mergeOverlapping,
			InventoryStatusEntryDao inventoryStatusEntryDao) {
		if (key != null) {
			InventoryBookingDurationSummaryDetailVO durationSummaryDetail = null;
			if (durationSummaryDetailsMap.containsKey(key)) {
				durationSummaryDetail = durationSummaryDetailsMap.get(key);
			} else {
				durationSummaryDetail = new InventoryBookingDurationSummaryDetailVO();
				durationSummaryDetailsMap.put(key, durationSummaryDetail);
				assigned.add(durationSummaryDetail);
				durationSummaryDetail.setInventory(inventory);
				durationSummaryDetail.setProband(proband);
				durationSummaryDetail.setCourse(course);
				durationSummaryDetail.setTrial(trial);
				durationSummaryDetail.setBookingCount(0);
				if (!mergeOverlapping) {
					durationSummaryDetail.setTotalDuration(0l);
				}
				durationSummaryDetail.setInventoryStatusEntryCount(0);
				durationSummaryDetail.setInventoryStatusEntryDuration(0);
				if (inventory != null) {
					Iterator<InventoryStatusEntry> statusEntryIt = inventoryStatusEntryDao
							.findByInventoryInterval(inventory.getId(), CommonUtil.dateToTimestamp(summary.getStart()),
									CommonUtil.dateToTimestamp(summary.getStop()), false, false)
							.iterator();
					while (statusEntryIt.hasNext()) {
						InventoryStatusEntry statusEntry = statusEntryIt.next();
						Date start = statusEntry.getStart();
						Date stop = statusEntry.getStop();
						if (!fullUnavailabilities) {
							if (summary.getStart() != null && statusEntry.getStart().before(summary.getStart())) {
								start = summary.getStart();
							}
							if (summary.getStop() != null && statusEntry.getStop() != null && statusEntry.getStop().after(summary.getStop())) {
								stop = summary.getStop();
							}
						}
						DateInterval statusEntryDuration = new DateInterval(start, stop);
						if (!statusEntryDuration.isInfinite()) {
							durationSummaryDetail.setInventoryStatusEntryCount(durationSummaryDetail.getInventoryStatusEntryCount() + 1);
							durationSummaryDetail
									.setInventoryStatusEntryDuration(durationSummaryDetail.getInventoryStatusEntryDuration() + statusEntryDuration.getDuration());
						}
					}
					summary.setInventoryStatusEntryCount(summary.getInventoryStatusEntryCount() + durationSummaryDetail.getInventoryStatusEntryCount());
					summary.setInventoryStatusEntryDuration(summary.getInventoryStatusEntryDuration() + durationSummaryDetail.getInventoryStatusEntryDuration());
				}
			}
			if (!fullBookings) {
				Date start = booking.getStart();
				Date stop = booking.getStop();
				boolean exceeds = false;
				if (summary.getStart() != null && booking.getStart().before(summary.getStart())) {
					start = summary.getStart();
					exceeds = true;
				}
				if (summary.getStop() != null && booking.getStop().after(summary.getStop())) {
					stop = summary.getStop();
					exceeds = true;
				}
				if (exceeds) {
					BookingDuration bookingDuration = new BookingDuration();
					try {
						bookingDuration.add(start, stop, null);
						bookingDuration.updateInventoryBooking(booking);
					} catch (Exception e) {
					}
				}
			}
			durationSummaryDetail.setBookingCount(durationSummaryDetail.getBookingCount() + 1);
			if (!mergeOverlapping) {
				durationSummaryDetail.setTotalDuration(durationSummaryDetail.getTotalDuration() + booking.getTotalDuration());
				if (summary.getIntervalDuration() > 0.0f) {
					durationSummaryDetail.setLoad(((float) durationSummaryDetail.getTotalDuration()) / ((float) summary.getIntervalDuration()));
				}
			}
			return true;
		}
		return false;
	}

	public static void resetAutoDeleteDeadline(Proband proband, Timestamp now) {
		VariablePeriod periodFromNow = Settings.getVariablePeriod(SettingCodes.PROBAND_AUTODELETE_GRACE_PERIOD, Settings.Bundle.SETTINGS,
				DefaultSettings.PROBAND_AUTODELETE_GRACE_PERIOD);
		Long periodFromNowDays = Settings.getLongNullable(SettingCodes.PROBAND_AUTODELETE_GRACE_PERIOD_DAYS, Settings.Bundle.SETTINGS,
				DefaultSettings.PROBAND_AUTODELETE_GRACE_PERIOD_DAYS);
		proband.setAutoDeleteDeadline(DateCalc.addInterval(now, periodFromNow, periodFromNowDays));
	}

	/**
	 * The subject of an auto-delete reminder saying that the proband is kept (see getRandomizationLockedTrial).
	 */
	public static String getProbandAutoDeletePreventedSubject(Proband proband) {
		return L10nUtil.getNotificationSubject(Locales.NOTIFICATION, org.phoenixctms.ctsms.enumeration.NotificationType.EXPIRING_PROBAND_AUTO_DELETE.name() + "_PREVENTED",
				new Object[] { Long.toString(proband.getId()) });
	}

	/**
	 * The site was told that the proband will not be auto-deleted.
	 */
	public static boolean isProbandAutoDeletePreventedNotified(Proband proband) {
		String subject = getProbandAutoDeletePreventedSubject(proband);
		Iterator<Notification> notificationsIt = proband.getNotifications().iterator();
		while (notificationsIt.hasNext()) {
			Notification notification = notificationsIt.next();
			if (!notification.isObsolete() && org.phoenixctms.ctsms.enumeration.NotificationType.EXPIRING_PROBAND_AUTO_DELETE.equals(notification.getType().getType())
					&& subject.equals(notification.getSubject())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * There is no auto-delete reminder yet, or the randomization was locked or unlocked since.
	 */
	public static boolean isProbandAutoDeleteReminderRequired(Proband proband) throws Exception {
		return !testNotificationExists(proband.getNotifications(), org.phoenixctms.ctsms.enumeration.NotificationType.EXPIRING_PROBAND_AUTO_DELETE, false)
				|| isProbandAutoDeletePreventedNotified(proband) != (getRandomizationLockedTrial(proband) != null);
	}

	public static Notification addProbandAutoDeleteReminder(Proband proband, Date now, NotificationDao notificationDao) throws Exception {
		Map messageParameters = CoreUtil.createEmptyTemplateModel();
		messageParameters.put(NotificationMessageTemplateParameters.PROBAND_AUTO_DELETE_DAYS_LEFT,
				Math.max(0, DateCalc.dateDeltaDays(now, proband.getAutoDeleteDeadline())));
		return notificationDao.addNotification(proband, now, messageParameters);
	}

	public static void notifyExpiringProbandAutoDelete(Proband proband, Date now, NotificationDao notificationDao) throws Exception {
		VariablePeriod expiringProbandAutoDeleteReminderPeriod = Settings.getVariablePeriod(SettingCodes.NOTIFICATION_EXPIRING_PROBAND_AUTO_DELETE_REMINDER_PERIOD,
				Settings.Bundle.SETTINGS, DefaultSettings.NOTIFICATION_EXPIRING_PROBAND_AUTO_DELETE_REMINDER_PERIOD);
		Long expiringProbandAutoDeleteReminderPeriodDays = Settings.getLongNullable(SettingCodes.NOTIFICATION_EXPIRING_PROBAND_AUTO_DELETE_REMINDER_PERIOD_DAYS,
				Settings.Bundle.SETTINGS, DefaultSettings.NOTIFICATION_EXPIRING_PROBAND_AUTO_DELETE_REMINDER_PERIOD_DAYS);
		if (proband.getCategory().isPrivacyConsentControl()
				&& proband.getPrivacyConsentStatus().isAutoDelete()
				&& now.compareTo(ExpirationEntityAdapter.getInstance(proband, now).getReminderStart(null, null, expiringProbandAutoDeleteReminderPeriod,
						expiringProbandAutoDeleteReminderPeriodDays)) >= 0) {
			if (isProbandAutoDeleteReminderRequired(proband)) {
				addProbandAutoDeleteReminder(proband, now, notificationDao);
			}
		} else {
			cancelNotifications(proband.getNotifications(), notificationDao, org.phoenixctms.ctsms.enumeration.NotificationType.EXPIRING_PROBAND_AUTO_DELETE);
		}
	}

	public final static Proband createProband(ProbandInVO newProband,
			Timestamp now, User user,
			ProbandDao probandDao, PrivacyConsentStatusTypeDao privacyConsentStatusTypeDao,
			ProbandContactParticularsDao probandContactParticularsDao,
			AnimalContactParticularsDao animalContactParticularsDao,
			NotificationDao notificationDao) throws Exception {
		Proband proband = probandDao.probandInVOToEntity(newProband);
		proband.setBeacon(CommonUtil.generateUUID());
		CoreUtil.modifyVersion(proband, now, user);
		resetAutoDeleteDeadline(proband, now);
		proband.setPrivacyConsentStatus(privacyConsentStatusTypeDao.findInitialStates().iterator().next());
		if (proband.isPerson()) {
			ProbandContactParticulars personParticulars = proband.getPersonParticulars();
			if (personParticulars != null) {
				probandContactParticularsDao.create(personParticulars);
			}
		} else {
			AnimalContactParticulars animalParticulars = proband.getAnimalParticulars();
			if (animalParticulars != null) {
				animalContactParticularsDao.create(animalParticulars);
			}
		}
		proband = probandDao.create(proband);
		notifyExpiringProbandAutoDelete(proband, now, notificationDao);
		return proband;
	}

	private ServiceUtil() {
	}
}
