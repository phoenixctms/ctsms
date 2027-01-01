// activity diagrams (d3): journal entries and logins per hour (heatmaps: days x hours) and system messages per module (stacked
// bars), styled like the former gnuplot images. The data comes from the bean (ActivityDiagramsBeanBase.getJson()).

// the modules in stacking order, from bottom to top
var ACTIVITY_MODULE_COLORS = {
	INVENTORY_JOURNAL : '#4169e1',
	STAFF_JOURNAL : '#ffbbff',
	COURSE_JOURNAL : '#ffff00',
	TRIAL_JOURNAL : '#00ff00',
	PROBAND_JOURNAL : '#dcdcdc',
	INPUT_FIELD_JOURNAL : '#ff4500',
	USER_JOURNAL : '#b22222',
	MASS_MAIL_JOURNAL : '#8a2be2',
	DEPARTMENT_JOURNAL : '#00ced1',
	CRITERIA_JOURNAL : '#808080'
};
// the colors of the heatmaps at these fractions of the maximum
var ACTIVITY_HEATMAP_STOPS = [ 0, 0.1, 0.2, 0.4, 1 ];
var ACTIVITY_HEATMAP_COLORS = [ '#3860ff', '#00ff00', '#ffff00', '#ffa500', '#ff0000' ];
var ACTIVITY_MAX_DAILY_BARS = 31;

function _activityCount(value) {
	return value.toLocaleString();
}

function _hideActivityTooltip() {
	d3.selectAll('.ctsms-activity-tooltip').remove();
}

// lines: [ { color, value, label } ], the labels are inserted as text
function _showActivityTooltip(title, lines) {
	var tooltip = d3.select('.ctsms-activity-tooltip');
	if (tooltip.empty()) {
		tooltip = d3.select('body').append('div').attr('class', 'p-component ctsms-activity-tooltip');
	}
	tooltip.selectAll('*').remove();
	tooltip.append('div').text(title);
	for (var i = 0; i < lines.length; i++) {
		var line = tooltip.append('div');
		if (lines[i].color) {
			line.append('span').attr('class', 'ctsms-activity-key').style('background-color', lines[i].color);
		}
		line.append('strong').text(_activityCount(lines[i].value) + ' ');
		line.append('span').text(lines[i].label);
	}
	var box = tooltip.node().getBoundingClientRect();
	var x = d3.event.clientX + 14;
	if (x + box.width > window.innerWidth) {
		x = d3.event.clientX - box.width - 14;
	}
	var y = Math.min(d3.event.clientY + 14, window.innerHeight - box.height);
	tooltip.style('left', Math.max(x, 0) + 'px').style('top', Math.max(y, 0) + 'px');
}

function _appendActivityDiagram(root) {
	var card = root.append('div').attr('class', 'p-component ctsms-activity-diagram');
	return card.append('div').attr('class', 'ctsms-activity-diagram-body');
}

function _appendActivitySvg(body, title, width, height) {
	return body.append('svg').attr('viewBox', '0 0 ' + width + ' ' + height).attr('role', 'img').attr('aria-label', title);
}

function _appendActivityTick(svg, x1, y1, x2, y2) {
	svg.append('line').attr('class', 'ctsms-activity-axis').attr('x1', x1).attr('x2', x2).attr('y1', y1).attr('y2', y2);
}

function _appendActivityFrame(svg, x, y, width, height) {
	svg.append('rect').attr('class', 'ctsms-activity-frame').attr('x', x).attr('y', y).attr('width', width).attr('height', height);
}

// counts[day][hour], midnight at the bottom
function _drawActivityHeatmap(root, data, id, title, label, counts, width) {
	var margin = {
		left : 100,
		right : 110,
		top : 8,
		bottom : 26
	};
	var dayCount = data.days.length;
	var plotWidth = width - margin.left - margin.right;
	// square cells for the default period, within limits
	var cellHeight = Math.max(5, Math.min(12, plotWidth / data.defaultDays));
	var plotHeight = 24 * cellHeight;
	var right = margin.left + plotWidth;
	var bottom = margin.top + plotHeight;
	var cellWidth = plotWidth / dayCount;
	var svg = _appendActivitySvg(_appendActivityDiagram(root), title, width, bottom + margin.bottom);
	var max = 1;
	for (var d = 0; d < dayCount; d++) {
		max = Math.max(max, d3.max(counts[d]));
	}
	var color = d3.scaleLinear().domain(ACTIVITY_HEATMAP_STOPS.map(function(stop) {
		return stop * max;
	})).range(ACTIVITY_HEATMAP_COLORS);
	var x = function(day) {
		return margin.left + day * cellWidth;
	};
	var y = function(hour) {
		return bottom - (hour + 1) * cellHeight;
	};
	svg.append('rect').attr('x', margin.left).attr('y', margin.top).attr('width', plotWidth).attr('height', plotHeight).attr('fill', color(0));
	for (var day = 0; day < dayCount; day++) {
		for (var hour = 0; hour < 24; hour++) {
			if (counts[day][hour] > 0) {
				svg.append('rect').attr('class', 'ctsms-activity-cell').attr('x', x(day)).attr('y', y(hour)).attr('width', cellWidth).attr('height', cellHeight).attr('fill',
				        color(counts[day][hour]));
			}
		}
	}
	for (var h = 0; h < 24; h++) {
		var labeled = h % 6 == 0 || h == 23;
		var tickY = y(h) + cellHeight / 2;
		_appendActivityTick(svg, margin.left - (labeled ? 6 : 3), tickY, margin.left, tickY);
		_appendActivityTick(svg, right, tickY, right + (labeled ? 6 : 3), tickY);
		if (labeled) {
			svg.append('text').attr('x', margin.left - 10).attr('y', tickY + 4).attr('text-anchor', 'end').text(
			        d3.format('02')(h) + ':00 - ' + d3.format('02')(h + 1) + ':00');
		}
	}
	// as many day labels as fit, with a small tick in between
	var step = Math.max(1, Math.ceil(100 / cellWidth));
	for (var t = 0; t < dayCount; t += step) {
		var tickX = x(t) + cellWidth / 2;
		_appendActivityTick(svg, tickX, bottom, tickX, bottom + 6);
		_appendActivityTick(svg, tickX, margin.top - 6, tickX, margin.top);
		svg.append('text').attr('x', tickX).attr('y', bottom + 20).attr('text-anchor', 'middle').text(data.days[t]);
		var minor = tickX + step * cellWidth / 2;
		if (step > 1 && minor < right) {
			_appendActivityTick(svg, minor, bottom, minor, bottom + 3);
			_appendActivityTick(svg, minor, margin.top - 3, minor, margin.top);
		}
	}
	_appendActivityFrame(svg, margin.left, margin.top, plotWidth, plotHeight);

	// the color bar
	var barX = right + 24;
	var gradient = svg.append('defs').append('linearGradient').attr('id', id).attr('x1', 0).attr('x2', 0).attr('y1', 1).attr('y2', 0);
	ACTIVITY_HEATMAP_STOPS.forEach(function(stop, i) {
		gradient.append('stop').attr('offset', stop).attr('stop-color', ACTIVITY_HEATMAP_COLORS[i]);
	});
	svg.append('rect').attr('x', barX).attr('y', margin.top).attr('width', 20).attr('height', plotHeight).attr('fill', 'url(#' + id + ')');
	_appendActivityFrame(svg, barX, margin.top, 20, plotHeight);
	var barY = d3.scaleLinear().domain([ 0, max ]).range([ bottom, margin.top ]);
	barY.ticks(6).forEach(function(tick) {
		if (tick % 1 == 0) {
			_appendActivityTick(svg, barX + 20, barY(tick), barX + 24, barY(tick));
			svg.append('text').attr('x', barX + 27).attr('y', barY(tick) + 4).text(_activityCount(tick));
		}
	});
	svg.append('text').attr('transform', 'translate(' + (width - 6) + ',' + (margin.top + plotHeight / 2) + ') rotate(-90)').attr('text-anchor', 'middle').text(label);

	var marker = svg.append('rect').attr('class', 'ctsms-activity-marker').attr('width', cellWidth).attr('height', cellHeight).style('display', 'none');
	svg.append('rect').attr('class', 'ctsms-activity-hit').attr('x', margin.left).attr('y', margin.top).attr('width', plotWidth).attr('height', plotHeight).on('mousemove',
	        function() {
		        var position = d3.mouse(this);
		        var day = Math.max(0, Math.min(dayCount - 1, Math.floor((position[0] - margin.left) / cellWidth)));
		        var hour = Math.max(0, Math.min(23, Math.floor((bottom - position[1]) / cellHeight)));
		        marker.attr('x', x(day)).attr('y', y(hour)).style('display', null);
		        _showActivityTooltip(data.days[day] + ', ' + d3.format('02')(hour) + ':00 - ' + d3.format('02')(hour + 1) + ':00', [ {
		            value : counts[day][hour],
		            label : label
		        } ]);
	        }).on('mouseleave', function() {
		marker.style('display', 'none');
		_hideActivityTooltip();
	});
}

// the ISO week of the n-th day of the period, e.g. 01/2026
function _getActivityWeek(from, n) {
	var parts = from.split('-');
	var date = new Date(Date.UTC(parts[0], parts[1] - 1, parseInt(parts[2], 10) + n));
	date.setUTCDate(date.getUTCDate() + 4 - (date.getUTCDay() || 7)); // the Thursday of the week
	var year = date.getUTCFullYear();
	return d3.format('02')(Math.ceil(((date.getTime() - Date.UTC(year, 0, 1)) / 86400000 + 1) / 7)) + '/' + year;
}

// days, or weeks (Monday to Sunday) of longer periods
function _drawActivityBars(root, data, width) {
	var weekly = data.days.length > ACTIVITY_MAX_DAILY_BARS;
	var order = Object.keys(ACTIVITY_MODULE_COLORS);
	var modules = data.modules.map(function(module, index) {
		return {
		    index : index,
		    label : module.label,
		    color : ACTIVITY_MODULE_COLORS[module.id] || '#808080',
		    position : order.indexOf(module.id),
		    total : 0
		};
	});
	var byIndex = modules.slice();
	modules.sort(function(a, b) {
		return a.position - b.position;
	});
	var buckets = [];
	var bucketOf = [];
	for (var day = 0; day < data.days.length; day++) {
		if (day == 0 || !weekly || (data.firstWeekday + day) % 7 == 0) {
			buckets.push({
			    label : weekly ? _getActivityWeek(data.from, day) : data.days[day],
			    first : data.days[day],
			    total : 0,
			    counts : d3.range(data.modules.length).map(function() {
				    return 0;
			    })
			});
		}
		buckets[buckets.length - 1].last = data.days[day];
		bucketOf.push(buckets.length - 1);
	}
	for (var i = 0; i < data.counts.length; i++) {
		var row = data.counts[i]; // day, hour, module, entries, logins
		if (row[2] >= 0) {
			var counted = buckets[bucketOf[row[0]]];
			counted.counts[row[2]] += row[3];
			counted.total += row[3];
			byIndex[row[2]].total += row[3];
		}
	}
	var title = data.texts.modules;
	var body = _appendActivityDiagram(root);
	var legend = body.append('div').attr('class', 'ctsms-activity-legend');
	modules.forEach(function(module) {
		if (module.total > 0) {
			var item = legend.append('div').attr('class', 'ctsms-activity-legend-label');
			item.append('span').attr('class', 'ctsms-activity-swatch').style('background-color', module.color);
			item.append('span').text(module.label + ' (' + _activityCount(module.total) + ')');
		}
	});
	var margin = {
		left : 56,
		right : 16,
		top : 8,
		bottom : 76
	};
	var plotHeight = 280;
	width = Math.max(width - Math.ceil(legend.node().getBoundingClientRect().width), 400);
	var plotWidth = width - margin.left - margin.right;
	var right = margin.left + plotWidth;
	var bottom = margin.top + plotHeight;
	var svg = _appendActivitySvg(body, title, width, bottom + margin.bottom);
	var max = Math.max(1, d3.max(buckets, function(bucket) {
		return bucket.total;
	}));
	var y = d3.scaleLinear().domain([ 0, max ]).nice(6).range([ bottom, margin.top ]);
	var bandWidth = plotWidth / buckets.length;
	var barWidth = bandWidth * 0.6;
	var x = function(bucket) {
		return margin.left + bucket * bandWidth;
	};
	y.ticks(6).forEach(function(tick) {
		if (tick % 1 == 0) {
			svg.append('line').attr('class', 'ctsms-activity-grid').attr('x1', margin.left).attr('x2', right).attr('y1', y(tick)).attr('y2', y(tick));
			_appendActivityTick(svg, margin.left - 6, y(tick), margin.left, y(tick));
			svg.append('text').attr('x', margin.left - 10).attr('y', y(tick) + 4).attr('text-anchor', 'end').text(max >= 2000 ? tick / 1000 + 'k' : tick);
		}
	});
	var step = Math.max(1, Math.ceil(14 / bandWidth));
	buckets.forEach(function(bucket, b) {
		var center = x(b) + bandWidth / 2;
		if (b % step == 0) {
			svg.append('line').attr('class', 'ctsms-activity-grid').attr('x1', center).attr('x2', center).attr('y1', margin.top).attr('y2', bottom);
			_appendActivityTick(svg, center, bottom, center, bottom + 6);
			svg.append('text').attr('transform', 'translate(' + (center + 4) + ',' + (bottom + 10) + ') rotate(-90)').attr('text-anchor', 'end').text(bucket.label);
		}
	});
	buckets.forEach(function(bucket, b) {
		var sum = 0;
		modules.forEach(function(module) {
			var count = bucket.counts[module.index];
			if (count > 0) {
				svg.append('rect').attr('x', x(b) + (bandWidth - barWidth) / 2).attr('y', y(sum + count)).attr('width', barWidth).attr('height', y(sum) - y(sum + count)).attr(
				        'fill', module.color);
				sum += count;
			}
		});
	});
	_appendActivityFrame(svg, margin.left, margin.top, plotWidth, plotHeight);
	var marker = svg.append('rect').attr('class', 'ctsms-activity-marker').attr('y', margin.top).attr('width', bandWidth).attr('height', plotHeight).style('display', 'none');
	svg.append('rect').attr('class', 'ctsms-activity-hit').attr('x', margin.left).attr('y', margin.top).attr('width', plotWidth).attr('height', plotHeight).on('mousemove',
	        function() {
		        var b = Math.max(0, Math.min(buckets.length - 1, Math.floor((d3.mouse(this)[0] - margin.left) / bandWidth)));
		        marker.attr('x', x(b)).style('display', null);
		        var lines = [];
		        // like the stack, from top to bottom
		        for (var m = modules.length - 1; m >= 0; m--) {
			        var count = buckets[b].counts[modules[m].index];
			        if (count > 0) {
				        lines.push({
				            color : modules[m].color,
				            value : count,
				            label : modules[m].label
				        });
			        }
		        }
		        lines.push({
		            value : buckets[b].total,
		            label : data.texts.total
		        });
		        var days = buckets[b].first == buckets[b].last ? buckets[b].first : buckets[b].first + ' - ' + buckets[b].last;
		        _showActivityTooltip(weekly ? buckets[b].label + ' (' + days + ')' : days, lines);
	        }).on('mouseleave', function() {
		marker.style('display', 'none');
		_hideActivityTooltip();
	});
}

// the diagrams of the tabs, each is drawn when its tab is opened for the first time
var _activityDiagrams = {};

function showActivityDiagrams(data) {
	_hideActivityTooltip();
	_activityDiagrams = {};
	var ids = [ 'activity_diagram_entries', 'activity_diagram_logons', 'activity_diagram_modules' ];
	ids.forEach(function(id) {
		d3.select('#' + id).selectAll('*').remove();
	});
	jQuery('#activity_diagram_tabs').toggle(data != null);
	if (data == null) {
		return;
	}
	var entries = [];
	var logons = [];
	for (var day = 0; day < data.days.length; day++) {
		entries.push(d3.range(24).map(function() {
			return 0;
		}));
		logons.push(d3.range(24).map(function() {
			return 0;
		}));
	}
	for (var i = 0; i < data.counts.length; i++) {
		var row = data.counts[i]; // day, hour, module, entries, logins
		entries[row[0]][row[1]] += row[3];
		logons[row[0]][row[1]] += row[4];
	}
	_activityDiagrams[ids[0]] = function(root, width) {
		_drawActivityHeatmap(root, data, 'activity_gradient_entries', data.texts.entries, data.texts.entriesUnit, entries, width);
	};
	_activityDiagrams[ids[1]] = function(root, width) {
		_drawActivityHeatmap(root, data, 'activity_gradient_logons', data.texts.logons, data.texts.logonsUnit, logons, width);
	};
	_activityDiagrams[ids[2]] = function(root, width) {
		_drawActivityBars(root, data, width);
	};
	drawActivityDiagrams();
}

// a hidden tab has no width
function drawActivityDiagrams() {
	_hideActivityTooltip();
	Object.keys(_activityDiagrams).forEach(function(id) {
		var container = document.getElementById(id);
		if (container != null && container.clientWidth > 0) {
			// without the padding and border of the diagram
			_activityDiagrams[id](d3.select(container), Math.max(container.clientWidth - 18, 600));
			delete _activityDiagrams[id];
		}
	});
}
