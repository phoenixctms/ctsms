// activity diagrams (d3): journal entries and logins per hour (heatmaps: days x hours) and entries per module (stacked bars).
// The data comes from the bean (ActivityDiagramsBeanBase.getJson()).

// a module keeps its color, whichever modules are shown. Neighbors in the stack (JournalModule order) stay apart for color blind users
var ACTIVITY_MODULE_COLORS = {
	INVENTORY_JOURNAL : '#257de0',
	STAFF_JOURNAL : '#f47230',
	COURSE_JOURNAL : '#00b894',
	USER_JOURNAL : '#f2a600',
	TRIAL_JOURNAL : '#ee7fac',
	PROBAND_JOURNAL : '#008a17',
	INPUT_FIELD_JOURNAL : '#6a4ce2',
	MASS_MAIL_JOURNAL : '#ec4647'
};
var ACTIVITY_OTHER_COLOR = '#8a8a8a';
var ACTIVITY_ENTRIES_RAMP = [ '#cce3fd', '#84b9f3', '#338ced', '#1b64be', '#0e3d7e' ];
var ACTIVITY_LOGONS_RAMP = [ '#fddfcf', '#f9ad86', '#f47230', '#bd4a10', '#742b06' ];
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
		tooltip = d3.select('body').append('div').attr('class', 'ui-widget ctsms-activity-tooltip');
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

function _appendActivityDiagram(root, title, width, height) {
	var card = root.append('div').attr('class', 'ui-widget ctsms-activity-diagram');
	card.append('div').attr('class', 'ctsms-activity-diagram-title').text(title);
	var legend = card.append('div').attr('class', 'ctsms-activity-legend');
	var svg = card.append('svg').attr('viewBox', '0 0 ' + width + ' ' + height).attr('width', '100%').attr('role', 'img').attr('aria-label', title);
	return {
		legend : legend,
		svg : svg
	};
}

// as many day labels as fit
function _appendActivityDayAxis(svg, labels, x, bandWidth, y, width) {
	var step = Math.max(1, Math.ceil(90 / bandWidth));
	for (var i = 0; i < labels.length; i += step) {
		svg.append('line').attr('class', 'ctsms-activity-axis').attr('x1', x(i)).attr('x2', x(i)).attr('y1', y).attr('y2', y + 5);
		if (x(i) + 70 < width) {
			svg.append('text').attr('x', x(i) + 3).attr('y', y + 14).text(labels[i]);
		}
	}
}

// counts[day][hour]
function _drawActivityHeatmap(root, data, title, label, counts, ramp, width) {
	var margin = {
		left : 46,
		right : 16,
		top : 4,
		bottom : 22
	};
	var cellHeight = 13;
	var dayCount = data.days.length;
	var cellWidth = Math.min((width - margin.left - margin.right) / dayCount, 48);
	var gap = cellWidth >= 5 ? 1 : 0;
	var plotWidth = dayCount * cellWidth;
	var plotHeight = 24 * cellHeight;
	var diagram = _appendActivityDiagram(root, title, width, margin.top + plotHeight + margin.bottom);
	var svg = diagram.svg;
	var max = 0;
	for (var d = 0; d < dayCount; d++) {
		max = Math.max(max, d3.max(counts[d]));
	}
	// logarithmic: single busy hours (e.g. imports) would leave all others pale
	var color = function(count) {
		return ramp[Math.min(ramp.length - 1, Math.floor(Math.log(count) / Math.log(Math.max(max, 2)) * ramp.length))];
	};
	if (max > 0) {
		diagram.legend.append('span').text(_activityCount(1));
		for (var c = 0; c < ramp.length; c++) {
			diagram.legend.append('span').attr('class', 'ctsms-activity-swatch').style('background-color', ramp[c]);
		}
		diagram.legend.append('span').text(_activityCount(max));
	}
	var x = function(day) {
		return margin.left + day * cellWidth;
	};
	svg.append('rect').attr('class', 'ctsms-activity-plot').attr('x', margin.left).attr('y', margin.top).attr('width', plotWidth).attr('height', plotHeight);
	for (var hour = 0; hour < 24; hour++) {
		if (hour % 3 == 0) {
			svg.append('text').attr('x', margin.left - 6).attr('y', margin.top + hour * cellHeight + 10).attr('text-anchor', 'end').text((hour < 10 ? '0' : '') + hour + ':00');
		}
		for (var day = 0; day < dayCount; day++) {
			if (counts[day][hour] > 0) {
				svg.append('rect').attr('x', x(day)).attr('y', margin.top + hour * cellHeight).attr('width', cellWidth - gap).attr('height', cellHeight - 1).attr('fill',
				        color(counts[day][hour]));
			}
		}
	}
	_appendActivityDayAxis(svg, data.days, x, cellWidth, margin.top + plotHeight, width);
	var marker = svg.append('rect').attr('class', 'ctsms-activity-marker').attr('width', cellWidth).attr('height', cellHeight).style('display', 'none');
	svg.append('rect').attr('class', 'ctsms-activity-hit').attr('x', margin.left).attr('y', margin.top).attr('width', plotWidth).attr('height', plotHeight).on('mousemove',
	        function() {
		        var position = d3.mouse(this);
		        var day = Math.max(0, Math.min(dayCount - 1, Math.floor((position[0] - margin.left) / cellWidth)));
		        var hour = Math.max(0, Math.min(23, Math.floor((position[1] - margin.top) / cellHeight)));
		        marker.attr('x', x(day)).attr('y', margin.top + hour * cellHeight).style('display', null);
		        _showActivityTooltip(data.days[day] + ', ' + hour + ':00 - ' + hour + ':59', [ {
		            value : counts[day][hour],
		            label : label
		        } ]);
	        }).on('mouseleave', function() {
		marker.style('display', 'none');
		_hideActivityTooltip();
	});
}

// days, or weeks (Monday to Sunday) of longer periods
function _drawActivityBars(root, data, width) {
	var margin = {
		left : 56,
		right : 16,
		top : 8,
		bottom : 22
	};
	var plotHeight = 220;
	var plotWidth = width - margin.left - margin.right;
	var weekly = data.days.length > ACTIVITY_MAX_DAILY_BARS;
	var buckets = [];
	var bucketOf = [];
	for (var day = 0; day < data.days.length; day++) {
		if (day == 0 || !weekly || (data.firstWeekday + day) % 7 == 0) {
			buckets.push({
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
	var totals = data.modules.map(function() {
		return 0;
	});
	for (var i = 0; i < data.counts.length; i++) {
		var row = data.counts[i]; // day, hour, module, entries, logins
		if (row[2] >= 0) {
			var counted = buckets[bucketOf[row[0]]];
			counted.counts[row[2]] += row[3];
			counted.total += row[3];
			totals[row[2]] += row[3];
		}
	}
	var diagram = _appendActivityDiagram(root, weekly ? data.texts.modulesWeekly : data.texts.modulesDaily, width, margin.top + plotHeight + margin.bottom);
	var svg = diagram.svg;
	var moduleColor = function(module) {
		return ACTIVITY_MODULE_COLORS[data.modules[module].id] || ACTIVITY_OTHER_COLOR;
	};
	for (var m = 0; m < totals.length; m++) {
		if (totals[m] > 0) {
			var item = diagram.legend.append('span').attr('class', 'ctsms-activity-legend-label');
			item.append('span').attr('class', 'ctsms-activity-swatch').style('background-color', moduleColor(m));
			item.append('span').text(data.modules[m].label + ' (' + _activityCount(totals[m]) + ')');
		}
	}
	var max = d3.max(buckets, function(bucket) {
		return bucket.total;
	});
	var y = d3.scaleLinear().domain([ 0, Math.max(max, 1) ]).nice(4).range([ margin.top + plotHeight, margin.top ]);
	y.ticks(4).forEach(function(tick) {
		if (tick % 1 == 0) {
			svg.append('line').attr('class', 'ctsms-activity-grid').attr('x1', margin.left).attr('x2', width - margin.right).attr('y1', y(tick)).attr('y2', y(tick));
			svg.append('text').attr('x', margin.left - 6).attr('y', y(tick) + 4).attr('text-anchor', 'end').text(_activityCount(tick));
		}
	});
	var bandWidth = plotWidth / buckets.length;
	var barWidth = Math.max(1, Math.min(24, bandWidth - 2));
	var x = function(bucket) {
		return margin.left + bucket * bandWidth;
	};
	buckets.forEach(function(bucket, b) {
		var sum = 0;
		bucket.counts.forEach(function(count, module) {
			if (count > 0) {
				var bottom = y(sum);
				// a gap below the next segment
				sum += count;
				var gap = sum < bucket.total && bottom - y(sum) > 4 ? 2 : 0;
				svg.append('rect').attr('x', x(b) + (bandWidth - barWidth) / 2).attr('y', y(sum) + gap).attr('width', barWidth).attr('height', bottom - y(sum) - gap).attr(
				        'fill', moduleColor(module));
			}
		});
	});
	_appendActivityDayAxis(svg, buckets.map(function(bucket) {
		return bucket.first;
	}), x, bandWidth, margin.top + plotHeight, width);
	var marker = svg.append('rect').attr('class', 'ctsms-activity-marker').attr('y', margin.top).attr('width', bandWidth).attr('height', plotHeight).style('display', 'none');
	svg.append('rect').attr('class', 'ctsms-activity-hit').attr('x', margin.left).attr('y', margin.top).attr('width', plotWidth).attr('height', plotHeight).on('mousemove',
	        function() {
		        var b = Math.max(0, Math.min(buckets.length - 1, Math.floor((d3.mouse(this)[0] - margin.left) / bandWidth)));
		        marker.attr('x', x(b)).style('display', null);
		        var lines = [];
		        // like the stack, from top to bottom
		        for (var module = data.modules.length - 1; module >= 0; module--) {
			        if (buckets[b].counts[module] > 0) {
				        lines.push({
				            color : moduleColor(module),
				            value : buckets[b].counts[module],
				            label : data.modules[module].label
				        });
			        }
		        }
		        lines.push({
		            value : buckets[b].total,
		            label : data.texts.total
		        });
		        _showActivityTooltip(buckets[b].first == buckets[b].last ? buckets[b].first : buckets[b].first + ' - ' + buckets[b].last, lines);
	        }).on('mouseleave', function() {
		marker.style('display', 'none');
		_hideActivityTooltip();
	});
}

function showActivityDiagrams(containerId, data) {
	_hideActivityTooltip();
	var container = document.getElementById(containerId);
	if (container == null || data == null) {
		return;
	}
	var root = d3.select(container);
	root.selectAll('*').remove();
	if (data.counts.length == 0) {
		root.append('div').text(data.texts.empty);
		return;
	}
	var width = Math.max(container.clientWidth - 18, 600); // without the padding and border of the diagram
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
	_drawActivityHeatmap(root, data, data.texts.entries, data.texts.entriesUnit, entries, ACTIVITY_ENTRIES_RAMP, width);
	_drawActivityHeatmap(root, data, data.texts.logons, data.texts.logonsUnit, logons, ACTIVITY_LOGONS_RAMP, width);
	_drawActivityBars(root, data, width);
}
