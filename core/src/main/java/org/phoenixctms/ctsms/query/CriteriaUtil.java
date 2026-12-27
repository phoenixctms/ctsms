package org.phoenixctms.ctsms.query;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.sql.Timestamp;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Pattern;

import org.hibernate.Criteria;
import org.hibernate.criterion.CriteriaSpecification;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Junction;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.ProjectionList;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.criterion.Subqueries;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.persister.entity.AbstractEntityPersister;
import org.hibernate.type.AssociationType;
import org.hibernate.type.ComponentType;
import org.hibernate.type.EntityType;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.Type;
import org.phoenixctms.ctsms.adapt.ExpirationEntityAdapter;
import org.phoenixctms.ctsms.adapt.ReminderEntityAdapter;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.InputFieldImpl;
import org.phoenixctms.ctsms.domain.LecturerImpl;
import org.phoenixctms.ctsms.domain.Staff;
import org.phoenixctms.ctsms.domain.TeamMemberImpl;
import org.phoenixctms.ctsms.domain.UserPermissionProfileDao;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.EventImportance;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.HyperlinkModule;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.OTPAuthenticatorType;
import org.phoenixctms.ctsms.enumeration.PaymentMethod;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.phoenixctms.ctsms.enumeration.PermissionProfileGroup;
import org.phoenixctms.ctsms.enumeration.RandomizationMode;
import org.phoenixctms.ctsms.enumeration.Sex;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.enumeration.VisitScheduleDateMode;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.phoenixctms.ctsms.util.AssociationPath;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.vo.PSFVO;

public final class CriteriaUtil {

	private enum RestrictionCriterionTypes {

		GT("({0}) > ?"),
		GE("({0}) >= ?"),
		LT("({0}) < ?"),
		LE("({0}) <= ?"),
		IS_NULL("({0}) is null"),
		IS_NOT_NULL("({0}) is not null");

		private final String term;

		private RestrictionCriterionTypes(final String term) {
			this.term = term;
		}

		@Override
		public String toString() {
			return term;
		}
	}

	public final static Pattern PROPERTY_NAME_REGEXP = Pattern.compile("^[a-zA-Z0-9._]+$");
	private static HashSet<String> EXACT_STRING_FILTER_ENTITY_FIELDS = new HashSet<String>();
	static {
		EXACT_STRING_FILTER_ENTITY_FIELDS.add("logicalPath");
		EXACT_STRING_FILTER_ENTITY_FIELDS.add("code"); //randomization list code
	}
	private final static String ALIAS_PREFIX = "_";
	private final static String ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS = "firstNameVariants";
	private final static String ALTERNATIVE_FILTER_LAST_NAME_VARIANTS = "lastNameVariants";
	private final static String ALTERNATIVE_FILTER_ALIAS_VARIANTS = "aliasVariants";
	private final static String ALTERNATIVE_FILTER_DEPARTMENT_NAME = "departmentName";
	private final static String DEPARTMENT_NAME_PROPERTY = "name";
	private final static String DEPARTMENT_NAME_L10N_KEY_PROPERTY = "nameL10nKey";
	private final static HashMap<String, String[]> ALTERNATIVE_FILTER_MAP = new HashMap<String, String[]>();
	static {
		ALTERNATIVE_FILTER_MAP.put("ProbandContactParticulars.lastNameHash",
				new String[] { "alias", ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS, ALTERNATIVE_FILTER_LAST_NAME_VARIANTS, ALTERNATIVE_FILTER_ALIAS_VARIANTS });
		ALTERNATIVE_FILTER_MAP.put("PersonContactParticulars.lastName",
				new String[] { "firstName", ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS, ALTERNATIVE_FILTER_LAST_NAME_VARIANTS });
		ALTERNATIVE_FILTER_MAP.put("AnimalContactParticulars.animalName", new String[] { "alias" });
		ALTERNATIVE_FILTER_MAP.put("Department.nameL10nKey", new String[] { ALTERNATIVE_FILTER_DEPARTMENT_NAME });
	}
	// filters on these properties also match the translated texts of the keys they hold:
	private final static HashMap<String, TextBundle> L10N_FILTER_ENTITY_FIELDS = new HashMap<String, TextBundle>();
	// ... where the entity has a localized flag of its own, only if it is set:
	private final static HashSet<String> L10N_FILTER_LOCALIZED_ENTITIES = new HashSet<String>();
	// ... where the property holds a key only if the input field of the entity is localized, only for those:
	private final static HashSet<String> L10N_FILTER_INPUT_FIELD_LOCALIZED_FIELDS = new HashSet<String>();
	private final static int L10N_FILTER_IN_CHUNK_SIZE = 1000;
	// sort fields of the VO properties holding the texts of eCRF sections and inquiry categories in the user's language (a table column showing them sorts by
	// them, a column showing the key sorts by the key): the VO property -> the entity property holding the key
	private final static HashMap<String, String> L10N_SORT_PROPERTIES = new HashMap<String, String>();
	// ... and the bundle of the texts, per entity:
	private final static HashMap<String, TextBundle> L10N_SORT_ENTITY_FIELDS = new HashMap<String, TextBundle>();
	static {
		L10N_FILTER_ENTITY_FIELDS.put("InputField.nameL10nKey", TextBundle.INPUT_FIELD_NAMES);
		L10N_FILTER_ENTITY_FIELDS.put("InputField.titleL10nKey", TextBundle.INPUT_FIELD_TITLES);
		L10N_FILTER_ENTITY_FIELDS.put("InputFieldSelectionSetValue.nameL10nKey", TextBundle.SELECTION_SET_VALUE_NAMES);
		L10N_FILTER_ENTITY_FIELDS.put("InputFieldUnit.nameL10nKey", TextBundle.INPUT_FIELD_UNIT_NAMES);
		L10N_FILTER_ENTITY_FIELDS.put("InputFieldUnit.validationErrorMsgL10nKey", TextBundle.INPUT_FIELD_VALIDATION_ERROR_MSGS);
		L10N_FILTER_ENTITY_FIELDS.put("ECRFField.titleL10nKey", TextBundle.INPUT_FIELD_TITLES);
		L10N_FILTER_ENTITY_FIELDS.put("ECRFField.commentL10nKey", TextBundle.INPUT_FIELD_COMMENTS);
		L10N_FILTER_ENTITY_FIELDS.put("ECRFField.section", TextBundle.ECRF_FIELD_SECTIONS);
		L10N_FILTER_ENTITY_FIELDS.put("Inquiry.titleL10nKey", TextBundle.INPUT_FIELD_TITLES);
		L10N_FILTER_ENTITY_FIELDS.put("Inquiry.commentL10nKey", TextBundle.INPUT_FIELD_COMMENTS);
		L10N_FILTER_ENTITY_FIELDS.put("Inquiry.category", TextBundle.INQUIRY_CATEGORIES);
		L10N_FILTER_ENTITY_FIELDS.put("ProbandListEntryTag.titleL10nKey", TextBundle.INPUT_FIELD_TITLES);
		L10N_FILTER_ENTITY_FIELDS.put("ProbandListEntryTag.commentL10nKey", TextBundle.INPUT_FIELD_COMMENTS);
		L10N_FILTER_LOCALIZED_ENTITIES.add("InputField");
		L10N_FILTER_LOCALIZED_ENTITIES.add("InputFieldSelectionSetValue");
		L10N_FILTER_LOCALIZED_ENTITIES.add("InputFieldUnit");
		L10N_FILTER_INPUT_FIELD_LOCALIZED_FIELDS.add("ECRFField.titleL10nKey");
		L10N_FILTER_INPUT_FIELD_LOCALIZED_FIELDS.add("ECRFField.commentL10nKey");
		L10N_FILTER_INPUT_FIELD_LOCALIZED_FIELDS.add("Inquiry.titleL10nKey");
		L10N_FILTER_INPUT_FIELD_LOCALIZED_FIELDS.add("Inquiry.commentL10nKey");
		L10N_FILTER_INPUT_FIELD_LOCALIZED_FIELDS.add("ProbandListEntryTag.titleL10nKey");
		L10N_FILTER_INPUT_FIELD_LOCALIZED_FIELDS.add("ProbandListEntryTag.commentL10nKey");
		L10N_SORT_PROPERTIES.put("sectionLocalized", "section");
		L10N_SORT_PROPERTIES.put("categoryLocalized", "category");
		L10N_SORT_ENTITY_FIELDS.put("ECRFField.sectionLocalized", TextBundle.ECRF_FIELD_SECTIONS);
		L10N_SORT_ENTITY_FIELDS.put("Inquiry.categoryLocalized", TextBundle.INQUIRY_CATEGORIES);
	}

	/**
	 * The sort field of the criteria; a VO property holding localized texts (sectionLocalized, categoryLocalized) becomes the entity property holding the key.
	 */
	private static AssociationPath getSortFieldAssociationPath(PSFVO psf) {
		String sortField = psf != null ? psf.getSortField() : null;
		if (sortField != null) {
			int i = sortField.lastIndexOf(AssociationPath.ASSOCIATION_PATH_SEPARATOR);
			String property = L10N_SORT_PROPERTIES.get(sortField.substring(i + 1));
			if (property != null) {
				sortField = sortField.substring(0, i + 1) + property;
			}
		}
		return new AssociationPath(sortField);
	}

	/**
	 * The keys of a localized property whose translation (in the user's language) contains the filter value.
	 */
	public static org.hibernate.criterion.Criterion getL10nKeysCriterion(String entityName, String propertyName, String value) {
		String field = entityName + AssociationPath.ASSOCIATION_PATH_SEPARATOR + propertyName;
		TextBundle bundle = L10N_FILTER_ENTITY_FIELDS.get(field);
		if (bundle == null) {
			return null;
		}
		org.hibernate.criterion.Criterion in = getL10nKeysCriterion(bundle, propertyName, L10N_FILTER_LOCALIZED_ENTITIES.contains(entityName) ? "localized" : null, value);
		if (in != null && L10N_FILTER_INPUT_FIELD_LOCALIZED_FIELDS.contains(field)) {
			// the input field is not joined in the filter criteria, so its localized flag is checked by a subquery:
			DetachedCriteria localizedSubQuery = DetachedCriteria.forClass(InputFieldImpl.class); // IMPL!!!!
			localizedSubQuery.add(Restrictions.eq("localized", true));
			localizedSubQuery.setProjection(Projections.id());
			return Restrictions.and(Subqueries.propertyIn("field.id", localizedSubQuery), in);
		}
		return in;
	}

	/**
	 * The order of the sort field (see getSortFieldAssociationPath); sectionLocalized and categoryLocalized sort by the texts in the user's language.
	 */
	private static Order getOrder(SubCriteriaMap criteriaMap, PSFVO psf, AssociationPath sortFieldAssociationPath, boolean ascending) {
		String sortProperty = sortFieldAssociationPath.getPropertyName();
		Class pathClass = criteriaMap.getPropertyClassMap().get(sortFieldAssociationPath.getPathString());
		// properties of the root entity have no path class:
		if (pathClass == null && sortFieldAssociationPath.getPathDepth() == 0) {
			pathClass = criteriaMap.getEntity();
		}
		if (pathClass != null) {
			TextBundle bundle = L10N_SORT_ENTITY_FIELDS.get(getEntityName(pathClass) + AssociationPath.ASSOCIATION_PATH_SEPARATOR
					+ new AssociationPath(psf.getSortField()).getPropertyName());
			if (bundle != null) {
				return new L10nOrder(sortProperty, ascending, L10nUtil.getInputFieldL10nTexts(bundle));
			}
		}
		return ascending ? Order.asc(sortProperty) : Order.desc(sortProperty);
	}

	private static String getEntityName(Class entityClass) {
		String name = entityClass.getSimpleName();
		return name.endsWith("Impl") ? name.substring(0, name.length() - "Impl".length()) : name;
	}

	/**
	 * Any of the properties holds one of the keys (IN lists chunked). Never true without keys, an empty disjunction would be no condition.
	 */
	public static org.hibernate.criterion.Criterion getL10nKeysInCriterion(Collection<String> keys, String... propertyPaths) {
		if (keys == null || keys.isEmpty()) {
			return Restrictions.sqlRestriction("1=0");
		}
		ArrayList<String> keyList = new ArrayList<String>(keys);
		Junction junction = Restrictions.disjunction();
		for (int i = 0; i < keyList.size(); i += L10N_FILTER_IN_CHUNK_SIZE) {
			List<String> chunk = keyList.subList(i, Math.min(i + L10N_FILTER_IN_CHUNK_SIZE, keyList.size()));
			for (String propertyPath : propertyPaths) {
				junction.add(Restrictions.in(propertyPath, chunk));
			}
		}
		return junction;
	}

	/**
	 * Adds the translated texts to the name autocomplete of eCRF fields, inquiries and proband list entry tags,
	 * with the input field joined as "inputField", and optionally their section or category.
	 */
	public static void addL10nNameInfixCriterions(Junction junction, String nameInfix, TextBundle groupBundle, String groupProperty) {
		org.hibernate.criterion.Criterion[] criterions = new org.hibernate.criterion.Criterion[] {
				getL10nKeysCriterion(TextBundle.INPUT_FIELD_TITLES, "titleL10nKey", "inputField.localized", nameInfix),
				getL10nKeysCriterion(TextBundle.INPUT_FIELD_NAMES, "inputField.nameL10nKey", "inputField.localized", nameInfix),
				getL10nKeysCriterion(TextBundle.INPUT_FIELD_TITLES, "inputField.titleL10nKey", "inputField.localized", nameInfix),
				groupBundle != null ? getL10nKeysCriterion(groupBundle, groupProperty, null, nameInfix) : null };
		for (int i = 0; i < criterions.length; i++) {
			if (criterions[i] != null) {
				junction.add(criterions[i]);
			}
		}
	}

	/**
	 * Adds the translated texts to the "find fields" search of eCRF fields, inquiries and proband list entry tags,
	 * with the input field joined as "inputField0", under the same conditions as the keys themselves.
	 */
	public static void addL10nFieldQueryCriterions(Junction junction, String fieldQuery) {
		org.hibernate.criterion.Criterion title = getL10nKeysCriterion(TextBundle.INPUT_FIELD_TITLES, "titleL10nKey", "inputField0.localized", fieldQuery);
		if (title != null) {
			junction.add(title);
		}
		org.hibernate.criterion.Criterion name = getL10nKeysCriterion(TextBundle.INPUT_FIELD_NAMES, "inputField0.nameL10nKey", "inputField0.localized", fieldQuery);
		if (name != null) {
			junction.add(Restrictions.and(
					Restrictions.and(
							Restrictions.or(Restrictions.eq("externalId", ""), Restrictions.isNull("externalId")),
							Restrictions.or(Restrictions.eq("inputField0.externalId", ""), Restrictions.isNull("inputField0.externalId"))),
					name));
		}
		org.hibernate.criterion.Criterion fieldTitle = getL10nKeysCriterion(TextBundle.INPUT_FIELD_TITLES, "inputField0.titleL10nKey", "inputField0.localized", fieldQuery);
		if (fieldTitle != null) {
			junction.add(Restrictions.and(
					Restrictions.or(Restrictions.eq("titleL10nKey", ""), Restrictions.isNull("titleL10nKey")),
					fieldTitle));
		}
	}

	/**
	 * The keys held by a property (path) whose translation in a bundle (in the user's language) contains the value,
	 * optionally only where a localized flag (path) is set; null if no translation matches.
	 */
	public static org.hibernate.criterion.Criterion getL10nKeysCriterion(TextBundle bundle, String propertyPath, String localizedPath, String value) {
		ArrayList<String> keys = new ArrayList<String>(L10nUtil.getMatchingInputFieldL10nKeys(bundle, value));
		if (keys.size() == 0) {
			return null;
		}
		org.hibernate.criterion.Criterion in = null;
		for (int i = 0; i < keys.size(); i += L10N_FILTER_IN_CHUNK_SIZE) {
			org.hibernate.criterion.Criterion chunk = Restrictions.in(propertyPath, keys.subList(i, Math.min(i + L10N_FILTER_IN_CHUNK_SIZE, keys.size())));
			in = (in == null ? chunk : Restrictions.or(in, chunk));
		}
		if (localizedPath != null) {
			return Restrictions.and(Restrictions.eq(localizedPath, true), in);
		}
		return in;
	}
	private final static String UNSUPPORTED_BINARY_RESTRICTION_CRITERION_TYPE = "unsupported binary restriction criterion type {0}";
	private final static String UNSUPPORTED_UNARY_RESTRICTION_CRITERION_TYPE = "unsupported unary restriction criterion type {0}";

	public static org.hibernate.criterion.Criterion columnMatchesRegex(String columnName, String regexPattern, boolean caseSensitive) {
		return columnMatchesRegex(columnName, regexPattern, caseSensitive, false);
	}

	public static org.hibernate.criterion.Criterion columnMatchesRegex(String columnName, String regexPattern, boolean caseSensitive, boolean negate) {
		String regexOperator;
		if (negate) {
			regexOperator = Settings.getString(
					caseSensitive ? SettingCodes.SQL_COLUMN_MATCHES_REGEX_OPERATOR_NOT : SettingCodes.SQL_COLUMN_MATCHES_REGEX_OPERATOR_CASE_INSENSITIVE_NOT,
					Bundle.SETTINGS,
					null);
		} else {
			regexOperator = Settings.getString(
					caseSensitive ? SettingCodes.SQL_COLUMN_MATCHES_REGEX_OPERATOR : SettingCodes.SQL_COLUMN_MATCHES_REGEX_OPERATOR_CASE_INSENSITIVE,
					Bundle.SETTINGS,
					null);
		}
		return Restrictions.sqlRestriction(
				MessageFormat.format(Settings.getString(SettingCodes.SQL_COLUMN_MATCHES_REGEX_TERM, Bundle.SETTINGS, null),
						"{alias}." + columnName, regexOperator),
				regexPattern,
				StandardBasicTypes.STRING);
	}

	private static <T> void addReminderItem(ArrayList<T> resultSet, ReminderEntityAdapter reminderItem, Date reminderStart, Boolean notify) {
		if (!reminderItem.isDismissable() || !reminderItem.isRecurrenceDismissed(reminderStart)) {// !(reminderItem.isDismissed() && reminderStart.compareTo(new
			if (notify != null) {
				if (notify.booleanValue() == reminderItem.isNotify()) {
					resultSet.add((T) reminderItem.getItem());
				}
			} else {
				resultSet.add((T) reminderItem.getItem());
			}
		}
	}

	private static org.hibernate.criterion.Criterion applyAlternativeFilter(SubCriteriaMap criteriaMap, AssociationPath filterFieldAssociationPath, Criteria filterCriteria,
			String value, PSFVO psf) throws Exception {
		String timeZone = psf != null ? psf.getFilterTimeZone() : null;
		Class pathClass = criteriaMap.getPropertyClassMap().get(filterFieldAssociationPath.getPathString());
		// properties of the root entity have no path class:
		Class l10nPathClass = pathClass != null ? pathClass : (filterFieldAssociationPath.getPathDepth() == 0 ? criteriaMap.getEntity() : null);
		org.hibernate.criterion.Criterion l10nOr = null;
		if (l10nPathClass != null) {
			l10nOr = getL10nKeysCriterion(getEntityName(l10nPathClass), filterFieldAssociationPath.getPropertyName(), value);
		}
		org.hibernate.criterion.Criterion or = null;
		if (l10nPathClass != null) {
			or = applyAlternativeFilters(criteriaMap, filterFieldAssociationPath, filterCriteria, value, l10nPathClass, timeZone);
		}
		if (l10nOr != null) {
			return or != null ? Restrictions.or(l10nOr, or) : l10nOr;
		}
		return or;
	}

	private static org.hibernate.criterion.Criterion applyAlternativeFilters(SubCriteriaMap criteriaMap, AssociationPath filterFieldAssociationPath, Criteria filterCriteria,
			String value, Class pathClass, String timeZone) throws Exception {
		{
			String[] altFilterArr = ALTERNATIVE_FILTER_MAP
					.get(pathClass.getSimpleName() + AssociationPath.ASSOCIATION_PATH_SEPARATOR + filterFieldAssociationPath.getPropertyName());
			if (altFilterArr != null && altFilterArr.length > 0) {
				org.hibernate.criterion.Criterion or = null;
				for (int i = altFilterArr.length - 1; i >= 0; i--) {
					String altFilter = altFilterArr[i];
					if (ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS.equals(altFilter) || ALTERNATIVE_FILTER_LAST_NAME_VARIANTS.equals(altFilter)) {
						if ("ProbandContactParticulars".equals(pathClass.getSimpleName())) {
							if (Settings.getBoolean(SettingCodes.HASH_FOR_SEARCH, Bundle.SETTINGS, DefaultSettings.HASH_FOR_SEARCH)) {
								String normalizedHashPropertyName = ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS.equals(altFilter) ? "firstNameNormalizedHash"
										: "lastNameNormalizedHash";
								or = applyOr(getNormalizedHashVariantsCriterion(filterCriteria, normalizedHashPropertyName, value), or);
							}
						} else if ("PersonContactParticulars".equals(pathClass.getSimpleName())) {
							String normalizedPropertyName = ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS.equals(altFilter) ? "firstNameNormalized" : "lastNameNormalized";
							or = applyOr(getNormalizedVariantsCriterion(normalizedPropertyName, value), or);
						}
					} else if (ALTERNATIVE_FILTER_ALIAS_VARIANTS.equals(altFilter)) {
						or = applyOr(getAliasVariantsCriterion(value), or);
					} else if (ALTERNATIVE_FILTER_DEPARTMENT_NAME.equals(altFilter)) {
						or = applyOr(getDepartmentNameCriterion(value), or);
					} else {
						AssociationPath altFilterFieldAssociationPath = new AssociationPath(
								filterFieldAssociationPath.getPathString() + AssociationPath.ASSOCIATION_PATH_SEPARATOR + altFilter);
						Criteria altCriteria = criteriaMap.createCriteriaForAttribute(altFilterFieldAssociationPath);
						or = applyFilter(altCriteria, altFilterFieldAssociationPath.getPropertyName(),
								criteriaMap.getPropertyClassMap().get(altFilterFieldAssociationPath.getFullQualifiedPropertyName()), value, or, timeZone);
					}
				}
				return or;
			}
		}
		return null;
	}

	private static org.hibernate.criterion.Criterion getDepartmentNameCriterion(String value) {
		Collection<String> matchingKeys = L10nUtil.getMatchingDepartmentNameL10nKeys(value);
		if (matchingKeys != null && matchingKeys.size() > 0) {
			return Restrictions.in(DEPARTMENT_NAME_L10N_KEY_PROPERTY, matchingKeys);
		}
		return null;
	}

	private static AssociationPath rewriteDepartmentNameFilter(SubCriteriaMap criteriaMap, AssociationPath filterFieldAssociationPath) {
		if (criteriaMap != null && filterFieldAssociationPath != null && filterFieldAssociationPath.isValid()
				&& DEPARTMENT_NAME_PROPERTY.equals(filterFieldAssociationPath.getPropertyName())
				&& filterFieldAssociationPath.getPathDepth() == 0 && Department.class.equals(criteriaMap.getEntity())) {
			// the name of the root department:
			return new AssociationPath(DEPARTMENT_NAME_L10N_KEY_PROPERTY);
		} else if (criteriaMap != null && filterFieldAssociationPath != null && filterFieldAssociationPath.isValid()
				&& DEPARTMENT_NAME_PROPERTY.equals(filterFieldAssociationPath.getPropertyName())
				&& filterFieldAssociationPath.getPathDepth() > 0) {
			AssociationPath parentPath = filterFieldAssociationPath.dropLast();
			if (parentPath.isValid()) {
				try {
					Class parentClass = resolveAssociationClass(criteriaMap.getEntity(), parentPath);
					if (parentClass != null && Department.class.equals(parentClass)) {
						return parentPath.append(DEPARTMENT_NAME_L10N_KEY_PROPERTY);
					}
				} catch (IllegalArgumentException e) {
				}
			}
		}
		return filterFieldAssociationPath;
	}

	private static Class resolveAssociationClass(Class entity, AssociationPath path) {
		if (entity == null || path == null || !path.isValid()) {
			return null;
		}
		Class propertyClass = entity;
		ArrayList<String> fullPath = path.getFullPath();
		for (int i = 0; i < fullPath.size(); i++) {
			propertyClass = CoreUtil.getPropertyClass(propertyClass, fullPath.get(i));
		}
		return propertyClass;
	}

	private static org.hibernate.criterion.Criterion getAliasVariantsCriterion(String value) {
		Iterator<String[]> aliasVariantsIt = CommonUtil.getAliasVariants(value).iterator();
		if (aliasVariantsIt.hasNext()) {
			Junction disjunction = Restrictions.disjunction();
			while (aliasVariantsIt.hasNext()) {
				String[] aliasVariant = aliasVariantsIt.next();
				disjunction.add(Restrictions.eq("aliasNormalized", aliasVariant[0]));
			}
			return disjunction;
		}
		return null;
	}

	private static org.hibernate.criterion.Criterion getNormalizedVariantsCriterion(String normalizedPropertyName, String value) {
		Iterator<String[]> nameVariantsIt = CommonUtil.getOrganisationNameVariants(value).iterator();
		if (nameVariantsIt.hasNext()) {
			Junction disjunction = Restrictions.disjunction();
			while (nameVariantsIt.hasNext()) {
				String[] nameVariant = nameVariantsIt.next();
				disjunction.add(Restrictions.eq(normalizedPropertyName, nameVariant[0]));
			}
			return disjunction;
		}
		return null;
	}

	private static org.hibernate.criterion.Criterion getNormalizedHashVariantsCriterion(Criteria filterCriteria, String normalizedHashPropertyName, String value)
			throws Exception {
		Iterator<String[]> nameVariantsIt = CommonUtil.getOrganisationNameVariants(value).iterator();
		if (nameVariantsIt.hasNext()) {
			Junction disjunction = Restrictions.disjunction();
			while (nameVariantsIt.hasNext()) {
				addHashForSearchTextContains(disjunction, filterCriteria, normalizedHashPropertyName, nameVariantsIt.next()[0]);
			}
			return disjunction;
		}
		return null;
	}

	private static org.hibernate.internal.CriteriaImpl getRootCriteriaImpl(Criteria criteria) {
		Criteria current = criteria;
		while (current instanceof org.hibernate.internal.CriteriaImpl.Subcriteria) {
			current = ((org.hibernate.internal.CriteriaImpl.Subcriteria) current).getParent();
		}
		return (org.hibernate.internal.CriteriaImpl) current;
	}

	private static ArrayList<String> getSubcriteriaPath(Criteria criteria) {
		ArrayList<String> pathElements = new ArrayList<String>();
		Criteria current = criteria;
		while (current instanceof org.hibernate.internal.CriteriaImpl.Subcriteria) {
			org.hibernate.internal.CriteriaImpl.Subcriteria subcriteria = (org.hibernate.internal.CriteriaImpl.Subcriteria) current;
			pathElements.add(0, subcriteria.getPath());
			current = subcriteria.getParent();
		}
		return pathElements;
	}

	private static org.hibernate.criterion.Criterion hashForSearchHashContainsCriterion(Criteria criteria, String propertyName, Serializable value) throws Exception {
		if (!CryptoUtil.isHashForSearch()) {
			return null;
		}
		org.hibernate.internal.CriteriaImpl rootCriteria = getRootCriteriaImpl(criteria);
		SessionFactoryImplementor factory = rootCriteria.getSession().getFactory();
		String[] implementors = factory.getImplementors(rootCriteria.getEntityOrClassName());
		AbstractEntityPersister persister = (AbstractEntityPersister) factory.getEntityPersister(implementors[0]);
		if (criteria instanceof org.hibernate.internal.CriteriaImpl) {
			return hashForSearchHashContainsCriterion(persister, propertyName, value);
		}
		ArrayList<String> pathElements = getSubcriteriaPath(criteria);
		String resolvedPropertyName = propertyName;
		for (int i = 0; i < pathElements.size(); i++) {
			String pathElement = pathElements.get(i);
			Type propertyType = persister.getPropertyType(pathElement);
			if (propertyType.isEntityType()) {
				persister = (AbstractEntityPersister) factory.getEntityPersister(((EntityType) propertyType).getAssociatedEntityName());
			} else if (propertyType.isComponentType()) {
				resolvedPropertyName = pathElement + "." + resolvedPropertyName;
			} else if (propertyType.isAssociationType()) {
				persister = (AbstractEntityPersister) factory.getEntityPersister(((AssociationType) propertyType).getAssociatedEntityName(factory));
			} else {
				throw new IllegalArgumentException("Unsupported criteria path element: " + pathElement);
			}
		}
		return hashForSearchHashContainsCriterion(persister, resolvedPropertyName, value);
	}

	private static org.hibernate.criterion.Criterion hashForSearchHashContainsCriterion(AbstractEntityPersister persister, String propertyName, Serializable value)
			throws Exception {
		SearchHashColumn column = SearchHashColumn.fromProperty(persister.getMappedClass(), propertyName);
		if (column == null) {
			throw new IllegalArgumentException("no search hash: " + persister.getEntityName() + "." + propertyName);
		}
		return Restrictions.sqlRestriction(SearchHashColumn.getPositionSql("?", "?", "{alias}." + persister.getPropertyColumnNames(propertyName)[0]) + " > 0",
				new Object[] { CryptoUtil.legacyHashForSearchFilter(value), CryptoUtil.hashForSearchFilter(column, value) },
				new Type[] { StandardBasicTypes.BINARY, StandardBasicTypes.BINARY });
	}

	private static void addHashForSearchContains(Junction junction, Criteria filterCriteria, String propertyName, Serializable value) throws Exception {
		org.hibernate.criterion.Criterion criterion = hashForSearchHashContainsCriterion(filterCriteria, propertyName, value);
		if (criterion != null) {
			junction.add(criterion);
		}
	}

	private static void addHashForSearchTextContains(Junction junction, Criteria filterCriteria, String propertyName, String text) throws Exception {
		if (CommonUtil.isEmptyString(text)) {
			return;
		}
		List<String> variants = CryptoUtil.getHashForSearchFilterTextVariants(text);
		for (int i = 0; i < variants.size(); i++) {
			addHashForSearchContains(junction, filterCriteria, propertyName, variants.get(i));
		}
	}

	public static org.hibernate.criterion.Criterion getHashForSearchTextLikeCriterion(Criteria filterCriteria, String propertyName, String text) throws Exception {
		if (CommonUtil.isEmptyString(text)) {
			return null;
		}
		List<String> variants = CryptoUtil.getHashForSearchFilterTextVariants(text);
		if (variants.size() == 1) {
			return hashForSearchHashContainsCriterion(filterCriteria, propertyName, variants.get(0));
		}
		Junction disjunction = Restrictions.disjunction();
		for (int i = 0; i < variants.size(); i++) {
			addHashForSearchContains(disjunction, filterCriteria, propertyName, variants.get(i));
		}
		return disjunction;
	}

	public static org.hibernate.criterion.Criterion getHashForSearchValueLikeCriterion(Criteria filterCriteria, String propertyName, Serializable value) throws Exception {
		return hashForSearchHashContainsCriterion(filterCriteria, propertyName, value);
	}

	public static void applyClosedIntervalCriterion(Criteria intervalCriteria, Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or) {
		if (intervalCriteria != null) {
			org.hibernate.criterion.Criterion criterion = getClosedIntervalCriterion(from, to, or);
			if (criterion != null) {
				intervalCriteria.add(criterion);
			}
		}
	}

	public static void applyIdentityTeamMemberCriterion(Criteria trialCriteria, org.hibernate.criterion.Criterion trialDepartmentCriterion,
			UserPermissionProfileDao userPermissionProfileDao) {
		applyIdentityTeamMemberCriterion(trialCriteria, trialDepartmentCriterion, null, userPermissionProfileDao);
	}

	public static void applyIdentityTeamMemberCriterion(Criteria trialCriteria, org.hibernate.criterion.Criterion trialDepartmentCriterion, org.hibernate.criterion.Criterion or,
			UserPermissionProfileDao userPermissionProfileDao) {
		Staff identity = CoreUtil.getUser() != null ? CoreUtil.getUser().getIdentity() : null;
		if (identity != null) {
			DetachedCriteria subQuery = DetachedCriteria.forClass(TeamMemberImpl.class, "identityTeamMember"); // IMPL!!!!
			subQuery.add(Restrictions.eq("staff.id", identity.getId().longValue()));
			subQuery.add(Restrictions.eqProperty("trial.id", trialCriteria.getAlias() + ".id"));
			subQuery.add(Restrictions.eq("access", true));
			subQuery.setProjection(Projections.id());
			if (trialDepartmentCriterion != null && !ServiceUtil.hasInheritedPermissionProfile(
					CoreUtil.getUser(),
					PermissionProfileGroup.TRIAL,
					userPermissionProfileDao,
					PermissionProfile.TRIAL_DETAIL_TEAM_MEMBER,
					PermissionProfile.TRIAL_MASTER_TEAM_MEMBER,
					PermissionProfile.TRIAL_VIEW_TEAM_MEMBER)) {
				trialCriteria.add(Restrictions.or(trialDepartmentCriterion, or != null ? Restrictions.or(or, Subqueries.exists(subQuery)) : Subqueries.exists(subQuery)));
			} else {
				trialCriteria.add(or != null ? Restrictions.or(or, Subqueries.exists(subQuery)) : Subqueries.exists(subQuery));
			}
		} else if (trialDepartmentCriterion != null) {
			trialCriteria.add(or != null ? Restrictions.or(trialDepartmentCriterion, or) : trialDepartmentCriterion);
		}
	}

	public static void applyIdentityLecturerCriterion(Criteria courseCriteria, org.hibernate.criterion.Criterion courseDepartmentCriterion,
			UserPermissionProfileDao userPermissionProfileDao) {
		applyIdentityLecturerCriterion(courseCriteria, courseDepartmentCriterion, null, userPermissionProfileDao);
	}

	public static void applyIdentityLecturerCriterion(Criteria courseCriteria, org.hibernate.criterion.Criterion courseDepartmentCriterion, org.hibernate.criterion.Criterion or,
			UserPermissionProfileDao userPermissionProfileDao) {
		Staff identity = CoreUtil.getUser() != null ? CoreUtil.getUser().getIdentity() : null;
		if (identity != null) {
			DetachedCriteria subQuery = DetachedCriteria.forClass(LecturerImpl.class, "identityLecturer"); // IMPL!!!!
			subQuery.add(Restrictions.eq("staff.id", identity.getId().longValue()));
			subQuery.add(Restrictions.eqProperty("course.id", courseCriteria.getAlias() + ".id"));
			subQuery.setProjection(Projections.id());
			if (courseDepartmentCriterion != null && !ServiceUtil.hasInheritedPermissionProfile(
					CoreUtil.getUser(),
					PermissionProfileGroup.COURSE,
					userPermissionProfileDao,
					PermissionProfile.COURSE_DETAIL_LECTURER,
					PermissionProfile.COURSE_MASTER_LECTURER,
					PermissionProfile.COURSE_VIEW_LECTURER)) {
				courseCriteria.add(Restrictions.or(courseDepartmentCriterion, or != null ? Restrictions.or(or, Subqueries.exists(subQuery)) : Subqueries.exists(subQuery)));
			} else {
				courseCriteria.add(or != null ? Restrictions.or(or, Subqueries.exists(subQuery)) : Subqueries.exists(subQuery));
			}
		} else if (courseDepartmentCriterion != null) {
			courseCriteria.add(or != null ? Restrictions.or(courseDepartmentCriterion, or) : courseDepartmentCriterion);
		}
	}

	private static org.hibernate.criterion.Criterion getRestrictionCriterion(RestrictionCriterionTypes restriction, String propertyName, Timestamp value) {
		return getRestrictionCriterion(restriction, propertyName, value, StandardBasicTypes.TIMESTAMP);
	}

	private static org.hibernate.criterion.Criterion getRestrictionCriterion(RestrictionCriterionTypes restriction, String propertyName, Object value,
			Type type) {
		if (PROPERTY_NAME_REGEXP.matcher(propertyName).find()) {
			switch (restriction) {
				case GT:
					return Restrictions.gt(propertyName, value);
				case GE:
					return Restrictions.ge(propertyName, value);
				case LT:
					return Restrictions.lt(propertyName, value);
				case LE:
					return Restrictions.le(propertyName, value);
				default:
					throw new IllegalArgumentException(MessageFormat.format(UNSUPPORTED_BINARY_RESTRICTION_CRITERION_TYPE, restriction.toString()));
			}
		} else {
			return Restrictions.sqlRestriction(MessageFormat.format(restriction.toString(), propertyName),
					//"  "substr({alias}.logical_path, 1, length(?)) = ?",
					new Object[] { value },
					new Type[] { type });
		}
	}

	private static org.hibernate.criterion.Criterion getRestrictionCriterion(RestrictionCriterionTypes restriction, String propertyName) {
		if (PROPERTY_NAME_REGEXP.matcher(propertyName).find()) {
			switch (restriction) {
				case IS_NULL:
					return Restrictions.isNull(propertyName);
				case IS_NOT_NULL:
					return Restrictions.isNotNull(propertyName);
				default:
					throw new IllegalArgumentException(MessageFormat.format(UNSUPPORTED_UNARY_RESTRICTION_CRITERION_TYPE, restriction.toString()));
			}
		} else {
			return Restrictions.sqlRestriction(MessageFormat.format(restriction.toString(), propertyName));
		}
	}

	public static org.hibernate.criterion.Criterion getClosedIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or) {
		return getClosedIntervalCriterion(from, to, or, "start", "stop");
	}

	public static org.hibernate.criterion.Criterion getClosedIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or, String startPropertyName,
			String stopPropertyName) {
		if (from != null && to != null) {
			if (to.before(from)) {
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.INTERVAL_STOP_BEFORE_START, DefaultMessages.INTERVAL_STOP_BEFORE_START));
			}
			return applyOr(
					Restrictions.or(
							Restrictions.or( // partial interval overlappings:
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to)),
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to))),
							Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, from),
									getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, to))),
					or);
		} else if (from != null && to == null) {
			return applyOr(
					Restrictions.or( // partial interval overlappings:
							getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
							getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from)),
					or);
		} else if (from == null && to != null) {
			return applyOr(getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to), or);
		}
		return null;
	}

	public static void applyCurrentStatusCriterion(Criteria statusEntryCriteria, Timestamp currentTimestamp, org.hibernate.criterion.Criterion or) {
		if (statusEntryCriteria != null) {
			statusEntryCriteria.add(getCurrentStatusCriterion(currentTimestamp, or));
		}
	}

	public static org.hibernate.criterion.Criterion getCurrentStatusCriterion(Timestamp currentTimestamp, org.hibernate.criterion.Criterion or) {
		return getCurrentStatusCriterion(currentTimestamp, or, "start", "stop");
	}

	public static org.hibernate.criterion.Criterion getCurrentStatusCriterion(Timestamp currentTimestamp, org.hibernate.criterion.Criterion or, String startPropertyName,
			String stopPropertyName) {
		Timestamp now;
		if (currentTimestamp == null) {
			now = new Timestamp(System.currentTimeMillis());
		} else {
			now = currentTimestamp;
		}
		return applyOr(
				Restrictions.or(
						Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.IS_NOT_NULL, startPropertyName),
								Restrictions.and(
										getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, now),
										Restrictions.or(getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, now),
												getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, stopPropertyName)))),
						Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.IS_NOT_NULL, stopPropertyName),
								Restrictions.and(
										Restrictions.or(getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, now),
												getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, startPropertyName)),
										getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, now)))),
				or);
	}

	private static org.hibernate.criterion.Criterion applyFilter(Criteria filterCriteria, String propertyName, Class propertyClass, String value,
			org.hibernate.criterion.Criterion or, String timeZone) throws Exception {
		if (propertyClass.equals(String.class)) {
			if (EXACT_STRING_FILTER_ENTITY_FIELDS.contains(propertyName)) {
				return applyOr(Restrictions.eq(propertyName, new String(value)), or);
			} else {
				return applyOr(Restrictions.ilike(propertyName, new String(value), MatchMode.ANYWHERE), or);
			}
		} else if (propertyClass.equals(Long.class)) {
			return applyOr(Restrictions.eq(propertyName, new Long(value)), or);
		} else if (propertyClass.equals(java.lang.Long.TYPE)) {
			return applyOr(Restrictions.eq(propertyName, Long.parseLong(value)), or);
		} else if (propertyClass.equals(Integer.class)) {
			return applyOr(Restrictions.eq(propertyName, new Integer(value)), or);
		} else if (propertyClass.equals(java.lang.Integer.TYPE)) {
			return applyOr(Restrictions.eq(propertyName, Integer.parseInt(value)), or);
		} else if (propertyClass.equals(Boolean.class)) {
			return applyOr(Restrictions.eq(propertyName, new Boolean(value)), or);
		} else if (propertyClass.equals(java.lang.Boolean.TYPE)) {
			return applyOr(Restrictions.eq(propertyName, Boolean.parseBoolean(value)), or);
		} else if (propertyClass.equals(Float.class)) {
			return applyOr(Restrictions.eq(propertyName, CommonUtil.parseFloat(value, CoreUtil.getUserContext().getDecimalSeparator())), or);
		} else if (propertyClass.equals(java.lang.Float.TYPE)) {
			return applyOr(Restrictions.eq(propertyName, CommonUtil.parseFloat(value, CoreUtil.getUserContext().getDecimalSeparator())), or);
		} else if (propertyClass.equals(Double.class)) {
			return applyOr(Restrictions.eq(propertyName, CommonUtil.parseDouble(value, CoreUtil.getUserContext().getDecimalSeparator())), or);
		} else if (propertyClass.equals(java.lang.Double.TYPE)) {
			return applyOr(Restrictions.eq(propertyName, CommonUtil.parseDouble(value, CoreUtil.getUserContext().getDecimalSeparator())), or);
		} else if (propertyClass.equals(Date.class)) {
			Date date;
			try {
				if (!CommonUtil.isEmptyString(timeZone)) {
					date = CommonUtil.parseDate(value, CommonUtil.getInputDateTimePattern(CoreUtil.getUserContext().getDateFormat()), CommonUtil.timeZoneFromString(timeZone));
				} else {
					date = CommonUtil.parseDate(value, CommonUtil.getInputDateTimePattern(CoreUtil.getUserContext().getDateFormat()));
				}
				Date from = date;
				Date to = DateCalc.getBetweenTo(from);
				return applyOr(Restrictions.between(propertyName, from, to), or);
			} catch (IllegalArgumentException e) {
				//if (!CommonUtil.isEmptyString(timeZone)) {
				//	date = CommonUtil.parseDate(value, CommonUtil.getInputDatePattern(CoreUtil.getUserContext().getDateFormat()), CommonUtil.timeZoneFromString(timeZone));
				//} else {
				date = CommonUtil.parseDate(value, CommonUtil.getInputDatePattern(CoreUtil.getUserContext().getDateFormat()));
				//}
				return applyOr(Restrictions.eq(propertyName, date), or);
			}
		} else if (propertyClass.equals(Timestamp.class)) {
			Date date, from, to;
			try {
				if (!CommonUtil.isEmptyString(timeZone)) {
					date = CommonUtil.parseDate(value, CommonUtil.getInputDateTimePattern(CoreUtil.getUserContext().getDateFormat()), CommonUtil.timeZoneFromString(timeZone));
				} else {
					date = CommonUtil.parseDate(value, CommonUtil.getInputDateTimePattern(CoreUtil.getUserContext().getDateFormat()));
				}
				from = date;
				to = DateCalc.getBetweenTo(from);
			} catch (IllegalArgumentException e) {
				date = CommonUtil.parseDate(value, CommonUtil.getInputDatePattern(CoreUtil.getUserContext().getDateFormat()));
				from = DateCalc.getStartOfDay(date);
				to = DateCalc.getEndOfDay(date);
				if (!CommonUtil.isEmptyString(timeZone)) {
					from = DateCalc.convertTimezone(from, CommonUtil.timeZoneFromString(timeZone), TimeZone.getDefault());
					to = DateCalc.convertTimezone(to, CommonUtil.timeZoneFromString(timeZone), TimeZone.getDefault());
				}
			}
			return applyOr(Restrictions.between(propertyName, CommonUtil.dateToTimestamp(from), CommonUtil.dateToTimestamp(to)), or);
		} else if (propertyClass.equals(VariablePeriod.class)) {
			return applyOr(Restrictions.eq(propertyName, VariablePeriod.fromString(value)), or);
		} else if (propertyClass.equals(AuthenticationType.class)) {
			return applyOr(Restrictions.eq(propertyName, AuthenticationType.fromString(value)), or);
		} else if (propertyClass.equals(OTPAuthenticatorType.class)) {
			return applyOr(Restrictions.eq(propertyName, OTPAuthenticatorType.fromString(value)), or);
		} else if (propertyClass.equals(Sex.class)) {
			return applyOr(Restrictions.eq(propertyName, Sex.fromString(value)), or);
		} else if (propertyClass.equals(RandomizationMode.class)) {
			return applyOr(Restrictions.eq(propertyName, RandomizationMode.fromString(value)), or);
		} else if (propertyClass.equals(DBModule.class)) {
			return applyOr(Restrictions.eq(propertyName, DBModule.fromString(value)), or);
		} else if (propertyClass.equals(HyperlinkModule.class)) {
			return applyOr(Restrictions.eq(propertyName, HyperlinkModule.fromString(value)), or);
		} else if (propertyClass.equals(JournalModule.class)) {
			return applyOr(Restrictions.eq(propertyName, JournalModule.fromString(value)), or);
		} else if (propertyClass.equals(FileModule.class)) {
			return applyOr(Restrictions.eq(propertyName, FileModule.fromString(value)), or);
		} else if (propertyClass.equals(Color.class)) {
			return applyOr(Restrictions.eq(propertyName, Color.fromString(value)), or);
		} else if (propertyClass.equals(InputFieldType.class)) {
			return applyOr(Restrictions.eq(propertyName, InputFieldType.fromString(value)), or);
		} else if (propertyClass.equals(EventImportance.class)) {
			return applyOr(Restrictions.eq(propertyName, EventImportance.fromString(value)), or);
		} else if (propertyClass.equals(JobStatus.class)) {
			return applyOr(Restrictions.eq(propertyName, JobStatus.fromString(value)), or);
		} else if (propertyClass.equals(PaymentMethod.class)) {
			return applyOr(Restrictions.eq(propertyName, PaymentMethod.fromString(value)), or);
		} else if (propertyClass.equals(VisitScheduleDateMode.class)) {
			return applyOr(Restrictions.eq(propertyName, VisitScheduleDateMode.fromString(value)), or);
		} else if (propertyClass.isArray() && propertyClass.getComponentType().equals(java.lang.Byte.TYPE)) {
			Junction junction = Restrictions.disjunction();
			//BOOLEAN_HASH:
			addHashForSearchContains(junction, filterCriteria, propertyName, new Boolean(value));
			//DATE_HASH:
			try {
				Date date = CommonUtil.parseDate(value, CommonUtil.getInputDatePattern(CoreUtil.getUserContext().getDateFormat())); //, CommonUtil.timeZoneFromString(timeZone));
				addHashForSearchContains(junction, filterCriteria, propertyName, date);
			} catch (IllegalArgumentException e) {
			}
			//TIME_HASH:
			try {
				Date time = CommonUtil.parseDate(value, CommonUtil.getInputTimePattern(CoreUtil.getUserContext().getDateFormat()));
				addHashForSearchContains(junction, filterCriteria, propertyName, time);
			} catch (IllegalArgumentException e) {
			}
			//LONG_HASH:
			try {
				Long lng = new Long(value);
				addHashForSearchContains(junction, filterCriteria, propertyName, lng);
			} catch (NumberFormatException e) {
			}
			//FLOAT_HASH:
			Double flt = CommonUtil.parseDouble(value, CoreUtil.getUserContext().getDecimalSeparator());
			if (flt != null) {
				addHashForSearchContains(junction, filterCriteria, propertyName, flt);
			}
			//STRING_HASH:
			addHashForSearchTextContains(junction, filterCriteria, propertyName, value);
			//TIMESTAMP_HASH:
			try {
				Date date = CommonUtil.parseDate(value, CommonUtil.getInputDateTimePattern(CoreUtil.getUserContext().getDateFormat()),
						CommonUtil.isEmptyString(timeZone) ? TimeZone.getDefault() : CommonUtil.timeZoneFromString(timeZone));
				addHashForSearchContains(junction, filterCriteria, propertyName, date);
			} catch (IllegalArgumentException e) {
			}
			return applyOr(junction, or);
		} else {
			// illegal type...
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.CRITERIA_PROPERTY_TYPE_NOT_SUPPORTED, DefaultMessages.CRITERIA_PROPERTY_TYPE_NOT_SUPPORTED,
					new Object[] { propertyClass.toString(), propertyName }));
		}
	}

	public static void applyIdDepartmentCriterion(Criteria rootEntityCriteria, Long id, Long departmentId) {
		if (rootEntityCriteria != null) {
			if (id != null && departmentId != null) {
				rootEntityCriteria.add(Restrictions.or(Restrictions.idEq(id.longValue()), Restrictions.eq("department.id", departmentId.longValue())));
			} else if (id != null) {
				rootEntityCriteria.add(Restrictions.idEq(id.longValue()));
			} else if (departmentId != null) {
				rootEntityCriteria.add(Restrictions.eq("department.id", departmentId.longValue()));
			}
		}
	}

	public static String limitCount(Integer limit, Integer defaultLimit, Criteria criteria) {
		if (criteria != null) {
			if (limit != null) {
				if (limit >= 0) {
					criteria.setFirstResult(0);
					criteria.setMaxResults(limit + 1);
					int count = criteria.setProjection(Projections.id()).list().size();
					if (count > limit) {
						return CommonUtil.toCountLimitExceeded(limit);
					}
					return Integer.toString(count);
				}
			} else if (defaultLimit != null) {
				if (defaultLimit >= 0) {
					criteria.setFirstResult(0);
					criteria.setMaxResults(defaultLimit + 1);
					int count = criteria.setProjection(Projections.id()).list().size();
					if (count > defaultLimit) {
						return CommonUtil.toCountLimitExceeded(defaultLimit);
					}
					return Integer.toString(count);
				}
			}
			return Long.toString(((Number) criteria.setProjection(Projections.rowCount()).uniqueResult()).longValue());
		}
		return "";
	}

	public static void applyLimit(Integer limit, Integer defaultLimit, Criteria criteria) {
		if (criteria != null) {
			if (limit != null) {
				if (limit >= 0) {
					criteria.setFirstResult(0);
					criteria.setMaxResults(limit);
				}
			} else if (defaultLimit != null) {
				if (defaultLimit >= 0) {
					criteria.setFirstResult(0);
					criteria.setMaxResults(defaultLimit);
				}
			}
		}
	}

	public static org.hibernate.criterion.Criterion applyOr(org.hibernate.criterion.Criterion criterion, org.hibernate.criterion.Criterion or) {
		org.hibernate.criterion.Criterion result;
		if (criterion != null && or != null) {
			result = Restrictions.or(criterion, or);
		} else {
			result = criterion;
		}
		return result;
	}

	public final static String REPEAT_INDEX_PROPERTY = "repeatIndex";

	public static org.hibernate.criterion.Criterion getRepeatIndexCriterion(String propertyName, Long repeatIndex) {
		if (repeatIndex != null) {
			return Restrictions.eq(propertyName, repeatIndex.longValue());
		} else {
			return Restrictions.isNull(propertyName);
		}
	}

	/**
	 * Restricts to one entry of an eCRF: the given repeat index, or no repeat index (eCRF not repeatable).
	 */
	public static void applyRepeatIndex(Criteria criteria, Long repeatIndex) {
		criteria.add(getRepeatIndexCriterion(REPEAT_INDEX_PROPERTY, repeatIndex));
	}

	public static void applyRepeatIndex(DetachedCriteria criteria, Long repeatIndex) {
		criteria.add(getRepeatIndexCriterion(REPEAT_INDEX_PROPERTY, repeatIndex));
	}

	/**
	 * Restricts to the given repeat index only if there is one (all entries otherwise).
	 */
	public static void applyOptionalRepeatIndex(Criteria criteria, Long repeatIndex) {
		if (repeatIndex != null) {
			criteria.add(Restrictions.eq(REPEAT_INDEX_PROPERTY, repeatIndex.longValue()));
		}
	}

	/**
	 * Restricts a subquery to the repeat index of the outer row.
	 */
	public static void correlateRepeatIndex(DetachedCriteria subQuery, String outerPropertyName) {
		subQuery.add(Restrictions.or(Restrictions.isNull(REPEAT_INDEX_PROPERTY), Restrictions.eqProperty(REPEAT_INDEX_PROPERTY, outerPropertyName)));
	}

	public static void applyPSFVO(SubCriteriaMap criteriaMap, PSFVO psf) throws Exception {
		applyPSFVO(criteriaMap, psf, false, null);
	}

	public static void applyPSFVO(SubCriteriaMap criteriaMap, PSFVO psf, boolean distinct) throws Exception {
		applyPSFVO(criteriaMap, psf, distinct, null);
	}

	public static void applyPSFVO(SubCriteriaMap criteriaMap, PSFVO psf, boolean distinct, ArrayList<Long> idsSorted) throws Exception {
		applyPSFVO(criteriaMap, psf, distinct, idsSorted, null);
	}

	/**
	 * @param countLimit
	 *            if not null, the row count of a paged, non-distinct result is clipped to this
	 *            value (it only reads up to countLimit + 1 ids instead of counting all rows),
	 *            and its pages end at that value.
	 */
	public static void applyPSFVO(SubCriteriaMap criteriaMap, PSFVO psf, boolean distinct, ArrayList<Long> idsSorted, Integer countLimit) throws Exception {
		Criteria criteria;
		if (criteriaMap != null && criteriaMap.getEntity() != null && (criteria = criteriaMap.getCriteria()) != null) {
			if (distinct) {
				criteria.setProjection(Projections.distinct(Projections.id()));
			} else {
				criteria.setProjection(null);
				criteria.setResultTransformer(CriteriaSpecification.ROOT_ENTITY);
			}
			boolean sortJoin = false;
			if (psf != null) {
				AssociationPath sortFieldAssociationPath = getSortFieldAssociationPath(psf);
				if (sortFieldAssociationPath.isValid()) {
					sortJoin = sortFieldAssociationPath.getPathDepth() > 0;
				}
				Map<String, String> filters = psf.getFilters();
				if (filters != null && filters.size() > 0) {
					Iterator<Map.Entry<String, String>> filterIt = filters.entrySet().iterator();
					while (filterIt.hasNext()) {
						Map.Entry<String, String> filter = filterIt.next();
						// Reserved RestApi flag (CommonUtil.ANY_DEPARTMENT_FILTER_PARAM); never a domain property.
						if (CommonUtil.ANY_DEPARTMENT_FILTER_PARAM.equals(filter.getKey())) {
							continue;
						}
						AssociationPath filterFieldAssociationPath = new AssociationPath(filter.getKey());
						filterFieldAssociationPath = rewriteDepartmentNameFilter(criteriaMap, filterFieldAssociationPath);
						Criteria subCriteria;
						if (distinct && sortJoin) {
							AssociationPath path = filterFieldAssociationPath;
							while (path.isValid()) {
								if (path.equals(sortFieldAssociationPath)) {
									subCriteria = criteriaMap.createCriteriaForAttribute(path, "sortJoin");
									break;
								} else if (path.equals(sortFieldAssociationPath.append("id"))) {
									subCriteria = criteriaMap.createCriteriaForAttribute(path, "sortJoin");
									sortFieldAssociationPath = sortFieldAssociationPath.append("id");
									break;
								} else if (path.equals(sortFieldAssociationPath.dropLast())) {
									subCriteria = criteriaMap.createCriteria(path, "sortJoin");
									break;
								}
								path = path.dropLast();
							}
						}
						subCriteria = criteriaMap.createCriteriaForAttribute(filterFieldAssociationPath);
						subCriteria.add(applyFilter(subCriteria, filterFieldAssociationPath.getPropertyName(),
								criteriaMap.getPropertyClassMap().get(filterFieldAssociationPath.getFullQualifiedPropertyName()), filter.getValue(),
								applyAlternativeFilter(criteriaMap, filterFieldAssociationPath, subCriteria, filter.getValue(), psf), psf.getFilterTimeZone()));
					}
				}
				if (psf.getUpdateRowCount()) {
					if (distinct) {
						psf.setRowCount((Long) criteria.setProjection(Projections.countDistinct("id")).uniqueResult());
						criteria.setProjection(Projections.distinct(Projections.id()));
					} else if (countLimit != null && countLimit >= 0 && psf.getPageSize() != null) {
						// first and max results are set for the page below:
						criteria.setProjection(Projections.id());
						criteria.setFirstResult(0);
						criteria.setMaxResults(countLimit + 1);
						psf.setRowCount((long) Math.min(criteria.list().size(), countLimit));
						criteria.setProjection(null);
						criteria.setResultTransformer(CriteriaSpecification.ROOT_ENTITY);
					} else {
						psf.setRowCount((Long) criteria.setProjection(Projections.rowCount()).uniqueResult());
						criteria.setProjection(null);
						criteria.setResultTransformer(CriteriaSpecification.ROOT_ENTITY);
					}
				}
				if (psf.getFirst() != null) {
					criteria.setFirstResult(psf.getFirst());
				}
				if (psf.getPageSize() != null) {
					if (!distinct && countLimit != null && countLimit >= 0) {
						// keep the page within the clipped row count:
						int first = (psf.getFirst() != null ? psf.getFirst() : 0);
						if (first >= countLimit) {
							criteria.add(Restrictions.sqlRestriction("1 <> 1"));
						} else {
							criteria.setMaxResults(Math.min(psf.getPageSize(), countLimit - first));
						}
					} else {
						criteria.setMaxResults(psf.getPageSize());
					}
				}
				if (sortFieldAssociationPath.isValid()) {
					Criteria subCriteria;
					if (distinct && sortJoin) {
						subCriteria = criteriaMap.createCriteriaForAttribute(sortFieldAssociationPath, "sortJoin", CriteriaSpecification.LEFT_JOIN);
					} else {
						subCriteria = criteriaMap.createCriteriaForAttribute(sortFieldAssociationPath, CriteriaSpecification.LEFT_JOIN);
					}
					String sortProperty = sortFieldAssociationPath.getPropertyName();
					// SELECT DISTINCT can only sort by a selected column, so the distinct listing keeps sorting by the key:
					subCriteria.addOrder(distinct ? (psf.getSortOrder() ? Order.asc(sortProperty) : Order.desc(sortProperty))
							: getOrder(criteriaMap, psf, sortFieldAssociationPath, psf.getSortOrder()));
					if (distinct) {
						ProjectionList proj = Projections.projectionList();
						proj.add(Projections.id());
						proj.add(Projections.property((sortJoin ? "sortJoin." : "") + sortProperty));
						criteria.setProjection(Projections.distinct(proj));
					}
				}
			}
			if (distinct) {
				if (idsSorted == null) {
					idsSorted = new ArrayList<Long>();
				} else {
					idsSorted.clear();
				}
				Iterator it = criteria.list().iterator();
				while (it.hasNext()) {
					Object row = it.next();
					if (row instanceof Object[]) {
						idsSorted.add((Long) ((Object[]) row)[0]);
					} else {
						idsSorted.add((Long) row);
					}
				}
				criteriaMap.resetCriteria(sortJoin);
				if (idsSorted.size() > 0) {
					criteria.add(Restrictions.in("id", idsSorted));
				} else {
					criteria.add(Restrictions.sqlRestriction("1 <> 1"));
				}
				criteria.setProjection(null);
				criteria.setResultTransformer(CriteriaSpecification.ROOT_ENTITY);
			}
		}
	}

	public static <T> List<T> applyPVO(List<T> resultSet, PSFVO psf, boolean distinct) {
		if (resultSet != null && psf != null) {
			if (distinct) {
				// first, for the row count and the page to be those of the distinct rows:
				resultSet = new ArrayList<T>(new LinkedHashSet<T>(resultSet));
			}
			psf.setRowCount((long) resultSet.size());
			int fromIndex = 0;
			int toIndex = resultSet.size();
			if (psf.getFirst() != null) {
				fromIndex = psf.getFirst();
			}
			if (psf.getPageSize() != null) {
				toIndex = Math.min(fromIndex + psf.getPageSize(), resultSet.size());
			}
			if (psf.getFirst() == null && psf.getPageSize() == null) {
				return resultSet;
			} else if ((toIndex - fromIndex) <= 0) {
				return new ArrayList<T>();
			} else {
				int size = toIndex - fromIndex;
				ArrayList<T> resultSetPage = new ArrayList<T>(size);
				for (int i = fromIndex; i < toIndex; i++) {
					resultSetPage.add(resultSet.get(i));
				}
				return resultSetPage;
			}
		} else {
			return resultSet;
		}
	}

	public static void applyStartOpenIntervalCriterion(Criteria intervalCriteria, Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or) {
		if (intervalCriteria != null) {
			org.hibernate.criterion.Criterion criterion = getStartOpenIntervalCriterion(from, to, or);
			if (criterion != null) {
				intervalCriteria.add(criterion);
			}
		}
	}

	public static org.hibernate.criterion.Criterion getStartOpenIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or) {
		return getStartOpenIntervalCriterion(from, to, or, "start", "stop");
	}

	public static org.hibernate.criterion.Criterion getStartOpenIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or, String startPropertyName,
			String stopPropertyName) {
		if (from != null && to != null) {
			if (to.before(from)) {
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.INTERVAL_STOP_BEFORE_START, DefaultMessages.INTERVAL_STOP_BEFORE_START));
			}
			return applyOr(
					Restrictions.or(
							Restrictions.or( // partial interval overlappings:
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to)),
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to))),
							Restrictions.or( // total inclusions:
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, to)),
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, startPropertyName),
											getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, to)))),
					or);
		} else if (from != null && to == null) {
			return applyOr(getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from), or);
		} else if (from == null && to != null) {
			return applyOr(
					Restrictions.or(
							Restrictions.or( // partial interval overlappings:
									getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to),
									getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to)),
							Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, startPropertyName),
									getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, to))),
					or);
		}
		return null;
	}

	public static void applyStartOptionalIntervalCriterion(Criteria intervalCriteria, Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or, boolean includeStop) {
		if (intervalCriteria != null) {
			org.hibernate.criterion.Criterion criterion = getStartOptionalIntervalCriterion(from, to, or, includeStop);
			if (criterion != null) {
				intervalCriteria.add(criterion);
			}
		}
	}

	public static org.hibernate.criterion.Criterion getStartOptionalIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or, boolean includeStop) {
		return getStartOptionalIntervalCriterion(from, to, or, includeStop, "start", "stop");
	}

	public static org.hibernate.criterion.Criterion getStartOptionalIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or, boolean includeStop,
			String startPropertyName, String stopPropertyName) {
		if (from != null && to != null) {
			if (to.before(from)) {
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.INTERVAL_STOP_BEFORE_START, DefaultMessages.INTERVAL_STOP_BEFORE_START));
			}
			return applyOr(Restrictions.or(
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, startPropertyName),
							Restrictions.and(
									includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, from)
											: getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from),
									getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to))),
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NOT_NULL, startPropertyName),
							Restrictions.or(
									// partial interval overlappings:
									Restrictions.or(
											Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
													includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, to)
															: getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to)),
											Restrictions.and(
													includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, from)
															: getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from),
													getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to))),
									// total inclusions:
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, to))))),
					or);
		} else if (from != null && to == null) {
			return applyOr(Restrictions.or(
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, startPropertyName),
							includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, from)
									: getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from)),
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NOT_NULL, startPropertyName),
							Restrictions.or(
									getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
									includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, from)
											: getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from)))),
					or);
		} else if (from == null && to != null) {
			return applyOr(Restrictions.or(
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, startPropertyName),
							getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to)),
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NOT_NULL, startPropertyName),
							Restrictions.or(
									includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, to)
											: getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to),
									getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to)))),
					or);
		}
		return null;
	}

	public static void applyStopOpenIntervalCriterion(Criteria intervalCriteria, Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or) {
		if (intervalCriteria != null) {
			org.hibernate.criterion.Criterion criterion = getStopOpenIntervalCriterion(from, to, or);
			if (criterion != null) {
				intervalCriteria.add(criterion);
			}
		}
	}

	public static org.hibernate.criterion.Criterion getStopOpenIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or) {
		return getStopOpenIntervalCriterion(from, to, or, "start", "stop");
	}

	public static org.hibernate.criterion.Criterion getStopOpenIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or, String startPropertyName,
			String stopPropertyName) {
		if (from != null && to != null) {
			if (to.before(from)) {
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.INTERVAL_STOP_BEFORE_START, DefaultMessages.INTERVAL_STOP_BEFORE_START));
			}
			return applyOr(
					Restrictions.or(
							Restrictions.or( // partial interval overlappings:
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to)),
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to))),
							Restrictions.or( // total inclusions:
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, to)),
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, stopPropertyName)))),
					or);
		} else if (from != null && to == null) {
			return applyOr(
					Restrictions.or(
							Restrictions.or( // partial interval overlappings:
									getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
									getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from)),
							Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, from),
									getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, stopPropertyName))),
					or);
		} else if (from == null && to != null) {
			return applyOr(getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to), or);
		}
		return null;
	}

	public static void applyStopOptionalIntervalCriterion(Criteria intervalCriteria, Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or, boolean includeStop) {
		if (intervalCriteria != null) {
			org.hibernate.criterion.Criterion criterion = getStopOptionalIntervalCriterion(from, to, or, includeStop);
			if (criterion != null) {
				intervalCriteria.add(criterion);
			}
		}
	}

	public static org.hibernate.criterion.Criterion getStopOptionalIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or, boolean includeStop) {
		return getStopOptionalIntervalCriterion(from, to, or, includeStop, "start", "stop");
	}

	public static org.hibernate.criterion.Criterion getStopOptionalIntervalCriterion(Timestamp from, Timestamp to, org.hibernate.criterion.Criterion or, boolean includeStop,
			String startPropertyName, String stopPropertyName) {
		if (from != null && to != null) {
			if (to.before(from)) {
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.INTERVAL_STOP_BEFORE_START, DefaultMessages.INTERVAL_STOP_BEFORE_START));
			}
			return applyOr(Restrictions.or(
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, stopPropertyName),
							Restrictions.and(
									getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
									includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, to)
											: getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to))),
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NOT_NULL, stopPropertyName),
							Restrictions.or(
									// partial interval overlappings:
									Restrictions.or(
											Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
													includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, to)
															: getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to)),
											Restrictions.and(
													includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, from)
															: getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from),
													getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to))),
									// total inclusions:
									Restrictions.and(getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, from),
											getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, to))))),
					or);
		} else if (from != null && to == null) {
			return applyOr(Restrictions.or(
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, stopPropertyName),
							getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from)),
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NOT_NULL, stopPropertyName),
							Restrictions.or(
									getRestrictionCriterion(RestrictionCriterionTypes.GE, startPropertyName, from),
									includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.GE, stopPropertyName, from)
											: getRestrictionCriterion(RestrictionCriterionTypes.GT, stopPropertyName, from)))),
					or);
		} else if (from == null && to != null) {
			return applyOr(Restrictions.or(
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NULL, stopPropertyName),
							includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, to)
									: getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to)),
					Restrictions.and(
							getRestrictionCriterion(RestrictionCriterionTypes.IS_NOT_NULL, stopPropertyName),
							Restrictions.or(
									includeStop ? getRestrictionCriterion(RestrictionCriterionTypes.LE, startPropertyName, to)
											: getRestrictionCriterion(RestrictionCriterionTypes.LT, startPropertyName, to),
									getRestrictionCriterion(RestrictionCriterionTypes.LE, stopPropertyName, to)))),
					or);
		}
		return null;
	}

	public static void applyVisibleIdCriterion(String visibleProperty, Criteria criteria, Boolean visible, Long id) {
		if (criteria != null && visibleProperty != null && visibleProperty.length() > 0) {
			if (visible != null) {
				if (id != null) {
					criteria.add(Restrictions.or(Restrictions.eq(visibleProperty, visible.booleanValue()), Restrictions.idEq(id.longValue())));
				} else {
					criteria.add(Restrictions.eq(visibleProperty, visible.booleanValue()));
				}
			} else {
				if (id != null) {
					// if visible is nullable...
					criteria.add(Restrictions.or(Restrictions.or(Restrictions.eq(visibleProperty, true), Restrictions.eq(visibleProperty, false)), Restrictions.idEq(id.longValue())));
				} else {
					// no filter...
				}
			}
		}
	}

	public final static org.hibernate.loader.criteria.CriteriaQueryTranslator getCriteriaQueryTranslator(Criteria criteria) {
		try {
			org.hibernate.internal.CriteriaImpl criteriaImpl = (org.hibernate.internal.CriteriaImpl) criteria;
			org.hibernate.engine.spi.SharedSessionContractImplementor session = criteriaImpl.getSession();
			org.hibernate.engine.spi.SessionFactoryImplementor factory = session.getFactory();
			String[] implementors = factory.getImplementors(criteriaImpl.getEntityOrClassName());
			return new org.hibernate.loader.criteria.CriteriaQueryTranslator(factory, criteriaImpl, implementors[0],
					org.hibernate.loader.criteria.CriteriaQueryTranslator.ROOT_SQL_ALIAS);
		} catch (Exception e) {
			return null;
		}
	}

	public final static String criteriaToSql(Criteria criteria) {
		try {
			org.hibernate.internal.CriteriaImpl criteriaImpl = (org.hibernate.internal.CriteriaImpl) criteria;
			org.hibernate.engine.spi.SharedSessionContractImplementor session = criteriaImpl.getSession();
			org.hibernate.engine.spi.SessionFactoryImplementor factory = session.getFactory();
			String[] implementors = factory.getImplementors(criteriaImpl.getEntityOrClassName());
			org.hibernate.loader.criteria.CriteriaQueryTranslator translator = new org.hibernate.loader.criteria.CriteriaQueryTranslator(factory, criteriaImpl, implementors[0],
					org.hibernate.loader.criteria.CriteriaQueryTranslator.ROOT_SQL_ALIAS);
			org.hibernate.loader.criteria.CriteriaJoinWalker walker = new org.hibernate.loader.criteria.CriteriaJoinWalker(
					(org.hibernate.persister.entity.OuterJoinLoadable) factory.getEntityPersister(implementors[0]),
					translator,
					factory,
					criteriaImpl,
					criteriaImpl.getEntityOrClassName(),
					session.getLoadQueryInfluencers());
			return walker.getSQLString();
		} catch (Exception e) {
			return null;
		}
	}

	public static List listDistinctRoot(Criteria criteria, Object dao, String... distinctProjections) throws Exception {
		if (dao != null && criteria != null) {
			criteria.setProjection(null);
			criteria.setResultTransformer(CriteriaSpecification.ROOT_ENTITY);
			Method loadMethod = CoreUtil.getDaoLoadMethod(dao);
			ProjectionList projectionList = Projections.projectionList().add(Projections.id());
			boolean cast = false;
			if (distinctProjections != null && distinctProjections.length > 0) {
				SubCriteriaMap criteriaMap = new SubCriteriaMap(loadMethod.getReturnType(), criteria);
				for (int i = 0; i < distinctProjections.length; i++) {
					AssociationPath distinctProjectionAssociationPath = new AssociationPath(distinctProjections[i]);
					Criteria projectioncriteria = getProjectionCriteria(criteriaMap, distinctProjectionAssociationPath);
					if (projectioncriteria != null) {
						projectionList.add(Projections.property(distinctProjectionAssociationPath.getFullQualifiedPropertyName()));
						cast = true;
					}
				}
			}
			List items = criteria.setProjection(Projections.distinct(projectionList)).list();
			Iterator it = items.iterator();
			ArrayList result = new ArrayList(items.size());
			while (it.hasNext()) {
				result.add(loadMethod.invoke(dao, cast ? ((Object[]) it.next())[0] : it.next()));
			}
			return result;
		}
		return null;
	}

	/**
	 * The distinct root entities, sorted by the sort field of the psf, then ascending by the further sort fields. These are not applied without a psf.
	 */
	public static List listDistinctRootPSFVO(SubCriteriaMap criteriaMap, PSFVO psf, Object dao, String... furtherSortFields) throws Exception {
		Criteria criteria;
		if (dao != null && criteriaMap != null && criteriaMap.getEntity() != null && (criteria = criteriaMap.getCriteria()) != null) {
			if (psf != null) {
				criteria.setProjection(null);
				criteria.setResultTransformer(CriteriaSpecification.ROOT_ENTITY);
				Method loadMethod = CoreUtil.getDaoLoadMethod(dao);
				AssociationPath sortFieldAssociationPath = getSortFieldAssociationPath(psf);
				Map<String, String> filters = psf.getFilters();
				if (filters != null && filters.size() > 0) {
					Iterator<Map.Entry<String, String>> filterIt = filters.entrySet().iterator();
					while (filterIt.hasNext()) {
						Map.Entry<String, String> filter = filterIt.next();
						// Reserved RestApi flag (CommonUtil.ANY_DEPARTMENT_FILTER_PARAM); never a domain property.
						if (CommonUtil.ANY_DEPARTMENT_FILTER_PARAM.equals(filter.getKey())) {
							continue;
						}
						AssociationPath filterFieldAssociationPath = new AssociationPath(filter.getKey());
						filterFieldAssociationPath = rewriteDepartmentNameFilter(criteriaMap, filterFieldAssociationPath);
						Criteria subCriteria;
						if (sortFieldAssociationPath.isValid()
								&& sortFieldAssociationPath.getPathDepth() >= 1
								&& sortFieldAssociationPath.getPath().equals(filterFieldAssociationPath.getPath())) {
							String alias = getProjectionAlias(sortFieldAssociationPath);
							subCriteria = criteriaMap.createCriteriaForAttribute(filterFieldAssociationPath, alias);
						} else {
							subCriteria = criteriaMap.createCriteriaForAttribute(filterFieldAssociationPath);
						}
						subCriteria.add(applyFilter(subCriteria, filterFieldAssociationPath.getPropertyName(),
								criteriaMap.getPropertyClassMap().get(filterFieldAssociationPath.getFullQualifiedPropertyName()), filter.getValue(),
								applyAlternativeFilter(criteriaMap, filterFieldAssociationPath, subCriteria, filter.getValue(), psf), psf.getFilterTimeZone()));
					}
				}
				Long count = null;
				if (psf.getUpdateRowCount()) {
					Iterator it = criteria.setProjection(Projections.countDistinct("id")).list().iterator();
					if (it.hasNext()) {
						count = (Long) it.next();
					}
					psf.setRowCount(count);
					criteria.setProjection(null);
					criteria.setResultTransformer(CriteriaSpecification.ROOT_ENTITY);
				}
				if (psf.getFirst() != null) {
					criteria.setFirstResult(psf.getFirst());
				}
				if (psf.getPageSize() != null) {
					count = psf.getPageSize().longValue();
					criteria.setMaxResults(CommonUtil.safeLongToInt(count));
				}
				ProjectionList projectionList = Projections.projectionList().add(Projections.id());
				boolean cast = false;
				Criteria projectioncriteria = getProjectionCriteria(criteriaMap, sortFieldAssociationPath);
				if (projectioncriteria != null) {
					projectioncriteria
							.addOrder(psf.getSortOrder() ? Order.asc(sortFieldAssociationPath.getPropertyName()) : Order.desc(sortFieldAssociationPath.getPropertyName()));
					projectionList.add(Projections.property(sortFieldAssociationPath.getFullQualifiedPropertyName()));
					cast = true;
				}
				if (furtherSortFields != null && furtherSortFields.length > 0) {
					for (int i = 0; i < furtherSortFields.length; i++) {
						AssociationPath furtherSortFieldAssociationPath = new AssociationPath(furtherSortFields[i]);
						projectioncriteria = getProjectionCriteria(criteriaMap, furtherSortFieldAssociationPath);
						if (projectioncriteria != null) {
							projectioncriteria.addOrder(Order.asc(furtherSortFieldAssociationPath.getPropertyName()));
							projectionList.add(Projections.property(furtherSortFieldAssociationPath.getFullQualifiedPropertyName()));
							cast = true;
						}
					}
				}
				Iterator it = criteria.setProjection(Projections.distinct(projectionList)).list().iterator();
				ArrayList result = (count == null ? new ArrayList() : new ArrayList(CommonUtil.safeLongToInt(count)));
				while (it.hasNext()) {
					result.add(loadMethod.invoke(dao, cast ? ((Object[]) it.next())[0] : it.next()));
				}
				return result;
			} else {
				return listDistinctRoot(criteria, dao);
			}
		}
		return null;
	}

	public static Criteria getProjectionCriteria(SubCriteriaMap criteriaMap, AssociationPath projectionAssociationPath) {
		if (criteriaMap != null && projectionAssociationPath != null && projectionAssociationPath.isValid()) {
			Criteria subCriteria;
			String projectionProperty = projectionAssociationPath.getPropertyName();
			if (projectionAssociationPath.getPathDepth() >= 1) {
				if (projectionAssociationPath.getPathDepth() == 1 && "id".equals(projectionAssociationPath.getPropertyName())) {
					subCriteria = criteriaMap.getCriteria();
				} else {
					String alias = getProjectionAlias(projectionAssociationPath);
					subCriteria = criteriaMap.createCriteriaForAttribute(projectionAssociationPath, alias, CriteriaSpecification.LEFT_JOIN);
					alias = subCriteria.getAlias();
					projectionAssociationPath.setFullQualifiedPropertyName(alias + AssociationPath.ASSOCIATION_PATH_SEPARATOR + projectionProperty);
				}
			} else {
				subCriteria = criteriaMap.createCriteriaForAttribute(projectionAssociationPath, CriteriaSpecification.LEFT_JOIN);
				projectionAssociationPath.setFullQualifiedPropertyName(projectionProperty);
			}
			return subCriteria;
		}
		return null;
	}

	private static final String getProjectionAlias(AssociationPath projectionAssociationPath) {
		return ALIAS_PREFIX + projectionAssociationPath.getPathElement(projectionAssociationPath.getPathDepth() - 1);
	}

	public static <T> ArrayList<T> listEvents(Criteria reminderItemCriteria, Date from, Date to, Boolean notify) {
		return listEvents(reminderItemCriteria != null ? reminderItemCriteria.list() : null, from, to, notify, false);
	}

	/**
	 * @param notBeforeFrom the date of an item without recurrence is not before the interval (items with a date only);
	 * false for items with a duration, which can start before the interval
	 */
	public static <T> ArrayList<T> listEvents(Criteria reminderItemCriteria, Date from, Date to, Boolean notify, boolean notBeforeFrom) {
		return listEvents(reminderItemCriteria != null ? reminderItemCriteria.list() : null, from, to, notify, notBeforeFrom);
	}

	public static <T> ArrayList<T> listEvents(List reminderItems, Date from, Date to, Boolean notify) {
		return listEvents(reminderItems, from, to, notify, false);
	}

	public static <T> ArrayList<T> listEvents(List reminderItems, Date from, Date to, Boolean notify, boolean notBeforeFrom) {
		ArrayList<T> resultSet = new ArrayList<T>();
		if (reminderItems != null) {
			Iterator<T> it = reminderItems.iterator();
			while (it.hasNext()) {
				ReminderEntityAdapter reminderItem = ReminderEntityAdapter.getInstance(it.next());
				if (reminderItem.isActive()) {
					Date nextRecurrence = reminderItem.getNextRecurrence(from, true);
					if (nextRecurrence.compareTo(to) <= 0 && (!notBeforeFrom || nextRecurrence.compareTo(from) >= 0)) {
						addReminderItem(resultSet, reminderItem, nextRecurrence, notify);
					}
				}
			}
		}
		return resultSet;
	}

	public static <T> ArrayList<T> listExpirations(Criteria expirationItemCriteria, Date currentDate, Boolean notify, boolean includeAlreadyPassed,
			VariablePeriod consistentValidityPeriod, Long consistentValidityPeriodDays,
			VariablePeriod consistentReminderPeriod, Long consistentReminderPeriodDays, Map... caches) {
		return listExpirations(expirationItemCriteria != null ? expirationItemCriteria.list() : null, currentDate, notify, includeAlreadyPassed, consistentValidityPeriod,
				consistentValidityPeriodDays, consistentReminderPeriod, consistentReminderPeriodDays, caches);
	}

	public static <T> ArrayList<T> listExpirations(List expirationItems, Date currentDate, Boolean notify, boolean includeAlreadyPassed,
			VariablePeriod consistentValidityPeriod, Long consistentValidityPeriodDays,
			VariablePeriod consistentReminderPeriod, Long consistentReminderPeriodDays, Map... caches) {
		ArrayList<T> resultSet = new ArrayList<T>();
		if (expirationItems != null) {
			Date today;
			if (currentDate == null) {
				today = new Date();
			} else {
				today = currentDate;
			}
			Iterator<T> it = expirationItems.iterator();
			while (it.hasNext()) {
				ExpirationEntityAdapter expirationItem = ExpirationEntityAdapter.getInstance(it.next(), today, caches);
				if (expirationItem.isReminderDue(includeAlreadyPassed, consistentValidityPeriod, consistentValidityPeriodDays, consistentReminderPeriod,
						consistentReminderPeriodDays)) {
					if (notify != null) {
						if (notify.booleanValue() == expirationItem.isNotify()) {
							resultSet.add((T) expirationItem.getItem());
						}
					} else {
						resultSet.add((T) expirationItem.getItem());
					}
				}
			}
		}
		return resultSet;
	}

	public static <T> ArrayList<T> listReminders(Criteria reminderItemCriteria, Date currentDate, Boolean notify, boolean includeAlreadyPassed,
			VariablePeriod consistentReminderPeriod, Long consistentReminderPeriodDays) {
		return listReminders(reminderItemCriteria != null ? reminderItemCriteria.list() : null, currentDate, notify, includeAlreadyPassed,
				consistentReminderPeriod, consistentReminderPeriodDays);
	}

	public static <T> ArrayList<T> listReminders(List reminderItems, Date currentDate, Boolean notify, boolean includeAlreadyPassed,
			VariablePeriod consistentReminderPeriod, Long consistentReminderPeriodDays) {
		ArrayList<T> resultSet = new ArrayList<T>();
		if (reminderItems != null) {
			Date today;
			if (currentDate == null) {
				today = new Date();
			} else {
				today = currentDate;
			}
			Iterator<T> it = reminderItems.iterator();
			while (it.hasNext()) {
				ReminderEntityAdapter reminderItem = ReminderEntityAdapter.getInstance(it.next());
				if (reminderItem.isActive()) {
					Date reminderStart = reminderItem.getReminderStart(today, false, consistentReminderPeriod, consistentReminderPeriodDays);
					// no reminder period at all (visit schedule items without a consistent period): due right away, the caller checks the period
					boolean noReminderPeriod = consistentReminderPeriod == null && reminderItem.getReminderPeriod() == null;
					if ((noReminderPeriod || today.compareTo(reminderStart) >= 0)
							&& (includeAlreadyPassed || today.compareTo(reminderItem.getNextRecurrence(today, false)) <= 0)) {
						addReminderItem(resultSet, reminderItem, reminderStart, notify);
					}
				}
			}
		}
		return resultSet;
	}

	private CriteriaUtil() {
	}
}
