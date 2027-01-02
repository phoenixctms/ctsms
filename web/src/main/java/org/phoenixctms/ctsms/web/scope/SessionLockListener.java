package org.phoenixctms.ctsms.web.scope;

import java.io.Serializable;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

/**
 * Gives every session an object to lock on, before a second request can know the session. Servers do not promise that requests of a
 * session get the same {@code HttpSession} object.
 */
public class SessionLockListener implements HttpSessionListener {

	static final String ATTRIBUTE = SessionLockListener.class.getName() + ".LOCK";

	private static class Lock implements Serializable {

		private static final long serialVersionUID = 1L;
	}

	@Override
	public void sessionCreated(HttpSessionEvent event) {
		event.getSession().setAttribute(ATTRIBUTE, new Lock());
	}
}
