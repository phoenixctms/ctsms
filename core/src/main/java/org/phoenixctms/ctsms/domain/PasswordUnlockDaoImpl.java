// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2017.
/**
 * This is only generated once! It will never be overwritten.
 * You can (and have to!) safely modify it by hand.
 */
package org.phoenixctms.ctsms.domain;

import java.util.Collection;

import org.phoenixctms.ctsms.query.criteria.Criteria;
import org.phoenixctms.ctsms.query.criteria.Order;
import org.phoenixctms.ctsms.query.criteria.Restrictions;

/**
 * @see PasswordUnlock
 */
public class PasswordUnlockDaoImpl
		extends PasswordUnlockDaoBase {

	/**
	 * The unlock keys of a password, newest first.
	 */
	@Override
	protected Collection<PasswordUnlock> handleFindByPassword(Long passwordId) {
		Criteria passwordUnlockCriteria = this.createCriteria(PasswordUnlock.class);
		if (passwordId != null) {
			passwordUnlockCriteria.add(Restrictions.eq("password.id", passwordId.longValue()));
		}
		passwordUnlockCriteria.addOrder(Order.desc("created"));
		passwordUnlockCriteria.addOrder(Order.desc("id"));
		return passwordUnlockCriteria.list();
	}
}
