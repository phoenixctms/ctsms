package org.phoenixctms.ctsms.executable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.phoenixctms.ctsms.domain.Job;
import org.phoenixctms.ctsms.domain.JobDao;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.security.AuthTokenManager;
import org.phoenixctms.ctsms.security.Authenticator;
import org.phoenixctms.ctsms.service.user.UserService;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DBToolOptions;
import org.phoenixctms.ctsms.util.ExecUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.util.SecretStore;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * The job dispatcher: runs the pending recurring jobs of a department, as its cron user.
 *
 * All database work (authentication, finding the jobs, building a job's command with a JWT) runs in short transactions:
 * DBTool has no session otherwise, and a JWT is signed with the key of the user's department, a lazy association. A job
 * runs after the commit, so no transaction stays open while it runs.
 */
public class JobRunner {

	/**
	 * Jobs of a department failed; the others were still run.
	 */
	public static class JobsFailedException extends Exception {

		private final long executed;

		private JobsFailedException(String message, long executed) {
			super(message);
			this.executed = executed;
		}

		public long getExecuted() {
			return executed;
		}
	}

	// the statuses of a job the dispatcher may (re)start; a job PROCESSING runs already (e.g. started by a user meanwhile):
	private final static JobStatus[] STARTABLE_STATUSES = new JobStatus[] { JobStatus.CREATED, JobStatus.FAILED, JobStatus.OK };
	@Autowired
	private JobDao jobDao;
	@Autowired
	private UserService userService;
	@Autowired
	private PlatformTransactionManager transactionManager;
	private JobOutput jobOutput;
	private Authenticator authenticator;

	public JobRunner() {
	}

	private void authenticate(AuthenticationVO auth) {
		try {
			// the credentials of a JWT are resolved into auth on the first authentication:
			authenticator.authenticate(auth);
		} catch (Exception e) {
			throw new IllegalArgumentException(e.getMessage(), e);
		}
	}

	private static boolean isStartable(Job job) {
		for (JobStatus status : STARTABLE_STATUSES) {
			if (status.equals(job.getStatus())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Whether a process with the argument -jid=&lt;job id&gt; (every command format of a dispatched job has it) runs on this
	 * host. Null if that cannot be told: the platform shows no process arguments (e.g. Windows).
	 * The arguments of a very long command line (java with its class path) are not shown, those of the dbtool script or
	 * perl process that was started are.
	 */
	private static Boolean isJobProcessRunning(Long jobId) {
		String argument = "-jid=" + Long.toString(jobId);
		List<String[]> arguments = ProcessHandle.allProcesses().map(process -> process.info().arguments().orElse(null)).filter(args -> args != null)
				.collect(Collectors.toList());
		if (arguments.isEmpty()) {
			return null;
		}
		return arguments.stream().flatMap(Arrays::stream).anyMatch(arg -> arg.equals(argument) || arg.equals("-" + argument));
	}

	/**
	 * A job left PROCESSING by a process that is gone (killed, or the host went down) would never run again: it is set to
	 * FAILED, so it can be started like any other failed job.
	 */
	private void recoverInterrupted(TransactionTemplate transactionTemplate, Long jobId) {
		Boolean processing = transactionTemplate.execute(status -> {
			Job job = jobDao.load(jobId);
			return job != null && JobStatus.PROCESSING.equals(job.getStatus());
		});
		// the status is read before the processes, and again when it is set: a job that ends meanwhile keeps its result
		if (processing && Boolean.FALSE.equals(isJobProcessRunning(jobId))) {
			jobOutput.println("job ID " + Long.toString(jobId) + ": its process is gone, set to " + JobStatus.FAILED);
			markFailed(transactionTemplate, jobId, "the process of the last run is gone (interrupted)");
		}
	}

	/**
	 * A job whose process failed but which still is PROCESSING (e.g. the process could not report its end) is set to FAILED.
	 */
	private void markFailed(TransactionTemplate transactionTemplate, Long jobId, String message) {
		try {
			transactionTemplate.execute(status -> {
				Job job = jobDao.load(jobId);
				if (job != null && JobStatus.PROCESSING.equals(job.getStatus())) {
					job.setStatus(JobStatus.FAILED);
					job.setJobOutput((job.getJobOutput() != null ? job.getJobOutput() + "\n" : "") + "job dispatcher: " + message);
					jobDao.update(job);
				}
				return null;
			});
		} catch (Exception e) {
			jobOutput.println("job ID " + Long.toString(jobId) + ": status not updated: " + JobOutput.getErrorMessage(e));
		}
	}

	public long processJobs(AuthenticationVO auth, Boolean frequent, Boolean daily, Boolean weekly, Boolean monthly) throws Exception {
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		// the login: a failure is reported without the credentials (e.g. "invalid JWT <jwt>" of a secret login) and without
		// its cause, whose message holds them too
		String jwt = auth.getJwt();
		try {
			transactionTemplate.execute(status -> {
				authenticate(auth);
				return null;
			});
		} catch (Exception e) {
			AuthenticationVO masked = new AuthenticationVO();
			masked.setJwt(jwt);
			masked.setPassword(auth.getPassword());
			throw new IllegalArgumentException(maskCredentials(JobOutput.getErrorMessage(e), masked));
		}
		ArrayList<Long> jobIds = transactionTemplate.execute(status -> {
			authenticate(auth);
			UserOutVO userVO;
			try {
				userVO = userService.getUser(auth, CoreUtil.getUser().getId(), null, null, null);
			} catch (Exception e) {
				throw new IllegalArgumentException(e.getMessage(), e);
			}
			jobOutput.println("department: " + userVO.getDepartment().getName() + " (user " + userVO.getName() + ")");
			ArrayList<Long> result = new ArrayList<Long>();
			Iterator<Job> jobsIt = jobDao.findPending(userVO.getDepartment().getId(), frequent, daily, weekly, monthly).iterator();
			while (jobsIt.hasNext()) {
				result.add(jobsIt.next().getId());
			}
			return result;
		});
		long count = 0l;
		int failed = 0;
		Iterator<Long> jobIdsIt = jobIds.iterator();
		while (jobIdsIt.hasNext()) {
			Long jobId = jobIdsIt.next();
			CoreUtil.JobCommand command = null;
			try {
				recoverInterrupted(transactionTemplate, jobId);
				// the job is read again right before it runs (it may have been deleted or started meanwhile), and the JWT is
				// made then, so it is still valid when jobs before it took long:
				command = transactionTemplate.execute(status -> {
					authenticate(auth);
					Job job = jobDao.load(jobId);
					if (job == null) {
						jobOutput.println("job ID " + Long.toString(jobId) + " skipped: deleted meanwhile");
						return null;
					} else if (!isStartable(job)) {
						jobOutput.println("job ID " + Long.toString(jobId) + " skipped: " + job.getStatus());
						return null;
					}
					return CoreUtil.getJobCommand(auth, job, authenticator);
				});
				if (command != null) {
					jobOutput.println("running job ID " + Long.toString(jobId));
					CoreUtil.runJobCommand(command, true);
					count += 1l;
				}
			} catch (Exception e) {
				// the other jobs of the department still run:
				failed++;
				String message = JobOutput.getErrorMessage(e);
				jobOutput.println("job ID " + Long.toString(jobId) + " failed: " + message);
				// if it was started here: a job that is PROCESSING otherwise is run by another process
				if (command != null) {
					markFailed(transactionTemplate, jobId, message);
				}
			}
		}
		jobOutput.println(count + " jobs executed" + (failed > 0 ? ", " + failed + " failed" : ""));
		if (failed > 0) {
			throw new JobsFailedException(failed + " jobs failed (" + count + " jobs executed)", count);
		}
		return count;
	}

	/**
	 * Runs the pending jobs of every department that has a secret with the credentials of its cron user in the
	 * given sub-directory of the secret store (one cron line per schedule for all departments, e.g. -rwj -asd cron).
	 * A department whose credentials fail (e.g. a changed password, a locked user) is skipped, the others still run.
	 */
	public long processJobsOfSecrets(String secretsDirectory, String propertiesFile, Boolean frequent, Boolean daily, Boolean weekly, Boolean monthly)
			throws Exception {
		List<String> names = SecretStore.list(secretsDirectory);
		jobOutput.println(names.size() + " department credentials in secrets directory " + secretsDirectory);
		String task = "-" + (Boolean.TRUE.equals(frequent) ? DBToolOptions.RUN_FREQUENT_JOBS_OPT
				: Boolean.TRUE.equals(daily) ? DBToolOptions.RUN_DAILY_JOBS_OPT
						: Boolean.TRUE.equals(weekly) ? DBToolOptions.RUN_WEEKLY_JOBS_OPT : DBToolOptions.RUN_MONTHLY_JOBS_OPT);
		// one DBTool per department, in parallel: a long job of one department does not delay the others, and each holds the
		// lock of its department (a start overlapping a department still running skips that department only)
		// the children use the same properties file (-pf) as this run
		ArrayList<String> arguments = new ArrayList<String>();
		arguments.add(task);
		if (!CommonUtil.isEmptyString(propertiesFile)) {
			arguments.add("-" + DBToolOptions.PROPERTIES_FILE_OPT);
			arguments.add(propertiesFile);
		}
		arguments.add("-" + DBToolOptions.AUTH_SECRET_OPT);
		ArrayList<Process> processes = new ArrayList<Process>(names.size());
		ArrayList<String> started = new ArrayList<String>(names.size());
		int failed = 0;
		int skipped = 0;
		// the first secret (by name) of each cron user: a copy of a secret (e.g. cron/mysite.bak) would run the department twice
		HashMap<String, String> secretByCronUser = new HashMap<String, String>();
		Iterator<String> it = names.iterator();
		while (it.hasNext()) {
			String name = it.next();
			String cronUser = getCronUserKey(name);
			if (cronUser != null) {
				String first = secretByCronUser.putIfAbsent(cronUser, name);
				if (first != null) {
					skipped++;
					jobOutput.println("secret " + name + ": skipped, same cron " + cronUser + " as secret " + first);
					continue;
				}
			}
			ArrayList<String> command = new ArrayList<String>(arguments);
			command.add(name);
			ProcessBuilder processBuilder = new ProcessBuilder(CoreUtil.getDbToolCommand(command.toArray(new String[command.size()])));
			processBuilder.inheritIO(); // the output of each department goes to the log of this run
			try {
				processes.add(processBuilder.start());
				started.add(name);
				jobOutput.println("secret " + name + ": " + task + " started");
			} catch (IOException | RuntimeException e) {
				// the other departments are still started
				failed++;
				jobOutput.println("secret " + name + ": " + task + " could not be started: " + e.getMessage());
			}
		}
		for (int i = 0; i < processes.size(); i++) {
			int exitValue = processes.get(i).waitFor();
			if (exitValue != 0) {
				failed++;
				jobOutput.println("secret " + started.get(i) + ": " + task + " failed (exit value " + exitValue + ")");
			}
		}
		if (failed > 0) {
			throw new Exception(failed + " of " + (names.size() - skipped) + " departments failed");
		}
		return names.size() - skipped;
	}

	/**
	 * The cron user a secret logs in as: the user id of its JWT (the subject, which stays the same when the user is renamed,
	 * while the username claim keeps the old name), or the username of a username/password secret. A JWT and a
	 * username/password secret of the same user give different keys, so both are started (the department lock still
	 * skips the second one). Null if the secret cannot be read: the department's DBTool then reports the error.
	 */
	private static String getCronUserKey(String secretName) {
		try {
			AuthenticationVO auth = ExecUtil.getAuthenticationFromSecret(secretName);
			if (!CommonUtil.isEmptyString(auth.getJwt())) {
				String userId = AuthTokenManager.getSubject(auth.getJwt());
				return userId != null ? "user id " + userId : null;
			}
			return !CommonUtil.isEmptyString(auth.getUsername()) ? "user " + auth.getUsername() : null;
		} catch (IOException | RuntimeException e) {
			return null;
		}
	}

	/**
	 * A message without the credentials (e.g. "invalid JWT <jwt>"), for the log.
	 */
	private static String maskCredentials(String message, AuthenticationVO auth) {
		if (message != null && auth != null && !CommonUtil.isEmptyString(auth.getJwt())) {
			message = message.replace(auth.getJwt(), "***");
		}
		if (message != null && auth != null && !CommonUtil.isEmptyString(auth.getPassword())) {
			message = message.replace(auth.getPassword(), "***");
		}
		return message;
	}

	public void setAuthenticator(Authenticator authenticator) {
		this.authenticator = authenticator;
	}

	public void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
