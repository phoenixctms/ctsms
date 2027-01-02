package org.phoenixctms.ctsms.web.model.chart;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Writes the configuration of a chart for Chart.js, which p:chart takes as value.
 */
abstract class ChartModelBase {

	protected static JsonObject createConfig(String type, JsonArray datasets, String legendPosition) {
		JsonObject data = new JsonObject();
		data.add("datasets", datasets);
		JsonObject legend = new JsonObject();
		legend.addProperty("position", legendPosition);
		JsonObject options = new JsonObject();
		options.addProperty("maintainAspectRatio", false);
		options.add("plugins", object("legend", legend));
		JsonObject config = new JsonObject();
		config.addProperty("type", type);
		config.add("data", data);
		config.add("options", options);
		return config;
	}

	/**
	 * The color of a series or slice, from the hexadecimal values of WebUtil.getSeriesColors.
	 */
	protected static String getColor(String seriesColors, int index) {
		String[] colors = seriesColors.split(",");
		return "#" + colors[index % colors.length];
	}

	/**
	 * The renderer writes the configuration into an inline script as it is. Gson escapes the characters with a meaning in HTML,
	 * JsonElement.toString() does not.
	 */
	protected static String toScript(JsonObject config) {
		return new Gson().toJson(config);
	}

	protected static JsonObject object(String name, JsonElement value) {
		JsonObject object = new JsonObject();
		object.add(name, value);
		return object;
	}
}
