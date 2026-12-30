// license-header java merge-point
/**
 * This is only generated once! It will never be overwritten.
 * You can (and have to!) safely modify it by hand.
 * TEMPLATE:    SpringServiceImpl.vsl in andromda-spring cartridge
 * MODEL CLASS: AndroMDAModel::ctsms::org.phoenixctms.ctsms::service::shared::JournalService
 * STEREOTYPE:  Service
 */
package org.phoenixctms.ctsms.service.shared;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.regex.Pattern;

import org.phoenixctms.ctsms.domain.Course;
import org.phoenixctms.ctsms.domain.Criteria;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.Inventory;
import org.phoenixctms.ctsms.domain.JournalCategory;
import org.phoenixctms.ctsms.domain.JournalEntry;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.MassMail;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.Staff;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.excel.ExcelExporter;
import org.phoenixctms.ctsms.excel.ExcelWriterFactory;
import org.phoenixctms.ctsms.excel.JournalExcelWriter;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CheckIDUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.util.diff_match_patch;
import org.phoenixctms.ctsms.vo.ActivityTagVO;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CourseOutVO;
import org.phoenixctms.ctsms.vo.CriteriaOutVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InventoryOutVO;
import org.phoenixctms.ctsms.vo.JournalActivityCountVO;
import org.phoenixctms.ctsms.vo.JournalEntryInVO;
import org.phoenixctms.ctsms.vo.JournalEntryOutVO;
import org.phoenixctms.ctsms.vo.JournalExcelVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;

/**
 * @see org.phoenixctms.ctsms.service.shared.JournalService
 */
public class JournalServiceImpl
		extends JournalServiceBase {

	private final static int MAX_ACTIVITY_INTERVAL_DAYS = 366;

	private final static HashSet<String> ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES = new HashSet<String>();
	private final static HashSet<String> ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES = new HashSet<String>();
	static {
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.PROBAND_GROUP_DELETED_ECRF_UPDATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.VISIT_DELETED_ECRF_UPDATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_CREATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_UPDATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_DELETED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_MARKED_FOR_DELETION);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_CLONED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_CREATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_UPDATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_DELETED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_MARKED_FOR_DELETION);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_CLONED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_STATUS_ENTRY_CREATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_STATUS_ENTRY_UPDATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_STATUS_ENTRY_DELETED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_SIGNATURES_RECREATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_SIGNATURES_REMOVED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_VALIDATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_PDF_RENDERED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRFS_PDF_RENDERED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_MOVED_TO_FIRST_POSITION);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_MOVED_UP);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_MOVED_DOWN);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_MOVED_TO_LAST_POSITION);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_POSITION_NORMALIZED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_POSITION_ROTATED_DOWN);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_POSITION_ROTATED_UP);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_POSITIONS_NORMALIZED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_POSITIONS_ROTATED_DOWN);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_POSITIONS_ROTATED_UP);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_VALUE_CREATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_VALUE_UPDATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_VALUE_DELETED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_VALUES_CLEARED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_STATUS_ENTRY_CREATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_FIELD_STATUS_ENTRY_DELETED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.ECRF_JOURNAL_EXPORTED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.STAFF_DELETED_TEAM_MEMBER_DELETED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.TEAM_MEMBER_CREATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.TEAM_MEMBER_UPDATED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.TEAM_MEMBER_DELETED);
		ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.TEAM_MEMBERS_EXPORTED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_CREATED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_UPDATED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_L10N_TEXT_UPDATED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_DELETED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_MARKED_FOR_DELETION);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_CLONED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_UNIT_CREATED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_UNIT_UPDATED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_UNIT_DELETED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_UNIT_MARKED_FOR_DELETION);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.INPUT_FIELD_UNIT_CLONED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.SELECTION_SET_VALUE_CREATED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.SELECTION_SET_VALUE_UPDATED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.SELECTION_SET_VALUE_DELETED);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.SELECTION_SET_VALUE_MARKED_FOR_DELETION);
		ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.SELECTION_SET_VALUE_CLONED);
	}

	private final static String RANDOMIZATION_LIST_FIELD_NAME = "randomizationList"; // of the VOs dumped to the comment, also randomizationListItems
	private final static Pattern HTML_TAG_REGEXP = Pattern.compile("<[^>]*>");
	private final static HashSet<String> RANDOMIZATION_LIST_SYSTEM_MESSAGE_CODES = new HashSet<String>();
	static {
		RANDOMIZATION_LIST_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.RANDOMIZATION_LIST_GENERATED);
		RANDOMIZATION_LIST_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.STRATIFICATION_RANDOMIZATION_LIST_CREATED);
		RANDOMIZATION_LIST_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.STRATIFICATION_RANDOMIZATION_LIST_UPDATED);
		RANDOMIZATION_LIST_SYSTEM_MESSAGE_CODES.add(SystemMessageCodes.STRATIFICATION_RANDOMIZATION_LIST_DELETED);
	}

	private static JournalEntry logSystemMessage(Course course, CourseOutVO courseVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(course, now, modified, systemMessageCode, new Object[] { CommonUtil.courseOutVOToString(courseVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, false) });
	}

	private static JournalEntry logSystemMessage(Criteria criteria, CriteriaOutVO criteriaVO, Timestamp now, User modified, String systemMessageCode, Object result,
			Object original, JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(criteria, now, modified, systemMessageCode, new Object[] { CommonUtil.criteriaOutVOToString(criteriaVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, false) });
	}

	private static JournalEntry logSystemMessage(InputField inputField, InputFieldOutVO inputFieldVO, Timestamp now, User modified, String systemMessageCode, Object result,
			Object original, JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(inputField, now, modified, systemMessageCode, new Object[] { CommonUtil.inputFieldOutVOToString(inputFieldVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, false) });
	}

	private static JournalEntry logSystemMessage(Inventory inventory, InventoryOutVO inventoryVO, Timestamp now, User modified, String systemMessageCode, Object result,
			Object original, JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(inventory, now, modified, systemMessageCode, new Object[] { CommonUtil.inventoryOutVOToString(inventoryVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, false) });
	}

	private static JournalEntry logSystemMessage(Staff staff, StaffOutVO staffVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		return journalEntryDao.addSystemMessage(staff, now, modified, systemMessageCode, new Object[] { CommonUtil.staffOutVOToString(staffVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, false) });
	}

	private static JournalEntry logSystemMessage(User user, UserOutVO userVO, Timestamp now, User modified, String systemMessageCode, Object result, Object original,
			JournalEntryDao journalEntryDao) throws Exception {
		if (user == null) {
			return null;
		}
		return journalEntryDao.addSystemMessage(user, now, modified, systemMessageCode, new Object[] { CommonUtil.userOutVOToString(userVO) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, false) });
	}

	private void checkJournalEntryInput(JournalEntryInVO journalEntry) throws ServiceException {
		JournalCategory category = CheckIDUtil.checkJournalCategoryId(journalEntry.getCategoryId(), this.getJournalCategoryDao());
		switch (category.getModule()) {
			case INVENTORY_JOURNAL:
				CheckIDUtil.checkInventoryId(journalEntry.getInventoryId(), this.getInventoryDao());
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_INVENTORY_ONLY_ALLOWED);
				}
				break;
			case STAFF_JOURNAL:
				CheckIDUtil.checkStaffId(journalEntry.getStaffId(), this.getStaffDao());
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_STAFF_ONLY_ALLOWED);
				}
				break;
			case COURSE_JOURNAL:
				CheckIDUtil.checkCourseId(journalEntry.getCourseId(), this.getCourseDao());
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_COURSE_ONLY_ALLOWED);
				}
				break;
			case USER_JOURNAL:
				CheckIDUtil.checkUserId(journalEntry.getUserId(), this.getUserDao());
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_USER_ONLY_ALLOWED);
				}
				break;
			case TRIAL_JOURNAL:
				ServiceUtil.checkTrialLocked(CheckIDUtil.checkTrialId(journalEntry.getTrialId(), this.getTrialDao()));
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_TRIAL_ONLY_ALLOWED);
				}
				break;
			case PROBAND_JOURNAL:
				ServiceUtil.checkProbandLocked(CheckIDUtil.checkProbandId(journalEntry.getProbandId(), this.getProbandDao()));
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_PROBAND_ONLY_ALLOWED);
				}
				break;
			case CRITERIA_JOURNAL:
				CheckIDUtil.checkCriteriaId(journalEntry.getCriteriaId(), this.getCriteriaDao());
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_CRITERIA_ONLY_ALLOWED);
				}
				break;
			case INPUT_FIELD_JOURNAL:
				CheckIDUtil.checkInputFieldId(journalEntry.getInputFieldId(), this.getInputFieldDao());
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_INPUT_FIELD_ONLY_ALLOWED);
				}
				break;
			case MASS_MAIL_JOURNAL:
				CheckIDUtil.checkMassMailId(journalEntry.getMassMailId(), this.getMassMailDao());
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_MASS_MAIL_ONLY_ALLOWED);
				}
				break;
			case DEPARTMENT_JOURNAL:
				CheckIDUtil.checkDepartmentId(journalEntry.getDepartmentId(), this.getDepartmentDao());
				if (numIdsSet(journalEntry) > 1) {
					// no other references must be set...
					throw L10nUtil.initServiceException(ServiceExceptionCodes.JOURNAL_ENTRY_DEPARTMENT_ONLY_ALLOWED);
				}
				break;
			default:
				// not supported for now...
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_JOURNAL_MODULE, DefaultMessages.UNSUPPORTED_JOURNAL_MODULE, new Object[] { category
						.getModule().toString() }));
		}
	}

	private void checkJournalModuleId(JournalModule module, Long id) throws ServiceException {
		if (id != null) {
			switch (module) {
				case INVENTORY_JOURNAL:
					CheckIDUtil.checkInventoryId(id, this.getInventoryDao());
					break;
				case STAFF_JOURNAL:
					CheckIDUtil.checkStaffId(id, this.getStaffDao());
					break;
				case COURSE_JOURNAL:
					CheckIDUtil.checkCourseId(id, this.getCourseDao());
					break;
				case USER_JOURNAL:
					CheckIDUtil.checkUserId(id, this.getUserDao());
					break;
				case TRIAL_JOURNAL:
					CheckIDUtil.checkTrialId(id, this.getTrialDao());
					break;
				case PROBAND_JOURNAL:
					CheckIDUtil.checkProbandId(id, this.getProbandDao());
					break;
				case CRITERIA_JOURNAL:
					CheckIDUtil.checkCriteriaId(id, this.getCriteriaDao());
					break;
				case INPUT_FIELD_JOURNAL:
					CheckIDUtil.checkInputFieldId(id, this.getInputFieldDao());
					break;
				case MASS_MAIL_JOURNAL:
					CheckIDUtil.checkMassMailId(id, this.getMassMailDao());
					break;
				case DEPARTMENT_JOURNAL:
					CheckIDUtil.checkDepartmentId(id, this.getDepartmentDao());
					break;
				default:
					// not supported for now...
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_JOURNAL_MODULE, DefaultMessages.UNSUPPORTED_JOURNAL_MODULE,
							new Object[] { module.toString() }));
			}
		}
	}

	/**
	 * System messages about randomization lists show the list contents: without their details for users who may not see the
	 * lists of the trial. In the proband journal the trial of such an entry is not known, the same entry is in the trial journal.
	 */
	private JournalEntryOutVO toJournalEntryOutVO(JournalEntry journalEntry) {
		JournalEntryOutVO result = this.getJournalEntryDao().toJournalEntryOutVO(journalEntry);
		if (journalEntry.isSystemMessage() && result.getComment() != null
				&& (RANDOMIZATION_LIST_SYSTEM_MESSAGE_CODES.contains(journalEntry.getSystemMessageCode())
						|| HTML_TAG_REGEXP.matcher(result.getComment()).replaceAll("").contains(RANDOMIZATION_LIST_FIELD_NAME))
				&& !ServiceUtil.isTeamMemberUnblind(journalEntry.getTrial(), CoreUtil.getUser())) {
			result.setComment(L10nUtil.getMessage(MessageCodes.JOURNAL_RANDOMIZATION_LIST_HIDDEN, DefaultMessages.JOURNAL_RANDOMIZATION_LIST_HIDDEN));
		}
		return result;
	}

	private ArrayList<JournalEntryOutVO> toJournalEntryOutVOs(Collection<JournalEntry> journalEntries) {
		ArrayList<JournalEntryOutVO> result = new ArrayList<JournalEntryOutVO>(journalEntries.size());
		Iterator<JournalEntry> it = journalEntries.iterator();
		while (it.hasNext()) {
			result.add(toJournalEntryOutVO(it.next()));
		}
		return result;
	}

	private Collection<JournalEntryOutVO> getJournalHelper(JournalModule module, Long id, boolean limitCount, PSFVO psf) throws Exception {
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Collection journalEntries = journalEntryDao.findJournal(module, id, limitCount, psf);
		journalEntries = toJournalEntryOutVOs(journalEntries);
		return journalEntries;
	}

	/**
	 * @see org.phoenixctms.ctsms.service.shared.JournalService#addJournalEntry(JournalEntryInVO)
	 */
	@Override
	protected JournalEntryOutVO handleAddJournalEntry(AuthenticationVO auth, JournalEntryInVO newJournalEntry)
			throws Exception {
		checkJournalEntryInput(newJournalEntry);
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		JournalEntry journalEntry = journalEntryDao.journalEntryInVOToEntity(newJournalEntry);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(journalEntry, now, user);
		journalEntry = journalEntryDao.create(journalEntry);
		return journalEntryDao.toJournalEntryOutVO(journalEntry);
	}

	/**
	 * @see org.phoenixctms.ctsms.service.shared.JournalService#deleteJournalEntry(Long)
	 */
	@Override
	protected JournalEntryOutVO handleDeleteJournalEntry(AuthenticationVO auth, Long journalEntryId)
			throws Exception {
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		JournalEntry journalEntry = CheckIDUtil.checkJournalEntryId(journalEntryId, journalEntryDao);
		if (journalEntry.isSystemMessage()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CANNOT_DELETE_SYSTEM_MESSAGE);
		}
		JournalEntryOutVO result = journalEntryDao.toJournalEntryOutVO(journalEntry);
		if (!result.isDecrypted()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CANNOT_DECRYPT_JOURNAL_ENTRY);
		}
		switch (journalEntry.getCategory().getModule()) {
			case INVENTORY_JOURNAL:
				Inventory inventory = journalEntry.getInventory();
				ServiceUtil.removeFromInverseCollection(inventory.getJournalEntries(), journalEntry);
				journalEntry.setInventory(null);
				break;
			case STAFF_JOURNAL:
				Staff staff = journalEntry.getStaff();
				ServiceUtil.removeFromInverseCollection(staff.getJournalEntries(), journalEntry);
				journalEntry.setStaff(null);
				break;
			case COURSE_JOURNAL:
				Course course = journalEntry.getCourse();
				ServiceUtil.removeFromInverseCollection(course.getJournalEntries(), journalEntry);
				journalEntry.setCourse(null);
				break;
			case USER_JOURNAL:
				User user = journalEntry.getUser();
				ServiceUtil.removeFromInverseCollection(user.getJournalEntries(), journalEntry);
				journalEntry.setUser(null);
				break;
			case TRIAL_JOURNAL:
				Trial trial = journalEntry.getTrial();
				ServiceUtil.checkTrialLocked(trial);
				ServiceUtil.removeFromInverseCollection(trial.getJournalEntries(), journalEntry);
				journalEntry.setTrial(null);
				break;
			case PROBAND_JOURNAL:
				Proband proband = journalEntry.getProband();
				ServiceUtil.checkProbandLocked(proband);
				ServiceUtil.removeFromInverseCollection(proband.getJournalEntries(), journalEntry);
				journalEntry.setProband(null);
				break;
			case CRITERIA_JOURNAL:
				Criteria criteria = journalEntry.getCriteria();
				ServiceUtil.removeFromInverseCollection(criteria.getJournalEntries(), journalEntry);
				journalEntry.setCriteria(null);
				break;
			case INPUT_FIELD_JOURNAL:
				InputField inputField = journalEntry.getInputField();
				ServiceUtil.removeFromInverseCollection(inputField.getJournalEntries(), journalEntry);
				journalEntry.setInputField(null);
				break;
			case MASS_MAIL_JOURNAL:
				MassMail massMail = journalEntry.getMassMail();
				ServiceUtil.checkMassMailLocked(massMail);
				ServiceUtil.removeFromInverseCollection(massMail.getJournalEntries(), journalEntry);
				journalEntry.setMassMail(null);
				break;
			case DEPARTMENT_JOURNAL:
				journalEntry.setDepartment(null); // one-way: the department has no collection of its journal entries
				break;
			default:
				// not supported for now...
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_JOURNAL_MODULE, DefaultMessages.UNSUPPORTED_JOURNAL_MODULE,
						new Object[] { journalEntry.getCategory().getModule().toString() }));
		}
		journalEntryDao.remove(journalEntry);
		return result;
	}

	@Override
	protected JournalExcelVO handleExportEcrfJournal(AuthenticationVO auth, Long trialId) throws Exception {
		Trial trial = CheckIDUtil.checkTrialId(trialId, this.getTrialDao());
		// the settings and labels of the trial's department apply:
		JournalExcelWriter writer = ExcelWriterFactory.createJournalExcelWriter(trial.getDepartment().getId(), JournalModule.ECRF_JOURNAL, !CoreUtil.isPassDecryption());
		writer.setTrial(this.getTrialDao().toTrialOutVO(trial));
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Collection<JournalEntry> journalEntries = journalEntryDao.findEcrfJournal(trialId, true);
		ArrayList<JournalEntryOutVO> journalEntryVOs = new ArrayList<JournalEntryOutVO>(journalEntries.size());
		Iterator<JournalEntry> journalEntriesIt = journalEntries.iterator();
		while (journalEntriesIt.hasNext()) {
			JournalEntry journalEntry = journalEntriesIt.next();
			if ((journalEntry.getInputField() != null && ECRF_INPUT_FIELD_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.contains(journalEntry.getSystemMessageCode()))
					|| (journalEntry.getTrial() != null && ECRF_TRIAL_JOURNAL_ENTRY_SYSTEM_MESSAGE_CODES.contains(journalEntry.getSystemMessageCode()))) {
				JournalEntryOutVO journalEntryVO = toJournalEntryOutVO(journalEntry);
				if (CommonUtil.HTML_SYSTEM_MESSAGES_COMMENTS) {
					journalEntryVO.setComment(diff_match_patch.prettyHtmlToUnicode(journalEntryVO.getComment()));
				}
				journalEntryVOs.add(journalEntryVO);
			}
		}
		writer.setVOs(journalEntryVOs);
		User modified = CoreUtil.getUser();
		writer.getExcelVO().setRequestingUser(this.getUserDao().toUserOutVO(modified));
		(new ExcelExporter(writer, writer)).write();
		JournalExcelVO result = writer.getExcelVO();
		Timestamp now = CommonUtil.dateToTimestamp(result.getContentTimestamp());
		ServiceUtil.logSystemMessage(trial, writer.getTrial(), now, modified, SystemMessageCodes.ECRF_JOURNAL_EXPORTED, result, null, journalEntryDao);
		return result;
	}

	/**
	 * The department whose settings and labels apply to the journal export of an entity: the one of the entity. Null
	 * (the settings of the files) for the journals without a department of their own (input fields, criteria, mass
	 * mails) and for the journal of a whole module.
	 */
	private Long getJournalExcelDepartmentId(JournalModule module, Long id) throws ServiceException {
		if (id != null && module != null) {
			switch (module) {
				case INVENTORY_JOURNAL:
					return CheckIDUtil.checkInventoryId(id, this.getInventoryDao()).getDepartment().getId();
				case STAFF_JOURNAL:
					return CheckIDUtil.checkStaffId(id, this.getStaffDao()).getDepartment().getId();
				case COURSE_JOURNAL:
					return CheckIDUtil.checkCourseId(id, this.getCourseDao()).getDepartment().getId();
				case USER_JOURNAL:
					return CheckIDUtil.checkUserId(id, this.getUserDao()).getDepartment().getId();
				case TRIAL_JOURNAL:
					return CheckIDUtil.checkTrialId(id, this.getTrialDao()).getDepartment().getId();
				case PROBAND_JOURNAL:
					return CheckIDUtil.checkProbandId(id, this.getProbandDao()).getDepartment().getId();
				case DEPARTMENT_JOURNAL:
					return CheckIDUtil.checkDepartmentId(id, this.getDepartmentDao()).getId();
				default:
			}
		}
		return null;
	}

	@Override
	protected JournalExcelVO handleExportJournal(AuthenticationVO auth, JournalModule module, Long id) throws Exception {
		JournalExcelWriter writer = ExcelWriterFactory.createJournalExcelWriter(getJournalExcelDepartmentId(module, id), module, !CoreUtil.isPassDecryption());
		Inventory inventory = null;
		Staff staff = null;
		Course course = null;
		User user = null;
		Trial trial = null;
		Proband proband = null;
		Criteria criteria = null;
		InputField inputField = null;
		MassMail massMail = null;
		Department department = null;
		if (id != null) {
			switch (module) {
				case INVENTORY_JOURNAL:
					inventory = CheckIDUtil.checkInventoryId(id, this.getInventoryDao());
					writer.setInventory(this.getInventoryDao().toInventoryOutVO(inventory));
					break;
				case STAFF_JOURNAL:
					staff = CheckIDUtil.checkStaffId(id, this.getStaffDao());
					writer.setStaff(this.getStaffDao().toStaffOutVO(staff));
					break;
				case COURSE_JOURNAL:
					course = CheckIDUtil.checkCourseId(id, this.getCourseDao());
					writer.setCourse(this.getCourseDao().toCourseOutVO(course));
					break;
				case USER_JOURNAL:
					user = CheckIDUtil.checkUserId(id, this.getUserDao());
					writer.setUser(this.getUserDao().toUserOutVO(user));
					break;
				case TRIAL_JOURNAL:
					trial = CheckIDUtil.checkTrialId(id, this.getTrialDao());
					writer.setTrial(this.getTrialDao().toTrialOutVO(trial));
					break;
				case PROBAND_JOURNAL:
					proband = CheckIDUtil.checkProbandId(id, this.getProbandDao());
					writer.setProband(this.getProbandDao().toProbandOutVO(proband));
					break;
				case CRITERIA_JOURNAL:
					criteria = CheckIDUtil.checkCriteriaId(id, this.getCriteriaDao());
					writer.setCriteria(this.getCriteriaDao().toCriteriaOutVO(criteria));
					break;
				case INPUT_FIELD_JOURNAL:
					inputField = CheckIDUtil.checkInputFieldId(id, this.getInputFieldDao());
					writer.setInputField(this.getInputFieldDao().toInputFieldOutVO(inputField));
					break;
				case MASS_MAIL_JOURNAL:
					massMail = CheckIDUtil.checkMassMailId(id, this.getMassMailDao());
					writer.setMassMail(this.getMassMailDao().toMassMailOutVO(massMail));
					break;
				case DEPARTMENT_JOURNAL:
					department = CheckIDUtil.checkDepartmentId(id, this.getDepartmentDao());
					writer.setDepartment(this.getDepartmentDao().toDepartmentOutVO(department));
					break;
				default:
					// not supported for now...
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_JOURNAL_MODULE, DefaultMessages.UNSUPPORTED_JOURNAL_MODULE,
							new Object[] { module.toString() }));
			}
		}
		Collection<JournalEntryOutVO> journalEntryVOs = getJournalHelper(module, id, false, null);
		if (CommonUtil.HTML_SYSTEM_MESSAGES_COMMENTS) {
			Iterator<JournalEntryOutVO> journalEntryVOsIt = journalEntryVOs.iterator();
			while (journalEntryVOsIt.hasNext()) {
				JournalEntryOutVO journalEntryVO = journalEntryVOsIt.next();
				if (journalEntryVO.getDecrypted()) {
					journalEntryVO.setComment(diff_match_patch.prettyHtmlToUnicode(journalEntryVO.getComment()));
				}
			}
		}
		writer.setVOs(journalEntryVOs);
		User modified = CoreUtil.getUser();
		writer.getExcelVO().setRequestingUser(this.getUserDao().toUserOutVO(modified));
		(new ExcelExporter(writer, writer)).write();
		JournalExcelVO result = writer.getExcelVO();
		if (id != null) {
			JournalEntryDao journalEntryDao = this.getJournalEntryDao();
			Timestamp now = CommonUtil.dateToTimestamp(result.getContentTimestamp());
			switch (module) {
				case INVENTORY_JOURNAL:
					logSystemMessage(inventory, writer.getInventory(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				case STAFF_JOURNAL:
					logSystemMessage(staff, writer.getStaff(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				case COURSE_JOURNAL:
					logSystemMessage(course, writer.getCourse(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				case USER_JOURNAL:
					logSystemMessage(user, writer.getUser(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				case TRIAL_JOURNAL:
					ServiceUtil.logSystemMessage(trial, writer.getTrial(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				case PROBAND_JOURNAL:
					ServiceUtil.logSystemMessage(proband, writer.getProband(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				case CRITERIA_JOURNAL:
					logSystemMessage(criteria, writer.getCriteria(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				case INPUT_FIELD_JOURNAL:
					logSystemMessage(inputField, writer.getInputField(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				case MASS_MAIL_JOURNAL:
					ServiceUtil.logSystemMessage(massMail, writer.getMassMail(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				case DEPARTMENT_JOURNAL:
					ServiceUtil.logSystemMessage(department, writer.getDepartment(), now, modified, SystemMessageCodes.JOURNAL_EXPORTED, result, null, journalEntryDao);
					break;
				default:
			}
		}
		return result;
	}

	@Override
	protected Collection<JournalEntryOutVO> handleGetActivity(
			AuthenticationVO auth, JournalModule module, Long modifiedUserId,
			DBModule criteriaModule, Long entityDepartmentId, boolean limit, PSFVO psf) throws Exception {
		if (modifiedUserId != null) {
			CheckIDUtil.checkUserId(modifiedUserId, this.getUserDao());
		}
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Collection journalEntries = journalEntryDao.findActivity(module, modifiedUserId, criteriaModule, entityDepartmentId, limit, psf);
		journalEntries = toJournalEntryOutVOs(journalEntries);
		return journalEntries;
	}

	@Override
	protected Collection<JournalActivityCountVO> handleGetActivityCounts(
			AuthenticationVO auth, Long departmentId, Date from, Date to) throws Exception {
		if (departmentId != null) {
			CheckIDUtil.checkDepartmentId(departmentId, this.getDepartmentDao());
		}
		return getActivityCountsHelper(departmentId, null, from, to);
	}

	@Override
	protected Collection<JournalActivityCountVO> handleGetUserActivityCounts(
			AuthenticationVO auth, Long modifiedUserId, Date from, Date to) throws Exception {
		CheckIDUtil.checkUserId(modifiedUserId, this.getUserDao());
		return getActivityCountsHelper(null, modifiedUserId, from, to);
	}

	private Collection<JournalActivityCountVO> getActivityCountsHelper(Long departmentId, Long modifiedUserId, Date from, Date to) throws Exception {
		if (from == null || to == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ACTIVITY_INTERVAL_REQUIRED);
		}
		Date start = DateCalc.getStartOfDay(from);
		Date stop = DateCalc.getStartOfDay(to);
		if (start.after(stop)) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ACTIVITY_INTERVAL_END_BEFORE_START);
		}
		if (DateCalc.dateDeltaDays(start, stop) >= MAX_ACTIVITY_INTERVAL_DAYS) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.ACTIVITY_INTERVAL_TOO_LONG, Integer.toString(MAX_ACTIVITY_INTERVAL_DAYS));
		}
		return this.getJournalEntryDao().getActivityCounts(departmentId, modifiedUserId, CommonUtil.dateToTimestamp(start),
				CommonUtil.dateToTimestamp(DateCalc.addInterval(stop, VariablePeriod.EXPLICIT, 1l)));
	}

	@Override
	protected Collection<ActivityTagVO> handleGetActivityTags(
			AuthenticationVO auth, JournalModule module, Long modifiedUserId,
			DBModule criteriaModule, Long entityDepartmentId, Integer maxRecentJournalEntries, boolean limit) throws Exception {
		if (modifiedUserId != null) {
			CheckIDUtil.checkUserId(modifiedUserId, this.getUserDao());
		}
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Collection<JournalEntry> journalEntries = journalEntryDao.findRecent(module, modifiedUserId, criteriaModule, entityDepartmentId, maxRecentJournalEntries, limit);
		ArrayList<ActivityTagVO> result = new ArrayList<ActivityTagVO>(journalEntries.size());
		Iterator<JournalEntry> it = journalEntries.iterator();
		while (it.hasNext()) {
			JournalEntry journalEntry = it.next();
			ActivityTagVO activityTag = new ActivityTagVO();
			activityTag.setCount(journalEntryDao.getActivityCount(journalEntry.getId(), limit));
			activityTag.setJournalEntry(toJournalEntryOutVO(journalEntry));
			result.add(activityTag);
		}
		return result;
	}

	/**
	 * @see org.phoenixctms.ctsms.service.shared.JournalService#getJournal(JournalModule, Long, boolean, PSFVO)
	 */
	@Override
	protected Collection<JournalEntryOutVO> handleGetJournal(AuthenticationVO auth, JournalModule module, Long id, boolean limitCount, PSFVO psf)
			throws Exception {
		checkJournalModuleId(module, id);
		return getJournalHelper(module, id, limitCount, psf);
	}

	@Override
	protected long handleGetJournalCount(AuthenticationVO auth, JournalModule module, Long id)
			throws Exception {
		checkJournalModuleId(module, id);
		return this.getJournalEntryDao().getCount(module, id);
	}

	@Override
	protected String handleGetJournalCountSafe(AuthenticationVO auth, JournalModule module, Long id, Integer limit)
			throws Exception {
		checkJournalModuleId(module, id);
		return this.getJournalEntryDao().getCountSafe(module, id, limit);
	}

	/**
	 * @see org.phoenixctms.ctsms.service.shared.JournalService#getJournalEntry(Long)
	 */
	@Override
	protected JournalEntryOutVO handleGetJournalEntry(AuthenticationVO auth, Long journalEntryId)
			throws Exception {
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		JournalEntry journalEntry = CheckIDUtil.checkJournalEntryId(journalEntryId, journalEntryDao);
		JournalEntryOutVO result = toJournalEntryOutVO(journalEntry);
		return result;
	}

	@Override
	protected Collection<UserOutVO> handleGetJournalUsers(AuthenticationVO auth, JournalModule module, Long id, boolean limit) throws Exception {
		checkJournalModuleId(module, id);
		Collection journalUsers = this.getJournalEntryDao().findJournalUsers(module, id, limit);
		this.getUserDao().toUserOutVOCollection(journalUsers);
		return journalUsers;
	}

	@Override
	protected Collection<JournalEntryOutVO> handleGetRecent(
			AuthenticationVO auth, JournalModule module, Long modifiedUserId,
			DBModule criteriaModule, Long entityDepartmentId, Integer maxRecentJournalEntries, boolean limit) throws Exception {
		if (modifiedUserId != null) {
			CheckIDUtil.checkUserId(modifiedUserId, this.getUserDao());
		}
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		Collection journalEntries = journalEntryDao.findRecent(module, modifiedUserId, criteriaModule, entityDepartmentId, maxRecentJournalEntries, limit);
		journalEntries = toJournalEntryOutVOs(journalEntries);
		return journalEntries;
	}

	/**
	 * @see org.phoenixctms.ctsms.service.shared.JournalService#updateJournalEntry(JournalEntryInVO)
	 */
	@Override
	protected JournalEntryOutVO handleUpdateJournalEntry(AuthenticationVO auth, JournalEntryInVO modifiedJournalEntry)
			throws Exception {
		JournalEntryDao journalEntryDao = this.getJournalEntryDao();
		JournalEntry originalJournalEntry = CheckIDUtil.checkJournalEntryId(modifiedJournalEntry.getId(), journalEntryDao);
		if (originalJournalEntry.isSystemMessage()) { // here first to avoid nullptrexc
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CANNOT_UPDATE_SYSTEM_MESSAGE);
		}
		checkJournalEntryInput(modifiedJournalEntry);
		if (!journalEntryDao.toJournalEntryOutVO(originalJournalEntry).isDecrypted()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CANNOT_DECRYPT_JOURNAL_ENTRY);
		}
		journalEntryDao.evict(originalJournalEntry);
		JournalEntry journalEntry = journalEntryDao.journalEntryInVOToEntity(modifiedJournalEntry);
		Timestamp now = new Timestamp(System.currentTimeMillis());
		User user = CoreUtil.getUser();
		CoreUtil.modifyVersion(originalJournalEntry, journalEntry, now, user);
		journalEntryDao.update(journalEntry);
		return journalEntryDao.toJournalEntryOutVO(journalEntry);
	}

	private int numIdsSet(JournalEntryInVO journalEntry) {
		int result = 0;
		result += (journalEntry.getInventoryId() != null) ? 1 : 0;
		result += (journalEntry.getStaffId() != null) ? 1 : 0;
		result += (journalEntry.getCourseId() != null) ? 1 : 0;
		result += (journalEntry.getUserId() != null) ? 1 : 0;
		result += (journalEntry.getTrialId() != null) ? 1 : 0;
		result += (journalEntry.getProbandId() != null) ? 1 : 0;
		result += (journalEntry.getCriteriaId() != null) ? 1 : 0;
		result += (journalEntry.getInputFieldId() != null) ? 1 : 0;
		result += (journalEntry.getMassMailId() != null) ? 1 : 0;
		result += (journalEntry.getDepartmentId() != null) ? 1 : 0;
		return result;
	}
}