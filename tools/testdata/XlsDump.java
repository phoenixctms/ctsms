import java.nio.file.Files;
import java.nio.file.Paths;

import org.apache.poi.ss.usermodel.Sheet;
import org.phoenixctms.ctsms.fileprocessors.xls.XlsReader;

/**
 * Prints the sheets of an .xls or .xlsx file (e.g. a setup spreadsheet or an export) as the setup imports read them, one line per
 * row, cells separated by " | ".
 *
 * java -cp "<WEB-INF/lib>/*" XlsDump.java <file.xls/.xlsx> [max rows per sheet]
 */
public class XlsDump {

	public static void main(String[] args) throws Exception {
		int max = args.length > 1 ? Integer.parseInt(args[1]) : Integer.MAX_VALUE;
		try (XlsReader reader = new XlsReader(Files.readAllBytes(Paths.get(args[0])), null)) {
			Sheet sheet;
			for (int i = 0; (sheet = reader.getSheet(i)) != null; i++) {
				int rows = XlsReader.getRowCount(sheet);
				System.out.println("== sheet " + sheet.getSheetName() + " rows=" + rows);
				for (int r = 0; r < Math.min(max, rows); r++) {
					StringBuilder line = new StringBuilder();
					for (String value : reader.getRow(sheet, r)) {
						line.append(value).append(" | ");
					}
					System.out.println(line);
				}
			}
		}
	}
}
