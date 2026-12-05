import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.PropertyResourceBundle;

import org.apache.velocity.runtime.RuntimeInstance;

/**
 * Parses every translated e-mail template (*-&lt;lang&gt;.vsl) of the repository with Velocity 1.7, as ctsms does, and loads every
 * *_&lt;lang&gt;.properties as a UTF-8 PropertyResourceBundle, as BundleControl does. Prints the files that fail.
 * <p>
 * Run as a single-file program (Java 11 or newer), with the Velocity jars on the class path (see README.md):
 * java -cp &lt;velocity classpath&gt; tools/l10n/VslParse.java &lt;repository&gt; &lt;lang&gt;
 */
public class VslParse {

	static RuntimeInstance velocity = new RuntimeInstance();
	static int files = 0;
	static int failed = 0;

	public static void main(String[] args) throws Exception {
		velocity.init();
		String lang = args[1];
		for (String dir : new String[] { "core/src/main/resources", "web/src/main/resources" }) {
			walk(new File(args[0], dir), lang);
		}
		System.out.println(lang + ": " + files + " files, " + failed + " failed");
		System.exit(failed > 0 ? 1 : 0);
	}

	static void walk(File dir, String lang) {
		File[] entries = dir.listFiles();
		if (entries == null) {
			return;
		}
		for (File f : entries) {
			if (f.isDirectory()) {
				walk(f, lang);
				continue;
			}
			String name = f.getName();
			try {
				if (name.endsWith("-" + lang + ".vsl")) {
					files++;
					try (Reader r = new InputStreamReader(new FileInputStream(f), "UTF-8")) {
						velocity.parse(r, name);
					}
				} else if (name.endsWith("_" + lang + ".properties")) {
					files++;
					try (Reader r = new InputStreamReader(new FileInputStream(f), "UTF-8")) {
						new PropertyResourceBundle(r);
					}
				}
			} catch (Exception e) {
				failed++;
				System.out.println(f.getPath() + ": " + e.getMessage());
			}
		}
	}
}
