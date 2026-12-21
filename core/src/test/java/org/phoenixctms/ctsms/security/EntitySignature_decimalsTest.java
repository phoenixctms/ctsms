// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.io.Serializable;

import org.phoenixctms.ctsms.util.CoreUtil;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Signatures made while decimals were stored as float have to get the same signed bytes from the double.
 */
public class EntitySignature_decimalsTest {

	@DataProvider(name = "formerSignatures")
	public Object[][] getFormerSignatures() {
		return new Object[][] { { new TrialSignature.V1() }, { new TrialSignature.V2() }, { new TrialSignature.V3() }, { new EcrfSignature.V1() }, { new EcrfSignature.V2() } };
	}

	@Test(dataProvider = "formerSignatures")
	public void testFormerSignature_signsFloat(EntitySignature signature) throws Exception {
		float[] values = { 0.0f, 1.1f, -0.7f, 36.6f, 123456.79f, 1.0E-4f, 1.2345679E7f, 24.221453f };
		for (int i = 0; i < values.length; i++) {
			// as converted by the database upgrade
			Double migrated = Double.valueOf(Float.toString(values[i]));
			Assert.assertEquals(CoreUtil.serialize(signature.toSignedValue(migrated)), CoreUtil.serialize(Float.valueOf(values[i])));
		}
	}

	@Test(dataProvider = "formerSignatures")
	public void testFormerSignature_otherValues(EntitySignature signature) {
		Assert.assertNull(signature.toSignedValue(null));
		Serializable[] values = { "1.1", 11l, true, new Serializable[] { 1l, "name" } };
		for (int i = 0; i < values.length; i++) {
			Assert.assertSame(signature.toSignedValue(values[i]), values[i]);
		}
	}

	@Test
	public void testCurrentSignature_signsDouble() {
		Double value = 123456.789d;
		Assert.assertSame(new TrialSignature().toSignedValue(value), value);
		Assert.assertSame(new EcrfSignature().toSignedValue(value), value);
	}
}
