import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

/**
 * Compares the PDFs of two folders (same file names): page count and the text lines of each page, so a changed line break or
 * page break shows. Lines that differ only in digits (print timestamps, ids) count as equal.
 *
 * java -cp <pdfbox class path> ComparePdfs.java <folder A> <folder B> [--verbose]
 */
public class ComparePdfs {

	private static List<List<String>> pages(File file) throws Exception {
		try (PDDocument doc = Loader.loadPDF(file)) {
			List<List<String>> pages = new ArrayList<List<String>>();
			PDFTextStripper stripper = new PDFTextStripper();
			stripper.setSortByPosition(true);
			for (int p = 1; p <= doc.getNumberOfPages(); p++) {
				stripper.setStartPage(p);
				stripper.setEndPage(p);
				pages.add(Arrays.asList(stripper.getText(doc).split("\\r?\\n")));
			}
			return pages;
		}
	}

	private static String mask(String line) {
		return line.replaceAll("[0-9]", "0").trim();
	}

	public static void main(String[] args) throws Exception {
		File a = new File(args[0]);
		File b = new File(args[1]);
		boolean verbose = args.length > 2 && "--verbose".equals(args[2]);
		TreeSet<String> names = new TreeSet<String>();
		for (String name : a.list()) {
			if (name.endsWith(".pdf") && new File(b, name).isFile()) {
				names.add(name);
			}
		}
		int same = 0;
		int pageCountDiffs = 0;
		int lineDiffs = 0;
		for (String name : names) {
			List<List<String>> pa = pages(new File(a, name));
			List<List<String>> pb = pages(new File(b, name));
			if (pa.size() != pb.size()) {
				pageCountDiffs++;
				System.out.println(name + ": pages " + pa.size() + " vs " + pb.size());
				continue;
			}
			String diff = null;
			for (int p = 0; p < pa.size() && diff == null; p++) {
				List<String> la = pa.get(p);
				List<String> lb = pb.get(p);
				for (int l = 0; l < Math.max(la.size(), lb.size()) && diff == null; l++) {
					String x = l < la.size() ? la.get(l) : "<none>";
					String y = l < lb.size() ? lb.get(l) : "<none>";
					if (!mask(x).equals(mask(y))) {
						diff = "page " + (p + 1) + " line " + (l + 1) + ":\n  A: " + x + "\n  B: " + y;
					}
				}
			}
			if (diff != null) {
				lineDiffs++;
				System.out.println(name + ": " + diff);
			} else {
				same++;
				if (verbose) {
					System.out.println(name + ": same (" + pa.size() + " pages)");
				}
			}
		}
		System.out.println(names.size() + " compared: " + same + " same, " + pageCountDiffs + " with other page counts, " + lineDiffs + " with other lines");
	}
}
