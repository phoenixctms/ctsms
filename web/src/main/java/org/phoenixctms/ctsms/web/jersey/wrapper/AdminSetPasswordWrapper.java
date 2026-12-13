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
	/**
	 * true: write the Signup secret file signup/&lt;user name&gt; (username= and the new password), false: delete it,
	 * null (left out): leave it as it is (an existing one gets the new password like any credential secret).
	 */
	private Boolean signupSecret;

	public PasswordInVO getPassword() {
		return password;
	}

	public String getPlainDepartmentPassword() {
		return plainDepartmentPassword;
	}

	public boolean isResetOtpSecret() {
		return resetOtpSecret;
	}

	public Boolean getSignupSecret() {
		return signupSecret;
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

	public void setSignupSecret(Boolean signupSecret) {
		this.signupSecret = signupSecret;
	}
}
