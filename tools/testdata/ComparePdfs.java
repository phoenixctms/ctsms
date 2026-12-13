import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

/**
 * Compares the PDFs of two folders (same file names) by layout: the page count, and per page the text lines with their baseline
 * (y, rounded to 0.1 pt) and glyph count, so a changed line break or page break shows even where a font has no Unicode mapping
 * (the standard Type1 fonts of PDFBox 1.8 PDFs). Where both lines have extractable text, the text is compared too; digits count as
 * equal (print timestamps, ids).
 *
 * A difference in a line whose text in B has characters outside cp1252 counts as expected: PDFs printed with the standard Type1
 * fonts (WinAnsi) got such characters wrong, so these lines change on purpose. All other differences are listed.
 *
 * java -cp <pdfbox class path> ComparePdfs.java <folder A> <folder B> [--verbose]
 */
public class ComparePdfs {

	static class Line {

		int glyphs;
		StringBuilder text = new StringBuilder();
	}

	private static List<TreeMap<Long, Line>> pages(File file) throws Exception {
		try (PDDocument doc = Loader.loadPDF(file)) {
			List<TreeMap<Long, Line>> pages = new ArrayList<TreeMap<Long, Line>>();
			for (int p = 1; p <= doc.getNumberOfPages(); p++) {
				TreeMap<Long, Line> lines = new TreeMap<Long, Line>();
				PDFTextStripper stripper = new PDFTextStripper() {

					@Override
					protected void processTextPosition(TextPosition text) {
						long y = Math.round(text.getYDirAdj() * 10.0);
						Line line = lines.computeIfAbsent(y, k -> new Line());
						line.glyphs++;
						String unicode = text.getUnicode();
						line.text.append(unicode != null ? unicode : "");
					}
				};
				stripper.setStartPage(p);
				stripper.setEndPage(p);
				stripper.getText(doc);
				pages.add(lines);
			}
			return pages;
		}
	}

	private static final java.nio.charset.CharsetEncoder CP1252 = java.nio.charset.Charset.forName("windows-1252").newEncoder();

	private static boolean beyondCp1252(Map.Entry<Long, Line> line) {
		return line != null && !CP1252.canEncode(line.getValue().text);
	}

	private static String mask(String text) {
		return text.replaceAll("[0-9]", "0").replaceAll("\\s+", "");
	}

	private static String describe(Map.Entry<Long, Line> line) {
		return line == null ? "<none>" : "y=" + (line.getKey() / 10.0) + " glyphs=" + line.getValue().glyphs + " '" + line.getValue().text + "'";
	}

	public static void main(String[] args) throws Exception {
		File a = new File(args[0]);
		File b = new File(args[1]);
		boolean verbose = args.length > 2 && "--verbose".equals(args[2]);
		// a PDF in only one folder (e.g. its download failed) counts as a difference
		TreeSet<String> names = new TreeSet<String>();
		int missing = 0;
		for (File folder : new File[] { a, b }) {
			for (String name : folder.list()) {
				if (name.endsWith(".pdf") && !names.contains(name)) {
					File other = new File(folder == a ? b : a, name);
					if (other.isFile()) {
						names.add(name);
					} else {
						missing++;
						System.out.println(name + ": only in " + folder);
					}
				}
			}
		}
		int same = 0;
		int pageCountDiffs = 0;
		int layoutDiffs = 0;
		int textDiffs = 0;
		int expectedFiles = 0;
		for (String name : names) {
			List<TreeMap<Long, Line>> pa = pages(new File(a, name));
			List<TreeMap<Long, Line>> pb = pages(new File(b, name));
			if (pa.size() != pb.size()) {
				pageCountDiffs++;
				System.out.println(name + ": pages " + pa.size() + " vs " + pb.size());
				continue;
			}
			String diff = null;
			int expected = 0;
			for (int p = 0; p < pa.size(); p++) {
				List<Map.Entry<Long, Line>> la = new ArrayList<Map.Entry<Long, Line>>(pa.get(p).entrySet());
				List<Map.Entry<Long, Line>> lb = new ArrayList<Map.Entry<Long, Line>>(pb.get(p).entrySet());
				for (int l = 0; l < Math.max(la.size(), lb.size()); l++) {
					Map.Entry<Long, Line> x = l < la.size() ? la.get(l) : null;
					Map.Entry<Long, Line> y = l < lb.size() ? lb.get(l) : null;
					boolean layout = x == null || y == null || !x.getKey().equals(y.getKey()) || x.getValue().glyphs != y.getValue().glyphs;
					boolean text = !layout && x.getValue().text.toString().trim().length() > 0 && y.getValue().text.toString().trim().length() > 0
							&& !mask(x.getValue().text.toString()).equals(mask(y.getValue().text.toString()));
					if (layout || text) {
						if (beyondCp1252(y) && (x == null || y == null || x.getKey().equals(y.getKey()))) {
							expected++;
						} else if (diff == null) {
							diff = (layout ? "layout" : "text") + " differs at page " + (p + 1) + " line " + (l + 1) + ":\n  A: " + describe(x) + "\n  B: " + describe(y);
						}
					}
				}
			}
			if (diff != null) {
				if (diff.startsWith("layout")) {
					layoutDiffs++;
				} else {
					textDiffs++;
				}
				System.out.println(name + ": " + diff);
			} else {
				same++;
				if (expected > 0) {
					expectedFiles++;
				}
				if (verbose || expected > 0) {
					System.out.println(name + ": same (" + pa.size() + " pages)" + (expected > 0 ? ", " + expected + " lines with characters beyond cp1252 changed" : ""));
				}
			}
		}
		System.out.println(names.size() + " compared: " + same + " same (" + expectedFiles + " of them with changed lines beyond cp1252), " + pageCountDiffs + " with other page counts, " + layoutDiffs
				+ " with other line positions or glyph counts, " + textDiffs + " with other text, " + missing + " in one folder only");
	}
}
