package org.phoenixctms.ctsms.util;

import java.io.FileNotFoundException;
import java.lang.reflect.Proxy;
import java.sql.BatchUpdateException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;

import org.hibernate.exception.ConstraintViolationException;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.service.shared.JobService;
import org.phoenixctms.ctsms.vo.JobOutVO;
import org.phoenixctms.ctsms.vo.JobUpdateVO;
import org.springframework.dao.DataIntegrityViolationException;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * What the output of a job, which is stored and mailed, gets of an exception.
 */
public class JobOutput_errorTest {

	private final static String STATEMENT = "insert into zip (zip, city) values ('SECRET')";

	private static void assertReduced(String text, String... parts) {
		Assert.assertFalse(text.contains("SECRET") || text.contains("insert into") || text.contains("Detail"), text);
		Assert.assertTrue(text.startsWith("database error: ") && text.endsWith("details are in the log"), text);
		for (String part : parts) {
			Assert.assertTrue(text.contains(part), text);
		}
	}

	@Test
	public void testDatabaseErrorReduced() {
		SQLException cause = new SQLException("ERROR: duplicate key value\n  Detail: Key (zip)=(SECRET) already exists.", "23505");
		BatchUpdateException batch = new BatchUpdateException("Batch entry 0 " + STATEMENT + " was aborted: " + cause.getMessage(), "23505", new int[0], cause);
		ConstraintViolationException constraintViolation = new ConstraintViolationException("could not execute batch [" + batch.getMessage() + "]", batch, STATEMENT, "zip_key");
		for (Exception e : new Exception[] { cause, batch, constraintViolation, new DataIntegrityViolationException(constraintViolation.getMessage(), constraintViolation),
				// as the importers and the job dispatcher wrap them
				new IllegalArgumentException("line 5: error reading line", constraintViolation),
				new IllegalArgumentException(constraintViolation.getMessage(), constraintViolation) }) {
			assertReduced(JobOutput.getErrorMessage(e), e.getClass().getName(), ", SQL state 23505");
			assertReduced(JobOutput.getErrorText(e), e.getClass().getName(), ", SQL state 23505");
			assertReduced(JobOutput.getErrorStackTrace(e), e.getClass().getName(), ", SQL state 23505", "\n\tat " + JobOutput_errorTest.class.getName() + ".testDatabaseErrorReduced");
		}
		assertReduced(JobOutput.getErrorMessage(constraintViolation), ", constraint zip_key");
	}

	@Test
	public void testOtherErrorsKept() {
		for (Exception e : new Exception[] { new FileNotFoundException("/tmp/a.csv (No such file or directory)"), new IllegalArgumentException("username required"),
				new ServiceException("database error: the operation failed"), new IllegalArgumentException("line 5: error reading line", new ServiceException("trial is locked")),
				new NullPointerException() }) {
			Assert.assertEquals(JobOutput.getErrorMessage(e), e.getMessage());
			Assert.assertEquals(JobOutput.getErrorText(e), e.toString());
			Assert.assertEquals(JobOutput.getErrorStackTrace(e), CoreUtil.getStackTrace(e));
		}
	}

	/**
	 * A job that cannot be stored (e.g. deleted meanwhile): one more try, as failed and without the file.
	 */
	@Test
	public void testJobNotStored() throws Exception {
		ArrayList<JobStatus> statuses = new ArrayList<JobStatus>();
		JobOutput jobOutput = new JobOutput();
		jobOutput.jobService = (JobService) Proxy.newProxyInstance(JobService.class.getClassLoader(), new Class<?>[] { JobService.class }, (proxy, method, args) -> {
			if ("getJob".equals(method.getName())) {
				JobOutVO job = new JobOutVO();
				job.setHasFile(false);
				return job;
			}
			JobUpdateVO job = (JobUpdateVO) args[1];
			statuses.add(job.getStatus());
			if (JobStatus.PROCESSING.equals(job.getStatus())) {
				return new JobOutVO();
			}
			throw new ServiceException("invalid job ID");
		});
		jobOutput.setJobId(1L);
		jobOutput.flushJob(JobStatus.OK);
		Assert.assertEquals(statuses, Arrays.asList(JobStatus.PROCESSING, JobStatus.OK, JobStatus.FAILED));
		Assert.assertEquals(jobOutput.getOutput(), "invalid job ID");
	}

	/**
	 * A login that failed because of the database: neither the JWT nor the values, in the output and in the logged exception.
	 */
	@Test
	public void testDatabaseErrorOfLogin() {
		SQLException databaseError = new SQLException("ERROR: some statement", "57014");
		AuthenticationException login = new AuthenticationException("invalid JWT abc.def.ghi");
		login.initCause(databaseError);
		for (Exception e : Arrays.asList(login, new IllegalArgumentException(login.getMessage(), login))) {
			for (String text : Arrays.asList(JobOutput.getErrorMessage(e), JobOutput.getErrorText(e), JobOutput.getErrorStackTrace(e))) {
				Assert.assertTrue(text.contains("SQL state 57014"), text);
				Assert.assertFalse(text.contains("abc.def.ghi"), text);
				Assert.assertFalse(text.contains("some statement"), text);
			}
			Assert.assertSame(JobOutput.getLoggedError(e), databaseError);
		}
		// any other failed login stays as it is:
		AuthenticationException wrongPassword = new AuthenticationException("wrong password");
		Assert.assertEquals(JobOutput.getErrorMessage(wrongPassword), "wrong password");
	}
}
