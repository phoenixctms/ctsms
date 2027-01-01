package org.phoenixctms.ctsms.web.model.chart;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Rings with a slice per label, the first one is the outermost.
 */
public class DonutChartModel extends ChartModelBase {

	private final List<Map<String, Number>> data = new ArrayList<Map<String, Number>>();

	public void addCircle(Map<String, Number> circle) {
		data.add(circle);
	}

	public void clear() {
		data.clear();
	}

	public List<Map<String, Number>> getData() {
		return data;
	}

	/**
	 * The configuration for p:chart. The slices of all rings have different labels, so the labels of all rings are listed, and each
	 * ring has empty slices for the labels of the others.
	 */
	public String toJson(String seriesColors) {
		JsonArray labels = new JsonArray();
		JsonArray colors = new JsonArray();
		List<JsonObject> rings = new ArrayList<JsonObject>();
		for (Map<String, Number> circle : data) {
			JsonArray values = new JsonArray();
			for (int i = 0; i < labels.size(); i++) {
				values.add(0);
			}
			for (Entry<String, Number> slice : circle.entrySet()) {
				values.add(slice.getValue());
				colors.add(getColor(seriesColors, labels.size()));
				labels.add(slice.getKey());
			}
			JsonObject ring = new JsonObject();
			ring.add("data", values);
			rings.add(ring);
		}
		JsonArray datasets = new JsonArray();
		for (JsonObject ring : rings) {
			ring.add("backgroundColor", colors);
			datasets.add(ring);
		}
		JsonObject config = createConfig("doughnut", datasets, "right");
		config.getAsJsonObject("data").add("labels", labels);
		return config.toString();
	}
}
