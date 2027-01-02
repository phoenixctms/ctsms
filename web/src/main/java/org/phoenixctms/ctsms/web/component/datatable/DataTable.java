package org.phoenixctms.ctsms.web.component.datatable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.el.ValueExpression;
import jakarta.faces.component.NamingContainer;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UINamingContainer;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.event.PostRestoreStateEvent;

import org.phoenixctms.ctsms.web.model.LazyDataModel;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.component.api.UIColumn;
import org.primefaces.component.column.Column;
import org.primefaces.component.datatable.feature.DataTableFeatures;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.SortMeta;
import org.primefaces.model.SortOrder;

/**
 * The PrimeFaces data table, with columns the user can hide (see ColumnManagementBean), filter values kept in the session and the page
 * kept in the data model, so both are still there when the table is built again (e.g. when its tab is shown again).
 */
public class DataTable extends org.primefaces.component.datatable.DataTable {

	private final static String DEFAULT_SORT_KEY = "default";
	// what selects a row when clicked: the default of PrimeFaces, and the row toggler
	private final static String ROW_SELECTOR = "td:not(.p-column-unselectable):not(.p-grouped-column),th[role=\"rowheader\"],span:not(.p-c),div.p-row-toggler";
	static {
		DataTableFeatures.replace(org.primefaces.component.datatable.feature.SelectionFeature.class, new SelectionFeature());
	}
	private boolean filtersChanged = false;
	private boolean selectionSubmitted = false;

	/**
	 * The header, the rows, the footer and the filters are all made from these columns.
	 */
	@Override
	public List<UIColumn> collectColumns() {
		return super.collectColumns().stream().filter(column -> !(column instanceof Column) || ColumnManagementBean.isVisible((Column) column))
				.collect(Collectors.toCollection(ArrayList::new));
	}

	/**
	 * Including the ones hidden by the user.
	 */
	public List<Column> getAllColumns() {
		List<Column> columns = new ArrayList<Column>();
		for (UIComponent child : getChildren()) {
			if (child instanceof Column) {
				columns.add((Column) child);
			}
		}
		return columns;
	}

	/**
	 * The selected row is the one of the bean, or the one sent with this request. The row keys kept from the last response are dropped: they
	 * would be set as the selection while rendering, and replace a record the bean has just added or loaded with the one selected before.
	 */
	@Override
	public void processEvent(ComponentSystemEvent event) {
		super.processEvent(event);
		if (event instanceof PostRestoreStateEvent && event.getComponent() == this) {
			setSelectedRowKeys(null);
		}
	}

	/**
	 * The client id of the table itself, also while it is positioned on a row.
	 */
	public static String getBaseClientId(UIComponent table) {
		FacesContext context = FacesContext.getCurrentInstance();
		UIComponent parent = table.getParent();
		while (parent != null && !(parent instanceof NamingContainer)) {
			parent = parent.getParent();
		}
		String containerId = parent != null ? parent.getContainerClientId(context) : null;
		return containerId != null && containerId.length() > 0 ? containerId + UINamingContainer.getSeparatorChar(context) + table.getId() : table.getId();
	}

	/**
	 * The views give the default order as an expression with the variable of the rows, see initSortBy.
	 */
	@Override
	public Object getSortBy() {
		return null;
	}

	/**
	 * With the default order of the views, sortBy="#{row.vo.id}" and sortOrder="descending" (ascending if not given), set at the column
	 * with the same expression. Rows can also be ordered by something no column shows.
	 */
	@Override
	public Map<String, SortMeta> initSortBy(FacesContext context) {
		Map<String, SortMeta> sortBy = super.initSortBy(context);
		ValueExpression expression = getValueExpression("sortBy");
		if (expression != null) {
			SortOrder sortOrder = "descending".equalsIgnoreCase((String) getAttributes().get("sortOrder")) ? SortOrder.DESCENDING : SortOrder.ASCENDING;
			for (SortMeta sort : sortBy.values()) {
				if (sort.getSortBy() != null && expression.getExpressionString().equals(sort.getSortBy().getExpressionString())) {
					sort.setOrder(sortOrder);
					return sortBy;
				}
			}
			SortMeta sort = SortMeta.builder().field(new Column().resolveField(context, expression)).sortBy(expression).order(sortOrder).build();
			sortBy.put(DEFAULT_SORT_KEY, sort);
			setSortByAsMap(sortBy);
		}
		return sortBy;
	}

	/**
	 * The filter values are strings (or come from the filter facet of the column), which the services take.
	 */
	@Override
	public boolean isFilterMatchModeOptionsSupported() {
		return false;
	}

	@Override
	public Map<String, FilterMeta> initFilterBy(FacesContext context) {
		Map<String, FilterMeta> filterBy = super.initFilterBy(context);
		Map<String, String> filters = getFilters();
		for (FilterMeta filter : filterBy.values()) {
			if (!filter.isGlobalFilter() && filters.containsKey(filter.getField())) {
				filter.setFilterValue(filters.get(filter.getField()));
			}
		}
		return filterBy;
	}

	@Override
	public void updateFilterByValuesWithFilterRequest(FacesContext context, Map<String, FilterMeta> filterBy) {
		super.updateFilterByValuesWithFilterRequest(context, filterBy);
		filtersChanged = WebUtil.getSessionScopeBean().setFilterMap(getBaseClientId(this), getFilterValues(filterBy));
	}

	/**
	 * A filter request goes to the first page if the filters changed. Otherwise the table stays where it is: the views filter to reload the
	 * rows after an update.
	 */
	@Override
	public void processValidators(FacesContext context) {
		int first = getFirst();
		super.processValidators(context);
		if (DataTableFeatures.filterFeature().shouldDecode(context, this) && !filtersChanged) {
			setFirst(first);
		}
	}

	/**
	 * The bean gets the selected row here, see SelectionFeature.
	 */
	@Override
	public void processUpdates(FacesContext context) {
		super.processUpdates(context);
		if (isRendered() && selectionSubmitted) {
			DataTableFeatures.selectionFeature().decodeSelection(context, this, getSelectedRowKeys());
			selectionSubmitted = false;
		}
	}

	/**
	 * Whether a selected row came with this request that the bean has not got yet.
	 */
	boolean isSelectionSubmitted() {
		return selectionSubmitted;
	}

	void setSelectionSubmitted(boolean selectionSubmitted) {
		this.selectionSubmitted = selectionSubmitted;
	}

	@Override
	public String getRowSelector() {
		String rowSelector = super.getRowSelector();
		return rowSelector != null ? rowSelector : ROW_SELECTOR;
	}

	/**
	 * The values of the active filters by field.
	 */
	public static Map<String, String> getFilterValues(Map<String, FilterMeta> filterBy) {
		Map<String, String> filters = new HashMap<String, String>();
		for (FilterMeta filter : filterBy.values()) {
			if (!filter.isGlobalFilter() && filter.isActive()) {
				filters.put(filter.getField(), filter.getFilterValue().toString());
			}
		}
		return filters;
	}

	/**
	 * The filter values kept in the session, by field.
	 */
	public Map<String, String> getFilters() {
		return WebUtil.getSessionScopeBean().getFilterMap(getBaseClientId(this));
	}

	public void clearFilters() {
		getFilters().clear();
		// initialized again when needed
		setFilterByAsMap(null);
		// not setFirst(): beans clear the filters while they are created, the data model is theirs then
		super.setFirst(0);
	}

	/**
	 * Takes the number of rows before the first row: the page is computed from both, the base class sets them the other way round.
	 */
	@Override
	public void updatePaginationData(FacesContext context) {
		super.updatePaginationData(context);
		setFirst(Integer.parseInt(context.getExternalContext().getRequestParameterMap().get(getClientId(context) + "_first")));
	}

	public static void clearFilters(String id) {
		DataTable dataTable = (DataTable) WebUtil.findComponentById(id);
		if (dataTable != null) {
			dataTable.clearFilters();
		}
	}

	public static boolean isRowExpansionRequest(String id) {
		return FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap()
				.containsKey(getBaseClientId(WebUtil.findComponentById(id)) + "_rowExpansion");
	}

	/**
	 * The data model which keeps the page of this table, null if there is none.
	 */
	private LazyDataModel<?> getPageDataModel() {
		org.primefaces.model.LazyDataModel<?> model = getLazyDataModel();
		return model instanceof LazyDataModel && ((LazyDataModel<?>) model).isStorePage() ? (LazyDataModel<?>) model : null;
	}

	@Override
	public int getFirst() {
		LazyDataModel<?> model = getPageDataModel();
		return model != null ? model.getPage() * getRows() : super.getFirst();
	}

	@Override
	public void setFirst(int first) {
		super.setFirst(first);
		LazyDataModel<?> model = getPageDataModel();
		if (model != null) {
			model.setPage(getRows() > 0 ? first / getRows() : 0);
		}
	}
}
