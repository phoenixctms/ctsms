package org.phoenixctms.ctsms.adapt;

import java.sql.Timestamp;
import java.util.ArrayList;

import org.hibernate.LockMode;
import org.phoenixctms.ctsms.domain.ECRFChart;
import org.phoenixctms.ctsms.domain.ECRFChartDao;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.PositionMovement;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CheckIDUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.vo.ECRFChartOutVO;

/**
 * Moves the eCRF charts of a trial. A chart is a view, so it can also be moved while the trial is locked.
 */
public class EcrfChartMoveAdapter extends MoveAdapter<Trial, ECRFChart, ECRFChartOutVO> {

	private TrialDao trialDao;
	private ECRFChartDao ecrfChartDao;
	private JournalEntryDao journalEntryDao;

	public EcrfChartMoveAdapter(JournalEntryDao journalEntryDao, ECRFChartDao ecrfChartDao, TrialDao trialDao) {
		super();
		this.journalEntryDao = journalEntryDao;
		this.ecrfChartDao = ecrfChartDao;
		this.trialDao = trialDao;
	}

	@Override
	protected Trial aquireWriteLock(Long rootId) throws ServiceException {
		return CheckIDUtil.checkTrialId(rootId, trialDao, LockMode.PESSIMISTIC_WRITE);
	}

	@Override
	protected void checkItem(ECRFChart groupItem) throws ServiceException {
	}

	@Override
	protected ECRFChart checkItemId(Long itemId) throws ServiceException {
		return CheckIDUtil.checkEcrfChartId(itemId, ecrfChartDao);
	}

	@Override
	protected void checkRoot(Trial root) throws ServiceException {
	}

	@Override
	protected void daoUpdate(ECRFChart item) throws Exception {
		ecrfChartDao.update(item);
	}

	@Override
	protected ArrayList<ECRFChart> getItemsSorted(Long rootId, ECRFChart item) throws Exception {
		return new ArrayList<ECRFChart>(ecrfChartDao.findByTrial(rootId));
	}

	@Override
	protected long getPosition(ECRFChart item) {
		return item.getPosition();
	}

	@Override
	protected Trial getRoot(ECRFChart item) throws ServiceException {
		return item.getTrial();
	}

	@Override
	protected Long getRootId(Trial root) {
		return root.getId();
	}

	@Override
	protected ECRFChartOutVO logSystemMessage(ECRFChart item, ECRFChartOutVO original, Timestamp now, User modifiedUser, PositionMovement movement) throws Exception {
		ECRFChartOutVO result = ecrfChartDao.toECRFChartOutVO(item);
		journalEntryDao.addSystemMessage(item.getTrial(), now, modifiedUser, SystemMessageCodes.ECRF_CHART_MOVED,
				new Object[] { CommonUtil.trialOutVOToString(result.getTrial()) },
				new Object[] { CoreUtil.getSystemMessageCommentContent(result, original, !CommonUtil.getUseJournalEncryption(JournalModule.TRIAL_JOURNAL, null)) });
		return result;
	}

	@Override
	protected void logUpdatedPositionsSystemMessage(Trial root, PositionMovement movement, ArrayList<ECRFChartOutVO> updated, Timestamp now, User modifiedUser)
			throws Exception {
		journalEntryDao.addSystemMessage(root, now, modifiedUser, SystemMessageCodes.ECRF_CHART_POSITIONS_UPDATED,
				new Object[] { CommonUtil.trialOutVOToString(trialDao.toTrialOutVO(root)), Integer.toString(updated.size()) },
				new Object[] {
						CoreUtil.getSystemMessageCommentContent(createUpdatedInfo(updated), null, !CommonUtil.getUseJournalEncryption(JournalModule.TRIAL_JOURNAL, null))
				});
	}

	@Override
	protected void setPosition(ECRFChart item, long position) {
		item.setPosition(position);
	}

	@Override
	protected ECRFChartOutVO toVO(ECRFChart item) throws Exception {
		return ecrfChartDao.toECRFChartOutVO(item);
	}

	@Override
	protected String voToString(ECRFChartOutVO vo) {
		return vo.getTitle();
	}
}
