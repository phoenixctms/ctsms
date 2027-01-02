package org.phoenixctms.ctsms.web.component.datatable;

import java.util.LinkedHashSet;
import java.util.Map;

import jakarta.faces.context.FacesContext;
import jakarta.faces.event.PhaseId;

/**
 * Hands the selected row to the bean when the model is updated, not already when the request is decoded and again when the table is
 * rendered: the beans load the record then, with all that is shown of it. A link within the record would be gone before it is looked for
 * (a file of a field on another page), and unsaved input be lost if the validation fails.
 */
public class SelectionFeature extends org.primefaces.component.datatable.feature.SelectionFeature {

	@Override
	public void decode(FacesContext context, org.primefaces.component.datatable.DataTable table) {
		super.decode(context, table);
		((DataTable) table).setSelectionSubmitted(true);
	}

	/**
	 * For rendering: the selection of the bean, or the submitted one if the model was not updated.
	 */
	@Override
	public void decodeSelectionRowKeys(FacesContext context, org.primefaces.component.datatable.DataTable table) {
		if (!((DataTable) table).isSelectionSubmitted()) {
			table.setSelectedRowKeys(null);
		}
		super.decodeSelectionRowKeys(context, table);
	}

	@Override
	protected void setSelection(FacesContext context, org.primefaces.component.datatable.DataTable table, boolean multiple, Map<String, Object> selectionMap) {
		if (PhaseId.UPDATE_MODEL_VALUES.equals(context.getCurrentPhaseId())) {
			super.setSelection(context, table, multiple, selectionMap);
		} else {
			table.setSelectedRowKeys(new LinkedHashSet<String>(selectionMap.keySet()));
		}
	}
}
