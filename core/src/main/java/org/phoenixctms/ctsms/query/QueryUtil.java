package org.phoenixctms.ctsms.query;

import java.io.Serializable;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.hibernate.MappingException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.mapping.Column;
import org.hibernate.mapping.PersistentClass;
import org.hibernate.metamodel.spi.MappingMetamodelImplementor;
import org.hibernate.persister.collection.AbstractCollectionPersister;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.query.Query;
import org.hibernate.type.BasicTypeReference;
import org.hibernate.type.CollectionType;
import org.hibernate.type.EntityType;
import org.hibernate.type.ManyToOneType;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.Type;
import org.phoenixctms.ctsms.compare.JoinComparator;
import org.phoenixctms.ctsms.compare.VOPositionComparator;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.CourseImpl;
import org.phoenixctms.ctsms.domain.CriterionProperty;
import org.phoenixctms.ctsms.domain.CriterionPropertyDao;
import org.phoenixctms.ctsms.domain.CriterionRestriction;
import org.phoenixctms.ctsms.domain.CriterionRestrictionDao;
import org.phoenixctms.ctsms.domain.CriterionTie;
import org.phoenixctms.ctsms.domain.CriterionTieDao;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.InputFieldImpl;
import org.phoenixctms.ctsms.domain.InventoryImpl;
import org.phoenixctms.ctsms.domain.JobImpl;
import org.phoenixctms.ctsms.domain.JobTypeImpl;
import org.phoenixctms.ctsms.domain.BundleTextImpl;
import org.phoenixctms.ctsms.domain.DepartmentImpl;
import org.phoenixctms.ctsms.domain.MassMailImpl;
import org.phoenixctms.ctsms.domain.ProbandImpl;
import org.phoenixctms.ctsms.domain.SignupInstanceImpl;
import org.phoenixctms.ctsms.domain.StaffImpl;
import org.phoenixctms.ctsms.domain.TrialImpl;
import org.phoenixctms.ctsms.domain.UserImpl;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.CriterionValueType;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.EventImportance;
import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.enumeration.HyperlinkModule;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.enumeration.JobStatus;
import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.enumeration.OTPAuthenticatorType;
import org.phoenixctms.ctsms.enumeration.PaymentMethod;
import org.phoenixctms.ctsms.enumeration.RandomizationMode;
import org.phoenixctms.ctsms.enumeration.Sex;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.enumeration.VisitScheduleDateMode;
import org.phoenixctms.ctsms.persistence.SessionFactoryBean;
import org.phoenixctms.ctsms.query.QueryParameterValue.NamedParameterValues;
import org.phoenixctms.ctsms.query.QueryParameterValue.QueryParameterValueType;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.phoenixctms.ctsms.util.AssociationPath;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CommonUtil.CriterionRestrictionArgument;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.util.date.DateCalc;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.phoenixctms.ctsms.vo.PSFVO;

public final class QueryUtil {

	static final class StaticCriterionTerm {

		private String property;
		private String term;
		private ArrayList<QueryParameterValue> bindValues;

		public StaticCriterionTerm(String property, String term,
				ArrayList<QueryParameterValue> bindValues) {
			this.property = property;
			this.term = term;
			this.bindValues = bindValues;
		}

		public String getTerm(Class rootEntityClass, String rootEntityName, HashMap<String, AssociationPath> explicitJoinsMap, HashMap<String, Class> propertyClassMap) {
			AssociationPath propertyNameAssociationPath = new AssociationPath(property);
			String propertyName = aliasPropertyName(rootEntityClass, propertyNameAssociationPath, rootEntityName, explicitJoinsMap, propertyClassMap);
			return MessageFormat.format(term, propertyName);
		}

		public ArrayList<QueryParameterValue> getValues() {
			return bindValues;
		}
	}

	private final static String ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS = "firstNameVariants";
	private final static String ALTERNATIVE_FILTER_LAST_NAME_VARIANTS = "lastNameVariants";
	private final static String ALTERNATIVE_FILTER_ALIAS_VARIANTS = "aliasVariants";
	private final static String ALTERNATIVE_FILTER_DEPARTMENT_NAME = "departmentName";
	private final static String DEPARTMENT_NAME_PROPERTY = "name";
	private final static String DEPARTMENT_NAME_L10N_KEY_PROPERTY = "nameL10nKey";
	// computed properties of the site (site search; no mapped properties): the number of its jobs, and whether it has a job of a
	// site job type (by the name key of the job type). The column filters and the sort field use them by these names, criteria only jobCount
	// (a site job type is the criterion department.jobs.type.id, its absence a set operation):
	private final static String DEPARTMENT_JOB_COUNT_PROPERTY = "jobCount";
	private final static String DEPARTMENT_JOBS_PROPERTY = "jobs";
	private final static HashMap<String, String> DEPARTMENT_JOB_FLAG_PROPERTIES = new HashMap<String, String>();
	static {
		DEPARTMENT_JOB_FLAG_PROPERTIES.put("sendMassMailsJob", "send_mass_mails");
		DEPARTMENT_JOB_FLAG_PROPERTIES.put("prepareMassMailRecipientsJob", "prepare_mass_mail_recipients");
		DEPARTMENT_JOB_FLAG_PROPERTIES.put("prepareNotificationsJob", "prepare_notifications");
		DEPARTMENT_JOB_FLAG_PROPERTIES.put("sendNotificationsJob", "send_notifications");
		DEPARTMENT_JOB_FLAG_PROPERTIES.put("removeProbandsJob", "remove_probands");
		DEPARTMENT_JOB_FLAG_PROPERTIES.put("performDeferredDeleteAllJob", "perform_deferred_delete_all");
		DEPARTMENT_JOB_FLAG_PROPERTIES.put("detectDuplicateProbandsJob", "detect_duplicate_probands");
		DEPARTMENT_JOB_FLAG_PROPERTIES.put("validateAllPendingEcrfsJob", "validate_all_pending_ecrfs");
	}
	private final static HashMap<String, String[]> ALTERNATIVE_FILTER_MAP = new HashMap<String, String[]>();
	private final static HashMap<String, ArrayList<StaticCriterionTerm>> FIXED_CRITERION_TERMS_MAP = new HashMap<String, ArrayList<StaticCriterionTerm>>();
	static {
		ALTERNATIVE_FILTER_MAP.put("ProbandContactParticulars.lastNameHash",
				new String[] { "alias", ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS, ALTERNATIVE_FILTER_LAST_NAME_VARIANTS, ALTERNATIVE_FILTER_ALIAS_VARIANTS });
		ALTERNATIVE_FILTER_MAP.put("PersonContactParticulars.lastName",
				new String[] { "firstName", ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS, ALTERNATIVE_FILTER_LAST_NAME_VARIANTS });
		ALTERNATIVE_FILTER_MAP.put("AnimalContactParticulars.animalName", new String[] { "alias" });
		ALTERNATIVE_FILTER_MAP.put("Department.nameL10nKey", new String[] { ALTERNATIVE_FILTER_DEPARTMENT_NAME });
		addPropertyCriterionTerms("proband.diagnoses.code.systematics.blocks",
				"proband.diagnoses.code.systematics.blocks.last", "{0} = ?",
				new QueryParameterValue(true));
		addPropertyCriterionTerms("proband.diagnoses.code.systematics.categories",
				"proband.diagnoses.code.systematics.categories.last", "{0} = ?",
				new QueryParameterValue(true));
		addPropertyCriterionTerms("proband.procedures.code.systematics.blocks",
				"proband.procedures.code.systematics.blocks.last", "{0} = ?",
				new QueryParameterValue(true));
		addPropertyCriterionTerms("proband.procedures.code.systematics.categories",
				"proband.procedures.code.systematics.categories.last", "{0} = ?",
				new QueryParameterValue(true));
	}
	private final static HashMap<DBModule, String> ENTITY_NAMES = new HashMap<DBModule, String>();
	static {
		ENTITY_NAMES.put(DBModule.INVENTORY_DB, "inventory");
		ENTITY_NAMES.put(DBModule.STAFF_DB, "staff");
		ENTITY_NAMES.put(DBModule.COURSE_DB, "course");
		ENTITY_NAMES.put(DBModule.USER_DB, "user");
		ENTITY_NAMES.put(DBModule.TRIAL_DB, "trial");
		ENTITY_NAMES.put(DBModule.PROBAND_DB, "proband");
		ENTITY_NAMES.put(DBModule.INPUT_FIELD_DB, "inputField");
		ENTITY_NAMES.put(DBModule.MASS_MAIL_DB, "massMail");
		ENTITY_NAMES.put(DBModule.DEPARTMENT_DB, "department");
	}
	private final static String HQL_ALIAS_PREFIX = "_";
	private final static String ITEM_ID_REGEXP = "\\.id (!?=) \\?";
	private final static String HQL_ALIAS_START = "(?<![\\w.])";
	private final static String HQL_ASSOCIATION_PATH_SEPARATOR = ".";
	private final static String ID_PROPERTY_NAME = "id";
	// the default of PostgreSQL, which Hibernate 6 and later switch off:
	private final static String LIKE_ESCAPE = "escape '\\'";
	private final static String SQL_ASSOCIATION_PATH_SEPARATOR = ".";

	private static void addPropertyCriterionTerms(String propertyPath, String termProperty, String termFormat, QueryParameterValue... bindParams) {
		ArrayList<StaticCriterionTerm> propertyCriterionTerms;
		if (FIXED_CRITERION_TERMS_MAP.containsKey(propertyPath)) {
			propertyCriterionTerms = FIXED_CRITERION_TERMS_MAP.get(propertyPath);
		} else {
			propertyCriterionTerms = new ArrayList<StaticCriterionTerm>();
			FIXED_CRITERION_TERMS_MAP.put(propertyPath, propertyCriterionTerms);
		}
		propertyCriterionTerms.add(new StaticCriterionTerm(termProperty, termFormat, new ArrayList<QueryParameterValue>(Arrays.asList(bindParams))));
	}

	private static String aliasPropertyName(Class entityClass, AssociationPath fullyQualifiedPropertyName, String rootEntityName, HashMap<String, AssociationPath> explicitJoins,
			HashMap<String, Class> propertyClassMap) {
		if (fullyQualifiedPropertyName.isValid()) {
			prependRootEntityName(fullyQualifiedPropertyName, rootEntityName);
			if (DEPARTMENT_JOB_COUNT_PROPERTY.equals(getComputedDepartmentProperty(entityClass, rootEntityName, fullyQualifiedPropertyName))) {
				// the number of jobs of the site:
				propertyClassMap.put(fullyQualifiedPropertyName.getFullQualifiedPropertyName(), Long.class);
				return "size(" + rootEntityName + HQL_ASSOCIATION_PATH_SEPARATOR + DEPARTMENT_JOBS_PROPERTY + ")";
			}
			String path;
			String result;
			Class propertyClass = entityClass;
			if (fullyQualifiedPropertyName.getPathDepth() > 1) {
				AssociationPath join = null;
				for (int i = 1; i < fullyQualifiedPropertyName.getPathDepth(); i++) {
					path = fullyQualifiedPropertyName.getPathString(i + 1);
					if (explicitJoins.containsKey(path)) {
						join = explicitJoins.get(path);
						propertyClass = propertyClassMap.get(path);
					} else {
						if (join == null) {
							join = new AssociationPath(path, path);
						} else {
							join = new AssociationPath(path, join.getJoinAlias() + HQL_ASSOCIATION_PATH_SEPARATOR + fullyQualifiedPropertyName.getPathElement(i));
						}
						join.setJoinAlias(HQL_ALIAS_PREFIX + explicitJoins.size());
						join.setJoinOrder(explicitJoins.size());
						explicitJoins.put(path, join);
						propertyClass = CoreUtil.getPropertyClass(propertyClass, fullyQualifiedPropertyName.getPathElement(i));
						propertyClassMap.put(path, propertyClass);
					}
				}
				result = join.getJoinAlias() + HQL_ASSOCIATION_PATH_SEPARATOR + fullyQualifiedPropertyName.getPropertyName();
			} else {
				result = fullyQualifiedPropertyName.getFullQualifiedPropertyName();
			}
			path = fullyQualifiedPropertyName.getFullQualifiedPropertyName();
			if (!propertyClassMap.containsKey(path)) {
				propertyClass = CoreUtil.getPropertyClass(propertyClass, fullyQualifiedPropertyName.getPropertyName());
				propertyClassMap.put(path, propertyClass);
			}
			return result;
		} else {
			// invalid path from db property entry:
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.INVALID_PROPERTY_ASSOCIATION_PATH, DefaultMessages.INVALID_PROPERTY_ASSOCIATION_PATH,
					new Object[] { fullyQualifiedPropertyName.getPathString() }));
		}
	}

	/**
	 * The computed property of the root site a path names (see DEPARTMENT_JOB_COUNT_PROPERTY, DEPARTMENT_JOB_FLAG_PROPERTIES), with or without
	 * the root entity name; null for any other path or root entity.
	 */
	private static String getComputedDepartmentProperty(Class entityClass, String rootEntityName, AssociationPath path) {
		if (path != null && path.isValid() && Department.class.isAssignableFrom(entityClass)
				&& (path.getPathDepth() == 0 || (path.getPathDepth() == 1 && rootEntityName.equals(path.getPathElement(0))))) {
			String property = path.getPropertyName();
			if (DEPARTMENT_JOB_COUNT_PROPERTY.equals(property) || DEPARTMENT_JOB_FLAG_PROPERTIES.containsKey(property)) {
				return property;
			}
		}
		return null;
	}

	/**
	 * Whether the root site has (or has not) a job of the site job type of a computed flag property (e.g. sendMassMailsJob).
	 */
	private static void appendDepartmentJobFlagHql(StringBuilder hqlTerm, ArrayList<QueryParameterValue> queryValues, String rootEntityName, String flagProperty,
			boolean hasJob) {
		if (!hasJob) {
			hqlTerm.append("not ");
		}
		hqlTerm.append("exists (select _dj.id from ");
		hqlTerm.append(JobImpl.class.getCanonicalName());
		hqlTerm.append(" as _dj where _dj.department.id = ");
		hqlTerm.append(rootEntityName);
		hqlTerm.append(".id and _dj.type.nameL10nKey = ?)");
		queryValues.add(new QueryParameterValue(DEPARTMENT_JOB_FLAG_PROPERTIES.get(flagProperty)));
	}

	/**
	 * The HQL order expression of a computed property of the site (see getComputedDepartmentProperty), or null if the sort field is none.
	 */
	private static String getComputedDepartmentSortHql(Class rootEntityClass, String sortField, String alias, ArrayList<QueryParameterValue> queryValues) {
		String property = getComputedDepartmentProperty(rootEntityClass, ENTITY_NAMES.get(DBModule.DEPARTMENT_DB), new AssociationPath(sortField));
		if (property == null) {
			return null;
		}
		String jobs = " from " + JobImpl.class.getName() + " _sj where _sj.department.id = " + alias + ".id";
		if (DEPARTMENT_JOB_COUNT_PROPERTY.equals(property)) {
			return "(select count(_sj.id)" + jobs + ")";
		}
		queryValues.add(new QueryParameterValue(DEPARTMENT_JOB_FLAG_PROPERTIES.get(property)));
		return "case when exists (select 1" + jobs + " and _sj.type.nameL10nKey = ?) then 1 else 0 end";
	}

	private static AssociationPath rewriteDepartmentNameFilter(Class entityClass, String entityName, AssociationPath filterFieldAssociationPath,
			HashMap<String, AssociationPath> explicitJoinsMap, HashMap<String, Class> propertyClassMap) {
		if (filterFieldAssociationPath != null && filterFieldAssociationPath.isValid()
				&& DEPARTMENT_NAME_PROPERTY.equals(filterFieldAssociationPath.getPropertyName())
				&& filterFieldAssociationPath.getPathDepth() == 0 && Department.class.isAssignableFrom(entityClass)) {
			// the name of the root department (site search):
			return new AssociationPath(DEPARTMENT_NAME_L10N_KEY_PROPERTY);
		} else if (filterFieldAssociationPath != null && filterFieldAssociationPath.isValid()
				&& DEPARTMENT_NAME_PROPERTY.equals(filterFieldAssociationPath.getPropertyName())
				&& filterFieldAssociationPath.getPathDepth() > 0) {
			AssociationPath parentPath = filterFieldAssociationPath.dropLast();
			if (parentPath.isValid()) {
				aliasPropertyName(entityClass, parentPath, entityName, explicitJoinsMap, propertyClassMap);
				Class parentClass = propertyClassMap.get(parentPath.getFullQualifiedPropertyName());
				if (parentClass != null && Department.class.equals(parentClass)) {
					return parentPath.append(DEPARTMENT_NAME_L10N_KEY_PROPERTY);
				}
			}
		}
		return filterFieldAssociationPath;
	}

	/**
	 * Leaves out the joins of a record which are needed for its ID only, as the record that refers to it has the ID already. This also counts for a record that is only the way to
	 * its collection, for example the value of an inquiry with its selected items: a subquery finds the items then. PostgreSQL joins in the order of the statement, and reads all of
	 * the values if there are many inquiry values to find.
	 */
	private static StringBuilder leaveOutJoins(StringBuilder hqlWhereClause, HashMap<String, AssociationPath> explicitJoinsMap, Class rootEntityClass, SessionFactory sessionFactory) {
		ArrayList<AssociationPath> joins = new ArrayList<AssociationPath>(explicitJoinsMap.values());
		// the last one first, as it can be all that needs the one before:
		Collections.sort(joins, new JoinComparator().reversed());
		for (AssociationPath join : joins) {
			if (!(getPropertyType(rootEntityClass, join.dropFirst(), sessionFactory) instanceof ManyToOneType)) {
				continue;
			}
			String whereClause = hqlWhereClause.toString();
			ArrayList<AssociationPath> itemJoins = getItemJoins(whereClause, join, explicitJoinsMap, rootEntityClass, sessionFactory);
			if (itemJoins == null) {
				continue;
			}
			String foreignKey = "fk(" + join.getAliasedPathString() + ")";
			String alias = HQL_ALIAS_START + Pattern.quote(join.getJoinAlias());
			for (AssociationPath itemJoin : itemJoins) {
				whereClause = whereClause.replaceAll(HQL_ALIAS_START + Pattern.quote(itemJoin.getJoinAlias()) + ITEM_ID_REGEXP,
						Matcher.quoteReplacement(getItemsHql("exists (select 1", "Boolean", rootEntityClass, itemJoin.dropFirst(), foreignKey, true, sessionFactory)).replace("\\$1", "$1"));
			}
			Matcher collectionMatcher = Pattern.compile("\\bsize\\(" + alias + "\\.(\\w+)\\)|" + alias + "\\.(\\w+) is (not )?empty\\b").matcher(whereClause);
			whereClause = collectionMatcher.replaceAll(collection -> {
				boolean size = collection.group(1) != null;
				return Matcher.quoteReplacement(getItemsHql(size ? "(select count(*)" : collection.group(3) != null ? "exists (select 1" : "not exists (select 1",
						size ? "Long" : "Boolean", rootEntityClass, join.dropFirst().append(collection.group(size ? 1 : 2)), foreignKey, false, sessionFactory));
			});
			whereClause = whereClause.replaceAll(alias + "\\.id\\b(?!\\.)", Matcher.quoteReplacement(foreignKey));
			if (countAlias(whereClause, join) == 0) {
				hqlWhereClause = new StringBuilder(whereClause);
				explicitJoinsMap.values().remove(join);
				explicitJoinsMap.values().removeAll(itemJoins);
			}
		}
		return hqlWhereClause;
	}

	/**
	 * The items of a collection by the ID of its owner. HQL has only the way over the record of the owner, so this is SQL, with the names of the mapping.
	 * @param type of the result, which Hibernate cannot know. PostgreSQL ignores the cast
	 * @param byItemId with the condition on the ID of the item, whose operator is $1
	 */
	private static String getItemsHql(String select, String type, Class rootEntityClass, AssociationPath collectionPath, String ownerId, boolean byItemId,
			SessionFactory sessionFactory) {
		String role = ((CollectionType) getPropertyType(rootEntityClass, collectionPath, sessionFactory)).getRole();
		AbstractCollectionPersister collection = (AbstractCollectionPersister) sessionFactory.unwrap(SessionFactoryImplementor.class).getMappingMetamodel()
				.getCollectionDescriptor(role);
		return "cast(sql('" + select + " from " + collection.getTableName() + " _i where _i." + collection.getKeyColumnNames()[0] + " = ?"
				+ (byItemId ? " and _i." + collection.getElementColumnNames()[0] + " $1 ?" : "") + ")', " + ownerId + (byItemId ? ", ?" : "") + ") as " + type + ")";
	}

	/**
	 * The joined collections of a record, if a subquery can replace each: a condition on the ID of the item is all there is. Two conditions are for the same item.
	 * @return null if not
	 */
	private static ArrayList<AssociationPath> getItemJoins(String whereClause, AssociationPath join, HashMap<String, AssociationPath> explicitJoinsMap, Class rootEntityClass,
			SessionFactory sessionFactory) {
		ArrayList<AssociationPath> itemJoins = getJoinsOf(join, explicitJoinsMap);
		for (AssociationPath itemJoin : itemJoins) {
			if (!getPropertyType(rootEntityClass, itemJoin.dropFirst(), sessionFactory).isCollectionType() || !getJoinsOf(itemJoin, explicitJoinsMap).isEmpty()
					|| countAlias(whereClause, itemJoin) != 1
					|| !Pattern.compile(HQL_ALIAS_START + Pattern.quote(itemJoin.getJoinAlias()) + ITEM_ID_REGEXP).matcher(whereClause).find()) {
				return null;
			}
		}
		return itemJoins;
	}

	private static ArrayList<AssociationPath> getJoinsOf(AssociationPath join, HashMap<String, AssociationPath> explicitJoinsMap) {
		ArrayList<AssociationPath> result = new ArrayList<AssociationPath>();
		for (AssociationPath otherJoin : explicitJoinsMap.values()) {
			if (otherJoin.getAliasedPathString().startsWith(join.getJoinAlias() + HQL_ASSOCIATION_PATH_SEPARATOR)) {
				result.add(otherJoin);
			}
		}
		return result;
	}

	private static long countAlias(String hql, AssociationPath join) {
		return Pattern.compile(HQL_ALIAS_START + Pattern.quote(join.getJoinAlias()) + "\\b").matcher(hql).results().count();
	}

	private static void appendJoins(StringBuilder statement, HashMap<String, AssociationPath> explicitJoinsMap) {
		ArrayList<AssociationPath> joins = new ArrayList<AssociationPath>(explicitJoinsMap.values());
		Collections.sort(joins, new JoinComparator());
		Iterator<AssociationPath> it = joins.iterator();
		while (it.hasNext()) {
			AssociationPath join = it.next();
			StringBuilder joinSb = new StringBuilder(" left join ");
			joinSb.append(join.getAliasedPathString());
			joinSb.append(" as ");
			joinSb.append(join.getJoinAlias());
			statement.append(joinSb);
		}
	}

	private static void appendSelectHelper(StringBuilder setOperationExpression, int selectCount) {
		setOperationExpression.append(CommonUtil.getSetOperationExpressionSelectLabel(selectCount));
	}

	private static Object appendStaticCriterionTerms(StringBuilder hqlTerm,
			AssociationPath propertyNameAssociationPath, ArrayList<QueryParameterValue> queryValues, Class rootEntityClass, String rootEntityName,
			HashMap<String, AssociationPath> explicitJoinsMap, HashMap<String, Class> propertyClassMap) {
		String propertyPath = propertyNameAssociationPath.getPathString();
		if (FIXED_CRITERION_TERMS_MAP.containsKey(propertyPath)) {
			StringBuilder newTerm = new StringBuilder("((");
			newTerm.append(hqlTerm);
			newTerm.append(") and (");
			Iterator<StaticCriterionTerm> it = FIXED_CRITERION_TERMS_MAP.get(propertyPath).iterator();
			while (it.hasNext()) {
				StaticCriterionTerm term = it.next();
				newTerm.append("(");
				newTerm.append(term.getTerm(rootEntityClass, rootEntityName, explicitJoinsMap, propertyClassMap));
				newTerm.append(")");
				queryValues.addAll(term.getValues());
				if (it.hasNext()) {
					newTerm.append(" and ");
				}
			}
			newTerm.append("))");
			return newTerm;
		}
		return hqlTerm;
	}

	private static final class AlternativeFilterRef {

		private String orPropertyName;
		private Class orPropertyClass;
	}

	private static AlternativeFilterRef applyAlternativeFilter(StringBuilder orHqlWhereClause, ArrayList<QueryParameterValue> orQueryValues, Class entityClass,
			String entityName, AssociationPath filterFieldAssociationPath, String value, String timeZone, HashMap<String, AssociationPath> explicitJoinsMap,
			HashMap<String, Class> propertyClassMap) throws Exception {
		AlternativeFilterRef result = new AlternativeFilterRef();
		Class pathClass = propertyClassMap.get(filterFieldAssociationPath.getPathString());
		if (pathClass == null && filterFieldAssociationPath.getPathDepth() == 1 && entityName.equals(filterFieldAssociationPath.getPathElement(0))) {
			// properties of the root entity have no path class; the root is the generated implementation (e.g. DepartmentImpl) of the entity:
			pathClass = entityClass.getSuperclass() != null && entityClass.getSimpleName().equals(entityClass.getSuperclass().getSimpleName() + "Impl")
					? entityClass.getSuperclass()
					: entityClass;
		}
		if (pathClass != null) {
			String[] altFilterArr = ALTERNATIVE_FILTER_MAP.get(pathClass.getSimpleName() + AssociationPath.ASSOCIATION_PATH_SEPARATOR
					+ filterFieldAssociationPath.getPropertyName());
			if (altFilterArr != null && altFilterArr.length > 0) {
				for (int i = altFilterArr.length - 1; i >= 0; i--) {
					String altFilter = altFilterArr[i];
					if (ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS.equals(altFilter) || ALTERNATIVE_FILTER_LAST_NAME_VARIANTS.equals(altFilter)) {
						String normalizedPropertyName = ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS.equals(altFilter) ? "firstNameNormalized" : "lastNameNormalized";
						String normalizedHashPropertyName = ALTERNATIVE_FILTER_FIRST_NAME_VARIANTS.equals(altFilter) ? "firstNameNormalizedHash"
								: "lastNameNormalizedHash";
						if ("ProbandContactParticulars".equals(pathClass.getSimpleName())) {
							if (Settings.getBoolean(SettingCodes.HASH_FOR_SEARCH, Bundle.SETTINGS, DefaultSettings.HASH_FOR_SEARCH)) {
								AssociationPath variantPath = new AssociationPath(
										filterFieldAssociationPath.getPathString() + AssociationPath.ASSOCIATION_PATH_SEPARATOR + normalizedHashPropertyName);
								String variantPropertyName = aliasPropertyName(entityClass, variantPath, entityName, explicitJoinsMap, propertyClassMap);
								StringBuilder variantHql = new StringBuilder();
								ArrayList<QueryParameterValue> variantQueryValues = new ArrayList<QueryParameterValue>();
								appendNormalizedHashVariantsOr(variantHql, variantQueryValues, variantPropertyName,
										getSearchHashColumn(entityClass, entityName, variantPath, propertyClassMap),
										CommonUtil.getOrganisationNameVariants(value).iterator());
								if (variantHql.length() > 0) {
									if (orHqlWhereClause.length() > 0) {
										orHqlWhereClause.append(" or ");
									}
									orHqlWhereClause.append(variantHql);
									orQueryValues.addAll(variantQueryValues);
								}
							}
						} else if ("PersonContactParticulars".equals(pathClass.getSimpleName())) {
							AssociationPath variantPath = new AssociationPath(
									filterFieldAssociationPath.getPathString() + AssociationPath.ASSOCIATION_PATH_SEPARATOR + normalizedPropertyName);
							String variantPropertyName = aliasPropertyName(entityClass, variantPath, entityName, explicitJoinsMap, propertyClassMap);
							StringBuilder variantHql = new StringBuilder();
							ArrayList<QueryParameterValue> variantQueryValues = new ArrayList<QueryParameterValue>();
							appendStringEqVariantsOr(variantHql, variantQueryValues, variantPropertyName,
									CommonUtil.getOrganisationNameVariants(value).iterator());
							if (variantHql.length() > 0) {
								if (orHqlWhereClause.length() > 0) {
									orHqlWhereClause.append(" or ");
								}
								orHqlWhereClause.append(variantHql);
								orQueryValues.addAll(variantQueryValues);
							}
						}
					} else if (ALTERNATIVE_FILTER_ALIAS_VARIANTS.equals(altFilter)) {
						AssociationPath variantPath = new AssociationPath(
								filterFieldAssociationPath.getPathString() + AssociationPath.ASSOCIATION_PATH_SEPARATOR + "aliasNormalized");
						String variantPropertyName = aliasPropertyName(entityClass, variantPath, entityName, explicitJoinsMap, propertyClassMap);
						StringBuilder variantHql = new StringBuilder();
						ArrayList<QueryParameterValue> variantQueryValues = new ArrayList<QueryParameterValue>();
						appendStringEqVariantsOr(variantHql, variantQueryValues, variantPropertyName, CommonUtil.getAliasVariants(value).iterator());
						if (variantHql.length() > 0) {
							if (orHqlWhereClause.length() > 0) {
								orHqlWhereClause.append(" or ");
							}
							orHqlWhereClause.append(variantHql);
							orQueryValues.addAll(variantQueryValues);
						}
					} else if (ALTERNATIVE_FILTER_DEPARTMENT_NAME.equals(altFilter)) {
						AssociationPath variantPath = new AssociationPath(
								filterFieldAssociationPath.getPathString() + AssociationPath.ASSOCIATION_PATH_SEPARATOR + DEPARTMENT_NAME_L10N_KEY_PROPERTY);
						String variantPropertyName = aliasPropertyName(entityClass, variantPath, entityName, explicitJoinsMap, propertyClassMap);
						Collection<String> matchingKeys = L10nUtil.getMatchingDepartmentNameL10nKeys(value);
						if (matchingKeys != null && matchingKeys.size() > 0) {
							if (orHqlWhereClause.length() > 0) {
								orHqlWhereClause.append(" or ");
							}
							orHqlWhereClause.append(variantPropertyName);
							orHqlWhereClause.append(" in (");
							boolean first = true;
							Iterator<String> matchingKeyIt = matchingKeys.iterator();
							while (matchingKeyIt.hasNext()) {
								if (first) {
									first = false;
								} else {
									orHqlWhereClause.append(", ");
								}
								orHqlWhereClause.append("?");
								orQueryValues.add(new QueryParameterValue(String.class, matchingKeyIt.next()));
							}
							orHqlWhereClause.append(")");
						}
					} else {
						AssociationPath altFilterFieldAssociationPath = new AssociationPath(
								filterFieldAssociationPath.getPathString() + AssociationPath.ASSOCIATION_PATH_SEPARATOR + altFilter);
						result.orPropertyName = aliasPropertyName(entityClass, altFilterFieldAssociationPath, entityName, explicitJoinsMap, propertyClassMap);
						result.orPropertyClass = propertyClassMap.get(altFilterFieldAssociationPath.getFullQualifiedPropertyName());
					}
				}
			}
		}
		return result;
	}

	/**
	 * The argument of a criterion restriction from its criterion property (restrictionArgument1, 2, ... by the position
	 * CommonUtil.getCriterionRestrictionArguments gives).
	 */
	private static String getRestrictionArgument(CriterionProperty property, org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction,
			CriterionRestrictionArgument kind) {
		CriterionRestrictionArgument[] arguments = CommonUtil.getCriterionRestrictionArguments(restriction);
		String argument = null;
		for (int i = 0; i < arguments.length; i++) {
			if (kind.equals(arguments[i])) {
				switch (i) {
					case 0:
						argument = property.getRestrictionArgument1();
						break;
					case 1:
						argument = property.getRestrictionArgument2();
						break;
					default:
						break;
				}
				break;
			}
		}
		if (CommonUtil.isEmptyString(argument)) {
			// master data without the argument:
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_CRITERION_RESTRICTION,
					DefaultMessages.UNSUPPORTED_CRITERION_RESTRICTION, new Object[] { restriction.toString() }));
		}
		return argument;
	}

	// matches false: the property does not match (a null property neither matches nor does not match)
	private static boolean appendRegexHql(StringBuilder hqlTerm, ArrayList<QueryParameterValue> queryValues, String function, String propertyName, String regex,
			boolean matches) {
		hqlTerm.append(function);
		hqlTerm.append("(");
		hqlTerm.append(propertyName);
		hqlTerm.append(", ?) = ?");
		queryValues.add(new QueryParameterValue(regex));
		queryValues.add(new QueryParameterValue(matches));
		return true;
	}

	/**
	 * A text property matching the regular expression a regex format gives for a column: the column value is escaped for
	 * the regular expression in SQL and put in place of {0}.
	 */
	private static void appendColumnRegexHql(StringBuilder hqlTerm, ArrayList<QueryParameterValue> queryValues, String textPropertyName, String columnPropertyName,
			String regexFormat) {
		String[] parts = CommonUtil.splitRegexFormat(regexFormat);
		hqlTerm.append("textregexeq(");
		hqlTerm.append(textPropertyName);
		hqlTerm.append(", ");
		for (int i = 0; i < parts.length; i++) {
			if (i > 0) {
				hqlTerm.append(" || regexp_replace(");
				hqlTerm.append(columnPropertyName);
				hqlTerm.append(", ?, ?, 'g') || ");
				queryValues.add(new QueryParameterValue(CommonUtil.REGEX_META_CHARS_PATTERN));
				queryValues.add(new QueryParameterValue(CommonUtil.REGEX_META_CHARS_REPLACEMENT));
			}
			hqlTerm.append("?");
			queryValues.add(new QueryParameterValue(parts[i]));
		}
		hqlTerm.append(") = ?");
		queryValues.add(new QueryParameterValue(true));
	}

	private static void appendOptionalEqHql(StringBuilder hqlTerm, ArrayList<QueryParameterValue> queryValues, String propertyName, String value) {
		if (!CommonUtil.isEmptyString(value)) {
			hqlTerm.append(" and ");
			hqlTerm.append(propertyName);
			hqlTerm.append(" = ?");
			queryValues.add(new QueryParameterValue(value.trim()));
		}
	}

	/**
	 * The search hash a path names, null if its property is none.
	 */
	private static SearchHashColumn getSearchHashColumn(Class entityClass, String rootEntityName, AssociationPath path, HashMap<String, Class> propertyClassMap) {
		if (!byte[].class.equals(propertyClassMap.get(path.getFullQualifiedPropertyName()))) {
			return null;
		}
		boolean root = path.getPathDepth() == 0 || (path.getPathDepth() == 1 && rootEntityName.equals(path.getPathElement(0)));
		return SearchHashColumn.fromProperty(root ? entityClass : propertyClassMap.get(path.getPathString()), path.getPropertyName());
	}

	private static void appendHashForSearchHql(StringBuilder hqlWhereClause, ArrayList<QueryParameterValue> queryValues, String propertyName, SearchHashColumn hashColumn,
			CriterionValueType valueType, CriterionInstantVO criterion, String condition) {
		hqlWhereClause.append("hashlocate(?, ?, ");
		hqlWhereClause.append(propertyName);
		hqlWhereClause.append(") ");
		hqlWhereClause.append(condition);
		// each row is searched for the token of its format:
		queryValues.add(new QueryParameterValue(hashColumn, true, valueType, criterion));
		queryValues.add(new QueryParameterValue(hashColumn, false, valueType, criterion));
	}

	private static boolean appendHashForSearchContainsHql(StringBuilder hqlWhereClause, ArrayList<QueryParameterValue> queryValues, String propertyName,
			SearchHashColumn hashColumn, String text) throws Exception {
		if (CommonUtil.isEmptyString(text)) {
			return false;
		}
		CriterionInstantVO criterion = new CriterionInstantVO();
		criterion.setStringValue(text);
		appendHashForSearchHql(hqlWhereClause, queryValues, propertyName, hashColumn, CriterionValueType.STRING_HASH, criterion, "> 0");
		return true;
	}

	/** EQ: the token of the whole value is stored as the leading block — match prefix only. */
	private static boolean appendHashForSearchEqHql(StringBuilder hqlWhereClause, ArrayList<QueryParameterValue> queryValues, String propertyName,
			SearchHashColumn hashColumn, CriterionValueType valueType, CriterionInstantVO criterion) {
		appendHashForSearchHql(hqlWhereClause, queryValues, propertyName, hashColumn, valueType, criterion, "= 1");
		return true;
	}

	/**
	 * Alias of the left-joined entity that holds the property of a criterion (the join of proband.personParticulars for
	 * proband.personParticulars.alias), or null if the root entity holds it. For an id (inventory.parent.id), the association
	 * itself is what can be missing, so the entity holding the association is returned.
	 */
	private static String getJoinedOwnerAlias(AssociationPath propertyPath, HashMap<String, AssociationPath> explicitJoins) {
		int ownerDepth = propertyPath.getPathDepth();
		if (ID_PROPERTY_NAME.equals(propertyPath.getPropertyName())) {
			ownerDepth--;
		}
		if (ownerDepth > 1) {
			AssociationPath join = explicitJoins.get(propertyPath.getPathString(ownerDepth));
			if (join != null) {
				return join.getJoinAlias();
			}
		}
		return null;
	}

	/**
	 * Appends a term that can be true for a null property value. Every association of a criterion path is left-joined,
	 * so a record without the associated entity (an animal proband for proband.personParticulars, a staff member without status entries)
	 * also yields null. The term therefore only holds if the entity holding the property exists.
	 */
	private static void appendNullMatchingHql(StringBuilder hqlTerm, String ownerAlias, String term) {
		if (ownerAlias != null) {
			hqlTerm.append("(");
			hqlTerm.append(ownerAlias);
			hqlTerm.append(".id is not null and ");
			hqlTerm.append(term);
			hqlTerm.append(")");
		} else {
			hqlTerm.append(term);
		}
	}

	/**
	 * LENGTH_*: number of characters of a text property, with null counting as length 0 like an empty text
	 * (if the entity holding the property exists).
	 */
	private static boolean appendLengthHql(StringBuilder hqlWhereClause, ArrayList<QueryParameterValue> queryValues, String propertyName, String ownerAlias, String operator,
			CriterionProperty property, CriterionInstantVO criterion) {
		if (!CriterionValueType.STRING.equals(property.getValueType())) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_CRITERION_RESTRICTION,
					DefaultMessages.UNSUPPORTED_CRITERION_RESTRICTION, new Object[] { "length " + operator }));
		}
		String text = criterion.getStringValue() != null ? criterion.getStringValue().trim() : "";
		long length;
		try {
			length = Long.parseLong(text);
		} catch (NumberFormatException e) {
			length = -1l;
		}
		if (length < 0l) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.INVALID_CRITERION_LENGTH,
					DefaultMessages.INVALID_CRITERION_LENGTH, new Object[] { text }));
		}
		appendNullMatchingHql(hqlWhereClause, ownerAlias, "coalesce(length(" + propertyName + "), 0) " + operator + " ?");
		queryValues.add(new QueryParameterValue(length));
		return true;
	}

	private static boolean appendHashForSearchVariantsContainsHql(StringBuilder hqlWhereClause, ArrayList<QueryParameterValue> queryValues, String propertyName,
			SearchHashColumn hashColumn, String text) throws Exception {
		List<String> variants = CryptoUtil.getHashForSearchFilterTextVariants(text);
		if (variants.isEmpty()) {
			return false;
		}
		if (variants.size() == 1) {
			return appendHashForSearchContainsHql(hqlWhereClause, queryValues, propertyName, hashColumn, variants.get(0));
		}
		hqlWhereClause.append("(");
		boolean added = false;
		for (int i = 0; i < variants.size(); i++) {
			if (i > 0) {
				hqlWhereClause.append(" or ");
			}
			if (appendHashForSearchContainsHql(hqlWhereClause, queryValues, propertyName, hashColumn, variants.get(i))) {
				added = true;
			}
		}
		hqlWhereClause.append(")");
		return added;
	}

	private static void appendNormalizedHashVariantsOr(StringBuilder hqlWhereClause, ArrayList<QueryParameterValue> queryValues, String propertyName,
			SearchHashColumn hashColumn, Iterator<String[]> variantsIt) throws Exception {
		boolean first = true;
		while (variantsIt.hasNext()) {
			String variant = variantsIt.next()[0];
			if (!CommonUtil.isEmptyString(variant)) {
				hqlWhereClause.append(first ? "(" : " or ");
				appendHashForSearchVariantsContainsHql(hqlWhereClause, queryValues, propertyName, hashColumn, variant);
				first = false;
			}
		}
		if (!first) {
			hqlWhereClause.append(")");
		}
	}

	private static void appendStringEqVariantsOr(StringBuilder hqlWhereClause, ArrayList<QueryParameterValue> queryValues, String propertyName,
			Iterator<String[]> variantsIt) {
		if (variantsIt.hasNext()) {
			hqlWhereClause.append("(");
			boolean first = true;
			while (variantsIt.hasNext()) {
				if (!first) {
					hqlWhereClause.append(" or ");
				}
				hqlWhereClause.append(propertyName);
				hqlWhereClause.append(" = ?");
				queryValues.add(new QueryParameterValue(String.class, variantsIt.next()[0]));
				first = false;
			}
			hqlWhereClause.append(")");
		}
	}

	/**
	 * The type of a property to filter by: java.sql.Time for a time of day. The entities have java.util.Date for dates and times, and so has the Hibernate type, only the
	 * column of the mapping tells them apart.
	 */
	private static Class getFilterPropertyClass(Class entityClass, String rootEntityName, AssociationPath path, HashMap<String, Class> propertyClassMap) {
		Class propertyClass = propertyClassMap.get(path.getFullQualifiedPropertyName());
		if (!Date.class.equals(propertyClass)) {
			return propertyClass;
		}
		boolean root = path.getPathDepth() == 1 && rootEntityName.equals(path.getPathElement(0));
		Class ownerClass = root ? entityClass : propertyClassMap.get(path.getPathString());
		Metadata metadata = CoreUtil.getApplicationContext().getBean("&sessionFactory", SessionFactoryBean.class).getMetadata();
		PersistentClass owner = metadata.getEntityBinding(ownerClass.getName());
		if (owner == null) {
			// the type of an association is the entity, mapped is its implementation:
			owner = metadata.getEntityBinding(ownerClass.getName() + "Impl");
		}
		Column column = owner.getProperty(path.getPropertyName()).getColumns().get(0);
		return column.getSqlType().toUpperCase(Locale.ROOT).startsWith("TIME ") ? Time.class : propertyClass;
	}

	private static void applyFilter(StringBuilder hqlWhereClause, ArrayList<QueryParameterValue> queryValues, String propertyName, Class propertyClass, String value,
			String orPropertyName, Class orPropertyClass, String timeZone) throws Exception {
		applyFilter(hqlWhereClause, queryValues, propertyName, propertyClass, null, value, orPropertyName, orPropertyClass, timeZone, null, null);
	}

	private static void applyFilter(StringBuilder hqlWhereClause, ArrayList<QueryParameterValue> queryValues, String propertyName, Class propertyClass,
			SearchHashColumn hashColumn, String value, String orPropertyName, Class orPropertyClass, String timeZone, StringBuilder orHqlWhereClause,
			ArrayList<QueryParameterValue> orQueryValues) throws Exception {
		boolean hasOr = !CommonUtil.isEmptyString(orPropertyName) || (orHqlWhereClause != null && orHqlWhereClause.length() > 0);
		if (hasOr) {
			hqlWhereClause.append("(");
		}
		if (propertyClass.equals(String.class)) {
			hqlWhereClause.append("lower(");
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(") like concat(concat('%',lower(?)),'%') " + LIKE_ESCAPE);
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(Long.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(java.lang.Long.TYPE)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(Integer.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(java.lang.Integer.TYPE)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(Boolean.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(java.lang.Boolean.TYPE)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(Float.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(java.lang.Float.TYPE)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(Double.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(java.lang.Double.TYPE)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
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
				;
				hqlWhereClause.append("(");
				hqlWhereClause.append(propertyName);
				hqlWhereClause.append(" >= ? and ");
				hqlWhereClause.append(propertyName);
				hqlWhereClause.append(" <= ?)");
				queryValues.add(new QueryParameterValue(propertyClass, CommonUtil.inputValueToString(from,
						CoreUtil.getUserContext().getDateFormat(),
						CoreUtil.getUserContext().getDecimalSeparator())));
				queryValues.add(new QueryParameterValue(propertyClass, CommonUtil.inputValueToString(to,
						CoreUtil.getUserContext().getDateFormat(),
						CoreUtil.getUserContext().getDecimalSeparator())));
			} catch (IllegalArgumentException e) {
				hqlWhereClause.append(propertyName);
				hqlWhereClause.append(" = ?");
				//if (!CommonUtil.isEmptyString(timeZone)) {
				//	date = CommonUtil.parseDate(value, CommonUtil.getInputDatePattern(CoreUtil.getUserContext().getDateFormat()), CommonUtil.timeZoneFromString(timeZone));
				//} else {
				date = CommonUtil.parseDate(value, CommonUtil.getInputDatePattern(CoreUtil.getUserContext().getDateFormat()));
				//}
				queryValues.add(new QueryParameterValue(propertyClass, CommonUtil.inputValueToString(date, CoreUtil.getUserContext().getDateFormat(),
						CoreUtil.getUserContext().getDecimalSeparator())));
			}
		} else if (propertyClass.equals(Timestamp.class)) {
			Date date, from, to;
			hqlWhereClause.append("(");
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" >= ? and ");
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" <= ?)");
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
			// not as text, which has no seconds:
			queryValues.add(new QueryParameterValue(CommonUtil.dateToTimestamp(from)));
			queryValues.add(new QueryParameterValue(CommonUtil.dateToTimestamp(to)));
		} else if (propertyClass.equals(Time.class)) {
			hqlWhereClause.append("(hour(");
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(") >= ? and hour(");
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(") <= ?)");
			Date time = CommonUtil.parseDate(value, CommonUtil.getInputTimePattern(CoreUtil.getUserContext().getDateFormat()));
			queryValues.add(new QueryParameterValue(Integer.class, Integer.toString(DateCalc.getHour(time))));
			queryValues.add(new QueryParameterValue(Integer.class, Integer.toString(DateCalc.getHour(time))));
		} else if (propertyClass.equals(VariablePeriod.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(AuthenticationType.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(OTPAuthenticatorType.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(Sex.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(RandomizationMode.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(DBModule.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(HyperlinkModule.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(JournalModule.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(FileModule.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(Color.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(InputFieldType.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(EventImportance.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(JobStatus.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(PaymentMethod.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (propertyClass.equals(VisitScheduleDateMode.class)) {
			hqlWhereClause.append(propertyName);
			hqlWhereClause.append(" = ?");
			queryValues.add(new QueryParameterValue(propertyClass, value));
		} else if (hashColumn != null) {
			CriterionInstantVO criterion = new CriterionInstantVO();
			hqlWhereClause.append("(");
			//BOOLEAN_HASH:
			criterion.setBooleanValue(new Boolean(value));
			appendHashForSearchEqHql(hqlWhereClause, queryValues, propertyName, hashColumn, CriterionValueType.BOOLEAN_HASH, criterion);
			//DATE_HASH:
			try {
				Date date = CommonUtil.parseDate(value, CommonUtil.getInputDatePattern(CoreUtil.getUserContext().getDateFormat())); //, CommonUtil.timeZoneFromString(timeZone));
				hqlWhereClause.append(" or ");
				criterion.setDateValue(date);
				appendHashForSearchEqHql(hqlWhereClause, queryValues, propertyName, hashColumn, CriterionValueType.DATE_HASH, criterion);
			} catch (IllegalArgumentException e) {
			}
			//TIME_HASH:
			try {
				Date time = CommonUtil.parseDate(value, CommonUtil.getInputTimePattern(CoreUtil.getUserContext().getDateFormat()));
				hqlWhereClause.append(" or ");
				criterion.setTimeValue(time);
				appendHashForSearchEqHql(hqlWhereClause, queryValues, propertyName, hashColumn, CriterionValueType.TIME_HASH, criterion);
			} catch (IllegalArgumentException e) {
			}
			//LONG_HASH:
			try {
				Long lng = new Long(value);
				hqlWhereClause.append(" or ");
				criterion.setLongValue(lng);
				appendHashForSearchEqHql(hqlWhereClause, queryValues, propertyName, hashColumn, CriterionValueType.LONG_HASH, criterion);
			} catch (NumberFormatException e) {
			}
			//FLOAT_HASH:
			Double flt = CommonUtil.parseDouble(value, CoreUtil.getUserContext().getDecimalSeparator());
			if (flt != null) {
				hqlWhereClause.append(" or ");
				criterion.setFloatValue(flt);
				appendHashForSearchEqHql(hqlWhereClause, queryValues, propertyName, hashColumn, CriterionValueType.FLOAT_HASH, criterion);
			}
			//STRING_HASH:
			if (!CommonUtil.isEmptyString(value)) {
				hqlWhereClause.append(" or ");
				appendHashForSearchVariantsContainsHql(hqlWhereClause, queryValues, propertyName, hashColumn, value);
			}
			//TIMESTAMP_HASH:
			try {
				Date date;
				if (!CommonUtil.isEmptyString(timeZone)) {
					date = CommonUtil.parseDate(value, CommonUtil.getInputDateTimePattern(CoreUtil.getUserContext().getDateFormat()), CommonUtil.timeZoneFromString(timeZone));
				} else {
					date = CommonUtil.parseDate(value, CommonUtil.getInputDateTimePattern(CoreUtil.getUserContext().getDateFormat()));
				}
				hqlWhereClause.append(" or ");
				criterion.setTimestampValue(date);
				appendHashForSearchEqHql(hqlWhereClause, queryValues, propertyName, hashColumn, CriterionValueType.TIMESTAMP_HASH, criterion);
			} catch (IllegalArgumentException e) {
			}
			hqlWhereClause.append(")");
		} else {
			// illegal type...
			throw new IllegalArgumentException(MessageFormat.format(CommonUtil.INPUT_TYPE_NOT_SUPPORTED, propertyClass.toString()));
		}
		if (hasOr) {
			hqlWhereClause.append(" or ");
			if (orHqlWhereClause != null && orHqlWhereClause.length() > 0) {
				hqlWhereClause.append(orHqlWhereClause);
				queryValues.addAll(orQueryValues);
				if (!CommonUtil.isEmptyString(orPropertyName)) {
					hqlWhereClause.append(" or ");
				}
			}
			if (!CommonUtil.isEmptyString(orPropertyName)) {
				applyFilter(hqlWhereClause, queryValues, orPropertyName, orPropertyClass, value, null, null, timeZone);
			}
			hqlWhereClause.append(")");
		}
	}

	public static HashMap<Long, CriterionProperty> createCriterionPropertyMap(
			DBModule module, CriterionPropertyDao criterionPropertyDao) {
		Collection<CriterionProperty> criterionProperties = criterionPropertyDao.findByModule(module);
		HashMap<Long, CriterionProperty> propertyMap = new HashMap<Long, CriterionProperty>(criterionProperties.size());
		Iterator<CriterionProperty> criterionPropertyIt = criterionProperties.iterator();
		while (criterionPropertyIt.hasNext()) {
			CriterionProperty criterionProperty = criterionPropertyIt.next();
			propertyMap.put(criterionProperty.getId(), criterionProperty);
		}
		return propertyMap;
	}

	public static HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> createCriterionRestrictionMap(
			CriterionRestrictionDao criterionRestrictionDao) {
		Collection<CriterionRestriction> criterionRestrictions = criterionRestrictionDao.loadAllSorted(0, 0);
		HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictionMap = new HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction>(
				criterionRestrictions.size());
		Iterator<CriterionRestriction> criterionRestrictionIt = criterionRestrictions.iterator();
		while (criterionRestrictionIt.hasNext()) {
			CriterionRestriction criterionRestriction = criterionRestrictionIt.next();
			restrictionMap.put(criterionRestriction.getId(), criterionRestriction.getRestriction());
		}
		return restrictionMap;
	}

	public static HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String> createCriterionRestrictionNameMap(
			CriterionRestrictionDao criterionRestrictionDao) {
		Collection<CriterionRestriction> criterionRestrictions = criterionRestrictionDao.loadAllSorted(0, 0);
		HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String> restrictionMap = new HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String>(
				criterionRestrictions.size());
		Iterator<CriterionRestriction> criterionRestrictionIt = criterionRestrictions.iterator();
		while (criterionRestrictionIt.hasNext()) {
			CriterionRestriction criterionRestriction = criterionRestrictionIt.next();
			restrictionMap.put(criterionRestriction.getRestriction(), L10nUtil.getCriterionRestrictionName(Locales.USER, criterionRestriction.getNameL10nKey()));
		}
		return restrictionMap;
	}

	public static HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie> createCriterionTieMap(
			CriterionTieDao criterionTieDao) {
		Collection<CriterionTie> criterionTies = criterionTieDao.loadAllSorted(0, 0);
		HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie> tieMap = new HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie>(criterionTies.size());
		Iterator<CriterionTie> criterionTieIt = criterionTies.iterator();
		while (criterionTieIt.hasNext()) {
			CriterionTie criterionTie = criterionTieIt.next();
			tieMap.put(criterionTie.getId(), criterionTie.getTie());
		}
		return tieMap;
	}

	public static HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, String> createCriterionTieNameMap(
			CriterionTieDao criterionTieDao) {
		Collection<CriterionTie> criterionTies = criterionTieDao.loadAllSorted(0, 0);
		HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, String> tieMap = new HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, String>(criterionTies.size());
		Iterator<CriterionTie> criterionTieIt = criterionTies.iterator();
		while (criterionTieIt.hasNext()) {
			CriterionTie criterionTie = criterionTieIt.next();
			tieMap.put(criterionTie.getTie(), L10nUtil.getCriterionTieName(Locales.USER, criterionTie.getNameL10nKey()));
		}
		return tieMap;
	}

	/**
	 * The sort field can come from outside (REST) and becomes a part of the HQL. So it has to be a property of the mapping: of the record, or of one it refers to. A collection on
	 * the way would list the record several times.
	 */
	private static void checkSortField(Class rootEntityClass, String sortField, SessionFactory sessionFactory) {
		AssociationPath path = new AssociationPath(sortField);
		for (AssociationPath property = path; property.isValid(); property = property.dropLast()) {
			Type type = getPropertyType(rootEntityClass, property, sessionFactory);
			if (type == null || type.isCollectionType()) {
				throw new MappingException("unknown property: " + sortField);
			}
		}
		if (!path.isValid()) {
			throw new MappingException("unknown property: " + sortField);
		}
	}

	/**
	 * The HQL order expression of a property of another record, null without such a record (a path in the "order by" alone is an inner join). Not a join either: the database joins in
	 * the order of the statement (join_collapse_limit = 1), so it would join all records before it looks at the result set.
	 */
	private static String getOtherRecordSortHql(Class rootEntityClass, String sortField, String alias, SessionFactory sessionFactory) {
		int index = sortField.indexOf('.');
		String property = sortField.substring(0, index);
		String entityName = ((EntityType) getPropertyType(rootEntityClass, new AssociationPath(property), sessionFactory)).getAssociatedEntityName();
		String value = "_sort" + sortField.substring(index);
		Type type = getPropertyType(rootEntityClass, new AssociationPath(sortField), sessionFactory);
		if (type instanceof ManyToOneType) {
			value = "fk(" + value + ")";
		} else if (type instanceof EntityType) {
			// the other side has the foreign key
			value += ".id";
		}
		return "(select " + value + " from " + entityName + " _sort where _sort.id = fk(" + alias + "." + property + "))";
	}

	/**
	 * @param path from the root entity, without its name
	 * @return null if the mapping has no such property
	 */
	private static Type getPropertyType(Class rootEntityClass, AssociationPath path, SessionFactory sessionFactory) {
		SessionFactoryImplementor factory = sessionFactory.unwrap(SessionFactoryImplementor.class);
		MappingMetamodelImplementor metamodel = factory.getMappingMetamodel();
		EntityPersister entity = metamodel.getEntityDescriptor(rootEntityClass);
		Type type = null;
		for (String property : path.getFullPath()) {
			type = null;
			if (entity != null) {
				int index = Arrays.asList(entity.getPropertyNames()).indexOf(property);
				type = property.equals(entity.getIdentifierPropertyName()) ? entity.getIdentifierType() : index >= 0 ? entity.getPropertyTypes()[index] : null;
			}
			Type elementType = type instanceof CollectionType ? ((CollectionType) type).getElementType(factory) : type;
			entity = elementType instanceof EntityType ? metamodel.getEntityDescriptor(((EntityType) elementType).getAssociatedEntityName()) : null;
		}
		return type;
	}

	public static Query createSearchQuery(CriteriaInstantVO criteriaInstantVO, DBModule module, PSFVO psf, SessionFactory sessionFactory,
			CriterionTieDao criterionTieDao, CriterionPropertyDao criterionPropertyDao, CriterionRestrictionDao criterionRestrictionDao) throws Exception {
		ArrayList<QueryParameterValue> queryValues = new ArrayList<QueryParameterValue>();
		HashMap<NamedParameterValues, Object> namedParameterValuesCache = new HashMap<NamedParameterValues, Object>();
		String idQuery = createHqlSetStatement(criteriaInstantVO, module, psf, sessionFactory, queryValues,
				createCriterionTieMap(criterionTieDao),
				createCriterionTieNameMap(criterionTieDao),
				createCriterionPropertyMap(module, criterionPropertyDao),
				createCriterionRestrictionMap(criterionRestrictionDao),
				null);
		Class rootEntityClass = getRootEntityClass(module);
		Session session = sessionFactory.getCurrentSession();
		if (psf != null && psf.getUpdateRowCount()) {
			psf.setRowCount(getRowCount(idQuery, queryValues, namedParameterValuesCache, session));
		}
		StringBuilder hqlQuery = new StringBuilder("select _root from ").append(rootEntityClass.getName()).append(" _root");
		String sortField = psf != null ? psf.getSortField() : null;
		// not the plain ID with set operations: for a page, PostgreSQL would read the records in the order of the index and look each up in the result set, until the page is full
		String idOrder = criteriaInstantVO != null && criteriaInstantVO.getSelectStatementCount() > 1 ? "_root.id + 0" : "_root.id";
		String orderBy;
		if (sortField != null && sortField.length() > 0) {
			String direction = psf.getSortOrder() ? " asc" : " desc";
			// a computed property of the site (after the count, which has no parameter of the sort), then by ID (many rows have the same value):
			String computedSortHql = getComputedDepartmentSortHql(rootEntityClass, sortField, "_root", queryValues);
			if (computedSortHql == null) {
				checkSortField(rootEntityClass, sortField, sessionFactory);
			}
			int path = sortField.lastIndexOf('.');
			if (computedSortHql != null) {
				orderBy = computedSortHql + direction + ", _root.id" + direction;
			} else if (path > 0 && !ID_PROPERTY_NAME.equals(sortField.substring(path + 1))) {
				orderBy = getOtherRecordSortHql(rootEntityClass, sortField, "_root", sessionFactory) + direction + ", _root.id";
			} else if (ID_PROPERTY_NAME.equals(sortField)) {
				orderBy = idOrder + direction;
			} else {
				orderBy = "_root." + sortField + direction + ", _root.id";
			}
		} else {
			orderBy = idOrder;
		}
		hqlQuery.append(" where _root.id in (").append(idQuery).append(") order by ").append(orderBy);
		Query query = session.createQuery(numberParameters(hqlQuery.toString()), rootEntityClass);
		if (psf != null) {
			if (psf.getFirst() != null) {
				query.setFirstResult(psf.getFirst());
			}
			if (psf.getPageSize() != null) {
				query.setMaxResults(psf.getPageSize());
			}
		}
		setQueryValues(query, queryValues, namedParameterValuesCache);
		return query;
	}

	private static Long getRowCount(String idQuery, ArrayList<QueryParameterValue> queryValues, HashMap<NamedParameterValues, Object> namedParameterValuesCache,
			Session session) throws Exception {
		Query<Long> countQuery = session.createQuery(numberParameters("select count(*) from (" + idQuery + ") resultset"), Long.class);
		setQueryValues(countQuery, queryValues, namedParameterValuesCache);
		return countQuery.uniqueResult();
	}

	private static String createHqlSelectStatement(ArrayList<CriterionInstantVO> sortedCriterions, DBModule module, PSFVO psf, SessionFactory sessionFactory,
			ArrayList<QueryParameterValue> queryValues,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie> tieMap,
			HashMap<Long, CriterionProperty> propertyMap,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictionMap) throws Exception {
		StringBuilder hqlStatement = new StringBuilder("select distinct "); // always distinct
		StringBuilder hqlWhereClause = new StringBuilder();
		StringBuilder hqlTerm;
		HashMap<String, AssociationPath> explicitJoinsMap = new HashMap<String, AssociationPath>();
		HashMap<String, Class> propertyClassMap = new HashMap<String, Class>();
		Class entityClass = getRootEntityClass(module);
		String entityClassName = entityClass.getCanonicalName();
		String entityName = ENTITY_NAMES.get(module);
		hqlStatement.append(entityName).append(".id as id from ").append(entityClassName).append(" as ").append(entityName);
		boolean whereAppended = false;
		if (sortedCriterions != null && sortedCriterions.size() > 0) {
			hqlWhereClause.append(" where (");
			whereAppended = true;
			for (int i = 0; i < sortedCriterions.size(); i++) {
				CriterionInstantVO criterion = sortedCriterions.get(i);
				if (criterion != null) {
					if (criterion.getTieId() != null) {
						org.phoenixctms.ctsms.enumeration.CriterionTie tie = tieMap.get(criterion.getTieId());
						switch (tie) {
							case AND:
								hqlWhereClause.append(" and ");
								break;
							case OR:
								hqlWhereClause.append(" or ");
								break;
							case LEFT_PARENTHESIS:
								hqlWhereClause.append("(");
								break;
							case RIGHT_PARENTHESIS:
								hqlWhereClause.append(")");
								break;
							default:
								// unimplemented tie
								throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_CRITERION_TIE, DefaultMessages.UNSUPPORTED_CRITERION_TIE,
										new Object[] { tie.toString() }));
						}
					}
					CriterionProperty property = null;
					if (criterion.getPropertyId() != null) {
						property = propertyMap.get(criterion.getPropertyId());
					}
					org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction = null;
					if (criterion.getRestrictionId() != null) {
						restriction = restrictionMap.get(criterion.getRestrictionId());
					}
					if (property != null && restriction != null) {
						AssociationPath propertyNameAssociationPath = new AssociationPath(property.getProperty());
						String propertyName = aliasPropertyName(entityClass, propertyNameAssociationPath, entityName, explicitJoinsMap, propertyClassMap);
						SearchHashColumn hashColumn = getSearchHashColumn(entityClass, entityName, propertyNameAssociationPath, propertyClassMap);
						String ownerAlias = getJoinedOwnerAlias(propertyNameAssociationPath, explicitJoinsMap);
						if (!CommonUtil.isEmptyString(criterion.getStringValue())) {
							String leaf = propertyNameAssociationPath.getPropertyName();
							if ("firstNameNormalized".equals(leaf) || "firstNameNormalizedHash".equals(leaf)) {
								criterion.setStringValue(CommonUtil.normalizeFirstName(criterion.getStringValue()));
							} else if ("lastNameNormalized".equals(leaf) || "lastNameNormalizedHash".equals(leaf)) {
								criterion.setStringValue(CommonUtil.normalizeLastName(criterion.getStringValue()));
							} else if ("organisationNameNormalized".equals(leaf)) {
								criterion.setStringValue(CommonUtil.normalizeOrganisationName(criterion.getStringValue()));
							} else if ("aliasNormalized".equals(leaf)) {
								criterion.setStringValue(CommonUtil.normalizeAlias(criterion.getStringValue()));
							}
						}
						String comparedHql = getComparedHql(propertyName, propertyClassMap.get(propertyNameAssociationPath.getFullQualifiedPropertyName()), property.getValueType(),
								criterion);
						hqlTerm = new StringBuilder();
						boolean queryValueAdded = false;
						switch (restriction) {
							case ID_EQ:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id = ?");
								break;
							case ID_NE:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id != ?");
								break;
							case EQ:
								if (hashColumn != null) {
									queryValueAdded = appendHashForSearchEqHql(hqlTerm, queryValues, propertyName, hashColumn, property.getValueType(), criterion);
								} else {
									hqlTerm.append(comparedHql);
									hqlTerm.append(" = ?");
								}
								break;
							case NE:
								if (hashColumn != null) {
									hqlTerm.append("not (");
									queryValueAdded = appendHashForSearchEqHql(hqlTerm, queryValues, propertyName, hashColumn, property.getValueType(), criterion);
									hqlTerm.append(")");
								} else {
									hqlTerm.append(comparedHql);
									hqlTerm.append(" != ?");
								}
								break;
							case GT:
								hqlTerm.append(comparedHql);
								hqlTerm.append(" > ?");
								break;
							case GE:
								hqlTerm.append(comparedHql);
								hqlTerm.append(" >= ?");
								break;
							case LT:
								hqlTerm.append(comparedHql);
								hqlTerm.append(" < ?");
								break;
							case LE:
								hqlTerm.append(comparedHql);
								hqlTerm.append(" <= ?");
								break;
							case LIKE:
								if (CriterionValueType.STRING_HASH.equals(property.getValueType())
										&& !CommonUtil.isEmptyString(criterion.getStringValue())) {
									queryValueAdded = appendHashForSearchContainsHql(hqlTerm, queryValues, propertyName, hashColumn, criterion.getStringValue());
								} else if (hashColumn != null) {
									queryValueAdded = appendHashForSearchEqHql(hqlTerm, queryValues, propertyName, hashColumn, property.getValueType(), criterion);
								} else {
									hqlTerm.append(comparedHql);
									hqlTerm.append(" like ? " + LIKE_ESCAPE);
								}
								break;
							case ILIKE:
								if (CriterionValueType.STRING_HASH.equals(property.getValueType())
										&& !CommonUtil.isEmptyString(criterion.getStringValue())) {
									if (!CryptoUtil.isHashForSearchWordSubstringCaseInsensitive()) {
										throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_CRITERION_RESTRICTION,
												DefaultMessages.UNSUPPORTED_CRITERION_RESTRICTION, new Object[] { "ILIKE" }));
									}
									queryValueAdded = appendHashForSearchContainsHql(hqlTerm, queryValues, propertyName, hashColumn,
											criterion.getStringValue().toLowerCase());
								} else {
									hqlTerm.append("lower(");
									hqlTerm.append(comparedHql);
									hqlTerm.append(") like lower(?) " + LIKE_ESCAPE);
								}
								break;
							case NOT_LIKE:
								// like NE: a null property is not found
								if (CriterionValueType.STRING_HASH.equals(property.getValueType())
										&& !CommonUtil.isEmptyString(criterion.getStringValue())) {
									hqlTerm.append("not (");
									queryValueAdded = appendHashForSearchContainsHql(hqlTerm, queryValues, propertyName, hashColumn, criterion.getStringValue());
									hqlTerm.append(")");
								} else if (hashColumn != null) {
									hqlTerm.append("not (");
									queryValueAdded = appendHashForSearchEqHql(hqlTerm, queryValues, propertyName, hashColumn, property.getValueType(), criterion);
									hqlTerm.append(")");
								} else {
									hqlTerm.append(comparedHql);
									hqlTerm.append(" not like ? " + LIKE_ESCAPE);
								}
								break;
							case NOT_ILIKE:
								if (CriterionValueType.STRING_HASH.equals(property.getValueType())
										&& !CommonUtil.isEmptyString(criterion.getStringValue())) {
									if (!CryptoUtil.isHashForSearchWordSubstringCaseInsensitive()) {
										throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_CRITERION_RESTRICTION,
												DefaultMessages.UNSUPPORTED_CRITERION_RESTRICTION, new Object[] { "NOT_ILIKE" }));
									}
									hqlTerm.append("not (");
									queryValueAdded = appendHashForSearchContainsHql(hqlTerm, queryValues, propertyName, hashColumn,
											criterion.getStringValue().toLowerCase());
									hqlTerm.append(")");
								} else {
									hqlTerm.append("lower(");
									hqlTerm.append(comparedHql);
									hqlTerm.append(") not like lower(?) " + LIKE_ESCAPE);
								}
								break;
							case IS_EMPTY:
								hqlTerm.append(propertyName);
								hqlTerm.append(" is empty");
								break;
							case IS_NOT_EMPTY:
								hqlTerm.append(propertyName);
								hqlTerm.append(" is not empty");
								break;
							case IS_NULL:
								appendNullMatchingHql(hqlTerm, ownerAlias, propertyName + " is null");
								break;
							case IS_NOT_NULL:
								hqlTerm.append(propertyName);
								hqlTerm.append(" is not null");
								break;
							case SIZE_EQ:
								hqlTerm.append("size(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") = ?");
								break;
							case SIZE_NE:
								hqlTerm.append("size(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") != ?");
								break;
							case SIZE_GT:
								hqlTerm.append("size(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") > ?");
								break;
							case SIZE_GE:
								hqlTerm.append("size(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") >= ?");
								break;
							case SIZE_LT:
								hqlTerm.append("size(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") < ?");
								break;
							case SIZE_LE:
								hqlTerm.append("size(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") <= ?");
								break;
							case LENGTH_EQ:
								queryValueAdded = appendLengthHql(hqlTerm, queryValues, propertyName, ownerAlias, "=", property, criterion);
								break;
							case LENGTH_NE:
								queryValueAdded = appendLengthHql(hqlTerm, queryValues, propertyName, ownerAlias, "!=", property, criterion);
								break;
							case LENGTH_GT:
								queryValueAdded = appendLengthHql(hqlTerm, queryValues, propertyName, ownerAlias, ">", property, criterion);
								break;
							case LENGTH_GE:
								queryValueAdded = appendLengthHql(hqlTerm, queryValues, propertyName, ownerAlias, ">=", property, criterion);
								break;
							case LENGTH_LT:
								queryValueAdded = appendLengthHql(hqlTerm, queryValues, propertyName, ownerAlias, "<", property, criterion);
								break;
							case LENGTH_LE:
								queryValueAdded = appendLengthHql(hqlTerm, queryValues, propertyName, ownerAlias, "<=", property, criterion);
								break;
							case IS_GT_TODAY:
								hqlTerm.append(propertyName);
								hqlTerm.append(" > ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY));
								break;
							case IS_GE_TODAY:
								hqlTerm.append(propertyName);
								hqlTerm.append(" >= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY));
								break;
							case IS_EQ_TODAY:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY));
								break;
							case IS_NE_TODAY:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY));
								break;
							case IS_LT_TODAY:
								hqlTerm.append(propertyName);
								hqlTerm.append(" < ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY));
								break;
							case IS_LE_TODAY:
								hqlTerm.append(propertyName);
								hqlTerm.append(" <= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY));
								break;
							case IS_GT_NOW:
								hqlTerm.append(propertyName);
								hqlTerm.append(" > ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW));
								break;
							case IS_GE_NOW:
								hqlTerm.append(propertyName);
								hqlTerm.append(" >= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW));
								break;
							case IS_EQ_NOW:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW));
								break;
							case IS_NE_NOW:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW));
								break;
							case IS_LT_NOW:
								hqlTerm.append(propertyName);
								hqlTerm.append(" < ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW));
								break;
							case IS_LE_NOW:
								hqlTerm.append(propertyName);
								hqlTerm.append(" <= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW));
								break;
							case IS_GT_TODAY_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" > ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_GE_TODAY_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" >= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_EQ_TODAY_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_NE_TODAY_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_LT_TODAY_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" < ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_LE_TODAY_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" <= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_GT_NOW_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" > ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_GE_NOW_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" >= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_EQ_NOW_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_NE_NOW_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_LT_NOW_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" < ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_LE_NOW_PLUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" <= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_PLUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_GT_TODAY_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" > ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_GE_TODAY_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" >= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_EQ_TODAY_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_NE_TODAY_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_LT_TODAY_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" < ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_LE_TODAY_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" <= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.TODAY_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_GT_NOW_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" > ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_GE_NOW_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" >= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_EQ_NOW_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_NE_NOW_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_LT_NOW_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" < ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_LE_NOW_MINUS_PERIOD:
								hqlTerm.append(propertyName);
								hqlTerm.append(" <= ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.NOW_MINUS_VARIABLE_PERIOD, VariablePeriod.fromString(criterion
										.getStringValue())));
								break;
							case IS_EQ_CONTEXT_USER_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_USER_ID));
								break;
							case IS_NE_CONTEXT_USER_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_USER_ID));
								break;
							case IS_ID_EQ_CONTEXT_USER_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_USER_ID));
								break;
							case IS_ID_NE_CONTEXT_USER_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_USER_ID));
								break;
							case IS_EQ_CONTEXT_USER_DEPARTMENT_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_USER_DEPARTMENT_ID));
								break;
							case IS_NE_CONTEXT_USER_DEPARTMENT_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_USER_DEPARTMENT_ID));
								break;
							case IS_ID_EQ_CONTEXT_USER_DEPARTMENT_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_USER_DEPARTMENT_ID));
								break;
							case IS_ID_NE_CONTEXT_USER_DEPARTMENT_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_USER_DEPARTMENT_ID));
								break;
							case IS_EQ_CONTEXT_IDENTITY_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_IDENTITY_ID));
								break;
							case IS_NE_CONTEXT_IDENTITY_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_IDENTITY_ID));
								break;
							case IS_ID_EQ_CONTEXT_IDENTITY_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_IDENTITY_ID));
								break;
							case IS_ID_NE_CONTEXT_IDENTITY_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_IDENTITY_ID));
								break;
							case IS_EQ_CONTEXT_IDENTITY_DEPARTMENT_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(" = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_IDENTITY_DEPARTMENT_ID));
								break;
							case IS_NE_CONTEXT_IDENTITY_DEPARTMENT_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(" != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_IDENTITY_DEPARTMENT_ID));
								break;
							case IS_ID_EQ_CONTEXT_IDENTITY_DEPARTMENT_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id = ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_IDENTITY_DEPARTMENT_ID));
								break;
							case IS_ID_NE_CONTEXT_IDENTITY_DEPARTMENT_ID:
								hqlTerm.append(propertyName);
								hqlTerm.append(".id != ?");
								queryValueAdded = queryValues.add(new QueryParameterValue(QueryParameterValueType.CONTEXT_IDENTITY_DEPARTMENT_ID));
								break;
							case TRUE:
								hqlTerm.append("1 = 1"); // https://forum.hibernate.org/viewtopic.php?f=1&t=974534
								break;
							case HOUR_EQ:
								hqlTerm.append("hour(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") = ?");
								break;
							case HOUR_GE:
								hqlTerm.append("hour(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") >= ?");
								break;
							case HOUR_GT:
								hqlTerm.append("hour(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") > ?");
								break;
							case HOUR_LE:
								hqlTerm.append("hour(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") <= ?");
								break;
							case HOUR_LT:
								hqlTerm.append("hour(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") < ?");
								break;
							case HOUR_NE:
								hqlTerm.append("hour(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") != ?");
								break;
							case MINUTE_EQ:
								hqlTerm.append("minute(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") = ?");
								break;
							case MINUTE_GE:
								hqlTerm.append("minute(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") >= ?");
								break;
							case MINUTE_GT:
								hqlTerm.append("minute(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") > ?");
								break;
							case MINUTE_LE:
								hqlTerm.append("minute(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") <= ?");
								break;
							case MINUTE_LT:
								hqlTerm.append("minute(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") < ?");
								break;
							case MINUTE_NE:
								hqlTerm.append("minute(");
								hqlTerm.append(propertyName);
								hqlTerm.append(") != ?");
								break;
							case REGEX:
								queryValueAdded = appendRegexHql(hqlTerm, queryValues, "textregexeq", propertyName,
										MessageFormat.format(getRestrictionArgument(property, restriction, CriterionRestrictionArgument.REGEX_FORMAT),
												CommonUtil.quoteRegexLiteral(criterion.getStringValue())), true);
								break;
							case IREGEX:
								queryValueAdded = appendRegexHql(hqlTerm, queryValues, "texticregexeq", propertyName,
										MessageFormat.format(getRestrictionArgument(property, restriction, CriterionRestrictionArgument.REGEX_FORMAT),
												CommonUtil.quoteRegexLiteral(criterion.getStringValue())), true);
								break;
							case NOT_REGEX:
								queryValueAdded = appendRegexHql(hqlTerm, queryValues, "textregexeq", propertyName,
										MessageFormat.format(getRestrictionArgument(property, restriction, CriterionRestrictionArgument.REGEX_FORMAT),
												CommonUtil.quoteRegexLiteral(criterion.getStringValue())), false);
								break;
							case NOT_IREGEX:
								queryValueAdded = appendRegexHql(hqlTerm, queryValues, "texticregexeq", propertyName,
										MessageFormat.format(getRestrictionArgument(property, restriction, CriterionRestrictionArgument.REGEX_FORMAT),
												CommonUtil.quoteRegexLiteral(criterion.getStringValue())), false);
								break;
							case MATCHING_SIGNUP_SETTINGS:
								// a signup instance whose settings match the regular expression made from the property, optionally by its name:
								hqlTerm.append("exists (select _si.id from ");
								hqlTerm.append(SignupInstanceImpl.class.getCanonicalName());
								hqlTerm.append(" as _si where ");
								appendColumnRegexHql(hqlTerm, queryValues, "_si.settings", propertyName,
										getRestrictionArgument(property, restriction, CriterionRestrictionArgument.REGEX_FORMAT));
								appendOptionalEqHql(hqlTerm, queryValues, "_si.name", criterion.getStringValue());
								hqlTerm.append(")");
								queryValueAdded = true;
								break;
							case MATCHING_LOCALIZED_TEXTS:
								// the current (newest) text of a bundle (for all departments), of a locale or any, that matches:
								hqlTerm.append("exists (select _lt.id from ");
								hqlTerm.append(BundleTextImpl.class.getCanonicalName());
								hqlTerm.append(" as _lt where _lt.department.id is null and _lt.bundle = ? and ");
								queryValues.add(new QueryParameterValue(
										TextBundle.fromString(getRestrictionArgument(property, restriction, CriterionRestrictionArgument.L10N_BUNDLE)).name()));
								appendColumnRegexHql(hqlTerm, queryValues, "_lt.text", propertyName,
										getRestrictionArgument(property, restriction, CriterionRestrictionArgument.REGEX_FORMAT));
								appendOptionalEqHql(hqlTerm, queryValues, "_lt.locale", criterion.getStringValue());
								hqlTerm.append(" and _lt.version = (select max(_lv.version) from ");
								hqlTerm.append(BundleTextImpl.class.getCanonicalName());
								hqlTerm.append(" as _lv where _lv.department.id is null and _lv.bundle = _lt.bundle and _lv.locale = _lt.locale))");
								queryValueAdded = true;
								break;
							case MATCHING_TRIAL_ALIAS_FORMATS:
								// a trial whose proband alias format matches, optionally by its name:
								hqlTerm.append("exists (select _t.id from ");
								hqlTerm.append(TrialImpl.class.getCanonicalName());
								hqlTerm.append(" as _t where ");
								appendColumnRegexHql(hqlTerm, queryValues, "_t.probandAliasFormat", propertyName,
										getRestrictionArgument(property, restriction, CriterionRestrictionArgument.REGEX_FORMAT));
								appendOptionalEqHql(hqlTerm, queryValues, "_t.name", criterion.getStringValue());
								hqlTerm.append(")");
								queryValueAdded = true;
								break;
							default:
								// unimplemented restriction
								throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_CRITERION_RESTRICTION,
										DefaultMessages.UNSUPPORTED_CRITERION_RESTRICTION, new Object[] { restriction.toString() }));
						}
						if (!CommonUtil.isUnaryCriterionRestriction(restriction) && !queryValueAdded) {
							queryValueAdded = queryValues.add(hashColumn != null ? new QueryParameterValue(hashColumn, false, property.getValueType(), criterion)
									: new QueryParameterValue(propertyNameAssociationPath.getFullQualifiedPropertyName(), property.getValueType(), criterion));
						}
						hqlWhereClause.append(appendStaticCriterionTerms(hqlTerm, propertyNameAssociationPath, queryValues,
								entityClass, entityName, explicitJoinsMap, propertyClassMap));
					}
				}
			}
			hqlWhereClause.append(")");
		}
		if (psf != null) {
			Map<String, String> filters = psf.getFilters();
			if (filters != null && filters.size() > 0) {
				boolean firstFilter = true;
				Iterator<Map.Entry<String, String>> filterIt = filters.entrySet().iterator();
				while (filterIt.hasNext()) {
					Map.Entry<String, String> filter = filterIt.next();
					AssociationPath filterFieldAssociationPath = new AssociationPath(filter.getKey());
					String jobFlagProperty = getComputedDepartmentProperty(entityClass, entityName, filterFieldAssociationPath);
					if (jobFlagProperty != null && DEPARTMENT_JOB_FLAG_PROPERTIES.containsKey(jobFlagProperty)) {
						// whether the site has a job of the site job type:
						if (firstFilter) {
							if (whereAppended) {
								hqlWhereClause.append(" and (");
							} else {
								hqlWhereClause.append(" where (");
								whereAppended = true;
							}
							firstFilter = false;
						} else {
							hqlWhereClause.append(" and ");
						}
						appendDepartmentJobFlagHql(hqlWhereClause, queryValues, entityName, jobFlagProperty, Boolean.parseBoolean(filter.getValue()));
						if (!filterIt.hasNext()) {
							hqlWhereClause.append(")");
						}
						continue;
					}
					filterFieldAssociationPath = rewriteDepartmentNameFilter(entityClass, entityName, filterFieldAssociationPath, explicitJoinsMap, propertyClassMap);
					String filterField = aliasPropertyName(entityClass, filterFieldAssociationPath, entityName, explicitJoinsMap, propertyClassMap);
					StringBuilder altOrHqlWhereClause = new StringBuilder();
					ArrayList<QueryParameterValue> altOrQueryValues = new ArrayList<QueryParameterValue>();
					AlternativeFilterRef altFilterRef = applyAlternativeFilter(altOrHqlWhereClause, altOrQueryValues, entityClass, entityName, filterFieldAssociationPath,
							filter.getValue(), psf.getFilterTimeZone(), explicitJoinsMap, propertyClassMap);
					if (firstFilter) {
						if (whereAppended) {
							hqlWhereClause.append(" and (");
						} else {
							hqlWhereClause.append(" where (");
							whereAppended = true;
						}
						firstFilter = false;
					} else {
						hqlWhereClause.append(" and ");
					}
					applyFilter(hqlWhereClause, queryValues, filterField, getFilterPropertyClass(entityClass, entityName, filterFieldAssociationPath, propertyClassMap),
							getSearchHashColumn(entityClass, entityName, filterFieldAssociationPath, propertyClassMap), filter.getValue(),
							altFilterRef.orPropertyName, altFilterRef.orPropertyClass, psf.getFilterTimeZone(), altOrHqlWhereClause, altOrQueryValues);
					if (!filterIt.hasNext()) {
						hqlWhereClause.append(")");
					}
				}
			}
		}
		hqlWhereClause = leaveOutJoins(hqlWhereClause, explicitJoinsMap, entityClass, sessionFactory);
		appendJoins(hqlStatement, explicitJoinsMap);
		hqlStatement.append(hqlWhereClause);
		return hqlStatement.toString();
	}

	private static String createHqlSetStatement(CriteriaInstantVO criteriaInstantVO,
			DBModule module, PSFVO psf, SessionFactory sessionFactory, ArrayList<QueryParameterValue> queryValues,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie> tieMap,
			HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, String> tieNameMap,
			HashMap<Long, CriterionProperty> propertyMap,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictionMap,
			HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String> restrictionNameMap) throws Exception {
		ArrayList<CriterionInstantVO> sortedCriterions = null;
		if (criteriaInstantVO != null) {
			Collection<CriterionInstantVO> criterions = criteriaInstantVO.getCriterions();
			if (criterions != null && criterions.size() > 0) {
				sortedCriterions = new ArrayList<CriterionInstantVO>(criterions);
				Collections.sort(sortedCriterions, new VOPositionComparator(false));
			}
		}
		ArrayList<String> hqlSetStatement = new ArrayList<String>();
		StringBuilder setOperationExpression = new StringBuilder();
		boolean createStatement = sessionFactory != null;
		int selectCount = CommonUtil.SET_OPERATION_EXPRESSION_FIRST_INDEX;
		int lastSetTieIndex = -1;
		if (sortedCriterions != null && sortedCriterions.size() > 0) {
			for (int i = 0; i < sortedCriterions.size(); i++) {
				CriterionInstantVO criterion = sortedCriterions.get(i);
				if (criterion != null) {
					if (criterion.getTieId() != null) {
						String sqlSetKeyWord = null;
						boolean isSetTie = false;
						org.phoenixctms.ctsms.enumeration.CriterionTie tie = tieMap.get(criterion.getTieId());
						switch (tie) {
							case EXCEPT:
							case INTERSECT:
							case UNION:
								isSetTie = true;
								sqlSetKeyWord = getSqlSetKeyWord(tie);
								break;
							case LEFT_PARENTHESIS:
							case RIGHT_PARENTHESIS:
								break;
							default:
								break;
						}
						if (isSetTie) {
							int offset = lastSetTieIndex + 1;
							int count = i - offset;
							int leftParenthesisCount = getCriterionTieCount(sortedCriterions, offset, count, org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS,
									tieMap);
							int rightParenthesisCount = getCriterionTieCount(sortedCriterions, offset, count, org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS,
									tieMap);
							if (leftParenthesisCount > rightParenthesisCount) {
								int balance = leftParenthesisCount - rightParenthesisCount;
								for (int j = 0; j < balance; j++) {
									if (createStatement) {
										hqlSetStatement.add("(");
									}
									setOperationExpression.append(getSetExpressionTieName(org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS, tieNameMap));
								}
								if (createStatement) {
									hqlSetStatement.add(createHqlSelectStatement(CoreUtil.getSubList(sortedCriterions, offset + balance, count - balance), module, psf,
											sessionFactory, queryValues, tieMap, propertyMap, restrictionMap));
								}
								appendSelectHelper(setOperationExpression, selectCount);
							} else if (leftParenthesisCount < rightParenthesisCount) {
								int balance = rightParenthesisCount - leftParenthesisCount;
								if (createStatement) {
									hqlSetStatement.add(createHqlSelectStatement(CoreUtil.getSubList(sortedCriterions, offset, count - balance), module, psf, sessionFactory,
											queryValues, tieMap, propertyMap, restrictionMap));
								}
								appendSelectHelper(setOperationExpression, selectCount);
								for (int j = 0; j < balance; j++) {
									if (createStatement) {
										hqlSetStatement.add(")");
									}
									setOperationExpression.append(getSetExpressionTieName(org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS, tieNameMap));
								}
							} else {
								if (createStatement) {
									hqlSetStatement.add(createHqlSelectStatement(CoreUtil.getSubList(sortedCriterions, offset, count), module, psf, sessionFactory, queryValues,
											tieMap, propertyMap, restrictionMap));
								}
								appendSelectHelper(setOperationExpression, selectCount);
							}
							setOperationExpression.append(" ");
							if (sqlSetKeyWord != null && sqlSetKeyWord.length() > 0) {
								if (createStatement) {
									hqlSetStatement.add(sqlSetKeyWord);
								}
								setOperationExpression.append(getSetExpressionTieName(tie, tieNameMap));
							} else {
								throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.SQL_SET_OPERATION_KEYWORD_UNDEFINED,
										DefaultMessages.SQL_SET_OPERATION_KEYWORD_UNDEFINED, new Object[] { tie.toString() }));
							}
							setOperationExpression.append(" ");
							lastSetTieIndex = i;
							selectCount++;
						} else {
							if (criterion.getSelectStatementIndex() == null) {
								criterion.setSelectStatementIndex(selectCount);
							}
						}
					} else {
						if (criterion.getSelectStatementIndex() == null) {
							criterion.setSelectStatementIndex(selectCount);
						}
					}
				}
			}
		}
		if (lastSetTieIndex >= 0) {
			int offset = lastSetTieIndex + 1;
			int count = sortedCriterions.size() - offset;
			int leftParenthesisCount = getCriterionTieCount(sortedCriterions, offset, count, org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS, tieMap);
			int rightParenthesisCount = getCriterionTieCount(sortedCriterions, offset, count, org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS, tieMap);
			if (leftParenthesisCount < rightParenthesisCount) {
				int balance = rightParenthesisCount - leftParenthesisCount;
				if (createStatement) {
					hqlSetStatement.add(createHqlSelectStatement(CoreUtil.getSubList(sortedCriterions, offset, count - balance), module, psf, sessionFactory, queryValues,
							tieMap, propertyMap, restrictionMap));
				}
				appendSelectHelper(setOperationExpression, selectCount);
				for (int j = 0; j < balance; j++) {
					if (createStatement) {
						hqlSetStatement.add(")");
					}
					setOperationExpression.append(getSetExpressionTieName(org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS, tieNameMap));
				}
			} else if (leftParenthesisCount == rightParenthesisCount) {
				if (createStatement) {
					hqlSetStatement.add(createHqlSelectStatement(CoreUtil.getSubList(sortedCriterions, offset, count), module, psf, sessionFactory, queryValues, tieMap,
							propertyMap, restrictionMap));
				}
				appendSelectHelper(setOperationExpression, selectCount);
			} else {
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNBALANCED_SET_PARENTHESES, DefaultMessages.UNBALANCED_SET_PARENTHESES));
			}
		} else {
			if (createStatement) {
				hqlSetStatement.add(createHqlSelectStatement(sortedCriterions, module, psf, sessionFactory, queryValues, tieMap, propertyMap, restrictionMap));
			}
			appendSelectHelper(setOperationExpression, selectCount);
		}
		if (criteriaInstantVO != null) {
			if (CommonUtil.isEmptyString(criteriaInstantVO.getSetOperationExpression())) {
				criteriaInstantVO.setSetOperationExpression(setOperationExpression.toString());
			}
			criteriaInstantVO.setSelectStatementCount(selectCount - CommonUtil.SET_OPERATION_EXPRESSION_FIRST_INDEX + 1);
		}
		return createStatement ? bindIntersections(hqlSetStatement) : null;
	}

	/**
	 * The set operations as SQL reads them: "intersect" comes before the others. HQL reads all of them from the left to the right.
	 *
	 * @param tokens the statements, brackets and operations
	 */
	private static String bindIntersections(ArrayList<String> tokens) {
		ListIterator<String> it = tokens.listIterator();
		String result = bindIntersections(it);
		if (it.hasNext()) {
			throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNBALANCED_SET_PARENTHESES, DefaultMessages.UNBALANCED_SET_PARENTHESES));
		}
		return result;
	}

	private static String bindIntersections(ListIterator<String> it) {
		String leftParenthesis = getSqlSetKeyWord(org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS);
		String rightParenthesis = getSqlSetKeyWord(org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS);
		StringBuilder result = new StringBuilder();
		String operand = getSetOperand(it);
		while (it.hasNext()) {
			String keyWord = it.next();
			if (rightParenthesis.equals(keyWord)) {
				it.previous();
				break;
			}
			String nextOperand = getSetOperand(it);
			if (keyWord.equals(getSqlSetKeyWord(org.phoenixctms.ctsms.enumeration.CriterionTie.INTERSECT))) {
				operand = operand + " " + keyWord + " " + nextOperand;
				if (result.length() > 0) {
					operand = leftParenthesis + operand + rightParenthesis;
				}
			} else {
				result.append(operand).append(" ").append(keyWord).append(" ");
				operand = nextOperand;
			}
		}
		return result.append(operand).toString();
	}

	private static String getSetOperand(ListIterator<String> it) {
		String leftParenthesis = getSqlSetKeyWord(org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS);
		String rightParenthesis = getSqlSetKeyWord(org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS);
		String token = it.hasNext() ? it.next() : rightParenthesis;
		if (leftParenthesis.equals(token)) {
			String operand = leftParenthesis + bindIntersections(it) + rightParenthesis;
			if (it.hasNext() && rightParenthesis.equals(it.next())) {
				return operand;
			}
		} else if (!rightParenthesis.equals(token)) {
			return token;
		}
		throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNBALANCED_SET_PARENTHESES, DefaultMessages.UNBALANCED_SET_PARENTHESES));
	}

	private static int getCriterionTieCount(
			ArrayList<CriterionInstantVO> criterions,
			int offset, int count,
			org.phoenixctms.ctsms.enumeration.CriterionTie tie,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie> tieMap) {
		int tieCount = 0;
		if (criterions != null && offset >= 0 && count >= 0) {
			for (int i = offset; (i < offset + count) && (i < criterions.size()); i++) {
				CriterionInstantVO criterion = criterions.get(i);
				if (criterion.getTieId() != null
						&& tieMap.get(criterion.getTieId()).equals(tie)) {
					tieCount++;
				}
			}
		}
		return tieCount;
	}

	public static int getCriterionTieCount(
			ArrayList<CriterionInstantVO> criterions,
			org.phoenixctms.ctsms.enumeration.CriterionTie tie,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie> tieMap) {
		return getCriterionTieCount(criterions, 0, criterions == null ? 0 : criterions.size(), tie, tieMap);
	}

	private static Class getRootEntityClass(DBModule module) {
		switch (module) {
			case INVENTORY_DB:
				return InventoryImpl.class;
			case STAFF_DB:
				return StaffImpl.class;
			case COURSE_DB:
				return CourseImpl.class;
			case USER_DB:
				return UserImpl.class;
			case TRIAL_DB:
				return TrialImpl.class;
			case PROBAND_DB:
				return ProbandImpl.class;
			case INPUT_FIELD_DB:
				return InputFieldImpl.class;
			case MASS_MAIL_DB:
				return MassMailImpl.class;
			case DEPARTMENT_DB:
				return DepartmentImpl.class;
			default:
				// unsupported root entity
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_DB_MODULE, DefaultMessages.UNSUPPORTED_DB_MODULE,
						new Object[] { module.toString() }));
		}
	}

	public static Long getSearchQueryResultCount(CriteriaInstantVO criteriaInstantVO, DBModule module, PSFVO psf, SessionFactory sessionFactory,
			CriterionTieDao criterionTieDao, CriterionPropertyDao criterionPropertyDao, CriterionRestrictionDao criterionRestrictionDao) throws Exception {
		ArrayList<QueryParameterValue> queryValues = new ArrayList<QueryParameterValue>();
		HashMap<NamedParameterValues, Object> namedParameterValuesCache = new HashMap<NamedParameterValues, Object>();
		String idQuery = createHqlSetStatement(criteriaInstantVO, module, psf, sessionFactory, queryValues,
				createCriterionTieMap(criterionTieDao),
				createCriterionTieNameMap(criterionTieDao),
				createCriterionPropertyMap(module, criterionPropertyDao),
				createCriterionRestrictionMap(criterionRestrictionDao),
				null);
		Long count = getRowCount(idQuery, queryValues, namedParameterValuesCache, sessionFactory.getCurrentSession());
		if (psf != null) {
			if (psf.getUpdateRowCount()) {
				psf.setRowCount(count);
			}
		}
		return count;
	}

	public static String getSetExpressionTieName(org.phoenixctms.ctsms.enumeration.CriterionTie tie, HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, String> tieNameMap) {
		if (tieNameMap != null && tieNameMap.containsKey(tie)) {
			return tieNameMap.get(tie);
		} else {
			return getSqlSetKeyWord(tie);
		}
	}

	private static String getSqlSetKeyWord(org.phoenixctms.ctsms.enumeration.CriterionTie tie) {
		switch (tie) {
			case EXCEPT:
				return Settings.getString(SettingCodes.SQL_EXCEPT_KEYWORD, Bundle.SETTINGS, null);
			case INTERSECT:
				return Settings.getString(SettingCodes.SQL_INTERSECT_KEYWORD, Bundle.SETTINGS, null);
			case UNION:
				return Settings.getString(SettingCodes.SQL_UNION_KEYWORD, Bundle.SETTINGS, null);
			case LEFT_PARENTHESIS:
				return "(";
			case RIGHT_PARENTHESIS:
				return ")";
			default:
				break;
		}
		return null;
	}

	/**
	 * HQL with ?1, ?2, ... for each ?, as Hibernate does not take the plain ones any more.
	 */
	static String numberParameters(String hql) {
		StringBuilder result = new StringBuilder(hql.length() + 64);
		boolean literal = false;
		int count = 0;
		for (int i = 0; i < hql.length(); i++) {
			char c = hql.charAt(i);
			result.append(c);
			if (c == '\'') {
				literal = !literal;
			} else if (c == '?' && !literal) {
				count++;
				result.append(count);
			}
		}
		return result.toString();
	}

	public static void parseSearchQuery(CriteriaInstantVO criteriaInstantVO, DBModule module,
			CriterionTieDao criterionTieDao) throws Exception {
		createHqlSetStatement(criteriaInstantVO, module, null, null, new ArrayList<QueryParameterValue>(),
				createCriterionTieMap(criterionTieDao),
				createCriterionTieNameMap(criterionTieDao),
				null,
				null,
				null);
	}

	private static void prependRootEntityName(AssociationPath fullyQualifiedPropertyName, String rootEntityName) {
		if (fullyQualifiedPropertyName.getPathDepth() == 0 || !rootEntityName.equals(fullyQualifiedPropertyName.getPathElement(0))) {
			fullyQualifiedPropertyName.prependEntityName(rootEntityName);
		}
	}

	/**
	 * What a value is compared with: the ID for an association (trial.events.type), the name for an enumeration (the value of a search may be none of its constants), a long
	 * number if the value is none of an integer property.
	 */
	private static String getComparedHql(String propertyName, Class propertyClass, CriterionValueType valueType, CriterionInstantVO value) {
		if (propertyClass != null && propertyClass.isEnum()) {
			return "cast(" + propertyName + " as string)";
		} else if (propertyClass != null && Trial.class.getPackage().equals(propertyClass.getPackage())) {
			return propertyName + "." + ID_PROPERTY_NAME;
		} else if (CriterionValueType.LONG.equals(valueType) && (Integer.class.equals(propertyClass) || Integer.TYPE.equals(propertyClass)) && value.getLongValue() != null
				&& value.getLongValue().intValue() != value.getLongValue().longValue()) {
			return "cast(" + propertyName + " as long)";
		}
		return propertyName;
	}

	/**
	 * Hibernate checks that a value has the class of the property it is compared with.
	 */
	static <T> void setParameter(Query<?> query, int pos, T value, BasicTypeReference<T> type) {
		Class<?> parameterClass = query.getParameter(pos).getParameterType();
		if (parameterClass != null) {
			if (value == null) {
				query.setParameter(pos, null);
				return;
			} else if (parameterClass.isEnum() && value instanceof String) {
				query.setParameter(pos, Enum.valueOf((Class<Enum>) parameterClass, (String) value));
				return;
			} else if (Timestamp.class.equals(parameterClass) && value instanceof Date) {
				Date date = type == StandardBasicTypes.DATE ? DateCalc.getStartOfDay((Date) value) : (Date) value;
				query.setParameter(pos, new Timestamp(date.getTime()));
				return;
			} else if (Integer.class.equals(parameterClass) && value instanceof Long) {
				// a size, hour or minute, all far from the limits (for a property see getComparedHql)
				query.setParameter(pos, (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, (Long) value)));
				return;
			}
		}
		query.setParameter(pos, value, type);
	}

	public static void setQueryParameterFromCriterion(String propertyName, Query query, CriterionValueType valueType, int pos, CriterionInstantVO value) throws Exception {
		switch (valueType) {
			case BOOLEAN:
				setParameter(query, pos, value.getBooleanValue(), StandardBasicTypes.BOOLEAN);
				break;
			case DATE:
				setParameter(query, pos, value.getDateValue(), StandardBasicTypes.DATE);
				break;
			case TIME:
				setParameter(query, pos, value.getTimeValue(), StandardBasicTypes.TIME);
				break;
			case FLOAT:
				setParameter(query, pos, value.getFloatValue().doubleValue(), StandardBasicTypes.DOUBLE);
				break;
			case LONG:
				setParameter(query, pos, value.getLongValue().longValue(), StandardBasicTypes.LONG);
				break;
			case STRING:
				setParameter(query, pos, value.getStringValue(), StandardBasicTypes.STRING);
				break;
			case TIMESTAMP:
				setParameter(query, pos, value.getTimestampValue(), StandardBasicTypes.TIMESTAMP);
				break;
			case NONE:
				break;
			default:
				// datatype unimplemented
				throw new IllegalArgumentException(MessageFormat.format(CommonUtil.UNSUPPORTED_CRITERION_VALUE_TYPE, valueType.toString()));
		}
	}

	private static Serializable getHashedValue(CriterionValueType valueType, CriterionInstantVO value) {
		switch (valueType) {
			case BOOLEAN_HASH:
				return value.getBooleanValue();
			case DATE_HASH:
				return value.getDateValue();
			case TIME_HASH:
				return value.getTimeValue();
			case FLOAT_HASH:
				return value.getFloatValue();
			case LONG_HASH:
				return value.getLongValue();
			case STRING_HASH:
				return value.getStringValue();
			case TIMESTAMP_HASH:
				return value.getTimestampValue();
			default:
				throw new IllegalArgumentException(MessageFormat.format(CommonUtil.UNSUPPORTED_CRITERION_VALUE_TYPE, valueType.toString()));
		}
	}

	/**
	 * @param legacy the token for the hashes of before
	 */
	static void setHashQueryParameter(Query query, SearchHashColumn hashColumn, boolean legacy, CriterionValueType valueType, int pos, CriterionInstantVO value)
			throws Exception {
		Serializable hashedValue = getHashedValue(valueType, value);
		setParameter(query, pos, legacy ? CryptoUtil.legacyHashForSearchFilter(hashedValue) : CryptoUtil.hashForSearchFilter(hashColumn, hashedValue), StandardBasicTypes.BINARY);
	}

	public static void setQueryParameterFromString(Query query, Class propertyClass, int pos, String value) throws Exception {
		if (propertyClass.equals(String.class)) {
			setParameter(query, pos, value, StandardBasicTypes.STRING);
		} else if (propertyClass.equals(Long.class)) {
			setParameter(query, pos, Long.valueOf(value), StandardBasicTypes.LONG);
		} else if (propertyClass.equals(java.lang.Long.TYPE)) {
			setParameter(query, pos, Long.valueOf(value), StandardBasicTypes.LONG);
		} else if (propertyClass.equals(Integer.class)) {
			setParameter(query, pos, new Integer(value), StandardBasicTypes.INTEGER);
		} else if (propertyClass.equals(java.lang.Integer.TYPE)) {
			setParameter(query, pos, new Integer(value), StandardBasicTypes.INTEGER);
		} else if (propertyClass.equals(Boolean.class)) {
			setParameter(query, pos, new Boolean(value), StandardBasicTypes.BOOLEAN);
		} else if (propertyClass.equals(java.lang.Boolean.TYPE)) {
			setParameter(query, pos, new Boolean(value), StandardBasicTypes.BOOLEAN);
		} else if (propertyClass.equals(Float.class)) {
			setParameter(query, pos, CommonUtil.parseFloat(value, CoreUtil.getUserContext().getDecimalSeparator()), StandardBasicTypes.FLOAT);
		} else if (propertyClass.equals(java.lang.Float.TYPE)) {
			setParameter(query, pos, CommonUtil.parseFloat(value, CoreUtil.getUserContext().getDecimalSeparator()), StandardBasicTypes.FLOAT);
		} else if (propertyClass.equals(Double.class)) {
			setParameter(query, pos, CommonUtil.parseDouble(value, CoreUtil.getUserContext().getDecimalSeparator()), StandardBasicTypes.DOUBLE);
		} else if (propertyClass.equals(java.lang.Double.TYPE)) {
			setParameter(query, pos, CommonUtil.parseDouble(value, CoreUtil.getUserContext().getDecimalSeparator()), StandardBasicTypes.DOUBLE);
		} else if (propertyClass.equals(Date.class)) {
			Date date = CommonUtil.parseDate(value, CommonUtil.getInputDatePattern(CoreUtil.getUserContext().getDateFormat()));
			setParameter(query, pos, date, StandardBasicTypes.DATE);
		} else if (propertyClass.equals(VariablePeriod.class)) {
			setParameter(query, pos, VariablePeriod.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(AuthenticationType.class)) {
			setParameter(query, pos, AuthenticationType.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(OTPAuthenticatorType.class)) {
			setParameter(query, pos, OTPAuthenticatorType.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(Sex.class)) {
			setParameter(query, pos, Sex.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(RandomizationMode.class)) {
			setParameter(query, pos, RandomizationMode.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(DBModule.class)) {
			setParameter(query, pos, DBModule.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(HyperlinkModule.class)) {
			setParameter(query, pos, HyperlinkModule.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(JournalModule.class)) {
			setParameter(query, pos, JournalModule.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(FileModule.class)) {
			setParameter(query, pos, FileModule.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(Color.class)) {
			setParameter(query, pos, Color.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(InputFieldType.class)) {
			setParameter(query, pos, InputFieldType.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(EventImportance.class)) {
			setParameter(query, pos, EventImportance.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(JobStatus.class)) {
			setParameter(query, pos, JobStatus.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(PaymentMethod.class)) {
			setParameter(query, pos, PaymentMethod.fromString(value).name(), StandardBasicTypes.STRING);
		} else if (propertyClass.equals(VisitScheduleDateMode.class)) {
			setParameter(query, pos, VisitScheduleDateMode.fromString(value).name(), StandardBasicTypes.STRING);
			//} else if (propertyClass.isArray() && propertyClass.getComponentType().equals(java.lang.Byte.TYPE)) { // only string hashes supported, no boolean, float, etc...
			//	setParameter(query, pos, CryptoUtil.hashForSearch(value), StandardBasicTypes.BINARY);
		} else {
			// illegal type...
			throw new IllegalArgumentException(MessageFormat.format(CommonUtil.INPUT_TYPE_NOT_SUPPORTED, propertyClass.toString()));
		}
	}

	private static void setQueryValues(Query query, ArrayList<QueryParameterValue> queryValues, HashMap<NamedParameterValues, Object> namedParameterValuesCache) throws Exception {
		for (int i = 0; i < queryValues.size(); i++) {
			// counted from 1
			queryValues.get(i).set(query, i + 1, namedParameterValuesCache);
		}
	}

	private QueryUtil() {
	}
}
