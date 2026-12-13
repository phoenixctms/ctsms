package org.phoenixctms.ctsms.web.jersey.wrapper;

import java.io.Serializable;

import org.phoenixctms.ctsms.vo.DepartmentInVO;

/**
 * Request body of POST department: a new site with its password, as the site main tab.
 */
public class AddDepartmentWrapper implements Serializable {

	private DepartmentInVO department;
	private String plainNewDepartmentPassword;
	/**
	 * true: write the password secret departments/&lt;name l10n key&gt; with the site password, otherwise nothing.
	 */
	private Boolean passwordSecret;

	public DepartmentInVO getDepartment() {
		return department;
	}

	public Boolean getPasswordSecret() {
		return passwordSecret;
	}

	public String getPlainNewDepartmentPassword() {
		return plainNewDepartmentPassword;
	}

	public void setDepartment(DepartmentInVO department) {
		this.department = department;
	}

	public void setPasswordSecret(Boolean passwordSecret) {
		this.passwordSecret = passwordSecret;
	}

	public void setPlainNewDepartmentPassword(String plainNewDepartmentPassword) {
		this.plainNewDepartmentPassword = plainNewDepartmentPassword;
	}
}
