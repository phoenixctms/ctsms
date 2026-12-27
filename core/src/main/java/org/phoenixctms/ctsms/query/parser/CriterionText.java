package org.phoenixctms.ctsms.query.parser;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.phoenixctms.ctsms.compare.VOPositionComparator;
import org.phoenixctms.ctsms.domain.CriterionProperty;
import org.phoenixctms.ctsms.domain.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.CriterionValueType;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.OmittedFields;
import org.phoenixctms.ctsms.util.ProtectedMessageArgument;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;

/**
 * Reads and writes the criterion text formats. Expression output is produced by
 * {@link CriterionParser}; this class reads that text back and converts JSON.
 */
final class CriterionText {

	private static final Gson JSON = new GsonBuilder().serializeNulls().setPrettyPrinting().disableHtmlEscaping().create();
	private static final String JSON_DATE_PATTERN = "yyyy-MM-dd";
	private static final String JSON_TIME_PATTERN = "HH:mm:ss";
	private static final String JSON_TIMESTAMP_PATTERN = "yyyy-MM-dd HH:mm:ss";
	private static final String JSON_TIMESTAMP_T_PATTERN = "yyyy-MM-dd'T'HH:mm:ss";
	private static final String JSON_TIME_SHORT_PATTERN = "HH:mm";

	private static final class TermResult {

		private final CriterionInVO criterion;
		private final int next;

		private TermResult(CriterionInVO criterion, int next) {
			this.criterion = criterion;
			this.next = next;
		}
	}

	private static final class NamedId {

		private final String name;
		private final Long id;
		// the name keys of the criterion properties a name stands for, if it stands for more than one (no id then)
		private final List<String> ambiguousKeys;

		private NamedId(String name, Long id) {
			this(name, id, null);
		}

		private NamedId(String name, Long id, List<String> ambiguousKeys) {
			this.name = name;
			this.id = id;
			this.ambiguousKeys = ambiguousKeys;
		}
	}

	private static final class Catalog {

		private final CriterionParser parser;
		private final HashMap<Long, CriterionProperty> properties;
		private final HashMap<Long, CriterionTie> ties;
		private final HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictions;
		private final HashMap<CriterionTie, Long> tieIds;
		private final List<NamedId> propertyNames;
		private final List<NamedId> tieNames;
		private final List<NamedId> restrictionNames;
		private final List<NamedId> propertyKeys;
		private final List<NamedId> tieKeys;
		private final List<NamedId> restrictionKeys;
		private final String userDateFormat;
		private final String userDecimalSeparator;
		private final Integer maxCriterions;
		private final DBModule module;

		private Catalog(CriterionParser parser, DBModule module, Integer maxCriterions) {
			this.parser = parser;
			this.module = module;
			this.properties = parser.getPropertyMap(module);
			this.ties = parser.getTieMap();
			this.restrictions = parser.getRestrictionMap();
			this.userDateFormat = CoreUtil.getUserContext().getDateFormat();
			this.userDecimalSeparator = CoreUtil.getUserContext().getDecimalSeparator();
			this.maxCriterions = maxCriterions;
			this.tieIds = new HashMap<CriterionTie, Long>();
			this.propertyNames = new ArrayList<NamedId>();
			this.tieNames = new ArrayList<NamedId>();
			this.restrictionNames = new ArrayList<NamedId>();
			this.propertyKeys = new ArrayList<NamedId>();
			this.tieKeys = new ArrayList<NamedId>();
			this.restrictionKeys = new ArrayList<NamedId>();
			HashMap<CriterionTie, String> tieNamesByEnum = parser.getTieNameMap();
			if (ties != null) {
				Iterator<Map.Entry<Long, CriterionTie>> tieIt = ties.entrySet().iterator();
				while (tieIt.hasNext()) {
					Map.Entry<Long, CriterionTie> entry = tieIt.next();
					if (entry.getKey() == null || entry.getValue() == null) {
						continue;
					}
					tieIds.put(entry.getValue(), entry.getKey());
					// JSON names a tie by its key such as AND. An expression only by its symbol such as ∧,
					// because words such as and, or, except are common in values like course names
					addName(tieKeys, entry.getValue().name(), entry.getKey());
					addName(tieNames, tieNamesByEnum.get(entry.getValue()), entry.getKey());
				}
			}
			if (properties != null) {
				addPropertyNames(properties, propertyKeys, propertyNames);
			}
			HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String> restrictionNamesByEnum = parser.getRestrictionNameMap();
			if (restrictions != null) {
				Iterator<Map.Entry<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction>> restrictionIt = restrictions.entrySet().iterator();
				while (restrictionIt.hasNext()) {
					Map.Entry<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> entry = restrictionIt.next();
					if (entry.getKey() == null || entry.getValue() == null) {
						continue;
					}
					addName(restrictionKeys, entry.getValue().name(), entry.getKey());
					addName(restrictionNames, entry.getValue().name(), entry.getKey());
					addName(restrictionNames, restrictionNamesByEnum.get(entry.getValue()), entry.getKey());
				}
			}
			sortByLength(propertyNames);
			sortByLength(tieNames);
			sortByLength(restrictionNames);
		}

		private Catalog(HashMap<Long, CriterionTie> ties, List<NamedId> tieNames) {
			this.parser = null;
			this.properties = null;
			this.ties = ties;
			this.restrictions = null;
			this.tieIds = null;
			this.propertyNames = null;
			this.tieNames = tieNames;
			this.restrictionNames = null;
			this.propertyKeys = null;
			this.tieKeys = null;
			this.restrictionKeys = null;
			this.userDateFormat = null;
			this.userDecimalSeparator = null;
			this.maxCriterions = null;
			this.module = null;
		}
	}

	private CriterionText() {
	}

	static String toJson(CriterionParser parser, ArrayList<CriterionInstantVO> criterions) {
		Catalog catalog = new Catalog(parser, null, null);
		JsonArray array = new JsonArray();
		if (criterions != null) {
			for (int i = 0; i < criterions.size(); i++) {
				CriterionInstantVO criterion = criterions.get(i);
				if (criterion == null) {
					continue;
				}
				CriterionTie tie = tieOf(criterion, catalog.ties);
				CriterionProperty property = propertyOf(criterion, catalog.properties);
				org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction = restrictionOf(criterion, catalog.restrictions);
				if (tie == null && property == null) {
					continue;
				}
				JsonObject object = new JsonObject();
				if (criterion.getPosition() != null) {
					object.addProperty("position", criterion.getPosition());
				}
				if (tie != null) {
					object.addProperty("tie", tie.name());
				}
				if (property != null) {
					object.addProperty("property", property.getNameL10nKey());
					if (restriction != null) {
						object.addProperty("restriction", restriction.name());
					}
					appendJsonValue(object, criterion, property, restriction, catalog);
				}
				array.add(object);
			}
		}
		return JSON.toJson(array);
	}

	static ArrayList<CriterionInVO> parse(CriterionParser parser, DBModule module, String text, Integer maxCriterions) throws ServiceException {
		return parse(parser, module, text, maxCriterions, null);
	}

	/**
	 * @param lines receives the line each criterion of an expression starts on, so errors can point there. Stays empty for JSON.
	 */
	static ArrayList<CriterionInVO> parse(CriterionParser parser, DBModule module, String text, Integer maxCriterions, List<Integer> lines) throws ServiceException {
		Catalog catalog = new Catalog(parser, module, maxCriterions);
		String source = text == null ? "" : text;
		int content = indexOfContent(source, catalog.propertyNames);
		if (content >= source.length()) {
			return new ArrayList<CriterionInVO>();
		}
		char first = source.charAt(content);
		if (first == '{' || first == '[') {
			return parseJson(stripSlashComments(source.substring(content)), catalog);
		}
		LineCounter lineCounter = null;
		if (lines != null) {
			// the skipped comment lines count too
			lineCounter = new LineCounter(source.substring(content), new LineCounter(source, 0, null).lineAt(content) - 1, lines);
		}
		return parseExpression(source.substring(content), catalog, lineCounter);
	}

	/**
	 * Records the line of each criterion added while the expression is read front to back.
	 */
	private static final class LineCounter {

		private final String text;
		private final List<Integer> lines;
		private int scanned;
		private int line;

		private LineCounter(String text, int linesBefore, List<Integer> lines) {
			this.text = text;
			this.lines = lines;
			this.line = linesBefore + 1;
		}

		private int lineAt(int offset) {
			int end = Math.min(offset, text.length());
			while (scanned < end) {
				if (text.charAt(scanned) == '\n') {
					line++;
				}
				scanned++;
			}
			return line;
		}

		private void added(int offset) {
			if (lines != null) {
				lines.add(lineAt(offset));
			}
		}
	}

	private static void addCriterion(ArrayList<CriterionInVO> criterions, CriterionInVO criterion, LineCounter lineCounter, int offset) {
		criterions.add(criterion);
		if (lineCounter != null) {
			lineCounter.added(offset);
		}
	}

	/**
	 * A criterion property is identified by its name key only: several properties can share a path (e.g. a timestamp
	 * and the same timestamp by period). JSON names a property by its key, an expression by its label or key. A path
	 * is accepted too where it is not the key of another property and only one property has it (texts written
	 * before). A name that stands for more than one property is kept, without id, to report it as ambiguous.
	 */
	private static void addPropertyNames(HashMap<Long, CriterionProperty> properties, List<NamedId> keys, List<NamedId> names) {
		ArrayList<CriterionProperty> sorted = new ArrayList<CriterionProperty>();
		Iterator<CriterionProperty> propertyIt = properties.values().iterator();
		while (propertyIt.hasNext()) {
			CriterionProperty property = propertyIt.next();
			if (property != null && property.getId() != null && !CommonUtil.isEmptyString(property.getNameL10nKey())) {
				sorted.add(property);
			}
		}
		Collections.sort(sorted, new Comparator<CriterionProperty>() {

			@Override
			public int compare(CriterionProperty a, CriterionProperty b) {
				return a.getId().compareTo(b.getId());
			}
		});
		HashSet<String> propertyKeys = new HashSet<String>();
		HashMap<String, ArrayList<CriterionProperty>> byPath = new HashMap<String, ArrayList<CriterionProperty>>();
		for (CriterionProperty property : sorted) {
			propertyKeys.add(property.getNameL10nKey().trim().toLowerCase());
			ArrayList<CriterionProperty> pathProperties = byPath.get(property.getProperty());
			if (pathProperties == null) {
				pathProperties = new ArrayList<CriterionProperty>();
				byPath.put(property.getProperty(), pathProperties);
			}
			pathProperties.add(property);
		}
		// lower case name -> properties (matching ignores the case):
		LinkedHashMap<String, LinkedHashMap<Long, CriterionProperty>> labels = new LinkedHashMap<String, LinkedHashMap<Long, CriterionProperty>>();
		LinkedHashMap<String, String> labelNames = new LinkedHashMap<String, String>();
		for (CriterionProperty property : sorted) {
			addName(keys, property.getNameL10nKey(), property.getId());
			addName(names, property.getNameL10nKey(), property.getId());
			String label = L10nUtil.getCriterionPropertyName(Locales.USER, property.getNameL10nKey());
			if (!CommonUtil.isEmptyString(label) && !propertyKeys.contains(label.trim().toLowerCase())) {
				String lower = label.trim().toLowerCase();
				if (!labels.containsKey(lower)) {
					labels.put(lower, new LinkedHashMap<Long, CriterionProperty>());
					labelNames.put(lower, label.trim());
				}
				labels.get(lower).put(property.getId(), property);
			}
		}
		Iterator<Map.Entry<String, LinkedHashMap<Long, CriterionProperty>>> labelIt = labels.entrySet().iterator();
		while (labelIt.hasNext()) {
			Map.Entry<String, LinkedHashMap<Long, CriterionProperty>> label = labelIt.next();
			addPropertyName(names, labelNames.get(label.getKey()), label.getValue().values());
		}
		Iterator<Map.Entry<String, ArrayList<CriterionProperty>>> pathIt = byPath.entrySet().iterator();
		while (pathIt.hasNext()) {
			Map.Entry<String, ArrayList<CriterionProperty>> path = pathIt.next();
			if (!CommonUtil.isEmptyString(path.getKey()) && !propertyKeys.contains(path.getKey().trim().toLowerCase())
					&& !labels.containsKey(path.getKey().trim().toLowerCase())) {
				addPropertyName(keys, path.getKey(), path.getValue());
				addPropertyName(names, path.getKey(), path.getValue());
			}
		}
	}

	private static void addPropertyName(List<NamedId> names, String name, Collection<CriterionProperty> properties) {
		if (properties.size() == 1) {
			addName(names, name, properties.iterator().next().getId());
		} else if (properties.size() > 1) {
			ArrayList<String> ambiguousKeys = new ArrayList<String>(properties.size());
			Iterator<CriterionProperty> it = properties.iterator();
			while (it.hasNext()) {
				ambiguousKeys.add(it.next().getNameL10nKey());
			}
			names.add(new NamedId(name.trim(), null, ambiguousKeys));
		}
	}

	private static void checkAmbiguous(NamedId match) throws ServiceException {
		if (match != null && match.ambiguousKeys != null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_AMBIGUOUS_PROPERTY, match.name, String.join(", ", match.ambiguousKeys));
		}
	}

	private static void addName(List<NamedId> names, String name, Long id) {
		if (id == null || CommonUtil.isEmptyString(name)) {
			return;
		}
		String token = name.trim();
		if (token.length() == 0) {
			return;
		}
		for (int i = 0; i < names.size(); i++) {
			if (names.get(i).name.equals(token) && names.get(i).id.equals(id)) {
				return;
			}
		}
		names.add(new NamedId(token, id));
	}

	private static void appendJsonValue(JsonObject object, CriterionInstantVO criterion, CriterionProperty property,
			org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction, Catalog catalog) {
		if (!hasValue(property, restriction)) {
			return;
		}
		if (appendJsonTemporal(object, criterion, property.getValueType())) {
			return;
		}
		String value = CommonUtil.getCriterionValueAsString(criterion, property.getValueType(), catalog.userDateFormat, catalog.userDecimalSeparator);
		if (CommonUtil.isEmptyString(value)) {
			return;
		}
		switch (property.getValueType()) {
			case BOOLEAN:
			case BOOLEAN_HASH:
				object.addProperty("booleanValue", criterion.getBooleanValue());
				break;
			case LONG:
			case LONG_HASH:
				object.addProperty("longValue", criterion.getLongValue());
				break;
			case FLOAT:
			case FLOAT_HASH:
				object.addProperty("floatValue", criterion.getFloatValue());
				break;
			case STRING:
			case STRING_HASH:
				object.addProperty(valueField(property.getValueType()), value);
				break;
			default:
				break;
		}
	}

	private static boolean isNamedValueProperty(CriterionProperty property) {
		return property != null && (property.getPicker() != null || !CommonUtil.isEmptyString(property.getEntityName()));
	}

	/**
	 * Whether the value is the pattern of a like criterion. The expression writes a line break in it as \n, since a value ends with its line.
	 * The database reads \n in a pattern as a plain n, so nothing else gets lost.
	 */
	static boolean isLikePattern(CriterionProperty property, org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction) {
		return property != null && CriterionValueType.STRING.equals(property.getValueType()) && property.getPicker() == null
				&& CommonUtil.isEmptyString(property.getEntityName()) && CommonUtil.isLikeCriterionRestriction(restriction);
	}

	private static CriterionInVO blankCriterion() {
		CriterionInVO criterion = new CriterionInVO();
		criterion.setBooleanValue(false);
		criterion.setDateValue(null);
		criterion.setTimeValue(null);
		criterion.setFloatValue(null);
		criterion.setLongValue(null);
		criterion.setPosition(null);
		criterion.setPropertyId(null);
		criterion.setRestrictionId(null);
		criterion.setStringValue(null);
		criterion.setTieId(null);
		criterion.setTimestampValue(null);
		return criterion;
	}

	private static void checkSize(ArrayList<CriterionInVO> criterions, Catalog catalog) throws ServiceException {
		if (catalog.maxCriterions == null) {
			return;
		}
		if (criterions.size() >= catalog.maxCriterions.intValue()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_TOO_MANY, Integer.toString(catalog.maxCriterions));
		}
	}

	private static Long findExact(List<NamedId> names, String token) {
		return findExact(names, token, null);
	}

	private static Long findExact(List<NamedId> names, String token, Set<Long> allowedIds) {
		if (CommonUtil.isEmptyString(token)) {
			return null;
		}
		String trimmed = token.trim();
		NamedId any = matchLongest(trimmed, 0, names, null);
		if (any != null && any.ambiguousKeys != null && any.name.length() == trimmed.length()) {
			// reported by resolveRef:
			return null;
		}
		NamedId match = matchLongest(trimmed, 0, names, allowedIds);
		if (match != null && match.name.length() == trimmed.length()) {
			return match.id;
		}
		return null;
	}

	private static NamedId findExactAmbiguous(List<NamedId> names, String token) {
		if (CommonUtil.isEmptyString(token)) {
			return null;
		}
		String trimmed = token.trim();
		NamedId match = matchLongest(trimmed, 0, names, null);
		if (match != null && match.ambiguousKeys != null && match.name.length() == trimmed.length()) {
			return match;
		}
		return null;
	}

	private static boolean hasValue(CriterionProperty property, org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction) {
		return property != null && property.getValueType() != null && !CriterionValueType.NONE.equals(property.getValueType())
				&& !CommonUtil.isUnaryCriterionRestriction(restriction);
	}

	private static boolean isBoundary(String text, int index) {
		if (index >= text.length()) {
			return true;
		}
		char c = text.charAt(index);
		return Character.isWhitespace(c) || c == '<' || c == '(' || c == ')' || c == '>' || c == '=' || c == '!' || c == '#';
	}

	private static boolean isOperatorName(String name) {
		if (name == null || name.length() == 0) {
			return false;
		}
		char last = name.charAt(name.length() - 1);
		return last == '=' || last == '<' || last == '>' || last == '!';
	}

	private static boolean isValueStart(String text, int index) {
		if (index >= text.length()) {
			return true;
		}
		char c = text.charAt(index);
		return Character.isLetterOrDigit(c) || c == '"' || c == '-' || c == '.' || c == '+';
	}

	private static String jsonString(JsonElement element) {
		if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) {
			return null;
		}
		return element.getAsString();
	}

	private static NamedId matchLongest(String text, int offset, List<NamedId> names) {
		return matchLongest(text, offset, names, null);
	}

	private static NamedId matchLongest(String text, int offset, List<NamedId> names, Set<Long> allowedIds) {
		for (int i = 0; i < names.size(); i++) {
			NamedId candidate = names.get(i);
			if (allowedIds != null && !allowedIds.contains(candidate.id)) {
				continue;
			}
			int end = offset + candidate.name.length();
			if (end <= text.length() && text.regionMatches(true, offset, candidate.name, 0, candidate.name.length())
					&& (isBoundary(text, end) || (isOperatorName(candidate.name) && isValueStart(text, end)))) {
				return candidate;
			}
		}
		return null;
	}

	// the names of the operators a property takes, in the user's language, or null if they are not known
	private static String restrictionNames(CriterionProperty property, Catalog catalog) {
		if (property == null || property.getValidRestrictions() == null || property.getValidRestrictions().isEmpty() || catalog.parser == null) {
			return null;
		}
		HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String> names = catalog.parser.getRestrictionNameMap();
		StringBuilder result = new StringBuilder();
		Iterator it = property.getValidRestrictions().iterator();
		while (it.hasNext()) {
			Object item = it.next();
			if (item instanceof CriterionRestriction) {
				org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction = ((CriterionRestriction) item).getRestriction();
				String name = restriction == null ? null : names.get(restriction);
				if (!CommonUtil.isEmptyString(name)) {
					if (result.length() > 0) {
						result.append(", ");
					}
					result.append(name.trim());
				}
			}
		}
		return result.length() > 0 ? result.toString() : null;
	}

	private static Set<Long> validRestrictionIds(CriterionProperty property) {
		if (property == null || property.getValidRestrictions() == null || property.getValidRestrictions().isEmpty()) {
			return null;
		}
		HashSet<Long> ids = new HashSet<Long>();
		Iterator it = property.getValidRestrictions().iterator();
		while (it.hasNext()) {
			Object item = it.next();
			if (item instanceof CriterionRestriction) {
				CriterionRestriction restriction = (CriterionRestriction) item;
				if (restriction.getId() != null) {
					ids.add(restriction.getId());
				}
			}
		}
		return ids.isEmpty() ? null : ids;
	}

	private static ArrayList<CriterionInVO> parseExpression(String text, Catalog catalog, LineCounter lineCounter) throws ServiceException {
		ArrayList<CriterionInVO> criterions = new ArrayList<CriterionInVO>();
		Long pendingTieId = null;
		int i = 0;
		int n = text.length();
		while (i < n) {
			i = skipSeparators(text, i, catalog.propertyNames);
			if (i >= n) {
				break;
			}
			if (text.charAt(i) == '(' || text.charAt(i) == ')') {
				if (pendingTieId != null) {
					checkSize(criterions, catalog);
					CriterionInVO pending = blankCriterion();
					pending.setTieId(pendingTieId);
					addCriterion(criterions, pending, lineCounter, i);
					pendingTieId = null;
				}
				CriterionTie parenthesis = text.charAt(i) == '(' ? CriterionTie.LEFT_PARENTHESIS : CriterionTie.RIGHT_PARENTHESIS;
				Long tieId = catalog.tieIds.get(parenthesis);
				if (tieId == null) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_UNKNOWN_TIE, String.valueOf(text.charAt(i)));
				}
				checkSize(criterions, catalog);
				CriterionInVO criterion = blankCriterion();
				criterion.setTieId(tieId);
				addCriterion(criterions, criterion, lineCounter, i);
				i++;
				continue;
			}
			if (text.charAt(i) == '<') {
				int end = text.indexOf('>', i + 1);
				if (end < 0) {
					throw invalid(text, i);
				}
				TermResult term = parseTerm(text.substring(i + 1, end).trim(), 0, catalog, true);
				if (pendingTieId != null) {
					term.criterion.setTieId(pendingTieId);
					pendingTieId = null;
				}
				checkSize(criterions, catalog);
				addCriterion(criterions, term.criterion, lineCounter, i);
				i = end + 1;
				continue;
			}
			NamedId tie = matchLongest(text, i, catalog.tieNames);
			NamedId property = matchLongest(text, i, catalog.propertyNames);
			if (property != null && (tie == null || property.name.length() > tie.name.length())) {
				TermResult term = parseTerm(text, i, catalog, false);
				if (pendingTieId != null) {
					term.criterion.setTieId(pendingTieId);
					pendingTieId = null;
				}
				checkSize(criterions, catalog);
				addCriterion(criterions, term.criterion, lineCounter, i);
				i = term.next;
				continue;
			}
			if (tie != null) {
				CriterionTie tieEnum = catalog.ties.get(tie.id);
				boolean logical = tieEnum != null && !CommonUtil.isBlankCriterionTie(tieEnum);
				if (logical) {
					if (pendingTieId != null) {
						throw invalid(text, i);
					}
					pendingTieId = tie.id;
					i += tie.name.length();
					continue;
				}
				if (pendingTieId != null) {
					checkSize(criterions, catalog);
					CriterionInVO pending = blankCriterion();
					pending.setTieId(pendingTieId);
					addCriterion(criterions, pending, lineCounter, i);
					pendingTieId = null;
				}
				checkSize(criterions, catalog);
				CriterionInVO criterion = blankCriterion();
				criterion.setTieId(tie.id);
				addCriterion(criterions, criterion, lineCounter, i);
				i += tie.name.length();
				continue;
			}
			throw wrongModuleOrInvalid(text, i, catalog);
		}
		if (pendingTieId != null) {
			throw invalid(text, text.length());
		}
		return criterions;
	}

	private static ArrayList<CriterionInVO> parseJson(String text, Catalog catalog) throws ServiceException {
		JsonElement root;
		try {
			root = new JsonParser().parse(text);
		} catch (JsonSyntaxException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID, e.getMessage());
		}
		JsonArray criterionsArray;
		if (root.isJsonArray()) {
			criterionsArray = root.getAsJsonArray();
		} else if (root.isJsonObject()) {
			JsonObject object = root.getAsJsonObject();
			if (object.has("module") && !object.get("module").isJsonNull() && catalog.module != null) {
				String moduleName = jsonString(object.get("module"));
				if (!CommonUtil.isEmptyString(moduleName) && !catalog.module.name().equals(moduleName)) {
					throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_MODULE_MISMATCH, moduleName, catalog.module.name());
				}
			}
			if (object.has("criterions") && object.get("criterions").isJsonArray()) {
				criterionsArray = object.getAsJsonArray("criterions");
			} else if (looksLikeCriterion(object)) {
				criterionsArray = new JsonArray();
				criterionsArray.add(object);
			} else {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID, "criterions");
			}
		} else {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID, new ProtectedMessageArgument(text));
		}
		ArrayList<CriterionInVO> criterions = new ArrayList<CriterionInVO>();
		for (int i = 0; i < criterionsArray.size(); i++) {
			JsonElement element = criterionsArray.get(i);
			if (element == null || !element.isJsonObject()) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID, String.valueOf(i + 1));
			}
			checkSize(criterions, catalog);
			criterions.add(parseJsonCriterion(element.getAsJsonObject(), catalog));
		}
		boolean positioned = !criterions.isEmpty();
		for (int i = 0; i < criterions.size(); i++) {
			if (criterions.get(i).getPosition() == null) {
				positioned = false;
				break;
			}
		}
		if (positioned) {
			Collections.sort(criterions, new VOPositionComparator(false));
		}
		return criterions;
	}

	private static CriterionInVO parseJsonCriterion(JsonObject object, Catalog catalog) throws ServiceException {
		CriterionInVO criterion = blankCriterion();
		if (object.has("position") && !object.get("position").isJsonNull()) {
			criterion.setPosition(readLong(object.get("position")));
		}
		if (object.has("tieId") || object.has("tie")) {
			JsonElement tieElement = object.has("tie") ? object.get("tie") : object.get("tieId");
			criterion.setTieId(resolveRef(tieElement, catalog.tieKeys, catalog.ties.keySet(), ServiceExceptionCodes.CRITERION_TEXT_UNKNOWN_TIE, "tie", "name"));
		}
		if (object.has("propertyId") || object.has("property")) {
			JsonElement propertyElement = object.has("property") ? object.get("property") : object.get("propertyId");
			criterion.setPropertyId(resolveRef(propertyElement, catalog.propertyKeys, catalog.properties.keySet(), ServiceExceptionCodes.CRITERION_TEXT_UNKNOWN_PROPERTY,
					"property", "name"));
		}
		if (object.has("restrictionId") || object.has("restriction")) {
			JsonElement restrictionElement = object.has("restriction") ? object.get("restriction") : object.get("restrictionId");
			Set<Long> allowed = validRestrictionIds(propertyOf(criterion, catalog.properties));
			criterion.setRestrictionId(resolveRef(restrictionElement, catalog.restrictionKeys, allowed != null ? allowed : catalog.restrictions.keySet(),
					ServiceExceptionCodes.CRITERION_TEXT_UNKNOWN_RESTRICTION, "restriction", "name"));
		}
		CriterionProperty property = propertyOf(criterion, catalog.properties);
		org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction = restrictionOf(criterion, catalog.restrictions);
		if (property != null && hasValue(property, restriction)) {
			setJsonValue(criterion, object, property, catalog);
		}
		return criterion;
	}

	private static int scanValueEnd(String text, int start, Catalog catalog) {
		int end = start;
		int depth = 0;
		while (end < text.length() && text.charAt(end) != '\n' && text.charAt(end) != '\r') {
			if (depth == 0 && startsNonParenthesisTie(text, end, catalog)) {
				break;
			}
			char c = text.charAt(end);
			if (c == '(') {
				depth++;
			} else if (c == ')' && depth > 0) {
				depth--;
			} else if (c == ')' && end > start && closesValueAtEndOfLine(text, end)) {
				break;
			}
			end++;
		}
		return end;
	}

	/**
	 * For tests: the restriction name a criterion reads at offset, matched among the given names like parseTerm does, or null.
	 */
	static String matchRestrictionName(String text, int offset, String[] names) {
		List<NamedId> list = new ArrayList<NamedId>();
		for (int i = 0; i < names.length; i++) {
			addName(list, names[i], Long.valueOf(i + 1));
		}
		sortByLength(list);
		NamedId match = matchLongest(text, offset, list);
		return match == null ? null : match.name;
	}

	static int scanValueEnd(String text, int start, String[] tieNames, CriterionTie[] ties) {
		HashMap<Long, CriterionTie> tieMap = new HashMap<Long, CriterionTie>();
		ArrayList<NamedId> names = new ArrayList<NamedId>();
		if (tieNames != null) {
			for (int i = 0; i < tieNames.length; i++) {
				Long id = Long.valueOf(i + 1);
				tieMap.put(id, ties[i]);
				names.add(new NamedId(tieNames[i], id));
			}
		}
		sortByLength(names);
		return scanValueEnd(text, start, new Catalog(tieMap, names));
	}

	private static boolean startsNonParenthesisTie(String text, int offset, Catalog catalog) {
		if (catalog == null || catalog.ties == null) {
			return false;
		}
		if (offset > 0 && !isBoundary(text, offset - 1)) {
			return false;
		}
		NamedId tie = matchLongest(text, offset, catalog.tieNames);
		if (tie == null) {
			return false;
		}
		CriterionTie tieEnum = catalog.ties.get(tie.id);
		return tieEnum != null && !CriterionTie.LEFT_PARENTHESIS.equals(tieEnum) && !CriterionTie.RIGHT_PARENTHESIS.equals(tieEnum);
	}

	private static boolean closesValueAtEndOfLine(String text, int parenthesis) {
		int k = parenthesis + 1;
		while (k < text.length() && (text.charAt(k) == ')' || text.charAt(k) == ' ' || text.charAt(k) == '\t')) {
			k++;
		}
		return k >= text.length() || text.charAt(k) == '\n' || text.charAt(k) == '\r';
	}

	private static TermResult parseTerm(String text, int offset, Catalog catalog, boolean bracket) throws ServiceException {
		int start = skipSeparators(text, offset, catalog.propertyNames);
		NamedId property = matchLongest(text, start, catalog.propertyNames);
		if (property == null) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_UNKNOWN_PROPERTY, snippet(text, start));
		}
		checkAmbiguous(property);
		CriterionProperty propertyEntity = catalog.properties.get(property.id);
		int i = start + property.name.length();
		while (i < text.length() && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) {
			i++;
		}
		NamedId restriction = matchLongest(text, i, catalog.restrictionNames, validRestrictionIds(propertyEntity));
		if (restriction == null) {
			// naming the operators the property takes helps with properties that take few, such as an encrypted date with only = and !=
			String allowed = restrictionNames(propertyEntity, catalog);
			if (allowed != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_UNKNOWN_RESTRICTION_FOR_PROPERTY, snippet(text, i), propertyLabel(propertyEntity),
						allowed);
			}
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_UNKNOWN_RESTRICTION, snippet(text, i));
		}
		org.phoenixctms.ctsms.enumeration.CriterionRestriction restrictionEnum = catalog.restrictions.get(restriction.id);
		i += restriction.name.length();
		while (i < text.length() && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) {
			i++;
		}
		String value;
		int next;
		if (bracket) {
			value = text.substring(i).trim();
			next = text.length();
		} else {
			int end = scanValueEnd(text, i, catalog);
			value = text.substring(i, end).trim();
			next = end;
			if (next < text.length() && (text.charAt(next) == '\n' || text.charAt(next) == '\r')) {
				if (text.charAt(next) == '\r') {
					next++;
				}
				if (next < text.length() && text.charAt(next) == '\n') {
					next++;
				}
			}
		}
		CriterionInVO criterion = blankCriterion();
		criterion.setPropertyId(property.id);
		criterion.setRestrictionId(restriction.id);
		if (hasValue(propertyEntity, restrictionEnum)) {
			if (!CommonUtil.isEmptyString(value)) {
				setStringValue(criterion, propertyEntity, isLikePattern(propertyEntity, restrictionEnum) ? CommonUtil.unescapeLineBreaks(value) : value, catalog);
			}
		} else if (!CommonUtil.isEmptyString(value) && catalog.tieKeys != null) {
			// a restriction without a value, such as IS_NULL, ignores the rest of its line. A tie key such as AND is no tie in an expression,
			// so the criterion after it would be lost without a word
			NamedId tieKey = matchLongest(value, 0, catalog.tieKeys);
			if (tieKey != null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_UNKNOWN_TIE, tieKey.name);
			}
		}
		return new TermResult(criterion, next);
	}

	private static CriterionProperty propertyOf(CriterionInVO criterion, HashMap<Long, CriterionProperty> properties) {
		if (criterion == null || criterion.getPropertyId() == null || properties == null) {
			return null;
		}
		return properties.get(criterion.getPropertyId());
	}

	private static CriterionProperty propertyOf(CriterionInstantVO criterion, HashMap<Long, CriterionProperty> properties) {
		if (criterion == null || criterion.getPropertyId() == null || properties == null) {
			return null;
		}
		return properties.get(criterion.getPropertyId());
	}

	private static String propertyLabel(CriterionProperty property) {
		String name = L10nUtil.getCriterionPropertyName(Locales.USER, property.getNameL10nKey());
		if (!CommonUtil.isEmptyString(name)) {
			return name;
		}
		return property.getProperty();
	}

	private static org.phoenixctms.ctsms.enumeration.CriterionRestriction restrictionOf(CriterionInVO criterion,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictions) {
		if (criterion == null || criterion.getRestrictionId() == null || restrictions == null) {
			return null;
		}
		return restrictions.get(criterion.getRestrictionId());
	}

	private static org.phoenixctms.ctsms.enumeration.CriterionRestriction restrictionOf(CriterionInstantVO criterion,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictions) {
		if (criterion == null || criterion.getRestrictionId() == null || restrictions == null) {
			return null;
		}
		return restrictions.get(criterion.getRestrictionId());
	}

	private static Long readLong(JsonElement element) throws ServiceException {
		if (element == null || element.isJsonNull()) {
			return null;
		}
		try {
			if (element.isJsonPrimitive()) {
				JsonPrimitive primitive = element.getAsJsonPrimitive();
				if (primitive.isNumber()) {
					return primitive.getAsLong();
				}
				if (primitive.isString() && !CommonUtil.isEmptyString(primitive.getAsString())) {
					return Long.valueOf(primitive.getAsString().trim());
				}
			}
		} catch (RuntimeException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID, new ProtectedMessageArgument(element.toString()));
		}
		return null;
	}

	private static Long resolveRef(JsonElement element, List<NamedId> names, java.util.Set<Long> knownIds, String unknownCode, String... fields) throws ServiceException {
		if (element == null || element.isJsonNull()) {
			return null;
		}
		if (element.isJsonPrimitive()) {
			JsonPrimitive primitive = element.getAsJsonPrimitive();
			if (primitive.isNumber()) {
				Long id = primitive.getAsLong();
				if (knownIds != null && knownIds.contains(id)) {
					return id;
				}
				throw L10nUtil.initServiceException(unknownCode, id.toString());
			}
			String token = primitive.getAsString();
			Long id = findExact(names, token, knownIds);
			if (id == null) {
				checkAmbiguous(findExactAmbiguous(names, token));
				throw L10nUtil.initServiceException(unknownCode, token);
			}
			return id;
		}
		if (element.isJsonObject()) {
			JsonObject object = element.getAsJsonObject();
			if (object.has("id") && !object.get("id").isJsonNull()) {
				Long id = readLong(object.get("id"));
				if (id != null && knownIds != null && knownIds.contains(id)) {
					return id;
				}
			}
			for (int i = 0; i < fields.length; i++) {
				if (object.has(fields[i]) && object.get(fields[i]).isJsonPrimitive()) {
					Long id = findExact(names, object.get(fields[i]).getAsString(), knownIds);
					if (id != null) {
						return id;
					}
				}
			}
			// no field names a known entry: a field that names several (a shared path) says which keys to use instead
			for (int i = 0; i < fields.length; i++) {
				if (object.has(fields[i]) && object.get(fields[i]).isJsonPrimitive()) {
					checkAmbiguous(findExactAmbiguous(names, object.get(fields[i]).getAsString()));
				}
			}
			throw L10nUtil.initServiceException(unknownCode, object.toString());
		}
		throw L10nUtil.initServiceException(unknownCode, element.toString());
	}

	private static void setJsonValue(CriterionInVO criterion, JsonObject object, CriterionProperty property, Catalog catalog) throws ServiceException {
		CriterionValueType type = property.getValueType();
		String field = valueField(type);
		if (!object.has(field) || object.get(field).isJsonNull()) {
			if (object.has("value") && !object.get("value").isJsonNull()) {
				checkJsonBoolean(property, object.get("value"));
				// like a value in an expression: an entity by id, name or name key
				setStringValue(criterion, property, jsonString(object.get("value")), catalog);
			}
			return;
		}
		JsonElement element = object.get(field);
		checkJsonBoolean(property, element);
		try {
			switch (type) {
				case BOOLEAN:
				case BOOLEAN_HASH:
					if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
						criterion.setBooleanValue(element.getAsBoolean());
					} else {
						setRawValue(criterion, property, jsonString(element), catalog);
					}
					break;
				case LONG:
				case LONG_HASH:
					if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
						criterion.setLongValue(element.getAsLong());
					} else {
						setStringValue(criterion, property, jsonString(element), catalog);
					}
					break;
				case FLOAT:
				case FLOAT_HASH:
					if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
						criterion.setFloatValue(element.getAsDouble());
					} else {
						setRawValue(criterion, property, jsonString(element), catalog);
					}
					break;
				default:
					setRawValue(criterion, property, jsonString(element), catalog);
					break;
			}
		} catch (ServiceException e) {
			throw e;
		} catch (RuntimeException e) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID_VALUE, propertyLabel(property), valueArgument(property, element.toString()));
		}
	}

	// a list or an object has no text, and a yes/no value without a text is false
	private static void checkJsonBoolean(CriterionProperty property, JsonElement element) throws ServiceException {
		if (isBoolean(property.getValueType()) && !element.isJsonPrimitive()) {
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID_VALUE, propertyLabel(property), valueArgument(property, element.toString()));
		}
	}

	private static boolean isBoolean(CriterionValueType type) {
		return CriterionValueType.BOOLEAN.equals(type) || CriterionValueType.BOOLEAN_HASH.equals(type);
	}

	private static void setStringValue(CriterionInVO criterion, CriterionProperty property, String value, Catalog catalog) throws ServiceException {
		if (CommonUtil.isEmptyString(value)) {
			return;
		}
		String trimmed = value.trim();
		if (isNamedValueProperty(property)) {
			if (!catalog.parser.applyNamedCriterionValue(criterion, property, trimmed)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID_VALUE, propertyLabel(property), valueArgument(property, trimmed));
			}
			return;
		}
		setRawValue(criterion, property, trimmed, catalog);
	}

	private static void setRawValue(CriterionInVO criterion, CriterionProperty property, String value, Catalog catalog) throws ServiceException {
		if (CommonUtil.isEmptyString(value)) {
			return;
		}
		String trimmed = value.trim();
		if (!CommonUtil.isEmptyString(property.getEntityName()) && CoreUtil.isEnumerationClass(property.getEntityName())) {
			try {
				Object item = CoreUtil.getEnumerationItem(property.getEntityName(), trimmed);
				criterion.setStringValue(item == null ? trimmed : item.toString());
			} catch (Exception e) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID_VALUE, propertyLabel(property), valueArgument(property, trimmed));
			}
			return;
		}
		CriterionValueType type = property.getValueType();
		if (setIsoDateValue(criterion, type, trimmed)) {
			return;
		}
		if (isBoolean(type) && !Boolean.TRUE.toString().equalsIgnoreCase(trimmed) && !Boolean.FALSE.toString().equalsIgnoreCase(trimmed)) {
			// any other text would be read as false:
			throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID_VALUE, propertyLabel(property), valueArgument(property, trimmed));
		}
		try {
			CommonUtil.setCriterionValueFromString(criterion, type, trimmed, catalog.userDateFormat, catalog.userDecimalSeparator);
		} catch (RuntimeException first) {
			if (!setAlternateValue(criterion, type, trimmed)) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID_VALUE, propertyLabel(property), valueArgument(property, trimmed));
			}
			return;
		}
		if ((CriterionValueType.FLOAT.equals(type) || CriterionValueType.FLOAT_HASH.equals(type)) && criterion.getFloatValue() == null) {
			Double dotted = CommonUtil.parseDouble(trimmed, ".");
			if (dotted == null) {
				throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID_VALUE, propertyLabel(property), valueArgument(property, trimmed));
			}
			criterion.setFloatValue(dotted);
		}
	}

	private static boolean appendJsonTemporal(JsonObject object, CriterionInstantVO criterion, CriterionValueType type) {
		Date date;
		String pattern;
		switch (type) {
			case DATE:
			case DATE_HASH:
				date = criterion.getDateValue();
				pattern = JSON_DATE_PATTERN;
				break;
			case TIME:
			case TIME_HASH:
				date = criterion.getTimeValue();
				pattern = JSON_TIME_PATTERN;
				break;
			case TIMESTAMP:
			case TIMESTAMP_HASH:
				date = criterion.getTimestampValue();
				pattern = JSON_TIMESTAMP_PATTERN;
				break;
			default:
				return false;
		}
		if (date != null) {
			object.addProperty(valueField(type), CommonUtil.formatDate(date, pattern));
		}
		return true;
	}

	private static String[] isoPatterns(CriterionValueType type) {
		switch (type) {
			case DATE:
			case DATE_HASH:
				return new String[] { JSON_DATE_PATTERN, JSON_TIMESTAMP_PATTERN, JSON_TIMESTAMP_T_PATTERN };
			case TIME:
			case TIME_HASH:
				return new String[] { JSON_TIME_PATTERN, JSON_TIME_SHORT_PATTERN, JSON_TIMESTAMP_PATTERN };
			case TIMESTAMP:
			case TIMESTAMP_HASH:
				return new String[] { JSON_TIMESTAMP_PATTERN, JSON_TIMESTAMP_T_PATTERN, JSON_DATE_PATTERN };
			default:
				return null;
		}
	}

	private static boolean setIsoDateValue(CriterionInVO criterion, CriterionValueType type, String value) {
		String[] patterns = isoPatterns(type);
		if (patterns == null) {
			return false;
		}
		for (int i = 0; i < patterns.length; i++) {
			try {
				Date date = CommonUtil.parseDate(value, patterns[i]);
				if (!value.equals(CommonUtil.formatDate(date, patterns[i]))) {
					continue;
				}
				return applyParsedDate(criterion, type, date);
			} catch (RuntimeException ignored) {
			}
		}
		return false;
	}

	private static boolean applyParsedDate(CriterionInVO criterion, CriterionValueType type, Date date) {
		switch (type) {
			case DATE:
			case DATE_HASH:
				criterion.setDateValue(date);
				return true;
			case TIME:
			case TIME_HASH:
				criterion.setTimeValue(date);
				return true;
			case TIMESTAMP:
			case TIMESTAMP_HASH:
				criterion.setTimestampValue(date);
				return true;
			default:
				return false;
		}
	}

	private static boolean setAlternateValue(CriterionInVO criterion, CriterionValueType type, String value) {
		String[] patterns = isoPatterns(type);
		if (patterns == null) {
			if (CriterionValueType.FLOAT.equals(type) || CriterionValueType.FLOAT_HASH.equals(type)) {
				Double dotted = CommonUtil.parseDouble(value, ".");
				if (dotted == null) {
					return false;
				}
				criterion.setFloatValue(dotted);
				return true;
			}
			return false;
		}
		for (int i = 0; i < patterns.length; i++) {
			try {
				return applyParsedDate(criterion, type, CommonUtil.parseDate(value, patterns[i]));
			} catch (RuntimeException ignored) {
			}
		}
		return false;
	}

	private static boolean looksLikeCriterion(JsonObject object) {
		return object.has("property") || object.has("propertyId") || object.has("tie") || object.has("tieId") || object.has("restriction") || object.has("restrictionId")
				|| object.has("stringValue") || object.has("longValue") || object.has("booleanValue") || object.has("floatValue");
	}

	private static int indexOfContent(String text, List<NamedId> propertyNames) {
		int i = 0;
		int n = text.length();
		while (i < n) {
			char c = text.charAt(i);
			if (Character.isWhitespace(c)) {
				i++;
				continue;
			}
			if (c == '#' && matchLongest(text, i, propertyNames) != null) {
				break;
			}
			if (c == '#' || (c == '/' && i + 1 < n && text.charAt(i + 1) == '/')) {
				i = skipLine(text, i);
				continue;
			}
			break;
		}
		return i;
	}

	private static int skipLine(String text, int i) {
		int n = text.length();
		while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
			i++;
		}
		if (i < n && text.charAt(i) == '\r') {
			i++;
		}
		if (i < n && text.charAt(i) == '\n') {
			i++;
		}
		return i;
	}

	private static int skipSeparators(String text, int i, List<NamedId> propertyNames) {
		int n = text.length();
		while (i < n) {
			if (Character.isWhitespace(text.charAt(i))) {
				i++;
				continue;
			}
			if (text.charAt(i) == '#') {
				if (matchLongest(text, i, propertyNames) != null) {
					break;
				}
				i = skipLine(text, i);
				continue;
			}
			int j = i;
			while (j < n && Character.isDigit(text.charAt(j))) {
				j++;
			}
			if (j > i && j < n && text.charAt(j) == ':') {
				i = j + 1;
				continue;
			}
			break;
		}
		return i;
	}

	private static String stripSlashComments(String text) {
		StringBuilder out = new StringBuilder(text.length());
		boolean inString = false;
		boolean escape = false;
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (inString) {
				out.append(c);
				if (escape) {
					escape = false;
				} else if (c == '\\') {
					escape = true;
				} else if (c == '"') {
					inString = false;
				}
				continue;
			}
			if (c == '"') {
				inString = true;
				out.append(c);
				continue;
			}
			if (c == '/' && i + 1 < text.length() && text.charAt(i + 1) == '/') {
				i = skipLine(text, i) - 1;
				continue;
			}
			out.append(c);
		}
		return out.toString();
	}

	/**
	 * The text at the offset, for an error message. Masked in the error log, since it can hold any value typed (personal
	 * data such as a name or a date of birth).
	 */
	private static ProtectedMessageArgument snippet(String text, int offset) {
		if (offset >= text.length()) {
			return new ProtectedMessageArgument("");
		}
		int end = Math.min(text.length(), offset + 80);
		return new ProtectedMessageArgument(text.substring(offset, end).replace('\n', ' ').replace('\r', ' ').trim());
	}

	/**
	 * A value for an error message, masked in the error log if the property is protected (OmittedFields).
	 */
	private static Object valueArgument(CriterionProperty property, String value) {
		return OmittedFields.isOmitted(property.getProperty()) ? new ProtectedMessageArgument(value) : value;
	}

	private static void sortByLength(List<NamedId> names) {
		Collections.sort(names, new Comparator<NamedId>() {

			@Override
			public int compare(NamedId a, NamedId b) {
				return b.name.length() - a.name.length();
			}
		});
	}

	private static ServiceException invalid(String text, int offset) {
		return L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_INVALID, snippet(text, offset));
	}

	private static final class OtherModuleProperty {

		private final String name;
		private final DBModule module;

		private OtherModuleProperty(String name, DBModule module) {
			this.name = name;
			this.module = module;
		}
	}

	/**
	 * When the cursor matches no tie and no property of the current module, check whether the same
	 * localized (or technical) property name belongs to another {@link DBModule} catalog.
	 */
	private static ServiceException wrongModuleOrInvalid(String text, int offset, Catalog catalog) {
		OtherModuleProperty other = matchOtherModuleProperty(text, offset, catalog);
		if (other != null) {
			String moduleName = L10nUtil.getDBModuleName(Locales.USER, other.module.name());
			return L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_PROPERTY_WRONG_MODULE, other.name, moduleName, snippet(text, offset));
		}
		return invalid(text, offset);
	}

	private static OtherModuleProperty matchOtherModuleProperty(String text, int offset, Catalog catalog) {
		if (catalog == null || catalog.parser == null) {
			return null;
		}
		// the parser caches the properties of all modules, so this costs no query per module
		HashMap<Long, CriterionProperty> properties = catalog.parser.getPropertyMap();
		if (properties == null) {
			return null;
		}
		List<NamedId> names = new ArrayList<NamedId>();
		HashMap<Long, DBModule> propertyModules = new HashMap<Long, DBModule>();
		Iterator<CriterionProperty> propertyIt = properties.values().iterator();
		while (propertyIt.hasNext()) {
			CriterionProperty property = propertyIt.next();
			if (property == null || property.getId() == null || property.getModule() == null || property.getModule().equals(catalog.module)) {
				continue;
			}
			propertyModules.put(property.getId(), property.getModule());
			addName(names, property.getNameL10nKey(), property.getId());
			addName(names, property.getProperty(), property.getId());
			addName(names, L10nUtil.getCriterionPropertyName(Locales.USER, property.getNameL10nKey()), property.getId());
		}
		sortByLength(names);
		NamedId match = matchLongest(text, offset, names);
		// a typo can start with a short generic name such as Name, so the whole property token has to match:
		// an operator or the end of the line has to follow
		if (match == null || !isPropertyTokenEnd(text, offset + match.name.length(), catalog)) {
			return null;
		}
		DBModule module = propertyModules.get(match.id);
		if (module == null) {
			return null;
		}
		return new OtherModuleProperty(match.name, module);
	}

	private static boolean isPropertyTokenEnd(String text, int end, Catalog catalog) {
		int i = end;
		while (i < text.length() && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) {
			i++;
		}
		if (i >= text.length() || text.charAt(i) == '\n' || text.charAt(i) == '\r') {
			return true;
		}
		return matchLongest(text, i, catalog.restrictionNames) != null;
	}

	private static CriterionTie tieOf(CriterionInstantVO criterion, HashMap<Long, CriterionTie> ties) {
		if (criterion == null || criterion.getTieId() == null || ties == null) {
			return null;
		}
		return ties.get(criterion.getTieId());
	}

	private static String valueField(CriterionValueType type) {
		switch (type) {
			case BOOLEAN:
			case BOOLEAN_HASH:
				return "booleanValue";
			case LONG:
			case LONG_HASH:
				return "longValue";
			case FLOAT:
			case FLOAT_HASH:
				return "floatValue";
			case DATE:
			case DATE_HASH:
				return "dateValue";
			case TIME:
			case TIME_HASH:
				return "timeValue";
			case TIMESTAMP:
			case TIMESTAMP_HASH:
				return "timestampValue";
			default:
				return "stringValue";
		}
	}
}
