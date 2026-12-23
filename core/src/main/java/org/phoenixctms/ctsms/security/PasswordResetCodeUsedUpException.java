// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

/**
 * The new password of a password reset was refused, and the code is used up by that: another one has to be requested.
 */
public class PasswordResetCodeUsedUpException extends IllegalArgumentException {

	private static final long serialVersionUID = 1L;

	public PasswordResetCodeUsedUpException(String message) {
		super(message);
	}
}
