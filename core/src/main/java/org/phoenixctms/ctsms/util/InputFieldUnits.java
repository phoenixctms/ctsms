package org.phoenixctms.ctsms.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;

import org.phoenixctms.ctsms.compare.InputFieldUnitComparator;
import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.InputFieldUnit;
import org.phoenixctms.ctsms.domain.InputFieldUnitDao;
import org.phoenixctms.ctsms.domain.InputFieldValue;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.vo.InputFieldUnitJsonVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;

/**
 * The units of an input field: none, one (a label next to the input) or several (a dropdown).
 */
public final class InputFieldUnits {

	private final static InputFieldUnitComparator UNIT_COMPARATOR = new InputFieldUnitComparator();

	private InputFieldUnits() {
	}

	public static String getName(InputFieldUnit unit) {
		return unit.isLocalized() ? L10nUtil.getInputFieldUnitName(Locales.USER, unit.getNameL10nKey()) : unit.getNameL10nKey();
	}

	public static boolean isUnitType(InputFieldType fieldType) {
		return InputFieldType.FLOAT.equals(fieldType) || InputFieldType.INTEGER.equals(fieldType) || InputFieldType.SINGLE_LINE_TEXT.equals(fieldType);
	}

	/**
	 * The units of the input field, by position. The collection is only loaded for the field types that can have units.
	 */
	public static ArrayList<InputFieldUnit> getUnits(InputField inputField) {
		ArrayList<InputFieldUnit> result = new ArrayList<InputFieldUnit>();
		if (inputField != null && isUnitType(inputField.getFieldType())) {
			result.addAll(inputField.getUnits());
			Collections.sort(result, UNIT_COMPARATOR);
		}
		return result;
	}

	public static InputFieldUnit getUnit(InputField inputField, Long unitId) {
		if (unitId != null) {
			Iterator<InputFieldUnit> it = getUnits(inputField).iterator();
			while (it.hasNext()) {
				InputFieldUnit unit = it.next();
				if (unitId.equals(unit.getId())) {
					return unit;
				}
			}
		}
		return null;
	}

	/**
	 * The unit whose limits a value has to meet: the given one, or the only one of the input field, also if a value has none stored.
	 */
	public static InputFieldUnit getEffectiveUnit(InputField inputField, Long unitId) {
		if (unitId != null) {
			return getUnit(inputField, unitId);
		}
		ArrayList<InputFieldUnit> units = getUnits(inputField);
		return units.size() == 1 ? units.get(0) : null;
	}

	/**
	 * The unit of a new value: the only one of the input field, or the preset one.
	 */
	public static Long getPresetUnitId(InputField inputField) {
		ArrayList<InputFieldUnit> units = getUnits(inputField);
		Iterator<InputFieldUnit> it = units.iterator();
		while (it.hasNext()) {
			InputFieldUnit unit = it.next();
			if (unit.isPreset() || units.size() == 1) {
				return unit.getId();
			}
		}
		return null;
	}

	/**
	 * The unit to show for a saved value: an empty one has none stored and gets the unit of a new value.
	 */
	public static Long getEnteredUnitId(InputField inputField, InputFieldValue value) {
		if (value.getUnit() != null) {
			return value.getUnit().getId();
		}
		return isUnitType(inputField.getFieldType()) && !hasValue(inputField, value.getStringValue(), value.getLongValue(), value.getFloatValue())
				? getPresetUnitId(inputField) : null;
	}

	public static boolean hasValue(InputField inputField, String textValue, Long longValue, Double floatValue) {
		switch (inputField.getFieldType()) {
			case SINGLE_LINE_TEXT:
				return !CommonUtil.isEmptyString(textValue);
			case INTEGER:
				return longValue != null;
			case FLOAT:
				return floatValue != null;
			default:
				return false;
		}
	}

	/**
	 * If the text or number, regardless of the unit, is the stored one.
	 */
	public static boolean isValueUnchanged(InputField inputField, String textValue, Long longValue, Double floatValue, InputFieldValue originalValue) {
		if (originalValue == null) {
			return false;
		}
		switch (inputField.getFieldType()) {
			case SINGLE_LINE_TEXT:
				return Objects.equals(textValue, originalValue.getStringValue());
			case INTEGER:
				return Objects.equals(longValue, originalValue.getLongValue());
			case FLOAT:
				return Objects.equals(floatValue, originalValue.getFloatValue());
			default:
				return false;
		}
	}

	/**
	 * The unit to store with a value: none without a value, and the only one of the input field if none is given. An unchanged value that was stored
	 * before the field got its unit keeps having none, as filling it in alone is no change (no audit trail entry, no reason for change).
	 */
	public static Long resolveUnitId(InputField inputField, Long unitId, String textValue, Long longValue, Double floatValue, InputFieldValue originalValue) {
		if (!isUnitType(inputField.getFieldType())) {
			return unitId; // refused by the check, if there is one
		}
		if (!hasValue(inputField, textValue, longValue, floatValue)) {
			return null;
		}
		ArrayList<InputFieldUnit> units = getUnits(inputField);
		if (units.size() == 1 && (unitId == null || unitId.equals(units.get(0).getId()))) {
			return originalValue != null && originalValue.getUnit() == null
					&& isValueUnchanged(inputField, textValue, longValue, floatValue, originalValue) ? null : units.get(0).getId();
		}
		return unitId;
	}

	/**
	 * If the decimal has more decimal places than allowed, as it is written (1.20 has one).
	 */
	public static boolean exceedsPrecision(Double value, Integer precision) {
		return value != null && precision != null && !value.isNaN() && !value.isInfinite()
				&& new BigDecimal(value.toString()).stripTrailingZeros().scale() > precision;
	}

	public static boolean hasLimits(InputFieldUnit unit) {
		return unit.getLongLowerLimit() != null || unit.getLongUpperLimit() != null || unit.getFloatLowerLimit() != null || unit.getFloatUpperLimit() != null;
	}

	public static ArrayList<InputFieldUnitJsonVO> toJsonVOs(InputField inputField) {
		ArrayList<InputFieldUnit> units = getUnits(inputField);
		ArrayList<InputFieldUnitJsonVO> result = new ArrayList<InputFieldUnitJsonVO>(units.size());
		Iterator<InputFieldUnit> it = units.iterator();
		while (it.hasNext()) {
			InputFieldUnit unit = it.next();
			InputFieldUnitJsonVO unitVO = new InputFieldUnitJsonVO();
			unitVO.setId(unit.getId());
			unitVO.setValue(unit.getValue());
			unitVO.setName(getName(unit));
			unitVO.setPreset(unit.isPreset());
			unitVO.setPosition(unit.getPosition());
			unitVO.setDeferredDelete(unit.isDeferredDelete());
			result.add(unitVO);
		}
		return result;
	}

	public static ArrayList<LightInputFieldUnitOutVO> toLightOutVOs(InputField inputField, InputFieldUnitDao inputFieldUnitDao) {
		ArrayList<InputFieldUnit> units = getUnits(inputField);
		ArrayList<LightInputFieldUnitOutVO> result = new ArrayList<LightInputFieldUnitOutVO>(units.size());
		Iterator<InputFieldUnit> it = units.iterator();
		while (it.hasNext()) {
			result.add(inputFieldUnitDao.toLightInputFieldUnitOutVO(it.next()));
		}
		return result;
	}
}
