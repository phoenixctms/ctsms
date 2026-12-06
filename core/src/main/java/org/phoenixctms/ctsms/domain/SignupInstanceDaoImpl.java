// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2017.
/**
 * This is only generated once! It will never be overwritten.
 * You can (and have to!) safely modify it by hand.
 */
package org.phoenixctms.ctsms.domain;

import java.util.Collection;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.SignupInstanceInVO;
import org.phoenixctms.ctsms.vo.SignupInstanceOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;

/**
 * The settings of a Signup web app of bulk-processor, by its signup instance name.
 *
 * @see SignupInstance
 */
public class SignupInstanceDaoImpl
		extends SignupInstanceDaoBase {

	private static final String REPORTED_SITE_SEPARATOR = "\n";

	/**
	 * The site keys reported by Signup (the sites of its settings.yml), stored one per line.
	 */
	public static String toReportedSiteList(Collection<String> reportedSites) {
		if (reportedSites == null || reportedSites.size() == 0) {
			return null;
		}
		StringBuilder result = new StringBuilder();
		for (String site : reportedSites) {
			if (!CommonUtil.isEmptyString(site)) {
				if (result.length() > 0) {
					result.append(REPORTED_SITE_SEPARATOR);
				}
				result.append(site.trim());
			}
		}
		return result.length() > 0 ? result.toString() : null;
	}

	private static void addReportedSites(String reportedSiteList, Collection<String> target) {
		if (!CommonUtil.isEmptyString(reportedSiteList)) {
			for (String site : reportedSiteList.split(REPORTED_SITE_SEPARATOR)) {
				if (site.length() > 0) {
					target.add(site);
				}
			}
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void toSignupInstanceInVO(
			SignupInstance source,
			SignupInstanceInVO target) {
		super.toSignupInstanceInVO(source, target);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public SignupInstanceInVO toSignupInstanceInVO(final SignupInstance entity) {
		return super.toSignupInstanceInVO(entity);
	}

	private SignupInstance loadSignupInstanceFromSignupInstanceInVO(SignupInstanceInVO signupInstanceInVO) {
		SignupInstance signupInstance = null;
		Long id = signupInstanceInVO.getId();
		if (id != null) {
			signupInstance = this.load(id);
		}
		if (signupInstance == null) {
			signupInstance = SignupInstance.Factory.newInstance();
		}
		return signupInstance;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public SignupInstance signupInstanceInVOToEntity(SignupInstanceInVO signupInstanceInVO) {
		SignupInstance entity = this.loadSignupInstanceFromSignupInstanceInVO(signupInstanceInVO);
		this.signupInstanceInVOToEntity(signupInstanceInVO, entity, true);
		return entity;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void signupInstanceInVOToEntity(
			SignupInstanceInVO source,
			SignupInstance target,
			boolean copyIfNull) {
		super.signupInstanceInVOToEntity(source, target, copyIfNull);
		if (target.getSettings() == null) {
			target.setSettings("");
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void toSignupInstanceOutVO(
			SignupInstance source,
			SignupInstanceOutVO target) {
		super.toSignupInstanceOutVO(source, target);
		target.getReportedSites().clear();
		addReportedSites(source.getReportedSiteList(), target.getReportedSites());
		User modifiedUser = source.getModifiedUser();
		if (modifiedUser != null) {
			target.setModifiedUser(this.getUserDao().toUserOutVO(modifiedUser));
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public SignupInstanceOutVO toSignupInstanceOutVO(final SignupInstance entity) {
		return super.toSignupInstanceOutVO(entity);
	}

	private SignupInstance loadSignupInstanceFromSignupInstanceOutVO(SignupInstanceOutVO signupInstanceOutVO) {
		SignupInstance signupInstance = this.load(signupInstanceOutVO.getId());
		if (signupInstance == null) {
			signupInstance = SignupInstance.Factory.newInstance();
		}
		return signupInstance;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public SignupInstance signupInstanceOutVOToEntity(SignupInstanceOutVO signupInstanceOutVO) {
		SignupInstance entity = this.loadSignupInstanceFromSignupInstanceOutVO(signupInstanceOutVO);
		this.signupInstanceOutVOToEntity(signupInstanceOutVO, entity, true);
		return entity;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void signupInstanceOutVOToEntity(
			SignupInstanceOutVO source,
			SignupInstance target,
			boolean copyIfNull) {
		super.signupInstanceOutVOToEntity(source, target, copyIfNull);
		String reportedSiteList = toReportedSiteList(source.getReportedSites());
		if (reportedSiteList != null || copyIfNull) {
			target.setReportedSiteList(reportedSiteList);
		}
		UserOutVO modifiedUserVO = source.getModifiedUser();
		if (modifiedUserVO != null) {
			target.setModifiedUser(this.getUserDao().userOutVOToEntity(modifiedUserVO));
		} else if (copyIfNull) {
			target.setModifiedUser(null);
		}
	}
}
