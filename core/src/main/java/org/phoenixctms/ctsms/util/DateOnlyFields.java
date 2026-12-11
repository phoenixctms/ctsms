package org.phoenixctms.ctsms.util;

import java.util.HashMap;
import java.util.HashSet;

import org.phoenixctms.ctsms.vo.AspVO;
import org.phoenixctms.ctsms.vo.CalendarWeekVO;
import org.phoenixctms.ctsms.vo.CourseInVO;
import org.phoenixctms.ctsms.vo.CourseOutVO;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.phoenixctms.ctsms.vo.CriterionOutVO;
import org.phoenixctms.ctsms.vo.CvPositionInVO;
import org.phoenixctms.ctsms.vo.CvPositionOutVO;
import org.phoenixctms.ctsms.vo.CvPositionPDFVO;
import org.phoenixctms.ctsms.vo.DateCountVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusTrendVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueInVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueJsonVO;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.HolidayVO;
import org.phoenixctms.ctsms.vo.InputFieldInVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldValueVO;
import org.phoenixctms.ctsms.vo.InquiryValueInVO;
import org.phoenixctms.ctsms.vo.InquiryValueJsonVO;
import org.phoenixctms.ctsms.vo.InquiryValueOutVO;
import org.phoenixctms.ctsms.vo.JournalActivityCountVO;
import org.phoenixctms.ctsms.vo.MaintenanceScheduleItemInVO;
import org.phoenixctms.ctsms.vo.MaintenanceScheduleItemOutVO;
import org.phoenixctms.ctsms.vo.NotificationVO;
import org.phoenixctms.ctsms.vo.ProbandInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueJsonVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueOutVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.StaffInVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.TimelineEventInVO;
import org.phoenixctms.ctsms.vo.TimelineEventOutVO;
import org.phoenixctms.ctsms.vo.TrialInVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;

/**
 * VO properties holding date-only values (calendar days): DATE columns and days computed by the services.
 * Exports and mails format them as dates and never convert them to the user's time zone. All other
 * java.util.Date properties are timestamps, also when their time happens to be 00:00.
 * Add new date-only properties (DATE columns in the model) here.
 */
public final class DateOnlyFields {

	private final static HashMap<Class, HashSet<String>> DATE_ONLY_FIELD_MAP = new HashMap<Class, HashSet<String>>();
	static {
		addDateOnlyFields(AspVO.class, "registrationDate");
		addDateOnlyFields(CalendarWeekVO.class, "date");
		addDateOnlyFields(CourseInVO.class, "start", "stop");
		addDateOnlyFields(CourseOutVO.class, "start", "stop", "expiration");
		addDateOnlyFields(CriterionInVO.class, "dateValue");
		addDateOnlyFields(CriterionInstantVO.class, "dateValue");
		addDateOnlyFields(CriterionOutVO.class, "dateValue");
		addDateOnlyFields(CvPositionInVO.class, "start", "stop");
		addDateOnlyFields(CvPositionOutVO.class, "start", "stop");
		addDateOnlyFields(CvPositionPDFVO.class, "start", "stop");
		addDateOnlyFields(DateCountVO.class, "date");
		addDateOnlyFields(ECRFFieldStatusTrendVO.class, "week");
		addDateOnlyFields(ECRFFieldValueInVO.class, "dateValue");
		addDateOnlyFields(ECRFFieldValueJsonVO.class, "dateValue");
		addDateOnlyFields(ECRFFieldValueOutVO.class, "dateValue");
		addDateOnlyFields(HolidayVO.class, "date");
		addDateOnlyFields(InputFieldInVO.class, "datePreset", "minDate", "maxDate");
		addDateOnlyFields(InputFieldOutVO.class, "datePreset", "minDate", "maxDate");
		addDateOnlyFields(InputFieldValueVO.class, "dateValue");
		addDateOnlyFields(InquiryValueInVO.class, "dateValue");
		addDateOnlyFields(InquiryValueJsonVO.class, "dateValue");
		addDateOnlyFields(InquiryValueOutVO.class, "dateValue");
		addDateOnlyFields(JournalActivityCountVO.class, "day");
		addDateOnlyFields(MaintenanceScheduleItemInVO.class, "date");
		addDateOnlyFields(MaintenanceScheduleItemOutVO.class, "date", "nextRecurrence", "reminderStart");
		addDateOnlyFields(NotificationVO.class, "date");
		addDateOnlyFields(ProbandInVO.class, "dateOfBirth");
		addDateOnlyFields(ProbandListEntryTagValueInVO.class, "dateValue");
		addDateOnlyFields(ProbandListEntryTagValueJsonVO.class, "dateValue");
		addDateOnlyFields(ProbandListEntryTagValueOutVO.class, "dateValue");
		addDateOnlyFields(ProbandOutVO.class, "dateOfBirth", "autoDeleteDeadline");
		addDateOnlyFields(StaffInVO.class, "dateOfBirth");
		addDateOnlyFields(StaffOutVO.class, "dateOfBirth");
		addDateOnlyFields(TimelineEventInVO.class, "start", "stop");
		addDateOnlyFields(TimelineEventOutVO.class, "start", "stop", "reminderStart");
		addDateOnlyFields(TrialInVO.class, "recruitmentStart", "recruitmentEnd");
		addDateOnlyFields(TrialOutVO.class, "recruitmentStart", "recruitmentEnd");
	}

	private static void addDateOnlyFields(Class vo, String... fieldNames) {
		HashSet<String> fields = DATE_ONLY_FIELD_MAP.get(vo);
		if (fields == null) {
			fields = new HashSet<String>();
			DATE_ONLY_FIELD_MAP.put(vo, fields);
		}
		for (int i = 0; i < fieldNames.length; i++) {
			fields.add(fieldNames[i].toLowerCase());
		}
	}

	/**
	 * @param fieldName case-insensitive, as field names of exports can be transformed to lower case
	 */
	public static boolean isDateOnly(Class vo, String fieldName) {
		if (fieldName != null) {
			while (vo != null) {
				HashSet<String> fields = DATE_ONLY_FIELD_MAP.get(vo);
				if (fields != null && fields.contains(fieldName.toLowerCase())) {
					return true;
				}
				vo = vo.getSuperclass();
			}
		}
		return false;
	}

	private DateOnlyFields() {
	}
}
