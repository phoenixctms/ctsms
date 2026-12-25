package org.phoenixctms.ctsms.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;

import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.ECRFValidationStatus;
import org.phoenixctms.ctsms.enumeration.EventImportance;
import org.phoenixctms.ctsms.enumeration.InputFieldL10nTarget;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.OTPAuthenticatorType;
import org.phoenixctms.ctsms.enumeration.PaymentMethod;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.phoenixctms.ctsms.enumeration.PermissionProfileGroup;
import org.phoenixctms.ctsms.enumeration.RandomizationMode;
import org.phoenixctms.ctsms.enumeration.Sex;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.enumeration.VisitScheduleDateMode;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.AuthenticationTypeVO;
import org.phoenixctms.ctsms.vo.DBModuleVO;
import org.phoenixctms.ctsms.vo.ECRFValidationStatusVO;
import org.phoenixctms.ctsms.vo.EventImportanceVO;
import org.phoenixctms.ctsms.vo.InputFieldL10nTargetVO;
import org.phoenixctms.ctsms.vo.InputFieldTypeVO;
import org.phoenixctms.ctsms.vo.JobStatusVO;
import org.phoenixctms.ctsms.vo.JournalModuleVO;
import org.phoenixctms.ctsms.vo.OTPAuthenticatorTypeVO;
import org.phoenixctms.ctsms.vo.PaymentMethodVO;
import org.phoenixctms.ctsms.vo.PermissionProfileGroupVO;
import org.phoenixctms.ctsms.vo.PermissionProfileVO;
import org.phoenixctms.ctsms.vo.RandomizationModeVO;
import org.phoenixctms.ctsms.vo.SexVO;
import org.phoenixctms.ctsms.vo.VariablePeriodVO;
import org.phoenixctms.ctsms.vo.VisitScheduleDateModeVO;
import org.springframework.beans.factory.annotation.Autowired;

public final class L10nUtil {

	public enum Locales {
		USER,
		JOURNAL,
		AUDIT_TRAIL,
		NOTIFICATION,
		PROBAND_LIST_STATUS_ENTRY_REASON,
		CV_PDF,
		TRAINING_RECORD_PDF,
		REIMBURSEMENTS_PDF,
		COURSE_PARTICIPANT_LIST_PDF,
		ECRF_SPECIFICATION_PDF,
		PROBAND_LETTER_PDF,
		COURSE_CERTIFICATE_PDF,
		ECRF_PDF,
		INQUIRIES_PDF,
		PROBAND_LIST_ENTRY_TAGS_PDF,
		DEFAULT,
		DE,
		EN
	}

	private final static String CREATE_ENUMERATION_VO_METHOD_NAME_PREFIX = "create";
	private static String departmentsBundleBasename;
	private static String inventoryCategoriesBundleBasename;
	private static String inventoryStatusTypesBundleBasename;
	private static String inventoryTagsBundleBasename;
	private static String maintenanceTypesBundleBasename;
	private static String maintenanceTitlePresetsBundleBasename;
	private static String serviceExceptionMessagesBundleBasename;
	private static String authorisationExceptionMessagesBundleBasename;
	private static String authenticationExceptionMessagesBundleBasename;
	private static String staffCategoriesBundleBasename;
	private static String staffTagsBundleBasename;
	private static String addressTypesBundleBasename;
	private static String contactDetailTypesBundleBasename;
	private static String courseParticipationStatusTypesBundleBasename;
	private static String cvSectionsBundleBasename;
	private static String cvSectionTitlePresetBundleBasename;
	private static String cvSectionDescriptionBundleBasename;
	private static String trainingRecordSectionsBundleBasename;
	private static String trainingRecordSectionDescriptionBundleBasename;
	private static String staffStatusTypesBundleBasename;
	private static String cvPdfLabelsBundleBasename;
	private static String trainingRecordPdfLabelsBundleBasename;
	private static String ecrfPdfLabelsBundleBasename;
	private static String inquiriesPdfLabelsBundleBasename;
	private static String probandListEntryTagsPdfLabelsBundleBasename;
	private static String reimbursementsPdfLabelsBundleBasename;
	private static String courseParticipantListPdfLabelsBundleBasename;
	private static String ecrfSpecificationPdfLabelsBundleBasename;
	private static String probandLetterPdfLabelsBundleBasename;
	private static String courseCertificatePdfLabelsBundleBasename;
	private static String searchResultExcelLabelsBundleBasename;
	private static String journalExcelLabelsBundleBasename;
	private static String probandListExcelLabelsBundleBasename;
	private static String visitScheduleExcelLabelsBundleBasename;
	private static String auditTrailExcelLabelsBundleBasename;
	private static String inventoryBookingsExcelLabelsBundleBasename;
	private static String teamMembersExcelLabelsBundleBasename;
	private static String reimbursementsExcelLabelsBundleBasename;
	private static String courseCategoriesBundleBasename;
	private static String lecturerCompetencesBundleBasename;
	private static String probandCategoriesBundleBasename;
	private static String privacyConsentStatusTypeBundleBasename;
	private static String messagesBundleBasename;
	private static String authenticationTypeNamesBundleBasename;
	private static String variablePeriodNamesBundleBasename;
	private static String otpAuthenticatorTypeNamesBundleBasename;
	private static String otpRegistrationInfoMessageTemplatesBundleBasename;
	private static String otpMessageTemplatesBundleBasename;
	private static final String PASSWORD_RESET_MESSAGE_TEMPLATE_KEY = "PASSWORD_RESET";
	private static String notificationSmsTemplatesBundleBasename;
	private static String inputFieldTypeNamesBundleBasename;
	private static String eventImportanceNamesBundleBasename;
	private static String sexNamesBundleBasename;
	private static String randomizationModeNamesBundleBasename;
	private static String jobStatusNamesBundleBasename;
	private static String ecrfValidationStatusNamesBundleBasename;
	private static String paymentMethodNamesBundleBasename;
	private static String visitScheduleDateModeNamesBundleBasename;
	private static String dbModuleNamesBundleBasename;
	private static String journalModuleNamesBundleBasename;
	private static String hyperlinkModuleNamesBundleBasename;
	private static String fileModuleNamesBundleBasename;
	private static String jobModuleNamesBundleBasename;
	private static String criterionTiesBundleBasename;
	private static String criterionRestrictionsBundleBasename;
	private static String criterionPropertiesBundleBasename;
	private static String hyperlinkCategoriesBundleBasename;
	private static String hyperlinkTitlePresetsBundleBasename;
	private static String jobTypeNamesBundleBasename;
	private static String jobTypeDescriptionsBundleBasename;
	private static String journalCategoriesBundleBasename;
	private static String journalTitlePresetsBundleBasename;
	private static String systemMessageTitlesBundleBasename;
	private static String systemMessageCommentsBundleBasename;
	private static String systemMessageCommentFieldLabelsBundleBasename;
	private static String auditTrailChangeCommentFieldLabelsBundleBasename;
	private static String probandListStatusReasonsBundleBasename;
	private static String holidayBundleBasename;
	private static String notificationTypeNamesBundleBasename;
	private static String notificationSubjectsBundleBasename;
	private static String notificationMessageTemplatesBundleBasename;
	private static String permissionProfileNamesBundleBasename;
	private static String permissionProfileGroupNamesBundleBasename;
	private static Locale defaultLocale;
	private static Locale journalDatabaseWriteLocale;
	private static Locale auditTrailDatabaseWriteLocale;
	private static Locale notificationsDatabaseWriteLocale;
	private static Locale probandListStatusReasonsDatabaseWriteLocale;
	private static Locale cvPdfLocale;
	private static Locale trainingRecordPdfLocale;
	private static Locale reimbursementsPdfLocale;
	private static Locale ecrfPdfLocale;
	private static Locale inquiriesPdfLocale;
	private static Locale probandListEntryTagsPdfLocale;
	private static Locale courseParticipantListPdfLocale;
	private static Locale ecrfSpecificationPdfLocale;
	private static Locale probandLetterPdfLocale;
	private static Locale courseCertificatePdfLocale;
	private static String visitTypesBundleBasename;
	private static String trialTagsBundleBasename;
	private static String trialStatusTypesBundleBasename;
	private static String massMailStatusTypesBundleBasename;
	private static String ecrfStatusTypesBundleBasename;
	private static String ecrfFieldStatusTypesBundleBasename;
	private static String trialTypesBundleBasename;
	private static String massMailTypesBundleBasename;
	private static String sponsoringTypesBundleBasename;
	private static String surveyStatusTypesBundleBasename;
	private static String probandStatusTypesBundleBasename;
	private static String probandTagsBundleBasename;
	private static String timelineEventTypesBundleBasename;
	private static String timelineEventTitlePresetsBundleBasename;
	private static String teamMemberRolesBundleBasename;
	private static String probandListStatusTypesBundleBasename;
	private static String inputFieldSelectionSetValuesBundleBasename;
	private static String inputFieldSelectionSetValueRowsBundleBasename;
	private static String inputFieldSelectionSetValueColumnsBundleBasename;
	private static String inputFieldUnitsBundleBasename;
	private static String inputFieldValidationErrorMsgsBundleBasename;
	private static String inputFieldTitlesBundleBasename;
	private static String inputFieldTextPresetsBundleBasename;
	private static String inputFieldNamesBundleBasename;
	private static String inputFieldCommentsBundleBasename;
	private static String inputFieldL10nTargetNamesBundleBasename;
	private static String ecrfFieldSectionsBundleBasename;
	private static String inquiryCategoriesBundleBasename;

	public static boolean containsAuditTrailChangeCommentFieldLabel(Locales locale, String l10nKey) {
		return CommonUtil.bundleContainsKey(l10nKey, getBundle(locale, auditTrailChangeCommentFieldLabelsBundleBasename));
	}

	public static boolean containsProbandListStatusReason(Locales locale, String l10nKey) {
		return CommonUtil.bundleContainsKey(l10nKey, getBundle(locale, probandListStatusReasonsBundleBasename));
	}

	public static boolean containsSystemMessageCommentFieldLabel(Locales locale, String l10nKey) {
		return CommonUtil.bundleContainsKey(l10nKey, getBundle(locale, systemMessageCommentFieldLabelsBundleBasename));
	}

	public static AuthenticationTypeVO createAuthenticationTypeVO(Locales locale, AuthenticationType method) {
		AuthenticationTypeVO methodVO;
		if (method != null) {
			methodVO = new AuthenticationTypeVO();
			methodVO.setMethod(method);
			methodVO.setNameL10nKey(method.name());
			methodVO.setName(getAuthenticationTypeName(locale, method.name()));
		} else {
			methodVO = null;
		}
		return methodVO;
	}

	public static DBModuleVO createDBModuleVO(Locales locale, DBModule module) {
		DBModuleVO dbModuleVO;
		if (module != null) {
			dbModuleVO = new DBModuleVO();
			dbModuleVO.setModule(module);
			dbModuleVO.setNameL10nKey(module.name());
			dbModuleVO.setName(getDBModuleName(locale, module.name()));
		} else {
			dbModuleVO = null;
		}
		return dbModuleVO;
	}

	public static ECRFValidationStatusVO createEcrfValidationStatusVO(Locales locale, ECRFValidationStatus validationStatus) {
		ECRFValidationStatusVO validationStatusVO;
		if (validationStatus != null) {
			validationStatusVO = new ECRFValidationStatusVO();
			validationStatusVO.setValidationStatus(validationStatus);
			validationStatusVO.setNameL10nKey(validationStatus.name());
			validationStatusVO.setName(getEcrfValidationStatusName(locale, validationStatus.name()));
		} else {
			validationStatusVO = null;
		}
		return validationStatusVO;
	}

	public static Object createEnumerationVO(Locales locale, String enumName, Object enumItem) throws Exception {
		return AssociationPath.findMethod(CREATE_ENUMERATION_VO_METHOD_NAME_PREFIX + CoreUtil.getEnumerationValueObjectName(enumName), false,
				L10nUtil.class.getMethods()).invoke(null, locale, enumItem);
	}

	public static EventImportanceVO createEventImportanceVO(Locales locale, EventImportance eventImportance) {
		EventImportanceVO eventImportanceVO;
		if (eventImportance != null) {
			eventImportanceVO = new EventImportanceVO();
			eventImportanceVO.setImportance(eventImportance);
			eventImportanceVO.setNameL10nKey(eventImportance.name());
			eventImportanceVO.setName(getEventImportanceName(locale, eventImportance.name()));
		} else {
			eventImportanceVO = null;
		}
		return eventImportanceVO;
	}

	public static JobStatusVO createJobStatusVO(Locales locale, JobStatus jobStatus) {
		JobStatusVO jobStatusVO;
		if (jobStatus != null) {
			jobStatusVO = new JobStatusVO();
			jobStatusVO.setJobStatus(jobStatus);
			jobStatusVO.setNameL10nKey(jobStatus.name());
			jobStatusVO.setName(getJobStatusName(locale, jobStatus.name()));
		} else {
			jobStatusVO = null;
		}
		return jobStatusVO;
	}

	public static InputFieldL10nTargetVO createInputFieldL10nTargetVO(Locales locale, InputFieldL10nTarget target) {
		InputFieldL10nTargetVO targetVO;
		if (target != null) {
			targetVO = new InputFieldL10nTargetVO();
			targetVO.setTarget(target);
			targetVO.setNameL10nKey(target.name());
			targetVO.setName(getInputFieldL10nTargetName(locale, target.name()));
		} else {
			targetVO = null;
		}
		return targetVO;
	}

	public static InputFieldTypeVO createInputFieldTypeVO(Locales locale, InputFieldType fieldType) {
		InputFieldTypeVO inputFieldTypeVO;
		if (fieldType != null) {
			inputFieldTypeVO = new InputFieldTypeVO();
			inputFieldTypeVO.setType(fieldType);
			inputFieldTypeVO.setNameL10nKey(fieldType.name());
			inputFieldTypeVO.setName(getInputFieldTypeName(locale, fieldType.name()));
		} else {
			inputFieldTypeVO = null;
		}
		return inputFieldTypeVO;
	}

	public static JournalModuleVO createJournalModuleVO(Locales locale, JournalModule module) {
		JournalModuleVO journalModuleVO;
		if (module != null) {
			journalModuleVO = new JournalModuleVO();
			journalModuleVO.setModule(module);
			journalModuleVO.setNameL10nKey(module.name());
			journalModuleVO.setName(getJournalModuleName(locale, module.name()));
		} else {
			journalModuleVO = null;
		}
		return journalModuleVO;
	}

	public static PaymentMethodVO createPaymentMethodVO(Locales locale, PaymentMethod paymentMethod) {
		PaymentMethodVO paymentMethodVO;
		if (paymentMethod != null) {
			paymentMethodVO = new PaymentMethodVO();
			paymentMethodVO.setPaymentMethod(paymentMethod);
			paymentMethodVO.setNameL10nKey(paymentMethod.name());
			paymentMethodVO.setName(getPaymentMethodName(locale, paymentMethod.name()));
		} else {
			paymentMethodVO = null;
		}
		return paymentMethodVO;
	}

	public static VisitScheduleDateModeVO createVisitScheduleDateModeVO(Locales locale, VisitScheduleDateMode mode) {
		VisitScheduleDateModeVO modeVO;
		if (mode != null) {
			modeVO = new VisitScheduleDateModeVO();
			modeVO.setDateMode(mode);
			modeVO.setNameL10nKey(mode.name());
			modeVO.setName(getVisitScheduleDateModeName(locale, mode.name()));
		} else {
			modeVO = null;
		}
		return modeVO;
	}

	public static PermissionProfileVO createPermissionProfileVO(Locales locale, PermissionProfile profile) {
		PermissionProfileVO permissionProfileVO;
		if (profile != null) {
			permissionProfileVO = new PermissionProfileVO();
			permissionProfileVO.setProfile(profile);
			permissionProfileVO.setProfileName(getPermissionProfileName(locale, profile.name()));
			PermissionProfileGroup group = PermissionProfileGrouping.getGroupFromPermissionProfile(profile);
			if (group != null) {
				PermissionProfileGroupVO permissionProfileGroupVO = new PermissionProfileGroupVO();
				permissionProfileGroupVO.setProfileGroup(group);
				permissionProfileGroupVO.setProfileGroupName(getPermissionProfileGroupName(locale, group.name()));
				permissionProfileVO.setProfileGroup(permissionProfileGroupVO);
			}
		} else {
			permissionProfileVO = null;
		}
		return permissionProfileVO;
	}

	public static RandomizationModeVO createRandomizationModeVO(Locales locale, RandomizationMode mode) {
		RandomizationModeVO modeVO;
		if (mode != null) {
			modeVO = new RandomizationModeVO();
			modeVO.setMode(mode);
			modeVO.setNameL10nKey(mode.name());
			modeVO.setName(getRandomizationModeName(locale, mode.name()));
		} else {
			modeVO = null;
		}
		return modeVO;
	}

	public static SexVO createSexVO(Locales locale, Sex sex) {
		SexVO sexVO;
		if (sex != null) {
			sexVO = new SexVO();
			sexVO.setSex(sex);
			sexVO.setNameL10nKey(sex.name());
			sexVO.setName(getSexName(locale, sex.name()));
		} else {
			sexVO = null;
		}
		return sexVO;
	}

	public static VariablePeriodVO createVariablePeriodVO(Locales locale, VariablePeriod period) {
		VariablePeriodVO variablePeriodVO;
		if (period != null) {
			variablePeriodVO = new VariablePeriodVO();
			variablePeriodVO.setPeriod(period);
			variablePeriodVO.setNameL10nKey(period.name());
			variablePeriodVO.setName(getVariablePeriodName(locale, period.name()));
		} else {
			variablePeriodVO = null;
		}
		return variablePeriodVO;
	}

	public static OTPAuthenticatorTypeVO createOTPAuthenticatorTypeVO(Locales locale, OTPAuthenticatorType type) {
		OTPAuthenticatorTypeVO typeVO;
		if (type != null) {
			typeVO = new OTPAuthenticatorTypeVO();
			typeVO.setType(type);
			typeVO.setNameL10nKey(type.name());
			typeVO.setName(getOTPAuthenticatorTypeName(locale, type.name()));
		} else {
			typeVO = null;
		}
		return typeVO;
	}

	public static String getAddressTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, addressTypesBundleBasename), DefaultMessages.ADDRESS_TYPE_NAME);
	}

	public static String getAuditTrailChangeCommentFieldLabel(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, auditTrailChangeCommentFieldLabelsBundleBasename), DefaultMessages.AUDIT_TRAIL_CHANGE_COMMENT_FIELD_LABEL);
	}

	public static ArrayList<String> getAuditTrailExcelColumns(Locales locale, String l10nKey, ArrayList<String> defaultValue) {
		return getAuditTrailExcelColumns(locale, (Long) null, l10nKey, defaultValue);
	}

	/**
	 * The columns as a department sees them (see {@link DepartmentBundles}).
	 */
	public static ArrayList<String> getAuditTrailExcelColumns(Locales locale, Long departmentId, String l10nKey, ArrayList<String> defaultValue) {
		return CommonUtil.getValueStringList(l10nKey, getBundle(locale, auditTrailExcelLabelsBundleBasename, departmentId), defaultValue);
	}

	public static String getAuditTrailExcelLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getAuditTrailExcelLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getAuditTrailExcelLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, auditTrailExcelLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getAuthenticationTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, authenticationTypeNamesBundleBasename), DefaultMessages.AUTHENTICATION_TYPE_NAME);
	}

	private static ResourceBundle getBundle(Locales locale, String baseName) {
		return CommonUtil.getBundle(baseName, getLocale(locale));
	}

	private static ResourceBundle getBundle(Locales locale, String baseName, Long departmentId) {
		return departmentId != null ? DepartmentBundles.getBundle(baseName, getLocale(locale), departmentId) : getBundle(locale, baseName);
	}

	public static String getContactDetailTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, contactDetailTypesBundleBasename), DefaultMessages.CONTACT_DETAIL_TYPE_NAME);
	}

	public static String getCourseCategoryName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, courseCategoriesBundleBasename), DefaultMessages.COURSE_CATEGORY_NAME);
	}

	public static String getCourseCertificatePDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getCourseCertificatePDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getCourseCertificatePDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, courseCertificatePdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getCourseParticipantListPDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getCourseParticipantListPDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getCourseParticipantListPDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, courseParticipantListPdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getEcrfSpecificationPDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getEcrfSpecificationPDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getEcrfSpecificationPDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, ecrfSpecificationPdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getCourseParticipationStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, courseParticipationStatusTypesBundleBasename), DefaultMessages.COURSE_PARTICIPATION_STATUS_TYPE_NAME);
	}

	public static String getCriterionPropertyName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, criterionPropertiesBundleBasename), DefaultMessages.CRITERION_PROPERTY_NAME);
	}

	public static String getCriterionRestrictionName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, criterionRestrictionsBundleBasename), DefaultMessages.CRITERION_RESTRICTION_NAME);
	}

	public static String getCriterionTieName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, criterionTiesBundleBasename), DefaultMessages.CRITERION_TIE_NAME);
	}

	public static String getCVPDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getCVPDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getCVPDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, cvPdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getTrainingRecordPDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getTrainingRecordPDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getTrainingRecordPDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, trainingRecordPdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getCvSectionDescription(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, cvSectionDescriptionBundleBasename), DefaultMessages.CV_SECTION_DESCRIPTION);
	}

	public static String getCvSectionName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, cvSectionsBundleBasename), DefaultMessages.CV_SECTION_NAME);
	}

	public static String getCvSectionTitlePreset(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, cvSectionTitlePresetBundleBasename), DefaultMessages.CV_SECTION_TITLE_PRESET);
	}

	public static String getTrainingRecordSectionDescription(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, trainingRecordSectionDescriptionBundleBasename), DefaultMessages.TRAINING_RECORD_SECTION_DESCRIPTION);
	}

	public static String getTrainingRecordSectionName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, trainingRecordSectionsBundleBasename), DefaultMessages.TRAINING_RECORD_SECTION_NAME);
	}

	public static String getDBModuleName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, dbModuleNamesBundleBasename), DefaultMessages.DB_MODULE_NAME);
	}

	public static String getDepartmentName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, departmentsBundleBasename), DefaultMessages.DEPARTMENT_NAME);
	}

	public static boolean departmentNameMatches(String nameL10nKey, String translatedName, String nameInfix) {
		String name = (nameInfix != null ? nameInfix.trim().toLowerCase() : null);
		if (name == null || name.length() == 0) {
			return true;
		}
		if (nameL10nKey != null && nameL10nKey.toLowerCase().contains(name)) {
			return true;
		}
		return translatedName != null && translatedName.toLowerCase().contains(name);
	}

	public static Collection<String> getMatchingDepartmentNameL10nKeys(String nameInfix) {
		ArrayList<String> matchingKeys = new ArrayList<String>();
		String name = (nameInfix != null ? nameInfix.trim().toLowerCase() : null);
		if (name == null || name.length() == 0) {
			return matchingKeys;
		}
		Map<String, String> symbols = CommonUtil.getBundleSymbolMap(getBundle(Locales.USER, departmentsBundleBasename), false);
		Iterator<Map.Entry<String, String>> it = symbols.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, String> entry = it.next();
			if (departmentNameMatches(entry.getKey(), entry.getValue(), nameInfix)) {
				matchingKeys.add(entry.getKey());
			}
		}
		return matchingKeys;
	}

	/**
	 * The texts of an editable localization bundle in the user's language, by key, without the texts that equal their key
	 * (to sort by the texts).
	 */
	public static Map<String, String> getInputFieldL10nTexts(TextBundle bundle) {
		HashMap<String, String> texts = new HashMap<String, String>();
		String baseName = getInputFieldL10nBundleBasename(bundle);
		if (baseName != null) {
			Iterator<Map.Entry<String, String>> it = CommonUtil.getBundleSymbolMap(getBundle(Locales.USER, baseName), false).entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<String, String> entry = it.next();
				if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().equals(entry.getKey())) {
					texts.put(entry.getKey(), entry.getValue());
				}
			}
		}
		return texts;
	}

	/**
	 * The keys of an editable localization bundle whose text (in the user's language) contains the infix,
	 * ignoring case, so filters can match translated texts.
	 */
	public static Collection<String> getMatchingInputFieldL10nKeys(TextBundle bundle, String infix) {
		ArrayList<String> matchingKeys = new ArrayList<String>();
		String lowerCaseInfix = (infix != null ? infix.trim().toLowerCase() : null);
		String baseName = getInputFieldL10nBundleBasename(bundle);
		if (lowerCaseInfix == null || lowerCaseInfix.length() == 0 || baseName == null) {
			return matchingKeys;
		}
		Map<String, String> symbols = CommonUtil.getBundleSymbolMap(getBundle(Locales.USER, baseName), false);
		Iterator<Map.Entry<String, String>> it = symbols.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, String> entry = it.next();
			if (entry.getValue() != null && entry.getValue().toLowerCase().contains(lowerCaseInfix)) {
				matchingKeys.add(entry.getKey());
			}
		}
		return matchingKeys;
	}

	public static String getEcrfFieldStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, ecrfFieldStatusTypesBundleBasename), DefaultMessages.ECRF_FIELD_STATUS_TYPE_NAME);
	}

	public static String getEcrfPDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getEcrfPDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getEcrfPDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, ecrfPdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getEcrfStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, ecrfStatusTypesBundleBasename), DefaultMessages.ECRF_STATUS_TYPE_NAME);
	}

	public static String getEcrfValidationStatusName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, ecrfValidationStatusNamesBundleBasename), DefaultMessages.ECRF_VALIDATION_STATUS_NAME);
	}

	public static String getEventImportanceName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, eventImportanceNamesBundleBasename), DefaultMessages.EVENT_IMPORTANCE_NAME);
	}

	public static String getJobStatusName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, jobStatusNamesBundleBasename), DefaultMessages.JOB_STATUS_NAME);
	}

	public static String getFileModuleName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, fileModuleNamesBundleBasename), DefaultMessages.FILE_MODULE_NAME);
	}

	public static String getJobModuleName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, jobModuleNamesBundleBasename), DefaultMessages.JOB_MODULE_NAME);
	}

	public static String getHolidayName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, holidayBundleBasename), DefaultMessages.HOLIDAY_NAME);
	}

	public static String getHyperlinkCategoryName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, hyperlinkCategoriesBundleBasename), DefaultMessages.HYPERLINK_CATEGORY_NAME);
	}

	public static String getJobTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, jobTypeNamesBundleBasename), DefaultMessages.JOB_TYPE_NAME);
	}

	public static String getJobTypeDescription(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, jobTypeDescriptionsBundleBasename), DefaultMessages.JOB_TYPE_DESCRIPTION);
	}

	public static String getHyperlinkModuleName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, hyperlinkModuleNamesBundleBasename), DefaultMessages.HYPERLINK_MODULE_NAME);
	}

	public static String getHyperlinkTitlePreset(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, hyperlinkTitlePresetsBundleBasename), DefaultMessages.HYPERLINK_TITLE_PRESET);
	}

	public static String getEcrfFieldSection(Locales locale, String section) {
		// sections are no keys of their own: a section without a text stays as it is
		if (CommonUtil.isEmptyString(section)) {
			return section;
		}
		return CommonUtil.getString(section, getBundle(locale, ecrfFieldSectionsBundleBasename), section);
	}

	public static String getInquiryCategory(Locales locale, String category) {
		// categories are no keys of their own: a category without a text stays as it is
		if (CommonUtil.isEmptyString(category)) {
			return category;
		}
		return CommonUtil.getString(category, getBundle(locale, inquiryCategoriesBundleBasename), category);
	}

	public static String getInputFieldL10nBundleBasename(TextBundle bundle) {
		if (bundle != null) {
			switch (bundle) {
				case INPUT_FIELD_NAMES:
					return inputFieldNamesBundleBasename;
				case INPUT_FIELD_TITLES:
					return inputFieldTitlesBundleBasename;
				case INPUT_FIELD_COMMENTS:
					return inputFieldCommentsBundleBasename;
				case INPUT_FIELD_TEXT_PRESETS:
					return inputFieldTextPresetsBundleBasename;
				case INPUT_FIELD_VALIDATION_ERROR_MSGS:
					return inputFieldValidationErrorMsgsBundleBasename;
				case SELECTION_SET_VALUE_NAMES:
					return inputFieldSelectionSetValuesBundleBasename;
				case SELECTION_SET_VALUE_ROWS:
					return inputFieldSelectionSetValueRowsBundleBasename;
				case SELECTION_SET_VALUE_COLUMNS:
					return inputFieldSelectionSetValueColumnsBundleBasename;
				case INPUT_FIELD_UNIT_NAMES:
					return inputFieldUnitsBundleBasename;
				case ECRF_FIELD_SECTIONS:
					return ecrfFieldSectionsBundleBasename;
				case INQUIRY_CATEGORIES:
					return inquiryCategoriesBundleBasename;
				case DEPARTMENT_NAMES:
					return departmentsBundleBasename;
				case TRUSTED_HOSTS:
					return Settings.getTrustedHostsBundleBasename();
				case CV_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.CV_PDF);
				case CV_PDF_LABELS:
					return cvPdfLabelsBundleBasename;
				case TRAINING_RECORD_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.TRAINING_RECORD_PDF);
				case TRAINING_RECORD_PDF_LABELS:
					return trainingRecordPdfLabelsBundleBasename;
				case REIMBURSEMENTS_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.REIMBURSEMENTS_PDF);
				case REIMBURSEMENTS_PDF_LABELS:
					return reimbursementsPdfLabelsBundleBasename;
				case COURSE_PARTICIPANT_LIST_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.COURSE_PARTICIPANT_LIST_PDF);
				case COURSE_PARTICIPANT_LIST_PDF_LABELS:
					return courseParticipantListPdfLabelsBundleBasename;
				case COURSE_CERTIFICATE_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.COURSE_CERTIFICATE_PDF);
				case COURSE_CERTIFICATE_PDF_LABELS:
					return courseCertificatePdfLabelsBundleBasename;
				case ECRF_SPECIFICATION_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.ECRF_SPECIFICATION_PDF);
				case ECRF_SPECIFICATION_PDF_LABELS:
					return ecrfSpecificationPdfLabelsBundleBasename;
				case ECRF_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.ECRF_PDF);
				case ECRF_PDF_LABELS:
					return ecrfPdfLabelsBundleBasename;
				case INQUIRIES_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.INQUIRIES_PDF);
				case INQUIRIES_PDF_LABELS:
					return inquiriesPdfLabelsBundleBasename;
				case PROBAND_LETTER_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.PROBAND_LETTER_PDF);
				case PROBAND_LETTER_PDF_LABELS:
					return probandLetterPdfLabelsBundleBasename;
				case PROBAND_LIST_ENTRY_TAGS_PDF_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.PROBAND_LIST_ENTRY_TAGS_PDF);
				case PROBAND_LIST_ENTRY_TAGS_PDF_LABELS:
					return probandListEntryTagsPdfLabelsBundleBasename;
				case AUDIT_TRAIL_EXCEL_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.AUDIT_TRAIL_EXCEL);
				case AUDIT_TRAIL_EXCEL_LABELS:
					return auditTrailExcelLabelsBundleBasename;
				case TEAM_MEMBERS_EXCEL_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.TEAM_MEMBERS_EXCEL);
				case TEAM_MEMBERS_EXCEL_LABELS:
					return teamMembersExcelLabelsBundleBasename;
				case PROBAND_LIST_EXCEL_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.PROBAND_LIST_EXCEL);
				case PROBAND_LIST_EXCEL_LABELS:
					return probandListExcelLabelsBundleBasename;
				case REIMBURSEMENTS_EXCEL_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.REIMBURSEMENTS_EXCEL);
				case REIMBURSEMENTS_EXCEL_LABELS:
					return reimbursementsExcelLabelsBundleBasename;
				case VISIT_SCHEDULE_EXCEL_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.VISIT_SCHEDULE_EXCEL);
				case VISIT_SCHEDULE_EXCEL_LABELS:
					return visitScheduleExcelLabelsBundleBasename;
				case JOURNAL_EXCEL_SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.JOURNAL_EXCEL);
				case JOURNAL_EXCEL_LABELS:
					return journalExcelLabelsBundleBasename;
				case SETTINGS:
					return Settings.getBundleBasename(Settings.Bundle.SETTINGS);
				default:
			}
		}
		return null;
	}

	public static TextBundle getInputFieldL10nBundle(String baseName) {
		if (baseName != null) {
			for (TextBundle bundle : TextBundle.values()) {
				if (baseName.equals(getInputFieldL10nBundleBasename(bundle))) {
					return bundle;
				}
			}
		}
		return null;
	}

	/**
	 * The default (root) localization texts are the English ones and the fallback of every language,
	 * so English has no texts of its own.
	 */
	public final static String INPUT_FIELD_L10N_ROOT_LANGUAGE = Locale.ENGLISH.getLanguage();

	/**
	 * The languages that can have localization texts of their own: the supported locales except English.
	 */
	public static ArrayList<String> getInputFieldL10nLocales() {
		ArrayList<String> result = new ArrayList<String>();
		Iterator<Locale> it = CoreUtil.getSupportedLocales().iterator();
		while (it.hasNext()) {
			String language = CommonUtil.localeToString(it.next());
			if (!CommonUtil.isEmptyString(language) && !INPUT_FIELD_L10N_ROOT_LANGUAGE.equals(language)) {
				result.add(language);
			}
		}
		return result;
	}

	/**
	 * The effective bundle (classpath, CTSMS_PROPERTIES overloads, database texts, with locale fallback)
	 * of an editable localization bundle, for a locale string ("" or null for the root bundle).
	 */
	public static ResourceBundle getInputFieldL10nBundle(TextBundle bundle, String locale) {
		return CommonUtil.getBundle(getInputFieldL10nBundleBasename(bundle), CommonUtil.isEmptyString(locale) ? Locale.ROOT : CommonUtil.localeFromString(locale));
	}

	/**
	 * The texts of the .properties files (classpath copy and CTSMS_PROPERTIES overloads, without the database texts and
	 * without the locale fallback) of an editable localization bundle, for a locale string ("" or null for the root bundle),
	 * sorted by key; the database texts take precedence over them.
	 */
	public static String getInputFieldL10nPropertiesText(TextBundle bundle, String locale) throws IOException {
		return InputFieldL10nTextUtil.toText(BundleControl.getPropertiesTexts(getInputFieldL10nBundleBasename(bundle),
				CommonUtil.isEmptyString(locale) ? Locale.ROOT : CommonUtil.localeFromString(locale), CommonUtil.class.getClassLoader()));
	}

	// the keys with a text of their own per bundle and locale (see getInputFieldL10nOwnKeys), cleared with the bundle caches:
	// replaced rather than cleared, so a computation still running when it is cleared stores its outdated keys in the dropped map:
	private static volatile ConcurrentHashMap<String, Set<String>> inputFieldL10nOwnKeysCache = new ConcurrentHashMap<String, Set<String>>();

	public static void clearInputFieldL10nOwnKeysCache() {
		inputFieldL10nOwnKeysCache = new ConcurrentHashMap<String, Set<String>>();
	}

	/**
	 * The languages with a text of their own for a key: English for the default texts first (English has no texts of its own,
	 * it shows the default ones), then the supported languages in the order of the supported locales setting. Empty for an empty key.
	 */
	public static ArrayList<String> getInputFieldL10nLocales(TextBundle bundle, String key) {
		ArrayList<String> result = new ArrayList<String>();
		if (bundle != null && !CommonUtil.isEmptyString(key)) {
			ArrayList<String> locales = getInputFieldL10nLocales();
			locales.add(0, "");
			ConcurrentHashMap<String, Set<String>> ownKeysCache = inputFieldL10nOwnKeysCache;
			Iterator<String> it = locales.iterator();
			while (it.hasNext()) {
				String locale = it.next();
				Set<String> ownKeys = ownKeysCache.computeIfAbsent(bundle.name() + "/" + locale,
						k -> Collections.unmodifiableSet(getInputFieldL10nOwnKeys(bundle, locale)));
				if (ownKeys.contains(key)) {
					result.add(locale.length() > 0 ? locale : INPUT_FIELD_L10N_ROOT_LANGUAGE);
				}
			}
		}
		return result;
	}

	/**
	 * The keys with a text in exactly this locale (classpath copy, CTSMS_PROPERTIES overloads, texts edited in the UI),
	 * without the keys a language only takes from the default (root) texts.
	 */
	public static Set<String> getInputFieldL10nOwnKeys(TextBundle bundle, String locale) {
		HashSet<String> keys = new HashSet<String>();
		try {
			// loaded apart from the bundle cache, as the locale alone, without the fallback to the root texts:
			ResourceBundle own = CommonUtil.BUNDLE_CONTROL.newBundle(getInputFieldL10nBundleBasename(bundle),
					CommonUtil.isEmptyString(locale) ? Locale.ROOT : CommonUtil.localeFromString(locale), "java.properties", CommonUtil.class.getClassLoader(), false);
			if (own != null) {
				keys.addAll(own.keySet());
			}
		} catch (IllegalAccessException | InstantiationException | IOException e) {
			throw new RuntimeException(e);
		}
		return keys;
	}

	/**
	 * An input field's title, comments, text preset, validation error message and matrix row/column are optional: an empty key
	 * stays empty, as for a field that is not localized. The placeholder default (e.g. "<input field title>") is only for a key
	 * that is set; for an empty key it showed up in forms, PDFs and REST output, and as the text value of new values.
	 */
	private static String getOptionalInputFieldText(Locales locale, String l10nKey, String bundleBasename, String defaultText) {
		if (CommonUtil.isEmptyString(l10nKey)) {
			return l10nKey;
		}
		return CommonUtil.getString(l10nKey, getBundle(locale, bundleBasename), defaultText);
	}

	public static String getInputFieldComment(Locales locale, String l10nKey) {
		return getOptionalInputFieldText(locale, l10nKey, inputFieldCommentsBundleBasename, DefaultMessages.INPUT_FIELD_COMMENT);
	}

	public static String getInputFieldName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, inputFieldNamesBundleBasename), DefaultMessages.INPUT_FIELD_NAME);
	}

	public static String getInputFieldSelectionSetValueName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, inputFieldSelectionSetValuesBundleBasename), DefaultMessages.INPUT_FIELD_SELECTEION_SET_VALUE_NAME);
	}

	public static String getInputFieldSelectionSetValueRow(Locales locale, String l10nKey) {
		return getOptionalInputFieldText(locale, l10nKey, inputFieldSelectionSetValueRowsBundleBasename, DefaultMessages.INPUT_FIELD_SELECTEION_SET_VALUE_ROW);
	}

	public static String getInputFieldSelectionSetValueColumn(Locales locale, String l10nKey) {
		return getOptionalInputFieldText(locale, l10nKey, inputFieldSelectionSetValueColumnsBundleBasename, DefaultMessages.INPUT_FIELD_SELECTEION_SET_VALUE_COLUMN);
	}

	public static String getInputFieldUnitName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, inputFieldUnitsBundleBasename), DefaultMessages.INPUT_FIELD_UNIT_NAME);
	}

	public static String getInputFieldTextPreset(Locales locale, String l10nKey) {
		return getOptionalInputFieldText(locale, l10nKey, inputFieldTextPresetsBundleBasename, DefaultMessages.INPUT_FIELD_TEXT_PRESET);
	}

	public static String getInputFieldTitle(Locales locale, String l10nKey) {
		return getOptionalInputFieldText(locale, l10nKey, inputFieldTitlesBundleBasename, DefaultMessages.INPUT_FIELD_TITLE);
	}

	public static String getInputFieldL10nTargetName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, inputFieldL10nTargetNamesBundleBasename), l10nKey);
	}

	public static String getInputFieldTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, inputFieldTypeNamesBundleBasename), DefaultMessages.INPUT_FIELD_TYPE_NAME);
	}

	public static String getInputFieldValidationErrorMsg(Locales locale, String l10nKey) {
		return getOptionalInputFieldText(locale, l10nKey, inputFieldValidationErrorMsgsBundleBasename, DefaultMessages.INPUT_FIELD_VALIDATION_ERROR_MSG);
	}

	public static String getInquiriesPDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getInquiriesPDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getInquiriesPDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, inquiriesPdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static ArrayList<String> getInventoryBookingsExcelColumns(Locales locale, String l10nKey, ArrayList<String> defaultValue) {
		return CommonUtil.getValueStringList(l10nKey, getBundle(locale, inventoryBookingsExcelLabelsBundleBasename), defaultValue);
	}

	public static String getInventoryBookingsExcelLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, inventoryBookingsExcelLabelsBundleBasename), defaultName);
	}

	public static String getInventoryCategoryName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, inventoryCategoriesBundleBasename), DefaultMessages.INVENTORY_CATEGORY_NAME);
	}

	public static String getInventoryStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, inventoryStatusTypesBundleBasename), DefaultMessages.INVENTORY_STATUS_TYPE_NAME);
	}

	public static String getInventoryTagName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, inventoryTagsBundleBasename), DefaultMessages.INVENTORY_TAG_NAME);
	}

	public static String getJournalCategoryName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, journalCategoriesBundleBasename), DefaultMessages.JOURNAL_CATEGORY_NAME);
	}

	public static ArrayList<String> getJournalExcelColumns(Locales locale, String l10nKey, ArrayList<String> defaultValue) {
		return getJournalExcelColumns(locale, (Long) null, l10nKey, defaultValue);
	}

	/**
	 * The columns as a department sees them (see {@link DepartmentBundles}).
	 */
	public static ArrayList<String> getJournalExcelColumns(Locales locale, Long departmentId, String l10nKey, ArrayList<String> defaultValue) {
		return CommonUtil.getValueStringList(l10nKey, getBundle(locale, journalExcelLabelsBundleBasename, departmentId), defaultValue);
	}

	public static String getJournalExcelLabel(Locales locale, String l10nKey, String defaultName) {
		return getJournalExcelLabel(locale, (Long) null, l10nKey, defaultName);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getJournalExcelLabel(Locales locale, Long departmentId, String l10nKey, String defaultName) {
		return CommonUtil.getString(l10nKey, getBundle(locale, journalExcelLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getJournalModuleName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, journalModuleNamesBundleBasename), DefaultMessages.JOURNAL_MODULE_NAME);
	}

	public static String getJournalTitlePreset(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, journalTitlePresetsBundleBasename), DefaultMessages.JOURNAL_TITLE_PRESET);
	}

	public static String getLecturerCompetenceName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, lecturerCompetencesBundleBasename), DefaultMessages.LECTURER_COMPETENCE_NAME);
	}

	/**
	 * The language set with default_locale, null if it is empty.
	 */
	public static Locale getDefaultLocale() {
		return defaultLocale;
	}

	private static Locale getPdfLocaleOrUserLocale(Locale pdfLocale) {
		return pdfLocale != null ? pdfLocale : CoreUtil.getUserContext().getLocale();
	}

	public static Locale getLocale(Locales locale) {
		switch (locale) {
			case USER:
				return CoreUtil.getUserContext().getLocale();
			case JOURNAL:
				return journalDatabaseWriteLocale;
			case AUDIT_TRAIL:
				return auditTrailDatabaseWriteLocale;
			case NOTIFICATION:
				return notificationsDatabaseWriteLocale;
			case PROBAND_LIST_STATUS_ENTRY_REASON:
				return probandListStatusReasonsDatabaseWriteLocale;
			case CV_PDF:
				return cvPdfLocale;
			case TRAINING_RECORD_PDF:
				return trainingRecordPdfLocale;
			case REIMBURSEMENTS_PDF:
				return reimbursementsPdfLocale;
			case COURSE_PARTICIPANT_LIST_PDF:
				return courseParticipantListPdfLocale;
			case ECRF_SPECIFICATION_PDF:
				return getPdfLocaleOrUserLocale(ecrfSpecificationPdfLocale);
			case PROBAND_LETTER_PDF:
				return probandLetterPdfLocale;
			case COURSE_CERTIFICATE_PDF:
				return courseCertificatePdfLocale;
			case ECRF_PDF:
				return getPdfLocaleOrUserLocale(ecrfPdfLocale);
			case INQUIRIES_PDF:
				return getPdfLocaleOrUserLocale(inquiriesPdfLocale);
			case PROBAND_LIST_ENTRY_TAGS_PDF:
				return getPdfLocaleOrUserLocale(probandListEntryTagsPdfLocale);
			case DE:
				return Locale.GERMAN;
			case EN:
				return Locale.ENGLISH;
			case DEFAULT:
			default:
				return Locale.getDefault();
		}
	}

	public static Locales getLocales(Locale locale) {
		if (Locale.GERMAN.equals(locale)) {
			return Locales.DE;
		} else if (Locale.ENGLISH.equals(locale)) {
			return Locales.EN;
		}
		return Locales.DEFAULT;
	}

	public static Locales getLocales(String locale) {
		try {
			return getLocales(CommonUtil.localeFromString(locale));
		} catch (Exception e) {
			return Locales.DEFAULT;
		}
	}

	public static String getMaintenanceTitlePreset(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, maintenanceTitlePresetsBundleBasename), DefaultMessages.MAINTENANCE_TITLE_PRESET);
	}

	public static String getMaintenanceTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, maintenanceTypesBundleBasename), DefaultMessages.MAINTENANCE_TYPE_NAME);
	}

	public static String getMassMailStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, massMailStatusTypesBundleBasename), DefaultMessages.MASS_MAIL_STATUS_TYPE_NAME);
	}

	public static String getMassMailTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, massMailTypesBundleBasename), DefaultMessages.MASS_MAIL_TYPE_NAME);
	}

	public static String getMessage(Locales locale, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, messagesBundleBasename), defaultName);
	}

	public static String getMessage(String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(Locales.USER, messagesBundleBasename), defaultName);
	}

	public static String getNotificationMessageTemplate(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, notificationMessageTemplatesBundleBasename), DefaultMessages.NOTIFICATION_MESSAGE_TEMPLATE);
	}

	public static String getOTPRegistrationInfoMessageTemplate(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, otpRegistrationInfoMessageTemplatesBundleBasename), DefaultMessages.OTP_REGISTRATION_INFO_MESSAGE_TEMPLATE);
	}

	/**
	 * The SMS template of a notification type, or null if the type sends no SMS.
	 */
	/**
	 * The SMS template of a notification type, or null if the type has none (CommonUtil.getString would return the key).
	 */
	public static String getNotificationSmsTemplate(Locales locale, String l10nKey) {
		ResourceBundle bundle = getBundle(locale, notificationSmsTemplatesBundleBasename);
		if (bundle == null || CommonUtil.isEmptyString(l10nKey) || !bundle.containsKey(l10nKey)) {
			return null;
		}
		return CommonUtil.getString(l10nKey, bundle, null);
	}

	public static String getOTPMessageTemplate(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, otpMessageTemplatesBundleBasename), DefaultMessages.OTP_MESSAGE_TEMPLATE);
	}

	/**
	 * The e-mail with the code to reset a forgotten password, in the bundle of the one-time code templates.
	 */
	public static String getPasswordResetMessageTemplate(Locales locale) {
		return CommonUtil.getString(PASSWORD_RESET_MESSAGE_TEMPLATE_KEY, getBundle(locale, otpMessageTemplatesBundleBasename), DefaultMessages.PASSWORD_RESET_MESSAGE_TEMPLATE);
	}

	public static String getNotificationSubject(Locales locale, String l10nKey, Object[] args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, notificationSubjectsBundleBasename), DefaultMessages.NOTIFICATION_SUBJECT);
	}

	public static String getNotificationTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, notificationTypeNamesBundleBasename), DefaultMessages.NOTIFICATION_TYPE_NAME);
	}

	public static String getPaymentMethodName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, paymentMethodNamesBundleBasename), DefaultMessages.PAYMENT_METHOD_NAME);
	}

	public static String getVisitScheduleDateModeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, visitScheduleDateModeNamesBundleBasename), DefaultMessages.VISIT_SCHEDULE_DATE_MODE_NAME);
	}

	public static String getPermissionProfileGroupName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, permissionProfileGroupNamesBundleBasename), DefaultMessages.PERMISSION_PROFILE_GROUP_NAME);
	}

	public static String getPermissionProfileName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, permissionProfileNamesBundleBasename), DefaultMessages.PERMISSION_PROFILE_NAME);
	}

	public static String getPrivacyConsentStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, privacyConsentStatusTypeBundleBasename), DefaultMessages.PRIVACY_CONSENT_STATUS_TYPE_NAME);
	}

	public static String getProbandCategoryName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, probandCategoriesBundleBasename), DefaultMessages.PROBAND_CATEGORY_NAME);
	}

	public static String getProbandLetterPDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getProbandLetterPDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getProbandLetterPDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, probandLetterPdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getProbandListEntryTagsPDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getProbandListEntryTagsPDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getProbandListEntryTagsPDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, probandListEntryTagsPdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static ArrayList<String> getProbandListExcelColumns(Locales locale, String l10nKey, ArrayList<String> defaultValue) {
		return getProbandListExcelColumns(locale, (Long) null, l10nKey, defaultValue);
	}

	/**
	 * The columns as a department sees them (see {@link DepartmentBundles}).
	 */
	public static ArrayList<String> getProbandListExcelColumns(Locales locale, Long departmentId, String l10nKey, ArrayList<String> defaultValue) {
		return CommonUtil.getValueStringList(l10nKey, getBundle(locale, probandListExcelLabelsBundleBasename, departmentId), defaultValue);
	}

	public static String getProbandListExcelLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getProbandListExcelLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getProbandListExcelLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, probandListExcelLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getProbandListStatusReason(Locales locale, String l10nKey, String defaultReason, Object[] args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, probandListStatusReasonsBundleBasename), defaultReason);
	}

	public static String getProbandListStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, probandListStatusTypesBundleBasename), DefaultMessages.PROBAND_LIST_STATUS_TYPE_NAME);
	}

	public static String getProbandStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, probandStatusTypesBundleBasename), DefaultMessages.PROBAND_STATUS_TYPE_NAME);
	}

	public static String getProbandTagName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, probandTagsBundleBasename), DefaultMessages.PROBAND_TAG_NAME);
	}

	public static String getRandomizationModeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, randomizationModeNamesBundleBasename), DefaultMessages.RANDOMIZATION_MODE_NAME);
	}

	public static ArrayList<String> getReimbursementsExcelColumns(Locales locale, String l10nKey, ArrayList<String> defaultValue) {
		return getReimbursementsExcelColumns(locale, (Long) null, l10nKey, defaultValue);
	}

	/**
	 * The columns as a department sees them (see {@link DepartmentBundles}).
	 */
	public static ArrayList<String> getReimbursementsExcelColumns(Locales locale, Long departmentId, String l10nKey, ArrayList<String> defaultValue) {
		return CommonUtil.getValueStringList(l10nKey, getBundle(locale, reimbursementsExcelLabelsBundleBasename, departmentId), defaultValue);
	}

	public static String getReimbursementsExcelLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getReimbursementsExcelLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getReimbursementsExcelLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, reimbursementsExcelLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getReimbursementsPDFLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getReimbursementsPDFLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getReimbursementsPDFLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, reimbursementsPdfLabelsBundleBasename, departmentId), defaultName);
	}

	public static ArrayList<String> getSearchResultExcelColumns(Locales locale, String l10nKey, ArrayList<String> defaultValue) {
		return CommonUtil.getValueStringList(l10nKey, getBundle(locale, searchResultExcelLabelsBundleBasename), defaultValue);
	}

	public static String getSearchResultExcelLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, searchResultExcelLabelsBundleBasename), defaultName);
	}

	public static String getSexName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, sexNamesBundleBasename), DefaultMessages.SEX_NAME);
	}

	public static String getSponsoringTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, sponsoringTypesBundleBasename), DefaultMessages.SPONSORING_TYPE_NAME);
	}

	public static String getStaffCategoryName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, staffCategoriesBundleBasename), DefaultMessages.STAFF_CATEGORY_NAME);
	}

	public static String getStaffStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, staffStatusTypesBundleBasename), DefaultMessages.STAFF_STATUS_TYPE_NAME);
	}

	public static String getStaffTagName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, staffTagsBundleBasename), DefaultMessages.STAFF_TAG_NAME);
	}

	public static String getString(Locales locale, String l10nKey, String defaultName) {
		return CommonUtil.getString(l10nKey, getBundle(locale, messagesBundleBasename), defaultName);
	}

	public static String getString(String l10nKey, String defaultName) {
		return CommonUtil.getString(l10nKey, getBundle(Locales.USER, messagesBundleBasename), defaultName);
	}

	public static String getSurveyStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, surveyStatusTypesBundleBasename), DefaultMessages.SURVEY_STATUS_TYPE_NAME);
	}

	public static String getSystemMessageComment(Locales locale, String l10nKey, Object[] args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, systemMessageCommentsBundleBasename), DefaultMessages.SYSTEM_MESSAGE_COMMENT);
	}

	public static String getSystemMessageCommentFieldLabel(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, systemMessageCommentFieldLabelsBundleBasename), DefaultMessages.SYSTEM_MESSAGE_COMMENT_FIELD_LABEL);
	}

	public static String getSystemMessageTitle(Locales locale, String l10nKey, Object[] args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, systemMessageTitlesBundleBasename), DefaultMessages.SYSTEM_MESSAGE_TITLE);
	}

	public static String getSystemMessageTitleFormat(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, systemMessageTitlesBundleBasename), null);
	}

	public static String getTeamMemberRoleName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, teamMemberRolesBundleBasename), DefaultMessages.TEAM_MEMBER_ROLE_NAME);
	}

	public static ArrayList<String> getTeamMembersExcelColumns(Locales locale, String l10nKey, ArrayList<String> defaultValue) {
		return getTeamMembersExcelColumns(locale, (Long) null, l10nKey, defaultValue);
	}

	/**
	 * The columns as a department sees them (see {@link DepartmentBundles}).
	 */
	public static ArrayList<String> getTeamMembersExcelColumns(Locales locale, Long departmentId, String l10nKey, ArrayList<String> defaultValue) {
		return CommonUtil.getValueStringList(l10nKey, getBundle(locale, teamMembersExcelLabelsBundleBasename, departmentId), defaultValue);
	}

	public static String getTeamMembersExcelLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getTeamMembersExcelLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getTeamMembersExcelLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, teamMembersExcelLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getTimelineEventTitlePreset(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, timelineEventTitlePresetsBundleBasename), DefaultMessages.TIMELINE_EVENT_TITLE_PRESET);
	}

	public static String getTimelineEventTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, timelineEventTypesBundleBasename), DefaultMessages.TIMELINE_EVENT_TYPE_NAME);
	}

	public static String getTrialStatusTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, trialStatusTypesBundleBasename), DefaultMessages.TRIAL_STATUS_TYPE_NAME);
	}

	public static String getTrialTagName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, trialTagsBundleBasename), DefaultMessages.TRIAL_TAG_NAME);
	}

	public static String getTrialTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, trialTypesBundleBasename), DefaultMessages.TRIAL_TYPE_NAME);
	}

	public static String getVariablePeriodName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, variablePeriodNamesBundleBasename), DefaultMessages.VARIABLE_PERIOD_NAME);
	}

	public static String getOTPAuthenticatorTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, otpAuthenticatorTypeNamesBundleBasename), DefaultMessages.OTP_AUTHENTICATOR_TYPE_NAME);
	}

	public static ArrayList<String> getVisitScheduleExcelColumns(Locales locale, String l10nKey, ArrayList<String> defaultValue) {
		return getVisitScheduleExcelColumns(locale, (Long) null, l10nKey, defaultValue);
	}

	/**
	 * The columns as a department sees them (see {@link DepartmentBundles}).
	 */
	public static ArrayList<String> getVisitScheduleExcelColumns(Locales locale, Long departmentId, String l10nKey, ArrayList<String> defaultValue) {
		return CommonUtil.getValueStringList(l10nKey, getBundle(locale, visitScheduleExcelLabelsBundleBasename, departmentId), defaultValue);
	}

	public static String getVisitScheduleExcelLabel(Locales locale, String l10nKey, String defaultName, Object... args) {
		return getVisitScheduleExcelLabel(locale, (Long) null, l10nKey, defaultName, args);
	}

	/**
	 * The label as a department sees it (see {@link DepartmentBundles}).
	 */
	public static String getVisitScheduleExcelLabel(Locales locale, Long departmentId, String l10nKey, String defaultName, Object... args) {
		return CommonUtil.getMessage(l10nKey, args, getBundle(locale, visitScheduleExcelLabelsBundleBasename, departmentId), defaultName);
	}

	public static String getVisitTypeName(Locales locale, String l10nKey) {
		return CommonUtil.getString(l10nKey, getBundle(locale, visitTypesBundleBasename), DefaultMessages.VISIT_TYPE_NAME);
	}

	/**
	 * @param args a ProtectedMessageArgument (a token) is shown in the message, but kept masked in the message arguments
	 *            for the error log (getLogMessage)
	 */
	public static AuthenticationException initAuthenticationException(String errorCode, Object... args) {
		String message = CommonUtil.getMessage(errorCode, ProtectedMessageArgument.unwrap(args), getBundle(Locales.USER, authenticationExceptionMessagesBundleBasename),
				DefaultMessages.AUTHENTICATIONEXCEPTION_MESSAGE);
		AuthenticationException result = new AuthenticationException(message);
		result.setErrorCode(errorCode);
		result.setMessageArguments(ProtectedMessageArgument.mask(args));
		return result;
	}

	public static AuthorisationException initAuthorisationException(String errorCode, Object... args) {
		String message = CommonUtil.getMessage(errorCode, args, getBundle(Locales.USER, authorisationExceptionMessagesBundleBasename),
				DefaultMessages.AUTHORISATIONEXCEPTION_MESSAGE);
		AuthorisationException result = new AuthorisationException(message);
		result.setErrorCode(errorCode);
		return result;
	}

	/**
	 * @param args a ProtectedMessageArgument is shown in the message, but kept masked in the message arguments for the error
	 *            log (getLogMessage)
	 */
	public static ServiceException initServiceException(String errorCode, Object... args) {
		String message = CommonUtil.getMessage(errorCode, ProtectedMessageArgument.unwrap(args), getBundle(Locales.USER, serviceExceptionMessagesBundleBasename),
				DefaultMessages.SERVICEEXCEPTION_MESSAGE);
		ServiceException result = new ServiceException(message);
		result.setErrorCode(errorCode);
		result.setMessageArguments(ProtectedMessageArgument.mask(args));
		return result;
	}

	/**
	 * The message of an exception for the error log and the log lines, with the personal data and tokens in it
	 * (ProtectedMessageArgument) masked.
	 */
	public static String getLogMessage(Throwable t) {
		if (t instanceof ServiceException && ((ServiceException) t).getMessageArguments() != null) {
			ServiceException e = (ServiceException) t;
			return CommonUtil.getMessage(e.getErrorCode(), e.getMessageArguments(), getBundle(Locales.USER, serviceExceptionMessagesBundleBasename),
					DefaultMessages.SERVICEEXCEPTION_MESSAGE);
		} else if (t instanceof AuthenticationException && ((AuthenticationException) t).getMessageArguments() != null) {
			AuthenticationException e = (AuthenticationException) t;
			return CommonUtil.getMessage(e.getErrorCode(), e.getMessageArguments(), getBundle(Locales.USER, authenticationExceptionMessagesBundleBasename),
					DefaultMessages.AUTHENTICATIONEXCEPTION_MESSAGE);
		}
		return t.getMessage();
	}

	private L10nUtil() {
	}

	/**
	 * For the PDFs that print input fields (their texts are localized for the user) and default_locale:
	 * an empty setting gives null, the PDF then follows the locale of the user, the start screen the browser.
	 */
	private Locale getLocaleFromStringOrUser(String locale) {
		if (CommonUtil.isEmptyString(locale)) {
			return null;
		}
		return getLocaleFromString(locale);
	}

	private Locale getLocaleFromString(String locale) {
		if (CoreUtil.checkSystemLocale(locale)) {
			return CommonUtil.localeFromString(locale);
		} else {
			throw new IllegalArgumentException(getMessage(MessageCodes.INVALID_LOCALE, DefaultMessages.INVALID_LOCALE, locale));
		}
	}

	@Autowired(required = true)
	public void setAddressTypesBundleBasename(
			String addressTypesBundleBasename) {
		L10nUtil.addressTypesBundleBasename = addressTypesBundleBasename;
		getBundle(Locales.DEFAULT, addressTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setAuditTrailChangeCommentFieldLabelsBundleBasename(
			String auditTrailChangeCommentFieldLabelsBundleBasename) {
		L10nUtil.auditTrailChangeCommentFieldLabelsBundleBasename = auditTrailChangeCommentFieldLabelsBundleBasename;
		getBundle(Locales.DEFAULT, auditTrailChangeCommentFieldLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setAuditTrailDatabaseWriteLocale(
			String auditTrailDatabaseWriteLocale) {
		L10nUtil.auditTrailDatabaseWriteLocale = getLocaleFromString(auditTrailDatabaseWriteLocale);
	}

	@Autowired(required = true)
	public void setAuditTrailExcelLabelsBundleBasename(
			String auditTrailExcelLabelsBundleBasename) {
		L10nUtil.auditTrailExcelLabelsBundleBasename = auditTrailExcelLabelsBundleBasename;
		getBundle(Locales.DEFAULT, auditTrailExcelLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setAuthenticationExceptionMessagesBundleBasename(
			String authenticationExceptionMessagesBundleBasename) {
		L10nUtil.authenticationExceptionMessagesBundleBasename = authenticationExceptionMessagesBundleBasename;
		getBundle(Locales.DEFAULT, authenticationExceptionMessagesBundleBasename);
	}

	@Autowired(required = true)
	public void setAuthenticationTypeNamesBundleBasename(
			String authenticationTypeNamesBundleBasename) {
		L10nUtil.authenticationTypeNamesBundleBasename = authenticationTypeNamesBundleBasename;
		getBundle(Locales.DEFAULT, authenticationTypeNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setAuthorisationExceptionMessagesBundleBasename(
			String authorisationExceptionMessagesBundleBasename) {
		L10nUtil.authorisationExceptionMessagesBundleBasename = authorisationExceptionMessagesBundleBasename;
		getBundle(Locales.DEFAULT, authorisationExceptionMessagesBundleBasename);
	}

	@Autowired(required = true)
	public void setContactDetailTypesBundleBasename(
			String contactDetailTypesBundleBasename) {
		L10nUtil.contactDetailTypesBundleBasename = contactDetailTypesBundleBasename;
		getBundle(Locales.DEFAULT, contactDetailTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setCourseCategoriesBundleBasename(
			String courseCategoriesBundleBasename) {
		L10nUtil.courseCategoriesBundleBasename = courseCategoriesBundleBasename;
		getBundle(Locales.DEFAULT, courseCategoriesBundleBasename);
	}

	@Autowired(required = true)
	public void setCourseCertificatePdfLabelsBundleBasename(
			String courseCertificatePdfLabelsBundleBasename) {
		L10nUtil.courseCertificatePdfLabelsBundleBasename = courseCertificatePdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, courseCertificatePdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setCourseCertificatePdfLocale(
			String courseCertificatePdfLocale) {
		L10nUtil.courseCertificatePdfLocale = getLocaleFromString(courseCertificatePdfLocale);
	}

	@Autowired(required = true)
	public void setCourseParticipantListPdfLabelsBundleBasename(
			String courseParticipantListPdfLabelsBundleBasename) {
		L10nUtil.courseParticipantListPdfLabelsBundleBasename = courseParticipantListPdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, courseParticipantListPdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setEcrfSpecificationPdfLabelsBundleBasename(
			String ecrfSpecificationPdfLabelsBundleBasename) {
		L10nUtil.ecrfSpecificationPdfLabelsBundleBasename = ecrfSpecificationPdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, ecrfSpecificationPdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setCourseParticipantListPdfLocale(
			String courseParticipantListPdfLocale) {
		L10nUtil.courseParticipantListPdfLocale = getLocaleFromString(courseParticipantListPdfLocale);
	}

	@Autowired(required = true)
	public void setEcrfSpecificationPdfLocale(
			String ecrfSpecificationPdfLocale) {
		L10nUtil.ecrfSpecificationPdfLocale = getLocaleFromStringOrUser(ecrfSpecificationPdfLocale);
	}

	@Autowired(required = true)
	public void setCourseParticipationStatusTypesBundleBasename(
			String courseParticipationStatusTypesBundleBasename) {
		L10nUtil.courseParticipationStatusTypesBundleBasename = courseParticipationStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, courseParticipationStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setCriterionPropertiesBundleBasename(
			String criterionPropertiesBundleBasename) {
		L10nUtil.criterionPropertiesBundleBasename = criterionPropertiesBundleBasename;
		getBundle(Locales.DEFAULT, criterionPropertiesBundleBasename);
	}

	@Autowired(required = true)
	public void setCriterionRestrictionsBundleBasename(
			String criterionRestrictionsBundleBasename) {
		L10nUtil.criterionRestrictionsBundleBasename = criterionRestrictionsBundleBasename;
		getBundle(Locales.DEFAULT, criterionRestrictionsBundleBasename);
	}

	@Autowired(required = true)
	public void setCriterionTiesBundleBasename(
			String criterionTiesBundleBasename) {
		L10nUtil.criterionTiesBundleBasename = criterionTiesBundleBasename;
		getBundle(Locales.DEFAULT, criterionTiesBundleBasename);
	}

	@Autowired(required = true)
	public void setCvPdfLabelsBundleBasename(
			String cvPdfLabelsBundleBasename) {
		L10nUtil.cvPdfLabelsBundleBasename = cvPdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, cvPdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setTrainingRecordPdfLabelsBundleBasename(
			String trainingRecordPdfLabelsBundleBasename) {
		L10nUtil.trainingRecordPdfLabelsBundleBasename = trainingRecordPdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, trainingRecordPdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setCvPdfLocale(
			String cvPdfLocale) {
		L10nUtil.cvPdfLocale = getLocaleFromString(cvPdfLocale);
	}

	@Autowired(required = true)
	public void setTrainingRecordPdfLocale(
			String trainingRecordPdfLocale) {
		L10nUtil.trainingRecordPdfLocale = getLocaleFromString(trainingRecordPdfLocale);
	}

	@Autowired(required = true)
	public void setCvSectionDescriptionBundleBasename(
			String cvSectionDescriptionBundleBasename) {
		L10nUtil.cvSectionDescriptionBundleBasename = cvSectionDescriptionBundleBasename;
		getBundle(Locales.DEFAULT, cvSectionDescriptionBundleBasename);
	}

	@Autowired(required = true)
	public void setCvSectionsBundleBasename(
			String cvSectionsBundleBasename) {
		L10nUtil.cvSectionsBundleBasename = cvSectionsBundleBasename;
		getBundle(Locales.DEFAULT, cvSectionsBundleBasename);
	}

	@Autowired(required = true)
	public void setCvSectionTitlePresetBundleBasename(
			String cvSectionTitlePresetBundleBasename) {
		L10nUtil.cvSectionTitlePresetBundleBasename = cvSectionTitlePresetBundleBasename;
		getBundle(Locales.DEFAULT, cvSectionTitlePresetBundleBasename);
	}

	@Autowired(required = true)
	public void setTrainingRecordSectionDescriptionBundleBasename(
			String trainingRecordSectionDescriptionBundleBasename) {
		L10nUtil.trainingRecordSectionDescriptionBundleBasename = trainingRecordSectionDescriptionBundleBasename;
		getBundle(Locales.DEFAULT, trainingRecordSectionDescriptionBundleBasename);
	}

	@Autowired(required = true)
	public void setTrainingRecordSectionsBundleBasename(
			String trainingRecordSectionsBundleBasename) {
		L10nUtil.trainingRecordSectionsBundleBasename = trainingRecordSectionsBundleBasename;
		getBundle(Locales.DEFAULT, trainingRecordSectionsBundleBasename);
	}

	@Autowired(required = true)
	public void setDbModuleNamesBundleBasename(
			String dbModuleNamesBundleBasename) {
		L10nUtil.dbModuleNamesBundleBasename = dbModuleNamesBundleBasename;
		getBundle(Locales.DEFAULT, dbModuleNamesBundleBasename);
	}

	/**
	 * Empty: there is no fixed language, pages without login (start screen) follow the browser. The JVM then runs in
	 * English (the language of the root bundles), whatever the language of the operating system is.
	 */
	@Autowired(required = true)
	public void setDefaultLocale(
			String locale) {
		defaultLocale = getLocaleFromStringOrUser(locale);
		Locale.setDefault(defaultLocale != null ? defaultLocale : Locale.ENGLISH);
	}

	@Autowired(required = true)
	public void setDepartmentsBundleBasename(
			String departmentsBundleBasename) {
		L10nUtil.departmentsBundleBasename = departmentsBundleBasename;
		getBundle(Locales.DEFAULT, departmentsBundleBasename);
	}

	@Autowired(required = true)
	public void setEcrfFieldStatusTypesBundleBasename(
			String ecrfFieldStatusTypesBundleBasename) {
		L10nUtil.ecrfFieldStatusTypesBundleBasename = ecrfFieldStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, ecrfFieldStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setEcrfPdfLabelsBundleBasename(
			String ecrfPdfLabelsBundleBasename) {
		L10nUtil.ecrfPdfLabelsBundleBasename = ecrfPdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, ecrfPdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setEcrfPdfLocale(
			String ecrfPdfLocale) {
		L10nUtil.ecrfPdfLocale = getLocaleFromStringOrUser(ecrfPdfLocale);
	}

	@Autowired(required = true)
	public void setEcrfStatusTypesBundleBasename(
			String ecrfStatusTypesBundleBasename) {
		L10nUtil.ecrfStatusTypesBundleBasename = ecrfStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, ecrfStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setEcrfValidationStatusNamesBundleBasename(
			String ecrfValidationStatusNamesBundleBasename) {
		L10nUtil.ecrfValidationStatusNamesBundleBasename = ecrfValidationStatusNamesBundleBasename;
		getBundle(Locales.DEFAULT, ecrfValidationStatusNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setEventImportanceNamesBundleBasename(
			String eventImportanceNamesBundleBasename) {
		L10nUtil.eventImportanceNamesBundleBasename = eventImportanceNamesBundleBasename;
		getBundle(Locales.DEFAULT, eventImportanceNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setJobStatusNamesBundleBasename(
			String jobStatusNamesBundleBasename) {
		L10nUtil.jobStatusNamesBundleBasename = jobStatusNamesBundleBasename;
		getBundle(Locales.DEFAULT, jobStatusNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setFileModuleNamesBundleBasename(
			String fileModuleNamesBundleBasename) {
		L10nUtil.fileModuleNamesBundleBasename = fileModuleNamesBundleBasename;
		getBundle(Locales.DEFAULT, fileModuleNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setJobModuleNamesBundleBasename(
			String jobModuleNamesBundleBasename) {
		L10nUtil.jobModuleNamesBundleBasename = jobModuleNamesBundleBasename;
		getBundle(Locales.DEFAULT, jobModuleNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setHolidayBundleBasename(
			String holidayBundleBasename) {
		L10nUtil.holidayBundleBasename = holidayBundleBasename;
		getBundle(Locales.DEFAULT, holidayBundleBasename);
	}

	@Autowired(required = true)
	public void setHyperlinkCategoriesBundleBasename(
			String hyperlinkCategoriesBundleBasename) {
		L10nUtil.hyperlinkCategoriesBundleBasename = hyperlinkCategoriesBundleBasename;
		getBundle(Locales.DEFAULT, hyperlinkCategoriesBundleBasename);
	}

	@Autowired(required = true)
	public void setJobTypeNamesBundleBasename(
			String jobTypeNamesBundleBasename) {
		L10nUtil.jobTypeNamesBundleBasename = jobTypeNamesBundleBasename;
		getBundle(Locales.DEFAULT, jobTypeNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setJobTypeDescriptionsBundleBasename(
			String jobTypeDescriptionsBundleBasename) {
		L10nUtil.jobTypeDescriptionsBundleBasename = jobTypeDescriptionsBundleBasename;
		getBundle(Locales.DEFAULT, jobTypeDescriptionsBundleBasename);
	}

	@Autowired(required = true)
	public void setHyperlinkModuleNamesBundleBasename(
			String hyperlinkModuleNamesBundleBasename) {
		L10nUtil.hyperlinkModuleNamesBundleBasename = hyperlinkModuleNamesBundleBasename;
		getBundle(Locales.DEFAULT, hyperlinkModuleNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setHyperlinkTitlePresetsBundleBasename(
			String hyperlinkTitlePresetsBundleBasename) {
		L10nUtil.hyperlinkTitlePresetsBundleBasename = hyperlinkTitlePresetsBundleBasename;
		getBundle(Locales.DEFAULT, hyperlinkTitlePresetsBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldL10nTargetNamesBundleBasename(
			String inputFieldL10nTargetNamesBundleBasename) {
		L10nUtil.inputFieldL10nTargetNamesBundleBasename = inputFieldL10nTargetNamesBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldL10nTargetNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setEcrfFieldSectionsBundleBasename(
			String ecrfFieldSectionsBundleBasename) {
		L10nUtil.ecrfFieldSectionsBundleBasename = ecrfFieldSectionsBundleBasename;
		getBundle(Locales.DEFAULT, ecrfFieldSectionsBundleBasename);
	}

	@Autowired(required = true)
	public void setInquiryCategoriesBundleBasename(
			String inquiryCategoriesBundleBasename) {
		L10nUtil.inquiryCategoriesBundleBasename = inquiryCategoriesBundleBasename;
		getBundle(Locales.DEFAULT, inquiryCategoriesBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldCommentsBundleBasename(
			String inputFieldCommentsBundleBasename) {
		L10nUtil.inputFieldCommentsBundleBasename = inputFieldCommentsBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldCommentsBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldNamesBundleBasename(
			String inputFieldNamesBundleBasename) {
		L10nUtil.inputFieldNamesBundleBasename = inputFieldNamesBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldSelectionSetValuesBundleBasename(
			String inputFieldSelectionSetValuesBundleBasename) {
		L10nUtil.inputFieldSelectionSetValuesBundleBasename = inputFieldSelectionSetValuesBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldSelectionSetValuesBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldSelectionSetValueRowsBundleBasename(
			String inputFieldSelectionSetValueRowsBundleBasename) {
		L10nUtil.inputFieldSelectionSetValueRowsBundleBasename = inputFieldSelectionSetValueRowsBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldSelectionSetValueRowsBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldSelectionSetValueColumnsBundleBasename(
			String inputFieldSelectionSetValueColumnsBundleBasename) {
		L10nUtil.inputFieldSelectionSetValueColumnsBundleBasename = inputFieldSelectionSetValueColumnsBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldSelectionSetValueColumnsBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldUnitsBundleBasename(
			String inputFieldUnitsBundleBasename) {
		L10nUtil.inputFieldUnitsBundleBasename = inputFieldUnitsBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldUnitsBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldTextPresetsBundleBasename(
			String inputFieldTextPresetsBundleBasename) {
		L10nUtil.inputFieldTextPresetsBundleBasename = inputFieldTextPresetsBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldTextPresetsBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldTitlesBundleBasename(
			String inputFieldTitlesBundleBasename) {
		L10nUtil.inputFieldTitlesBundleBasename = inputFieldTitlesBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldTitlesBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldTypeNamesBundleBasename(
			String inputFieldTypeNamesBundleBasename) {
		L10nUtil.inputFieldTypeNamesBundleBasename = inputFieldTypeNamesBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldTypeNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setInputFieldValidationErrorMsgsBundleBasename(
			String inputFieldValidationErrorMsgsBundleBasename) {
		L10nUtil.inputFieldValidationErrorMsgsBundleBasename = inputFieldValidationErrorMsgsBundleBasename;
		getBundle(Locales.DEFAULT, inputFieldValidationErrorMsgsBundleBasename);
	}

	@Autowired(required = true)
	public void setInquiriesPdfLabelsBundleBasename(
			String inquiriesPdfLabelsBundleBasename) {
		L10nUtil.inquiriesPdfLabelsBundleBasename = inquiriesPdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, inquiriesPdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setInquiriesPdfLocale(
			String inquiriesPdfLocale) {
		L10nUtil.inquiriesPdfLocale = getLocaleFromStringOrUser(inquiriesPdfLocale);
	}

	@Autowired(required = true)
	public void setInventoryBookingsExcelLabelsBundleBasename(
			String inventoryBookingsExcelLabelsBundleBasename) {
		L10nUtil.inventoryBookingsExcelLabelsBundleBasename = inventoryBookingsExcelLabelsBundleBasename;
		getBundle(Locales.DEFAULT, inventoryBookingsExcelLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setInventoryCategoriesBundleBasename(
			String inventoryCategoriesBundleBasename) {
		L10nUtil.inventoryCategoriesBundleBasename = inventoryCategoriesBundleBasename;
		getBundle(Locales.DEFAULT, inventoryCategoriesBundleBasename);
	}

	@Autowired(required = true)
	public void setInventoryStatusTypesBundleBasename(
			String inventoryStatusTypesBundleBasename) {
		L10nUtil.inventoryStatusTypesBundleBasename = inventoryStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, inventoryStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setInventoryTagsBundleBasename(
			String inventoryTagsBundleBasename) {
		L10nUtil.inventoryTagsBundleBasename = inventoryTagsBundleBasename;
		getBundle(Locales.DEFAULT, inventoryTagsBundleBasename);
	}

	@Autowired(required = true)
	public void setJournalCategoriesBundleBasename(
			String journalCategoriesBundleBasename) {
		L10nUtil.journalCategoriesBundleBasename = journalCategoriesBundleBasename;
		getBundle(Locales.DEFAULT, journalCategoriesBundleBasename);
	}

	@Autowired(required = true)
	public void setJournalDatabaseWriteLocale(
			String journalDatabaseWriteLocale) {
		L10nUtil.journalDatabaseWriteLocale = getLocaleFromString(journalDatabaseWriteLocale);
	}

	@Autowired(required = true)
	public void setJournalExcelLabelsBundleBasename(
			String journalExcelLabelsBundleBasename) {
		L10nUtil.journalExcelLabelsBundleBasename = journalExcelLabelsBundleBasename;
		getBundle(Locales.DEFAULT, journalExcelLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setJournalModuleNamesBundleBasename(
			String journalModuleNamesBundleBasename) {
		L10nUtil.journalModuleNamesBundleBasename = journalModuleNamesBundleBasename;
		getBundle(Locales.DEFAULT, journalModuleNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setJournalTitlePresetsBundleBasename(
			String journalTitlePresetsBundleBasename) {
		L10nUtil.journalTitlePresetsBundleBasename = journalTitlePresetsBundleBasename;
		getBundle(Locales.DEFAULT, journalTitlePresetsBundleBasename);
	}

	@Autowired(required = true)
	public void setLecturerCompetencesBundleBasename(
			String lecturerCompetencesBundleBasename) {
		L10nUtil.lecturerCompetencesBundleBasename = lecturerCompetencesBundleBasename;
		getBundle(Locales.DEFAULT, lecturerCompetencesBundleBasename);
	}

	@Autowired(required = true)
	public void setMaintenanceTitlePresetsBundleBasename(
			String maintenanceTitlePresetsBundleBasename) {
		L10nUtil.maintenanceTitlePresetsBundleBasename = maintenanceTitlePresetsBundleBasename;
		getBundle(Locales.DEFAULT, maintenanceTitlePresetsBundleBasename);
	}

	@Autowired(required = true)
	public void setMaintenanceTypesBundleBasename(
			String maintenanceTypesBundleBasename) {
		L10nUtil.maintenanceTypesBundleBasename = maintenanceTypesBundleBasename;
		getBundle(Locales.DEFAULT, maintenanceTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setMassMailStatusTypesBundleBasename(
			String massMailStatusTypesBundleBasename) {
		L10nUtil.massMailStatusTypesBundleBasename = massMailStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, massMailStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setMassMailTypesBundleBasename(
			String massMailTypesBundleBasename) {
		L10nUtil.massMailTypesBundleBasename = massMailTypesBundleBasename;
		getBundle(Locales.DEFAULT, massMailTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setMessagesBundleBasename(
			String messagesBundleBasename) {
		L10nUtil.messagesBundleBasename = messagesBundleBasename;
		getBundle(Locales.DEFAULT, messagesBundleBasename);
	}

	@Autowired(required = true)
	public void setNotificationMessageTemplatesBundleBasename(
			String notificationMessageTemplatesBundleBasename) {
		L10nUtil.notificationMessageTemplatesBundleBasename = notificationMessageTemplatesBundleBasename;
		getBundle(Locales.DEFAULT, notificationMessageTemplatesBundleBasename);
	}

	@Autowired(required = true)
	public void setNotificationsDatabaseWriteLocale(
			String notificationsDatabaseWriteLocale) {
		L10nUtil.notificationsDatabaseWriteLocale = getLocaleFromString(notificationsDatabaseWriteLocale);
	}

	@Autowired(required = true)
	public void setNotificationSubjectsBundleBasename(
			String notificationSubjectsBundleBasename) {
		L10nUtil.notificationSubjectsBundleBasename = notificationSubjectsBundleBasename;
		getBundle(Locales.DEFAULT, notificationSubjectsBundleBasename);
	}

	@Autowired(required = true)
	public void setNotificationTypeNamesBundleBasename(
			String notificationTypeNamesBundleBasename) {
		L10nUtil.notificationTypeNamesBundleBasename = notificationTypeNamesBundleBasename;
		getBundle(Locales.DEFAULT, notificationTypeNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setPaymentMethodNamesBundleBasename(
			String paymentMethodNamesBundleBasename) {
		L10nUtil.paymentMethodNamesBundleBasename = paymentMethodNamesBundleBasename;
		getBundle(Locales.DEFAULT, paymentMethodNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setVisitScheduleDateModeNamesBundleBasename(
			String visitScheduleDateModeNamesBundleBasename) {
		L10nUtil.visitScheduleDateModeNamesBundleBasename = visitScheduleDateModeNamesBundleBasename;
		getBundle(Locales.DEFAULT, visitScheduleDateModeNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setPermissionProfileGroupNamesBundleBasename(
			String permissionProfileGroupNamesBundleBasename) {
		L10nUtil.permissionProfileGroupNamesBundleBasename = permissionProfileGroupNamesBundleBasename;
		getBundle(Locales.DEFAULT, permissionProfileGroupNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setPermissionProfileNamesBundleBasename(
			String permissionProfileNamesBundleBasename) {
		L10nUtil.permissionProfileNamesBundleBasename = permissionProfileNamesBundleBasename;
		getBundle(Locales.DEFAULT, permissionProfileNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setPrivacyConsentStatusTypeBundleBasename(
			String privacyConsentStatusTypeBundleBasename) {
		L10nUtil.privacyConsentStatusTypeBundleBasename = privacyConsentStatusTypeBundleBasename;
		getBundle(Locales.DEFAULT, privacyConsentStatusTypeBundleBasename);
	}

	@Autowired(required = true)
	public void setProbandCategoriesBundleBasename(
			String probandCategoriesBundleBasename) {
		L10nUtil.probandCategoriesBundleBasename = probandCategoriesBundleBasename;
		getBundle(Locales.DEFAULT, probandCategoriesBundleBasename);
	}

	@Autowired(required = true)
	public void setProbandLetterPdfLabelsBundleBasename(
			String probandLetterPdfLabelsBundleBasename) {
		L10nUtil.probandLetterPdfLabelsBundleBasename = probandLetterPdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, probandLetterPdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setProbandLetterPdfLocale(
			String probandLetterPdfLocale) {
		L10nUtil.probandLetterPdfLocale = getLocaleFromString(probandLetterPdfLocale);
	}

	@Autowired(required = true)
	public void setProbandListEntryTagsPdfLabelsBundleBasename(
			String probandListEntryTagsPdfLabelsBundleBasename) {
		L10nUtil.probandListEntryTagsPdfLabelsBundleBasename = probandListEntryTagsPdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, probandListEntryTagsPdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setProbandListEntryTagsPdfLocale(
			String probandListEntryTagsPdfLocale) {
		L10nUtil.probandListEntryTagsPdfLocale = getLocaleFromStringOrUser(probandListEntryTagsPdfLocale);
	}

	@Autowired(required = true)
	public void setProbandListExcelLabelsBundleBasename(
			String probandListExcelLabelsBundleBasename) {
		L10nUtil.probandListExcelLabelsBundleBasename = probandListExcelLabelsBundleBasename;
		getBundle(Locales.DEFAULT, probandListExcelLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setProbandListStatusReasonsBundleBasename(
			String probandListStatusReasonsBundleBasename) {
		L10nUtil.probandListStatusReasonsBundleBasename = probandListStatusReasonsBundleBasename;
		getBundle(Locales.DEFAULT, probandListStatusReasonsBundleBasename);
	}

	@Autowired(required = true)
	public void setProbandListStatusReasonsDatabaseWriteLocale(
			String probandListStatusReasonsDatabaseWriteLocale) {
		L10nUtil.probandListStatusReasonsDatabaseWriteLocale = getLocaleFromString(probandListStatusReasonsDatabaseWriteLocale);
	}

	@Autowired(required = true)
	public void setProbandListStatusTypesBundleBasename(
			String probandListStatusTypesBundleBasename) {
		L10nUtil.probandListStatusTypesBundleBasename = probandListStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, probandListStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setProbandStatusTypesBundleBasename(
			String probandStatusTypesBundleBasename) {
		L10nUtil.probandStatusTypesBundleBasename = probandStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, probandStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setProbandTagsBundleBasename(
			String probandTagsBundleBasename) {
		L10nUtil.probandTagsBundleBasename = probandTagsBundleBasename;
		getBundle(Locales.DEFAULT, probandTagsBundleBasename);
	}

	@Autowired(required = true)
	public void setRandomizationModeNamesBundleBasename(
			String randomizationModeNamesBundleBasename) {
		L10nUtil.randomizationModeNamesBundleBasename = randomizationModeNamesBundleBasename;
		getBundle(Locales.DEFAULT, randomizationModeNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setReimbursementsExcelLabelsBundleBasename(
			String reimbursementsExcelLabelsBundleBasename) {
		L10nUtil.reimbursementsExcelLabelsBundleBasename = reimbursementsExcelLabelsBundleBasename;
		getBundle(Locales.DEFAULT, reimbursementsExcelLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setReimbursementsPdfLabelsBundleBasename(
			String reimbursementsPdfLabelsBundleBasename) {
		L10nUtil.reimbursementsPdfLabelsBundleBasename = reimbursementsPdfLabelsBundleBasename;
		getBundle(Locales.DEFAULT, reimbursementsPdfLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setReimbursementsPdfLocale(
			String reimbursementsPdfLocale) {
		L10nUtil.reimbursementsPdfLocale = getLocaleFromString(reimbursementsPdfLocale);
	}

	@Autowired(required = true)
	public void setSearchResultExcelLabelsBundleBasename(
			String searchResultExcelLabelsBundleBasename) {
		L10nUtil.searchResultExcelLabelsBundleBasename = searchResultExcelLabelsBundleBasename;
		getBundle(Locales.DEFAULT, searchResultExcelLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setServiceExceptionMessagesBundleBasename(
			String serviceExceptionMessagesBundleBasename) {
		L10nUtil.serviceExceptionMessagesBundleBasename = serviceExceptionMessagesBundleBasename;
		getBundle(Locales.DEFAULT, serviceExceptionMessagesBundleBasename);
	}

	@Autowired(required = true)
	public void setSexNamesBundleBasename(
			String sexNamesBundleBasename) {
		L10nUtil.sexNamesBundleBasename = sexNamesBundleBasename;
		getBundle(Locales.DEFAULT, sexNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setSponsoringTypesBundleBasename(
			String sponsoringTypesBundleBasename) {
		L10nUtil.sponsoringTypesBundleBasename = sponsoringTypesBundleBasename;
		getBundle(Locales.DEFAULT, sponsoringTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setStaffCategoriesBundleBasename(
			String staffCategoriesBundleBasename) {
		L10nUtil.staffCategoriesBundleBasename = staffCategoriesBundleBasename;
		getBundle(Locales.DEFAULT, staffCategoriesBundleBasename);
	}

	@Autowired(required = true)
	public void setStaffStatusTypesBundleBasename(
			String staffStatusTypesBundleBasename) {
		L10nUtil.staffStatusTypesBundleBasename = staffStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, staffStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setStaffTagsBundleBasename(
			String staffTagsBundleBasename) {
		L10nUtil.staffTagsBundleBasename = staffTagsBundleBasename;
		getBundle(Locales.DEFAULT, staffTagsBundleBasename);
	}

	@Autowired(required = true)
	public void setSurveyStatusTypesBundleBasename(
			String surveyStatusTypesBundleBasename) {
		L10nUtil.surveyStatusTypesBundleBasename = surveyStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, surveyStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setSystemMessageCommentFieldLabelsBundleBasename(
			String systemMessageCommentFieldLabelsBundleBasename) {
		L10nUtil.systemMessageCommentFieldLabelsBundleBasename = systemMessageCommentFieldLabelsBundleBasename;
		getBundle(Locales.DEFAULT, systemMessageCommentFieldLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setSystemMessageCommentsBundleBasename(
			String systemMessageCommentsBundleBasename) {
		L10nUtil.systemMessageCommentsBundleBasename = systemMessageCommentsBundleBasename;
		getBundle(Locales.DEFAULT, systemMessageCommentsBundleBasename);
	}

	@Autowired(required = true)
	public void setSystemMessageTitlesBundleBasename(
			String systemMessageTitlesBundleBasename) {
		L10nUtil.systemMessageTitlesBundleBasename = systemMessageTitlesBundleBasename;
		getBundle(Locales.DEFAULT, systemMessageTitlesBundleBasename);
	}

	@Autowired(required = true)
	public void setTeamMemberRolesBundleBasename(
			String teamMemberRolesBundleBasename) {
		L10nUtil.teamMemberRolesBundleBasename = teamMemberRolesBundleBasename;
		getBundle(Locales.DEFAULT, teamMemberRolesBundleBasename);
	}

	@Autowired(required = true)
	public void setTeamMembersExcelLabelsBundleBasename(
			String teamMembersExcelLabelsBundleBasename) {
		L10nUtil.teamMembersExcelLabelsBundleBasename = teamMembersExcelLabelsBundleBasename;
		getBundle(Locales.DEFAULT, teamMembersExcelLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setTimelineEventTitlePresetsBundleBasename(
			String timelineEventTitlePresetsBundleBasename) {
		L10nUtil.timelineEventTitlePresetsBundleBasename = timelineEventTitlePresetsBundleBasename;
		getBundle(Locales.DEFAULT, timelineEventTitlePresetsBundleBasename);
	}

	@Autowired(required = true)
	public void setTimelineEventTypesBundleBasename(
			String timelineEventTypesBundleBasename) {
		L10nUtil.timelineEventTypesBundleBasename = timelineEventTypesBundleBasename;
		getBundle(Locales.DEFAULT, timelineEventTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setTimeZone(
			String timeZoneID) {
		if (CoreUtil.checkTimeZone(timeZoneID)) {
			TimeZone.setDefault(CommonUtil.timeZoneFromString(timeZoneID));
		} else {
			throw new IllegalArgumentException(getMessage(MessageCodes.INVALID_TIME_ZONE, DefaultMessages.INVALID_TIME_ZONE, timeZoneID));
		}
	}

	@Autowired(required = true)
	public void setTrialStatusTypesBundleBasename(
			String trialStatusTypesBundleBasename) {
		L10nUtil.trialStatusTypesBundleBasename = trialStatusTypesBundleBasename;
		getBundle(Locales.DEFAULT, trialStatusTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setTrialTagsBundleBasename(
			String trialTagsBundleBasename) {
		L10nUtil.trialTagsBundleBasename = trialTagsBundleBasename;
		getBundle(Locales.DEFAULT, trialTagsBundleBasename);
	}

	@Autowired(required = true)
	public void setTrialTypesBundleBasename(
			String trialTypesBundleBasename) {
		L10nUtil.trialTypesBundleBasename = trialTypesBundleBasename;
		getBundle(Locales.DEFAULT, trialTypesBundleBasename);
	}

	@Autowired(required = true)
	public void setVariablePeriodNamesBundleBasename(
			String variablePeriodNamesBundleBasename) {
		L10nUtil.variablePeriodNamesBundleBasename = variablePeriodNamesBundleBasename;
		getBundle(Locales.DEFAULT, variablePeriodNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setOtpAuthenticatorTypeNamesBundleBasename(
			String otpAuthenticatorTypeNamesBundleBasename) {
		L10nUtil.otpAuthenticatorTypeNamesBundleBasename = otpAuthenticatorTypeNamesBundleBasename;
		getBundle(Locales.DEFAULT, otpAuthenticatorTypeNamesBundleBasename);
	}

	@Autowired(required = true)
	public void setOtpMessageTemplatesBundleBasename(String otpMessageTemplatesBundleBasename) {
		L10nUtil.otpMessageTemplatesBundleBasename = otpMessageTemplatesBundleBasename;
		getBundle(Locales.DEFAULT, otpMessageTemplatesBundleBasename);
	}

	@Autowired(required = true)
	public void setNotificationSmsTemplatesBundleBasename(String notificationSmsTemplatesBundleBasename) {
		L10nUtil.notificationSmsTemplatesBundleBasename = notificationSmsTemplatesBundleBasename;
		getBundle(Locales.DEFAULT, notificationSmsTemplatesBundleBasename);
	}

	@Autowired(required = true)
	public void setOtpRegistrationInfoMessageTemplatesBundleBasename(
			String otpRegistrationInfoMessageTemplatesBundleBasename) {
		L10nUtil.otpRegistrationInfoMessageTemplatesBundleBasename = otpRegistrationInfoMessageTemplatesBundleBasename;
		getBundle(Locales.DEFAULT, otpRegistrationInfoMessageTemplatesBundleBasename);
	}

	@Autowired(required = true)
	public void setVisitScheduleExcelLabelsBundleBasename(
			String visitScheduleExcelLabelsBundleBasename) {
		L10nUtil.visitScheduleExcelLabelsBundleBasename = visitScheduleExcelLabelsBundleBasename;
		getBundle(Locales.DEFAULT, visitScheduleExcelLabelsBundleBasename);
	}

	@Autowired(required = true)
	public void setVisitTypesBundleBasename(
			String visitTypesBundleBasename) {
		L10nUtil.visitTypesBundleBasename = visitTypesBundleBasename;
		getBundle(Locales.DEFAULT, visitTypesBundleBasename);
	}
}
