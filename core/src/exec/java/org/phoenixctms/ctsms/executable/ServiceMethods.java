package org.phoenixctms.ctsms.executable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;

import org.phoenixctms.ctsms.Search;
import org.phoenixctms.ctsms.SearchParameter;
import org.phoenixctms.ctsms.domain.CourseDao;
import org.phoenixctms.ctsms.domain.CriteriaDao;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.ECRFDao;
import org.phoenixctms.ctsms.domain.ECRFDaoImpl;
import org.phoenixctms.ctsms.domain.ECRFFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValueDao;
import org.phoenixctms.ctsms.domain.InputFieldUnitDao;
import org.phoenixctms.ctsms.domain.InquiryDao;
import org.phoenixctms.ctsms.domain.InventoryDao;
import org.phoenixctms.ctsms.domain.MassMailDao;
import org.phoenixctms.ctsms.domain.ProbandDao;
import org.phoenixctms.ctsms.domain.StaffDao;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.ProbandListStatusLogLevel;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.service.course.CourseService;
import org.phoenixctms.ctsms.service.inventory.InventoryService;
import org.phoenixctms.ctsms.service.massmail.MassMailService;
import org.phoenixctms.ctsms.service.proband.ProbandService;
import org.phoenixctms.ctsms.service.shared.InputFieldService;
import org.phoenixctms.ctsms.service.shared.JournalService;
import org.phoenixctms.ctsms.service.shared.SearchService;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.service.staff.StaffService;
import org.phoenixctms.ctsms.service.trial.TrialService;
import org.phoenixctms.ctsms.service.user.UserService;
import org.phoenixctms.ctsms.util.ChunkedDaoOperationAdapter;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.util.ExecDefaultSettings;
import org.phoenixctms.ctsms.util.ExecSettingCodes;
import org.phoenixctms.ctsms.util.ExecSettings;
import org.phoenixctms.ctsms.util.ExecUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.util.date.DateInterval;
import org.phoenixctms.ctsms.vo.AuditTrailExcelVO;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CourseOutVO;
import org.phoenixctms.ctsms.vo.CourseParticipantListPDFVO;
import org.phoenixctms.ctsms.vo.CriteriaInVO;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriteriaOutVO;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CvPDFVO;
import org.phoenixctms.ctsms.vo.ECRFFieldOutVO;
import org.phoenixctms.ctsms.vo.ECRFOutVO;
import org.phoenixctms.ctsms.vo.ECRFPDFVO;
import org.phoenixctms.ctsms.vo.ECRFStatusEntryVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.InputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.InquiryOutVO;
import org.phoenixctms.ctsms.vo.InventoryBookingsExcelVO;
import org.phoenixctms.ctsms.vo.InventoryOutVO;
import org.phoenixctms.ctsms.vo.JournalExcelVO;
import org.phoenixctms.ctsms.vo.MassMailOutVO;
import org.phoenixctms.ctsms.vo.MimeTypeVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.ProbandLetterPDFVO;
import org.phoenixctms.ctsms.vo.ProbandListExcelVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.SearchResultExcelVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.VisitScheduleExcelVO;
import org.springframework.beans.factory.annotation.Autowired;

public class ServiceMethods {

	private static CriteriaOutVO checkCriteriaDbModule(CriteriaOutVO criteriaOut, DBModule module) {
		if (!module.equals(criteriaOut.getModule())) {
			throw new IllegalArgumentException("criteria ID " + Long.toString(criteriaOut.getId()) + " '" + criteriaOut.getLabel() + "' is a " + criteriaOut.getModule().name()
					+ " query");
		}
		return criteriaOut;
	}

	private static <DAO, ENTITY> long performDeferredDelete(final AuthenticationVO auth, boolean remove, DAO dao, final ServiceMethods sm, String deleteMethodName,
			final String entityLabel) throws Exception {
		return performDeferredDelete(auth, remove, dao, sm, deleteMethodName, entityLabel, new SearchParameter[] {
				new SearchParameter("deferredDelete", true, SearchParameter.EQUAL_COMPARATOR)
		});
	}

	private static <DAO, ENTITY> long performDeferredDelete(final AuthenticationVO auth, boolean remove, DAO dao, final ServiceMethods sm, String deleteMethodName,
			final String entityLabel, SearchParameter searchParameter) throws Exception {
		return performDeferredDelete(auth, remove, dao, sm, deleteMethodName, entityLabel, new SearchParameter[] {
				new SearchParameter("deferredDelete", true, SearchParameter.EQUAL_COMPARATOR),
				searchParameter
		});
	}

	private static <DAO, ENTITY> long performDeferredDelete(final AuthenticationVO auth, boolean remove, DAO dao, final ServiceMethods sm, String deleteMethodName,
			final String entityLabel, SearchParameter[] searchParameter) throws Exception {
		final Method deleteMethod = sm.getClass().getMethod(deleteMethodName, AuthenticationVO.class, Long.class);
		ChunkedDaoOperationAdapter<DAO, ENTITY> processor = new ChunkedDaoOperationAdapter<DAO, ENTITY>(dao,
				new Search(searchParameter)) {

			@Override
			protected boolean process(Collection<ENTITY> page,
					Object passThrough) throws Exception {
				return false;
			}

			@Override
			protected boolean process(ENTITY entity, Object passThrough) throws Exception {
				Map<String, Object> inOut = (Map<String, Object>) passThrough;
				try {
					deleteMethod.invoke(sm, auth, CommonUtil.getEntityId(entity));
					inOut.put("removed", ((Long) inOut.get("removed")) + 1l);
				} catch (Exception e) {
					Throwable cause = e.getCause();
					String errorCode = cause instanceof ServiceException ? ((ServiceException) cause).getErrorCode() : null;
					if (ServiceExceptionCodes.PROBAND_RANDOMIZED_DELETE.equals(errorCode) || ServiceExceptionCodes.INPUT_FIELD_UNIT_IN_USE.equals(errorCode)) {
						// marked before the randomization was locked or before a value was saved with the unit, not a failure:
						sm.jobOutput.println(entityLabel + " ID " + CommonUtil.getEntityId(entity) + " skipped: " + cause.getMessage());
					} else {
						sm.jobOutput.println("error when removing " + entityLabel + " ID " + CommonUtil.getEntityId(entity) + ": " + JobOutput.getErrorStackTrace(e));
						inOut.put("failed", ((Long) inOut.get("failed")) + 1l);
					}
				}
				return true;
			}
		};
		long totalCount = processor.getTotalCount();
		sm.jobOutput.println(totalCount + " " + entityLabel + " entities marked for deletion");
		if (remove) {
			Map<String, Object> passThrough = new HashMap<String, Object>();
			passThrough.put("removed", 0l);
			passThrough.put("failed", 0l);
			if (totalCount > 0l) {
				// all in one page: entities that cannot be removed stay in the result and would shift or repeat smaller pages
				processor.processEach(CommonUtil.safeLongToInt(totalCount), passThrough);
			}
			sm.jobOutput.println((passThrough.get("removed")) + " " + entityLabel + " entities removed");
			if (((Long) passThrough.get("failed")) > 0l) {
				throw new RuntimeException("some " + entityLabel + " entities could not be deleted");
			}
			return ((Long) passThrough.get("removed"));
		}
		return totalCount;
	}

	@Autowired
	private DepartmentDao departmentDao;
	@Autowired
	private ToolsService toolsService;
	@Autowired
	private InventoryService inventoryService;
	@Autowired
	private StaffService staffService;
	@Autowired
	private CourseService courseService;
	@Autowired
	private TrialService trialService;
	@Autowired
	private ProbandService probandService;
	@Autowired
	private MassMailService massMailService;
	@Autowired
	private UserService userService;
	@Autowired
	private InputFieldService inputFieldService;
	@Autowired
	private SearchService searchService;
	@Autowired
	private InventoryDao inventoryDao;
	@Autowired
	private StaffDao staffDao;
	@Autowired
	private CourseDao courseDao;
	@Autowired
	private TrialDao trialDao;
	@Autowired
	private ECRFDao eCRFDao; // varnames must match bean ids in applicationContext.xml
	@Autowired
	private ECRFFieldDao eCRFFieldDao; // varnames must match bean ids in applicationContext.xml
	@Autowired
	private InquiryDao inquiryDao;
	@Autowired
	private ProbandDao probandDao;
	@Autowired
	private MassMailDao massMailDao;
	@Autowired
	private InputFieldDao inputFieldDao;
	@Autowired
	private InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao;
	@Autowired
	private InputFieldUnitDao inputFieldUnitDao;
	@Autowired
	private UserDao userDao;
	@Autowired
	private CriteriaDao criteriaDao;
	@Autowired
	private JournalService journalService;
	private JobOutput jobOutput;

	public ServiceMethods() {
	}

	public void deleteCourse(AuthenticationVO auth, Long id) throws Exception {
		CourseOutVO course = courseService.deleteCourse(auth, id, false, true, null, null, null, null);
		jobOutput.println("course ID " + Long.toString(course.getId()) + " '" + CommonUtil.courseOutVOToString(course) + "' removed");
	}

	public void deleteCriteria(AuthenticationVO auth, Long id) throws Exception {
		CriteriaOutVO criteria = searchService.deleteCriteria(auth, id, false, true, null);
		jobOutput.println("criteria ID " + Long.toString(criteria.getId()) + " '" + CommonUtil.criteriaOutVOToString(criteria) + "' removed");
	}

	public void deleteEcrf(AuthenticationVO auth, Long id) throws Exception {
		ECRFOutVO ecrf = trialService.deleteEcrf(auth, id, false, true, null);
		jobOutput.println("eCRF ID " + Long.toString(ecrf.getId()) + " '" + ecrf.getUniqueName() + "' removed");
	}

	public void deleteEcrfField(AuthenticationVO auth, Long id) throws Exception {
		ECRFFieldOutVO ecrfField = trialService.deleteEcrfField(auth, id, false, true, null);
		jobOutput.println("eCRF field ID " + Long.toString(ecrfField.getId()) + " '" + ecrfField.getUniqueName() + "' removed");
	}

	public void deleteInputField(AuthenticationVO auth, Long id) throws Exception {
		InputFieldOutVO inputField = inputFieldService.deleteInputField(auth, id, false, true, null);
		jobOutput.println("input field ID " + Long.toString(inputField.getId()) + " '" + CommonUtil.inputFieldOutVOToString(inputField) + "' removed");
	}

	public void deleteInquiry(AuthenticationVO auth, Long id) throws Exception {
		InquiryOutVO inquiry = trialService.deleteInquiry(auth, id, false, true, null);
		jobOutput.println("inquiry ID " + Long.toString(inquiry.getId()) + " '" + inquiry.getUniqueName() + "' removed");
	}

	public void deleteInventory(AuthenticationVO auth, Long id) throws Exception {
		InventoryOutVO inventory = inventoryService.deleteInventory(auth, id, false, true, null, null, null, null);
		jobOutput.println("inventory ID " + Long.toString(inventory.getId()) + " '" + CommonUtil.inventoryOutVOToString(inventory) + "' removed");
	}

	public void deleteMassMail(AuthenticationVO auth, Long id) throws Exception {
		MassMailOutVO massMail = massMailService.deleteMassMail(auth, id, false, true, null);
		jobOutput.println("mass mail ID " + Long.toString(massMail.getId()) + " removed");
	}

	public void deleteProband(AuthenticationVO auth, Long id) throws Exception {
		ProbandOutVO proband = probandService.deleteProband(auth, id, false, true, null, null, null, null);
		jobOutput.println("proband ID " + Long.toString(proband.getId()) + " removed");
	}

	public void updateProbandDepartment(AuthenticationVO auth, Long id, String newDepartmentL10nKey, String plainNewDepartmentPassword, String plainOldDepartmentPassword)
			throws Exception {
		ProbandOutVO proband = probandService.updateProbandDepartment(auth, id,
				ExecUtil.departmentL10nKeyToId(newDepartmentL10nKey, departmentDao, jobOutput),
				plainNewDepartmentPassword, plainOldDepartmentPassword);
		jobOutput.println("proband ID " + Long.toString(proband.getId()) + " department changed to '" + newDepartmentL10nKey + "'");
	}

	public long deleteProbands(String departmentL10nKey, Integer limit) throws Exception {
		jobOutput.println("department l10n key: " + departmentL10nKey);
		PSFVO psf = new PSFVO();
		psf.setSortField("id");
		psf.setSortOrder(true);
		if (limit != null && limit >= 0) {
			psf.setFirst(0);
			psf.setPageSize(limit);
			jobOutput.println("limit: " + limit);
		}
		long count = toolsService.deleteProbands(ExecUtil.departmentL10nKeyToId(departmentL10nKey, departmentDao, jobOutput), psf);
		jobOutput.println(count + " probands of " + psf.getRowCount() + " marked for auto-delete removed");
		return count;
	}

	public void deleteSelectionSetValue(AuthenticationVO auth, Long id) throws Exception {
		InputFieldSelectionSetValueOutVO selectionSetValue = inputFieldService.deleteSelectionSetValue(auth, id, false, true, null);
		jobOutput.println("selection set value ID " + Long.toString(selectionSetValue.getId()) + " '" + selectionSetValue.getUniqueName() + "' removed");
	}

	public void deleteUnit(AuthenticationVO auth, Long id) throws Exception {
		InputFieldUnitOutVO unit = inputFieldService.deleteUnit(auth, id, false, true, null);
		jobOutput.println("input field unit ID " + Long.toString(unit.getId()) + " '" + unit.getUniqueName() + "' removed");
	}

	public void deleteStaff(AuthenticationVO auth, Long id) throws Exception {
		StaffOutVO staff = staffService.deleteStaff(auth, id, false, true, null, null, null, null);
		jobOutput.println("person/organisation ID " + Long.toString(staff.getId()) + " '" + CommonUtil.staffOutVOToString(staff) + "' removed");
	}

	public void deleteTrial(AuthenticationVO auth, Long id) throws Exception {
		TrialOutVO trial = trialService.deleteTrial(auth, id, false, true, null);
		jobOutput.println("trial ID " + Long.toString(trial.getId()) + " '" + CommonUtil.trialOutVOToString(trial) + "' removed");
	}

	public void deleteUser(AuthenticationVO auth, Long id) throws Exception {
		UserOutVO user = userService.deleteUser(auth, id, false, true, null, null, null, null);
		jobOutput.println("user ID " + Long.toString(user.getId()) + " '" + CommonUtil.userOutVOToString(user) + "' removed");
	}

	public long exportAuditTrail(AuthenticationVO auth, Long id, String fileName) throws Exception {
		AuditTrailExcelVO result = trialService.exportAuditTrail(auth, id, null, null, null, null);
		if (result != null) {
			long count = 0l;
			StringBuilder sb = new StringBuilder(result.getTrial().getName() + " audit trail (" + result.getAuditTrailRowCount() + ")");
			count += result.getAuditTrailRowCount();
			sb.append(", eCRF progress (" + result.getEcrfProgressRowCount() + ")");
			count += result.getEcrfProgressRowCount();
			Iterator<ECRFFieldStatusQueue> it = result.getEcrfFieldStatusRowCountMap().keySet().iterator();
			while (it.hasNext()) {
				ECRFFieldStatusQueue queue = it.next();
				sb.append(", " + queue.name() + " (" + result.getEcrfFieldStatusRowCountMap().get(queue) + ")");
				count += (Long) result.getEcrfFieldStatusRowCountMap().get(queue);
			}
			jobOutput.println(sb.toString());
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return count;
		} else {
			return 0l;
		}
	}

	public long exportCourseJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportJournal(auth, JournalModule.COURSE_JOURNAL, id);
		if (result != null) {
			jobOutput.println("course ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportCriteriaJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportJournal(auth, JournalModule.CRITERIA_JOURNAL, id);
		if (result != null) {
			jobOutput.println("criteria ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportCriteriaResults(AuthenticationVO auth, Long id, String fileName) throws Exception {
		CriteriaInVO criteria = new CriteriaInVO();
		HashSet<CriterionInVO> criterions = new HashSet<CriterionInVO>();
		ExecUtil.criteriaOutToIn(criteria, criterions, searchService.getCriteria(auth, id));
		SearchResultExcelVO result;
		String type;
		switch (criteria.getModule()) {
			case INVENTORY_DB:
				result = searchService.exportInventory(auth, criteria, criterions, null);
				type = "inventory";
				break;
			case STAFF_DB:
				result = searchService.exportStaff(auth, criteria, criterions, null);
				type = "staff";
				break;
			case COURSE_DB:
				result = searchService.exportCourse(auth, criteria, criterions, null);
				type = "course";
				break;
			case TRIAL_DB:
				result = searchService.exportTrial(auth, criteria, criterions, null);
				type = "trial";
				break;
			case PROBAND_DB:
				result = searchService.exportProband(auth, criteria, criterions, null);
				type = "proband";
				break;
			case INPUT_FIELD_DB:
				result = searchService.exportInputField(auth, criteria, criterions, null);
				type = "inputfield";
				break;
			case USER_DB:
				result = searchService.exportUser(auth, criteria, criterions, null);
				type = "user";
				break;
			case MASS_MAIL_DB:
				result = searchService.exportMassMail(auth, criteria, criterions, null);
				type = "massmail";
				break;
			case DEPARTMENT_DB:
				result = searchService.exportDepartment(auth, criteria, criterions, null);
				type = "department";
				break;
			default:
				result = null;
				type = null;
				throw new IllegalArgumentException("db module '" + criteria.getModule().toString() + "' not supported");
		}
		if (result != null) {
			printCriteriaResult(criteria, result.getCriteria(), result.getRowCount(), type);
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportEcrfJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportEcrfJournal(auth, id);
		if (result != null) {
			jobOutput.println("trial ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	private void writeDocument(String fileName, byte[] documentData, MimeTypeVO contentType, String documentFileName) throws IOException {
		if (!CommonUtil.isEmptyString(fileName)) {
			File file = new java.io.File(fileName);
			jobOutput.println("writing to file '" + file.getCanonicalPath() + "'");
			FileOutputStream stream = new FileOutputStream(file);
			try {
				stream.write(documentData);
			} finally {
				stream.close();
			}
		}
		jobOutput.addEmailAttachment(documentData, contentType, documentFileName);
	}

	public long exportInputFieldJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportJournal(auth, JournalModule.INPUT_FIELD_JOURNAL, id);
		if (result != null) {
			jobOutput.println("input field ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportInventoryJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportJournal(auth, JournalModule.INVENTORY_JOURNAL, id);
		if (result != null) {
			jobOutput.println("inventory ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportMassMailJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportJournal(auth, JournalModule.MASS_MAIL_JOURNAL, id);
		if (result != null) {
			jobOutput.println("mass mail ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportProbandInventoryBookings(AuthenticationVO auth, Long id, String fileName) throws Exception {
		DateInterval range = new DateInterval(
				DateCalc.addInterval(new Date(), ExecSettings.getVariablePeriod(ExecSettingCodes.EXPORT_INVENTORY_BOOKINGS_OFFSET_PERIOD,
						ExecDefaultSettings.EXPORT_INVENTORY_BOOKINGS_OFFSET_PERIOD),
						ExecSettings.getLongNullable(ExecSettingCodes.EXPORT_INVENTORY_BOOKINGS_OFFSET_PERIOD_DAYS,
								ExecDefaultSettings.EXPORT_INVENTORY_BOOKINGS_OFFSET_PERIOD_DAYS)),
				ExecSettings.getRangePeriod(ExecSettingCodes.EXPORT_INVENTORY_BOOKINGS_RANGE_PERIOD,
						ExecDefaultSettings.EXPORT_INVENTORY_BOOKINGS_RANGE_PERIOD));
		jobOutput
				.println("timespan: "
						+ CommonUtil.getDateStartStopString(range.getStart(), range.getStop(),
								new SimpleDateFormat(ExecSettings.getString(ExecSettingCodes.DATETIME_PATTERN, ExecDefaultSettings.DATETIME_PATTERN))));
		InventoryBookingsExcelVO result = inventoryService.exportInventoryBookings(auth, id, null, null, null, range.getStart(), range.getStop(), true, true, null, null, null,
				null);
		if (result != null) {
			if (id != null) {
				jobOutput.println("department ID " + Long.toString(id) + ": " + result.getRowCount() + " inventory bookings");
			} else {
				jobOutput.println(result.getRowCount() + " inventory bookings");
			}
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportVisitScheduleAppointments(AuthenticationVO auth, Long id, String fileName) throws Exception {
		DateInterval range = new DateInterval(
				DateCalc.addInterval(new Date(), ExecSettings.getVariablePeriod(ExecSettingCodes.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OFFSET_PERIOD,
						ExecDefaultSettings.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OFFSET_PERIOD),
						ExecSettings.getLongNullable(ExecSettingCodes.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OFFSET_PERIOD_DAYS,
								ExecDefaultSettings.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OFFSET_PERIOD_DAYS)),
				ExecSettings.getRangePeriod(ExecSettingCodes.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_RANGE_PERIOD,
						ExecDefaultSettings.EXPORT_VISIT_SCHEDULE_APPOINTMENTS_RANGE_PERIOD));
		jobOutput
				.println("timespan: "
						+ CommonUtil.getDateStartStopString(range.getStart(), range.getStop(),
								new SimpleDateFormat(ExecSettings.getString(ExecSettingCodes.DATETIME_PATTERN, ExecDefaultSettings.DATETIME_PATTERN))));
		VisitScheduleExcelVO result = trialService.exportVisitAppointmentSchedule(auth, null, null, id, null, range.getStart(), range.getStop());
		if (result != null) {
			if (id != null) {
				jobOutput.println("department ID " + Long.toString(id) + ": " + result.getRowCount() + " visit schedule appointments");
			} else {
				jobOutput.println(result.getRowCount() + " visit schedule appointments");
			}
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportProbandJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportJournal(auth, JournalModule.PROBAND_JOURNAL, id);
		if (result != null) {
			jobOutput.println("proband ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportProbandList(AuthenticationVO auth, Long id, ProbandListStatusLogLevel logLevel, String fileName) throws Exception {
		ProbandListExcelVO result = trialService.exportProbandList(auth, id, null, logLevel);
		if (result != null) {
			jobOutput.println(result.getTrial().getName() + " " + (result.getLogLevel() != null ? result.getLogLevel().name() : "[full subject list]") + ": "
					+ result.getRowCount() + " probands");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportStaffJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportJournal(auth, JournalModule.STAFF_JOURNAL, id);
		if (result != null) {
			jobOutput.println("staff ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportTrialJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportJournal(auth, JournalModule.TRIAL_JOURNAL, id);
		if (result != null) {
			jobOutput.println("trial ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	public long exportUserJournal(AuthenticationVO auth, Long id, String fileName) throws Exception {
		JournalExcelVO result = journalService.exportJournal(auth, JournalModule.USER_JOURNAL, id);
		if (result != null) {
			jobOutput.println("user ID " + Long.toString(id) + ": " + result.getRowCount() + " journal records");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return result.getRowCount();
		} else {
			return 0l;
		}
	}

	/**
	 * The department of a name key given with -dlk, or null: the deferred deletes of a site job delete the items of that
	 * department only (without, the items marked for deletion of all departments the user may delete).
	 */
	public Long getDepartmentId(String departmentL10nKey) throws Exception {
		return ExecUtil.departmentL10nKeyToId(departmentL10nKey, departmentDao, jobOutput);
	}

	private static SearchParameter[] deferredDeleteParameters(Long departmentId, String departmentPath, SearchParameter... more) {
		ArrayList<SearchParameter> result = new ArrayList<SearchParameter>();
		result.add(new SearchParameter("deferredDelete", true, SearchParameter.EQUAL_COMPARATOR));
		if (departmentId != null) {
			result.add(new SearchParameter(departmentPath, departmentId, SearchParameter.EQUAL_COMPARATOR));
		}
		for (SearchParameter parameter : more) {
			if (parameter != null) {
				result.add(parameter);
			}
		}
		return result.toArray(new SearchParameter[result.size()]);
	}

	public long performAllDeferredDelete(AuthenticationVO auth, Long departmentId, boolean remove) throws Exception {
		long count = 0l;
		try {
			count += performInventoryDeferredDelete(auth, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performStaffDeferredDelete(auth, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performCourseDeferredDelete(auth, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performTrialDeferredDelete(auth, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performInquiryDeferredDelete(auth, null, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performEcrfDeferredDelete(auth, null, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performEcrfFieldDeferredDelete(auth, null, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performProbandDeferredDelete(auth, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performMassMailDeferredDelete(auth, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performUserDeferredDelete(auth, departmentId, remove);
		} catch (AuthorisationException e) {
		}
		if (departmentId != null) {
			// not owned by a department:
			jobOutput.println("input fields, selection set values, input field units and criteria are not deleted for a department");
			return count;
		}
		try {
			count += performInputFieldDeferredDelete(auth, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performSelectionSetValueDeferredDelete(auth, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performUnitDeferredDelete(auth, remove);
		} catch (AuthorisationException e) {
		}
		try {
			count += performCriteriaDeferredDelete(auth, remove);
		} catch (AuthorisationException e) {
		}
		return count;
	}

	public long performCourseDeferredDelete(AuthenticationVO auth, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, courseDao, this, "deleteCourse", "course", deferredDeleteParameters(departmentId, "department.id"));
	}

	public long performCriteriaDeferredDelete(AuthenticationVO auth, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, criteriaDao, this, "deleteCriteria", "criteria");
	}

	public long performEcrfDeferredDelete(AuthenticationVO auth, Long trialId, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, eCRFDao, this, "deleteEcrf", "ecrf", deferredDeleteParameters(departmentId, "trial.department.id",
				trialId != null ? new SearchParameter("trial.id", trialId, SearchParameter.EQUAL_COMPARATOR) : null));
	}

	public long performEcrfFieldDeferredDelete(AuthenticationVO auth, Long trialId, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, eCRFFieldDao, this, "deleteEcrfField", "ecrf field", deferredDeleteParameters(departmentId, "trial.department.id",
				trialId != null ? new SearchParameter("trial.id", trialId, SearchParameter.EQUAL_COMPARATOR) : null));
	}

	public long performInputFieldDeferredDelete(AuthenticationVO auth, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, inputFieldDao, this, "deleteInputField", "input field");
	}

	public long performInquiryDeferredDelete(AuthenticationVO auth, Long trialId, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, inquiryDao, this, "deleteInquiry", "inquiry", deferredDeleteParameters(departmentId, "trial.department.id",
				trialId != null ? new SearchParameter("trial.id", trialId, SearchParameter.EQUAL_COMPARATOR) : null));
	}

	public long performInventoryDeferredDelete(AuthenticationVO auth, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, inventoryDao, this, "deleteInventory", "inventory", deferredDeleteParameters(departmentId, "department.id"));
	}

	public long performMassMailDeferredDelete(AuthenticationVO auth, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, massMailDao, this, "deleteMassMail", "mass mail", deferredDeleteParameters(departmentId, "department.id"));
	}

	public long performProbandDeferredDelete(AuthenticationVO auth, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, probandDao, this, "deleteProband", "proband", deferredDeleteParameters(departmentId, "department.id"));
	}

	public long performSelectionSetValueDeferredDelete(AuthenticationVO auth, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, inputFieldSelectionSetValueDao, this, "deleteSelectionSetValue", "selection set value");
	}

	public long performUnitDeferredDelete(AuthenticationVO auth, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, inputFieldUnitDao, this, "deleteUnit", "input field unit");
	}

	public long performStaffDeferredDelete(AuthenticationVO auth, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, staffDao, this, "deleteStaff", "staff", deferredDeleteParameters(departmentId, "department.id"));
	}

	public long performTrialDeferredDelete(AuthenticationVO auth, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, trialDao, this, "deleteTrial", "trial", deferredDeleteParameters(departmentId, "department.id"));
	}

	public long performUserDeferredDelete(AuthenticationVO auth, Long departmentId, boolean remove) throws Exception {
		return performDeferredDelete(auth, remove, userDao, this, "deleteUser", "user", deferredDeleteParameters(departmentId, "department.id"));
	}

	private void printCriteriaResult(CriteriaInVO criteriaIn, CriteriaInstantVO instantCriteria, long rowCount, String type) {
		jobOutput.println("criteria ID " + Long.toString(criteriaIn.getId()) + " '" + criteriaIn.getLabel() + "' returned " + rowCount + " " + type + " items:\n"
				+ (CommonUtil.isEmptyString(instantCriteria.getCriterionExpression()) ? "<no criterions>" : instantCriteria.getCriterionExpression()));
	}

	public long renderCourseParticipantListPDFs(AuthenticationVO auth, Long id, String fileName) throws Exception {
		CriteriaInVO criteria = new CriteriaInVO();
		HashSet<CriterionInVO> criterions = new HashSet<CriterionInVO>();
		ExecUtil.criteriaOutToIn(criteria, criterions, checkCriteriaDbModule(searchService.getCriteria(auth, id), DBModule.COURSE_DB));
		CourseParticipantListPDFVO result = searchService.renderCourseParticipantListPDFs(auth, criteria, criterions, null);
		if (result != null) {
			long rowCount = result.getCourses().size();
			printCriteriaResult(criteria, result.getCriteria(), rowCount, "course");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return rowCount;
		} else {
			return 0l;
		}
	}

	public long renderCvPDFs(AuthenticationVO auth, Long id, String fileName) throws Exception {
		CriteriaInVO criteria = new CriteriaInVO();
		HashSet<CriterionInVO> criterions = new HashSet<CriterionInVO>();
		ExecUtil.criteriaOutToIn(criteria, criterions, checkCriteriaDbModule(searchService.getCriteria(auth, id), DBModule.STAFF_DB));
		CvPDFVO result = searchService.renderCvPDFs(auth, criteria, criterions, null);
		if (result != null) {
			long rowCount = result.getStafves().size();
			printCriteriaResult(criteria, result.getCriteria(), rowCount, "staff");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return rowCount;
		} else {
			return 0l;
		}
	}

	public long renderEcrfPDFs(AuthenticationVO auth, Long id, String fileName) throws Exception {
		ECRFPDFVO result = trialService.renderEcrfs(auth, id, null, null, null, null, null, null, null, null, null, null, false);
		if (result != null) {
			long ecrfCount = result.getStatusEntries().size();
			jobOutput.println("trial ID " + Long.toString(id) + ": " + ecrfCount + " eCRF(s)");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return ecrfCount;
		} else {
			return 0l;
		}
	}

	public long renderDoneEcrfPDFs(AuthenticationVO auth, Long id, String fileName) throws Exception {
		ECRFPDFVO result = trialService.renderEcrfs(auth, id, null, null, null, null, null, null, true, null, null, null, false);
		if (result != null) {
			long ecrfCount = result.getStatusEntries().size();
			jobOutput.println("trial ID " + Long.toString(id) + ": " + ecrfCount + " done eCRF(s)");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return ecrfCount;
		} else {
			return 0l;
		}
	}

	public long renderProbandLetterPDFs(AuthenticationVO auth, Long id, String fileName) throws Exception {
		CriteriaInVO criteria = new CriteriaInVO();
		HashSet<CriterionInVO> criterions = new HashSet<CriterionInVO>();
		ExecUtil.criteriaOutToIn(criteria, criterions, checkCriteriaDbModule(searchService.getCriteria(auth, id), DBModule.STAFF_DB));
		ProbandLetterPDFVO result = searchService.renderProbandLetterPDFs(auth, criteria, criterions, null);
		if (result != null) {
			long rowCount = result.getProbands().size();
			printCriteriaResult(criteria, result.getCriteria(), rowCount, "proband");
			writeDocument(fileName, result.getDocumentDatas(), result.getContentType(), result.getFileName());
			return rowCount;
		} else {
			return 0l;
		}
	}

	public void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}

	/**
	 * Validates the pending eCRFs of a trial, or of all trials of the user's department without a trial ID (site job). A trial
	 * whose eCRFs cannot be validated (e.g. locked) is reported, the other trials are still validated.
	 */
	public int validatePendingTrialEcrfs(AuthenticationVO auth, Long id) throws Exception {
		if (id != null) {
			return validatePendingEcrfsOfTrial(auth, id);
		}
		UserOutVO user = toolsService.getAuthenticatedUser(auth);
		Collection<TrialOutVO> trials = trialService.getTrialList(auth, null, user.getDepartment().getId(), null);
		jobOutput.println("department " + user.getDepartment().getName() + ": " + trials.size() + " trials");
		int count = 0;
		int failed = 0;
		Iterator<TrialOutVO> trialsIt = trials.iterator();
		while (trialsIt.hasNext()) {
			TrialOutVO trial = trialsIt.next();
			try {
				count += validatePendingEcrfsOfTrial(auth, trial.getId());
			} catch (ServiceException | AuthorisationException e) {
				failed++;
				jobOutput.println("trial ID " + Long.toString(trial.getId()) + " (" + trial.getName() + "): " + e.getMessage());
			}
		}
		jobOutput.println(count + " eCRFs pending for validation in " + trials.size() + " trials" + (failed > 0 ? ", " + failed + " trials not validated" : ""));
		return count;
	}

	private int validatePendingEcrfsOfTrial(AuthenticationVO auth, Long id) throws Exception {
		Collection<ECRFStatusEntryVO> statusEntries = trialService.validatePendingEcrfs(auth, id, null, null, null, null);
		jobOutput.println("trial ID " + Long.toString(id) + ": " + statusEntries.size() + " eCRFs pending for validation");
		Iterator<ECRFStatusEntryVO> it = statusEntries.iterator();
		while (it.hasNext()) {
			ECRFStatusEntryVO statusEntry = it.next();
			jobOutput.println("proband ID " + Long.toString(statusEntry.getListEntry().getProband().getId()) + " / "
					+ ECRFDaoImpl.getUniqueEcrfName(statusEntry.getEcrf(), statusEntry.getVisit(), statusEntry.getRepeatIndex()) + ": "
					+ statusEntry.getValidationResponseMsg());
		}
		return statusEntries.size();
	}
}
