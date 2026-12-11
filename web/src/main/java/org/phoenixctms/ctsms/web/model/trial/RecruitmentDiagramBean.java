package org.phoenixctms.ctsms.web.model.trial;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * Enrolled probands per month against the recruitment plan of the trial, the stages of the enrollment and the rates.
 */
public class RecruitmentDiagramBean extends TrialDiagramBeanBase {

	private static void addBar(ArrayList<LinkedHashMap<String, Object>> bars, String messageCode, int count, int of) {
		LinkedHashMap<String, Object> bar = new LinkedHashMap<String, Object>();
		bar.put("label", Messages.getString(messageCode));
		bar.put("count", count);
		bar.put("of", of);
		bars.add(bar);
	}

	@Override
	protected LinkedHashMap<String, Object> getData() throws AuthenticationException, AuthorisationException, ServiceException {
		TrialOutVO trial = WebUtil.getServiceLocator().getTrialService().getTrial(WebUtil.getAuthentication(), getTrialId());
		Enrollments enrollments = new Enrollments(getTrialId());
		int[] counts = enrollments.getCounts();
		if (counts[0] == 0 && trial.getRecruitmentTarget() == null) {
			return null;
		}
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		ArrayList<String> enrolled = new ArrayList<String>();
		Iterator<Date> it = enrollments.getEnrolled().iterator();
		while (it.hasNext()) {
			enrolled.add(dateFormat.format(it.next()));
		}
		Collections.sort(enrolled);
		ArrayList<LinkedHashMap<String, Object>> stages = new ArrayList<LinkedHashMap<String, Object>>();
		addBar(stages, MessageCodes.RECRUITMENT_DIAGRAM_LISTED, counts[0], counts[0]);
		addBar(stages, MessageCodes.RECRUITMENT_DIAGRAM_CONSENT, counts[1], counts[0]);
		addBar(stages, MessageCodes.RECRUITMENT_DIAGRAM_SCREENED, counts[2], counts[0]);
		addBar(stages, MessageCodes.RECRUITMENT_DIAGRAM_ENROLLED, counts[4], counts[0]);
		addBar(stages, MessageCodes.RECRUITMENT_DIAGRAM_COMPLETED, counts[6], counts[0]);
		ArrayList<LinkedHashMap<String, Object>> rates = new ArrayList<LinkedHashMap<String, Object>>();
		addBar(rates, MessageCodes.RECRUITMENT_DIAGRAM_RETENTION_RATE, counts[4] - counts[5], counts[4]);
		addBar(rates, MessageCodes.RECRUITMENT_DIAGRAM_DROP_OUT_RATE, counts[5], counts[4]);
		addBar(rates, MessageCodes.RECRUITMENT_DIAGRAM_SCREENING_FAILURE_RATE, counts[3], counts[2]);
		LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
		data.put("today", dateFormat.format(new Date()));
		data.put("enrolled", enrolled);
		data.put("target", trial.getRecruitmentTarget());
		data.put("start", trial.getRecruitmentStart() != null ? dateFormat.format(trial.getRecruitmentStart()) : null);
		data.put("end", trial.getRecruitmentEnd() != null ? dateFormat.format(trial.getRecruitmentEnd()) : null);
		data.put("stages", stages);
		data.put("rates", rates);
		addText(data, "progress", MessageCodes.RECRUITMENT_DIAGRAM_PROGRESS_TITLE);
		addText(data, "stages", MessageCodes.RECRUITMENT_DIAGRAM_STAGES_TITLE);
		addText(data, "rates", MessageCodes.RECRUITMENT_DIAGRAM_RATES_TITLE);
		addText(data, "enrolled", MessageCodes.RECRUITMENT_DIAGRAM_ENROLLED);
		addText(data, "plan", MessageCodes.RECRUITMENT_DIAGRAM_PLAN);
		return data;
	}
}
