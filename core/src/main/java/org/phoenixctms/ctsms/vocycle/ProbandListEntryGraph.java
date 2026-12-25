package org.phoenixctms.ctsms.vocycle;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Locale;

import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.ProbandDao;
import org.phoenixctms.ctsms.domain.ProbandGroup;
import org.phoenixctms.ctsms.domain.ProbandGroupDao;
import org.phoenixctms.ctsms.domain.ProbandListEntry;
import org.phoenixctms.ctsms.domain.ProbandListEntryDaoImpl;
import org.phoenixctms.ctsms.domain.ProbandListStatusEntry;
import org.phoenixctms.ctsms.domain.ProbandListStatusEntryDao;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandListStatusEntryOutVO;

public class ProbandListEntryGraph extends GraphCycle1Helper<ProbandListEntry, ProbandListEntryOutVO, ProbandListStatusEntry, ProbandListStatusEntryOutVO> {

	private static final boolean LIMIT_A_INSTANCES = true;
	private static final int MAX_A_INSTANCES = 1;
	private ProbandListEntryDaoImpl probandListEntryDaoImpl;
	private ProbandListStatusEntryDao probandListStatusEntryDao;
	private TrialDao trialDao;
	private ProbandDao probandDao;
	private ProbandGroupDao probandGroupDao;
	private UserDao userDao;

	public ProbandListEntryGraph(
			ProbandListEntryDaoImpl probandListEntryDaoImpl,
			ProbandListStatusEntryDao probandListStatusEntryDao, TrialDao trialDao,
			ProbandDao probandDao, ProbandGroupDao probandGroupDao,
			UserDao userDao) {
		this.probandListEntryDaoImpl = probandListEntryDaoImpl;
		this.probandListStatusEntryDao = probandListStatusEntryDao;
		this.trialDao = trialDao;
		this.probandDao = probandDao;
		this.probandGroupDao = probandGroupDao;
		this.userDao = userDao;
	}

	@Override
	protected Long getAId(ProbandListEntry source) {
		return source.getId();
	}

	@Override
	protected Class getAVOClass() {
		return ProbandListEntryOutVO.class;
	}

	@Override
	protected Long getBId(ProbandListStatusEntry source) {
		return source.getId();
	}

	@Override
	protected ProbandListStatusEntry getBOfA(ProbandListEntry source) {
		return source.getLastStatus();
	}

	@Override
	protected Class getBVOClass() {
		return ProbandListStatusEntryOutVO.class;
	}

	@Override
	protected int getMaxAInstances() {
		return MAX_A_INSTANCES;
	}

	@Override
	protected boolean limitAInstances() {
		return LIMIT_A_INSTANCES;
	}

	@Override
	protected ProbandListStatusEntryOutVO newBVO() {
		return new ProbandListStatusEntryOutVO();
	}

	@Override
	protected void setBVOOfAVO(ProbandListEntryOutVO target,
			ProbandListStatusEntryOutVO bVO) {
		target.setLastStatus(bVO);
	}

	@Override
	protected void toBVO(ProbandListStatusEntry source,
			ProbandListStatusEntryOutVO target, HashMap<Class, HashMap<Long, Object>> voMap) {
		probandListStatusEntryDao.toProbandListStatusEntryOutVO(source, target, voMap);
	}

	/**
	 * The Signup link of a list entry's inquiries (inquiry_signup_url): {0} base URL, {1} beacon, {2} list entry id,
	 * {3} language (of the locale, e.g. for Signup's lang parameter). The link is the one of the department of the proband,
	 * if it has a Signup of its own.
	 */
	public static String getInquirySignupUrl(ProbandListEntry listEntry, Locale locale, Long visitId) {
		return CommonUtil.getInquirySignupUrl(getInquirySignupUrl(listEntry, locale), visitId);
	}

	public static String getInquirySignupUrl(ProbandListEntry listEntry, Locale locale) {
		if (listEntry != null) {
			Proband proband = listEntry.getProband();
			String signupUrlFormat = Settings.getString(SettingCodes.INQUIRY_SIGNUP_URL, Bundle.SETTINGS, proband != null ? proband.getDepartment().getId() : null,
					DefaultSettings.INQUIRY_SIGNUP_URL);
			if (!CommonUtil.isEmptyString(signupUrlFormat)) {
				return MessageFormat.format(signupUrlFormat, Settings.getHttpBaseUrl(), listEntry.getBeacon(), Long.toString(listEntry.getId()),
						locale != null ? locale.getLanguage() : "");
			}
		}
		return null;
	}

	@Override
	protected void toVORemainingFields(ProbandListEntry source,
			ProbandListEntryOutVO target, HashMap<Class, HashMap<Long, Object>> voMap) {
		probandListEntryDaoImpl.toProbandListEntryOutVOBase(source, target);
		Trial trial = source.getTrial();
		Proband proband = source.getProband();
		ProbandGroup group = source.getGroup();
		User modifiedUser = source.getModifiedUser();
		if (trial != null) {
			target.setTrial(trialDao.toTrialOutVO(trial));
		}
		if (proband != null) {
			target.setProband(probandDao.toProbandOutVO(proband));
		}
		if (group != null) {
			target.setGroup(probandGroupDao.toProbandGroupOutVO(group));
		}
		if (modifiedUser != null) {
			target.setModifiedUser(userDao.toUserOutVO(modifiedUser));
		}
		target.setInquirySignupUrl(getInquirySignupUrl(source, L10nUtil.getLocale(Locales.USER)));
	}
}
