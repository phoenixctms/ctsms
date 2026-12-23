/*
 * The module tiles of the portal page collapse sideways like the side panels (common.js). A row takes up to MAX_OPEN_TILES
 * open tiles, collapsed ones do not count. The collapsed modules are kept in the local storage, for each user.
 */
var PortalTiles = (function() {

	var MAX_OPEN_TILES = 5; // columns="5" in portal.xhtml
	var COLLAPSED = 'ctsms-sidepanel-collapsed';

	function getStorageKey(userId) {
		return 'ctsms_portal_collapsed' + (typeof CONTEXT_PATH !== 'undefined' && CONTEXT_PATH != null ? CONTEXT_PATH : '') + '_' + userId;
	}

	function load(userId) {
		try {
			var modules = JSON.parse(window.localStorage.getItem(getStorageKey(userId)));
			return Array.isArray(modules) ? modules : [];
		} catch (e) {
			// no local storage or not readable: all tiles are open
			return [];
		}
	}

	function save(userId, modules) {
		try {
			window.localStorage.setItem(getStorageKey(userId), JSON.stringify(modules));
		} catch (e) {
			// no local storage: the tiles are open again on the next page
		}
	}

	function init(id, userId) {
		var grid = document.getElementById(id);
		var body = grid ? grid.querySelector('table > tbody') : null;
		if (!body) {
			return;
		}
		var rows = [].slice.call(body.rows);
		var cells = [];
		var fillers = []; // the empty cells of the last row
		[].forEach.call(body.querySelectorAll('td.ui-datagrid-column'), function(cell) {
			(getToggler(cell) ? cells : fillers).push(cell);
		});

		function getToggler(cell) {
			return cell.querySelector('.ctsms-sidepanel-toggler');
		}

		function getModule(cell) {
			return getToggler(cell).getAttribute('data-module');
		}

		function isCollapsed(cell) {
			return cell.classList.contains(COLLAPSED);
		}

		function update() {
			var focused = document.activeElement;
			var row = 0;
			var open = 0;
			var rowCells = rows.map(function() {
				return [];
			});
			cells.forEach(function(cell) {
				if (!isCollapsed(cell)) {
					if (open == MAX_OPEN_TILES) {
						row++;
						open = 0;
					}
					open++;
				}
				rowCells[row].push(cell);
				getToggler(cell).setAttribute('aria-expanded', isCollapsed(cell) ? 'false' : 'true');
			});
			// so the open tiles of the last row are as wide as the others
			while (fillers.length < MAX_OPEN_TILES) {
				var filler = document.createElement('td');
				filler.className = 'ui-datagrid-column';
				fillers.push(filler);
			}
			fillers.forEach(function(filler, i) {
				if (i < MAX_OPEN_TILES - open) {
					rowCells[row].push(filler);
				} else if (filler.parentNode) {
					filler.parentNode.removeChild(filler);
				}
			});
			rows.forEach(function(tr, i) {
				rowCells[i].forEach(function(cell, j) {
					if (tr.cells[j] != cell) {
						tr.insertBefore(cell, tr.cells[j] || null);
					}
				});
				tr.style.display = rowCells[i].length ? '' : 'none';
			});
			// a moved element loses the focus
			if (focused && focused != document.activeElement && body.contains(focused)) {
				focused.focus();
			}
		}

		var collapsed = load(userId);
		cells.forEach(function(cell) {
			cell.classList.add('ctsms-sidepanel-column');
			cell.classList.toggle(COLLAPSED, collapsed.indexOf(getModule(cell)) >= 0);
		});
		update();

		jQuery(body).on('sidepaneltoggle', function() {
			update();
			save(userId, cells.filter(isCollapsed).map(getModule));
		});
	}

	return { init : init };
})();
