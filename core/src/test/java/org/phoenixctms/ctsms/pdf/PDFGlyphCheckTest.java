// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.pdf;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.phoenixctms.ctsms.util.Settings;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * The characters of input field texts that the fonts of the eCRF, eCRF specification, inquiry and proband list attribute PDFs cannot print.
 */
public class PDFGlyphCheckTest {

	private final static String FONTS = "Courier-Bold, Helvetica, Helvetica-Bold, Helvetica-Oblique";
	// Georgian, Chinese, a check mark: no glyph in the Liberation fonts
	private final static String MISSING = "Title \u10E5 and \u4E2D \u2713";
	// Czech, Latvian, Lithuanian, German, a relation sign, a decomposed c with caron (NFC: one character), a tab
	private final static String PRINTABLE = "\u017Dlu\u0165ou\u010Dk\u00FD k\u016F\u0148 \u0101\u0137\u0105 \u00E4\u00DF \u2265 5 c\u030C\tx";

	private Settings settings;

	@BeforeClass
	public void setUp() throws Exception {
		// the bundles of the PDF settings, set by Spring in the application
		Constructor<Settings> constructor = Settings.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		settings = constructor.newInstance();
		setFontSettings(settings, "pdfglyphchecktest");
	}

	static void setFontSettings(Settings settings, String bundleBasename) {
		settings.setEcrfPdfSettingsBundleBasename(bundleBasename);
		settings.setEcrfSpecificationPdfSettingsBundleBasename(bundleBasename);
		settings.setInquiriesPdfSettingsBundleBasename(bundleBasename);
		settings.setProbandListEntryTagsPdfSettingsBundleBasename(bundleBasename);
	}

	private static List<String> check(String... keysAndTexts) {
		LinkedHashMap<String, String> texts = new LinkedHashMap<String, String>();
		for (int i = 0; i < keysAndTexts.length; i += 2) {
			texts.put(keysAndTexts[i], keysAndTexts[i + 1]);
		}
		return PDFGlyphCheck.toStrings(PDFGlyphCheck.check(texts));
	}

	private static String line(String character, String texts) {
		return line(character, FONTS, texts);
	}

	private static String line(String character, String fonts, String texts) {
		return character + ": no glyph in PDF font " + fonts + ", prints as \u25A1 - in " + texts;
	}

	@Test
	public void testMissingAndPrintable() {
		Assert.assertEquals(check("a", PRINTABLE), new ArrayList<String>());
		Assert.assertEquals(check("a", PRINTABLE, "b", MISSING, "c", "", "d", null, "e", "\u2713 \u10E5"), Arrays.asList(
				line("\u10E5 (U+10E5)", "b, e"),
				line("\u4E2D (U+4E2D)", "b"),
				line("\u2713 (U+2713)", "b, e")));
		Assert.assertNull(PDFGlyphCheck.getMissingCharacters(PRINTABLE, null, ""));
		Assert.assertEquals(PDFGlyphCheck.getMissingCharacters(PRINTABLE, MISSING), Arrays.asList("\u10E5 (U+10E5)", "\u4E2D (U+4E2D)", "\u2713 (U+2713)"));
	}

	@Test
	public void testTextsListed() {
		String[] keysAndTexts = new String[16];
		for (int i = 0; i < 8; i++) {
			keysAndTexts[2 * i] = "pu.t" + i + ".title";
			keysAndTexts[2 * i + 1] = "\u10E5\u10E5 \u10E5"; // repeated in a text: the text is listed once
		}
		Assert.assertEquals(check(keysAndTexts), Arrays.asList(line("\u10E5 (U+10E5)", "pu.t0.title, pu.t1.title, pu.t2.title, pu.t3.title, pu.t4.title (+3)")));
		Collection<PDFGlyphCheck.MissingGlyph> missing = PDFGlyphCheck.check(new LinkedHashMap<String, String>() {

			{
				put("x", MISSING);
			}
		});
		PDFGlyphCheck.MissingGlyph first = missing.iterator().next();
		Assert.assertEquals(first.getCharacterTexts(), "\u10E5 (U+10E5): x");
		Assert.assertEquals(first.getCodePoint(), 0x10E5);
	}

	@Test
	public void testConcurrentChecks() throws Exception {
		final List<String> expected = check("a", PRINTABLE, "b", MISSING);
		ExecutorService executor = Executors.newFixedThreadPool(8);
		try {
			ArrayList<Future<List<String>>> results = new ArrayList<Future<List<String>>>();
			for (int i = 0; i < 64; i++) {
				final int n = i;
				results.add(executor.submit(new Callable<List<String>>() {

					@Override
					public List<String> call() {
						// a new character per task too, so the threads also probe glyphs that are not cached yet
						String extra = new String(Character.toChars(0x0400 + n));
						List<String> result = check("a", PRINTABLE + extra, "b", MISSING);
						return result;
					}
				}));
			}
			for (Future<List<String>> result : results) {
				Assert.assertEquals(result.get(), expected);
			}
		} finally {
			executor.shutdownNow();
		}
	}

	@Test
	public void testFontsLoadedOnce() {
		List<String> expected = check("a", PRINTABLE, "b", MISSING);
		int loads = PDFGlyphCheck.getFontLoads();
		for (int i = 0; i < 10; i++) {
			Assert.assertEquals(check("a", PRINTABLE, "b", MISSING), expected);
		}
		Assert.assertEquals(PDFGlyphCheck.getFontLoads(), loads, "fonts loaded again");
		try {
			// the settings changed (reloaded): the fonts are loaded again, once
			setFontSettings(settings, "pdfglyphchecktest-courier");
			Assert.assertEquals(check("b", "\u10E5"), Arrays.asList(line("\u10E5 (U+10E5)", "Courier, Helvetica", "b")));
			Assert.assertEquals(check("b", "\u10E5"), Arrays.asList(line("\u10E5 (U+10E5)", "Courier, Helvetica", "b")));
			Assert.assertEquals(PDFGlyphCheck.getFontLoads(), loads + 1);
			// a font that cannot be loaded: nothing is reported, the check does not fail
			setFontSettings(settings, "pdfglyphchecktest-missing");
			Assert.assertEquals(check("b", MISSING), new ArrayList<String>());
			Assert.assertNull(PDFGlyphCheck.getMissingCharacters(MISSING));
		} finally {
			setFontSettings(settings, "pdfglyphchecktest");
		}
		Assert.assertEquals(check("a", PRINTABLE, "b", MISSING), expected);
		Assert.assertEquals(PDFGlyphCheck.getFontLoads(), loads + 2);
	}

	@Test
	public void testFontFilesWithTheSameName() throws Exception {
		// two different TrueType fonts configured by path, with the same file name: both are checked, listed by their paths
		File dir = Files.createTempDirectory("pdfglyphchecktest").toFile();
		dir.deleteOnExit(); // registered first, deleted last
		File a = copyFont("LiberationSans-Regular.ttf", new File(dir, "a"));
		File b = copyFont("LiberationMono-Bold.ttf", new File(dir, "b"));
		File testClasses = new File(PDFGlyphCheckTest.class.getResource("/pdfglyphchecktest.properties").toURI()).getParentFile();
		File bundle = new File(testClasses, "pdfglyphchecktest-files.properties");
		Writer writer = new OutputStreamWriter(new FileOutputStream(bundle), StandardCharsets.ISO_8859_1);
		try {
			writer.write("font_a=" + a.getCanonicalPath().replace("\\", "/") + "\nfont_b=" + b.getCanonicalPath().replace("\\", "/") + "\n");
		} finally {
			writer.close();
		}
		try {
			setFontSettings(settings, "pdfglyphchecktest-files");
			Assert.assertEquals(check("b", "\u10E5"), Arrays.asList(line("\u10E5 (U+10E5)", a.getCanonicalPath() + ", " + b.getCanonicalPath() + ", Helvetica", "b")));
		} finally {
			setFontSettings(settings, "pdfglyphchecktest");
			bundle.delete();
		}
	}

	private static File copyFont(String fileName, File dir) throws Exception {
		dir.mkdirs();
		dir.deleteOnExit();
		File file = new File(dir, "same.ttf");
		InputStream is = PDFFonts.class.getResourceAsStream("/org/phoenixctms/ctsms/pdf/fonts/" + fileName);
		try {
			Files.copy(is, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
		} finally {
			is.close();
		}
		file.deleteOnExit();
		return file;
	}
}
