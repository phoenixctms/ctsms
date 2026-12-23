/*
 * The module tiles of the portal page: collapsed and expanded with the button of the title bar, rearranged by dragging the
 * title bar (a tile takes the place it is dropped on). The arrangement is kept in the local storage, for each user.
 */
var PortalTiles = (function() {

	var DRAG_THRESHOLD = 5; // px, a shorter move is a click
	var COLLAPSED = 'ctsms-portalitem-collapsed';
	var DRAGGED = 'ctsms-portalitem-dragged';
	var TARGET = 'ctsms-portalitem-target';

	function getStorageKey(userId) {
		return 'ctsms_portal_tiles' + (typeof CONTEXT_PATH !== 'undefined' && CONTEXT_PATH != null ? CONTEXT_PATH : '') + '_' + userId;
	}

	function load(userId) {
		try {
			var state = JSON.parse(window.localStorage.getItem(getStorageKey(userId)));
			if (state && Array.isArray(state.order) && Array.isArray(state.collapsed)) {
				return state;
			}
		} catch (e) {
			// no local storage or not readable: the default arrangement
		}
		return { order : [], collapsed : [] };
	}

	function init(id, userId) {
		var grid = document.getElementById(id);
		var body = grid ? grid.querySelector('table > tbody') : null;
		if (!body || !body.rows.length) {
			return;
		}
		var drag = null;
		var dragged = false;

		// the cells with a tile, in their order; the data grid fills up the last row with empty ones
		function getCells() {
			return [].filter.call(body.querySelectorAll('td.ui-datagrid-column'), function(cell) {
				return getButton(cell);
			});
		}

		function getButton(cell) {
			return cell.querySelector('.ctsms-portalitem-toggler');
		}

		function getModule(cell) {
			return getButton(cell).getAttribute('data-module');
		}

		function isCollapsed(cell) {
			return cell.classList.contains(COLLAPSED);
		}

		// all cells go to the first row, the rows are laid out by the CSS grid; so the tab order is the visible one
		function arrange(cells) {
			var row = body.rows[0];
			var empty = [].filter.call(body.querySelectorAll('td.ui-datagrid-column'), function(cell) {
				return cells.indexOf(cell) < 0;
			});
			cells.concat(empty).forEach(function(cell) {
				row.appendChild(cell);
			});
		}

		// a row with collapsed tiles only is as high as their title bars, the others are equally high
		function updateRows() {
			var columns = window.getComputedStyle(body).gridTemplateColumns.split(' ').length;
			var rows = [];
			getCells().forEach(function(cell, i) {
				var row = Math.floor(i / columns);
				rows[row] = isCollapsed(cell) && rows[row] != '1fr' ? 'auto' : '1fr';
			});
			body.style.gridTemplateRows = rows.join(' ');
		}

		function setCollapsed(cell, collapsed) {
			cell.classList.toggle(COLLAPSED, collapsed);
			var button = getButton(cell);
			button.setAttribute('aria-expanded', collapsed ? 'false' : 'true');
			button.firstElementChild.className = 'ui-icon ' + (collapsed ? 'ui-icon-plusthick' : 'ui-icon-minusthick');
		}

		function save() {
			var cells = getCells();
			try {
				window.localStorage.setItem(getStorageKey(userId), JSON.stringify({
					order : cells.map(getModule),
					collapsed : cells.filter(isCollapsed).map(getModule)
				}));
			} catch (e) {
				// no local storage: the arrangement is lost with the page
			}
		}

		function findTarget(x, y) {
			var cells = getCells();
			var target = null;
			[].forEach.call(body.querySelectorAll('td.ui-datagrid-column'), function(cell) {
				// the dragged tile is moved by a transform, its place is where it was
				var rect = cell == drag.cell ? drag.rect : cell.getBoundingClientRect();
				if (x >= rect.left && x < rect.right && y >= rect.top && y < rect.bottom) {
					target = cells.indexOf(cell) < 0 ? cells[cells.length - 1] : cell;
				}
			});
			return target == drag.cell ? null : target;
		}

		function setTarget(target) {
			if (drag.target) {
				drag.target.classList.remove(TARGET);
			}
			drag.target = target;
			if (target) {
				target.classList.add(TARGET);
			}
		}

		function endDrag(drop) {
			if (drag && drag.started) {
				var cell = drag.cell;
				var target = drag.target;
				setTarget(null);
				cell.classList.remove(DRAGGED);
				cell.style.transform = '';
				dragged = true;
				if (drop && target) {
					var cells = getCells();
					var to = cells.indexOf(target);
					cells.splice(cells.indexOf(cell), 1);
					cells.splice(to, 0, cell);
					arrange(cells);
					updateRows();
					save();
				}
			}
			drag = null;
		}

		var state = load(userId);
		var cells = getCells();
		var position = function(cell) {
			var index = state.order.indexOf(getModule(cell));
			return index < 0 ? state.order.length : index; // a module not known yet: at the end
		};
		var defaultOrder = cells.slice();
		cells.sort(function(a, b) {
			return position(a) - position(b) || defaultOrder.indexOf(a) - defaultOrder.indexOf(b);
		});
		arrange(cells);
		cells.forEach(function(cell) {
			setCollapsed(cell, state.collapsed.indexOf(getModule(cell)) >= 0);
		});
		updateRows();

		body.addEventListener('click', function(event) {
			// the click at the end of dragging does not open the module; one from the keyboard has no detail
			if (dragged && event.detail > 0) {
				event.preventDefault();
				event.stopPropagation();
			}
			dragged = false;
		}, true);

		body.addEventListener('click', function(event) {
			var button = event.target.closest('.ctsms-portalitem-toggler');
			if (button) {
				event.preventDefault();
				var cell = button.closest('td.ui-datagrid-column');
				setCollapsed(cell, !isCollapsed(cell));
				updateRows();
				save();
			}
		});

		body.addEventListener('dragstart', function(event) {
			// not the links in the title bar on their own
			if (event.target.closest && event.target.closest('.ui-panel-titlebar')) {
				event.preventDefault();
			}
		});

		body.addEventListener('pointerdown', function(event) {
			dragged = false;
			var bar = event.target.closest('.ui-panel-titlebar');
			if (!drag && bar && event.button == 0 && event.isPrimary && !event.target.closest('.ctsms-portalitem-toggler')) {
				drag = { cell : bar.closest('td.ui-datagrid-column'), bar : bar, pointerId : event.pointerId, x : event.clientX, y : event.clientY };
			}
		});

		window.addEventListener('pointermove', function(event) {
			if (!drag || event.pointerId != drag.pointerId) {
				return;
			}
			var x = event.clientX - drag.x;
			var y = event.clientY - drag.y;
			if (!drag.started) {
				if (Math.abs(x) < DRAG_THRESHOLD && Math.abs(y) < DRAG_THRESHOLD) {
					return;
				}
				drag.started = true;
				drag.rect = drag.cell.getBoundingClientRect();
				drag.cell.classList.add(DRAGGED);
				drag.bar.setPointerCapture(drag.pointerId);
			}
			drag.cell.style.transform = 'translate(' + x + 'px,' + y + 'px)';
			setTarget(findTarget(event.clientX, event.clientY));
		});

		window.addEventListener('pointerup', function(event) {
			if (drag && event.pointerId == drag.pointerId) {
				endDrag(true);
			}
		});

		window.addEventListener('pointercancel', function(event) {
			if (drag && event.pointerId == drag.pointerId) {
				endDrag(false);
			}
		});

		window.addEventListener('keydown', function(event) {
			if (drag && drag.started && event.key == 'Escape') {
				endDrag(false);
			}
		});
	}

	return { init : init };
})();
