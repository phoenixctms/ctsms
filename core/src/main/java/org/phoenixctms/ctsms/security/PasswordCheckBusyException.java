package org.phoenixctms.ctsms.security;

/**
 * Too many slow password derivations are running and waiting already (see CryptoUtil.deriveMasterKey): this one is
 * refused at once, so the calls waiting for a derivation cannot take all database connections.
 */
public class PasswordCheckBusyException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public PasswordCheckBusyException(String message) {
		super(message);
	}
}
