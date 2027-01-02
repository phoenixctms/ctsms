import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.Month;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Texts of PrimeFaces for our languages it has no file for: java tools/pfport/Locales.java &lt;folder with locale-no.js and locale-de.js of the PrimeFaces jar&gt; &lt;output folder&gt;
 * The names of months and days are those of the JDK (Unicode CLDR), everything else stays English. Norwegian is a copy of "no".
 * German is the file of PrimeFaces with our own texts for the date pickers.
 */
public class Locales {

	// the country decides on the first day of the week. kg is missing: CLDR has no names for it
	private static final String[] LOCALES = { "ln-CD", "sw-TZ", "yo-NG", "ig-NG", "ff-SN", "ga-IE", "mt-MT", "mk-MK", "sq-AL", "eu-ES", "gl-ES", "cy-GB", "lb-LU" };

	private static final String OWN_GERMAN_TEXTS = """

			// our own texts, added by tools/pfport/Locales.java
			jQuery.extend(true, PrimeFaces.locales.de, {
				dayNamesShort : [ "Son", "Mon", "Die", "Mit", "Don", "Fre", "Sam" ],
				dayNamesMin : [ "S", "M", "D", "M", "D", "F", "S" ],
				weekHeader : "Woche",
				today : "Aktuelles Datum",
				now : "Akt. Uhrzeit"
			});
			""";

	public static void main(String[] args) throws Exception {
		Path output = Path.of(args[1]);
		Files.createDirectories(output);
		for (String tag : LOCALES) {
			Locale locale = Locale.forLanguageTag(tag);
			StringBuilder script = new StringBuilder("// made by tools/pfport/Locales.java\n");
			script.append("PrimeFaces.locales.").append(locale.getLanguage()).append(" = jQuery.extend(true, {}, PrimeFaces.locales.en_US, {\n");
			script.append("\tmonthNames : ").append(months(month -> month.getDisplayName(TextStyle.FULL_STANDALONE, locale))).append(",\n");
			script.append("\tmonthNamesShort : ").append(months(month -> month.getDisplayName(TextStyle.SHORT_STANDALONE, locale))).append(",\n");
			script.append("\tdayNames : ").append(days(day -> day.getDisplayName(TextStyle.FULL_STANDALONE, locale))).append(",\n");
			script.append("\tdayNamesShort : ").append(days(day -> day.getDisplayName(TextStyle.SHORT_STANDALONE, locale))).append(",\n");
			script.append("\tdayNamesMin : ").append(days(day -> day.getDisplayName(TextStyle.NARROW_STANDALONE, locale))).append(",\n");
			script.append("\tfirstDayOfWeek : ").append(WeekFields.of(locale).getFirstDayOfWeek().getValue() % 7).append("\n});\n");
			Files.writeString(output.resolve("locale-" + locale.getLanguage() + ".js"), script);
		}
		Files.writeString(output.resolve("locale-nb.js"), Files.readString(Path.of(args[0], "locale-no.js")).replace("PrimeFaces.locales.no", "PrimeFaces.locales.nb"));
		Files.writeString(output.resolve("locale-de.js"), Files.readString(Path.of(args[0], "locale-de.js")) + OWN_GERMAN_TEXTS);
	}

	private static String months(Function<Month, String> name) {
		List<String> names = new ArrayList<>();
		for (Month month : Month.values()) {
			names.add(name.apply(month));
		}
		return list(names);
	}

	private static String days(Function<DayOfWeek, String> name) {
		List<String> names = new ArrayList<>();
		for (int i = 0; i < 7; i++) {
			names.add(name.apply(DayOfWeek.SUNDAY.plus(i)));
		}
		return list(names);
	}

	private static String list(List<String> names) {
		return "[ \"" + String.join("\", \"", names) + "\" ]";
	}
}
