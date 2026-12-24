import java.io.*; import java.util.*;
import org.apache.poi.hssf.usermodel.*; import org.apache.poi.hssf.util.HSSFColor; import org.apache.poi.ss.usermodel.*; import org.apache.poi.ss.util.CellReference; import org.apache.poi.xssf.usermodel.*;
/**
 * Prints the content and layout of an .xls or .xlsx file, one line per item, so that two files can be compared with diff.
 *
 * java -cp <web app lib>/* ExcelCheck.java <file>
 */
public class ExcelCheck {
	static String hex(Color c) {
		if (c instanceof HSSFColor) { if (((HSSFColor) c).getIndex() == 64) return "-"; short[] t = ((HSSFColor) c).getTriplet(); return String.format("%02X%02X%02X", t[0], t[1], t[2]); }
		if (c instanceof XSSFColor) { byte[] t = ((XSSFColor) c).getRGBWithTint(); if (t == null) t = ((XSSFColor) c).getRGB(); return t == null ? "-" : String.format("%02X%02X%02X", t[0], t[1], t[2]); }
		return "-";
	}
	static String color(Font f, Workbook wb) {
		Color c = f instanceof XSSFFont ? ((XSSFFont) f).getXSSFColor() : ((HSSFFont) f).getHSSFColor((HSSFWorkbook) wb);
		String h = hex(c); return "-".equals(h) ? "000000" : h;
	}
	static String style(CellStyle s, Workbook wb) {
		Font f = wb.getFontAt(s.getFontIndex());
		return f.getFontName() + " " + f.getFontHeight() / 20.0 + (f.getBold() ? " bold" : "") + (f.getItalic() ? " italic" : "") + (f.getUnderline() != 0 ? " underline" : "") + " " + color(f, wb)
				+ " fill=" + (s.getFillPattern() == FillPatternType.NO_FILL ? "-" : s.getFillPattern() + ":" + hex(s.getFillForegroundColorColor()))
				+ " border=" + s.getBorderTop() + "/" + s.getBorderRight() + "/" + s.getBorderBottom() + "/" + s.getBorderLeft()
				+ " align=" + s.getAlignment() + "/" + s.getVerticalAlignment() + (s.getWrapText() ? " wrap" : "") + " rot=" + s.getRotation() + " format=" + s.getDataFormatString().replace("\\", "").toLowerCase();
	}
	public static void main(String[] a) throws Exception {
		try (Workbook wb = WorkbookFactory.create(new File(a[0]), null, true); PrintStream o = new PrintStream(System.out, true, "UTF-8")) {
			for (Sheet s : wb) {
				o.println("sheet " + s.getSheetName() + " default height=" + s.getDefaultRowHeightInPoints() + " width=" + s.getDefaultColumnWidth());
				PrintSetup p = s.getPrintSetup();
				o.println("page paper=" + p.getPaperSize() + " landscape=" + p.getLandscape() + " scale=" + p.getScale() + " fit=" + s.getFitToPage() + " " + p.getFitWidth() + "x" + p.getFitHeight() + " center=" + s.getHorizontallyCenter() + "/" + s.getVerticallyCenter() + " gridlines=" + s.isPrintGridlines() + "/" + s.isDisplayGridlines());
				StringBuilder m = new StringBuilder("margins"); for (PageMargin x : PageMargin.values()) m.append(String.format(Locale.ROOT, " %s=%.2f", x, s.getMargin(x))); o.println(m);
				o.println("header " + s.getHeader().getLeft() + "|" + s.getHeader().getCenter() + "|" + s.getHeader().getRight());
				o.println("footer " + s.getFooter().getLeft() + "|" + s.getFooter().getCenter() + "|" + s.getFooter().getRight());
				o.println("row breaks " + Arrays.toString(s.getRowBreaks()) + " column breaks " + Arrays.toString(s.getColumnBreaks()) + " pane " + (s.getPaneInformation() == null ? "-" : s.getPaneInformation().getVerticalSplitPosition() + "/" + s.getPaneInformation().getHorizontalSplitPosition()));
				List<String> merged = new ArrayList<>(); s.getMergedRegions().forEach(x -> merged.add(x.formatAsString())); Collections.sort(merged); o.println("merged " + merged);
				if (s.getDrawingPatriarch() != null) for (Object x : (Iterable<?>) s.getDrawingPatriarch()) if (x instanceof Picture) {
					ClientAnchor c = ((Picture) x).getClientAnchor(); o.println("picture " + c.getCol1() + "," + c.getRow1() + " - " + c.getCol2() + "," + c.getRow2() + " bytes=" + ((Picture) x).getPictureData().getData().length);
				}
				int cols = 0; for (Row r : s) cols = Math.max(cols, r.getLastCellNum());
				for (int c = 0; c < cols; c++) o.printf(Locale.ROOT, "column %s width=%.1f%s%n", CellReference.convertNumToColString(c), s.getColumnWidth(c) / 256.0, s.isColumnHidden(c) ? " hidden" : "");
				DataFormatter df = new DataFormatter(Locale.ROOT);
				for (Row r : s) {
					o.println("row " + (r.getRowNum() + 1) + " height=" + r.getHeightInPoints());
					for (Cell c : r) o.println(c.getAddress() + " " + c.getCellType() + " '" + df.formatCellValue(c).replace("\n", "\\n") + "' " + style(c.getCellStyle(), wb));
				}
			}
		}
	}
}
