package org.phoenixctms.ctsms.selenium.proband;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValue;
import org.phoenixctms.ctsms.enumeration.AuthenticationType;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.enumeration.PermissionProfile;
import org.phoenixctms.ctsms.selenium.SeleniumTestBase;
import org.phoenixctms.ctsms.service.proband.ProbandService;
import org.phoenixctms.ctsms.service.shared.JobService;
import org.phoenixctms.ctsms.service.shared.SearchService;
import org.phoenixctms.ctsms.service.shared.SelectionSetService;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.service.trial.TrialService;
import org.phoenixctms.ctsms.test.InputFieldValuesEnum;
import org.phoenixctms.ctsms.test.InputFieldsEnum;
import org.phoenixctms.ctsms.test.Random;
import org.phoenixctms.ctsms.test.SearchCriteriaEnum;
import org.phoenixctms.ctsms.test.SearchCriterion;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.ServiceUtil;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CriteriaInVO;
import org.phoenixctms.ctsms.vo.CriteriaOutVO;
import org.phoenixctms.ctsms.vo.DepartmentVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InquiryInVO;
import org.phoenixctms.ctsms.vo.InquiryOutVO;
import org.phoenixctms.ctsms.vo.InquiryValueOutVO;
import org.phoenixctms.ctsms.vo.JobFileVO;
import org.phoenixctms.ctsms.vo.JobOutVO;
import org.phoenixctms.ctsms.vo.PasswordInVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryInVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.TrialInVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.UserInVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.vo.VisitInVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@Listeners(CandidateSelectionTest.class)
public class CandidateSelectionTest extends SeleniumTestBase {

	private String departmentPassword;
	private DepartmentVO department;
	private String userName;
	private String userPassword;
	private TrialOutVO trial;
	private String criteriaCategory;
	private AuthenticationVO auth;
	// an inquiry assigned to two visits: a subject has one value per visit
	private final static String VISIT_INQUIRY_CATEGORY = "99 - visits";
	private final static String PLAIN_INQUIRY_CATEGORY = "01 - no visit";
	private final static String[] VISIT_TOKENS = { "V1", "V2" };
	private final static String[] VISIT_VALUES = { "11", "22" };
	private final static int FILE_DOWNLOAD_TIMEOUT_MS = 60_000;
	private final static Pattern FILE_NAME_ID_REGEXP = Pattern.compile("'([0-9a-z._-]+)' \\(file ID (\\d+)\\)");
	private VisitOutVO[] visits = new VisitOutVO[VISIT_TOKENS.length];
	private InputFieldOutVO visitInquiryField;
	private InquiryOutVO visitInquiry;
	private TrialOutVO visitTrial;
	private InputFieldOutVO plainInquiryField;
	private InquiryOutVO plainInquiry;
	private final static String PLAIN_VALUE = "33";
	private String exportInquirySetupFile;
	// less probands for a quicker local run:
	private final static int PROBAND_COUNT = Integer.getInteger("ctsms.test.probandcount", 10);
	private final static String INQUIRY_FILE = "inquiries.xls";
	private final static long INQUIRY_COUNT = 36l;
	private Set<Long> probandIds = new LinkedHashSet<Long>(PROBAND_COUNT);
	private Long probandId;
	private Set<Long> actualProbandIds = new LinkedHashSet<Long>(PROBAND_COUNT);
	private Map<SearchCriteria, LinkedHashSet<Long>> expectedProbandIdsMap = new HashMap<SearchCriteria, LinkedHashSet<Long>>();
	private Random random = new Random();

	private enum InputFields implements InputFieldsEnum {

		CST_HEIGHT("Körpergröße"),
		CST_WEIGHT("Körpergewicht"),
		CST_BMI("Body Mass Index"),
		CST_SMOKER_YN("Raucher J/N"),
		CST_CIGARETTES_PER_DAY("Zigaretten pro Tag"),
		CST_VEIN_CONDITION_PROBAND("Venenstatus (Proband)"),
		CST_VEIN_CONDITION_PYSICIAN("Venenstatus (Arzt)"),
		CST_NOTE("Anmerkung"),
		CST_UNDERLYING_DISEASE("Grunderkrankung"),
		CST_DIABETES_THERAPY("Diabetestherapie"),
		CST_CSII_TRADE_MARK("Pumpenmarke"),
		CST_CSII_TRADE_MARK_OTHER("Diabetestherapie (andere)"),
		CST_SENSOR_THERAPY("Sensortherapie"),
		CST_SENSOR_TRADE_MARK("Sensormarke"),
		CST_BOLUS_INSULIN("Bolusinsulin"),
		CST_BOLUS_INSULIN_IU_BE("Bolusinsulin IU/BE"),
		CST_BOLUS_INSULIN_TDD("Bolusinsulin TDD"),
		CST_BASAL_INSULIN("Basalinsulin"),
		CST_BASAL_INSULIN_TDD("Basalinsulin TDD"),
		CST_MIXED_INSULIN("Mischinsulin"),
		CST_MIXED_INSULIN_TDD("Mischinsulin TDD"),
		CST_OAD_METFORMIN("Orale Antidiabetika-Metformin"),
		CST_OAD_METFORMIN_TDD("Metformin TDD"),
		CST_OAD_OTHER("OAD - Andere"),
		CST_OTHER_MEDICATION("Weitere Medikamente"),
		CST_DIABETES_SINCE("Diabetes bekannt seit"),
		CST_HBA1C_MMOLPERMOL("HbA1C in mmol/mol"),
		CST_HBA1C_PERCENT("HbA1C in prozent"),
		CST_C_PEPTIDE("C-Peptid"), // µg/l
		CST_RECRUITED_FROM("Geworben durch"),
		CST_SUBJECT_FILE("ProbandInnenakte"),
		CST_DISTANCE("Entfernung"),
		CST_UPDATED("Aktualisierung"),
		CST_UPDATED_DATE("Aktualisierung Datum");

		private final String value;

		private InputFields(final String value) {
			this.value = value;
		}

		@Override
		public String toString() {
			return value;
		}
	}

	private enum InputFieldValues implements InputFieldValuesEnum {

		CST_CIGARETTES_BELOW_5("Unter 5"),
		CST_CIGARETTES_5_20("5-20"),
		CST_CIGARETTES_20_40("20-40"),
		CST_CIGARETTES_ABOVE_40("über 40"),
		CST_VEIN_CONDITION_PYSICIAN_1("1: Sehr gut = mehrere starke Venen auf beiden Armen"),
		CST_VEIN_CONDITION_PYSICIAN_2("2: Gut = punktierbare Venen tastbar/sichtbar auf beiden Armen"),
		CST_VEIN_CONDITION_PYSICIAN_3("3: Schlecht = ein-zwei Venen, Venflon fraglich"),
		CST_VEIN_CONDITION_PYSICIAN_4("4: Sehr schlecht = kein Venflon möglich"),
		CST_VEIN_CONDITION_PROBAND_GOOD("gut"),
		CST_VEIN_CONDITION_PROBAND_MEDIOCRE("mittel"),
		CST_VEIN_CONDITION_PROBAND_BAD("schlecht"),
		CST_DIABETES_TYPE_1("Diabetes Typ I"),
		CST_DIABETES_TYPE_2("Diabetes Typ II"),
		CST_DIABETES_TYPE_UNKNOWN("Diabetestyp unbekannt"),
		CST_DIABETES_TYPE_OTHER("Diabetestyp anders"),
		CST_HEALTHY("Gesund"),
		CST_CSII("Insulinpumpe (CSII)"),
		CST_MDI_IIT("Basal-Bolus Therapie (MDI/IIT)"),
		CST_MDI_IIT_OAD("Basal-Bolus Therapie + Orale Antidiabetika (OAD)"),
		CST_PRANDIAL("Prandiale Insulintherapie"),
		CST_MIXED_INSULIN("Mischinsulintherapie"),
		CST_BASAL_INSULIN("Basalinsulintherapie"),
		CST_OAD("Orale Antidiabetika (OAD)"),
		CST_OAD_BASAL("Orale Antidiabetika (OAD) + Basalinsulin"),
		CST_OAD_BOLUS("Orale Antidiabetika (OAD) + Bolusinsulin"),
		CST_OAD_MIXED("Orale Antidiabetika (OAD) + Mischinsulin"),
		CST_CSII_OAD("Insulinpumpe (CSII)+OAD"),
		CST_MEDTRONIC("Medtronic (640G, Paradigm, Minimed)"),
		CST_ANIMAS("Animas (Vibe)"),
		CST_YPSOMED("Ypsomed (Omnipod)"),
		CST_ROCHE("Roche (Insight, Spirit Combo)"),
		CST_NO_SENSOR("kein Sensor"),
		CST_CGM("CGM (continous glucose measurement)"),
		CST_FGM("FGM (flash glucose measurement) Libre"),
		CST_ACTRAPID("Actrapid"),
		CST_APIDRA("Apidra"),
		CST_HUMALOG("Humalog"),
		CST_HUMINSULIN_LILLY_NORMAL("Huminsulin Lilly Normal"),
		CST_INSUMAN_RAPID("Insuman Rapid"),
		CST_NOVORAPID("Novorapid"),
		CST_BOLUS_INSULIN_OTHER("Andere"),
		CST_FIASP("Fiasp"),
		CST_LEVEMIR("Levemir"),
		CST_LANTUS("Lantus"),
		CST_HUMINSULIN_LILLY_BASAL("Huminsulin Lilly Basal"),
		CST_INSULATARD("Insulatard"),
		CST_INSUMAN_BASAL("Insuman Basal"),
		CST_TRESIBA("Tresiba"),
		CST_BASAL_INSULIN_OTHER("Andere"),
		CST_TOUJEO("Toujeo"),
		CST_HUMALOG_MIX_25("Humalog Mix 25"),
		CST_HUMALOG_MIX_50("Humalog Mix 50"),
		CST_HUMINSULIN_LILLY_PROFIL_3("Huminsulin Lilly Profil III"),
		CST_INSUMAN_COMB_25("Insuman Comb 25"),
		CST_INSUMAN_COMB_50("Insuman Comb 50"),
		CST_MIXTARD_30("Mixtard 30"),
		CST_MIXTARD_50("Mixtard 50"),
		CST_NOVOMIX_30("Novomix 30"),
		CST_NOVOMIX_70("Novomix 70"),
		CST_MIXED_INSULIN_OTHER("Andere"),
		CST_SULFONYLUREAS("Sulfonylharnstoffe (Amaryl, Daonil, Diamicron, Gliclazid, Glimepirid, Glucobene, Glurenorm, Minidiab)"),
		CST_ALPHA_GLUCOSIDASE_INHIBITORS("Alpha-Glukosidasehemmer (Diastabol, Glucobay)"),
		CST_GLINIDE("Glinide (Repaglinid, Starlix)"),
		CST_GLITAZONE("Glitazone (Actos, Diabetalan, Pioglitazon)"),
		CST_GLIPTINE("Gliptine/DPP-4-Inhibitoren (Galvus, Januvia, Onglyza, Tesavel, Trajenta, Vipdomet)"),
		CST_INCRETINE("GLP1-Analoga/Inkretine (Byetta, Lyxumia, Victoza)"),
		CST_GLIFLOZINE("SGLT2-Inhibitoren/Gliflozine (Forxiga, Jardiance)"),
		CST_METFORMIN_GLIPTINE("Kombination Metformin + Gliptin (Eucreas, Janumet, Jentadueto, Komboglyze, Velmetia)"),
		CST_METFORMIN_GLITAZONE("Kombination Metformin + Glitazon (Competact)"),
		CST_GLITAZONE_GLIMEPIRID("Kombination Glitazon + Glimepirid (Sulfonylharnstoff) (Tandemact)"),
		CST_OAD_OTHER("Andere OAD´s (bitte im Komentarfeld angeben)"),
		CST_METFORMIN_DAPAGLIFLOZINE("Metformin + Dapagliflozine (Xigduo)"),
		CST_ANTIHYPERTENSIVE_DRUGS("Antihypertensive Medikamente"),
		CST_LIPID_LOWERING_DRUGS("Lipidsenkende Medikamente"),
		CST_ANTICOAGULANT_DRUGS("Gerinnungshemmende Medikamente"),
		CST_PSYCHOTROPIC_DRUGS("Psychopharmaka"),
		CST_CORTISONE("Kortison"),
		CST_SUBJECT_FILE_YES("Ja"),
		CST_SUBJECT_FILE_NO("Nein"),
		CST_UPDATED_DONE("erledigt"),
		CST_UPDATED_PENDING("noch nicht erfolgt"),
		CST_UPDATED_UNREACHABLE("Proband nicht erreicht");

		private final String value;

		private InputFieldValues(final String value) {
			this.value = value;
		}

		@Override
		public String toString() {
			return value;
		}
	}

	public enum SearchCriteria implements SearchCriteriaEnum {

		DEPARTMENT_PROBANDS("department probands"),
		DISEASE("probands with particular disease"),
		DISEASE_THERAPY("probands with particular disease and particular therapy");

		private final String value;

		private SearchCriteria(final String value) {
			this.value = value;
		}

		@Override
		public String toString() {
			return value;
		}
	}

	@BeforeClass(description = "Create a department for test user, subjects and trial.")
	public void init_00_setup_department() throws Exception {
		String departmentName = "dept-" + getTestId();
		departmentPassword = departmentName;
		department = getTestDataProvider().createDepartment(departmentName, true, departmentPassword);
	}

	@BeforeClass(description = "Create a test user.")
	public void init_01_setup_user() throws Exception {
		userName = "user-" + getTestId();
		userPassword = userName;
		UserOutVO user = createUser(userName, userPassword, department.getId(), departmentPassword);
		setProviderAuth(userName, userPassword);
		auth = createAuth(userName, userPassword);
	}

	@BeforeClass(description = "Create a test trial.")
	public void init_02_setup_trial() throws Exception {
		String trialName = "trial-" + getTestId();
		trial = createTrial(trialName, department.getId());
	}

	@Test(description = "Try to open the trial page of the Phoenix CTMS test instance. It will redirect to the login page at first.")
	public void test_01_open_trial_page() {
		load(getUrl("/trial/trial.jsf?trialid=" + trial.getId()));
	}

	@Test(description = "Log in with the user created for this test.")
	public void test_02_login() {
		login(userName, userPassword);
	}

	@Test(description = "Execute trial job for importing the test inquiry form setup (inquiries.xls).")
	public void test_03_import_inquiry_setup_job() throws Throwable {
		clickTab("tabView:trialjobs");
		String job = "import inquiry setup";
		clickJobTypeSelectOneRadio("tabView:trialjob_form", job);
		uploadFile("tabView:trialjob_form:jobFileUpload", getResourceFilePath(INQUIRY_FILE));
		waitForUploadSuccessful("tabView:trialjob_form");
		clickButton("tabView:trialjob_form:addJob");
		if (waitForAddOperationSuccessful("tabView:trialjob_form")) {
			if (waitForJobSuccessful("tabView:trialjob_form", 60l)) {
				long inquiryCount = getTestDataProvider().getInquiryCount(trial);
				if (inquiryCount == INQUIRY_COUNT) {
					testOK(inquiryCount + " inquiries imported");
					return;
				}
				testFailed(inquiryCount + " inquiries imported, " + INQUIRY_COUNT + " expected");
				return;
			}
		}
		testFailed(job + " failed");
	}

	@Test(description = "Setup the test search criteria.")
	public void test_04_setup_proband_criteria() throws Throwable {
		criteriaCategory = getTestId();
		ArrayList<CriteriaOutVO> criterias = createCriterias(criteriaCategory);
	}

	@Test(description = "Open the proband page of the Phoenix CTMS test instance.")
	public void test_05_open_proband_page() {
		load(getUrl("/proband/proband.jsf"));
	}

	@Test(description = "Create a blinded subject that belongs to the departement created for this testclass. The subject alias look like \"subject-xxx\".")
	public void test_06_create_proband() {
		String subjectId = "subject-" + String.format("%03d", probandIds.size() + 1) + "-" + getTestId();
		info("subject id: " + subjectId);
		clickCheckbox("tabView:probandmain_form:blinded");
		sendKeys("tabView:probandmain_form:alias", subjectId);
		clickButton("tabView:probandmain_form:add");
		if (waitForAddOperationSuccessful("tabView:probandmain_form")) {
			probandId = getProbandIdFromProbandEntityWindowName(getWindowName());
			testOK("proband ID " + probandId.toString() + " created: " + subjectId);
			probandIds.add(probandId);
			return;
		} else {
			testFailed("creating proband failed: " + subjectId);
			return;
		}
	}

	@Test(description = "Open the test inquiry form for the created subject.")
	public void test_07_load_inquiry_form() {
		clickTab("tabView:inquiryvalues");
		clickSelectOneMenu("tabView:inquiryvalue_form:inquiriestrial", trial.getName());
	}

	@Test(description = "Fill in values for the test inquiry form of the created subject.")
	public void test_08_enter_inquiry_values() {
		String formId = "tabView:inquiryvalue_form";
		//01 - Basisinformation
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_HEIGHT.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_WEIGHT.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_BMI.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickCheckbox(getFieldIdByLabel(formId, InputFields.CST_SMOKER_YN.toString()));
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectOneMenu(getFieldIdByLabel(formId, InputFields.CST_CIGARETTES_PER_DAY.toString()),
						InputFieldValues.CST_CIGARETTES_BELOW_5.toString());
				//clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_CIGARETTES_PER_DAY.toString()), InputFieldValues.CST_CIGARETTES_5_20.toString());
				//clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_CIGARETTES_PER_DAY.toString()), InputFieldValues.CST_CIGARETTES_20_40.toString());
				//clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_CIGARETTES_PER_DAY.toString()), InputFieldValues.CST_CIGARETTES_ABOVE_40.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectOneMenu(getFieldIdByLabel(formId, InputFields.CST_VEIN_CONDITION_PROBAND.toString()),
						InputFieldValues.CST_VEIN_CONDITION_PROBAND_GOOD.toString());
				//clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_VEIN_CONDITION_PROBAND.toString()), InputFieldValues.CST_VEIN_CONDITION_PROBAND_MEDIOCRE.toString());
				//clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_VEIN_CONDITION_PROBAND.toString()), InputFieldValues.CST_VEIN_CONDITION_PROBAND_BAD.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectOneMenu(getFieldIdByLabel(formId, InputFields.CST_VEIN_CONDITION_PYSICIAN.toString()),
						InputFieldValues.CST_VEIN_CONDITION_PYSICIAN_1.toString());
				//clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_VEIN_CONDITION_PYSICIAN.toString()), InputFieldValues.CST_VEIN_CONDITION_PYSICIAN_2.toString());
				//clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_VEIN_CONDITION_PYSICIAN.toString()), InputFieldValues.CST_VEIN_CONDITION_PYSICIAN_3.toString());
				//clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_VEIN_CONDITION_PYSICIAN.toString()), InputFieldValues.CST_VEIN_CONDITION_PYSICIAN_4.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdBySectionPositionName("01 - Basisinformation", 8, InputFields.CST_NOTE.name()), "123");
			}
		}.enter();
		//02 - Medikamentöse Therapie
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				if (random.getRandomBoolean(50)) {
					clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_UNDERLYING_DISEASE.toString()), InputFieldValues.CST_DIABETES_TYPE_1.toString());
					addExpectedProbandId(SearchCriteria.DISEASE);
					addExpectedProbandId(SearchCriteria.DISEASE_THERAPY);
				}
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_UNDERLYING_DISEASE.toString()), InputFieldValues.CST_DIABETES_TYPE_2.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_UNDERLYING_DISEASE.toString()),
						InputFieldValues.CST_DIABETES_TYPE_UNKNOWN.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_UNDERLYING_DISEASE.toString()), InputFieldValues.CST_DIABETES_TYPE_OTHER.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_UNDERLYING_DISEASE.toString()), InputFieldValues.CST_HEALTHY.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				if (random.getRandomBoolean(50)) {
					clickSelectOneMenu(getFieldIdByLabel(formId, InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_MDI_IIT_OAD.toString());
				} else {
					removeExpectedProbandId(SearchCriteria.DISEASE_THERAPY);
				}
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_CSII.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_MDI_IIT.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_MDI_IIT_OAD.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_PRANDIAL.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_MIXED_INSULIN.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_BASAL_INSULIN.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_OAD.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_OAD_BASAL.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_OAD_BOLUS.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_OAD_MIXED.toString());
				//				clickSelectOneMenu(getFieldIdByLabel(formId,InputFields.CST_DIABETES_THERAPY.toString()), InputFieldValues.CST_CSII_OAD.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdBySectionPositionName("02 - Medikamentöse Therapie", 3, InputFields.CST_NOTE.name()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_CSII_TRADE_MARK.toString()), InputFieldValues.CST_MEDTRONIC.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_CSII_TRADE_MARK.toString()), InputFieldValues.CST_ANIMAS.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_CSII_TRADE_MARK.toString()), InputFieldValues.CST_YPSOMED.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_CSII_TRADE_MARK.toString()), InputFieldValues.CST_ROCHE.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_CSII_TRADE_MARK_OTHER.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_SENSOR_THERAPY.toString()), InputFieldValues.CST_NO_SENSOR.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_SENSOR_THERAPY.toString()), InputFieldValues.CST_CGM.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_SENSOR_THERAPY.toString()), InputFieldValues.CST_FGM.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_SENSOR_TRADE_MARK.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN.toString()), InputFieldValues.CST_ACTRAPID.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN.toString()), InputFieldValues.CST_APIDRA.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN.toString()), InputFieldValues.CST_HUMALOG.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN.toString()), InputFieldValues.CST_HUMINSULIN_LILLY_NORMAL.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN.toString()), InputFieldValues.CST_INSUMAN_RAPID.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN.toString()), InputFieldValues.CST_NOVORAPID.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN.toString()), InputFieldValues.CST_BOLUS_INSULIN_OTHER.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN.toString()), InputFieldValues.CST_FIASP.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN_IU_BE.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_BOLUS_INSULIN_TDD.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BASAL_INSULIN.toString()), InputFieldValues.CST_LEVEMIR.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BASAL_INSULIN.toString()), InputFieldValues.CST_LANTUS.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BASAL_INSULIN.toString()), InputFieldValues.CST_HUMINSULIN_LILLY_BASAL.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BASAL_INSULIN.toString()), InputFieldValues.CST_INSULATARD.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BASAL_INSULIN.toString()), InputFieldValues.CST_INSUMAN_BASAL.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BASAL_INSULIN.toString()), InputFieldValues.CST_TRESIBA.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BASAL_INSULIN.toString()), InputFieldValues.CST_BASAL_INSULIN_OTHER.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_BASAL_INSULIN.toString()), InputFieldValues.CST_TOUJEO.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_BASAL_INSULIN_TDD.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()), InputFieldValues.CST_HUMALOG_MIX_25.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()), InputFieldValues.CST_HUMALOG_MIX_50.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()),
						InputFieldValues.CST_HUMINSULIN_LILLY_PROFIL_3.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()), InputFieldValues.CST_INSUMAN_COMB_25.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()), InputFieldValues.CST_INSUMAN_COMB_50.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()), InputFieldValues.CST_MIXTARD_30.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()), InputFieldValues.CST_MIXTARD_50.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()), InputFieldValues.CST_NOVOMIX_30.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()), InputFieldValues.CST_NOVOMIX_70.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN.toString()), InputFieldValues.CST_MIXED_INSULIN_OTHER.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_MIXED_INSULIN_TDD.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickCheckbox(getFieldIdByLabel(formId, InputFields.CST_OAD_METFORMIN.toString()));
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_OAD_METFORMIN_TDD.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_SULFONYLUREAS.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_ALPHA_GLUCOSIDASE_INHIBITORS.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_GLINIDE.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_GLITAZONE.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_GLIPTINE.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_INCRETINE.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_GLIFLOZINE.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_METFORMIN_GLIPTINE.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_METFORMIN_GLITAZONE.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_GLITAZONE_GLIMEPIRID.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_OAD_OTHER.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OAD_OTHER.toString()), InputFieldValues.CST_METFORMIN_DAPAGLIFLOZINE.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OTHER_MEDICATION.toString()),
						InputFieldValues.CST_ANTIHYPERTENSIVE_DRUGS.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OTHER_MEDICATION.toString()), InputFieldValues.CST_LIPID_LOWERING_DRUGS.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OTHER_MEDICATION.toString()), InputFieldValues.CST_ANTICOAGULANT_DRUGS.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OTHER_MEDICATION.toString()), InputFieldValues.CST_PSYCHOTROPIC_DRUGS.toString());
				clickSelectMany(getFieldIdByLabel(formId, InputFields.CST_OTHER_MEDICATION.toString()), InputFieldValues.CST_CORTISONE.toString());
			}
		}.enter();
		//03 - Sonstiges
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_DIABETES_SINCE.toString()), "2022-10-10");
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_DIABETES_SINCE.toString()), Keys.ESCAPE); //close the dateselector popup as it can hide a button to click next
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_HBA1C_PERCENT.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_HBA1C_MMOLPERMOL.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_C_PEPTIDE.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdBySectionPositionName("03 - Sonstiges", 5, InputFields.CST_NOTE.name()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_RECRUITED_FROM.toString()), "123");
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectOneMenu(getFieldIdByLabel(formId, InputFields.CST_SUBJECT_FILE.toString()), InputFieldValues.CST_SUBJECT_FILE_YES.toString());
				clickSelectOneMenu(getFieldIdByLabel(formId, InputFields.CST_SUBJECT_FILE.toString()), InputFieldValues.CST_SUBJECT_FILE_NO.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_DISTANCE.toString()), "123");
			}
		}.enter();
		//04 - Aktualisierung der Daten
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				clickSelectOneRadio(getFieldIdByLabel(formId, InputFields.CST_UPDATED.toString()), InputFieldValues.CST_UPDATED_DONE.toString());
				//clickSelectOneRadio(getFieldIdByLabel(formId,InputFields.CST_UPDATED.toString()),InputFieldValues.CST_UPDATED_PENDING.toString());
				//clickSelectOneRadio(getFieldIdByLabel(formId,InputFields.CST_UPDATED.toString()),InputFieldValues.CST_UPDATED_UNREACHABLE.toString());
			}
		}.enter();
		new InquiryFormFieldEntry() {

			@Override
			protected void entry() {
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_UPDATED_DATE.toString()), "2022-10-10");
				sendKeys(getFieldIdByLabel(formId, InputFields.CST_UPDATED_DATE.toString()), Keys.ESCAPE); //close the dateselector popup as it can hide a button to click next
			}
		}.enter();
		clickButton(formId + ":update");
		if (waitForUpdateOperationSuccessful(formId)) {
			//createScreenshot();
			addExpectedProbandId(SearchCriteria.DEPARTMENT_PROBANDS);
			info("download inquiry form pdf");
			clickSplitButton(getSplitButtonIdByLabel(formId, "All inquiry forms"), trial.getName());
			testOK("inquiry values saved");
			return;
		} else {
			testFailed("saving inquiry values failed");
			return;
		}
	}

	private LinkedHashSet<Long> getExpectedProbandIds(SearchCriteria criteria) {
		LinkedHashSet<Long> probandIds;
		if (expectedProbandIdsMap.containsKey(criteria)) {
			probandIds = expectedProbandIdsMap.get(criteria);
		} else {
			probandIds = new LinkedHashSet<Long>();
			expectedProbandIdsMap.put(criteria, probandIds);
		}
		return probandIds;
	}
	//	private boolean isProbandIdExpected(SearchCriteria criteria) {
	//		return getExpectedProbandIds(criteria).contains(probandId);
	//	}

	private boolean addExpectedProbandId(SearchCriteria criteria) {
		return getExpectedProbandIds(criteria).add(probandId);
	}

	private boolean removeExpectedProbandId(SearchCriteria criteria) {
		return getExpectedProbandIds(criteria).remove(probandId);
	}

	@Test(description = "Create more subjects, and populate their inquiry forms.")
	public void test_09_create_probands() {
		for (int i = 2; i <= PROBAND_COUNT; i++) {
			//info("entering proband " + i + "...");
			clickMenuItem("menubar_form:newEntityMenuItem_proband");
			closeWindow(getWindowName());
			switchToWindow(getNewProbandEntityWindowName());
			test_06_create_proband();
			createScreenshot();
			test_07_load_inquiry_form();
			test_08_enter_inquiry_values();
		}
		Iterator<Entry<SearchCriteria, LinkedHashSet<Long>>> it = expectedProbandIdsMap.entrySet().iterator();
		while (it.hasNext()) {
			Entry<SearchCriteria, LinkedHashSet<Long>> entry = it.next();
			info(entry.getKey().toString() + ": " + entry.getValue().toString());
		}
	}

	private void openSearch(SearchCriteria criteria) throws Throwable {
		load(getUrl("/proband/probandSearch.jsf?criteriaid=" + getCriteria(criteria, criteriaCategory).getId()));
	}

	public void checkSearchResultSize(SearchCriteria criteria) throws Throwable {
		setSkipScreenshot(true);
		info("performing search '" + criteria.toString() + "'");
		clickButton(getButtonIdByLabel("search_form", "Perform search"));
		Long count = getCountFromDatatableHead("search_form:proband_result_list");
		if (getExpectedProbandIds(criteria).size() == count) {
			testOK("search returns expected number of items");
			return;
		} else {
			testFailed("search returns different number (" + count + ") of items (" + getExpectedProbandIds(criteria).size() + ")");
			return;
		}
	}

	public void checkSearchAllExpectedProbands(SearchCriteria criteria) throws Throwable {
		setSkipScreenshot(true);
		actualProbandIds.clear();
		do {
			actualProbandIds.addAll(getDatatableRowIds("search_form:proband_result_list"));
		} while (clickDatatableNextPage("search_form:proband_result_list"));
		LinkedHashSet<Long> diff = new LinkedHashSet<Long>();
		diff.addAll(getExpectedProbandIds(criteria));
		diff.removeAll(actualProbandIds);
		if (diff.size() == 0) {
			testOK("search returned all expected probands");
			return;
		} else {
			testFailed("search did not return expected proband IDs: " + diff.toString());
			return;
		}
	}

	public void checkSearchNoUnexpectedProbands(SearchCriteria criteria) throws Throwable {
		setSkipScreenshot(true);
		LinkedHashSet<Long> diff = new LinkedHashSet<Long>();
		diff.addAll(actualProbandIds);
		diff.removeAll(getExpectedProbandIds(criteria));
		if (diff.size() == 0) {
			testOK("search returned no unexpected probands");
			return;
		} else {
			testFailed("search returned unexpected proband IDs: " + diff.toString());
			return;
		}
	}

	@Test(description = "Load a predefined search to list any subjects created by this test.")
	public void test_10_search_DEPARTMENT_PROBANDS_open() throws Throwable {
		openSearch(SearchCriteria.DEPARTMENT_PROBANDS);
	}

	@Test(description = "Search any subjects created by this test - check expected result size")
	public void test_11_search_DEPARTMENT_PROBANDS_result_size() throws Throwable {
		checkSearchResultSize(SearchCriteria.DEPARTMENT_PROBANDS);
	}

	@Test(description = "Search any subjects created by this test - check if all expected subjects are listed")
	public void test_12_search_DEPARTMENT_PROBANDS_all_expected_probands() throws Throwable {
		checkSearchAllExpectedProbands(SearchCriteria.DEPARTMENT_PROBANDS);
	}

	@Test(description = "Search any subjects created by this test - check if no unexpected subjects are listed")
	public void test_13_search_DEPARTMENT_PROBANDS_no_unexpected_probands() throws Throwable {
		checkSearchNoUnexpectedProbands(SearchCriteria.DEPARTMENT_PROBANDS);
	}

	@Test(description = "Load a predefined search to list subjects with a particular disease. App. 50% of subjects have the particular disease.")
	public void test_14_search_DISEASE_open() throws Throwable {
		openSearch(SearchCriteria.DISEASE);
	}

	@Test(description = "Search subjects with a particular disease - check expected result size")
	public void test_15_search_DISEASE_result_size() throws Throwable {
		checkSearchResultSize(SearchCriteria.DISEASE);
	}

	@Test(description = "Search subjects with a particular disease - check if all expected subjects are listed")
	public void test_16_search_DISEASE_all_expected_probands() throws Throwable {
		checkSearchAllExpectedProbands(SearchCriteria.DISEASE);
	}

	@Test(description = "Search subjects with a particular disease - check if no unexpected subjects are listed")
	public void test_17_search_DISEASE_no_unexpected_probands() throws Throwable {
		checkSearchNoUnexpectedProbands(SearchCriteria.DISEASE);
	}

	@Test(description = "Load a predefined search to list subjects with a particular disease and particular therapy. App. 50% of subjects have the particular disease and app. 50% have the particular therapy.")
	public void test_18_search_DISEASE_THERAPY_open() throws Throwable {
		openSearch(SearchCriteria.DISEASE_THERAPY);
	}

	@Test(description = "List subjects with a particular disease and particular therapy - check expected result size")
	public void test_19_search_DISEASE_THERAPY_result_size() throws Throwable {
		checkSearchResultSize(SearchCriteria.DISEASE_THERAPY);
	}

	@Test(description = "List subjects with a particular disease and particular therapy - check if all expected subjects are listed")
	public void test_20_search_DISEASE_THERAPY_all_expected_probands() throws Throwable {
		checkSearchAllExpectedProbands(SearchCriteria.DISEASE_THERAPY);
	}

	@Test(description = "List subjects with a particular disease and particular therapy - check if no unexpected subjects are listed")
	public void test_21_search_DISEASE_THERAPY_no_unexpected_probands() throws Throwable {
		checkSearchNoUnexpectedProbands(SearchCriteria.DISEASE_THERAPY);
	}

	@Test(description = "Add two visits and an inquiry assigned to both to the trial.")
	public void test_22_add_inquiry_with_visits() throws Throwable {
		setSkipScreenshot(true);
		TrialService trialService = getApplicationContext().getBean("trialService", TrialService.class);
		SelectionSetService selectionSetService = getApplicationContext().getBean("selectionSetService", SelectionSetService.class);
		// the visit steps use a trial of their own: the data export of the large inquiry form is not needed here
		visitTrial = createTrial("visit trial " + getTestId(), department.getId());
		Long visitTypeId = selectionSetService.getAllVisitTypes(auth).iterator().next().getId();
		ArrayList<Long> visitIds = new ArrayList<Long>();
		for (int i = 0; i < VISIT_TOKENS.length; i++) {
			VisitInVO newVisit = new VisitInVO();
			newVisit.setTrialId(visitTrial.getId());
			newVisit.setToken(VISIT_TOKENS[i]);
			newVisit.setTitle("visit " + VISIT_TOKENS[i] + " " + getTestId());
			newVisit.setTypeId(visitTypeId);
			newVisit.setReimbursement(0.0f);
			visits[i] = trialService.addVisit(auth, newVisit);
			visitIds.add(visits[i].getId());
		}
		visitInquiryField = getTestDataProvider().createIntegerField("visit-value-" + getTestId(), "value per visit " + getTestId());
		InquiryInVO newInquiry = new InquiryInVO();
		newInquiry.setTrialId(visitTrial.getId());
		newInquiry.setFieldId(visitInquiryField.getId());
		newInquiry.setCategory(VISIT_INQUIRY_CATEGORY);
		newInquiry.setPosition(1l);
		newInquiry.setRef(CommonUtil.generateShortUUID());
		newInquiry.setActive(true);
		newInquiry.setActiveSignup(true);
		newInquiry.setOptional(true);
		newInquiry.setDisabled(false);
		newInquiry.setExcelValue(true);
		newInquiry.setExcelDate(false);
		newInquiry.setVisitIds(visitIds);
		visitInquiry = trialService.addInquiry(auth, newInquiry);
		plainInquiryField = getTestDataProvider().createIntegerField("plain-value-" + getTestId(), "value without visit " + getTestId());
		newInquiry.setFieldId(plainInquiryField.getId());
		newInquiry.setCategory(PLAIN_INQUIRY_CATEGORY);
		newInquiry.setRef(CommonUtil.generateShortUUID());
		newInquiry.setVisitIds(new ArrayList<Long>());
		plainInquiry = trialService.addInquiry(auth, newInquiry);
		Assert.assertEquals(getVisitTokens(plainInquiry), "", "visits of inquiry " + plainInquiry.getUniqueName() + ":");
		Assert.assertEquals(getVisitTokens(visitInquiry), String.join(",", VISIT_TOKENS), "visits of inquiry " + visitInquiry.getUniqueName() + ":");
		testOK("inquiry " + visitInquiry.getUniqueName() + " assigned to visits " + getVisitTokens(visitInquiry));
	}

	private static String getVisitTokens(InquiryOutVO inquiry) {
		StringBuilder sb = new StringBuilder();
		Iterator<VisitOutVO> it = inquiry.getVisits().iterator();
		while (it.hasNext()) {
			if (sb.length() > 0) {
				sb.append(",");
			}
			sb.append(it.next().getToken());
		}
		return sb.toString();
	}

	private void openTrialJobs() {
		load(getUrl("/trial/trial.jsf?trialid=" + visitTrial.getId()));
		clickTab("tabView:trialjobs");
	}

	@Test(description = "Execute trial job for exporting the inquiry form setup.")
	public void test_23_export_inquiry_setup_job() throws Throwable {
		openTrialJobs();
		String job = "export inquiry setup";
		clickJobTypeSelectOneRadio("tabView:trialjob_form", job);
		clickButton("tabView:trialjob_form:addJob");
		if (waitForAddOperationSuccessful("tabView:trialjob_form")) {
			if (waitForJobSuccessful("tabView:trialjob_form", 60l)) {
				JobService jobService = getApplicationContext().getBean("jobService", JobService.class);
				JobOutVO lastJob = null;
				Iterator<JobOutVO> it = jobService.getJobs(auth, JobModule.TRIAL_JOB, visitTrial.getId(), null).iterator();
				while (it.hasNext()) {
					JobOutVO trialJob = it.next();
					if (lastJob == null || trialJob.getId() > lastJob.getId()) {
						lastJob = trialJob;
					}
				}
				JobFileVO jobFile = jobService.getJobFile(auth, lastJob.getId());
				File file = new File(getTestDirectory(), jobFile.getFileName());
				Files.write(file.toPath(), jobFile.getDatas());
				exportInquirySetupFile = file.getCanonicalPath();
				testOK("inquiry setup exported to " + exportInquirySetupFile);
				return;
			}
		}
		testFailed(job + " failed");
	}

	@Test(description = "Remove the visits from the inquiry, then execute trial job for importing the exported inquiry form setup. It has to assign the visits again.")
	public void test_24_import_inquiry_setup_with_visits_job() throws Throwable {
		if (CommonUtil.isEmptyString(exportInquirySetupFile)) {
			testFailed("inquiry setup not exported");
			return;
		}
		TrialService trialService = getApplicationContext().getBean("trialService", TrialService.class);
		ToolsService toolsService = getApplicationContext().getBean("toolsService", ToolsService.class);
		visitInquiry = trialService.getInquiry(auth, visitInquiry.getId());
		InquiryInVO modifiedInquiry = new InquiryInVO();
		modifiedInquiry.setId(visitInquiry.getId());
		modifiedInquiry.setVersion(visitInquiry.getVersion());
		modifiedInquiry.setTrialId(visitTrial.getId());
		modifiedInquiry.setFieldId(visitInquiryField.getId());
		modifiedInquiry.setCategory(visitInquiry.getCategory());
		modifiedInquiry.setPosition(visitInquiry.getPosition());
		modifiedInquiry.setRef(visitInquiry.getRef());
		modifiedInquiry.setActive(visitInquiry.getActive());
		modifiedInquiry.setActiveSignup(visitInquiry.getActiveSignup());
		modifiedInquiry.setOptional(visitInquiry.getOptional());
		modifiedInquiry.setDisabled(visitInquiry.getDisabled());
		modifiedInquiry.setExcelValue(visitInquiry.getExcelValue());
		modifiedInquiry.setExcelDate(visitInquiry.getExcelDate());
		modifiedInquiry.setVisitIds(new ArrayList<Long>());
		visitInquiry = trialService.updateInquiry(auth, modifiedInquiry);
		Assert.assertEquals(getVisitTokens(visitInquiry), "", "visits of inquiry " + visitInquiry.getUniqueName() + " removed:");
		openTrialJobs();
		String job = "import inquiry setup";
		clickJobTypeSelectOneRadio("tabView:trialjob_form", job);
		uploadFile("tabView:trialjob_form:jobFileUpload", exportInquirySetupFile);
		waitForUploadSuccessful("tabView:trialjob_form");
		clickButton("tabView:trialjob_form:addJob");
		if (waitForAddOperationSuccessful("tabView:trialjob_form")) {
			if (waitForJobSuccessful("tabView:trialjob_form", 60l)) {
				// the job updated the inquiry in another process, so drop the stale entity of this process' 2nd level cache:
				toolsService.clearHibernateCache();
				visitInquiry = trialService.getInquiry(auth, visitInquiry.getId());
				Assert.assertEquals(getVisitTokens(visitInquiry), String.join(",", VISIT_TOKENS), "visits of imported inquiry " + visitInquiry.getUniqueName() + ":");
				Assert.assertEquals(getTestDataProvider().getInquiryCount(visitTrial), 2l, "number of inquiries after the import:");
				testOK("inquiry setup imported, inquiry " + visitInquiry.getUniqueName() + " assigned to visits " + getVisitTokens(visitInquiry));
				return;
			}
		}
		testFailed(job + " failed");
	}

	@Test(description = "Enter a value of the inquiry for each of its visits, selected by the 'Visit' dropdown of the inquiry form. Each visit has to keep its own value, and the ePRO link has to carry the selected visit.")
	public void test_25_enter_inquiry_values_per_visit() throws Throwable {
		String formId = "tabView:inquiryvalue_form";
		TrialService trialService = getApplicationContext().getBean("trialService", TrialService.class);
		ProbandService probandService = getApplicationContext().getBean("probandService", ProbandService.class);
		// the ePRO link is shown for subjects of the trial's subject list:
		ProbandListEntryInVO newListEntry = new ProbandListEntryInVO();
		newListEntry.setTrialId(visitTrial.getId());
		newListEntry.setProbandId(probandId);
		Long maxPosition = trialService.getProbandListEntryMaxPosition(auth, visitTrial.getId());
		newListEntry.setPosition(maxPosition != null ? maxPosition + 1l : 1l);
		trialService.addProbandListEntry(auth, false, false, false, newListEntry);
		load(getUrl("/proband/proband.jsf?probandid=" + probandId));
		clickTab("tabView:inquiryvalues");
		clickSelectOneMenu(formId + ":inquiriestrial", visitTrial.getName());
		// no visit is scheduled, so the form starts with the inquiries without visit:
		sendKeys(getFieldIdByLabel(formId, plainInquiryField.getTitle()), PLAIN_VALUE);
		clickButton(formId + ":update");
		if (!waitForUpdateOperationSuccessful(formId)) {
			testFailed("saving the inquiry value without visit failed");
			return;
		}
		createScreenshot();
		for (int i = 0; i < visits.length; i++) {
			clickSelectOneMenu(formId + ":inquiriesvisitmenu", visits[i].getTitle());
			sendKeys(getFieldIdByLabel(formId, visitInquiryField.getTitle()), VISIT_VALUES[i]);
			clickButton(formId + ":update");
			if (!waitForUpdateOperationSuccessful(formId)) {
				testFailed("saving the inquiry value of visit " + visits[i].getToken() + " failed");
				return;
			}
			String link = getChromeDriver().findElement(By.id(formId + ":inquirysignuplink")).getAttribute("href");
			Assert.assertTrue(link.endsWith("&visit=" + visits[i].getId()), "ePRO link " + link + " of visit " + visits[i].getToken() + " ends with the visit ID " + visits[i].getId() + ":");
			createScreenshot();
		}
		for (int i = 0; i < visits.length; i++) {
			Collection<InquiryValueOutVO> values = probandService.getInquiryValue(auth, probandId, visitInquiry.getId(), visits[i].getId()).getPageValues();
			Assert.assertEquals(values.size(), 1, "number of values of visit " + visits[i].getToken() + ":");
			InquiryValueOutVO value = values.iterator().next();
			Assert.assertEquals(value.getLongValue(), Long.valueOf(VISIT_VALUES[i]), "value of visit " + visits[i].getToken() + ":");
			Assert.assertEquals(value.getVisit().getId(), visits[i].getId(), "visit of the value:");
		}
		Collection<InquiryValueOutVO> plainValues = probandService.getInquiryValue(auth, probandId, plainInquiry.getId(), null).getPageValues();
		Assert.assertEquals(plainValues.size(), 1, "number of values without visit:");
		InquiryValueOutVO plainValue = plainValues.iterator().next();
		Assert.assertEquals(plainValue.getLongValue(), Long.valueOf(PLAIN_VALUE), "value without visit:");
		Assert.assertNull(plainValue.getVisit(), "visit of the value without visit:");
		testOK("inquiry values entered for visits " + String.join(",", VISIT_TOKENS));
	}

	@Test(description = "Execute trial job for exporting inquiry data. The SQLite database has to contain one value per visit of the inquiry, and no visit for the other inquiries.")
	public void test_26_export_inquiry_data_per_visit_job() throws Throwable {
		openTrialJobs();
		String job = "export inquiry data";
		clickJobTypeSelectOneRadio("tabView:trialjob_form", job);
		clickButton("tabView:trialjob_form:addJob");
		if (waitForAddOperationSuccessful("tabView:trialjob_form")) {
			if (waitForJobSuccessful("tabView:trialjob_form", 120l)) {
				File exportFile = null;
				Matcher matcher = FILE_NAME_ID_REGEXP.matcher(getJobOutput("tabView:trialjob_form"));
				while (matcher.find()) {
					if (matcher.group(1).toLowerCase().endsWith(".db")) {
						exportFile = new File(getTestDirectory(), matcher.group(1));
						downloadFile(matcher.group(2), exportFile);
					}
				}
				Assert.assertNotNull(exportFile, "SQLite export file downloaded:");
				try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + exportFile.getCanonicalPath())) {
					try (PreparedStatement statement = connection
							.prepareStatement("select visit, value from inquiry_data_vertical where proband_id = ? and inquiry_id = ? order by visit")) {
						statement.setLong(1, probandId);
						statement.setLong(2, visitInquiry.getId());
						try (ResultSet rs = statement.executeQuery()) {
							for (int i = 0; i < visits.length; i++) {
								Assert.assertTrue(rs.next(), "exported value of visit " + visits[i].getToken() + " exists:");
								Assert.assertEquals(rs.getString(1), visits[i].getToken(), "visit of exported value " + (i + 1) + ":");
								Assert.assertEquals(rs.getString(2), VISIT_VALUES[i], "exported value of visit " + visits[i].getToken() + ":");
							}
							Assert.assertFalse(rs.next(), "no more exported values of the inquiry:");
						}
					}
					try (PreparedStatement statement = connection
							.prepareStatement("select count(*) from inquiry_data_vertical where inquiry_id <> ? and visit is not null and visit <> ''")) {
						statement.setLong(1, visitInquiry.getId());
						try (ResultSet rs = statement.executeQuery()) {
							rs.next();
							Assert.assertEquals(rs.getLong(1), 0l, "exported values of other inquiries with a visit:");
						}
					}
					try (PreparedStatement statement = connection
							.prepareStatement("select value from inquiry_data_vertical where proband_id = ? and inquiry_id = ?")) {
						statement.setLong(1, probandId);
						statement.setLong(2, plainInquiry.getId());
						try (ResultSet rs = statement.executeQuery()) {
							Assert.assertTrue(rs.next(), "exported value without visit exists:");
							Assert.assertEquals(rs.getString(1), PLAIN_VALUE, "exported value without visit:");
							Assert.assertFalse(rs.next(), "no more exported values of the inquiry without visit:");
						}
					}
				}
				testOK("inquiry data exported to " + exportFile.getCanonicalPath() + " with one value per visit");
				return;
			}
		}
		testFailed(job + " failed");
	}

	/**
	 * Downloads a file of the trial as the test user (the test process cannot read the files of the server).
	 */
	private void downloadFile(String fileId, File file) throws IOException {
		HttpURLConnection connection = (HttpURLConnection) (new URL(getUrl("rest/file/" + fileId))).openConnection();
		connection.setRequestProperty("Authorization",
				"Basic " + Base64.getEncoder().encodeToString((userName + ":" + userPassword).getBytes(StandardCharsets.UTF_8)));
		connection.setConnectTimeout(FILE_DOWNLOAD_TIMEOUT_MS);
		connection.setReadTimeout(FILE_DOWNLOAD_TIMEOUT_MS);
		if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
			testFailed("download of " + file.getName() + " failed: HTTP " + connection.getResponseCode());
		}
		try (InputStream in = connection.getInputStream()) {
			Files.copy(in, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
	}

	private Set<Long> searchVisitValue(VisitOutVO visit, String value) throws Throwable {
		CriteriaInVO newCriteria = new CriteriaInVO();
		newCriteria.setLabel("visit " + visit.getToken() + " value " + value);
		newCriteria.setCategory(criteriaCategory);
		newCriteria.setModule(DBModule.PROBAND_DB);
		CriteriaOutVO criteria = getTestDataProvider().createCriteria(newCriteria,
				new ArrayList<SearchCriterion>() {

					{
						add(new SearchCriterion(null, "proband.inquiryValues.inquiry.id", CriterionRestriction.EQ, visitInquiry.getId()));
						add(new SearchCriterion(CriterionTie.AND, "proband.inquiryValues.visit.id", CriterionRestriction.EQ, visit.getId()));
						add(new SearchCriterion(CriterionTie.AND, "proband.inquiryValues.value.longValue", CriterionRestriction.EQ, Long.valueOf(value)));
					}
				});
		SearchService searchService = getApplicationContext().getBean("searchService", SearchService.class);
		LinkedHashSet<Long> result = new LinkedHashSet<Long>();
		Iterator<ProbandOutVO> it = searchService.searchProbandByCriteria(auth, criteria.getId(), null, null).iterator();
		while (it.hasNext()) {
			result.add(it.next().getId());
		}
		return result;
	}

	@Test(description = "Search subjects by inquiry, visit and value. The value of a visit must not match on another visit.")
	public void test_27_search_inquiry_value_of_visit() throws Throwable {
		setSkipScreenshot(true);
		for (int i = 0; i < visits.length; i++) {
			for (int j = 0; j < VISIT_VALUES.length; j++) {
				Set<Long> result = searchVisitValue(visits[i], VISIT_VALUES[j]);
				LinkedHashSet<Long> expected = new LinkedHashSet<Long>();
				if (i == j) {
					expected.add(probandId);
				}
				Assert.assertEquals(result, expected, "subjects with value " + VISIT_VALUES[j] + " at visit " + visits[i].getToken() + ":");
			}
		}
		testOK("the visit criterion matches the value of its visit only");
	}

	private UserOutVO createUser(String name, String password, long departmentId, String departmentPassword) throws Exception {
		UserInVO newUser = new UserInVO();
		// the tests look for the english labels and messages:
		newUser.setLocale(CommonUtil.localeToString(Locale.ENGLISH));
		newUser.setTimeZone(CommonUtil.timeZoneToString(TimeZone.getDefault()));
		newUser.setDateFormat(null);
		newUser.setDecimalSeparator(null);
		newUser.setLocked(false);
		newUser.setLockedUntrusted(false);
		newUser.setShowTooltips(false);
		newUser.setDecrypt(true);
		newUser.setDecryptUntrusted(false);
		newUser.setEnableInventoryModule(true);
		newUser.setVisibleInventoryTabList(null);
		newUser.setEnableStaffModule(true);
		newUser.setVisibleStaffTabList(null);
		newUser.setEnableCourseModule(true);
		newUser.setVisibleCourseTabList(null);
		newUser.setEnableTrialModule(true);
		newUser.setVisibleTrialTabList("trialjobs");
		newUser.setEnableInputFieldModule(true);
		newUser.setVisibleInputFieldTabList(null);
		newUser.setEnableProbandModule(true);
		newUser.setVisibleProbandTabList("inquiryvalues");
		newUser.setEnableMassMailModule(true);
		newUser.setVisibleMassMailTabList(null);
		newUser.setEnableUserModule(true);
		newUser.setVisibleUserTabList(null);
		newUser.setAuthMethod(AuthenticationType.LOCAL);
		newUser.setParentId(null);
		PasswordInVO newPassword = new PasswordInVO();
		ServiceUtil.applyLogonLimitations(newPassword);
		newUser.setDepartmentId(departmentId);
		newUser.setName(name);
		newPassword.setPassword(password);
		newPassword.setEnable2fa(false);
		return getTestDataProvider().createUser(newUser, newPassword, departmentPassword, new ArrayList<PermissionProfile>() {

			{
				add(PermissionProfile.INVENTORY_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.STAFF_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.COURSE_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.TRIAL_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.PROBAND_MASTER_ALL_DEPARTMENTS);
				add(PermissionProfile.USER_ALL_DEPARTMENTS);
				add(PermissionProfile.INPUT_FIELD_MASTER);
				add(PermissionProfile.MASS_MAIL_DETAIL_ALL_DEPARTMENTS);
				add(PermissionProfile.INVENTORY_MASTER_SEARCH);
				add(PermissionProfile.STAFF_MASTER_SEARCH);
				add(PermissionProfile.COURSE_MASTER_SEARCH);
				add(PermissionProfile.TRIAL_MASTER_SEARCH);
				add(PermissionProfile.PROBAND_MASTER_SEARCH);
				add(PermissionProfile.USER_MASTER_SEARCH);
				add(PermissionProfile.INPUT_FIELD_MASTER_SEARCH);
				add(PermissionProfile.MASS_MAIL_MASTER_SEARCH);
			}
		});
	}

	private InputFieldOutVO getInputField(InputFields inputField) throws Throwable {
		InputFieldOutVO field = getTestDataProvider().getInputField(inputField);
		if (field == null) {
			throw new IllegalArgumentException("input field " + inputField.name() + " not found - " + INQUIRY_FILE + " not imported?");
		}
		return field;
	}

	private TrialOutVO createTrial(String name, long departmentId) throws Exception {
		TrialInVO newTrial = new TrialInVO();
		newTrial.setDepartmentId(departmentId);
		newTrial.setName(name);
		newTrial.setTitle(newTrial.getName());
		newTrial.setDescription(null);
		newTrial.setSignupProbandList(false);
		newTrial.setSignupInquiries(false);
		newTrial.setSignupRandomize(false);
		newTrial.setSignupDescription(null);
		newTrial.setExclusiveProbands(false);
		newTrial.setEcrfValueInputEnabled(true);
		newTrial.setInquiryValueInputEnabled(true);
		newTrial.setRandomizationLocked(false);
		newTrial.setProbandAliasFormat(null);
		newTrial.setDutySelfAllocationLocked(false);
		return getTestDataProvider().createTrial(newTrial, "migration_started", "na", "na", "na");
	}

	private CriteriaOutVO getCriteria(SearchCriteria criteria, String category) throws Throwable {
		CriteriaOutVO crit = getTestDataProvider().getCriteria(criteria, category);
		if (crit != null) {
			return crit;
		} else {
			CriteriaInVO newCriteria = new CriteriaInVO();
			newCriteria.setLabel(criteria.toString());
			newCriteria.setCategory(category);
			switch (criteria) {
				case DEPARTMENT_PROBANDS:
					newCriteria.setModule(DBModule.PROBAND_DB);
					return getTestDataProvider().createCriteria(newCriteria,
							new ArrayList<SearchCriterion>() {

								{
									add(new SearchCriterion(null, "proband.department.id", CriterionRestriction.EQ, department.getId()));
								}
							});
				case DISEASE:
					newCriteria.setModule(DBModule.PROBAND_DB);
					return getTestDataProvider().createCriteria(newCriteria,
							new ArrayList<SearchCriterion>() {

								{
									InputFieldOutVO field = getInputField(InputFields.CST_UNDERLYING_DISEASE);
									InputFieldSelectionSetValue value = getTestDataProvider().getInputFieldValue(field.getId(),
											InputFieldValues.CST_DIABETES_TYPE_1);
									//add(new SearchCriterion(null, "proband.inquiryValues.inquiry.field.id", CriterionRestriction.EQ, field1.getId()));
									InquiryOutVO inquiry = getTestDataProvider().getInquiry(trial, "02 - Medikamentöse Therapie", 1);
									add(new SearchCriterion(null, "proband.inquiryValues.inquiry.id", CriterionRestriction.EQ, inquiry.getId()));
									add(new SearchCriterion(CriterionTie.AND, "proband.inquiryValues.value.selectionValues.id", CriterionRestriction.EQ, value.getId()));
								}
							});
				case DISEASE_THERAPY:
					newCriteria.setModule(DBModule.PROBAND_DB);
					return getTestDataProvider().createCriteria(newCriteria,
							new ArrayList<SearchCriterion>() {

								{
									InputFieldOutVO field = getInputField(InputFields.CST_UNDERLYING_DISEASE);
									InputFieldSelectionSetValue value = getTestDataProvider().getInputFieldValue(field.getId(),
											InputFieldValues.CST_DIABETES_TYPE_1);
									//add(new SearchCriterion(null, "proband.inquiryValues.inquiry.field.id", CriterionRestriction.EQ, field1.getId()));
									InquiryOutVO inquiry = getTestDataProvider().getInquiry(trial, "02 - Medikamentöse Therapie", 1);
									add(new SearchCriterion(null, "proband.inquiryValues.inquiry.id", CriterionRestriction.EQ, inquiry.getId()));
									add(new SearchCriterion(CriterionTie.AND, "proband.inquiryValues.value.selectionValues.id", CriterionRestriction.EQ, value.getId()));
									field = getInputField(InputFields.CST_DIABETES_THERAPY);
									value = getTestDataProvider().getInputFieldValue(field.getId(), InputFieldValues.CST_MDI_IIT_OAD);
									inquiry = getTestDataProvider().getInquiry(trial, "02 - Medikamentöse Therapie", 2);
									add(new SearchCriterion(CriterionTie.INTERSECT));
									add(new SearchCriterion(null, "proband.inquiryValues.inquiry.id", CriterionRestriction.EQ, inquiry.getId()));
									add(new SearchCriterion(CriterionTie.AND, "proband.inquiryValues.value.selectionValues.id", CriterionRestriction.EQ, value.getId()));
								}
							});
				default:
					return null;
			}
		}
	}

	private ArrayList<CriteriaOutVO> createCriterias(String category) throws Throwable {
		ArrayList<CriteriaOutVO> criterias = new ArrayList<CriteriaOutVO>();
		for (int i = 0; i < SearchCriteria.values().length; i++) {
			criterias.add(getCriteria(SearchCriteria.values()[i], category));
		}
		return criterias;
	}
}
