package org.phoenixctms.ctsms.web.model.shared.search;

import java.util.ArrayList;
import java.util.HashMap;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionPropertyVO;

/**
 * The text values as the single line inputs show them: a browser drops the line breaks of a like pattern there, so they are written as \n.
 */
public class CriterionTextValueList extends CriterionListBase<String> {

	public CriterionTextValueList(ArrayList<CriterionInVO> criterionsIn, HashMap<Long, CriterionPropertyVO> propertyVOsMap,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictionVOsMap) {
		super(criterionsIn, propertyVOsMap, restrictionVOsMap);
	}

	@Override
	public String get(int index) {
		CriterionInVO criterionIn = getCriterionIn(index);
		if (criterionIn == null) {
			return null;
		}
		return CommonUtil.isLikeCriterionRestriction(getRestriction(criterionIn)) ? CommonUtil.escapeLineBreaks(criterionIn.getStringValue()) : criterionIn.getStringValue();
	}

	@Override
	public String set(int index, String value) {
		String old = get(index);
		CriterionInVO criterionIn = getCriterionIn(index);
		if (criterionIn != null) {
			criterionIn.setStringValue(CommonUtil.isLikeCriterionRestriction(getRestriction(criterionIn)) ? CommonUtil.unescapeLineBreaks(value) : value);
		}
		return old;
	}
}
