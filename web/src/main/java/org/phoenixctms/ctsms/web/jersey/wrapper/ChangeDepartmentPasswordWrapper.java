package org.phoenixctms.ctsms.web.jersey.wrapper;

import java.io.Serializable;

/**
 * Request body of POST department/{id}/password: a new site password, as the site password tab.
 */
public class ChangeDepartmentPasswordWrapper implements Serializable {

	private String plainNewDepartmentPassword;
	private String plainOldDepartmentPassword;
	/**
	 * true: write the password secret departments/&lt;name l10n key&gt; with the new password, false: delete it, null
	 * (left out): update it if it exists.
	 */
	private Boolean passwordSecret;

	public Boolean getPasswordSecret() {
		return passwordSecret;
	}

	public String getPlainNewDepartmentPassword() {
		return plainNewDepartmentPassword;
	}

	public String getPlainOldDepartmentPassword() {
		return plainOldDepartmentPassword;
	}

	public void setPasswordSecret(Boolean passwordSecret) {
		this.passwordSecret = passwordSecret;
	}

	public void setPlainNewDepartmentPassword(String plainNewDepartmentPassword) {
		this.plainNewDepartmentPassword = plainNewDepartmentPassword;
	}

	public void setPlainOldDepartmentPassword(String plainOldDepartmentPassword) {
		this.plainOldDepartmentPassword = plainOldDepartmentPassword;
	}
}
