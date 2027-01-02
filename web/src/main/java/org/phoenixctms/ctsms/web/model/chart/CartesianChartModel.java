package org.phoenixctms.ctsms.web.model.chart;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.phoenixctms.ctsms.util.CommonUtil;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/**
 * Lines over a time axis.
 */
public class CartesianChartModel extends ChartModelBase {

	private final static String FILL_OPACITY = "80";
	private final List<ChartSeries> series = new ArrayList<ChartSeries>();

	public void addSeries(ChartSeries chartSeries) {
		series.add(chartSeries);
	}

	public void clear() {
		series.clear();
	}

	public List<ChartSeries> getSeries() {
		return series;
	}

	/**
	 * ISO 8601, without offset: as entered by the user.
	 */
	private static String toLocalDate(Object date) {
		return date.toString().replace(' ', 'T');
	}

	private static JsonPrimitive toLimit(Object value) {
		return value instanceof Number ? new JsonPrimitive((Number) value) : new JsonPrimitive(toLocalDate(value));
	}

	private static JsonObject createAxis(String type, Object min, Object max, String label) {
		JsonObject axis = new JsonObject();
		axis.addProperty("type", type);
		if (min != null) {
			axis.add("min", toLimit(min));
		}
		if (max != null) {
			axis.add("max", toLimit(max));
		}
		if (!CommonUtil.isEmptyString(label)) {
			JsonObject title = new JsonObject();
			title.addProperty("display", true);
			title.addProperty("text", label);
			axis.add("title", title);
		}
		return axis;
	}

	/**
	 * The configuration for p:chart. The limits are numbers, dates (text, like the x values) or null.
	 */
	public String toJson(Object minX, Object maxX, Object minY, Object maxY, boolean stacked, boolean fill, String xLabel, String yLabel, String seriesColors) {
		JsonArray datasets = new JsonArray();
		for (ChartSeries line : series) {
			JsonArray points = new JsonArray();
			for (Entry<Object, Number> value : line.getData().entrySet()) {
				JsonObject point = new JsonObject();
				point.addProperty("x", toLocalDate(value.getKey()));
				point.addProperty("y", value.getValue());
				points.add(point);
			}
			String color = getColor(seriesColors, datasets.size());
			JsonObject dataset = new JsonObject();
			dataset.addProperty("label", line.getLabel());
			dataset.addProperty("borderColor", color);
			dataset.addProperty("backgroundColor", fill ? color + FILL_OPACITY : color);
			dataset.addProperty("fill", fill);
			dataset.add("data", points);
			datasets.add(dataset);
		}
		JsonObject config = createConfig("line", datasets, "right");
		JsonObject y = createAxis("linear", minY, maxY, yLabel);
		y.addProperty("stacked", stacked);
		JsonObject scales = new JsonObject();
		scales.add("x", createAxis("time", minX, maxX, xLabel));
		scales.add("y", y);
		config.getAsJsonObject("options").add("scales", scales);
		return toScript(config);
	}
}
