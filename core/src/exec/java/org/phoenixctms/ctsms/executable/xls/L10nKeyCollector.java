package org.phoenixctms.ctsms.executable.xls;

import java.util.Iterator;
import java.util.TreeMap;
import java.util.TreeSet;

import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.ECRFFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.InquiryOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagOutVO;

/**
 * The localization keys used by the rows of a setup export, per bundle: the keys of localized input fields
 * and selection set values, the titles and comments of usages of localized input fields, and eCRF sections
 * and inquiry categories.
 */
public class L10nKeyCollector {

	private final TreeMap<TextBundle, TreeSet<String>> keys = new TreeMap<TextBundle, TreeSet<String>>();

	private void add(TextBundle bundle, String key) {
		if (!CommonUtil.isEmptyString(key)) {
			TreeSet<String> bundleKeys = keys.get(bundle);
			if (bundleKeys == null) {
				bundleKeys = new TreeSet<String>();
				keys.put(bundle, bundleKeys);
			}
			bundleKeys.add(key);
		}
	}

	public void addEcrfField(ECRFFieldOutVO ecrfField) {
		if (ecrfField.getField() != null && ecrfField.getField().getLocalized()) {
			add(TextBundle.INPUT_FIELD_TITLES, ecrfField.getTitleL10nKey());
			add(TextBundle.INPUT_FIELD_COMMENTS, ecrfField.getCommentL10nKey());
		}
		add(TextBundle.ECRF_FIELD_SECTIONS, ecrfField.getSection());
	}

	public void addInputField(InputFieldOutVO inputField) {
		if (inputField.getLocalized()) {
			add(TextBundle.INPUT_FIELD_NAMES, inputField.getNameL10nKey());
			add(TextBundle.INPUT_FIELD_TITLES, inputField.getTitleL10nKey());
			add(TextBundle.INPUT_FIELD_COMMENTS, inputField.getTopCommentL10nKey());
			add(TextBundle.INPUT_FIELD_COMMENTS, inputField.getBottomCommentL10nKey());
			add(TextBundle.INPUT_FIELD_TEXT_PRESETS, inputField.getTextPresetL10nKey());
			add(TextBundle.INPUT_FIELD_VALIDATION_ERROR_MSGS, inputField.getValidationErrorMsgL10nKey());
		}
		Iterator<InputFieldSelectionSetValueOutVO> it = inputField.getSelectionSetValues().iterator();
		while (it.hasNext()) {
			addSelectionSetValue(it.next());
		}
		Iterator<LightInputFieldUnitOutVO> unitsIt = inputField.getUnits().iterator();
		while (unitsIt.hasNext()) {
			addUnit(unitsIt.next());
		}
	}

	public void addInquiry(InquiryOutVO inquiry) {
		if (inquiry.getField() != null && inquiry.getField().getLocalized()) {
			add(TextBundle.INPUT_FIELD_TITLES, inquiry.getTitleL10nKey());
			add(TextBundle.INPUT_FIELD_COMMENTS, inquiry.getCommentL10nKey());
		}
		add(TextBundle.INQUIRY_CATEGORIES, inquiry.getCategory());
	}

	public void addProbandListEntryTag(ProbandListEntryTagOutVO tag) {
		if (tag.getField() != null && tag.getField().getLocalized()) {
			add(TextBundle.INPUT_FIELD_TITLES, tag.getTitleL10nKey());
			add(TextBundle.INPUT_FIELD_COMMENTS, tag.getCommentL10nKey());
		}
	}

	public void addSelectionSetValue(InputFieldSelectionSetValueOutVO value) {
		if (value.getLocalized()) {
			add(TextBundle.SELECTION_SET_VALUE_NAMES, value.getNameL10nKey());
			add(TextBundle.SELECTION_SET_VALUE_ROWS, value.getRowL10nKey());
			add(TextBundle.SELECTION_SET_VALUE_COLUMNS, value.getColumnL10nKey());
		}
	}

	public void addUnit(LightInputFieldUnitOutVO unit) {
		if (unit.getLocalized()) {
			add(TextBundle.INPUT_FIELD_UNIT_NAMES, unit.getNameL10nKey());
			add(TextBundle.INPUT_FIELD_VALIDATION_ERROR_MSGS, unit.getValidationErrorMsgL10nKey());
		}
	}

	public void clear() {
		keys.clear();
	}

	public TreeMap<TextBundle, TreeSet<String>> getKeys() {
		return keys;
	}
}
