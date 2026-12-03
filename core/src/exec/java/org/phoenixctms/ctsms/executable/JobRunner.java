package org.phoenixctms.ctsms.executable;

import java.util.ArrayList;
import java.util.Iterator;

import org.phoenixctms.ctsms.domain.Job;
import org.phoenixctms.ctsms.domain.JobDao;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.security.Authenticator;
import org.phoenixctms.ctsms.service.user.UserService;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

public class JobRunner {

	@Autowired
	private UserDao userDao;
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

	public long processJobs(AuthenticationVO auth, Boolean frequent, Boolean daily, Boolean weekly, Boolean monthly) throws Exception {
		UserOutVO userVO = null;
		try {
			userVO = userService.getUser(auth, userDao.searchUniqueName(auth.getUsername()).getId(), null, null, null);
			jobOutput.println("department: " + userVO.getDepartment().getName());
		} catch (Exception e) {
		}
		authenticator.authenticate(auth, false);
		long count = 0l;
		if (userVO != null) {
			ArrayList<Long> jobIds = new ArrayList<Long>();
			Iterator<Job> jobsIt = jobDao.findPending(userVO.getDepartment().getId(), frequent, daily, weekly, monthly).iterator();
			while (jobsIt.hasNext()) {
				jobIds.add(jobsIt.next().getId());
			}
			TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
			Iterator<Long> jobIdsIt = jobIds.iterator();
			while (jobIdsIt.hasNext()) {
				Long jobId = jobIdsIt.next();
				jobOutput.println("running job ID " + Long.toString(jobId));
				// the command (with a JWT signed with the key of the user's department) is built in a session, as the user
				// and the job have lazy associations; the job runs after the commit, so no transaction stays open meanwhile:
				String[] command = transactionTemplate.execute(status -> {
					try {
						authenticator.authenticate(auth, false);
					} catch (Exception e) {
						throw new IllegalArgumentException(e.getMessage(), e);
					}
					return CoreUtil.getJobCommand(auth, jobDao.load(jobId), authenticator);
				});
				CoreUtil.runJobCommand(command, true);
				count += 1l;
			}
		}
		jobOutput.println(count + " jobs executed");
		return count;
	}

	public void setAuthenticator(Authenticator authenticator) {
		this.authenticator = authenticator;
	}

	public void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
