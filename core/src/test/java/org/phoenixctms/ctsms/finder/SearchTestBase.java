// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import org.phoenixctms.ctsms.domain.CourseDao;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InventoryDao;
import org.phoenixctms.ctsms.domain.MassMailDao;
import org.phoenixctms.ctsms.domain.ProbandDao;
import org.phoenixctms.ctsms.domain.StaffDao;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.CriterionValueType;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.phoenixctms.ctsms.vo.PSFVO;

/**
 * Base of the tests of the criteria searches (QueryUtil and its parser): a search is made of terms (where, and, or, tie) and goes through findByCriteria of the DAO of its
 * module, like in the services.
 */
abstract class SearchTestBase extends FinderTestBase {

	// each search reads all ties, properties and restrictions first, which is the same all the time (and is in the snapshots of the DAO tests). The parser reads the
	// restrictions of the properties too, in batches that differ from run to run:
	private static final Pattern CRITERION_TYPES_REGEXP = Pattern
			.compile(" from (CRITERION_TIE|CRITERION_PROPERTY|CRITERION_RESTRICTION) this_ (where this_.MODULE=\\? )?order by | from VALID_CRITERION_PROPERTY_RESTRICTION ",
					Pattern.CASE_INSENSITIVE);

	@Override
	protected boolean isRecorded(String sql) {
		return !CRITERION_TYPES_REGEXP.matcher(sql.replaceAll("\\s+", " ")).find();
	}

	/**
	 * @param key   the name key of the criterion property
	 * @param value of the value type of the property: text, number, Boolean, or a date, time or timestamp as text; null for none
	 */
	protected static CriterionInstantVO where(String key, CriterionRestriction restriction, Object value) {
		FinderCriterionProperties.Property property = FinderCriterionProperties.get(key);
		CriterionInstantVO criterion = new CriterionInstantVO();
		criterion.setPropertyId(property.id);
		criterion.setRestrictionId(restriction != null ? FinderDataset.getRestrictionId(restriction) : null);
		if (value != null) {
			setValue(criterion, property.valueType, value);
		}
		return criterion;
	}

	private static void setValue(CriterionInstantVO criterion, CriterionValueType valueType, Object value) {
		switch (valueType) {
			case BOOLEAN:
			case BOOLEAN_HASH:
				criterion.setBooleanValue((Boolean) value);
				break;
			case LONG:
			case LONG_HASH:
				criterion.setLongValue(((Number) value).longValue());
				break;
			case FLOAT:
			case FLOAT_HASH:
				criterion.setFloatValue(((Number) value).doubleValue());
				break;
			case DATE:
			case DATE_HASH:
				criterion.setDateValue(FinderDataset.getDate((String) value));
				break;
			case TIME:
			case TIME_HASH:
				criterion.setTimeValue(new Date(Time.valueOf((String) value).getTime()));
				break;
			case TIMESTAMP:
			case TIMESTAMP_HASH:
				criterion.setTimestampValue(new Date(Timestamp.valueOf((String) value).getTime()));
				break;
			default:
				criterion.setStringValue((String) value);
		}
	}

	protected static CriterionInstantVO where(String key, CriterionRestriction restriction) {
		return where(key, restriction, null);
	}

	protected static CriterionInstantVO and(CriterionInstantVO criterion) {
		return tie(CriterionTie.AND, criterion);
	}

	protected static CriterionInstantVO or(CriterionInstantVO criterion) {
		return tie(CriterionTie.OR, criterion);
	}

	private static CriterionInstantVO tie(CriterionTie tie, CriterionInstantVO criterion) {
		criterion.setTieId(FinderDataset.getTieId(tie));
		return criterion;
	}

	/**
	 * A tie without a term: a parenthesis or a set operation, or "and" before a parenthesis.
	 */
	protected static CriterionInstantVO tie(CriterionTie tie) {
		return tie(tie, new CriterionInstantVO());
	}

	/**
	 * The terms with their positions, starting with 1.
	 */
	protected static ArrayList<CriterionInstantVO> terms(CriterionInstantVO... criterions) {
		ArrayList<CriterionInstantVO> result = new ArrayList<CriterionInstantVO>();
		for (CriterionInstantVO criterion : criterions) {
			criterion.setPosition(result.size() + 1l);
			result.add(criterion);
		}
		return result;
	}

	protected static CriteriaInstantVO criteria(Collection<CriterionInstantVO> criterions) {
		CriteriaInstantVO criteria = new CriteriaInstantVO();
		criteria.setCriterions(criterions);
		return criteria;
	}

	protected static CriteriaInstantVO criteria(CriterionInstantVO... criterions) {
		return criteria(terms(criterions));
	}

	protected void search(String name, DBModule module, CriterionInstantVO... criterions) throws Exception {
		CriteriaInstantVO criteria = criteria(criterions);
		call(name, () -> find(module, criteria, null));
	}

	protected void search(String name, DBModule module, PSFVO psf, CriterionInstantVO... criterions) throws Exception {
		CriteriaInstantVO criteria = criteria(criterions);
		call(name, psf, page -> find(module, criteria, page));
	}

	protected void searchFails(String name, DBModule module, CriterionInstantVO... criterions) throws Exception {
		CriteriaInstantVO criteria = criteria(criterions);
		callFails(name, IllegalArgumentException.class, () -> find(module, criteria, null));
	}

	protected static Collection<?> find(DBModule module, CriteriaInstantVO criteria, PSFVO psf) throws Exception {
		switch (module) {
			case INVENTORY_DB:
				return getDao(InventoryDao.class).findByCriteria(criteria, psf);
			case STAFF_DB:
				return getDao(StaffDao.class).findByCriteria(criteria, psf);
			case COURSE_DB:
				return getDao(CourseDao.class).findByCriteria(criteria, psf);
			case USER_DB:
				return getDao(UserDao.class).findByCriteria(criteria, psf);
			case TRIAL_DB:
				return getDao(TrialDao.class).findByCriteria(criteria, psf);
			case PROBAND_DB:
				return getDao(ProbandDao.class).findByCriteria(criteria, psf);
			case INPUT_FIELD_DB:
				return getDao(InputFieldDao.class).findByCriteria(criteria, psf);
			case MASS_MAIL_DB:
				return getDao(MassMailDao.class).findByCriteria(criteria, psf);
			case DEPARTMENT_DB:
				return getDao(DepartmentDao.class).findByCriteria(criteria, psf);
			default:
				throw new IllegalArgumentException("no search in " + module);
		}
	}

	protected static long count(DBModule module, CriteriaInstantVO criteria, PSFVO psf) throws Exception {
		switch (module) {
			case INVENTORY_DB:
				return getDao(InventoryDao.class).getCountByCriteria(criteria, psf);
			case STAFF_DB:
				return getDao(StaffDao.class).getCountByCriteria(criteria, psf);
			case COURSE_DB:
				return getDao(CourseDao.class).getCountByCriteria(criteria, psf);
			case USER_DB:
				return getDao(UserDao.class).getCountByCriteria(criteria, psf);
			case TRIAL_DB:
				return getDao(TrialDao.class).getCountByCriteria(criteria, psf);
			case PROBAND_DB:
				return getDao(ProbandDao.class).getCountByCriteria(criteria, psf);
			case INPUT_FIELD_DB:
				return getDao(InputFieldDao.class).getCountByCriteria(criteria, psf);
			case MASS_MAIL_DB:
				return getDao(MassMailDao.class).getCountByCriteria(criteria, psf);
			case DEPARTMENT_DB:
				return getDao(DepartmentDao.class).getCountByCriteria(criteria, psf);
			default:
				throw new IllegalArgumentException("no search in " + module);
		}
	}

	/**
	 * A term as text: tie, property, restriction, value and the number of its select statement.
	 */
	protected static String format(CriterionInstantVO criterion) {
		ArrayList<String> parts = new ArrayList<String>();
		if (criterion.getTieId() != null) {
			parts.add(CriterionTie.values()[(int) (criterion.getTieId() - FinderDataset.getTieId(CriterionTie.values()[0]))].name());
		}
		if (criterion.getPropertyId() != null) {
			parts.add("property " + criterion.getPropertyId());
		}
		if (criterion.getRestrictionId() != null) {
			parts.add(CriterionRestriction.values()[(int) (criterion.getRestrictionId() - FinderDataset.getRestrictionId(CriterionRestriction.values()[0]))].name());
		}
		if (criterion.getSelectStatementIndex() != null) {
			parts.add("in select " + criterion.getSelectStatementIndex());
		}
		return String.join(" ", parts);
	}

	protected static Object[] format(List<CriterionInstantVO> criterions) {
		return criterions.stream().map(SearchTestBase::format).toArray();
	}
}
