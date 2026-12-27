package org.phoenixctms.ctsms.query;

import java.io.Serializable;
import java.math.BigInteger;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.hql.internal.ast.ASTQueryTranslatorFactory;
import org.hibernate.hql.spi.QueryTranslator;
import org.hibernate.hql.spi.QueryTranslatorFactory;
import org.hibernate.mapping.Column;
import org.hibernate.mapping.PersistentClass;
import org.hibernate.metadata.ClassMetadata;
import org.hibernate.persister.entity.AbstractEntityPersister;
import org.phoenixctms.ctsms.compare.JoinComparator;
import org.phoenixctms.ctsms.compare.VOPositionComparator;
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
	private final static String HQL_ASSOCIATION_PATH_SEPARATOR = ".";
	private final static String ID_PROPERTY_NAME = "id";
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
	 * The SQL order expression of a computed property of the site (see getComputedDepartmentProperty) for the rows of a sub-select
	 * (alias), or null if the sort field is none.
	 */
	private static String getComputedDepartmentSortSql(Class rootEntityClass, String sortField, String alias, ArrayList<QueryParameterValue> queryValues,
			SessionFactory sessionFactory) {
		String property = getComputedDepartmentProperty(rootEntityClass, ENTITY_NAMES.get(DBModule.DEPARTMENT_DB), new AssociationPath(sortField));
		if (property == null) {
			return null;
		}
		AbstractEntityPersister department = (AbstractEntityPersister) sessionFactory.getClassMetadata(rootEntityClass);
		AbstractEntityPersister job = (AbstractEntityPersister) sessionFactory.getClassMetadata(JobImpl.class);
		StringBuilder sql = new StringBuilder();
		if (DEPARTMENT_JOB_COUNT_PROPERTY.equals(property)) {
			sql.append("(select count(*) from ");
			sql.append(job.getTableName());
			sql.append(" _sj where _sj.");
		} else {
			AbstractEntityPersister jobType = (AbstractEntityPersister) sessionFactory.getClassMetadata(JobTypeImpl.class);
			sql.append("(exists (select 1 from ");
			sql.append(job.getTableName());
			sql.append(" _sj join ");
			sql.append(jobType.getTableName());
			sql.append(" _st on _st.");
			sql.append(jobType.getIdentifierColumnNames()[0]);
			sql.append(" = _sj.");
			sql.append(job.getPropertyColumnNames("type")[0]);
			sql.append(" where _st.");
			sql.append(jobType.getPropertyColumnNames("nameL10nKey")[0]);
			sql.append(" = ? and _sj.");
			queryValues.add(new QueryParameterValue(DEPARTMENT_JOB_FLAG_PROPERTIES.get(property)));
		}
		sql.append(job.getPropertyColumnNames("department")[0]);
		sql.append(" = ");
		sql.append(alias);
		sql.append(SQL_ASSOCIATION_PATH_SEPARATOR);
		sql.append(department.getIdentifierColumnNames()[0]);
		sql.append(DEPARTMENT_JOB_COUNT_PROPERTY.equals(property) ? ")" : "))");
		return sql.toString();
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
		Column column = (Column) owner.getProperty(path.getPropertyName()).getColumnIterator().next();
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
			hqlWhereClause.append(") like concat(concat('%',lower(?)),'%')");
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

	public static Query createSearchQuery(CriteriaInstantVO criteriaInstantVO, DBModule module, PSFVO psf, SessionFactory sessionFactory,
			CriterionTieDao criterionTieDao, CriterionPropertyDao criterionPropertyDao, CriterionRestrictionDao criterionRestrictionDao) throws Exception {
		ArrayList<QueryParameterValue> queryValues = new ArrayList<QueryParameterValue>();
		HashMap<NamedParameterValues, Object> namedParameterValuesCache = new HashMap<NamedParameterValues, Object>();
		StringBuilder sqlQuery = createSQLSetStatement(criteriaInstantVO, module, psf, sessionFactory, queryValues,
				createCriterionTieMap(criterionTieDao),
				createCriterionTieNameMap(criterionTieDao),
				createCriterionPropertyMap(module, criterionPropertyDao),
				createCriterionRestrictionMap(criterionRestrictionDao),
				null);
		Class rootEntityClass = getRootEntityClass(module);
		SQLQuery query;
		if (psf != null) {
			if (psf.getUpdateRowCount()) {
				StringBuilder countStatement = new StringBuilder("select count(*) from (");
				countStatement.append(sqlQuery);
				countStatement.append(") as resultset");
				Query countQuery = sessionFactory.getCurrentSession().createSQLQuery(countStatement.toString());
				setQueryValues(countQuery, queryValues, namedParameterValuesCache);
				psf.setRowCount(new Long(countQuery.uniqueResult().toString()));
			}
			String sortField = psf.getSortField();
			String computedSortSql = sortField != null && sortField.length() > 0
					? getComputedDepartmentSortSql(rootEntityClass, sortField, "_sorted", queryValues, sessionFactory)
					: null;
			if (computedSortSql != null) {
				// a computed property of the site (after the count, which has no parameter of the sort): the rows of the set statement
				// sorted by it, then by ID (many rows have the same value):
				String direction = psf.getSortOrder() ? " asc" : " desc";
				sqlQuery = new StringBuilder("select * from (").append(sqlQuery).append(") as _sorted order by ").append(computedSortSql).append(direction)
						.append(", _sorted").append(SQL_ASSOCIATION_PATH_SEPARATOR)
						.append(((AbstractEntityPersister) sessionFactory.getClassMetadata(rootEntityClass)).getIdentifierColumnNames()[0]).append(direction);
			} else if (sortField != null && sortField.length() > 0) {
				// http://weblogs.sqlteam.com/jeffs/archive/2007/12/13/select-distinct-order-by-error.aspx
				sqlQuery.append(" order by ");
				sqlQuery.append(getPropertyColumnName(rootEntityClass, sortField, sessionFactory));
				if (psf.getSortOrder()) {
					sqlQuery.append(" asc");
				} else {
					sqlQuery.append(" desc");
				}
			}
			query = sessionFactory.getCurrentSession().createSQLQuery(sqlQuery.toString());
			if (psf.getFirst() != null) {
				query.setFirstResult(psf.getFirst());
			}
			if (psf.getPageSize() != null) {
				query.setMaxResults(psf.getPageSize());
			}
		} else {
			query = sessionFactory.getCurrentSession().createSQLQuery(sqlQuery.toString());
		}
		setQueryValues(query, queryValues, namedParameterValuesCache);
		query.addEntity(rootEntityClass);
		return query;
	}

	private static String createSQLSelectStatement(ArrayList<CriterionInstantVO> sortedCriterions, DBModule module, PSFVO psf, SessionFactory sessionFactory,
			ArrayList<QueryParameterValue> queryValues,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie> tieMap,
			HashMap<Long, CriterionProperty> propertyMap,
			HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictionMap) throws Exception {
		StringBuilder hqlStatement = new StringBuilder("select distinct "); // always distinct
		StringBuilder sqlSelectStatement = new StringBuilder();
		StringBuilder hqlWhereClause = new StringBuilder();
		StringBuilder hqlTerm;
		HashMap<String, AssociationPath> explicitJoinsMap = new HashMap<String, AssociationPath>();
		HashMap<String, Class> propertyClassMap = new HashMap<String, Class>();
		Class entityClass = getRootEntityClass(module);
		String entityClassName = entityClass.getCanonicalName();
		String entityName = ENTITY_NAMES.get(module);
		hqlStatement.append(entityName).append(" from ").append(entityClassName).append(" as ").append(entityName);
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
									hqlTerm.append(propertyName);
									hqlTerm.append(" = ?");
								}
								break;
							case NE:
								if (hashColumn != null) {
									hqlTerm.append("not (");
									queryValueAdded = appendHashForSearchEqHql(hqlTerm, queryValues, propertyName, hashColumn, property.getValueType(), criterion);
									hqlTerm.append(")");
								} else {
									hqlTerm.append(propertyName);
									hqlTerm.append(" != ?");
								}
								break;
							case GT:
								hqlTerm.append(propertyName);
								hqlTerm.append(" > ?");
								break;
							case GE:
								hqlTerm.append(propertyName);
								hqlTerm.append(" >= ?");
								break;
							case LT:
								hqlTerm.append(propertyName);
								hqlTerm.append(" < ?");
								break;
							case LE:
								hqlTerm.append(propertyName);
								hqlTerm.append(" <= ?");
								break;
							case LIKE:
								if (CriterionValueType.STRING_HASH.equals(property.getValueType())
										&& !CommonUtil.isEmptyString(criterion.getStringValue())) {
									queryValueAdded = appendHashForSearchContainsHql(hqlTerm, queryValues, propertyName, hashColumn, criterion.getStringValue());
								} else if (hashColumn != null) {
									queryValueAdded = appendHashForSearchEqHql(hqlTerm, queryValues, propertyName, hashColumn, property.getValueType(), criterion);
								} else {
									hqlTerm.append(propertyName);
									hqlTerm.append(" like ?");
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
									hqlTerm.append(propertyName);
									hqlTerm.append(") like lower(?)");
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
									hqlTerm.append(propertyName);
									hqlTerm.append(" not like ?");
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
									hqlTerm.append(propertyName);
									hqlTerm.append(") not like lower(?)");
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
		appendJoins(hqlStatement, explicitJoinsMap);
		hqlStatement.append(hqlWhereClause);
		sqlSelectStatement.append(hqlToSql(hqlStatement.toString(), sessionFactory));
		return sanitizeColumnProjectionList(sqlSelectStatement.toString());
	}

	private static StringBuilder createSQLSetStatement(CriteriaInstantVO criteriaInstantVO,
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
		StringBuilder sqlSetStatement = new StringBuilder();
		StringBuilder setOperationExpression = new StringBuilder();
		boolean createSQLStatement = sessionFactory != null;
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
									if (createSQLStatement) {
										sqlSetStatement.append("(");
									}
									setOperationExpression.append(getSetExpressionTieName(org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS, tieNameMap));
								}
								if (createSQLStatement) {
									sqlSetStatement.append(createSQLSelectStatement(CoreUtil.getSubList(sortedCriterions, offset + balance, count - balance), module, psf,
											sessionFactory, queryValues, tieMap, propertyMap, restrictionMap));
								}
								appendSelectHelper(setOperationExpression, selectCount);
							} else if (leftParenthesisCount < rightParenthesisCount) {
								int balance = rightParenthesisCount - leftParenthesisCount;
								if (createSQLStatement) {
									sqlSetStatement.append(createSQLSelectStatement(CoreUtil.getSubList(sortedCriterions, offset, count - balance), module, psf, sessionFactory,
											queryValues, tieMap, propertyMap, restrictionMap));
								}
								appendSelectHelper(setOperationExpression, selectCount);
								for (int j = 0; j < balance; j++) {
									if (createSQLStatement) {
										sqlSetStatement.append(")");
									}
									setOperationExpression.append(getSetExpressionTieName(org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS, tieNameMap));
								}
							} else {
								if (createSQLStatement) {
									sqlSetStatement.append(createSQLSelectStatement(CoreUtil.getSubList(sortedCriterions, offset, count), module, psf, sessionFactory, queryValues,
											tieMap, propertyMap, restrictionMap));
								}
								appendSelectHelper(setOperationExpression, selectCount);
							}
							if (createSQLStatement) {
								sqlSetStatement.append(" ");
							}
							setOperationExpression.append(" ");
							if (sqlSetKeyWord != null && sqlSetKeyWord.length() > 0) {
								if (createSQLStatement) {
									sqlSetStatement.append(sqlSetKeyWord);
								}
								setOperationExpression.append(getSetExpressionTieName(tie, tieNameMap));
							} else {
								throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.SQL_SET_OPERATION_KEYWORD_UNDEFINED,
										DefaultMessages.SQL_SET_OPERATION_KEYWORD_UNDEFINED, new Object[] { tie.toString() }));
							}
							if (createSQLStatement) {
								sqlSetStatement.append(" ");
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
				if (createSQLStatement) {
					sqlSetStatement.append(createSQLSelectStatement(CoreUtil.getSubList(sortedCriterions, offset, count - balance), module, psf, sessionFactory, queryValues,
							tieMap, propertyMap, restrictionMap));
				}
				appendSelectHelper(setOperationExpression, selectCount);
				for (int j = 0; j < balance; j++) {
					if (createSQLStatement) {
						sqlSetStatement.append(")");
					}
					setOperationExpression.append(getSetExpressionTieName(org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS, tieNameMap));
				}
			} else if (leftParenthesisCount == rightParenthesisCount) {
				if (createSQLStatement) {
					sqlSetStatement.append(createSQLSelectStatement(CoreUtil.getSubList(sortedCriterions, offset, count), module, psf, sessionFactory, queryValues, tieMap,
							propertyMap, restrictionMap));
				}
				appendSelectHelper(setOperationExpression, selectCount);
			} else {
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNBALANCED_SET_PARENTHESES, DefaultMessages.UNBALANCED_SET_PARENTHESES));
			}
		} else {
			if (createSQLStatement) {
				sqlSetStatement.append(createSQLSelectStatement(sortedCriterions, module, psf, sessionFactory, queryValues, tieMap, propertyMap, restrictionMap));
			}
			appendSelectHelper(setOperationExpression, selectCount);
		}
		if (criteriaInstantVO != null) {
			if (CommonUtil.isEmptyString(criteriaInstantVO.getSetOperationExpression())) {
				criteriaInstantVO.setSetOperationExpression(setOperationExpression.toString());
			}
			criteriaInstantVO.setSelectStatementCount(selectCount - CommonUtil.SET_OPERATION_EXPRESSION_FIRST_INDEX + 1);
		}
		return sqlSetStatement;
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

	private static String getPropertyColumnName(Class entity, String property, SessionFactory sessionFactory) {
		ClassMetadata hibernateMetadata = sessionFactory.getClassMetadata(entity);
		AbstractEntityPersister persister = (AbstractEntityPersister) hibernateMetadata;
		String[] columnNames = persister.getPropertyColumnNames(property);
		return columnNames[0];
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
		StringBuilder sqlQuery = createSQLSetStatement(criteriaInstantVO, module, psf, sessionFactory, queryValues,
				createCriterionTieMap(criterionTieDao),
				createCriterionTieNameMap(criterionTieDao),
				createCriterionPropertyMap(module, criterionPropertyDao),
				createCriterionRestrictionMap(criterionRestrictionDao),
				null);
		StringBuilder countStatement = new StringBuilder("select count(*) from (");
		countStatement.append(sqlQuery);
		countStatement.append(") as resultset");
		Query countQuery = sessionFactory.getCurrentSession().createSQLQuery(countStatement.toString());
		setQueryValues(countQuery, queryValues, namedParameterValuesCache);
		Long count = new Long(countQuery.uniqueResult().toString());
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
	 * HQL with ?1, ?2, ... for each ?, as Hibernate does not take the plain ones any more. The SQL made of it has plain ones again, in the same order.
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

	// //http://narcanti.keyboardsamurais.de/hibernate-hql-to-sql-translation.html
	private static String hqlToSql(String hqlQueryText, SessionFactory sessionFactory) {
		if (hqlQueryText != null && hqlQueryText.trim().length() > 0
				&& sessionFactory != null) {
			final QueryTranslatorFactory translatorFactory = new ASTQueryTranslatorFactory();
			final SessionFactoryImplementor factory = (SessionFactoryImplementor) sessionFactory;
			final QueryTranslator translator = translatorFactory
					.createQueryTranslator(hqlQueryText, numberParameters(hqlQueryText),
							Collections.EMPTY_MAP, factory, null);
			translator.compile(Collections.EMPTY_MAP, false);
			return translator.getSQLString();
		}
		return null;
	}

	public static void parseSearchQuery(CriteriaInstantVO criteriaInstantVO, DBModule module,
			CriterionTieDao criterionTieDao) throws Exception {
		createSQLSetStatement(criteriaInstantVO, module, null, null, new ArrayList<QueryParameterValue>(),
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

	private static String sanitizeColumnProjectionList(String sqlStatement) {
		String[] columnProjectionListPatternElements = { "select distinct ", "[a-z0-9_]+", Pattern.quote(SQL_ASSOCIATION_PATH_SEPARATOR), " as ", ", ", " from " };
		StringBuilder columnProjectionListPattern = new StringBuilder("^");
		columnProjectionListPattern.append(columnProjectionListPatternElements[0]);
		columnProjectionListPattern.append("((");
		columnProjectionListPattern.append(columnProjectionListPatternElements[1]);
		columnProjectionListPattern.append(columnProjectionListPatternElements[2]);
		columnProjectionListPattern.append("(");
		columnProjectionListPattern.append(columnProjectionListPatternElements[1]);
		columnProjectionListPattern.append(")");
		columnProjectionListPattern.append(columnProjectionListPatternElements[3]);
		columnProjectionListPattern.append(columnProjectionListPatternElements[1]);
		columnProjectionListPattern.append("(");
		columnProjectionListPattern.append(columnProjectionListPatternElements[4]);
		columnProjectionListPattern.append(")?)+)");
		columnProjectionListPattern.append(columnProjectionListPatternElements[5]);
		Matcher columnProjectionListMatcher = Pattern.compile(columnProjectionListPattern.toString(), Pattern.CASE_INSENSITIVE).matcher(sqlStatement);
		StringBuilder result = new StringBuilder(columnProjectionListPatternElements[0]);
		if (columnProjectionListMatcher.lookingAt()) {
			String[] columnProjectionList = columnProjectionListMatcher.group(1).split(columnProjectionListPatternElements[4], -1);
			for (int i = 0; i < columnProjectionList.length; i++) {
				String[] columnProjection = columnProjectionList[i].trim().split(columnProjectionListPatternElements[3], 2);
				String columnIdentifier = columnProjection[0].trim();
				String[] columnName = columnIdentifier.split(columnProjectionListPatternElements[2], 2);
				if (i > 0) {
					result.append(columnProjectionListPatternElements[4]);
				}
				result.append(columnIdentifier);
				result.append(columnProjectionListPatternElements[3]);
				result.append(columnName[1].trim());
			}
			result.append(columnProjectionListPatternElements[5]);
			return columnProjectionListMatcher.replaceFirst(java.util.regex.Matcher.quoteReplacement(result.toString()));
		}
		return sqlStatement;
	}

	public static void setQueryParameterFromCriterion(String propertyName, Query query, CriterionValueType valueType, int pos, CriterionInstantVO value) throws Exception {
		switch (valueType) {
			case BOOLEAN:
				query.setBoolean(pos, value.getBooleanValue());
				break;
			case DATE:
				query.setDate(pos, value.getDateValue());
				break;
			case TIME:
				query.setTime(pos, value.getTimeValue());
				break;
			case FLOAT:
				query.setDouble(pos, value.getFloatValue().doubleValue());
				break;
			case LONG:
				query.setBigInteger(pos, new BigInteger(value.getLongValue().toString()));
				break;
			case STRING:
				query.setString(pos, value.getStringValue());
				break;
			case TIMESTAMP:
				query.setTimestamp(pos, value.getTimestampValue());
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
		query.setBinary(pos, legacy ? CryptoUtil.legacyHashForSearchFilter(hashedValue) : CryptoUtil.hashForSearchFilter(hashColumn, hashedValue));
	}

	public static void setQueryParameterFromString(Query query, Class propertyClass, int pos, String value) throws Exception {
		if (propertyClass.equals(String.class)) {
			query.setString(pos, value);
		} else if (propertyClass.equals(Long.class)) {
			query.setBigInteger(pos, new BigInteger(value));
		} else if (propertyClass.equals(java.lang.Long.TYPE)) {
			query.setBigInteger(pos, new BigInteger(value));
		} else if (propertyClass.equals(Integer.class)) {
			query.setInteger(pos, new Integer(value));
		} else if (propertyClass.equals(java.lang.Integer.TYPE)) {
			query.setInteger(pos, new Integer(value));
		} else if (propertyClass.equals(Boolean.class)) {
			query.setBoolean(pos, new Boolean(value));
		} else if (propertyClass.equals(java.lang.Boolean.TYPE)) {
			query.setBoolean(pos, new Boolean(value));
		} else if (propertyClass.equals(Float.class)) {
			query.setFloat(pos, CommonUtil.parseFloat(value, CoreUtil.getUserContext().getDecimalSeparator()));
		} else if (propertyClass.equals(java.lang.Float.TYPE)) {
			query.setFloat(pos, CommonUtil.parseFloat(value, CoreUtil.getUserContext().getDecimalSeparator()));
		} else if (propertyClass.equals(Double.class)) {
			query.setDouble(pos, CommonUtil.parseDouble(value, CoreUtil.getUserContext().getDecimalSeparator()));
		} else if (propertyClass.equals(java.lang.Double.TYPE)) {
			query.setDouble(pos, CommonUtil.parseDouble(value, CoreUtil.getUserContext().getDecimalSeparator()));
		} else if (propertyClass.equals(Date.class)) {
			Date date = CommonUtil.parseDate(value, CommonUtil.getInputDatePattern(CoreUtil.getUserContext().getDateFormat()));
			query.setDate(pos, date);
		} else if (propertyClass.equals(VariablePeriod.class)) {
			query.setString(pos, VariablePeriod.fromString(value).name());
		} else if (propertyClass.equals(AuthenticationType.class)) {
			query.setString(pos, AuthenticationType.fromString(value).name());
		} else if (propertyClass.equals(OTPAuthenticatorType.class)) {
			query.setString(pos, OTPAuthenticatorType.fromString(value).name());
		} else if (propertyClass.equals(Sex.class)) {
			query.setString(pos, Sex.fromString(value).name());
		} else if (propertyClass.equals(RandomizationMode.class)) {
			query.setString(pos, RandomizationMode.fromString(value).name());
		} else if (propertyClass.equals(DBModule.class)) {
			query.setString(pos, DBModule.fromString(value).name());
		} else if (propertyClass.equals(HyperlinkModule.class)) {
			query.setString(pos, HyperlinkModule.fromString(value).name());
		} else if (propertyClass.equals(JournalModule.class)) {
			query.setString(pos, JournalModule.fromString(value).name());
		} else if (propertyClass.equals(FileModule.class)) {
			query.setString(pos, FileModule.fromString(value).name());
		} else if (propertyClass.equals(Color.class)) {
			query.setString(pos, Color.fromString(value).name());
		} else if (propertyClass.equals(InputFieldType.class)) {
			query.setString(pos, InputFieldType.fromString(value).name());
		} else if (propertyClass.equals(EventImportance.class)) {
			query.setString(pos, EventImportance.fromString(value).name());
		} else if (propertyClass.equals(JobStatus.class)) {
			query.setString(pos, JobStatus.fromString(value).name());
		} else if (propertyClass.equals(PaymentMethod.class)) {
			query.setString(pos, PaymentMethod.fromString(value).name());
		} else if (propertyClass.equals(VisitScheduleDateMode.class)) {
			query.setString(pos, VisitScheduleDateMode.fromString(value).name());
			//} else if (propertyClass.isArray() && propertyClass.getComponentType().equals(java.lang.Byte.TYPE)) { // only string hashes supported, no boolean, float, etc...
			//	query.setBinary(pos, CryptoUtil.hashForSearch(value));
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
