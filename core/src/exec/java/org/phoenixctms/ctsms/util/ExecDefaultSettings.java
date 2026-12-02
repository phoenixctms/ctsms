package org.phoenixctms.ctsms.util;

import java.util.ArrayList;

import org.phoenixctms.ctsms.enumeration.RangePeriod;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;

public class ExecDefaultSettings {

	public final static String DEFAULT_ENCODING = "UTF-8";
	public final static String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
	public final static String DATE_PATTERN = "yyyy-MM-dd";
	public final static String TIME_PATTERN = "HH:mm:ss";
	public static final String DBTOOL_LOCK_FILE_NAME = null;
	public static final String DATA_PROVIDER_CLASS = null;
	public static final ArrayList<String> DATA_PROVIDER_SOURCE_FILES = null;
	public static final VariablePeriod EXPORT_INVENTORY_BOOKINGS_OFFSET_PERIOD = VariablePeriod.EXPLICIT;
	public static final long EXPORT_INVENTORY_BOOKINGS_OFFSET_PERIOD_DAYS = 0l;
	public static final RangePeriod EXPORT_INVENTORY_BOOKINGS_RANGE_PERIOD = RangePeriod.DAY;
	public static final VariablePeriod EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OFFSET_PERIOD = VariablePeriod.EXPLICIT;
	public static final long EXPORT_VISIT_SCHEDULE_APPOINTMENTS_OFFSET_PERIOD_DAYS = 0l;
	public static final RangePeriod EXPORT_VISIT_SCHEDULE_APPOINTMENTS_RANGE_PERIOD = RangePeriod.DAY;
	public static final String USER_VISIBLE_INVENTORY_TAB_LIST_PRESET = null;
	public static final String USER_VISIBLE_STAFF_TAB_LIST_PRESET = null;
	public static final String USER_VISIBLE_COURSE_TAB_LIST_PRESET = null;
	public static final String USER_VISIBLE_TRIAL_TAB_LIST_PRESET = null;
	public static final String USER_VISIBLE_INPUT_FIELD_TAB_LIST_PRESET = null;
	public static final String USER_VISIBLE_PROBAND_TAB_LIST_PRESET = null;
	public static final String USER_VISIBLE_MASS_MAIL_TAB_LIST_PRESET = null;
	public static final String USER_VISIBLE_DEPARTMENT_TAB_LIST_PRESET = null;
	public static final String USER_VISIBLE_USER_TAB_LIST_PRESET = null;
	public static final int HASH_REINDEX_THREADS = Math.min(4, Runtime.getRuntime().availableProcessors());

	private ExecDefaultSettings() {
	}
}
