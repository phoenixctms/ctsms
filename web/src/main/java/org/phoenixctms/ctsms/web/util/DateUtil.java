package org.phoenixctms.ctsms.web.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.faces.model.SelectItem;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.vo.RangeIntervalVO;
import org.phoenixctms.ctsms.vo.TimeZoneVO;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;

public final class DateUtil {

	public enum ConverterType {

		DATE("date"), TIME("time"), DATETIME("both");

		private final String value;

		/**
		 * @param text
		 */
		private ConverterType(final String value) {
			this.value = value;
		}

		@Override
		public String toString() {
			return value;
		}
	}

	public enum DurationUnitOfTime {
		SECONDS, MINUTES, HOURS, DAYS, WEEKS, MONTHS, YEARS
	}

	public final static String JQPLOT_DATE_PATTERN = "%d.%m.%Y";
	public final static String JQPLOT_JS_DATE_PATTERN = "yyyy-MM-dd HH:mm";
	private final static String JS_DATE_UTC_PATTERN = "EEE, dd MMM yyyy HH:mm:ss z"; // rfc1123

	public static Date addDayMinuteDelta(Date date, int days, int minutes) {
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(date);
		cal.add(Calendar.DATE, days);
		cal.add(Calendar.MINUTE, minutes);
		return cal.getTime();
	}

	private static Pattern getDurationUnitOfTimeRegexp(DurationUnitOfTime unitOfTime, String decimalSeparator) {
		StringBuilder sb = new StringBuilder();
		sb.append("^([+-]?\\d+(");
		if (decimalSeparator != null && decimalSeparator.length() > 0) {
			sb.append(Pattern.quote(decimalSeparator));
		} else {
			sb.append(Pattern.quote("."));
		}
		sb.append("\\d+)?)\\s*(");
		switch (unitOfTime) {
			case SECONDS:
				sb.append(Pattern.quote(Messages.getString(MessageCodes.SECONDS_LABEL_PLURAL)));
				sb.append("|");
				sb.append(Pattern.quote(Messages.getString(MessageCodes.SECONDS_LABEL_SINGULAR)));
				break;
			case MINUTES:
				sb.append(Pattern.quote(Messages.getString(MessageCodes.MINUTES_LABEL_PLURAL)));
				sb.append("|");
				sb.append(Pattern.quote(Messages.getString(MessageCodes.MINUTES_LABEL_SINGULAR)));
				break;
			case HOURS:
				sb.append(Pattern.quote(Messages.getString(MessageCodes.HOURS_LABEL_PLURAL)));
				sb.append("|");
				sb.append(Pattern.quote(Messages.getString(MessageCodes.HOURS_LABEL_SINGULAR)));
				break;
			case DAYS:
				sb.append(Pattern.quote(Messages.getString(MessageCodes.DAYS_LABEL_PLURAL)));
				sb.append("|");
				sb.append(Pattern.quote(Messages.getString(MessageCodes.DAYS_LABEL_SINGULAR)));
				break;
			case WEEKS:
				sb.append(Pattern.quote(Messages.getString(MessageCodes.WEEKS_LABEL_PLURAL)));
				sb.append("|");
				sb.append(Pattern.quote(Messages.getString(MessageCodes.WEEKS_LABEL_SINGULAR)));
				break;
			case MONTHS:
				sb.append(Pattern.quote(Messages.getString(MessageCodes.MONTHS_LABEL_PLURAL)));
				sb.append("|");
				sb.append(Pattern.quote(Messages.getString(MessageCodes.MONTHS_LABEL_SINGULAR)));
				break;
			case YEARS:
				sb.append(Pattern.quote(Messages.getString(MessageCodes.YEARS_LABEL_PLURAL)));
				sb.append("|");
				sb.append(Pattern.quote(Messages.getString(MessageCodes.YEARS_LABEL_SINGULAR)));
				break;
			default:
				return null;
		}
		sb.append(")$");
		return Pattern.compile(sb.toString(), Pattern.CASE_INSENSITIVE);
	}

	public static Long getDurationFromString(String durationString) {
		Long duration = null;
		String trimmed = durationString.trim();
		boolean negative = trimmed.startsWith("-");
		if (negative || trimmed.startsWith("+")) {
			trimmed = trimmed.substring(1).trim();
		}
		String[] parts = Pattern.compile("(?<=[a-z])\\s*,\\s*", Pattern.CASE_INSENSITIVE).split(trimmed, -1);
		DurationUnitOfTime[] durationUnitsOfTime = DurationUnitOfTime.values();
		String decimalSeparator = WebUtil.getDecimalSeparator();
		for (int j = 0; j < durationUnitsOfTime.length; j++) {
			Pattern durationUnitOfTimeRegexp = getDurationUnitOfTimeRegexp(durationUnitsOfTime[j], decimalSeparator);
			Double sum = null;
			int seconds = 0;
			if (DurationUnitOfTime.SECONDS.equals(durationUnitsOfTime[j])) {
				seconds = 1;
			} else if (DurationUnitOfTime.MINUTES.equals(durationUnitsOfTime[j])) {
				seconds = 60;
			} else if (DurationUnitOfTime.HOURS.equals(durationUnitsOfTime[j])) {
				seconds = 60 * 60;
			} else if (DurationUnitOfTime.DAYS.equals(durationUnitsOfTime[j])) {
				seconds = 60 * 60 * 24;
			} else if (DurationUnitOfTime.WEEKS.equals(durationUnitsOfTime[j])) {
				seconds = 60 * 60 * 24 * 7;
			} else if (DurationUnitOfTime.MONTHS.equals(durationUnitsOfTime[j])) {
				seconds = 60 * 60 * 24 * 30;
			} else if (DurationUnitOfTime.YEARS.equals(durationUnitsOfTime[j])) {
				seconds = 60 * 60 * 24 * 30 * 12;
			}
			if (durationUnitOfTimeRegexp != null) {
				for (int i = 0; i < parts.length; i++) {
					if (!CommonUtil.isEmptyString(parts[i])) {
						Matcher matcher = durationUnitOfTimeRegexp.matcher(parts[i].trim());
						while (matcher.find()) {
							Double secs = CommonUtil.parseDouble(matcher.group(1), decimalSeparator);
							if (secs != null) {
								secs *= seconds;
								if (sum == null) {
									sum = 0.0;
								}
								sum += secs;
							}
						}
					}
				}
			}
			if (sum != null) {
				if (duration == null) {
					duration = 0l;
				}
				duration += (long) (double) sum;
			}
		}
		if (duration != null && negative) {
			duration = -duration;
		}
		return duration;
	}

	private static StringBuilder durationUnitOfTimeValueToStringBuilder(double value, int decimals, DurationUnitOfTime unitOfTime) {
		StringBuilder sb = new StringBuilder();
		String unitLabelPlural;
		String unitLabelSingular;
		switch (unitOfTime) {
			case SECONDS:
				unitLabelPlural = " " + Messages.getString(MessageCodes.SECONDS_LABEL_PLURAL);
				unitLabelSingular = " " + Messages.getString(MessageCodes.SECONDS_LABEL_SINGULAR);
				break;
			case MINUTES:
				unitLabelPlural = " " + Messages.getString(MessageCodes.MINUTES_LABEL_PLURAL);
				unitLabelSingular = " " + Messages.getString(MessageCodes.MINUTES_LABEL_SINGULAR);
				break;
			case HOURS:
				unitLabelPlural = " " + Messages.getString(MessageCodes.HOURS_LABEL_PLURAL);
				unitLabelSingular = " " + Messages.getString(MessageCodes.HOURS_LABEL_SINGULAR);
				break;
			case DAYS:
				unitLabelPlural = " " + Messages.getString(MessageCodes.DAYS_LABEL_PLURAL);
				unitLabelSingular = " " + Messages.getString(MessageCodes.DAYS_LABEL_SINGULAR);
				break;
			case WEEKS:
				unitLabelPlural = " " + Messages.getString(MessageCodes.WEEKS_LABEL_PLURAL);
				unitLabelSingular = " " + Messages.getString(MessageCodes.WEEKS_LABEL_SINGULAR);
				break;
			case MONTHS:
				unitLabelPlural = " " + Messages.getString(MessageCodes.MONTHS_LABEL_PLURAL);
				unitLabelSingular = " " + Messages.getString(MessageCodes.MONTHS_LABEL_SINGULAR);
				break;
			case YEARS:
				unitLabelPlural = " " + Messages.getString(MessageCodes.YEARS_LABEL_PLURAL);
				unitLabelSingular = " " + Messages.getString(MessageCodes.YEARS_LABEL_SINGULAR);
				break;
			default:
				unitLabelPlural = "";
				unitLabelSingular = "";
				break;
		}
		if (decimals < 1) {
			if (((long) value) == 1) {
				sb.append("1");
				sb.append(unitLabelSingular);
			} else {
				sb.append(((long) value));
				sb.append(unitLabelPlural);
			}
		} else {
			sb.append(CommonUtil.formatDecimal(String.format("%." + decimals + "f", value), WebUtil.getDecimalSeparator()));
			sb.append(unitLabelPlural);
		}
		return sb;
	}

	public static String getBookingDurationString(Date start, Date stop) {
		return DateUtil.getDurationString(start, stop,
				Settings.getDurationUnitOfTime(SettingCodes.BOOKING_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.BOOKING_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getDurationUnitOfTime(SettingCodes.BOOKING_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.BOOKING_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getInt(SettingCodes.BOOKING_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS, Bundle.SETTINGS,
						DefaultSettings.BOOKING_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS));
	}

	public static String getBookingDurationString(long duration) {
		return DateUtil.getDurationString(duration,
				Settings.getDurationUnitOfTime(SettingCodes.BOOKING_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.BOOKING_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getDurationUnitOfTime(SettingCodes.BOOKING_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.BOOKING_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getInt(SettingCodes.BOOKING_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS, Bundle.SETTINGS,
						DefaultSettings.BOOKING_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS));
	}

	/**
	 * Format for date-only values (DATE columns): a calendar day, always in the system time zone, never shifted to the user's time zone.
	 */
	public static DateFormat getDateFormat() {
		return getDateFormat(false);
	}

	public static DateFormat getDateFormat(boolean isUserTimeZone) {
		Locale locale = WebUtil.getLocale();
		DateFormat dateFormat = new SimpleDateFormat(CommonUtil.getInputDatePattern(WebUtil.getDateFormat()), locale);
		if (isUserTimeZone) {
			TimeZone timeZone = WebUtil.getTimeZone();
			if (timeZone != null) {
				dateFormat.setTimeZone(timeZone);
			}
		}
		return dateFormat;
	}

	/**
	 * The date part of timestamps (diagnosis, procedure, medication start/stop), in the user's time zone like the timestamps themselves.
	 */
	public static String getDateStartStopString(Date start, Date stop) {
		return CommonUtil.getDateStartStopString(start, stop,
				getDateFormat(Settings.getBoolean(SettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.SETTINGS, DefaultSettings.DATE_TIME_USER_TIME_ZONE)));
	}

	public static DateFormat getDateTimeFormat() {
		return getDateTimeFormat(Settings.getBoolean(SettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.SETTINGS, DefaultSettings.DATE_TIME_USER_TIME_ZONE));
	}

	public static DateFormat getDateTimeFormat(boolean isUserTimeZone) {
		Locale locale = WebUtil.getLocale();
		DateFormat dateFormat = new SimpleDateFormat(CommonUtil.getInputDateTimePattern(WebUtil.getDateFormat()), locale);
		if (isUserTimeZone) {
			TimeZone timeZone = WebUtil.getTimeZone();
			if (timeZone != null) {
				dateFormat.setTimeZone(timeZone);
			}
		}
		return dateFormat;
	}

	public static String getDateTimeStartStopString(Date start, Date stop) {
		StringBuilder sb = new StringBuilder();
		if (start != null) {
			sb.append(getDateTimeFormat().format(start));
		} else {
			sb.append("?");
		}
		sb.append(" - ");
		if (stop != null) {
			sb.append(getDateTimeFormat().format(stop));
		} else {
			sb.append("?");
		}
		return sb.toString();
	}

	public static DateFormat getDigitsOnlyDateTimeFormat() {
		DateFormat dateFormat = new SimpleDateFormat(CommonUtil.DIGITS_ONLY_DATETIME_PATTERN);
		dateFormat.setTimeZone(WebUtil.getTimeZone());
		return dateFormat;
	}

	public static String getDurationString(Date start, Date stop) {
		return getDurationString(start, stop,
				Settings.getDurationUnitOfTime(SettingCodes.DEFAULT_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.DEFAULT_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getDurationUnitOfTime(SettingCodes.DEFAULT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.DEFAULT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getInt(SettingCodes.DEFAULT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS, Bundle.SETTINGS,
						DefaultSettings.DEFAULT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS));
	}

	public static String getDurationString(Date start, Date stop, DurationUnitOfTime mostSignificant, DurationUnitOfTime leastSignificant, int leastSignificantDecimals) {
		if (start != null && stop != null) {
			return getDurationString(CommonUtil.dateDeltaSecs(start, stop), mostSignificant, leastSignificant, leastSignificantDecimals);
		}
		return "";
	}

	public static String getSignSymbol(Integer integer) {
		if (integer != null) {
			return integer < 0 ? "-" : (integer > 0 ? "+" : "");
		}
		return "";
	}

	public static String getSignSymbol(Long lng) {
		if (lng != null) {
			return lng < 0l ? "-" : (lng > 0l ? "+" : "");
		}
		return "";
	}

	public static String getDurationString(long duration) {
		return getDurationString(duration,
				Settings.getDurationUnitOfTime(SettingCodes.DEFAULT_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.DEFAULT_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getDurationUnitOfTime(SettingCodes.DEFAULT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.DEFAULT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getInt(SettingCodes.DEFAULT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS, Bundle.SETTINGS,
						DefaultSettings.DEFAULT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS));
	}

	public static String getDurationString(long duration, DurationUnitOfTime mostSignificant, DurationUnitOfTime leastSignificant, int leastSignificantDecimals) {
		StringBuffer sb = new StringBuffer();
		double delta = Math.abs(duration);
		double seconds;
		double minutes;
		double hours;
		double days;
		double weeks = 0.0;
		double months;
		double years;
		if (!DurationUnitOfTime.SECONDS.equals(leastSignificant)) {
			delta = delta / 60; // minutes
			if (!DurationUnitOfTime.MINUTES.equals(leastSignificant)) {
				delta = delta / 60; // hours
				if (!DurationUnitOfTime.HOURS.equals(leastSignificant)) {
					delta = delta / 24; // days
					if (!DurationUnitOfTime.DAYS.equals(leastSignificant)) {
						delta = delta / 30; // months
						if (!DurationUnitOfTime.MONTHS.equals(leastSignificant)) {
							delta = delta / 12; // years
							if (!DurationUnitOfTime.YEARS.equals(leastSignificant)) {
								// unknown leastSignificant DurationUnitOfTime:
								return sb.toString();
							} else {
								seconds = 0.0;
								minutes = 0.0;
								hours = 0.0;
								days = 0.0;
								months = 0.0;
								if (DurationUnitOfTime.YEARS.equals(mostSignificant)) {
									years = delta;
								} else {
									// mostSignificant DurationUnitOfTime lower than leastSignificant DurationUnitOfTime:
									return sb.toString();
								}
							}
						} else {
							seconds = 0.0;
							minutes = 0.0;
							hours = 0.0;
							days = 0.0;
							years = 0.0;
							if (DurationUnitOfTime.MONTHS.equals(mostSignificant)) {
								months = delta;
							} else {
								months = (delta >= 12) ? delta % 12 : delta;
								delta = (delta - months) / 12;
								if (DurationUnitOfTime.YEARS.equals(mostSignificant)) {
									years = Math.floor(delta);
								} else {
									// mostSignificant DurationUnitOfTime lower than leastSignificant DurationUnitOfTime:
									return sb.toString();
								}
							}
						}
					} else {
						seconds = 0.0;
						minutes = 0.0;
						hours = 0.0;
						months = 0.0;
						years = 0.0;
						if (DurationUnitOfTime.DAYS.equals(mostSignificant)) {
							days = delta;
						} else if (DurationUnitOfTime.WEEKS.equals(mostSignificant)) {
							long absSeconds = Math.abs(duration);
							long weekSeconds = 7L * 24L * 60L * 60L;
							if (absSeconds > 0L && absSeconds % weekSeconds == 0L) {
								weeks = absSeconds / weekSeconds;
								days = 0.0;
							} else {
								days = delta;
							}
						} else {
							days = (delta >= 30) ? delta % 30 : delta;
							delta = (delta - days) / 30;
							if (DurationUnitOfTime.MONTHS.equals(mostSignificant)) {
								months = Math.floor(delta);
							} else {
								months = (delta >= 12) ? delta % 12 : delta;
								delta = (delta - months) / 12;
								if (DurationUnitOfTime.YEARS.equals(mostSignificant)) {
									years = Math.floor(delta);
								} else {
									// mostSignificant DurationUnitOfTime lower than leastSignificant DurationUnitOfTime:
									return sb.toString();
								}
							}
						}
					}
				} else {
					seconds = 0.0;
					minutes = 0.0;
					days = 0.0;
					months = 0.0;
					years = 0.0;
					if (DurationUnitOfTime.HOURS.equals(mostSignificant)) {
						hours = delta;
					} else {
						hours = (delta >= 24) ? delta % 24 : delta;
						delta = (delta - hours) / 24;
						if (DurationUnitOfTime.DAYS.equals(mostSignificant)) {
							days = Math.floor(delta);
						} else {
							days = (delta >= 30) ? delta % 30 : delta;
							delta = (delta - days) / 30;
							if (DurationUnitOfTime.MONTHS.equals(mostSignificant)) {
								months = Math.floor(delta);
							} else {
								months = (delta >= 12) ? delta % 12 : delta;
								delta = (delta - months) / 12;
								if (DurationUnitOfTime.YEARS.equals(mostSignificant)) {
									years = Math.floor(delta);
								} else {
									// mostSignificant DurationUnitOfTime lower than leastSignificant DurationUnitOfTime:
									return sb.toString();
								}
							}
						}
					}
				}
			} else {
				seconds = 0.0;
				hours = 0.0;
				days = 0.0;
				months = 0.0;
				years = 0.0;
				if (DurationUnitOfTime.MINUTES.equals(mostSignificant)) {
					minutes = delta;
				} else {
					minutes = (delta >= 60) ? delta % 60 : delta;
					delta = (delta - minutes) / 60;
					if (DurationUnitOfTime.HOURS.equals(mostSignificant)) {
						hours = Math.floor(delta);
					} else {
						hours = (delta >= 24) ? delta % 24 : delta;
						delta = (delta - hours) / 24;
						if (DurationUnitOfTime.DAYS.equals(mostSignificant)) {
							days = Math.floor(delta);
						} else {
							days = (delta >= 30) ? delta % 30 : delta;
							delta = (delta - days) / 30;
							if (DurationUnitOfTime.MONTHS.equals(mostSignificant)) {
								months = Math.floor(delta);
							} else {
								months = (delta >= 12) ? delta % 12 : delta;
								delta = (delta - months) / 12;
								if (DurationUnitOfTime.YEARS.equals(mostSignificant)) {
									years = Math.floor(delta);
								} else {
									// mostSignificant DurationUnitOfTime lower than leastSignificant DurationUnitOfTime:
									return sb.toString();
								}
							}
						}
					}
				}
			}
		} else {
			minutes = 0.0;
			hours = 0.0;
			days = 0.0;
			months = 0.0;
			years = 0.0;
			if (DurationUnitOfTime.SECONDS.equals(mostSignificant)) {
				seconds = delta;
			} else {
				seconds = (delta >= 60) ? delta % 60 : delta;
				delta = (delta - seconds) / 60;
				if (DurationUnitOfTime.MINUTES.equals(mostSignificant)) {
					minutes = Math.floor(delta);
				} else {
					minutes = (delta >= 60) ? delta % 60 : delta;
					delta = (delta - minutes) / 60;
					if (DurationUnitOfTime.HOURS.equals(mostSignificant)) {
						hours = Math.floor(delta);
					} else {
						hours = (delta >= 24) ? delta % 24 : delta;
						delta = (delta - hours) / 24;
						if (DurationUnitOfTime.DAYS.equals(mostSignificant)) {
							days = Math.floor(delta);
						} else {
							days = (delta >= 30) ? delta % 30 : delta;
							delta = (delta - days) / 30;
							if (DurationUnitOfTime.MONTHS.equals(mostSignificant)) {
								months = Math.floor(delta);
							} else {
								months = (delta >= 12) ? delta % 12 : delta;
								delta = (delta - months) / 12;
								if (DurationUnitOfTime.YEARS.equals(mostSignificant)) {
									years = Math.floor(delta);
								} else {
									// mostSignificant DurationUnitOfTime lower than leastSignificant DurationUnitOfTime:
									return sb.toString();
								}
							}
						}
					}
				}
			}
		}
		if (years > 0) {
			if (months > 0 || weeks > 0 || days > 0 || hours > 0 || minutes > 0 || seconds > 0) {
				sb.append(durationUnitOfTimeValueToStringBuilder(years, 0, DurationUnitOfTime.YEARS));
			} else {
				sb.append(durationUnitOfTimeValueToStringBuilder(years, leastSignificantDecimals, DurationUnitOfTime.YEARS));
			}
		}
		if (months > 0) {
			if (years > 0) {
				sb.append(", ");
			}
			if (weeks > 0 || days > 0 || hours > 0 || minutes > 0 || seconds > 0) {
				sb.append(durationUnitOfTimeValueToStringBuilder(months, 0, DurationUnitOfTime.MONTHS));
			} else {
				sb.append(durationUnitOfTimeValueToStringBuilder(months, leastSignificantDecimals, DurationUnitOfTime.MONTHS));
			}
		}
		if (weeks > 0) {
			if (years > 0 || months > 0) {
				sb.append(", ");
			}
			if (days > 0 || hours > 0 || minutes > 0 || seconds > 0) {
				sb.append(durationUnitOfTimeValueToStringBuilder(weeks, 0, DurationUnitOfTime.WEEKS));
			} else {
				sb.append(durationUnitOfTimeValueToStringBuilder(weeks, leastSignificantDecimals, DurationUnitOfTime.WEEKS));
			}
		}
		if (days > 0) {
			if (years > 0 || months > 0 || weeks > 0) {
				sb.append(", ");
			}
			if (hours > 0 || minutes > 0 || seconds > 0) {
				sb.append(durationUnitOfTimeValueToStringBuilder(days, 0, DurationUnitOfTime.DAYS));
			} else {
				sb.append(durationUnitOfTimeValueToStringBuilder(days, leastSignificantDecimals, DurationUnitOfTime.DAYS));
			}
		}
		if (hours > 0) {
			if (years > 0 || months > 0 || weeks > 0 || days > 0) {
				sb.append(", ");
			}
			if (minutes > 0 || seconds > 0) {
				sb.append(durationUnitOfTimeValueToStringBuilder(hours, 0, DurationUnitOfTime.HOURS));
			} else {
				sb.append(durationUnitOfTimeValueToStringBuilder(hours, leastSignificantDecimals, DurationUnitOfTime.HOURS));
			}
		}
		if (minutes > 0) {
			if (years > 0 || months > 0 || weeks > 0 || days > 0 || hours > 0) {
				sb.append(", ");
			}
			if (seconds > 0) {
				sb.append(durationUnitOfTimeValueToStringBuilder(minutes, 0, DurationUnitOfTime.MINUTES));
			} else {
				sb.append(durationUnitOfTimeValueToStringBuilder(minutes, leastSignificantDecimals, DurationUnitOfTime.MINUTES));
			}
		}
		if (seconds > 0) {
			if (years > 0 || months > 0 || weeks > 0 || days > 0 || hours > 0 || minutes > 0) {
				sb.append(", ");
			}
			sb.append(durationUnitOfTimeValueToStringBuilder(seconds, leastSignificantDecimals, DurationUnitOfTime.SECONDS));
		}
		if (sb.length() == 0) {
			sb.append(durationUnitOfTimeValueToStringBuilder(0.0, leastSignificantDecimals, leastSignificant));
		}
		return sb.toString();
	}

	public static String getExpirationDurationString(Date start, Date stop) {
		return getDurationString(start, stop,
				Settings.getDurationUnitOfTime(SettingCodes.EXPIRATION_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.EXPIRATION_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getDurationUnitOfTime(SettingCodes.EXPIRATION_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.EXPIRATION_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getInt(SettingCodes.EXPIRATION_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS, Bundle.SETTINGS,
						DefaultSettings.EXPIRATION_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS));
	}

	public static DateFormat getJqPlotJsDateFormat() {
		DateFormat dateFormat = new SimpleDateFormat(JQPLOT_JS_DATE_PATTERN);
		dateFormat.setTimeZone(WebUtil.getTimeZone());
		return dateFormat;
	}

	public static Date getScheduleMaxDateValue() {
		GregorianCalendar cal = new GregorianCalendar();
		cal.add(Calendar.YEAR, 100);
		cal.set(Calendar.MONTH, 0);
		cal.set(Calendar.DATE, 1);
		return cal.getTime();
	}

	public static Date getScheduleMinDateValue() {
		GregorianCalendar cal = new GregorianCalendar(1900, 0, 1);
		return cal.getTime();
	}

	public static String getShiftDurationString(Date start, Date stop) {
		return DateUtil.getDurationString(start, stop,
				Settings.getDurationUnitOfTime(SettingCodes.SHIFT_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.SHIFT_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getDurationUnitOfTime(SettingCodes.SHIFT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.SHIFT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getInt(SettingCodes.SHIFT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS, Bundle.SETTINGS,
						DefaultSettings.SHIFT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS));
	}

	public static String getShiftDurationString(long duration) {
		return DateUtil.getDurationString(duration,
				Settings.getDurationUnitOfTime(SettingCodes.SHIFT_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.SHIFT_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getDurationUnitOfTime(SettingCodes.SHIFT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.SHIFT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getInt(SettingCodes.SHIFT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS, Bundle.SETTINGS,
						DefaultSettings.SHIFT_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS));
	}

	public static String getStatusEntryDurationString(long duration) {
		return DateUtil.getDurationString(duration,
				Settings.getDurationUnitOfTime(SettingCodes.STATUS_ENTRY_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.STATUS_ENTRY_MOST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getDurationUnitOfTime(SettingCodes.STATUS_ENTRY_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME, Bundle.SETTINGS,
						DefaultSettings.STATUS_ENTRY_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME),
				Settings.getInt(SettingCodes.STATUS_ENTRY_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS, Bundle.SETTINGS,
						DefaultSettings.STATUS_ENTRY_LEAST_SIGNIFICANT_DURATION_UNIT_OF_TIME_DECIMALS));
	}

	public static DateFormat getTimeFormat() {
		return getTimeFormat(Settings.getBoolean(SettingCodes.TIME_USER_TIME_ZONE, Bundle.SETTINGS, DefaultSettings.TIME_USER_TIME_ZONE));
	}

	public static DateFormat getTimeFormat(boolean isUserTimeZone) {
		Locale locale = WebUtil.getLocale();
		DateFormat dateFormat = new SimpleDateFormat(CommonUtil.getInputTimePattern(WebUtil.getDateFormat()), locale);
		if (isUserTimeZone) {
			TimeZone timeZone = WebUtil.getTimeZone();
			if (timeZone != null) {
				dateFormat.setTimeZone(timeZone);
			}
		}
		return dateFormat;
	}

	public static Map<Integer, ArrayList<TimeZoneVO>> getTimeZoneByOffsets(Collection<TimeZoneVO> timeZones) {
		TreeMap<Integer, ArrayList<TimeZoneVO>> result = new TreeMap<Integer, ArrayList<TimeZoneVO>>();
		if (timeZones != null) {
			Iterator<TimeZoneVO> it = timeZones.iterator();
			while (it.hasNext()) {
				TimeZoneVO timeZone = it.next();
				int timeZoneOffset = timeZone.getRawOffset();
				ArrayList<TimeZoneVO> offsetTimeZones;
				if (!result.containsKey(timeZoneOffset)) {
					offsetTimeZones = new ArrayList<TimeZoneVO>();
					result.put(timeZoneOffset, offsetTimeZones);
				} else {
					offsetTimeZones = result.get(timeZoneOffset);
				}
				offsetTimeZones.add(timeZone);
			}
		}
		return result;
	}

	public static Date parseJsUTCDate(String date) throws ParseException {
		return CommonUtil.parseDate(date, JS_DATE_UTC_PATTERN, Locale.ENGLISH);
	}

	/**
	 * The time zone of the schedules (their timeZone attribute). Their javascript shows dates in the local time of the
	 * browser, so they expect the browser to run in this time zone (normally the user's time zone). The timeline shows
	 * timestamps in the local time of the browser, only date-only values are placed on their day in this time zone.
	 */
	public static TimeZone getClientTimeZone() {
		if (Settings.getBoolean(SettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.SETTINGS, DefaultSettings.DATE_TIME_USER_TIME_ZONE)) {
			TimeZone timeZone = WebUtil.getTimeZone();
			if (timeZone != null) {
				return timeZone;
			}
		}
		return TimeZone.getDefault();
	}

	/**
	 * A calendar day (date-only value, system time zone) as the midnight of the same day in the client time zone.
	 */
	public static Date systemDayToClient(Date day) {
		return DateCalc.convertTimezone(day, getClientTimeZone(), TimeZone.getDefault());
	}

	/**
	 * A range of whole days computed in the system time zone (day, week, month of a clicked schedule date) as the same days in the client time zone,
	 * so it covers the timestamps the user sees on these days.
	 */
	public static RangeIntervalVO systemRangeToClient(RangeIntervalVO range) {
		if (range != null) {
			range.setStart(systemDayToClient(range.getStart()));
			range.setStop(systemDayToClient(range.getStop()));
		}
		return range;
	}

	/**
	 * A date picked in the browser (midnight or wall clock time in the client time zone) as the same calendar day and time in the system time zone.
	 */
	public static Date clientDayToSystem(Date date) {
		return DateCalc.convertTimezone(date, TimeZone.getDefault(), getClientTimeZone());
	}

	/**
	 * For the schedule (all-day events of date-only values): the day is shown on the same calendar day for every user.
	 */
	public static Date sanitizeScheduleDate(boolean add, Date date) {
		if (date == null) {
			return null;
		}
		return add ? sanitizeScheduleTimestamp(true, systemDayToClient(date)) : clientDayToSystem(sanitizeScheduleTimestamp(false, date));
	}

	/**
	 * For the schedule: the PrimeFaces schedule shifts dates by the raw offset of its time zone and the browser offset of "now",
	 * so dates in the other half of the year are off by the DST savings. This adds them back (in the schedule's time zone).
	 */
	public static Date sanitizeScheduleTimestamp(boolean add, Date date) {
		if (date != null) {
			if (Settings.getBoolean(SettingCodes.ENABLE_PRIMEFACES_SCHEDULE_DST_WORKAROUND, Bundle.SETTINGS, DefaultSettings.ENABLE_PRIMEFACES_SCHEDULE_DST_WORKAROUND)) {
				TimeZone timeZone = getClientTimeZone();
				if (timeZone.inDaylightTime(new Date())) {
					GregorianCalendar cal = new GregorianCalendar();
					cal.setTime(date);
					cal.add(Calendar.MILLISECOND, (add ? 1 : -1) * timeZone.getDSTSavings());
					return cal.getTime();
				}
			}
			return new Date(date.getTime());
		}
		return null;
	}

	public static SelectItem getDurationItem(Integer seconds, boolean signed, DurationUnitOfTime mostSignificant,
			DurationUnitOfTime leastSignificant, int leastSignificantDecimals) {
		if (seconds != null) {
			return new SelectItem(seconds,
					(signed ? getSignSymbol(seconds) : "") + getDurationString(seconds, mostSignificant, leastSignificant, leastSignificantDecimals));
		}
		return null;
	}

	public static SelectItem getDurationItem(String seconds, boolean signed, DurationUnitOfTime mostSignificant,
			DurationUnitOfTime leastSignificant, int leastSignificantDecimals) {
		return getDurationItem(new Integer(Integer.parseInt(seconds)), signed, mostSignificant,
				leastSignificant, leastSignificantDecimals);
	}

	private DateUtil() {
	}
}
