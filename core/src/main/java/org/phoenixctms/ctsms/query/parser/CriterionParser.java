package org.phoenixctms.ctsms.query.parser;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

import org.phoenixctms.ctsms.domain.AddressTypeDao;
import org.phoenixctms.ctsms.domain.ContactDetailTypeDao;
import org.phoenixctms.ctsms.domain.CourseCategoryDao;
import org.phoenixctms.ctsms.domain.CourseDao;
import org.phoenixctms.ctsms.domain.CriterionProperty;
import org.phoenixctms.ctsms.domain.CriterionPropertyDao;
import org.phoenixctms.ctsms.domain.CriterionRestrictionDao;
import org.phoenixctms.ctsms.domain.CriterionTieDao;
import org.phoenixctms.ctsms.domain.CvSectionDao;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.ECRFDao;
import org.phoenixctms.ctsms.domain.ECRFFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValueDao;
import org.phoenixctms.ctsms.domain.InquiryDao;
import org.phoenixctms.ctsms.domain.InventoryCategoryDao;
import org.phoenixctms.ctsms.domain.InventoryDao;
import org.phoenixctms.ctsms.domain.InventoryStatusTypeDao;
import org.phoenixctms.ctsms.domain.InventoryTagDao;
import org.phoenixctms.ctsms.domain.JobTypeDao;
import org.phoenixctms.ctsms.domain.MassMailDao;
import org.phoenixctms.ctsms.domain.MassMailStatusTypeDao;
import org.phoenixctms.ctsms.domain.MassMailTypeDao;
import org.phoenixctms.ctsms.domain.PrivacyConsentStatusTypeDao;
import org.phoenixctms.ctsms.domain.ProbandCategoryDao;
import org.phoenixctms.ctsms.domain.ProbandDao;
import org.phoenixctms.ctsms.domain.ProbandGroupDao;
import org.phoenixctms.ctsms.domain.ProbandListEntryTagDao;
import org.phoenixctms.ctsms.domain.ProbandTagDao;
import org.phoenixctms.ctsms.domain.SponsoringTypeDao;
import org.phoenixctms.ctsms.domain.StaffCategoryDao;
import org.phoenixctms.ctsms.domain.StaffDao;
import org.phoenixctms.ctsms.domain.StaffStatusTypeDao;
import org.phoenixctms.ctsms.domain.StaffTagDao;
import org.phoenixctms.ctsms.domain.SurveyStatusTypeDao;
import org.phoenixctms.ctsms.domain.TeamMemberRoleDao;
import org.phoenixctms.ctsms.domain.TrialDao;
import org.phoenixctms.ctsms.domain.TrialStatusTypeDao;
import org.phoenixctms.ctsms.domain.TrialTagDao;
import org.phoenixctms.ctsms.domain.TrialTypeDao;
import org.phoenixctms.ctsms.domain.UserDao;
import org.phoenixctms.ctsms.domain.VisitDao;
import org.phoenixctms.ctsms.domain.VisitScheduleItemDao;
import org.phoenixctms.ctsms.enumeration.CriterionValueType;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.query.QueryUtil;
import org.phoenixctms.ctsms.query.parser.OperandConfiguration.Associativity;
import org.phoenixctms.ctsms.util.AssociationPath;
import org.phoenixctms.ctsms.util.CheckIDUtil;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.OmittedFields;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.phoenixctms.ctsms.vo.PSFVO;

public abstract class CriterionParser extends ExpressionParser<CriterionInstantVO> {

	private static final HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, OperandConfiguration> OPERATORS = new HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, OperandConfiguration>();
	static {
		OPERATORS.put(org.phoenixctms.ctsms.enumeration.CriterionTie.AND, new OperandConfiguration(5, Associativity.LEFT,
				new ValueType[] { WhereTermValueType.VALUE_TYPE },
				new ValueType[] { WhereTermValueType.VALUE_TYPE },
				WhereTermValueType.VALUE_TYPE));
		OPERATORS.put(org.phoenixctms.ctsms.enumeration.CriterionTie.OR, new OperandConfiguration(4, Associativity.LEFT,
				new ValueType[] { WhereTermValueType.VALUE_TYPE },
				new ValueType[] { WhereTermValueType.VALUE_TYPE },
				WhereTermValueType.VALUE_TYPE));
		OPERATORS.put(org.phoenixctms.ctsms.enumeration.CriterionTie.EXCEPT, new OperandConfiguration(0, Associativity.LEFT,
				new ValueType[] { WhereTermValueType.VALUE_TYPE, SelectValueType.VALUE_TYPE },
				new ValueType[] { WhereTermValueType.VALUE_TYPE, SelectValueType.VALUE_TYPE },
				SelectValueType.VALUE_TYPE));
		OPERATORS.put(org.phoenixctms.ctsms.enumeration.CriterionTie.INTERSECT, new OperandConfiguration(1, Associativity.LEFT,
				new ValueType[] { WhereTermValueType.VALUE_TYPE, SelectValueType.VALUE_TYPE },
				new ValueType[] { WhereTermValueType.VALUE_TYPE, SelectValueType.VALUE_TYPE },
				SelectValueType.VALUE_TYPE));
		OPERATORS.put(org.phoenixctms.ctsms.enumeration.CriterionTie.UNION, new OperandConfiguration(0, Associativity.LEFT,
				new ValueType[] { WhereTermValueType.VALUE_TYPE, SelectValueType.VALUE_TYPE },
				new ValueType[] { WhereTermValueType.VALUE_TYPE, SelectValueType.VALUE_TYPE },
				SelectValueType.VALUE_TYPE));
	}
	private final static String GET_DAO_METHOD_PREFIX = CommonUtil.GET_PROPERTY_METHOD_NAME_PREFIX;
	private final static String DEFAULT_GET_NAME_METHOD_NAME = CommonUtil.GET_PROPERTY_METHOD_NAME_PREFIX + "Name";
	private final static boolean PRETTY_PRINT_SHOW_POSITION_NUMBERS = true;
	private final static String PRETTY_PRINT_INDENTATION = "  ";
	private final static String PRETTY_PRINT_EMPTY_VALUE = "";
	private final static String PRETTY_PRINT_LINE_BREAK = "\n";

	private static String getCriterionValueString(CriterionInstantVO token, CriterionProperty property) {
		return CommonUtil.getCriterionValueAsString(token, property.getValueType(), PRETTY_PRINT_EMPTY_VALUE,
				CoreUtil.getUserContext().getDateFormat(),
				CoreUtil.getUserContext().getDecimalSeparator());
	}

	private static Method getDaoTransformMethod(String entityName, Object dao) throws Exception {
		try {
			return CoreUtil.getDaoOutVOTransformMethod(entityName, dao);
		} catch (NoSuchMethodException e) {
			return CoreUtil.getDaoVOTransformMethod(entityName, dao);
		}
	}

	private static boolean getObfuscateCriterionsArg(Object[] args) {
		try {
			return (Boolean) args[0];
		} catch (Exception e) {
			return false;
		}
	}

	// the language the tie and restriction names of this thread's user are in; a map key cannot be null
	private static Locale nameLocale() {
		Locale locale = L10nUtil.getLocale(Locales.USER);
		return locale != null ? locale : Locale.ROOT;
	}

	protected static boolean isSetOperator(org.phoenixctms.ctsms.enumeration.CriterionTie op) {
		if (op != null) {
			return org.phoenixctms.ctsms.enumeration.CriterionTie.UNION.equals(op)
					|| org.phoenixctms.ctsms.enumeration.CriterionTie.INTERSECT.equals(op)
					|| org.phoenixctms.ctsms.enumeration.CriterionTie.EXCEPT.equals(op);
		}
		return false;
	}

	private HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie> tieMap;
	// the names are in the user's language. The parser is a singleton shared by all users, so it keeps one map per language:
	// a single map would keep the language of its first caller, and the operators of other languages would not parse
	private final ConcurrentHashMap<Locale, HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, String>> tieNameMaps = new ConcurrentHashMap<Locale, HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, String>>();
	private HashMap<Long, CriterionProperty> propertyMap;
	private HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> restrictionMap;
	private final ConcurrentHashMap<Locale, HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String>> restrictionNameMaps = new ConcurrentHashMap<Locale, HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String>>();
	private CriterionPropertyDao criterionPropertyDao;
	private CriterionRestrictionDao criterionRestrictionDao;
	protected CriterionTieDao criterionTieDao;
	private InventoryDao inventoryDao;
	private StaffDao staffDao;
	private CourseDao courseDao;
	private TrialDao trialDao;
	private ProbandDao probandDao;
	private InputFieldDao inputFieldDao;
	private MassMailDao massMailDao;
	private UserDao userDao;
	private DepartmentDao departmentDao;
	private InventoryCategoryDao inventoryCategoryDao;
	private InventoryTagDao inventoryTagDao;
	private InventoryStatusTypeDao inventoryStatusTypeDao;
	private StaffCategoryDao staffCategoryDao;
	private CourseCategoryDao courseCategoryDao;
	private CvSectionDao cvSectionDao;
	private StaffTagDao staffTagDao;
	private ContactDetailTypeDao contactDetailTypeDao;
	private StaffStatusTypeDao staffStatusTypeDao;
	private TrialStatusTypeDao trialStatusTypeDao;
	private TrialTypeDao trialTypeDao;
	private JobTypeDao jobTypeDao; // the site job types (department.jobs.type.id)
	private SponsoringTypeDao sponsoringTypeDao;
	private SurveyStatusTypeDao surveyStatusTypeDao;
	private TeamMemberRoleDao teamMemberRoleDao;
	private TrialTagDao trialTagDao;
	private ProbandCategoryDao probandCategoryDao;
	private PrivacyConsentStatusTypeDao privacyConsentStatusTypeDao;
	private AddressTypeDao addressTypeDao;
	private InquiryDao inquiryDao;
	private InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao;
	private ProbandListEntryTagDao probandListEntryTagDao;
	private ProbandTagDao probandTagDao;
	private ECRFFieldDao ecrfFieldDao;
	private ECRFDao ecrfDao;
	private MassMailStatusTypeDao massMailStatusTypeDao;
	private MassMailTypeDao massMailTypeDao;
	private VisitScheduleItemDao visitScheduleItemDao;
	private VisitDao visitDao;
	private ProbandGroupDao probandGroupDao;

	protected CriterionParser() {
	}

	public AddressTypeDao getAddressTypeDao() {
		return addressTypeDao;
	}

	public ContactDetailTypeDao getContactDetailTypeDao() {
		return contactDetailTypeDao;
	}

	public CourseCategoryDao getCourseCategoryDao() {
		return courseCategoryDao;
	}

	public CourseDao getCourseDao() {
		return courseDao;
	}

	public CvSectionDao getCvSectionDao() {
		return cvSectionDao;
	}

	private Object getDao(String entityName) throws Exception {
		return this.getClass().getMethod(GET_DAO_METHOD_PREFIX + CoreUtil.getDaoNameFromEntityName(entityName)).invoke(this);
	}

	public DepartmentDao getDepartmentDao() {
		return departmentDao;
	}

	public ECRFFieldDao getECRFFieldDao() {
		return ecrfFieldDao;
	}

	public ECRFDao getECRFDao() {
		return ecrfDao;
	}

	public MassMailStatusTypeDao getMassMailStatusTypeDao() {
		return massMailStatusTypeDao;
	}

	public MassMailTypeDao getMassMailTypeDao() {
		return massMailTypeDao;
	}

	private String getEnumerationCriterionValueString(String enumName, String value, String getNameMethodName) throws ServiceException {
		if (!CommonUtil.isEmptyString(value)) {
			Object vo;
			try {
				vo = L10nUtil.createEnumerationVO(Locales.USER, enumName, CoreUtil.getEnumerationItem(enumName, value));
			} catch (Exception e) {
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_ENUMERATION_OR_VALUE,
						DefaultMessages.UNSUPPORTED_ENUMERATION_OR_VALUE,
						new Object[] { enumName, value }));
			}
			try {
				return (String) AssociationPath.invoke(getNameMethodName, vo, false);
			} catch (Exception e) {
			}
		}
		return PRETTY_PRINT_EMPTY_VALUE;
	}

	protected final String getInfixStyleExpressionPrettyString(ArrayList<CriterionInstantVO> tokens, int positionDigits, boolean resolveCriterionValues,
			boolean obfuscateCriterions)
			throws ServiceException {
		return getInfixStyleExpressionPrettyString(tokens, positionDigits, resolveCriterionValues, obfuscateCriterions, false);
	}

	/**
	 * @param readable the text is read again (query text editor): an entry whose name does not lead back to it is written with its id
	 */
	protected final String getInfixStyleExpressionPrettyString(ArrayList<CriterionInstantVO> tokens, int positionDigits, boolean resolveCriterionValues,
			boolean obfuscateCriterions, boolean readable)
			throws ServiceException {
		StringBuilder result = new StringBuilder();
		if (tokens != null && tokens.size() > 0) {
			int indent = 0;
			String positionFormat = "%0" + positionDigits + "d";
			for (int i = 0; i < tokens.size(); i++) {
				CriterionInstantVO prev = (i > 0 ? tokens.get(i - 1) : null);
				CriterionInstantVO token = tokens.get(i);
				CriterionInstantVO next = (i < tokens.size() - 1 ? tokens.get(i + 1) : null);
				if (token != null) {
					if (isLeftParenthesis(token)) {
						if (PRETTY_PRINT_SHOW_POSITION_NUMBERS && token.getPosition() != null) {
							result.append(String.format(positionFormat, token.getPosition()));
							result.append(":");
						}
						for (int j = 0; j < indent; j++) {
							result.append(PRETTY_PRINT_INDENTATION);
						}
						tokenToPrettyString(token, result, resolveCriterionValues, obfuscateCriterions, readable);
						result.append(PRETTY_PRINT_LINE_BREAK);
						indent++;
					} else if (isRightParenthesis(token)) {
						if (token.getPosition() != null) {
							result.append(String.format(positionFormat, token.getPosition()));
							result.append(":");
						}
						indent--;
						for (int j = 0; j < indent; j++) {
							result.append(PRETTY_PRINT_INDENTATION);
						}
						tokenToPrettyString(token, result, resolveCriterionValues, obfuscateCriterions, readable);
						if (next != null) {
							result.append(PRETTY_PRINT_LINE_BREAK);
						}
					} else if (isOperator(token)) {
						if (token.getPosition() != null) {
							result.append(String.format(positionFormat, token.getPosition()));
							result.append(":");
						}
						for (int j = 0; j < indent; j++) {
							result.append(PRETTY_PRINT_INDENTATION);
						}
						tokenToPrettyString(token, result, resolveCriterionValues, obfuscateCriterions, readable);
						if (isSetOperator(token)) {
							result.append(PRETTY_PRINT_LINE_BREAK);
						} else if (next != null && !isValue(next)) {
							result.append(PRETTY_PRINT_LINE_BREAK);
						}
					} else {
						if (prev != null && isOperator(prev) && !isSetOperator(prev)) {
							result.append(" ");
						} else {
							if (token.getPosition() != null) {
								result.append(String.format(positionFormat, token.getPosition()));
								result.append(":");
							}
							for (int j = 0; j < indent; j++) {
								result.append(PRETTY_PRINT_INDENTATION);
							}
						}
						tokenToPrettyString(token, result, resolveCriterionValues, obfuscateCriterions, readable);
						if (next != null) {
							result.append(PRETTY_PRINT_LINE_BREAK);
						}
					}
				}
			}
		}
		return result.toString();
	}

	public InputFieldDao getInputFieldDao() {
		return inputFieldDao;
	}

	public InputFieldSelectionSetValueDao getInputFieldSelectionSetValueDao() {
		return inputFieldSelectionSetValueDao;
	}

	public InquiryDao getInquiryDao() {
		return inquiryDao;
	}

	public InventoryCategoryDao getInventoryCategoryDao() {
		return inventoryCategoryDao;
	}

	public InventoryDao getInventoryDao() {
		return inventoryDao;
	}

	public InventoryStatusTypeDao getInventoryStatusTypeDao() {
		return inventoryStatusTypeDao;
	}

	public InventoryTagDao getInventoryTagDao() {
		return inventoryTagDao;
	}

	public MassMailDao getMassMailDao() {
		return massMailDao;
	}

	@Override
	protected OperandConfiguration getOperandConfiguration(
			CriterionInstantVO operator) {
		return (OPERATORS.get(getTieMap().get(operator.getTieId())));
	}

	private String getPickerCriterionValueString(DBModule pickerModule, Long id, boolean obfuscateCriterions) throws ServiceException {
		if (id != null) {
			switch (pickerModule) {
				case INVENTORY_DB:
					return CommonUtil.inventoryOutVOToString(inventoryDao.toInventoryOutVO(CheckIDUtil.checkInventoryId(id, inventoryDao)));
				case STAFF_DB:
					return CommonUtil.staffOutVOToString(staffDao.toStaffOutVO(CheckIDUtil.checkStaffId(id, staffDao)));
				case COURSE_DB:
					return CommonUtil.courseOutVOToString(courseDao.toCourseOutVO(CheckIDUtil.checkCourseId(id, courseDao)));
				case TRIAL_DB:
					return CommonUtil.trialOutVOToString(trialDao.toTrialOutVO(CheckIDUtil.checkTrialId(id, trialDao)));
				case PROBAND_DB:
					if (obfuscateCriterions) {
						return CheckIDUtil.checkProbandId(id, probandDao).getId().toString();
					} else {
						return CommonUtil.probandOutVOToString(probandDao.toProbandOutVO(CheckIDUtil.checkProbandId(id, probandDao)));
					}
				case INPUT_FIELD_DB:
					return CommonUtil.inputFieldOutVOToString(inputFieldDao.toInputFieldOutVO(CheckIDUtil.checkInputFieldId(id, inputFieldDao)));
				case MASS_MAIL_DB:
					return CommonUtil.massMailOutVOToString(massMailDao.toMassMailOutVO(CheckIDUtil.checkMassMailId(id, massMailDao)));
				case USER_DB:
					return CommonUtil.userOutVOToString(userDao.toUserOutVO(CheckIDUtil.checkUserId(id, userDao)));
				default:
					throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_PICKER_DB_MODULE,
							DefaultMessages.UNSUPPORTED_PICKER_DB_MODULE,
							new Object[] { pickerModule.toString() }));
			}
		}
		return PRETTY_PRINT_EMPTY_VALUE;
	}

	String getResolvedCriterionValueString(CriterionInstantVO token, CriterionProperty property, boolean obfuscateCriterions) throws ServiceException {
		if (property == null || token == null) {
			return PRETTY_PRINT_EMPTY_VALUE;
		}
		if (property.getPicker() != null) {
			return getPickerCriterionValueString(property.getPicker(), token.getLongValue(), obfuscateCriterions);
		}
		if (!CommonUtil.isEmptyString(property.getEntityName())) {
			String getNameMethodName = property.getGetNameMethodName();
			if (CommonUtil.isEmptyString(getNameMethodName)) {
				getNameMethodName = DEFAULT_GET_NAME_METHOD_NAME;
			}
			if (CoreUtil.isEnumerationClass(property.getEntityName())) {
				return getEnumerationCriterionValueString(property.getEntityName(), token.getStringValue(), getNameMethodName);
			}
			return getValueObjectCriterionValueString(property.getEntityName(), token.getLongValue(), getNameMethodName);
		}
		return getCriterionValueString(token, property);
	}

	/**
	 * If the name of an entry leads back to it, see applyNamedCriterionValue.
	 */
	private boolean isReadableName(CriterionInstantVO token, CriterionProperty property, String name) {
		if (token.getLongValue() == null || CommonUtil.isEmptyString(name)) {
			return true;
		}
		if (property.getPicker() != null) {
			if (DBModule.PROBAND_DB.equals(property.getPicker())) {
				// looked up by decrypting the names of all probands
				return true;
			}
		} else if (CommonUtil.isEmptyString(property.getEntityName()) || isUniqueName(property.getGetNameMethodName())) {
			return true;
		}
		CriterionInVO criterion = new CriterionInVO();
		try {
			return applyNamedCriterionValue(criterion, property, name) && token.getLongValue().equals(criterion.getLongValue());
		} catch (ServiceException e) {
			return false;
		}
	}

	private static boolean isUniqueName(String getNameMethodName) {
		return !CommonUtil.isEmptyString(getNameMethodName) && !DEFAULT_GET_NAME_METHOD_NAME.equals(getNameMethodName);
	}

	boolean applyNamedCriterionValue(CriterionInVO criterion, CriterionProperty property, String value) throws ServiceException {
		if (criterion == null || property == null || CommonUtil.isEmptyString(value)) {
			return false;
		}
		String trimmed = value.trim();
		if (property.getPicker() != null) {
			Long id = findPickerId(property.getPicker(), trimmed);
			if (id != null) {
				criterion.setLongValue(id);
				return true;
			}
			return false;
		}
		if (CommonUtil.isEmptyString(property.getEntityName())) {
			return false;
		}
		String getNameMethodName = property.getGetNameMethodName();
		if (CommonUtil.isEmptyString(getNameMethodName)) {
			getNameMethodName = DEFAULT_GET_NAME_METHOD_NAME;
		}
		if (CoreUtil.isEnumerationClass(property.getEntityName())) {
			String enumValue = findEnumerationValue(property.getEntityName(), trimmed, getNameMethodName);
			if (enumValue != null) {
				criterion.setStringValue(enumValue);
				return true;
			}
			return false;
		}
		Long id = findEntityId(property.getEntityName(), trimmed, getNameMethodName);
		if (id != null) {
			criterion.setLongValue(id);
			return true;
		}
		return false;
	}

	private Long findPickerId(DBModule pickerModule, String value) throws ServiceException {
		if (value.matches("-?\\d+")) {
			try {
				Long id = Long.valueOf(value);
				getPickerCriterionValueString(pickerModule, id, false);
				return id;
			} catch (RuntimeException | ServiceException ignored) {
			}
		}
		Long result = null;
		Collection entities = findPickerCandidates(pickerModule, value);
		if (entities != null) {
			Iterator it = entities.iterator();
			while (it.hasNext()) {
				Long id = entityId(it.next());
				if (id == null || id.equals(result)) {
					continue;
				}
				String name;
				try {
					name = getPickerCriterionValueString(pickerModule, id, false);
				} catch (ServiceException ignored) {
					continue;
				}
				if (value.equalsIgnoreCase(name)) {
					// e.g. trials or persons of the same name
					if (result != null) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_AMBIGUOUS_VALUE, value);
					}
					result = id;
				}
			}
		}
		return result;
	}

	/**
	 * Loads the entities that can have the given name. The database filters them by the name columns,
	 * so not every entity has to be converted to compare its name.
	 */
	private Collection findPickerCandidates(DBModule pickerModule, String value) {
		switch (pickerModule) {
			case INVENTORY_DB:
				return inventoryDao.findByIdDepartment(null, null, createNameFilter("name", value));
			case STAFF_DB:
				// a person is named by first and last name, so the last word is part of the last name
				ArrayList staff = new ArrayList(staffDao.findByIdDepartment(null, null,
						createNameFilter("personParticulars.lastName", value.substring(value.lastIndexOf(' ') + 1))));
				staff.addAll(staffDao.findByIdDepartment(null, null, createNameFilter("organisationParticulars.organisationName", value)));
				return staff;
			case COURSE_DB:
				return courseDao.findByIdDepartment(null, null, createNameFilter("name", value));
			case TRIAL_DB:
				return trialDao.findByIdDepartment(null, null, createNameFilter("name", value));
			case INPUT_FIELD_DB:
				return inputFieldDao.findById(null, createNameFilter("nameL10nKey", value));
			case MASS_MAIL_DB:
				return massMailDao.findByIdDepartment(null, null, createNameFilter("name", value));
			case USER_DB:
				return userDao.findByIdDepartment(null, null, createNameFilter("name", value));
			default:
				// proband names are encrypted
				return loadAll(daoForPicker(pickerModule));
		}
	}

	// a negative limit stands for no limit
	private final static Integer NO_LIMIT = -1;

	private static PSFVO createNameFilter(String property, String value) {
		PSFVO psf = new PSFVO();
		psf.setUpdateRowCount(false);
		HashMap<String, String> filters = new HashMap<String, String>();
		// matches case-insensitively anywhere in the name, the exact match is checked by the caller
		filters.put(property, value);
		psf.setFilters(filters);
		return psf;
	}

	private Long findEntityId(String entityName, String value, String getNameMethodName) throws ServiceException {
		if (value.matches("-?\\d+")) {
			try {
				Long id = Long.valueOf(value);
				getValueObjectCriterionValueString(entityName, id, getNameMethodName);
				return id;
			} catch (RuntimeException | ServiceException ignored) {
			}
		}
		try {
			Long id = findEntityIdByName(entityName, findEntityCandidates(entityName, value), value, getNameMethodName);
			if (id != null || "VisitScheduleItem".equals(entityName)) {
				// the names of visit schedule items are not translated, and converting all of them can take minutes
				return id;
			}
			// a name that is not the stored key, e.g. a translated one, is only found by converting all
			return findEntityIdByName(entityName, loadAll(getDao(entityName)), value, getNameMethodName);
		} catch (ServiceException e) {
			throw e;
		} catch (Exception ignored) {
		}
		return null;
	}

	/**
	 * The entities that can have the name by their name columns, so a query naming many input fields does not convert every input field for
	 * each of them. Null if the entity has no such columns.
	 */
	private Collection findEntityCandidates(String entityName, String value) {
		if ("InputField".equals(entityName)) {
			return inputFieldDao.findById(null, createNameFilter("nameL10nKey", value));
		}
		if ("VisitScheduleItem".equals(entityName)) {
			// <group>:<visit>:<token>
			Collection items = visitScheduleItemDao.findVisitScheduleItems(null, value, NO_LIMIT);
			int separator = value.lastIndexOf(':');
			if (items.isEmpty() && separator >= 0) {
				// a token that contains the separator
				items = visitScheduleItemDao.findVisitScheduleItems(null, value.substring(separator + 1), NO_LIMIT);
			}
			return items;
		}
		return null;
	}

	private Long findEntityIdByName(String entityName, Collection entities, String value, String getNameMethodName) throws ServiceException {
		if (entities != null) {
			// the stored name key first: the same in every language and installation (e.g. criteria imported from master data),
			// so it wins over another entity whose translated name happens to be the same
			Iterator it = entities.iterator();
			while (it.hasNext()) {
				Object entity = it.next();
				if (value.equalsIgnoreCase(entityNameL10nKey(entity))) {
					Long id = entityId(entity);
					if (id != null) {
						return id;
					}
				}
			}
			// a plain name can stand for several entities, such as the visit schedule items T0 of different trials
			boolean unique = isUniqueName(getNameMethodName);
			Long result = null;
			it = entities.iterator();
			while (it.hasNext()) {
				Long id = entityId(it.next());
				if (id == null || id.equals(result)) {
					continue;
				}
				String name;
				try {
					name = getValueObjectCriterionValueString(entityName, id, getNameMethodName);
				} catch (ServiceException ignored) {
					continue;
				}
				if (value.equalsIgnoreCase(name)) {
					if (unique) {
						return id;
					}
					if (result != null) {
						throw L10nUtil.initServiceException(ServiceExceptionCodes.CRITERION_TEXT_AMBIGUOUS_VALUE, value);
					}
					result = id;
				}
			}
			return result;
		}
		return null;
	}

	private String findEnumerationValue(String enumName, String value, String getNameMethodName) {
		try {
			CoreUtil.getEnumerationItem(enumName, value);
			return value;
		} catch (Exception ignored) {
		}
		try {
			Object[] items = (Object[]) Class.forName(CoreUtil.getEnumerationClassName(enumName)).getMethod("values").invoke(null);
			if (items != null) {
				for (int i = 0; i < items.length; i++) {
					String constant = enumerationConstant(items[i]);
					if (constant == null) {
						continue;
					}
					if (value.equalsIgnoreCase(constant)) {
						return constant;
					}
					try {
						String name = getEnumerationCriterionValueString(enumName, constant, getNameMethodName);
						if (value.equalsIgnoreCase(name)) {
							return constant;
						}
					} catch (ServiceException ignored) {
					}
				}
			}
		} catch (Exception ignored) {
		}
		return null;
	}

	private static String enumerationConstant(Object item) {
		if (item == null) {
			return null;
		}
		try {
			return (String) item.getClass().getMethod("toString").invoke(item);
		} catch (Exception ignored) {
		}
		return item.toString();
	}

	private Object daoForPicker(DBModule pickerModule) {
		if (pickerModule == null) {
			return null;
		}
		switch (pickerModule) {
			case INVENTORY_DB:
				return inventoryDao;
			case STAFF_DB:
				return staffDao;
			case COURSE_DB:
				return courseDao;
			case TRIAL_DB:
				return trialDao;
			case PROBAND_DB:
				return probandDao;
			case INPUT_FIELD_DB:
				return inputFieldDao;
			case MASS_MAIL_DB:
				return massMailDao;
			case USER_DB:
				return userDao;
			default:
				return null;
		}
	}

	private static Collection loadAll(Object dao) {
		if (dao == null) {
			return null;
		}
		try {
			return (Collection) dao.getClass().getMethod("loadAllSorted", int.class, int.class).invoke(dao, 0, 0);
		} catch (Exception ignored) {
		}
		try {
			return (Collection) dao.getClass().getMethod("loadAll").invoke(dao);
		} catch (Exception ignored) {
		}
		return null;
	}

	private static Long entityId(Object entity) {
		if (entity == null) {
			return null;
		}
		try {
			return (Long) entity.getClass().getMethod("getId").invoke(entity);
		} catch (Exception ignored) {
		}
		return null;
	}

	private static String entityNameL10nKey(Object entity) {
		try {
			Object key = entity.getClass().getMethod("getNameL10nKey").invoke(entity);
			return key instanceof String ? (String) key : null;
		} catch (Exception ignored) {
		}
		return null;
	}

	protected int getPositionDigits(ArrayList<CriterionInstantVO> tokens) {
		Long maxPosition = null;
		if (tokens != null && tokens.size() > 0) {
			Iterator<CriterionInstantVO> it = tokens.iterator();
			while (it.hasNext()) {
				CriterionInstantVO token = it.next();
				if (token != null && token.getPosition() != null) {
					if (maxPosition != null) {
						maxPosition = Math.max(maxPosition, token.getPosition());
					} else {
						maxPosition = token.getPosition();
					}
				}
			}
		}
		if (maxPosition != null && maxPosition > 0) {
			return maxPosition.toString().length();
		}
		return 1;
	}

	public PrivacyConsentStatusTypeDao getPrivacyConsentStatusTypeDao() {
		return privacyConsentStatusTypeDao;
	}

	public ProbandCategoryDao getProbandCategoryDao() {
		return probandCategoryDao;
	}

	public ProbandDao getProbandDao() {
		return probandDao;
	}

	public ProbandListEntryTagDao getProbandListEntryTagDao() {
		return probandListEntryTagDao;
	}

	public ProbandTagDao getProbandTagDao() {
		return probandTagDao;
	}

	HashMap<Long, CriterionProperty> getPropertyMap() {
		if (propertyMap == null) {
			propertyMap = QueryUtil.createCriterionPropertyMap(null, criterionPropertyDao);
		}
		return propertyMap;
	}

	HashMap<Long, CriterionProperty> getPropertyMap(DBModule module) {
		return QueryUtil.createCriterionPropertyMap(module, criterionPropertyDao);
	}

	HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionRestriction> getRestrictionMap() {
		if (restrictionMap == null) {
			restrictionMap = QueryUtil.createCriterionRestrictionMap(criterionRestrictionDao);
		}
		return restrictionMap;
	}

	HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String> getRestrictionNameMap() {
		Locale locale = nameLocale();
		HashMap<org.phoenixctms.ctsms.enumeration.CriterionRestriction, String> names = restrictionNameMaps.get(locale);
		if (names == null) {
			// QueryUtil names them in Locales.USER, the language of this thread's user
			names = QueryUtil.createCriterionRestrictionNameMap(criterionRestrictionDao);
			restrictionNameMaps.putIfAbsent(locale, names);
		}
		return names;
	}

	protected final String getSetOperationExpressionString(ArrayList<CriterionInstantVO> inputTokens) {
		StringBuilder result = new StringBuilder();
		if (inputTokens != null) {
			Iterator<CriterionInstantVO> it = inputTokens.iterator();
			Integer lastSelectStatementIndex = null;
			while (it.hasNext()) {
				CriterionInstantVO token = it.next();
				if (token != null) {
					if (isLeftParenthesis(token)) {
						result.append(QueryUtil.getSetExpressionTieName(
								org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS,
								getTieNameMap()));
					} else if (isRightParenthesis(token)) {
						result.append(QueryUtil.getSetExpressionTieName(
								org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS,
								getTieNameMap()));
					} else if (isOperator(token)) {
						if (isSetOperator(token)) {
							result.append(" ");
							result.append(QueryUtil.getSetExpressionTieName(
									getTieMap().get(token.getTieId()),
									getTieNameMap()));
							result.append(" ");
						}
					} else {
						if (token.getSelectStatementIndex() != null) {
							if (lastSelectStatementIndex == null || !lastSelectStatementIndex.equals(token.getSelectStatementIndex())) {
								result.append(CommonUtil.getSetOperationExpressionSelectLabel(token.getSelectStatementIndex()));
								lastSelectStatementIndex = token.getSelectStatementIndex();
							}
						}
					}
				}
			}
		}
		return result.toString();
	}

	public SponsoringTypeDao getSponsoringTypeDao() {
		return sponsoringTypeDao;
	}

	public StaffCategoryDao getStaffCategoryDao() {
		return staffCategoryDao;
	}

	public StaffDao getStaffDao() {
		return staffDao;
	}

	public StaffStatusTypeDao getStaffStatusTypeDao() {
		return staffStatusTypeDao;
	}

	public StaffTagDao getStaffTagDao() {
		return staffTagDao;
	}

	public SurveyStatusTypeDao getSurveyStatusTypeDao() {
		return surveyStatusTypeDao;
	}

	public TeamMemberRoleDao getTeamMemberRoleDao() {
		return teamMemberRoleDao;
	}

	HashMap<Long, org.phoenixctms.ctsms.enumeration.CriterionTie> getTieMap() {
		if (tieMap == null) {
			tieMap = QueryUtil.createCriterionTieMap(criterionTieDao);
		}
		return tieMap;
	}

	HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, String> getTieNameMap() {
		Locale locale = nameLocale();
		HashMap<org.phoenixctms.ctsms.enumeration.CriterionTie, String> names = tieNameMaps.get(locale);
		if (names == null) {
			names = QueryUtil.createCriterionTieNameMap(criterionTieDao);
			tieNameMaps.putIfAbsent(locale, names);
		}
		return names;
	}

	public TrialDao getTrialDao() {
		return trialDao;
	}

	public TrialStatusTypeDao getTrialStatusTypeDao() {
		return trialStatusTypeDao;
	}

	public TrialTagDao getTrialTagDao() {
		return trialTagDao;
	}

	public JobTypeDao getJobTypeDao() {
		return jobTypeDao;
	}

	public TrialTypeDao getTrialTypeDao() {
		return trialTypeDao;
	}

	public UserDao getUserDao() {
		return userDao;
	}

	private String getValueObjectCriterionValueString(String entityName, Long id, String getNameMethodName) throws ServiceException {
		if (id != null) {
			Object dao;
			Object entity;
			Object vo;
			try {
				dao = getDao(entityName);
				entity = CheckIDUtil.checkEntityId(entityName, id, dao);
				vo = getDaoTransformMethod(entityName, dao).invoke(dao, entity);
			} catch (ServiceException e) {
				throw e;
			} catch (Exception e) {
				throw new IllegalArgumentException(L10nUtil.getMessage(MessageCodes.UNSUPPORTED_ENTITY,
						DefaultMessages.UNSUPPORTED_ENTITY,
						new Object[] { entityName }));
			}
			try {
				return (String) AssociationPath.invoke(getNameMethodName, vo, false);
			} catch (Exception e) {
			}
		}
		return PRETTY_PRINT_EMPTY_VALUE;
	}

	@Override
	protected ValueType getValueType(CriterionInstantVO operand) {
		return WhereTermValueType.VALUE_TYPE;
	}

	@Override
	protected boolean isLeftParenthesis(CriterionInstantVO token) {
		if (token.getTieId() != null) {
			return org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS.equals(getTieMap().get(token.getTieId()));
		}
		return false;
	}

	@Override
	protected boolean isOperator(CriterionInstantVO token) {
		if (token.getTieId() != null) {
			return OPERATORS.containsKey(getTieMap().get(token.getTieId()));
		}
		return false;
	}

	@Override
	protected boolean isRightParenthesis(CriterionInstantVO token) {
		if (token.getTieId() != null) {
			return org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS.equals(getTieMap().get(token.getTieId()));
		}
		return false;
	}

	protected boolean isSetOperator(CriterionInstantVO token) {
		if (token.getTieId() != null) {
			return isSetOperator(getTieMap().get(token.getTieId()));
		}
		return false;
	}

	public void setAddressTypeDao(AddressTypeDao addressTypeDao) {
		this.addressTypeDao = addressTypeDao;
	}

	public void setContactDetailTypeDao(ContactDetailTypeDao contactDetailTypeDao) {
		this.contactDetailTypeDao = contactDetailTypeDao;
	}

	public void setCourseCategoryDao(CourseCategoryDao courseCategoryDao) {
		this.courseCategoryDao = courseCategoryDao;
	}

	public void setCourseDao(CourseDao courseDao) {
		this.courseDao = courseDao;
	}

	public void setCriterionPropertyDao(CriterionPropertyDao criterionPropertyDao) {
		this.criterionPropertyDao = criterionPropertyDao;
	}

	public void setCriterionRestrictionDao(CriterionRestrictionDao criterionRestrictionDao) {
		this.criterionRestrictionDao = criterionRestrictionDao;
	}

	public void setCriterionTieDao(CriterionTieDao criterionTieDao) {
		this.criterionTieDao = criterionTieDao;
	}

	public void setCvSectionDao(CvSectionDao cvSectionDao) {
		this.cvSectionDao = cvSectionDao;
	}

	public void setDepartmentDao(DepartmentDao departmentDao) {
		this.departmentDao = departmentDao;
	}

	public void setEcrfFieldDao(ECRFFieldDao ecrfFieldDao) {
		this.ecrfFieldDao = ecrfFieldDao;
	}

	public void setEcrfDao(ECRFDao ecrfDao) {
		this.ecrfDao = ecrfDao;
	}

	public void setMassMailStatusTypeDao(MassMailStatusTypeDao massMailStatusTypeDao) {
		this.massMailStatusTypeDao = massMailStatusTypeDao;
	}

	public void setMassMailTypeDao(MassMailTypeDao massMailTypeDao) {
		this.massMailTypeDao = massMailTypeDao;
	}

	public void setInputFieldDao(InputFieldDao inputFieldDao) {
		this.inputFieldDao = inputFieldDao;
	}

	public void setInputFieldSelectionSetValueDao(InputFieldSelectionSetValueDao inputFieldSelectionSetValueDao) {
		this.inputFieldSelectionSetValueDao = inputFieldSelectionSetValueDao;
	}

	public void setInquiryDao(InquiryDao inquiryDao) {
		this.inquiryDao = inquiryDao;
	}

	public void setInventoryCategoryDao(InventoryCategoryDao inventoryCategoryDao) {
		this.inventoryCategoryDao = inventoryCategoryDao;
	}

	public void setInventoryDao(InventoryDao inventoryDao) {
		this.inventoryDao = inventoryDao;
	}

	public void setInventoryStatusTypeDao(InventoryStatusTypeDao inventoryStatusTypeDao) {
		this.inventoryStatusTypeDao = inventoryStatusTypeDao;
	}

	public void setInventoryTagDao(InventoryTagDao inventoryTagDao) {
		this.inventoryTagDao = inventoryTagDao;
	}

	public void setMassMailDao(MassMailDao massMailDao) {
		this.massMailDao = massMailDao;
	}

	public void setPrivacyConsentStatusTypeDao(PrivacyConsentStatusTypeDao privacyConsentStatusTypeDao) {
		this.privacyConsentStatusTypeDao = privacyConsentStatusTypeDao;
	}

	public void setProbandCategoryDao(ProbandCategoryDao probandCategoryDao) {
		this.probandCategoryDao = probandCategoryDao;
	}

	public void setProbandDao(ProbandDao probandDao) {
		this.probandDao = probandDao;
	}

	public void setProbandListEntryTagDao(ProbandListEntryTagDao probandListEntryTagDao) {
		this.probandListEntryTagDao = probandListEntryTagDao;
	}

	public void setProbandTagDao(ProbandTagDao probandTagDao) {
		this.probandTagDao = probandTagDao;
	}

	public void setSponsoringTypeDao(SponsoringTypeDao sponsoringTypeDao) {
		this.sponsoringTypeDao = sponsoringTypeDao;
	}

	public void setStaffCategoryDao(StaffCategoryDao staffCategoryDao) {
		this.staffCategoryDao = staffCategoryDao;
	}

	public void setStaffDao(StaffDao staffDao) {
		this.staffDao = staffDao;
	}

	public void setStaffStatusTypeDao(StaffStatusTypeDao staffStatusTypeDao) {
		this.staffStatusTypeDao = staffStatusTypeDao;
	}

	public void setStaffTagDao(StaffTagDao staffTagDao) {
		this.staffTagDao = staffTagDao;
	}

	public void setSurveyStatusTypeDao(SurveyStatusTypeDao surveyStatusTypeDao) {
		this.surveyStatusTypeDao = surveyStatusTypeDao;
	}

	public void setTeamMemberRoleDao(TeamMemberRoleDao teamMemberRoleDao) {
		this.teamMemberRoleDao = teamMemberRoleDao;
	}

	public void setTrialDao(TrialDao trialDao) {
		this.trialDao = trialDao;
	}

	public void setTrialStatusTypeDao(TrialStatusTypeDao trialStatusTypeDao) {
		this.trialStatusTypeDao = trialStatusTypeDao;
	}

	public void setTrialTagDao(TrialTagDao trialTagDao) {
		this.trialTagDao = trialTagDao;
	}

	public void setJobTypeDao(JobTypeDao jobTypeDao) {
		this.jobTypeDao = jobTypeDao;
	}

	public void setTrialTypeDao(TrialTypeDao trialTypeDao) {
		this.trialTypeDao = trialTypeDao;
	}

	public void setUserDao(UserDao userDao) {
		this.userDao = userDao;
	}

	private void tokenToPrettyString(CriterionInstantVO token, StringBuilder result, boolean resolveCriterionValues, boolean obfuscateCriterions, boolean readable)
			throws ServiceException {
		if (isLeftParenthesis(token) || isRightParenthesis(token) || isOperator(token)) {
			result.append(getTieNameMap().get(getTieMap().get(token.getTieId())));
		} else {
			CriterionProperty property = getPropertyMap().get(token.getPropertyId());
			if (property != null) {
				result.append(L10nUtil.getCriterionPropertyName(Locales.USER, property.getNameL10nKey()));
			}
			org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction = getRestrictionMap().get(token.getRestrictionId());
			if (restriction != null) {
				result.append(" ");
				result.append(getRestrictionNameMap().get(restriction));
			}
			if (property != null && !org.phoenixctms.ctsms.enumeration.CriterionValueType.NONE.equals(property.getValueType())) {
				result.append(" ");
				String criterionValue;
				if (obfuscateCriterions && OmittedFields.isOmitted(property.getProperty())) {
					criterionValue = CoreUtil.OBFUSCATED_STRING;
				} else if (resolveCriterionValues) {
					try {
						criterionValue = getResolvedCriterionValueString(token, property, obfuscateCriterions);
						if (readable && !isReadableName(token, property, criterionValue)) {
							criterionValue = token.getLongValue().toString();
						}
					} catch (ServiceException e) {
						e.setData(token.getPosition());
						throw e;
					}
				} else {
					criterionValue = getCriterionValueString(token, property);
				}
				if (CriterionText.isLikePattern(property, restriction)) {
					criterionValue = CommonUtil.escapeLineBreaks(criterionValue);
				}
				result.append(criterionValue);
			}
		}
	}

	@Override
	protected String tokenToString(CriterionInstantVO token, Object... args) {
		if (isOperator(token)) {
			return getTieMap().get(token.getTieId()).name();
		} else {
			StringBuilder result = new StringBuilder();
			CriterionProperty property = getPropertyMap().get(token.getPropertyId());
			result.append("<");
			if (token.getPosition() != null) {
				result.append(token.getPosition());
				result.append(": ");
			}
			result.append(property == null ? null : property.getProperty());
			result.append(" ");
			org.phoenixctms.ctsms.enumeration.CriterionRestriction restriction = getRestrictionMap().get(token.getRestrictionId());
			result.append(restriction == null ? null : restriction.name());
			if (property != null && !CriterionValueType.NONE.equals(property.getValueType())) {
				result.append(" ");
				if (getObfuscateCriterionsArg(args) && OmittedFields.isOmitted(property.getProperty())) {
					result.append(CoreUtil.OBFUSCATED_STRING);
				} else {
					result.append(getCriterionValueString(token, property));
				}
			}
			result.append(">");
			return result.toString();
		}
	}

	@Override
	protected ArrayList<CriterionInstantVO> unFoldTokens(ArrayList<CriterionInstantVO> inputTokens) {
		ArrayList<CriterionInstantVO> unfolded;
		if (inputTokens != null && inputTokens.size() > 0) {
			unfolded = new ArrayList<CriterionInstantVO>(inputTokens.size());
			Iterator<CriterionInstantVO> it = inputTokens.iterator();
			while (it.hasNext()) {
				CriterionInstantVO criterion = it.next();
				if (criterion != null) {
					if (criterion.getTieId() != null && criterion.getPropertyId() != null) {
						CriterionInstantVO operator = new CriterionInstantVO();
						CriterionInstantVO value = new CriterionInstantVO();
						operator.setTieId(criterion.getTieId());
						operator.setPosition(criterion.getPosition());
						operator.setSelectStatementIndex(criterion.getSelectStatementIndex());
						value.copy(criterion);
						value.setTieId(null);
						unfolded.add(operator);
						unfolded.add(value);
					} else {
						unfolded.add(criterion);
					}
				}
			}
		} else {
			unfolded = new ArrayList<CriterionInstantVO>();
		}
		return unfolded;
	}

	public VisitDao getVisitDao() {
		return visitDao;
	}

	public void setVisitDao(VisitDao visitDao) {
		this.visitDao = visitDao;
	}

	public ProbandGroupDao getProbandGroupDao() {
		return probandGroupDao;
	}

	public void setProbandGroupDao(ProbandGroupDao probandGroupDao) {
		this.probandGroupDao = probandGroupDao;
	}

	public VisitScheduleItemDao getVisitScheduleItemDao() {
		return visitScheduleItemDao;
	}

	public void setVisitScheduleItemDao(VisitScheduleItemDao visitScheduleItemDao) {
		this.visitScheduleItemDao = visitScheduleItemDao;
	}
}
