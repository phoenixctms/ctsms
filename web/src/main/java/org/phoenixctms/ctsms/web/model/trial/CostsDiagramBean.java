package org.phoenixctms.ctsms.web.model.trial;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.MoneyTransferByCostTypeSummaryDetailVO;
import org.phoenixctms.ctsms.vo.MoneyTransferSummaryVO;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The payments to the probands of the trial per cost type.
 */
public class CostsDiagramBean extends TrialDiagramBeanBase {

	private MoneyTransferSummaryVO getSummary(Boolean paid) throws AuthenticationException, AuthorisationException, ServiceException {
		return WebUtil.getServiceLocator().getTrialService().getTrialMoneyTransferSummary(WebUtil.getAuthentication(), getTrialId(), null, null, paid);
	}

	@Override
	protected LinkedHashMap<String, Object> getData() throws AuthenticationException, AuthorisationException, ServiceException {
		HashMap<String, Double> paidTotals = new HashMap<String, Double>();
		Iterator<MoneyTransferByCostTypeSummaryDetailVO> it = getSummary(true).getTotalsByCostTypes().iterator();
		while (it.hasNext()) {
			MoneyTransferByCostTypeSummaryDetailVO detail = it.next();
			paidTotals.put(detail.getCostType(), detail.getTotal());
		}
		ArrayList<LinkedHashMap<String, Object>> costTypes = new ArrayList<LinkedHashMap<String, Object>>();
		it = getSummary(null).getTotalsByCostTypes().iterator();
		while (it.hasNext()) {
			MoneyTransferByCostTypeSummaryDetailVO detail = it.next();
			if (detail.getCount() > 0) {
				Double paid = paidTotals.get(detail.getCostType());
				LinkedHashMap<String, Object> costType = new LinkedHashMap<String, Object>();
				costType.put("label", CommonUtil.isEmptyString(detail.getCostType()) ? Messages.getString(MessageCodes.COSTS_DIAGRAM_NO_COST_TYPE) : detail.getCostType());
				costType.put("total", detail.getTotal());
				costType.put("paid", paid != null ? paid : 0d);
				costTypes.add(costType);
			}
		}
		if (costTypes.isEmpty()) {
			return null;
		}
		LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
		data.put("currency", WebUtil.getCurrencySymbol());
		data.put("costTypes", costTypes);
		addText(data, "title", MessageCodes.COSTS_DIAGRAM_TITLE);
		addText(data, "total", MessageCodes.COSTS_DIAGRAM_TOTAL);
		addText(data, "paid", MessageCodes.COSTS_DIAGRAM_PAID);
		return data;
	}
}
