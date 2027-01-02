package org.phoenixctms.ctsms.web.model.trial;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Set;

import jakarta.faces.model.SelectItem;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.ProbandListStatusChartEntryVO;
import org.phoenixctms.ctsms.vo.ProbandListStatusTypeVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.web.model.ManagedBeanBase;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;

import com.google.gson.Gson;

/**
 * A diagram of a trial, drawn by trialDiagrams.js. The data is loaded when its tab is opened.
 */
public abstract class TrialDiagramBeanBase extends ManagedBeanBase {

	/**
	 * The enrollment of a proband: the stages it reached. A stage is reached with one of its enrollment statuses (settings) or
	 * those of a later stage.
	 */
	protected static class Enrollment {

		private final HashSet<String> statuses = new HashSet<String>();
		private String lastStatus;
		private Date enrolled;

		private boolean isAny(Set<String> stage) {
			Iterator<String> it = stage.iterator();
			while (it.hasNext()) {
				if (statuses.contains(it.next())) {
					return true;
				}
			}
			return false;
		}
	}

	protected static class Enrollments {

		private final LinkedHashMap<Long, Enrollment> probands = new LinkedHashMap<Long, Enrollment>();
		private final long listed;
		private final Set<String> consentStatuses = getStatuses(SettingCodes.RECRUITMENT_CONSENT_STATUSES, DefaultSettings.RECRUITMENT_CONSENT_STATUSES);
		private final Set<String> screenedStatuses = getStatuses(SettingCodes.RECRUITMENT_SCREENED_STATUSES, DefaultSettings.RECRUITMENT_SCREENED_STATUSES);
		private final Set<String> screeningFailureStatuses = getStatuses(SettingCodes.RECRUITMENT_SCREENING_FAILURE_STATUSES,
				DefaultSettings.RECRUITMENT_SCREENING_FAILURE_STATUSES);
		private final Set<String> enrolledStatuses = getStatuses(SettingCodes.RECRUITMENT_ENROLLED_STATUSES, DefaultSettings.RECRUITMENT_ENROLLED_STATUSES);
		private final Set<String> completedStatuses = getStatuses(SettingCodes.RECRUITMENT_COMPLETED_STATUSES, DefaultSettings.RECRUITMENT_COMPLETED_STATUSES);
		private final Set<String> droppedOutStatuses = getStatuses(SettingCodes.RECRUITMENT_DROPPED_OUT_STATUSES, DefaultSettings.RECRUITMENT_DROPPED_OUT_STATUSES);

		private static Set<String> getStatuses(String settingCode, ArrayList<String> defaultValue) {
			HashSet<String> result = new HashSet<String>();
			Iterator<String> it = Settings.getStringList(settingCode, Bundle.SETTINGS, defaultValue).iterator();
			while (it.hasNext()) {
				result.add(it.next().trim());
			}
			return result;
		}

		protected Enrollments(Long trialId) throws AuthenticationException, AuthorisationException, ServiceException {
			// also probands whose enrollment statuses were all deleted
			listed = WebUtil.getServiceLocator().getTrialService().getProbandListEntryCount(WebUtil.getAuthentication(), trialId, null, null, null, true);
			HashMap<Long, String> statusTypes = new HashMap<Long, String>();
			Iterator<ProbandListStatusTypeVO> typeIt = WebUtil.getServiceLocator().getSelectionSetService().getAllProbandListStatusTypes(WebUtil.getAuthentication(), null).iterator();
			while (typeIt.hasNext()) {
				ProbandListStatusTypeVO type = typeIt.next();
				statusTypes.put(type.getId(), type.getNameL10nKey());
			}
			// ordered by time
			Iterator<ProbandListStatusChartEntryVO> it = WebUtil.getServiceLocator().getTrialService().getProbandListStatusChartEntries(WebUtil.getAuthentication(), trialId, null)
					.iterator();
			while (it.hasNext()) {
				ProbandListStatusChartEntryVO entry = it.next();
				Enrollment proband = probands.get(entry.getProbandId());
				if (proband == null) {
					proband = new Enrollment();
					probands.put(entry.getProbandId(), proband);
				}
				proband.lastStatus = statusTypes.get(entry.getStatusId());
				proband.statuses.add(proband.lastStatus);
				if (proband.enrolled == null && (enrolledStatuses.contains(proband.lastStatus) || completedStatuses.contains(proband.lastStatus))) {
					proband.enrolled = entry.getRealTimestamp();
				}
			}
		}

		protected ArrayList<Date> getEnrolled() {
			ArrayList<Date> result = new ArrayList<Date>();
			Iterator<Enrollment> it = probands.values().iterator();
			while (it.hasNext()) {
				Date enrolled = it.next().enrolled;
				if (enrolled != null) {
					result.add(enrolled);
				}
			}
			return result;
		}

		protected boolean isEnrolled(Long probandId) {
			Enrollment proband = probands.get(probandId);
			return proband != null && proband.enrolled != null;
		}

		/**
		 * listed, consent, screened, screening failures, enrolled, dropped out, completed
		 */
		protected int[] getCounts() {
			int[] result = new int[7];
			Iterator<Enrollment> it = probands.values().iterator();
			while (it.hasNext()) {
				Enrollment proband = it.next();
				boolean completed = proband.isAny(completedStatuses);
				boolean enrolled = proband.enrolled != null;
				boolean screened = enrolled || proband.isAny(screenedStatuses) || proband.isAny(screeningFailureStatuses);
				boolean consent = screened || proband.isAny(consentStatuses);
				result[1] += consent ? 1 : 0;
				result[2] += screened ? 1 : 0;
				result[3] += !enrolled && screeningFailureStatuses.contains(proband.lastStatus) ? 1 : 0;
				result[4] += enrolled ? 1 : 0;
				result[5] += enrolled && droppedOutStatuses.contains(proband.lastStatus) ? 1 : 0;
				result[6] += completed ? 1 : 0;
			}
			result[0] = (int) Math.max(listed, probands.size());
			return result;
		}
	}

	private Long trialId;
	private Long departmentId;
	private ArrayList<SelectItem> departments;
	private String json;

	protected TrialDiagramBeanBase() {
		super();
		json = WebUtil.JS_NULL;
	}

	@Override
	protected String changeAction(Long id) {
		trialId = id;
		loadDiagram();
		return CHANGE_OUTCOME;
	}

	private static LinkedHashMap<String, Object> createMessage(String message) {
		LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
		data.put("message", message);
		return data;
	}

	protected static void addText(LinkedHashMap<String, Object> data, String key, String messageCode) {
		HashMap<String, String> texts = (HashMap<String, String>) data.get("texts");
		if (texts == null) {
			texts = new HashMap<String, String>();
			data.put("texts", texts);
		}
		texts.put(key, Messages.getString(messageCode));
	}

	protected abstract LinkedHashMap<String, Object> getData() throws AuthenticationException, AuthorisationException, ServiceException;

	public Long getDepartmentId() {
		return departmentId;
	}

	public ArrayList<SelectItem> getDepartments() {
		if (departments == null) {
			UserOutVO user = WebUtil.getUser();
			departments = WebUtil.getVisibleDepartments(user == null ? null : user.getDepartment().getId());
		}
		return departments;
	}

	/**
	 * The data of trialDiagrams.js, "null" if the tab was not opened yet.
	 */
	public String getJson() {
		return json;
	}

	protected Long getTrialId() {
		return trialId;
	}

	@Override
	public boolean isCreateable() {
		return false;
	}

	@Override
	public boolean isCreated() {
		return trialId != null;
	}

	public void loadDiagram() {
		json = WebUtil.JS_NULL;
		if (trialId == null) {
			return;
		}
		LinkedHashMap<String, Object> data;
		try {
			data = getData();
			if (data == null) {
				data = createMessage(Messages.getString(MessageCodes.TRIAL_DIAGRAM_EMPTY));
			}
		} catch (AuthorisationException e) {
			data = createMessage(Messages.getString(MessageCodes.TRIAL_DIAGRAM_EMPTY));
		} catch (ServiceException | IllegalArgumentException e) {
			data = createMessage(e.getMessage());
		} catch (AuthenticationException e) {
			data = createMessage(e.getMessage());
			WebUtil.publishException(e);
		}
		json = new Gson().toJson(data);
	}

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}
}
