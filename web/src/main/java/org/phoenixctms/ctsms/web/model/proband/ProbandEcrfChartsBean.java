package org.phoenixctms.ctsms.web.model.proband;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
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
import java.util.Map.Entry;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.ECRFChartType;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.enumeration.PositionMovement;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.EcrfChartDefinition;
import org.phoenixctms.ctsms.util.EcrfChartDefinition.LinePer;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.vo.ECRFChartInVO;
import org.phoenixctms.ctsms.vo.ECRFChartOutVO;
import org.phoenixctms.ctsms.vo.ECRFFieldChartValueVO;
import org.phoenixctms.ctsms.vo.ECRFFieldOutVO;
import org.phoenixctms.ctsms.vo.ECRFOutVO;
import org.phoenixctms.ctsms.vo.ProbandGroupOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.web.model.CartesianChartModel;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.DateUtil;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.extensions.model.timeline.TimelineEvent;
import org.primefaces.extensions.model.timeline.TimelineModel;
import org.primefaces.model.chart.ChartSeries;

/**
 * The eCRF charts of a proband: the charts are defined per trial (ECRFChart) and drawn with the eCRF values of the selected
 * trial participation of the proband, as a timeline (start/stop date fields) or as a line chart (value fields over a date field).
 */
@ManagedBean
@ViewScoped
public class ProbandEcrfChartsBean extends ManagedBeanBase {

	/**
	 * A chart with the values of the selected trial participation.
	 */
	public static class Chart {

		private ECRFChartOutVO vo;
		private String message;
		private TimelineModel timelineModel;
		private Date rangeStart;
		private Date rangeEnd;
		private CartesianChartModel lineModel;
		private ArrayList<Color> seriesColors = new ArrayList<Color>();
		private Double minY;
		private Double maxY;
		private String yAxisLabel;
		private boolean decimal;
		private boolean days = true;
		private boolean timeOfDay = true;
		private boolean collapsed;

		private Chart(ECRFChartOutVO vo) {
			this.vo = vo;
		}

		/**
		 * A collapsed chart shows its title and buttons only.
		 */
		public boolean isCollapsed() {
			return collapsed;
		}

		public CartesianChartModel getLineModel() {
			return lineModel;
		}

		public Double getMaxY() {
			return maxY;
		}

		public String getMessage() {
			return message;
		}

		public Double getMinY() {
			return minY;
		}

		public Date getRangeEnd() {
			return rangeEnd;
		}

		public Date getRangeStart() {
			return rangeStart;
		}

		public String getSeriesColors() {
			return WebUtil.getSeriesColors(seriesColors);
		}

		/**
		 * The unit of the values.
		 */
		public String getUnitLabel() {
			return yAxisLabel;
		}

		public TimelineModel getTimelineModel() {
			return timelineModel;
		}

		public ECRFChartOutVO getVo() {
			return vo;
		}

		/**
		 * Values with decimal places: the y axis then shows decimal places too.
		 */
		public boolean isDecimal() {
			return decimal;
		}

		/**
		 * Style classes read by the line chart widget: the y axis with decimal places, the x axis with the time (points
		 * within a day) or with the time only (points without a date).
		 */
		public String getStyleClass() {
			StringBuilder result = new StringBuilder("ctsms-chart");
			if (decimal) {
				result.append(" ctsms-chart-decimal");
			}
			if (timeOfDay) {
				result.append(" ctsms-chart-time");
			} else if (!days) {
				result.append(" ctsms-chart-datetime");
			}
			return result.toString();
		}

		public boolean isLine() {
			return !collapsed && message == null && lineModel != null;
		}

		public boolean isTimeline() {
			return !collapsed && message == null && timelineModel != null;
		}

		private void setRange(Date first, Date last, long marginDivisor) {
			long span = last.getTime() - first.getTime();
			long margin = span == 0l ? RANGE_SINGLE_MARGIN_MILLIS : Math.max(span / marginDivisor, RANGE_MIN_MARGIN_MILLIS);
			rangeStart = new Date(first.getTime() - margin);
			rangeEnd = new Date(last.getTime() + margin);
		}
	}

	/**
	 * What a bar of the timeline shows.
	 */
	public static class ChartEvent {

		private String label;
		private String tooltip;

		private ChartEvent(String label, String tooltip) {
			this.label = label;
			this.tooltip = tooltip;
		}

		public String getLabel() {
			return label;
		}

		public String getTooltip() {
			return tooltip;
		}
	}

	/**
	 * A point in time of an eCRF value: a timestamp is an instant, a date (with or without a time field) is a wall clock time
	 * that is shown as it was entered, whatever the time zone of the user is. A wall clock time is kept as that time in
	 * UTC, which has no daylight saving time: every entered time of day exists there.
	 */
	private static class Moment {

		private Date date;
		private boolean instant;
		private boolean day;
		private boolean timeOfDay;

		private Moment(Date date, boolean instant, boolean day, boolean timeOfDay) {
			this.date = date;
			this.instant = instant;
			this.day = day;
			this.timeOfDay = timeOfDay;
		}

		/**
		 * The date the browser shows at the entered day and time.
		 */
		private Date getClientDate() {
			return getClientDate(0);
		}

		/**
		 * The date the browser shows at the entered time, the given number of days after the entered day.
		 */
		private Date getClientDate(int days) {
			if (instant) {
				return days != 0 ? DateUtil.addDayMinuteDelta(date, days, 0) : date;
			}
			GregorianCalendar cal = new GregorianCalendar(WALL_CLOCK_TIME_ZONE);
			cal.setTime(date);
			cal.add(Calendar.DATE, days);
			return DateCalc.convertTimezone(cal.getTime(), DateUtil.getClientTimeZone(), WALL_CLOCK_TIME_ZONE);
		}

		private String getJqPlotDate() {
			if (instant) {
				return DateUtil.getJqPlotJsDateFormat().format(date);
			}
			SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.JQPLOT_JS_DATE_PATTERN);
			dateFormat.setTimeZone(WALL_CLOCK_TIME_ZONE);
			return dateFormat.format(date);
		}
	}

	/**
	 * A point of a line: the x value as the renderer writes it, the y value. Used as the key of the series data, which is
	 * a map: every point is its own key, so two values at the same date are both drawn. The points of a line are sorted
	 * by the entered date (not by the date in the time zone of the browser, where a time of day may not exist).
	 */
	private static class Point {

		private Date date;
		private String x;
		private Number y;

		private Point(Date date, String x, Number y) {
			this.date = date;
			this.x = x;
			this.y = y;
		}

		@Override
		public String toString() {
			return x;
		}
	}

	private final static TimeZone WALL_CLOCK_TIME_ZONE = TimeZone.getTimeZone("UTC");
	private final static Comparator<Point> POINT_DATE_COMPARATOR = new Comparator<Point>() {

		@Override
		public int compare(Point a, Point b) {
			return a.date.compareTo(b.date);
		}
	};

	private final static long RANGE_SINGLE_MARGIN_MILLIS = 12l * 60l * 60l * 1000l;
	private final static long RANGE_MIN_MARGIN_MILLIS = 60l * 1000l;
	private final static long LINE_RANGE_MARGIN_DIVISOR = 20l;
	private final static long TIMELINE_RANGE_MARGIN_DIVISOR = 8l;
	// the line chart widget draws seven ticks at its height (see .ctsms-chart)
	private final static double Y_AXIS_INTERVALS = 6.0d;
	private final static double Y_AXIS_EPSILON = 1.0e-6d;
	private final static double[] Y_AXIS_STEP_FACTORS = { 1.0d, 1.5d, 2.0d, 2.5d, 3.0d, 4.0d, 5.0d, 6.0d, 8.0d, 10.0d, 20.0d };
	private final static Color[] SERIES_COLORS = { Color.STEELBLUE, Color.DARKORANGE, Color.SEAGREEN, Color.CRIMSON, Color.MEDIUMPURPLE, Color.GOLDENROD, Color.TEAL,
			Color.SADDLEBROWN };
	private final static InputFieldType[] DATE_FIELD_TYPES = { InputFieldType.DATE, InputFieldType.TIMESTAMP };
	private final static InputFieldType[] TIME_FIELD_TYPES = { InputFieldType.TIME, InputFieldType.SINGLE_LINE_TEXT };
	private final static Pattern TIME_OF_DAY_REGEXP = Pattern.compile("^\\s*(\\d{1,2})[:.](\\d{2})(?:[:.](\\d{2}))?\\s*$");
	private final static InputFieldType[] VALUE_FIELD_TYPES = { InputFieldType.INTEGER, InputFieldType.FLOAT };
	private final static InputFieldType[] LABEL_FIELD_TYPES = { InputFieldType.SINGLE_LINE_TEXT, InputFieldType.MULTI_LINE_TEXT, InputFieldType.AUTOCOMPLETE,
			InputFieldType.SELECT_ONE_DROPDOWN, InputFieldType.SELECT_ONE_RADIO_H, InputFieldType.SELECT_ONE_RADIO_V, InputFieldType.SELECT_MANY_H, InputFieldType.SELECT_MANY_V,
			InputFieldType.INTEGER, InputFieldType.FLOAT };

	/**
	 * The title shown in the eCRF, or the name of the input field.
	 */
	private static String getFieldTitle(ECRFFieldOutVO ecrfField) {
		if (!CommonUtil.isEmptyString(ecrfField.getTitle())) {
			return ecrfField.getTitle();
		} else if (!CommonUtil.isEmptyString(ecrfField.getField().getTitle())) {
			return ecrfField.getField().getTitle();
		}
		return ecrfField.getField().getName();
	}

	private static String getKey(Long visitId, Long repeatIndex, Long index) {
		return visitId + ":" + repeatIndex + ":" + index;
	}

	private static String getLabel(ECRFFieldChartValueVO value) {
		if (value != null) {
			if (!CommonUtil.isEmptyString(value.getSelectionValueNames())) {
				return value.getSelectionValueNames();
			} else if (!CommonUtil.isEmptyString(value.getTextValue())) {
				return CommonUtil.appendUnit(value.getTextValue(), value.getUnitName());
			} else if (value.getFloatValue() != null) {
				return CommonUtil.appendUnit(value.getFloatValue().toString(), value.getUnitName());
			} else if (value.getLongValue() != null) {
				return CommonUtil.appendUnit(value.getLongValue().toString(), value.getUnitName());
			}
		}
		return null;
	}

	/**
	 * Without a date, the time of day is put on the first day of the epoch: such a chart shows the course of a day.
	 */
	private static Moment getMoment(ECRFFieldChartValueVO date, ECRFFieldChartValueVO time, LinkedHashMap<Long, ECRFFieldOutVO> ecrfFields) {
		int[] timeOfDay = getTimeOfDay(time);
		if (date != null) {
			if (date.getTimestampValue() != null) {
				// a timestamp is an instant only if its field is entered in the time zone of the user
				if (ecrfFields.get(date.getEcrfFieldId()).getField().isUserTimeZone()) {
					return new Moment(date.getTimestampValue(), true, false, false);
				}
				return new Moment(getWallClock(date.getTimestampValue()), false, false, false);
			} else if (date.getDateValue() != null) {
				if (timeOfDay != null) {
					return new Moment(setTimeOfDay(getWallClock(date.getDateValue()), timeOfDay), false, false, false);
				}
				return new Moment(getWallClock(date.getDateValue()), false, true, false);
			}
		} else if (timeOfDay != null) {
			return new Moment(setTimeOfDay(new Date(0l), timeOfDay), false, false, true);
		}
		return null;
	}

	/**
	 * Hours, minutes and seconds of a time field, or of a text field with a time like "9:15" or "09.15".
	 */
	private static int[] getTimeOfDay(ECRFFieldChartValueVO time) {
		if (time != null) {
			if (time.getTimeValue() != null) {
				GregorianCalendar cal = new GregorianCalendar();
				cal.setTime(time.getTimeValue());
				return new int[] { cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND) };
			} else if (time.getTextValue() != null) {
				Matcher matcher = TIME_OF_DAY_REGEXP.matcher(time.getTextValue());
				if (matcher.find()) {
					int hours = Integer.parseInt(matcher.group(1));
					int minutes = Integer.parseInt(matcher.group(2));
					int seconds = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 0;
					if (hours < 24 && minutes < 60 && seconds < 60) {
						return new int[] { hours, minutes, seconds };
					}
				}
			}
		}
		return null;
	}

	/**
	 * The day and time of a date of the system time zone, as the same day and time in the time zone of wall clock times.
	 */
	private static Date getWallClock(Date date) {
		return DateCalc.convertTimezone(date, WALL_CLOCK_TIME_ZONE, TimeZone.getDefault());
	}

	private static Date setTimeOfDay(Date day, int[] timeOfDay) {
		GregorianCalendar result = new GregorianCalendar(WALL_CLOCK_TIME_ZONE);
		result.setTime(day);
		result.set(Calendar.HOUR_OF_DAY, timeOfDay[0]);
		result.set(Calendar.MINUTE, timeOfDay[1]);
		result.set(Calendar.SECOND, timeOfDay[2]);
		result.set(Calendar.MILLISECOND, 0);
		return result.getTime();
	}

	private static String getPosition(ECRFFieldChartValueVO value) {
		StringBuilder result = new StringBuilder();
		if (value.getVisitToken() != null) {
			result.append(Messages.getMessage(MessageCodes.ECRF_CHART_VISIT_LABEL, value.getVisitToken()));
		}
		if (value.getRepeatIndex() != null) {
			if (result.length() > 0) {
				result.append(", ");
			}
			result.append(Messages.getMessage(MessageCodes.ECRF_CHART_FORM_LABEL, Long.toString(value.getRepeatIndex() + 1l)));
		}
		if (value.getIndex() != null) {
			if (result.length() > 0) {
				result.append(", ");
			}
			result.append(Messages.getMessage(MessageCodes.ECRF_CHART_INDEX_LABEL, Long.toString(value.getIndex() + 1l)));
		}
		return result.toString();
	}

	private static boolean isType(ECRFFieldOutVO ecrfField, InputFieldType[] types) {
		InputFieldType type = ecrfField.getField().getFieldType().getType();
		for (int i = 0; i < types.length; i++) {
			if (types[i].equals(type)) {
				return true;
			}
		}
		return false;
	}

	private Long probandId;
	private Long listEntryId;
	private LinkedHashMap<Long, ProbandListEntryOutVO> listEntryMap;
	private ArrayList<SelectItem> listEntries;
	private ArrayList<Chart> charts;
	// kept while the page is open, so charts stay collapsed when the list is read again
	private HashSet<Long> collapsedChartIds;
	private HashMap<Long, LinkedHashMap<Long, ECRFFieldOutVO>> ecrfFieldCache;
	private HashMap<Long, String> ecrfFieldErrors;
	private HashSet<Long> ecrfIds;
	private boolean ecrfsLoaded;
	private boolean listEntriesLoaded;
	private ECRFChartInVO in;
	private ECRFChartOutVO out;
	private EcrfChartDefinition definition;
	private ArrayList<SelectItem> ecrfs;
	private ArrayList<SelectItem> dateFields;
	private ArrayList<SelectItem> timeFields;
	private ArrayList<SelectItem> valueFields;
	private ArrayList<SelectItem> labelFields;

	public ProbandEcrfChartsBean() {
		super();
		listEntryMap = new LinkedHashMap<Long, ProbandListEntryOutVO>();
		listEntries = new ArrayList<SelectItem>();
		charts = new ArrayList<Chart>();
		collapsedChartIds = new HashSet<Long>();
		ecrfFieldCache = new HashMap<Long, LinkedHashMap<Long, ECRFFieldOutVO>>();
		ecrfFieldErrors = new HashMap<Long, String>();
		ecrfIds = new HashSet<Long>();
		ecrfs = new ArrayList<SelectItem>();
		dateFields = new ArrayList<SelectItem>();
		timeFields = new ArrayList<SelectItem>();
		valueFields = new ArrayList<SelectItem>();
		labelFields = new ArrayList<SelectItem>();
	}

	@Override
	public String addAction() {
		ECRFChartInVO backup = new ECRFChartInVO(in);
		in.setId(null);
		in.setVersion(null);
		in.setDefinition(definition.toJson());
		try {
			out = WebUtil.getServiceLocator().getTrialService().addEcrfChart(WebUtil.getAuthentication(), in);
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.ADD_OPERATION_SUCCESSFUL);
			return ADD_OUTCOME;
		} catch (ServiceException | IllegalArgumentException | AuthorisationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	@Override
	protected String changeAction(Long id) {
		if (id == null || !id.equals(probandId)) {
			listEntryId = null;
		}
		probandId = id;
		out = null;
		loadListEntries();
		initIn();
		initSets();
		return CHANGE_OUTCOME;
	}

	private Chart createChart(ECRFChartOutVO vo) {
		Chart chart = new Chart(vo);
		chart.collapsed = collapsedChartIds.contains(vo.getId());
		EcrfChartDefinition chartDefinition;
		LinkedHashMap<Long, ECRFFieldOutVO> ecrfFields;
		try {
			chartDefinition = EcrfChartDefinition.fromJson(vo.getDefinition());
			ecrfFields = getEcrfFields(chartDefinition.getEcrfId());
		} catch (RuntimeException e) {
			chartDefinition = null;
			ecrfFields = null;
		}
		if (chartDefinition != null && ecrfFieldErrors.containsKey(chartDefinition.getEcrfId())) {
			chart.message = ecrfFieldErrors.get(chartDefinition.getEcrfId());
			return chart;
		}
		if (chartDefinition == null || ecrfFields == null || !ecrfFields.keySet().containsAll(chartDefinition.getFieldIds())) {
			chart.message = Messages.getString(MessageCodes.ECRF_CHART_DEFINITION_OUTDATED);
			return chart;
		}
		// the values by eCRF field, then by visit, form and index
		HashMap<Long, LinkedHashMap<String, ECRFFieldChartValueVO>> values = new HashMap<Long, LinkedHashMap<String, ECRFFieldChartValueVO>>();
		try {
			Iterator<ECRFFieldChartValueVO> it = WebUtil.getServiceLocator().getTrialService()
					.getEcrfFieldChartValues(WebUtil.getAuthentication(), listEntryId, chartDefinition.getFieldIds()).iterator();
			while (it.hasNext()) {
				ECRFFieldChartValueVO value = it.next();
				LinkedHashMap<String, ECRFFieldChartValueVO> fieldValues = values.get(value.getEcrfFieldId());
				if (fieldValues == null) {
					fieldValues = new LinkedHashMap<String, ECRFFieldChartValueVO>();
					values.put(value.getEcrfFieldId(), fieldValues);
				}
				fieldValues.put(getKey(value.getVisitId(), value.getRepeatIndex(), value.getIndex()), value);
			}
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			chart.message = e.getMessage();
			return chart;
		} catch (AuthenticationException e) {
			chart.message = e.getMessage();
			WebUtil.publishException(e);
			return chart;
		}
		if (ECRFChartType.TIMELINE.equals(vo.getType())) {
			loadTimeline(chart, chartDefinition, values, ecrfFields);
		} else {
			loadLines(chart, chartDefinition, values, ecrfFields);
		}
		if (chart.rangeStart == null) {
			chart.message = Messages.getString(MessageCodes.ECRF_CHART_NO_VALUES);
		}
		return chart;
	}

	@Override
	public String deleteAction() {
		return deleteAction(in.getId());
	}

	@Override
	public String deleteAction(Long id) {
		try {
			WebUtil.getServiceLocator().getTrialService().deleteEcrfChart(WebUtil.getAuthentication(), id);
			out = null;
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.DELETE_OPERATION_SUCCESSFUL);
			return DELETE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	public ArrayList<Chart> getCharts() {
		return charts;
	}

	public ArrayList<SelectItem> getDateFields() {
		return dateFields;
	}

	public EcrfChartDefinition getDefinition() {
		return definition;
	}

	/**
	 * The eCRF fields of an eCRF of the trial by id, null if the trial has no such eCRF (any more) or if they could not
	 * be read (see ecrfFieldErrors).
	 */
	private LinkedHashMap<Long, ECRFFieldOutVO> getEcrfFields(Long ecrfId) {
		if (ecrfId == null || getTrialId() == null) {
			return null;
		}
		if (ecrfsLoaded && !ecrfIds.contains(ecrfId)) {
			return null;
		}
		if (!ecrfFieldCache.containsKey(ecrfId)) {
			LinkedHashMap<Long, ECRFFieldOutVO> ecrfFields = null;
			try {
				Collection<ECRFFieldOutVO> ecrfFieldVOs = WebUtil.getServiceLocator().getTrialService()
						.getEcrfFieldList(WebUtil.getAuthentication(), getTrialId(), ecrfId, true, null);
				ecrfFields = new LinkedHashMap<Long, ECRFFieldOutVO>();
				Iterator<ECRFFieldOutVO> it = ecrfFieldVOs.iterator();
				while (it.hasNext()) {
					ECRFFieldOutVO ecrfField = it.next();
					ecrfFields.put(ecrfField.getId(), ecrfField);
				}
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				ecrfFields = null;
				ecrfFieldErrors.put(ecrfId, e.getMessage());
			} catch (AuthenticationException e) {
				ecrfFields = null;
				ecrfFieldErrors.put(ecrfId, e.getMessage());
				WebUtil.publishException(e);
			}
			ecrfFieldCache.put(ecrfId, ecrfFields);
		}
		return ecrfFieldCache.get(ecrfId);
	}

	public ArrayList<SelectItem> getEcrfs() {
		return ecrfs;
	}

	public ECRFChartInVO getIn() {
		return in;
	}

	public ArrayList<SelectItem> getLabelFields() {
		return labelFields;
	}

	public String getLinePer() {
		return definition.getLinePer().name();
	}

	public ArrayList<SelectItem> getListEntries() {
		return listEntries;
	}

	public Long getListEntryId() {
		return listEntryId;
	}

	@Override
	public String getModifiedAnnotation() {
		if (out != null) {
			return WebUtil.getModifiedAnnotation(out.getVersion(), out.getModifiedUser(), out.getModifiedTimestamp());
		} else {
			return super.getModifiedAnnotation();
		}
	}

	public ECRFChartOutVO getOut() {
		return out;
	}

	public ArrayList<SelectItem> getTimeFields() {
		return timeFields;
	}

	@Override
	public String getTitle() {
		if (out != null) {
			return Messages.getMessage(MessageCodes.ECRF_CHART_TITLE, Long.toString(out.getId()), out.getTitle());
		} else {
			return Messages.getString(MessageCodes.CREATE_NEW_ECRF_CHART);
		}
	}

	private Long getTrialId() {
		ProbandListEntryOutVO listEntry = listEntryMap.get(listEntryId);
		return listEntry != null ? listEntry.getTrial().getId() : null;
	}

	public String getType() {
		return in.getType().name();
	}

	public ArrayList<SelectItem> getValueFields() {
		return valueFields;
	}

	/**
	 * Another eCRF was selected: its fields are offered, the selected fields of the previous eCRF are dropped.
	 */
	public void handleEcrfChange() {
		Long ecrfId = definition.getEcrfId();
		definition = new EcrfChartDefinition();
		definition.setEcrfId(ecrfId);
		initFields();
	}

	public void handleListEntryChange() {
		out = null;
		initIn();
		initSets();
	}

	/**
	 * Reads the trial participations again too: the proband may have been added to a trial meanwhile.
	 */
	public void refresh() {
		loadListEntries();
		handleListEntryChange();
	}

	public void handleTypeChange() {
	}

	@PostConstruct
	private void init() {
		initIn();
		initSets();
	}

	private void initFields() {
		dateFields.clear();
		timeFields.clear();
		valueFields.clear();
		labelFields.clear();
		LinkedHashMap<Long, ECRFFieldOutVO> ecrfFields = getEcrfFields(definition.getEcrfId());
		if (ecrfFieldErrors.containsKey(definition.getEcrfId())) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, ecrfFieldErrors.get(definition.getEcrfId()));
		}
		if (ecrfFields != null) {
			Iterator<ECRFFieldOutVO> it = ecrfFields.values().iterator();
			while (it.hasNext()) {
				ECRFFieldOutVO ecrfField = it.next();
				SelectItem item = new SelectItem(Long.toString(ecrfField.getId()),
						Messages.getMessage(MessageCodes.ECRF_CHART_FIELD_LABEL, ecrfField.getField().getName(), ecrfField.getSection()));
				if (isType(ecrfField, DATE_FIELD_TYPES)) {
					dateFields.add(item);
				}
				if (isType(ecrfField, TIME_FIELD_TYPES)) {
					timeFields.add(item);
				}
				if (isType(ecrfField, VALUE_FIELD_TYPES)) {
					valueFields.add(item);
				}
				if (isType(ecrfField, LABEL_FIELD_TYPES)) {
					labelFields.add(item);
				}
			}
		}
	}

	private void initIn() {
		if (in == null) {
			in = new ECRFChartInVO();
		}
		if (out != null) {
			in.setId(out.getId());
			in.setVersion(out.getVersion());
			in.setTrialId(out.getTrial().getId());
			in.setTitle(out.getTitle());
			in.setType(out.getType());
			in.setDefinition(out.getDefinition());
		} else {
			in.setId(null);
			in.setVersion(null);
			in.setTrialId(getTrialId());
			in.setTitle(null);
			in.setType(ECRFChartType.TIMELINE);
			in.setDefinition(null);
		}
		try {
			definition = EcrfChartDefinition.fromJson(in.getDefinition());
		} catch (RuntimeException e) {
			definition = new EcrfChartDefinition();
		}
	}

	private void initSets() {
		ecrfFieldCache.clear();
		ecrfFieldErrors.clear();
		charts.clear();
		ecrfs.clear();
		ecrfIds.clear();
		ecrfsLoaded = false;
		Long trialId = getTrialId();
		if (trialId != null) {
			// the eCRFs first: a chart of an eCRF that is not among them is outdated
			try {
				Iterator<ECRFOutVO> it = WebUtil.getServiceLocator().getTrialService().getEcrfList(WebUtil.getAuthentication(), trialId, null, true, null).iterator();
				while (it.hasNext()) {
					ECRFOutVO ecrf = it.next();
					ecrfs.add(new SelectItem(Long.toString(ecrf.getId()), ecrf.getUniqueName()));
					ecrfIds.add(ecrf.getId());
				}
				ecrfsLoaded = true;
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
			try {
				Iterator<ECRFChartOutVO> it = WebUtil.getServiceLocator().getTrialService().getEcrfChartList(WebUtil.getAuthentication(), trialId).iterator();
				while (it.hasNext()) {
					charts.add(createChart(it.next()));
				}
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		} else if (probandId != null && listEntriesLoaded) {
			Messages.addLocalizedMessage(FacesMessage.SEVERITY_INFO, MessageCodes.ECRF_CHART_NO_TRIAL_PARTICIPATION);
		}
		initFields();
	}

	@Override
	public boolean isCreateable() {
		return getTrialId() != null;
	}

	@Override
	public boolean isCreated() {
		return out != null;
	}

	public boolean isLineType() {
		return ECRFChartType.LINE.equals(in.getType());
	}

	public boolean isTimelineType() {
		return ECRFChartType.TIMELINE.equals(in.getType());
	}

	@Override
	public String loadAction() {
		return loadAction(in.getId());
	}

	@Override
	public String loadAction(Long id) {
		out = null;
		try {
			out = WebUtil.getServiceLocator().getTrialService().getEcrfChart(WebUtil.getAuthentication(), id);
			return LOAD_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		} finally {
			// the charts are not read again: loading a chart for editing does not change them
			initIn();
			initFields();
		}
		return ERROR_OUTCOME;
	}

	/**
	 * One line per value field (and per visit or form, if the chart splits them), the points in the order of their date.
	 */
	private void loadLines(Chart chart, EcrfChartDefinition chartDefinition, HashMap<Long, LinkedHashMap<String, ECRFFieldChartValueVO>> values,
			LinkedHashMap<Long, ECRFFieldOutVO> ecrfFields) {
		// by eCRF field and visit or form: two fields may have the same title
		LinkedHashMap<String, ArrayList<Point>> lines = new LinkedHashMap<String, ArrayList<Point>>();
		HashMap<String, String> labels = new HashMap<String, String>();
		HashMap<String, String> lineUnitNames = new HashMap<String, String>();
		HashSet<String> unitNames = new HashSet<String>();
		Date first = null;
		Date last = null;
		Double min = null;
		Double max = null;
		boolean decimal = false;
		Iterator<Long> valueFieldIdsIt = chartDefinition.getValueFieldIds().iterator();
		while (valueFieldIdsIt.hasNext()) {
			Long valueFieldId = valueFieldIdsIt.next();
			LinkedHashMap<String, ECRFFieldChartValueVO> fieldValues = values.get(valueFieldId);
			if (fieldValues == null) {
				continue;
			}
			Iterator<ECRFFieldChartValueVO> it = fieldValues.values().iterator();
			while (it.hasNext()) {
				ECRFFieldChartValueVO value = it.next();
				Number y = value.getFloatValue() != null ? (Number) value.getFloatValue() : (Number) value.getLongValue();
				Moment x = getMoment(lookup(values, chartDefinition.getDateFieldId(), value), lookup(values, chartDefinition.getTimeFieldId(), value), ecrfFields);
				if (y == null || x == null) {
					continue;
				}
				String key = Long.toString(valueFieldId);
				String label = getFieldTitle(ecrfFields.get(valueFieldId));
				if (LinePer.VISIT.equals(chartDefinition.getLinePer()) && value.getVisitToken() != null) {
					key += ":" + value.getVisitId();
					label += " - " + Messages.getMessage(MessageCodes.ECRF_CHART_VISIT_LABEL, value.getVisitToken());
				} else if (LinePer.FORM.equals(chartDefinition.getLinePer()) && value.getRepeatIndex() != null) {
					// the forms of a repeatable eCRF are counted per visit
					key += ":" + value.getVisitId() + ":" + value.getRepeatIndex();
					label += " - ";
					if (value.getVisitToken() != null) {
						label += Messages.getMessage(MessageCodes.ECRF_CHART_VISIT_LABEL, value.getVisitToken()) + ", ";
					}
					label += Messages.getMessage(MessageCodes.ECRF_CHART_FORM_LABEL, Long.toString(value.getRepeatIndex() + 1l));
				}
				// values in different units are not comparable: one line per unit
				if (value.getUnitId() != null) {
					key += ":unit" + value.getUnitId();
				}
				unitNames.add(value.getUnitName());
				ArrayList<Point> line = lines.get(key);
				if (line == null) {
					line = new ArrayList<Point>();
					lines.put(key, line);
					labels.put(key, label);
					lineUnitNames.put(key, value.getUnitName());
				}
				Date clientDate = x.getClientDate();
				// the renderer writes the x value into a javascript array as it is
				line.add(new Point(x.date, WebUtil.quoteJSString(x.getJqPlotDate(), true), y));
				first = first == null || clientDate.before(first) ? clientDate : first;
				last = last == null || clientDate.after(last) ? clientDate : last;
				min = min == null ? y.doubleValue() : Math.min(min, y.doubleValue());
				max = max == null ? y.doubleValue() : Math.max(max, y.doubleValue());
				decimal |= y.doubleValue() != Math.rint(y.doubleValue());
				chart.days &= x.day;
				chart.timeOfDay &= x.timeOfDay;
			}
		}
		if (first == null) {
			return;
		}
		chart.lineModel = new CartesianChartModel();
		// the unit all values have in common is shown at the y axis, different ones in the legend
		boolean singleUnit = unitNames.size() == 1;
		if (singleUnit && !CommonUtil.isEmptyString(unitNames.iterator().next())) {
			// the renderer writes the label into a javascript string as it is, and the axis shows it as html
			chart.yAxisLabel = WebUtil.quoteJSString(WebUtil.escapeHtml(unitNames.iterator().next()), false);
		}
		Iterator<Color> colorsIt = CommonUtil.getCircularIterator(java.util.Arrays.asList(SERIES_COLORS));
		Iterator<Entry<String, ArrayList<Point>>> linesIt = lines.entrySet().iterator();
		while (linesIt.hasNext()) {
			Entry<String, ArrayList<Point>> line = linesIt.next();
			ChartSeries series = new ChartSeries();
			// the renderer writes the label into a javascript string as it is, and the legend shows it as html
			String label = labels.get(line.getKey());
			String unitName = lineUnitNames.get(line.getKey());
			if (!singleUnit && !CommonUtil.isEmptyString(unitName)) {
				label = Messages.getMessage(MessageCodes.ECRF_CHART_UNIT_LABEL, label, unitName);
			}
			series.setLabel(WebUtil.quoteJSString(WebUtil.escapeHtml(label), false));
			// in the order of the dates; values at the same date stay in the order of visit, form and index
			Collections.sort(line.getValue(), POINT_DATE_COMPARATOR);
			Iterator<Point> pointsIt = line.getValue().iterator();
			while (pointsIt.hasNext()) {
				Point point = pointsIt.next();
				series.set(point, point.y);
			}
			chart.lineModel.addSeries(series);
			chart.seriesColors.add(colorsIt.next());
		}
		chart.setRange(first, last, LINE_RANGE_MARGIN_DIVISOR);
		// the y axis gets Y_AXIS_INTERVALS intervals of a round step, so the tick labels are round values
		double base = Math.pow(10.0d, Math.floor(Math.log10(Math.max((max - min) / Y_AXIS_INTERVALS, decimal ? 0.1d : 1.0d))));
		double step = base;
		for (int i = 0; i < Y_AXIS_STEP_FACTORS.length; i++) {
			step = base * Y_AXIS_STEP_FACTORS[i];
			if (Math.abs(step * 10.0d - Math.rint(step * 10.0d)) > Y_AXIS_EPSILON) {
				continue; // more decimal places than the tick labels show
			}
			chart.minY = Math.floor(min / step) * step;
			chart.maxY = chart.minY + Y_AXIS_INTERVALS * step;
			if (chart.maxY + Y_AXIS_EPSILON >= max) {
				break;
			}
		}
		chart.decimal = Math.abs(step - Math.rint(step)) > Y_AXIS_EPSILON;
	}

	/**
	 * The trial participations of the proband. The selected one is kept if the proband still has it, otherwise the first
	 * one is selected.
	 */
	private void loadListEntries() {
		listEntryMap.clear();
		listEntries.clear();
		listEntriesLoaded = false;
		if (probandId != null) {
			try {
				Iterator<ProbandListEntryOutVO> it = WebUtil.getServiceLocator().getTrialService()
						.getProbandListEntryList(WebUtil.getAuthentication(), null, null, null, probandId, true, null).iterator();
				while (it.hasNext()) {
					ProbandListEntryOutVO listEntry = it.next();
					listEntryMap.put(listEntry.getId(), listEntry);
					ProbandGroupOutVO group = listEntry.getGroup();
					listEntries.add(new SelectItem(Long.toString(listEntry.getId()),
							group != null
									? Messages.getMessage(MessageCodes.ECRF_CHART_LIST_ENTRY_GROUP_LABEL, listEntry.getTrial().getName(), listEntry.getTrial().getDepartment().getName(),
											group.getToken())
									: Messages.getMessage(MessageCodes.ECRF_CHART_LIST_ENTRY_LABEL, listEntry.getTrial().getName(),
											listEntry.getTrial().getDepartment().getName())));
				}
				listEntriesLoaded = true;
			} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			} catch (AuthenticationException e) {
				Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
				WebUtil.publishException(e);
			}
		}
		if (!listEntryMap.containsKey(listEntryId)) {
			listEntryId = listEntryMap.isEmpty() ? null : listEntryMap.keySet().iterator().next();
		}
	}

	/**
	 * One bar per start date: from the start to the stop date (to the end of the stop day, if it has no time), a point without
	 * a stop date.
	 */
	private void loadTimeline(Chart chart, EcrfChartDefinition chartDefinition, HashMap<Long, LinkedHashMap<String, ECRFFieldChartValueVO>> values,
			LinkedHashMap<Long, ECRFFieldOutVO> ecrfFields) {
		LinkedHashMap<String, ECRFFieldChartValueVO> startValues = values.get(chartDefinition.getStartDateFieldId());
		if (startValues == null) {
			return;
		}
		TimelineModel timelineModel = new TimelineModel();
		Date first = null;
		Date last = null;
		Iterator<ECRFFieldChartValueVO> it = startValues.values().iterator();
		while (it.hasNext()) {
			ECRFFieldChartValueVO startValue = it.next();
			Moment start = getMoment(startValue, lookup(values, chartDefinition.getStartTimeFieldId(), startValue), ecrfFields);
			if (start == null) {
				continue;
			}
			Moment stop = getMoment(lookup(values, chartDefinition.getStopDateFieldId(), startValue), lookup(values, chartDefinition.getStopTimeFieldId(), startValue), ecrfFields);
			Date startDate = start.getClientDate();
			Date stopDate = null;
			// a stop time without a stop date is no stop
			if (stop != null && !stop.timeOfDay) {
				stopDate = stop.getClientDate(stop.day ? 1 : 0);
				if (!stopDate.after(startDate)) {
					stopDate = null;
				}
			}
			String position = getPosition(startValue);
			String label = getLabel(lookup(values, chartDefinition.getLabelFieldId(), startValue));
			if (CommonUtil.isEmptyString(label)) {
				label = CommonUtil.isEmptyString(position) ? chart.vo.getTitle() : position;
			}
			StringBuilder tooltip = new StringBuilder(label);
			if (!CommonUtil.isEmptyString(position) && !position.equals(label)) {
				tooltip.append(" (").append(position).append(")");
			}
			TimelineEvent event = new TimelineEvent();
			event.setData(new ChartEvent(label, tooltip.toString()));
			event.setStartDate(startDate);
			if (stopDate != null) {
				event.setEndDate(stopDate);
			}
			event.setEditable(false);
			timelineModel.add(event);
			Date end = stopDate != null ? stopDate : startDate;
			first = first == null || startDate.before(first) ? startDate : first;
			last = last == null || end.after(last) ? end : last;
		}
		if (first != null) {
			chart.timelineModel = timelineModel;
			// wider than for a line chart: the navigation buttons of the timeline cover its right edge
			chart.setRange(first, last, TIMELINE_RANGE_MARGIN_DIVISOR);
		}
	}

	/**
	 * The value of another field that belongs to the given value: the one of the same visit, form and index, or the one of
	 * the same visit and form if the other field is not in a series section.
	 */
	private ECRFFieldChartValueVO lookup(HashMap<Long, LinkedHashMap<String, ECRFFieldChartValueVO>> values, Long ecrfFieldId, ECRFFieldChartValueVO value) {
		if (ecrfFieldId == null) {
			return null;
		}
		LinkedHashMap<String, ECRFFieldChartValueVO> fieldValues = values.get(ecrfFieldId);
		if (fieldValues == null) {
			return null;
		}
		ECRFFieldChartValueVO result = fieldValues.get(getKey(value.getVisitId(), value.getRepeatIndex(), value.getIndex()));
		if (result == null && value.getIndex() != null) {
			result = fieldValues.get(getKey(value.getVisitId(), value.getRepeatIndex(), null));
		}
		return result;
	}

	private void move(Long id, PositionMovement movement) {
		try {
			// the moved chart is loaded (as for the other lists with positions): the move changes the version of both
			// swapped charts, so a chart that was loaded before could not be saved any more
			out = WebUtil.getServiceLocator().getTrialService().moveEcrfChart(WebUtil.getAuthentication(), id, movement);
			initIn();
			initSets();
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
	}

	/**
	 * Collapses or expands a chart. Its values are not read again.
	 */
	public void toggle(Long id) {
		Iterator<Chart> it = charts.iterator();
		while (it.hasNext()) {
			Chart chart = it.next();
			if (id != null && id.longValue() == chart.vo.getId()) {
				chart.collapsed = !chart.collapsed;
				if (chart.collapsed) {
					collapsedChartIds.add(id);
				} else {
					collapsedChartIds.remove(id);
				}
			}
		}
	}

	/**
	 * Towards the end of the list.
	 */
	public void moveDown(Long id) {
		move(id, PositionMovement.UP);
	}

	/**
	 * Towards the start of the list (the lower position).
	 */
	public void moveUp(Long id) {
		move(id, PositionMovement.DOWN);
	}

	@Override
	public String resetAction() {
		out = null;
		initIn();
		initSets();
		return RESET_OUTCOME;
	}

	public void setLinePer(String linePer) {
		definition.setLinePer(CommonUtil.isEmptyString(linePer) ? null : LinePer.valueOf(linePer));
	}

	public void setListEntryId(Long listEntryId) {
		this.listEntryId = listEntryId;
	}

	public void setType(String type) {
		if (!CommonUtil.isEmptyString(type)) {
			in.setType(ECRFChartType.valueOf(type));
		}
	}

	@Override
	public String updateAction() {
		in.setDefinition(definition.toJson());
		try {
			out = WebUtil.getServiceLocator().getTrialService().updateEcrfChart(WebUtil.getAuthentication(), in);
			initIn();
			initSets();
			addOperationSuccessMessage(MessageCodes.UPDATE_OPERATION_SUCCESSFUL);
			return UPDATE_OUTCOME;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}
}
