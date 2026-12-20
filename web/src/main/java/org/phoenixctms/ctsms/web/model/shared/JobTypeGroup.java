package org.phoenixctms.ctsms.web.model.shared;

import java.util.ArrayList;

import org.phoenixctms.ctsms.enumeration.JobTypeCategory;

/**
 * The job types of one category in the "create new job" form. The radio buttons of all groups belong to one
 * selectOneRadio, so every item keeps its index in the flat job type list.
 */
public class JobTypeGroup {

	public static class Item {

		private final int index;
		private final String label;
		private final boolean trialSpecific;

		public Item(int index, String label, boolean trialSpecific) {
			this.index = index;
			this.label = label;
			this.trialSpecific = trialSpecific;
		}

		public int getIndex() {
			return index;
		}

		public String getLabel() {
			return label;
		}

		public boolean isTrialSpecific() {
			return trialSpecific;
		}
	}

	private static final String LABEL_KEY_PREFIX = "job_type_category_";
	private static final String OTHER_LABEL_KEY = LABEL_KEY_PREFIX + "other";
	private final JobTypeCategory category;
	private final ArrayList<Item> items = new ArrayList<Item>();

	public JobTypeGroup(JobTypeCategory category) {
		this.category = category;
	}

	public JobTypeCategory getCategory() {
		return category;
	}

	public ArrayList<Item> getItems() {
		return items;
	}

	public String getLabelKey() {
		return category != null ? LABEL_KEY_PREFIX + category.name() : OTHER_LABEL_KEY;
	}
}
