package org.phoenixctms.ctsms.util;

import java.io.Console;
import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.channels.FileLock;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Scanner;
import java.util.Set;

import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.service.course.CourseService;
import org.phoenixctms.ctsms.service.inventory.InventoryService;
import org.phoenixctms.ctsms.service.massmail.MassMailService;
import org.phoenixctms.ctsms.service.proband.ProbandService;
import org.phoenixctms.ctsms.service.shared.DepartmentService;
import org.phoenixctms.ctsms.service.shared.FileService;
import org.phoenixctms.ctsms.service.shared.HyperlinkService;
import org.phoenixctms.ctsms.service.shared.InputFieldService;
import org.phoenixctms.ctsms.service.shared.JobService;
import org.phoenixctms.ctsms.service.shared.JournalService;
import org.phoenixctms.ctsms.service.shared.SearchService;
import org.phoenixctms.ctsms.service.staff.StaffService;
import org.phoenixctms.ctsms.service.trial.TrialService;
import org.phoenixctms.ctsms.service.user.UserService;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CriteriaInVO;
import org.phoenixctms.ctsms.vo.CriteriaOutVO;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionOutVO;
import org.phoenixctms.ctsms.vo.CriterionPropertyVO;
import org.phoenixctms.ctsms.vo.CriterionRestrictionVO;
import org.phoenixctms.ctsms.vo.CriterionTieVO;

public final class ExecUtil {

	public static final String CSV_FILENAME_EXTENSION = "csv";
	public static final String CSV_MIMETYPE_STRING = "text/csv";
	public final static ArrayList<Class> AUTHORIZED_SERVICE_CLASSES = new ArrayList<Class>();
	static {
		AUTHORIZED_SERVICE_CLASSES.add(InventoryService.class);
		AUTHORIZED_SERVICE_CLASSES.add(StaffService.class);
		AUTHORIZED_SERVICE_CLASSES.add(CourseService.class);
		AUTHORIZED_SERVICE_CLASSES.add(TrialService.class);
		AUTHORIZED_SERVICE_CLASSES.add(ProbandService.class);
		AUTHORIZED_SERVICE_CLASSES.add(UserService.class);
		AUTHORIZED_SERVICE_CLASSES.add(InputFieldService.class);
		AUTHORIZED_SERVICE_CLASSES.add(MassMailService.class);
		AUTHORIZED_SERVICE_CLASSES.add(DepartmentService.class);
		AUTHORIZED_SERVICE_CLASSES.add(FileService.class);
		AUTHORIZED_SERVICE_CLASSES.add(HyperlinkService.class);
		AUTHORIZED_SERVICE_CLASSES.add(JobService.class);
		AUTHORIZED_SERVICE_CLASSES.add(JournalService.class);
		AUTHORIZED_SERVICE_CLASSES.add(SearchService.class);
	}

	public static AuthenticationVO authenticationPrompt(Scanner in) throws IOException {
		System.out.print("username:");
		return new AuthenticationVO(in.nextLine(), readPassword(in, "password:"), null, null, "localhost", CommonUtil.EXEC_REALM, null, false, null, null, null, false);
	}

	public static boolean confirmationPrompt(Scanner in, String msg) {
		System.out.println(msg);
		System.out.print("type 'yes' to proceed:");
		if ("yes".equals(in.nextLine())) {
			return true;
		} else {
			System.out.println("execution not confirmed");
			return false;
		}
	}

	public static boolean confirmationPrompt(String msg) {
		Scanner in = getScanner();
		boolean result = confirmationPrompt(in, msg);
		in.close();
		return result;
	}

	public static void criteriaOutToIn(CriteriaInVO criteriaIn, Set<CriterionInVO> criterionsIn, CriteriaOutVO out) {
		Collection<CriterionOutVO> criterionVOs = out.getCriterions();
		criteriaIn.setCategory(out.getCategory());
		criteriaIn.setId(out.getId());
		criteriaIn.setVersion(out.getVersion());
		criteriaIn.setLabel(out.getLabel());
		criteriaIn.setComment(out.getComment());
		criteriaIn.setModule(out.getModule());
		criteriaIn.setLoadByDefault(out.getLoadByDefault());
		criterionsIn.clear();
		Iterator<CriterionOutVO> it = criterionVOs.iterator();
		while (it.hasNext()) {
			CriterionInVO criterionIn = new CriterionInVO();
			criterionOutToIn(criterionIn, it.next());
			criterionsIn.add(criterionIn);
		}
	}

	public static void criterionOutToIn(CriterionInVO criterionIn, CriterionOutVO criterionOut) {
		CriterionPropertyVO criterionPropertyVO = criterionOut.getProperty();
		CriterionRestrictionVO criterionRestrictionVO = criterionOut.getRestriction();
		CriterionTieVO criterionTieVO = criterionOut.getTie();
		CriteriaOutVO criteriaVO = criterionOut.getCriteria();
		criterionIn.setBooleanValue(criterionOut.getBooleanValue());
		criterionIn.setDateValue(criterionOut.getDateValue());
		criterionIn.setTimeValue(criterionOut.getTimeValue());
		criterionIn.setFloatValue(criterionOut.getFloatValue());
		criterionIn.setLongValue(criterionOut.getLongValue());
		criterionIn.setPosition(criterionOut.getPosition());
		criterionIn.setPropertyId(criterionPropertyVO == null ? null : criterionPropertyVO.getId());
		criterionIn.setRestrictionId(criterionRestrictionVO == null ? null : criterionRestrictionVO.getId());
		criterionIn.setStringValue(criterionOut.getStringValue());
		criterionIn.setTieId(criterionTieVO == null ? null : criterionTieVO.getId());
		criterionIn.setTimestampValue(criterionOut.getTimestampValue());
	}

	public static Long departmentL10nKeyToId(String departmentL10nKey, DepartmentDao departmentDao, JobOutput jobOutput) throws Exception {
		Department department;
		if (!CommonUtil.isEmptyString(departmentL10nKey)) {
			department = departmentDao.searchUniqueNameL10nKey(departmentL10nKey);
			if (department == null) {
				// never fall back to all departments (a task given an unknown site would process every site):
				throw new IllegalArgumentException("no matching department for l10n name " + departmentL10nKey);
			}
		} else {
			department = null;
		}
		return department == null ? null : department.getId();
	}

	public static String formatFileName(String fileName, String fileNameFormat) {
		FilePathSplitter filePath = new FilePathSplitter(fileName);
		return filePath.joinFilePath(fileNameFormat);
	}

	public static Scanner getScanner() {
		return new Scanner(System.in);
	}

	public static void lockProcess(String lockFileName) {
		if (!CommonUtil.isEmptyString(lockFileName)) {
			// https://stackoverflow.com/questions/7036108/prevent-launching-multiple-instances-of-a-java-application
			File file = new File(lockFileName);
			try {
				FileChannel fc = FileChannel.open(file.toPath(),
						StandardOpenOption.CREATE,
						StandardOpenOption.WRITE);
				FileLock lock = fc.tryLock();
				if (lock == null) {
					throw new RuntimeException("another instance is running");
				}
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
	}

	public static final String AUTH_SECRET_JWT_KEY = "jwt";
	public static final String AUTH_SECRET_USERNAME_KEY = "username";
	public static final String AUTH_SECRET_PASSWORD_KEY = "password";

	/**
	 * Credentials from a secret: "jwt=..." or "username=..." and "password=..." lines. Only the first
	 * "=" separates key and value, so a password can contain "=" (no escapes, unlike .properties).
	 */
	/**
	 * The user a JWT names (its username claim), for the lock names of DBTool tasks only: the token is not verified here
	 * (the login verifies it). Null if the token cannot be read.
	 */
	public static String getJwtUsername(String jwt) {
		return getJwtStringClaim(jwt, "username");
	}

	/**
	 * The user id a JWT names (its subject claim), which stays the same when the user is renamed: not verified here (the
	 * login verifies it). Null if the token cannot be read.
	 */
	public static String getJwtSubject(String jwt) {
		return getJwtStringClaim(jwt, "sub");
	}

	private static String getJwtStringClaim(String jwt, String claim) {
		if (jwt == null) {
			return null;
		}
		String[] parts = jwt.split("\\.");
		if (parts.length < 2) {
			return null;
		}
		try {
			String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]), java.nio.charset.StandardCharsets.UTF_8);
			java.util.regex.Matcher matcher = java.util.regex.Pattern
					.compile("\"" + java.util.regex.Pattern.quote(claim) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(payload);
			return matcher.find() ? matcher.group(1) : null;
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	public static AuthenticationVO getAuthenticationFromSecret(String secretName) throws IOException {
		String jwt = null;
		String username = null;
		String password = null;
		String[] lines = SecretStore.getSecret(secretName).split("\r?\n");
		for (int i = 0; i < lines.length; i++) {
			int separator = lines[i].indexOf('=');
			if (separator > 0) {
				String key = lines[i].substring(0, separator).trim();
				String value = lines[i].substring(separator + 1);
				if (AUTH_SECRET_JWT_KEY.equals(key)) {
					jwt = value.trim();
				} else if (AUTH_SECRET_USERNAME_KEY.equals(key)) {
					username = value.trim();
				} else if (AUTH_SECRET_PASSWORD_KEY.equals(key)) {
					password = value;
				}
			}
		}
		if (!CommonUtil.isEmptyString(jwt)) {
			AuthenticationVO result = new AuthenticationVO();
			result.setHost("localhost");
			result.setRealm(CommonUtil.EXEC_REALM);
			result.setJwt(jwt);
			return result;
		}
		if (CommonUtil.isEmptyString(username) || password == null) {
			throw new IllegalArgumentException("secret " + secretName + " holds neither a " + AUTH_SECRET_JWT_KEY + " nor " + AUTH_SECRET_USERNAME_KEY + " and "
					+ AUTH_SECRET_PASSWORD_KEY);
		}
		return new AuthenticationVO(username, password, null, null, "localhost", CommonUtil.EXEC_REALM, null, false, null, null, null, false);
	}

	// Since Java 22 System.console() is not null also when stdin is piped; Console.isTerminal() (Java 22+)
	// tells. Before Java 22 (the build targets 17) a console exists only for a terminal.
	private static boolean isTerminal(Console console) {
		if (console == null) {
			return false;
		}
		try {
			return (Boolean) Console.class.getMethod("isTerminal").invoke(console);
		} catch (ReflectiveOperationException e) {
			return true;
		}
	}

	/**
	 * @return true if readSecretInput prompts on a terminal, false if it reads the whole stdin (so only one value can be read)
	 */
	public static boolean isTerminal() {
		return isTerminal(System.console());
	}

	/**
	 * Reads a secret value without echo from the console (asked twice if confirm is set). Without a
	 * console (input piped or redirected), the whole stdin is the value, one trailing line break dropped.
	 */
	public static String readSecretInput(String prompt, boolean confirm) throws IOException {
		Console console = System.console();
		if (isTerminal(console)) {
			char[] value = console.readPassword("%s", prompt);
			if (value == null) {
				throw new IOException("no input");
			}
			if (confirm) {
				char[] repeated = console.readPassword("%s", "repeat: ");
				if (repeated == null || !Arrays.equals(value, repeated)) {
					throw new IllegalArgumentException("the inputs do not match");
				}
			}
			return new String(value);
		}
		String value = new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
		if (value.endsWith("\r\n")) {
			return value.substring(0, value.length() - 2);
		} else if (value.endsWith("\n")) {
			return value.substring(0, value.length() - 1);
		}
		return value;
	}

	public static String readPassword(Scanner in, String prompt) throws IOException {
		System.out.print(prompt);
		return in.nextLine();
	}

	public static String removeExtension(String fileName) {
		if (fileName != null) {
			return fileName.replaceFirst("[.][^.]+$", "");
		}
		return null;
	}

	public static String sanitizeEncoding(String encoding, JobOutput jobOutput) {
		if (!CommonUtil.isEmptyString(encoding)) {
			jobOutput.println("using " + encoding + " encoding");
			return encoding;
		} else {
			String defaultEncoding = ExecSettings.getString(ExecSettingCodes.DEFAULT_ENCODING, ExecDefaultSettings.DEFAULT_ENCODING);
			jobOutput.println("no encoding specified, using " + defaultEncoding);
			return defaultEncoding;
		}
	}

	private ExecUtil() {
	}
}
