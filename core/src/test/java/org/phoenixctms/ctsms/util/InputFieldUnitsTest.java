// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.util;

import java.util.ArrayList;
import java.util.Arrays;

import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.InputFieldUnit;
import org.phoenixctms.ctsms.domain.InputFieldValue;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.ECRFFieldValueInVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * The unit of a value: which one is shown, stored and checked, and that an unchanged value stays unchanged after the field got units.
 */
public class InputFieldUnitsTest {

	private static InputField field(InputFieldType type, InputFieldUnit... units) {
		InputField field = InputField.Factory.newInstance();
		field.setId(1l);
		field.setFieldType(type);
		field.setUnits(new ArrayList<InputFieldUnit>(Arrays.asList(units)));
		for (int i = 0; i < units.length; i++) {
			units[i].setField(field);
		}
		return field;
	}

	private static InputFieldUnit unit(long id, long position, boolean preset) {
		InputFieldUnit unit = InputFieldUnit.Factory.newInstance();
		unit.setId(id);
		unit.setPosition(position);
		unit.setPreset(preset);
		return unit;
	}

	private static InputFieldValue value(Double floatValue, InputFieldUnit unit) {
		InputFieldValue value = InputFieldValue.Factory.newInstance();
		value.setFloatValue(floatValue);
		value.setBooleanValue(false); // as stored
		value.setUnit(unit);
		return value;
	}

	private static ECRFFieldValueInVO in(Double floatValue, Long unitId) {
		ECRFFieldValueInVO in = new ECRFFieldValueInVO();
		in.setFloatValue(floatValue);
		in.setUnitId(unitId);
		return in;
	}

	private static boolean unchanged(InputField field, ECRFFieldValueInVO in, InputFieldValue original) {
		return ServiceUtil.ecrfFieldValueEquals(ServiceUtil.resolveInputFieldUnit(in, field, original), original, false);
	}

	@Test
	public void testGetUnits_sorted() {
		InputField field = field(InputFieldType.FLOAT, unit(12l, 2l, false), unit(13l, 1l, false), unit(11l, 2l, false));
		ArrayList<InputFieldUnit> units = InputFieldUnits.getUnits(field);
		Assert.assertEquals(units.get(0).getId(), Long.valueOf(13l));
		Assert.assertEquals(units.get(1).getId(), Long.valueOf(11l));
		Assert.assertEquals(units.get(2).getId(), Long.valueOf(12l));
	}

	@Test
	public void testGetPresetUnitId() {
		Assert.assertNull(InputFieldUnits.getPresetUnitId(field(InputFieldType.FLOAT)));
		Assert.assertEquals(InputFieldUnits.getPresetUnitId(field(InputFieldType.FLOAT, unit(1l, 1l, false))), Long.valueOf(1l));
		Assert.assertNull(InputFieldUnits.getPresetUnitId(field(InputFieldType.FLOAT, unit(1l, 1l, false), unit(2l, 2l, false))));
		Assert.assertEquals(InputFieldUnits.getPresetUnitId(field(InputFieldType.FLOAT, unit(1l, 1l, false), unit(2l, 2l, true))), Long.valueOf(2l));
		Assert.assertNull(InputFieldUnits.getPresetUnitId(field(InputFieldType.DATE, unit(1l, 1l, true))));
	}

	@Test
	public void testUnchangedValue_unitAdded() {
		InputFieldValue original = value(1.5d, null);
		InputField oneUnit = field(InputFieldType.FLOAT, unit(1l, 1l, false));
		InputField twoUnits = field(InputFieldType.FLOAT, unit(1l, 1l, true), unit(2l, 2l, false));
		Assert.assertTrue(unchanged(field(InputFieldType.FLOAT), in(1.5d, null), original));
		// the form shows and posts the only unit, or none
		Assert.assertTrue(unchanged(oneUnit, in(1.5d, 1l), original));
		Assert.assertTrue(unchanged(oneUnit, in(1.5d, null), original));
		Assert.assertTrue(unchanged(twoUnits, in(1.5d, null), original));
		// an empty value does not get the preset unit
		Assert.assertTrue(unchanged(twoUnits, in(null, 1l), value(null, null)));
		Assert.assertTrue(unchanged(oneUnit, in(null, 1l), value(null, null)));
	}

	@Test
	public void testChangedValue() {
		InputFieldUnit first = unit(1l, 1l, true);
		InputField twoUnits = field(InputFieldType.FLOAT, first, unit(2l, 2l, false));
		Assert.assertFalse(unchanged(twoUnits, in(1.5d, 1l), value(1.5d, null)));
		Assert.assertFalse(unchanged(twoUnits, in(1.5d, 2l), value(1.5d, first)));
		Assert.assertFalse(unchanged(twoUnits, in(1.5d, null), value(1.5d, first)));
		Assert.assertTrue(unchanged(twoUnits, in(1.5d, 1l), value(1.5d, first)));
		InputField oneUnit = field(InputFieldType.FLOAT, first);
		Assert.assertEquals(ServiceUtil.resolveInputFieldUnit(in(1.6d, null), oneUnit, value(1.5d, null)).getUnitId(), Long.valueOf(1l));
		Assert.assertEquals(ServiceUtil.resolveInputFieldUnit(in(1.5d, null), oneUnit, null).getUnitId(), Long.valueOf(1l));
	}

	@Test
	public void testResolveUnitId_argumentKept() {
		ECRFFieldValueInVO in = in(1.5d, null);
		Assert.assertNotSame(ServiceUtil.resolveInputFieldUnit(in, field(InputFieldType.FLOAT, unit(1l, 1l, false)), null), in);
		Assert.assertNull(in.getUnitId());
	}

	@Test
	public void testGetEnteredUnitId() {
		InputField field = field(InputFieldType.FLOAT, unit(1l, 1l, true), unit(2l, 2l, false));
		Assert.assertEquals(InputFieldUnits.getEnteredUnitId(field, value(null, null)), Long.valueOf(1l));
		Assert.assertNull(InputFieldUnits.getEnteredUnitId(field, value(1.5d, null)));
		InputFieldOutVO fieldVO = new InputFieldOutVO();
		LightInputFieldUnitOutVO unitVO = new LightInputFieldUnitOutVO();
		unitVO.setId(5l);
		fieldVO.setUnits(new ArrayList<LightInputFieldUnitOutVO>(Arrays.asList(unitVO)));
		Assert.assertEquals(CommonUtil.getEnteredUnitId(fieldVO, null, "", null, null), Long.valueOf(5l));
		Assert.assertNull(CommonUtil.getEnteredUnitId(fieldVO, null, null, null, 1.0d));
	}

	@Test
	public void testExceedsPrecision() {
		Assert.assertFalse(InputFieldUnits.exceedsPrecision(1.25d, 2));
		Assert.assertTrue(InputFieldUnits.exceedsPrecision(1.251d, 2));
		Assert.assertFalse(InputFieldUnits.exceedsPrecision(3.0d, 0));
		Assert.assertTrue(InputFieldUnits.exceedsPrecision(3.1d, 0));
		Assert.assertTrue(InputFieldUnits.exceedsPrecision(1.0E-4d, 3));
		Assert.assertFalse(InputFieldUnits.exceedsPrecision(1.0E20d, 0));
		Assert.assertFalse(InputFieldUnits.exceedsPrecision(1.23456d, null));
		Assert.assertFalse(InputFieldUnits.exceedsPrecision(null, 2));
	}

	@Test
	public void testLimits() throws ServiceException {
		InputFieldUnit limited = unit(1l, 1l, true);
		limited.setFloatLowerLimit(10.0d);
		limited.setFloatUpperLimit(20.0d);
		InputFieldUnit unlimited = unit(2l, 2l, false);
		InputField field = field(InputFieldType.FLOAT, limited, unlimited);
		field.setFloatLowerLimit(1.0d);
		field.setFloatUpperLimit(2.0d);
		ServiceUtil.checkInputFieldFloatValue(field, true, 15.0d, 1l, null, null);
		ServiceUtil.checkInputFieldFloatValue(field, true, 1.5d, 2l, null, null);
		ServiceUtil.checkInputFieldFloatValue(field, true, 1.5d, null, null, null);
		field.setFloatPrecision(1);
		ServiceUtil.checkInputFieldFloatValue(field, true, 1.55d, 2l, value(1.55d, null), null); // already stored
		// without the dao the message cannot be built, so a refused value ends in a NullPointerException
		assertRefused(field, 1.5d, 1l);
		assertRefused(field, 15.0d, 2l);
		assertRefused(field, 1.55d, 2l);
	}

	private static void assertRefused(InputField field, Double floatValue, Long unitId) throws ServiceException {
		try {
			ServiceUtil.checkInputFieldFloatValue(field, true, floatValue, unitId, null, null);
		} catch (NullPointerException e) {
			return;
		}
		Assert.fail(floatValue + " accepted in unit " + unitId);
	}
}
