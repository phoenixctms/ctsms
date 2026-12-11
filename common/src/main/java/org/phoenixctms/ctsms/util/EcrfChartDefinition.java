package org.phoenixctms.ctsms.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

/**
 * What an eCRF chart shows: the eCRF and the eCRF fields that give the time, the label and the values. Stored as JSON
 * (ECRFChart.definition). The values of the fields are matched by visit, form (repeat index) and series index, so all fields
 * belong to one eCRF.
 */
public class EcrfChartDefinition {

	/**
	 * How the values of a line chart are split into lines.
	 */
	public enum LinePer {
		NONE, VISIT, FORM
	}

	private Long ecrfId;
	// timeline:
	private Long startDateFieldId;
	private Long startTimeFieldId;
	private Long stopDateFieldId;
	private Long stopTimeFieldId;
	private Long labelFieldId;
	// line chart:
	private Long dateFieldId;
	private Long timeFieldId;
	private ArrayList<Long> valueFieldIds;
	private LinePer linePer;

	public static EcrfChartDefinition fromJson(String json) throws JsonParseException {
		EcrfChartDefinition result = null;
		if (!CommonUtil.isEmptyString(json)) {
			result = new Gson().fromJson(json, EcrfChartDefinition.class);
		}
		if (result == null) {
			result = new EcrfChartDefinition();
		}
		result.getValueFieldIds();
		result.getLinePer();
		return result;
	}

	public Long getDateFieldId() {
		return dateFieldId;
	}

	public Long getEcrfId() {
		return ecrfId;
	}

	/**
	 * All eCRF fields of the chart, each once.
	 */
	public LinkedHashSet<Long> getFieldIds() {
		LinkedHashSet<Long> result = new LinkedHashSet<Long>();
		Long[] ids = { startDateFieldId, startTimeFieldId, stopDateFieldId, stopTimeFieldId, labelFieldId, dateFieldId, timeFieldId };
		for (int i = 0; i < ids.length; i++) {
			if (ids[i] != null) {
				result.add(ids[i]);
			}
		}
		result.addAll(getValueFieldIds());
		return result;
	}

	public Long getLabelFieldId() {
		return labelFieldId;
	}

	public LinePer getLinePer() {
		if (linePer == null) {
			linePer = LinePer.NONE;
		}
		return linePer;
	}

	public Long getStartDateFieldId() {
		return startDateFieldId;
	}

	public Long getStartTimeFieldId() {
		return startTimeFieldId;
	}

	public Long getStopDateFieldId() {
		return stopDateFieldId;
	}

	public Long getStopTimeFieldId() {
		return stopTimeFieldId;
	}

	public Long getTimeFieldId() {
		return timeFieldId;
	}

	public ArrayList<Long> getValueFieldIds() {
		if (valueFieldIds == null) {
			valueFieldIds = new ArrayList<Long>();
		}
		while (valueFieldIds.remove(null)) {
		}
		return valueFieldIds;
	}

	public void setDateFieldId(Long dateFieldId) {
		this.dateFieldId = dateFieldId;
	}

	public void setEcrfId(Long ecrfId) {
		this.ecrfId = ecrfId;
	}

	public void setLabelFieldId(Long labelFieldId) {
		this.labelFieldId = labelFieldId;
	}

	public void setLinePer(LinePer linePer) {
		this.linePer = linePer;
	}

	public void setStartDateFieldId(Long startDateFieldId) {
		this.startDateFieldId = startDateFieldId;
	}

	public void setStartTimeFieldId(Long startTimeFieldId) {
		this.startTimeFieldId = startTimeFieldId;
	}

	public void setStopDateFieldId(Long stopDateFieldId) {
		this.stopDateFieldId = stopDateFieldId;
	}

	public void setStopTimeFieldId(Long stopTimeFieldId) {
		this.stopTimeFieldId = stopTimeFieldId;
	}

	public void setTimeFieldId(Long timeFieldId) {
		this.timeFieldId = timeFieldId;
	}

	public void setValueFieldIds(ArrayList<Long> valueFieldIds) {
		this.valueFieldIds = valueFieldIds;
	}

	public String toJson() {
		getValueFieldIds();
		getLinePer();
		return new Gson().toJson(this);
	}
}
