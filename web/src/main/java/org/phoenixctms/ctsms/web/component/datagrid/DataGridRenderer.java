package org.phoenixctms.ctsms.web.component.datagrid;

import java.io.IOException;
import java.util.Map;

import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;

import org.primefaces.component.dataview.DataView;
import org.primefaces.component.dataview.DataViewRenderer;
import org.primefaces.component.dataview.DataViewGridItem;

/**
 * Renders the grid of p:dataView as a table with any number of columns, as p:dataGrid was. The grid of PrimeFaces needs the library
 * PrimeFlex and has 1, 2, 3, 4, 6 or 12 columns.
 */
public class DataGridRenderer extends DataViewRenderer {

	private final static String TABLE_CLASS = "p-datagrid-data";
	private final static String ROW_CLASS = "p-datagrid-row";
	private final static String COLUMN_CLASS = "p-datagrid-column";

	@Override
	protected void encodeGridLayout(FacesContext context, DataView dataView) throws IOException {
		DataViewGridItem item = dataView.getGridItem();
		ResponseWriter writer = context.getResponseWriter();
		int columns = item.getColumns();
		int first = dataView.getFirst();
		int rows = dataView.getRows();
		int available = Math.max(0, dataView.getRowCount() - first);
		int count = rows > 0 ? Math.min(rows, available) : available;
		String rowIndexVar = dataView.getRowIndexVar();
		Map<String, Object> requestMap = context.getExternalContext().getRequestMap();
		writer.startElement("table", dataView);
		writer.writeAttribute("class", TABLE_CLASS, null);
		writer.startElement("tbody", null);
		for (int i = 0; i < count; i += columns) {
			writer.startElement("tr", null);
			writer.writeAttribute("class", ROW_CLASS, null);
			for (int j = i; j < i + columns; j++) {
				writer.startElement("td", null);
				writer.writeAttribute("class", COLUMN_CLASS, null);
				if (j < count) {
					dataView.setRowIndex(first + j);
					if (rowIndexVar != null) {
						requestMap.put(rowIndexVar, j);
					}
					if (dataView.isRowAvailable()) {
						renderChildren(context, item);
					}
				}
				writer.endElement("td");
			}
			writer.endElement("tr");
		}
		dataView.setRowIndex(-1); // cleanup
		if (rowIndexVar != null) {
			requestMap.remove(rowIndexVar);
		}
		writer.endElement("tbody");
		writer.endElement("table");
	}
}
