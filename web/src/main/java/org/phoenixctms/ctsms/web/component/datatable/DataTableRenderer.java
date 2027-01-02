package org.phoenixctms.ctsms.web.component.datatable;

import java.io.IOException;

import jakarta.faces.context.FacesContext;

import org.primefaces.PrimeFaces;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.component.datatable.feature.DataTableFeatures;

/**
 * Tells the client which page the rows of a filter request are from, see DataTable.processValidators. Only the rows are rendered then,
 * the paginator follows by this (primefacesOverrides.js).
 */
public class DataTableRenderer extends org.primefaces.component.datatable.DataTableRenderer {

	public final static String FILTER_PAGE_CALLBACK_PARAM = "filterPage";

	@Override
	public void encodeEnd(FacesContext context, DataTable table) throws IOException {
		super.encodeEnd(context, table);
		if (table.isPaginator() && DataTableFeatures.filterFeature().shouldEncode(context, table)) {
			PrimeFaces.current().ajax().addCallbackParam(FILTER_PAGE_CALLBACK_PARAM, table.getPage());
		}
	}
}
