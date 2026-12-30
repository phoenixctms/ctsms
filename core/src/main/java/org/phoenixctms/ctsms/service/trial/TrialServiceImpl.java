// license-header java merge-point
/**
 * This is only generated once! It will never be overwritten.
 * You can (and have to!) safely modify it by hand.
 * TEMPLATE:    SpringServiceImpl.vsl in andromda-spring cartridge
 * MODEL CLASS: AndroMDAModel::ctsms::org.phoenixctms.ctsms::service::trial::TrialService
 * STEREOTYPE:  Service
 */
package org.phoenixctms.ctsms.service.trial;

import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.Format;
import java.text.MessageFormat;
import java.text.ParsePosition;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TimeZone;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.adapt.EcrfFieldJsVariableNameCollisionFinder;
import org.phoenixctms.ctsms.adapt.EcrfFieldMoveAdapter;
import org.phoenixctms.ctsms.adapt.EcrfChartMoveAdapter;
import org.phoenixctms.ctsms.adapt.EcrfFieldPositionCollisionFinder;
import org.phoenixctms.ctsms.adapt.EcrfFieldRefCollisionFinder;
import org.phoenixctms.ctsms.adapt.EcrfFieldSeriesCollisionFinder;
import org.phoenixctms.ctsms.adapt.EcrfFieldValueCollisionFinder;
import org.phoenixctms.ctsms.adapt.EcrfNameRevisionCollisionFinder;
import org.phoenixctms.ctsms.adapt.InquiryJsVariableNameCollisionFinder;
import org.phoenixctms.ctsms.adapt.InquiryMoveAdapter;
import org.phoenixctms.ctsms.adapt.InquiryPositionCollisionFinder;
import org.phoenixctms.ctsms.adapt.InquiryRefCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandGroupTitleCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandGroupTokenCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandListEntryMoveAdapter;
import org.phoenixctms.ctsms.adapt.ProbandListEntryPositionCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandListEntryProbandCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandListEntryStatusCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandListEntryTagJsVariableNameCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandListEntryTagMoveAdapter;
import org.phoenixctms.ctsms.adapt.ProbandListEntryTagPositionCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandListEntryTagRefCollisionFinder;
import org.phoenixctms.ctsms.adapt.ProbandListEntryTagValueCollisionFinder;
import org.phoenixctms.ctsms.adapt.ReminderEntityAdapter;
import org.phoenixctms.ctsms.adapt.TeamMemberRoleCollisionFinder;
import org.phoenixctms.ctsms.adapt.TeamMemberRoleTagAdapter;
import org.phoenixctms.ctsms.adapt.TimelineEventTypeTagAdapter;
import org.phoenixctms.ctsms.adapt.TrialTagAdapter;
import org.phoenixctms.ctsms.adapt.VisitScheduleItemCollisionFinder;
import org.phoenixctms.ctsms.adapt.VisitTitleCollisionFinder;
import org.phoenixctms.ctsms.adapt.VisitTokenCollisionFinder;
import org.phoenixctms.ctsms.adapt.VisitTypeTagAdapter;
import org.phoenixctms.ctsms.compare.DutyRosterTurnIntervalComparator;
import org.phoenixctms.ctsms.compare.EcrfFieldValueOutVOComparator;
import org.phoenixctms.ctsms.compare.EntityIDComparator;
import org.phoenixctms.ctsms.compare.EcrfOutVONameComparator;
import org.phoenixctms.ctsms.compare.EcrfStatusActionComparator;
import org.phoenixctms.ctsms.compare.InquiryValueOutVOComparator;
import org.phoenixctms.ctsms.compare.InventoryBookingIntervalComparator;
import org.phoenixctms.ctsms.compare.ProbandListEntryTagValueOutVOComparator;
import org.phoenixctms.ctsms.compare.ProbandListStatusEntryOutVOComparator;
import org.phoenixctms.ctsms.compare.TeamMemberOutVOComparator;
import org.phoenixctms.ctsms.compare.TrialStatusActionComparator;
import org.phoenixctms.ctsms.compare.VisitOutVOTokenComparator;
import org.phoenixctms.ctsms.compare.VisitScheduleAppointmentIntervalComparator;
import org.phoenixctms.ctsms.compare.VisitScheduleItemIntervalComparator;
import org.phoenixctms.ctsms.compare.VisitScheduleItemOutVOComparator;
import org.phoenixctms.ctsms.domain.*;
import org.phoenixctms.ctsms.email.NotificationMessageTemplateParameters;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue;
import org.phoenixctms.ctsms.enumeration.ECRFChartType;
import org.phoenixctms.ctsms.enumeration.ECRFValidationStatus;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.enumeration.InputFieldL10nTarget;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.OTPAuthenticatorType;
import org.phoenixctms.ctsms.enumeration.PaymentMethod;
import org.phoenixctms.ctsms.enumeration.PositionMovement;
import org.phoenixctms.ctsms.enumeration.ProbandListStatusLogLevel;
import org.phoenixctms.ctsms.enumeration.RandomizationMode;
import org.phoenixctms.ctsms.enumeration.SignatureModule;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.enumeration.VisitScheduleDateMode;
import org.phoenixctms.ctsms.excel.AuditTrailExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.AuditTrailExcelLabelCodes;
import org.phoenixctms.ctsms.excel.AuditTrailExcelSettingCodes;
import org.phoenixctms.ctsms.excel.AuditTrailExcelWriter;
import org.phoenixctms.ctsms.excel.ExcelCellFormat;
import org.phoenixctms.ctsms.excel.ExcelExporter;
import org.phoenixctms.ctsms.excel.ExcelUtil;
import org.phoenixctms.ctsms.excel.ExcelWriterFactory;
import org.phoenixctms.ctsms.excel.ProbandListExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.ProbandListExcelSettingCodes;
import org.phoenixctms.ctsms.excel.ProbandListExcelWriter;
import org.phoenixctms.ctsms.excel.TeamMembersExcelDefaultSettings;
import org.phoenixctms.ctsms.excel.TeamMembersExcelSettingCodes;
import org.phoenixctms.ctsms.excel.TeamMembersExcelWriter;
import org.phoenixctms.ctsms.excel.VisitScheduleExcelWriter;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.js.FieldCalculation;
import org.phoenixctms.ctsms.js.ValidationError;
import org.phoenixctms.ctsms.pdf.EcrfPDFPainter;
import org.phoenixctms.ctsms.pdf.EcrfSpecificationPDFPainter;
import org.phoenixctms.ctsms.pdf.PDFGlyphCheck;
import org.phoenixctms.ctsms.pdf.PDFImprinter;
import org.phoenixctms.ctsms.pdf.PDFPainterFactory;
import org.phoenixctms.ctsms.security.CipherText;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.EcrfSignature;
import org.phoenixctms.ctsms.security.EntitySignature;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.phoenixctms.ctsms.security.TrialSignature;
import org.phoenixctms.ctsms.util.CheckIDUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultProbandListStatusReasons;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.EcrfChartDefinition;
import org.phoenixctms.ctsms.util.InputFieldL10nKeyUsage;
import org.phoenixctms.ctsms.util.InputFieldL10nTextUtil;
import org.phoenixctms.ctsms.util.InputFieldUnits;
import org.phoenixctms.ctsms.util.JavaScriptCompressor;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.ProbandListStatusReasonCodes;
import org.phoenixctms.ctsms.util.SelectMessageFormat;
import org.phoenixctms.ctsms.util.SelectMessageFormatResolved;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.util.diff_match_patch;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.util.date.DateInterval;
import org.phoenixctms.ctsms.util.randomization.Randomization;
import org.phoenixctms.ctsms.util.randomization.Randomization.RandomizationType;
import org.phoenixctms.ctsms.vo.AddressTypeVO;
import org.phoenixctms.ctsms.vo.AuditTrailExcelVO;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.ContactDetailTypeVO;
import org.phoenixctms.ctsms.vo.CourseOutVO;
import org.phoenixctms.ctsms.vo.DepartmentVO;
import org.phoenixctms.ctsms.vo.DutyRosterTurnOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldInVO;
import org.phoenixctms.ctsms.vo.ECRFChartInVO;
import org.phoenixctms.ctsms.vo.ECRFChartOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldChartValueVO;
import org.phoenixctms.ctsms.vo.ECRFFieldL10nTextChangeVO;
import org.phoenixctms.ctsms.vo.ECRFFieldOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusEntryInVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusEntryOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusQueueCountVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusTrendVO;
import org.phoenixctms.ctsms.vo.ECRFMatrixCellVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueInVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueJsonVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValuesOutVO;
import org.phoenixctms.ctsms.vo.ECRFInVO;
import org.phoenixctms.ctsms.vo.ECRFOutVO;
import org.phoenixctms.ctsms.vo.ECRFPDFVO;
import org.phoenixctms.ctsms.vo.ECRFProgressSummaryVO;
import org.phoenixctms.ctsms.vo.ECRFProgressVO;
import org.phoenixctms.ctsms.vo.ECRFSpecificationPDFVO;
import org.phoenixctms.ctsms.vo.ECRFStatusEntryVO;
import org.phoenixctms.ctsms.vo.ECRFStatusTypeVO;
import org.phoenixctms.ctsms.vo.ECRFVisitVO;
import org.phoenixctms.ctsms.vo.FileContentOutVO;
import org.phoenixctms.ctsms.vo.FileStreamOutVO;
import org.phoenixctms.ctsms.vo.InputFieldImageVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.InputFieldTypeVO;
import org.phoenixctms.ctsms.vo.InquiryInVO;
import org.phoenixctms.ctsms.vo.InquiryOutVO;
import org.phoenixctms.ctsms.vo.InquiryValueInVO;
import org.phoenixctms.ctsms.vo.InquiryValueJsonVO;
import org.phoenixctms.ctsms.vo.InquiryValueOutVO;
import org.phoenixctms.ctsms.vo.InquiryValuesOutVO;
import org.phoenixctms.ctsms.vo.InventoryBookingDurationSummaryVO;
import org.phoenixctms.ctsms.vo.InventoryBookingOutVO;
import org.phoenixctms.ctsms.vo.MassMailOutVO;
import org.phoenixctms.ctsms.vo.MoneyTransferOutVO;
import org.phoenixctms.ctsms.vo.MoneyTransferSummaryVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.ProbandGroupInVO;
import org.phoenixctms.ctsms.vo.ProbandGroupOutVO;
import org.phoenixctms.ctsms.vo.ProbandInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagSelectionVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueJsonVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValuesOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagsPDFVO;
import org.phoenixctms.ctsms.vo.ProbandListExcelVO;
import org.phoenixctms.ctsms.vo.ProbandListStatusChartEntryVO;
import org.phoenixctms.ctsms.vo.ProbandListStatusEntryInVO;
import org.phoenixctms.ctsms.vo.ProbandListStatusEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.ProbandStatusEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandTagVO;
import org.phoenixctms.ctsms.vo.ProbandTagValueOutVO;
import org.phoenixctms.ctsms.vo.RandomizationInfoVO;
import org.phoenixctms.ctsms.vo.RandomizationListCodeInVO;
import org.phoenixctms.ctsms.vo.RandomizationListCodeOutVO;
import org.phoenixctms.ctsms.vo.RandomizationListCodesVO;
import org.phoenixctms.ctsms.vo.RandomizationListInfoVO;
import org.phoenixctms.ctsms.vo.ReimbursementsExcelVO;
import org.phoenixctms.ctsms.vo.ReimbursementsPDFVO;
import org.phoenixctms.ctsms.vo.ShiftDurationSummaryVO;
import org.phoenixctms.ctsms.vo.ShuffleInfoVO;
import org.phoenixctms.ctsms.vo.SignatureVO;
import org.phoenixctms.ctsms.vo.StaffAddressOutVO;
import org.phoenixctms.ctsms.vo.StaffContactDetailValueOutVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.StaffStatusEntryOutVO;
import org.phoenixctms.ctsms.vo.StaffTagVO;
import org.phoenixctms.ctsms.vo.StaffTagValueOutVO;
import org.phoenixctms.ctsms.vo.StratificationPermutationVO;
import org.phoenixctms.ctsms.vo.StratificationRandomizationListInVO;
import org.phoenixctms.ctsms.vo.StratificationRandomizationListOutVO;
import org.phoenixctms.ctsms.vo.TeamMemberInVO;
import org.phoenixctms.ctsms.vo.TeamMemberOutVO;
import org.phoenixctms.ctsms.vo.TeamMembersExcelVO;
import org.phoenixctms.ctsms.vo.TimelineEventInVO;
import org.phoenixctms.ctsms.vo.TimelineEventOutVO;
import org.phoenixctms.ctsms.vo.TrialECRFProgressSummaryVO;
import org.phoenixctms.ctsms.vo.TrialInVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.TrialRandomizationListVO;
import org.phoenixctms.ctsms.vo.TrialTagValueInVO;
import org.phoenixctms.ctsms.vo.TrialTagValueOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.VisitInVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;
import org.phoenixctms.ctsms.vo.VisitScheduleAppointmentVO;
import org.phoenixctms.ctsms.vo.VisitScheduleExcelVO;
import org.phoenixctms.ctsms.vo.VisitScheduleItemInVO;
import org.phoenixctms.ctsms.vo.VisitScheduleItemOutVO;
import org.phoenixctms.ctsms.vocycle.TimelineEventReflexionGraph;

/**
 * @see org.phoenixctms.ctsms.service.trial.TrialService
 */
public class TrialServiceImpl
		extends TrialServiceBase {

	private final static String SHUFFLE_SEED_RANDOM_ALGORITHM = CoreUtil.RANDOM_ALGORITHM;
	private final static java.util.regex.Pattern JS_VARIABLE_NAME_REGEXP = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");
	private final static int PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_ANY_DEPT_GLOBAL_INDEX = 2;
	private final static int PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_ANY_DEPT_GLOBAL_INDEX = 3;
	private final static int PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_ANY_DEPT_INDEX = 4;
	private final static int PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_ANY_DEPT_INDEX = 5;
	private final static int PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_GLOBAL_INDEX = 6;
	private final static int PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_GLOBAL_INDEX = 7;
	private final static int PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_INDEX = 8;
	private final static int PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_INDEX = 9;

	private static void copyInquiryValueInToOut(InquiryValueOutVO out, InquiryValueInVO in, InquiryOutVO inquiryVO, ProbandOutVO probandVO, UserOutVO modifiedUserVO, Date now) {
		if (in != null && out != null) {
			out.setId(in.getId()); // nullable!
			out.setBooleanValue(in.getBooleanValue());
			out.setDateValue(in.getDateValue());
			out.setTimeValue(in.getTimeValue());
			out.setFloatValue(in.getFloatValue());
			out.setTextValue(in.getTextValue());
			out.setTimestampValue(in.getTimestampValue());
			out.setLongValue(in.getLongValue());
			out.setInkValues(in.getInkValues());
			out.setModifiedTimestamp(now);
			out.setVersion(in.getVersion());
			out.setProband(probandVO);
			out.setModifiedUser(modifiedUserVO);
			out.getSelectionValues().clear();
			if (inquiryVO != null) {
				out.setInquiry(inquiryVO);
				InputFieldOutVO inputField = inquiryVO.getField();
				if (inputField != null) {
					out.setUnit(CommonUtil.getInputFieldUnit(inputField, in.getUnitId()));
					HashSet<Long> ids = new HashSet<Long>(in.getSelectionValueIds());
					Iterator<InputFieldSelectionSetValueOutVO> it = inputField.getSelectionSetValues().iterator();
					while (it.hasNext()) {
						InputFieldSelectionSetValueOutVO selectionValue = it.next();
						if (ids.contains(selectionValue.getId())) {
							out.getSelectionValues().add(selectionValue);
						}
					}
				}
			}
		}
	}

	private final static boolean hasEcrfStatusAction(ECRFStatusType statusType, org.phoenixctms.ctsms.enumeration.ECRFStatusAction action) {
		Iterator<ECRFStatusAction> actionIt = statusType.getActions().iterator();
		while (actionIt.hasNext()) {
			if (action.equals(actionIt.next().getAction())) {
				return true;
			}
		}
		return false;
	}

	private final static boolean hasTrialStatusAction(TrialStatusType statusType, org.phoenixctms.ctsms.enumeration.TrialStatusAction action) {
		Iterator<TrialStatusAction> actionIt = statusType.getActions().iterator();
		while (actionIt.hasNext()) {
			if (action.equals(actionIt.next().getAction())) {
				return true;
			}
		}
		return false;
	}

	private static JournalEntry logSystemMessage(Course course, TrialOutVO trialVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(course, now, modified, systemMessageCode, new Object[] { CommonUtil.trialOutVOToString(trialVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.COURSE_JOURNAL, null)) });
	}

	private static JournalEntry logSystemMessage(Inventory inventory, TrialOutVO trialVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(inventory, now, modified, systemMessageCode, new Object[] { CommonUtil.trialOutVOToString(trialVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.INVENTORY_JOURNAL, null)) });
	}

	private static JournalEntry logSystemMessage(MassMail massMail, TrialOutVO trialVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(massMail, now, modified, systemMessageCode, new Object[] { CommonUtil.trialOutVOToString(trialVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.MASS_MAIL_JOURNAL, null)) });
	}

	private static JournalEntry logSystemMessage(Proband proband, TrialOutVO trialVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			RandomizationInfoVO randomizationInfo, JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(proband, now, modified, systemMessageCode, new Object[] { CommonUtil.trialOutVOToString(trialVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.PROBAND_JOURNAL, null)),
						CoreUtil.getSystemMessageCommentContent(randomizationInfo, null, !CommonUtil.getUseJournalEncryption(JournalModule.PROBAND_JOURNAL, null))
				});
	}

	private static JournalEntry logSystemMessage(Trial trial, ProbandOutVO probandVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			RandomizationInfoVO randomizationInfo, JournalEntryDao journalEntryDao) throws Exception {
		// we don't print proband name etc...
		boolean journalEncrypted = CommonUtil.getUseJournalEncryption(JournalModule.TRIAL_JOURNAL, null);
		return journalEntryDao.addSystemMessage(trial, now, modified, systemMessageCode, journalEncrypted ? new Object[] { CommonUtil.probandOutVOToString(probandVO) }
				: new Object[] { Long.toString(probandVO.getId()) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !journalEncrypted),
						CoreUtil.getSystemMessageCommentContent(randomizationInfo, null, !journalEncrypted)
				});
	}

	private static JournalEntry logSystemMessage(User user, TrialOutVO trialVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		if (user == null) {
			return null;
		}
		return journalEntryDao.addSystemMessage(user, now, modified, systemMessageCode, new Object[] { CommonUtil.trialOutVOToString(trialVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.USER_JOURNAL, null)) });
	}

	private ECRFFieldOutVO addEcrfField(ECRFFieldInVO newEcrfField, Timestamp now, User user) throws Exception {
		checkAddEcrfFieldInput(newEcrfField, true);
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		ECRFField ecrfField = ecrfFieldDao.eCRFFieldInVOToEntity(newEcrfField);
		CoreUtil.modifyVersion(ecrfField, now, user);
		ecrfField = ecrfFieldDao.create(ecrfField);
		ECRFFieldOutVO result = ecrfFieldDao.toECRFFieldOutVO(ecrfField);
		ServiceUtil.logSystemMessage(ecrfField.getTrial(), result.getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_CREATED, result, null, this.getJournalEntryDao());
		return result;
	}

	private ECRFFieldStatusEntryOutVO addEcrfFieldStatusEntry(ECRFFieldStatusEntryInVO newEcrfFieldStatusEntry, ECRFStatusEntry statusEntry, ECRFFieldStatusQueue queue,
			Timestamp now, User user,
			boolean logTrial,
			boolean logProband, boolean action) throws Exception {
		Object[] resultItems = checkAddEcrfFieldStatusEntryInput(newEcrfFieldStatusEntry, statusEntry, queue, now, user, action);
		ECRFFieldStatusEntry lastStatus = (ECRFFieldStatusEntry) resultItems[0];
		statusEntry = (ECRFStatusEntry) resultItems[1];
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		ECRFFieldStatusEntry fieldStatus = ecrfFieldStatusEntryDao.eCRFFieldStatusEntryInVOToEntity(newEcrfFieldStatusEntry);
		fieldStatus.setQueue(queue);
		CoreUtil.modifyVersion(fieldStatus, now, user);
		fieldStatus = ecrfFieldStatusEntryDao.create(fieldStatus);
		notifyEcrfFieldStatus(statusEntry, lastStatus, fieldStatus, queue, now);
		ECRFFieldStatusEntryOutVO result = ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVO(fieldStatus);
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		if (logProband) {
			ServiceUtil.logSystemMessage(fieldStatus.getListEntry().getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_STATUS_ENTRY_CREATED,
					result, null, journalEntryDao);
		}
		if (logTrial) {
			ServiceUtil.logSystemMessage(fieldStatus.getListEntry().getTrial(), result.getListEntry().getProband(), now, user,
					SystemMessageCodes.ECRF_FIELD_STATUS_ENTRY_CREATED, result, null, journalEntryDao);
		}
		return result;
	}

	private Object[] addEcrfStatusEntry(ProbandListEntry listEntry, ECRF ecrf, Visit visit, Long repeatIndex, ECRFStatusType statusType, Long probandListStatusTypeId, Timestamp now, User user)
			throws Exception {
		checkAddEcrfStatusEntry(listEntry, ecrf, visit, repeatIndex, statusType, user);
		ECRFStatusEntry statusEntry = ECRFStatusEntry.Factory.newInstance();
		statusEntry.setValidationStatus(ECRFValidationStatus.NOT_VALIDATED);
		statusEntry.setStatus(statusType);
		statusEntry.setEcrf(ecrf);
		statusEntry.setVisit(visit);
		statusEntry.setRepeatIndex(repeatIndex);
		ecrf.addEcrfStatusEntries(statusEntry);
		statusEntry.setListEntry(listEntry);
		listEntry.addEcrfStatusEntries(statusEntry);
		if (visit != null) {
			visit.addEcrfStatusEntries(statusEntry);
		}
		CoreUtil.modifyVersion(statusEntry, now, user);
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		statusEntry = ecrfStatusEntryDao.create(statusEntry);
		execEcrfStatusActions(statusEntry, probandListStatusTypeId, now, user);
		ECRFStatusEntryVO result = ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry);
		ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.ECRF_STATUS_ENTRY_CREATED, result, null,
				journalEntryDao);
		ServiceUtil.logSystemMessage(listEntry.getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.ECRF_STATUS_ENTRY_CREATED, result, null,
				journalEntryDao);
		return new Object[] { statusEntry, result };
	}

	private InquiryOutVO addInquiry(InquiryInVO newInquiry, Timestamp now, User user) throws Exception {
		if (CommonUtil.isEmptyString(newInquiry.getRef())) {
			newInquiry = new InquiryInVO(newInquiry);
			newInquiry.setRef(CommonUtil.generateShortUUID());
		}
		checkAddInquiryInput(newInquiry, true);
		InquiryDao inquiryDao = this.getInquiryDao();
		Inquiry inquiry = inquiryDao.inquiryInVOToEntity(newInquiry);
		CoreUtil.modifyVersion(inquiry, now, user);
		inquiry = inquiryDao.create(inquiry);
		InquiryOutVO result = inquiryDao.toInquiryOutVO(inquiry);
		ServiceUtil.logSystemMessage(inquiry.getTrial(), result.getTrial(), now, user, SystemMessageCodes.INQUIRY_CREATED, result, null, this.getJournalEntryDao());
		return result;
	}

	private ProbandListEntryOutVO addProbandListEntry(ProbandListEntryInVO newProbandListEntry, boolean createProband, boolean signup, Randomization randomization, Trial trial,
			Timestamp now, User user) throws Exception {
		checkProbandListEntryInput(newProbandListEntry, createProband, signup, now);
		ProbandDao probandDao = this.getProbandDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Proband proband = null;
		if (createProband) {
			ProbandInVO newProband = new ProbandInVO();
			if (!CommonUtil.isEmptyString(trial.getProbandAliasFormat())) {
				newProband.setAlias(getNewProbandAlias(trial, user));
			}
			newProband.setBlinded(true);
			newProband.setCategoryId(this.getProbandCategoryDao().findPreset(signup, trial.getType().isPerson()).getId());
			newProband.setDepartmentId(user.getDepartment().getId());
			newProband.setPerson(trial.getType().isPerson());
			proband = ServiceUtil.createProband(newProband,
					now, user,
					probandDao,
					this.getPrivacyConsentStatusTypeDao(),
					this.getProbandContactParticularsDao(),
					this.getAnimalContactParticularsDao(),
					this.getNotificationDao());
			ProbandOutVO probandVO = probandDao.toProbandOutVO(proband);
			ServiceUtil.logSystemMessage(proband, probandVO, now, user, SystemMessageCodes.PROBAND_CREATED, probandVO, null, journalEntryDao);
		}
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry listEntry = probandListEntryDao.probandListEntryInVOToEntity(newProbandListEntry);
		listEntry.setBeacon(CommonUtil.generateUUID());
		if (proband != null) {
			listEntry.setProband(proband);
			proband.addTrialParticipations(listEntry);
		} else {
			proband = listEntry.getProband();
		}
		ProbandListStatusType statusType = this.getProbandListStatusTypeDao().findInitialStates(signup, proband.isPerson()).iterator().next();
		boolean randomized = false;
		if (randomization != null) {
			if (RandomizationType.GROUP.equals(randomization.getType())) {
				ProbandGroup group = randomization.getRandomizedProbandGroup(trial, null);
				if (listEntry.getGroup() != null) {
					listEntry.getGroup().removeProbandListEntries(listEntry);
				}
				listEntry.setGroup(group);
				group.addProbandListEntries(listEntry);
				randomized = true;
			}
		}
		if (signup) {
			Long position = probandListEntryDao.findMaxPosition(trial.getId());
			if (position == null) {
				position = CommonUtil.LIST_INITIAL_POSITION;
			} else {
				position += 1L;
			}
			listEntry.setPosition(position);
		}
		// the list entry remembers it was randomized, whether a status entry is written or not:
		listEntry.setRandomized(randomized);
		CoreUtil.modifyVersion(listEntry, now, user);
		listEntry = probandListEntryDao.create(listEntry);
		if (randomization != null) {
			if (!RandomizationType.GROUP.equals(randomization.getType())) { // when created, not possible..
				applyListEntryTagRandomization(trial, listEntry, null, randomization, now, user);
				randomized = true;
				listEntry.setRandomized(true);
				probandListEntryDao.update(listEntry);
			}
		}
		ProbandListStatusEntryOutVO probandListStatusEntryVO = null;
		if (statusType != null && statusType.isInitial()) {
			if (statusType.isSignup() && !trial.isSignupProbandList()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_SIGNUP_DISABLED);
			}
			ProbandOutVO probandVO = probandDao.toProbandOutVO(proband);
			String reason = (listEntry.getGroup() != null ? L10nUtil.getProbandListStatusReason(Locales.PROBAND_LIST_STATUS_ENTRY_REASON,
					randomized ? ProbandListStatusReasonCodes.LIST_ENTRY_RANDOMIZED_AND_CREATED : ProbandListStatusReasonCodes.LIST_ENTRY_CREATED,
					randomized ? DefaultProbandListStatusReasons.LIST_ENTRY_RANDOMIZED_AND_CREATED : DefaultProbandListStatusReasons.LIST_ENTRY_CREATED,
					new Object[] { CommonUtil.ENCRPYTED_PROBAND_LIST_STATUS_ENTRY_REASON ? CommonUtil.probandOutVOToString(probandVO)
							: CommonUtil.getProbandAlias(probandVO, null, L10nUtil.getString(MessageCodes.BLINDED_PROBAND_NAME, DefaultMessages.BLINDED_PROBAND_NAME)),
							listEntry.getGroup().getTitle() })
					: L10nUtil.getProbandListStatusReason(Locales.PROBAND_LIST_STATUS_ENTRY_REASON,
							randomized ? ProbandListStatusReasonCodes.LIST_ENTRY_RANDOMIZED_AND_CREATED_NO_GROUP : ProbandListStatusReasonCodes.LIST_ENTRY_CREATED_NO_GROUP,
							randomized ? DefaultProbandListStatusReasons.LIST_ENTRY_RANDOMIZED_AND_CREATED_NO_GROUP : DefaultProbandListStatusReasons.LIST_ENTRY_CREATED_NO_GROUP,
							new Object[] { CommonUtil.ENCRPYTED_PROBAND_LIST_STATUS_ENTRY_REASON ? CommonUtil.probandOutVOToString(probandVO)
									: CommonUtil.getProbandAlias(probandVO, null, L10nUtil.getString(MessageCodes.BLINDED_PROBAND_NAME, DefaultMessages.BLINDED_PROBAND_NAME)) }));
			if (!statusType.isReasonRequired() || !CommonUtil.isEmptyString(reason)) {
				ProbandListStatusEntry statusEntry = ProbandListStatusEntry.Factory.newInstance();
				statusEntry.setListEntry(listEntry);
				listEntry.addStatusEntries(statusEntry);
				if (CommonUtil.ENCRPYTED_PROBAND_LIST_STATUS_ENTRY_REASON) {
					statusEntry.setReason(null);
					CipherText cipherText = CryptoUtil.encryptValue(reason);
					statusEntry.setReasonIv(cipherText.getIv());
					statusEntry.setEncryptedReason(cipherText.getCipherText());
					statusEntry.setReasonHash(CryptoUtil.hashForSearch(SearchHashColumn.PROBAND_LIST_STATUS_ENTRY_REASON, reason));
				} else {
					statusEntry.setReasonIv(null);
					statusEntry.setEncryptedReason(null);
					statusEntry.setReasonHash(null);
					statusEntry.setReason(reason);
				}
				statusEntry.setRealTimestamp(CommonUtil.dateToTimestamp(DateCalc.getMillisCleared(now)));
				statusEntry.setStatus(statusType);
				CoreUtil.modifyVersion(statusEntry, now, user);
				ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
				statusEntry = probandListStatusEntryDao.create(statusEntry);
				listEntry.setLastStatus(statusEntry);
				probandListEntryDao.update(listEntry);
				probandListStatusEntryVO = probandListStatusEntryDao.toProbandListStatusEntryOutVO(statusEntry);
				MassMailDao massMailDao = this.getMassMailDao();
				TrialDao trialDao = this.getTrialDao();
				MassMailRecipientDao massMailRecipientDao = this.getMassMailRecipientDao();
				Iterator<MassMail> massMailsIt = this.getMassMailDao().findByTrialProbandListStatusTypeLocked(trial.getId(), statusType.getId(), new HashSet<Long>(), false, null)
						.iterator();
				while (massMailsIt.hasNext()) {
					MassMail massMail = massMailsIt.next();
					if (massMail.getDepartment().equals(proband.getDepartment())) {
						ServiceUtil.addResetMassMailRecipient(massMail, proband, null, massMail.isProbandListStatusResend(), now, user, massMailDao, probandDao, trialDao,
								massMailRecipientDao, journalEntryDao);
					}
				}
			}
		}
		ProbandListEntryOutVO result = probandListEntryDao.toProbandListEntryOutVO(listEntry);
		if (randomization != null) {
			logSystemMessage(proband, result.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_RANDOMIZED_AND_CREATED, result, null,
					randomization.getRandomizationInfoVO(), journalEntryDao);
			logSystemMessage(trial, result.getProband(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_RANDOMIZED_AND_CREATED, result, null,
					randomization.getRandomizationInfoVO(), journalEntryDao);
		} else {
			ServiceUtil.logSystemMessage(proband, result.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_CREATED, result, null, journalEntryDao);
			ServiceUtil.logSystemMessage(trial, result.getProband(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_CREATED, result, null, journalEntryDao);
		}
		if (probandListStatusEntryVO != null) {
			ServiceUtil.logSystemMessage(proband, result.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_STATUS_ENTRY_CREATED, probandListStatusEntryVO, null,
					journalEntryDao);
			ServiceUtil
					.logSystemMessage(trial, result.getProband(), now, user, SystemMessageCodes.PROBAND_LIST_STATUS_ENTRY_CREATED, probandListStatusEntryVO, null, journalEntryDao);
		}
		return result;
	}

	private ProbandListEntryTagOutVO addProbandListEntryTag(ProbandListEntryTagInVO newProbandListEntryTag, Timestamp now, User user) throws Exception {
		if (CommonUtil.isEmptyString(newProbandListEntryTag.getRef())) {
			newProbandListEntryTag = new ProbandListEntryTagInVO(newProbandListEntryTag);
			newProbandListEntryTag.setRef(CommonUtil.generateShortUUID());
		}
		checkAddProbandListEntryTagInput(newProbandListEntryTag, true);
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		ProbandListEntryTag probandListEntryTag = probandListEntryTagDao.probandListEntryTagInVOToEntity(newProbandListEntryTag);
		CoreUtil.modifyVersion(probandListEntryTag, now, user);
		probandListEntryTag = probandListEntryTagDao.create(probandListEntryTag);
		ProbandListEntryTagOutVO result = probandListEntryTagDao.toProbandListEntryTagOutVO(probandListEntryTag);
		ServiceUtil.logSystemMessage(probandListEntryTag.getTrial(), result.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_CREATED, result, null,
				this.getJournalEntryDao());
		return result;
	}

	private ProbandListStatusEntryOutVO addProbandListEntryUpdatedProbandListStatusEntry(String reasonL10nKey, String reasonNoGroupL10nKey, ProbandListEntry probandListEntry,
			Long probandListStatusTypeId, Timestamp now, User user) throws Exception {
		Object[] args;
		String l10nKey;
		ProbandGroup group = probandListEntry.getGroup();
		ProbandOutVO probandVO = this.getProbandDao().toProbandOutVO(probandListEntry.getProband());
		if (group != null) {
			args = new Object[] {
					CommonUtil.ENCRPYTED_PROBAND_LIST_STATUS_ENTRY_REASON ? CommonUtil.probandOutVOToString(probandVO)
							: CommonUtil.getProbandAlias(probandVO, null, L10nUtil.getString(MessageCodes.BLINDED_PROBAND_NAME, DefaultMessages.BLINDED_PROBAND_NAME)),
					group.getTitle()
			};
			l10nKey = reasonL10nKey;
		} else {
			args = new Object[] {
					CommonUtil.ENCRPYTED_PROBAND_LIST_STATUS_ENTRY_REASON ? CommonUtil.probandOutVOToString(probandVO)
							: CommonUtil.getProbandAlias(probandVO, null, L10nUtil.getString(MessageCodes.BLINDED_PROBAND_NAME, DefaultMessages.BLINDED_PROBAND_NAME))
			};
			l10nKey = reasonNoGroupL10nKey;
		}
		return ServiceUtil.addProbandListStatusEntry(probandListEntry, null, l10nKey, args, now, probandListStatusTypeId, now, user,
				this.getProbandDao(),
				this.getProbandListEntryDao(),
				this.getProbandListStatusEntryDao(),
				this.getProbandListStatusTypeDao(),
				this.getTrialDao(),
				this.getVisitScheduleItemDao(),
				this.getMassMailDao(),
				this.getMassMailRecipientDao(),
				this.getJournalEntryDao());
	}

	private TeamMemberOutVO addTeamMember(TeamMemberInVO newTeamMember, Timestamp now, User user) throws Exception {
		checkTeamMemberInput(newTeamMember);
		TeamMemberDao teamMemberDao = this.getTeamMemberDao();
		TeamMember teamMember = teamMemberDao.teamMemberInVOToEntity(newTeamMember);
		CoreUtil.modifyVersion(teamMember, now, user);
		teamMember = teamMemberDao.create(teamMember);
		TeamMemberOutVO result = teamMemberDao.toTeamMemberOutVO(teamMember);
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ServiceUtil.logSystemMessage(teamMember.getTrial(), result.getStaff(), now, user, SystemMessageCodes.TEAM_MEMBER_CREATED, result, null, journalEntryDao);
		ServiceUtil.logSystemMessage(teamMember.getStaff(), result.getTrial(), now, user, SystemMessageCodes.TEAM_MEMBER_CREATED, result, null, journalEntryDao);
		return result;
	}

	private void addUpdateEcrfFieldValue(ECRFFieldValueInVO ecrfFieldValueIn, ECRFStatusEntry ecrfStatusEntry, ProbandListEntryOutVO listEntryVO, ECRFField ecrfField,
			Timestamp now,
			User user,
			boolean force,
			boolean logTrial,
			boolean logProband,
			LinkedHashMap<String, LinkedHashSet<Long>> sectionIndexMap, ArrayList<ECRFFieldValueOutVO> outEcrfFieldValues, ArrayList<ECRFFieldValueJsonVO> outJsEcrfFieldValues)
			throws Exception {
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		Long id = ecrfFieldValueIn.getId();
		ECRFFieldValueOutVO result = null;
		ECRFFieldValueJsonVO resultJs = null;
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Visit visit = ecrfStatusEntry.getVisit();
		Long repeatIndex = ecrfStatusEntry.getRepeatIndex();
		checkEcrfFieldValueIndex(ecrfField, ecrfFieldValueIn.getListEntryId(), visit != null ? visit.getId() : null, repeatIndex, ecrfFieldValueIn.getEcrfFieldId(),
				ecrfFieldValueIn.getIndex(), false);
		ProbandListEntry listEntry = ecrfStatusEntry.getListEntry();
		boolean isAuditTrail = ecrfField.isAuditTrail() && ecrfStatusEntry.getStatus().isAuditTrail();
		if (id == null) {
			// override disabled values with preset:
			//if (ecrfField.isDisabled()) {
			//	ecrfFieldValueIn = ServiceUtil.createPresetEcrfFieldInValue(ecrfField, listEntry.getId(), visit != null ? visit.getId() : null, ecrfFieldValueIn.getIndex(),
			//			this.getInputFieldSelectionSetValueDao());
			//}
			ecrfFieldValueIn = ServiceUtil.resolveInputFieldUnit(ecrfFieldValueIn, ecrfField.getField(), null);
			checkEcrfFieldValueInputUnlockedForFieldStatus(ecrfFieldValueIn, ecrfStatusEntry, visit, ecrfField);
			checkEcrfFieldValueInput(ecrfFieldValueIn, null, ecrfStatusEntry, ecrfField);
			ServiceUtil.addAutocompleteSelectionSetValue(ecrfField.getField(), ecrfFieldValueIn.getTextValue(), now, user, this.getInputFieldSelectionSetValueDao(),
					journalEntryDao);
			ECRFFieldValue ecrfFieldValue = ecrfFieldValueDao.eCRFFieldValueInVOToEntity(ecrfFieldValueIn);
			if (ecrfFieldValueIn.getFileValue() != null) {
				ecrfFieldValue.getValue().setFileValue(ServiceUtil.createInputFieldValueFile(ecrfFieldValueIn.getFileValue(), now, user, this.getFileDao(), this.getMimeTypeDao()));
			}
			CoreUtil.modifyVersion(ecrfFieldValue, now, user);
			if (isAuditTrail) {
				ecrfFieldValue.setChangeComment(CoreUtil.getAuditTrailChangeCommentContent(ecrfFieldValueDao.toECRFFieldValueOutVO(ecrfFieldValue), null, true));
			}
			InputFieldValue inputFieldValue = ecrfFieldValue.getValue();
			this.getInputFieldValueDao().create(inputFieldValue);
			ecrfFieldValue = ecrfFieldValueDao.create(ecrfFieldValue);
			if (outEcrfFieldValues != null || logProband || logTrial) {
				result = ecrfFieldValueDao.toECRFFieldValueOutVO(ecrfFieldValue);
			}
			if (outJsEcrfFieldValues != null && !CommonUtil.isEmptyString(ecrfField.getJsVariableName())) {
				resultJs = ecrfFieldValueDao.toECRFFieldValueJsonVO(ecrfFieldValue);
			}
			if (logProband) {
				ServiceUtil.logSystemMessage(listEntry.getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_VALUE_CREATED, result, null,
						journalEntryDao);
			}
			if (logTrial) {
				ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.ECRF_FIELD_VALUE_CREATED, result, null,
						journalEntryDao);
			}
		} else {
			ECRFFieldValue originalEcrfFieldValue = null;
			if (!CheckIDUtil.checkEcrfFieldValueId(id, ecrfFieldValueDao).equals( // modified check when new record was created meanwhile
					originalEcrfFieldValue = ecrfFieldValueDao.getByListEntryVisitEcrfFieldIndex(ecrfFieldValueIn.getListEntryId(), visit != null ? visit.getId() : null, repeatIndex,
							ecrfFieldValueIn.getEcrfFieldId(),
							ecrfFieldValueIn.getIndex()))) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_WAS_MODIFIED_SINCE, originalEcrfFieldValue.getModifiedUser().getName());
			}
			ecrfFieldValueIn = ServiceUtil.resolveInputFieldUnit(ecrfFieldValueIn, ecrfField.getField(), originalEcrfFieldValue.getValue());
			if (//!ecrfField.isDisabled()
				//	&& 
			(!CommonUtil.isEmptyString(ecrfFieldValueIn.getReasonForChange())
					|| !ServiceUtil.ecrfFieldValueEquals(ecrfFieldValueIn, originalEcrfFieldValue.getValue(), force))) {
				checkEcrfFieldValueInputUnlockedForFieldStatus(ecrfFieldValueIn, ecrfStatusEntry, visit, ecrfField);
				checkEcrfFieldValueInput(ecrfFieldValueIn, originalEcrfFieldValue.getValue(), ecrfStatusEntry, ecrfField);
				ServiceUtil.addAutocompleteSelectionSetValue(ecrfField.getField(), ecrfFieldValueIn.getTextValue(), now, user, this.getInputFieldSelectionSetValueDao(),
						journalEntryDao);
				ECRFFieldValueOutVO original = null;
				if (isAuditTrail || logProband || logTrial) {
					original = ecrfFieldValueDao.toECRFFieldValueOutVO(originalEcrfFieldValue);
				}
				File originalFileValue = originalEcrfFieldValue.getValue().getFileValue();
				ecrfFieldValueDao.evict(originalEcrfFieldValue);
				ECRFFieldValue ecrfFieldValue;
				if (isAuditTrail) {
					ecrfFieldValueIn = new ECRFFieldValueInVO(ecrfFieldValueIn);
					ecrfFieldValueIn.setId(null); // arg must not be manipulated
				}
				ecrfFieldValue = ecrfFieldValueDao.eCRFFieldValueInVOToEntity(ecrfFieldValueIn);
				if (ecrfFieldValueIn.getFileValue() != null) {
					ecrfFieldValue.getValue().setFileValue(ServiceUtil.createInputFieldValueFile(ecrfFieldValueIn.getFileValue(), now, user, this.getFileDao(), this.getMimeTypeDao()));
				}
				CoreUtil.modifyVersion(originalEcrfFieldValue, ecrfFieldValue, now, user); // modified check when record was updated meanwhile
				if (isAuditTrail) {
					ecrfFieldValue.setChangeComment(CoreUtil.getAuditTrailChangeCommentContent(ecrfFieldValueDao.toECRFFieldValueOutVO(ecrfFieldValue), original, true));
					InputFieldValue inputFieldValue = ecrfFieldValue.getValue();
					this.getInputFieldValueDao().create(inputFieldValue);
					ecrfFieldValue = ecrfFieldValueDao.create(ecrfFieldValue);
				} else {
					ecrfFieldValue.setChangeComment(null);
					ecrfFieldValueDao.update(ecrfFieldValue);
					if (originalFileValue != null) {
						ServiceUtil.removeOrphanInputFieldValueFile(this.getFileDao().load(originalFileValue.getId()), this.getInputFieldValueDao(), this.getFileDao());
					}
				}
				if (outEcrfFieldValues != null || logProband || logTrial) {
					result = ecrfFieldValueDao.toECRFFieldValueOutVO(ecrfFieldValue);
				}
				if (outJsEcrfFieldValues != null && !CommonUtil.isEmptyString(ecrfField.getJsVariableName())) {
					resultJs = ecrfFieldValueDao.toECRFFieldValueJsonVO(ecrfFieldValue);
				}
				if (logProband) {
					ServiceUtil.logSystemMessage(listEntry.getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_VALUE_UPDATED, result, original,
							journalEntryDao);
				}
				if (logTrial) {
					ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.ECRF_FIELD_VALUE_UPDATED, result, original,
							journalEntryDao);
				}
			} else {
				if (outEcrfFieldValues != null) {
					result = ecrfFieldValueDao.toECRFFieldValueOutVO(originalEcrfFieldValue);
				}
				if (outJsEcrfFieldValues != null && !CommonUtil.isEmptyString(ecrfField.getJsVariableName())) {
					resultJs = ecrfFieldValueDao.toECRFFieldValueJsonVO(originalEcrfFieldValue);
				}
			}
		}
		if (sectionIndexMap != null && ecrfFieldValueIn.getIndex() != null) {
			if (sectionIndexMap.containsKey(ecrfField.getSection())) {
				sectionIndexMap.get(ecrfField.getSection()).add(ecrfFieldValueIn.getIndex());
			} else {
				LinkedHashSet<Long> indexes = new LinkedHashSet<Long>();
				indexes.add(ecrfFieldValueIn.getIndex());
				sectionIndexMap.put(ecrfField.getSection(), indexes);
			}
		}
		if (outEcrfFieldValues != null) {
			outEcrfFieldValues.add(result);
		}
		if (resultJs != null) {
			outJsEcrfFieldValues.add(resultJs);
		}
	}

	private void addUpdateProbandListEntryTagValue(ProbandListEntryTagValueInVO probandListEntryTagValueIn, ProbandListEntry listEntry, ProbandListEntryTag listEntryTag,
			Timestamp now, User user, boolean force, boolean logTrial,
			boolean logProband, ArrayList<ProbandListEntryTagValueOutVO> tagValues, ArrayList<ProbandListEntryTagValueJsonVO> jsTagValues) throws Exception {
		ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
		Long id = probandListEntryTagValueIn.getId();
		ProbandListEntryTagValueOutVO result = null;
		ProbandListEntryTagValueJsonVO resultJs = null;
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		if (id == null) {
			// override disabled values with preset:
			//if (listEntryTag.isDisabled()) {
			//	probandListEntryTagValueIn = ServiceUtil.createPresetProbandListEntryTagInValue(listEntryTag, listEntry.getId(), this.getInputFieldSelectionSetValueDao());
			//}
			probandListEntryTagValueIn = ServiceUtil.resolveInputFieldUnit(probandListEntryTagValueIn, listEntryTag.getField(), null);
			checkProbandListEntryTagValueInput(probandListEntryTagValueIn, null, listEntry, listEntryTag);
			ServiceUtil.addAutocompleteSelectionSetValue(listEntryTag.getField(), probandListEntryTagValueIn.getTextValue(), now, user, this.getInputFieldSelectionSetValueDao(),
					journalEntryDao);
			ProbandListEntryTagValue listEntryTagValue = probandListEntryTagValueDao.probandListEntryTagValueInVOToEntity(probandListEntryTagValueIn);
			if (probandListEntryTagValueIn.getFileValue() != null) {
				listEntryTagValue.getValue().setFileValue(
						ServiceUtil.createInputFieldValueFile(probandListEntryTagValueIn.getFileValue(), now, user, this.getFileDao(), this.getMimeTypeDao()));
			}
			CoreUtil.modifyVersion(listEntryTagValue, now, user);
			InputFieldValue inputFieldValue = listEntryTagValue.getValue();
			this.getInputFieldValueDao().create(inputFieldValue);
			listEntryTagValue = probandListEntryTagValueDao.create(listEntryTagValue);
			notifyVisitScheduleItemReminder(listEntry, listEntryTag, now);
			if (tagValues != null || logTrial || logProband) {
				result = probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(listEntryTagValue);
			}
			if (jsTagValues != null && !CommonUtil.isEmptyString(listEntryTag.getJsVariableName())) {
				resultJs = probandListEntryTagValueDao.toProbandListEntryTagValueJsonVO(listEntryTagValue);
			}
			if (logProband) {
				ServiceUtil.logSystemMessage(listEntry.getProband(), result.getTag().getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_VALUE_CREATED, result, null,
						journalEntryDao);
			}
			if (logTrial) {
				ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_VALUE_CREATED, result,
						null,
						journalEntryDao);
			}
		} else {
			ProbandListEntryTagValue originalListEntryTagValue = CheckIDUtil.checkProbandListEntryTagValueId(id, probandListEntryTagValueDao);
			probandListEntryTagValueIn = ServiceUtil.resolveInputFieldUnit(probandListEntryTagValueIn, listEntryTag.getField(), originalListEntryTagValue.getValue());
			if (//!listEntryTag.isDisabled()
				//	&& 
			!ServiceUtil.probandListEntryTagValueEquals(probandListEntryTagValueIn, originalListEntryTagValue.getValue(), force)) {
				boolean isEqual = ServiceUtil.probandListEntryTagValueEquals(probandListEntryTagValueIn, originalListEntryTagValue.getValue(), false);
				checkProbandListEntryTagValueInput(probandListEntryTagValueIn, originalListEntryTagValue.getValue(), listEntry, listEntryTag); // access original associations before evict
				ServiceUtil.addAutocompleteSelectionSetValue(listEntryTag.getField(), probandListEntryTagValueIn.getTextValue(), now, user,
						this.getInputFieldSelectionSetValueDao(),
						journalEntryDao);
				ProbandListEntryTagValueOutVO original = null;
				if (logProband || logTrial) {
					original = probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(originalListEntryTagValue);
				}
				File originalFileValue = originalListEntryTagValue.getValue().getFileValue();
				probandListEntryTagValueDao.evict(originalListEntryTagValue);
				ProbandListEntryTagValue listEntryTagValue = probandListEntryTagValueDao.probandListEntryTagValueInVOToEntity(probandListEntryTagValueIn);
				if (probandListEntryTagValueIn.getFileValue() != null) {
					listEntryTagValue.getValue().setFileValue(
							ServiceUtil.createInputFieldValueFile(probandListEntryTagValueIn.getFileValue(), now, user, this.getFileDao(), this.getMimeTypeDao()));
				}
				CoreUtil.modifyVersion(originalListEntryTagValue, listEntryTagValue, now, user);
				probandListEntryTagValueDao.update(listEntryTagValue);
				if (originalFileValue != null) {
					ServiceUtil.removeOrphanInputFieldValueFile(this.getFileDao().load(originalFileValue.getId()), this.getInputFieldValueDao(), this.getFileDao());
				}
				if (!isEqual) {
					notifyVisitScheduleItemReminder(listEntry, listEntryTag, now);
				}
				if (tagValues != null || logTrial || logProband) {
					result = probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(listEntryTagValue);
				}
				if (jsTagValues != null && !CommonUtil.isEmptyString(listEntryTag.getJsVariableName())) {
					resultJs = probandListEntryTagValueDao.toProbandListEntryTagValueJsonVO(listEntryTagValue);
				}
				if (logProband) {
					ServiceUtil.logSystemMessage(listEntry.getProband(), result.getTag().getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_VALUE_UPDATED, result,
							original,
							journalEntryDao);
				}
				if (logTrial) {
					ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_VALUE_UPDATED,
							result,
							original,
							journalEntryDao);
				}
			} else {
				if (tagValues != null) {
					result = probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(originalListEntryTagValue);
				}
				if (jsTagValues != null && !CommonUtil.isEmptyString(listEntryTag.getJsVariableName())) {
					resultJs = probandListEntryTagValueDao.toProbandListEntryTagValueJsonVO(originalListEntryTagValue);
				}
			}
		}
		if (tagValues != null) {
			tagValues.add(result);
		}
		if (resultJs != null) {
			jsTagValues.add(resultJs);
		}
	}

	private int addValidationEcrfFieldStatusEntries(ECRFStatusEntry statusEntry, boolean addSeries, Timestamp now, User user) throws Exception {
		ProbandListEntry listEntry = statusEntry.getListEntry();
		ECRF ecrf = statusEntry.getEcrf();
		Visit visit = statusEntry.getVisit();
		Long repeatIndex = statusEntry.getRepeatIndex();
		ProbandListEntryOutVO listEntryVO = this.getProbandListEntryDao().toProbandListEntryOutVO(listEntry);
		// edit checks based on subject PII are discouraged, if present we raise a mismatch etc. as on screen:
		// if (!listEntryVO.getProband().getDecrypted()) {
		// throw L10nUtil.initServiceException(ServiceExceptionCodes.CANNOT_DECRYPT_PROBAND);
		// }
		UserOutVO userVO = this.getUserDao().toUserOutVO(user);
		Collection visitScheduleItems = null;
		Collection probandGroups = null;
		//if (listEntry.getGroup() != null) {
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		visitScheduleItems = visitScheduleItemDao.findByTrialGroupVisitProbandTravel(listEntry.getTrial().getId(),
				listEntry.getGroup() != null ? listEntry.getGroup().getId() : null,
				visit != null ? visit.getId() : null, //narrow ecrf visit?
				listEntry.getProband().getId(), null, null, true, null);
		visitScheduleItemDao.toVisitScheduleItemOutVOCollection(visitScheduleItems);
		//}
		ProbandGroupDao probandGroupDao = this.getProbandGroupDao();
		probandGroups = probandGroupDao.findByTrial(listEntry.getTrial().getId(), null);
		probandGroupDao.toProbandGroupOutVOCollection(probandGroups);
		InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
		Collection<ProbandListEntryTagValueJsonVO> probandListEntryTagValues = ServiceUtil.getProbandListEntryTagJsonValues(
				probandListEntryTagValueDao.findByListEntryJs(listEntryVO.getId(), true, null, null),
				false, probandListEntryTagValueDao, inputFieldSelectionSetValueDao);
		InquiryValueDao inquiryValueDao = this.getInquiryValueDao();
		//Collection<InquiryValueJsonVO> inquiryValues = ServiceUtil.getInquiryJsonValues(
		//		inquiryValueDao.findByProbandTrialActiveJs(listEntry.getProband().getId(), listEntry.getTrial().getId(), null, null, sort, null, null), false, inquiryValueDao,
		//		inputFieldSelectionSetValueDao);
		HashMap<String, Long> maxSeriesIndexMap = null;
		HashMap<String, Long> fieldMaxPositionMap = null;
		HashMap<String, Long> fieldMinPositionMap = null;
		HashMap<String, Set<ECRFField>> seriesEcrfFieldMap = null;
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		if (addSeries) {
			maxSeriesIndexMap = new HashMap<String, Long>();
			fieldMaxPositionMap = new HashMap<String, Long>();
			fieldMinPositionMap = new HashMap<String, Long>();
			seriesEcrfFieldMap = new HashMap<String, Set<ECRFField>>();
			ServiceUtil.initSeriesEcrfFieldMaps(
					this.getECRFFieldDao().findByTrialEcrfSeriesJs(null, ecrf.getId(), true, true, true, null),
					listEntryVO.getId(),
					ecrf.getId(),
					visit != null ? visit.getId() : null, repeatIndex,
					maxSeriesIndexMap,
					fieldMaxPositionMap,
					fieldMinPositionMap,
					seriesEcrfFieldMap,
					ecrfFieldValueDao);
		}
		Collection<ECRFFieldValueJsonVO> jsValues = ServiceUtil.getEcrfFieldJsonValues(visit != null ? visit.getId() : null, repeatIndex,
				ecrfFieldValueDao.findByListEntryEcrfVisitJsField(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, true, true, null, null),
				maxSeriesIndexMap, fieldMaxPositionMap, fieldMinPositionMap, seriesEcrfFieldMap,
				false, ecrfFieldValueDao, inputFieldSelectionSetValueDao);
		FieldCalculation fieldCalculation = new FieldCalculation(this.getFileDao(), this.getTrialDao());
		fieldCalculation.setProbandListEntry(listEntryVO);
		fieldCalculation.setActiveUser(userVO);
		fieldCalculation.setLocale(Locales.AUDIT_TRAIL);
		fieldCalculation.setProbandListEntryTagValues(probandListEntryTagValues);
		//fieldCalculation.setInquiryValues(inquiryValues);
		fieldCalculation.setVisitScheduleItems(visitScheduleItems);
		fieldCalculation.setProbandGroups(probandGroups);
		fieldCalculation.setECRFFieldInputFieldVariableValues(jsValues);
		Exception scriptException = null;
		int errorCount = 0;
		HashMap<Long, HashMap<Long, ValidationError>> validationErrorMap = new HashMap<Long, HashMap<Long, ValidationError>>();
		try {
			Iterator<ValidationError> it = fieldCalculation.initInputFieldVariables().iterator();
			while (it.hasNext()) {
				ValidationError msg = it.next();
				if (validationErrorMap.containsKey(msg.getEcrfFieldId())) {
					validationErrorMap.get(msg.getEcrfFieldId()).put(msg.getIndex(), msg);
				} else {
					HashMap<Long, ValidationError> indexErrorMap = new HashMap<Long, ValidationError>();
					indexErrorMap.put(msg.getIndex(), msg);
					validationErrorMap.put(msg.getEcrfFieldId(), indexErrorMap);
				}
				errorCount++;
			}
		} catch (Exception e) {
			scriptException = e;
		}
		Iterator<Map> ecrfFieldValuesIt = ecrfFieldValueDao
				.findByListEntryEcrfVisitJsField(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, true, null, null, null).iterator();
		while (ecrfFieldValuesIt.hasNext()) {
			Map<String, Object> entities = ecrfFieldValuesIt.next();
			ECRFFieldValue ecrfFieldValue = (ECRFFieldValue) entities.get(ServiceUtil.ECRF_FIELD_VALUE_DAO_ECRF_FIELD_VALUE_ALIAS);
			ECRFField ecrfField;
			Long index;
			if (ecrfFieldValue == null) {
				ecrfField = (ECRFField) entities.get(ServiceUtil.ECRF_FIELD_VALUE_DAO_ECRF_FIELD_ALIAS);
				index = (ecrfField.isSeries() ? 0l : null);
			} else {
				ecrfField = ecrfFieldValue.getEcrfField();
				index = ecrfFieldValue.getIndex();
			}
			ECRFFieldStatusEntryInVO newEcrfFieldStatusEntry = new ECRFFieldStatusEntryInVO();
			newEcrfFieldStatusEntry.setVisitId(visit != null ? visit.getId() : null);
			newEcrfFieldStatusEntry.setRepeatIndex(repeatIndex);
			newEcrfFieldStatusEntry.setEcrfFieldId(ecrfField.getId());
			newEcrfFieldStatusEntry.setListEntryId(listEntry.getId());
			newEcrfFieldStatusEntry.setIndex(index);
			ValidationError msg;
			HashMap<Long, ValidationError> indexErrorMap;
			if (scriptException != null) {
				ECRFFieldStatusEntry lastStatus = this.getECRFFieldStatusEntryDao().findLastStatus(ECRFFieldStatusQueue.VALIDATION, listEntry.getId(),
						visit != null ? visit.getId() : null, repeatIndex, ecrfField.getId(), index);
				if (lastStatus == null || lastStatus.getStatus().getTransitions().contains(this.getECRFFieldStatusTypeDao().getValidationFailed())) {
					newEcrfFieldStatusEntry.setStatusId(this.getECRFFieldStatusTypeDao().getValidationFailed().getId());
					newEcrfFieldStatusEntry.setComment(scriptException.getMessage());
				} else {
					continue;
				}
			} else if ((indexErrorMap = validationErrorMap.get(ecrfField.getId())) != null && (msg = indexErrorMap.get(index)) != null) {
				ECRFFieldStatusEntry lastStatus = this.getECRFFieldStatusEntryDao().findLastStatus(ECRFFieldStatusQueue.VALIDATION, listEntry.getId(),
						visit != null ? visit.getId() : null, repeatIndex, ecrfField.getId(), index);
				if (lastStatus == null || lastStatus.getStatus().getTransitions().contains(this.getECRFFieldStatusTypeDao().getValidationError())) {
					newEcrfFieldStatusEntry.setStatusId(this.getECRFFieldStatusTypeDao().getValidationError().getId());
					newEcrfFieldStatusEntry.setComment(msg.getOutput());
				} else {
					continue;
				}
			} else {
				ECRFFieldStatusEntry lastStatus = this.getECRFFieldStatusEntryDao().findLastStatus(ECRFFieldStatusQueue.VALIDATION, listEntry.getId(),
						visit != null ? visit.getId() : null, repeatIndex, ecrfField.getId(), index);
				if (lastStatus != null && lastStatus.getStatus().getTransitions().contains(this.getECRFFieldStatusTypeDao().getValidationSuccess())) {
					// or write always?
					newEcrfFieldStatusEntry.setStatusId(this.getECRFFieldStatusTypeDao().getValidationSuccess().getId());
				} else {
					continue;
				}
			}
			addEcrfFieldStatusEntry(newEcrfFieldStatusEntry, statusEntry, ECRFFieldStatusQueue.VALIDATION, now, user, false, false, true);
		}
		statusEntry.setValidationTimestamp(now);
		if (scriptException != null) {
			statusEntry.setValidationStatus(ECRFValidationStatus.FAILED);
			statusEntry.setValidationResponseMsg(L10nUtil.getMessage(Locales.NOTIFICATION, MessageCodes.ECRF_VALIDATION_FAILED_RESPONSE,
					DefaultMessages.ECRF_VALIDATION_FAILED_RESPONSE,
					scriptException.getMessage()));
		} else if (errorCount > 0) {
			statusEntry.setValidationStatus(ECRFValidationStatus.OK);
			statusEntry.setValidationResponseMsg(L10nUtil.getMessage(Locales.NOTIFICATION, MessageCodes.ECRF_VALIDATION_OK_ERRORS_RESPONSE,
					DefaultMessages.ECRF_VALIDATION_OK_ERRORS_RESPONSE,
					errorCount));
		} else {
			statusEntry.setValidationStatus(ECRFValidationStatus.OK);
			statusEntry.setValidationResponseMsg(L10nUtil.getMessage(Locales.NOTIFICATION, MessageCodes.ECRF_VALIDATION_OK_NO_ERROR_RESPONSE,
					DefaultMessages.ECRF_VALIDATION_OK_NO_ERROR_RESPONSE));
		}
		this.getECRFStatusEntryDao().update(statusEntry);
		return errorCount;
	}

	private void applyListEntryTagRandomization(Trial trial, ProbandListEntry probandListEntry, ProbandListEntry originalProbandListEntry, Randomization randomization,
			Timestamp now, User user) throws Exception {
		ProbandListEntryTag randomizationTag = randomization.checkRandomizeProbandListEntryTag(trial);
		ProbandListEntryTagValueInVO tagIn;
		ProbandListEntryTagValue originalTagValue = null;
		if (originalProbandListEntry != null) {
			try {
				originalTagValue = this.getProbandListEntryTagValueDao().findByListEntryListEntryTag(originalProbandListEntry.getId(), this.getProbandListEntryTagDao()
						.findByTrialFieldStratificationRandomize(trial.getId(), null, null, true).iterator().next().getId()).iterator().next();
			} catch (NoSuchElementException e) {
			}
		}
		switch (randomization.getType()) {
			case TAG_SELECT:
				if (originalTagValue != null) {
					Collection<InputFieldSelectionSetValue> values = originalTagValue.getValue().getSelectionValues();
					if (values != null && values.size() > 0) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.RANDOMIZE_INPUT_FIELD_SELECTION_SET_VALUE_NOT_EMPTY);
					}
				}
				InputFieldSelectionSetValue selectionSetValue = randomization.getRandomizedInputFieldSelectionSetValue(trial, originalProbandListEntry);
				tagIn = ServiceUtil.createPresetProbandListEntryTagInValue(randomizationTag, probandListEntry.getId(), this.getInputFieldSelectionSetValueDao());
				tagIn.getSelectionValueIds().clear();
				tagIn.getSelectionValueIds().add(selectionSetValue.getId());
				if (originalTagValue != null) {
					tagIn.setId(originalTagValue.getId());
					tagIn.setVersion(originalTagValue.getVersion());
				}
				addUpdateProbandListEntryTagValue(tagIn, probandListEntry, randomizationTag, now, user, true,
						Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL),
						Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND), null,
						null);
				break;
			case TAG_TEXT:
				if (originalTagValue != null) {
					String textValue = originalTagValue.getValue().getStringValue();
					if (textValue != null && textValue.length() > 0) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.RANDOMIZE_INPUT_FIELD_TEXT_VALUE_NOT_EMPTY);
					}
				}
				String textValue = randomization.getRandomizedInputFieldTextValue(trial, originalProbandListEntry);
				tagIn = ServiceUtil.createPresetProbandListEntryTagInValue(randomizationTag, probandListEntry.getId(), this.getInputFieldSelectionSetValueDao());
				tagIn.setTextValue(textValue);
				if (originalTagValue != null) {
					tagIn.setId(originalTagValue.getId());
					tagIn.setVersion(originalTagValue.getVersion());
				}
				addUpdateProbandListEntryTagValue(tagIn, probandListEntry, randomizationTag, now, user, true,
						Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL),
						Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND), null,
						null);
				break;
			default:
				throw new IllegalArgumentException(
						L10nUtil.getMessage(MessageCodes.UNSUPPORTED_RANDOMIZATION_TYPE, DefaultMessages.UNSUPPORTED_RANDOMIZATION_TYPE, randomization.getType()));
		}
	}

	private void checkAddEcrfFieldInput(ECRFFieldInVO ecrfFieldIn, boolean checkDeferredConstraints) throws ServiceException {
		Trial trial = CheckIDUtil.checkTrialId(ecrfFieldIn.getTrialId(), this.getTrialDao());
		ServiceUtil.checkTrialLocked(trial);
		// lock the eCRF before the input field, in the same order as the collision finders (addUpdateEcrf holds the eCRF lock already):
		ECRF ecrf = checkDeferredConstraints ? CheckIDUtil.checkEcrfId(ecrfFieldIn.getEcrfId(), this.getECRFDao(), LockMode.PESSIMISTIC_WRITE)
				: CheckIDUtil.checkEcrfId(ecrfFieldIn.getEcrfId(), this.getECRFDao());
		if (!trial.equals(ecrf.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_WRONG_ECRF, CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
		}
		CheckIDUtil.checkInputFieldId(ecrfFieldIn.getFieldId(), this.getInputFieldDao(), LockMode.PESSIMISTIC_WRITE);
		checkEcrfFieldInput(ecrfFieldIn, checkDeferredConstraints);
		ServiceUtil.checkLockedEcrfs(ecrf, this.getECRFStatusEntryDao(), this.getECRFDao());
		if (checkDeferredConstraints && ecrfFieldIn.getSeries()
				&& this.getECRFFieldDao().getCount(null, ecrfFieldIn.getEcrfId(), ecrfFieldIn.getSection(), null, null) > 0 // optimization, bulk inserts
		) {
			if (this.getECRFFieldValueDao().getCount(ecrfFieldIn.getEcrfId(), ecrfFieldIn.getSection()) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_SECTION_WITH_VALUES, ecrfFieldIn.getSection());
			}
			if (this.getECRFFieldStatusEntryDao().getCount(ecrfFieldIn.getEcrfId(), ecrfFieldIn.getSection()) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_SECTION_WITH_STATUS_ENTRIES, ecrfFieldIn.getSection());
			}
		}
	}

	private void lockEcrfFieldInputFields(Collection<ECRFField> ecrfFields) throws ServiceException {
		// lock the input fields of value saves by id, then re-read the eCRF fields, which were loaded before: if the input field of one was changed
		// while waiting, the values would be checked against the old one, so refuse like a concurrent modification:
		HashMap<Long, Long> inputFieldIds = new HashMap<Long, Long>(ecrfFields.size());
		ArrayList<InputField> inputFields = new ArrayList<InputField>(ecrfFields.size());
		Iterator<ECRFField> it = ecrfFields.iterator();
		while (it.hasNext()) {
			ECRFField ecrfField = it.next();
			inputFieldIds.put(ecrfField.getId(), ecrfField.getField().getId());
			inputFields.add(ecrfField.getField());
		}
		ServiceUtil.lockInputFieldsForValues(inputFields, this.getInputFieldDao());
		it = ecrfFields.iterator();
		while (it.hasNext()) {
			ECRFField ecrfField = it.next();
			this.getECRFFieldDao().refresh(ecrfField);
			if (!ecrfField.getField().getId().equals(inputFieldIds.get(ecrfField.getId()))) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_WAS_MODIFIED_SINCE, ecrfField.getModifiedUser().getName());
			}
		}
	}

	private void lockEcrfInputFields(ECRF ecrf) {
		// the eCRF-wide checks for saved values lock all input fields of the eCRF by id, after the eCRF, as the value saves lock only those:
		ArrayList<InputField> inputFields = new ArrayList<InputField>();
		Iterator<ECRFField> ecrfFieldsIt = ecrf.getEcrfFields().iterator();
		while (ecrfFieldsIt.hasNext()) {
			inputFields.add(ecrfFieldsIt.next().getField());
		}
		ServiceUtil.lockInputFields(inputFields, this.getInputFieldDao());
	}

	private void lockInputFields(Collection<InputField> inputFields, Iterator<Long> inputFieldIds) {
		// the bulk addUpdate methods lock all input fields involved up front by id, after the trial resp. eCRF, like the value saves lock theirs,
		// instead of one by one in the order the items come in, so they cannot deadlock with value saves of other trials sharing input fields:
		ArrayList<InputField> lockInputFields = new ArrayList<InputField>(inputFields);
		while (inputFieldIds.hasNext()) {
			Long inputFieldId = inputFieldIds.next();
			InputField inputField = inputFieldId != null ? this.getInputFieldDao().load(inputFieldId) : null;
			if (inputField != null) {
				lockInputFields.add(inputField);
			}
		}
		ServiceUtil.lockInputFields(lockInputFields, this.getInputFieldDao());
	}

	private Object[] checkAddEcrfFieldStatusEntryInput(ECRFFieldStatusEntryInVO ecrfFieldStatusEntryIn, ECRFStatusEntry ecrfStatusEntry, ECRFFieldStatusQueue queue, Timestamp now,
			User user, boolean action)
			throws Exception {
		// referential checks
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(ecrfFieldStatusEntryIn.getListEntryId(), this.getProbandListEntryDao(), LockMode.PESSIMISTIC_WRITE);
		ECRFField ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldStatusEntryIn.getEcrfFieldId(), this.getECRFFieldDao());
		Visit visit = null;
		if (ecrfFieldStatusEntryIn.getVisitId() != null) {
			visit = CheckIDUtil.checkVisitId(ecrfFieldStatusEntryIn.getVisitId(), this.getVisitDao());
		}
		Long repeatIndex = ecrfFieldStatusEntryIn.getRepeatIndex();
		ECRFFieldStatusType state = CheckIDUtil.checkEcrfFieldStatusTypeId(ecrfFieldStatusEntryIn.getStatusId(), this.getECRFFieldStatusTypeDao());
		if (!listEntry.getTrial().equals(ecrfField.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_FOR_WRONG_TRIAL);
		}
		ECRF ecrf = ecrfField.getEcrf();
		ServiceUtil.checkTrialLocked(ecrf.getTrial());
		if (!ecrf.getTrial().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_NOT_ENABLED_FOR_TRIAL,
					ecrf.getTrial().getName());
		}
		if (ecrf.isDisabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_ECRF, ecrf.getName());
		}
		ServiceUtil.checkProbandLocked(listEntry.getProband());
		if (ecrfStatusEntry == null) {
			ecrfStatusEntry = this.getECRFStatusEntryDao().findByListEntryEcrfVisit(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex);
			if (ecrfStatusEntry == null) {
				ECRFStatusType statusType = this.getECRFStatusTypeDao().findInitialStates().iterator().next();
				this.getECRFDao().lock(ecrf, LockMode.PESSIMISTIC_WRITE);
				Object[] resultItems = addEcrfStatusEntry(listEntry, ecrf, visit, repeatIndex, statusType, null, now, user);
				ecrfStatusEntry = (ECRFStatusEntry) resultItems[0];
			}
		}
		// lock the input field after the eCRF, like the value saves, so deleting the eCRF field, which counts its status entries, cannot race with it:
		this.getInputFieldDao().lock(ecrfField.getField(), LockMode.PESSIMISTIC_WRITE);
		if (visit != null) {
			if (!visit.equals(ecrfStatusEntry.getVisit())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_INVALID_VISIT);
			}
		} else {
			if (ecrfStatusEntry.getVisit() != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_INVALID_VISIT);
			}
		}
		if (repeatIndex != null ? !repeatIndex.equals(ecrfStatusEntry.getRepeatIndex()) : ecrfStatusEntry.getRepeatIndex() != null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_INVALID_REPEAT_INDEX);
		}
		if (ecrfStatusEntry.getStatus().isFieldStatusLockdown()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_INPUT_LOCKED_FOR_ECRF_STATUS,
					L10nUtil.getEcrfStatusTypeName(Locales.USER, ecrfStatusEntry.getStatus().getNameL10nKey()));
		}
		if (listEntry.getLastStatus() != null && !listEntry.getLastStatus().getStatus().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_PROBAND_LIST_STATUS,
					L10nUtil.getProbandListStatusTypeName(Locales.USER, listEntry.getLastStatus().getStatus().getNameL10nKey()));
		}
		checkEcrfFieldStatusIndex(ecrfField, listEntry.getId(), visit != null ? visit.getId() : null, repeatIndex, ecrfField.getId(), ecrfFieldStatusEntryIn.getIndex());
		if (!action
				&& (state.isResolved() && Settings.getEcrfFieldStatusQueueList(SettingCodes.RESOLVE_ECRF_FIELD_STATUS_RESTRICTION_QUEUES, Bundle.SETTINGS,
						DefaultSettings.RESOLVE_ECRF_FIELD_STATUS_RESTRICTION_QUEUES).contains(state.getQueue()))) {
			checkTeamMemberResolve(listEntry.getTrial(), user);
		}
		ECRFFieldStatusEntry lastStatus = this.getECRFFieldStatusEntryDao().findLastStatus(queue, listEntry.getId(), visit != null ? visit.getId() : null, repeatIndex,
				ecrfField.getId(), ecrfFieldStatusEntryIn.getIndex());
		Boolean system = (action ? null : false);
		boolean validState = false;
		if (lastStatus == null) {
			Iterator<ECRFFieldStatusType> statesIt = this.getECRFFieldStatusTypeDao().findInitialStates(queue, system).iterator();
			while (statesIt.hasNext()) {
				if (state.equals(statesIt.next())) {
					validState = true;
					break;
				}
			}
			if (!validState) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_INITIAL_ECRF_FIELD_STATUS_TYPE,
						L10nUtil.getEcrfFieldStatusTypeName(Locales.USER, state.getNameL10nKey()));
			}
		} else {
			ECRFFieldStatusType lastState = lastStatus.getStatus();
			Iterator<ECRFFieldStatusType> statesIt = this.getECRFFieldStatusTypeDao().findTransitions(lastState.getId(), system).iterator();
			while (statesIt.hasNext()) {
				if (state.equals(statesIt.next())) {
					validState = true;
					break;
				}
			}
			if (!validState) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_NEW_ECRF_FIELD_STATUS_TYPE,
						L10nUtil.getEcrfFieldStatusTypeName(Locales.USER, state.getNameL10nKey()));
			}
		}
		String comment = ecrfFieldStatusEntryIn.getComment();
		if (CommonUtil.isEmptyString(comment) && state.isCommentRequired()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_COMMENT_REQUIRED);
		}
		return new Object[] { lastStatus, ecrfStatusEntry };
	}

	private void checkAddEcrfInput(ECRFInVO ecrfIn) throws ServiceException {
		checkEcrfInput(ecrfIn);
	}

	private void checkAddEcrfStatusEntry(ProbandListEntry listEntry, ECRF ecrf, Visit visit, Long repeatIndex, ECRFStatusType statusType, User user) throws ServiceException {
		if (!ecrf.getTrial().equals(listEntry.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_STATUS_ENTRY_DIFFERENT_TRIALS);
		}
		ServiceUtil.checkTrialLocked(listEntry.getTrial());
		if (!listEntry.getTrial().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_NOT_ENABLED_FOR_TRIAL,
					listEntry.getTrial().getName());
		}
		ServiceUtil.checkProbandLocked(listEntry.getProband());
		if (listEntry.getLastStatus() != null && !listEntry.getLastStatus().getStatus().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_PROBAND_LIST_STATUS,
					L10nUtil.getProbandListStatusTypeName(Locales.USER, listEntry.getLastStatus().getStatus().getNameL10nKey()));
		}
		checkEcrfVisit(ecrf, visit);
		checkEcrfRepeatIndex(ecrf, repeatIndex, true);
		if (repeatIndex != null) {
			// entries are added one after the other (list entry and eCRF are locked by the caller):
			Long maxRepeatIndex = this.getECRFStatusEntryDao().getMaxRepeatIndex(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null);
			long nextRepeatIndex = (maxRepeatIndex != null ? maxRepeatIndex.longValue() + 1l : 0l);
			if (repeatIndex.longValue() > nextRepeatIndex) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_REPEAT_INDEX_GAP, CommonUtil.getEcrfRepeatNumber(repeatIndex),
						CommonUtil.getEcrfRepeatNumber(nextRepeatIndex));
			}
		}
		boolean validState = false;
		Iterator<ECRFStatusType> statesIt = this.getECRFStatusTypeDao().findInitialStates().iterator();
		while (statesIt.hasNext()) {
			if (statusType.equals(statesIt.next())) {
				validState = true;
				break;
			}
		}
		if (!validState) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_INITIAL_ECRF_STATUS_TYPE, L10nUtil.getEcrfStatusTypeName(Locales.USER, statusType.getNameL10nKey()));
		}
		// entering signed:
		if (hasEcrfStatusAction(statusType, org.phoenixctms.ctsms.enumeration.ECRFStatusAction.SIGN_ECRF)) {
			CoreUtil.getUserContext().checkSigning();
			checkTeamMemberSign(listEntry.getTrial(), user);
			// entering verified:
		} else if (statusType.isVerified()) {
			checkTeamMemberVerify(listEntry.getTrial(), user);
		}
	}

	private void checkAddInquiryInput(InquiryInVO inquiryIn, boolean checkDeferredConstraints) throws ServiceException {
		// lock the trial before the input field, in the same order as the collision finders (the bulk addUpdate methods hold the trial lock already):
		Trial trial = checkDeferredConstraints ? CheckIDUtil.checkTrialId(inquiryIn.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE)
				: CheckIDUtil.checkTrialId(inquiryIn.getTrialId(), this.getTrialDao());
		ServiceUtil.checkTrialLocked(trial);
		InputField field = CheckIDUtil.checkInputFieldId(inquiryIn.getFieldId(), this.getInputFieldDao(), LockMode.PESSIMISTIC_WRITE);
		checkInquiryInput(inquiryIn, checkDeferredConstraints);
		checkInquiryVisits(inquiryIn, trial, null);
	}

	/**
	 * The visits of an inquiry: a subject has one value per assigned visit, or one without visit if there are none. So a
	 * visit cannot be removed while there are values for it, and the first visit cannot be assigned while there are
	 * values without visit. Value saves hold the lock of the inquiry's input field, which the caller has taken.
	 */
	private void checkInquiryVisits(InquiryInVO inquiryIn, Trial trial, Inquiry originalInquiry) throws ServiceException {
		HashSet<Visit> visits = new HashSet<Visit>();
		Collection<Long> visitIds = inquiryIn.getVisitIds();
		if (visitIds != null && visitIds.size() > 0) {
			Iterator<Long> it = visitIds.iterator();
			while (it.hasNext()) {
				Long id = it.next();
				if (id == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_VISIT_ID_IS_NULL);
				}
				Visit visit = CheckIDUtil.checkVisitId(id, this.getVisitDao());
				if (!visits.add(visit)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_DUPLICATE_VISIT, visit.getTitle());
				}
				if (!trial.equals(visit.getTrial())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_WRONG_VISIT, visit.getTitle(),
							CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
				}
			}
		}
		if (originalInquiry != null) {
			InquiryValueDao inquiryValueDao = this.getInquiryValueDao();
			Iterator<Visit> originalVisitsIt = originalInquiry.getVisits().iterator();
			while (originalVisitsIt.hasNext()) {
				Visit originalVisit = originalVisitsIt.next();
				if (!visits.contains(originalVisit) && inquiryValueDao.getCountByInquiryVisit(originalInquiry.getId(), originalVisit.getId()) > 0) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_VISIT_WITH_VALUES,
							this.getInquiryDao().toInquiryOutVO(originalInquiry).getUniqueName(), originalVisit.getTitle());
				}
			}
			if (visits.size() > 0 && originalInquiry.getVisits().size() == 0 && inquiryValueDao.getCountByInquiryVisit(originalInquiry.getId(), null) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_VALUES_WITHOUT_VISIT,
						this.getInquiryDao().toInquiryOutVO(originalInquiry).getUniqueName());
			}
		}
	}

	private void checkAddProbandListEntryTagInput(ProbandListEntryTagInVO listTagIn, boolean checkDeferredConstraints) throws ServiceException {
		// lock the trial before the input field, in the same order as the collision finders (the bulk addUpdate methods hold the trial lock already):
		Trial trial = checkDeferredConstraints ? CheckIDUtil.checkTrialId(listTagIn.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE)
				: CheckIDUtil.checkTrialId(listTagIn.getTrialId(), this.getTrialDao());
		ServiceUtil.checkTrialLocked(trial);
		InputField field = CheckIDUtil.checkInputFieldId(listTagIn.getFieldId(), this.getInputFieldDao(), LockMode.PESSIMISTIC_WRITE);
		checkProbandListEntryTagInput(listTagIn, trial, field, checkDeferredConstraints);
		if (listTagIn.getStratification()) {
			checkNoStratificationRandomizationLists(trial);
		}
	}

	private ArrayList<RandomizationListCodeInVO> checkAddTrialInput(TrialInVO trialIn, Collection<RandomizationListCodeInVO> codes) throws ServiceException {
		checkTrialInput(trialIn);
		TrialStatusTypeDao trialStatusTypeDao = this.getTrialStatusTypeDao();
		TrialStatusType state = CheckIDUtil.checkTrialStatusTypeId(trialIn.getStatusId(), trialStatusTypeDao);
		boolean validState = false;
		Iterator<TrialStatusType> statesIt = trialStatusTypeDao.findInitialStates().iterator();
		while (statesIt.hasNext()) {
			if (state.equals(statesIt.next())) {
				validState = true;
				break;
			}
		}
		if (!validState) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_INITIAL_TRIAL_STATUS_TYPE, L10nUtil.getTrialStatusTypeName(Locales.USER, state.getNameL10nKey()));
		}
		return Randomization.checkTrialInput(null, trialIn, codes, this.getTrialDao(), this.getProbandGroupDao(), this.getProbandListEntryDao(),
				this.getStratificationRandomizationListDao(),
				this.getProbandListEntryTagDao(), this.getInputFieldSelectionSetValueDao(), this.getProbandListEntryTagValueDao(),
				this.getRandomizationListCodeDao());
	}

	/**
	 * Refuses a change meant for another form than the stored one: a form of a repeatable eCRF can be deleted and added again
	 * with the same repeat index while a page shows it, or two users add the same form.
	 * ecrfStatusEntryId: the status entry of the form the change was made for, 0 if there was none yet, null for no check.
	 */
	private void checkEcrfStatusEntryId(ECRFStatusEntry statusEntry, Long ecrfStatusEntryId, ProbandListEntry listEntry, ECRF ecrf, Visit visit, Long repeatIndex)
			throws Exception {
		if (ecrfStatusEntryId == null) {
			return;
		}
		boolean valid;
		if (ecrfStatusEntryId.longValue() != 0l) {
			valid = statusEntry != null && ecrfStatusEntryId.equals(statusEntry.getId());
		} else {
			// the users of a visit's only form can save their first values at the same time, and an eCRF issue creates the status entry too:
			valid = statusEntry == null || !ecrf.isRepeatable()
					|| this.getECRFFieldValueDao().getCount(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, true, null, null) == 0l;
		}
		if (!valid) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FORM_CHANGED, CommonUtil.getEcrfRepeatName(ecrf.getName(), repeatIndex));
		}
	}

	/**
	 * Checks and locks (list entry, eCRF) for clearing values of a form. Returns its status entry, or null if it has none and createStatusEntry is not set.
	 */
	private ECRFStatusEntry checkClearEcrfFieldValues(Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusEntryId, boolean createStatusEntry,
			Timestamp now, User user) throws Exception {
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		checkEcrfRepeatIndex(ecrf, repeatIndex, true);
		Visit visit = null;
		if (visitId != null) {
			visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		ServiceUtil.checkTrialLocked(ecrf.getTrial());
		if (!ecrf.getTrial().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_NOT_ENABLED_FOR_TRIAL,
					ecrf.getTrial().getName());
		}
		if (ecrf.isDisabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_ECRF, ecrf.getName());
		}
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao(), LockMode.PESSIMISTIC_WRITE);
		// Lock eCRF for clear as well: concurrent clears of different listentries still
		// mutate shared ecrfField.fieldValues and can race on InputFieldValue deletes.
		this.getECRFDao().lock(ecrf, LockMode.PESSIMISTIC_WRITE);
		if (!ecrf.getTrial().equals(listEntry.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUES_FOR_WRONG_TRIAL);
		}
		ServiceUtil.checkProbandLocked(listEntry.getProband());
		ECRFStatusEntry statusEntry = this.getECRFStatusEntryDao().findByListEntryEcrfVisit(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex);
		checkEcrfStatusEntryId(statusEntry, ecrfStatusEntryId, listEntry, ecrf, visit, repeatIndex);
		if (statusEntry == null) {
			if (!createStatusEntry) {
				return null;
			}
			ECRFStatusType statusType = this.getECRFStatusTypeDao().findInitialStates().iterator().next();
			Object[] resultItems = addEcrfStatusEntry(listEntry, ecrf, visit, repeatIndex, statusType, null, now, user);
			statusEntry = (ECRFStatusEntry) resultItems[0];
		}
		if (statusEntry.getStatus().isValueLockdown()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_LOCKED_FOR_ECRF_STATUS,
					L10nUtil.getEcrfStatusTypeName(Locales.USER, statusEntry.getStatus().getNameL10nKey()));
		}
		if (listEntry.getLastStatus() != null && !listEntry.getLastStatus().getStatus().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_PROBAND_LIST_STATUS,
					L10nUtil.getProbandListStatusTypeName(Locales.USER, listEntry.getLastStatus().getStatus().getNameL10nKey()));
		}
		return statusEntry;
	}

	private void checkEcrfFieldInput(ECRFFieldInVO ecrfFieldIn, boolean checkDeferredConstraints) throws ServiceException {
		if (ecrfFieldIn.getSection() != null && !ecrfFieldIn.getSection().trim().equals(ecrfFieldIn.getSection())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_ECRF_FIELD_SECTION, ecrfFieldIn.getSection());
		}
		boolean hasJsValueExpression = !JavaScriptCompressor.isEffectivelyEmpty(ecrfFieldIn.getJsValueExpression());
		if (hasJsValueExpression && ServiceUtil.isInputFieldType(this.getInputFieldDao().load(ecrfFieldIn.getFieldId()), InputFieldType.FILE)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_JS_VALUE_EXPRESSION_NOT_ALLOWED);
		}
		boolean hasJsOutputExpression = !JavaScriptCompressor.isEffectivelyEmpty(ecrfFieldIn.getJsOutputExpression());
		if (CommonUtil.isEmptyString(ecrfFieldIn.getJsVariableName())) {
			if (hasJsValueExpression || hasJsOutputExpression) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_JS_VARIABLE_NAME_REQUIRED);
			}
		} else {
			if (!JS_VARIABLE_NAME_REGEXP.matcher(ecrfFieldIn.getJsVariableName()).find()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_JS_VARIABLE_NAME_INVALID, ecrfFieldIn.getJsVariableName());
			}
		}
		if (ecrfFieldIn.getNotify() && !hasJsValueExpression && !hasJsOutputExpression) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_NO_EXPRESSION_FOR_NOTIFY);
		}
		if (ecrfFieldIn.getReasonForChangeRequired() && !ecrfFieldIn.getAuditTrail()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_AUDIT_TRAIL_FALSE);
		}
		if (checkDeferredConstraints) {
			checkEcrfFieldInputDeferredConstraints(ecrfFieldIn);
		}
	}

	private void checkEcrfFieldInputDeferredConstraints(ECRFFieldInVO ecrfFieldIn) throws ServiceException {
		if ((new EcrfFieldSeriesCollisionFinder(this.getECRFDao(), this.getECRFFieldDao())).collides(ecrfFieldIn)) {
			// all fields within section must have same "series" flag
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_SERIES_FLAG_INCONSISTENT, ecrfFieldIn.getSection());
		}
		if ((new EcrfFieldPositionCollisionFinder(this.getECRFDao(), this.getECRFFieldDao())).collides(ecrfFieldIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_POSITION_NOT_UNIQUE, ecrfFieldIn.getSection(), ecrfFieldIn.getPosition().toString());
		}
		if (!CommonUtil.isEmptyString(ecrfFieldIn.getJsVariableName())) {
			if ((new EcrfFieldJsVariableNameCollisionFinder(this.getECRFDao(), this.getECRFFieldDao())).collides(ecrfFieldIn)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_JS_VARIABLE_NAME_NOT_UNIQUE, ecrfFieldIn.getJsVariableName());
			}
		}
		if ((new EcrfFieldRefCollisionFinder(this.getECRFDao(), this.getECRFFieldDao())).collides(ecrfFieldIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_REF_NOT_UNIQUE, ecrfFieldIn.getRef());
		}
	}

	private void checkEcrfFieldStatusIndex(ECRFField ecrfField, Long probandListEntryId, Long visitId, Long repeatIndex, Long ecrfFieldId, Long index) throws ServiceException {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		if (!ecrfField.isSeries()) {
			if (index != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_INDEX_NOT_NULL,
						CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())));
			}
		} else {
			if (index == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_INDEX_NULL,
						CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())));
			}
			Long maxIndex = this.getECRFFieldValueDao().getMaxIndex(probandListEntryId, visitId, repeatIndex, ecrfFieldId);
			if (maxIndex == null) {
				if (!index.equals(0l)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_INDEX_NOT_ZERO,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())));
				}
			} else {
				if (index < 0l) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_INDEX_LESS_THAN_ZERO,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())));
				} else if (index > (maxIndex + 1l)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_INDEX_GAP,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())), maxIndex + 1l);
				}
			}
		}
	}

	private void checkEcrfFieldValueIndex(ECRFField ecrfField, Long probandListEntryId, Long visitId, Long repeatIndex, Long ecrfFieldId, Long index, boolean allowNullSeriesIndex)
			throws ServiceException {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		if (!ecrfField.isSeries()) {
			if (index != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INDEX_NOT_NULL,
						CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())));
			}
		} else {
			if (index == null) {
				if (!allowNullSeriesIndex) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INDEX_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())));
				}
				return;
			}
			Long maxIndex = this.getECRFFieldValueDao().getMaxIndex(probandListEntryId, visitId, repeatIndex, ecrfFieldId);
			if (maxIndex == null) {
				if (!index.equals(0l)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INDEX_NOT_ZERO,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())));
				}
			} else {
				if (index < 0l) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INDEX_LESS_THAN_ZERO,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())));
				} else if (index > (maxIndex + 1l)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INDEX_GAP,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())), maxIndex + 1l);
				}
			}
		}
	}

	private void checkEcrfFieldValueInput(ECRFFieldValueInVO ecrfFieldValueIn, InputFieldValue originalValue, ECRFStatusEntry ecrfStatusEntry, ECRFField ecrfField)
			throws ServiceException {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		InputField inputField = ecrfField.getField();
		inputFieldDao.lock(inputField, ServiceUtil.getInputFieldValueLockMode(inputField)); // shared, like the up-front lock of the value save
		ServiceUtil.checkInputFieldUnit(inputField, ecrfFieldValueIn.getUnitId(), ecrfFieldValueIn.getTextValue(), ecrfFieldValueIn.getLongValue(), ecrfFieldValueIn.getFloatValue(), originalValue,
				inputFieldDao, this.getInputFieldUnitDao());
		ServiceUtil.checkInputFieldTextValue(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getTextValue(), inputFieldDao, this.getInputFieldSelectionSetValueDao());
		ServiceUtil.checkInputFieldBooleanValue(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getBooleanValue(), inputFieldDao);
		ServiceUtil.checkInputFieldLongValue(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getLongValue(), ecrfFieldValueIn.getUnitId(), inputFieldDao);
		ServiceUtil.checkInputFieldFloatValue(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getFloatValue(), ecrfFieldValueIn.getUnitId(), originalValue, inputFieldDao);
		ServiceUtil.checkInputFieldDateValue(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getDateValue(), inputFieldDao);
		ServiceUtil.checkInputFieldTimeValue(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getTimeValue(), inputFieldDao);
		ServiceUtil.checkInputFieldTimestampValue(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getTimestampValue(), inputFieldDao);
		ServiceUtil.checkInputFieldInkValue(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getInkValues(), inputFieldDao);
		ServiceUtil.checkInputFieldFileValue(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getFileValueId(), ecrfFieldValueIn.getFileValue(), originalValue, inputFieldDao,
				this.getMimeTypeDao());
		ServiceUtil.checkInputFieldSelectionSetValues(inputField, ecrfField.isOptional(), ecrfFieldValueIn.getSelectionValueIds(), inputFieldDao,
				this.getInputFieldSelectionSetValueDao());
		if (ecrfFieldValueIn.getId() == null) {
			if (ecrfFieldValueIn.getReasonForChange() != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_REASON_FOR_CHANGE_NOT_NULL,
						CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
			}
		} else {
			ECRFStatusType statusType;
			if (ecrfField.isAuditTrail() && (statusType = ecrfStatusEntry.getStatus()).isAuditTrail()) {
				if (CommonUtil.isEmptyString(ecrfFieldValueIn.getReasonForChange()) && ecrfField.isReasonForChangeRequired() && statusType.isReasonForChangeRequired()) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_REASON_FOR_CHANGE_EMPTY,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			} else {
				if (ecrfFieldValueIn.getReasonForChange() != null) { // hidden form field yields null.. or not ?
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_REASON_FOR_CHANGE_NOT_NULL,
							CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
				}
			}
		}
		if ((new EcrfFieldValueCollisionFinder(this.getProbandListEntryDao(), this.getECRFFieldValueDao())).collides(ecrfFieldValueIn)) {
			if (ecrfFieldValueIn.getIndex() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_ALREADY_EXISTS,
						CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
			} else {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INDEX_ALREADY_EXISTS,
						CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)), ecrfFieldValueIn.getIndex());
			}
		}
	}

	private void checkEcrfFieldValueInputUnlockedForFieldStatus(ECRFFieldValueInVO ecrfFieldValueIn, ECRFStatusEntry statusEntry, Visit visit, ECRFField ecrfField)
			throws Exception {
		if (statusEntry.getStatus().isValueLockdown()) {
			if (ecrfFieldValueIn.getId() == null && ecrfField.isSeries()
					&& getEcrfSectionUnlockValue(statusEntry.getListEntry().getId(), ecrfField.getEcrf().getId(), visit != null ? visit.getId() : null, statusEntry.getRepeatIndex(),
							ecrfField.getSection(), ecrfFieldValueIn.getIndex())) {
				return;
			} else {
				ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
				for (int i = 0; i < queues.length; i++) {
					ECRFFieldStatusEntry lastStatus = this.getECRFFieldStatusEntryDao().findLastStatus(queues[i], statusEntry.getListEntry().getId(),
							visit != null ? visit.getId() : null, statusEntry.getRepeatIndex(), ecrfField.getId(),
							ecrfFieldValueIn.getIndex());
					if (lastStatus != null && lastStatus.getStatus().isUnlockValue()) {
						return;
					}
				}
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_LOCKED_FOR_ECRF_STATUS,
						L10nUtil.getEcrfStatusTypeName(Locales.USER, statusEntry.getStatus().getNameL10nKey()));
			}
		}
	}

	private void checkEcrfInput(ECRFInVO ecrfIn) throws ServiceException {
		if (ecrfIn.getName() != null && !ecrfIn.getName().trim().equals(ecrfIn.getName())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_ECRF_NAME, ecrfIn.getName());
		}
		if (ecrfIn.getRevision() != null && !ecrfIn.getRevision().trim().equals(ecrfIn.getRevision())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.WHITESPACE_ECRF_REVISION, ecrfIn.getRevision());
		}
		// lock the trial before its locked status and the referenced items are checked; the collision finder below locked it only afterwards:
		Trial trial = CheckIDUtil.checkTrialId(ecrfIn.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		Collection<Long> groupIds = ecrfIn.getGroupIds();
		if (groupIds != null && groupIds.size() > 0) {
			Iterator<Long> it = groupIds.iterator();
			HashSet<Long> dupeCheck = new HashSet<Long>(groupIds.size());
			while (it.hasNext()) {
				Long id = it.next();
				if (id == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_PROBAND_GROUP_ID_IS_NULL);
				}
				ProbandGroup group = CheckIDUtil.checkProbandGroupId(id, this.getProbandGroupDao());
				if (!dupeCheck.add(group.getId())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_DUPLICATE_PROBAND_GROUP, group.getTitle());
				}
				if (!trial.equals(group.getTrial())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_WRONG_PROBAND_GROUP, group.getTitle(),
							CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
				}
			}
		}
		Collection<Long> visitIds = ecrfIn.getVisitIds();
		if (visitIds != null && visitIds.size() > 0) {
			Iterator<Long> it = visitIds.iterator();
			HashSet<Long> dupeCheck = new HashSet<Long>(visitIds.size());
			while (it.hasNext()) {
				Long id = it.next();
				if (id == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VISIT_ID_IS_NULL);
				}
				Visit visit = CheckIDUtil.checkVisitId(id, this.getVisitDao());
				if (!dupeCheck.add(visit.getId())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_DUPLICATE_VISIT, visit.getTitle());
				}
				if (!trial.equals(visit.getTrial())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_WRONG_VISIT, visit.getTitle(),
							CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
				}
			}
		}
		if (ecrfIn.getProbandListStatusId() != null) {
			CheckIDUtil.checkProbandListStatusTypeId(ecrfIn.getProbandListStatusId(), this.getProbandListStatusTypeDao());
		}
		ServiceUtil.checkTrialLocked(trial);
		if ((new EcrfNameRevisionCollisionFinder(this.getTrialDao(), this.getECRFDao())).collides(ecrfIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_NAME_REVISION_NOT_UNIQUE, ecrfIn.getName(), ecrfIn.getRevision());
		}
		if (ecrfIn.getCharge() < 0.0d) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHARGE_NEGATIVE);
		}
	}

	private ECRFStatusEntry checkEcrfStatusEntry(Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex) throws ServiceException {
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		checkEcrfRepeatIndex(ecrf, repeatIndex, true);
		Visit visit = null;
		if (visitId != null) {
			visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		ECRFStatusEntry statusEntry = this.getECRFStatusEntryDao().findByListEntryEcrfVisit(probandListEntryId, ecrfId, visitId, repeatIndex);
		if (statusEntry == null) {
			ProbandListEntryOutVO listEntryVO = this.getProbandListEntryDao().toProbandListEntryOutVO(listEntry);
			ServiceException e = L10nUtil.initServiceException(ServiceExceptionCodes.NO_ECRF_STATUS_ENTRY,
					ECRFDaoImpl.getUniqueEcrfName(this.getECRFDao().toECRFOutVO(ecrf), this.getVisitDao().toVisitOutVO(visit), repeatIndex),
					CommonUtil.trialOutVOToString(listEntryVO.getTrial()), Long.toString(listEntryVO.getProband().getId()));
			e.setLogError(false);
			throw e;
		}
		return statusEntry;
	}

	private void checkInquiryInput(InquiryInVO inquiryIn, boolean checkDeferredConstraints) throws ServiceException {
		if (!JavaScriptCompressor.isEffectivelyEmpty(inquiryIn.getJsValueExpression())
				&& ServiceUtil.isInputFieldType(this.getInputFieldDao().load(inquiryIn.getFieldId()), InputFieldType.FILE)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_JS_VALUE_EXPRESSION_NOT_ALLOWED);
		}
		if (CommonUtil.isEmptyString(inquiryIn.getJsVariableName())) {
			if (!JavaScriptCompressor.isEffectivelyEmpty(inquiryIn.getJsValueExpression())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_JS_VARIABLE_NAME_REQUIRED);
			}
			if (!JavaScriptCompressor.isEffectivelyEmpty(inquiryIn.getJsOutputExpression())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_JS_VARIABLE_NAME_REQUIRED);
			}
		} else {
			if (!JS_VARIABLE_NAME_REGEXP.matcher(inquiryIn.getJsVariableName()).find()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_JS_VARIABLE_NAME_INVALID, inquiryIn.getJsVariableName());
			}
		}
		if (checkDeferredConstraints) {
			checkInquiryInputDeferredConstraints(inquiryIn);
		}
	}

	private void checkInquiryInputDeferredConstraints(InquiryInVO inquiryIn) throws ServiceException {
		if (!CommonUtil.isEmptyString(inquiryIn.getJsVariableName())) {
			if ((new InquiryJsVariableNameCollisionFinder(this.getTrialDao(), this.getInquiryDao())).collides(inquiryIn)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_JS_VARIABLE_NAME_NOT_UNIQUE);
			}
		}
		if ((new InquiryPositionCollisionFinder(this.getTrialDao(), this.getInquiryDao())).collides(inquiryIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_POSITION_NOT_UNIQUE, inquiryIn.getCategory(), inquiryIn.getPosition().toString());
		}
		if ((new InquiryRefCollisionFinder(this.getTrialDao(), this.getInquiryDao())).collides(inquiryIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_REF_NOT_UNIQUE, inquiryIn.getRef());
		}
	}

	private void checkMissingEcrfFieldValues(ProbandListEntry listEntry, ECRF ecrf, Visit visit, Long repeatIndex) throws Exception {
		ECRFProgressVO ecrfProgress = ServiceUtil.populateEcrfProgress(this.getProbandListEntryDao().toProbandListEntryOutVO(listEntry), this.getECRFDao().toECRFOutVO(ecrf),
				this.getVisitDao().toVisitOutVO(visit), repeatIndex,
				false, false, false, false, null, null,
				this.getECRFStatusEntryDao(), this.getSignatureDao(), this.getECRFFieldDao(), this.getECRFFieldValueDao(), this.getECRFFieldStatusEntryDao(),
				this.getVisitScheduleItemDao());
		if (ecrfProgress.getMandatoryFieldCount() > ecrfProgress.getMandatorySavedValueCount()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUES_MISSING, ecrfProgress.getMandatorySavedValueCount(), ecrfProgress.getMandatoryFieldCount());
		}
	}

	private void checkMissingEcrfFieldValuesDeeply(ProbandListEntry listEntry, ECRF ecrf, Visit visit, Long repeatIndex) throws Exception {
		checkMissingEcrfFieldValues(listEntry, ecrf, visit, repeatIndex);
		Integer maxMissingCount = Settings.getIntNullable(SettingCodes.MAX_MISSING_ECRF_FIELD_VALUES, Bundle.SETTINGS, DefaultSettings.MAX_MISSING_ECRF_FIELD_VALUES);
		if (maxMissingCount == null || maxMissingCount > 0) {
			ServiceException firstException = null;
			HashMap<Long, HashMap<Long, String>> errorMessagesMap = new HashMap<Long, HashMap<Long, String>>();
			int missingCount = 0;
			InputFieldDao inputFieldDao = this.getInputFieldDao();
			Iterator<Map> ecrfFieldValuesIt = this.getECRFFieldValueDao()
					.findByListEntryEcrfVisitJsField(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, true, null, null, null).iterator();
			while (ecrfFieldValuesIt.hasNext() && (maxMissingCount == null || missingCount < maxMissingCount)) {
				Map<String, Object> entities = ecrfFieldValuesIt.next();
				ECRFFieldValue ecrfFieldValue = (ECRFFieldValue) entities.get(ServiceUtil.ECRF_FIELD_VALUE_DAO_ECRF_FIELD_VALUE_ALIAS);
				ECRFField ecrfField;
				if (ecrfFieldValue == null) {
					ecrfField = (ECRFField) entities.get(ServiceUtil.ECRF_FIELD_VALUE_DAO_ECRF_FIELD_ALIAS);
					if (!ecrfField.isSeries() && !ecrfField.isOptional()) {
						try {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_MISSING,
									CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(ecrfField.getField())));
						} catch (ServiceException e) {
							missingCount++;
							if (firstException == null) {
								firstException = e;
							}
							if (errorMessagesMap.containsKey(ecrfField.getId())) {
								errorMessagesMap.get(ecrfField.getId()).put(null, e.getMessage());
							} else {
								HashMap<Long, String> indexErrorMap = new HashMap<Long, String>();
								indexErrorMap.put(null, e.getMessage());
								errorMessagesMap.put(ecrfField.getId(), indexErrorMap);
							}
						}
					}
				} else {
					ecrfField = ecrfFieldValue.getEcrfField();
					InputField inputField = ecrfField.getField();
					InputFieldValue value = ecrfFieldValue.getValue();
					try {
						Long unitId = value.getUnit() != null ? value.getUnit().getId() : null;
						ServiceUtil.checkInputFieldUnit(inputField, unitId, value.getStringValue(), value.getLongValue(), value.getFloatValue(), value,
								inputFieldDao, this.getInputFieldUnitDao());
						ServiceUtil.checkInputFieldTextValue(inputField, ecrfField.isOptional(), value.getStringValue(), inputFieldDao,
								this.getInputFieldSelectionSetValueDao());
						ServiceUtil.checkInputFieldBooleanValue(inputField, ecrfField.isOptional(), value.getBooleanValue() == null ? false
								: value
										.getBooleanValue()
										.booleanValue(),
								inputFieldDao);
						ServiceUtil.checkInputFieldLongValue(inputField, ecrfField.isOptional(), value.getLongValue(), unitId, inputFieldDao);
						ServiceUtil.checkInputFieldFloatValue(inputField, ecrfField.isOptional(), value.getFloatValue(), unitId, value, inputFieldDao);
						ServiceUtil.checkInputFieldDateValue(inputField, ecrfField.isOptional(), value.getDateValue(), inputFieldDao);
						ServiceUtil.checkInputFieldTimeValue(inputField, ecrfField.isOptional(), value.getTimeValue(), inputFieldDao);
						ServiceUtil.checkInputFieldTimestampValue(inputField, ecrfField.isOptional(), value.getTimestampValue(), inputFieldDao);
						ServiceUtil.checkInputFieldInkValue(inputField, ecrfField.isOptional(), value.getInkValue(), inputFieldDao);
						ServiceUtil.checkInputFieldFileValue(inputField, ecrfField.isOptional(), value.getFileValue() != null ? value.getFileValue().getId() : null, null,
								value, inputFieldDao, this.getMimeTypeDao());
						ServiceUtil.checkInputFieldSelectionSetValues(inputField, ecrfField.isOptional(),
								ServiceUtil.toInputFieldSelectionSetValueIdCollection(value.getSelectionValues()), inputFieldDao,
								this.getInputFieldSelectionSetValueDao());
					} catch (ServiceException e) {
						missingCount++;
						if (firstException == null) {
							firstException = e;
						}
						if (errorMessagesMap.containsKey(ecrfField.getId())) {
							errorMessagesMap.get(ecrfField.getId()).put(ecrfField.isSeries() ? ecrfFieldValue.getIndex() : null, e.getMessage());
						} else {
							HashMap<Long, String> indexErrorMap = new HashMap<Long, String>();
							indexErrorMap.put(ecrfField.isSeries() ? ecrfFieldValue.getIndex() : null, e.getMessage());
							errorMessagesMap.put(ecrfField.getId(), indexErrorMap);
						}
					}
				}
			}
			if (firstException != null) {
				firstException.setData(errorMessagesMap);
				throw firstException;
			}
		}
	}

	private void checkProbandGroupInput(ProbandGroupInVO probandGroupIn) throws ServiceException {
		// lock the trial before its locked status and the referenced items are checked; the collision finder below locked it only afterwards:
		Trial trial = CheckIDUtil.checkTrialId(probandGroupIn.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		ServiceUtil.checkTrialLocked(trial);
		ServiceUtil.checkProbandGroupToken(probandGroupIn.getToken());
		Randomization.checkProbandGroupInput(trial, probandGroupIn);
		if ((new ProbandGroupTitleCollisionFinder(this.getTrialDao(), this.getProbandGroupDao())).collides(probandGroupIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_GROUP_TITLE_ALREADY_EXISTS);
		}
		if ((new ProbandGroupTokenCollisionFinder(this.getTrialDao(), this.getProbandGroupDao())).collides(probandGroupIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_GROUP_TOKEN_ALREADY_EXISTS);
		}
	}

	private void checkProbandListEntryInput(ProbandListEntryInVO probandListEntryIn, boolean createProband, boolean signup, Timestamp now) throws ServiceException {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(probandListEntryIn.getTrialId(), trialDao, LockMode.PESSIMISTIC_WRITE); // no position collision check for signup
		ServiceUtil.checkTrialLocked(trial);
		ProbandGroup group = null;
		if (probandListEntryIn.getGroupId() != null) {
			group = CheckIDUtil.checkProbandGroupId(probandListEntryIn.getGroupId(), this.getProbandGroupDao());
			if (!trial.equals(group.getTrial())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_WRONG_PROBAND_GROUP, CommonUtil.trialOutVOToString(trialDao.toTrialOutVO(trial)));
			}
		}
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		if (createProband) {
			if (probandListEntryIn.getProbandId() != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_PROBAND_ID_NOT_NULL);
			}
		} else {
			ProbandDao probandDao = this.getProbandDao();
			Proband proband = CheckIDUtil.checkProbandId(probandListEntryIn.getProbandId(), probandDao);
			ServiceUtil.checkProbandLocked(proband);
			if (proband.isPerson() && !trial.getType().isPerson()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_PROBAND_NOT_ANIMAL, proband.getId().toString());
			} else if (!proband.isPerson() && trial.getType().isPerson()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_PROBAND_NOT_PERSON, proband.getId().toString());
			}
			if ((new ProbandListEntryProbandCollisionFinder(trialDao, probandListEntryDao)).collides(probandListEntryIn)) {
				throw L10nUtil
						.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_ALREADY_PARTICIPATING, proband.getId().toString(),
								CommonUtil.trialOutVOToString(trialDao.toTrialOutVO(trial)));
			}
			if (now != null && (new ProbandListEntryStatusCollisionFinder(probandDao, trialDao, probandListEntryDao, now)).collides(probandListEntryIn)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_PROBAND_BLOCKED, proband.getId().toString());
			}
		}
		if (signup) {
			if (probandListEntryIn.getPosition() != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_POSITION_NOT_NULL);
			}
		} else {
			if (probandListEntryIn.getPosition() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_POSITION_REQUIRED);
			}
			if ((new ProbandListEntryPositionCollisionFinder(trialDao, probandListEntryDao)).collides(probandListEntryIn)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_POSITION_NOT_UNIQUE, probandListEntryIn.getPosition().toString());
			}
		}
		if (probandListEntryIn.getRatingMax() != null) {
			if (probandListEntryIn.getRatingMax() <= 0l) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_RATING_MAX_LESS_THAN_OR_EQUAL_ZERO);
			} else if (probandListEntryIn.getRating() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_RATING_REQUIRED);
			} else {
				if (probandListEntryIn.getRating() < 0l) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_RATING_LESS_THAN_ZERO);
				} else if (probandListEntryIn.getRating() > probandListEntryIn.getRatingMax()) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_RATING_GREATER_THAN_RATING_MAX);
				}
			}
		} else if (probandListEntryIn.getRating() != null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_RATING_NOT_NULL);
		}
	}

	private void checkProbandListEntryTagInput(ProbandListEntryTagInVO listTagIn, Trial trial, InputField field, boolean checkDeferredConstraints) throws ServiceException {
		if (!JavaScriptCompressor.isEffectivelyEmpty(listTagIn.getJsValueExpression()) && ServiceUtil.isInputFieldType(field, InputFieldType.FILE)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_FILE_JS_VALUE_EXPRESSION_NOT_ALLOWED);
		}
		if (CommonUtil.isEmptyString(listTagIn.getJsVariableName())) {
			if (!JavaScriptCompressor.isEffectivelyEmpty(listTagIn.getJsValueExpression())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_JS_VARIABLE_NAME_REQUIRED);
			}
			if (!JavaScriptCompressor.isEffectivelyEmpty(listTagIn.getJsOutputExpression())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_JS_VARIABLE_NAME_REQUIRED);
			}
		} else {
			if (!JS_VARIABLE_NAME_REGEXP.matcher(listTagIn.getJsVariableName()).find()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_JS_VARIABLE_NAME_INVALID, listTagIn.getJsVariableName());
			}
		}
		if (listTagIn.getRandomize() && InputFieldUnits.getUnits(field).size() > 0) {
			// the randomization writes a code, not a measured value
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INPUT_FIELD_UNITS_RANDOMIZE);
		}
		if (checkDeferredConstraints) {
			checkProbandListEntryTagInputDeferredConstraints(listTagIn, trial, field);
		}
	}

	private void checkProbandListEntryTagInputDeferredConstraints(ProbandListEntryTagInVO listTagIn, Trial trial, InputField field) throws ServiceException {
		if (!CommonUtil.isEmptyString(listTagIn.getJsVariableName())) {
			if ((new ProbandListEntryTagJsVariableNameCollisionFinder(this.getTrialDao(), this.getProbandListEntryTagDao())).collides(listTagIn)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_JS_VARIABLE_NAME_NOT_UNIQUE);
			}
		}
		if ((new ProbandListEntryTagPositionCollisionFinder(this.getTrialDao(), this.getProbandListEntryTagDao())).collides(listTagIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_POSITION_NOT_UNIQUE, listTagIn.getPosition().toString());
		}
		if ((new ProbandListEntryTagRefCollisionFinder(this.getTrialDao(), this.getProbandListEntryTagDao())).collides(listTagIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_REF_NOT_UNIQUE, listTagIn.getRef());
		}
		// stratification/randomize flags are unique per trial, so they are checked against the final set too:
		Randomization.checkProbandListEntryTagInput(trial, field, listTagIn, this.getTrialDao(), this.getProbandGroupDao(), this.getProbandListEntryDao(),
				this.getStratificationRandomizationListDao(), this.getProbandListEntryTagDao(), this.getInputFieldSelectionSetValueDao(), this.getProbandListEntryTagValueDao(),
				this.getRandomizationListCodeDao());
	}

	private void checkProbandListEntryTagValueInput(ProbandListEntryTagValueInVO probandListEntryTagValueIn, InputFieldValue originalValue, ProbandListEntry listEntry,
			ProbandListEntryTag listEntryTag)
			throws ServiceException {
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		InputField inputField = listEntryTag.getField();
		inputFieldDao.lock(inputField, ServiceUtil.getInputFieldValueLockMode(inputField)); // shared, like the up-front lock of the value save
		ServiceUtil.checkInputFieldUnit(inputField, probandListEntryTagValueIn.getUnitId(), probandListEntryTagValueIn.getTextValue(), probandListEntryTagValueIn.getLongValue(), probandListEntryTagValueIn.getFloatValue(), originalValue,
				inputFieldDao, this.getInputFieldUnitDao());
		ServiceUtil.checkInputFieldTextValue(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getTextValue(), inputFieldDao,
				this.getInputFieldSelectionSetValueDao());
		ServiceUtil.checkInputFieldBooleanValue(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getBooleanValue(), inputFieldDao);
		ServiceUtil.checkInputFieldLongValue(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getLongValue(), probandListEntryTagValueIn.getUnitId(), inputFieldDao);
		ServiceUtil.checkInputFieldFloatValue(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getFloatValue(), probandListEntryTagValueIn.getUnitId(), originalValue, inputFieldDao);
		ServiceUtil.checkInputFieldDateValue(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getDateValue(), inputFieldDao);
		ServiceUtil.checkInputFieldTimeValue(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getTimeValue(), inputFieldDao);
		ServiceUtil.checkInputFieldTimestampValue(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getTimestampValue(), inputFieldDao);
		ServiceUtil.checkInputFieldInkValue(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getInkValues(), inputFieldDao);
		ServiceUtil.checkInputFieldFileValue(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getFileValueId(), probandListEntryTagValueIn.getFileValue(),
				originalValue, inputFieldDao, this.getMimeTypeDao());
		ServiceUtil.checkInputFieldSelectionSetValues(inputField, listEntryTag.isOptional(), probandListEntryTagValueIn.getSelectionValueIds(), inputFieldDao,
				this.getInputFieldSelectionSetValueDao());
		if ((new ProbandListEntryTagValueCollisionFinder(this.getProbandListEntryDao(), this.getProbandListEntryTagValueDao())).collides(probandListEntryTagValueIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_VALUE_ALREADY_EXISTS,
					CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(inputField)));
		}
	}

	private ArrayList<RandomizationListCodeInVO> checkStratificationRandomizationListInput(StratificationRandomizationListInVO randomizationListIn,
			Collection<RandomizationListCodeInVO> codes, boolean checkCollision) throws ServiceException {
		Trial trial = CheckIDUtil.checkTrialId(randomizationListIn.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		ServiceUtil.checkTrialLocked(trial);
		return Randomization.checkStratificationRandomizationListInput(trial, randomizationListIn, codes, checkCollision,
				this.getTrialDao(), this.getProbandGroupDao(), this.getProbandListEntryDao(),
				this.getStratificationRandomizationListDao(), this.getProbandListEntryTagDao(), this.getInputFieldSelectionSetValueDao(), this.getProbandListEntryTagValueDao(),
				this.getRandomizationListCodeDao());
	}

	private void checkTeamMemberInput(TeamMemberInVO teamMemberIn) throws ServiceException {
		Staff staff = CheckIDUtil.checkStaffId(teamMemberIn.getStaffId(), this.getStaffDao());
		if (teamMemberIn.getEcrfEntry()) {
			if (!teamMemberIn.getAccess()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ACCESS_FALSE);
			}
		}
		if (teamMemberIn.getEcrfDesign()) {
			if (!teamMemberIn.getAccess()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ACCESS_FALSE);
			}
		}
		if (teamMemberIn.getUnblind()) {
			if (!teamMemberIn.getAccess()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ACCESS_FALSE);
			}
		}
		if (teamMemberIn.getSetup()) {
			if (!teamMemberIn.getAccess()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ACCESS_FALSE);
			}
		}
		if (teamMemberIn.getSign()) {
			if (!teamMemberIn.getAccess()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ACCESS_FALSE);
			}
			if (!teamMemberIn.getEcrfEntry()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ECRF_FALSE);
			}
			if (!staff.isPerson()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_SIGNEE_NOT_PERSON);
			}
		}
		if (teamMemberIn.getResolve()) {
			if (!teamMemberIn.getAccess()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ACCESS_FALSE);
			}
			if (!teamMemberIn.getEcrfEntry()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ECRF_FALSE);
			}
			if (!staff.isPerson()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_RESOLVER_NOT_PERSON);
			}
		}
		if (teamMemberIn.getVerify()) {
			if (!teamMemberIn.getAccess()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ACCESS_FALSE);
			}
			if (!teamMemberIn.getEcrfEntry()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ECRF_FALSE);
			}
			if (!staff.isPerson()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_VERIFIER_NOT_PERSON);
			}
		}
		(new TeamMemberRoleTagAdapter(this.getTrialDao(), this.getTeamMemberRoleDao())).checkTagValueInput(teamMemberIn);
		if ((new TeamMemberRoleCollisionFinder(this.getTrialDao(), this.getTeamMemberDao())).collides(teamMemberIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.TEAM_MEMBER_ALREADY_MEMBER_WITH_SAME_ROLE, staff.getId().toString());
		}
	}

	private void checkTeamMemberResolve(Trial trial, User user) throws ServiceException {
		Staff identity = user.getIdentity();
		if (identity == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.RESOLVER_NO_ACTIVE_IDENTITY);
		}
		Iterator<TeamMember> it = this.getTeamMemberDao().findByTrialStaffRole(trial.getId(), identity.getId(), null, null, null).iterator();
		while (it.hasNext()) {
			if (it.next().isResolve()) {
				return;
			}
		}
		throw L10nUtil.initServiceException(ServiceExceptionCodes.RESOLVER_NO_RESOLVE_TEAM_MEMBER);
	}

	private void checkTeamMemberSign(Trial trial, User user) throws ServiceException {
		Staff identity = user.getIdentity();
		if (identity == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNEE_NO_ACTIVE_IDENTITY);
		}
		Iterator<TeamMember> it = this.getTeamMemberDao().findByTrialStaffRole(trial.getId(), identity.getId(), null, null, null).iterator();
		while (it.hasNext()) {
			if (it.next().isSign()) {
				return;
			}
		}
		throw L10nUtil.initServiceException(ServiceExceptionCodes.SIGNEE_NO_SIGN_TEAM_MEMBER);
	}

	private void checkTeamMemberVerify(Trial trial, User user) throws ServiceException {
		Staff identity = user.getIdentity();
		if (identity == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.VERIFIER_NO_ACTIVE_IDENTITY);
		}
		Iterator<TeamMember> it = this.getTeamMemberDao().findByTrialStaffRole(trial.getId(), identity.getId(), null, null, null).iterator();
		while (it.hasNext()) {
			if (it.next().isVerify()) {
				return;
			}
		}
		throw L10nUtil.initServiceException(ServiceExceptionCodes.VERIFIER_NO_VERIFY_TEAM_MEMBER);
	}

	/**
	 * The trial input of a user who may not see the randomization list of the trial (and so sends none): the stored list is
	 * kept. Setting another list, its codes, or a randomization mode that would drop or reinterpret the list is refused.
	 */
	private TrialInVO keepRandomizationList(Trial originalTrial, TrialInVO trialIn, RandomizationListCodesVO codes, boolean purgeOldCodes, User user) throws ServiceException {
		boolean listStored = !CommonUtil.isEmptyString(originalTrial.getRandomizationList());
		if (!CommonUtil.isEmptyString(trialIn.getRandomizationList())
				|| (codes != null && codes.getCodes() != null) // also if empty: the error would list the missing codes of the stored list
				|| purgeOldCodes
				|| (listStored && originalTrial.getRandomization() != trialIn.getRandomization())) {
			ServiceUtil.checkTeamMemberUnblind(originalTrial, user);
		}
		if (listStored) {
			trialIn = new TrialInVO(trialIn);
			trialIn.setRandomizationList(originalTrial.getRandomizationList());
		}
		return trialIn;
	}

	private void checkTimelineEventInput(TimelineEventInVO timelineEventIn) throws ServiceException {
		(new TimelineEventTypeTagAdapter(this.getTrialDao(), this.getTimelineEventTypeDao(), this.getTimelineEventDao())).checkTagValueInput(timelineEventIn);
	}

	private void checkTrialInput(TrialInVO trialIn) throws ServiceException {
		CheckIDUtil.checkDepartmentId(trialIn.getDepartmentId(), this.getDepartmentDao());
		CheckIDUtil.checkTrialTypeId(trialIn.getTypeId(), this.getTrialTypeDao());
		CheckIDUtil.checkSponsoringTypeId(trialIn.getSponsoringId(), this.getSponsoringTypeDao());
		CheckIDUtil.checkSurveyStatusTypeId(trialIn.getSurveyStatusId(), this.getSurveyStatusTypeDao());
		if (trialIn.getExclusiveProbands()) {
			if (trialIn.getBlockingPeriod() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_BLOCKING_PERIOD_REQUIRED);
			} else if (VariablePeriod.EXPLICIT.equals(trialIn.getBlockingPeriod())) {
				if (trialIn.getBlockingPeriodDays() == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_BLOCKING_PERIOD_EXPLICIT_DAYS_REQUIRED);
				} else if (trialIn.getBlockingPeriodDays() < 1) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_BLOCKING_PERIOD_EXPLICIT_DAYS_LESS_THAN_ONE);
				}
			}
		}
		if (trialIn.getRecruitmentTarget() != null && trialIn.getRecruitmentTarget() < 1) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_RECRUITMENT_TARGET_LESS_THAN_ONE);
		}
		if (trialIn.getRecruitmentStart() != null && trialIn.getRecruitmentEnd() != null && trialIn.getRecruitmentEnd().compareTo(trialIn.getRecruitmentStart()) <= 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_RECRUITMENT_END_BEFORE_START);
		}
		if (!CommonUtil.isEmptyString(trialIn.getProbandAliasFormat())) {
			try {
				SelectMessageFormat.validate(trialIn.getProbandAliasFormat());
				Format[] argFormats = (new MessageFormat(SelectMessageFormat.sanitize(trialIn.getProbandAliasFormat()))).getFormatsByArgumentIndex();
				if (argFormats.length < PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_ANY_DEPT_GLOBAL_INDEX + 1
						|| argFormats.length > PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_INDEX + 1) {
					throw new IllegalArgumentException();
				}
			} catch (IllegalArgumentException e) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_MALFORMED_PROBAND_ALIAS_PATTERN);
			}
		}
		if ((trialIn.getSignupProbandList() || trialIn.getSignupInquiries()) && CommonUtil.isEmptyString(trialIn.getSignupDescription())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_SIGNUP_DESCRIPTION_EMPTY);
		}
		if (trialIn.getSignupRandomize()) {
			if (!trialIn.getSignupProbandList()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_SIGNUP_PROBAND_LIST_DISABLED);
			}
			if (trialIn.getRandomization() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_SIGNUP_RANDOMIZATION_NOT_DEFINED);
			}
		}
		if (trialIn.getRandomizationLocked() && trialIn.getRandomization() == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_RANDOMIZATION_LOCKED_RANDOMIZATION_NOT_DEFINED);
		}
	}

	private String getNewEcrfRevision(Long trialId, String ecrfName, String revisionFormat) throws Exception {
		try {
			MessageFormat likeFormat = new MessageFormat(CommonUtil.escapeSqlLikeWildcards(revisionFormat));
			likeFormat.setFormatByArgumentIndex(0, null);
			String likePattern = likeFormat.format(
					new Object[] {
							CommonUtil.SQL_LIKE_PERCENT_WILDCARD, // {0}
					},
					new StringBuffer(),
					null).toString();
			long maxRevision = 1l;
			ECRF maxRevisionEcrf = this.getECRFDao().findByMaxRevision(trialId, ecrfName, likePattern);
			if (maxRevisionEcrf != null) {
				maxRevision = parseFormatLongAndIncrement(maxRevisionEcrf.getRevision(), revisionFormat, 0, maxRevision);
			}
			String revision = MessageFormat.format(revisionFormat,
					maxRevision // {0}
			);
			if (this.getECRFDao().findCollidingTrialNameRevision(trialId, ecrfName, revision).size() > 0l) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_NAME_REVISION_NOT_UNIQUE, ecrfName, revision);
			}
			return revision;
		} catch (IllegalArgumentException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_MALFORMED_REVISION_PATTERN);
		}
	}

	private String getNewProbandAlias(Trial trial, User user) throws Exception {
		try {
			SelectMessageFormatResolved resolved = SelectMessageFormat.resolve(trial.getProbandAliasFormat(),
					user.getDepartment().getNameL10nKey());
			String probandAliasFormat = resolved.getFormat();
			String departmentToken = resolved.getArgument();
			boolean person = trial.getType().isPerson();
			Long trialId = trial.getId();
			String siteRegexPattern = buildProbandAliasRegexPattern(probandAliasFormat, departmentToken);
			String anyDeptRegexPattern = buildProbandAliasRegexPattern(probandAliasFormat, null);
			String siteMaxAliasFormat = buildMaxAliasParseFormat(probandAliasFormat, departmentToken);
			String anyDeptMaxAliasFormat = buildMaxAliasParseFormat(probandAliasFormat, null);
			long[] maxAliasAnyDeptGlobal = resolveMaxAliasPair(null, person, anyDeptRegexPattern, anyDeptMaxAliasFormat,
					PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_ANY_DEPT_GLOBAL_INDEX,
					PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_ANY_DEPT_GLOBAL_INDEX);
			long[] maxAliasAnyDept = resolveMaxAliasPair(trialId, person, anyDeptRegexPattern, anyDeptMaxAliasFormat,
					PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_ANY_DEPT_INDEX,
					PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_ANY_DEPT_INDEX);
			long[] maxAliasGlobal = resolveMaxAliasPair(null, person, siteRegexPattern, siteMaxAliasFormat,
					PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_GLOBAL_INDEX,
					PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_GLOBAL_INDEX);
			long[] maxAlias = resolveMaxAliasPair(trialId, person, siteRegexPattern, siteMaxAliasFormat,
					PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_INDEX,
					PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_INDEX);
			String alias = MessageFormat.format(probandAliasFormat,
					departmentToken, // {0}
					null, // {1}
					maxAliasAnyDeptGlobal[0], // {2} trialId=null, any dept
					maxAliasAnyDeptGlobal[1], // {3} trialId=null, any dept
					maxAliasAnyDept[0], // {4} any dept
					maxAliasAnyDept[1], // {5} any dept
					maxAliasGlobal[0], // {6} trialId=null
					maxAliasGlobal[1], // {7} trialId=null
					maxAlias[0], // {8}
					maxAlias[1]); // {9}
			if (this.getProbandDao().getCountByAliasRegex(trialId, person,
					"^" + CommonUtil.escapeRegexLiteral(alias) + "$") > 0l) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_PROBAND_ALIAS_ALREADY_EXISTS, alias);
			}
			return alias;
		} catch (IllegalArgumentException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.TRIAL_MALFORMED_PROBAND_ALIAS_PATTERN);
		}
	}

	private long[] resolveMaxAliasPair(Long trialId, boolean person, String aliasRegexPattern, String maxAliasFormat,
			int index0based, int index1based) throws Exception {
		long maxAlias0based = 0l;
		long maxAlias1based = 1l;
		Proband maxAliasProband = this.getProbandDao().findByMaxAliasRegex(trialId, person, aliasRegexPattern);
		if (maxAliasProband != null) {
			String alias;
			if (maxAliasProband.isPerson()) {
				alias = maxAliasProband.getPersonParticulars().getAlias();
			} else {
				alias = maxAliasProband.getAnimalParticulars().getAlias();
			}
			maxAlias0based = parseFormatLongAndIncrement(alias, maxAliasFormat, index0based, maxAlias0based);
			maxAlias1based = parseFormatLongAndIncrement(alias, maxAliasFormat, index1based, maxAlias1based);
		}
		return new long[] { maxAlias0based, maxAlias1based };
	}

	private static String buildMaxAliasParseFormat(String probandAliasFormat, String departmentToken) {
		MessageFormat maxAliasFormat = new MessageFormat(probandAliasFormat);
		for (int i = PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_ANY_DEPT_GLOBAL_INDEX; i <= PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_INDEX; i++) {
			maxAliasFormat.setFormatByArgumentIndex(i, null);
		}
		Object[] args;
		if (departmentToken != null) {
			args = new Object[] { departmentToken };
		} else {
			args = new Object[0];
		}
		return maxAliasFormat.format(args, new StringBuffer(), null).toString();
	}

	private static final String PROBAND_ALIAS_REGEX_DIGIT_PLACEHOLDER = "\u0001";
	private static final String PROBAND_ALIAS_REGEX_DEPT_PLACEHOLDER = "\u0002";

	private static String buildProbandAliasRegexPattern(String probandAliasFormat, String departmentToken) throws Exception {
		MessageFormat regexFormat = new MessageFormat(probandAliasFormat);
		Format[] argFormats = regexFormat.getFormatsByArgumentIndex();
		for (int i = PROBAND_ALIAS_FORMAT_MAX_ALIAS_0BASED_ANY_DEPT_GLOBAL_INDEX; i <= PROBAND_ALIAS_FORMAT_MAX_ALIAS_1BASED_INDEX; i++) {
			regexFormat.setFormatByArgumentIndex(i, null);
		}
		int numberIndex = argFormats.length - 1;
		boolean wildcardDept = (departmentToken == null);
		Object[] regexArgs = new Object[] {
				wildcardDept ? PROBAND_ALIAS_REGEX_DEPT_PLACEHOLDER : departmentToken, // {0}
				null, // {1}
				null, // {2}
				null, // {3}
				null, // {4}
				null, // {5}
				null, // {6}
				null, // {7}
				null, // {8}
				null // {9}
		};
		regexArgs[numberIndex] = PROBAND_ALIAS_REGEX_DIGIT_PLACEHOLDER;
		String digitRegex = getProbandAliasDigitRegex((java.text.NumberFormat) argFormats[numberIndex]);
		String formatted = regexFormat.format(regexArgs, new StringBuffer(), null).toString();
		String[] parts = formatted.split(PROBAND_ALIAS_REGEX_DIGIT_PLACEHOLDER, -1);
		StringBuilder regex = new StringBuilder("^");
		appendProbandAliasRegexLiteralPart(regex, parts[0], wildcardDept);
		for (int i = 1; i < parts.length; i++) {
			regex.append(digitRegex);
			appendProbandAliasRegexLiteralPart(regex, parts[i], wildcardDept);
		}
		regex.append("$");
		return regex.toString();
	}

	private static void appendProbandAliasRegexLiteralPart(StringBuilder regex, String part, boolean wildcardDept) {
		if (!wildcardDept || part.indexOf(PROBAND_ALIAS_REGEX_DEPT_PLACEHOLDER) < 0) {
			if (part.length() > 0) {
				regex.append(CommonUtil.escapeRegexLiteral(part));
			}
			return;
		}
		String[] deptParts = part.split(PROBAND_ALIAS_REGEX_DEPT_PLACEHOLDER, -1);
		for (int i = 0; i < deptParts.length; i++) {
			if (i > 0) {
				regex.append(".*?");
			}
			if (deptParts[i].length() > 0) {
				regex.append(CommonUtil.escapeRegexLiteral(deptParts[i]));
			}
		}
	}

	private static String getProbandAliasDigitRegex(java.text.NumberFormat numberFormat) {
		if (numberFormat instanceof DecimalFormat) {
			int minDigits = ((DecimalFormat) numberFormat).getMinimumIntegerDigits();
			if (minDigits > 1) {
				return "[0-9]{" + minDigits + "," + minDigits + "}";
			}
		}
		return "[0-9]+";
	}

	private static long parseFormatLongAndIncrement(String input, String format, int index, long defaultValue) {
		MessageFormat messageFormat = new MessageFormat(format);
		Object[] args = messageFormat.parse(input, new ParsePosition(0));
		long result;
		try {
			result = (Long) args[index];
		} catch (Exception e1) {
			try {
				result = Long.parseLong((String) args[index]);
			} catch (Exception e2) {
				return defaultValue;
			}
		}
		result += 1l;
		return result;
	}

	private void checkTrialTagValueInput(TrialTagValueInVO tagValueIn) throws ServiceException {
		(new TrialTagAdapter(this.getTrialDao(), this.getTrialTagDao())).checkTagValueInput(tagValueIn);
	}

	private void checkUnresolvedEcrfFieldStatus(ProbandListEntry listEntry, ECRF ecrf, Visit visit, Long repeatIndex) throws Exception {
		ECRFProgressVO ecrfProgress = ServiceUtil.populateEcrfProgress(
				this.getProbandListEntryDao().toProbandListEntryOutVO(listEntry),
				this.getECRFDao().toECRFOutVO(ecrf),
				this.getVisitDao().toVisitOutVO(visit), repeatIndex,
				false, false, false, false, null, null,
				this.getECRFStatusEntryDao(), this.getSignatureDao(), this.getECRFFieldDao(), this.getECRFFieldValueDao(), this.getECRFFieldStatusEntryDao(),
				this.getVisitScheduleItemDao());
		Iterator<ECRFFieldStatusQueueCountVO> it = ecrfProgress.getEcrfFieldStatusQueueCounts().iterator();
		long unresolved = 0l;
		while (it.hasNext()) {
			unresolved += it.next().getUnresolved();
		}
		if (unresolved > 0l) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.UNRESOLVED_ECRF_FIELD_ISSUES, unresolved);
		}
	}

	private void checkUpdateEcrfFieldInput(ECRFField originalEcrfField, ECRFFieldInVO ecrfFieldIn, boolean checkDeferredConstraints) throws ServiceException {
		Trial trial = CheckIDUtil.checkTrialId(ecrfFieldIn.getTrialId(), this.getTrialDao());
		if (!trial.equals(originalEcrfField.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_TRIAL_CHANGED);
		}
		ServiceUtil.checkTrialLocked(trial);
		// lock the eCRF before the input field, in the same order as the collision finders (addUpdateEcrf holds the eCRF lock already):
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfFieldIn.getEcrfId(), this.getECRFDao());
		if (checkDeferredConstraints) {
			// also the eCRF the field is moved from (its sections and positions change too); both by id:
			ECRF originalEcrf = originalEcrfField.getEcrf();
			if (originalEcrf.getId() < ecrf.getId()) {
				this.getECRFDao().refresh(originalEcrf, LockMode.PESSIMISTIC_WRITE);
			}
			this.getECRFDao().refresh(ecrf, LockMode.PESSIMISTIC_WRITE);
			if (originalEcrf.getId() > ecrf.getId()) {
				this.getECRFDao().refresh(originalEcrf, LockMode.PESSIMISTIC_WRITE);
			}
			this.getECRFFieldDao().refresh(originalEcrfField); // loaded before the locks
		}
		if (!trial.equals(ecrf.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_WRONG_ECRF, CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
		}
		// lock the new and the original input field by id, as the values checked below are saved under the original one's lock:
		InputField field = CheckIDUtil.checkInputFieldId(ecrfFieldIn.getFieldId(), this.getInputFieldDao());
		ServiceUtil.lockInputFields(Arrays.asList(field, originalEcrfField.getField()), this.getInputFieldDao());
		checkEcrfFieldInput(ecrfFieldIn, checkDeferredConstraints); // lock
		boolean sectionChanged = this.getECRFFieldDao().getCount(ecrfFieldIn.getEcrfId(), ecrfFieldIn.getSection(), ecrfFieldIn.getId()) == 0l;
		if (!ecrf.equals(originalEcrfField.getEcrf())
				|| sectionChanged
				|| originalEcrfField.isSeries() != ecrfFieldIn.getSeries()
				|| !field.equals(originalEcrfField.getField())
				|| originalEcrfField.getPosition() != ecrfFieldIn.getPosition()) { // allow changing external_id, ... also for locked ecrfs
			ServiceUtil.checkLockedEcrfs(ecrf, this.getECRFStatusEntryDao(), this.getECRFDao());
		}
		//long valueCount = this.getECRFFieldValueDao().getCount(ecrfFieldIn.getId(), false);
		if (!field.equals(originalEcrfField.getField()) && this.getECRFFieldValueDao().getCount(ecrfFieldIn.getId(), false) > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_INPUT_FIELD_CHANGED,
					this.getECRFFieldDao().toLightECRFFieldOutVO(originalEcrfField).getUniqueName());
		}
		if (originalEcrfField.isSeries() != ecrfFieldIn.getSeries()) {
			if (this.getECRFFieldValueDao().getCount(ecrfFieldIn.getId(), false) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_WITH_VALUES_SERIES_FLAG_CHANGED);
			}
			//long statusEntryCount = this.getECRFFieldStatusEntryDao().getCount(ecrfFieldIn.getId(), false);
			if (this.getECRFFieldStatusEntryDao().getCount(ecrfFieldIn.getId(), false) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_WITH_STATUS_ENTRIES_SERIES_FLAG_CHANGED);
			}
		}
		if (checkDeferredConstraints && sectionChanged) {
			checkSectionIndexes(ecrfFieldIn, ecrf.getEcrfStatusEntries());
		}
	}

	private final void checkSectionIndexes(ECRFFieldInVO ecrfFieldIn, Collection<ECRFStatusEntry> ecrfStatusEntries) throws ServiceException {
		ECRFField firstField = this.getECRFFieldDao().findFirst(ecrfFieldIn.getEcrfId(), ecrfFieldIn.getSection(), ecrfFieldIn.getId());
		HashMap<Long, ArrayList<Long>> indexesToCheck = new HashMap<Long, ArrayList<Long>>();
		Iterator<ECRFStatusEntry> ecrfStatusEntriesIt = ecrfStatusEntries.iterator();
		while (ecrfStatusEntriesIt.hasNext()) {
			ECRFStatusEntry ecrfStatusEntry = ecrfStatusEntriesIt.next();
			if (firstField != null) {
				indexesToCheck.put(firstField.getId(), (ArrayList<Long>) this.getECRFFieldValueDao().getIndexes(ecrfStatusEntry.getListEntry().getId(),
						ecrfStatusEntry.getVisit() != null ? ecrfStatusEntry.getVisit().getId() : null, ecrfStatusEntry.getRepeatIndex(), firstField.getId()));
			}
			checkSectionIndexes(ecrfFieldIn, ecrfStatusEntry, indexesToCheck);
			indexesToCheck.clear();
		}
	}

	private ArrayList<ECRFStatusEntry> checkUpdateEcrfInput(ECRFInVO modifiedEcrf, ECRF originalEcrf) throws ServiceException {
		checkEcrfInput(modifiedEcrf);
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		ArrayList<ECRFStatusEntry> ecrfStatusEntriesToRemove = new ArrayList<ECRFStatusEntry>();
		if (modifiedEcrf.getVisitIds().size() > 0 && originalEcrf.getVisits().size() == 0) {
			ServiceUtil.checkLockedEcrfs(originalEcrf, null, ecrfStatusEntryDao, this.getECRFDao(), this.getVisitDao());
			//delete ecrf status entries of empty ecrfs
			if (ecrfFieldValueDao.getCount(modifiedEcrf.getId(), (Long) null) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VISIT_WITH_VALUES,
						CommonUtil.getEcrfVisitName(modifiedEcrf.getName(), null, null, null));
			} else if (ecrfFieldStatusEntryDao.getCount(modifiedEcrf.getId(), (Long) null) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VISIT_WITH_STATUS_ENTRIES,
						CommonUtil.getEcrfVisitName(modifiedEcrf.getName(), null, null, null));
			} else {
				ecrfStatusEntriesToRemove.addAll(ecrfStatusEntryDao.findByTrialListEntryEcrfVisitValidationStatus(null, null, modifiedEcrf.getId(), null, null, null, null));
			}
		} else {
			Iterator<Visit> it = this.getVisitDao().findByEcrfStatusEntry(modifiedEcrf.getId()).iterator();
			while (it.hasNext()) {
				Visit visit = it.next();
				if (!modifiedEcrf.getVisitIds().contains(visit.getId())) {
					ServiceUtil.checkLockedEcrfs(originalEcrf, visit, ecrfStatusEntryDao, this.getECRFDao(), this.getVisitDao());
					//delete ecrf status entries of empty ecrfs
					if (ecrfFieldValueDao.getCount(modifiedEcrf.getId(), visit.getId()) > 0) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VISIT_WITH_VALUES,
								CommonUtil.getEcrfVisitName(modifiedEcrf.getName(), visit.getToken(), modifiedEcrf.getVisitIds().size(), null));
					} else if (ecrfFieldStatusEntryDao.getCount(modifiedEcrf.getId(), visit.getId()) > 0) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VISIT_WITH_STATUS_ENTRIES,
								CommonUtil.getEcrfVisitName(modifiedEcrf.getName(), visit.getToken(), modifiedEcrf.getVisitIds().size(), null));
					} else {
						ecrfStatusEntriesToRemove
								.addAll(ecrfStatusEntryDao.findByTrialListEntryEcrfVisitValidationStatus(null, null, modifiedEcrf.getId(), visit.getId(), null, null, null));
					}
				}
			}
		}
		if (modifiedEcrf.getRepeatable() != originalEcrf.isRepeatable()
				&& ecrfStatusEntryDao.getCount(null, originalEcrf.getId(), null, null, null, null, null, null) > 0l) {
			// the entries of subjects are numbered or not, this cannot be turned once there are some
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_REPEATABLE_CHANGED, originalEcrf.getName());
		}
		if (!modifiedEcrf.getTrialId().equals(originalEcrf.getTrial().getId())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_TRIAL_CHANGED);
		}
		if (!originalEcrf.getTitle().equals(modifiedEcrf.getTitle())) {
			ServiceUtil.checkLockedEcrfs(originalEcrf, this.getECRFStatusEntryDao(), this.getECRFDao());
		}
		return ecrfStatusEntriesToRemove;
	}

	private void checkUpdateEcrfStatusEntry(ECRFStatusEntry originalStatusEntry, ECRFStatusType statusType, Long version, User user) throws Exception {
		ProbandListEntry listEntry = originalStatusEntry.getListEntry();
		ServiceUtil.checkTrialLocked(listEntry.getTrial());
		if (!listEntry.getTrial().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_NOT_ENABLED_FOR_TRIAL,
					listEntry.getTrial().getName());
		}
		ServiceUtil.checkProbandLocked(listEntry.getProband());
		if (listEntry.getLastStatus() != null && !listEntry.getLastStatus().getStatus().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_PROBAND_LIST_STATUS,
					L10nUtil.getProbandListStatusTypeName(Locales.USER, listEntry.getLastStatus().getStatus().getNameL10nKey()));
		}
		ECRFStatusTypeDao ecrfStatusTypeDao = this.getECRFStatusTypeDao();
		CoreUtil.getNewVersionChecked(originalStatusEntry, version.longValue());
		//visit cannot be changed.
		boolean validState = false;
		Iterator<ECRFStatusType> statesIt = ecrfStatusTypeDao.findTransitions(originalStatusEntry.getStatus().getId()).iterator();
		while (statesIt.hasNext()) {
			if (statusType.equals(statesIt.next())) {
				validState = true;
				break;
			}
		}
		if (!validState) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_NEW_ECRF_STATUS_TYPE, L10nUtil.getEcrfStatusTypeName(Locales.USER, statusType.getNameL10nKey()));
		}
		// entering signed:
		if (hasEcrfStatusAction(statusType, org.phoenixctms.ctsms.enumeration.ECRFStatusAction.SIGN_ECRF)) {
			CoreUtil.getUserContext().checkSigning();
			checkTeamMemberSign(listEntry.getTrial(), user);
			// leaving signed:
		} else if (hasEcrfStatusAction(originalStatusEntry.getStatus(), org.phoenixctms.ctsms.enumeration.ECRFStatusAction.SIGN_ECRF)) {
			checkTeamMemberSign(listEntry.getTrial(), user);
			// entering verified:
		} else if (statusType.isVerified()) {
			checkTeamMemberVerify(listEntry.getTrial(), user);
			// leaving verified:
		} else if (originalStatusEntry.getStatus().isVerified()) {
			checkTeamMemberVerify(listEntry.getTrial(), user);
		}
	}

	private void checkUpdateInquiryInput(Inquiry originalInquiry, InquiryInVO inquiryIn, boolean checkDeferredConstraints) throws ServiceException {
		// lock the trial before the input field, in the same order as the collision finders (the bulk addUpdate methods hold the trial lock already):
		Trial trial = checkDeferredConstraints ? CheckIDUtil.checkTrialId(inquiryIn.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE)
				: CheckIDUtil.checkTrialId(inquiryIn.getTrialId(), this.getTrialDao());
		if (!trial.equals(originalInquiry.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_TRIAL_CHANGED);
		}
		if (checkDeferredConstraints) {
			this.getInquiryDao().refresh(originalInquiry); // loaded before the trial lock
		}
		ServiceUtil.checkTrialLocked(trial);
		// lock the new and the original input field by id, as the values checked below are saved under the original one's lock:
		InputField field = CheckIDUtil.checkInputFieldId(inquiryIn.getFieldId(), this.getInputFieldDao());
		ServiceUtil.lockInputFields(Arrays.asList(field, originalInquiry.getField()), this.getInputFieldDao());
		checkInquiryInput(inquiryIn, checkDeferredConstraints);
		if (!field.equals(originalInquiry.getField()) && this.getInquiryValueDao().getCount(originalInquiry.getId()) > 0) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_INPUT_FIELD_CHANGED);
		}
		checkInquiryVisits(inquiryIn, trial, originalInquiry);
	}

	/**
	 * The stratification randomization lists hold a selection set value of each stratification attribute of the trial.
	 * Without the attribute, the list of a proband is not found any more (randomization, code break). An attribute that
	 * got the flag after the lists were saved is in none of them, and removing it is what makes them found again. The
	 * trial is locked by the callers, as when a list is saved.
	 */
	private void checkStratificationRandomizationListsExist(ProbandListEntryTag probandListEntryTag) throws ServiceException {
		if (probandListEntryTag.isStratification()) {
			Iterator<StratificationRandomizationList> listsIt = this.getStratificationRandomizationListDao().findByTrial(probandListEntryTag.getTrial().getId(), null).iterator();
			while (listsIt.hasNext()) {
				Iterator<InputFieldSelectionSetValue> valuesIt = listsIt.next().getSelectionSetValues().iterator();
				while (valuesIt.hasNext()) {
					if (probandListEntryTag.getField().equals(valuesIt.next().getField())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_STRATIFICATION_RANDOMIZATION_LISTS_EXIST);
					}
				}
			}
		}
	}

	/**
	 * A stratification randomization list holds a selection set value of each stratification attribute the trial had when
	 * it was saved. With a further stratification attribute none of the lists is found any more (randomization, code break).
	 * Trials that stratify without such lists are not concerned. The trial is locked by the callers.
	 */
	private void checkNoStratificationRandomizationLists(Trial trial) throws ServiceException {
		if (this.getStratificationRandomizationListDao().getCount(trial.getId()) > 0l) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_STRATIFICATION_ADDED_RANDOMIZATION_LISTS_EXIST);
		}
	}

	private void checkUpdateProbandListEntryTagInput(ProbandListEntryTag originalProbandListEntryTag, ProbandListEntryTagInVO listTagIn, boolean checkDeferredConstraints)
			throws ServiceException {
		// lock the trial before the input field, in the same order as the collision finders (the bulk addUpdate methods hold the trial lock already):
		Trial trial = checkDeferredConstraints ? CheckIDUtil.checkTrialId(listTagIn.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE)
				: CheckIDUtil.checkTrialId(listTagIn.getTrialId(), this.getTrialDao());
		if (!trial.equals(originalProbandListEntryTag.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_TRIAL_CHANGED);
		}
		if (checkDeferredConstraints) {
			this.getProbandListEntryTagDao().refresh(originalProbandListEntryTag); // loaded before the trial lock
		}
		ServiceUtil.checkTrialLocked(trial);
		// lock the new and the original input field by id, as the values checked below are saved under the original one's lock:
		InputField field = CheckIDUtil.checkInputFieldId(listTagIn.getFieldId(), this.getInputFieldDao());
		ServiceUtil.lockInputFields(Arrays.asList(field, originalProbandListEntryTag.getField()), this.getInputFieldDao());
		checkProbandListEntryTagInput(listTagIn, trial, field, checkDeferredConstraints);
		if (!listTagIn.getStratification() || !field.equals(originalProbandListEntryTag.getField())) {
			checkStratificationRandomizationListsExist(originalProbandListEntryTag);
		}
		if (listTagIn.getStratification() && !originalProbandListEntryTag.isStratification()) {
			checkNoStratificationRandomizationLists(trial);
		}
		if (!field.equals(originalProbandListEntryTag.getField())) {
			if (this.getProbandListEntryTagValueDao().getCount(null, originalProbandListEntryTag.getId()) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_INPUT_FIELD_CHANGED);
			}
			if (!InputFieldType.TIMESTAMP.equals(field.getFieldType())) {
				HashSet<VisitScheduleDateMode> modes = new HashSet<VisitScheduleDateMode>();
				modes.add(VisitScheduleDateMode.TAGS);
				Iterator<VisitScheduleItem> it = this.getVisitScheduleItemDao().findByTagsModes(null, listTagIn.getId(), modes).iterator();
				StringBuilder sb = new StringBuilder();
				boolean used = it.hasNext();
				while (it.hasNext()) {
					if (sb.length() > 0) {
						sb.append(", ");
					}
					sb.append(this.getVisitScheduleItemDao().toVisitScheduleItemOutVO(it.next()).getName());
				}
				if (used) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_INPUT_FIELD_NOT_TIMESTAMP, sb.toString());
				}
				modes.add(VisitScheduleDateMode.TAG_DURATION);
				it = this.getVisitScheduleItemDao().findByTagsModes(listTagIn.getId(), null, modes).iterator();
				sb = new StringBuilder();
				used = it.hasNext();
				while (it.hasNext()) {
					if (sb.length() > 0) {
						sb.append(", ");
					}
					sb.append(this.getVisitScheduleItemDao().toVisitScheduleItemOutVO(it.next()).getName());
				}
				if (used) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_INPUT_FIELD_NOT_TIMESTAMP, sb.toString());
				}
			}
		}
	}

	private ArrayList<RandomizationListCodeInVO> checkUpdateTrialInput(Trial originalTrial, TrialInVO trialIn, Collection<RandomizationListCodeInVO> codes, User user)
			throws ServiceException {
		checkTrialInput(trialIn);
		TrialStatusTypeDao trialStatusTypeDao = this.getTrialStatusTypeDao();
		TrialStatusType state = CheckIDUtil.checkTrialStatusTypeId(trialIn.getStatusId(), trialStatusTypeDao);
		boolean validState = false;
		Iterator<TrialStatusType> statesIt = trialStatusTypeDao.findTransitions(originalTrial.getStatus().getId()).iterator();
		while (statesIt.hasNext()) {
			if (state.equals(statesIt.next())) {
				validState = true;
				break;
			}
		}
		if (!validState) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_NEW_TRIAL_STATUS_TYPE, L10nUtil.getTrialStatusTypeName(Locales.USER, state.getNameL10nKey()));
		}
		// entering signed:
		if (hasTrialStatusAction(state, org.phoenixctms.ctsms.enumeration.TrialStatusAction.SIGN_TRIAL)) {
			// saved in the same status it is not signed again (see execTrialStatusActions)
			if (!state.equals(originalTrial.getStatus())) {
				CoreUtil.getUserContext().checkSigning();
			}
			checkTeamMemberSign(originalTrial, user);
			// leaving signed:
		} else if (hasTrialStatusAction(originalTrial.getStatus(), org.phoenixctms.ctsms.enumeration.TrialStatusAction.SIGN_TRIAL)) {
			checkTeamMemberSign(originalTrial, user);
		}
		return Randomization.checkTrialInput(originalTrial, trialIn, codes, this.getTrialDao(), this.getProbandGroupDao(), this.getProbandListEntryDao(),
				this.getStratificationRandomizationListDao(), this.getProbandListEntryTagDao(), this.getInputFieldSelectionSetValueDao(), this.getProbandListEntryTagValueDao(),
				this.getRandomizationListCodeDao());
	}

	private void checkVisitInput(VisitInVO visitIn) throws ServiceException {
		(new VisitTypeTagAdapter(this.getTrialDao(), this.getVisitTypeDao())).checkTagValueInput(visitIn);
		ServiceUtil.checkVisitToken(visitIn.getToken());
		//restrict when linked to ecrf with locked status?
		if ((new VisitTitleCollisionFinder(this.getTrialDao(), this.getVisitDao())).collides(visitIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_TITLE_ALREADY_EXISTS);
		}
		if ((new VisitTokenCollisionFinder(this.getTrialDao(), this.getVisitDao())).collides(visitIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_TOKEN_ALREADY_EXISTS);
		}
		if (visitIn.getReimbursement() < 0.0d) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_REIMBURSEMENT_NEGATIVE);
		}
	}

	private void checkVisitScheduleItemInput(VisitScheduleItemInVO visitScheduleItemIn) throws ServiceException {
		// lock the trial before its locked status and the referenced items are checked; the collision finder below locked it only afterwards:
		Trial trial = CheckIDUtil.checkTrialId(visitScheduleItemIn.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		ProbandGroup group = null;
		if (visitScheduleItemIn.getGroupId() != null) {
			group = CheckIDUtil.checkProbandGroupId(visitScheduleItemIn.getGroupId(), this.getProbandGroupDao());
			if (!trial.equals(group.getTrial())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_WRONG_PROBAND_GROUP,
						CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
			}
		}
		Visit visit = null;
		if (visitScheduleItemIn.getVisitId() != null) {
			visit = CheckIDUtil.checkVisitId(visitScheduleItemIn.getVisitId(), this.getVisitDao());
			if (!trial.equals(visit.getTrial())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_WRONG_VISIT, CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
			}
		}
		ServiceUtil.checkTrialLocked(trial);
		if ((new VisitScheduleItemCollisionFinder(this.getTrialDao(), this.getVisitScheduleItemDao())).collides(visitScheduleItemIn)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_TOKEN_EXISTS_ALREADY, group == null ? null : group.getToken(), visit == null ? null
					: visit.getToken(), visitScheduleItemIn.getToken());
		}
		ProbandListEntryTag startTag = null;
		ProbandListEntryTag stopTag = null;
		switch (visitScheduleItemIn.getMode()) {
			case STATIC:
				if (visitScheduleItemIn.getStart() == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_START_TIMESTAMP_REQUIRED);
				}
				if (visitScheduleItemIn.getStop() == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_END_TIMESTAMP_REQUIRED);
				}
				if (visitScheduleItemIn.getStop().compareTo(visitScheduleItemIn.getStart()) <= 0) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_END_TIMESTAMP_LESS_THAN_OR_EQUAL_TO_START_TIMESTAMP);
				}
				if (visitScheduleItemIn.getStartTagId() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_START_TAG_NOT_NULL);
				}
				if (visitScheduleItemIn.getStopTagId() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_END_TAG_NOT_NULL);
				}
				if (visitScheduleItemIn.getOffsetSeconds() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_OFFSET_SECONDS_NOT_NULL);
				}
				if (visitScheduleItemIn.getDuration() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_DURATION_NOT_NULL);
				}
				break;
			case TAGS:
				if (visitScheduleItemIn.getStart() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_START_TIMESTAMP_NOT_NULL);
				}
				if (visitScheduleItemIn.getStop() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_END_TIMESTAMP_NOT_NULL);
				}
				if (visitScheduleItemIn.getStartTagId() == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_START_TAG_REQUIRED);
				} else {
					startTag = CheckIDUtil.checkProbandListEntryTagId(visitScheduleItemIn.getStartTagId(), this.getProbandListEntryTagDao());
					if (!InputFieldType.TIMESTAMP.equals(startTag.getField().getFieldType())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_START_TAG_FIELD_NOT_TIMESTAMP);
					}
					if (!trial.equals(startTag.getTrial())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_WRONG_START_TAG,
								CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
					}
				}
				if (visitScheduleItemIn.getStopTagId() == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_STOP_TAG_REQUIRED);
				} else {
					stopTag = CheckIDUtil.checkProbandListEntryTagId(visitScheduleItemIn.getStopTagId(), this.getProbandListEntryTagDao());
					if (!InputFieldType.TIMESTAMP.equals(stopTag.getField().getFieldType())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_END_TAG_FIELD_NOT_TIMESTAMP);
					}
					if (!trial.equals(stopTag.getTrial())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_WRONG_END_TAG,
								CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
					}
				}
				if (startTag.equals(stopTag)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_START_TAG_EQUALS_END_TAG);
				}
				if (visitScheduleItemIn.getDuration() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_DURATION_NOT_NULL);
				}
				break;
			case TAG_DURATION:
				if (visitScheduleItemIn.getStart() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_START_TIMESTAMP_NOT_NULL);
				}
				if (visitScheduleItemIn.getStop() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_END_TIMESTAMP_NOT_NULL);
				}
				if (visitScheduleItemIn.getStartTagId() == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_START_TAG_REQUIRED);
				} else {
					startTag = CheckIDUtil.checkProbandListEntryTagId(visitScheduleItemIn.getStartTagId(), this.getProbandListEntryTagDao());
					if (!InputFieldType.TIMESTAMP.equals(startTag.getField().getFieldType())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_START_TAG_FIELD_NOT_TIMESTAMP);
					}
					if (!trial.equals(startTag.getTrial())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_WRONG_START_TAG,
								CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
					}
				}
				if (visitScheduleItemIn.getStopTagId() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_END_TAG_NOT_NULL);
				}
				if (visitScheduleItemIn.getDuration() == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_DURATION_REQUIRED);
				} else if (visitScheduleItemIn.getDuration() < 1) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_DURATION_LESS_THAN_ONE);
				}
				break;
			case STALE:
				//allow any nonsense.
				break;
			default:
				throw new IllegalArgumentException(
						L10nUtil.getMessage(MessageCodes.UNSUPPORTED_VISIT_SCHEDULE_DATE_MODE, DefaultMessages.UNSUPPORTED_VISIT_SCHEDULE_DATE_MODE,
								visitScheduleItemIn.getMode()));
		}
	}

	private ArrayList<ECRFFieldStatusEntryOutVO> clearEcrfFieldStatusEntries(ProbandListEntry listEntry, Collection<ECRFFieldStatusEntry> statusEntries,
			Timestamp now, User user) throws Exception {
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ArrayList<ECRFFieldStatusEntryOutVO> result = new ArrayList<ECRFFieldStatusEntryOutVO>(statusEntries.size());
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		NotificationDao notificationDao = this.getNotificationDao();
		NotificationRecipientDao notificationRecipientDao = this.getNotificationRecipientDao();
		Iterator<ECRFFieldStatusEntry> ecrfFieldStatusEntriesIt = statusEntries.iterator();
		while (ecrfFieldStatusEntriesIt.hasNext()) {
			ECRFFieldStatusEntry fieldStatus = ecrfFieldStatusEntriesIt.next();
			ServiceUtil.removeFromInverseCollection(fieldStatus.getListEntry().getEcrfFieldStatusEntries(), fieldStatus);
			ServiceUtil.removeFromInverseCollection(fieldStatus.getEcrfField().getEcrfFieldStatusEntries(), fieldStatus);
			result.add(ServiceUtil.removeEcrfFieldStatusEntry(fieldStatus, now, user,
					Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL),
					Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND),
					ecrfFieldStatusEntryDao, journalEntryDao, notificationDao, notificationRecipientDao));
		}
		return result;
	}

	private ArrayList<ECRFFieldValueOutVO> clearEcrfFieldValues(ProbandListEntry listEntry, Collection<ECRFFieldValue> values,
			Timestamp now, User user) throws Exception {
		ProbandListEntryOutVO listEntryVO = this.getProbandListEntryDao().toProbandListEntryOutVO(listEntry);
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		InputFieldValueDao inputFieldValueDao = this.getInputFieldValueDao();
		final ArrayList<ECRFFieldValueOutVO> result = new ArrayList<ECRFFieldValueOutVO>(values.size());
		Iterator<ECRFFieldValue> ecrfFieldValuesIt = values.iterator();
		while (ecrfFieldValuesIt.hasNext()) {
			ECRFFieldValue fieldValue = ecrfFieldValuesIt.next();
			result.add(ecrfFieldValueDao.toECRFFieldValueOutVO(fieldValue));
			ServiceUtil.removeFromInverseCollection(fieldValue.getListEntry().getEcrfValues(), fieldValue);
			ServiceUtil.removeFromInverseCollection(fieldValue.getEcrfField().getFieldValues(), fieldValue);
			ServiceUtil.removeEcrfFieldValue(fieldValue, now, user, false, false, inputFieldValueDao, ecrfFieldValueDao, journalEntryDao);
		}
		ServiceUtil.logSystemMessage(listEntry.getProband(), listEntryVO.getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_VALUES_CLEARED, new Object() {

			public ArrayList<ECRFFieldValueOutVO> getDeletedValues() {
				return result;
			}
		}, null, journalEntryDao);
		ServiceUtil.logSystemMessage(listEntry.getTrial(), listEntryVO.getProband(), now, user, SystemMessageCodes.ECRF_FIELD_VALUES_CLEARED, new Object() {

			public ArrayList<ECRFFieldValueOutVO> getDeletedValues() {
				return result;
			}
		}, null, journalEntryDao);
		return result;
	}

	private ECRFProgressSummaryVO createEcrfProgessSummary(ProbandListEntryOutVO listEntryVO, boolean ecrfDetail, boolean sectionDetail, boolean dueDetail, boolean signatureDetail,
			Date from, Date to)
			throws Exception {
		ECRFDao ecrfDao = this.getECRFDao();
		VisitDao visitDao = this.getVisitDao();
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		//ECRFStatusTypeDao ecrfStatusTypeDao = this.getECRFStatusTypeDao();
		SignatureDao signatureDao = this.getSignatureDao();
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		ECRFProgressSummaryVO result = new ECRFProgressSummaryVO();
		result.setListEntry(listEntryVO);
		result.setEcrfTotalCount(0l);
		result.setEcrfDoneCount(0l);
		result.setEcrfOverdueCount(0l);
		result.setCharge(0.0d);
		if (from == null && to == null) {
			result.setEcrfStatusEntryCount(ecrfStatusEntryDao.getCount(listEntryVO.getId(), null, null, null, null, null, null, null));
		}
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		if (!ecrfDetail && from == null && to == null) {
			ServiceUtil.populateEcrfFieldStatusEntryCount(result.getEcrfFieldStatusQueueCounts(), listEntryVO.getId(), ecrfFieldStatusEntryDao);
		}
		Iterator<ECRF> ecrfIt = ecrfDao.findByTrialGroupVisitActiveSorted(listEntryVO.getTrial().getId(),
				listEntryVO.getGroup() != null ? listEntryVO.getGroup().getId() : null, null, true, true, null).iterator();
		while (ecrfIt.hasNext()) {
			ECRF ecrf = ecrfIt.next();
			ECRFOutVO ecrfVO = ecrfDao.toECRFOutVO(ecrf);
			ArrayList<Visit> visits = new ArrayList<Visit>(ecrf.getVisits());
			if (visits.size() == 0) {
				visits.add(null);
			}
			Iterator<Visit> visitIt = visits.iterator();
			while (visitIt.hasNext()) {
				Visit visit = visitIt.next();
				VisitOutVO visitVO = visitDao.toVisitOutVO(visit);
				// a repeatable eCRF counts with the entries the subject has (none: nothing is expected)
				Iterator<Long> repeatIndexIt = ServiceUtil.getEcrfRepeatIndexes(ecrf, listEntryVO.getId(), visit != null ? visit.getId() : null, null, false, ecrfStatusEntryDao)
						.iterator();
				while (repeatIndexIt.hasNext()) {
					Long repeatIndex = repeatIndexIt.next();
					ECRFProgressVO ecrfProgress;
					if (ecrfDetail) {
						ecrfProgress = ServiceUtil.populateEcrfProgress(listEntryVO, ecrfVO, visitVO, repeatIndex, dueDetail, signatureDetail, sectionDetail, false,
								from, to,
								ecrfStatusEntryDao, signatureDao, ecrfFieldDao, ecrfFieldValueDao, ecrfFieldStatusEntryDao, visitScheduleItemDao);
					} else {
						ecrfProgress = ServiceUtil.createEcrfProgress(listEntryVO, ecrfVO, visitVO, repeatIndex, dueDetail, signatureDetail, from,
								to, ecrfStatusEntryDao, signatureDao, ecrfFieldValueDao, ecrfFieldStatusEntryDao,
								visitScheduleItemDao);
					}
					if (ecrfProgress != null) {
						result.setEcrfTotalCount(result.getEcrfTotalCount() + 1l);
						if (ecrfProgress.getStatusEntry() != null && ecrfProgress.getStatusEntry().getStatus().getDone()) {
							result.setEcrfDoneCount(result.getEcrfDoneCount() + 1l);
						}
						if (ecrfProgress.getOverdue()) {
							result.setEcrfOverdueCount(result.getEcrfOverdueCount() + 1l);
						}
						result.setCharge(CommonUtil.addDecimals(result.getCharge(), ecrfProgress.getCharge()));
						if (ecrfDetail) {
							result.setEcrfFieldStatusQueueCounts(ServiceUtil.addEcrfFieldStatusEntryCounts(result.getEcrfFieldStatusQueueCounts(),
									ecrfProgress.getEcrfFieldStatusQueueCounts()));
						}
						result.getEcrfs().add(ecrfProgress);
					}
				}
			}
		}
		return result;
	}

	private ECRFFieldOutVO deleteEcrfFieldHelper(ECRF ecrf, Long ecrfFieldId, boolean deleteCascade, boolean checkTrialLocked, boolean checkEcrfLocked,
			Timestamp now, User user) throws Exception {
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ECRFField ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldId, ecrfFieldDao);
		Trial trial = ecrfField.getTrial();
		if (checkTrialLocked) {
			ServiceUtil.checkTrialLocked(trial);
		}
		if (ecrf == null) {
			ecrf = ecrfField.getEcrf();
		}
		if (checkEcrfLocked) {
			ServiceUtil.checkLockedEcrfs(ecrf, this.getECRFStatusEntryDao(), this.getECRFDao());
		}
		ECRFFieldOutVO result = ecrfFieldDao.toECRFFieldOutVO(ecrfField);
		InputField field = ecrfField.getField();
		trial.removeEcrfFields(ecrfField);
		ecrf.removeEcrfFields(ecrfField);
		field.removeEcrfFields(ecrfField);
		ServiceUtil.removeEcrfField(ecrfField, deleteCascade, Settings.getBoolean(SettingCodes.REMOVE_ECRF_CHECK_PROBAND_LOCKED, Bundle.SETTINGS,
				DefaultSettings.REMOVE_ECRF_CHECK_PROBAND_LOCKED), now, user, true, true, this.getECRFFieldValueDao(), this.getECRFFieldStatusEntryDao(),
				this.getInputFieldValueDao(),
				journalEntryDao,
				ecrfFieldDao, this.getNotificationDao(), this.getNotificationRecipientDao());
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_DELETED, result, null, journalEntryDao);
		return result;
	}

	private void execEcrfStatusActions(ECRFStatusEntry statusEntry, Long probandListStatusTypeId, Timestamp now, User user) throws Exception {
		ECRFStatusType newState = statusEntry.getStatus();
		ArrayList<ECRFStatusAction> sortedActions = new ArrayList<ECRFStatusAction>(newState.getActions());
		Collections.sort(sortedActions, new EcrfStatusActionComparator());
		Iterator<ECRFStatusAction> sortedActionsIt = sortedActions.iterator();
		ProbandListEntry listEntry = statusEntry.getListEntry();
		ECRF ecrf = statusEntry.getEcrf();
		Visit visit = statusEntry.getVisit();
		Long repeatIndex = statusEntry.getRepeatIndex();
		Integer scheduleValidationLimit = Settings.getIntNullable(SettingCodes.ECRF_FIELD_VALUES_SCHEDULE_VALIDATION_LIMIT, Bundle.SETTINGS,
				DefaultSettings.ECRF_FIELD_VALUES_SCHEDULE_VALIDATION_LIMIT);
		while (sortedActionsIt.hasNext()) {
			ECRFStatusAction ecrfStatusAction = sortedActionsIt.next();
			switch (ecrfStatusAction.getAction()) {
				case CLEAR_VALUES:
					// defer?
					clearEcrfFieldValues(listEntry,
							this.getECRFFieldValueDao().findByListEntryEcrfVisit(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, true, null), now, user);
					break;
				case CLEAR_STATUS_ENTRIES:
					// defer?
					clearEcrfFieldStatusEntries(listEntry,
							this.getECRFFieldStatusEntryDao().findByListEntryEcrfVisit(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, true, null), now,
							user);
					break;
				case CREATE_PROBAND_LIST_STATUS_ENTRY:
					try {
						ServiceUtil.addProbandListStatusEntry(listEntry, null, ProbandListStatusReasonCodes.ECRF_STATUS, new Object[] {
								ECRFDaoImpl.getUniqueEcrfName(this.getECRFDao().toECRFOutVO(ecrf), this.getVisitDao().toVisitOutVO(visit), repeatIndex), // the form: visit, repeat index
								L10nUtil.getEcrfStatusTypeName(Locales.PROBAND_LIST_STATUS_ENTRY_REASON, newState.getNameL10nKey())
						}, now, probandListStatusTypeId, ecrf, newState, now, user,
								this.getProbandDao(),
								this.getProbandListEntryDao(),
								this.getProbandListStatusEntryDao(),
								this.getProbandListStatusTypeDao(),
								this.getTrialDao(),
								this.getVisitScheduleItemDao(),
								this.getMassMailDao(),
								this.getMassMailRecipientDao(),
								this.getJournalEntryDao());
					} catch (ServiceException e) {
						// already end state
					}
					break;
				case SCHEDULE_EXPORT_VALUES:
				case EXPORT_VALUES:
					throw L10nUtil.initServiceException(ServiceExceptionCodes.UNSUPPORTED_ECRF_STATUS_ACTION, ecrfStatusAction.getAction());
				case SCHEDULE_VALIDATE_VALUES:
					statusEntry.setValidationStatus(ECRFValidationStatus.PENDING);
					this.getECRFStatusEntryDao().update(statusEntry);
					break;
				case VALIDATE_VALUES:
					if (scheduleValidationLimit == null
							|| (scheduleValidationLimit > 0 && this.getECRFFieldValueDao().getCountField(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex,
									null) <= scheduleValidationLimit)) {
						addValidationEcrfFieldStatusEntries(statusEntry, true, now, user);
					} else {
						statusEntry.setValidationStatus(ECRFValidationStatus.PENDING);
						this.getECRFStatusEntryDao().update(statusEntry);
					}
					break;
				case NOTIFY_ECRF_STATUS:
					this.getNotificationDao().addNotification(statusEntry, now, null);
					break;
				case CANCEL_NOTIFICATIONS:
					ServiceUtil.cancelNotifications(statusEntry.getNotifications(), this.getNotificationDao(),
							org.phoenixctms.ctsms.enumeration.NotificationType.ECRF_STATUS_UPDATED);
					break;
				case NO_MISSING_VALUES:
					if (scheduleValidationLimit == null
							|| (scheduleValidationLimit > 0 && this.getECRFFieldValueDao().getCountField(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex,
									null) <= scheduleValidationLimit)) {
						checkMissingEcrfFieldValuesDeeply(listEntry, ecrf, visit, repeatIndex);
					} else {
						checkMissingEcrfFieldValues(listEntry, ecrf, visit, repeatIndex);
					}
					break;
				case NO_UNRESOLVED_FIELD_STATUS_ENTRIES:
					checkUnresolvedEcrfFieldStatus(listEntry, ecrf, visit, repeatIndex);
					break;
				case SIGN_ECRF:
					this.getSignatureDao().addEcrfSignature(statusEntry, now);
					break;
				case ADD_MASSMAIL_RECIPIENT:
					ServiceUtil.addEcrfMassMailRecipients(statusEntry, now, user, this.getMassMailDao(), this.getProbandDao(), this.getTrialDao(),
							this.getMassMailRecipientDao(), this.getJournalEntryDao(), this.getECRFDao(), this.getVisitDao());
					break;
				default:
					throw L10nUtil.initServiceException(ServiceExceptionCodes.UNSUPPORTED_ECRF_STATUS_ACTION, ecrfStatusAction.getAction());
			}
		}
	}

	private void execTrialStatusActions(TrialStatusType oldStatus, Trial trial, Date now, User user) throws Exception {
		TrialStatusType newState = trial.getStatus();
		if (oldStatus == null || !oldStatus.equals(newState)) {
			ArrayList<TrialStatusAction> sortedActions = new ArrayList<TrialStatusAction>(newState.getActions());
			Collections.sort(sortedActions, new TrialStatusActionComparator());
			Iterator<TrialStatusAction> sortedActionsIt = sortedActions.iterator();
			while (sortedActionsIt.hasNext()) {
				TrialStatusAction trialStatusAction = sortedActionsIt.next();
				switch (trialStatusAction.getAction()) {
					case EXPORT_PROBAND_LIST:
						throw L10nUtil.initServiceException(ServiceExceptionCodes.UNSUPPORTED_TRIAL_STATUS_ACTION, trialStatusAction.getAction());
					case SIGN_TRIAL:
						this.getSignatureDao().addTrialSignature(trial, CommonUtil.dateToTimestamp(now));
						break;
					case CLEAR_PROBAND_LIST:
						throw L10nUtil.initServiceException(ServiceExceptionCodes.UNSUPPORTED_TRIAL_STATUS_ACTION, trialStatusAction.getAction());
					case NOTIFY_TRIAL_STATUS:
						this.getNotificationDao().addNotification(trial, now, null);
						break;
					case NOTIFY_MISSING_TRIAL_TAG:
						Iterator<TrialTag> requiredTrialTagsIt = this.getTrialTagDao().findByNotifyMissing(true).iterator();
						Collection<TrialTagValue> tagValues = trial.getTagValues();
						HashSet<Long> tagIds = new HashSet<Long>(tagValues.size());
						Iterator<TrialTagValue> tagValuesIt = tagValues.iterator();
						while (tagValuesIt.hasNext()) {
							tagIds.add(tagValuesIt.next().getTag().getId());
						}
						NotificationDao notificationDao = this.getNotificationDao();
						ServiceUtil.cancelNotifications(trial.getNotifications(), notificationDao, org.phoenixctms.ctsms.enumeration.NotificationType.TRIAL_TAG_MISSING);
						while (requiredTrialTagsIt.hasNext()) {
							TrialTag requiredTrialTag = requiredTrialTagsIt.next();
							if (!tagIds.contains(requiredTrialTag.getId())) {
								notificationDao.addNotification(trial, requiredTrialTag, now, null);
							}
						}
						break;
					default:
						throw L10nUtil.initServiceException(ServiceExceptionCodes.UNSUPPORTED_TRIAL_STATUS_ACTION, trialStatusAction.getAction());
				}
			}
		}
	}

	private ECRFFieldValuesOutVO getEcrfFieldValues(ProbandListEntryOutVO listEntryVO, ECRFOutVO ecrfVO, VisitOutVO visitVO, Long repeatIndex, String section, Long index, boolean addSeries,
			boolean jsValues,
			boolean loadAllJsValues,
			String fieldQuery, PSFVO psf) throws Exception {
		ECRFFieldValuesOutVO result = new ECRFFieldValuesOutVO();
		if (listEntryVO != null && ecrfVO != null) {
			ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
			ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
			index = limitEcrfFieldValueIndex(ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex, section, index, listEntryVO.getId());
			Collection<Map> ecrfFieldValues = ecrfFieldValueDao.findByListEntryEcrfVisitSectionIndexJsField(listEntryVO.getId(), ecrfVO.getId(),
					visitVO != null ? visitVO.getId() : null, repeatIndex,
					section, index, true, null, fieldQuery,
					psf);
			HashMap<String, Long> maxSeriesIndexMap = null;
			HashMap<String, Long> fieldMaxPositionMap = null;
			HashMap<String, Long> fieldMinPositionMap = null;
			HashMap<String, Set<ECRFField>> seriesEcrfFieldMap = null;
			if (addSeries && CommonUtil.isEmptyString(fieldQuery)) {
				maxSeriesIndexMap = new HashMap<String, Long>();
				fieldMaxPositionMap = new HashMap<String, Long>();
				fieldMinPositionMap = new HashMap<String, Long>();
				seriesEcrfFieldMap = new HashMap<String, Set<ECRFField>>();
				ServiceUtil.initSeriesEcrfFieldMaps(
						ecrfFieldDao.findByTrialEcrfSectionSeriesJs(null, ecrfVO.getId(), section, true, true, null, null),
						listEntryVO.getId(),
						ecrfVO.getId(),
						visitVO != null ? visitVO.getId() : null, repeatIndex,
						maxSeriesIndexMap,
						fieldMaxPositionMap,
						fieldMinPositionMap,
						seriesEcrfFieldMap,
						ecrfFieldValueDao);
			}
			result.setPageValues(ServiceUtil.getEcrfFieldValues(listEntryVO, visitVO, repeatIndex, ecrfFieldValues, maxSeriesIndexMap, fieldMaxPositionMap,
					fieldMinPositionMap, seriesEcrfFieldMap,
					null,
					ecrfFieldDao,
					ecrfFieldValueDao,
					this.getECRFFieldStatusEntryDao(),
					this.getECRFFieldStatusTypeDao()));
			if (jsValues) {
				if (addSeries && CommonUtil.isEmptyString(fieldQuery)) {
					maxSeriesIndexMap.clear();
					fieldMaxPositionMap.clear();
					fieldMinPositionMap.clear();
					seriesEcrfFieldMap.clear();
					ServiceUtil.initSeriesEcrfFieldMaps(
							(loadAllJsValues ? ecrfFieldDao.findByTrialEcrfSeriesJs(null, ecrfVO.getId(), true, true, true, null)
									: ecrfFieldDao.findByTrialEcrfSectionSeriesJs(null, ecrfVO.getId(), section, true, true, true, null)),
							listEntryVO.getId(),
							ecrfVO.getId(),
							visitVO != null ? visitVO.getId() : null, repeatIndex,
							maxSeriesIndexMap,
							fieldMaxPositionMap,
							fieldMinPositionMap,
							seriesEcrfFieldMap,
							ecrfFieldValueDao);
				}
				if (loadAllJsValues) {
					result.setJsValues(ServiceUtil.getEcrfFieldJsonValues(visitVO != null ? visitVO.getId() : null, repeatIndex,
							ecrfFieldValueDao.findByListEntryEcrfVisitJsField(listEntryVO.getId(), ecrfVO.getId(), visitVO != null ? visitVO.getId() : null, repeatIndex, true, true, null,
									null),
							maxSeriesIndexMap, fieldMaxPositionMap,
							fieldMinPositionMap, seriesEcrfFieldMap,
							false, ecrfFieldValueDao,
							this.getInputFieldSelectionSetValueDao()));
				} else {
					result.setJsValues(ServiceUtil.getEcrfFieldJsonValues(visitVO != null ? visitVO.getId() : null, repeatIndex, ecrfFieldValues,
							maxSeriesIndexMap, fieldMaxPositionMap,
							fieldMinPositionMap, seriesEcrfFieldMap,
							true, ecrfFieldValueDao,
							this.getInputFieldSelectionSetValueDao()));
				}
			}
		}
		return result;
	}

	private boolean getEcrfSectionUnlockValue(Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section, Long index) throws Exception {
		Iterator<ECRFField> ecrfFieldIt = this.getECRFFieldDao().findByTrialEcrfSectionSeriesJs(null, ecrfId, section, false, true, null, null).iterator();
		ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
		while (ecrfFieldIt.hasNext()) {
			ECRFField ecrfField = ecrfFieldIt.next();
			for (int i = 0; i < queues.length; i++) {
				ECRFFieldStatusEntry lastStatus = this.getECRFFieldStatusEntryDao().findLastStatus(queues[i], probandListEntryId, visitId, repeatIndex, ecrfField.getId(), index);
				if (lastStatus != null && lastStatus.getStatus().isUnlockValue()) {
					return true;
				}
			}
		}
		return false;
	}

	private Randomization getRandomization(Trial trial, boolean randomize, Long groupId) throws ServiceException {
		if (randomize) {
			if (trial.getRandomization() != null) {
				Randomization randomization = Randomization.getInstance(trial.getRandomization(), this.getTrialDao(), this.getProbandGroupDao(), this.getProbandListEntryDao(),
						this.getStratificationRandomizationListDao(), this.getProbandListEntryTagDao(), this.getInputFieldSelectionSetValueDao(),
						this.getProbandListEntryTagValueDao(), this.getRandomizationListCodeDao());
				switch (randomization.getType()) {
					case GROUP:
						break;
					case TAG_SELECT:
						break;
					case TAG_TEXT:
						break;
					default:
						throw new IllegalArgumentException(
								L10nUtil.getMessage(MessageCodes.UNSUPPORTED_RANDOMIZATION_MODE, DefaultMessages.UNSUPPORTED_RANDOMIZATION_TYPE, randomization.getType()));
				}
				return randomization;
			} else {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.RANDOMIZATION_NOT_DEFINED_FOR_TRIAL);
			}
		}
		return null;
	}

	private void removeSignatureSubjectSalts(ProbandListEntry probandListEntry) throws Exception {
		SignatureDao signatureDao = this.getSignatureDao();
		Iterator<ECRFStatusEntry> statusEntriesIt = probandListEntry.getEcrfStatusEntries().iterator();
		while (statusEntriesIt.hasNext()) {
			Iterator<Signature> signaturesIt = statusEntriesIt.next().getSignatures().iterator();
			while (signaturesIt.hasNext()) {
				Signature signature = signaturesIt.next();
				if (EcrfSignature.removeSubjectSalt(signature)) {
					signatureDao.update(signature);
				}
			}
		}
	}

	private SignatureVO getVerifiedTrialSignatureVO(Signature signature) throws Exception {
		SignatureVO result = this.getSignatureDao().toSignatureVO(signature);
		StringBuilder comment = new StringBuilder();
		result.setVerificationTimestamp(new Date());
		TrialSignature.verify(signature, comment).toSignatureVO(result);
		result.setVerified(true);
		// the signed fields contain the randomization lists and code values
		if (ServiceUtil.isTeamMemberUnblind(signature.getTrial(), CoreUtil.getUser())) {
			result.setComment(comment.toString());
		}
		result.setDescription(EntitySignature.getDescription(result));
		return result;
	}

	@Override
	protected ECRFOutVO handleAddEcrf(AuthenticationVO auth, ECRFInVO newEcrf) throws Exception {
		checkAddEcrfInput(newEcrf);
		ECRFDao ecrfDao = this.getECRFDao();
		ECRF ecrf = ecrfDao.eCRFInVOToEntity(newEcrf);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(ecrf, now, user);
		ecrf = ecrfDao.create(ecrf);
		ECRFOutVO result = ecrfDao.toECRFOutVO(ecrf);
		ServiceUtil.logSystemMessage(ecrf.getTrial(), result.getTrial(), now, user, SystemMessageCodes.ECRF_CREATED, result, null, this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(newEcrf.getName(), newEcrf.getTitle(), newEcrf.getDescription(), newEcrf.getRevision()));
		return result;
	}

	@Override
	protected ECRFFieldOutVO handleAddEcrfField(AuthenticationVO auth, ECRFFieldInVO newEcrfField) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ECRFFieldOutVO result = addEcrfField(newEcrfField, now, user);
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(newEcrfField.getSection(), newEcrfField.getTitle(), newEcrfField.getComment()));
		return result;
	}

	@Override
	protected Collection<ECRFFieldOutVO> handleAddEcrfFields(AuthenticationVO auth, Long ecrfId, String section, boolean series, boolean optional, boolean auditTrail,
			boolean reasonForChangeRequired, Set<Long> inputFieldIds)
			throws Exception {
		// lock before reading the next position, which the per field checks would lock only afterwards:
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao(), LockMode.PESSIMISTIC_WRITE);
		Long position = this.getECRFFieldDao().findMaxPosition(ecrfId, section);
		if (position == null) {
			position = CommonUtil.LIST_INITIAL_POSITION;
		} else {
			position += 1L;
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ArrayList<ECRFFieldOutVO> result = new ArrayList<ECRFFieldOutVO>();
		if (inputFieldIds != null) {
			Iterator<Long> inputFieldIt = inputFieldIds.iterator();
			while (inputFieldIt.hasNext()) {
				Long inputFieldId = inputFieldIt.next();
				ECRFFieldInVO newEcrfField = new ECRFFieldInVO();
				newEcrfField.setPosition(position);
				newEcrfField.setFieldId(inputFieldId);
				newEcrfField.setSection(section);
				newEcrfField.setRef(CommonUtil.generateShortUUID());
				newEcrfField.setOptional(optional);
				newEcrfField.setAuditTrail(auditTrail);
				newEcrfField.setReasonForChangeRequired(reasonForChangeRequired);
				newEcrfField.setNotify(false);
				newEcrfField.setSeries(series);
				newEcrfField.setEcrfId(ecrf.getId());
				newEcrfField.setTrialId(ecrf.getTrial().getId());
				try {
					result.add(addEcrfField(newEcrfField, now, user));
				} catch (ServiceException e) {
					// ignore; due to existent field....
				}
				position += 1L;
			}
		}
		return result;
	}

	@Override
	protected ECRFFieldStatusEntryOutVO handleAddEcrfFieldStatusEntry(
			AuthenticationVO auth, ECRFFieldStatusQueue queue, ECRFFieldStatusEntryInVO newEcrfFieldStatusEntry) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		return addEcrfFieldStatusEntry(newEcrfFieldStatusEntry, null, queue, now, user,
				Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL),
				Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND),
				false);
	}

	@Override
	protected Collection<InquiryOutVO> handleAddInquiries(
			AuthenticationVO auth, Long trialId, String category, boolean optional, boolean excelValue, boolean excelDate, boolean activeSignup, Set<Long> visitIds, Set<Long> inputFieldIds)
			throws Exception {
		// lock before reading the next position, which the per inquiry checks would lock only afterwards:
		Trial trial = CheckIDUtil.checkTrialId(trialId, this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		Long position = this.getInquiryDao().findMaxPosition(trialId, category);
		if (position == null) {
			position = CommonUtil.LIST_INITIAL_POSITION;
		} else {
			position += 1L;
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ArrayList<InquiryOutVO> result = new ArrayList<InquiryOutVO>();
		if (inputFieldIds != null) {
			Iterator<Long> inputFieldIt = inputFieldIds.iterator();
			while (inputFieldIt.hasNext()) {
				Long inputFieldId = inputFieldIt.next();
				InquiryInVO newInquiry = new InquiryInVO();
				newInquiry.setPosition(position);
				newInquiry.setFieldId(inputFieldId);
				newInquiry.setCategory(category);
				newInquiry.setOptional(optional);
				newInquiry.setExcelValue(excelValue);
				newInquiry.setExcelDate(excelDate);
				newInquiry.setActive(true);
				newInquiry.setActiveSignup(activeSignup);
				newInquiry.setTrialId(trial.getId());
				if (visitIds != null) {
					newInquiry.setVisitIds(new ArrayList<Long>(visitIds));
				}
				try {
					result.add(addInquiry(newInquiry, now, user));
				} catch (ServiceException e) {
					// ignore; due to existent proband....
				}
				position += 1L;
			}
		}
		return result;
	}

	@Override
	protected InquiryOutVO handleAddInquiry(AuthenticationVO auth, InquiryInVO newInquiry)
			throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		InquiryOutVO result = addInquiry(newInquiry, now, user);
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(newInquiry.getCategory(), newInquiry.getTitle(), newInquiry.getComment()));
		return result;
	}

	@Override
	protected ProbandGroupOutVO handleAddProbandGroup(
			AuthenticationVO auth, ProbandGroupInVO newProbandGroup) throws Exception {
		checkProbandGroupInput(newProbandGroup);
		ProbandGroupDao probandGroupDao = this.getProbandGroupDao();
		ProbandGroup probandGroup = probandGroupDao.probandGroupInVOToEntity(newProbandGroup);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(probandGroup, now, user);
		probandGroup = probandGroupDao.create(probandGroup);
		ProbandGroupOutVO result = probandGroupDao.toProbandGroupOutVO(probandGroup);
		ServiceUtil.logSystemMessage(probandGroup.getTrial(), result.getTrial(), now, user, SystemMessageCodes.PROBAND_GROUP_CREATED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected Collection<ProbandListEntryOutVO> handleAddProbandListEntries(
			AuthenticationVO auth, Long trialId, boolean randomize, Long groupId, Long rating, Long ratingMax, Set<Long> probandIds, boolean shuffle, Long limit) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		// lock before reading the next position and the randomization, which the per entry checks would lock only afterwards:
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao, LockMode.PESSIMISTIC_WRITE);
		Long position = this.getProbandListEntryDao().findMaxPosition(trialId);
		if (position == null) {
			position = CommonUtil.LIST_INITIAL_POSITION;
		} else {
			position += 1L;
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ArrayList<ProbandListEntryOutVO> result = new ArrayList<ProbandListEntryOutVO>();
		ShuffleInfoVO shuffleInfo = new ShuffleInfoVO();
		shuffleInfo.setLimit(limit);
		Randomization randomization = getRandomization(trial, randomize, groupId);
		if (probandIds != null) {
			Iterator<Long> probandIt;
			ArrayList<Long> ids = new ArrayList<Long>(probandIds);
			shuffleInfo.setInputIds(ids);
			if (shuffle) {
				long seed = SecureRandom.getInstance(SHUFFLE_SEED_RANDOM_ALGORITHM).nextLong();
				Random random = new Random(seed); // reproducable
				shuffleInfo.setPrngClass(CoreUtil.getPrngClassDescription(random));
				shuffleInfo.setSeed(seed);
				Collections.shuffle(ids, random);
				probandIt = ids.iterator();
			} else {
				probandIt = probandIds.iterator();
			}
			while (probandIt.hasNext() && (limit == null || result.size() < limit)) {
				Long probandId = probandIt.next();
				ProbandListEntryInVO newProbandListEntry = new ProbandListEntryInVO();
				newProbandListEntry.setPosition(position);
				newProbandListEntry.setProbandId(probandId);
				newProbandListEntry.setTrialId(trial.getId());
				newProbandListEntry.setGroupId(groupId);
				newProbandListEntry.setRating(rating);
				newProbandListEntry.setRatingMax(ratingMax);
				try {
					result.add(addProbandListEntry(newProbandListEntry, false, false, randomization, trial, now, user));
					shuffleInfo.getResultIds().add(probandId);
				} catch (ServiceException e) {
					// ignore; due to existent proband....
				}
				position += 1L;
			}
		}
		logSystemMessage(trial, trialDao.toTrialOutVO(trial), now, user, shuffleInfo,
				shuffleInfo != null ? SystemMessageCodes.PROBAND_LIST_ENTRIES_SHUFFLED_AND_CREATED : SystemMessageCodes.PROBAND_LIST_ENTRIES_CREATED);
		return result;
	}

	@Override
	protected ProbandListEntryOutVO handleAddProbandListEntry(
			AuthenticationVO auth, boolean createProband, boolean signup, Boolean randomize, ProbandListEntryInVO newProbandListEntry) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		// lock before reading the randomization, which the entry checks would lock only afterwards:
		Trial trial = CheckIDUtil.checkTrialId(newProbandListEntry.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		Randomization randomization = getRandomization(trial, randomize != null ? randomize : signup && trial.isSignupRandomize(),
				newProbandListEntry.getGroupId());
		return addProbandListEntry(newProbandListEntry, createProband, signup, randomization, trial, now, user);
	}

	@Override
	protected ProbandListEntryTagOutVO handleAddProbandListEntryTag(
			AuthenticationVO auth, ProbandListEntryTagInVO newProbandListEntryTag) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ProbandListEntryTagOutVO result = addProbandListEntryTag(newProbandListEntryTag, now, user);
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(newProbandListEntryTag.getTitle(), newProbandListEntryTag.getComment()));
		return result;
	}

	@Override
	protected Collection<ProbandListEntryTagOutVO> handleAddProbandListEntryTags(
			AuthenticationVO auth, Long trialId, boolean optional, boolean excelValue, boolean excelDate, boolean ecrf, boolean stratification, boolean randomize,
			Set<Long> inputFieldIds)
			throws Exception {
		// lock before reading the next position, which the per attribute checks would lock only afterwards:
		Trial trial = CheckIDUtil.checkTrialId(trialId, this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		Long position = this.getProbandListEntryTagDao().findMaxPosition(trialId);
		if (position == null) {
			position = CommonUtil.LIST_INITIAL_POSITION;
		} else {
			position += 1L;
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ArrayList<ProbandListEntryTagOutVO> result = new ArrayList<ProbandListEntryTagOutVO>();
		if (inputFieldIds != null) {
			Iterator<Long> inputFieldIt = inputFieldIds.iterator();
			while (inputFieldIt.hasNext()) {
				Long inputFieldId = inputFieldIt.next();
				ProbandListEntryTagInVO newProbandListEntryTag = new ProbandListEntryTagInVO();
				newProbandListEntryTag.setPosition(position);
				newProbandListEntryTag.setOptional(optional);
				newProbandListEntryTag.setExcelValue(excelValue);
				newProbandListEntryTag.setExcelDate(excelDate);
				newProbandListEntryTag.setEcrfValue(ecrf);
				newProbandListEntryTag.setStratification(stratification);
				newProbandListEntryTag.setRandomize(randomize);
				newProbandListEntryTag.setFieldId(inputFieldId);
				newProbandListEntryTag.setTrialId(trial.getId());
				try {
					result.add(addProbandListEntryTag(newProbandListEntryTag, now, user));
				} catch (ServiceException e) {
					// ignore; due to existent proband....
				}
				position += 1L;
			}
		}
		return result;
	}

	@Override
	protected ProbandListStatusEntryOutVO handleAddProbandListStatusEntry(
			AuthenticationVO auth, boolean signup, ProbandListStatusEntryInVO newProbandListStatusEntry) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		return ServiceUtil.addProbandListStatusEntry(newProbandListStatusEntry, signup, now, user, true, true,
				this.getProbandDao(), this.getProbandListEntryDao(), this.getProbandListStatusEntryDao(), this.getProbandListStatusTypeDao(),
				this.getTrialDao(), this.getVisitScheduleItemDao(), this.getMassMailDao(), this.getMassMailRecipientDao(),
				this.getJournalEntryDao());
	}

	@Override
	protected StratificationRandomizationListOutVO handleAddStratificationRandomizationList(AuthenticationVO auth,
			StratificationRandomizationListInVO newStratificationRandomizationList, RandomizationListCodesVO newCodes) throws Exception {
		ServiceUtil.checkTeamMemberUnblind(CheckIDUtil.checkTrialId(newStratificationRandomizationList.getTrialId(), this.getTrialDao()), CoreUtil.getUser());
		ArrayList<RandomizationListCodeInVO> codes = checkStratificationRandomizationListInput(newStratificationRandomizationList, newCodes != null ? newCodes.getCodes() : null,
				true);
		StratificationRandomizationListDao stratificationRandomizationListDao = this.getStratificationRandomizationListDao();
		StratificationRandomizationList randomizationList = stratificationRandomizationListDao.stratificationRandomizationListInVOToEntity(newStratificationRandomizationList);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(randomizationList, now, user);
		randomizationList = stratificationRandomizationListDao.create(randomizationList);
		ServiceUtil.createRandomizationListCodes(randomizationList, codes, false, now, user, this.getRandomizationListCodeDao(), this.getRandomizationListCodeValueDao());
		StratificationRandomizationListOutVO result = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(randomizationList);
		ServiceUtil.logSystemMessage(randomizationList.getTrial(), result.getTrial(), now, user, SystemMessageCodes.STRATIFICATION_RANDOMIZATION_LIST_CREATED, result, null,
				this.getJournalEntryDao());
		return result;
	}

	@Override
	protected TeamMemberOutVO handleAddTeamMember(AuthenticationVO auth, TeamMemberInVO newTeamMember)
			throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		return addTeamMember(newTeamMember, now, user);
	}

	@Override
	protected Collection<TeamMemberOutVO> handleAddTeamMembers(
			AuthenticationVO auth, Long trialId, Long roleId, boolean access, boolean ecrfEntry, boolean ecrfDesign,
			boolean sign, boolean resolve, boolean verify, boolean unblind, boolean setup, Set<Long> staffIds) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ArrayList<TeamMemberOutVO> result = new ArrayList<TeamMemberOutVO>();
		if (staffIds != null) {
			Iterator<Long> staffIt = staffIds.iterator();
			while (staffIt.hasNext()) {
				Long staffId = staffIt.next();
				TeamMemberInVO newTeamMember = new TeamMemberInVO();
				newTeamMember.setAccess(access);
				newTeamMember.setNotifyTimelineEvent(false);
				newTeamMember.setNotifyEcrfValidatedStatus(false);
				newTeamMember.setNotifyEcrfReviewStatus(false);
				newTeamMember.setNotifyEcrfVerifiedStatus(false);
				newTeamMember.setNotifyEcrfFieldStatus(false);
				newTeamMember.setNotifyOther(false);
				newTeamMember.setSign(sign);
				newTeamMember.setResolve(resolve);
				newTeamMember.setVerify(verify);
				newTeamMember.setEcrfEntry(ecrfEntry);
				newTeamMember.setEcrfDesign(ecrfDesign);
				newTeamMember.setUnblind(unblind);
				newTeamMember.setSetup(setup);
				newTeamMember.setRoleId(roleId);
				newTeamMember.setStaffId(staffId);
				newTeamMember.setTrialId(trialId);
				try {
					result.add(addTeamMember(newTeamMember, now, user));
				} catch (ServiceException e) {
					// ignore; due to existent participations....
				}
			}
		}
		return result;
	}

	@Override
	protected TimelineEventOutVO handleAddTimelineEvent(
			AuthenticationVO auth, TimelineEventInVO newTimelineEvent, Integer maxInstances, Integer maxParentDepth, Integer maxChildrenDepth) throws Exception {
		checkTimelineEventInput(newTimelineEvent);
		TimelineEventDao timelineEventDao = this.getTimelineEventDao();
		TimelineEvent timelineEvent = timelineEventDao.timelineEventInVOToEntity(newTimelineEvent);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(timelineEvent, now, user);
		timelineEvent.setDismissedTimestamp(now);
		timelineEvent = timelineEventDao.create(timelineEvent);
		notifyTimelineEventReminder(timelineEvent, now);
		TimelineEventOutVO result = timelineEventDao.toTimelineEventOutVO(timelineEvent, maxInstances, maxParentDepth, maxChildrenDepth);
		ServiceUtil.logSystemMessage(timelineEvent.getTrial(), result.getTrial(), now, user, SystemMessageCodes.TIMELINE_EVENT_CREATED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected TrialOutVO handleAddTrial(AuthenticationVO auth, TrialInVO newTrial, RandomizationListCodesVO newCodes) throws Exception {
		ArrayList<RandomizationListCodeInVO> codes = checkAddTrialInput(newTrial, newCodes != null ? newCodes.getCodes() : null);
		TrialDao trialDao = this.getTrialDao();
		Trial trial = trialDao.trialInVOToEntity(newTrial);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(trial, now, user);
		trial = trialDao.create(trial);
		ServiceUtil.createRandomizationListCodes(trial, codes, false, now, user, this.getRandomizationListCodeDao(), this.getRandomizationListCodeValueDao());
		execTrialStatusActions(null, trial, now, user);
		TrialOutVO result = trialDao.toTrialOutVO(trial);
		ServiceUtil.logSystemMessage(trial, result, now, user, SystemMessageCodes.TRIAL_CREATED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected TrialTagValueOutVO handleAddTrialTagValue(
			AuthenticationVO auth, TrialTagValueInVO newTrialTagValue) throws Exception {
		checkTrialTagValueInput(newTrialTagValue);
		TrialTagValueDao tagValueDao = this.getTrialTagValueDao();
		TrialTagValue tagValue = tagValueDao.trialTagValueInVOToEntity(newTrialTagValue);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(tagValue, now, user);
		tagValue = tagValueDao.create(tagValue);
		TrialTagValueOutVO result = tagValueDao.toTrialTagValueOutVO(tagValue);
		ServiceUtil.logSystemMessage(tagValue.getTrial(), result.getTrial(), now, user, SystemMessageCodes.TRIAL_TAG_VALUE_CREATED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected ECRFOutVO handleAddUpdateEcrf(AuthenticationVO auth, ECRFInVO modifiedEcrf, Set<ECRFFieldInVO> modifiedEcrfFields) throws Exception {
		ECRFDao ecrfDao = this.getECRFDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		HashSet<Long> originalEcrfFieldIds;
		ECRFOutVO original;
		ECRF ecrf;
		boolean update;
		if (modifiedEcrf.getId() != null) {
			SignatureDao signatureDao = this.getSignatureDao();
			ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
			NotificationDao notificationDao = this.getNotificationDao();
			NotificationRecipientDao notificationRecipientDao = this.getNotificationRecipientDao();
			// lock the trial before the eCRF, like the eCRF name/revision collision finder and the eCRF field writes (trial changes are refused below):
			CheckIDUtil.checkTrialId(modifiedEcrf.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
			ECRF originalEcrf = CheckIDUtil.checkEcrfId(modifiedEcrf.getId(), ecrfDao, LockMode.PESSIMISTIC_WRITE);
			ArrayList<InputField> lockInputFields = new ArrayList<InputField>();
			Iterator<ECRFField> lockEcrfFieldsIt = originalEcrf.getEcrfFields().iterator();
			while (lockEcrfFieldsIt.hasNext()) {
				lockInputFields.add(lockEcrfFieldsIt.next().getField());
			}
			ArrayList<Long> lockInputFieldIds = new ArrayList<Long>();
			if (modifiedEcrfFields != null) {
				Iterator<ECRFFieldInVO> lockIt = modifiedEcrfFields.iterator();
				while (lockIt.hasNext()) {
					ECRFFieldInVO lockEcrfFieldIn = lockIt.next();
					if (lockEcrfFieldIn != null) {
						lockInputFieldIds.add(lockEcrfFieldIn.getFieldId());
					}
				}
			}
			lockInputFields(lockInputFields, lockInputFieldIds.iterator());
			ArrayList<ECRFStatusEntry> ecrfStatusEntriesToRemove = checkUpdateEcrfInput(modifiedEcrf, originalEcrf);
			original = ecrfDao.toECRFOutVO(originalEcrf);
			Collection<ECRFField> originalEcrfFields = originalEcrf.getEcrfFields();
			originalEcrfFieldIds = new HashSet<Long>(originalEcrfFields.size());
			Iterator<ECRFField> it = originalEcrfFields.iterator();
			while (it.hasNext()) {
				originalEcrfFieldIds.add(it.next().getId());
			}
			ecrfDao.evict(originalEcrf);
			ecrf = ecrfDao.eCRFInVOToEntity(modifiedEcrf);
			Iterator<ECRFStatusEntry> ecrfStatusEntriesIt = ecrfStatusEntriesToRemove.iterator();
			while (ecrfStatusEntriesIt.hasNext()) {
				ECRFStatusEntry ecrfStatusEntry = ecrfStatusEntriesIt.next();
				ProbandListEntry listEntry = ecrfStatusEntry.getListEntry();
				listEntry.removeEcrfStatusEntries(ecrfStatusEntry);
				ecrf.removeEcrfStatusEntries(ecrfStatusEntry);
				ServiceUtil.removeEcrfStatusEntry(ecrfStatusEntry, true,
						signatureDao, ecrfStatusEntryDao, notificationDao, notificationRecipientDao);
			}
			CoreUtil.modifyVersion(originalEcrf, ecrf, now, user);
			ecrfDao.update(ecrf);
			update = true;
		} else {
			checkAddEcrfInput(modifiedEcrf);
			originalEcrfFieldIds = new HashSet<Long>();
			original = null;
			ecrf = ecrfDao.eCRFInVOToEntity(modifiedEcrf);
			CoreUtil.modifyVersion(ecrf, now, user);
			ecrf = ecrfDao.create(ecrf, LockMode.PESSIMISTIC_WRITE); // required here, as load(..,lockMode) will not work with created entities
			ArrayList<Long> lockInputFieldIds = new ArrayList<Long>();
			if (modifiedEcrfFields != null) {
				Iterator<ECRFFieldInVO> lockIt = modifiedEcrfFields.iterator();
				while (lockIt.hasNext()) {
					ECRFFieldInVO lockEcrfFieldIn = lockIt.next();
					if (lockEcrfFieldIn != null) {
						lockInputFieldIds.add(lockEcrfFieldIn.getFieldId());
					}
				}
			}
			lockInputFields(new ArrayList<InputField>(), lockInputFieldIds.iterator());
			update = false;
		}
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Iterator<Long> originalEcrfFieldIdsIt;
		if (modifiedEcrfFields != null && modifiedEcrfFields.size() > 0) {
			HashSet<Long> ecrfFieldIdDupeCheck = new HashSet<Long>(modifiedEcrfFields.size());
			Iterator<ECRFFieldInVO> it = modifiedEcrfFields.iterator();
			ArrayList<ECRFFieldInVO> ecrfFieldIns = new ArrayList<ECRFFieldInVO>(modifiedEcrfFields.size());
			while (it.hasNext()) {
				ECRFFieldInVO modifiedEcrfField = it.next();
				if (modifiedEcrfField != null) {
					if (modifiedEcrfField.getId() != null) {
						if (!update) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_ID_NOT_NULL, modifiedEcrfField.getId().toString());
						}
						if (!ecrfFieldIdDupeCheck.add(modifiedEcrfField.getId())) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_DUPLICATE_ID, modifiedEcrfField.getId().toString());
						}
						originalEcrfFieldIds.remove(modifiedEcrfField.getId());
						ecrfFieldIns.add(modifiedEcrfField);
					} else {
						if (update) {
							ECRF ecrfFieldEcrf = CheckIDUtil.checkEcrfId(modifiedEcrfField.getEcrfId(), ecrfDao);
							if (!ecrf.equals(ecrfFieldEcrf)) {
								throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_FOR_WRONG_ECRF, ecrfDao.toECRFOutVO(ecrfFieldEcrf).getUniqueName());
							}
							ecrfFieldIns.add(modifiedEcrfField);
						} else {
							if (modifiedEcrfField.getEcrfId() != null) {
								throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_ECRF_ID_NOT_NULL, modifiedEcrfField.getEcrfId().toString());
							}
							ECRFFieldInVO newEcrfField = new ECRFFieldInVO(modifiedEcrfField);
							newEcrfField.setEcrfId(ecrf.getId());
							ecrfFieldIns.add(newEcrfField);
						}
					}
				}
			}
			originalEcrfFieldIdsIt = originalEcrfFieldIds.iterator();
			while (originalEcrfFieldIdsIt.hasNext()) {
				deleteEcrfFieldHelper(ecrf, originalEcrfFieldIdsIt.next(), true, false, false, now, user);
			}
			it = ecrfFieldIns.iterator();
			HashMap<String, HashMap<Long, ArrayList<Long>>> indexesToCheck = new HashMap<String, HashMap<Long, ArrayList<Long>>>();
			while (it.hasNext()) {
				ECRFFieldInVO modifiedEcrfField = it.next();
				ECRFField ecrfField;
				ECRFFieldOutVO ecrfFieldVO;
				if (modifiedEcrfField.getId() != null) {
					ECRFField originalEcrfField = CheckIDUtil.checkEcrfFieldId(modifiedEcrfField.getId(), ecrfFieldDao);
					checkUpdateEcrfFieldInput(originalEcrfField, modifiedEcrfField, false); // access original associations before evict
					if (!indexesToCheck.containsKey(modifiedEcrfField.getSection())) {
						boolean sectionChanged = ecrfFieldDao.getCount(modifiedEcrfField.getEcrfId(), modifiedEcrfField.getSection(), modifiedEcrfField.getId()) == 0l;
						if (sectionChanged) {
							indexesToCheck.put(modifiedEcrfField.getSection(), new HashMap<Long, ArrayList<Long>>());
						}
					}
					ECRFFieldOutVO originalEcrfFieldVO = ecrfFieldDao.toECRFFieldOutVO(originalEcrfField);
					ecrfFieldDao.evict(originalEcrfField);
					ecrfField = ecrfFieldDao.eCRFFieldInVOToEntity(modifiedEcrfField);
					CoreUtil.modifyVersion(originalEcrfField, ecrfField, now, user);
					ecrfFieldDao.update(ecrfField);
					ecrfFieldVO = ecrfFieldDao.toECRFFieldOutVO(ecrfField);
					if (ServiceUtil.LOG_ADD_UPDATE_ECRF_NO_DIFF
							|| !ECRFFieldOutVO.equalsExcluding(originalEcrfFieldVO, ecrfFieldVO, CoreUtil.VO_VERSION_EQUALS_EXCLUDES, true, true)) {
						ServiceUtil.logSystemMessage(ecrfField.getTrial(), ecrfFieldVO.getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_UPDATED, ecrfFieldVO,
								originalEcrfFieldVO,
								this.getJournalEntryDao());
					}
				} else {
					checkAddEcrfFieldInput(modifiedEcrfField, false);
					indexesToCheck.put(modifiedEcrfField.getSection(), new HashMap<Long, ArrayList<Long>>());
					ecrfField = ecrfFieldDao.eCRFFieldInVOToEntity(modifiedEcrfField);
					CoreUtil.modifyVersion(ecrfField, now, user);
					ecrfField = ecrfFieldDao.create(ecrfField);
					ecrfFieldVO = ecrfFieldDao.toECRFFieldOutVO(ecrfField);
					ServiceUtil
							.logSystemMessage(ecrfField.getTrial(), ecrfFieldVO.getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_CREATED, ecrfFieldVO, null, journalEntryDao);
					modifiedEcrfField.setId(ecrfField.getId()); //for deferred constraints checks
				}
			}
			it = ecrfFieldIns.iterator();
			while (it.hasNext()) {
				ECRFFieldInVO modifiedEcrfField = it.next();
				checkEcrfFieldInputDeferredConstraints(modifiedEcrfField);
			}
			Iterator<ECRFStatusEntry> ecrfStatusEntriesIt = ecrf.getEcrfStatusEntries().iterator();
			while (ecrfStatusEntriesIt.hasNext()) {
				ECRFStatusEntry ecrfStatusEntry = ecrfStatusEntriesIt.next();
				it = ecrfFieldIns.iterator();
				while (it.hasNext()) {
					ECRFFieldInVO modifiedEcrfField = it.next();
					if (indexesToCheck.containsKey(modifiedEcrfField.getSection())) {
						checkSectionIndexes(modifiedEcrfField, ecrfStatusEntry, indexesToCheck.get(modifiedEcrfField.getSection()));
					}
				}
				Iterator<String> sectionsToCheckIt = indexesToCheck.keySet().iterator();
				while (sectionsToCheckIt.hasNext()) {
					indexesToCheck.get(sectionsToCheckIt.next()).clear();
				}
			}
		} else {
			originalEcrfFieldIdsIt = originalEcrfFieldIds.iterator();
			while (originalEcrfFieldIdsIt.hasNext()) {
				deleteEcrfFieldHelper(ecrf, originalEcrfFieldIdsIt.next(), true, false, false, now, user);
			}
		}
		CoreUtil.getUserContext().voMapClear();
		ECRFOutVO result = ecrfDao.toECRFOutVO(ecrf);
		if (!update || ServiceUtil.LOG_ADD_UPDATE_ECRF_NO_DIFF || !ECRFOutVO.equalsExcluding(original, result, CoreUtil.VO_VERSION_EQUALS_EXCLUDES, true, true)) {
			ServiceUtil.logSystemMessage(ecrf.getTrial(), result.getTrial(), now, user, update ? SystemMessageCodes.ECRF_UPDATED : SystemMessageCodes.ECRF_CREATED, result,
					original,
					journalEntryDao);
		}
		return result;
	}

	/**
	 * Synchronizes the inquiries of a trial with the given set, e.g. from an inquiry setup sheet: inquiries with an id are updated,
	 * the others created, and the trial's inquiries missing in the set are deleted (marked for deferred deletion if there are values).
	 * Position, js variable name and ref collisions are checked when all inquiries are written, so inquiries can swap positions.
	 */
	@Override
	protected Collection<InquiryOutVO> handleAddUpdateInquiries(AuthenticationVO auth, Long trialId, Set<InquiryInVO> modifiedInquiries) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao, LockMode.PESSIMISTIC_WRITE);
		ServiceUtil.checkTrialLocked(trial);
		ArrayList<InputField> lockInputFields = new ArrayList<InputField>();
		Iterator<Inquiry> lockInquiriesIt = trial.getInquiries().iterator();
		while (lockInquiriesIt.hasNext()) {
			lockInputFields.add(lockInquiriesIt.next().getField());
		}
		ArrayList<Long> lockInputFieldIds = new ArrayList<Long>();
		if (modifiedInquiries != null) {
			Iterator<InquiryInVO> lockIt = modifiedInquiries.iterator();
			while (lockIt.hasNext()) {
				InquiryInVO lockInquiryIn = lockIt.next();
				if (lockInquiryIn != null) {
					lockInputFieldIds.add(lockInquiryIn.getFieldId());
				}
			}
		}
		lockInputFields(lockInputFields, lockInputFieldIds.iterator());
		InquiryDao inquiryDao = this.getInquiryDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		LinkedHashSet<Long> inquiryIdsToDelete = new LinkedHashSet<Long>();
		Iterator<Inquiry> originalInquiriesIt = trial.getInquiries().iterator();
		while (originalInquiriesIt.hasNext()) {
			Inquiry originalInquiry = originalInquiriesIt.next();
			if (!originalInquiry.isDeferredDelete()) {
				inquiryIdsToDelete.add(originalInquiry.getId());
			}
		}
		ArrayList<InquiryInVO> inquiryIns = new ArrayList<InquiryInVO>();
		if (modifiedInquiries != null) {
			HashSet<Long> inquiryIdDupeCheck = new HashSet<Long>(modifiedInquiries.size());
			Iterator<InquiryInVO> it = modifiedInquiries.iterator();
			while (it.hasNext()) {
				InquiryInVO modifiedInquiry = it.next();
				if (modifiedInquiry != null) {
					if (!trial.getId().equals(modifiedInquiry.getTrialId())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_FOR_WRONG_TRIAL, CommonUtil.trialOutVOToString(trialDao.toTrialOutVO(trial)));
					}
					modifiedInquiry = new InquiryInVO(modifiedInquiry);
					if (modifiedInquiry.getId() != null) {
						if (!inquiryIdDupeCheck.add(modifiedInquiry.getId())) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_DUPLICATE_ID, modifiedInquiry.getId().toString());
						}
						inquiryIdsToDelete.remove(modifiedInquiry.getId());
						if (CommonUtil.isEmptyString(modifiedInquiry.getRef())) {
							modifiedInquiry.setRef(CheckIDUtil.checkInquiryId(modifiedInquiry.getId(), inquiryDao).getRef());
						}
					} else if (CommonUtil.isEmptyString(modifiedInquiry.getRef())) {
						modifiedInquiry.setRef(CommonUtil.generateShortUUID());
					}
					inquiryIns.add(modifiedInquiry);
				}
			}
		}
		String deferredDeleteReason = L10nUtil.getMessage(MessageCodes.INQUIRY_SETUP_DEFERRED_DELETE_REASON, DefaultMessages.INQUIRY_SETUP_DEFERRED_DELETE_REASON);
		Iterator<Long> inquiryIdsToDeleteIt = inquiryIdsToDelete.iterator();
		while (inquiryIdsToDeleteIt.hasNext()) {
			deleteInquiry(inquiryIdsToDeleteIt.next(), false, false, deferredDeleteReason, now, user);
		}
		ArrayList<InquiryOutVO> result = new ArrayList<InquiryOutVO>(inquiryIns.size());
		Iterator<InquiryInVO> it = inquiryIns.iterator();
		while (it.hasNext()) {
			InquiryInVO modifiedInquiry = it.next();
			Inquiry inquiry;
			InquiryOutVO inquiryVO;
			if (modifiedInquiry.getId() != null) {
				Inquiry originalInquiry = CheckIDUtil.checkInquiryId(modifiedInquiry.getId(), inquiryDao);
				checkUpdateInquiryInput(originalInquiry, modifiedInquiry, false); // access original associations before evict
				InquiryOutVO original = inquiryDao.toInquiryOutVO(originalInquiry);
				inquiryDao.evict(originalInquiry);
				inquiry = inquiryDao.inquiryInVOToEntity(modifiedInquiry);
				CoreUtil.modifyVersion(originalInquiry, inquiry, now, user);
				inquiryDao.update(inquiry);
				inquiryVO = inquiryDao.toInquiryOutVO(inquiry);
				if (!InquiryOutVO.equalsExcluding(original, inquiryVO, CoreUtil.VO_VERSION_EQUALS_EXCLUDES, true, true)) {
					ServiceUtil.logSystemMessage(inquiry.getTrial(), inquiryVO.getTrial(), now, user, SystemMessageCodes.INQUIRY_UPDATED, inquiryVO, original, journalEntryDao);
				}
			} else {
				checkAddInquiryInput(modifiedInquiry, false);
				inquiry = inquiryDao.inquiryInVOToEntity(modifiedInquiry);
				CoreUtil.modifyVersion(inquiry, now, user);
				inquiry = inquiryDao.create(inquiry);
				inquiryVO = inquiryDao.toInquiryOutVO(inquiry);
				ServiceUtil.logSystemMessage(inquiry.getTrial(), inquiryVO.getTrial(), now, user, SystemMessageCodes.INQUIRY_CREATED, inquiryVO, null, journalEntryDao);
				modifiedInquiry.setId(inquiry.getId()); // for deferred constraints checks
			}
			result.add(inquiryVO);
		}
		it = inquiryIns.iterator();
		while (it.hasNext()) {
			checkInquiryInputDeferredConstraints(it.next());
		}
		return result;
	}

	/**
	 * Synchronizes the proband list entry tags of a trial with the given set, e.g. from a proband list tag setup sheet: tags with an id are updated,
	 * the others created, and the trial's tags missing in the set are deleted (with their values).
	 * Position, js variable name, ref and stratification/randomize collisions are checked when all tags are written, so tags can swap positions.
	 */
	@Override
	protected Collection<ProbandListEntryTagOutVO> handleAddUpdateProbandListEntryTags(AuthenticationVO auth, Long trialId,
			Set<ProbandListEntryTagInVO> modifiedProbandListEntryTags) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao, LockMode.PESSIMISTIC_WRITE);
		ServiceUtil.checkTrialLocked(trial);
		ArrayList<InputField> lockInputFields = new ArrayList<InputField>();
		Iterator<ProbandListEntryTag> lockListEntryTagsIt = trial.getListEntryTags().iterator();
		while (lockListEntryTagsIt.hasNext()) {
			lockInputFields.add(lockListEntryTagsIt.next().getField());
		}
		ArrayList<Long> lockInputFieldIds = new ArrayList<Long>();
		if (modifiedProbandListEntryTags != null) {
			Iterator<ProbandListEntryTagInVO> lockIt = modifiedProbandListEntryTags.iterator();
			while (lockIt.hasNext()) {
				ProbandListEntryTagInVO lockListEntryTagIn = lockIt.next();
				if (lockListEntryTagIn != null) {
					lockInputFieldIds.add(lockListEntryTagIn.getFieldId());
				}
			}
		}
		lockInputFields(lockInputFields, lockInputFieldIds.iterator());
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		LinkedHashSet<Long> listEntryTagIdsToDelete = new LinkedHashSet<Long>();
		Iterator<ProbandListEntryTag> originalListEntryTagsIt = trial.getListEntryTags().iterator();
		while (originalListEntryTagsIt.hasNext()) {
			listEntryTagIdsToDelete.add(originalListEntryTagsIt.next().getId());
		}
		ArrayList<ProbandListEntryTagInVO> listEntryTagIns = new ArrayList<ProbandListEntryTagInVO>();
		if (modifiedProbandListEntryTags != null) {
			HashSet<Long> listEntryTagIdDupeCheck = new HashSet<Long>(modifiedProbandListEntryTags.size());
			Iterator<ProbandListEntryTagInVO> it = modifiedProbandListEntryTags.iterator();
			while (it.hasNext()) {
				ProbandListEntryTagInVO modifiedListEntryTag = it.next();
				if (modifiedListEntryTag != null) {
					if (!trial.getId().equals(modifiedListEntryTag.getTrialId())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_FOR_WRONG_TRIAL,
								CommonUtil.trialOutVOToString(trialDao.toTrialOutVO(trial)));
					}
					modifiedListEntryTag = new ProbandListEntryTagInVO(modifiedListEntryTag);
					if (modifiedListEntryTag.getId() != null) {
						if (!listEntryTagIdDupeCheck.add(modifiedListEntryTag.getId())) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_DUPLICATE_ID, modifiedListEntryTag.getId().toString());
						}
						listEntryTagIdsToDelete.remove(modifiedListEntryTag.getId());
						if (CommonUtil.isEmptyString(modifiedListEntryTag.getRef())) {
							modifiedListEntryTag.setRef(CheckIDUtil.checkProbandListEntryTagId(modifiedListEntryTag.getId(), probandListEntryTagDao).getRef());
						}
					} else if (CommonUtil.isEmptyString(modifiedListEntryTag.getRef())) {
						modifiedListEntryTag.setRef(CommonUtil.generateShortUUID());
					}
					listEntryTagIns.add(modifiedListEntryTag);
				}
			}
		}
		Iterator<Long> listEntryTagIdsToDeleteIt = listEntryTagIdsToDelete.iterator();
		while (listEntryTagIdsToDeleteIt.hasNext()) {
			deleteProbandListEntryTag(listEntryTagIdsToDeleteIt.next(), now, user);
		}
		ArrayList<ProbandListEntryTagOutVO> result = new ArrayList<ProbandListEntryTagOutVO>(listEntryTagIns.size());
		Iterator<ProbandListEntryTagInVO> it = listEntryTagIns.iterator();
		while (it.hasNext()) {
			ProbandListEntryTagInVO modifiedListEntryTag = it.next();
			ProbandListEntryTag listEntryTag;
			ProbandListEntryTagOutVO listEntryTagVO;
			if (modifiedListEntryTag.getId() != null) {
				ProbandListEntryTag originalListEntryTag = CheckIDUtil.checkProbandListEntryTagId(modifiedListEntryTag.getId(), probandListEntryTagDao);
				checkUpdateProbandListEntryTagInput(originalListEntryTag, modifiedListEntryTag, false); // access original associations before evict
				ProbandListEntryTagOutVO original = probandListEntryTagDao.toProbandListEntryTagOutVO(originalListEntryTag);
				probandListEntryTagDao.evict(originalListEntryTag);
				listEntryTag = probandListEntryTagDao.probandListEntryTagInVOToEntity(modifiedListEntryTag);
				CoreUtil.modifyVersion(originalListEntryTag, listEntryTag, now, user);
				probandListEntryTagDao.update(listEntryTag);
				listEntryTagVO = probandListEntryTagDao.toProbandListEntryTagOutVO(listEntryTag);
				if (!ProbandListEntryTagOutVO.equalsExcluding(original, listEntryTagVO, CoreUtil.VO_VERSION_EQUALS_EXCLUDES, true, true)) {
					ServiceUtil.logSystemMessage(listEntryTag.getTrial(), listEntryTagVO.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_UPDATED, listEntryTagVO,
							original, journalEntryDao);
				}
			} else {
				checkAddProbandListEntryTagInput(modifiedListEntryTag, false);
				listEntryTag = probandListEntryTagDao.probandListEntryTagInVOToEntity(modifiedListEntryTag);
				CoreUtil.modifyVersion(listEntryTag, now, user);
				listEntryTag = probandListEntryTagDao.create(listEntryTag);
				listEntryTagVO = probandListEntryTagDao.toProbandListEntryTagOutVO(listEntryTag);
				ServiceUtil.logSystemMessage(listEntryTag.getTrial(), listEntryTagVO.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_CREATED, listEntryTagVO, null,
						journalEntryDao);
				modifiedListEntryTag.setId(listEntryTag.getId()); // for deferred constraints checks
			}
			result.add(listEntryTagVO);
		}
		InputFieldDao inputFieldDao = this.getInputFieldDao();
		it = listEntryTagIns.iterator();
		while (it.hasNext()) {
			ProbandListEntryTagInVO modifiedListEntryTag = it.next();
			checkProbandListEntryTagInputDeferredConstraints(modifiedListEntryTag, trial, inputFieldDao.load(modifiedListEntryTag.getFieldId()));
		}
		return result;
	}

	private final void checkSectionIndexes(ECRFFieldInVO ecrfFieldIn, ECRFStatusEntry ecrfStatusEntry, HashMap<Long, ArrayList<Long>> indexesToCheck)
			throws ServiceException {
		ArrayList<Long> valueIndexes = (ArrayList<Long>) this.getECRFFieldValueDao().getIndexes(ecrfStatusEntry.getListEntry().getId(),
				ecrfStatusEntry.getVisit() != null ? ecrfStatusEntry.getVisit().getId() : null, ecrfStatusEntry.getRepeatIndex(), ecrfFieldIn.getId());
		//		ArrayList<Long> statusEntryIndexes = (ArrayList<Long>) this.getECRFFieldStatusEntryDao().getIndexes(ecrfStatusEntry.getListEntry().getId(),
		//				ecrfStatusEntry.getVisit() != null ? ecrfStatusEntry.getVisit().getId() : null, ecrfFieldIn.getId());
		if (ecrfFieldIn.getSeries()) { // now series:
			//			// there must not be a non-series value:
			//			if (valueIndexes.size() == 1 && valueIndexes.get(0) == null) {
			//				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_SECTION_WITH_VALUES, ecrfFieldIn.getSection());
			//			}
			//			// there must not be a non-series status entries:
			//			if (statusEntryIndexes.size() == 1 && statusEntryIndexes.get(0) == null) {
			//				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_SECTION_WITH_STATUS_ENTRIES, ecrfFieldIn.getSection());
			//			}
			ArrayList<Long> first = null;
			try {
				first = indexesToCheck.values().iterator().next();
			} catch (NoSuchElementException e) {
			}
			// all indexes of the section have to be identical:
			if (first != null && !first.equals(valueIndexes)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_SECTION_INDEX_DIFFERS, ecrfFieldIn.getSection());
			}
			//		} else { // now non-series:
			//			// there must not be any series value:
			//			if (valueIndexes.size() > 1 || (valueIndexes.size() == 1 && valueIndexes.get(0) != null)) {
			//				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_SECTION_WITH_VALUES, ecrfFieldIn.getSection());
			//			}
			//			// there must not be any series status entries:
			//			if (statusEntryIndexes.size() > 1 || (statusEntryIndexes.size() == 1 && statusEntryIndexes.get(0) != null)) {
			//				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_SECTION_WITH_STATUS_ENTRIES, ecrfFieldIn.getSection());
			//			}
		}
		indexesToCheck.put(ecrfFieldIn.getId(), valueIndexes);
	}

	@Override
	protected VisitOutVO handleAddVisit(AuthenticationVO auth, VisitInVO newVisit) throws Exception {
		checkVisitInput(newVisit);
		VisitDao visitDao = this.getVisitDao();
		Visit visit = visitDao.visitInVOToEntity(newVisit);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(visit, now, user);
		visit = visitDao.create(visit);
		VisitOutVO result = visitDao.toVisitOutVO(visit);
		ServiceUtil.logSystemMessage(visit.getTrial(), result.getTrial(), now, user, SystemMessageCodes.VISIT_CREATED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected VisitScheduleItemOutVO handleAddVisitScheduleItem(
			AuthenticationVO auth, VisitScheduleItemInVO newVisitScheduleItem) throws Exception {
		checkVisitScheduleItemInput(newVisitScheduleItem);
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		VisitScheduleItem visitScheduleItem = visitScheduleItemDao.visitScheduleItemInVOToEntity(newVisitScheduleItem);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(visitScheduleItem, now, user);
		visitScheduleItem = visitScheduleItemDao.create(visitScheduleItem);
		notifyVisitScheduleItemReminder(visitScheduleItem, null, now);
		VisitScheduleItemOutVO result = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
		ServiceUtil.logSystemMessage(visitScheduleItem.getTrial(), result.getTrial(), now, user, SystemMessageCodes.VISIT_SCHEDULE_ITEM_CREATED, result, null,
				this.getJournalEntryDao());
		return result;
	}

	@Override
	protected InquiryValuesOutVO handleCheckInquiryValues(
			AuthenticationVO auth, Set<InquiryValueInVO> dummyInquiryValues)
			throws Exception {
		UserOutVO userVO = this.getUserDao().toUserOutVO(CoreUtil.getUser());
		Date now = new Date();
		InquiryValuesOutVO result = new InquiryValuesOutVO();
		ServiceException firstException = null;
		HashMap<Long, String> errorMessagesMap = new HashMap<Long, String>();
		Trial trial = null;
		if (dummyInquiryValues != null && dummyInquiryValues.size() > 0) {
			ArrayList<InquiryValueOutVO> inquiryValues = new ArrayList<InquiryValueOutVO>(dummyInquiryValues.size());
			ArrayList<InquiryValueJsonVO> jsInquiryValues = null;
			if (Settings.getBoolean(SettingCodes.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
					DefaultSettings.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
				jsInquiryValues = new ArrayList<InquiryValueJsonVO>(dummyInquiryValues.size());
			}
			InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao = this.getInputFieldSelectionSetValueDao();
			InquiryDao inquiryDao = this.getInquiryDao();
			InputFieldDao inputFieldDao = this.getInputFieldDao();
			Iterator<InquiryValueInVO> inquiryValuesInIt = dummyInquiryValues.iterator();
			while (inquiryValuesInIt.hasNext()) {
				InquiryValueInVO inquiryValueIn = inquiryValuesInIt.next();
				Inquiry inquiry = CheckIDUtil.checkInquiryId(inquiryValueIn.getInquiryId(), inquiryDao);
				Trial nextTrial = inquiry.getTrial();
				if (trial == null) {
					trial = nextTrial;
				} else if (!trial.equals(nextTrial)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_VALUES_FOR_DIFFERENT_TRIALS);
				}
				InputField inputField = inquiry.getField();
				try {
					InputFieldValue originalValue = inquiryValueIn.getId() != null
							? CheckIDUtil.checkInquiryValueOfProbandAndInquiry(inquiryValueIn.getId(), inquiryValueIn.getProbandId(), inquiry.getId(),
									inquiryValueIn.getVisitId(), this.getInquiryValueDao()).getValue()
							: null;
					inquiryValueIn = ServiceUtil.resolveInputFieldUnit(inquiryValueIn, inputField, originalValue);
					ServiceUtil.checkInputFieldUnit(inputField, inquiryValueIn.getUnitId(), inquiryValueIn.getTextValue(), inquiryValueIn.getLongValue(), inquiryValueIn.getFloatValue(), originalValue,
							inputFieldDao, this.getInputFieldUnitDao());
					ServiceUtil.checkInputFieldTextValue(inputField, inquiry.isOptional(), inquiryValueIn.getTextValue(), inputFieldDao, inputFieldSelectionSetValueDao);
					ServiceUtil.checkInputFieldBooleanValue(inputField, inquiry.isOptional(), inquiryValueIn.getBooleanValue(), inputFieldDao);
					ServiceUtil.checkInputFieldLongValue(inputField, inquiry.isOptional(), inquiryValueIn.getLongValue(), inquiryValueIn.getUnitId(), inputFieldDao);
					ServiceUtil.checkInputFieldFloatValue(inputField, inquiry.isOptional(), inquiryValueIn.getFloatValue(), inquiryValueIn.getUnitId(), originalValue, inputFieldDao);
					ServiceUtil.checkInputFieldDateValue(inputField, inquiry.isOptional(), inquiryValueIn.getDateValue(), inputFieldDao);
					ServiceUtil.checkInputFieldTimeValue(inputField, inquiry.isOptional(), inquiryValueIn.getTimeValue(), inputFieldDao);
					ServiceUtil.checkInputFieldTimestampValue(inputField, inquiry.isOptional(), inquiryValueIn.getTimestampValue(), inputFieldDao);
					ServiceUtil.checkInputFieldInkValue(inputField, inquiry.isOptional(), inquiryValueIn.getInkValues(), inputFieldDao);
					ServiceUtil.checkInputFieldFileValue(inputField, inquiry.isOptional(), inquiryValueIn.getFileValueId(), inquiryValueIn.getFileValue(),
							originalValue,
							inputFieldDao,
							this.getMimeTypeDao());
					ServiceUtil.checkInputFieldSelectionSetValues(inputField, inquiry.isOptional(), inquiryValueIn.getSelectionValueIds(), inputFieldDao,
							inputFieldSelectionSetValueDao);
					InquiryOutVO inquiryVO = inquiryDao.toInquiryOutVO(inquiry);
					InquiryValueOutVO inquiryValueVO = new InquiryValueOutVO();
					copyInquiryValueInToOut(inquiryValueVO, inquiryValueIn, inquiryVO, null, userVO, now);
					inquiryValues.add(inquiryValueVO);
					if (jsInquiryValues != null && !CommonUtil.isEmptyString(inquiryVO.getJsVariableName())) {
						InquiryValueJsonVO inquiryValueJsonVO = new InquiryValueJsonVO();
						CommonUtil.copyInquiryValueInToJson(inquiryValueJsonVO, inquiryValueIn, inquiryVO);
						if (inquiryValueJsonVO.getFileValue() == null && inquiryValueIn.getFileValueId() != null) {
							File file = this.getFileDao().load(inquiryValueIn.getFileValueId());
							inquiryValueJsonVO.setFileValue(file != null ? this.getFileDao().toFileJsonVO(file) : null);
						}
						jsInquiryValues.add(inquiryValueJsonVO);
					}
				} catch (ServiceException e) {
					if (firstException == null) {
						firstException = e;
					}
					errorMessagesMap.put(inquiry.getId(), e.getMessage());
				}
			}
			if (firstException != null) {
				firstException.setData(errorMessagesMap);
				throw firstException;
			}
			Collections.sort(inquiryValues, new InquiryValueOutVOComparator());
			result.setPageValues(inquiryValues);
			if (jsInquiryValues != null) {
				result.setJsValues(jsInquiryValues);
			}
		}
		return result;
	}

	/**
	 * Deletes a form of a repeatable eCRF of a subject with its values, eCRF issues and signatures.
	 * Only the last form can be deleted, so the form numbers have no gaps.
	 */
	@Override
	protected ECRFStatusEntryVO handleDeleteEcrfStatusEntry(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusEntryId)
			throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		if (!ecrf.isRepeatable()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_NOT_REPEATABLE, ecrf.getName());
		}
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		// the status entry is read after the locks only: one read before would keep its old status (lockdown) in the session
		ECRFStatusEntry statusEntry = repeatIndex != null
				? checkClearEcrfFieldValues(probandListEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId, false, now, user)
				: null;
		if (statusEntry == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FORM_NOT_FOUND, ecrf.getName(), CommonUtil.getEcrfRepeatNumber(repeatIndex));
		}
		ProbandListEntry listEntry = statusEntry.getListEntry();
		Long maxRepeatIndex = ecrfStatusEntryDao.getMaxRepeatIndex(probandListEntryId, ecrfId, visitId);
		if (!repeatIndex.equals(maxRepeatIndex)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FORM_NOT_LAST, CommonUtil.getEcrfRepeatNumber(repeatIndex),
					CommonUtil.getEcrfRepeatNumber(maxRepeatIndex));
		}
		clearEcrfFieldStatusEntries(listEntry,
				this.getECRFFieldStatusEntryDao().findByListEntryEcrfVisit(probandListEntryId, ecrfId, visitId, repeatIndex, true, null), now, user);
		clearEcrfFieldValues(listEntry,
				this.getECRFFieldValueDao().findByListEntryEcrfVisit(probandListEntryId, ecrfId, visitId, repeatIndex, true, null), now, user);
		ECRFStatusEntryVO result = ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry);
		ServiceUtil.removeFromInverseCollection(listEntry.getEcrfStatusEntries(), statusEntry);
		ServiceUtil.removeFromInverseCollection(ecrf.getEcrfStatusEntries(), statusEntry);
		ServiceUtil.removeEcrfStatusEntry(statusEntry, true, this.getSignatureDao(), ecrfStatusEntryDao, this.getNotificationDao(), this.getNotificationRecipientDao());
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.ECRF_STATUS_ENTRY_DELETED, result, null,
				journalEntryDao);
		ServiceUtil.logSystemMessage(listEntry.getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.ECRF_STATUS_ENTRY_DELETED, result, null,
				journalEntryDao);
		return result;
	}

	@Override
	protected Collection<ECRFFieldValueOutVO> handleClearEcrfFieldValues(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusEntryId)
			throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ProbandListEntry listEntry = checkClearEcrfFieldValues(probandListEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId, true, now, user).getListEntry();
		clearEcrfFieldStatusEntries(listEntry,
				this.getECRFFieldStatusEntryDao().findByListEntryEcrfVisit(probandListEntryId, ecrfId, visitId, repeatIndex, true, null), now, user);
		return clearEcrfFieldValues(listEntry,
				this.getECRFFieldValueDao().findByListEntryEcrfVisit(probandListEntryId, ecrfId, visitId, repeatIndex, true, null), now, user);
	}

	@Override
	protected Collection<ECRFFieldValueOutVO> handleClearEcrfFieldValues(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusEntryId, String section)
			throws Exception {
		return clearEcrfFieldValues(probandListEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId, section, null);
	}

	@Override
	protected Collection<ECRFFieldValueOutVO> handleClearEcrfFieldValues(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusEntryId, String section, Long index)
			throws Exception {
		return clearEcrfFieldValues(probandListEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId, section, index);
	}

	private Collection<ECRFFieldValueOutVO> clearEcrfFieldValues(Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusEntryId, String section, Long index)
			throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ProbandListEntry listEntry = checkClearEcrfFieldValues(probandListEntryId, ecrfId, visitId, repeatIndex, ecrfStatusEntryId, true, now, user).getListEntry();
		if (index != null) {
			checkClearEcrfFieldValuesIndex(probandListEntryId, ecrfId, visitId, repeatIndex, section, index);
		}
		Collection<ECRFFieldStatusEntry> statusEntries = this.getECRFFieldStatusEntryDao().findByListEntryEcrfVisitSection(probandListEntryId, ecrfId, visitId, repeatIndex, section, true,
				null);
		Collection<ECRFFieldValue> values = this.getECRFFieldValueDao().findByListEntryEcrfVisitSection(probandListEntryId, ecrfId, visitId, repeatIndex, section, true, null);
		if (index != null) {
			// issues can also be raised on the blank index after the last one; once that last one is gone, no page shows them any more:
			statusEntries = filterFieldStatusByIndex(statusEntries, index,
					index.equals(this.getECRFFieldValueDao().getMaxIndex(probandListEntryId, ecrfId, visitId, repeatIndex, section)));
			values = filterFieldValuesByIndex(values, index);
		}
		clearEcrfFieldStatusEntries(listEntry, statusEntries, now, user);
		return clearEcrfFieldValues(listEntry, values, now, user);
	}

	private void checkClearEcrfFieldValuesIndex(Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section, Long index) throws ServiceException {
		Long maxIndex = this.getECRFFieldValueDao().getMaxIndex(probandListEntryId, ecrfId, visitId, repeatIndex, section); // null for a non-series section
		if (maxIndex == null || index < 0l || index > maxIndex) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_SECTION_INDEX_NOT_FOUND, section, index.toString());
		} else if (CommonUtil.ECRF_FIELD_VALUES_CLEAR_LAST_INDEX_ONLY && index < maxIndex) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_SECTION_INDEX_NOT_LAST, section, maxIndex.toString());
		}
	}

	private static Collection<ECRFFieldStatusEntry> filterFieldStatusByIndex(Collection<ECRFFieldStatusEntry> statusEntries, Long index, boolean andAbove) {
		ArrayList<ECRFFieldStatusEntry> result = new ArrayList<ECRFFieldStatusEntry>();
		Iterator<ECRFFieldStatusEntry> it = statusEntries.iterator();
		while (it.hasNext()) {
			ECRFFieldStatusEntry statusEntry = it.next();
			if (index.equals(statusEntry.getIndex()) || (andAbove && statusEntry.getIndex() != null && statusEntry.getIndex() > index)) {
				result.add(statusEntry);
			}
		}
		return result;
	}

	private static Collection<ECRFFieldValue> filterFieldValuesByIndex(Collection<ECRFFieldValue> values, Long index) {
		ArrayList<ECRFFieldValue> result = new ArrayList<ECRFFieldValue>();
		Iterator<ECRFFieldValue> it = values.iterator();
		while (it.hasNext()) {
			ECRFFieldValue value = it.next();
			if (index.equals(value.getIndex())) {
				result.add(value);
			}
		}
		return result;
	}

	@Override
	protected ECRFOutVO handleCloneEcrf(AuthenticationVO auth, Long ecrfId, Long trialId) throws Exception {
		ECRFDao ecrfDao = this.getECRFDao();
		ECRF originalEcrf = CheckIDUtil.checkEcrfId(ecrfId, ecrfDao);
		ECRFOutVO originalEcrfVO = ecrfDao.toECRFOutVO(originalEcrf);
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao, LockMode.PESSIMISTIC_WRITE);
		ServiceUtil.checkTrialLocked(trial);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ECRF newEcrf = ECRF.Factory.newInstance();
		newEcrf.setActive(originalEcrf.isActive());
		newEcrf.setDescription(originalEcrf.getDescription());
		newEcrf.setDisabled(originalEcrf.isDisabled());
		newEcrf.setEnableBrowserFieldCalculation(originalEcrf.isEnableBrowserFieldCalculation());
		newEcrf.setRepeatable(originalEcrf.isRepeatable());
		newEcrf.setCharge(originalEcrf.getCharge());
		newEcrf.setName(originalEcrf.getName());
		newEcrf.setExternalId(originalEcrf.getExternalId());
		newEcrf.setProbandListStatus(originalEcrf.getProbandListStatus());
		newEcrf.setRevision(
				getNewEcrfRevision(trialId, newEcrf.getName(),
						Settings.getString(SettingCodes.ECRF_COPY_REVISION_PATTERN, Bundle.SETTINGS, DefaultSettings.ECRF_COPY_REVISION_PATTERN)));
		newEcrf.setTitle(originalEcrf.getTitle());
		newEcrf.setTrial(trial);
		trial.addEcrfs(newEcrf);
		CoreUtil.modifyVersion(newEcrf, now, user);
		newEcrf = ecrfDao.create(newEcrf);
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Iterator<ECRFField> originalEcrfFieldsIt = originalEcrf.getEcrfFields().iterator();
		while (originalEcrfFieldsIt.hasNext()) {
			ECRFField originalEcrfField = originalEcrfFieldsIt.next();
			ECRFFieldOutVO originalEcrfFieldVO = ecrfFieldDao.toECRFFieldOutVO(originalEcrfField);
			ECRFField newEcrfField = ECRFField.Factory.newInstance();
			newEcrfField.setAuditTrail(originalEcrfField.isAuditTrail());
			newEcrfField.setCommentL10nKey(originalEcrfField.getCommentL10nKey());
			newEcrfField.setTitleL10nKey(originalEcrfField.getTitleL10nKey());
			newEcrfField.setDeferredDelete(originalEcrfField.isDeferredDelete());
			newEcrfField.setDeferredDeleteReason(originalEcrfField.getDeferredDeleteReason());
			newEcrfField.setDisabled(originalEcrfField.isDisabled());
			newEcrfField.setJsOutputExpression(originalEcrfField.getJsOutputExpression());
			newEcrfField.setJsValueExpression(originalEcrfField.getJsValueExpression());
			newEcrfField.setJsVariableName(originalEcrfField.getJsVariableName());
			newEcrfField.setOptional(originalEcrfField.isOptional());
			newEcrfField.setPosition(originalEcrfField.getPosition());
			newEcrfField.setReasonForChangeRequired(originalEcrfField.isReasonForChangeRequired());
			newEcrfField.setNotify(originalEcrfField.isNotify());
			newEcrfField.setSection(originalEcrfField.getSection());
			newEcrfField.setSeries(originalEcrfField.isSeries());
			newEcrfField.setRef(originalEcrfField.getRef());
			newEcrfField.setExternalId(originalEcrfField.getExternalId());
			newEcrfField.setEcrf(newEcrf);
			newEcrf.addEcrfFields(newEcrfField);
			InputField field = originalEcrfField.getField();
			newEcrfField.setField(field);
			field.addEcrfFields(newEcrfField);
			newEcrfField.setTrial(trial);
			trial.addEcrfFields(newEcrfField);
			CoreUtil.modifyVersion(newEcrfField, now, user);
			newEcrfField = ecrfFieldDao.create(newEcrfField);
			ECRFFieldOutVO newEcrfFieldVO = ecrfFieldDao.toECRFFieldOutVO(newEcrfField);
			ServiceUtil.logSystemMessage(newEcrfField.getTrial(), newEcrfFieldVO.getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_CLONED, newEcrfFieldVO, originalEcrfFieldVO,
					journalEntryDao);
		}
		ECRFOutVO result = ecrfDao.toECRFOutVO(newEcrf);
		ServiceUtil.logSystemMessage(newEcrf.getTrial(), result.getTrial(), now, user, SystemMessageCodes.ECRF_CLONED, result, originalEcrfVO, journalEntryDao);
		return result;
	}

	@Override
	protected ECRFOutVO handleDeleteEcrf(AuthenticationVO auth, Long ecrfId, boolean defer, boolean force, String deferredDeleteReason) throws Exception {
		ECRFDao ecrfDao = this.getECRFDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ECRFOutVO result;
		// lock the trial, then the eCRF, like the eCRF changes and the value saves, so the status entries counted below and the cascade cannot race with them:
		ECRF lockEcrf = CheckIDUtil.checkEcrfId(ecrfId, ecrfDao);
		this.getTrialDao().refresh(lockEcrf.getTrial(), LockMode.PESSIMISTIC_WRITE);
		ecrfDao.refresh(lockEcrf, LockMode.PESSIMISTIC_WRITE);
		lockEcrfInputFields(lockEcrf); // the cascade deletes their values
		if (!force && (defer
				|| this.getECRFStatusEntryDao().getCount(null, ecrfId, null, null, null, null, null, null) > 0)) {
			ECRF originalEcrf = CheckIDUtil.checkEcrfId(ecrfId, ecrfDao);
			Trial trial = originalEcrf.getTrial();
			ServiceUtil.checkTrialLocked(trial);
			ECRFOutVO original = ecrfDao.toECRFOutVO(originalEcrf);
			ecrfDao.evict(originalEcrf);
			ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, ecrfDao);
			if (CommonUtil.isEmptyString(deferredDeleteReason)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEFERRED_DELETE_REASON_REQUIRED);
			}
			ecrf.setDeferredDelete(true);
			ecrf.setDeferredDeleteReason(deferredDeleteReason);
			CoreUtil.modifyVersion(ecrf, ecrf.getVersion(), now, user); // no opt. locking
			ecrfDao.update(ecrf);
			result = ecrfDao.toECRFOutVO(ecrf);
			ServiceUtil.logSystemMessage(ecrf.getTrial(), result.getTrial(), now, user, SystemMessageCodes.ECRF_MARKED_FOR_DELETION, result, original, journalEntryDao);
		} else {
			ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, ecrfDao);
			Trial trial = ecrf.getTrial();
			ServiceUtil.checkTrialLocked(trial);
			result = ecrfDao.toECRFOutVO(ecrf);
			trial.removeEcrfs(ecrf);
			Iterator<ProbandGroup> groupsIt = ecrf.getGroups().iterator();
			while (groupsIt.hasNext()) {
				groupsIt.next().removeEcrfs(ecrf);
			}
			ecrf.getGroups().clear();
			Iterator<Visit> visitsIt = ecrf.getVisits().iterator();
			while (visitsIt.hasNext()) {
				visitsIt.next().removeEcrfs(ecrf);
			}
			ecrf.getVisits().clear();
			boolean checkProbandLocked = Settings.getBoolean(SettingCodes.REMOVE_ECRF_CHECK_PROBAND_LOCKED, Bundle.SETTINGS,
					DefaultSettings.REMOVE_ECRF_CHECK_PROBAND_LOCKED);
			ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
			InputFieldValueDao inputFieldValueDao = this.getInputFieldValueDao();
			ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
			NotificationDao notificationDao = this.getNotificationDao();
			NotificationRecipientDao notificationRecipientDao = this.getNotificationRecipientDao();
			Iterator<ECRFField> ecrfFieldsIt = ecrf.getEcrfFields().iterator();
			while (ecrfFieldsIt.hasNext()) {
				ECRFField ecrfField = ecrfFieldsIt.next();
				ecrfField.getField().removeEcrfFields(ecrfField);
				trial.removeEcrfFields(ecrfField);
				ServiceUtil.removeEcrfField(ecrfField, true, checkProbandLocked, now, user, true, true, ecrfFieldValueDao, ecrfFieldStatusEntryDao, inputFieldValueDao,
						journalEntryDao,
						ecrfFieldDao, notificationDao, notificationRecipientDao);
			}
			ecrf.getEcrfFields().clear();
			SignatureDao signatureDao = this.getSignatureDao();
			ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
			Iterator<ECRFStatusEntry> ecrfStatusStatusEntriesIt = ecrf.getEcrfStatusEntries().iterator();
			while (ecrfStatusStatusEntriesIt.hasNext()) {
				ECRFStatusEntry ecrfStatusEntry = ecrfStatusStatusEntriesIt.next();
				ProbandListEntry listEntry = ecrfStatusEntry.getListEntry();
				listEntry.removeEcrfStatusEntries(ecrfStatusEntry);
				ServiceUtil.removeEcrfStatusEntry(ecrfStatusEntry, true, signatureDao, ecrfStatusEntryDao, notificationDao, notificationRecipientDao);
			}
			ecrf.getEcrfStatusEntries().clear();
			MassMailDao massMailDao = this.getMassMailDao();
			Iterator<MassMail> massMailsIt = ecrf.getMassMails().iterator();
			while (massMailsIt.hasNext()) {
				MassMail massMail = massMailsIt.next();
				massMailDao.lock(massMail, LockMode.PESSIMISTIC_WRITE);
				MassMailOutVO original = massMailDao.toMassMailOutVO(massMail);
				massMail.removeEcrfs(ecrf);
				CoreUtil.modifyVersion(massMail, massMail.getVersion(), now, user);
				massMailDao.update(massMail);
				MassMailOutVO massMailVO = massMailDao.toMassMailOutVO(massMail);
				logSystemMessage(massMail, result.getTrial(), now, user, SystemMessageCodes.ECRF_DELETED_MASS_MAIL_UPDATED, massMailVO, original,
						this.getJournalEntryDao());
			}
			ecrf.getMassMails().clear();
			ecrfDao.remove(ecrf);
			ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.ECRF_DELETED, result, null, journalEntryDao);
		}
		return result;
	}

	@Override
	protected ECRFFieldOutVO handleDeleteEcrfField(AuthenticationVO auth, Long ecrfFieldId, boolean defer, boolean force, String deferredDeleteReason) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ECRFFieldOutVO result;
		// lock the trial, then the eCRF, like the eCRF changes, then the input field, like the value and status entry saves, so the values and status entries
		// counted below and the cascade cannot race with them:
		ECRFField lockEcrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldId, this.getECRFFieldDao());
		this.getTrialDao().refresh(lockEcrfField.getTrial(), LockMode.PESSIMISTIC_WRITE);
		this.getECRFDao().refresh(lockEcrfField.getEcrf(), LockMode.PESSIMISTIC_WRITE);
		this.getECRFFieldDao().refresh(lockEcrfField);
		this.getInputFieldDao().lock(lockEcrfField.getField(), LockMode.PESSIMISTIC_WRITE);
		if (!force && (defer
				|| this.getECRFFieldValueDao().getCount(ecrfFieldId, false) > 0
				|| this.getECRFFieldStatusEntryDao().getCount(ecrfFieldId, false) > 0)) {
			ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
			ECRFField originalEcrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldId, ecrfFieldDao);
			Trial trial = originalEcrfField.getTrial();
			ServiceUtil.checkTrialLocked(trial);
			ECRFFieldOutVO original = ecrfFieldDao.toECRFFieldOutVO(originalEcrfField);
			ecrfFieldDao.evict(originalEcrfField);
			ECRFField ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldId, ecrfFieldDao);
			if (CommonUtil.isEmptyString(deferredDeleteReason)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEFERRED_DELETE_REASON_REQUIRED);
			}
			ecrfField.setDeferredDelete(true);
			ecrfField.setDeferredDeleteReason(deferredDeleteReason);
			CoreUtil.modifyVersion(ecrfField, ecrfField.getVersion(), now, user); // no opt. locking
			ecrfFieldDao.update(ecrfField);
			result = ecrfFieldDao.toECRFFieldOutVO(ecrfField);
			ServiceUtil.logSystemMessage(ecrfField.getTrial(), result.getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_MARKED_FOR_DELETION, result, original,
					this.getJournalEntryDao());
		} else {
			result = deleteEcrfFieldHelper(null, ecrfFieldId, true, true, true, now, user);
		}
		return result;
	}

	@Override
	protected ECRFFieldStatusEntryOutVO handleDeleteEcrfFieldStatusEntry(
			AuthenticationVO auth, Long ecrfFieldStatusEntryId) throws Exception {
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		ECRFFieldStatusEntry fieldStatus = CheckIDUtil.checkEcrfFieldStatusEntryId(ecrfFieldStatusEntryId, ecrfFieldStatusEntryDao);
		ProbandListEntry listEntry = fieldStatus.getListEntry();
		this.getProbandListEntryDao().lock(listEntry, LockMode.PESSIMISTIC_WRITE);
		ECRFField ecrfField = fieldStatus.getEcrfField();
		ECRF ecrf = ecrfField.getEcrf();
		Visit visit = fieldStatus.getVisit();
		ServiceUtil.checkTrialLocked(ecrf.getTrial());
		if (!ecrf.getTrial().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_NOT_ENABLED_FOR_TRIAL,
					ecrf.getTrial().getName());
		}
		if (ecrf.isDisabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_ECRF, ecrf.getName());
		}
		ServiceUtil.checkProbandLocked(listEntry.getProband());
		ECRFStatusEntry ecrfStatusEntry = this.getECRFStatusEntryDao().findByListEntryEcrfVisit(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, fieldStatus.getRepeatIndex());
		if (ecrfStatusEntry != null && ecrfStatusEntry.getStatus().isFieldStatusLockdown()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_INPUT_LOCKED_FOR_ECRF_STATUS,
					L10nUtil.getEcrfStatusTypeName(Locales.USER, ecrfStatusEntry.getStatus().getNameL10nKey()));
		}
		if (listEntry.getLastStatus() != null && !listEntry.getLastStatus().getStatus().isEcrfValueInputEnabled()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_PROBAND_LIST_STATUS,
					L10nUtil.getProbandListStatusTypeName(Locales.USER, listEntry.getLastStatus().getStatus().getNameL10nKey()));
		}
		if (!fieldStatus.equals(ecrfFieldStatusEntryDao.findLastStatus(fieldStatus.getQueue(), listEntry.getId(), visit != null ? visit.getId() : null, fieldStatus.getRepeatIndex(), ecrfField.getId(),
				fieldStatus.getIndex()))) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_STATUS_ENTRY_NOT_LAST_ENTRY);
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		if (fieldStatus.getStatus().isResolved()
				&& Settings.getEcrfFieldStatusQueueList(SettingCodes.RESOLVE_ECRF_FIELD_STATUS_RESTRICTION_QUEUES, Bundle.SETTINGS,
						DefaultSettings.RESOLVE_ECRF_FIELD_STATUS_RESTRICTION_QUEUES).contains(fieldStatus.getStatus().getQueue())) {
			checkTeamMemberResolve(listEntry.getTrial(), user);
		}
		ECRFFieldStatusEntryOutVO result = ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVO(fieldStatus);
		ServiceUtil.removeFromInverseCollection(listEntry.getEcrfFieldStatusEntries(), fieldStatus);
		ServiceUtil.removeFromInverseCollection(fieldStatus.getEcrfField().getEcrfFieldStatusEntries(), fieldStatus);
		ServiceUtil.removeEcrfFieldStatusEntry(fieldStatus, now, user,
				Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_TRIAL),
				Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_STATUS_ENTRY_PROBAND),
				ecrfFieldStatusEntryDao, this.getJournalEntryDao(), this.getNotificationDao(),
				this.getNotificationRecipientDao());
		return result;
	}

	@Override
	protected InquiryOutVO handleDeleteInquiry(AuthenticationVO auth, Long inquiryId, boolean defer, boolean force, String deferredDeleteReason) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		return deleteInquiry(inquiryId, defer, force, deferredDeleteReason, now, user);
	}

	private InquiryOutVO deleteInquiry(Long inquiryId, boolean defer, boolean force, String deferredDeleteReason, Timestamp now, User user) throws Exception {
		InquiryDao inquiryDao = this.getInquiryDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		InquiryOutVO result;
		// lock the trial like the inquiry changes (addUpdateInquiries holds it already), then the input field like the value saves, so the values counted below
		// and the cascade cannot race with them:
		Inquiry lockInquiry = CheckIDUtil.checkInquiryId(inquiryId, inquiryDao);
		this.getTrialDao().lock(lockInquiry.getTrial(), LockMode.PESSIMISTIC_WRITE);
		this.getInputFieldDao().lock(lockInquiry.getField(), LockMode.PESSIMISTIC_WRITE);
		inquiryDao.refresh(lockInquiry);
		if (!force && (defer
				|| this.getInquiryValueDao().getCount(inquiryId) > 0)) {
			Inquiry originalInquiry = CheckIDUtil.checkInquiryId(inquiryId, inquiryDao);
			Trial trial = originalInquiry.getTrial();
			ServiceUtil.checkTrialLocked(trial);
			InquiryOutVO original = inquiryDao.toInquiryOutVO(originalInquiry);
			inquiryDao.evict(originalInquiry);
			Inquiry inquiry = CheckIDUtil.checkInquiryId(inquiryId, inquiryDao);
			if (CommonUtil.isEmptyString(deferredDeleteReason)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEFERRED_DELETE_REASON_REQUIRED);
			}
			inquiry.setDeferredDelete(true);
			inquiry.setDeferredDeleteReason(deferredDeleteReason);
			CoreUtil.modifyVersion(inquiry, inquiry.getVersion(), now, user); // no opt. locking
			inquiryDao.update(inquiry);
			result = inquiryDao.toInquiryOutVO(inquiry);
			ServiceUtil.logSystemMessage(inquiry.getTrial(), result.getTrial(), now, user, SystemMessageCodes.INQUIRY_MARKED_FOR_DELETION, result, original, journalEntryDao);
		} else {
			Inquiry inquiry = CheckIDUtil.checkInquiryId(inquiryId, inquiryDao);
			Trial trial = inquiry.getTrial();
			ServiceUtil.checkTrialLocked(trial);
			result = inquiryDao.toInquiryOutVO(inquiry);
			InputField field = inquiry.getField();
			trial.removeInquiries(inquiry);
			field.removeInquiries(inquiry);
			ServiceUtil.removeInquiry(inquiry, true, Settings.getBoolean(SettingCodes.REMOVE_INQUIRY_CHECK_PROBAND_LOCKED, Bundle.SETTINGS,
					DefaultSettings.REMOVE_INQUIRY_CHECK_PROBAND_LOCKED), now, user, true, true, this.getInquiryValueDao(), this.getInputFieldValueDao(),
					journalEntryDao, inquiryDao);
			ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.INQUIRY_DELETED, result, null, journalEntryDao);
		}
		return result;
	}

	@Override
	protected ProbandGroupOutVO handleDeleteProbandGroup(AuthenticationVO auth, Long probandGroupId, Long probandListStatusTypeId)
			throws Exception {
		ProbandGroupDao probandGroupDao = this.getProbandGroupDao();
		ProbandGroup probandGroup = CheckIDUtil.checkProbandGroupId(probandGroupId, probandGroupDao);
		Trial trial = probandGroup.getTrial();
		// lock the trial, like randomization picking a group, then the eCRFs updated below by id, like the eCRF changes:
		this.getTrialDao().refresh(trial, LockMode.PESSIMISTIC_WRITE);
		probandGroupDao.refresh(probandGroup);
		TreeMap<Long, ECRF> lockEcrfs = new TreeMap<Long, ECRF>();
		Iterator<ECRF> lockEcrfsIt = probandGroup.getEcrfs().iterator();
		while (lockEcrfsIt.hasNext()) {
			ECRF ecrf = lockEcrfsIt.next();
			lockEcrfs.put(ecrf.getId(), ecrf);
		}
		lockEcrfsIt = lockEcrfs.values().iterator();
		while (lockEcrfsIt.hasNext()) {
			this.getECRFDao().refresh(lockEcrfsIt.next(), LockMode.PESSIMISTIC_WRITE);
		}
		ServiceUtil.checkTrialLocked(trial);
		ProbandGroupOutVO result = probandGroupDao.toProbandGroupOutVO(probandGroup);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ECRFDao ecrfDao = this.getECRFDao();
		Iterator<ECRF> ecrfsIt = probandGroup.getEcrfs().iterator();
		while (ecrfsIt.hasNext()) {
			ECRF ecrf = ecrfsIt.next();
			ECRFOutVO original = ecrfDao.toECRFOutVO(ecrf);
			ecrf.removeGroups(probandGroup);
			CoreUtil.modifyVersion(ecrf, ecrf.getVersion(), now, user);
			ecrfDao.update(ecrf);
			ECRFOutVO ecrfVO = ecrfDao.toECRFOutVO(ecrf);
			ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.PROBAND_GROUP_DELETED_ECRF_UPDATED, ecrfVO, original, journalEntryDao);
		}
		probandGroup.getEcrfs().clear();
		NotificationDao notificationDao = this.getNotificationDao();
		NotificationRecipientDao notificationRecipientDao = this.getNotificationRecipientDao();
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		DutyRosterTurnDao dutyRosterTurnDao = this.getDutyRosterTurnDao();
		MassMailDao massMailDao = this.getMassMailDao();
		HashSet<Long> visitScheduleItemIds = new HashSet<Long>();
		Iterator<VisitScheduleItem> visitScheduleItemsIt = probandGroup.getVisitScheduleItems().iterator();
		while (visitScheduleItemsIt.hasNext()) {
			visitScheduleItemIds.add(visitScheduleItemsIt.next().getId());
		}
		Iterator<MassMail> massMailsIt = massMailDao.findByVisitScheduleItemsLocked(visitScheduleItemIds, null).iterator();
		while (massMailsIt.hasNext()) {
			MassMail massMail = massMailsIt.next();
			massMailDao.lock(massMail, LockMode.PESSIMISTIC_WRITE);
			MassMailOutVO original = massMailDao.toMassMailOutVO(massMail);
			visitScheduleItemsIt = probandGroup.getVisitScheduleItems().iterator();
			while (visitScheduleItemsIt.hasNext()) {
				massMail.removeVisitScheduleItems(visitScheduleItemsIt.next());
			}
			CoreUtil.modifyVersion(massMail, massMail.getVersion(), now, user);
			massMailDao.update(massMail);
			MassMailOutVO massMailVO = massMailDao.toMassMailOutVO(massMail);
			logSystemMessage(massMail, result.getTrial(), now, user, SystemMessageCodes.PROBAND_GROUP_DELETED_MASS_MAIL_UPDATED, massMailVO, original, journalEntryDao);
		}
		ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
		visitScheduleItemsIt = probandGroup.getVisitScheduleItems().iterator();
		while (visitScheduleItemsIt.hasNext()) {
			VisitScheduleItem visitScheduleItem = visitScheduleItemsIt.next();
			VisitScheduleItemOutVO visitScheduleItemVO = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
			ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.PROBAND_GROUP_DELETED_VISIT_SCHEDULE_ITEM_DELETED, visitScheduleItemVO, null,
					journalEntryDao);
			ServiceUtil.removeNotifications(visitScheduleItem.getNotifications(), notificationDao, notificationRecipientDao);
			visitScheduleItem.setGroup(null);
			Iterator<DutyRosterTurn> dutyRosterTurnsIt = visitScheduleItem.getDutyRosterTurns().iterator();
			while (dutyRosterTurnsIt.hasNext()) {
				DutyRosterTurn dutyRosterTurn = dutyRosterTurnsIt.next();
				dutyRosterTurn.setVisitScheduleItem(null);
				CoreUtil.modifyVersion(dutyRosterTurn, dutyRosterTurn.getVersion(), now, user);
				dutyRosterTurnDao.update(dutyRosterTurn);
			}
			visitScheduleItem.getDutyRosterTurns().clear();
			visitScheduleItem.getMassMails().clear();
			visitScheduleItem.setTrial(null);
			Iterator<ProbandListStatusEntry> probandListStatusEntriesIt = visitScheduleItem.getProbandListStatusEntries().iterator();
			while (probandListStatusEntriesIt.hasNext()) {
				ProbandListStatusEntry probandListStatusEntry = probandListStatusEntriesIt.next();
				probandListStatusEntry.removeVisitScheduleItems(visitScheduleItem);
				CoreUtil.modifyVersion(probandListStatusEntry, probandListStatusEntry.getVersion(), now, user);
				probandListStatusEntryDao.update(probandListStatusEntry);
			}
			visitScheduleItem.getProbandListStatusEntries().clear();
			trial.removeVisitScheduleItems(visitScheduleItem);
			visitScheduleItemDao.remove(visitScheduleItem);
		}
		probandGroup.getVisitScheduleItems().clear();
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		Iterator<ProbandListEntry> probandListEntriesIt = probandGroup.getProbandListEntries().iterator();
		while (probandListEntriesIt.hasNext()) {
			ProbandListEntry probandListEntry = probandListEntriesIt.next();
			ProbandListEntryOutVO original = probandListEntryDao.toProbandListEntryOutVO(probandListEntry);
			try {
				addProbandListEntryUpdatedProbandListStatusEntry(ProbandListStatusReasonCodes.GROUP_DELETED, null, probandListEntry, probandListStatusTypeId, now, user);
			} catch (ServiceException e) {
				// already end state
			}
			probandListEntry.setGroup(null);
			CoreUtil.modifyVersion(probandListEntry, probandListEntry.getVersion(), now, user);
			probandListEntryDao.update(probandListEntry);
			ProbandListEntryOutVO probandListEntryVO = probandListEntryDao.toProbandListEntryOutVO(probandListEntry);
			ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.PROBAND_GROUP_DELETED_PROBAND_LIST_ENTRY_UPDATED, probandListEntryVO, original,
					journalEntryDao);
		}
		probandGroup.getProbandListEntries().clear();
		trial.removeGroups(probandGroup);
		probandGroup.setTrial(null);
		probandGroupDao.remove(probandGroup);
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.PROBAND_GROUP_DELETED, result, null, journalEntryDao);
		return result;
	}

	@Override
	protected Collection<ProbandListEntryOutVO> handleDeleteProbandListEntries(
			AuthenticationVO auth, Long trialId, Set<Long> probandIds, boolean shuffle, Long limit) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao, LockMode.PESSIMISTIC_WRITE);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ArrayList<ProbandListEntryOutVO> result = new ArrayList<ProbandListEntryOutVO>();
		ShuffleInfoVO shuffleInfo = new ShuffleInfoVO();
		shuffleInfo.setLimit(limit);
		if (probandIds != null) {
			Iterator<Long> probandIt;
			ArrayList<Long> ids = new ArrayList<Long>(probandIds);
			shuffleInfo.setInputIds(ids);
			if (shuffle) {
				long seed = SecureRandom.getInstance(SHUFFLE_SEED_RANDOM_ALGORITHM).nextLong();
				Random random = new Random(seed); // reproducable
				shuffleInfo.setPrngClass(CoreUtil.getPrngClassDescription(random));
				shuffleInfo.setSeed(seed);
				Collections.shuffle(ids, random);
				probandIt = ids.iterator();
			} else {
				probandIt = probandIds.iterator();
			}
			while (probandIt.hasNext() && (limit == null || result.size() < limit)) {
				Long probandId = probandIt.next();
				try {
					ProbandListEntry probandListEntry = probandListEntryDao.findByTrialProband(trialId, probandId);
					if (probandListEntry != null) {
						result.add(removeProbandListEntry(probandListEntry, now, user, true));
						shuffleInfo.getResultIds().add(probandId);
					}
				} catch (ServiceException e) {
				}
			}
		}
		logSystemMessage(trial, trialDao.toTrialOutVO(trial), now, user, shuffleInfo,
				shuffleInfo != null ? SystemMessageCodes.PROBAND_LIST_ENTRIES_SHUFFLED_AND_DELETED : SystemMessageCodes.PROBAND_LIST_ENTRIES_DELETED);
		return result;
	}

	@Override
	protected ProbandListEntryOutVO handleDeleteProbandListEntry(
			AuthenticationVO auth, Long probandListEntryId) throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry probandListEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao);
		// re-read the trial under its lock, as its randomization lock is checked:
		this.getTrialDao().refresh(probandListEntry.getTrial(), LockMode.PESSIMISTIC_WRITE);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		return removeProbandListEntry(probandListEntry, now, user, true);
	}

	@Override
	protected ProbandListEntryTagOutVO handleDeleteProbandListEntryTag(
			AuthenticationVO auth, Long probandListEntryTagId) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		return deleteProbandListEntryTag(probandListEntryTagId, now, user);
	}

	private ProbandListEntryTagOutVO deleteProbandListEntryTag(Long probandListEntryTagId, Timestamp now, User user) throws Exception {
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		ProbandListEntryTag probandListEntryTag = CheckIDUtil.checkProbandListEntryTagId(probandListEntryTagId, probandListEntryTagDao);
		Trial trial = probandListEntryTag.getTrial();
		// lock the trial like the attribute changes (addUpdateProbandListEntryTags holds it already), then the input field like the value saves, so the cascade
		// cannot race with them:
		this.getTrialDao().lock(trial, LockMode.PESSIMISTIC_WRITE);
		this.getInputFieldDao().lock(probandListEntryTag.getField(), LockMode.PESSIMISTIC_WRITE);
		probandListEntryTagDao.refresh(probandListEntryTag);
		ServiceUtil.checkTrialLocked(trial);
		checkStratificationRandomizationListsExist(probandListEntryTag);
		ProbandListEntryTagOutVO result = probandListEntryTagDao.toProbandListEntryTagOutVO(probandListEntryTag);
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		InputField field = probandListEntryTag.getField();
		trial.removeListEntryTags(probandListEntryTag);
		field.removeListEntryTags(probandListEntryTag);
		ServiceUtil.removeProbandListEntryTag(probandListEntryTag, true, Settings.getBoolean(SettingCodes.REMOVE_LIST_ENTRY_TAG_CHECK_PROBAND_LOCKED, Bundle.SETTINGS,
				DefaultSettings.REMOVE_LIST_ENTRY_TAG_CHECK_PROBAND_LOCKED), now, user, true, true, this.getProbandListEntryTagValueDao(),
				this.getInputFieldValueDao(), journalEntryDao, probandListEntryTagDao, this.getVisitScheduleItemDao());
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_DELETED, result, null, journalEntryDao);
		return result;
	}

	@Override
	protected ProbandListStatusEntryOutVO handleDeleteProbandListStatusEntry(
			AuthenticationVO auth, Long probandListStatusEntryId) throws Exception {
		ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListStatusEntry probandListStatusEntry = CheckIDUtil.checkProbandListStatusEntryId(probandListStatusEntryId, probandListStatusEntryDao);
		ProbandListEntry listEntry = probandListStatusEntry.getListEntry();
		// lock the proband like adding a status entry, so the last status checked below cannot change meanwhile:
		this.getProbandDao().lock(listEntry.getProband(), LockMode.PESSIMISTIC_WRITE);
		probandListEntryDao.refresh(listEntry);
		ServiceUtil.checkTrialLocked(listEntry.getTrial());
		ServiceUtil.checkProbandLocked(listEntry.getProband());
		if (!probandListStatusEntry.equals(listEntry.getLastStatus())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_STATUS_ENTRY_NOT_LAST_ENTRY);
		}
		ProbandListStatusEntryOutVO result = probandListStatusEntryDao.toProbandListStatusEntryOutVO(probandListStatusEntry);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		listEntry.setLastStatus(null);
		probandListEntryDao.update(listEntry);
		Iterator<VisitScheduleItem> visitScheduleItemsIt = probandListStatusEntry.getVisitScheduleItems().iterator();
		while (visitScheduleItemsIt.hasNext()) {
			VisitScheduleItem visitScheduleItem = visitScheduleItemsIt.next();
			visitScheduleItem.removeProbandListStatusEntries(probandListStatusEntry);
			//visitScheduleItemDao.update(visitScheduleItem);
		}
		ServiceUtil.removeFromInverseCollection(listEntry.getStatusEntries(), probandListStatusEntry);
		probandListStatusEntry.getVisitScheduleItems().clear();
		probandListStatusEntry.setListEntry(null);
		probandListStatusEntryDao.remove(probandListStatusEntry);
		listEntry.setLastStatus(probandListStatusEntryDao.findLastStatus(listEntry.getId()));
		probandListEntryDao.update(listEntry);
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ServiceUtil.logSystemMessage(listEntry.getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_STATUS_ENTRY_DELETED, result, null,
				journalEntryDao);
		ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.PROBAND_LIST_STATUS_ENTRY_DELETED, result, null,
				journalEntryDao);
		return result;
	}

	@Override
	protected StratificationRandomizationListOutVO handleDeleteStratificationRandomizationList(AuthenticationVO auth, Long stratificationRandomizationListId) throws Exception {
		StratificationRandomizationListDao stratificationRandomizationListDao = this.getStratificationRandomizationListDao();
		StratificationRandomizationList randomizationList = CheckIDUtil.checkStratificationRandomizationListId(stratificationRandomizationListId,
				stratificationRandomizationListDao);
		Trial trial = randomizationList.getTrial();
		ServiceUtil.checkTeamMemberUnblind(trial, CoreUtil.getUser());
		// lock the trial like randomizing and the randomization list changes do:
		this.getTrialDao().refresh(trial, LockMode.PESSIMISTIC_WRITE);
		ServiceUtil.checkTrialLocked(trial);
		StratificationRandomizationListOutVO result = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(randomizationList);
		trial.removeRandomizationLists(randomizationList);
		ServiceUtil.removeStratificationRandomizationList(randomizationList, true, stratificationRandomizationListDao,
				this.getRandomizationListCodeDao(), this.getRandomizationListCodeValueDao());
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.STRATIFICATION_RANDOMIZATION_LIST_DELETED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected TeamMemberOutVO handleDeleteTeamMember(AuthenticationVO auth, Long teamMemberId)
			throws Exception {
		TeamMemberDao teamMemberDao = this.getTeamMemberDao();
		TeamMember teamMember = CheckIDUtil.checkTeamMemberId(teamMemberId, teamMemberDao);
		Trial trial = teamMember.getTrial();
		ServiceUtil.checkTrialLocked(trial);
		Staff staff = teamMember.getStaff();
		TeamMemberOutVO result = teamMemberDao.toTeamMemberOutVO(teamMember);
		ServiceUtil.removeFromInverseCollection(trial.getMembers(), teamMember);
		teamMember.setTrial(null);
		ServiceUtil.removeFromInverseCollection(staff.getTrialMemberships(), teamMember);
		teamMember.setStaff(null);
		teamMemberDao.remove(teamMember);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ServiceUtil.logSystemMessage(trial, result.getStaff(), now, user, SystemMessageCodes.TEAM_MEMBER_DELETED, result, null, journalEntryDao);
		ServiceUtil.logSystemMessage(staff, result.getTrial(), now, user, SystemMessageCodes.TEAM_MEMBER_DELETED, result, null, journalEntryDao);
		return result;
	}

	@Override
	protected TimelineEventOutVO handleDeleteTimelineEvent(AuthenticationVO auth, Long timelineEventId, Integer maxInstances, Integer maxParentDepth, Integer maxChildrenDepth)
			throws Exception {
		TimelineEventDao timelineEventDao = this.getTimelineEventDao();
		TimelineEvent timelineEvent = CheckIDUtil.checkTimelineEventId(timelineEventId, timelineEventDao);
		Trial trial = timelineEvent.getTrial();
		ServiceUtil.checkTrialLocked(trial);
		TimelineEventOutVO result = timelineEventDao.toTimelineEventOutVO(timelineEvent, maxInstances, maxParentDepth, maxChildrenDepth);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		Iterator<TimelineEvent> childrenIt = timelineEvent.getChildren().iterator();
		while (childrenIt.hasNext()) {
			TimelineEvent child = childrenIt.next();
			child.setParent(null);
			CoreUtil.modifyVersion(child, child.getVersion(), now, user);
			timelineEventDao.update(child);
			TimelineEventOutVO childVO = timelineEventDao.toTimelineEventOutVO(child);
		}
		timelineEvent.getChildren().clear();
		TimelineEvent parent = timelineEvent.getParent();
		if (parent != null) {
			ServiceUtil.removeFromInverseCollection(parent.getChildren(), timelineEvent);
			timelineEvent.setParent(null);
			timelineEventDao.update(parent);
		}
		ServiceUtil.removeFromInverseCollection(trial.getEvents(), timelineEvent);
		timelineEvent.setTrial(null);
		ServiceUtil.removeNotifications(timelineEvent.getNotifications(), this.getNotificationDao(), this.getNotificationRecipientDao());
		timelineEventDao.remove(timelineEvent);
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.TIMELINE_EVENT_DELETED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected TrialOutVO handleDeleteTrial(AuthenticationVO auth, Long trialId, boolean defer, boolean force, String deferredDeleteReason) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		TrialOutVO result;
		if (!force && defer) {
			Trial originalTrial = CheckIDUtil.checkTrialId(trialId, trialDao);
			TrialOutVO original = trialDao.toTrialOutVO(originalTrial);
			trialDao.evict(originalTrial);
			Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao, LockMode.PESSIMISTIC_WRITE);
			if (CommonUtil.isEmptyString(deferredDeleteReason)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.DEFERRED_DELETE_REASON_REQUIRED);
			}
			trial.setDeferredDelete(true);
			trial.setDeferredDeleteReason(deferredDeleteReason);
			CoreUtil.modifyVersion(trial, originalTrial.getVersion(), now, user); // no opt. locking
			trialDao.update(trial);
			result = trialDao.toTrialOutVO(trial);
			ServiceUtil.logSystemMessage(trial, result, now, user, SystemMessageCodes.TRIAL_MARKED_FOR_DELETION, result, original, journalEntryDao);
		} else {
			Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao, LockMode.PESSIMISTIC_WRITE);
			result = trialDao.toTrialOutVO(trial);
			boolean checkProbandLocked = Settings.getBoolean(SettingCodes.REMOVE_TRIAL_CHECK_PROBAND_LOCKED, Bundle.SETTINGS,
					DefaultSettings.REMOVE_TRIAL_CHECK_PROBAND_LOCKED);
			NotificationDao notificationDao = this.getNotificationDao();
			NotificationRecipientDao notificationRecipientDao = this.getNotificationRecipientDao();
			TrialTagValueDao trialTagValueDao = this.getTrialTagValueDao();
			Iterator<TrialTagValue> trialTagValuesIt = trial.getTagValues().iterator();
			while (trialTagValuesIt.hasNext()) {
				TrialTagValue tagValue = trialTagValuesIt.next();
				tagValue.setTrial(null);
				trialTagValueDao.remove(tagValue);
			}
			trial.getTagValues().clear();
			TeamMemberDao teamMemberDao = this.getTeamMemberDao();
			Iterator<TeamMember> membersIt = trial.getMembers().iterator();
			while (membersIt.hasNext()) {
				TeamMember member = membersIt.next();
				Staff staff = member.getStaff();
				TeamMemberOutVO trialMembershipVO = teamMemberDao.toTeamMemberOutVO(member);
				ServiceUtil.logSystemMessage(staff, result, now, user, SystemMessageCodes.TRIAL_DELETED_TRIAL_MEMBERSHIP_DELETED, trialMembershipVO, null, journalEntryDao);
				staff.removeTrialMemberships(member);
				member.setStaff(null);
				member.setTrial(null);
				teamMemberDao.remove(member);
			}
			trial.getMembers().clear();
			TimelineEventDao timelineEventDao = this.getTimelineEventDao();
			Iterator<TimelineEvent> eventsIt = trial.getEvents().iterator();
			while (eventsIt.hasNext()) {
				TimelineEvent event = eventsIt.next();
				event.setTrial(null);
				Iterator<TimelineEvent> childrenIt = event.getChildren().iterator();
				while (childrenIt.hasNext()) {
					TimelineEvent child = childrenIt.next();
					child.setParent(null);
					timelineEventDao.update(child);
				}
				event.getChildren().clear();
				TimelineEvent parent = event.getParent();
				if (parent != null) {
					parent.removeChildren(event);
					event.setParent(null);
					timelineEventDao.update(parent);
				}
				ServiceUtil.removeNotifications(event.getNotifications(), notificationDao, notificationRecipientDao);
				timelineEventDao.remove(event);
			}
			trial.getEvents().clear();
			InventoryBookingDao inventoryBookingDao = this.getInventoryBookingDao();
			Iterator<InventoryBooking> bookingsIt = trial.getInventoryBookings().iterator();
			while (bookingsIt.hasNext()) {
				InventoryBooking booking = bookingsIt.next();
				InventoryBookingOutVO original = inventoryBookingDao.toInventoryBookingOutVO(booking);
				booking.setTrial(null);
				CoreUtil.modifyVersion(booking, booking.getVersion(), now, user);
				inventoryBookingDao.update(booking);
				InventoryBookingOutVO bookingVO = inventoryBookingDao.toInventoryBookingOutVO(booking);
				logSystemMessage(booking.getInventory(), result, now, user, SystemMessageCodes.TRIAL_DELETED_BOOKING_UPDATED, bookingVO, original, journalEntryDao);
			}
			trial.getInventoryBookings().clear();
			MassMailDao massMailDao = this.getMassMailDao();
			Iterator<MassMail> massMailsIt = trial.getMassMails().iterator();
			while (massMailsIt.hasNext()) {
				MassMail massMail = massMailsIt.next();
				massMailDao.lock(massMail, LockMode.PESSIMISTIC_WRITE);
				MassMailOutVO original = massMailDao.toMassMailOutVO(massMail);
				massMail.setTrial(null);
				massMail.getVisitScheduleItems().clear();
				massMail.getEcrfs().clear();
				CoreUtil.modifyVersion(massMail, massMail.getVersion(), now, user);
				massMailDao.update(massMail);
				MassMailOutVO massMailVO = massMailDao.toMassMailOutVO(massMail);
				logSystemMessage(massMail, result, now, user, SystemMessageCodes.TRIAL_DELETED_MASS_MAIL_UPDATED, massMailVO, original, journalEntryDao);
			}
			trial.getMassMails().clear();
			DutyRosterTurnDao dutyRosterTurnDao = this.getDutyRosterTurnDao();
			VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
			Iterator<VisitScheduleItem> visitScheduleItemsIt = trial.getVisitScheduleItems().iterator();
			while (visitScheduleItemsIt.hasNext()) {
				VisitScheduleItem visitScheduleItem = visitScheduleItemsIt.next();
				Trial visitScheduleItemTrial = visitScheduleItem.getTrial();
				ProbandGroup group = visitScheduleItem.getGroup();
				Visit visit = visitScheduleItem.getVisit();
				ProbandListEntryTag startTag = visitScheduleItem.getStartTag();
				ProbandListEntryTag stopTag = visitScheduleItem.getStopTag();
				Iterator<DutyRosterTurn> dutyRosterTurnIt = visitScheduleItem.getDutyRosterTurns().iterator();
				while (dutyRosterTurnIt.hasNext()) {
					DutyRosterTurn dutyRosterTurn = dutyRosterTurnIt.next();
					Staff staff = dutyRosterTurn.getStaff();
					DutyRosterTurnOutVO original = null;
					if (staff != null) {
						original = dutyRosterTurnDao.toDutyRosterTurnOutVO(dutyRosterTurn);
					}
					visitScheduleItemTrial.removeDutyRosterTurns(dutyRosterTurn);
					dutyRosterTurn.setTrial(null);
					dutyRosterTurn.setVisitScheduleItem(null);
					CoreUtil.modifyVersion(dutyRosterTurn, dutyRosterTurn.getVersion(), now, user);
					dutyRosterTurnDao.update(dutyRosterTurn);
					if (staff != null) {
						DutyRosterTurnOutVO dutyRosterTurnVO = dutyRosterTurnDao.toDutyRosterTurnOutVO(dutyRosterTurn);
						ServiceUtil.logSystemMessage(staff, result, now, user, SystemMessageCodes.TRIAL_DELETED_DUTY_ROSTER_TURN_UPDATED, dutyRosterTurnVO, original,
								journalEntryDao);
					}
				}
				visitScheduleItem.getDutyRosterTurns().clear();
				visitScheduleItem.getMassMails().clear();
				visitScheduleItem.getProbandListStatusEntries().clear();
				visitScheduleItem.setTrial(null);
				if (group != null) {
					group.removeVisitScheduleItems(visitScheduleItem);
					visitScheduleItem.setGroup(null);
				}
				if (visit != null) {
					visit.removeVisitScheduleItems(visitScheduleItem);
					visitScheduleItem.setVisit(null);
				}
				if (startTag != null) { // required for removeProbandListEntryTag
					startTag.removeStartDates(visitScheduleItem);
					visitScheduleItem.setStartTag(null);
				}
				if (stopTag != null) { // required for removeProbandListEntryTag
					stopTag.removeStopDates(visitScheduleItem);
					visitScheduleItem.setStopTag(null);
				}
				ServiceUtil.removeNotifications(visitScheduleItem.getNotifications(), notificationDao, notificationRecipientDao);
				visitScheduleItemDao.remove(visitScheduleItem);
			}
			trial.getVisitScheduleItems().clear();
			InputFieldValueDao inputFieldValueDao = this.getInputFieldValueDao();
			ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
			ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
			Iterator<ProbandListEntryTag> listEntryTagsIt = trial.getListEntryTags().iterator();
			while (listEntryTagsIt.hasNext()) {
				ProbandListEntryTag probandListEntryTag = listEntryTagsIt.next();
				probandListEntryTag.getField().removeListEntryTags(probandListEntryTag);
				ServiceUtil.removeProbandListEntryTag(probandListEntryTag, true, checkProbandLocked, now, user, false, true, probandListEntryTagValueDao,
						inputFieldValueDao,
						journalEntryDao,
						probandListEntryTagDao,
						visitScheduleItemDao);
			}
			trial.getListEntryTags().clear();
			StratificationRandomizationListDao stratificationRandomizationListDao = this.getStratificationRandomizationListDao();
			RandomizationListCodeDao randomizationListCodeDao = this.getRandomizationListCodeDao();
			RandomizationListCodeValueDao randomizationListCodeValueDao = this.getRandomizationListCodeValueDao();
			Iterator<StratificationRandomizationList> randomizationListsIt = trial.getRandomizationLists().iterator();
			while (randomizationListsIt.hasNext()) {
				StratificationRandomizationList randomizationList = randomizationListsIt.next();
				ServiceUtil.removeStratificationRandomizationList(randomizationList, true, stratificationRandomizationListDao,
						randomizationListCodeDao, randomizationListCodeValueDao);
			}
			trial.getRandomizationLists().clear();
			Iterator<RandomizationListCode> randomizationListCodesIt = trial.getRandomizationCodes().iterator();
			while (randomizationListCodesIt.hasNext()) {
				RandomizationListCode randomizationListCode = randomizationListCodesIt.next();
				ServiceUtil.removeRandomizationListCode(randomizationListCode, true,
						randomizationListCodeDao, randomizationListCodeValueDao);
			}
			trial.getRandomizationCodes().clear();
			ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
			ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
			Iterator<ECRFField> ecrfFieldsIt = trial.getEcrfFields().iterator();
			while (ecrfFieldsIt.hasNext()) {
				ECRFField ecrfField = ecrfFieldsIt.next();
				ecrfField.getField().removeEcrfFields(ecrfField);
				ecrfField.getEcrf().removeEcrfFields(ecrfField);
				ServiceUtil.removeEcrfField(ecrfField, true, checkProbandLocked, now, user, false, true, ecrfFieldValueDao, ecrfFieldStatusEntryDao, inputFieldValueDao,
						journalEntryDao,
						ecrfFieldDao, notificationDao, notificationRecipientDao);
			}
			trial.getEcrfFields().clear();
			InquiryDao inquiryDao = this.getInquiryDao();
			InquiryValueDao inquiryValueDao = this.getInquiryValueDao();
			Iterator<Inquiry> inquiriesIt = trial.getInquiries().iterator();
			while (inquiriesIt.hasNext()) {
				Inquiry inquiry = inquiriesIt.next();
				inquiry.getField().removeInquiries(inquiry);
				ServiceUtil.removeInquiry(inquiry, true, checkProbandLocked, now, user, false, true, inquiryValueDao, inputFieldValueDao, journalEntryDao,
						inquiryDao);
			}
			trial.getInquiries().clear();
			ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
			SignatureDao signatureDao = this.getSignatureDao();
			ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
			ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
			Iterator<ProbandListEntry> probandListEntriesIt = trial.getProbandListEntries().iterator();
			while (probandListEntriesIt.hasNext()) {
				ProbandListEntry probandListEntry = probandListEntriesIt.next();
				if (checkProbandLocked) {
					ServiceUtil.checkProbandLocked(probandListEntry.getProband());
				}
				probandListEntry.getProband().removeTrialParticipations(probandListEntry);
				ProbandGroup group = probandListEntry.getGroup();
				if (group != null) {
					group.removeProbandListEntries(probandListEntry);
				}
				ServiceUtil.removeProbandListEntry(probandListEntry, true, now, user, false, true, probandListStatusEntryDao, probandListEntryTagValueDao, ecrfFieldValueDao,
						ecrfFieldStatusEntryDao,
						signatureDao, ecrfStatusEntryDao, inputFieldValueDao, journalEntryDao, probandListEntryDao, notificationDao, notificationRecipientDao);
			}
			trial.getProbandListEntries().clear();
			ECRFDao ecrfDao = this.getECRFDao();
			Iterator<ECRF> ecrfsIt = trial.getEcrfs().iterator();
			while (ecrfsIt.hasNext()) {
				ECRF ecrf = ecrfsIt.next();
				ecrf.setTrial(null);
				Iterator<ProbandGroup> groupsIt = ecrf.getGroups().iterator();
				while (groupsIt.hasNext()) {
					groupsIt.next().removeEcrfs(ecrf);
				}
				ecrf.getGroups().clear();
				Iterator<Visit> visitsIt = ecrf.getVisits().iterator();
				while (visitsIt.hasNext()) {
					visitsIt.next().removeEcrfs(ecrf);
				}
				ecrf.getVisits().clear();
				ecrf.getMassMails().clear();
				ecrfDao.remove(ecrf);
			}
			trial.getEcrfs().clear();
			Iterator<DutyRosterTurn> trialDutyRosterTurnIt = trial.getDutyRosterTurns().iterator();
			while (trialDutyRosterTurnIt.hasNext()) {
				DutyRosterTurn dutyRosterTurn = trialDutyRosterTurnIt.next();
				Staff staff = dutyRosterTurn.getStaff();
				DutyRosterTurnOutVO original = null;
				if (staff != null) {
					original = dutyRosterTurnDao.toDutyRosterTurnOutVO(dutyRosterTurn);
				}
				VisitScheduleItem visitScheduleItem = dutyRosterTurn.getVisitScheduleItem();
				if (visitScheduleItem != null) {
					visitScheduleItem.removeDutyRosterTurns(dutyRosterTurn);
					dutyRosterTurn.setVisitScheduleItem(null);
				}
				dutyRosterTurn.setTrial(null);
				CoreUtil.modifyVersion(dutyRosterTurn, dutyRosterTurn.getVersion(), now, user);
				dutyRosterTurnDao.update(dutyRosterTurn);
				if (staff != null) {
					DutyRosterTurnOutVO dutyRosterTurnVO = dutyRosterTurnDao.toDutyRosterTurnOutVO(dutyRosterTurn);
					ServiceUtil.logSystemMessage(staff, result, now, user, SystemMessageCodes.TRIAL_DELETED_DUTY_ROSTER_TURN_UPDATED, dutyRosterTurnVO, original,
							journalEntryDao);
				}
			}
			trial.getDutyRosterTurns().clear();
			MoneyTransferDao moneyTransferDao = this.getMoneyTransferDao();
			Iterator<MoneyTransfer> payoffsIt = trial.getPayoffs().iterator();
			while (payoffsIt.hasNext()) {
				MoneyTransfer moneyTransfer = payoffsIt.next();
				if (checkProbandLocked) {
					ServiceUtil.checkProbandLocked(moneyTransfer.getProband());
				}
				MoneyTransferOutVO original = moneyTransferDao.toMoneyTransferOutVO(moneyTransfer);
				moneyTransfer.setTrial(null);
				CoreUtil.modifyVersion(moneyTransfer, moneyTransfer.getVersion(), now, user);
				moneyTransferDao.update(moneyTransfer);
				MoneyTransferOutVO moneyTransferVO = moneyTransferDao.toMoneyTransferOutVO(moneyTransfer);
				ServiceUtil.logSystemMessage(moneyTransfer.getProband(), result, now, user, SystemMessageCodes.TRIAL_DELETED_MONEY_TRANSFER_UPDATED, moneyTransferVO, original,
						journalEntryDao);
			}
			trial.getPayoffs().clear();
			VisitDao visitDao = this.getVisitDao();
			Iterator<Visit> visitsIt = trial.getVisits().iterator();
			while (visitsIt.hasNext()) {
				Visit visit = visitsIt.next();
				visit.setTrial(null);
				visitDao.remove(visit);
			}
			trial.getVisits().clear();
			ProbandGroupDao probandGroupDao = this.getProbandGroupDao();
			Iterator<ProbandGroup> groupsIt = trial.getGroups().iterator();
			while (groupsIt.hasNext()) {
				ProbandGroup group = groupsIt.next();
				group.setTrial(null);
				probandGroupDao.remove(group);
			}
			trial.getGroups().clear();
			HyperlinkDao hyperlinkDao = this.getHyperlinkDao();
			Iterator<Hyperlink> hyperlinksIt = trial.getHyperlinks().iterator();
			while (hyperlinksIt.hasNext()) {
				Hyperlink hyperlink = hyperlinksIt.next();
				hyperlink.setTrial(null);
				hyperlinkDao.remove(hyperlink);
			}
			trial.getHyperlinks().clear();
			Iterator<Signature> signaturesIt = trial.getSignatures().iterator();
			while (signaturesIt.hasNext()) {
				Signature signature = signaturesIt.next();
				signature.setTrial(null);
				signatureDao.remove(signature);
			}
			trial.getSignatures().clear();
			JobDao jobDao = this.getJobDao();
			Iterator<Job> jobsIt = trial.getJobs().iterator();
			while (jobsIt.hasNext()) {
				Job job = jobsIt.next();
				job.setTrial(null);
				jobDao.remove(job);
			}
			trial.getJobs().clear();
			JobTypeDao jobTypeDao = this.getJobTypeDao();
			Iterator<JobType> jobTypesIt = trial.getJobTypes().iterator();
			while (jobTypesIt.hasNext()) {
				JobType jobType = jobTypesIt.next();
				jobType.setTrial(null);
				jobTypeDao.remove(jobType);
			}
			trial.getJobTypes().clear();
			Iterator<JournalEntry> journalEntriesIt = trial.getJournalEntries().iterator();
			while (journalEntriesIt.hasNext()) {
				JournalEntry journalEntry = journalEntriesIt.next();
				journalEntry.setTrial(null);
				journalEntryDao.remove(journalEntry);
			}
			trial.getJournalEntries().clear();
			FileDao fileDao = this.getFileDao();
			Iterator<File> filesIt = trial.getFiles().iterator();
			while (filesIt.hasNext()) {
				File file = filesIt.next();
				file.setTrial(null);
				fileDao.remove(file);
			}
			trial.getFiles().clear();
			CourseDao courseDao = this.getCourseDao();
			Iterator<Course> coursesIt = trial.getCourses().iterator();
			while (coursesIt.hasNext()) {
				Course course = coursesIt.next();
				CourseOutVO original = courseDao.toCourseOutVO(course);
				course.setTrial(null);
				CoreUtil.modifyVersion(course, course.getVersion(), now, user);
				courseDao.update(course);
				CourseOutVO courseVO = courseDao.toCourseOutVO(course);
				logSystemMessage(course, result, now, user, SystemMessageCodes.TRIAL_DELETED_COURSE_UPDATED, courseVO, original, journalEntryDao);
			}
			trial.getCourses().clear();
			ECRFChartDao ecrfChartDao = this.getECRFChartDao();
			Iterator<ECRFChart> ecrfChartsIt = ecrfChartDao.findByTrial(trial.getId()).iterator();
			while (ecrfChartsIt.hasNext()) {
				ecrfChartDao.remove(ecrfChartsIt.next());
			}
			ServiceUtil.removeNotifications(trial.getNotifications(), notificationDao, notificationRecipientDao);
			trialDao.remove(trial);
			logSystemMessage(user, result, now, user, SystemMessageCodes.TRIAL_DELETED, result, null, journalEntryDao);
		}
		return result;
	}

	@Override
	protected TrialTagValueOutVO handleDeleteTrialTagValue(AuthenticationVO auth, Long trialTagValueId)
			throws Exception {
		TrialTagValueDao tagValueDao = this.getTrialTagValueDao();
		TrialTagValue tagValue = CheckIDUtil.checkTrialTagValueId(trialTagValueId, tagValueDao);
		Trial trial = tagValue.getTrial();
		ServiceUtil.checkTrialLocked(trial);
		TrialTagValueOutVO result = tagValueDao.toTrialTagValueOutVO(tagValue);
		ServiceUtil.removeFromInverseCollection(trial.getTagValues(), tagValue);
		tagValue.setTrial(null);
		tagValueDao.remove(tagValue);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.TRIAL_TAG_VALUE_DELETED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected VisitOutVO handleDeleteVisit(AuthenticationVO auth, Long visitId) throws Exception {
		VisitDao visitDao = this.getVisitDao();
		Visit visit = CheckIDUtil.checkVisitId(visitId, visitDao);
		Trial trial = visit.getTrial();
		ServiceUtil.checkTrialLocked(trial);
		VisitOutVO result = visitDao.toVisitOutVO(visit);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ECRFDao ecrfDao = this.getECRFDao();
		SignatureDao signatureDao = this.getSignatureDao();
		NotificationDao notificationDao = this.getNotificationDao();
		NotificationRecipientDao notificationRecipientDao = this.getNotificationRecipientDao();
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		Iterator<ECRF> ecrfsIt = visit.getEcrfs().iterator();
		while (ecrfsIt.hasNext()) {
			ECRF ecrf = ecrfsIt.next();
			ecrfDao.lock(ecrf, LockMode.PESSIMISTIC_WRITE);
			ECRFOutVO original = ecrfDao.toECRFOutVO(ecrf);
			Iterator<ECRFStatusEntry> ecrfStatusEntryIt = ecrfStatusEntryDao.findByTrialListEntryEcrfVisitValidationStatus(null, null, ecrf.getId(), visitId, null, null, null)
					.iterator();
			//delete ecrf status entries of empty ecrfs
			while (ecrfStatusEntryIt.hasNext()) {
				ECRFStatusEntry ecrfStatusEntry = ecrfStatusEntryIt.next();
				if (ecrfFieldValueDao.getCount(ecrf.getId(), visitId) > 0) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VISIT_WITH_VALUES,
							CommonUtil.getEcrfVisitName(ecrf.getName(), visit.getToken(), ecrf.getVisits().size(), null));
				} else if (ecrfFieldStatusEntryDao.getCount(ecrf.getId(), visitId) > 0) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VISIT_WITH_STATUS_ENTRIES,
							CommonUtil.getEcrfVisitName(ecrf.getName(), visit.getToken(), ecrf.getVisits().size(), null));
				} else {
					ProbandListEntry listEntry = ecrfStatusEntry.getListEntry();
					listEntry.removeEcrfStatusEntries(ecrfStatusEntry);
					ecrf.removeEcrfStatusEntries(ecrfStatusEntry);
					ServiceUtil.removeEcrfStatusEntry(ecrfStatusEntry, true,
							signatureDao, ecrfStatusEntryDao, notificationDao, notificationRecipientDao);
				}
			}
			ecrf.removeVisits(visit);
			CoreUtil.modifyVersion(ecrf, ecrf.getVersion(), now, user);
			ecrfDao.update(ecrf);
			ECRFOutVO ecrfVO = ecrfDao.toECRFOutVO(ecrf);
			ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.VISIT_DELETED_ECRF_UPDATED, ecrfVO, original, journalEntryDao);
		}
		visit.getEcrfs().clear();
		// inquiries: the visit is detached, unless there are values for it. value saves hold the locks of the input fields:
		InquiryDao inquiryDao = this.getInquiryDao();
		InquiryValueDao inquiryValueDao = this.getInquiryValueDao();
		ArrayList<Inquiry> inquiries = new ArrayList<Inquiry>(visit.getInquiries());
		ArrayList<InputField> inquiryInputFields = new ArrayList<InputField>(inquiries.size());
		Iterator<Inquiry> inquiriesIt = inquiries.iterator();
		while (inquiriesIt.hasNext()) {
			inquiryInputFields.add(inquiriesIt.next().getField());
		}
		ServiceUtil.lockInputFields(inquiryInputFields, this.getInputFieldDao());
		inquiriesIt = inquiries.iterator();
		while (inquiriesIt.hasNext()) {
			Inquiry inquiry = inquiriesIt.next();
			InquiryOutVO original = inquiryDao.toInquiryOutVO(inquiry);
			if (inquiryValueDao.getCountByInquiryVisit(inquiry.getId(), visitId) > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INQUIRY_VISIT_WITH_VALUES, original.getUniqueName(), visit.getTitle());
			}
			inquiry.removeVisits(visit);
			CoreUtil.modifyVersion(inquiry, inquiry.getVersion(), now, user);
			inquiryDao.update(inquiry);
			InquiryOutVO inquiryVO = inquiryDao.toInquiryOutVO(inquiry);
			ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.INQUIRY_UPDATED, inquiryVO, original, journalEntryDao);
		}
		visit.getInquiries().clear();
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		DutyRosterTurnDao dutyRosterTurnDao = this.getDutyRosterTurnDao();
		MassMailDao massMailDao = this.getMassMailDao();
		HashSet<Long> visitScheduleItemIds = new HashSet<Long>();
		Iterator<VisitScheduleItem> visitScheduleItemsIt = visit.getVisitScheduleItems().iterator();
		while (visitScheduleItemsIt.hasNext()) {
			visitScheduleItemIds.add(visitScheduleItemsIt.next().getId());
		}
		Iterator<MassMail> massMailsIt = massMailDao.findByVisitScheduleItemsLocked(visitScheduleItemIds, null).iterator();
		while (massMailsIt.hasNext()) {
			MassMail massMail = massMailsIt.next();
			massMailDao.lock(massMail, LockMode.PESSIMISTIC_WRITE);
			MassMailOutVO original = massMailDao.toMassMailOutVO(massMail);
			visitScheduleItemsIt = visit.getVisitScheduleItems().iterator();
			while (visitScheduleItemsIt.hasNext()) {
				massMail.removeVisitScheduleItems(visitScheduleItemsIt.next());
			}
			CoreUtil.modifyVersion(massMail, massMail.getVersion(), now, user);
			massMailDao.update(massMail);
			MassMailOutVO massMailVO = massMailDao.toMassMailOutVO(massMail);
			logSystemMessage(massMail, result.getTrial(), now, user, SystemMessageCodes.VISIT_DELETED_MASS_MAIL_UPDATED, massMailVO, original, journalEntryDao);
		}
		ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
		visitScheduleItemsIt = visit.getVisitScheduleItems().iterator();
		while (visitScheduleItemsIt.hasNext()) {
			VisitScheduleItem visitScheduleItem = visitScheduleItemsIt.next();
			VisitScheduleItemOutVO visitScheduleItemVO = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
			ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.VISIT_DELETED_VISIT_SCHEDULE_ITEM_DELETED, visitScheduleItemVO, null,
					journalEntryDao);
			ServiceUtil.removeNotifications(visitScheduleItem.getNotifications(), notificationDao, notificationRecipientDao);
			visitScheduleItem.setVisit(null);
			Iterator<DutyRosterTurn> dutyRosterTurnsIt = visitScheduleItem.getDutyRosterTurns().iterator();
			while (dutyRosterTurnsIt.hasNext()) {
				DutyRosterTurn dutyRosterTurn = dutyRosterTurnsIt.next();
				dutyRosterTurn.setVisitScheduleItem(null);
				CoreUtil.modifyVersion(dutyRosterTurn, dutyRosterTurn.getVersion(), now, user);
				dutyRosterTurnDao.update(dutyRosterTurn);
			}
			visitScheduleItem.getDutyRosterTurns().clear();
			visitScheduleItem.getMassMails().clear();
			visitScheduleItem.setTrial(null);
			Iterator<ProbandListStatusEntry> probandListStatusEntriesIt = visitScheduleItem.getProbandListStatusEntries().iterator();
			while (probandListStatusEntriesIt.hasNext()) {
				ProbandListStatusEntry probandListStatusEntry = probandListStatusEntriesIt.next();
				probandListStatusEntry.removeVisitScheduleItems(visitScheduleItem);
				CoreUtil.modifyVersion(probandListStatusEntry, probandListStatusEntry.getVersion(), now, user);
				probandListStatusEntryDao.update(probandListStatusEntry);
			}
			visitScheduleItem.getProbandListStatusEntries().clear();
			trial.removeVisitScheduleItems(visitScheduleItem);
			visitScheduleItemDao.remove(visitScheduleItem);
		}
		visit.getVisitScheduleItems().clear();
		trial.removeVisits(visit);
		visit.setTrial(null);
		visitDao.remove(visit);
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.VISIT_DELETED, result, null, journalEntryDao);
		return result;
	}

	@Override
	protected VisitScheduleItemOutVO handleDeleteVisitScheduleItem(
			AuthenticationVO auth, Long visitScheduleItemId) throws Exception {
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		VisitScheduleItem visitScheduleItem = CheckIDUtil.checkVisitScheduleItemId(visitScheduleItemId, visitScheduleItemDao);
		Trial trial = visitScheduleItem.getTrial();
		ServiceUtil.checkTrialLocked(trial);
		ProbandGroup group = visitScheduleItem.getGroup();
		Visit visit = visitScheduleItem.getVisit();
		ProbandListEntryTag startTag = visitScheduleItem.getStartTag();
		ProbandListEntryTag stopTag = visitScheduleItem.getStopTag();
		VisitScheduleItemOutVO result = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ServiceUtil.removeFromInverseCollection(trial.getVisitScheduleItems(), visitScheduleItem);
		visitScheduleItem.setTrial(null);
		if (group != null) {
			ServiceUtil.removeFromInverseCollection(group.getVisitScheduleItems(), visitScheduleItem);
			visitScheduleItem.setGroup(null);
		}
		if (visit != null) {
			ServiceUtil.removeFromInverseCollection(visit.getVisitScheduleItems(), visitScheduleItem);
			visitScheduleItem.setVisit(null);
		}
		if (startTag != null) {
			ServiceUtil.removeFromInverseCollection(startTag.getStartDates(), visitScheduleItem);
			visitScheduleItem.setStartTag(null);
		}
		if (stopTag != null) {
			ServiceUtil.removeFromInverseCollection(stopTag.getStopDates(), visitScheduleItem);
			visitScheduleItem.setStopTag(null);
		}
		MassMailDao massMailDao = this.getMassMailDao();
		Iterator<MassMail> massMailsIt = visitScheduleItem.getMassMails().iterator();
		while (massMailsIt.hasNext()) {
			MassMail massMail = massMailsIt.next();
			massMailDao.lock(massMail, LockMode.PESSIMISTIC_WRITE);
			MassMailOutVO original = massMailDao.toMassMailOutVO(massMail);
			massMail.removeVisitScheduleItems(visitScheduleItem);
			CoreUtil.modifyVersion(massMail, massMail.getVersion(), now, user);
			massMailDao.update(massMail);
			MassMailOutVO massMailVO = massMailDao.toMassMailOutVO(massMail);
			logSystemMessage(massMail, result.getTrial(), now, user, SystemMessageCodes.VISIT_SCHEDULE_ITEM_DELETED_MASS_MAIL_UPDATED, massMailVO, original,
					this.getJournalEntryDao());
		}
		visitScheduleItem.getMassMails().clear();
		ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
		Iterator<ProbandListStatusEntry> probandListStatusEntriesIt = visitScheduleItem.getProbandListStatusEntries().iterator();
		while (probandListStatusEntriesIt.hasNext()) {
			ProbandListStatusEntry probandListStatusEntry = probandListStatusEntriesIt.next();
			probandListStatusEntry.removeVisitScheduleItems(visitScheduleItem);
			CoreUtil.modifyVersion(probandListStatusEntry, probandListStatusEntry.getVersion(), now, user);
			probandListStatusEntryDao.update(probandListStatusEntry);
		}
		visitScheduleItem.getProbandListStatusEntries().clear();
		DutyRosterTurnDao dutyRosterTurnDao = this.getDutyRosterTurnDao();
		Iterator<DutyRosterTurn> dutyRosterTurnsIt = visitScheduleItem.getDutyRosterTurns().iterator();
		while (dutyRosterTurnsIt.hasNext()) {
			DutyRosterTurn dutyRosterTurn = dutyRosterTurnsIt.next();
			dutyRosterTurn.setVisitScheduleItem(null);
			CoreUtil.modifyVersion(dutyRosterTurn, dutyRosterTurn.getVersion(), now, user);
			dutyRosterTurnDao.update(dutyRosterTurn);
		}
		visitScheduleItem.getDutyRosterTurns().clear();
		ServiceUtil.removeNotifications(visitScheduleItem.getNotifications(), this.getNotificationDao(), this.getNotificationRecipientDao());
		visitScheduleItemDao.remove(visitScheduleItem);
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.VISIT_SCHEDULE_ITEM_DELETED, result, null, this.getJournalEntryDao());
		return result;
	}

	/**
	 * A repeatable eCRF is entered several times per subject (and visit), the entries are numbered by the repeat index (0, 1, ..).
	 * Any other eCRF has no repeat index.
	 *
	 * @param required
	 *            one entry is addressed (false: no repeat index means all entries)
	 */
	private static void checkEcrfRepeatIndex(ECRF ecrf, Long repeatIndex, boolean required) throws ServiceException {
		if (ecrf.isRepeatable()) {
			if (repeatIndex == null) {
				if (required) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_REPEAT_INDEX_REQUIRED, ecrf.getName());
				}
			} else if (repeatIndex.longValue() < 0l) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_REPEAT_INDEX_INVALID, repeatIndex.toString());
			}
		} else if (repeatIndex != null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_NOT_REPEATABLE, ecrf.getName());
		}
	}

	private static void checkEcrfVisit(ECRF ecrf, Visit visit) throws ServiceException {
		if (visit != null) {
			if (!ecrf.getVisits().contains(visit)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_VISIT_FOR_ECRF);
			}
		} else {
			if (ecrf.getVisits().size() > 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.INVALID_VISIT_FOR_ECRF);
			}
		}
	}

	/**
	 * The changes of the localization texts applied by the eCRF fields of a trial or eCRF, computed from the
	 * revisions: one row per changed key and eCRF field (and property) that applies it, oldest first.
	 */
	private ArrayList<ECRFFieldL10nTextChangeVO> getEcrfFieldL10nTextChanges(Long trialId, Long ecrfId, Long settingsDepartmentId) throws Exception {
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		HashMap<TextBundle, HashMap<String, ArrayList<Object[]>>> scope = new HashMap<TextBundle, HashMap<String, ArrayList<Object[]>>>();
		Iterator<ECRFField> ecrfFieldsIt = ecrfFieldDao.findByTrialEcrfSeriesJs(trialId, ecrfId, true, null, null, null).iterator();
		while (ecrfFieldsIt.hasNext()) {
			ECRFField ecrfField = ecrfFieldsIt.next();
			Iterator<InputFieldL10nKeyUsage> keysIt = InputFieldL10nKeyUsage.getKeys(ecrfField).iterator();
			while (keysIt.hasNext()) {
				InputFieldL10nKeyUsage key = keysIt.next();
				HashMap<String, ArrayList<Object[]>> bundleKeys = scope.get(key.getBundle());
				if (bundleKeys == null) {
					bundleKeys = new HashMap<String, ArrayList<Object[]>>();
					scope.put(key.getBundle(), bundleKeys);
				}
				ArrayList<Object[]> usages = bundleKeys.get(key.getKey());
				if (usages == null) {
					usages = new ArrayList<Object[]>();
					bundleKeys.put(key.getKey(), usages);
				}
				usages.add(new Object[] { ecrfField, key });
			}
		}
		ArrayList<ECRFFieldL10nTextChangeVO> result = new ArrayList<ECRFFieldL10nTextChangeVO>();
		HashMap<Long, ECRFFieldOutVO> ecrfFieldVOs = new HashMap<Long, ECRFFieldOutVO>();
		HashMap<Long, ECRFOutVO> ecrfVOs = new HashMap<Long, ECRFOutVO>();
		HashMap<Long, UserOutVO> userVOs = new HashMap<Long, UserOutVO>();
		HashMap<Long, InputFieldSelectionSetValueOutVO> selectionSetValueVOs = new HashMap<Long, InputFieldSelectionSetValueOutVO>();
		BundleTextDao bundleTextDao = this.getBundleTextDao();
		Iterator<Entry<TextBundle, HashMap<String, ArrayList<Object[]>>>> scopeIt = scope.entrySet().iterator();
		while (scopeIt.hasNext()) {
			Entry<TextBundle, HashMap<String, ArrayList<Object[]>>> bundleKeys = scopeIt.next();
			String locale = null;
			Map<String, String> previousEntries = new HashMap<String, String>();
			Iterator<BundleText> revisionsIt = bundleTextDao.findRevisions(bundleKeys.getKey(), null, null).iterator(); // by locale, version
			while (revisionsIt.hasNext()) {
				BundleText revision = revisionsIt.next();
				if (!revision.getLocale().equals(locale)) {
					locale = revision.getLocale();
					previousEntries = new HashMap<String, String>();
				}
				LinkedHashMap<String, String> entries = InputFieldL10nTextUtil.parse(revision.getText());
				Iterator<Entry<String, InputFieldL10nTextUtil.Change>> changesIt = InputFieldL10nTextUtil.diff(previousEntries, entries).entrySet().iterator();
				while (changesIt.hasNext()) {
					Entry<String, InputFieldL10nTextUtil.Change> change = changesIt.next();
					ArrayList<Object[]> usages = bundleKeys.getValue().get(change.getKey());
					if (usages != null) {
						Iterator<Object[]> usagesIt = usages.iterator();
						HashSet<Long> sectionEcrfIds = new HashSet<Long>();
						while (usagesIt.hasNext()) {
							Object[] usage = usagesIt.next();
							ECRFField ecrfField = (ECRFField) usage[0];
							InputFieldL10nKeyUsage key = (InputFieldL10nKeyUsage) usage[1];
							ECRFFieldL10nTextChangeVO row = new ECRFFieldL10nTextChangeVO();
							ECRFOutVO ecrfVO = ecrfVOs.get(ecrfField.getEcrf().getId());
							if (ecrfVO == null) {
								ecrfVO = this.getECRFDao().toECRFOutVO(ecrfField.getEcrf());
								ecrfVOs.put(ecrfField.getEcrf().getId(), ecrfVO);
							}
							row.setEcrf(ecrfVO);
							row.setSection(ecrfField.getSection());
							if (InputFieldL10nTarget.ECRF_FIELD_SECTION.equals(key.getTarget())) {
								// a section change is listed once per eCRF, without a field:
								if (!sectionEcrfIds.add(ecrfVO.getId())) {
									continue;
								}
							} else {
								ECRFFieldOutVO ecrfFieldVO = ecrfFieldVOs.get(ecrfField.getId());
								if (ecrfFieldVO == null) {
									ecrfFieldVO = ecrfFieldDao.toECRFFieldOutVO(ecrfField);
									ecrfFieldVOs.put(ecrfField.getId(), ecrfFieldVO);
								}
								row.setEcrfField(ecrfFieldVO);
							}
							if (key.getSelectionSetValue() != null) {
								InputFieldSelectionSetValueOutVO selectionSetValueVO = selectionSetValueVOs.get(key.getSelectionSetValue().getId());
								if (selectionSetValueVO == null) {
									selectionSetValueVO = this.getInputFieldSelectionSetValueDao().toInputFieldSelectionSetValueOutVO(key.getSelectionSetValue());
									selectionSetValueVOs.put(key.getSelectionSetValue().getId(), selectionSetValueVO);
								}
								row.setSelectionSetValue(selectionSetValueVO);
							}
							row.setTarget(L10nUtil.createInputFieldL10nTargetVO(Locales.USER, key.getTarget()));
							row.setBundle(bundleKeys.getKey());
							row.setLocale(CommonUtil.isEmptyString(revision.getLocale())
									? L10nUtil.getAuditTrailExcelLabel(Locales.USER, settingsDepartmentId, AuditTrailExcelLabelCodes.L10N_TEXT_CHANGES_DEFAULT_LOCALE, ExcelUtil.DEFAULT_LABEL)
									: revision.getLocale());
							row.setL10nKey(change.getKey());
							row.setOldText(change.getValue().getOldValue());
							row.setNewText(change.getValue().getNewValue());
							row.setModifiedTimestamp(revision.getModifiedTimestamp());
							UserOutVO userVO = userVOs.get(revision.getModifiedUser().getId());
							if (userVO == null) {
								userVO = this.getUserDao().toUserOutVO(revision.getModifiedUser());
								userVOs.put(revision.getModifiedUser().getId(), userVO);
							}
							row.setModifiedUser(userVO);
							result.add(row);
						}
					}
				}
				previousEntries = entries;
			}
		}
		Collections.sort(result, new Comparator<ECRFFieldL10nTextChangeVO>() {

			@Override
			public int compare(ECRFFieldL10nTextChangeVO a, ECRFFieldL10nTextChangeVO b) {
				return a.getModifiedTimestamp().compareTo(b.getModifiedTimestamp());
			}
		});
		return result;
	}

	@Override
	protected AuditTrailExcelVO handleExportAuditTrail(
			AuthenticationVO auth, Long trialId, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = null;
		TrialOutVO trialVO = null;
		if (trialId != null) {
			trial = CheckIDUtil.checkTrialId(trialId, trialDao);
			trialVO = trialDao.toTrialOutVO(trial);
		}
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry listEntry = null;
		ProbandListEntryOutVO listEntryVO = null;
		if (probandListEntryId != null) {
			listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao);
			listEntryVO = probandListEntryDao.toProbandListEntryOutVO(listEntry);
			trial = listEntry.getTrial();
			trialVO = listEntryVO.getTrial();
		}
		ECRFDao ecrfDao = this.getECRFDao();
		ECRF ecrf = null;
		ECRFOutVO ecrfVO = null;
		VisitOutVO visitVO = null;
		if (ecrfId != null) {
			ecrf = CheckIDUtil.checkEcrfId(ecrfId, ecrfDao);
			ecrfVO = ecrfDao.toECRFOutVO(ecrf);
			trial = ecrf.getTrial();
			trialVO = ecrfVO.getTrial();
			Visit visit = null;
			if (visitId != null) {
				visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
				visitVO = this.getVisitDao().toVisitOutVO(visit);
			}
			checkEcrfVisit(ecrf, visit);
			checkEcrfRepeatIndex(ecrf, repeatIndex, false);
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_ID_NOT_NULL);
			}
		}
		boolean passDecryption = CoreUtil.isPassDecryption();
		// the settings and labels of the trial's department apply:
		Long settingsDepartmentId = trial != null ? trial.getDepartment().getId() : null;
		ECRFFieldStatusQueue[] queues = Settings.getEcrfFieldStatusQueueList(AuditTrailExcelSettingCodes.ECRF_FIELD_STATUS_QUEUES, Bundle.AUDIT_TRAIL_EXCEL, settingsDepartmentId,
				AuditTrailExcelDefaultSettings.ECRF_FIELD_STATUS_QUEUES).toArray(new ECRFFieldStatusQueue[0]);
		AuditTrailExcelWriter writer = ExcelWriterFactory.createAuditTrailExcelWriter(settingsDepartmentId, !passDecryption, queues);
		writer.setTrial(trialVO);
		writer.setListEntry(listEntryVO);
		writer.setEcrf(ecrfVO);
		writer.setVisit(visitVO);
		writer.setRepeatIndex(repeatIndex);
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		Collection fieldValues = ecrfFieldValueDao.getLog(trialId, probandListEntryId, ecrfId, visitId, repeatIndex, true, null);
		ArrayList<ECRFFieldValueOutVO> fieldValueVOs = new ArrayList<ECRFFieldValueOutVO>(fieldValues.size());
		Iterator<ECRFFieldValue> fieldValuesIt = fieldValues.iterator();
		while (fieldValuesIt.hasNext()) {
			ECRFFieldValueOutVO fieldValueVO = ecrfFieldValueDao.toECRFFieldValueOutVO(fieldValuesIt.next());
			if (CommonUtil.HTML_AUDIT_TRAIL_CHANGE_COMMENTS) {
				fieldValueVO.setChangeComment(diff_match_patch.prettyHtmlToUnicode(fieldValueVO.getChangeComment()));
			}
			fieldValueVOs.add(fieldValueVO);
		}
		writer.setFieldValueVOs(fieldValueVOs);
		ArrayList<ECRFProgressVO> ecrfProgressVOs = new ArrayList<ECRFProgressVO>();
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		Iterator<ProbandListEntry> listEntriesIt = probandListEntryDao
				.findByTrialProbandSorted(trial != null ? trial.getId() : null, listEntry != null ? listEntry.getProband().getId() : null)
				.iterator();
		while (listEntriesIt.hasNext()) {
			listEntry = listEntriesIt.next();
			if (ecrfStatusEntryDao.getCount(listEntry.getId(), null, null, null, null, null, null, null) > 0l) {
				ecrfProgressVOs.addAll(createEcrfProgessSummary(probandListEntryDao.toProbandListEntryOutVO(listEntry),
						true, false, false, true, null, null).getEcrfs());
			}
		}
		writer.setEcrfProgressVOs(ecrfProgressVOs);
		writer.setL10nTextChangeVOs(getEcrfFieldL10nTextChanges(trial != null ? trial.getId() : null, ecrfId, settingsDepartmentId));
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		for (int i = 0; i < queues.length; i++) {
			Collection statusEntries = ecrfFieldStatusEntryDao.getLog(queues[i], trialId, null, probandListEntryId, ecrfId, visitId, repeatIndex, false, true, null);
			ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVOCollection(statusEntries);
			writer.setFieldStatusVOs(queues[i], statusEntries);
		}
		User user = CoreUtil.getUser();
		writer.getExcelVO().setRequestingUser(this.getUserDao().toUserOutVO(user));
		(new ExcelExporter(writer, writer)).write();
		AuditTrailExcelVO result = writer.getExcelVO();
		ServiceUtil.logSystemMessage(trial, result.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), user, SystemMessageCodes.AUDIT_TRAIL_EXPORTED, result,
				null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected ProbandListExcelVO handleExportProbandList(
			AuthenticationVO auth, Long trialId, Long departmentId, ProbandListStatusLogLevel logLevel) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		TrialOutVO trialVO = trialDao.toTrialOutVO(trial);
		boolean passDecryption = CoreUtil.isPassDecryption();
		// the settings and labels of the trial's department apply (departmentId is the filter for the probands):
		Long settingsDepartmentId = trial.getDepartment().getId();
		ProbandListExcelWriter writer = ExcelWriterFactory.createProbandListExcelWriter(settingsDepartmentId, logLevel, !passDecryption);
		writer.setTrial(trialVO);
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		Collection probandListEntries = probandListEntryDao.getProbandList(trialId, departmentId, logLevel, false);
		boolean showProbandListEntryTags;
		boolean showAllProbandListEntryTags;
		boolean showAllProbandListEntryTagDates;
		boolean showInquiries;
		boolean showAllInquiries;
		boolean showAllInquiryDates;
		boolean showAddresses;
		boolean showContactDetails;
		boolean showTags;
		boolean showEnrollmentStatusLog;
		boolean aggregateAddresses;
		boolean aggregateContactDetails;
		boolean showICDate;
		boolean showICAge;
		boolean showScreeningDate;
		boolean showScreeningReason;
		boolean showVisitScheduleAppointmentsStart;
		boolean showVisitScheduleAppointmentsStop;
		boolean showVisitScheduleAppointmentsStartStop;
		Boolean visitScheduleAppointmentsInternal;
		ExcelCellFormat rowCellFormat;
		if (logLevel != null) {
			switch (logLevel) {
				case ENROLLMENT:
					showProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTagDates = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId, ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES);
					showInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_INQUIRIES);
					showAllInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_ALL_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_ALL_INQUIRIES);
					showAllInquiryDates = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_ALL_INQUIRY_DATES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_ALL_INQUIRY_DATES);
					showAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_ADDRESSES);
					showContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_CONTACT_DETAILS);
					showTags = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_TAGS);
					showEnrollmentStatusLog = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_ENROLLMENT_STATUS_LOG, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_ENROLLMENT_STATUS_LOG);
					aggregateAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_AGGREGATE_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_AGGREGATE_ADDRESSES);
					aggregateContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_AGGREGATE_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_AGGREGATE_CONTACT_DETAILS);
					showICDate = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_IC_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_IC_DATE);
					showICAge = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_IC_AGE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_IC_AGE);
					showScreeningDate = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_SCREENING_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_SCREENING_DATE);
					showScreeningReason = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_SCREENING_REASON, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_SCREENING_REASON);
					rowCellFormat = Settings.getExcelCellFormat(ProbandListExcelSettingCodes.ENROLLMENT_LOG_ROW_FORMAT, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_ROW_FORMAT);
					showVisitScheduleAppointmentsStart = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START);
					showVisitScheduleAppointmentsStop = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP);
					showVisitScheduleAppointmentsStartStop = Settings.getBoolean(ProbandListExcelSettingCodes.ENROLLMENT_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
					visitScheduleAppointmentsInternal = Settings.getBooleanNullable(ProbandListExcelSettingCodes.ENROLLMENT_LOG_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.ENROLLMENT_LOG_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL);
					break;
				case SCREENING:
					showProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTagDates = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId, ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES);
					showInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_INQUIRIES);
					showAllInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_ALL_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_ALL_INQUIRIES);
					showAllInquiryDates = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_ALL_INQUIRY_DATES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_ALL_INQUIRY_DATES);
					showAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_ADDRESSES);
					showContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_CONTACT_DETAILS);
					showTags = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_TAGS);
					showEnrollmentStatusLog = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_ENROLLMENT_STATUS_LOG, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_ENROLLMENT_STATUS_LOG);
					aggregateAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_AGGREGATE_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_AGGREGATE_ADDRESSES);
					aggregateContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_AGGREGATE_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_AGGREGATE_CONTACT_DETAILS);
					showICDate = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_IC_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_IC_DATE);
					showICAge = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_IC_AGE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_IC_AGE);
					showScreeningDate = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_SCREENING_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_SCREENING_DATE);
					showScreeningReason = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_SCREENING_REASON, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_SCREENING_REASON);
					rowCellFormat = Settings.getExcelCellFormat(ProbandListExcelSettingCodes.SCREENING_LOG_ROW_FORMAT, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_ROW_FORMAT);
					showVisitScheduleAppointmentsStart = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START);
					showVisitScheduleAppointmentsStop = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP);
					showVisitScheduleAppointmentsStartStop = Settings.getBoolean(ProbandListExcelSettingCodes.SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
					visitScheduleAppointmentsInternal = Settings.getBooleanNullable(ProbandListExcelSettingCodes.SCREENING_LOG_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SCREENING_LOG_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL);
					break;
				case PRE_SCREENING:
					showProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTagDates = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId, ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES);
					showInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_INQUIRIES);
					showAllInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_ALL_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_ALL_INQUIRIES);
					showAllInquiryDates = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_ALL_INQUIRY_DATES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_ALL_INQUIRY_DATES);
					showAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_ADDRESSES);
					showContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_CONTACT_DETAILS);
					showTags = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_TAGS);
					showEnrollmentStatusLog = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_ENROLLMENT_STATUS_LOG, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_ENROLLMENT_STATUS_LOG);
					aggregateAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_AGGREGATE_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_AGGREGATE_ADDRESSES);
					aggregateContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_AGGREGATE_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_AGGREGATE_CONTACT_DETAILS);
					showICDate = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_IC_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_IC_DATE);
					showICAge = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_IC_AGE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_IC_AGE);
					showScreeningDate = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_SCREENING_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_SCREENING_DATE);
					showScreeningReason = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_SCREENING_REASON, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_SCREENING_REASON);
					rowCellFormat = Settings.getExcelCellFormat(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_ROW_FORMAT, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_ROW_FORMAT);
					showVisitScheduleAppointmentsStart = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START);
					showVisitScheduleAppointmentsStop = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP);
					showVisitScheduleAppointmentsStartStop = Settings.getBoolean(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
					visitScheduleAppointmentsInternal = Settings.getBooleanNullable(ProbandListExcelSettingCodes.PRE_SCREENING_LOG_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PRE_SCREENING_LOG_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL);
					break;
				case SICL:
					showProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTagDates = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES);
					showInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_INQUIRIES);
					showAllInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_ALL_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_ALL_INQUIRIES);
					showAllInquiryDates = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_ALL_INQUIRY_DATES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_ALL_INQUIRY_DATES);
					showAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_ADDRESSES);
					showContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_CONTACT_DETAILS);
					showTags = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId, ProbandListExcelDefaultSettings.SICL_SHOW_TAGS);
					showEnrollmentStatusLog = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_ENROLLMENT_STATUS_LOG, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_ENROLLMENT_STATUS_LOG);
					aggregateAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_AGGREGATE_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_AGGREGATE_ADDRESSES);
					aggregateContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_AGGREGATE_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_AGGREGATE_CONTACT_DETAILS);
					showICDate = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_IC_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId, ProbandListExcelDefaultSettings.SICL_SHOW_IC_DATE);
					showICAge = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_IC_AGE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId, ProbandListExcelDefaultSettings.SICL_SHOW_IC_AGE);
					showScreeningDate = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_SCREENING_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_SCREENING_DATE);
					showScreeningReason = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_SCREENING_REASON, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_SCREENING_REASON);
					rowCellFormat = Settings.getExcelCellFormat(ProbandListExcelSettingCodes.SICL_ROW_FORMAT, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_ROW_FORMAT);
					showVisitScheduleAppointmentsStart = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START);
					showVisitScheduleAppointmentsStop = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP);
					showVisitScheduleAppointmentsStartStop = Settings.getBoolean(ProbandListExcelSettingCodes.SICL_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
					visitScheduleAppointmentsInternal = Settings.getBooleanNullable(ProbandListExcelSettingCodes.SICL_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.SICL_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL);
					break;
				case PROBAND_STATUS:
					showProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS);
					showAllProbandListEntryTagDates = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES);
					showInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_INQUIRIES);
					showAllInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_ALL_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_ALL_INQUIRIES);
					showAllInquiryDates = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_ALL_INQUIRY_DATES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_ALL_INQUIRY_DATES);
					showAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_ADDRESSES);
					showContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_CONTACT_DETAILS);
					showTags = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_TAGS);
					showEnrollmentStatusLog = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_ENROLLMENT_STATUS_LOG, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_ENROLLMENT_STATUS_LOG);
					aggregateAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_AGGREGATE_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_AGGREGATE_ADDRESSES);
					aggregateContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_AGGREGATE_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_AGGREGATE_CONTACT_DETAILS);
					showICDate = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_IC_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_IC_DATE);
					showICAge = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_IC_AGE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_IC_AGE);
					showScreeningDate = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_SCREENING_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_SCREENING_DATE);
					showScreeningReason = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_SCREENING_REASON, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_SCREENING_REASON);
					rowCellFormat = Settings.getExcelCellFormat(ProbandListExcelSettingCodes.PROBAND_STATUS_ROW_FORMAT, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_ROW_FORMAT);
					showVisitScheduleAppointmentsStart = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START);
					showVisitScheduleAppointmentsStop = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP);
					showVisitScheduleAppointmentsStartStop = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_STATUS_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
					visitScheduleAppointmentsInternal = Settings.getBooleanNullable(ProbandListExcelSettingCodes.PROBAND_STATUS_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL,
							Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
							ProbandListExcelDefaultSettings.PROBAND_STATUS_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL);
					break;
				default:
					showProbandListEntryTags = false;
					showAllProbandListEntryTags = false;
					showAllProbandListEntryTagDates = showAllProbandListEntryTags;
					showInquiries = false;
					showAllInquiries = false;
					showAllInquiryDates = showAllInquiries;
					showAddresses = false;
					showContactDetails = false;
					showTags = false;
					showEnrollmentStatusLog = false;
					aggregateAddresses = false;
					aggregateContactDetails = false;
					showICDate = false;
					showICAge = false;
					showScreeningDate = false;
					showScreeningReason = false;
					rowCellFormat = null;
					showVisitScheduleAppointmentsStart = false;
					showVisitScheduleAppointmentsStop = false;
					showVisitScheduleAppointmentsStartStop = false;
					visitScheduleAppointmentsInternal = null;
					break;
			}
		} else {
			showProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_PROBAND_LIST_ENTRY_TAGS);
			showAllProbandListEntryTags = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_ALL_PROBAND_LIST_ENTRY_TAGS);
			showAllProbandListEntryTagDates = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_ALL_PROBAND_LIST_ENTRY_TAG_DATES);
			showInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_INQUIRIES);
			showAllInquiries = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_ALL_INQUIRIES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_ALL_INQUIRIES);
			showAllInquiryDates = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_ALL_INQUIRY_DATES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_ALL_INQUIRY_DATES);
			showAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_ADDRESSES);
			showContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_CONTACT_DETAILS);
			showTags = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_TAGS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId, ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_TAGS);
			showEnrollmentStatusLog = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_ENROLLMENT_STATUS_LOG, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_ENROLLMENT_STATUS_LOG);
			aggregateAddresses = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_AGGREGATE_ADDRESSES, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_AGGREGATE_ADDRESSES);
			aggregateContactDetails = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_AGGREGATE_CONTACT_DETAILS, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_AGGREGATE_CONTACT_DETAILS);
			showICDate = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_IC_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_IC_DATE);
			showICAge = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_IC_AGE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_IC_AGE);
			showScreeningDate = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_SCREENING_DATE, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_SCREENING_DATE);
			showScreeningReason = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_SCREENING_REASON, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_SCREENING_REASON);
			rowCellFormat = Settings.getExcelCellFormat(ProbandListExcelSettingCodes.PROBAND_LIST_ROW_FORMAT, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_ROW_FORMAT);
			showVisitScheduleAppointmentsStart = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START);
			showVisitScheduleAppointmentsStop = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP, Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_VISIT_SCHEDULE_APPOINTMENTS_STOP);
			showVisitScheduleAppointmentsStartStop = Settings.getBoolean(ProbandListExcelSettingCodes.PROBAND_LIST_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP,
					Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_SHOW_VISIT_SCHEDULE_APPOINTMENTS_START_STOP);
			visitScheduleAppointmentsInternal = Settings.getBooleanNullable(ProbandListExcelSettingCodes.PROBAND_LIST_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL,
					Bundle.PROBAND_LIST_EXCEL, settingsDepartmentId,
					ProbandListExcelDefaultSettings.PROBAND_LIST_VISIT_SCHEDULE_APPOINTMENTS_INTERNAL);
		}
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		Collection listEntryTags = showProbandListEntryTags ? probandListEntryTagDao.findByTrialExcelEcrfStratificationProbandSorted(trialId, showAllProbandListEntryTags
				|| showAllProbandListEntryTagDates ? null : true, null, null, null) : new ArrayList();
		probandListEntryTagDao.toProbandListEntryTagOutVOCollection(listEntryTags);
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		Collection visitScheduleItems = (showVisitScheduleAppointmentsStart || showVisitScheduleAppointmentsStop || showVisitScheduleAppointmentsStartStop)
				? visitScheduleItemDao.findByTrialGroupVisitProbandTravel(trialId,
						null,
						null,
						null, null, visitScheduleAppointmentsInternal, false, null)
				: new ArrayList();
		visitScheduleItemDao.toVisitScheduleItemOutVOCollection(visitScheduleItems);
		Collections.sort((List<VisitScheduleItemOutVO>) visitScheduleItems, new VisitScheduleItemOutVOComparator(false));
		InquiryDao inquiryDao = this.getInquiryDao();
		Collection inquiries = showInquiries ? inquiryDao.findByTrialActiveExcelProbandSorted(trialId, null, null, showAllInquiries || showAllInquiryDates ? null : true, null)
				: new ArrayList();
		inquiryDao.toInquiryOutVOCollection(inquiries);
		AddressTypeDao addressTypeDao = this.getAddressTypeDao();
		Collection addressTypes = showAddresses ? addressTypeDao.findByStaffProbandAnimalId(null, trialVO.getType().getPerson() ? true : null,
				!trialVO.getType().getPerson() ? true : null, null) : new ArrayList();
		addressTypeDao.toAddressTypeVOCollection(addressTypes);
		ContactDetailTypeDao contactDetailTypeDao = this.getContactDetailTypeDao();
		Collection contactDetailTypes = showContactDetails ? contactDetailTypeDao.findByStaffProbandAnimalId(null, trialVO.getType().getPerson() ? true : null, !trialVO.getType()
				.getPerson() ? true : null, null) : new ArrayList();
		contactDetailTypeDao.toContactDetailTypeVOCollection(contactDetailTypes);
		ProbandTagDao probandTagDao = this.getProbandTagDao();
		Collection probandTags = showTags ? probandTagDao.findByPersonAnimalIdExcel(trialVO.getType().getPerson() ? true : null, !trialVO.getType().getPerson() ? true : null,
				null, true) : new ArrayList();
		probandTagDao.toProbandTagVOCollection(probandTags);
		ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
		ProbandListStatusEntryOutVOComparator probandListStatusEntryOutVOComparator = new ProbandListStatusEntryOutVOComparator();
		ArrayList<String> distinctColumnNames;
		if (passDecryption) {
			distinctColumnNames = new ArrayList<String>(2 * listEntryTags.size() + 2 * inquiries.size() + 3 * visitScheduleItems.size() +
					+(aggregateAddresses ? 3 : addressTypes.size())
					+ (aggregateContactDetails ? 2 : contactDetailTypes.size())
					+ probandTags.size()
					+ (showEnrollmentStatusLog ? 1 : 0)
					+ (showICAge ? 1 : 0)
					+ (showScreeningDate ? 1 : 0)
					+ (showScreeningReason ? 1 : 0));
			if (showICDate) {
				distinctColumnNames.add(ProbandListExcelWriter.getICDateColumnName(settingsDepartmentId));
			}
			if (showICAge) {
				distinctColumnNames.add(ProbandListExcelWriter.getICAgeColumnName(settingsDepartmentId));
			}
			if (showScreeningDate) {
				distinctColumnNames.add(ProbandListExcelWriter.getScreeningDateColumnName(settingsDepartmentId));
			}
			if (showScreeningReason) {
				distinctColumnNames.add(ProbandListExcelWriter.getScreeningReasonColumnName(settingsDepartmentId));
			}
			if (showEnrollmentStatusLog) {
				distinctColumnNames.add(ProbandListExcelWriter.getEnrollmentStatusLogColumnName(settingsDepartmentId));
			}
			Iterator<ProbandTagVO> probandTagsIt = probandTags.iterator();
			while (probandTagsIt.hasNext()) {
				distinctColumnNames.add(probandTagsIt.next().getName());
			}
			if (aggregateAddresses) {
				distinctColumnNames.add(ProbandListExcelWriter.getStreetsColumnName(settingsDepartmentId));
				distinctColumnNames.add(ProbandListExcelWriter.getZipCodesColumnName(settingsDepartmentId));
				distinctColumnNames.add(ProbandListExcelWriter.getCityNamesColumnName(settingsDepartmentId));
			} else {
				Iterator<AddressTypeVO> addressTypesIt = addressTypes.iterator();
				while (addressTypesIt.hasNext()) {
					distinctColumnNames.add(addressTypesIt.next().getName());
				}
			}
			if (aggregateContactDetails) {
				distinctColumnNames.add(ProbandListExcelWriter.getEmailContactDetailsColumnName(settingsDepartmentId));
				distinctColumnNames.add(ProbandListExcelWriter.getPhoneContactDetailsColumnName(settingsDepartmentId));
			} else {
				Iterator<ContactDetailTypeVO> contactDetailTypesIt = contactDetailTypes.iterator();
				while (contactDetailTypesIt.hasNext()) {
					distinctColumnNames.add(contactDetailTypesIt.next().getName());
				}
			}
		} else {
			distinctColumnNames = new ArrayList<String>(2 * listEntryTags.size() + 2 * inquiries.size() + 3 * visitScheduleItems.size());
		}
		Iterator<ProbandListEntryTagOutVO> listEntryTagsIt = listEntryTags.iterator();
		while (listEntryTagsIt.hasNext()) {
			ProbandListEntryTagOutVO tagVO = listEntryTagsIt.next();
			if (showAllProbandListEntryTags || tagVO.isExcelValue()) {
				distinctColumnNames.add(ProbandListExcelWriter.getProbandListEntryTagColumnName(settingsDepartmentId, tagVO));
				if (tagVO.getField().getUnits().size() > 0) {
					distinctColumnNames.add(ProbandListExcelWriter.getProbandListEntryTagUnitColumnName(settingsDepartmentId, tagVO));
				}
			}
			if (showAllProbandListEntryTagDates || tagVO.isExcelDate()) {
				distinctColumnNames.add(ProbandListExcelWriter.getProbandListEntryTagDateColumnName(settingsDepartmentId, tagVO));
			}
		}
		Iterator<VisitScheduleItemOutVO> visitScheduleItemsIt = visitScheduleItems.iterator();
		while (visitScheduleItemsIt.hasNext()) {
			VisitScheduleItemOutVO visitScheduleItemVO = visitScheduleItemsIt.next();
			if (showVisitScheduleAppointmentsStart) {
				distinctColumnNames.add(ProbandListExcelWriter.getVisitScheduleAppointmentsStartColumnName(settingsDepartmentId, visitScheduleItemVO));
			}
			if (showVisitScheduleAppointmentsStop) {
				distinctColumnNames.add(ProbandListExcelWriter.getVisitScheduleAppointmentsStopColumnName(settingsDepartmentId, visitScheduleItemVO));
			}
			if (showVisitScheduleAppointmentsStartStop) {
				distinctColumnNames.add(ProbandListExcelWriter.getVisitScheduleAppointmentsStartStopColumnName(settingsDepartmentId, visitScheduleItemVO));
			}
		}
		Iterator<InquiryOutVO> inquiriesIt = inquiries.iterator();
		while (inquiriesIt.hasNext()) {
			InquiryOutVO inquiryVO = inquiriesIt.next();
			// one value per visit the inquiry is assigned to, one if it has no visits:
			Iterator<VisitOutVO> inquiryVisitsIt = ServiceUtil.getInquiryVisitSlots(inquiryVO).iterator();
			while (inquiryVisitsIt.hasNext()) {
				VisitOutVO inquiryVisitVO = inquiryVisitsIt.next();
				String inquiryVisitKey = ServiceUtil.getInquiryVisitKey(inquiryVO.getId(), inquiryVisitVO != null ? inquiryVisitVO.getId() : null);
				if (showAllInquiries || inquiryVO.isExcelValue()) {
					distinctColumnNames.add(ProbandListExcelWriter.getInquiryColumnName(settingsDepartmentId, inquiryVO, inquiryVisitVO));
					if (inquiryVO.getField().getUnits().size() > 0) {
						distinctColumnNames.add(ProbandListExcelWriter.getInquiryUnitColumnName(settingsDepartmentId, inquiryVO, inquiryVisitVO));
					}
				}
				if (showAllInquiryDates || inquiryVO.isExcelDate()) {
					distinctColumnNames.add(ProbandListExcelWriter.getInquiryDateColumnName(settingsDepartmentId, inquiryVO, inquiryVisitVO));
				}
			}
		}
		InquiryValueDao inquiryValueDao = this.getInquiryValueDao();
		ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
		ProbandTagValueDao probandTagValueDao = this.getProbandTagValueDao();
		ProbandAddressDao probandAddressDao = this.getProbandAddressDao();
		ProbandContactDetailValueDao probandContactDetailValueDao = this.getProbandContactDetailValueDao();
		ArrayList<ProbandListEntryOutVO> VOs = new ArrayList<ProbandListEntryOutVO>(probandListEntries.size());
		HashMap<Long, HashMap<String, Object>> distinctFieldRows = new HashMap<Long, HashMap<String, Object>>(probandListEntries.size());
		HashMap<Long, HashMap<String, Color>> distinctFieldRowCellColors = new HashMap<Long, HashMap<String, Color>>(probandListEntries.size());
		Iterator<ProbandListEntry> probandListEntriesIt = probandListEntries.iterator();
		while (probandListEntriesIt.hasNext()) {
			ProbandListEntry probandListEntry = probandListEntriesIt.next();
			ProbandListEntryOutVO probandListEntryVO = probandListEntryDao.toProbandListEntryOutVO(probandListEntry);
			HashMap<String, Object> fieldRow = new HashMap<String, Object>(distinctColumnNames.size());
			HashMap<String, Color> fieldRowCellColors = new HashMap<String, Color>();
			String fieldKey;
			Collection tagValues = showTags ? probandTagValueDao.findByProband(probandListEntryVO.getProband().getId(), null) : new ArrayList<ProbandTagValue>();
			probandTagValueDao.toProbandTagValueOutVOCollection(tagValues);
			Iterator<ProbandTagValueOutVO> tagValuesIt = tagValues.iterator();
			while (tagValuesIt.hasNext()) {
				ProbandTagValueOutVO tagValueOutVO = tagValuesIt.next();
				StringBuilder fieldValue;
				fieldKey = tagValueOutVO.getTag().getName();
				if (fieldRow.containsKey(fieldKey)) {
					fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
				} else {
					fieldValue = new StringBuilder();
				}
				if (fieldValue.length() > 0) {
					fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
				}
				fieldValue.append(tagValueOutVO.getValue());
				fieldRow.put(fieldKey, fieldValue.toString());
			}
			Collection probandAddresses = showAddresses ? probandAddressDao.findByProband(probandListEntryVO.getProband().getId(), null, null, null, null)
					: new ArrayList<ProbandAddress>();
			probandAddressDao.toProbandAddressOutVOCollection(probandAddresses);
			ServiceUtil.appendDistinctProbandAddressColumnValues(probandAddresses,
					fieldRow,
					aggregateAddresses,
					ProbandListExcelWriter.getStreetsColumnName(settingsDepartmentId),
					ProbandListExcelWriter.getProvincesColumnName(settingsDepartmentId),
					ProbandListExcelWriter.getZipCodesColumnName(settingsDepartmentId),
					ProbandListExcelWriter.getCityNamesColumnName(settingsDepartmentId));
			Collection probandContactDetails = showContactDetails
					? probandContactDetailValueDao.findByProband(probandListEntryVO.getProband().getId(), null, false, null, null, null)
					: new ArrayList<ProbandContactDetailValue>();
			probandContactDetailValueDao.toProbandContactDetailValueOutVOCollection(probandContactDetails);
			ServiceUtil.appendDistinctProbandContactColumnValues(probandContactDetails,
					fieldRow,
					aggregateContactDetails,
					ProbandListExcelWriter.getEmailContactDetailsColumnName(settingsDepartmentId),
					ProbandListExcelWriter.getPhoneContactDetailsColumnName(settingsDepartmentId));
			HashMap<Long, ProbandListEntryTagValue> listEntryTagValueMap;
			if (showProbandListEntryTags) {
				Collection<ProbandListEntryTagValue> listEntryTagValues = probandListEntryTagValueDao.findByListEntryListEntryTag(probandListEntryVO.getId(), null);
				listEntryTagValueMap = new HashMap<Long, ProbandListEntryTagValue>(listEntryTagValues.size());
				Iterator<ProbandListEntryTagValue> listEntryTagValuesIt = listEntryTagValues.iterator();
				while (listEntryTagValuesIt.hasNext()) {
					ProbandListEntryTagValue listEntryTagValue = listEntryTagValuesIt.next();
					listEntryTagValueMap.put(listEntryTagValue.getTag().getId(), listEntryTagValue);
				}
			} else {
				listEntryTagValueMap = null;
			}
			listEntryTagsIt = listEntryTags.iterator();
			while (listEntryTagsIt.hasNext()) {
				ProbandListEntryTagOutVO listEntryTagVO = listEntryTagsIt.next();
				ProbandListEntryTagValueOutVO listEntryTagValueVO;
				if (listEntryTagValueMap.containsKey(listEntryTagVO.getId())) {
					listEntryTagValueVO = probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(listEntryTagValueMap.get(listEntryTagVO.getId()));
				} else {
					listEntryTagValueVO = ServiceUtil.createPresetProbandListEntryTagOutValue(probandListEntryVO, listEntryTagVO, null);
				}
				if (showAllProbandListEntryTags || listEntryTagVO.isExcelValue()) {
					Object fieldValue = null;
					InputFieldTypeVO fieldTypeVO = listEntryTagVO.getField().getFieldType();
					if (fieldTypeVO != null) {
						InputFieldType fieldType = fieldTypeVO.getType();
						if (fieldType != null) {
							switch (fieldType) {
								case SINGLE_LINE_TEXT:
									fieldValue = listEntryTagValueVO.getTextValue();
									break;
								case MULTI_LINE_TEXT:
									fieldValue = listEntryTagValueVO.getTextValue();
									break;
								case SELECT_ONE_DROPDOWN:
								case SELECT_ONE_RADIO_H:
								case SELECT_ONE_RADIO_V:
									fieldValue = ExcelUtil.selectionSetValuesToString(listEntryTagValueVO.getSelectionValues());
									break;
								case AUTOCOMPLETE:
									fieldValue = listEntryTagValueVO.getTextValue();
									break;
								case SELECT_MANY_H:
								case SELECT_MANY_V:
								case SELECT_MATRIX_ONE:
								case SELECT_MATRIX_MANY:
									fieldValue = ExcelUtil.selectionSetValuesToString(listEntryTagValueVO.getSelectionValues());
									break;
								case CHECKBOX:
									fieldValue = listEntryTagValueVO.getBooleanValue();
									break;
								case INTEGER:
									fieldValue = listEntryTagValueVO.getLongValue();
									break;
								case FLOAT:
									fieldValue = listEntryTagValueVO.getFloatValue();
									break;
								case DATE:
									fieldValue = listEntryTagValueVO.getDateValue();
									break;
								case TIME:
									fieldValue = listEntryTagValueVO.getTimeValue();
									break;
								case TIMESTAMP:
									fieldValue = listEntryTagValueVO.getTimestampValue();
									if (listEntryTagVO.getField().isUserTimeZone()) {
										fieldValue = ExcelUtil.toUserWallClock((Date) fieldValue); // written as a wall clock time
									}
									break;
								case SKETCH:
									fieldValue = ExcelUtil.selectionSetValuesToString(listEntryTagValueVO.getSelectionValues());
									break;
								case FILE:
									fieldValue = ExcelUtil.fileValueToString(listEntryTagValueVO.getFileValue());
									break;
								default:
							}
						}
					}
					fieldKey = ProbandListExcelWriter.getProbandListEntryTagColumnName(settingsDepartmentId, listEntryTagVO);
					fieldRow.put(fieldKey, fieldValue);
					if (listEntryTagVO.getField().getUnits().size() > 0) {
						fieldRow.put(ProbandListExcelWriter.getProbandListEntryTagUnitColumnName(settingsDepartmentId, listEntryTagVO),
								fieldValue != null && listEntryTagValueVO.getUnit() != null ? listEntryTagValueVO.getUnit().getName() : null);
					}
				}
				if (showAllProbandListEntryTagDates || listEntryTagVO.isExcelDate()) {
					fieldKey = ProbandListExcelWriter.getProbandListEntryTagDateColumnName(settingsDepartmentId, listEntryTagVO);
					Date date = listEntryTagValueVO.getModifiedTimestamp();
					if (rowCellFormat != null && rowCellFormat.isDateTimeUserTimezone()) {
						date = DateCalc.convertTimezone(date, TimeZone.getDefault(), CoreUtil.getUserContext().getTimeZone());
					}
					fieldRow.put(fieldKey, DateCalc.getStartOfDay(date));
				}
			}
			HashMap<Long, VisitScheduleItem> visitScheduleAppointmentMap;
			if (showVisitScheduleAppointmentsStart || showVisitScheduleAppointmentsStop || showVisitScheduleAppointmentsStartStop) {
				Collection<Object[]> visitScheduleAppointments = visitScheduleItemDao.findByTrialDepartmentStatusTypeInterval(probandListEntryVO.getTrial().getId(),
						null, null, probandListEntryVO.getProband().getId(), null, null, visitScheduleAppointmentsInternal, null, null);
				visitScheduleAppointmentMap = new HashMap<Long, VisitScheduleItem>(visitScheduleAppointments.size());
				Iterator<Object[]> visitScheduleAppointmentsIt = visitScheduleAppointments.iterator();
				while (visitScheduleAppointmentsIt.hasNext()) {
					Object[] visitScheduleItemProband = visitScheduleAppointmentsIt.next();
					VisitScheduleItem visitScheduleAppointment = (VisitScheduleItem) visitScheduleItemProband[0];
					visitScheduleAppointmentMap.put(visitScheduleAppointment.getId(), visitScheduleAppointment);
				}
			} else {
				visitScheduleAppointmentMap = null;
			}
			visitScheduleItemsIt = visitScheduleItems.iterator();
			while (visitScheduleItemsIt.hasNext()) {
				VisitScheduleItemOutVO visitScheduleItemVO = visitScheduleItemsIt.next();
				VisitScheduleItem visitScheduleAppointment = visitScheduleAppointmentMap == null ? null : visitScheduleAppointmentMap.get(visitScheduleItemVO.getId());
				Long listEntryTrialId = probandListEntryVO.getTrial().getId();
				Long listEntryProbandId = probandListEntryVO.getProband().getId();
				Long visitScheduleItemId = visitScheduleItemVO.getId();
				if (showVisitScheduleAppointmentsStart) {
					fieldKey = ProbandListExcelWriter.getVisitScheduleAppointmentsStartColumnName(settingsDepartmentId, visitScheduleItemVO);
					if (visitScheduleAppointment != null) {
						fieldRow.put(fieldKey, visitScheduleAppointment.getStart());
						Color cellColor = ProbandListExcelWriter.getVisitScheduleAppointmentRecentStatusColor(probandListStatusEntryDao, listEntryTrialId, listEntryProbandId,
								visitScheduleItemId, visitScheduleAppointment.getStart());
						if (cellColor != null) {
							fieldRowCellColors.put(fieldKey, cellColor);
						}
					}
				}
				if (showVisitScheduleAppointmentsStop) {
					fieldKey = ProbandListExcelWriter.getVisitScheduleAppointmentsStopColumnName(settingsDepartmentId, visitScheduleItemVO);
					if (visitScheduleAppointment != null) {
						fieldRow.put(fieldKey, visitScheduleAppointment.getStop());
						Color cellColor = ProbandListExcelWriter.getVisitScheduleAppointmentRecentStatusColor(probandListStatusEntryDao, listEntryTrialId, listEntryProbandId,
								visitScheduleItemId, visitScheduleAppointment.getStop());
						if (cellColor != null) {
							fieldRowCellColors.put(fieldKey, cellColor);
						}
					}
				}
				if (showVisitScheduleAppointmentsStartStop) {
					fieldKey = ProbandListExcelWriter.getVisitScheduleAppointmentsStartStopColumnName(settingsDepartmentId, visitScheduleItemVO);
					fieldRow.put(fieldKey, ProbandListExcelWriter.getVisitScheduleAppointmentValue(settingsDepartmentId, visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleAppointment)));
					if (visitScheduleAppointment != null) {
						Color cellColor = ProbandListExcelWriter.getVisitScheduleAppointmentRecentStatusColor(probandListStatusEntryDao, listEntryTrialId, listEntryProbandId,
								visitScheduleItemId, visitScheduleAppointment.getStop());
						if (cellColor != null) {
							fieldRowCellColors.put(fieldKey, cellColor);
						}
					}
				}
			}
			HashMap<String, InquiryValue> inquiryValueMap;
			if (showInquiries) {
				Collection<InquiryValue> inquiryValues = inquiryValueDao.findByTrialActiveProbandField(probandListEntryVO.getTrial().getId(), null, null, probandListEntryVO
						.getProband()
						.getId(), null);
				inquiryValueMap = new HashMap<String, InquiryValue>(inquiryValues.size());
				Iterator<InquiryValue> inquiryValuesIt = inquiryValues.iterator();
				while (inquiryValuesIt.hasNext()) {
					InquiryValue inquiryValue = inquiryValuesIt.next();
					inquiryValueMap.put(ServiceUtil.getInquiryVisitKey(inquiryValue), inquiryValue);
				}
			} else {
				inquiryValueMap = null;
			}
			inquiriesIt = inquiries.iterator();
			while (inquiriesIt.hasNext()) {
				InquiryOutVO inquiryVO = inquiriesIt.next();
				// one value per visit the inquiry is assigned to, one if it has no visits:
				Iterator<VisitOutVO> inquiryVisitsIt = ServiceUtil.getInquiryVisitSlots(inquiryVO).iterator();
				while (inquiryVisitsIt.hasNext()) {
					VisitOutVO inquiryVisitVO = inquiryVisitsIt.next();
					String inquiryVisitKey = ServiceUtil.getInquiryVisitKey(inquiryVO.getId(), inquiryVisitVO != null ? inquiryVisitVO.getId() : null);
					InquiryValueOutVO inquiryValueVO;
					if (inquiryValueMap.containsKey(inquiryVisitKey)) {
						inquiryValueVO = inquiryValueDao.toInquiryValueOutVO(inquiryValueMap.get(inquiryVisitKey));
					} else {
						inquiryValueVO = ServiceUtil.createPresetInquiryOutValue(probandListEntryVO.getProband(), inquiryVO, inquiryVisitVO, null);
					}
					if (showAllInquiries || inquiryVO.isExcelValue()) {
						Object fieldValue = null;
						InputFieldTypeVO fieldTypeVO = inquiryVO.getField().getFieldType();
						if (fieldTypeVO != null) {
							InputFieldType fieldType = fieldTypeVO.getType();
							if (fieldType != null) {
								switch (fieldType) {
									case SINGLE_LINE_TEXT:
										fieldValue = inquiryValueVO.getTextValue();
										break;
									case MULTI_LINE_TEXT:
										fieldValue = inquiryValueVO.getTextValue();
										break;
									case SELECT_ONE_DROPDOWN:
									case SELECT_ONE_RADIO_H:
									case SELECT_ONE_RADIO_V:
										fieldValue = ExcelUtil.selectionSetValuesToString(inquiryValueVO.getSelectionValues());
										break;
									case AUTOCOMPLETE:
										fieldValue = inquiryValueVO.getTextValue();
										break;
									case SELECT_MANY_H:
									case SELECT_MANY_V:
									case SELECT_MATRIX_ONE:
									case SELECT_MATRIX_MANY:
										fieldValue = ExcelUtil.selectionSetValuesToString(inquiryValueVO.getSelectionValues());
										break;
									case CHECKBOX:
										fieldValue = inquiryValueVO.getBooleanValue();
										break;
									case INTEGER:
										fieldValue = inquiryValueVO.getLongValue();
										break;
									case FLOAT:
										fieldValue = inquiryValueVO.getFloatValue();
										break;
									case DATE:
										fieldValue = inquiryValueVO.getDateValue();
										break;
									case TIME:
										fieldValue = inquiryValueVO.getTimeValue();
										break;
									case TIMESTAMP:
										fieldValue = inquiryValueVO.getTimestampValue();
										if (inquiryVO.getField().isUserTimeZone()) {
											fieldValue = ExcelUtil.toUserWallClock((Date) fieldValue); // written as a wall clock time
										}
										break;
									case SKETCH:
										fieldValue = ExcelUtil.selectionSetValuesToString(inquiryValueVO.getSelectionValues());
										break;
									case FILE:
										fieldValue = ExcelUtil.fileValueToString(inquiryValueVO.getFileValue());
										break;
									default:
								}
							}
						}
						fieldKey = ProbandListExcelWriter.getInquiryColumnName(settingsDepartmentId, inquiryVO, inquiryVisitVO);
						fieldRow.put(fieldKey, fieldValue);
						if (inquiryVO.getField().getUnits().size() > 0) {
							fieldRow.put(ProbandListExcelWriter.getInquiryUnitColumnName(settingsDepartmentId, inquiryVO, inquiryVisitVO),
									fieldValue != null && inquiryValueVO.getUnit() != null ? inquiryValueVO.getUnit().getName() : null);
						}
					}
					if (showAllInquiryDates || inquiryVO.isExcelDate()) {
						fieldKey = ProbandListExcelWriter.getInquiryDateColumnName(settingsDepartmentId, inquiryVO, inquiryVisitVO);
						Date date = inquiryValueVO.getModifiedTimestamp();
						if (rowCellFormat != null && rowCellFormat.isDateTimeUserTimezone()) {
							date = DateCalc.convertTimezone(date, TimeZone.getDefault(), CoreUtil.getUserContext().getTimeZone());
						}
						fieldRow.put(fieldKey, DateCalc.getStartOfDay(date));
					}
				}
			}
			if (passDecryption) {
				Collection statusEntries = new ArrayList(probandListEntry.getStatusEntries()); // a copy, since it is converted in place
				probandListStatusEntryDao.toProbandListStatusEntryOutVOCollection(statusEntries);
				ArrayList<ProbandListStatusEntryOutVO> statusEntryVOs = new ArrayList<ProbandListStatusEntryOutVO>(statusEntries);
				Collections.sort(statusEntryVOs, probandListStatusEntryOutVOComparator);
				StringBuilder statusLog = new StringBuilder();
				Integer iCAge = null;
				Date iCDate = null;
				Date screeningDate = null;
				String screeningReason = null;
				Iterator<ProbandListStatusEntryOutVO> statusEntryVOsIt = statusEntryVOs.iterator();
				while (statusEntryVOsIt.hasNext()) {
					ProbandListStatusEntryOutVO statusEntryVO = statusEntryVOsIt.next();
					statusLog.append(ProbandListExcelWriter.getEnrollmentStatusLogValue(settingsDepartmentId, statusEntryVO));
					if (statusEntryVOsIt.hasNext()) {
						statusLog.append(ExcelUtil.EXCEL_LINE_BREAK);
					}
					if (statusEntryVO.getStatus().getIc()) {
						iCDate = DateCalc.getStartOfDay(statusEntryVO.getRealTimestamp());
						iCAge = CommonUtil.getAge(statusEntryVO.getListEntry().getProband().getDateOfBirth(), iCDate);
					}
					if (statusEntryVO.getStatus().getScreening()) {
						screeningDate = DateCalc.getStartOfDay(statusEntryVO.getRealTimestamp());
						screeningReason = statusEntryVO.getReason();
					}
				}
				if (showEnrollmentStatusLog) {
					fieldRow.put(ProbandListExcelWriter.getEnrollmentStatusLogColumnName(settingsDepartmentId), statusLog.toString());
				}
				if (showICAge) {
					fieldRow.put(ProbandListExcelWriter.getICAgeColumnName(settingsDepartmentId), iCAge);
				}
				if (showICDate) {
					fieldRow.put(ProbandListExcelWriter.getICDateColumnName(settingsDepartmentId), iCDate);
				}
				if (showScreeningDate) {
					fieldRow.put(ProbandListExcelWriter.getScreeningDateColumnName(settingsDepartmentId), screeningDate);
				}
				if (showScreeningReason) {
					fieldRow.put(ProbandListExcelWriter.getScreeningReasonColumnName(settingsDepartmentId), screeningReason);
				}
			}
			VOs.add(probandListEntryVO);
			distinctFieldRows.put(probandListEntryVO.getId(), fieldRow);
			if (fieldRowCellColors.size() > 0) {
				distinctFieldRowCellColors.put(probandListEntryVO.getId(), fieldRowCellColors);
			}
		}
		writer.setVOs(VOs);
		writer.setDistinctColumnNames(distinctColumnNames);
		writer.setDistinctFieldRows(distinctFieldRows);
		writer.setDistinctFieldRowCellColors(distinctFieldRowCellColors);
		User user = CoreUtil.getUser();
		writer.getExcelVO().setRequestingUser(this.getUserDao().toUserOutVO(user));
		(new ExcelExporter(writer, writer)).write();
		ProbandListExcelVO result = writer.getExcelVO();
		ServiceUtil.logSystemMessage(trial, result.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), user, SystemMessageCodes.PROBAND_LIST_EXPORTED, result,
				null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected ReimbursementsExcelVO handleExportReimbursements(
			AuthenticationVO auth, Long trialId, String costType,
			PaymentMethod method, Boolean paid) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		TrialOutVO trialVO = trialDao.toTrialOutVO(trial);
		MoneyTransferDao moneyTransferDao = this.getMoneyTransferDao();
		Collection<String> costTypes = moneyTransferDao.getCostTypes(trialVO.getDepartment().getId(), null, null, null, method);
		Collection<MoneyTransfer> moneyTransfers = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, trialVO.getId(), null, null, method, costType, paid, true,
				null);
		ReimbursementsExcelVO result = ServiceUtil.createReimbursementsExcel(moneyTransfers, costTypes, trialVO, null, costType, method, paid,
				moneyTransferDao,
				this.getBankAccountDao(),
				this.getProbandAddressDao(),
				this.getAddressTypeDao(),
				this.getUserDao());
		ServiceUtil.logSystemMessage(trial, result.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
				SystemMessageCodes.REIMBURSEMENTS_EXPORTED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected TeamMembersExcelVO handleExportTeamMembers(
			AuthenticationVO auth, Long trialId) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		TrialOutVO trialVO = trialDao.toTrialOutVO(trial);
		// the settings and labels of the trial's department apply:
		Long settingsDepartmentId = trial.getDepartment().getId();
		TeamMembersExcelWriter writer = ExcelWriterFactory.createTeamMembersExcelWriter(settingsDepartmentId, !CoreUtil.isPassDecryption(),
				TeamMembersExcelWriter.Styles.TEAM_MEMBERS);
		writer.setTrial(trialVO);
		Collection<TeamMember> members = trial.getMembers();
		boolean showAddresses = Settings.getBoolean(TeamMembersExcelSettingCodes.SHOW_ADDRESSES, Bundle.TEAM_MEMBERS_EXCEL, settingsDepartmentId, TeamMembersExcelDefaultSettings.SHOW_ADDRESSES);
		boolean showContactDetails = Settings.getBoolean(TeamMembersExcelSettingCodes.SHOW_CONTACT_DETAILS, Bundle.TEAM_MEMBERS_EXCEL, settingsDepartmentId,
				TeamMembersExcelDefaultSettings.SHOW_CONTACT_DETAILS);
		boolean showCvAddressBlock = Settings.getBoolean(TeamMembersExcelSettingCodes.SHOW_CV_ADDRESS_BLOCK, Bundle.TEAM_MEMBERS_EXCEL, settingsDepartmentId,
				TeamMembersExcelDefaultSettings.SHOW_CV_ADDRESS_BLOCK);
		boolean showTags = Settings.getBoolean(TeamMembersExcelSettingCodes.SHOW_TAGS, Bundle.TEAM_MEMBERS_EXCEL, settingsDepartmentId, TeamMembersExcelDefaultSettings.SHOW_TAGS);
		boolean aggregateAddresses = Settings.getBoolean(TeamMembersExcelSettingCodes.AGGREGATE_ADDRESSES, Bundle.TEAM_MEMBERS_EXCEL, settingsDepartmentId,
				TeamMembersExcelDefaultSettings.AGGREGATE_ADDRESSES);
		boolean aggregateContactDetails = Settings.getBoolean(TeamMembersExcelSettingCodes.AGGREGATE_CONTACT_DETAILS, Bundle.TEAM_MEMBERS_EXCEL, settingsDepartmentId,
				TeamMembersExcelDefaultSettings.AGGREGATE_CONTACT_DETAILS);
		StaffTagDao staffTagDao = this.getStaffTagDao();
		Collection staffTags = showTags ? staffTagDao.findByPersonOrganisationIdExcelTrainingRecord(null, null, null, true, null) : new ArrayList();
		staffTagDao.toStaffTagVOCollection(staffTags);
		AddressTypeDao addressTypeDao = this.getAddressTypeDao();
		Collection addressTypes = showAddresses ? addressTypeDao.findByStaffProbandAnimalId(true, null, null, null) : new ArrayList();
		addressTypeDao.toAddressTypeVOCollection(addressTypes);
		ContactDetailTypeDao contactDetailTypeDao = this.getContactDetailTypeDao();
		Collection contactDetailTypes = showContactDetails ? contactDetailTypeDao.findByStaffProbandAnimalId(true, null, null, null) : new ArrayList();
		contactDetailTypeDao.toContactDetailTypeVOCollection(contactDetailTypes);
		ArrayList<String> distinctColumnNames = new ArrayList<String>(
				(showCvAddressBlock ? 1 : 0)
						+ staffTags.size()
						+ (aggregateAddresses ? 3 : addressTypes.size())
						+ (aggregateContactDetails ? 2 : contactDetailTypes.size()));
		if (showCvAddressBlock) {
			distinctColumnNames.add(TeamMembersExcelWriter.getCvAddressBlockColumnName(settingsDepartmentId));
		}
		Iterator<StaffTagVO> staffTagsIt = staffTags.iterator();
		while (staffTagsIt.hasNext()) {
			distinctColumnNames.add(staffTagsIt.next().getName());
		}
		if (aggregateAddresses) {
			distinctColumnNames.add(TeamMembersExcelWriter.getStreetsColumnName(settingsDepartmentId));
			distinctColumnNames.add(TeamMembersExcelWriter.getZipCodesColumnName(settingsDepartmentId));
			distinctColumnNames.add(TeamMembersExcelWriter.getCityNamesColumnName(settingsDepartmentId));
		} else {
			Iterator<AddressTypeVO> addressTypesIt = addressTypes.iterator();
			while (addressTypesIt.hasNext()) {
				distinctColumnNames.add(addressTypesIt.next().getName());
			}
		}
		if (aggregateContactDetails) {
			distinctColumnNames.add(TeamMembersExcelWriter.getEmailContactDetailsColumnName(settingsDepartmentId));
			distinctColumnNames.add(TeamMembersExcelWriter.getPhoneContactDetailsColumnName(settingsDepartmentId));
		} else {
			Iterator<ContactDetailTypeVO> contactDetailTypesIt = contactDetailTypes.iterator();
			while (contactDetailTypesIt.hasNext()) {
				distinctColumnNames.add(contactDetailTypesIt.next().getName());
			}
		}
		StaffTagValueDao staffTagValueDao = this.getStaffTagValueDao();
		StaffAddressDao staffAddressDao = this.getStaffAddressDao();
		StaffContactDetailValueDao staffContactDetailValueDao = this.getStaffContactDetailValueDao();
		StaffDao staffDao = this.getStaffDao();
		TeamMemberDao teamMemberDao = this.getTeamMemberDao();
		ArrayList<TeamMemberOutVO> VOs = new ArrayList<TeamMemberOutVO>(members.size());
		HashMap<Long, HashMap<String, Object>> distinctFieldRows = new HashMap<Long, HashMap<String, Object>>(members.size());
		Iterator<TeamMember> membersIt = members.iterator();
		while (membersIt.hasNext()) {
			TeamMember member = membersIt.next();
			TeamMemberOutVO memberVO = teamMemberDao.toTeamMemberOutVO(member);
			HashMap<String, Object> fieldRow = new HashMap<String, Object>(distinctColumnNames.size());
			String fieldKey;
			if (showCvAddressBlock) {
				fieldKey = TeamMembersExcelWriter.getCvAddressBlockColumnName(settingsDepartmentId);
				StaffOutVO staffVO = staffDao.toStaffOutVO(member.getStaff(), Settings.getInt(TeamMembersExcelSettingCodes.GRAPH_MAX_STAFF_INSTANCES, Bundle.TEAM_MEMBERS_EXCEL, settingsDepartmentId,
						TeamMembersExcelDefaultSettings.GRAPH_MAX_STAFF_INSTANCES));
				fieldRow.put(fieldKey, ServiceUtil.getCvAddressBlock(staffVO, ExcelUtil.EXCEL_LINE_BREAK, staffAddressDao));
			}
			Collection tagValues = showTags ? staffTagValueDao.findByStaff(memberVO.getStaff().getId(), null) : new ArrayList<StaffTagValue>();
			staffTagValueDao.toStaffTagValueOutVOCollection(tagValues);
			Iterator<StaffTagValueOutVO> tagValuesIt = tagValues.iterator();
			while (tagValuesIt.hasNext()) {
				StaffTagValueOutVO tagValueOutVO = tagValuesIt.next();
				StringBuilder fieldValue;
				fieldKey = tagValueOutVO.getTag().getName();
				if (fieldRow.containsKey(fieldKey)) {
					fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
				} else {
					fieldValue = new StringBuilder();
				}
				if (fieldValue.length() > 0) {
					fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
				}
				fieldValue.append(tagValueOutVO.getValue());
				fieldRow.put(fieldKey, fieldValue.toString());
			}
			Collection addresses = showAddresses ? staffAddressDao.findByStaff(memberVO.getStaff().getId(), null, null, null, null) : new ArrayList<StaffAddress>();
			staffAddressDao.toStaffAddressOutVOCollection(addresses);
			Iterator<StaffAddressOutVO> addressesIt = addresses.iterator();
			while (addressesIt.hasNext()) {
				StaffAddressOutVO addressOutVO = addressesIt.next();
				StringBuilder fieldValue;
				if (aggregateAddresses) {
					fieldKey = TeamMembersExcelWriter.getStreetsColumnName(settingsDepartmentId);
					if (fieldRow.containsKey(fieldKey)) {
						fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
					} else {
						fieldValue = new StringBuilder();
					}
					if (fieldValue.length() > 0) {
						fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
					}
					fieldValue.append(CommonUtil.getStreetString(addressOutVO.getStreetName(), addressOutVO.getHouseNumber(), addressOutVO.getEntrance(),
							addressOutVO.getDoorNumber()));
					fieldRow.put(fieldKey, fieldValue.toString());
					fieldKey = TeamMembersExcelWriter.getProvincesColumnName(settingsDepartmentId);
					if (fieldRow.containsKey(fieldKey)) {
						fieldValue = new StringBuilder((String) fieldRow.get(fieldKey));
					} else {
						fieldValue = new StringBuilder();
					}
					if (fieldValue.length() > 0) {
						fieldValue.append(ExcelUtil.EXCEL_LINE_BREAK);
					}
					fieldValue.append(addressOutVO.getProvince());
					fieldKey = TeamMembersExcelWriter.getZipCodesColumnName(settingsDepartmentId);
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
					fieldKey = TeamMembersExcelWriter.getCityNamesColumnName(settingsDepartmentId);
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
			Collection contactDetails = showContactDetails ? staffContactDetailValueDao.findByStaff(memberVO.getStaff().getId(), null, false, null, null, null)
					: new ArrayList<StaffContactDetailValue>();
			staffContactDetailValueDao.toStaffContactDetailValueOutVOCollection(contactDetails);
			Iterator<StaffContactDetailValueOutVO> contactDetailsIt = contactDetails.iterator();
			while (contactDetailsIt.hasNext()) {
				StaffContactDetailValueOutVO contactDetailOutVO = contactDetailsIt.next();
				StringBuilder fieldValue;
				if (aggregateContactDetails) {
					if (contactDetailOutVO.getType().isEmail()) {
						fieldKey = TeamMembersExcelWriter.getEmailContactDetailsColumnName(settingsDepartmentId);
					} else if (contactDetailOutVO.getType().isPhone()) {
						fieldKey = TeamMembersExcelWriter.getPhoneContactDetailsColumnName(settingsDepartmentId);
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
			VOs.add(memberVO);
			distinctFieldRows.put(member.getId(), fieldRow);
		}
		Collections.sort(VOs, new TeamMemberOutVOComparator());
		writer.setVOs(VOs);
		writer.setDistinctColumnNames(distinctColumnNames);
		writer.setDistinctFieldRows(distinctFieldRows);
		User user = CoreUtil.getUser();
		writer.getExcelVO().setRequestingUser(this.getUserDao().toUserOutVO(user));
		(new ExcelExporter(writer, writer)).write();
		TeamMembersExcelVO result = writer.getExcelVO();
		ServiceUtil.logSystemMessage(trial, result.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), user, SystemMessageCodes.TEAM_MEMBERS_EXPORTED, result,
				null, this.getJournalEntryDao());
		return result;
	}

	/**
	 * The team members of a trial as input file of the account creator (persons only, one row each): site, person, e-mail
	 * addresses, the person's organisation (department) and its topmost parent organisation (institution), the user of the
	 * person (several: the first unlocked one) with the 2FA of its current password (and its validity for local users), and the team member's role
	 * and flags. Addresses stay empty, so a re-run of the file changes none of them; the mobile column has the phone number
	 * for SMS codes only.
	 */
	@Override
	protected TeamMembersExcelVO handleExportTeamMemberAccounts(
			AuthenticationVO auth, Long trialId) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		TrialOutVO trialVO = trialDao.toTrialOutVO(trial);
		// the settings and labels of the trial's department apply:
		Long settingsDepartmentId = trial.getDepartment().getId();
		TeamMembersExcelWriter writer = ExcelWriterFactory.createTeamMembersExcelWriter(settingsDepartmentId, !CoreUtil.isPassDecryption(),
				TeamMembersExcelWriter.Styles.ACCOUNTS);
		writer.setTrial(trialVO);
		TeamMemberDao teamMemberDao = this.getTeamMemberDao();
		Collection<TeamMember> members = trial.getMembers();
		ArrayList<TeamMemberOutVO> VOs = new ArrayList<TeamMemberOutVO>(members.size());
		HashMap<Long, HashMap<String, Object>> rows = new HashMap<Long, HashMap<String, Object>>(members.size());
		Iterator<TeamMember> membersIt = members.iterator();
		while (membersIt.hasNext()) {
			TeamMember member = membersIt.next();
			Staff staff = member.getStaff();
			if (!staff.isPerson()) {
				continue;
			}
			PersonContactParticulars particulars = staff.getPersonParticulars();
			HashMap<String, Object> row = new HashMap<String, Object>();
			row.put(TeamMembersExcelWriter.ACCOUNTS_SITE_COLUMN, staff.getDepartment().getNameL10nKey());
			row.put(TeamMembersExcelWriter.ACCOUNTS_PREFIXED_TITLE_COLUMN, particulars.getPrefixedTitle1());
			row.put(TeamMembersExcelWriter.ACCOUNTS_FIRST_NAME_COLUMN, particulars.getFirstName());
			row.put(TeamMembersExcelWriter.ACCOUNTS_LAST_NAME_COLUMN, particulars.getLastName());
			row.put(TeamMembersExcelWriter.ACCOUNTS_POSTPOSITIONED_TITLE_COLUMN, particulars.getPostpositionedTitle1());
			if (particulars.getDateOfBirth() != null) {
				row.put(TeamMembersExcelWriter.ACCOUNTS_DATE_OF_BIRTH_COLUMN,
						CommonUtil.formatDate(particulars.getDateOfBirth(), TeamMembersExcelWriter.ACCOUNTS_DATE_PATTERN));
			}
			if (particulars.getGender() != null) {
				row.put(TeamMembersExcelWriter.ACCOUNTS_SEX_COLUMN, particulars.getGender().name());
			}
			row.put(TeamMembersExcelWriter.ACCOUNTS_CATEGORY_COLUMN, staff.getCategory().getNameL10nKey());
			ArrayList<StaffContactDetailValue> emails = new ArrayList<StaffContactDetailValue>();
			Iterator<StaffContactDetailValue> contactsIt = staff.getContactDetailValues().iterator();
			while (contactsIt.hasNext()) {
				StaffContactDetailValue contact = contactsIt.next();
				if (contact.getType().isEmail() && !contact.isNa() && !CommonUtil.isEmptyString(contact.getValue())) {
					emails.add(contact);
				}
			}
			Collections.sort(emails, new EntityIDComparator<StaffContactDetailValue>(false));
			StringBuilder emailList = new StringBuilder();
			Iterator<StaffContactDetailValue> emailsIt = emails.iterator();
			while (emailsIt.hasNext()) {
				if (emailList.length() > 0) {
					emailList.append(", ");
				}
				emailList.append(emailsIt.next().getValue());
			}
			row.put(TeamMembersExcelWriter.ACCOUNTS_EMAIL_COLUMN, emailList.toString());
			// the person's organisation (department) and its topmost parent organisation (institution):
			Staff department = staff.getParent();
			if (department != null && !department.isPerson()) {
				row.put(TeamMembersExcelWriter.ACCOUNTS_DEPARTMENT_COLUMN, department.getOrganisationParticulars().getOrganisationName());
				Staff institution = getTopmostOrganisation(department);
				if (institution != null) {
					row.put(TeamMembersExcelWriter.ACCOUNTS_INSTITUTION_COLUMN, institution.getOrganisationParticulars().getOrganisationName());
				}
			}
			row.put(TeamMembersExcelWriter.ACCOUNTS_TRIAL_COLUMN, trial.getName());
			User user = getAccountUser(staff);
			if (user != null) {
				if (!user.getDepartment().getId().equals(staff.getDepartment().getId())) {
					row.put(TeamMembersExcelWriter.ACCOUNTS_USER_SITE_COLUMN, user.getDepartment().getNameL10nKey());
				}
				row.put(TeamMembersExcelWriter.ACCOUNTS_LANGUAGE_COLUMN, user.getLocale());
				row.put(TeamMembersExcelWriter.ACCOUNTS_USERNAME_COLUMN, user.getName());
				row.put(TeamMembersExcelWriter.ACCOUNTS_AUTH_METHOD_COLUMN, user.getAuthMethod() != null ? user.getAuthMethod().name() : null);
				row.put(TeamMembersExcelWriter.ACCOUNTS_AUTH_PROVIDER_COLUMN, user.getAuthProvider());
				if (user.getParent() != null) {
					row.put(TeamMembersExcelWriter.ACCOUNTS_PARENT_USER_COLUMN, user.getParent().getName());
				}
				Password password = getLastPassword(user);
				if (password != null && password.isEnable2fa() && OTPAuthenticatorType.SMS.equals(password.getOtpType())) {
					// the phone number the codes go to (the account creator needs a mobile number for SMS codes):
					row.put(TeamMembersExcelWriter.ACCOUNTS_MOBILE_COLUMN, getSmsPhone(staff));
				}
				// 2FA of the current password (any user) and its validity (local and OIDC users only: core checks no expiry of an LDAP
				// user's local password, the account creator gives LDAP users the password presets):
				if (password != null) {
					row.put(TeamMembersExcelWriter.ACCOUNTS_OTP_TYPE_COLUMN, password.isEnable2fa() && password.getOtpType() != null ? password.getOtpType().name()
							: TeamMembersExcelWriter.ACCOUNTS_NO_OTP);
				}
				if (password != null && (AuthenticationType.LOCAL.equals(user.getAuthMethod()) || AuthenticationType.OIDC.equals(user.getAuthMethod()))) {
					if (!password.isExpires()) {
						row.put(TeamMembersExcelWriter.ACCOUNTS_PASSWORD_VALIDITY_COLUMN, TeamMembersExcelWriter.ACCOUNTS_NEVER_EXPIRES);
					} else if (VariablePeriod.EXPLICIT.equals(password.getValidityPeriod())) {
						if (password.getValidityPeriodDays() != null) {
							row.put(TeamMembersExcelWriter.ACCOUNTS_PASSWORD_VALIDITY_COLUMN, password.getValidityPeriodDays().toString());
						}
					} else if (password.getValidityPeriod() != null) {
						row.put(TeamMembersExcelWriter.ACCOUNTS_PASSWORD_VALIDITY_COLUMN, password.getValidityPeriod().name());
					}
				}
			}
			row.put(TeamMembersExcelWriter.ACCOUNTS_ROLE_COLUMN, member.getRole().getNameL10nKey());
			row.put(TeamMembersExcelWriter.ACCOUNTS_SIGN_COLUMN, member.isSign() ? TeamMembersExcelWriter.ACCOUNTS_YES : TeamMembersExcelWriter.ACCOUNTS_NO);
			row.put(TeamMembersExcelWriter.ACCOUNTS_RESOLVE_COLUMN, member.isResolve() ? TeamMembersExcelWriter.ACCOUNTS_YES : TeamMembersExcelWriter.ACCOUNTS_NO);
			row.put(TeamMembersExcelWriter.ACCOUNTS_VERIFY_COLUMN, member.isVerify() ? TeamMembersExcelWriter.ACCOUNTS_YES : TeamMembersExcelWriter.ACCOUNTS_NO);
			row.put(TeamMembersExcelWriter.ACCOUNTS_UNBLIND_COLUMN, member.isUnblind() ? TeamMembersExcelWriter.ACCOUNTS_YES : TeamMembersExcelWriter.ACCOUNTS_NO);
			row.put(TeamMembersExcelWriter.ACCOUNTS_SETUP_COLUMN, member.isSetup() ? TeamMembersExcelWriter.ACCOUNTS_YES : TeamMembersExcelWriter.ACCOUNTS_NO);
			VOs.add(teamMemberDao.toTeamMemberOutVO(member));
			rows.put(member.getId(), row);
		}
		Collections.sort(VOs, new TeamMemberOutVOComparator());
		writer.setVOs(VOs);
		writer.setDistinctFieldRows(rows);
		User user = CoreUtil.getUser();
		writer.getExcelVO().setRequestingUser(this.getUserDao().toUserOutVO(user));
		(new ExcelExporter(writer, writer)).write();
		TeamMembersExcelVO result = writer.getExcelVO();
		ServiceUtil.logSystemMessage(trial, result.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), user, SystemMessageCodes.TEAM_MEMBERS_EXPORTED, result,
				null, this.getJournalEntryDao());
		return result;
	}

	// the topmost organisation above an organisation (none: it has no parent organisation)
	private static Staff getTopmostOrganisation(Staff organisation) {
		Staff topmost = null;
		HashSet<Long> visited = new HashSet<Long>();
		Staff parent = organisation.getParent();
		while (parent != null && !parent.isPerson() && visited.add(parent.getId())) {
			topmost = parent;
			parent = parent.getParent();
		}
		return topmost;
	}

	// the user of a person for the account creator: the unlocked one with the latest successful logon (an older account is
	// often left over, e.g. a local one before an LDAP one, but the newer one is not always the one in use), users without a
	// logon after those with one, then the newest (highest id); all locked: the newest one
	private static User getAccountUser(Staff staff) {
		ArrayList<User> users = new ArrayList<User>(staff.getAccounts());
		Collections.sort(users, new EntityIDComparator<User>(true));
		User account = null;
		Date accountLogon = null;
		Iterator<User> it = users.iterator();
		while (it.hasNext()) {
			User user = it.next();
			if (!user.isLocked()) {
				Date logon = getLastSuccessfulLogon(user);
				if (account == null || (logon != null && (accountLogon == null || logon.compareTo(accountLogon) > 0))) {
					account = user;
					accountLogon = logon;
				}
			}
		}
		if (account != null) {
			return account;
		}
		return users.size() > 0 ? users.get(0) : null;
	}

	private static Date getLastSuccessfulLogon(User user) {
		Date last = null;
		Iterator<Password> it = user.getPasswords().iterator();
		while (it.hasNext()) {
			Date logon = it.next().getLastSuccessfulLogonTimestamp();
			if (logon != null && (last == null || logon.compareTo(last) > 0)) {
				last = logon;
			}
		}
		return last;
	}

	// the first phone number of a person that gets notifications (SMS one-time codes), as EmailSender.getNotifyAddresses
	private static String getSmsPhone(Staff staff) {
		ArrayList<StaffContactDetailValue> phones = new ArrayList<StaffContactDetailValue>();
		Iterator<StaffContactDetailValue> it = staff.getContactDetailValues().iterator();
		while (it.hasNext()) {
			StaffContactDetailValue contact = it.next();
			if (contact.getType().isPhone() && contact.isNotify() && !contact.isNa() && !CommonUtil.isEmptyString(contact.getValue())) {
				phones.add(contact);
			}
		}
		Collections.sort(phones, new EntityIDComparator<StaffContactDetailValue>(false));
		return phones.size() > 0 ? phones.get(0).getValue() : null;
	}

	// the current (newest) password of a user, as PasswordDao.findLastPassword
	private static Password getLastPassword(User user) {
		Password last = null;
		Iterator<Password> it = user.getPasswords().iterator();
		while (it.hasNext()) {
			Password password = it.next();
			if (last == null || password.getId() > last.getId()) {
				last = password;
			}
		}
		return last;
	}

	@Override
	protected VisitScheduleExcelVO handleExportVisitScheduleItems(
			AuthenticationVO auth, Long trialId) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		TrialOutVO trialVO = trialDao.toTrialOutVO(trial);
		VisitScheduleExcelWriter.Styles style = VisitScheduleExcelWriter.Styles.TRIAL_VISIT_SCHEDULE;
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		Collection visitScheduleItems;
		Iterator it;
		switch (style) {
			case TRIAL_VISIT_SCHEDULE:
				visitScheduleItems = trial.getVisitScheduleItems();
				break;
			default:
				visitScheduleItems = null;
		}
		VisitScheduleExcelVO result = ServiceUtil.createVisitScheduleExcel(visitScheduleItems, style,
				null, trialVO, null, null, null,
				visitScheduleItemDao,
				this.getProbandListStatusEntryDao(),
				this.getProbandListEntryDao(),
				this.getProbandAddressDao(),
				this.getUserDao());
		switch (style) {
			case TRIAL_VISIT_SCHEDULE:
				ServiceUtil.logSystemMessage(trial, result.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
						SystemMessageCodes.VISIT_SCHEDULE_ITEMS_EXPORTED, result, null, this.getJournalEntryDao());
				break;
			default:
		}
		return result;
	}

	@Override
	protected VisitScheduleExcelVO handleExportTravelExpensesVisitSchedule(
			AuthenticationVO auth, Long trialId, Long probandId) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		TrialOutVO trialVO = trialDao.toTrialOutVO(trial);
		ProbandDao probandDao = this.getProbandDao();
		Proband proband = CheckIDUtil.checkProbandId(probandId, probandDao);
		ProbandOutVO probandVO = probandVO = probandDao.toProbandOutVO(proband);
		VisitScheduleExcelWriter.Styles style = VisitScheduleExcelWriter.Styles.TRAVEL_EXPENSES_VISIT_SCHEDULE;
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		Collection visitScheduleItems;
		Iterator it;
		switch (style) {
			case TRAVEL_EXPENSES_VISIT_SCHEDULE:
				visitScheduleItems = visitScheduleItemDao.findByTrialGroupVisitProbandTravel(trialVO.getId(), null, null, probandVO.getId(), true, false, true, null);
				break;
			default:
				visitScheduleItems = null;
		}
		VisitScheduleExcelVO result = ServiceUtil.createVisitScheduleExcel(visitScheduleItems, style,
				probandVO, trialVO, null, null, null,
				visitScheduleItemDao,
				this.getProbandListStatusEntryDao(),
				this.getProbandListEntryDao(),
				this.getProbandAddressDao(),
				this.getUserDao());
		switch (style) {
			case TRAVEL_EXPENSES_VISIT_SCHEDULE:
				ServiceUtil.logSystemMessage(proband, result.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
						SystemMessageCodes.TRAVEL_EXPENSES_VISIT_SCHEDULE_EXPORTED, result, null, this.getJournalEntryDao());
				break;
			default:
		}
		return result;
	}

	@Override
	protected VisitScheduleExcelVO handleExportVisitAppointmentSchedule(
			AuthenticationVO auth, Long trialId, Long probandId, Long trialDepartmentId, Long probandDepartmentId, Date from, Date to) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = null;
		TrialOutVO trialVO = null;
		if (trialId != null) {
			trial = CheckIDUtil.checkTrialId(trialId, trialDao);
			trialVO = trialDao.toTrialOutVO(trial);
		}
		ProbandDao probandDao = this.getProbandDao();
		Proband proband = null;
		ProbandOutVO probandVO = null;
		if (probandId != null) {
			proband = CheckIDUtil.checkProbandId(probandId, probandDao);
			probandVO = probandDao.toProbandOutVO(proband);
		}
		DepartmentDao departmentDao = this.getDepartmentDao();
		DepartmentVO trialDepartmentVO = null;
		if (trialDepartmentId != null) {
			trialDepartmentVO = departmentDao.toDepartmentVO(CheckIDUtil.checkDepartmentId(trialDepartmentId, departmentDao));
		}
		if (probandDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(probandDepartmentId, departmentDao);
		}
		VisitScheduleExcelWriter.Styles style = VisitScheduleExcelWriter.Styles.PROBAND_APPOINTMENT_SCHEDULE;
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		Collection visitScheduleItems;
		Iterator it;
		switch (style) {
			case PROBAND_APPOINTMENT_SCHEDULE:
				visitScheduleItems = new ArrayList<VisitScheduleAppointmentVO>();
				it = visitScheduleItemDao.findByTrialDepartmentStatusTypeInterval(trialId, trialDepartmentId, probandDepartmentId, probandId, null, null,
						false, CommonUtil.dateToTimestamp(from), CommonUtil.dateToTimestamp(to)).iterator();
				while (it.hasNext()) {
					Object[] visitScheduleItemProband = (Object[]) it.next();
					VisitScheduleAppointmentVO visitScheduleItemProbandVO = visitScheduleItemDao.toVisitScheduleAppointmentVO((VisitScheduleItem) visitScheduleItemProband[0]);
					visitScheduleItemProbandVO.setProband(probandDao.toProbandOutVO((Proband) visitScheduleItemProband[1]));
					visitScheduleItems.add(visitScheduleItemProbandVO);
				}
				break;
			default:
				visitScheduleItems = null;
		}
		VisitScheduleExcelVO result = ServiceUtil.createVisitScheduleExcel(visitScheduleItems, style,
				probandVO, trialVO, trialDepartmentVO, from, to,
				visitScheduleItemDao,
				this.getProbandListStatusEntryDao(),
				this.getProbandListEntryDao(),
				this.getProbandAddressDao(),
				this.getUserDao());
		switch (style) {
			case PROBAND_APPOINTMENT_SCHEDULE:
				if (proband != null) {
					ServiceUtil.logSystemMessage(proband, result.getProband(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
							SystemMessageCodes.PROBAND_APPOINTMENT_SCHEDULE_EXPORTED, result, null, this.getJournalEntryDao());
				} else if (trial != null) { //not implemented atm
					ServiceUtil.logSystemMessage(trial, result.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
							SystemMessageCodes.PROBAND_APPOINTMENT_SCHEDULE_EXPORTED, result, null, this.getJournalEntryDao());
				} else {
					ServiceUtil.logSystemMessage(CoreUtil.getUser(), (UserOutVO) null, CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
							SystemMessageCodes.PROBAND_APPOINTMENT_SCHEDULE_EXPORTED, result,
							null, this.getJournalEntryDao());
				}
				break;
			default:
		}
		return result;
	}

	@Override
	protected String handleGenerateRandomizationList(AuthenticationVO auth, Long trialId, RandomizationMode mode, Integer n) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		ServiceUtil.checkTeamMemberUnblind(trial, CoreUtil.getUser());
		Randomization randomization = Randomization.getInstance(mode, trialDao, this.getProbandGroupDao(), this.getProbandListEntryDao(),
				this.getStratificationRandomizationListDao(), this.getProbandListEntryTagDao(), this.getInputFieldSelectionSetValueDao(), this.getProbandListEntryTagValueDao(),
				this.getRandomizationListCodeDao());
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		String result = randomization.generateRandomizationList(trial, n);
		logSystemMessage(trial, trialDao.toTrialOutVO(trial), now, user, randomization.getRandomizationListInfoVO());
		return result;
	}

	@Override
	protected InventoryBookingDurationSummaryVO handleGetBookingDurationSummary(
			AuthenticationVO auth, Long trialId, String calendar, Date from, Date to)
			throws Exception {
		InventoryBookingDurationSummaryVO result = new InventoryBookingDurationSummaryVO();
		if (trialId != null) {
			result.setTrial(this.getTrialDao().toTrialOutVO(CheckIDUtil.checkTrialId(trialId, this.getTrialDao())));
		}
		result.setStart(from);
		result.setStop(to);
		result.setCalendar(calendar);
		ServiceUtil.populateBookingDurationSummary(true, result, this.getInventoryBookingDao(), this.getInventoryStatusEntryDao());
		return result;
	}

	@Override
	protected Collection<String> handleGetCalendars(AuthenticationVO auth,
			Long trialDepartmentId, Long staffId, Long trialId,
			String calendarPrefix, Integer limit) throws Exception {
		if (trialDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(trialDepartmentId, this.getDepartmentDao());
		}
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (staffId != null) {
			CheckIDUtil.checkStaffId(staffId, this.getStaffDao());
		}
		return this.getDutyRosterTurnDao().findCalendars(trialDepartmentId, staffId, trialId, calendarPrefix, limit);
	}

	@Override
	protected Collection<ProbandStatusEntryOutVO> handleGetCollidingProbandStatusEntries(
			AuthenticationVO auth, Long probandListEntryId) throws Exception {
		ProbandListEntry probandListEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		ProbandGroup probandGroup = probandListEntry.getGroup();
		//if (probandGroup != null) {
		Collection collidingProbandStatusEntries = new HashSet();
		Long probandId = probandListEntry.getProband().getId();
		ProbandStatusEntryDao probandStatusEntryDao = this.getProbandStatusEntryDao();
		//Iterator<VisitScheduleItem> it = probandGroup.getVisitScheduleItems().iterator();
		Iterator<VisitScheduleItem> it = this.getVisitScheduleItemDao()
				.findByTrialGroupVisitProbandTravel(probandListEntry.getTrial().getId(), probandGroup != null ? probandGroup.getId() : null,
						null, probandListEntry.getProband().getId(), null, false, true, null)
				.iterator();
		while (it.hasNext()) {
			VisitScheduleItem expanded = it.next();
			collidingProbandStatusEntries
					.addAll(probandStatusEntryDao.findByProbandInterval(probandId, expanded.getStart(), expanded.getStop(), false, null));
		}
		probandStatusEntryDao.toProbandStatusEntryOutVOCollection(collidingProbandStatusEntries);
		return new ArrayList<ProbandStatusEntryOutVO>(collidingProbandStatusEntries);
		//} else {
		//	//we do not count collisions of subjects that have not been assigned to a group yet:
		//	return new ArrayList<ProbandStatusEntryOutVO>();
		//}
	}

	@Override
	protected Collection<ProbandStatusEntryOutVO> handleGetCollidingProbandStatusEntries(
			AuthenticationVO auth, Long visitScheduleItemId, Long probandId) throws Exception {
		VisitScheduleItem visitScheduleItem = CheckIDUtil.checkVisitScheduleItemId(visitScheduleItemId, this.getVisitScheduleItemDao());
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		}
		Collection collidingProbandStatusEntries;
		ProbandStatusEntryDao probandStatusEntryDao = this.getProbandStatusEntryDao();
		if (probandId != null) {
			VisitScheduleItem expanded = this.getVisitScheduleItemDao().findExpandedDateMode(visitScheduleItem.getId(), probandId).iterator().next();
			collidingProbandStatusEntries = probandStatusEntryDao.findByProbandInterval(probandId, expanded.getStart(), expanded.getStop(), false, null);
			probandStatusEntryDao.toProbandStatusEntryOutVOCollection(collidingProbandStatusEntries);
		} else {
			collidingProbandStatusEntries = new HashSet();
			ProbandGroup probandGroup = visitScheduleItem.getGroup();
			if (probandGroup != null) {
				Iterator<ProbandListEntry> listEntriesit = probandGroup.getProbandListEntries().iterator();
				while (listEntriesit.hasNext()) {
					ProbandListEntry probandListEntry = listEntriesit.next();
					Iterator<VisitScheduleItem> it = this.getVisitScheduleItemDao().findExpandedDateMode(visitScheduleItem.getId(), probandListEntry.getProband().getId())
							.iterator();
					while (it.hasNext()) {
						VisitScheduleItem expanded = it.next();
						collidingProbandStatusEntries.addAll(probandStatusEntryDao.findByProbandInterval(probandListEntry.getProband().getId(), expanded.getStart(),
								expanded.getStop(), false, null));
					}
				}
				probandStatusEntryDao.toProbandStatusEntryOutVOCollection(collidingProbandStatusEntries);
				collidingProbandStatusEntries = new ArrayList<ProbandStatusEntryOutVO>(collidingProbandStatusEntries);
			} else {
				Iterator<ProbandListEntry> listEntriesit = visitScheduleItem.getTrial().getProbandListEntries().iterator();
				while (listEntriesit.hasNext()) {
					ProbandListEntry probandListEntry = listEntriesit.next();
					Iterator<VisitScheduleItem> it = this.getVisitScheduleItemDao()
							.findExpandedDateModeGroup(visitScheduleItem.getId(), probandListEntry.getProband().getId(), null)
							.iterator();
					while (it.hasNext()) {
						VisitScheduleItem expanded = it.next();
						collidingProbandStatusEntries.addAll(probandStatusEntryDao.findByProbandInterval(probandListEntry.getProband().getId(), expanded.getStart(),
								expanded.getStop(), false, null));
					}
				}
				probandStatusEntryDao.toProbandStatusEntryOutVOCollection(collidingProbandStatusEntries);
				collidingProbandStatusEntries = new ArrayList<ProbandStatusEntryOutVO>(collidingProbandStatusEntries);
			}
		}
		return collidingProbandStatusEntries;
	}

	@Override
	protected Collection<StaffStatusEntryOutVO> handleGetCollidingStaffStatusEntries(AuthenticationVO auth, Long visitScheduleItemId, Long staffId) throws Exception {
		VisitScheduleItem visitScheduleItem = CheckIDUtil.checkVisitScheduleItemId(visitScheduleItemId, this.getVisitScheduleItemDao());
		if (staffId != null) {
			CheckIDUtil.checkStaffId(staffId, this.getStaffDao());
		}
		Collection collidingStaffStatusEntries = new HashSet();
		StaffStatusEntryDao staffStatusEntryDao = this.getStaffStatusEntryDao();
		Iterator<VisitScheduleItem> it = this.getVisitScheduleItemDao().findExpandedDateMode(visitScheduleItem.getId(), null).iterator();
		while (it.hasNext()) {
			VisitScheduleItem expanded = it.next();
			collidingStaffStatusEntries.addAll(staffStatusEntryDao.findByStaffInterval(staffId, expanded.getStart(), expanded.getStop(), false, true, true, false));
		}
		staffStatusEntryDao.toStaffStatusEntryOutVOCollection(collidingStaffStatusEntries);
		collidingStaffStatusEntries = new ArrayList<StaffStatusEntryOutVO>(collidingStaffStatusEntries);
		return collidingStaffStatusEntries;
	}

	@Override
	protected Collection<DutyRosterTurnOutVO> handleGetDutyRoster(AuthenticationVO auth, Long trialId,
			PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		DutyRosterTurnDao dutyRosterTurnDao = this.getDutyRosterTurnDao();
		Collection dutyRosterTurns = dutyRosterTurnDao.findByTrial(trialId, psf);
		dutyRosterTurnDao.toDutyRosterTurnOutVOCollection(dutyRosterTurns);
		return dutyRosterTurns;
	}

	@Override
	protected long handleGetDutyRosterCount(AuthenticationVO auth, Long trialId) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getDutyRosterTurnDao().getCount(null, trialId);
	}

	@Override
	protected Collection<DutyRosterTurnOutVO> handleGetDutyRosterInterval(
			AuthenticationVO auth, Long departmentId, Long statusId, Long staffId, boolean unassigned, Long trialId, Set<String> calendars, Date from, Date to, boolean sort)
			throws Exception {
		if (CommonUtil.DUTYROSTER_ICS_REALM.equals(CoreUtil.getUserContext().getJwtAudience())) {
			User user = CoreUtil.getUser();
			Staff identity = user != null ? user.getIdentity() : null;
			if (identity == null) {
				return new ArrayList<DutyRosterTurnOutVO>();
			}
			staffId = identity.getId();
			unassigned = false;
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (statusId != null) {
			CheckIDUtil.checkTrialStatusTypeId(statusId, this.getTrialStatusTypeDao());
		}
		if (staffId != null) {
			CheckIDUtil.checkStaffId(staffId, this.getStaffDao());
		}
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		DutyRosterTurnDao dutyRosterTurnDao = this.getDutyRosterTurnDao();
		Collection dutyRosterTurns = dutyRosterTurnDao.findByDepartmentStatusStaffTrialCalendarInterval(departmentId, statusId, staffId, unassigned, trialId, calendars,
				CommonUtil.dateToTimestamp(from), CommonUtil.dateToTimestamp(to));
		dutyRosterTurnDao.toDutyRosterTurnOutVOCollection(dutyRosterTurns);
		if (sort) {
			dutyRosterTurns = new ArrayList(dutyRosterTurns);
			Collections.sort((ArrayList) dutyRosterTurns, new DutyRosterTurnIntervalComparator(false));
		}
		return dutyRosterTurns;
	}

	@Override
	protected Collection<String> handleGetDutyRosterTurnTitles(
			AuthenticationVO auth, Long trialDepartmentId, Long staffId,
			Long trialId, String titleInfix, Integer limit) throws Exception {
		if (trialDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(trialDepartmentId, this.getDepartmentDao());
		}
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (staffId != null) {
			CheckIDUtil.checkStaffId(staffId, this.getStaffDao());
		}
		return this.getDutyRosterTurnDao().findTitles(trialDepartmentId, staffId, trialId, titleInfix, limit);
	}

	@Override
	protected ECRFOutVO handleGetEcrf(AuthenticationVO auth, Long ecrfId) throws Exception {
		ECRFDao ecrfDao = this.getECRFDao();
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, ecrfDao);
		ECRFOutVO result = ecrfDao.toECRFOutVO(ecrf);
		return result;
	}

	@Override
	protected long handleGetEcrfCount(AuthenticationVO auth, Long trialId, Long groupId, Long visitId, Boolean active) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (groupId != null) {
			CheckIDUtil.checkProbandGroupId(groupId, this.getProbandGroupDao());
		}
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		return this.getECRFDao().getCount(trialId, groupId, visitId, active);
	}

	@Override
	protected ECRFFieldOutVO handleGetEcrfField(AuthenticationVO auth, Long ecrfFieldId) throws Exception {
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		ECRFField ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldId, ecrfFieldDao);
		ECRFFieldOutVO result = ecrfFieldDao.toECRFFieldOutVO(ecrfField);
		return result;
	}

	@Override
	protected long handleGetEcrfFieldCount(AuthenticationVO auth, Long trialId, Long ecrfId) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (ecrfId != null) {
			CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		}
		return this.getECRFFieldDao().getCount(trialId, ecrfId, null, null);
	}

	@Override
	protected long handleGetEcrfFieldCount(AuthenticationVO auth, Long trialId, Long ecrfId, String section) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (ecrfId != null) {
			CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		}
		return this.getECRFFieldDao().getCount(trialId, ecrfId, section, null, null);
	}

	@Override
	protected Collection<ECRFFieldOutVO> handleGetEcrfFieldList(AuthenticationVO auth, Long trialId, Long ecrfId, boolean sort, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (ecrfId != null) {
			CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		}
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		Collection ecrfFields = ecrfFieldDao.findByTrialEcrfSeriesJs(trialId, ecrfId, sort, null, null, psf);
		ecrfFieldDao.toECRFFieldOutVOCollection(ecrfFields);
		return ecrfFields;
	}

	@Override
	protected Collection<ECRFFieldOutVO> handleGetEcrfFieldList(AuthenticationVO auth, Long trialId, Long ecrfId, String section, boolean sort, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (ecrfId != null) {
			CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		}
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		Collection ecrfFields = ecrfFieldDao.findByTrialEcrfSectionSeriesJs(trialId, ecrfId, section, sort, null, null, psf);
		ecrfFieldDao.toECRFFieldOutVOCollection(ecrfFields);
		return ecrfFields;
	}

	@Override
	protected Long handleGetEcrfFieldMaxPosition(AuthenticationVO auth, Long ecrfId, String section) throws Exception {
		if (ecrfId != null) {
			CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		}
		return this.getECRFFieldDao().findMaxPosition(ecrfId, section);
	}

	@Override
	protected Collection<String> handleGetEcrfFieldSections(AuthenticationVO auth, Long trialId, Long ecrfId, String sectionPrefix, Integer limit) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (ecrfId != null) {
			CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		}
		return this.getECRFFieldDao().findSections(trialId, ecrfId, sectionPrefix, limit);
	}

	@Override
	protected ECRFFieldStatusEntryOutVO handleGetEcrfFieldStatusEntry(
			AuthenticationVO auth, Long ecrfFieldStatusEntryId) throws Exception {
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		ECRFFieldStatusEntry ecrfFieldStatusEntry = CheckIDUtil.checkEcrfFieldStatusEntryId(ecrfFieldStatusEntryId, this.getECRFFieldStatusEntryDao());
		ECRFFieldStatusEntryOutVO result = ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVO(ecrfFieldStatusEntry);
		return result;
	}

	@Override
	protected long handleGetEcrfFieldStatusEntryCount(AuthenticationVO auth, ECRFFieldStatusQueue queue, Long trialId, Long departmentId, Long probandListEntryId,
			Long ecrfId, Long visitId, Long repeatIndex, boolean last) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		if (ecrfId != null) {
			CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
			checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, false);
			if (visitId != null) {
				CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
			}
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VISIT_ID_IS_NULL);
			}
		}
		return this.getECRFFieldStatusEntryDao().getCount(queue, trialId, departmentId, probandListEntryId, ecrfId, visitId, repeatIndex, last);
	}

	@Override
	protected long handleGetEcrfFieldStatusEntryCount(AuthenticationVO auth, ECRFFieldStatusQueue queue, Long probandListEntryId, Long visitId, Long repeatIndex, Long ecrfFieldId, Long index,
			boolean last,
			Boolean initial, Boolean updated, Boolean proposed, Boolean resolved) throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		CheckIDUtil.checkEcrfFieldId(ecrfFieldId, this.getECRFFieldDao());
		checkEcrfRepeatIndex(this.getECRFFieldDao().load(ecrfFieldId).getEcrf(), repeatIndex, true);
		return this.getECRFFieldStatusEntryDao().getCount(queue, probandListEntryId, visitId, repeatIndex, ecrfFieldId, index, last, initial, updated, proposed, resolved);
	}

	@Override
	protected long handleGetEcrfFieldStatusEntryCount(AuthenticationVO auth, ECRFFieldStatusQueue queue, Long trialId, Long departmentId, Long probandListEntryId,
			Long ecrfId, Long visitId, Long repeatIndex, String section, boolean last) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		if (ecrfId != null) {
			CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
			checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, false);
			if (visitId != null) {
				CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
			}
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VISIT_ID_IS_NULL);
			}
		}
		return this.getECRFFieldStatusEntryDao().getCount(queue, trialId, departmentId, probandListEntryId, ecrfId, visitId, repeatIndex, section, last);
	}

	@Override
	protected Collection<ECRFFieldStatusEntryOutVO> handleGetEcrfFieldStatusEntryList(AuthenticationVO auth, ECRFFieldStatusQueue queue, Long probandListEntryId, Long visitId, Long repeatIndex,
			Long ecrfFieldId,
			Long index, boolean last, boolean sort, PSFVO psf) throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		CheckIDUtil.checkEcrfFieldId(ecrfFieldId, this.getECRFFieldDao());
		checkEcrfRepeatIndex(this.getECRFFieldDao().load(ecrfFieldId).getEcrf(), repeatIndex, true);
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		Collection statusEntries = ecrfFieldStatusEntryDao.findByListEntryVisitEcrfFieldIndex(queue, probandListEntryId, visitId, repeatIndex, ecrfFieldId, index, last, sort, psf);
		ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVOCollection(statusEntries);
		return statusEntries;
	}

	@Override
	protected Collection<ECRFFieldStatusEntryOutVO> handleGetEcrfFieldStatusEntryLog(AuthenticationVO auth, ECRFFieldStatusQueue queue, Long trialId, Long departmentId,
			Long probandListEntryId,
			Long ecrfId, Long visitId, Long repeatIndex, boolean last, boolean sort, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		if (ecrfId != null) {
			ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
			Visit visit = null;
			if (visitId != null) {
				visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
			}
			checkEcrfVisit(ecrf, visit);
			checkEcrfRepeatIndex(ecrf, repeatIndex, false);
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_ID_NOT_NULL);
			}
		}
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		Collection statusEntries = ecrfFieldStatusEntryDao.getLog(queue, trialId, departmentId, probandListEntryId, ecrfId, visitId, repeatIndex, last, sort, psf);
		ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVOCollection(statusEntries);
		return statusEntries;
	}

	@Override
	protected Collection<ECRFFieldStatusEntryOutVO> handleGetEcrfFieldStatusEntryLog(AuthenticationVO auth, ECRFFieldStatusQueue queue, Long trialId, Long departmentId,
			Long probandListEntryId,
			Long ecrfId, Long visitId, Long repeatIndex, String section, boolean last, boolean sort, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		if (ecrfId != null) {
			ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
			Visit visit = null;
			if (visitId != null) {
				visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
			}
			checkEcrfVisit(ecrf, visit);
			checkEcrfRepeatIndex(ecrf, repeatIndex, false);
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_ID_NOT_NULL);
			}
		}
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		Collection statusEntries = ecrfFieldStatusEntryDao.getLog(queue, trialId, departmentId, probandListEntryId, ecrfId, visitId, repeatIndex, section, last, sort, psf);
		ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVOCollection(statusEntries);
		return statusEntries;
	}

	@Override
	protected ECRFFieldValuesOutVO handleGetEcrfFieldValue(AuthenticationVO auth, Long probandListEntryId, Long visitId, Long repeatIndex, Long ecrfFieldId, Long index)
			throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao);
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		ECRFField ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldId, ecrfFieldDao);
		checkEcrfRepeatIndex(this.getECRFFieldDao().load(ecrfFieldId).getEcrf(), repeatIndex, true);
		VisitOutVO visitVO = null;
		if (visitId != null) {
			visitVO = this.getVisitDao().toVisitOutVO(CheckIDUtil.checkVisitId(visitId, this.getVisitDao()));
		}
		checkEcrfFieldValueIndex(ecrfField, probandListEntryId, visitVO != null ? visitVO.getId() : null, repeatIndex, ecrfFieldId, index, true);
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		ECRFFieldValuesOutVO result = new ECRFFieldValuesOutVO();
		Iterator<ECRFFieldValue> it = ecrfFieldValueDao
				.findByListEntryVisitEcrfFieldIndex(probandListEntryId, visitVO != null ? visitVO.getId() : null, repeatIndex, ecrfFieldId, index, false, true, null).iterator();
		if (it.hasNext()) {
			while (it.hasNext()) {
				ECRFFieldValue ecrfFieldValue = it.next();
				result.getPageValues().add(ecrfFieldValueDao.toECRFFieldValueOutVO(ecrfFieldValue));
				if (!CommonUtil.isEmptyString(ecrfFieldValue.getEcrfField().getJsVariableName()) && ecrfField.getEcrf().isEnableBrowserFieldCalculation()
						&& Settings.getBoolean(SettingCodes.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
								DefaultSettings.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
					result.getJsValues().add(ecrfFieldValueDao.toECRFFieldValueJsonVO(ecrfFieldValue)); // always return a js value?
				}
			}
		} else {
			Long presetIndex = index;
			if (presetIndex == null && ecrfField.isSeries()) {
				presetIndex = 0l;
			}
			result.getPageValues().add(
					ServiceUtil.createPresetEcrfFieldOutValue(probandListEntryDao.toProbandListEntryOutVO(listEntry), visitVO, repeatIndex,
							ecrfFieldDao.toECRFFieldOutVO(ecrfField), presetIndex, null,
							this.getECRFFieldStatusEntryDao(), this.getECRFFieldStatusTypeDao()));
			if (!CommonUtil.isEmptyString(ecrfField.getJsVariableName()) && ecrfField.getEcrf().isEnableBrowserFieldCalculation()
					&& Settings.getBoolean(SettingCodes.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
							DefaultSettings.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
				result.getJsValues()
						.add(ServiceUtil.createPresetEcrfFieldJsonValue(ecrfField, visitVO != null ? visitVO.getId() : null, repeatIndex, presetIndex,
								this.getInputFieldSelectionSetValueDao()));
			}
		}
		return result;
	}

	@Override
	protected ECRFFieldValuesOutVO handleGetEcrfFieldValue(AuthenticationVO auth, Long probandListEntryId, Long visitId, Long repeatIndex, Long ecrfFieldId, Long index, boolean auditTrail,
			boolean sort,
			PSFVO psf)
			throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		ECRFField ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldId, this.getECRFFieldDao());
		checkEcrfRepeatIndex(this.getECRFFieldDao().load(ecrfFieldId).getEcrf(), repeatIndex, true);
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		checkEcrfFieldValueIndex(ecrfField, probandListEntryId, visitId, repeatIndex, ecrfFieldId, index, true);
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		ECRFFieldValuesOutVO result = new ECRFFieldValuesOutVO();
		Iterator<ECRFFieldValue> it = ecrfFieldValueDao.findByListEntryVisitEcrfFieldIndex(probandListEntryId, visitId, repeatIndex, ecrfFieldId, index, auditTrail, sort, psf).iterator();
		if (it.hasNext()) {
			while (it.hasNext()) {
				ECRFFieldValue ecrfFieldValue = it.next();
				result.getPageValues().add(ecrfFieldValueDao.toECRFFieldValueOutVO(ecrfFieldValue));
				if (!CommonUtil.isEmptyString(ecrfFieldValue.getEcrfField().getJsVariableName()) && ecrfField.getEcrf().isEnableBrowserFieldCalculation()
						&& Settings.getBoolean(SettingCodes.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
								DefaultSettings.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
					result.getJsValues().add(ecrfFieldValueDao.toECRFFieldValueJsonVO(ecrfFieldValue)); // always return a js value?
				}
			}
		}
		return result;
	}

	@Override
	protected ECRFFieldValueOutVO handleGetEcrfFieldValueById(AuthenticationVO auth, Long ecrfFieldValueId) throws Exception {
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		return ecrfFieldValueDao.toECRFFieldValueOutVO(CheckIDUtil.checkEcrfFieldValueId(ecrfFieldValueId, ecrfFieldValueDao));
	}

	@Override
	protected FileContentOutVO handleGetEcrfFieldValueFileContent(AuthenticationVO auth, Long ecrfFieldValueId) throws Exception {
		ECRFFieldValue ecrfFieldValue = CheckIDUtil.checkEcrfFieldValueId(ecrfFieldValueId, this.getECRFFieldValueDao());
		return this.getFileDao().toFileContentOutVO(ServiceUtil.getInputFieldValueFile(ecrfFieldValue.getValue()));
	}

	@Override
	protected FileStreamOutVO handleGetEcrfFieldValueFileStream(AuthenticationVO auth, Long ecrfFieldValueId) throws Exception {
		ECRFFieldValue ecrfFieldValue = CheckIDUtil.checkEcrfFieldValueId(ecrfFieldValueId, this.getECRFFieldValueDao());
		return this.getFileDao().toFileStreamOutVO(ServiceUtil.getInputFieldValueFile(ecrfFieldValue.getValue()));
	}

	@Override
	protected FileContentOutVO handleGetProbandListEntryTagValueFileContent(AuthenticationVO auth, Long probandListEntryTagValueId) throws Exception {
		ProbandListEntryTagValue tagValue = CheckIDUtil.checkProbandListEntryTagValueId(probandListEntryTagValueId, this.getProbandListEntryTagValueDao());
		return this.getFileDao().toFileContentOutVO(ServiceUtil.getInputFieldValueFile(tagValue.getValue()));
	}

	@Override
	protected FileStreamOutVO handleGetProbandListEntryTagValueFileStream(AuthenticationVO auth, Long probandListEntryTagValueId) throws Exception {
		ProbandListEntryTagValue tagValue = CheckIDUtil.checkProbandListEntryTagValueId(probandListEntryTagValueId, this.getProbandListEntryTagValueDao());
		return this.getFileDao().toFileStreamOutVO(ServiceUtil.getInputFieldValueFile(tagValue.getValue()));
	}

	@Override
	protected long handleGetEcrfFieldValueCount(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String fieldQuery) throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, true);
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		return this.getECRFFieldValueDao().getCountField(probandListEntryId, ecrfId, visitId, repeatIndex, fieldQuery);
	}

	@Override
	protected long handleGetEcrfFieldValueCount(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, boolean excludeAuditTrail) throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, true);
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		return this.getECRFFieldValueDao().getCount(probandListEntryId, ecrfId, visitId, repeatIndex, excludeAuditTrail, null, null);
	}

	@Override
	protected long handleGetEcrfFieldValueCount(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section, boolean excludeAuditTrail)
			throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, true);
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		return this.getECRFFieldValueDao().getCount(probandListEntryId, ecrfId, visitId, repeatIndex, section, excludeAuditTrail, null);
	}

	@Override
	protected long handleGetEcrfFieldValueCount(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section, Long index, String fieldQuery)
			throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, true);
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		index = limitEcrfFieldValueIndex(ecrfId, visitId, repeatIndex, section, index, probandListEntryId);
		return this.getECRFFieldValueDao().getCountField(probandListEntryId, ecrfId, visitId, repeatIndex, section, index, fieldQuery);
	}

	@Override
	protected Collection<ECRFFieldValueOutVO> handleGetEcrfFieldValueLog(AuthenticationVO auth, Long trialId, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, boolean sort,
			PSFVO psf)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		if (ecrfId != null) {
			ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
			Visit visit = null;
			if (visitId != null) {
				visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
			}
			checkEcrfVisit(ecrf, visit);
			checkEcrfRepeatIndex(ecrf, repeatIndex, false);
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_ID_NOT_NULL);
			}
		}
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		Collection fieldValues = ecrfFieldValueDao.getLog(trialId, probandListEntryId, ecrfId, visitId, repeatIndex, sort, psf);
		ecrfFieldValueDao.toECRFFieldValueOutVOCollection(fieldValues);
		return fieldValues;
	}

	@Override
	protected Collection<ECRFFieldValueOutVO> handleGetEcrfFieldValueLog(AuthenticationVO auth, Long trialId, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section,
			boolean sort,
			PSFVO psf)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		if (ecrfId != null) {
			ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
			Visit visit = null;
			if (visitId != null) {
				visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
			}
			checkEcrfVisit(ecrf, visit);
			checkEcrfRepeatIndex(ecrf, repeatIndex, false);
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_ID_NOT_NULL);
			}
		}
		ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
		Collection fieldValues = ecrfFieldValueDao.getLog(trialId, probandListEntryId, ecrfId, visitId, repeatIndex, section, sort, psf);
		ecrfFieldValueDao.toECRFFieldValueOutVOCollection(fieldValues);
		return fieldValues;
	}

	@Override
	protected ECRFFieldValuesOutVO handleGetEcrfFieldValues(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, boolean addSeries, boolean loadAllJsValues,
			String fieldQuery,
			PSFVO psf)
			throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao));
		ECRFOutVO ecrfVO = this.getECRFDao().toECRFOutVO(CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao()));
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, true);
		VisitOutVO visitVO = null;
		if (visitId != null) {
			visitVO = this.getVisitDao().toVisitOutVO(CheckIDUtil.checkVisitId(visitId, this.getVisitDao()));
		}
		return ServiceUtil.getEcrfFieldValues(listEntryVO, ecrfVO, visitVO, repeatIndex, addSeries,
				ecrfVO.isEnableBrowserFieldCalculation() && Settings.getBoolean(SettingCodes.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
						DefaultSettings.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION),
				loadAllJsValues, fieldQuery, psf, this.getECRFFieldDao(),
				this.getECRFFieldValueDao(), this.getInputFieldSelectionSetValueDao(), this.getECRFFieldStatusEntryDao(),
				this.getECRFFieldStatusTypeDao());
	}

	@Override
	protected ECRFFieldValuesOutVO handleGetEcrfFieldValues(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section, Long index,
			boolean addSeries,
			boolean loadAllJsValues, String fieldQuery, PSFVO psf)
			throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao));
		ECRFOutVO ecrfVO = this.getECRFDao().toECRFOutVO(CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao()));
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, true);
		VisitOutVO visitVO = null;
		if (visitId != null) {
			visitVO = this.getVisitDao().toVisitOutVO(CheckIDUtil.checkVisitId(visitId, this.getVisitDao()));
		}
		return getEcrfFieldValues(listEntryVO, ecrfVO, visitVO, repeatIndex, section, index, addSeries,
				ecrfVO.isEnableBrowserFieldCalculation() && Settings.getBoolean(SettingCodes.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
						DefaultSettings.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION),
				loadAllJsValues, fieldQuery, psf);
	}

	@Override
	protected Long handleGetEcrfFieldValuesSectionMaxIndex(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section) throws Exception {
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		// over all subjects (no list entry) also over all entries, if no entry is given:
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, probandListEntryId != null);
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		if (this.getECRFFieldDao().getCount(null, ecrfId, section, true, null) == 0l) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_SERIES_SECTION_WITH_NO_FIELDS, section);
		}
		return this.getECRFFieldValueDao().getMaxIndex(probandListEntryId, ecrfId, visitId, repeatIndex, section);
	}

	@Override
	protected Long handleGetEcrfMaxRepeatIndex(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId) throws Exception {
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
		Visit visit = null;
		if (visitId != null) {
			visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		checkEcrfVisit(ecrf, visit);
		return this.getECRFStatusEntryDao().getMaxRepeatIndex(probandListEntryId, ecrfId, visitId);
	}

	@Override
	protected Collection<ECRFOutVO> handleGetEcrfList(AuthenticationVO auth, Long trialId, Boolean active, boolean sort, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		ECRFDao ecrfDao = this.getECRFDao();
		Collection ecrfs = ecrfDao.findByTrialActiveSorted(trialId, active, sort, psf);
		ecrfDao.toECRFOutVOCollection(ecrfs);
		return ecrfs;
	}

	@Override
	protected Collection<ECRFVisitVO> handleGetEcrfVisitList(AuthenticationVO auth, Long probandListEntryId, Boolean active, Long ecrfStatusTypeId, Boolean valueLockdown,
			Boolean done, Boolean validated,
			Boolean review, Boolean verified, PSFVO psf) throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		if (ecrfStatusTypeId != null) {
			CheckIDUtil.checkEcrfStatusTypeId(ecrfStatusTypeId, this.getECRFStatusTypeDao());
		}
		ECRFDao ecrfDao = this.getECRFDao();
		VisitDao visitDao = this.getVisitDao();
		ArrayList<ECRFVisitVO> result = new ArrayList<ECRFVisitVO>();
		Iterator<Object[]> it = ecrfDao
				.findByListEntryActiveDoneValidatedReviewVerifiedSorted(probandListEntryId, active, ecrfStatusTypeId, valueLockdown, done, validated, review, verified, false, psf)
				.iterator();
		while (it.hasNext()) {
			Object[] ecrfVisit = it.next();
			ECRFVisitVO ecrfVisitVO = new ECRFVisitVO();
			ecrfVisitVO.setEcrf(ecrfDao.toECRFOutVO((ECRF) ecrfVisit[0]));
			ecrfVisitVO.setVisit(visitDao.toVisitOutVO((Visit) ecrfVisit[1]));
			ecrfVisitVO.setRepeatIndex((Long) ecrfVisit[2]);
			result.add(ecrfVisitVO);
		}
		return result;
	}

	@Override
	protected Collection<ECRFOutVO> handleGetEcrfList(AuthenticationVO auth, Long trialId, Long groupId, Long visitId, Boolean active, boolean sort, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (groupId != null) {
			CheckIDUtil.checkProbandGroupId(groupId, this.getProbandGroupDao());
		}
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		ECRFDao ecrfDao = this.getECRFDao();
		Collection ecrfs = ecrfDao.findByTrialGroupVisitActiveSorted(trialId, groupId, visitId, active, sort, psf);
		ecrfDao.toECRFOutVOCollection(ecrfs);
		return ecrfs;
	}

	@Override
	protected ECRFProgressVO handleGetEcrfProgress(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, boolean sectionDetail)
			throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao));
		ECRFDao ecrfDao = this.getECRFDao();
		ECRFOutVO ecrfVO = ecrfDao.toECRFOutVO(CheckIDUtil.checkEcrfId(ecrfId, ecrfDao));
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, true);
		VisitOutVO visitVO = null;
		if (visitId != null) {
			visitVO = this.getVisitDao().toVisitOutVO(CheckIDUtil.checkVisitId(visitId, this.getVisitDao()));
		}
		return ServiceUtil.populateEcrfProgress(listEntryVO, ecrfVO, visitVO, repeatIndex, false, false, sectionDetail, true, null, null,
				this.getECRFStatusEntryDao(), this.getSignatureDao(), this.getECRFFieldDao(), this.getECRFFieldValueDao(), this.getECRFFieldStatusEntryDao(),
				this.getVisitScheduleItemDao());
	}

	@Override
	protected ECRFProgressVO handleGetEcrfProgress(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section)
			throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao));
		ECRFDao ecrfDao = this.getECRFDao();
		ECRFOutVO ecrfVO = ecrfDao.toECRFOutVO(CheckIDUtil.checkEcrfId(ecrfId, ecrfDao));
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, true);
		VisitOutVO visitVO = null;
		if (visitId != null) {
			visitVO = this.getVisitDao().toVisitOutVO(CheckIDUtil.checkVisitId(visitId, this.getVisitDao()));
		}
		return ServiceUtil.populateEcrfProgress(listEntryVO, ecrfVO, visitVO, repeatIndex, false, false, null, null, section, true,
				this.getECRFStatusEntryDao(), this.getSignatureDao(), this.getECRFFieldDao(), this.getECRFFieldValueDao(), this.getECRFFieldStatusEntryDao(),
				this.getVisitScheduleItemDao());
	}

	@Override
	protected ECRFProgressSummaryVO handleGetEcrfProgressSummary(AuthenticationVO auth, Long probandListEntryId, boolean ecrfDetail, boolean sectionDetail)
			throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao));
		return createEcrfProgessSummary(listEntryVO, ecrfDetail, sectionDetail, false, false, null, null);
	}

	@Override
	protected SignatureVO handleGetEcrfSignature(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex) throws Exception {
		ECRFStatusEntry statusEntry = checkEcrfStatusEntry(probandListEntryId, ecrfId, visitId, repeatIndex);
		SignatureDao signatureDao = this.getSignatureDao();
		Signature signature = signatureDao.findRecentSignature(SignatureModule.ECRF_SIGNATURE, statusEntry.getId());
		if (signature == null) {
			ServiceException e = L10nUtil.initServiceException(ServiceExceptionCodes.NO_SIGNATURE);
			e.setLogError(false);
			throw e;
		}
		SignatureVO result = signatureDao.toSignatureVO(signature);
		result.setDescription(EntitySignature.getDescription(result));
		return result;
	}

	@Override
	protected ECRFStatusEntryVO handleGetEcrfStatusEntry(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex) throws Exception {
		ECRFStatusEntry statusEntry = checkEcrfStatusEntry(probandListEntryId, ecrfId, visitId, repeatIndex);
		return this.getECRFStatusEntryDao().toECRFStatusEntryVO(statusEntry);
	}

	@Override
	protected long handleGetEcrfStatusEntryCount(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusTypeId, Boolean valueLockdown,
			Boolean done,
			Boolean validated,
			Boolean review, Boolean verified) throws Exception {
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		if (ecrfId != null) {
			ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
			Visit visit = null;
			if (visitId != null) {
				visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
			}
			checkEcrfVisit(ecrf, visit);
			checkEcrfRepeatIndex(ecrf, repeatIndex, false);
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_ID_NOT_NULL);
			}
		}
		if (ecrfStatusTypeId != null) {
			CheckIDUtil.checkEcrfStatusTypeId(ecrfStatusTypeId, this.getECRFStatusTypeDao());
		}
		return this.getECRFStatusEntryDao().getCount(probandListEntryId, ecrfId, visitId, repeatIndex, ecrfStatusTypeId, valueLockdown, done, validated,
				review, verified);
	}

	@Override
	protected Collection<TrialOutVO> handleGetEcrfTrialList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		TrialDao trialDao = this.getTrialDao();
		Collection trials = trialDao.findByEcrfs(departmentId, false, psf);
		trialDao.toTrialOutVOCollection(trials);
		return trials;
	}

	@Override
	protected InquiryOutVO handleGetInquiry(AuthenticationVO auth, Long inquiryId) throws Exception {
		InquiryDao inquiryDao = this.getInquiryDao();
		Inquiry inquiry = CheckIDUtil.checkInquiryId(inquiryId, inquiryDao);
		Trial trial = inquiry.getTrial();
		InputField field = inquiry.getField();
		InquiryOutVO result = inquiryDao.toInquiryOutVO(inquiry);
		return result;
	}

	@Override
	protected Collection<String> handleGetInquiryCategories(AuthenticationVO auth, Long trialId,
			String categoryPrefix, Boolean active, Boolean signupActive, Integer limit) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getInquiryDao().findCategories(trialId, categoryPrefix, active, signupActive, limit);
	}

	@Override
	protected Collection<InquiryOutVO> handleGetInquiryList(AuthenticationVO auth, Long trialId, Boolean active, Boolean signupActive) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		InquiryDao inquiryDao = this.getInquiryDao();
		Collection inquiries = inquiryDao.findByParticipantsActiveSorted(trialId, active, signupActive);
		inquiryDao.toInquiryOutVOCollection(inquiries);
		return inquiries;
	}

	@Override
	protected Collection<InquiryOutVO> handleGetInquiryList(AuthenticationVO auth, Long trialId, Boolean active, Boolean signupActive, Long probandId) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		}
		InquiryDao inquiryDao = this.getInquiryDao();
		Collection inquiries = inquiryDao.findByTrialActiveExcelProbandSorted(trialId, active, signupActive, null, probandId);
		inquiryDao.toInquiryOutVOCollection(inquiries);
		return inquiries;
	}

	@Override
	protected Collection<InquiryOutVO> handleGetInquiryList(AuthenticationVO auth, Long trialId, Boolean active, Boolean signupActive,
			boolean sort, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		InquiryDao inquiryDao = this.getInquiryDao();
		Collection inquiries = inquiryDao.findByTrialActiveJs(trialId, active, signupActive, sort, null, psf);
		inquiryDao.toInquiryOutVOCollection(inquiries);
		return inquiries;
	}

	@Override
	protected Collection<InquiryOutVO> handleGetInquiryList(AuthenticationVO auth, Long trialId,
			String category, Boolean active, Boolean signupActive, boolean sort, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		InquiryDao inquiryDao = this.getInquiryDao();
		Collection inquiries = inquiryDao.findByTrialCategoryActiveJs(trialId, category, active, signupActive, sort, null, psf);
		inquiryDao.toInquiryOutVOCollection(inquiries);
		return inquiries;
	}

	@Override
	protected Long handleGetInquiryMaxPosition(AuthenticationVO auth, Long trialId, String category) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getInquiryDao().findMaxPosition(trialId, category);
	}

	@Override
	protected InquiryValuesOutVO handleGetInquiryPresetValues(
			AuthenticationVO auth, Long trialId, Boolean active, Boolean signupActive,
			boolean sort, boolean loadAllJsValues, PSFVO psf) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		InquiryDao inquiryDao = this.getInquiryDao();
		InquiryValuesOutVO result = new InquiryValuesOutVO();
		Iterator<Inquiry> inquiriesIt = inquiryDao.findByTrialActiveJs(trialId, active, signupActive, sort, null, psf).iterator();
		while (inquiriesIt.hasNext()) {
			Inquiry inquiry = inquiriesIt.next();
			result.getPageValues().add(ServiceUtil.createPresetInquiryOutValue(null, inquiryDao.toInquiryOutVO(inquiry), null, null));
			if (!loadAllJsValues && !CommonUtil.isEmptyString(inquiry.getJsVariableName())
					&& Settings.getBoolean(SettingCodes.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
							DefaultSettings.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
				result.getJsValues().add(ServiceUtil.createPresetInquiryJsonValue(inquiry, inputFieldSelectionSetValueDao));
			}
		}
		if (loadAllJsValues && Settings.getBoolean(SettingCodes.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
				DefaultSettings.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
			inquiriesIt = inquiryDao.findByTrialActiveJs(trialId, active, signupActive, false, true, null).iterator();
			while (inquiriesIt.hasNext()) {
				Inquiry inquiry = inquiriesIt.next();
				result.getJsValues().add(ServiceUtil.createPresetInquiryJsonValue(inquiry, inputFieldSelectionSetValueDao));
			}
		}
		return result;
	}

	@Override
	protected InquiryValuesOutVO handleGetInquiryPresetValues(
			AuthenticationVO auth, Long trialId, String category, Boolean active, Boolean signupActive,
			boolean sort, boolean loadAllJsValues, PSFVO psf) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		InquiryDao inquiryDao = this.getInquiryDao();
		InquiryValuesOutVO result = new InquiryValuesOutVO();
		Iterator<Inquiry> inquiriesIt = inquiryDao.findByTrialCategoryActiveJs(trialId, category, active, signupActive, sort, null, psf).iterator();
		while (inquiriesIt.hasNext()) {
			Inquiry inquiry = inquiriesIt.next();
			result.getPageValues().add(ServiceUtil.createPresetInquiryOutValue(null, inquiryDao.toInquiryOutVO(inquiry), null, null));
			if (!loadAllJsValues && !CommonUtil.isEmptyString(inquiry.getJsVariableName())
					&& Settings.getBoolean(SettingCodes.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
							DefaultSettings.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
				result.getJsValues().add(ServiceUtil.createPresetInquiryJsonValue(inquiry, inputFieldSelectionSetValueDao));
			}
		}
		if (loadAllJsValues && Settings.getBoolean(SettingCodes.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
				DefaultSettings.INQUIRY_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
			inquiriesIt = inquiryDao.findByTrialCategoryActiveJs(trialId, category, active, signupActive, false, true, null).iterator();
			while (inquiriesIt.hasNext()) {
				Inquiry inquiry = inquiriesIt.next();
				result.getJsValues().add(ServiceUtil.createPresetInquiryJsonValue(inquiry, inputFieldSelectionSetValueDao));
			}
		}
		return result;
	}

	@Override
	protected ECRFFieldStatusEntryOutVO handleGetLastEcrfFieldStatusEntry(AuthenticationVO auth, ECRFFieldStatusQueue queue, Long probandListEntryId, Long visitId, Long repeatIndex,
			Long ecrfFieldId, Long index)
			throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		CheckIDUtil.checkEcrfFieldId(ecrfFieldId, this.getECRFFieldDao());
		checkEcrfRepeatIndex(this.getECRFFieldDao().load(ecrfFieldId).getEcrf(), repeatIndex, true);
		ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
		ECRFFieldStatusEntry ecrfFieldStatusEntry = ecrfFieldStatusEntryDao.findLastStatus(queue, probandListEntryId, visitId, repeatIndex, ecrfFieldId, index);
		if (ecrfFieldStatusEntry != null) {
			return ecrfFieldStatusEntryDao.toECRFFieldStatusEntryOutVO(ecrfFieldStatusEntry);
		}
		return null;
	}

	@Override
	protected ProbandGroupOutVO handleGetProbandGroup(AuthenticationVO auth, Long probandGroupId)
			throws Exception {
		ProbandGroupDao probandGroupDao = this.getProbandGroupDao();
		ProbandGroup probandGroup = CheckIDUtil.checkProbandGroupId(probandGroupId, probandGroupDao);
		ProbandGroupOutVO result = probandGroupDao.toProbandGroupOutVO(probandGroup);
		return result;
	}

	@Override
	protected long handleGetProbandGroupCount(
			AuthenticationVO auth, Long trialId) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getProbandGroupDao().getCount(trialId);
	}

	@Override
	protected Collection<ProbandGroupOutVO> handleGetProbandGroupList(
			AuthenticationVO auth, Long trialId, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		ProbandGroupDao probandGroupDao = this.getProbandGroupDao();
		Collection probandGroups = probandGroupDao.findByTrial(trialId, psf);
		probandGroupDao.toProbandGroupOutVOCollection(probandGroups);
		return probandGroups;
	}

	@Override
	protected ProbandListEntryOutVO handleGetProbandListEntry(
			AuthenticationVO auth, Long probandListEntryId) throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry probandListEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao);
		ProbandListEntryOutVO result = probandListEntryDao.toProbandListEntryOutVO(probandListEntry);
		return result;
	}

	@Override
	protected long handleGetProbandListEntryCount(
			AuthenticationVO auth, Long trialId, Long departmentId, Long probandGroupId, Long probandId, boolean total) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (probandGroupId != null) {
			CheckIDUtil.checkProbandGroupId(probandGroupId, this.getProbandGroupDao());
		}
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		}
		return this.getProbandListEntryDao().getTrialDepartmentGroupProbandCount(trialId, departmentId, probandGroupId, probandId, total);
	}

	@Override
	protected Collection<ProbandListEntryOutVO> handleGetProbandListEntryList(
			AuthenticationVO auth, Long trialId, Long departmentId, Long probandGroupId, Long probandId, boolean total, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (probandGroupId != null) {
			CheckIDUtil.checkProbandGroupId(probandGroupId, this.getProbandGroupDao());
		}
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		}
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		Collection listEntries = probandListEntryDao.findByTrialDepartmentGroupProbandCountPerson(trialId, departmentId, probandGroupId, probandId, total, null, psf);
		probandListEntryDao.toProbandListEntryOutVOCollection(listEntries);
		return listEntries;
	}

	@Override
	protected Long handleGetProbandListEntryMaxPosition(AuthenticationVO auth, Long trialId)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getProbandListEntryDao().findMaxPosition(trialId);
	}

	@Override
	protected ProbandListEntryTagOutVO handleGetProbandListEntryTag(
			AuthenticationVO auth, Long probandListEntryTagId) throws Exception {
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		ProbandListEntryTag probandListEntryTag = CheckIDUtil.checkProbandListEntryTagId(probandListEntryTagId, probandListEntryTagDao);
		ProbandListEntryTagOutVO result = probandListEntryTagDao.toProbandListEntryTagOutVO(probandListEntryTag);
		return result;
	}

	@Override
	protected long handleGetProbandListEntryTagCount(AuthenticationVO auth, Long trialId, Boolean startDate) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getProbandListEntryTagDao().getCount(trialId, startDate);
	}

	@Override
	protected Collection<ProbandListEntryTagValueOutVO> handleGetProbandListEntryTagInputFieldValues(
			AuthenticationVO auth, Long probandListEntryId, Long inputFieldId)
			throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		CheckIDUtil.checkInputFieldId(inputFieldId, this.getInputFieldDao());
		ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
		Collection probandListEntryTagFieldValues = probandListEntryTagValueDao.findByListEntryField(probandListEntryId, inputFieldId);
		probandListEntryTagValueDao.toProbandListEntryTagValueOutVOCollection(probandListEntryTagFieldValues);
		return probandListEntryTagFieldValues;
	}

	@Override
	protected Collection<ProbandListEntryTagValueJsonVO> handleGetProbandListEntryTagJsonValues(AuthenticationVO auth, Long probandListEntryId, boolean sort, PSFVO psf)
			throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao));
		ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
		return ServiceUtil.getProbandListEntryTagJsonValues(probandListEntryTagValueDao.findByListEntryJs(listEntryVO.getId(), sort, null, psf),
				false, probandListEntryTagValueDao, this.getInputFieldSelectionSetValueDao());
	}

	@Override
	protected Collection<ProbandListEntryTagOutVO> handleGetProbandListEntryTagList(
			AuthenticationVO auth, Long trialId, Long probandId, Boolean stratification) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		}
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		Collection listTagValues = probandListEntryTagDao.findByTrialExcelEcrfStratificationProbandSorted(trialId, null, null, stratification, probandId);
		probandListEntryTagDao.toProbandListEntryTagOutVOCollection(listTagValues);
		return listTagValues;
	}

	@Override
	protected Collection<ProbandListEntryTagOutVO> handleGetProbandListEntryTagList(
			AuthenticationVO auth, Long trialId, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		Collection listTags = probandListEntryTagDao.findByTrialFieldJs(trialId, null, false, null, psf);
		probandListEntryTagDao.toProbandListEntryTagOutVOCollection(listTags);
		return listTags;
	}

	@Override
	protected Long handleGetProbandListEntryTagMaxPosition(AuthenticationVO auth, Long trialId)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getProbandListEntryTagDao().findMaxPosition(trialId);
	}

	@Override
	protected ProbandListEntryTagValuesOutVO handleGetProbandListEntryTagValue(
			AuthenticationVO auth, Long probandListEntryId, Long probandListEntryTagId)
			throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao);
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		ProbandListEntryTag listEntryTag = CheckIDUtil.checkProbandListEntryTagId(probandListEntryTagId, probandListEntryTagDao);
		ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
		ProbandListEntryTagValuesOutVO result = new ProbandListEntryTagValuesOutVO();
		Iterator<ProbandListEntryTagValue> it = probandListEntryTagValueDao.findByListEntryListEntryTag(probandListEntryId, probandListEntryTagId).iterator();
		if (it.hasNext()) {
			ProbandListEntryTagValue probandListEntryTagValue = it.next();
			result.getPageValues().add(probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(probandListEntryTagValue));
			if (!CommonUtil.isEmptyString(probandListEntryTagValue.getTag().getJsVariableName())
					&& Settings.getBoolean(SettingCodes.PROBAND_LIST_ENTRY_TAG_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
							DefaultSettings.PROBAND_LIST_ENTRY_TAG_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
				result.getJsValues().add(probandListEntryTagValueDao.toProbandListEntryTagValueJsonVO(probandListEntryTagValue));
			}
		} else {
			result.getPageValues().add(
					ServiceUtil.createPresetProbandListEntryTagOutValue(probandListEntryDao.toProbandListEntryOutVO(listEntry),
							probandListEntryTagDao.toProbandListEntryTagOutVO(listEntryTag), null));
			if (!CommonUtil.isEmptyString(listEntryTag.getJsVariableName())
					&& Settings.getBoolean(SettingCodes.PROBAND_LIST_ENTRY_TAG_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
							DefaultSettings.PROBAND_LIST_ENTRY_TAG_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
				result.getJsValues().add(ServiceUtil.createPresetProbandListEntryTagJsonValue(listEntryTag, this.getInputFieldSelectionSetValueDao()));
			}
		}
		return result;
	}

	@Override
	protected ProbandListEntryTagValueOutVO handleGetProbandListEntryTagValueById(AuthenticationVO auth, Long probandListEntryTagValueId) throws Exception {
		ProbandListEntryTagValueDao probandListEntryTagValueDao = this.getProbandListEntryTagValueDao();
		return probandListEntryTagValueDao.toProbandListEntryTagValueOutVO(CheckIDUtil.checkProbandListEntryTagValueId(probandListEntryTagValueId, probandListEntryTagValueDao));
	}

	@Override
	protected long handleGetProbandListEntryTagValueCount(AuthenticationVO auth, Long probandListEntryId, String fieldQuery) throws Exception {
		CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		if (CommonUtil.isEmptyString(fieldQuery)) {
			return this.getProbandListEntryTagValueDao().getCount(probandListEntryId, null);
		}
		return this.getProbandListEntryTagValueDao().getCountField(probandListEntryId, null, fieldQuery);
	}

	@Override
	protected ProbandListEntryTagValuesOutVO handleGetProbandListEntryTagValues(
			AuthenticationVO auth, Long probandListEntryId, boolean sort, boolean loadAllJsValues, String fieldQuery, PSFVO psf) throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao));
		return ServiceUtil.getProbandListEntryTagValues(listEntryVO,
				Settings.getBoolean(SettingCodes.PROBAND_LIST_ENTRY_TAG_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
						DefaultSettings.PROBAND_LIST_ENTRY_TAG_VALUES_ENABLE_BROWSER_FIELD_CALCULATION),
				loadAllJsValues, sort, fieldQuery, psf, this.getProbandListEntryTagDao(), this.getProbandListEntryTagValueDao(), this.getInputFieldSelectionSetValueDao());
	}

	@Override
	protected Collection<ProbandListStatusEntryOutVO> handleGetProbandListStatus(
			AuthenticationVO auth, Long trialId, Long probandId, Long departmentId, boolean last, Boolean initial, PSFVO psf)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
		Collection statusEntries = probandListStatusEntryDao.findByTrialProband(trialId, probandId, departmentId, last, initial, psf);
		probandListStatusEntryDao.toProbandListStatusEntryOutVOCollection(statusEntries);
		return statusEntries;
	}

	@Override
	protected Collection<ProbandListStatusChartEntryVO> handleGetProbandListStatusChartEntries(AuthenticationVO auth, Long trialId, Boolean initial) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getProbandListStatusEntryDao().findChartEntriesByTrial(trialId, initial);
	}

	@Override
	protected ProbandListStatusEntryOutVO handleGetProbandListStatusEntry(
			AuthenticationVO auth, Long probandListStatusEntryId) throws Exception {
		ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
		ProbandListStatusEntry probandListStatusEntry = CheckIDUtil.checkProbandListStatusEntryId(probandListStatusEntryId, probandListStatusEntryDao);
		ProbandListStatusEntryOutVO result = probandListStatusEntryDao.toProbandListStatusEntryOutVO(probandListStatusEntry);
		return result;
	}

	@Override
	protected ProbandListStatusEntryOutVO handleGetProbandListStatusEntryAtVisitScheduleItem(
			AuthenticationVO auth, Long probandId, Long visitScheduleItemId) throws Exception {
		ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
		Proband proband = CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		CheckIDUtil.checkVisitScheduleItemId(visitScheduleItemId, this.getVisitScheduleItemDao());
		VisitScheduleItem visitScheduleItem = this.getVisitScheduleItemDao().findExpandedDateMode(visitScheduleItemId, probandId).iterator().next();
		ProbandListStatusEntry probandListStatusEntry = probandListStatusEntryDao.findRecentStatus(visitScheduleItem.getTrial().getId(), probandId,
				new HashSet<Long>(Arrays.asList(visitScheduleItem.getId())),
				visitScheduleItem.getStop());
		if (probandListStatusEntry == null) {
			probandListStatusEntry = probandListStatusEntryDao.findRecentStatus(visitScheduleItem.getTrial().getId(), probandId,
					new HashSet<Long>(),
					visitScheduleItem.getStop());
		}
		ProbandListStatusEntryOutVO result = null;
		if (probandListStatusEntry != null) {
			result = probandListStatusEntryDao.toProbandListStatusEntryOutVO(probandListStatusEntry);
		}
		return result;
	}

	@Override
	protected Collection<ProbandListStatusEntryOutVO> handleGetProbandListStatusEntryList(
			AuthenticationVO auth, Long probandListEntryId, PSFVO psf) throws Exception {
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		}
		ProbandListStatusEntryDao probandListStatusEntryDao = this.getProbandListStatusEntryDao();
		Collection statusEntries = probandListStatusEntryDao.findByListEntry(probandListEntryId, psf);
		probandListStatusEntryDao.toProbandListStatusEntryOutVOCollection(statusEntries);
		return statusEntries;
	}

	@Override
	protected MoneyTransferSummaryVO handleGetProbandMoneyTransferNoParticipationSummary(
			AuthenticationVO auth, Long probandId, Long trialId,
			String costType, PaymentMethod method, Boolean paid) throws Exception {
		ProbandDao probandDao = this.getProbandDao();
		ProbandOutVO probandVO = probandDao.toProbandOutVO(CheckIDUtil.checkProbandId(probandId, probandDao));
		if (!probandVO.isPerson()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.MONEY_TRANSFER_PROBAND_NOT_PERSON);
		}
		TrialDao trialDao = this.getTrialDao();
		TrialOutVO trialVO = null;
		if (trialId != null) {
			trialVO = trialDao.toTrialOutVO(CheckIDUtil.checkTrialId(trialId, trialDao));
		}
		MoneyTransferDao moneyTransferDao = this.getMoneyTransferDao();
		Collection<String> costTypes;
		Collection<MoneyTransfer> moneyTransfers;
		MoneyTransferSummaryVO summary = new MoneyTransferSummaryVO();
		if (trialVO != null) {
			costTypes = moneyTransferDao.getCostTypes(null, trialVO.getId(), null, null, method);
			moneyTransfers = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, trialVO.getId(), null, probandVO.getId(), method, costType, paid, null, null);
		} else {
			costTypes = moneyTransferDao.getCostTypes(null, null, null, probandVO.getId(), method);
			moneyTransfers = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, null, null, probandVO.getId(), method, costType, paid, null, null);
		}
		ServiceUtil.populateMoneyTransferSummary(summary, costTypes, moneyTransfers, true, true, false, false, this.getBankAccountDao());
		summary.setListEntry(null);
		summary.setTrial(trialVO);
		summary.setProband(probandVO);
		summary.setId(probandVO.getId());
		return summary;
	}

	@Override
	protected Collection<MoneyTransferSummaryVO> handleGetProbandMoneyTransferNoParticipationSummaryList(
			AuthenticationVO auth, Long trialId, Long departmentId,
			String costType, PaymentMethod method, Boolean paid, boolean total, PSFVO psf) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		TrialOutVO trialVO = trialDao.toTrialOutVO(CheckIDUtil.checkTrialId(trialId, trialDao));
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		ProbandDao probandDao = this.getProbandDao();
		MoneyTransferDao moneyTransferDao = this.getMoneyTransferDao();
		Collection<String> costTypes = moneyTransferDao.getCostTypes(null, trialVO.getId(), null, null, method);
		BankAccountDao bankAccountDao = this.getBankAccountDao();
		Collection probands = probandDao.findByMoneyTransferNoParticipation(trialVO.getId(), departmentId, method, costType, paid, total, true, psf);
		ArrayList<MoneyTransferSummaryVO> result = new ArrayList<MoneyTransferSummaryVO>(probands.size());
		Iterator it = probands.iterator();
		while (it.hasNext()) {
			ProbandOutVO probandVO = probandDao.toProbandOutVO((Proband) it.next());
			MoneyTransferSummaryVO summary = new MoneyTransferSummaryVO();
			Collection<MoneyTransfer> moneyTransfers = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, trialVO.getId(), null, probandVO.getId(), method,
					costType,
					paid, null, null);
			ServiceUtil.populateMoneyTransferSummary(summary, costTypes, moneyTransfers, true, true, false, false, bankAccountDao);
			summary.setListEntry(null);
			summary.setTrial(trialVO);
			summary.setProband(probandVO);
			summary.setId(probandVO.getId());
			result.add(summary);
		}
		return result;
	}

	@Override
	protected MoneyTransferSummaryVO handleGetProbandMoneyTransferSummary(
			AuthenticationVO auth, Long probandListEntryId,
			String costType, PaymentMethod method, Boolean paid) throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao));
		if (!listEntryVO.getProband().isPerson()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.MONEY_TRANSFER_PROBAND_NOT_PERSON);
		}
		MoneyTransferDao moneyTransferDao = this.getMoneyTransferDao();
		Collection<String> costTypes = moneyTransferDao.getCostTypes(null, listEntryVO.getTrial().getId(), null, null, method);
		MoneyTransferSummaryVO summary = new MoneyTransferSummaryVO();
		Collection<MoneyTransfer> moneyTransfers = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, listEntryVO.getTrial().getId(), null, listEntryVO.getProband()
				.getId(), method, costType, paid, null, null);
		ServiceUtil.populateMoneyTransferSummary(summary, costTypes, moneyTransfers, true, true, false, false, this.getBankAccountDao());
		summary.setListEntry(listEntryVO);
		summary.setTrial(listEntryVO.getTrial());
		summary.setProband(listEntryVO.getProband());
		summary.setId(listEntryVO.getId());
		return summary;
	}

	@Override
	protected Collection<MoneyTransferSummaryVO> handleGetProbandMoneyTransferSummaryList(
			AuthenticationVO auth, Long trialId, Long departmentId,
			String costType, PaymentMethod method, Boolean paid, boolean total, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		MoneyTransferDao moneyTransferDao = this.getMoneyTransferDao();
		Collection<String> costTypes = moneyTransferDao.getCostTypes(null, trialId, null, null, method);
		BankAccountDao bankAccountDao = this.getBankAccountDao();
		Collection listEntries = probandListEntryDao.findByTrialDepartmentGroupProbandCountPerson(trialId, departmentId, null, null, total, true, psf);
		ArrayList<MoneyTransferSummaryVO> result = new ArrayList<MoneyTransferSummaryVO>(listEntries.size());
		Iterator it = listEntries.iterator();
		while (it.hasNext()) {
			ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO((ProbandListEntry) it.next());
			MoneyTransferSummaryVO summary = new MoneyTransferSummaryVO();
			Collection<MoneyTransfer> moneyTransfers = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, trialId, null, listEntryVO.getProband().getId(), method,
					costType, paid, null, null);
			ServiceUtil.populateMoneyTransferSummary(summary, costTypes, moneyTransfers, true, true, false, false, bankAccountDao);
			summary.setListEntry(listEntryVO);
			summary.setTrial(listEntryVO.getTrial());
			summary.setProband(listEntryVO.getProband());
			summary.setId(listEntryVO.getId());
			result.add(summary);
		}
		return result;
	}

	@Override
	protected ShiftDurationSummaryVO handleGetShiftDurationSummary(
			AuthenticationVO auth, Long staffId, String calendar, Date from, Date to)
			throws Exception {
		ShiftDurationSummaryVO result = new ShiftDurationSummaryVO();
		if (staffId != null) {
			result.setStaff(this.getStaffDao().toStaffOutVO(CheckIDUtil.checkStaffId(staffId, this.getStaffDao())));
		}
		result.setStart(from);
		result.setStop(to);
		result.setCalendar(calendar);
		ServiceUtil.populateShiftDurationSummary(true, result, this.getDutyRosterTurnDao(), this.getHolidayDao(), this.getStaffStatusEntryDao());
		return result;
	}

	@Override
	protected Collection<TrialOutVO> handleGetSignupTrialList(AuthenticationVO auth, Long departmentId, PSFVO psf) throws Exception {
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		TrialDao trialDao = this.getTrialDao();
		Collection trials = trialDao.findBySignup(departmentId, false, psf);
		trialDao.toTrialOutVOCollection(trials);
		return trials;
	}

	@Override
	protected StratificationRandomizationListOutVO handleGetStratificationRandomizationList(AuthenticationVO auth, Long stratificationRandomizationListId) throws Exception {
		StratificationRandomizationListDao stratificationRandomizationListDao = this.getStratificationRandomizationListDao();
		StratificationRandomizationList randomizationList = CheckIDUtil.checkStratificationRandomizationListId(stratificationRandomizationListId,
				stratificationRandomizationListDao);
		ServiceUtil.checkTeamMemberUnblind(randomizationList.getTrial(), CoreUtil.getUser());
		StratificationRandomizationListOutVO result = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(randomizationList);
		return result;
	}

	@Override
	protected long handleGetStratificationRandomizationListCount(AuthenticationVO auth, Long trialId) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getStratificationRandomizationListDao().getCount(trialId);
	}

	@Override
	protected Collection<StratificationRandomizationListOutVO> handleGetStratificationRandomizationListList(AuthenticationVO auth, Long trialId, PSFVO psf) throws Exception {
		User user = CoreUtil.getUser();
		if (trialId != null) {
			ServiceUtil.checkTeamMemberUnblind(CheckIDUtil.checkTrialId(trialId, this.getTrialDao()), user);
		}
		StratificationRandomizationListDao stratificationRandomizationListDao = this.getStratificationRandomizationListDao();
		Collection randomizationLists = stratificationRandomizationListDao.findByTrial(trialId, psf);
		if (trialId == null) {
			// the lists of all trials: only if the user may see each of them
			Iterator<StratificationRandomizationList> it = randomizationLists.iterator();
			while (it.hasNext()) {
				ServiceUtil.checkTeamMemberUnblind(it.next().getTrial(), user);
			}
		}
		stratificationRandomizationListDao.toStratificationRandomizationListOutVOCollection(randomizationLists);
		return randomizationLists;
	}

	@Override
	protected TeamMemberOutVO handleGetTeamMember(AuthenticationVO auth, Long teamMemberId)
			throws Exception {
		TeamMemberDao teamMemberDao = this.getTeamMemberDao();
		TeamMember teamMember = CheckIDUtil.checkTeamMemberId(teamMemberId, teamMemberDao);
		TeamMemberOutVO result = teamMemberDao.toTeamMemberOutVO(teamMember);
		return result;
	}

	@Override
	protected long handleGetTeamMemberCount(AuthenticationVO auth, Long trialId,
			Long roleId, Boolean allocatable) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (roleId != null) {
			CheckIDUtil.checkTeamMemberRoleId(roleId, this.getTeamMemberRoleDao());
		}
		return this.getTeamMemberDao().getCount(trialId, null, roleId, allocatable);
	}

	@Override
	protected Collection<TeamMemberOutVO> handleGetTeamMemberList(AuthenticationVO auth, Long trialId,
			Long roleId, Boolean allocatable, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (roleId != null) {
			CheckIDUtil.checkTeamMemberRoleId(roleId, this.getTeamMemberRoleDao());
		}
		TeamMemberDao teamMemberDao = this.getTeamMemberDao();
		Collection teamMembers = teamMemberDao.findByTrialStaffRole(trialId, null, roleId, allocatable, psf);
		teamMemberDao.toTeamMemberOutVOCollection(teamMembers);
		return teamMembers;
	}

	@Override
	protected TimelineEventOutVO handleGetTimelineEvent(AuthenticationVO auth, Long timelineEventId, Integer maxInstances, Integer maxParentDepth, Integer maxChildrenDepth)
			throws Exception {
		TimelineEventDao timelineEventDao = this.getTimelineEventDao();
		TimelineEvent timelineEvent = CheckIDUtil.checkTimelineEventId(timelineEventId, timelineEventDao);
		TimelineEventOutVO result = timelineEventDao.toTimelineEventOutVO(timelineEvent, maxInstances, maxParentDepth, maxChildrenDepth);
		return result;
	}

	@Override
	protected long handleGetTimelineEventCount(
			AuthenticationVO auth, Long trialId) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getTimelineEventDao().getCount(trialId);
	}

	@Override
	protected Collection<TimelineEventOutVO> handleGetTimelineEventInterval(
			AuthenticationVO auth, Long trialId, Long departmentId, Long statusId, Long typeId,
			Boolean show, Date from, Date to) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (statusId != null) {
			CheckIDUtil.checkTrialStatusTypeId(statusId, this.getTrialStatusTypeDao());
		}
		if (typeId != null) {
			CheckIDUtil.checkTimelineEventTypeId(typeId, this.getTimelineEventTypeDao());
		}
		TimelineEventDao timelineEventDao = this.getTimelineEventDao();
		Collection timelineEvents = timelineEventDao.findByTrialDepartmentStatusTypeShowInterval(trialId, departmentId, statusId, typeId, show, CommonUtil.dateToTimestamp(from),
				CommonUtil.dateToTimestamp(to));
		timelineEventDao.toTimelineEventOutVOCollection(timelineEvents);
		return timelineEvents;
	}

	@Override
	protected Collection<TimelineEventOutVO> handleGetTimelineEventList(
			AuthenticationVO auth, Long trialId, Integer maxInstances, Integer maxParentDepth, Integer maxChildrenDepth, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		TimelineEventDao timelineEventDao = this.getTimelineEventDao();
		Collection timelineEvents = timelineEventDao.findByTrial(trialId, psf);
		//timelineEventDao.toTimelineEventOutVOCollection(timelineEvents);
		ArrayList<TimelineEventOutVO> result = new ArrayList<TimelineEventOutVO>(timelineEvents.size());
		Iterator<TimelineEvent> timelineEventsIt = timelineEvents.iterator();
		while (timelineEventsIt.hasNext()) {
			result.add(timelineEventDao.toTimelineEventOutVO(timelineEventsIt.next(), maxInstances, maxParentDepth, maxChildrenDepth));
		}
		return result;
	}

	@Override
	protected Collection<TimelineEventOutVO> handleGetTimelineInterval(
			AuthenticationVO auth, Long trialId, Long departmentId,
			Long teamMemberStaffId, Boolean notify, Boolean ignoreTimelineEvents, Date from, Date to)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (teamMemberStaffId != null) {
			CheckIDUtil.checkStaffId(teamMemberStaffId, this.getStaffDao());
		}
		TimelineEventDao timelineEventDao = this.getTimelineEventDao();
		Collection timelineEvents = timelineEventDao.findByTrialDepartmentMemberInterval(trialId, departmentId, teamMemberStaffId, notify, ignoreTimelineEvents,
				CommonUtil.dateToTimestamp(from), CommonUtil.dateToTimestamp(to));
		timelineEventDao.toTimelineEventOutVOCollection(timelineEvents);
		return timelineEvents;
	}

	@Override
	protected Collection<TimelineEventOutVO> handleGetTimelineSchedule(
			AuthenticationVO auth, Date today, Long trialId, Long departmentId, Long teamMemberStaffId, Boolean notify,
			Boolean ignoreTimelineEvents, Integer maxInstances, Integer maxParentDepth, Integer maxChildrenDepth, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		if (teamMemberStaffId != null) {
			CheckIDUtil.checkStaffId(teamMemberStaffId, this.getStaffDao());
		}
		TimelineEventDao timelineEventDao = this.getTimelineEventDao();
		Collection timelineEvents = timelineEventDao.findTimelineSchedule(today, trialId, departmentId, teamMemberStaffId, notify, ignoreTimelineEvents, true, psf);
		ArrayList<TimelineEventOutVO> result = new ArrayList<TimelineEventOutVO>(timelineEvents.size());
		Iterator<TimelineEvent> timelineEventsIt = timelineEvents.iterator();
		while (timelineEventsIt.hasNext()) {
			result.add(timelineEventDao.toTimelineEventOutVO(timelineEventsIt.next(), maxInstances, maxParentDepth, maxChildrenDepth));
		}
		return result;
	}

	/**
	 * @see org.phoenixctms.ctsms.service.trial.TrialService#getTrial(Long)
	 */
	@Override
	protected TrialOutVO handleGetTrial(AuthenticationVO auth, Long trialId) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		TrialOutVO result = trialDao.toTrialOutVO(trial);
		return result;
	}

	@Override
	protected Collection<CourseOutVO> handleGetTrialCourseList(
			AuthenticationVO auth, Long trialId, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		CourseDao courseDao = this.getCourseDao();
		Collection courses = courseDao.findByTrial(trialId, psf);
		courseDao.toCourseOutVOCollection(courses);
		return courses;
	}

	/** False returns the overview totals. True restores the previous per-proband graph. */
	private static final boolean TRIAL_ECRF_PROGRESS_SUMMARY_FULL_GRAPH = false;

	private static final class TrialProgressListEntry {

		private final long id;
		private final Long groupId;
		private final long probandId;
		private final ECRFProgressSummaryVO summary;

		private TrialProgressListEntry(long id, Long groupId, long probandId) {
			this.id = id;
			this.groupId = groupId;
			this.probandId = probandId;
			this.summary = new ECRFProgressSummaryVO();
		}
	}

	private static final class TrialProgressStatus {

		private final long statusTypeId;
		private final boolean done;
		private final Date modified;

		private TrialProgressStatus(long statusTypeId, boolean done, Date modified) {
			this.statusTypeId = statusTypeId;
			this.done = done;
			this.modified = modified;
		}
	}

	private static boolean ecrfAppliesToListEntryGroup(ECRF ecrf, Long groupId) {
		if (groupId == null) {
			return true;
		}
		Collection<ProbandGroup> groups = ecrf.getGroups();
		if (groups == null || groups.isEmpty()) {
			return true;
		}
		Iterator<ProbandGroup> it = groups.iterator();
		while (it.hasNext()) {
			if (groupId.equals(it.next().getId())) {
				return true;
			}
		}
		return false;
	}

	private static Long singleGroupId(ECRF ecrf) {
		Collection<ProbandGroup> groups = ecrf.getGroups();
		if (groups != null && groups.size() == 1) {
			return groups.iterator().next().getId();
		}
		return null;
	}

	private static Long singleVisitId(ECRF ecrf) {
		Collection<Visit> visits = ecrf.getVisits();
		if (visits != null && visits.size() == 1) {
			return visits.iterator().next().getId();
		}
		return null;
	}

	private static Long toLong(Object value) {
		return value == null ? null : Long.valueOf(((Number) value).longValue());
	}

	private static long toLongValue(Object value) {
		return ((Number) value).longValue();
	}

	private Timestamp findScheduleTimestamp(boolean annual, Long trialId, Long groupId, Long visitId, Long probandId, VisitScheduleItemDao visitScheduleItemDao,
			HashMap<String, Timestamp> cache) throws Exception {
		String key = (annual ? "a" : "p") + ":" + probandId + ":" + groupId + ":" + visitId;
		if (cache.containsKey(key)) {
			return cache.get(key);
		}
		Timestamp value = annual ? visitScheduleItemDao.findMinStart(trialId, groupId, visitId, probandId)
				: visitScheduleItemDao.findMaxStop(trialId, groupId, visitId, probandId);
		cache.put(key, value);
		return value;
	}

	private static ArrayList<ECRFFieldStatusQueueCountVO> toTrialFieldStatusQueueCounts(List<Object[]> totals, List<Object[]> lastFlags) {
		ECRFFieldStatusQueue[] queues = ECRFFieldStatusQueue.values();
		HashMap<ECRFFieldStatusQueue, long[]> counts = new HashMap<ECRFFieldStatusQueue, long[]>(queues.length);
		for (int i = 0; i < queues.length; i++) {
			counts.put(queues[i], new long[6]);
		}
		Iterator<Object[]> totalIt = totals.iterator();
		while (totalIt.hasNext()) {
			Object[] row = totalIt.next();
			long[] count = counts.get(row[0]);
			if (count != null) {
				count[0] = toLongValue(row[1]);
			}
		}
		Iterator<Object[]> lastIt = lastFlags.iterator();
		while (lastIt.hasNext()) {
			Object[] row = lastIt.next();
			long[] count = counts.get(row[0]);
			if (count == null) {
				continue;
			}
			long n = toLongValue(row[5]);
			if (Boolean.TRUE.equals(row[1]) && Boolean.FALSE.equals(row[4])) {
				count[1] += n;
			}
			if (Boolean.TRUE.equals(row[2])) {
				count[2] += n;
			}
			if (Boolean.TRUE.equals(row[3])) {
				count[3] += n;
			}
			if (Boolean.TRUE.equals(row[4])) {
				count[4] += n;
			} else if (Boolean.FALSE.equals(row[4])) {
				count[5] += n;
			}
		}
		ArrayList<ECRFFieldStatusQueueCountVO> result = new ArrayList<ECRFFieldStatusQueueCountVO>(queues.length);
		for (int i = 0; i < queues.length; i++) {
			long[] count = counts.get(queues[i]);
			ECRFFieldStatusQueueCountVO queueCount = new ECRFFieldStatusQueueCountVO();
			queueCount.setQueue(queues[i]);
			queueCount.setTotal(count[0]);
			queueCount.setInitial(count[1]);
			queueCount.setUpdated(count[2]);
			queueCount.setProposed(count[3]);
			queueCount.setResolved(count[4]);
			queueCount.setUnresolved(count[5]);
			result.add(queueCount);
		}
		return result;
	}

	private static void addProgressStatus(ECRFProgressSummaryVO summary, TrialProgressStatus status, ECRFStatusTypeDao ecrfStatusTypeDao,
			HashMap<Long, ECRFStatusTypeVO> statusTypeCache) {
		ECRFProgressVO progress = new ECRFProgressVO();
		if (status != null) {
			Long statusTypeId = Long.valueOf(status.statusTypeId);
			ECRFStatusTypeVO statusType = statusTypeCache.get(statusTypeId);
			if (statusType == null) {
				statusType = ecrfStatusTypeDao.toECRFStatusTypeVO(ecrfStatusTypeDao.load(statusTypeId));
				statusTypeCache.put(statusTypeId, statusType);
			}
			ECRFStatusEntryVO statusEntry = new ECRFStatusEntryVO();
			statusEntry.setStatus(statusType);
			statusEntry.setModifiedTimestamp(status.modified);
			progress.setStatusEntry(statusEntry);
		}
		summary.getEcrfs().add(progress);
	}

	private TrialECRFProgressSummaryVO getTrialEcrfProgressSummaryFullGraph(Long trialId, Long probandDepartmentId, boolean dueDetail, Date from, Date to) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		TrialOutVO trialVO = trialDao.toTrialOutVO(CheckIDUtil.checkTrialId(trialId, trialDao));
		if (probandDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(probandDepartmentId, this.getDepartmentDao());
		}
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		TrialECRFProgressSummaryVO result = new TrialECRFProgressSummaryVO();
		result.setTrial(trialVO);
		result.setEcrfTotalCount(0l);
		result.setEcrfDoneCount(0l);
		result.setEcrfOverdueCount(0l);
		result.setCharge(0.0d);
		result.setEcrfStatusEntryCount(0l);
		Iterator<ProbandListEntry> listEntriesIt = probandListEntryDao.findByTrialProbandDepartmentEcrfs(trialId, probandDepartmentId, true).iterator();
		while (listEntriesIt.hasNext()) {
			ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(listEntriesIt.next());
			ECRFProgressSummaryVO ecrfProgressSummary = createEcrfProgessSummary(listEntryVO, false, false, dueDetail, false, from, to);
			result.setEcrfTotalCount(result.getEcrfTotalCount() + ecrfProgressSummary.getEcrfTotalCount());
			result.setEcrfDoneCount(result.getEcrfDoneCount() + ecrfProgressSummary.getEcrfDoneCount());
			result.setEcrfOverdueCount(result.getEcrfOverdueCount() + ecrfProgressSummary.getEcrfOverdueCount());
			result.setCharge(CommonUtil.addDecimals(result.getCharge(), ecrfProgressSummary.getCharge()));
			result.setEcrfStatusEntryCount(result.getEcrfStatusEntryCount() + ecrfProgressSummary.getEcrfStatusEntryCount());
			result.setEcrfFieldStatusQueueCounts(ServiceUtil.addEcrfFieldStatusEntryCounts(result.getEcrfFieldStatusQueueCounts(),
					ecrfProgressSummary.getEcrfFieldStatusQueueCounts()));
			result.getListEntries().add(ecrfProgressSummary);
		}
		return result;
	}

	/**
	 * Trial totals are complete. The per-proband entries in getListEntries() are reduced to what the
	 * progress overview reads: each ECRFProgressSummaryVO has its counts and charge, but no listEntry and no
	 * field status queue counts; each ECRFProgressVO has only the status entry (status type VO and
	 * modifiedTimestamp, no ecrf, visit or listEntry), or none if the eCRF has no status yet.
	 * Loading the full per-proband graph is what made the overview slow (see TRIAL_ECRF_PROGRESS_SUMMARY_FULL_GRAPH).
	 */
	@Override
	protected TrialECRFProgressSummaryVO handleGetTrialEcrfProgressSummary(AuthenticationVO auth, Long trialId, Long probandDepartmentId, boolean dueDetail, Date from, Date to)
			throws Exception {
		if (TRIAL_ECRF_PROGRESS_SUMMARY_FULL_GRAPH) {
			return getTrialEcrfProgressSummaryFullGraph(trialId, probandDepartmentId, dueDetail, from, to);
		}
		TrialDao trialDao = this.getTrialDao();
		TrialOutVO trialVO = trialDao.toTrialOutVO(CheckIDUtil.checkTrialId(trialId, trialDao));
		if (probandDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(probandDepartmentId, this.getDepartmentDao());
		}
		ECRFDao ecrfDao = this.getECRFDao();
		ECRFStatusEntryDaoImpl ecrfStatusEntryDao = ServiceUtil.unwrapDao(this.getECRFStatusEntryDao(), ECRFStatusEntryDaoImpl.class);
		ECRFFieldStatusEntryDaoImpl ecrfFieldStatusEntryDao = ServiceUtil.unwrapDao(this.getECRFFieldStatusEntryDao(), ECRFFieldStatusEntryDaoImpl.class);
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		ECRFStatusTypeDao ecrfStatusTypeDao = this.getECRFStatusTypeDao();
		HashMap<Long, ECRFStatusTypeVO> statusTypeCache = new HashMap<Long, ECRFStatusTypeVO>();
		TrialECRFProgressSummaryVO result = new TrialECRFProgressSummaryVO();
		result.setTrial(trialVO);
		result.setEcrfTotalCount(0l);
		result.setEcrfDoneCount(0l);
		result.setEcrfOverdueCount(0l);
		result.setCharge(0.0d);
		result.setEcrfStatusEntryCount(0l);
		List<Object[]> statusRows = ecrfStatusEntryDao.findTrialProgressStatusRows(trialId, probandDepartmentId);
		LinkedHashMap<Long, TrialProgressListEntry> listEntries = new LinkedHashMap<Long, TrialProgressListEntry>(statusRows.size());
		HashMap<String, TrialProgressStatus> statusByListEntryEcrfVisit = new HashMap<String, TrialProgressStatus>(statusRows.size());
		// repeatable eCRFs: the highest repeat index a subject has for the eCRF and visit
		HashMap<String, Long> maxRepeatIndexByListEntryEcrfVisit = new HashMap<String, Long>();
		Iterator<Object[]> statusIt = statusRows.iterator();
		while (statusIt.hasNext()) {
			Object[] row = statusIt.next();
			long listEntryId = toLongValue(row[0]);
			Long groupId = toLong(row[1]);
			long probandId = toLongValue(row[2]);
			long ecrfId = toLongValue(row[3]);
			Long visitId = toLong(row[4]);
			TrialProgressListEntry rowListEntry = listEntries.get(Long.valueOf(listEntryId));
			if (rowListEntry == null) {
				rowListEntry = new TrialProgressListEntry(listEntryId, groupId, probandId);
				listEntries.put(Long.valueOf(listEntryId), rowListEntry);
			}
			rowListEntry.summary.setEcrfStatusEntryCount(rowListEntry.summary.getEcrfStatusEntryCount() + 1l);
			Long repeatIndex = toLong(row[8]);
			String entryKey = listEntryId + ":" + ecrfId + ":" + visitId;
			String statusKey = entryKey + ":" + repeatIndex;
			if (repeatIndex != null) {
				Long maxRepeatIndex = maxRepeatIndexByListEntryEcrfVisit.get(entryKey);
				if (maxRepeatIndex == null || repeatIndex.longValue() > maxRepeatIndex.longValue()) {
					maxRepeatIndexByListEntryEcrfVisit.put(entryKey, repeatIndex);
				}
			}
			if (!statusByListEntryEcrfVisit.containsKey(statusKey)) {
				statusByListEntryEcrfVisit.put(statusKey, new TrialProgressStatus(toLongValue(row[5]), Boolean.TRUE.equals(row[6]), (Date) row[7]));
			}
		}
		boolean limitByDate = from != null || to != null;
		if (limitByDate) {
			// like the trial total, status entry counts are not given for a date range
			Iterator<TrialProgressListEntry> it = listEntries.values().iterator();
			while (it.hasNext()) {
				it.next().summary.setEcrfStatusEntryCount(0l);
			}
		} else {
			result.setEcrfStatusEntryCount(statusRows.size());
			if (!listEntries.isEmpty()) {
				result.setEcrfFieldStatusQueueCounts(toTrialFieldStatusQueueCounts(
						ecrfFieldStatusEntryDao.getTrialQueueTotals(trialId, probandDepartmentId),
						ecrfFieldStatusEntryDao.getTrialQueueLastFlagCounts(trialId, probandDepartmentId)));
			}
		}
		ArrayList<ECRF> ecrfs = new ArrayList<ECRF>();
		Iterator ecrfIt = ecrfDao.findByTrialGroupVisitActiveSorted(trialId, null, null, true, true, null).iterator();
		while (ecrfIt.hasNext()) {
			ecrfs.add((ECRF) ecrfIt.next());
		}
		boolean annual = Settings.getBoolean(SettingCodes.ECRF_CHARGE_DUE_ANNUAL, Bundle.SETTINGS, DefaultSettings.ECRF_CHARGE_DUE_ANNUAL);
		VariablePeriod duePeriod = Settings.getVariablePeriod(SettingCodes.ECRF_CHARGE_DUE_PERIOD, Bundle.SETTINGS, DefaultSettings.ECRF_CHARGE_DUE_PERIOD);
		Long duePeriodDays = Settings.getLongNullable(SettingCodes.ECRF_CHARGE_DUE_PERIOD_DAYS, Bundle.SETTINGS, DefaultSettings.ECRF_CHARGE_DUE_PERIOD_DAYS);
		DateInterval interval = limitByDate ? new DateInterval(from, to, true) : null;
		HashMap<String, Timestamp> scheduleCache = new HashMap<String, Timestamp>();
		Iterator<TrialProgressListEntry> listEntryIt = listEntries.values().iterator();
		while (listEntryIt.hasNext()) {
			TrialProgressListEntry listEntry = listEntryIt.next();
			Iterator<ECRF> trialEcrfIt = ecrfs.iterator();
			while (trialEcrfIt.hasNext()) {
				ECRF ecrf = trialEcrfIt.next();
				if (!ecrfAppliesToListEntryGroup(ecrf, listEntry.groupId)) {
					continue;
				}
				Long scheduleGroupId = singleGroupId(ecrf);
				Long scheduleVisitId = singleVisitId(ecrf);
				Collection<Visit> visits = ecrf.getVisits();
				ArrayList<Long> visitIds = new ArrayList<Long>();
				if (visits != null && !visits.isEmpty()) {
					Iterator<Visit> visitIt = visits.iterator();
					while (visitIt.hasNext()) {
						visitIds.add(visitIt.next().getId());
					}
				} else {
					visitIds.add(null);
				}
				Iterator<Long> visitIdIt = visitIds.iterator();
				while (visitIdIt.hasNext()) {
					Long visitId = visitIdIt.next();
					Timestamp scheduleDate = null;
					if (limitByDate) {
						scheduleDate = findScheduleTimestamp(annual, trialId, scheduleGroupId, scheduleVisitId, Long.valueOf(listEntry.probandId), visitScheduleItemDao,
								scheduleCache);
						if (scheduleDate == null || !interval.contains(scheduleDate)) {
							continue;
						}
					}
					String entryKey = listEntry.id + ":" + ecrf.getId() + ":" + visitId;
					long entryCount = 1l;
					if (ecrf.isRepeatable()) {
						// counts with the entries the subject has (none: nothing is expected)
						Long maxRepeatIndex = maxRepeatIndexByListEntryEcrfVisit.get(entryKey);
						entryCount = (maxRepeatIndex != null ? maxRepeatIndex.longValue() + 1l : 0l);
					}
					for (long repeatIndex = 0l; repeatIndex < entryCount; repeatIndex++) {
						TrialProgressStatus status = statusByListEntryEcrfVisit.get(entryKey + ":" + (ecrf.isRepeatable() ? Long.valueOf(repeatIndex) : null));
						ECRFProgressSummaryVO summary = listEntry.summary;
						result.setEcrfTotalCount(result.getEcrfTotalCount() + 1l);
						summary.setEcrfTotalCount(summary.getEcrfTotalCount() + 1l);
						if (status != null && status.done) {
							result.setEcrfDoneCount(result.getEcrfDoneCount() + 1l);
							summary.setEcrfDoneCount(summary.getEcrfDoneCount() + 1l);
							result.setCharge(CommonUtil.addDecimals(result.getCharge(), ecrf.getCharge()));
							summary.setCharge(CommonUtil.addDecimals(summary.getCharge(), ecrf.getCharge()));
							if (dueDetail) {
								if (!limitByDate) {
									scheduleDate = findScheduleTimestamp(annual, trialId, scheduleGroupId, scheduleVisitId, Long.valueOf(listEntry.probandId),
											visitScheduleItemDao, scheduleCache);
								}
								Date dueDate = null;
								if (annual) {
									dueDate = DateCalc.getEndOfYear(scheduleDate);
								} else if (duePeriod != null) {
									dueDate = DateCalc.addInterval(scheduleDate, duePeriod, duePeriodDays);
								}
								if (dueDate != null && status.modified.compareTo(dueDate) > 0) {
									result.setEcrfOverdueCount(result.getEcrfOverdueCount() + 1l);
									summary.setEcrfOverdueCount(summary.getEcrfOverdueCount() + 1l);
								}
							}
						}
						addProgressStatus(summary, status, ecrfStatusTypeDao, statusTypeCache);
					}
				}
			}
			result.getListEntries().add(listEntry.summary);
		}
		return result;
	}

	@Override
	protected long handleGetTrialInventoryBookingCount(
			AuthenticationVO auth, Long trialId) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getInventoryBookingDao().getCount(null, null, trialId, null, null);
	}

	@Override
	protected Collection<InventoryBookingOutVO> handleGetTrialInventoryBookingList(
			AuthenticationVO auth, Long trialId, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		InventoryBookingDao inventoryBookingDao = this.getInventoryBookingDao();
		Collection inventoryBookings = inventoryBookingDao.findByTrial(trialId, psf);
		inventoryBookingDao.toInventoryBookingOutVOCollection(inventoryBookings);
		return inventoryBookings;
	}

	@Override
	protected Collection<TrialOutVO> handleGetTrialList(AuthenticationVO auth, Long trialId, Long departmentId,
			PSFVO psf) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, trialDao);
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		Collection trials = trialDao.findByIdDepartment(trialId, departmentId, psf);
		trialDao.toTrialOutVOCollection(trials);
		return trials;
	}

	@Override
	protected Collection<MassMailOutVO> handleGetTrialMassMailList(AuthenticationVO auth, Long trialId, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		MassMailDao massMailDao = this.getMassMailDao();
		Collection massMails = massMailDao.findByTrialProbandListStatusTypeLocked(trialId, null, null, null, psf);
		massMailDao.toMassMailOutVOCollection(massMails);
		return massMails;
	}

	@Override
	protected MoneyTransferSummaryVO handleGetTrialMoneyTransferSummary(
			AuthenticationVO auth, Long trialId,
			String costType, PaymentMethod method, Boolean paid) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		TrialOutVO trialVO = trialDao.toTrialOutVO(CheckIDUtil.checkTrialId(trialId, trialDao));
		MoneyTransferDao moneyTransferDao = this.getMoneyTransferDao();
		Collection<String> costTypes = moneyTransferDao.getCostTypes(trialVO.getDepartment().getId(), null, null, null, method);
		BankAccountDao bankAccountDao = this.getBankAccountDao();
		MoneyTransferSummaryVO summary = new MoneyTransferSummaryVO();
		Collection<MoneyTransfer> moneyTransfers = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, trialVO.getId(), null, null, method, costType, paid, true,
				null);
		ServiceUtil.populateMoneyTransferSummary(summary, costTypes, moneyTransfers, true, true, false, false, bankAccountDao);
		summary.setListEntry(null);
		summary.setTrial(trialVO);
		summary.setProband(null);
		summary.setId(trialVO.getId());
		return summary;
	}

	@Override
	protected Collection<MoneyTransferSummaryVO> handleGetTrialMoneyTransferSummaryList(
			AuthenticationVO auth, Long trialDepartmentId, Long probandDepartmentId,
			String costType, PaymentMethod method, Boolean paid, PSFVO psf) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		if (trialDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(trialDepartmentId, this.getDepartmentDao());
		}
		if (probandDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(probandDepartmentId, this.getDepartmentDao());
		}
		MoneyTransferDao moneyTransferDao = this.getMoneyTransferDao();
		Collection<String> costTypes = moneyTransferDao.getCostTypes(trialDepartmentId, null, probandDepartmentId, null, method);
		BankAccountDao bankAccountDao = this.getBankAccountDao();
		Collection trials = trialDao.findByDepartmentPayoffs(trialDepartmentId, true, psf);
		ArrayList<MoneyTransferSummaryVO> result = new ArrayList<MoneyTransferSummaryVO>(trials.size());
		Iterator it = trials.iterator();
		while (it.hasNext()) {
			TrialOutVO trialVO = trialDao.toTrialOutVO((Trial) it.next());
			MoneyTransferSummaryVO summary = new MoneyTransferSummaryVO();
			Collection<MoneyTransfer> moneyTransfers = moneyTransferDao.findByProbandTrialMethodCostTypePaidPerson(null, trialVO.getId(), probandDepartmentId, null, method,
					costType, paid, true,
					null);
			ServiceUtil.populateMoneyTransferSummary(summary, costTypes, moneyTransfers, true, true, false, false, bankAccountDao);
			summary.setListEntry(null);
			summary.setTrial(trialVO);
			summary.setProband(null);
			summary.setId(trialVO.getId());
			result.add(summary);
		}
		return result;
	}

	@Override
	protected TrialRandomizationListVO handleGetTrialRandomizationList(AuthenticationVO auth, Long trialId) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		try {
			ServiceUtil.checkTeamMemberUnblind(trial, CoreUtil.getUser());
		} catch (ServiceException e) {
			// the trial page asks for the list each time it shows a trial
			e.setLogError(false);
			throw e;
		}
		TrialRandomizationListVO result = trialDao.toTrialRandomizationListVO(trial);
		return result;
	}

	@Override
	protected SignatureVO handleGetTrialSignature(AuthenticationVO auth, Long trialId)
			throws Exception {
		Trial trial = CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		SignatureDao signatureDao = this.getSignatureDao();
		Signature signature = signatureDao.findRecentSignature(SignatureModule.TRIAL_SIGNATURE, trialId);
		if (signature == null) {
			ServiceException e = L10nUtil.initServiceException(ServiceExceptionCodes.NO_SIGNATURE);
			e.setLogError(false);
			throw e;
		}
		SignatureVO result = signatureDao.toSignatureVO(signature);
		result.setDescription(EntitySignature.getDescription(result));
		return result;
	}

	@Override
	protected TrialTagValueOutVO handleGetTrialTagValue(AuthenticationVO auth, Long trialTagValueId)
			throws Exception {
		TrialTagValueDao tagValueDao = this.getTrialTagValueDao();
		TrialTagValue tagValue = CheckIDUtil.checkTrialTagValueId(trialTagValueId, tagValueDao);
		TrialTagValueOutVO result = tagValueDao.toTrialTagValueOutVO(tagValue);
		return result;
	}

	@Override
	protected long handleGetTrialTagValueCount(AuthenticationVO auth, Long trialId)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getTrialTagValueDao().getCount(trialId, null, null);
	}

	@Override
	protected Collection<TrialTagValueOutVO> handleGetTrialTagValueList(
			AuthenticationVO auth, Long trialId, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		TrialTagValueDao tagValueDao = this.getTrialTagValueDao();
		Collection trialTagValues = tagValueDao.findByTrial(trialId, psf);
		tagValueDao.toTrialTagValueOutVOCollection(trialTagValues);
		return trialTagValues;
	}

	@Override
	protected VisitOutVO handleGetVisit(AuthenticationVO auth, Long visitId) throws Exception {
		VisitDao visitDao = this.getVisitDao();
		Visit visit = CheckIDUtil.checkVisitId(visitId, visitDao);
		VisitOutVO result = visitDao.toVisitOutVO(visit);
		return result;
	}

	@Override
	protected long handleGetVisitCount(AuthenticationVO auth, Long trialId)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		return this.getVisitDao().getCount(trialId);
	}

	@Override
	protected Collection<VisitOutVO> handleGetVisitList(AuthenticationVO auth, Long trialId, PSFVO psf)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		VisitDao visitDao = this.getVisitDao();
		Collection visits = visitDao.findByTrial(trialId, psf);
		visitDao.toVisitOutVOCollection(visits);
		return visits;
	}

	@Override
	protected VisitScheduleItemOutVO handleGetVisitScheduleItem(
			AuthenticationVO auth, Long visitScheduleItemId) throws Exception {
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		VisitScheduleItem visitScheduleItem = CheckIDUtil.checkVisitScheduleItemId(visitScheduleItemId, visitScheduleItemDao);
		VisitScheduleItemOutVO result = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
		return result;
	}

	@Override
	protected long handleGetVisitScheduleItemCount(
			AuthenticationVO auth, Long trialId, Long probandGroupId, Long visitId, Long probandId, Boolean internal, boolean expand) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (probandGroupId != null) {
			CheckIDUtil.checkProbandGroupId(probandGroupId, this.getProbandGroupDao());
		}
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		}
		return this.getVisitScheduleItemDao().getCount(trialId, probandGroupId, visitId, probandId, null, internal, expand);
	}

	@Override
	protected Collection<VisitScheduleItemOutVO> handleGetVisitScheduleItems(AuthenticationVO auth, Long trialId,
			Long departmentId, Date from, Date to, Long id, boolean sort)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		if (id != null) {
			CheckIDUtil.checkVisitScheduleItemId(id, visitScheduleItemDao);
		}
		Collection visitScheduleItems = visitScheduleItemDao.findByTrialDepartmentIntervalId(trialId, departmentId, false,
				CommonUtil.dateToTimestamp(from), CommonUtil.dateToTimestamp(to), id);
		visitScheduleItemDao.toVisitScheduleItemOutVOCollection(visitScheduleItems);
		if (sort) {
			visitScheduleItems = new ArrayList(visitScheduleItems);
			Collections.sort((ArrayList) visitScheduleItems, new VisitScheduleItemIntervalComparator(false));
		}
		return visitScheduleItems;
	}

	@Override
	protected Collection<VisitScheduleAppointmentVO> handleGetVisitScheduleItemInterval(AuthenticationVO auth, Long trialId,
			Long trialDepartmentId, Long probandDepartmentId, Long probandId, Long statusId, Long visitTypeId, Date from, Date to, boolean sort) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (trialDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(trialDepartmentId, this.getDepartmentDao());
		}
		if (probandDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(probandDepartmentId, this.getDepartmentDao());
		}
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		}
		if (statusId != null) {
			CheckIDUtil.checkTrialStatusTypeId(statusId, this.getTrialStatusTypeDao());
		}
		if (visitTypeId != null) {
			CheckIDUtil.checkVisitTypeId(visitTypeId, this.getVisitTypeDao());
		}
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		ProbandDao probandDao = this.getProbandDao();
		ArrayList<VisitScheduleAppointmentVO> result = new ArrayList<VisitScheduleAppointmentVO>();
		Iterator<Object[]> it = visitScheduleItemDao
				.findByTrialDepartmentStatusTypeInterval(trialId, trialDepartmentId, probandDepartmentId, probandId, statusId, visitTypeId, false,
						CommonUtil.dateToTimestamp(from), CommonUtil.dateToTimestamp(to))
				.iterator();
		while (it.hasNext()) {
			Object[] visitScheduleItemProband = it.next();
			VisitScheduleItem visitScheduleItem = (VisitScheduleItem) visitScheduleItemProband[0];
			Proband proband = (Proband) visitScheduleItemProband[1];
			ProbandListEntry listEntry = proband != null ? this.getProbandListEntryDao().findByTrialProband(visitScheduleItem.getTrial().getId(), proband.getId()) : null;
			ProbandListStatusEntry lastStatus = proband != null
					? this.getProbandListStatusEntryDao().findRecentStatus(visitScheduleItem.getTrial().getId(), proband.getId(),
							new HashSet<Long>(Arrays.asList(visitScheduleItem.getId())), CommonUtil.dateToTimestamp(to))
					: null;
			if (lastStatus == null) {
				lastStatus = proband != null
						? this.getProbandListStatusEntryDao().findRecentStatus(visitScheduleItem.getTrial().getId(), proband.getId(), new HashSet<Long>(),
								CommonUtil.dateToTimestamp(to))
						: null;
			}
			if ((lastStatus != null
					&& !lastStatus.getStatus().isInitial())
					|| (proband != null && ServiceUtil.VISIT_SCHEDULE_DATE_MODES_DYNAMIC.contains(visitScheduleItem.getMode()))) {
				// && lastStatus.getStatus().getTransitions().size() > 0) {
				// for trial with many probands, display only contacted and not finished subjects:
				VisitScheduleAppointmentVO visitScheduleItemProbandVO = visitScheduleItemDao.toVisitScheduleAppointmentVO(visitScheduleItem);
				visitScheduleItemProbandVO.setProband(probandDao.toProbandOutVO(proband));
				result.add(visitScheduleItemProbandVO);
			} else if (listEntry == null) {
				// dispaly static visit schedule items:
				VisitScheduleAppointmentVO visitScheduleItemProbandVO = visitScheduleItemDao.toVisitScheduleAppointmentVO(visitScheduleItem);
				result.add(visitScheduleItemProbandVO);
			}
		}
		if (sort) {
			Collections.sort(result, new VisitScheduleAppointmentIntervalComparator(false));
		}
		return result;
	}

	@Override
	protected Collection<VisitScheduleItemOutVO> handleGetVisitScheduleItemList(
			AuthenticationVO auth, Long trialId, boolean sort, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		Collection visitScheduleItems = visitScheduleItemDao.findByTrialSorted(trialId, sort, psf);
		visitScheduleItemDao.toVisitScheduleItemOutVOCollection(visitScheduleItems);
		return visitScheduleItems;
	}

	@Override
	protected Collection<VisitScheduleItemOutVO> handleGetVisitScheduleItemList(
			AuthenticationVO auth, Long trialId, Long probandGroupId, Long visitId, Long probandId, boolean expand, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (probandGroupId != null) {
			CheckIDUtil.checkProbandGroupId(probandGroupId, this.getProbandGroupDao());
		}
		if (visitId != null) {
			CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, this.getProbandDao());
		}
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		Collection visitScheduleItems = visitScheduleItemDao.findByTrialGroupVisitProbandTravel(trialId, probandGroupId, visitId, probandId, null, null, expand, psf);
		visitScheduleItemDao.toVisitScheduleItemOutVOCollection(visitScheduleItems);
		return visitScheduleItems;
	}

	@Override
	protected ECRFFieldOutVO handleMoveEcrfField(AuthenticationVO auth, Long ecrfFieldId, PositionMovement movement) throws Exception {
		return (new EcrfFieldMoveAdapter(this.getJournalEntryDao(), this.getECRFFieldDao(), this.getECRFDao(), this.getTrialDao())).move(ecrfFieldId, movement);
	}

	@Override
	protected ArrayList<ECRFFieldOutVO> handleMoveEcrfFieldTo(AuthenticationVO auth, Long ecrfFieldId, Long targetPosition)
			throws Exception {
		return (new EcrfFieldMoveAdapter(this.getJournalEntryDao(), this.getECRFFieldDao(), this.getECRFDao(), this.getTrialDao())).moveTo(ecrfFieldId, targetPosition);
	}

	@Override
	protected InquiryOutVO handleMoveInquiry(AuthenticationVO auth, Long inquiryId,
			PositionMovement movement) throws Exception {
		return (new InquiryMoveAdapter(this.getJournalEntryDao(), this.getInquiryDao(), this.getTrialDao())).move(inquiryId, movement);
	}

	@Override
	protected Collection<InquiryOutVO> handleMoveInquiryTo(
			AuthenticationVO auth, Long inquiryId, Long targetPosition)
			throws Exception {
		return (new InquiryMoveAdapter(this.getJournalEntryDao(), this.getInquiryDao(), this.getTrialDao())).moveTo(inquiryId, targetPosition);
	}

	@Override
	protected ProbandListEntryOutVO handleMoveProbandListEntry(
			AuthenticationVO auth, Long probandListEntryId, PositionMovement movement)
			throws Exception {
		return (new ProbandListEntryMoveAdapter(this.getUserPermissionProfileDao(), this.getJournalEntryDao(), this.getProbandListEntryDao(), this.getTrialDao())).move(
				probandListEntryId,
				movement);
	}

	@Override
	protected ProbandListEntryTagOutVO handleMoveProbandListEntryTag(
			AuthenticationVO auth, Long probandListEntryTagId, PositionMovement movement)
			throws Exception {
		return (new ProbandListEntryTagMoveAdapter(this.getJournalEntryDao(), this.getProbandListEntryTagDao(), this.getTrialDao())).move(probandListEntryTagId, movement);
	}

	private final static InputFieldType[] ECRF_CHART_DATE_FIELD_TYPES = { InputFieldType.DATE, InputFieldType.TIMESTAMP };
	// a time of day is often entered as text ("09:15"), eg. in series sections
	private final static InputFieldType[] ECRF_CHART_TIME_FIELD_TYPES = { InputFieldType.TIME, InputFieldType.SINGLE_LINE_TEXT };
	private final static InputFieldType[] ECRF_CHART_VALUE_FIELD_TYPES = { InputFieldType.INTEGER, InputFieldType.FLOAT };
	private final static InputFieldType[] ECRF_CHART_LABEL_FIELD_TYPES = { InputFieldType.SINGLE_LINE_TEXT, InputFieldType.MULTI_LINE_TEXT, InputFieldType.AUTOCOMPLETE,
			InputFieldType.SELECT_ONE_DROPDOWN, InputFieldType.SELECT_ONE_RADIO_H, InputFieldType.SELECT_ONE_RADIO_V, InputFieldType.SELECT_MANY_H, InputFieldType.SELECT_MANY_V,
			InputFieldType.INTEGER, InputFieldType.FLOAT };

	private void checkEcrfChartField(Long ecrfFieldId, ECRF ecrf, InputFieldType[] allowedTypes) throws ServiceException {
		if (ecrfFieldId != null) {
			ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
			ECRFField ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldId, ecrfFieldDao);
			if (!ecrf.equals(ecrfField.getEcrf())) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_FIELD_WRONG_ECRF, ecrfFieldDao.toECRFFieldOutVO(ecrfField).getUniqueName(),
						this.getECRFDao().toECRFOutVO(ecrf).getUniqueName());
			}
			InputFieldType fieldType = ecrfField.getField().getFieldType();
			for (int i = 0; i < allowedTypes.length; i++) {
				if (allowedTypes[i].equals(fieldType)) {
					return;
				}
			}
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_FIELD_TYPE_NOT_ALLOWED, ecrfFieldDao.toECRFFieldOutVO(ecrfField).getUniqueName(),
					L10nUtil.getInputFieldTypeName(Locales.USER, fieldType.name()));
		}
	}

	/**
	 * Checks the chart top-down (trial, eCRF, eCRF fields) and writes the definition back in normalized form, without the
	 * fields the chart type does not use.
	 */
	private void checkEcrfChartInput(ECRFChartInVO chartIn, Trial trial) throws ServiceException {
		if (CommonUtil.isEmptyString(chartIn.getTitle())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_TITLE_REQUIRED);
		}
		EcrfChartDefinition definition;
		try {
			definition = EcrfChartDefinition.fromJson(chartIn.getDefinition());
		} catch (RuntimeException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_DEFINITION_INVALID, e.getMessage());
		}
		if (definition.getEcrfId() == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_ECRF_REQUIRED);
		}
		ECRF ecrf = CheckIDUtil.checkEcrfId(definition.getEcrfId(), this.getECRFDao());
		if (!trial.equals(ecrf.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_WRONG_ECRF, CommonUtil.trialOutVOToString(this.getTrialDao().toTrialOutVO(trial)));
		}
		if (ECRFChartType.TIMELINE.equals(chartIn.getType())) {
			if (definition.getStartDateFieldId() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_START_DATE_FIELD_REQUIRED);
			}
			checkEcrfChartField(definition.getStartDateFieldId(), ecrf, ECRF_CHART_DATE_FIELD_TYPES);
			checkEcrfChartField(definition.getStartTimeFieldId(), ecrf, ECRF_CHART_TIME_FIELD_TYPES);
			checkEcrfChartField(definition.getStopDateFieldId(), ecrf, ECRF_CHART_DATE_FIELD_TYPES);
			checkEcrfChartField(definition.getStopTimeFieldId(), ecrf, ECRF_CHART_TIME_FIELD_TYPES);
			checkEcrfChartField(definition.getLabelFieldId(), ecrf, ECRF_CHART_LABEL_FIELD_TYPES);
			definition.setDateFieldId(null);
			definition.setTimeFieldId(null);
			definition.getValueFieldIds().clear();
			definition.setLinePer(null);
		} else {
			if (definition.getDateFieldId() == null && definition.getTimeFieldId() == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_DATE_FIELD_REQUIRED);
			}
			if (definition.getValueFieldIds().size() == 0) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_VALUE_FIELD_REQUIRED);
			}
			checkEcrfChartField(definition.getDateFieldId(), ecrf, ECRF_CHART_DATE_FIELD_TYPES);
			checkEcrfChartField(definition.getTimeFieldId(), ecrf, ECRF_CHART_TIME_FIELD_TYPES);
			Iterator<Long> valueFieldIdsIt = definition.getValueFieldIds().iterator();
			while (valueFieldIdsIt.hasNext()) {
				checkEcrfChartField(valueFieldIdsIt.next(), ecrf, ECRF_CHART_VALUE_FIELD_TYPES);
			}
			definition.setStartDateFieldId(null);
			definition.setStartTimeFieldId(null);
			definition.setStopDateFieldId(null);
			definition.setStopTimeFieldId(null);
			definition.setLabelFieldId(null);
		}
		chartIn.setDefinition(definition.toJson());
	}

	@Override
	protected ECRFChartOutVO handleAddEcrfChart(AuthenticationVO auth, ECRFChartInVO newEcrfChart) throws Exception {
		// lock the trial before reading the next position:
		Trial trial = CheckIDUtil.checkTrialId(newEcrfChart.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		checkEcrfChartInput(newEcrfChart, trial);
		ECRFChartDao ecrfChartDao = this.getECRFChartDao();
		ECRFChart ecrfChart = ecrfChartDao.eCRFChartInVOToEntity(newEcrfChart);
		Long maxPosition = ecrfChartDao.findMaxPosition(trial.getId());
		ecrfChart.setPosition(maxPosition == null ? CommonUtil.LIST_INITIAL_POSITION : maxPosition.longValue() + 1l);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(ecrfChart, now, user);
		ecrfChart = ecrfChartDao.create(ecrfChart);
		ECRFChartOutVO result = ecrfChartDao.toECRFChartOutVO(ecrfChart);
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.ECRF_CHART_CREATED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected ECRFChartOutVO handleDeleteEcrfChart(AuthenticationVO auth, Long ecrfChartId) throws Exception {
		ECRFChartDao ecrfChartDao = this.getECRFChartDao();
		ECRFChart ecrfChart = CheckIDUtil.checkEcrfChartId(ecrfChartId, ecrfChartDao);
		Trial trial = ecrfChart.getTrial();
		ECRFChartOutVO result = ecrfChartDao.toECRFChartOutVO(ecrfChart);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ecrfChartDao.remove(ecrfChart);
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.ECRF_CHART_DELETED, result, null, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected ECRFChartOutVO handleGetEcrfChart(AuthenticationVO auth, Long ecrfChartId) throws Exception {
		ECRFChartDao ecrfChartDao = this.getECRFChartDao();
		return ecrfChartDao.toECRFChartOutVO(CheckIDUtil.checkEcrfChartId(ecrfChartId, ecrfChartDao));
	}

	@Override
	protected Collection<ECRFChartOutVO> handleGetEcrfChartList(AuthenticationVO auth, Long trialId) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		ECRFChartDao ecrfChartDao = this.getECRFChartDao();
		Collection ecrfCharts = ecrfChartDao.findByTrial(trialId);
		ecrfChartDao.toECRFChartOutVOCollection(ecrfCharts);
		return ecrfCharts;
	}

	/**
	 * The current values of the given eCRF fields of a proband, for all visits, forms (repeat index) and series indexes.
	 */
	@Override
	protected Collection<ECRFFieldChartValueVO> handleGetEcrfFieldChartValues(AuthenticationVO auth, Long probandListEntryId, Set<Long> ecrfFieldIds) throws Exception {
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		HashSet<Long> checkedEcrfFieldIds = new HashSet<Long>();
		if (ecrfFieldIds != null) {
			Iterator<Long> ecrfFieldIdsIt = ecrfFieldIds.iterator();
			while (ecrfFieldIdsIt.hasNext()) {
				Long ecrfFieldId = ecrfFieldIdsIt.next();
				if (ecrfFieldId != null) {
					ECRFField ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldId, ecrfFieldDao);
					if (!listEntry.getTrial().equals(ecrfField.getTrial())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_VALUES_FIELD_WRONG_TRIAL, ecrfFieldId.toString());
					}
					checkedEcrfFieldIds.add(ecrfFieldId);
				}
			}
		}
		// oldest first: with an audit trail, the last value of a field, visit, form and index is the current one.
		// only the current ones are converted, the values of the older ones are not loaded
		LinkedHashMap<String, ECRFFieldValue> currentValues = new LinkedHashMap<String, ECRFFieldValue>();
		Iterator<ECRFFieldValue> it = this.getECRFFieldValueDao().findByListEntryEcrfFields(probandListEntryId, checkedEcrfFieldIds).iterator();
		while (it.hasNext()) {
			ECRFFieldValue ecrfFieldValue = it.next();
			Visit visit = ecrfFieldValue.getVisit();
			String key = ecrfFieldValue.getEcrfField().getId() + ":" + (visit != null ? visit.getId() : null) + ":" + ecrfFieldValue.getRepeatIndex() + ":"
					+ ecrfFieldValue.getIndex();
			currentValues.remove(key);
			currentValues.put(key, ecrfFieldValue);
		}
		ArrayList<ECRFFieldChartValueVO> result = new ArrayList<ECRFFieldChartValueVO>(currentValues.size());
		it = currentValues.values().iterator();
		while (it.hasNext()) {
			ECRFFieldValue ecrfFieldValue = it.next();
			ECRFFieldChartValueVO chartValue = new ECRFFieldChartValueVO();
			chartValue.setEcrfFieldId(ecrfFieldValue.getEcrfField().getId());
			Visit visit = ecrfFieldValue.getVisit();
			if (visit != null) {
				chartValue.setVisitId(visit.getId());
				chartValue.setVisitToken(visit.getToken());
			}
			chartValue.setRepeatIndex(ecrfFieldValue.getRepeatIndex());
			chartValue.setIndex(ecrfFieldValue.getIndex());
			InputFieldValue value = ecrfFieldValue.getValue();
			if (value != null) {
				chartValue.setTextValue(value.getStringValue());
				chartValue.setLongValue(value.getLongValue());
				chartValue.setFloatValue(value.getFloatValue());
				if (value.getUnit() != null) {
					chartValue.setUnitId(value.getUnit().getId());
					chartValue.setUnitName(InputFieldUnits.getName(value.getUnit()));
				}
				chartValue.setDateValue(value.getDateValue());
				chartValue.setTimeValue(value.getTimeValue());
				chartValue.setTimestampValue(value.getTimestampValue());
				StringBuilder selectionValueNames = new StringBuilder();
				Iterator<InputFieldSelectionSetValue> selectionValuesIt = value.getSelectionValues().iterator();
				while (selectionValuesIt.hasNext()) {
					InputFieldSelectionSetValue selectionValue = selectionValuesIt.next();
					if (selectionValueNames.length() > 0) {
						selectionValueNames.append(", ");
					}
					selectionValueNames.append(selectionValue.isLocalized() ? L10nUtil.getInputFieldSelectionSetValueName(Locales.USER, selectionValue.getNameL10nKey())
							: selectionValue.getNameL10nKey());
				}
				if (selectionValueNames.length() > 0) {
					chartValue.setSelectionValueNames(selectionValueNames.toString());
				}
			}
			result.add(chartValue);
		}
		return result;
	}

	@Override
	protected ECRFChartOutVO handleMoveEcrfChart(AuthenticationVO auth, Long ecrfChartId, PositionMovement movement) throws Exception {
		return (new EcrfChartMoveAdapter(this.getJournalEntryDao(), this.getECRFChartDao(), this.getTrialDao())).move(ecrfChartId, movement);
	}

	@Override
	protected ECRFChartOutVO handleUpdateEcrfChart(AuthenticationVO auth, ECRFChartInVO modifiedEcrfChart) throws Exception {
		// the trial is locked first, like when adding or moving a chart:
		Trial trial = CheckIDUtil.checkTrialId(modifiedEcrfChart.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		ECRFChartDao ecrfChartDao = this.getECRFChartDao();
		ECRFChart originalEcrfChart = CheckIDUtil.checkEcrfChartId(modifiedEcrfChart.getId(), ecrfChartDao);
		if (!trial.equals(originalEcrfChart.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_CHART_TRIAL_CHANGED);
		}
		checkEcrfChartInput(modifiedEcrfChart, trial);
		ECRFChartOutVO original = ecrfChartDao.toECRFChartOutVO(originalEcrfChart);
		ecrfChartDao.evict(originalEcrfChart);
		ECRFChart ecrfChart = ecrfChartDao.eCRFChartInVOToEntity(modifiedEcrfChart);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalEcrfChart, ecrfChart, now, user);
		ecrfChartDao.update(ecrfChart);
		ECRFChartOutVO result = ecrfChartDao.toECRFChartOutVO(ecrfChart);
		ServiceUtil.logSystemMessage(trial, result.getTrial(), now, user, SystemMessageCodes.ECRF_CHART_UPDATED, result, original, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected Collection<ProbandListEntryTagOutVO> handleMoveProbandListEntryTagTo(
			AuthenticationVO auth, Long probandListEntryTagId,
			Long targetPosition) throws Exception {
		return (new ProbandListEntryTagMoveAdapter(this.getJournalEntryDao(), this.getProbandListEntryTagDao(), this.getTrialDao())).moveTo(probandListEntryTagId, targetPosition);
	}

	@Override
	protected Collection<ProbandListEntryOutVO> handleMoveProbandListEntryTo(
			AuthenticationVO auth, Long probandListEntryId, Long targetPosition)
			throws Exception {
		return (new ProbandListEntryMoveAdapter(this.getUserPermissionProfileDao(), this.getJournalEntryDao(), this.getProbandListEntryDao(), this.getTrialDao())).moveTo(
				probandListEntryId,
				targetPosition);
	}

	@Override
	protected Collection<ECRFFieldOutVO> handleNormalizeEcrfFieldPositions(
			AuthenticationVO auth, Long groupEcrfFieldId) throws Exception {
		return (new EcrfFieldMoveAdapter(this.getJournalEntryDao(), this.getECRFFieldDao(), this.getECRFDao(), this.getTrialDao())).normalizePositions(groupEcrfFieldId);
	}

	@Override
	protected Collection<InquiryOutVO> handleNormalizeInquiryPositions(
			AuthenticationVO auth, Long groupInquiryId) throws Exception {
		return (new InquiryMoveAdapter(this.getJournalEntryDao(), this.getInquiryDao(), this.getTrialDao())).normalizePositions(groupInquiryId);
	}

	@Override
	protected Collection<ProbandListEntryOutVO> handleNormalizeProbandListEntryPositions(
			AuthenticationVO auth, Long trialId) throws Exception {
		return (new ProbandListEntryMoveAdapter(this.getUserPermissionProfileDao(), this.getJournalEntryDao(), this.getProbandListEntryDao(), this.getTrialDao()))
				.normalizePositions(trialId);
	}

	@Override
	protected Collection<ProbandListEntryTagOutVO> handleNormalizeProbandListEntryTagPositions(
			AuthenticationVO auth, Long trialId) throws Exception {
		return (new ProbandListEntryTagMoveAdapter(this.getJournalEntryDao(), this.getProbandListEntryTagDao(), this.getTrialDao())).normalizePositions(trialId);
	}

	@Override
	protected ECRFPDFVO handleRenderEcrf(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, String section, boolean blank) throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao);
		ProbandListEntryOutVO listEntryVO = probandListEntryDao.toProbandListEntryOutVO(listEntry);
		ECRFDao ecrfDao = this.getECRFDao();
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, ecrfDao);
		checkEcrfRepeatIndex(this.getECRFDao().load(ecrfId), repeatIndex, true);
		ECRFOutVO ecrfVO = ecrfDao.toECRFOutVO(ecrf);
		VisitOutVO visitVO = null;
		if (visitId != null) {
			visitVO = this.getVisitDao().toVisitOutVO(CheckIDUtil.checkVisitId(visitId, this.getVisitDao()));
		}
		LinkedHashSet<ProbandListEntryOutVO> listEntryVOs = new LinkedHashSet<ProbandListEntryOutVO>();
		TreeSet<ECRFOutVO> ecrfVOs = new TreeSet<ECRFOutVO>(new EcrfOutVONameComparator());
		TreeSet<VisitOutVO> visitVOs = new TreeSet<VisitOutVO>(new VisitOutVOTokenComparator());
		HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>> valueVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>>();
		HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>>> logVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>>>();
		HashMap<Long, Collection<ProbandListEntryTagValueOutVO>> listEntryTagValuesVOMap = new HashMap<Long, Collection<ProbandListEntryTagValueOutVO>>();
		HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>>> statusEntryVOMap = new HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>>>();
		HashMap<Long, SignatureVO> signatureVOMap = new HashMap<Long, SignatureVO>();
		HashMap<Long, InputFieldImageVO> inputFieldImageVOMap = new HashMap<Long, InputFieldImageVO>();
		// no section given: the whole form
		ServiceUtil.populateEcrfPDFVOMaps(listEntryVO, ecrfVO, visitVO, repeatIndex, blank,
				(CommonUtil.isEmptyString(section) ? ServiceUtil.getEcrfFieldValues(listEntryVO, ecrfVO, visitVO, repeatIndex, blank, false, false, null, null,
						this.getECRFFieldDao(),
						this.getECRFFieldValueDao(),
						this.getInputFieldSelectionSetValueDao(),
						this.getECRFFieldStatusEntryDao(),
						this.getECRFFieldStatusTypeDao())
						: getEcrfFieldValues(listEntryVO, ecrfVO, visitVO, repeatIndex, section, null, blank, false, false, null, null)).getPageValues(),
				listEntryVOs, ecrfVOs, visitVOs, valueVOMap, logVOMap, listEntryTagValuesVOMap, statusEntryVOMap, signatureVOMap, inputFieldImageVOMap,
				this.getInputFieldDao(),
				this.getECRFFieldValueDao(),
				this.getECRFStatusEntryDao(),
				this.getECRFFieldStatusEntryDao(),
				this.getProbandListEntryTagDao(),
				this.getProbandListEntryTagValueDao(),
				this.getSignatureDao());
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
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
		ServiceUtil.setEcrfPDFFileValueImageDataMap(painter, valueVOMap, listEntryTagValuesVOMap, blank, this.getFileDao());
		User user = CoreUtil.getUser();
		painter.getPdfVO().setRequestingUser(this.getUserDao().toUserOutVO(user));
		(new PDFImprinter(painter, painter)).render();
		ECRFPDFVO result = painter.getPdfVO();
		ServiceUtil.logSystemMessage(listEntry.getTrial(), listEntryVO.getProband(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), user,
				SystemMessageCodes.ECRF_PDF_RENDERED,
				result, null, journalEntryDao);
		ServiceUtil.logSystemMessage(listEntry.getProband(), listEntryVO.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), user,
				SystemMessageCodes.ECRF_PDF_RENDERED,
				result, null,
				journalEntryDao);
		return result;
	}

	@Override
	protected ECRFPDFVO handleRenderEcrfs(AuthenticationVO auth, Long trialId, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusTypeId, Boolean valueLockdown,
			Boolean done, Boolean validated,
			Boolean review, Boolean verified, boolean blank) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = null;
		if (trialId != null) {
			trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		}
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry listEntry = null;
		ProbandListEntryOutVO listEntryVO;
		if (probandListEntryId != null) {
			listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, probandListEntryDao);
		}
		ECRF ecrf = null;
		Visit visit = null;
		if (ecrfId != null) {
			ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
			if (visitId != null) {
				visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
			}
			checkEcrfVisit(ecrf, visit);
			checkEcrfRepeatIndex(ecrf, repeatIndex, false);
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_ID_NOT_NULL);
			}
		}
		if (ecrfStatusTypeId != null) {
			CheckIDUtil.checkEcrfStatusTypeId(ecrfStatusTypeId, this.getECRFStatusTypeDao());
		}
		LinkedHashSet<ProbandListEntryOutVO> listEntryVOs = new LinkedHashSet<ProbandListEntryOutVO>();
		ECRFPDFVO result = ServiceUtil.renderEcrfs(listEntry, trial, ecrf, visit, repeatIndex, ecrfStatusTypeId, valueLockdown, done, validated, review, verified, blank, listEntryVOs,
				this.getProbandListEntryDao(), this.getECRFDao(), this.getVisitDao(), this.getECRFFieldDao(), this.getECRFFieldValueDao(), this.getInputFieldDao(),
				this.getInputFieldSelectionSetValueDao(), this.getECRFStatusEntryDao(), this.getECRFFieldStatusEntryDao(), this.getECRFFieldStatusTypeDao(),
				this.getProbandListEntryTagDao(), this.getProbandListEntryTagValueDao(), this.getSignatureDao(), this.getUserDao(), this.getFileDao());
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		if (listEntry != null) {
			listEntryVO = probandListEntryDao.toProbandListEntryOutVO(listEntry);
			ServiceUtil.logSystemMessage(listEntry.getTrial(), listEntryVO.getProband(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
					ecrf != null ? SystemMessageCodes.ECRF_PDF_RENDERED : SystemMessageCodes.ECRFS_PDF_RENDERED,
					result, null, journalEntryDao);
			ServiceUtil.logSystemMessage(listEntry.getProband(), listEntryVO.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
					ecrf != null ? SystemMessageCodes.ECRF_PDF_RENDERED : SystemMessageCodes.ECRFS_PDF_RENDERED,
					result, null,
					journalEntryDao);
		} else {
			Iterator<ProbandListEntryOutVO> it = listEntryVOs.iterator();
			ProbandDao probandDao = this.getProbandDao();
			while (it.hasNext()) {
				listEntryVO = it.next();
				ServiceUtil.logSystemMessage(trialDao.load(listEntryVO.getTrial().getId()), listEntryVO.getProband(), CommonUtil.dateToTimestamp(result.getContentTimestamp()),
						CoreUtil.getUser(),
						ecrf != null ? SystemMessageCodes.ECRF_PDF_RENDERED : SystemMessageCodes.ECRFS_PDF_RENDERED,
						result, null, journalEntryDao);
				ServiceUtil.logSystemMessage(probandDao.load(listEntryVO.getProband().getId()), listEntryVO.getTrial(), CommonUtil.dateToTimestamp(result.getContentTimestamp()),
						CoreUtil.getUser(),
						ecrf != null ? SystemMessageCodes.ECRF_PDF_RENDERED : SystemMessageCodes.ECRFS_PDF_RENDERED,
						result, null,
						journalEntryDao);
			}
		}
		return result;
	}

	@Override
	protected ProbandListEntryTagsPDFVO handleRenderProbandListEntryTags(AuthenticationVO auth, Long trialId, Long probandId, boolean blank) throws Exception {
		ProbandDao probandDao = this.getProbandDao();
		Proband proband = CheckIDUtil.checkProbandId(probandId, probandDao);
		ProbandOutVO probandVO = probandDao.toProbandOutVO(proband);
		TrialDao trialDao = this.getTrialDao();
		Trial trial = null;
		TrialOutVO trialVO = null;
		if (trialId != null) {
			trial = CheckIDUtil.checkTrialId(trialId, trialDao);
			trialVO = trialDao.toTrialOutVO(trial);
		}
		ProbandListEntryTagsPDFVO result = ServiceUtil.renderProbandListEntryTags(proband, trial, blank,
				this.getProbandListEntryDao(), this.getProbandListEntryTagDao(), this.getProbandListEntryTagValueDao(),
				this.getInputFieldDao(), this.getInputFieldSelectionSetValueDao(), this.getUserDao(), this.getFileDao());
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		if (trial != null) {
			ServiceUtil.logSystemMessage(trial, probandVO, CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
					SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_PDF_RENDERED,
					result, null, journalEntryDao);
		}
		ServiceUtil.logSystemMessage(proband, trialVO, CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
				trial != null ? SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_PDF_RENDERED
						: SystemMessageCodes.PROBAND_LIST_ENTRY_TAGS_PDF_RENDERED,
				result, null,
				journalEntryDao);
		return result;
	}

	@Override
	protected ReimbursementsPDFVO handleRenderReimbursements(
			AuthenticationVO auth, Long trialId, Long probandId, PaymentMethod method, Boolean paid)
			throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = null;
		TrialOutVO trialVO = null;
		if (trialId != null) {
			trial = CheckIDUtil.checkTrialId(trialId, trialDao);
			trialVO = trialDao.toTrialOutVO(trial);
		}
		ProbandDao probandDao = this.getProbandDao();
		Proband proband = null;
		ProbandOutVO probandVO = null;
		if (probandId != null) {
			proband = CheckIDUtil.checkProbandId(probandId, probandDao);
			if (!proband.isPerson()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.MONEY_TRANSFER_PROBAND_NOT_PERSON);
			}
			probandVO = probandDao.toProbandOutVO(proband);
		}
		ReimbursementsPDFVO result = ServiceUtil.renderReimbursements(proband, trial, method, paid,
				this.getProbandDao(), this.getTrialDao(), this.getMoneyTransferDao(), this.getTrialTagValueDao(),
				this.getBankAccountDao(), this.getProbandAddressDao(), this.getUserDao());
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		if (trialVO != null) {
			if (probandVO != null) {
				ServiceUtil.logSystemMessage(trial, probandVO, CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
						SystemMessageCodes.REIMBURSEMENTS_PDF_RENDERED,
						result, null, journalEntryDao);
				ServiceUtil.logSystemMessage(proband, trialVO, CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
						SystemMessageCodes.REIMBURSEMENTS_PDF_RENDERED,
						result, null,
						journalEntryDao);
			} else {
				ServiceUtil.logSystemMessage(trial, trialVO, CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
						SystemMessageCodes.REIMBURSEMENTS_PDF_RENDERED,
						result, null, journalEntryDao);
			}
		} else if (probandVO != null) {
			ServiceUtil.logSystemMessage(proband, (TrialOutVO) null, CommonUtil.dateToTimestamp(result.getContentTimestamp()), CoreUtil.getUser(),
					SystemMessageCodes.REIMBURSEMENTS_PDF_NO_TRIAL_RENDERED, result, null,
					journalEntryDao);
		}
		return result;
	}

	@Override
	protected ECRFFieldValuesOutVO handleSetEcrfFieldValues(AuthenticationVO auth, Set<ECRFFieldValueInVO> ecrfFieldValuesIns, Long ecrfStatusEntryId, Boolean addSeries, boolean force, String fieldQuery,
			PSFVO psf)
			throws Exception {
		boolean loadPageResult = addSeries != null && psf != null;
		Object[] resultItems = setEcrfFieldValues(ecrfFieldValuesIns, ecrfStatusEntryId, loadPageResult, force);
		ECRFFieldValuesOutVO result;
		if (loadPageResult) {
			result = ServiceUtil.getEcrfFieldValues((ProbandListEntryOutVO) resultItems[1], (ECRFOutVO) resultItems[2], (VisitOutVO) resultItems[3], (Long) resultItems[4], addSeries, false, false,
					fieldQuery,
					psf,
					this.getECRFFieldDao(),
					this.getECRFFieldValueDao(), this.getInputFieldSelectionSetValueDao(), this.getECRFFieldStatusEntryDao(),
					this.getECRFFieldStatusTypeDao());
			result.setJsValues(((ECRFFieldValuesOutVO) resultItems[0]).getJsValues());
			result.setEcrfStatusEntryId(((ECRFFieldValuesOutVO) resultItems[0]).getEcrfStatusEntryId());
		} else {
			result = (ECRFFieldValuesOutVO) resultItems[0];
		}
		return result;
	}

	@Override
	protected ECRFFieldValuesOutVO handleSetEcrfFieldValues(AuthenticationVO auth, Set<ECRFFieldValueInVO> ecrfFieldValuesIns, Long ecrfStatusEntryId, String section, Long index,
			Boolean addSeries, boolean force, String fieldQuery, PSFVO psf)
			throws Exception {
		boolean loadPageResult = addSeries != null && psf != null;
		Object[] resultItems = setEcrfFieldValues(ecrfFieldValuesIns, ecrfStatusEntryId, loadPageResult, force);
		ECRFFieldValuesOutVO result;
		if (loadPageResult) {
			result = getEcrfFieldValues((ProbandListEntryOutVO) resultItems[1], (ECRFOutVO) resultItems[2], (VisitOutVO) resultItems[3], (Long) resultItems[4], section, index, addSeries, false, false,
					fieldQuery,
					psf);
			result.setJsValues(((ECRFFieldValuesOutVO) resultItems[0]).getJsValues());
			result.setEcrfStatusEntryId(((ECRFFieldValuesOutVO) resultItems[0]).getEcrfStatusEntryId());
		} else {
			return (ECRFFieldValuesOutVO) resultItems[0];
		}
		return result;
	}

	@Override
	protected ECRFStatusEntryVO handleSetEcrfStatusEntry(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusEntryId,
			Long version, Long ecrfStatusTypeId, Long probandListStatusTypeId)
			throws Exception {
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao(), LockMode.PESSIMISTIC_WRITE);
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao(), LockMode.PESSIMISTIC_WRITE); // lock order, field updates
		Visit visit = null;
		if (visitId != null) {
			visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		ECRFStatusType statusType = CheckIDUtil.checkEcrfStatusTypeId(ecrfStatusTypeId, this.getECRFStatusTypeDao());
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ECRFStatusEntry originalStatusEntry = this.getECRFStatusEntryDao().findByListEntryEcrfVisit(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex);
		checkEcrfStatusEntryId(originalStatusEntry, ecrfStatusEntryId, listEntry, ecrf, visit, repeatIndex);
		ECRFStatusEntryVO result;
		if (originalStatusEntry != null) {
			result = updateEcrfStatusEntry(originalStatusEntry, statusType, version, probandListStatusTypeId, now, user);
		} else {
			Object[] resultItems = addEcrfStatusEntry(listEntry, ecrf, visit, repeatIndex, statusType, probandListStatusTypeId, now, user);
			result = (ECRFStatusEntryVO) resultItems[1];
		}
		return result;
	}

	@Override
	protected ProbandListEntryTagValuesOutVO handleSetProbandListEntryTagValues(
			AuthenticationVO auth, Set<ProbandListEntryTagValueInVO> probandListEntryTagValuesIn, boolean force)
			throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ProbandListEntryTagValuesOutVO result = new ProbandListEntryTagValuesOutVO();
		ServiceException firstException = null;
		HashMap<Long, String> errorMessagesMap = new HashMap<Long, String>();
		ProbandListEntry listEntry = null;
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		if (probandListEntryTagValuesIn != null && probandListEntryTagValuesIn.size() > 0) {
			Trial trial = null;
			ArrayList<ProbandListEntryTagValueOutVO> tagValues = new ArrayList<ProbandListEntryTagValueOutVO>(probandListEntryTagValuesIn.size());
			ArrayList<ProbandListEntryTagValueJsonVO> jsTagValues = null;
			if (Settings.getBoolean(SettingCodes.PROBAND_LIST_ENTRY_TAG_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
					DefaultSettings.PROBAND_LIST_ENTRY_TAG_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
				jsTagValues = new ArrayList<ProbandListEntryTagValueJsonVO>(probandListEntryTagValuesIn.size());
			}
			Iterator<ProbandListEntryTagValueInVO> probandListEntryTagValuesInIt = probandListEntryTagValuesIn.iterator();
			while (probandListEntryTagValuesInIt.hasNext()) {
				ProbandListEntryTagValueInVO probandListEntryTagValueIn = probandListEntryTagValuesInIt.next();
				ProbandListEntryTag listEntryTag = CheckIDUtil.checkProbandListEntryTagId(probandListEntryTagValueIn.getTagId(), probandListEntryTagDao);
				if (trial == null) {
					trial = listEntryTag.getTrial();
					ServiceUtil.checkTrialLocked(trial);
				} else if (!trial.equals(listEntryTag.getTrial())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_VALUES_FOR_DIFFERENT_TRIALS);
				}
				if (listEntry == null) {
					listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryTagValueIn.getListEntryId(), probandListEntryDao, LockMode.PESSIMISTIC_WRITE);
					// then the input fields of all values, by id, so saves sharing input fields cannot deadlock (the changes checking for values lock them too):
					ArrayList<InputField> lockInputFields = new ArrayList<InputField>(probandListEntryTagValuesIn.size());
					HashMap<ProbandListEntryTag, Long> lockListEntryTags = new HashMap<ProbandListEntryTag, Long>();
					Iterator<ProbandListEntryTagValueInVO> lockIt = probandListEntryTagValuesIn.iterator();
					while (lockIt.hasNext()) {
						ProbandListEntryTagValueInVO lockTagValueIn = lockIt.next();
						ProbandListEntryTag lockListEntryTag = lockTagValueIn.getTagId() != null ? probandListEntryTagDao.load(lockTagValueIn.getTagId()) : null;
						if (lockListEntryTag != null) {
							lockInputFields.add(lockListEntryTag.getField());
							lockListEntryTags.put(lockListEntryTag, lockListEntryTag.getField().getId());
						}
					}
					ServiceUtil.lockInputFieldsForValues(lockInputFields, this.getInputFieldDao());
					// re-read the attributes: if the input field of one was changed while waiting, refuse like a concurrent modification
					Iterator<Map.Entry<ProbandListEntryTag, Long>> lockListEntryTagsIt = lockListEntryTags.entrySet().iterator();
					while (lockListEntryTagsIt.hasNext()) {
						Map.Entry<ProbandListEntryTag, Long> lockListEntryTag = lockListEntryTagsIt.next();
						probandListEntryTagDao.refresh(lockListEntryTag.getKey());
						if (!lockListEntryTag.getKey().getField().getId().equals(lockListEntryTag.getValue())) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.ENTITY_WAS_MODIFIED_SINCE, lockListEntryTag.getKey().getModifiedUser().getName());
						}
					}
					if (!trial.equals(listEntry.getTrial())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_VALUES_FOR_WRONG_TRIAL);
					}
					ServiceUtil.checkProbandLocked(listEntry.getProband());
				} else if (!listEntry.getId().equals(probandListEntryTagValueIn.getListEntryId())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TAG_VALUES_FOR_DIFFERENT_LIST_ENTRIES);
				}
				try {
					// a locked tag randomization result cannot be overwritten by saving the tag values:
					if (listEntryTag.isRandomize() && probandListEntryTagValueIn.getId() != null && trial.isRandomizationLocked() && listEntry.isRandomized()
							&& !Randomization.isGroupRandomization(trial.getRandomization())) {
						InputFieldValue originalTagValue = CheckIDUtil.checkProbandListEntryTagValueId(probandListEntryTagValueIn.getId(), this.getProbandListEntryTagValueDao())
								.getValue();
						if (!ServiceUtil.probandListEntryTagValueEquals(
								ServiceUtil.resolveInputFieldUnit(probandListEntryTagValueIn, listEntryTag.getField(), originalTagValue), originalTagValue, false)) {
							throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_RANDOMIZED_TAG_VALUE_CHANGED);
						}
					}
					addUpdateProbandListEntryTagValue(probandListEntryTagValueIn, listEntry, listEntryTag, now, user, force,
							Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_TRIAL),
							Settings.getBoolean(SettingCodes.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_PROBAND_LIST_ENTRY_TAG_VALUE_PROBAND),
							tagValues, jsTagValues);
				} catch (ServiceException e) {
					if (firstException == null) {
						firstException = e;
					}
					errorMessagesMap.put(listEntryTag.getId(), e.getMessage());
				}
			}
			if (firstException != null) {
				firstException.setData(errorMessagesMap);
				throw firstException;
			}
			Collections.sort(tagValues, new ProbandListEntryTagValueOutVOComparator());
			result.setPageValues(tagValues);
			if (jsTagValues != null) {
				result.setJsValues(jsTagValues);
			}
		}
		return result;
	}

	@Override
	protected TimelineEventOutVO handleSetTimelineEventDismissed(
			AuthenticationVO auth, Long timelineEventId, Long version, boolean dismissed, Integer maxInstances, Integer maxParentDepth, Integer maxChildrenDepth) throws Exception {
		TimelineEventDao timelineEventDao = this.getTimelineEventDao();
		TimelineEvent timelineEvent = CheckIDUtil.checkTimelineEventId(timelineEventId, timelineEventDao);
		TimelineEventOutVO original = timelineEventDao.toTimelineEventOutVO(timelineEvent, maxInstances, maxParentDepth, maxChildrenDepth);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(timelineEvent, version.longValue(), now, user);
		timelineEvent.setDismissed(dismissed);
		timelineEvent.setDismissedTimestamp(now);
		timelineEventDao.update(timelineEvent);
		notifyTimelineEventReminder(timelineEvent, now);
		TimelineEventOutVO result = timelineEventDao.toTimelineEventOutVO(timelineEvent, maxInstances, maxParentDepth, maxChildrenDepth);
		ServiceUtil.logSystemMessage(timelineEvent.getTrial(), result.getTrial(), now, user, dismissed ? SystemMessageCodes.TIMELINE_EVENT_DISMISSED_SET
				: SystemMessageCodes.TIMELINE_EVENT_DISMISSED_UNSET, result, original, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected Collection<ECRFStatusEntryVO> handleGetEcrfStatusEntriesToSign(AuthenticationVO auth, Long trialId, Long probandDepartmentId, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (probandDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(probandDepartmentId, this.getDepartmentDao());
		}
		// the verified eCRFs of the trials the user's identity signs in as a team member:
		Staff identity = CoreUtil.getUser().getIdentity();
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		Collection ecrfStatusEntries = ecrfStatusEntryDao.findToSign(identity != null ? identity.getId() : null, trialId, probandDepartmentId, psf);
		ecrfStatusEntryDao.toECRFStatusEntryVOCollection(ecrfStatusEntries);
		return ecrfStatusEntries;
	}

	@Override
	protected Collection<ECRFStatusEntryVO> handleSignVerifiedEcrfs(AuthenticationVO auth, Long trialId, Long probandListEntryId, boolean signAll) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		}
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao(), LockMode.PESSIMISTIC_WRITE);
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ArrayList<ECRFStatusEntryVO> results = new ArrayList<ECRFStatusEntryVO>();
		Iterator<ECRFStatusEntry> statusEntryIt = this.getECRFStatusEntryDao()
				.findByTrialListEntryDoneValidatedReviewVerified(trialId, probandListEntryId, null, null, null, signAll ? null : true, null).iterator();
		while (statusEntryIt.hasNext()) {
			ECRFStatusEntry statusEntry = statusEntryIt.next();
			Iterator<ECRFStatusType> it = statusEntry.getStatus().getTransitions().iterator();
			ECRFStatusType newStatus = null;
			while (it.hasNext()) {
				ECRFStatusType status = it.next();
				if ((signAll || !statusEntry.getStatus().equals(status)) && hasEcrfStatusAction(status, org.phoenixctms.ctsms.enumeration.ECRFStatusAction.SIGN_ECRF)) {
					newStatus = status;
					break;
				}
			}
			if (newStatus != null) {
				CoreUtil.getUserContext().checkSigning();
				checkTeamMemberSign(statusEntry.getListEntry().getTrial(), user);
				ECRFStatusEntryVO result = updateEcrfStatusEntry(statusEntry, newStatus,
						statusEntry.getVersion(), null, now,
						user);
				results.add(result);
			}
		}
		return results;
	}

	@Override
	protected ECRFOutVO handleUpdateEcrf(AuthenticationVO auth, ECRFInVO modifiedEcrf) throws Exception {
		ECRFDao ecrfDao = this.getECRFDao();
		SignatureDao signatureDao = this.getSignatureDao();
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		NotificationDao notificationDao = this.getNotificationDao();
		NotificationRecipientDao notificationRecipientDao = this.getNotificationRecipientDao();
		// lock the trial before the eCRF, like the eCRF name/revision collision finder and the eCRF field writes (trial changes are refused below):
		CheckIDUtil.checkTrialId(modifiedEcrf.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		ECRF originalEcrf = CheckIDUtil.checkEcrfId(modifiedEcrf.getId(), ecrfDao, LockMode.PESSIMISTIC_WRITE);
		lockEcrfInputFields(originalEcrf);
		ArrayList<ECRFStatusEntry> ecrfStatusEntriesToRemove = checkUpdateEcrfInput(modifiedEcrf, originalEcrf);
		ECRFOutVO original = ecrfDao.toECRFOutVO(originalEcrf);
		ecrfDao.evict(originalEcrf);
		ECRF ecrf = ecrfDao.eCRFInVOToEntity(modifiedEcrf);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		Iterator<ECRFStatusEntry> ecrfStatusEntriesIt = ecrfStatusEntriesToRemove.iterator();
		while (ecrfStatusEntriesIt.hasNext()) {
			ECRFStatusEntry ecrfStatusEntry = ecrfStatusEntriesIt.next();
			ProbandListEntry listEntry = ecrfStatusEntry.getListEntry();
			listEntry.removeEcrfStatusEntries(ecrfStatusEntry);
			ecrf.removeEcrfStatusEntries(ecrfStatusEntry);
			ServiceUtil.removeEcrfStatusEntry(ecrfStatusEntry, true,
					signatureDao, ecrfStatusEntryDao, notificationDao, notificationRecipientDao);
		}
		CoreUtil.modifyVersion(originalEcrf, ecrf, now, user);
		ecrfDao.update(ecrf);
		ECRFOutVO result = ecrfDao.toECRFOutVO(ecrf);
		ServiceUtil.logSystemMessage(ecrf.getTrial(), result.getTrial(), now, user, SystemMessageCodes.ECRF_UPDATED, result, original, this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(modifiedEcrf.getName(), modifiedEcrf.getTitle(), modifiedEcrf.getDescription(), modifiedEcrf.getRevision()));
		return result;
	}

	@Override
	protected ECRFFieldOutVO handleUpdateEcrfField(AuthenticationVO auth, ECRFFieldInVO modifiedEcrfField) throws Exception {
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		ECRFField originalEcrfField = CheckIDUtil.checkEcrfFieldId(modifiedEcrfField.getId(), ecrfFieldDao);
		checkUpdateEcrfFieldInput(originalEcrfField, modifiedEcrfField, true); // access original associations before evict
		ECRFFieldOutVO original = ecrfFieldDao.toECRFFieldOutVO(originalEcrfField);
		ecrfFieldDao.evict(originalEcrfField);
		ECRFField ecrfField = ecrfFieldDao.eCRFFieldInVOToEntity(modifiedEcrfField);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalEcrfField, ecrfField, now, user);
		ecrfFieldDao.update(ecrfField);
		ECRFFieldOutVO result = ecrfFieldDao.toECRFFieldOutVO(ecrfField);
		ServiceUtil.logSystemMessage(ecrfField.getTrial(), result.getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_UPDATED, result, original, this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(modifiedEcrfField.getSection(), modifiedEcrfField.getTitle(), modifiedEcrfField.getComment()));
		return result;
	}

	@Override
	protected Collection<ECRFFieldOutVO> handleUpdateEcrfFieldSections(AuthenticationVO auth, Long ecrfId, String oldSection, String newSection, boolean newSeries)
			throws Exception {
		ECRFDao ecrfDao = this.getECRFDao();
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, ecrfDao, LockMode.PESSIMISTIC_WRITE);
		lockEcrfInputFields(ecrf);
		ServiceUtil.checkTrialLocked(ecrf.getTrial());
		ServiceUtil.checkLockedEcrfs(ecrf, this.getECRFStatusEntryDao(), this.getECRFDao());
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		Collection<ECRFField> ecrfFields = ecrfFieldDao.findByEcrfSectionPosition(ecrfId, oldSection, null);
		ArrayList<ECRFFieldOutVO> result;
		if (ecrfFields.size() > 0) {
			Timestamp now = new Timestamp(System.currentTimeMillis());
			User user = CoreUtil.getUser();
			//long newSectionExistingFieldCount = ecrfFieldDao.getCount(ecrfId, newSection, null);
			result = new ArrayList<ECRFFieldOutVO>(ecrfFields.size());
			JournalEntryDao journalEntryDao = this.getJournalEntryDao();
			ECRFFieldValueDao ecrfFieldValueDao = this.getECRFFieldValueDao();
			ECRFFieldStatusEntryDao ecrfFieldStatusEntryDao = this.getECRFFieldStatusEntryDao();
			Iterator<ECRFField> ecrfFieldsIt = ecrfFields.iterator();
			ArrayList<ECRFFieldInVO> ecrfFieldIns = new ArrayList<ECRFFieldInVO>();
			while (ecrfFieldsIt.hasNext()) {
				ECRFField originalEcrfField = ecrfFieldsIt.next();
				ECRFFieldInVO ecrfFieldIn = new ECRFFieldInVO();
				ecrfFieldIn.setId(originalEcrfField.getId());
				ecrfFieldIn.setEcrfId(ecrfId);
				ecrfFieldIn.setPosition(originalEcrfField.getPosition());
				ecrfFieldIn.setSection(newSection);
				ecrfFieldIn.setSeries(newSeries);
				ecrfFieldIn.setRef(originalEcrfField.getRef());
				if (originalEcrfField.isSeries() != ecrfFieldIn.getSeries()) {
					if (ecrfFieldValueDao.getCount(ecrfFieldIn.getId(), false) > 0) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_WITH_VALUES_SERIES_FLAG_CHANGED);
					}
					//long statusEntryCount = this.getECRFFieldStatusEntryDao().getCount(ecrfFieldIn.getId(), false);
					if (ecrfFieldStatusEntryDao.getCount(ecrfFieldIn.getId(), false) > 0) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_WITH_STATUS_ENTRIES_SERIES_FLAG_CHANGED);
					}
				}
				boolean sectionChanged = ecrfFieldDao.getCount(ecrfFieldIn.getEcrfId(), ecrfFieldIn.getSection(), ecrfFieldIn.getId()) == 0l;
				if (sectionChanged || originalEcrfField.isSeries() != ecrfFieldIn.getSeries()) {
					ECRFFieldOutVO original = ecrfFieldDao.toECRFFieldOutVO(originalEcrfField);
					ecrfFieldDao.evict(originalEcrfField);
					ECRFField ecrfField = ecrfFieldDao.load(originalEcrfField.getId());
					ecrfField.setSection(newSection);
					ecrfField.setSeries(newSeries);
					CoreUtil.modifyVersion(originalEcrfField, ecrfField, now, user);
					ecrfFieldDao.update(ecrfField);
					ECRFFieldOutVO modified = ecrfFieldDao.toECRFFieldOutVO(ecrfField);
					ServiceUtil.logSystemMessage(ecrfField.getTrial(), modified.getTrial(), now, user, SystemMessageCodes.ECRF_FIELD_UPDATED, modified, original, journalEntryDao);
					result.add(modified);
					ecrfFieldIns.add(ecrfFieldIn);
				}
			}
			Iterator<ECRFFieldInVO> it = ecrfFieldIns.iterator();
			while (it.hasNext()) {
				ECRFFieldInVO modifiedEcrfField = it.next();
				checkEcrfFieldInputDeferredConstraints(modifiedEcrfField);
				checkSectionIndexes(modifiedEcrfField, ecrf.getEcrfStatusEntries());
			}
		} else {
			result = new ArrayList<ECRFFieldOutVO>();
		}
		return result;
	}

	@Override
	protected InquiryOutVO handleUpdateInquiry(AuthenticationVO auth, InquiryInVO modifiedInquiry)
			throws Exception {
		InquiryDao inquiryDao = this.getInquiryDao();
		Inquiry originalInquiry = CheckIDUtil.checkInquiryId(modifiedInquiry.getId(), inquiryDao);
		checkUpdateInquiryInput(originalInquiry, modifiedInquiry, true); // access original associations before evict
		InquiryOutVO original = inquiryDao.toInquiryOutVO(originalInquiry);
		inquiryDao.evict(originalInquiry);
		Inquiry inquiry = inquiryDao.inquiryInVOToEntity(modifiedInquiry);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalInquiry, inquiry, now, user);
		inquiryDao.update(inquiry);
		InquiryOutVO result = inquiryDao.toInquiryOutVO(inquiry);
		ServiceUtil.logSystemMessage(inquiry.getTrial(), result.getTrial(), now, user, SystemMessageCodes.INQUIRY_UPDATED, result, original, this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(modifiedInquiry.getCategory(), modifiedInquiry.getTitle(), modifiedInquiry.getComment()));
		return result;
	}

	@Override
	protected ProbandGroupOutVO handleUpdateProbandGroup(
			AuthenticationVO auth, ProbandGroupInVO modifiedProbandGroup) throws Exception {
		ProbandGroupDao probandGroupDao = this.getProbandGroupDao();
		ProbandGroup originalProbandGroup = CheckIDUtil.checkProbandGroupId(modifiedProbandGroup.getId(), probandGroupDao);
		checkProbandGroupInput(modifiedProbandGroup);
		if (!modifiedProbandGroup.getTrialId().equals(originalProbandGroup.getTrial().getId())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_GROUP_TRIAL_CHANGED);
		}
		ProbandGroupOutVO original = probandGroupDao.toProbandGroupOutVO(originalProbandGroup);
		probandGroupDao.evict(originalProbandGroup);
		ProbandGroup probandGroup = probandGroupDao.probandGroupInVOToEntity(modifiedProbandGroup);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalProbandGroup, probandGroup, now, user);
		probandGroupDao.update(probandGroup);
		ProbandGroupOutVO result = probandGroupDao.toProbandGroupOutVO(probandGroup);
		ServiceUtil.logSystemMessage(probandGroup.getTrial(), result.getTrial(), now, user, SystemMessageCodes.PROBAND_GROUP_UPDATED, result, original, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected ProbandListEntryOutVO handleUpdateProbandListEntry(
			AuthenticationVO auth, ProbandListEntryInVO modifiedProbandListEntry, Long probandListStatusTypeId, boolean randomize) throws Exception {
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		// lock the trial, then the list entry, like deleting it and saving its values, before reading its last status and group (trial changes are refused below):
		CheckIDUtil.checkTrialId(modifiedProbandListEntry.getTrialId(), this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		ProbandListEntry originalProbandListEntry = CheckIDUtil.checkProbandListEntryId(modifiedProbandListEntry.getId(), probandListEntryDao, LockMode.PESSIMISTIC_WRITE);
		ProbandListStatusEntry lastStatus = originalProbandListEntry.getLastStatus();
		checkProbandListEntryInput(modifiedProbandListEntry, false, false, lastStatus == null ? null : lastStatus.getRealTimestamp()); // access original associations before evict
		if (!modifiedProbandListEntry.getTrialId().equals(originalProbandListEntry.getTrial().getId())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_TRIAL_CHANGED);
		}
		boolean probandChanged = !modifiedProbandListEntry.getProbandId().equals(originalProbandListEntry.getProband().getId());
		Long originalProbandDepartmentId = originalProbandListEntry.getProband().getDepartment().getId();
		boolean groupChanged;
		Trial trial = CheckIDUtil.checkTrialId(modifiedProbandListEntry.getTrialId(), this.getTrialDao());
		boolean randomizationLocked = trial.isRandomizationLocked() && originalProbandListEntry.isRandomized();
		if (randomize && randomizationLocked) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_ALREADY_RANDOMIZED);
		}
		if (probandChanged && randomizationLocked) {
			// would drop the randomized subject like deleting its entry:
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_RANDOMIZED_PROBAND_CHANGED);
		}
		Randomization randomization = getRandomization(trial, randomize, modifiedProbandListEntry.getGroupId());
		ProbandGroup group;
		boolean randomized = false;
		if (randomization != null && RandomizationType.GROUP.equals(randomization.getType())) {
			group = randomization.getRandomizedProbandGroup(trial, originalProbandListEntry);
			randomized = true;
		} else {
			group = (modifiedProbandListEntry.getGroupId() != null ? CheckIDUtil.checkProbandGroupId(modifiedProbandListEntry.getGroupId(), this.getProbandGroupDao()) : null);
		}
		if (group != null && originalProbandListEntry.getGroup() != null) {
			groupChanged = !group.equals(originalProbandListEntry.getGroup());
		} else if (group == null && originalProbandListEntry.getGroup() != null) {
			groupChanged = true;
		} else if (group != null && originalProbandListEntry.getGroup() == null) {
			groupChanged = true;
		} else {
			groupChanged = false;
		}
		// a locked group randomization result cannot be overwritten by a plain save:
		if (groupChanged && randomizationLocked && Randomization.isGroupRandomization(trial.getRandomization())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_RANDOMIZED_GROUP_CHANGED);
		}
		ProbandListEntryOutVO original = probandListEntryDao.toProbandListEntryOutVO(originalProbandListEntry);
		probandListEntryDao.evict(originalProbandListEntry);
		ProbandListEntry probandListEntry = probandListEntryDao.probandListEntryInVOToEntity(modifiedProbandListEntry);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		if (randomization != null) {
			probandListEntry.setRandomized(true);
			if (RandomizationType.GROUP.equals(randomization.getType())) {
				if (probandListEntry.getGroup() != null) {
					probandListEntry.getGroup().removeProbandListEntries(probandListEntry);
				}
				probandListEntry.setGroup(group);
				group.addProbandListEntries(probandListEntry);
			}
		}
		CoreUtil.modifyVersion(originalProbandListEntry, probandListEntry, now, user);
		probandListEntryDao.update(probandListEntry);
		if (probandChanged && !originalProbandDepartmentId.equals(probandListEntry.getProband().getDepartment().getId())) {
			removeSignatureSubjectSalts(probandListEntry);
		}
		if (randomization != null) {
			if (!RandomizationType.GROUP.equals(randomization.getType())) {
				applyListEntryTagRandomization(trial, probandListEntry, originalProbandListEntry, randomization, now, user);
				randomized = true;
			}
		}
		if (probandChanged || groupChanged || randomized) {
			addProbandListEntryUpdatedProbandListStatusEntry(
					randomized ? ProbandListStatusReasonCodes.LIST_ENTRY_RANDOMIZED_AND_UPDATED : ProbandListStatusReasonCodes.LIST_ENTRY_UPDATED,
					randomized ? ProbandListStatusReasonCodes.LIST_ENTRY_RANDOMIZED_AND_UPDATED_NO_GROUP : ProbandListStatusReasonCodes.LIST_ENTRY_UPDATED_NO_GROUP,
					probandListEntry, probandListStatusTypeId, now, user);
		}
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ProbandListEntryOutVO result = probandListEntryDao.toProbandListEntryOutVO(probandListEntry);
		if (randomization != null) {
			logSystemMessage(probandListEntry.getProband(), result.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_RANDOMIZED_AND_UPDATED, result,
					original,
					randomization.getRandomizationInfoVO(), journalEntryDao);
			logSystemMessage(probandListEntry.getTrial(), result.getProband(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_RANDOMIZED_AND_UPDATED, result,
					original,
					randomization.getRandomizationInfoVO(), journalEntryDao);
		} else {
			ServiceUtil.logSystemMessage(probandListEntry.getProband(), result.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_UPDATED, result, original,
					journalEntryDao);
			ServiceUtil.logSystemMessage(probandListEntry.getTrial(), result.getProband(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_UPDATED, result, original,
					journalEntryDao);
		}
		return result;
	}

	@Override
	protected ProbandListEntryTagOutVO handleUpdateProbandListEntryTag(
			AuthenticationVO auth, ProbandListEntryTagInVO modifiedProbandListEntryTag)
			throws Exception {
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		ProbandListEntryTag originalProbandListEntryTag = CheckIDUtil.checkProbandListEntryTagId(modifiedProbandListEntryTag.getId(), probandListEntryTagDao);
		checkUpdateProbandListEntryTagInput(originalProbandListEntryTag, modifiedProbandListEntryTag, true); // access original associations before evict
		ProbandListEntryTagOutVO original = probandListEntryTagDao.toProbandListEntryTagOutVO(originalProbandListEntryTag);
		probandListEntryTagDao.evict(originalProbandListEntryTag);
		ProbandListEntryTag probandListEntryTag = probandListEntryTagDao.probandListEntryTagInVOToEntity(modifiedProbandListEntryTag);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalProbandListEntryTag, probandListEntryTag, now, user);
		probandListEntryTagDao.update(probandListEntryTag);
		ProbandListEntryTagOutVO result = probandListEntryTagDao.toProbandListEntryTagOutVO(probandListEntryTag);
		ServiceUtil.logSystemMessage(probandListEntryTag.getTrial(), result.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_TAG_UPDATED, result, original,
				this.getJournalEntryDao());
		// characters the eCRF, inquiry and proband list attribute PDFs cannot print (a warning, the change is saved):
		result.setMissingPdfGlyphs(PDFGlyphCheck.getMissingCharacters(modifiedProbandListEntryTag.getTitle(), modifiedProbandListEntryTag.getComment()));
		return result;
	}

	@Override
	protected StratificationRandomizationListOutVO handleUpdateStratificationRandomizationList(AuthenticationVO auth,
			StratificationRandomizationListInVO modifiedStratificationRandomizationList, RandomizationListCodesVO modifiedCodes, boolean purgeOldCodes)
			throws Exception {
		StratificationRandomizationListDao stratificationRandomizationListDao = this.getStratificationRandomizationListDao();
		StratificationRandomizationList originalRandomizationList = CheckIDUtil.checkStratificationRandomizationListId(modifiedStratificationRandomizationList.getId(),
				stratificationRandomizationListDao);
		ServiceUtil.checkTeamMemberUnblind(originalRandomizationList.getTrial(), CoreUtil.getUser());
		ServiceUtil.checkTeamMemberUnblind(CheckIDUtil.checkTrialId(modifiedStratificationRandomizationList.getTrialId(), this.getTrialDao()), CoreUtil.getUser());
		ArrayList<RandomizationListCodeInVO> codes = checkStratificationRandomizationListInput(modifiedStratificationRandomizationList,
				modifiedCodes != null ? modifiedCodes.getCodes() : null, true);
		StratificationRandomizationListOutVO original = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(originalRandomizationList);
		stratificationRandomizationListDao.evict(originalRandomizationList);
		StratificationRandomizationList randomizationList = stratificationRandomizationListDao.stratificationRandomizationListInVOToEntity(modifiedStratificationRandomizationList);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalRandomizationList, randomizationList, now, user);
		stratificationRandomizationListDao.update(randomizationList);
		ServiceUtil.createRandomizationListCodes(randomizationList, codes, purgeOldCodes, now, user, this.getRandomizationListCodeDao(), this.getRandomizationListCodeValueDao());
		StratificationRandomizationListOutVO result = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(randomizationList);
		ServiceUtil.logSystemMessage(randomizationList.getTrial(), result.getTrial(), now, user, SystemMessageCodes.STRATIFICATION_RANDOMIZATION_LIST_UPDATED, result, original,
				this.getJournalEntryDao());
		return result;
	}

	@Override
	protected StratificationRandomizationListOutVO handleAddUpdateStratificationRandomizationList(AuthenticationVO auth,
			StratificationRandomizationListInVO modifiedStratificationRandomizationList, RandomizationListCodesVO modifiedCodes, boolean purgeOldCodes)
			throws Exception {
		StratificationRandomizationListDao stratificationRandomizationListDao = this.getStratificationRandomizationListDao();
		if (modifiedStratificationRandomizationList.getId() != null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.STRATIFICATION_RANDOMIZATION_LIST_ID_NOT_NULL);
		}
		ServiceUtil.checkTeamMemberUnblind(CheckIDUtil.checkTrialId(modifiedStratificationRandomizationList.getTrialId(), this.getTrialDao()), CoreUtil.getUser());
		ArrayList<RandomizationListCodeInVO> codes = checkStratificationRandomizationListInput(modifiedStratificationRandomizationList,
				modifiedCodes != null ? modifiedCodes.getCodes() : null, false);
		StratificationRandomizationList originalRandomizationList;
		try {
			originalRandomizationList = stratificationRandomizationListDao.findByTrialTagValues(modifiedStratificationRandomizationList.getTrialId(),
					new HashSet<Long>(modifiedStratificationRandomizationList.getSelectionSetValueIds())).iterator().next();
		} catch (NoSuchElementException e) {
			originalRandomizationList = null;
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		StratificationRandomizationListOutVO result;
		if (originalRandomizationList != null) {
			StratificationRandomizationListOutVO original = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(originalRandomizationList);
			stratificationRandomizationListDao.evict(originalRandomizationList);
			StratificationRandomizationListInVO randomizationListIn = new StratificationRandomizationListInVO(modifiedStratificationRandomizationList);
			randomizationListIn.setId(original.getId());
			randomizationListIn.setVersion(original.getVersion());
			StratificationRandomizationList randomizationList = stratificationRandomizationListDao.stratificationRandomizationListInVOToEntity(randomizationListIn);
			CoreUtil.modifyVersion(originalRandomizationList, randomizationList, now, user);
			stratificationRandomizationListDao.update(randomizationList);
			ServiceUtil.createRandomizationListCodes(randomizationList, codes, purgeOldCodes, now, user, this.getRandomizationListCodeDao(),
					this.getRandomizationListCodeValueDao());
			result = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(randomizationList);
			ServiceUtil.logSystemMessage(randomizationList.getTrial(), result.getTrial(), now, user, SystemMessageCodes.STRATIFICATION_RANDOMIZATION_LIST_UPDATED, result, original,
					this.getJournalEntryDao());
		} else {
			StratificationRandomizationList randomizationList = stratificationRandomizationListDao
					.stratificationRandomizationListInVOToEntity(modifiedStratificationRandomizationList);
			CoreUtil.modifyVersion(randomizationList, now, user);
			randomizationList = stratificationRandomizationListDao.create(randomizationList);
			ServiceUtil.createRandomizationListCodes(randomizationList, codes, false, now, user, this.getRandomizationListCodeDao(), this.getRandomizationListCodeValueDao());
			result = stratificationRandomizationListDao.toStratificationRandomizationListOutVO(randomizationList);
			ServiceUtil.logSystemMessage(randomizationList.getTrial(), result.getTrial(), now, user, SystemMessageCodes.STRATIFICATION_RANDOMIZATION_LIST_CREATED, result, null,
					this.getJournalEntryDao());
		}
		return result;
	}

	@Override
	protected TeamMemberOutVO handleUpdateTeamMember(
			AuthenticationVO auth, TeamMemberInVO modifiedTeamMember) throws Exception {
		TeamMemberDao teamMemberDao = this.getTeamMemberDao();
		TeamMember originalTeamMember = CheckIDUtil.checkTeamMemberId(modifiedTeamMember.getId(), teamMemberDao);
		checkTeamMemberInput(modifiedTeamMember);
		TeamMemberOutVO original = teamMemberDao.toTeamMemberOutVO(originalTeamMember);
		teamMemberDao.evict(originalTeamMember);
		TeamMember teamMember = teamMemberDao.teamMemberInVOToEntity(modifiedTeamMember);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalTeamMember, teamMember, now, user);
		TeamMemberOutVO result = teamMemberDao.toTeamMemberOutVO(teamMember);
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ServiceUtil.logSystemMessage(teamMember.getTrial(), result.getStaff(), now, user, SystemMessageCodes.TEAM_MEMBER_UPDATED, result, original, journalEntryDao);
		ServiceUtil.logSystemMessage(teamMember.getStaff(), result.getTrial(), now, user, SystemMessageCodes.TEAM_MEMBER_UPDATED, result, original, journalEntryDao);
		return result;
	}

	private void checkTimelineEventLoop(TimelineEvent timelineEvent) throws ServiceException {
		(new TimelineEventReflexionGraph(this.getTimelineEventDao())).checkGraphLoop(timelineEvent, true, false);
	}

	private void shiftTimelineEventChildren(TimelineEvent timelineEvent, long deltaDays, Timestamp now, User user, Integer maxInstances, Integer maxParentDepth,
			Integer maxChildrenDepth) throws Exception {
		if (deltaDays > 0l) {
			TimelineEventDao timelineEventDao = this.getTimelineEventDao();
			JournalEntryDao journalEntry = this.getJournalEntryDao();
			Iterator<TimelineEvent> it = timelineEvent.getChildren().iterator();
			while (it.hasNext()) {
				TimelineEvent child = it.next();
				TimelineEventOutVO original = timelineEventDao.toTimelineEventOutVO(child, maxInstances, maxParentDepth, maxChildrenDepth);
				child.setStart(DateCalc.addInterval(child.getStart(), VariablePeriod.EXPLICIT, deltaDays));
				if (child.getStop() != null) {
					child.setStop(DateCalc.addInterval(child.getStop(), VariablePeriod.EXPLICIT, deltaDays));
				}
				CoreUtil.modifyVersion(child, child.getVersion(), now, user);
				timelineEventDao.update(child);
				notifyTimelineEventReminder(child, now);
				TimelineEventOutVO result = timelineEventDao.toTimelineEventOutVO(child, maxInstances, maxParentDepth, maxChildrenDepth);
				ServiceUtil
						.logSystemMessage(child.getTrial(), result.getTrial(), now, user, SystemMessageCodes.TIMELINE_EVENT_SHIFTED_CHILD_UPDATED, result, original,
								journalEntry);
			}
			it = timelineEvent.getChildren().iterator();
			while (it.hasNext()) {
				shiftTimelineEventChildren(it.next(), deltaDays, now, user, maxInstances, maxParentDepth, maxChildrenDepth);
			}
		}
	}

	@Override
	protected TimelineEventOutVO handleUpdateTimelineEvent(
			AuthenticationVO auth, TimelineEventInVO modifiedTimelineEvent, Integer maxInstances, Integer maxParentDepth, Integer maxChildrenDepth) throws Exception {
		TimelineEventDao timelineEventDao = this.getTimelineEventDao();
		TimelineEvent originalTimelineEvent = CheckIDUtil.checkTimelineEventId(modifiedTimelineEvent.getId(), timelineEventDao);
		checkTimelineEventInput(modifiedTimelineEvent);
		TimelineEventOutVO original = timelineEventDao.toTimelineEventOutVO(originalTimelineEvent, maxInstances, maxParentDepth, maxChildrenDepth);
		timelineEventDao.evict(originalTimelineEvent);
		TimelineEvent timelineEvent = timelineEventDao.timelineEventInVOToEntity(modifiedTimelineEvent);
		checkTimelineEventLoop(timelineEvent);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		shiftTimelineEventChildren(timelineEvent, DateCalc.dateDeltaDays(original.getStart(), timelineEvent.getStart()), now, user, maxInstances, maxParentDepth, maxChildrenDepth);
		CoreUtil.modifyVersion(originalTimelineEvent, timelineEvent, now, user);
		timelineEvent.setDismissedTimestamp(now);
		timelineEventDao.update(timelineEvent);
		notifyTimelineEventReminder(timelineEvent, now);
		TimelineEventOutVO result = timelineEventDao.toTimelineEventOutVO(timelineEvent, maxInstances, maxParentDepth, maxChildrenDepth);
		ServiceUtil
				.logSystemMessage(timelineEvent.getTrial(), result.getTrial(), now, user, SystemMessageCodes.TIMELINE_EVENT_UPDATED, result, original, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected TrialOutVO handleUpdateTrial(AuthenticationVO auth, TrialInVO modifiedTrial, RandomizationListCodesVO modifiedCodes, boolean purgeOldCodes)
			throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial originalTrial = CheckIDUtil.checkTrialId(modifiedTrial.getId(), trialDao, LockMode.PESSIMISTIC_WRITE);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		if (!ServiceUtil.isTeamMemberUnblind(originalTrial, user)) {
			modifiedTrial = keepRandomizationList(originalTrial, modifiedTrial, modifiedCodes, purgeOldCodes, user);
		}
		ArrayList<RandomizationListCodeInVO> codes = checkUpdateTrialInput(originalTrial, modifiedTrial, modifiedCodes != null ? modifiedCodes.getCodes() : null, user);
		TrialStatusType originalTrialStatusType = originalTrial.getStatus();
		TrialOutVO original = trialDao.toTrialOutVO(originalTrial);
		this.getTrialStatusTypeDao().evict(originalTrialStatusType);
		trialDao.evict(originalTrial);
		Trial trial = trialDao.trialInVOToEntity(modifiedTrial);
		// restart the random number generator of the randomization, if the randomization mode changes:
		if (modifiedTrial.getRandomization() == null) {
			trial.setRandom(null);
		} else if (original.getRandomization() == null) {
			trial.setRandom(null);
		} else if (!original.getRandomization().getMode().equals(modifiedTrial.getRandomization())) {
			trial.setRandom(null);
		}
		CoreUtil.modifyVersion(originalTrial, trial, now, user);
		trialDao.update(trial);
		ServiceUtil.createRandomizationListCodes(trial, codes, purgeOldCodes, now, user, this.getRandomizationListCodeDao(), this.getRandomizationListCodeValueDao());
		execTrialStatusActions(originalTrialStatusType, trial, now, user);
		TrialOutVO result = trialDao.toTrialOutVO(trial);
		ServiceUtil.logSystemMessage(trial, result, now, user, SystemMessageCodes.TRIAL_UPDATED, result, original, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected TrialTagValueOutVO handleUpdateTrialTagValue(
			AuthenticationVO auth, TrialTagValueInVO modifiedTrialTagValue) throws Exception {
		TrialTagValueDao tagValueDao = this.getTrialTagValueDao();
		TrialTagValue originalTagValue = CheckIDUtil.checkTrialTagValueId(modifiedTrialTagValue.getId(), tagValueDao);
		checkTrialTagValueInput(modifiedTrialTagValue);
		TrialTagValueOutVO original = tagValueDao.toTrialTagValueOutVO(originalTagValue);
		tagValueDao.evict(originalTagValue);
		TrialTagValue tagValue = tagValueDao.trialTagValueInVOToEntity(modifiedTrialTagValue);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalTagValue, tagValue, now, user);
		tagValueDao.update(tagValue);
		TrialTagValueOutVO result = tagValueDao.toTrialTagValueOutVO(tagValue);
		ServiceUtil.logSystemMessage(tagValue.getTrial(), result.getTrial(), now, user, SystemMessageCodes.TRIAL_TAG_VALUE_UPDATED, result, original, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected VisitOutVO handleUpdateVisit(AuthenticationVO auth, VisitInVO modifiedVisit)
			throws Exception {
		VisitDao visitDao = this.getVisitDao();
		Visit originalVisit = CheckIDUtil.checkVisitId(modifiedVisit.getId(), visitDao);
		checkVisitInput(modifiedVisit);
		if (!modifiedVisit.getTrialId().equals(originalVisit.getTrial().getId())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_TRIAL_CHANGED);
		}
		VisitOutVO original = visitDao.toVisitOutVO(originalVisit);
		visitDao.evict(originalVisit);
		Visit visit = visitDao.visitInVOToEntity(modifiedVisit);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalVisit, visit, now, user);
		visitDao.update(visit);
		VisitOutVO result = visitDao.toVisitOutVO(visit);
		ServiceUtil.logSystemMessage(visit.getTrial(), result.getTrial(), now, user, SystemMessageCodes.VISIT_UPDATED, result, original, this.getJournalEntryDao());
		return result;
	}

	@Override
	protected VisitScheduleItemOutVO handleUpdateVisitScheduleItem(
			AuthenticationVO auth, VisitScheduleItemInVO modifiedVisitScheduleItem) throws Exception {
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		VisitScheduleItem originalVisitScheduleItem = CheckIDUtil.checkVisitScheduleItemId(modifiedVisitScheduleItem.getId(), visitScheduleItemDao);
		checkVisitScheduleItemInput(modifiedVisitScheduleItem);
		if (!modifiedVisitScheduleItem.getTrialId().equals(originalVisitScheduleItem.getTrial().getId())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_SCHEDULE_ITEM_TRIAL_CHANGED);
		}
		VisitScheduleItemOutVO original = visitScheduleItemDao.toVisitScheduleItemOutVO(originalVisitScheduleItem);
		visitScheduleItemDao.evict(originalVisitScheduleItem);
		VisitScheduleItem visitScheduleItem = visitScheduleItemDao.visitScheduleItemInVOToEntity(modifiedVisitScheduleItem);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalVisitScheduleItem, visitScheduleItem, now, user);
		visitScheduleItemDao.update(visitScheduleItem);
		notifyVisitScheduleItemReminder(visitScheduleItem, null, now);
		VisitScheduleItemOutVO result = visitScheduleItemDao.toVisitScheduleItemOutVO(visitScheduleItem);
		ServiceUtil.logSystemMessage(visitScheduleItem.getTrial(), result.getTrial(), now, user, SystemMessageCodes.VISIT_SCHEDULE_ITEM_UPDATED, result, original,
				this.getJournalEntryDao());
		return result;
	}

	@Override
	protected Collection<ECRFStatusEntryVO> handleValidatePendingEcrfs(AuthenticationVO auth, Long trialId, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao(), LockMode.PESSIMISTIC_WRITE);
		}
		if (probandListEntryId != null) {
			CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao(), LockMode.PESSIMISTIC_WRITE);
		}
		if (ecrfId != null) {
			ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao());
			Visit visit = null;
			if (visitId != null) {
				visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
			}
			checkEcrfVisit(ecrf, visit);
			checkEcrfRepeatIndex(ecrf, repeatIndex, false);
		} else {
			if (visitId != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.VISIT_ID_NOT_NULL);
			}
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ArrayList<ECRFStatusEntryVO> results = new ArrayList<ECRFStatusEntryVO>();
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Iterator<ECRFStatusEntry> statusEntryIt = ecrfStatusEntryDao
				.findByTrialListEntryEcrfVisitValidationStatus(trialId, probandListEntryId, ecrfId, visitId, repeatIndex, ECRFValidationStatus.PENDING, null).iterator();
		while (statusEntryIt.hasNext()) {
			ECRFStatusEntry statusEntry = statusEntryIt.next();
			// values are saved, cleared and forms deleted with the list entry locked: lock it and read the form again, it can be gone or changed by now
			Long statusEntryId = statusEntry.getId();
			CheckIDUtil.checkProbandListEntryId(statusEntry.getListEntry().getId(), this.getProbandListEntryDao(), LockMode.PESSIMISTIC_WRITE);
			ecrfStatusEntryDao.evict(statusEntry);
			statusEntry = ecrfStatusEntryDao.load(statusEntryId, LockMode.PESSIMISTIC_WRITE);
			if (statusEntry == null || !ECRFValidationStatus.PENDING.equals(statusEntry.getValidationStatus())) {
				continue;
			}
			ECRFStatusEntryVO original = ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry);
			// edit checks based on subject PII are discouraged:
			if (!original.getListEntry().getProband().getDecrypted()) {
				continue; // support cron jobs with different department users, so each will not raise/close even if there are edit checks for PII
			}
			boolean noMissingValues = false;
			if (hasEcrfStatusAction(statusEntry.getStatus(), org.phoenixctms.ctsms.enumeration.ECRFStatusAction.NO_MISSING_VALUES)) {
				try {
					checkMissingEcrfFieldValuesDeeply(statusEntry.getListEntry(), statusEntry.getEcrf(), statusEntry.getVisit(), statusEntry.getRepeatIndex());
					noMissingValues = true;
				} catch (ServiceException e) {
					statusEntry.setValidationTimestamp(now);
					statusEntry.setValidationStatus(ECRFValidationStatus.FAILED);
					statusEntry.setValidationResponseMsg(L10nUtil.getMessage(Locales.NOTIFICATION, MessageCodes.ECRF_VALIDATION_FAILED_RESPONSE,
							DefaultMessages.ECRF_VALIDATION_FAILED_RESPONSE,
							e.getMessage()));
				}
			} else {
				noMissingValues = true;
			}
			if (noMissingValues) {
				addValidationEcrfFieldStatusEntries(statusEntry, true, now, user);
			}
			ecrfStatusEntryDao.update(statusEntry);
			if (hasEcrfStatusAction(statusEntry.getStatus(), org.phoenixctms.ctsms.enumeration.ECRFStatusAction.NOTIFY_ECRF_STATUS)) {
				this.getNotificationDao().addNotification(statusEntry, now, null);
			}
			if (hasEcrfStatusAction(statusEntry.getStatus(), org.phoenixctms.ctsms.enumeration.ECRFStatusAction.ADD_MASSMAIL_RECIPIENT)) {
				ServiceUtil.addEcrfMassMailRecipients(statusEntry, now, user, this.getMassMailDao(), this.getProbandDao(), this.getTrialDao(),
						this.getMassMailRecipientDao(), this.getJournalEntryDao(), this.getECRFDao(), this.getVisitDao());
			}
			ECRFStatusEntryVO result = ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry);
			ServiceUtil.logSystemMessage(statusEntry.getListEntry().getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.ECRF_VALIDATED, result, original,
					journalEntryDao);
			ServiceUtil.logSystemMessage(statusEntry.getListEntry().getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.ECRF_VALIDATED, result, original,
					journalEntryDao);
			results.add(result);
		}
		return results;
	}

	/**
	 * Runs the input validation of a form again, in the states for review and input validation, without changing the status.
	 * It runs at once also for forms above the schedule validation limit: a pending validation would repeat the notifications
	 * and mass mail recipients of the status.
	 */
	@Override
	protected ECRFStatusEntryVO handleValidateEcrf(AuthenticationVO auth, Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex, Long ecrfStatusEntryId)
			throws Exception {
		// lock order as setEcrfStatusEntry: list entry, eCRF
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao(), LockMode.PESSIMISTIC_WRITE);
		ECRF ecrf = CheckIDUtil.checkEcrfId(ecrfId, this.getECRFDao(), LockMode.PESSIMISTIC_WRITE);
		checkEcrfRepeatIndex(ecrf, repeatIndex, true);
		Visit visit = null;
		if (visitId != null) {
			visit = CheckIDUtil.checkVisitId(visitId, this.getVisitDao());
		}
		if (!ecrf.getTrial().equals(listEntry.getTrial())) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUES_FOR_WRONG_TRIAL);
		}
		ServiceUtil.checkTrialLocked(ecrf.getTrial());
		ServiceUtil.checkProbandLocked(listEntry.getProband());
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		ECRFStatusEntry statusEntry = ecrfStatusEntryDao.findByListEntryEcrfVisit(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex);
		checkEcrfStatusEntryId(statusEntry, ecrfStatusEntryId, listEntry, ecrf, visit, repeatIndex);
		if (statusEntry == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FORM_NOT_FOUND, ecrf.getName(), CommonUtil.getEcrfRepeatNumber(repeatIndex));
		}
		if (!statusEntry.getStatus().isReview() && !statusEntry.getStatus().isValidated()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_VALIDATION_NOT_ALLOWED_FOR_ECRF_STATUS,
					L10nUtil.getEcrfStatusTypeName(Locales.USER, statusEntry.getStatus().getNameL10nKey()));
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ECRFStatusEntryVO original = ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry);
		addValidationEcrfFieldStatusEntries(statusEntry, true, now, user);
		ECRFStatusEntryVO result = ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry);
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.ECRF_VALIDATED, result, original,
				journalEntryDao);
		ServiceUtil.logSystemMessage(listEntry.getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.ECRF_VALIDATED, result, original,
				journalEntryDao);
		return result;
	}

	@Override
	protected SignatureVO handleVerifyEcrfSignature(AuthenticationVO auth,
			Long probandListEntryId, Long ecrfId, Long visitId, Long repeatIndex) throws Exception {
		ECRFStatusEntry statusEntry = checkEcrfStatusEntry(probandListEntryId, ecrfId, visitId, repeatIndex);
		Signature signature = this.getSignatureDao().findRecentSignature(SignatureModule.ECRF_SIGNATURE, statusEntry.getId());
		if (signature == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.NO_SIGNATURE);
		}
		return ServiceUtil.getVerifiedEcrfSignatureVO(signature, this.getSignatureDao(), this.getECRFFieldValueDao(), this.getECRFFieldStatusEntryDao());
	}

	@Override
	protected SignatureVO handleVerifyTrialSignature(AuthenticationVO auth,
			Long trialId) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		Signature signature = this.getSignatureDao().findRecentSignature(SignatureModule.TRIAL_SIGNATURE, trialId);
		if (signature == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.NO_SIGNATURE);
		}
		return getVerifiedTrialSignatureVO(signature);
	}

	private Long limitEcrfFieldValueIndex(long ecrfId, Long visitId, Long repeatIndex, String section, Long index, long listEntryId) throws Exception {
		if (index != null) {
			if (index < 0l) {
				return 0l;
			} else {
				Long maxIndex = this.getECRFFieldValueDao().getMaxIndex(listEntryId, ecrfId, visitId, repeatIndex, section);
				if (maxIndex != null) {
					if (index > maxIndex) {
						index = maxIndex;
					}
				} else {
					index = null;
				}
			}
		}
		return index;
	}

	private void logSystemMessage(Trial trial, TrialOutVO trialVO, Timestamp now, User user, RandomizationListInfoVO randomizationListInfo) throws Exception {
		this.getJournalEntryDao().addSystemMessage(trial, now, user, SystemMessageCodes.RANDOMIZATION_LIST_GENERATED,
				new Object[] { CommonUtil.trialOutVOToString(trialVO), Integer.toString(randomizationListInfo.getN()),
						Integer.toString(randomizationListInfo.getItems().size()) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(randomizationListInfo, null, !CommonUtil.getUseJournalEncryption(JournalModule.TRIAL_JOURNAL, null)) });
	}

	private void logSystemMessage(Trial trial, TrialOutVO trialVO, Timestamp now, User user, ShuffleInfoVO shuffleInfo, String systemMessageCode) throws Exception {
		this.getJournalEntryDao().addSystemMessage(trial, now, user, systemMessageCode,
				new Object[] { CommonUtil.trialOutVOToString(trialVO), shuffleInfo != null ? Integer.toString(shuffleInfo.getResultIds().size()) : null,
						shuffleInfo != null ? Integer.toString(shuffleInfo.getInputIds().size()) : null },
				new Object[] { CoreUtil.getSystemMessageCommentContent(shuffleInfo, null, !CommonUtil.getUseJournalEncryption(JournalModule.TRIAL_JOURNAL, null)) });
	}

	private void notifyEcrfFieldStatus(ECRFStatusEntry statusEntry, ECRFFieldStatusEntry lastStatus, ECRFFieldStatusEntry newStatus, ECRFFieldStatusQueue queue, Date now)
			throws Exception {
		if (newStatus != null
				&& (newStatus.getEcrfField().isNotify() || (statusEntry != null && statusEntry.getStatus().isReview()
						&& Settings.getEcrfFieldStatusQueueList(SettingCodes.NEW_ECRF_FIELD_STATUS_NOTIFICATION_QUEUES, Bundle.SETTINGS,
								DefaultSettings.NEW_ECRF_FIELD_STATUS_NOTIFICATION_QUEUES)
								.contains(
										queue)))) {
			if (lastStatus != null) {
				ServiceUtil.cancelNotifications(lastStatus.getNotifications(), this.getNotificationDao(),
						org.phoenixctms.ctsms.enumeration.NotificationType.NEW_ECRF_FIELD_STATUS);
			}
			Map messageParameters = CoreUtil.createEmptyTemplateModel();
			messageParameters.put(NotificationMessageTemplateParameters.INDEX_FIELD_LOG,
					ServiceUtil.getIndexFieldLog(newStatus.getListEntry().getId(), newStatus.getVisit() != null ? newStatus.getVisit().getId() : null, newStatus.getRepeatIndex(),
							newStatus.getEcrfField().getId(), newStatus.getIndex(), false, true, false, true, ECRFFieldStatusQueue.values(),
							this.getECRFFieldValueDao(),
							this.getECRFFieldStatusEntryDao()));
			this.getNotificationDao().addNotification(newStatus, now, messageParameters);
		}
	}

	private void notifyTimelineEventReminder(TimelineEvent timelineEvent, Date now) throws Exception {
		ReminderEntityAdapter reminderItem = ReminderEntityAdapter.getInstance(timelineEvent);
		Date reminderStart = reminderItem.getReminderStart(now, false, null, null);
		if (timelineEvent.isNotify() && now.compareTo(reminderStart) >= 0 && !reminderItem.isRecurrenceDismissed(reminderStart)
				&& !timelineEvent.getTrial().getStatus().isIgnoreTimelineEvents()) {
			this.getNotificationDao().addNotification(timelineEvent, now, null);
		} else {
			ServiceUtil
					.cancelNotifications(timelineEvent.getNotifications(), this.getNotificationDao(), org.phoenixctms.ctsms.enumeration.NotificationType.TIMELINE_EVENT_REMINDER);
		}
	}

	private void notifyVisitScheduleItemReminder(ProbandListEntry listEntry, ProbandListEntryTag listEntryTag,
			Timestamp now) throws Exception {
		Iterator<VisitScheduleItem> it = listEntryTag.getStartDates().iterator();
		while (it.hasNext()) {
			notifyVisitScheduleItemReminder(it.next(), listEntry, now);
		}
		it = listEntryTag.getStopDates().iterator();
		while (it.hasNext()) {
			notifyVisitScheduleItemReminder(it.next(), listEntry, now);
		}
	}

	private void notifyVisitScheduleItemReminder(VisitScheduleItem visitScheduleItem, ProbandListEntry listEntry, Date now) throws Exception {
		Collection<Notification> oldNotifications;
		if (listEntry != null) {
			oldNotifications = this.getNotificationDao().getNotifications(visitScheduleItem, listEntry.getProband());
		} else {
			oldNotifications = visitScheduleItem.getNotifications();
		}
		ServiceUtil.cancelNotifications(oldNotifications, this.getNotificationDao(),
				org.phoenixctms.ctsms.enumeration.NotificationType.VISIT_SCHEDULE_ITEM_REMINDER);
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		Iterator<Map.Entry> visitScheduleItemScheduleIt = visitScheduleItemDao
				.findVisitScheduleItemSchedule(now, visitScheduleItem.getId(), listEntry != null ? listEntry.getProband().getId() : null, null, null, null, true, false,
						Settings.getVariablePeriod(SettingCodes.NOTIFICATION_VISIT_SCHEDULE_ITEM_REMINDER_PERIOD, Settings.Bundle.SETTINGS,
								DefaultSettings.NOTIFICATION_VISIT_SCHEDULE_ITEM_REMINDER_PERIOD),
						Settings.getLongNullable(SettingCodes.NOTIFICATION_VISIT_SCHEDULE_ITEM_REMINDER_PERIOD_DAYS, Settings.Bundle.SETTINGS,
								DefaultSettings.NOTIFICATION_VISIT_SCHEDULE_ITEM_REMINDER_PERIOD_DAYS),
						false)
				.entrySet().iterator();
		while (visitScheduleItemScheduleIt.hasNext()) {
			Entry visitScheduleItemSchedule = visitScheduleItemScheduleIt.next();
			Long probandId = (Long) visitScheduleItemSchedule.getKey();
			Proband proband = probandId != null ? this.getProbandDao().load(probandId) : null;
			//XXXX
			Iterator<VisitScheduleItem> visitScheduleItemsIt = ((List<VisitScheduleItem>) visitScheduleItemSchedule.getValue()).iterator();
			while (visitScheduleItemsIt.hasNext()) {
				this.getNotificationDao().addNotification(visitScheduleItemsIt.next(), proband, now, null);
			}
		}
	}

	private ProbandListEntryOutVO removeProbandListEntry(ProbandListEntry probandListEntry, Timestamp now, User user, boolean deleteCascade) throws Exception {
		Trial trial = probandListEntry.getTrial();
		// lock the trial, then the list entry, like the value saves, so the cascade cannot race with them (deleteProbandListEntries holds the trial already):
		this.getTrialDao().lock(trial, LockMode.PESSIMISTIC_WRITE);
		this.getProbandListEntryDao().refresh(probandListEntry, LockMode.PESSIMISTIC_WRITE);
		ServiceUtil.checkTrialLocked(trial);
		Proband proband = probandListEntry.getProband();
		ServiceUtil.checkProbandLocked(proband);
		if (ServiceUtil.isRandomizationLocked(probandListEntry)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_RANDOMIZED_DELETE);
		}
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntryOutVO result = probandListEntryDao.toProbandListEntryOutVO(probandListEntry);
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		ProbandGroup group = probandListEntry.getGroup();
		ServiceUtil.removeFromInverseCollection(trial.getProbandListEntries(), probandListEntry);
		if (group != null) {
			ServiceUtil.removeFromInverseCollection(group.getProbandListEntries(), probandListEntry);
		}
		ServiceUtil.removeFromInverseCollection(proband.getTrialParticipations(), probandListEntry);
		ServiceUtil.removeProbandListEntry(probandListEntry, deleteCascade, now, user, true, true, this.getProbandListStatusEntryDao(), this.getProbandListEntryTagValueDao(),
				this.getECRFFieldValueDao(), this.getECRFFieldStatusEntryDao(), this.getSignatureDao(), this.getECRFStatusEntryDao(), this.getInputFieldValueDao(),
				journalEntryDao,
				probandListEntryDao,
				this.getNotificationDao(), this.getNotificationRecipientDao());
		ServiceUtil.logSystemMessage(proband, result.getTrial(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_DELETED, result, null, journalEntryDao);
		ServiceUtil.logSystemMessage(trial, result.getProband(), now, user, SystemMessageCodes.PROBAND_LIST_ENTRY_DELETED, result, null, journalEntryDao);
		return result;
	}

	private Object[] setEcrfFieldValues(Set<ECRFFieldValueInVO> ecrfFieldValuesIn, Long ecrfStatusEntryId, boolean loadPageResult, boolean force) throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		ECRFFieldValuesOutVO result = new ECRFFieldValuesOutVO();
		ServiceException firstException = null;
		HashMap<Long, HashMap<Long, String>> errorMessagesMap = new HashMap<Long, HashMap<Long, String>>();
		LinkedHashMap<String, LinkedHashSet<Long>> sectionIndexMap = new LinkedHashMap<String, LinkedHashSet<Long>>();
		ProbandListEntry listEntry = null;
		ECRFStatusEntry statusEntry = null;
		ECRFStatusEntryVO statusEntryVO = null;
		ProbandListEntryOutVO listEntryVO = null;
		ECRF ecrf = null;
		Visit visit = null;
		Long repeatIndex = null;
		ArrayList<ECRFFieldValueOutVO> ecrfFieldValues = null;
		ArrayList<ECRFFieldValueJsonVO> jsEcrfFieldValues = null;
		if (ecrfFieldValuesIn != null && ecrfFieldValuesIn.size() > 0) {
			ECRFFieldValueInVO ecrfFieldValueIn;
			ECRFField ecrfField = null;
			if (!loadPageResult) {
				ecrfFieldValues = new ArrayList<ECRFFieldValueOutVO>(ecrfFieldValuesIn.size());
			}
			Iterator<ECRFFieldValueInVO> ecrfFieldValuesInIt = ecrfFieldValuesIn.iterator();
			while (ecrfFieldValuesInIt.hasNext()) {
				ecrfFieldValueIn = ecrfFieldValuesInIt.next();
				ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldValueIn.getEcrfFieldId(), this.getECRFFieldDao());
				if (ecrf == null) {
					ecrf = ecrfField.getEcrf();
					if (ecrf.isEnableBrowserFieldCalculation() && Settings.getBoolean(SettingCodes.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION, Bundle.SETTINGS,
							DefaultSettings.ECRF_FIELD_VALUES_ENABLE_BROWSER_FIELD_CALCULATION)) {
						jsEcrfFieldValues = new ArrayList<ECRFFieldValueJsonVO>(ecrfFieldValuesIn.size());
					}
					ServiceUtil.checkTrialLocked(ecrf.getTrial());
					if (!ecrf.getTrial().isEcrfValueInputEnabled()) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_NOT_ENABLED_FOR_TRIAL,
								ecrf.getTrial().getName());
					}
					if (ecrf.isDisabled()) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_ECRF, ecrf.getName());
					}
					// check dataentry locked...
				} else if (!ecrf.equals(ecrfField.getEcrf())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUES_FOR_DIFFERENT_ECRFS);
				}
				if (ecrfFieldValueIn.getVisitId() != null) {
					visit = CheckIDUtil.checkVisitId(ecrfFieldValueIn.getVisitId(), this.getVisitDao());
				}
				if (listEntry == null) {
					listEntry = CheckIDUtil.checkProbandListEntryId(ecrfFieldValueIn.getListEntryId(), this.getProbandListEntryDao(), LockMode.PESSIMISTIC_WRITE);
					if (!ecrf.getTrial().equals(listEntry.getTrial())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUES_FOR_WRONG_TRIAL);
					}
					ServiceUtil.checkProbandLocked(listEntry.getProband());
					// all values are those of one entry of the eCRF:
					repeatIndex = ecrfFieldValueIn.getRepeatIndex();
					statusEntry = this.getECRFStatusEntryDao().findByListEntryEcrfVisit(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex);
					checkEcrfStatusEntryId(statusEntry, ecrfStatusEntryId, listEntry, ecrf, visit, repeatIndex);
					if (statusEntry == null) {
						ECRFStatusType statusType = this.getECRFStatusTypeDao().findInitialStates().iterator().next();
						this.getECRFDao().lock(ecrf, LockMode.PESSIMISTIC_WRITE);
						Object[] resultItems = addEcrfStatusEntry(listEntry, ecrf, visit, repeatIndex, statusType, null, now, user);
						statusEntry = (ECRFStatusEntry) resultItems[0];
						statusEntryVO = (ECRFStatusEntryVO) resultItems[1];
					} else {
						statusEntryVO = this.getECRFStatusEntryDao().toECRFStatusEntryVO(statusEntry);
					}
					result.setEcrfStatusEntryId(statusEntry.getId());
					// then the input fields of all values, by id, after the eCRF like the eCRF changes; saves for other list entries need no other lock:
					HashMap<Long, ECRFField> lockEcrfFields = new HashMap<Long, ECRFField>();
					Iterator<ECRFFieldValueInVO> lockIt = ecrfFieldValuesIn.iterator();
					while (lockIt.hasNext()) {
						ECRFFieldValueInVO lockEcrfFieldValueIn = lockIt.next();
						ECRFField lockEcrfField = lockEcrfFieldValueIn.getEcrfFieldId() != null ? this.getECRFFieldDao().load(lockEcrfFieldValueIn.getEcrfFieldId()) : null;
						if (lockEcrfField != null) {
							lockEcrfFields.put(lockEcrfField.getId(), lockEcrfField);
							if (lockEcrfField.isSeries()) {
								// the missing values of its series section are saved with preset values below, so lock their input fields too:
								Iterator<ECRFField> sectionEcrfFieldsIt = ecrf.getEcrfFields().iterator();
								while (sectionEcrfFieldsIt.hasNext()) {
									ECRFField sectionEcrfField = sectionEcrfFieldsIt.next();
									if (sectionEcrfField.isSeries() && (lockEcrfField.getSection() == null ? sectionEcrfField.getSection() == null
											: lockEcrfField.getSection().equals(sectionEcrfField.getSection()))) {
										lockEcrfFields.put(sectionEcrfField.getId(), sectionEcrfField);
									}
								}
							}
						}
					}
					lockEcrfFieldInputFields(lockEcrfFields.values());
					listEntryVO = statusEntryVO.getListEntry();
					if (listEntryVO.getLastStatus() != null && !listEntryVO.getLastStatus().getStatus().getEcrfValueInputEnabled()) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INPUT_DISABLED_FOR_PROBAND_LIST_STATUS,
								listEntryVO.getLastStatus().getStatus().getName());
					}
				} else if (!listEntry.getId().equals(ecrfFieldValueIn.getListEntryId())) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUES_FOR_DIFFERENT_PROBAND_LIST_ENTRIES);
				}
				if (visit != null) {
					if (!visit.equals(statusEntry.getVisit())) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INVALID_VISIT);
					}
				} else {
					if (statusEntry.getVisit() != null) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INVALID_VISIT);
					}
				}
				if (ecrfFieldValueIn.getRepeatIndex() != null ? !ecrfFieldValueIn.getRepeatIndex().equals(statusEntry.getRepeatIndex()) : statusEntry.getRepeatIndex() != null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.ECRF_FIELD_VALUE_INVALID_REPEAT_INDEX);
				}
				try {
					addUpdateEcrfFieldValue(ecrfFieldValueIn, statusEntry, listEntryVO, ecrfField, now, user, force,
							Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_VALUE_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_VALUE_TRIAL),
							Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_VALUE_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_VALUE_PROBAND), sectionIndexMap,
							ecrfFieldValues, jsEcrfFieldValues);
				} catch (ServiceException e) {
					if (firstException == null) {
						firstException = e;
					}
					if (errorMessagesMap.containsKey(ecrfField.getId())) {
						errorMessagesMap.get(ecrfField.getId()).put(ecrfFieldValueIn.getIndex(), e.getMessage());
					} else {
						HashMap<Long, String> indexErrorMap = new HashMap<Long, String>();
						indexErrorMap.put(ecrfFieldValueIn.getIndex(), e.getMessage());
						errorMessagesMap.put(ecrfField.getId(), indexErrorMap);
					}
				}
			}
			Iterator<Entry<String, LinkedHashSet<Long>>> sectionIndexMapIt = sectionIndexMap.entrySet().iterator();
			while (sectionIndexMapIt.hasNext()) {
				Entry<String, LinkedHashSet<Long>> sectionIndexes = sectionIndexMapIt.next();
				String section = sectionIndexes.getKey();
				Iterator<Long> indexesIt = sectionIndexes.getValue().iterator();
				while (indexesIt.hasNext()) {
					Long index = indexesIt.next();
					Iterator<ECRFFieldValueInVO> missingSeriesInIt = ServiceUtil
							.createPresetEcrfFieldInValues(listEntry.getId(), ecrf.getId(), visit != null ? visit.getId() : null, repeatIndex, section, index,
									this.getECRFFieldDao(),
									this.getECRFFieldValueDao(), this.getInputFieldSelectionSetValueDao())
							.iterator();
					while (missingSeriesInIt.hasNext()) {
						ecrfFieldValueIn = missingSeriesInIt.next();
						if (!(errorMessagesMap.containsKey(ecrfFieldValueIn.getEcrfFieldId())
								&& errorMessagesMap.get(ecrfFieldValueIn.getEcrfFieldId()).containsKey(ecrfFieldValueIn.getIndex()))) {
							// if there were processing errors for a indexfield, there was field input given. we do not try to insert default values instead (which can cause
							// another error and replace the original exception).
							ecrfField = CheckIDUtil.checkEcrfFieldId(ecrfFieldValueIn.getEcrfFieldId(), this.getECRFFieldDao());
							try {
								addUpdateEcrfFieldValue(ecrfFieldValueIn, statusEntry, listEntryVO, ecrfField, now, user, force,
										Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_VALUE_TRIAL, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_VALUE_TRIAL),
										Settings.getBoolean(SettingCodes.LOG_ECRF_FIELD_VALUE_PROBAND, Bundle.SETTINGS, DefaultSettings.LOG_ECRF_FIELD_VALUE_PROBAND), null,
										ecrfFieldValues, jsEcrfFieldValues);
							} catch (ServiceException e) {
								if (firstException == null) {
									firstException = e;
								}
								if (errorMessagesMap.containsKey(ecrfField.getId())) {
									errorMessagesMap.get(ecrfField.getId()).put(ecrfFieldValueIn.getIndex(), e.getMessage());
								} else {
									HashMap<Long, String> indexErrorMap = new HashMap<Long, String>();
									indexErrorMap.put(ecrfFieldValueIn.getIndex(), e.getMessage());
									errorMessagesMap.put(ecrfField.getId(), indexErrorMap);
								}
							}
						}
					}
				}
			}
			if (firstException != null) {
				firstException.setData(errorMessagesMap);
				throw firstException;
			}
		}
		if (ecrfFieldValues != null) {
			Collections.sort(ecrfFieldValues, new EcrfFieldValueOutVOComparator());
			result.setPageValues(ecrfFieldValues);
		}
		if (jsEcrfFieldValues != null) {
			result.setJsValues(jsEcrfFieldValues);
		}
		return new Object[] { result, listEntryVO, this.getECRFDao().toECRFOutVO(ecrf), this.getVisitDao().toVisitOutVO(visit), repeatIndex };
	}

	private ECRFStatusEntryVO updateEcrfStatusEntry(ECRFStatusEntry originalStatusEntry, ECRFStatusType statusType,
			Long version,
			Long probandListStatusTypeId, Timestamp now, User user) throws Exception {
		ECRFStatusEntryDao ecrfStatusEntryDao = this.getECRFStatusEntryDao();
		ECRFStatusEntryVO result;
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		checkUpdateEcrfStatusEntry(originalStatusEntry, statusType, version, user);
		ECRFStatusType originalEcrfStatusType = originalStatusEntry.getStatus();
		ECRFStatusEntryVO original = ecrfStatusEntryDao.toECRFStatusEntryVO(originalStatusEntry);
		ProbandListEntry listEntry = originalStatusEntry.getListEntry();
		this.getECRFStatusTypeDao().evict(originalEcrfStatusType);
		ecrfStatusEntryDao.evict(originalStatusEntry);
		ECRFStatusEntry statusEntry = ecrfStatusEntryDao.load(originalStatusEntry.getId());
		statusEntry.setStatus(statusType);
		CoreUtil.modifyVersion(statusEntry, version.longValue(), now, user);
		ecrfStatusEntryDao.update(statusEntry);
		execEcrfStatusActions(statusEntry, probandListStatusTypeId, now, user);
		result = ecrfStatusEntryDao.toECRFStatusEntryVO(statusEntry);
		ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.ECRF_STATUS_ENTRY_UPDATED, result, original,
				journalEntryDao);
		ServiceUtil.logSystemMessage(listEntry.getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.ECRF_STATUS_ENTRY_UPDATED, result, original,
				journalEntryDao);
		return result;
	}

	@Override
	protected Collection<ProbandOutVO> handleGetInquiryProbandList(AuthenticationVO auth, Long trialId, Boolean active, Boolean activeSignup, PSFVO psf) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		ProbandDao probandDao = this.getProbandDao();
		Collection probands = probandDao.findByInquiryValuesTrial(null, trialId, active, activeSignup, psf);
		probandDao.toProbandOutVOCollection(probands);
		return probands;
	}

	@Override
	protected RandomizationListCodeOutVO handleGetRandomizationListCode(AuthenticationVO auth, Long probandListEntryId, boolean breakCode, String reasonForBreak) throws Exception {
		ProbandListEntry listEntry = CheckIDUtil.checkProbandListEntryId(probandListEntryId, this.getProbandListEntryDao());
		RandomizationListCodeDao randomizationListCodeDao = this.getRandomizationListCodeDao();
		Randomization randomization = Randomization.getInstance(listEntry.getTrial().getRandomization(), this.getTrialDao(), this.getProbandGroupDao(),
				this.getProbandListEntryDao(),
				this.getStratificationRandomizationListDao(), this.getProbandListEntryTagDao(), this.getInputFieldSelectionSetValueDao(),
				this.getProbandListEntryTagValueDao(), randomizationListCodeDao);
		RandomizationListCode randomizationListCode = randomization.getRandomizationListCode(listEntry);
		RandomizationListCodeOutVO result;
		if (breakCode) {
			ServiceUtil.checkTeamMemberUnblind(listEntry.getTrial(), CoreUtil.getUser());
			if (CommonUtil.isEmptyString(reasonForBreak)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.REASON_FOR_BREAK_REQUIRED);
			}
			Timestamp now = new Timestamp(System.currentTimeMillis());
			User user = CoreUtil.getUser();
			randomizationListCode.setBreakUser(user);
			randomizationListCode.setReasonForBreak(reasonForBreak);
			randomizationListCode.setBreakTimestamp(now);
			randomizationListCode.setBroken(true);
			CoreUtil.modifyVersion(randomizationListCode, randomizationListCode.getVersion(), now, user);
			randomizationListCodeDao.update(randomizationListCode);
			RandomizationListCodeOutVO resultLog = randomizationListCodeDao.toRandomizationListCodeOutVO(randomizationListCode);
			if (Settings.getBoolean(SettingCodes.OBFUSCATE_BROKEN_RANDOMIZATION_CODES, Bundle.SETTINGS, DefaultSettings.OBFUSCATE_BROKEN_RANDOMIZATION_CODES)) {
				Randomization.obfuscateRandomizationListCodeValues(resultLog);
				CoreUtil.getUserContext().voMapClear();
				result = randomizationListCodeDao.toRandomizationListCodeOutVO(randomizationListCode);
			} else {
				result = resultLog;
			}
			ServiceUtil.logSystemMessage(listEntry.getTrial(), result.getListEntry().getProband(), now, user, SystemMessageCodes.RANDOMIZATION_CODE_BREAK, resultLog, null,
					this.getJournalEntryDao());
			ServiceUtil.logSystemMessage(listEntry.getProband(), result.getListEntry().getTrial(), now, user, SystemMessageCodes.RANDOMIZATION_CODE_BREAK, resultLog, null,
					this.getJournalEntryDao());
		} else {
			result = randomizationListCodeDao.toRandomizationListCodeOutVO(randomizationListCode);
			Randomization.obfuscateRandomizationListCodeValues(result);
			hideRandomizationList(result, randomizationListCode, CoreUtil.getUser());
		}
		return result;
	}

	@Override
	protected Collection<RandomizationListCodeOutVO> handleGetRandomizationListCodeList(AuthenticationVO auth, Long trialId, PSFVO psf) throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		RandomizationListCodeDao randomizationListCodeDao = this.getRandomizationListCodeDao();
		Collection codes = randomizationListCodeDao.findByTrialBroken(trialId, null, psf);
		User user = CoreUtil.getUser();
		ArrayList<RandomizationListCodeOutVO> result = new ArrayList<RandomizationListCodeOutVO>(codes.size());
		Iterator<RandomizationListCode> codesIt = codes.iterator();
		while (codesIt.hasNext()) {
			RandomizationListCode code = codesIt.next();
			RandomizationListCodeOutVO codeVO = randomizationListCodeDao.toRandomizationListCodeOutVO(code);
			Randomization.obfuscateRandomizationListCodeValues(codeVO);
			hideRandomizationList(codeVO, code, user);
			result.add(codeVO);
		}
		return result;
	}

	/**
	 * The code comes with its randomization list, whose text shows the codes in the order they are assigned: only for users
	 * who may see the list.
	 */
	private static void hideRandomizationList(RandomizationListCodeOutVO codeVO, RandomizationListCode code, User user) {
		Trial trial = code.getTrial() != null ? code.getTrial() : (code.getRandomizationList() != null ? code.getRandomizationList().getTrial() : null);
		if (!ServiceUtil.isTeamMemberUnblind(trial, user)) {
			if (codeVO.getTrialRandomizationList() != null) {
				codeVO.getTrialRandomizationList().setRandomizationList(null);
			}
			if (codeVO.getStratificationRandomizationList() != null) {
				codeVO.getStratificationRandomizationList().setRandomizationList(null);
			}
		}
	}

	@Override
	protected RandomizationListCodeOutVO handleGetRandomizationListCodeById(AuthenticationVO auth, Long randomizationListCodeId) throws Exception {
		RandomizationListCodeDao randomizationListCodeDao = this.getRandomizationListCodeDao();
		RandomizationListCode code = CheckIDUtil.checkRandomizationListCodeId(randomizationListCodeId, randomizationListCodeDao);
		RandomizationListCodeOutVO result = randomizationListCodeDao.toRandomizationListCodeOutVO(code);
		Randomization.obfuscateRandomizationListCodeValues(result);
		hideRandomizationList(result, code, CoreUtil.getUser());
		return result;
	}

	@Override
	protected Collection<VisitScheduleAppointmentVO> handleGetVisitScheduleAppointmentList(AuthenticationVO auth, Long visitScheduleItemId, Long probandId, PSFVO psf)
			throws Exception {
		VisitScheduleItemDao visitScheduleItemDao = this.getVisitScheduleItemDao();
		CheckIDUtil.checkVisitScheduleItemId(visitScheduleItemId, visitScheduleItemDao);
		ProbandDao probandDao = this.getProbandDao();
		if (probandId != null) {
			CheckIDUtil.checkProbandId(probandId, probandDao);
		}
		ArrayList<VisitScheduleAppointmentVO> result = new ArrayList<VisitScheduleAppointmentVO>();
		Iterator<Object[]> it = visitScheduleItemDao.findExpandedDateMode(visitScheduleItemId, probandId, psf).iterator();
		while (it.hasNext()) {
			Object[] visitScheduleItemProband = it.next();
			VisitScheduleAppointmentVO visitScheduleItemProbandVO = visitScheduleItemDao.toVisitScheduleAppointmentVO((VisitScheduleItem) visitScheduleItemProband[0]);
			visitScheduleItemProbandVO.setProband(probandDao.toProbandOutVO((Proband) visitScheduleItemProband[1]));
			result.add(visitScheduleItemProbandVO);
		}
		return result;
	}

	@Override
	protected Collection<InventoryBookingOutVO> handleGetTrialInventoryBookingInterval(
			AuthenticationVO auth, Long trialId, Long trialDepartmentId, Date from, Date to, Boolean isRelevantForCourseAppointments, boolean sort)
			throws Exception {
		if (trialId != null) {
			CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		}
		if (trialDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(trialDepartmentId, this.getDepartmentDao());
		}
		InventoryBookingDao inventoryBookingDao = this.getInventoryBookingDao();
		Collection inventoryBookings = inventoryBookingDao.findByTrialDepartmentInterval(
				trialId, trialDepartmentId, CommonUtil.dateToTimestamp(from), CommonUtil.dateToTimestamp(to),
				isRelevantForCourseAppointments);
		inventoryBookingDao.toInventoryBookingOutVOCollection(inventoryBookings);
		if (sort) {
			inventoryBookings = new ArrayList(inventoryBookings);
			Collections.sort((ArrayList) inventoryBookings, new InventoryBookingIntervalComparator(false));
		}
		return inventoryBookings;
	}

	@Override
	protected ProbandListEntryOutVO handleFindProbandListEntry(AuthenticationVO auth, String beacon) throws Exception {
		CommonUtil.parseUUID(beacon);
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry probandListEntry = probandListEntryDao.searchUniqueBeacon(beacon);
		if (probandListEntry == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_BEACON_NOT_FOUND, beacon);
		}
		ProbandListEntryOutVO result = probandListEntryDao.toProbandListEntryOutVO(probandListEntry);
		return result;
	}

	@Override
	protected void handleResetProbandListEntryBeacon(AuthenticationVO auth, String beacon) throws Exception {
		CommonUtil.parseUUID(beacon);
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		ProbandListEntry listEntry = probandListEntryDao.searchUniqueBeacon(beacon);
		if (listEntry == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.PROBAND_LIST_ENTRY_BEACON_NOT_FOUND, beacon);
		}
		probandListEntryDao.refresh(listEntry, LockMode.PESSIMISTIC_WRITE);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		listEntry.setBeacon(CommonUtil.generateUUID());
		CoreUtil.modifyVersion(listEntry, listEntry.getVersion(), listEntry.getModifiedTimestamp(), listEntry.getModifiedUser());
		probandListEntryDao.update(listEntry);
		try {
			ServiceUtil.addProbandListStatusEntry(listEntry, null, ProbandListStatusReasonCodes.LIST_ENTRY_BEACON_RESET,
					new Object[] {}, now, null, now, CoreUtil.getUser(),
					this.getProbandDao(),
					this.getProbandListEntryDao(),
					this.getProbandListStatusEntryDao(),
					this.getProbandListStatusTypeDao(),
					this.getTrialDao(),
					this.getVisitScheduleItemDao(),
					this.getMassMailDao(),
					this.getMassMailRecipientDao(),
					this.getJournalEntryDao());
		} catch (ServiceException e) {
			// already end state
		}
	}

	/**
	 * One cell per proband, eCRF and visit that is expected for the proband's group. Repeatable eCRFs: the status of the first
	 * form not done yet, else of the last one, and the number of forms.
	 */
	@Override
	protected Collection<ECRFMatrixCellVO> handleGetEcrfMatrix(AuthenticationVO auth, Long trialId, Long probandDepartmentId) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		if (probandDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(probandDepartmentId, this.getDepartmentDao());
		}
		HashMap<String, List<Object[]>> statusRows = new HashMap<String, List<Object[]>>();
		Iterator<Object[]> statusIt = ServiceUtil.unwrapDao(this.getECRFStatusEntryDao(), ECRFStatusEntryDaoImpl.class).findTrialProgressStatusRows(trialId, probandDepartmentId)
				.iterator();
		while (statusIt.hasNext()) {
			Object[] row = statusIt.next();
			String key = toLongValue(row[0]) + ":" + toLongValue(row[3]) + ":" + toLong(row[4]);
			List<Object[]> forms = statusRows.get(key);
			if (forms == null) {
				forms = new ArrayList<Object[]>();
				statusRows.put(key, forms);
			}
			forms.add(row);
		}
		ArrayList<ECRF> ecrfs = new ArrayList<ECRF>();
		HashMap<Long, List<Visit>> ecrfVisits = new HashMap<Long, List<Visit>>();
		Iterator ecrfIt = this.getECRFDao().findByTrialGroupVisitActiveSorted(trialId, null, null, true, true, null).iterator();
		while (ecrfIt.hasNext()) {
			ECRF ecrf = (ECRF) ecrfIt.next();
			ecrfs.add(ecrf);
			ArrayList<Visit> visits = new ArrayList<Visit>(ecrf.getVisits());
			if (visits.isEmpty()) {
				visits.add(null);
			} else {
				Collections.sort(visits, new EntityIDComparator<Visit>(false));
			}
			ecrfVisits.put(ecrf.getId(), visits);
		}
		ArrayList<ECRFMatrixCellVO> result = new ArrayList<ECRFMatrixCellVO>();
		Iterator<Object[]> listEntryIt = ServiceUtil.unwrapDao(this.getProbandListEntryDao(), ProbandListEntryDaoImpl.class).findTrialRows(trialId, probandDepartmentId).iterator();
		while (listEntryIt.hasNext()) {
			Object[] listEntry = listEntryIt.next();
			Iterator<ECRF> it = ecrfs.iterator();
			while (it.hasNext()) {
				ECRF ecrf = it.next();
				if (!ecrfAppliesToListEntryGroup(ecrf, toLong(listEntry[3]))) {
					continue;
				}
				Iterator<Visit> visitIt = ecrfVisits.get(ecrf.getId()).iterator();
				while (visitIt.hasNext()) {
					Visit visit = visitIt.next();
					ECRFMatrixCellVO cell = new ECRFMatrixCellVO();
					cell.setListEntryId(toLongValue(listEntry[0]));
					cell.setPosition(toLongValue(listEntry[1]));
					cell.setProbandId(toLongValue(listEntry[2]));
					cell.setEcrfId(ecrf.getId());
					cell.setEcrfName(ecrf.getName());
					cell.setVisitId(visit != null ? visit.getId() : null);
					cell.setVisitToken(visit != null ? visit.getToken() : null);
					cell.setFormCount(0l);
					List<Object[]> forms = statusRows.get(toLongValue(listEntry[0]) + ":" + ecrf.getId() + ":" + cell.getVisitId());
					if (forms != null) {
						cell.setFormCount(forms.size());
						Object[] shown = null;
						Iterator<Object[]> formIt = forms.iterator();
						while (formIt.hasNext()) {
							Object[] form = formIt.next();
							if (shown == null || isMatrixFormShownInstead(form, shown)) {
								shown = form;
							}
						}
						cell.setStatusId(toLong(shown[5]));
					}
					result.add(cell);
				}
			}
		}
		return result;
	}

	/**
	 * Per queue and week (its Monday), without gaps until the current week: issues opened, issues resolved and issues open at the end of
	 * the week. An issue is open while the last status of the field (form, visit, index) is not a resolved one. Status entries without an
	 * issue (annotations, successful validations) do not count.
	 */
	@Override
	protected Collection<ECRFFieldStatusTrendVO> handleGetEcrfFieldStatusTrend(AuthenticationVO auth, Long trialId, Long probandDepartmentId) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		if (probandDepartmentId != null) {
			CheckIDUtil.checkDepartmentId(probandDepartmentId, this.getDepartmentDao());
		}
		HashSet<String> open = new HashSet<String>();
		TreeMap<ECRFFieldStatusQueue, TreeMap<Date, long[]>> changes = new TreeMap<ECRFFieldStatusQueue, TreeMap<Date, long[]>>();
		Iterator<Object[]> it = ServiceUtil.unwrapDao(this.getECRFFieldStatusEntryDao(), ECRFFieldStatusEntryDaoImpl.class).findTrialTrendRows(trialId, probandDepartmentId)
				.iterator();
		while (it.hasNext()) {
			Object[] row = it.next();
			ECRFFieldStatusQueue queue = (ECRFFieldStatusQueue) row[5];
			boolean resolved = Boolean.TRUE.equals(row[6]);
			String key = row[0] + ":" + row[1] + ":" + row[2] + ":" + row[3] + ":" + row[4] + ":" + queue;
			if (resolved ? !open.remove(key) : !open.add(key)) {
				continue; // neither opened nor resolved
			}
			TreeMap<Date, long[]> weeks = changes.get(queue);
			if (weeks == null) {
				weeks = new TreeMap<Date, long[]>();
				changes.put(queue, weeks);
			}
			Date week = getMonday((Date) row[7]);
			long[] counts = weeks.get(week);
			if (counts == null) {
				counts = new long[2];
				weeks.put(week, counts);
			}
			counts[resolved ? 1 : 0]++;
		}
		Date currentWeek = getMonday(new Date());
		ArrayList<ECRFFieldStatusTrendVO> result = new ArrayList<ECRFFieldStatusTrendVO>();
		Iterator<Entry<ECRFFieldStatusQueue, TreeMap<Date, long[]>>> queueIt = changes.entrySet().iterator();
		while (queueIt.hasNext()) {
			Entry<ECRFFieldStatusQueue, TreeMap<Date, long[]>> queueWeeks = queueIt.next();
			GregorianCalendar week = new GregorianCalendar();
			week.setTime(queueWeeks.getValue().firstKey());
			long openCount = 0l;
			while (!week.getTime().after(currentWeek)) {
				long[] counts = queueWeeks.getValue().get(week.getTime());
				ECRFFieldStatusTrendVO trend = new ECRFFieldStatusTrendVO();
				trend.setQueue(queueWeeks.getKey());
				trend.setWeek(week.getTime());
				trend.setOpened(counts != null ? counts[0] : 0l);
				trend.setResolved(counts != null ? counts[1] : 0l);
				openCount += trend.getOpened() - trend.getResolved();
				trend.setOpen(openCount);
				result.add(trend);
				week.add(Calendar.DAY_OF_MONTH, 7);
			}
		}
		return result;
	}

	// the first form that is not done (lowest repeat index), else the last one modified
	private static boolean isMatrixFormShownInstead(Object[] form, Object[] shown) {
		boolean formDone = Boolean.TRUE.equals(form[6]);
		boolean shownDone = Boolean.TRUE.equals(shown[6]);
		if (formDone != shownDone) {
			return !formDone;
		} else if (!formDone) {
			return form[8] != null && shown[8] != null && toLongValue(form[8]) < toLongValue(shown[8]);
		}
		return ((Date) form[7]).after((Date) shown[7]);
	}

	private static Date getMonday(Date date) {
		GregorianCalendar monday = new GregorianCalendar();
		monday.setTime(DateCalc.getStartOfDay(date));
		monday.add(Calendar.DAY_OF_MONTH, -((monday.get(Calendar.DAY_OF_WEEK) + 5) % 7));
		return monday.getTime();
	}

	@Override
	protected Collection<ProbandListEntryTagSelectionVO> handleGetProbandListEntryTagSelections(AuthenticationVO auth, Long trialId) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		ProbandListEntryTagDao probandListEntryTagDao = this.getProbandListEntryTagDao();
		InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		HashMap<Long, String> tagNames = new HashMap<Long, String>();
		HashMap<Long, String> valueNames = new HashMap<Long, String>();
		ArrayList<ProbandListEntryTagSelectionVO> result = new ArrayList<ProbandListEntryTagSelectionVO>();
		Iterator<Object[]> it = ServiceUtil.unwrapDao(this.getProbandListEntryTagValueDao(), ProbandListEntryTagValueDaoImpl.class).findTrialSelectionRows(trialId).iterator();
		while (it.hasNext()) {
			Object[] row = it.next();
			Long tagId = toLong(row[0]);
			Long valueId = toLong(row[1]);
			if (!tagNames.containsKey(tagId)) {
				ProbandListEntryTagOutVO tagVO = probandListEntryTagDao.toProbandListEntryTagOutVO(probandListEntryTagDao.load(tagId));
				tagNames.put(tagId, CommonUtil.isEmptyString(tagVO.getTitle()) ? tagVO.getField().getName() : tagVO.getTitle());
			}
			if (!valueNames.containsKey(valueId)) {
				valueNames.put(valueId, inputFieldSelectionSetValueDao.toInputFieldSelectionSetValueOutVO(inputFieldSelectionSetValueDao.load(valueId)).getName());
			}
			ProbandListEntryTagSelectionVO selection = new ProbandListEntryTagSelectionVO();
			selection.setTagId(tagId);
			selection.setTagName(tagNames.get(tagId));
			selection.setValueId(valueId);
			selection.setValueName(valueNames.get(valueId));
			selection.setProbandId(toLongValue(row[2]));
			result.add(selection);
		}
		return result;
	}

	@Override
	protected Collection<StratificationPermutationVO> handleGetStratificationPermutations(AuthenticationVO auth, Long trialId, Long departmentId) throws Exception {
		CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		ProbandListEntryDao probandListEntryDao = this.getProbandListEntryDao();
		InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		Iterator<Object[]> permutationsIt = this.getProbandListEntryTagDao().getTrialStratificationPermutations(trialId).iterator();
		Collection<StratificationPermutationVO> result = new ArrayList<StratificationPermutationVO>();
		while (permutationsIt.hasNext()) {
			Object[] permutation = permutationsIt.next();
			Set<Long> selectionSetValueIds = new LinkedHashSet<Long>();
			StratificationPermutationVO stratificationPermutation = new StratificationPermutationVO();
			for (int i = 0; i < permutation.length; i++) {
				InputFieldSelectionSetValue value = (InputFieldSelectionSetValue) permutation[i];
				selectionSetValueIds.add(value.getId());
				stratificationPermutation.getValues().add(inputFieldSelectionSetValueDao.toInputFieldSelectionSetValueOutVO(value));
			}
			stratificationPermutation.setCount(probandListEntryDao.getTrialStratificationTagValuesCount(trialId, departmentId, selectionSetValueIds));
			result.add(stratificationPermutation);
		}
		return result;
	}

	@Override
	protected ECRFSpecificationPDFVO handleRenderEcrfSpecification(AuthenticationVO auth, Long trialId) throws Exception {
		TrialDao trialDao = this.getTrialDao();
		Trial trial = CheckIDUtil.checkTrialId(trialId, trialDao);
		TrialOutVO trialVO = trialDao.toTrialOutVO(trial);
		ECRFDao ecrfDao = this.getECRFDao();
		ECRFFieldDao ecrfFieldDao = this.getECRFFieldDao();
		InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao = this.getInputFieldSelectionSetValueDao();
		Collection ecrfs = ecrfDao.findByTrialActiveSorted(trialId, true, true, null);
		ArrayList<ECRFOutVO> ecrfVOs = new ArrayList<ECRFOutVO>(ecrfs.size());
		HashMap<Long, Collection<ECRFFieldOutVO>> ecrfFieldsVOMap = new HashMap<Long, Collection<ECRFFieldOutVO>>(ecrfVOs.size());
		Iterator<ECRF> ecrfsIt = ecrfs.iterator();
		while (ecrfsIt.hasNext()) {
			ECRF ecrf = ecrfsIt.next();
			ecrfVOs.add(ecrfDao.toECRFOutVO(ecrf));
			Collection ecrfFields = ecrfFieldDao.findByTrialEcrfSeriesJs(trialId, ecrf.getId(), true, null, null, null);
			ecrfFieldDao.toECRFFieldOutVOCollection(ecrfFields);
			ecrfFieldsVOMap.put(ecrf.getId(), ecrfFields);
		}
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		EcrfSpecificationPDFPainter painter = PDFPainterFactory.createEcrfSpecificationPDFPainter();
		painter.setTrialVO(trialVO);
		painter.setEcrfVOs(ecrfVOs);
		painter.setEcrfFieldVOMap(ecrfFieldsVOMap);
		User user = CoreUtil.getUser();
		painter.getPdfVO().setRequestingUser(this.getUserDao().toUserOutVO(user));
		(new PDFImprinter(painter, painter)).render();
		ECRFSpecificationPDFVO result = painter.getPdfVO();
		ServiceUtil.logSystemMessage(trial, trialVO, CommonUtil.dateToTimestamp(result.getContentTimestamp()), user,
				SystemMessageCodes.ECRF_SPECIFICATION_PDF_RENDERED,
				result, null, journalEntryDao);
		return result;
	}
}
