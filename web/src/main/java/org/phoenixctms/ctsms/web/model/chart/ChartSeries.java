package org.phoenixctms.ctsms.web.model.chart;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A line of a chart: y values by x value, which is a date written as "yyyy-MM-dd HH:mm".
 */
public class ChartSeries {

	private String label;
	private final Map<Object, Number> data = new LinkedHashMap<Object, Number>();

	public Map<Object, Number> getData() {
		return data;
	}

	public String getLabel() {
		return label;
	}

	public void set(Object x, Number y) {
		data.put(x, y);
	}

	public void setLabel(String label) {
		this.label = label;
	}
}
