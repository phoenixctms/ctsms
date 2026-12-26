/*
 * The module tiles of the portal page collapse sideways like the side panels (common.js). An open tile has a defined
 * width (--ctsms-portal-tile-width, default.css): a row takes as many open tiles as fit into the page width, the next ones
 * wrap to the next row. Collapsed tiles do not count. The open tiles of a full row share the width of the row, so they
 * reach the right edge of the page; this leaves room for the collapsed ones of the full row with the most of them, so the
 * tiles of all full rows are equally wide. The open tiles of a row that is not full are as wide as the ones of the full
 * rows, so the tiles of all rows line up; without a full row they have the defined width. The collapsed modules are kept
 * in the local storage, for each user.
 */
var PortalTiles = (function() {

	var DEFAULT_TILE_WIDTH = 300;
	var COLLAPSED = 'ctsms-sidepanel-collapsed';
	var FULL_ROWS = 'ctsms-portal-rows-full';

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
		var columns;
		var cells = [];
		[].forEach.call(body.querySelectorAll('td.ui-datagrid-column'), function(cell) {
			if (getToggler(cell)) {
				cells.push(cell);
			} else {
				cell.parentNode.removeChild(cell); // the data grid fills up the last row
			}
		});

		// the open tiles that fit into a row
		function getColumns() {
			var tileWidth = parseFloat(window.getComputedStyle(body).getPropertyValue('--ctsms-portal-tile-width')) || DEFAULT_TILE_WIDTH;
			return Math.max(1, Math.floor(body.getBoundingClientRect().width / tileWidth));
		}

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
			var rowCells = [ [] ];
			columns = getColumns();
			cells.forEach(function(cell) {
				if (!isCollapsed(cell)) {
					if (open == columns) {
						row++;
						open = 0;
						rowCells.push([]);
					}
					open++;
				}
				rowCells[row].push(cell);
				getToggler(cell).setAttribute('aria-expanded', isCollapsed(cell) ? 'false' : 'true');
			});
			while (rows.length < rowCells.length) {
				rows.push(body.appendChild(rows[0].cloneNode(false)));
			}
			rows.forEach(function(tr, i) {
				(rowCells[i] || []).forEach(function(cell, j) {
					if (tr.cells[j] != cell) {
						tr.insertBefore(cell, tr.cells[j] || null);
					}
				});
				tr.style.display = i < rowCells.length ? '' : 'none';
			});
			// the room for the collapsed tiles next to the open ones of a full row: the most there are in a full row
			var strips = 0;
			var fullRows = false;
			rowCells.forEach(function(tiles) {
				var collapsed = tiles.filter(isCollapsed).length;
				if (tiles.length - collapsed == columns) {
					fullRows = true;
					strips = Math.max(strips, collapsed);
				}
			});
			body.classList.toggle(FULL_ROWS, fullRows);
			body.style.setProperty('--ctsms-portal-columns', columns);
			body.style.setProperty('--ctsms-portal-strips', strips);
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

		if (window.ResizeObserver) {
			new ResizeObserver(function() {
				// not in the callback: the rows change the height of the observed element
				window.requestAnimationFrame(function() {
					if (getColumns() != columns) {
						update();
					}
				});
			}).observe(body);
		} else {
			window.addEventListener('resize', update);
		}

		jQuery(body).on('sidepaneltoggle', function() {
			update();
			save(userId, cells.filter(isCollapsed).map(getModule));
		});
	}

	return { init : init };
})();
