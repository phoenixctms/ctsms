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
import org.phoenixctms.ctsms.query.criteria.Projections;
import org.phoenixctms.ctsms.query.criteria.Restrictions;
import org.phoenixctms.ctsms.vo.ECRFChartInVO;
import org.phoenixctms.ctsms.vo.ECRFChartOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;

/**
 * A chart of eCRF field values, defined for a trial and shown for each of its probands.
 *
 * @see ECRFChart
 */
public class ECRFChartDaoImpl
		extends ECRFChartDaoBase {

	private Criteria createEcrfChartCriteria() {
		return this.createCriteria(ECRFChart.class);
	}

	/**
	 * The charts of the trial, in the order they are shown.
	 */
	@Override
	protected Collection<ECRFChart> handleFindByTrial(Long trialId) throws Exception {
		Criteria ecrfChartCriteria = createEcrfChartCriteria();
		if (trialId != null) {
			ecrfChartCriteria.add(Restrictions.eq("trial.id", trialId.longValue()));
		}
		ecrfChartCriteria.addOrder(Order.asc("position"));
		ecrfChartCriteria.addOrder(Order.asc("id"));
		return ecrfChartCriteria.list();
	}

	@Override
	protected Long handleFindMaxPosition(Long trialId) throws Exception {
		Criteria ecrfChartCriteria = createEcrfChartCriteria();
		if (trialId != null) {
			ecrfChartCriteria.add(Restrictions.eq("trial.id", trialId.longValue()));
		}
		ecrfChartCriteria.setProjection(Projections.max("position"));
		return (Long) ecrfChartCriteria.uniqueResult();
	}

	private ECRFChart loadECRFChartFromECRFChartInVO(ECRFChartInVO ecrfChartInVO) {
		ECRFChart ecrfChart = null;
		Long id = ecrfChartInVO.getId();
		if (id != null) {
			ecrfChart = this.load(id);
		}
		if (ecrfChart == null) {
			ecrfChart = ECRFChart.Factory.newInstance();
		}
		return ecrfChart;
	}

	private ECRFChart loadECRFChartFromECRFChartOutVO(ECRFChartOutVO ecrfChartOutVO) {
		ECRFChart ecrfChart = this.load(ecrfChartOutVO.getId());
		if (ecrfChart == null) {
			ecrfChart = ECRFChart.Factory.newInstance();
		}
		return ecrfChart;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public ECRFChart eCRFChartInVOToEntity(ECRFChartInVO eCRFChartInVO) {
		ECRFChart entity = this.loadECRFChartFromECRFChartInVO(eCRFChartInVO);
		this.eCRFChartInVOToEntity(eCRFChartInVO, entity, true);
		return entity;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void eCRFChartInVOToEntity(
			ECRFChartInVO source,
			ECRFChart target,
			boolean copyIfNull) {
		super.eCRFChartInVOToEntity(source, target, copyIfNull);
		Long trialId = source.getTrialId();
		if (trialId != null) {
			target.setTrial(this.getTrialDao().load(trialId));
		} else if (copyIfNull) {
			target.setTrial(null);
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public ECRFChart eCRFChartOutVOToEntity(ECRFChartOutVO eCRFChartOutVO) {
		ECRFChart entity = this.loadECRFChartFromECRFChartOutVO(eCRFChartOutVO);
		this.eCRFChartOutVOToEntity(eCRFChartOutVO, entity, true);
		return entity;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void eCRFChartOutVOToEntity(
			ECRFChartOutVO source,
			ECRFChart target,
			boolean copyIfNull) {
		super.eCRFChartOutVOToEntity(source, target, copyIfNull);
		TrialOutVO trialVO = source.getTrial();
		UserOutVO modifiedUserVO = source.getModifiedUser();
		if (trialVO != null) {
			target.setTrial(this.getTrialDao().trialOutVOToEntity(trialVO));
		} else if (copyIfNull) {
			target.setTrial(null);
		}
		if (modifiedUserVO != null) {
			target.setModifiedUser(this.getUserDao().userOutVOToEntity(modifiedUserVO));
		} else if (copyIfNull) {
			target.setModifiedUser(null);
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public ECRFChartInVO toECRFChartInVO(final ECRFChart entity) {
		return super.toECRFChartInVO(entity);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void toECRFChartInVO(
			ECRFChart source,
			ECRFChartInVO target) {
		super.toECRFChartInVO(source, target);
		Trial trial = source.getTrial();
		if (trial != null) {
			target.setTrialId(trial.getId());
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public ECRFChartOutVO toECRFChartOutVO(final ECRFChart entity) {
		return super.toECRFChartOutVO(entity);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void toECRFChartOutVO(
			ECRFChart source,
			ECRFChartOutVO target) {
		super.toECRFChartOutVO(source, target);
		Trial trial = source.getTrial();
		User modifiedUser = source.getModifiedUser();
		if (trial != null) {
			target.setTrial(this.getTrialDao().toTrialOutVO(trial));
		}
		if (modifiedUser != null) {
			target.setModifiedUser(this.getUserDao().toUserOutVO(modifiedUser));
		}
	}
}
