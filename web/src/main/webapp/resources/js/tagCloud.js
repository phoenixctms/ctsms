/*
 * Packs the tags of a tag cloud (component/tagcloud) around the middle of its box: the most active ones first, along a
 * spiral, some short ones of the less active turned by 90 degrees. The tags stay the links the server rendered, in their
 * order; without this script they are shown in rows.
 */
var TagCloudLayout = (function() {

	var SCALES = [ 1, 0.9, 0.8, 0.7, 0.6, 0.5, 0.4 ];
	var NARROW_WIDTH = 0.48; // of the box, two long tags fit side by side
	var MIN_FONT_SIZE = 11; // px
	var BOX_PADDING = 4;
	var GAP_X = 6;
	var GAP_Y = 1;
	var MAX_TURNED_HEIGHT = 0.7; // of the box
	var MAX_TURNED_STRENGTH = 5;

	function overlaps(placed, x, y, w, h) {
		for (var i = 0; i < placed.length; i++) {
			var p = placed[i];
			if (x < p.x + p.w + GAP_X && x + w + GAP_X > p.x && y < p.y + p.h + GAP_Y && y + h + GAP_Y > p.y) {
				return true;
			}
		}
		return false;
	}

	function findPlace(placed, width, height, w, h) {
		if (w > width - 2 * BOX_PADDING || h > height - 2 * BOX_PADDING) {
			return null;
		}
		var maxRadius = height / 2;
		for (var step = 0; step * 0.15 <= maxRadius * 1.5; step++) {
			var radius = step * 0.15;
			var x = width / 2 + radius * Math.cos(step * 0.35) * width / height - w / 2;
			var y = height / 2 + radius * Math.sin(step * 0.35) - h / 2;
			if (x >= BOX_PADDING && y >= BOX_PADDING && x + w <= width - BOX_PADDING && y + h <= height - BOX_PADDING
					&& !overlaps(placed, x, y, w, h)) {
				return { x : x, y : y, w : w, h : h };
			}
		}
		return null;
	}

	// the first free place row by row, which wastes less room than starting in the middle
	function findPlaceInRows(placed, width, height, w, h) {
		for (var y = BOX_PADDING; y + h <= height - BOX_PADDING; y++) {
			for (var x = BOX_PADDING; x + w <= width - BOX_PADDING; x += 2) {
				if (!overlaps(placed, x, y, w, h)) {
					return { x : x, y : y, w : w, h : h };
				}
			}
		}
		return null;
	}

	// places the tags at a scale, wider ones than maxWidth are cut; returns the number of tags without a place
	function pack(tags, width, height, scale, maxWidth, inRows) {
		var placed = [];
		var left = 0;
		for (var i = 0; i < tags.length; i++) {
			var tag = tags[i];
			var style = tag.element.style;
			style.fontSize = Math.max(MIN_FONT_SIZE, tag.fontSize * scale) + 'px';
			style.maxWidth = maxWidth + 'px';
			style.transform = '';
			style.visibility = '';
			// rounded up, as a too narrow box would cut the text
			var w = Math.ceil(tag.element.getBoundingClientRect().width);
			var h = Math.ceil(tag.element.getBoundingClientRect().height);
			var canTurn = !inRows && tag.strength <= MAX_TURNED_STRENGTH && w <= height * MAX_TURNED_HEIGHT;
			var turned = canTurn && i % 3 == 2;
			var place = inRows ? findPlaceInRows(placed, width, height, w, h)
					: (turned ? findPlace(placed, width, height, h, w) : findPlace(placed, width, height, w, h));
			if (!place && canTurn) {
				turned = !turned;
				place = turned ? findPlace(placed, width, height, h, w) : findPlace(placed, width, height, w, h);
			}
			if (place) {
				placed.push(place);
				// a turned tag turns around its middle
				style.left = (place.x + (place.w - w) / 2) + 'px';
				style.top = (place.y + (place.h - h) / 2) + 'px';
				if (turned) {
					style.transform = 'rotate(-90deg)';
				}
			} else {
				style.visibility = 'hidden';
				left++;
			}
		}
		return left;
	}

	function layout(box) {
		var list = box.querySelector('ul');
		var width = box.clientWidth;
		var height = box.clientHeight;
		if (!list || width == 0 || height == 0) {
			return;
		}
		box.classList.remove('ctsms-tagcloud-packed');
		var tags = [].map.call(list.children, function(element, index) {
			element.removeAttribute('style');
			return {
				element : element,
				index : index,
				strength : parseInt(element.getAttribute('data-strength'), 10),
				fontSize : parseFloat(window.getComputedStyle(element).fontSize)
			};
		});
		tags.sort(function(a, b) {
			return b.strength - a.strength || a.index - b.index;
		});
		box.classList.add('ctsms-tagcloud-packed');
		// the largest scale all tags fit at
		for (var i = 0; i < SCALES.length; i++) {
			if (pack(tags, width, height, SCALES[i], width - 2 * BOX_PADDING) == 0) {
				return;
			}
		}
		// too many long tags: cut them and place them in rows, the least active ones still without a place are left out
		pack(tags, width, height, SCALES[SCALES.length - 1], (width - 2 * BOX_PADDING) * NARROW_WIDTH, true);
	}

	return {
		init : function(id) {
			var box = document.getElementById(id);
			if (!box) {
				return;
			}
			var width = 0;
			var height = 0;
			var update = function() {
				if (box.clientWidth != width || box.clientHeight != height) {
					width = box.clientWidth;
					height = box.clientHeight;
					layout(box);
				}
			};
			update();
			if (window.ResizeObserver) {
				new ResizeObserver(function() {
					window.requestAnimationFrame(update);
				}).observe(box);
			} else {
				window.addEventListener('resize', update);
			}
		}
	};
})();
