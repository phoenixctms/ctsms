# what is left out: drawn by own renderers on PrimeFaces 3 classes, swagger (no jakarta build of 1.6), captcha and photo cam
EXCLUDE = [r'^org/primefaces/component/filedownload/', r'model/(DefaultTreeNode|IDVOTreeNode)\.java', r'component/(datatable/DataTable(Renderer)?|datagrid/|schedule/|captcha/Captcha|photocam/)', r'jersey/(RestApiConfig|resource/SwaggerSecurity)']
RULES += [
    ('pf: RequestContext (shim)', r'(?!x)x', ''),
    ('pf: DefaultStreamedContent constructor', r'new DefaultStreamedContent\(', 'org.phoenixctms.spike.shim.Content.of('),
    ('pf: menu component -> menu model', r'import org\.primefaces\.component\.(menuitem\.MenuItem|submenu\.Submenu);', lambda m: 'import org.phoenixctms.spike.shim.%s;' % m[1].split('.')[1]),
    ('pf: menu model package', r'import org\.primefaces\.model\.(DefaultMenuModel|MenuModel);', r'import org.primefaces.model.menu.\1;'),
    ('pf: menu model add', r'\.(addMenuItem|addSubmenu)\(', '.getElements().add('),
    ('pf: UploadedFile package', r'import org\.primefaces\.model\.UploadedFile;', 'import org.primefaces.model.file.UploadedFile;'),
    ('pf: UploadedFile methods', r'ploadedFile\.getContents\(\)', 'ploadedFile.getContent()'),
    ('pf: UploadedFile methods', r'ploadedFile\.getInputstream\(\)', 'ploadedFile.getInputStream()'),
    ('pf: json package', r'org\.primefaces\.json\.', 'org.primefaces.shaded.json.'),
    ('pf: DateSelectEvent', r'import org\.primefaces\.event\.DateSelectEvent;', 'import org.primefaces.event.SelectEvent;'),
    ('pf: DateSelectEvent', r'\bDateSelectEvent\b', 'SelectEvent'),
    ('pf: schedule (shim, old date API)', r'import org\.primefaces\.(model|event)\.(ScheduleE\w+|LazyScheduleModel);', r'import org.phoenixctms.spike.shim.\2;'),
    ('pf: no component.api.Widget', r'org\.primefaces\.component\.api\.Widget', 'org.primefaces.component.api.PrimeWidget'),
    ('pf: menu item action by expression, not by listener', r'\.addActionListener\(WebUtil\.createActionListenerMethodBinding\((.*)\)\);', r'.setCommand(\1);'),
    ('pf: timeline moved from extensions', r'org\.primefaces\.extensions\.(model|event)\.timeline\.', r'org.primefaces.\1.timeline.'),
]

BRIDGE = """	public abstract List<T> load(int first, int pageSize, String sortField, SortOrder sortOrder, Map<String, String> filters);

	@Override
	public int count(Map<String, org.primefaces.model.FilterMeta> filterBy) {
		return getRowCount(); // set by load
	}

	@Override
	public List<T> load(int first, int pageSize, Map<String, org.primefaces.model.SortMeta> sortBy, Map<String, org.primefaces.model.FilterMeta> filterBy) {
		org.primefaces.model.SortMeta sort = sortBy.values().stream().filter(s -> s.isActive()).findFirst().orElse(null);
		Map<String, String> filters = new HashMap<String, String>();
		for (org.primefaces.model.FilterMeta filter : filterBy.values()) {
			if (filter.isActive() && filter.getFilterValue() != null) {
				filters.put(filter.getField(), filter.getFilterValue().toString());
			}
		}
		return load(first, pageSize, sort != null ? sort.getField() : null, sort != null ? sort.getOrder() : SortOrder.UNSORTED, filters);
	}

	protected abstract List<T> load(PSFVO psf);"""
PER_FILE = {
    'SessionScopeBean.java': [('pf: menu item action by expression, not by listener', r'\.addActionListener\(WebUtil\.createActionListenerMethodBinding\(([^;]*)\)\);', r'.setCommand(\1);')],
    'TreeNodeMarkers.java': [('pf: TreeNode raw types', r'= replaced\.getChildren\(\)\.iterator', '= (Iterator) replaced.getChildren().iterator'), ('pf: TreeNode raw types', r'= node\.getChildren\(\);', '= (List) node.getChildren();')],
    'LazyDataModel.java': [('pf: LazyDataModel load/count', r'	protected abstract List<T> load\(PSFVO psf\);', lambda m: BRIDGE)],
    'TagCloudRenderer.java': [('pf: startScript/endScript gone', r'^\s*(startScript|endScript)\(.*$', '')],
    'TagCloud.java': [('pf: no Widget interface', r' implements org\.primefaces\.component\.api\.\w+', ''), ('pf: @Override gone', r'@Override\s+(public String resolveWidgetVar)', r'\1')],
    'L10nBeanBase.java': [('pf: DataTable filters', r'dataTable\.getFilters\(\)', 'new java.util.HashMap<String, String>()')],
    'RecentEntityMenuBase.java': [
        ('pf: menu component -> menu model', r'import jakarta\.faces\.component\.UIComponent;', 'import org.primefaces.model.menu.MenuElement;'),
        ('pf: menu component -> menu model', r'UIComponent', 'MenuElement'),
        ('pf: menu component -> menu model', r'getContents\(\)', 'getElements()')],
    'ScheduleInventoryBookingBean.java': [('pf: schedule (shim, old date API)', r'selectEvent\.getDate\(\)', '(java.util.Date) selectEvent.getObject()')],
    'ScheduleDutyRosterTurnBean.java': [('pf: schedule (shim, old date API)', r'selectEvent\.getDate\(\)', '(java.util.Date) selectEvent.getObject()')],
    'ProbandEcrfChartsBean.java': [('pf: timeline dates', r'event\.set(Start|End)Date\((\w+)\)', r'event.set\1Date(org.phoenixctms.spike.shim.Content.toLocal(\2))')],
    'TimelineTrialTimelineEventBean.java': [
        ('pf: timeline dates', r'event\.set(Start|End)Date\((.+)\);', r'event.set\1Date(org.phoenixctms.spike.shim.Content.toLocal(\2));'),
        ('pf: timeline dates', r'DateUtil\.clientDayToSystem\(trialTimelineEvent\.get(Start|End)Date\(\)\)', r'DateUtil.clientDayToSystem(org.phoenixctms.spike.shim.Content.toDate(trialTimelineEvent.get\1Date()))')],
    'Application.java': [('swagger 1.6: javax only', r'^.*(swagger|Swagger|ApiListing|[bB]eanConfig).*$', '')],
    'ResourceHandlerWrapper.java': [('pf: PrimeResourceHandler package', r'org\.primefaces\.application\.PrimeResourceHandler', 'org.primefaces.application.resource.PrimeResourceHandler'),
        ('pf: streamed content supplier', r'content\.getStream\(\)', 'content.getStream().get()')],
}

import os
if os.environ.get('SPIKE_SERIALIZABLE'): # what the standard scopes ask for; 'final' also removes the final methods
    RULES += [('bean: implements Serializable', r'^(public (?:abstract )?class \w*Bean(?:Base)?(?: extends [\w<>, ]+?)?)( implements ([^{]+))? \{', lambda m: '%s implements java.io.Serializable%s {' % (m[1], ', ' + m[3] if m[3] else ''))]
    if os.environ['SPIKE_SERIALIZABLE'] == 'final':
        RULES += [('bean: final methods', r'^(\t(?:public|protected) )final ((?!static)[^=;]*\()', r'\1\2')]
