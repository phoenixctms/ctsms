import java.io.File;

import javax.imageio.ImageIO;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

/**
 * Renders the pages of a PDF to PNG files (<pdf>-<page>.png next to it, or into a folder), e.g. to look at a PDF export.
 *
 * java -cp <pdfbox class path> PdfToPng.java <file.pdf> [dpi] [out folder]
 */
public class PdfToPng {

	public static void main(String[] args) throws Exception {
		File pdf = new File(args[0]);
		float dpi = args.length > 1 ? Float.parseFloat(args[1]) : 100f;
		File out = args.length > 2 ? new File(args[2]) : pdf.getAbsoluteFile().getParentFile();
		out.mkdirs();
		String base = pdf.getName().replaceFirst("\\.pdf$", "");
		try (PDDocument doc = Loader.loadPDF(pdf)) {
			PDFRenderer renderer = new PDFRenderer(doc);
			for (int p = 0; p < doc.getNumberOfPages(); p++) {
				File png = new File(out, base + "-" + (p + 1) + ".png");
				ImageIO.write(renderer.renderImageWithDPI(p, dpi), "png", png);
				System.out.println(png);
			}
		}
	}
}
