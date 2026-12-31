package org.phoenixctms.ctsms.util;

import java.nio.charset.Charset;
import java.text.MessageFormat;
import java.util.Date;

import jakarta.mail.internet.MimeMessage;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.Option;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.fileprocessors.ProcessorJobOutput;
import org.phoenixctms.ctsms.fileprocessors.xls.XlsArchive;
import org.phoenixctms.ctsms.intercept.DatabaseErrors;
import org.phoenixctms.ctsms.service.shared.JobService;
import org.phoenixctms.ctsms.test.JobEmailSenderBase;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.JobFileVO;
import org.phoenixctms.ctsms.vo.JobOutVO;
import org.phoenixctms.ctsms.vo.JobUpdateVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

public class JobOutput extends JobEmailSenderBase implements ProcessorJobOutput {

	@Autowired
	protected JobService jobService;
	private final static Logger logger = LoggerFactory.getLogger(JobOutput.class);
	private final static String DATABASE_ERROR_DETAILS = "details are in the log";
	private final static String LINE_FORMAT = "{0}";
	private final static String LINE_FORMAT_WITH_TIMESTAMP = "{0}: {1}";
	private final static String LINE_FORMAT_WITH_THREAD = "[{0}] {1}";
	private final static String LINE_FORMAT_WITH_TIMESTAMP_AND_THREAD = "[{0}] {1}: {2}";
	private final static boolean ALWAYS_PRINT_TIMESTAMP = false;
	private final static String JOB_FILE_NAME_FORMAT = "{0}.{1}";
	private JobUpdateVO job;
	private String jobEmailRecipients;
	// the department of the job (its own one, or the one of its trial or proband), for the sender of the mail:
	private Long jobDepartmentId;
	private AuthenticationVO auth;
	private JobFileVO jobFile;

	private StringBuilder getEmailRecipients(CommandLine line, boolean send) {
		StringBuilder recipients = new StringBuilder();
		if (jobEmailRecipients != null) {
			if (recipients.length() > 0) {
				recipients.append(DEFAULT_EMAIL_ADDRESS_SEPARATOR);
			}
			recipients.append(jobEmailRecipients);
		}
		if (line.hasOption(DBToolOptions.EMAIL_RECIPIENTS_OPT)) {
			if (recipients.length() > 0) {
				recipients.append(DEFAULT_EMAIL_ADDRESS_SEPARATOR);
			}
			recipients.append(line.getOptionValue(DBToolOptions.EMAIL_RECIPIENTS_OPT));
		}
		if (line.hasOption(DBToolOptions.EMAIL_RECIPIENTS_IF_COUNT_GT_ZERO_OPT) && send) {
			if (recipients.length() > 0) {
				recipients.append(DEFAULT_EMAIL_ADDRESS_SEPARATOR);
			}
			recipients.append(line.getOptionValue(DBToolOptions.EMAIL_RECIPIENTS_IF_COUNT_GT_ZERO_OPT));
		}
		return recipients;
	}

	private Date start;
	private StringBuilder output;
	private JavaMailSender mailSender;
	private static final ThreadLocal<Integer> linePrefixThreadNumber = new ThreadLocal<Integer>();

	public static void setLinePrefixThreadNumber(int threadNumber) {
		linePrefixThreadNumber.set(threadNumber);
	}

	public static void clearLinePrefixThreadNumber() {
		linePrefixThreadNumber.remove();
	}

	/**
	 * The text of an exception for the output. An error of the database can have the statement and the values of the row in
	 * it, and the output is stored with the job and mailed: it is reduced to the kind of the error, and logged as a whole.
	 */
	public static String getErrorMessage(Throwable t) {
		return logDatabaseError(t) ? DatabaseErrors.getDescription(t) + ", " + DATABASE_ERROR_DETAILS : t.getMessage();
	}

	/**
	 * Like {@link #getErrorMessage(Throwable)}, with the class of the exception.
	 */
	public static String getErrorText(Throwable t) {
		return logDatabaseError(t) ? DatabaseErrors.getDescription(t) + ", " + DATABASE_ERROR_DETAILS : t.toString();
	}

	/**
	 * Like {@link #getErrorMessage(Throwable)}, with the stack trace.
	 */
	public static String getErrorStackTrace(Throwable t) {
		return logDatabaseError(t) ? DatabaseErrors.getStackTrace(t) + "\n" + DATABASE_ERROR_DETAILS : CoreUtil.getStackTrace(t);
	}

	private static boolean logDatabaseError(Throwable t) {
		Throwable error = getLoggedError(t);
		if (DatabaseErrors.isDatabaseError(error)) {
			logger.error("database error", error);
			return true;
		}
		return false;
	}

	/**
	 * The text of a failed login can have the submitted JWT in it: if the login failed for another error, only that one.
	 */
	static Throwable getLoggedError(Throwable t) {
		Throwable result = t;
		for (Throwable cause = t; cause != null; cause = cause.getCause()) {
			if (cause instanceof AuthenticationException && cause.getCause() != null) {
				result = cause.getCause();
			}
		}
		return result;
	}

	public static int getCurrentThreadNumber() {
		String name = Thread.currentThread().getName();
		int dash = name.lastIndexOf('-');
		if (dash >= 0 && dash < name.length() - 1) {
			try {
				return Integer.parseInt(name.substring(dash + 1));
			} catch (NumberFormatException e) {
			}
		}
		return (int) Thread.currentThread().getId();
	}

	public JobOutput() {
		reset();
	}

	@Override
	public void addEmailAttachment(byte[] data, String mimeType, String fileName) {
		addEmailAttachment(data, mimeType, mimeType, fileName);
	}

	private void addEmailAttachment(byte[] data, String mimeType, String emailContentType, String fileName) {
		super.addEmailAttachment(data, emailContentType, fileName);
		if (this.job != null) {
			this.job.setDatas(data);
			this.job.setFileName(fileName);
			this.job.setMimeType(mimeType);
		}
	}

	/**
	 * The e-mail attachment names the encoding of the CSV data. The MIME type of the job file stays without it.
	 */
	public void addEmailCsvAttachment(byte[] data, String encoding) {
		addEmailAttachment(data, ExecUtil.CSV_MIMETYPE_STRING, ExecUtil.CSV_MIMETYPE_STRING + "; charset=" + Charset.forName(encoding).name(),
				getJobFileName(ExecUtil.CSV_FILENAME_EXTENSION));
	}

	public void addEmailXlsAttachment(byte[] data) {
		addEmailAttachment(data, CoreUtil.EXCEL_MIMETYPE_STRING, getJobFileName(CoreUtil.EXCEL_FILENAME_EXTENSION));
	}

	public void addEmailZipAttachment(byte[] data) {
		addEmailAttachment(data, Compress.ZIP_MIMETYPE_STRING, getJobFileName(XlsArchive.ZIP_FILENAME_EXTENSION));
	}

	public String getJobXlsFileName() {
		return getJobFileName(CoreUtil.EXCEL_FILENAME_EXTENSION);
	}

	private String getJobFileName(String extension) {
		if (job != null) {
			return MessageFormat.format(JOB_FILE_NAME_FORMAT, Long.toString(job.getId()), extension);
		}
		return null;
	}

	@Override
	protected String getEmailEncoding() {
		String encoding = null;
		try {
			encoding = ((org.springframework.mail.javamail.JavaMailSenderImpl) mailSender).getDefaultEncoding();
		} catch (Exception e) {
		}
		if (CommonUtil.isEmptyString(encoding)) {
			encoding = EMAIL_ENCODING;
		}
		return encoding;
	}

	public String getOutput() {
		return output.toString();
	}

	public Date getStart() {
		return start;
	}

	private void prepareEmail(MimeMessage mimeMessage, String subject, String emailAddresses) throws Exception {
		if (!CommonUtil.isEmptyString(emailAddresses)) {
			MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, false, getEmailEncoding());
			mimeMessageHelper.setSubject(subject);
			mimeMessageHelper.setText(output.toString());
			mimeMessageHelper.setFrom(Settings.getEmailExecFromAddress(jobDepartmentId), Settings.getEmailExecFromName(jobDepartmentId));
			String[] addresses = emailAddressSeparatorRegexp.split(emailAddresses, -1);
			for (int i = 0; i < addresses.length; i++) {
				if (!CommonUtil.isEmptyString(addresses[i])) {
					mimeMessageHelper.addTo(addresses[i].trim());
				}
			}
		}
	}

	public void printExecutionTime(boolean error) {
		println(error ? "ERROR OCCURRED" : "done" + " - execution time: " + ((new Date()).getTime() - start.getTime()) / 1000 + " seconds", true);
	}

	public void println(String line) {
		println(line, ALWAYS_PRINT_TIMESTAMP);
	}

	public void println(String line, boolean withTimestamp) {
		synchronized (this) {
			if (output.length() > 0) {
				output.append("\n");
			}
			String lineFormatted;
			Integer threadNumber = linePrefixThreadNumber.get();
			if (withTimestamp) {
				String timestamp = CommonUtil.formatDate(new Date(),
						ExecSettings.getString(ExecSettingCodes.DATETIME_PATTERN, ExecDefaultSettings.DATETIME_PATTERN));
				if (threadNumber != null) {
					lineFormatted = MessageFormat.format(LINE_FORMAT_WITH_TIMESTAMP_AND_THREAD, threadNumber, timestamp, line);
				} else {
					lineFormatted = MessageFormat.format(LINE_FORMAT_WITH_TIMESTAMP, timestamp, line);
				}
			} else if (threadNumber != null) {
				lineFormatted = MessageFormat.format(LINE_FORMAT_WITH_THREAD, threadNumber, line);
			} else {
				lineFormatted = MessageFormat.format(LINE_FORMAT, line);
			}
			output.append(lineFormatted);
			if (this.job == null) {
				System.out.println(lineFormatted);
			}
		}
	}

	public void updateJob() {
		if (this.job != null) {
			try {
				JobOutVO job = jobService.updateJob(auth, this.job);
				this.job.setVersion(job.getVersion());
			} catch (AuthenticationException | AuthorisationException | ServiceException e) {
				println(e.getMessage());
				this.job.setDatas(null);
				this.job.setFileName(null);
				this.job.setMimeType(null);
				// once more without the file, not with flushJob: it would end here again and again
				this.job.setStatus(JobStatus.FAILED);
				this.job.setJobOutput(output.toString());
				try {
					JobOutVO job = jobService.updateJob(auth, this.job);
					this.job.setVersion(job.getVersion());
				} catch (AuthenticationException | AuthorisationException | ServiceException exc) {
				}
			}
		}
	}

	public void flushJob() {
		if (this.job != null) {
			this.job.setJobOutput(output.toString());
		}
		updateJob();
	}

	public void flushJob(JobStatus status) {
		if (this.job != null) {
			this.job.setStatus(status);
		}
		flushJob();
	}

	public void setJobId(Long jobId) throws Exception {
		this.job = null;
		this.jobFile = null;
		this.jobDepartmentId = null;
		if (jobId != null) {
			JobOutVO job = jobService.getJob(auth, jobId);
			this.jobEmailRecipients = job.getEmailRecipients();
			this.jobDepartmentId = getDepartmentId(job);
			this.job = new JobUpdateVO();
			this.job.setId(jobId);
			this.job.setVersion(job.getVersion());
			if (job.getHasFile()) {
				jobFile = jobService.getJobFile(auth, jobId);
				this.job.setDatas(jobFile.getDatas());
				this.job.setFileName(jobFile.getFileName());
				this.job.setMimeType(jobFile.getContentType().getMimeType());
			}
			this.job.setStatus(JobStatus.PROCESSING);
			this.job.setJobOutput(null);
			updateJob();
		}
	}

	/**
	 * The department of a job: jobs of input fields and criteria have none.
	 */
	private static Long getDepartmentId(JobOutVO job) {
		if (job.getDepartment() != null) {
			return job.getDepartment().getId();
		} else if (job.getTrial() != null && job.getTrial().getDepartment() != null) {
			return job.getTrial().getDepartment().getId();
		} else if (job.getProband() != null && job.getProband().getDepartment() != null) {
			return job.getProband().getDepartment().getId();
		}
		return null;
	}

	public JobFileVO getJobFile() {
		return jobFile;
	}

	public void setAuthentication(AuthenticationVO auth) {
		this.auth = auth;
	}

	public void printPrelude(Option task) {
		String applicationName = Settings.getString(SettingCodes.APPLICATION_NAME, Bundle.SETTINGS, null);
		String applicationVersion = Settings.getString(SettingCodes.APPLICATION_VERSION, Bundle.SETTINGS, null);
		String instanceName = Settings.getInstanceName();
		if (!CommonUtil.isEmptyString(applicationName)) {
			println(applicationName);
		}
		if (!CommonUtil.isEmptyString(applicationVersion)) {
			println("version: " + applicationVersion);
		}
		if (!CommonUtil.isEmptyString(instanceName)) {
			println("instance: " + instanceName);
		}
		println("java.version: " + System.getProperty("java.version"));
		println("java.home: " + System.getProperty("java.home"));
		if (task != null && !CommonUtil.isEmptyString(task.getDescription())) {
			println(task.getDescription());
		}
	}

	public void printStarting() {
		println("starting...", true);
	}

	@Override
	public void reset() {
		super.reset();
		start = new Date();
		output = new StringBuilder();
		job = null;
		jobEmailRecipients = null;
		jobDepartmentId = null;
		jobFile = null;
		auth = null;
	}

	public int send(String subjectFormat, Option task, CommandLine line, boolean send) throws Exception {
		if (line != null) {
			StringBuilder recipients = getEmailRecipients(line, send);
			if (recipients.length() > 0) {
				MimeMessage mimeMessage = mailSender.createMimeMessage();
				prepareEmail(mimeMessage, MessageFormat.format(subjectFormat, task.getDescription()), recipients.toString());
				int toCount = prepareMultipart(mimeMessage, output.toString());
				if (toCount > 0) {
					mailSender.send(mimeMessage);
				}
				return toCount;
			}
		}
		return 0;
	}

	public void setMailSender(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	public void setOutput(String output) {
		this.output = new StringBuilder(output);
	}

	public void setStart(Date start) {
		this.start = (start == null ? new Date() : start);
	}
}
