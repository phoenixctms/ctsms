import java.io.File;
import jxl.*;
/**
 * Prints the sheets of an .xls file (e.g. a setup spreadsheet or an export), one line per row, cells separated by " | ".
 *
 * java -cp <jxl jar> XlsDump.java <file.xls> [max rows per sheet]
 */
public class XlsDump {
	public static void main(String[] a) throws Exception {
		WorkbookSettings ws = new WorkbookSettings(); ws.setEncoding("Cp1252");
		Workbook wb = Workbook.getWorkbook(new File(a[0]), ws);
		int max = a.length > 1 ? Integer.parseInt(a[1]) : Integer.MAX_VALUE;
		for (Sheet s : wb.getSheets()) {
			System.out.println("== sheet " + s.getName() + " rows=" + s.getRows());
			for (int r = 0; r < Math.min(max, s.getRows()); r++) {
				StringBuilder sb = new StringBuilder();
				for (Cell c : s.getRow(r)) sb.append(c.getContents()).append(" | ");
				System.out.println(sb);
			}
		}
	}
}
