package org.phoenixctms.ctsms.executable.migration;

import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.executable.DepartmentManager;
import org.phoenixctms.ctsms.security.Authenticator;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.service.user.UserService;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;

public abstract class EncryptedFieldInitializer {

	protected JobOutput jobOutput;
	@Autowired
	private UserDao userDao;
	@Autowired
	private DepartmentDao departmentDao;
	@Autowired
	private UserService userService;
	@Autowired
	private PlatformTransactionManager transactionManager;
	private Authenticator authenticator;

	protected void authenticate(AuthenticationVO auth) throws Exception {
		DepartmentManager.authenticate(transactionManager, authenticator, auth);
		// the service call clears the login:
		UserOutVO userVO = userService.getUser(auth, CoreUtil.getUser().getId(), null, null, null);
		DepartmentManager.authenticate(transactionManager, authenticator, auth);
		UserContext context = CoreUtil.getUserContext();
		Department department = departmentDao.load(userVO.getDepartment().getId());
		context.setDepartmentKey(CryptoUtil.getDepartmentKey(CryptoUtil.decryptDepartmentKey(department, context.getPlainDepartmentPassword())));
	}

	public void setAuthenticator(Authenticator authenticator) {
		this.authenticator = authenticator;
	}

	public void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}

	public abstract long update(AuthenticationVO auth) throws Exception;
}
