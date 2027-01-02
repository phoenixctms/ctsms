/*
 * Packs the tags of a tag cloud (component/tagcloud) in its box: the most active ones first, along spirals, some turned
 * by 90 degrees. Several arrangements are tried, the one with the best mix is taken. The tags stay the links the server
 * rendered, in their order; without this script they are shown in rows.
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
	var WEIGHTS = [ 700, 600, 600, 400, 400, 400, 300 ]; // from the most to the least active tag
	var MAX_AGE_REDUCTION = 0.3; // of the font size, among equally active tags the recent ones are larger
	var BOX_PADDING = 4;
	var GAP = 1;
	var LINE_TRIM = 0.33; // of the line height, the empty space above and below the letters
	var MAX_TURNED_HEIGHT = 0.7; // of the box
	var TURNED_SHARE = 0.4;
	var DENSITY_WEIGHT = 8; // tags close together against a better mix
	var ARRANGEMENTS = 28; // tried per scale
	var MIX_SCALES = 3; // number of fitting scales to compare
	var SCALE_WEIGHT = 5; // a larger font against a better mix
	var ELLIPSIS = '...';

	function hash(text) {
		var result = 7;
		for (var i = 0; i < text.length; i++) {
			result = (result * 31 + text.charCodeAt(i)) % 1000003;
		}
		return result;
	}

	// random numbers from 0 to 1, but the same ones for a text at every page load
	function randomGenerator(text) {
		var state = hash(text) + 1;
		return function() {
			state = state * 48271 % 2147483647;
			return state / 2147483647;
		};
	}

	// like CommonUtil.clipString with EllipsisPlacement.MID
	function clipStringMid(text, length) {
		var rest = length - ELLIPSIS.length;
		return text.length > length ? text.substring(0, Math.ceil(rest / 2)) + ELLIPSIS + text.substring(text.length - Math.floor(rest / 2)) : text;
	}

	// shortens the texts to different lengths; two different texts do not become the same one, if a longer one can avoid it
	function setTexts(tags, range) {
		var used = {};
		for (var i = 0; i < tags.length; i++) {
			var text = tags[i].text;
			if (range && text.length > MAX_UNCUT_LENGTH) {
				var length = range[0] + Math.round(randomGenerator(text)() * (range[1] - range[0]));
				var shortened;
				do {
					shortened = clipStringMid(text, length);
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

	// the first free place along a spiral around a point
	function findPlace(placed, width, height, w, h, centerX, centerY) {
		if (w > width - 2 * BOX_PADDING || h > height - 2 * BOX_PADDING) {
			return null;
		}
		for (var step = 0; step * 0.08 <= height; step++) {
			var radius = step * 0.08;
			var x = centerX + radius * Math.cos(step * 0.35) * width / height - w / 2;
			var y = centerY + radius * Math.sin(step * 0.35) - h / 2;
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

	// sets the font size and reads the sizes; wider tags than maxWidth are cut
	function measure(tags, scale, maxWidth) {
		tags.forEach(function(tag) {
			var style = tag.element.style;
			style.fontSize = Math.min(MAX_FONT_SIZE, Math.max(MIN_FONT_SIZE, tag.fontSize * scale)) + 'px';
			style.maxWidth = maxWidth + 'px';
			style.transform = '';
			style.visibility = '';
		});
		tags.forEach(function(tag) {
			var rect = tag.element.getBoundingClientRect();
			// rounded up, as a too narrow box would cut the text
			tag.w = Math.ceil(rect.width);
			tag.lineHeight = rect.height;
			tag.h = Math.ceil(rect.height * (1 - LINE_TRIM));
		});
	}

	// places for all tags, or null if they do not fit
	function arrange(tags, width, height, random) {
		var placed = [];
		// the largest tag is not in the middle of the box, so that there is room for turned ones above or below it
		var centerX = width * (0.35 + 0.3 * random());
		var centerY = height * (0.2 + 0.6 * random());
		for (var i = 0; i < tags.length; i++) {
			var w = tags[i].w;
			var h = tags[i].h;
			var canTurn = i > 0 && w <= height * MAX_TURNED_HEIGHT;
			var turned = canTurn && random() < TURNED_SHARE;
			// turned ones start anywhere in the inner part, the spiral would lead them to the sides otherwise
			var x = i == 0 ? centerX : (turned ? width * (0.25 + 0.5 * random()) : (centerX + width / 2) / 2);
			var y = i == 0 ? centerY : height / 2;
			var place = findPlace(placed, width, height, turned ? h : w, turned ? w : h, x, y);
			if (!place && canTurn) {
				turned = !turned;
				place = findPlace(placed, width, height, turned ? h : w, turned ? w : h, x, y);
			}
			if (!place) {
				return null;
			}
			place.angle = turned ? (random() < 0.7 ? -90 : 90) : 0;
			placed.push(place);
		}
		return placed;
	}

	// good are turned tags between the others, not only at the sides, and tags close together
	function rate(places, width, height) {
		var left = width, right = 0, top = height, bottom = 0;
		places.forEach(function(p) {
			left = Math.min(left, p.x);
			right = Math.max(right, p.x + p.w);
			top = Math.min(top, p.y);
			bottom = Math.max(bottom, p.y + p.h);
		});
		var turned = 0;
		var inside = 0;
		var area = 0;
		places.forEach(function(p) {
			area += p.w * p.h;
			if (p.angle) {
				turned++;
				// other tags on both sides
				var before = places.some(function(q) { return !q.angle && q.x + q.w <= p.x && q.y < p.y + p.h && q.y + q.h > p.y; });
				var after = places.some(function(q) { return !q.angle && q.x >= p.x + p.w && q.y < p.y + p.h && q.y + q.h > p.y; });
				if (before && after) {
					inside++;
				}
			}
		});
		var offCenter = Math.abs(left + right - width) / width + Math.abs(top + bottom - height) / height;
		return 2 * Math.min(inside, 3) + Math.min(turned, places.length / 3)
				+ DENSITY_WEIGHT * area / ((right - left) * (bottom - top)) - 2 * offCenter;
	}

	function apply(tags, places) {
		tags.forEach(function(tag, i) {
			var style = tag.element.style;
			var place = places[i];
			if (place) {
				// a turned tag turns around its middle
				style.left = (place.x + (place.w - tag.w) / 2) + 'px';
				style.top = (place.y + (place.h - tag.lineHeight) / 2) + 'px';
				style.transform = place.angle ? 'rotate(' + place.angle + 'deg)' : '';
			} else {
				style.visibility = 'hidden';
			}
		});
	}

	// the best arrangement at a scale, or null if the tags do not fit
	function findBest(tags, width, height, scale) {
		measure(tags, scale, width - 2 * BOX_PADDING);
		var tooWide = tags.some(function(tag, i) {
			return i > 0 && tag.w > width * MAX_WIDTH;
		});
		if (tooWide) {
			return null;
		}
		var random = randomGenerator(tags.map(function(tag) { return tag.text; }).join());
		var best = null;
		for (var i = 0; i < ARRANGEMENTS; i++) {
			var places = arrange(tags, width, height, random);
			if (places) {
				var rating = rate(places, width, height) + SCALE_WEIGHT * scale;
				if (!best || rating > best.rating) {
					best = { places : places, rating : rating, scale : scale };
				}
			}
		}
		return best;
	}

	function pack(tags, width, height, scales) {
		var best = null;
		var count = 0;
		for (var i = 0; i < scales.length && count < MIX_SCALES; i++) {
			var found = findBest(tags, width, height, scales[i]);
			if (found) {
				count++;
				if (!best || found.rating > best.rating) {
					best = found;
				}
			}
		}
		if (best) {
			measure(tags, best.scale, width - 2 * BOX_PADDING);
			apply(tags, best.places);
		}
		return best != null;
	}

	function packInRows(tags, width, height) {
		measure(tags, SCALES[SCALES.length - 1], (width - 2 * BOX_PADDING) * NARROW_WIDTH);
		var placed = [];
		apply(tags, tags.map(function(tag) {
			var place = findPlaceInRows(placed, width, height, tag.w, tag.h);
			if (place) {
				placed.push(place);
			}
			return place;
		}));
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
			var weight = WEIGHTS[Math.floor(i * WEIGHTS.length / tags.length)];
			tag.element.style.fontWeight = weight;
			tag.element.classList.toggle('ctsms-tagcloud-light', weight < 400);
		});
		box.classList.add('ctsms-tagcloud-packed');
		for (var i = 0; i < LENGTHS.length; i++) {
			setTexts(tags, LENGTHS[i]);
			var last = i == LENGTHS.length - 1;
			if (pack(tags, width, height, SCALES.filter(function(scale) { return last || scale >= MIN_SCALE; }))) {
				return;
			}
		}
		// still too many: cut them and place them in rows, the least active ones still without a place are left out
		packInRows(tags, width, height);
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

PrimeFaces.component.TagCloud = class extends PrimeFaces.component.BaseComponent {
	init(cfg) {
		super.init(cfg);
		TagCloudLayout.init(this.id);
	}
};
