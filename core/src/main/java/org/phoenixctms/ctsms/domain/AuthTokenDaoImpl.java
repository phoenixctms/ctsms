// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
/**
 * This is only generated once! It will never be overwritten.
 * You can (and have to!) safely modify it by hand.
 */
package org.phoenixctms.ctsms.domain;

import java.util.Collection;

import org.phoenixctms.ctsms.query.criteria.Criteria;
import org.phoenixctms.ctsms.query.criteria.Order;
import org.phoenixctms.ctsms.query.criteria.Restrictions;
import org.phoenixctms.ctsms.vo.AuthTokenOutVO;

/**
 * @see AuthToken
 */
public class AuthTokenDaoImpl
		extends AuthTokenDaoBase {

	private Criteria createAuthTokenCriteria() {
		return this.createCriteria(AuthToken.class);
	}

	/**
	 * The tokens without expiry issued for a password, newest first.
	 */
	@Override
	protected Collection<AuthToken> handleFindByPassword(Long passwordId) {
		Criteria authTokenCriteria = createAuthTokenCriteria();
		if (passwordId != null) {
			authTokenCriteria.add(Restrictions.eq("password.id", passwordId.longValue()));
		}
		authTokenCriteria.addOrder(Order.desc("created"));
		authTokenCriteria.addOrder(Order.desc("id"));
		return authTokenCriteria.list();
	}

	/**
	 * Tokens are issued by AuthTokenManager only, never created from an output VO.
	 */
	@Override
	public AuthToken authTokenOutVOToEntity(AuthTokenOutVO authTokenOutVO) {
		throw new UnsupportedOperationException("org.phoenixctms.ctsms.domain.authTokenOutVOToEntity(AuthTokenOutVO) not yet implemented.");
	}

	@Override
	public void toAuthTokenOutVO(AuthToken source, AuthTokenOutVO target) {
		super.toAuthTokenOutVO(source, target);
		if (source.getCreated() != null) {
			target.setCreated(source.getCreated());
		}
		if (source.getLastUsed() != null) {
			target.setLastUsed(source.getLastUsed());
		}
	}
}
