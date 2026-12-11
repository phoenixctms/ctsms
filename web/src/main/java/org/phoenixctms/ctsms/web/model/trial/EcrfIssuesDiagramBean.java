package org.phoenixctms.ctsms.web.model.trial;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;

import org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusTrendVO;
import org.phoenixctms.ctsms.web.util.DateUtil;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * eCRF issues opened, resolved and open per week, one diagram per queue.
 */
public class EcrfIssuesDiagramBean extends TrialDiagramBeanBase {

	@Override
	protected LinkedHashMap<String, Object> getData() throws AuthenticationException, AuthorisationException, ServiceException {
		Collection<ECRFFieldStatusTrendVO> trend = WebUtil.getServiceLocator().getTrialService().getEcrfFieldStatusTrend(WebUtil.getAuthentication(), getTrialId(),
				getDepartmentId());
		if (trend.isEmpty()) {
			return null;
		}
		DateFormat dateFormat = DateUtil.getDateFormat();
		LinkedHashMap<ECRFFieldStatusQueue, LinkedHashMap<String, Object>> queues = new LinkedHashMap<ECRFFieldStatusQueue, LinkedHashMap<String, Object>>();
		Iterator<ECRFFieldStatusTrendVO> it = trend.iterator();
		while (it.hasNext()) {
			ECRFFieldStatusTrendVO week = it.next();
			LinkedHashMap<String, Object> queue = queues.get(week.getQueue());
			if (queue == null) {
				queue = new LinkedHashMap<String, Object>();
				queue.put("label", WebUtil.getEcrfFieldStatusQueueName(week.getQueue()));
				queue.put("weeks", new ArrayList<String>());
				queue.put("counts", new ArrayList<long[]>());
				queues.put(week.getQueue(), queue);
			}
			((ArrayList<String>) queue.get("weeks")).add(dateFormat.format(week.getWeek()));
			((ArrayList<long[]>) queue.get("counts")).add(new long[] { week.getOpened(), week.getResolved(), week.getOpen() });
		}
		LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
		data.put("queues", new ArrayList<LinkedHashMap<String, Object>>(queues.values()));
		addText(data, "opened", MessageCodes.ECRF_ISSUES_DIAGRAM_OPENED);
		addText(data, "resolved", MessageCodes.ECRF_ISSUES_DIAGRAM_RESOLVED);
		addText(data, "open", MessageCodes.ECRF_ISSUES_DIAGRAM_OPEN);
		addText(data, "week", MessageCodes.ECRF_ISSUES_DIAGRAM_WEEK);
		return data;
	}
}
