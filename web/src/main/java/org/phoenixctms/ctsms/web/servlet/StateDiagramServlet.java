package org.phoenixctms.ctsms.web.servlet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.phoenixctms.ctsms.enumeration.ECRFFieldStatusQueue;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.service.shared.SelectionSetService;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CourseParticipationStatusTypeVO;
import org.phoenixctms.ctsms.vo.ECRFFieldStatusTypeVO;
import org.phoenixctms.ctsms.vo.ECRFStatusTypeVO;
import org.phoenixctms.ctsms.vo.MassMailStatusTypeVO;
import org.phoenixctms.ctsms.vo.PrivacyConsentStatusTypeVO;
import org.phoenixctms.ctsms.vo.ProbandListStatusTypeVO;
import org.phoenixctms.ctsms.vo.TrialStatusTypeVO;
import org.phoenixctms.ctsms.web.model.SessionScopeBean;
import org.phoenixctms.ctsms.web.util.StateDiagram;
import org.phoenixctms.ctsms.web.util.StateDiagram.State;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The state diagrams of the tooltips, e.g. statediagram/trial_states.svg, in the language of the user.
 */
public class StateDiagramServlet extends HttpServlet {

	private interface StatusTypeTransitions<T> {

		public Collection<T> get(Long id) throws Exception;
	}

	private static final String FILE_EXTENSION = ".svg";
	private static final String CONTENT_TYPE = "image/svg+xml;charset=UTF-8";

	private static <T> StateDiagram createDiagram(Collection<T> initial, StatusTypeTransitions<T> transitions, Function<T, State> toState) throws Exception {
		return new StateDiagram(toStates(initial, toState), id -> toStates(transitions.get(id), toState));
	}

	private static <T> Collection<State> toStates(Collection<T> statusTypes, Function<T, State> toState) {
		ArrayList<State> result = new ArrayList<State>(statusTypes.size());
		for (T statusType : statusTypes) {
			result.add(toState.apply(statusType));
		}
		return result;
	}

	private static StateDiagram createCourseParticipationDiagram(AuthenticationVO auth, boolean admin, boolean selfRegistration) throws Exception {
		SelectionSetService service = WebUtil.getServiceLocator().getSelectionSetService();
		Collection<CourseParticipationStatusTypeVO> initial = service.getInitialCourseParticipationStatusTypes(auth, true, selfRegistration);
		return createDiagram(initial, id -> service.getCourseParticipationStatusTypeTransitions(auth, id, admin, selfRegistration),
				statusType -> new State(statusType.getId(), statusType.getName(), statusType.getColor()));
	}

	private static StateDiagram createEcrfDiagram(AuthenticationVO auth) throws Exception {
		SelectionSetService service = WebUtil.getServiceLocator().getSelectionSetService();
		Collection<ECRFStatusTypeVO> initial = service.getInitialEcrfStatusTypes(auth);
		return createDiagram(initial, id -> service.getEcrfStatusTypeTransitions(auth, id),
				statusType -> new State(statusType.getId(), statusType.getName(), statusType.getColor()));
	}

	private static StateDiagram createEcrfFieldDiagram(AuthenticationVO auth, ECRFFieldStatusQueue queue) throws Exception {
		SelectionSetService service = WebUtil.getServiceLocator().getSelectionSetService();
		Collection<ECRFFieldStatusTypeVO> initial = service.getInitialEcrfFieldStatusTypes(auth, queue, null);
		return createDiagram(initial, id -> service.getEcrfFieldStatusTypeTransitions(auth, id, false),
				statusType -> new State(statusType.getId(), statusType.getName(), statusType.getColor()));
	}

	private static StateDiagram createEnrollmentDiagram(AuthenticationVO auth, Boolean signup, boolean person) throws Exception {
		SelectionSetService service = WebUtil.getServiceLocator().getSelectionSetService();
		Collection<ProbandListStatusTypeVO> initial = service.getInitialProbandListStatusTypes(auth, signup, person);
		return createDiagram(initial, id -> service.getProbandListStatusTypeTransitions(auth, id),
				statusType -> new State(statusType.getId(), statusType.getName(), statusType.getColor()));
	}

	private static StateDiagram createMassMailDiagram(AuthenticationVO auth) throws Exception {
		SelectionSetService service = WebUtil.getServiceLocator().getSelectionSetService();
		Collection<MassMailStatusTypeVO> initial = service.getInitialMassMailStatusTypes(auth);
		return createDiagram(initial, id -> service.getMassMailStatusTypeTransitions(auth, id),
				statusType -> new State(statusType.getId(), statusType.getName(), statusType.getColor()));
	}

	private static StateDiagram createPrivacyConsentDiagram(AuthenticationVO auth) throws Exception {
		SelectionSetService service = WebUtil.getServiceLocator().getSelectionSetService();
		Collection<PrivacyConsentStatusTypeVO> initial = service.getInitialPrivacyConsentStatusTypes(auth);
		return createDiagram(initial, id -> service.getPrivacyConsentStatusTypeTransitions(auth, id),
				statusType -> new State(statusType.getId(), statusType.getName(), statusType.getColor()));
	}

	private static StateDiagram createTrialDiagram(AuthenticationVO auth) throws Exception {
		SelectionSetService service = WebUtil.getServiceLocator().getSelectionSetService();
		Collection<TrialStatusTypeVO> initial = service.getInitialTrialStatusTypes(auth);
		return createDiagram(initial, id -> service.getTrialStatusTypeTransitions(auth, id),
				statusType -> new State(statusType.getId(), statusType.getName(), statusType.getColor()));
	}

	/**
	 * @return null if there is no such diagram
	 */
	private static StateDiagram createDiagram(String name, AuthenticationVO auth) throws Exception {
		switch (name) {
			case "course_participation_states_participant":
				return createCourseParticipationDiagram(auth, false, false);
			case "course_participation_states_self_registration_participant":
				return createCourseParticipationDiagram(auth, false, true);
			case "course_participation_states_admin":
				return createCourseParticipationDiagram(auth, true, false);
			case "course_participation_states_self_registration_admin":
				return createCourseParticipationDiagram(auth, true, true);
			case "ecrf_states":
				return createEcrfDiagram(auth);
			case "ecrffield_annotation_states":
				return createEcrfFieldDiagram(auth, ECRFFieldStatusQueue.ANNOTATION);
			case "ecrffield_validation_states":
				return createEcrfFieldDiagram(auth, ECRFFieldStatusQueue.VALIDATION);
			case "ecrffield_query_states":
				return createEcrfFieldDiagram(auth, ECRFFieldStatusQueue.QUERY);
			case "enrollment_states_person":
				return createEnrollmentDiagram(auth, null, true);
			case "enrollment_states_animal":
				return createEnrollmentDiagram(auth, false, false);
			case "mass_mail_states":
				return createMassMailDiagram(auth);
			case "privacy_consent_states":
				return createPrivacyConsentDiagram(auth);
			case "trial_states":
				return createTrialDiagram(auth);
			default:
				return null;
		}
	}

	// the states (StateDiagram.getKey()) -> SVG
	private final ConcurrentHashMap<String, String> svgs = new ConcurrentHashMap<String, String>();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		SessionScopeBean sessionScopeBean = WebUtil.getSessionScopeBean(request.getSession(false));
		if (sessionScopeBean == null || !sessionScopeBean.isLoggedIn()) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}
		String path = request.getPathInfo();
		StateDiagram diagram = null;
		try {
			if (path != null && path.endsWith(FILE_EXTENSION)) {
				diagram = createDiagram(path.substring(1, path.length() - FILE_EXTENSION.length()), sessionScopeBean.getAuthentication());
			}
		} catch (AuthenticationException | AuthorisationException e) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		} catch (Exception e) {
			throw new ServletException(e);
		}
		if (diagram == null || diagram.isEmpty()) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		String svg = svgs.get(diagram.getKey());
		if (svg == null) {
			svg = diagram.toSvg();
			svgs.put(diagram.getKey(), svg);
		}
		// the address is the same for all languages, so the browser has to ask if its copy is still the right one:
		String etag = "\"" + Integer.toHexString(svg.hashCode()) + "\"";
		response.setHeader("Cache-Control", "private, no-cache");
		response.setHeader("ETag", etag);
		if (etag.equals(request.getHeader("If-None-Match"))) {
			response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
			return;
		}
		byte[] data = svg.getBytes(StandardCharsets.UTF_8);
		response.setContentType(CONTENT_TYPE);
		response.setContentLength(data.length);
		response.getOutputStream().write(data);
	}
}
