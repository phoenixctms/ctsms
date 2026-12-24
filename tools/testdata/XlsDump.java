import java.io.File;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Prints the sheets of an .xls or .xlsx file (e.g. a setup spreadsheet or an export), one line per row, cells separated by " | ".
 *
 * java -cp "<WEB-INF/lib>/*" XlsDump.java <file.xls/.xlsx> [max rows per sheet]
 */
public class XlsDump {

	public static void main(String[] args) throws Exception {
		int max = args.length > 1 ? Integer.parseInt(args[1]) : Integer.MAX_VALUE;
		DataFormatter formatter = new DataFormatter();
		formatter.setUseCachedValuesForFormulaCells(true);
		try (Workbook workbook = WorkbookFactory.create(new File(args[0]), null, true)) {
			for (Sheet sheet : workbook) {
				int rows = sheet.getLastRowNum() + 1;
				System.out.println("== sheet " + sheet.getSheetName() + " rows=" + rows);
				for (int r = 0; r < Math.min(max, rows); r++) {
					StringBuilder line = new StringBuilder();
					Row row = sheet.getRow(r);
					for (int c = 0; row != null && c < row.getLastCellNum(); c++) {
						line.append(formatter.formatCellValue(row.getCell(c))).append(" | ");
					}
					System.out.println(line);
				}
			}
		}
	}
}
