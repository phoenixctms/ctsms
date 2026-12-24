import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Writes the setup spreadsheet (.xlsx) of the PDF-UNICODE test trial: translated (de, cs, lv, lt) input fields, selection values, eCRF sections and
 * inquiry categories, for the eCRF, inquiry and proband list attribute PDFs.
 *
 * java -cp "<WEB-INF/lib>/*" PdfUnicodeSetup.java <out .xlsx>
 */
public class PdfUnicodeSetup {

	static final String[] LOCALES = { "default", "de", "cs", "lv", "lt" };
	static final Map<String, Map<String, String[]>> L10N = new LinkedHashMap<>(); // sheet -> key -> texts per locale

	static void l10n(String sheet, String key, String... texts) {
		L10N.computeIfAbsent(sheet, k -> new LinkedHashMap<>()).put(key, texts);
	}

	static void row(Sheet sheet, String... values) throws Exception {
		Row row = sheet.createRow(sheet.getLastRowNum() + 1);
		for (int c = 0; c < values.length; c++) {
			if (values[c] != null) {
				row.createCell(c).setCellValue(values[c]);
			}
		}
	}

	static final String LONG_EN = "Please describe all changes since the last visit in detail: new complaints, changed medication, hospital stays and anything else that seems important to the patient. Use several sentences, so the text has to wrap over more than one line.";
	static final String LONG_DE = "Bitte beschreiben Sie alle Änderungen seit dem letzten Besuch ausführlich: neue Beschwerden, geänderte Medikation, Krankenhausaufenthalte und alles, was der Patientin oder dem Patienten wichtig erscheint. Größere Abstände/Gewichtsänderungen; Übelkeit bitte gesondert anführen.";
	static final String LONG_CS = "Podrobně popište všechny změny od poslední návštěvy: nové obtíže, změněnou medikaci, pobyty v nemocnici a vše, co se pacientovi zdá důležité. Příliš žluťoučký kůň úpěl ďábelské ódy; řeřicha, čtvrť, ůl, ňadra.";
	static final String LONG_LV = "Lūdzu, sīki aprakstiet visas izmaiņas kopš pēdējā apmeklējuma: jaunas sūdzības, mainītus medikamentus, uzturēšanos slimnīcā un visu, kas pacientam šķiet svarīgs. Glāžšķūņu rūķīši dzērumā čiepj Baha koncertflīģeļu vākus; ķēķis, ļauns, ņaudēt.";
	static final String LONG_LT = "Išsamiai aprašykite visus pokyčius nuo paskutinio vizito: naujus nusiskundimus, pakeistus vaistus, gulėjimą ligoninėje ir viską, kas pacientui atrodo svarbu. Įlinkdama fechtuotojo špaga sublykčiojusi pragręžė apvalų arbūzą; ąžuolas, ęsti, ėjo, įėjimas, ųžuolas.";

	public static void main(String[] args) throws Exception {
		Workbook wb = new XSSFWorkbook();
		Sheet inputFields = wb.createSheet("inputfields");
		row(inputFields, "#name", "title", "localized", "category", "external id", "field type", "top comment", "bottom comment", "preset value",
				"validation error message", "param1", "param2", "param3", "param4", "param5");
		row(inputFields, "pu.text", "pu.text.title", "true", "PDF-UNICODE", "", "SINGLE_LINE_TEXT", "pu.text.top", "pu.text.bottom", "", "", "", "", "", "", "");
		row(inputFields, "pu.area", "pu.area.title", "true", "PDF-UNICODE", "", "MULTI_LINE_TEXT", "", "pu.area.bottom", "", "", "", "", "", "", "");
		row(inputFields, "pu.radio", "pu.radio.title", "true", "PDF-UNICODE", "", "SELECT_ONE_RADIO_H", "", "pu.radio.bottom", "", "", "", "", "", "", "");
		row(inputFields, "pu.many", "pu.many.title", "true", "PDF-UNICODE", "", "SELECT_MANY_V", "", "", "", "pu.many.error", "0", "3", "", "", "");
		row(inputFields, "pu.dropdown", "pu.dropdown.title", "true", "PDF-UNICODE", "", "SELECT_ONE_DROPDOWN", "", "", "", "", "", "", "", "", "");
		row(inputFields, "pu.float", "pu.float.title", "true", "PDF-UNICODE", "", "FLOAT", "pu.float.top", "pu.float.bottom", "", "pu.float.error", "0", "300", "", "", "");
		row(inputFields, "pu.date", "pu.date.title", "true", "PDF-UNICODE", "", "DATE", "", "", "", "", "", "", "", "", "");
		row(inputFields, "pu.check", "pu.check.title", "true", "PDF-UNICODE", "", "CHECKBOX", "", "pu.check.bottom", "", "", "", "", "", "", "");

		Sheet values = wb.createSheet("selectionsetvalues");
		row(values, "#input field name", "name", "value", "localized", "is preset", "strokes id", "ink regions");
		for (String f : new String[] { "radio", "many", "dropdown" }) {
			for (int i = 1; i <= 3; i++) {
				row(values, "pu." + f, "pu." + f + ".v" + i, f + i, "true", "false", "", "");
			}
		}

		Sheet ecrfs = wb.createSheet("ecrfs");
		row(ecrfs, "#name", "revision", "proband groups", "visits", "display", "disabled", "as-you-type", "external id", "title", "description",
				"enrollment status to switch to", "charge", "repeatable");
		row(ecrfs, "PU", "v1", "", "", "true", "false", "true", "", "PDF Unicode", "PDF Unicode test eCRF", "", "", "false");

		Sheet ecrfFields = wb.createSheet("ecrffields");
		row(ecrfFields, "#eCRF name", "eCRF revision", "ref", "section", "position", "external id", "input field name", "title", "comment", "series",
				"optional", "disabled", "audit trail", "reason for change required", "variable name", "value expression", "output expression", "notify");
		String[][] ef = { { "01 general", "pu.text" }, { "01 general", "pu.area" }, { "01 general", "pu.date" }, { "02 findings", "pu.radio" },
				{ "02 findings", "pu.many" }, { "02 findings", "pu.dropdown" }, { "02 findings", "pu.float" }, { "02 findings", "pu.check" } };
		for (int i = 0; i < ef.length; i++) {
			row(ecrfFields, "PU", "v1", "f" + (i + 1), ef[i][0], Integer.toString(i + 1), "", ef[i][1], "", "", "false", "true", "false", "true", "false", "", "", "", "");
		}

		Sheet inquiries = wb.createSheet("inquiries");
		row(inquiries, "#ref", "category", "position", "external id", "input field name", "title", "comment", "active", "active signup", "optional", "disabled",
				"excel value", "excel date", "variable name", "value expression", "output expression", "visits");
		String[][] iq = { { "01 general", "pu.text" }, { "01 general", "pu.area" }, { "01 general", "pu.radio" }, { "02 findings", "pu.many" },
				{ "02 findings", "pu.float" }, { "02 findings", "pu.check" } };
		for (int i = 0; i < iq.length; i++) {
			row(inquiries, "q" + (i + 1), iq[i][0], Integer.toString(i + 1), "", iq[i][1], "", "", "true", "false", "true", "false", "true", "true", "", "", "", "");
		}

		Sheet tags = wb.createSheet("probandlistentrytags");
		row(tags, "#ref", "position", "external id", "input field name", "title", "comment", "optional", "disabled", "excel value", "excel date", "ecrf value",
				"stratification", "randomize", "variable name", "value expression", "output expression");
		String[] tg = { "pu.text", "pu.radio", "pu.many", "pu.float", "pu.area" };
		for (int i = 0; i < tg.length; i++) {
			row(tags, "t" + (i + 1), Integer.toString(i + 1), "", tg[i], "", "", "true", "false", "true", "true", "false", "false", "false", "", "", "");
		}

		// translations: default (English), de, cs, lv, lt
		l10n("l10n_names", "pu.text", "condition", "Zustand", "stav", "stāvoklis", "būklė");
		l10n("l10n_names", "pu.area", "changes", "Änderungen", "změny", "izmaiņas", "pokyčiai");
		l10n("l10n_names", "pu.radio", "rating", "Bewertung", "hodnocení", "vērtējums", "įvertinimas");
		l10n("l10n_names", "pu.many", "symptoms", "Symptome", "příznaky", "simptomi", "simptomai");
		l10n("l10n_names", "pu.dropdown", "severity", "Schweregrad", "závažnost", "smagums", "sunkumas");
		l10n("l10n_names", "pu.float", "measured value", "Messwert", "naměřená hodnota", "izmērītā vērtība", "išmatuota vertė");
		l10n("l10n_names", "pu.date", "date of examination", "Untersuchungsdatum", "datum vyšetření", "izmeklēšanas datums", "tyrimo data");
		l10n("l10n_names", "pu.check", "consent", "Einwilligung", "souhlas", "piekrišana", "sutikimas");

		l10n("l10n_titles", "pu.text.title", "General condition of the patient", "Allgemeinzustand des Patienten", "Celkový stav pacienta – příznaky",
				"Pacienta vispārējais stāvoklis – ķermeņa sāpes", "Bendra paciento būklė – ėjimas ir įkvėpimas");
		l10n("l10n_titles", "pu.area.title", "Changes since the last visit", "Änderungen seit dem letzten Besuch", "Změny od poslední návštěvy (č ř ě ů ň ť ď)",
				"Izmaiņas kopš pēdējā apmeklējuma (ā ē ī ū ķ ļ ņ ģ)", "Pokyčiai nuo paskutinio vizito (ą ę ė į ų ū)");
		l10n("l10n_titles", "pu.radio.title", "How does the patient rate the treatment?", "Wie bewertet der Patient die Behandlung?",
				"Jak pacient hodnotí léčbu? Řekněte upřímně.", "Kā pacients vērtē ārstēšanu? Ļoti būtiski.", "Kaip pacientas vertina gydymą? Įvertinkite sąžiningai.");
		l10n("l10n_titles", "pu.many.title", "Symptoms in the last week", "Symptome in der letzten Woche", "Příznaky v posledním týdnu", "Simptomi pēdējā nedēļā",
				"Simptomai per pastarąją savaitę");
		l10n("l10n_titles", "pu.dropdown.title", "Severity", "Schweregrad", "Závažnost (ť ď ň)", "Smagums (ģ ķ ļ ņ)", "Sunkumas (ą ę ė)");
		l10n("l10n_titles", "pu.float.title", "Measured value ≥ 0 and ≤ 300, ≠ 150", "Messwert ≥ 0 und ≤ 300, ≠ 150", "Naměřená hodnota ≥ 0 a ≤ 300, ≠ 150",
				"Izmērītā vērtība ≥ 0 un ≤ 300, ≠ 150", "Išmatuota vertė ≥ 0 ir ≤ 300, ≠ 150");
		l10n("l10n_titles", "pu.date.title", "Date of examination", "Untersuchungsdatum", "Datum vyšetření", "Izmeklēšanas datums", "Tyrimo data");
		l10n("l10n_titles", "pu.check.title", "Consent given", "Einwilligung erteilt", "Souhlas udělen", "Piekrišana sniegta", "Sutikimas duotas");

		l10n("l10n_comments", "pu.text.top", "Short summary in one sentence.", "Kurze Zusammenfassung in einem Satz.", "Krátké shrnutí v jedné větě – čárka, tečka.",
				"Īss kopsavilkums vienā teikumā – ļoti īss.", "Trumpa santrauka vienu sakiniu – ačiū.");
		l10n("l10n_comments", "pu.text.bottom", "Please state all changes since the last visit.", "Bitte geben Sie alle Änderungen seit dem letzten Besuch an (äöüß).",
				"Uveďte, prosím, všechny změny od poslední návštěvy (č ř ě ů ň ť ď).", "Lūdzu, norādiet visas izmaiņas kopš pēdējā apmeklējuma (ā ē ī ū ķ ļ ņ ģ č).",
				"Nurodykite visus pokyčius nuo paskutinio vizito (ą ę ė į ų ū č š ž).");
		l10n("l10n_comments", "pu.area.bottom", LONG_EN, LONG_DE, LONG_CS, LONG_LV, LONG_LT);
		l10n("l10n_comments", "pu.radio.bottom", "Choose one.", "Bitte eine Möglichkeit wählen.", "Vyberte jednu možnost.", "Izvēlieties vienu iespēju.",
				"Pasirinkite vieną variantą.");
		l10n("l10n_comments", "pu.float.top", "Allowed: ≥ 0, ≤ 300", "Erlaubt: ≥ 0, ≤ 300", "Povoleno: ≥ 0, ≤ 300", "Atļauts: ≥ 0, ≤ 300", "Leidžiama: ≥ 0, ≤ 300");
		l10n("l10n_comments", "pu.float.bottom", "The value must be ≥ 0 and ≤ 300 and ≠ 150 (± 0.5 µg).", "Der Wert muss ≥ 0 und ≤ 300 und ≠ 150 sein (± 0,5 µg).",
				"Hodnota musí být ≥ 0 a ≤ 300 a ≠ 150 (± 0,5 µg).", "Vērtībai jābūt ≥ 0 un ≤ 300 un ≠ 150 (± 0,5 µg).", "Vertė turi būti ≥ 0 ir ≤ 300 ir ≠ 150 (± 0,5 µg).");
		l10n("l10n_comments", "pu.check.bottom", "Tick if the patient agreed.", "Ankreuzen, wenn der Patient zugestimmt hat.", "Zaškrtněte, pokud pacient souhlasil.",
				"Atzīmējiet, ja pacients piekrita.", "Pažymėkite, jei pacientas sutiko.");

		l10n("l10n_validationerrormsgs", "pu.float.error", "Value out of range", "Wert außerhalb des Bereichs", "Hodnota mimo rozsah", "Vērtība ārpus diapazona",
				"Vertė už ribų");

		l10n("l10n_validationerrormsgs", "pu.many.error", "Choose up to 3", "Höchstens 3 auswählen", "Vyberte nejvýše 3", "Izvēlieties ne vairāk kā 3",
				"Pasirinkite ne daugiau kaip 3");
		String[][][] sv = {
				{ { "good", "gut", "dobrý", "labs", "gera" }, { "fair", "mittel", "střední", "vidējs", "vidutinė" }, { "poor", "schlecht", "špatný", "slikts", "bloga" } },
				{ { "headache", "Kopfschmerzen", "bolest hlavy", "galvassāpes", "galvos skausmas" }, { "nausea", "Übelkeit", "nevolnost", "slikta dūša", "pykinimas" },
						{ "fatigue", "Müdigkeit", "únava", "nogurums", "nuovargis" } },
				{ { "mild", "leicht", "mírná", "viegls", "lengvas" }, { "moderate", "mäßig", "střední", "mērens", "vidutinis" },
						{ "severe", "schwer", "těžká", "smags", "sunkus" } } };
		String[] svFields = { "radio", "many", "dropdown" };
		for (int f = 0; f < svFields.length; f++) {
			for (int i = 0; i < 3; i++) {
				l10n("l10n_selectionsetvaluenames", "pu." + svFields[f] + ".v" + (i + 1), sv[f][i]);
			}
		}

		l10n("l10n_ecrffieldsections", "01 general", "01 General information", "01 Allgemeines", "01 Obecné údaje – přehled", "01 Vispārīgi dati – ģimene",
				"01 Bendrieji duomenys – šeima");
		l10n("l10n_ecrffieldsections", "02 findings", "02 Findings", "02 Befunde", "02 Nálezy a příznaky", "02 Atradumi un simptomi", "02 Radiniai ir simptomai");
		l10n("l10n_inquirycategories", "01 general", "01 General information", "01 Allgemeines", "01 Obecné údaje", "01 Vispārīgi dati", "01 Bendrieji duomenys");
		l10n("l10n_inquirycategories", "02 findings", "02 Findings", "02 Befunde", "02 Nálezy", "02 Atradumi", "02 Radiniai");

		for (Map.Entry<String, Map<String, String[]>> sheetTexts : L10N.entrySet()) {
			Sheet sheet = wb.createSheet(sheetTexts.getKey());
			List<String> header = new ArrayList<>();
			header.add("#key");
			for (String locale : LOCALES) {
				header.add(locale);
			}
			row(sheet, header.toArray(new String[0]));
			for (Map.Entry<String, String[]> text : sheetTexts.getValue().entrySet()) {
				String[] r = new String[LOCALES.length + 1];
				r[0] = text.getKey();
				System.arraycopy(text.getValue(), 0, r, 1, LOCALES.length);
				row(sheet, r);
			}
		}
		try (FileOutputStream out = new FileOutputStream(args[0])) {
			wb.write(out);
		}
		wb.close();
	}
}
