// the diagrams of a trial (d3), styled like the activity diagrams. The data comes from the beans (TrialDiagramBeanBase.getJson()).

var TRIAL_DIAGRAM_COLOR = '#4169e1';
var TRIAL_DIAGRAM_LIGHT_COLOR = '#c3cff7';
var TRIAL_DIAGRAM_PLAN_COLOR = '#808080';
var TRIAL_DIAGRAM_OPENED_COLOR = '#ff8c00';
var TRIAL_DIAGRAM_RESOLVED_COLOR = '#2e8b57';
var TRIAL_MATRIX_MAX_HEIGHT = 30000; // limit of the canvas

var _trialDiagrams = {
    recruitmentDiagram : _drawRecruitmentDiagram,
    ecrfMatrixDiagram : _drawEcrfMatrixDiagram,
    ecrfIssuesDiagram : _drawEcrfIssuesDiagram,
    probandAttributesDiagram : _drawProbandAttributesDiagram,
    costsDiagram : _drawCostsDiagram
};

// data is null as long as the tab was not opened
function showTrialDiagram(id, data) {
	_hideActivityTooltip();
	var root = d3.select('#trial_' + id);
	root.selectAll('*').remove();
	if (data == null) {
		return;
	}
	if (data.message) {
		root.append('div').attr('class', 'ctsms-activity-content').text(data.message);
		return;
	}
	_trialDiagrams[id](root, data, Math.max(root.node().getBoundingClientRect().width - 20, 600));
}

function _appendTrialTitle(root, title) {
	root.append('div').attr('class', 'p-component ctsms-trial-diagram-title').text(title);
}

// right of the diagram, entries: [ { color or styleClass, label } ]. Returns its width.
function _appendTrialLegend(body, entries) {
	var legend = body.append('div').attr('class', 'ctsms-activity-legend');
	entries.forEach(function(entry) {
		var item = legend.append('div').attr('class', 'ctsms-activity-legend-label');
		var swatch = item.append('span').attr('class', 'ctsms-activity-swatch ctsms-trial-diagram-swatch');
		if (entry.color) {
			swatch.style('background-color', entry.color);
		} else if (entry.styleClass) {
			swatch.classed(entry.styleClass, true);
		}
		item.append('span').text(entry.label);
	});
	return Math.ceil(legend.node().getBoundingClientRect().width);
}

function _clipTrialLabel(label, length) {
	label = label == null ? '' : label;
	return label.length > length ? label.substring(0, length - 1) + '…' : label;
}

function _getTrialPercentage(count, of) {
	return (100 * count / of).toLocaleString(undefined, {
		maximumFractionDigits : 1
	}) + ' %';
}

// "yyyy-MM-dd", a calendar day
function _parseTrialDay(day) {
	var parts = day.split('-');
	return Date.UTC(parts[0], parts[1] - 1, parts[2]);
}

function _getTrialMonth(time, offset) {
	var date = new Date(time);
	return Date.UTC(date.getUTCFullYear(), date.getUTCMonth() + offset, 1);
}

// integer ticks with horizontal lines
function _appendTrialCountAxis(svg, y, left, right) {
	y.ticks(6).forEach(function(tick) {
		if (tick % 1 == 0) {
			svg.append('line').attr('class', 'ctsms-activity-grid').attr('x1', left).attr('x2', right).attr('y1', y(tick)).attr('y2', y(tick));
			_appendActivityTick(svg, left - 6, y(tick), left, y(tick));
			svg.append('text').attr('x', left - 10).attr('y', y(tick) + 4).attr('text-anchor', 'end').text(_activityCount(Math.abs(tick)));
		}
	});
}

// horizontal bars: [ { label, value, part, text } ], the part is drawn over the bar
function _drawTrialBars(root, title, bars, legend, width) {
	_appendTrialTitle(root, title);
	var body = _appendActivityDiagram(root);
	width = Math.max(Math.min(width - _appendTrialLegend(body, legend), 1000), 600);
	var margin = {
	    left : 260,
	    right : 200,
	    top : 8,
	    bottom : 8
	};
	var height = 24;
	var svg = _appendActivitySvg(body, title, width, margin.top + bars.length * height + margin.bottom).style('max-width', width + 'px');
	// amounts can be negative
	var values = [ 0 ];
	bars.forEach(function(bar) {
		values.push(bar.value);
		if (bar.part != null) {
			values.push(bar.part);
		}
	});
	var x = d3.scaleLinear().domain([ d3.min(values), Math.max(d3.max(values), 1) ]).range([ margin.left, width - margin.right ]);
	bars.forEach(function(bar, i) {
		var y = margin.top + i * height;
		var append = function(value, color) {
			svg.append('rect').attr('x', Math.min(x(0), x(value))).attr('y', y + 3).attr('width', Math.abs(x(value) - x(0))).attr('height', height - 6).attr('fill', color);
		};
		svg.append('text').attr('x', margin.left - 8).attr('y', y + 16).attr('text-anchor', 'end').text(_clipTrialLabel(bar.label, 42)).append('title').text(bar.label);
		if (bar.part != null) {
			append(bar.value, TRIAL_DIAGRAM_LIGHT_COLOR);
			append(bar.part, TRIAL_DIAGRAM_COLOR);
		} else {
			append(bar.value, TRIAL_DIAGRAM_COLOR);
		}
		svg.append('text').attr('x', Math.max(x(0), x(bar.value)) + 6).attr('y', y + 16).text(bar.text);
	});
	_appendActivityTick(svg, x(0), margin.top, x(0), margin.top + bars.length * height);
}

function _drawRecruitmentDiagram(root, data, width) {
	_drawRecruitmentProgress(root, data, width);
	_drawTrialBars(root, data.texts.stages, data.stages.map(function(stage) {
		return {
		    label : stage.label,
		    value : stage.count,
		    text : _activityCount(stage.count) + (stage.of > 0 ? ' (' + _getTrialPercentage(stage.count, stage.of) + ')' : '')
		};
	}), [], width);
	_appendTrialTitle(root, data.texts.rates);
	var rates = _appendActivityDiagram(root);
	data.rates.forEach(function(rate) {
		var tile = rates.append('div').attr('class', 'ctsms-trial-diagram-rate');
		tile.append('div').attr('class', 'ctsms-trial-diagram-rate-value').text(rate.of > 0 ? _getTrialPercentage(rate.count, rate.of) : '-');
		tile.append('div').text(rate.label);
		tile.append('div').text(_activityCount(rate.count) + ' / ' + _activityCount(rate.of));
	});
}

// the probands enrolled until the end of each month, and the plan
function _drawRecruitmentProgress(root, data, width) {
	var today = _parseTrialDay(data.today);
	var enrolled = data.enrolled.map(_parseTrialDay);
	var target = data.target || null;
	var planStart = data.start ? _parseTrialDay(data.start) : (enrolled.length > 0 ? enrolled[0] : today);
	var planEnd = data.end ? _parseTrialDay(data.end) : null;
	if (planEnd != null && planEnd <= planStart) {
		planEnd = null;
	}
	var getPlan = function(time) { // a straight line from the start to the end, without an end only the target
		return planEnd == null ? target : target * Math.max(0, Math.min(1, (time - planStart) / (planEnd - planStart)));
	};
	var first = _getTrialMonth(enrolled.length > 0 ? Math.min(planStart, enrolled[0]) : planStart, 0);
	var last = _getTrialMonth(Math.max(today, planEnd || today, first), 1);
	var points = [ {
	    time : first,
	    count : 0
	} ];
	for (var month = first; month <= today; month = _getTrialMonth(month, 1)) {
		var end = _getTrialMonth(month, 1);
		points.push({
		    time : Math.min(end, today),
		    month : month,
		    count : enrolled.filter(function(day) {
			    return day < end && day <= today;
		    }).length
		});
	}
	_appendTrialTitle(root, data.texts.progress);
	var legend = [ {
	    color : TRIAL_DIAGRAM_COLOR,
	    label : data.texts.enrolled
	} ];
	if (target != null) {
		legend.push({
		    color : TRIAL_DIAGRAM_PLAN_COLOR,
		    label : data.texts.plan
		});
	}
	var body = _appendActivityDiagram(root);
	width = Math.max(width - _appendTrialLegend(body, legend), 400);
	var margin = {
	    left : 56,
	    right : 28,
	    top : 10,
	    bottom : 30
	};
	var plotHeight = 260;
	var right = width - margin.right;
	var bottom = margin.top + plotHeight;
	var svg = _appendActivitySvg(body, data.texts.progress, width, bottom + margin.bottom);
	var x = d3.scaleUtc().domain([ first, last ]).range([ margin.left, right ]);
	var y = d3.scaleLinear().domain([ 0, Math.max(target || 0, enrolled.length, 1) ]).nice(6).range([ bottom, margin.top ]);
	_appendTrialCountAxis(svg, y, margin.left, right);
	var months = [];
	for (var m = first; m <= last; m = _getTrialMonth(m, 1)) {
		months.push(m);
	}
	var step = Math.max(1, Math.ceil(months.length * 60 / (right - margin.left)));
	months.forEach(function(m, i) {
		if (i % step == 0) {
			_appendActivityTick(svg, x(m), bottom, x(m), bottom + 6);
			svg.append('text').attr('x', x(m)).attr('y', bottom + 20).attr('text-anchor', 'middle').text(d3.utcFormat('%m/%Y')(m));
		}
	});
	var line = d3.line().x(function(point) {
		return x(point.time);
	}).y(function(point) {
		return y(point.count);
	});
	if (target != null) {
		svg.append('path').attr('class', 'ctsms-trial-diagram-plan').attr('d', line((planEnd == null ? [ first, last ] : [ planStart, planEnd, last ]).map(function(time) {
			return {
			    time : time,
			    count : getPlan(time)
			};
		})));
	}
	svg.append('path').attr('class', 'ctsms-trial-diagram-line').attr('stroke', TRIAL_DIAGRAM_COLOR).attr('d', line(points));
	points.slice(1).forEach(function(point) {
		svg.append('circle').attr('cx', x(point.time)).attr('cy', y(point.count)).attr('r', 3).attr('fill', TRIAL_DIAGRAM_COLOR);
	});
	_appendActivityFrame(svg, margin.left, margin.top, right - margin.left, plotHeight);
	svg.append('rect').attr('class', 'ctsms-activity-hit').attr('x', margin.left).attr('y', margin.top).attr('width', right - margin.left).attr('height', plotHeight).on(
	        'mousemove', function() {
		        var time = x.invert(d3.mouse(this)[0]).getTime();
		        var month = _getTrialMonth(time, 0);
		        var lines = [];
		        points.forEach(function(point) {
			        if (point.month === month) {
				        lines.push({
				            color : TRIAL_DIAGRAM_COLOR,
				            value : point.count,
				            label : data.texts.enrolled
				        });
			        }
		        });
		        if (target != null) {
			        lines.push({
			            color : TRIAL_DIAGRAM_PLAN_COLOR,
			            value : Math.round(getPlan(_getTrialMonth(time, 1))),
			            label : data.texts.plan
			        });
		        }
		        _showActivityTooltip(d3.utcFormat('%m/%Y')(month), lines);
	        }).on('mouseleave', _hideActivityTooltip);
}

function _createTrialCanvas(parent, width, height) {
	var ratio = height * (window.devicePixelRatio || 1) > TRIAL_MATRIX_MAX_HEIGHT ? 1 : window.devicePixelRatio || 1;
	var canvas = parent.append('canvas').attr('width', Math.round(width * ratio)).attr('height', Math.round(height * ratio)).style('width', width + 'px').style('height',
	        height + 'px');
	var context = canvas.node().getContext('2d');
	context.scale(ratio, ratio);
	context.font = '11px ' + jQuery(canvas.node()).css('font-family');
	return {
	    canvas : canvas,
	    context : context
	};
}

function _clipTrialCanvasText(context, text, width) {
	if (context.measureText(text).width <= width) {
		return text;
	}
	while (text.length > 1 && context.measureText(text + '…').width > width) {
		text = text.substring(0, text.length - 1);
	}
	return text + '…';
}

function _getEcrfMatrixColumnLabel(column) { // eCRF, visit
	return column[1] != null ? column[0] + ' (' + column[1] + ')' : column[0];
}

// probands x eCRFs (visits)
function _drawEcrfMatrixDiagram(root, data, width) {
	var counts = data.statuses.map(function() {
		return 0;
	});
	var notStarted = 0;
	var cells = {};
	data.cells.forEach(function(cell) { // row, column, status, forms
		cells[cell[0] + ':' + cell[1]] = cell;
		if (cell[2] >= 0) {
			counts[cell[2]]++;
		} else {
			notStarted++;
		}
	});
	var legend = [ {
		label : data.texts.notStarted + ' (' + _activityCount(notStarted) + ')'
	} ];
	data.statuses.forEach(function(status, i) {
		if (counts[i] > 0) {
			legend.push({
			    color : status.color,
			    label : status.label + ' (' + _activityCount(counts[i]) + ')'
			});
		}
	});
	if (data.cells.length < data.rows.length * data.columns.length) {
		legend.push({
		    styleClass : 'ctsms-trial-diagram-hatched',
		    label : data.texts.notApplicable
		});
	}
	var body = _appendActivityDiagram(root);
	width -= _appendTrialLegend(body, legend);
	var labelWidth = 110;
	var headerHeight = 150;
	var cellWidth = Math.max(16, Math.min(40, Math.floor((width - labelWidth - 20) / data.columns.length)));
	var cellHeight = Math.max(1, Math.min(16, Math.floor(TRIAL_MATRIX_MAX_HEIGHT / data.rows.length)));
	var rowLabelStep = Math.ceil(12 / cellHeight);
	var matrixWidth = labelWidth + data.columns.length * cellWidth + 1;
	var gap = cellHeight > 4 ? 1 : 0;
	var scroll = body.append('div').attr('class', 'p-component ctsms-trial-matrix');
	var header = _createTrialCanvas(scroll.append('div').attr('class', 'ctsms-trial-matrix-header').style('width', matrixWidth + 'px'), matrixWidth, headerHeight).context;
	header.fillStyle = '#191919';
	data.columns.forEach(function(column, c) {
		header.save();
		header.translate(labelWidth + (c + 0.5) * cellWidth + 4, headerHeight - 4);
		header.rotate(-Math.PI / 2);
		header.fillText(_clipTrialCanvasText(header, _getEcrfMatrixColumnLabel(column), headerHeight - 8), 0, 0);
		header.restore();
	});
	var matrix = _createTrialCanvas(scroll, matrixWidth, data.rows.length * cellHeight + 1);
	var context = matrix.context;
	data.rows.forEach(function(row, r) { // position, proband id
		var y = r * cellHeight;
		if (r % rowLabelStep == 0) {
			context.fillStyle = '#191919';
			context.fillText(row[0] + '. (' + row[1] + ')', 4, y + Math.max(cellHeight - 4, 10));
		}
		data.columns.forEach(function(column, c) {
			var x = labelWidth + c * cellWidth;
			var cell = cells[r + ':' + c];
			if (cell == null) {
				context.strokeStyle = '#c0c0c0';
				context.beginPath();
				context.moveTo(x + 1, y + cellHeight - gap);
				context.lineTo(x + cellWidth - 1, y + gap);
				context.stroke();
				return;
			}
			context.fillStyle = cell[2] >= 0 ? data.statuses[cell[2]].color : '#ffffff';
			context.fillRect(x, y, cellWidth - gap, cellHeight - gap);
			if (gap > 0) {
				context.strokeStyle = '#dcdcdc';
				context.strokeRect(x + 0.5, y + 0.5, cellWidth - 1, cellHeight - 1);
			}
			if (cell[3] > 1 && cellHeight >= 12) {
				context.fillStyle = '#191919';
				context.fillText(cell[3], x + 3, y + cellHeight - 4);
			}
		});
	});
	matrix.canvas.on('mousemove', function() {
		var position = d3.mouse(this);
		var r = Math.floor(position[1] / cellHeight);
		var c = Math.floor((position[0] - labelWidth) / cellWidth);
		if (r < 0 || c < 0 || r >= data.rows.length || c >= data.columns.length) {
			_hideActivityTooltip();
			return;
		}
		var cell = cells[r + ':' + c];
		var status = cell == null ? data.texts.notApplicable : (cell[2] >= 0 ? data.statuses[cell[2]].label : data.texts.notStarted);
		_showActivityTooltip(data.rows[r][0] + '. ' + data.texts.proband + ' ' + data.rows[r][1] + ', ' + _getEcrfMatrixColumnLabel(data.columns[c]) + ': ' + status,
		        cell != null && cell[3] > 1 ? [ {
		            value : cell[3],
		            label : data.texts.forms
		        } ] : []);
	}).on('mouseleave', _hideActivityTooltip);
}

// per queue: opened (up) and resolved (down) issues of each week, and the open ones
function _drawEcrfIssuesDiagram(root, data, width) {
	data.queues.forEach(function(queue) {
		_drawEcrfIssuesQueue(root, data, queue, width);
	});
}

function _drawEcrfIssuesQueue(root, data, queue, width) {
	_appendTrialTitle(root, queue.label);
	var body = _appendActivityDiagram(root);
	width = Math.max(width - _appendTrialLegend(body, [ {
	    color : TRIAL_DIAGRAM_OPENED_COLOR,
	    label : data.texts.opened
	}, {
	    color : TRIAL_DIAGRAM_RESOLVED_COLOR,
	    label : data.texts.resolved
	}, {
	    color : TRIAL_DIAGRAM_COLOR,
	    label : data.texts.open
	} ]), 400);
	var margin = {
	    left : 56,
	    right : 16,
	    top : 10,
	    bottom : 30
	};
	var plotHeight = 200;
	var right = width - margin.right;
	var bottom = margin.top + plotHeight;
	var svg = _appendActivitySvg(body, queue.label, width, bottom + margin.bottom);
	var counts = queue.counts; // opened, resolved, open
	var max = d3.max(counts, function(count) {
		return Math.max(count[0], count[2]);
	});
	var min = -d3.max(counts, function(count) {
		return count[1];
	});
	var y = d3.scaleLinear().domain([ min, Math.max(max, 1) ]).nice(6).range([ bottom, margin.top ]);
	var bandWidth = (right - margin.left) / counts.length;
	var x = function(week) {
		return margin.left + week * bandWidth;
	};
	_appendTrialCountAxis(svg, y, margin.left, right);
	var step = Math.max(1, Math.ceil(80 / bandWidth));
	counts.forEach(function(count, w) {
		var center = x(w) + bandWidth / 2;
		if (w % step == 0 && center + 30 < right) {
			_appendActivityTick(svg, center, bottom, center, bottom + 6);
			svg.append('text').attr('x', center).attr('y', bottom + 20).attr('text-anchor', 'middle').text(queue.weeks[w]);
		}
		var append = function(from, to, color) {
			svg.append('rect').attr('x', x(w) + bandWidth * 0.2).attr('y', y(to)).attr('width', bandWidth * 0.6).attr('height', y(from) - y(to)).attr('fill', color);
		};
		append(0, count[0], TRIAL_DIAGRAM_OPENED_COLOR);
		append(-count[1], 0, TRIAL_DIAGRAM_RESOLVED_COLOR);
	});
	_appendActivityTick(svg, margin.left, y(0), right, y(0));
	svg.append('path').attr('class', 'ctsms-trial-diagram-line').attr('stroke', TRIAL_DIAGRAM_COLOR).attr('d', d3.line().x(function(count, w) {
		return x(w) + bandWidth / 2;
	}).y(function(count) {
		return y(count[2]);
	})(counts));
	if (counts.length == 1) { // no line
		svg.append('circle').attr('cx', x(0) + bandWidth / 2).attr('cy', y(counts[0][2])).attr('r', 3).attr('fill', TRIAL_DIAGRAM_COLOR);
	}
	_appendActivityFrame(svg, margin.left, margin.top, right - margin.left, plotHeight);
	var marker = svg.append('rect').attr('class', 'ctsms-activity-marker').attr('y', margin.top).attr('width', bandWidth).attr('height', plotHeight).style('display', 'none');
	svg.append('rect').attr('class', 'ctsms-activity-hit').attr('x', margin.left).attr('y', margin.top).attr('width', right - margin.left).attr('height', plotHeight).on(
	        'mousemove', function() {
		        var w = Math.max(0, Math.min(counts.length - 1, Math.floor((d3.mouse(this)[0] - margin.left) / bandWidth)));
		        marker.attr('x', x(w)).style('display', null);
		        _showActivityTooltip(data.texts.week + ' ' + queue.weeks[w], [ {
		            color : TRIAL_DIAGRAM_OPENED_COLOR,
		            value : counts[w][0],
		            label : data.texts.opened
		        }, {
		            color : TRIAL_DIAGRAM_RESOLVED_COLOR,
		            value : counts[w][1],
		            label : data.texts.resolved
		        }, {
		            color : TRIAL_DIAGRAM_COLOR,
		            value : counts[w][2],
		            label : data.texts.open
		        } ]);
	        }).on('mouseleave', function() {
		marker.style('display', 'none');
		_hideActivityTooltip();
	});
}

function _drawProbandAttributesDiagram(root, data, width) {
	var legend = [ {
	    color : TRIAL_DIAGRAM_LIGHT_COLOR,
	    label : data.texts.listed
	}, {
	    color : TRIAL_DIAGRAM_COLOR,
	    label : data.texts.enrolled
	} ];
	data.tags.forEach(function(tag) {
		_drawTrialBars(root, tag.label, tag.values.map(function(value) {
			return {
			    label : value.label,
			    value : value.count,
			    part : value.enrolled,
			    text : _activityCount(value.count) + ' / ' + _activityCount(value.enrolled)
			};
		}), legend, width);
	});
}

function _drawCostsDiagram(root, data, width) {
	var format = function(amount) {
		return data.currency + ' ' + amount.toLocaleString(undefined, {
		    minimumFractionDigits : 2,
		    maximumFractionDigits : 2
		});
	};
	var sum = function(key) {
		return d3.sum(data.costTypes, function(costType) {
			return costType[key];
		});
	};
	var legend = [ {
	    color : TRIAL_DIAGRAM_LIGHT_COLOR,
	    label : data.texts.total + ' (' + format(sum('total')) + ')'
	}, {
	    color : TRIAL_DIAGRAM_COLOR,
	    label : data.texts.paid + ' (' + format(sum('paid')) + ')'
	} ];
	_drawTrialBars(root, data.texts.title, data.costTypes.map(function(costType) {
		return {
		    label : costType.label,
		    value : costType.total,
		    part : costType.paid,
		    text : format(costType.total) + ' / ' + format(costType.paid)
		};
	}), legend, width);
}
