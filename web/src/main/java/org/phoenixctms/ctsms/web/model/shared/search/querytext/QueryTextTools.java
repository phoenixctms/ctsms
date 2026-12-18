package org.phoenixctms.ctsms.web.model.shared.search.querytext;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.phoenixctms.ctsms.vo.CriterionPropertyVO;
import org.phoenixctms.ctsms.vo.CriterionRestrictionVO;
import org.phoenixctms.ctsms.vo.CriterionTieVO;
import org.phoenixctms.ctsms.vo.ECRFFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.InquiryOutVO;
import org.phoenixctms.ctsms.vo.IntermediateSetSummaryVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.web.model.shared.search.IntermediateSetSteps;
import org.phoenixctms.ctsms.web.util.WebUtil;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

/**
 * Read-only lookups and the parse check the query agent calls in-process, with the session auth of the user who clicked Generate.
 */
public class QueryTextTools {

	public static final String SEARCH_TRIALS = "searchTrials";
	public static final String SEARCH_INPUT_FIELDS = "searchInputFields";
	public static final String SEARCH_TRIAL_INQUIRIES = "searchTrialInquiries";
	public static final String SEARCH_TRIAL_PROBAND_LIST_ATTRIBUTES = "searchTrialProbandListAttributes";
	public static final String SEARCH_TRIAL_ECRF_FIELDS = "searchTrialEcrfFields";
	public static final String SEARCH_PROPERTY_VALUES = "searchPropertyValues";
	public static final String COLLECT_FACET = "collectFacet";
	public static final String PARSE_QUERY = "parseQuery";
	public static final String CHECK_SETS = "checkSets";
	// the properties that take the uniqueName from the trial tools
	public static final String INQUIRY_PROPERTY = "proband.inquiryValues.inquiry.id";
	public static final String PROBAND_LIST_ATTRIBUTE_PROPERTY = "proband.trialParticipations.tagValues.tag.id";
	public static final String ECRF_FIELD_PROPERTY = "proband.trialParticipations.ecrfValues.ecrfField.id";
	private static final int PAGE_SIZE = 100;
	// the lines of the result sets and of the set steps checkSets lists
	private static final int MAX_SET_LINES = 60;
	private static final int MAX_STEP_LINES = 60;
	private static final int MAX_SET_EXPRESSION_LENGTH = 160;
	private static final int MAX_TIED_GROUP_LENGTH = 120;
	private static final String STEP_REFERENCE = "step {0}";
	private static final int MAX_INPUT_FIELDS = 30;
	// each checked input field costs up to three usage count queries
	private static final int MAX_CHECKED_INPUT_FIELDS = 100;
	private static final int MAX_SELECTION_VALUES = 50;
	private static final int MAX_OPTION_MATCHES = 500;
	// the pages read to find the fields storing a text
	private static final int MAX_TEXT_VALUE_PAGES = 20;
	// the stored texts read to tell the ways a term is written
	private static final int MAX_TEXT_VALUES = 500;
	private static final String DIAGNOSIS_CODE_PREFIX = "proband.diagnoses.code.";
	private static final String DIAGNOSIS_CODE = DIAGNOSIS_CODE_PREFIX + "primaryCode";
	// an ICD-10 code such as E11 or E11.9
	private static final Pattern DIAGNOSIS_CODE_TERM = Pattern.compile("([A-Z][0-9]{2}(?:\\.[0-9]{1,2})?)[.%-]*", Pattern.CASE_INSENSITIVE);
	private static final String FIRST_LINE_VALUE_SUFFIX = "truncatedStringValue";
	private static final String TEXT_VALUE_SUFFIX = "stringValue";
	private static final String SELECTION_VALUE_SUFFIX = "selectionValues.value";
	private static final String BOOLEAN_VALUE_SUFFIX = "booleanValue";
	private static final int MAX_FACET_TERMS = 20;
	private static final int MIN_FACET_TERM_LENGTH = 2;
	// the usage count queries of one facet
	private static final int MAX_FACET_USAGE_COUNTS = 600;
	// the characters that usually start or end a word
	private static final String[] WORD_STARTS = new String[] { " ", "(" };
	private static final String[] WORD_ENDS = new String[] { " ", ",", ".", ";", ")" };
	private static final String[] ANY_CHARACTER = new String[] { "" };
	// a last word up to this length must end where the term ends
	private static final int SHORT_WORD_LENGTH = 3;
	// a first word up to this length must start where the term starts
	private static final int SHORT_CODE_LENGTH = 4;
	private static final Pattern FACET_PLACEHOLDER = Pattern.compile("\\{\\s*(F\\d+)((?:\\s*-\\s*B\\d+[a-z]*)*)\\s*\\}", Pattern.CASE_INSENSITIVE);
	// a tie with anything else on its line
	private static final Pattern SHARED_LINE = Pattern.compile("[^\\s][ \\t]*[∩∪∖∧∨]|[∩∪∖∧∨][ \\t]*[^\\s]");
	private static final int MAX_LISTED_BRANCH_SIZES = 8;
	// words of option values and texts that name the absence or the past of a facet, in the languages of the field data
	private static final Set<String> OPPOSITE_WORDS = new HashSet<String>(Arrays.asList("ex", "former", "formerly", "previous", "previously", "past", "stopped", "quit",
			"never", "not", "no", "non", "none", "without", "ehemalig", "ehemals", "ehemaliger", "ehemalige", "früher", "frueher", "nie", "niemals", "nein", "ohne"));
	// prefixes of compounds such as Nichtraucher or keinerlei
	private static final String[] OPPOSITE_PREFIXES = new String[] { "nicht", "kein", "non" };
	private static final Pattern BRANCH_EXCLUSION = Pattern.compile("-\\s*(B\\d+[a-z]*)", Pattern.CASE_INSENSITIVE);
	private static final String NO_MATCHES = "no matches";
	private static final String ERROR_PREFIX = "error: ";
	private static final String NO_FIELD_COLLECTIONS = "error: this search has no inquiries, eCRF fields or proband list attributes to collect from";
	private final AuthenticationVO auth;
	private final DBModule module;
	private final Integer maxCriterions;
	private final Collection<CriterionPropertyVO> properties;
	private final boolean json;
	private final ArrayList<Facet> facets = new ArrayList<Facet>();
	private int facetCount;
	// the number fields each searchInputFields call listed, by its search text
	private final LinkedHashMap<String, ArrayList<NumberBranch>> numberBranches = new LinkedHashMap<String, ArrayList<NumberBranch>>();
	// the names of the fields searchInputFields listed, by their title
	private final HashMap<String, String> listedTitles = new HashMap<String, String>();
	private final HashSet<String> objections = new HashSet<String>();
	private String lastValidText;
	private Collection<CriterionInVO> lastValidCriterions;
	private HashMap<Long, CriterionTieVO> ties;
	// the agent shows each tool call in the progress panel; the REST API does not
	private boolean reportSteps;
	private QueryTextStep pendingStep;

	public QueryTextTools(AuthenticationVO auth, DBModule module, Integer maxCriterions, Collection<CriterionPropertyVO> properties, boolean json) {
		this.json = json;
		this.auth = auth;
		this.module = module;
		this.maxCriterions = maxCriterions;
		this.properties = properties;
	}

	public void setReportSteps(boolean reportSteps) {
		this.reportSteps = reportSteps;
	}

	/**
	 * The summary of the last tool call for the progress panel, such as the number of fields found. The agent takes it once the tool has finished;
	 * langchain4j runs the tools of a run one after the other.
	 */
	public QueryTextStep takeStep() {
		QueryTextStep step = pendingStep;
		pendingStep = null;
		return step;
	}

	private void report(String key, Object... args) {
		if (reportSteps) {
			pendingStep = new QueryTextStep(QueryTextStep.Kind.TOOL, false, null, key, args);
		}
	}

	// reports the error a tool returns to the model
	private String reportError(String toolName, String errorText) {
		if (reportSteps) {
			pendingStep = new QueryTextStep(QueryTextStep.Kind.TOOL, true, null, "search_query_text_step_tool_error", QueryTextStep.toolAction(toolName),
					errorText.startsWith(ERROR_PREFIX) ? errorText.substring(ERROR_PREFIX.length()) : errorText);
		}
		return errorText;
	}

	private static Integer count(int value) {
		return Integer.valueOf(value);
	}

	/**
	 * The last query text parseQuery accepted. Models tend to retype the validated query in their answer and lose operators or parentheses on the way.
	 */
	public String getLastValidText() {
		return lastValidText;
	}

	/**
	 * The criterions parsed from the last valid text, so the view does not have to parse it again.
	 */
	public Collection<CriterionInVO> getLastValidCriterions() {
		return lastValidCriterions;
	}

	private static PSFVO createPsf(String filterField, String namePart) {
		PSFVO psf = new PSFVO();
		psf.setFirst(0);
		psf.setPageSize(PAGE_SIZE);
		if (!CommonUtil.isEmptyString(namePart)) {
			Map<String, String> filters = new HashMap<String, String>();
			filters.put(filterField, namePart.trim());
			psf.setFilters(filters);
		}
		return psf;
	}

	private static PSFVO createCountPsf() {
		PSFVO psf = new PSFVO();
		psf.setFirst(0);
		psf.setPageSize(1);
		psf.setUpdateRowCount(true);
		return psf;
	}

	private static long rowCount(Collection<?> rows, PSFVO psf) {
		return psf.getRowCount() != null ? psf.getRowCount() : (rows == null ? 0 : rows.size());
	}

	private static void addInputFields(LinkedHashMap<Long, InputFieldOutVO> fields, Collection<InputFieldOutVO> found) {
		if (found != null) {
			Iterator<InputFieldOutVO> it = found.iterator();
			while (it.hasNext()) {
				InputFieldOutVO field = it.next();
				if (!fields.containsKey(field.getId())) {
					fields.put(field.getId(), field);
				}
			}
		}
	}

	/**
	 * A collection that stores input field values: the criterion property binding the input field (its value is the field name)
	 * and the property path prefix of its value properties.
	 */
	private enum FieldCollection {

		INQUIRY("proband.inquiryValues.inquiry.field.id", "proband.inquiryValues.value.", "inquiryValues.value.stringValue"),
		ECRF_FIELD("proband.trialParticipations.ecrfValues.ecrfField.field.id", "proband.trialParticipations.ecrfValues.value.", "fieldValues.value.stringValue"),
		PROBAND_LIST_ATTRIBUTE("proband.trialParticipations.tagValues.tag.field.id", "proband.trialParticipations.tagValues.value.", "tagValues.value.stringValue");

		private final String fieldProperty;
		private final String valuePrefix;
		// the filter of the collection's list on the text of its values
		private final String textValueFilter;

		private FieldCollection(String fieldProperty, String valuePrefix, String textValueFilter) {
			this.fieldProperty = fieldProperty;
			this.valuePrefix = valuePrefix;
			this.textValueFilter = textValueFilter;
		}
	}

	private long usageCount(FieldCollection collection, long fieldId) throws AuthenticationException, AuthorisationException, ServiceException {
		PSFVO psf = createCountPsf();
		return rowCount(listCollection(collection, fieldId, psf), psf);
	}

	// the inquiries, eCRF fields or proband list attributes, of one input field or of all
	private Collection<?> listCollection(FieldCollection collection, Long fieldId, PSFVO psf) throws AuthenticationException, AuthorisationException, ServiceException {
		switch (collection) {
			case INQUIRY:
				return WebUtil.getServiceLocator().getInputFieldService().getInquiryList(auth, fieldId, psf);
			case ECRF_FIELD:
				return WebUtil.getServiceLocator().getInputFieldService().getEcrfFieldList(auth, fieldId, psf);
			default:
				return WebUtil.getServiceLocator().getInputFieldService().getProbandListEntryTagList(auth, fieldId, psf);
		}
	}

	private static InputFieldOutVO collectionField(Object item) {
		if (item instanceof InquiryOutVO) {
			return ((InquiryOutVO) item).getField();
		} else if (item instanceof ECRFFieldOutVO) {
			return ((ECRFFieldOutVO) item).getField();
		} else if (item instanceof ProbandListEntryTagOutVO) {
			return ((ProbandListEntryTagOutVO) item).getField();
		}
		return null;
	}

	// the operator name of the user's locale, if the property allows the restriction
	private static String restrictionName(CriterionPropertyVO propertyVO, CriterionRestriction restriction) {
		if (propertyVO.getValidRestrictions() == null) {
			return null;
		}
		Iterator<CriterionRestrictionVO> it = propertyVO.getValidRestrictions().iterator();
		while (it.hasNext()) {
			CriterionRestrictionVO restrictionVO = it.next();
			if (restrictionVO != null && restriction.equals(restrictionVO.getRestriction()) && !CommonUtil.isEmptyString(restrictionVO.getName())) {
				return restrictionVO.getName();
			}
		}
		return null;
	}

	// the value property that holds an answer of this field type
	private static String valuePropertySuffix(InputFieldOutVO field) {
		if (field == null || field.getFieldType() == null || field.getFieldType().getType() == null) {
			return null;
		}
		switch (field.getFieldType().getType()) {
			case SINGLE_LINE_TEXT:
			case MULTI_LINE_TEXT:
			case AUTOCOMPLETE:
				// an autocomplete answer is stored as text, its suggestions are no selected items
				return "stringValue";
			case CHECKBOX:
				return "booleanValue";
			case INTEGER:
				return "longValue";
			case FLOAT:
				return "floatValue";
			case DATE:
				return "dateValue";
			case TIMESTAMP:
				return "timestampValue";
			case TIME:
				return "timeValue";
			case FILE:
				return "fileValue.id";
			default:
				return "selectionValues.value";
		}
	}

	/**
	 * Lists the criterion left-hand sides of the collections that store this field, in the property names of the user's locale, together with the value
	 * property to compare, so the agent neither guesses collections nor value properties. Returns false if no collection of this search module stores the field.
	 */
	private boolean appendCollectionBindings(StringBuilder result, InputFieldOutVO field, Collection<NumberBranch> numbers)
			throws AuthenticationException, AuthorisationException, ServiceException {
		boolean used = false;
		String valueSuffix = valuePropertySuffix(field);
		FieldCollection[] collections = FieldCollection.values();
		for (int i = 0; i < collections.length; i++) {
			FieldCollection collection = collections[i];
			CriterionPropertyVO fieldProperty = findProperty(collection.fieldProperty);
			// only count the collections the properties of this search module can bind
			if (fieldProperty == null || usageCount(collection, field.getId()) == 0) {
				continue;
			}
			if (!used) {
				appendLine(result, field.getId() + " | " + field.getName() + " | " + field.getTitle() + " | " + fieldType(field));
				used = true;
			}
			if (isNumber(field)) {
				numbers.add(new NumberBranch(fieldProperty, field));
			}
			StringBuilder line = new StringBuilder("  ");
			line.append(fieldProperty.getName()).append(" = ").append(field.getName());
			CriterionPropertyVO valueProperty = valueSuffix == null ? null : findProperty(collection.valuePrefix + valueSuffix);
			if (valueProperty != null) {
				line.append(" ∧ ").append(valueProperty.getName());
				// a plain like is case-sensitive and misses spellings, so text lines name the operator to use
				String ilike = TEXT_VALUE_SUFFIX.equals(valueSuffix) ? restrictionName(valueProperty, CriterionRestriction.ILIKE) : null;
				line.append(ilike != null ? " " + ilike + " %...%" : " ...");
			}
			appendLine(result, line.toString());
		}
		return used;
	}

	private static String errorText(Exception e) {
		return ERROR_PREFIX + e.getMessage();
	}

	@Tool(name = SEARCH_TRIALS, value = "Search trials whose name contains the given text. Returns one line per trial: id | name | title.")
	public String searchTrials(@P(name = "namePart", value = "part of the trial name, case-insensitive") String namePart) {
		try {
			Collection<TrialOutVO> trials = WebUtil.getServiceLocator().getTrialService().getTrialList(auth, null, null, createPsf("name", namePart));
			StringBuilder result = new StringBuilder();
			int count = 0;
			if (trials != null) {
				Iterator<TrialOutVO> it = trials.iterator();
				while (it.hasNext()) {
					TrialOutVO trial = it.next();
					appendLine(result, trial.getId() + " | " + trial.getName() + " | " + trial.getTitle());
					count++;
				}
			}
			report("search_query_text_step_search_trials", namePart, count(count));
			return result.length() > 0 ? result.toString() : NO_MATCHES;
		} catch (AuthenticationException | AuthorisationException | ServiceException | IllegalArgumentException e) {
			return reportError(SEARCH_TRIALS, errorText(e));
		}
	}

	@Tool(name = SEARCH_INPUT_FIELDS, value = "Search input fields whose name, title or selectable option text contains the given text. "
			+ "Returns only fields that are stored by an inquiry, eCRF field or proband list attribute. Each match is the line id | name | title | type, "
			+ "then one indented line per collection that stores the field, such as: <field property> = <field name> ∧ <value property> ..., then the selectable options as \"value\" (option text): a selection value criterion compares the value, written without the quotes. "
			+ "Each indented line is one branch: copy its two properties, then complete the value criterion with an operator and a value. "
			+ "Combine the branches of every fitting field and collection with ∪. "
			+ "Search again with other terms, such as an abbreviation or the full name in another language, to find all fitting fields.")
	public String searchInputFields(@P(name = "namePart", value = "part of the input field name, title or option text, case-insensitive") String namePart) {
		try {
			// fields name the same measure differently, so the title is searched too;
			// brand or product names often sit only in a selectable option, not in the field name
			LinkedHashMap<Long, InputFieldOutVO> fields = new LinkedHashMap<Long, InputFieldOutVO>();
			addInputFields(fields, WebUtil.getServiceLocator().getInputFieldService().getInputFieldList(auth, null, createPsf("nameL10nKey", namePart)));
			addInputFields(fields, WebUtil.getServiceLocator().getInputFieldService().getInputFieldList(auth, null, createPsf("titleL10nKey", namePart)));
			addInputFieldsBySelectionValue(fields, namePart);
			StringBuilder result = new StringBuilder();
			ArrayList<NumberBranch> numbers = new ArrayList<NumberBranch>();
			int count = 0;
			int checked = 0;
			boolean more = false;
			Iterator<InputFieldOutVO> it = fields.values().iterator();
			while (it.hasNext()) {
				// the usage counts cost up to three queries per field, so stop at the first fields in use
				if (count >= MAX_INPUT_FIELDS || checked >= MAX_CHECKED_INPUT_FIELDS) {
					appendLine(result, "more fields match, search again with a more specific text");
					more = true;
					break;
				}
				InputFieldOutVO field = it.next();
				checked++;
				if (appendCollectionBindings(result, field, numbers)) {
					listTitle(field);
					appendSelectionValues(result, field);
					count++;
				}
			}
			if (!numbers.isEmpty()) {
				numberBranches.put(namePart == null ? "" : namePart.trim().toLowerCase(Locale.ROOT), numbers);
			}
			report(more ? "search_query_text_step_search_input_fields_more" : "search_query_text_step_search_input_fields", namePart, count(count));
			return result.length() > 0 ? result.toString() : NO_MATCHES;
		} catch (AuthenticationException | AuthorisationException | ServiceException | IllegalArgumentException e) {
			return reportError(SEARCH_INPUT_FIELDS, errorText(e));
		}
	}

	private void addInputFieldsBySelectionValue(LinkedHashMap<Long, InputFieldOutVO> fields, String namePart)
			throws AuthenticationException, AuthorisationException, ServiceException {
		if (CommonUtil.isEmptyString(namePart)) {
			return;
		}
		// the values come sorted by name across all fields, and a learning autocomplete can hold many spellings of the same text,
		// so take many values to still reach the other fields with a matching option
		Collection<InputFieldSelectionSetValueOutVO> values = WebUtil.getServiceLocator().getToolsService().completeInputFieldSelectionSetValue(auth, namePart.trim(), null,
				Integer.valueOf(MAX_OPTION_MATCHES));
		if (values == null) {
			return;
		}
		Iterator<InputFieldSelectionSetValueOutVO> it = values.iterator();
		while (it.hasNext()) {
			InputFieldSelectionSetValueOutVO value = it.next();
			if (value != null && value.getField() != null && !fields.containsKey(value.getField().getId())) {
				fields.put(value.getField().getId(), value.getField());
			}
		}
	}

	@Tool(name = SEARCH_TRIAL_INQUIRIES, value = "Search the inquiries of a trial whose input field name contains the given text. Returns one line per inquiry: id | uniqueName | field name | type.")
	public String searchTrialInquiries(@P(name = "trialId", value = "trial id") long trialId, @P(name = "namePart", value = "part of the input field name, case-insensitive") String namePart) {
		try {
			Collection<InquiryOutVO> inquiries = WebUtil.getServiceLocator().getTrialService().getInquiryList(auth, trialId, null, null, false,
					createPsf("field.nameL10nKey", namePart));
			StringBuilder result = new StringBuilder();
			if (inquiries != null) {
				Iterator<InquiryOutVO> it = inquiries.iterator();
				while (it.hasNext()) {
					InquiryOutVO inquiry = it.next();
					appendLine(result, inquiry.getId() + " | " + inquiry.getUniqueName() + " | " + fieldName(inquiry.getField()) + " | " + fieldType(inquiry.getField()));
				}
			}
			report("search_query_text_step_trial_inquiries", Long.toString(trialId), namePart, count(inquiries == null ? 0 : inquiries.size()));
			return result.length() > 0 ? result.toString() : NO_MATCHES;
		} catch (AuthenticationException | AuthorisationException | ServiceException | IllegalArgumentException e) {
			return reportError(SEARCH_TRIAL_INQUIRIES, errorText(e));
		}
	}

	@Tool(name = SEARCH_TRIAL_PROBAND_LIST_ATTRIBUTES, value = "Search the proband list attributes of a trial whose input field name contains the given text. "
			+ "Returns one line per attribute: id | uniqueName | field name | type.")
	public String searchTrialProbandListAttributes(@P(name = "trialId", value = "trial id") long trialId, @P(name = "namePart", value = "part of the input field name, case-insensitive") String namePart) {
		try {
			Collection<ProbandListEntryTagOutVO> tags = WebUtil.getServiceLocator().getTrialService().getProbandListEntryTagList(auth, trialId,
					createPsf("field.nameL10nKey", namePart));
			StringBuilder result = new StringBuilder();
			if (tags != null) {
				Iterator<ProbandListEntryTagOutVO> it = tags.iterator();
				while (it.hasNext()) {
					ProbandListEntryTagOutVO tag = it.next();
					appendLine(result, tag.getId() + " | " + tag.getUniqueName() + " | " + fieldName(tag.getField()) + " | " + fieldType(tag.getField()));
				}
			}
			report("search_query_text_step_trial_proband_list_attributes", Long.toString(trialId), namePart, count(tags == null ? 0 : tags.size()));
			return result.length() > 0 ? result.toString() : NO_MATCHES;
		} catch (AuthenticationException | AuthorisationException | ServiceException | IllegalArgumentException e) {
			return reportError(SEARCH_TRIAL_PROBAND_LIST_ATTRIBUTES, errorText(e));
		}
	}

	@Tool(name = SEARCH_TRIAL_ECRF_FIELDS, value = "Search the eCRF fields of a trial whose input field name contains the given text. Returns one line per eCRF field: id | uniqueName | field name | type.")
	public String searchTrialEcrfFields(@P(name = "trialId", value = "trial id") long trialId, @P(name = "namePart", value = "part of the input field name, case-insensitive") String namePart) {
		try {
			Collection<ECRFFieldOutVO> ecrfFields = WebUtil.getServiceLocator().getTrialService().getEcrfFieldList(auth, trialId, null, false,
					createPsf("field.nameL10nKey", namePart));
			StringBuilder result = new StringBuilder();
			if (ecrfFields != null) {
				Iterator<ECRFFieldOutVO> it = ecrfFields.iterator();
				while (it.hasNext()) {
					ECRFFieldOutVO ecrfField = it.next();
					appendLine(result, ecrfField.getId() + " | " + ecrfField.getUniqueName() + " | " + fieldName(ecrfField.getField()) + " | " + fieldType(ecrfField.getField()));
				}
			}
			report("search_query_text_step_trial_ecrf_fields", Long.toString(trialId), namePart, count(ecrfFields == null ? 0 : ecrfFields.size()));
			return result.length() > 0 ? result.toString() : NO_MATCHES;
		} catch (AuthenticationException | AuthorisationException | ServiceException | IllegalArgumentException e) {
			return reportError(SEARCH_TRIAL_ECRF_FIELDS, errorText(e));
		}
	}

	@Tool(name = SEARCH_PROPERTY_VALUES, value = "Search the values of a property marked with " + SEARCH_PROPERTY_VALUES + " under Properties. "
			+ "Use this for catalog values and for answers already entered in the text or selection value properties of inquiries, eCRF fields or proband list attributes. "
			+ "Pass the full property name as listed, including the collection in parentheses. "
			+ "A selection value property lists only options of selection fields, then the fields offering a matching option, as field: \"value\" (option text). "
			+ "A text value property lists the stored texts, then the fields storing a matching text and the autocomplete fields suggesting it; compare all of them with their text value. "
			+ "Returns one line per value: the name for the expression format, or id | name for values that JSON gives by id.")
	public String searchPropertyValues(@P(name = "property", value = "the property as listed under Properties") String property,
			@P(name = "valuePart", value = "part of the value, case-insensitive") String valuePart) {
		CriterionPropertyVO propertyVO = findProperty(property);
		if (propertyVO == null) {
			String keys = ambiguousPropertyKeys(property);
			if (keys != null) {
				return reportError(SEARCH_PROPERTY_VALUES, ERROR_PREFIX + "property " + property + " is ambiguous: use one of " + keys);
			}
		}
		if (propertyVO == null || !QueryTextValues.isLookup(propertyVO)) {
			return reportError(SEARCH_PROPERTY_VALUES, noLookupError(property, propertyVO));
		}
		try {
			FieldCollection collection = valueCollection(propertyVO);
			boolean selection = collection != null && propertyVO.getProperty().endsWith(SELECTION_VALUE_SUFFIX);
			OptionMatches options = null;
			if (collection != null) {
				try {
					options = matchOptions(collection, valuePart);
				} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
					// the hints are optional, the values are still listed
				}
			}
			StringBuilder result = new StringBuilder();
			boolean ids = QueryTextValues.isEntityLookup(propertyVO);
			int count = 0;
			QueryTextValues.ValueList values = QueryTextValues.lookup(auth, propertyVO, valuePart);
			Iterator<QueryTextValues.Value> it = values.iterator();
			while (it.hasNext()) {
				QueryTextValues.Value value = it.next();
				// the plain selection values also hold the learned suggestions of autocomplete fields, which are never selected
				if (!selection || options == null || !options.autocompleteOnly(value.getName())) {
					appendLine(result, ids ? value.getKey() + " | " + value.getName() : value.getName());
					count++;
				}
			}
			if (values.isMore()) {
				appendLine(result, "... more values match, use a longer text");
			}
			report("search_query_text_step_property_values", CommonUtil.isEmptyString(propertyVO.getName()) ? property : propertyVO.getName(), valuePart,
					count(count));
			// the hits do not name their field
			if (selection) {
				appendHints(result, "fields offering a matching option (field: \"value\" (option text)):", options == null ? null : options.selectionHints);
			} else if (collection != null) {
				appendHints(result, "fields storing a matching text:", textValueFields(collection, valuePart));
				appendHints(result, "autocomplete fields suggesting the text (compare their text value):", options == null ? null : options.autocompleteHints);
			}
			return result.length() > 0 ? result.toString() : NO_MATCHES;
		} catch (AuthenticationException | AuthorisationException | ServiceException | IllegalArgumentException e) {
			return reportError(SEARCH_PROPERTY_VALUES, errorText(e));
		}
	}

	private static void appendHints(StringBuilder result, String header, CharSequence hints) {
		if (hints != null && hints.length() > 0) {
			appendLine(result, header);
			result.append('\n').append(hints);
		}
	}

	/**
	 * The input fields whose stored text in this collection contains the text, so the agent can bind each of them. Empty if the lookup fails.
	 */
	private StringBuilder textValueFields(FieldCollection collection, String valuePart) throws AuthenticationException {
		StringBuilder fields = new StringBuilder();
		LinkedHashMap<Long, InputFieldOutVO> found = new LinkedHashMap<Long, InputFieldOutVO>();
		boolean complete = collectTextValueFields(found, collection, valuePart, MAX_INPUT_FIELDS);
		Iterator<InputFieldOutVO> it = found.values().iterator();
		while (it.hasNext()) {
			appendLine(fields, "  " + it.next().getName());
		}
		if (!complete) {
			appendLine(fields, "  ... and more, use a longer text");
		}
		return fields;
	}

	private static PSFVO createTextPsf(PSFVO psf, String filterField, String text) {
		Map<String, String> filters = new HashMap<String, String>();
		filters.put(filterField, text);
		psf.setFilters(filters);
		return psf;
	}

	/**
	 * Adds the fields storing a text in this collection, up to the limit. Returns false if there may be more.
	 */
	private boolean collectTextValueFields(LinkedHashMap<Long, InputFieldOutVO> fields, FieldCollection collection, String valuePart, int maxFields)
			throws AuthenticationException {
		if (CommonUtil.isEmptyString(valuePart)) {
			return true;
		}
		try {
			// one row per matching value, sorted by field: a field with many values is counted and skipped, so it does not hide the others
			int first = 0;
			for (int page = 0; page < MAX_TEXT_VALUE_PAGES; page++) {
				PSFVO psf = createPsf(collection.textValueFilter, valuePart);
				psf.setFirst(first);
				psf.setSortField("field.id");
				psf.setSortOrder(true);
				Collection<?> items = listCollection(collection, null, psf);
				int row = 0;
				int lastFieldRow = 0;
				InputFieldOutVO lastField = null;
				Iterator<?> it = items == null ? Collections.emptyIterator() : items.iterator();
				while (it.hasNext()) {
					InputFieldOutVO field = collectionField(it.next());
					if (field != null && (lastField == null || lastField.getId() != field.getId())) {
						if (!fields.containsKey(field.getId())) {
							if (fields.size() >= maxFields) {
								return false;
							}
							fields.put(field.getId(), field);
						}
						lastField = field;
						lastFieldRow = row;
					}
					row++;
				}
				if (row < PAGE_SIZE || lastField == null) {
					return true;
				}
				PSFVO countPsf = createTextPsf(createCountPsf(), collection.textValueFilter, valuePart);
				first += lastFieldRow + (int) rowCount(listCollection(collection, lastField.getId(), countPsf), countPsf);
			}
		} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
			// the fields found so far still help
		}
		return false;
	}

	// the collection of a text or selection value property
	private static FieldCollection valueCollection(CriterionPropertyVO propertyVO) {
		if (propertyVO == null || propertyVO.getProperty() == null) {
			return null;
		}
		String path = propertyVO.getProperty();
		FieldCollection[] collections = FieldCollection.values();
		for (int i = 0; i < collections.length; i++) {
			String prefix = collections[i].valuePrefix;
			if (path.equals(prefix + TEXT_VALUE_SUFFIX) || path.equals(prefix + SELECTION_VALUE_SUFFIX)) {
				return collections[i];
			}
		}
		return null;
	}

	/**
	 * The selection set values whose name contains a text, split by the type of their field.
	 */
	private static final class OptionMatches {

		private final HashSet<String> selectionValues = new HashSet<String>();
		private final HashSet<String> autocompleteValues = new HashSet<String>();
		private final StringBuilder selectionHints = new StringBuilder();
		private final StringBuilder autocompleteHints = new StringBuilder();

		// a learned suggestion has the same name and value, so the name search finds every one of them
		private boolean autocompleteOnly(String value) {
			return autocompleteValues.contains(value) && !selectionValues.contains(value);
		}
	}

	/**
	 * Finds the selection set values containing the text, of the fields the collection stores: the options of selection fields, to compare
	 * with the selection value property, and the suggestions of autocomplete fields, whose answers are text values.
	 */
	private OptionMatches matchOptions(FieldCollection collection, String valuePart)
			throws AuthenticationException, AuthorisationException, ServiceException {
		OptionMatches matches = new OptionMatches();
		if (CommonUtil.isEmptyString(valuePart)) {
			return matches;
		}
		Collection<InputFieldSelectionSetValueOutVO> values = WebUtil.getServiceLocator().getToolsService().completeInputFieldSelectionSetValue(auth, valuePart.trim(), null,
				Integer.valueOf(MAX_OPTION_MATCHES));
		if (values == null) {
			return matches;
		}
		HashMap<Long, Boolean> stored = new HashMap<Long, Boolean>();
		int selectionHints = 0;
		int autocompleteHints = 0;
		Iterator<InputFieldSelectionSetValueOutVO> it = values.iterator();
		while (it.hasNext()) {
			InputFieldSelectionSetValueOutVO value = it.next();
			if (value == null || value.getField() == null || CommonUtil.isEmptyString(value.getValue())) {
				continue;
			}
			boolean autocomplete = InputFieldType.AUTOCOMPLETE.name().equals(fieldType(value.getField()));
			(autocomplete ? matches.autocompleteValues : matches.selectionValues).add(value.getValue());
			Boolean isStored = stored.get(value.getField().getId());
			if (isStored == null) {
				// one count query per field, so a short text matching many fields does not check them all
				isStored = stored.size() < MAX_CHECKED_INPUT_FIELDS && usageCount(collection, value.getField().getId()) > 0;
				stored.put(value.getField().getId(), isStored);
			}
			if (!isStored) {
				continue;
			}
			String hint = "  " + value.getField().getName() + ": " + optionText(value);
			if (autocomplete && autocompleteHints < MAX_SELECTION_VALUES) {
				appendLine(matches.autocompleteHints, hint);
				autocompleteHints++;
			} else if (!autocomplete && selectionHints < MAX_SELECTION_VALUES) {
				appendLine(matches.selectionHints, hint);
				selectionHints++;
			}
		}
		return matches;
	}

	// by the name key JSON lists (a property is identified by it), else by the name the expression format lists or else
	// by its path, if only one property has that name or path (as the parser, which refuses an ambiguous one)
	private CriterionPropertyVO findProperty(String property) {
		if (properties == null || CommonUtil.isEmptyString(property)) {
			return null;
		}
		String name = property.trim();
		ArrayList<CriterionPropertyVO> byName = new ArrayList<CriterionPropertyVO>();
		ArrayList<CriterionPropertyVO> byPath = new ArrayList<CriterionPropertyVO>();
		Iterator<CriterionPropertyVO> it = properties.iterator();
		while (it.hasNext()) {
			CriterionPropertyVO propertyVO = it.next();
			if (name.equalsIgnoreCase(propertyVO.getNameL10nKey())) {
				return propertyVO;
			}
			if (name.equalsIgnoreCase(propertyVO.getName())) {
				byName.add(propertyVO);
			}
			if (name.equalsIgnoreCase(propertyVO.getProperty())) {
				byPath.add(propertyVO);
			}
		}
		if (!byName.isEmpty()) {
			return byName.size() == 1 ? byName.get(0) : null;
		}
		return byPath.size() == 1 ? byPath.get(0) : null;
	}

	// the name keys of the properties a name or path that findProperty cannot resolve stands for, or null
	private String ambiguousPropertyKeys(String property) {
		if (properties == null || CommonUtil.isEmptyString(property)) {
			return null;
		}
		String name = property.trim();
		ArrayList<String> byName = new ArrayList<String>();
		ArrayList<String> byPath = new ArrayList<String>();
		Iterator<CriterionPropertyVO> it = properties.iterator();
		while (it.hasNext()) {
			CriterionPropertyVO propertyVO = it.next();
			if (name.equalsIgnoreCase(propertyVO.getName())) {
				byName.add(propertyVO.getNameL10nKey());
			}
			if (name.equalsIgnoreCase(propertyVO.getProperty())) {
				byPath.add(propertyVO.getNameL10nKey());
			}
		}
		ArrayList<String> keys = byName.isEmpty() ? byPath : byName;
		return keys.size() > 1 ? String.join(", ", keys) : null;
	}

	/**
	 * A branch of a facet: one input field in one collection, with every value of it that matches a term of the facet.
	 */
	private static final class FacetBranch {

		private final FieldCollection collection;
		private final InputFieldOutVO field;
		// option value -> option text, sorted as the options are lettered
		private final TreeMap<String, String> options = new TreeMap<String, String>();
		private final LinkedHashSet<String> patterns = new LinkedHashSet<String>();
		private boolean checked;
		private boolean optionsListed;
		private String label;
		private String text;
		// the parsed criteria of the text, which checkSets finds in the result sets
		private Collection<CriterionInVO> criterions;
		private String error;

		// a branch comparing the diagnosis code has no field and collection
		private final String diagnosisCode;

		private FacetBranch(FieldCollection collection, InputFieldOutVO field) {
			this.collection = collection;
			this.field = field;
			this.diagnosisCode = null;
		}

		private FacetBranch(String diagnosisCode) {
			this.collection = null;
			this.field = null;
			this.diagnosisCode = diagnosisCode;
		}
	}

	/**
	 * A number field with a collection that stores it, as searchInputFields listed it.
	 */
	private static final class NumberBranch {

		private final CriterionPropertyVO fieldProperty;
		private final InputFieldOutVO field;

		private NumberBranch(CriterionPropertyVO fieldProperty, InputFieldOutVO field) {
			this.fieldProperty = fieldProperty;
			this.field = field;
		}
	}

	/**
	 * The branches collected for one facet of a request, combined with ∪.
	 */
	private static final class Facet {

		private final String name;
		// the caller gave the name, otherwise it is the first term
		private final boolean named;
		// the spellings it was collected with, in lower case
		private final HashSet<String> searched = new HashSet<String>();
		private final ArrayList<FacetBranch> branches = new ArrayList<FacetBranch>();
		private final LinkedHashMap<Long, InputFieldOutVO> namedFields = new LinkedHashMap<Long, InputFieldOutVO>();
		private final HashMap<String, Boolean> used = new HashMap<String, Boolean>();
		private final LinkedHashMap<String, FacetBranch> branchMap = new LinkedHashMap<String, FacetBranch>();
		private String label;
		private String text;
		private int terms;
		private boolean incomplete;
		// a term is in a later line of a text, where its spellings are not looked up
		private boolean laterLines;
		// the terms over the limit
		private final ArrayList<String> leftOutTerms = new ArrayList<String>();
		// the branches a placeholder of the query leaves out
		private final HashSet<String> excluded = new HashSet<String>();

		private Facet(String name, boolean named) {
			this.name = name;
			this.named = named;
		}
	}

	@Tool(name = COLLECT_FACET, value = "Collect every inquiry, eCRF field and proband list attribute that stores the answer of one facet, such as a condition or a device, "
			+ "by every given spelling: the matching options of selection fields, the stored texts of text fields and checkbox fields named like a term. "
			+ "Returns one line per branch, the fields named like a term that it could not compare, and the group: all branches combined with ∪, ready to copy into the query.")
	public String collectFacet(@P(name = "facet", value = "a short name of the facet, such as type 1 diabetes") String facet,
			@P(name = "terms", value = "every spelling of the requested answer: the English and German name, abbreviations, codes, Arabic and Roman numerals, brand, product and manufacturer names. "
					+ "Only names of the requested answer itself: no other brand or product, not its general kind (for a named pump neither insulin pump nor other manufacturers) "
					+ "and not its opposite (for smoker not non-smoker or ex-smoker)") List<String> terms) {
		try {
			if (!hasFieldCollections()) {
				return reportError(COLLECT_FACET, NO_FIELD_COLLECTIONS);
			}
			Facet result = buildFacet(facet, terms);
			// a facet collected again replaces the earlier one, unless nothing matches this time
			String kept = null;
			Iterator<Facet> it = facets.iterator();
			while (it.hasNext()) {
				Facet earlier = it.next();
				if (earlier.named == result.named && earlier.name.equalsIgnoreCase(result.name)) {
					if (result.text == null) {
						kept = earlier.label;
					} else {
						it.remove();
					}
					result.label = earlier.label;
				}
			}
			if (result.label == null) {
				result.label = "F" + (++facetCount);
			}
			if (result.text != null) {
				facets.add(result);
			}
			String description = describeFacet(result, true);
			if (kept != null) {
				description += "\nthe earlier group of this facet stays, {" + kept + "} still stands for it";
			}
			report("search_query_text_step_collect_facet", result.name, count(terms == null ? 0 : terms.size()), count(result.branches.size()), count(result.terms),
					maxCriterions == null ? "?" : maxCriterions.toString());
			return description;
		} catch (AuthenticationException | AuthorisationException | ServiceException | IllegalArgumentException e) {
			return reportError(COLLECT_FACET, errorText(e));
		}
	}

	/**
	 * The same collection for the REST API, which keeps no facets between calls.
	 */
	public String collectFacetText(String facet, List<String> terms) throws AuthenticationException, AuthorisationException, ServiceException {
		if (!hasFieldCollections()) {
			return NO_FIELD_COLLECTIONS;
		}
		Facet result = buildFacet(facet, terms);
		result.label = "F";
		return describeFacet(result, false);
	}

	// only the proband search binds inquiries, eCRF fields and proband list attributes
	/**
	 * Whether the agent gets this tool. In a search module without properties for the answers of inquiries, eCRF fields or proband list attributes,
	 * such as the trial search, their tools can only answer that nothing matches, and the model goes on searching with other terms until the tool call limit.
	 */
	public boolean isAvailable(String toolName) {
		if (COLLECT_FACET.equals(toolName) || SEARCH_INPUT_FIELDS.equals(toolName)) {
			return hasFieldCollections();
		} else if (SEARCH_TRIAL_INQUIRIES.equals(toolName)) {
			return findProperty(INQUIRY_PROPERTY) != null;
		} else if (SEARCH_TRIAL_PROBAND_LIST_ATTRIBUTES.equals(toolName)) {
			return findProperty(PROBAND_LIST_ATTRIBUTE_PROPERTY) != null;
		} else if (SEARCH_TRIAL_ECRF_FIELDS.equals(toolName)) {
			return findProperty(ECRF_FIELD_PROPERTY) != null;
		} else if (SEARCH_PROPERTY_VALUES.equals(toolName)) {
			return !lookupPropertyNames(null).isEmpty();
		}
		return true;
	}

	/**
	 * What the model gets for the call of a tool it does not have.
	 */
	String unknownToolError(String toolName) {
		String error = "there is no tool " + toolName + " in this search. Use only the tools you were given";
		if (reportSteps) {
			// a made up name has no label
			pendingStep = new QueryTextStep(QueryTextStep.Kind.TOOL, true, null, "search_query_text_step_tool_error", toolName, error);
		}
		return ERROR_PREFIX + error;
	}

	/**
	 * Whether the search has properties whose values the model looks up.
	 */
	public boolean hasLookupProperties() {
		return isAvailable(SEARCH_PROPERTY_VALUES);
	}

	/**
	 * Whether a line starts with a criterion in the expression format: a property name, then one of its operators.
	 */
	boolean isCriterion(String line) {
		if (properties == null || line == null) {
			return false;
		}
		Iterator<CriterionPropertyVO> it = properties.iterator();
		while (it.hasNext()) {
			CriterionPropertyVO propertyVO = it.next();
			String name = propertyVO.getName();
			if (CommonUtil.isEmptyString(name) || !line.regionMatches(true, 0, name, 0, name.length()) || propertyVO.getValidRestrictions() == null) {
				continue;
			}
			String rest = line.substring(name.length());
			String operator = rest.trim();
			if (rest.equals(operator)) {
				// no blank after the name: the line goes on with another word
				continue;
			}
			Iterator<CriterionRestrictionVO> restrictionIt = propertyVO.getValidRestrictions().iterator();
			while (restrictionIt.hasNext()) {
				CriterionRestrictionVO restrictionVO = restrictionIt.next();
				String restriction = restrictionVO == null ? null : restrictionVO.getName();
				if (!CommonUtil.isEmptyString(restriction) && operator.regionMatches(true, 0, restriction, 0, restriction.length())
						&& (operator.length() == restriction.length() || Character.isWhitespace(operator.charAt(restriction.length())))) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * The names of the properties with values to look up, those containing the given text (case-insensitive) or all of them.
	 */
	private ArrayList<String> lookupPropertyNames(String containing) {
		ArrayList<String> names = new ArrayList<String>();
		if (properties == null) {
			return names;
		}
		String part = CommonUtil.isEmptyString(containing) ? null : containing.trim().toLowerCase(Locale.ROOT);
		Iterator<CriterionPropertyVO> it = properties.iterator();
		while (it.hasNext()) {
			CriterionPropertyVO propertyVO = it.next();
			if (QueryTextValues.isLookup(propertyVO) && !CommonUtil.isEmptyString(propertyVO.getName())
					&& (part == null || propertyVO.getName().toLowerCase(Locale.ROOT).contains(part)) && !names.contains(propertyVO.getName())) {
				names.add(propertyVO.getName());
			}
		}
		return names;
	}

	// why a property takes no values from searchPropertyValues, and what to do instead, so the model does not spend a round guessing
	private String noLookupError(String property, CriterionPropertyVO propertyVO) {
		if (propertyVO != null) {
			StringBuilder error = new StringBuilder(ERROR_PREFIX).append(propertyVO.getName())
					.append(" has no values to look up: write its value as Properties describes it");
			if (!CommonUtil.isEmptyString(propertyVO.getEntityName()) && propertyVO.getEntityName().endsWith("Trial") && isAvailable(SEARCH_TRIALS)) {
				error.append(", a trial by its name, which ").append(SEARCH_TRIALS).append(" finds");
			}
			return error.toString();
		}
		ArrayList<String> similar = lookupPropertyNames(property);
		return ERROR_PREFIX + "no property " + property + " with values to look up"
				+ (similar.isEmpty() ? "" : ". Properties with values to look up that contain " + property + ": " + String.join(", ", similar));
	}

	private boolean hasFieldCollections() {
		FieldCollection[] collections = FieldCollection.values();
		for (int i = 0; i < collections.length; i++) {
			if (findProperty(collections[i].fieldProperty) != null) {
				return true;
			}
		}
		return false;
	}

	private Facet buildFacet(String name, List<String> terms) throws AuthenticationException, AuthorisationException, ServiceException {
		LinkedHashMap<String, String> spellings = new LinkedHashMap<String, String>();
		ArrayList<String> leftOutTerms = new ArrayList<String>();
		if (terms != null) {
			Iterator<String> it = terms.iterator();
			while (it.hasNext()) {
				String term = it.next();
				// a single character matches nearly everything
				if (term != null && term.trim().length() >= MIN_FACET_TERM_LENGTH && term.indexOf('\n') < 0) {
					String key = term.trim().toLowerCase(Locale.ROOT);
					if (spellings.size() < MAX_FACET_TERMS) {
						spellings.putIfAbsent(key, term.trim());
					} else if (!spellings.containsKey(key)) {
						leftOutTerms.add(term.trim());
					}
				}
			}
		}
		// without a name, the first term tells the facets apart
		boolean named = !CommonUtil.isEmptyString(name);
		Facet facet = new Facet(named ? name.trim() : (spellings.isEmpty() ? "facet" : spellings.values().iterator().next()), named);
		facet.leftOutTerms.addAll(leftOutTerms);
		facet.searched.addAll(spellings.keySet());
		Iterator<String> it = spellings.values().iterator();
		while (it.hasNext()) {
			String term = it.next();
			collectOptions(facet, term);
			collectTexts(facet, term);
			collectNamedFields(facet, term);
		}
		facet.branches.addAll(facet.branchMap.values());
		addDiagnosisBranches(facet, spellings.keySet());
		Iterator<FacetBranch> pruneIt = facet.branches.iterator();
		while (pruneIt.hasNext()) {
			prunePatterns(pruneIt.next().patterns);
		}
		StringBuilder group = new StringBuilder();
		int count = 0;
		Iterator<FacetBranch> branchIt = facet.branches.iterator();
		while (branchIt.hasNext()) {
			FacetBranch branch = branchIt.next();
			branch.label = "B" + (++count);
			String text = branchText(branch);
			try {
				// a branch that does not parse alone, e.g. a field name that is not unique, would break the whole group
				branch.criterions = WebUtil.getServiceLocator().getSearchService().parseCriterionText(auth, module, text, true, null);
				branch.text = text;
				group.append(group.length() == 0 ? "(\n" : "\n∪\n").append(text);
			} catch (ServiceException | IllegalArgumentException e) {
				branch.error = e.getMessage();
			}
		}
		if (group.length() > 0) {
			group.append("\n)");
			Collection<CriterionInVO> parsed = WebUtil.getServiceLocator().getSearchService().parseCriterionText(auth, module, group.toString(), true, null);
			facet.terms = parsed == null ? 0 : parsed.size();
			// JSON gives the field by id, while the editor print of an expression adds position numbers that do not fit into another query
			facet.text = json ? formatCriterions(parsed) : null;
			if (CommonUtil.isEmptyString(facet.text)) {
				facet.text = group.toString();
			}
		}
		return facet;
	}

	// prints parsed criterions the way the editor shows them, in the format of the prompt
	private String formatCriterions(Collection<CriterionInVO> parsed) throws AuthenticationException, AuthorisationException, ServiceException {
		return formatCriterions(parsed, json);
	}

	private String formatCriterions(Collection<CriterionInVO> parsed, boolean asJson) throws AuthenticationException, AuthorisationException, ServiceException {
		if (parsed == null || parsed.isEmpty()) {
			return null;
		}
		ArrayList<CriterionInVO> criterions = new ArrayList<CriterionInVO>(parsed);
		for (int i = 0; i < criterions.size(); i++) {
			criterions.get(i).setPosition(CommonUtil.LIST_INITIAL_POSITION + i);
		}
		return WebUtil.getServiceLocator().getSearchService().formatCriterionText(auth, module, new HashSet<CriterionInVO>(criterions), asJson);
	}

	/**
	 * Adds a branch per diagnosis code among the terms. Left to the model, the code ends up in another facet or restricts its own condition.
	 */
	private void addDiagnosisBranches(Facet facet, Collection<String> terms) throws AuthenticationException, AuthorisationException, ServiceException {
		CriterionPropertyVO property = findProperty(DIAGNOSIS_CODE);
		if (property == null || restrictionName(property, CriterionRestriction.ILIKE) == null) {
			return;
		}
		// E11 sorts before E11.9, which it includes
		TreeSet<String> codes = new TreeSet<String>();
		Iterator<String> it = terms.iterator();
		while (it.hasNext()) {
			Matcher matcher = DIAGNOSIS_CODE_TERM.matcher(it.next());
			if (matcher.matches()) {
				codes.add(matcher.group(1).toUpperCase(Locale.ROOT));
			}
		}
		String included = null;
		it = codes.iterator();
		while (it.hasNext()) {
			String code = it.next();
			if (included != null && code.startsWith(included)) {
				continue;
			}
			Collection<String> known = WebUtil.getServiceLocator().getToolsService().completeAlphaIdCode(auth, code, Integer.valueOf(1));
			if (known != null && !known.isEmpty()) {
				facet.branches.add(new FacetBranch(code));
				included = code;
			}
		}
	}

	// the field property and field of a branch, or its diagnosis code
	private String branchName(FacetBranch branch) {
		if (branch.diagnosisCode != null) {
			return diagnosisText(branch.diagnosisCode);
		}
		return findProperty(branch.collection.fieldProperty).getName() + " = " + branch.field.getName();
	}

	private String diagnosisText(String code) {
		CriterionPropertyVO property = findProperty(DIAGNOSIS_CODE);
		return property.getName() + " " + restrictionName(property, CriterionRestriction.ILIKE) + " " + code + "%";
	}

	private FacetBranch facetBranch(Facet facet, FieldCollection collection, InputFieldOutVO field) {
		String key = collection.name() + ":" + field.getId();
		FacetBranch branch = facet.branchMap.get(key);
		if (branch == null) {
			branch = new FacetBranch(collection, field);
			facet.branchMap.put(key, branch);
		}
		return branch;
	}

	// whether the collection stores the field, counted once per field and collection
	private boolean isStored(Facet facet, FieldCollection collection, InputFieldOutVO field) throws AuthenticationException, AuthorisationException, ServiceException {
		String key = collection.name() + ":" + field.getId();
		Boolean stored = facet.used.get(key);
		if (stored == null) {
			if (facet.used.size() >= MAX_FACET_USAGE_COUNTS) {
				facet.incomplete = true;
				return false;
			}
			stored = usageCount(collection, field.getId()) > 0;
			facet.used.put(key, stored);
		}
		return stored;
	}

	// the options of selection fields whose text or value names the term
	private void collectOptions(Facet facet, String term) throws AuthenticationException, AuthorisationException, ServiceException {
		Collection<InputFieldSelectionSetValueOutVO> values = WebUtil.getServiceLocator().getToolsService().completeInputFieldSelectionSetValue(auth, term, null,
				Integer.valueOf(MAX_OPTION_MATCHES));
		if (values == null) {
			return;
		}
		if (values.size() >= MAX_OPTION_MATCHES) {
			facet.incomplete = true;
		}
		Iterator<InputFieldSelectionSetValueOutVO> it = values.iterator();
		while (it.hasNext()) {
			InputFieldSelectionSetValueOutVO value = it.next();
			// an autocomplete answer is stored as text, which collectTexts finds
			if (value == null || value.getField() == null || CommonUtil.isEmptyString(value.getValue()) || value.getValue().indexOf('\n') >= 0
					|| InputFieldType.AUTOCOMPLETE.name().equals(fieldType(value.getField()))) {
				continue;
			}
			// the name search also finds "Typ II" for "Typ I"
			if (!matchesTerm(value.getName(), term) && !matchesTerm(value.getValue(), term)) {
				continue;
			}
			FieldCollection[] collections = FieldCollection.values();
			for (int i = 0; i < collections.length; i++) {
				if (findProperty(collections[i].fieldProperty) != null && findProperty(collections[i].valuePrefix + SELECTION_VALUE_SUFFIX) != null
						&& isStored(facet, collections[i], value.getField())) {
					facetBranch(facet, collections[i], value.getField()).options.put(value.getValue(), optionText(value));
				}
			}
		}
	}

	// the text fields storing the term
	private void collectTexts(Facet facet, String term) throws AuthenticationException, AuthorisationException, ServiceException {
		boolean wholeWord = isStartStrict(term) || isEndStrict(term);
		String anywhere = "%" + term + "%";
		boolean partial = false;
		LinkedHashSet<String> patterns = new LinkedHashSet<String>();
		if (wholeWord && hasTextCollection()) {
			partial = addWordPatterns(facet, patterns, term);
		}
		FieldCollection[] collections = FieldCollection.values();
		for (int i = 0; i < collections.length; i++) {
			if (!isTextCollection(collections[i])) {
				continue;
			}
			LinkedHashMap<Long, InputFieldOutVO> fields = new LinkedHashMap<Long, InputFieldOutVO>();
			if (!collectTextValueFields(fields, collections[i], term, MAX_CHECKED_INPUT_FIELDS)) {
				facet.incomplete = true;
			}
			if (fields.isEmpty()) {
				continue;
			}
			LinkedHashSet<String> collectionPatterns = new LinkedHashSet<String>(patterns);
			// only the first line of a text is looked up, the term can also be in a later one
			boolean laterLines = wholeWord && textValueCount(collections[i], collections[i].textValueFilter, term) > textValueCount(collections[i],
					collections[i].textValueFilter.replace(TEXT_VALUE_SUFFIX, FIRST_LINE_VALUE_SUFFIX), term);
			if (laterLines) {
				facet.laterLines = true;
				addCommonPatterns(collectionPatterns, term);
			}
			// the fields are found by the term anywhere in a text, such as E10 in the ATC code V03AE10, so when the term is not a word
			// in every text, each pattern is checked against the texts of the field
			boolean everyText = !wholeWord || (!partial && !laterLines && !patterns.isEmpty());
			Iterator<InputFieldOutVO> it = fields.values().iterator();
			while (it.hasNext()) {
				InputFieldOutVO field = it.next();
				List<String> fieldPatterns;
				if (everyText) {
					fieldPatterns = Collections.singletonList(anywhere);
				} else {
					fieldPatterns = storedPatterns(facet, collections[i], field, collectionPatterns);
					addLineBreakPatterns(fieldPatterns, facet, collections[i], field, term);
				}
				if (!fieldPatterns.isEmpty()) {
					facetBranch(facet, collections[i], field).patterns.addAll(fieldPatterns);
				}
			}
		}
	}

	private boolean isTextCollection(FieldCollection collection) {
		return findProperty(collection.fieldProperty) != null && findProperty(collection.valuePrefix + TEXT_VALUE_SUFFIX) != null;
	}

	private boolean hasTextCollection() {
		FieldCollection[] collections = FieldCollection.values();
		for (int i = 0; i < collections.length; i++) {
			if (isTextCollection(collections[i])) {
				return true;
			}
		}
		return false;
	}

	private long textValueCount(FieldCollection collection, String filterField, String text) throws AuthenticationException, AuthorisationException, ServiceException {
		PSFVO psf = createTextPsf(createCountPsf(), filterField, text);
		return rowCount(listCollection(collection, null, psf), psf);
	}

	// the term between the characters that usually end a word
	private static void addCommonPatterns(LinkedHashSet<String> patterns, String term) {
		String[] before = isStartStrict(term) ? WORD_STARTS : ANY_CHARACTER;
		String[] after = isEndStrict(term) ? WORD_ENDS : ANY_CHARACTER;
		for (int i = 0; i < before.length; i++) {
			for (int j = 0; j < after.length; j++) {
				patterns.add("%" + before[i] + term + after[j] + "%");
			}
		}
	}

	/**
	 * Adds the patterns for the term at the start or end of a line of a longer text, which the lookup of the first lines does not show.
	 * A line break is written as \n or \r in a like pattern.
	 */
	private void addLineBreakPatterns(List<String> patterns, Facet facet, FieldCollection collection, InputFieldOutVO field, String term) throws AuthenticationException {
		boolean startStrict = isStartStrict(term);
		boolean endStrict = isEndStrict(term);
		LinkedHashSet<String> candidates = new LinkedHashSet<String>();
		if (startStrict && isTextStored(facet, collection, field, "\n" + term)) {
			String lineStart = "%\\n" + term;
			if (endStrict) {
				for (int i = 0; i < WORD_ENDS.length; i++) {
					candidates.add(lineStart + WORD_ENDS[i] + "%");
				}
				candidates.add(lineStart + "\\r%");
				candidates.add(lineStart + "\\n%");
				// the end of the text
				candidates.add(lineStart);
			} else {
				candidates.add(lineStart + "%");
			}
		}
		String[] lineBreaks = new String[] { "\\r", "\\n" };
		for (int i = 0; i < lineBreaks.length; i++) {
			String lineEnd = term + lineBreaks[i] + "%";
			if (!isTextStored(facet, collection, field, patternText(lineEnd))) {
				continue;
			}
			if (startStrict) {
				// the start of the text
				candidates.add(lineEnd);
				for (int j = 0; endStrict && j < WORD_STARTS.length; j++) {
					candidates.add("%" + WORD_STARTS[j] + lineEnd);
				}
			} else {
				candidates.add("%" + lineEnd);
			}
		}
		Iterator<String> it = candidates.iterator();
		while (it.hasNext()) {
			String pattern = it.next();
			if (isTextStored(facet, collection, field, patternText(pattern))) {
				patterns.add(pattern);
			}
		}
	}

	// the text of a line break pattern without the wildcards
	private static String patternText(String pattern) {
		return pattern.replace("%", "").replace("\\r", "\r").replace("\\n", "\n");
	}

	/**
	 * Whether the field stores the text somewhere, with one count query per text.
	 */
	private boolean isTextStored(Facet facet, FieldCollection collection, InputFieldOutVO field, String text) throws AuthenticationException {
		String key = "pattern:" + collection.name() + ":" + field.getId() + ":" + text;
		Boolean stored = facet.used.get(key);
		if (stored == null) {
			if (facet.used.size() >= MAX_FACET_USAGE_COUNTS) {
				// too many queries: keep the pattern unchecked, it still matches only the term as a word
				facet.incomplete = true;
				return true;
			}
			PSFVO psf = createTextPsf(createCountPsf(), collection.textValueFilter, text);
			try {
				stored = rowCount(listCollection(collection, field.getId(), psf), psf) > 0;
			} catch (AuthorisationException | ServiceException | IllegalArgumentException e) {
				stored = true;
			}
			facet.used.put(key, stored);
		}
		return stored;
	}

	/**
	 * The patterns whose text, without the wildcards, the field stores somewhere, with one count query each.
	 */
	private List<String> storedPatterns(Facet facet, FieldCollection collection, InputFieldOutVO field, Collection<String> patterns) throws AuthenticationException {
		ArrayList<String> stored = new ArrayList<String>();
		Iterator<String> it = patterns.iterator();
		while (it.hasNext()) {
			String pattern = it.next();
			if (isTextStored(facet, collection, field, pattern.replace("%", ""))) {
				stored.add(pattern);
			}
		}
		return stored;
	}

	/**
	 * Adds a like pattern per way the stored texts write the term as a word, so "Typ I" does not match "Typ II". Returns whether a text
	 * contains the term only as a part of a word.
	 */
	private boolean addWordPatterns(Facet facet, LinkedHashSet<String> patterns, String term) throws AuthenticationException, AuthorisationException, ServiceException {
		Collection<String> texts = WebUtil.getServiceLocator().getToolsService().completeInputFieldTextValue(auth, term, Integer.valueOf(MAX_TEXT_VALUES));
		if (texts == null) {
			return false;
		}
		boolean partial = false;
		if (texts.size() >= MAX_TEXT_VALUES) {
			facet.incomplete = true;
			// the texts left out can hold the term as a part of a word
			partial = true;
		}
		// like is not case-sensitive, so "Libre" and "libre" are the same pattern
		HashSet<String> seen = new HashSet<String>();
		String lowerTerm = term.toLowerCase(Locale.ROOT);
		Iterator<String> it = texts.iterator();
		while (it.hasNext()) {
			String text = it.next();
			String lower = text == null ? "" : text.toLowerCase(Locale.ROOT);
			if (text == null || lower.length() != text.length()) {
				continue;
			}
			int index = lower.indexOf(lowerTerm);
			while (index >= 0) {
				int end = index + term.length();
				if (isTermStart(text, index, term) && isTermEnd(text, end, term)) {
					String pattern = wordPattern(text, index, end);
					if (pattern != null && seen.add(pattern.toLowerCase(Locale.ROOT))) {
						patterns.add(pattern);
					}
				} else {
					partial = true;
				}
				index = lower.indexOf(lowerTerm, index + 1);
			}
		}
		return partial;
	}

	// %ypso% already matches every text that %ypsomed% or % ypsopump % match, so these only cost query terms
	private static void prunePatterns(LinkedHashSet<String> patterns) {
		ArrayList<String> stems = new ArrayList<String>();
		Iterator<String> it = patterns.iterator();
		while (it.hasNext()) {
			String pattern = it.next();
			if (pattern.length() > 2 && pattern.startsWith("%") && pattern.endsWith("%") && pattern.indexOf('%', 1) == pattern.length() - 1) {
				stems.add(pattern.substring(1, pattern.length() - 1).toLowerCase(Locale.ROOT));
			}
		}
		it = patterns.iterator();
		while (it.hasNext()) {
			String pattern = it.next();
			String literal = pattern.replace("%", "").toLowerCase(Locale.ROOT);
			for (int i = 0; i < stems.size(); i++) {
				String stem = stems.get(i);
				if (literal.contains(stem) && !literal.equals(stem)) {
					it.remove();
					break;
				}
			}
		}
	}

	// the term with the character before and after it, which a like cannot express as a word boundary otherwise
	private static String wordPattern(String text, int index, int end) {
		StringBuilder pattern = new StringBuilder();
		if (index > 0) {
			char before = text.charAt(index - 1);
			if (!isPatternChar(before)) {
				return null;
			}
			pattern.append('%').append(before);
		}
		pattern.append(text, index, end);
		if (end < text.length()) {
			char after = text.charAt(end);
			if (!isPatternChar(after)) {
				return null;
			}
			pattern.append(after).append('%');
		}
		return pattern.toString();
	}

	// a character a pattern can hold literally on one line
	private static boolean isPatternChar(char c) {
		return c >= ' ' && c != '%' && c != '_';
	}

	// a short first word or code must start a word, so "IDDM" does not match "NIDDM"; a longer brand like "Libre" also matches "FreestyleLibre"
	private static boolean isTermStart(String text, int index, String term) {
		return index == 0 || !Character.isLetterOrDigit(text.charAt(index - 1)) || !isStartStrict(term);
	}

	private static boolean isStartStrict(String term) {
		String trimmed = term.trim();
		int space = trimmed.indexOf(' ');
		String firstWord = space < 0 ? trimmed : trimmed.substring(0, space);
		return firstWord.length() <= SHORT_CODE_LENGTH;
	}

	// a short last word or a number must end there, so "Typ 1" does not match "Typ 10"; a longer stem like "Ypso" may go on
	private static boolean isTermEnd(String text, int end, String term) {
		return end >= text.length() || !Character.isLetterOrDigit(text.charAt(end)) || !isEndStrict(term);
	}

	private static boolean isEndStrict(String term) {
		String trimmed = term.trim();
		String lastWord = trimmed.substring(trimmed.lastIndexOf(' ') + 1);
		return lastWord.length() <= SHORT_WORD_LENGTH || Character.isDigit(lastWord.charAt(lastWord.length() - 1));
	}

	private static boolean matchesTerm(String text, String term) {
		if (CommonUtil.isEmptyString(text) || CommonUtil.isEmptyString(term)) {
			return false;
		}
		String lower = text.toLowerCase(Locale.ROOT);
		String lowerTerm = term.trim().toLowerCase(Locale.ROOT);
		if (lower.length() != text.length()) {
			return lower.contains(lowerTerm);
		}
		int index = lower.indexOf(lowerTerm);
		while (index >= 0) {
			if (isTermStart(text, index, term) && isTermEnd(text, index + lowerTerm.length(), term)) {
				return true;
			}
			index = lower.indexOf(lowerTerm, index + 1);
		}
		return false;
	}

	// checkbox fields named like the term are a branch with true, other fields named like it are listed to check
	private void collectNamedFields(Facet facet, String term) throws AuthenticationException, AuthorisationException, ServiceException {
		LinkedHashMap<Long, InputFieldOutVO> fields = new LinkedHashMap<Long, InputFieldOutVO>();
		String[] filterFields = new String[] { "nameL10nKey", "titleL10nKey" };
		for (int i = 0; i < filterFields.length; i++) {
			Collection<InputFieldOutVO> found = WebUtil.getServiceLocator().getInputFieldService().getInputFieldList(auth, null, createPsf(filterFields[i], term));
			addInputFields(fields, found);
			if (found != null && found.size() >= PAGE_SIZE) {
				facet.incomplete = true;
			}
		}
		Iterator<InputFieldOutVO> it = fields.values().iterator();
		while (it.hasNext()) {
			InputFieldOutVO field = it.next();
			if (!matchesTerm(field.getName(), term) && !matchesTerm(field.getTitle(), term)) {
				continue;
			}
			boolean checkbox = InputFieldType.CHECKBOX.name().equals(fieldType(field));
			FieldCollection[] collections = FieldCollection.values();
			for (int i = 0; i < collections.length; i++) {
				if (findProperty(collections[i].fieldProperty) == null || !isStored(facet, collections[i], field)) {
					continue;
				}
				if (checkbox && findProperty(collections[i].valuePrefix + BOOLEAN_VALUE_SUFFIX) != null) {
					facetBranch(facet, collections[i], field).checked = true;
				} else if (facet.namedFields.size() < MAX_INPUT_FIELDS) {
					facet.namedFields.putIfAbsent(field.getId(), field);
				} else if (!facet.namedFields.containsKey(field.getId())) {
					facet.incomplete = true;
				}
			}
		}
	}

	// field property = field name ∧ the value criteria, several of them combined with ∨ in parentheses
	// letters, as a number is taken for the one in an option value such as 02_ACTIVE_SMOKER
	private static String optionLabel(FacetBranch branch, int number) {
		String letters = "";
		for (int n = number; n > 0; n = (n - 1) / 26) {
			letters = (char) ('a' + (n - 1) % 26) + letters;
		}
		return branch.label + letters;
	}

	private static boolean isExcluded(Collection<String> excluded, FacetBranch branch, int number) {
		return excluded.contains(optionLabel(branch, number).toUpperCase(Locale.ROOT));
	}

	// the options with the labels that leave out a single one, as fields such as a smoking status also match with the opposite
	private static String optionList(FacetBranch branch) {
		StringBuilder result = new StringBuilder();
		int number = 0;
		Iterator<String> it = branch.options.values().iterator();
		while (it.hasNext()) {
			number++;
			result.append(number == 1 ? "" : ", ");
			if (branch.options.size() > 1) {
				result.append(optionLabel(branch, number)).append(' ');
			}
			result.append(it.next());
		}
		return result.toString();
	}

	private static int countExcludedOptions(Facet facet, FacetBranch branch) {
		int count = 0;
		for (int i = 1; i <= branch.options.size(); i++) {
			if (isExcluded(facet.excluded, branch, i)) {
				count++;
			}
		}
		return count;
	}

	private String branchText(FacetBranch branch) {
		return branchText(branch, null);
	}

	// null if the exclusions leave nothing of the branch
	private String branchText(FacetBranch branch, Collection<String> excluded) {
		if (branch.diagnosisCode != null) {
			return diagnosisText(branch.diagnosisCode);
		}
		ArrayList<String> values = new ArrayList<String>();
		String prefix = branch.collection.valuePrefix;
		if (branch.checked) {
			values.add(findProperty(prefix + BOOLEAN_VALUE_SUFFIX).getName() + " = true");
		}
		if (!branch.options.isEmpty()) {
			String property = findProperty(prefix + SELECTION_VALUE_SUFFIX).getName();
			int number = 0;
			Iterator<String> it = branch.options.keySet().iterator();
			while (it.hasNext()) {
				String option = it.next();
				number++;
				if (excluded == null || !isExcluded(excluded, branch, number)) {
					values.add(property + " = " + option);
				}
			}
		}
		if (!branch.patterns.isEmpty()) {
			CriterionPropertyVO textProperty = findProperty(prefix + TEXT_VALUE_SUFFIX);
			String ilike = restrictionName(textProperty, CriterionRestriction.ILIKE);
			Iterator<String> it = branch.patterns.iterator();
			while (it.hasNext()) {
				values.add(textProperty.getName() + " " + ilike + " " + it.next());
			}
		}
		if (values.isEmpty()) {
			return null;
		}
		StringBuilder text = new StringBuilder();
		text.append(findProperty(branch.collection.fieldProperty).getName()).append(" = ").append(branch.field.getName()).append("\n∧\n");
		if (values.size() > 1) {
			text.append("(\n");
		}
		for (int i = 0; i < values.size(); i++) {
			if (i > 0) {
				text.append("\n∨\n");
			}
			text.append(values.get(i));
		}
		if (values.size() > 1) {
			text.append("\n)");
		}
		return text.toString();
	}

	private String describeFacet(Facet facet, boolean placeholder) {
		StringBuilder result = new StringBuilder();
		int valid = 0;
		Iterator<FacetBranch> it = facet.branches.iterator();
		while (it.hasNext()) {
			if (it.next().text != null) {
				valid++;
			}
		}
		appendLine(result, "facet " + facet.label + " " + facet.name + ": " + valid + " branches, " + facet.terms + " query terms"
				+ (maxCriterions != null ? " (a query takes up to " + maxCriterions + ")" : ""));
		it = facet.branches.iterator();
		while (it.hasNext()) {
			FacetBranch branch = it.next();
			StringBuilder line = new StringBuilder("  ");
			line.append(branch.label).append(' ').append(branchName(branch));
			if (branch.field != null && !CommonUtil.isEmptyString(branch.field.getTitle()) && !branch.field.getTitle().equals(branch.field.getName())) {
				line.append(" (").append(branch.field.getTitle()).append(')');
			}
			line.append(':');
			if (branch.checked) {
				line.append(" checked");
			}
			if (!branch.options.isEmpty()) {
				line.append(" options ");
				line.append(optionList(branch));
			}
			if (!branch.patterns.isEmpty()) {
				line.append(" texts like ");
				Iterator<String> patternIt = branch.patterns.iterator();
				while (patternIt.hasNext()) {
					line.append(patternIt.next());
					if (patternIt.hasNext()) {
						line.append(", ");
					}
				}
			}
			if (branch.error != null) {
				line.append(" left out, does not parse: ").append(branch.error);
			}
			appendLine(result, line.toString());
		}
		if (!facet.namedFields.isEmpty()) {
			appendLine(result, "fields named like a term, not compared (add a branch if one stores the answer):");
			Iterator<InputFieldOutVO> fieldIt = facet.namedFields.values().iterator();
			while (fieldIt.hasNext()) {
				InputFieldOutVO field = fieldIt.next();
				appendLine(result, "  " + field.getName() + " | " + field.getTitle() + " | " + fieldType(field));
			}
		}
		if (facet.incomplete) {
			appendLine(result, "a term matched too many values, so the collection may be incomplete: use longer terms");
		}
		if (facet.laterLines) {
			appendLine(result, "some texts name a short term or code only after their first line, where only its common spellings are collected");
		}
		if (!facet.leftOutTerms.isEmpty()) {
			appendLine(result, "only the first " + MAX_FACET_TERMS + " terms were searched, not: " + String.join(", ", facet.leftOutTerms)
					+ ". Collect them as a facet with another name and combine both groups with ∪");
		}
		if (facet.text == null) {
			appendLine(result, NO_MATCHES);
		} else if (placeholder && json) {
			// the model writes the placeholder instead of retyping every branch, which is slow and loses branches
			appendLine(result, "write \"{" + facet.label + "}\" as a string element of the JSON array for the group of all branches, or \"{" + facet.label
					+ " -B2 -B5a}\" to leave out branches or single options that do not mean the requested answer and say so in the Note, such as [\"{F1}\", {\"tie\": \"INTERSECT\"}, \"{F2 -B4}\"]."
					+ " parseQuery and the answer expand it, and the array order counts, so give no positions.");
		} else if (placeholder) {
			appendLine(result, "write {" + facet.label + "} in the query for the group of all branches, or {" + facet.label
					+ " -B2 -B5a} to leave out branches or single options that do not mean the requested answer and say so in the Note. parseQuery and the answer expand it.");
		} else {
			appendLine(result, "group " + facet.label + ", copy it into the query as a whole; leave out a branch or a single option only if it does not mean the requested answer, and say so in the Note:");
			if (json) {
				// the positions of several groups in one query would collide
				appendLine(result, "the array order counts, so give no positions");
				appendLine(result, printWithoutPositions(JsonParser.parseString(facet.text).getAsJsonArray()));
			} else {
				appendLine(result, facet.text);
			}
		}
		return result.toString();
	}

	/**
	 * Says by how many terms a query is too long and how many each of its facets takes. With the limit alone, models collect the same
	 * facet again with nearly the same spellings until the run ends.
	 */
	private String tooManyTerms(String text, int size) {
		StringBuilder result = new StringBuilder();
		result.append("the query has ").append(size).append(" query terms, ").append(size - maxCriterions.intValue()).append(" more than the limit of ").append(maxCriterions)
				.append('.');
		Facet largest = null;
		int largestTerms = 0;
		StringBuilder sizes = new StringBuilder();
		HashSet<String> listed = new HashSet<String>();
		Matcher matcher = FACET_PLACEHOLDER.matcher(text);
		while (matcher.find()) {
			Facet facet = findFacet(matcher.group(1));
			if (facet == null || !listed.add(facet.label)) {
				continue;
			}
			int terms = facet.terms;
			Iterator<FacetBranch> it = facet.branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				if (facet.excluded.contains(branch.label) && branch.criterions != null) {
					// with the tie to the next branch
					terms -= branch.criterions.size() + 1;
				} else {
					// with the tie between two options
					terms -= 2 * countExcludedOptions(facet, branch);
				}
			}
			sizes.append(sizes.length() == 0 ? " " : ", ").append(facet.label).append(' ').append(facet.name).append(" takes ").append(terms);
			if (terms > largestTerms) {
				largest = facet;
				largestTerms = terms;
			}
		}
		if (largest != null) {
			int target = largestTerms - (size - maxCriterions.intValue());
			result.append(sizes).append(". ");
			if (target > 0) {
				result.append(largest.label).append(" may take at most ").append(target).append(" terms. Its largest branches: ").append(largestBranches(largest))
						.append(". Leave out the branches that mean the requested answer least, such as {").append(largest.label)
						.append(" -B2 -B5}, and name them in the Note. Collecting it again only helps with clearly fewer spellings, not with other ones.");
			} else {
				result.append("Collect the facets again with clearly fewer spellings each.");
			}
		}
		return result.toString();
	}

	private String largestBranches(Facet facet) {
		ArrayList<FacetBranch> branches = new ArrayList<FacetBranch>();
		Iterator<FacetBranch> it = facet.branches.iterator();
		while (it.hasNext()) {
			FacetBranch branch = it.next();
			if (branch.text != null && branch.criterions != null && !facet.excluded.contains(branch.label)) {
				branches.add(branch);
			}
		}
		Collections.sort(branches, new Comparator<FacetBranch>() {

			@Override
			public int compare(FacetBranch a, FacetBranch b) {
				return Integer.compare(countTerms(facet, b), countTerms(facet, a));
			}
		});
		StringBuilder result = new StringBuilder();
		for (int i = 0; i < branches.size() && i < MAX_LISTED_BRANCH_SIZES; i++) {
			FacetBranch branch = branches.get(i);
			// with the tie to the next branch
			result.append(i == 0 ? "" : ", ").append(branch.label).append(' ').append(branchName(branch)).append(" takes ").append(countTerms(facet, branch) + 1);
		}
		return result.toString();
	}

	// the terms of a branch without its left out options, each with a tie
	private static int countTerms(Facet facet, FacetBranch branch) {
		return branch.criterions.size() - 2 * countExcludedOptions(facet, branch);
	}

	/**
	 * Explains a ∩ next to a ∪ or ∖ on the same parenthesis level, or null if there is none. Such a query is valid, but models write
	 * A ∪ B ∩ C and mean ( A ∪ B ) ∩ C, so that C does not restrict A. A ∩ B ∖ C is left alone: it means the same either way it is read.
	 */
	static String mixedTies(Collection<CriterionInVO> criterions, Map<Long, CriterionTieVO> ties) {
		if (criterions == null) {
			return null;
		}
		ArrayDeque<EnumSet<CriterionTie>> levels = new ArrayDeque<EnumSet<CriterionTie>>();
		levels.push(EnumSet.noneOf(CriterionTie.class));
		Iterator<CriterionInVO> it = criterions.iterator();
		while (it.hasNext()) {
			CriterionTieVO tieVO = ties.get(it.next().getTieId());
			CriterionTie tie = tieVO == null ? null : tieVO.getTie();
			if (tie == null) {
				continue;
			}
			EnumSet<CriterionTie> level = levels.peek();
			switch (tie) {
				case LEFT_PARENTHESIS:
					levels.push(EnumSet.noneOf(CriterionTie.class));
					break;
				case RIGHT_PARENTHESIS:
					if (levels.size() > 1) {
						levels.pop();
					}
					break;
				case INTERSECT:
					if (level.contains(CriterionTie.UNION)) {
						return "∪ and ∩ are on the same level without parentheses. ∩ binds tighter, so A ∪ B ∩ C means A ∪ ( B ∩ C ): C does not restrict A."
								+ " If C has to hold for all, write ( A ∪ B ) ∩ C, otherwise A ∪ ( B ∩ C )";
					}
					if (level.contains(CriterionTie.EXCEPT)) {
						return "∖ and ∩ are on the same level without parentheses. ∩ binds tighter, so A ∖ B ∩ C means A ∖ ( B ∩ C ): C does not restrict A."
								+ " If C has to hold for all, write ( A ∖ B ) ∩ C, otherwise A ∖ ( B ∩ C )";
					}
					level.add(tie);
					break;
				case UNION:
					if (level.contains(CriterionTie.INTERSECT)) {
						return "∩ and ∪ are on the same level without parentheses. ∩ binds tighter, so A ∩ B ∪ C means ( A ∩ B ) ∪ C: A does not restrict C."
								+ " If A has to hold for all, write A ∩ ( B ∪ C ), otherwise ( A ∩ B ) ∪ C";
					}
					level.add(tie);
					break;
				case EXCEPT:
					level.add(tie);
					break;
				default:
					break;
			}
		}
		return null;
	}

	/**
	 * A value runs to the end of its line, so a parenthesis or tie after it is read as a part of it, and the parse error names something else.
	 */
	private String sharedLineHint(String text) {
		if (json || text == null || !SHARED_LINE.matcher(text).find()) {
			return "";
		}
		return "\nSeveral parts of the query share a line. A value runs to the end of its line, so a ) or a tie after it can become a part of the value."
				+ " Write each criterion, each tie, each placeholder and each parenthesis on a line of its own.";
	}

	private boolean bindsBranch(Collection<CriterionInVO> criterions, FacetBranch branch) {
		if (branch.diagnosisCode != null) {
			return countDiagnosisCode(criterions, branch.diagnosisCode) > 0;
		}
		return bindsField(criterions, findProperty(branch.collection.fieldProperty), branch.field);
	}

	private int countDiagnosisCode(Collection<CriterionInVO> criterions, String code) {
		int count = 0;
		CriterionPropertyVO property = findProperty(DIAGNOSIS_CODE);
		if (criterions == null || property == null) {
			return count;
		}
		Iterator<CriterionInVO> it = criterions.iterator();
		while (it.hasNext()) {
			CriterionInVO criterion = it.next();
			if (criterion.getPropertyId() != null && property.getId() == criterion.getPropertyId().longValue() && criterion.getStringValue() != null
					&& code.equalsIgnoreCase(criterion.getStringValue().replaceAll("[.%]+$", "").trim())) {
				count++;
			}
		}
		return count;
	}

	/**
	 * Names the diagnosis codes of the facets whose fields the query compares too, or null if there are none. With only other fields, the code can be the condition itself.
	 */
	private String separateDiagnosisCodes(Collection<CriterionInVO> criterions) {
		StringBuilder result = new StringBuilder();
		Iterator<Facet> facetIt = facets.iterator();
		while (facetIt.hasNext()) {
			Facet facet = facetIt.next();
			boolean fields = false;
			ArrayList<String> codes = new ArrayList<String>();
			Iterator<FacetBranch> it = facet.branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				if (branch.diagnosisCode == null) {
					fields |= bindsBranch(criterions, branch);
				} else if (bindsBranch(criterions, branch)) {
					codes.add(branch.diagnosisCode + "%");
				}
			}
			if (fields && !codes.isEmpty()) {
				result.append(result.length() == 0 ? "" : " ").append("The diagnosis code ").append(String.join(", ", codes)).append(" means ").append(facet.name)
						.append(", so it is an alternative of that group and no condition of its own: write {").append(facet.label)
						.append("}, which contains it, or ( the other branches ∪ the code ).");
			}
		}
		return result.length() == 0 ? null : result.toString();
	}

	/**
	 * Names the diagnosis codes the query compares again although a placeholder already brings them, or null if there are none.
	 */
	private String repeatedDiagnosisCodes(String text, Collection<CriterionInVO> criterions) {
		LinkedHashMap<String, Integer> included = new LinkedHashMap<String, Integer>();
		HashMap<String, String> labels = new HashMap<String, String>();
		Matcher matcher = FACET_PLACEHOLDER.matcher(text == null ? "" : text);
		while (matcher.find()) {
			Facet facet = findFacet(matcher.group(1));
			if (facet == null) {
				continue;
			}
			Iterator<FacetBranch> it = facet.branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				if (branch.diagnosisCode != null && branch.text != null && !facet.excluded.contains(branch.label)) {
					included.merge(branch.diagnosisCode, Integer.valueOf(1), Integer::sum);
					labels.put(branch.diagnosisCode, facet.label);
				}
			}
		}
		StringBuilder result = new StringBuilder();
		Iterator<Map.Entry<String, Integer>> it = included.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, Integer> code = it.next();
			if (countDiagnosisCode(criterions, code.getKey()) > code.getValue().intValue()) {
				result.append(result.length() == 0 ? "" : " ").append("{").append(labels.get(code.getKey())).append("} already contains the diagnosis code ")
						.append(code.getKey()).append("%. Remove the criterion you added for it, with its tie.");
			}
		}
		return result.length() == 0 ? null : result.toString();
	}

	/**
	 * The names of the listed fields whose title the parse error shows as the value, as a title is no field name.
	 */
	private String titleHint(String message) {
		if (message == null) {
			return "";
		}
		StringBuilder result = new StringBuilder();
		Iterator<Map.Entry<String, String>> it = listedTitles.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, String> title = it.next();
			if (message.contains("'" + title.getKey() + "'")) {
				result.append("\n'").append(title.getKey()).append("' is the title of a field. Write its name: ").append(title.getValue());
			}
		}
		return result.toString();
	}

	private void listTitle(InputFieldOutVO field) {
		if (CommonUtil.isEmptyString(field.getTitle()) || field.getTitle().equals(field.getName())) {
			return;
		}
		String title = field.getTitle().trim();
		listedTitles.merge(title, field.getName(), (a, b) -> a.equals(b) ? a : a + " or " + b);
		if (title.endsWith(":")) {
			listedTitles.merge(title.substring(0, title.length() - 1).trim(), field.getName(), (a, b) -> a.equals(b) ? a : a + " or " + b);
		}
	}

	/**
	 * The text values compared with = although they end with a wildcard, which only a like operator reads as one.
	 */
	private String wildcardHint(Collection<CriterionInVO> criterions) {
		LinkedHashSet<String> values = new LinkedHashSet<String>();
		if (criterions != null) {
			Iterator<CriterionInVO> it = criterions.iterator();
			while (it.hasNext()) {
				CriterionInVO criterion = it.next();
				if (criterion.getPropertyId() != null && criterion.getRestrictionId() != null && criterion.getStringValue() != null
						&& criterion.getStringValue().endsWith("%") && isRestriction(criterion, CriterionRestriction.EQ)) {
					values.add(criterion.getStringValue());
				}
			}
		}
		return values.isEmpty() ? "" : "\n= compares the whole value and takes no wildcard, use a like operator for: " + String.join(", ", values);
	}

	/**
	 * Names the values in quotation marks, which would be compared as a part of the value and match nothing, or null if there are none.
	 */
	private String quotedValues(Collection<CriterionInVO> criterions) {
		LinkedHashSet<String> values = new LinkedHashSet<String>();
		if (criterions != null && !json) {
			Iterator<CriterionInVO> it = criterions.iterator();
			while (it.hasNext()) {
				String value = it.next().getStringValue();
				if (value != null && value.length() > 2 && value.startsWith("\"") && value.endsWith("\"")) {
					values.add(value);
				}
			}
		}
		return values.isEmpty() ? null : "the quotation marks would be a part of the value. Write without them: " + String.join(", ", values);
	}

	/**
	 * Lists once the fields of the used groups that match with several options, as one of them can mean the opposite.
	 */
	private String severalOptions(String text) {
		StringBuilder result = new StringBuilder();
		Matcher matcher = FACET_PLACEHOLDER.matcher(text == null ? "" : text);
		while (matcher.find()) {
			Facet facet = findFacet(matcher.group(1));
			if (facet == null) {
				continue;
			}
			Iterator<FacetBranch> it = facet.branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				if (branch.text != null && !branch.optionsListed && branch.options.size() > 1 && !facet.excluded.contains(branch.label)
						&& countExcludedOptions(facet, branch) == 0) {
					branch.optionsListed = true;
					appendLine(result, "  " + facet.label + " " + facet.name + ", " + branch.field.getName() + ": " + optionList(branch));
				}
			}
		}
		return result.length() == 0 ? ""
				: "\nthese fields match with several options. Leave out each option that means the opposite or another answer, such as {F1 -B2a}. This leaves out only that option, the other options of the field stay:\n"
						+ result.toString();
	}

	/**
	 * The options left of the fields of which the query leaves out some, so leaving out the wrong one is noticed.
	 */
	private String keptOptions(String text) {
		StringBuilder result = new StringBuilder();
		HashSet<String> listed = new HashSet<String>();
		Matcher matcher = FACET_PLACEHOLDER.matcher(text == null ? "" : text);
		while (matcher.find()) {
			Facet facet = findFacet(matcher.group(1));
			if (facet == null || !listed.add(facet.label)) {
				continue;
			}
			Iterator<FacetBranch> it = facet.branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				if (branch.text == null || facet.excluded.contains(branch.label) || countExcludedOptions(facet, branch) == 0) {
					continue;
				}
				ArrayList<String> kept = new ArrayList<String>();
				int number = 0;
				Iterator<String> optionIt = branch.options.values().iterator();
				while (optionIt.hasNext()) {
					String option = optionIt.next();
					number++;
					if (!isExcluded(facet.excluded, branch, number)) {
						kept.add(option);
					}
				}
				appendLine(result, "  " + facet.label + " " + branch.label + " " + branch.field.getName() + ": " + String.join(", ", kept));
			}
		}
		return result.length() == 0 ? "" : "\nof these fields, the query keeps only the following options. Check that each of them means the requested answer:\n" + result.toString();
	}

	/**
	 * The kept options of the used groups whose value or text names a negation or a past state, such as "03_NEVER" (Nicht-Raucher) or
	 * "02_EX" (Ex-Raucher). A branch can hold only such options, as the options for the requested answer do not name the facet
	 * ("01_CURRENT" (Aktuell)), so neither severalOptions nor keptOptions lists them. A hint only, as a request can ask for them.
	 */
	private String oppositeOptions(String text) {
		StringBuilder result = new StringBuilder();
		HashSet<String> listed = new HashSet<String>();
		Matcher matcher = FACET_PLACEHOLDER.matcher(text == null ? "" : text);
		while (matcher.find()) {
			Facet facet = findFacet(matcher.group(1));
			if (facet == null || !listed.add(facet.label)) {
				continue;
			}
			Iterator<FacetBranch> it = facet.branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				if (branch.text == null || facet.excluded.contains(branch.label)) {
					continue;
				}
				ArrayList<String> opposite = new ArrayList<String>();
				int number = 0;
				Iterator<String> optionIt = branch.options.values().iterator();
				while (optionIt.hasNext()) {
					String option = optionIt.next();
					number++;
					if (!isExcluded(facet.excluded, branch, number) && namesOpposite(option)) {
						opposite.add((branch.options.size() > 1 ? optionLabel(branch, number) : branch.label) + " " + option);
					}
				}
				if (!opposite.isEmpty()) {
					appendLine(result, "  " + facet.label + " " + facet.name + ", " + branch.field.getName() + ": " + String.join(", ", opposite));
				}
			}
		}
		return result.length() == 0 ? ""
				: "\nthe query keeps these options, which name a negation or a past state such as never, not or ex. Leave out each one the request does not ask for,"
						+ " such as {F1 -B2a}, or {F1 -B3} for a branch that has only this option:\n" + result.toString();
	}

	private static boolean namesOpposite(String option) {
		String[] words = option.toLowerCase(Locale.ROOT).split("[^\\p{L}]+");
		for (int i = 0; i < words.length; i++) {
			if (OPPOSITE_WORDS.contains(words[i])) {
				return true;
			}
			for (int j = 0; j < OPPOSITE_PREFIXES.length; j++) {
				if (words[i].startsWith(OPPOSITE_PREFIXES[j])) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Names the facet whose group is an operand of its own next to the same group after ∖, which leaves no record, or null if there is none.
	 * In ( {F1} ∪ {F2} ) ∖ {F1}, records of {F2} are left, and in {F1} ∖ {F1 -B2}, those of B2.
	 */
	private String requiredAndExcluded(String text) {
		// the operands of each parenthesis level: the label and exclusions of the group, or null for anything else
		ArrayDeque<ArrayList<String>> operands = new ArrayDeque<ArrayList<String>>();
		ArrayDeque<ArrayList<CriterionTie>> operators = new ArrayDeque<ArrayList<CriterionTie>>();
		operands.push(new ArrayList<String>());
		operators.push(new ArrayList<CriterionTie>());
		Iterator<String> it = setTokens(text).iterator();
		while (it.hasNext()) {
			String token = it.next();
			if ("(".equals(token)) {
				operands.push(new ArrayList<String>());
				operators.push(new ArrayList<CriterionTie>());
			} else if (")".equals(token) && operands.size() > 1) {
				ArrayList<String> inner = operands.pop();
				ArrayList<CriterionTie> innerOperators = operators.pop();
				String facet = contradictingFacet(inner, innerOperators);
				if (facet != null) {
					return contradiction(facet);
				}
				addOperand(operands.peek(), operators.peek(), inner.size() == 1 ? inner.get(0) : "");
			} else if ("∩".equals(token) || "∪".equals(token) || "∖".equals(token)) {
				operators.peek().add("∩".equals(token) ? CriterionTie.INTERSECT : "∪".equals(token) ? CriterionTie.UNION : CriterionTie.EXCEPT);
			} else {
				addOperand(operands.peek(), operators.peek(), token);
			}
		}
		String facet = contradictingFacet(operands.peek(), operators.peek());
		return facet == null ? null : contradiction(facet);
	}

	private String contradiction(String label) {
		return "the query requires {" + label + "} (" + findFacet(label).name + ") and also takes it out with ∖, so no record is left. Write the group once: with ∖ if the request"
				+ " excludes it, otherwise with ∩.";
	}

	// the criteria and ties within one set are one operand, which is no group
	private static void addOperand(ArrayList<String> operands, ArrayList<CriterionTie> operators, String operand) {
		if (operands.size() > operators.size()) {
			operands.set(operands.size() - 1, "");
		} else {
			operands.add(operand);
		}
	}

	private static String contradictingFacet(ArrayList<String> operands, ArrayList<CriterionTie> operators) {
		if (operators.contains(CriterionTie.UNION) || operands.size() != operators.size() + 1) {
			return null;
		}
		HashSet<String> required = new HashSet<String>();
		for (int i = 0; i < operands.size(); i++) {
			if (operands.get(i).isEmpty()) {
				continue;
			}
			if (i == 0 || operators.get(i - 1) == CriterionTie.INTERSECT) {
				required.add(operands.get(i));
			}
		}
		for (int i = 1; i < operands.size(); i++) {
			if (operators.get(i - 1) == CriterionTie.EXCEPT && required.contains(operands.get(i))) {
				return operands.get(i).split(" ")[0];
			}
		}
		return null;
	}

	/**
	 * The parentheses, set operators and group placeholders of a query in either format, with an empty token for each run of other text.
	 */
	private List<String> setTokens(String text) {
		return setTokens(text, new ArrayList<String>());
	}

	/**
	 * Like {@link #setTokens(String)}, and puts the text of each token into texts: the criteria of a run of other text, an empty text for the others.
	 */
	private List<String> setTokens(String text, List<String> texts) {
		ArrayList<String> tokens = new ArrayList<String>();
		texts.clear();
		if (text == null) {
			return tokens;
		}
		if (json) {
			try {
				JsonReader reader = new JsonReader(new StringReader(text));
				reader.setLenient(true);
				JsonElement root = JsonParser.parseReader(reader);
				Iterator<JsonElement> it = jsonOrder(root.getAsJsonArray()).iterator();
				while (it.hasNext()) {
					JsonElement element = it.next();
					if (element.isJsonPrimitive()) {
						addSetTokens(tokens, texts, element.getAsString());
					} else {
						JsonObject criterion = element.getAsJsonObject();
						CriterionTie tie = jsonTie(criterion);
						String token = tie == null ? "" : setToken(tie);
						tokens.add(token);
						texts.add(token.isEmpty() ? criterionText(criterion, tie) : "");
						if (!token.isEmpty() && !")".equals(token) && (criterion.has("property") || criterion.has("propertyId"))) {
							// the criterion after its tie
							tokens.add("");
							texts.add(criterionText(criterion, null));
						}
					}
				}
			} catch (RuntimeException e) {
				// the parser reports what is wrong
				tokens.clear();
				texts.clear();
			}
		} else {
			addSetTokens(tokens, texts, text);
		}
		return tokens;
	}

	private static String setToken(CriterionTie tie) {
		switch (tie) {
			case LEFT_PARENTHESIS:
				return "(";
			case RIGHT_PARENTHESIS:
				return ")";
			case INTERSECT:
				return "∩";
			case UNION:
				return "∪";
			case EXCEPT:
				return "∖";
			default:
				return "";
		}
	}

	/**
	 * The elements in the order the parser takes: sorted by position if every element is a criterion with a position, as group
	 * placeholders are expanded without positions.
	 */
	private static List<JsonElement> jsonOrder(JsonArray array) {
		ArrayList<JsonElement> elements = new ArrayList<JsonElement>();
		boolean positioned = array.size() > 0;
		Iterator<JsonElement> it = array.iterator();
		while (it.hasNext()) {
			JsonElement element = it.next();
			elements.add(element);
			positioned &= element != null && element.isJsonObject() && jsonPosition(element.getAsJsonObject()) != null;
		}
		if (positioned) {
			Collections.sort(elements, new Comparator<JsonElement>() {

				@Override
				public int compare(JsonElement a, JsonElement b) {
					return jsonPosition(a.getAsJsonObject()).compareTo(jsonPosition(b.getAsJsonObject()));
				}
			});
		}
		return elements;
	}

	private static Long jsonPosition(JsonObject criterion) {
		JsonElement position = criterion.get("position");
		return position == null || !position.isJsonPrimitive() ? null : Long.valueOf(position.getAsLong());
	}

	// the tie of a JSON criterion, given like the parser takes it: by key such as UNION, by id, or as an object with either
	private CriterionTie jsonTie(JsonObject criterion) {
		return resolveTie(criterion.has("tie") ? criterion.get("tie") : criterion.get("tieId"));
	}

	private CriterionTie resolveTie(JsonElement tie) {
		if (tie == null || tie.isJsonNull()) {
			return null;
		}
		if (tie.isJsonObject()) {
			JsonObject object = tie.getAsJsonObject();
			CriterionTie resolved = object.has("id") ? resolveTie(object.get("id")) : null;
			return resolved != null || !object.has("name") ? resolved : resolveTie(object.get("name"));
		}
		if (!tie.isJsonPrimitive()) {
			return null;
		}
		if (tie.getAsJsonPrimitive().isNumber()) {
			try {
				// parseQuery has loaded them already
				CriterionTieVO tieVO = getTies().get(tie.getAsLong());
				return tieVO == null ? null : tieVO.getTie();
			} catch (AuthenticationException | AuthorisationException | ServiceException e) {
				return null;
			}
		}
		String name = tie.getAsString().trim();
		CriterionTie[] ties = CriterionTie.values();
		for (int i = 0; i < ties.length; i++) {
			if (ties[i].name().equalsIgnoreCase(name)) {
				return ties[i];
			}
		}
		return null;
	}

	// a JSON criterion in a line, such as "∧ proband.birthYear LE 1966"
	private static String criterionText(JsonObject criterion, CriterionTie tie) {
		StringBuilder text = new StringBuilder(tie == CriterionTie.AND ? "∧" : tie == CriterionTie.OR ? "∨" : "");
		Iterator<Map.Entry<String, JsonElement>> it = criterion.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, JsonElement> member = it.next();
			if ("position".equals(member.getKey()) || "tie".equals(member.getKey()) || "tieId".equals(member.getKey()) || member.getValue() == null
					|| !member.getValue().isJsonPrimitive()) {
				continue;
			}
			String value = member.getValue().getAsString();
			if (!value.isEmpty()) {
				text.append(text.length() == 0 ? "" : " ").append(value);
			}
		}
		return text.toString();
	}

	/**
	 * The set tokens of an expression. Within a criterion, parentheses and set operators are taken like the criterion parser
	 * takes them in a value: a ( opens a level of the value, a ) closes it or, on its own level, ends the value only at the end of
	 * the line, and ∩, ∪, ∖ or a placeholder end it only after a space or a parenthesis. A ∧ or ∨ outside value parentheses ends a
	 * value, so a ( after it is a parenthesis of the expression.
	 */
	private static void addSetTokens(List<String> tokens, List<String> texts, String text) {
		Iterator<String> it = Arrays.asList(text.split("\n")).iterator();
		while (it.hasNext()) {
			String line = it.next().trim();
			if (line.isEmpty() || line.startsWith("#")) {
				continue;
			}
			int criterionStart = -1;
			int depth = 0;
			// the position of a ∧ or ∨ that ends a value, followed by blanks only so far
			int logicalTie = -1;
			int i = 0;
			while (i < line.length()) {
				char c = line.charAt(i);
				Matcher placeholder = FACET_PLACEHOLDER.matcher(line).region(i, line.length());
				boolean tieStart = c == '∩' || c == '∪' || c == '∖' || placeholder.lookingAt();
				if (criterionStart >= 0) {
					boolean boundary = i > criterionStart && isValueBoundary(line.charAt(i - 1));
					if (depth == 0 && (c == '∧' || c == '∨') && (i == criterionStart || boundary)) {
						logicalTie = i;
					} else if (logicalTie >= 0 && c != ' ' && c != '\t') {
						if (c == '(') {
							// a ∧ or ∨ ends the value, so the parenthesis after it is one of the expression, as the parser takes it
							tokens.add("");
							texts.add(line.substring(criterionStart, i).trim());
							criterionStart = -1;
							logicalTie = -1;
							continue;
						}
						logicalTie = -1;
					}
					if (c == '(') {
						depth++;
					} else if (c == ')' && depth > 0) {
						depth--;
					} else if ((c == ')' && closesAtEndOfLine(line, i)) || (depth == 0 && boundary && tieStart)) {
						tokens.add("");
						texts.add(line.substring(criterionStart, i).trim());
						criterionStart = -1;
						continue;
					}
					i++;
				} else if (Character.isWhitespace(c)) {
					i++;
				} else if (c == '(' || c == ')' || c == '∩' || c == '∪' || c == '∖') {
					tokens.add(String.valueOf(c));
					texts.add("");
					i++;
				} else if (tieStart) {
					TreeSet<String> exclusions = new TreeSet<String>();
					Matcher exclusionMatcher = BRANCH_EXCLUSION.matcher(placeholder.group(2));
					while (exclusionMatcher.find()) {
						exclusions.add(exclusionMatcher.group(1).toUpperCase(Locale.ROOT));
					}
					tokens.add((placeholder.group(1).toUpperCase(Locale.ROOT) + " " + String.join(" ", exclusions)).trim());
					texts.add("");
					i = placeholder.end();
				} else {
					criterionStart = i;
					depth = 0;
					logicalTie = -1;
				}
			}
			if (criterionStart >= 0) {
				tokens.add("");
				texts.add(line.substring(criterionStart).trim());
			}
		}
	}

	private static boolean isValueBoundary(char c) {
		return Character.isWhitespace(c) || c == '<' || c == '(' || c == ')' || c == '>' || c == '=' || c == '!' || c == '#';
	}

	private static boolean closesAtEndOfLine(String line, int parenthesis) {
		for (int i = parenthesis + 1; i < line.length(); i++) {
			char c = line.charAt(i);
			if (c != ')' && c != ' ' && c != '\t') {
				return false;
			}
		}
		return true;
	}

	/**
	 * A hint if several facets or measures are only combined with ∪, so each one alone is enough.
	 */
	private String onlyAlternatives(String text, Collection<CriterionInVO> criterions, Map<Long, CriterionTieVO> ties) {
		if (text == null || criterions == null || !(json ? text.contains(CriterionTie.UNION.name()) : text.indexOf('∪') >= 0)) {
			return "";
		}
		Iterator<CriterionInVO> it = criterions.iterator();
		while (it.hasNext()) {
			CriterionTieVO tieVO = ties.get(it.next().getTieId());
			if (tieVO != null && tieVO.getTie() == CriterionTie.INTERSECT) {
				return "";
			}
		}
		HashSet<String> used = new HashSet<String>();
		Matcher matcher = FACET_PLACEHOLDER.matcher(text);
		while (matcher.find()) {
			used.add(matcher.group(1).toUpperCase(Locale.ROOT));
		}
		boolean measure = false;
		Iterator<ArrayList<NumberBranch>> searchIt = numberBranches.values().iterator();
		while (searchIt.hasNext() && !measure) {
			measure = bindsAny(criterions, searchIt.next());
		}
		return used.size() + (measure ? 1 : 0) < 2 ? ""
				: "\nthe query has no ∩, so a record needs only one of the conditions combined with ∪. If the request asks for all of them, put the alternatives of each condition"
						+ " in parentheses and combine the conditions with ∩: {F1} ∩ ( field ∧ value ∪ field ∧ value ).";
	}

	/**
	 * Names the branches and options the placeholders leave out although their groups do not have them, or null if there are none.
	 */
	private String unknownExclusions(String text) {
		LinkedHashSet<String> unknown = new LinkedHashSet<String>();
		Matcher matcher = FACET_PLACEHOLDER.matcher(text == null ? "" : text);
		while (matcher.find()) {
			Facet facet = findFacet(matcher.group(1));
			if (facet == null) {
				continue;
			}
			HashSet<String> labels = new HashSet<String>();
			Iterator<FacetBranch> it = facet.branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				labels.add(branch.label.toUpperCase(Locale.ROOT));
				for (int i = 1; i <= branch.options.size(); i++) {
					labels.add(optionLabel(branch, i).toUpperCase(Locale.ROOT));
				}
			}
			Matcher exclusionMatcher = BRANCH_EXCLUSION.matcher(matcher.group(2));
			while (exclusionMatcher.find()) {
				if (!labels.contains(exclusionMatcher.group(1).toUpperCase(Locale.ROOT))) {
					unknown.add(facet.label + " -" + exclusionMatcher.group(1));
				}
			}
		}
		return unknown.isEmpty() ? null : "there is no such branch or option to leave out: " + String.join(", ", unknown) + ". Use the labels collectFacet lists.";
	}

	/**
	 * What the query requires and excludes, in words, for the model to compare with the request. Its own description of the query
	 * follows the request, not the operators it wrote.
	 */
	private String structure(String text) {
		ArrayList<String> texts = new ArrayList<String>();
		String structure = QueryStructure.describe(setTokens(text, texts), texts, token -> {
			String[] parts = token.split(" ");
			Facet facet = findFacet(parts[0]);
			StringBuilder name = new StringBuilder(parts[0]);
			if (facet != null) {
				name.append(' ').append(facet.name);
			}
			if (parts.length > 1) {
				name.append(" (").append(String.join(", ", Arrays.asList(parts).subList(1, parts.length))).append(" left out)");
			}
			return name.toString();
		});
		return structure.isEmpty() ? "" : "\nthe query in words:\n" + structure + "\nCompare this with the request before you answer.";
	}

	/**
	 * An objection to a query that can be meant this way all the same. It is raised once, so the model can send the query again to keep it.
	 */
	private String objectOnce(String objection) {
		return objection == null || !objections.add(objection) ? null : objection + " If the request really asks for it this way, send the same query again.";
	}

	// an operand of a set operator: the facet labels of its placeholders and the searches whose number fields it compares
	private static final class MeasureOperand {

		private final LinkedHashSet<String> facets = new LinkedHashSet<String>();
		private final LinkedHashSet<String> measures = new LinkedHashSet<String>();
		private final HashSet<Long> fields = new HashSet<Long>();
		// parentheses with ∩ or ∖ formed it: in ( A ∖ {F1} ) ∪ B, {F1} is no alternative to B
		private boolean combined;

		private void add(MeasureOperand other) {
			facets.addAll(other.facets);
			measures.addAll(other.measures);
			fields.addAll(other.fields);
			combined |= other.combined;
		}
	}

	// the operands of one parenthesis level and whether a set operator other than ∪ joins them
	private static final class MeasureLevel {

		private final ArrayList<MeasureOperand> operands = new ArrayList<MeasureOperand>();
		private MeasureOperand current;
		private boolean otherTie;

		private MeasureOperand current() {
			if (current == null) {
				current = new MeasureOperand();
				operands.add(current);
			}
			return current;
		}

		private MeasureOperand all() {
			MeasureOperand all = new MeasureOperand();
			Iterator<MeasureOperand> it = operands.iterator();
			while (it.hasNext()) {
				all.add(it.next());
			}
			return all;
		}
	}

	/**
	 * Names a collected facet that a ∪ puts next to number comparisons of another measure, or null if there is none. Models write
	 * ( {F1} ∪ bmi > 30 ∪ bmi > 30 ) for "smokers with a BMI over 30", where a record then needs only one of them.
	 */
	private String alternativeMeasures(String text) {
		if (text == null || facets.isEmpty() || numberBranches.isEmpty()) {
			return null;
		}
		ArrayList<String> texts = new ArrayList<String>();
		List<String> tokens = setTokens(text, texts);
		ArrayDeque<MeasureLevel> levels = new ArrayDeque<MeasureLevel>();
		levels.push(new MeasureLevel());
		for (int i = 0; i < tokens.size(); i++) {
			String token = tokens.get(i);
			if ("(".equals(token)) {
				levels.push(new MeasureLevel());
			} else if (")".equals(token) && levels.size() > 1) {
				MeasureLevel inner = levels.pop();
				String result = alternativeMeasures(inner);
				if (result != null) {
					return result;
				}
				MeasureOperand folded = inner.all();
				folded.combined |= inner.otherTie;
				levels.peek().current().add(folded);
			} else if ("∩".equals(token) || "∪".equals(token) || "∖".equals(token)) {
				levels.peek().current = null;
				levels.peek().otherTie |= !"∪".equals(token);
			} else if (token.isEmpty()) {
				addMeasures(levels.peek().current(), texts.get(i));
			} else {
				levels.peek().current().facets.add(token.split(" ")[0]);
			}
		}
		return levels.size() == 1 ? alternativeMeasures(levels.peek()) : null;
	}

	private String alternativeMeasures(MeasureLevel level) {
		if (level.otherTie || level.operands.size() < 2) {
			return null;
		}
		Iterator<MeasureOperand> facetIt = level.operands.iterator();
		while (facetIt.hasNext()) {
			MeasureOperand facetOperand = facetIt.next();
			if (facetOperand.facets.size() != 1 || !facetOperand.measures.isEmpty() || facetOperand.combined) {
				continue;
			}
			Facet facet = findFacet(facetOperand.facets.iterator().next());
			if (facet == null) {
				continue;
			}
			HashSet<Long> branchFields = new HashSet<Long>();
			Iterator<FacetBranch> branchIt = facet.branches.iterator();
			while (branchIt.hasNext()) {
				FacetBranch branch = branchIt.next();
				if (branch.field != null) {
					branchFields.add(branch.field.getId());
				}
			}
			LinkedHashSet<String> measures = new LinkedHashSet<String>();
			Iterator<MeasureOperand> it = level.operands.iterator();
			while (it.hasNext()) {
				MeasureOperand operand = it.next();
				if (operand.facets.isEmpty() && !operand.measures.isEmpty() && !operand.combined && Collections.disjoint(operand.fields, branchFields)) {
					Iterator<String> measureIt = operand.measures.iterator();
					while (measureIt.hasNext()) {
						String measure = measureIt.next();
						// a facet collected by the name of the measure is the same condition, see measureFacets
						if (!facet.searched.contains(measure)) {
							measures.add(measure);
						}
					}
				}
			}
			if (!measures.isEmpty()) {
				return "{" + facet.label + "} (" + facet.name + ") and the comparisons of " + String.join(", ", measures)
						+ " are alternatives in one ∪, so a record needs only one of them. If the request asks for both, combine them with ∩ and keep the comparisons in"
						+ " parentheses of their own: {" + facet.label + "} ∩ ( comparison ∪ comparison ).";
			}
		}
		return null;
	}

	// the searches of the number fields a run of criteria compares, by the field criterion as searchInputFields lists it
	private void addMeasures(MeasureOperand operand, String run) {
		if (CommonUtil.isEmptyString(run)) {
			return;
		}
		Iterator<Map.Entry<String, ArrayList<NumberBranch>>> searchIt = numberBranches.entrySet().iterator();
		while (searchIt.hasNext()) {
			Map.Entry<String, ArrayList<NumberBranch>> search = searchIt.next();
			Iterator<NumberBranch> it = search.getValue().iterator();
			while (it.hasNext()) {
				NumberBranch branch = it.next();
				if (comparesField(run, branch)) {
					operand.measures.add(search.getKey());
					operand.fields.add(branch.field.getId());
				}
			}
		}
	}

	private boolean comparesField(String run, NumberBranch branch) {
		return selectsField(run, branch.fieldProperty, branch.field);
	}

	// the run has the field criterion of the field, as searchInputFields and collectFacet list it
	private boolean selectsField(String run, CriterionPropertyVO fieldProperty, InputFieldOutVO field) {
		if (fieldProperty == null || field == null) {
			return false;
		}
		String id = Long.toString(field.getId());
		if (json) {
			// the property by path or, as propertyId, by its id
			return Pattern.compile("(^|\\s)(" + Pattern.quote(fieldProperty.getProperty()) + "|" + fieldProperty.getId() + ")(\\s|$)").matcher(run).find()
					&& Pattern.compile("(^|\\s)" + id + "(\\s|$)").matcher(run).find();
		}
		// the parser takes property names in any case
		return Pattern.compile("(?iu:" + Pattern.quote(fieldProperty.getName()) + ")\\s*=\\s*(" + Pattern.quote(field.getName()) + "|" + id + ")\\s*($|[∧∨)])")
				.matcher(run).find();
	}

	// the run selects the field of a collected branch or of a number field searchInputFields listed
	private boolean selectsCollectedField(String run) {
		if (CommonUtil.isEmptyString(run)) {
			return false;
		}
		Iterator<Facet> facetIt = facets.iterator();
		while (facetIt.hasNext()) {
			Iterator<FacetBranch> it = facetIt.next().branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				if (branch.collection != null && selectsField(run, findProperty(branch.collection.fieldProperty), branch.field)) {
					return true;
				}
			}
		}
		Iterator<ArrayList<NumberBranch>> searchIt = numberBranches.values().iterator();
		while (searchIt.hasNext()) {
			Iterator<NumberBranch> it = searchIt.next().iterator();
			while (it.hasNext()) {
				if (comparesField(run, it.next())) {
					return true;
				}
			}
		}
		return false;
	}

	// a set of one parenthesis level: its criteria outside parentheses, and the first of its parentheses that selects a collected field
	private static final class TiedOperand {

		private final StringBuilder outside = new StringBuilder();
		private boolean outsideSelects;
		private String selectingGroup;
		// the ∧ or ∨ that ties the criteria to that parenthesis
		private String tie;
		private boolean placeholder;
	}

	// the ∧ or ∨ at the start or the end of a run of criteria, or null
	private static String logicalTie(String run, boolean atEnd) {
		String trimmed = run.trim();
		if (trimmed.isEmpty()) {
			return null;
		}
		char c = atEnd ? trimmed.charAt(trimmed.length() - 1) : trimmed.charAt(0);
		return c == '∧' || c == '∨' ? String.valueOf(c) : null;
	}

	// the sets of one parenthesis level, and whether a ∪ joins them
	private static final class TiedLevel {

		private final ArrayList<TiedOperand> operands = new ArrayList<TiedOperand>();
		private TiedOperand current;
		private boolean union;
		// the criteria of the level, and of the levels within it
		private final StringBuilder text = new StringBuilder();

		private TiedOperand current() {
			if (current == null) {
				current = new TiedOperand();
				operands.add(current);
			}
			return current;
		}
	}

	/**
	 * Names criteria, such as sex or birth year, tied with ∧ or ∨ to the parentheses of one alternative of a ∪ that select a collected field,
	 * or null if there are none. Models write sex ∧ birth year ∧ ( field ∧ value ) ∪ ( field ∧ value ) for "men over 50 who smoke",
	 * where ∧ binds tighter than ∪, so the other alternatives need neither.
	 */
	private String tiedToOneAlternative(String text) {
		if (text == null || (facets.isEmpty() && numberBranches.isEmpty())) {
			return null;
		}
		ArrayList<String> texts = new ArrayList<String>();
		List<String> tokens = setTokens(text, texts);
		ArrayDeque<TiedLevel> levels = new ArrayDeque<TiedLevel>();
		levels.push(new TiedLevel());
		for (int i = 0; i < tokens.size(); i++) {
			String token = tokens.get(i);
			if ("(".equals(token)) {
				levels.push(new TiedLevel());
			} else if (")".equals(token) && levels.size() > 1) {
				TiedLevel inner = levels.pop();
				String result = tiedToOneAlternative(inner);
				if (result != null) {
					return result;
				}
				TiedOperand operand = levels.peek().current();
				String group = inner.text.toString().trim();
				if (operand.selectingGroup == null && selectsCollectedField(group)) {
					operand.selectingGroup = group;
					operand.tie = logicalTie(operand.outside.toString(), true);
				}
				levels.peek().text.append(' ').append(group);
			} else if ("∩".equals(token) || "∪".equals(token) || "∖".equals(token)) {
				levels.peek().current = null;
				levels.peek().union |= "∪".equals(token);
			} else if (token.isEmpty()) {
				TiedOperand operand = levels.peek().current();
				if (operand.selectingGroup != null && operand.tie == null) {
					operand.tie = logicalTie(texts.get(i), false);
				}
				operand.outside.append(' ').append(texts.get(i));
				operand.outsideSelects |= selectsCollectedField(texts.get(i));
				levels.peek().text.append(' ').append(texts.get(i));
			} else {
				levels.peek().current().placeholder = true;
			}
		}
		return levels.size() == 1 ? tiedToOneAlternative(levels.peek()) : null;
	}

	private static String tiedToOneAlternative(TiedLevel level) {
		if (!level.union || level.operands.size() < 2) {
			return null;
		}
		Iterator<TiedOperand> it = level.operands.iterator();
		while (it.hasNext()) {
			TiedOperand operand = it.next();
			// the ties alone, as in ( ... ) ∧ ( ... ), are no criteria
			String outside = operand.outside.toString().replaceAll("^[\\s∧∨]+|[\\s∧∨]+$", "").replaceAll("\\s+", " ");
			if (outside.isEmpty() || operand.outsideSelects || operand.selectingGroup == null || operand.placeholder) {
				continue;
			}
			String group = operand.selectingGroup.replaceAll("\\s+", " ");
			if (group.length() > MAX_TIED_GROUP_LENGTH) {
				group = group.substring(0, MAX_TIED_GROUP_LENGTH) + " ...";
			}
			String tie = operand.tie == null ? "∧" : operand.tie;
			return outside + " is tied with " + tie + " to the parentheses of one alternative only, ( " + group + " ), as " + tie + " binds tighter than ∪. The other alternatives of"
					+ " the ∪ do not need it. If each of them needs it, make it a set of its own: " + outside + " ∩ ( alternative ∪ alternative ).";
		}
		return null;
	}

	// the input fields of the sets of one parenthesis level
	private static final class FieldLevel {

		private final ArrayList<HashSet<Long>> sets = new ArrayList<HashSet<Long>>();
		private HashSet<Long> fields = new HashSet<Long>();
		private boolean other;
		private boolean intersect;
		// the current set follows ∖
		private boolean except;

		private void endSet() {
			if (!other && !except) {
				sets.add(fields);
			}
			fields = new HashSet<Long>();
			other = false;
		}
	}

	/**
	 * Names the fields the query intersects although they store the same facet in different places, or null if there are none. No record has an answer in all of them.
	 */
	private String intersectedFields(Collection<CriterionInVO> criterions, Map<Long, CriterionTieVO> ties) {
		if (criterions == null || facets.isEmpty()) {
			return null;
		}
		HashSet<Long> fieldProperties = new HashSet<Long>();
		HashSet<Long> valueProperties = new HashSet<Long>();
		FieldCollection[] collections = FieldCollection.values();
		for (int i = 0; i < collections.length; i++) {
			CriterionPropertyVO fieldProperty = findProperty(collections[i].fieldProperty);
			if (fieldProperty != null) {
				fieldProperties.add(fieldProperty.getId());
			}
			Iterator<CriterionPropertyVO> propertyIt = properties.iterator();
			while (propertyIt.hasNext()) {
				CriterionPropertyVO property = propertyIt.next();
				if (property.getProperty() != null && property.getProperty().startsWith(collections[i].valuePrefix)) {
					valueProperties.add(property.getId());
				}
			}
		}
		ArrayDeque<FieldLevel> levels = new ArrayDeque<FieldLevel>();
		levels.push(new FieldLevel());
		Iterator<CriterionInVO> it = criterions.iterator();
		while (it.hasNext()) {
			CriterionInVO criterion = it.next();
			CriterionTieVO tieVO = ties.get(criterion.getTieId());
			CriterionTie tie = tieVO == null ? null : tieVO.getTie();
			if (tie == CriterionTie.LEFT_PARENTHESIS) {
				levels.push(new FieldLevel());
			} else if (tie == CriterionTie.RIGHT_PARENTHESIS && levels.size() > 1) {
				FieldLevel inner = levels.pop();
				int sets = inner.sets.size();
				inner.endSet();
				String result = intersectedFields(inner);
				if (result != null) {
					return result;
				}
				FieldLevel outer = levels.peek();
				outer.other |= inner.sets.size() == sets;
				Iterator<HashSet<Long>> setIt = inner.sets.iterator();
				while (setIt.hasNext()) {
					outer.fields.addAll(setIt.next());
				}
			} else if (tie == CriterionTie.INTERSECT || tie == CriterionTie.UNION || tie == CriterionTie.EXCEPT) {
				levels.peek().endSet();
				levels.peek().intersect |= tie == CriterionTie.INTERSECT;
				levels.peek().except = tie == CriterionTie.EXCEPT;
			}
			if (criterion.getPropertyId() != null) {
				if (fieldProperties.contains(criterion.getPropertyId())) {
					if (criterion.getLongValue() == null) {
						levels.peek().other = true;
					} else {
						levels.peek().fields.add(criterion.getLongValue());
					}
				} else if (!valueProperties.contains(criterion.getPropertyId())) {
					levels.peek().other = true;
				}
			}
		}
		levels.peek().endSet();
		return intersectedFields(levels.peek());
	}

	// the checkbox or selection field named like a term of the facet. A duration and an onset age can both be required, unlike the yes of two trials
	private static InputFieldOutVO choiceField(Facet facet, Long fieldId) {
		InputFieldOutVO field = facet.namedFields.get(fieldId);
		Iterator<FacetBranch> it = facet.branches.iterator();
		while (it.hasNext() && field == null) {
			FacetBranch branch = it.next();
			if (branch.checked && Long.valueOf(branch.field.getId()).equals(fieldId)) {
				field = branch.field;
			}
		}
		String type = fieldType(field);
		return type.startsWith("SELECT_") || InputFieldType.CHECKBOX.name().equals(type) ? field : null;
	}

	private String intersectedFields(FieldLevel level) {
		if (!level.intersect) {
			return null;
		}
		Iterator<Facet> facetIt = facets.iterator();
		while (facetIt.hasNext()) {
			Facet facet = facetIt.next();
			LinkedHashSet<String> names = new LinkedHashSet<String>();
			Iterator<HashSet<Long>> it = level.sets.iterator();
			while (it.hasNext()) {
				HashSet<Long> fields = it.next();
				InputFieldOutVO field = fields.size() == 1 ? choiceField(facet, fields.iterator().next()) : null;
				if (field != null) {
					names.add(field.getName());
				}
			}
			if (names.size() > 1) {
				return "the query requires an answer in each of the fields " + String.join(", ", names) + ". They store " + facet.name
						+ " in different places, so they are alternatives: ( {" + facet.label + "} ∪ field ∧ value ∪ field ∧ value ).";
			}
		}
		return null;
	}

	private boolean isRestriction(CriterionInVO criterion, CriterionRestriction restriction) {
		Iterator<CriterionPropertyVO> it = properties.iterator();
		while (it.hasNext()) {
			CriterionPropertyVO property = it.next();
			if (property.getId() != criterion.getPropertyId().longValue() || property.getValidRestrictions() == null) {
				continue;
			}
			Iterator<CriterionRestrictionVO> restrictionIt = property.getValidRestrictions().iterator();
			while (restrictionIt.hasNext()) {
				CriterionRestrictionVO restrictionVO = restrictionIt.next();
				if (restrictionVO != null && restrictionVO.getId() == criterion.getRestrictionId().longValue()) {
					return restriction.equals(restrictionVO.getRestriction());
				}
			}
		}
		return false;
	}

	private static boolean isNumber(InputFieldOutVO field) {
		if (field.getFieldType() == null || field.getFieldType().getType() == null) {
			return false;
		}
		switch (field.getFieldType().getType()) {
			case INTEGER:
			case FLOAT:
				return true;
			default:
				return false;
		}
	}

	/**
	 * The number fields of a search of which the query compares others. A search without any field in the query was not used for it.
	 */
	private String missingNumberBranches(Collection<CriterionInVO> criterions) {
		LinkedHashSet<String> lines = new LinkedHashSet<String>();
		Iterator<ArrayList<NumberBranch>> searchIt = numberBranches.values().iterator();
		while (searchIt.hasNext()) {
			ArrayList<String> unbound = new ArrayList<String>();
			boolean used = false;
			Iterator<NumberBranch> it = searchIt.next().iterator();
			while (it.hasNext()) {
				NumberBranch branch = it.next();
				if (bindsField(criterions, branch.fieldProperty, branch.field)) {
					used = true;
				} else {
					unbound.add("  " + branch.fieldProperty.getName() + " = " + branch.field.getName());
				}
			}
			if (used) {
				lines.addAll(unbound);
			}
		}
		StringBuilder missing = new StringBuilder();
		Iterator<String> lineIt = lines.iterator();
		while (lineIt.hasNext()) {
			appendLine(missing, lineIt.next());
		}
		return missing.toString();
	}

	/**
	 * Names the facets of the query that were collected by the name of a measure the query also compares as a number. Their branches match
	 * every text or option that mentions the measure, whatever its value.
	 */
	private String measureFacets(String text, Collection<CriterionInVO> criterions) {
		StringBuilder result = new StringBuilder();
		HashSet<String> listed = new HashSet<String>();
		Matcher matcher = FACET_PLACEHOLDER.matcher(text == null ? "" : text);
		while (matcher.find()) {
			Facet facet = findFacet(matcher.group(1));
			if (facet == null || !listed.add(facet.label)) {
				continue;
			}
			String measure = comparedMeasure(facet, criterions);
			if (measure != null) {
				result.append("\nthe branches of ").append(facet.label).append(" match every text or option that mentions ").append(measure)
						.append(", whatever the value. The number fields compare the value: leave {").append(facet.label)
						.append("} out and say so in the Note, unless the request also asks for it as a condition of its own.");
			}
		}
		return result.toString();
	}

	/**
	 * The search text of the number fields in the query that is also a spelling of the facet, or null.
	 */
	private String comparedMeasure(Facet facet, Collection<CriterionInVO> criterions) {
		Iterator<Map.Entry<String, ArrayList<NumberBranch>>> it = numberBranches.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, ArrayList<NumberBranch>> search = it.next();
			if (facet.searched.contains(search.getKey()) && bindsAny(criterions, search.getValue())) {
				return search.getKey();
			}
		}
		return null;
	}

	private static boolean bindsAny(Collection<CriterionInVO> criterions, Collection<NumberBranch> branches) {
		Iterator<NumberBranch> it = branches.iterator();
		while (it.hasNext()) {
			NumberBranch branch = it.next();
			if (bindsField(criterions, branch.fieldProperty, branch.field)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * The sets of one parenthesis level: whether one has nothing but diagnosis codes, and another an input field.
	 */
	private static final class SetLevel {

		private boolean diagnosis;
		private boolean field;
		private boolean other;
		private boolean diagnosisSet;
		private boolean fieldSet;
		private boolean otherSet;
		private boolean intersect;
		private boolean union;

		private void endSet() {
			diagnosisSet |= diagnosis && !field && !other;
			fieldSet |= field;
			otherSet |= other;
			diagnosis = false;
			field = false;
			other = false;
		}

		private boolean isSeparateDiagnosis() {
			endSet();
			return intersect && !union && diagnosisSet && fieldSet;
		}
	}

	/**
	 * Whether a set of only diagnosis codes is intersected with a set of input fields. Models write {F1} ∩ diagnosis code for one condition.
	 */
	private boolean hasSeparateDiagnosisCode(Collection<CriterionInVO> criterions, Map<Long, CriterionTieVO> ties) {
		if (criterions == null || facets.isEmpty()) {
			return false;
		}
		HashSet<Long> diagnosisProperties = new HashSet<Long>();
		Iterator<CriterionPropertyVO> propertyIt = properties.iterator();
		while (propertyIt.hasNext()) {
			CriterionPropertyVO property = propertyIt.next();
			if (property.getProperty() != null && property.getProperty().startsWith(DIAGNOSIS_CODE_PREFIX)) {
				diagnosisProperties.add(property.getId());
			}
		}
		HashSet<Long> fieldProperties = new HashSet<Long>();
		FieldCollection[] collections = FieldCollection.values();
		for (int i = 0; i < collections.length; i++) {
			CriterionPropertyVO fieldProperty = findProperty(collections[i].fieldProperty);
			if (fieldProperty != null) {
				fieldProperties.add(fieldProperty.getId());
			}
		}
		ArrayDeque<SetLevel> levels = new ArrayDeque<SetLevel>();
		levels.push(new SetLevel());
		Iterator<CriterionInVO> it = criterions.iterator();
		while (it.hasNext()) {
			CriterionInVO criterion = it.next();
			CriterionTieVO tieVO = ties.get(criterion.getTieId());
			CriterionTie tie = tieVO == null ? null : tieVO.getTie();
			if (tie == CriterionTie.LEFT_PARENTHESIS) {
				levels.push(new SetLevel());
			} else if (tie == CriterionTie.RIGHT_PARENTHESIS && levels.size() > 1) {
				SetLevel inner = levels.pop();
				if (inner.isSeparateDiagnosis()) {
					return true;
				}
				SetLevel outer = levels.peek();
				outer.diagnosis |= inner.diagnosisSet;
				outer.field |= inner.fieldSet;
				outer.other |= inner.otherSet;
			} else if (tie == CriterionTie.INTERSECT || tie == CriterionTie.UNION || tie == CriterionTie.EXCEPT) {
				levels.peek().endSet();
				levels.peek().intersect |= tie == CriterionTie.INTERSECT;
				levels.peek().union |= tie == CriterionTie.UNION;
			}
			if (criterion.getPropertyId() != null) {
				SetLevel level = levels.peek();
				if (diagnosisProperties.contains(criterion.getPropertyId())) {
					level.diagnosis = true;
				} else if (fieldProperties.contains(criterion.getPropertyId())) {
					level.field = true;
				} else {
					level.other = true;
				}
			}
		}
		return levels.peek().isSeparateDiagnosis();
	}

	// the collected branches the query does not bind, by field property and field
	private String missingBranches(String text, Collection<CriterionInVO> criterions) {
		HashSet<String> placed = new HashSet<String>();
		Matcher matcher = FACET_PLACEHOLDER.matcher(text == null ? "" : text);
		while (matcher.find()) {
			placed.add(matcher.group(1).toUpperCase(Locale.ROOT));
		}
		StringBuilder missing = new StringBuilder();
		Iterator<Facet> facetIt = facets.iterator();
		while (facetIt.hasNext()) {
			Facet facet = facetIt.next();
			if (comparedMeasure(facet, criterions) != null && !placed.contains(facet.label.toUpperCase(Locale.ROOT))) {
				// its branches only mention the measure, and the query does without them
				continue;
			}
			Iterator<FacetBranch> it = facet.branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				if (branch.text != null && !facet.excluded.contains(branch.label) && !bindsBranch(criterions, branch)) {
					appendLine(missing, "  " + facet.label + " " + branch.label + " " + branchName(branch));
				}
			}
		}
		return missing.toString();
	}

	private static boolean bindsField(Collection<CriterionInVO> criterions, CriterionPropertyVO fieldProperty, InputFieldOutVO field) {
		if (criterions == null || fieldProperty == null) {
			return false;
		}
		Iterator<CriterionInVO> it = criterions.iterator();
		while (it.hasNext()) {
			CriterionInVO criterion = it.next();
			if (criterion.getPropertyId() != null && fieldProperty.getId() == criterion.getPropertyId().longValue() && Long.valueOf(field.getId()).equals(criterion.getLongValue())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Replaces each {F1} or {F1 -B2 -B5} in the text by the group of that collected facet, without the named branches.
	 * In JSON, a placeholder is a string element of the array.
	 */
	public String expandFacets(String text) {
		// the exclusions of an earlier query
		Iterator<Facet> facetIt = facets.iterator();
		while (facetIt.hasNext()) {
			facetIt.next().excluded.clear();
		}
		if (text == null || facets.isEmpty() || text.indexOf('{') < 0) {
			return text;
		}
		if (json) {
			return expandJsonFacets(text);
		}
		Matcher matcher = FACET_PLACEHOLDER.matcher(text);
		StringBuffer expanded = new StringBuffer();
		while (matcher.find()) {
			Facet facet = findFacet(matcher.group(1));
			String group = facet == null ? null : groupText(facet, matcher.group(2));
			matcher.appendReplacement(expanded, Matcher.quoteReplacement(group != null ? group : matcher.group()));
		}
		matcher.appendTail(expanded);
		return expanded.toString();
	}

	private Facet findFacet(String label) {
		Iterator<Facet> it = facets.iterator();
		while (it.hasNext()) {
			Facet facet = it.next();
			if (facet.label.equalsIgnoreCase(label)) {
				return facet;
			}
		}
		return null;
	}

	private static boolean hasTextAfterArray(String text) {
		try {
			JsonReader reader = new JsonReader(new StringReader(text == null ? "" : text));
			reader.setLenient(true);
			JsonElement root = JsonParser.parseReader(reader);
			return root != null && root.isJsonArray() && reader.peek() != JsonToken.END_DOCUMENT;
		} catch (IOException | JsonParseException e) {
			// the parser reports what is wrong
			return false;
		}
	}

	/**
	 * Puts the criteria of each group in place of its placeholder element. The positions are dropped, so the parser takes the array order,
	 * as the groups bring their own numbering. Returns the text unchanged if it is no JSON array or holds no placeholder.
	 */
	private String expandJsonFacets(String text) {
		try {
			JsonReader reader = new JsonReader(new StringReader(text));
			// the editor's leading comment lines
			reader.setLenient(true);
			JsonElement root = JsonParser.parseReader(reader);
			// text after the array, such as a Note: line, is left to the parser to report
			if (root == null || !root.isJsonArray() || reader.peek() != JsonToken.END_DOCUMENT) {
				return text;
			}
			JsonArray expanded = new JsonArray();
			boolean placeholders = false;
			Iterator<JsonElement> it = root.getAsJsonArray().iterator();
			while (it.hasNext()) {
				JsonElement element = it.next();
				Matcher matcher = element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()
						? FACET_PLACEHOLDER.matcher(element.getAsString().trim())
						: null;
				Facet facet = matcher != null && matcher.matches() ? findFacet(matcher.group(1)) : null;
				String group = facet == null ? null : groupText(facet, matcher.group(2));
				String groupJson = group == null ? null
						: formatCriterions(WebUtil.getServiceLocator().getSearchService().parseCriterionText(auth, module, group, false, null), true);
				if (CommonUtil.isEmptyString(groupJson)) {
					expanded.add(element);
				} else {
					expanded.addAll(JsonParser.parseString(groupJson).getAsJsonArray());
					placeholders = true;
				}
			}
			if (!placeholders) {
				return text;
			}
			return printWithoutPositions(expanded);
		} catch (Exception e) {
			// not JSON the expansion understands: the parser reports what is wrong
			return text;
		}
	}

	// the parser takes the array order then
	private static String printWithoutPositions(JsonArray criterions) {
		Iterator<JsonElement> it = criterions.iterator();
		while (it.hasNext()) {
			JsonElement element = it.next();
			if (element != null && element.isJsonObject()) {
				element.getAsJsonObject().remove("position");
			}
		}
		return new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(criterions);
	}

	// the group without the branches and options named like -B2 -B5a, null if none is left
	private String groupText(Facet facet, String exclusions) {
		facet.excluded.clear();
		Matcher matcher = BRANCH_EXCLUSION.matcher(exclusions == null ? "" : exclusions);
		while (matcher.find()) {
			facet.excluded.add(matcher.group(1).toUpperCase(Locale.ROOT));
		}
		StringBuilder group = new StringBuilder();
		Iterator<FacetBranch> it = facet.branches.iterator();
		while (it.hasNext()) {
			FacetBranch branch = it.next();
			if (branch.text != null && !facet.excluded.contains(branch.label)) {
				String text = countExcludedOptions(facet, branch) > 0 ? branchText(branch, facet.excluded) : branch.text;
				if (text == null) {
					// without its options, the whole branch is left out
					facet.excluded.add(branch.label);
				} else {
					group.append(group.length() == 0 ? "(\n" : "\n∪\n").append(text);
				}
			}
		}
		return group.length() == 0 ? null : group.append("\n)").toString();
	}

	@Tool(name = PARSE_QUERY, value = "Parse a query. Returns ok and the number of criteria, or the parse error to fix. "
			+ "After ok, it lists the branches of collected facets that the query does not contain.")
	public String parseQuery(@P(name = "text", value = "the complete query text") String text) {
		try {
			if (json && hasTextAfterArray(text)) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + "there is text after the JSON array: pass only the array, without Title, Description and Note");
			}
			String expanded = expandFacets(text == null ? "" : text);
			String unknownExclusions = unknownExclusions(text);
			if (unknownExclusions != null) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + unknownExclusions);
			}
			Collection<CriterionInVO> criterions = WebUtil.getServiceLocator().getSearchService().parseCriterionText(auth, module, expanded, true, null);
			if (maxCriterions != null && criterions != null && criterions.size() > maxCriterions.intValue()) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + tooManyTerms(text, criterions.size()));
			}
			String mixedTies = mixedTies(criterions, getTies());
			if (mixedTies != null) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + mixedTies);
			}
			String contradiction = requiredAndExcluded(text);
			if (contradiction != null) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + contradiction);
			}
			String intersectedFields = objectOnce(intersectedFields(criterions, getTies()));
			if (intersectedFields != null) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + intersectedFields);
			}
			String quotedValues = objectOnce(quotedValues(criterions));
			if (quotedValues != null) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + quotedValues);
			}
			String separateCodes = hasSeparateDiagnosisCode(criterions, getTies()) ? objectOnce(separateDiagnosisCodes(criterions)) : null;
			if (separateCodes != null) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + separateCodes);
			}
			String repeatedCodes = repeatedDiagnosisCodes(text, criterions);
			if (repeatedCodes != null) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + repeatedCodes);
			}
			// the expanded text, as a placeholder of a single branch is a parenthesis the criteria can be tied to
			String tiedToOneAlternative = objectOnce(tiedToOneAlternative(expanded));
			if (tiedToOneAlternative != null) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + tiedToOneAlternative);
			}
			String alternativeMeasures = objectOnce(alternativeMeasures(text));
			if (alternativeMeasures != null) {
				return reportError(PARSE_QUERY, ERROR_PREFIX + alternativeMeasures);
			}
			lastValidText = expanded;
			lastValidCriterions = criterions;
			int size = criterions == null ? 0 : criterions.size();
			String result = "ok: " + size + " criteria";
			String missing = missingBranches(text, criterions);
			String missingNumbers = missingNumberBranches(criterions);
			if (missing.length() > 0) {
				result += "\nthese collected branches are not in the query: add them, or name each in the Note with why it does not mean the requested answer:\n" + missing;
			}
			if (missingNumbers.length() > 0) {
				result += "\nthe query compares some number fields of a searchInputFields result, but not these: add them to the same group, or name each in the Note with why"
						+ " it does not store the requested measure:\n" + missingNumbers;
			}
			if (hasSeparateDiagnosisCode(criterions, getTies())) {
				result += "\na diagnosis code is a set of its own in an ∩ with collected fields, so a record needs both. If the code means the same condition as a facet,"
						+ " it is one more alternative: ( {F1} ∪ diagnosis code ). Keep the ∩ only if it is another condition.";
			}
			result += measureFacets(text, criterions);
			result += wildcardHint(criterions);
			result += severalOptions(text);
			result += keptOptions(text);
			result += oppositeOptions(text);
			result += onlyAlternatives(text, criterions, getTies());
			result += structure(text);
			if (result.indexOf('\n') >= 0) {
				// the hints ask for changes, which models tend to make only in the answer
				result += "\nIf you change the query, check it with parseQuery again: the search takes the last query parseQuery accepted, not the query of your answer.";
			}
			missing += missingNumbers;
			if (missing.length() > 0) {
				report("search_query_text_step_parse_query_missing", count(size), count(missing.trim().split("\n").length));
			} else {
				report("search_query_text_step_parse_query_ok", count(size));
			}
			return result;
		} catch (AuthenticationException | AuthorisationException | ServiceException | IllegalArgumentException e) {
			return reportError(PARSE_QUERY, errorText(e) + titleHint(e.getMessage()) + sharedLineHint(text));
		}
	}

	@Tool(name = CHECK_SETS, value = "Count the records of a query the way the Intermediate Sets tab does: each result set (A, B, ...) and each ∪, ∩ or ∖ step "
			+ "in evaluation order, with warnings for empty sets, an empty ∩, a ∪ branch that adds nothing or a ∖ that removes nothing. "
			+ "Counting is costly: call it only when the request depends on the counts, such as using another criterion when a set is empty.")
	public String checkSets(@P(name = "text", value = "the complete query text") String text) {
		try {
			String expanded = expandFacets(text == null ? "" : text);
			Collection<CriterionInVO> criterions = WebUtil.getServiceLocator().getSearchService().parseCriterionText(auth, module, expanded, true, maxCriterions);
			// the parsed criterions come in query order but without positions, which the set analysis sorts by
			if (criterions != null) {
				long position = CommonUtil.LIST_INITIAL_POSITION;
				Iterator<CriterionInVO> positionIt = criterions.iterator();
				while (positionIt.hasNext()) {
					positionIt.next().setPosition(position++);
				}
			}
			IntermediateSetSummaryVO summary = WebUtil.getServiceLocator().getSearchService().getIntermediateSets(auth, module,
					new LinkedHashSet<CriterionInVO>(criterions == null ? new ArrayList<CriterionInVO>() : criterions), null);
			IntermediateSetSteps steps = new IntermediateSetSteps(summary, getTies());
			StringBuilder result = new StringBuilder();
			appendLine(result, "ok: " + (criterions == null ? 0 : criterions.size()) + " criteria, " + steps.getSteps().size() + " set steps, result " + steps.getCount()
					+ " records");
			report("search_query_text_step_check_sets", count(steps.getSets().size()), String.valueOf(steps.getCount()));
			appendLine(result, "sets:");
			int lines = 0;
			Iterator<IntermediateSetSteps.ResultSet> setIt = steps.getSets().iterator();
			while (setIt.hasNext() && lines < MAX_SET_LINES) {
				IntermediateSetSteps.ResultSet set = setIt.next();
				StringBuilder line = new StringBuilder("  ").append(set.getLabel()).append(": ").append(set.getCount());
				String branches = facetBranches(set.getCriterions());
				if (branches.length() > 0) {
					line.append(" (").append(branches).append(')');
				}
				line.append(' ').append(abbreviateExpression(set.getCriteriaText()));
				appendLine(result, line.toString());
				lines++;
			}
			if (steps.getSets().size() > lines) {
				appendLine(result, "  ... " + (steps.getSets().size() - lines) + " more");
			}
			if (!steps.getSteps().isEmpty()) {
				appendLine(result, "steps:");
				lines = 0;
				Iterator<IntermediateSetSteps.Step> stepIt = steps.getSteps().iterator();
				while (stepIt.hasNext() && lines < MAX_STEP_LINES) {
					appendLine(result, "  " + stepText(stepIt.next()));
					lines++;
				}
				if (steps.getSteps().size() > lines) {
					appendLine(result, "  ... " + (steps.getSteps().size() - lines) + " more");
				}
			}
			return result.toString();
		} catch (AuthenticationException | AuthorisationException | ServiceException | IllegalArgumentException e) {
			return reportError(CHECK_SETS, errorText(e));
		}
	}

	private HashMap<Long, CriterionTieVO> getTies() throws AuthenticationException, AuthorisationException, ServiceException {
		if (ties == null) {
			HashMap<Long, CriterionTieVO> map = new HashMap<Long, CriterionTieVO>();
			Collection<CriterionTieVO> tieVOs = WebUtil.getServiceLocator().getSelectionSetService().getAllCriterionTies(auth);
			if (tieVOs != null) {
				Iterator<CriterionTieVO> it = tieVOs.iterator();
				while (it.hasNext()) {
					CriterionTieVO tieVO = it.next();
					map.put(tieVO.getId(), tieVO);
				}
			}
			ties = map;
		}
		return ties;
	}

	// such as 3. step 2 ∖ D: 41 ∖ 0 = 41, warning: D removes nothing
	private static String stepText(IntermediateSetSteps.Step step) {
		String tie = step.getTieName();
		StringBuilder line = new StringBuilder();
		line.append(step.getNumber()).append(". ").append(step.getShortExpression(STEP_REFERENCE)).append(": ").append(step.getACount()).append(' ').append(tie).append(' ')
				.append(step.getBCount()).append(" = ").append(step.getCount());
		if (step.getTie() != null) {
			switch (step.getTie()) {
				case UNION:
					line.append(" (only ").append(IntermediateSetSteps.operandName(step.getA(), STEP_REFERENCE)).append(' ').append(step.getACount() - step.getIntersectionCount())
							.append(", both ").append(step.getIntersectionCount()).append(", only ").append(IntermediateSetSteps.operandName(step.getB(), STEP_REFERENCE)).append(' ')
							.append(step.getBCount() - step.getIntersectionCount()).append(')');
					break;
				case EXCEPT:
					line.append(" (removed ").append(step.getIntersectionCount()).append(')');
					break;
				default:
					break;
			}
		}
		Iterator<IntermediateSetSteps.StepWarning> it = step.getWarnings().iterator();
		while (it.hasNext()) {
			line.append(", warning: ").append(warningText(it.next()));
		}
		return line.toString();
	}

	private static String warningText(IntermediateSetSteps.StepWarning warning) {
		String operand = IntermediateSetSteps.operandName(warning.getOperand(), STEP_REFERENCE);
		switch (warning.getWarning()) {
			case EMPTY_OPERAND:
				return operand + " is empty";
			case EMPTY_RESULT:
				return "the result is empty";
			case ADDS_NOTHING:
				return operand + " adds nothing";
			case REMOVES_NOTHING:
				return operand + " removes nothing";
			case REMOVES_ALL:
				return operand + " removes everything";
			default:
				return warning.getWarning().name();
		}
	}

	// the collected facet branches a result set holds, such as F1 B2, F1 B3: all criteria of the branch, not only its field,
	// so two facets comparing different options of the same field are told apart
	private String facetBranches(Collection<CriterionInstantVO> criterions) {
		StringBuilder result = new StringBuilder();
		Iterator<Facet> facetIt = facets.iterator();
		while (facetIt.hasNext()) {
			Facet facet = facetIt.next();
			Iterator<FacetBranch> it = facet.branches.iterator();
			while (it.hasNext()) {
				FacetBranch branch = it.next();
				if (branch.text != null && containsCriterions(criterions, branch.criterions)) {
					if (result.length() > 0) {
						result.append(", ");
					}
					result.append(facet.label).append(' ').append(branch.label);
				}
			}
		}
		return result.toString();
	}

	// whether the result set has a criterion like each property criterion of the branch; ties and parentheses do not count
	private static boolean containsCriterions(Collection<CriterionInstantVO> criterions, Collection<CriterionInVO> branchCriterions) {
		if (criterions == null || branchCriterions == null) {
			return false;
		}
		boolean any = false;
		Iterator<CriterionInVO> branchIt = branchCriterions.iterator();
		while (branchIt.hasNext()) {
			CriterionInVO branchCriterion = branchIt.next();
			if (branchCriterion.getPropertyId() == null) {
				continue;
			}
			any = true;
			boolean found = false;
			Iterator<CriterionInstantVO> it = criterions.iterator();
			while (it.hasNext() && !found) {
				found = sameCriterion(it.next(), branchCriterion);
			}
			if (!found) {
				return false;
			}
		}
		return any;
	}

	private static boolean sameCriterion(CriterionInstantVO criterion, CriterionInVO branchCriterion) {
		return Objects.equals(criterion.getPropertyId(), branchCriterion.getPropertyId())
				&& Objects.equals(criterion.getRestrictionId(), branchCriterion.getRestrictionId())
				&& Objects.equals(criterion.getStringValue(), branchCriterion.getStringValue())
				&& Objects.equals(criterion.getLongValue(), branchCriterion.getLongValue())
				&& Objects.equals(criterion.getFloatValue(), branchCriterion.getFloatValue())
				&& criterion.isBooleanValue() == branchCriterion.isBooleanValue()
				&& Objects.equals(criterion.getDateValue(), branchCriterion.getDateValue())
				&& Objects.equals(criterion.getTimestampValue(), branchCriterion.getTimestampValue())
				&& Objects.equals(criterion.getTimeValue(), branchCriterion.getTimeValue());
	}

	private static String abbreviateExpression(String expression) {
		if (expression == null) {
			return "";
		}
		String line = expression.replaceAll("\\s+", " ").trim();
		return line.length() > MAX_SET_EXPRESSION_LENGTH ? line.substring(0, MAX_SET_EXPRESSION_LENGTH) + " ..." : line;
	}

	private static void appendLine(StringBuilder result, String line) {
		if (result.length() > 0) {
			result.append('\n');
		}
		result.append(line);
	}

	private static void appendSelectionValues(StringBuilder result, InputFieldOutVO field) {
		Collection<InputFieldSelectionSetValueOutVO> values = field.getSelectionSetValues();
		// autocomplete items are only suggestions, its answers are text to look up with the values tool
		if (values == null || values.isEmpty() || InputFieldType.AUTOCOMPLETE.name().equals(fieldType(field))) {
			return;
		}
		StringBuilder options = new StringBuilder();
		int count = 0;
		Iterator<InputFieldSelectionSetValueOutVO> it = values.iterator();
		while (it.hasNext() && count < MAX_SELECTION_VALUES) {
			InputFieldSelectionSetValueOutVO value = it.next();
			if (options.length() > 0) {
				options.append(", ");
			}
			options.append(optionText(value));
			count++;
		}
		if (it.hasNext()) {
			options.append(", ...");
		}
		appendLine(result, "  options: " + options);
	}

	// the value a selection value criterion compares, quoted as values can hold parentheses themselves,
	// with the option text when it says more, e.g. "1" (Diabetes Typ I) or "Ypsomed (Omnipod)"
	private static String optionText(InputFieldSelectionSetValueOutVO value) {
		String quoted = "\"" + (value.getValue() == null ? "" : value.getValue()) + "\"";
		String name = value.getName();
		if (CommonUtil.isEmptyString(name) || name.trim().equalsIgnoreCase(value.getValue() == null ? "" : value.getValue().trim())) {
			return quoted;
		}
		return quoted + " (" + name.trim() + ")";
	}

	private static String fieldName(InputFieldOutVO field) {
		return field == null ? "" : field.getName();
	}

	private static String fieldType(InputFieldOutVO field) {
		return field == null || field.getFieldType() == null || field.getFieldType().getType() == null ? "" : field.getFieldType().getType().name();
	}
}
