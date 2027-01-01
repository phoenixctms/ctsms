package org.phoenixctms.ctsms.web.component.datatable;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;

import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.component.api.UIColumn;
import org.primefaces.component.column.Column;

/** SPIKE: what the beans call; the hiding of columns and the kept filters are described in the report. */
public class DataTable extends org.primefaces.component.datatable.DataTable {

	/** replaces the own DataTableRenderer: head, rows, foot and filters of PrimeFaces 17 all ask here */
	@Override
	protected List<UIColumn> collectColumns() {
		List<UIColumn> columns = new ArrayList<UIColumn>();
		for (UIColumn column : super.collectColumns()) {
			if (!(column instanceof Column) || ColumnManagementBean.isVisible((Column) column)) {
				columns.add(column);
			}
		}
		return columns;
	}

	public List<Column> getAllColumns() {
		List<Column> columns = new ArrayList<Column>();
		for (UIComponent child : getChildren()) {
			if (child instanceof Column) {
				columns.add((Column) child);
			}
		}
		return columns;
	}

	public void clearFilters() {
		clearInitialState();
		setFilterByAsMap(null);
		setFirst(0);
	}

	public static void clearFilters(String id) {
		UIComponent table = WebUtil.findComponentById(id);
		if (table instanceof DataTable) {
			((DataTable) table).clearFilters();
		}
	}

	public static boolean isRowExpansionRequest(String id) {
		UIComponent table = WebUtil.findComponentById(id);
		FacesContext context = FacesContext.getCurrentInstance();
		return table != null && context.getExternalContext().getRequestParameterMap().containsKey(table.getClientId(context) + "_rowExpansion");
	}
}
