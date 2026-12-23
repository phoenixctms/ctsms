/*
 * Packs the tags of a tag cloud (component/tagcloud) around the middle of its box: the most active ones first, along a
 * spiral, some short ones of the less active turned by 90 degrees. The tags stay the links the server rendered, in their
 * order; without this script they are shown in rows.
 */
var TagCloudLayout = (function() {

	var SCALES = [ 1.3, 1.15, 1, 0.9, 0.8, 0.7, 0.6, 0.5, 0.4 ];
	// the tags are shortened to a length in the range, the first range at a scale of MIN_SCALE or more is taken
	var LENGTHS = [ null, [ 12, 20 ], [ 10, 16 ], [ 8, 13 ] ];
	var MAX_UNCUT_LENGTH = 14; // shorter texts are never shortened
	var MIN_SCALE = 0.7;
	var MAX_WIDTH = 0.55; // of the box, for all but the first tag; wider ones are shortened
	var NARROW_WIDTH = 0.48; // of the box, two long tags fit side by side
	var MIN_FONT_SIZE = 11; // px
	var MAX_FONT_SIZE = 28;
	var MAX_AGE_REDUCTION = 0.3; // of the font size, among equally active tags the recent ones are larger
	var BOX_PADDING = 4;
	var GAP = 2;
	var LINE_TRIM = 0.22; // of the line height, the empty space above and below the letters
	var MAX_TURNED_HEIGHT = 0.7; // of the box

	// a number from 0 to 1 that looks random, but is the same for a text at every page load
	function random(text) {
		var hash = 7;
		for (var i = 0; i < text.length; i++) {
			hash = (hash * 31 + text.charCodeAt(i)) % 1000003;
		}
		return (hash % 101) / 100;
	}

	// shortens the texts to different lengths; two different texts do not become the same one, if a longer one can avoid it
	function setTexts(tags, range) {
		var used = {};
		for (var i = 0; i < tags.length; i++) {
			var text = tags[i].text;
			if (range && text.length > MAX_UNCUT_LENGTH) {
				var length = range[0] + Math.round(random(text) * (range[1] - range[0]));
				var shortened;
				do {
					shortened = length < text.length - 1 ? text.substring(0, length).replace(/[\s._-]+$/, '') + '...' : text;
					length++;
				} while (used['_' + shortened] && length <= range[1] + 4);
				text = shortened;
			}
			used['_' + text] = true;
			tags[i].link.textContent = text;
		}
	}

	function overlaps(placed, x, y, w, h) {
		for (var i = 0; i < placed.length; i++) {
			var p = placed[i];
			if (x < p.x + p.w + GAP && x + w + GAP > p.x && y < p.y + p.h + GAP && y + h + GAP > p.y) {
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
		for (var step = 0; step * 0.08 <= maxRadius * 1.5; step++) {
			var radius = step * 0.08;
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
	// (all, if one is wider than maxTagWidth)
	function pack(tags, width, height, scale, maxWidth, maxTagWidth, inRows) {
		var placed = [];
		var left = 0;
		for (var i = 0; i < tags.length; i++) {
			var tag = tags[i];
			var style = tag.element.style;
			style.fontSize = Math.min(MAX_FONT_SIZE, Math.max(MIN_FONT_SIZE, tag.fontSize * scale)) + 'px';
			style.maxWidth = maxWidth + 'px';
			style.transform = '';
			style.visibility = '';
			// rounded up, as a too narrow box would cut the text
			var w = Math.ceil(tag.element.getBoundingClientRect().width);
			var lineHeight = tag.element.getBoundingClientRect().height;
			var h = Math.ceil(lineHeight * (1 - LINE_TRIM));
			if (maxTagWidth && i > 0 && w > maxTagWidth) {
				return tags.length;
			}
			var canTurn = !inRows && i > 1 && w <= height * MAX_TURNED_HEIGHT;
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
				style.top = (place.y + (place.h - lineHeight) / 2) + 'px';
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
			var link = element.querySelector('a');
			if (!link.hasAttribute('data-text')) {
				link.setAttribute('data-text', link.textContent);
			}
			return {
				element : element,
				link : link,
				text : link.getAttribute('data-text'),
				index : index,
				strength : parseInt(element.getAttribute('data-strength'), 10),
				fontSize : parseFloat(window.getComputedStyle(element).fontSize)
			};
		});
		tags.sort(function(a, b) {
			return b.strength - a.strength || a.index - b.index;
		});
		var first = 0;
		tags.forEach(function(tag, i) {
			if (tag.strength != tags[first].strength) {
				first = i;
			}
			tag.fontSize *= 1 - MAX_AGE_REDUCTION * (i - first) / tags.length;
		});
		box.classList.add('ctsms-tagcloud-packed');
		var maxWidth = width - 2 * BOX_PADDING;
		for (var i = 0; i < LENGTHS.length; i++) {
			setTexts(tags, LENGTHS[i]);
			for (var j = 0; j < SCALES.length; j++) {
				if (SCALES[j] < MIN_SCALE && i < LENGTHS.length - 1) {
					break;
				}
				if (pack(tags, width, height, SCALES[j], maxWidth, width * MAX_WIDTH) == 0) {
					return;
				}
			}
		}
		// still too many: cut them and place them in rows, the least active ones still without a place are left out
		pack(tags, width, height, SCALES[SCALES.length - 1], maxWidth * NARROW_WIDTH, null, true);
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
