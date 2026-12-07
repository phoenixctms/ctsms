package org.phoenixctms.ctsms.web.jersey.wrapper;

import java.io.Serializable;

import org.phoenixctms.ctsms.vo.PasswordInVO;

/**
 * Request body of POST user/{id}/password: a new password of a user set by an admin, as the password tab.
 */
public class AdminSetPasswordWrapper implements Serializable {

	private PasswordInVO password;
	private String plainDepartmentPassword;
	private boolean resetOtpSecret;

	public PasswordInVO getPassword() {
		return password;
	}

	public String getPlainDepartmentPassword() {
		return plainDepartmentPassword;
	}

	public boolean isResetOtpSecret() {
		return resetOtpSecret;
	}

	public void setPassword(PasswordInVO password) {
		this.password = password;
	}

	public void setPlainDepartmentPassword(String plainDepartmentPassword) {
		this.plainDepartmentPassword = plainDepartmentPassword;
	}

	public void setResetOtpSecret(boolean resetOtpSecret) {
		this.resetOtpSecret = resetOtpSecret;
	}
}
