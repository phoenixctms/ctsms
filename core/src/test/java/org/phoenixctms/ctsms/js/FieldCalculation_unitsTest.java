// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.js;

import java.io.InputStreamReader;

import javax.script.Invocable;
import javax.script.ScriptEngine;

import org.openjdk.nashorn.api.scripting.JSObject;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Decimal places and units in field calculations.
 */
public class FieldCalculation_unitsTest {

	private final static String[] SCRIPTS = { "env.js", "sprintf.js", "json2.min.js", "js-joda.min.js", "js-joda-timezone.min.js", "strip-comments.js", "jquery.base64.js",
			"restApi.js", "locationDistance.js", "fieldCalculation.js" };
	private final static String UNITS = "[{\"id\":7,\"value\":\"mg\",\"name\":\"mg/dl\",\"preset\":true},{\"id\":8,\"value\":\"mmol\",\"name\":\"mmol/l\",\"preset\":false}]";
	private ScriptEngine engine;

	@BeforeClass
	public void init() throws Exception {
		engine = CoreUtil.getJsEngine();
		for (int i = 0; i < SCRIPTS.length; i++) {
			try (InputStreamReader reader = new InputStreamReader(FieldCalculation.class.getResourceAsStream("/" + SCRIPTS[i]), "UTF-8")) {
				engine.eval(reader);
			}
		}
		engine.eval("SYSTEM_TIMEZONE_ID = 'UTC'; INPUT_TIMEZONE_ID = 'UTC';");
	}

	private String getOutput(String fields, String entered, String valueExpression, String outputExpression) throws Exception {
		engine.put("json", "[{\"ecrfFieldId\":1,\"series\":false,\"index\":null,\"jsVariableName\":\"a\",\"inputFieldType\":\"FLOAT\",\"inputFieldName\":\"a\"" + fields + entered
				+ ",\"jsValueExpression\":\"" + valueExpression + "\",\"jsOutputExpression\":\"" + outputExpression + "\"}]");
		JSObject msgs = (JSObject) ((Invocable) engine).invokeFunction("initInputFieldVariables",
				engine.eval("({operationSuccess: true, fieldDeltaErrorMessageId: 'x', inputFieldVariableValuesBase64: String(json)})"));
		return msgs != null && msgs.hasSlot(0) ? String.valueOf(((JSObject) msgs.getSlot(0)).getMember("output")) : null;
	}

	@DataProvider(name = "calculated")
	public Object[][] getCalculated() {
		return new Object[][] { { "1.005", 2, "1.01" }, { "-1.005", 2, "-1.01" }, { "2.5", 0, "3" }, { "0.1 + 0.2", 1, "0.3" }, { "1 / 3", 9, "0.333333333" },
				{ "0.0000004", 3, "0" }, { "1e21", 2, "1e+21" }, { "1.23456", null, "1.23456" } };
	}

	@Test(dataProvider = "calculated")
	public void testCalculatedValue_rounded(String expression, Integer precision, String expected) throws Exception {
		Assert.assertEquals(getOutput(precision != null ? ",\"inputFieldFloatPrecision\":" + precision : "", ",\"floatValue\":99", "function(){return " + expression + ";}",
				"function(){return '' + $value;}"), expected);
	}

	@Test
	public void testPrintEntered_padded() throws Exception {
		String output = getOutput(",\"inputFieldFloatPrecision\":2", ",\"floatValue\":1.5", "function(){return 3;}", "function(){return printCalculated() + '|' + printEntered();}");
		Assert.assertTrue(output.contains("3.00"), output);
		Assert.assertTrue(output.contains("1.50"), output);
	}

	@Test
	public void testDelta_precision() throws Exception {
		String output = "function(a){return 'delta';}";
		Assert.assertNull(getOutput(",\"inputFieldFloatPrecision\":2", ",\"floatValue\":1.24", "function(){return 1.2351;}", output));
		Assert.assertEquals(getOutput(",\"inputFieldFloatPrecision\":2", ",\"floatValue\":1.23", "function(){return 1.2351;}", output), "delta");
		// smaller than the general tolerance of 0.000001
		Assert.assertEquals(getOutput(",\"inputFieldFloatPrecision\":9", ",\"floatValue\":0.000000002", "function(){return 0.000000001;}", output), "delta");
	}

	@Test
	public void testUnit() throws Exception {
		String value = "function(){return $unit == 'mmol' ? 18 : 1;}";
		String output = "function(){return $value + '|' + $unit + '|' + getEnteredUnit('a');}";
		String units = ",\"inputFieldUnits\":" + UNITS;
		Assert.assertEquals(getOutput(units, ",\"floatValue\":5,\"unitId\":8", value, output), "18|mmol|mmol");
		Assert.assertEquals(getOutput(units, ",\"floatValue\":5,\"unitId\":7", value, output), "1|mg|mg");
		Assert.assertEquals(getOutput(units, ",\"floatValue\":5,\"unitId\":null", value, output), "1|null|null");
		Assert.assertEquals(getOutput(",\"inputFieldUnits\":[{\"id\":8,\"value\":\"mmol\",\"name\":\"mmol/l\",\"preset\":false}]", ",\"floatValue\":5,\"unitId\":null", value, output),
				"18|mmol|mmol");
		Assert.assertEquals(getOutput("", ",\"floatValue\":5", value, output), "1|null|null");
	}
}
