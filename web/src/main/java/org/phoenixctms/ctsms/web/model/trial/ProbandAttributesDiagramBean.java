package org.phoenixctms.ctsms.web.model.trial;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagSelectionVO;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * Probands (all and enrolled) per selected value of the proband list attributes, eg. the recruitment source.
 */
public class ProbandAttributesDiagramBean extends TrialDiagramBeanBase {

	@Override
	protected LinkedHashMap<String, Object> getData() throws AuthenticationException, AuthorisationException, ServiceException {
		Collection<ProbandListEntryTagSelectionVO> selections = WebUtil.getServiceLocator().getTrialService().getProbandListEntryTagSelections(WebUtil.getAuthentication(),
				getTrialId());
		if (selections.isEmpty()) {
			return null;
		}
		Enrollments enrollments = new Enrollments(getTrialId());
		LinkedHashMap<Long, LinkedHashMap<String, Object>> tags = new LinkedHashMap<Long, LinkedHashMap<String, Object>>();
		Iterator<ProbandListEntryTagSelectionVO> it = selections.iterator();
		while (it.hasNext()) {
			ProbandListEntryTagSelectionVO selection = it.next();
			LinkedHashMap<String, Object> tag = tags.get(selection.getTagId());
			if (tag == null) {
				tag = new LinkedHashMap<String, Object>();
				tag.put("label", selection.getTagName());
				tag.put("values", new LinkedHashMap<Long, LinkedHashMap<String, Object>>());
				tags.put(selection.getTagId(), tag);
			}
			LinkedHashMap<Long, LinkedHashMap<String, Object>> values = (LinkedHashMap<Long, LinkedHashMap<String, Object>>) tag.get("values");
			LinkedHashMap<String, Object> value = values.get(selection.getValueId());
			if (value == null) {
				value = new LinkedHashMap<String, Object>();
				value.put("label", selection.getValueName());
				value.put("count", 0);
				value.put("enrolled", 0);
				values.put(selection.getValueId(), value);
			}
			value.put("count", (Integer) value.get("count") + 1);
			if (enrollments.isEnrolled(selection.getProbandId())) {
				value.put("enrolled", (Integer) value.get("enrolled") + 1);
			}
		}
		Iterator<LinkedHashMap<String, Object>> tagIt = tags.values().iterator();
		while (tagIt.hasNext()) {
			LinkedHashMap<String, Object> tag = tagIt.next();
			tag.put("values", new ArrayList<Object>(((LinkedHashMap<Long, LinkedHashMap<String, Object>>) tag.get("values")).values()));
		}
		LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
		data.put("tags", new ArrayList<LinkedHashMap<String, Object>>(tags.values()));
		addText(data, "listed", MessageCodes.RECRUITMENT_DIAGRAM_LISTED);
		addText(data, "enrolled", MessageCodes.RECRUITMENT_DIAGRAM_ENROLLED);
		return data;
	}
}
